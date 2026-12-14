package br.edu.ufersa.cacaformas.ui.jogadores

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.NomeDeJogador
import br.edu.ufersa.cacaformas.domain.model.ProblemaNoNome
import br.edu.ufersa.cacaformas.ui.componentes.BotaoGrande
import br.edu.ufersa.cacaformas.ui.theme.FormaPreenchimento
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador

/**
 * Primeira tela da sessão guiada. O facilitador cadastra os participantes uma vez e, a cada vez,
 * toca no nome de quem vai jogar a trilha.
 */
@Composable
fun JogadoresScreen(
    aoEscolher: (Jogador) -> Unit,
    aoVerRanking: () -> Unit,
    viewModel: JogadoresViewModel = viewModel(factory = JogadoresViewModel.Factory),
) {
    val jogadores by viewModel.jogadores.collectAsStateWithLifecycle()
    val narrador = LocalNarrador.current
    var cadastrando by rememberSaveable { mutableStateOf(false) }
    var comOpcoes by remember { mutableStateOf<Jogador?>(null) }
    var editando by remember { mutableStateOf<Jogador?>(null) }
    var paraRemover by remember { mutableStateOf<Jogador?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Quem vai jogar?", style = MaterialTheme.typography.headlineMedium)

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val lista = jogadores
            when {
                lista == null -> Unit
                lista.isEmpty() -> Text(
                    text = "Ainda não há participantes. Toque em \"Novo participante\" para cadastrar o primeiro.",
                    style = MaterialTheme.typography.titleMedium,
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(lista, key = { it.id }) { jogador ->
                        CartaoDoJogador(
                            jogador = jogador,
                            aoEscolher = { aoEscolher(jogador) },
                            aoPedirOpcoes = { comOpcoes = jogador },
                        )
                    }
                }
            }
        }

        if (!jogadores.isNullOrEmpty()) {
            Text(
                text = "Para corrigir o nome ou remover alguém, toque e segure o nome.",
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = aoVerRanking, modifier = Modifier.fillMaxWidth()) {
                Text("Ver as estrelas do grupo", style = MaterialTheme.typography.titleMedium)
            }
        }
        BotaoGrande("Novo participante", { cadastrando = true })
    }

    if (cadastrando) {
        DialogoDeNome(
            titulo = "Novo participante",
            nomeInicial = "",
            problemaDe = { viewModel.problemaNoNome(it) },
            aoOuvir = { nome -> narrador.falar("Oi, $nome!") },
            aoSalvar = { nome ->
                viewModel.cadastrar(nome)
                cadastrando = false
            },
            aoCancelar = { cadastrando = false },
        )
    }

    comOpcoes?.let { jogador ->
        DialogoDeOpcoes(
            jogador = jogador,
            aoEditar = {
                comOpcoes = null
                editando = jogador
            },
            aoRemover = {
                comOpcoes = null
                paraRemover = jogador
            },
            aoFechar = { comOpcoes = null },
        )
    }

    editando?.let { jogador ->
        DialogoDeNome(
            titulo = "Corrigir o nome",
            nomeInicial = jogador.nome,
            problemaDe = { viewModel.problemaNoNome(it, editando = jogador) },
            aoOuvir = { nome -> narrador.falar("Oi, $nome!") },
            aoSalvar = { nome ->
                viewModel.renomear(jogador, nome)
                editando = null
            },
            aoCancelar = { editando = null },
        )
    }

    paraRemover?.let { jogador ->
        AlertDialog(
            onDismissRequest = { paraRemover = null },
            title = { Text("Remover ${jogador.nome}?") },
            text = { Text("As estrelas desse participante também serão apagadas.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.remover(jogador)
                    paraRemover = null
                }) { Text("Remover") }
            },
            dismissButton = {
                TextButton(onClick = { paraRemover = null }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun CartaoDoJogador(jogador: Jogador, aoEscolher: () -> Unit, aoPedirOpcoes: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = aoEscolher, onLongClick = aoPedirOpcoes),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A inicial ajuda quem ainda não lê o nome inteiro a reconhecer o próprio cartão.
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(FormaPreenchimento),
                contentAlignment = Alignment.Center,
            ) {
                Text(jogador.nome.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall)
            }
            Text(jogador.nome, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/**
 * Aberto ao tocar e segurar um nome. Corrigir vem primeiro porque é o caso mais comum (erro de
 * digitação) e não apaga nada; remover ainda pede confirmação.
 */
@Composable
private fun DialogoDeOpcoes(
    jogador: Jogador,
    aoEditar: () -> Unit,
    aoRemover: () -> Unit,
    aoFechar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(jogador.nome) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = aoEditar, modifier = Modifier.fillMaxWidth()) {
                    Text("Corrigir o nome", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = aoRemover, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Remover",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = aoFechar) { Text("Fechar") }
        },
    )
}

/** Serve para cadastrar (campo vazio) e para corrigir (nome atual já preenchido). */
@Composable
private fun DialogoDeNome(
    titulo: String,
    nomeInicial: String,
    problemaDe: (String) -> ProblemaNoNome?,
    aoOuvir: (String) -> Unit,
    aoSalvar: (String) -> Unit,
    aoCancelar: () -> Unit,
) {
    // Ao corrigir, o cursor começa no fim do nome, onde quem digita espera continuar.
    var campo by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(nomeInicial, selection = TextRange(nomeInicial.length)))
    }
    val nome = campo.text
    var tentouSalvar by rememberSaveable { mutableStateOf(false) }
    val problema = problemaDe(nome)
    // Nome vazio só vira erro depois de tentar salvar; repetido ou longo aparece enquanto digita.
    val mostrarErro = problema != null && (tentouSalvar || problema != ProblemaNoNome.VAZIO)

    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = campo,
                    onValueChange = { campo = it },
                    label = { Text("Nome") },
                    singleLine = true,
                    isError = mostrarErro,
                    supportingText = {
                        Text(if (mostrarErro) problema!!.mensagem() else "É assim que a voz vai chamar.")
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
                TextButton(
                    onClick = { aoOuvir(NomeDeJogador.normalizar(nome)) },
                    enabled = NomeDeJogador.normalizar(nome).isNotEmpty(),
                ) { Text("Ouvir como a voz fala") }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tentouSalvar = true
                if (problema == null) aoSalvar(nome)
            }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar) { Text("Cancelar") }
        },
    )
}

private fun ProblemaNoNome.mensagem(): String = when (this) {
    ProblemaNoNome.VAZIO -> "Digite um nome."
    ProblemaNoNome.LONGO_DEMAIS -> "Use até ${NomeDeJogador.TAMANHO_MAXIMO} letras."
    ProblemaNoNome.REPETIDO -> "Já existe alguém com esse nome."
}
