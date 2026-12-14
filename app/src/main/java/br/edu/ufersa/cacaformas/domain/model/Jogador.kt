package br.edu.ufersa.cacaformas.domain.model

class Jogador(val id: String, val nome: String) {
    var pontuacao: Int = 0
        private set

    fun adicionarPontos(pontos: Int) {
        require(pontos >= 0) { "Pontos não podem ser negativos" }
        pontuacao += pontos
    }
}
