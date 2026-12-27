package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.poligono
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Parte
import io.github.filipe00x.rpg.telas.Cinema.fase
import io.github.filipe00x.rpg.telas.Cinema.macio
import io.github.filipe00x.rpg.telas.Cinema.suave
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O cartão que abre um capítulo da história: o emblema dele se desenha no escuro, o nome cai letra por letra, e a
 * frase da Crônica dos Selos se escreve embaixo. Só depende do tempo.
 */
class CartaoDeCapitulo(private val parte: Parte) {
    private val antes = parte.titulo.substringBefore(": ")
    private val nome = parte.titulo.substringAfter(": ")
    private val frase = parte.abertura.orEmpty()
    private val cores = cores(parte)

    /** O segundo em que a frase acaba de se escrever. */
    private val fimDaFrase = COMECO_DA_FRASE + frase.length / LETRAS_POR_SEGUNDO

    val duracao = fimDaFrase + 1.9f

    private var ceu: Cinema.Ceu? = null

    /** Onde cada coisa fica: o emblema (ou nada, se faltar altura), as linhas do nome e as da frase. */
    private class Arranjo(
        val emblema: Int?, val zoom: Int, val yAntes: Int, val linhas: List<String>, val corte: Cinema.Corte, val yNome: Int, val yFio: Int, val yFrase: Int, val limite: Int,
    )

    private fun arranjo(ap: Aparelho): Arranjo {
        val palavras = nome.split(' ')
        // O nome numa linha só ou em duas, no corte que deixa as letras maiores.
        val opcoes = (listOf(listOf(nome)) + (1 until palavras.size).map { listOf(palavras.take(it).joinToString(" "), palavras.drop(it).joinToString(" ")) })
        val largo = if (ap.redondo) ap.largura * 82 / 100 else ap.largura - 20
        val maximo = if (ap.redondo) 2 else 3
        fun corteDe(l: List<String>) = l.map { Cinema.corteQueCabe(it, largo, maximo) }.minBy { it.fator * 10 + it.extra }
        val linhas = opcoes.maxWith(compareBy({ corteDe(it).fator }, { -it.size }, { -abs(it.first().length - it.last().length) }))
        val corte = corteDe(linhas)
        val alto = Cinema.alturaDoLetreiro(corte.fator) + 5
        val linhasDaFrase = Fontes.normal.largura(frase) / (ap.largura * (if (ap.redondo) 66 else 82) / 100) + 1
        val semEmblema = 13 + linhas.size * alto + 8 + linhasDaFrase * Componentes.LINHA
        val zoom = if (ap.redondo) 1 else 2
        val doEmblema = 36 * zoom
        val cabe = semEmblema + doEmblema <= (if (ap.redondo) ap.altura * 88 / 100 else ap.altura)
        val total = semEmblema + if (cabe) doEmblema else 0
        val y0 = (ap.altura - total) / 2 - if (ap.redondo) 2 else ap.altura / 14
        val yAntes = y0 + if (cabe) doEmblema else 0
        val yNome = yAntes + 13
        val yFio = yNome + linhas.size * alto + 1
        return Arranjo(if (cabe) y0 + doEmblema / 2 - 2 else null, zoom, yAntes, linhas, corte, yNome, yFio, yFio + 6, ap.altura - 3)
    }

    fun desenhar(p: Pincel, ap: Aparelho, t: Float) {
        val w = ap.largura
        val h = ap.altura
        val cx = ap.centroX
        val a = arranjo(ap)
        val some = 1f - macio(fase(t, duracao - 0.45f, duracao))
        val luz = suave(fase(t, 0f, 0.9f)) * some
        val meio = a.emblema ?: a.yNome
        val c = ceu?.takeIf { it.largura == w && it.altura == h } ?: Cinema.Ceu(w, h, cx, meio).also { ceu = it }
        c.pintar(p, t, cores, brilho = 0.62f * luz, forcaDosRaios = 0.55f)
        // As beiras afundam no preto: só o meio conta.
        p.filtrar(0, 0, w, h) { cor, x, y ->
            val dx = (x - cx) / (w * 0.62f)
            val dy = (y - meio) / (h * 0.62f)
            Cor.misturar(cor, Paleta.PRETO, (0.25f + (dx * dx + dy * dy) * 0.9f).coerceAtMost(1f))
        }

        a.emblema?.let { emblema(p, parte, cx, it, a.zoom, t, fase(t, 0.25f, 1.35f), some) }

        val chega = fase(t, 0.55f, 0.95f) * some
        if (chega > 0f) Cinema.espacadoNoCentro(p, antes.uppercase(), cx, a.yAntes, Cor.comAlfa(cores[3], (255 * chega).toInt()), Fontes.mini, 3)
        val alto = Cinema.alturaDoLetreiro(a.corte.fator) + 5
        var inicio = 0.8f
        for ((i, l) in a.linhas.withIndex()) {
            val y = a.yNome + i * alto
            if (some < 1f) Cinema.letreiro(p, l, cx, y, a.corte, cores, alfa = some)
            else Cinema.letreiroQueCai(p, l, cx, y, a.corte, cores, t - inicio, brilho = fase(t, 2.3f, 3.1f).let { if (it >= 1f) 0f else it }, alto = 18f)
            inicio += l.length * 0.045f
        }
        val fio = (suave(fase(t, 1.6f, 2.2f)) * minOf(w / 3, 70)).toInt()
        for (dx in -fio..fio) p.ponto(cx + dx, a.yFio, Cor.comAlfa(cores[3], (230 * some * (1f - abs(dx) / (fio + 1f))).toInt()))

        // A frase da Crônica, na letra de quem escreve.
        val letras = ((t - COMECO_DA_FRASE) * LETRAS_POR_SEGUNDO).toInt().coerceIn(0, frase.length)
        if (letras > 0) escrever(p, ap, a, letras, Cor.comAlfa(cores[4], (255 * some).toInt()))
    }

    private fun linhasDaFrase(ap: Aparelho, a: Arranjo): List<String> {
        val f = Fontes.normal
        val linhas = mutableListOf<String>()
        var resto = frase
        var y = a.yFrase
        while (resto.isNotEmpty()) {
            val largo = (if (ap.redondo) 2 * ap.meiaLarguraNaFaixa(minOf(y, ap.altura - 1), minOf(y + 9, ap.altura - 1)) - 8 else ap.largura * 82 / 100).coerceAtLeast(20)
            val linha = f.quebrar(resto, largo).first()
            linhas += linha
            resto = resto.drop(linha.length).trimStart()
            y += Componentes.LINHA
        }
        return linhas
    }

    private fun escrever(p: Pincel, ap: Aparelho, a: Arranjo, letras: Int, cor: Int) {
        val f = Fontes.normal
        var falta = letras
        for ((i, l) in linhasDaFrase(ap, a).withIndex()) {
            if (falta <= 0) break
            p.texto(l.take(falta), ap.centroX - f.largura(l) / 2, a.yFrase + i * Componentes.LINHA, cor, f)
            falta -= l.length + 1
        }
    }

    /** O que não cabe no aparelho, para os testes. */
    fun problemas(ap: Aparelho): List<String> = buildList {
        val a = arranjo(ap)
        for ((i, l) in a.linhas.withIndex()) {
            val y = a.yNome + i * (Cinema.alturaDoLetreiro(a.corte.fator) + 5)
            val espaco = 2 * ap.meiaLarguraNaFaixa(y, y + Cinema.alturaDoLetreiro(a.corte.fator))
            if (Cinema.larguraDoLetreiro(l, a.corte) > espaco) add("${ap.nome}: \"$l\" não cabe ($espaco px)")
        }
        val fim = a.yFrase + linhasDaFrase(ap, a).size * Componentes.LINHA
        if (fim > a.limite) add("${ap.nome}: a frase de \"$nome\" passa do fim da tela ($fim)")
    }

    companion object {
        private const val COMECO_DA_FRASE = 1.9f
        private const val LETRAS_POR_SEGUNDO = 40f

        private fun rampa(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }

        /** As cores de cada capítulo, da mais escura à mais clara. */
        fun cores(parte: Parte): IntArray = when (parte) {
            Parte.PROLOGO, Parte.EPILOGO -> rampa(0x140C04, 0x4A2E0C, 0x9A661C, 0xE4AC40, 0xFFEBA8)
            Parte.ATO_I -> rampa(0x160A06, 0x5A2008, 0xB85414, 0xF89A34, 0xFFE4A8)
            Parte.ATO_II -> rampa(0x0C0616, 0x2E1450, 0x6A34A8, 0xB07CF0, 0xEADCFF)
            Parte.ATO_III -> rampa(0x120406, 0x4A0A14, 0x9C1C28, 0xE85048, 0xFFD0C0)
            Parte.ATO_IV -> rampa(0x04100F, 0x0C3A3C, 0x1C7C7C, 0x5CCCC0, 0xD8FFF4)
            Parte.FINAL -> rampa(0x0A0C18, 0x2C3464, 0x6C7CC0, 0xE8C468, 0xFFFBE4)
            else -> rampa(0x0A0C14, 0x242C44, 0x546088, 0xA0B0D8, 0xF0F4FF)
        }

        /** O emblema do capítulo em volta de ([cx], [cy]), que se desenha enquanto [k] vai de 0 a 1. */
        private fun emblema(p: Pincel, parte: Parte, cx: Int, cy: Int, z: Int, t: Float, k: Float, alfa: Float) {
            if (k <= 0f || alfa <= 0.02f) return
            val c = cores(parte)
            fun cor(i: Int) = Cor.comAlfa(c[i], (255 * alfa).toInt())
            when (parte) {
                Parte.PROLOGO, Parte.EPILOGO -> trigo(p, cx, cy, z, t, k, ::cor)
                Parte.ATO_I -> marca(p, cx, cy, z, t, k, ::cor)
                Parte.ATO_II -> selos(p, cx, cy, z, t, k, ::cor)
                Parte.ATO_III -> coroa(p, cx, cy, z, t, k, ::cor)
                Parte.ATO_IV -> if (alfa > 0.5f) Fogo.labareda(p, cx, cy + 14 * z, 28f * z * suave(k), t * 0.6f, 5, c).also { Cinema.anel(p, cx, cy + 15 * z, 13f * z * k, 3f * z, z.toFloat(), cor(2)) }
                Parte.FINAL -> escada(p, cx, cy, z, t, k, ::cor)
                else -> Unit
            }
        }

        /** Um feixe de trigo amarrado: os talos sobem do pé, o laço aperta e as espigas se abrem. */
        private fun trigo(p: Pincel, cx: Int, cy: Int, z: Int, t: Float, k: Float, cor: (Int) -> Int) {
            fun px(x: Float, y: Float, c: Int) = p.retangulo(cx + x.roundToInt() * z, cy + y.roundToInt() * z, z, z, c)
            val laco = 7f
            val sobe = suave(fase(k, 0f, 0.6f))
            val abre = suave(fase(k, 0.45f, 1f))
            Cinema.brilho(p, cx.toFloat(), cy - 4f * z, 17f * z * k, cor(2), 0.45f)
            // Do meio para fora na frente: as de fora vêm primeiro, por baixo.
            for (i in intArrayOf(-3, 3, -2, 2, -1, 1, 0)) {
                val vento = sin(t * 1.4f + i * 0.4f) * 0.035f
                val a = i * 0.2f * (0.55f + 0.45f * abre) + vento
                val dx = sin(a)
                val dy = -cos(a)
                val fim = (if (abs(i) == 3) 17f else if (abs(i) == 2) 19.5f else 21f)
                // O pé do talo, que se espalha embaixo do laço.
                for (d in 0..(8 * minOf(1f, sobe * 2f)).toInt()) px(i * (0.9f + d * 0.16f), laco + d, cor(if (i < 0) 3 else 2))
                var d = 0f
                while (d < fim * sobe) {
                    px(dx * d + i * 0.6f, laco + dy * d, cor(if (i <= 0) 3 else 2))
                    d += 0.5f
                }
                if (abre <= 0f) continue
                // A espiga: os grãos em pares, claros do lado da luz, e as barbas na ponta.
                val pe = fim - 10f
                for (g in 0 until (6 * abre).roundToInt()) {
                    val e = pe + g * 1.75f
                    val lado = if (g < 5) 1.35f else 0.6f
                    for (s in intArrayOf(-1, 1)) {
                        val gx = dx * e + i * 0.6f - dy * s * lado
                        val gy = laco + dy * e + dx * s * lado
                        px(gx, gy, cor(if (s < 0) 4 else 3))
                        px(gx + dx, gy + dy, cor(if (s < 0) 3 else 2))
                    }
                }
                if (abre >= 1f) for (b in 1..3) px(dx * (fim + b) + i * 0.6f, laco + dy * (fim + b), cor(if (b < 3) 3 else 2))
            }
            // O laço, com o nó de lado.
            val aperta = fase(k, 0.35f, 0.55f)
            if (aperta > 0f) {
                val m = (3.6f * aperta).roundToInt()
                for (x in -m..m) {
                    px(x.toFloat(), laco - 1f, cor(4))
                    px(x.toFloat(), laco, cor(1))
                }
                if (aperta >= 1f) for ((x, y) in listOf(4 to -2, 5 to -3, 4 to 0, 5 to 1, 5 to 2)) px(x.toFloat(), laco + y, cor(4))
            }
        }

        /** A Marca da Aurora: o sol nascendo, com os raios que se acendem um a um. */
        private fun marca(p: Pincel, cx: Int, cy: Int, z: Int, t: Float, k: Float, cor: (Int) -> Int) {
            Cinema.brilho(p, cx.toFloat(), cy.toFloat(), 17f * z * k, cor(3), 0.5f)
            Cinema.anel(p, cx, cy, 7.5f * z * suave(k), 7.5f * z * suave(k), 1.6f * z, cor(4))
            p.circuloCheio(cx, cy, (2.6f * z * k).roundToInt(), cor(3))
            for (i in 0 until 12) {
                val nasce = fase(k, 0.3f + i * 0.045f, 0.5f + i * 0.045f)
                if (nasce <= 0f) continue
                val a = -1.5708f + i * Cinema.VOLTA / 12f + sin(t * 0.6f) * 0.05f
                val fim = (if (i % 2 == 0) 16f else 12.5f) * nasce
                var r = 10f
                while (r < fim) {
                    p.retangulo((cx + cos(a) * r * z).roundToInt(), (cy + sin(a) * r * z).roundToInt(), z, z, cor(if (i % 2 == 0) 4 else 3))
                    r += 0.5f
                }
            }
        }

        /** Os doze selos em volta da coroa. */
        private fun selos(p: Pincel, cx: Int, cy: Int, z: Int, t: Float, k: Float, cor: (Int) -> Int) {
            Cinema.anel(p, cx, cy, 14f * z * suave(k), 14f * z * suave(k), 1f * z, cor(1))
            for (i in 0 until 12) {
                val nasce = fase(k, 0.2f + i * 0.055f, 0.36f + i * 0.055f)
                if (nasce <= 0f) continue
                val a = -1.5708f + i * Cinema.VOLTA / 12f
                val x = (cx + cos(a) * 14f * z).roundToInt()
                val y = (cy + sin(a) * 14f * z).roundToInt()
                p.circuloCheio(x, y, 2 * z, cor(if (nasce < 1f) 4 else 2))
                p.circuloCheio(x, y, maxOf(1, z), cor(if (sin(t * 2f + i) > 0.6f) 4 else 3))
            }
            pontasDaCoroa(p, cx, cy + z, z, k, cor)
        }

        private fun pontasDaCoroa(p: Pincel, cx: Int, cy: Int, z: Int, k: Float, cor: (Int) -> Int) {
            val f = suave(fase(k, 0.35f, 0.9f))
            if (f <= 0f) return
            val m = 7f * z * f
            val h = 6f * z * f
            p.poligono(
                listOf(cx - m to cy + h, cx - m to cy - h * 0.6f, cx - m * 0.5f to cy + h * 0.1f, cx.toFloat() to cy - h, cx + m * 0.5f to cy + h * 0.1f, cx + m to cy - h * 0.6f, cx + m to cy + h)
                    .map { (x, y) -> x to y },
            ) { _, y -> cor(if (y < cy) 4 else 3) }
        }

        /** A coroa que racha e tomba. */
        private fun coroa(p: Pincel, cx: Int, cy: Int, z: Int, t: Float, k: Float, cor: (Int) -> Int) {
            pontasDaCoroa(p, cx, cy, 2 * z - z / 2, fase(k, 0f, 0.6f), cor)
            val racha = fase(k, 0.6f, 1f)
            var x = cx
            for (i in 0 until (18 * z * racha).toInt()) {
                if (i % (3 * z) == 0 && i > 0) x += if ((i / (3 * z)) % 2 == 0) 2 * z else -2 * z
                p.retangulo(x, cy - 9 * z + i, z, 1, Paleta.PRETO)
            }
            if (racha > 0f) for (i in 0 until 5) {
                val f = (t * 0.7f + i * 0.21f) % 1f
                p.retangulo(cx + ((Cinema.sorte(i, 3) - 0.5f) * 14f * z).roundToInt(), cy + (6 * z + f * 12f * z).roundToInt(), z, z, Cor.comAlfa(cor(3), (220 * (1f - f)).toInt()))
            }
        }

        /** A escada que sobe para o sol. */
        private fun escada(p: Pincel, cx: Int, cy: Int, z: Int, t: Float, k: Float, cor: (Int) -> Int) {
            Cinema.brilho(p, cx.toFloat(), cy - 10f * z, 15f * z * k, cor(3), 0.7f)
            p.circuloCheio(cx, cy - 10 * z, (4f * z * suave(k)).roundToInt(), cor(4))
            for (i in 0 until 8) {
                val nasce = fase(k, i * 0.09f, i * 0.09f + 0.2f)
                if (nasce <= 0f) continue
                val m = ((15f - i * 1.6f) * z * nasce).roundToInt()
                val brilha = ((t * 5f).toInt() - i).mod(14) == 0
                p.retangulo(cx - m, cy + (15 - i * 3) * z, 2 * m + 1, z, cor(if (brilha) 4 else 3))
                p.retangulo(cx - m, cy + (16 - i * 3) * z, 2 * m + 1, z, cor(1))
            }
        }
    }
}
