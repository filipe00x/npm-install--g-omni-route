package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * Uma missão do quadro: uma luta com recompensa. O prêmio vem do nível da missão (veja
 * [Progressao.experienciaDaMissao]): quanto mais o herói passa do nível dela, menos ela paga. Feita de
 * novo, paga a metade. A [principal] é a do chefe da área: paga o dobro e levanta o teto de nível.
 */
class Missao(
    val id: String,
    val nome: String,
    val descricao: String,
    val encontro: Encontro,
    val principal: Boolean = false,
) {
    val nivel: Int get() = encontro.nivel ?: encontro.monstros.maxOf { it.especie.nivel }

    /** O marco que a missão deixa na partida quando é feita. */
    val marco: String get() = "missao.$id"

    /** A experiência que a missão paga a um herói do [nivelDoHeroi], na primeira vez. */
    fun experiencia(nivelDoHeroi: Int): Int = Progressao.experienciaDaMissao(nivelDoHeroi, nivel, principal)

    /** O ouro que a missão paga na primeira vez. */
    val ouro: Int get() = Progressao.ouroDaMissao(nivel, principal)
}

/** As missões dos quadros, por região. */
object Missoes {
    /** Feita de novo, a missão paga esta parte do prêmio. */
    const val PARTE_DE_NOVO = 0.5f

    /** As missões do Vale do Trigo, do nível 2 ao 8. */
    val DO_VALE: List<Missao> = listOf(
        Missao(
            "vale.javalis", "Javalis na estrada",
            "Dois javalis corrompidos fecham o cruzamento. Use as pedras e as cercas: quem bate fica tonto.",
            Encontro(
                "vale.javalis", "Javalis na estrada", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 15.5f, zonaColuna = 11.5f, zonaLinha = 14f,
                monstros = listOf(Encontros.m(Especie.JAVALI, 15.5f, 13.5f), Encontros.m(Especie.JAVALI, 8.5f, 14.5f)),
                nivel = 2, semente = 21,
            ),
        ),
        Missao(
            "vale.espantalhos", "Espantalhos no trigal",
            "O Seu Inaba jura que os espantalhos do trigal grande se mexem. E chamam corvos.",
            Encontro(
                "vale.espantalhos", "Espantalhos no trigal", Regiao.VALE_DO_TRIGO,
                heroiColuna = 12.5f, heroiLinha = 21.5f, zonaColuna = 17f, zonaLinha = 21f,
                monstros = listOf(
                    Encontros.m(Especie.ESPANTALHO, 16.5f, 20.5f, dormindo = true),
                    Encontros.m(Especie.ESPANTALHO, 19.5f, 22.5f, dormindo = true),
                    Encontros.m(Especie.CORVO, 18f, 19f),
                ),
                nivel = 4, semente = 23,
            ),
        ),
        Missao(
            "vale.diabretes", "Diabretes no rio",
            "Diabretes atiram fogo da beira do rio. As árvores seguram as bolas de fogo.",
            Encontro(
                "vale.diabretes", "Diabretes no rio", Regiao.VALE_DO_TRIGO,
                heroiColuna = 20.5f, heroiLinha = 13.5f, zonaColuna = 20f, zonaLinha = 14f,
                monstros = listOf(
                    Encontros.m(Especie.DIABRETE, 22.5f, 17.5f),
                    Encontros.m(Especie.DIABRETE, 16.5f, 13.5f),
                    Encontros.m(Especie.CORVO, 22f, 11f),
                    Encontros.m(Especie.CORVO, 18f, 12f),
                ),
                nivel = 6, semente = 29,
            ),
        ),
        Missao(
            "vale.ronda", "A ronda do vale",
            "Patrulha completa pelo cruzamento: um pouco de cada monstro do vale, mais fortes.",
            Encontro(
                "vale.ronda", "A ronda do vale", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 12.5f, zonaColuna = 11f, zonaLinha = 12.5f,
                monstros = listOf(
                    Encontros.m(Especie.JAVALI, 15.5f, 13.5f),
                    Encontros.m(Especie.DIABRETE, 8.5f, 13.5f),
                    Encontros.m(Especie.ESPANTALHO, 6.5f, 11.5f, dormindo = true),
                    Encontros.m(Especie.CORVO, 13f, 9f),
                ),
                nivel = 8, semente = 31,
            ),
        ),
    )

    /** As missões do quadro da região. */
    fun da(r: Regiao): List<Missao> = when (r) {
        Regiao.VALE_DO_TRIGO -> DO_VALE
        else -> emptyList()
    }
}
