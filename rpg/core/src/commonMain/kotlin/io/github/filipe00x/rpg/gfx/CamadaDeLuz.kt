package io.github.filipe00x.rpg.gfx

import kotlin.math.ceil
import kotlin.math.floor

/**
 * A luz de um quadro. O mundo é desenhado em pixels grandes e nítidos; a luz, numa grade ainda mais grossa ([CELULA]
 * pixels do mundo por ponto), que a tela amplia macia por cima dele: primeiro [vezes], que multiplica as cores (a hora
 * do dia, as sombras, o escuro da caverna), e depois [mais], que soma (o clarão do fogo, das lanternas e das magias).
 *
 * A grade é presa ao mapa, e não à tela: quando a câmera anda, a luz anda com o chão, sem tremer. O ponto (0, 0) dela
 * começa em ([x0], [y0]), em pixels do mapa, até uma célula antes do canto da tela.
 */
class CamadaDeLuz(larguraDoMundo: Int, alturaDoMundo: Int) {
    val largura = larguraDoMundo / CELULA + 2
    val altura = alturaDoMundo / CELULA + 2
    val vezes = Imagem(largura, altura)
    val mais = Imagem(largura, altura)

    /** O canto da tela, em pixels do mapa. */
    var cameraX = 0
        private set
    var cameraY = 0
        private set
    val x0: Int get() = cameraX.floorDiv(CELULA) * CELULA
    val y0: Int get() = cameraY.floorDiv(CELULA) * CELULA

    // As contas são feitas em números quebrados. Primeiro a cor da luz que cai em cada ponto (1: as cores como são)…
    private val n = largura * altura
    private val vr = FloatArray(n)
    private val vg = FloatArray(n)
    private val vb = FloatArray(n)

    // … depois o véu (o escuro da caverna, a névoa), que cobre as cores com a cor dele…
    private val veu = FloatArray(n)
    private var veuInicial = 0f

    /** O quanto o quadro começa escuro (0 a 1): de dia, uma chama quase não muda as cores; de noite, ela manda. */
    private var escuroInicial = 0f
    private var veuR = 0f
    private var veuG = 0f
    private var veuB = 0f

    // … e o clarão, que soma.
    private val sr = FloatArray(n)
    private val sg = FloatArray(n)
    private val sb = FloatArray(n)

    // O que é desenhado brilhando (veja [Pincel.brilhando]): a cor de cada ponto, que no fim se espalha em volta dele.
    private val er = FloatArray(n)
    private val eg = FloatArray(n)
    private val eb = FloatArray(n)
    private val rascunho = FloatArray(n)

    /** O quanto (0 a 1) o que brilha também acende o que está em volta: com o mundo escuro das ults, a luz do golpe clareia o chão. */
    private var acende = 0f

    /** Os discos que não recebem luz dos outros (x, y e raio de cada um, em pixels do mapa, e 1 se o disco tem luz própria). */
    private val tapados = ArrayList<Float>()

    // O retângulo da grade onde algo brilhou: só ele, com uma folga em volta, precisa ser espalhado.
    private var brilhoK0 = largura
    private var brilhoK1 = -1
    private var brilhoJ0 = altura
    private var brilhoJ1 = -1

    // O que só depende do lugar na tela, e por isso é calculado uma vez: a queda da vinheta e a do sol.
    private val daVinheta = FloatArray(n)
    private val doSol = FloatArray(n)
    private var vistaDaVinheta = 0
    private var vistaDoSol = 0

    /**
     * Começa um quadro, com o canto da tela em ([x], [y]), em pixels do mapa: a cor do [ambiente] em todo lugar (branco,
     * a luz do dia) e, por cima de tudo, um [veu] (0 a 1) da [corDoVeu], que as luzes abrem.
     */
    fun comecar(x: Int, y: Int, ambiente: Int = BRANCO, veu: Float = 0f, corDoVeu: Int = PRETO) {
        cameraX = x
        cameraY = y
        vr.fill(Cor.vermelho(ambiente) / 255f)
        vg.fill(Cor.verde(ambiente) / 255f)
        vb.fill(Cor.azul(ambiente) / 255f)
        sr.fill(0f)
        sg.fill(0f)
        sb.fill(0f)
        veuInicial = veu.coerceIn(0f, 1f)
        escuroInicial = maxOf(veuInicial, 1f - 0.3f * vr[0] - 0.5f * vg[0] - 0.2f * vb[0])
        this.veu.fill(veuInicial)
        veuR = Cor.vermelho(corDoVeu) / 255f
        veuG = Cor.verde(corDoVeu) / 255f
        veuB = Cor.azul(corDoVeu) / 255f
        acende = 0f
        tapados.clear()
        if (brilhoK1 >= 0) {
            er.fill(0f)
            eg.fill(0f)
            eb.fill(0f)
            brilhoK0 = largura
            brilhoK1 = -1
            brilhoJ0 = altura
            brilhoJ1 = -1
        }
    }

    /** O pixel ([x], [y]) da tela solta luz: ela se espalha em volta dele quando o quadro fecha. */
    fun irradiar(x: Int, y: Int, cor: Int, forca: Float) {
        val k = (x + cameraX - x0) / CELULA
        val j = (y + cameraY - y0) / CELULA
        if (k < 0 || j < 0 || k >= largura || j >= altura) return
        val i = j * largura + k
        val f = forca / (255f * CELULA * CELULA)
        er[i] += (cor ushr 16 and 0xFF) * f
        eg[i] += (cor ushr 8 and 0xFF) * f
        eb[i] += (cor and 0xFF) * f
        if (k < brilhoK0) brilhoK0 = k
        if (k > brilhoK1) brilhoK1 = k
        if (j < brilhoJ0) brilhoJ0 = j
        if (j > brilhoJ1) brilhoJ1 = j
    }

    /** Espalha o que brilha: um halo estreito, mais forte, e outro largo e fraco. */
    private fun espalhar() {
        val folga = 2 * (ESTREITO + LARGO)
        val k0 = maxOf(0, brilhoK0 - folga)
        val k1 = minOf(largura - 1, brilhoK1 + folga)
        val j0 = maxOf(0, brilhoJ0 - folga)
        val j1 = minOf(altura - 1, brilhoJ1 + folga)
        espalhar(ESTREITO, 0.55f, k0, k1, j0, j1)
        espalhar(LARGO, 0.75f, k0, k1, j0, j1)
    }

    private fun espalhar(raio: Int, forca: Float, k0: Int, k1: Int, j0: Int, j1: Int) {
        val canto = j0 * largura + k0
        for (canal in arrayOf(er, eg, eb)) repeat(2) {
            media(canal, rascunho, raio, canto, passo = 1, linha = k1 - k0 + 1, entre = largura, linhas = j1 - j0 + 1)
            media(rascunho, canal, raio, canto, passo = largura, linha = j1 - j0 + 1, entre = 1, linhas = k1 - k0 + 1)
        }
        val soma = 1f - 0.6f * acende
        for (j in j0..j1) for (i in j * largura + k0..j * largura + k1) {
            val m = maxOf(er[i], eg[i], eb[i])
            if (m < 0.002f) continue
            // Onde brilha muito, a soma satura: a cor não pode virar toda branca.
            val k = forca * soma / (m + 0.6f)
            sr[i] += er[i] * k
            sg[i] += eg[i] * k
            sb[i] += eb[i] * k
            veu[i] *= 1f - minOf(0.85f, m * 1.5f)
            if (acende > 0f) {
                // A luz colorida tinge: a grama perto do fogo fica cor de brasa, e não verde-limão.
                val q = minOf(1f, m * 1.6f) * acende
                vr[i] += (1f - TINGE * (1f - er[i] / m) - vr[i]).coerceAtLeast(0f) * q
                vg[i] += (1f - TINGE * (1f - eg[i] / m) - vg[i]).coerceAtLeast(0f) * q
                vb[i] += (1f - TINGE * (1f - eb[i] / m) - vb[i]).coerceAtLeast(0f) * q
            }
        }
    }

    /**
     * A média de 2·[raio] + 1 pontos em volta de cada um, ao longo das linhas (ou das colunas) de um retângulo da grade,
     * a partir do [canto] dele: os pontos de uma linha ficam a [passo] uns dos outros, e as linhas, a [entre].
     */
    private fun media(de: FloatArray, para: FloatArray, raio: Int, canto: Int, passo: Int, linha: Int, entre: Int, linhas: Int) {
        val peso = 1f / (2 * raio + 1)
        for (l in 0 until linhas) {
            val base = canto + l * entre
            var soma = 0f
            for (k in 0..minOf(raio, linha - 1)) soma += de[base + k * passo]
            for (k in 0 until linha) {
                para[base + k * passo] = soma * peso
                if (k + raio + 1 < linha) soma += de[base + (k + raio + 1) * passo]
                if (k - raio >= 0) soma -= de[base + (k - raio) * passo]
            }
        }
    }

    /** Passa por todos os pontos: o índice e o meio de cada um, em pixels do mapa. */
    private inline fun cada(fazer: (i: Int, x: Int, y: Int) -> Unit) {
        val ox = x0 + CELULA / 2
        val oy = y0 + CELULA / 2
        var i = 0
        for (j in 0 until altura) for (k in 0 until largura) fazer(i++, ox + k * CELULA, oy + j * CELULA)
    }

    /** Escurece cada ponto: [quanto] (0 a 1) recebe o meio dele, em pixels do mapa, e a [cor] é a da sombra cheia. */
    fun escurecer(cor: Int, quanto: (x: Int, y: Int) -> Float) {
        val r = 1f - Cor.vermelho(cor) / 255f
        val g = 1f - Cor.verde(cor) / 255f
        val b = 1f - Cor.azul(cor) / 255f
        cada { i, x, y ->
            val f = quanto(x, y)
            if (f > 0f) {
                vr[i] *= 1f - f * r
                vg[i] *= 1f - f * g
                vb[i] *= 1f - f * b
            }
        }
    }

    /**
     * O mundo inteiro escurece para a [cor], o tanto que [quanto] (0 a 1) disser: a hora de uma ult. Daí em diante as luzes
     * mandam nas cores, como de noite, e o que brilha acende o que está em volta tingindo mais do que somando: o desenho do
     * golpe não estoura para o branco.
     */
    fun anoitecer(cor: Int, quanto: Float) {
        if (quanto <= 0f) return
        escurecer(cor) { _, _ -> quanto }
        escuroInicial = maxOf(escuroInicial, quanto)
        acende = maxOf(acende, quanto)
    }

    /** Abre o véu de cada ponto: [quanto] (0 a 1) é a parte dele que some. */
    fun abrir(quanto: (x: Int, y: Int) -> Float) = cada { i, x, y ->
        val f = quanto(x, y)
        if (f > 0f) veu[i] *= 1f - minOf(1f, f)
    }

    /** Engrossa o véu de cada ponto: [quanto] (0 a 1) é o que se soma a ele. As luzes que vierem depois também o abrem. */
    fun engrossar(quanto: (x: Int, y: Int) -> Float) = cada { i, x, y ->
        val f = quanto(x, y)
        if (f > 0f) veu[i] = minOf(1f, veu[i] + f)
    }

    /** Soma a [cor] em cada ponto, com a força (0 a 1) que [quanto] der para o meio dele, em pixels do mapa. */
    fun clarear(cor: Int, quanto: (x: Int, y: Int) -> Float) {
        val r = Cor.vermelho(cor) / 255f
        val g = Cor.verde(cor) / 255f
        val b = Cor.azul(cor) / 255f
        cada { i, x, y ->
            val f = quanto(x, y)
            if (f > 0f) {
                sr[i] += f * r
                sg[i] += f * g
                sb[i] += f * b
            }
        }
    }

    /** Os pontos que uma elipse alcança, e em cada um 1 menos o quadrado da distância: 1 no meio, 0 na beira. */
    private inline fun noCirculo(x: Float, y: Float, rx: Float, ry: Float, fazer: (i: Int, f: Float) -> Unit) {
        if (rx <= 0f || ry <= 0f) return
        val cx = (x - x0) / CELULA - 0.5f
        val cy = (y - y0) / CELULA - 0.5f
        val ax = maxOf(0.75f, rx / CELULA)
        val ay = maxOf(0.75f, ry / CELULA)
        for (j in maxOf(0, ceil(cy - ay).toInt())..minOf(altura - 1, floor(cy + ay).toInt())) {
            val dy = (j - cy) / ay
            for (k in maxOf(0, ceil(cx - ax).toInt())..minOf(largura - 1, floor(cx + ax).toInt())) {
                val dx = (k - cx) / ax
                val f = 1f - dx * dx - dy * dy
                if (f > 0f) fazer(j * largura + k, f)
            }
        }
    }

    /**
     * Uma fonte de luz em ([x], [y]): abre o véu e desfaz as sombras em volta dela, esquenta as cores com a [cor] e soma
     * um [clarao]. Com o dia claro, só o clarão aparece. [forca]: 1 abre o véu inteiro no meio.
     */
    fun luz(x: Float, y: Float, raio: Float, cor: Int, forca: Float = 1f, clarao: Float = 0.2f) {
        val r = Cor.vermelho(cor) / 255f
        val g = Cor.verde(cor) / 255f
        val b = Cor.azul(cor) / 255f
        val maior = maxOf(r, g, b, 0.01f)
        val quente = 0.62f * forca * (0.2f + 0.8f * escuroInicial)
        val claro = forca * clarao * (1f - 0.55f * acende)
        noCirculo(x, y, raio, raio * ACHATADO) { i, f ->
            val k = suave(minOf(1f, f * 1.25f)) * forca
            veu[i] = maxOf(0f, veu[i] - veuInicial * k)
            // Onde a luz chega, a cor dela puxa as cores para si.
            val q = k * quente
            vr[i] = (vr[i] + (1f - vr[i]).coerceAtLeast(0f) * k) * (1f - q * (1f - r / maior))
            vg[i] = (vg[i] + (1f - vg[i]).coerceAtLeast(0f) * k) * (1f - q * (1f - g / maior))
            vb[i] = (vb[i] + (1f - vb[i]).coerceAtLeast(0f) * k) * (1f - q * (1f - b / maior))
            val c = f * f * claro
            sr[i] += c * r
            sg[i] += c * g
            sb[i] += c * b
        }
    }

    /** Só um clarão da [cor], de raios [rx] e [ry]: o rastro de uma magia, a faísca de um golpe. */
    fun brilho(x: Float, y: Float, rx: Float, ry: Float, cor: Int, forca: Float) {
        if (forca <= 0f) return
        val r = Cor.vermelho(cor) / 255f * forca
        val g = Cor.verde(cor) / 255f * forca
        val b = Cor.azul(cor) / 255f * forca
        noCirculo(x, y, rx, ry) { i, f ->
            val c = f * f
            sr[i] += c * r
            sg[i] += c * g
            sb[i] += c * b
            // O que brilha também aparece no escuro.
            veu[i] *= 1f - minOf(1f, c * forca)
        }
    }

    /**
     * O disco de [raio] px em ([x], [y]) não recebe o clarão de ninguém: o que é preto continua preto. [aceso]: ele tem luz
     * própria, e aparece com as cores do desenho mesmo com o mundo escuro.
     */
    fun tapar(x: Float, y: Float, raio: Float, aceso: Boolean = false) {
        tapados += x
        tapados += y
        tapados += raio
        tapados += if (aceso) 1f else 0f
    }

    /** Uma sombra macia no chão, puxando de leve para o azul. */
    fun sombra(x: Float, y: Float, rx: Float, ry: Float, forca: Float) = noCirculo(x, y, rx, ry) { i, f ->
        val k = suave(f) * forca
        vr[i] *= 1f - k
        vg[i] *= 1f - k * 0.95f
        vb[i] *= 1f - k * 0.8f
    }

    /** Escurece os cantos da vista, de leve, para o olho ficar no meio dela. */
    fun vinheta(larguraDaVista: Int, alturaDaVista: Int, forca: Float) {
        val vista = larguraDaVista * 10_000 + alturaDaVista
        if (vista != vistaDaVinheta) {
            vistaDaVinheta = vista
            val mx = larguraDaVista / 2f
            val my = alturaDaVista / 2f
            cada { i, x, y ->
                val dx = (x - x0 - mx) / mx
                val dy = (y - y0 - my) / my
                daVinheta[i] = ((dx * dx * 0.55f + dy * dy * 0.6f - 0.3f) * 1.2f).coerceIn(0f, 1f)
            }
        }
        for (i in 0 until n) {
            val f = 1f - daVinheta[i] * forca
            vr[i] *= f
            vg[i] *= f
            vb[i] *= f
        }
    }

    /** O sol baixo, que entra pelo canto de cima, à esquerda, e se apaga até o outro canto da vista. */
    fun sol(larguraDaVista: Int, alturaDaVista: Int, cor: Int, forca: Float) {
        val vista = larguraDaVista * 10_000 + alturaDaVista
        if (vista != vistaDoSol) {
            vistaDoSol = vista
            cada { i, x, y ->
                val d = 1f - (x - x0) * 0.7f / larguraDaVista - (y - y0) * 0.9f / alturaDaVista
                doSol[i] = if (d <= 0f) 0f else d * d
            }
        }
        val r = Cor.vermelho(cor) / 255f * forca
        val g = Cor.verde(cor) / 255f * forca
        val b = Cor.azul(cor) / 255f * forca
        for (i in 0 until n) {
            val f = doSol[i]
            sr[i] += f * r
            sg[i] += f * g
            sb[i] += f * b
        }
    }

    /** Fecha o quadro: passa as contas para as duas imagens. */
    fun fechar() {
        if (brilhoK1 >= 0) espalhar()
        for (t in 0 until tapados.size step 4) {
            val aceso = tapados[t + 3]
            noCirculo(tapados[t], tapados[t + 1], tapados[t + 2], tapados[t + 2]) { i, f ->
                val k = minOf(1f, f * 5f)
                val sobra = 1f - 0.92f * k
                sr[i] *= sobra
                sg[i] *= sobra
                sb[i] *= sobra
                val q = k * aceso
                veu[i] *= 1f - q
                vr[i] += (1f - vr[i]) * q
                vg[i] += (1f - vg[i]) * q
                vb[i] += (1f - vb[i]) * q
            }
        }
        for (i in 0 until n) {
            val v = veu[i]
            val a = 1f - v
            vezes.pixels[i] = OPACO or (canal(vr[i] * a) shl 16) or (canal(vg[i] * a) shl 8) or canal(vb[i] * a)
            // Muitas luzes juntas clareiam cada vez menos: o fogo fica cor de fogo, sem estourar para o branco.
            val k = 1f / (1f + JOELHO * maxOf(sr[i], sg[i], sb[i]))
            mais.pixels[i] = OPACO or (canal(sr[i] * k + veuR * v) shl 16) or (canal(sg[i] * k + veuG * v) shl 8) or canal(sb[i] * k + veuB * v)
        }
    }

    private fun canal(v: Float): Int {
        val c = (v * 255f + 0.5f).toInt()
        return if (c < 0) 0 else if (c > 255) 255 else c
    }

    private fun suave(k: Float): Float = k * k * (3f - 2f * k)

    /**
     * A cor [c] de um ponto do mundo já iluminada, como a tela a mostra: ([x], [y]) é o lugar dele, em pixels do mundo a
     * partir do canto da tela (com quebrados, para os prints ampliados saírem macios como no aparelho).
     */
    fun iluminar(c: Int, x: Float, y: Float): Int {
        val fx = ((x + cameraX - x0) / CELULA - 0.5f).coerceIn(0f, largura - 1.001f)
        val fy = ((y + cameraY - y0) / CELULA - 0.5f).coerceIn(0f, altura - 1.001f)
        val i = fx.toInt()
        val j = fy.toInt()
        // Os pesos em 256 avos: as contas ficam em números inteiros.
        val u = ((fx - i) * 256f).toInt()
        val v = ((fy - j) * 256f).toInt()
        val a = j * largura + i
        val p11 = u * v ushr 8
        val p10 = u - p11
        val p01 = v - p11
        val p00 = 256 - u - p01
        val m = vezes.pixels
        val s = mais.pixels
        var saida = OPACO
        var desloca = 16
        while (desloca >= 0) {
            val vz = (m[a] ushr desloca and 0xFF) * p00 + (m[a + 1] ushr desloca and 0xFF) * p10 +
                (m[a + largura] ushr desloca and 0xFF) * p01 + (m[a + largura + 1] ushr desloca and 0xFF) * p11
            val ms = (s[a] ushr desloca and 0xFF) * p00 + (s[a + 1] ushr desloca and 0xFF) * p10 +
                (s[a + largura] ushr desloca and 0xFF) * p01 + (s[a + largura + 1] ushr desloca and 0xFF) * p11
            val k = ((c ushr desloca and 0xFF) * vz / 255 + ms + 128) ushr 8
            saida = saida or ((if (k > 255) 255 else k) shl desloca)
            desloca -= 8
        }
        return saida
    }

    companion object {
        /** Quantos pixels do mundo cabem no lado de um ponto da grade. */
        const val CELULA = 2

        /** O chão é visto de cima e de lado: a luz que cai nele fica um pouco achatada. */
        const val ACHATADO = 0.86f

        /** Os raios dos dois halos do que brilha, em pontos da grade. */
        private const val ESTREITO = 1
        private const val LARGO = 4

        /** O quanto a cor do que brilha manda no chão que ele acende. */
        private const val TINGE = 0.62f

        /** O quanto a soma das luzes se comprime. */
        private const val JOELHO = 0.95f
        private const val OPACO = 0xFF shl 24
        private const val BRANCO = -1
        private const val PRETO = OPACO
    }
}
