package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * A parte de trás dos elmos e dos capuzes no mapa. O desenho de cada cabeça é de frente, com a viseira ou a abertura do
 * rosto; de costas, o contorno é o mesmo e o miolo se fecha: metal com a crista no meio, ou pano com as dobras.
 */
internal object CostasDaCabeca {
    /** [rampa] vai do escuro ao claro; o miolo se fecha a partir da linha [desde] do desenho; [crista], a cor da pluma que cai. */
    private class Fecho(val desde: Int, val pano: Boolean, val rampa: IntArray, val crista: Int? = null)

    private val guardadas = HashMap<Conjunto, Peca>()

    /** A cabeça do [conjunto] vista de trás; os chapéus abertos servem dos dois lados. */
    fun de(conjunto: Conjunto): Peca = guardadas.getOrPut(conjunto) {
        val peca = conjunto.mapa.cabeca
        fecho(conjunto)?.let { fechar(peca, it) } ?: peca
    }

    private fun fecho(c: Conjunto): Fecho? = when (c) {
        Conjunto.CAVALEIRO -> Fecho(2, false, intArrayOf(0x434C64, 0x6E7C98, 0xA6B4CC, 0xC4CEDE), crista = 0xC43834)
        Conjunto.LUNAR -> Fecho(2, false, intArrayOf(0x48546E, 0x7686A6, 0xB2C0DC, 0xD0DAEC), crista = 0xE4DEB8)
        Conjunto.SOLAR -> Fecho(2, false, intArrayOf(0x8A5A16, 0xC8922A, 0xF0CC5A, 0xF8E49A), crista = 0xF8E49A)
        Conjunto.DRAGONARIO -> Fecho(2, false, intArrayOf(0x968A6A, 0xCCC09E, 0xF0E8D0, 0xFFFAE8), crista = 0x88302C)
        Conjunto.BOSQUE -> Fecho(3, false, intArrayOf(0x6A3E1C, 0x9C6630, 0xC8944C, 0xE0B070), crista = 0x4C8C2C)
        Conjunto.OBSIDIANA -> Fecho(2, false, intArrayOf(0x251E38, 0x3C3354, 0x6A6090, 0x847AAC), crista = 0xC85A20)
        Conjunto.RASTREADOR -> Fecho(3, true, intArrayOf(0x2E4A34, 0x46684A, 0x6A8C66, 0x86A680))
        Conjunto.LOBO -> Fecho(2, true, intArrayOf(0x585C6A, 0x888C98, 0xBEC2CA, 0xDCDEE4))
        Conjunto.SERPE -> Fecho(2, false, intArrayOf(0x1C5C58, 0x328278, 0x5AAC9A, 0x84CCB8), crista = 0x664A8E)
        Conjunto.CACADOR -> Fecho(2, true, intArrayOf(0x302A32, 0x463E48, 0x605662, 0x7A7080))
        Conjunto.NOMADE -> Fecho(3, true, intArrayOf(0x9E7C4C, 0xC8A672, 0xE6CC98, 0xF4E4BC))
        Conjunto.ORACULO -> Fecho(4, true, intArrayOf(0x82B2D8, 0xBCDAF0, 0xECF6FE, 0xFFFFFF))
        Conjunto.CREPUSCULO -> Fecho(3, true, intArrayOf(0x302A32, 0x463E48, 0x605662, 0x7A7080))
        else -> null
    }

    private fun fechar(peca: Peca, f: Fecho): Peca {
        val s = peca.sprite
        val img = Imagem(s.largura, s.altura)
        for (y in 0 until s.altura) for (x in 0 until s.largura) img[x, y] = s[x, y]
        val rampa = IntArray(f.rampa.size) { Cor.rgb(f.rampa[it]) }
        for (y in f.desde until s.altura) {
            val cheios = (0 until s.largura).filter { Cor.alfa(s[it, y]) != 0 }
            if (cheios.isEmpty()) continue
            val x0 = cheios.first()
            val x1 = cheios.last()
            for (x in x0..x1) {
                val lado = (x - x0) / (x1 - x0).coerceAtLeast(1).toFloat()
                val fundo = (y - f.desde) / (s.altura - f.desde).toFloat()
                val dobra = f.pano && y > f.desde + 1 && (x - x0) % 4 == 3
                val luz = 3.3f - 2.2f * lado - 1.3f * fundo - if (dobra) 0.9f else 0f
                img[x, y] = rampa[luz.toInt().coerceIn(0, rampa.lastIndex)]
            }
        }
        // A crista desce pelo meio, mais escura do lado da sombra.
        if (f.crista != null) {
            val meio = s.largura / 2
            val cor = Cor.rgb(f.crista)
            for (y in f.desde - 1 until minOf(f.desde + 5, s.altura)) {
                if (Cor.alfa(img[meio - 1, y]) != 0) img[meio - 1, y] = cor
                if (Cor.alfa(img[meio, y]) != 0) img[meio, y] = Cor.misturar(cor, Cor.rgb(0x101020), 0.35f)
            }
        }
        return Peca(peca.x, peca.y, Sprite.de(img))
    }
}
