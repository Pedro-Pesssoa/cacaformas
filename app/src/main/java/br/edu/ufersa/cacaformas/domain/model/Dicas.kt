package br.edu.ufersa.cacaformas.domain.model

/**
 * Quanto de ajuda a fase está dando. Cresce a cada erro, e o facilitador pode adiantar um nível
 * pelo botão "Dica" quando percebe que o participante não sabe o que procurar.
 */
enum class NivelDeDica {
    /** Só o pedido: "Procure um círculo". */
    PEDIDO,

    /** Uma característica da forma: "O círculo é redondo e não tem pontas." */
    CARACTERISTICA,

    /** Um objeto do cômodo que costuma ter a forma: "Procure algo como um prato." */
    EXEMPLO,
}

/**
 * Dicas progressivas, pedidas no segundo teste na APAE: a forma desenhada sozinha era abstrata
 * demais para alguns participantes.
 *
 * Os exemplos são objetos planos ou a face plana de um objeto, porque o jogo reconhece a forma do
 * contorno da foto: "uma caixa" levaria a pensar no objeto inteiro, em três dimensões. Os objetos
 * de cada cômodo são suposições e devem ser revistos com quem conhece os ambientes da instituição.
 */
object Dicas {

    /**
     * Cada erro sobe um nível, e o que o facilitador já tiver adiantado não volta atrás.
     * [erros] é o número de fotos recusadas na fase; [adiantadas] o de toques em "Dica".
     */
    fun nivel(erros: Int, adiantadas: Int): NivelDeDica {
        val indice = maxOf(erros, adiantadas).coerceIn(0, NivelDeDica.entries.size - 1)
        return NivelDeDica.entries[indice]
    }

    fun caracteristica(forma: TipoForma): String = when (forma) {
        TipoForma.CIRCULO -> "O círculo é redondo e não tem pontas."
        TipoForma.QUADRADO -> "O quadrado tem quatro lados do mesmo tamanho."
        TipoForma.RETANGULO -> "O retângulo tem quatro lados: dois compridos e dois curtos."
        TipoForma.TRIANGULO -> "O triângulo tem três lados e três pontas."
    }

    /** Um objeto do cômodo, já com artigo, para caber em "Procure algo como ...". */
    fun exemplo(mundoId: String, forma: TipoForma): String = when (mundoId to forma) {
        "sala" to TipoForma.CIRCULO -> "um relógio de parede"
        "sala" to TipoForma.RETANGULO -> "uma porta ou a tela da televisão"
        "cozinha" to TipoForma.CIRCULO -> "um prato"
        "cozinha" to TipoForma.QUADRADO -> "um azulejo"
        "cozinha" to TipoForma.RETANGULO -> "uma bandeja ou a porta da geladeira"
        "sala_de_aula" to TipoForma.CIRCULO -> "a tampa de um pote ou um relógio"
        "sala_de_aula" to TipoForma.RETANGULO -> "o quadro ou um caderno"
        "sala_de_aula" to TipoForma.QUADRADO -> "um bloquinho de recados"
        "sala_de_aula" to TipoForma.TRIANGULO -> "um esquadro"
        else -> exemploGeral(forma)
    }

    /** Para um cômodo que ainda não tenha exemplos próprios. */
    private fun exemploGeral(forma: TipoForma): String = when (forma) {
        TipoForma.CIRCULO -> "um prato"
        TipoForma.QUADRADO -> "um azulejo"
        TipoForma.RETANGULO -> "uma porta"
        TipoForma.TRIANGULO -> "um esquadro"
    }

    /** O texto mostrado e falado para o nível; no nível [NivelDeDica.PEDIDO] não há dica. */
    fun texto(nivel: NivelDeDica, mundoId: String, forma: TipoForma): String? = when (nivel) {
        NivelDeDica.PEDIDO -> null
        NivelDeDica.CARACTERISTICA -> caracteristica(forma)
        NivelDeDica.EXEMPLO -> "Procure algo como ${exemplo(mundoId, forma)}."
    }
}
