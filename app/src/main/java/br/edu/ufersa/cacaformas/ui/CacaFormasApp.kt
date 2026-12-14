package br.edu.ufersa.cacaformas.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.edu.ufersa.cacaformas.data.RepositorioDeJogadores
import br.edu.ufersa.cacaformas.domain.model.CatalogoDeMundos
import br.edu.ufersa.cacaformas.domain.model.Jogador
import br.edu.ufersa.cacaformas.ui.game.JogoScreen
import br.edu.ufersa.cacaformas.ui.inicio.InicioScreen
import br.edu.ufersa.cacaformas.ui.jogadores.JogadoresScreen
import br.edu.ufersa.cacaformas.ui.mundos.SelecaoDeMundoScreen
import br.edu.ufersa.cacaformas.ui.ranking.RankingScreen
import br.edu.ufersa.cacaformas.ui.resultado.ResultadoScreen
import br.edu.ufersa.cacaformas.ui.resumo.ResumoScreen
import br.edu.ufersa.cacaformas.ui.trilha.TrilhaScreen
import br.edu.ufersa.cacaformas.ui.voz.LocalNarrador
import br.edu.ufersa.cacaformas.ui.voz.lembrarNarrador

/**
 * Toda rota depois da escolha do participante carrega o identificador dele, para que estrelas e
 * falas sejam sempre de quem está com o celular na mão.
 */
private object Rotas {
    const val INICIO = "inicio"
    const val JOGADORES = "jogadores"
    const val MUNDOS = "mundos/{jogadorId}"
    const val TRILHA = "trilha/{jogadorId}/{mundoId}"
    const val JOGO = "jogo/{jogadorId}/{mundoId}/{indice}"
    const val RESULTADO = "resultado/{jogadorId}/{mundoId}/{indice}/{estrelas}"
    const val RESUMO = "resumo/{jogadorId}/{mundoId}"
    const val RANKING = "ranking/{mundoId}"

    fun mundos(jogadorId: String) = "mundos/$jogadorId"

    fun trilha(jogadorId: String, mundoId: String) = "trilha/$jogadorId/$mundoId"

    fun jogo(jogadorId: String, mundoId: String, indice: Int) = "jogo/$jogadorId/$mundoId/$indice"

    fun resultado(jogadorId: String, mundoId: String, indice: Int, estrelas: Int) =
        "resultado/$jogadorId/$mundoId/$indice/$estrelas"

    fun resumo(jogadorId: String, mundoId: String) = "resumo/$jogadorId/$mundoId"

    fun ranking(mundoId: String) = "ranking/$mundoId"
}

private val argJogador = navArgument("jogadorId") { type = NavType.StringType }
private val argMundo = navArgument("mundoId") { type = NavType.StringType }
private val argIndice = navArgument("indice") { type = NavType.IntType }
private val argEstrelas = navArgument("estrelas") { type = NavType.IntType }

private fun NavBackStackEntry.texto(nome: String): String = arguments?.getString(nome).orEmpty()

private fun NavBackStackEntry.numero(nome: String): Int = arguments?.getInt(nome) ?: 0

@Composable
fun CacaFormasApp() {
    val navegador = rememberNavController()
    val contexto = LocalContext.current
    val jogadores = remember { RepositorioDeJogadores(contexto.applicationContext) }
    val narrador = lembrarNarrador()

    CompositionLocalProvider(LocalNarrador provides narrador) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { margens ->
            NavHost(
                navController = navegador,
                startDestination = Rotas.INICIO,
                modifier = Modifier.padding(margens),
            ) {
                composable(Rotas.INICIO) {
                    InicioScreen(aoJogar = { navegador.navigate(Rotas.JOGADORES) })
                }

                composable(Rotas.JOGADORES) {
                    JogadoresScreen(
                        aoEscolher = { navegador.navigate(Rotas.mundos(it.id)) },
                        aoVerRanking = { navegador.navigate(Rotas.ranking(CatalogoDeMundos.todos.first().id)) },
                    )
                }

                composable(Rotas.MUNDOS, arguments = listOf(argJogador)) { entrada ->
                    ComJogador(entrada.texto("jogadorId"), jogadores) { jogador ->
                        SelecaoDeMundoScreen(
                            jogador = jogador,
                            aoEscolherMundo = { navegador.navigate(Rotas.trilha(jogador.id, it.id)) },
                            aoTrocarJogador = { navegador.popBackStack(Rotas.JOGADORES, inclusive = false) },
                        )
                    }
                }

                composable(Rotas.TRILHA, arguments = listOf(argJogador, argMundo)) { entrada ->
                    val mundoId = entrada.texto("mundoId")
                    ComJogador(entrada.texto("jogadorId"), jogadores) { jogador ->
                        TrilhaScreen(
                            jogador = jogador,
                            mundoId = mundoId,
                            aoEscolherFase = { navegador.navigate(Rotas.jogo(jogador.id, mundoId, it.indice)) },
                            aoVerResumo = { navegador.navigate(Rotas.resumo(jogador.id, mundoId)) },
                            aoVoltar = { navegador.popBackStack(Rotas.MUNDOS, inclusive = false) },
                        )
                    }
                }

                composable(Rotas.JOGO, arguments = listOf(argJogador, argMundo, argIndice)) { entrada ->
                    val mundoId = entrada.texto("mundoId")
                    val indice = entrada.numero("indice")
                    ComJogador(entrada.texto("jogadorId"), jogadores) { jogador ->
                        JogoScreen(
                            jogador = jogador,
                            mundoId = mundoId,
                            indice = indice,
                            aoConcluir = { estrelas ->
                                navegador.navigate(Rotas.resultado(jogador.id, mundoId, indice, estrelas)) {
                                    popUpTo(Rotas.TRILHA)
                                }
                            },
                            aoDesistir = { navegador.popBackStack(Rotas.TRILHA, inclusive = false) },
                        )
                    }
                }

                composable(
                    route = Rotas.RESULTADO,
                    arguments = listOf(argJogador, argMundo, argIndice, argEstrelas),
                ) { entrada ->
                    val mundoId = entrada.texto("mundoId")
                    ComJogador(entrada.texto("jogadorId"), jogadores) { jogador ->
                        ResultadoScreen(
                            jogador = jogador,
                            mundoId = mundoId,
                            indice = entrada.numero("indice"),
                            estrelas = entrada.numero("estrelas"),
                            aoJogarProxima = { proximo ->
                                navegador.navigate(Rotas.jogo(jogador.id, mundoId, proximo)) {
                                    popUpTo(Rotas.TRILHA)
                                }
                            },
                            aoVerResumo = {
                                navegador.navigate(Rotas.resumo(jogador.id, mundoId)) { popUpTo(Rotas.TRILHA) }
                            },
                            aoVoltarParaTrilha = { navegador.popBackStack(Rotas.TRILHA, inclusive = false) },
                        )
                    }
                }

                composable(Rotas.RESUMO, arguments = listOf(argJogador, argMundo)) { entrada ->
                    ComJogador(entrada.texto("jogadorId"), jogadores) { jogador ->
                        ResumoScreen(
                            jogador = jogador,
                            mundoId = entrada.texto("mundoId"),
                            aoPassarAVez = { navegador.popBackStack(Rotas.JOGADORES, inclusive = false) },
                            aoVerRanking = { navegador.navigate(Rotas.ranking(entrada.texto("mundoId"))) },
                            aoEscolherOutroLugar = { navegador.popBackStack(Rotas.MUNDOS, inclusive = false) },
                        )
                    }
                }

                composable(Rotas.RANKING, arguments = listOf(argMundo)) { entrada ->
                    RankingScreen(mundoId = entrada.texto("mundoId"), aoVoltar = { navegador.popBackStack() })
                }
            }
        }
    }
}

/**
 * Carrega o participante da rota antes de desenhar a tela, para que cada tela e cada ViewModel já
 * nasçam sabendo de quem é a vez. A leitura é local e leva só um instante.
 */
@Composable
private fun ComJogador(
    jogadorId: String,
    repositorio: RepositorioDeJogadores,
    conteudo: @Composable (Jogador) -> Unit,
) {
    val jogador by remember(jogadorId) { repositorio.buscar(jogadorId) }
        .collectAsStateWithLifecycle(initialValue = null)
    jogador?.let { conteudo(it) }
}
