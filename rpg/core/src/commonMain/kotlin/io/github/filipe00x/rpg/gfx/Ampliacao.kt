package io.github.filipe00x.rpg.gfx

import kotlin.math.abs

/**
 * Amplia desenhos de pixel sem deixar os pixels grandes: segue as beiras do desenho (as retas, as diagonais e as curvas) e
 * refaz cada uma no tamanho novo, no jeito do xBR. Cada pixel vira 3×3, e os cantos que caem do outro lado de uma beira
 * recebem a cor de lá.
 */
object Ampliacao {
    /** O desenho três vezes maior. */
    fun tresVezes(s: Sprite): Sprite {
        val w = s.largura
        val h = s.altura
        val saida = IntArray(w * 3 * h * 3)
        fun em(x: Int, y: Int): Int = if (x < 0 || y < 0 || x >= w || y >= h) 0 else s.pixels[y * w + x]
        val bloco = IntArray(9)
        for (y in 0 until h) for (x in 0 until w) {
            val e = em(x, y)
            bloco.fill(e)
            // Os quatro cantos, um de cada vez, com a vizinhança girada.
            for (giro in 0 until 4) canto(bloco, giro, e) { dx, dy ->
                when (giro) {
                    0 -> em(x + dx, y + dy)
                    1 -> em(x + dy, y - dx)
                    2 -> em(x - dx, y - dy)
                    else -> em(x - dy, y + dx)
                }
            }
            for (by in 0 until 3) for (bx in 0 until 3) saida[(y * 3 + by) * w * 3 + x * 3 + bx] = bloco[by * 3 + bx]
        }
        return Sprite(w * 3, h * 3, saida)
    }

    /** O canto de baixo, à direita, do pixel [e]: ([dx], [dy]) crescem para ele. */
    private inline fun canto(bloco: IntArray, giro: Int, e: Int, v: (dx: Int, dy: Int) -> Int) {
        val f = v(1, 0)
        val h = v(0, 1)
        if (e == f || e == h) return
        val b = v(0, -1)
        val c = v(1, -1)
        val d = v(-1, 0)
        val g = v(-1, 1)
        val i = v(1, 1)
        val f4 = v(2, 0)
        val i4 = v(2, 1)
        val h5 = v(0, 2)
        val i5 = v(1, 2)
        val beira = longe(e, c) + longe(e, g) + longe(i, h5) + longe(i, f4) + 4 * longe(h, f)
        val outra = longe(h, d) + longe(h, i5) + longe(f, i4) + longe(f, b) + 4 * longe(e, i)
        if (beira > outra) return
        val nova = if (longe(e, f) <= longe(e, h)) f else h
        if (beira == outra) return
        val seguePorUmLado = !igual(f, b) && !igual(h, d) || igual(e, i) && !igual(f, i4) && !igual(h, i5) || igual(e, g) || igual(e, c)
        if (!seguePorUmLado) {
            por(bloco, giro, 2, 2, mistura(e, nova, 0.5f))
            return
        }
        val ke = longe(f, g)
        val ki = longe(h, c)
        val deitada = 2 * ke <= ki && e != g && d != g
        val emPe = ke >= 2 * ki && e != c && b != c
        por(bloco, giro, 2, 2, nova)
        if (deitada) {
            por(bloco, giro, 1, 2, mistura(ler(bloco, giro, 1, 2), nova, 0.75f))
            por(bloco, giro, 0, 2, mistura(ler(bloco, giro, 0, 2), nova, 0.25f))
            if (!emPe) por(bloco, giro, 2, 1, mistura(ler(bloco, giro, 2, 1), nova, 0.25f))
        }
        if (emPe) {
            por(bloco, giro, 2, 1, mistura(ler(bloco, giro, 2, 1), nova, 0.75f))
            por(bloco, giro, 2, 0, mistura(ler(bloco, giro, 2, 0), nova, 0.25f))
            if (!deitada) por(bloco, giro, 1, 2, mistura(ler(bloco, giro, 1, 2), nova, 0.25f))
        }
        if (!deitada && !emPe) {
            por(bloco, giro, 1, 2, mistura(ler(bloco, giro, 1, 2), nova, 0.125f))
            por(bloco, giro, 2, 1, mistura(ler(bloco, giro, 2, 1), nova, 0.125f))
        }
    }

    /** O lugar ([x], [y]) do bloco de 3×3 visto com o [giro] do canto. */
    private fun lugar(giro: Int, x: Int, y: Int): Int = when (giro) {
        0 -> y * 3 + x
        1 -> (2 - x) * 3 + y
        2 -> (2 - y) * 3 + 2 - x
        else -> x * 3 + 2 - y
    }

    private fun por(bloco: IntArray, giro: Int, x: Int, y: Int, cor: Int) {
        bloco[lugar(giro, x, y)] = cor
    }

    private fun ler(bloco: IntArray, giro: Int, x: Int, y: Int): Int = bloco[lugar(giro, x, y)]

    /** O quanto duas cores são diferentes para o olho: a luz pesa mais que a cor. */
    private fun longe(a: Int, b: Int): Int {
        if (a == b) return 0
        val aa = a ushr 24
        val ab = b ushr 24
        if (aa == 0 && ab == 0) return 0
        if (aa == 0 || ab == 0) return 700
        val dr = (a shr 16 and 0xFF) - (b shr 16 and 0xFF)
        val dg = (a shr 8 and 0xFF) - (b shr 8 and 0xFF)
        val db = (a and 0xFF) - (b and 0xFF)
        val luz = abs(299 * dr + 587 * dg + 114 * db) / 1000
        val u = abs(-169 * dr - 331 * dg + 500 * db) / 1000
        val w = abs(500 * dr - 419 * dg - 81 * db) / 1000
        return 4 * luz / 2 + u + w
    }

    private fun igual(a: Int, b: Int) = longe(a, b) < 40

    /** A mistura de [a] com [b]; a beira com o vazio fica dura (dentro ou fora), para o recorte não borrar. */
    private fun mistura(a: Int, b: Int, k: Float): Int {
        if (a ushr 24 == 0 || b ushr 24 == 0) return if (k >= 0.5f) b else a
        return Cor.misturar(a, b, k)
    }
}
