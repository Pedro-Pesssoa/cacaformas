package br.edu.ufersa.cacaformas.ui.voz

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import br.edu.ufersa.cacaformas.domain.model.TipoForma
import java.util.Locale

fun TipoForma.comArtigo(): String = when (this) {
    TipoForma.RETANGULO -> "um retângulo"
    TipoForma.TRIANGULO -> "um triângulo"
    TipoForma.CIRCULO -> "um círculo"
    TipoForma.QUADRADO -> "um quadrado"
}

fun TipoForma.pedidoFalado(): String = "Procure ${comArtigo()}"

/** O pedido seguido da dica do momento, para quem volta a procurar depois de um erro. */
fun falaDoPedido(forma: TipoForma, dica: String?): String =
    if (dica == null) forma.pedidoFalado() else "${forma.pedidoFalado()}. $dica"

/** O nome entra como vocativo, e a frase continua natural quando ele não existe. */
private fun vocativo(nome: String?): String = if (nome.isNullOrBlank()) "" else ", $nome"

fun saudacao(nome: String): String = "Oi, $nome! Onde você está agora?"

/**
 * O incentivo muda conforme as tentativas que ainda restam: na última, lembra a forma e sugere
 * trocar de objeto, que é o que costuma resolver quando a primeira escolha não foi aceita.
 */
fun falaDeErro(forma: TipoForma, tentativasRestantes: Int, nome: String? = null): String =
    if (tentativasRestantes > 1) {
        "Que pena${vocativo(nome)}, não foi dessa vez. Vamos tentar de novo?"
    } else {
        "Ainda não. Tente com outro objeto que tenha a forma de ${forma.comArtigo()}."
    }

fun falaDeAcerto(forma: TipoForma, nome: String? = null): String =
    "Muito bem${vocativo(nome)}! Você achou ${forma.comArtigo()}."

/**
 * Ao ampliar a foto, a fala liga o objeto à forma, que é o reforço pedido: não "isto é um círculo",
 * e sim "este objeto tem a forma de um círculo".
 */
fun falaDaFoto(forma: TipoForma): String = "Esse objeto tem a forma de ${forma.comArtigo()}."

/** Os cômodos atuais são todos femininos ("da sala", "da cozinha"); um novo pode pedir ajuste. */
fun falaDoResumo(nome: String, comodo: String, estrelas: Int): String {
    val trilha = "na trilha da ${comodo.lowercase()}"
    return when (estrelas) {
        0 -> "Você chegou ao fim da trilha da ${comodo.lowercase()}, $nome."
        1 -> "Parabéns, $nome! Você ganhou uma estrela $trilha."
        else -> "Parabéns, $nome! Você ganhou $estrelas estrelas $trilha."
    }
}

private fun estrelasPorExtenso(estrelas: Int): String = when (estrelas) {
    0 -> "nenhuma estrela"
    1 -> "uma estrela"
    else -> "$estrelas estrelas"
}

/**
 * O ranking começa pelo que o grupo conquistou junto, e só depois mostra cada participante, para
 * que a comparação entre as pessoas não seja a primeira coisa que se ouve.
 */
fun falaDoRanking(comodo: String, participantes: Int, totalDoGrupo: Int): String {
    val trilha = "na trilha da ${comodo.lowercase()}"
    return when (participantes) {
        0 -> "Ninguém jogou a trilha da ${comodo.lowercase()} ainda."
        1 -> "Até agora, só uma pessoa jogou a trilha da ${comodo.lowercase()}."
        else -> "Juntos, vocês ganharam ${estrelasPorExtenso(totalDoGrupo)} $trilha."
    }
}

fun falaDaPosicao(nome: String, estrelas: Int): String = "$nome, ${estrelasPorExtenso(estrelas)}."

fun falaSemAcerto(haProximaForma: Boolean, nome: String? = null): String {
    val consolo = "Tudo bem${vocativo(nome)}, essa fica para a próxima vez."
    return if (haProximaForma) "$consolo Vamos para a próxima forma." else consolo
}

/**
 * Fala em voz alta o que a fase está pedindo, para que a atividade não dependa de leitura. A voz é
 * um pouco mais lenta que a padrão e o pedido pode ser repetido quantas vezes o jogador quiser.
 *
 * O motor de voz do Android leva alguns instantes para ficar pronto, então um pedido feito antes
 * disso fica guardado e é falado assim que der. Se o aparelho não tiver voz em português, nada é
 * falado e o jogo segue funcionando apenas com o texto e o desenho da forma.
 */
class Narrador(contexto: Context) : AutoCloseable {
    private lateinit var motor: TextToSpeech

    private var pronto = false
    private var pendente: String? = null
    private var encerrado = false

    init {
        motor = TextToSpeech(contexto.applicationContext) { estado -> configurar(estado) }
    }

    val disponivel: Boolean get() = pronto

    fun falar(texto: String) {
        if (encerrado) return
        if (!pronto) {
            pendente = texto
            return
        }
        motor.speak(texto, TextToSpeech.QUEUE_FLUSH, null, texto)
    }

    override fun close() {
        encerrado = true
        if (::motor.isInitialized) {
            motor.stop()
            motor.shutdown()
        }
    }

    private fun configurar(estado: Int) {
        if (estado != TextToSpeech.SUCCESS || !::motor.isInitialized || encerrado) {
            Log.w(TAG, "Motor de voz indisponível, o jogo segue sem narração")
            return
        }
        val idioma = motor.setLanguage(Locale.forLanguageTag("pt-BR"))
        if (idioma == TextToSpeech.LANG_MISSING_DATA || idioma == TextToSpeech.LANG_NOT_SUPPORTED) {
            Log.w(TAG, "Sem voz em português instalada, o jogo segue sem narração")
            return
        }
        motor.setSpeechRate(VELOCIDADE)
        pronto = true
        pendente?.let { texto ->
            pendente = null
            falar(texto)
        }
    }

    private companion object {
        const val TAG = "Narrador"

        /** Um pouco abaixo da velocidade padrão, para dar tempo de acompanhar o pedido. */
        const val VELOCIDADE = 0.9f
    }
}

@Composable
fun lembrarNarrador(): Narrador {
    val contexto = LocalContext.current
    val narrador = remember(contexto) { Narrador(contexto.applicationContext) }
    DisposableEffect(narrador) { onDispose { narrador.close() } }
    return narrador
}

/**
 * Um único narrador para o app inteiro, criado na raiz da navegação. Assim uma fala não é cortada
 * quando a tela muda, e o motor de voz não precisa ser iniciado de novo a cada tela.
 */
val LocalNarrador = staticCompositionLocalOf<Narrador> { error("Narrador não foi fornecido na raiz do app") }
