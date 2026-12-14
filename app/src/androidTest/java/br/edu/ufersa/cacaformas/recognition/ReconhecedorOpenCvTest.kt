package br.edu.ufersa.cacaformas.recognition

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReconhecedorOpenCvTest {
    private val reconhecedor = ReconhecedorOpenCv()

    private fun imagem(desenhar: (Canvas, Paint) -> Unit): Bitmap {
        val bitmap = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val tinta = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        desenhar(canvas, tinta)
        return bitmap
    }

    @Test
    fun reconheceRetangulo() {
        val foto = imagem { canvas, tinta -> canvas.drawRect(120f, 160f, 520f, 320f, tinta) }

        assertEquals(FormaGeometrica(TipoForma.RETANGULO), reconhecedor.identificarForma(foto))
    }

    @Test
    fun reconheceQuadrado() {
        val foto = imagem { canvas, tinta -> canvas.drawRect(200f, 100f, 440f, 340f, tinta) }

        assertEquals(FormaGeometrica(TipoForma.QUADRADO), reconhecedor.identificarForma(foto))
    }

    @Test
    fun reconheceCirculo() {
        val foto = imagem { canvas, tinta -> canvas.drawCircle(320f, 240f, 140f, tinta) }

        assertEquals(FormaGeometrica(TipoForma.CIRCULO), reconhecedor.identificarForma(foto))
    }

    @Test
    fun reconheceTriangulo() {
        val foto = imagem { canvas, tinta ->
            val triangulo = Path().apply {
                moveTo(320f, 80f)
                lineTo(500f, 400f)
                lineTo(140f, 400f)
                close()
            }
            canvas.drawPath(triangulo, tinta)
        }

        assertEquals(FormaGeometrica(TipoForma.TRIANGULO), reconhecedor.identificarForma(foto))
    }

    @Test
    fun imagemSemFormasNaoEReconhecida() {
        assertNull(reconhecedor.identificarForma(imagem { _, _ -> }))
    }
}
