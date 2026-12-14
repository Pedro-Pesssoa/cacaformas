package br.edu.ufersa.cacaformas.ui.game

import android.graphics.Bitmap
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.domain.model.Fase
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.NivelDeDica
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.recognition.ReconhecedorDeForma
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito

class JogoViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val mundo = CatalogoDeMundos.SALA
    private val jogador = Jogador("j1", "Ana")

    /** O reconhecedor de verdade depende do Android, então aqui ele é substituído por um de mentira. */
    private class ReconhecedorFalso(var resposta: FormaGeometrica?) : ReconhecedorDeForma {
        override fun identificarForma(imagem: Bitmap): FormaGeometrica? = resposta
    }

    @Before
    fun instalarDispatcher() = Dispatchers.setMain(dispatcher)

    @After
    fun removerDispatcher() = Dispatchers.resetMain()

    private fun viewModel(resposta: FormaGeometrica? = null, indice: Int = 0) = JogoViewModel(
        jogador = jogador,
        mundo = mundo,
        indice = indice,
        reconhecedor = ReconhecedorFalso(resposta),
        dispatcherDeTrabalho = dispatcher,
    )

    @Test
    fun aFasePedeAFormaDaquelaPosicaoDaTrilha() {
        val estado = viewModel(indice = 1).estado.value

        assertEquals(mundo.fase(1).forma, estado.formaAlvo)
        assertEquals(2, estado.numeroDaFase)
        assertEquals(mundo.fases.size, estado.totalDeFases)
    }

    @Test
    fun aFaseComecaSemDica() {
        val estado = viewModel().estado.value

        assertEquals(NivelDeDica.PEDIDO, estado.nivelDeDica)
        assertNull(estado.dica)
    }

    @Test
    fun cadaErroTrazUmaDicaMaior() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = null)

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()
        assertEquals(NivelDeDica.CARACTERISTICA, viewModel.estado.value.nivelDeDica)

        viewModel.tentarNovamente()
        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()
        assertEquals(NivelDeDica.EXEMPLO, viewModel.estado.value.nivelDeDica)
    }

    @Test
    fun oFacilitadorAdiantaADicaSemGastarTentativa() {
        val viewModel = viewModel()

        viewModel.pedirDica()
        assertEquals(NivelDeDica.CARACTERISTICA, viewModel.estado.value.nivelDeDica)
        viewModel.pedirDica()
        assertEquals(NivelDeDica.EXEMPLO, viewModel.estado.value.nivelDeDica)
        viewModel.pedirDica()

        val estado = viewModel.estado.value
        assertEquals(NivelDeDica.EXEMPLO, estado.nivelDeDica)
        assertEquals(0, estado.tentativas)
        assertFalse(estado.podePedirDica)
    }

    @Test
    fun dicaAdiantadaContinuaDepoisDoErro() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = null)
        viewModel.pedirDica()
        viewModel.pedirDica()

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        assertEquals(NivelDeDica.EXEMPLO, viewModel.estado.value.nivelDeDica)
    }

    @Test
    fun acertarDePrimeiraConcluiAFaseComTodasAsEstrelas() = runTest(dispatcher) {
        val alvo = FormaGeometrica(mundo.fase(0).forma)
        val viewModel = viewModel(resposta = alvo)

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        val estado = viewModel.estado.value
        assertEquals(Etapa.ACERTOU, estado.etapa)
        assertEquals(Estrelas.MAXIMO, estado.estrelas)
        assertTrue(estado.concluida)
    }

    @Test
    fun formaNaoReconhecidaMostraErroSemConcluirAFase() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = null)

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        val estado = viewModel.estado.value
        assertEquals(Etapa.ERROU, estado.etapa)
        assertEquals(1, estado.tentativas)
        assertFalse(estado.concluida)
    }

    @Test
    fun cadaTentativaErradaReduzAsEstrelasDaFase() = runTest(dispatcher) {
        val reconhecedor = ReconhecedorFalso(FormaGeometrica(TipoForma.TRIANGULO))
        val viewModel = JogoViewModel(jogador, mundo, 0, reconhecedor, dispatcherDeTrabalho = dispatcher)

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()
        viewModel.tentarNovamente()
        reconhecedor.resposta = FormaGeometrica(mundo.fase(0).forma)
        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        val estado = viewModel.estado.value
        assertEquals(2, estado.tentativas)
        assertEquals(2, estado.estrelas)
    }

    @Test
    fun acertarNaTerceiraTentativaRendeUmaEstrela() = runTest(dispatcher) {
        val reconhecedor = ReconhecedorFalso(null)
        val viewModel = JogoViewModel(jogador, mundo, 0, reconhecedor, dispatcherDeTrabalho = dispatcher)

        repeat(2) {
            viewModel.aoCapturarFoto(bitmapVazio())
            testScheduler.advanceUntilIdle()
            viewModel.tentarNovamente()
        }
        reconhecedor.resposta = FormaGeometrica(mundo.fase(0).forma)
        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        val estado = viewModel.estado.value
        assertEquals(Etapa.ACERTOU, estado.etapa)
        assertEquals(1, estado.estrelas)
    }

    @Test
    fun aTerceiraFalhaEncerraAFaseSemEstrela() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = null)

        repeat(Fase.MAXIMO_DE_TENTATIVAS) {
            viewModel.aoCapturarFoto(bitmapVazio())
            testScheduler.advanceUntilIdle()
            viewModel.tentarNovamente()
        }

        val estado = viewModel.estado.value
        assertEquals(Etapa.ESGOTOU, estado.etapa)
        assertEquals(0, estado.estrelas)
        assertEquals(0, estado.tentativasRestantes)
        assertTrue(estado.concluida)
    }

    @Test
    fun depoisDeEncerradaAFaseNaoAceitaMaisFotos() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = null)
        repeat(Fase.MAXIMO_DE_TENTATIVAS) {
            viewModel.aoCapturarFoto(bitmapVazio())
            testScheduler.advanceUntilIdle()
            viewModel.tentarNovamente()
        }

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        assertEquals(Fase.MAXIMO_DE_TENTATIVAS, viewModel.estado.value.tentativas)
    }

    @Test
    fun cadaTentativaFicaRegistradaComAFormaPedidaEAResposta() = runTest(dispatcher) {
        val registradas = mutableListOf<Pair<TipoForma, FormaGeometrica?>>()
        val resposta = FormaGeometrica(TipoForma.TRIANGULO)
        val viewModel = JogoViewModel(
            jogador = jogador,
            mundo = mundo,
            indice = 0,
            reconhecedor = ReconhecedorFalso(resposta),
            dispatcherDeTrabalho = dispatcher,
            registrarTentativa = { _, alvo, identificada -> registradas += alvo to identificada },
        )

        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        assertEquals(listOf(mundo.fase(0).forma to resposta), registradas)
    }

    @Test
    fun aFotoDoAcertoEGuardadaComARotacaoDaCamera() = runTest(dispatcher) {
        val guardadas = mutableListOf<Pair<Bitmap, Int>>()
        val foto = bitmapVazio()
        val viewModel = JogoViewModel(
            jogador = jogador,
            mundo = mundo,
            indice = 0,
            reconhecedor = ReconhecedorFalso(FormaGeometrica(mundo.fase(0).forma)),
            dispatcherDeTrabalho = dispatcher,
            guardarFotoDoAcerto = { imagem, rotacao -> guardadas += imagem to rotacao },
        )

        viewModel.aoCapturarFoto(foto, rotacao = 90)
        testScheduler.advanceUntilIdle()

        assertEquals(listOf(foto to 90), guardadas)
    }

    @Test
    fun fotoDeTentativaErradaNaoEGuardada() = runTest(dispatcher) {
        var guardadas = 0
        val viewModel = JogoViewModel(
            jogador = jogador,
            mundo = mundo,
            indice = 0,
            reconhecedor = ReconhecedorFalso(null),
            dispatcherDeTrabalho = dispatcher,
            guardarFotoDoAcerto = { _, _ -> guardadas++ },
        )

        repeat(Fase.MAXIMO_DE_TENTATIVAS) {
            viewModel.aoCapturarFoto(bitmapVazio())
            testScheduler.advanceUntilIdle()
            viewModel.tentarNovamente()
        }

        assertEquals(0, guardadas)
    }

    @Test
    fun fotoTiradaDuranteAAnaliseEIgnorada() = runTest(dispatcher) {
        val viewModel = viewModel(resposta = FormaGeometrica(mundo.fase(0).forma))

        viewModel.aoCapturarFoto(bitmapVazio())
        viewModel.aoCapturarFoto(bitmapVazio())
        testScheduler.advanceUntilIdle()

        assertEquals(1, viewModel.estado.value.tentativas)
    }

    /** O ViewModel só repassa a foto ao reconhecedor, então basta uma instância de mentira. */
    private fun bitmapVazio(): Bitmap = Mockito.mock(Bitmap::class.java)
}
