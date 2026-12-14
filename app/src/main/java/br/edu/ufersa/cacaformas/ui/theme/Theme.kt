package br.edu.ufersa.cacaformas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaDeCores = lightColorScheme(
    primary = Primaria,
    onPrimary = SobrePrimaria,
    background = Fundo,
    onBackground = Texto,
    surface = Superficie,
    onSurface = Texto,
    primaryContainer = Acerto,
    onPrimaryContainer = SobreAcerto,
    tertiaryContainer = Tentativa,
    secondaryContainer = Dica,
    onSecondaryContainer = SobreDica,
    onTertiaryContainer = SobreTentativa,
)

@Composable
fun CacaFormasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaDeCores,
        typography = Typography,
        content = content,
    )
}
