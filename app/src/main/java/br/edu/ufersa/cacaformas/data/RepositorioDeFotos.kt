package br.edu.ufersa.cacaformas.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import java.io.File
import kotlin.math.max

/**
 * Guarda a foto do acerto de cada fase, por participante, para que a pessoa possa rever depois o
 * objeto que encontrou. Só a foto do acerto é guardada, reduzida e endireitada, dentro da área
 * privada do app: ela nunca sai do aparelho e é apagada junto com o participante.
 */
class RepositorioDeFotos(private val pasta: File) {

    constructor(contexto: Context) : this(File(contexto.filesDir, "fotos"))

    fun fotoDe(jogadorId: String, faseId: String): File? = arquivo(jogadorId, faseId).takeIf { it.exists() }

    /**
     * Um novo acerto na mesma fase substitui a foto anterior, para que o reforço mostre o objeto
     * encontrado mais recentemente. A gravação passa por um arquivo temporário para que uma foto
     * pela metade nunca apareça na trilha.
     */
    fun guardar(jogadorId: String, faseId: String, foto: Bitmap, rotacao: Int) {
        val destino = arquivo(jogadorId, faseId).apply { parentFile?.mkdirs() }
        val temporario = File(destino.path + ".tmp")
        val reduzida = foto.reduzida().endireitada(rotacao)
        temporario.outputStream().use { reduzida.compress(Bitmap.CompressFormat.JPEG, QUALIDADE, it) }
        temporario.renameTo(destino)
    }

    fun apagarFotosDe(jogadorId: String) {
        File(pasta, jogadorId).deleteRecursively()
    }

    private fun arquivo(jogadorId: String, faseId: String) = File(File(pasta, jogadorId), "$faseId.jpg")

    private fun Bitmap.reduzida(): Bitmap {
        val maiorLado = max(width, height)
        if (maiorLado <= LADO_MAXIMO) return this
        val escala = LADO_MAXIMO.toFloat() / maiorLado
        return Bitmap.createScaledBitmap(this, (width * escala).toInt(), (height * escala).toInt(), true)
    }

    /** A câmera entrega a imagem na orientação do sensor; aqui ela fica como a pessoa a viu. */
    private fun Bitmap.endireitada(graus: Int): Bitmap {
        if (graus % 360 == 0) return this
        val giro = Matrix().apply { postRotate(graus.toFloat()) }
        return Bitmap.createBitmap(this, 0, 0, width, height, giro, true)
    }

    private companion object {
        /** Suficiente para a foto ampliada na tela do celular, com cerca de 80 KB por foto. */
        const val LADO_MAXIMO = 800
        const val QUALIDADE = 85
    }
}
