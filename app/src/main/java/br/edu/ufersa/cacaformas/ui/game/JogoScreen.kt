package br.edu.ufersa.cacaformas.ui.game

import androidx.camera.compose.CameraXViewfinder
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.Fase
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.componentes.HumorDoMascote
import br.edu.ufersa.cacaformas.ui.componentes.Mascote
import br.edu.ufersa.cacaformas.ui.som.lembrarEfeitosSonoros
import br.edu.ufersa.cacaformas.ui.theme.FormaContorno
import br.edu.ufersa.cacaformas.ui.theme.Primaria
import br.edu.ufersa.cacaformas.ui.voz.falaDeErro
import br.edu.ufersa.cacaformas.ui.voz.falaDoPedido
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import androidx.compose.material3.OutlinedButton
import kotlinx.coroutines.delay

@Composable
fun JogoScreen(
    jogador: Jogador,
    mundoId: String,
    indice: Int,
    aoConcluir: (estrelas: Int) -> Unit,
    aoDesistir: () -> Unit,
    viewModel: JogoViewModel = viewModel(factory = JogoViewModel.fabrica(jogador, mundoId, indice)),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Acerto e tentativas esgotadas terminam do mesmo jeito: na tela da fase, que dá o retorno
    // falado e leva à próxima forma. Por isso aqui não toca som nem fala nesses dois casos.
    LaunchedEffect(estado.concluida) {
        if (estado.concluida) aoConcluir(estado.estrelas)
    }

    ComPermissaoDeCamera {
        val contexto = LocalContext.current
        val camera = remember { CameraCaptura(contexto.applicationContext) }
        val dono = LocalLifecycleOwner.current
        LaunchedEffect(dono) { camera.vincular(dono) }

        val efeitos = lembrarEfeitosSonoros()
        val narrador = LocalNarrador.current

        // O pedido é falado ao abrir a fase e sempre que o jogador volta a poder tirar foto, de modo
        // que quem não lê saiba o que procurar sem depender de alguém ao lado.
        LaunchedEffect(estado.etapa, estado.formaAlvo) {
            when (estado.etapa) {
                // Depois de um erro, o pedido já vem com a dica que ele trouxe.
                Etapa.AGUARDANDO_FOTO -> narrador.falar(falaDoPedido(estado.formaAlvo, estado.dica))
                Etapa.ERROU -> {
                    efeitos.tocarTentativa()
                    delay(PAUSA_ENTRE_SOM_E_FALA_MS)
                    narrador.falar(falaDeErro(estado.formaAlvo, estado.tentativasRestantes, jogador.nome))
                }
                else -> Unit
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Cabecalho(estado, jogador.nome)
            CartaoDaForma(
                estado = estado,
                aoRepetirPedido = { narrador.falar(falaDoPedido(estado.formaAlvo, estado.dica)) },
                aoPedirDica = {
                    viewModel.pedirDica()
                    viewModel.estado.value.dica?.let(narrador::falar)
                },
            )
            VisorDaCamera(camera, estado.formaAlvo, modifier = Modifier.weight(1f))
            PainelDeAcao(
                estado = estado,
                nomeDoJogador = jogador.nome,
                aoTirarFoto = { camera.capturar(viewModel::aoCapturarFoto, viewModel::aoFalharCaptura) },
                aoTentarNovamente = viewModel::tentarNovamente,
                aoDesistir = aoDesistir,
            )
        }
    }
}

@Composable
private fun Cabecalho(estado: JogoUiState, nomeDoJogador: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Com o revezamento do mesmo celular, o nome evita que alguém jogue na vez de outro.
        Text(
            text = "$nomeDoJogador • ${estado.nomeDoMundo} • fase ${estado.numeroDaFase} de ${estado.totalDeFases}",
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        TentativasRestantes(estado.tentativasRestantes)
    }
}

/**
 * Uma bolinha cheia por tentativa que ainda resta. Serve mais a quem conduz a sessão do que ao
 * participante, por isso é discreta e fica no canto.
 */
@Composable
private fun TentativasRestantes(restantes: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.semantics {
            contentDescription = "Restam $restantes de ${Fase.MAXIMO_DE_TENTATIVAS} tentativas"
        },
    ) {
        repeat(Fase.MAXIMO_DE_TENTATIVAS) { posicao ->
            val disponivel = posicao < restantes
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(if (disponivel) Primaria else Color.Transparent)
                    .border(
                        width = 2.dp,
                        color = if (disponivel) Primaria else FormaContorno.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun CartaoDaForma(estado: JogoUiState, aoRepetirPedido: () -> Unit, aoPedirDica: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FormaDesenhada(estado.formaAlvo, tamanho = 80.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Procure algo com esta forma", style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(estado.formaAlvo.rotulo(), style = MaterialTheme.typography.headlineMedium)
                        BotaoDeOuvir(aoRepetirPedido)
                    }
                }
                Mascote(humor = estado.etapa.humor(), tamanho = 64.dp)
            }
            if (estado.dica != null || estado.podePedirDica) {
                LinhaDaDica(estado.dica, estado.podePedirDica, aoPedirDica)
            }
        }
    }
}

/**
 * A dica do momento, em texto grande para quem lê e dita pela voz para quem não lê. O botão "Dica"
 * é para o facilitador adiantar a ajuda quando perceber que o participante não sabe o que
 * procurar; ele some quando já não há dica maior para dar.
 */
@Composable
private fun LinhaDaDica(dica: String?, podePedir: Boolean, aoPedir: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dica != null) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = dica,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        } else {
            Box(modifier = Modifier.weight(1f))
        }
        if (podePedir) {
            OutlinedButton(onClick = aoPedir) {
                Text("Dica", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** Repete em voz alta o que a fase está pedindo, quantas vezes for preciso. */
@Composable
private fun BotaoDeOuvir(aoClicar: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(width = 2.dp, color = FormaContorno, shape = CircleShape)
            .clickable(onClick = aoClicar)
            .semantics { contentDescription = "Ouvir de novo qual é a forma" },
        contentAlignment = Alignment.Center,
    ) {
        IconeDeSom(tamanho = 26.dp)
    }
}

@Composable
private fun IconeDeSom(tamanho: Dp) {
    Canvas(modifier = Modifier.size(tamanho)) {
        val lado = size.minDimension
        val traco = Stroke(width = lado * 0.09f, cap = StrokeCap.Round)
        val altoFalante = Path().apply {
            moveTo(lado * 0.1f, lado * 0.36f)
            lineTo(lado * 0.26f, lado * 0.36f)
            lineTo(lado * 0.46f, lado * 0.16f)
            lineTo(lado * 0.46f, lado * 0.84f)
            lineTo(lado * 0.26f, lado * 0.64f)
            lineTo(lado * 0.1f, lado * 0.64f)
            close()
        }
        drawPath(altoFalante, Primaria)
        listOf(0.2f, 0.33f).forEachIndexed { indice, raio ->
            drawArc(
                color = Primaria,
                startAngle = -55f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(lado * 0.52f - lado * raio, lado * 0.5f - lado * raio),
                size = Size(lado * raio * 2, lado * raio * 2),
                style = traco,
                alpha = 1f - indice * 0.25f,
            )
        }
    }
}

@Composable
private fun VisorDaCamera(camera: CameraCaptura, forma: TipoForma, modifier: Modifier = Modifier) {
    val pedido by camera.surfaceRequest.collectAsStateWithLifecycle()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        pedido?.let {
            CameraXViewfinder(
                surfaceRequest = it,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
            MoldeDaForma(forma, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun PainelDeAcao(
    estado: JogoUiState,
    nomeDoJogador: String,
    aoTirarFoto: () -> Unit,
    aoTentarNovamente: () -> Unit,
    aoDesistir: () -> Unit,
) {
    when (estado.etapa) {
        Etapa.AGUARDANDO_FOTO -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BotaoGrande("Tirar foto", aoTirarFoto)
            TextButton(onClick = aoDesistir, modifier = Modifier.fillMaxWidth()) {
                Text("Voltar para a trilha", style = MaterialTheme.typography.titleMedium)
            }
        }

        Etapa.ANALISANDO -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp))
            Text("Olhando a foto...", style = MaterialTheme.typography.titleLarge)
        }

        Etapa.ACERTOU -> Mensagem(
            texto = "Muito bem!",
            fundo = MaterialTheme.colorScheme.primaryContainer,
            conteudo = MaterialTheme.colorScheme.onPrimaryContainer,
        )

        Etapa.ERROU -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Mensagem(
                texto = falaDeErro(estado.formaAlvo, estado.tentativasRestantes, nomeDoJogador),
                fundo = MaterialTheme.colorScheme.tertiaryContainer,
                conteudo = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            BotaoGrande("Tentar de novo", aoTentarNovamente)
            TextButton(onClick = aoDesistir, modifier = Modifier.fillMaxWidth()) {
                Text("Voltar para a trilha", style = MaterialTheme.typography.titleMedium)
            }
        }

        // Aparece só por um instante, enquanto o jogo segue para a tela da fase.
        Etapa.ESGOTOU -> Mensagem(
            texto = "Vamos para a próxima forma.",
            fundo = MaterialTheme.colorScheme.tertiaryContainer,
            conteudo = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

@Composable
private fun Mensagem(texto: String, fundo: Color, conteudo: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = fundo,
        contentColor = conteudo,
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
    }
}

private fun Etapa.humor(): HumorDoMascote = when (this) {
    Etapa.AGUARDANDO_FOTO -> HumorDoMascote.ATENTO
    Etapa.ANALISANDO -> HumorDoMascote.PENSANDO
    Etapa.ACERTOU -> HumorDoMascote.FELIZ
    Etapa.ERROU, Etapa.ESGOTOU -> HumorDoMascote.ENCORAJANDO
}

/** Deixa o som de nova tentativa terminar antes de a voz começar, para não falarem por cima. */
private const val PAUSA_ENTRE_SOM_E_FALA_MS = 450L
