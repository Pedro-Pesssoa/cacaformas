package br.edu.ufersa.cacaformas.ui.ranking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.ufersa.cacaformas.data.RepositorioDeJogadores
import br.edu.ufersa.cacaformas.data.RepositorioDeProgresso
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.domain.model.Mundo
import br.edu.ufersa.cacaformas.domain.model.PosicaoNoRanking
import br.edu.ufersa.cacaformas.domain.model.Ranking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class RankingUiState(
    val mundo: Mundo,
    val posicoes: List<PosicaoNoRanking>,
    val carregado: Boolean = true,
) {
    val totalDoGrupo: Int get() = posicoes.sumOf { it.estrelas }

    val maximoPorPessoa: Int get() = mundo.fases.size * Estrelas.MAXIMO
}

class RankingViewModel(
    mundoInicial: Mundo,
    jogadores: RepositorioDeJogadores,
    progresso: RepositorioDeProgresso,
) : ViewModel() {

    private val mundo = MutableStateFlow(mundoInicial)

    val estado: StateFlow<RankingUiState> = combine(mundo, jogadores.jogadores, progresso.estrelasDeTodos) { mundo, lista, estrelas ->
        RankingUiState(mundo, Ranking.doMundo(mundo, lista, estrelas))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RankingUiState(mundoInicial, emptyList(), carregado = false),
    )

    fun escolherMundo(novo: Mundo) {
        mundo.value = novo
    }

    companion object {
        fun fabrica(mundoId: String) = viewModelFactory {
            initializer {
                val contexto = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                RankingViewModel(
                    mundoInicial = CatalogoDeMundos.porId(mundoId),
                    jogadores = RepositorioDeJogadores(contexto),
                    progresso = RepositorioDeProgresso(contexto),
                )
            }
        }
    }
}
