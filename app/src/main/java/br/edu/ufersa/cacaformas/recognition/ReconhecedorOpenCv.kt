package br.edu.ufersa.cacaformas.recognition

import android.graphics.Bitmap
import android.util.Log
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min

class ReconhecedorOpenCv : ReconhecedorDeForma {

    init {
        check(OpenCVLoader.initLocal()) { "Não foi possível carregar o OpenCV" }
    }

    override fun identificarForma(imagem: Bitmap): FormaGeometrica? {
        val colorida = Mat()
        val reduzida = Mat()
        val cinza = Mat()
        val bordas = Mat()
        val hierarquia = Mat()
        val contornos = mutableListOf<MatOfPoint>()
        try {
            Utils.bitmapToMat(imagem, colorida)
            val escala = LADO_MAXIMO_PX.toDouble() / max(colorida.cols(), colorida.rows())
            if (escala < 1.0) {
                Imgproc.resize(colorida, reduzida, Size(), escala, escala, Imgproc.INTER_AREA)
            } else {
                colorida.copyTo(reduzida)
            }

            Imgproc.cvtColor(reduzida, cinza, Imgproc.COLOR_RGBA2GRAY)
            Imgproc.GaussianBlur(cinza, cinza, Size(5.0, 5.0), 0.0)
            Imgproc.Canny(cinza, bordas, CANNY_LIMIAR_BAIXO, CANNY_LIMIAR_ALTO)
            val nucleo = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(3.0, 3.0))
            Imgproc.dilate(bordas, bordas, nucleo)
            nucleo.release()
            Imgproc.findContours(bordas, contornos, hierarquia, Imgproc.RETR_LIST, Imgproc.CHAIN_APPROX_SIMPLE)

            val areaTotal = reduzida.cols().toDouble() * reduzida.rows()
            val candidatos = contornos
                .map { it to Imgproc.contourArea(it) }
                .filter { (_, area) -> area in areaTotal * FRACAO_AREA_MINIMA..areaTotal * FRACAO_AREA_MAXIMA }
                .sortedByDescending { (_, area) -> area }
            Log.d(TAG, "imagem=${reduzida.cols()}x${reduzida.rows()} contornos=${contornos.size} candidatos=${candidatos.size}")

            val tipos = candidatos.mapIndexed { indice, (contorno, area) ->
                val medidas = medir(contorno, area)
                val tipo = medidas?.let(ClassificadorDeContorno::classificar)
                if (indice < MAX_CANDIDATOS_NO_LOG) {
                    Log.d(TAG, "#$indice area=${"%.1f".format(100 * area / areaTotal)}% $medidas -> $tipo")
                }
                tipo
            }
            val escolhido = tipos.firstNotNullOfOrNull { it }
            Log.d(TAG, "escolhido=$escolhido")
            return escolhido?.let { FormaGeometrica(it) }
        } finally {
            listOf(colorida, reduzida, cinza, bordas, hierarquia).forEach { it.release() }
            contornos.forEach { it.release() }
        }
    }

    private fun medir(contorno: MatOfPoint, area: Double): MedidasDoContorno? {
        val pontos = MatOfPoint2f(*contorno.toArray())
        val aproximado = MatOfPoint2f()
        val aproximadoInteiro = MatOfPoint()
        try {
            val perimetro = Imgproc.arcLength(pontos, true)
            if (perimetro == 0.0) return null

            Imgproc.approxPolyDP(pontos, aproximado, EPSILON_DO_PERIMETRO * perimetro, true)
            aproximado.convertTo(aproximadoInteiro, CvType.CV_32S)

            val caixa = Imgproc.minAreaRect(pontos).size
            val maior = max(caixa.width, caixa.height)
            val menor = min(caixa.width, caixa.height)

            return MedidasDoContorno(
                vertices = aproximado.total().toInt(),
                convexo = Imgproc.isContourConvex(aproximadoInteiro),
                circularidade = 4 * PI * area / (perimetro * perimetro),
                proporcao = if (maior == 0.0) 0.0 else menor / maior,
            )
        } finally {
            pontos.release()
            aproximado.release()
            aproximadoInteiro.release()
        }
    }

    private companion object {
        const val TAG = "ReconhecedorOpenCv"
        const val MAX_CANDIDATOS_NO_LOG = 8
        const val LADO_MAXIMO_PX = 640
        const val CANNY_LIMIAR_BAIXO = 50.0
        const val CANNY_LIMIAR_ALTO = 150.0
        const val EPSILON_DO_PERIMETRO = 0.02
        const val FRACAO_AREA_MINIMA = 0.05
        const val FRACAO_AREA_MAXIMA = 0.95
    }
}
