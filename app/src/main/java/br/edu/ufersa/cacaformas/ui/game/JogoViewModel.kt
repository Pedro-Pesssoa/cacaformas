package br.edu.ufersa.cacaformas.ui.game

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ufersa.cacaformas.data.RepositorioDeFotos
import br.edu.ufersa.cacaformas.data.RepositorioDeProgresso
import br.edu.ufersa.cacaformas.diagnostico.FotosDeDiagnostico
import br.edu.ufersa.cacaformas.domain.game.PartidaIndividual
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Dicas
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.domain.model.Fase
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.Mundo
import br.edu.ufersa.cacaformas.domain.model.NivelDeDica
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.recognition.ReconhecedorDeForma
import br.edu.ufersa.cacaformas.recognition.ReconhecedorMagicTouch
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** [ESGOTOU] é a fase encerrada sem acerto, depois da última tentativa permitida. */
enum class Etapa { AGUARDANDO_FOTO, ANALISANDO, ACERTOU, ERROU, ESGOTOU }

data class JogoUiState(
    val mundoId: String,
    val nomeDoMundo: String,
    val numeroDaFase: Int,
    val totalDeFases: Int,
    val formaAlvo: TipoForma,
    val tentativas: Int,
    val etapa: Etapa,
    val estrelas: Int,
    val concluida: Boolean,
    val dicasAdiantadas: Int = 0,
) {
    val tentativasRestantes: Int get() = Fase.MAXIMO_DE_TENTATIVAS - tentativas

    /** Cada foto recusada conta como um erro; o acerto encerra a fase antes de importar. */
    val nivelDeDica: NivelDeDica get() = Dicas.nivel(erros = tentativas, adiantadas = dicasAdiantadas)

    val dica: String? get() = Dicas.texto(nivelDeDica, mundoId, formaAlvo)

    val podePedirDica: Boolean
        get() = nivelDeDica != NivelDeDica.EXEMPLO &&
            (etapa == Etapa.AGUARDANDO_FOTO || etapa == Etapa.ERROU)
}

/**
 * Recebe cada foto analisada junto com a forma pedida e a resposta do reconhecedor. Serve para
 * guardar as tentativas reais das sessões e calibrar o reconhecimento depois.
 */
typealias RegistroDeTentativa = (foto: Bitmap, alvo: TipoForma, resposta: FormaGeometrica?) -> Unit

/** Recebe a foto do acerto e a rotação que a deixa de pé, para o participante revê-la depois. */
typealias GuardaDaFotoDoAcerto = (foto: Bitmap, rotacao: Int) -> Unit

/**
 * Conduz uma única fase da trilha, que pede uma única forma e aceita até
 * [Fase.MAXIMO_DE_TENTATIVAS] tentativas antes de seguir adiante.
 */
class JogoViewModel(
    private val jogador: Jogador,
    private val mundo: Mundo,
    private val indice: Int,
    private val reconhecedor: ReconhecedorDeForma,
    private val repositorio: RepositorioDeProgresso? = null,
    private val dispatcherDeTrabalho: CoroutineDispatcher = Dispatchers.Default,
    private val registrarTentativa: RegistroDeTentativa = { _, _, _ -> },
    private val guardarFotoDoAcerto: GuardaDaFotoDoAcerto = { _, _ -> },
) : ViewModel() {
    private val fase = mundo.fase(indice)
    private val partida = novaPartida()
    private val _estado = MutableStateFlow(estadoInicial())
    val estado: StateFlow<JogoUiState> = _estado.asStateFlow()

    fun aoCapturarFoto(foto: Bitmap, rotacao: Int = 0) {
        if (_estado.value.etapa != Etapa.AGUARDANDO_FOTO) return
        _estado.update { it.copy(etapa = Etapa.ANALISANDO) }
        viewModelScope.launch {
            val identificada = withContext(dispatcherDeTrabalho) {
                reconhecedor.identificarForma(foto).also { registrarTentativa(foto, fase.forma, it) }
            }
            val tentativas = _estado.value.tentativas + 1
            val acertou = identificada != null && partida.registrarResposta(identificada)
            when {
                acertou -> {
                    // A foto vem antes das estrelas: quando a trilha atualizar, ela já existe.
                    withContext(dispatcherDeTrabalho) { guardarFotoDoAcerto(foto, rotacao) }
                    encerrar(tentativas, Etapa.ACERTOU, Estrelas.porTentativas(tentativas))
                }
                tentativas >= Fase.MAXIMO_DE_TENTATIVAS -> encerrar(tentativas, Etapa.ESGOTOU, estrelas = 0)
                else -> _estado.update { it.copy(tentativas = tentativas, etapa = Etapa.ERROU) }
            }
        }
    }

    fun aoFalharCaptura() {
        _estado.update { it.copy(etapa = Etapa.AGUARDANDO_FOTO) }
    }

    fun tentarNovamente() {
        if (_estado.value.etapa != Etapa.ERROU) return
        _estado.update { it.copy(etapa = Etapa.AGUARDANDO_FOTO) }
    }

    /** O facilitador adianta um nível de dica sem gastar uma tentativa do participante. */
    fun pedirDica() {
        _estado.update {
            if (it.podePedirDica) it.copy(dicasAdiantadas = it.nivelDeDica.ordinal + 1) else it
        }
    }

    /**
     * Uma fase sem acerto também fica registrada, com zero estrelas, para que a trilha mostre que
     * ela já foi jogada e convide para a seguinte.
     */
    private suspend fun encerrar(tentativas: Int, etapa: Etapa, estrelas: Int) {
        partida.finalizar()
        repositorio?.registrarEstrelas(jogador.id, fase.id, estrelas)
        _estado.update {
            it.copy(tentativas = tentativas, etapa = etapa, estrelas = estrelas, concluida = true)
        }
    }

    private fun novaPartida(): PartidaIndividual = PartidaIndividual(
        id = UUID.randomUUID().toString(),
        jogador = jogador,
        formas = listOf(FormaGeometrica(fase.forma)),
    )

    private fun estadoInicial() = JogoUiState(
        mundoId = mundo.id,
        nomeDoMundo = mundo.nome,
        numeroDaFase = fase.numero,
        totalDeFases = mundo.fases.size,
        formaAlvo = fase.forma,
        tentativas = 0,
        etapa = Etapa.AGUARDANDO_FOTO,
        estrelas = 0,
        concluida = false,
    )

    override fun onCleared() {
        (reconhecedor as? AutoCloseable)?.close()
    }

    companion object {
        fun fabrica(jogador: Jogador, mundoId: String, indice: Int) = viewModelFactory {
            initializer {
                val contexto = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                val faseId = CatalogoDeMundos.porId(mundoId).fase(indice).id
                val fotos = RepositorioDeFotos(contexto)
                JogoViewModel(
                    jogador = jogador,
                    mundo = CatalogoDeMundos.porId(mundoId),
                    indice = indice,
                    reconhecedor = ReconhecedorMagicTouch(contexto),
                    repositorio = RepositorioDeProgresso(contexto),
                    registrarTentativa = { foto, alvo, resposta ->
                        FotosDeDiagnostico.salvar(contexto, foto, alvo, resposta?.tipo)
                    },
                    guardarFotoDoAcerto = { foto, rotacao -> fotos.guardar(jogador.id, faseId, foto, rotacao) },
                )
            }
        }
    }
}
