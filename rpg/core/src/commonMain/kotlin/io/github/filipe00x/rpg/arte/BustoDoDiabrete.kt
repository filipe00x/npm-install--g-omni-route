package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * O Fagulho de perto, 40×40: a cabeça larga de diabrete, os chifres tortos (um deles lascado), as orelhas de morcego, os
 * olhos de brasa e o sorriso cheio de dentes, na frente do fogo que ele acendeu.
 */
internal object BustoDoDiabrete {
    private val COURO = intArrayOf(0x3A0A12, 0x6C1420, 0x9E2028, 0xCC3A30, 0xEE6A4A)
    private val OSSO = intArrayOf(0x2A2028, 0x54424A, 0x8C7470, 0xCDB49C)
    private const val TINTA = 0x18060C

    fun montar(e: Expressao): Sprite {
        val img = Busto.fundo(Fundo.BRASAS)
        val figura = io.github.filipe00x.rpg.gfx.Imagem(Busto.L, Busto.L)
        val p = Pincel(figura)
        fun tom(v: Float) = Cor.rgb(Busto.tom(COURO, v))

        // Os ombros magros e o peito, com as clavículas.
        for (y in 31 until 40) for (x in 0 until 40) {
            val dx = x + 0.5f - 20f
            val meia = 4.5f + (y - 31) * 1.5f
            if (abs(dx) < meia) p.ponto(x, y, tom(0.5f - dx / 40f - (y - 31) / 30f + if (abs(abs(dx) - 5f) < 1f && y in 34..35) 0.25f else 0f))
        }
        p.retangulo(17, 27, 6, 6, tom(0.2f))

        // As orelhas de morcego.
        p.poligono(listOf(12f to 16f, 1f to 9f, 3.4f to 17f, 7f to 19.6f, 12.4f to 23f)) { x, y -> tom(if (y > x * 0.3f + 13.4f) 0.35f else 0.72f) }
        p.poligono(listOf(28f to 16f, 39f to 9f, 36.6f to 17f, 33f to 19.6f, 27.6f to 23f)) { x, y -> tom(if (y > (40 - x) * 0.3f + 13.4f) 0.1f else 0.42f) }
        p.poligono(listOf(11.5f to 17f, 4.4f to 12f, 7f to 17.4f, 11.6f to 20.4f)) { _, _ -> Cor.rgb(0x4A0C1C) }
        p.poligono(listOf(28.5f to 17f, 35.6f to 12f, 33f to 17.4f, 28.4f to 20.4f)) { _, _ -> Cor.rgb(0x34081A) }

        // A cabeça: larga em cima, o queixo em ponta.
        for (y in 0 until 40) for (x in 0 until 40) {
            var nx = (x + 0.5f - 20f) / 9.6f
            val ny = (y + 0.5f - 20.4f) / 9.6f
            if (ny > 0f) nx *= 1 + ny * 0.55f
            if (nx * nx + ny * ny > 1f) continue
            p.ponto(x, y, tom(0.6f - nx * 0.34f - ny * 0.28f + 0.05f * sin(x * 1.3f + y * 0.9f)))
        }

        // Os chifres: anéis de osso que sobem e viram para fora; o da direita perdeu a ponta.
        for (lado in intArrayOf(-1, 1)) for (k in 0..(if (lado < 0) 22 else 15)) {
            val t = k / 22f
            val a = t * PI.toFloat() * 0.62f
            val cx = 20f + lado * (6.4f + sin(a) * 6.4f)
            val cy = 13.4f - (1f - cos(a)) * 8.6f - t * 3.4f
            val r = 2.7f - t * 2.3f
            for (y in (cy - r).toInt() - 1..(cy + r).toInt() + 1) for (x in (cx - r).toInt() - 1..(cx + r).toInt() + 1) {
                val nx = (x + 0.5f - cx) / r
                val ny = (y + 0.5f - cy) / r
                if (nx * nx + ny * ny <= 1f) p.ponto(x, y, Cor.rgb(Busto.tom(OSSO, 0.72f - nx * 0.4f + (if (k % 5 == 0) -0.4f else 0f) - if (lado > 0) 0.14f else 0f)))
            }
        }

        // A testa franzida, em V.
        for (k in 0..5) {
            p.ponto(12 + k, 15 + k / 2, Cor.rgb(TINTA)); p.ponto(27 - k, 15 + k / 2, Cor.rgb(TINTA))
            p.ponto(12 + k, 14 + k / 2, tom(0.95f)); p.ponto(27 - k, 14 + k / 2, tom(0.62f))
        }
        // Os olhos de brasa.
        for ((x0, lado) in listOf(12 to -1, 23 to 1)) {
            if (e.fechados) {
                for (x in x0..x0 + 4) p.ponto(x, 20, Cor.rgb(TINTA))
                continue
            }
            for (y in 17..20) for (x in x0..x0 + 4) {
                val dentro = if (lado < 0) x - x0 else x0 + 4 - x
                if (y == 17 && dentro > 2 || y == 20 && (dentro == 0 || dentro == 4)) continue
                p.ponto(x, y, Cor.rgb(if (y == 17) 0xF08020 else if (y == 20) 0xD85018 else 0xFFD850))
            }
            val pupila = x0 + 2
            for (y in 17..20) p.ponto(pupila, y, Cor.rgb(TINTA))
            p.ponto(x0 + 1, 18, Cor.rgb(0xFFFBD8))
        }
        // O focinho e as rugas.
        p.ponto(18, 22, Cor.rgb(TINTA)); p.ponto(21, 22, Cor.rgb(TINTA)); p.ponto(19, 21, tom(0.9f)); p.ponto(20, 21, tom(0.66f))
        p.ponto(13, 22, tom(0.2f)); p.ponto(14, 23, tom(0.2f)); p.ponto(26, 22, tom(0.1f)); p.ponto(25, 23, tom(0.1f))

        // O sorriso: abre mais quando fala.
        val fundo = when (e.boca) { Boca.FECHADA -> 25; Boca.MEIA -> 26; Boca.ABERTA -> 28 }
        for (x in 13..26) {
            val sobe = (abs(x - 19.5f) / 3.2f).toInt()
            val topo = 25 - sobe
            val fim = fundo - sobe * (if (e.boca == Boca.ABERTA) 1 else 0) - if (sobe == 2 && e.boca != Boca.FECHADA) 1 else 0
            for (y in topo..maxOf(topo, fim)) p.ponto(x, y, Cor.rgb(if (y > topo + 1 && e.boca == Boca.ABERTA) 0xB02030 else TINTA))
            if (x % 2 == 0) p.ponto(x, topo + if (e.boca == Boca.FECHADA) 0 else 0, Cor.rgb(0xF8ECD0))
            if (e.boca == Boca.ABERTA && x % 2 == 1 && fim > topo + 1) p.ponto(x, fim, Cor.rgb(0xE0CCA8))
        }
        // As fagulhas que dão nome a ele.
        for ((x, y) in listOf(5 to 29, 35 to 27, 33 to 5, 7 to 4)) { p.ponto(x, y, Cor.rgb(0xFFE48A)); p.ponto(x, y + 1, Cor.rgb(0xF08030)) }
        return Busto.compor(img, figura)
    }
}
