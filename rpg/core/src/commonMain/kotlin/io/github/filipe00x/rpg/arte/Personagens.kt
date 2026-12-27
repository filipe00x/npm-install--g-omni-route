package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * Um desenho com o ponto em que ele encosta no chão ([pesX], [pesY]): os pés, ou a sombra de quem voa.
 * [olhaParaEsquerda] diz para que lado o desenho está virado.
 */
class Figura(val sprite: Sprite, val pesX: Int, val pesY: Int, val olhaParaEsquerda: Boolean = false) {
    val largura get() = sprite.largura
    val altura get() = sprite.altura

    /** Desenha com os pés em ([x], [y]), virado para a esquerda ou para a direita. */
    fun desenhar(p: Pincel, x: Int, y: Int, esquerda: Boolean = olhaParaEsquerda, tinta: Int? = null) {
        val espelhar = esquerda != olhaParaEsquerda
        val px = if (espelhar) sprite.largura - 1 - pesX else pesX
        p.sprite(sprite, x - px, y - pesY, espelhar, tinta)
    }

    /** O canto de cima à esquerda do desenho, com os pés em ([x], [y]). */
    fun esquerdaEm(x: Int, esquerda: Boolean = olhaParaEsquerda): Int =
        x - if (esquerda != olhaParaEsquerda) sprite.largura - 1 - pesX else pesX
}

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

    /** Os monstros da luta no Vale do Trigo, com o ponto dos pés. */
    val JAVALI: Figura by lazy { Figura(DesenhosDaLuta.JAVALI.sprite, 15, 18, olhaParaEsquerda = true) }
    val ESPANTALHO: Figura by lazy { Figura(DesenhosDaLuta.ESPANTALHO.sprite, 12, 30) }

    /** O corvo voando: o ponto é o meio da barriga, onde a sombra fica embaixo. */
    val CORVO: Figura by lazy { Figura(DesenhosDaLuta.CORVO.sprite, 9, 10) }
    val DIABRETE_NA_LUTA: Figura by lazy { Figura(DesenhosDePersonagens.DIABRETE.sprite, PES_DIABRETE_X, PES_DIABRETE_Y) }

    /**
     * O boneco de palha do treino do Piaro, do tamanho dos monstros da luta: um saco com o alvo vermelho
     * pintado, os braços numa trave, o corpo de palha amarrado e o poste fincado no chão.
     */
    val BONECO: Figura by lazy {
        val cores = mapOf(
            'k' to Paleta.MADEIRA0, 'm' to Paleta.MADEIRA1, 'M' to Paleta.MADEIRA2, 'n' to Paleta.MADEIRA3,
            't' to Paleta.TRIGO0, 'u' to Paleta.TRIGO1, 'v' to Paleta.TRIGO2, 'w' to Paleta.TRIGO3,
            'a' to Paleta.TERRA0, 'b' to Paleta.TERRA1, 'c' to Paleta.TERRA2, 'd' to Paleta.TERRA3,
            'R' to Paleta.FLOR_VERMELHA, 'W' to Paleta.PAREDE3, 'r' to Paleta.TELHA1,
        )
        val desenho = Sprite.de(
            """
            .....w.v....
            ....vwvwv...
            ...ddcccbb..
            ..ddcRRRcbb.
            ..dcRWWWRcb.
            ..ccRWRWRbb.
            ..ccRWWWRba.
            ..bbbRRRbba.
            ...bbrrrba..
            ....bbbba...
            ....vwvu....
            nMMMvwvuMMmk
            .k..wvvu..k.
            ....vwru....
            ....wvvu....
            ...vwvuut...
            ...vvuutt...
            .....Mm.....
            .....Mm.....
            .....Mm.....
            ....nMmk....
            ...mmmmmk...
            """.trimIndent(),
            cores,
        )
        val img = Imagem(desenho.largura + 2, desenho.altura + 2)
        Pincel(img).sprite(desenho, 1, 1)
        contornarColorido(img)
        Figura(Sprite.de(img), 6, 22)
    }

    /** Retrato da Deusa (40×40): coroa de raios de sol, cabelo prateado e manto estrelado. */
    val RETRATO_DEUSA: Sprite get() = DesenhosDePersonagens.RETRATO_DEUSA.sprite
}
