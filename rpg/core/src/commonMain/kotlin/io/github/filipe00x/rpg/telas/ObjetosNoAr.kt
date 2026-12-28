package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Tinta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.molde
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * As coisas que voam e que caem nas habilidades, cada uma com o desenho dela: a flecha de madeira, o virote, a faca que
 * gira, a bola de fogo, a bolha, a página, o corvo, a bomba de pavio, o fardo de feno, a bola de ferro. As de aço e de
 * madeira têm as cores delas; as de magia, as do elemento.
 */
internal class ObjetosNoAr(private val m: MesaDaUlt) {
    private val relogio get() = m.relogio
    private val sombra = Bolotas(9)

    /** [v] em ([x], [y]), apontando para o ângulo [a] da tela, há [t] segundos no ar. */
    fun desenhar(p: Pincel, v: Visual, e: Elemento, x: Float, y: Float, a: Float, t: Float, cs: IntArray, escala: Float = 1f) {
        val ux = cos(a)
        val uy = sin(a)
        val dir = if (ux < 0f) -1f else 1f
        when (v) {
            Visual.FLECHA_MIUDA, Visual.FLECHA_QUE_CAI -> flecha(p, x, y, ux, uy, 21f * escala, cs)
            Visual.VIROTE_MIUDO -> virote(p, x, y, ux, uy, 14f * escala, cs)
            Visual.FACA_MIUDA -> faca(p, x, y, t * 24f * dir, 7f * escala)
            Visual.BOLA -> bola(p, e, x, y, a, t, cs, escala)
            Visual.LASCA -> lasca(p, e, x, y, ux, uy, t, cs, escala)
            Visual.BOLHA -> bolha(p, x, y, 7.5f * escala, t, cs)
            Visual.FOLHA -> Colossos.pagina(p, x, y, 11f * escala, a + t * 13f, t * 9f, cs[1])
            Visual.CORVO_MIUDO -> Colossos.corvo(p, x, y, dir, sin(t * 26f), 0.36f * escala, m.negro, 1f, Tinta.SOLIDO)
            Visual.PENA -> Pedacos.pena(p, x, y, a + sin(t * 20f) * 0.18f, 6.5f * escala, cs)
            Visual.PETALA -> {
                Pedacos.petala(p, x, y, a + t * 9f, 4.2f * escala)
                Pedacos.petala(p, x - ux * 5f, y - uy * 5f, a - t * 7f, 2.6f * escala)
            }
            Visual.ESTRELINHA -> {
                Gigantes.estrelao(p, x, y, 7.5f * escala, 5, t * 9f, Paleta.BRANCO, cs[3])
            }
            Visual.PEROLA_MIUDA -> {
                Colossos.orbe(p, x, y, 5.5f * escala, cs)
                if ((t * 12f).toInt() % 3 == 0) Cinema.estrela(p, (x - 2f).roundToInt(), (y - 3f).roundToInt(), 2, cs[4])
            }
            Visual.ESCAMA_MIUDA -> Colossos.escama(p, x, y, 5.2f * escala, cs, (t * 16f).toInt() % 3 == 0)
            Visual.SETA -> seta(p, e, x, y, a, ux, uy, t, cs, escala)
            Visual.SOL_QUE_ROLA -> Gigantes.sol(p, x, y, 8f * escala, t * 3f * dir, cs, 10)
            Visual.CABECA_DE_FOGO -> dragaozinho(p, x, y, a, dir, t, cs, escala)
            Visual.LANCA_QUE_CAI -> lanca(p, x, y, a, ux, uy, cs, escala)
            Visual.GRANIZO -> pedraDeGelo(p, x, y, t, 5.6f * escala, cs)
            Visual.COMETA -> Gigantes.meteoro(p, x, y, 7f * escala, a, 30f * escala, relogio, cs)
            Visual.LUA_QUE_CAI -> luaQueCai(p, e, x, y, cs, escala, t)
            Visual.ESTRELA_QUE_CAI -> {
                Gigantes.estrelao(p, x, y, 10f * escala, 5, t * 7f, Paleta.BRANCO, cs[3])
            }
            Visual.BOMBA -> if (m.u.arma == Arma.MACHADO_DE_OBSIDIANA) Gigantes.meteoro(p, x, y, 5f * escala, a, 16f, relogio, cs) else bomba(p, x, y, t, escala, cs)
            Visual.BOLA_DE_FERRO -> bolaDeFerro(p, x, y, 11f * escala)
            Visual.REDE -> redeNoAr(p, x, y, t, escala)
            Visual.FARDO -> fardo(p, x, y, t * 7f * dir, escala)
            Visual.VIROTE_DE_LUZ -> {
                Gigantes.risco(p, x - ux * 9f, y - uy * 9f, a, 26f * escala, 5f * escala, 1f, cs)
                Gigantes.estrelao(p, x, y, 6f * escala, 4, relogio * 8f, Paleta.BRANCO, cs[4])
            }
            else -> Gigantes.risco(p, x - ux * 6f, y - uy * 6f, a, 18f, 4f, 1f, cs)
        }
    }

    /** O que [v] deixa no ar atrás dele, de [longe] px para trás: o risco fino das flechas, a cauda da magia, os pedaços. */
    fun cauda(p: Pincel, v: Visual, e: Elemento, x: Float, y: Float, a: Float, t: Float, longe: Float, cs: IntArray) {
        val ux = cos(a)
        val uy = sin(a)
        val real = v == Visual.FLECHA_MIUDA || v == Visual.VIROTE_MIUDO || v == Visual.FACA_MIUDA || v == Visual.ESCAMA_MIUDA
        val ate = longe.coerceAtMost(if (real) 34f else 26f)
        if (ate < 3f) return
        when (v) {
            Visual.CORVO_MIUDO, Visual.SOL_QUE_ROLA, Visual.COMETA, Visual.CABECA_DE_FOGO -> Unit
            Visual.BOLHA -> Unit
            else -> {
                p.traco(x - ux * ate, y - uy * ate, x, y, 0.6f, if (real) 2.6f else 4.6f, Cor.comAlfa(cs[3], if (real) 150 else 130))
                p.traco(x - ux * ate * 0.6f, y - uy * ate * 0.6f, x, y, 0.5f, if (real) 1.2f else 2.4f, Cor.comAlfa(if (real) Paleta.BRANCO else cs[4], 190))
            }
        }
        // Os pedaços que se soltam pelo caminho, cada um parado no lugar em que caiu.
        val g = when (v) {
            Visual.FLECHA_MIUDA, Visual.VIROTE_MIUDO, Visual.FACA_MIUDA -> return
            Visual.CORVO_MIUDO -> Grao.SOMBRA
            Visual.PENA -> Grao.LUZ
            Visual.PETALA -> Grao.PETALA
            Visual.FOLHA -> Grao.SOMBRA
            else -> Grao.de(e)
        }
        val n = (longe / 9f).toInt().coerceAtMost(7)
        val passo = (t * 30f).toInt()
        for (i in 1..n) {
            val d = i * 9f + (passo % 3) * 3f
            if (d > longe) break
            val k = (d / 64f).coerceIn(0.15f, 0.95f)
            val lado = (Cinema.sorte(i + passo / 3, 71) - 0.5f) * 7f
            Pedacos.um(p, g, x - ux * d - uy * lado, y - uy * d + ux * lado, -ux, -uy, k, i + passo / 3, cs, 0.8f)
        }
    }

    // ---- As de madeira e aço ---------------------------------------------------------------------------------

    /** Uma flecha de verdade: a haste de madeira, a ponta de aço e a pena da cor da arma. */
    fun flecha(p: Pincel, x: Float, y: Float, ux: Float, uy: Float, longo: Float, cs: IntArray) {
        val tx = x - ux * longo
        val ty = y - uy * longo
        p.traco(tx, ty, x - ux * 4f, y - uy * 4f, 3f, 3f, Paleta.CONTORNO)
        for (i in 0..1) for (l in -1..1 step 2) {
            val bx = tx + ux * (1f + i * 2.6f)
            val by = ty + uy * (1f + i * 2.6f)
            p.traco(bx, by, bx - ux * 3f - uy * 3f * l, by - uy * 3f + ux * 3f * l, 2f, 1f, if (l < 0) cs[4] else cs[3])
        }
        p.traco(tx, ty, x - ux * 4f, y - uy * 4f, 1.3f, 1.3f, HASTE)
        ponta(p, x, y, ux, uy, 3.4f)
    }

    /** Um virote: curto, grosso, de ponta larga. */
    private fun virote(p: Pincel, x: Float, y: Float, ux: Float, uy: Float, longo: Float, cs: IntArray) {
        val tx = x - ux * longo
        val ty = y - uy * longo
        p.traco(tx, ty, x - ux * 3f, y - uy * 3f, 4f, 4f, Paleta.CONTORNO)
        for (l in -1..1 step 2) p.traco(tx + ux * 2f, ty + uy * 2f, tx - ux * 1.5f - uy * 3.4f * l, ty - uy * 1.5f + ux * 3.4f * l, 2.4f, 1f, cs[3])
        p.traco(tx, ty, x - ux * 3f, y - uy * 3f, 2f, 2f, HASTE)
        ponta(p, x, y, ux, uy, 4f)
    }

    private fun ponta(p: Pincel, x: Float, y: Float, ux: Float, uy: Float, r: Float) {
        fun forma(k: Float) = listOf(
            (x + ux * 2f * k) to (y + uy * 2f * k), (x - ux * r * 1.5f - uy * r * k) to (y - uy * r * 1.5f + ux * r * k),
            (x - ux * r) to (y - uy * r), (x - ux * r * 1.5f + uy * r * k) to (y - uy * r * 1.5f - ux * r * k),
        )
        p.poligono(forma(1.5f)) { _, _ -> Paleta.CONTORNO }
        p.poligono(forma(0.9f)) { _, yy -> if (yy < y) m.ferro[4] else m.ferro[3] }
    }

    /** Uma faca girando no próprio meio. */
    fun faca(p: Pincel, x: Float, y: Float, gira: Float, r: Float) {
        val c = cos(gira)
        val s = sin(gira)
        p.traco(x - c * r * 0.7f, y - s * r * 0.7f, x + c * r, y + s * r, 4.6f, 1.8f, Paleta.CONTORNO)
        p.traco(x, y, x + c * r, y + s * r, 3f, 0.8f, m.ferro[4])
        p.traco(x + c, y + s, x + c * r * 0.8f, y + s * r * 0.8f, 1f, 0.6f, m.ferro[2])
        p.traco(x - c * r * 0.65f, y - s * r * 0.65f, x - c, y - s, 2.2f, 2.2f, HASTE)
    }

    /** Uma bola de ferro com espetos. */
    fun bolaDeFerro(p: Pincel, x: Float, y: Float, r: Float) {
        for (i in 0 until 8) {
            val a = i * Cinema.VOLTA / 8f + 0.35f
            p.traco(x + cos(a) * r * 0.7f, y + sin(a) * r * 0.7f, x + cos(a) * (r + 5f), y + sin(a) * (r + 5f), 5.4f, 1f, Paleta.CONTORNO)
            p.traco(x + cos(a) * r * 0.7f, y + sin(a) * r * 0.7f, x + cos(a) * (r + 3.6f), y + sin(a) * (r + 3.6f), 3.4f, 0.7f, m.ferro[3])
        }
        val px = x.roundToInt()
        val py = y.roundToInt()
        p.circuloCheio(px, py, r.roundToInt() + 1, Paleta.CONTORNO)
        p.circuloCheio(px, py, r.roundToInt(), m.ferro[1])
        p.circuloCheio(px - 1, py - 1, (r * 0.78f).roundToInt(), m.ferro[2])
        p.circuloCheio((x - r * 0.3f).roundToInt(), (y - r * 0.36f).roundToInt(), (r * 0.34f).roundToInt(), m.ferro[3])
        p.circuloCheio((x - r * 0.4f).roundToInt(), (y - r * 0.46f).roundToInt(), max(1, (r * 0.12f).roundToInt()), m.ferro[4])
    }

    /** A bomba redonda, com o pavio que queima. */
    private fun bomba(p: Pincel, x: Float, y: Float, t: Float, escala: Float, cs: IntArray) {
        val r = (5f * escala).roundToInt()
        val px = x.roundToInt()
        val py = y.roundToInt()
        val a = -1.1f + sin(t * 9f) * 0.5f
        val fx = x + cos(a) * (r + 4f)
        val fy = y + sin(a) * (r + 4f)
        p.traco(x + cos(a) * r, y + sin(a) * r, fx, fy, 2f, 1.4f, HASTE)
        p.circuloCheio(px, py, r + 1, Paleta.PRETO)
        p.circuloCheio(px, py, r, m.obsidiana[2])
        p.circuloCheio(px - 1, py - 1, r - 2, m.obsidiana[3])
        p.ponto(px - 2, py - 3, Paleta.BRANCO)
        p.brilhando(0.8f) {
            Gigantes.estrelao(p, fx, fy, if ((t * 24f).toInt() % 2 == 0) 5.4f else 3.6f, 5, t * 11f, Paleta.BRANCO, cs[3])
        }
    }

    /** O fardo de feno, amarrado com duas cordas, rolando no ar. */
    private fun fardo(p: Pincel, x: Float, y: Float, giro: Float, escala: Float) {
        val c = cos(giro)
        val s = sin(giro)
        val w = 12f * escala
        val h = 8.5f * escala
        fun em(u: Float, v: Float) = (x + u * c - v * s) to (y + u * s + v * c)
        fun caixa(k: Float) = listOf(em(-w - k, -h - k), em(w + k, -h - k), em(w + k, h + k), em(-w - k, h + k))
        p.poligono(caixa(1.4f)) { _, _ -> FENO_ESCURO }
        p.poligono(caixa(0f)) { xx, yy ->
            val u = (xx + 0.5f - x) * c + (yy + 0.5f - y) * s
            val v = -(xx + 0.5f - x) * s + (yy + 0.5f - y) * c
            val corda = abs(abs(u) - w * 0.48f) < 1.1f
            if (corda) CORDA else when ((u.toInt() * 5 + v.toInt() * 3).mod(7)) {
                0, 1 -> FENO_CLARO
                2 -> FENO_SOMBRA
                else -> if (v > h * 0.45f) FENO_SOMBRA else FENO
            }
        }
        // Os fiapos que saem das beiras.
        for (i in 0 until 7) {
            val u = (Cinema.sorte(i, 31) - 0.5f) * 2f * w
            val lado = if (i % 2 == 0) -1f else 1f
            val (ax, ay) = em(u, lado * h)
            val (bx, by) = em(u + 2f, lado * (h + 3.5f))
            p.traco(ax, ay, bx, by, 1.2f, 0.8f, FENO_CLARO)
        }
    }

    /** A rede de corda ainda embolada, abrindo no ar: quatro pesos que se afastam e a malha entre eles. */
    private fun redeNoAr(p: Pincel, x: Float, y: Float, t: Float, escala: Float) {
        val abre = Cinema.suave(Cinema.fase(t, 0.06f, 0.4f))
        val rx = (6f + 24f * abre) * escala
        val ry = (5f + 10f * abre) * escala
        malha(p, x, y, rx, ry, t * 5f, 1f)
    }

    /** Uma malha de corda em forma de disco, com pesos na beira; [gira] a roda. */
    fun malha(p: Pincel, x: Float, y: Float, rx: Float, ry: Float, gira: Float, alfa: Float) {
        val a = (255 * alfa).toInt()
        if (a <= 5 || rx < 3f) return
        val c = cos(gira * 0.25f)
        val s = sin(gira * 0.25f)
        val passo = max(4f, rx / 4.2f)
        for (yy in floor(y - ry).toInt()..(y + ry).toInt() + 1) for (xx in floor(x - rx).toInt()..(x + rx).toInt() + 1) {
            val u = (xx + 0.5f - x) / rx
            val v = (yy + 0.5f - y) / ry
            val d = u * u + v * v
            if (d > 1f) continue
            val gu = (u * c - v * s) * rx
            val gv = (u * s + v * c) * rx
            val fio = (gu + 400f * passo).mod(passo) < 1.2f || (gv + 400f * passo).mod(passo) < 1.2f
            if (d > 0.88f) p.ponto(xx, yy, Cor.comAlfa(CORDA_ESCURA, a)) else if (fio) p.ponto(xx, yy, Cor.comAlfa(CORDA, a)) else if (d > 0.8f) p.ponto(xx, yy, Cor.comAlfa(CORDA, a))
        }
        for (i in 0 until 8) {
            val b = i * Cinema.VOLTA / 8f + gira * 0.25f
            val px = (x + cos(b) * rx).roundToInt()
            val py = (y + sin(b) * ry).roundToInt()
            p.circuloCheio(px, py, 2, Cor.comAlfa(Paleta.CONTORNO, a))
            p.circuloCheio(px, py, 1, Cor.comAlfa(m.ferro[3], a))
        }
    }

    // ---- As de magia -----------------------------------------------------------------------------------------

    private fun bola(p: Pincel, e: Elemento, x: Float, y: Float, a: Float, t: Float, cs: IntArray, escala: Float) {
        when (e) {
            Elemento.FOGO -> Gigantes.meteoro(p, x, y, 4.8f * escala, a, 17f * escala, relogio, cs)
            Elemento.GELO -> {
                pedraDeGelo(p, x, y, t, 5.4f * escala, cs)
            }
            Elemento.RAIO -> {
                val q = (t * 30f).toInt()
                for (i in 0 until 4) {
                    val b = i * Cinema.VOLTA / 4f + Cinema.sorte(i, q)
                    Pedacos.um(p, Grao.RAIO, x + cos(b) * 3f, y + sin(b) * 3f, cos(b), sin(b), 0.1f + 0.1f * i, i + q, cs, 1.1f * escala)
                }
                p.circuloCheio(x.roundToInt(), y.roundToInt(), (4.4f * escala).roundToInt(), cs[2])
                p.circuloCheio(x.roundToInt(), y.roundToInt(), (3.4f * escala).roundToInt(), cs[3])
                p.circuloCheio(x.roundToInt(), y.roundToInt(), (2f * escala).roundToInt(), Paleta.BRANCO)
            }
            else -> {
                // Uma bola de sombra: bolotas escuras que rolam, com a beira acesa.
                val b = sombra.limpar()
                val c = cos(a)
                val s = sin(a)
                for (i in 0 until 5) {
                    val d = i * 4.2f * escala
                    b.por(x - c * d + sin(t * 17f + i * 2f) * 0.35f * i, y - s * d + cos(t * 15f + i) * 0.35f * i, (5.4f - i * 0.9f) * escala, 0.42f - i * 0.05f)
                }
                b.pintar(p, intArrayOf(cs[3], Paleta.PRETO, cs[0], cs[1], cs[2], cs[3]), volume = 0.5f)
            }
        }
    }

    /** Um pedaço de gelo do tamanho de um punho. */
    private fun pedraDeGelo(p: Pincel, x: Float, y: Float, t: Float, r: Float, cs: IntArray) {
        fun forma(k: Float) = List(6) { i ->
            val a = i * Cinema.VOLTA / 6f + t * 5f
            val rr = r * k * (if (i % 2 == 0) 1f else 0.8f)
            (x + cos(a) * rr) to (y + sin(a) * rr)
        }
        p.poligono(forma(1.35f)) { _, _ -> cs[1] }
        p.poligono(forma(1f)) { xx, yy -> val f = (xx + 0.5f - x) + (yy + 0.5f - y); if (f < -r * 0.5f) Paleta.BRANCO else if (f < r * 0.35f) cs[4] else cs[3] }
    }

    /** Um estilhaço comprido: de gelo, de obsidiana em brasa ou, na besta das mandíbulas, a boca de ferro fechada. */
    private fun lasca(p: Pincel, e: Elemento, x: Float, y: Float, ux: Float, uy: Float, t: Float, cs: IntArray, escala: Float) {
        if (e == Elemento.FISICO) {
            val gira = t * 16f
            Colossos.mandibula(p, x, y, 7.5f * escala, 0.25f + 0.2f * sin(gira), false, m.ferro)
            Colossos.mandibula(p, x, y, 7.5f * escala, 0.25f + 0.2f * sin(gira), true, m.ferro)
            return
        }
        val pedra = e == Elemento.FOGO
        val longo = 13f * escala
        val meia = 3.2f * escala
        fun forma(k: Float) = listOf(
            (x + ux * 2f * k) to (y + uy * 2f * k), (x - ux * longo * 0.35f - uy * meia * k) to (y - uy * longo * 0.35f + ux * meia * k),
            (x - ux * longo - ux * (k - 1f) * 3f) to (y - uy * longo - uy * (k - 1f) * 3f), (x - ux * longo * 0.35f + uy * meia * k) to (y - uy * longo * 0.35f - ux * meia * k),
        )
        p.poligono(forma(1.5f)) { _, _ -> if (pedra) cs[2] else cs[1] }
        p.poligono(forma(1f)) { xx, yy ->
            val lado = -(xx + 0.5f - x) * uy + (yy + 0.5f - y) * ux
            if (pedra) (if (abs(lado) < 0.8f) m.obsidiana[4] else if (lado < 0f) m.obsidiana[2] else m.obsidiana[0]) else (if (abs(lado) < 0.8f) Paleta.BRANCO else if (lado < 0f) cs[4] else cs[3])
        }
        if (pedra) p.ponto((x + ux).roundToInt(), (y + uy).roundToInt(), cs[4])
    }

    /** Uma bolha que balança: a casca, o brilho e a cor no fundo. */
    fun bolha(p: Pincel, x: Float, y: Float, r: Float, t: Float, cs: IntArray) {
        val rx = r * (1f + 0.1f * sin(t * 14f))
        val ry = r * (1f - 0.1f * sin(t * 14f))
        for (yy in floor(y - ry).toInt()..(y + ry).toInt() + 1) for (xx in floor(x - rx).toInt()..(x + rx).toInt() + 1) {
            val u = (xx + 0.5f - x) / rx
            val v = (yy + 0.5f - y) / ry
            val d = sqrt(u * u + v * v)
            if (d > 1f) continue
            val brilho = (u + 0.42f) * (u + 0.42f) + (v + 0.46f) * (v + 0.46f)
            p.ponto(xx, yy, if (brilho < 0.05f) Paleta.BRANCO else if (d > 0.84f) cs[4] else if (d > 0.68f) Cor.comAlfa(cs[3], 200) else Cor.comAlfa(if (v > 0.2f) cs[2] else cs[3], 105))
        }
    }

    /** A flecha de magia: cada elemento tem a dele. */
    private fun seta(p: Pincel, e: Elemento, x: Float, y: Float, a: Float, ux: Float, uy: Float, t: Float, cs: IntArray, escala: Float) {
        when (e) {
            // A flecha de madeira com a ponta pegando fogo, ou pingando veneno.
            Elemento.FOGO, Elemento.VENENO -> {
                flecha(p, x, y, ux, uy, 21f * escala, cs)
                for (i in 0 until 3) Pedacos.um(p, Grao.de(e), x - ux * i * 3.4f + sin(t * 30f + i) * 0.8f, y - uy * i * 3.4f, -ux, -uy, 0.12f + 0.16f * i, i + (t * 20f).toInt(), cs, 1.2f * escala)
            }
            Elemento.LUA -> {
                p.traco(x - ux * 20f * escala, y - uy * 20f * escala, x, y, 1f, 2.6f, cs[3])
                p.traco(x - ux * 18f * escala, y - uy * 18f * escala, x, y, 0.6f, 1.2f, Paleta.BRANCO)
                Colossos.meiaLua(p, x - ux * 2f, y - uy * 2f, a, 7f * escala, cs)
            }
            Elemento.RAIO -> {
                val q = (t * 30f).toInt()
                val longo = 24f * escala
                Gigantes.raio(p, x - ux * longo, y - uy * longo, x, y, 2.2f * escala, q, cs, 1)
                ponta(p, x + ux, y + uy, ux, uy, 3.6f)
            }
            // Um espinho comprido, com farpas.
            Elemento.NATUREZA -> {
                val longo = 21f * escala
                p.traco(x - ux * longo, y - uy * longo, x, y, 5.6f * escala, 1.6f, cs[0])
                p.traco(x - ux * longo, y - uy * longo, x, y, 3.8f * escala, 0.7f, cs[2])
                p.traco(x - ux * longo + uy, y - uy * longo - ux, x, y, 1.4f, 0.6f, cs[3])
                for (i in 0..2) for (l in -1..1 step 2) {
                    val d = longo * (0.35f + 0.22f * i)
                    val bx = x - ux * d
                    val by = y - uy * d
                    p.traco(bx, by, bx - ux * 3f - uy * 3.6f * l, by - uy * 3f + ux * 3.6f * l, 1.8f, 0.6f, cs[3])
                }
            }
            // A seta de sombra: um rasgo preto com a beira roxa.
            else -> {
                val longo = 23f * escala
                p.traco(x - ux * longo, y - uy * longo, x, y, 0.8f, 8f * escala, cs[2])
                p.traco(x - ux * longo * 0.9f, y - uy * longo * 0.9f, x, y, 0.6f, 5.6f * escala, if (e == Elemento.TREVAS) Paleta.PRETO else cs[3])
                p.traco(x - ux * longo * 0.5f, y - uy * longo * 0.5f, x + ux, y + uy, 0.5f, 2.2f * escala, cs[4])
            }
        }
    }

    /** A cabeça de dragão feita de fogo, com o corpo de chamas atrás. */
    private fun dragaozinho(p: Pincel, x: Float, y: Float, a: Float, dir: Float, t: Float, cs: IntArray, escala: Float) {
        val esc = 0.44f * escala
        Gigantes.meteoro(p, x - cos(a) * 6f, y - sin(a) * 6f, 8f * escala, a, 44f * escala, relogio, cs)
        val giro = if (dir > 0f) a else a - PI.toFloat()
        val boca = 0.35f + 0.25f * sin(t * 30f)
        p.molde(Criaturas.MANDIBULA, cs, x, y, giro + dir * boca, esc, dir < 0f)
        p.molde(Criaturas.DRAGAO, cs, x, y, giro - dir * boca * 0.35f, esc, dir < 0f)
    }

    /** A arma do herói feita de luz, de ponta para baixo; quem não tem lâmina nem lança solta um dardo de luz. */
    private fun lanca(p: Pincel, x: Float, y: Float, a: Float, ux: Float, uy: Float, cs: IntArray, escala: Float) {
        val arma = m.u.arma
        if (arma.tipo == TipoDeArma.ESPADA || arma.tipo == TipoDeArma.LANCA) {
            val esc = (if (arma.tipo == TipoDeArma.ESPADA) 0.62f else 0.4f) * escala
            val ate = Gigantes.alcance(arma) * esc
            Gigantes.arma(p, arma, cs, x - ux * ate, y - uy * ate, a + PI.toFloat() / 2f, esc)
            return
        }
        val longo = 40f * escala
        p.traco(x - ux * longo, y - uy * longo, x, y, 1.6f, 7f * escala, cs[2])
        p.traco(x - ux * longo, y - uy * longo, x, y, 0.8f, 4.4f * escala, cs[4])
        p.traco(x - ux * longo * 0.8f, y - uy * longo * 0.8f, x + ux * 3f, y + uy * 3f, 0.6f, 2f * escala, Paleta.BRANCO)
        for (l in -1..1 step 2) p.traco(x - ux * 9f, y - uy * 9f, x - ux * 15f - uy * 6f * l, y - uy * 15f + ux * 6f * l, 3f, 0.8f, cs[3])
    }

    private fun luaQueCai(p: Pincel, e: Elemento, x: Float, y: Float, cs: IntArray, escala: Float, t: Float) {
        if (e == Elemento.TREVAS) {
            Colossos.eclipse(p, x, y, 11f * escala, t, cs)
            return
        }
        p.traco(x, y - 34f * escala, x, y, 1f, 13f * escala, Cor.comAlfa(cs[2], 120))
        p.traco(x, y - 24f * escala, x, y, 0.8f, 8f * escala, Cor.comAlfa(cs[3], 150))
        Gigantes.lua(p, x, y, 9f * escala, cs)
    }

    companion object {
        val HASTE = Cor.rgb(0xA8743C)
        private val FENO = Cor.rgb(0xE0BC58)
        private val FENO_CLARO = Cor.rgb(0xF8E4A0)
        private val FENO_SOMBRA = Cor.rgb(0xB48A38)
        private val FENO_ESCURO = Cor.rgb(0x5A3E16)
        val CORDA = Cor.rgb(0xD8B878)
        val CORDA_ESCURA = Cor.rgb(0x7A5A30)
    }
}
