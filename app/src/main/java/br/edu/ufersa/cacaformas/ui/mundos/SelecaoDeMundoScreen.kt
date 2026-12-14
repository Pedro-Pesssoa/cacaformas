package br.edu.ufersa.cacaformas.ui.mundos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.Mundo
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import br.edu.ufersa.cacaformas.ui.voz.saudacao
import br.edu.ufersa.cacaformas.ui.game.FormaDesenhada
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.Primaria

@Composable
fun SelecaoDeMundoScreen(
    jogador: Jogador,
    aoEscolherMundo: (Mundo) -> Unit,
    aoTrocarJogador: () -> Unit,
    viewModel: SelecaoDeMundoViewModel = viewModel(factory = SelecaoDeMundoViewModel.fabrica(jogador.id)),
) {
    val mundos by viewModel.mundos.collectAsStateWithLifecycle()
    val narrador = LocalNarrador.current

    // Cumprimenta uma vez por vez de jogar, e não de novo ao voltar da trilha para esta tela.
    var cumprimentou by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!cumprimentou) {
            narrador.falar(saudacao(jogador.nome))
            cumprimentou = true
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        VezDe(jogador, aoTrocarJogador)
        Text(
            text = "Onde você está agora?",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp),
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(mundos, key = { it.mundo.id }) { item ->
                CartaoDoMundo(item, aoClicar = { aoEscolherMundo(item.mundo) })
            }
        }
    }
}

@Composable
private fun CartaoDoMundo(item: MundoNaLista, aoClicar: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = aoClicar),
        shape = RoundedCornerShape(20.dp),
        color = if (item.iniciado) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(item.mundo.nome, style = MaterialTheme.typography.headlineSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item.mundo.fases.forEachIndexed { indice, fase ->
                    FormaDesenhada(
                        tipo = fase.forma,
                        tamanho = 44.dp,
                        modifier = Modifier.alpha(if (item.vencida(indice)) 1f else 0.5f),
                    )
                }
            }
            Trilhometro(item)
            Text(
                text = when {
                    item.todasEncontradas -> "Cômodo concluído"
                    item.percorrido -> "Trilha percorrida"
                    item.iniciado -> "Continue de onde parou"
                    else -> "Trilha de ${item.totalDeFases} formas"
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

/** Deixa claro para o facilitador de quem é a vez, com o atalho para passar o celular. */
@Composable
fun VezDe(jogador: Jogador, aoTrocarJogador: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Vez de ${jogador.nome}",
            style = MaterialTheme.typography.titleLarge,
            color = Primaria,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = aoTrocarJogador) {
            Text("Trocar", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Barra simples que mostra quanto da trilha do cômodo já foi percorrido. */
@Composable
private fun Trilhometro(item: MundoNaLista) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(item.totalDeFases) { indice ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
                    .height(10.dp)
                    .background(
                        color = when {
                            item.vencida(indice) -> Primaria
                            item.jogada(indice) -> Primaria.copy(alpha = 0.35f)
                            else -> FormaContorno.copy(alpha = 0.45f)
                        },
                        shape = RoundedCornerShape(6.dp),
                    ),
            )
        }
    }
}
