package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.Reforco
import io.github.filipe00x.rpg.combate.UltsDoHeroi
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Os reforços das ults em volta do herói, enquanto duram: as espadas que giram, a redoma, os escudos, as escamas, a pérola,
 * o bando de corvos, as chamas da fúria. O que passa por trás dele é desenhado com o chão ([noChao]); o que passa pela
 * frente, por cima de todos ([porCima]). Nada tapa o herói: tudo roda em volta.
 */
internal class ReforcosDaUlt(private val m: MesaDaUlt) {
    private val u get() = m.u
    private val h get() = m.h
    private val relogio get() = m.relogio

    /** O maior tempo que cada reforço teve desta vez: para saber a idade dele e o arco do tempo que falta. */
    private val totais = FloatArray(Reforco.entries.size)

    /** Um reforço aceso agora: as cores dele, o quanto já chegou (0 a 1, e volta a 0 no fim) e a parte do tempo que falta. */
    private inline fun acesos(faz: (Reforco, IntArray, Float, Float) -> Unit) {
        for (r in Reforco.entries) {
            val falta = u.falta(r)
            if (falta <= 0f) {
                totais[r.ordinal] = 0f
                continue
            }
            if (falta > totais[r.ordinal]) totais[r.ordinal] = falta
            val idade = totais[r.ordinal] - falta
            val k = Cinema.suave(Cinema.fase(idade, 0.08f, 0.4f)) * (falta / 0.35f).coerceIn(0f, 1f)
            faz(r, coresDo(r), k, falta / totais[r.ordinal])
        }
    }

    /** As cores de cada reforço: as da ult, menos nos que vêm de outro elemento. */
    private fun coresDo(r: Reforco): IntArray = when (r) {
        Reforco.FURIA_IMORTAL, Reforco.FRENESI -> CoresDaUlt.SANGUE
        Reforco.FURIA_DO_SOL, Reforco.SOL_INVICTO, Reforco.MILAGRE, Reforco.TRILHA -> CoresDaUlt.LUZ
        Reforco.MIRA_DO_DRAGAO -> CoresDaUlt.FOGO
        Reforco.MURALHA -> CoresDaUlt.LUA
        Reforco.CASCA -> CoresDaUlt.NATUREZA
        Reforco.COURACA, Reforco.CORVOS, Reforco.SOMBRA, Reforco.NEVOA -> CoresDaUlt.TREVAS
        Reforco.GRITO -> CoresDaUlt.SANGUE
        Reforco.PRECE -> CoresDaUlt.LUZ
        Reforco.GUARDA_ALTA, Reforco.LANCAS, Reforco.FORTALEZA -> m.tons(Elemento.FISICO)
        else -> m.cores
    }

    // ---- Atrás do herói -------------------------------------------------------------------------------------

    fun noChao(p: Pincel) {
        val hx = h.x
        val hy = h.y - u.alturaDoHeroi
        acesos { r, cs, k, resta ->
            if (r != Reforco.TRILHA && r != Reforco.SUMIDO) tempo(p, cs, resta, u.falta(r))
            when (r) {
                Reforco.FURIA_IMORTAL -> Colossos.chamas(p, hx, hy + 4f, 17f * k, 46f * k, relogio, cs, 3)
                Reforco.FRENESI -> Colossos.chamas(p, hx, hy + 4f, 15f * k, 38f * k, relogio * 1.3f, cs, 5)
                Reforco.FURIA_DO_SOL -> {
                    Colossos.fachos(p, hx, hy - 14f, 5f, 34f * k, 10, relogio * 0.8f, Cor.comAlfa(cs[3], 105))
                    Colossos.chamas(p, hx, hy + 4f, 15f * k, 38f * k, relogio, cs, 7)
                }
                Reforco.COURACA -> Colossos.chamas(p, hx, hy + 4f, 15f * k, 40f * k, relogio * 0.8f, cs, 2)
                Reforco.CASCA -> raizes(p, hx, hy, cs, k, atras = true)
                Reforco.MILAGRE -> Cinema.circulo(p, hx.roundToInt(), h.y.roundToInt(), 15f, ACH, relogio, k * 0.6f, Cor.comAlfa(cs[4], 170), Cor.comAlfa(cs[3], 120), 8)
                // A raiva do grito de guerra: labaredas vermelhas, baixas, que não tapam a luta.
                Reforco.GRITO -> p.brilhando(0.2f) { Colossos.chamas(p, hx, hy + 3f, 12f * k, 25f * k, relogio * 1.1f, cs, 4) }
                Reforco.PRECE -> {
                    Colossos.fachos(p, hx, hy - 12f, 5f, 27f * k, 9, relogio * 0.7f, Cor.comAlfa(cs[3], 105))
                    Cinema.circulo(p, hx.roundToInt(), h.y.roundToInt(), 16f, ACH, relogio, k, Cor.comAlfa(cs[4], 200), Cor.comAlfa(cs[3], 140), 5)
                }
                Reforco.SOMBRA -> p.brilhando(0f) { Colossos.chamas(p, hx, hy + 4f, 12f * k, 27f * k, relogio * 0.6f, cs, 6) }
                Reforco.NEVOA -> nevoa(p, hx, hy, cs, k, atras = true)
                Reforco.FORTALEZA -> muro(p, k, atras = true)
                else -> Unit
            }
            roda(p, r, hx, hy, cs, k, atras = true)
        }
    }

    /** O anel aos pés, com o arco do tempo que falta; no último segundo, ele pisca. */
    private fun tempo(p: Pincel, cs: IntArray, resta: Float, falta: Float) {
        if (falta < 1f && (relogio * 10f).toInt() % 2 == 0) return
        val n = 64
        for (i in 0 until n) {
            val a = -PI.toFloat() / 2f + i * Cinema.VOLTA / n
            val x = (h.x + cos(a) * 14f).roundToInt()
            val y = (h.y + sin(a) * 14f * ACH).roundToInt()
            p.ponto(x, y + 1, Cor.comAlfa(Paleta.PRETO, 110))
            p.ponto(x, y, if (i <= n * resta) cs[4] else Cor.comAlfa(cs[2], 130))
        }
    }

    // ---- Na frente de todos ---------------------------------------------------------------------------------

    fun porCima(p: Pincel) {
        val hx = h.x
        val hy = h.y - u.alturaDoHeroi
        val frente = m.lado
        acesos { r, cs, k, _ ->
            when (r) {
                Reforco.FURIA_IMORTAL, Reforco.FURIA_DO_SOL, Reforco.FRENESI -> {
                    // As línguas da frente ficam baixas, nos pés.
                    Colossos.chamas(p, hx, hy + 6f, 13f * k, 10f * k, relogio, cs, 11)
                    if (r == Reforco.FRENESI) garra(p, hx, hy, cs)
                }
                Reforco.MIRA_DO_DRAGAO -> {
                    m.batalha.alvo?.takeIf { it.vivo }?.let { a ->
                        Colossos.reticulo(p, a.x, a.y - 8f - a.altura, a.raio + 12f, relogio * 2f, cs, k)
                        val pisca = if (relogio % 2.3f > 2.2f) 0.1f else 1f
                        val d = atan2(a.y - hy + 40f, a.x - hx)
                        Colossos.olho(p, hx, hy - 42f, 17f, k * pisca, cos(d) * 0.8f, sin(d) * 0.8f, cs)
                    }
                }
                Reforco.BASTIAO -> Colossos.redoma(p, hx, hy - 4f, 25f * (0.7f + 0.3f * k), 35f * (0.7f + 0.3f * k), relogio, cs, k)
                Reforco.SOL_INVICTO, Reforco.GUARDA -> {
                    val x = hx + frente * 14f
                    val y = hy - 10f
                    if (r == Reforco.SOL_INVICTO) Colossos.fachos(p, x, y, 8f, 25f * k, 12, relogio * 1.5f, Cor.comAlfa(cs[3], 150))
                    Gigantes.escudo(p, u.arma, cs, x, y, (if (r == Reforco.SOL_INVICTO) 0.62f else 0.5f) * k, alfa = 0.9f)
                }
                Reforco.CASCA -> raizes(p, hx, hy, cs, k, atras = false)
                Reforco.MILAGRE -> {
                    Cinema.anel(p, hx.roundToInt(), (hy - 29f).roundToInt(), 8f * k, 2.8f * k, 1.4f, cs[4])
                    val a = relogio * 3f
                    Cinema.estrela(p, (hx + cos(a) * 8f).roundToInt(), (hy - 29f + sin(a) * 2.8f).roundToInt(), 1, cs[4])
                }
                Reforco.PEROLA -> perola(p, cs, k)
                Reforco.SUMIDO -> Gigantes.poeirao(p, h.x, h.y, 13f, (relogio * 1.1f) % 0.6f, 0.6f, FUMACA, (relogio * 1.1f / 0.6f).toInt(), 6)
                Reforco.GUARDA_ALTA -> guarda(p, hx, hy, cs, k)
                Reforco.GRITO -> p.brilhando(0.2f) { Colossos.chamas(p, hx, hy + 5f, 11f * k, 7f * k, relogio, cs, 12) }
                Reforco.PRECE -> sobem(p, Grao.LUZ, hx, hy, cs, k, 9)
                Reforco.SOMBRA -> p.brilhando(0f) { sobem(p, Grao.SOMBRA, hx, hy, cs, k, 8) }
                Reforco.NEVOA -> nevoa(p, hx, hy, cs, k, atras = false)
                Reforco.FORTALEZA -> muro(p, k, atras = false)
                else -> Unit
            }
            roda(p, r, hx, hy, cs, k, atras = false)
        }
    }

    // ---- O que gira em volta --------------------------------------------------------------------------------

    /** As peças que dão a volta no herói: a metade de trás ([atras]) passa por baixo dele, a da frente por cima. */
    private fun roda(p: Pincel, r: Reforco, hx: Float, hy: Float, cs: IntArray, k: Float, atras: Boolean) {
        val (n, giro) = when (r) {
            Reforco.RIPOSTA -> 3 to 2.4f
            Reforco.BASTIAO -> 3 to 1.8f
            Reforco.MURALHA -> 5 to 1.6f
            Reforco.ESPELHO -> 9 to 2.6f
            Reforco.COURACA -> 7 to -2.2f
            Reforco.CORVOS -> 6 to 2.4f
            Reforco.CASCA -> 6 to 1.4f
            Reforco.LANCAS -> 7 to 0f
            else -> return
        }
        val ataca = if (r == Reforco.CORVOS) u.corvoEm?.takeIf { it.vivo && u.corvoHa < 0.25f } else null
        for (i in 0 until n) {
            val a = relogio * giro + i * Cinema.VOLTA / n
            val s = sin(a)
            if ((s < 0f) != atras) continue
            val c = cos(a)
            when (r) {
                Reforco.RIPOSTA -> Gigantes.arma(p, u.arma, cs, hx + c * 25f * k, hy + 2f + s * 11f, c * 0.25f, 0.33f * k, c > 0f)
                // As lanças cravadas em volta, de ponta para fora.
                Reforco.LANCAS -> lancaCravada(p, h.x + c * 12f, h.y + s * 8f, c, s, k, (i + (relogio * 9f).toInt()) % n == 0)
                Reforco.BASTIAO, Reforco.MURALHA -> Gigantes.escudo(p, u.arma, cs, hx + c * 25f * k, hy - 10f + s * 10f, (if (r == Reforco.BASTIAO) 0.42f else 0.4f) * k)
                Reforco.ESPELHO, Reforco.COURACA -> Colossos.escama(
                    p, hx + c * 21f * k, hy - 12f + s * 8f + 9f * sin(i * 2.3f), 4.2f, cs, (i + (relogio * 10f).toInt()) % n == 0,
                )
                Reforco.CASCA -> {
                    val x = hx + c * 20f * k
                    val y = hy - 14f + s * 8f + 6f * sin(i * 1.9f + relogio)
                    p.traco(x - 3f, y + 1f, x, y, 0.8f, 3.4f, cs[2])
                    p.traco(x, y, x + 3f, y - 1f, 3.4f, 0.8f, cs[3])
                }
                else -> {
                    var x = hx + c * 31f * k
                    var y = hy - 22f + s * 17f + sin(relogio * 6f + i) * 2f
                    // O corvo que ataca mergulha no monstro.
                    if (i == 0 && ataca != null) {
                        val q = Cinema.suave(u.corvoHa / 0.25f)
                        x += (ataca.x - x) * q
                        y += (ataca.y - 8f - ataca.altura - y) * q
                    }
                    Colossos.corvo(p, x, y, if (s > 0f) -1f else 1f, sin(relogio * 20f + i * 1.3f), 0.34f, m.negro, k)
                }
            }
        }
    }

    /** Uma lança cravada em ([x], [y]), inclinada para fora; [luz] = o brilho está na ponta dela. */
    private fun lancaCravada(p: Pincel, x: Float, y: Float, c: Float, s: Float, k: Float, luz: Boolean) = p.brilhando(0f) {
        val longo = 27f * k
        val dx = c * 0.8f
        val dy = -0.72f + s * 0.12f
        val n = kotlin.math.sqrt(dx * dx + dy * dy)
        val ux = dx / n
        val uy = dy / n
        val px = x + ux * longo
        val py = y + uy * longo
        p.linhaH(x.roundToInt() - 2, y.roundToInt() + 1, 5, Cor.comAlfa(Paleta.PRETO, 90))
        p.traco(x, y, px, py, 3.4f, 3.4f, Paleta.CONTORNO)
        p.traco(x, y, px, py, 1.6f, 1.6f, ObjetosNoAr.HASTE)
        // A folha de aço: larga no meio, fina na ponta, com a luz de um lado só.
        p.traco(px - ux, py - uy, px + ux * 9f, py + uy * 9f, 6.4f, 1.6f, Paleta.CONTORNO)
        p.traco(px, py, px + ux * 8f, py + uy * 8f, 4f, 0.7f, m.ferro[3])
        p.traco(px - uy * 0.9f, py + ux * 0.9f, px + ux * 7f, py + uy * 7f, 1.2f, 0.6f, m.ferro[4])
        p.traco(px - ux * 2f, py - uy * 2f, px - ux * 0.4f, py - uy * 0.4f, 3.6f, 3.6f, HabilidadesNaTela.LATAO)
        if (luz && k > 0.9f) Cinema.estrela(p, (px + ux * 8f).roundToInt(), (py + uy * 8f).roundToInt(), 3, m.ferro[4])
    }

    /** A guarda alta: o arco de aço na frente do herói, com o brilho que corre por ele. */
    private fun guarda(p: Pincel, hx: Float, hy: Float, cs: IntArray, k: Float) = p.brilhando(0f) {
        val a = if (m.lado > 0f) 0f else PI.toFloat()
        val r = 17f + sin(relogio * 7f)
        for (i in 0..1) p.arco(hx + m.lado * 2f, hy - 11f, r - i * 4f, (r - i * 4f) * 1.12f, (if (i == 0) 3.6f else 1.6f) * k, a, 1.05f, cs[if (i == 0) 3 else 4])
        val f = (relogio * 1.4f) % 1f
        val b = a + m.lado * (f * 2f - 1f) * 0.9f
        Cinema.estrela(p, (hx + m.lado * 2f + cos(b) * r).roundToInt(), (hy - 11f + sin(b) * r * 1.12f).roundToInt(), 3, cs[4])
    }

    /** A fortaleza: um anel de ameias de pedra que sobe do chão em volta do herói. */
    private fun muro(p: Pincel, k: Float, atras: Boolean) = p.brilhando(0f) {
        val n = 10
        val lugares = (0 until n).map { it * Cinema.VOLTA / n + 0.31f }.filter { (sin(it) < 0f) == atras }.sortedBy { sin(it) }
        for (a in lugares) {
            val x = (h.x + cos(a) * 17f).roundToInt()
            val y = (h.y + sin(a) * 12f).roundToInt() + 2
            val alto = (11f * k).roundToInt()
            if (alto < 2) continue
            p.retangulo(x - 4, y - alto, 9, alto, Gigantes.PEDRA_FUNDA)
            p.retangulo(x - 3, y - alto + 1, 7, alto - 2, Gigantes.PEDRA)
            p.retangulo(x - 3, y - alto + 1, 7, 2, Gigantes.PEDRA_CLARA)
            if (alto > 7) p.linhaH(x - 3, y - alto / 2 + 1, 7, Gigantes.PEDRA_FUNDA)
            if (alto > 7) p.ponto(x, y - alto / 2 + 2, Gigantes.PEDRA_FUNDA)
        }
    }

    /** A névoa em que o herói vira: bolotas que dão a volta nele, umas atrás, outras na frente. */
    private fun nevoa(p: Pincel, hx: Float, hy: Float, cs: IntArray, k: Float, atras: Boolean) = p.brilhando(0f) {
        bolotas.limpar()
        for (i in 0 until 13) {
            val a = i * Cinema.VOLTA * 0.382f + relogio * 1.6f
            if ((sin(a) < 0f) != atras) continue
            val d = 6f + 9f * Cinema.sorte(i, 3)
            bolotas.por(hx + cos(a) * d, hy - 4f - 17f * Cinema.sorte(i, 4) + sin(a) * 5f, (5f + 3.4f * Cinema.sorte(i, 5) + sin(relogio * 4f + i)) * k, 0.5f)
        }
        bolotas.pintar(p, intArrayOf(cs[1], cs[1], cs[2], cs[2], cs[3]), alfa = if (atras) 0.85f else 0.62f, volume = 0.4f)
    }

    /** Pedaços de luz ou de sombra que sobem em volta do herói. */
    private fun sobem(p: Pincel, g: Grao, hx: Float, hy: Float, cs: IntArray, k: Float, quantos: Int) {
        for (i in 0 until quantos) {
            val f = (relogio * 0.9f + Cinema.sorte(i, 7)) % 1f
            val a = Cinema.sorte(i, 8) * Cinema.VOLTA
            Pedacos.um(p, g, hx + cos(a) * 14f + sin(f * 6f + i) * 1.6f, hy + sin(a) * 8f - 30f * f, 0f, -1f, max(f, 1f - k), i, cs, 0.8f)
        }
    }

    /** As raízes grossas que abraçam o herói: um par atrás e um na frente, baixo. */
    private fun raizes(p: Pincel, hx: Float, hy: Float, cs: IntArray, k: Float, atras: Boolean) {
        for (s in -1..1 step 2) {
            if (atras) Gigantes.espinho(p, hx + s * 15f, hy + 1f, 34f, 9f, -s * 13f, k, cs, farpas = false)
            else Gigantes.espinho(p, hx + s * 12f, hy + 5f, 13f, 7f, -s * 5f, k, cs, farpas = false)
        }
    }

    /** O risco de três garras que aparece ora de um lado, ora do outro. */
    private fun garra(p: Pincel, hx: Float, hy: Float, cs: IntArray) {
        val n = (relogio * 4f).toInt()
        val k = (relogio * 4f) % 1f
        val a = Cinema.sorte(n, 77) * Cinema.VOLTA
        val x = hx + cos(a) * 19f
        val y = hy - 13f + sin(a) * 13f
        val g = 4f * (1f - k)
        for (j in -1..1) Gigantes.risco(p, x + j * 6f, y, if (n % 2 == 0) 1.1f else 2.04f, 24f, g, 1f, cs)
    }

    /** A pérola que gira em volta do herói, com o rastro de luz. */
    private fun perola(p: Pincel, cs: IntArray, k: Float) {
        for (i in 1..9) {
            val a = u.anguloDaPerola - i * 0.13f
            val r = 4.6f * (1f - i / 10f)
            p.circuloCheio(
                (h.x + cos(a) * UltsDoHeroi.ORBITA_DA_PEROLA).roundToInt(), (h.y - 10f + sin(a) * UltsDoHeroi.ORBITA_DA_PEROLA * ACH).roundToInt(),
                r.roundToInt(), Cor.comAlfa(cs[3], 170 - i * 16),
            )
        }
        val x = u.perolaX
        val y = u.perolaY - 10f
        Colossos.fachos(p, x, y, 4f, 14f * k, 8, relogio * 2f, Cor.comAlfa(cs[4], 130))
        Colossos.orbe(p, x, y, 6f * k, cs)
    }

    /** A trilha de luz do bordão: pegadas acesas que se apagam, com os brilhos que sobem delas. */
    fun trilha(p: Pincel) {
        val cs = CoresDaUlt.LUZ
        for ((i, ponto) in u.trilha.withIndex()) {
            val k = 1f - ponto.idade / UltsDoHeroi.VIDA_DA_TRILHA
            if (k <= 0f) continue
            m.impactos.elipse(p, ponto.x, ponto.y, 7f * (0.6f + 0.4f * k), 3.6f * (0.6f + 0.4f * k), Cor.comAlfa(cs[2], (150 * k).toInt()))
            m.impactos.elipse(p, ponto.x, ponto.y, 4.4f, 2.2f, Cor.comAlfa(cs[4], (210 * k).toInt()))
            if ((i + (relogio * 5f).toInt()) % 6 == 0) Cinema.estrela(p, ponto.x.roundToInt(), (ponto.y - 4f - 9f * (1f - k)).roundToInt(), 2, cs[4])
        }
    }

    /** A luz que os reforços soltam em volta do herói. */
    fun luz(l: CamadaDeLuz) {
        acesos { r, cs, k, _ ->
            when (r) {
                Reforco.PEROLA -> l.luz(u.perolaX, u.perolaY - 8f, 40f, cs[4], 0.8f * k, 0.35f)
                Reforco.SUMIDO, Reforco.MILAGRE, Reforco.GUARDA, Reforco.GUARDA_ALTA, Reforco.LANCAS, Reforco.FORTALEZA, Reforco.SOMBRA, Reforco.NEVOA, Reforco.GRITO -> Unit
                else -> l.luz(h.x, h.y - 12f, 46f + 4f * abs(sin(relogio * 8f)), cs[3], 0.7f * k, max(0.12f, 0.24f * k))
            }
        }
    }

    private val bolotas = Bolotas(14)

    private companion object {
        const val ACH = 0.7f
        val FUMACA = intArrayOf(Cor.rgb(0x2A2834), Cor.rgb(0x474452), Cor.rgb(0x6C6878), Cor.rgb(0x9894A4), Cor.rgb(0xCECBD6))
    }
}
