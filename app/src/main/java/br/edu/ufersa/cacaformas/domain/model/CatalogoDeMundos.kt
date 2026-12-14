package br.edu.ufersa.cacaformas.domain.model

/**
 * Os mundos estão em ordem crescente de repertório, então a trilha também fica mais longa a cada
 * um. Nenhum depende do anterior: quem conduz a atividade escolhe o ambiente em que a turma está.
 */
object CatalogoDeMundos {
    val SALA = Mundo(
        id = "sala",
        nome = "Sala",
        formas = listOf(TipoForma.CIRCULO, TipoForma.RETANGULO),
    )

    val COZINHA = Mundo(
        id = "cozinha",
        nome = "Cozinha",
        formas = listOf(TipoForma.CIRCULO, TipoForma.QUADRADO, TipoForma.RETANGULO),
    )

    val SALA_DE_AULA = Mundo(
        id = "sala_de_aula",
        nome = "Sala de aula",
        formas = listOf(TipoForma.CIRCULO, TipoForma.RETANGULO, TipoForma.QUADRADO, TipoForma.TRIANGULO),
    )

    val todos = listOf(SALA, COZINHA, SALA_DE_AULA)

    fun porId(id: String): Mundo = todos.first { it.id == id }
}
