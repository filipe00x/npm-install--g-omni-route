package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.Regiao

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
    /** O id do mapa em que a luta acontece, quando não é o de fora da região (a Toca das Brasas). */
    val noMapa: String? = null,
) {
    val mapa: MapaRegiao get() = noMapa?.let { Mapas.de(it) } ?: Encontros.mapaDa(regiao)

    /**
     * Onde cada monstro começa de verdade: quem cairia dentro de uma árvore ou de uma parede vem na direção do
     * meio da zona até achar chão livre. Assim, mexer no mapa não prende ninguém.
     */
    val postos: List<MonstroNoEncontro> by lazy {
        val campo = Campo.de(mapa)
        fun livre(c: Float, l: Float) = campo.livre(c.toInt(), l.toInt())
        monstros.map { m ->
            var c = m.coluna
            var l = m.linha
            var passos = 0
            while (!livre(c, l) && passos++ < 12) {
                c += (zonaColuna - c) * 0.18f
                l += (zonaLinha - l) * 0.18f
            }
            if (!livre(c, l)) {
                val (pc, pl) = Caminhos.perto(campo, m.coluna.toInt(), m.linha.toInt())
                c = pc + 0.5f
                l = pl + 0.5f
            }
            if (c == m.coluna && l == m.linha) m else MonstroNoEncontro(m.especie, c, l, m.dormindo)
        }
    }

    /** Os monstros prontos para a luta. */
    fun inimigos(): List<Inimigo> = postos.map {
        Inimigo(it.especie, it.coluna * TILE, it.linha * TILE, it.dormindo, nivel ?: it.especie.nivel)
    }
}

/** As lutas do jogo, por região. */
object Encontros {
    fun mapaDa(r: Regiao): MapaRegiao = Mapas.daRegiao(r)

    internal fun m(e: Especie, c: Float, l: Float, dormindo: Boolean = false) = MonstroNoEncontro(e, c, l, dormindo)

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
}
