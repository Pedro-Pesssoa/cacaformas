package br.edu.ufersa.cacaformas.ui.trilha

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.domain.model.Fase
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.componentes.FileiraDeEstrelas
import br.edu.ufersa.cacaformas.ui.componentes.FotoAmpliada
import br.edu.ufersa.cacaformas.ui.componentes.MiniaturaDaFoto
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada
import br.edu.ufersa.cacaformas.ui.game.rotulo
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.theme.Primaria

private val TAMANHO_DO_NO = 108.dp
private val ALTURA_DO_CAMINHO = 72.dp
private val TAMANHO_DO_SELO = 52.dp

/** Posições que fazem a trilha serpentear pela tela em vez de descer em linha reta. */
private val DESLOCAMENTOS = listOf(-0.72f, 0f, 0.72f, 0f)

private fun deslocamento(indice: Int): Float = DESLOCAMENTOS[indice % DESLOCAMENTOS.size]

@Composable
fun TrilhaScreen(
    jogador: Jogador,
    mundoId: String,
    aoEscolherFase: (Fase) -> Unit,
    aoVerResumo: () -> Unit,
    aoVoltar: () -> Unit,
    viewModel: TrilhaViewModel = viewModel(factory = TrilhaViewModel.fabrica(jogador.id, mundoId)),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var fotoAberta by remember { mutableStateOf<FaseNaTrilha?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)) {
            TextButton(onClick = aoVoltar) {
                Text("Voltar aos lugares", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "Vez de ${jogador.nome}",
                style = MaterialTheme.typography.titleLarge,
                color = Primaria,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(estado.mundo.nome, style = MaterialTheme.typography.displaySmall)
            Text(
                text = when {
                    estado.todasEncontradas -> "Você encontrou todas as formas daqui"
                    estado.percorrida -> "Você chegou ao fim da trilha"
                    else -> "Siga a trilha, uma forma de cada vez"
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            estado.fases.forEachIndexed { indice, item ->
                if (indice > 0) {
                    Caminho(
                        deOrigem = deslocamento(indice - 1),
                        paraDestino = deslocamento(indice),
                        percorrido = estado.fases[indice - 1].jogada,
                    )
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    NoDaTrilha(
                        item = item,
                        atual = indice == estado.indiceAtual,
                        aoClicar = { aoEscolherFase(item.fase) },
                        aoVerFoto = { fotoAberta = item },
                        modifier = Modifier.align(BiasAlignment(deslocamento(indice), 0f)),
                    )
                }
            }

            Caminho(
                deOrigem = deslocamento(estado.fases.lastIndex),
                paraDestino = deslocamento(estado.fases.size),
                percorrido = estado.percorrida,
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Chegada(
                    alcancada = estado.percorrida,
                    aoClicar = aoVerResumo,
                    modifier = Modifier.align(BiasAlignment(deslocamento(estado.fases.size), 0f)),
                )
            }
            if (estado.percorrida) {
                Spacer(modifier = Modifier.height(24.dp))
                BotaoGrande("Ver resumo", aoVerResumo)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    fotoAberta?.let { item ->
        item.foto?.let { arquivo ->
            FotoAmpliada(arquivo = arquivo, forma = item.fase.forma, aoFechar = { fotoAberta = null })
        }
    }
}

@Composable
private fun Caminho(deOrigem: Float, paraDestino: Float, percorrido: Boolean) {
    val larguraDoNo = with(LocalDensity.current) { TAMANHO_DO_NO.toPx() }
    val espessura = with(LocalDensity.current) { 8.dp.toPx() }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(ALTURA_DO_CAMINHO),
    ) {
        val inicio = centroHorizontal(deOrigem, size.width, larguraDoNo)
        val fim = centroHorizontal(paraDestino, size.width, larguraDoNo)
        val curva = Path().apply {
            moveTo(inicio, 0f)
            cubicTo(inicio, size.height * 0.55f, fim, size.height * 0.45f, fim, size.height)
        }
        drawPath(
            path = curva,
            color = if (percorrido) Primaria else FormaContorno.copy(alpha = 0.35f),
            style = Stroke(
                width = espessura,
                cap = StrokeCap.Round,
                pathEffect = if (percorrido) null else PathEffect.dashPathEffect(floatArrayOf(espessura * 1.6f, espessura * 1.6f)),
            ),
        )
    }
}

private fun centroHorizontal(deslocamento: Float, larguraTotal: Float, larguraDoNo: Float): Float =
    larguraDoNo / 2 + (deslocamento + 1) / 2 * (larguraTotal - larguraDoNo)

@Composable
private fun NoDaTrilha(
    item: FaseNaTrilha,
    atual: Boolean,
    aoClicar: () -> Unit,
    aoVerFoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // O selo da foto é desenhado por fora do círculo sem mudar o tamanho do nó, para que o
        // caminho continue saindo e chegando no centro dele.
        Box(modifier = Modifier.size(TAMANHO_DO_NO)) {
            // Vencida ganha fundo dourado; jogada sem acerto fica com o contorno cheio, como etapa
            // já percorrida; a que ainda não foi jogada aparece esmaecida.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape)
                    .background(if (item.vencida) FormaPreenchimento.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface)
                    .border(
                        width = if (atual) 6.dp else 3.dp,
                        color = when {
                            atual -> Primaria
                            item.jogada -> FormaContorno
                            else -> FormaContorno.copy(alpha = 0.35f)
                        },
                        shape = CircleShape,
                    )
                    .clickable(onClick = aoClicar)
                    .semantics { contentDescription = descricao(item, atual) },
                contentAlignment = Alignment.Center,
            ) {
                FormaDesenhada(
                    tipo = item.fase.forma,
                    tamanho = 58.dp,
                    modifier = Modifier.alpha(if (item.jogada || atual) 1f else 0.5f),
                )
            }
            item.foto?.let { arquivo ->
                MiniaturaDaFoto(
                    arquivo = arquivo,
                    forma = item.fase.forma,
                    formato = CircleShape,
                    aoTocar = aoVerFoto,
                    modifier = Modifier
                        .size(TAMANHO_DO_SELO)
                        .align(Alignment.BottomEnd)
                        .offset(x = 18.dp, y = 6.dp),
                )
            }
        }

        if (atual) {
            Text("Sua vez", style = MaterialTheme.typography.titleMedium, color = Primaria)
        } else {
            FileiraDeEstrelas(item.estrelas ?: 0, tamanho = 20.dp)
        }
    }
}

private fun descricao(item: FaseNaTrilha, atual: Boolean): String {
    val inicio = "Fase ${item.fase.numero}, ${item.fase.rotuloDaForma()}"
    return when {
        item.vencida -> "$inicio, encontrada, com ${item.estrelas} de ${Estrelas.MAXIMO} estrelas"
        item.jogada -> "$inicio, jogada sem acerto"
        atual -> "$inicio, é a sua vez"
        else -> "$inicio, ainda não jogada"
    }
}

private fun Fase.rotuloDaForma(): String = forma.rotulo().lowercase()

/** Marca o fim da trilha do cômodo, para que o progresso tenha um destino visível. */
@Composable
private fun Chegada(alcancada: Boolean, aoClicar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(TAMANHO_DO_NO)
                .clip(CircleShape)
                .background(if (alcancada) FormaPreenchimento.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface)
                .border(
                    width = 3.dp,
                    color = if (alcancada) FormaContorno else FormaContorno.copy(alpha = 0.35f),
                    shape = CircleShape,
                )
                .clickable(enabled = alcancada, onClick = aoClicar)
                .semantics { contentDescription = if (alcancada) "Ver o resumo da trilha" else "Fim da trilha" },
            contentAlignment = Alignment.Center,
        ) {
            Bandeira(alcancada = alcancada, tamanho = 58.dp)
        }
        Text(
            text = if (alcancada) "Cômodo concluído" else "Fim da trilha",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = if (alcancada) FormaContorno else FormaContorno.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun Bandeira(alcancada: Boolean, tamanho: Dp) {
    val tinta = if (alcancada) FormaContorno else FormaContorno.copy(alpha = 0.4f)
    val pano = if (alcancada) Primaria else Color.Transparent

    Canvas(modifier = Modifier.size(tamanho)) {
        val lado = size.minDimension
        val mastroX = lado * 0.3f
        drawLine(
            color = tinta,
            start = androidx.compose.ui.geometry.Offset(mastroX, lado * 0.12f),
            end = androidx.compose.ui.geometry.Offset(mastroX, lado * 0.9f),
            strokeWidth = lado * 0.07f,
            cap = StrokeCap.Round,
        )
        val bandeira = Path().apply {
            moveTo(mastroX, lado * 0.14f)
            lineTo(lado * 0.84f, lado * 0.3f)
            lineTo(mastroX, lado * 0.48f)
            close()
        }
        drawPath(bandeira, pano)
        drawPath(bandeira, tinta, style = Stroke(width = lado * 0.055f))
    }
}
