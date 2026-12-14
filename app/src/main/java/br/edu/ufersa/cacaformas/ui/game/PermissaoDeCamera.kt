package br.edu.ufersa.cacaformas.ui.game

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande

@Composable
fun ComPermissaoDeCamera(conteudo: @Composable () -> Unit) {
    val contexto = LocalContext.current
    var concedida by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val solicitar = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        concedida = it
    }
    LaunchedEffect(Unit) {
        if (!concedida) solicitar.launch(Manifest.permission.CAMERA)
    }

    if (concedida) {
        conteudo()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "O jogo precisa da câmera para ver os objetos.",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            BotaoGrande("Permitir câmera", aoClicar = { solicitar.launch(Manifest.permission.CAMERA) })
        }
    }
}
