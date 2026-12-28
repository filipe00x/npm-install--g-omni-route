package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Molde
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Tinta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.peca
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.arte.tomDasCinco
import io.github.filipe00x.rpg.gfx.Ampliacao
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Uma porção de bolotas (fogo, fumaça, poeira, nuvem) pintadas como um corpo só: cada uma é uma esfera, a da frente
 * tapa a de trás, a luz vem do alto e o contorno escuro só passa por fora de todas.
 */
internal class Bolotas(maximo: Int) {
    private val xs = FloatArray(maximo)
    private val ys = FloatArray(maximo)
    private val rs = FloatArray(maximo)
    private val quente = FloatArray(maximo)
    private val qual = IntArray(maximo)
    private var n = 0

    fun limpar(): Bolotas {
        n = 0
        return this
    }

    /** Uma bolota em ([x], [y]) com o tom médio [calor], de 0 (a cor mais escura da [paleta] dela) a 1 (a mais clara). */
    fun por(x: Float, y: Float, raio: Float, calor: Float, paleta: Int = 0) {
        if (raio < 0.8f || n == xs.size) return
        xs[n] = x
        ys[n] = y
        rs[n] = raio
        quente[n] = calor
        qual[n] = paleta
        n++
    }

    /** Pinta com a [paleta], da mais escura (o contorno) à mais clara. [volume] é o quanto a luz muda o tom. */
    fun pintar(p: Pincel, paleta: IntArray, alfa: Float = 1f, volume: Float = 0.4f) = pintar(p, arrayOf(paleta), alfa, volume)

    /** Pinta cada bolota com a paleta dela. Só as que usam as primeiras [acesas] soltam luz: as outras já são fumaça. */
    fun pintar(p: Pincel, paletas: Array<IntArray>, alfa: Float = 1f, volume: Float = 0.4f, acesas: Int = paletas.size) {
        if (n == 0 || alfa <= 0.02f) return
        var x0 = Float.MAX_VALUE
        var y0 = Float.MAX_VALUE
        var x1 = -Float.MAX_VALUE
        var y1 = -Float.MAX_VALUE
        for (i in 0 until n) {
            x0 = min(x0, xs[i] - rs[i])
            y0 = min(y0, ys[i] - rs[i])
            x1 = max(x1, xs[i] + rs[i])
            y1 = max(y1, ys[i] + rs[i])
        }
        val a = (255 * alfa).toInt().coerceIn(0, 255)
        for (y in floor(y0).toInt()..ceil(y1).toInt()) {
            val py = y + 0.5f
            for (x in floor(x0).toInt()..ceil(x1).toInt()) {
                val px = x + 0.5f
                var frente = -Float.MAX_VALUE
                var quem = -1
                var beira = 0f
                for (i in 0 until n) {
                    val dx = px - xs[i]
                    val dy = py - ys[i]
                    val r = rs[i]
                    val d2 = dx * dx + dy * dy
                    if (d2 >= r * r) continue
                    beira = max(beira, r - sqrt(d2))
                    // Quem está mais embaixo na tela está mais perto.
                    val z = sqrt(r * r - d2) + ys[i] * 0.45f
                    if (z > frente) {
                        frente = z
                        quem = i
                    }
                }
                if (quem < 0) continue
                val r = rs[quem]
                val luz = -((px - xs[quem]) * 0.5f + (py - ys[quem]) * 0.8f) / r
                val paleta = paletas[qual[quem]]
                val cor = if (beira < 1f) paleta[0] else tomDasCinco(paleta, quente[quem] + luz * volume)
                val tinta = if (a == 255) cor else Cor.comAlfa(cor, (cor ushr 24) * a / 255)
                if (qual[quem] < acesas) p.ponto(x, y, tinta) else p.pontoApagado(x, y, tinta)
            }
        }
    }
}

/**
 * As peças gigantes das ults: explosões, colunas, raios, talhos que atravessam a tela, cristais, rachaduras, a lua, o sol,
 * o meteoro e a arma do herói do tamanho de uma torre. Todas em tons chapados, em pixels inteiros do mundo, e só
 * dependem do tempo que recebem.
 *
 * As cores são sempre as cinco da ult, da mais escura à mais clara.
 */
internal object Gigantes {
    const val ACH = 0.7f
    private val bolotas = Bolotas(52)

    // ---- Fogo, fumaça e poeira -----------------------------------------------------------------------------

    /**
     * As cinco idades do fogo de uma explosão, em seis tons cada uma: a chama, a chama que cansa, a brasa (o alto já é
     * fumaça, e o lado de baixo ainda arde), a fumaça com o último calor e a fumaça.
     */
    fun idadesDoFogo(cs: IntArray): Array<IntArray> {
        val f = IntArray(FUMO.size) { Cor.misturar(FUMO[it], cs[1], 0.14f) }
        val fio = Cor.misturar(cs[0], cs[1], 0.45f)
        return arrayOf(
            intArrayOf(fio, cs[1], cs[2], cs[3], cs[4], Paleta.BRANCO),
            intArrayOf(fio, cs[1], cs[2], Cor.misturar(cs[2], cs[3], 0.6f), cs[3], cs[4]),
            intArrayOf(f[0], cs[2], cs[1], Cor.misturar(f[2], cs[1], 0.45f), Cor.misturar(f[3], cs[2], 0.35f), Cor.misturar(f[4], cs[3], 0.4f)),
            intArrayOf(f[0], cs[1], Cor.misturar(f[1], cs[1], 0.4f), f[2], f[3], Cor.misturar(f[4], cs[2], 0.2f)),
            f,
        )
    }

    /**
     * A explosão de [raio] px no chão em ([x], [y]), [t] segundos depois de estourar: o clarão, a bola de fogo, que esfria de
     * fora para dentro, e a fumaça que sobe.
     */
    fun explosao(p: Pincel, x: Float, y: Float, raio: Float, t: Float, cs: IntArray, semente: Int = 1) {
        if (t < 0f || t > EXPLODE) return
        if (t < 0.055f) {
            estrelao(p, x, y - raio * 0.25f, raio * 1.15f, 11, semente * 0.7f, Paleta.BRANCO, cs[4])
            return
        }
        val abre = Cinema.suave(Cinema.fase(t, 0f, 0.26f))
        val some = Cinema.fase(t, 0.45f, EXPLODE)
        val b = bolotas.limpar()
        // De fora para dentro: a coroa rente ao chão, que esfria primeiro; o corpo; e o miolo, que sobe e arde até o fim.
        for (i in 0 until 31) {
            val anel = if (i < 16) 0 else if (i < 26) 1 else 2
            val a = (i + 0.7f * Cinema.sorte(i, semente)) * Cinema.VOLTA / (if (anel == 0) 16f else if (anel == 1) 10f else 5f)
            val s1 = Cinema.sorte(i, semente + 1)
            val s2 = Cinema.sorte(i, semente + 2)
            val s3 = Cinema.sorte(i, semente + 3)
            val d = raio * abre * (if (anel == 0) 0.56f + 0.26f * s1 else if (anel == 1) 0.3f + 0.16f * s1 else 0.14f)
            val alto = raio * abre * (if (anel == 0) 0.02f + 0.2f * s2 else if (anel == 1) 0.16f + 0.4f * s2 else 0.3f + 0.45f * s2)
            val r = raio * (if (anel == 0) 0.13f + 0.13f * s3 else if (anel == 1) 0.21f + 0.12f * s3 else 0.27f + 0.08f * s3) * (0.5f + 0.5f * abre)
            val esfria = Cinema.fase(t, 0.08f + 0.11f * anel + 0.1f * s1, 0.36f + 0.13f * anel + 0.12f * s2)
            val calor = (if (anel == 0) 0.4f else if (anel == 1) 0.56f else 0.78f) * (1f - esfria) + 0.5f * esfria
            b.por(
                x + cos(a) * d, y + sin(a) * d * ACH - alto - (16f + 26f * s3) * some * (0.6f + 0.4f * anel),
                r * (1f - some * (0.5f + 0.5f * s2)), calor, (esfria * 4.6f).toInt().coerceIn(0, 4),
            )
        }
        b.pintar(p, idadesDoFogo(cs), alfa = 1f - Cinema.fase(t, 0.74f, EXPLODE), acesas = 2)
    }

    /**
     * A poeira que corre rente ao chão para fora de ([x], [y]): tufos baixos, cada um de quatro bolotas miúdas, que se
     * desfazem no caminho. Terra não brilha.
     */
    fun poeirao(p: Pincel, x: Float, y: Float, raio: Float, t: Float, dura: Float, cores: IntArray = POEIRA, semente: Int = 1, quantas: Int = 14) {
        val k = t / dura
        if (k < 0f || k >= 1f) return
        val tufos = min(quantas, 13)
        val vive = if (k < 0.14f) 0.5f + 0.5f * k / 0.14f else 1f - Cinema.macio((k - 0.14f) / 0.86f)
        val b = bolotas.limpar()
        for (i in 0 until tufos) {
            val s1 = Cinema.sorte(i, semente + 1)
            val s2 = Cinema.sorte(i, semente + 2)
            val a = (i + 0.7f * Cinema.sorte(i, semente)) * Cinema.VOLTA / tufos
            val d = raio * (0.3f + 0.74f * Cinema.suave(k)) * (0.8f + 0.36f * s1)
            val r = (raio * 0.07f + 2.2f) * (0.7f + 0.7f * s2) * vive
            val cx = x + cos(a) * d
            val cy = y + sin(a) * d * ACH - 1f - 9f * k * s1
            b.por(cx, cy - r * 0.75f, r, 0.6f)
            b.por(cx - r * 1.05f, cy - r * 0.3f, r * 0.68f, 0.5f)
            b.por(cx + r * 1.0f, cy - r * 0.2f, r * 0.6f, 0.46f)
            b.por(cx + cos(a) * r * 2.1f, cy - r * 0.2f + sin(a) * r, r * 0.36f, 0.6f)
        }
        p.brilhando(0f) { b.pintar(p, cores, alfa = 0.88f * (1f - 0.75f * Cinema.fase(k, 0.5f, 1f)), volume = 0.3f) }
    }

    /** Uma nuvem que se junta no alto: [k] de 0 a 1. */
    fun nuvem(p: Pincel, x: Float, y: Float, largura: Float, t: Float, k: Float, cores: IntArray, semente: Int = 1) {
        if (k <= 0.02f) return
        val b = bolotas.limpar()
        val n = 11
        for (i in 0 until n) {
            val u = (i + 0.5f) / n * 2f - 1f
            val de = u * (2.2f - 1.2f * Cinema.suave(k))
            val r = largura * 0.17f * (1.15f - 0.55f * u * u) * (0.8f + 0.4f * Cinema.sorte(i, semente)) * Cinema.suave(k)
            b.por(x + de * largura * 0.5f + sin(t * 1.7f + i) * 2f, y + (Cinema.sorte(i, semente + 1) - 0.5f) * largura * 0.12f + sin(t * 2.3f + i * 2f), r, 0.4f)
        }
        p.brilhando(0f) { b.pintar(p, cores) }
    }

    /** Uma estrela cheia de [pontas] compridas e curtas: o clarão de um estouro. */
    fun estrelao(p: Pincel, x: Float, y: Float, raio: Float, pontas: Int, giro: Float, dentro: Int, fora: Int) {
        for ((k, cor) in arrayOf(1f to fora, 0.72f to dentro)) {
            val pts = ArrayList<Pair<Float, Float>>(pontas * 2)
            for (i in 0 until pontas * 2) {
                val a = giro + i * PI.toFloat() / pontas
                val r = raio * k * (if (i % 2 == 0) (if (i % 4 == 0) 1f else 0.72f) else 0.36f)
                pts += (x + cos(a) * r) to (y + sin(a) * r * 0.85f)
            }
            p.poligono(pts) { _, _ -> cor }
        }
    }

    // ---- As colunas e os raios -----------------------------------------------------------------------------

    /**
     * Uma coluna de luz ou de fogo do [topo] da tela até o chão em ([x], [base]), com [meia] px para cada lado: as beiras
     * tremem, riscos claros sobem e o pé se abre.
     */
    fun coluna(p: Pincel, x: Float, topo: Int, base: Float, meia: Float, t: Float, cs: IntArray) {
        if (meia < 0.7f) return
        // O miolo é claro, mas ainda tem a cor dela.
        val fio = Cor.misturar(cs[3], cs[4], 0.72f)
        val pe = base.roundToInt()
        for (y in topo..pe + (meia * 0.35f).toInt()) {
            val perto = Cinema.fase(y.toFloat(), base - meia * 1.6f, base)
            val abre = 1f + 0.7f * perto * perto * perto
            val abaixo = if (y > pe) sqrt(max(0f, 1f - (y - pe) * (y - pe) / (meia * meia * 0.1225f + 0.01f))) else 1f
            val treme = sin(y * 0.33f - t * 31f) * 0.05f + sin(y * 0.13f + t * 17f) * 0.05f
            val m = meia * (abre + treme) * abaixo
            for (xx in (x - m).roundToInt()..(x + m).roundToInt()) {
                val q = abs(xx + 0.5f - x) / m
                val coluna = floor((xx - x + 400f) / 3f).toInt()
                val s = (y + t * (190f + 120f * Cinema.sorte(coluna, 4))) / 46f + Cinema.sorte(coluna, 5) * 5f
                val risco = s - floor(s) < 0.4f
                val cor = when {
                    q > 0.9f -> cs[2]
                    q > 0.66f -> if (risco) cs[4] else cs[3]
                    q > 0.36f -> if (risco) Paleta.BRANCO else cs[4]
                    else -> if (risco) Paleta.BRANCO else fio
                }
                p.ponto(xx, y, cor)
            }
        }
    }

    /** Um raio grosso de ([x0], [y0]) a ([x1], [y1]), com galhos: cada [semente] é um desenho. */
    fun raio(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, grosso: Float, semente: Int, cs: IntArray, galhos: Int = 4) {
        val n = 16
        val xs = FloatArray(n + 1)
        val ys = FloatArray(n + 1)
        val dx = x1 - x0
        val dy = y1 - y0
        val longe = max(1f, sqrt(dx * dx + dy * dy))
        xs[0] = x0; ys[0] = y0; xs[n] = x1; ys[n] = y1
        var passo = n
        var folga = longe * 0.17f
        while (passo > 1) {
            val m = passo / 2
            var i = m
            while (i < n) {
                val d = (Cinema.sorte(semente * 17 + i, passo) - 0.5f) * 2f * folga
                xs[i] = (xs[i - m] + xs[i + m]) / 2f - dy / longe * d
                ys[i] = (ys[i - m] + ys[i + m]) / 2f + dx / longe * d
                i += passo
            }
            passo = m
            folga *= 0.52f
        }
        for ((g, cor) in arrayOf(grosso + 4f to cs[2], grosso + 1.6f to cs[3], grosso to Paleta.BRANCO)) {
            for (i in 0 until n) p.traco(xs[i], ys[i], xs[i + 1], ys[i + 1], g, g, cor)
        }
        for (k in 0 until galhos) {
            val i = 2 + (Cinema.sorte(semente + k, 31) * (n - 5)).toInt()
            val lado = if (Cinema.sorte(semente + k, 32) < 0.5f) -1f else 1f
            var gx = xs[i]
            var gy = ys[i]
            val a = atan2(dy, dx) + lado * (0.5f + 0.5f * Cinema.sorte(semente + k, 33))
            val cada = longe * (0.05f + 0.045f * Cinema.sorte(semente + k, 34))
            for (j in 0 until 4) {
                val b = a + (Cinema.sorte(semente + k * 5 + j, 35) - 0.5f) * 1.1f
                val nx = gx + cos(b) * cada
                val ny = gy + sin(b) * cada
                val g = grosso * (0.6f - 0.13f * j)
                p.traco(gx, gy, nx, ny, g + 2f, g + 1.6f, cs[3])
                p.traco(gx, gy, nx, ny, g, g * 0.8f, Paleta.BRANCO)
                gx = nx
                gy = ny
            }
        }
    }

    // ---- Os cortes -----------------------------------------------------------------------------------------

    /**
     * Um talho em arco: um pedaço de elipse em volta de ([cx], [cy]), de [a0] a [a1] (radianos, na tela), com [grossura] px
     * no meio e as pontas finas. Aparece de uma ponta à outra e some atrás: [de] e [ate], de 0 a 1, são o pedaço que se vê.
     * [giro] inclina a elipse.
     */
    fun talho(
        p: Pincel, cx: Float, cy: Float, rx: Float, ry: Float, a0: Float, a1: Float, grossura: Float, cs: IntArray,
        de: Float = 0f, ate: Float = 1f, giro: Float = 0f, alfa: Float = 1f,
    ) {
        if (ate <= de || alfa <= 0.02f) return
        val alcance = max(rx, ry).toInt() + 2
        val c = cos(giro)
        val s = sin(giro)
        val a = (255 * alfa).toInt()
        val passo = a1 - a0
        for (y in floor(cy).toInt() - alcance..ceil(cy).toInt() + alcance) for (x in floor(cx).toInt() - alcance..ceil(cx).toInt() + alcance) {
            val dx = x + 0.5f - cx
            val dy = y + 0.5f - cy
            val u = (dx * c + dy * s) / rx
            val v = (-dx * s + dy * c) / ry
            val d2 = u * u + v * v
            if (d2 > 1f || d2 < 0.04f) continue
            var q = (atan2(v, u) - a0) / passo
            val volta = Cinema.VOLTA / abs(passo)
            q -= floor(q / volta) * volta
            if (q < de || q > ate || q > 1f) continue
            // Quando o começo já sumiu, a cauda afina até ele.
            val g = grossura * sin(PI.toFloat() * q).pow(0.75f) * (if (de > 0f) min(1f, (q - de) * 3.4f) else 1f)
            val fundo = (1f - sqrt(d2)) * min(rx, ry)
            if (fundo > g) continue
            val f = fundo / g
            val cor = if (f < 0.34f) Paleta.BRANCO else if (f < 0.6f) cs[4] else if (f < 0.84f) cs[3] else cs[2]
            p.ponto(x, y, if (a >= 255) cor else Cor.comAlfa(cor, a))
        }
    }

    /**
     * Um risco reto e afiado que atravessa a tela por ([x], [y]) no [angulo]: [comprimento] px, [grossura] no meio. [abre] de
     * 0 a 1 é o quanto ele já correu (do começo para o fim).
     */
    fun risco(p: Pincel, x: Float, y: Float, angulo: Float, comprimento: Float, grossura: Float, abre: Float, cs: IntArray) {
        if (abre <= 0f || grossura < 0.4f) return
        val c = cos(angulo)
        val s = sin(angulo)
        val alcance = ceil(comprimento / 2f + grossura).toInt()
        val x0 = floor(x - abs(c) * alcance - abs(s) * grossura).toInt() - 1
        val x1 = ceil(x + abs(c) * alcance + abs(s) * grossura).toInt() + 1
        val y0 = floor(y - abs(s) * alcance - abs(c) * grossura).toInt() - 1
        val y1 = ceil(y + abs(s) * alcance + abs(c) * grossura).toInt() + 1
        for (yy in y0..y1) for (xx in x0..x1) {
            val dx = xx + 0.5f - x
            val dy = yy + 0.5f - y
            val q = (dx * c + dy * s) / comprimento + 0.5f
            if (q < 0f || q > abre) continue
            val perfil = sin(PI.toFloat() * (q / max(abre, 0.35f)).coerceIn(0f, 1f)).pow(0.6f)
            val g = max(0.5f, grossura / 2f * perfil)
            val d = abs(-dx * s + dy * c)
            if (d > g) continue
            p.ponto(xx, yy, if (d < g * 0.45f) Paleta.BRANCO else if (d < g * 0.75f) cs[4] else cs[3])
        }
    }

    // ---- O que brota do chão ---------------------------------------------------------------------------------

    /**
     * Um cristal em pé em ([x], [y]): duas faces, a aresta clara e o brilho. [k]: o quanto ele já cresceu (passa um pouco de 1
     * na mola). [escuro]: o vidro negro da obsidiana, que só tem o fio claro.
     */
    fun cristal(p: Pincel, x: Float, y: Float, alto: Float, largura: Float, tomba: Float, k: Float, cs: IntArray, escuro: Boolean = false) {
        val h = alto * k
        if (h < 2f) return
        val m = largura / 2f * min(1f, 0.5f + k * 0.5f)
        val px = x + tomba * k
        val ombro = 0.7f
        fun em(dx: Float, q: Float) = (x + dx + tomba * k * q) to (y - h * q)
        val esquerda = listOf(em(-m, 0f), em(-m * 0.92f, ombro), px to (y - h), em(m * 0.1f, ombro * 0.84f), em(m * 0.18f, 0f))
        val direita = listOf(em(m * 0.18f, 0f), em(m * 0.1f, ombro * 0.84f), px to (y - h), em(m * 0.88f, ombro * 0.9f), em(m, 0f))
        // O contorno, por fora das duas.
        for ((dx, dy) in LADOS) p.poligono(listOf(em(-m, 0f), em(-m * 0.92f, ombro), px to (y - h), em(m * 0.88f, ombro * 0.9f), em(m, 0f)).map { (a, b) -> (a + dx) to (b + dy) }) { _, _ -> cs[1] }
        if (escuro) {
            p.poligono(esquerda) { xx, yy -> if ((xx + yy).mod(17) < 2) cs[4] else if (yy > y - h * 0.35f) cs[2] else cs[3] }
            p.poligono(direita) { xx, yy -> if ((xx + yy).mod(19) < 2) cs[3] else cs[0] }
        } else {
            p.poligono(esquerda) { xx, yy -> if ((xx + yy).mod(11) < 3) Paleta.BRANCO else cs[4] }
            p.poligono(direita) { xx, yy -> if ((xx + yy).mod(13) < 3) cs[4] else if (yy > y - h * 0.3f) cs[2] else cs[3] }
        }
        val (ax, ay) = em(m * 0.1f, ombro * 0.84f)
        p.traco(ax, ay, px, y - h, 1f, 1f, if (escuro) cs[4] else Paleta.BRANCO)
    }

    /** Um espinho (ou uma raiz, ou um chifre) que sai do chão em ([x], [y]) e se curva: [grosso] px no pé. */
    fun espinho(p: Pincel, x: Float, y: Float, alto: Float, grosso: Float, tomba: Float, k: Float, cs: IntArray, farpas: Boolean = true) {
        val h = alto * k
        if (h < 2f) return
        fun em(q: Float): Pair<Float, Float> = (x + tomba * k * q * q) to (y - h * sin(q * 1.45f) / 0.9927f)
        val n = 10
        for (fora in 1 downTo 0) for (i in 0 until n) {
            val (ax, ay) = em(i / n.toFloat())
            val (bx, by) = em((i + 1f) / n)
            val g0 = grosso * (1f - i / n.toFloat()) + fora * 2f
            val g1 = grosso * (1f - (i + 1f) / n) + fora * 2f
            p.traco(ax, ay, bx, by, g0, g1, if (fora == 1) cs[0] else cs[2])
            if (fora == 0) {
                p.traco(ax - g0 * 0.22f, ay, bx - g1 * 0.22f, by, g0 * 0.4f, g1 * 0.4f, cs[3])
                p.traco(ax + g0 * 0.3f, ay, bx + g1 * 0.3f, by, g0 * 0.3f, g1 * 0.3f, cs[1])
            }
        }
        if (farpas) for (i in 2 until n - 1 step 2) {
            val (ax, ay) = em(i / n.toFloat())
            val lado = if (i % 4 == 0) -1f else 1f
            val g = grosso * (1f - i / n.toFloat()) / 2f
            p.traco(ax + lado * g, ay, ax + lado * (g + 4f), ay - 3f, 2f, 0.6f, cs[4])
        }
    }

    /** As rachaduras acesas que correm de ([x], [y]) para fora: [k], até onde já chegaram; [calor], o quanto brilham. */
    fun rachaduras(p: Pincel, x: Float, y: Float, raio: Float, k: Float, calor: Float, cs: IntArray, semente: Int = 1, quantas: Int = 8, alfa: Float = 1f) {
        if (k <= 0f || alfa <= 0.02f) return
        val a255 = (255 * alfa).toInt()
        val fundo = Cor.comAlfa(Cor.misturar(cs[0], Paleta.PRETO, 0.4f), a255)
        val acesa = Cor.comAlfa(if (calor > 0.66f) cs[4] else if (calor > 0.33f) cs[3] else cs[2], (a255 * min(1f, calor * 1.6f)).toInt())
        for (camada in 0..1) for (i in 0 until quantas) {
            var a = (i + 0.6f * Cinema.sorte(i, semente)) * Cinema.VOLTA / quantas
            var px = x
            var py = y
            val partes = 6
            val longo = raio * (0.7f + 0.45f * Cinema.sorte(i, semente + 1))
            for (j in 0 until partes) {
                if (j / partes.toFloat() >= k) break
                a += (Cinema.sorte(i * 9 + j, semente + 2) - 0.5f) * 0.9f
                val nx = px + cos(a) * longo / partes
                val ny = py + sin(a) * longo / partes * ACH
                val g = 3.6f * (1f - j / partes.toFloat()) + 0.6f
                if (camada == 0) p.traco(px, py, nx, ny, g + 1.4f, g + 0.6f, fundo) else if (calor > 0.05f) p.traco(px, py, nx, ny, g * 0.55f, g * 0.4f, acesa)
                if (j == 2 || j == 3 && i % 2 == 0) {
                    val b = a + (if ((i + j) % 2 == 0) 0.9f else -0.9f)
                    val d = longo * 0.2f
                    if (camada == 0) p.traco(nx, ny, nx + cos(b) * d, ny + sin(b) * d * ACH, g * 0.8f, 0.7f, fundo)
                    else if (calor > 0.05f) p.traco(nx, ny, nx + cos(b) * d * 0.8f, ny + sin(b) * d * 0.8f * ACH, g * 0.35f, 0.5f, acesa)
                }
                px = nx
                py = ny
            }
        }
    }

    /** As pedras que o golpe arranca: sobem girando, com a luz da ult por baixo, e caem. */
    fun pedras(p: Pincel, x: Float, y: Float, raio: Float, t: Float, cs: IntArray, semente: Int = 1, quantas: Int = 9, forca: Float = 1f, tamanho: Float = 1f, de: Float = 0.25f) = p.brilhando(0f) {
        for (i in 0 until quantas) {
            val a = Cinema.sorte(i, semente) * Cinema.VOLTA
            val v = raio * (0.6f + 1.1f * Cinema.sorte(i, semente + 1))
            val sobe = (95f + 110f * Cinema.sorte(i, semente + 2)) * forca
            val alto = sobe * t - 210f * t * t
            if (alto < 0f && t > 0.05f) continue
            val px = x + cos(a) * (raio * de + v * t)
            val py = y + sin(a) * (raio * de + v * t) * ACH - max(0f, alto)
            val r = (2f + 3.4f * Cinema.sorte(i, semente + 3)) * tamanho
            val giro = t * (5f + 9f * Cinema.sorte(i, semente + 4)) + i
            val pts = List(6) { j ->
                val b = giro + j * Cinema.VOLTA / 6f
                val rr = r * (0.75f + 0.45f * Cinema.sorte(i * 7 + j, semente + 5))
                (px + cos(b) * rr) to (py + sin(b) * rr)
            }
            p.poligono(pts.map { (u, w) -> (px + (u - px) * 1.35f) to (py + (w - py) * 1.35f) }) { _, _ -> PEDRA_FUNDA }
            p.poligono(pts) { xx, yy -> if (yy - py > r * 0.3f) cs[2] else if (xx - px + yy - py < -r * 0.3f) PEDRA_CLARA else PEDRA }
        }
    }

    // ---- O céu ---------------------------------------------------------------------------------------------

    /** A lua cheia de raio [r], com as crateras e o halo; [quanto] de 0 (só o fio) a 1 (cheia) corta a sombra dela. */
    fun lua(p: Pincel, cx: Float, cy: Float, r: Float, cs: IntArray, quanto: Float = 1f, alfa: Float = 1f) {
        if (r < 2f || alfa <= 0.02f) return
        val a = (255 * alfa).toInt()
        val fora = r + 5f
        for (yy in floor(cy - fora).toInt()..ceil(cy + fora).toInt()) for (xx in floor(cx - fora).toInt()..ceil(cx + fora).toInt()) {
            val dx = xx + 0.5f - cx
            val dy = yy + 0.5f - cy
            val d = sqrt(dx * dx + dy * dy)
            if (d > fora) continue
            if (quanto < 1f) {
                // A mordida da sombra, que deixa o crescente.
                val sx = dx + r * (0.25f + 1.2f * quanto)
                if (sx * sx + dy * dy < r * r * 0.86f) continue
            }
            if (d > r) {
                p.ponto(xx, yy, Cor.comAlfa(cs[3], if (d > r + 2.5f) a / 5 else a / 2))
                continue
            }
            var v = 0.98f - 0.38f * ((dx + dy) / (2f * r) + 0.4f).coerceIn(0f, 1f)
            for (c in CRATERAS) {
                val ex = dx / r - c[0]
                val ey = dy / r - c[1]
                val e = sqrt(ex * ex + ey * ey)
                if (e < c[2]) v -= if (ex + ey < -c[2] * 0.5f) 0.26f else 0.16f else if (e < c[2] + 0.06f && ex + ey > 0f) v += 0.1f
            }
            if (d > r - 1.2f) v = 1f
            p.ponto(xx, yy, Cor.comAlfa(tomDasCinco(cs, v), a))
        }
    }

    /** O sol de raio [r]: o disco em anéis de fogo e a coroa de [pontas] que gira, metade para cada lado. */
    fun sol(p: Pincel, cx: Float, cy: Float, r: Float, t: Float, cs: IntArray, pontas: Int = 14, achatado: Float = 1f) {
        if (r < 2f) return
        for (camada in 0..1) {
            val gira = if (camada == 0) t * 0.8f else -t * 1.1f
            for (i in 0 until pontas) {
                val a = gira + (i + camada * 0.5f) * Cinema.VOLTA / pontas
                val pulsa = 1f + 0.1f * sin(t * 13f + i * 2.4f)
                val fora = r * (if (camada == 0) 1.72f else 1.42f) * pulsa
                val meia = Cinema.VOLTA / pontas * 0.36f
                p.poligono(
                    listOf(
                        (cx + cos(a - meia) * r * 0.94f) to (cy + sin(a - meia) * r * 0.94f * achatado), (cx + cos(a) * fora) to (cy + sin(a) * fora * achatado),
                        (cx + cos(a + meia) * r * 0.94f) to (cy + sin(a + meia) * r * 0.94f * achatado),
                    ),
                ) { _, _ -> if (camada == 0) cs[2] else cs[3] }
            }
        }
        val claro = Cor.misturar(cs[3], cs[4], 0.6f)
        for (yy in floor(cy - r * achatado).toInt()..ceil(cy + r * achatado).toInt()) for (xx in floor(cx - r).toInt()..ceil(cx + r).toInt()) {
            val dx = xx + 0.5f - cx
            val dy = (yy + 0.5f - cy) / achatado
            val d = sqrt(dx * dx + dy * dy) / r
            if (d > 1f) continue
            // A superfície ferve em ondas que andam ao contrário uma da outra.
            val ferve = 0.07f * sin(dx * 0.42f + t * 9f) * sin(dy * 0.5f - t * 7f)
            val v = d + ferve
            val cor = if (v < 0.26f) Paleta.BRANCO else if (v < 0.48f) cs[4] else if (v < 0.7f) claro else if (v < 0.92f) cs[3] else cs[2]
            // Um disco grande que se iluminasse a si mesmo viraria um buraco branco: a luz sai da beira.
            if (r > GRANDE && v < 0.86f) p.pontoApagado(xx, yy, cor) else p.ponto(xx, yy, cor)
        }
        if (r > GRANDE && achatado > 0.9f) p.aceso(cx, cy, r)
    }

    /**
     * O meteoro de raio [r] em ([x], [y]), que vem no [angulo] (para onde ele vai): a rocha com a lava nas rachaduras e a
     * cauda de fogo atrás, de [cauda] px.
     */
    fun meteoro(p: Pincel, x: Float, y: Float, r: Float, angulo: Float, cauda: Float, t: Float, cs: IntArray) {
        val ux = cos(angulo)
        val uy = sin(angulo)
        val b = bolotas.limpar()
        val n = 26
        for (i in n - 1 downTo 0) {
            val q = i / (n - 1f)
            val balanca = (Cinema.sorte(i, 61 + (t * 18f).toInt() % 7) - 0.5f) * r * 0.9f * q
            b.por(x - ux * cauda * q - uy * balanca, y - uy * cauda * q + ux * balanca, r * (1.12f - 0.95f * q.pow(0.7f)), 0.95f - 0.75f * q)
        }
        b.pintar(p, intArrayOf(cs[1], cs[2], cs[2], cs[3], cs[4], Paleta.BRANCO), volume = 0.16f)
        for (yy in floor(y - r).toInt()..ceil(y + r).toInt()) for (xx in floor(x - r).toInt()..ceil(x + r).toInt()) {
            val dx = xx + 0.5f - x
            val dy = yy + 0.5f - y
            val beira = 1f + 0.09f * sin(atan2(dy, dx) * 5f + 1f) + 0.05f * sin(atan2(dy, dx) * 9f)
            val d = sqrt(dx * dx + dy * dy) / (r * 0.86f * beira)
            if (d > 1f) continue
            // A frente, no sentido da queda, está em brasa; as costas são rocha.
            val frente = (dx * ux + dy * uy) / r
            val nervo = abs(sin(dx * 0.42f + sin(dy * 0.35f) * 2f) + cos(dy * 0.5f + dx * 0.16f))
            val cor = when {
                d > 0.9f -> if (frente > 0.2f) cs[4] else cs[2]
                nervo < 0.24f -> if (frente > 0f) cs[4] else cs[3]
                frente > 0.55f -> cs[2]
                dx + dy < -r * 0.45f -> PEDRA
                else -> PEDRA_FUNDA
            }
            p.ponto(xx, yy, cor)
        }
    }

    // ---- A arma gigante ------------------------------------------------------------------------------------

    private val espectros = HashMap<Pair<Any, Int>, Sprite>()

    /** Um desenho do jogo três vezes maior e feito de luz, nas cinco cores da ult. [de] é quem o identifica na memória. */
    fun espectroDe(de: Any, s: Sprite, cs: IntArray, serve: (Int, Int) -> Boolean = { _, _ -> true }): Sprite = espectros.getOrPut(de to cs.contentHashCode()) {
        if (espectros.size > 9) espectros.clear()
        val limpo = Sprite(s.largura, s.altura, IntArray(s.pixels.size) { i -> if (serve(i % s.largura, i / s.largura)) s.pixels[i] else 0 })
        deLuz(Ampliacao.tresVezes(limpo), cs)
    }

    private fun deLuz(s: Sprite, cs: IntArray): Sprite {
        val m = 2
        val w = s.largura + 2 * m
        val h = s.altura + 2 * m
        fun em(x: Int, y: Int): Int = if (x < m || y < m || x >= m + s.largura || y >= m + s.altura) 0 else s.pixels[(y - m) * s.largura + x - m]
        fun claro(c: Int): Float = (299 * Cor.vermelho(c) + 587 * Cor.verde(c) + 114 * Cor.azul(c)) / 255000f
        // Do mais escuro ao mais claro desta peça: uma lâmina toda branca, ou um cabo todo negro, também mostra o volume.
        val tons = s.pixels.filter { it ushr 24 != 0 }.map { claro(it) }.sorted()
        val escuro = if (tons.isEmpty()) 0f else tons[tons.size / 20]
        val vao = if (tons.isEmpty()) 1f else max(0.12f, tons[tons.size - 1 - tons.size / 20] - escuro)
        return Sprite(w, h, IntArray(w * h) { i ->
            val x = i % w
            val y = i / w
            val c = em(x, y)
            if (c ushr 24 == 0) {
                var perto = 9
                for (dy in -1..1) for (dx in -1..1) if (em(x + dx, y + dy) ushr 24 != 0) perto = 1
                if (perto == 1) cs[4] else 0
            } else {
                val luz = ((claro(c) - escuro) / vao).coerceIn(0f, 1f)
                val forte = max(Cor.vermelho(c), max(Cor.verde(c), Cor.azul(c))) - min(Cor.vermelho(c), min(Cor.verde(c), Cor.azul(c)))
                // A cor da ult manda, mas o aço, a madeira, o ouro e a gema ainda se distinguem.
                Cor.comAlfa(Cor.misturar(tomDasCinco(cs, 0.2f + luz * 0.7f + (if (forte > 120) 0.08f else 0f)), Cor.misturar(c or OPACO, Paleta.BRANCO, 0.12f), 0.42f), 244)
            }
        })
    }

    /** Se a célula da peça ([sx], [sy]) é do escudo, nas armas que têm um (ele fica à esquerda do cabo, na altura da mão). */
    private fun doEscudo(arma: Arma, sx: Int, sy: Int): Boolean = arma.tipo == TipoDeArma.MARTELO && sx + arma.peca.x <= 11 && sy + arma.peca.y >= 14

    /** A arma do herói, enorme e feita de luz: o desenho do inventário três vezes maior (sem o escudo, que é outra peça). */
    fun espectro(arma: Arma, cs: IntArray): Sprite = espectroDe(arma, arma.peca.sprite, cs) { x, y -> !doEscudo(arma, x, y) }

    /** O escudo gigante das armas que têm um, com o meio dele em ([x], [y]). */
    fun escudo(p: Pincel, arma: Arma, cs: IntArray, x: Float, y: Float, escala: Float = 1f, angulo: Float = 0f, alfa: Float = 1f, cor: ((Int) -> Int)? = null) {
        if (escala < 0.05f || alfa <= 0.02f) return
        val s = espectroDe("escudo" to arma, arma.peca.sprite, cs) { sx, sy -> doEscudo(arma, sx, sy) }
        p.peca(s, (5.5f - arma.peca.x) * 3f + 2f, (24f - arma.peca.y) * 3f + 2f, x, y, angulo, escala, escala, false, alfa, cor)
    }

    /**
     * Desenha a arma gigante com a mão dela em ([x], [y]), girada [angulo] radianos (0: em pé, a ponta para cima; no
     * sentido do relógio) e [escala] vezes o espectro.
     */
    fun arma(p: Pincel, arma: Arma, cs: IntArray, x: Float, y: Float, angulo: Float, escala: Float = 1f, espelhar: Boolean = false, alfa: Float = 1f, cor: ((Int) -> Int)? = null) {
        if (escala < 0.05f || alfa <= 0.02f) return
        esculpida(arma)?.let {
            p.peca(it.pintado(cs, Tinta.ESPIRITO), it.ex, it.ey, x, y, angulo, escala, escala, espelhar, alfa, cor)
            return
        }
        val s = espectro(arma, cs)
        // A mão segura em (12,5; 29,5) na grade do herói grande.
        p.peca(s, (MAO_X - arma.peca.x) * 3f + 2f, (MAO_Y - arma.peca.y) * 3f + 2f, x, y, angulo, escala, escala, espelhar, alfa, cor)
    }

    /** As armas miúdas demais para aumentar, que têm um desenho grande só delas (com a mão no mesmo lugar). */
    private fun esculpida(arma: Arma): Molde? = if (arma == Arma.MACHADO_BARBADO) Criaturas.MACHADO else null

    /** A arma gigante girando em volta do próprio meio, em ([x], [y]): a que foi arremessada. */
    fun armaSolta(p: Pincel, arma: Arma, cs: IntArray, x: Float, y: Float, angulo: Float, escala: Float = 1f, alfa: Float = 1f) {
        if (escala < 0.05f || alfa <= 0.02f) return
        val s = espectro(arma, cs)
        p.peca(s, s.largura / 2f, s.altura / 2f, x, y, angulo, escala, escala, false, alfa)
    }

    /** Quantos pixels do mundo vão da mão à ponta de cima do espectro. */
    fun alcance(arma: Arma): Float = (MAO_Y - arma.peca.y) * 3f

    /** Quantos vão da mão à ponta de baixo: o cabo comprido das lanças e dos cajados. */
    fun cabo(arma: Arma): Float = (arma.peca.sprite.altura + arma.peca.y - MAO_Y) * 3f

    /** Um traço reto de grossura [g0] a [g1] px, de pontas redondas. */
    fun Pincel.traco(x0: Float, y0: Float, x1: Float, y1: Float, g0: Float, g1: Float, cor: Int) {
        val dx = x1 - x0
        val dy = y1 - y0
        val d2 = dx * dx + dy * dy
        val folga = max(g0, g1) / 2f
        for (yy in floor(min(y0, y1) - folga).toInt()..ceil(max(y0, y1) + folga).toInt()) {
            for (xx in floor(min(x0, x1) - folga).toInt()..ceil(max(x0, x1) + folga).toInt()) {
                val qx = xx + 0.5f - x0
                val qy = yy + 0.5f - y0
                val k = if (d2 < 0.001f) 0f else ((qx * dx + qy * dy) / d2).coerceIn(0f, 1f)
                val ox = qx - dx * k
                val oy = qy - dy * k
                val r = max(0.55f, (g0 + (g1 - g0) * k) / 2f)
                if (ox * ox + oy * oy <= r * r) ponto(xx, yy, cor)
            }
        }
    }

    /** Segundos de uma explosão, do clarão à última fumaça. */
    const val EXPLODE = 1.05f

    private const val OPACO = 0xFF shl 24

    /** Raio a partir do qual um sol já não precisa clarear o próprio disco. */
    private const val GRANDE = 16f
    private const val MAO_X = 12.5f
    private const val MAO_Y = 29.5f

    /** A fumaça, do contorno ao lado que pega a luz. */
    private val FUMO = intArrayOf(Cor.rgb(0x16121C), Cor.rgb(0x2A2430), Cor.rgb(0x413A48), Cor.rgb(0x5D5564), Cor.rgb(0x7E7686), Cor.rgb(0xA69EAC))
    val PEDRA_FUNDA = Cor.rgb(0x1C1820)
    val PEDRA = Cor.rgb(0x4A4450)
    val PEDRA_CLARA = Cor.rgb(0x8A8490)

    /** A poeira da terra, do contorno à luz. */
    val TERRA = intArrayOf(Cor.rgb(0x4A3422), Cor.rgb(0x7A5A3A), Cor.rgb(0xA8845A), Cor.rgb(0xCCAE80), Cor.rgb(0xE8D4AA))

    /** A mesma terra no ar, mais clara e sem contorno escuro. */
    val POEIRA = intArrayOf(Cor.rgb(0x6A5238), Cor.rgb(0x86694A), Cor.rgb(0xA58862), Cor.rgb(0xC2A67E), Cor.rgb(0xDAC6A2))
    val TEMPESTADE = intArrayOf(Cor.rgb(0x0E0C1A), Cor.rgb(0x221E38), Cor.rgb(0x3A3456), Cor.rgb(0x585078), Cor.rgb(0x8078A0))

    private val LADOS = listOf(-1f to 0f, 1f to 0f, 0f to -1f)
    private val CRATERAS = arrayOf(
        floatArrayOf(-0.35f, -0.25f, 0.2f), floatArrayOf(0.25f, 0.3f, 0.26f), floatArrayOf(0.12f, -0.52f, 0.12f), floatArrayOf(-0.45f, 0.38f, 0.13f),
        floatArrayOf(0.58f, -0.15f, 0.12f), floatArrayOf(-0.05f, 0.7f, 0.1f),
    )
}
