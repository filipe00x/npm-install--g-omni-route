package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * As árvores, as moitas e as pedras. A copa é um monte de cachos de folhas, cada um com o seu volume, a sua sombra no de
 * trás e a beira recortada; a pedra é lavrada em facetas. Cada árvore tem [VARIACOES] desenhos, para a mata não ser um
 * carimbo: quem monta o mapa escolhe um pelo lugar ([variacao]).
 */
internal object Plantas {
    const val VARIACOES = 3

    /** Uma árvore e os outros desenhos dela. */
    private val irmas = mutableMapOf<Sprite, List<Sprite>>()

    /** As [VARIACOES] de uma árvore; a primeira é a que dá o nome. */
    fun variadas(desenho: (Int) -> Sprite): Sprite {
        val todas = List(VARIACOES) { desenho(it) }
        irmas[todas.first()] = todas
        return todas.first()
    }

    /** O desenho da árvore [s] no tile ([c], [l]): sempre o mesmo ali, quase sempre outro no vizinho. */
    fun variacao(s: Sprite, c: Int, l: Int): Sprite = irmas[s]?.let { it[ruido(c, l, 701) % it.size] } ?: s

    // ---- As copas -------------------------------------------------------------------------------------------

    /** A textura das folhas, em degraus de tom: montinhos claros em cima e escuros embaixo. */
    private val FOLHAS by lazy {
        Trama(64).apply {
            for (gy in 0 until 21) for (gx in 0 until 16) {
                val r = ruido(gx, gy, 241)
                carimbar(gx * 4 + (gy % 2) * 2 + r % 2, gy * 64 / 21 + (r / 2) % 2, MONTINHOS[(r / 8) % MONTINHOS.size]) {
                    when (it) {
                        'a' -> 6
                        'b' -> 2
                        'c' -> -3
                        else -> -7
                    }
                }
            }
        }
    }

    private val MONTINHOS = listOf(
        listOf(".ab.", "abbc", "bccd", ".dd."),
        listOf("ab..", "bbc.", "ccd.", ".d.."),
        listOf(".aa.", "abc.", "bcd.", ".d.."),
        listOf("..a.", ".abb", "bbcc", "cdd."),
    )

    /** Um cacho da copa: o centro, os raios e quanto ele é mais claro ou mais escuro que os outros. */
    private class Cacho(val x: Float, val y: Float, val rx: Float, val ry: Float, val brilho: Float = 0f)

    private fun Pincel.cacho(c: Cacho, rampa: Escala, semente: Int, folhas: Float = 1f) {
        val giro = semente * 1.7f
        fun recorte(nx: Float, ny: Float): Float {
            val a = atan2(ny, nx)
            return 1f + 0.055f * sin(a * 7f + giro) + 0.04f * sin(a * 12f + giro * 2.3f)
        }
        // Primeiro, a sombra que ele faz nos cachos de trás.
        for (y in floor(c.y - c.ry).toInt()..ceil(c.y + c.ry + 3f).toInt()) for (x in floor(c.x - c.rx - 1f).toInt()..ceil(c.x + c.rx + 2f).toInt()) {
            val nx = (x + 0.5f - c.x - 0.8f) / (c.rx + 1.2f)
            val ny = (y + 0.5f - c.y - 1.8f) / (c.ry + 1f)
            if (nx * nx + ny * ny > 1f || !alvo.dentro(x, y) || Cor.alfa(alvo[x, y]) != 0xFF) continue
            ponto(x, y, Cor.misturar(alvo[x, y], rampa.em(-0.4f), 0.5f))
        }
        for (y in floor(c.y - c.ry - 1f).toInt()..ceil(c.y + c.ry + 1f).toInt()) for (x in floor(c.x - c.rx - 1f).toInt()..ceil(c.x + c.rx + 1f).toInt()) {
            val nx = (x + 0.5f - c.x) / c.rx
            val ny = (y + 0.5f - c.y) / c.ry
            val d2 = nx * nx + ny * ny
            val r = recorte(nx, ny)
            if (d2 > r * r) continue
            val nz = sqrt((1f - d2).coerceAtLeast(0f))
            val luz = -0.5f * nx - 0.68f * ny + 0.5f * nz
            ponto(x, y, rampa.em((luz * 0.6f + 0.4f + c.brilho) * 3f + FOLHAS[x + semente * 7, y + semente * 3] * folhas / Escala.PASSOS))
        }
    }

    /** As cores da copa com um degrau mais escuro embaixo: as folhas de dentro. */
    private fun rampaDasFolhas(cores: List<Int>) = Escala(cores)

    /**
     * O tronco: o pé alarga em raízes, a casca tem veios, e o alto fica na sombra da copa. [cx] é o meio, [base] a última
     * linha, [largura] a do meio do tronco.
     */
    private fun Pincel.tronco(cx: Int, topo: Int, base: Int, largura: Int, cores: List<Int>, curva: Float = 0f) {
        val e = Escala(cores)
        for (y in topo..base) {
            val pe = (y - (base - 5)).coerceAtLeast(0) / 5f
            val meia = largura / 2f + pe * pe * 3.2f
            val meio = cx + sin((base - y) * 0.13f) * curva
            for (x in floor(meio - meia).toInt()..ceil(meio + meia).toInt()) {
                val nx = (x + 0.5f - meio) / meia
                if (abs(nx) > 1f) continue
                val veio = if (ruido(x, y / 4, 251) % 4 == 0) -0.5f else 0f
                // As raízes: fendas escuras no pé.
                val fenda = if (pe > 0.4f && (x - cx).mod(4) == 0) -0.8f else 0f
                val alto = ((topo + 6 - y) / 6f).coerceIn(0f, 1f) * 1.2f
                ponto(x, y, e.em(1.9f - nx * 1.3f + veio + fenda - alto))
            }
        }
    }

    /** A árvore de copa redonda, 40×46 (2×2 tiles): a do Vale, as de outono, as de fruta, as de Aeloria. */
    fun redonda(folhas: List<Int>, contorno: Int, madeira: List<Int>, variante: Int, caindo: Boolean = false, frutas: Boolean = false): Sprite {
        val img = Imagem(40, 46)
        val p = Pincel(img)
        val r = rampaDasFolhas(folhas)
        p.tronco(20, 26, 42, 6, madeira, curva = floatArrayOf(0f, 1.1f, -1f)[variante])
        // Dois galhos que somem dentro da copa.
        p.linha(18, 31, 13, 27, madeira[1])
        p.linha(22, 30, 27, 26, madeira[0])
        val cachos = when (variante) {
            0 -> listOf(
                Cacho(20f, 18f, 16f, 11.5f, -0.16f),
                Cacho(9.5f, 21f, 7.5f, 6.5f, -0.06f), Cacho(30.5f, 21f, 7.5f, 6.5f, -0.12f),
                Cacho(20f, 26f, 8f, 5f, -0.16f),
                Cacho(12.5f, 12.5f, 8.5f, 7f, 0.02f), Cacho(28f, 13f, 8.5f, 7f, -0.03f),
                Cacho(14f, 23f, 7f, 5.5f, -0.04f), Cacho(26.5f, 23.5f, 7f, 5.5f, -0.1f),
                Cacho(20f, 7.5f, 9f, 6f, 0.08f), Cacho(20.5f, 16.5f, 7.5f, 6f, 0.03f),
            )
            1 -> listOf(
                Cacho(20f, 17f, 15.5f, 12f, -0.16f),
                Cacho(31f, 18f, 7f, 6.5f, -0.1f), Cacho(8.5f, 18f, 7f, 6.5f, -0.04f),
                Cacho(17f, 26.5f, 8.5f, 5f, -0.14f), Cacho(27f, 25f, 6.5f, 5f, -0.16f),
                Cacho(24f, 8f, 9f, 6.5f, 0.03f), Cacho(13f, 9.5f, 8f, 6.5f, 0.07f),
                Cacho(28f, 15f, 6.5f, 5.5f, -0.02f), Cacho(12f, 21f, 7f, 5.5f, 0f), Cacho(21f, 18.5f, 7.5f, 6f, 0.02f),
            )
            else -> listOf(
                Cacho(20f, 18f, 16f, 11f, -0.16f),
                Cacho(9f, 15.5f, 7f, 6.5f, -0.03f), Cacho(31.5f, 15.5f, 6.5f, 6f, -0.1f),
                Cacho(10.5f, 23f, 7f, 5.5f, -0.1f), Cacho(29.5f, 23.5f, 7.5f, 5.5f, -0.14f), Cacho(20f, 26.5f, 7f, 4.5f, -0.18f),
                Cacho(16f, 8f, 8.5f, 6.5f, 0.07f), Cacho(26.5f, 10f, 8f, 6.5f, 0f),
                Cacho(17f, 17f, 7.5f, 6f, 0.04f), Cacho(24.5f, 20f, 7f, 5.5f, -0.04f),
            )
        }
        for ((k, c) in cachos.withIndex()) p.cacho(c, r, k + variante * 11)
        if (frutas) for (k in 0 until 12) {
            val x = 6 + ruido(k, 1 + variante, 61) % 27
            val y = 6 + ruido(k, 2 + variante, 61) % 21
            if (Cor.alfa(img[x, y]) != 0xFF || Cor.alfa(img[x + 2, y + 2]) != 0xFF) continue
            p.retangulo(x, y, 3, 3, Paleta.FLOR_VERMELHA)
            p.ponto(x, y + 2, Paleta.TELHA1)
            p.linhaH(x + 1, y + 2, 2, Paleta.TELHA1)
            p.ponto(x + 2, y, Paleta.TELHA2)
            p.ponto(x, y, Paleta.TELHA3)
            p.ponto(x + 1, y - 1, folhas[0])
        }
        contornar(img, contorno)
        if (caindo) for (k in 0 until 7) {
            // As folhas caídas em volta do pé.
            val x = 4 + ruido(k, 5 + variante, 67) % 31
            val y = 39 + ruido(k, 6 + variante, 67) % 6
            if (Cor.alfa(img[x, y]) != 0) continue
            p.ponto(x, y, folhas[3 - k % 3])
            p.ponto(x + 1, y, folhas[2 - k % 3])
        }
        Objetos.sombra(img, 20, 42, 13, 3)
        return Sprite.de(img)
    }

    /** O pinheiro, 34×54 (2×2 tiles): saias de galhos caídos, uma por cima da outra. Com [neve], cada uma leva a sua capa. */
    fun pinheiro(folhas: List<Int>, contorno: Int, madeira: List<Int>, variante: Int, neve: List<Int>? = null): Sprite {
        val img = Imagem(34, 54)
        val p = Pincel(img)
        val r = Escala(folhas)
        val branco = neve?.let { Escala(it) }
        p.tronco(17, 40, 50, 5, madeira)
        // De baixo para cima: onde a saia começa, onde ela acaba e a meia largura da barra.
        val saias = when (variante) {
            0 -> listOf(intArrayOf(27, 45, 15), intArrayOf(19, 37, 13), intArrayOf(12, 28, 10), intArrayOf(6, 20, 7), intArrayOf(1, 12, 5))
            1 -> listOf(intArrayOf(28, 46, 14), intArrayOf(20, 38, 12), intArrayOf(13, 30, 10), intArrayOf(7, 22, 8), intArrayOf(2, 14, 5))
            else -> listOf(intArrayOf(26, 44, 15), intArrayOf(17, 35, 12), intArrayOf(9, 26, 9), intArrayOf(3, 16, 6))
        }
        for ((n, s) in saias.withIndex()) {
            val (topo, base, meia) = s
            for (x in 17 - meia..17 + meia) {
                val lado = (x - 17f) / meia
                // A barra sobe para os lados e tem uma ponta em cada galho.
                val ponta = floatArrayOf(0f, 1.5f, 3f, 1.5f)[(x + n * 2 + variante).mod(4)]
                val barra = base - abs(lado) * abs(lado) * 4.5f - ponta
                val inicio = topo + abs(lado) * (base - topo) * 0.82f
                for (y in inicio.toInt()..barra.toInt()) {
                    val f = ((y - inicio) / (barra - inicio).coerceAtLeast(1f)).coerceIn(0f, 1f)
                    val agulha = if ((x * 2 + y * (if (lado < 0) 1 else -1)).mod(5) == 0) 0.45f else if ((x + y * 2).mod(7) == 0) -0.4f else 0f
                    // Claro nas pontas dos galhos, escuro debaixo da saia de cima; a luz vem da esquerda.
                    val v = 1.15f - lado * 1.05f + f * 0.75f + agulha - (if (n < saias.lastIndex && y - topo < 5) 0.7f else 0f)
                    p.ponto(x, y, r.em(v))
                    if (branco != null && (y - inicio < 2.2f + ruido(x / 2, n, 71) % 3 || barra - y < 1f && x % 4 == 0)) p.ponto(x, y, branco.em(2.7f - lado * 1.4f - f * 1.2f))
                }
                // O escuro embaixo da barra, por cima da saia seguinte.
                for (k in 1..2) {
                    val y = barra.toInt() + k
                    if (img.dentro(x, y) && Cor.alfa(img[x, y]) == 0xFF) p.ponto(x, y, Cor.misturar(img[x, y], folhas[0], if (k == 1) 0.75f else 0.4f))
                }
            }
        }
        contornar(img, contorno)
        Objetos.sombra(img, 17, 50, 13, 3)
        return Sprite.de(img)
    }

    /** A moita, 18×17 (1 tile), com frutinhas ou sem. */
    fun moita(folhas: List<Int>, contorno: Int, variante: Int, frutos: Int? = null): Sprite {
        val img = Imagem(18, 17)
        val p = Pincel(img)
        val r = Escala(folhas)
        val cachos = when (variante) {
            0 -> listOf(Cacho(9f, 10.5f, 7.5f, 4.8f, -0.14f), Cacho(5.5f, 9f, 4f, 3.6f, 0.02f), Cacho(12.5f, 9.5f, 4f, 3.6f, -0.04f), Cacho(9f, 6.5f, 4.4f, 3.6f, 0.08f))
            1 -> listOf(Cacho(9f, 10.5f, 7.5f, 4.6f, -0.14f), Cacho(12f, 7.5f, 4.4f, 4f, 0.02f), Cacho(5.5f, 9.5f, 4.2f, 3.8f, 0.06f), Cacho(10f, 11.5f, 4f, 2.8f, -0.02f))
            else -> listOf(Cacho(9f, 11f, 7f, 4.2f, -0.12f), Cacho(6.5f, 7.5f, 4.4f, 4f, 0.06f), Cacho(12f, 10f, 4.2f, 3.6f, -0.02f))
        }
        for ((k, c) in cachos.withIndex()) p.cacho(c, r, k + variante * 5 + 3, folhas = 0.85f)
        if (frutos != null) for ((x, y) in listOf(5 to 10, 9 to 6, 12 to 10, 8 to 12, 14 to 8)) {
            p.ponto(x, y, frutos)
            p.ponto(x + 1, y + 1, Cor.misturar(frutos, folhas[0], 0.55f))
        }
        contornar(img, contorno)
        Objetos.sombra(img, 9, 15, 7, 1)
        return Sprite.de(img)
    }

    // ---- As pedras ------------------------------------------------------------------------------------------

    /** Um bloco de pedra lavrado: cada faceta tem um tom só, com um fio de luz na quina de cima e o escuro na junta. */
    private fun Pincel.lavrada(cx: Float, cy: Float, rx: Float, ry: Float, e: Escala, semente: Int, faceta: Float, brilho: Float = 0f) {
        val colunas = ceil(2 * rx / faceta).toInt() + 1
        val linhas = ceil(2 * ry / faceta).toInt() + 1
        class Faceta(val x: Float, val y: Float, val tom: Float)
        val facetas = List(colunas * linhas) { k ->
            val fx = cx - rx + (k % colunas) * faceta + ruidoF(k, 1, semente) * faceta * 0.8f
            val fy = cy - ry + (k / colunas) * faceta + ruidoF(k, 2, semente) * faceta * 0.8f
            val nx = ((fx - cx) / rx).coerceIn(-1f, 1f)
            val ny = ((fy - cy) / ry).coerceIn(-1f, 1f)
            val nz = sqrt((1f - nx * nx - ny * ny).coerceAtLeast(0f))
            Faceta(fx, fy, 0.42f - 0.36f * nx - 0.48f * ny + 0.16f * nz + (ruidoF(k, 3, semente) - 0.5f) * 0.3f + brilho)
        }
        for (y in floor(cy - ry).toInt()..ceil(cy + ry).toInt()) for (x in floor(cx - rx).toInt()..ceil(cx + rx).toInt()) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - cy) / ry
            val a = atan2(ny, nx)
            val r = 1f + 0.05f * sin(a * 4f + semente) + 0.035f * sin(a * 7f + semente * 2f)
            if (nx * nx + ny * ny > r * r) continue
            var perto = facetas[0]
            var d0 = Float.MAX_VALUE
            var d1 = Float.MAX_VALUE
            for (f in facetas) {
                val dx = f.x - x
                val dy = (f.y - y) * 1.15f
                val d = dx * dx + dy * dy
                if (d < d0) {
                    d1 = d0
                    d0 = d
                    perto = f
                } else if (d < d1) {
                    d1 = d
                }
            }
            // Perto da junta com a faceta vizinha: clara se esta olha para a luz, escura se não.
            val junta = sqrt(d1) - sqrt(d0) < 1.1f
            val v = perto.tom * 3f + (if (junta) (if (x + 0.5f < perto.x && y < perto.y) 0.45f else -0.5f) else 0f) - (ny * 0.35f)
            ponto(x, y, e.em(v))
        }
    }

    private val MUSGO = Escala(listOf(Cor.rgb(0x2C4A24), Cor.rgb(0x41702E), Cor.rgb(0x68A044), Cor.rgb(0x9CCB68)))

    /** Rochedo, 34×34 (2×2 tiles), na pedra pedida; com musgo no alto, neve ou veios. */
    fun rochedo(cores: List<Int>, musgo: Boolean = false, neve: List<Int>? = null, veios: List<Int>? = null, semente: Int = 5): Sprite {
        val img = Imagem(34, 34)
        val p = Pincel(img)
        val e = Escala(cores)
        p.lavrada(17f, 21f, 15f, 10.5f, e, semente, 8f, brilho = -0.12f)
        p.lavrada(23.5f, 17.5f, 8f, 8.5f, e, semente + 3, 6.5f, brilho = -0.02f)
        p.lavrada(12f, 14.5f, 9.5f, 10.5f, e, semente + 7, 6.5f, brilho = 0.06f)
        // As lascas soltas no pé.
        p.lavrada(5f, 28f, 3f, 2.4f, e, semente + 1, 3f)
        p.lavrada(27.5f, 29f, 3.6f, 2.4f, e, semente + 2, 3f, brilho = -0.05f)
        val alto = IntArray(34) { x -> (0 until 34).firstOrNull { y -> Cor.alfa(img[x, y]) == 0xFF } ?: 99 }
        if (musgo) for (x in 3 until 30) {
            val grosso = ((Texturas.MEDIO[x * 3 + 20, semente] - 0.36f) * 13f).toInt().coerceAtMost(5)
            for (k in 0 until grosso) if (alto[x] + k < 26 && Cor.alfa(img[x, alto[x] + k]) == 0xFF) {
                p.ponto(x, alto[x] + k, MUSGO.em(2.7f - k * 0.5f - (x - 12) * 0.05f + if (ruido(x, k, 73) % 3 == 0) 0.5f else 0f))
            }
        }
        if (neve != null) {
            val b = Escala(neve)
            for (x in 1 until 33) {
                val grosso = 3 + (Texturas.MEDIO[x * 3, semente] * 5f).toInt()
                for (k in 0 until grosso) if (alto[x] + k < 27) p.ponto(x, alto[x] + k, b.em(3f - k * 0.35f - (x - 10) * 0.05f - if (k == grosso - 1) 1.4f else 0f))
            }
        }
        if (veios != null) for ((x, y) in listOf(8 to 14, 11 to 18, 15 to 22, 21 to 14, 25 to 19, 22 to 24, 9 to 24, 17 to 11)) {
            p.ponto(x, y, veios[3])
            p.ponto(x + 1, y, veios[2])
            p.ponto(x + 1, y + 1, veios[2])
            p.ponto(x + 2, y + 1, veios[1])
            p.ponto(x, y + 1, veios[1])
        }
        contornar(img, Cor.misturar(cores[0], Paleta.PRETO, 0.55f))
        Objetos.sombra(img, 17, 31, 15, 2)
        return Sprite.de(img)
    }

    /** Pedra pequena, 18×16 (1 tile). */
    fun pedra(cores: List<Int>, musgo: Boolean = false, semente: Int = 9): Sprite {
        val img = Imagem(18, 16)
        val p = Pincel(img)
        val e = Escala(cores)
        p.lavrada(10f, 10f, 6.6f, 4.4f, e, semente, 4.6f, brilho = -0.05f)
        p.lavrada(7f, 7.8f, 4.8f, 4.6f, e, semente + 4, 4f, brilho = 0.1f)
        if (musgo) for ((x, y, v) in listOf(Triple(5, 4, 2.6f), Triple(6, 4, 2.9f), Triple(7, 4, 2.3f), Triple(4, 5, 2f), Triple(5, 5, 2.1f), Triple(6, 5, 1.6f), Triple(12, 6, 1.8f), Triple(13, 7, 1.4f))) {
            if (Cor.alfa(img[x, y]) == 0xFF) p.ponto(x, y, MUSGO.em(v))
        }
        contornar(img, Cor.misturar(cores[0], Paleta.PRETO, 0.55f))
        Objetos.sombra(img, 9, 14, 7, 1)
        return Sprite.de(img)
    }
}
