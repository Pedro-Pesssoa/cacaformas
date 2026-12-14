package br.edu.ufersa.cacaformas.ui.inicio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada

@Composable
fun InicioScreen(aoJogar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TipoForma.entries.forEach { FormaDesenhada(it, tamanho = 64.dp) }
        }
        Text(
            text = "Caça-Formas",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Encontre as formas ao seu redor",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        BotaoGrande("Jogar", aoJogar)
    }
}
