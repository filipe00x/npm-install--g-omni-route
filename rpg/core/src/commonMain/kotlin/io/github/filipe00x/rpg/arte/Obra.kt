package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * As cores de uma construção de pedra: a [pedra] e o [telhado] vão do tom escuro ao claro, o [detalhe] é o metal
 * dos enfeites (escuro, médio, claro) e a [luz], o que brilha nas janelas.
 */
internal class Alvenaria(val pedra: List<Int>, val telhado: List<Int>, val detalhe: List<Int>, val luz: Int, val vao: Int = Cor.rgb(0x14101C))

/**
 * A caixa de ferramentas de pedreiro: paredes de blocos, torres redondas, ameias, telhados em cone, arcos, janelas e
 * estandartes. As muralhas de Valcoroa e os castelos dos demônios saem daqui, cada um com as suas cores. A luz
 * vem sempre do alto à esquerda.
 */
internal object Obra {
    fun cores(vararg c: Int): List<Int> = c.map { Cor.rgb(it) }

    val VALCOROA = Alvenaria(
        cores(0x5C6072, 0x8A90A2, 0xB4BAC6, 0xD8DCE0, 0xF4F4EE), cores(0x1C2C58, 0x2C4684, 0x4468B0, 0x74A0DC),
        listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3), Cor.rgb(0xFFE498),
    )
    val MARMORE = Alvenaria(
        cores(0x7C7486, 0xAEA6B0, 0xD6D0CE, 0xF0ECE2, 0xFFFFF8), cores(0x7E5410, 0xB4801C, 0xE4B038, 0xFFE084),
        listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3), Cor.rgb(0xFFF0B8),
    )
    val FERRUGEM = Alvenaria(
        cores(0x2C2428, 0x4A3E40, 0x6C5E5A, 0x948478, 0xB8A896), cores(0x3C1C14, 0x6C3018, 0x9C4C20, 0xC87838),
        cores(0x4A2414, 0x8C4418, 0xC87030, 0xF0A860), Cor.rgb(0xF0A050),
    )
    val ANAO = Alvenaria(
        cores(0x2A2C38, 0x464A5A, 0x686E7E, 0x9098A4, 0xBCC2C8), cores(0x24303C, 0x3A5060, 0x587886, 0x88A8B0),
        cores(0x6A3A10, 0xA8641C, 0xE09834, 0xFFD078), Cor.rgb(0xFFB850),
    )
    val ESCARLATE = Alvenaria(
        cores(0x1E1218, 0x3A2028, 0x5A303A, 0x7E4850, 0xA46C6C), cores(0x3C0810, 0x6C1018, 0xA02028, 0xD84C40),
        cores(0x2A2428, 0x54484C, 0x8C7C78, 0xC8B8A8), Cor.rgb(0xFF5030),
    )
    val AFUNDADO = Alvenaria(
        cores(0x14282C, 0x264644, 0x3E6A5C, 0x68927A, 0x9CBC9C), cores(0x182C1C, 0x2C4C28, 0x4C7434, 0x80A44C),
        cores(0x34301C, 0x6C6030, 0xA89848, 0xDCD488), Cor.rgb(0xA0F080),
    )
    val DOURADO = Alvenaria(
        cores(0x5C3608, 0x98620F, 0xD09A20, 0xF4CC48, 0xFFF0A8), cores(0x0C3C3C, 0x146060, 0x209088, 0x58C8B0),
        cores(0x7E5410, 0xC08E1C, 0xF0C434, 0xFFEC9C), Cor.rgb(0x78F0D8),
    )
    val OBSIDIANA = Alvenaria(
        cores(0x0E0A18, 0x1E1830, 0x342A4E, 0x54467A, 0x8A7CB4), cores(0x180C30, 0x301858, 0x4E2C88, 0x8058C8),
        cores(0x402878, 0x7048B8, 0xA888F0, 0xE8D8FF), Cor.rgb(0xC8A0FF),
    )
    val ECLIPSE = Alvenaria(
        cores(0x0C080C, 0x201418, 0x382428, 0x5A3C3C, 0x886058), cores(0x200408, 0x480810, 0x801420, 0xC83830),
        cores(0x5C3608, 0x98620F, 0xD09A20, 0xF4CC48), Cor.rgb(0xFF7030),
    )
    val GELO = Alvenaria(
        cores(0x3C6494, 0x6C9CC8, 0xA0CCE8, 0xD4F0FC, 0xFFFFFF), cores(0x2C4C8C, 0x4878BC, 0x7CB0E4, 0xC0E4FC),
        cores(0x7898C8, 0xA8C8E8, 0xD8F0FC, 0xFFFFFF), Cor.rgb(0xE8FCFF), Cor.rgb(0x1C3460),
    )
    val ELFICA = Alvenaria(
        cores(0x54506C, 0x807C98, 0xB0ACC0, 0xD8D4DC, 0xF8F4F0), cores(0x3C2C5C, 0x5C4888, 0x886CB8, 0xBCA0E0),
        cores(0x4C7C74, 0x74B0A0, 0xACDCC8, 0xE4FCF0), Cor.rgb(0xD0B8FF),
    )
    val CINZA = Alvenaria(
        cores(0x1C1A20, 0x34323C, 0x54525C, 0x7A7880, 0xA6A4A4), cores(0x2A1C1C, 0x4A302C, 0x704840, 0x9C6C5C),
        cores(0x3C3438, 0x6C6064, 0xA0989A, 0xD4CCC8), Cor.rgb(0xFF9040),
    )

    /** O tom do bloco que cobre ([x], [y]): fiadas de [fiada] pixels, juntas desencontradas, cada bloco um pouco diferente. */
    private fun bloco(cores: List<Int>, luz: Float, x: Int, y: Int, bloco: Int, fiada: Int, semente: Int): Int {
        val linha = if (y >= 0) y / fiada else (y - fiada + 1) / fiada
        val desloca = if (linha and 1 == 0) 0 else bloco / 2
        val coluna = (x + desloca + 4096) / bloco
        val dentroX = (x + desloca + 4096) % bloco
        val dentroY = y - linha * fiada
        val variacao = (ruido(coluna, linha, semente) % 100) / 100f * 0.16f - 0.08f
        val v = luz + variacao
        return when {
            // A junta, escura; a quina de cima, clara.
            dentroY == fiada - 1 || dentroX == bloco - 1 -> tomDaRampa(cores, v - 0.24f, x, y, pontilhado = false)
            dentroY == 0 -> tomDaRampa(cores, v + 0.14f, x, y, pontilhado = false)
            else -> tomDaRampa(cores, v, x, y, pontilhado = false)
        }
    }

    /** Uma parede reta de blocos, clara à esquerda e escura à direita. */
    fun parede(p: Pincel, x: Int, y: Int, w: Int, h: Int, a: Alvenaria, luz: Float = 0.62f, semente: Int = 7, bloco: Int = 8, fiada: Int = 5) {
        for (yy in 0 until h) for (xx in 0 until w) {
            val v = luz - 0.1f * xx / w - 0.06f * yy / h
            p.ponto(x + xx, y + yy, bloco(a.pedra, v, xx, yy, bloco, fiada, semente))
        }
        p.linhaV(x, y, h, tomDaRampa(a.pedra, luz + 0.2f, 0, 0, false))
        p.linhaV(x + w - 1, y, h, tomDaRampa(a.pedra, luz - 0.4f, 0, 0, false))
    }

    /** Uma torre redonda: a mesma parede, com a luz correndo em volta dela. */
    fun torre(p: Pincel, x: Int, y: Int, w: Int, h: Int, a: Alvenaria, semente: Int = 9, bloco: Int = 7, fiada: Int = 5) {
        for (xx in 0 until w) {
            val n = (xx + 0.5f) / w * 2f - 1f
            // A normal de um cilindro com a luz vindo de cima à esquerda.
            val v = 0.62f - 0.42f * n - 0.2f * (1f - sqrt(1f - n * n))
            for (yy in 0 until h) p.ponto(x + xx, y + yy, bloco(a.pedra, v - 0.05f * yy / h, xx, yy, bloco, fiada, semente))
        }
    }

    /** As ameias em cima de uma parede que começa em ([x], [y]): dentes de [dente] pixels. */
    fun ameias(p: Pincel, x: Int, y: Int, w: Int, a: Alvenaria, dente: Int = 4, altura: Int = 4) {
        val claro = a.pedra[a.pedra.size - 2]
        val medio = a.pedra[a.pedra.size - 3]
        val escuro = a.pedra[1]
        p.retangulo(x - 1, y, w + 2, 3, medio)
        p.linhaH(x - 1, y, w + 2, claro)
        p.linhaH(x - 1, y + 3, w + 2, escuro)
        var xx = x - 1
        while (xx < x + w + 1) {
            val larg = minOf(dente, x + w + 1 - xx)
            p.retangulo(xx, y - altura, larg, altura, medio)
            p.linhaH(xx, y - altura, larg, a.pedra.last())
            p.linhaV(xx, y - altura, altura, claro)
            if (larg > 1) p.linhaV(xx + larg - 1, y - altura + 1, altura - 1, escuro)
            xx += dente * 2 - 1
        }
    }

    /** Um telhado em cone, com fiadas de telha e a bola na ponta. */
    fun cone(p: Pincel, cx: Float, topo: Int, base: Int, meia: Float, a: Alvenaria, curva: Float = 1.15f) {
        val h = (base - topo).toFloat()
        for (y in topo until base) {
            val f = (y - topo + 1) / h
            val m = meia * f.pow(curva)
            val x0 = (cx - m).toInt()
            val x1 = (cx + m).toInt()
            for (x in x0..x1) {
                val n = if (m < 0.5f) 0f else ((x + 0.5f - cx) / m).coerceIn(-1f, 1f)
                val telha = if ((y - topo) % 4 == 3) -0.16f else if ((x + (y - topo) / 4 * 2) % 4 == 0) -0.08f else 0f
                p.ponto(x, y, tomDaRampa(a.telhado, 0.66f - 0.5f * n + telha, x, y))
            }
        }
        p.linhaH((cx - meia).toInt(), base - 1, (2 * meia).toInt() + 1, a.telhado[0])
        p.ponto(cx.toInt(), topo - 1, a.detalhe[2])
        p.ponto(cx.toInt(), topo - 2, a.detalhe.last())
    }

    /** O vão de uma porta em arco, de [w]×[h], com a base em [base] e a moldura de pedra. [cor] pinta cada pixel de dentro. */
    fun arco(p: Pincel, cx: Int, base: Int, w: Int, h: Int, a: Alvenaria, ogiva: Boolean = false, cor: (Int, Int) -> Int = { _, _ -> a.vao }) {
        val meia = w / 2f
        for (y in base - h - 2 until base) for (x in cx - w / 2 - 2..cx + w / 2 + 1) {
            val dx = abs(x + 0.5f - cx)
            val alto = base - y
            fun dentro(m: Float, topo: Float): Boolean {
                if (dx > m) return false
                val reto = topo - m
                if (alto <= reto) return true
                val dy = alto - reto
                return if (ogiva) dy / m + (dx / m) * (dx / m) <= 1.15f else dx * dx + dy * dy <= m * m
            }
            when {
                dentro(meia, h.toFloat()) -> p.ponto(x, y, cor(x, y))
                dentro(meia + 2f, h + 2f) -> p.ponto(x, y, if (x < cx) a.pedra.last() else a.pedra[a.pedra.size - 3])
            }
        }
    }

    /** Uma porta de madeira com ferragens dentro de um [arco]. */
    fun porta(p: Pincel, cx: Int, base: Int, w: Int, h: Int, a: Alvenaria, madeira: List<Int> = MADEIRA, ogiva: Boolean = false) {
        arco(p, cx, base, w, h, a, ogiva) { x, y ->
            when {
                x == cx -> madeira[0]
                (base - y) % 7 == 3 -> a.detalhe[0]
                (x - cx + 64) % 4 == 0 -> madeira[1]
                x < cx -> madeira[3]
                else -> madeira[2]
            }
        }
        p.ponto(cx - 2, base - h / 3, a.detalhe[2])
        p.ponto(cx + 1, base - h / 3, a.detalhe[2])
    }

    private val MADEIRA = listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3)

    /** Uma janela comprida em arco, acesa ou escura. */
    fun janela(p: Pincel, cx: Int, y: Int, w: Int, h: Int, a: Alvenaria, acesa: Boolean = true) {
        val x = cx - w / 2
        val fundo = if (acesa) a.luz else a.vao
        p.retangulo(x - 1, y, w + 2, h + 1, a.pedra[1])
        p.linhaH(x, y - 1, w, a.pedra[1])
        p.retangulo(x, y + 1, w, h - 1, fundo)
        if (w > 2) p.linhaH(x + 1, y, w - 2, fundo) else p.linhaH(x, y, w, fundo)
        if (acesa) {
            p.linhaV(x, y + 1, h - 1, Cor.misturar(fundo, Paleta.BRANCO, 0.5f))
            p.linhaV(x + w - 1, y + 1, h - 1, Cor.misturar(fundo, a.telhado[2], 0.45f))
        }
        p.linhaH(x - 1, y + h, w + 2, a.pedra.last())
    }

    /** Um pano pendurado, com as pontas em bico; [emblema] pinta o meio. */
    fun estandarte(p: Pincel, x: Int, y: Int, w: Int, h: Int, pano: List<Int>, emblema: ((Pincel, Int, Int) -> Unit)? = null) {
        for (yy in 0 until h) for (xx in 0 until w) {
            val bico = abs(xx + 0.5f - w / 2f) / (w / 2f)
            // A ponta: um V invertido no meio.
            if (yy >= h - w / 2 && yy - (h - w / 2) > bico * (w / 2)) continue
            val dobra = if ((xx + yy / 6) % 4 == 0) -0.18f else if ((xx + yy / 6) % 4 == 2) 0.14f else 0f
            p.ponto(x + xx, y + yy, tomDaRampa(pano, 0.6f - 0.12f * xx / w + dobra, x + xx, y + yy, pontilhado = false))
        }
        p.linhaH(x - 1, y - 1, w + 2, Paleta.OURO1)
        p.ponto(x - 1, y - 1, Paleta.OURO3)
        emblema?.invoke(p, x + w / 2, y + h / 2 - 1)
    }

    /** Um sprite com contorno e sombra no pé. */
    fun peca(w: Int, h: Int, sombra: Boolean = true, contorno: Int = Paleta.CONTORNO, desenho: (Pincel) -> Unit): Sprite {
        val img = Imagem(w, h)
        desenho(Pincel(img))
        contornar(img, contorno)
        if (sombra) Objetos.sombra(img, w / 2, h - 2, w / 2 - 1, 2)
        return Sprite.de(img)
    }
}
