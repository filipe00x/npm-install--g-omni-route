package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * O baú do Piaro, de perto e de frente, em três peças que a cena do Despertar move em separado: o corpo, a
 * tampa fechada (que treme e deixa a luz vazar) e a tampa aberta, tombada para trás, vista por dentro. É madeira
 * velha com cintas de ferro, dez cravos na tampa (um por arma) e uma fechadura dourada.
 */
object BauDoPiaro {
    const val LARGURA = 56

    /** A altura do corpo, da boca ao chão. */
    const val ALTURA_DO_CORPO = 25

    /** A altura da tampa fechada, do alto até a boca. */
    const val ALTURA_DA_TAMPA = 19

    /** A altura da tampa aberta, do alto até a boca. */
    const val ALTURA_DA_ABERTA = 17

    private val MADEIRA = listOf(0x24120C, 0x432416, 0x683C22, 0x8E5832, 0xB47C46, 0xD8A668).map { Cor.rgb(it) }
    private val FERRO = listOf(0x14141E, 0x2A2E3C, 0x4A5264, 0x76809A, 0xAAB6C8, 0xE4ECF4).map { Cor.rgb(it) }
    private val OURO = listOf(0x4A2C0C, 0x86581A, 0xC48E2A, 0xF0C650, 0xFFF0B4).map { Cor.rgb(it) }
    private val FORRO = listOf(0x1C060C, 0x3C0E1A, 0x64182A, 0x8E2A3C).map { Cor.rgb(it) }
    private val ESCURO = Cor.rgb(0x120A10)

    /** As duas cintas de ferro que abraçam o baú. */
    private fun cinta(x: Int) = x in 7..12 || x in LARGURA - 13..LARGURA - 8

    /** O brilho de uma cinta: a quina da esquerda pega a luz, a da direita fica na sombra. */
    private fun luzDaCinta(x: Int): Float {
        val d = if (x < LARGURA / 2) x - 7 else x - (LARGURA - 13)
        return when (d) {
            0 -> 0.86f
            5 -> 0.18f
            else -> 0.62f - d * 0.06f
        }
    }

    private fun cravo(p: Pincel, cx: Int, cy: Int) {
        p.ponto(cx, cy, FERRO[5])
        p.ponto(cx + 1, cy, FERRO[3])
        p.ponto(cx, cy + 1, FERRO[3])
        p.ponto(cx + 1, cy + 1, FERRO[0])
    }

    val CORPO: Sprite by lazy {
        val img = Imagem(LARGURA, ALTURA_DO_CORPO)
        val p = Pincel(img)
        val base = ALTURA_DO_CORPO - 3
        for (y in 0..base) for (x in 1 until LARGURA - 1) {
            // As tábuas deitadas, com o veio e a fresta escura entre elas.
            val naTabua = (y - 4).mod(6)
            val lado = 1f - abs(x - LARGURA * 0.36f) / LARGURA
            val veio = (ruidoF(x / 5, y, 7) - 0.5f) * 0.16f
            val cor = when {
                y < 4 -> tomDaRampa(FERRO, (if (y == 0) 0.94f else if (y == 3) 0.14f else 0.56f - y * 0.05f) * (0.75f + 0.25f * lado), x, y)
                y == base -> FERRO[0]
                y >= base - 2 -> tomDaRampa(FERRO, if (y == base - 2) 0.7f else 0.34f, x, y)
                cinta(x) -> tomDaRampa(FERRO, luzDaCinta(x) * (1f - y * 0.012f), x, y, pontilhado = false)
                naTabua == 5 -> MADEIRA[0]
                naTabua == 0 -> tomDaRampa(MADEIRA, 0.74f * lado + veio, x, y)
                else -> tomDaRampa(MADEIRA, (0.56f - naTabua * 0.05f) * lado + veio + 0.06f, x, y)
            }
            p.ponto(x, y, cor)
        }
        for (y in listOf(7, 14)) for (x in listOf(9, LARGURA - 11)) cravo(p, x, y)
        // Os pés de ferro.
        for (x0 in listOf(3, LARGURA - 11)) {
            for (y in base until ALTURA_DO_CORPO - 1) for (x in x0 until x0 + 8) {
                p.ponto(x, y, tomDaRampa(FERRO, if (x == x0) 0.8f else 0.42f, x, y))
            }
        }
        // A parte de baixo da fechadura, com o buraco da chave.
        for (y in 0..12) for (x in 22..33) {
            val fora = y > 9 && (x - 27.5f) * (x - 27.5f) + (y - 7f) * (y - 7f) > 32f
            if (fora) continue
            val beira = x == 22 || x == 33 || y == 12
            p.ponto(x, y, tomDaRampa(OURO, if (beira) 0.3f else 0.86f - (x - 22) * 0.045f - y * 0.02f, x, y))
        }
        p.circuloCheio(27, 4, 2, ESCURO)
        p.retangulo(27, 5, 2, 5, ESCURO)
        contornar(img, ESCURO)
        Sprite.de(img)
    }

    /** A tampa fechada: a abóbada vista de frente, com a luz no alto da curva. */
    val TAMPA: Sprite by lazy {
        val img = Imagem(LARGURA, ALTURA_DA_TAMPA)
        val p = Pincel(img)
        for (y in 1 until ALTURA_DA_TAMPA) for (x in 1 until LARGURA - 1) {
            // Os cantos de cima são redondos.
            val canto = 9f
            val dx = if (x < canto) canto - x - 0.5f else if (x > LARGURA - 1 - canto) x + 0.5f - (LARGURA - canto) else 0f
            val dy = if (y < canto + 1) canto + 1 - y - 0.5f else 0f
            if (dx * dx + dy * dy > canto * canto) continue
            val curva = y / (ALTURA_DA_TAMPA - 1f)
            val luz = 0.46f + 0.5f * (1f - abs(curva - 0.26f) * 2f).coerceAtLeast(-0.3f)
            val lado = 1f - abs(x - LARGURA * 0.36f) / LARGURA * 0.9f
            val veio = (ruidoF(x / 6, y, 3) - 0.5f) * 0.16f
            val cor = when {
                y >= ALTURA_DA_TAMPA - 3 -> tomDaRampa(FERRO, if (y == ALTURA_DA_TAMPA - 3) 0.82f else 0.4f, x, y)
                cinta(x) -> tomDaRampa(FERRO, luzDaCinta(x) * (0.6f + luz * 0.55f), x, y, pontilhado = false)
                y == 6 || y == 11 -> MADEIRA[0]
                else -> tomDaRampa(MADEIRA, luz * lado + veio - 0.06f, x, y)
            }
            p.ponto(x, y, cor)
        }
        // Os dez cravos: um para cada arma que o baú guarda.
        for (i in 0 until 10) {
            val x = 15 + i * 3 - (if (i < 5) 1 else -1)
            p.ponto(x, 8, FERRO[4])
            p.ponto(x, 9, FERRO[1])
        }
        for (x in listOf(9, LARGURA - 11)) {
            cravo(p, x, 5)
            cravo(p, x, 11)
        }
        // A parte de cima da fechadura.
        for (y in 11 until ALTURA_DA_TAMPA) for (x in 22..33) {
            if (y == 11 && (x == 22 || x == 33)) continue
            val beira = x == 22 || x == 33 || y == 11
            p.ponto(x, y, tomDaRampa(OURO, if (beira) 0.36f else 0.96f - (x - 22) * 0.05f, x, y))
        }
        contornar(img, ESCURO)
        Sprite.de(img)
    }

    /** A tampa aberta: tombada para trás, mostra o forro vermelho e a beira de ferro. */
    val ABERTA: Sprite by lazy {
        val img = Imagem(LARGURA, ALTURA_DA_ABERTA)
        val p = Pincel(img)
        for (y in 1 until ALTURA_DA_ABERTA) {
            // Mais longe em cima: a tampa estreita e a beira de cima é redonda.
            val k = y / (ALTURA_DA_ABERTA - 1f)
            val meia = 22f + 5f * sqrt(k)
            val x0 = (LARGURA / 2f - meia).roundToInt()
            val x1 = (LARGURA / 2f + meia).roundToInt() - 1
            for (x in x0..x1) {
                val beira = y <= 3 || x < x0 + 3 || x > x1 - 3
                val cor = when {
                    beira -> tomDaRampa(FERRO, if (y == 1 || x == x0) 0.86f else if (x > x1 - 2) 0.24f else 0.52f, x, y)
                    else -> {
                        val fundo = 0.2f + 0.75f * k - abs(x - LARGURA / 2f) / LARGURA * 0.5f
                        tomDaRampa(FORRO, fundo, x, y)
                    }
                }
                p.ponto(x, y, cor)
            }
        }
        contornar(img, ESCURO)
        Sprite.de(img)
    }
}
