package br.edu.ufersa.cacaformas.ui.jogadores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ufersa.cacaformas.data.RepositorioDeFotos
import br.edu.ufersa.cacaformas.data.RepositorioDeJogadores
import br.edu.ufersa.cacaformas.data.RepositorioDeProgresso
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.NomeDeJogador
import br.edu.ufersa.cacaformas.domain.model.ProblemaNoNome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JogadoresViewModel(
    private val repositorioDeJogadores: RepositorioDeJogadores,
    private val repositorioDeProgresso: RepositorioDeProgresso,
    private val repositorioDeFotos: RepositorioDeFotos,
) : ViewModel() {

    /** Nulo enquanto a lista ainda está sendo lida, para a tela não piscar "ninguém cadastrado". */
    val jogadores: StateFlow<List<Jogador>?> = repositorioDeJogadores.jogadores.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    /**
     * Ao editar, o próprio nome atual não conta como repetido, para permitir corrigir só a caixa
     * ("ana" para "Ana").
     */
    fun problemaNoNome(texto: String, editando: Jogador? = null): ProblemaNoNome? =
        NomeDeJogador.problema(
            texto,
            jogadores.value.orEmpty().filter { it.id != editando?.id }.map { it.nome },
        )

    fun cadastrar(texto: String) {
        if (problemaNoNome(texto) != null) return
        viewModelScope.launch { repositorioDeJogadores.cadastrar(texto) }
    }

    /** Corrige um erro de digitação sem apagar as estrelas e as fotos do participante. */
    fun renomear(jogador: Jogador, texto: String) {
        if (problemaNoNome(texto, editando = jogador) != null) return
        viewModelScope.launch { repositorioDeJogadores.renomear(jogador.id, texto) }
    }

    /** Estrelas e fotos saem junto, para não sobrar nada de alguém que não está mais na lista. */
    fun remover(jogador: Jogador) {
        viewModelScope.launch {
            repositorioDeProgresso.apagarProgressoDe(jogador.id)
            withContext(Dispatchers.IO) { repositorioDeFotos.apagarFotosDe(jogador.id) }
            repositorioDeJogadores.remover(jogador.id)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val contexto = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                JogadoresViewModel(
                    RepositorioDeJogadores(contexto),
                    RepositorioDeProgresso(contexto),
                    RepositorioDeFotos(contexto),
                )
            }
        }
    }
}
