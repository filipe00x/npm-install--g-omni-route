package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite

/** O que sobe em volta de uma arma com o dragão. */
enum class Particula { FAISCA, BOLHA, FLOCO, BRASA }

/**
 * O visual que a bênção de um dragão dá às armas. As rampas vão do escuro ao claro: [metal] pinta a
 * lâmina, a ponta e o metal da arma; [acento], o que era dourado; [escama], a empunhadura e o cabo,
 * que ganham escamas. [veio] é a cor das veias acesas no metal (o raio da tempestade, a lava do
 * fogo), e [aura], a das partículas em volta da arma.
 */
enum class CorDoDragao(
    val nome: String,
    internal val metal: IntArray,
    internal val acento: IntArray,
    internal val escama: IntArray,
    internal val veio: Int?,
    internal val aura: IntArray,
    val particula: Particula,
) {
    TEMPESTADE(
        "Tempestade",
        // Branco como as escamas do Voltheron, com a sombra lilás, e o cabo de escamas de ouro, como a coroa dele.
        metal = intArrayOf(0x2E2646, 0x6A6088, 0xA49EC2, 0xDCD8EC, 0xFFFDF4),
        acento = intArrayOf(0x8A5012, 0xE6A532, 0xFFE38A),
        escama = intArrayOf(0x9A6A16, 0xDDAA34, 0xFFDF7E),
        veio = 0xFFCF40,
        aura = intArrayOf(0xFFC63A, 0xFFF3C4),
        particula = Particula.FAISCA,
    ),
    MARES(
        "Marés",
        // O azul-cobalto da Nerissa, com a borda branca e a pérola da testa.
        metal = intArrayOf(0x0E1650, 0x1C2E8C, 0x3256C2, 0x6E92E8, 0xE8F0FF),
        acento = intArrayOf(0x8E9AB2, 0xC8D2E2, 0xF4F7FD),
        escama = intArrayOf(0x0C1240, 0x182878, 0x2C48B0),
        veio = null,
        aura = intArrayOf(0x5C88EA, 0xE6EEFF),
        particula = Particula.BOLHA,
    ),
    GELO(
        "Gelo",
        metal = intArrayOf(0x34567A, 0x6890B8, 0xA0C8E6, 0xD6EEFA, 0xFFFFFF),
        acento = intArrayOf(0x3E9CC8, 0x96DEF4, 0xE8FCFF),
        escama = intArrayOf(0x587494, 0x88A6C0, 0xC2D8EA),
        veio = null,
        aura = intArrayOf(0xB4E6FA, 0xFFFFFF),
        particula = Particula.FLOCO,
    ),
    FOGO(
        "Fogo",
        metal = intArrayOf(0x140E10, 0x241818, 0x3A2424, 0x5A3028, 0x8A4630),
        acento = intArrayOf(0xA03A10, 0xF07A20, 0xFFD060),
        escama = intArrayOf(0x1C1414, 0x34221E, 0x56342A),
        veio = 0xFF8A2A,
        aura = intArrayOf(0xFF9A30, 0xFFE07A),
        particula = Particula.BRASA,
    ),
}

/**
 * As armas com o dragão. A arma continua a mesma, com a mesma forma e a gema do tier; o que muda é a
 * cor de cada material, as escamas no cabo, as veias acesas no metal e as partículas em volta.
 */
internal object ArmasDosDragoes {
    private enum class Material { GEMA, ESCURO, METAL, OURO, MADEIRA, OUTRA }

    private val GEMA = DesenhosDoHeroi.GEMA_MARCADORA.map { Cor.rgb(it) }.toSet()
    private val cache = HashMap<Pair<Peca, CorDoDragao>, Peca>()

    /** A peça da arma com o dragão. A gema marcadora fica como está, para o tier pintar depois. */
    fun transformar(peca: Peca, cor: CorDoDragao): Peca = cache.getOrPut(peca to cor) {
        val s = peca.sprite
        val saida = IntArray(s.pixels.size)
        fun opaco(x: Int, y: Int) = x in 0 until s.largura && y in 0 until s.altura && Cor.alfa(s[x, y]) != 0
        for (y in 0 until s.altura) {
            for (x in 0 until s.largura) {
                val c = s[x, y]
                if (Cor.alfa(c) == 0) continue
                // A posição na grade do herói, para o desenho das escamas e das veias não depender do recorte.
                val gx = peca.x + x
                val gy = peca.y + y
                val l = luma(c)
                saida[y * s.largura + x] = Cor.rgb(
                    when (material(c)) {
                        Material.GEMA -> c and 0xFFFFFF
                        Material.ESCURO -> cor.metal[0]
                        Material.METAL -> {
                            val i = degrau(l, 30, 230, cor.metal.size)
                            val borda = !opaco(x - 1, y) || !opaco(x, y - 1)
                            when {
                                cor.veio != null && i in 1..3 && (gy * 3 + gx * 2) % 7 == 0 -> cor.veio
                                // O gelo e a pérola acendem a borda do lado da luz.
                                cor.veio == null && borda && i >= 2 -> cor.metal.last()
                                else -> cor.metal[i]
                            }
                        }
                        Material.OURO -> cor.acento[degrau(l, 60, 220, cor.acento.size)]
                        Material.MADEIRA -> {
                            val i = degrau(l, 20, 150, cor.escama.size)
                            // As escamas: em linhas alternadas, um pixel sim, um não, um tom mais claro.
                            if (gy % 2 == 0 && (gx + gy / 2) % 2 == 0) cor.escama[minOf(i + 1, cor.escama.lastIndex)] else cor.escama[i]
                        }
                        Material.OUTRA -> Cor.misturar(Cor.rgb(c), Cor.rgb(cor.metal[degrau(l, 30, 230, cor.metal.size)]), 0.5f) and 0xFFFFFF
                    },
                )
            }
        }
        Peca(peca.x, peca.y, Sprite(s.largura, s.altura, saida))
    }

    /**
     * As partículas em volta da arma, já desenhada (e contornada) em [img]: caem no fundo vazio, a 2
     * pixels da arma, por fora do contorno. São de 3 a 10, conforme o tamanho da arma, e [fase] as faz
     * andar para cima pelos lugares em volta, como se subissem.
     */
    fun aura(img: Imagem, peca: Peca, cor: CorDoDragao, fase: Int) {
        val s = peca.sprite
        val arma = HashSet<Int>()
        for (y in 0 until s.altura) for (x in 0 until s.largura) {
            if (Cor.alfa(s[x, y]) != 0) arma += (peca.y + y) * img.largura + (peca.x + x)
        }
        fun vazio(x: Int, y: Int) = img.dentro(x, y) && Cor.alfa(img[x, y]) == 0
        fun pertoDaArma(x: Int, y: Int, d: Int): Boolean {
            for (dy in -d..d) for (dx in -d..d) {
                val q = (y + dy) * img.largura + (x + dx)
                if (img.dentro(x + dx, y + dy) && q in arma) return true
            }
            return false
        }
        // Os lugares em volta, na ordem de leitura: voltar na lista é subir.
        val lugares = ArrayList<Int>()
        for (y in 0 until img.altura) for (x in 0 until img.largura) {
            if (vazio(x, y) && !pertoDaArma(x, y, 1) && pertoDaArma(x, y, 2)) lugares += y * img.largura + x
        }
        if (lugares.isEmpty()) return
        val quantas = (lugares.size / 9).coerceIn(3, 10).coerceAtMost(lugares.size)
        val passo = lugares.size / quantas
        val subida = (-fase * 2).mod(lugares.size)
        val claro = Cor.rgb(cor.aura[1])
        val forte = Cor.rgb(cor.aura[0])
        for (k in 0 until quantas) {
            val lugar = lugares[(k * passo + subida) % lugares.size]
            val x = lugar % img.largura
            val y = lugar / img.largura
            when (cor.particula) {
                Particula.FAISCA -> {
                    img[x, y] = forte
                    if (vazio(x + 1, y - 1)) img[x + 1, y - 1] = claro
                }
                Particula.BOLHA -> {
                    img[x, y] = claro
                    if (vazio(x, y - 1) && !pertoDaArma(x, y - 1, 1)) img[x, y - 1] = forte
                }
                Particula.FLOCO -> img[x, y] = if ((x + y) % 2 == 0) claro else forte
                Particula.BRASA -> {
                    img[x, y] = forte
                    if (vazio(x, y - 1) && !pertoDaArma(x, y - 1, 1)) img[x, y - 1] = claro
                }
            }
        }
    }

    private fun material(c: Int): Material {
        if (Cor.rgb(c) in GEMA) return Material.GEMA
        val r = Cor.vermelho(c)
        val g = Cor.verde(c)
        val b = Cor.azul(c)
        val mx = maxOf(r, g, b)
        val mn = minOf(r, g, b)
        val sat = if (mx == 0) 0f else (mx - mn) / mx.toFloat()
        val l = luma(c)
        val h = matiz(r, g, b, mx, mn)
        return when {
            l < 36 -> Material.ESCURO
            sat < 0.25f -> Material.METAL
            h in 190f..260f && sat < 0.5f && l > 70 -> Material.METAL
            h in 38f..62f && sat >= 0.35f && l >= 90 -> Material.OURO
            h in 8f..45f && sat >= 0.25f && l < 150 -> Material.MADEIRA
            else -> Material.OUTRA
        }
    }

    private fun luma(c: Int) = (Cor.vermelho(c) * 299 + Cor.verde(c) * 587 + Cor.azul(c) * 114) / 1000

    /** O degrau da rampa de [n] cores para o brilho [l], de [de] (o primeiro) a [ate] (o último). */
    private fun degrau(l: Int, de: Int, ate: Int, n: Int): Int = ((l - de) * n / (ate - de + 1)).coerceIn(0, n - 1)

    private fun matiz(r: Int, g: Int, b: Int, mx: Int, mn: Int): Float {
        if (mx == mn) return 0f
        val d = (mx - mn).toFloat()
        val h = when (mx) {
            r -> ((g - b) / d) % 6f
            g -> (b - r) / d + 2f
            else -> (r - g) / d + 4f
        } * 60f
        return if (h < 0) h + 360f else h
    }
}
