package br.edu.ufersa.cacaformas.recognition

import android.graphics.BitmapFactory
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.opencv.android.OpenCVLoader

/**
 * Mede os reconhecedores contra fotos reais tiradas no teste de campo, com o gabarito conferido à mão.
 */
class ComparacaoDeReconhecedoresTest {

    private val contexto = InstrumentationRegistry.getInstrumentation().targetContext
    private val contextoDeTeste = InstrumentationRegistry.getInstrumentation().context
    private val gabarito = mapOf(
        "01" to TipoForma.CIRCULO,
        "02" to TipoForma.CIRCULO,
        "03" to TipoForma.CIRCULO,
        "04" to TipoForma.QUADRADO,
        "05" to TipoForma.QUADRADO,
        "06" to TipoForma.RETANGULO,
        "07" to TipoForma.RETANGULO,
        "08" to TipoForma.RETANGULO,
        "09" to TipoForma.RETANGULO,
        "10" to TipoForma.RETANGULO,
        "11" to TipoForma.TRIANGULO,
        "12" to TipoForma.TRIANGULO,
    )

    @Test
    fun aSegmentacaoAcertaAMaioriaDasFotosReais() {
        val arquivos = contextoDeTeste.assets.list("fotos").orEmpty().sorted()
        assumeTrue(
            "As fotos de calibração não são versionadas por conterem imagens pessoais. Veja o README.",
            arquivos.isNotEmpty(),
        )
        assumeTrue(
            "O modelo de segmentação não está em app/src/main/assets/modelos. Veja o README.",
            contexto.assets.list("modelos").orEmpty().any { it.endsWith(".task") },
        )
        check(OpenCVLoader.initLocal())
        val bordas = ReconhecedorOpenCv()
        val segmentacao = ReconhecedorMagicTouch(contexto)
        var acertosBordas = 0
        var acertosSegmentacao = 0

        arquivos.forEach { arquivo ->
            val esperado = gabarito.getValue(arquivo.take(2))
            val foto = contextoDeTeste.assets.open("fotos/$arquivo").use(BitmapFactory::decodeStream)

            val porBordas = bordas.identificarForma(foto)?.tipo
            val inicio = System.currentTimeMillis()
            val porSegmentacao = segmentacao.identificarForma(foto)?.tipo
            val duracao = System.currentTimeMillis() - inicio

            if (porBordas == esperado) acertosBordas++
            if (porSegmentacao == esperado) acertosSegmentacao++
            Log.i(TAG, "${arquivo.take(2)} esperado=$esperado bordas=$porBordas segmentacao=$porSegmentacao (${duracao}ms)")
        }
        segmentacao.close()
        Log.i(TAG, "TOTAL de ${arquivos.size}: bordas=$acertosBordas segmentacao=$acertosSegmentacao")

        assertTrue(
            "A segmentação deveria acertar ao menos 10 das ${arquivos.size} fotos, mas acertou $acertosSegmentacao",
            acertosSegmentacao >= 10,
        )
    }

    private companion object {
        const val TAG = "Comparacao"
    }
}
