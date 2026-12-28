package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.ImpactoDaUlt
import io.github.filipe00x.rpg.combate.RestoDaUlt
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.diferencaDeAngulo
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O instante em que a ult pega, pelo jeito dela ([Visual]): a forma acende inteira no chão, estoura em peças gigantes (a
 * bola de fogo, o raio que desce do alto da tela, os cristais, os espinhos, o talho) e deixa a marca. A luz de cada uma cai
 * no chão e em quem está perto.
 *
 * [topo] é o alto da vista, em pixels do mapa: de lá descem os raios e as colunas.
 */
internal class ImpactosDaUlt(private val tons: (Elemento) -> IntArray, private val relogio: () -> Float) {
    var topo = 0

    // ---- O chão --------------------------------------------------------------------------------------------

    /** A forma no chão: cheia de luz por dois quadros, depois um aro que se abre de dentro para fora. */
    fun noChao(p: Pincel, e: ImpactoDaUlt) {
        if (e.comprimento > 0f || e.raio < 2f || e.idade >= ACESO) return
        val cs = tons(e.elemento)
        val k = e.idade / ACESO
        val cheio = e.abertura >= Cinema.VOLTA - 0.01f
        val meia = e.abertura / 2f
        // O meio já se apagou até aqui; na aura, o herói fica à vista desde o começo.
        val furo = max(if (e.visual == Visual.AURA) 0.5f else 0f, Cinema.suave(Cinema.fase(k, 0.22f, 1f)))
        val claro = Cor.misturar(cs[4], Paleta.BRANCO, 0.6f)
        val ry = e.raio * ACH
        for (y in floor(e.y - ry).toInt()..ceil(e.y + ry).toInt()) {
            val gy = (y + 0.5f - e.y) / ACH
            if (gy * gy >= e.raio * e.raio) continue
            val largura = sqrt(e.raio * e.raio - gy * gy)
            for (x in floor(e.x - largura).toInt()..ceil(e.x + largura).toInt()) {
                val dx = x + 0.5f - e.x
                val d = sqrt(dx * dx + gy * gy)
                if (d > e.raio) continue
                if (!cheio && d > 2f && abs(diferencaDeAngulo(atan2(gy, dx), e.angulo)) > meia) continue
                val q = d / e.raio
                if (q < furo) continue
                p.ponto(x, y, if (k < 0.22f) (if (q > 0.9f) cs[3] else if (q > 0.72f) cs[4] else claro) else if (q > 0.95f) cs[2] else if (q > 0.8f) cs[3] else cs[4])
            }
        }
    }

    /** O que fica no chão: a terra rachada em brasa, a geada, o corte, a cova escura. */
    fun resto(p: Pincel, e: RestoDaUlt) {
        val cs = tons(e.elemento)
        val some = 1f - Cinema.fase(e.fracao, 0.6f, 1f)
        val semente = (e.x * 5f + e.y).toInt()
        when (e.visual) {
            Visual.METEORO -> cratera(p, e, cs, some, semente)
            Visual.EXPLOSAO, Visual.LAVA, Visual.COLUNA, Visual.TROVAO, Visual.SOL -> {
                mancha(p, e.x, e.y, e.raio * 0.82f, Paleta.PRETO, (105 * some).toInt(), semente)
                Gigantes.rachaduras(p, e.x, e.y, e.raio * 0.95f, Cinema.suave(Cinema.fase(e.idade, 0f, 0.16f)), 1f - e.fracao * 1.1f, cs, semente, 8, some)
            }
            Visual.ESTOURO, Visual.BASTIAO, Visual.MACHADADA -> {
                Gigantes.rachaduras(p, e.x, e.y, e.raio * 0.9f, Cinema.suave(Cinema.fase(e.idade, 0f, 0.14f)), 0.5f - e.fracao, cs, semente, 7, some)
            }
            Visual.INVERNO -> mancha(p, e.x, e.y, e.raio, cs[4], (95 * some).toInt(), semente)
            Visual.LUZ, Visual.RAIAR, Visual.FAROL, Visual.PAGINAS -> for (i in 0 until 16) {
                val a = Cinema.sorte(i, semente) * Cinema.VOLTA
                val d = e.raio * 0.85f * sqrt(Cinema.sorte(i, semente + 1))
                val x = e.x + cos(a) * d
                val y = e.y + sin(a) * d * ACH - e.idade * 22f * (0.4f + Cinema.sorte(i, semente + 2))
                if ((i + (e.idade * 10f).toInt()) % 4 != 0) Cinema.estrela(p, x.roundToInt(), y.roundToInt(), 1 + i % 2, Cor.comAlfa(cs[4], (240 * some).toInt()))
            }
            Visual.CORTE, Visual.GIRO, Visual.CEIFA -> {
                // O risco que o talho deixou na terra.
                val de = e.angulo - e.abertura / 2f
                val n = (e.raio * e.abertura).toInt().coerceAtLeast(8)
                for (i in 0..n) {
                    val a = de + e.abertura * i / n
                    val x = (e.x + cos(a) * e.raio * 0.9f).roundToInt()
                    val y = (e.y + sin(a) * e.raio * 0.9f * ACH).roundToInt()
                    p.ponto(x, y + 1, Cor.comAlfa(Paleta.PRETO, (150 * some).toInt()))
                    p.ponto(x, y, Cor.comAlfa(cs[3], (230 * some * (1f - e.fracao)).toInt()))
                }
            }
            Visual.RAIZES, Visual.ESPINHOS -> mancha(p, e.x, e.y, e.raio * 0.8f, Gigantes.TERRA[0], (110 * some).toInt(), semente)
            Visual.ABISMO -> {
                mancha(p, e.x, e.y, e.raio * 0.9f, Paleta.PRETO, (170 * some).toInt(), semente)
                Gigantes.rachaduras(p, e.x, e.y, e.raio, 1f, 0.8f - e.fracao, cs, semente, 7, some)
            }
            else -> Unit
        }
    }

    /** A cratera do meteoro: a terra queimada, a beira levantada, o fundo com a lava que pulsa e a fumaça que sobe. */
    private fun cratera(p: Pincel, e: RestoDaUlt, cs: IntArray, some: Float, semente: Int) {
        val a = (255 * some).toInt()
        val r = e.raio * 0.56f
        mancha(p, e.x, e.y, e.raio * 0.95f, Paleta.PRETO, (120 * some).toInt(), semente)
        Gigantes.rachaduras(p, e.x, e.y, e.raio * 1.1f, Cinema.suave(Cinema.fase(e.idade, 0f, 0.16f)), 1f - e.fracao, cs, semente, 10, some)
        elipse(p, e.x, e.y + 1f, r + 4f, (r + 4f) * ACH, Cor.comAlfa(Gigantes.TERRA[0], a))
        elipse(p, e.x, e.y - 1f, r + 3f, (r + 3f) * ACH, Cor.comAlfa(Gigantes.TERRA[2], a))
        elipse(p, e.x, e.y + 0.5f, r + 1f, (r + 1f) * ACH, Cor.comAlfa(Gigantes.TERRA[1], a))
        elipse(p, e.x, e.y + 1.5f, r - 1f, (r - 1f) * ACH, Cor.comAlfa(FUNDO, a))
        val pulsa = 0.8f + 0.2f * sin(relogio() * 7f)
        elipse(p, e.x, e.y + 3f, r * 0.72f, r * 0.72f * ACH, Cor.comAlfa(cs[1], a))
        elipse(p, e.x, e.y + 3f, r * 0.58f * pulsa, r * 0.58f * pulsa * ACH, Cor.comAlfa(cs[2], a))
        elipse(p, e.x, e.y + 3f, r * 0.36f * pulsa, r * 0.36f * pulsa * ACH, Cor.comAlfa(cs[3], a))
        elipse(p, e.x, e.y + 3f, r * 0.16f * pulsa, r * 0.16f * pulsa * ACH, Cor.comAlfa(cs[4], a))
        for (i in 0 until 7) {
            val vida = 1.4f
            val k = ((e.idade + vida * Cinema.sorte(i, semente + 3)) / vida) % 1f
            val x = e.x + (Cinema.sorte(i, semente + 4) - 0.5f) * r * 1.3f + sin(k * 5f + i) * 3f
            p.circuloCheio(x.roundToInt(), (e.y - 2f - k * 42f).roundToInt(), 2 + (k * 6f).toInt(), Cor.comAlfa(FUMACA, (150 * (1f - k) * some).toInt()))
        }
    }

    /** Uma mancha chapada no chão, de beira irregular. */
    private fun mancha(p: Pincel, x: Float, y: Float, raio: Float, cor: Int, alfa: Int, semente: Int) {
        if (alfa <= 3 || raio < 2f) return
        val c = Cor.comAlfa(cor, alfa)
        for (yy in floor(y - raio * ACH).toInt()..ceil(y + raio * ACH).toInt()) for (xx in floor(x - raio).toInt()..ceil(x + raio).toInt()) {
            val dx = xx + 0.5f - x
            val dy = (yy + 0.5f - y) / ACH
            val a = atan2(dy, dx)
            val beira = raio * (0.86f + 0.09f * sin(a * 7f + semente) + 0.06f * sin(a * 13f - semente))
            if (dx * dx + dy * dy <= beira * beira) p.ponto(xx, yy, c)
        }
    }

    // ---- Por cima de todos ---------------------------------------------------------------------------------

    fun porCima(p: Pincel, e: ImpactoDaUlt) {
        if (e.comprimento > 0f) return
        val cs = tons(e.elemento)
        val t = e.idade
        val semente = (e.x * 7f + e.y * 13f).toInt()
        val r = e.raio
        when (e.visual) {
            Visual.EXPLOSAO -> {
                Gigantes.explosao(p, e.x, e.y, r, t, cs, semente)
                Gigantes.pedras(p, e.x, e.y, r * 0.7f, t, cs, semente, if (e.forte) 11 else 4)
                fagulhas(p, e, cs, semente, if (e.forte) 22 else 8)
            }
            Visual.COLUNA -> {
                val meia = r * 0.62f * Cinema.suave(Cinema.fase(t, 0f, 0.07f)) * (1f - Cinema.acelera(Cinema.fase(t, 0.3f, 0.62f)))
                Gigantes.explosao(p, e.x, e.y, r * 0.95f, t - 0.05f, cs, semente)
                Gigantes.coluna(p, e.x, topo, e.y, meia, t, cs)
                fagulhas(p, e, cs, semente, 26)
            }
            Visual.LAVA -> {
                Gigantes.pedras(p, e.x, e.y, r * 0.8f, t, cs, semente, 12)
                for (i in 0 until 8) {
                    val a = i * Cinema.VOLTA / 8f + 0.3f
                    val d = r * (0.5f + 0.42f * Cinema.sorte(i, semente))
                    geiser(p, e.x + cos(a) * d, e.y + sin(a) * d * ACH, 26f + 34f * Cinema.sorte(i, semente + 1), t - 0.05f * i * 0.7f, cs, semente + i)
                }
                fagulhas(p, e, cs, semente, 20)
            }
            Visual.TROVAO -> {
                val pulso = when {
                    t < 0.07f -> 0
                    t in 0.1f..0.15f -> 1
                    t in 0.21f..0.25f -> 2
                    else -> -1
                }
                if (pulso >= 0) {
                    Gigantes.raio(p, e.x + (Cinema.sorte(semente, pulso) - 0.5f) * 50f, topo.toFloat(), e.x, e.y, if (pulso == 0) 6f else 3.4f, semente + pulso * 13, cs, if (pulso == 0) 6 else 3)
                    Gigantes.estrelao(p, e.x, e.y - 3f, r * (0.75f - 0.15f * pulso), 9, pulso.toFloat(), Paleta.BRANCO, cs[3])
                }
                // A corrente que corre pelo chão até a beira.
                if (t < 0.42f && (t * 30f).toInt() % 2 == 0) for (i in 0 until 6) {
                    val a = i * Cinema.VOLTA / 6f + Cinema.sorte(i, (t * 30f).toInt())
                    Gigantes.raio(p, e.x + cos(a) * r * 0.2f, e.y + sin(a) * r * 0.2f * ACH, e.x + cos(a) * r, e.y + sin(a) * r * ACH, 1f, semente + i + (t * 30f).toInt(), cs, 0)
                }
                Gigantes.pedras(p, e.x, e.y, r * 0.7f, t, cs, semente, 7)
                fagulhas(p, e, cs, semente, 16)
            }
            Visual.LUZ -> {
                val meia = r * 0.42f * Cinema.suave(Cinema.fase(t, 0f, 0.06f)) * (1f - Cinema.acelera(Cinema.fase(t, 0.2f, 0.5f)))
                Gigantes.coluna(p, e.x, topo, e.y, meia, t, cs)
                if (t < 0.13f) Gigantes.estrelao(p, e.x, e.y - 6f, r * (1.3f - t * 3f), 8, 0.2f, Paleta.BRANCO, cs[4])
                fagulhas(p, e, cs, semente, 24)
            }
            Visual.INVERNO -> fagulhas(p, e, cs, semente, 24)
            Visual.ESPINHOS, Visual.RAIZES -> {
                Gigantes.poeirao(p, e.x, e.y, r * 0.9f, t, 0.55f, Gigantes.POEIRA, semente)
                Gigantes.pedras(p, e.x, e.y, r * 0.6f, t, cs, semente, 6, 0.8f)
            }
            Visual.ESTOURO, Visual.BASTIAO -> {
                if (t < 0.06f) Gigantes.estrelao(p, e.x, e.y - 5f, r * 0.9f, 10, 0.3f, Paleta.BRANCO, cs[4])
                Gigantes.poeirao(p, e.x, e.y, r * 1.1f, t, 0.7f, Gigantes.POEIRA, semente, 16)
                Gigantes.pedras(p, e.x, e.y, r * 0.7f, t, cs, semente, if (e.forte) 12 else 5)
            }
            Visual.ABISMO -> {
                // A cova se fecha num ponto e devolve tudo de uma vez.
                val fecha = Cinema.fase(t, 0f, 0.09f)
                if (fecha < 1f) {
                    elipse(p, e.x, e.y - 8f, r * (1f - fecha * 0.8f), r * (1f - fecha * 0.8f) * 0.9f, cs[3])
                    elipse(p, e.x, e.y - 8f, r * (1f - fecha * 0.8f) - 2f, r * (1f - fecha * 0.8f) * 0.9f - 2f, Paleta.PRETO)
                } else {
                    if (t < 0.17f) Gigantes.estrelao(p, e.x, e.y - 8f, r * 1.35f, 12, 0.4f, Paleta.BRANCO, cs[3])
                    Gigantes.explosao(p, e.x, e.y, r * 0.95f, t - 0.08f, cs, semente)
                }
                fagulhas(p, e, cs, semente, 20)
            }
            Visual.GIRO, Visual.CEIFA -> {
                val k = t / 0.3f
                if (k < 1f) {
                    val de = (if (e.angulo < 0f) -1f else 1f)
                    val ate = Cinema.suave(Cinema.fase(k, 0f, 0.65f))
                    Gigantes.talho(p, e.x, e.y - 7f, r * 1.05f, r * 1.05f * 0.62f, -2.6f, -2.6f + de * 6.1f, r * 0.34f, cs, Cinema.fase(k, 0.35f, 1f), ate)
                }
                Gigantes.poeirao(p, e.x, e.y, r, t, 0.5f, Gigantes.POEIRA, semente)
            }
            Visual.CORTE -> {
                val k = t / 0.36f
                if (k < 1f) {
                    val vira = if (cos(e.angulo) < 0f) -1f else 1f
                    val a = atan2(sin(e.angulo) * ACH, cos(e.angulo))
                    Gigantes.talho(
                        p, e.x, e.y - 8f, r * 1.08f, r * 1.08f * 0.8f, a - vira * 1.7f, a + vira * 1.7f, r * 0.42f, cs,
                        Cinema.fase(k, 0.4f, 1f), Cinema.suave(Cinema.fase(k, 0f, 0.4f)),
                    )
                }
                fagulhas(p, e, cs, semente, 16)
            }
            Visual.RAIAR, Visual.SOL -> {
                val k = 1f - Cinema.fase(t, 0.35f, 0.75f)
                if (k > 0f) for (i in 0 until 12) {
                    val a = t * 1.6f + i * Cinema.VOLTA / 12f
                    val d0 = r * 0.35f
                    val d1 = r * (if (i % 2 == 0) 1.25f else 0.95f) * Cinema.suave(Cinema.fase(t, 0f, 0.12f))
                    p.traco(e.x + cos(a) * d0, e.y - 8f + sin(a) * d0 * ACH, e.x + cos(a) * d1, e.y - 8f + sin(a) * d1 * ACH, 7f * k, 1f, cs[3])
                    p.traco(e.x + cos(a) * d0, e.y - 8f + sin(a) * d0 * ACH, e.x + cos(a) * d1 * 0.9f, e.y - 8f + sin(a) * d1 * 0.9f * ACH, 3f * k, 0.8f, Paleta.BRANCO)
                }
                fagulhas(p, e, cs, semente, 22)
            }
            Visual.AURA -> fagulhas(p, e, cs, semente, 14)
            else -> {
                if (t < 0.07f && r > 6f) Gigantes.estrelao(p, e.x, e.y - 6f, min(r, 30f) * (if (e.forte) 1f else 0.7f), 8, semente * 0.3f, Paleta.BRANCO, cs[3])
                fagulhas(p, e, cs, semente, if (e.forte) 14 else 6)
            }
        }
        choque(p, e, cs)
    }

    /** A onda de choque: sai da beira da forma, grossa, e afina até sumir. */
    private fun choque(p: Pincel, e: ImpactoDaUlt, cs: IntArray) {
        val k = e.idade / CHOQUE
        if (k >= 1f || e.raio < 4f) return
        val r = e.raio * (if (e.forte) 0.9f + 0.65f * Cinema.suave(k) else 0.6f + 0.7f * Cinema.suave(k))
        val g = (if (e.forte) 5f else 3f) * (1f - k)
        val cheio = e.abertura >= Cinema.VOLTA - 0.01f
        val n = (r * e.abertura * 1.1f).toInt().coerceIn(12, 420)
        val de = e.angulo - e.abertura / 2f
        for (i in 0..n) {
            val a = (if (cheio) 0f else de) + e.abertura * i / n
            val x = e.x + cos(a) * r
            val y = e.y + sin(a) * r * ACH
            val alto = max(1, (g * (0.6f + 0.4f * abs(sin(a)))).roundToInt())
            p.linhaV(x.roundToInt(), y.roundToInt() - alto / 2, alto, if (k < 0.5f) cs[4] else cs[3])
            if (g > 2.5f) p.ponto(x.roundToInt(), y.roundToInt() - alto / 2, Paleta.BRANCO)
        }
    }

    /** As fagulhas que voam alto, com a cauda, e caem (as do fogo e as da luz sobem). */
    private fun fagulhas(p: Pincel, e: ImpactoDaUlt, cs: IntArray, semente: Int, quantas: Int) {
        val t = e.idade
        val leve = e.elemento == Elemento.FOGO || e.elemento == Elemento.LUZ || e.elemento == Elemento.TREVAS
        val cheio = e.abertura >= Cinema.VOLTA - 0.01f
        for (i in 0 until quantas) {
            val vida = 0.4f + 0.65f * Cinema.sorte(i, semente + 21)
            if (t >= vida) continue
            val a = if (cheio) Cinema.sorte(i, semente + 22) * Cinema.VOLTA else e.angulo + (Cinema.sorte(i, semente + 22) - 0.5f) * e.abertura
            val v = (e.raio * 1.5f + 34f) * (0.4f + Cinema.sorte(i, semente + 23))
            val sobe = 50f + 100f * Cinema.sorte(i, semente + 24)
            val peso = if (leve) 40f else 250f
            fun em(s: Float): Pair<Float, Float> {
                val d = e.raio * 0.2f + v * s * (1f - 0.4f * s / vida)
                return (e.x + cos(a) * d) to (e.y + sin(a) * d * ACH - 4f - max(-3f, sobe * s - peso * s * s))
            }
            val (x, y) = em(t)
            val (x0, y0) = em(max(0f, t - 0.045f))
            val k = t / vida
            p.traco(x0, y0, x, y, 0.8f, if (k < 0.5f) 2.2f else 1f, if (k < 0.35f) cs[4] else if (k < 0.7f) cs[3] else cs[2])
            if (k < 0.45f) p.ponto(x.roundToInt(), y.roundToInt(), Paleta.BRANCO)
        }
    }

    /**
     * Um jorro de lava de [alto] px: a poça ferve, os fios sobem juntos, se abrem no alto e caem em gotas; quando a força
     * acaba, o pé do jorro sai do chão e cai com o resto.
     */
    fun geiser(p: Pincel, x: Float, y: Float, alto: Float, t: Float, cs: IntArray, semente: Int) {
        if (t < 0f || t > JORRO) return
        val poca = Cinema.suave(Cinema.fase(t, 0f, 0.1f)) * (1f - Cinema.fase(t, JORRO - 0.28f, JORRO))
        for ((r, cor) in arrayOf(9f to cs[1], 7.4f to cs[2], 5f to cs[3], 2.4f to cs[4])) elipse(p, x, y, r * poca, r * poca * ACH, cor)
        // Uma parábola por fio: chega ao alto em SOBE segundos.
        val peso = 2f * alto / (SOBE * SOBE)
        val cedo = max(0f, t - JORRA)
        val tarde = min(t, SOBE * 2.1f)
        if (cedo >= tarde) return
        val passo = 0.028f
        for (camada in 0..2) for (f in 0 until FIOS) {
            val abre = (f - (FIOS - 1) / 2f) * 15f + (Cinema.sorte(f, semente) - 0.5f) * 12f
            val forca = 0.72f + 0.42f * Cinema.sorte(f, semente + 1)
            var s = cedo
            var px = 0f
            var py = 0f
            var primeiro = true
            while (true) {
                val gx = x + abre * s * (0.55f + 1.5f * s)
                val gy = y - (peso * SOBE * forca * s - 0.5f * peso * s * s)
                if (!primeiro) {
                    val velho = s / (SOBE * 2.1f)
                    val g = (4.6f * (1f - velho) + 1.2f) * (0.75f + 0.4f * Cinema.sorte(f, semente + 2))
                    when (camada) {
                        0 -> p.traco(px, py, gx, gy, g + 2.2f, g + 2.2f, cs[1])
                        1 -> p.traco(px, py, gx, gy, g, g, if (velho < 0.62f) cs[2] else Cor.misturar(cs[1], cs[2], 0.6f))
                        else -> if (velho < 0.66f) p.traco(px - 0.4f, py, gx - 0.4f, gy, g * 0.5f, g * 0.42f, if (velho < 0.3f) cs[4] else cs[3])
                    }
                }
                if (gy > y + 1f && s > SOBE) break
                primeiro = false
                px = gx
                py = gy
                if (s >= tarde) break
                s = min(tarde, s + passo)
            }
            // A gota que se solta na ponta do fio.
            if (camada == 2 && t < SOBE * 2f) {
                p.circuloCheio(px.roundToInt(), py.roundToInt(), 2, cs[2])
                p.ponto(px.roundToInt(), py.roundToInt() - 1, cs[4])
                val q = t * (1.12f + 0.1f * f)
                val gx = x + abre * q * (0.7f + 1.9f * q)
                val gy = y - (peso * SOBE * (forca + 0.12f) * q - 0.5f * peso * q * q)
                if (gy < y) p.circuloCheio(gx.roundToInt(), gy.roundToInt(), 1, cs[3])
            }
        }
    }

    /**
     * Os cristais (ou, com [espinhos], os espinhos; com [raizes], as raízes) que brotam em volta de ([x], [y]) quando a onda
     * passa por eles, ficam em pé e, nos últimos instantes antes de [fim], se quebram (ou voltam para a terra).
     */
    fun brotam(p: Pincel, x: Float, y: Float, raio: Float, idade: Float, fim: Float, cs: IntArray, semente: Int, jeito: Broto, quantos: Int = (raio * 0.36f).toInt().coerceIn(6, 20), metade: Int = 0) {
        val some = Cinema.fase(idade, fim - 0.28f, fim)
        val lugares = List(quantos) { i ->
            val a = (i + 0.8f * Cinema.sorte(i, semente)) * Cinema.VOLTA * 0.618f
            val d = raio * (0.18f + 0.78f * sqrt((i + 0.5f) / quantos))
            floatArrayOf(x + cos(a) * d, y + sin(a) * d * ACH, d, cos(a))
        }
        for ((i, l) in lugares.withIndex().sortedBy { it.value[1] }) {
            if (metade != 0 && (l[1] < y) != (metade < 0)) continue
            val nasce = l[2] / raio * 0.13f
            val k = Cinema.fase(idade, nasce, nasce + 0.16f)
            if (k <= 0f) continue
            val cresce = if (k >= 1f) 1f else Cinema.mola(k)
            val sorte = Cinema.sorte(i, semente + 2)
            val beira = l[2] / raio
            when (jeito) {
                Broto.CRISTAL -> {
                    val alto = (15f + 30f * sorte) * (1.15f - 0.4f * beira)
                    if (some <= 0f) {
                        Gigantes.cristal(p, l[0] + l[3] * 5f, l[1] + 1f, alto * 0.5f, 7f, l[3] * 9f, cresce, cs)
                        Gigantes.cristal(p, l[0], l[1], alto, 9f + 4f * sorte, l[3] * 8f * beira, cresce, cs)
                    } else {
                        for (c in 0 until 5) {
                            val b = c * 1.3f + i
                            val d = 16f * some
                            val cx = l[0] + cos(b) * d
                            val cy = l[1] - alto * 0.5f + sin(b) * d + 26f * some * some
                            p.traco(cx, cy, cx + cos(b * 2f) * 3f, cy + sin(b * 2f) * 3f, 2.4f * (1f - some) + 0.6f, 0.8f, if (c % 2 == 0) cs[4] else cs[3])
                        }
                    }
                }
                Broto.ESPINHO -> Gigantes.espinho(p, l[0], l[1], (18f + 30f * sorte) * (1.2f - 0.45f * beira), 8f + 4f * sorte, l[3] * (8f + 10f * sorte), cresce * (1f - some), cs)
                Broto.RAIZ -> Gigantes.espinho(p, l[0], l[1], (20f + 24f * sorte), 9f + 4f * sorte, -l[3] * (22f + 10f * sorte), cresce * (1f - some), cs, farpas = false)
            }
        }
    }

    enum class Broto { CRISTAL, ESPINHO, RAIZ }

    fun elipse(p: Pincel, x: Float, y: Float, rx: Float, ry: Float, cor: Int) {
        if (rx < 1f || ry < 1f) return
        for (yy in floor(y - ry).toInt()..ceil(y + ry).toInt()) {
            val f = (yy + 0.5f - y) / ry
            if (f * f >= 1f) continue
            val m = rx * sqrt(1f - f * f)
            p.linhaH((x - m).roundToInt(), yy, (2f * m).roundToInt(), cor)
        }
    }

    // ---- A luz ---------------------------------------------------------------------------------------------

    /** A luz do impacto no chão e em quem está perto. */
    fun luz(l: CamadaDeLuz, e: ImpactoDaUlt) {
        val cs = tons(e.elemento)
        val k = 1f - Cinema.fase(e.idade, 0.08f, 0.75f)
        if (k <= 0f) return
        if (e.comprimento > 0f) {
            val ate = min(e.comprimento, if (e.velocidade > 0f) e.velocidade * e.idade else e.comprimento)
            var d = 0f
            while (d <= ate) {
                l.luz(e.x + cos(e.angulo) * d, e.y + sin(e.angulo) * d * ACH, 34f, cs[3], 0.8f * k, 0.3f)
                d += 26f
            }
            return
        }
        // Um cone comprido acende o meio dele, e não a tela toda.
        val adiante = if (e.abertura < Cinema.VOLTA * 0.6f) min(e.raio * 0.45f, 36f) else 0f
        val raio = min(e.raio * (if (e.forte) 2.6f else 1.9f) + 14f, CLAREIA)
        l.luz(e.x + cos(e.angulo) * adiante, e.y + sin(e.angulo) * adiante * ACH - 6f, raio, cs[3], k, if (e.forte) 0.55f else 0.3f)
    }

    private companion object {
        const val ACH = 0.7f

        /** O jorro de lava: segundos dele todo, dos fios saindo do chão e de um fio até o alto; e quantos fios. */
        const val JORRO = 0.95f
        const val JORRA = 0.34f
        const val SOBE = 0.27f
        const val FIOS = 5

        /** O mais longe que a luz de um impacto chega, em pixels do mapa. */
        const val CLAREIA = 118f

        /** Segundos da forma acesa no chão e da onda de choque. */
        const val ACESO = 0.24f
        const val CHOQUE = 0.34f

        val FUNDO = Cor.rgb(0x1C1216)
        val FUMACA = Cor.rgb(0x5A5460)
    }
}
