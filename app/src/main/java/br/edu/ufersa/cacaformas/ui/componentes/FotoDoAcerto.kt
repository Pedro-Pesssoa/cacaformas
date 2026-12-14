package br.edu.ufersa.cacaformas.ui.componentes

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import br.edu.ufersa.cacaformas.ui.voz.comArtigo
import br.edu.ufersa.cacaformas.ui.voz.falaDaFoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Lê a foto fora da thread da tela; volta a ler se o arquivo for substituído por um acerto novo. */
@Composable
private fun lembrarImagem(arquivo: File): ImageBitmap? {
    val imagem by produceState<ImageBitmap?>(null, arquivo.path, arquivo.lastModified()) {
        value = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(arquivo.path)?.asImageBitmap() }
    }
    return imagem
}

/** Miniatura da foto do acerto, recortada para caber no formato pedido. */
@Composable
fun MiniaturaDaFoto(
    arquivo: File,
    forma: TipoForma,
    modifier: Modifier = Modifier,
    formato: Shape = RoundedCornerShape(16.dp),
    aoTocar: (() -> Unit)? = null,
) {
    val imagem = lembrarImagem(arquivo)
    Box(
        modifier = modifier
            .clip(formato)
            .background(FormaPreenchimento)
            .border(width = 3.dp, color = MaterialTheme.colorScheme.surface, shape = formato)
            .then(if (aoTocar != null) Modifier.clickable(onClick = aoTocar) else Modifier)
            .semantics { contentDescription = "Foto do objeto com a forma de ${forma.comArtigo()}" },
    ) {
        imagem?.let {
            Image(bitmap = it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        }
    }
}

/**
 * Foto ampliada ao lado da forma que ela representa, com a voz ligando uma à outra. É o reforço
 * que o orientador pediu: rever o objeto encontrado e reconhecer nele a forma.
 */
@Composable
fun FotoAmpliada(arquivo: File, forma: TipoForma, aoFechar: () -> Unit) {
    val narrador = LocalNarrador.current
    val imagem = lembrarImagem(arquivo)
    LaunchedEffect(arquivo.path) { narrador.falar(falaDaFoto(forma)) }

    Dialog(onDismissRequest = aoFechar) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 420.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(FormaPreenchimento.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center,
                ) {
                    imagem?.let {
                        Image(bitmap = it, contentDescription = null, contentScale = ContentScale.Fit)
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FormaDesenhada(forma, tamanho = 64.dp)
                    Text(
                        text = "Tem a forma de ${forma.comArtigo()}",
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Start,
                    )
                }
                BotaoGrande("Fechar", aoFechar)
            }
        }
    }
}
