package br.edu.ufersa.cacaformas.domain.game

import br.edu.ufersa.cacaformas.domain.model.EstadoPartida
import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.Jogador

abstract class Partida(
    val id: String,
    protected val jogador: Jogador,
    formas: List<FormaGeometrica>,
) {
    init {
        require(formas.isNotEmpty()) { "Uma partida precisa de ao menos uma forma" }
    }

    private val formasRestantes = ArrayDeque(formas)

    var formaAtual: FormaGeometrica = formasRestantes.removeFirst()
        private set

    var estado: EstadoPartida = EstadoPartida.EM_ANDAMENTO
        private set

    val pontuacao: Int get() = jogador.pontuacao

    fun registrarResposta(formaIdentificada: FormaGeometrica): Boolean {
        check(estado == EstadoPartida.EM_ANDAMENTO) { "A partida já foi finalizada" }
        val correta = formaIdentificada == formaAtual
        if (correta) atribuirPontuacao()
        return correta
    }

    fun proximaForma(): FormaGeometrica? {
        check(estado == EstadoPartida.EM_ANDAMENTO) { "A partida já foi finalizada" }
        val proxima = formasRestantes.removeFirstOrNull()
        if (proxima == null) {
            finalizar()
            return null
        }
        formaAtual = proxima
        return proxima
    }

    fun finalizar() {
        estado = EstadoPartida.FINALIZADA
    }

    protected abstract fun atribuirPontuacao()

    companion object {
        const val PONTOS_POR_ACERTO = 10
    }
}
