package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.tomDasCinco
import io.github.filipe00x.rpg.combate.Elemento
import io.github.filipe00x.rpg.combate.Ult
import io.github.filipe00x.rpg.gfx.Ampliacao
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A abertura de uma ult: uma faixa inclinada corta a tela, com o herói gigante, a arma dele acesa, o fundo do elemento
 * correndo para trás e o nome do golpe em letras grandes. Fica na camada da interface, nítida, enquanto a luta espera a
 * carga. Quem mira faz a faixa sair na hora, para ver o chão.
 */
internal class AberturaDaUlt(private val aparencia: Aparencia, private val equipamento: Equipamento, private val ult: Ult, private val cores: IntArray) {
    /** O herói três vezes maior, com a luz da ult nas beiras. Olha para a esquerda. */
    private val heroi: Sprite by lazy { comLuz(Ampliacao.tresVezes(Heroi.grande(aparencia, equipamento))) }

    private val antes = ult.nome.substringBeforeLast(' ', "").uppercase()
    private val palavra = ult.nome.substringAfterLast(' ').uppercase()

    /** Quando a mira tirou a faixa do caminho (na conta de [desenhar]); negativo, ainda não. */
    private var saiuEm = -1f

    /** Se a faixa está na tela [t] segundos depois do começo da carga. */
    fun naTela(t: Float): Boolean = t >= 0f && t < fim()

    private fun fim() = if (saiuEm >= 0f) min(DURA, saiuEm + SAI) else DURA

    /** Uma carga nova começou. */
    fun comecar() {
        saiuEm = -1f
    }

    fun sair(t: Float) {
        if (saiuEm < 0f && t < DURA - SAI) saiuEm = max(0f, t)
    }

    /** A faixa no instante [t] da carga; [esquerda], com o herói olhando para lá. [base] é até onde a luta aparece. */
    fun desenhar(p: Pincel, ap: Aparelho, t: Float, esquerda: Boolean, base: Int) {
        if (!naTela(t)) return
        val w = ap.largura
        val abre = Cinema.suave(Cinema.fase(t, 0f, ENTRA))
        val fecha = Cinema.acelera(Cinema.fase(t, fim() - SAI, fim()))
        val meia = (if (ap.redondo) ap.altura * 20 / 100 else 46) * abre * (1f - fecha)
        val cy = if (ap.redondo) ap.altura * 42f / 100f else ap.margemTopo + (base - ap.margemTopo) * 0.44f
        val f = Faixa(w, cy, if (esquerda) TOMBO else -TOMBO, max(0.6f, meia))
        val lado = if (esquerda) -1f else 1f

        fundo(p, f, t, lado)
        val hx = w / 2f - lado * w * (if (ap.redondo) 0.02f else 0.17f)
        val entra = (1f - Cinema.suave(Cinema.fase(t, 0.02f, 0.2f))) * -70f + t * 9f
        if (meia > 3f) {
            enfeite(p, f, t, lado, hx, frente = false)
            beira(p, f, abre, emCima = true)
            oHeroi(p, f, hx + lado * entra, meia, esquerda, t)
            enfeite(p, f, t, lado, hx, frente = true)
        } else {
            beira(p, f, abre, emCima = true)
        }
        beira(p, f, abre, emCima = false)
        if (fecha <= 0.2f) nome(p, ap, f, t, esquerda)
        // A luz que abre a faixa e a que fecha.
        val clarao = max(1f - t / 0.09f, Cinema.fase(t, fim() - 0.05f, fim()) * 0.8f)
        if (clarao > 0f) for (x in 0 until w) {
            val alto = (meia + 2f) * 1f
            p.linhaV(x, (f.y(x) - alto).roundToInt(), (2f * alto).roundToInt() + 1, Cor.comAlfa(Paleta.BRANCO, (230 * clarao).toInt().coerceAtMost(255)))
        }
    }

    /** O lugar da faixa: a linha do meio, inclinada, e a metade da altura. */
    private class Faixa(val w: Int, private val cy: Float, val tombo: Float, val meia: Float) {
        fun y(x: Int): Float = cy + (x - w / 2) * tombo
        fun y(x: Float): Float = cy + (x - w / 2) * tombo
    }

    // ---- O fundo -------------------------------------------------------------------------------------------

    /** Os riscos de velocidade, nas cinco cores da ult, com a luz atrás do herói. */
    private fun fundo(p: Pincel, f: Faixa, t: Float, lado: Float) {
        val meia = f.meia
        val luzX = f.w / 2f - lado * f.w * 0.12f
        val linhas = (2 * meia).toInt() + 2
        for (r in 0..linhas) {
            val v = r - meia
            if (abs(v) > meia) continue
            val n = v / meia
            // Cada risco tem 2 px de altura, a sua pressa e o seu comprimento.
            val id = r / 2
            val corre = 190f + 330f * Cinema.sorte(id, 71)
            val longo = 50f + 110f * Cinema.sorte(id, 72)
            val fase = Cinema.sorte(id, 73) * 9f
            val forte = Cinema.sorte(id, 74).let { it * it } * 0.55f
            val base = (if (ult.elemento == Elemento.FISICO) 0.06f else 0.16f) + 0.26f * (1f - n * n)
            for (x in 0 until f.w) {
                val y = (f.y(x) + v).roundToInt()
                val s = (x * lado + t * corre) / longo + fase
                val risco = 1f - (s - floor(s))
                val dx = x - luzX
                val dy = v * 1.3f
                val luz = max(0f, 1f - sqrt(dx * dx + dy * dy) / (f.w * 0.42f))
                p.ponto(x, y, tomDasCinco(cores, base + forte * risco * risco + ((luz * 4f).toInt() / 4f) * 0.34f))
            }
        }
    }

    /** Uma beira da faixa, clara, com um fio solto do lado de fora: a de cima passa atrás do herói; a de baixo, na frente. */
    private fun beira(p: Pincel, f: Faixa, abre: Float, emCima: Boolean) {
        val fora = if (emCima) -1 else 1
        for (x in 0 until f.w) {
            val y = (f.y(x) + fora * f.meia).roundToInt()
            p.ponto(x, y - fora, Cor.comAlfa(cores[0], 200))
            p.ponto(x, y, cores[4])
            p.ponto(x, y + fora, Paleta.BRANCO)
            p.ponto(x, y + 2 * fora, cores[3])
            p.ponto(x, y + 3 * fora, Cor.comAlfa(cores[0], 220))
            // O fio corre de um lado ao outro enquanto a faixa abre.
            if (x < f.w * abre) p.ponto(x, y + 6 * fora, Cor.comAlfa(cores[3], 210))
        }
    }

    // ---- O herói -------------------------------------------------------------------------------------------

    /** O herói sai por cima da beira de cima e é cortado pela de baixo; o brilho sobe pela arma. */
    private fun oHeroi(p: Pincel, f: Faixa, cx: Float, meia: Float, esquerda: Boolean, t: Float) {
        val s = heroi
        val x0 = (cx - s.largura / 2f).roundToInt()
        val topo = (f.y(cx) - min(meia, 60f) - SOBE - 2f * sin(t * 5f)).roundToInt()
        // O risco de luz que atravessa a arma e o corpo, de baixo para cima.
        val risco = Cinema.fase(t, 0.24f, 0.5f)
        for (sy in 0 until s.altura) {
            val y = topo + sy
            for (sx in 0 until s.largura) {
                val pixel = s.pixels[sy * s.largura + sx]
                if (pixel ushr 24 == 0) continue
                val x = x0 + if (esquerda) sx else s.largura - 1 - sx
                if (x < 0 || x >= f.w || y > f.y(x) + f.meia - 1f || y < f.y(x) - f.meia - SOBE - 6f) continue
                var cor = pixel
                if (risco > 0f && risco < 1f) {
                    val d = abs(sx * 0.7f + (s.altura - sy) - risco * (s.altura + s.largura * 0.7f))
                    if (d < 7f) cor = Cor.misturar(cor, Paleta.BRANCO, if (d < 3f) 0.85f else 0.4f)
                }
                p.ponto(x, y, cor)
            }
        }
    }

    /** A luz da ult nas beiras da frente e de cima, a sombra na cor dela nas costas, e o contorno aceso por fora. */
    private fun comLuz(s: Sprite): Sprite {
        val m = 3
        val w = s.largura + 2 * m
        val h = s.altura + 2 * m
        fun em(x: Int, y: Int): Int = if (x < m || y < m || x >= m + s.largura || y >= m + s.altura) 0 else s.pixels[(y - m) * s.largura + x - m]
        fun cheio(x: Int, y: Int) = em(x, y) ushr 24 != 0
        val saida = IntArray(w * h)
        for (y in 0 until h) for (x in 0 until w) {
            val c = em(x, y)
            val i = y * w + x
            if (c ushr 24 == 0) {
                var perto = 9
                for (dy in -2..2) for (dx in -2..2) if (cheio(x + dx, y + dy)) perto = min(perto, max(abs(dx), abs(dy)))
                if (perto == 1) saida[i] = cores[4] else if (perto == 2) saida[i] = Cor.comAlfa(cores[3], 200)
                continue
            }
            saida[i] = when {
                !cheio(x - 5, y) || !cheio(x - 3, y - 4) -> Cor.misturar(c, cores[4], 0.42f)
                !cheio(x + 6, y) || !cheio(x + 4, y + 4) -> Cor.misturar(c, cores[1], 0.4f)
                else -> c
            }
        }
        return Sprite(w, h, saida)
    }

    // ---- O nome --------------------------------------------------------------------------------------------

    /** O nome do golpe por cima da beira de baixo, tombado com a faixa: as palavras miúdas e, maior, a última. */
    private fun nome(p: Pincel, ap: Aparelho, f: Faixa, t: Float, esquerda: Boolean) {
        val desde = t - 0.1f
        if (desde < 0f) return
        val largura = if (ap.redondo) 2 * ap.meiaLarguraNaFaixa((f.y(f.w / 2) + f.meia).toInt(), (f.y(f.w / 2) + f.meia).toInt() + 12) - 14 else ap.largura - 20
        val corte = Cinema.corteQueCabe(palavra, largura, if (ap.redondo) 2 else 3)
        val alto = Cinema.alturaDoLetreiro(corte.fator)
        val fonte = Fontes.normal
        val img = Imagem(f.w, alto + 34)
        val q = Pincel(img)
        val meiaPalavra = Cinema.larguraDoLetreiro(palavra, corte) / 2
        val meiaDeAntes = Cinema.larguraEspacada(antes, fonte, 1) / 2 + 2
        val cx = when {
            ap.redondo -> f.w / 2
            esquerda -> 10 + max(meiaPalavra, meiaDeAntes)
            else -> f.w - 10 - max(meiaPalavra, meiaDeAntes)
        }
        val yPalavra = 20
        Cinema.letreiroQueCai(q, palavra, cx, yPalavra, corte, cores, desde - 0.05f, brilho = Cinema.fase(t, 0.42f, 0.66f), passo = 0.018f, alto = 18f)
        if (antes.isNotEmpty()) {
            val k = Cinema.suave(Cinema.fase(desde, 0f, 0.14f))
            val x = cx + ((1f - k) * 40f * (if (esquerda) -1 else 1)).roundToInt()
            val y = yPalavra - 12 - fonte.topoMaiuscula
            for ((dx, dy) in CONTORNO) Cinema.espacadoNoCentro(q, antes, x + dx, y + dy, Cor.comAlfa(Cor.misturar(cores[0], Paleta.PRETO, 0.5f), (255 * k).toInt()), fonte, 1)
            Cinema.espacadoNoCentro(q, antes, x, y, Cor.comAlfa(cores[4], (255 * k).toInt()), fonte, 1)
        }
        val y0 = f.meia - alto / 2f - yPalavra
        for (x in 0 until img.largura) {
            val yy = (f.y(x) + y0).roundToInt()
            for (y in 0 until img.altura) {
                val c = img.pixels[y * img.largura + x]
                if (c ushr 24 != 0) p.ponto(x, yy + y, c)
            }
        }
    }

    // ---- O enfeite de cada elemento ------------------------------------------------------------------------

    /** O que corre na faixa, pelo elemento: atrás do herói e, em menor número, na [frente] dele. */
    private fun enfeite(p: Pincel, f: Faixa, t: Float, lado: Float, hx: Float, frente: Boolean) {
        when (ult.elemento) {
            Elemento.FISICO -> if (frente) faiscas(p, f, t, lado) else talhos(p, f, t, lado, 2)
            Elemento.FOGO -> {
                linguas(p, f, t, if (frente) 0.5f else 1f, trevas = false)
                if (frente) particulas(p, f, t, lado, 16, sobe = 46f) { x, y, i -> p.retangulo(x, y, 1 + i % 2, 1 + i % 2, cores[3 + i % 2]) }
            }
            Elemento.TREVAS -> {
                linguas(p, f, t, if (frente) 0.45f else 1.1f, trevas = true)
                if (frente) particulas(p, f, t, lado, 9, sobe = 24f) { x, y, i -> p.circuloCheio(x, y, 1 + i % 2, cores[i % 2]).also { p.ponto(x, y - 1, cores[3]) } }
            }
            Elemento.GELO -> {
                if (!frente) cristais(p, f, t)
                particulas(p, f, t, lado, if (frente) 9 else 14, sobe = -14f) { x, y, i -> floco(p, x, y, i) }
            }
            Elemento.RAIO -> if (!frente || (t * 15f).toInt() % 3 == 0) raios(p, f, t, if (frente) 1 else 2)
            Elemento.LUZ -> {
                if (!frente) fachos(p, f, t, hx, 14)
                particulas(p, f, t, lado, if (frente) 6 else 8, sobe = 20f) { x, y, i -> Cinema.estrela(p, x, y, 1 + i % 3, cores[4]) }
            }
            Elemento.NATUREZA -> particulas(p, f, t, lado, if (frente) 9 else 20, sobe = -10f, balanca = 6f) { x, y, i -> folha(p, x, y, i + (t * 9f).toInt()) }
            Elemento.AGUA -> {
                ondas(p, f, t, lado, if (frente) 1 else 0)
                particulas(p, f, t, lado, if (frente) 8 else 12, sobe = 12f) { x, y, i -> gota(p, x, y, i) }
            }
            Elemento.LUA -> if (!frente) {
                lua(p, f, hx - lado * 34f, t)
                particulas(p, f, t * 0.35f, lado, 14, sobe = 0f) { x, y, i -> if ((i + (t * 8f).toInt()) % 4 != 0) Cinema.estrela(p, x, y, 1 + i % 2, cores[4]) }
            } else {
                particulas(p, f, t, lado, 6, sobe = 8f) { x, y, i -> Cinema.estrela(p, x, y, 1 + i % 2, cores[4]) }
            }
            Elemento.SANGUE -> if (!frente) talhos(p, f, t, lado, 3) else particulas(p, f, t, lado, 10, sobe = -20f) { x, y, i -> gota(p, x, y, i) }
            Elemento.AREIA -> {
                ondas(p, f, t * 0.5f, lado, if (frente) 1 else 0)
                particulas(p, f, t, lado, if (frente) 26 else 40, sobe = 6f) { x, y, i -> p.linhaH(x, y, 2 + i % 4, cores[3 + i % 2]) }
            }
            Elemento.VENENO -> {
                ondas(p, f, t * 0.4f, lado, if (frente) 1 else 0)
                particulas(p, f, t * 0.5f, lado, if (frente) 7 else 12, sobe = 34f) { x, y, i -> bolha(p, x, y, 1 + i % 4) }
            }
        }
    }

    /**
     * As partículas que correm na faixa contra o herói: cada uma dá a volta sem parar, na sua altura e na sua pressa.
     * [sobe] em px/s; [balanca], o quanto ela ondula.
     */
    private inline fun particulas(p: Pincel, f: Faixa, t: Float, lado: Float, quantas: Int, sobe: Float, balanca: Float = 0f, faz: (Int, Int, Int) -> Unit) {
        val largo = f.w + 24f
        for (i in 0 until quantas) {
            val corre = 150f + 260f * Cinema.sorte(i, quantas + 3)
            val x = (Cinema.sorte(i, quantas + 5) * largo - lado * t * corre).mod(largo) - 12f
            val alto = 2f * f.meia
            val v = (Cinema.sorte(i, quantas + 7) * alto - t * sobe + sin(t * 11f + i * 2f) * balanca).mod(alto) - f.meia
            if (abs(v) > f.meia - 3f) continue
            faz(x.roundToInt(), (f.y(x) + v).roundToInt(), i)
        }
    }

    /** As línguas de fogo que lambem a beira de baixo (e, mais curtas, a de cima); as das [trevas] são escuras com a beira acesa. */
    private fun linguas(p: Pincel, f: Faixa, t: Float, forca: Float, trevas: Boolean) {
        for (x in 0 until f.w) for (cima in 0..1) {
            val s = if (cima == 0) 1f else -1f
            val onda = 0.5f + 0.24f * sin(x * 0.17f + t * 13f) + 0.18f * sin(x * 0.31f - t * 19f) + 0.14f * sin(x * 0.071f + t * 7f + cima)
            val alto = f.meia * (if (cima == 0) 0.95f else 0.42f) * forca * onda.coerceIn(0f, 1f)
            val pe = f.y(x) + s * f.meia
            var d = 0
            while (d < alto) {
                val q = d / alto
                val cor = if (trevas) (if (q > 0.86f) cores[3] else if (q > 0.7f) cores[2] else Cor.misturar(cores[0], Paleta.PRETO, 0.4f)) else if (q < 0.34f) cores[4] else if (q < 0.66f) cores[3] else cores[2]
                p.ponto(x, (pe - s * d).roundToInt(), if (trevas) Cor.comAlfa(cor, 235) else cor)
                d++
            }
        }
    }

    /** Os cristais que crescem das duas beiras para dentro. */
    private fun cristais(p: Pincel, f: Faixa, t: Float) {
        for (i in 0 until 16) {
            val x = f.w * (i + Cinema.sorte(i, 91)) / 16f
            val s = if (i % 3 == 0) -1f else 1f
            val k = Cinema.suave(Cinema.fase(t, 0.05f + 0.1f * Cinema.sorte(i, 92), 0.3f + 0.1f * Cinema.sorte(i, 92)))
            val alto = f.meia * (0.5f + 0.75f * Cinema.sorte(i, 93)) * k
            val meia = 3f + 5f * Cinema.sorte(i, 94)
            val tomba = (Cinema.sorte(i, 95) - 0.5f) * 16f
            var d = 0
            while (d < alto) {
                val q = d / alto
                val m = meia * (1f - q) * (if (q < 0.7f) 1f else 1f)
                val cx = x + tomba * q
                val y = (f.y(cx) + s * (f.meia - d)).roundToInt()
                for (xx in (cx - m).roundToInt()..(cx + m).roundToInt()) {
                    p.ponto(xx, y, if (xx - cx < -m * 0.55f) cores[4] else if (xx < cx + m * 0.1f) cores[3] else cores[2])
                }
                d++
            }
        }
    }

    private fun floco(p: Pincel, x: Int, y: Int, i: Int) {
        p.ponto(x, y, Paleta.BRANCO)
        if (i % 2 == 0) for ((dx, dy) in CRUZ) p.ponto(x + dx, y + dy, cores[4])
    }

    /** Os raios que atravessam a faixa, com galhos; o desenho troca 15 vezes por segundo. */
    private fun raios(p: Pincel, f: Faixa, t: Float, quantos: Int) {
        val quadro = (t * 15f).toInt()
        for (r in 0 until quantos) {
            val semente = quadro * 7 + r * 31
            var x = -4f
            var v = (Cinema.sorte(semente, 1) - 0.5f) * f.meia * 1.2f
            var n = 0
            while (x < f.w + 4f) {
                val nx = x + 9f + 12f * Cinema.sorte(semente + n, 2)
                val nv = (v + (Cinema.sorte(semente + n, 3) - 0.5f) * f.meia * 0.9f).coerceIn(-f.meia * 0.85f, f.meia * 0.85f)
                grosso(p, x, f.y(x) + v, nx, f.y(nx) + nv, 2.4f, cores[3])
                grosso(p, x, f.y(x) + v, nx, f.y(nx) + nv, 0.8f, Paleta.BRANCO)
                if (Cinema.sorte(semente + n, 4) > 0.55f) {
                    val gx = nx + 12f
                    val gv = (nv + (if (n % 2 == 0) 1 else -1) * f.meia * 0.45f).coerceIn(-f.meia * 0.9f, f.meia * 0.9f)
                    grosso(p, nx, f.y(nx) + nv, gx, f.y(gx) + gv, 1f, cores[4])
                }
                x = nx
                v = nv
                n++
            }
        }
    }

    /** Os fachos de luz que saem de trás do herói e giram devagar. */
    private fun fachos(p: Pincel, f: Faixa, t: Float, hx: Float, quantos: Int) {
        val claro = Cor.comAlfa(cores[4], 120)
        for (x in 0 until f.w) {
            val dx = x - hx
            for (v in -f.meia.toInt()..f.meia.toInt()) {
                val a = kotlin.math.atan2(v.toFloat(), dx) / Cinema.VOLTA * quantos + t * 0.9f
                if (a - floor(a) < 0.34f && dx * dx + v * v > 190f) p.ponto(x, (f.y(x) + v).roundToInt(), claro)
            }
        }
    }

    private fun folha(p: Pincel, x: Int, y: Int, i: Int) {
        val c = cores[2 + i % 3]
        when (i % 4) {
            0 -> { p.linhaH(x - 2, y, 5, c); p.linhaH(x - 1, y - 1, 3, cores[4]) }
            1 -> for (d in -2..2) { p.ponto(x + d, y - d, c); p.ponto(x + d, y - d + 1, cores[3]) }
            2 -> { p.linhaV(x, y - 2, 5, c); p.linhaV(x + 1, y - 1, 3, cores[4]) }
            else -> for (d in -2..2) { p.ponto(x + d, y + d, c); p.ponto(x + d, y + d - 1, cores[3]) }
        }
    }

    private fun gota(p: Pincel, x: Int, y: Int, i: Int) {
        p.linhaV(x, y - 1 - i % 2, 2 + i % 2, cores[4])
        p.linhaH(x - 1, y + 1, 3, cores[3])
    }

    private fun bolha(p: Pincel, x: Int, y: Int, r: Int) {
        p.circuloCheio(x, y, r, cores[3])
        if (r > 1) p.circuloCheio(x, y, r - 1, cores[2])
        p.ponto(x - r / 2, y - r / 2, cores[4])
    }

    /** As ondas (de água, de areia, de veneno) que correm na beira de baixo, com a crista clara. */
    private fun ondas(p: Pincel, f: Faixa, t: Float, lado: Float, camada: Int) {
        val quantas = if (camada == 0) 2 else 1
        for (c in 0 until quantas) {
            val alto = f.meia * (if (camada == 1) 0.34f else 0.95f - 0.35f * c)
            val passo = 0.055f + 0.02f * c + 0.03f * camada
            for (x in 0 until f.w) {
                val a = x * passo + lado * t * (7f + 4f * c + 5f * camada) + c * 2f
                val h = (alto + sin(a) * 6f + abs(sin(a * 0.5f)) * 7f).roundToInt()
                val pe = (f.y(x) + f.meia).roundToInt()
                p.linhaV(x, pe - h, h, if (camada == 1) cores[2] else cores[1 + c])
                p.ponto(x, pe - h, cores[4])
                p.ponto(x, pe - h + 1, cores[4])
                p.ponto(x, pe - h + 2, cores[3])
                if (sin(a * 2.3f) > 0.6f) p.ponto(x, pe - h + 5, cores[3])
            }
        }
    }

    /** A lua cheia atrás do herói, com as crateras e o halo. */
    private fun lua(p: Pincel, f: Faixa, cx: Float, t: Float) {
        val r = 34f * Cinema.suave(Cinema.fase(t, 0f, 0.3f))
        if (r < 2f) return
        val cy = f.y(cx) - 6f
        for (yy in (cy - r - 7f).toInt()..(cy + r + 7f).toInt()) for (xx in (cx - r - 7f).toInt()..(cx + r + 7f).toInt()) {
            if (xx < 0 || xx >= f.w || abs(yy - f.y(xx)) > f.meia) continue
            val dx = xx + 0.5f - cx
            val dy = yy + 0.5f - cy
            val d = sqrt(dx * dx + dy * dy)
            if (d > r + 6f) continue
            if (d > r) {
                p.ponto(xx, yy, Cor.comAlfa(cores[3], if (d > r + 3f) 60 else 120))
                continue
            }
            var v = 0.92f - 0.3f * ((dx + dy) / (2f * r) + 0.3f).coerceIn(0f, 1f)
            for ((kx, ky, kr) in CRATERAS) {
                val ex = dx / r - kx
                val ey = dy / r - ky
                val e = sqrt(ex * ex + ey * ey)
                if (e < kr) v -= 0.16f else if (e < kr + 0.05f && ex + ey > 0f) v += 0.1f
            }
            p.ponto(xx, yy, tomDasCinco(cores, v))
        }
    }

    /** Os talhos gigantes que atravessam a faixa atrás do herói: crescentes finos, um depois do outro. */
    private fun talhos(p: Pincel, f: Faixa, t: Float, lado: Float, quantos: Int) {
        for (i in 0 until quantos) {
            val k = Cinema.suave(Cinema.fase(t, 0.1f + i * 0.07f, 0.24f + i * 0.07f))
            if (k <= 0f) continue
            val meio = f.w * (0.5f + lado * (0.02f + 0.17f * i))
            // Linha a linha, para o talho não ter falhas: a cada altura, o meio dele e a grossura.
            for (v in -f.meia.toInt()..f.meia.toInt()) {
                val q = v / (2.3f * f.meia) + 0.5f
                if (q > k) break
                val curva = sin(q * PI.toFloat())
                val x = meio + lado * (q - 0.5f) * 70f + lado * 14f * curva
                val y = (f.y(x) + v).roundToInt()
                val g = 6.5f * curva
                p.linhaH((x - g).roundToInt(), y, (2 * g).roundToInt() + 1, cores[3])
                p.linhaH((x - g * 0.45f).roundToInt(), y, (0.9f * g).roundToInt() + 1, Paleta.BRANCO)
            }
        }
    }

    /** As faíscas de aço que riscam a faixa. */
    private fun faiscas(p: Pincel, f: Faixa, t: Float, lado: Float) = particulas(p, f, t, lado, 12, sobe = 18f) { x, y, i ->
        val longo = 4 + i % 5
        p.linhaH(if (lado > 0f) x else x - longo, y, longo, cores[3])
        p.ponto(x, y, Paleta.BRANCO)
    }

    private fun grosso(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, g: Float, cor: Int) {
        val dx = x1 - x0
        val dy = y1 - y0
        val n = max(1, max(abs(dx), abs(dy)).roundToInt())
        val r = g.roundToInt()
        for (i in 0..n) {
            val x = (x0 + dx * i / n).roundToInt()
            val y = (y0 + dy * i / n).roundToInt()
            if (abs(dx) > abs(dy)) p.linhaV(x, y - r / 2, max(1, r), cor) else p.linhaH(x - r / 2, y, max(1, r), cor)
        }
    }

    companion object {
        /** Quanto a faixa fica na tela, contando a entrada e a saída. */
        const val DURA = 0.86f
        private const val ENTRA = 0.12f
        private const val SAI = 0.13f

        /** A inclinação da faixa e o quanto o herói passa da beira de cima. */
        private const val TOMBO = 0.11f
        private const val SOBE = 15f

        private val CONTORNO = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, 1 to 1, -1 to 1)
        private val CRUZ = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        private val CRATERAS = listOf(Triple(-0.35f, -0.25f, 0.2f), Triple(0.25f, 0.3f, 0.26f), Triple(0.1f, -0.5f, 0.12f), Triple(-0.45f, 0.35f, 0.13f), Triple(0.55f, -0.15f, 0.12f))
    }
}
