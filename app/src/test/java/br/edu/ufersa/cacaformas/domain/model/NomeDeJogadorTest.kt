package br.edu.ufersa.cacaformas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NomeDeJogadorTest {

    @Test
    fun espacosSobrandoSaoRemovidos() {
        assertEquals("Maria Eduarda", NomeDeJogador.normalizar("  Maria   Eduarda "))
    }

    @Test
    fun nomeEmBrancoNaoServe() {
        assertEquals(ProblemaNoNome.VAZIO, NomeDeJogador.problema("   ", emptyList()))
    }

    @Test
    fun nomeMuitoLongoNaoServe() {
        val longo = "a".repeat(NomeDeJogador.TAMANHO_MAXIMO + 1)

        assertEquals(ProblemaNoNome.LONGO_DEMAIS, NomeDeJogador.problema(longo, emptyList()))
    }

    @Test
    fun nomeRepetidoNaoServeMesmoComOutraCaixa() {
        assertEquals(ProblemaNoNome.REPETIDO, NomeDeJogador.problema(" ana ", listOf("Ana", "Bruno")))
    }

    @Test
    fun nomeNovoServe() {
        assertNull(NomeDeJogador.problema("Carla", listOf("Ana", "Bruno")))
    }
}
