package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Uma linha feita de pontos "x,y" separados por espaço. Os pontos viram uma curva macia; os marcados com '*' são
 * quinas. [fechado]: a linha volta ao começo (o contorno de uma forma).
 */
internal class Contorno(desenho: String, val fechado: Boolean = true) {
    val xs: FloatArray
    val ys: FloatArray

    init {
        val partes = desenho.trim().split(' ', '\n').filter { it.isNotBlank() }
        val n = partes.size
        val px = FloatArray(n)
        val py = FloatArray(n)
        val quina = BooleanArray(n)
        for ((i, s) in partes.withIndex()) {
            quina[i] = s.endsWith('*')
            val (x, y) = s.trimEnd('*').split(',')
            px[i] = x.toFloat()
            py[i] = y.toFloat()
        }
        val sx = ArrayList<Float>()
        val sy = ArrayList<Float>()
        val trechos = if (fechado) n else n - 1
        for (i in 0 until trechos) {
            val j = (i + 1) % n
            val a = if (fechado) (i + n - 1) % n else max(0, i - 1)
            val b = if (fechado) (j + 1) % n else min(n - 1, j + 1)
            val dx = px[j] - px[i]
            val dy = py[j] - py[i]
            // A saída de cada ponto: numa quina, reta para o outro; nos demais, a média dos dois lados.
            val t0x = if (quina[i]) dx else (px[j] - px[a]) * 0.5f
            val t0y = if (quina[i]) dy else (py[j] - py[a]) * 0.5f
            val t1x = if (quina[j]) dx else (px[b] - px[i]) * 0.5f
            val t1y = if (quina[j]) dy else (py[b] - py[i]) * 0.5f
            val passos = if (quina[i] && quina[j]) 1 else 6
            for (k in 0 until passos) {
                val t = k / passos.toFloat()
                val t2 = t * t
                val t3 = t2 * t
                val h1 = 2f * t3 - 3f * t2 + 1f
                val h2 = t3 - 2f * t2 + t
                val h3 = -2f * t3 + 3f * t2
                val h4 = t3 - t2
                sx += h1 * px[i] + h2 * t0x + h3 * px[j] + h4 * t1x
                sy += h1 * py[i] + h2 * t0y + h3 * py[j] + h4 * t1y
            }
        }
        if (!fechado) {
            sx += px[n - 1]
            sy += py[n - 1]
        }
        xs = sx.toFloatArray()
        ys = sy.toFloatArray()
    }
}

/** De que é feito cada pixel de um [Molde]. */
internal object Materia {
    const val CORPO = 0

    /** Acende sempre no tom mais claro. */
    const val OLHO = 1

    /** Osso, dente, garra: clara, com a sombra na cor. */
    const val DENTE = 2

    /** O fundo da boca: escuro. */
    const val FUNDO = 3

    /** Um veio aceso no corpo. */
    const val VEIO = 4
}

/** O jeito de pintar um [Molde]. */
internal enum class Tinta {
    /** Feito de luz: o corpo é translúcido e a beira é acesa. */
    ESPIRITO,

    /** De matéria: opaco, com o contorno escuro. */
    SOLIDO,
}

/**
 * Uma peça grande esculpida: guarda o volume (o tom de cada pixel) e a matéria, sem cor nenhuma. Quem desenha escolhe as
 * cinco cores (do escuro ao claro) e a [Tinta]; a peça pintada fica guardada. ([ex], [ey]) é o eixo: por ele a peça é
 * posta e em volta dele ela gira.
 */
internal class Molde(
    val largura: Int,
    val altura: Int,
    private val tom: FloatArray,
    private val materia: IntArray,
    val ex: Float,
    val ey: Float,
) {
    /** Quantos pixels faltam de cada ponto até a beira da figura (1 é a própria beira). */
    private val beira: IntArray by lazy {
        val d = IntArray(largura * altura) { if (tom[it] < 0f) 0 else 99 }
        for (y in 0 until altura) for (x in 0 until largura) {
            val i = y * largura + x
            if (d[i] == 0) continue
            val cima = if (y > 0) d[i - largura] else 0
            val esq = if (x > 0) d[i - 1] else 0
            d[i] = min(d[i], min(cima, esq) + 1)
        }
        for (y in altura - 1 downTo 0) for (x in largura - 1 downTo 0) {
            val i = y * largura + x
            if (d[i] == 0) continue
            val baixo = if (y < altura - 1) d[i + largura] else 0
            val dir = if (x < largura - 1) d[i + 1] else 0
            d[i] = min(d[i], min(baixo, dir) + 1)
        }
        d
    }

    private class Pronta(val cores: IntArray, val tinta: Tinta, val sprite: Sprite)

    private val prontas = ArrayList<Pronta>()

    fun pintado(cores: IntArray, tinta: Tinta): Sprite {
        prontas.firstOrNull { it.tinta == tinta && it.cores.contentEquals(cores) }?.let { return it.sprite }
        val s = Sprite(largura, altura, IntArray(largura * altura) { if (tom[it] < 0f) 0 else cor(it, cores, tinta) })
        if (prontas.size >= 6) prontas.removeAt(0)
        prontas += Pronta(cores, tinta, s)
        return s
    }

    private fun cor(i: Int, cs: IntArray, tinta: Tinta): Int {
        val v = tom[i]
        val b = beira[i]
        when (materia[i]) {
            Materia.OLHO -> return Cor.misturar(cs[4], Paleta.BRANCO, 0.7f)
            Materia.DENTE -> return Cor.misturar(cs[3], Cor.misturar(cs[4], Paleta.BRANCO, 0.7f), (0.25f + v).coerceIn(0f, 1f))
            Materia.FUNDO -> return if (tinta == Tinta.SOLIDO) Cor.misturar(cs[0], Paleta.PRETO, 0.5f) else Cor.comAlfa(Cor.misturar(cs[0], Paleta.PRETO, 0.3f), 235)
            Materia.VEIO -> return Cor.misturar(cs[3], cs[4], (v * 1.3f).coerceIn(0f, 1f))
        }
        if (tinta == Tinta.SOLIDO) return if (b <= 1) Cor.misturar(cs[0], Paleta.PRETO, 0.35f) else tomDasCinco(cs, 0.16f + v * 0.8f)
        val base = tomDasCinco(cs, 0.1f + v * 0.72f)
        return when {
            b <= 1 -> cs[4]
            b == 2 -> Cor.comAlfa(Cor.misturar(base, cs[4], 0.45f), 245)
            b == 3 -> Cor.comAlfa(Cor.misturar(base, cs[3], 0.3f), 232)
            else -> Cor.comAlfa(base, 214)
        }
    }
}

/** O tom de [cs] (cinco cores, do escuro ao claro) para [v] de 0 a 1, em degraus finos. */
internal fun tomDasCinco(cs: IntArray, v: Float): Int {
    val f = v.coerceIn(0f, 1f) * (cs.size - 1)
    val i = f.toInt().coerceAtMost(cs.size - 2)
    return Cor.misturar(cs[i], cs[i + 1], ((f - i) * 4f + 0.5f).toInt() / 4f)
}

/**
 * Põe o molde [m] com o eixo em ([x], [y]), girado [angulo] radianos (no sentido do relógio) e com [escala]. Os moldes
 * olham para a direita; [espelhar] vira para a esquerda.
 */
internal fun Pincel.molde(
    m: Molde, cs: IntArray, x: Float, y: Float,
    angulo: Float = 0f, escala: Float = 1f, espelhar: Boolean = false, alfa: Float = 1f, tinta: Tinta = Tinta.ESPIRITO,
) {
    if (alfa <= 0.01f || escala <= 0.02f) return
    val s = m.pintado(cs, tinta)
    peca(s, m.ex, m.ey, x, y, angulo, escala, escala, espelhar, alfa)
}

/** O mesmo, para um [s] qualquer, com o eixo em ([ex], [ey]) dele e a largura e a altura esticadas em separado. */
internal fun Pincel.peca(
    s: Sprite, ex: Float, ey: Float, x: Float, y: Float,
    angulo: Float, escalaX: Float, escalaY: Float, espelhar: Boolean, alfa: Float, cor: ((Int) -> Int)? = null,
) {
    val c = cos(angulo)
    val n = sin(angulo)
    // Os quatro cantos dizem o quanto da tela ela ocupa.
    var x0 = Float.MAX_VALUE
    var x1 = -Float.MAX_VALUE
    var y0 = Float.MAX_VALUE
    var y1 = -Float.MAX_VALUE
    for (k in 0..3) {
        val u = ((if (k and 1 == 0) 0f else s.largura.toFloat()) - ex) * escalaX * (if (espelhar) -1f else 1f)
        val v = ((if (k and 2 == 0) 0f else s.altura.toFloat()) - ey) * escalaY
        val px = x + u * c - v * n
        val py = y + u * n + v * c
        x0 = min(x0, px)
        x1 = max(x1, px)
        y0 = min(y0, py)
        y1 = max(y1, py)
    }
    val lado = if (espelhar) -1f else 1f
    val a = (alfa * 256f).toInt().coerceIn(0, 256)
    for (yy in floor(y0).toInt()..ceil(y1).toInt()) for (xx in floor(x0).toInt()..ceil(x1).toInt()) {
        val dx = xx + 0.5f - x
        val dy = yy + 0.5f - y
        val u = (dx * c + dy * n) * lado / escalaX + ex
        val v = (-dx * n + dy * c) / escalaY + ey
        if (u < 0f || v < 0f) continue
        val sx = u.toInt()
        val sy = v.toInt()
        if (sx >= s.largura || sy >= s.altura) continue
        var pixel = s.pixels[sy * s.largura + sx]
        if (pixel ushr 24 == 0) continue
        if (cor != null) pixel = cor(pixel)
        ponto(xx, yy, if (a >= 256) pixel else Cor.comAlfa(pixel, (pixel ushr 24) * a shr 8))
    }
}

/**
 * Esculpe um [Molde]: cada volume é um [Contorno] cheio, arredondado nas beiras e iluminado do alto, à esquerda. As
 * medidas são as do desenho; [e] amplia tudo sem perder a definição (o traço é refeito no tamanho novo).
 */
internal class Escultor(largura: Int, altura: Int, private val e: Float = 1f) {
    private val w = ceil(largura * e).toInt()
    private val h = ceil(altura * e).toInt()
    private val tom = FloatArray(w * h) { -1f }
    private val materia = IntArray(w * h)

    /**
     * Um volume. [base] é o tom dele no meio (0 a 1), [relevo] até onde a beira arredonda, [forca] o quanto a luz muda o
     * tom e [vinco] o escuro da beira, que separa ele do que está atrás.
     */
    fun massa(c: Contorno, base: Float = 0.5f, relevo: Float = 7f, forca: Float = 0.4f, vinco: Float = 0.3f, materia: Int = Materia.CORPO) {
        val n = c.xs.size
        val px = FloatArray(n) { c.xs[it] * e }
        val py = FloatArray(n) { c.ys[it] * e }
        val r = max(1f, relevo * e)
        for (y in floor(py.min()).toInt().coerceAtLeast(0)..min(h - 1, ceil(py.max()).toInt())) {
            for (x in floor(px.min()).toInt().coerceAtLeast(0)..min(w - 1, ceil(px.max()).toInt())) {
                val qx = x + 0.5f
                val qy = y + 0.5f
                var dentro = false
                var perto = Float.MAX_VALUE
                var bx = 0f
                var by = 0f
                for (i in 0 until n) {
                    val j = if (i == n - 1) 0 else i + 1
                    val ax = px[i]
                    val ay = py[i]
                    val dx = px[j] - ax
                    val dy = py[j] - ay
                    if ((ay <= qy) != (py[j] <= qy) && qx < ax + (qy - ay) / dy * dx) dentro = !dentro
                    val t = (((qx - ax) * dx + (qy - ay) * dy) / max(0.0001f, dx * dx + dy * dy)).coerceIn(0f, 1f)
                    val ox = ax + dx * t - qx
                    val oy = ay + dy * t - qy
                    val d2 = ox * ox + oy * oy
                    if (d2 < perto) {
                        perto = d2
                        bx = ox
                        by = oy
                    }
                }
                if (!dentro) continue
                val d = max(0.01f, sqrt(perto))
                val k = max(0f, 1f - d / r)
                val luz = -(bx * 0.55f + by * 0.83f) / d
                por(x, y, base + forca * luz * k - (if (d < 1f) vinco else 0f), materia)
            }
        }
    }

    /** Um risco no corpo, que escurece (ou, com [tom] positivo, clareia) o que está embaixo. */
    fun risco(desenho: String, grosso: Float = 1f, tom: Float = -0.25f) {
        val c = Contorno(desenho, fechado = false)
        noTraco(c.xs, c.ys, grosso / 2f * e, grosso / 2f * e) { x, y, _, _, _ ->
            val i = y * w + x
            if (this.tom[i] >= 0f) this.tom[i] = (this.tom[i] + tom).coerceIn(0f, 1f)
        }
    }

    /** Um veio aceso no corpo. */
    fun veio(desenho: String, grosso: Float = 1f) {
        val c = Contorno(desenho, fechado = false)
        noTraco(c.xs, c.ys, grosso / 2f * e, grosso / 2f * e) { x, y, _, _, _ ->
            val i = y * w + x
            if (tom[i] >= 0f) {
                tom[i] = 0.8f
                materia[i] = Materia.VEIO
            }
        }
    }

    /**
     * Um membro, um chifre ou uma garra ao longo da curva [desenho]: [g0] de grossura no começo e [g1] no fim. [aneis]
     * marca as estrias dos chifres.
     */
    fun haste(
        desenho: String, g0: Float, g1: Float = 0f, base: Float = 0.5f, forca: Float = 0.4f, vinco: Float = 0.3f, aneis: Int = 0, materia: Int = Materia.CORPO,
    ) {
        val c = Contorno(desenho, fechado = false)
        noTraco(c.xs, c.ys, g0 / 2f * e, g1 / 2f * e) { x, y, f, lado, raio ->
            var v = base + forca * lado
            if (aneis > 0 && (f * aneis) % 1f < 0.28f) v -= 0.16f
            if (raio < 1f && raio > 0f) v -= vinco
            por(x, y, v, materia)
        }
    }

    /** Uma bola achatada. */
    fun bola(cx: Float, cy: Float, rx: Float, ry: Float, base: Float = 0.45f, forca: Float = 0.45f, materia: Int = Materia.CORPO) {
        for (y in floor((cy - ry) * e).toInt()..ceil((cy + ry) * e).toInt()) for (x in floor((cx - rx) * e).toInt()..ceil((cx + rx) * e).toInt()) {
            val nx = ((x + 0.5f) / e - cx) / rx
            val ny = ((y + 0.5f) / e - cy) / ry
            if (nx * nx + ny * ny <= 1f) por(x, y, base - forca * (nx * 0.55f + ny * 0.83f), materia)
        }
    }

    fun olho(desenho: String) = massa(Contorno(desenho), 1f, 1f, 0f, 0f, Materia.OLHO)

    /** Os dentes: um triângulo para cada "x,y,largura,comprimento" (comprimento negativo aponta para cima). */
    fun dentes(desenho: String) {
        for (d in desenho.trim().split(' ').filter { it.isNotBlank() }) {
            val (x, y, l, c) = d.split(',').map { it.toFloat() }
            massa(Contorno("${x - l / 2},$y* ${x + l / 2},$y* ${x - l * 0.1f},${y + c}*"), 0.6f, 3f, 0.3f, 0f, Materia.DENTE)
        }
    }

    private fun por(x: Int, y: Int, v: Float, m: Int) {
        if (x !in 0 until w || y !in 0 until h) return
        tom[y * w + x] = v.coerceIn(0f, 1f)
        materia[y * w + x] = m
    }

    /** Chama [fazer] em cada pixel a menos do raio (de [r0] a [r1]) da linha: a fração do caminho, a luz do lado e o quanto falta até a beira. */
    private inline fun noTraco(xs: FloatArray, ys: FloatArray, r0: Float, r1: Float, fazer: (x: Int, y: Int, f: Float, lado: Float, falta: Float) -> Unit) {
        val n = xs.size
        val soma = FloatArray(n)
        for (i in 1 until n) {
            val dx = (xs[i] - xs[i - 1]) * e
            val dy = (ys[i] - ys[i - 1]) * e
            soma[i] = soma[i - 1] + sqrt(dx * dx + dy * dy)
        }
        val total = max(0.01f, soma[n - 1])
        val folga = max(r0, r1) + 1f
        val x0 = floor(xs.min() * e - folga).toInt().coerceAtLeast(0)
        val x1 = ceil(xs.max() * e + folga).toInt().coerceAtMost(w - 1)
        val y0 = floor(ys.min() * e - folga).toInt().coerceAtLeast(0)
        val y1 = ceil(ys.max() * e + folga).toInt().coerceAtMost(h - 1)
        for (y in y0..y1) for (x in x0..x1) {
            val qx = x + 0.5f
            val qy = y + 0.5f
            var melhor = -Float.MAX_VALUE
            var f = 0f
            var lx = 0f
            var ly = 0f
            var raio = 0f
            for (i in 0 until n - 1) {
                val ax = xs[i] * e
                val ay = ys[i] * e
                val dx = xs[i + 1] * e - ax
                val dy = ys[i + 1] * e - ay
                val t = (((qx - ax) * dx + (qy - ay) * dy) / max(0.0001f, dx * dx + dy * dy)).coerceIn(0f, 1f)
                val ox = qx - ax - dx * t
                val oy = qy - ay - dy * t
                val k = (soma[i] + (soma[i + 1] - soma[i]) * t) / total
                val r = max(0.5f, r0 + (r1 - r0) * k)
                val sobra = r - sqrt(ox * ox + oy * oy)
                if (sobra > melhor) {
                    melhor = sobra
                    f = k
                    lx = ox / r
                    ly = oy / r
                    raio = r
                }
            }
            if (melhor < 0f || raio <= 0f) continue
            fazer(x, y, f, -(lx * 0.55f + ly * 0.83f), melhor)
        }
    }

    /** A peça pronta, com o eixo em ([x], [y]) do desenho. */
    fun molde(x: Float, y: Float) = Molde(w, h, tom, materia, x * e, y * e)

    companion object {
        /** Uma beirada de pontas (o pelo eriçado, as chamas da crina) ao longo da linha [desenho]: pontas de [alto] px, tombadas [tomba] px. */
        fun crina(desenho: String, quantas: Int, alto: Float, tomba: Float, funda: Float = 3f): Contorno {
            val c = Contorno(desenho, fechado = false)
            val n = c.xs.size - 1
            fun em(f: Float): Pair<Float, Float> {
                val k = (f * n).coerceIn(0f, n.toFloat())
                val i = min(n - 1, k.toInt())
                return (c.xs[i] + (c.xs[i + 1] - c.xs[i]) * (k - i)) to (c.ys[i] + (c.ys[i + 1] - c.ys[i]) * (k - i))
            }
            val s = StringBuilder()
            for (i in 0 until quantas) {
                val (ax, ay) = em(i / quantas.toFloat())
                val (bx, by) = em((i + 0.5f) / quantas)
                val dx = bx - ax
                val dy = by - ay
                val d = max(0.01f, sqrt(dx * dx + dy * dy))
                // Para fora: à esquerda de quem anda na linha.
                val fora = alto * (0.75f + 0.25f * abs(((i * 7) % 5) / 2f - 1f))
                s.append("${ax},${ay}* ")
                s.append("${bx + dy / d * fora + tomba},${by - dx / d * fora}* ")
            }
            val (fx, fy) = em(1f)
            s.append("$fx,$fy* ")
            for (i in quantas downTo 0) {
                val (ax, ay) = em(i / quantas.toFloat())
                s.append("$ax,${ay + funda}* ")
            }
            return Contorno(s.toString())
        }
    }
}
