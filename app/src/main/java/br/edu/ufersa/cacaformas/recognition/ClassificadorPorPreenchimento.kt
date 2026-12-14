package br.edu.ufersa.cacaformas.recognition

import br.edu.ufersa.cacaformas.domain.model.TipoForma

data class MedidasDePreenchimento(
    val retangulo: Double,
    val circulo: Double,
    val triangulo: Double,
    val proporcao: Double,
)

object ClassificadorPorPreenchimento {
    const val PREENCHIMENTO_MINIMO = 0.78

    fun classificar(medidas: MedidasDePreenchimento): TipoForma? {
        val candidatos = listOf(
            medidas.retangulo to TipoForma.RETANGULO,
            medidas.circulo to TipoForma.CIRCULO,
            medidas.triangulo to TipoForma.TRIANGULO,
        )
        val (valor, tipo) = candidatos.maxBy { it.first }
        if (valor < PREENCHIMENTO_MINIMO) return null
        return if (tipo == TipoForma.RETANGULO && medidas.proporcao >= ClassificadorDeContorno.PROPORCAO_MINIMA_QUADRADO) {
            TipoForma.QUADRADO
        } else {
            tipo
        }
    }
}
