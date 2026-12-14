package br.edu.ufersa.cacaformas.ui.ranking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Mundo
import br.edu.ufersa.cacaformas.domain.model.PosicaoNoRanking
import br.edu.ufersa.cacaformas.ui.componentes.EstrelaDesenhada
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.theme.Primaria
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import br.edu.ufersa.cacaformas.ui.voz.falaDaPosicao
import br.edu.ufersa.cacaformas.ui.voz.falaDoRanking

/**
 * Aberta pelo facilitador quando achar que cabe. Começa pelo total do grupo e só depois compara os
 * participantes; tocar em um nome faz a voz dizer as estrelas daquela pessoa.
 */
@Composable
fun RankingScreen(
    mundoId: String,
    aoVoltar: () -> Unit,
    viewModel: RankingViewModel = viewModel(factory = RankingViewModel.fabrica(mundoId)),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val narrador = LocalNarrador.current

    LaunchedEffect(estado.mundo.id, estado.carregado) {
        if (estado.carregado) {
            narrador.falar(falaDoRanking(estado.mundo.nome, estado.posicoes.size, estado.totalDoGrupo))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = aoVoltar) {
            Text("Voltar", style = MaterialTheme.typography.titleMedium)
        }
        Text("Estrelas do grupo", style = MaterialTheme.typography.headlineMedium)
        SeletorDeComodo(atual = estado.mundo, aoEscolher = viewModel::escolherMundo)

        if (estado.carregado && estado.posicoes.isEmpty()) {
            Text(
                text = "Ninguém jogou a trilha da ${estado.mundo.nome.lowercase()} ainda.",
                style = MaterialTheme.typography.titleMedium,
            )
        } else if (estado.carregado) {
            TotalDoGrupo(estado)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(estado.posicoes, key = { it.jogador.id }) { posicao ->
                    LinhaDoRanking(
                        posicao = posicao,
                        maximo = estado.maximoPorPessoa,
                        aoTocar = { narrador.falar(falaDaPosicao(posicao.jogador.nome, posicao.estrelas)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SeletorDeComodo(atual: Mundo, aoEscolher: (Mundo) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CatalogoDeMundos.todos.forEach { mundo ->
            val escolhido = mundo.id == atual.id
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { aoEscolher(mundo) },
                shape = RoundedCornerShape(50),
                color = if (escolhido) Primaria else MaterialTheme.colorScheme.surface,
                contentColor = if (escolhido) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            ) {
                Text(
                    text = mundo.nome,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun TotalDoGrupo(estado: RankingUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EstrelaDesenhada(preenchida = estado.totalDoGrupo > 0, tamanho = 44.dp)
            Text(
                text = if (estado.posicoes.size > 1) {
                    "Juntos: ${estado.totalDoGrupo} estrelas"
                } else {
                    "${estado.totalDoGrupo} estrelas até agora"
                },
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

/** A barra mostra a proporção de estrelas sem exigir a leitura do número. */
@Composable
private fun LinhaDoRanking(posicao: PosicaoNoRanking, maximo: Int, aoTocar: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = aoTocar)
            .semantics {
                contentDescription = "${posicao.posicao}º lugar, ${posicao.jogador.nome}, ${posicao.estrelas} estrelas"
            },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(FormaPreenchimento)
                    .border(2.dp, FormaContorno, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("${posicao.posicao}º", style = MaterialTheme.typography.titleMedium)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = posicao.jogador.nome,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(FormaContorno.copy(alpha = 0.2f)),
                ) {
                    val fracao = if (maximo > 0) posicao.estrelas.toFloat() / maximo else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fracao)
                            .height(10.dp)
                            .background(Primaria),
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EstrelaDesenhada(preenchida = posicao.estrelas > 0, tamanho = 28.dp)
                Text("${posicao.estrelas}", style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}
