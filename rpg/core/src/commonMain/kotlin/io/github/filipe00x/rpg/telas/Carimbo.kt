package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.contornar
import io.github.filipe00x.rpg.combate.Paridade
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.telas.Cinema.acelera
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O carimbo de uma missão: a fita se abre embaixo do herói e o lacre de cera bate nela. Vermelho, a missão foi aceita;
 * dourado, foi cumprida, e os prêmios pulam para fora, um de cada vez. O jogo não para por causa dele.
 */
class Carimbo(private val cumprida: Boolean, private val nome: String, private val ouro: Int = 0, private val pocoes: Int = 0) {
    fun desenhar(p: Pincel, ap: Aparelho, t: Float) {
        if (t >= DURACAO) return
        val zoom = if (ap.redondo) 1 else 2
        val cx = ap.centroX
        val cy = meio(ap)
        val linhas = linhasDoNome(ap)
        val embaixo = 11 + (linhas.size - 1) * 10
        val sai = acelera(fase(t, DURACAO - 0.3f, DURACAO))
        val abre = suave(fase(t, 0f, 0.22f)) * (1f - sai)
        val alfa = ((1f - sai) * 255).toInt()
        val (tx, ty) = Cinema.tranco(t, BATE, 0.3f, 2.4f * zoom)
        p.deslocado(tx, ty) {
            fita(p, ap, cx, cy, embaixo, abre)
            if (abre > 0.6f) {
                val titulo = if (cumprida) "MISSÃO CUMPRIDA" else "MISSÃO ACEITA"
                Cinema.espacadoNoCentro(p, titulo, cx, cy - 9, Cor.comAlfa(if (cumprida) OURO[3] else CERA[4], alfa), Fontes.mini, 1)
                for ((i, l) in linhas.withIndex()) p.textoCentro(l, cx, cy - 2 + i * 10, Cor.comAlfa(Paleta.BRANCO, alfa), Fontes.normal)
            }
        }
        // O lacre morde a beira de cima da fita, e os prêmios saltam dele para os lados.
        val yLacre = cy - 11 - 9 * zoom
        if (cumprida) premios(p, cx, yLacre, 13 * zoom, t, alfa)
        lacre(p, cx, yLacre, zoom, t, sai)
    }

    /** O meio da fita: embaixo do herói, em cima dos botões do pé da tela. */
    private fun meio(ap: Aparelho) = if (ap.redondo) ap.altura * 73 / 100 else ap.altura * 66 / 100

    private fun linhasDoNome(ap: Aparelho): List<String> {
        val f = Fontes.normal
        val cy = meio(ap)
        val uma = 2 * ap.meiaLarguraNaFaixa(cy - 12, cy + 10) - 10
        if (f.largura(nome) <= uma) return listOf(nome)
        return f.quebrar(nome, 2 * ap.meiaLarguraNaFaixa(cy - 12, cy + 20) - 10)
    }

    private fun fita(p: Pincel, ap: Aparelho, cx: Int, cy: Int, embaixo: Int, abre: Float) {
        val meia = (abre * (ap.largura / 2 + 4)).toInt()
        if (meia <= 0) return
        val cores = if (cumprida) OURO else CERA
        for (dy in -13..embaixo) {
            val borda = dy == -13 || dy == embaixo
            val fio = dy == -11 || dy == embaixo - 2
            p.linhaH(cx - meia, cy + dy, 2 * meia, if (borda) cores[2] else if (fio) Cor.comAlfa(cores[3], 120) else Cor.comAlfa(FITA, 232))
        }
    }

    /** O lacre cai grande, bate com um anel de poeira e fica. */
    private fun lacre(p: Pincel, cx: Int, cy: Int, zoom: Int, t: Float, sai: Float) {
        val k = fase(t, BATE - 0.14f, BATE)
        if (k <= 0f || sai >= 1f) return
        val cera = if (cumprida) LACRE_DOURADO else LACRE_VERMELHO
        val cores = if (cumprida) OURO else CERA
        val passou = t - BATE
        if (k < 1f) {
            Cinema.girado(p, cera, cx.toFloat(), cy.toFloat(), (1f - k) * 0.9f, (3.2f - 2.2f * acelera(k)) * zoom) { Cor.comAlfa(it, (Cor.alfa(it) * (0.4f + 0.6f * k)).toInt()) }
            return
        }
        Cinema.onda(p, passou, 0f, 0.4f, cx, cy, 26f * zoom, 1f, 2.5f * zoom, cores[4])
        Cinema.faiscas(p, passou, cx, cy, 14 * zoom, 24f * zoom, cores, semente = nome.length, peso = 60f)
        val s = (1f + 0.22f * (1f - fase(passou, 0f, 0.12f)) - 0.9f * sai) * zoom
        Cinema.girado(p, cera, cx.toFloat(), cy.toFloat(), -0.12f, s)
        // O brilho que passa na cera.
        val b = passou - 0.35f
        if (b in 0f..0.35f) Cinema.estrela(p, cx - 4 * zoom, cy - 4 * zoom, (5 * sin(b / 0.35f * Cinema.VOLTA / 2f)).toInt() * zoom, cores[4])
    }

    /** O ouro salta para a esquerda do lacre e as poções para a direita, a [longe] pixels do meio dele. */
    private fun premios(p: Pincel, cx: Int, y: Int, longe: Int, t: Float, alfa: Int) {
        val f = Fontes.normal
        fun premio(icone: Sprite, texto: String, lado: Int, espera: Float, cor: Int) {
            val k = fase(t, BATE + espera, BATE + espera + 0.35f)
            if (k <= 0f) return
            val largura = icone.largura + 3 + f.largura(texto)
            val anda = (longe * Cinema.mola(k)).roundToInt()
            val x = if (lado < 0) cx - anda - largura else cx + anda
            val sobe = y - 5 - (10f * sin(k * Cinema.VOLTA / 2f)).roundToInt()
            p.retangulo(x - 3, sobe - 1, largura + 6, 13, Cor.comAlfa(FITA, alfa * 175 / 255))
            p.sprite(icone, x, sobe + 5 - icone.altura / 2)
            p.texto(texto, x + icone.largura + 3, sobe, Cor.comAlfa(cor, alfa), f, Paleta.PRETO)
        }
        if (ouro > 0) premio(Interface.MOEDA, "+" + Paridade.milhar(ouro), -1, 0.12f, Paleta.DESTAQUE)
        if (pocoes > 0) premio(Interface.POCAO, "+$pocoes", 1, 0.26f, Paleta.TEXTO)
    }

    /** O nome que não cabe em duas linhas na fita, para os testes. */
    fun problemas(ap: Aparelho): List<String> {
        val cy = meio(ap)
        val linhas = linhasDoNome(ap)
        val largura = 2 * ap.meiaLarguraNaFaixa(cy - 12, cy + if (linhas.size > 1) 20 else 10)
        return buildList {
            if (linhas.size > 2) add("\"$nome\" ocupa ${linhas.size} linhas na fita")
            for (l in linhas) if (Fontes.normal.largura(l) > largura) add("\"$l\" sai da tela")
        }
    }

    companion object {
        const val DURACAO = 2.6f

        /** A hora em que o lacre bate. */
        private const val BATE = 0.34f

        private fun tons(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }
        private val CERA = tons(0x2A0608, 0x6A1014, 0xB02024, 0xE8504A, 0xFFC0A8)
        private val OURO = tons(0x2E1A08, 0x7A4A10, 0xC88A1C, 0xFFD050, 0xFFF6CC)
        private val FITA = Cor.rgb(0x10101E)

        /** O lacre: um pingo de cera com a beira torta e o desenho em relevo ([marca] devolve a altura em cada ponto). */
        private fun lacre(cores: IntArray, marca: (Float, Float) -> Boolean): Sprite {
            val n = 21
            val img = Imagem(n, n)
            val c = n / 2f
            for (y in 1 until n - 1) for (x in 1 until n - 1) {
                val dx = x + 0.5f - c
                val dy = y + 0.5f - c
                val a = atan2(dy, dx)
                val r = 8.6f + 0.55f * sin(a * 5f + 1f) + 0.45f * sin(a * 8f) + 0.3f * cos(a * 3f)
                val d = sqrt(dx * dx + dy * dy)
                if (d > r) continue
                // A beira alta e o prato fundo no meio, com a luz de cima, à esquerda.
                val inclina = if (d > 6.4f) (d - 7.4f) * 0.4f else if (d > 5.4f) -0.5f else 0f
                val luz = (-dx - dy) / (d + 0.1f)
                var v = 0.52f + luz * inclina * 0.55f
                if (d < 5.4f) v = if (marca(dx, dy)) 0.9f else if (marca(dx - 1f, dy - 1f)) 0.18f else 0.44f
                img[x, y] = Cinema.tom(cores, v, x + 1, y)
            }
            contornar(img, cores[0])
            return Sprite.de(img)
        }

        /** O sol da Aurora: o herói deu a palavra. */
        private val LACRE_VERMELHO: Sprite by lazy {
            lacre(CERA) { x, y ->
                val d = sqrt(x * x + y * y)
                val a = atan2(y, x)
                d < 2f || (d < 4.6f && cos(a * 8f) > 0.45f && d > 2.7f)
            }
        }

        /** O visto: palavra cumprida. */
        private val LACRE_DOURADO: Sprite by lazy {
            lacre(OURO) { x, y -> (x in -3.6f..-0.8f && y - x in 1.8f..4.2f) || (x in -1.2f..4.2f && x + y in 0f..2.4f) }
        }
    }
}
