package br.edu.ufersa.cacaformas.recognition

import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClassificadorPorPreenchimentoTest {

    private fun medidas(
        retangulo: Double = 0.0,
        circulo: Double = 0.0,
        triangulo: Double = 0.0,
        proporcao: Double = 0.5,
    ) = MedidasDePreenchimento(retangulo, circulo, triangulo, proporcao)

    @Test
    fun escolheAFormaQueMelhorPreencheOContorno() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(retangulo = 0.80, circulo = 0.84, triangulo = 0.62),
        )

        assertEquals(TipoForma.CIRCULO, resultado)
    }

    @Test
    fun retanguloComLadosProximosViraQuadrado() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(retangulo = 0.91, circulo = 0.84, proporcao = 0.90),
        )

        assertEquals(TipoForma.QUADRADO, resultado)
    }

    @Test
    fun retanguloAlongadoContinuaRetangulo() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(retangulo = 0.94, circulo = 0.47, proporcao = 0.58),
        )

        assertEquals(TipoForma.RETANGULO, resultado)
    }

    @Test
    fun trianguloEReconhecidoQuandoPreencheMelhorQueOsOutros() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(retangulo = 0.73, circulo = 0.21, triangulo = 0.82),
        )

        assertEquals(TipoForma.TRIANGULO, resultado)
    }

    @Test
    fun contornoQueNaoPreencheNenhumaFormaNaoEReconhecido() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(retangulo = 0.70, circulo = 0.65, triangulo = 0.60),
        )

        assertNull(resultado)
    }

    @Test
    fun aceitaExatamenteNoLimiarMinimo() {
        val resultado = ClassificadorPorPreenchimento.classificar(
            medidas(circulo = ClassificadorPorPreenchimento.PREENCHIMENTO_MINIMO),
        )

        assertEquals(TipoForma.CIRCULO, resultado)
    }
}
