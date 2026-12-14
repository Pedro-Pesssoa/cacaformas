package br.edu.ufersa.cacaformas.domain.game

import br.edu.ufersa.cacaformas.domain.model.EstadoPartida
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartidaIndividualTest {
    private val retangulo = FormaGeometrica(TipoForma.RETANGULO)
    private val circulo = FormaGeometrica(TipoForma.CIRCULO)

    private fun novaPartida() =
        PartidaIndividual("p1", Jogador("j1", "Ana"), listOf(retangulo, circulo))

    @Test
    fun comecaEmAndamentoComAPrimeiraForma() {
        val partida = novaPartida()

        assertEquals(EstadoPartida.EM_ANDAMENTO, partida.estado)
        assertEquals(retangulo, partida.formaAtual)
        assertEquals(0, partida.pontuacao)
    }

    @Test
    fun respostaCorretaSomaPontos() {
        val partida = novaPartida()

        assertTrue(partida.registrarResposta(retangulo))
        assertEquals(Partida.PONTOS_POR_ACERTO, partida.pontuacao)
    }

    @Test
    fun respostaIncorretaNaoSomaPontos() {
        val partida = novaPartida()

        assertFalse(partida.registrarResposta(circulo))
        assertEquals(0, partida.pontuacao)
    }

    @Test
    fun avancaPelasFormasEFinalizaQuandoAcabam() {
        val partida = novaPartida()

        assertEquals(circulo, partida.proximaForma())
        assertNull(partida.proximaForma())
        assertEquals(EstadoPartida.FINALIZADA, partida.estado)
    }

    @Test(expected = IllegalStateException::class)
    fun naoAceitaRespostaDepoisDeFinalizada() {
        val partida = novaPartida()
        partida.finalizar()

        partida.registrarResposta(retangulo)
    }

    @Test(expected = IllegalArgumentException::class)
    fun exigeAoMenosUmaForma() {
        PartidaIndividual("p1", Jogador("j1", "Ana"), emptyList())
    }
}
