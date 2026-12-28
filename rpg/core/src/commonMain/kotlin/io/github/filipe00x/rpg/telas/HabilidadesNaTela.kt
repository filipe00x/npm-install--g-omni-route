package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Tinta
import io.github.filipe00x.rpg.combate.ArmadilhaDaUlt
import io.github.filipe00x.rpg.combate.CadeiaDaUlt
import io.github.filipe00x.rpg.combate.CorridaDaUlt
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.FaixaDaUlt
import io.github.filipe00x.rpg.combate.GolpesDaUlt
import io.github.filipe00x.rpg.combate.HabilidadeEmCurso
import io.github.filipe00x.rpg.combate.MarcaNoMonstro
import io.github.filipe00x.rpg.combate.PecaDaUlt
import io.github.filipe00x.rpg.combate.ProjetilDaUlt
import io.github.filipe00x.rpg.combate.QuedaDaUlt
import io.github.filipe00x.rpg.combate.SaltoDaUlt
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.ZonaDaUlt
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * As habilidades na tela, peça por peça, no tamanho delas: a estocada que corre, a fenda, a onda, a flecha que cai, a
 * nuvem, a armadilha, o corvo que bica. O golpe no instante em que pega está em [ImpactosDaHabilidade]; o que voa, em
 * [ObjetosNoAr]; e do que cada elemento é feito, em [Pedacos].
 *
 * O chão (sombras, fendas, poças, a metade de trás do que dá a volta) sai antes das figuras; o resto, por cima.
 */
internal class HabilidadesNaTela(private val m: MesaDaUlt, private val pecas: PecasDaUlt) {
    val impactos = ImpactosDaHabilidade(m)
    private val ar = ObjetosNoAr(m)
    private val massa = Bolotas(40)
    private val h get() = m.h
    private val relogio get() = m.relogio

    fun noChao(p: Pincel, peca: PecaDaUlt) = p.brilhando(Pedacos.luzDe(peca.elemento)) {
        val cs = m.tons(peca.elemento)
        when (peca) {
            is FaixaDaUlt -> faixaNoChao(p, peca, cs)
            is ProjetilDaUlt -> sombra(p, peca.x, peca.y + 9f, 4f)
            is QuedaDaUlt -> if (!peca.caiu) alvoDaQueda(p, peca, cs) else if (peca.visual == Visual.LAVA_QUE_SOBE) Gigantes.rachaduras(p, peca.x, peca.y, peca.raio, 1f, 1f, cs, peca.x.toInt(), 6)
            is ZonaDaUlt -> zonaNoChao(p, peca, cs)
            is ArmadilhaDaUlt -> armadilha(p, peca, cs, noChao = true)
            is SaltoDaUlt -> saltoNoChao(p, peca, cs)
            is CorridaDaUlt -> corridaNoChao(p, peca, cs)
            is MarcaNoMonstro -> if (peca.visual == Visual.GRILHOES) grilhoes(p, peca, cs, atras = true)
            else -> Unit
        }
    }

    fun porCima(p: Pincel, peca: PecaDaUlt) = p.brilhando(Pedacos.luzDe(peca.elemento)) {
        val cs = m.tons(peca.elemento)
        when (peca) {
            is FaixaDaUlt -> faixa(p, peca, cs)
            is ProjetilDaUlt -> projetil(p, peca, cs)
            is QuedaDaUlt -> queda(p, peca, cs)
            is ZonaDaUlt -> zona(p, peca, cs)
            is ArmadilhaDaUlt -> armadilha(p, peca, cs, noChao = false)
            is CorridaDaUlt -> corrida(p, peca, cs)
            is CadeiaDaUlt -> cadeia(p, peca, cs)
            is GolpesDaUlt -> bicadas(p, peca)
            is MarcaNoMonstro -> marca(p, peca, cs)
            else -> Unit
        }
    }

    /** A luz que cada peça leva: só as de magia acendem o que está em volta. */
    fun luz(l: CamadaDeLuz, peca: PecaDaUlt) {
        val forca = Pedacos.luzDe(peca.elemento)
        if (forca < 0.15f) return
        val cor = m.tons(peca.elemento)[3]
        val k = min(1f, 0.35f + forca)
        val clarao = 0.08f + 0.16f * forca
        when (peca) {
            is FaixaDaUlt -> l.luz(peca.xEm(peca.frente), peca.yEm(peca.frente) - 8f, 26f + peca.largura * 0.5f, cor, k * (0.3f + 0.7f * sobra(peca)), clarao)
            is ProjetilDaUlt -> l.luz(peca.x, peca.y, 26f, cor, k, clarao)
            is QuedaDaUlt -> if (!peca.caiu) l.luz(peca.x, peca.y, peca.raio + 8f, cor, k * 0.6f * (peca.idade / peca.atraso).coerceIn(0f, 1f), clarao * 0.6f)
            is ZonaDaUlt -> {
                val vive = min(Cinema.fase(peca.idade, 0f, 0.2f), ((peca.duracao - peca.idade) / 0.35f).coerceIn(0f, 1f))
                if (peca.comprimento > 0f) {
                    for (i in 0..2) {
                        val d = peca.comprimento * (0.17f + 0.33f * i)
                        l.luz(peca.x + cos(peca.angulo) * d, peca.y + sin(peca.angulo) * d * ACH - 6f, 28f, cor, k * 0.8f * vive, clarao)
                    }
                } else l.luz(peca.x, peca.y - 6f, peca.raio * 1.25f + 8f, cor, k * 0.75f * vive, clarao * 0.8f)
            }
            is CorridaDaUlt -> l.luz(h.x, h.y - 9f, 34f, cor, k * (if (peca.chegou) 0.5f else 1f), clarao)
            is CadeiaDaUlt -> peca.caminho.lastOrNull()?.let { (x, y) -> l.luz(x, y, 30f, cor, k * (1f - Cinema.fase(peca.idade - peca.quando.last(), 0f, 0.25f)), clarao) }
            else -> Unit
        }
    }

    /**
     * Antes do primeiro golpe de uma habilidade, em ([x], [y]), a ponta da arma ou a mão: a magia se junta numa bola que
     * cresce; no aço, um brilho corre pelo fio. É o que avisa que vem alguma coisa.
     */
    fun naArma(p: Pincel, a: HabilidadeEmCurso, x: Float, y: Float) {
        if (a.contatos > 0 || a.gesto > 0) return
        val total = a.coreografia.preparo
        val k = if (a.preparando) 1f - a.preparo / max(0.01f, total) else (a.noGesto * 30f / a.gestoAgora.contato).coerceIn(0f, 1f)
        val e = a.coreografia.elemento
        val cs = m.tons(e)
        p.brilhando(Pedacos.luzDe(e)) {
            if (e == Elemento.FISICO || e == Elemento.SANGUE || e == Elemento.AREIA) {
                if (k > 0.2f) Cinema.estrela(p, x.roundToInt(), y.roundToInt(), (1f + (if (a.forte) 7f else 4f) * sin(k * PI.toFloat())).roundToInt(), cs[4])
            } else {
                Colossos.puxados(p, x, y, if (a.forte) 24f else 16f, relogio, 0.5f + 0.5f * k, cs, if (a.forte) 13 else 8, achatado = 1f)
                val r = ((if (a.forte) 4.6f else 3.2f) * k).roundToInt()
                p.circuloCheio(x.roundToInt(), y.roundToInt(), r + 1, cs[3])
                p.circuloCheio(x.roundToInt(), y.roundToInt(), r, if (e == Elemento.TREVAS) cs[0] else Paleta.BRANCO)
            }
        }
    }

    // ---- As ajudas --------------------------------------------------------------------------------------------------

    /** 1 enquanto a faixa corre; depois que a ponta chega, cai até 0 e o rastro some. */
    private fun sobra(fx: FaixaDaUlt) = ((fx.duracao - fx.idade) / FaixaDaUlt.RASTRO).coerceIn(0f, 1f)

    /** Se a ponta da faixa ainda está em movimento. */
    private fun corre(fx: FaixaDaUlt) = fx.parou < 0f && (if (fx.volta) !fx.voltando || fx.frente > 0.5f else fx.frente < fx.comprimento - 0.5f)

    private fun sombra(p: Pincel, x: Float, y: Float, r: Float) = m.impactos.elipse(p, x, y, r, r * 0.45f, Cor.comAlfa(Paleta.PRETO, 80))

    /** Uma peça que está para sumir pisca nos últimos quadros. */
    private fun pisca(falta: Float) = falta < 0.4f && (falta * 24f).toInt() % 2 == 0

    // ---- O que corre em linha ------------------------------------------------------------------------------------------

    private fun faixaNoChao(p: Pincel, fx: FaixaDaUlt, cs: IntArray) {
        val x = fx.xEm(fx.frente)
        val y = fx.yEm(fx.frente)
        when (fx.visual) {
            Visual.FENDA_VIVA -> fendaViva(p, fx, cs, noChao = true)
            Visual.ESTOQUE, Visual.JATO, Visual.ELO -> Unit
            Visual.LUA_QUE_CORRE -> {
                // O risco que a lâmina de luz abre na terra.
                val a = (190 * sobra(fx)).toInt()
                for (i in 0..(fx.frente / 3f).toInt()) {
                    if (i % 5 == 4) continue
                    val d = i * 3f
                    p.pontoApagado(fx.xEm(d).roundToInt(), fx.yEm(d).roundToInt() + 1, Cor.comAlfa(Paleta.PRETO, a / 2))
                    p.linhaH(fx.xEm(d).roundToInt(), fx.yEm(d).roundToInt(), 2, Cor.comAlfa(if (fx.elemento == Elemento.FISICO) Gigantes.TERRA[4] else cs[3], a))
                }
            }
            Visual.MARE -> {
                // A terra molhada por onde ela passou.
                val a = (110 * sobra(fx)).toInt()
                var d = 6f
                while (d < fx.frente) {
                    m.impactos.elipse(p, fx.xEm(d), fx.yEm(d), 13f, fx.largura * 0.36f * (0.7f + 0.3f * d / fx.comprimento), Cor.comAlfa(cs[1], a / 2))
                    d += 11f
                }
            }
            Visual.SOL_QUE_ROLA -> {
                val s = sobra(fx)
                for (i in 0..(fx.frente / 4f).toInt()) p.pontoApagado(fx.xEm(i * 4f).roundToInt() + i % 2, fx.yEm(i * 4f).roundToInt(), Cor.comAlfa(Paleta.PRETO, (150 * s).toInt()))
                var d = 10f
                var i = 0
                while (d < fx.frente - 8f) {
                    val ha = (fx.frente - d) / fx.velocidade
                    Pedacos.chama(p, fx.xEm(d), fx.yEm(d) + 1f + (i % 2) * 2f, 6.5f, (12f + 4f * (i % 3)) * (1f - ha / 0.7f).coerceAtLeast(0f) * s, relogio, cs, i++)
                    d += 7f
                }
                if (corre(fx)) sombra(p, x, y + 1f, 7f)
            }
            Visual.BANDO -> if (corre(fx)) for (i in 0 until 7) sombra(p, x - cos(fx.angulo) * i * 7f, y - sin(fx.angulo) * i * 7f * ACH + (Cinema.sorte(i, 4) - 0.5f) * fx.largura, 5f)
            else -> if (corre(fx)) sombra(p, x, y, if (fx.largura > 18f) 9f else 4f)
        }
    }

    private fun faixa(p: Pincel, fx: FaixaDaUlt, cs: IntArray) {
        val a = ImpactosDaHabilidade.naTela(fx.angulo)
        val ux = cos(a)
        val uy = sin(a)
        val x = fx.xEm(fx.frente)
        val y = fx.yEm(fx.frente) - ALTO
        val s = sobra(fx)
        when (fx.visual) {
            Visual.ESTOQUE -> estoque(p, fx, cs, a, s)
            Visual.JATO -> jato(p, fx, cs, a, s)
            Visual.FENDA_VIVA -> fendaViva(p, fx, cs, noChao = false)
            Visual.LUA_QUE_CORRE -> {
                val r = fx.largura * 0.66f
                val vive = if (corre(fx)) 1f else s
                for (i in 2 downTo 1) Colossos.meiaLua(p, x - ux * i * 8f, y - uy * i * 8f, a, r * (1f - 0.13f * i) * (0.6f + 0.4f * vive), cs, (0.62f - 0.22f * i) * vive)
                Colossos.meiaLua(p, x, y, a, r * (0.6f + 0.4f * vive), cs, vive)
                for (i in 0 until 7) {
                    val d = i * 8f + (relogio * 90f % 8f)
                    if (d > fx.frente) break
                    val lado = (Cinema.sorte(i, 5) - 0.5f) * fx.largura
                    Pedacos.um(p, m.graoDe(fx.elemento), x - ux * d - uy * lado, y - uy * d + ux * lado, -ux, -uy, (0.25f + d / 80f).coerceAtMost(0.95f), i, cs, 0.8f * vive)
                }
            }
            Visual.GIRA_E_VOLTA -> {
                if (!corre(fx)) return
                // Ela sai rente à mão e sobe um pouco no meio do caminho.
                val sobe = 5f * sin((fx.frente / fx.comprimento).coerceIn(0f, 1f) * PI.toFloat())
                val gira = fx.idade * 26f * (if (ux < 0f) -1f else 1f)
                val r = fx.largura * 0.86f
                val yy = y - sobe
                for (i in 0..1) {
                    val b = gira + i * PI.toFloat()
                    val v = if (ux < 0f) -1f else 1f
                    Gigantes.talho(p, x, yy, r, r * 0.86f, b - v * 1.9f, b, 5.5f, cs, 0f, 1f, alfa = 0.9f)
                }
                Gigantes.armaSolta(p, m.u.arma, cs, x, yy, gira, 0.3f)
                for (i in 1..4) {
                    val d = i * 9f
                    val para = if (fx.voltando) -1f else 1f
                    Pedacos.um(p, m.graoDe(fx.elemento), x - ux * d * para, yy - uy * d * para + (i % 2) * 5f - 2f, -ux, -uy, 0.2f * i, i, cs, 0.85f)
                }
            }
            Visual.MARE -> {
                val vive = if (corre(fx)) 1f else s
                val nasce = Cinema.suave(Cinema.fase(fx.frente, 0f, 24f))
                Colossos.ondaGigante(p, x, y + ALTO, fx.angulo, (0.24f + fx.largura * 0.0066f) * (0.5f + 0.5f * nasce) * (0.55f + 0.45f * vive), relogio, cs, vive)
                for (i in 0 until 9) {
                    val lado = (Cinema.sorte(i, 7) - 0.5f) * fx.largura
                    val sobe = ((relogio * 2.4f + Cinema.sorte(i, 8)) % 1f)
                    Pedacos.um(p, m.graoDe(fx.elemento), x + ux * 6f - uy * lado, y + ux * lado * ACH - 16f * sin(sobe * PI.toFloat()), ux, uy - 0.5f + sobe, sobe, i, cs, vive)
                }
            }
            Visual.ELO -> elo(p, fx, s)
            Visual.BANDO -> {
                if (!corre(fx)) return
                val dir = if (ux < 0f) -1f else 1f
                for (i in 0 until 8) {
                    val atras = i * 7f + 4f * sin(relogio * 8f + i)
                    if (atras > fx.frente + 12f) continue
                    val lado = (Cinema.sorte(i, 4) - 0.5f) * fx.largura
                    Colossos.corvo(p, x - ux * atras, y - uy * atras + lado * 0.8f - 5f + 2.5f * sin(relogio * 11f + i * 2f), dir, sin(relogio * 24f + i * 1.7f), 0.34f + 0.1f * Cinema.sorte(i, 6), m.negro, 1f, Tinta.SOLIDO)
                }
                for (i in 0 until 6) Pedacos.um(p, Grao.SOMBRA, x - ux * (18f + i * 9f), y + (Cinema.sorte(i, 9) - 0.5f) * fx.largura, -ux, 0f, 0.2f + 0.12f * i, i, cs)
            }
            Visual.SOL_QUE_ROLA -> if (corre(fx)) {
                ar.desenhar(p, fx.visual, fx.elemento, x, y + 1f, a, fx.idade, cs, fx.largura / 20f)
                for (i in 0 until 5) Pedacos.um(p, Grao.CHAMA, x - ux * (6f + i * 6f), y + 3f - i * 2.4f, -ux, -1f, 0.15f + 0.16f * i, i + (relogio * 20f).toInt(), cs, 1.2f)
            }
            Visual.CABECA_DE_FOGO -> if (corre(fx)) {
                ar.desenhar(p, fx.visual, fx.elemento, x, y - 3f + 2f * sin(fx.idade * 12f), a, fx.idade, cs, fx.largura / 24f)
                for (i in 0 until 6) Pedacos.um(p, Grao.CHAMA, x - ux * (24f + i * 7f), y - 3f - uy * (24f + i * 7f) + (Cinema.sorte(i, 3) - 0.5f) * 14f, -ux, -1f, 0.2f + 0.12f * i, i + (relogio * 18f).toInt(), cs, 1.3f)
            }
            else -> {
                if (corre(fx)) {
                    ar.cauda(p, fx.visual, fx.elemento, x, y, a, fx.idade, fx.frente, cs)
                    ar.desenhar(p, fx.visual, fx.elemento, x, y, a, fx.idade, cs)
                } else if (s > 0.1f && fx.parou < 0f) {
                    // Não achou ninguém: crava no chão, na beira da área, ou se desfaz.
                    val real = fx.visual == Visual.FLECHA_MIUDA || fx.visual == Visual.VIROTE_MIUDO
                    if (real) ar.desenhar(p, fx.visual, fx.elemento, x, y + 5f, a + 0.35f * (if (ux < 0f) -1f else 1f), 0f, cs)
                    else Pedacos.voam(p, m.graoDe(fx.elemento), x, y + ALTO, 5, 10f, (1f - s) * 0.25f, 0.26f, cs, fx.x.toInt(), alto = ALTO)
                }
            }
        }
    }

    /** A estocada: a lente de luz que sai da mão e corre até a ponta, com o ar que ela abre. */
    private fun estoque(p: Pincel, fx: FaixaDaUlt, cs: IntArray, a: Float, s: Float) {
        val ux = cos(a)
        val uy = sin(a)
        val ox = fx.x + ux * 7f
        val oy = fx.y - ALTO + uy * 7f
        val tx = fx.xEm(fx.frente)
        val ty = fx.yEm(fx.frente) - ALTO
        val longe = sqrt((tx - ox) * (tx - ox) + (ty - oy) * (ty - oy))
        if (longe < 3f || s <= 0.02f) return
        // A cauda larga a mão assim que a ponta chega.
        val larga = Cinema.suave(1f - s) * 0.62f
        val g = min(9f, fx.largura * 0.56f) * s
        fun lente(lado: Float, grosso: Float, ate: Float) {
            val ax = ox + (tx - ox) * larga - uy * lado
            val ay = oy + (ty - oy) * larga + ux * lado
            Pedacos.fio(p, ax, ay, ox + (tx - ox) * ate - uy * lado + ux * 3f, oy + (ty - oy) * ate + ux * lado + uy * 3f, grosso, cs, pico = 0.8f)
        }
        if (m.u.arma == Arma.FORCADO) {
            // Os três dentes do forcado.
            lente(-5.5f, g * 0.6f, 0.93f)
            lente(5.5f, g * 0.6f, 0.93f)
            lente(0f, g * 0.7f, 1f)
        } else {
            // Dois fios de vento ao lado da lâmina.
            for (l in -1..1 step 2) lente(l * (2f + g * 0.55f), 1.8f * s, 0.78f)
            lente(0f, g, 1f)
        }
        if (fx.elemento == Elemento.RAIO) for (i in 0..1) Pedacos.relampago(p, ox, oy, tx, ty, 1.4f * s, (relogio * 24f).toInt() + i * 9, cs, 1)
        // Os anéis de ar que a ponta deixa para trás, abrindo.
        for (i in 0..2) {
            val q = 0.42f + 0.25f * i
            if (fx.frente < fx.comprimento * q) continue
            val k = 1f - s
            val r = 4f + fx.largura * (0.35f + 0.5f * k)
            p.arco(ox + (tx - ox) * q, oy + (ty - oy) * q, r * 0.5f, r, 1.5f * s, a, 1.3f, Cor.comAlfa(if (i == 1) cs[4] else cs[3], 210))
        }
        if (fx.parou >= 0f || !corre(fx)) {
            if (s > 0.78f) Gigantes.estrelao(p, tx, ty, 5f + fx.largura * 0.34f, 6, 0.3f, Paleta.BRANCO, cs[4])
        } else Cinema.estrela(p, tx.roundToInt(), ty.roundToInt(), 3, cs[4])
        Pedacos.voam(p, m.graoDe(fx.elemento), tx, ty + ALTO, 6, 15f, (1f - s) * 0.25f, 0.25f, cs, fx.x.toInt(), fx.angulo, 2.2f, alto = ALTO)
    }

    /** O jato: de água, com gotas; de luz, reto e branco no meio; de sombra, saindo de um olho aberto na mão. */
    private fun jato(p: Pincel, fx: FaixaDaUlt, cs: IntArray, a: Float, s: Float) {
        val ux = cos(a)
        val uy = sin(a)
        val ox = fx.x + ux * 10f
        val oy = fx.y - ALTO - 1f + uy * 10f
        val tx = fx.xEm(fx.frente)
        val ty = fx.yEm(fx.frente) - ALTO
        val dx = tx - ox
        val dy = ty - oy
        val longe = sqrt(dx * dx + dy * dy)
        if (longe < 4f || s <= 0.02f) return
        val agua = fx.elemento == Elemento.AGUA
        val trevas = fx.elemento == Elemento.TREVAS
        val de = Cinema.acelera(1f - s) * 0.7f
        val n = (longe / 6f).toInt().coerceIn(3, 26)
        val g = fx.largura * 0.8f * (0.35f + 0.65f * s)
        fun em(i: Int): Pair<Float, Float> {
            val q = de + (1f - de) * i / n
            val onda = if (agua || trevas) sin(q * longe * 0.16f - relogio * 34f) * 1.7f * (0.3f + q) else 0f
            return (ox + dx * q - uy * onda) to (oy + dy * q + ux * onda)
        }
        for (camada in 0..2) for (i in 0 until n) {
            val (ax, ay) = em(i)
            val (bx, by) = em(i + 1)
            val largo = when (camada) { 0 -> g + 2.4f; 1 -> g * 0.72f; else -> g * 0.3f }
            val cor = when (camada) {
                0 -> cs[2]
                1 -> if (trevas) Paleta.PRETO else if (agua && (i + (relogio * 30f).toInt()) % 4 == 0) cs[4] else cs[3]
                else -> if (trevas) cs[4] else Paleta.BRANCO
            }
            p.traco(ax, ay, bx, by, largo, largo, cor)
        }
        if (trevas) Colossos.olho(p, ox - ux * 2f, oy - 3f, 7.5f, min(1f, s * 1.4f), ux, uy, cs)
        else Gigantes.estrelao(p, ox, oy, 6f * s + 1f, 6, relogio * 7f, Paleta.BRANCO, cs[4])
        if (corre(fx)) Gigantes.estrelao(p, tx, ty, g * 0.7f + 2f, 6, relogio * 9f, Paleta.BRANCO, cs[4])
        for (i in 0 until 7) {
            val q = Cinema.sorte(i, 11)
            val k = ((relogio * 3.2f + Cinema.sorte(i, 12)) % 1f)
            val lado = (if (i % 2 == 0) 1f else -1f) * (g * 0.4f + 6f * k)
            Pedacos.um(p, m.graoDe(fx.elemento), ox + dx * q - uy * lado, oy + dy * q + ux * lado + (if (agua) 6f * k * k else 0f), ux, uy, max(k, 1f - s), i, cs, 0.75f)
        }
    }

    /** A fenda que corre: na terra, os dentes de pedra que saltam; na lava, o fogo; nas raízes, os arcos que entram e saem. */
    private fun fendaViva(p: Pincel, fx: FaixaDaUlt, cs: IntArray, noChao: Boolean) {
        val fica = ((fx.duracao - fx.idade) / 0.35f).coerceIn(0f, 1f)
        val semente = fx.x.toInt() + fx.y.toInt()
        val ux = cos(fx.angulo)
        val uy = sin(fx.angulo)
        when (fx.elemento) {
            Elemento.FOGO -> {
                if (noChao) {
                    pecas.fenda(p, fx.x, fx.y, fx.angulo, fx.frente, cs, fica * 0.8f, semente)
                    return
                }
                var d = 8f
                var i = 0
                while (d < fx.frente) {
                    val ha = fx.idade - d / fx.velocidade
                    val salta = 1f + 1.1f * (1f - Cinema.fase(ha, 0f, 0.25f))
                    Pedacos.chama(p, fx.xEm(d), fx.yEm(d) + 2f + (i % 2) * 1.5f, 6f, (8f + 6f * Cinema.sorte(i, 3)) * salta * fica, relogio, cs, i++)
                    d += 7f
                }
                Pedacos.voam(p, Grao.CHAMA, fx.xEm(fx.frente), fx.yEm(fx.frente), 5, 12f, (relogio * 2f) % 0.4f, 0.4f, cs, semente)
            }
            Elemento.NATUREZA -> {
                if (noChao) {
                    Gigantes.rachaduras(p, fx.xEm(fx.frente * 0.5f), fx.yEm(fx.frente * 0.5f), min(24f, fx.frente * 0.5f), 1f, 0f, Gigantes.TERRA, semente, 5, 0.7f * fica)
                    return
                }
                // Cada arco sobe quando a ponta passa por ele e afunda no fim.
                val passo = 15f
                for (camada in 0..2) {
                    var i = 0
                    while (i * passo < fx.frente) {
                        val d0 = i * passo + 4f
                        val ha = fx.idade - d0 / fx.velocidade
                        val k = Cinema.mola(Cinema.fase(ha, 0f, 0.14f)) * fica
                        val alto = (10f + 4f * (i % 2)) * k
                        val n = 6
                        for (j in 0 until n) {
                            val q0 = j / n.toFloat()
                            val q1 = (j + 1f) / n
                            val a0 = d0 + passo * 0.92f * q0
                            val a1 = d0 + passo * 0.92f * q1
                            val g = 5.4f * (1f - 0.35f * d0 / fx.comprimento) * min(1f, k)
                            val sx = (if (i % 2 == 0) 2.5f else -2.5f)
                            p.traco(
                                fx.xEm(a0) - uy * sx, fx.yEm(a0) + ux * sx * ACH - alto * sin(q0 * PI.toFloat()), fx.xEm(a1) - uy * sx, fx.yEm(a1) + ux * sx * ACH - alto * sin(q1 * PI.toFloat()),
                                if (camada == 0) g + 2f else if (camada == 1) g else g * 0.35f, if (camada == 0) g + 2f else if (camada == 1) g else g * 0.35f, if (camada == 0) cs[0] else if (camada == 1) cs[2] else cs[3],
                            )
                        }
                        if (camada == 2 && k > 0.6f) Pedacos.um(p, Grao.FOLHA, fx.xEm(d0 + passo * 0.45f), fx.yEm(d0 + passo * 0.45f) - alto - 3f, 1f, 0f, 0.1f, i, cs)
                        i++
                    }
                }
            }
            else -> {
                if (noChao) {
                    // A racha na terra, sem luz nenhuma.
                    var d = 0f
                    var i = 0
                    while (d < fx.frente) {
                        val e = min(fx.frente, d + 8f)
                        val z0 = if (i == 0) 0f else (Cinema.sorte(i, semente) - 0.5f) * 7f
                        val z1 = (Cinema.sorte(i + 1, semente) - 0.5f) * 7f
                        p.traco(fx.xEm(d) - uy * z0, fx.yEm(d) + ux * z0 * ACH, fx.xEm(e) - uy * z1, fx.yEm(e) + ux * z1 * ACH, 5f * fica, 5f * fica, Gigantes.TERRA[0])
                        p.traco(fx.xEm(d) - uy * z0, fx.yEm(d) + ux * z0 * ACH, fx.xEm(e) - uy * z1, fx.yEm(e) + ux * z1 * ACH, 2.4f * fica, 2.4f * fica, Gigantes.PEDRA_FUNDA)
                        d += 8f
                        i++
                    }
                    return
                }
                var d = 7f
                var i = 0
                while (d < fx.frente) {
                    val ha = fx.idade - d / fx.velocidade
                    val k = Cinema.mola(Cinema.fase(ha, 0f, 0.09f)) * (1f - Cinema.fase(ha, 0.16f, 0.42f))
                    val lado = if (i % 2 == 0) 1f else -1f
                    if (k > 0.05f) dente(p, fx.xEm(d) - uy * lado * 4f, fx.yEm(d) + ux * lado * 3f, (9f + 6f * Cinema.sorte(i, semente)) * k, lado * 3f)
                    Pedacos.voam(p, Grao.TERRA, fx.xEm(d), fx.yEm(d), 2, 13f, ha, 0.4f, cs, i * 7 + semente)
                    d += 9f
                    i++
                }
            }
        }
    }

    /** Um dente de terra que salta do chão. */
    private fun dente(p: Pincel, x: Float, y: Float, alto: Float, tomba: Float) {
        p.traco(x, y, x + tomba, y - alto, 8f, 1.6f, Gigantes.TERRA[0])
        p.traco(x, y, x + tomba, y - alto + 1f, 5.6f, 0.8f, Gigantes.TERRA[2])
        p.traco(x - 1f, y, x + tomba - 0.6f, y - alto + 2f, 2f, 0.6f, Gigantes.TERRA[4])
    }

    /** A corrente com o gancho: sai da mão, prende em quem estiver no caminho e volta trazendo. */
    private fun elo(p: Pincel, fx: FaixaDaUlt, s: Float) = p.brilhando(0f) {
        val d = if (corre(fx)) fx.frente else fx.frente * Cinema.suave(s)
        if (d < 6f) return@brilhando
        val x = fx.xEm(d)
        val y = fx.yEm(d) - ALTO
        val a = ImpactosDaHabilidade.naTela(fx.angulo)
        val ux = cos(a)
        val uy = sin(a)
        Colossos.corrente(p, h.x + ux * 6f, h.y - 10f, x - ux * 5f, y - uy * 5f, 5.4f, m.ferro, if (corre(fx)) 1f else 5f * (1f - s))
        if (fx.elemento == Elemento.AGUA) {
            // O arpão.
            p.traco(x - ux * 13f, y - uy * 13f, x, y, 3.6f, 3.6f, Paleta.CONTORNO)
            p.traco(x - ux * 13f, y - uy * 13f, x, y, 1.8f, 1.8f, m.ferro[3])
            for (l in -1..1 step 2) p.traco(x + ux * 3f, y + uy * 3f, x - ux * 5f - uy * 5f * l, y - uy * 5f + ux * 5f * l, 2.6f, 1f, m.ferro[4])
        } else {
            // Um gancho de açougue.
            for (camada in 0..1) {
                val g = if (camada == 0) 4.4f else 2.2f
                val cor = if (camada == 0) Paleta.CONTORNO else m.ferro[4]
                p.traco(x - ux * 5f, y - uy * 5f, x + ux * 4f, y + uy * 4f, g, g, cor)
                p.traco(x + ux * 4f, y + uy * 4f, x + ux * 5f - uy * 5f, y + uy * 5f + ux * 5f, g, g, cor)
                p.traco(x + ux * 5f - uy * 5f, y + uy * 5f + ux * 5f, x - ux * 1f - uy * 6f, y - uy * 1f + ux * 6f, g, 1f, cor)
            }
        }
    }

    // ---- O que voa até alguém ----------------------------------------------------------------------------------------------

    private fun projetil(p: Pincel, t: ProjetilDaUlt, cs: IntArray) {
        val tx = t.alvo?.x ?: t.paraX
        val ty = t.alvo?.let { it.y - 6f - it.altura } ?: t.paraY
        val falta = sqrt((tx - t.x) * (tx - t.x) + (ty - t.y) * (ty - t.y))
        // As leves fazem uma curva no ar, que se fecha perto do alvo; as pesadas vão retas.
        val voa = t.visual == Visual.PENA || t.visual == Visual.PETALA || t.visual == Visual.FOLHA || t.visual == Visual.ESTRELINHA || t.visual == Visual.CORVO_MIUDO || t.visual == Visual.BOLHA
        val curva = if (voa) sin(t.idade * 11f + t.paraX) * min(1f, falta / 44f) * 8f else 0f
        val x = t.x - sin(t.angulo) * curva
        val y = t.y + cos(t.angulo) * curva
        ar.cauda(p, t.visual, t.elemento, x, y, t.angulo, t.idade, t.idade * t.velocidade, cs)
        ar.desenhar(p, t.visual, t.elemento, x, y, t.angulo, t.idade, cs)
    }

    // ---- O que cai -----------------------------------------------------------------------------------------------------------

    private fun daMao(q: QuedaDaUlt) = abs(q.deX - q.x) + abs(q.deY - q.y) > 1f

    /** Onde alguma coisa vai cair: a sombra que cresce e um anel fino que se fecha na hora. */
    private fun alvoDaQueda(p: Pincel, q: QuedaDaUlt, cs: IntArray) {
        val k = (q.idade / q.atraso).coerceIn(0f, 1f)
        if (q.visual == Visual.LAVA_QUE_SOBE) {
            Gigantes.rachaduras(p, q.x, q.y, q.raio, Cinema.suave(k), k, cs, q.x.toInt(), 6)
            return
        }
        val r = q.raio * (0.25f + 0.5f * k)
        p.brilhando(0f) { m.impactos.elipse(p, q.x, q.y, r, r * ACH, Cor.comAlfa(Paleta.PRETO, (50 + 80 * k).toInt())) }
        val fecha = q.raio * (1f + 0.7f * (1f - k))
        Cinema.anel(p, q.x.roundToInt(), q.y.roundToInt(), fecha, fecha * ACH, 1.4f, Cor.comAlfa(cs[3], (90 + 130 * k).toInt()))
    }

    private fun queda(p: Pincel, q: QuedaDaUlt, cs: IntArray) {
        val depois = q.idade - q.atraso
        val lado = m.lado
        val semente = (q.x * 3f + q.y).toInt()
        if (q.visual == Visual.LAVA_QUE_SOBE) {
            if (depois > 0f) m.impactos.geiser(p, q.x, q.y, 34f, depois * 2.6f, cs, semente)
            else for (i in 0 until 4) {
                val k = ((relogio * 3f + Cinema.sorte(i, semente)) % 1f)
                p.circuloCheio((q.x + (Cinema.sorte(i, 5) - 0.5f) * q.raio).roundToInt(), (q.y - 1f).roundToInt(), (3f * sin(k * PI.toFloat())).roundToInt(), cs[3])
            }
            return
        }
        if (q.visual == Visual.RAIO_MIUDO) {
            if (depois in 0f..0.2f) Pedacos.relampago(p, q.x + (Cinema.sorte(1, semente) - 0.5f) * 26f, max(m.vista.y0, q.y - 120f), q.x, q.y, 2.8f * (1f - depois / 0.26f), semente + (depois * 24f).toInt(), cs, 4)
            return
        }
        if (daMao(q)) {
            if (q.caiu) return
            val k = (q.idade / q.atraso).coerceIn(0f, 1f)
            val dx = q.x - q.deX
            val dy = q.y - q.deY
            val alto = (if (q.visual == Visual.VIROTE_DE_LUZ) 34f else 17f) + 0.16f * sqrt(dx * dx + dy * dy)
            fun em(f: Float) = (q.deX + dx * f) to (q.deY - 12f + (dy + 8f) * f - sin(f * PI.toFloat()) * alto)
            val (x, y) = em(k)
            val (ax, ay) = em(max(0f, k - 0.05f))
            val a = atan2(y - ay, x - ax)
            if (q.visual == Visual.BOLA_DE_FERRO) p.brilhando(0f) { Colossos.corrente(p, h.x + lado * 5f, h.y - 10f, x, y, 5f, m.ferro, 6f * (1f - k)) }
            if (q.visual == Visual.VIROTE_DE_LUZ || q.elemento == Elemento.FOGO) for (i in 1..5) {
                val (bx, by) = em(max(0f, k - 0.05f * i))
                Pedacos.um(p, m.graoDe(q.elemento), bx, by, 0f, -1f, 0.15f * i, i, cs)
            }
            ar.desenhar(p, q.visual, q.elemento, x, y, a, q.idade, cs)
            return
        }
        // Do céu: só aparece no fim da espera, já caindo depressa.
        val cai = when (q.visual) {
            Visual.LUA_QUE_CAI -> 0.34f
            Visual.COMETA -> 0.3f
            else -> 0.2f
        }
        val k = Cinema.fase(q.idade, q.atraso - cai, q.atraso)
        if (k <= 0f) return
        val inclina = when (q.visual) {
            Visual.COMETA -> 74f
            Visual.LUA_QUE_CAI, Visual.LANCA_QUE_CAI -> 0f
            Visual.ESTRELA_QUE_CAI, Visual.GRANIZO -> 30f
            else -> 22f
        } * -lado
        val alto = 128f
        val a = atan2(alto, -inclina)
        if (!q.caiu) {
            val x = q.x + inclina * (1f - k)
            val y = q.y - 3f - alto * (1f - k)
            when (q.visual) {
                Visual.FLECHA_QUE_CAI -> p.traco(x - cos(a) * 34f, y - sin(a) * 34f, x, y, 0.5f, 1.8f, Cor.comAlfa(Paleta.BRANCO, 170))
                Visual.LANCA_QUE_CAI -> p.traco(x, y - 58f, x, y, 0.8f, 7f, Cor.comAlfa(cs[3], 120))
                Visual.ESTRELA_QUE_CAI, Visual.GRANIZO -> {
                    p.traco(x - cos(a) * 36f, y - sin(a) * 36f, x, y, 0.6f, 6.4f, Cor.comAlfa(cs[2], 170))
                    p.traco(x - cos(a) * 25f, y - sin(a) * 25f, x, y, 0.5f, 3f, Cor.comAlfa(cs[4], 220))
                }
                else -> Unit
            }
            ar.desenhar(p, q.visual, q.elemento, x, y, a, q.idade, cs)
        } else if (q.visual == Visual.FLECHA_QUE_CAI || q.visual == Visual.LANCA_QUE_CAI) {
            // Cravada, ainda tremendo; pisca antes de sumir.
            if (depois > 0.2f && (depois * 30f).toInt() % 2 == 0) return
            ar.desenhar(p, q.visual, q.elemento, q.x, q.y + 1f, a + sin(depois * 70f) * 0.07f * (1f - depois / 0.3f), 0f, cs)
        }
    }

    // ---- O que fica no chão ------------------------------------------------------------------------------------------------------

    private fun zonaNoChao(p: Pincel, z: ZonaDaUlt, cs: IntArray) {
        val entra = Cinema.suave(Cinema.fase(z.idade, 0f, 0.18f))
        val sai = ((z.duracao - z.idade) / 0.35f).coerceIn(0f, 1f)
        val vive = min(entra, sai)
        val r = z.raio * (0.4f + 0.6f * entra)
        val x = z.x.roundToInt()
        val y = z.y.roundToInt()
        val semente = z.x.toInt()
        when (z.visual) {
            Visual.NUVEM -> if (z.elemento == Elemento.RAIO) {
                p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(Paleta.PRETO, (90 * vive).toInt())) }
                Cinema.anel(p, x, y, r, r * ACH, 1.4f, Cor.comAlfa(cs[2], (150 * vive).toInt()))
            } else {
                p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[0], (120 * vive).toInt())) }
                nevoa(p, z, cs, vive, atras = true)
            }
            Visual.CANTEIRO -> {
                m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[1], (130 * vive).toInt()))
                Cinema.anel(p, x, y, r, r * ACH, 1.6f, Cor.comAlfa(cs[3], (190 * vive).toInt()))
                for (i in 0 until 34) {
                    val b = Cinema.sorte(i, 61) * Cinema.VOLTA
                    val d = z.raio * 0.94f * sqrt(Cinema.sorte(i, 62))
                    val k = (Cinema.fase(z.idade, 0.02f + 0.25f * d / z.raio, 0.2f + 0.3f * d / z.raio) * sai)
                    val fx = (z.x + cos(b) * d).roundToInt()
                    val fy = (z.y + sin(b) * d * ACH).roundToInt()
                    if (i % 3 == 0) Pedacos.flor(p, fx, fy, (7f * k + (Cinema.sorte(i, 63) * 2f)).toInt().coerceAtMost((8f * k).toInt()), FLORES[i / 3 % FLORES.size], cs[2])
                    else if (k > 0.3f) {
                        p.linhaV(fx, fy - (4f * k).toInt(), (4f * k).toInt(), cs[2])
                        p.linhaV(fx + 1, fy - (3f * k).toInt(), (3f * k).toInt(), cs[3])
                    }
                }
            }
            Visual.CIRCULO -> {
                m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[2], ((58 + 18 * sin(relogio * 5f)) * vive).toInt()))
                Cinema.circulo(p, x, y, z.raio, ACH, relogio * 1.4f, entra, Cor.comAlfa(cs[4], (235 * sai).toInt()), Cor.comAlfa(cs[3], (170 * sai).toInt()), 6)
            }
            Visual.MASTRO -> {
                Cinema.anel(p, x, y, r, r * ACH, 1.6f, Cor.comAlfa(cs[3], (160 * vive).toInt()))
                Gigantes.rachaduras(p, z.x, z.y, 13f * entra, 1f, 0.4f + 0.4f * sin(relogio * 14f), cs, semente, 6, sai)
            }
            Visual.CEM_OLHOS -> {
                p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[0], (200 * vive).toInt())) }
                Cinema.anel(p, x, y, r, r * ACH, 2f, Cor.comAlfa(cs[2], (220 * vive).toInt()))
                val olhado = m.batalha.inimigos.filter { it.vivo }.minByOrNull { abs(it.x - z.x) + abs(it.y - z.y) }
                for (i in 0 until 10) {
                    val b = i * Cinema.VOLTA * 0.382f + 0.5f
                    val d = z.raio * 0.8f * sqrt((i + 0.35f) / 10f)
                    val ox = z.x + cos(b) * d
                    val oy = z.y + sin(b) * d * ACH
                    val nasce = Cinema.mola(Cinema.fase(z.idade, 0.04f * i, 0.04f * i + 0.2f)) * sai
                    // Cada um pisca na hora dele.
                    val ciclo = (relogio * 0.9f + Cinema.sorte(i, 5)) % 1f
                    val abre = nasce * (if (ciclo < 0.12f) abs(ciclo - 0.06f) / 0.06f else 1f)
                    val dx = ((olhado?.x ?: h.x) - ox) / 30f
                    val dy = ((olhado?.y ?: h.y) - oy) / 24f
                    Colossos.olho(p, ox, oy, 6.5f + 3f * Cinema.sorte(i, 6), abre, dx.coerceIn(-1f, 1f), dy.coerceIn(-1f, 1f), cs)
                }
            }
            Visual.PLANTA -> {
                p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, 15f * vive, 10f * vive, Cor.comAlfa(Gigantes.TERRA[0], 230)) }
                Gigantes.rachaduras(p, z.x, z.y, 22f * entra, 1f, 0f, Gigantes.TERRA, semente, 7, 0.8f * sai)
                Cinema.anel(p, x, y, r, r * ACH, 1.2f, Cor.comAlfa(cs[2], (110 * vive).toInt()))
            }
            Visual.POCA -> {
                Colossos.redemoinho(p, z.x, z.y, r * (0.5f + 0.5f * sai), z.idade * 0.8f, cs, 0.72f * sai)
                val k = (z.idade * 1.1f) % 1f
                Cinema.anel(p, x, y, r * k, r * k * ACH, 1.6f, Cor.comAlfa(cs[4], (170 * (1f - k) * sai).toInt()))
            }
            Visual.MURO -> {
                val n = (z.comprimento / 5f).toInt()
                p.brilhando(0f) {
                    for (i in 0..n) m.impactos.elipse(p, z.x + cos(z.angulo) * i * 5f, z.y + sin(z.angulo) * i * 5f * ACH, 7f, 5f, Cor.comAlfa(Paleta.PRETO, (60 * vive).toInt()))
                }
            }
            Visual.CHUVA -> {
                if (z.elemento == Elemento.GELO) {
                    m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[2], (95 * vive).toInt()))
                    m.impactos.elipse(p, z.x, z.y, r * 0.8f, r * 0.8f * ACH, Cor.comAlfa(cs[3], (85 * vive).toInt()))
                    // A neve que junta no chão.
                    for (i in 0 until 46) {
                        val b = Cinema.sorte(i, 91) * Cinema.VOLTA
                        val d = z.raio * 0.95f * sqrt(Cinema.sorte(i, 92))
                        if (Cinema.sorte(i, 93) > entra * z.idade * 1.4f) continue
                        val nx = (z.x + cos(b) * d).roundToInt()
                        val ny = (z.y + sin(b) * d * ACH).roundToInt()
                        p.linhaH(nx, ny, 2 + i % 3, Cor.comAlfa(Paleta.BRANCO, (215 * sai).toInt()))
                        p.linhaH(nx, ny + 1, 2 + i % 2, Cor.comAlfa(cs[2], (150 * sai).toInt()))
                    }
                }
                else p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(Paleta.PRETO, (70 * vive).toInt())) }
                Cinema.anel(p, x, y, r, r * ACH, 1.6f, Cor.comAlfa(cs[3], (170 * vive).toInt()))
            }
            Visual.RODOPIO -> rodopio(p, z, cs, vive, atras = true)
            Visual.BRASEIRO -> if (z.comprimento > 0f) {
                pecas.fenda(p, z.x, z.y, z.angulo, z.comprimento * entra, cs, 0.55f * sai, semente)
            } else {
                p.brilhando(0f) { m.impactos.elipse(p, z.x, z.y, r * 0.94f, r * 0.94f * ACH, Cor.comAlfa(Paleta.PRETO, (125 * vive).toInt())) }
                Gigantes.rachaduras(p, z.x, z.y, r, 1f, 0.6f + 0.35f * sin(relogio * 6f), cs, semente, 9, sai)
            }
            Visual.FACAS_EM_VOLTA -> facas(p, z, cs, vive, atras = true)
            else -> Unit
        }
    }

    private fun zona(p: Pincel, z: ZonaDaUlt, cs: IntArray) {
        val entra = Cinema.suave(Cinema.fase(z.idade, 0f, 0.18f))
        val sai = ((z.duracao - z.idade) / 0.35f).coerceIn(0f, 1f)
        val vive = min(entra, sai)
        when (z.visual) {
            Visual.NUVEM -> if (z.elemento == Elemento.RAIO) {
                val alto = z.y - 50f
                Gigantes.nuvem(p, z.x, alto, z.raio * 1.5f, z.idade, vive, Gigantes.TEMPESTADE, 3)
                val q = (relogio * 13f).toInt()
                if (vive > 0.8f && Cinema.sorte(q, 7) > 0.55f) {
                    val bx = z.x + (Cinema.sorte(q, 8) - 0.5f) * z.raio
                    Pedacos.relampago(p, bx - 11f, alto + 4f, bx + 13f, alto + 8f, 1.5f, q, cs, 2)
                }
                // A chuva miúda debaixo dela.
                for (i in 0 until 16) {
                    val f = (relogio * 2.6f + Cinema.sorte(i, 9)) % 1f
                    val gx = z.x + (Cinema.sorte(i, 10) - 0.5f) * z.raio * 1.5f
                    val gy = alto + 6f + 44f * f
                    if (vive > 0.5f) p.traco(gx, gy, gx - 1.5f, gy + 6f, 0.8f, 0.8f, Cor.comAlfa(cs[2], 190))
                }
            } else {
                nevoa(p, z, cs, vive, atras = false)
                val g = if (z.elemento == Elemento.VENENO) Grao.BOLHA else Grao.SOMBRA
                for (i in 0 until 11) {
                    val f = (relogio * 0.9f + Cinema.sorte(i, 21)) % 1f
                    val b = Cinema.sorte(i, 22) * Cinema.VOLTA
                    val d = z.raio * 0.85f * sqrt(Cinema.sorte(i, 23))
                    Pedacos.um(p, g, z.x + cos(b) * d + sin(f * 6f + i) * 2f, z.y + sin(b) * d * ACH - 3f - 20f * f, 0f, -1f, max(f, 1f - vive), i, cs)
                }
            }
            Visual.CANTEIRO -> for (i in 0 until 12) {
                val f = (relogio * 0.7f + Cinema.sorte(i, 31)) % 1f
                val b = Cinema.sorte(i, 32) * Cinema.VOLTA
                val d = z.raio * 0.9f * sqrt(Cinema.sorte(i, 33))
                Pedacos.um(p, if (i % 3 == 0) Grao.PETALA else if (i % 3 == 1) Grao.LUZ else Grao.FOLHA, z.x + cos(b) * d + sin(f * 7f + i) * 3f, z.y + sin(b) * d * ACH - 4f - 24f * f, 0f, -1f, max(f, 1f - vive), i, cs, 0.8f)
            }
            Visual.CIRCULO -> {
                for (i in 0 until 14) {
                    val f = (relogio * 0.8f + Cinema.sorte(i, 41)) % 1f
                    val b = i * Cinema.VOLTA / 14f + relogio * 0.5f
                    Pedacos.um(p, Grao.LUZ, z.x + cos(b) * z.raio * 0.94f, z.y + sin(b) * z.raio * 0.94f * ACH - 26f * f, 0f, -1f, max(f, 1f - vive), i, cs)
                }
                if (m.u.arma == Arma.LANTERNA_SAGRADA) lanterna(p, z, cs, vive)
            }
            Visual.MASTRO -> {
                // A lança cravada, com o raio que desce e sobe por ela.
                val cai = 1f - Cinema.acelera(Cinema.fase(z.idade, 0f, 0.1f))
                val treme = sin(z.idade * 60f) * 0.1f * (1f - Cinema.fase(z.idade, 0.1f, 0.4f))
                val esc = 0.36f
                val alto = Gigantes.alcance(m.u.arma) * esc
                if (sai > 0.05f) Gigantes.arma(p, m.u.arma, cs, z.x, z.y - alto * 0.9f - 70f * cai, PI.toFloat() + treme, esc, alfa = sai)
                val q = (relogio * 18f).toInt()
                if (cai <= 0f) for (i in 0..2) {
                    val b = Cinema.sorte(i, q) * Cinema.VOLTA
                    val d = 10f + 12f * Cinema.sorte(i, q + 1)
                    Pedacos.relampago(p, z.x, z.y - alto * (0.4f + 0.5f * i), z.x + cos(b) * d, z.y - alto * (0.4f + 0.5f * i) + sin(b) * d * 0.7f, 1.3f * sai, q + i, cs, 1)
                }
            }
            Visual.PLANTA -> {
                // Ela dá o bote a cada mordida.
                val ciclo = (z.idade % MORDE) / MORDE
                val boca = if (ciclo < 0.12f) ciclo / 0.12f * 0.2f else min(1f, (ciclo - 0.12f) * 1.5f)
                Colossos.carnivora(p, z.x, z.y, 33f, Cinema.mola(Cinema.fase(z.idade, 0f, 0.3f)) * sai, relogio, boca, m.lado, cs)
            }
            Visual.POCA -> for (i in 0 until 9) {
                val f = (relogio * 1.5f + Cinema.sorte(i, 51)) % 1f
                val b = Cinema.sorte(i, 52) * Cinema.VOLTA
                val d = z.raio * 0.85f * sqrt(Cinema.sorte(i, 53))
                Pedacos.um(p, Grao.GOTA, z.x + cos(b) * d, z.y + sin(b) * d * ACH - 15f * sin(f * PI.toFloat()), 0f, if (f < 0.5f) -1f else 1f, max(0.3f, 1f - vive), i, cs, 0.9f)
            }
            Visual.MURO -> {
                val n = (z.comprimento / 5f).toInt()
                val ordem = (0..n).sortedBy { z.y + sin(z.angulo) * it * 5f }
                for (fila in 0..1) for (i in ordem) {
                    val d = i * 5f + fila * 2.5f
                    val k = Cinema.mola(Cinema.fase(z.idade, 0.011f * i, 0.011f * i + 0.2f)) * sai
                    Pedacos.chama(p, z.x + cos(z.angulo) * d, z.y + sin(z.angulo) * d * ACH + fila * 5f, 9f, (if (fila == 0) 23f + 9f * Cinema.sorte(i, 3) else 13f + 7f * Cinema.sorte(i, 4)) * k, relogio, cs, i * 2 + fila)
                }
                for (i in 0 until 9) {
                    val f = (relogio * 1.3f + Cinema.sorte(i, 54)) % 1f
                    val d = z.comprimento * Cinema.sorte(i, 55)
                    Pedacos.um(p, Grao.CHAMA, z.x + cos(z.angulo) * d, z.y + sin(z.angulo) * d * ACH - 14f - 24f * f, 0f, -1f, max(f, 1f - vive), i, cs, 0.7f)
                }
            }
            Visual.CHUVA -> chuva(p, z, cs, vive)
            Visual.RODOPIO -> rodopio(p, z, cs, vive, atras = false)
            Visual.BRASEIRO -> if (z.comprimento > 0f) {
                val n = (z.comprimento / 8f).toInt()
                for (i in 0..n) {
                    val d = i * 8f
                    Pedacos.chama(p, z.x + cos(z.angulo) * d, z.y + sin(z.angulo) * d * ACH + 2f + (i % 2) * 2f, 5.6f, (8f + 6f * Cinema.sorte(i, 3)) * Cinema.fase(z.idade, 0.015f * i, 0.015f * i + 0.14f) * sai, relogio, cs, i)
                }
            } else {
                val n = 11
                val lugares = (0 until n).map { i -> val b = i * Cinema.VOLTA * 0.382f; val d = z.raio * 0.88f * sqrt((i + 0.5f) / n); Triple(z.x + cos(b) * d, z.y + sin(b) * d * ACH, i) }.sortedBy { it.second }
                for ((x, y, i) in lugares) Pedacos.chama(p, x, y + 2f, 6f, (9f + 6f * Cinema.sorte(i, 3)) * vive, relogio, cs, i)
            }
            Visual.FACAS_EM_VOLTA -> facas(p, z, cs, vive, atras = false)
            else -> Unit
        }
    }

    /** A névoa rente ao chão, em bolotas que respiram e giram devagar; a metade de trás fica atrás das figuras. */
    private fun nevoa(p: Pincel, z: ZonaDaUlt, cs: IntArray, vive: Float, atras: Boolean) {
        massa.limpar()
        for (i in 0 until 17) {
            val b = i * Cinema.VOLTA * 0.382f + relogio * (if (i % 2 == 0) 0.32f else -0.24f)
            val d = z.raio * 0.9f * sqrt((i + 0.5f) / 17f) * (0.5f + 0.5f * vive)
            if ((sin(b) < 0f) != atras) continue
            massa.por(z.x + cos(b) * d, z.y - 5f + sin(b) * d * ACH - 2f * sin(relogio * 2f + i), (6f + 4.5f * Cinema.sorte(i, 71) + 1.2f * sin(relogio * 3f + i * 2f)) * vive, 0.42f)
        }
        val tons = if (atras) intArrayOf(cs[0], cs[0], cs[1], cs[1], cs[2]) else intArrayOf(cs[1], cs[1], cs[1], cs[2], cs[3])
        p.brilhando(Pedacos.luzDe(z.elemento) * 0.4f) { massa.pintar(p, tons, alfa = (if (atras) 0.8f else 0.58f) * vive, volume = 0.4f) }
    }

    /** A lanterna que fica acesa no meio do círculo, balançando no ar. */
    private fun lanterna(p: Pincel, z: ZonaDaUlt, cs: IntArray, vive: Float) {
        if (vive < 0.1f) return
        val x = z.x + sin(relogio * 2f) * 1.5f
        val y = z.y - 17f + sin(relogio * 3f) * 1.5f
        Colossos.fachos(p, x, y, 6f, 17f * vive, 8, relogio * 0.6f, Cor.comAlfa(cs[3], (140 * vive).toInt()))
        val px = x.roundToInt()
        val py = y.roundToInt()
        p.brilhando(0f) {
            p.retangulo(px - 4, py - 6, 9, 13, Paleta.CONTORNO)
            p.retangulo(px - 3, py - 8, 7, 2, Paleta.CONTORNO)
            p.retangulo(px - 3, py - 5, 7, 11, LATAO)
        }
        p.retangulo(px - 2, py - 3, 5, 7, cs[3])
        Pedacos.chama(p, x + 0.5f, y + 3f, 4f, 7f, relogio, cs, 3)
    }

    /** A chuva de flechas, ou a nevasca: cada uma cai no lugar dela e recomeça. */
    private fun chuva(p: Pincel, z: ZonaDaUlt, cs: IntArray, vive: Float) {
        val gelo = z.elemento == Elemento.GELO
        val n = if (gelo) 58 else 15
        val volta = if (gelo) 0.62f else 0.5f
        for (i in 0 until n) {
            val t = z.idade + volta * Cinema.sorte(i, 81)
            val vez = (t / volta).toInt()
            val f = t % volta / volta
            val b = Cinema.sorte(i, vez * 3 + 82) * Cinema.VOLTA
            val d = z.raio * 0.92f * sqrt(Cinema.sorte(i, vez * 3 + 83))
            val x = z.x + cos(b) * d
            val y = z.y + sin(b) * d * ACH
            if (vive < 0.6f && i % 2 == 0) continue
            if (gelo) {
                val gx = x - (1f - f) * 34f + sin(f * 9f + i) * 2f
                val gy = y - (1f - f) * 52f
                if (i % 6 == 0) Pedacos.um(p, Grao.GELO, gx, gy, 0.6f, 0.8f, 0.2f, i, cs, 1.1f)
                else if (i % 3 == 0) p.traco(gx - 5f, gy - 7.6f, gx, gy, 0.6f, 1.6f, Cor.comAlfa(Paleta.BRANCO, 225))
                else {
                    p.ponto(gx.roundToInt(), gy.roundToInt(), Paleta.BRANCO)
                    p.ponto(gx.roundToInt() - 1, gy.roundToInt(), cs[4])
                    if (i % 3 == 0) p.ponto(gx.roundToInt(), gy.roundToInt() - 1, cs[4])
                }
            } else if (f < 0.42f) {
                val k = f / 0.42f
                val a = atan2(92f, 18f * m.lado)
                val ax = x - 18f * m.lado * (1f - k)
                val ay = y - 92f * (1f - k)
                p.traco(ax - cos(a) * 26f, ay - sin(a) * 26f, ax, ay, 0.5f, 1.4f, Cor.comAlfa(Paleta.BRANCO, 140))
                ar.flecha(p, ax, ay, cos(a), sin(a), 17f, cs)
            } else if (f < 0.86f || (f * 40f).toInt() % 2 == 0) {
                val a = atan2(92f, 18f * m.lado)
                ar.flecha(p, x, y + 1f, cos(a), sin(a), 14f, cs)
                Pedacos.voam(p, Grao.TERRA, x, y, 3, 7f, (f - 0.42f) * volta, 0.2f, cs, i, alto = 1f, tamanho = 0.7f)
            }
        }
        if (gelo) for (i in 0 until 5) {
            // As lufadas de vento, que rodam em volta do lugar.
            val a = relogio * (3.4f + 0.5f * i) + i * 1.9f
            val rr = z.raio * (0.45f + 0.13f * i)
            p.arco(z.x, z.y - 4f - i * 7f, rr, rr * ACH * 0.8f, 2.2f, a, 0.62f, Cor.comAlfa(if (i % 2 == 0) Paleta.BRANCO else cs[3], (170 * vive).toInt()))
        }
    }

    /** O herói girando com a arma: dois cortes que não param de dar a volta e a poeira que eles puxam. */
    private fun rodopio(p: Pincel, z: ZonaDaUlt, cs: IntArray, vive: Float, atras: Boolean) {
        val s = m.lado
        val r = z.raio * 1.02f
        val cy = z.y - 8f
        val gira = z.idade * 15f * s
        if (atras) for (i in 0..1) {
            val k = (z.idade * 2.4f + i * 0.5f) % 1f
            Cinema.anel(p, z.x.roundToInt(), z.y.roundToInt(), r * (0.5f + 0.6f * k), r * (0.5f + 0.6f * k) * ACH, 3f * (1f - k), Cor.comAlfa(Gigantes.POEIRA[3], (190 * (1f - k) * vive).toInt()))
        }
        if (vive > 0.05f) p.metade(z.x, cy, r, atras) {
            for (i in 0..1) {
                val a = gira + i * PI.toFloat()
                Gigantes.talho(p, z.x, cy, r, r * 0.6f, a - s * 2.5f, a, 8.5f * vive, cs, 0f, 1f)
                Gigantes.talho(p, z.x, cy + 3f, r * 0.74f, r * 0.74f * 0.6f, a - s * 2.1f, a, 4f * vive, cs, 0f, 1f, alfa = 0.6f)
            }
        }
        for (i in 0 until 10) {
            val b = gira * 0.5f + i * Cinema.VOLTA / 10f
            if ((sin(b) < 0f) != atras) continue
            val f = (z.idade * 2f + Cinema.sorte(i, 91)) % 1f
            Pedacos.um(p, if (i % 2 == 0) Grao.ACO else Grao.TERRA, z.x + cos(b) * r * (0.8f + 0.4f * f), z.y - 4f + sin(b) * r * ACH * (0.8f + 0.4f * f) - 9f * f, cos(b), sin(b), f, i, cs, vive)
        }
    }

    /** As facas que dão a volta no herói, cada uma girando, com o rastro no ar. */
    private fun facas(p: Pincel, z: ZonaDaUlt, cs: IntArray, vive: Float, atras: Boolean) {
        if (vive <= 0.05f) return
        val r = z.raio * 0.86f * vive
        val cy = z.y - 9f
        if (z.duracao - z.idade < 0.3f && pisca(z.duracao - z.idade)) return
        for (i in 0 until 6) {
            val a = z.idade * 6.4f + i * Cinema.VOLTA / 6f
            if ((sin(a) < 0f) != atras) continue
            val x = z.x + cos(a) * r
            val y = cy + sin(a) * r * 0.6f
            for (j in 1..5) {
                val b0 = a - j * 0.13f
                val b1 = a - (j - 1) * 0.13f
                p.traco(z.x + cos(b0) * r, cy + sin(b0) * r * 0.6f, z.x + cos(b1) * r, cy + sin(b1) * r * 0.6f, 2.6f - j * 0.4f, 3f - j * 0.4f, Cor.comAlfa(if (j < 3) cs[4] else cs[3], 200 - j * 30))
            }
            ar.faca(p, x, y, a + PI.toFloat() / 2f, 6.5f)
        }
    }

    // ---- As armadilhas ---------------------------------------------------------------------------------------------------------------

    private fun armadilha(p: Pincel, a: ArmadilhaDaUlt, cs: IntArray, noChao: Boolean) {
        if (a.disparou >= 0f) return
        if (!a.pronta) {
            if (noChao) {
                sombra(p, a.x, a.y, 6f)
                return
            }
            // Voando da mão até o lugar dela.
            val k = (a.idade / a.arma).coerceIn(0f, 1f)
            val x = a.deX + (a.x - a.deX) * k
            val y = a.deY - 10f + (a.y - a.deY + 10f) * k - sin(k * PI.toFloat()) * 18f
            if (a.visual == Visual.MINA) mina(p, x, y, true)
            else p.brilhando(0f) { for (frente in listOf(false, true)) Colossos.mandibula(p, x, y, 9f, 0.9f - 0.8f * k, frente, m.ferro) }
            return
        }
        val falta = a.duracao - a.idade
        if (!noChao || pisca(falta)) return
        val assenta = Cinema.mola(Cinema.fase(a.idade, a.arma, a.arma + 0.14f))
        if (a.visual == Visual.MINA) mina(p, a.x, a.y, (relogio * 3f).toInt() % 2 == 0)
        else p.brilhando(0f) {
            sombra(p, a.x, a.y + 1f, 13f)
            for (frente in listOf(false, true)) Colossos.mandibula(p, a.x, a.y, 11f * assenta, 0.08f, frente, m.ferro)
            // O brilho que corre nos dentes.
            val f = (relogio * 0.8f + a.x * 0.01f) % 1f
            if (f < 0.3f) Cinema.estrela(p, (a.x - 9f + 60f * f).roundToInt(), (a.y - 2f).roundToInt(), 2, m.ferro[4])
        }
    }

    /** A mina: um disco de ferro com a luz que pisca. */
    private fun mina(p: Pincel, x: Float, y: Float, acesa: Boolean) {
        p.brilhando(0f) {
            m.impactos.elipse(p, x, y + 1f, 9f, 5.6f, Paleta.CONTORNO)
            m.impactos.elipse(p, x, y, 8f, 4.6f, m.ferro[1])
            m.impactos.elipse(p, x, y - 1f, 6.4f, 3.6f, m.ferro[2])
        }
        val cs = CoresDaUlt.SANGUE
        p.brilhando(if (acesa) 0.8f else 0f) {
            m.impactos.elipse(p, x, y - 2f, 2.6f, 1.9f, if (acesa) cs[3] else cs[1])
            if (acesa) p.ponto(x.roundToInt() - 1, y.roundToInt() - 3, cs[4])
        }
    }

    // ---- O herói que avança e que salta ---------------------------------------------------------------------------------------------------

    private fun saltoNoChao(p: Pincel, s: SaltoDaUlt, cs: IntArray) {
        // O anel onde ele vai pousar e o vento que fica para trás.
        val k = s.fracao
        val r = 15f * (1.7f - 0.7f * k)
        Cinema.anel(p, s.paraX.roundToInt(), s.paraY.roundToInt(), r, r * ACH, 1.6f, Cor.comAlfa(cs[4], (80 + 150 * k).toInt()))
        val y = h.y - s.alturaAgora - 6f
        val dx = s.paraX - s.deX
        val dy = s.paraY - s.deY - cos(k * PI.toFloat()) * s.altura * PI.toFloat() * 0.6f
        val d = max(1f, sqrt(dx * dx + dy * dy))
        for (i in -1..1) {
            val lx = -dy / d * i * 5f
            val ly = dx / d * i * 5f
            val longo = (if (i == 0) 24f else 16f) * min(1f, k * 5f)
            p.traco(h.x + lx - dx / d * (longo + 6f), y + ly - dy / d * (longo + 6f), h.x + lx - dx / d * 6f, y + ly - dy / d * 6f, 0.6f, 2.8f, if (i == 0) Paleta.BRANCO else cs[4])
        }
    }

    private fun corridaNoChao(p: Pincel, c: CorridaDaUlt, cs: IntArray) {
        val some = if (c.chegou) ((c.duracao - c.idade) / 0.3f).coerceIn(0f, 1f) else 1f
        val ux = cos(c.angulo)
        val uy = sin(c.angulo) * ACH
        if (c.visual == Visual.CARRO_DO_SOL) {
            // As labaredas que ele deixa na estrada e a roda de sol que gira atrás dele.
            var d = 6f
            var i = 0
            while (d < c.andou) {
                val velho = ((c.andou - d) / 110f + (1f - some) * 0.6f).coerceIn(0f, 1f)
                Pedacos.chama(p, c.deX + ux * d, c.deY + uy * d + 1f + (i % 2) * 2f, 7f, (15f + 6f * Cinema.sorte(i, 5)) * (1f - velho), relogio, cs, i++)
                d += 7f
            }
            Gigantes.sol(p, h.x - ux * 4f, h.y - 12f, 14.5f * some, relogio * 5f * m.lado, cs, 12)
            return
        }
        // Os riscos de velocidade no chão.
        for (i in -1..1) {
            val lx = -uy * i * 7f
            val ly = ux * i * 5f
            val ate = c.andou * (1f - 0.12f * abs(i))
            val de = ate * (1f - some) + max(0f, ate - 46f) * some
            if (ate - de < 3f) continue
            p.traco(c.deX + ux * de + lx, c.deY + uy * de + ly, c.deX + ux * ate + lx, c.deY + uy * ate + ly, 0.6f, 2.4f, Cor.comAlfa(if (c.elemento == Elemento.FISICO) Gigantes.POEIRA[4] else cs[3], (200 * some).toInt()))
        }
    }

    private fun corrida(p: Pincel, c: CorridaDaUlt, cs: IntArray) {
        val some = if (c.chegou) ((c.duracao - c.idade) / 0.3f).coerceIn(0f, 1f) else 1f
        val a = ImpactosDaHabilidade.naTela(c.angulo)
        val ux = cos(a)
        val uy = sin(a)
        val x = h.x
        val y = h.y - ALTO
        val entra = Cinema.fase(c.andou, 0f, 14f)
        if (some > 0.25f) {
            if (c.visual == Visual.ESCUDADA) impactos.escudo(p, x + ux * 11f, y + uy * 9f, 0.95f, cs, 0.95f * some)
            // A proa de vento na frente dele.
            val r = (if (c.visual == Visual.ESCUDADA) 17f else 14f) * entra * (0.7f + 0.3f * some)
            Colossos.meiaLua(p, x + ux * 9f, y + uy * 7f, a, r, cs, 0.88f * some)
        }
        for (i in 0 until 8) {
            val d = 8f + i * 8f
            if (d > c.andou) break
            val lado = (Cinema.sorte(i, 14) - 0.5f) * c.largura
            val g = if (c.elemento == Elemento.FISICO) Grao.TERRA else m.graoDe(c.elemento)
            Pedacos.um(p, g, x - ux * d - uy * lado, y + 6f - uy * d + ux * lado * ACH - 6f * Cinema.sorte(i, 15), -ux, -uy, (0.15f + 0.1f * i + (1f - some) * 0.4f).coerceAtMost(0.98f), i + (relogio * 24f).toInt(), cs)
        }
    }

    // ---- As correntes, as bicadas e as marcas ------------------------------------------------------------------------------------------------

    private fun cadeia(p: Pincel, c: CadeiaDaUlt, cs: IntArray) {
        var ax = c.deX
        var ay = c.deY - 10f
        for ((i, ponto) in c.caminho.withIndex()) {
            val (bx, by) = ponto
            val ha = c.idade - c.quando[i]
            when (c.visual) {
                Visual.FAISCA -> if (ha < 0.24f && i > 0 || ha < 0.24f && m.u.ult.elemento != Elemento.RAIO) for (j in 0..1) Pedacos.relampago(p, ax, ay, bx, by, 1.7f * (1f - ha / 0.28f), i * 7 + j * 31 + (ha * 24f).toInt(), cs, 2)
                Visual.RICOCHETE -> if (ha < 0.28f) {
                    val k = ha / 0.28f
                    val de = Cinema.acelera(k)
                    p.traco(ax + (bx - ax) * de, ay + (by - ay) * de, bx, by, 1f, 5f * (1f - k), cs[3])
                    p.traco(ax + (bx - ax) * de, ay + (by - ay) * de, bx, by, 0.6f, 2.4f * (1f - k), Paleta.BRANCO)
                    val d = max(1f, sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay)))
                    if (ha < 0.13f) ar.flecha(p, bx, by, (bx - ax) / d, (by - ay) / d, 18f, cs)
                }
                else -> if (ha < 0.22f) {
                    // O corte que ele dá ao aparecer do lado de cada um.
                    val k = ha / 0.22f
                    val s = if (i % 2 == 0) 1f else -1f
                    val abre = -0.5f + 1.05f * Cinema.suave(Cinema.fase(ha, -0.025f, 0.055f))
                    val de = -0.5f + 0.5f * Cinema.acelera(Cinema.fase(ha, 0.07f, 0.22f))
                    val lx = cos(s * 0.7f) * 46f
                    val ly = sin(s * 0.7f) * 46f
                    Pedacos.fio(p, bx + lx * de, by - 1f + ly * de, bx + lx * abre, by - 1f + ly * abre, 7f * (1f - k * k), cs, pico = 0.6f, curva = s * 6f)
                    Pedacos.voam(p, m.graoDe(c.elemento), bx, by + 9f, 6, 18f, ha, 0.22f, cs, i * 11, alto = 9f)
                }
            }
            ax = bx
            ay = by
        }
    }

    /** O corvo pousado no ar em volta do alvo: mergulha a cada bicada e sobe de novo. */
    private fun bicadas(p: Pincel, g: GolpesDaUlt) {
        val fim = g.duracao - g.idade
        val x = g.alvo.x
        val y = g.alvo.y - 12f - g.alvo.altura
        val lado = if (g.feitos % 2 == 0) 1f else -1f
        val desde = g.desdeOUltimo
        // Do golpe para fora (a subida) e de volta (o mergulho do próximo).
        val volta = g.intervalo
        val longe = if (g.feitos >= g.vezes) Cinema.suave(Cinema.fase(desde, 0f, 0.5f)) * 3f else sin((desde / volta).coerceIn(0f, 1f) * PI.toFloat())
        if (fim < 0.02f) return
        val cx = x + lado * (6f + 18f * longe)
        val cy = y - 20f * longe
        val dir = if (g.feitos >= g.vezes) lado else -lado
        p.brilhando(0f) { Colossos.corvo(p, cx, cy, dir, sin(relogio * 30f), 0.42f, m.negro, 1f, Tinta.SOLIDO) }
        for (i in 0 until 3) Pedacos.um(p, Grao.SOMBRA, cx + (i - 1) * 6f, cy + 5f + i * 2f, 0f, 1f, 0.4f + 0.15f * i, i, m.tons(g.elemento), 0.7f)
    }

    private fun marca(p: Pincel, mk: MarcaNoMonstro, cs: IntArray) {
        if (!mk.monstro.vivo) return
        val falta = mk.duracao - mk.idade
        if (pisca(falta)) return
        val alto = m.alturaDo(mk.monstro)
        when (mk.visual) {
            Visual.RETICULO -> {
                val k = Cinema.mola(Cinema.fase(mk.idade, 0f, 0.22f))
                Colossos.reticulo(p, mk.x, mk.y - alto * 0.5f - mk.monstro.altura, (alto * 0.42f).coerceIn(9f, 20f) * (2f - k), relogio, cs, min(1f, k))
            }
            Visual.GRILHOES -> grilhoes(p, mk, cs, atras = false)
            else -> Unit
        }
    }

    /** As fivelas que apertam o monstro: três cintas de couro em volta do corpo, com o fecho de metal. */
    private fun grilhoes(p: Pincel, mk: MarcaNoMonstro, cs: IntArray, atras: Boolean) {
        if (!mk.monstro.vivo || pisca(mk.duracao - mk.idade)) return
        val alto = m.alturaDo(mk.monstro).toFloat()
        val meia = (mk.monstro.raio * 1.35f + 2f).coerceIn(9f, 24f)
        for (i in 0..2) {
            val k = Cinema.mola(Cinema.fase(mk.idade, 0.05f * i, 0.05f * i + 0.14f))
            if (k <= 0f) continue
            val y = mk.y - mk.monstro.altura - alto * (0.2f + 0.24f * i)
            val rx = meia * (2.2f - 1.2f * k) * (if (i == 1) 1f else 0.9f)
            p.metade(mk.x, y, rx, atras) {
                p.arco(mk.x, y, rx + 1f, (rx + 1f) * 0.4f, 6f, 0f, 9f, cs[0])
                p.arco(mk.x, y, rx, rx * 0.4f, 3.8f, 0f, 9f, COURO)
                p.arco(mk.x, y - 1f, rx, rx * 0.4f, 1.2f, 0f, 9f, COURO_CLARO)
            }
            if (!atras && k > 0.7f) {
                val bx = mk.x.roundToInt() + (i - 1) * 3
                val by = (y + rx * 0.4f).roundToInt() - 2
                p.retangulo(bx - 3, by - 3, 7, 6, Paleta.CONTORNO)
                p.retangulo(bx - 2, by - 2, 5, 4, LATAO)
                p.retangulo(bx - 1, by - 1, 3, 2, COURO)
            }
        }
    }

    companion object {
        private const val ACH = 0.7f

        /** A que altura do chão vai o que voa baixo, em pixels do mapa. */
        private const val ALTO = 9f

        /** De quanto em quanto tempo a planta morde (o tique da zona dela). */
        private const val MORDE = 0.83f

        private val FLORES = intArrayOf(Cor.rgb(0xF8E070), Cor.rgb(0xF8F4E8), Cor.rgb(0xF08CC0), Cor.rgb(0xE85048))
        val LATAO = Cor.rgb(0xC89838)
        private val COURO = Cor.rgb(0x7A4A2A)
        private val COURO_CLARO = Cor.rgb(0xB07A48)
    }
}
