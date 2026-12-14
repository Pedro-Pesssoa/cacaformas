package br.edu.ufersa.cacaformas.domain.model

/**
 * Um mundo é um ambiente real onde as formas pedidas costumam existir, seguindo o princípio do
 * Currículo Funcional Natural de ensinar dentro do contexto em que a habilidade é usada. Cada forma
 * do ambiente vira uma fase da trilha, e o mundo termina quando todas elas foram encontradas.
 */
data class Mundo(
    val id: String,
    val nome: String,
    val formas: List<TipoForma>,
) {
    init {
        require(formas.isNotEmpty()) { "Um mundo precisa de ao menos uma forma" }
    }

    val fases: List<Fase> = formas.mapIndexed { posicao, forma -> Fase(id, posicao, forma) }

    fun fase(indice: Int): Fase = fases[indice]

    fun proximaDepoisDe(indice: Int): Fase? = fases.getOrNull(indice + 1)
}
