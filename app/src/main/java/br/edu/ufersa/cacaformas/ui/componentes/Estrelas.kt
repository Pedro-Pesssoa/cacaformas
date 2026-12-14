package br.edu.ufersa.cacaformas.ui.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.edu.ufersa.cacaformas.domain.model.Estrelas
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FileiraDeEstrelas(conquistadas: Int, modifier: Modifier = Modifier, tamanho: Dp = 32.dp) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(Estrelas.MAXIMO) { indice ->
            EstrelaDesenhada(preenchida = indice < conquistadas, tamanho = tamanho)
        }
    }
}

@Composable
fun EstrelaDesenhada(preenchida: Boolean, tamanho: Dp) {
    Canvas(modifier = Modifier.size(tamanho)) {
        val raio = size.minDimension / 2
        val centro = Offset(size.width / 2, size.height / 2)
        val caminho = Path()
        repeat(10) { ponta ->
            val comprimento = if (ponta % 2 == 0) raio else raio * 0.45f
            val angulo = PI / 5 * ponta - PI / 2
            val x = centro.x + comprimento * cos(angulo).toFloat()
            val y = centro.y + comprimento * sin(angulo).toFloat()
            if (ponta == 0) caminho.moveTo(x, y) else caminho.lineTo(x, y)
        }
        caminho.close()
        drawPath(caminho, if (preenchida) FormaPreenchimento else Color.Transparent)
        drawPath(
            caminho,
            if (preenchida) FormaContorno else FormaContorno.copy(alpha = 0.3f),
            style = Stroke(width = raio * 0.16f),
        )
    }
}
