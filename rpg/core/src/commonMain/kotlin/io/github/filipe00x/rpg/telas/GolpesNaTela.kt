package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.combate.AnelDoGolpe
import io.github.filipe00x.rpg.combate.Aparo
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.CorDoRastro
import io.github.filipe00x.rpg.combate.Corda
import io.github.filipe00x.rpg.combate.Cravada
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Especial
import io.github.filipe00x.rpg.combate.EstrelaCadente
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.Feixe
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GolpeDoHeroi
import io.github.filipe00x.rpg.combate.GolpesDoHeroi
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Pancada
import io.github.filipe00x.rpg.combate.Particulas
import io.github.filipe00x.rpg.combate.Propriedade
import io.github.filipe00x.rpg.combate.RaioDoChoque
import io.github.filipe00x.rpg.combate.Terceiro
import io.github.filipe00x.rpg.combate.TipoDeParticula
import io.github.filipe00x.rpg.combate.TipoDeTiro
import io.github.filipe00x.rpg.combate.Tiro
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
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
 * O golpe normal do herói na tela, além do corpo dele (que é do [HeroiNaLuta]): o que acende na arma (a corda que estala, a
 * gema, o livro aberto, o clarão da besta), o rastro da lâmina, os tiros, os efeitos do acerto, as marcas no chão e os
 * estados que as armas deixam nos monstros. O 3º golpe é sempre maior.
 */
internal class GolpesNaTela(private val batalha: Batalha, private val lutador: HeroiNaLuta, private val noChao: NoChaoDoMapa) {
    private val h get() = batalha.heroi

    // ---- O que acende na arma ----------------------------------------------------------------

    /**
     * O que acende na arma no golpe [g], com o herói na [pose] e os pés em ([x], [y]): a magia que se junta na gema, na ponta
     * do cetro ou na palma, e o estalo dela quando sai. O aço não acende: só no 3º golpe a lâmina lampeja, no fim do preparo.
     */
    fun naMao(p: Pincel, g: GolpeDoHeroi, pose: PoseDaLuta, x: Int, y: Int) {
        if (pose.semArma) return
        val q = g.idade * 30f
        val c = g.contato.toFloat()
        val a = g.ataque
        val forte = g.terceiro
        val (px, py) = lutador.ponta(pose, x, y)
        // No fim de um golpe a magia do próximo já começa a se juntar: é o aviso que se vê (o preparo dela dura 2 quadros).
        val vem = if (batalha.alvo != null && q > c + 8f) ((q - (g.quadros - 6f)) / 6f).coerceIn(0f, 1f) * 0.8f else 0f
        val junta = if (q < c) 0.75f + 0.25f * (q + 1f) / c else vem
        when (a.familia) {
            FamiliaDeArma.CAJADO -> {
                val tons = TonsDoGolpe.de(corDoElemento(g), a.cor2)
                if (junta > 0f) juntando(p, px, py, junta, tons, forte)
                else if (a.forma != FormaDoAtaque.SOPRO) estalo(p, px, py, q - c, tons, forte)
                if (a.forma == FormaDoAtaque.SOPRO && q >= c && q <= c + 10f) sopro(p, px, py, g)
            }
            FamiliaDeArma.CETRO -> {
                val tons = TonsDoGolpe.de(a.cor1, a.cor2)
                if (junta > 0f) juntando(p, px, py, junta, tons, forte) else estalo(p, px, py, q - c, tons, forte)
            }
            FamiliaDeArma.GRIMORIO -> {
                val tons = TonsDoGolpe.de(a.cor1, a.cor2)
                letras(p, pose, x, y, q, c, tons, if (forte) 6 else 4)
                val (ox, oy) = lutador.outraMao(pose, x, y)
                // A sombra que se junta na palma: um caroço escuro com a borda acesa.
                if (junta > 0f) {
                    juntando(p, ox, oy, junta, tons, forte)
                    p.circuloCheio(ox, oy, if (forte) 2 else 1, Paleta.ROXO0)
                } else estalo(p, ox + if (h.esquerda) -2 else 2, oy, q - c, tons, forte)
            }
            else -> if (forte && q >= c - 2f && q < c) {
                val tons = TonsDoGolpe.de(a.cor1, a.cor2)
                p.linhaH(px - 2, py, 5, tons.claro)
                p.linhaV(px, py - 2, 5, tons.claro)
                p.ponto(px, py, Paleta.BRANCO)
            }
        }
    }

    /** A magia que se junta em ([x], [y]) com a força [k], de 0 a 1: uma bolinha acesa, e quatro pontos que entram nela. */
    private fun juntando(p: Pincel, x: Int, y: Int, k: Float, tons: TonsDoGolpe, forte: Boolean) {
        val r = ((if (forte) 3.4f else 2.4f) * k).roundToInt()
        p.circuloCheio(x, y, r, tons.meio)
        p.circuloCheio(x, y, r - 1, tons.claro)
        p.ponto(x, y, Paleta.BRANCO)
        val passo = (batalha.relogio * 15f).toInt() % 4
        val d = r + 5 - passo
        for (i in 0..3) {
            val a = i * PI.toFloat() / 2f + if (passo < 2) 0.5f else 0.9f
            p.ponto(x + (cos(a) * d).roundToInt(), y + (sin(a) * d).roundToInt(), if (i % 2 == 0) tons.claro else tons.meio)
        }
    }

    /** O estalo de uma magia que sai, a [idade] quadros do contato: a estrela do acerto, pequena, na ponta da arma. */
    private fun estalo(p: Pincel, x: Int, y: Int, idade: Float, tons: TonsDoGolpe, forte: Boolean) {
        if (idade < 0f || idade >= 4f) return
        PancadaNaTela.estrela(p, x, y, if (forte) 6 else 4, 4, if (idade < 2f) 0 else 1, tons.claro, tons.meio)
    }

    /** As letras que saem do livro aberto e giram em volta dele. */
    private fun letras(p: Pincel, pose: PoseDaLuta, x: Int, y: Int, q: Float, c: Float, tons: TonsDoGolpe, quantas: Int) {
        if (q > c + 7f) return
        val (mx, my) = lutador.mao(pose, x, y)
        val k = (q / (c + 4f)).coerceIn(0f, 1f)
        for (i in 0 until quantas) {
            // No fim, elas somem uma a uma.
            if (q > c + 2f && i < q - c - 2f) continue
            val volta = i * 2f * PI.toFloat() / quantas + (q / 2f).toInt() * 0.7f
            val lx = (mx + cos(volta) * (4f + 5f * k)).roundToInt()
            val ly = (my - 5f - k * 5f + sin(volta) * (2f + 2f * k)).roundToInt()
            val cor = if (i % 2 == 0) tons.claro else tons.meio
            p.linhaV(lx, ly, 3, cor)
            p.ponto(lx + 1, ly + i % 3, cor)
        }
    }

    /** O sopro do cajado do dragão: as labaredas saem da gema num leque, crescem no caminho e se apagam em brasa. */
    private fun sopro(p: Pincel, gx: Int, gy: Int, g: GolpeDoHeroi) {
        val f = ((g.idade * 30f - g.contato) / 11f).coerceIn(0f, 1f)
        val alcance = g.ataque.alcance + 6f
        val meia = g.ataque.angulo * 0.5f * PI.toFloat() / 180f
        val relogio = (batalha.relogio * 30f).toInt()
        for (i in 0 until 26) {
            val k = ((i * 7 + relogio * 2) % 26) / 26f
            if (k > f * 3f || f > 0.6f && (i % 3 == 0 || k < f - 0.4f)) continue
            val a = g.angulo + (ruido(i, g.posicao, 9) % 100 / 50f - 1f) * meia * (0.4f + 0.6f * k)
            val d = 3f + k * alcance
            val px = (gx + cos(a) * d).roundToInt()
            val py = (gy + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO - k * k * 5f).roundToInt()
            val r = (0.6f + 3f * sin(k * 2.7f)).roundToInt()
            val (fora, dentro) = when {
                k < 0.35f -> CorDoRastro.AMARELO to Paleta.BRANCO
                k < 0.6f -> CorDoRastro.LARANJA to CorDoRastro.AMARELO
                k < 0.8f -> CorDoRastro.VERMELHO to CorDoRastro.LARANJA
                else -> CorDoRastro.VERMELHO_ESCURO to CorDoRastro.VERMELHO
            }
            p.circuloCheio(px, py, r, fora)
            if (r > 1) p.circuloCheio(px, py + 1, r - 2, dentro)
        }
    }

    // ---- O golpe no chão e no alvo -----------------------------------------------------------

    /** Onde a marreta bate, no mapa, e o raio do estrago; null nas outras armas. */
    private fun marretada(g: GolpeDoHeroi): Triple<Float, Float, Float>? {
        val a = g.ataque
        if (a.forma != FormaDoAtaque.CIRCULO) return null
        if (g.terceiro && a.terceiro == Terceiro.TREMOR) return Triple(h.x, h.y, 30f)
        return Triple(h.x + cos(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA, h.y + sin(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA, a.largura)
    }

    /** O peso no chão, embaixo de todos: as rachaduras, que saem do meio em zigue-zague, e a roda de poeira. */
    private fun rachaduras(p: Pincel, g: GolpeDoHeroi) {
        val (cx, cy, raio) = marretada(g) ?: return
        val treme = raio > 20f
        val q = g.idade * 30f - g.contato
        val dura = if (treme) 14f else 9f
        if (q < 0f || q >= dura) return
        val abre = min(1f, (q + 1f) / 3f)
        val n = if (treme) 7 else 4
        val pedacos = if (treme) 4 else 3
        val x = cx.roundToInt()
        for (i in 0 until n) {
            var a = i * 2f * PI.toFloat() / n + x * 0.3f
            var px = cx
            var py = cy
            for (j in 0 until pedacos) {
                // No fim, as fendas se fecham do meio para fora.
                val some = q > dura - 4f && j < pedacos - 1 - (dura - q).toInt() / 2
                a += (Cinema.sorte(i * 5 + j, x) - 0.5f) * 1.1f
                val d = raio / pedacos * 0.85f * abre
                val nx = px + cos(a) * d
                val ny = py + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO
                if (!some) noChao.fenda(p, px, py, nx, ny)
                px = nx
                py = ny
            }
        }
        val quantos = if (treme) 12 else 6
        val k = q / dura
        val r = raio * (0.5f + 0.7f * Cinema.suave(k))
        for (i in 0 until quantos) {
            val a = i * 2f * PI.toFloat() / quantos + 0.3f
            poeirinha(p, cx + cos(a) * r, cy + sin(a) * r * EfeitosDeGolpe.ACHATAMENTO, k, i)
        }
    }

    /** Uma nuvenzinha de poeira nos tons do chão dali: cheia, e cada vez menor. */
    private fun poeirinha(p: Pincel, x: Float, y: Float, k: Float, semente: Int) {
        if (k >= 1f) return
        val (clara, escura) = noChao.poeiraDe(x.roundToInt(), y.roundToInt())
        val px = x.roundToInt()
        val py = (y - 3f * k).roundToInt()
        val r = if (k < 0.35f) 2 else if (k < 0.7f) 1 else 0
        p.circuloCheio(px, py, r, escura)
        p.circuloCheio(px - 1 + semente % 2, py - 1, r, clara)
    }

    /**
     * O que o golpe [g] deixa por cima de todos: as pedras que a marreta arranca, e o X das adagas no alvo, quando o herói já
     * está do outro lado dele.
     */
    fun rastro(p: Pincel, g: GolpeDoHeroi) {
        val q = g.idade * 30f - g.contato
        if (q < 0f) return
        val a = g.ataque
        marretada(g)?.let { (cx, cy, raio) ->
            val dura = if (raio > 20f) 14f else 9f
            val k = q / dura
            if (k >= 1f) return@let
            val pedra = batalha.mapa.terreno.bioma.pedra
            for (i in 0 until if (raio > 20f) 9 else 5) {
                val ang = i * 2.4f + cy
                val d = raio * (0.3f + 0.7f * Cinema.sorte(i, cy.toInt())) * Cinema.suave(k)
                val alto = (if (raio > 20f) 16f else 9f) * (0.5f + 0.5f * Cinema.sorte(i, cx.toInt() + 1)) * sin(k * PI.toFloat())
                val px = (cx + cos(ang) * d).roundToInt()
                val py = (cy + sin(ang) * d * EfeitosDeGolpe.ACHATAMENTO - alto).roundToInt()
                p.linhaH(px, py + 1, if (i % 3 == 0) 2 else 1, pedra[1])
                p.linhaH(px, py, if (i % 3 == 0) 2 else 1, pedra[3])
            }
        }
        if (a.familia == FamiliaDeArma.ADAGAS && g.terceiro && a.terceiro == Terceiro.ATRAVESSAR) {
            val tons = TonsDoGolpe.de(a.cor1, a.cor2)
            RastroDaArma.lente(p, g.alvoX - 9f, g.alvoY - 19f, g.alvoX + 9f, g.alvoY - 1f, tons, q)
            RastroDaArma.lente(p, g.alvoX + 9f, g.alvoY - 19f, g.alvoX - 9f, g.alvoY - 1f, tons, q - 1f)
        }
    }

    // ---- Os tiros ----------------------------------------------------------------------------

    /** A distância entre a ponta da arma, de onde cada magia sai, e o começo do caminho dela. */
    private val saidas = mutableMapOf<Tiro, Pair<Float, Float>>()

    /** Quanto o desenho da magia [t] ainda está fora do caminho: ela nasce na ponta da arma e entra nele aos poucos. */
    private fun desvio(t: Tiro): Pair<Float, Float> {
        val magia = t.tipo == TipoDeTiro.ORBE || t.tipo == TipoDeTiro.MAO || t.tipo == TipoDeTiro.CORVINHO
        if (!magia || t.andou >= ENTRA_NO_CAMINHO) return 0f to 0f
        val (dx, dy) = saidas.getOrPut(t) {
            saidas.keys.retainAll { it in batalha.tiros }
            val pose = lutador.pose()
            val x = h.x.roundToInt()
            val y = h.y.roundToInt()
            val (px, py) = if (t.tipo == TipoDeTiro.ORBE) lutador.ponta(pose, x, y) else lutador.outraMao(pose, x, y)
            px - (t.x - t.dx * t.andou) to py - (t.y - 9f - t.dy * t.andou)
        }
        val k = 1f - t.andou / ENTRA_NO_CAMINHO
        return dx * k to dy * k
    }

    /** Os tiros do herói: a flecha, o virote, o orbe, a mão de sombra, os corvinhos, a meia-lua, a faca e o machado. */
    fun tiro(p: Pincel, t: Tiro) {
        val (sx, sy) = desvio(t)
        val g = t.golpe
        val cor1 = g?.ataque?.cor1 ?: CorDoRastro.BRANCO
        val cor2 = g?.ataque?.cor2 ?: CorDoRastro.BRANCO
        val grande = g?.terceiro == true
        val x = t.x + sx
        val y = t.y - 9f + sy
        val dx = t.dx
        val dy = t.dy
        val ix = x.roundToInt()
        val iy = y.roundToInt()
        when (t.tipo) {
            TipoDeTiro.FLECHA -> {
                val tons = TonsDoGolpe.de(cor1, cor2)
                val comp = if (grande) 12f else 11f
                fio(p, x, y, dx, dy, comp + 1f, min(if (grande) 15f else 7f, t.andou), tons, grande)
                haste(p, x, y, dx, dy, comp, Paleta.MADEIRA3, Paleta.MADEIRA1)
                for (k in 0..3) for (lado in intArrayOf(-1, 1)) {
                    val d = comp - k
                    val l = lado * if (k < 3) 1.6f else 1f
                    p.ponto((x - dx * d - dy * l).roundToInt(), (y - dy * d + dx * l).roundToInt(), if (lado < 0) Paleta.BRANCO else tons.meio)
                }
                pontaDeFerro(p, x, y, dx, dy, tons.claro)
                if (grande) ar(p, x, y, dx, dy, tons)
            }
            TipoDeTiro.VIROTE -> {
                // O virote: curto e grosso, com aletas; o pesado empurra o ar na frente dele.
                val tons = TonsDoGolpe.de(cor1, cor2)
                val comp = if (grande) 10f else 8f
                fio(p, x, y, dx, dy, comp + 1f, min(if (grande) 16f else 8f, t.andou), tons, grande)
                haste(p, x, y, dx, dy, comp, Paleta.MADEIRA2, Paleta.MADEIRA0)
                haste(p, x - dy, y + dx, dx, dy, comp - 1f, Paleta.MADEIRA1, Paleta.MADEIRA0)
                for (k in 0..2) for (lado in intArrayOf(-1, 1)) {
                    val d = comp - k
                    p.ponto((x - dx * d - dy * lado * 2.4f).roundToInt(), (y - dy * d + dx * lado * 2.4f).roundToInt(), tons.escuro)
                }
                pontaDeFerro(p, x, y, dx, dy, tons.claro)
                if (grande) ar(p, x, y, dx, dy, tons)
            }
            TipoDeTiro.ORBE -> orbe(p, t, x, y, TonsDoGolpe.de(corDoElemento(g), cor2), grande)
            TipoDeTiro.MAO, TipoDeTiro.CORVINHO -> {
                // O S: a mão (ou o corvinho) vai de um lado para o outro do caminho.
                val lado = t.curva * sin(t.andou / 9f) * 4f
                val mx = x - dy * lado
                val my = y + dx * lado
                if (t.tipo == TipoDeTiro.MAO) mao(p, mx, my, dx, dy, cor1, if (grande) 1.1f else 0.8f, t.andou) else corvinho(p, mx.roundToInt(), my.roundToInt(), dx)
            }
            TipoDeTiro.MEIA_LUA -> {
                val tons = TonsDoGolpe.de(cor1, cor2)
                RastroDaArma.lua(p, x, y, dx, dy, 11f, 4.5f, tons)
                for (k in 1..2) if (t.andou > 5f * k) RastroDaArma.lua(p, x - dx * 4.5f * k, y - dy * 4.5f * k, dx, dy, 9f - k * 2f, 1f, tons)
            }
            TipoDeTiro.FACA -> {
                fio(p, x, y, dx, dy, 9f, min(6f, t.andou), TonsDoGolpe.de(cor1, cor2), false)
                haste(p, x, y, dx, dy, 6f, Paleta.PEDRA3, Paleta.PEDRA1)
                haste(p, x - dx * 6f, y - dy * 6f, dx, dy, 2f, Paleta.MADEIRA1, Paleta.MADEIRA0)
                p.ponto((x - dx * 5f - dy * 1.6f).roundToInt(), (y - dy * 5f + dx * 1.6f).roundToInt(), Paleta.OURO2)
                p.ponto((x - dx * 5f + dy * 1.6f).roundToInt(), (y - dy * 5f - dx * 1.6f).roundToInt(), Paleta.OURO2)
                p.ponto(ix, iy, Paleta.BRANCO)
            }
            TipoDeTiro.MACHADO -> {
                // O machado dele de verdade, girando em quartos de volta, com o fio do ar atrás da lâmina.
                val lado = if (dx < 0f) -1 else 1
                val giro = (batalha.relogio * 30f).toInt() * 45f
                val tons = TonsDoGolpe.de(cor1, cor2)
                RastroDaArma.arco(p, x, y, 11f, 11f, giro - 110f, giro - 10f, lado, tons, 2, 0)
                RastroDaArma.arco(p, x, y, 11f, 11f, giro + 70f, giro + 170f, lado, tons, 1, 1)
                lutador.corpo.armaSolta(giro % 360f, dx < 0f)?.desenhar(p, ix, iy)
            }
            TipoDeTiro.MAGIA, TipoDeTiro.BOLA_DE_FOGO -> Unit
        }
    }

    /** O orbe: uma bola de magia com o miolo aceso, sombra embaixo e uma cauda de bolinhas que serpenteia. */
    private fun orbe(p: Pincel, t: Tiro, x: Float, y: Float, tons: TonsDoGolpe, grande: Boolean) {
        val r = if (grande) 4 else 3
        for (k in (if (grande) 5 else 4) downTo 1) {
            val d = r + 2.4f * k
            if (d > t.andou + 3f) continue
            val s = sin(t.andou / 5f - k * 0.8f) * 0.4f * k
            val cor = if (k == 1) tons.claro else if (k < 4) tons.meio else tons.escuro
            p.circuloCheio((x - t.dx * d - t.dy * s).roundToInt(), (y - t.dy * d + t.dx * s).roundToInt(), if (k == 1) r - 1 else if (k < 4) 1 else 0, cor)
        }
        val ix = x.roundToInt()
        val iy = y.roundToInt()
        p.circuloCheio(ix, iy, r, tons.escuro)
        p.circuloCheio(ix, iy, r - 1, tons.meio)
        // Pulsa: o miolo claro cresce e diminui.
        val pulsa = (batalha.relogio * 10f).toInt() % 2
        p.circuloCheio(ix, iy - 1, r - 2 + if (grande) pulsa - 1 else 0, tons.claro)
        p.retangulo(ix - 1, iy - 1, 2, 2, Paleta.BRANCO)
        if (grande) for (k in 0 until 3) {
            val a = (batalha.relogio * 15f).toInt() * 0.8f + k * 2.094f
            p.ponto((x + cos(a) * 8f).roundToInt(), (y + sin(a) * 6f).roundToInt(), tons.claro)
        }
    }

    /** O ar que uma coisa rápida corta: um fio atrás dela (a [de] pixels da ponta), claro perto dela e quebrado no fim. */
    private fun fio(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, de: Float, comp: Float, tons: TonsDoGolpe, grosso: Boolean) {
        val n = comp.toInt()
        for (i in 0 until n) {
            if (i > n * 0.55f && i % 3 == 2) continue
            val px = (x - dx * (de + i)).roundToInt()
            val py = (y - dy * (de + i)).roundToInt()
            p.ponto(px, py, if (i < n * 0.4f) tons.claro else if (i < n * 0.75f) tons.meio else tons.escuro)
            if (grosso && i < n * 0.6f) if (abs(dx) > abs(dy)) p.ponto(px, py + 1, tons.meio) else p.ponto(px + 1, py, tons.meio)
        }
    }

    /** O ar que o tiro pesado empurra: dois fios que abrem em V da ponta dele. */
    private fun ar(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, tons: TonsDoGolpe) {
        for (k in 0..5) for (lado in intArrayOf(-1, 1)) {
            val d = k * 1.3f - 3f
            val l = lado * (1.6f + k * 0.55f)
            p.ponto((x - dx * d - dy * l).roundToInt(), (y - dy * d + dx * l).roundToInt(), if (k < 3) tons.claro else tons.meio)
        }
    }

    /** A haste de uma flecha: [comp] pixels para trás da ponta, de dois tons. */
    private fun haste(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, comp: Float, clara: Int, escura: Int) {
        p.linha((x - dx * comp).roundToInt(), (y - dy * comp).roundToInt() + if (abs(dx) > abs(dy)) 1 else 0, x.roundToInt(), y.roundToInt() + if (abs(dx) > abs(dy)) 1 else 0, escura)
        p.linha((x - dx * comp).roundToInt(), (y - dy * comp).roundToInt(), x.roundToInt(), y.roundToInt(), clara)
    }

    private fun pontaDeFerro(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, cor: Int) {
        for (k in 0..2) for (l in -(2 - k)..(2 - k)) {
            p.ponto((x + dx * k - dy * l * 0.8f).roundToInt(), (y + dy * k + dx * l * 0.8f).roundToInt(), if (l == 0) Paleta.BRANCO else Paleta.PEDRA3)
        }
        p.ponto((x + dx * 3f).roundToInt(), (y + dy * 3f).roundToInt(), cor)
    }

    /** A mão de sombra: a palma escura com a borda acesa, quatro garras abertas para a frente e o braço de fumaça atrás. */
    private fun mao(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, cor: Int, t: Float, andou: Float) {
        for (k in 6 downTo 1) {
            val d = 2.6f * k * t
            if (d > andou + 4f) continue
            val s = sin(batalha.relogio * 14f - k * 0.8f) * 0.3f * k
            p.circuloCheio((x - dx * d - dy * s).roundToInt(), (y - dy * d + dx * s).roundToInt(), (3.2f * t * (1f - k / 7f)).roundToInt(), if (k % 2 == 0) Paleta.ROXO1 else Paleta.ROXO0)
        }
        // Os dedos abrem e fecham no caminho: agarram.
        val abre = 0.75f + 0.25f * sin(andou / 6f)
        for (k in 0..3) {
            val l = (k - 1.5f) * 2.3f * t * abre
            val meioX = x + dx * 4.5f * t - dy * l * 1.3f
            val meioY = y + dy * 4.5f * t + dx * l * 1.3f
            val fimX = x + dx * (8.5f - abs(k - 1.5f)) * t - dy * l * 0.7f
            val fimY = y + dy * (8.5f - abs(k - 1.5f)) * t + dx * l * 0.7f
            val baseX = x + dx * 1.5f - dy * l * 0.8f
            val baseY = y + dy * 1.5f + dx * l * 0.8f
            p.linha(baseX.roundToInt(), baseY.roundToInt() - 1, meioX.roundToInt(), meioY.roundToInt() - 1, cor)
            p.linha(baseX.roundToInt(), baseY.roundToInt(), meioX.roundToInt(), meioY.roundToInt(), Paleta.ROXO0)
            p.linha(meioX.roundToInt(), meioY.roundToInt(), fimX.roundToInt(), fimY.roundToInt(), Paleta.ROXO3)
        }
        p.circuloCheio(x.roundToInt(), y.roundToInt(), (4.4f * t).roundToInt(), cor)
        p.circuloCheio(x.roundToInt(), y.roundToInt(), (3.4f * t).roundToInt(), Paleta.ROXO0)
        p.circuloCheio((x - 1f).roundToInt(), (y - 1f).roundToInt(), (1.4f * t).roundToInt(), Paleta.ROXO1)
    }

    /** O corvinho do grimório do corvo: o corpo preto, as asas batendo e as penas que ficam para trás. */
    private fun corvinho(p: Pincel, x: Int, y: Int, dx: Float) {
        val s = if (dx >= 0f) 1 else -1
        val bate = (batalha.relogio * 20f).toInt() % 4
        val asa = intArrayOf(-4, -1, 3, -1)[bate]
        for (k in 1..3) p.ponto(x - s * (5 + k * 3), y + (k * 5 + bate) % 4 - 2, CorDoRastro.PRETO)
        // As asas: a de trás mais escura.
        p.linha(x - s, y, x - s * 4, y + asa, Paleta.PRETO)
        p.linha(x, y, x - s * 3, y + asa, CorDoRastro.AZUL)
        p.linha(x + s, y, x - s * 2, y + asa - 1, CorDoRastro.PRETO)
        p.linhaH(x - 3, y, 7, CorDoRastro.PRETO)
        p.linhaH(x - 2, y + 1, 5, Paleta.PRETO)
        p.ponto(x - s * 4, y - 1, CorDoRastro.PRETO)
        p.retangulo(x + if (s > 0) 2 else -4, y - 2, 3, 2, CorDoRastro.PRETO)
        p.ponto(x + s * 5, y - 1, CorDoRastro.AMBAR)
        p.ponto(x + s * 3, y - 2, CorDoRastro.VERMELHO)
    }

    // ---- Os efeitos --------------------------------------------------------------------------

    /** Desenha os efeitos do golpe do herói. Devolve false se o efeito não é um deles. */
    fun efeito(p: Pincel, e: Efeito): Boolean {
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        when (e) {
            is Pancada -> PancadaNaTela.desenhar(p, e)
            is Particulas -> particulas(p, e, x, y)
            is AnelDoGolpe -> if (e.selo) selo(p, e, x, y) else anel(p, x, y, e)
            is Feixe -> {
                // O feixe vai na hora, grosso, e afina.
                val f = e.fracao
                var deX = e.x
                var deY = e.y
                // O do herói sai da ponta do cetro, onde quer que ela esteja, e não do meio do corpo.
                val g = batalha.golpeDoHeroi
                if (g != null && abs(e.x - h.x) < 14f && abs(e.y + 12f - h.y) < 3f) {
                    val (tx, ty) = lutador.ponta(lutador.pose(), h.x.roundToInt(), h.y.roundToInt())
                    deX = tx.toFloat()
                    deY = ty.toFloat()
                }
                feixe(p, deX, deY, e.paraX, e.paraY, f, TonsDoGolpe.de(e.cor1, e.cor2))
            }
            is RaioDoChoque -> Cinema.relampago(p, x, y, e.paraX.roundToInt(), e.paraY.roundToInt(), x * 7 + y, CorDoRastro.AMARELO)
            is Corda -> {
                val meioX = (e.x + e.paraX) / 2f
                val meioY = (e.y + e.paraY) / 2f + 3f * (1f - e.fracao)
                p.linha(x, y, meioX.roundToInt(), meioY.roundToInt(), CORDA)
                p.linha(meioX.roundToInt(), meioY.roundToInt(), e.paraX.roundToInt(), e.paraY.roundToInt(), CORDA)
            }
            is EstrelaCadente -> {
                val cai = (e.fracao / 0.6f).coerceIn(0f, 1f)
                if (cai < 1f) {
                    val sy = y - 34 + (cai * 26f).roundToInt()
                    EfeitosDeGolpe.rastroEmLinha(p, e.x - 6f, sy - 10f, e.x, sy.toFloat(), 2, CorDoRastro.AMARELO, Paleta.BRANCO, 200)
                    EfeitosDeGolpe.faisca(p, x, sy, CorDoRastro.AMARELO, mais = true, tamanho = 2)
                } else {
                    val f = (e.fracao - 0.6f) / 0.4f
                    EfeitosDeGolpe.clarao(p, x, y - 8, 6, CorDoRastro.AMARELO, f)
                    EfeitosDeGolpe.ondaDeChoque(p, x, y, e.raio, CorDoRastro.AMARELO, f)
                    EfeitosDeGolpe.estilhacos(p, x, y - 8, 6, 12f, CorDoRastro.AMARELO, f, x + y)
                }
            }
            is Cravada -> {
                val nx = e.noX.roundToInt()
                val ny = e.noY.roundToInt()
                p.linha((e.noX - e.dx * 4f).roundToInt(), (e.noY - e.dy * 4f).roundToInt(), nx, ny, Paleta.MADEIRA2)
                p.ponto((e.noX - e.dx * 4f).roundToInt(), (e.noY - e.dy * 4f).roundToInt(), Paleta.BRANCO)
                p.ponto(nx, ny, e.cor)
            }
            is Aparo -> {
                // O escudo segura: um arco claro na frente dele e uma estrela.
                val s = if (e.x < h.x) -1 else 1
                val fase = if (e.fracao < 0.4f) 0 else if (e.fracao < 0.7f) 1 else 2
                val aco = TonsDoGolpe.de(CorDoRastro.PRATA, CorDoRastro.PRATA)
                RastroDaArma.arco(p, x - s * 4f, y.toFloat(), 10f, 12f, 30f, 150f, s, aco, 2, fase)
                PancadaNaTela.estrela(p, x + s * 5, y, 5, 4, fase, aco.claro, aco.meio)
            }
            else -> return false
        }
        return true
    }

    private fun particulas(p: Pincel, e: Particulas, x: Int, y: Int) {
        val f = e.fracao
        val semente = x * 13 + y * 7
        when (e.tipo) {
            TipoDeParticula.PALHA -> palhas(p, e, f, semente)
            TipoDeParticula.LASCAS -> EfeitosDeGolpe.estilhacos(p, x, y, 5, 17f, Paleta.PEDRA2, f, semente, e.angulo, 1.7f, gravidade = 12f, tamanho = 2)
            TipoDeParticula.POEIRA -> for (i in 0 until 5) {
                val a = i * 1.257f + semente
                poeirinha(p, x + cos(a) * (3f + 8f * f), y + sin(a) * (2f + 5f * f), f, i)
            }
            TipoDeParticula.BRASAS -> EfeitosDeGolpe.brasas(p, x, y, 5, 15f, f, semente)
            TipoDeParticula.FLOCO -> {
                val fy = y + (f * 5f).roundToInt()
                EfeitosDeGolpe.faisca(p, x + 3, fy, CorDoRastro.AZUL_GELO, mais = (f * 6f).toInt() % 2 == 0, tamanho = 1)
            }
            TipoDeParticula.GOTA_VERMELHA, TipoDeParticula.GOTA_AZUL -> {
                val cor = if (e.tipo == TipoDeParticula.GOTA_VERMELHA) CorDoRastro.VERMELHO else CorDoRastro.AZUL
                val gy = y + (f * f * 7f).roundToInt()
                p.ponto(x + 2, gy, cor)
                p.ponto(x + 2, gy - 1, Cor.comAlfa(cor, 140))
            }
            TipoDeParticula.BOLHA -> {
                val by = y - (f * 6f).roundToInt()
                val bx = x + (sin(f * 9f) * 1.5f).roundToInt()
                p.ponto(bx - 1, by, CorDoRastro.VERDE)
                p.ponto(bx + 1, by, CorDoRastro.VERDE)
                p.ponto(bx, by - 1, CorDoRastro.VERDE)
                p.ponto(bx, by + 1, CorDoRastro.VERDE)
                p.ponto(bx, by, Cor.comAlfa(CorDoRastro.VERDE_CLARO, 120))
            }
            TipoDeParticula.LUZ -> TonsDoGolpe.de(e.cor, e.cor).let { PancadaNaTela.estrela(p, x, y, 5, 4, if (f < 0.4f) 0 else if (f < 0.8f) 1 else 2, it.claro, it.meio) }
            TipoDeParticula.DRENO, TipoDeParticula.CURA -> {
                // Pontos de luz que voam do alvo até o herói.
                val quantos = if (e.tipo == TipoDeParticula.CURA) 3 else 1
                for (k in 0 until quantos) {
                    val fk = (f * 1.2f - k * 0.1f).coerceIn(0f, 1f)
                    val px = e.x + (h.x - e.x) * fk + sin(fk * 6f + k) * 3f
                    val py = e.y + (h.y - 12f - e.y) * fk - sin(fk * PI.toFloat()) * 8f
                    p.ponto(px.roundToInt(), py.roundToInt(), if (e.tipo == TipoDeParticula.CURA) Paleta.BRANCO else e.cor)
                    p.ponto(px.roundToInt(), py.roundToInt() + 1, e.cor)
                }
            }
            TipoDeParticula.AREIA -> {
                EfeitosDeGolpe.estilhacos(p, x, y - 4, 10, 14f, CorDoRastro.AREIA, f, semente, gravidade = 2f)
                EfeitosDeGolpe.poeira(p, x, y, 12f, CorDoRastro.AREIA, f, semente)
            }
            TipoDeParticula.RACHADURA -> {
                val alfa = (255 * (1f - f)).toInt()
                p.linha(x - 2, y - 2, x, y, Cor.comAlfa(Paleta.PRETO, alfa))
                p.linha(x, y, x - 1, y + 2, Cor.comAlfa(Paleta.PRETO, alfa))
                p.ponto(x + 1, y - 1, Cor.comAlfa(CorDoRastro.VERMELHO, alfa))
            }
        }
    }

    /** A palha que voa do forcado: fios que giram e caem devagar. */
    private fun palhas(p: Pincel, e: Particulas, f: Float, semente: Int) {
        val alfa = (255 * min(1f, (1f - f) * 2f)).toInt()
        for (i in 0 until 7) {
            val a = e.angulo + (Cinema.sorte(i, semente) - 0.5f) * 1.8f
            val d = 20f * (0.4f + 0.6f * Cinema.sorte(i, semente + 1)) * Cinema.suave(f)
            val px = e.x + cos(a) * d
            val py = e.y + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO - 8f * sin(f * PI.toFloat()) + 10f * f * f
            val giro = f * 9f + i * 1.3f
            val ux = cos(giro) * 1.8f
            val uy = sin(giro) * 1.8f
            p.linha((px - ux).roundToInt(), (py - uy).roundToInt(), (px + ux).roundToInt(), (py + uy).roundToInt(), Cor.comAlfa(if (i % 2 == 0) Paleta.TRIGO3 else Paleta.TRIGO2, alfa))
        }
    }

    /** O anel do golpe grande: abre no chão, afina e se quebra em pedaços. */
    private fun anel(p: Pincel, x: Int, y: Int, e: AnelDoGolpe) {
        val tons = TonsDoGolpe.de(e.cor, e.cor)
        val r = e.raio * Cinema.suave(e.fracao)
        val n = max(12, (r * 7f).toInt())
        for (i in 0 until n) {
            val a = i * 2f * PI.toFloat() / n
            if (e.fracao > 0.6f && (i * 16 / n) % 2 == 1) continue
            val px = (x + cos(a) * r).roundToInt()
            val py = (y + sin(a) * r * EfeitosDeGolpe.ACHATAMENTO).roundToInt()
            if (e.fracao < 0.45f) p.ponto(px, py + 1, tons.meio)
            p.ponto(px, py, if (e.fracao < 0.6f) tons.claro else tons.meio)
        }
    }

    /** O feixe de luz da ponta do cetro até o alvo: três desenhos, cada um mais fino, claro no meio e na cor dele nas beiras. */
    private fun feixe(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, f: Float, tons: TonsDoGolpe) {
        val meia = if (f < 0.3f) 2 else if (f < 0.65f) 1 else 0
        val vx = x1 - x0
        val vy = y1 - y0
        val deitado = abs(vx) >= abs(vy)
        val n = max(1, max(abs(vx), abs(vy)).roundToInt())
        for (i in 0..n) {
            val t = i / n.toFloat()
            // Nasce fino na ponta do cetro, e no fim só sobram pedaços.
            val m = min(meia, i / 3)
            if (meia == 0 && (i / 4) % 3 == 2) continue
            val px = (x0 + vx * t).roundToInt()
            val py = (y0 + vy * t).roundToInt()
            for (l in -m..m) {
                val cor = if (abs(l) == 2) tons.meio else if (abs(l) == 1 && m == 1) tons.meio else if (l == 0) Paleta.BRANCO else tons.claro
                if (deitado) p.ponto(px, py + l, cor) else p.ponto(px + l, py, cor)
            }
        }
    }

    /** O selo do cetro: o círculo se desenha no chão em 3 quadros e fecha, com 4 marcas por dentro. */
    private fun selo(p: Pincel, e: AnelDoGolpe, x: Int, y: Int) {
        val desenha = (e.idade / (4f / 30f)).coerceIn(0f, 1f)
        val alfa = (255 * (1f - ((e.fracao - 0.5f) * 2f).coerceIn(0f, 1f))).toInt()
        val volta = desenha * 2f * PI.toFloat()
        EfeitosDeGolpe.rastroEmArco(p, x, y, e.raio, -PI.toFloat() / 2f, -PI.toFloat() / 2f + volta, 2, e.cor, Paleta.BRANCO, alfa)
        if (desenha >= 1f) {
            for (k in 0 until 4) {
                val a = k * PI.toFloat() / 2f + e.idade * 3f
                p.ponto((x + cos(a) * e.raio * 0.55f).roundToInt(), (y + sin(a) * e.raio * 0.55f * EfeitosDeGolpe.ACHATAMENTO).roundToInt(), Cor.comAlfa(e.cor, alfa))
            }
        }
    }

    // ---- O chão e os estados -----------------------------------------------------------------

    /** O estrago da marreta, as fendas que queimam e o chão em brasa, rente ao chão (embaixo das marcas dos monstros). */
    fun chao(p: Pincel) {
        batalha.golpeDoHeroi?.let { rachaduras(p, it) }
        for (c in batalha.chaoDoHeroi) {
            val alfa = (230 * (1f - c.fracao * c.fracao)).toInt()
            if (c.circulo) {
                val n = (c.raio * c.raio * 0.5f).toInt()
                for (i in 0 until n) {
                    val a = ruido(i, c.x0.toInt(), 3) % 628 / 100f
                    val d = sqrt(ruido(i, c.y0.toInt(), 4) % 1000 / 1000f) * c.raio
                    val px = (c.x0 + cos(a) * d).roundToInt()
                    val py = (c.y0 + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO).roundToInt()
                    val vivo = (i + (batalha.relogio * 12f).toInt()) % 5 == 0
                    p.ponto(px, py, Cor.comAlfa(if (vivo) CorDoRastro.AMARELO else if (i % 2 == 0) CorDoRastro.LARANJA else CorDoRastro.VERMELHO_ESCURO, alfa))
                }
            } else {
                // A fenda: uma linha escura com o fundo em brasa, que pisca.
                val vx = c.x1 - c.x0
                val vy = c.y1 - c.y0
                val comp = sqrt(vx * vx + vy * vy).coerceAtLeast(1f)
                val passos = comp.toInt()
                for (i in 0..passos) {
                    val f = i.toFloat() / passos
                    val zig = (ruido(i / 3, c.x0.toInt(), 5) % 3 - 1).toFloat()
                    val px = (c.x0 + vx * f - vy / comp * zig).roundToInt()
                    val py = (c.y0 + vy * f + vx / comp * zig).roundToInt()
                    p.ponto(px, py, Cor.comAlfa(Paleta.PRETO, alfa))
                    val brilho = (i + (batalha.relogio * 20f).toInt()) % 4 == 0
                    p.ponto(px, py - 1, Cor.comAlfa(if (brilho) CorDoRastro.AMARELO else CorDoRastro.LARANJA, alfa))
                }
            }
        }
    }

    /**
     * O que as armas deixam no monstro, desenhado em volta de um corpo de [alto] pixels com os pés em ([x], [y]): as raízes no pé
     * (preso), os 2 pontos cinza girando (cego), o sinal roxo (marcado) e as rachaduras.
     */
    fun estados(p: Pincel, m: Inimigo, alto: Int, x: Int, y: Int) {
        val topo = y - alto
        if (m.preso > 0f && !m.especie.voa) {
            for (k in -1..1 step 2) {
                val rx = x + k * 4
                p.linhaV(rx, y - 3, 4, Paleta.FOLHA1)
                p.ponto(rx + k, y - 3, Paleta.FOLHA2)
                p.ponto(rx - k, y - 1, Paleta.MADEIRA1)
                p.ponto(rx, y - 4, Paleta.FOLHA3)
            }
        }
        if (m.cego > 0f) {
            for (k in 0..1) {
                val a = batalha.relogio * 8f + k * PI.toFloat()
                p.ponto((x + cos(a) * 4f).roundToInt(), (topo - 2 + sin(a) * 1.5f).roundToInt(), Paleta.PEDRA3)
            }
        }
        if (m.marcado > 0f) {
            val sx = x
            val sy = topo - 5
            p.retangulo(sx - 1, sy - 1, 3, 3, Paleta.ROXO1)
            p.ponto(sx, sy, if ((batalha.relogio * 4f).toInt() % 2 == 0) Paleta.ROXO3 else Paleta.BRANCO)
            p.ponto(sx - 2, sy, Cor.comAlfa(Paleta.ROXO2, 160))
            p.ponto(sx + 2, sy, Cor.comAlfa(Paleta.ROXO2, 160))
        }
        for (k in 0 until m.rachaduras) {
            val rx = x + (k - 1) * 4
            val ry = topo + 4 + k * 3
            p.ponto(rx, ry, Paleta.PRETO)
            p.ponto(rx + 1, ry + 1, Paleta.PRETO)
            p.ponto(rx, ry + 2, Cor.comAlfa(CorDoRastro.VERMELHO, 200))
        }
    }

    /** A cor do orbe e da gema: a do elemento no cajado dos elementos, vermelha no do dragão, a da arma nos outros. */
    private fun corDoElemento(g: GolpeDoHeroi?): Int = when (g?.elemento) {
        Propriedade.QUEIMAR -> CorDoRastro.LARANJA
        Propriedade.FRIO -> CorDoRastro.AZUL_GELO
        Propriedade.CHOQUE -> CorDoRastro.AMARELO
        else -> if (g?.ataque?.tem(Especial.CORVINHOS) == true) CorDoRastro.AZUL else g?.ataque?.cor1 ?: CorDoRastro.BRANCO
    }

    companion object {
        private val CORDA = Cor.rgb(0xE6DABC)

        /** Em quantos pixels de voo a magia sai da ponta da arma e entra no caminho dela. */
        private const val ENTRA_NO_CAMINHO = 24f

        /** Quanto o monstro sobe na revirada do forcado, no meio do voo. */
        const val ALTURA_DA_REVIRADA = 6f

        /** A altura de agora do monstro revirado (sobe e cai em [GolpesDoHeroi.REVIRADA] s). */
        fun revirada(m: Inimigo): Float {
            if (m.revirado <= 0f) return 0f
            val f = 1f - m.revirado / GolpesDoHeroi.REVIRADA
            return sin(f * PI.toFloat()) * ALTURA_DA_REVIRADA
        }
    }
}
