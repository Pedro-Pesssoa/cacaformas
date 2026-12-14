package br.edu.ufersa.cacaformas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class EstrelasTest {

    @Test
    fun faseNaoVencidaNaoTemEstrela() {
        assertEquals(0, Estrelas.porTentativas(0))
    }

    @Test
    fun acertarDePrimeiraRendeTodasAsEstrelas() {
        assertEquals(Estrelas.MAXIMO, Estrelas.porTentativas(1))
    }

    @Test
    fun acertarNaSegundaRendeDuasEstrelas() {
        assertEquals(2, Estrelas.porTentativas(2))
    }

    @Test
    fun acertarDepoisDeMuitasTentativasAindaRendeUmaEstrela() {
        assertEquals(1, Estrelas.porTentativas(3))
        assertEquals(1, Estrelas.porTentativas(12))
    }

    @Test
    fun tentativasNegativasNaoQuebram() {
        assertEquals(0, Estrelas.porTentativas(-1))
    }
}
