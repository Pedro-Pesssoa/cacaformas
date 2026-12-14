package br.edu.ufersa.cacaformas.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Cobre a organização das fotos por participante e por fase. A gravação em si usa a compressão de
 * imagem do Android, que não existe fora do aparelho, então aqui os arquivos são criados à mão.
 */
class RepositorioDeFotosTest {
    @get:Rule
    val pasta = TemporaryFolder()

    private fun repositorio() = RepositorioDeFotos(pasta.root)

    private fun criarFoto(jogadorId: String, faseId: String) =
        File(File(pasta.root, jogadorId), "$faseId.jpg").apply {
            parentFile?.mkdirs()
            writeText("foto")
        }

    @Test
    fun faseSemAcertoNaoTemFoto() {
        assertNull(repositorio().fotoDe("ana", "sala_0"))
    }

    @Test
    fun aFotoEDoParticipanteEDaFaseCertos() {
        val esperada = criarFoto("ana", "sala_1")

        assertEquals(esperada, repositorio().fotoDe("ana", "sala_1"))
        assertNull(repositorio().fotoDe("ana", "sala_0"))
        assertNull(repositorio().fotoDe("bruno", "sala_1"))
    }

    @Test
    fun apagarAsFotosDeUmParticipanteNaoMexeNasDosOutros() {
        criarFoto("ana", "sala_0")
        criarFoto("ana", "cozinha_2")
        criarFoto("bruno", "sala_0")

        repositorio().apagarFotosDe("ana")

        assertNull(repositorio().fotoDe("ana", "sala_0"))
        assertNull(repositorio().fotoDe("ana", "cozinha_2"))
        assertNotNull(repositorio().fotoDe("bruno", "sala_0"))
    }
}
