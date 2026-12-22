package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Objetos do mapa, desenhados por código com sombreado e contorno. */
object Objetos {

    private val FOLHAGEM = listOf(Paleta.FOLHA1, Paleta.FOLHA2, Paleta.FOLHA3, Paleta.FOLHA4)
    private val ROCHA = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)

    /** Sombra suave no chão, só onde ainda não há desenho. */
    internal fun sombra(img: Imagem, cx: Int, cy: Int, rx: Int, ry: Int, tom: Int = Paleta.GRAMA0) {
        val cor = Cor.comAlfa(tom, 120)
        for (y in cy - ry..cy + ry) {
            for (x in cx - rx..cx + rx) {
                val nx = (x - cx).toFloat() / rx
                val ny = (y - cy).toFloat() / ry
                if (nx * nx + ny * ny <= 1f && img.dentro(x, y) && img[x, y] == Cor.TRANSPARENTE) img[x, y] = cor
            }
        }
    }

    /** Árvore de copa redonda, 32×36. Ocupa 2×2 tiles; a base fica na última linha. */
    val ARVORE: Sprite by lazy {
        val img = Imagem(32, 36)
        val p = Pincel(img)
        // Tronco com raízes.
        p.retangulo(13, 24, 6, 9, Paleta.MADEIRA1)
        p.linhaV(14, 24, 9, Paleta.MADEIRA2)
        p.linhaV(15, 24, 8, Paleta.MADEIRA3)
        p.linhaV(18, 24, 9, Paleta.MADEIRA0)
        p.retangulo(11, 31, 10, 2, Paleta.MADEIRA1)
        p.linhaH(12, 31, 3, Paleta.MADEIRA2)
        // Copa em tufos: cada tufo tem o próprio brilho, como folhagem em cachos.
        p.esfera(16f, 15f, 13.5f, 11f, FOLHAGEM, brilho = -0.08f)
        p.esfera(10f, 12f, 7.5f, 6.5f, FOLHAGEM)
        p.esfera(22f, 11f, 7.5f, 6.5f, FOLHAGEM)
        p.esfera(16f, 6.5f, 8f, 5.5f, FOLHAGEM, brilho = 0.06f)
        p.esfera(8.5f, 19.5f, 6.5f, 5f, FOLHAGEM, brilho = -0.04f)
        p.esfera(23.5f, 19.5f, 6.5f, 5f, FOLHAGEM, brilho = -0.06f)
        p.esfera(16f, 21f, 8f, 4.5f, FOLHAGEM, brilho = -0.1f)
        contornar(img, Paleta.FOLHA0)
        sombra(img, 16, 33, 12, 2)
        Sprite.de(img)
    }

    /** Arbusto pequeno, 16×16. */
    val ARBUSTO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 10f, 6.5f, 4.5f, FOLHAGEM, brilho = -0.05f)
        p.esfera(5.5f, 8.5f, 3.5f, 3f, FOLHAGEM)
        p.esfera(10.5f, 8f, 3.5f, 3f, FOLHAGEM)
        contornar(img, Paleta.FOLHA0)
        sombra(img, 8, 15, 6, 1)
        Sprite.de(img)
    }

    /** Pedra, 16×16. */
    val PEDRA: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 10f, 6.5f, 4.5f, ROCHA)
        p.esfera(6f, 8.5f, 3.5f, 2.5f, ROCHA, brilho = 0.12f)
        contornar(img, Paleta.CONTORNO)
        sombra(img, 8, 15, 6, 1)
        Sprite.de(img)
    }

    /** Pedaço de cerca de madeira, 16×16, emendável na horizontal. */
    val CERCA: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        for (y in listOf(6, 10)) {
            p.linhaH(0, y, 16, Paleta.MADEIRA3)
            p.linhaH(0, y + 1, 16, Paleta.MADEIRA1)
        }
        for (x in listOf(2, 10)) {
            p.retangulo(x, 3, 3, 11, Paleta.MADEIRA2)
            p.linhaV(x, 3, 11, Paleta.MADEIRA3)
            p.linhaV(x + 2, 3, 11, Paleta.MADEIRA1)
            p.linhaH(x, 3, 3, Paleta.MADEIRA3)
        }
        contornar(img, Paleta.MADEIRA0)
        Sprite.de(img)
    }

    /** Quadro de missões, 16×20: tábua com papéis presos. */
    val QUADRO: Sprite by lazy {
        val img = Imagem(18, 22)
        val p = Pincel(img)
        // Postes.
        for (x in listOf(3, 13)) {
            p.retangulo(x, 8, 2, 13, Paleta.MADEIRA1)
            p.linhaV(x, 8, 13, Paleta.MADEIRA2)
        }
        // Telhadinho.
        p.retangulo(1, 1, 16, 2, Paleta.TELHA2)
        p.linhaH(1, 1, 16, Paleta.TELHA3)
        p.linhaH(2, 3, 14, Paleta.TELHA0)
        // Tábua.
        p.retangulo(1, 4, 16, 10, Paleta.MADEIRA2)
        p.linhaH(1, 4, 16, Paleta.MADEIRA3)
        p.linhaH(1, 13, 16, Paleta.MADEIRA1)
        p.linhaH(1, 8, 16, Paleta.MADEIRA1)
        // Papéis, cada um com um alfinete.
        for ((x, y) in listOf(3 to 5, 8 to 6, 12 to 5)) {
            p.retangulo(x, y, 3, 5, Paleta.PAREDE3)
            p.linhaV(x + 2, y + 1, 4, Paleta.PAREDE1)
            p.ponto(x + 1, y, Paleta.FLOR_VERMELHA)
        }
        contornar(img, Paleta.CONTORNO)
        sombra(img, 9, 21, 7, 1)
        Sprite.de(img)
    }

    /** Casa de 48×48 (3×3 tiles). [vermelha] escolhe a cor do telhado. */
    fun casa(vermelha: Boolean): Sprite {
        val telha = if (vermelha) {
            listOf(Paleta.TELHA0, Paleta.TELHA1, Paleta.TELHA2, Paleta.TELHA3)
        } else {
            listOf(Paleta.ARDOSIA0, Paleta.ARDOSIA1, Paleta.ARDOSIA2, Paleta.ARDOSIA3)
        }
        val img = Imagem(48, 48)
        val p = Pincel(img)

        // Chaminé de pedra.
        p.retangulo(33, 1, 6, 10, Paleta.PEDRA2)
        p.linhaV(33, 1, 10, Paleta.PEDRA3)
        p.linhaV(38, 1, 10, Paleta.PEDRA1)
        p.linhaH(32, 1, 8, Paleta.PEDRA1)
        p.linhaH(32, 0, 8, Paleta.PEDRA3)

        // Parede com enxaimel.
        p.retangulo(4, 24, 40, 20, Paleta.PAREDE2)
        p.retangulo(4, 24, 2, 20, Paleta.MADEIRA1)
        p.retangulo(42, 24, 2, 20, Paleta.MADEIRA1)
        p.linhaV(6, 26, 18, Paleta.PAREDE3)
        p.retangulo(36, 26, 6, 18, Paleta.PAREDE1)
        p.linhaH(6, 24, 36, Paleta.PAREDE0)
        p.linhaH(6, 25, 36, Paleta.PAREDE1)

        // Telhado em trapézio, com fileiras de telhas.
        p.poligono(listOf(9f to 6f, 39f to 6f, 47f to 25f, 1f to 25f)) { x, y ->
            val fileira = (y - 6) / 4
            val dentroDaFileira = (y - 6) % 4
            val emenda = (x + fileira * 3) % 7 == 0
            when {
                dentroDaFileira == 3 -> telha[1]
                dentroDaFileira == 0 -> if (emenda) telha[1] else telha[3]
                emenda -> telha[1]
                x < 24 -> telha[2]
                else -> if (limiarBayer(x, y) < 0.35f) telha[1] else telha[2]
            }
        }
        p.linhaH(10, 6, 28, telha[3])
        p.linhaH(1, 25, 46, telha[0])

        // Janelas com floreira.
        for (jx in listOf(9, 31)) {
            p.retangulo(jx, 29, 8, 8, Paleta.MADEIRA1)
            p.retangulo(jx + 1, 30, 6, 6, Paleta.AGUA2)
            p.retangulo(jx + 1, 30, 3, 3, Paleta.AGUA3)
            p.ponto(jx + 1, 30, Paleta.AGUA4)
            p.linhaV(jx + 4, 30, 6, Paleta.MADEIRA2)
            p.linhaH(jx + 1, 33, 6, Paleta.MADEIRA2)
            p.retangulo(jx - 1, 37, 10, 2, Paleta.MADEIRA2)
            for (k in 0 until 4) {
                p.ponto(jx + k * 2, 36, if (k % 2 == 0) Paleta.FLOR_VERMELHA else Paleta.FLOR_AMARELA)
            }
        }

        // Porta de tábuas com maçaneta.
        p.retangulo(20, 31, 8, 13, Paleta.MADEIRA2)
        p.linhaV(20, 31, 13, Paleta.MADEIRA3)
        p.linhaV(23, 31, 13, Paleta.MADEIRA1)
        p.linhaV(26, 31, 13, Paleta.MADEIRA1)
        p.linhaH(20, 30, 8, Paleta.MADEIRA0)
        p.ponto(25, 38, Paleta.OURO2)

        // Base de pedra e degrau.
        p.retangulo(4, 44, 40, 3, Paleta.PEDRA1)
        for (x in 4 until 44 step 5) p.retangulo(x, 44, 4, 1, Paleta.PEDRA2)
        p.retangulo(18, 44, 12, 3, Paleta.PEDRA3)
        p.linhaH(18, 46, 12, Paleta.PEDRA2)

        contornar(img, Paleta.CONTORNO)
        return Sprite.de(img)
    }

    /**
     * Ponte de tábuas sobre o rio, 56×18: atravessa 3 tiles de água e passa 4 pixels de cada lado,
     * para cobrir a margem. As tábuas vão de cima a baixo, com um corrimão em cada beirada.
     */
    val PONTE: Sprite by lazy {
        val img = Imagem(56, 18)
        val p = Pincel(img)
        // Sombra da ponte na água, embaixo.
        p.retangulo(3, 15, 50, 2, Cor.comAlfa(Paleta.AGUA0, 150))
        // Tábuas, cada uma com um tom, e os pregos.
        for (x in 1 until 55 step 4) {
            val tom = when (ruido(x, 3, 17) % 3) {
                0 -> Paleta.MADEIRA2
                1 -> Paleta.MADEIRA3
                else -> Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.5f)
            }
            p.retangulo(x, 3, 3, 11, tom)
            p.linhaV(x, 3, 11, Cor.misturar(tom, Paleta.BRANCO, 0.18f))
            p.linhaV(x + 3, 3, 11, Paleta.MADEIRA1)
            p.ponto(x + 1, 5, Paleta.MADEIRA0)
            p.ponto(x + 1, 11, Paleta.MADEIRA0)
        }
        p.linhaH(1, 14, 54, Paleta.MADEIRA0)
        // Corrimões: a viga e os postes.
        for (y in listOf(1, 13)) {
            p.retangulo(0, y, 56, 2, Paleta.MADEIRA1)
            p.linhaH(0, y, 56, Paleta.MADEIRA3)
            for (x in listOf(2, 18, 35, 51)) {
                p.retangulo(x, y - 1, 3, 4, Paleta.MADEIRA2)
                p.linhaH(x, y - 1, 3, Paleta.MADEIRA3)
            }
        }
        contornar(img, Paleta.MADEIRA0)
        Sprite.de(img)
    }

    val CASA_VERMELHA: Sprite by lazy { casa(vermelha = true) }
    val CASA_AZUL: Sprite by lazy { casa(vermelha = false) }
}
