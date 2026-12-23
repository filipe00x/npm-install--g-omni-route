package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Os marcos: os desenhos grandes que só existem num lugar do mundo e que o jogador reconhece de longe (o
 * carvalho que fala, o santuário quebrado, a boca do ninho). A luz vem do alto à esquerda e a base fica na
 * última linha, como em [Objetos] e [Natureza].
 */
object Marcos {
    private fun cores(vararg c: Int) = c.map { Cor.rgb(it) }

    private val CASCA = cores(0x2A1E1C, 0x4A3628, 0x6E523A, 0x967452, 0xBE9C72)
    private val COPA = cores(0x123A34, 0x1E5A44, 0x327C52, 0x58A464, 0x94CC80)
    private val MUSGO = cores(0x2C5A34, 0x4A8444, 0x78B058, 0xB0D884)
    private val PEDRA = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)
    private val PEDRA_VELHA = cores(0x34423E, 0x586A62, 0x84968A, 0xB8C4B2)
    private val FIO = cores(0x7880A0, 0xA8B0CC, 0xD8DCEC, 0xFFFFFF)
    private val FOGO = cores(0xB42C10, 0xF06A18, 0xFFC040, 0xFFF4B0)
    private val ESCURO = Cor.rgb(0x100A16)

    // ---- Bosque dos Sussurros -----------------------------------------------------------------------------

    /**
     * A Vovó Carvalha, 112×116, num canteiro de 4×4 tiles: o tronco largo com o rosto enrugado (os olhos meio
     * fechados, o nariz de nó, a boca de casca), o xale de musgo, a copa enorme e as raízes que entram no chão.
     */
    val CARVALHA: Sprite by lazy {
        val img = Imagem(112, 116)
        val p = Pincel(img)
        // As raízes, dos dois lados, por baixo do tronco.
        for ((x0, x1, y) in listOf(Triple(40, 14, 110), Triple(46, 24, 114), Triple(72, 98, 110), Triple(66, 88, 114), Triple(56, 58, 115))) {
            for (k in 0 until 5) {
                val cor = CASCA[(3 - k).coerceIn(0, 3)]
                p.linha(x0, 98 + k, (x0 + x1) / 2, 105 + k, cor)
                p.linha((x0 + x1) / 2, 105 + k, x1, y - 2 + k / 2, cor)
            }
        }
        // O tronco: largo embaixo, apertado no meio, abrindo para os galhos.
        for (y in 40..110) {
            val f = (y - 40) / 70f
            val meia = 17f + 5f * abs(f - 0.35f) * 2f + (if (f > 0.75f) (f - 0.75f) * 34f else 0f)
            val x0 = (56 - meia).toInt()
            val x1 = (56 + meia).toInt()
            for (x in x0..x1) {
                val n = (x - 56) / meia
                val sulco = if ((x * 5 + ruido(x, y / 9, 401) % 5) % 9 == 0) -0.22f else 0f
                val luz = 0.72f - n * 0.42f - n * n * 0.25f + sulco
                p.ponto(x, y, tomDaRampa(CASCA, luz, x, y))
            }
        }
        // O rosto. As sobrancelhas de musgo.
        for ((x0, x1, dy) in listOf(Triple(40, 52, -1), Triple(60, 72, 1))) {
            for (x in x0..x1) {
                // Mais altas no meio: a cara de quem se preocupa com os netos.
                val y = 67 + (if (dy > 0) (x - x0) / 4 else (x1 - x) / 4)
                p.ponto(x, y - 1, MUSGO[3])
                p.ponto(x, y, MUSGO[2])
                p.ponto(x, y + 1, MUSGO[1])
                if (x % 3 == 0) p.ponto(x, y + 2, MUSGO[0])
            }
        }
        // Os olhos: redondos e mansos, com a pálpebra caída de sono e uma luz verde lá dentro.
        for (cx in listOf(46, 66)) {
            p.elipseCheia(cx, 76, 6, 5, CASCA[0])
            p.elipseCheia(cx, 77, 4, 3, ESCURO)
            p.circuloCheio(cx, 78, 2, Cor.rgb(0x8CD470))
            p.ponto(cx - 1, 77, Cor.rgb(0xF0FFD0))
            p.ponto(cx, 78, Cor.rgb(0x2C5A34))
            // A pálpebra de cima, em arco, e a bolsa embaixo.
            for (x in cx - 6..cx + 6) {
                val dy = (x - cx) * (x - cx) / 14
                p.ponto(x, 73 + dy, CASCA[3])
                p.ponto(x, 74 + dy, CASCA[2])
                if (abs(x - cx) < 5) p.ponto(x, 75 + dy / 2, CASCA[1])
                if (abs(x - cx) < 6) p.ponto(x, 83 - dy, CASCA[1])
            }
        }
        // O nariz, um nó da madeira.
        p.esfera(56f, 82f, 4.5f, 6f, CASCA.subList(1, 5), brilho = 0.05f)
        p.ponto(54, 86, CASCA[0])
        p.ponto(58, 86, CASCA[0])
        // A boca: um sorriso pequeno e torto, sem dentes, e as bochechas de musgo rosado.
        for (x in 47..65) {
            val y = 95 - (abs(x - 56) * abs(x - 56)) / 26
            p.ponto(x, y, ESCURO)
            p.ponto(x, y + 1, CASCA[0])
            if (x in 51..61) p.ponto(x, y + 2, CASCA[3])
        }
        for (cx in listOf(39, 73)) {
            p.elipseCheia(cx, 88, 3, 2, Cor.rgb(0xB8685C))
            p.ponto(cx - 1, 87, Cor.rgb(0xE09888))
        }
        // O xale de musgo nos ombros e as orelhas-de-pau no tronco.
        for (x in 34..78) {
            val y = 100 + abs(x - 56) / 6 + ruido(x, 7, 402) % 3
            for (k in 0..(3 + ruido(x, 8, 402) % 4)) p.ponto(x, y + k, MUSGO[(3 - k / 2).coerceIn(0, 3)])
        }
        for ((x, y, d) in listOf(Triple(75, 62, 1), Triple(77, 66, 1), Triple(35, 90, -1))) {
            p.elipseCheia(x, y, 4, 2, Cor.rgb(0xC87C40))
            p.linhaH(x - 3, y - 1, 6, Cor.rgb(0xF0B878))
            p.ponto(x + 3 * d, y + 1, Cor.rgb(0x7C4420))
        }
        // Os galhos grossos.
        for ((x, y) in listOf(16 to 40, 96 to 38, 30 to 22, 82 to 20)) {
            for (k in -2..2) p.linha(56 + k, 50, x + k, y, CASCA[if (k < 0) 2 else 1])
        }
        // A copa: nuvens de folhas, das do fundo às da frente.
        for ((x, y, r) in listOf(
            Triple(20f, 34f, 17f), Triple(92f, 34f, 17f), Triple(36f, 20f, 18f), Triple(76f, 19f, 18f), Triple(56f, 15f, 19f),
            Triple(12f, 42f, 10f), Triple(100f, 42f, 10f), Triple(40f, 36f, 16f), Triple(72f, 36f, 16f), Triple(56f, 32f, 17f),
            Triple(28f, 48f, 11f), Triple(84f, 48f, 11f),
        )) {
            p.esfera(x, y, r, r * 0.78f, COPA, brilho = (30f - y) / 220f)
        }
        // Luzinhas entre as folhas: as vozes guardadas.
        for ((x, y) in listOf(18 to 30, 34 to 14, 50 to 24, 62 to 8, 80 to 28, 94 to 34, 40 to 44, 72 to 44, 28 to 40, 86 to 14)) {
            p.ponto(x, y, Cor.rgb(0xFFF4B0))
            p.ponto(x - 1, y, Cor.rgb(0xF0C858))
            p.ponto(x + 1, y, Cor.rgb(0xF0C858))
            p.ponto(x, y - 1, Cor.rgb(0xF0C858))
            p.ponto(x, y + 1, Cor.rgb(0xF0C858))
        }
        contornar(img, Cor.rgb(0x0E1A18))
        Objetos.sombra(img, 56, 112, 44, 3, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    private val carvalhas = arrayOfNulls<Sprite>(4)

    /** A Vovó Carvalha no meio de uma fala: com a boca aberta, com os olhos fechados, ou os dois. */
    fun carvalha(bocaAberta: Boolean, olhosFechados: Boolean): Sprite {
        if (!bocaAberta && !olhosFechados) return CARVALHA
        val i = (if (bocaAberta) 1 else 0) + (if (olhosFechados) 2 else 0)
        carvalhas[i]?.let { return it }
        val img = Imagem(CARVALHA.largura, CARVALHA.altura)
        CARVALHA.pixels.copyInto(img.pixels)
        val p = Pincel(img)
        if (olhosFechados) for (cx in listOf(46, 66)) {
            for (y in 74..81) for (x in cx - 5..cx + 5) if (abs(x - cx) * 2 + abs(y - 77) * 2 < 13) p.ponto(x, y, CASCA[if (y < 77) 3 else 2])
            for (x in cx - 5..cx + 5) p.ponto(x, 79 - (x - cx) * (x - cx) / 14, CASCA[0])
        }
        if (bocaAberta) {
            p.elipseCheia(56, 96, 7, 3, CASCA[0])
            p.elipseCheia(56, 96, 5, 2, ESCURO)
            p.linhaH(53, 98, 7, Cor.rgb(0x7C3C30))
            p.linhaH(52, 100, 9, CASCA[3])
        }
        return Sprite.de(img).also { carvalhas[i] = it }
    }

    /**
     * O santuário quebrado, 48×56 (3×2 tiles): a estátua da Senhora da Aurora num nicho de pedra coberto de
     * musgo. Alguém riscou os olhos dela.
     */
    val SANTUARIO: Sprite by lazy {
        val img = Imagem(48, 58)
        val p = Pincel(img)
        val t = PEDRA_VELHA
        // A base em degraus.
        p.retangulo(2, 48, 44, 8, t[1])
        p.linhaH(2, 48, 44, t[3])
        p.linhaH(2, 55, 44, t[0])
        p.retangulo(6, 43, 36, 5, t[2])
        p.linhaH(6, 43, 36, t[3])
        for (x in listOf(12, 24, 35)) p.linhaV(x, 49, 6, t[0])
        // As colunas e o arco: a da direita quebrou.
        p.retangulo(7, 14, 6, 29, t[2])
        p.linhaV(7, 14, 29, t[3])
        p.linhaV(12, 14, 29, t[0])
        p.retangulo(35, 26, 6, 17, t[2])
        p.linhaV(35, 26, 17, t[3])
        p.linhaV(40, 26, 17, t[0])
        for ((x, y) in listOf(36 to 25, 38 to 24, 39 to 25)) p.ponto(x, y, t[2])
        for (x in 5..28) {
            val y = 12 - (6f * sin((x - 5) / 38f * PI.toFloat())).toInt()
            p.linhaV(x, y - 3, 5, t[if (x < 16) 3 else 2])
            p.ponto(x, y + 2, t[0])
        }
        // O fundo do nicho.
        for (y in 14..42) for (x in 13..34) if (Cor.alfa(img[x, y]) == 0 && y > 12 + abs(x - 20) / 3) p.ponto(x, y, tomDaRampa(t, 0.16f, x, y))
        // A estátua: o manto, as mãos juntas, a cabeça inclinada com a auréola partida.
        for (y in 24..42) {
            val meia = 4 + (y - 24) / 4
            for (x in 24 - meia..24 + meia) p.ponto(x, y, tomDaRampa(t, 0.85f - (x - 24 + meia) / (2f * meia + 1) * 0.7f, x, y))
        }
        p.linha(24, 26, 21, 42, t[1])
        p.linha(26, 27, 28, 42, t[0])
        p.esfera(24f, 19f, 4.5f, 5f, t, brilho = 0.1f)
        p.retangulo(22, 27, 4, 3, t[3])
        for (a in 0 until 14) {
            if (a in 9..11) continue // o pedaço que caiu
            val g = PI.toFloat() + a / 13f * PI.toFloat()
            p.ponto(24 + (cos(g) * 8f).toInt(), 18 + (sin(g) * 9f).toInt(), t[3])
        }
        // Os olhos riscados: dois cortes fundos.
        for (k in 0..1) {
            p.linha(20, 18 + k * 2, 28, 20 - k, ESCURO)
        }
        p.linha(21, 21, 27, 17, ESCURO)
        // O musgo e uma trepadeira com flores.
        for (x in 2..45) if (ruido(x, 3, 403) % 5 < 2) {
            p.ponto(x, 47, MUSGO[2])
            p.ponto(x, 48, MUSGO[1])
        }
        for (y in 6..34) {
            val x = 9 + (sin(y / 4f) * 2.5f).toInt()
            p.ponto(x, y, MUSGO[1])
            if (y % 3 == 0) p.ponto(x + 1, y, MUSGO[2])
            if (y % 9 == 0) p.ponto(x - 1, y, Cor.rgb(0xD8A8F0))
        }
        contornar(img, Cor.rgb(0x18201E))
        Objetos.sombra(img, 24, 56, 21, 1, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    /**
     * A boca do Ninho da Tecelã, 64×52 (4×2 tiles): um buraco entre as raízes de uma árvore morta, forrado de
     * teia, com casulos pendurados e olhos lá dentro.
     */
    val BOCA_DO_NINHO: Sprite by lazy {
        val t = cores(0x1C1628, 0x34283E, 0x54445C, 0x7E6A82)
        val img = Imagem(64, 54)
        val p = Pincel(img)
        // O monte de terra e raízes.
        p.esfera(32f, 34f, 31f, 20f, t, brilho = -0.1f)
        p.esfera(12f, 38f, 12f, 14f, t)
        p.esfera(52f, 38f, 12f, 14f, t, brilho = -0.12f)
        for ((x0, y0, x1, y1) in listOf(listOf(20, 12, 4, 46), listOf(44, 12, 60, 46), listOf(28, 10, 14, 50), listOf(38, 10, 50, 50))) {
            for (k in 0..3) p.linha(x0 + k, y0, x1 + k, y1, t[(3 - k).coerceIn(0, 3)])
        }
        // O toco da árvore morta em cima, com galhos tortos.
        for (y in 2..16) {
            val meia = 9 + y / 4
            for (x in 32 - meia..32 + meia) p.ponto(x, y, tomDaRampa(t, 0.8f - (x - 32 + meia) / (2f * meia) * 0.7f, x, y))
        }
        p.linha(24, 6, 12, 0, t[2])
        p.linha(24, 7, 12, 1, t[1])
        p.linha(41, 7, 53, 2, t[1])
        // A boca, com o roxo do fundo.
        p.elipseCheia(32, 42, 15, 17, ESCURO)
        p.retangulo(17, 42, 31, 12, ESCURO)
        p.elipseCheia(32, 47, 9, 7, Cor.rgb(0x241636))
        // Oito olhos no escuro.
        for ((x, y) in listOf(27 to 40, 30 to 38, 34 to 38, 37 to 40, 29 to 43, 35 to 43)) p.ponto(x, y, Cor.rgb(0xC070F0))
        p.ponto(30, 38, Cor.rgb(0xF0C8FF))
        p.ponto(34, 38, Cor.rgb(0xF0C8FF))
        // As teias, de lado a lado da boca, e dois casulos.
        for ((x0, y0, x1, y1) in listOf(
            listOf(17, 36, 40, 27), listOf(18, 46, 30, 26), listOf(47, 36, 28, 26), listOf(46, 48, 36, 26), listOf(17, 52, 24, 30), listOf(47, 53, 42, 29),
        )) p.linha(x0, y0, x1, y1, FIO[1])
        for ((x0, y0, x1, y1) in listOf(listOf(19, 34, 23, 38), listOf(45, 34, 41, 38), listOf(22, 30, 26, 33), listOf(42, 30, 38, 33))) p.linha(x0, y0, x1, y1, FIO[2])
        for ((x, y, r) in listOf(Triple(8, 30, 3), Triple(56, 28, 4))) {
            p.linhaV(x, y - r - 6, 6, FIO[1])
            p.esfera(x + 0.5f, y + 1f, r.toFloat(), r * 1.7f, FIO)
            p.linha(x - r, y, x + r, y + 2, FIO[0])
        }
        contornar(img, Cor.rgb(0x0E0A14))
        Sprite.de(img)
    }

    /** A teia grande da câmara da Tecelã, no chão, 128×96 (8×6 tiles): o lugar da luta. */
    val TEIA_GIGANTE: Sprite by lazy {
        val fio = Cor.comAlfa(FIO[2], 170)
        val fraco = Cor.comAlfa(FIO[1], 120)
        val img = Imagem(128, 96)
        val p = Pincel(img)
        val raios = 14
        for (a in 0 until raios) {
            val g = a * 2f * PI.toFloat() / raios + 0.1f
            p.linha(64, 48, 64 + (cos(g) * 62f).toInt(), 48 + (sin(g) * 46f).toInt(), fraco)
            for ((i, r) in listOf(8f, 16f, 25f, 35f, 46f, 57f).withIndex()) {
                val h = (a + 1) * 2f * PI.toFloat() / raios + 0.1f
                val x0 = 64 + cos(g) * r
                val y0 = 48 + sin(g) * r * 0.74f
                val x1 = 64 + cos(h) * r
                val y1 = 48 + sin(h) * r * 0.74f
                // Um fio arrebentado aqui e ali; os outros cedem para o meio.
                if ((a * 7 + i * 3) % 17 == 0) continue
                val mx = 64 + cos((g + h) / 2f) * r * 0.9f
                val my = 48 + sin((g + h) / 2f) * r * 0.9f * 0.74f
                p.linha(x0.toInt(), y0.toInt(), mx.toInt(), my.toInt(), fio)
                p.linha(mx.toInt(), my.toInt(), x1.toInt(), y1.toInt(), fio)
            }
        }
        for ((x, y) in listOf(40 to 30, 84 to 66, 92 to 34, 30 to 62, 70 to 20)) {
            p.ponto(x, y, FIO[3])
            p.ponto(x + 1, y, FIO[3])
        }
        Sprite.de(img)
    }

    /** Toco de árvore cortada, 16×16, com os anéis à mostra. */
    val TOCO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(3, 7, 10, 7, CASCA[2])
        p.linhaV(3, 7, 7, CASCA[3])
        p.linhaV(12, 7, 7, CASCA[0])
        p.linhaV(10, 9, 5, CASCA[1])
        p.linhaH(1, 13, 14, CASCA[1])
        p.elipseCheia(8, 7, 5, 3, Cor.rgb(0xD8B480))
        p.elipseCheia(8, 7, 3, 1, Cor.rgb(0xB48C5C))
        p.ponto(8, 7, Cor.rgb(0x7C5434))
        p.linha(8, 7, 12, 6, Cor.rgb(0xB48C5C))
        p.ponto(4, 12, MUSGO[2])
        p.ponto(5, 13, MUSGO[1])
        contornar(img, CASCA[0])
        Objetos.sombra(img, 8, 15, 6, 1, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    /** Pilha de lenha cortada, 32×22 (2×1 tiles). */
    val LENHA: Sprite by lazy {
        val img = Imagem(32, 24)
        val p = Pincel(img)
        for ((x, y) in listOf(5 to 18, 12 to 18, 19 to 18, 26 to 18, 8 to 12, 15 to 12, 22 to 12, 12 to 6, 19 to 6)) {
            p.circuloCheio(x, y, 3, CASCA[1])
            p.circuloCheio(x, y, 2, Cor.rgb(0xD8B480))
            p.ponto(x, y, Cor.rgb(0x8C6440))
            p.ponto(x - 1, y - 1, Cor.rgb(0xF0D4A4))
        }
        contornar(img, CASCA[0])
        Objetos.sombra(img, 16, 22, 13, 1, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    /** A estrada fechada por teias, 48×56 (1×3 tiles em pé, com sobra dos lados): some quando a Tecelã cai. */
    val TEIAS_NA_ESTRADA: Sprite by lazy {
        val img = Imagem(48, 64)
        val p = Pincel(img)
        // Dois troncos nas pontas e a teia grande no meio.
        for ((y0, y1) in listOf(0 to 14, 50 to 63)) {
            p.retangulo(20, y0, 7, y1 - y0, CASCA[1])
            p.linhaV(21, y0, y1 - y0, CASCA[3])
            p.linhaV(26, y0, y1 - y0, CASCA[0])
        }
        val cx = 24
        val cy = 33
        for (a in 0 until 12) {
            val g = a * PI.toFloat() / 6f
            p.linha(cx, cy, cx + (cos(g) * 20f).toInt(), cy + (sin(g) * 28f).toInt(), FIO[1])
            for (r in listOf(5f, 10f, 15f, 19f)) {
                val h = (a + 1) * PI.toFloat() / 6f
                p.linha(
                    cx + (cos(g) * r).toInt(), cy + (sin(g) * r * 1.4f).toInt(),
                    cx + (cos(h) * r).toInt(), cy + (sin(h) * r * 1.4f).toInt(), FIO[if (r > 12f) 2 else 1],
                )
            }
        }
        for ((x, y) in listOf(14 to 24, 33 to 41, 28 to 22, 17 to 44)) {
            p.ponto(x, y, FIO[3])
            p.ponto(x + 1, y, FIO[3])
        }
        p.esfera(32f, 26f, 3f, 5f, FIO)
        Sprite.de(img)
    }

    // ---- Para todo lugar ------------------------------------------------------------------------------------

    /** Fogueira de acampamento, 32×22 (2×1 tiles): as toras em roda, as pedras e o fogo. */
    val FOGUEIRA: Sprite by lazy {
        val img = Imagem(32, 26)
        val p = Pincel(img)
        for ((x, y) in listOf(5 to 20, 9 to 23, 15 to 24, 21 to 23, 26 to 20, 8 to 17, 23 to 17)) {
            p.esfera(x + 0.5f, y - 0.5f, 3f, 2.2f, PEDRA)
        }
        p.linha(9, 21, 22, 16, CASCA[2])
        p.linha(9, 22, 22, 17, CASCA[1])
        p.linha(22, 21, 10, 16, CASCA[3])
        p.linha(22, 22, 10, 17, CASCA[1])
        // As labaredas: três línguas.
        for ((bx, topo, meia) in listOf(Triple(12, 9, 3), Triple(20, 8, 3), Triple(16, 2, 4))) {
            for (y in topo..19) {
                val f = (y - topo) / (19f - topo)
                val w = (meia * sin(f * PI.toFloat() * 0.62f + 0.12f)).toInt().coerceAtLeast(0)
                for (x in bx - w..bx + w) {
                    val d = abs(x - bx) / (w + 0.8f)
                    p.ponto(x, y, FOGO[(3.4f - d * 2.2f - (1f - f) * 1.4f).toInt().coerceIn(0, 3)])
                }
            }
        }
        contornar(img, Cor.rgb(0x2A1410))
        Objetos.sombra(img, 16, 24, 13, 1)
        Sprite.de(img)
    }

    /** Tronco para sentar em volta da fogueira, 16×12. */
    val BANCO_DE_TORA: Sprite by lazy {
        val img = Imagem(16, 12)
        val p = Pincel(img)
        for (y in 3..9) p.linhaH(1, y, 14, CASCA[(4 - (y - 3) / 2).coerceIn(0, 4)])
        p.elipseCheia(2, 6, 1, 3, CASCA[4])
        p.ponto(2, 6, CASCA[1])
        contornar(img, CASCA[0])
        Sprite.de(img)
    }

    /** Lampião num poste, 16×32: a luz das ruas das cidades. */
    val LAMPIAO: Sprite by lazy {
        val img = Imagem(16, 34)
        val p = Pincel(img)
        p.retangulo(7, 10, 2, 22, Cor.rgb(0x3A3440))
        p.linhaV(7, 10, 22, Cor.rgb(0x645C6C))
        p.retangulo(5, 30, 6, 2, Cor.rgb(0x3A3440))
        p.retangulo(4, 3, 8, 8, Cor.rgb(0xFFD870))
        p.retangulo(6, 4, 4, 6, Cor.rgb(0xFFF6C8))
        p.linhaH(3, 2, 10, Cor.rgb(0x4A4450))
        p.linhaH(5, 1, 6, Cor.rgb(0x645C6C))
        p.linhaH(3, 11, 10, Cor.rgb(0x3A3440))
        p.linhaV(4, 3, 8, Cor.rgb(0x3A3440))
        p.linhaV(11, 3, 8, Cor.rgb(0x3A3440))
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 32, 4, 1)
        Sprite.de(img)
    }

    // ---- O Morro do Vigia, no Vale do Trigo ---------------------------------------------------------------

    private val TERRA = cores(0x3E2A22, 0x5E4230, 0x866244, 0xAE8860, 0xD0B084)
    private val RELVA = listOf(Paleta.GRAMA0, Paleta.GRAMA1, Paleta.GRAMA2, Paleta.GRAMA3)

    /** A cor do barranco em (x, y): terra e pedra em camadas tortas, com sulcos de chuva. */
    private fun terraDoBarranco(x: Int, y: Int, luz: Float): Int {
        val camada = (y + ruido(x / 5, 3, 611) % 3) / 5
        val sulco = if ((x * 3 + ruido(x / 2, camada, 612) % 4) % 11 == 0) -0.3f else 0f
        val pedra = (ruidoF(x / 3, y / 3, 613) - 0.5f) * 0.34f
        val beira = if ((y + ruido(x / 5, 3, 611) % 3) % 5 == 0) 0.16f else 0f
        return tomDaRampa(TERRA, luz + sulco + pedra + beira, x, y)
    }

    /** A cara de um barranco, [tiles] de largura por 2 de altura: a relva que pende da beira e a terra que desce. */
    fun barranco(tiles: Int): Sprite {
        val w = tiles * TILE
        val img = Imagem(w, 30)
        val p = Pincel(img)
        for (x in 0 until w) {
            for (y in 3 until 30) p.ponto(x, y, terraDoBarranco(x, y, 0.74f - y / 30f * 0.5f))
            val pende = 4 + ruido(x / 2, 5, 614).mod(4) + if (x % 7 == 0) 2 else 0
            for (y in 0..pende) p.ponto(x, y, RELVA[if (y == 0) 3 else if (y < 3) 2 else if (y < pende) 1 else 0])
            p.ponto(x, pende + 1, TERRA[0])
            // O pé: a sombra e uns tufos.
            p.ponto(x, 29, Cor.misturar(TERRA[0], Paleta.PRETO, 0.35f))
            if (ruido(x, 9, 615).mod(5) == 0) {
                p.ponto(x, 28, RELVA[1])
                p.ponto(x, 29, RELVA[0])
            }
        }
        return Sprite.de(img)
    }

    /** O lado do morro que cai no rio, 1×[tiles]: a beira de relva, a pedra na sombra e a espuma da água. */
    fun barrancoNoRio(tiles: Int): Sprite {
        val h = tiles * TILE
        val img = Imagem(TILE, h)
        val p = Pincel(img)
        for (y in 0 until h) {
            val beira = 2 + ruido(3, y / 2, 616).mod(3)
            val fim = 9 + ruido(4, y / 3, 617).mod(3)
            for (x in 0..fim) p.ponto(x, y, terraDoBarranco(y, x + 4, 0.46f - x / 22f))
            for (x in 0..beira) p.ponto(x, y, RELVA[if (x < 2) 2 else if (x < beira) 1 else 0])
            p.ponto(fim, y, Cor.misturar(TERRA[0], Paleta.PRETO, 0.4f))
            if (ruido(5, y / 2, 618).mod(3) != 0) p.ponto(fim + 1, y, Cor.rgb(0xC8F0F8))
        }
        return Sprite.de(img)
    }

    /**
     * O lado do morro virado para a vila, 1×[tiles]: visto quase de cima, é só um degrau fino, com a terra que pega a luz
     * da manhã e a relva que pende da beira.
     */
    fun barrancoDoOeste(tiles: Int): Sprite {
        val h = tiles * TILE
        val img = Imagem(TILE, h)
        val p = Pincel(img)
        for (y in 0 until h) {
            val pe = 1 + ruido(6, y / 4, 619).mod(2)
            val beira = 6 + ruido(7, y / 3, 620).mod(2)
            p.ponto(pe - 1, y, RELVA[0])
            for (x in pe until beira) p.ponto(x, y, terraDoBarranco(y, 18 - x, 0.9f - (beira - x) * 0.05f))
            p.ponto(beira, y, RELVA[0])
            p.ponto(beira + 1, y, RELVA[1])
            p.ponto(beira + 2, y, RELVA[3])
            if (ruido(8, y / 2, 621).mod(3) != 0) p.ponto(beira + 3, y, RELVA[3])
        }
        return Sprite.de(img)
    }

    /** Os degraus de tronco que sobem o barranco, 1×2 tiles. */
    val DEGRAUS: Sprite by lazy {
        val img = Imagem(TILE, 30)
        val p = Pincel(img)
        val tora = cores(0x4A3020, 0x78502E, 0xA87848, 0xD8AC74)
        for (y in 0 until 30) for (x in 0 until TILE) p.ponto(x, y, terraDoBarranco(x + 40, y, 0.5f - y / 90f))
        for (d in 0 until 6) {
            val y = d * 5
            for (x in 1 until TILE - 1) {
                p.ponto(x, y, tora[3])
                p.ponto(x, y + 1, tora[2])
                p.ponto(x, y + 2, tora[1])
                p.ponto(x, y + 3, tora[0])
            }
            for (x in intArrayOf(1, TILE - 2)) {
                p.ponto(x, y, tora[1])
                p.ponto(x, y + 1, tora[1])
            }
        }
        for (y in 0 until 30) {
            p.ponto(0, y, if (y < 5) RELVA[1] else TERRA[0])
            p.ponto(TILE - 1, y, if (y < 5) RELVA[1] else TERRA[0])
        }
        Sprite.de(img)
    }

    /**
     * A torre do vigia, 36×64 numa base de 2×1: quatro pernas de tronco com travessas, a escada, o parapeito, o sino
     * que ninguém toca há quarenta e cinco anos e o telhadinho de tábuas.
     */
    val TORRE_DO_VIGIA: Sprite by lazy {
        val img = Imagem(40, 64)
        val p = Pincel(img)
        val m = cores(0x3C2618, 0x64422A, 0x8E6440, 0xBC9060, 0xE0BC88)
        val t = cores(0x4A1E1C, 0x74302A, 0xA04A38, 0xC87050)
        // As pernas de trás, na sombra.
        for (x in intArrayOf(12, 26)) for (k in 0..1) p.linhaV(x + k, 30, 29, m[0])
        // As travessas em X.
        for (y in intArrayOf(36, 47)) {
            p.linha(8, y, 31, y + 10, m[1])
            p.linha(8, y + 1, 31, y + 11, m[0])
            p.linha(31, y, 8, y + 10, m[2])
            p.linha(31, y + 1, 8, y + 11, m[0])
        }
        // A escada no meio.
        for (x in intArrayOf(17, 22)) p.linhaV(x, 30, 32, m[3])
        for (y in 33..60 step 4) {
            p.linhaH(17, y, 6, m[4])
            p.linhaH(17, y + 1, 6, m[1])
        }
        // As pernas da frente, de tronco.
        for (x in intArrayOf(7, 30)) {
            p.linhaV(x, 28, 34, m[3])
            p.linhaV(x + 1, 28, 34, m[2])
            p.linhaV(x + 2, 28, 34, m[1])
        }
        // O piso e o parapeito.
        for (x in 3..36) {
            p.ponto(x, 28, m[4])
            p.ponto(x, 29, m[3])
            p.ponto(x, 30, if (x % 6 == 0) m[0] else m[2])
            p.ponto(x, 31, m[0])
        }
        for (x in 4..35) {
            p.ponto(x, 21, m[4])
            p.ponto(x, 22, m[2])
        }
        for (x in 5..35 step 5) p.linhaV(x, 22, 6, m[2])
        // Os esteios do telhado e o escuro lá dentro.
        for (y in 13..20) for (x in 8..31) p.ponto(x, y, Cor.rgb(0x20141C))
        for (x in intArrayOf(7, 31)) {
            p.linhaV(x, 12, 9, m[3])
            p.linhaV(x + 1, 12, 9, m[1])
        }
        // O sino.
        p.linhaV(19, 12, 2, m[2])
        p.elipseCheia(19, 16, 2, 2, Cor.rgb(0xC88C30))
        p.retangulo(16, 17, 7, 2, Cor.rgb(0xE8B850))
        p.linhaH(15, 19, 9, Cor.rgb(0x9C6420))
        p.ponto(18, 15, Cor.rgb(0xFFE8A0))
        p.ponto(19, 20, Cor.rgb(0x5C3810))
        // O telhado de tábuas, em duas águas, com a bandeira gasta.
        for (y in 3..12) {
            val meia = 4 + (y - 3) * 3 / 2
            for (x in 19 - meia..20 + meia) {
                val junta = (x + 40) % 5 == 0
                p.ponto(x, y, if (y == 12) t[0] else if (junta) t[0] else tomDaRampa(t, 0.95f - (x - 19 + meia) / (2.4f * meia), x, y))
            }
        }
        p.linhaV(19, 0, 4, m[1])
        for ((x, y) in listOf(20 to 0, 21 to 0, 22 to 1, 23 to 1, 20 to 1, 21 to 1, 20 to 2)) p.ponto(x, y, Cor.rgb(0xE8C050))
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 20, 62, 17, 2)
        Sprite.de(img)
    }
}
