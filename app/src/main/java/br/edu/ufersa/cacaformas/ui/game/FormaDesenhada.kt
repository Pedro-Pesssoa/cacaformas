package br.edu.ufersa.cacaformas.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento

fun TipoForma.rotulo(): String = when (this) {
    TipoForma.RETANGULO -> "Retângulo"
    TipoForma.TRIANGULO -> "Triângulo"
    TipoForma.CIRCULO -> "Círculo"
    TipoForma.QUADRADO -> "Quadrado"
}

@Composable
fun FormaDesenhada(tipo: TipoForma, modifier: Modifier = Modifier, tamanho: Dp = 140.dp) {
    Canvas(modifier = modifier.size(tamanho)) {
        val lado = size.minDimension
        val traco = Stroke(width = 4.dp.toPx())
        when (tipo) {
            TipoForma.RETANGULO -> desenharRetangulo(Size(lado, lado * 0.6f), traco)
            TipoForma.QUADRADO -> desenharRetangulo(Size(lado * 0.8f, lado * 0.8f), traco)
            TipoForma.CIRCULO -> {
                drawCircle(FormaPreenchimento, radius = lado * 0.45f)
                drawCircle(FormaContorno, radius = lado * 0.45f, style = traco)
            }
            TipoForma.TRIANGULO -> {
                val triangulo = Path().apply {
                    moveTo(lado / 2, lado * 0.08f)
                    lineTo(lado * 0.95f, lado * 0.92f)
                    lineTo(lado * 0.05f, lado * 0.92f)
                    close()
                }
                drawPath(triangulo, FormaPreenchimento)
                drawPath(triangulo, FormaContorno, style = traco)
            }
        }
    }
}

private fun DrawScope.desenharRetangulo(tamanho: Size, traco: Stroke) {
    val origem = Offset((size.width - tamanho.width) / 2, (size.height - tamanho.height) / 2)
    drawRect(FormaPreenchimento, topLeft = origem, size = tamanho)
    drawRect(FormaContorno, topLeft = origem, size = tamanho, style = traco)
}

/**
 * Contorno grande da forma pedida, desenhado sobre a imagem da câmera. Responde ao segundo teste na
 * APAE, em que o desenho pequeno no topo da tela foi pouco percebido por alguns participantes: o
 * molde fica onde o participante já está olhando e mostra onde enquadrar o objeto, no centro da
 * foto, que é a região que o reconhecedor analisa. Só o contorno, para não esconder a imagem.
 */
@Composable
fun MoldeDaForma(tipo: TipoForma, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val lado = size.minDimension * 0.62f
        val origem = Offset((size.width - lado) / 2, (size.height - lado) / 2)
        // Uma sombra escura por baixo do traço claro mantém o molde visível em fundo claro ou escuro.
        val sombra = Stroke(width = 10.dp.toPx())
        val traco = Stroke(width = 5.dp.toPx())
        val corDaSombra = Color.Black.copy(alpha = 0.35f)
        val corDoTraco = Color.White.copy(alpha = 0.9f)
        val contorno = Path().apply {
            when (tipo) {
                TipoForma.CIRCULO -> addOval(
                    Rect(origem, Size(lado, lado)),
                )
                TipoForma.QUADRADO -> addRect(
                    Rect(origem, Size(lado, lado)),
                )
                TipoForma.RETANGULO -> {
                    val altura = lado * 0.6f
                    addRect(
                        Rect(
                            Offset(origem.x, (size.height - altura) / 2),
                            Size(lado, altura),
                        ),
                    )
                }
                TipoForma.TRIANGULO -> {
                    moveTo(origem.x + lado / 2, origem.y)
                    lineTo(origem.x + lado, origem.y + lado * 0.87f)
                    lineTo(origem.x, origem.y + lado * 0.87f)
                    close()
                }
            }
        }
        drawPath(contorno, corDaSombra, style = sombra)
        drawPath(contorno, corDoTraco, style = traco)
    }
}
