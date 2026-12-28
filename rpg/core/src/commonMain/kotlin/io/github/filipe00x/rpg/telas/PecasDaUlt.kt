package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Criaturas
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.molde
import io.github.filipe00x.rpg.arte.peca
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.CadeiaDaUlt
import io.github.filipe00x.rpg.combate.CanalDaUlt
import io.github.filipe00x.rpg.combate.CorridaDaUlt
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.FaixaDaUlt
import io.github.filipe00x.rpg.combate.GolpesDaUlt
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.combate.Lutador
import io.github.filipe00x.rpg.combate.MarcaNoMonstro
import io.github.filipe00x.rpg.combate.OndaDaUlt
import io.github.filipe00x.rpg.combate.PecaDaUlt
import io.github.filipe00x.rpg.combate.ProjetilDaUlt
import io.github.filipe00x.rpg.combate.QuedaDaUlt
import io.github.filipe00x.rpg.combate.SaltoDaUlt
import io.github.filipe00x.rpg.combate.UltsDoHeroi
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.ZonaDaUlt
import io.github.filipe00x.rpg.gfx.Ampliacao
import io.github.filipe00x.rpg.gfx.CamadaDeLuz
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.telas.Gigantes.traco
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** O que as peças e as cenas de uma ult precisam saber para se desenhar: a luta, as cores e o pedaço do mapa na tela. */
internal class MesaDaUlt(val batalha: Batalha, val cores: IntArray, val alturaDo: (Inimigo) -> Int) {
    val u: UltsDoHeroi get() = batalha.ults
    val h: Lutador get() = batalha.heroi
    val relogio: Float get() = batalha.relogio
    val vista = VistaDaUlt()
    val impactos = ImpactosDaUlt({ tons(it) }, { batalha.relogio })

    /** As cores do aço desta arma, para as habilidades físicas de quem tem a ult de um elemento. */
    private val doAco: IntArray by lazy { if (u.ult.elemento == Elemento.FISICO) cores else CoresDaUlt.daUlt(u.arma, Elemento.FISICO) }

    fun tons(e: Elemento) = if (e == u.ult.elemento) cores else if (e == Elemento.FISICO) doAco else CoresDaUlt.de(e)

    /** Os pedaços que cada elemento solta; o forcado, em vez de faíscas, solta palha. */
    fun graoDe(e: Elemento): Grao = if (e == Elemento.FISICO && u.arma == Arma.FORCADO) Grao.PALHA else Grao.de(e)

    /** Segundos de luta desde o disparo, no mesmo tempo das peças (que para nas pancadas). */
    val desde: Float get() = if (u.soltouEm >= 0f) batalha.tempo - u.soltouNoTempo else 99f

    /** Para que lado o herói olha: 1 à direita, -1 à esquerda. */
    val lado: Float get() = if (h.esquerda) -1f else 1f

    // ---- O que as peças e as cenas dividem -----------------------------------------------------------------

    val ferro = intArrayOf(Cor.rgb(0x16141E), Cor.rgb(0x363A48), Cor.rgb(0x6A7080), Cor.rgb(0xA8B0C0), Cor.rgb(0xECF2FA))
    val obsidiana = intArrayOf(Paleta.PRETO, Cor.rgb(0x1A1424), Cor.rgb(0x2C2438), Cor.rgb(0x4A3E5C), Cor.rgb(0x9A8CB0))

    /** Os corvos de verdade: penas negras com o brilho roxo. */
    val negro = intArrayOf(Paleta.PRETO, Cor.rgb(0x14101E), Cor.rgb(0x241C34), Cor.rgb(0x40325A), Cor.rgb(0xB49AE0))

    private val barrilao: Sprite by lazy { Ampliacao.tresVezes(Cidades.BARRIL) }

    /** O barril gigante, nas cores dele; com [pisca], lavado por essa cor. */
    fun barril(p: Pincel, x: Float, y: Float, giro: Float, escala: Float, pisca: Int = 0) {
        val s = barrilao
        if (escala > 0.05f) p.peca(s, s.largura / 2f, s.altura / 2f, x, y, giro, escala, escala, false, 1f, if (pisca != 0) { c -> Cor.misturar(c, pisca, 0.6f) } else null)
    }

    /** Uma pena branca que vira no ar. */
    fun pena(p: Pincel, x: Float, y: Float, giro: Float) {
        val c = cos(giro)
        val s = sin(giro) * 0.7f
        p.traco(x - c * 5f, y - s * 5f, x + c * 5f, y + s * 5f, 4f, 1.6f, cores[2])
        p.traco(x - c * 4f, y - s * 4f, x + c * 4f, y + s * 4f, 2.4f, 0.8f, Paleta.BRANCO)
    }
}

/**
 * As peças de uma ult em tamanho de ult, cada uma pelo seu [Visual]: a onda gigante, a lança do tamanho da tela, o meteoro
 * que vem do alto, o tornado, as cabeças que mordem. Servem para qualquer golpe que use os mesmos lances; o tamanho sai do
 * raio e da largura da peça.
 */
internal class PecasDaUlt(private val m: MesaDaUlt) {
    private val u get() = m.u
    private val h get() = m.h
    private val relogio get() = m.relogio
    private val vista get() = m.vista
    private val impactos get() = m.impactos

    /** As peças das habilidades, que têm desenho próprio e tamanho menor. */
    val miudas = HabilidadesNaTela(m, this)

    // ---- Rente ao chão ------------------------------------------------------------------------------------

    fun noChao(p: Pincel, peca: PecaDaUlt) {
        if (peca.visual.daHabilidade) return miudas.noChao(p, peca)
        when (peca) {
            is ZonaDaUlt -> zonaNoChao(p, peca)
            is QuedaDaUlt -> if (!peca.caiu) alvoDaQueda(p, peca)
            is SaltoDaUlt -> if (peca.altura > 12f) alvo(p, peca.paraX, peca.paraY, 34f, peca.fracao, m.tons(peca.elemento))
            is FaixaDaUlt -> if (peca.visual == Visual.FENDA) fenda(p, peca.x, peca.y, peca.angulo, peca.frente, m.tons(peca.elemento), sobra(peca), peca.x.toInt())
            is CanalDaUlt -> leque(p, peca)
            is GolpesDaUlt -> if (peca.visual == Visual.MACHADADA && peca.feitos > 0) {
                val some = 1f - Cinema.fase(peca.desdeOUltimo, 0.35f, 0.65f)
                Gigantes.rachaduras(p, peca.alvo.x, peca.alvo.y, 44f, Cinema.suave(Cinema.fase(peca.desdeOUltimo, 0f, 0.08f)), 0.35f, m.tons(peca.elemento), peca.alvo.x.toInt(), 10, some)
            }
            is MarcaNoMonstro -> if (peca.visual == Visual.CORRENTES) boca(p, peca)
            else -> Unit
        }
    }

    private fun sobra(fx: FaixaDaUlt) = ((fx.duracao - fx.idade) / FaixaDaUlt.RASTRO).coerceIn(0f, 1f)

    /** Onde alguma coisa vai cair: a sombra que cresce e o círculo de runas que fecha na hora. */
    private fun alvo(p: Pincel, x: Float, y: Float, raio: Float, k: Float, cs: IntArray) {
        impactos.elipse(p, x, y, raio * (0.3f + 0.6f * k), raio * (0.3f + 0.6f * k) * ACH, Cor.comAlfa(Paleta.PRETO, (60 + 100 * k).toInt()))
        Cinema.circulo(p, x.roundToInt(), y.roundToInt(), raio, ACH, relogio * 1.6f, 1f, cs[4], Cor.comAlfa(cs[3], 190))
        val fecha = raio * (1f + 0.8f * (1f - k))
        if (k < 1f) Cinema.anel(p, x.roundToInt(), y.roundToInt(), fecha, fecha * ACH, 2f, cs[4])
    }

    private fun alvoDaQueda(p: Pincel, q: QuedaDaUlt) {
        val cs = m.tons(q.elemento)
        val k = (q.idade / q.atraso).coerceIn(0f, 1f)
        when (q.visual) {
            Visual.BARRIL -> return
            Visual.ESPINHOS, Visual.RAIZES -> Gigantes.rachaduras(p, q.x, q.y, q.raio, k, k, cs, q.x.toInt(), 9)
            else -> alvo(p, q.x, q.y, q.raio, k, cs)
        }
        if (q.visual == Visual.METEORO && k > 0.5f) Gigantes.rachaduras(p, q.x, q.y, q.raio * 0.8f, Cinema.fase(k, 0.5f, 1f), k, cs, q.x.toInt(), 7)
    }

    /** O leque de um canal: só a beira, que respira. */
    private fun leque(p: Pincel, c: CanalDaUlt) {
        val cs = m.tons(c.elemento)
        val meia = c.abertura * GRAU / 2f
        val n = (c.raio * meia * 2f).toInt().coerceAtLeast(8)
        for (i in 0..n) {
            if ((i + (relogio * 14f).toInt()) % 6 >= 4) continue
            val a = c.angulo - meia + 2f * meia * i / n
            p.retangulo((h.x + cos(a) * c.raio).roundToInt(), (h.y + sin(a) * c.raio * ACH).roundToInt(), 2, 1, cs[4])
        }
    }

    private fun zonaNoChao(p: Pincel, z: ZonaDaUlt) {
        val cs = m.tons(z.elemento)
        val entra = Cinema.suave(Cinema.fase(z.idade, 0f, 0.2f))
        val sai = ((z.duracao - z.idade) / 0.35f).coerceIn(0f, 1f)
        val r = z.raio * entra
        val semente = (z.x * 3f).toInt()
        when (z.visual) {
            Visual.CHAO_GELADO -> {
                gelo(p, z.x, z.y, r, sai, cs, semente)
            }
            Visual.BRASA -> {
                impactos.elipse(p, z.x, z.y, r * 0.9f, r * 0.9f * ACH, Cor.comAlfa(Paleta.PRETO, (120 * sai).toInt()))
                Gigantes.rachaduras(p, z.x, z.y, r, 1f, 0.55f + 0.4f * sin(relogio * 6f), cs, semente, 9, sai)
            }
            Visual.REDEMOINHO -> Colossos.redemoinho(p, z.x, z.y, r * (0.4f + 0.6f * sai), z.idade, cs, sai)
            Visual.AREIA -> Colossos.redemoinho(p, z.x, z.y, r * (0.4f + 0.6f * sai), z.idade, cs, 0.62f * sai)
            Visual.JARDIM -> {
                impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[0], (170 * sai).toInt()))
                Gigantes.rachaduras(p, z.x, z.y, r * 1.05f, 1f, 0.5f + 0.3f * sin(relogio * 5f), cs, semente, 11, sai)
            }
            Visual.SUPERNOVA -> {
                val f = z.fracao
                impactos.elipse(p, z.x, z.y, r, r * ACH, Cor.comAlfa(cs[2], (40 + 90 * f).toInt()))
                Cinema.circulo(p, z.x.roundToInt(), z.y.roundToInt(), z.raio, ACH, relogio * (1.5f + 5f * f), 1f, cs[4], cs[3])
                Colossos.puxados(p, z.x, z.y, z.raio * 1.5f, z.idade, 1f, cs)
            }
            Visual.FENDA_ACESA -> fenda(p, z.x, z.y, z.angulo, z.comprimento, cs, min(1f, sai), semente)
            Visual.RODA_DA_LUA -> Cinema.circulo(p, z.x.roundToInt(), z.y.roundToInt(), z.raio * 1.05f * entra, ACH, -relogio * 3f, sai, cs[4], cs[3], 8)
            Visual.ABISMO -> {
                Colossos.redemoinho(p, z.x, z.y, r * (0.7f + 0.3f * sai), -z.idade * 1.4f, trevasEmBrasa(cs), 1f)
                Colossos.puxados(p, z.x, z.y, z.raio * 1.5f, z.idade, 1f, cs, 34)
            }
            else -> Unit
        }
    }

    private fun trevasEmBrasa(cs: IntArray) = intArrayOf(Paleta.PRETO, Cor.misturar(cs[0], Paleta.PRETO, 0.4f), cs[1], cs[2], cs[3])

    /** O chão congelado: a placa azul, os riscos brancos e a beira de geada. */
    private fun gelo(p: Pincel, x: Float, y: Float, raio: Float, forca: Float, cs: IntArray, semente: Int) {
        if (raio < 3f || forca <= 0.02f) return
        for (yy in floor(y - raio * ACH).toInt()..(y + raio * ACH).toInt() + 1) for (xx in floor(x - raio).toInt()..(x + raio).toInt() + 1) {
            val dx = xx + 0.5f - x
            val dy = (yy + 0.5f - y) / ACH
            val a = atan2(dy, dx)
            val d = sqrt(dx * dx + dy * dy) / (raio * (0.92f + 0.07f * abs(sin(a * 6f + semente))))
            if (d > 1f) continue
            val risco = (xx - yy * 2 + (sin(yy * 0.4f) * 3f).toInt()).mod(23)
            p.ponto(xx, yy, Cor.comAlfa(if (d > 0.93f) Paleta.BRANCO else if (risco < 2) cs[4] else if (d > 0.7f) cs[3] else cs[2], ((if (d > 0.93f || risco < 2) 215 else 130) * forca).toInt()))
        }
    }

    /** Uma fenda de lava que corre no [angulo] até [ate] px: a beira escura, a lava e o fio branco que anda. */
    fun fenda(p: Pincel, x0: Float, y0: Float, angulo: Float, ate: Float, cs: IntArray, forca: Float, semente: Int) {
        if (ate < 2f || forca <= 0.02f) return
        val ux = cos(angulo)
        val uy = sin(angulo)
        val passo = 7f
        val n = (ate / passo).toInt()
        fun em(i: Int): Pair<Float, Float> {
            val d = min(ate, i * passo)
            val z = if (i == 0) 0f else (Cinema.sorte(i, semente + (angulo * 50f).toInt()) - 0.5f) * 8f
            return (x0 + ux * d - uy * z) to (y0 + (uy * d + ux * z) * ACH)
        }
        val a = (255 * forca).toInt()
        for (camada in 0..2) for (i in 0..n) {
            val (ax, ay) = em(i)
            val (bx, by) = em(i + 1)
            val g = (if (i % 3 == 1) 9f else 6.5f) * (0.4f + 0.6f * forca)
            when (camada) {
                0 -> p.traco(ax, ay, bx, by, g + 4f, g + 4f, Cor.comAlfa(Cor.misturar(cs[0], Paleta.PRETO, 0.5f), a))
                1 -> p.traco(ax, ay, bx, by, g, g, Cor.comAlfa(if ((i + (relogio * 9f).toInt()) % 4 == 0) cs[3] else cs[2], a))
                else -> p.traco(ax, ay, bx, by, g * 0.45f, g * 0.3f, Cor.comAlfa(if ((i - (relogio * 12f).toInt()).mod(5) == 0) Paleta.BRANCO else cs[4], a))
            }
        }
    }

    /** O buraco de onde sai a corrente, embaixo de quem ela prende. */
    private fun boca(p: Pincel, mk: MarcaNoMonstro) {
        val cs = m.tons(mk.elemento)
        val k = min(Cinema.fase(mk.idade, 0f, 0.15f), ((mk.duracao - mk.idade) / 0.3f).coerceIn(0f, 1f))
        if (k > 0.05f) Cinema.circulo(p, mk.x.roundToInt(), mk.y.roundToInt(), 21f * k, ACH, relogio * 2f, 1f, cs[4], cs[3], 5)
    }

    // ---- Por cima de todos --------------------------------------------------------------------------------

    fun porCima(p: Pincel, peca: PecaDaUlt) {
        if (peca.visual.daHabilidade) return miudas.porCima(p, peca)
        when (peca) {
            is OndaDaUlt -> onda(p, peca)
            is FaixaDaUlt -> faixa(p, peca)
            is QuedaDaUlt -> queda(p, peca)
            is ZonaDaUlt -> zona(p, peca)
            is ProjetilDaUlt -> projetil(p, peca)
            is GolpesDaUlt -> golpes(p, peca)
            is SaltoDaUlt -> salto(p, peca)
            is CorridaDaUlt -> corrida(p, peca)
            is CadeiaDaUlt -> cadeia(p, peca)
            is CanalDaUlt -> canal(p, peca)
            is MarcaNoMonstro -> marca(p, peca)
            else -> Unit
        }
    }

    /** As ondas de lâmina levam a arma gigante com elas; as outras já são o impacto ([ImpactosDaUlt]). */
    private fun onda(p: Pincel, o: OndaDaUlt) {
        val cs = m.tons(o.elemento)
        val k = Cinema.suave(o.fracao)
        val esc = (o.raio / Gigantes.alcance(u.arma) * 1.05f).coerceIn(0.35f, 1f)
        when (o.visual) {
            Visual.GIRO, Visual.CEIFA -> Gigantes.arma(p, u.arma, cs, o.x, o.y - 8f, m.lado * (-2.2f + 6.3f * k), esc)
            Visual.CORTE -> {
                val a = atan2(sin(o.angulo) * ACH, cos(o.angulo)) + PI.toFloat() / 2f
                Gigantes.arma(p, u.arma, cs, o.x, o.y - 8f, a + m.lado * (-1.7f + 3.4f * k), esc)
            }
            Visual.PAGINAS -> for (i in 0 until 34) {
                val a = o.angulo + (Cinema.sorte(i, 21) - 0.5f) * o.abertura
                val d = o.raio * Cinema.suave(o.fracao) * (0.25f + 0.85f * Cinema.sorte(i, 22))
                pagina(p, o.x + cos(a) * d, o.y - 9f + sin(a) * d * ACH + sin(o.idade * 14f + i) * 5f, i, o.idade, cs)
            }
            else -> Unit
        }
    }

    fun pagina(p: Pincel, x: Float, y: Float, i: Int, t: Float, cs: IntArray) =
        Colossos.pagina(p, x, y, 8f + 6f * Cinema.sorte(i, 23), i * 1.7f + t * 5f, t * (9f + 5f * Cinema.sorte(i, 24)) + i, cs[1])

    private fun faixa(p: Pincel, fx: FaixaDaUlt) {
        val cs = m.tons(fx.elemento)
        val forca = sobra(fx)
        val frente = fx.frente
        val x = fx.xEm(frente)
        val y = fx.yEm(frente) - ALTO
        val x0 = fx.x
        val y0 = fx.y - ALTO
        val a = atan2(sin(fx.angulo) * ACH, cos(fx.angulo))
        val ux = cos(a)
        val uy = sin(a)
        val longe = sqrt((x - x0) * (x - x0) + (y - y0) * (y - y0))
        val g = (fx.largura / 10f).coerceIn(0.6f, 1.5f)
        when (fx.visual) {
            Visual.MEIA_LUA -> for (i in 2 downTo 0) {
                val d = frente - i * 12f
                if (d > 0f) Colossos.meiaLua(p, fx.xEm(d), fx.yEm(d) - ALTO, a, (13f - i * 2.5f) * g, cs, forca * (if (i == 0) 1f else 0.55f / i))
            }
            Visual.FACA -> {
                p.traco(x - ux * 20f, y - uy * 20f, x, y, 0.8f, 2.4f, Cor.comAlfa(cs[3], (255 * forca).toInt()))
                faca(p, x, y, fx.idade * 24f, 8f * g, cs)
            }
            Visual.LANCA_DE_LUZ -> {
                Gigantes.risco(p, (x0 + x) / 2f, (y0 + y) / 2f, a, longe + 10f, 17f * g * forca, 1f, cs)
                val esc = 0.85f * g
                val ate = Gigantes.alcance(u.arma) * esc
                Gigantes.arma(p, u.arma, cs, x - ux * ate, y - uy * ate, a + PI.toFloat() / 2f, esc, alfa = min(1f, forca * 1.6f))
                aneis(p, fx, frente, a, 11f * g, cs, forca)
            }
            Visual.MAREMOTO -> Colossos.ondaGigante(p, fx.xEm(frente), fx.yEm(frente) + 3f, fx.angulo, (0.3f + 0.034f * fx.largura) * (0.45f + 0.55f * min(1f, frente / 26f)) * (0.35f + 0.65f * forca), fx.idade, cs, min(1f, forca * 1.8f))
            Visual.MACHADO -> {
                val gira = fx.idade * 21f
                val esc = 0.6f * g
                for (k in 0..1) Gigantes.talho(p, x, y, 52f * esc, 52f * esc * 0.85f, gira + k * PI.toFloat(), gira + k * PI.toFloat() + 2.3f, 13f * esc, cs, alfa = 0.85f * forca)
                Gigantes.armaSolta(p, u.arma, cs, x, y, gira, esc, forca)
            }
            Visual.FENDA -> jorros(p, fx.x, fx.y, fx.angulo, frente, fx.velocidade, fx.idade, cs)
            Visual.FLECHA -> {
                // O rastro fica no ar de ponta a ponta; a flecha é do tamanho de uma lança.
                Gigantes.risco(p, (x0 + x) / 2f, (y0 + y) / 2f, a, longe + 14f, 11f * g * forca, 1f, cs)
                if (fx.parou < 0f && forca > 0.3f) Colossos.flecha(p, x + ux * 6f, y + uy * 6f, ux, uy, 62f, 5f * max(0.8f, g), cs)
                aneis(p, fx, frente, a, 14f * g, cs, forca)
            }
            Visual.FLECHA_ESTELAR -> {
                // Um cometa: o fio branco no meio e a luz da ult dos dois lados.
                p.traco(x0, y0, x, y, 3f * forca, 17f * g * forca, Cor.comAlfa(cs[2], 150))
                p.traco(x0, y0, x, y, 2f * forca, 10f * g * forca, Cor.comAlfa(cs[3], 210))
                p.traco(x0, y0, x, y, 0.8f, 4f * g * forca, Paleta.BRANCO)
                var d = 8f
                while (d < frente) {
                    val i = (d / 8f).toInt()
                    val abre = (frente - d) * 0.09f + 3f
                    val lado = if (i % 2 == 0) 1f else -1f
                    if ((relogio * 9f + i).toInt() % 3 != 0) Cinema.estrela(p, (fx.xEm(d) - uy * abre * lado).roundToInt(), (fx.yEm(d) - ALTO + ux * abre * lado).roundToInt(), 1 + i % 3, cs[4])
                    d += 8f
                }
                Gigantes.estrelao(p, x, y, 19f * g * (0.5f + 0.5f * forca), 8, fx.idade * 7f, Paleta.BRANCO, cs[4])
            }
            Visual.ARPAO -> {
                Colossos.corrente(p, h.x, h.y - ALTO, x - ux * 16f, y - uy * 16f, 7f, m.ferro, barriga = 5f * (1f - forca))
                Colossos.flecha(p, x + ux * 5f, y + uy * 5f, ux, uy, 30f, 4.2f, m.ferro)
            }
            Visual.MANDIBULA -> if (fx.parou < 0f) Colossos.flecha(p, x, y, ux, uy, 24f, 4.6f, m.ferro)
            else -> {
                val luar = fx.visual == Visual.FLECHA_DE_LUAR
                Gigantes.risco(p, x - ux * min(longe, 60f) / 2f, y - uy * min(longe, 60f) / 2f, a, min(longe, 60f) + 4f, 7f * g * forca, 1f, cs)
                if (forca > 0.35f) Colossos.flecha(p, x, y, ux, uy, 26f, 3f * g, cs)
                if (luar) Colossos.meiaLua(p, x - ux * 4f, y - uy * 4f, a, 9f * g, cs, forca) else aneis(p, fx, frente, a, 9f * g, cs, forca)
            }
        }
    }

    /** Os anéis que o ar faz atrás do que passa muito depressa. */
    private fun aneis(p: Pincel, fx: FaixaDaUlt, frente: Float, a: Float, raio: Float, cs: IntArray, forca: Float) {
        val ux = cos(a)
        val uy = sin(a)
        var d = 24f
        while (d < frente - 4f) {
            val k = ((frente - d) / 90f).coerceIn(0f, 1f)
            val r = raio * (0.5f + 0.9f * Cinema.suave(k))
            val cor = Cor.comAlfa(if (k < 0.4f) Paleta.BRANCO else cs[4], (255 * (1f - k) * forca).toInt())
            val cx = fx.xEm(d)
            val cy = fx.yEm(d) - ALTO
            for (i in 0 until 40) {
                val th = i * Cinema.VOLTA / 40f
                p.ponto((cx - uy * r * cos(th) + ux * r * 0.32f * sin(th)).roundToInt(), (cy + ux * r * cos(th) + uy * r * 0.32f * sin(th)).roundToInt(), cor)
            }
            d += 30f
        }
    }

    private fun faca(p: Pincel, x: Float, y: Float, gira: Float, r: Float, cs: IntArray) {
        val c = cos(gira)
        val s = sin(gira)
        p.traco(x - c * r * 0.6f, y - s * r * 0.6f, x + c * r, y + s * r, 5f, 2f, cs[0])
        p.traco(x, y, x + c * r, y + s * r, 3.4f, 0.8f, cs[4])
        p.traco(x - c * r * 0.6f, y - s * r * 0.6f, x - c * r * 0.15f, y - s * r * 0.15f, 2.4f, 2.4f, cs[2])
    }

    /** Os jorros de lava em fila: cada um sai quando a fenda passa por ele. */
    private fun jorros(p: Pincel, x: Float, y: Float, angulo: Float, ate: Float, velocidade: Float, idade: Float, cs: IntArray) {
        var d = 12f
        var i = 0
        while (d <= ate) {
            impactos.geiser(p, x + cos(angulo) * d, y + sin(angulo) * d * ACH, 24f + 26f * Cinema.sorte(i, 9), idade - d / velocidade, cs, i * 7 + (angulo * 9f).toInt())
            d += 21f
            i++
        }
    }

    // ---- As quedas ----------------------------------------------------------------------------------------

    private fun queda(p: Pincel, q: QuedaDaUlt) {
        val cs = m.tons(q.elemento)
        val x = q.x
        val y = q.y
        val k = (q.idade / q.atraso).coerceIn(0f, 1f)
        val semente = (x * 5f + y).toInt()
        val topo = vista.y0
        if (q.caiu) return
        val vem = if (x > vista.cx) -1f else 1f
        when (q.visual) {
            Visual.RAIO, Visual.TRIADE_RAIO -> {
                Gigantes.nuvem(p, x, topo + 14f, 120f, relogio, min(1f, k * 2f), Gigantes.TEMPESTADE, semente)
                if ((relogio * 20f).toInt() % 3 == 0) Gigantes.raio(p, x - 26f, topo + 20f, x + 22f, topo + 34f, 1.4f, (relogio * 20f).toInt(), cs, 2)
            }
            Visual.ESTRELA -> {
                val c = Cinema.acelera(k)
                val sx = x + vem * 84f * (1f - c)
                val sy = topo - 20f + (y - 8f - topo + 20f) * c
                val a = atan2(y - 8f - (topo - 20f), -vem * 84f)
                Gigantes.risco(p, sx - cos(a) * 34f, sy - sin(a) * 34f, a, 76f, 15f, 1f, cs)
                Gigantes.estrelao(p, sx, sy, 17f + 5f * k, 10, relogio * 8f, Paleta.BRANCO, cs[4])
            }
            Visual.METEORO, Visual.TRIADE_FOGO -> {
                val grande = q.visual == Visual.METEORO
                val c = if (grande) k * k else Cinema.acelera(k)
                val sx = x + vem * (if (grande) 96f else 56f) * (1f - c)
                val sy = topo - 30f + (y - 10f - topo + 30f) * c
                val a = atan2(y - 10f - (topo - 30f), -vem * (if (grande) 96f else 56f))
                val r = if (grande) 11f + 15f * c else 11f
                Gigantes.meteoro(p, sx, sy, r, a, r * 4.2f, relogio, cs)
            }
            Visual.TRIADE_GELO -> {
                val sy = topo - 40f + (y - topo + 40f) * Cinema.acelera(k)
                p.traco(x, sy - 62f, x, sy, 17f, 2f, cs[1])
                p.traco(x, sy - 60f, x, sy - 2f, 13f, 1f, cs[3])
                p.traco(x - 2.5f, sy - 58f, x - 0.4f, sy - 6f, 5f, 0.8f, Paleta.BRANCO)
            }
            Visual.SOL_A_PINO -> {
                val c = Cinema.fase(k, 0.55f, 1f)
                val sy = topo + 36f + (y - 12f - topo - 36f) * c * c
                Gigantes.sol(p, x, sy, 13f + 17f * Cinema.suave(k), relogio, cs)
            }
            Visual.BARRIL -> {
                val rola = (q.atraso - 0.5f).coerceAtLeast(0.01f)
                val f = (q.idade / rola).coerceIn(0f, 1f)
                val bx = q.deX + (x - q.deX) * f
                val by = q.deY + (y - q.deY) * f - 11f - abs(sin(q.idade * 11f)) * 7f * (1f - f)
                val treme = if (f >= 1f) sin(relogio * 70f) * 1.4f else 0f
                val gira = if (f < 1f) q.idade * 10f * (if (x < q.deX) -1f else 1f) else 0f
                m.barril(p, bx + treme, by, gira, 0.62f, if (f >= 1f && (relogio * 16f).toInt() % 2 == 0) cs[4] else 0)
                Gigantes.estrelao(p, bx + treme + 4f, by - 17f, if ((relogio * 24f).toInt() % 2 == 0) 9f else 6f, 6, relogio * 9f, Paleta.BRANCO, cs[3])
            }
            Visual.ESPINHOS, Visual.RAIZES -> Gigantes.poeirao(p, x, y, q.raio * 0.8f, k * 0.5f, 0.6f, Gigantes.POEIRA, semente, 10)
            else -> Unit
        }
    }

    // ---- As zonas -----------------------------------------------------------------------------------------

    private fun zona(p: Pincel, z: ZonaDaUlt) {
        val cs = m.tons(z.elemento)
        val entra = Cinema.suave(Cinema.fase(z.idade, 0f, 0.3f))
        val sai = ((z.duracao - z.idade) / 0.4f).coerceIn(0f, 1f)
        val semente = (z.x * 3f).toInt()
        when (z.visual) {
            Visual.BRASA -> for (i in 0 until 7) {
                val a = i * Cinema.VOLTA / 7f + 0.4f
                val d = z.raio * (0.35f + 0.45f * Cinema.sorte(i, semente))
                Colossos.chamas(p, z.x + cos(a) * d, z.y + sin(a) * d * ACH, 6f, (15f + 8f * Cinema.sorte(i, 8)) * entra * sai, relogio, cs, i * 5)
            }
            Visual.AREIA -> Colossos.tornado(p, z.x, z.y + 3f, 96f * entra * (0.3f + 0.7f * sai), z.raio * 0.98f, z.idade, cs, 0.86f * min(1f, sai * 1.5f))
            Visual.REDEMOINHO -> for (i in 0 until 5) {
                val a = i * Cinema.VOLTA / 5f + 0.5f - z.idade * 0.5f
                val k = Cinema.suave(Cinema.fase(z.idade, 0.1f + i * 0.09f, 0.5f + i * 0.09f)) * sai
                Colossos.tentaculo(p, z.x + cos(a) * z.raio * 0.86f, z.y + sin(a) * z.raio * 0.86f * ACH, 46f, 10f, relogio + i * 2f, k, if (cos(a) > 0f) -1f else 1f, cs)
            }
            Visual.JARDIM -> for ((i, l) in LUGARES.withIndex()) {
                val k = Cinema.mola(Cinema.fase(z.idade, 0.05f + i * 0.08f, 0.4f + i * 0.08f)) * sai
                val morde = ((z.idade * 1.7f + i * 0.37f) % 1f)
                Colossos.carnivora(p, z.x + l.first * z.raio, z.y + l.second * z.raio * ACH, 34f + 12f * Cinema.sorte(i, 3), k, relogio + i, if (morde < 0.72f) morde / 0.72f else 0f, if (l.first > 0f) -1f else 1f, cs)
            }
            Visual.SUPERNOVA -> {
                val fecha = Cinema.fase(z.idade, z.duracao - 0.14f, z.duracao)
                val r = (7f + 21f * Cinema.suave(z.fracao)) * (1f - 0.9f * fecha)
                val y = z.y - 34f
                Colossos.fachos(p, z.x, y, r, r * 2.4f, 12, relogio * 1.4f, Cor.comAlfa(cs[3], 120))
                Gigantes.sol(p, z.x, y, r, relogio, cs)
                Colossos.puxados(p, z.x, y, 74f, z.idade, 1f, cs, 22, achatado = 1f)
            }
            Visual.CHAO_GELADO -> impactos.brotam(p, z.x, z.y, z.raio * 0.94f, z.idade, z.duracao, cs, semente, ImpactosDaUlt.Broto.CRISTAL)
            Visual.FENDA_ACESA -> {
                val v = 400f
                jorros(p, z.x, z.y, z.angulo, z.comprimento, v, z.idade + z.comprimento / v, cs)
                var d = 10f
                var i = 0
                while (d < z.comprimento) {
                    Colossos.chamas(p, z.x + cos(z.angulo) * d, z.y + sin(z.angulo) * d * ACH, 5f, (9f + 5f * Cinema.sorte(i, semente)) * sai, relogio, cs, i * 3)
                    d += 15f
                    i++
                }
            }
            Visual.RODA_DA_LUA -> {
                val gira = z.idade * 12f
                val r = z.raio * 1.25f * (0.5f + 0.5f * entra)
                for (k in 0..2) Gigantes.talho(p, z.x, z.y - 7f, r, r * 0.66f, gira + k * Cinema.VOLTA / 3f, gira + k * Cinema.VOLTA / 3f + 1.8f, 12f, cs, alfa = sai)
                Gigantes.arma(p, u.arma, cs, z.x, z.y - 8f, gira + 1.2f, z.raio * 1.15f / Gigantes.alcance(u.arma), alfa = sai)
            }
            Visual.ABISMO -> {
                val r = 6f + 12f * Cinema.suave(Cinema.fase(z.idade, 0f, 0.5f))
                Colossos.buracoNegro(p, z.x, z.y - 32f, r, z.idade, cs)
                Colossos.puxados(p, z.x, z.y - 32f, 78f, z.idade, 1f, cs, 20, achatado = 1f)
            }
            else -> Unit
        }
    }

    // ---- Os tiros, os golpes, os saltos e as corridas -------------------------------------------------------

    private fun projetil(p: Pincel, pr: ProjetilDaUlt) {
        val cs = m.tons(pr.elemento)
        val ux = cos(pr.angulo)
        val uy = sin(pr.angulo)
        val atras = min(70f, pr.idade * 420f)
        if (atras > 4f) Gigantes.risco(p, pr.x - ux * atras / 2f, pr.y - uy * atras / 2f, pr.angulo, atras, if (pr.visual == Visual.VIROTE) 8f else 9f, 1f, cs)
        when {
            pr.visual == Visual.PUNHAL -> faca(p, pr.x, pr.y, pr.idade * 26f, 12f, cs)
            // A flecha do arco de caça é um falcão.
            pr.visual == Visual.FLECHA && u.arma == Arma.ARCO_DE_CACA ->
                p.molde(Criaturas.FALCAO, cs, pr.x - ux * 10f, pr.y - uy * 10f, pr.angulo, 0.52f)
            pr.visual == Visual.VIROTE -> Colossos.flecha(p, pr.x, pr.y, ux, uy, 30f, 4f, cs)
            else -> Colossos.flecha(p, pr.x, pr.y, ux, uy, 32f, 3.6f, cs)
        }
    }

    private fun golpes(p: Pincel, g: GolpesDaUlt) {
        if (g.feitos <= 0) return
        val a = g.alvo
        val cs = m.tons(g.elemento)
        val x = a.x
        val y = a.y - 9f - a.altura
        val lado = if (h.x <= x) 1f else -1f
        val t = g.desdeOUltimo
        val i = g.feitos - 1
        when (g.visual) {
            Visual.MORDIDA -> Colossos.mordida(p, x, y, if (i % 2 == 0) lado else -lado, t, (0.62f + a.raio * 0.02f).coerceIn(0.7f, 1f), cs, outra = g.feitos < g.vezes)
            Visual.MACHADADA -> machadada(p, x, a.y, lado, t, cs)
            Visual.RETALHO -> {
                val k = Cinema.fase(t, 0f, 0.19f)
                val ang = (if (i % 2 == 0) 0.75f else -0.75f) + (i - 2) * 0.22f
                Gigantes.risco(p, x, y, ang, 104f, 15f * (1f - k * k), Cinema.suave(Cinema.fase(t, 0f, 0.05f)).coerceAtLeast(0.55f), cs)
                // Os dentes da serra, que saltam do corte.
                for (j in -3..3) {
                    val d = j * 12f
                    val sai = 5f + 14f * Cinema.suave(k)
                    p.traco(x + cos(ang) * d - sin(ang) * 3f, y + sin(ang) * d + cos(ang) * 3f, x + cos(ang) * (d + 5f) - sin(ang) * sai, y + sin(ang) * (d + 5f) + cos(ang) * sai, 4f * (1f - k), 0.6f, cs[3])
                }
            }
            Visual.PICADA -> {
                val k = Cinema.fase(t, 0f, 0.13f)
                val vem = if (i % 2 == 0) lado else -lado
                val bote = 1f - abs(k * 2f - 0.55f).coerceAtMost(1f)
                p.molde(Criaturas.SERPENTE, cs, x - vem * (58f - 22f * bote), a.y + 14f, vem * (0.12f + 0.16f * bote), 0.82f, vem < 0f)
                if (t < 0.06f) Gigantes.estrelao(p, x, y, 15f, 7, i.toFloat(), Paleta.BRANCO, cs[4])
            }
            Visual.AURORA -> {
                val k = Cinema.fase(t, 0f, 0.15f)
                val r = 15f + 5f * i
                Colossos.fachos(p, x, y, 4f, r * 2.3f, 10, i * 0.5f + relogio, Cor.comAlfa(cs[3], 150))
                Gigantes.estrelao(p, x, y, r * (1.1f - 0.35f * k), 8, i * 0.4f, Paleta.BRANCO, cs[4])
                Gigantes.risco(p, x, y, i * 1.26f + 0.4f, 96f, 9f * (1f - k), 1f, cs)
            }
            else -> Unit
        }
    }

    /** O machado gigante que desce do alto, crava em ([x], [y]) e fica preso no chão até se desfazer. */
    private fun machadada(p: Pincel, x: Float, y: Float, lado: Float, t: Float, cs: IntArray) {
        val desce = Cinema.fase(t, 0f, 0.05f)
        val some = 1f - Cinema.fase(t, 0.4f, 0.65f)
        val esc = 1f
        val ate = Gigantes.alcance(u.arma) * esc * 0.86f
        val fim = lado * 1.72f
        val giro = lado * (0.25f + 1.47f * desce)
        // A mão fica parada: quem anda é a lâmina.
        val mx = x - sin(fim) * ate
        val my = y - 3f + cos(fim) * ate
        val treme = if (t < 0.2f) sin(t * 90f) * 2f * (1f - t / 0.2f) else 0f
        if (t < 0.16f) Gigantes.talho(p, mx, my, ate * 1.12f, ate * 1.12f, -PI.toFloat() / 2f + lado * 0.1f, -PI.toFloat() / 2f + fim, 30f * (1f - t / 0.16f), cs, Cinema.fase(t, 0.03f, 0.16f), 1f)
        Gigantes.arma(p, u.arma, cs, mx, my + treme, giro, esc, lado < 0f, some)
        if (t < 0.09f) Gigantes.estrelao(p, x, y - 6f, 40f * (1f - t * 5f), 11, 0.2f, Paleta.BRANCO, cs[4])
        Gigantes.poeirao(p, x, y, 40f, t, 0.7f, Gigantes.POEIRA, 7, 16)
        Gigantes.pedras(p, x, y, 30f, t, cs, 9, 12)
    }

    private fun salto(p: Pincel, s: SaltoDaUlt) {
        val cs = m.tons(s.elemento)
        val x = h.x
        val y = h.y - s.alturaAgora
        if (s.visual == Visual.VOO) {
            Colossos.asas(p, x, y - 13f, Cinema.suave(Cinema.fase(s.idade, 0f, 0.12f)), 0.35f * sin(s.idade * 17f), cs, 0.95f)
            for (i in 0 until 9) {
                val cai = (s.idade * 1.3f + i * 0.13f) % 1f
                m.pena(p, x + (Cinema.sorte(i, 3) - 0.5f) * 56f + sin(cai * 8f + i) * 4f, y - 26f + cai * 44f, i + cai * 5f)
            }
            return
        }
        val desce = s.fracao > 0.5f
        val dir = if (s.paraX < s.deX) -1f else 1f
        val vx = (s.paraX - s.deX) / s.duracao
        val vy = (s.paraY - s.deY) / s.duracao - cos(s.fracao * PI.toFloat()) * PI.toFloat() * s.altura / s.duracao
        val a = atan2(vy, vx)
        if (u.arma == Arma.LANCA_DRAGAO) {
            // Sobe num fio de fogo; na descida, o dragão toma o corpo dele e mergulha.
            val k = if (desce) Cinema.fase(s.fracao, 0.5f, 0.68f) else 0f
            val calda = 30f + 60f * k
            Gigantes.meteoro(p, x, y - 10f, 9f + 5f * k, a, calda, relogio, cs)
            if (k > 0f) {
                val giro = if (dir > 0f) a else PI.toFloat() + a
                p.molde(Criaturas.DRAGAO, cs, x, y - 14f, giro, 0.55f + 0.35f * k, dir < 0f)
                p.molde(Criaturas.MANDIBULA, cs, x, y - 14f, giro + dir * 0.5f * k, 0.55f + 0.35f * k, dir < 0f)
            }
            return
        }
        // Os outros saltos descem com a arma gigante.
        Gigantes.arma(p, u.arma, cs, x, y - 9f, dir * (-1.5f + 3.6f * Cinema.acelera(Cinema.fase(s.fracao, 0.25f, 1f))), 0.8f)
    }

    private fun corrida(p: Pincel, c: CorridaDaUlt) {
        val cs = m.tons(c.elemento)
        val x = h.x
        val y = h.y
        if (c.visual == Visual.RECUO) {
            Gigantes.poeirao(p, c.deX, c.deY, 17f, c.idade, 0.45f, Gigantes.POEIRA, 5, 9)
            return
        }
        val dir = if (cos(c.angulo) < 0f) -1f else 1f
        val fim = if (c.chegou) 1f - ((c.duracao - c.idade) / 0.3f).coerceIn(0f, 1f) else 0f
        val a = sin(c.angulo) * ACH * 0.55f * dir
        // O espírito corre com o herói dentro e, no fim, segue sozinho e se desfaz.
        val passa = fim * 26f
        val galope = abs(sin(c.idade * 19f)) * 4f
        for (i in 2 downTo 0) {
            val d = passa - i * 15f
            if (i > 0 && c.andou < i * 15f) continue
            p.molde(
                Criaturas.JAVALI, cs, x + cos(c.angulo) * d + dir * 8f, y - 21f - galope + sin(c.angulo) * d * ACH, a, 0.92f + 0.2f * fim, dir < 0f,
                (1f - fim) * (if (i == 0) 0.94f else 0.3f / i),
            )
        }
        Gigantes.poeirao(p, x - cos(c.angulo) * 16f, y - sin(c.angulo) * 16f * ACH, 22f, (c.idade * 1.6f) % 0.5f, 0.5f, Gigantes.POEIRA, 3, 10)
    }

    // ---- As correntes, os canais e as marcas -----------------------------------------------------------------

    private fun cadeia(p: Pincel, c: CadeiaDaUlt) {
        val cs = m.tons(c.elemento)
        val fim = ((c.duracao - c.idade) / CadeiaDaUlt.DEPOIS).coerceIn(0f, 1f)
        var ax = c.deX
        var ay = c.deY - 9f
        for ((i, ponto) in c.caminho.withIndex()) {
            val desde = c.idade - c.quando[i]
            val (bx, by) = ponto
            when (c.visual) {
                Visual.CORRENTE_DE_RAIO -> if (desde < 0.42f) {
                    val q = (c.idade * 24f).toInt()
                    val g = 4.6f * (1f - desde / 0.42f)
                    Gigantes.raio(p, ax, ay, bx, by, g, i * 13 + q, cs, 2)
                    if (desde < 0.16f) Gigantes.raio(p, bx + 14f, vista.y0, bx, by, g * 0.9f, i * 7 + q, cs, 3)
                    Gigantes.estrelao(p, bx, by, 17f * (1f - desde / 0.42f), 8, i + q.toFloat(), Paleta.BRANCO, cs[3])
                }
                Visual.MIL_CORTES -> if (desde < 0.34f) for (j in 0..2) {
                    val k = desde / 0.34f
                    val a = Cinema.sorte(i * 3 + j, 51) * PI.toFloat()
                    Gigantes.risco(p, bx + (Cinema.sorte(i * 3 + j, 52) - 0.5f) * 26f, by + (Cinema.sorte(i * 3 + j, 53) - 0.5f) * 26f, a, 90f + 70f * Cinema.sorte(i * 3 + j, 54), 6.5f * (1f - k), Cinema.fase(desde, j * 0.02f, 0.05f + j * 0.02f).coerceAtLeast(0.3f), cs)
                }
                // A dança: a linha de um alvo ao outro passa dos dois e fica acesa; no fim, todas brilham juntas e somem.
                else -> {
                    val dx = bx - ax
                    val dy = by - ay
                    val g = if (fim < 1f) 8f * fim * fim + (if (fim > 0.75f) 4f else 0f) else 2.4f + 6f * (1f - Cinema.fase(desde, 0f, 0.14f))
                    Gigantes.risco(p, (ax + bx) / 2f, (ay + by) / 2f, atan2(dy, dx), sqrt(dx * dx + dy * dy) + 56f, g, Cinema.fase(desde, 0f, 0.05f).coerceAtLeast(0.4f), cs)
                    if (desde < 0.12f || fim in 0.4f..0.99f) Gigantes.estrelao(p, bx, by, 13f, 8, i.toFloat(), Paleta.BRANCO, cs[4])
                }
            }
            ax = bx
            ay = by
        }
    }

    private fun canal(p: Pincel, c: CanalDaUlt) {
        val cs = m.tons(c.elemento)
        val ab = c.abertura * GRAU
        val a = atan2(sin(c.angulo) * ACH, cos(c.angulo))
        val sai = ((c.duracao - c.idade) / 0.25f).coerceIn(0f, 1f)
        when (c.visual) {
            Visual.TEMPESTADE_DE_MACA -> {
                val tique = c.duracao / 6f
                val n = (c.idade / tique).toInt()
                val dir = if (cos(c.angulo) < 0f) -1f else 1f
                for (j in max(0, n - 1)..n) {
                    val s = c.idade - j * tique
                    if (s > tique * 1.7f) continue
                    val b = c.angulo + (Cinema.sorte(j, 61) - 0.5f) * ab * 0.85f
                    val d = c.raio * (0.55f + 0.4f * Cinema.sorte(j, 62))
                    val px = h.x + cos(b) * d
                    val py = h.y + sin(b) * d * ACH
                    val k = Cinema.acelera(Cinema.fase(s, 0f, 0.07f))
                    val some = 1f - Cinema.fase(s, tique * 0.9f, tique * 1.7f)
                    Gigantes.rachaduras(p, px, py, 24f, Cinema.fase(s, 0.05f, 0.12f), 0.3f, cs, j * 5, 7, some)
                    val esc = 0.72f
                    val ate = Gigantes.alcance(u.arma) * esc * 0.9f
                    Gigantes.arma(p, u.arma, cs, px - dir * ate, py - 4f, dir * (-0.5f + 2.05f * k), esc, alfa = some)
                    if (s in 0.05f..0.12f) Gigantes.estrelao(p, px, py - 4f, 21f, 9, j.toFloat(), Paleta.BRANCO, cs[4])
                    Gigantes.poeirao(p, px, py, 21f, s - 0.05f, 0.45f, Gigantes.POEIRA, j, 9)
                }
            }
            Visual.SARAIVADA -> {
                // Os riscos dos virotes, sem parar, dentro do leque; o clarão troca de desenho na ponta da besta.
                for (i in 0 until 9) {
                    val s = (c.idade * 3.2f + Cinema.sorte(i, 63)) % 1f
                    val volta = (c.idade * 3.2f + Cinema.sorte(i, 63)).toInt()
                    val b = c.angulo + (Cinema.sorte(i * 7 + volta, 64) - 0.5f) * ab
                    val d = 14f + (c.raio - 14f) * s
                    val e = atan2(sin(b) * ACH, cos(b))
                    Gigantes.risco(p, h.x + cos(b) * d, h.y - 10f + sin(b) * d * ACH, e, 30f, 4.4f * sai, 1f, cs)
                }
                val q = (c.idade * 18f).toInt()
                if (q % 3 != 2) Gigantes.estrelao(p, h.x + cos(a) * 15f, h.y - 10f + sin(a) * 15f, 9f + 5f * (q % 2), 7, q.toFloat(), Paleta.BRANCO, cs[3])
            }
            Visual.LABAREDA -> labareda(p, c, a, ab, cs, sai)
            else -> Unit
        }
    }

    private val fogo = Bolotas(58)

    /** O sopro: a cabeça do dragão acima do herói e o fogo que se abre no leque, em bolas que crescem e escurecem. */
    private fun labareda(p: Pincel, c: CanalDaUlt, a: Float, ab: Float, cs: IntArray, sai: Float) {
        val dir = if (cos(c.angulo) < 0f) -1f else 1f
        val entra = Cinema.suave(Cinema.fase(c.idade, 0f, 0.16f))
        val cx = h.x - dir * 34f
        val cy = h.y - 40f - 10f * (1f - entra)
        val bx = cx + dir * 32f
        val by = cy + 7f
        fogo.limpar()
        for (i in 0 until 58) {
            val s = (c.idade / 0.46f + i / 58f) % 1f
            if (c.idade < s * 0.46f) continue
            val solta = Cinema.sorte(i, 8) - 0.5f
            val b = c.angulo + solta * ab * 1.15f
            val d = c.raio * (0.95f + 0.25f * Cinema.sorte(i, 9))
            // Da boca até o chão, no fim do leque: abre devagar e, na ponta, sobe com o calor.
            val x = bx + (h.x + cos(b) * d - bx) * s
            val y = by + (h.y - 6f + sin(b) * d * ACH - by) * s - 10f * sin(s * PI.toFloat()) - 9f * s * s * Cinema.sorte(i, 10)
            val r = (2.2f + 8.6f * s) * (0.55f + 0.75f * Cinema.sorte(i, 11)) * (if (s > 0.72f) 1f - (s - 0.72f) * 2.7f else 1f) * sai
            fogo.por(x, y, r, 0.94f - 0.5f * s, (s * 2.5f + solta * 0.8f).toInt().coerceIn(0, 2))
        }
        val fio = Cor.misturar(cs[0], cs[1], 0.6f)
        fogo.pintar(p, arrayOf(intArrayOf(cs[1], cs[2], cs[3], cs[3], cs[4], Paleta.BRANCO), intArrayOf(cs[1], cs[1], cs[2], cs[2], cs[3], cs[4]), intArrayOf(fio, cs[1], cs[1], cs[2], cs[2], cs[3])), volume = 0.24f)
        // As línguas soltas, que correm na frente.
        for (i in 0 until 12) {
            val s = (c.idade * 3.1f + Cinema.sorte(i, 12)) % 1f
            if (c.idade < 0.2f) continue
            val b = c.angulo + (Cinema.sorte(i, 13) - 0.5f) * ab * 1.3f
            val d = c.raio * (1f + 0.35f * s)
            val x = bx + (h.x + cos(b) * d - bx) * s
            val y = by + (h.y - 8f + sin(b) * d * ACH - by) * s - 12f * sin(s * PI.toFloat())
            p.traco(x, y, x - cos(a) * 7f, y - sin(a) * 7f + 2f, 2.4f * (1f - s) * sai + 0.6f, 0.8f, if (i % 2 == 0) cs[4] else cs[3])
        }
        p.molde(Criaturas.MANDIBULA, cs, cx, cy, dir * 0.55f * sai, 0.72f * entra, dir < 0f, sai)
        p.molde(Criaturas.DRAGAO, cs, cx, cy, -dir * 0.12f, 0.72f * entra, dir < 0f, sai)
    }

    private fun marca(p: Pincel, mk: MarcaNoMonstro) {
        val a = mk.monstro
        val cs = m.tons(mk.elemento)
        val pe = mk.y - (if (a.vivo) a.altura else 0f)
        val alto = m.alturaDo(a)
        val sai = ((mk.duracao - mk.idade) / 0.3f).coerceIn(0f, 1f)
        when (mk.visual) {
            Visual.OLHO -> if (a.vivo) {
                // Abre gigante, encolhe e fica em cima dele.
                val grande = 1f - Cinema.macio(Cinema.fase(mk.idade, 0.9f, 1.3f))
                val r = 12f + 24f * grande
                val y = pe - alto - 10f - 26f * grande
                val k = Cinema.suave(Cinema.fase(mk.idade, 0f, 0.22f)) * sai
                val pisca = if ((mk.idade % 2.1f) > 2f) 0.15f else 1f
                if (grande > 0.02f) for (i in -1..1) p.traco(mk.x + i * 5f, y + r * 0.3f, mk.x + i * 9f, mk.y, 3f, 6f, Cor.comAlfa(cs[3], (70 * grande * k).toInt()))
                Colossos.olho(p, mk.x, y, r, k * pisca, sin(mk.idade * 1.3f) * 0.4f * (1f - grande), 0.9f, cs)
            }
            Visual.CORRENTES -> if (a.vivo) {
                val k = Cinema.suave(Cinema.fase(mk.idade, 0f, 0.18f))
                val meia = a.raio + 5f
                val puxa = sin(relogio * 17f) * 1.2f
                for (i in 0..3) {
                    val lado = if (i % 2 == 0) -1f else 1f
                    val x0 = mk.x + lado * (meia + 17f + (i / 2) * 7f)
                    val y0 = mk.y + (if (i < 2) -7f else 8f)
                    Colossos.corrente(p, x0, y0, mk.x - lado * meia * 0.6f + puxa, pe - alto * (0.35f + 0.22f * i / 3f), 7.5f, cs, 0f, k * sai)
                }
                if (k > 0.8f) for (j in 0..1) {
                    val cy = pe - alto * (0.32f + 0.34f * j)
                    Colossos.corrente(p, mk.x - meia, cy - 2f, mk.x + meia, cy + 2f, 7f, cs, 2.5f, sai)
                }
                Colossos.chamas(p, mk.x, mk.y + 3f, meia + 4f, 13f * k * sai, relogio, intArrayOf(cs[0], cs[1], cs[2], cs[3], cs[4]), a.x.toInt())
            }
            Visual.CRAVADO -> {
                // O cristal negro cresce no corpo e pulsa cada vez mais depressa até estourar.
                val f = (mk.idade / mk.duracao).coerceIn(0f, 1f)
                val y = pe - alto * 0.45f
                val pisca = sin(relogio * (6f + 30f * f)) > 0.2f - f * 0.5f
                val negro = intArrayOf(NEGRO, if (pisca) cs[3] else cs[2], OBSIDIANA, OBSIDIANA_CLARA, if (pisca) cs[3] else BRILHO_DA_OBSIDIANA)
                val cresce = Cinema.mola(Cinema.fase(mk.idade, 0f, 0.2f)) * (0.5f + 0.75f * f)
                p.brilhando(0f) {
                    for ((i, l) in ESTILHACOS.withIndex()) Gigantes.cristal(p, mk.x + l[0] * 0.45f, y + 7f + l[2], l[1], 9f + i % 2 * 3f, l[0], cresce, negro, escuro = true)
                }
                p.halo(mk.x, y, 20f + 10f * f, cs[2], if (pisca) 0.5f else 0.2f)
                Colossos.puxados(p, mk.x, y - 8f, 44f, mk.idade, 0.8f, cs, (6 + 16 * f).toInt(), achatado = 1f)
            }
            else -> Unit
        }
    }

    // ---- A luz --------------------------------------------------------------------------------------------

    /** O que cada peça acende em volta, com o mundo escuro. */
    fun luz(l: CamadaDeLuz, peca: PecaDaUlt) {
        if (peca.visual.daHabilidade) return miudas.luz(l, peca)
        val cs = m.tons(peca.elemento)
        when (peca) {
            is FaixaDaUlt -> l.luz(peca.xEm(peca.frente), peca.yEm(peca.frente) - 6f, 46f, cs[4], sobra(peca), 0.3f)
            is QuedaDaUlt -> if (!peca.caiu) l.luz(peca.x, peca.y, peca.raio * (0.8f + (peca.idade / peca.atraso)), cs[3], 0.8f, 0.25f)
            is ZonaDaUlt -> l.luz(peca.x, peca.y - 8f, peca.raio * 1.7f, cs[3], 0.75f, 0.3f)
            is ProjetilDaUlt -> l.luz(peca.x, peca.y, 34f, cs[4], 0.8f, 0.3f)
            is GolpesDaUlt -> l.luz(peca.alvo.x, peca.alvo.y - 8f, 62f, cs[4], 0.9f, 0.3f)
            is SaltoDaUlt -> l.luz(h.x, h.y - peca.alturaAgora - 8f, 58f, cs[3], 0.9f, 0.35f)
            is CorridaDaUlt -> l.luz(h.x, h.y - 12f, 58f, cs[4], 0.9f, 0.3f)
            is CadeiaDaUlt -> for ((x, y) in peca.caminho.takeLast(3)) l.luz(x, y, 48f, cs[4], 0.9f, 0.3f)
            is CanalDaUlt -> {
                val d = min(peca.raio * 0.5f, 36f)
                l.luz(h.x + cos(peca.angulo) * d, h.y + sin(peca.angulo) * d * ACH, min(peca.raio + 16f, 62f), cs[3], 0.75f, 0.25f)
            }
            is MarcaNoMonstro -> l.luz(peca.x, peca.y - 10f, 36f, cs[3], 0.7f, 0.25f)
            else -> Unit
        }
    }

    private companion object {
        const val ACH = 0.7f
        const val GRAU = (PI / 180.0).toFloat()

        /** A altura do que voa rente, acima do chão. */
        const val ALTO = 9f

        val NEGRO = Cor.rgb(0x100C18)
        val OBSIDIANA = Cor.rgb(0x1E1829)
        val OBSIDIANA_CLARA = Cor.rgb(0x3A3048)
        val BRILHO_DA_OBSIDIANA = Cor.rgb(0x8A7CA0)

        /** Onde nascem as plantas do jardim, em partes do raio, de trás para a frente. */
        val LUGARES = listOf(-0.15f to -0.78f, 0.62f to -0.5f, -0.78f to -0.2f, 0.86f to 0.16f, -0.5f to 0.55f, 0.34f to 0.74f)

        /** Os cristais do punhal cravado: a inclinação, a altura e o quanto o pé desce. */
        val ESTILHACOS = listOf(floatArrayOf(-16f, 20f, -3f), floatArrayOf(17f, 22f, -3f), floatArrayOf(-9f, 30f, 0f), floatArrayOf(10f, 28f, 0f), floatArrayOf(1f, 38f, 2f))
    }
}
