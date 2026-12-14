package br.edu.ufersa.cacaformas.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Testa a lógica dos repositórios (chaves, separação por participante, ordem e remoção) sobre um
 * armazenamento em memória com o mesmo contrato do DataStore. A gravação em disco em si é da
 * biblioteca, e a variante Android dela não roda no Windows fora do aparelho.
 */
class RepositoriosTest {
    private class ArmazenamentoEmMemoria : DataStore<Preferences> {
        private val atual = MutableStateFlow(emptyPreferences())
        private val trava = Mutex()

        override val data: Flow<Preferences> = atual

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            trava.withLock { transform(atual.value).also { atual.value = it } }
    }

    private val jogadores = RepositorioDeJogadores(ArmazenamentoEmMemoria())
    private val progresso = RepositorioDeProgresso(ArmazenamentoEmMemoria())

    @Test
    fun participantesFicamEmOrdemAlfabetica() = runBlocking {
        jogadores.cadastrar("Bruno")
        jogadores.cadastrar("  ana ")
        jogadores.cadastrar("Álvaro")

        assertEquals(listOf("Álvaro", "ana", "Bruno"), jogadores.jogadores.first().map { it.nome })
    }

    @Test
    fun participanteRemovidoSomeDaLista() = runBlocking {
        val ana = jogadores.cadastrar("Ana")
        jogadores.cadastrar("Bruno")

        jogadores.remover(ana.id)

        assertEquals(listOf("Bruno"), jogadores.jogadores.first().map { it.nome })
        assertNull(jogadores.buscar(ana.id).first())
    }

    @Test
    fun corrigirONomeMantemOMesmoParticipante() = runBlocking {
        val digitadoErrado = jogadores.cadastrar("Cralos")
        jogadores.cadastrar("Bruno")

        jogadores.renomear(digitadoErrado.id, "  Carlos ")

        assertEquals(listOf("Bruno", "Carlos"), jogadores.jogadores.first().map { it.nome })
        assertEquals("Carlos", jogadores.buscar(digitadoErrado.id).first()?.nome)
    }

    @Test
    fun corrigirONomeDeQuemFoiRemovidoNaoOTrazDeVolta() = runBlocking {
        val ana = jogadores.cadastrar("Ana")
        jogadores.remover(ana.id)

        jogadores.renomear(ana.id, "Ana Maria")

        assertTrue(jogadores.jogadores.first().isEmpty())
    }

    @Test
    fun estrelasDeUmParticipanteNaoAparecemParaOutro() = runBlocking {
        progresso.registrarEstrelas("ana", "sala_0", 3)
        progresso.registrarEstrelas("bruno", "sala_1", 1)

        assertEquals(mapOf("sala_0" to 3), progresso.estrelasDe("ana").first())
        assertEquals(mapOf("sala_1" to 1), progresso.estrelasDe("bruno").first())
    }

    @Test
    fun guardaOMelhorResultadoDeCadaFase() = runBlocking {
        progresso.registrarEstrelas("ana", "sala_0", 2)
        progresso.registrarEstrelas("ana", "sala_0", 0)
        progresso.registrarEstrelas("ana", "sala_0", 1)

        assertEquals(2, progresso.estrelasDe("ana").first()["sala_0"])
    }

    @Test
    fun faseSemAcertoFicaRegistradaComZero() = runBlocking {
        progresso.registrarEstrelas("ana", "sala_0", 0)

        assertEquals(mapOf("sala_0" to 0), progresso.estrelasDe("ana").first())
    }

    @Test
    fun estrelasDeTodosAgrupaPorParticipante() = runBlocking {
        progresso.registrarEstrelas("ana", "sala_0", 3)
        progresso.registrarEstrelas("ana", "sala_1", 0)
        progresso.registrarEstrelas("bruno", "cozinha_2", 2)

        assertEquals(
            mapOf(
                "ana" to mapOf("sala_0" to 3, "sala_1" to 0),
                "bruno" to mapOf("cozinha_2" to 2),
            ),
            progresso.estrelasDeTodos.first(),
        )
    }

    @Test
    fun apagarOProgressoDeUmParticipanteNaoMexeNosOutros() = runBlocking {
        progresso.registrarEstrelas("ana", "sala_0", 3)
        progresso.registrarEstrelas("ana", "cozinha_1", 2)
        progresso.registrarEstrelas("bruno", "sala_0", 1)

        progresso.apagarProgressoDe("ana")

        assertTrue(progresso.estrelasDe("ana").first().isEmpty())
        assertEquals(mapOf("sala_0" to 1), progresso.estrelasDe("bruno").first())
    }
}
