package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Tinta
import io.github.filipe00x.rpg.arte.molde
import io.github.filipe00x.rpg.arte.peca
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Os colossos das ults: o que as armas chamam e que não é explosão nem criatura. O olho no céu, a muralha de água, o
 * redemoinho, o tornado, os tentáculos, as correntes, a lótus, as asas, o buraco negro, as flores carnívoras.
 *
 * Como em [Gigantes]: tons chapados, pixels inteiros, e tudo só depende do tempo que recebe. ([x], [y]) é o pé no chão ou
 * o meio, em pixels do mapa.
 */
internal object Colossos {
    private const val ACH = Gigantes.ACH

    // ---- Fogo e luz ----------------------------------------------------------------------------------------

    /** Uma labareda larga: línguas que sobem de [base], [meia] px para cada lado, até [alto] px. */
    fun chamas(p: Pincel, x: Float, base: Float, meia: Float, alto: Float, t: Float, cs: IntArray, semente: Int = 1) {
        if (meia < 1f || alto < 2f) return
        val pe = base.roundToInt()
        for (xx in (x - meia).roundToInt()..(x + meia).roundToInt()) {
            val d = (xx + 0.5f - x) / meia
            if (d * d >= 1f) continue
            // As línguas: duas ondas de dentes que andam em sentidos contrários.
            val a = xx * 0.17f + t * 9f + semente
            val b = xx * 0.29f - t * 13f + semente * 2f
            val lingua = 0.42f + 0.36f * (1f - abs(sin(a))) + 0.22f * (1f - abs(sin(b)))
            val h = alto * (1f - d * d).pow(0.55f) * lingua
            // O pé acompanha o chão, que é redondo: mais embaixo no meio, mais em cima nas pontas.
            val chao = pe + ((sqrt(1f - d * d) - 1f) * meia * 0.3f).roundToInt()
            for (j in 0..h.toInt()) {
                val q = j / h
                p.ponto(xx, chao - j, if (q > 0.9f) cs[1] else if (q > 0.66f) cs[2] else if (q > 0.36f) cs[3] else cs[4])
            }
        }
    }

    /** Os fachos que giram atrás de alguma coisa que brilha: [n] triângulos de luz de [r0] a [r1] px. */
    fun fachos(p: Pincel, x: Float, y: Float, r0: Float, r1: Float, n: Int, t: Float, cor: Int, achatado: Float = 1f, meia: Float = 0.3f) {
        if (r1 <= r0) return
        val alfa = cor ushr 24
        for (i in 0 until n) {
            // Cada facho tem a largura e o comprimento dele, e a ponta se apaga em três degraus.
            val a = t + (i + 0.55f * (Cinema.sorte(i, n) - 0.5f)) * Cinema.VOLTA / n
            val m = Cinema.VOLTA / n * meia * (0.4f + 1.05f * Cinema.sorte(i, n + 1))
            val r = r0 + (r1 - r0) * (0.58f + 0.42f * Cinema.sorte(i, n + 2))
            for ((de, ate, f) in DEGRAUS) {
                val d0 = r0 + (r - r0) * de
                val d1 = r0 + (r - r0) * ate
                val m0 = m * (0.3f + 0.7f * de)
                val m1 = m * (0.3f + 0.7f * ate)
                p.poligono(
                    listOf(
                        (x + cos(a - m0) * d0) to (y + sin(a - m0) * d0 * achatado), (x + cos(a - m1) * d1) to (y + sin(a - m1) * d1 * achatado),
                        (x + cos(a + m1) * d1) to (y + sin(a + m1) * d1 * achatado), (x + cos(a + m0) * d0) to (y + sin(a + m0) * d0 * achatado),
                    ),
                ) { _, _ -> Cor.comAlfa(cor, (alfa * f).toInt()) }
            }
        }
    }

    /** Uma redoma de luz sobre ([x], [y]): a beira acesa, o miolo quase transparente e o brilho que corre. */
    fun redoma(p: Pincel, x: Float, y: Float, rx: Float, ry: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (rx < 3f || alfa <= 0.02f) return
        for (yy in floor(y - ry).toInt()..ceil(y + rx * 0.32f).toInt()) for (xx in floor(x - rx).toInt()..ceil(x + rx).toInt()) {
            val dx = (xx + 0.5f - x) / rx
            val v = yy + 0.5f - y
            val dy = if (v < 0f) v / ry else v / (rx * 0.32f)
            val d = sqrt(dx * dx + dy * dy)
            if (d > 1f) continue
            val fio = abs((dx * 0.8f + v / ry) - (((t * 0.9f) % 2.4f) - 1.2f)) < 0.05f
            val a = if (d > 0.95f) 255 else if (d > 0.88f) 150 else if (fio) 120 else if (d > 0.7f) 46 else 24
            p.ponto(xx, yy, Cor.comAlfa(if (d > 0.95f || fio) cs[4] else cs[3], (a * alfa).toInt()))
        }
    }

    /** Uma meia-lua de [r] px voando para o [angulo] da tela. */
    fun meiaLua(p: Pincel, x: Float, y: Float, angulo: Float, r: Float, cs: IntArray, alfa: Float = 1f) {
        if (r < 1.5f || alfa <= 0.02f) return
        val c = cos(angulo)
        val s = sin(angulo)
        val a = (255 * alfa).toInt()
        for (yy in floor(y - r).toInt()..ceil(y + r).toInt()) for (xx in floor(x - r).toInt()..ceil(x + r).toInt()) {
            val dx = xx + 0.5f - x
            val dy = yy + 0.5f - y
            val u = dx * c + dy * s
            val v = -dx * s + dy * c
            val d = sqrt(u * u + v * v)
            if (d > r) continue
            val e = sqrt((u + r * 0.62f) * (u + r * 0.62f) + v * v)
            if (e < r * 0.98f) continue
            val q = (r - d) / r
            p.ponto(xx, yy, Cor.comAlfa(if (q < 0.1f) cs[4] else if (q < 0.3f) Paleta.BRANCO else if (q < 0.48f) cs[4] else cs[3], a))
        }
    }

    /** Uma flecha de luz com a ponta em ([x], [y]), voando para ([ux], [uy]) da tela. */
    fun flecha(p: Pincel, x: Float, y: Float, ux: Float, uy: Float, longo: Float, grosso: Float, cs: IntArray) {
        val tx = x - ux * longo
        val ty = y - uy * longo
        val cab = grosso * 3.2f
        p.traco(tx, ty, x - ux * cab, y - uy * cab, grosso + 2f, grosso + 2f, cs[2])
        p.traco(tx, ty, x - ux * cab, y - uy * cab, grosso, grosso, Paleta.BRANCO)
        // A pena, em três divisas.
        for (i in 0..2) {
            val bx = tx + ux * (i * grosso * 1.6f + 2f)
            val by = ty + uy * (i * grosso * 1.6f + 2f)
            val m = grosso * 1.9f
            for (l in -1..1 step 2) p.traco(bx, by, bx - ux * m - uy * m * l, by - uy * m + ux * m * l, grosso * 0.8f, 1f, cs[3])
        }
        val meia = grosso * 1.9f
        fun ponta(k: Float) = listOf(
            (x + ux * 1.5f * k) to (y + uy * 1.5f * k), (x - ux * cab * 1.25f - uy * meia * k) to (y - uy * cab * 1.25f + ux * meia * k),
            (x - ux * cab * 0.85f) to (y - uy * cab * 0.85f), (x - ux * cab * 1.25f + uy * meia * k) to (y - uy * cab * 1.25f - ux * meia * k),
        )
        p.poligono(ponta(1.5f)) { _, _ -> cs[2] }
        p.poligono(ponta(1f)) { _, _ -> cs[4] }
    }

    /** O retículo de caça em volta de um alvo: dois aros que giram ao contrário e as quatro hastes. */
    fun reticulo(p: Pincel, x: Float, y: Float, r: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (r < 4f || alfa <= 0.02f) return
        val a = (255 * alfa).toInt()
        val fora = r + 1.5f
        for (yy in floor(y - fora).toInt()..ceil(y + fora).toInt()) for (xx in floor(x - fora).toInt()..ceil(x + fora).toInt()) {
            val dx = xx + 0.5f - x
            val dy = yy + 0.5f - y
            val d = sqrt(dx * dx + dy * dy)
            val ang = atan2(dy, dx) / Cinema.VOLTA
            val cor = when {
                d > r - 1.5f && d <= fora -> if ((ang * 4f + t * 0.5f).mod(1f) < 0.72f) cs[4] else 0
                d > r * 0.72f - 1f && d <= r * 0.72f + 1f -> if ((ang * 6f - t * 0.9f).mod(1f) < 0.4f) cs[3] else 0
                else -> 0
            }
            if (cor != 0) p.ponto(xx, yy, Cor.comAlfa(cor, a))
        }
        for (k in 0..3) {
            val b = k * PI.toFloat() / 2f
            p.traco(x + cos(b) * r * 0.55f, y + sin(b) * r * 0.55f, x + cos(b) * r * 1.35f, y + sin(b) * r * 1.35f, 1.6f, 1.6f, Cor.comAlfa(Paleta.BRANCO, a))
        }
    }

    // ---- O olho --------------------------------------------------------------------------------------------

    /** Um olho gigante de [m] px para cada lado, [abre] de 0 a 1, que olha para ([dx], [dy]) (de -1 a 1). */
    fun olho(p: Pincel, x: Float, y: Float, m: Float, abre: Float, dx: Float, dy: Float, cs: IntArray, alfa: Float = 1f) {
        if (abre <= 0.03f || alfa <= 0.02f) return
        val alto = m * 0.56f * abre
        val a = (255 * alfa).toInt()
        val ix = x + dx * m * 0.28f
        val iy = y + dy * m * 0.14f
        val ri = m * 0.42f
        for (yy in floor(y - alto - 4f).toInt()..ceil(y + alto + 4f).toInt()) for (xx in floor(x - m - 5f).toInt()..ceil(x + m + 5f).toInt()) {
            val u = (xx + 0.5f - x) / m
            val v = yy + 0.5f - y
            val ate = if (abs(u) < 1f) alto * (1f - u * u).pow(0.85f) else 0f
            val fora = abs(v) - ate
            if (fora > 0f || abs(u) >= 1f) {
                // As pálpebras: um fio escuro e outro aceso, que passam dos cantos.
                val w = (xx + 0.5f - x) / (m + 5f)
                val linha = if (abs(w) < 1f) (alto + 3f) * (1f - w * w).pow(0.85f) else 0f
                if (abs(v) <= linha) p.ponto(xx, yy, Cor.comAlfa(if (linha - abs(v) < 1.6f) cs[3] else cs[0], a))
                continue
            }
            val ex = xx + 0.5f - ix
            val ey = yy + 0.5f - iy
            val d = sqrt(ex * ex + ey * ey)
            val raio = (atan2(ey, ex) * 9f).let { sin(it) }
            val cor = when {
                // A pupila em fenda, com o brilho.
                abs(ex) < ri * 0.24f * (1f - (ey / (ri * 0.95f)) * (ey / (ri * 0.95f))).coerceAtLeast(0f) -> Paleta.PRETO
                (ex + ri * 0.4f) * (ex + ri * 0.4f) + (ey + ri * 0.4f) * (ey + ri * 0.4f) < ri * ri * 0.03f -> Paleta.BRANCO
                d < ri * 0.5f -> cs[4]
                d < ri * 0.84f -> if (raio > 0.2f) cs[3] else cs[2]
                d < ri -> cs[1]
                -v > ate * 0.62f -> Cor.misturar(OLHO_BRANCO, cs[2], 0.5f)
                abs(sin(u * 23f + v * 0.35f)) < 0.09f && abs(u) > 0.5f -> cs[3]
                else -> OLHO_BRANCO
            }
            p.ponto(xx, yy, Cor.comAlfa(cor, a))
        }
    }

    // ---- Água e vento --------------------------------------------------------------------------------------

    /**
     * A onda gigante que corre para o [angulo] do chão, com o pé da frente em ([x], [y]): de lado ela se enrola, com as
     * garras de espuma; para o alto ou para baixo da tela, vem de frente. [escala] 1 dá uns 90 px de altura.
     */
    fun ondaGigante(p: Pincel, x: Float, y: Float, angulo: Float, escala: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (escala < 0.06f || alfa <= 0.02f) return
        val ux = cos(angulo)
        val uy = sin(angulo) * ACH
        val deLado = abs(ux) > 0.45f
        val m = if (deLado) Criaturas.ONDA else Criaturas.ONDA_DE_FRENTE
        val s = m.pintado(cs, Tinta.ESPIRITO)
        // Outra vem atrás dela, mais baixa; as duas incham e murcham fora do compasso.
        for (i in 1 downTo 0) {
            val incha = 1f + 0.05f * sin(t * 12f + i * 2f)
            val e = escala * (1f - 0.24f * i)
            val d = i * 30f * escala
            p.peca(s, m.ex, m.ey, x - ux * d, y - uy * d, if (deLado) uy * 0.22f * (if (ux < 0f) -1f else 1f) else 0f, e * (2f - incha), e * incha, ux < 0f, alfa * (1f - 0.35f * i))
        }
        // O que salta da crista.
        val alto = 84f * escala
        for (i in 0 until 18) {
            val k = (t * (1.6f + Cinema.sorte(i, 5)) + Cinema.sorte(i, 6)) % 1f
            val lado = (Cinema.sorte(i, 7) - 0.5f) * (if (deLado) 40f else 110f) * escala
            val gx = x + (if (deLado) ux * (-6f + 34f * k) * escala + lado else lado * (1f + 0.3f * k))
            val gy = y - alto * (0.92f + 0.4f * sin(k * PI.toFloat()) - 0.75f * k * k) + (if (deLado) 0f else uy * 20f * k)
            val r = (2.6f * (1f - k) + 0.7f) * min(1f, escala * 1.4f)
            p.traco(gx, gy, gx - ux * 2f, gy - 2f, r, r * 0.6f, Cor.comAlfa(if (i % 3 == 0) Paleta.BRANCO else cs[4], (255 * alfa).toInt()))
        }
    }

    /** O redemoinho no chão: braços de espuma que giram para dentro e o fundo escuro. */
    fun redemoinho(p: Pincel, x: Float, y: Float, raio: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (raio < 3f || alfa <= 0.02f) return
        val a = (244 * alfa).toInt()
        for (yy in floor(y - raio * ACH).toInt()..ceil(y + raio * ACH).toInt()) for (xx in floor(x - raio).toInt()..ceil(x + raio).toInt()) {
            val dx = xx + 0.5f - x
            val dy = (yy + 0.5f - y) / ACH
            val d = sqrt(dx * dx + dy * dy) / raio
            if (d > 1f) continue
            val braco = (atan2(dy, dx) / Cinema.VOLTA * 3f + ln(d + 0.06f) * 1.15f + t * 1.9f).mod(1f)
            val cor = when {
                d > 0.95f -> cs[4]
                d < 0.13f -> cs[0]
                braco < 0.12f -> if (d > 0.35f) Paleta.BRANCO else cs[4]
                braco < 0.3f -> cs[3]
                braco < 0.66f -> if (d < 0.36f) cs[1] else cs[2]
                else -> if (d < 0.5f) cs[0] else cs[1]
            }
            p.ponto(xx, yy, Cor.comAlfa(cor, a))
        }
    }

    /** O tornado em pé em ([x], [y]): estreito no chão, largo no alto, com as faixas que dão a volta. */
    fun tornado(p: Pincel, x: Float, y: Float, alto: Float, raio: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (alto < 4f || alfa <= 0.02f) return
        val a = (178 * alfa).toInt()
        val n = alto.toInt()
        for (j in n downTo 0) {
            val q = j / alto
            val r = raio * (0.2f + 0.8f * q.pow(0.75f)) * (1f + 0.07f * sin(q * 17f - t * 21f))
            val cx = x + sin(t * 3.1f + q * 3.2f) * raio * 0.22f * q
            val yy = (y - j).roundToInt()
            for (xx in (cx - r).roundToInt()..(cx + r).roundToInt()) {
                val u = ((xx + 0.5f - cx) / r).coerceIn(-0.999f, 0.999f)
                // A faixa dá a volta no funil: a coluna da tela vira um ângulo em volta dele.
                val volta = kotlin.math.asin(u) / PI.toFloat() + q * 4.2f - t * 3.4f - u * u * 0.18f
                val f = (volta * 2f).mod(1f)
                val cor = when {
                    abs(u) > 0.94f -> cs[1]
                    f < 0.16f -> cs[4]
                    f < 0.42f -> cs[3]
                    f < 0.76f -> cs[2]
                    else -> cs[1]
                }
                p.ponto(xx, yy, Cor.comAlfa(cor, a))
            }
        }
        // O que ele carrega.
        for (i in 0 until 16) {
            val q = ((t * 0.5f + Cinema.sorte(i, 3)) % 1f)
            val g = t * (7f + 3f * Cinema.sorte(i, 4)) + i
            val r = raio * (0.35f + 0.95f * q)
            val px = x + cos(g) * r
            val py = y - alto * q + sin(g) * r * 0.3f
            if (sin(g) > -0.2f) p.traco(px, py, px - sin(g) * 5f, py + cos(g) * 1.4f, 2f, 1f, if (i % 3 == 0) cs[4] else cs[1])
        }
    }

    /** Um tentáculo que sai do chão, balança e se enrola na ponta para o [lado]. */
    fun tentaculo(p: Pincel, x: Float, y: Float, alto: Float, grosso: Float, t: Float, k: Float, lado: Float, cs: IntArray) {
        if (k <= 0.03f) return
        val n = 13
        val xs = FloatArray(n + 1)
        val ys = FloatArray(n + 1)
        for (i in 0..n) {
            val q = i / n.toFloat()
            val enrola = max(0f, q - 0.55f) * 7f
            xs[i] = x + sin(q * 2.6f + t * 3.4f) * alto * 0.16f * q + lado * (alto * 0.2f * q + sin(enrola) * alto * 0.13f)
            ys[i] = y - alto * k * (q - max(0f, q - 0.6f) * 0.55f) + (1f - cos(enrola)) * alto * 0.06f
        }
        fun g(i: Int) = grosso * (1f - i / n.toFloat()).pow(0.65f) + 1.6f
        for (camada in 0..2) for (i in 0 until n) {
            val o = if (camada == 2) -lado * 0.22f else 0f
            val m = if (camada == 0) 2.4f else 0f
            val f = if (camada == 2) 0.36f else 1f
            p.traco(xs[i] + g(i) * o, ys[i], xs[i + 1] + g(i + 1) * o, ys[i + 1], g(i) * f + m, g(i + 1) * f + m, cs[if (camada == 0) 0 else if (camada == 1) 2 else 3])
        }
        for (i in 1 until n) p.circuloCheio((xs[i] + lado * g(i) * 0.3f).roundToInt(), ys[i].roundToInt(), if (g(i) > 5f) 1 else 0, cs[4])
    }

    /** A neve (ou a areia, ou as folhas) que atravessa a vista inteira de um lado ao outro. */
    fun ventania(p: Pincel, v: VistaDaUlt, t: Float, k: Float, cs: IntArray, quantas: Int = 70, cai: Float = 0.45f) {
        if (k <= 0.02f) return
        for (i in 0 until (quantas * k).toInt()) {
            val corre = 230f + 240f * Cinema.sorte(i, 81)
            val x = v.x0 + (Cinema.sorte(i, 82) * (v.largura + 40f) - t * corre).mod(v.largura + 40f) - 20f
            val y = v.y0 + (Cinema.sorte(i, 83) * v.altura + t * corre * cai).mod(v.altura)
            val longo = 4f + 9f * Cinema.sorte(i, 84)
            p.traco(x, y, x + longo, y - longo * cai, if (i % 4 == 0) 2f else 1f, 1f, if (i % 3 == 0) Paleta.BRANCO else cs[3 + i % 2])
        }
    }

    // ---- Ferro ---------------------------------------------------------------------------------------------

    /** Uma corrente de ([x0], [y0]) a ([x1], [y1]) com elos de [elo] px; [barriga] é o quanto ela pende no meio. */
    fun corrente(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, elo: Float, cs: IntArray, barriga: Float = 0f, ate: Float = 1f) {
        val dx = x1 - x0
        val dy = y1 - y0
        val longe = sqrt(dx * dx + dy * dy)
        val n = (longe / (elo * 0.78f)).toInt().coerceIn(1, 60)
        for (i in 0 until (n * ate).toInt()) {
            val q = (i + 0.5f) / n
            val cx = x0 + dx * q
            val cy = y0 + dy * q + barriga * 4f * q * (1f - q)
            val a = atan2(dy + barriga * 4f * (1f - 2f * q), dx)
            if (i % 2 == 1) {
                val ux = cos(a) * elo * 0.45f
                val uy = sin(a) * elo * 0.45f
                p.traco(cx - ux, cy - uy, cx + ux, cy + uy, elo * 0.42f, elo * 0.42f, cs[0])
                p.traco(cx - ux, cy - uy, cx + ux, cy + uy, elo * 0.2f, elo * 0.2f, cs[4])
            } else {
                val c = cos(a)
                val s = sin(a)
                val ra = elo * 0.66f
                val rb = elo * 0.44f
                for (yy in floor(cy - ra).toInt()..ceil(cy + ra).toInt()) for (xx in floor(cx - ra).toInt()..ceil(cx + ra).toInt()) {
                    val u = ((xx + 0.5f - cx) * c + (yy + 0.5f - cy) * s) / ra
                    val v = (-(xx + 0.5f - cx) * s + (yy + 0.5f - cy) * c) / rb
                    val d = u * u + v * v
                    if (d <= 1f && d > 0.2f) p.ponto(xx, yy, if (d > 0.72f || d < 0.3f) cs[0] else if (v < 0f) cs[4] else cs[2])
                }
            }
        }
    }

    /**
     * Uma metade da mandíbula de ferro em volta de ([x], [y]): [fecha] de 0 (aberta no chão) a 1 (em pé, fechada). [frente]
     * é a de cá, que tapa quem está dentro.
     */
    fun mandibula(p: Pincel, x: Float, y: Float, raio: Float, fecha: Float, frente: Boolean, cs: IntArray) {
        val th = fecha * PI.toFloat() / 2f
        val lado = if (frente) 1f else -1f
        val n = 18
        fun em(i: Int, r: Float): Pair<Float, Float> {
            val f = i * PI.toFloat() / n
            return (x + cos(f) * r) to (y + lado * sin(f) * r * cos(th) * ACH - sin(f) * r * sin(th) * 1.15f)
        }
        for (camada in 0..1) for (i in 0 until n) {
            val (ax, ay) = em(i, raio)
            val (bx, by) = em(i + 1, raio)
            p.traco(ax, ay, bx, by, if (camada == 0) 8f else 5f, if (camada == 0) 8f else 5f, if (camada == 0) cs[0] else FERRO)
            if (camada == 1) p.traco(ax, ay - 1f, bx, by - 1f, 1.6f, 1.6f, FERRO_CLARO)
        }
        for (i in 1 until n step 2) {
            val (ax, ay) = em(i, raio - 1f)
            val (bx, by) = em(i, raio * 0.62f)
            p.traco(ax, ay, bx, by, 6.4f, 1.6f, cs[0])
            p.traco(ax, ay, bx, by, 4.4f, 0.8f, Paleta.BRANCO)
        }
        if (frente) for (s in -1..1 step 2) {
            p.circuloCheio((x + s * raio).roundToInt(), y.roundToInt(), 5, cs[0])
            p.circuloCheio((x + s * raio).roundToInt(), y.roundToInt(), 4, FERRO)
            p.circuloCheio((x + s * raio).roundToInt() - 1, y.roundToInt() - 1, 1, FERRO_CLARO)
        }
    }

    // ---- Flores, folhas, páginas, escamas e asas ------------------------------------------------------------

    /** A flor de lótus que se abre no chão em volta de ([x], [y]): [atras], só as pétalas do fundo; senão, as da frente. */
    fun lotus(p: Pincel, x: Float, y: Float, raio: Float, abre: Float, cs: IntArray, atras: Boolean) {
        if (abre <= 0.03f) return
        for (camada in 0..2) {
            val n = 12 - camada * 2
            val r = raio * (1f - camada * 0.24f) * (0.35f + 0.65f * abre)
            val sobe = raio * (0.12f + camada * 0.17f + 0.5f * (1f - abre))
            val lugares = (0 until n).map { (it + camada * 0.5f) * Cinema.VOLTA / n }.filter { (sin(it) < 0.05f) == atras }.sortedBy { sin(it) }
            for (a in lugares) {
                val c = cos(a)
                val s = sin(a)
                val tx = x + c * r
                val ty = y + s * r * 0.5f - sobe
                val m = raio * 0.21f
                // A largura da pétala, de lado na tela.
                val nx = -s * m
                val ny = c * m * 0.5f
                val mx = x + c * r * 0.55f
                val my = y + s * r * 0.28f - sobe * 0.35f
                fun folha(k: Float) = listOf(
                    x to y, (mx + nx * k) to (my + ny * k - (k - 1f) * 2f), (tx + c * (k - 1f) * 7f) to (ty - (k - 1f) * 7f), (mx - nx * k) to (my - ny * k - (k - 1f) * 2f),
                )
                p.poligono(folha(1.3f)) { _, _ -> cs[1] }
                p.poligono(folha(1f)) { xx, yy ->
                    val q = ((xx - x) * c + (yy - y) * s) / r
                    if (abs((xx - mx) * s - (yy - my) * c) < 1f) cs[3] else if (q > 0.72f) cs[2] else if (q > 0.45f) cs[3] else cs[4]
                }
            }
        }
    }

    /** Uma folha de livro solta, que vira no ar. */
    fun pagina(p: Pincel, x: Float, y: Float, tamanho: Float, giro: Float, vira: Float, tinta: Int) {
        val c = cos(giro)
        val s = sin(giro)
        val w = tamanho * 0.42f * (0.25f + 0.75f * abs(cos(vira)))
        val h = tamanho * 0.56f
        fun em(u: Float, v: Float) = (x + u * c - v * s) to (y + u * s + v * c)
        p.poligono(listOf(em(-w - 1f, -h - 1f), em(w + 1f, -h - 1f), em(w + 1f, h + 1f), em(-w - 1f, h + 1f))) { _, _ -> tinta }
        p.poligono(listOf(em(-w, -h), em(w, -h), em(w, h), em(-w, h))) { xx, yy ->
            val v = -(xx + 0.5f - x) * s + (yy + 0.5f - y) * c
            if (tamanho > 8f && (v + 40f).toInt() % 3 == 0 && abs(v) < h * 0.75f) tinta else if (cos(vira) > 0f) PAPEL else PAPEL_NA_SOMBRA
        }
    }

    /** Uma escama gigante, com a ponta para baixo. */
    fun escama(p: Pincel, x: Float, y: Float, r: Float, cs: IntArray, acesa: Boolean) {
        fun forma(k: Float) = listOf((x - r * k) to (y - r * 0.5f * k), x to (y - r * k), (x + r * k) to (y - r * 0.5f * k), (x + r * 0.75f * k) to (y + r * 0.5f * k), x to (y + r * 1.35f * k), (x - r * 0.75f * k) to (y + r * 0.5f * k))
        p.poligono(forma(1.35f)) { _, _ -> cs[0] }
        p.poligono(forma(1f)) { xx, _ -> if (acesa) (if (xx < x) Paleta.BRANCO else cs[4]) else if (xx < x) cs[3] else cs[2] }
    }

    /** O par de asas abertas nas costas de quem está em ([x], [y]): [abre] de 0 (fechadas, para baixo) a 1; [bate] em radianos. */
    fun asas(p: Pincel, x: Float, y: Float, abre: Float, bate: Float, cs: IntArray, escala: Float = 1f, tinta: Tinta = Tinta.ESPIRITO, alfa: Float = 1f) {
        if (abre <= 0.03f) return
        val a = -1.2f * (1f - abre) + bate
        p.molde(Criaturas.ASA_DO_CORVO, cs, x - 2f * escala, y, a, escala * (0.4f + 0.6f * abre), false, alfa, tinta)
        p.molde(Criaturas.ASA_DO_CORVO, cs, x + 2f * escala, y, -a, escala * (0.4f + 0.6f * abre), true, alfa, tinta)
    }

    /** A planta carnívora: o talo curvo e a cabeça que abre ([boca] de 0 a 1) e fecha, virada para o [lado]. */
    fun carnivora(p: Pincel, x: Float, y: Float, alto: Float, k: Float, t: Float, boca: Float, lado: Float, cs: IntArray) {
        if (k <= 0.03f) return
        val h = alto * k
        val balanca = sin(t * 4f + x) * 3f
        val cx = x + lado * h * 0.25f + balanca
        val cy = y - h
        for (camada in 0..1) {
            val g = if (camada == 0) 6.5f else 4f
            val c = if (camada == 0) cs[0] else cs[2]
            p.traco(x, y, x - lado * h * 0.16f, y - h * 0.5f, g, g, c)
            p.traco(x - lado * h * 0.16f, y - h * 0.5f, cx, cy, g, g * 0.8f, c)
        }
        for (s in -1..1 step 2) p.poligono(listOf(x to y, (x + s * 13f) to (y - 7f), (x + s * 17f) to (y + 1f), (x + s * 7f) to (y + 2f))) { _, yy -> if (yy < y - 2f) cs[3] else cs[2] }
        val r = alto * 0.3f * (0.5f + 0.5f * k)
        val abre = 0.12f + 0.75f * boca
        // Cada metade da cabeça é meia bola que gira na junta, com os dentes na beira.
        for (yy in floor(cy - r - 2f).toInt()..ceil(cy + r + 2f).toInt()) for (xx in floor(cx - r - 2f).toInt()..ceil(cx + r + 2f).toInt()) {
            val dx = (xx + 0.5f - cx) * lado
            val dy = yy + 0.5f - cy
            val d = sqrt(dx * dx + dy * dy)
            if (d > r + 1.4f) continue
            val a = atan2(dy, dx)
            if (abs(a) < abre) {
                if (d < r * 0.5f) p.ponto(xx, yy, BOCA)
                continue
            }
            val dente = abs(abs(a) - abre) * d
            p.ponto(xx, yy, if (d > r) cs[0] else if (dente < 1.6f) cs[4] else if (dente < 4f) BOCA else if ((xx * 5 + yy * 3).mod(13) < 2) cs[4] else if (dy < -r * 0.25f) cs[3] else cs[2])
        }
        if (boca > 0.1f) for (s in -1..1 step 2) for (i in 1..3) {
            val d = r * (0.38f + 0.2f * i)
            val bx = cx + cos(abre) * d * lado
            val by = cy + s * sin(abre) * d
            p.traco(bx, by, bx + sin(abre) * 4f * lado, by - s * 5f * cos(abre), 2.6f, 0.6f, Paleta.BRANCO)
        }
    }

    // ---- As trevas -----------------------------------------------------------------------------------------

    /** O buraco negro: a esfera preta de raio [r], a beira acesa e o disco de luz que gira inclinado em volta dela. */
    fun buracoNegro(p: Pincel, x: Float, y: Float, r: Float, t: Float, cs: IntArray) {
        if (r < 2f) return
        val rx = r * 2.35f
        val ry = r * 0.7f
        for (metade in 0..1) {
            for (yy in floor(y - ry).toInt()..ceil(y + ry).toInt()) {
                if ((yy + 0.5f < y) != (metade == 0)) continue
                for (xx in floor(x - rx).toInt()..ceil(x + rx).toInt()) {
                    val dx = (xx + 0.5f - x) / rx
                    val dy = (yy + 0.5f - y) / ry
                    val d = sqrt(dx * dx + dy * dy)
                    if (d > 1f || d < 0.46f) continue
                    val f = (atan2(dy, dx) / Cinema.VOLTA * 2f - d * 2.6f + t * 2.2f).mod(1f)
                    val cor = if (d < 0.56f) Paleta.BRANCO else if (f < 0.22f) cs[4] else if (f < 0.55f) cs[3] else if (d > 0.86f && f > 0.75f) 0 else cs[2]
                    if (cor != 0) p.ponto(xx, yy, cor)
                }
            }
            if (metade == 0) {
                p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt() + 2, cs[3])
                p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt() + 1, cs[4])
                p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt(), Paleta.PRETO)
                p.breu(x, y, r * 0.95f)
            }
        }
    }

    /** Os riscos que correm para dentro (ou para fora, com [foge]) de ([x], [y]), de até [raio] px. */
    fun puxados(p: Pincel, x: Float, y: Float, raio: Float, t: Float, k: Float, cs: IntArray, quantos: Int = 26, achatado: Float = ACH, foge: Boolean = false) {
        for (i in 0 until quantos) {
            val vida = 0.32f + 0.2f * Cinema.sorte(i, 41)
            val f = ((t + Cinema.sorte(i, 42)) / vida) % 1f
            val q = if (foge) f else 1f - f * f
            val a = Cinema.sorte(i, 43) * Cinema.VOLTA + (if (foge) 0f else f * 0.9f)
            val d = raio * (0.12f + 0.88f * q)
            val longo = 3f + 9f * (if (foge) 1f - f else f)
            val c = cos(a)
            val s = sin(a) * achatado
            p.traco(x + c * d, y + s * d, x + c * (d + longo), y + s * (d + longo), 1.8f * k, 0.8f, if (i % 3 == 0) Paleta.BRANCO else cs[3 + i % 2])
        }
    }

    /** O eclipse: o disco negro de raio [r], o fio de luz em volta e a coroa que respira. */
    fun eclipse(p: Pincel, x: Float, y: Float, r: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (r < 2f || alfa <= 0.02f) return
        val a = (255 * alfa).toInt()
        fachos(p, x, y, r * 0.8f, r * (2.1f + 0.12f * sin(t * 5f)), 14, t * 0.25f, Cor.comAlfa(cs[2], a * 2 / 3), meia = 0.36f)
        fachos(p, x, y, r * 0.8f, r * (1.6f - 0.1f * sin(t * 5f)), 9, -t * 0.4f, Cor.comAlfa(cs[3], a * 3 / 4), meia = 0.3f)
        p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt() + 3, Cor.comAlfa(cs[3], a))
        p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt() + 1, Cor.comAlfa(cs[4], a))
        p.circuloCheio(x.roundToInt(), y.roundToInt(), r.roundToInt(), Cor.comAlfa(Paleta.PRETO, a))
        p.breu(x, y, r)
    }

    // ---- As cabeças e os bichos inteiros --------------------------------------------------------------------

    /** A cabeça do dragão com a junta da boca em ([x], [y]), virada para o [lado] (1 à direita); [boca]: o quanto ela abre, de 0 a 1. */
    fun dragao(p: Pincel, x: Float, y: Float, lado: Float, boca: Float, escala: Float, cs: IntArray, alfa: Float = 1f, inclina: Float = 0f) {
        if (escala < 0.05f || alfa <= 0.02f) return
        val e = lado < 0f
        p.molde(Criaturas.MANDIBULA, cs, x, y, inclina + lado * 0.62f * boca, escala, e, alfa)
        p.molde(Criaturas.DRAGAO, cs, x, y, inclina - lado * 0.34f * boca, escala, e, alfa)
    }

    /**
     * A mordida do dragão em ([x], [y]), que vem do [lado] de quem ataca: [t] segundos desde que os dentes se fecharam. Ele
     * entra de boca aberta, fecha no alvo, sacode e se desfaz (ou abre de novo, com [outra], para a mordida seguinte).
     */
    fun mordida(p: Pincel, x: Float, y: Float, lado: Float, t: Float, escala: Float, cs: IntArray, outra: Boolean) {
        val fecha = Cinema.fase(t, 0f, 0.045f)
        val abre = if (outra) Cinema.macio(Cinema.fase(t, 0.09f, 0.17f)) else 0f
        val some = if (outra) 0f else Cinema.fase(t, 0.3f, 0.6f)
        val sacode = if (t in 0.05f..0.3f) sin(t * 75f) * 3f * (1f - t / 0.3f) else 0f
        val recua = 16f * abre + 12f * some
        dragao(
            p, x - lado * (40f * escala + recua) + sacode, y - 2f - 10f * abre, lado, max(1f - fecha, abre), escala * (1f + 0.25f * some), cs, 1f - some,
            inclina = lado * 0.22f * (1f - abre),
        )
        if (t < 0.1f) {
            Gigantes.estrelao(p, x, y, 27f * escala * (1f - t * 4f), 9, 0.4f, Paleta.BRANCO, cs[4])
            for (i in -1..1) Gigantes.risco(p, x + i * 9f * escala, y, 1.35f + i * 0.12f, 54f * escala, 6f * (1f - t * 9f), 1f, cs)
        }
    }

    /** O corvo gigante em voo, de lado: [bate] de -1 (asas no alto) a 1 (embaixo). */
    fun corvo(p: Pincel, x: Float, y: Float, lado: Float, bate: Float, escala: Float, cs: IntArray, alfa: Float = 1f, tinta: Tinta = Tinta.ESPIRITO) {
        if (escala < 0.05f || alfa <= 0.02f) return
        val e = lado < 0f
        p.molde(Criaturas.ASA_DO_CORVO, cs, x + lado * 7f * escala, y - 2f * escala, -lado * (0.75f - bate * 0.7f) + lado * 1.1f, escala * 0.85f, e, alfa * 0.8f, tinta)
        p.molde(Criaturas.CORVO, cs, x, y, 0f, escala, e, alfa, tinta)
        p.molde(Criaturas.ASA_DO_CORVO, cs, x - lado * 3f * escala, y - 1f * escala, -lado * (0.45f + bate * 1f), escala, e, alfa, tinta)
    }

    // ---- As coisas que se abrem -----------------------------------------------------------------------------

    /** O livro gigante aberto, de frente: [m] px de cada página, [abre] de 0 a 1. A luz sai do meio. */
    fun livro(p: Pincel, x: Float, y: Float, m: Float, abre: Float, t: Float, cs: IntArray) {
        if (abre <= 0.03f) return
        val w = m * (0.12f + 0.88f * abre)
        val h = m * 0.58f
        val papel = Cor.misturar(PAPEL, cs[4], 0.35f)
        val sombra = Cor.misturar(PAPEL_NA_SOMBRA, cs[3], 0.45f)
        val capa = ceil(w + 5f).toInt()
        for (i in -capa..capa) {
            val u = abs(i) / w
            val curva = m * 0.16f * sin(min(1f, u * 1.05f) * PI.toFloat() * 0.62f) - m * 0.1f
            val topo = (y - h - curva * 0.7f).roundToInt()
            val base = (y + h - curva).roundToInt()
            val xx = (x + i).roundToInt()
            p.linhaV(xx, topo - 5, base - topo + 11, if (abs(i) >= capa - 1) cs[0] else cs[1])
            p.ponto(xx, topo - 5, cs[0])
            p.ponto(xx, base + 5, cs[0])
            if (abs(i) in capa - 4..capa - 3) p.linhaV(xx, topo - 3, base - topo + 7, cs[3])
            if (u > 1f) continue
            p.linhaV(xx, topo, base - topo, if (u < 0.09f) cs[4] else if (u < 0.2f) sombra else papel)
            p.linhaV(xx, base, 3, sombra)
            // As letras, que se acendem uma linha de cada vez.
            if (u in 0.16f..0.88f) {
                var yy = topo + 6
                var n = 0
                while (yy < base - 5) {
                    val palavra = ((i + 200) / 5 + n * 3 + (if (i < 0) 7 else 0)) % 5
                    if (palavra != 0 && (i + 200) % 5 != 0) p.linhaV(xx, yy, 2, if ((n - (t * 9f).toInt()).mod(6) == 0) cs[4] else cs[2])
                    yy += 6
                    n++
                }
            }
        }
        // A luz que sobe do meio das páginas.
        for (k in 0..4) {
            val s = ((t * 0.9f + k * 0.2f) % 1f)
            Cinema.estrela(p, (x + sin(k * 2.3f + t) * m * 0.3f).roundToInt(), (y - h * 0.4f - s * m * 1.1f).roundToInt(), 1 + k % 3, cs[4])
        }
    }

    /** A concha gigante: a valva de baixo, a de cima que se levanta ([abre] de 0 a 1) e a pérola no meio. */
    fun concha(p: Pincel, x: Float, y: Float, r: Float, abre: Float, t: Float, cs: IntArray, alfa: Float = 1f) {
        if (r < 5f || alfa <= 0.02f) return
        val a = (255 * alfa).toInt()
        for (valva in 0..1) {
            val cima = valva == 0
            val alto = if (cima) r * (0.16f + 0.84f * abre) else r * 0.5f
            for (yy in floor(-r - 3f).toInt()..ceil(r + 3f).toInt()) for (xx in floor(-r - 3f).toInt()..ceil(r + 3f).toInt()) {
                if (cima != (yy < 0)) continue
                val dx = (xx + 0.5f) / r
                val dy = (yy + 0.5f) / alto
                val d = sqrt(dx * dx + dy * dy)
                val ang = atan2(abs(dy), dx)
                val gomo = abs(sin(ang * 4.5f))
                val beira = 0.9f + 0.1f * gomo
                if (d > beira) continue
                val cor = if (d > beira - 0.05f) cs[4] else if (gomo < 0.2f) cs[1] else if (gomo < 0.55f) cs[2] else if (d > 0.6f || !cima) cs[3] else cs[4]
                p.ponto((x + xx).roundToInt(), (y + yy).roundToInt(), Cor.comAlfa(cor, a))
            }
        }
        if (abre > 0.35f) {
            val rr = r * 0.27f * Cinema.fase(abre, 0.35f, 0.8f)
            fachos(p, x, y - r * 0.2f, rr, r * 1.5f * abre, 10, t * 0.5f, Cor.comAlfa(cs[4], (90 * alfa).toInt()))
            orbe(p, x, y - r * 0.2f, rr, cs, alfa)
        }
    }

    /** Uma bola de luz de raio [r]: a beira, o corpo em três tons e o brilho no canto. */
    fun orbe(p: Pincel, x: Float, y: Float, r: Float, cs: IntArray, alfa: Float = 1f) {
        if (r < 1f || alfa <= 0.02f) return
        val a = (255 * alfa).toInt()
        for (yy in floor(y - r).toInt()..ceil(y + r).toInt()) for (xx in floor(x - r).toInt()..ceil(x + r).toInt()) {
            val dx = (xx + 0.5f - x) / r
            val dy = (yy + 0.5f - y) / r
            val d = dx * dx + dy * dy
            if (d > 1f) continue
            val luz = (dx + 0.38f) * (dx + 0.38f) + (dy + 0.42f) * (dy + 0.42f)
            p.ponto(xx, yy, Cor.comAlfa(if (luz < 0.09f) Paleta.BRANCO else if (d > 0.84f) cs[2] else if (luz < 0.55f) cs[4] else cs[3], a))
        }
    }

    /** Quanto uma coisa que estoura já se desfez, de 0 a 1, caindo depressa no começo. */
    fun desfaz(t: Float, em: Float): Float = 1f - exp(-t / em)

    /** Os três pedaços de um facho: de onde até onde, e o quanto se vê de cada um. */
    private val DEGRAUS = listOf(Triple(0f, 0.55f, 1f), Triple(0.55f, 0.8f, 0.6f), Triple(0.8f, 1f, 0.28f))
    private val OLHO_BRANCO = Cor.rgb(0xE8DCF0)
    private val PAPEL = Cor.rgb(0xF4EAD2)
    private val PAPEL_NA_SOMBRA = Cor.rgb(0xCDBE9E)
    private val BOCA = Cor.rgb(0xB82C5C)
    private val FERRO = Cor.rgb(0x6A7080)
    private val FERRO_CLARO = Cor.rgb(0xC8D0DC)
}

/** O pedaço do mapa que aparece na tela agora, em pixels do mapa. */
internal class VistaDaUlt {
    var x0 = 0f
    var y0 = 0f
    var largura = 155f
    var altura = 223f
    val x1 get() = x0 + largura
    val y1 get() = y0 + altura
    val cx get() = x0 + largura / 2f
    val cy get() = y0 + altura / 2f

    fun por(x: Int, y: Int, largura: Int, altura: Int) {
        x0 = x.toFloat()
        y0 = y.toFloat()
        this.largura = largura.toFloat()
        this.altura = altura.toFloat()
    }
}
