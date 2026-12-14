package br.edu.ufersa.cacaformas.domain.game

import br.edu.ufersa.cacaformas.domain.model.FormaGeometrica
import br.edu.ufersa.cacaformas.domain.model.Jogador

class PartidaIndividual(
    id: String,
    jogador: Jogador,
    formas: List<FormaGeometrica>,
) : Partida(id, jogador, formas) {

    override fun atribuirPontuacao() {
        jogador.adicionarPontos(PONTOS_POR_ACERTO)
    }
}
