package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.ValeDoTrigo

/** Um monstro de um encontro: a espécie, onde ele começa (em tiles) e se está dormindo. */
class MonstroNoEncontro(val especie: Especie, val coluna: Float, val linha: Float, val dormindo: Boolean = false)

/**
 * Uma luta pronta para começar: em que região, onde o herói e os monstros começam (em tiles) e o
 * centro da zona da luta. O [nivel] é o dos monstros (sem ele, cada um fica no nível da espécie).
 * Nas lutas da história não dá para fugir.
 */
class Encontro(
    val id: String,
    val nome: String,
    val regiao: Regiao,
    val heroiColuna: Float,
    val heroiLinha: Float,
    val zonaColuna: Float,
    val zonaLinha: Float,
    val monstros: List<MonstroNoEncontro>,
    val nivel: Int? = null,
    val podeFugir: Boolean = true,
    val semente: Int = 1,
) {
    val mapa: MapaRegiao get() = Encontros.mapaDa(regiao)

    /** Os monstros prontos para a luta. */
    fun inimigos(): List<Inimigo> = monstros.map {
        Inimigo(it.especie, it.coluna * TILE, it.linha * TILE, it.dormindo, nivel ?: it.especie.nivel)
    }
}

/**
 * Uma missão do quadro: uma luta com recompensa. As patrulhas podem ser feitas quantas vezes o jogador
 * quiser, para subir de nível.
 */
class Missao(
    val id: String,
    val nome: String,
    val descricao: String,
    val encontro: Encontro,
    val experiencia: Int,
    val ouro: Int,
) {
    val nivel: Int get() = encontro.nivel ?: encontro.monstros.maxOf { it.especie.nivel }
}

/** As lutas do jogo, por região. */
object Encontros {
    fun mapaDa(r: Regiao): MapaRegiao = when (r) {
        Regiao.VALE_DO_TRIGO -> ValeDoTrigo.mapa
        // As outras regiões ainda não têm mapa: até lá, as lutas delas acontecem no Vale do Trigo.
        else -> ValeDoTrigo.mapa
    }

    private fun m(e: Especie, c: Float, l: Float, dormindo: Boolean = false) = MonstroNoEncontro(e, c, l, dormindo)

    // ---- O prólogo ------------------------------------------------------------------------

    /** O treino com o Piaro, ao lado da cabana dele: o boneco de palha. */
    val TREINO = Encontro(
        "treino", "O treino do Piaro", Regiao.VALE_DO_TRIGO,
        heroiColuna = 4.5f, heroiLinha = 23.5f, zonaColuna = 6.5f, zonaLinha = 23f,
        monstros = listOf(m(Especie.BONECO, 8.5f, 23.5f)),
        podeFugir = false, semente = 3,
    )

    /** O javali que comeu o chapéu do Seu Inaba, no trigal pequeno da vila. */
    val JAVALI = Encontro(
        "javali", "O javali do trigal", Regiao.VALE_DO_TRIGO,
        heroiColuna = 11.5f, heroiLinha = 10.5f, zonaColuna = 9f, zonaLinha = 10f,
        monstros = listOf(m(Especie.JAVALI, 6.5f, 9.5f)),
        podeFugir = false, semente = 5,
    )

    /** O ataque a Vila Aurora: os diabretes e os corvos chegam pela ponte, com um espantalho andando. */
    val ATAQUE = Encontro(
        "ataque", "O ataque à vila", Regiao.VALE_DO_TRIGO,
        heroiColuna = 21.5f, heroiLinha = 12.5f, zonaColuna = 23.5f, zonaLinha = 12.5f,
        monstros = listOf(
            m(Especie.DIABRETE, 27.5f, 10.5f),
            m(Especie.CORVO, 25f, 9f),
            m(Especie.CORVO, 26f, 15f),
            m(Especie.ESPANTALHO, 28.5f, 12.5f),
            m(Especie.DIABRETE, 27.5f, 14.5f),
        ),
        podeFugir = false, semente = 11,
    )

    // ---- As missões do Vale do Trigo ------------------------------------------------------

    val MISSOES_DO_VALE: List<Missao> = listOf(
        Missao(
            "vale.javalis", "Javalis na estrada",
            "Dois javalis corrompidos fecham o cruzamento. Use as pedras e as cercas: quem bate fica tonto.",
            Encontro(
                "vale.javalis", "Javalis na estrada", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 15.5f, zonaColuna = 11.5f, zonaLinha = 14f,
                monstros = listOf(m(Especie.JAVALI, 15.5f, 13.5f), m(Especie.JAVALI, 8.5f, 14.5f)),
                nivel = 2, semente = 21,
            ),
            experiencia = 30, ouro = 25,
        ),
        Missao(
            "vale.espantalhos", "Espantalhos no trigal",
            "O Seu Inaba jura que os espantalhos do trigal grande se mexem. E chamam corvos.",
            Encontro(
                "vale.espantalhos", "Espantalhos no trigal", Regiao.VALE_DO_TRIGO,
                heroiColuna = 12.5f, heroiLinha = 21.5f, zonaColuna = 17f, zonaLinha = 21f,
                monstros = listOf(
                    m(Especie.ESPANTALHO, 16.5f, 20.5f, dormindo = true),
                    m(Especie.ESPANTALHO, 19.5f, 22.5f, dormindo = true),
                    m(Especie.CORVO, 18f, 19f),
                ),
                nivel = 3, semente = 23,
            ),
            experiencia = 45, ouro = 35,
        ),
        Missao(
            "vale.diabretes", "Diabretes no rio",
            "Diabretes atiram fogo da beira do rio. As árvores seguram as bolas de fogo.",
            Encontro(
                "vale.diabretes", "Diabretes no rio", Regiao.VALE_DO_TRIGO,
                heroiColuna = 20.5f, heroiLinha = 13.5f, zonaColuna = 20f, zonaLinha = 14f,
                monstros = listOf(
                    m(Especie.DIABRETE, 22.5f, 17.5f),
                    m(Especie.DIABRETE, 16.5f, 13.5f),
                    m(Especie.CORVO, 22f, 11f),
                    m(Especie.CORVO, 18f, 12f),
                ),
                nivel = 3, semente = 29,
            ),
            experiencia = 50, ouro = 40,
        ),
        Missao(
            "vale.ronda", "A ronda do vale",
            "Patrulha completa pelo cruzamento: um pouco de cada monstro do vale, mais fortes.",
            Encontro(
                "vale.ronda", "A ronda do vale", Regiao.VALE_DO_TRIGO,
                heroiColuna = 11.5f, heroiLinha = 12.5f, zonaColuna = 11f, zonaLinha = 12.5f,
                monstros = listOf(
                    m(Especie.JAVALI, 15.5f, 13.5f),
                    m(Especie.DIABRETE, 8.5f, 13.5f),
                    m(Especie.ESPANTALHO, 6.5f, 11.5f, dormindo = true),
                    m(Especie.CORVO, 13f, 9f),
                ),
                nivel = 4, semente = 31,
            ),
            experiencia = 70, ouro = 55,
        ),
    )

    /** As missões do quadro da região. */
    fun missoesDa(r: Regiao): List<Missao> = when (r) {
        Regiao.VALE_DO_TRIGO -> MISSOES_DO_VALE
        else -> emptyList()
    }
}
