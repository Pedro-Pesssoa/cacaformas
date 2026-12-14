package br.edu.ufersa.cacaformas.ui.resultado

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import br.edu.ufersa.cacaformas.data.RepositorioDeFotos
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.componentes.FileiraDeEstrelas
import br.edu.ufersa.cacaformas.ui.componentes.FotoAmpliada
import br.edu.ufersa.cacaformas.ui.componentes.HumorDoMascote
import br.edu.ufersa.cacaformas.ui.componentes.Mascote
import br.edu.ufersa.cacaformas.ui.componentes.MiniaturaDaFoto
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada
import br.edu.ufersa.cacaformas.ui.som.lembrarEfeitosSonoros
import br.edu.ufersa.cacaformas.ui.voz.comArtigo
import br.edu.ufersa.cacaformas.ui.voz.falaDeAcerto
import br.edu.ufersa.cacaformas.ui.voz.falaSemAcerto
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador

/**
 * Fecha a fase, com acerto ou depois da última tentativa. Nos dois casos o caminho seguinte é o
 * mesmo, a próxima forma da trilha, para que a sessão guiada siga sem travar numa forma difícil.
 */
@Composable
fun ResultadoScreen(
    jogador: Jogador,
    mundoId: String,
    indice: Int,
    estrelas: Int,
    aoJogarProxima: (indice: Int) -> Unit,
    aoVerResumo: () -> Unit,
    aoVoltarParaTrilha: () -> Unit,
) {
    val mundo = CatalogoDeMundos.porId(mundoId)
    val fase = mundo.fase(indice)
    val proxima = mundo.proximaDepoisDe(indice)
    val achou = estrelas > 0
    val contexto = LocalContext.current
    // A foto é gravada antes de o jogo chegar aqui, então a leitura do arquivo já o encontra.
    val foto = remember(fase.id) { if (achou) RepositorioDeFotos(contexto).fotoDe(jogador.id, fase.id) else null }
    var fotoAberta by remember { mutableStateOf(false) }

    val efeitos = lembrarEfeitosSonoros()
    val narrador = LocalNarrador.current
    LaunchedEffect(fase.id) {
        if (achou) {
            efeitos.tocarAcerto()
            narrador.falar(falaDeAcerto(fase.forma, jogador.nome))
        } else {
            narrador.falar(falaSemAcerto(haProximaForma = proxima != null, nome = jogador.nome))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mascote(
            humor = if (achou) HumorDoMascote.FELIZ else HumorDoMascote.ENCORAJANDO,
            tamanho = 120.dp,
        )
        FileiraDeEstrelas(estrelas, tamanho = 56.dp)
        // A forma pedida ao lado do objeto encontrado, o primeiro reforço logo após o acerto.
        if (foto != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FormaDesenhada(fase.forma, tamanho = 88.dp)
                MiniaturaDaFoto(
                    arquivo = foto,
                    forma = fase.forma,
                    aoTocar = { fotoAberta = true },
                    modifier = Modifier.size(120.dp),
                )
            }
        }
        Text(
            text = if (achou) "Você achou ${fase.forma.comArtigo()}!" else "Essa fica para a próxima vez",
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
        )
        if (proxima == null) {
            // Última fase da trilha não quer dizer trilha inteira vencida, porque o jogador pode
            // ter pulado alguma. O resumo mostra cada fase como ela ficou.
            Text(
                text = "Essa era a última forma da ${mundo.nome.lowercase()}.",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            BotaoGrande("Ver resumo", aoVerResumo)
            TextButton(onClick = aoVoltarParaTrilha, modifier = Modifier.fillMaxWidth()) {
                Text("Voltar para a trilha", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            BotaoGrande("Próxima fase", { aoJogarProxima(proxima.indice) })
            TextButton(onClick = aoVoltarParaTrilha, modifier = Modifier.fillMaxWidth()) {
                Text("Voltar para a trilha", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (fotoAberta && foto != null) {
        FotoAmpliada(arquivo = foto, forma = fase.forma, aoFechar = { fotoAberta = false })
    }
}
