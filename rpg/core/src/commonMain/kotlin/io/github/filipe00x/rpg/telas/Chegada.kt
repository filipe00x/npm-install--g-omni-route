package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.roundToInt

/** As cores das letras e das luzes de cada região, do escuro ao claro. */
object CoresDoLugar {
    private fun tons(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }

    private val TRIGO = tons(0x120A04, 0x4A2E0A, 0x9A6A1A, 0xF0BC3C, 0xFFF2B8)
    private val MATA = tons(0x060C10, 0x123A30, 0x2A7A58, 0x7CDC98, 0xE8FFD8)
    private val OUTONO = tons(0x140806, 0x4C1C10, 0xA8481C, 0xF89848, 0xFFE8C0)
    private val NEVOA = tons(0x060C14, 0x1C3448, 0x4A7890, 0xA4D4DC, 0xF0FFFF)
    private val FERRO = tons(0x100A0C, 0x40242A, 0x8C5048, 0xE8987C, 0xFFE4D4)
    private val MAR = tons(0x040C18, 0x10345C, 0x2470A8, 0x68C4F0, 0xE4FCFF)
    private val AMBAR = tons(0x140C04, 0x54300C, 0xB4741C, 0xFFC04C, 0xFFF4C8)
    private val GELO = tons(0x080C1C, 0x243A6C, 0x5484BC, 0xACDCFC, 0xFFFFFF)
    private val RUNA = tons(0x0C0818, 0x34205C, 0x7048B0, 0xC09CFC, 0xF8ECFF)
    private val CINZA = tons(0x100808, 0x44181A, 0x98302A, 0xF86C48, 0xFFDCC0)
    private val ECLIPSE = tons(0x0C0408, 0x44081C, 0x9C1430, 0xF44858, 0xFFD0C8)
    private val MORTOS = tons(0x060C0C, 0x1C3A38, 0x4C8078, 0xA8E4CC, 0xF4FFF4)
    private val CEU = tons(0x181008, 0x5C4420, 0xB89048, 0xFCDC8C, 0xFFFFF0)

    fun de(r: Regiao): IntArray = when (r) {
        Regiao.VALE_DO_TRIGO -> TRIGO
        Regiao.BOSQUE_DOS_SUSSURROS -> MATA
        Regiao.ESTRADA_REAL -> OUTONO
        Regiao.LAGOS_DE_NEVOA -> NEVOA
        Regiao.MONTES_DE_FERRO -> FERRO
        Regiao.COSTA_DAS_GAIVOTAS -> MAR
        Regiao.DESERTO_DE_AMBAR -> AMBAR
        Regiao.TUNDRA_DE_CRISTAL -> GELO
        Regiao.RUINAS_DE_AELORIA -> RUNA
        Regiao.TERRAS_DE_CINZA -> CINZA
        Regiao.CASTELO_DO_ECLIPSE -> ECLIPSE
        Regiao.REINO_DOS_MORTOS -> MORTOS
        Regiao.ALTAR_DOS_CEUS -> CEU
    }
}

/**
 * O anúncio de um lugar: as letras grandes se acendem da esquerda para a direita, atrás de um facho de luz, por cima do
 * mapa. Na primeira vez numa região vem também a [frase] da *Crônica dos Selos*, do Frei Lourenço, que abre o capítulo.
 * O herói já pode andar enquanto isso.
 */
class Chegada(
    nome: String, private val detalhe: String, private val frase: String, private val cores: IntArray,
    /** Segundos na tela; sem dizer, o bastante para ler o nome (e a frase). */
    duracao: Float? = null,
) {
    /** "Bosque dos Sussurros": o começo vai pequeno em cima, e a última palavra, grande. */
    private val antes = nome.substringBeforeLast(' ', "").uppercase()
    private val palavra = nome.substringAfterLast(' ').uppercase()

    val duracao: Float = duracao ?: if (frase.isEmpty()) 3.2f else 5.4f

    fun desenhar(p: Pincel, ap: Aparelho, t: Float) {
        if (t >= duracao) return
        val f = Fontes.normal
        val w = ap.largura
        val cx = ap.centroX
        val some = 1f - macio(fase(t, duracao - 0.5f, duracao))
        val y0 = yDoNome(ap)
        val miudas = linhasDeAntes(ap)
        val semAcento = y0 + 2 + miudas.size * LINHA_DE_ANTES
        val largura = if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(semAcento, semAcento + 14) - 8 else w - 24
        val corte = Cinema.corteQueCabe(palavra, largura, if (ap.redondo) 2 else 4)
        // Um acento sobe pela linha miúda ("LAGOS DE / NÉVOA"): a palavra desce para ele caber embaixo dela.
        val yPalavra = semAcento + if (miudas.isNotEmpty() && palavra.any { it in ACENTUADAS }) 2 * corte.fator else 0
        val alto = Cinema.alturaDoLetreiro(corte.fator)
        val yLinha = yPalavra + alto + 5
        sombra(p, w, y0 - 8, yLinha + 14, some * suave(fase(t, 0f, 0.3f)))

        // As letras aparecem atrás do facho.
        val meia = maxOf(Cinema.larguraDoLetreiro(palavra, corte), miudas.maxOfOrNull { f.largura(it) + it.length } ?: 0) / 2 + 3
        val k = macio(fase(t, 0.15f, 0.8f))
        val facho = cx - meia + (2 * meia * k).toInt()
        p.recortado(0, 0, facho, ap.altura) {
            for ((i, l) in miudas.withIndex()) {
                Cinema.espacadoNoCentro(p, l, cx, y0 + i * LINHA_DE_ANTES - f.topoMaiuscula, Cor.comAlfa(cores[4], (235 * some).toInt()), f, 1)
            }
            Cinema.letreiro(p, palavra, cx, yPalavra, corte, cores, fase((t - 1.1f).mod(2.6f), 0f, 0.6f) * (if (t > 1.1f) 1f else 0f), some)
        }
        if (k > 0f && k < 1f) {
            for (y in y0 - 6..yPalavra + alto + 4) {
                val forca = 1f - abs((y - y0 - alto / 2f) / (alto + 12f))
                p.ponto(facho, y, Cor.comAlfa(Paleta.BRANCO, (255 * forca.coerceIn(0f, 1f)).toInt()))
                p.ponto(facho - 1, y, Cor.comAlfa(cores[3], (190 * forca.coerceIn(0f, 1f)).toInt()))
            }
            Cinema.brilho(p, facho.toFloat(), yPalavra + alto / 2f, alto * 1.1f, cores[3], 0.6f)
        }

        // O fio de luz se abre do meio, com o losango, e o detalhe vem embaixo.
        val fio = (suave(fase(t, 0.5f, 1f)) * minOf(meia, if (ap.redondo) 52 else 80)).toInt()
        for (dx in -fio..fio) p.ponto(cx + dx, yLinha, Cor.comAlfa(cores[3], (230 * some * (1f - abs(dx) / (fio + 1f))).toInt()))
        if (fio > 0) for (d in 0..2) p.linhaH(cx - 2 + d, yLinha - d, 5 - 2 * d, Cor.comAlfa(cores[4], (255 * some).toInt())).also { p.linhaH(cx - 2 + d, yLinha + d, 5 - 2 * d, Cor.comAlfa(cores[4], (255 * some).toInt())) }
        val chega = fase(t, 0.75f, 1.1f) * some
        if (chega > 0f) for ((i, l) in linhasDoDetalhe(ap, yLinha + 6).withIndex()) {
            Cinema.espacadoNoCentro(p, l, cx, yLinha + 6 + i * 8, Cor.comAlfa(Paleta.TEXTO, (255 * chega).toInt()), Fontes.mini, 1)
        }
        if (frase.isNotEmpty()) fraseDoCapitulo(p, ap, t, some)
    }

    private fun yDoNome(ap: Aparelho) = if (ap.redondo) ap.altura * 12 / 100 else ap.margemTopo + 52

    /** O começo do nome, em duas linhas quando não cabe numa: "Doze selos / e uma", e embaixo a palavra grande. */
    private fun linhasDeAntes(ap: Aparelho): List<String> {
        if (antes.isEmpty()) return emptyList()
        val f = Fontes.normal
        fun cabe(s: String, linha: Int): Boolean {
            val y = yDoNome(ap) + linha * LINHA_DE_ANTES
            return f.largura(s) + s.length <= 2 * ap.meiaLarguraNaFaixa(y, y + LINHA_DE_ANTES - 1)
        }
        if (cabe(antes, 0)) return listOf(antes)
        val cortes = antes.indices.filter { antes[it] == ' ' && cabe(antes.take(it), 0) && cabe(antes.drop(it + 1), 1) }
        val corte = cortes.minByOrNull { abs(f.largura(antes.take(it)) - f.largura(antes.drop(it + 1))) } ?: return listOf(antes)
        return listOf(antes.take(corte), antes.drop(corte + 1))
    }

    /** O detalhe em maiúsculas (a fonte miúda não tem minúsculas), em duas linhas quando não cabe numa: de preferência, na vírgula. */
    private fun linhasDoDetalhe(ap: Aparelho, y: Int): List<String> {
        val texto = detalhe.uppercase()
        val largura = 2 * ap.meiaLarguraNaFaixa(y, y + 13) - 8
        fun cabe(s: String) = Cinema.larguraEspacada(s, Fontes.mini, 1) <= largura
        if (cabe(texto)) return listOf(texto)
        val cortes = texto.indices.filter { texto[it] == ' ' && cabe(texto.take(it).trimEnd(',')) && cabe(texto.drop(it + 1)) }
        val corte = cortes.filter { texto[it - 1] == ',' }.ifEmpty { cortes }.minByOrNull { abs(texto.length / 2 - it) } ?: return listOf(texto)
        return listOf(texto.take(corte).trimEnd(','), texto.drop(corte + 1))
    }

    /** Onde a frase começa (entre o herói e a etiqueta do que está perto) e as linhas dela, de tamanhos parecidos. */
    private fun linhasDaFrase(ap: Aparelho): Pair<Int, List<String>> {
        val f = Fontes.normal
        val y = if (ap.redondo) ap.altura * 56 / 100 else ap.altura * 62 / 100
        val largura = if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(y, y + 22) - 8 else ap.largura - 40
        if (f.largura(frase) <= largura) return y to listOf(frase)
        // O melhor corte é depois de um ponto; senão, o que deixa as duas linhas mais iguais.
        val cortes = frase.indices.filter { frase[it] == ' ' && f.largura(frase.take(it)) <= largura && f.largura(frase.drop(it + 1)) <= largura }
        val corte = cortes.filter { frase[it - 1] in ".?!" }.ifEmpty { cortes }.minByOrNull { abs(f.largura(frase.take(it)) - f.largura(frase.drop(it + 1))) }
            ?: return y to f.quebrar(frase, largura)
        return y to listOf(frase.take(corte), frase.drop(corte + 1))
    }

    private fun fraseDoCapitulo(p: Pincel, ap: Aparelho, t: Float, some: Float) {
        val k = fase(t, 1.2f, 1.7f) * some
        if (k <= 0f) return
        val (y, linhas) = linhasDaFrase(ap)
        sombra(p, ap.largura, y - 8, y + linhas.size * 11 + 7, k)
        for ((i, l) in linhas.withIndex()) p.textoCentro(l, ap.centroX, y + i * 11, Cor.comAlfa(cores[4], (255 * k).toInt()), Fontes.normal)
    }

    /** Uma faixa escura de beiras macias, para as letras lerem bem em cima do mapa. */
    private fun sombra(p: Pincel, largura: Int, y0: Int, y1: Int, forca: Float) {
        if (forca <= 0f) return
        for (y in maxOf(0, y0)..y1) {
            val beira = minOf(y - y0, y1 - y) / 9f
            p.linhaH(0, y, largura, Cor.comAlfa(cores[0], (165 * forca * beira.coerceIn(0f, 1f)).roundToInt()))
        }
    }

    /** O que não cabe no aparelho, para os testes. */
    fun problemas(ap: Aparelho): List<String> = buildList {
        val y0 = yDoNome(ap)
        val miudas = linhasDeAntes(ap)
        for ((i, l) in miudas.withIndex()) {
            val y = y0 + i * LINHA_DE_ANTES
            if (Fontes.normal.largura(l) + l.length > 2 * ap.meiaLarguraNaFaixa(y, y + LINHA_DE_ANTES - 1)) add("\"$l\" não cabe no alto")
        }
        val yDetalhe = y0 + 2 + miudas.size * LINHA_DE_ANTES + 25
        for (l in linhasDoDetalhe(ap, yDetalhe)) {
            if (Cinema.larguraEspacada(l, Fontes.mini, 1) > 2 * ap.meiaLarguraNaFaixa(yDetalhe, yDetalhe + 13) - 4) add("\"$l\" não cabe embaixo do nome")
        }
        val (y, linhas) = linhasDaFrase(ap)
        val espaco = 2 * ap.meiaLarguraNaFaixa(y, y + linhas.size * 11 - 1)
        if (linhas.size > 2) add("\"$frase\" ocupa ${linhas.size} linhas")
        for (l in linhas) if (Fontes.normal.largura(l) > espaco) add("\"$l\" sai da tela")
    }

    private companion object {
        /** A altura de cada linha miúda do nome. */
        const val LINHA_DE_ANTES = 10

        /** As maiúsculas que sobem acima das outras. */
        const val ACENTUADAS = "ÁÀÂÃÉÊÍÓÔÕÚ"
    }
}
