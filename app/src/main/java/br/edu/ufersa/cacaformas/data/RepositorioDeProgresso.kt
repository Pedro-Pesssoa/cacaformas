package br.edu.ufersa.cacaformas.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max

private val Context.armazenamento by preferencesDataStore(name = "progresso")

/**
 * Guarda, por participante e por fase da trilha, o melhor número de estrelas já conquistado no
 * aparelho. Uma fase jogada até a última tentativa sem acerto fica registrada com zero estrelas.
 */
class RepositorioDeProgresso(private val armazenamento: DataStore<Preferences>) {

    constructor(contexto: Context) : this(contexto.armazenamento)

    /** Estrelas de um participante, indexadas pelo identificador da fase. */
    fun estrelasDe(jogadorId: String): Flow<Map<String, Int>> = armazenamento.data.map { preferencias ->
        preferencias.asMap().entries
            .mapNotNull { (chave, valor) ->
                Chave.ler(chave.name)?.takeIf { it.jogadorId == jogadorId }?.let { it.faseId to valor as Int }
            }
            .toMap()
    }

    /** Estrelas de todos os participantes, agrupadas por participante e depois por fase. */
    val estrelasDeTodos: Flow<Map<String, Map<String, Int>>> = armazenamento.data.map { preferencias ->
        preferencias.asMap().entries
            .mapNotNull { (chave, valor) -> Chave.ler(chave.name)?.let { it to valor as Int } }
            .groupBy({ (chave, _) -> chave.jogadorId }, { (chave, estrelas) -> chave.faseId to estrelas })
            .mapValues { (_, fases) -> fases.toMap() }
    }

    suspend fun registrarEstrelas(jogadorId: String, faseId: String, estrelas: Int) {
        armazenamento.edit { preferencias ->
            val chave = intPreferencesKey(Chave(jogadorId, faseId).texto)
            preferencias[chave] = max(preferencias[chave] ?: 0, estrelas)
        }
    }

    suspend fun apagarProgressoDe(jogadorId: String) {
        armazenamento.edit { preferencias ->
            preferencias.asMap().keys
                .filter { Chave.ler(it.name)?.jogadorId == jogadorId }
                .forEach { preferencias.remove(it) }
        }
    }

    /**
     * Formato `estrelas/<participante>/<fase>`. Chaves fora desse formato, como as da versão
     * anterior a haver participantes, são ignoradas.
     */
    private data class Chave(val jogadorId: String, val faseId: String) {
        val texto: String get() = "$PREFIXO$jogadorId/$faseId"

        companion object {
            private const val PREFIXO = "estrelas/"

            fun ler(texto: String): Chave? {
                if (!texto.startsWith(PREFIXO)) return null
                val partes = texto.removePrefix(PREFIXO).split("/")
                return if (partes.size == 2) Chave(partes[0], partes[1]) else null
            }
        }
    }
}
