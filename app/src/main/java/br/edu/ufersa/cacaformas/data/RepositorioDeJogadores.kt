package br.edu.ufersa.cacaformas.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.domain.model.NomeDeJogador
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.text.Collator
import java.util.Locale
import java.util.UUID

private val Context.armazenamentoDeJogadores by preferencesDataStore(name = "jogadores")

/**
 * Participantes cadastrados no aparelho. Numa sessão guiada as mesmas pessoas revezam o mesmo
 * celular, então a lista fica guardada entre uma sessão e outra, em ordem alfabética.
 * Os nomes nunca saem do aparelho.
 */
class RepositorioDeJogadores(private val armazenamento: DataStore<Preferences>) {

    constructor(contexto: Context) : this(contexto.armazenamentoDeJogadores)

    private val ordemAlfabetica = Collator.getInstance(Locale.forLanguageTag("pt-BR"))

    val jogadores: Flow<List<Jogador>> = armazenamento.data.map { preferencias ->
        preferencias.asMap()
            .mapNotNull { (chave, valor) -> idDaChave(chave.name)?.let { id -> Jogador(id, valor as String) } }
            .sortedWith { a, b -> ordemAlfabetica.compare(a.nome, b.nome) }
    }

    fun buscar(id: String): Flow<Jogador?> = armazenamento.data
        .map { preferencias -> preferencias[chaveDoNome(id)] }
        .distinctUntilChanged()
        .map { nome -> nome?.let { Jogador(id, it) } }

    /** Quem chama confere antes, com [NomeDeJogador.problema], se o nome pode ser usado. */
    suspend fun cadastrar(nome: String): Jogador {
        val jogador = Jogador(UUID.randomUUID().toString(), NomeDeJogador.normalizar(nome))
        armazenamento.edit { preferencias -> preferencias[chaveDoNome(jogador.id)] = jogador.nome }
        return jogador
    }

    /**
     * Corrige o nome sem trocar o identificador, então estrelas e fotos continuam com a pessoa.
     * Não faz nada se o participante já tiver sido removido.
     */
    suspend fun renomear(id: String, nome: String) {
        armazenamento.edit { preferencias ->
            val chave = chaveDoNome(id)
            if (preferencias.contains(chave)) preferencias[chave] = NomeDeJogador.normalizar(nome)
        }
    }

    suspend fun remover(id: String) {
        armazenamento.edit { preferencias -> preferencias.remove(chaveDoNome(id)) }
    }

    private companion object {
        const val PREFIXO = "nome/"

        fun chaveDoNome(id: String) = stringPreferencesKey("$PREFIXO$id")

        fun idDaChave(chave: String): String? = chave.takeIf { it.startsWith(PREFIXO) }?.removePrefix(PREFIXO)
    }
}
