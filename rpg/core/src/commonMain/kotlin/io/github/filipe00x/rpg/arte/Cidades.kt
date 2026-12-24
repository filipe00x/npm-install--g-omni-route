package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * As cidades grandes e a beira das estradas: as muralhas, os portões, o castelo do rei e o Grande Templo de
 * Valcoroa, as bancas do mercado, as carroças, os barris. A base de cada peça fica na última linha, e a luz vem do
 * alto à esquerda, como em [Objetos].
 */
object Cidades {
    private val MADEIRA = listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3)
    private val OURO = listOf(Paleta.OURO0, Paleta.OURO1, Paleta.OURO2, Paleta.OURO3)
    private val AZUL = Obra.cores(0x1C2C58, 0x2C4684, 0x4468B0, 0x74A0DC)
    private val VERMELHO = Obra.cores(0x5C1420, 0x9C2430, 0xD04840, 0xF08468)
    private val VERDE = Obra.cores(0x1C4430, 0x2C6C44, 0x4C9C58, 0x8CCC7C)
    private val LONA = Obra.cores(0x8C7860, 0xBCA888, 0xE0D0B0, 0xF8F0DC)
    private val FERRO = Obra.cores(0x24242E, 0x44485A, 0x747C90, 0xB4BCCC)

    /** O sol da Aurora: meio círculo de raios sobre uma linha. */
    private fun solDaAurora(p: Pincel, cx: Int, cy: Int, r: Int) {
        for (a in 0..8) {
            val g = a * 3.14159f / 8f
            p.linha(cx, cy, cx + (cos(g) * (r + 2)).toInt(), cy - (sin(g) * (r + 2)).toInt(), OURO[1])
        }
        for (y in -r..0) for (x in -r..r) if (x * x + y * y <= r * r) p.ponto(cx + x, cy + y, if (x + y < -r / 2) OURO[3] else OURO[2])
        p.linhaH(cx - r - 2, cy + 1, 2 * r + 5, OURO[1])
    }

    // ---- As muralhas ---------------------------------------------------------------------------------------

    /** Um pedaço de muralha de frente, 16×34 (1 tile): blocos claros, com as ameias no alto. Emenda com o vizinho. */
    fun muralha(cor: Int = 0): Sprite = MURALHAS.getValue(cor)

    private val MURALHAS: Map<Int, Sprite> by lazy {
        mapOf(0 to pedacoDeMuralha(Obra.VALCOROA), 1 to pedacoDeMuralha(Obra.FERRUGEM), 2 to pedacoDeMuralha(Obra.CINZA))
    }

    private fun pedacoDeMuralha(a: Alvenaria): Sprite {
        val img = Imagem(16, 34)
        val p = Pincel(img)
        Obra.parede(p, 0, 9, 16, 25, a, bloco = 8, fiada = 5)
        // Sem as quinas dos lados: os pedaços se emendam.
        for (y in 9 until 34) {
            p.ponto(0, y, img[1, y])
            p.ponto(15, y, img[14, y])
        }
        p.retangulo(0, 6, 16, 3, a.pedra[3])
        p.linhaH(0, 6, 16, a.pedra[4])
        p.linhaH(0, 9, 16, a.pedra[0])
        for (x in listOf(0, 8)) {
            p.retangulo(x, 1, 5, 6, a.pedra[3])
            p.linhaH(x, 1, 5, a.pedra[4])
            p.linhaV(x + 4, 2, 5, a.pedra[1])
            p.linhaH(x, 0, 5, Paleta.CONTORNO)
            p.linhaV(x + 5, 1, 5, Paleta.CONTORNO)
        }
        p.linhaH(0, 33, 16, a.pedra[0])
        return Sprite.de(img)
    }

    /**
     * Um pedaço de muralha que corre do norte para o sul, 16×34: em cima se vê o adarve (o chão por onde os guardas
     * andam) com as ameias dos dois lados; embaixo, a frente, que o pedaço seguinte cobre.
     */
    fun muralhaEmPe(cor: Int = 0): Sprite = EM_PE.getValue(cor)

    private val EM_PE: Map<Int, Sprite> by lazy {
        mapOf(0 to pedacoEmPe(Obra.VALCOROA), 1 to pedacoEmPe(Obra.FERRUGEM), 2 to pedacoEmPe(Obra.CINZA))
    }

    private fun pedacoEmPe(a: Alvenaria): Sprite {
        val img = Imagem(16, 34)
        val p = Pincel(img)
        Obra.parede(p, 0, 17, 16, 17, a)
        p.retangulo(1, 0, 14, 18, a.pedra[2])
        for (y in 0 until 18 step 4) p.linhaH(3, y + 1, 10, a.pedra[1])
        for (y in listOf(0, 8)) {
            p.retangulo(0, y, 4, 5, a.pedra[4])
            p.linhaV(3, y, 5, a.pedra[2])
            p.linhaH(0, y + 5, 4, a.pedra[1])
            p.retangulo(12, y, 4, 5, a.pedra[3])
            p.linhaV(15, y, 5, a.pedra[1])
            p.linhaH(12, y + 5, 4, a.pedra[0])
        }
        p.linhaV(0, 0, 34, Paleta.CONTORNO)
        p.linhaV(15, 0, 34, Paleta.CONTORNO)
        p.linhaH(0, 33, 16, a.pedra[0])
        return Sprite.de(img)
    }

    /**
     * Uma ponte de pedra de [tiles] tiles e duas pistas, de oeste a leste: as lajes gastas pelas carroças e os dois
     * parapeitos. É parte do chão, com 2 tiles de altura; os arcos dela vão na fila de baixo ([arcosDaPonte]).
     */
    fun ponteDePedra(tiles: Int): Sprite = PONTES.getOrPut(tiles) {
        val a = Obra.VALCOROA
        val w = tiles * 16 + 8
        val img = Imagem(w, 38)
        val p = Pincel(img)
        // O piso: lajes compridas, com o rastro das rodas mais claro.
        for (y in 6 until 34) for (x in 0 until w) {
            val fiada = (y - 6) / 7
            val px = (x + fiada * 7) % 15
            val py = (y - 6) % 7
            val rastro = fiada == 1 || fiada == 2
            val tom = 0.5f + (ruido((x + fiada * 7) / 15, fiada, 83) % 100) / 100f * 0.14f + (if (rastro) 0.08f else 0f)
            p.ponto(x, y, tomDaRampa(a.pedra, if (px == 14 || py == 6) tom - 0.26f else if (py == 0) tom + 0.1f else tom, x, y, pontilhado = false))
        }
        for (y in listOf(0, 32)) {
            p.linhaH(0, y, w, if (y == 0) Paleta.CONTORNO else a.pedra[0])
            p.retangulo(0, y + 1, w, 4, a.pedra[3])
            p.linhaH(0, y + 1, w, a.pedra[4])
            p.linhaH(0, y + 5, w, a.pedra[if (y == 0) 0 else 1])
            for (x in 4 until w step 24) {
                p.retangulo(x - 3, y + 1, 7, 5, a.pedra[2])
                p.linhaH(x - 3, y + 1, 7, a.pedra[4])
                p.linhaV(x + 3, y + 2, 4, a.pedra[0])
                p.linhaV(x - 3, y + 2, 4, a.pedra[4])
            }
        }
        Sprite.de(img)
    }

    /** A face da ponte de pedra que dá para o rio: os arcos, com a água escura embaixo. Vai na fila logo abaixo da ponte. */
    fun arcosDaPonte(tiles: Int): Sprite = ARCOS.getOrPut(tiles) {
        val a = Obra.VALCOROA
        val w = tiles * 16 + 8
        val img = Imagem(w, 16)
        val p = Pincel(img)
        Obra.parede(p, 0, 0, w, 10, a, luz = 0.46f, bloco = 9, fiada = 5)
        for (cx in 16 until w - 8 step 24) for (y in 2 until 10) for (x in cx - 8..cx + 8) {
            val dx = (x - cx) / 8.5f
            val dy = (10 - y) / 8f
            if (dx * dx + dy * dy <= 1f) p.ponto(x, y, if (y > 7) Paleta.AGUA0 else a.vao)
        }
        p.linhaH(0, 0, w, a.pedra[0])
        p.linhaH(0, 10, w, Paleta.CONTORNO)
        for (y in 11 until 14) p.linhaH(1, y, w - 2, Cor.comAlfa(Paleta.AGUA0, 150 - (y - 11) * 40))
        Sprite.de(img)
    }

    private val ARCOS = HashMap<Int, Sprite>()
    private val PONTES = HashMap<Int, Sprite>()

    /** Uma torre da muralha, 32×72 (2×1 tiles): redonda, com o telhado azul em cone e uma janela acesa. */
    val TORRE_DA_MURALHA: Sprite by lazy { torre(Obra.VALCOROA) }

    /** A mesma torre, no forte tomado pela ferrugem: sem telhado, com o alto quebrado. */
    val TORRE_QUEBRADA: Sprite by lazy {
        Obra.peca(32, 60) { p ->
            Obra.torre(p, 3, 14, 26, 46, Obra.FERRUGEM)
            for (x in 3 until 29) {
                val quebra = 14 + ruido(x / 3, 5, 88) % 9
                for (y in 13 until quebra) p.retangulo(x, y, 1, 1, Cor.TRANSPARENTE)
                for (y in 0 until quebra) apagar(p, x, y)
            }
            Obra.janela(p, 16, 34, 5, 9, Obra.FERRUGEM, acesa = false)
            p.linha(8, 30, 12, 44, Obra.FERRUGEM.pedra[0])
            p.linha(12, 44, 10, 52, Obra.FERRUGEM.pedra[0])
        }
    }

    private fun apagar(p: Pincel, x: Int, y: Int) {
        if (p.alvo.dentro(x, y)) p.alvo[x, y] = Cor.TRANSPARENTE
    }

    private fun torre(a: Alvenaria): Sprite = Obra.peca(32, 76) { p ->
        Obra.torre(p, 4, 30, 24, 46, a)
        Obra.ameias(p, 3, 29, 26, a)
        Obra.cone(p, 16f, 4, 27, 13f, a)
        Obra.janela(p, 16, 40, 5, 10, a)
        p.linhaH(4, 74, 24, a.pedra[0])
    }

    /**
     * O arco do portão, 32×58 (2 tiles de largura): só o alto e a grade erguida; embaixo é vão, e o herói passa por
     * ele. Vai entre dois pedaços de muralha.
     */
    val ARCO_DO_PORTAO: Sprite by lazy { arcoDoPortao(Obra.VALCOROA, AZUL) }
    val ARCO_DO_FORTE: Sprite by lazy { arcoDoPortao(Obra.FERRUGEM, Obra.FERRUGEM.telhado) }

    private fun arcoDoPortao(a: Alvenaria, pano: List<Int>): Sprite {
        val img = Imagem(32, 58)
        val p = Pincel(img)
        Obra.parede(p, 0, 9, 32, 49, a)
        // O vão, em arco.
        for (y in 22 until 58) for (x in 3 until 29) {
            val dx = x + 0.5f - 16f
            val alto = 58 - y
            val dy = alto - 23f
            if (alto <= 23 || dx * dx + dy * dy <= 13f * 13f) apagar(p, x, y)
        }
        // A grade erguida, só as pontas.
        for (x in 5 until 28 step 4) {
            val topo = 22 + (13f - kotlin.math.sqrt(maxOf(0f, 13f * 13f - (x + 0.5f - 16f) * (x + 0.5f - 16f)))).toInt()
            p.retangulo(x, topo, 2, 6, FERRO[1])
            p.linhaV(x, topo, 6, FERRO[2])
            p.ponto(x, topo + 6, FERRO[3])
        }
        Obra.ameias(p, 1, 8, 30, a, altura = 5)
        p.retangulo(0, 8, 32, 3, a.pedra[3])
        p.linhaH(0, 8, 32, a.pedra[4])
        // O pano com o sol, no meio.
        Obra.estandarte(p, 11, 11, 10, 14, pano) { q, x, y -> solDaAurora(q, x, y, 2) }
        contornar(img, Paleta.CONTORNO)
        return Sprite.de(img)
    }

    // ---- O castelo e o templo ------------------------------------------------------------------------------

    /** O castelo do Rei Hidemaro, 160×128 (10×4 tiles): o corpo no meio, quatro torres de telhado azul e a escadaria. */
    val CASTELO: Sprite by lazy {
        val a = Obra.VALCOROA
        val img = Imagem(160, 132)
        val p = Pincel(img)
        // As torres do fundo.
        for (cx in listOf(50, 110)) {
            Obra.torre(p, cx - 10, 40, 20, 60, a, semente = cx)
            Obra.ameias(p, cx - 11, 40, 22, a)
            Obra.cone(p, cx.toFloat(), 12, 38, 12f, a)
            Obra.janela(p, cx, 48, 4, 9, a)
        }
        // A torre do meio, a mais alta, com o relógio do sol.
        Obra.parede(p, 66, 30, 28, 60, a, semente = 3)
        Obra.ameias(p, 65, 30, 30, a)
        Obra.cone(p, 80f, 2, 28, 15f, a)
        p.circuloCheio(80, 44, 7, a.pedra[1])
        p.circuloCheio(80, 44, 6, a.pedra[4])
        solDaAurora(p, 80, 46, 3)
        // O corpo do castelo.
        Obra.parede(p, 26, 72, 108, 52, a, semente = 5)
        Obra.ameias(p, 25, 72, 110, a, dente = 5)
        for (cx in listOf(40, 54, 106, 120)) Obra.janela(p, cx, 84, 5, 12, a)
        for (cx in listOf(40, 54, 106, 120)) Obra.janela(p, cx, 104, 5, 10, a)
        // As torres da frente.
        for (cx in listOf(14, 146)) {
            Obra.torre(p, cx - 12, 56, 24, 70, a, semente = cx + 1)
            Obra.ameias(p, cx - 13, 56, 26, a)
            Obra.cone(p, cx.toFloat(), 24, 54, 14f, a)
            Obra.janela(p, cx, 68, 5, 11, a)
            Obra.janela(p, cx, 94, 5, 11, a)
        }
        // A porta do rei, com os estandartes dos dois lados.
        Obra.porta(p, 80, 124, 22, 32, a)
        for (x in listOf(61, 89)) Obra.estandarte(p, x, 86, 9, 24, AZUL) { q, ex, ey -> solDaAurora(q, ex, ey, 2) }
        // A escadaria.
        for ((i, y) in listOf(124, 126, 128, 130).withIndex()) {
            p.retangulo(62 - i * 2, y, 36 + i * 4, 2, if (i % 2 == 0) a.pedra[4] else a.pedra[3])
            p.linhaH(62 - i * 2, y + 1, 36 + i * 4, a.pedra[1])
        }
        p.linhaH(26, 123, 34, a.pedra[0])
        p.linhaH(100, 123, 34, a.pedra[0])
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** O Grande Templo da Aurora, 112×112 (7×4 tiles): mármore e ouro, a rosácea do sol e as duas torres dos sinos. */
    val GRANDE_TEMPLO: Sprite by lazy {
        val a = Obra.MARMORE
        val img = Imagem(112, 116)
        val p = Pincel(img)
        // A cúpula, atrás.
        p.esfera(56f, 34f, 24f, 22f, a.telhado, brilho = 0.5f)
        for (x in listOf(40, 48, 56, 64, 72)) p.linhaV(x, 14 + abs(x - 56) / 2, 20, a.telhado[1])
        // Na ponta, o sol da Aurora nascendo: meio disco e cinco raios.
        p.retangulo(55, 10, 3, 4, OURO[1])
        for (dx in -4..4) for (dy in 0..4) if (dx * dx + dy * dy <= 18) p.ponto(56 + dx, 9 - dy, OURO[if (dx + dy < 1) 3 else 2])
        p.linhaH(51, 10, 11, OURO[1])
        for ((x, y) in listOf(56 to 3, 56 to 2, 51 to 4, 50 to 3, 61 to 4, 62 to 3, 49 to 8, 48 to 8, 63 to 8, 64 to 8)) p.ponto(x, y, OURO[3])
        // As torres dos sinos.
        for (cx in listOf(14, 98)) {
            Obra.parede(p, cx - 11, 38, 22, 72, a, semente = cx)
            Obra.arco(p, cx, 62, 10, 16, a) { _, _ -> Cor.rgb(0x2A2430) }
            p.esfera(cx.toFloat(), 55f, 3.4f, 4f, OURO)
            p.linhaH(cx - 3, 59, 7, OURO[1])
            Obra.cone(p, cx.toFloat(), 12, 38, 12.5f, a)
            Obra.janela(p, cx, 74, 5, 16, a)
            p.linhaH(cx - 12, 66, 24, OURO[1])
        }
        // A frente, com o frontão.
        Obra.parede(p, 25, 56, 62, 54, a, semente = 2)
        p.poligono(listOf(22f to 57f, 56f to 32f, 90f to 57f)) { x, y -> tomDaRampa(a.pedra, 0.86f - 0.004f * abs(x - 40) - 0.003f * (y - 32), x, y) }
        p.linha(22, 57, 56, 32, OURO[2])
        p.linha(56, 32, 90, 57, OURO[1])
        p.retangulo(22, 56, 68, 3, OURO[1])
        p.linhaH(22, 56, 68, OURO[3])
        solDaAurora(p, 56, 52, 7)
        // A rosácea.
        p.circuloCheio(56, 71, 10, a.pedra[1])
        p.circuloCheio(56, 71, 9, OURO[1])
        for (y in -8..8) for (x in -8..8) if (x * x + y * y <= 64) {
            val fatia = ((kotlin.math.atan2(y.toFloat(), x.toFloat()) + 3.1416f) / 0.7854f).toInt()
            val cor = listOf(0xF8C850, 0xE07048, 0x5C8CD8, 0xF0E0A0)[fatia % 4]
            p.ponto(56 + x, 71 + y, if (x * x + y * y <= 9) OURO[3] else Cor.rgb(cor))
        }
        // As colunas e a porta.
        for (x in listOf(27, 38, 69, 80)) {
            for (i in 0 until 5) p.linhaV(x + i, 62, 46, tomDaRampa(a.pedra, listOf(0.7f, 0.98f, 0.86f, 0.66f, 0.4f)[i], x, 0, false))
            p.retangulo(x - 1, 60, 7, 3, OURO[2])
            p.retangulo(x - 1, 106, 7, 4, a.pedra[3])
        }
        Obra.porta(p, 56, 110, 18, 24, a, madeira = Obra.cores(0x4A2410, 0x7C4018, 0xA86028, 0xCC8840))
        for ((i, y) in listOf(110, 112, 114).withIndex()) {
            p.retangulo(36 - i * 4, y, 40 + i * 8, 2, a.pedra[4 - i % 2])
            p.linhaH(36 - i * 4, y + 1, 40 + i * 8, a.pedra[1])
        }
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** A fonte da praça, 48×64 (3×2 tiles): o Herói da Aurora de espada erguida, no meio da água. */
    val FONTE_DO_HEROI: Sprite by lazy {
        val a = Obra.VALCOROA
        Obra.peca(48, 66) { p ->
            // A bacia.
            p.elipseCheia(24, 54, 22, 9, a.pedra[1])
            p.elipseCheia(24, 52, 22, 9, a.pedra[3])
            p.elipseCheia(24, 52, 19, 7, Paleta.AGUA1)
            p.elipseCheia(24, 51, 17, 5, Paleta.AGUA2)
            for ((x, y) in listOf(10 to 51, 15 to 54, 32 to 54, 37 to 51, 28 to 48)) p.linhaH(x, y, 4, Paleta.AGUA4)
            p.linhaH(8, 45, 8, a.pedra[4])
            // O pedestal.
            Obra.parede(p, 17, 36, 14, 17, a)
            p.retangulo(15, 34, 18, 3, a.pedra[4])
            p.retangulo(15, 51, 18, 3, a.pedra[2])
            p.linhaH(20, 43, 8, OURO[2])
            // A estátua: capa, corpo, cabeça e a espada para o alto.
            val b = Obra.cores(0x4C5448, 0x74806C, 0xA0AC90, 0xD0D8BC)
            p.poligono(listOf(17f to 34f, 21f to 17f, 29f to 17f, 32f to 34f)) { x, y -> tomDaRampa(b, 0.55f - 0.03f * (x - 22), x, y) }
            p.retangulo(21, 18, 7, 11, b[2])
            p.linhaV(21, 18, 11, b[3])
            p.linhaV(27, 18, 11, b[1])
            p.retangulo(21, 28, 3, 7, b[2])
            p.retangulo(25, 28, 3, 7, b[1])
            p.esfera(24.5f, 14f, 3.6f, 3.8f, b)
            p.linhaH(21, 11, 7, b[3])
            // O braço que ergue a espada e o outro no escudo.
            p.linha(27, 19, 32, 13, b[2])
            p.linha(28, 20, 33, 14, b[1])
            p.linhaV(33, 0, 13, b[3])
            p.linhaV(34, 1, 12, b[2])
            p.linhaH(31, 13, 6, OURO[2])
            p.elipseCheia(18, 24, 3, 5, b[1])
            p.elipseCheia(18, 24, 2, 4, b[3])
        }
    }

    // ---- O mercado e as ruas -------------------------------------------------------------------------------

    /** Uma banca do mercado, 32×32 (2×1 tiles), com o toldo listrado de [pano] e a mercadoria [tipo] em cima. */
    fun banca(tipo: Int): Sprite = BANCAS[tipo.mod(BANCAS.size)]

    private val BANCAS: List<Sprite> by lazy {
        listOf(VERMELHO, AZUL, VERDE, OURO).mapIndexed { i, pano ->
            Obra.peca(32, 34) { p ->
                for (x in listOf(2, 28)) {
                    p.retangulo(x, 10, 2, 22, MADEIRA[1])
                    p.linhaV(x, 10, 22, MADEIRA[2])
                }
                // O balcão.
                p.retangulo(1, 20, 30, 12, MADEIRA[1])
                p.retangulo(1, 19, 30, 3, MADEIRA[3])
                for (x in 5..28 step 6) p.linhaV(x, 23, 9, MADEIRA[0])
                // A mercadoria.
                when (i) {
                    0 -> for (k in 0 until 7) p.esfera(4f + k * 4f, 17.5f - (k % 2), 2.2f, 2.2f, listOf(VERMELHO, OURO, VERDE)[k % 3])
                    1 -> for (k in 0 until 4) {
                        p.retangulo(4 + k * 7, 13, 4, 7, listOf(AZUL, VERDE, VERMELHO, OURO)[k][2])
                        p.linhaV(4 + k * 7, 13, 7, Paleta.BRANCO)
                        p.retangulo(5 + k * 7, 11, 2, 2, MADEIRA[2])
                    }
                    2 -> for (k in 0 until 4) {
                        p.elipseCheia(6 + k * 7, 17, 3, 2, Obra.cores(0xA8642C)[0])
                        p.elipseCheia(6 + k * 7, 16, 2, 1, Obra.cores(0xE0A860)[0])
                    }
                    else -> for (k in 0 until 5) {
                        p.linha(4 + k * 5, 19, 7 + k * 5, 12, FERRO[3])
                        p.linhaH(3 + k * 5, 18, 3, OURO[1])
                    }
                }
                // O toldo, com a barra recortada.
                for (x in 0 until 32) {
                    val faixa = pano[if ((x / 4) % 2 == 0) 2 else 0].let { if ((x / 4) % 2 == 0) it else LONA[3] }
                    for (y in 2 until 11) p.ponto(x, y, if (y < 4) Cor.misturar(faixa, Paleta.BRANCO, 0.3f) else if (y > 8) Cor.misturar(faixa, Paleta.PRETO, 0.2f) else faixa)
                    if ((x % 4) in 1..2) p.ponto(x, 11, Cor.misturar(faixa, Paleta.PRETO, 0.2f))
                }
            }
        }
    }

    /** Barril, 16×20 (1 tile). */
    val BARRIL: Sprite by lazy {
        Obra.peca(16, 20) { p ->
            for (y in 3 until 18) {
                val m = 5.5f + 1.2f * sin((y - 3) / 14f * 3.14159f)
                for (x in (8 - m).toInt()..(7.5f + m).toInt()) p.ponto(x, y, tomDaRampa(MADEIRA, 0.8f - 0.55f * (x - 2) / 12f - if (x % 3 == 0) 0.15f else 0f, x, y))
            }
            for (y in listOf(6, 14)) p.linhaH(2, y, 12, FERRO[1])
            p.linhaH(3, 6, 3, FERRO[3])
            p.linhaH(3, 14, 3, FERRO[3])
            p.elipseCheia(8, 3, 5, 2, MADEIRA[1])
            p.elipseCheia(8, 3, 4, 1, MADEIRA[3])
        }
    }

    /** Caixote, 16×18 (1 tile). */
    val CAIXOTE: Sprite by lazy {
        Obra.peca(16, 18) { p ->
            p.retangulo(1, 2, 14, 4, MADEIRA[3])
            p.retangulo(1, 6, 14, 11, MADEIRA[2])
            p.moldura(1, 6, 14, 11, MADEIRA[1])
            p.linha(3, 8, 12, 14, MADEIRA[1])
            p.linha(3, 9, 12, 15, MADEIRA[3])
            p.linhaH(1, 6, 14, MADEIRA[0])
            p.linhaV(14, 6, 11, MADEIRA[0])
            for (x in listOf(5, 10)) p.linhaV(x, 2, 4, MADEIRA[2])
        }
    }

    /** O mastro com o estandarte da cidade, 16×40 (1 tile): azul com o sol, em Valcoroa. */
    fun mastro(cor: Int = 0): Sprite = MASTROS[cor.mod(MASTROS.size)]

    /** Se [s] é um dos mastros: o vento faz a bandeira deles tremular (veja [io.github.filipe00x.rpg.telas.VidaDoMapa]). */
    fun eMastro(s: Sprite): Boolean = s.largura == MASTROS[0].largura && s.altura == MASTROS[0].altura && MASTROS.any { it === s }

    private val MASTROS: List<Sprite> by lazy {
        val rasgada = Obra.FERRUGEM.telhado
        listOf(AZUL, VERMELHO, rasgada, OURO, Obra.OBSIDIANA.telhado, Obra.ESCARLATE.telhado).mapIndexed { i, pano ->
            Obra.peca(16, 42) { p ->
                p.retangulo(3, 3, 2, 37, MADEIRA[1])
                p.linhaV(3, 3, 37, MADEIRA[3])
                p.linhaH(2, 5, 13, MADEIRA[2])
                p.esfera(4f, 2.5f, 1.6f, 1.6f, OURO)
                Obra.estandarte(p, 5, 7, 9, if (i == 2) 15 else 20, pano) { q, x, y ->
                    when (i) {
                        0, 3 -> solDaAurora(q, x, y, 2)
                        1 -> q.circuloCheio(x, y, 2, Paleta.BRANCO)
                        2 -> for (k in 0 until 6) apagar(q, x - 3 + k * 3 % 8, y + 2 + k % 4)
                        else -> q.linha(x - 2, y - 2, x + 2, y + 2, OURO[2])
                    }
                }
                p.retangulo(1, 38, 6, 3, FERRO[1])
            }
        }
    }

    /** Carroça de lona, 48×40 (3×1 tiles), parada na beira da estrada. */
    val CARROCA: Sprite by lazy {
        Obra.peca(48, 40) { p ->
            // A lona, com os arcos marcados.
            for (x in 6 until 42) {
                val n = (x - 24) / 18f
                val topo = 4 + (abs(n) * abs(n) * 5f).toInt()
                for (y in topo until 22) p.ponto(x, y, tomDaRampa(LONA, 0.86f - 0.3f * (y - topo) / 18f - if ((x - 6) % 9 == 0) 0.3f else 0f, x, y))
            }
            p.elipseCheia(10, 15, 4, 6, LONA[0])
            p.elipseCheia(10, 15, 3, 5, Cor.rgb(0x3A2C28))
            // A caixa e as rodas.
            p.retangulo(4, 22, 40, 8, MADEIRA[2])
            p.linhaH(4, 22, 40, MADEIRA[3])
            p.linhaH(4, 29, 40, MADEIRA[0])
            for (x in 10..40 step 8) p.linhaV(x, 23, 6, MADEIRA[1])
            for (cx in listOf(13, 35)) roda(p, cx, 31, 7)
            p.linha(44, 28, 47, 34, MADEIRA[1])
        }
    }

    private fun roda(p: Pincel, cx: Int, cy: Int, r: Int) {
        p.circuloCheio(cx, cy, r, MADEIRA[0])
        p.circuloCheio(cx, cy, r - 1, MADEIRA[2])
        p.circuloCheio(cx, cy, r - 2, Cor.rgb(0x2A2024))
        for (a in 0 until 6) p.linha(cx, cy, cx + (cos(a * 1.047f) * (r - 2)).toInt(), cy + (sin(a * 1.047f) * (r - 2)).toInt(), MADEIRA[2])
        p.circuloCheio(cx, cy, 1, FERRO[2])
    }

    /** Carroça tombada, 48×32 (3×1 tiles), com a carga espalhada. */
    val CARROCA_TOMBADA: Sprite by lazy {
        Obra.peca(48, 34) { p ->
            p.poligono(listOf(6f to 26f, 12f to 10f, 38f to 6f, 42f to 24f)) { x, y -> tomDaRampa(MADEIRA, 0.75f - 0.012f * (x - 6) - if ((x + y) % 7 == 0) 0.25f else 0f, x, y) }
            p.linha(12, 10, 38, 6, MADEIRA[3])
            roda(p, 36, 10, 7)
            roda(p, 13, 24, 6)
            p.poligono(listOf(2f to 31f, 16f to 24f, 30f to 31f)) { x, y -> tomDaRampa(LONA, 0.7f - 0.02f * (x - 2), x, y) }
            for ((x, y) in listOf(33 to 29, 38 to 30, 43 to 29)) p.esfera(x.toFloat(), y.toFloat(), 2.2f, 2f, listOf(VERMELHO, OURO, VERDE)[(x / 5) % 3])
        }
    }

    // ---- A ferrugem ----------------------------------------------------------------------------------------

    /** Um monte de armaduras e ferro velho, 32×28 (2×1 tiles). */
    val SUCATA: Sprite by lazy {
        val f = Obra.FERRUGEM.telhado
        Obra.peca(32, 28) { p ->
            for (y in 8 until 26) {
                val m = 3f + (y - 8) * 0.72f
                for (x in (16 - m).toInt()..(16 + m).toInt()) if (ruido(x / 2, y / 2, 71) % 6 != 0) p.ponto(x, y, tomDaRampa(f, 0.3f + ruidoF(x / 3, y / 2, 70) * 0.5f - 0.012f * (x - 6), x, y))
            }
            // Um elmo, uma lança torta, um escudo e uma roda.
            p.esfera(15f, 8f, 4.4f, 4.6f, FERRO)
            p.linhaH(12, 8, 7, Cor.rgb(0x140C10))
            p.linhaV(15, 9, 3, Cor.rgb(0x140C10))
            p.linha(20, 12, 29, 0, FERRO[2])
            p.linha(21, 12, 30, 1, FERRO[0])
            p.esfera(24f, 19f, 4.5f, 5f, Obra.cores(0x5C1420, 0x8C2C28, 0xB85038, 0xE08858))
            p.linhaV(24, 15, 9, FERRO[2])
            p.linha(3, 24, 9, 14, FERRO[1])
            p.linhaH(7, 14, 5, f[3])
        }
    }

    /** Uma armadura vazia de pé, 16×30 (1 tile), comida de ferrugem, apoiada na espada. */
    val ARMADURA_VAZIA: Sprite by lazy {
        val f = Obra.FERRUGEM.telhado
        Obra.peca(16, 30) { p ->
            p.retangulo(5, 20, 3, 8, f[1])
            p.retangulo(9, 20, 3, 8, f[0])
            p.esfera(8f, 15f, 5f, 6f, f)
            p.esfera(3.5f, 12f, 2.4f, 2.6f, FERRO)
            p.esfera(12.5f, 12f, 2.4f, 2.6f, FERRO)
            p.esfera(8f, 6f, 3.8f, 4.4f, FERRO)
            p.linhaH(5, 6, 7, Cor.rgb(0x140C10))
            p.linhaV(8, 7, 3, Cor.rgb(0x140C10))
            p.linhaV(8, 0, 3, f[3])
            p.linhaV(8, 13, 16, FERRO[3])
            p.linhaV(9, 14, 15, FERRO[1])
            p.linhaH(5, 14, 7, f[2])
        }
    }

    /** A entrada do Forte de Ferrugem, 96×84 (6×3 tiles): duas torres tortas e o portão feito de escudos. */
    val FORTE_DE_FERRUGEM: Sprite by lazy {
        val a = Obra.FERRUGEM
        val img = Imagem(96, 86)
        val p = Pincel(img)
        Obra.parede(p, 18, 36, 60, 48, a, semente = 4)
        Obra.ameias(p, 18, 36, 60, a, dente = 5)
        for ((cx, topo) in listOf(12 to 20, 84 to 28)) {
            Obra.torre(p, cx - 12, topo, 24, 84 - topo, a, semente = cx)
            Obra.ameias(p, cx - 12, topo, 23, a)
            Obra.janela(p, cx, topo + 12, 5, 9, a)
        }
        // Uma torre perdeu o telhado; a outra tem uma lona de ferro.
        Obra.cone(p, 12f, 2, 18, 12f, a)
        // O portão: escudos de caravana pregados, e a boca escura.
        Obra.arco(p, 48, 84, 28, 34, a) { x, y -> if (y < 58 && (x / 7 + y / 7) % 2 == 0) a.telhado[1] else a.vao }
        for ((x, y, k) in listOf(Triple(39, 57, 0), Triple(48, 53, 1), Triple(57, 57, 2))) {
            p.esfera(x.toFloat(), y.toFloat(), 5f, 6f, listOf(AZUL, a.telhado, VERMELHO)[k])
            p.linhaV(x, y - 5, 11, FERRO[2])
            p.linhaH(x - 4, y - 1, 9, FERRO[2])
        }
        // Dois olhos lá dentro.
        for (x in listOf(44, 52)) {
            p.linhaH(x, 72, 2, Cor.rgb(0xFF8030))
            p.ponto(x, 71, Cor.rgb(0xFFD080))
        }
        for (x in listOf(24, 68)) Obra.estandarte(p, x, 44, 8, 20, a.telhado)
        // A ferrugem que escorre.
        for (x in 18..78 step 5) p.linhaV(x + ruido(x, 1, 3) % 3, 42, 6 + ruido(x, 2, 3) % 18, a.telhado[2])
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** Um marco de pedra da estrada, 16×18 (1 tile), com o sol da Aurora gravado. */
    val MARCO_DA_ESTRADA: Sprite by lazy {
        Obra.peca(16, 20) { p ->
            p.esfera(8f, 9f, 5f, 7f, Obra.VALCOROA.pedra.take(4))
            p.retangulo(3, 9, 10, 9, Obra.VALCOROA.pedra[2])
            p.linhaV(3, 9, 9, Obra.VALCOROA.pedra[4])
            p.linhaV(12, 9, 9, Obra.VALCOROA.pedra[1])
            solDaAurora(p, 8, 10, 2)
            p.linhaH(5, 14, 6, Obra.VALCOROA.pedra[0])
        }
    }
}
