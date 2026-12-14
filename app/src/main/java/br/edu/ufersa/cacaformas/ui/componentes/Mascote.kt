package br.edu.ufersa.cacaformas.ui.componentes

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.theme.Texto

enum class HumorDoMascote { ATENTO, PENSANDO, FELIZ, ENCORAJANDO }

/**
 * O mascote é desenhado com as mesmas formas que o jogo ensina, e muda de expressão conforme a
 * etapa da rodada. A animação é só uma leve variação de escala, para não competir com a tarefa.
 */
@Composable
fun Mascote(humor: HumorDoMascote, modifier: Modifier = Modifier, tamanho: Dp = 96.dp) {
    val escala by animateFloatAsState(
        targetValue = if (humor == HumorDoMascote.FELIZ) 1.08f else 1f,
        label = "escala-do-mascote",
    )

    Canvas(modifier = modifier.size(tamanho)) {
        scale(escala) {
            val lado = size.minDimension
            val corpo = Size(lado * 0.78f, lado * 0.68f)
            val origem = Offset((size.width - corpo.width) / 2, (size.height - corpo.height) / 2)
            val traco = Stroke(width = lado * 0.035f)

            drawRoundRectComForma(origem, corpo, traco, lado)
            desenharOlhos(origem, corpo, humor, lado)
            desenharBoca(origem, corpo, humor, lado)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRoundRectComForma(
    origem: Offset,
    corpo: Size,
    traco: Stroke,
    lado: Float,
) {
    val raio = androidx.compose.ui.geometry.CornerRadius(lado * 0.22f)
    drawRoundRect(FormaPreenchimento, topLeft = origem, size = corpo, cornerRadius = raio)
    drawRoundRect(FormaContorno, topLeft = origem, size = corpo, cornerRadius = raio, style = traco)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.desenharOlhos(
    origem: Offset,
    corpo: Size,
    humor: HumorDoMascote,
    lado: Float,
) {
    val alturaDosOlhos = origem.y + corpo.height * 0.36f
    val deslocamento = corpo.width * 0.22f
    val centro = origem.x + corpo.width / 2
    listOf(centro - deslocamento, centro + deslocamento).forEach { x ->
        when (humor) {
            HumorDoMascote.FELIZ -> {
                // olhos fechados de contentamento, desenhados como arcos para cima
                val arco = Path().apply {
                    moveTo(x - lado * 0.05f, alturaDosOlhos + lado * 0.02f)
                    quadraticTo(x, alturaDosOlhos - lado * 0.05f, x + lado * 0.05f, alturaDosOlhos + lado * 0.02f)
                }
                drawPath(arco, Texto, style = Stroke(width = lado * 0.03f))
            }
            HumorDoMascote.PENSANDO ->
                drawCircle(Texto, radius = lado * 0.035f, center = Offset(x + lado * 0.015f, alturaDosOlhos))
            else -> {
                drawCircle(Texto, radius = lado * 0.045f, center = Offset(x, alturaDosOlhos))
                // sobrancelhas erguidas: sem elas o rosto de incentivo fica igual ao de espera
                if (humor == HumorDoMascote.ENCORAJANDO) {
                    val sobrancelha = Path().apply {
                        moveTo(x - lado * 0.06f, alturaDosOlhos - lado * 0.09f)
                        quadraticTo(x, alturaDosOlhos - lado * 0.15f, x + lado * 0.06f, alturaDosOlhos - lado * 0.09f)
                    }
                    drawPath(sobrancelha, Texto, style = Stroke(width = lado * 0.028f))
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.desenharBoca(
    origem: Offset,
    corpo: Size,
    humor: HumorDoMascote,
    lado: Float,
) {
    val centro = origem.x + corpo.width / 2
    val alturaDaBoca = origem.y + corpo.height * 0.62f
    val largura = corpo.width * 0.26f
    val traco = Stroke(width = lado * 0.032f)

    val curvatura = when (humor) {
        HumorDoMascote.FELIZ -> lado * 0.12f
        HumorDoMascote.ENCORAJANDO -> lado * 0.09f
        HumorDoMascote.ATENTO -> lado * 0.04f
        HumorDoMascote.PENSANDO -> 0f
    }
    val boca = Path().apply {
        moveTo(centro - largura, alturaDaBoca)
        quadraticTo(centro, alturaDaBoca + curvatura, centro + largura, alturaDaBoca)
    }
    drawPath(boca, Texto, style = traco)
}
