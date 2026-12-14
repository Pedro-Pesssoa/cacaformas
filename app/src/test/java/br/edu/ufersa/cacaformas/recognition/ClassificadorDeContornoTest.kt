package br.edu.ufersa.cacaformas.recognition

import br.edu.ufersa.cacaformas.domain.model.TipoForma
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ClassificadorDeContornoTest {

    private fun medidas(
        vertices: Int,
        convexo: Boolean = true,
        circularidade: Double = 0.0,
        proporcao: Double = 1.0,
    ) = MedidasDoContorno(vertices, convexo, circularidade, proporcao)

    @Test
    fun tresVerticesConvexosSaoTriangulo() {
        assertEquals(TipoForma.TRIANGULO, ClassificadorDeContorno.classificar(medidas(vertices = 3)))
    }

    @Test
    fun triangulosNaoConvexosNaoSaoReconhecidos() {
        assertNull(ClassificadorDeContorno.classificar(medidas(vertices = 3, convexo = false)))
    }

    @Test
    fun quatroVerticesComLadosProximosSaoQuadrado() {
        assertEquals(TipoForma.QUADRADO, ClassificadorDeContorno.classificar(medidas(vertices = 4, proporcao = 0.95)))
    }

    @Test
    fun proporcaoNoLimiteMinimoAindaEQuadrado() {
        val proporcao = ClassificadorDeContorno.PROPORCAO_MINIMA_QUADRADO
        assertEquals(TipoForma.QUADRADO, ClassificadorDeContorno.classificar(medidas(vertices = 4, proporcao = proporcao)))
    }

    @Test
    fun quatroVerticesAlongadosSaoRetangulo() {
        assertEquals(TipoForma.RETANGULO, ClassificadorDeContorno.classificar(medidas(vertices = 4, proporcao = 0.4)))
    }

    @Test
    fun quadrilateroNaoConvexoNaoEReconhecido() {
        assertNull(ClassificadorDeContorno.classificar(medidas(vertices = 4, convexo = false, proporcao = 0.4)))
    }

    @Test
    fun muitosVerticesEBoaCircularidadeSaoCirculo() {
        assertEquals(TipoForma.CIRCULO, ClassificadorDeContorno.classificar(medidas(vertices = 8, circularidade = 0.95)))
    }

    @Test
    fun muitosVerticesComBaixaCircularidadeNaoSaoReconhecidos() {
        assertNull(ClassificadorDeContorno.classificar(medidas(vertices = 8, circularidade = 0.5)))
    }

    @Test
    fun menosDeTresVerticesNaoSaoReconhecidos() {
        assertNull(ClassificadorDeContorno.classificar(medidas(vertices = 2)))
    }
}
