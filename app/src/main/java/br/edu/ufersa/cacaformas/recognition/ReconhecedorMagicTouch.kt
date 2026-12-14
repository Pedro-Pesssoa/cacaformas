package br.edu.ufersa.cacaformas.recognition

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.components.containers.NormalizedKeypoint
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenter
import com.google.mediapipe.tasks.vision.interactivesegmenter.InteractiveSegmenterOptions
import com.google.mediapipe.tasks.vision.interactivesegmenter.Stroke
import org.opencv.android.OpenCVLoader
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfInt
import org.opencv.core.MatOfPoint
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min

/**
 * Isola o objeto apontado pelo centro do enquadramento com o segmentador do MediaPipe e decide a
 * forma pela proporção da área ocupada dentro do menor retângulo, círculo e triângulo que cabem nela.
 */
class ReconhecedorMagicTouch(private val contexto: Context) : ReconhecedorDeForma, AutoCloseable {

    private val segmentador by lazy {
        check(OpenCVLoader.initLocal()) { "Não foi possível carregar o OpenCV" }
        InteractiveSegmenter.createFromOptions(
            contexto,
            InteractiveSegmenterOptions.builder()
                .setBaseOptions(BaseOptions.builder().setModelAssetPath(CAMINHO_DO_MODELO).build())
                .build(),
        )
    }

    override fun identificarForma(imagem: Bitmap): FormaGeometrica? {
        val mascara = segmentar(reduzir(imagem))
        val contorno = maiorContorno(mascara)
        try {
            val medidas = contorno?.let(::medir) ?: return null
            val tipo = ClassificadorPorPreenchimento.classificar(medidas)
            Log.d(TAG, "$medidas -> $tipo")
            return tipo?.let(::FormaGeometrica)
        } finally {
            mascara.release()
            contorno?.release()
        }
    }

    private fun reduzir(imagem: Bitmap): Bitmap {
        val escala = LADO_MAXIMO_PX.toFloat() / max(imagem.width, imagem.height)
        if (escala >= 1f) return imagem
        return Bitmap.createScaledBitmap(imagem, (imagem.width * escala).toInt(), (imagem.height * escala).toInt(), true)
    }

    private fun segmentar(imagem: Bitmap): Mat {
        segmentador.setImage(BitmapImageBuilder(imagem).build())
        val toque = Stroke.builder()
            .setBrushMode(Stroke.BrushMode.POSITIVE)
            .setPoints(listOf(NormalizedKeypoint.create(0.5f, 0.5f)))
            .setCompleted(true)
            .build()
        val saida = segmentador.segment(listOf(toque))
        val largura = saida.width
        val altura = saida.height
        val buffer = ByteBufferExtractor.extract(saida)
        val bytesPorPixel = buffer.capacity() / (largura * altura)

        val mascara = Mat(altura, largura, CvType.CV_8UC1)
        val linha = ByteArray(largura)
        for (y in 0 until altura) {
            for (x in 0 until largura) {
                val indice = (y * largura + x) * bytesPorPixel
                val pertence = when (bytesPorPixel) {
                    4 -> buffer.getFloat(indice) > 0.5f
                    else -> (buffer.get(indice).toInt() and 0xFF) > 127
                }
                linha[x] = if (pertence) 255.toByte() else 0
            }
            mascara.put(y, 0, linha)
        }
        return mascara
    }

    private fun maiorContorno(mascara: Mat): MatOfPoint? {
        val limpa = Mat()
        val nucleo = Imgproc.getStructuringElement(Imgproc.MORPH_ELLIPSE, Size(5.0, 5.0))
        Imgproc.morphologyEx(mascara, limpa, Imgproc.MORPH_OPEN, nucleo)
        Imgproc.morphologyEx(limpa, limpa, Imgproc.MORPH_CLOSE, nucleo)
        val contornos = mutableListOf<MatOfPoint>()
        Imgproc.findContours(limpa, contornos, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
        nucleo.release()
        limpa.release()
        val maior = contornos.maxByOrNull { Imgproc.contourArea(it) }
        contornos.filter { it !== maior }.forEach { it.release() }
        return maior
    }

    private fun medir(contorno: MatOfPoint): MedidasDePreenchimento? {
        val casco = cascoConvexo(contorno)
        val pontos = MatOfPoint2f(*casco.toArray())
        val triangulo = Mat()
        try {
            val area = Imgproc.contourArea(casco)
            if (area <= 0.0) return null

            val caixa = Imgproc.minAreaRect(pontos)
            val areaRetangulo = caixa.size.width * caixa.size.height
            val centro = Point()
            val raio = FloatArray(1)
            Imgproc.minEnclosingCircle(pontos, centro, raio)
            val areaCirculo = PI * raio[0] * raio[0]
            val areaTriangulo = Imgproc.minEnclosingTriangle(pontos, triangulo)
            val maior = max(caixa.size.width, caixa.size.height)
            val menor = min(caixa.size.width, caixa.size.height)

            return MedidasDePreenchimento(
                retangulo = if (areaRetangulo <= 0.0) 0.0 else area / areaRetangulo,
                circulo = if (areaCirculo <= 0.0) 0.0 else area / areaCirculo,
                triangulo = if (areaTriangulo <= 0.0) 0.0 else area / areaTriangulo,
                proporcao = if (maior == 0.0) 0.0 else menor / maior,
            )
        } finally {
            listOf(casco, pontos, triangulo).forEach { it.release() }
        }
    }

    private fun cascoConvexo(contorno: MatOfPoint): MatOfPoint {
        val indices = MatOfInt()
        Imgproc.convexHull(contorno, indices)
        val pontos = contorno.toArray()
        val casco = Array(indices.rows()) { pontos[indices.get(it, 0)[0].toInt()] }
        indices.release()
        return MatOfPoint(*casco)
    }

    override fun close() = segmentador.close()

    private companion object {
        const val TAG = "ReconhecedorMagicTouch"
        const val CAMINHO_DO_MODELO = "modelos/interactive_segmentation.task"
        const val LADO_MAXIMO_PX = 512
    }
}
