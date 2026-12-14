package br.edu.ufersa.cacaformas.ui.trilha

import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrilhaUiStateTest {
    private val mundo = CatalogoDeMundos.SALA_DE_AULA

    /** Nulo é fase nunca jogada; zero é fase jogada até a última tentativa sem acerto. */
    private fun trilha(vararg estrelas: Int?) = TrilhaUiState(
        mundo = mundo,
        fases = mundo.fases.mapIndexed { indice, fase -> FaseNaTrilha(fase, estrelas[indice]) },
    )

    @Test
    fun trilhaIntocadaComecaNaPrimeiraFase() {
        val trilha = trilha(null, null, null, null)

        assertEquals(0, trilha.indiceAtual)
        assertFalse(trilha.percorrida)
    }

    @Test
    fun aVezEDaPrimeiraFaseAindaNaoJogada() {
        val trilha = trilha(3, 2, null, null)

        assertEquals(2, trilha.indiceAtual)
    }

    @Test
    fun faseJogadaSemAcertoNaoPrendeAVez() {
        val trilha = trilha(3, 0, null, null)

        assertEquals(2, trilha.indiceAtual)
        assertTrue(trilha.fases[1].jogada)
        assertFalse(trilha.fases[1].vencida)
    }

    @Test
    fun umaFasePuladaContinuaSendoAProxima() {
        val trilha = trilha(null, 3, 3, 3)

        assertEquals(0, trilha.indiceAtual)
        assertFalse(trilha.percorrida)
    }

    @Test
    fun trilhaComFaseSemAcertoChegaAoFimSemTerEncontradoTudo() {
        val trilha = trilha(3, 0, 2, 1)

        assertTrue(trilha.percorrida)
        assertFalse(trilha.todasEncontradas)
        assertEquals(-1, trilha.indiceAtual)
    }

    @Test
    fun oTotalSomaAsEstrelasDeTodasAsFases() {
        val trilha = trilha(3, 0, 2, null)

        assertEquals(5, trilha.totalDeEstrelas)
        assertEquals(mundo.fases.size * Estrelas.MAXIMO, trilha.maximoDeEstrelas)
    }

    @Test
    fun comodoSoFechaCompletoQuandoTodasAsFormasForamEncontradas() {
        val trilha = trilha(1, Estrelas.MAXIMO, 2, 1)

        assertTrue(trilha.percorrida)
        assertTrue(trilha.todasEncontradas)
    }
}
