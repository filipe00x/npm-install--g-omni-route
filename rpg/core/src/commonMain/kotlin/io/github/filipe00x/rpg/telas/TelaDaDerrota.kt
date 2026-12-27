package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Paridade
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.limiar
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.sorte
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O herói caiu: ele despenca devagar por um poço escuro, com a capa para cima e uma réstia de luz ficando longe.
 * Vaga-lumes dourados se juntam em volta dele. Quem fica olhando percebe que, por um instante, eles desenham um olho,
 * e que o herói está no meio dele: é a Deusa, que não perde o investimento dela de vista.
 *
 * Se a queda custou ouro (a [perda]), as moedas escapam do herói e sobem com o vento.
 */
class TelaDaDerrota(private val ap: Aparelho, heroi: Sprite, private val perda: Int = 0) : CenaDeMenu {
    private val w = ap.largura
    private val h = ap.altura
    private val redondo = ap.redondo
    private val cx = ap.centroX
    private val zoom = if (redondo) 1 else 2

    override val pronta: Float get() = 1.5f

    private val corte = if (redondo) Cinema.Corte(2, 0) else Cinema.corteQueCabe(TITULO, w - 28, 4)
    private val letrasY = if (redondo) maxOf(h * 12 / 100, h - ap.ultimaLinhaComMeiaLargura(Cinema.larguraDoLetreiro(TITULO, corte) / 2)) else ap.margemTopo + 30
    private val placaY = if (redondo) h * 57 / 100 else 0

    /** O meio do corpo que cai. */
    private val cy = if (redondo) (letrasY + 14 + placaY) / 2 + 1 else letrasY + Cinema.alturaDoLetreiro(corte.fator) + 74

    private val figura = HeroiEmCena(heroi)
    private val escuro = figura.contraLuz(Cor.rgb(0x9FB6E8), Cor.rgb(0x0A0E22), 0.45f)
    private val quadro = Imagem(Heroi.LARGURA + 14, Heroi.ALTURA + 10)

    override fun desenhar(p: Pincel, lista: TelaLista, t: Float) {
        poco(p, t)
        val chega = suave(fase(t, 0.15f, 1.3f))
        riscos(p, t, atras = true)
        vagalumes(p, t, atras = true)
        heroi(p, t, chega)
        moedas(p, t)
        vagalumes(p, t, atras = false)
        riscos(p, t, atras = false)
        titulo(p, t)
        opcoes(p, lista, t)
        // Do golpe que derrubou: um clarão vermelho que se apaga no preto.
        Cinema.camada(p, w, h, SANGUE, 0.75f * (1f - fase(t, 0f, 0.35f)))
    }

    /** O poço: preto nas beiras, azul no meio e uma réstia de luz lá em cima, cada vez mais fina. */
    private fun poco(p: Pincel, t: Float) {
        val fecha = 1f - 0.45f * fase(t, 0f, 9f)
        val listras = FloatArray(w) { x -> 0.10f * sin(x * 0.35f / zoom + t * 0.6f) }
        for (y in 0 until h) {
            val v = y / (h - 1f)
            val meia = w * (0.16f + 0.34f * v) * fecha
            for (x in 0 until w) {
                val u = abs(x + 0.5f - cx) / meia
                val feixe = ((1f - u) * (1f - v * 0.85f)).coerceIn(0f, 1f)
                val valor = 0.10f + 0.12f * (1f - v) + 0.62f * feixe * feixe + listras[x] * (1f - v) * feixe
                p.alvo.pixels[y * p.alvo.largura + x] = Cinema.tom(FUNDO, valor, x, y)
            }
        }
    }

    /** Os riscos do vento que passam para cima: é por eles que se vê a queda. */
    private fun riscos(p: Pincel, t: Float, atras: Boolean) {
        val n = if (redondo) 12 else 26
        for (i in 0 until n) if ((i % 3 == 0) != atras) {
            val rapido = if (atras) 0.55f + 0.4f * sorte(i, 1) else 1.2f + 0.8f * sorte(i, 1)
            val k = (t * rapido + sorte(i, 2)).let { it - floor(it) }
            val x = (sorte(i + 50 * (t * rapido + sorte(i, 2)).toInt(), 3) * w).toInt()
            val alto = ((if (atras) 8f else 17f) * (0.6f + 0.8f * sorte(i, 4)) * zoom).toInt()
            val y = (h + alto - k * (h + 2 * alto)).toInt()
            for (dy in 0 until alto) {
                val some = 1f - abs(dy / (alto / 2f) - 1f)
                p.ponto(x, y + dy, Cor.comAlfa(VENTO, ((if (atras) 60 else 105) * some).toInt()))
            }
        }
    }

    private fun heroi(p: Pincel, t: Float, chega: Float) {
        // O corpo entra pelo alto e fica pairando no meio, com a cabeça mais baixa que os pés.
        val y = cy - (1f - chega) * h * 0.7f + sin(t * 0.9f) * 2.5f * zoom
        val angulo = -1.95f + 0.10f * sin(t * 0.7f) - (1f - chega) * 0.8f
        quadro.preencher(0)
        figura.desenhar(Pincel(quadro), HeroiEmCena.MEIO + 1, Heroi.ALTURA + 2, 1, t * 1.35f, vento = 1.25f, respira = false, desenho = escuro)
        val s = Sprite(quadro.largura, quadro.altura, quadro.pixels)
        Cinema.girado(p, s, cx.toFloat() + 2f * zoom, y, angulo, zoom.toFloat())
    }

    /** As moedas perdidas: giram, ficam para trás e somem lá em cima. */
    private fun moedas(p: Pincel, t: Float) {
        if (perda <= 0) return
        for (i in 0 until if (redondo) 9 else 14) {
            val k = (t - 0.7f - i * 0.17f) / (1.1f + 0.5f * sorte(i, 41))
            if (k <= 0f || k >= 1f) continue
            val x = cx + ((sorte(i, 42) - 0.5f) * (30f + 46f * k)) * zoom
            val y = cy - (cy + 12f) * k * k - 6f * k * zoom
            if (sin(t * 19f + i * 2f) in -0.4f..0.4f) p.linhaV(x.roundToInt(), y.roundToInt() - 3, 7, Paleta.DESTAQUE)
            else p.sprite(Interface.MOEDA, x.roundToInt() - Interface.MOEDA.largura / 2, y.roundToInt() - Interface.MOEDA.altura / 2)
        }
    }

    /** O preço da queda, em vermelho, com a moeda do lado. */
    private fun preco(p: Pincel, y: Int, k: Float) {
        val texto = "-" + Paridade.milhar((perda * k).roundToInt())
        val x = cx - (Interface.MOEDA.largura + 3 + Fontes.normal.largura(texto)) / 2
        p.sprite(Interface.MOEDA, x, y + 2)
        p.texto(texto, x + Interface.MOEDA.largura + 3, y, Paleta.VIDA_INIMIGO, Fontes.normal, Paleta.PRETO)
    }

    /**
     * Os vaga-lumes: chegam um por um, rodeiam o corpo e, de tempos em tempos, param no contorno de um olho em volta
     * dele.
     */
    private fun vagalumes(p: Pincel, t: Float, atras: Boolean) {
        val n = if (redondo) 26 else 40
        val ciclo = (t - 4.2f).mod(11f)
        val olho = if (t < 4.2f) 0f else macio(fase(ciclo, 0f, 1.5f)) * (1f - macio(fase(ciclo, 4f, 5.2f)))
        for (i in 0 until n) {
            val nasce = 0.7f + i * 0.16f
            if (t < nasce) continue
            val vivo = fase(t, nasce, nasce + 0.8f)
            val a = i * 2.399963f + t * (0.35f + 0.3f * sorte(i, 11)) * (if (i % 2 == 0) 1f else -1f)
            val longe = (24f + 26f * sorte(i, 12)) * (1f + 1.6f * (1f - suave(vivo)))
            val fundo = sin(a) < 0f
            if (fundo != atras && olho < 0.02f) continue
            if (atras && olho >= 0.02f) continue
            // Voando: em volta do corpo, cada um no seu passo.
            val vx = cos(a) * longe + sin(t * 1.9f + i) * 3f
            val vy = sin(a) * longe * 0.55f + cos(t * 1.3f + i * 2f) * 4f
            // No olho: dois arcos que se encontram nos cantos, e uns poucos no meio, na pálpebra de baixo.
            val u = (i + 0.5f) / n * 2f
            val lado = if (u < 1f) -1f else 1f
            val q = (if (u < 1f) u else 2f - u) * 2f - 1f
            val ex = q * 47f
            val ey = lado * 25f * (1f - q * q)
            val x = cx + (vx + (ex - vx) * olho) * zoom
            val y = cy + (vy + (ey - vy) * olho) * zoom
            val pisca = 0.55f + 0.45f * sin(t * (2.2f + sorte(i, 13)) + i * 1.7f)
            val forca = vivo * (pisca + (1f - pisca) * olho)
            Cinema.brilho(p, x, y, (3.2f + 1.4f * forca) * zoom, OURO, 0.55f * forca)
            p.ponto(x.roundToInt(), y.roundToInt(), Cor.comAlfa(OURO_CLARO, (255 * forca).toInt()))
            if (zoom > 1) for ((dx, dy) in VIZINHOS) p.ponto(x.roundToInt() + dx, y.roundToInt() + dy, Cor.comAlfa(OURO_CLARO, (200 * forca).toInt()))
        }
    }

    private fun titulo(p: Pincel, t: Float) {
        val d = t - 0.55f
        if (d < 0f) return
        val k = suave(fase(d, 0f, 0.7f))
        // As letras chegam abertas e se fecham, frias.
        val abre = ((1f - k) * 6f).roundToInt()
        Cinema.letreiro(p, TITULO, cx, letrasY - ((1f - k) * 6 * zoom).toInt(), Cinema.Corte(corte.fator, corte.extra + abre), LETRAS, fase((d - 1f).mod(5f), 0f, 0.9f), k)
    }

    /** No relógio, o texto da opção vai de [textoY] até o [limite], com os pontos embaixo se houver mais de uma. */
    private val textoY = placaY + TelaLista.ALTURA_DA_PLACA + 3
    private fun limite(lista: TelaLista) = ap.ultimaLinhaComMeiaLargura(26) - (if (lista.itens.size > 1) 5 else 0) - (if (perda > 0) 10 else 0)

    override fun problemas(lista: TelaLista): List<String> =
        if (!redondo) lista.cortadas(ap)
        else lista.itens.map { it.descricao.ifEmpty { lista.texto } }
            .filterNot { Componentes.cabeNoCirculo(ap, it, textoY, limite(lista), passo = 10) }.map { "\"$it\" não cabe embaixo da placa" }

    private fun opcoes(p: Pincel, lista: TelaLista, t: Float) {
        val k = suave(fase(t, pronta - 0.35f, pronta))
        if (k <= 0f) return
        val f = Fontes.normal
        val e = lista.escolhido ?: return
        if (redondo) {
            // O pé do relógio escurece para o texto ler bem.
            p.filtrar(0, placaY - 10, w, h - placaY + 10) { c, x, y -> Cor.misturar(c, Paleta.PRETO, 0.72f * macio(fase(y.toFloat(), placaY - 10f, placaY + 14f)) * (if (limiar(x, y) < k) 1f else 0f)) }
            lista.placa(p, ap, placaY, abre = k)
            if (k >= 1f) {
                val y = Componentes.textoNoCirculo(p, ap, e.descricao.ifEmpty { lista.texto }, textoY, limite(lista), Paleta.TEXTO, passo = 10)
                if (perda > 0) preco(p, y, fase(t, pronta, pronta + 0.8f))
                if (lista.itens.size > 1) Componentes.pontos(p, cx, h - 7, lista.itens.size, lista.itens.indexOf(e))
            }
        } else {
            val n = lista.itens.size
            val alto = if (lista.itens.any { it.descricao.isNotEmpty() }) 30 else 24
            val y0 = h - ap.margemBase - 8 - n * (alto + 3)
            val linhas = f.quebrar(lista.texto, w - 36)
            var y = y0 - 10 - linhas.size * 11 - (if (perda > 0) 14 else 0)
            p.filtrar(0, y - 20, w, h - y + 20) { c, _, py -> Cor.misturar(c, Paleta.PRETO, 0.8f * macio(fase(py.toFloat(), y - 20f, y + 6f)) * k) }
            for (l in linhas) {
                p.textoCentro(l, cx, y, Cor.comAlfa(Paleta.TEXTO, (255 * k).toInt()), f)
                y += 11
            }
            if (perda > 0 && k >= 1f) preco(p, y + 2, fase(t, pronta, pronta + 0.8f))
            lista.linhas(p, ap, y0 + ((1f - k) * (h - y0)).toInt(), 0, n, alto)
        }
        if (t < pronta) p.alvos?.clear()
    }

    companion object {
        const val TITULO = "Você caiu"

        private fun tons(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }
        private val FUNDO = tons(0x020309, 0x060A18, 0x0D1732, 0x1C2F5A, 0x3E5C92, 0x90AEDC)
        private val LETRAS = tons(0x12142A, 0x2C3460, 0x7C8CC0, 0xC4D2F4, 0xFFFFFF)
        private val VENTO = Cor.rgb(0xB8CCF4)
        private val SANGUE = Cor.rgb(0x6A0A14)
        private val OURO = Cor.rgb(0xFFC24A)
        private val OURO_CLARO = Cor.rgb(0xFFF2B8)
        private val VIZINHOS = listOf(1 to 0, 0 to 1, 1 to 1)
    }
}
