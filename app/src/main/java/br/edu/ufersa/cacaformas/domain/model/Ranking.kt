package br.edu.ufersa.cacaformas.domain.model

data class PosicaoNoRanking(val posicao: Int, val jogador: Jogador, val estrelas: Int)

/**
 * Ranqueamento local, entre os participantes cadastrados no mesmo aparelho, sempre dentro de um
 * cômodo: só faz sentido comparar quem percorreu a mesma trilha. Substitui as salas com código e
 * a sincronização online previstas no início, porque o uso real é guiado e num único celular.
 */
object Ranking {

    /**
     * Entra quem jogou ao menos uma fase do cômodo, mesmo sem estrela. Empates dividem a mesma
     * posição (1, 1, 3), para que ninguém fique abaixo de quem fez o mesmo que ele, e dentro do
     * empate vale a ordem em que [jogadores] chegou, que é a alfabética.
     */
    fun doMundo(
        mundo: Mundo,
        jogadores: List<Jogador>,
        estrelasPorJogador: Map<String, Map<String, Int>>,
    ): List<PosicaoNoRanking> {
        val fasesDoMundo = mundo.fases.map { it.id }
        val participantes = jogadores.mapNotNull { jogador ->
            val doJogador = estrelasPorJogador[jogador.id].orEmpty()
            if (fasesDoMundo.none { it in doJogador }) null
            else jogador to fasesDoMundo.sumOf { doJogador[it] ?: 0 }
        }
        val totais = participantes.map { it.second }
        return participantes
            .sortedByDescending { it.second }
            .map { (jogador, estrelas) ->
                PosicaoNoRanking(posicao = 1 + totais.count { it > estrelas }, jogador = jogador, estrelas = estrelas)
            }
    }
}
