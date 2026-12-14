package br.edu.ufersa.cacaformas.recognition

import br.edu.ufersa.cacaformas.domain.model.TipoForma

data class MedidasDoContorno(
    val vertices: Int,
    val convexo: Boolean,
    val circularidade: Double,
    val proporcao: Double,
)

object ClassificadorDeContorno {
    const val PROPORCAO_MINIMA_QUADRADO = 0.85
    const val CIRCULARIDADE_MINIMA_CIRCULO = 0.85

    fun classificar(medidas: MedidasDoContorno): TipoForma? = when {
        medidas.vertices == 3 && medidas.convexo -> TipoForma.TRIANGULO
        medidas.vertices == 4 && medidas.convexo ->
            if (medidas.proporcao >= PROPORCAO_MINIMA_QUADRADO) TipoForma.QUADRADO else TipoForma.RETANGULO
        medidas.vertices > 4 && medidas.circularidade >= CIRCULARIDADE_MINIMA_CIRCULO -> TipoForma.CIRCULO
        else -> null
    }
}
