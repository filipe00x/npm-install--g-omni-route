package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Alguém em pé no mapa neste quadro: o desenho dele, com os pés em ([x], [y]) no chão e o corpo [alto] pixels acima. [base]
 * é o meio da largura da sombra de contato (null mede a passada do desenho); quem [voa] só faz uma mancha no chão.
 */
internal class EmPe(
    val figura: Figura, val x: Int, val y: Int, val esquerda: Boolean, val alto: Int = 0, val base: Float? = null, val voa: Boolean = false,
)

/**
 * O que prende alguém ao chão do mapa: a sombra de contato, do tamanho da passada; a sombra deitada, com a silhueta da pose
 * e a mesma inclinação e força da das árvores; e os fios de grama que passam na frente da sola. Sem isso, um desenho parece
 * colado por cima do cenário.
 */
internal class NoChaoDoMapa(private val mapa: MapaRegiao) {
    private val mascara = ByteArray(LARGO * ALTO)

    /** A luz da hora: a do lugar, de dia, ou a da cena (o entardecer, a noite). */
    var ceu: LuzDoCeu = LuzDoCeu.de(mapa.terreno.bioma)
        set(valor) {
            if (valor === field) return
            field = valor
            tinta = tintaDe(valor)
        }

    /** Quanto a sombra escurece cada cor do chão: o mesmo tanto que a das árvores, ou, lá dentro, a dos móveis. */
    private var tinta = tintaDe(ceu)

    private fun tintaDe(c: LuzDoCeu): Int =
        if (mapa.interior) Cor.misturar(BRANCO, Iluminacao.SOMBRA_DE_DENTRO, 0.34f) else Cor.misturar(BRANCO, c.sombra, c.forcaDaSombra * 0.84f)

    private val paraOLado = if (mapa.interior) SombrasDoMapa.DE_DENTRO else SombrasDoMapa.PARA_O_LADO

    /** As duas pontas da passada de [f], em pixels a partir do pé dela, com o desenho virado para a [esquerda] ou não. */
    private fun passada(f: Figura, esquerda: Boolean): Pair<Int, Int> {
        val s = f.sprite
        var x0 = s.largura
        var x1 = -1
        // Só perto dos pés: uma arma fincada no chão não alarga a sombra.
        for (y in max(0, f.pesY - 1)..min(s.altura - 1, f.pesY)) for (x in max(0, f.pesX - 9)..min(s.largura - 1, f.pesX + 9)) if (s[x, y] ushr 24 != 0) {
            x0 = min(x0, x)
            x1 = max(x1, x)
        }
        if (x1 < 0) return 0 to 0
        return if (esquerda == f.olhaParaEsquerda) x0 - f.pesX to x1 - f.pesX else f.pesX - x1 to f.pesX - x0
    }

    /**
     * As sombras de [f], com os pés em ([x], [y]) no chão e o corpo a [alto] pixels dele. [base] é o meio da largura da
     * sombra de contato; null mede a passada do próprio desenho. [silhueta] é false para quem voa, ou para quem não se quer
     * mostrar: só fica a de contato. Onde a sombra de uma árvore já escurece o chão ([jaEscuro], de 0 a 1), a dele não soma.
     */
    fun sombra(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean, alto: Int = 0, base: Float? = null, silhueta: Boolean = true, jaEscuro: (Int, Int) -> Float = { _, _ -> 0f }) {
        if (silhueta && alto < 14) deitada(p, f, x, y, esquerda, alto, jaEscuro)
        val (a, b) = passada(f, esquerda)
        val meio = base ?: max(6.5f, (b - a) / 2f + 1.5f)
        val cx = if (base != null) x + 0.5f else x + (a + b) / 2f + 0.5f
        contato(p, cx, y + 0.4f, max(3f, meio - alto / 4f), 0.5f * (1f - min(0.5f, alto / 40f)))
    }

    /** As sombras de [e]: a silhueta deitada e o contato, ou, para quem voa, só uma mancha embaixo dele. */
    fun sombra(p: Pincel, e: EmPe, jaEscuro: (Int, Int) -> Float = { _, _ -> 0f }) {
        if (e.voa) contato(p, e.x + 0.5f, e.y + 0.4f, max(4f, (e.base ?: 6f) - e.alto / 6f), 0.36f)
        else sombra(p, e.figura, e.x, e.y, e.esquerda, e.alto, e.base, jaEscuro = jaEscuro)
    }

    /** A sombra de contato: dois tons de escuro, um dentro do outro. */
    fun contato(p: Pincel, cx: Float, cy: Float, rx: Float, forca: Float) {
        val ry = max(1.6f, min(rx * 0.32f, 4f))
        for (py in (cy - ry).toInt() - 1..(cy + ry).toInt() + 1) for (px in (cx - rx).toInt() - 1..(cx + rx).toInt() + 1) {
            val nx = (px + 0.5f - cx) / rx
            val ny = (py + 0.1f - cy) / ry
            val d = nx * nx + ny * ny
            val a = if (d <= 0.6f) forca else if (d <= 1.05f) forca / 2f else continue
            p.ponto(px, py, Cor.comAlfa(ESCURO, (255 * a).toInt()))
        }
    }

    /** A silhueta de [f] escorrida no chão, para a direita e para a frente, com a beira um pouco mais clara. */
    private inline fun deitada(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean, alto: Int, jaEscuro: (Int, Int) -> Float) {
        val s = f.sprite
        mascara.fill(0)
        var fim = 0
        for (sy in 0 until s.altura) {
            val sobe = max(0, f.pesY - sy + alto)
            val dx = (sobe * paraOLado).roundToInt()
            val linha = (sobe * SombrasDoMapa.PARA_A_FRENTE).roundToInt() + MARGEM
            if (linha >= ALTO - 1) continue
            for (sx in 0 until s.largura) {
                if (s[sx, sy] ushr 24 == 0) continue
                val c = (if (esquerda == f.olhaParaEsquerda) sx - f.pesX else f.pesX - sx) + dx + MEIO
                if (c !in 1 until LARGO - 2) continue
                mascara[linha * LARGO + c] = 1
                mascara[linha * LARGO + c + 1] = 1
                fim = max(fim, linha)
            }
        }
        for (l in 1..min(fim + 1, ALTO - 2)) for (c in 1 until LARGO - 1) {
            val i = l * LARGO + c
            val k = 2 * mascara[i] + mascara[i - 1] + mascara[i + 1] + mascara[i - LARGO] + mascara[i + LARGO]
            if (k <= 0) continue
            val px = x + c - MEIO
            val py = y + l - MARGEM
            escurecer(p, px, py, k / 6f * (1f - jaEscuro(px, py)))
        }
    }

    private fun escurecer(p: Pincel, x: Int, y: Int, k: Float) {
        // Multiplicar o chão: cada canal perde o tanto dele.
        val chao = p.ler(x, y)
        if (chao ushr 24 == 0) return
        val r = Cor.vermelho(chao) * (1f - k * (1f - Cor.vermelho(tinta) / 255f))
        val g = Cor.verde(chao) * (1f - k * (1f - Cor.verde(tinta) / 255f))
        val b = Cor.azul(chao) * (1f - k * (1f - Cor.azul(tinta) / 255f))
        p.ponto(x, y, (0xFF shl 24) or (r.toInt() shl 16) or (g.toInt() shl 8) or b.toInt())
    }

    /** Onde há alguma coisa lisa por cima do chão (uma ponte), a grama não cresce. */
    private val cobertos: Set<Int> = buildSet {
        for (o in mapa.objetos) if (o.tipo == TipoDeObjeto.PONTE) {
            for (l in o.linha until o.linha + o.alturaTiles) for (c in o.coluna until o.coluna + o.larguraTiles) add(l * 1000 + c)
        }
    }

    /**
     * Uns fios de grama na frente da sola de quem está em ([x], [y]), até [meia] pixels para cada lado. Eles moram em
     * lugares certos do mapa, nas cores do chão dali: quem anda passa por trás deles.
     */
    fun grama(p: Pincel, x: Int, y: Int, meia: Int = 7) {
        val chao = mapa.chao
        val tons = mapa.terreno.bioma.grama
        for (px in x - meia..x + meia) {
            val c = px.floorDiv(TILE)
            val l = y.floorDiv(TILE)
            val solo = mapa.terreno[c, l]
            if (solo != Solo.GRAMA && solo != Solo.FLORES || l * 1000 + c in cobertos) continue
            val r = ruido(px, y.floorDiv(3), 17)
            if (r.mod(7) > 1) continue
            val py = min(chao.altura - 1, y + 2)
            if (px !in 0 until chao.largura || py < 0) continue
            val cor = chao[px, py]
            val tom = tons.indices.minByOrNull { abs(Cor.verde(tons[it]) - Cor.verde(cor)) + abs(Cor.vermelho(tons[it]) - Cor.vermelho(cor)) } ?: 2
            val alto = 2 + (r / 7).mod(2)
            // A base do fio está na sombra de quem pisa nele; só a ponta pega o sol.
            for (k in 0 until alto) p.ponto(px, y + 1 - k, if (k == alto - 1) tons[tom] else Cor.misturar(tons[tom], tons[max(0, tom - 1)], 0.75f))
        }
    }

    /** Os dois tons, o claro e o escuro, da poeira que sai do chão em ([x], [y]). */
    fun poeiraDe(x: Int, y: Int): Pair<Int, Int> {
        val chao = mapa.chao
        val cor = chao[x.coerceIn(0, chao.largura - 1), y.coerceIn(0, chao.altura - 1)]
        return Cor.misturar(cor, PO, 0.7f) to Cor.misturar(cor, PO, 0.4f)
    }

    /** Uma fenda no chão, de ([x0], [y0]) a ([x1], [y1]): o próprio chão, escuro, com a beira de baixo clara. */
    fun fenda(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float) {
        val n = max(1, max(abs(x1 - x0), abs(y1 - y0)).roundToInt())
        for (i in 0..n) {
            val x = (x0 + (x1 - x0) * i / n).roundToInt()
            val y = (y0 + (y1 - y0) * i / n).roundToInt()
            val cor = p.ler(x, y)
            if (cor ushr 24 == 0) continue
            p.ponto(x, y, Cor.misturar(cor, ESCURO, 0.68f))
            p.ponto(x, y + 1, Cor.misturar(p.ler(x, y + 1), PO, 0.3f))
        }
    }

    private companion object {
        /** A folha da silhueta: a coluna do pé e a primeira linha dela. */
        const val LARGO = 128
        const val ALTO = 24
        const val MEIO = 48
        const val MARGEM = 2
        val BRANCO = Cor.rgb(0xFFFFFF)
        val ESCURO = Cor.rgb(0x0C1420)
        val PO = Cor.rgb(0xE0D0A8)
    }
}
