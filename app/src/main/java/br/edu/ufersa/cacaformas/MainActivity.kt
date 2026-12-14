package br.edu.ufersa.cacaformas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.ufersa.cacaformas.ui.CacaFormasApp
import br.edu.ufersa.cacaformas.ui.theme.CacaFormasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CacaFormasTheme {
                CacaFormasApp()
            }
        }
    }
}
