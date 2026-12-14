package br.edu.ufersa.cacaformas.domain.model

enum class ProblemaNoNome { VAZIO, LONGO_DEMAIS, REPETIDO }

/**
 * Regras para o nome digitado pelo facilitador. O nome é falado pela voz várias vezes durante a
 * trilha, então vale como o participante gosta de ser chamado, não necessariamente o nome completo.
 */
object NomeDeJogador {
    const val TAMANHO_MAXIMO = 30

    fun normalizar(texto: String): String = texto.trim().replace(Regex("\\s+"), " ")

    /** Dois participantes com o mesmo nome tornariam a escolha na lista e a fala ambíguas. */
    fun problema(texto: String, nomesExistentes: Collection<String>): ProblemaNoNome? {
        val nome = normalizar(texto)
        return when {
            nome.isEmpty() -> ProblemaNoNome.VAZIO
            nome.length > TAMANHO_MAXIMO -> ProblemaNoNome.LONGO_DEMAIS
            nomesExistentes.any { it.equals(nome, ignoreCase = true) } -> ProblemaNoNome.REPETIDO
            else -> null
        }
    }
}
