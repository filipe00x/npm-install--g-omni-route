package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.mundo.Regiao

/** Um monstro de um [Bando], a ([dc], [dl]) tiles do meio do bando. */
class MonstroDoBando(val especie: Especie, val dc: Float, val dl: Float, val dormindo: Boolean = false)

/**
 * Um bando que anda solto pelo mapa da região, à vista. Quando o herói chega perto, a luta começa ali mesmo,
 * com cada monstro onde estava, sem tela de carregamento: é o mesmo mapa.
 *
 * [zonas] são os nomes das áreas do mapa por onde o bando anda (vazio: qualquer área fora da vila).
 * [nivelMinimo] é o nível do herói a partir do qual ele aparece. [peso] é a chance relativa de ser sorteado
 * entre os bandos da mesma área.
 */
class Bando(
    val id: String,
    val nome: String,
    val monstros: List<MonstroDoBando>,
    val zonas: List<String> = emptyList(),
    val nivelMinimo: Int = 1,
    val peso: Float = 1f,
) {
    /**
     * A luta com o bando no meio ([coluna], [linha]) e o herói em ([heroiColuna], [heroiLinha]), em tiles,
     * com os monstros no [nivel]. A zona da luta fica entre os dois. [noMapa] é o lugar fechado em que o
     * bando estava (a Toca), ou null no mapa de fora.
     */
    fun encontro(
        regiao: Regiao,
        coluna: Float,
        linha: Float,
        heroiColuna: Float,
        heroiLinha: Float,
        nivel: Int,
        semente: Int,
        noMapa: String? = null,
    ): Encontro = Encontro(
        "bando.$id", nome, regiao, heroiColuna, heroiLinha,
        zonaColuna = (coluna + heroiColuna) / 2f, zonaLinha = (linha + heroiLinha) / 2f,
        monstros = monstros.map { MonstroNoEncontro(it.especie, coluna + it.dc, linha + it.dl, it.dormindo) },
        nivel = nivel, semente = semente, noMapa = noMapa,
    )
}

/** Os bandos de cada região. */
object Bandos {
    private fun m(e: Especie, dc: Float, dl: Float, dormindo: Boolean = false) = MonstroDoBando(e, dc, dl, dormindo)

    /** Os bandos do Vale do Trigo. */
    val DO_VALE: List<Bando> = listOf(
        Bando(
            "corvos", "Corvos",
            listOf(m(Especie.CORVO, 0f, 0f), m(Especie.CORVO, 1.2f, -0.6f), m(Especie.CORVO, -1f, 0.7f)),
        ),
        Bando(
            "javalis", "Dupla de javalis",
            listOf(m(Especie.JAVALI, 0f, 0f), m(Especie.JAVALI, 1.6f, 0.6f)),
            zonas = listOf("Pomar", "Lagoa dos Sapos", "Beira do Bosque", "Pedreira"),
            nivelMinimo = 3,
        ),
        Bando(
            "trigal", "Trigal",
            listOf(m(Especie.ESPANTALHO, 0f, 0f, dormindo = true), m(Especie.CORVO, 1f, -1f), m(Especie.CORVO, -1.2f, -0.4f)),
            zonas = listOf("Trigal Grande", "Fazenda do Seu Inaba", "Campos Queimados"),
            nivelMinimo = 5,
        ),
        Bando(
            "fogo", "Fogo na beira",
            listOf(m(Especie.DIABRETE, 0f, 0f), m(Especie.DIABRETE, 1.5f, 1f), m(Especie.CORVO, -1f, -1f)),
            zonas = listOf("Campos Queimados", "Pedreira", "Toca das Brasas", "Lagoa dos Sapos", "Túnel da Toca"),
            nivelMinimo = 8,
        ),
        Bando(
            "ronda", "Ronda",
            listOf(
                m(Especie.JAVALI, 0f, 0f), m(Especie.DIABRETE, 1.5f, -1f),
                m(Especie.ESPANTALHO, -1.5f, 0.5f), m(Especie.CORVO, 0.5f, -1.5f),
            ),
            zonas = listOf("Pedreira", "Toca das Brasas", "Beira do Bosque", "Cemitério"),
            nivelMinimo = 15,
            peso = 0.6f,
        ),
    )

    /** Os bandos da região (as outras ainda não têm mapa). */
    fun da(r: Regiao): List<Bando> = when (r) {
        Regiao.VALE_DO_TRIGO -> DO_VALE
        else -> emptyList()
    }
}
