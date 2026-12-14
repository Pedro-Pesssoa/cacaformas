package br.edu.ufersa.cacaformas.ui.som

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import br.edu.ufersa.cacaformas.R

/**
 * Sons curtos e de volume contido, para dar retorno sem elevar demais o estímulo sensorial.
 */
class EfeitosSonoros(contexto: Context) : AutoCloseable {
    private val pool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val acerto = pool.load(contexto, R.raw.acerto, 1)
    private val tentativa = pool.load(contexto, R.raw.tentativa, 1)

    fun tocarAcerto() = tocar(acerto)

    fun tocarTentativa() = tocar(tentativa)

    private fun tocar(som: Int) {
        pool.play(som, VOLUME, VOLUME, 1, 0, 1f)
    }

    override fun close() = pool.release()

    private companion object {
        const val VOLUME = 0.7f
    }
}

@Composable
fun lembrarEfeitosSonoros(): EfeitosSonoros {
    val contexto = LocalContext.current
    val efeitos = remember(contexto) { EfeitosSonoros(contexto.applicationContext) }
    DisposableEffect(efeitos) { onDispose { efeitos.close() } }
    return efeitos
}
