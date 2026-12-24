package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Municao
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O que os monstros de longe atiram, que não é fogo: o virote da besta, as sementes da vagem, o jato de água da
 * enguia, a chama fria do fátuo e o caldo da Bruxa. De cada um, a carga antes do tiro, o voo e o estouro.
 */
internal object Municoes {
    private val PAU = intArrayOf(Cor.rgb(0x3A2418), Cor.rgb(0x7A5234), Cor.rgb(0xB08850))
    private val FERRO = intArrayOf(Cor.rgb(0x6A7280), Cor.rgb(0xB8C2CC), Cor.rgb(0xF4F8FC))
    private val SEMENTE = intArrayOf(Cor.rgb(0x3A2A14), Cor.rgb(0x7A5424), Cor.rgb(0xB88838), Cor.rgb(0xE8C878))
    private val FOLHA = intArrayOf(Cor.rgb(0x2C5C2C), Cor.rgb(0x58A03C), Cor.rgb(0xA8D858))
    private val AGUA = intArrayOf(Cor.rgb(0x1C4C74), Cor.rgb(0x3C88B8), Cor.rgb(0x80C8E4), Cor.rgb(0xE8FCFF))
    private val FRIA = intArrayOf(Cor.rgb(0x1E6C54), Cor.rgb(0x4CC090), Cor.rgb(0xA4F4C8), Cor.rgb(0xF0FFF4))
    private val CALDO = intArrayOf(Cor.rgb(0x2C4818), Cor.rgb(0x5C8C28), Cor.rgb(0x98CC3C), Cor.rgb(0xDCF880))

    private fun cores(m: Municao): IntArray = when (m) {
        Municao.VIROTE -> FERRO
        Municao.SEMENTE -> SEMENTE
        Municao.AGUA -> AGUA
        Municao.CHAMA_FRIA -> FRIA
        Municao.CALDO, Municao.FOGO -> CALDO
    }

    // ---- A carga ------------------------------------------------------------------------------------------------

    /** O tiro se formando na boca (ou na besta, ou na concha), em ([x], [y]), da carga [k] 0 até 1. */
    fun carga(p: Pincel, m: Municao, x: Int, y: Int, k: Float, t: Float) {
        val c = cores(m)
        if (m == Municao.VIROTE) {
            // A corda estala: um brilho na ponta do virote, que pisca mais depressa quando vai sair.
            if ((t * (6f + 14f * k)).toInt() % 2 == 0) {
                p.ponto(x, y, FERRO[2])
                val b = (1 + k * 2f).roundToInt()
                for (i in 1..b) {
                    val cor = Cor.comAlfa(FERRO[1], 230 - i * 55)
                    p.ponto(x - i, y, cor)
                    p.ponto(x + i, y, cor)
                    p.ponto(x, y - i, cor)
                    p.ponto(x, y + i, cor)
                }
            }
            return
        }
        // Pingos (ou fagulhas) que correm para o centro enquanto a bola cresce.
        for (i in 0 until 5) {
            val f = (t * 2.2f + i * 0.2f) % 1f
            val a = i * 2f * PI.toFloat() / 5f + t * 1.4f
            val d = 11f * (1f - f)
            p.ponto((x + cos(a) * d).roundToInt(), (y + sin(a) * d * 0.8f).roundToInt(), Cor.comAlfa(c[2], (210 * f).toInt()))
        }
        val r = (1 + k * 2.6f).roundToInt()
        p.circuloCheio(x, y, r + 1, Cor.comAlfa(c[1], 110))
        p.circuloCheio(x, y, r, c[1])
        if (r > 1) p.circuloCheio(x, y, r - 1, c[2])
        p.ponto(x - 1, y - 1, c[3])
    }

    // ---- O voo ------------------------------------------------------------------------------------------------

    /** O tiro no ar, em ([bx], [by]), indo na direção ([dx], [dy]). */
    fun voando(p: Pincel, m: Municao, bx: Float, by: Float, dx: Float, dy: Float, t: Float) {
        val x = bx.roundToInt()
        val y = by.roundToInt()
        fun atras(d: Float, lado: Float = 0f): Pair<Int, Int> = (bx - dx * d - dy * lado).roundToInt() to (by - dy * d + dx * lado).roundToInt()
        when (m) {
            Municao.VIROTE -> {
                // O risco do ar, a haste, as penas e a ponta de aço.
                for (d in 9..17) atras(d.toFloat()).let { (px, py) -> p.ponto(px, py, Cor.comAlfa(FERRO[2], 130 - (d - 9) * 13)) }
                for (d in 0..8) atras(d.toFloat()).let { (px, py) ->
                    p.ponto(px, py + 1, Cor.comAlfa(PAU[0], 200))
                    p.ponto(px, py, if (d < 2) FERRO[2] else if (d < 4) FERRO[1] else PAU[if (d % 2 == 0) 2 else 1])
                }
                for (l in -1..1 step 2) atras(7f, l.toFloat()).let { (px, py) -> p.ponto(px, py, FERRO[2]) }
                for (l in -1..1 step 2) atras(8f, l * 1.6f).let { (px, py) -> p.ponto(px, py, FERRO[1]) }
            }
            Municao.SEMENTE -> {
                // Roda no ar, com duas folhinhas presas atrás.
                for (i in 0..1) {
                    val (px, py) = atras(5f + i * 3f, sin(t * 16f + i * 2f) * 2f)
                    p.ponto(px, py, FOLHA[2])
                    p.ponto(px + 1, py, FOLHA[1])
                }
                val a = t * 18f
                val ux = cos(a)
                val uy = sin(a)
                for (d in -2..2) {
                    val r = if (abs(d) == 2) 1 else 2
                    p.circuloCheio((x + ux * d).roundToInt(), (y + uy * d).roundToInt(), r - 1, SEMENTE[1])
                }
                p.circuloCheio(x, y, 2, SEMENTE[1])
                p.circuloCheio(x, y, 1, SEMENTE[2])
                p.ponto((x + ux).roundToInt(), (y + uy).roundToInt(), SEMENTE[3])
                p.linha((x - ux * 2).roundToInt(), (y - uy * 2).roundToInt(), (x + ux * 2).roundToInt(), (y + uy * 2).roundToInt(), SEMENTE[0])
            }
            Municao.AGUA -> {
                // Um jato: grosso na frente, desfiando em gotas para trás.
                for (i in 9 downTo 1) {
                    val (px, py) = atras(i * 1.9f, sin(t * 22f + i * 0.9f) * (i / 9f) * 1.6f)
                    val r = if (i < 4) 2 else if (i < 7) 1 else 0
                    p.circuloCheio(px, py, r, Cor.comAlfa(AGUA[if (i < 4) 2 else 1], 235 - i * 16))
                }
                p.circuloCheio(x, y, 3, AGUA[1])
                p.circuloCheio(x, y, 2, AGUA[2])
                p.ponto(x - 1, y - 1, AGUA[3])
                p.ponto(x, y - 1, AGUA[3])
                for (i in 0..2) {
                    val k = (t * 3f + i * 0.33f) % 1f
                    val (px, py) = atras(6f + i * 4f, (i - 1) * 3f)
                    p.ponto(px, py + (k * 6f).toInt(), Cor.comAlfa(AGUA[2], (220 * (1f - k)).toInt()))
                }
            }
            Municao.CHAMA_FRIA -> {
                // Uma chama deitada, de línguas que se torcem, com dois olhinhos.
                for (i in 8 downTo 1) {
                    val (px, py) = atras(i * 1.7f, sin(t * 15f + i * 0.8f) * (i / 8f) * 3f)
                    p.circuloCheio(px, py, if (i < 3) 2 else if (i < 6) 1 else 0, Cor.comAlfa(FRIA[if (i < 4) 1 else 0], 225 - i * 18))
                }
                p.circuloCheio(x, y, 5, Cor.comAlfa(FRIA[1], 55))
                p.circuloCheio(x, y, 3, FRIA[1])
                p.circuloCheio(x, y, 2, FRIA[2])
                p.ponto(x - 1, y, FRIA[0])
                p.ponto(x + 1, y, FRIA[0])
                p.ponto(x, y - 1, FRIA[3])
            }
            Municao.CALDO, Municao.FOGO -> {
                // Uma colherada que balança, borbulha e pinga pelo caminho.
                val g = sin(t * 14f)
                for (i in 1..5) {
                    val (px, py) = atras(i * 2.4f, sin(t * 9f + i) * 1.4f)
                    p.circuloCheio(px, py, if (i < 3) 1 else 0, Cor.comAlfa(CALDO[1], 215 - i * 28))
                }
                p.elipseCheia(x, y, 4 + if (g > 0.3f) 1 else 0, 3 + if (g < -0.3f) 1 else 0, CALDO[0])
                p.elipseCheia(x, y, 3, 2, CALDO[1])
                p.ponto(x - 1, y - 1, CALDO[3])
                p.ponto(x + 1, y, CALDO[2])
                for (i in 0..2) {
                    val k = (t * 2f + i * 0.33f) % 1f
                    val (px, py) = atras(3f + i * 5f)
                    p.linhaV(px, py + 2 + (k * 8f).toInt(), 2, Cor.comAlfa(CALDO[2], (230 * (1f - k)).toInt()))
                }
            }
        }
    }

    // ---- O estouro ------------------------------------------------------------------------------------------------

    /** O tiro batendo em ([x], [y]); [f] vai de 0 a 1. */
    fun estouro(p: Pincel, m: Municao, x: Int, y: Int, f: Float) {
        val c = cores(m)
        val alfa = (255 * (1f - f)).toInt()
        fun pedacos(quantos: Int, longe: Float, sobe: Float, cai: Float, cor: (Int) -> Int, desenho: (Int, Int, Int) -> Unit = { px, py, k -> p.ponto(px, py, Cor.comAlfa(cor(k), alfa)) }) {
            for (i in 0 until quantos) {
                val a = i * 2f * PI.toFloat() / quantos + 0.4f
                val d = longe * Cinema.suave(f) * (0.65f + 0.35f * Cinema.sorte(i, 5))
                desenho((x + cos(a) * d).roundToInt(), (y + sin(a) * d * Aviso.ACHATAMENTO - sobe * f + cai * f * f).roundToInt(), i)
            }
        }
        when (m) {
            Municao.VIROTE -> {
                // Lascas compridas, a ponta entortada e a poeira.
                pedacos(7, 13f, 14f, 20f, { PAU[it % 3] }) { px, py, i ->
                    val a = i * 1.3f + f * 9f
                    p.linha(px, py, (px + cos(a) * 3f).roundToInt(), (py + sin(a) * 2f).roundToInt(), Cor.comAlfa(PAU[1 + i % 2], alfa))
                }
                if (f < 0.25f) p.circuloCheio(x, y, 2, FERRO[2])
                pedacos(4, 9f, 4f, 0f, { FERRO[1] })
            }
            Municao.SEMENTE -> {
                if (f < 0.3f) p.circuloCheio(x, y, 3, Cor.comAlfa(SEMENTE[3], alfa))
                pedacos(6, 12f, 16f, 22f, { SEMENTE[1 + it % 3] }) { px, py, i -> p.retangulo(px, py, 2, 1 + i % 2, Cor.comAlfa(SEMENTE[1 + i % 3], alfa)) }
                pedacos(5, 15f, 9f, 6f, { FOLHA[it % 3] }) { px, py, i ->
                    p.ponto(px, py, Cor.comAlfa(FOLHA[1 + i % 2], alfa))
                    p.ponto(px + 1, py + if ((f * 12f + i).toInt() % 2 == 0) 0 else 1, Cor.comAlfa(FOLHA[1], alfa))
                }
            }
            Municao.AGUA -> {
                // A coroa da gota: um anel que abre no chão e os pingos que sobem e caem.
                val r = 3f + 13f * Cinema.suave(f)
                Cinema.anel(p, x, y + 3, r, r * 0.55f, 2f * (1f - f) + 0.6f, Cor.comAlfa(AGUA[2], alfa))
                pedacos(9, 11f, 26f, 30f, { AGUA[2 + it % 2] }) { px, py, i ->
                    p.ponto(px, py, Cor.comAlfa(AGUA[2 + i % 2], alfa))
                    p.ponto(px, py + 1, Cor.comAlfa(AGUA[1], alfa))
                }
                if (f < 0.3f) p.elipseCheia(x, y, 5, 4, Cor.comAlfa(AGUA[3], alfa))
            }
            Municao.CHAMA_FRIA -> {
                val r = 2f + 12f * Cinema.suave(f)
                Cinema.anel(p, x, y + 2, r, r * 0.6f, 1.6f, Cor.comAlfa(FRIA[1], alfa))
                // Línguas de chama que sobem e se apagam por pontinhos.
                for (i in -2..2) {
                    val alto = ((9 - abs(i) * 2) * (1f - f) + 2f).toInt()
                    for (k in 0 until alto) {
                        val px = x + i * 3 + (sin(f * 14f + k * 0.7f + i) * 1.2f).roundToInt()
                        val py = y + 2 - k - (f * 8f).toInt()
                        if (limiarBayer(px, py) >= f) p.ponto(px, py, FRIA[if (k < 2) 2 else if (k < alto - 2) 1 else 0])
                    }
                }
            }
            Municao.CALDO, Municao.FOGO -> {
                // A poça que espalha, as bolhas que estouram e o vapor.
                val r = 3f + 10f * Cinema.suave((f * 2f).coerceAtMost(1f))
                p.elipseCheia(x, y + 3, r.roundToInt(), (r * 0.55f).roundToInt(), Cor.comAlfa(CALDO[0], alfa * 3 / 4))
                p.elipseCheia(x, y + 3, (r * 0.75f).roundToInt(), (r * 0.4f).roundToInt(), Cor.comAlfa(CALDO[1], alfa * 3 / 4))
                for (i in 0 until 5) {
                    val nasce = i * 0.13f
                    val k = Cinema.fase(f, nasce, nasce + 0.4f)
                    if (k <= 0f || k >= 1f) continue
                    val px = x - 7 + i * 3 + i % 2
                    p.circuloCheio(px, y + 2 - (k * 7f).toInt(), if (k < 0.75f) 1 else 0, CALDO[if (i % 2 == 0) 2 else 3])
                }
                pedacos(6, 12f, 18f, 24f, { CALDO[2] })
            }
        }
        if (m != Municao.VIROTE && f < 0.12f) p.circuloCheio(x, y, 4, c[3])
    }
}
