package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O que só existe nos Lagos de Névoa: a carroça-taverna da Dona Berta, os barcos, as redes e as estacas de Brumal,
 * as barracas dos retirantes, o tear e a Tapeçaria das Eras, e o que o Brejo Faminto já engoliu, até a cabana e o
 * caldeirão da Bruxa.
 */
object MarcosDosLagos {
    private fun cores(vararg c: Int) = c.map { Cor.rgb(it) }

    private val MADEIRA = listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3, Cor.rgb(0xE8C890))
    private val TABUA = cores(0x2E2C30, 0x4C4848, 0x6E6862, 0x928A7E, 0xB8B0A0)
    private val JUNCO = cores(0x38342A, 0x5C5440, 0x827658, 0xA69A76, 0xC8BE98)
    private val FERRO = cores(0x16161E, 0x2A2C38, 0x464A58, 0x707684, 0xA8AEB8)
    private val VERMELHO = cores(0x5C1420, 0x98242E, 0xCC4438, 0xEC7858)
    private val CREME = cores(0x8C7C6C, 0xC4B498, 0xECE0C4, 0xFFF8E4)
    private val SOPA = cores(0x7C3C14, 0xB4641C, 0xE09434, 0xF8C860)
    private val CALDO = cores(0x1C3C14, 0x347024, 0x64A830, 0xA8E048, 0xE4FF90)
    private val LODO = cores(0x16201A, 0x26362A, 0x3C5038, 0x5A7048, 0x84985C)
    private val FOGO = cores(0xC83018, 0xF07020, 0xF8B838, 0xFFF0A0)
    private val FOGO_VERDE = cores(0x1C6C34, 0x48B848, 0x9CE860, 0xF0FFC0)
    private val PEDRA = cores(0x303A40, 0x525F66, 0x7A898E, 0xAAB8BA, 0xD4DCD8)
    private val OSSO = cores(0x6C6458, 0xA89C88, 0xDCD4C0, 0xF8F4E8)
    private val LUZ = Cor.rgb(0xFFD870)
    private val MIOLO = Cor.rgb(0xFFF6C8)
    private val ESCURO = Cor.rgb(0x14161C)

    private fun roda(p: Pincel, cx: Int, cy: Int, r: Int) {
        p.circuloCheio(cx, cy, r, MADEIRA[0])
        p.circuloCheio(cx, cy, r - 1, MADEIRA[2])
        p.circuloCheio(cx, cy, r - 2, Cor.rgb(0x2A2024))
        for (a in 0 until 6) p.linha(cx, cy, cx + (cos(a * 1.047f) * (r - 2)).toInt(), cy + (sin(a * 1.047f) * (r - 2)).toInt(), MADEIRA[2])
        p.circuloCheio(cx, cy, 1, FERRO[3])
    }

    /** Labaredas no chão, de [x0] a [x1], com o pé em [base]. */
    private fun fogo(p: Pincel, x0: Int, x1: Int, base: Int, alto: Int, cores: List<Int>) {
        for ((i, bx) in (x0..x1 step 5).withIndex()) {
            val h = alto - (ruido(i, x0, 5) % 4)
            for (y in 0 until h) {
                val f = 1f - y / h.toFloat()
                val w = (3f * sin(f * PI.toFloat() * 0.62f + 0.12f)).roundToInt()
                for (x in -w..w) p.ponto(bx + x, base - y, cores[(3.4f - abs(x) * 0.9f - y * 2.4f / h).toInt().coerceIn(0, 3)])
            }
        }
    }

    /** Um caldeirão de ferro com o meio em [cx], a boca em [topo] e [meia] de meia largura; [caldo] é o que tem dentro. */
    private fun caldeirao(p: Pincel, cx: Int, topo: Int, meia: Int, alto: Int, caldo: List<Int>) {
        p.esfera(cx + 0.5f, topo + alto * 0.42f, meia.toFloat(), alto * 0.62f, FERRO, brilho = 0.02f)
        // A boca: a beirada grossa e o caldo.
        val ry = (meia * 0.3f).roundToInt().coerceAtLeast(2)
        p.elipseCheia(cx, topo, meia + 1, ry + 1, FERRO[1])
        p.elipseCheia(cx, topo - 1, meia + 1, ry, FERRO[3])
        p.elipseCheia(cx, topo, meia - 1, ry - 1, FERRO[0])
        for (y in -ry + 1..ry - 1) for (x in -meia + 2..meia - 2) {
            val d = (x * x) / ((meia - 2f) * (meia - 2f)) + (y * y) / ((ry - 1f).coerceAtLeast(1f) * (ry - 1f).coerceAtLeast(1f))
            if (d <= 1f) p.ponto(cx + x, topo + y + 1, tomDaRampa(caldo, 0.72f - 0.3f * d + 0.16f * sin(x * 0.8f + y), cx + x, topo + y))
        }
        // As alças.
        for (s in listOf(-1, 1)) {
            p.linhaV(cx + s * (meia + 1), topo + 3, 5, FERRO[2])
            p.linhaV(cx + s * (meia + 2), topo + 4, 3, FERRO[1])
        }
        p.linhaV(cx - meia / 2, topo + ry + 2, alto / 3, FERRO[4])
    }

    // ---- Brumal --------------------------------------------------------------------------------------------------

    /**
     * A Panela Feliz, 88×72 (5×3 tiles): a carroça-taverna da Dona Berta, com o toldo listrado, o balcão aberto, a
     * placa da panela que sorri e, do lado, o panelão que nunca apaga.
     */
    val PANELA_FELIZ: Sprite by lazy {
        Obra.peca(88, 72) { p ->
            // A caixa da carroça e as rodas.
            for (y in 32 until 60) for (x in 30 until 82) {
                val tabua = (x - 30) / 6
                p.ponto(x, y, if ((x - 30) % 6 == 5) MADEIRA[0] else tomDaRampa(MADEIRA, 0.66f - 0.006f * (x - 30) - 0.008f * (y - 32) + (ruido(tabua, 1, 3) % 3 - 1) * 0.05f, x, y))
            }
            p.linhaH(30, 59, 52, MADEIRA[0])
            p.retangulo(28, 57, 56, 3, MADEIRA[1])
            p.linhaH(28, 57, 56, MADEIRA[3])
            for (cx in listOf(40, 72)) roda(p, cx, 61, 8)
            // O balcão aberto: as prateleiras com potes, as conchas e a luz lá de dentro.
            p.retangulo(36, 35, 40, 13, Cor.rgb(0x3A2018))
            p.retangulo(37, 36, 38, 11, Cor.rgb(0x7C4420))
            p.elipseCheia(56, 40, 13, 5, Cor.rgb(0xB87030))
            p.elipseCheia(56, 40, 7, 3, Cor.rgb(0xF0B050))
            p.linhaH(37, 41, 12, MADEIRA[1])
            p.linhaH(63, 41, 12, MADEIRA[1])
            for ((i, x) in listOf(38, 42, 46, 64, 68, 72).withIndex()) {
                p.retangulo(x, 38, 3, 3, listOf(VERMELHO[2], CREME[2], SOPA[2])[i % 3])
                p.ponto(x, 38, listOf(VERMELHO[3], CREME[3], SOPA[3])[i % 3])
            }
            for ((x, h) in listOf(39 to 4, 44 to 3, 66 to 3, 71 to 4)) {
                p.linhaV(x, 42, h, FERRO[3])
                p.ponto(x, 42 + h, FERRO[4])
                p.ponto(x + 1, 42 + h, FERRO[2])
            }
            p.retangulo(33, 47, 46, 3, MADEIRA[2])
            p.linhaH(33, 47, 46, MADEIRA[4])
            p.linhaH(33, 50, 46, MADEIRA[0])
            // Três tigelas no balcão, com vapor.
            for (x in listOf(42, 55, 68)) {
                p.retangulo(x, 45, 6, 2, CREME[2])
                p.linhaH(x, 44, 6, SOPA[2])
                p.ponto(x, 45, CREME[3])
                p.ponto(x + 2, 42, Cor.comAlfa(CREME[3], 120))
                p.ponto(x + 3, 40, Cor.comAlfa(CREME[3], 80))
            }
            // O toldo listrado, com a beirada em ondas.
            p.poligono(listOf(33f to 23f, 79f to 23f, 85f to 34f, 27f to 34f)) { x, y ->
                val faixa = ((x - 27f - (34f - y) * 0.5f * (1f - (x - 27f) / 29f)) / 6f).toInt()
                val rampa = if (faixa % 2 == 0) VERMELHO else CREME
                tomDaRampa(rampa, 0.86f - 0.035f * (y - 23) - 0.004f * (x - 27), x, y)
            }
            for (k in 0 until 10) {
                val rampa = if (k % 2 == 0) VERMELHO else CREME
                p.circuloCheio(30 + k * 6, 34, 2, rampa[1])
                p.linhaH(28 + k * 6, 34, 5, rampa[2])
            }
            // O telhado de lona em cima, a chaminé e a placa.
            for (x in 34 until 78) {
                val n = (x - 56) / 22f
                val topo = 14 + (n * n * 7f).toInt()
                for (y in topo until 24) p.ponto(x, y, tomDaRampa(JUNCO, 0.88f - 0.3f * (y - topo) / 9f - 0.2f * n - if ((x - 34) % 8 == 0) 0.22f else 0f, x, y))
            }
            p.retangulo(70, 6, 4, 12, FERRO[2])
            p.linhaV(70, 6, 12, FERRO[4])
            p.retangulo(69, 4, 6, 2, FERRO[1])
            // A panela que sorri.
            p.linhaV(47, 12, 6, MADEIRA[1])
            p.linhaV(62, 12, 6, MADEIRA[1])
            p.retangulo(43, 1, 24, 13, MADEIRA[1])
            p.retangulo(44, 2, 22, 11, MADEIRA[3])
            p.linhaH(44, 2, 22, MADEIRA[4])
            p.elipseCheia(55, 8, 7, 4, FERRO[1])
            p.elipseCheia(54, 7, 5, 3, FERRO[2])
            p.linhaH(48, 4, 15, FERRO[3])
            p.ponto(52, 7, MIOLO)
            p.ponto(58, 7, MIOLO)
            p.linha(52, 9, 54, 10, MIOLO)
            p.linhaH(54, 10, 3, MIOLO)
            p.linha(56, 10, 58, 9, MIOLO)
            for (x in listOf(51, 55, 59)) p.ponto(x, 3, CREME[3])
            // O panelão no fogo, com a concha.
            for ((x, y) in listOf(3 to 66, 8 to 68, 14 to 69, 20 to 68, 25 to 66)) p.esfera(x + 0.5f, y - 0.5f, 3f, 2.2f, PEDRA)
            fogo(p, 6, 22, 66, 8, FOGO)
            caldeirao(p, 14, 43, 12, 26, SOPA)
            for ((x, y, c) in listOf(Triple(9, 43, 0xF07838), Triple(17, 44, 0xF07838), Triple(13, 42, 0x7CB84C), Triple(20, 43, 0xFFF0C0))) {
                p.ponto(x, y, Cor.rgb(c))
                p.ponto(x + 1, y, Cor.rgb(c))
            }
            p.linha(18, 41, 25, 27, MADEIRA[3])
            p.linha(19, 41, 26, 27, MADEIRA[1])
            // O lampião na ponta do toldo.
            p.linhaV(85, 34, 3, FERRO[2])
            p.retangulo(83, 37, 5, 6, LUZ)
            p.retangulo(84, 38, 3, 4, MIOLO)
            p.linhaH(83, 36, 5, FERRO[1])
            p.linhaH(83, 43, 5, FERRO[1])
        }
    }

    /** A sombra d'água embaixo de um barco. */
    private fun agua(p: Pincel, cx: Int, cy: Int, rx: Int, ry: Int) {
        p.elipseCheia(cx, cy, rx, ry, Cor.comAlfa(0x12262A, 120))
        p.linhaH(cx - rx + 2, cy + ry - 1, rx / 2, Cor.comAlfa(0xC8E0D8, 110))
        p.linhaH(cx + rx / 3, cy + ry, rx / 2, Cor.comAlfa(0xC8E0D8, 90))
    }

    /** Um bote a remo visto do alto da margem, 40×24 (2×1 tiles). */
    val BOTE: Sprite by lazy { bote(MADEIRA) }

    /** O mesmo bote, pintado de vermelho gasto. */
    val BOTE_VERMELHO: Sprite by lazy { bote(cores(0x3E1418, 0x6C2424, 0x9C3C30, 0xC46848, 0xE49C70)) }

    private fun bote(casco: List<Int>): Sprite = Obra.peca(40, 24, sombra = false) { p ->
        // O casco: a proa à direita, mais fina.
        p.poligono(listOf(2f to 9f, 6f to 5f, 26f to 4f, 38f to 9f, 30f to 17f, 8f to 18f)) { x, y -> tomDaRampa(casco, 0.6f - 0.03f * (y - 9) - 0.004f * x, x, y) }
        p.poligono(listOf(5f to 9f, 8f to 7f, 26f to 6f, 34f to 9f, 27f to 13f, 8f to 13f)) { x, y -> tomDaRampa(TABUA, 0.35f + 0.02f * (y - 6), x, y) }
        p.linha(3, 9, 7, 5, casco[4])
        p.linha(7, 5, 26, 4, casco[4])
        p.linha(26, 4, 37, 9, casco[3])
        for (x in listOf(12, 21)) {
            p.linha(x, 6, x - 1, 13, MADEIRA[3])
            p.linha(x + 1, 6, x, 13, MADEIRA[2])
        }
        // Um remo atravessado.
        p.linha(9, 2, 30, 15, MADEIRA[3])
        p.linha(9, 3, 30, 16, MADEIRA[1])
        p.elipseCheia(32, 17, 3, 1, MADEIRA[3])
    }.let { barco -> Sprite.desenhar(42, 28) {
        agua(this, 21, 20, 19, 5)
        sprite(barco, 1, 0)
    } }

    /** O barco de pesca do Seu Saba, 72×72 (4×2 tiles): o mastro, a vela enrolada, a rede no costado e o lampião na proa. */
    val BARCO_DE_PESCA: Sprite by lazy {
        val barco = Obra.peca(72, 68, sombra = false) { p ->
            // O mastro e a vela enrolada.
            p.retangulo(33, 4, 3, 42, MADEIRA[2])
            p.linhaV(33, 4, 42, MADEIRA[4])
            p.linha(18, 14, 52, 10, MADEIRA[1])
            for (k in 0..3) p.linha(18, 15 + k, 52, 11 + k, tomDaRampa(CREME, 0.8f - k * 0.18f, k, 0, false))
            for (x in 22..50 step 7) p.linhaV(x, 15 - (x - 18) / 9, 6, JUNCO[1])
            p.linha(34, 4, 66, 38, JUNCO[1])
            p.linha(34, 4, 6, 38, JUNCO[1])
            p.poligono(listOf(36f to 4f, 46f to 6f, 36f to 9f)) { x, y -> tomDaRampa(VERMELHO, 0.8f - 0.05f * (x - 36), x, y) }
            // O casco, com a proa alta à direita.
            p.poligono(listOf(3f to 42f, 60f to 44f, 70f to 34f, 62f to 58f, 54f to 63f, 12f to 63f)) { x, y ->
                if ((y - 42) % 5 == 4) TABUA[0] else tomDaRampa(TABUA, 0.78f - 0.02f * (y - 42) - 0.003f * x, x, y)
            }
            p.linha(3, 42, 60, 44, MADEIRA[4])
            p.linha(60, 44, 70, 34, MADEIRA[4])
            p.linha(3, 43, 60, 45, MADEIRA[2])
            // A cabine baixa.
            p.retangulo(10, 32, 16, 11, TABUA[2])
            p.linhaV(10, 32, 11, TABUA[4])
            p.retangulo(8, 30, 20, 3, VERMELHO[1])
            p.linhaH(8, 30, 20, VERMELHO[3])
            p.retangulo(14, 35, 6, 5, LUZ)
            p.retangulo(15, 36, 3, 3, MIOLO)
            // A rede no costado, com as boias.
            for (y in 0 until 12) for (x in 0 until 18) if (((x + y) % 4 == 0 || (x - y).mod(4) == 0) && y < 12 - abs(x - 9) / 2) p.ponto(38 + x, 46 + y, JUNCO[3])
            for (x in listOf(39, 45, 51)) p.esfera(x + 0.5f, 46.5f, 2f, 2f, VERMELHO)
            // O lampião da proa.
            p.linha(66, 36, 69, 28, FERRO[2])
            p.retangulo(66, 21, 5, 7, LUZ)
            p.retangulo(67, 22, 3, 5, MIOLO)
            p.linhaH(66, 20, 5, FERRO[1])
            p.linhaH(66, 28, 5, FERRO[1])
        }
        Sprite.desenhar(74, 72) {
            agua(this, 36, 64, 34, 6)
            sprite(barco, 1, 0)
        }
    }

    /** Uma rede de pesca secando entre duas estacas, 34×34 (2×1 tiles), com as boias e dois peixes. */
    val REDE: Sprite by lazy {
        Obra.peca(34, 34) { p ->
            for (x in listOf(3, 29)) {
                p.retangulo(x, 3, 2, 29, MADEIRA[1])
                p.linhaV(x, 3, 29, MADEIRA[3])
            }
            p.linhaH(2, 5, 30, MADEIRA[2])
            for (x in 5..28) {
                val n = (x - 16.5f) / 12f
                val fundo = 24 - (n * n * 9f).toInt()
                for (y in 6..fundo) if ((x + y) % 4 == 0 || (x - y).mod(4) == 0) p.ponto(x, y, JUNCO[if (y < 14) 4 else 3])
                if (x % 5 == 0) p.circuloCheio(x, fundo + 1, 1, VERMELHO[2])
            }
            for ((x, y) in listOf(11 to 12, 20 to 15)) {
                p.elipseCheia(x, y, 3, 1, Cor.rgb(0x9CB8C0))
                p.ponto(x - 2, y, ESCURO)
                p.linhaV(x + 4, y - 1, 3, Cor.rgb(0x6C8890))
            }
        }
    }

    /** As estacas de um deque de [tiles] tiles, 16 de altura: vão na fileira de água logo abaixo das tábuas. */
    fun estacas(tiles: Int): Sprite = Sprite.desenhar(tiles * TILE, 16) {
        val largura = tiles * TILE
        for (y in 0 until 7) for (x in 0 until largura) if (limiarBayer(x, y) < 0.8f - y * 0.1f) ponto(x, y, Cor.comAlfa(0x0C1A20, 200))
        retangulo(0, 0, largura, 2, Paleta.MADEIRA1)
        linhaH(0, 2, largura, Paleta.MADEIRA0)
        for (x in 3 until largura step 13) {
            retangulo(x, 0, 3, 12, Paleta.MADEIRA1)
            linhaV(x, 0, 12, Paleta.MADEIRA3)
            linhaV(x + 2, 0, 12, Paleta.MADEIRA0)
            linhaH(x - 2, 12, 7, Cor.comAlfa(0xC8E0D8, 150))
            linhaH(x - 1, 13, 5, Cor.comAlfa(0x12262A, 140))
        }
    }

    /** O lampião dos deques, 16×38: a lanterna de papel pendurada num junco torto. */
    val LANTERNA: Sprite by lazy {
        Obra.peca(16, 38) { p ->
            p.linhaV(4, 6, 30, MADEIRA[1])
            p.linhaV(3, 6, 30, MADEIRA[3])
            p.linha(4, 6, 7, 2, MADEIRA[2])
            p.linha(7, 2, 11, 3, MADEIRA[2])
            p.linhaV(11, 3, 4, JUNCO[1])
            p.esfera(11.5f, 12f, 3.8f, 5f, cores(0xC06020, 0xF0A038, 0xFFD870, 0xFFF6C8), brilho = 0.12f)
            p.linhaH(9, 7, 5, FERRO[1])
            p.linhaH(9, 17, 5, FERRO[1])
            for (y in listOf(10, 13)) p.linhaH(8, y, 7, Cor.comAlfa(0xC06020, 120))
        }
    }

    /** Uma barraca dos retirantes, 40×36 (2×2 tiles), de panos remendados. [cor] vai de 0 a 2. */
    fun barraca(cor: Int): Sprite = Obra.peca(40, 36) { p ->
        val pano = listOf(cores(0x4C4030, 0x7C6A4C, 0xAC9870, 0xD4C498), cores(0x2C3C4C, 0x4C6478, 0x7C94A4, 0xACC0C8), cores(0x50302C, 0x80504A, 0xB07C6C, 0xD8AC94))[cor % 3]
        p.poligono(listOf(19f to 3f, 21f to 3f, 38f to 33f, 2f to 33f)) { x, y ->
            val dobra = if ((x + y / 3) % 7 == 0) -0.2f else 0f
            tomDaRampa(pano, 0.9f - 0.016f * (x - 2) - 0.005f * y + dobra, x, y)
        }
        // Os remendos, a corda e a entrada, com a luz de uma vela.
        for ((i, r) in listOf(Triple(10, 20, 5), Triple(28, 16, 4), Triple(30, 26, 5)).withIndex()) {
            val outro = listOf(VERMELHO[2], CREME[1], JUNCO[2])[(i + cor) % 3]
            p.retangulo(r.first, r.second, r.third, r.third - 1, outro)
            p.linhaH(r.first, r.second - 1, r.third, ESCURO)
        }
        p.poligono(listOf(20f to 12f, 26f to 33f, 14f to 33f)) { x, y -> if (y > 26 && abs(x - 20) < 4) Cor.rgb(0xC87830) else ESCURO }
        p.ponto(20, 29, MIOLO)
        p.linhaV(20, 0, 4, MADEIRA[2])
        p.linha(20, 3, 1, 34, JUNCO[1])
        p.linha(20, 3, 39, 34, JUNCO[1])
    }

    /** Uma cesta de novelos de lã, 18×16 (1 tile). */
    val NOVELOS: Sprite by lazy {
        Obra.peca(18, 17) { p ->
            p.esfera(5.5f, 6f, 4f, 4f, VERMELHO)
            p.esfera(12f, 5f, 4f, 4f, cores(0x1C3C5C, 0x2C6088, 0x5C9CC8, 0x9CD0E8))
            p.esfera(9f, 3.5f, 3f, 3f, cores(0x8C6414, 0xC89428, 0xF0C848, 0xFFF0A0))
            for (y in 8..14) p.linhaH(2 + (y - 8) / 3, y, 14 - (y - 8) / 3 * 2, JUNCO[if (y % 2 == 0) 3 else 1])
            for (x in 3..14 step 3) p.linhaV(x, 9, 5, JUNCO[2])
            p.linha(3, 8, 1, 14, VERMELHO[2])
        }
    }

    // ---- A Tapeçaria das Eras -------------------------------------------------------------------------------------

    /** As cores de cada herói da Aurora na tapeçaria: e do Rei Demônio que vem depois dele. */
    private val ERAS = listOf(
        cores(0x143C6C, 0x2C6CB0, 0x5CA4E0), cores(0x5C1420, 0xB02C34, 0xE86850), cores(0x1C4C24, 0x3C8C40, 0x80C860), cores(0x4C2468, 0x8848B0, 0xC088E0),
        cores(0x7C4410, 0xC88020, 0xF8C050), cores(0x14504C, 0x2C9088, 0x70D0C0), cores(0x3C3C48, 0x787888, 0xC0C0CC),
    )

    /** Quantos pares de herói e rei a tapeçaria mostra. */
    val PARES get() = ERAS.size

    /** A cor que o herói e o rei do par [i] têm em comum. */
    internal fun corDaEra(i: Int): Int = ERAS[i % ERAS.size][2]

    /**
     * Um painel da Tapeçaria das Eras, 16×44, para a parede: o herói do par [i] embaixo do sol, ou o [rei] que veio depois
     * dele, embaixo do eclipse, com as mesmas cores.
     */
    fun painel(i: Int, rei: Boolean): Sprite = Sprite.desenhar(16, 46) {
        val c = ERAS[i % ERAS.size]
        moldura(this)
        val ceu = if (rei) cores(0x14101C, 0x2A1C34, 0x4A2C48) else cores(0x4C84A8, 0x88B8C8, 0xD8DCB8)
        for (y in 4 until 38) for (x in 2 until 14) ponto(x, y, if ((x + y) % 2 == 0) tomDaRampa(ceu, (y - 4) / 34f, x, y, false) else Cor.misturar(tomDaRampa(ceu, (y - 4) / 34f, x, y, false), ESCURO, 0.14f))
        for (x in 2 until 14) for (y in 33 until 38) ponto(x, y, if (rei) Cor.rgb(0x3A1C20) else Cor.rgb(0x6C8C3C))
        if (rei) {
            circuloCheio(8, 10, 4, Cor.rgb(0xC83028))
            circuloCheio(8, 10, 3, Cor.rgb(0x0C0810))
            // Os chifres, a capa e as garras: a cor é a mesma do herói.
            linha(5, 17, 3, 13, OSSO[1])
            linha(10, 17, 12, 13, OSSO[1])
            retangulo(5, 17, 6, 5, c[0])
            ponto(6, 19, Cor.rgb(0xFF5030))
            ponto(9, 19, Cor.rgb(0xFF5030))
            for (y in 22 until 35) {
                val m = 2 + (y - 22) / 3
                for (x in 8 - m until 8 + m) ponto(x, y, c[if (x < 8 - m / 2) 2 else if (x < 8 + m / 2) 1 else 0])
            }
            linhaV(8, 23, 10, Cor.rgb(0x0C0810))
        } else {
            circuloCheio(8, 9, 3, Cor.rgb(0xF8D048))
            ponto(7, 8, Cor.rgb(0xFFF8D0))
            for (a in 0 until 8) ponto(8 + (cos(a * PI / 4) * 5.4).roundToInt(), 9 + (sin(a * PI / 4) * 5.4).roundToInt(), Cor.rgb(0xF8E8A0))
            retangulo(6, 18, 4, 4, Cor.rgb(0xE8B890))
            linhaH(6, 17, 4, Cor.rgb(0x5C3820))
            retangulo(5, 22, 6, 7, c[1])
            linhaV(5, 22, 7, c[2])
            linhaV(10, 22, 7, c[0])
            retangulo(6, 29, 2, 5, c[0])
            retangulo(9, 29, 2, 5, c[0])
            // A espada erguida.
            linhaV(12, 13, 10, Cor.rgb(0xE8F0F0))
            linhaH(11, 22, 3, Cor.rgb(0xF8D048))
        }
        franja(this)
    }

    /** O painel que falta, 16×44: o do herói de agora, só com o desenho a carvão e os fios soltos. */
    val PAINEL_VAZIO: Sprite by lazy {
        Sprite.desenhar(16, 46) {
            moldura(this)
            for (y in 4 until 38) for (x in 2 until 14) ponto(x, y, tomDaRampa(CREME, 0.7f - if (x % 2 == 0) 0.12f else 0f, x, y))
            val carvao = Cor.rgb(0x6C6058)
            linhaH(6, 17, 4, carvao)
            linhaV(5, 18, 4, carvao)
            linhaV(10, 18, 4, carvao)
            linha(5, 22, 4, 30, carvao)
            linha(10, 22, 11, 30, carvao)
            linhaV(7, 30, 4, carvao)
            linhaV(9, 30, 4, carvao)
            linhaV(12, 13, 9, carvao)
            // A linha vermelha, que a Tsumugi ainda não sabe se usa.
            linha(3, 26, 8, 28, VERMELHO[2])
            linha(8, 28, 13, 25, VERMELHO[2])
            linhaV(13, 25, 16, VERMELHO[2])
            franja(this)
        }
    }

    private fun moldura(p: Pincel) {
        p.linhaH(0, 1, 16, MADEIRA[3])
        p.linhaH(0, 2, 16, MADEIRA[0])
        p.retangulo(0, 3, 16, 37, Cor.rgb(0x5C3018))
        for (y in 3 until 40 step 3) {
            p.ponto(1, y, Cor.rgb(0xD8A040))
            p.ponto(14, y, Cor.rgb(0xD8A040))
        }
    }

    private fun franja(p: Pincel) {
        for (x in 0 until 16) p.linhaV(x, 40, 2 + x % 2, if (x % 3 == 0) Cor.rgb(0xD8A040) else Cor.rgb(0x8C5428))
    }

    /** O tear da Tsumugi, 56×58 (3×2 tiles): a urdidura esticada e o painel novo pela metade. */
    val TEAR: Sprite by lazy {
        Obra.peca(56, 58) { p ->
            for (x in listOf(3, 47)) {
                p.retangulo(x, 3, 5, 51, MADEIRA[1])
                p.linhaV(x, 3, 51, MADEIRA[3])
                p.linhaV(x + 4, 3, 51, MADEIRA[0])
            }
            for (y in listOf(5, 42)) {
                p.retangulo(2, y, 52, 4, MADEIRA[2])
                p.linhaH(2, y, 52, MADEIRA[4])
                p.linhaH(2, y + 3, 52, MADEIRA[0])
            }
            for (x in 10 until 46 step 2) p.linhaV(x, 9, 33, if (x % 4 == 0) CREME[2] else CREME[1])
            // O pano já tecido, embaixo: o pé do herói novo e o chão verde.
            for (y in 28 until 42) for (x in 9 until 47) {
                val cor = when {
                    y > 37 -> Cor.rgb(0x6C8C3C)
                    x in 24..31 && y > 30 -> SOPA[if (x < 28) 2 else 1]
                    else -> Cor.rgb(0x88B8C8)
                }
                p.ponto(x, y, if ((x + y) % 2 == 0) cor else Cor.misturar(cor, ESCURO, 0.16f))
            }
            for (x in 9 until 47) if (ruido(x, 4, 8) % 3 == 0) p.ponto(x, 27, Cor.rgb(0x88B8C8))
            // A lançadeira, com o fio vermelho.
            p.elipseCheia(36, 25, 5, 1, MADEIRA[4])
            p.linha(31, 25, 12, 27, VERMELHO[2])
            // O banco.
            p.retangulo(18, 50, 20, 3, MADEIRA[2])
            p.linhaH(18, 50, 20, MADEIRA[4])
            p.linhaV(20, 53, 4, MADEIRA[1])
            p.linhaV(35, 53, 4, MADEIRA[1])
        }
    }

    // ---- O que a água guarda ----------------------------------------------------------------------------------------

    /** O casco de um barco naufragado, 76×52 (4×2 tiles): as costelas de fora e o musgo. */
    val NAUFRAGIO: Sprite by lazy {
        Obra.peca(76, 52) { p ->
            p.poligono(listOf(3f to 30f, 20f to 22f, 60f to 24f, 73f to 14f, 68f to 42f, 56f to 48f, 14f to 48f)) { x, y ->
                val buraco = (x - 40) * (x - 40) / 150f + (y - 36) * (y - 36) / 42f
                when {
                    buraco < 1f -> if (buraco < 0.7f) ESCURO else TABUA[0]
                    (y + x / 9) % 6 == 5 -> TABUA[0]
                    ruido(x / 3, y / 2, 21) % 7 == 0 -> LODO[3]
                    else -> tomDaRampa(TABUA, 0.72f - 0.018f * (y - 20) - 0.003f * x, x, y)
                }
            }
            // As costelas e o mastro quebrado.
            for (x in listOf(12, 22, 50, 58)) {
                p.linha(x, 28, x - 3, 12, TABUA[3])
                p.linha(x + 1, 28, x - 2, 12, TABUA[1])
            }
            p.linha(34, 26, 44, 3, MADEIRA[2])
            p.linha(35, 26, 45, 3, MADEIRA[1])
            p.linha(36, 26, 46, 4, MADEIRA[0])
            p.poligono(listOf(43f to 6f, 58f to 12f, 50f to 14f, 54f to 20f, 41f to 14f)) { x, y -> tomDaRampa(CREME, 0.5f - 0.02f * (x - 41), x, y) }
            for ((x, h) in listOf(8 to 6, 27 to 5, 62 to 8, 69 to 7)) p.linhaV(x, 40, h, LODO[4])
        }
    }

    /** O chifre de pedra que sai da água, 36×44 (2×1 tiles): torcido, coberto de musgo, grande demais para um bicho. */
    val CHIFRE_DE_PEDRA: Sprite by lazy {
        Obra.peca(36, 44) { p ->
            for (k in 0..60) {
                val f = k / 60f
                val x = 11f + 14f * f * f + 5f * sin(f * 2.4f)
                val y = 39f - 35f * f
                val r = 7.5f * (1f - f) + 1.2f
                p.esfera(x, y, r, r * 0.8f, if (k % 9 in 0..2) listOf(PEDRA[0], PEDRA[1], PEDRA[2], PEDRA[3]) else PEDRA)
            }
            for ((x, y) in listOf(7 to 36, 11 to 32, 8 to 30, 15 to 27, 13 to 35, 18 to 22)) {
                p.circuloCheio(x, y, 1, LODO[3])
                p.ponto(x, y - 1, LODO[4])
            }
        }.let { s -> Sprite.desenhar(38, 46) {
            agua(this, 15, 40, 14, 4)
            sprite(s, 0, 0)
        } }
    }

    /** O lodo vivo que fecha a estrada, 48×64 (1×4 tiles): sobe, borbulha e segura quem pisa. */
    val LODO_NA_ESTRADA: Sprite by lazy {
        Obra.peca(48, 66) { p ->
            for ((x, y, r) in listOf(Triple(24, 12, 12), Triple(18, 26, 14), Triple(29, 38, 15), Triple(21, 52, 14))) p.esfera(x.toFloat(), y.toFloat(), r.toFloat(), r * 0.8f, LODO)
            for ((x, y) in listOf(20 to 8, 13 to 22, 30 to 32, 24 to 47, 34 to 42, 16 to 50)) {
                p.circuloCheio(x, y, 2, LODO[4])
                p.ponto(x - 1, y - 1, CALDO[3])
            }
            // Uma roda, uma mão de poste e um osso, engolidos pela metade.
            p.linha(33, 20, 41, 4, MADEIRA[2])
            p.linha(34, 20, 42, 4, MADEIRA[0])
            p.retangulo(35, 3, 11, 6, MADEIRA[2])
            p.linhaH(35, 3, 11, MADEIRA[4])
            p.linha(8, 44, 15, 36, OSSO[2])
            p.circuloCheio(8, 44, 1, OSSO[3])
            p.linha(38, 58, 44, 50, OSSO[1])
        }
    }

    // ---- O Brejo Faminto ------------------------------------------------------------------------------------------

    /** O telhado de uma casa engolida, 60×40 (3×2 tiles): só o junco, a chaminé e o alto da janela. */
    fun telhadoAfundado(v: Int): Sprite = Obra.peca(60, 40, sombra = false) { p ->
        // O lodo em volta.
        p.elipseCheia(30, 34, 29, 5, LODO[0])
        p.elipseCheia(29, 33, 27, 4, LODO[1])
        // A parede que sobra e a janela, com ninguém dentro.
        p.poligono(listOf(9f to 22f, 51f to 24f, 50f to 33f, 9f to 34f)) { x, y -> if ((x - 9) % 5 == 4) TABUA[0] else tomDaRampa(TABUA, 0.55f - 0.02f * (y - 22), x, y) }
        p.retangulo(25, 26, 9, 7, ESCURO)
        p.linhaH(24, 25, 11, TABUA[3])
        p.linhaV(29, 26, 7, TABUA[2])
        // O telhado de junco, torto.
        p.poligono(listOf(14f to 8f, 46f to 5f, 58f to 25f, 2f to 25f)) { x, y ->
            val palha = if ((x * 3 + y * 5) % 11 == 0) -0.22f else 0f
            tomDaRampa(JUNCO, 0.84f - 0.02f * (y - 5) - 0.004f * x + palha, x, y)
        }
        for (x in 3 until 58 step 3) p.linhaV(x, 24, 2 + ruido(x, v, 6) % 3, JUNCO[1])
        p.linha(14, 8, 46, 5, JUNCO[4])
        for (k in 0 until 14) p.ponto(8 + ruido(k, v, 7) % 44, 9 + ruido(k, v, 9) % 14, LODO[3])
        if (v % 2 == 0) {
            p.retangulo(38, 0, 7, 11, PEDRA[1])
            p.linhaV(38, 0, 11, PEDRA[3])
            p.linhaH(37, 0, 9, PEDRA[3])
        } else {
            // O cata-vento de galo, parado.
            p.linhaV(30, 0, 7, FERRO[2])
            p.linhaH(26, 2, 9, FERRO[3])
            p.ponto(35, 1, FERRO[3])
            p.ponto(26, 1, FERRO[3])
        }
        for (x in listOf(6, 20, 41, 53)) p.linhaH(x, 34 + x % 3, 5, LODO[4])
    }

    /** A torre do sino da vila engolida, 60×96 (2×2 tiles): torta, com o sino mudo e o lodo até a porta. */
    val SINO_TORTO: Sprite by lazy {
        Obra.peca(60, 96, sombra = false) { p ->
            p.elipseCheia(26, 89, 25, 5, LODO[0])
            p.elipseCheia(25, 88, 22, 4, LODO[1])
            // O tombo: cada fileira anda um pouco para a direita.
            fun torto(y: Int) = ((88 - y) * 0.2f).roundToInt()
            for (y in 34..88) {
                val meia = 12 + (y - 34) / 18
                for (x in -meia..meia) {
                    val n = x / meia.toFloat()
                    val fiada = (y - 34) / 6
                    val junta = (y - 34) % 6 == 5 || (x + 40 + fiada % 2 * 4) % 8 == 0
                    p.ponto(24 + torto(y) + x, y, if (junta) PEDRA[0] else tomDaRampa(PEDRA, 0.62f - 0.3f * n + (ruido((x + 40) / 8, fiada, 12) % 5 - 2) * 0.04f, x + 40, y))
                }
            }
            // A sineira, com o sino verde.
            p.retangulo(24 + torto(28) - 12, 20, 25, 15, PEDRA[1])
            p.retangulo(24 + torto(28) - 8, 20, 17, 15, ESCURO)
            for (s in listOf(-12, 9)) for (y in 20 until 35) p.linhaH(24 + torto(28) + s, y, 4, PEDRA[if (s < 0) 3 else 1])
            val sx = 24 + torto(28)
            p.esfera(sx + 0.5f, 27f, 5f, 5f, cores(0x1C3C38, 0x34685C, 0x5C9C84, 0xA0D8B8))
            p.retangulo(sx - 6, 29, 13, 3, Cor.rgb(0x34685C))
            p.linhaH(sx - 6, 29, 13, Cor.rgb(0xA0D8B8))
            p.ponto(sx, 33, Paleta.OURO2)
            // O telhado em ponta, com buracos.
            for (y in 2..20) {
                val m = (y - 2) * 0.86f
                val cx = 24 + torto(y)
                for (x in (cx - m).toInt()..(cx + m).toInt()) if (ruido(x / 2, y / 2, 33) % 9 != 0) p.ponto(x, y, tomDaRampa(cores(0x2C2430, 0x4C4054, 0x74647C, 0xA090A4), 0.75f - 0.4f * (x - cx + m) / (2f * m + 1f), x, y))
            }
            // A porta engolida e os cipós.
            p.elipseCheia(24 + torto(80), 82, 6, 9, ESCURO)
            p.retangulo(18 + torto(80), 82, 13, 6, ESCURO)
            for ((x, y0, y1) in listOf(Triple(16, 44, 70), Triple(20, 36, 58), Triple(40, 50, 78))) for (y in y0..y1) p.ponto(x + (sin(y * 0.4f) * 1.5f).toInt(), y, LODO[if (y % 3 == 0) 4 else 3])
            for (x in listOf(3, 14, 33, 44)) p.linhaH(x, 88 + x % 3, 6, LODO[3])
        }
    }

    /**
     * A cabana da Bruxa, 120×108 (6×3 tiles): o casco de um barco virado, em cima de raízes que andam, com potes acesos
     * pendurados, a janela verde e uma caveira de boi na porta.
     */
    val CABANA_DA_BRUXA: Sprite by lazy {
        Obra.peca(120, 108) { p ->
            // As raízes: quatro pernas grossas, tortas.
            for ((x0, x1, y1) in listOf(Triple(26, 10, 104), Triple(44, 40, 106), Triple(76, 82, 106), Triple(94, 112, 103))) {
                for (k in 0..40) {
                    val f = k / 40f
                    val x = x0 + (x1 - x0) * f + sin(f * 5f) * 3f
                    p.esfera(x, 74 + (y1 - 74) * f, 6.5f - 3f * f, 4f, cores(0x1C1620, 0x3A2E34, 0x5C4C48, 0x84705C))
                }
            }
            // O escuro embaixo da casa e o fogo verde de um lampião no chão.
            p.retangulo(30, 78, 62, 12, Cor.rgb(0x0E1210))
            // As paredes de tábua torta.
            p.poligono(listOf(20f to 50f, 100f to 47f, 96f to 82f, 24f to 84f)) { x, y ->
                if ((x + y / 6) % 7 == 6) TABUA[0] else tomDaRampa(TABUA, 0.6f - 0.012f * (y - 47) - 0.0025f * x + (ruido((x + y / 6) / 7, 2, 5) % 3 - 1) * 0.07f, x, y)
            }
            // O telhado: o casco virado, com a quilha em cima.
            for (y in 10..52) {
                val f = (y - 10) / 42f
                val meia = 56f * sqrt((f * (2f - f)).coerceIn(0f, 1f))
                val cx = 60f + (1f - f) * 5f
                for (x in (cx - meia).toInt()..(cx + meia).toInt()) {
                    val n = (x - cx) / (meia + 0.01f)
                    val tabua = ((y - 10) + (n * n * 8f).toInt()) / 6
                    val junta = ((y - 10) + (n * n * 8f).toInt()) % 6 == 5
                    val v = 0.72f - 0.34f * n - 0.3f * f + (ruido(tabua, (x / 24), 15) % 5 - 2) * 0.05f
                    p.ponto(x, y, if (junta) Cor.rgb(0x1A1418) else if (ruido(x / 3, y / 2, 19) % 11 == 0) LODO[3] else tomDaRampa(cores(0x2A2024, 0x4A3834, 0x70584A, 0x9C8068), v, x, y))
                }
            }
            p.linha(18, 34, 64, 9, Cor.rgb(0xC0A888))
            p.linha(64, 9, 112, 38, Cor.rgb(0x4A3834))
            p.retangulo(3, 50, 114, 3, Cor.rgb(0x2A2024))
            p.linhaH(3, 50, 114, Cor.rgb(0x9C8068))
            // A chaminé torta.
            for (y in 0..22) {
                val x = 84 + (sin(y * 0.3f) * 3f).toInt()
                p.retangulo(x, y, 7, 1, PEDRA[1])
                p.ponto(x, y, PEDRA[3])
                p.ponto(x + 6, y, PEDRA[0])
            }
            p.retangulo(82, 0, 11, 3, PEDRA[2])
            // A janela redonda, com a luz do caldo.
            p.circuloCheio(35, 65, 8, TABUA[0])
            p.circuloCheio(35, 65, 7, CALDO[1])
            p.circuloCheio(35, 65, 5, CALDO[3])
            p.circuloCheio(34, 64, 2, CALDO[4])
            p.linhaV(35, 58, 15, TABUA[0])
            p.linhaH(28, 65, 15, TABUA[0])
            // A porta, com a caveira de boi e a escada.
            p.elipseCheia(66, 66, 10, 13, TABUA[0])
            p.elipseCheia(66, 67, 8, 11, ESCURO)
            p.retangulo(56, 67, 21, 17, TABUA[0])
            p.retangulo(58, 67, 17, 17, ESCURO)
            p.elipseCheia(66, 78, 6, 5, Cor.comAlfa(0x64A830, 90))
            p.esfera(66.5f, 53f, 5f, 4f, OSSO)
            p.retangulo(64, 55, 5, 5, OSSO[2])
            p.linha(61, 51, 55, 47, OSSO[1])
            p.linha(72, 51, 78, 47, OSSO[1])
            p.ponto(64, 53, ESCURO)
            p.ponto(68, 53, ESCURO)
            for (k in 0 until 4) {
                p.retangulo(57 - k, 85 + k * 5, 20 + k * 2, 3, TABUA[2])
                p.linhaH(57 - k, 85 + k * 5, 20 + k * 2, TABUA[4])
            }
            // Os potes acesos, pendurados no beiral.
            for ((i, x) in listOf(9, 18, 48, 86, 96, 108).withIndex()) {
                val h = 5 + ruido(i, 3, 2) % 7
                p.linhaV(x, 53, h, JUNCO[1])
                val c = if (i % 2 == 0) cores(0x24406C, 0x4C7CB8, 0x9CCCF0, 0xF0FCFF) else cores(0x1C5C2C, 0x48B048, 0xA8E860, 0xF4FFD0)
                p.esfera(x + 0.5f, 53f + h + 4f, 3.4f, 4f, c)
                p.linhaH(x - 2, 53 + h, 5, JUNCO[2])
            }
        }
    }

    /**
     * O caldeirão da Bruxa, 80×70 (4×2 tiles): do tamanho de uma casa, no fogo verde. E uma casa, aliás, já está lá
     * dentro.
     */
    val CALDEIRAO: Sprite by lazy {
        Obra.peca(80, 70) { p ->
            caldeirao(p, 40, 27, 34, 46, CALDO)
            // O caldo gira devagar, em volta da casa.
            for (y in -8..8) for (x in -31..31) {
                val d = sqrt((x * x) / 1024f + (y * y) / 81f)
                if (d > 1f) continue
                val v = 0.62f - 0.2f * d + 0.24f * sin(d * 11f + atan2(y * 3.6f, x.toFloat()) * 2f)
                p.ponto(40 + x, 28 + y, tomDaRampa(CALDO, v, x + 40, y + 28))
            }
            // A casa engolida: a empena com a janela ainda acesa, o telhado e a chaminé.
            p.retangulo(50, 5, 5, 10, PEDRA[1])
            p.linhaV(50, 5, 10, PEDRA[3])
            p.linhaH(49, 5, 7, PEDRA[3])
            p.poligono(listOf(33f to 9f, 54f to 11f, 62f to 27f, 43f to 29f)) { x, y ->
                tomDaRampa(JUNCO, 0.74f - 0.012f * (y - 9) - if ((x * 2 + y * 3) % 9 < 2) 0.2f else 0f, x, y)
            }
            p.poligono(listOf(33f to 10f, 43f to 29f, 23f to 29f)) { x, y -> if ((x - 23) % 5 == 4) TABUA[1] else tomDaRampa(TABUA, 0.85f - 0.012f * (x - 23), x, y) }
            p.linha(33, 8, 22, 28, JUNCO[4])
            p.linha(33, 9, 23, 28, JUNCO[1])
            p.linha(33, 8, 43, 28, JUNCO[0])
            p.linha(33, 8, 54, 10, JUNCO[4])
            p.retangulo(30, 19, 6, 6, ESCURO)
            p.retangulo(31, 20, 4, 4, LUZ)
            p.linhaV(33, 20, 4, ESCURO)
            // A roda de uma carroça e as bolhas.
            p.circuloCheio(14, 27, 5, MADEIRA[0])
            p.circuloCheio(14, 27, 4, MADEIRA[2])
            p.circuloCheio(14, 27, 3, CALDO[1])
            p.linhaV(14, 23, 9, MADEIRA[2])
            p.linhaH(10, 27, 9, MADEIRA[2])
            for ((x, y, r) in listOf(Triple(22, 32, 2), Triple(50, 33, 2), Triple(35, 33, 3), Triple(65, 28, 2), Triple(60, 32, 1))) {
                p.circuloCheio(x, y, r, CALDO[3])
                p.ponto(x - 1, y - 1, CALDO[4])
            }
            // Os rebites, os pés e o fogo verde na frente.
            for (x in 14..66 step 8) {
                p.ponto(x, 43 - abs(x - 40) / 9, FERRO[4])
                p.ponto(x + 1, 44 - abs(x - 40) / 9, FERRO[0])
            }
            for (x in listOf(18, 62)) {
                p.poligono(listOf(x - 5f to 52f, x + 5f to 52f, x + 1f to 68f, x - 1f to 68f)) { _, _ -> FERRO[1] }
                p.linha(x - 4, 53, x - 1, 66, FERRO[3])
            }
            for (x in 8..68 step 10) {
                p.linha(x, 68, x + 9, 65, MADEIRA[2])
                p.linha(x, 69, x + 9, 66, MADEIRA[0])
            }
            fogo(p, 8, 72, 68, 14, FOGO_VERDE)
        }
    }

    /** A prateleira de potes com nomes, 34×36 (2×1 tiles): em cada um, uma luz que respira. */
    val POTES: Sprite by lazy {
        Obra.peca(34, 36) { p ->
            for (x in listOf(2, 30)) {
                p.retangulo(x, 4, 2, 30, TABUA[1])
                p.linhaV(x, 4, 30, TABUA[3])
            }
            for ((k, y) in listOf(16, 31).withIndex()) {
                p.retangulo(1, y, 32, 3, TABUA[2])
                p.linhaH(1, y, 32, TABUA[4])
                for ((i, x) in listOf(5, 13, 21).withIndex()) {
                    val luz = (i + k) % 3
                    val c = listOf(cores(0x24406C, 0x4C7CB8, 0x9CCCF0, 0xF0FCFF), cores(0x5C4C44, 0x8C7868, 0xB8A48C, 0xDCCCB0), cores(0x3C2C64, 0x7050A8, 0xB094E0, 0xF4ECFF))[luz]
                    p.esfera(x + 3.5f, y - 5f, 3.6f, 4.6f, c, brilho = 0.05f)
                    p.retangulo(x + 1, y - 11, 5, 2, JUNCO[2])
                    p.retangulo(x + 2, y - 4, 4, 2, CREME[2])
                    p.linhaH(x + 2, y - 3, 3, ESCURO)
                }
            }
        }
    }

    /** Um pote de barro com nome, 14×18 (1 tile). [luz]: 0 apagado, 1 azul, 2 lilás. */
    fun pote(luz: Int): Sprite = Obra.peca(14, 18) { p ->
        val c = listOf(cores(0x5C4C44, 0x8C7868, 0xB8A48C, 0xDCCCB0), cores(0x24406C, 0x4C7CB8, 0x9CCCF0, 0xF0FCFF), cores(0x3C2C64, 0x7050A8, 0xB094E0, 0xF4ECFF))[luz % 3]
        p.esfera(7f, 10f, 5.4f, 6f, c, brilho = 0.04f)
        p.retangulo(4, 2, 6, 3, JUNCO[2])
        p.linhaH(4, 2, 6, JUNCO[4])
        p.retangulo(4, 9, 6, 4, CREME[2])
        p.linhaH(5, 10, 4, ESCURO)
        p.linhaH(5, 12, 3, ESCURO)
    }

    /**
     * A boca do Brejo Faminto, 84×76 (4×2 tiles): duas árvores pretas que se dobram uma para a outra, com raízes no lugar
     * dos dentes e potes acesos pendurados.
     */
    val BOCA_DO_BREJO: Sprite by lazy {
        val casca = cores(0x120E16, 0x241C26, 0x3E3238, 0x5E4E4C, 0x84705E)
        Obra.peca(84, 76, sombra = false) { p ->
            // O escuro de dentro, com uma luz de caldo lá no fundo.
            for (y in 18..72) for (x in 14..70) {
                val meia = 27f * sqrt((1f - ((y - 72f) / 54f) * ((y - 72f) / 54f)).coerceAtLeast(0f))
                if (abs(x - 42) > meia) continue
                val d = sqrt(((x - 42) * (x - 42)) / 300f + ((y - 60) * (y - 60)) / 420f)
                p.ponto(x, y, if (d < 1f && limiarBayer(x, y) < 0.75f - d * 0.8f) Cor.rgb(0x2C5C28) else if (d < 1.4f && limiarBayer(x, y) < 0.5f) Cor.rgb(0x16301C) else ESCURO)
            }
            // Dois olhos que ninguém jura ter visto.
            for (x in listOf(36, 47)) {
                p.retangulo(x, 40, 2, 2, CALDO[3])
                p.ponto(x, 40, CALDO[4])
            }
            // Os troncos: sobem abertos e se fecham em cima.
            for (lado in listOf(-1, 1)) for (k in 0..70) {
                val f = k / 70f
                val x = 42 + lado * (33f * sqrt(1f - f * f * 0.97f) + 2f * sin(f * 9f))
                val y = 72f - 56f * f
                p.esfera(x, y, 7.5f - 3.6f * f, 5.5f - 2f * f, casca)
            }
            // Os galhos, como dedos.
            for ((x0, y0, x1, y1) in listOf(listOf(14, 36, 2, 20), listOf(18, 28, 8, 8), listOf(28, 18, 24, 2), listOf(70, 36, 82, 22), listOf(66, 28, 76, 8), listOf(56, 18, 60, 2), listOf(42, 15, 42, 3))) {
                p.linha(x0, y0, x1, y1, casca[2])
                p.linha(x0 + 1, y0, x1, y1, casca[1])
                p.linha((x0 + x1) / 2, (y0 + y1) / 2, x1 + (if (x1 < 42) 5 else -5), y1 + 2, casca[2])
            }
            // Os dentes: raízes que descem e estacas que sobem.
            for ((x, y, h) in listOf(Triple(25, 30, 12), Triple(31, 24, 14), Triple(38, 21, 10), Triple(46, 21, 13), Triple(53, 24, 11), Triple(59, 30, 14))) {
                for (k in 0 until h) p.linhaH(x - (h - k) / 6, y + k, 1 + (h - k) / 3, if (k < h / 2) OSSO[1] else OSSO[2])
            }
            for ((x, h) in listOf(20 to 11, 27 to 8, 57 to 8, 64 to 11)) for (k in 0 until h) p.linhaH(x - (h - k) / 6, 73 - (h - 1 - (h - 1 - k)), 1 + (h - k) / 3, OSSO[if (k > h / 2) 2 else 1])
            // Os potes pendurados.
            for ((i, t) in listOf(Triple(8, 10, 9), Triple(24, 4, 6), Triple(60, 4, 8), Triple(77, 10, 10)).withIndex()) {
                val (x, y, h) = t
                p.linhaV(x, y, h, JUNCO[1])
                p.esfera(x + 0.5f, y + h + 3.5f, 3.2f, 3.8f, if (i % 2 == 0) cores(0x24406C, 0x4C7CB8, 0x9CCCF0, 0xF0FCFF) else cores(0x3C2C64, 0x7050A8, 0xB094E0, 0xF4ECFF))
                p.linhaH(x - 1, y + h, 4, JUNCO[2])
            }
            for ((x, y) in listOf(12 to 60, 16 to 48, 70 to 54, 66 to 44, 10 to 68, 74 to 66)) {
                p.circuloCheio(x, y, 1, LODO[3])
                p.ponto(x, y - 1, LODO[4])
            }
        }
    }

    /** O telhado da casa da Sumi com a Piaba em cima, esperando, 60×54 (3×2 tiles). */
    val PIABA_NO_TELHADO: Sprite by lazy {
        Sprite.desenhar(60, 54) {
            val casa = telhadoAfundado(1)
            val bicho = piaba(false)
            sprite(casa, 0, 54 - casa.altura)
            sprite(bicho, 36, 54 - casa.altura + 6 - bicho.altura + 3)
        }
    }

    // ---- O acampamento ----------------------------------------------------------------------------------------------

    /** Um varal com a roupa que deu tempo de trazer, 36×30 (2×1 tiles). */
    val VARAL: Sprite by lazy {
        Obra.peca(36, 30) { p ->
            for (x in listOf(3, 31)) {
                p.retangulo(x, 3, 2, 25, MADEIRA[1])
                p.linhaV(x, 3, 25, MADEIRA[3])
            }
            for (x in 4..32) p.ponto(x, 5 + ((x - 4) * (32 - x)) / 90, JUNCO[1])
            for ((i, t) in listOf(Triple(7, 6, 12), Triple(16, 5, 9), Triple(25, 6, 14)).withIndex()) {
                val (x, w, h) = t
                val pano = listOf(VERMELHO, cores(0x2C3C4C, 0x4C6478, 0x7C94A4, 0xACC0C8), CREME)[i]
                for (y in 0 until h) for (k in 0 until w) p.ponto(x + k, 7 + y, tomDaRampa(pano, 0.85f - 0.03f * y - if (k == w - 1) 0.2f else 0f, x + k, y))
            }
            // Uma manga e uma meia furada.
            p.retangulo(5, 8, 2, 5, VERMELHO[1])
            p.retangulo(13, 8, 2, 5, VERMELHO[1])
            p.ponto(18, 13, ESCURO)
        }
    }

    // ---- Bichos de casa --------------------------------------------------------------------------------------------

    /** A Piaba, a cachorrinha da Sumi, 18×15 (1 tile): cor de caramelo, uma orelha em pé e a outra não. */
    fun piaba(rabo: Boolean): Sprite = Obra.peca(18, 16) { p ->
        val pelo = cores(0x7C4818, 0xB4742C, 0xDCA050, 0xF4CC88)
        p.esfera(7f, 9f, 5f, 3.4f, pelo)
        p.esfera(12.5f, 6f, 3.4f, 3.2f, pelo)
        p.retangulo(15, 6, 2, 2, pelo[3])
        p.ponto(16, 6, ESCURO)
        p.ponto(13, 5, ESCURO)
        p.linha(10, 4, 10, 1, pelo[1])
        p.linha(11, 4, 11, 2, pelo[2])
        p.linha(9, 5, 8, 7, pelo[0])
        for (x in listOf(4, 6, 9, 11)) p.linhaV(x, 11, 3, pelo[if (x % 2 == 0) 1 else 2])
        p.ponto(9, 10, pelo[3])
        p.ponto(10, 9, pelo[3])
        if (rabo) p.linha(2, 8, 0, 4, pelo[2]) else p.linha(2, 8, 2, 3, pelo[2])
    }

    /** Um par de botas na areia, 13×9, com a ponta para a água: o dono foi atrás de uma luz. */
    val BOTAS: Sprite by lazy {
        Sprite.de(
            """
            ..o...o..
            .omo.omo.
            .omo.omo.
            oldooldo.
            oldooldo.
            omdoomdo.
            .oo..oo..
            """.trimIndent(),
            mapOf('o' to ESCURO, 'm' to Cor.rgb(0x6C4428), 'l' to Cor.rgb(0xA87848), 'd' to Cor.rgb(0x7C5030)),
        )
    }

    /** O que sobrou de um cais, 20×50 (1×3 tiles, no chão): estacas tortas e três tábuas. */
    val CAIS_QUEBRADO: Sprite by lazy {
        val img = Imagem(20, 50)
        val p = Pincel(img)
        for ((x, y, h) in listOf(Triple(2, 4, 10), Triple(16, 1, 12), Triple(3, 21, 11), Triple(15, 24, 8), Triple(2, 40, 7), Triple(16, 38, 10))) {
            p.retangulo(x, y, 3, h, MADEIRA[1])
            p.linhaV(x, y, h, MADEIRA[3])
            p.linhaH(x, y, 3, MADEIRA[4])
            // O reflexo quebrado.
            p.linhaH(x - 1, y + h + 1, 5, Cor.comAlfa(Paleta.BRANCO, 70))
        }
        for ((y, x0, w) in listOf(Triple(8, 3, 14), Triple(12, 5, 12), Triple(29, 2, 9))) {
            p.retangulo(x0, y, w, 3, TABUA[2])
            p.linhaH(x0, y, w, TABUA[3])
            p.linhaH(x0, y + 2, w, TABUA[0])
        }
        contornar(img, Paleta.CONTORNO)
        Sprite.de(img)
    }

    /** A família do irmão do Goro em cima da carroça tombada, 48×48: três pessoas de mãos dadas, e a porta de casa. */
    val CARROCA_COM_GENTE: Sprite by lazy {
        Sprite.desenhar(48, 48) {
            val carroca = Cidades.CARROCA_TOMBADA
            sprite(carroca, 0, 48 - carroca.altura)
            // A porta que ele trouxe nas costas.
            retangulo(33, 10, 9, 15, ESCURO)
            retangulo(34, 11, 7, 13, MADEIRA[2])
            linhaV(36, 11, 13, MADEIRA[1])
            linhaV(39, 11, 13, MADEIRA[1])
            ponto(35, 18, Cor.rgb(0xF8D048))
            val pele = listOf(Cor.rgb(0xC88858), Cor.rgb(0xE8B890), Cor.rgb(0xC88858))
            val roupa = listOf(cores(0x4C5C34, 0x788C4C), cores(0x7C3C34, 0xB05C4C), cores(0x34506C, 0x5078A0))
            for ((k, x) in listOf(14, 21, 28).withIndex()) {
                // O do meio é criança.
                val y = if (k == 1) 14 else 9
                circuloCheio(x, y, 3, ESCURO)
                retangulo(x - 2, y - 2, 5, 5, pele[k])
                linhaH(x - 2, y - 3, 5, if (k == 0) Cor.rgb(0x8C8480) else Cor.rgb(0x3C2418))
                linhaH(x - 2, y - 2, 5, if (k == 0) Cor.rgb(0xB0A8A0) else Cor.rgb(0x5C3820))
                ponto(x - 1, y, ESCURO)
                ponto(x + 1, y, ESCURO)
                retangulo(x - 3, y + 3, 7, 22 - y, ESCURO)
                retangulo(x - 2, y + 3, 5, 21 - y, roupa[k][0])
                linhaV(x - 2, y + 3, 21 - y, roupa[k][1])
            }
            // As mãos dadas.
            for (x in listOf(17, 24)) {
                linhaH(x, 18, 2, pele[0])
                ponto(x, 19, ESCURO)
                ponto(x + 1, 19, ESCURO)
            }
        }
    }

    /** A boia da rede do Seu Saba, espetada num junco alto, 16×34 (1 tile). */
    val BOIA_NO_JUNCO: Sprite by lazy {
        Obra.peca(16, 34, sombra = false) { p ->
            for ((x, topo) in listOf(4 to 10, 8 to 3, 11 to 12)) p.linha(x, 33, x + (if (x < 8) -1 else 1), topo, JUNCO[1 + x % 3])
            p.esfera(9f, 8f, 4.4f, 4.6f, VERMELHO)
            p.linhaH(5, 8, 9, CREME[3])
            p.linhaH(5, 9, 9, CREME[2])
            p.linha(9, 13, 6, 22, CREME[3])
            p.linha(6, 22, 8, 26, CREME[1])
        }
    }

    /** O fio de lã que corre pela areia, 80×44 (5×3 tiles, no chão). */
    val FIO_NA_AREIA: Sprite by lazy {
        Sprite.desenhar(80, 44) {
            for (x in 2 until 78) {
                val y = (22 + sin(x * 0.11f) * 9f + sin(x * 0.27f) * 3f - (x - 40) * 0.18f).roundToInt()
                ponto(x, y + 1, Cor.comAlfa(ESCURO, 80))
                ponto(x, y, VERMELHO[if (x % 5 < 2) 3 else 2])
            }
        }
    }
}
