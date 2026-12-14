package br.edu.ufersa.cacaformas.ui.trilha

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ufersa.cacaformas.data.RepositorioDeFotos
import br.edu.ufersa.cacaformas.data.RepositorioDeProgresso
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.domain.model.Fase
import br.edu.ufersa.cacaformas.domain.model.Mundo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File

/**
 * [estrelas] é nulo enquanto a fase nunca foi jogada. Zero quer dizer que ela foi jogada até a
 * última tentativa sem acerto, o que conta como trilha percorrida, mas não como forma encontrada.
 * [foto] é a do último acerto, quando houver.
 */
data class FaseNaTrilha(val fase: Fase, val estrelas: Int?, val foto: File? = null) {
    val jogada: Boolean get() = estrelas != null
    val vencida: Boolean get() = (estrelas ?: 0) > 0
}

/** [carregado] separa o estado inicial, ainda vazio, do progresso já lido do aparelho. */
data class TrilhaUiState(val mundo: Mundo, val fases: List<FaseNaTrilha>, val carregado: Boolean = true) {
    /** Primeira fase ainda não jogada, que é onde a trilha convida o jogador a continuar. */
    val indiceAtual: Int = fases.indexOfFirst { !it.jogada }

    val percorrida: Boolean get() = indiceAtual < 0

    val todasEncontradas: Boolean get() = fases.all { it.vencida }

    val totalDeEstrelas: Int get() = fases.sumOf { it.estrelas ?: 0 }

    val maximoDeEstrelas: Int get() = fases.size * Estrelas.MAXIMO
}

class TrilhaViewModel(
    private val jogadorId: String,
    private val mundo: Mundo,
    repositorio: RepositorioDeProgresso,
    private val fotos: RepositorioDeFotos? = null,
) : ViewModel() {

    /** As fotos ficam de fora do estado inicial para não ler arquivos na thread da tela. */
    private fun montar(estrelas: Map<String, Int>, comFotos: Boolean) = TrilhaUiState(
        mundo = mundo,
        fases = mundo.fases.map { fase ->
            FaseNaTrilha(fase, estrelas[fase.id], fotos?.takeIf { comFotos }?.fotoDe(jogadorId, fase.id))
        },
    )

    val estado: StateFlow<TrilhaUiState> = repositorio.estrelasDe(jogadorId)
        .map { estrelas -> montar(estrelas, comFotos = true) }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = montar(emptyMap(), comFotos = false).copy(carregado = false),
        )

    companion object {
        fun fabrica(jogadorId: String, mundoId: String) = viewModelFactory {
            initializer {
                val contexto = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                TrilhaViewModel(
                    jogadorId = jogadorId,
                    mundo = CatalogoDeMundos.porId(mundoId),
                    repositorio = RepositorioDeProgresso(contexto),
                    fotos = RepositorioDeFotos(contexto),
                )
            }
        }
    }
}
