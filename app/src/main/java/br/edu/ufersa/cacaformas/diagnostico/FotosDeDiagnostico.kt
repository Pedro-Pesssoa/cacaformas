package br.edu.ufersa.cacaformas.diagnostico

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.util.Log
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import java.io.File

/**
 * Nas versões de depuração, guarda cada foto analisada com a forma pedida e a resposta do
 * reconhecedor no nome do arquivo, para que as sessões reais virem dados de calibração.
 * Exemplo: `foto_1793053855622_alvo-circulo_resposta-nenhuma.jpg`.
 */
object FotosDeDiagnostico {
    private const val TAG = "FotosDeDiagnostico"

    /**
     * Folga para uma sessão inteira: vários participantes, nove fases e até três tentativas cada.
     * Com cerca de 120 KB por foto, o teto fica perto de 35 MB.
     */
    private const val MAXIMO_DE_FOTOS = 300

    fun salvar(contexto: Context, foto: Bitmap, alvo: TipoForma, resposta: TipoForma?) {
        val emDepuracao = (contexto.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!emDepuracao) return

        val pasta = File(contexto.filesDir, "diagnostico").apply { mkdirs() }
        val nome = "foto_${System.currentTimeMillis()}_alvo-${alvo.rotuloDeArquivo()}" +
            "_resposta-${resposta?.rotuloDeArquivo() ?: "nenhuma"}.jpg"
        val arquivo = File(pasta, nome)
        arquivo.outputStream().use { foto.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        pasta.listFiles()?.sortedBy { it.name }?.dropLast(MAXIMO_DE_FOTOS)?.forEach { it.delete() }
        Log.d(TAG, "foto salva: ${arquivo.name} ${foto.width}x${foto.height}")
    }

    private fun TipoForma.rotuloDeArquivo(): String = name.lowercase()
}
