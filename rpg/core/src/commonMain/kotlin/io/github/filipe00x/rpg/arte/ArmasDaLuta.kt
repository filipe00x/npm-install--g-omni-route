package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * As armas na mão do herói da luta: a miniatura de cada uma das 71, no tamanho do boneco do mapa e com as cores da arte
 * grande dela. Nada aqui é um desenho pronto girado: em cada uma das [DIRECOES] a arma é **traçada de novo**, com linhas
 * limpas de largura constante e a cabeça dela (a lâmina do machado, o bloco do martelo, o sol do cajado) por cima. Por isso
 * ela nunca fica serrilhada, e é do mesmo mundo dos bichos e das árvores.
 *
 * Num traço, `u` é a distância da mão para a ponta (negativa: para o pomo) e `v`, para o lado do gume, que é a frente do
 * golpe.
 */
internal object ArmasDaLuta {
    /** Uma volta tem 16 direções: 0 é em pé, 4 é para a frente, 8 para baixo, 12 para trás. */
    const val DIRECOES = 16

    /** O lado da folha em que cada arma é traçada; a mão fica no meio dela. */
    const val LADO = 64
    const val MEIO = LADO / 2

    // As direções entre as retas usam a inclinação de 1 para 2, que em pixels dá degraus sempre iguais.
    private val SENOS = floatArrayOf(0f, 0.4472f, 0.7071f, 0.8944f, 1f, 0.8944f, 0.7071f, 0.4472f, 0f, -0.4472f, -0.7071f, -0.8944f, -1f, -0.8944f, -0.7071f, -0.4472f)

    fun seno(direcao: Int): Float = SENOS[direcao and 15]
    fun cosseno(direcao: Int): Float = SENOS[(direcao + 4) and 15]

    /** A direção mais perto de tantos [graus]. */
    fun direcaoDe(graus: Float): Int = (graus / 22.5f).roundToInt() and 15

    /** Da mão até a ponta de cada tipo de arma, em pixels da luta. */
    fun comprimento(arma: Arma): Int = when (arma) {
        Arma.FORCADO -> 17
        Arma.ESPADA_DA_VANGUARDA -> 12
        Arma.ESPADA_LONGA, Arma.FLAMBERGA_SOLAR, Arma.RAPIEIRA_DO_CORSARIO -> 15
        else -> when (arma.tipo) {
            TipoDeArma.ESPADA -> 13
            TipoDeArma.LANCA -> 18
            TipoDeArma.MACHADO -> 13
            TipoDeArma.MARTELO -> 12
            TipoDeArma.ARCO -> 8
            TipoDeArma.BESTA -> 9
            TipoDeArma.ADAGAS -> 8
            TipoDeArma.CAJADO -> 15
            TipoDeArma.CETRO -> 11
            TipoDeArma.GRIMORIO -> 7
        }
    }

    private val cores = HashMap<Pair<Arma, CorDoDragao?>, HashMap<Int, Int>>()

    /**
     * Traça a [arma] na [direcao] da tela numa folha de [LADO]×[LADO], com a mão no meio, sem contorno. Com [espelhada], o
     * gume fica do outro lado (é a arma de quem olha para a esquerda), mas a luz continua em cima e à esquerda. [encolhe]
     * encurta a arma (ela aponta para quem olha, ou para longe). [corda] é quanto o arco e a besta estão puxados.
     */
    fun tracar(
        arma: Arma, direcao: Int, espelhada: Boolean = false, encolhe: Float = 1f, corda: Float = 0f,
        dragao: CorDoDragao? = null, tier: Tier = Tier.T1,
    ): Imagem {
        val img = Imagem(LADO, LADO)
        val t = Traco(img, direcao, if (espelhada) -1f else 1f, encolhe, corda, Cor.rgb(tier.rampa.last()))
        t.desenhar(arma)
        if (dragao != null) {
            val troca = cores.getOrPut(arma to dragao) { HashMap() }
            for (i in img.pixels.indices) {
                val c = img.pixels[i]
                if (c != 0) img.pixels[i] = troca.getOrPut(c) { ArmasDosDragoes.transformar(Peca(0, 0, Sprite(1, 1, intArrayOf(c))), dragao).sprite.pixels[0] }
            }
        }
        return img
    }

    /** Onde fica, a partir da mão, o ponto a [u] pixels para a ponta e [v] para o lado do gume, com a arma na [direcao]. */
    fun lugar(direcao: Int, espelhada: Boolean, u: Float, v: Float): Pair<Float, Float> {
        val g = if (espelhada) -1f else 1f
        return (seno(direcao) * u + cosseno(direcao) * v * g) to (-cosseno(direcao) * u + seno(direcao) * v * g)
    }

    /** O escudo de cada martelo, de frente, sem contorno. */
    fun escudo(arma: Arma): Sprite? = when (arma) {
        Arma.MACA_E_BROQUEL -> BROQUEL
        Arma.MARTELO_E_ESCUDO_PIPA -> PIPA
        Arma.MARTELO_E_PAVES_LUNAR -> PAVES
        Arma.MALHO_E_ESCUDO_DO_SOL -> ESCUDO_DO_SOL
        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> ESCAMAS
        Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> ESCUDO_DE_OBSIDIANA
        Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> CASCA
        else -> null
    }

    /** O livro fechado de cada grimório e a capa dele (a escura e a clara), para o livro aberto. */
    fun livro(arma: Arma): Sprite = when (arma) {
        Arma.GRIMORIO_DO_OLHO -> OLHO
        Arma.GRIMORIO_ACORRENTADO -> ACORRENTADO
        Arma.GRIMORIO_DO_ECLIPSE -> ECLIPSE
        Arma.GRIMORIO_DE_ESCAMAS -> LIVRO_DE_ESCAMAS
        Arma.GRIMORIO_DO_CORVO -> CORVO
        Arma.GRIMORIO_DE_RAIZES -> RAIZES
        else -> FIVELAS
    }

    fun capaDoLivro(arma: Arma): Pair<Int, Int> = when (arma) {
        Arma.GRIMORIO_DO_OLHO -> 0x5C2C7E to 0x8446AA
        Arma.GRIMORIO_ACORRENTADO -> 0x24326A to 0x5670BA
        Arma.GRIMORIO_DO_ECLIPSE -> 0x1E1A20 to 0xC8922A
        Arma.GRIMORIO_DE_ESCAMAS -> 0x5A1C22 to 0xB84E38
        Arma.GRIMORIO_DO_CORVO -> 0x302A32 to 0x605662
        Arma.GRIMORIO_DE_RAIZES -> 0x5E3A1C to 0x4C8C2C
        else -> 0x664026 to 0xBC844C
    }.let { (a, b) -> Cor.rgb(a) to Cor.rgb(b) }

    /** Do meio do arco até cada ponta. */
    const val MEIO_ARCO = 8f

    /** Quanto o arco está para a frente da mão a [u] pixels do meio: a barriga na frente, e as pontas perto da corda. */
    fun curvaDoArco(arma: Arma, u: Float): Float {
        val t = abs(u) / MEIO_ARCO
        return when (arma) {
            // Os recurvos dobram para trás perto da mão e viram as pontas para a frente de novo.
            Arma.ARCO_RECURVO -> 1.4f - 5.6f * t * t + 3f * t * t * t * t
            Arma.ARCO_DE_CHIFRE -> 1.2f - 5.4f * t * t + 3.4f * t * t * t * t
            Arma.ARCO_CRESCENTE, Arma.ARCO_ELFICO -> 1.6f - 4f * t * t
            else -> 1.4f - 3.4f * t * t
        }
    }

    fun corDaCorda(arma: Arma): Int = if (arma == Arma.ARCO_DE_OSSO_DE_DRAGAO) VERMELHO else CORDA

    // ---- As rampas ---------------------------------------------------------------------------------

    private fun r(vararg c: Int) = IntArray(c.size) { Cor.rgb(c[it]) }

    // Do claro ao escuro: a luz vem de cima e da esquerda.
    private val ACO = r(0xE4ECF8, 0xA6B4CC, 0x6E7C98)
    private val ACO_FRIO = r(0xF2F6FA, 0xC4CED8, 0x8A96A2)
    private val LUAR = r(0xEEF4FE, 0xB2C0DC, 0x7686A6)
    private val FERRO = r(0x8A96A2, 0x56606C, 0x3E464F)
    private val OURO = r(0xFFF4B8, 0xF0CC5A, 0xC8922A)
    private val OSSO = r(0xF0E8D0, 0xCCC09E, 0x968A6A)
    private val OBSIDIANA = r(0x6A6090, 0x3C3354, 0x251E38)
    private val BRASA = r(0xFFEE9E, 0xFFAE3E, 0xDA5E18)
    private val RUBRO = r(0xB84E38, 0x88302C, 0x5A1C22)
    private val PEDRA_DO_BOSQUE = r(0xEEC27E, 0xC8944C, 0x8E6230)
    private val VIOLETA = r(0xD8A8F0, 0xB078D2, 0x7440A0)
    private val CORAL = r(0xFFC4A2, 0xF2866A, 0xD25048)

    // Os cabos: o tom de quase tudo e o das amarras.
    private val MADEIRA = r(0xB0803E, 0x86582C)
    private val AZUL = r(0x5670BA, 0x384E92)
    private val BRANCO = r(0xF2F0F6, 0xC8C6D4)
    private val SANGUE = r(0x88302C, 0x5A1C22)
    private val MARINHO = r(0x5AAC9A, 0x328278)
    private val NEGRO = r(0x5A4E7A, 0x3C3354)
    private val PRATA = r(0xB2C0DC, 0x7686A6)

    private val CORDA = Cor.rgb(0xF4EAC8)
    private val VERMELHO = Cor.rgb(0xD83A34)
    private val VERDE = Cor.rgb(0x5C9C4A)
    private val VERDE_CLARO = Cor.rgb(0x78B44A)
    private val COURO = Cor.rgb(0x664026)
    private val AGUA = Cor.rgb(0x58C0F0)

    // ---- O traço -------------------------------------------------------------------------------------

    /** Quem traça uma arma numa direção, em pixels inteiros. */
    private class Traco(val img: Imagem, direcao: Int, val gume: Float, val encolhe: Float, val corda: Float, val gema: Int) {
        private val s = seno(direcao)
        private val c = cosseno(direcao)

        /** O eixo em que a linha anda de um em um pixel: true é o vertical. */
        private val emPe = abs(c) >= abs(s)

        private fun x(u: Float, v: Float) = MEIO + s * u * encolhe + c * v * gume
        private fun y(u: Float, v: Float) = MEIO - c * u * encolhe + s * v * gume

        fun ponto(u: Float, v: Float, cor: Int) = pintar(arredonda(x(u, v)), arredonda(y(u, v)), cor)

        private fun arredonda(k: Float) = floor(k + 0.5f).toInt()

        private fun pintar(px: Int, py: Int, cor: Int) {
            if (px in 1 until LADO - 1 && py in 1 until LADO - 1) img[px, py] = cor
        }

        /** Uma linha de um pixel, com degraus iguais, de [u0] a [u1], a [v] pixels do eixo da arma. */
        fun fio(u0: Float, u1: Float, cor: Int, v: Float = 0f) = lamina(u0, u1, intArrayOf(cor), { v }, { 1f })

        /** Uma linha de um pixel em qualquer rumo, de um ponto a outro. */
        fun risco(u0: Float, v0: Float, u1: Float, v1: Float, cor: Int) {
            val ax = x(u0, v0)
            val ay = y(u0, v0)
            val bx = x(u1, v1)
            val by = y(u1, v1)
            val n = max(1, max(abs(bx - ax), abs(by - ay)).roundToInt())
            for (k in 0..n) pintar(arredonda(ax + (bx - ax) * k / n), arredonda(ay + (by - ay) * k / n), cor)
        }

        /**
         * Uma lâmina de [u0] a [u1]: a cada passo, uma fileira de pixels atravessada, com a [largura] e o desvio [curva] de
         * cada altura (de 0 a 1). Os [tons] vão do lado da luz ao da sombra; o [fio] acende o gume.
         */
        fun lamina(u0: Float, u1: Float, tons: IntArray, curva: (Float) -> Float = { 0f }, largura: (Float) -> Float = { 2f }) {
            val eixo = if (emPe) -c else s
            val outro = if (emPe) s else -c
            val lado = if (emPe) c else s
            val anda = if (eixo >= 0f) 1 else -1
            val de = arredonda(u0 * eixo * encolhe)
            val n = max(0, abs(arredonda(u1 * eixo * encolhe) - de))
            for (k in 0..n) {
                val t = if (n == 0) 0f else k / n.toFloat()
                // O lugar vem da linha que passa pela mão: todos os pedaços da arma caem nos mesmos degraus.
                val a = de + k * anda
                val meio = a * outro / eixo + curva(t) * gume / lado
                val w = max(1, largura(t).roundToInt())
                val b0 = floor(meio - (w - 1) / 2f + 0.5f - if (w % 2 == 0) 0.01f else 0f).toInt()
                for (j in 0 until w) {
                    val cor = tons[if (w == 1) min(1, tons.lastIndex) else (j * tons.size / w).coerceIn(0, tons.lastIndex)]
                    if (emPe) pintar(MEIO + b0 + j, MEIO + a, cor) else pintar(MEIO + a, MEIO + b0 + j, cor)
                }
            }
        }

        /** Uma forma cheia, com os cantos em pares (u, v): os [tons] vão do lado da luz ao da sombra. */
        fun forma(tons: IntArray, vararg cantos: Pair<Float, Float>) {
            val xs = cantos.map { x(it.first, it.second) }
            val ys = cantos.map { y(it.first, it.second) }
            val x0 = floor(xs.min()).toInt()
            val x1 = floor(xs.max() + 1f).toInt()
            val y0 = floor(ys.min()).toInt()
            val y1 = floor(ys.max() + 1f).toInt()
            val luz0 = (x0 + y0).toFloat()
            val luz1 = (x1 + y1).toFloat()
            for (py in y0..y1) for (px in x0..x1) {
                // Dentro do polígono, com uma folga de um terço de pixel: as pontas finas não somem.
                var dentro = false
                var perto = false
                var j = cantos.lastIndex
                for (i in cantos.indices) {
                    if ((ys[i] > py) != (ys[j] > py) && px < (xs[j] - xs[i]) * (py - ys[i]) / (ys[j] - ys[i]) + xs[i]) dentro = !dentro
                    if (!perto && distancia(px.toFloat(), py.toFloat(), xs[i], ys[i], xs[j], ys[j]) < 0.34f) perto = true
                    j = i
                }
                if (!dentro && !perto) continue
                val k = (px + py - luz0) / max(1f, luz1 - luz0)
                pintar(px, py, tons[(k * tons.size).toInt().coerceIn(0, tons.lastIndex)])
            }
        }

        private fun distancia(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
            val vx = bx - ax
            val vy = by - ay
            val t = (((px - ax) * vx + (py - ay) * vy) / max(0.001f, vx * vx + vy * vy)).coerceIn(0f, 1f)
            val ox = px - ax - vx * t
            val oy = py - ay - vy * t
            return sqrt(ox * ox + oy * oy)
        }

        /** Um desenhinho que nunca gira (um sol, uma pérola, uma flor), com o meio em ([u], [v]). */
        fun selo(sprite: Sprite, u: Float, v: Float = 0f) {
            val px = arredonda(x(u, v)) - sprite.largura / 2
            val py = arredonda(y(u, v)) - sprite.altura / 2
            for (yy in 0 until sprite.altura) for (xx in 0 until sprite.largura) if (sprite[xx, yy] ushr 24 != 0) pintar(px + xx, py + yy, sprite[xx, yy])
        }

        /** O cabo comprido: uma linha de um pixel, com as amarras de couro perto da mão. */
        fun haste(u0: Float, u1: Float, tons: IntArray) {
            fio(u0, u1, tons[0])
            for (u in listOf(-3f, 3f)) if (u > u0 && u < u1) ponto(u, 0f, tons[1])
        }

        /** O punho de uma espada ou adaga: o cabo de couro, a guarda atravessada e o pomo. */
        fun punho(guarda: Float, cor: IntArray, pomo: Int = cor[1]) {
            fio(-1f, 1f, COURO)
            ponto(-2f, 0f, pomo)
            risco(2f, -guarda, 2f, guarda, cor[1])
            ponto(2f, -guarda, cor[0])
            ponto(2f, 0f, gema)
        }

        // ---- As 71 armas -----------------------------------------------------------------------------

        fun desenhar(arma: Arma) {
            when (arma) {
                Arma.FORCADO -> {
                    haste(-8f, 11f, MADEIRA)
                    risco(12f, -2f, 12f, 2f, ACO[2])
                    for (v in listOf(-2f, 0f, 2f)) fio(12f, 16f, ACO[if (v < 0f) 0 else 1], v)
                }
                // ---- Espadas ----
                Arma.ESPADA_DA_VANGUARDA -> {
                    lamina(3f, 11f, intArrayOf(ACO_FRIO[0], FERRO[1]))
                    punho(2f, OURO)
                    ponto(-3f, 0f, VERDE)
                }
                Arma.ESPADA_LONGA -> {
                    lamina(3f, 14f, intArrayOf(ACO[0], ACO[1], ACO[2]), largura = { if (it > 0.93f) 1f else 3f })
                    punho(3f, OURO)
                }
                Arma.SABRE_CRESCENTE -> {
                    lamina(3f, 12f, intArrayOf(LUAR[0], LUAR[2]), curva = { 3.2f * it * it }, largura = { if (it > 0.9f) 1f else 2f })
                    punho(1.4f, OSSO)
                }
                Arma.FLAMBERGA_SOLAR -> {
                    lamina(3f, 14f, intArrayOf(ACO[0], ACO[2]), curva = { if ((it * 11f).toInt() % 4 < 2) 0f else 1f }, largura = { if (it > 0.93f) 1f else 2f })
                    punho(2f, OURO)
                    ponto(3f, -1.4f, OURO[1])
                    ponto(3f, 1.4f, OURO[1])
                    ponto(1f, -1.4f, OURO[2])
                    ponto(1f, 1.4f, OURO[2])
                }
                Arma.PRESA_DE_DRAGAO -> {
                    lamina(3f, 12f, OSSO, curva = { 1.2f * it }, largura = { if (it < 0.12f) 3f else 4f - 3.4f * it })
                    punho(2f, RUBRO)
                }
                Arma.RAPIEIRA_DO_CORSARIO -> {
                    fio(3f, 14f, ACO_FRIO[0])
                    punho(1.4f, OURO)
                    ponto(1f, 1.6f, OURO[1])
                    ponto(0f, 2f, OURO[2])
                }
                Arma.LAMINA_DE_OBSIDIANA -> {
                    lamina(3f, 12f, intArrayOf(OBSIDIANA[0], OBSIDIANA[1], OBSIDIANA[2]), largura = { if (it > 0.9f) 1f else 3f })
                    for (u in listOf(4f, 6f, 8f, 10f)) ponto(u, 0f, BRASA[1])
                    punho(2f, BRASA)
                }
                // ---- Lanças ----
                Arma.LANCA_DE_JAVALI -> {
                    haste(-8f, 11f, MADEIRA)
                    risco(12f, -2f, 12f, 2f, FERRO[1])
                    ponto(11f, 0f, VERMELHO)
                    forma(ACO_FRIO, 13f to -1.2f, 15f to -1.2f, 17.6f to 0f, 15f to 1.2f, 13f to 1.2f)
                }
                Arma.LANCA_DE_GUERRA -> {
                    haste(-8f, 11f, MADEIRA)
                    forma(ACO, 12f to -1f, 14f to -1.8f, 18f to 0f, 14f to 1.8f, 12f to 1f)
                    ponto(12f, 0f, OURO[1])
                    ponto(11f, 0f, OURO[2])
                    risco(10f, -1f, 9f, -2f, VERMELHO)
                }
                Arma.GLAIVE_LUNAR -> {
                    haste(-8f, 11f, AZUL)
                    lamina(11f, 17f, LUAR, curva = { 2.2f * it * it }, largura = { if (it > 0.85f) 1f else 3f })
                    ponto(14f, -3f, OSSO[0])
                    ponto(15f, -3f, OSSO[1])
                    ponto(11f, 0f, OSSO[0])
                }
                Arma.LANCA_DOS_RAIOS -> {
                    haste(-8f, 11f, BRANCO)
                    selo(SOL_DE_RAIOS, 14f)
                    fio(16f, 18f, OURO[0])
                }
                Arma.LANCA_DRAGAO -> {
                    haste(-8f, 11f, SANGUE)
                    forma(RUBRO, 11f to -1f, 13f to -2.4f, 15f to -1f, 15f to 1f, 13f to 2.4f, 11f to 1f)
                    ponto(13f, 0f, BRASA[1])
                    lamina(15f, 18f, OSSO, largura = { if (it > 0.5f) 1f else 2f })
                }
                Arma.TRIDENTE_DAS_MARES -> {
                    haste(-8f, 11f, MARINHO)
                    risco(12f, -3f, 12f, 3f, LUAR[2])
                    ponto(12f, 0f, OURO[1])
                    fio(13f, 18f, LUAR[0])
                    fio(12f, 16f, LUAR[0], -3f)
                    fio(12f, 16f, LUAR[1], 3f)
                }
                Arma.ALABARDA -> {
                    haste(-8f, 14f, MADEIRA)
                    forma(ACO_FRIO, 11f to 0.6f, 10f to 4f, 13f to 5f, 15.4f to 4f, 14.6f to 0.6f)
                    fio(14f, 18f, ACO_FRIO[0])
                    risco(13f, -1f, 12f, -2.4f, FERRO[1])
                }
                // ---- Machados ----
                Arma.MACHADO_BARBADO -> {
                    haste(-5f, 12f, MADEIRA)
                    forma(ACO_FRIO, 12f to 0.6f, 12.4f to 3.6f, 9f to 5f, 5.6f to 4f, 8f to 0.6f)
                    ponto(11f, 0f, OURO[2])
                    ponto(9f, 0f, OURO[2])
                }
                Arma.MACHADO_DE_BATALHA -> {
                    haste(-5f, 12f, MADEIRA)
                    forma(ACO, 13f to 1f, 14f to 4.4f, 10f to 6.4f, 6f to 4.4f, 7.4f to 1f)
                    risco(10f, 2f, 10f, 3f, OURO[2])
                    fio(12f, 14f, ACO[1])
                    risco(11f, -1f, 10f, -2f, ACO[1])
                }
                Arma.MACHADO_DAS_DUAS_LUAS -> {
                    haste(-5f, 12f, AZUL)
                    for (l in listOf(-1f, 1f)) forma(LUAR, 11.4f to l, 14f to 5.4f * l, 10f to 4.4f * l, 6f to 5.4f * l, 8.6f to l)
                    ponto(10f, 0f, gema)
                    ponto(12f, 0f, OSSO[0])
                }
                Arma.MACHADO_DO_SOL -> {
                    haste(-5f, 11f, BRANCO)
                    selo(DISCO_DO_SOL, 10.6f, 1.8f)
                }
                Arma.MACHADO_SERRILHADO -> {
                    haste(-5f, 12f, SANGUE)
                    forma(RUBRO, 13f to -1f, 13f to 4.4f, 7f to 4.4f, 7f to 0.4f)
                    for (u in listOf(7f, 9f, 11f, 13f)) ponto(u, 5.6f, OSSO[0])
                    ponto(13.6f, 0f, OSSO[1])
                }
                Arma.MACHADO_DE_OBSIDIANA -> {
                    haste(-5f, 12f, NEGRO)
                    forma(OBSIDIANA, 12.6f to 0.6f, 9.6f to 6f, 6.4f to 0.6f)
                    ponto(9.6f, 2f, BRASA[1])
                    ponto(9.6f, 3f, BRASA[0])
                    ponto(10.6f, 2f, BRASA[2])
                }
                Arma.MACHADO_DO_BOSQUE -> {
                    haste(-5f, 12f, MADEIRA)
                    forma(PEDRA_DO_BOSQUE, 12.4f to 0.6f, 11f to 4f, 9f to 5f, 7f to 3f, 7f to 0.6f)
                    ponto(13f, 1f, VERDE_CLARO)
                    ponto(6f, 1f, VERDE)
                    ponto(6f, 2f, VERDE_CLARO)
                }
                // ---- Martelos ----
                Arma.MACA_E_BROQUEL -> {
                    haste(-4f, 9f, MADEIRA)
                    selo(MACA, 10f)
                }
                Arma.MARTELO_E_ESCUDO_PIPA -> {
                    haste(-4f, 9f, MADEIRA)
                    bloco(ACO, 3f)
                    risco(10f, -2f, 10f, 2f, OURO[2])
                }
                Arma.MARTELO_E_PAVES_LUNAR -> {
                    haste(-4f, 9f, AZUL)
                    bloco(LUAR, 3f)
                    ponto(13f, 0f, LUAR[0])
                }
                Arma.MALHO_E_ESCUDO_DO_SOL -> {
                    haste(-4f, 9f, BRANCO)
                    bloco(OURO, 3f)
                    ponto(10f, 0f, VERMELHO)
                    ponto(10f, 1f, VERMELHO)
                }
                Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> {
                    haste(-4f, 9f, SANGUE)
                    bloco(RUBRO, 2f)
                    for (l in listOf(-1f, 1f)) {
                        risco(9f, 3f * l, 11f, 3f * l, OSSO[1])
                        ponto(12f, 3f * l, OSSO[0])
                    }
                }
                Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> {
                    haste(-4f, 9f, NEGRO)
                    bloco(OBSIDIANA, 3f)
                    ponto(10f, -1f, BRASA[1])
                    ponto(10f, 1f, BRASA[0])
                    ponto(10f, 2f, BRASA[2])
                }
                Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> {
                    haste(-4f, 9f, MADEIRA)
                    selo(NO_DE_RAIZ, 10f)
                }
                // ---- Arcos ----
                Arma.ARCO_DE_CACA -> {
                    arco(arma, r(0xA06A34, 0x7A4C28))
                    ponto(-6f, 1f, Cor.rgb(0xF4F0F4))
                    ponto(-5f, 2f, Cor.rgb(0xF4F0F4))
                    ponto(-6f, 2f, VERMELHO)
                }
                Arma.ARCO_RECURVO -> arco(arma, r(0xB0803E, 0x86582C), bandas = OURO[1])
                Arma.ARCO_CRESCENTE -> {
                    arco(arma, intArrayOf(LUAR[0], LUAR[1]))
                    ponto(0f, 2.6f, OSSO[0])
                }
                Arma.ARCO_DOS_RAIOS -> {
                    arco(arma, intArrayOf(OURO[1], OURO[2]))
                    for (u in listOf(-5f, -3f, 3f, 5f)) ponto(u, curvaDoArco(arma, u) + 1f, OURO[0])
                    ponto(0f, 2.4f, OURO[0])
                }
                Arma.ARCO_DE_OSSO_DE_DRAGAO -> {
                    arco(arma, intArrayOf(OSSO[0], OSSO[1]))
                    ponto(8f, curvaDoArco(arma, 8f) + 1f, RUBRO[0])
                    ponto(7f, curvaDoArco(arma, 7f) + 1f, RUBRO[1])
                }
                Arma.ARCO_ELFICO -> {
                    arco(arma, r(0xFFFFFF, 0xD6D4DE))
                    ponto(3f, curvaDoArco(arma, 3f) + 1f, VERDE_CLARO)
                    ponto(-3f, curvaDoArco(arma, 3f) + 1f, VERDE_CLARO)
                    ponto(0f, 2.6f, OURO[2])
                }
                Arma.ARCO_DE_CHIFRE -> arco(arma, intArrayOf(OSSO[0], OSSO[1]))
                // ---- Bestas ----
                Arma.BESTA_LEVE -> besta(r(0x86582C, 0x3A2210), FERRO, 3f, 6f)
                Arma.BESTA_DE_CACA -> besta(r(0xB0803E, 0x5E3A1C), ACO, 5f, 7f)
                Arma.BESTA_DE_REPETICAO -> {
                    besta(AZUL, LUAR, 4f, 7f)
                    forma(intArrayOf(LUAR[1], AZUL[1]), 1f to -3f, 5f to -3f, 5f to -2f, 1f to -2f)
                    ponto(3f, -3f, OURO[1])
                }
                Arma.BESTA_PESADA_DO_SOL -> besta(intArrayOf(OURO[1], OURO[2]), OURO, 5f, 7f)
                Arma.BESTA_MANDIBULA -> {
                    besta(SANGUE, OSSO, 5f, 7f)
                    for (l in listOf(-1f, 1f)) {
                        ponto(5f, 3f * l, OSSO[0])
                        ponto(3f, 4f * l, OSSO[1])
                    }
                }
                Arma.BESTA_DE_MAO_DO_CORSARIO -> besta(r(0xB0803E, 0x5E3A1C), OURO, 3f, 5f)
                Arma.BESTA_ARPAO -> {
                    besta(r(0x56606C, 0x3A2210), ACO_FRIO, 4f, 6f)
                    fio(7f, 10f, ACO_FRIO[0])
                    ponto(8f, -1f, ACO_FRIO[1])
                    ponto(8f, 1f, ACO_FRIO[1])
                }
                // ---- Adagas ----
                Arma.PUNHAL_E_FACAS -> adaga(intArrayOf(ACO_FRIO[0], FERRO[0]), OURO)
                Arma.ADAGAS_GEMEAS -> adaga(intArrayOf(VIOLETA[0], VIOLETA[2]), OURO)
                Arma.KRIS_LUNARES -> adaga(intArrayOf(LUAR[0], LUAR[2]), OSSO) { if ((it * 6f).toInt() % 4 < 2) 0f else 1f }
                Arma.ADAGAS_DO_SOL -> adaga(intArrayOf(OURO[0], OURO[2]), OURO) { 1.8f * it * it }
                Arma.GARRAS_DE_DRAGAO -> {
                    risco(1f, -2f, 1f, 2f, RUBRO[1])
                    ponto(0f, 0f, RUBRO[2])
                    for (v in listOf(-2f, 0f, 2f)) lamina(2f, 6f, OSSO, curva = { v + 1f * it }, largura = { 1f })
                }
                Arma.PUNHAIS_DE_OBSIDIANA -> {
                    adaga(intArrayOf(OBSIDIANA[0], OBSIDIANA[2]), BRASA)
                    ponto(4f, 0f, BRASA[1])
                    ponto(6f, 0f, BRASA[1])
                }
                Arma.JAMBIYAS_DO_DESERTO -> adaga(intArrayOf(ACO_FRIO[0], FERRO[1]), OURO) { 2.4f * it * it }
                // ---- Cajados ----
                Arma.CAJADO_DE_GALHO_VIVO -> {
                    haste(-7f, 12f, MADEIRA)
                    risco(11f, 0f, 14f, -3f, MADEIRA[0])
                    risco(12f, 0f, 15f, 3f, MADEIRA[1])
                    ponto(15f, -3f, VERDE_CLARO)
                    ponto(14f, -4f, VERDE)
                    ponto(13f, 3f, VERDE)
                    ponto(16f, 3f, VERDE_CLARO)
                    ponto(12f, -2f, VERDE)
                    ponto(13f, 0f, AGUA)
                }
                Arma.CAJADO_DOS_ELEMENTOS -> {
                    haste(-7f, 11f, MADEIRA)
                    selo(ORBE_DOS_ELEMENTOS, 13f)
                }
                Arma.CAJADO_DA_LUA -> {
                    haste(-7f, 11f, AZUL)
                    selo(LUA, 14f)
                }
                Arma.CAJADO_DO_SOL -> {
                    haste(-7f, 11f, BRANCO)
                    selo(SOL_DE_RAIOS, 14f)
                }
                Arma.CAJADO_DO_DRAGAO -> {
                    haste(-7f, 11f, SANGUE)
                    forma(RUBRO, 11f to -1.4f, 14.4f to -1.6f, 15f to 1f, 13.6f to 5f, 11.4f to 5f, 11f to 1f)
                    ponto(12f, 5f, BRASA[1])
                    ponto(13f, 5f, BRASA[0])
                    ponto(14f, 1f, BRASA[1])
                    ponto(15f, -2f, OSSO[0])
                    ponto(16f, -1f, OSSO[0])
                }
                Arma.CAJADO_DE_CORAL -> {
                    haste(-7f, 11f, MARINHO)
                    risco(11f, 0f, 14f, -3f, CORAL[0])
                    risco(11f, 0f, 14f, 3f, CORAL[2])
                    fio(11f, 15f, CORAL[1])
                    ponto(13f, -3f, CORAL[1])
                    ponto(13f, 3f, CORAL[2])
                    ponto(12f, 0f, gema)
                }
                Arma.CAJADO_DE_BRASA -> {
                    haste(-7f, 11f, NEGRO)
                    selo(ANEL_DE_BRASA, 14f)
                }
                // ---- Cetros ----
                Arma.BORDAO_DO_PEREGRINO -> {
                    haste(-3f, 8f, MADEIRA)
                    selo(CAJADINHO, 10f)
                }
                Arma.CETRO_DO_SOL_NASCENTE -> {
                    haste(-3f, 8f, BRANCO)
                    selo(SOL_NASCENTE, 10f)
                }
                Arma.CETRO_DA_PEROLA -> {
                    haste(-3f, 8f, PRATA)
                    risco(9f, -1f, 11f, -4f, OSSO[1])
                    risco(9f, 1f, 11f, 4f, OSSO[1])
                    selo(PEROLA, 10f)
                }
                Arma.CETRO_DA_ESTRELA -> {
                    haste(-3f, 8f, BRANCO)
                    selo(ANEL_DA_ESTRELA, 10f)
                }
                Arma.CETRO_DAS_ASAS -> {
                    haste(-3f, 8f, SANGUE)
                    for (l in listOf(-1f, 1f)) {
                        forma(RUBRO, 9f to l, 11.4f to 4.6f * l, 9f to 4.6f * l)
                        ponto(11.4f, 5f * l, OSSO[0])
                    }
                    ponto(9.6f, 0f, BRASA[1])
                    ponto(10.6f, 0f, OURO[1])
                }
                Arma.LANTERNA_SAGRADA -> {
                    haste(-3f, 8f, BRANCO)
                    selo(LANTERNA, 10f)
                }
                Arma.CETRO_DO_LOTUS -> {
                    haste(-3f, 8f, MADEIRA)
                    selo(LOTUS, 10f)
                }
                // Os livros não apontam para lado nenhum: quem monta o corpo é que põe o livro na mão.
                else -> Unit
            }
        }

        /** A cabeça de um martelo: um bloco atravessado no fim do cabo. */
        private fun bloco(tons: IntArray, meia: Float) = forma(tons, 8.6f to -meia, 11.4f to -meia, 11.4f to meia, 8.6f to meia)

        /** Uma adaga: a lâmina curta e a guarda. */
        private fun adaga(tons: IntArray, guarda: IntArray, curva: (Float) -> Float = { 0f }) {
            lamina(2f, 7f, tons, curva, { if (it > 0.85f) 1f else 2f })
            ponto(-1f, 0f, COURO)
            risco(1f, -1f, 1f, 1f, guarda[1])
        }

        /** Um arco em pé, com a barriga para a frente. A corda vai de ponta a ponta; puxada, quem a desenha é a mão. */
        private fun arco(arma: Arma, tons: IntArray, bandas: Int? = null) {
            fun v(u: Float) = curvaDoArco(arma, u)
            if (corda <= 0.1f) risco(-MEIO_ARCO, v(-MEIO_ARCO), MEIO_ARCO, v(MEIO_ARCO), corDaCorda(arma))
            var u = -MEIO_ARCO
            while (u < MEIO_ARCO) {
                risco(u, v(u), u + 1f, v(u + 1f), tons[if (u >= 0f) 0 else 1])
                u += 1f
            }
            for (k in listOf(-1f, 0f, 1f)) ponto(k, v(k), COURO)
            if (bandas != null) for (k in listOf(-4f, 4f)) ponto(k, v(k), bandas)
        }

        /** Uma besta apontada para a ponta: o cabo, o arco atravessado de [meia] pixels para cada lado e a corda. */
        private fun besta(cabo: IntArray, arco: IntArray, meia: Float, frente: Float) {
            lamina(-3f, frente, cabo, largura = { 2f })
            for (l in listOf(-1f, 1f)) {
                risco(frente, 0f, frente - 1f, meia * 0.6f * l, arco[1])
                risco(frente - 1f, meia * 0.6f * l, frente - 3f, meia * l, arco[if (l < 0f) 0 else 2])
                risco(frente - 3f, meia * l, if (corda > 0.1f) 0f else frente - 3f, 0f, CORDA)
            }
            ponto(frente, 0f, arco[0])
            if (corda > 0.1f) fio(0f, frente + 1f, ACO_FRIO[0])
            ponto(1f, 0f, gema)
        }
    }

    // ---- Os selos ------------------------------------------------------------------------------------

    private fun selo(desenho: String, vararg cores: Pair<Char, Int>): Sprite = Sprite.de(desenho.trimIndent(), cores.associate { it.first to Cor.rgb(it.second) })

    private val SOL_DE_RAIOS by lazy {
        selo(
            """
            o..o..o
            .o.o.o.
            ..bab..
            oobgboo
            ..bbd..
            .o.o.o.
            o..o..o
            """,
            'a' to 0xFFFBE0, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'g' to 0xFFF4B8, 'o' to 0xE0B040,
        )
    }
    private val DISCO_DO_SOL by lazy {
        selo(
            """
            o..o..o
            .baab..
            .abbbdo
            oabrbd.
            .bbbdd.
            .obdd.o
            o..o...
            """,
            'a' to 0xFFF4B8, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'r' to 0xD8304C, 'o' to 0xE0B040,
        )
    }
    private val MACA by lazy {
        selo(
            """
            .a.b.
            aabcb
            .abc.
            abbcc
            .b.c.
            """,
            'a' to 0xF2F6FA, 'b' to 0xA6B0BC, 'c' to 0x56606C,
        )
    }
    private val NO_DE_RAIZ by lazy {
        selo(
            """
            .v.g.
            .abb.
            abcbb
            bbacd
            .bdd.
            """,
            'a' to 0xD0A462, 'b' to 0xB0803E, 'c' to 0x5E3A1C, 'd' to 0x86582C, 'v' to 0x4C8C2C, 'g' to 0x78B44A,
        )
    }
    private val ORBE_DOS_ELEMENTOS by lazy {
        selo(
            """
            .o..w..
            ..oao.w
            r.abco.
            rroccor
            ..ocbo.
            ...oo..
            """,
            'a' to 0xFFFFFF, 'b' to 0xA8ECFF, 'c' to 0x38A0DC, 'o' to 0xF0CC5A, 'r' to 0xE05A48, 'w' to 0xD8F4FF,
        )
    }
    private val LUA by lazy {
        selo(
            """
            ..aab.
            .ab...
            ab..o.
            ab.ogo
            .bb.o.
            ..bbb.
            """,
            'a' to 0xEEF4FE, 'b' to 0xB2C0DC, 'o' to 0xF0CC5A, 'g' to 0xFFF4B8,
        )
    }
    private val ANEL_DE_BRASA by lazy {
        selo(
            """
            .a.a.
            aabbb
            .bgbc
            abofb
            .bbcc
            .c.c.
            """,
            'a' to 0x847AAC, 'b' to 0x5A4E7A, 'c' to 0x3C3354, 'g' to 0xFFEE9E, 'o' to 0xFFAE3E, 'f' to 0xDA5E18,
        )
    }
    private val CAJADINHO by lazy {
        selo(
            """
            .aab.
            a...b
            .o..b
            ...bc
            a.bc.
            """,
            'a' to 0xF2F6FA, 'b' to 0xA6B0BC, 'c' to 0x6E7884, 'o' to 0xF0CC5A,
        )
    }
    private val SOL_NASCENTE by lazy {
        selo(
            """
            .o.o.o.
            ..bab..
            obawdbo
            ..bdd..
            .o.o.o.
            """,
            'a' to 0xFFF4B8, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'w' to 0xA8ECFF, 'o' to 0xE0B040,
        )
    }
    private val PEROLA by lazy {
        selo(
            """
            .aab.
            aabbc
            abbbc
            .bcc.
            """,
            'a' to 0xFFFFFF, 'b' to 0xE4DEF0, 'c' to 0xA8A6C4,
        )
    }
    private val ANEL_DA_ESTRELA by lazy {
        selo(
            """
            ..aab..
            .a.o.b.
            a..o..b
            aoorood
            b..o..d
            .b.o.d.
            ..bdd..
            """,
            'a' to 0xFFF4B8, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'r' to 0xD8304C, 'o' to 0xE8BC4C,
        )
    }
    private val LANTERNA by lazy {
        selo(
            """
            w..o..w
            .wbabw.
            ..awb..
            ..aab..
            ..bbd..
            """,
            'a' to 0xFFF8D0, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'w' to 0xFFFFFF, 'o' to 0xC8922A,
        )
    }
    private val LOTUS by lazy {
        selo(
            """
            ...w...
            w.www.p
            pwwowpp
            .pwopp.
            ..vvv..
            """,
            'w' to 0xFFFFFF, 'p' to 0xFFC4A2, 'o' to 0xF0CC5A, 'v' to 0x4C8C2C,
        )
    }

    // ---- Os escudos ----------------------------------------------------------------------------------

    private val BROQUEL by lazy {
        selo(
            """
            ..oood..
            .ovvvvd.
            ovgvvudd
            ovvoduud
            ovvdduud
            ovvuuudd
            .duuudd.
            ..dddd..
            """,
            'o' to 0xE0B040, 'd' to 0x9A6A1C, 'v' to 0x5C9C4A, 'g' to 0x8CC870, 'u' to 0x3A6E34,
        )
    }
    private val PIPA by lazy {
        selo(
            """
            .ooooood
            oacbbbud
            oabbbbud
            oabobbud
            oaooobud
            oabobbud
            oabbbuud
            .oabbud.
            .oabbud.
            ..oaud..
            ...od...
            """,
            'o' to 0xF0CC5A, 'd' to 0x9A6A1C, 'a' to 0x9CC0F4, 'c' to 0xC8DCFA, 'b' to 0x5C86D6, 'u' to 0x34549C,
        )
    }
    private val PAVES by lazy {
        selo(
            """
            ppppppps
            pabbbbus
            pabbbbus
            pabllbus
            pablbbus
            pablbbus
            pabllbus
            pabbbbus
            pabbbbus
            pabbbuus
            psssssss
            """,
            'p' to 0xD0DAEC, 's' to 0x7686A6, 'a' to 0x5670BA, 'b' to 0x384E92, 'u' to 0x24326A, 'l' to 0xFFFAE2,
        )
    }
    private val ESCUDO_DO_SOL by lazy {
        selo(
            """
            o..oo..o.
            .oaabbo..
            oaabbbdo.
            .abrrbdoo
            oabrrbd..
            obbbbddo.
            .obbddo..
            o..oo..o.
            """,
            'a' to 0xFFF4B8, 'b' to 0xF0CC5A, 'd' to 0xC8922A, 'r' to 0xD8304C, 'o' to 0xE0B040,
        )
    }
    private val ESCAMAS by lazy {
        selo(
            """
            w......w
            wabbbcxw
            aabcbccx
            abcbcbcx
            aacgfcbx
            abcfgccx
            .abfcbx.
            .abcbcx.
            ..abcx..
            ...cx...
            """,
            'w' to 0xF0E8D0, 'a' to 0xD06A50, 'b' to 0xB84E38, 'c' to 0x88302C, 'x' to 0x5A1C22, 'g' to 0xFFC860, 'f' to 0xF08A30,
        )
    }
    private val ESCUDO_DE_OBSIDIANA by lazy {
        selo(
            """
            .aabbbc.
            aabbbccx
            abbfbccx
            abbgfccx
            abfgbccx
            abbgfccx
            abbfbccx
            .abbccx.
            ..abcx..
            """,
            'a' to 0x847AAC, 'b' to 0x5A4E7A, 'c' to 0x3C3354, 'x' to 0x251E38, 'g' to 0xFFC860, 'f' to 0xE8701C,
        )
    }
    private val CASCA by lazy {
        selo(
            """
            ..aabb..
            .abbccd.
            abbbbccd
            abcvgccd
            abbgvbcd
            abcbbccd
            abbccbdd
            .abbcdd.
            ..bcdd..
            """,
            'a' to 0xD0A462, 'b' to 0xB0803E, 'c' to 0x86582C, 'd' to 0x5E3A1C, 'v' to 0x4C8C2C, 'g' to 0x78B44A,
        )
    }

    // ---- Os livros -----------------------------------------------------------------------------------

    private val FIVELAS by lazy {
        selo(
            """
            aabbbbw
            abbbbcw
            doogodw
            abobbcw
            doogodw
            abbbbcw
            bccccce
            """,
            'a' to 0xD8A468, 'b' to 0xBC844C, 'c' to 0x7E5430, 'd' to 0x8A5A16, 'o' to 0xC8922A, 'g' to 0xF0CC5A, 'w' to 0xEEF0FA, 'e' to 0xB8BCD0,
        )
    }
    private val OLHO by lazy {
        selo(
            """
            aabbbbw
            abbbbcw
            abeeebw
            beepeew
            abeeebw
            abbbbcw
            bcccccd
            """,
            'a' to 0xB078D2, 'b' to 0x8446AA, 'c' to 0x5C2C7E, 'e' to 0xF0CC5A, 'p' to 0x1E0E2C, 'w' to 0xEEF0FA, 'd' to 0xB8BCD0,
        )
    }
    private val ACORRENTADO by lazy {
        selo(
            """
            pppppsw
            pabbbsw
            pablbsw
            pallbsw
            pablbsw
            pabbbsw
            ssssssd
            """,
            'p' to 0xB2C0DC, 's' to 0x7686A6, 'a' to 0x5670BA, 'b' to 0x384E92, 'l' to 0xFFFAE2, 'w' to 0xEEF0FA, 'd' to 0xB8BCD0,
        )
    }
    private val ECLIPSE by lazy {
        selo(
            """
            odddddw
            dkkkkdw
            dkoodkw
            dkokodw
            dkoodkw
            dkkkkdw
            oddddde
            """,
            'o' to 0xF0CC5A, 'd' to 0xB07A20, 'k' to 0x2C2630, 'w' to 0xEEF0FA, 'e' to 0xB8BCD0,
        )
    }
    private val LIVRO_DE_ESCAMAS by lazy {
        selo(
            """
            waabbww
            abcbcbw
            bcoobcw
            abogbbw
            bcbbccw
            abcbcbw
            wccccwe
            """,
            'w' to 0xF0E8D0, 'a' to 0xD06A50, 'b' to 0xB84E38, 'c' to 0x88302C, 'o' to 0xC8922A, 'g' to 0xFFC860, 'e' to 0xB8BCD0,
        )
    }
    private val CORVO by lazy {
        selo(
            """
            aabbbbw
            abbbbcw
            abeebcw
            abeobcw
            abbbbcw
            abbbccw
            kccccce
            """,
            'a' to 0x7A7080, 'b' to 0x463E48, 'c' to 0x302A32, 'k' to 0x1E1A20, 'e' to 0xF0E8D0, 'o' to 0xF0CC5A, 'w' to 0xEEF0FA,
        )
    }
    private val RAIZES by lazy {
        selo(
            """
            abbvbbw
            abvgbcw
            bbbvobw
            vgbbbcw
            bvbbvcw
            abbbgvw
            bccccce
            """,
            'a' to 0xB0803E, 'b' to 0x86582C, 'c' to 0x5E3A1C, 'v' to 0x4C8C2C, 'g' to 0x78B44A, 'o' to 0xF0CC5A, 'w' to 0xEEF0FA, 'e' to 0xB8BCD0,
        )
    }
}
