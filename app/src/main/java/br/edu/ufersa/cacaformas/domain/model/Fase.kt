package br.edu.ufersa.cacaformas.domain.model

/**
 * Uma fase pede uma única forma. A trilha de um mundo é a sequência dessas fases, percorrida na
 * ordem em que as formas aparecem no cômodo.
 */
data class Fase(
    val mundoId: String,
    val indice: Int,
    val forma: TipoForma,
) {
    init {
        require(indice >= 0) { "O índice da fase não pode ser negativo" }
    }

    /** Identificador estável, usado para guardar as estrelas no aparelho. */
    val id: String get() = "${mundoId}_$indice"

    /** Posição mostrada ao jogador, que conta a partir de um. */
    val numero: Int get() = indice + 1

    companion object {
        /**
         * Depois disso a fase se encerra sem estrela e o jogo segue para a próxima forma, para que
         * uma forma difícil não prenda o participante nem o restante da sessão.
         */
        const val MAXIMO_DE_TENTATIVAS = 3
    }
}
