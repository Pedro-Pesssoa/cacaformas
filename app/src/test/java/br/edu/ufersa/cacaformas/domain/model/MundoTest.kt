package br.edu.ufersa.cacaformas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MundoTest {

    private val sala = Mundo("sala", "Sala", listOf(TipoForma.CIRCULO, TipoForma.RETANGULO))

    @Test
    fun cadaFormaDoComodoViraUmaFaseDaTrilha() {
        assertEquals(2, sala.fases.size)
        assertEquals(listOf(TipoForma.CIRCULO, TipoForma.RETANGULO), sala.fases.map { it.forma })
    }

    @Test
    fun asFasesSaoNumeradasNaOrdemDaTrilha() {
        assertEquals(listOf(1, 2), sala.fases.map { it.numero })
        assertEquals(listOf("sala_0", "sala_1"), sala.fases.map { it.id })
    }

    @Test
    fun aProximaFaseSegueAAtual() {
        assertEquals(sala.fase(1), sala.proximaDepoisDe(0))
    }

    @Test
    fun aUltimaFaseNaoTemProxima() {
        assertNull(sala.proximaDepoisDe(sala.fases.lastIndex))
    }

    @Test(expected = IllegalArgumentException::class)
    fun exigeAoMenosUmaForma() {
        Mundo("vazio", "Vazio", emptyList())
    }

    @Test
    fun oCatalogoEncontraCadaMundoPeloId() {
        CatalogoDeMundos.todos.forEach { mundo ->
            assertEquals(mundo, CatalogoDeMundos.porId(mundo.id))
        }
    }

    @Test
    fun asTrilhasCrescemDeUmMundoParaOOutro() {
        val tamanhos = CatalogoDeMundos.todos.map { it.fases.size }

        assertEquals(tamanhos.sorted(), tamanhos)
    }
}
