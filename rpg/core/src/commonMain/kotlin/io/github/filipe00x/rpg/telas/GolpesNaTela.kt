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
internal class GolpesNaTela(private val batalha: Batalha, private val lutador: HeroiNaLuta) {
    private val h get() = batalha.heroi

    // ---- O que acende na arma ----------------------------------------------------------------

    /**
     * O que brilha na arma no golpe [g], com o herói na [pose] e os pés em ([x], [y]): a força que se junta no preparo, o
     * clarão quando o golpe sai e a corda, a boca ou a gema que ainda fumega depois.
     */
    fun naMao(p: Pincel, g: GolpeDoHeroi, pose: PoseDaLuta, x: Int, y: Int) {
        if (pose.semArma) return
        val s = if (h.esquerda) -1 else 1
        val q = g.idade * 30f
        val c = g.contato.toFloat()
        val a = g.ataque
        val forte = g.terceiro
        val (px, py) = lutador.ponta(pose, x, y)
        // No fim de um golpe a magia do próximo já começa a se juntar: é o aviso que se vê (o preparo dela dura 2 quadros).
        val vem = if (batalha.alvo != null && q > c + 8f) ((q - (g.quadros - 6f)) / 6f).coerceIn(0f, 1f) * 0.8f else 0f
        when (a.familia) {
            FamiliaDeArma.ARCO -> {
                val (mx, my) = lutador.outraMao(pose, x, y)
                val fx = mx + s * 6
                if (q < c) {
                    // A ponta da flecha junta luz (no 3º golpe, muita).
                    val k = q / c
                    if (forte) juntando(p, fx.toFloat(), my.toFloat(), k, a.cor1, 13f)
                    p.circuloCheio(fx, my, if (forte) (1 + 2 * k).roundToInt() else 1, Cor.comAlfa(a.cor1, (110 + 120 * k).toInt()))
                    p.ponto(fx, my, Paleta.BRANCO)
                } else if (q < c + 6f) estalo(p, fx, my, s, (q - c) / 6f, a.cor1, if (forte) 1.5f else 1f)
            }
            FamiliaDeArma.BESTA -> if (q >= c && q < c + 7f) {
                // A boca cospe: o clarão, o anel de lado e a fumaça que sobe.
                val k = (q - c) / 7f
                estalo(p, px + s * 2, py, s, k, a.cor1, if (forte) 1.6f else 1.1f)
                for (i in 0..3) {
                    p.circuloCheio(px + s * (2 + i * 2), (py - k * (6f + i * 2f)).roundToInt(), 1 + (k * 2f).toInt(), Cor.comAlfa(Paleta.PEDRA3, (110 * (1f - k)).toInt()))
                }
            }
            FamiliaDeArma.CAJADO -> {
                val cor = corDoElemento(g)
                if (q < c || vem > 0f) {
                    val k = if (q < c) 0.75f + 0.25f * (q + 1f) / c else vem
                    juntando(p, px.toFloat(), py.toFloat(), k, cor, if (forte) 16f else 11f)
                    val r = (if (forte) 4.5f else 3f) * k
                    p.circuloCheio(px, py, (r + 2f).roundToInt(), Cor.comAlfa(cor, 90))
                    p.circuloCheio(px, py, r.roundToInt(), Cor.comAlfa(cor, 220))
                    p.circuloCheio(px, py, (r * 0.5f).toInt(), Paleta.BRANCO)
                } else if (a.forma != FormaDoAtaque.SOPRO && q < c + 5f) {
                    estalo(p, px, py, s, (q - c) / 5f, cor, if (forte) 1.6f else 1.1f)
                }
                if (a.forma == FormaDoAtaque.SOPRO && q >= c && q <= c + 10f) sopro(p, px, py, g)
            }
            FamiliaDeArma.CETRO -> {
                if (q < c || vem > 0f) {
                    val k = if (q < c) 0.75f + 0.25f * (q + 1f) / c else vem
                    juntando(p, px.toFloat(), py.toFloat(), k, a.cor1, if (forte) 15f else 10f)
                    p.circuloCheio(px, py, (1f + 2.5f * k).roundToInt(), Cor.comAlfa(a.cor1, 200))
                    p.circuloCheio(px, py, (1.5f * k).toInt(), Paleta.BRANCO)
                } else if (q < c + 7f) {
                    val k = (q - c) / 7f
                    EfeitosDeGolpe.estrela(p, px.toFloat(), py.toFloat(), (if (forte) 11f else 8f) * (1f - k * 0.6f), 4, 0f, a.cor1, a.cor2, (255 * (1f - k)).toInt())
                }
            }
            FamiliaDeArma.GRIMORIO -> {
                // As letras saem do livro aberto e giram em volta da mão que lança.
                val (mx, my) = lutador.mao(pose, x, y)
                val k = (q / (c + 4f)).coerceIn(0f, 1f)
                val n = if (forte) 7 else 5
                for (i in 0 until n) {
                    val volta = i * 2f * PI.toFloat() / n + q * 0.35f
                    val d = 4f + 8f * k
                    val lx = (mx + cos(volta) * d).roundToInt()
                    val ly = (my - 6f - k * 8f + sin(volta) * d * 0.45f).roundToInt()
                    val cor = Cor.comAlfa(if (i % 2 == 0) a.cor1 else a.cor2, (230 * (1f - ((q - c - 3f) / 6f).coerceIn(0f, 1f))).toInt())
                    p.linhaV(lx, ly, 3, cor)
                    p.ponto(lx + 1, ly + i % 3, cor)
                }
                val (ox, oy) = lutador.outraMao(pose, x, y)
                if (q >= c && q < c + 6f) estalo(p, ox + s * 2, oy, s, (q - c) / 6f, a.cor1, if (forte) 1.6f else 1.1f)
                // A sombra que se junta na palma: um caroço escuro com a borda acesa.
                val junta = if (q < c) 0.9f else vem
                if (junta > 0f) {
                    juntando(p, ox.toFloat(), oy.toFloat(), junta, a.cor1, if (forte) 15f else 11f)
                    p.circuloCheio(ox, oy, (4.5f * junta).roundToInt(), Cor.comAlfa(a.cor1, 210))
                    p.circuloCheio(ox, oy, (3f * junta).roundToInt(), Paleta.ROXO0)
                }
            }
            else -> if (q >= c - 3f && q < c - 0.5f) {
                // A lâmina lampeja no fim do preparo: o aviso de que o golpe vem.
                val r = (if (forte) 9f else 6f) * (1f - (q - c + 3f) / 3f * 0.5f)
                EfeitosDeGolpe.estrela(p, px.toFloat(), py.toFloat(), r, 4, 0.4f, a.cor1, a.cor2)
            }
        }
    }

    /** Pontos de luz que vêm de longe e entram em ([x], [y]) enquanto a força se junta (com [k] de 0 a 1). */
    private fun juntando(p: Pincel, x: Float, y: Float, k: Float, cor: Int, longe: Float) {
        for (i in 0 until 6) {
            val f = (k * 1.4f + Cinema.sorte(i, 5)) % 1f
            val a = i * 1.05f + Cinema.sorte(i, 9)
            val d = longe * (1f - f)
            val ux = cos(a)
            val uy = sin(a)
            p.linha((x + ux * d).roundToInt(), (y + uy * d).roundToInt(), (x + ux * (d + 3f * f)).roundToInt(), (y + uy * (d + 3f * f)).roundToInt(), Cor.comAlfa(cor, (60 + 190 * f).toInt()))
        }
    }

    /** O estalo de um tiro ou de uma magia que sai: a estrela, o anel de lado que corre para a frente e as faíscas. */
    private fun estalo(p: Pincel, x: Int, y: Int, s: Int, k: Float, cor: Int, t: Float) {
        val alfa = (255 * (1f - k)).toInt()
        if (k < 0.5f) EfeitosDeGolpe.estrela(p, x.toFloat(), y.toFloat(), 8f * t * (1f - k), 6, k, cor, cor, alfa)
        Cinema.anel(p, x + (s * 7f * k * t).roundToInt(), y, 1.5f + 2.5f * k * t, 3f + 8f * k * t, 1.3f, Cor.comAlfa(cor, alfa))
        EfeitosDeGolpe.chispas(p, x.toFloat(), y.toFloat(), 5, 13f * t, cor, cor, k, x + y, if (s > 0) 0f else PI.toFloat(), 1.5f)
    }

    /** O sopro do cajado do dragão: as labaredas saem da gema num leque, crescem no caminho e viram fumaça. */
    private fun sopro(p: Pincel, gx: Int, gy: Int, g: GolpeDoHeroi) {
        val f = ((g.idade * 30f - g.contato) / 11f).coerceIn(0f, 1f)
        val alcance = g.ataque.alcance + 6f
        val meia = g.ataque.angulo * 0.5f * PI.toFloat() / 180f
        val relogio = (batalha.relogio * 30f).toInt()
        for (i in 0 until 34) {
            val k = ((i * 7 + relogio * 2) % 34) / 34f
            if (k > f * 3f) continue
            val a = g.angulo + (ruido(i, g.posicao, 9) % 100 / 50f - 1f) * meia * (0.4f + 0.6f * k)
            val d = 3f + k * alcance
            val px = (gx + cos(a) * d).roundToInt()
            val py = (gy + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO - k * k * 5f).roundToInt()
            val cor = when {
                k < 0.2f -> Paleta.BRANCO
                k < 0.45f -> CorDoRastro.AMARELO
                k < 0.75f -> CorDoRastro.LARANJA
                else -> CorDoRastro.VERMELHO
            }
            p.circuloCheio(px, py, (1f + 3.2f * sin(k * 2.6f)).roundToInt(), Cor.comAlfa(cor, (215 * (1f - f * 0.6f) * (1f - k * 0.7f)).toInt()))
        }
    }

    // ---- O rastro ----------------------------------------------------------------------------

    /** O rastro da arma por cima de todos, e o que o golpe faz no chão: a pancada do martelo, o tremor, o X das adagas. */
    fun rastro(p: Pincel, g: GolpeDoHeroi, x: Int, y: Int) {
        lutador.rastro(p, x, y, atras = false)
        val q = g.idade * 30f
        val c = g.contato.toFloat()
        val a = g.ataque
        val t = g.terceiro
        if (q < c) return
        if (a.forma == FormaDoAtaque.CIRCULO) {
            val treme = t && a.terceiro == Terceiro.TREMOR
            val k = (q - c) / if (treme) 13f else 9f
            if (k < 1f) {
                val cx = if (treme) h.x else h.x + cos(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA
                val cy = if (treme) h.y else h.y + sin(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA
                val raio = if (treme) 34f else a.largura * 1.5f
                noChao(p, cx, cy, raio, k, a.cor1, a.cor2, forte = treme)
            }
        }
        if (a.familia == FamiliaDeArma.ADAGAS && t && a.terceiro == Terceiro.ATRAVESSAR && q < c + 9f) {
            // Atravessou: o X aparece no alvo quando o herói já está do outro lado.
            val k = (q - c) / 9f
            val alfa = (255 * min(1f, (1f - k) * 2f)).toInt()
            for (s in intArrayOf(-1, 1)) {
                EfeitosDeGolpe.raio(p, g.alvoX - s * 18f, g.alvoY - 26f, g.alvoX + s * 18f, g.alvoY + 6f, 5f * (1f - k), if (s > 0) a.cor1 else a.cor2, if (s > 0) a.cor2 else a.cor1, alfa, cheio = 0.5f)
            }
        }
    }

    /** O peso no chão: duas ondas, as rachaduras, a poeira e as pedras que pulam. */
    private fun noChao(p: Pincel, cx: Float, cy: Float, raio: Float, k: Float, cor1: Int, cor2: Int, forte: Boolean) {
        val x = cx.roundToInt()
        val y = cy.roundToInt()
        if (k < 0.3f) EfeitosDeGolpe.clarao(p, x, y - 2, if (forte) 8 else 5, cor1, 0.2f + k / 0.3f * 0.8f)
        EfeitosDeGolpe.ondaDeChoque(p, x, y, raio, cor1, k, if (forte) 3 else 2)
        if (k > 0.2f) EfeitosDeGolpe.ondaDeChoque(p, x, y, raio * 0.75f, cor2, (k - 0.2f) / 0.8f, 1)
        val alfa = (255 * min(1f, (1f - k) * 1.8f)).toInt()
        // As rachaduras saem do meio, em zigue-zague.
        val n = if (forte) 7 else 4
        for (i in 0 until n) {
            var a = i * 2f * PI.toFloat() / n + x * 0.3f
            var px = cx
            var py = cy
            val pedacos = if (forte) 4 else 3
            for (j in 0 until pedacos) {
                val d = raio / pedacos * 0.85f * min(1f, k * 5f)
                a += (Cinema.sorte(i * 5 + j, x) - 0.5f) * 1.1f
                val nx = px + cos(a) * d
                val ny = py + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO
                p.linha(px.roundToInt(), py.roundToInt(), nx.roundToInt(), ny.roundToInt(), Cor.comAlfa(Paleta.CONTORNO, alfa))
                if (forte && k < 0.5f) p.linha(px.roundToInt(), py.roundToInt() - 1, nx.roundToInt(), ny.roundToInt() - 1, Cor.comAlfa(cor1, (alfa * (1f - k * 2f)).toInt()))
                px = nx
                py = ny
            }
        }
        EfeitosDeGolpe.poeira(p, x, y, raio * 1.1f, Paleta.TERRA3, k, x + y)
        for (i in 0 until if (forte) 12 else 6) {
            val a = i * 2.4f + y
            val d = raio * (0.3f + 0.7f * Cinema.sorte(i, y)) * Cinema.suave(k)
            val alto = (if (forte) 20f else 13f) * (0.5f + 0.5f * Cinema.sorte(i, x + 1)) * sin(k * PI.toFloat())
            val px = (cx + cos(a) * d).roundToInt()
            val py = (cy + sin(a) * d * EfeitosDeGolpe.ACHATAMENTO - alto).roundToInt()
            p.retangulo(px, py, if (i % 3 == 0) 3 else 2, 2, Cor.comAlfa(if (i % 2 == 0) Paleta.PEDRA2 else Paleta.PEDRA1, alfa))
            p.ponto(px, py, Cor.comAlfa(Paleta.PEDRA3, alfa))
        }
    }

    // ---- Os tiros ----------------------------------------------------------------------------

    /** Os tiros do herói: a flecha, o virote, o orbe, a mão de sombra, os corvinhos, a meia-lua, a faca e o machado. */
    fun tiro(p: Pincel, t: Tiro) {
        val g = t.golpe
        val cor1 = g?.ataque?.cor1 ?: CorDoRastro.BRANCO
        val cor2 = g?.ataque?.cor2 ?: CorDoRastro.BRANCO
        val grande = g?.terceiro == true
        val x = t.x
        val y = t.y - 9f
        val dx = t.dx
        val dy = t.dy
        val ix = x.roundToInt()
        val iy = y.roundToInt()
        when (t.tipo) {
            TipoDeTiro.FLECHA -> {
                // A luz que ela deixa afina para trás; por cima, a haste, as penas e a ponta de ferro.
                val comp = if (grande) 13f else 11f
                val rastro = min(if (grande) 30f else 20f, t.andou)
                EfeitosDeGolpe.raio(p, x - dx * (comp + rastro), y - dy * (comp + rastro), x, y, if (grande) 6f else 3.4f, cor1, cor2, if (grande) 230 else 170, cheio = 0.96f)
                haste(p, x, y, dx, dy, comp, Paleta.MADEIRA3, Paleta.MADEIRA1)
                for (k in 0..3) for (lado in intArrayOf(-1, 1)) {
                    val d = comp - k
                    val l = lado * if (k < 3) 1.6f else 1f
                    p.ponto((x - dx * d - dy * l).roundToInt(), (y - dy * d + dx * l).roundToInt(), if (lado < 0) Paleta.BRANCO else cor1)
                }
                pontaDeFerro(p, x, y, dx, dy, cor1)
                if (grande) EfeitosDeGolpe.estrela(p, x + dx * 2f, y + dy * 2f, 6f + sin(t.andou * 0.4f), 4, t.andou * 0.05f, cor1, cor2, 200)
            }
            TipoDeTiro.VIROTE -> {
                // O virote: curto e grosso, com aletas; o pesado empurra o ar na frente dele.
                val comp = if (grande) 10f else 8f
                val rastro = min(if (grande) 34f else 22f, t.andou)
                EfeitosDeGolpe.raio(p, x - dx * (comp + rastro), y - dy * (comp + rastro), x, y, if (grande) 7f else 4f, cor1, cor2, if (grande) 230 else 170, cheio = 0.97f)
                haste(p, x, y, dx, dy, comp, Paleta.MADEIRA2, Paleta.MADEIRA0)
                haste(p, x - dy, y + dx, dx, dy, comp - 1f, Paleta.MADEIRA1, Paleta.MADEIRA0)
                for (k in 0..2) for (lado in intArrayOf(-1, 1)) {
                    val d = comp - k
                    p.ponto((x - dx * d - dy * lado * 2.4f).roundToInt(), (y - dy * d + dx * lado * 2.4f).roundToInt(), cor2)
                }
                pontaDeFerro(p, x, y, dx, dy, cor1)
                if (grande) {
                    val r = 4f + 2f * sin(t.andou * 0.3f)
                    Cinema.anel(p, (x + dx * 4f).roundToInt(), (y + dy * 4f).roundToInt(), max(1.5f, r * abs(dy) + 1.5f), max(1.5f, r * abs(dx) + 1.5f), 1.2f, Cor.comAlfa(cor1, 190))
                }
            }
            TipoDeTiro.ORBE -> {
                // O orbe: miolo branco, corpo na cor e uma cauda de cometa que serpenteia; o grande tem faíscas em volta.
                val cor = EfeitosDeGolpe.viva(corDoElemento(g))
                val cauda = EfeitosDeGolpe.viva(cor2)
                val r = if (grande) 5.5f else 3.6f
                val n = if (grande) 9 else 7
                for (k in n downTo 1) {
                    val d = 2.6f * k
                    if (d > t.andou + 3f) continue
                    val s = sin(t.andou / 5f - k * 0.7f) * 0.35f * k
                    val raio = r * (1f - k / (n + 1f))
                    p.circuloCheio((x - dx * d - dy * s).roundToInt(), (y - dy * d + dx * s).roundToInt(), raio.roundToInt(), Cor.comAlfa(if (k % 2 == 0) cauda else cor, 210 - k * 20))
                }
                val pulsa = sin(batalha.relogio * 30f) * 0.5f
                p.circuloCheio(ix, iy, (r + 1.6f + pulsa).roundToInt(), Cor.comAlfa(cor, 90))
                p.circuloCheio(ix, iy, r.roundToInt(), cor)
                p.circuloCheio(ix, iy, (r * 0.66f).roundToInt(), Cor.misturar(cor, Paleta.BRANCO, 0.55f))
                p.circuloCheio(ix - 1, iy - 1, (r * 0.3f).roundToInt(), Paleta.BRANCO)
                if (grande) for (k in 0 until 3) {
                    val a = batalha.relogio * 12f + k * 2.094f
                    EfeitosDeGolpe.faisca(p, (x + cos(a) * 9f).roundToInt(), (y + sin(a) * 6f).roundToInt(), cor2, mais = k % 2 == 0, tamanho = 1)
                }
            }
            TipoDeTiro.MAO, TipoDeTiro.CORVINHO -> {
                // O S: a mão (ou o corvinho) vai de um lado para o outro do caminho.
                val lado = t.curva * sin(t.andou / 9f) * 4f
                val mx = x - dy * lado
                val my = y + dx * lado
                if (t.tipo == TipoDeTiro.MAO) mao(p, mx, my, dx, dy, cor1, if (grande) 1.35f else 1f, t.andou) else corvinho(p, mx.roundToInt(), my.roundToInt(), dx)
            }
            TipoDeTiro.MEIA_LUA -> {
                val ang = atan2(dy, dx)
                for (k in 2 downTo 1) EfeitosDeGolpe.rastroEmArco(p, (x - dx * (6f + 5f * k)).roundToInt(), (y - dy * (6f + 5f * k)).roundToInt(), 10f, ang - 1f, ang + 1f, 2, cor1, cor2, alfa = 110 - 35 * k, achatado = false)
                EfeitosDeGolpe.rastroEmArco(p, (x - dx * 7f).roundToInt(), (y - dy * 7f).roundToInt(), 11f, ang - 1.25f, ang + 1.25f, 5, cor1, cor2, achatado = false)
            }
            TipoDeTiro.FACA -> {
                EfeitosDeGolpe.raio(p, x - dx * (8f + min(14f, t.andou)), y - dy * (8f + min(14f, t.andou)), x, y, 2.6f, cor1, cor2, 170, cheio = 0.96f)
                haste(p, x, y, dx, dy, 7f, Paleta.PEDRA3, Paleta.PEDRA1)
                haste(p, x - dx * 6f, y - dy * 6f, dx, dy, 2f, Paleta.MADEIRA1, Paleta.MADEIRA0)
                p.ponto((x - dx * 5f - dy * 1.6f).roundToInt(), (y - dy * 5f + dx * 1.6f).roundToInt(), Paleta.OURO2)
                p.ponto((x - dx * 5f + dy * 1.6f).roundToInt(), (y - dy * 5f - dx * 1.6f).roundToInt(), Paleta.OURO2)
                p.ponto(ix, iy, Paleta.BRANCO)
            }
            TipoDeTiro.MACHADO -> {
                // O machado dele de verdade, girando, com dois riscos de luz atrás das pontas.
                val giro = batalha.relogio * 26f * if (dx < 0f) -1f else 1f
                for (k in 0..1) EfeitosDeGolpe.rastroEmArco(p, ix, iy, 11f, giro + k * PI.toFloat() - 2f, giro + k * PI.toFloat(), 3, cor1, cor2, alfa = 170, achatado = false)
                lutador.corpo.armaSolta?.let { Cinema.girado(p, it, x, y, giro, 1f) }
            }
            TipoDeTiro.MAGIA, TipoDeTiro.BOLA_DE_FOGO -> Unit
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
        for (k in 8 downTo 1) {
            val d = 2.6f * k * t
            if (d > andou + 4f) continue
            val s = sin(batalha.relogio * 14f - k * 0.8f) * 0.3f * k
            p.circuloCheio((x - dx * d - dy * s).roundToInt(), (y - dy * d + dx * s).roundToInt(), (3.4f * t * (1f - k / 10f)).roundToInt(), Cor.comAlfa(if (k % 2 == 0) Paleta.ROXO1 else Paleta.ROXO0, 215 - k * 20))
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
        for (k in 1..3) p.ponto(x - s * (5 + k * 3), y + (k * 5 + bate) % 4 - 2, Cor.comAlfa(CorDoRastro.PRETO, 200 - k * 50))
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
            is AnelDoGolpe -> if (e.selo) selo(p, e, x, y) else EfeitosDeGolpe.ondaDeChoque(p, x, y, e.raio, e.cor, e.fracao)
            is Feixe -> {
                // O feixe vai na hora, grosso, e afina; as ondas de luz correm por ele.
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
                val dx = e.paraX - deX
                val dy = e.paraY - deY
                EfeitosDeGolpe.raio(p, deX, deY, deX + dx * 1.06f, deY + dy * 1.06f, 7f * (1f - f), e.cor1, e.cor2, (255 * min(1f, (1f - f) * 2f)).toInt(), cheio = 0.5f)
                for (k in 0..3) {
                    val onde = (k * 0.25f + f * 0.8f) % 1f
                    val r = 4f * (1f - f)
                    if (r > 1f) Cinema.anel(p, (deX + dx * onde).roundToInt(), (deY + dy * onde).roundToInt(), r * 0.5f, r, 1f, Cor.comAlfa(e.cor1, (200 * (1f - f)).toInt()))
                }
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
                // O escudo segura: um arco claro na frente e uma faísca.
                val s = if (e.x < h.x) -1 else 1
                val f = e.fracao
                EfeitosDeGolpe.rastroEmArco(p, x - s * 3, y, 9f + 3f * f, if (s > 0) -1.2f else PI.toFloat() + 1.2f, if (s > 0) 1.2f else PI.toFloat() - 1.2f, 3, Paleta.BRANCO, CorDoRastro.PRATA, (255 * (1f - f)).toInt(), achatado = false)
                if (f < 0.5f) EfeitosDeGolpe.estrela(p, x + s * 4f, y.toFloat(), 8f * (1f - f), 4, 0.6f, CorDoRastro.PRATA, CorDoRastro.PRATA)
                EfeitosDeGolpe.chispas(p, x + s * 4f, y.toFloat(), 7, 16f, CorDoRastro.PRATA, CorDoRastro.AMARELO, f, x + y, if (s > 0) 0f else PI.toFloat(), 2.2f, gravidade = 6f)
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
            TipoDeParticula.POEIRA -> EfeitosDeGolpe.poeira(p, x, y, 15f, Paleta.TERRA3, f, semente)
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
            TipoDeParticula.LUZ -> EfeitosDeGolpe.estrela(p, e.x, e.y, 8f * (1f - f), 4, 0f, e.cor, e.cor, (255 * (1f - f)).toInt())
            TipoDeParticula.DRENO, TipoDeParticula.CURA -> {
                // Pontos de luz que voam do alvo até o herói.
                val quantos = if (e.tipo == TipoDeParticula.CURA) 3 else 1
                for (k in 0 until quantos) {
                    val fk = (f * 1.2f - k * 0.1f).coerceIn(0f, 1f)
                    val px = e.x + (h.x - e.x) * fk + sin(fk * 6f + k) * 3f
                    val py = e.y + (h.y - 12f - e.y) * fk - sin(fk * PI.toFloat()) * 8f
                    p.ponto(px.roundToInt(), py.roundToInt(), if (e.tipo == TipoDeParticula.CURA) Paleta.BRANCO else e.cor)
                    p.ponto(px.roundToInt(), py.roundToInt() + 1, Cor.comAlfa(e.cor, 150))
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

    /** As fendas que queimam e o chão em brasa, rente ao chão (embaixo das marcas dos monstros). */
    fun chao(p: Pincel) {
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
