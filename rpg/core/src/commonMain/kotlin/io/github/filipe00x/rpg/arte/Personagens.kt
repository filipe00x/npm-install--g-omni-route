package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Sprite

/**
 * Personagens e monstros prontos para desenhar. Os desenhos ficam em [DesenhosDePersonagens],
 * gerados por ferramentas/arte; o herói é montado por [Heroi].
 */
object Personagens {

    /** O camponês no mapa com a aparência padrão: lenhador, com a espada nas costas. */
    val HEROI_MAPA: Sprite by lazy { Heroi.noMapa(Aparencia()) }

    /** Diabrete de frente (27×30): magro, de chifres, olhos acesos, asas rasgadas e cauda farpada. */
    val DIABRETE: Sprite get() = DesenhosDePersonagens.DIABRETE.sprite

    /** Onde ficam os pés do diabrete, dentro do sprite. */
    const val PES_DIABRETE_X = 13
    const val PES_DIABRETE_Y = 29

    /** Retrato da Deusa (40×40): coroa de raios de sol, cabelo prateado e manto estrelado. */
    val RETRATO_DEUSA: Sprite get() = DesenhosDePersonagens.RETRATO_DEUSA.sprite
}
