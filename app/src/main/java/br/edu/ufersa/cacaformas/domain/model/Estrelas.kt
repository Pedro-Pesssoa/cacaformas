package br.edu.ufersa.cacaformas.domain.model

/**
 * Converte o desempenho em estrelas, que comunicam progresso sem exigir leitura de números.
 * Acertar na primeira tentativa vale três, na segunda duas e na terceira uma. Quem não acerta
 * dentro do limite de [Fase.MAXIMO_DE_TENTATIVAS] fica sem estrela naquela fase.
 */
object Estrelas {
    const val MAXIMO = 3

    fun porTentativas(tentativas: Int): Int = when {
        tentativas <= 0 -> 0
        tentativas == 1 -> MAXIMO
        tentativas == 2 -> 2
        else -> 1
    }
}
