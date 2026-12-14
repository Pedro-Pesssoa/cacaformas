package br.edu.ufersa.cacaformas.ui.resumo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.componentes.EstrelaDesenhada
import br.edu.ufersa.cacaformas.ui.componentes.FileiraDeEstrelas
import br.edu.ufersa.cacaformas.ui.componentes.FotoAmpliada
import br.edu.ufersa.cacaformas.ui.componentes.HumorDoMascote
import br.edu.ufersa.cacaformas.ui.componentes.Mascote
import br.edu.ufersa.cacaformas.ui.componentes.MiniaturaDaFoto
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada
import br.edu.ufersa.cacaformas.ui.game.rotulo
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.trilha.FaseNaTrilha
import br.edu.ufersa.cacaformas.ui.trilha.TrilhaViewModel
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import br.edu.ufersa.cacaformas.ui.voz.falaDoResumo

/**
 * Fecha a trilha do cômodo: cada forma ao lado do objeto que o participante encontrou e o total de
 * estrelas, mostrado e falado. É o momento de reforço que o orientador pediu, antes de passar a vez.
 */
@Composable
fun ResumoScreen(
    jogador: Jogador,
    mundoId: String,
    aoPassarAVez: () -> Unit,
    aoVerRanking: () -> Unit,
    aoEscolherOutroLugar: () -> Unit,
    viewModel: TrilhaViewModel = viewModel(factory = TrilhaViewModel.fabrica(jogador.id, mundoId)),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val narrador = LocalNarrador.current
    var fotoAberta by remember { mutableStateOf<FaseNaTrilha?>(null) }

    // Fala uma vez, e só depois de o progresso ter sido lido, para não anunciar zero estrelas.
    var anunciou by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(estado.carregado) {
        if (estado.carregado && !anunciou) {
            narrador.falar(falaDoResumo(jogador.nome, estado.mundo.nome, estado.totalDeEstrelas))
            anunciou = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mascote(
            humor = if (estado.totalDeEstrelas > 0) HumorDoMascote.FELIZ else HumorDoMascote.ENCORAJANDO,
            tamanho = 96.dp,
        )
        Text(
            text = "${jogador.nome}, trilha da ${estado.mundo.nome.lowercase()}",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        TotalDeEstrelas(estado.totalDeEstrelas, estado.maximoDeEstrelas)

        estado.fases.forEach { item ->
            LinhaDoResumo(item, aoVerFoto = { fotoAberta = item })
        }

        BotaoGrande("Passar a vez", aoPassarAVez)
        TextButton(onClick = aoVerRanking, modifier = Modifier.fillMaxWidth()) {
            Text("Ver as estrelas do grupo", style = MaterialTheme.typography.titleMedium)
        }
        TextButton(onClick = aoEscolherOutroLugar, modifier = Modifier.fillMaxWidth()) {
            Text("Escolher outro lugar", style = MaterialTheme.typography.titleMedium)
        }
    }

    fotoAberta?.let { item ->
        item.foto?.let { arquivo ->
            FotoAmpliada(arquivo = arquivo, forma = item.fase.forma, aoFechar = { fotoAberta = null })
        }
    }
}

/** A estrela grande comunica sem leitura; o número serve a quem conduz e a quem já lê. */
@Composable
private fun TotalDeEstrelas(total: Int, maximo: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EstrelaDesenhada(preenchida = total > 0, tamanho = 56.dp)
        Text(
            text = if (total == 1) "1 estrela de $maximo" else "$total estrelas de $maximo",
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Composable
private fun LinhaDoResumo(item: FaseNaTrilha, aoVerFoto: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FormaDesenhada(item.fase.forma, tamanho = 56.dp)
            val foto = item.foto
            if (foto != null) {
                MiniaturaDaFoto(
                    arquivo = foto,
                    forma = item.fase.forma,
                    aoTocar = aoVerFoto,
                    modifier = Modifier.size(88.dp),
                )
            } else {
                // Sem acerto não há foto: fica um espaço vazio, sem destaque, para não expor a falta.
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(FormaPreenchimento.copy(alpha = 0.25f)),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.fase.forma.rotulo(), style = MaterialTheme.typography.titleLarge)
                if (item.jogada) {
                    FileiraDeEstrelas(item.estrelas ?: 0, tamanho = 22.dp)
                } else {
                    Text(
                        text = "Ainda não jogada",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FormaContorno,
                    )
                }
            }
        }
    }
}
