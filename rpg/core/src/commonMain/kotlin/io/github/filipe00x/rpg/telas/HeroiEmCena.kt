package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.floor
import kotlin.math.sin

/**
 * O herói grande dentro de uma cena: ele respira, e a capa, o lenço e o cabelo comprido balançam no vento, que vem
 * da esquerda (é para lá que ele olha). O desenho é um só: o que balança é a parte de trás dele, esticada e
 * ondulada quadro a quadro.
 */
class HeroiEmCena(private val s: Sprite) {
    /**
     * O desenho [desenho] com a frente dos pés em ([cx], [pes]), ampliado [zoom] vezes. [vento] de 0 (parado) a 1;
     * [cor] troca a cor de cada pixel. [respira] desce o tronco um pixel, no compasso.
     */
    fun desenhar(
        p: Pincel, cx: Int, pes: Int, zoom: Int, t: Float, vento: Float = 1f, respira: Boolean = true,
        desenho: Sprite = s, cor: (Int) -> Int = { it },
    ) {
        val x = cx - MEIO * zoom
        val y = pes + 2 * zoom - desenho.altura * zoom
        val baixo = respira && (t * 0.55f).mod(1f) > 0.55f
        for (dy in 0 until desenho.altura) {
            // O tronco desce sobre a cintura; as pernas ficam firmes no chão.
            val base = if (baixo && dy < CINTURA) dy - 1 else dy
            val corte = if (dy >= BOTAS) PRESO_NA_BOTA else PRESO
            // Preso no ombro, solto na barra: quanto mais longe dos ombros, mais a capa enche.
            val solto = 0.35f + 0.65f * ((dy - OMBRO) / (BOTAS - OMBRO).toFloat()).coerceIn(0f, 1f)
            val estica = 1f + vento * solto * (0.24f + 0.17f * sin(t * 2.7f + dy * 0.11f))
            for (dx in 0 until desenho.largura + SOBRA) {
                val u = dx - corte
                val sx: Int
                val sy: Int
                if (u <= 0) {
                    sx = dx
                    sy = base
                } else {
                    val onda = sin(t * 6.4f - u * 0.52f + dy * 0.10f) * 1.5f * vento * (u / 13f)
                    sx = corte + floor(u / estica + 0.5f).toInt()
                    sy = base + floor(onda + 0.5f).toInt()
                }
                if (sx !in 0 until desenho.largura || sy !in 0 until desenho.altura) continue
                val pixel = desenho[sx, sy]
                if (pixel ushr 24 == 0) continue
                val c = cor(pixel)
                if (c ushr 24 == 0) continue
                if (zoom == 1) p.ponto(x + dx, y + dy, c) else p.retangulo(x + dx * zoom, y + dy * zoom, zoom, zoom, c)
            }
        }
    }

    /**
     * O mesmo desenho contra a luz: o corpo escurece para a cor da [sombra] e as beiras acendem na cor da [luz], como
     * quem está na frente de um clarão. [forca] diz quanto o meio do corpo escurece.
     */
    fun contraLuz(luz: Int, sombra: Int, forca: Float = 0.5f): Sprite {
        val img = Imagem(s.largura, s.altura)
        fun vazio(x: Int, y: Int) = x !in 0 until s.largura || y !in 0 until s.altura || s[x, y] ushr 24 == 0
        for (y in 0 until s.altura) for (x in 0 until s.largura) {
            val c = s[x, y]
            if (c ushr 24 == 0) continue
            val beira = vazio(x - 1, y) || vazio(x + 1, y) || vazio(x, y - 1)
            // A segunda fileira ainda pega um pouco da luz, para a beira não parecer um risco solto.
            val quase = !beira && (vazio(x - 2, y) || vazio(x + 2, y) || vazio(x, y - 2))
            // Da cintura para baixo o clarão está mais longe: a luz enfraquece até os pés.
            val pega = 1f - 0.72f * ((y - CINTURA + 4f) / (s.altura - CINTURA)).coerceIn(0f, 1f)
            img[x, y] = when {
                beira -> Cor.misturar(Cor.misturar(c, sombra, forca * (1f - pega)), luz, (if (vazio(x, y - 1)) 0.92f else 0.76f) * pega)
                quase -> Cor.misturar(Cor.misturar(c, sombra, forca * 0.5f), luz, 0.22f * pega)
                else -> Cor.misturar(c, sombra, forca)
            }
        }
        return Sprite.de(img)
    }

    companion object {
        /** A coluna do meio do corpo no desenho de 44×48. */
        const val MEIO = 23

        /** Da coluna [PRESO] para a direita fica o que balança; perto do chão, só depois das botas. */
        private const val PRESO = 29
        private const val PRESO_NA_BOTA = 34
        private const val BOTAS = 40
        private const val OMBRO = 16
        private const val CINTURA = 31

        /** Quanto a capa passa da borda do desenho quando enche. */
        private const val SOBRA = 8

        /** A altura do herói na cena, do alto do desenho aos pés. */
        fun altura(zoom: Int) = (Heroi.ALTURA - 2) * zoom
    }
}
