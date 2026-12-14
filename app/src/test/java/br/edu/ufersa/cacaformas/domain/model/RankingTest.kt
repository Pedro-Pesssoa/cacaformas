package br.edu.ufersa.cacaformas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RankingTest {
    private val sala = CatalogoDeMundos.SALA
    private val ana = Jogador("ana", "Ana")
    private val bruno = Jogador("bruno", "Bruno")
    private val carla = Jogador("carla", "Carla")

    /** Na ordem alfabética, como o repositório entrega. */
    private val todos = listOf(ana, bruno, carla)

    private fun ranking(estrelas: Map<String, Map<String, Int>>) =
        Ranking.doMundo(sala, todos, estrelas).map { Triple(it.posicao, it.jogador.nome, it.estrelas) }

    @Test
    fun quemTemMaisEstrelasVemPrimeiro() {
        val resultado = ranking(
            mapOf(
                "ana" to mapOf("sala_0" to 1, "sala_1" to 1),
                "bruno" to mapOf("sala_0" to 3, "sala_1" to 3),
                "carla" to mapOf("sala_0" to 2),
            ),
        )

        assertEquals(listOf(Triple(1, "Bruno", 6), Triple(2, "Ana", 2), Triple(2, "Carla", 2)), resultado)
    }

    @Test
    fun empateDivideAPosicaoEPulaAProxima() {
        val resultado = ranking(
            mapOf(
                "ana" to mapOf("sala_0" to 3),
                "bruno" to mapOf("sala_0" to 3),
                "carla" to mapOf("sala_0" to 1),
            ),
        )

        assertEquals(listOf(1, 1, 3), resultado.map { it.first })
    }

    @Test
    fun soEntraQuemJogouAlgumaFaseDoComodo() {
        val resultado = ranking(
            mapOf(
                "ana" to mapOf("sala_0" to 2),
                "bruno" to mapOf("cozinha_0" to 3),
            ),
        )

        assertEquals(listOf("Ana"), resultado.map { it.second })
    }

    @Test
    fun faseJogadaSemAcertoContaParaEntrarComZero() {
        val resultado = ranking(mapOf("carla" to mapOf("sala_1" to 0)))

        assertEquals(listOf(Triple(1, "Carla", 0)), resultado)
    }

    @Test
    fun estrelasDeOutroComodoNaoSomam() {
        val resultado = ranking(mapOf("ana" to mapOf("sala_0" to 1, "cozinha_0" to 3, "cozinha_1" to 3)))

        assertEquals(1, resultado.single().third)
    }

    @Test
    fun ninguemJogouDaListaVazia() {
        assertTrue(ranking(emptyMap()).isEmpty())
    }
}
