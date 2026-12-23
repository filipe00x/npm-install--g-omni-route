package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.Ponto
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O baú se abre no mapa. Ele treme e a luz vaza pela fresta; a tampa salta num clarão, as moedas voam, quicam no chão e
 * correm para o herói; e o que havia dentro sobe girando na luz até ficar em cima da cabeça dele.
 */
internal class Achado(val bau: Ponto, private val ouro: Int, private val pocoes: Int) {
    var t = 0f
        private set

    /** O texto do que havia dentro já foi lido: o que está em cima do herói entra na mochila. */
    private var guardou = -1f

    val aberto: Boolean get() = t >= ABRE

    /** O herói já está com o achado na mão: pode aparecer o texto. */
    val pronto: Boolean get() = t >= CHEGA + 0.35f
    val acabou: Boolean get() = guardou >= GUARDA

    private val moedas = (4 + ouro / 40).coerceAtMost(12)
    private val coisas: List<Sprite> = buildList {
        if (ouro > 0) add(SACO)
        repeat(pocoes.coerceAtMost(2)) { add(Interface.POCAO) }
    }

    /** O chão de onde sai tudo: a boca do baú. */
    private val bx = (bau.coluna + bau.largura / 2f) * TILE
    private val by = (bau.linha + bau.altura) * TILE - 6f

    fun atualizar(dt: Float) {
        t += dt
        if (guardou >= 0f) guardou += dt
    }

    fun guardar() {
        if (guardou < 0f) guardou = 0f
    }

    /** Quanto o baú treme para o lado, antes de abrir. */
    fun tremor(): Int {
        val noTranco = t in 0.06f..0.2f || t in 0.3f..ABRE
        return if (noTranco && (t * 40f).toInt() % 2 == 0) 1 else 0
    }

    /** O herói já se virou para quem joga, com o achado chegando em cima dele. */
    val mostrando: Boolean get() = t >= CHEGA - 0.12f

    /** Um toque durante a cena: vai direto para o achado na mão. */
    fun apressar() {
        if (t < CHEGA) t = CHEGA
    }

    private var avisou = false

    /** Verdade uma vez só, no instante em que a tampa salta. */
    fun acabouDeAbrir(): Boolean = (aberto && !avisou).also { if (it) avisou = true }

    /** A luz que sai do baú, para clarear um lugar escuro: de 0 a 1. */
    fun clareia(): Float = if (!aberto) 0.35f * Cinema.fase(t, 0.05f, ABRE) else maxOf(1f - Cinema.fase(t, ABRE + 0.7f, ABRE + 1.6f), 0.45f)

    val luzX: Int get() = bx.roundToInt()
    val luzY: Int get() = by.roundToInt() - 6

    /** A linha do chão do baú: a luz se desenha logo depois dele, atrás de quem está na frente. */
    val chaoDoBau: Int get() = (bau.linha + bau.altura) * TILE

    /** Quanto o herói sobe do chão: o susto quando a tampa salta e o pulo de alegria quando o achado chega. */
    fun pulo(): Int {
        val susto = Cinema.fase(t, ABRE, ABRE + 0.2f)
        val alegria = Cinema.fase(t, CHEGA, CHEGA + 0.28f)
        return (4f * 4f * susto * (1f - susto) + 6f * 4f * alegria * (1f - alegria)).roundToInt()
    }

    /** Quanto o herói está para trás do lugar dele, em pixels: ele recua com o susto e só volta depois de guardar o achado. */
    fun recuo(): Pair<Float, Float> {
        val vai = Cinema.suave(Cinema.fase(t, ABRE, ABRE + 0.2f))
        val volta = if (guardou >= 0f) Cinema.macio((guardou / GUARDA).coerceAtMost(1f)) else 0f
        val d = RECUO * vai * (1f - volta)
        return (bau.pisoColuna - bau.coluna).coerceIn(-1, 1) * d to (bau.pisoLinha - bau.linha).coerceIn(-1, 1) * d
    }

    /** A luz no chão, embaixo de todo mundo. */
    fun noChao(p: Pincel) {
        if (!aberto) return
        val k = Cinema.fase(t, ABRE, ABRE + 0.6f)
        if (k < 1f) Cinema.anel(p, bx.roundToInt(), by.roundToInt() + 4, 4f + 30f * Cinema.suave(k), 2f + 15f * Cinema.suave(k), 2f, Cor.comAlfa(OURO[3], (220 * (1f - k)).toInt()))
    }

    /** A luz do baú: a que vaza pela fresta e, depois, a coluna que sobe dele. */
    fun luz(p: Pincel) {
        val x = bx.roundToInt()
        val y = by.roundToInt()
        if (!aberto) {
            // A luz vaza pela fresta da tampa.
            val k = Cinema.fase(t, 0.05f, ABRE)
            for (i in 0 until 5) {
                val alto = ((3 + (i * 7) % 5) * k * (0.7f + 0.3f * sin(t * 40f + i))).roundToInt()
                p.linhaV(x - 5 + i * 5 / 2, y - 3 - alto, alto, Cor.comAlfa(OURO[4], (200 * k).toInt()))
            }
            return
        }
        val some = 1f - Cinema.fase(t, ABRE + 0.7f, ABRE + 1.3f)
        if (some > 0f) {
            coluna(p, x, y, some)
            Cinema.brilho(p, bx, by - 4f, 26f * some, OURO[3], 0.75f * some)
            Cinema.faiscas(p, t - ABRE, x, y - 4, 16, 44f, OURO, semente = bau.coluna)
        }
    }

    /** As moedas e o achado, por cima de todos; o herói está com os pés em ([hx], [hy]). */
    fun porCima(p: Pincel, hx: Float, hy: Float) {
        if (!aberto) return
        for (i in 0 until moedas) moeda(p, i, hx, hy)
        achado(p, hx, hy)
    }

    /** A coluna de luz que sai do baú: estreita em cima, com a beira pontilhada. */
    private fun coluna(p: Pincel, x: Int, y: Int, forca: Float) {
        val alto = (74 * Cinema.suave(Cinema.fase(t, ABRE, ABRE + 0.16f))).toInt()
        for (j in 0 until alto) {
            val f = j / 74f
            val meia = (6.5f * (1f - f * 0.45f) * (0.4f + 0.6f * forca))
            for (dx in -meia.toInt()..meia.toInt()) {
                val dentro = 1f - abs(dx) / (meia + 1f)
                val a = (215 * forca * (1f - f) * (0.35f + 0.65f * dentro)).toInt()
                p.ponto(x + dx, y - 4 - j, Cor.comAlfa(if (dentro > 0.55f) OURO[4] else OURO[3], a))
            }
        }
    }

    private fun moeda(p: Pincel, i: Int, hx: Float, hy: Float) {
        val nasce = ABRE + 0.02f * i
        val idade = t - nasce
        if (idade < 0f) return
        val lado = (Cinema.sorte(i, 31) - 0.5f) * 2f
        val cai = 0.42f + 0.16f * Cinema.sorte(i, 32)
        // Cai a um palmo do baú, quica uma vez e, um instante depois, corre para o herói.
        val alvoX = bx + lado * 26f
        val alvoY = by + 4f + 9f * Cinema.sorte(i, 33)
        val puxa = Cinema.acelera(Cinema.fase(t, PUXA + 0.03f * i, PUXA + 0.03f * i + 0.24f))
        if (puxa >= 1f) {
            val k = Cinema.fase(t, PUXA + 0.03f * i + 0.24f, PUXA + 0.03f * i + 0.4f)
            if (k < 1f) Cinema.estrela(p, hx.roundToInt() + (lado * 5).toInt(), hy.roundToInt() - 10, (2 * (1f - k)).roundToInt(), OURO[4], Paleta.BRANCO)
            return
        }
        val k = (idade / cai).coerceAtMost(1f)
        val noChaoX = bx + (alvoX - bx) * k
        val noChaoY = by + (alvoY - by) * k
        val alto = if (k < 1f) 30f * 4f * k * (1f - k) else quique((idade - cai) / 0.2f)
        val x = noChaoX + (hx - noChaoX) * puxa
        val y = noChaoY - alto + (hy - 10f - (noChaoY - alto)) * puxa
        // A moeda gira: larga, estreita, larga.
        val fina = ((t * 14f + i).toInt() % 4) == 2
        val cx = x.roundToInt()
        val cy = y.roundToInt()
        if (fina) {
            p.linhaV(cx, cy - 2, 4, OURO[3])
            p.linhaV(cx + 1, cy - 2, 4, OURO[1])
        } else {
            p.retangulo(cx - 1, cy - 2, 3, 4, OURO[3])
            p.ponto(cx - 1, cy - 2, OURO[4])
            p.linhaV(cx + 1, cy - 1, 3, OURO[2])
            p.linhaH(cx - 1, cy + 2, 3, OURO[1])
        }
    }

    private fun quique(k: Float) = if (k >= 1f) 0f else 6f * 4f * k * (1f - k)

    /** O que havia dentro, subindo do baú até a cabeça do herói, com os raios girando atrás. */
    private fun achado(p: Pincel, hx: Float, hy: Float) {
        val k = Cinema.fase(t, ABRE + 0.1f, CHEGA)
        if (k <= 0f || coisas.isEmpty() || acabou) return
        val entra = if (guardou >= 0f) Cinema.acelera((guardou / GUARDA).coerceAtMost(1f)) else 0f
        // Em cima do herói e, quando o baú está logo atrás dele, em cima do baú também.
        val alvoY = minOf(hy - ALTURA_DO_HEROI - 9f, if (abs(hx - bx) < 6f && by < hy) by - 21f else hy)
        val s = Cinema.suave(k)
        val x = bx + (hx - bx) * s
        // Sobe primeiro, num arco, e pousa em cima da cabeça; depois flutua.
        val y = by - 6f + (alvoY - by + 6f) * s - 16f * 4f * k * (1f - k) * 0.5f + (if (k >= 1f) sin(t * 3.4f) * 1.2f else 0f) + entra * (ALTURA_DO_HEROI - 2f)
        if (k >= 1f && entra < 1f) raios(p, x, y, (1f - entra) * Cinema.suave(Cinema.fase(t, CHEGA, CHEGA + 0.25f)))
        if (entra > 0.55f) {
            Cinema.brilho(p, x, y, 12f * (1f - entra) + 3f, OURO[4], 0.8f)
            return
        }
        val largura = coisas.sumOf { it.largura } + (coisas.size - 1) * 2
        var cx = x.roundToInt() - largura / 2
        for (c in coisas) {
            p.sprite(c, cx, y.roundToInt() - c.altura / 2)
            cx += c.largura + 2
        }
        for (i in 0 until 3) {
            val f = (t * 1.4f + i / 3f) % 1f
            val ang = i * 2.4f + (t * 1.4f + i / 3f).toInt() * 1.9f
            Cinema.estrela(p, (x + cos(ang) * 11f).roundToInt(), (y + sin(ang) * 8f).roundToInt(), if (f < 0.5f) 1 else 0, Cor.comAlfa(OURO[4], (230 * (1f - f)).toInt()), Paleta.BRANCO)
        }
    }

    /** Doze raios que giram devagar atrás do achado, um sim, um não mais comprido. */
    private fun raios(p: Pincel, x: Float, y: Float, forca: Float) {
        Cinema.brilho(p, x, y, 13f * forca, OURO[3], 0.55f)
        for (i in 0 until 12) {
            val ang = i * PI.toFloat() / 6f + t * 0.7f
            val longe = (if (i % 2 == 0) 21f else 15f) * forca
            var r = 7f
            while (r < longe) {
                val a = (190 * (1f - r / (longe + 2f))).toInt()
                p.ponto((x + cos(ang) * r).roundToInt(), (y + sin(ang) * r).roundToInt(), Cor.comAlfa(OURO[4], a))
                r += 1f
            }
        }
    }

    companion object {
        /** A tampa salta. */
        const val ABRE = 0.46f

        /** O achado chega em cima do herói. */
        const val CHEGA = 1.12f

        /** As moedas correm para o herói. */
        private const val PUXA = 1.0f

        /** Segundos até o achado entrar na mochila. */
        private const val GUARDA = 0.3f
        private const val ALTURA_DO_HEROI = 24f

        /** Pixels que o herói recua com o susto. */
        private const val RECUO = 7f

        private val OURO = intArrayOf(Cor.rgb(0x5C3808), Cor.rgb(0xA86C14), Cor.rgb(0xE0A028), Cor.rgb(0xFFD458), Cor.rgb(0xFFF8D0))

        /** Um saquinho de couro cheio de moedas. */
        private val SACO: Sprite by lazy {
            Sprite.de(
                """
                ...kkkk...
                ..kydyOk..
                ...kOyk...
                ..kttttk..
                .kbBBbbbk.
                kbBBbbbbdk
                kbBbybbbdk
                kbbyYybbdk
                kbbbybbddk
                .kddddddk.
                ..kkkkkk..
                """.trimIndent(),
                mapOf(
                    'k' to Cor.rgb(0x2A1610), 'b' to Cor.rgb(0xA8703C), 'B' to Cor.rgb(0xD09858), 'd' to Cor.rgb(0x7A4C28),
                    't' to Cor.rgb(0xD8B070), 'y' to Cor.rgb(0xFFD458), 'Y' to Cor.rgb(0xFFF8D0), 'O' to Cor.rgb(0xE0A028),
                ),
            )
        }
    }
}
