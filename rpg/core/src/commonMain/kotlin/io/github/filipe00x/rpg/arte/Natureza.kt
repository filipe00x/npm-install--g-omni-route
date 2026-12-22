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
 * As árvores, as pedras e as plantas de cada região. Como em [Objetos], a luz vem do alto à esquerda e a base
 * fica na última linha. As árvores têm 32 pixels de largura (2×2 tiles); as plantas pequenas, 16 (1 tile).
 */
object Natureza {
    private fun cores(vararg c: Int) = c.map { Cor.rgb(it) }

    private val TRONCO = listOf(Paleta.MADEIRA0, Paleta.MADEIRA1, Paleta.MADEIRA2, Paleta.MADEIRA3)
    private val TRONCO_FRIO = cores(0x241E2C, 0x3E3444, 0x5C5060, 0x80727E)
    private val PINHO = cores(0x123A34, 0x1C5444, 0x2C7456, 0x4C9C6C)
    private val PINHO_AZUL = cores(0x16404E, 0x22606C, 0x34848A, 0x5CB0AC)
    private val OUTONO = cores(0x7A3418, 0xAE5420, 0xDC8430, 0xF8BC58)
    private val LILAS = cores(0x4A3C74, 0x7058A0, 0x9C80C8, 0xCCB4EC)
    private val SALGUEIRO = cores(0x2C4634, 0x44664A, 0x668C62, 0x94B484)
    private val PALMA = cores(0x1C5A34, 0x2E7E40, 0x54A84E, 0x90D46C)
    private val NEVE = cores(0x90A8C8, 0xBCD0E4, 0xE0EAF6, 0xFFFFFF)
    private val PEDRA_CINZA = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3)
    private val PEDRA_PARDA = cores(0x38342E, 0x5E584E, 0x8A8274, 0xBCB4A2)
    private val ARENITO = cores(0x7A4E2C, 0xAC7844, 0xD8A668, 0xF4D49C)
    private val BASALTO = cores(0x16121A, 0x2C2630, 0x48404C, 0x6E6472)
    private val CRISTAL = cores(0x2C5CA0, 0x4C94D4, 0x8CCCF4, 0xE8FAFF)
    private val FERRO = cores(0x5C2C1C, 0x94492A, 0xCC7440, 0xF0AC74)
    private val BRASA = Construcoes.BRASA
    private val ESCURO = Cor.rgb(0x14101A)

    /** A árvore de cada mata. */
    fun arvoreDe(a: Arvoredo): Sprite = when (a) {
        Arvoredo.REDONDA -> Objetos.ARVORE
        Arvoredo.PINHEIRO -> PINHEIRO
        Arvoredo.OUTONO -> ARVORE_DE_OUTONO
        Arvoredo.SALGUEIRO -> ARVORE_SALGUEIRO
        Arvoredo.ROCHEDO -> ROCHEDO_PARDO
        Arvoredo.PALMEIRA -> PALMEIRA
        Arvoredo.DUNA -> ROCHEDO_DE_ARENITO
        Arvoredo.PINHEIRO_NEVADO -> PINHEIRO_NEVADO
        Arvoredo.LILAS -> ARVORE_LILAS
        Arvoredo.QUEIMADA -> ARVORE_CARBONIZADA
        Arvoredo.SECA -> ARVORE_MORTA
    }

    // ---- Árvores --------------------------------------------------------------------------------------

    private fun tronco(p: Pincel, x: Int, y: Int, w: Int, h: Int, t: List<Int>) {
        p.retangulo(x, y, w, h, t[1])
        p.linhaV(x + 1, y, h, t[2])
        if (w > 4) p.linhaV(x + 2, y, h - 1, t[3])
        p.linhaV(x + w - 1, y, h, t[0])
        p.retangulo(x - 2, y + h - 2, w + 4, 2, t[1])
        p.linhaH(x - 1, y + h - 2, 3, t[2])
    }

    /** Árvore de copa redonda, 32×36, com a folhagem na cor pedida (a do Vale é a [Objetos.ARVORE]). */
    private fun redonda(folhas: List<Int>, contorno: Int, chao: Int, madeira: List<Int> = TRONCO, caindo: Boolean = false): Sprite {
        val img = Imagem(32, 36)
        val p = Pincel(img)
        tronco(p, 13, 24, 6, 9, madeira)
        p.esfera(16f, 15f, 13.5f, 11f, folhas, brilho = -0.08f)
        p.esfera(10f, 12f, 7.5f, 6.5f, folhas)
        p.esfera(22f, 11f, 7.5f, 6.5f, folhas)
        p.esfera(16f, 6.5f, 8f, 5.5f, folhas, brilho = 0.06f)
        p.esfera(8.5f, 19.5f, 6.5f, 5f, folhas, brilho = -0.04f)
        p.esfera(23.5f, 19.5f, 6.5f, 5f, folhas, brilho = -0.06f)
        p.esfera(16f, 21f, 8f, 4.5f, folhas, brilho = -0.1f)
        contornar(img, contorno)
        if (caindo) {
            // Folhas no chão, em volta do tronco.
            for ((x, y, k) in listOf(Triple(6, 32, 2), Triple(9, 34, 1), Triple(23, 33, 3), Triple(26, 31, 1), Triple(20, 35, 2))) {
                p.ponto(x, y, folhas[k])
                p.ponto(x + 1, y, folhas[k - 1])
            }
        }
        Objetos.sombra(img, 16, 33, 12, 2, chao)
        return Sprite.de(img)
    }

    val ARVORE_DE_OUTONO: Sprite by lazy { redonda(OUTONO, Cor.rgb(0x4A1C10), Cor.rgb(0x3C4E20), caindo = true) }
    val ARVORE_DOURADA: Sprite by lazy { redonda(cores(0x6E6018, 0xA08C24, 0xD0BC40, 0xF4E67C), Cor.rgb(0x443A10), Cor.rgb(0x3C4E20), caindo = true) }
    val ARVORE_LILAS: Sprite by lazy { redonda(LILAS, Cor.rgb(0x2C2450), Cor.rgb(0x2C4048), TRONCO_FRIO, caindo = true) }
    val ARVORE_FUNDA: Sprite by lazy { redonda(cores(0x163E36, 0x225A48, 0x347C58, 0x5CA672), Cor.rgb(0x0C2620), Cor.rgb(0x143630)) }

    /** Pinheiro em três saias, 32×44. Com [neve], cada saia tem a beira branca. */
    private fun pinheiro(folhas: List<Int>, neve: Boolean, contorno: Int, chao: Int): Sprite {
        val img = Imagem(32, 44)
        val p = Pincel(img)
        tronco(p, 14, 34, 5, 7, TRONCO)
        // De baixo para cima: cada saia é um triângulo largo com a barra recortada.
        for ((topo, base, meia) in listOf(Triple(19, 36, 14), Triple(10, 27, 11), Triple(1, 17, 8))) {
            for (y in topo..base) {
                val f = (y - topo).toFloat() / (base - topo)
                val w = (1 + f * meia).toInt()
                for (x in 16 - w..16 + w) {
                    // A barra de baixo tem pontas.
                    if (y > base - 3 && (x + y) % 5 < y - (base - 3)) continue
                    val lado = (x - 16 + w).toFloat() / (2 * w + 1)
                    val luz = 0.85f - lado * 0.75f - f * 0.15f + (if ((x * 3 + y * 2) % 7 == 0) 0.14f else 0f)
                    p.ponto(x, y, tomDaRampa(folhas, luz, x, y))
                }
            }
            // A sombra que a saia de cima faz na de baixo.
            if (topo > 1) for (x in 16 - 5..16 + 6) if (limiarBayer(x, topo + 8) < 0.6f) p.ponto(x, topo + 8, folhas[0])
        }
        if (neve) {
            for ((topo, base, meia) in listOf(Triple(19, 36, 14), Triple(10, 27, 11), Triple(1, 17, 8))) {
                for (y in topo..base) {
                    val f = (y - topo).toFloat() / (base - topo)
                    val w = (1 + f * meia).toInt()
                    val capa = 2 + (ruido(topo, y, 61) % 3)
                    for (k in 0 until capa) {
                        if (Cor.alfa(img[16 - w + k, y]) != 0) p.ponto(16 - w + k, y, NEVE[if (k == 0) 2 else 3])
                    }
                    if (f < 0.35f) for (x in 16 - w..16 + w) if (Cor.alfa(img[x, y]) != 0) p.ponto(x, y, if (x < 17) NEVE[3] else NEVE[1])
                    if (Cor.alfa(img[(16 + w).coerceAtMost(31), y]) != 0 && y % 3 == 0) p.ponto(16 + w - 1, y, NEVE[1])
                }
            }
        }
        contornar(img, contorno)
        Objetos.sombra(img, 16, 41, 12, 2, chao)
        return Sprite.de(img)
    }

    val PINHEIRO: Sprite by lazy { pinheiro(PINHO, neve = false, contorno = Cor.rgb(0x0A201E), chao = Cor.rgb(0x143630)) }
    val PINHEIRO_AZUL: Sprite by lazy { pinheiro(PINHO_AZUL, neve = false, contorno = Cor.rgb(0x0C2430), chao = Cor.rgb(0x143630)) }
    val PINHEIRO_NEVADO: Sprite by lazy { pinheiro(PINHO_AZUL, neve = true, contorno = Cor.rgb(0x1C3450), chao = Cor.rgb(0x7C96BC)) }
    val PINHEIRO_DA_SERRA: Sprite by lazy { pinheiro(cores(0x26402C, 0x3A5C38, 0x587C48, 0x84A464), neve = false, contorno = Cor.rgb(0x18281C), chao = Cor.rgb(0x36402C)) }

    /** Salgueiro-chorão, 32×40: a copa larga e as cortinas de folhas quase no chão. */
    val ARVORE_SALGUEIRO: Sprite by lazy {
        val img = Imagem(32, 40)
        val p = Pincel(img)
        tronco(p, 13, 18, 6, 19, TRONCO)
        p.esfera(16f, 11f, 14f, 9f, SALGUEIRO, brilho = -0.04f)
        p.esfera(11f, 8f, 8f, 6f, SALGUEIRO, brilho = 0.05f)
        p.esfera(21f, 9f, 8f, 6f, SALGUEIRO)
        // As cortinas: fios que descem da copa, com comprimentos diferentes.
        for (x in 2..29) {
            if (x in 13..18) continue
            val comeco = 12 + abs(x - 16) / 4
            val fim = 25 + ruido(x, 1, 62) % 9 - (if (x in 10..21) 6 else 0)
            for (y in comeco..fim) {
                val k = when {
                    (x + y / 3) % 4 == 0 -> 3
                    (x + y / 5) % 3 == 0 -> 0
                    x < 16 -> 2
                    else -> 1
                }
                p.ponto(x, y, SALGUEIRO[k])
            }
        }
        contornar(img, Cor.rgb(0x18281E))
        Objetos.sombra(img, 16, 37, 13, 2, Cor.rgb(0x22382F))
        Sprite.de(img)
    }

    /** Palmeira, 32×40: o tronco curvo com anéis, as folhas em leque e os cocos. */
    val PALMEIRA: Sprite by lazy {
        val img = Imagem(32, 40)
        val p = Pincel(img)
        for (y in 12..37) {
            val x = 13 + (sin((y - 12) / 25f * 2.2f) * 4f).toInt()
            p.retangulo(x, y, 4, 1, if (y % 4 == 0) Paleta.MADEIRA1 else Paleta.MADEIRA2)
            p.ponto(x, y, Paleta.MADEIRA3)
            p.ponto(x + 3, y, Paleta.MADEIRA0)
        }
        p.retangulo(12, 36, 9, 2, Paleta.MADEIRA1)
        // As folhas: arcos que saem do meio e caem.
        val cx = 15f
        val cy = 11f
        for ((k, a) in listOf(-172, -150, -118, -88, -58, -28, -6, 172, 12).withIndex()) {
            val ang = a * PI.toFloat() / 180f
            val alcance = if (k % 2 == 0) 14f else 12f
            var px = cx
            var py = cy
            for (i in 1..14) {
                val f = i / 14f
                val x = cx + cos(ang) * alcance * f
                val y = cy + sin(ang) * alcance * 0.75f * f + f * f * 9f
                p.linha(px.toInt(), py.toInt(), x.toInt(), y.toInt(), PALMA[if (a < -88 || a > 90) 2 else 1])
                if (i > 2) {
                    p.ponto(x.toInt(), y.toInt() + 1, PALMA[0])
                    p.ponto(x.toInt(), y.toInt() + 2, PALMA[if (i % 2 == 0) 1 else 0])
                    p.ponto(x.toInt(), y.toInt() - 1, PALMA[if (i % 2 == 0) 3 else 2])
                }
                px = x
                py = y
            }
        }
        for ((x, y) in listOf(13 to 13, 16 to 14, 18 to 12)) {
            p.circuloCheio(x, y, 1, Paleta.MADEIRA1)
            p.ponto(x - 1, y - 1, Paleta.MADEIRA3)
        }
        contornar(img, Cor.rgb(0x12301E))
        Objetos.sombra(img, 17, 37, 9, 2, Cor.rgb(0x6E5230))
        Sprite.de(img)
    }

    /** Árvore sem folhas, 32×36, nas cores pedidas; com [brasas], ainda queima por dentro. */
    private fun seca(t: List<Int>, brasas: Boolean, chao: Int): Sprite {
        val img = Imagem(32, 36)
        val p = Pincel(img)
        tronco(p, 14, 15, 5, 18, t)
        val ramos = listOf(
            intArrayOf(15, 17, 8, 10), intArrayOf(8, 10, 2, 9), intArrayOf(8, 10, 7, 4), intArrayOf(7, 4, 4, 2),
            intArrayOf(17, 15, 24, 7), intArrayOf(24, 7, 29, 8), intArrayOf(24, 7, 25, 2),
            intArrayOf(16, 14, 16, 5), intArrayOf(16, 5, 12, 1), intArrayOf(16, 5, 20, 2),
            intArrayOf(18, 21, 25, 17), intArrayOf(25, 17, 29, 18), intArrayOf(14, 23, 7, 19),
        )
        for (r in ramos) {
            p.linha(r[0], r[1], r[2], r[3], t[2])
            p.linha(r[0], r[1] + 1, r[2], r[3] + 1, t[1])
        }
        p.elipseCheia(16, 24, 1, 2, t[0])
        if (brasas) {
            for ((x, y) in listOf(16 to 23, 15 to 28, 8 to 11, 24 to 8, 16 to 18, 17 to 30)) p.ponto(x, y, BRASA[2])
            for ((x, y) in listOf(15 to 23, 16 to 24, 15 to 29, 17 to 18)) p.ponto(x, y, BRASA[1])
        }
        contornar(img, ESCURO)
        Objetos.sombra(img, 16, 33, 9, 2, chao)
        return Sprite.de(img)
    }

    val ARVORE_CARBONIZADA: Sprite by lazy { seca(cores(0x100C0E, 0x241C1C, 0x3C302E, 0x5A4C48), brasas = true, chao = Cor.rgb(0x100C10)) }
    val ARVORE_MORTA: Sprite by lazy { seca(cores(0x181C2A, 0x30364A, 0x525A70, 0x808AA0), brasas = false, chao = Cor.rgb(0x101420)) }
    val ARVORE_DO_BREJO: Sprite by lazy { seca(cores(0x1E241E, 0x363E32, 0x565E4A, 0x828A6C), brasas = false, chao = Cor.rgb(0x22382F)) }

    // ---- Pedras -----------------------------------------------------------------------------------------

    /** Rochedo de 32×32 (2×2 tiles), na pedra pedida. */
    private fun rochedo(t: List<Int>, chao: Int, neve: Boolean = false, veios: List<Int>? = null): Sprite {
        val img = Imagem(32, 32)
        val p = Pincel(img)
        p.esfera(16f, 20f, 14f, 10f, t, brilho = -0.05f)
        p.esfera(11f, 14f, 8f, 8f, t, brilho = 0.04f)
        p.esfera(22f, 17f, 7f, 7f, t)
        p.linha(14, 11, 17, 21, t[0])
        p.linha(17, 21, 15, 27, t[0])
        p.linha(22, 13, 24, 19, t[1])
        p.linha(24, 19, 23, 25, t[0])
        if (veios != null) {
            for ((x, y) in listOf(9 to 16, 10 to 17, 12 to 19, 20 to 22, 21 to 22, 25 to 17, 26 to 20, 8 to 23, 18 to 13)) p.ponto(x, y, veios[2])
            for ((x, y) in listOf(10 to 16, 20 to 21, 25 to 18, 8 to 22)) p.ponto(x, y, veios[3])
            for ((x, y) in listOf(11 to 18, 21 to 23, 26 to 21, 9 to 24)) p.ponto(x, y, veios[1])
        }
        if (neve) {
            p.esfera(11f, 9f, 7f, 3.5f, NEVE)
            p.esfera(22f, 12f, 5.5f, 2.5f, NEVE)
        }
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 16, 30, 13, 2, chao)
        return Sprite.de(img)
    }

    val ROCHEDO_PARDO: Sprite by lazy { rochedo(PEDRA_PARDA, Cor.rgb(0x36402C)) }
    val ROCHEDO_NEVADO: Sprite by lazy { rochedo(PEDRA_PARDA, Cor.rgb(0x36402C), neve = true) }
    val ROCHEDO_DE_FERRO: Sprite by lazy { rochedo(PEDRA_PARDA, Cor.rgb(0x36402C), veios = FERRO) }
    val ROCHEDO_DE_ARENITO: Sprite by lazy { rochedo(ARENITO, Cor.rgb(0x9A6A38)) }
    val ROCHEDO_DE_GELO: Sprite by lazy { rochedo(cores(0x4C709C, 0x7CA4CC, 0xB4D4EC, 0xF0FAFF), Cor.rgb(0x7C96BC), neve = true) }
    val ROCHEDO_DE_BASALTO: Sprite by lazy { rochedo(BASALTO, Cor.rgb(0x100C10), veios = BRASA) }
    val ROCHEDO_DO_MAR: Sprite by lazy { rochedo(cores(0x343C48, 0x586470, 0x86929A, 0xB8C2C4), Cor.rgb(0x6E5230)) }

    /** Pedra pequena, 16×16, na pedra pedida. */
    private fun pedrinha(t: List<Int>, chao: Int): Sprite {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 10f, 6.5f, 4.5f, t)
        p.esfera(6f, 8.5f, 3.5f, 2.5f, t, brilho = 0.12f)
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 15, 6, 1, chao)
        return Sprite.de(img)
    }

    val PEDRA_PARDA_: Sprite by lazy { pedrinha(PEDRA_PARDA, Cor.rgb(0x36402C)) }
    val PEDRA_DE_ARENITO: Sprite by lazy { pedrinha(ARENITO, Cor.rgb(0x9A6A38)) }
    val PEDRA_DE_BASALTO: Sprite by lazy { pedrinha(BASALTO, Cor.rgb(0x100C10)) }
    val PEDRA_DE_GELO: Sprite by lazy { pedrinha(cores(0x4C709C, 0x7CA4CC, 0xB4D4EC, 0xF0FAFF), Cor.rgb(0x7C96BC)) }
    val PEDRA_DOS_MORTOS: Sprite by lazy { pedrinha(cores(0x20222E, 0x3C4050, 0x626878, 0x989EB0), Cor.rgb(0x101420)) }

    /** Cristais que saem do chão, 16×24 (1 tile) ou 32×36 (2×2), nas cores pedidas. */
    private fun cristais(largura: Int, altura: Int, pontas: List<IntArray>, t: List<Int>, chao: Int): Sprite {
        val img = Imagem(largura, altura)
        val p = Pincel(img)
        for (q in pontas) {
            // Cada ponta: x do pé, x do bico, y do bico e a meia largura.
            val (pe, bico, topo, meia) = q.toList()
            val base = altura - 3
            for (y in topo..base) {
                val f = (y - topo).toFloat() / (base - topo)
                val meio = bico + (pe - bico) * f
                val w = if (f < 0.25f) meia * (f / 0.25f) else meia.toFloat()
                for (x in (meio - w).toInt()..(meio + w).toInt()) {
                    val dx = x - meio
                    val cor = when {
                        dx < -w * 0.45f -> t[3]
                        dx < w * 0.1f -> t[2]
                        dx < w * 0.6f -> t[1]
                        else -> t[0]
                    }
                    p.ponto(x, y, cor)
                }
            }
        }
        contornar(img, Cor.misturar(t[0], Paleta.PRETO, 0.5f))
        Objetos.sombra(img, largura / 2, altura - 2, largura / 2 - 3, 1, chao)
        return Sprite.de(img)
    }

    val CRISTAL_PEQUENO: Sprite by lazy {
        cristais(16, 24, listOf(intArrayOf(4, 2, 12, 2), intArrayOf(12, 14, 10, 2), intArrayOf(8, 8, 2, 3)), CRISTAL, Cor.rgb(0x7C96BC))
    }
    val CRISTAL_GRANDE: Sprite by lazy {
        cristais(
            32, 40,
            listOf(intArrayOf(7, 2, 18, 3), intArrayOf(26, 30, 16, 3), intArrayOf(12, 9, 8, 4), intArrayOf(21, 24, 6, 4), intArrayOf(16, 16, 1, 5)),
            CRISTAL, Cor.rgb(0x7C96BC),
        )
    }
    val CRISTAL_ROXO: Sprite by lazy {
        cristais(
            16, 24, listOf(intArrayOf(4, 2, 12, 2), intArrayOf(12, 14, 10, 2), intArrayOf(8, 8, 2, 3)),
            cores(0x3C2070, 0x6C44B0, 0xA880E4, 0xE8D4FF), Cor.rgb(0x181024),
        )
    }
    val PICO_DE_GELO: Sprite by lazy {
        cristais(16, 26, listOf(intArrayOf(8, 8, 1, 4)), cores(0x6CA0CC, 0x9CC8E8, 0xCCE8F8, 0xFFFFFF), Cor.rgb(0x7C96BC))
    }
    val PICO_DE_ROCHA: Sprite by lazy {
        cristais(16, 24, listOf(intArrayOf(4, 3, 12, 2), intArrayOf(9, 9, 3, 4)), PEDRA_PARDA, Cor.rgb(0x201C1C))
    }
    val PICO_DE_BASALTO: Sprite by lazy {
        cristais(16, 24, listOf(intArrayOf(4, 3, 12, 2), intArrayOf(9, 9, 3, 4)), BASALTO, Cor.rgb(0x100C10))
    }

    /** Minério de ferro, 16×16: a pedra com os veios cor de ferrugem. */
    val MINERIO: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 10f, 6.5f, 5f, PEDRA_PARDA)
        for ((x, y, k) in listOf(Triple(5, 8, 3), Triple(6, 9, 2), Triple(9, 7, 2), Triple(10, 8, 3), Triple(8, 12, 2), Triple(11, 11, 1), Triple(4, 11, 1))) {
            p.ponto(x, y, FERRO[k])
        }
        contornar(img, Paleta.CONTORNO)
        Objetos.sombra(img, 8, 15, 6, 1, Cor.rgb(0x36402C))
        Sprite.de(img)
    }

    // ---- Plantas pequenas ---------------------------------------------------------------------------------

    /** Moita, 16×16, na folhagem pedida. */
    private fun moita(folhas: List<Int>, contorno: Int, chao: Int, frutos: Int? = null): Sprite {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 10f, 6.5f, 4.5f, folhas, brilho = -0.05f)
        p.esfera(5.5f, 8.5f, 3.5f, 3f, folhas)
        p.esfera(10.5f, 8f, 3.5f, 3f, folhas)
        if (frutos != null) for ((x, y) in listOf(5 to 9, 9 to 7, 11 to 11, 7 to 12)) p.ponto(x, y, frutos)
        contornar(img, contorno)
        Objetos.sombra(img, 8, 15, 6, 1, chao)
        return Sprite.de(img)
    }

    val MOITA_DA_MATA: Sprite by lazy { moita(PINHO, Cor.rgb(0x0A201E), Cor.rgb(0x143630), Cor.rgb(0x8CE8F0)) }
    val MOITA_DE_OUTONO: Sprite by lazy { moita(OUTONO, Cor.rgb(0x4A1C10), Cor.rgb(0x3C4E20)) }
    val MOITA_DO_BREJO: Sprite by lazy { moita(SALGUEIRO, Cor.rgb(0x18281E), Cor.rgb(0x22382F)) }
    val MOITA_DA_SERRA: Sprite by lazy { moita(cores(0x44502C, 0x66743C, 0x8C9A54, 0xBCC880), Cor.rgb(0x2A321E), Cor.rgb(0x36402C)) }
    val MOITA_DA_PRAIA: Sprite by lazy { moita(PALMA, Cor.rgb(0x12301E), Cor.rgb(0x1E5A3C), Cor.rgb(0xF06090)) }
    val MOITA_SECA: Sprite by lazy { moita(cores(0x5C4424, 0x8A6C38, 0xB49454, 0xDCC484), Cor.rgb(0x3A2A18), Cor.rgb(0x9A6A38)) }
    val MOITA_NEVADA: Sprite by lazy { moita(NEVE, Cor.rgb(0x5C7698), Cor.rgb(0x7C96BC), Cor.rgb(0xD83848)) }
    val MOITA_LILAS: Sprite by lazy { moita(LILAS, Cor.rgb(0x2C2450), Cor.rgb(0x2C4048)) }
    val MOITA_QUEIMADA: Sprite by lazy { moita(cores(0x181214, 0x302626, 0x4C3C38, 0x6C5A50), ESCURO, Cor.rgb(0x100C10), BRASA[2]) }
    val MOITA_DOS_MORTOS: Sprite by lazy { moita(cores(0x3C1020, 0x6C1C30, 0xA83448, 0xF07880), Cor.rgb(0x1C0814), Cor.rgb(0x101420)) }

    /** Cogumelo, 16×16; com [brilho], as pintas acendem (os azuis do Bosque). */
    private fun cogumelo(chapeu: List<Int>, pintas: Int): Sprite {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.retangulo(6, 9, 4, 6, Cor.rgb(0xDCD0BC))
        p.linhaV(6, 9, 6, Cor.rgb(0xF4ECDC))
        p.linhaV(9, 9, 6, Cor.rgb(0xA89880))
        for (y in 2..9) for (x in 1..14) {
            val nx = (x + 0.5f - 8f) / 6.8f
            val ny = (y + 0.5f - 9f) / 7f
            if (nx * nx + ny * ny > 1f) continue
            p.ponto(x, y, tomDaRampa(chapeu, 0.62f - nx * 0.4f - (ny + 0.5f) * 0.5f, x, y))
        }
        for ((x, y) in listOf(4 to 6, 5 to 6, 8 to 4, 11 to 7, 7 to 8)) p.ponto(x, y, pintas)
        // Um pequeno ao lado.
        p.retangulo(12, 12, 2, 3, Cor.rgb(0xDCD0BC))
        p.linhaH(11, 11, 4, chapeu[2])
        p.linhaH(12, 10, 2, chapeu[3])
        contornar(img, Cor.misturar(chapeu[0], Paleta.PRETO, 0.5f))
        Objetos.sombra(img, 8, 15, 5, 1, Cor.rgb(0x143630))
        return Sprite.de(img)
    }

    val COGUMELO_AZUL: Sprite by lazy { cogumelo(cores(0x1C4A78, 0x2C7CAC, 0x54B8DC, 0xB0F0F8), Cor.rgb(0xE8FFFF)) }
    val COGUMELO_VERMELHO: Sprite by lazy { cogumelo(cores(0x6C1820, 0xA82C2C, 0xDC5040, 0xF89078), Cor.rgb(0xFFF4E4)) }
    val COGUMELO_ROXO: Sprite by lazy { cogumelo(cores(0x38205C, 0x5C388C, 0x9060C0, 0xD0A4F0), Cor.rgb(0xF8E8A0)) }

    /** Cogumelo gigante, 32×36 (2×2 tiles): faz as vezes de árvore no fundo do Bosque. */
    val COGUMELAO: Sprite by lazy {
        val chapeu = cores(0x1C3E70, 0x2C6CA4, 0x50A8D4, 0xA4E8F4)
        val img = Imagem(32, 38)
        val p = Pincel(img)
        for (y in 16..34) {
            val meia = 3 + (y - 16) / 7
            p.linhaH(16 - meia, y, meia * 2, Cor.rgb(0xC8BCA4))
            p.ponto(16 - meia, y, Cor.rgb(0xF0E8D4))
            p.ponto(16 - meia + 1, y, Cor.rgb(0xE4DAC4))
            p.ponto(16 + meia - 1, y, Cor.rgb(0x8C7E6C))
        }
        // As lâminas embaixo do chapéu.
        p.elipseCheia(16, 17, 13, 3, Cor.rgb(0x8C94A8))
        for (x in 4..28 step 3) p.linha(16, 16, x, 18, Cor.rgb(0x5C6480))
        for (y in 2..17) for (x in 1..30) {
            val nx = (x + 0.5f - 16f) / 14.5f
            val ny = (y + 0.5f - 17f) / 15f
            if (nx * nx + ny * ny > 1f) continue
            p.ponto(x, y, tomDaRampa(chapeu, 0.66f - nx * 0.42f - (ny + 0.5f) * 0.45f, x, y))
        }
        for ((x, y, r) in listOf(Triple(9, 10, 2), Triple(18, 6, 2), Triple(24, 12, 2), Triple(15, 14, 1), Triple(6, 15, 1), Triple(13, 5, 1))) {
            p.circuloCheio(x, y, r, Cor.rgb(0xC8F8FF))
            p.ponto(x - 1, y - 1, Paleta.BRANCO)
        }
        contornar(img, Cor.rgb(0x0C1C38))
        Objetos.sombra(img, 16, 35, 9, 2, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    /** Cacto, 16×24. */
    val CACTO: Sprite by lazy {
        val t = cores(0x24502C, 0x38743A, 0x5CA04C, 0x94CC70)
        val img = Imagem(16, 24)
        val p = Pincel(img)
        fun haste(x: Int, y: Int, w: Int, h: Int) {
            p.retangulo(x, y, w, h, t[2])
            p.linhaV(x, y, h, t[3])
            p.linhaV(x + w - 1, y, h, t[0])
            if (w > 3) p.linhaV(x + w - 2, y, h, t[1])
            p.linhaH(x + 1, y - 1, w - 2, t[3])
        }
        haste(6, 3, 5, 19)
        haste(1, 9, 3, 5)
        p.retangulo(3, 12, 4, 2, t[1])
        haste(13, 6, 3, 6)
        p.retangulo(10, 10, 4, 2, t[1])
        for ((x, y) in listOf(8 to 6, 8 to 10, 8 to 14, 8 to 18, 2 to 11, 14 to 8)) p.ponto(x, y, Cor.rgb(0xF4F0C8))
        p.ponto(8, 1, Cor.rgb(0xF05878))
        p.ponto(7, 1, Cor.rgb(0xF05878))
        p.ponto(9, 2, Cor.rgb(0xF898A8))
        contornar(img, Cor.rgb(0x16301C))
        Objetos.sombra(img, 8, 22, 6, 1, Cor.rgb(0x9A6A38))
        Sprite.de(img)
    }

    /** Teia de aranha esticada entre dois paus, 32×26 (2×1 tiles). */
    val TEIA: Sprite by lazy {
        val fio = Cor.rgb(0xD8DCEC)
        val fraco = Cor.rgb(0x98A0BC)
        val img = Imagem(32, 26)
        val p = Pincel(img)
        for ((x, t) in listOf(2 to 1, 28 to 3)) {
            p.retangulo(x, t, 2, 25 - t, Paleta.MADEIRA1)
            p.linhaV(x, t, 25 - t, Paleta.MADEIRA2)
        }
        val cx = 16
        val cy = 11
        val raios = (0 until 8).map { it * PI.toFloat() / 4f }
        for (a in raios) p.linha(cx, cy, cx + (cos(a) * 12.5f).toInt(), cy + (sin(a) * 10f).toInt(), fraco)
        for (r in listOf(3f, 6f, 9.5f)) for (k in raios.indices) {
            val a = raios[k]
            val b = raios[(k + 1) % raios.size]
            // Cada fio cede um pouco para o meio.
            val mx = cx + cos((a + (if (b < a) b + 2 * PI.toFloat() else b)) / 2f) * r * 1.12f * 0.82f
            val my = cy + sin((a + (if (b < a) b + 2 * PI.toFloat() else b)) / 2f) * r * 0.82f * 0.82f
            p.linha((cx + cos(a) * r * 1.12f).toInt(), (cy + sin(a) * r * 0.82f).toInt(), mx.toInt(), my.toInt(), fio)
            p.linha(mx.toInt(), my.toInt(), (cx + cos(b) * r * 1.12f).toInt(), (cy + sin(b) * r * 0.82f).toInt(), fio)
        }
        p.ponto(12, 8, Paleta.BRANCO)
        p.ponto(21, 15, Paleta.BRANCO)
        Sprite.de(img)
    }

    /** Teia de canto, no chão, 32×32: enfeite do Ninho. */
    val TEIA_NO_CHAO: Sprite by lazy {
        val fio = Cor.comAlfa(Cor.rgb(0xD8DCEC), 150)
        val img = Imagem(32, 32)
        val p = Pincel(img)
        for (a in 0 until 10) {
            val ang = a * 2 * PI.toFloat() / 10f
            p.linha(16, 16, 16 + (cos(ang) * 15f).toInt(), 16 + (sin(ang) * 12f).toInt(), fio)
            for (r in listOf(5f, 9f, 13f)) {
                val b = (a + 1) * 2 * PI.toFloat() / 10f
                p.linha(
                    16 + (cos(ang) * r).toInt(), 16 + (sin(ang) * r * 0.8f).toInt(),
                    16 + (cos(b) * r).toInt(), 16 + (sin(b) * r * 0.8f).toInt(), fio,
                )
            }
        }
        Sprite.de(img)
    }

    /** Casulo de teia, 16×24: tem alguma coisa dentro. */
    val CASULO: Sprite by lazy {
        val t = cores(0x6C7090, 0x9CA0BC, 0xCCD0E0, 0xF8F8FF)
        val img = Imagem(16, 24)
        val p = Pincel(img)
        p.esfera(8f, 13f, 6f, 9.5f, t)
        for (y in listOf(7, 11, 15, 19)) {
            p.linha(3, y, 8, y + 2, t[1])
            p.linha(8, y + 2, 13, y - 1, t[0])
        }
        p.linhaV(8, 0, 4, t[2])
        contornar(img, Cor.rgb(0x3C3C58))
        Objetos.sombra(img, 8, 22, 6, 1, Cor.rgb(0x1A1424))
        Sprite.de(img)
    }

    /** Tronco caído com musgo, 32×18 (2×1 tiles). */
    val TRONCO_CAIDO: Sprite by lazy {
        val img = Imagem(32, 18)
        val p = Pincel(img)
        for (y in 5..15) {
            val f = (y - 5) / 10f
            p.linhaH(4, y, 26, tomDaRampa(TRONCO, 0.9f - f * 0.8f, y, 0, pontilhado = false))
        }
        for (x in 7..28 step 5) p.linhaH(x, 9 + x % 3, 3, Paleta.MADEIRA0)
        p.elipseCheia(4, 10, 3, 5, Paleta.MADEIRA3)
        p.elipseCheia(4, 10, 2, 3, Paleta.MADEIRA2)
        p.ponto(4, 10, Paleta.MADEIRA0)
        for (x in 10..24) if (ruido(x, 2, 63) % 3 != 0) {
            p.ponto(x, 4, PINHO[3])
            p.ponto(x, 5, PINHO[2])
            if (x % 2 == 0) p.ponto(x, 6, PINHO[1])
        }
        contornar(img, Paleta.MADEIRA0)
        Objetos.sombra(img, 17, 16, 14, 1, Cor.rgb(0x143630))
        Sprite.de(img)
    }

    /** Juncos altos, 16×24. */
    val TABOA: Sprite by lazy {
        val t = cores(0x3C4C2C, 0x5C7040, 0x849858, 0xB4C480)
        val img = Imagem(16, 24)
        val p = Pincel(img)
        for ((x, alto, k) in listOf(Triple(3, 14, 1), Triple(6, 20, 2), Triple(9, 16, 1), Triple(12, 19, 2), Triple(14, 12, 1))) {
            p.linha(x, 23, x + (if (x < 8) -1 else 1), 23 - alto, t[k])
            p.linha(x + 1, 23, x + (if (x < 8) 0 else 2), 23 - alto + 3, t[0])
        }
        for ((x, y) in listOf(5 to 3, 13 to 4)) {
            p.retangulo(x, y, 2, 5, Paleta.MADEIRA1)
            p.linhaV(x, y, 5, Paleta.MADEIRA2)
        }
        Sprite.de(img)
    }

    /** Ossada grande, 32×22 (2×1 tiles): as costelas de um bicho que não coube na cova. */
    val OSSADA: Sprite by lazy {
        val osso = cores(0x7C705C, 0xB0A488, 0xE0D6BC, 0xFFF8E4)
        val img = Imagem(32, 22)
        val p = Pincel(img)
        p.linhaH(3, 6, 23, osso[2])
        p.linhaH(3, 7, 23, osso[1])
        for ((k, x) in (5..23 step 4).withIndex()) {
            val alto = 12 - abs(k - 2)
            for (y in 7..7 + alto) {
                val dx = (sin((y - 7f) / alto * PI.toFloat()) * 3f).toInt()
                p.ponto(x + dx, y, osso[2])
                p.ponto(x + dx + 1, y, osso[0])
            }
        }
        p.esfera(27f, 8f, 4.5f, 4f, osso)
        p.ponto(28, 8, ESCURO)
        p.ponto(27, 8, ESCURO)
        p.linhaH(28, 11, 3, osso[1])
        contornar(img, Cor.rgb(0x3C3428))
        Sprite.de(img)
    }

    /** Fumarola, 16×16: a rachadura por onde o vulcão respira. */
    val FUMAROLA: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.esfera(8f, 11f, 6.5f, 4f, BASALTO)
        p.elipseCheia(8, 9, 3, 1, BRASA[1])
        p.linhaH(7, 9, 3, BRASA[3])
        p.linha(5, 12, 4, 14, BRASA[1])
        p.linha(11, 11, 12, 14, BRASA[0])
        contornar(img, ESCURO)
        Sprite.de(img)
    }

    /** Conchas e uma estrela-do-mar, 16×16. */
    val CONCHAS: Sprite by lazy {
        val img = Imagem(16, 16)
        val p = Pincel(img)
        p.elipseCheia(4, 11, 2, 2, Cor.rgb(0xF4D8C4))
        p.linhaV(4, 10, 3, Cor.rgb(0xD09C8C))
        p.ponto(3, 12, Cor.rgb(0xD09C8C))
        p.ponto(5, 12, Cor.rgb(0xD09C8C))
        val e = Cor.rgb(0xF08050)
        for ((x, y) in listOf(11 to 4, 11 to 5, 9 to 6, 10 to 6, 11 to 6, 12 to 6, 13 to 6, 11 to 7, 10 to 8, 12 to 8)) p.ponto(x, y, e)
        p.ponto(11, 6, Cor.rgb(0xF8B890))
        Sprite.de(img)
    }
}
