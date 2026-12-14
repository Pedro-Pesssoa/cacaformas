package br.edu.ufersa.cacaformas.ui.voz

import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FalasTest {

    @Test
    fun oPedidoDizAFormaComArtigo() {
        assertEquals("Procure um círculo", TipoForma.CIRCULO.pedidoFalado())
    }

    @Test
    fun oIncentivoMudaNaUltimaTentativa() {
        val primeiraFalha = falaDeErro(TipoForma.CIRCULO, tentativasRestantes = 2)
        val ultimaChance = falaDeErro(TipoForma.CIRCULO, tentativasRestantes = 1)

        assertNotEquals(primeiraFalha, ultimaChance)
        assertTrue(ultimaChance.contains("outro objeto"))
        assertTrue(ultimaChance.contains("um círculo"))
    }

    @Test
    fun aVozChamaOParticipantePeloNome() {
        assertEquals("Muito bem, Ana! Você achou um círculo.", falaDeAcerto(TipoForma.CIRCULO, "Ana"))
        assertEquals("Oi, Ana! Onde você está agora?", saudacao("Ana"))
        assertTrue(falaDeErro(TipoForma.CIRCULO, tentativasRestantes = 2, nome = "Ana").startsWith("Que pena, Ana,"))
        assertTrue(falaSemAcerto(haProximaForma = true, nome = "Ana").startsWith("Tudo bem, Ana,"))
    }

    @Test
    fun semNomeAFraseContinuaNatural() {
        assertEquals("Muito bem! Você achou um círculo.", falaDeAcerto(TipoForma.CIRCULO, nome = null))
        assertEquals("Muito bem! Você achou um círculo.", falaDeAcerto(TipoForma.CIRCULO, nome = " "))
    }

    @Test
    fun oResumoFalaOTotalComPluralCerto() {
        assertEquals("Parabéns, Ana! Você ganhou 5 estrelas na trilha da sala.", falaDoResumo("Ana", "Sala", 5))
        assertEquals("Parabéns, Ana! Você ganhou uma estrela na trilha da sala.", falaDoResumo("Ana", "Sala", 1))
    }

    @Test
    fun oResumoSemEstrelasNaoFalaEmZero() {
        val fala = falaDoResumo("Ana", "Cozinha", 0)

        assertEquals("Você chegou ao fim da trilha da cozinha, Ana.", fala)
    }

    @Test
    fun aFotoAmpliadaLigaOObjetoAForma() {
        assertEquals("Esse objeto tem a forma de um triângulo.", falaDaFoto(TipoForma.TRIANGULO))
    }

    @Test
    fun oRankingComecaPeloTotalDoGrupo() {
        assertEquals("Juntos, vocês ganharam 14 estrelas na trilha da sala.", falaDoRanking("Sala", 4, 14))
        assertEquals("Até agora, só uma pessoa jogou a trilha da sala.", falaDoRanking("Sala", 1, 1))
        assertEquals("Ninguém jogou a trilha da cozinha ainda.", falaDoRanking("Cozinha", 0, 0))
    }

    @Test
    fun tocarNumNomeDizAsEstrelasDaPessoa() {
        assertEquals("Ana, 5 estrelas.", falaDaPosicao("Ana", 5))
        assertEquals("Bruno, uma estrela.", falaDaPosicao("Bruno", 1))
        assertEquals("Carla, nenhuma estrela.", falaDaPosicao("Carla", 0))
    }

    @Test
    fun semAcertoSoAnunciaAProximaFormaQuandoElaExiste() {
        assertTrue(falaSemAcerto(haProximaForma = true).contains("próxima forma"))
        assertTrue(!falaSemAcerto(haProximaForma = false).contains("próxima forma"))
    }
}
