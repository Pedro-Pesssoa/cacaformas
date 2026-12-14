package br.edu.ufersa.cacaformas.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DicasTest {

    @Test
    fun semErroNemAjudaFicaSoOPedido() {
        assertEquals(NivelDeDica.PEDIDO, Dicas.nivel(erros = 0, adiantadas = 0))
    }

    @Test
    fun cadaErroSobeUmNivel() {
        assertEquals(NivelDeDica.CARACTERISTICA, Dicas.nivel(erros = 1, adiantadas = 0))
        assertEquals(NivelDeDica.EXEMPLO, Dicas.nivel(erros = 2, adiantadas = 0))
    }

    @Test
    fun oNivelNaoPassaDoExemplo() {
        assertEquals(NivelDeDica.EXEMPLO, Dicas.nivel(erros = 5, adiantadas = 7))
    }

    @Test
    fun aDicaAdiantadaPeloFacilitadorNaoVoltaAtras() {
        assertEquals(NivelDeDica.EXEMPLO, Dicas.nivel(erros = 1, adiantadas = 2))
    }

    @Test
    fun noPedidoNaoHaDica() {
        assertNull(Dicas.texto(NivelDeDica.PEDIDO, "sala", TipoForma.CIRCULO))
    }

    @Test
    fun oExemploUsaOObjetoDoComodo() {
        assertEquals(
            "Procure algo como um prato.",
            Dicas.texto(NivelDeDica.EXEMPLO, "cozinha", TipoForma.CIRCULO),
        )
    }

    @Test
    fun todasAsFasesDoCatalogoTemCaracteristicaEExemplo() {
        for (mundo in CatalogoDeMundos.todos) {
            for (fase in mundo.fases) {
                assertTrue(Dicas.caracteristica(fase.forma).isNotBlank())
                assertTrue(Dicas.exemplo(mundo.id, fase.forma).isNotBlank())
            }
        }
    }
}
