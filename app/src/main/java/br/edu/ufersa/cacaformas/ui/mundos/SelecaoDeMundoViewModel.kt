package br.edu.ufersa.cacaformas.ui.mundos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ufersa.cacaformas.data.RepositorioDeProgresso
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Mundo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * [estrelas] acompanha a ordem de [Mundo.fases], uma posição por fase da trilha: nulo para fase
 * nunca jogada, zero para fase jogada sem acerto.
 */
data class MundoNaLista(val mundo: Mundo, val estrelas: List<Int?>) {
    fun vencida(indice: Int): Boolean = (estrelas[indice] ?: 0) > 0
    fun jogada(indice: Int): Boolean = estrelas[indice] != null

    val totalDeFases: Int get() = estrelas.size
    val percorrido: Boolean get() = estrelas.all { it != null }
    val todasEncontradas: Boolean get() = estrelas.all { (it ?: 0) > 0 }
    val iniciado: Boolean get() = estrelas.any { it != null }
}

class SelecaoDeMundoViewModel(jogadorId: String, repositorio: RepositorioDeProgresso) : ViewModel() {

    private fun montar(estrelas: Map<String, Int>) = CatalogoDeMundos.todos.map { mundo ->
        MundoNaLista(mundo, mundo.fases.map { estrelas[it.id] })
    }

    val mundos: StateFlow<List<MundoNaLista>> = repositorio.estrelasDe(jogadorId)
        .map(::montar)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = montar(emptyMap()),
        )

    companion object {
        fun fabrica(jogadorId: String) = viewModelFactory {
            initializer {
                val contexto = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                SelecaoDeMundoViewModel(jogadorId, RepositorioDeProgresso(contexto))
            }
        }
    }
}
