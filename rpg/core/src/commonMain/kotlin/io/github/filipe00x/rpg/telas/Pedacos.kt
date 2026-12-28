package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.diferencaDeAngulo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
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
 * Do que são feitos os pedaços que um golpe solta. [sobe] é até onde eles vão, em pixels, e [peso] o quanto caem de volta:
 * com 1 chegam ao chão no fim da vida, com 0 só sobem.
 */
internal enum class Grao(val sobe: Float, val peso: Float) {
    ACO(15f, 1f), PALHA(22f, 0.9f), CHAMA(17f, 0f), GELO(18f, 1f), RAIO(5f, 0f), LUZ(15f, 0f), SOMBRA(11f, 0f), FOLHA(15f, 0.5f),
    GOTA(21f, 1f), LUAR(9f, 0f), SANGUE(13f, 1f), AREIA(6f, 0.7f), BOLHA(15f, 0f), PENA(13f, 0.4f), PETALA(14f, 0.35f), TERRA(20f, 1f);

    companion object {
        fun de(e: Elemento): Grao = when (e) {
            Elemento.FISICO -> ACO
            Elemento.FOGO -> CHAMA
            Elemento.GELO -> GELO
            Elemento.RAIO -> RAIO
            Elemento.LUZ -> LUZ
            Elemento.TREVAS -> SOMBRA
            Elemento.NATUREZA -> FOLHA
            Elemento.AGUA -> GOTA
            Elemento.LUA -> LUAR
            Elemento.SANGUE -> SANGUE
            Elemento.AREIA -> AREIA
            Elemento.VENENO -> BOLHA
        }
    }
}

/**
 * A matéria das habilidades em pedaços miúdos: a faísca do aço, a chama, o estilhaço, a folha, a gota, a pena. A forma do
 * golpe diz de onde e para onde eles vão; aqui está como cada um é e como se mexe no ar.
 */
internal object Pedacos {
    /** Quanto a matéria de cada elemento acende o que está em volta: o aço, a terra, a areia e o sangue não têm luz. */
    fun luzDe(e: Elemento): Float = when (e) {
        Elemento.FISICO, Elemento.AREIA, Elemento.SANGUE -> 0f
        Elemento.NATUREZA -> 0.08f
        Elemento.AGUA, Elemento.VENENO, Elemento.GELO, Elemento.LUA -> 0.2f
        Elemento.TREVAS -> 0.26f
        Elemento.LUZ -> 0.32f
        Elemento.RAIO -> 0.38f
        Elemento.FOGO -> 0.44f
    }

    /** A que altura da língua de fogo, de 0 a 1, ela é mais gorda. */
    private const val PANCA = 0.24f

    /** As pétalas do lótus, que são rosa em qualquer elemento. */
    val ROSA = intArrayOf(Cor.rgb(0x4A1430), Cor.rgb(0xA03A6A), Cor.rgb(0xE078A8), Cor.rgb(0xF8B4D0), Cor.rgb(0xFFF0F6))

    /**
     * [quantos] pedaços que saem de ([x], [y]) no tempo zero de [t] e voam até [alcance] px, no leque de [abertura] em volta
     * do [angulo] (no chão). [de]: a que distância do meio eles nascem; [alto]: a que altura.
     */
    fun voam(
        p: Pincel, g: Grao, x: Float, y: Float, quantos: Int, alcance: Float, t: Float, dura: Float, cs: IntArray, semente: Int,
        angulo: Float = 0f, abertura: Float = Cinema.VOLTA, de: Float = 0f, alto: Float = 6f, tamanho: Float = 1f,
    ) {
        if (t < 0f || t >= dura) return
        val cheio = abertura >= Cinema.VOLTA - 0.01f
        for (i in 0 until quantos) {
            val s = Cinema.sorte(i, semente + 1)
            val a = if (cheio) (i + s) * Cinema.VOLTA / quantos else angulo + (s - 0.5f) * abertura
            solto(p, g, x, y, a, alcance * (0.4f + 0.6f * Cinema.sorte(i, semente + 2)), t, dura * (0.55f + 0.45f * Cinema.sorte(i, semente)), cs, i + semente, de, alto, tamanho)
        }
    }

    /** Um pedaço só, que sai de ([x], [y]) no [angulo] do chão e vive [vida] segundos. */
    fun solto(
        p: Pincel, g: Grao, x: Float, y: Float, angulo: Float, alcance: Float, t: Float, vida: Float, cs: IntArray, i: Int, de: Float = 0f, alto: Float = 6f,
        tamanho: Float = 1f,
    ) {
        if (t < 0f || t >= vida) return
        val k = t / vida
        val sobe = g.sobe * (0.45f + 0.75f * Cinema.sorte(i, 91))
        val c = cos(angulo)
        val s = sin(angulo) * Aviso.ACHATAMENTO
        fun emX(q: Float) = x + c * (de + alcance * Cinema.suave(q)) + if (g.peso < 0.6f) sin(q * 6f + i) * 1.8f else 0f
        fun emY(q: Float) = y + s * (de + alcance * Cinema.suave(q)) - alto - sobe * 2f * q + (sobe * 2f + alto) * g.peso * q * q + (1f - g.peso) * sobe * q * q
        val px = emX(k)
        val py = emY(k)
        val dx = px - emX(max(0f, k - 0.06f))
        val dy = py - emY(max(0f, k - 0.06f))
        val d = sqrt(dx * dx + dy * dy)
        um(p, g, px, py, if (d > 0.01f) dx / d else c, if (d > 0.01f) dy / d else s, k, i, cs, tamanho)
    }

    /** Um pedaço em ([x], [y]) voando para ([ux], [uy]) da tela; [k] é quanto da vida dele já passou, de 0 a 1. */
    fun um(p: Pincel, g: Grao, x: Float, y: Float, ux: Float, uy: Float, k: Float, i: Int, cs: IntArray, tamanho: Float = 1f) {
        val px = x.roundToInt()
        val py = y.roundToInt()
        val vive = 1f - k
        when (g) {
            Grao.ACO -> {
                val c = 6f * tamanho * (0.3f + 0.7f * vive)
                p.traco(x - ux * c, y - uy * c, x, y, 0.7f, (0.8f + 1.4f * vive) * tamanho, if (k < 0.4f) cs[4] else if (k < 0.75f) cs[3] else cs[2])
                if (k < 0.35f) p.ponto(px, py, Paleta.BRANCO)
            }
            Grao.PALHA -> {
                val a = i * 2.3f + k * 7f
                val dx = cos(a) * 3.4f * tamanho
                val dy = sin(a) * 2.6f * tamanho
                p.traco(x - dx, y - dy, x + dx, y + dy, 1.9f, 1.9f, cs[2])
                p.traco(x - dx, y - dy, x + dx * 0.6f, y + dy * 0.6f, 1f, 1f, if (i % 2 == 0) cs[4] else cs[3])
            }
            Grao.CHAMA -> {
                val s = (1f + 3.2f * vive) * tamanho
                val v = sin(k * 9f + i) * s * 0.35f
                p.traco(x, y, x + v, y - s * 1.9f, s * 1.5f, 0.6f, if (k > 0.6f) cs[1] else cs[2])
                p.traco(x, y + 0.3f, x + v * 0.6f, y - s * 1.1f, s * 0.95f, 0.5f, if (k > 0.6f) cs[2] else cs[3])
                if (k < 0.5f) p.ponto(px, py, cs[4])
            }
            Grao.GELO -> {
                val r = (1.4f + 2.4f * vive) * tamanho
                val a = i * 2.1f + k * 5f
                val dx = cos(a) * r
                val dy = sin(a) * r
                p.traco(x - dx, y - dy, x, y, 0.6f, r, cs[2])
                p.traco(x, y, x + dx, y + dy, r, 0.6f, cs[3])
                p.ponto(px, py, Paleta.BRANCO)
                p.ponto((x - dy * 0.4f).roundToInt(), (y + dx * 0.4f).roundToInt(), cs[4])
            }
            Grao.RAIO -> {
                if ((i + (k * 11f).toInt()) % 3 == 0) return
                val r = (3f + 3f * vive) * tamanho
                val mx = x + ux * r * 0.5f - uy * r * 0.45f
                val my = y + uy * r * 0.5f + ux * r * 0.45f
                p.traco(x, y, mx, my, 1.7f, 1.3f, cs[3])
                p.traco(mx, my, x + ux * r, y + uy * r, 1.3f, 0.7f, cs[4])
                p.ponto(px, py, Paleta.BRANCO)
            }
            Grao.LUZ -> if ((i + (k * 14f).toInt()) % 4 != 0) Cinema.estrela(p, px, py, max(1, (2.6f * vive * tamanho).roundToInt()), if (i % 3 == 0) cs[3] else cs[4])
            Grao.SOMBRA -> {
                // Um fiapo de fumaça escura, que se enrola para trás.
                val longo = (4f + 6f * vive) * tamanho
                val g = (1.4f + 2.6f * vive) * tamanho
                val v = sin(i * 1.7f + k * 8f) * 3f * tamanho
                val mx = x - ux * longo * 0.5f - uy * v
                val my = y - uy * longo * 0.5f + ux * v
                val fx = x - ux * longo + uy * v * 0.6f
                val fy = y - uy * longo - ux * v * 0.6f
                val a = (220 * (1f - k * k)).toInt()
                p.traco(mx, my, fx, fy, g * 0.8f, 0.6f, Cor.comAlfa(cs[2], a))
                p.traco(x, y, mx, my, g + 0.8f, g * 0.8f, Cor.comAlfa(cs[2], a))
                p.traco(x, y, mx, my, g * 0.6f, 0.6f, if (k < 0.55f) cs[0] else cs[1])
                if (k < 0.4f) p.ponto(px, py, cs[3])
            }
            Grao.FOLHA -> {
                val a = i * 1.9f + k * (if (i % 2 == 0) 8f else -8f)
                val r = 3.2f * tamanho * (0.55f + 0.45f * vive)
                val dx = cos(a) * r
                val dy = sin(a) * r * 0.8f
                p.traco(x - dx, y - dy, x + dx * 0.2f, y + dy * 0.2f, 0.9f, 3.2f * tamanho, if (i % 3 == 0) cs[3] else cs[2])
                p.traco(x + dx * 0.2f, y + dy * 0.2f, x + dx, y + dy, 3.2f * tamanho, 0.7f, if (i % 3 == 0) cs[3] else cs[2])
                p.ponto(px, py, if (i % 3 == 0) cs[4] else cs[1])
            }
            Grao.GOTA -> {
                p.traco(x - ux * 3.4f * tamanho, y - uy * 3.4f * tamanho, x, y, 0.6f, (1.2f + 1.7f * vive) * tamanho, if (i % 3 == 0) cs[4] else cs[3])
                if (k < 0.7f) p.ponto(px, py, Paleta.BRANCO)
            }
            Grao.LUAR -> Colossos.meiaLua(p, x, y, atan2(uy, ux) + k * 2f, (1.6f + 2.4f * vive) * tamanho, cs)
            Grao.SANGUE -> {
                p.traco(x - ux * 4f * tamanho, y - uy * 4f * tamanho, x, y, 0.6f, (1.1f + 1.8f * vive) * tamanho, cs[2])
                p.ponto(px, py, if (k < 0.5f) cs[3] else cs[1])
            }
            Grao.AREIA -> {
                p.linhaH(px, py, 2 + i % 2, if (i % 3 == 0) cs[4] else cs[3])
                p.linhaH(px + 1, py + 1, 1 + i % 2, cs[2])
            }
            Grao.BOLHA -> {
                val r = if (vive > 0.5f) (2.4f * tamanho).roundToInt() else max(1, (1.4f * tamanho).roundToInt())
                p.circuloCheio(px, py, r, cs[3])
                p.circuloCheio(px, py, r - 1, cs[2])
                p.ponto(px - 1, py - 1, cs[4])
            }
            Grao.PENA -> pena(p, x, y, i * 1.3f + sin(k * 7f + i) * 0.8f, 4.4f * tamanho, cs)
            Grao.PETALA -> petala(p, x, y, i * 1.7f + k * 6f, 3f * tamanho)
            Grao.TERRA -> {
                val r = if (vive > 0.45f) 2 else 1
                p.retangulo(px - 1, py - 1, r + 1, r + 1, Gigantes.TERRA[0])
                p.retangulo(px - 1, py - 1, r, r, Gigantes.TERRA[3])
            }
        }
    }

    /**
     * Uma língua de fogo em pé em ([x], [base]): gorda embaixo, fina na ponta, que balança e muda de altura. [largo] px no
     * mais gordo e até [alto] px. A mais quente fica embaixo, no meio.
     */
    fun chama(p: Pincel, x: Float, base: Float, largo: Float, alto: Float, t: Float, cs: IntArray, semente: Int = 1) {
        val h = alto * (0.82f + 0.18f * sin(t * 19f + semente * 2.3f))
        if (h < 2f || largo < 1f) return
        val meio = h * 0.7f
        val quente = h * 0.4f
        fun perfil(q: Float) = when {
            q >= 1f -> -1f
            q < PANCA -> sqrt(1f - (1f - q / PANCA) * (1f - q / PANCA) * 0.62f)
            else -> ((1f - q) / (1f - PANCA)).pow(0.86f)
        }
        val pe = base.roundToInt()
        for (j in 0..h.toInt()) {
            val q = j / h
            val fora = perfil(q) * largo / 2f
            val dentro = perfil(j / meio) * largo * 0.33f
            val miolo = perfil(j / quente) * largo * 0.17f
            val cx = x + sin(t * 8.5f + semente * 1.7f - j * 0.26f) * largo * 0.34f * q
            val x0 = (cx - fora).roundToInt()
            val x1 = max(x0, (cx + fora).roundToInt() - 1)
            for (xx in x0..x1) {
                val d = abs(xx + 0.5f - cx)
                p.ponto(xx, pe - j, if (d <= miolo) cs[4] else if (d <= dentro) cs[3] else if (q > 0.78f || largo > 5f && d > fora - 1f) cs[1] else cs[2])
            }
        }
        // De vez em quando a ponta se solta.
        val solta = (t * 2.3f + semente * 0.37f) % 1f
        if (solta < 0.45f && alto > 8f) p.ponto((x + sin(semente + t * 6f) * largo * 0.4f).roundToInt(), pe - (h + 1f + 7f * solta).toInt(), if (solta < 0.2f) cs[3] else cs[2])
    }

    /**
     * Um fio de luz de ([x0], [y0]) a ([x1], [y1]), fino nas duas pontas: o mais grosso, [g] px, fica em [pico] (0 é o
     * começo e 1 o fim). [curva]: quantos pixels o meio foge da reta. Só o miolo é branco; as beiras têm a cor de [cs].
     */
    fun fio(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, g: Float, cs: IntArray, pico: Float = 0.5f, curva: Float = 0f) {
        val dx = x1 - x0
        val dy = y1 - y0
        val longe = sqrt(dx * dx + dy * dy)
        if (longe < 2f || g < 0.6f) return
        val c = dx / longe
        val s = dy / longe
        val folga = g / 2f + abs(curva) + 1f
        for (yy in floor(min(y0, y1) - folga).toInt()..ceil(max(y0, y1) + folga).toInt()) for (xx in floor(min(x0, x1) - folga).toInt()..ceil(max(x0, x1) + folga).toInt()) {
            val qx = xx + 0.5f - x0
            val qy = yy + 0.5f - y0
            val u = (qx * c + qy * s) / longe
            if (u < 0f || u > 1f) continue
            val perfil = if (u < pico) (u / pico).pow(0.85f) else ((1f - u) / (1f - pico)).pow(0.7f)
            val d = abs(-qx * s + qy * c - curva * 4f * u * (1f - u))
            val m = max(0.55f, g / 2f * perfil)
            if (d > m) continue
            p.ponto(xx, yy, if (perfil > 0.42f && d < max(0.55f, m * 0.3f)) Paleta.BRANCO else if (d < m * 0.6f) cs[4] else if (d < m * 0.84f) cs[3] else cs[2])
        }
    }

    /** Uma faísca elétrica fina, de ([x0], [y0]) a ([x1], [y1]): quebrada, com o miolo branco. Cada [semente] é um desenho. */
    fun relampago(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, g: Float, semente: Int, cs: IntArray, galhos: Int = 1) {
        val dx = x1 - x0
        val dy = y1 - y0
        val longe = sqrt(dx * dx + dy * dy)
        if (longe < 2f || g < 0.4f) return
        val n = (longe / 7f).toInt().coerceIn(2, 12)
        val xs = FloatArray(n + 1)
        val ys = FloatArray(n + 1)
        for (i in 0..n) {
            val q = i / n.toFloat()
            val foge = if (i == 0 || i == n) 0f else (Cinema.sorte(i, semente) - 0.5f) * min(11f, longe * 0.3f) * (if (i % 2 == 0) 1f else -1f)
            xs[i] = x0 + dx * q - dy / longe * foge
            ys[i] = y0 + dy * q + dx / longe * foge
        }
        for ((largo, cor) in arrayOf(g + 1.8f to Cor.comAlfa(cs[2], 190), g + 0.5f to cs[3], g * 0.5f to Paleta.BRANCO)) {
            for (i in 0 until n) p.traco(xs[i], ys[i], xs[i + 1], ys[i + 1], largo, largo, cor)
        }
        for (k in 0 until galhos) {
            val i = 1 + (Cinema.sorte(k, semente + 5) * (n - 1)).toInt().coerceAtMost(n - 1)
            val a = atan2(dy, dx) + (if (k % 2 == 0) 0.9f else -0.9f)
            val r = (5f + 6f * Cinema.sorte(k, semente + 6)) * (if (longe > 80f) 1.6f else 1f)
            val mx = xs[i] + cos(a) * r
            val my = ys[i] + sin(a) * r
            p.traco(xs[i], ys[i], mx, my, g * 0.8f, g * 0.5f, cs[3])
            if (longe > 80f) p.traco(mx, my, mx + cos(a - 0.5f) * r * 0.7f, my + sin(a + 0.6f) * r * 0.7f, g * 0.5f, 0.5f, cs[3])
        }
    }

    /** Uma pena de [r] px para cada lado, com o cano no [angulo] da tela. */
    fun pena(p: Pincel, x: Float, y: Float, angulo: Float, r: Float, cs: IntArray) {
        val c = cos(angulo)
        val s = sin(angulo)
        p.traco(x - c * r, y - s * r, x + c * r, y + s * r, r * 0.95f, r * 0.3f, cs[2])
        p.traco(x - c * r * 0.8f, y - s * r * 0.8f, x + c * r * 0.8f, y + s * r * 0.8f, r * 0.6f, 0.8f, Paleta.BRANCO)
        p.ponto((x + c * (r + 1f)).roundToInt(), (y + s * (r + 1f)).roundToInt(), cs[1])
    }

    /** Uma pétala de lótus. */
    fun petala(p: Pincel, x: Float, y: Float, angulo: Float, r: Float) {
        val c = cos(angulo) * r
        val s = sin(angulo) * r * 0.8f
        p.traco(x - c, y - s, x + c * 0.3f, y + s * 0.3f, 1f, r * 1.25f, ROSA[1])
        p.traco(x - c * 0.7f, y - s * 0.7f, x + c * 0.8f, y + s * 0.8f, 0.8f, r * 0.95f, ROSA[3])
        p.ponto((x + c * 0.5f).roundToInt(), (y + s * 0.5f).roundToInt(), ROSA[4])
    }

    /** Uma rosa miúda. */
    fun rosa(p: Pincel, x: Float, y: Float, r: Int) {
        val px = x.roundToInt()
        val py = y.roundToInt()
        p.circuloCheio(px, py, r + 1, Cor.rgb(0x5A0E1C))
        p.circuloCheio(px, py, r, Cor.rgb(0xD83048))
        p.ponto(px - 1, py - 1, Cor.rgb(0xF88898))
        if (r > 2) p.retangulo(px, py, 2, 1, Cor.rgb(0x8C1428))
    }

    /** Uma flor miúda do canteiro, com o talo. */
    fun flor(p: Pincel, x: Int, y: Int, alto: Int, cor: Int, talo: Int) {
        if (alto <= 0) return
        p.linhaV(x, y - alto, alto, talo)
        if (alto < 3) return
        p.retangulo(x - 1, y - alto, 3, 1, cor)
        p.retangulo(x, y - alto - 1, 1, 3, cor)
        p.ponto(x, y - alto, Paleta.BRANCO)
    }

    /** O vento: riscos que correm de ([x], [y]) no [angulo] da tela, em fila, de [de] a [ate] px. */
    fun vento(p: Pincel, x: Float, y: Float, angulo: Float, de: Float, ate: Float, espalha: Float, k: Float, quantos: Int, semente: Int, cs: IntArray) {
        val c = cos(angulo)
        val s = sin(angulo)
        for (i in 0 until quantos) {
            val f = Cinema.fase(k, 0.25f * Cinema.sorte(i, semente), 0.65f + 0.35f * Cinema.sorte(i, semente + 1))
            if (f <= 0f || f >= 1f) continue
            val lado = (Cinema.sorte(i, semente + 2) - 0.5f) * espalha
            val d = de + (ate - de) * Cinema.suave(f)
            val longo = (8f + 12f * Cinema.sorte(i, semente + 3)) * (1f - f)
            val px = x + c * d - s * lado
            val py = y + s * d + c * lado
            p.traco(px - c * longo, py - s * longo, px, py, 0.6f, 1.8f, Cor.comAlfa(if (i % 3 == 0) Paleta.BRANCO else cs[3 + i % 2], (230 * (1f - f * 0.6f)).toInt()))
        }
    }
}

/** Desenha só a metade de trás (acima de [cy]) ou a da frente de uma coisa que dá a volta em alguém. */
internal fun Pincel.metade(cx: Float, cy: Float, alcance: Float, atras: Boolean, bloco: () -> Unit) {
    val r = ceil(alcance).toInt() + 6
    val meio = cy.roundToInt()
    recortado(cx.roundToInt() - r, if (atras) meio - r else meio, 2 * r, r, bloco)
}

/**
 * Um arco de elipse de grossura [grosso], do [angulo] menos [meia] ao [angulo] mais [meia] (na tela, em radianos), que
 * afina nas pontas. Cada pixel sai uma vez só: a cor pode ser transparente.
 */
internal fun Pincel.arco(cx: Float, cy: Float, rx: Float, ry: Float, grosso: Float, angulo: Float, meia: Float, cor: Int) {
    if (rx < 1f || ry < 1f || grosso <= 0.2f) return
    for (y in floor(cy - ry).toInt()..ceil(cy + ry).toInt()) for (x in floor(cx - rx).toInt()..ceil(cx + rx).toInt()) {
        val u = (x + 0.5f - cx) / rx
        val v = (y + 0.5f - cy) / ry
        val d2 = u * u + v * v
        if (d2 > 1f) continue
        val fundo = (1f - sqrt(d2)) * min(rx, ry)
        if (fundo > grosso) continue
        val g = if (meia >= PI.toFloat()) grosso else {
            val fora = abs(diferencaDeAngulo(atan2(v, u), angulo)) / meia
            if (fora >= 1f) continue
            max(0.8f, grosso * sqrt(1f - fora * fora))
        }
        if (fundo <= g) ponto(x, y, cor)
    }
}
