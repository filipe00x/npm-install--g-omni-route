package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Uma pose do corpo da luta. As distâncias são em pixels do desenho grande (44×48), sempre "para a frente" (para onde o
 * herói olha) e "para baixo"; os ângulos, em graus.
 */
data class PoseDaLuta(
    /** A mão da arma, a partir do ombro. */
    val maoX: Float = 11f,
    val maoY: Float = 6f,
    /** A arma: 0 em pé, 90 apontada para a frente, 180 para baixo, −60 para trás, por cima do ombro. */
    val arma: Float = 0f,
    /** A outra mão (o escudo, a segunda adaga, o arco), a partir do outro ombro, e o ângulo do que ela segura. */
    val outraX: Float = 6f,
    val outraY: Float = 8f,
    val outra: Float = 0f,
    /** Quanto o tronco vai para a frente (negativo: para trás). */
    val inclina: Float = 0f,
    /** Quanto o quadril desce: os joelhos dobram. */
    val desce: Float = 0f,
    /** Os pés, para a frente do lugar de sempre, e quanto cada um sai do chão. [peF] é a perna da frente. */
    val peF: Float = 0f,
    val peT: Float = 0f,
    val sobeF: Float = 0f,
    val sobeT: Float = 0f,
    /** Quanto a capa voa para trás (0 caída) e a fase da ondulação dela. */
    val capa: Float = 0f,
    val onda: Float = 0f,
    /** A cabeça, para a frente do lugar dela. */
    val cabeca: Float = 0f,
    /** A corda do arco e da besta: 0 solta, 1 toda puxada. O livro: 0 fechado, 1 aberto. */
    val corda: Float = 0f,
    val aberto: Float = 0f,
    /** O corpo inteiro girado para a frente (o rolamento, a queda) e esticado (negativo: achatado). */
    val gira: Float = 0f,
    val estica: Float = 0f,
    /** Quanto ele virou em volta de si mesmo, como um pião: 180 é de costas para o alvo, 360 a volta inteira. */
    val volta: Float = 0f,
    /** O corpo no ar e para a frente do lugar dele, em pixels da luta: quem desenha é que soma. */
    val pulo: Float = 0f,
    val avanca: Float = 0f,
    /** A mão está vazia: a arma foi arremessada. */
    val semArma: Boolean = false,
    /** A outra mão larga a haste (nas armas de duas mãos) e vai para onde [outraX] e [outraY] dizem. */
    val livre: Boolean = false,
) {
    /** Esta pose com as pernas de [outra]: ele golpeia, bebe ou atira andando. */
    fun comPernasDe(outra: PoseDaLuta) = copy(peF = outra.peF, peT = outra.peT, sobeF = outra.sobeF, sobeT = outra.sobeT, desce = max(desce * 0.5f, outra.desce))

    /** A mesma pose sem voltas inteiras: dali, o corpo volta para a guarda sem desenrolar. */
    fun semVoltas() = if (volta == 0f && gira == 0f) this else copy(volta = resto(volta), gira = resto(gira))

    private fun resto(graus: Float): Float = (graus % 360f).let { if (it > 180f) it - 360f else if (it < -180f) it + 360f else it }

    /** A mesma pose com os braços e a arma apontados [graus] para cima (negativo: para baixo). */
    fun apontada(graus: Float): PoseDaLuta {
        if (graus == 0f) return this
        val c = cos(graus * GRAU)
        val s = sin(graus * GRAU)
        return copy(
            maoX = maoX * c + maoY * s, maoY = maoY * c - maoX * s, arma = arma - graus,
            outraX = outraX * c + outraY * s, outraY = outraY * c - outraX * s, outra = outra - graus,
            inclina = inclina - graus * 0.12f,
        )
    }

    /** O meio do caminho entre esta pose e a [outra]: [k] = 0 é esta, 1 é a outra. */
    fun ate(b: PoseDaLuta, k: Float): PoseDaLuta {
        if (k <= 0f) return this
        if (k >= 1f) return b
        fun m(x: Float, y: Float) = x + (y - x) * k
        return PoseDaLuta(
            m(maoX, b.maoX), m(maoY, b.maoY), m(arma, b.arma), m(outraX, b.outraX), m(outraY, b.outraY), m(outra, b.outra),
            m(inclina, b.inclina), m(desce, b.desce), m(peF, b.peF), m(peT, b.peT), m(sobeF, b.sobeF), m(sobeT, b.sobeT),
            m(capa, b.capa), m(onda, b.onda), m(cabeca, b.cabeca), m(corda, b.corda), m(aberto, b.aberto),
            m(gira, b.gira), m(estica, b.estica), m(volta, b.volta), m(pulo, b.pulo), m(avanca, b.avanca), if (k < 0.5f) semArma else b.semArma, if (k < 0.5f) livre else b.livre,
        )
    }

    /** A pose arredondada: poses quase iguais usam o mesmo desenho guardado. */
    fun arredondada(): PoseDaLuta {
        fun a(x: Float, passo: Float) = (x / passo).roundToInt() * passo
        return PoseDaLuta(
            a(maoX, .5f), a(maoY, .5f), a(arma, 3f), a(outraX, .5f), a(outraY, .5f), a(outra, 5f), a(inclina, 2f), a(desce, .8f),
            a(peF, .8f), a(peT, .8f), a(sobeF, .8f), a(sobeT, .8f), a(capa, 5f), a(onda, .4f), a(cabeca, .8f),
            a(corda, .2f), a(aberto, .5f), a(gira, 6f), a(estica, .04f), a(volta, 15f), 0f, 0f, semArma, livre,
        )
    }

    companion object {
        const val GRAU = (PI / 180.0).toFloat()
    }
}

/**
 * O corpo do herói na luta: as camadas do desenho grande (44×48), com a roupa e a arma de verdade, montadas em qualquer
 * [PoseDaLuta] e reduzidas ao tamanho da luta. O tronco inclina, os joelhos dobram, as pernas andam, a capa voa, e o
 * braço vai do ombro até a mão, onde quer que ela esteja, com a arma girada em volta do cabo.
 *
 * Quem monta é um "olhar para trás": cada pixel da luta pergunta, em 9 pontos, que pixel do desenho grande está ali, da
 * camada da frente para a de trás, e fica com a média. Os desenhos prontos ficam guardados por pose.
 */
class CorpoDaLuta(aparencia: Aparencia, private val eq: Equipamento) {
    private val camadas = Heroi.camadas(aparencia, eq)
    val arma: Arma? = eq.arma?.arma
    val tipo: TipoDeArma? = arma?.tipo
    private val forcado = arma == Arma.FORCADO

    /** Se as duas mãos seguram a mesma haste. */
    private val haste = forcado || tipo == TipoDeArma.LANCA || tipo == TipoDeArma.MACHADO || tipo == TipoDeArma.CAJADO

    private val rosto = camadas.rosto.pixels
    private val elmo: IntArray
    private val tronco: IntArray
    private val pano: IntArray?
    private val pernaF = IntArray(W * H)
    private val pernaT = IntArray(W * H)

    /** Uma saia inteira até o chão (os mantos): não tem duas pernas, balança como um sino. */
    private val saia: Boolean

    /** O que vai na mão da arma, o que vai na outra, a corda do arco (a coluna dela) e o tamanho da mão. */
    private val peca: IntArray?
    private val outraPeca: IntArray?
    private val colunaDaCorda: Int
    private val pontasDaCorda: IntArray
    private val corDaCorda: Int
    private val mao = camadas.mao.pixels

    /** Os tons da manga e do antebraço, do escuro ao claro. */
    private val manga: IntArray
    private val antebraco: IntArray

    /** Da mão até a ponta da arma, em pixels do desenho grande. */
    val comprimento: Float

    private val prontas = HashMap<PoseDaLuta, Figura>()

    init {
        val t = camadas.tronco.pixels.copyOf()
        val e = camadas.elmo?.pixels?.copyOf() ?: IntArray(W * H)
        val c = camadas.capa?.pixels?.copyOf()
        // O chapéu de palha é desenhado junto com a túnica: vai para a cabeça.
        for (y in 0 until 18) for (x in 0 until W) {
            val i = y * W + x
            if (t[i] ushr 24 != 0 && e[i] ushr 24 == 0) {
                e[i] = t[i]
                t[i] = 0
            }
        }
        // A ponta do lenço (e a capa curta do andarilho) voa como uma capa.
        val solto = if (eq.peito == null) c ?: IntArray(W * H) else c
        if (eq.peito == null && solto != null) {
            for (y in 18 until 40) for (x in INICIO_DO_LENCO until W) {
                val i = y * W + x
                if (t[i] ushr 24 != 0) {
                    solto[i] = t[i]
                    t[i] = 0
                }
            }
        }
        // As cores do braço, antes de tirar o antebraço do tronco.
        antebraco = tons(t, 9..19, 27..31) ?: tons(t, 17..26, 23..31) ?: intArrayOf(CONTORNO, CONTORNO, CONTORNO, CONTORNO)
        manga = tons(t, 20..27, 22..27) ?: antebraco
        for (y in 25..33) for (x in 0..16) t[y * W + x] = 0
        // Embaixo do braço que saiu, o tronco continua: cada pixel copia o tronco logo acima ou logo abaixo.
        for (x in 17..23) {
            val cima = (26 downTo 20).firstOrNull { t[it * W + x] ushr 24 != 0 }?.let { t[it * W + x] }
            val baixo = (32..36).firstOrNull { t[it * W + x] ushr 24 != 0 }?.let { t[it * W + x] }
            for (y in 27..31) {
                val cor = if (y < 30) cima ?: baixo else baixo ?: cima
                if (cor != null) t[y * W + x] = cor
            }
        }
        tronco = t
        elmo = e
        pano = solto
        // As pernas: a da frente é a da esquerda. Um manto não tem o vão entre elas.
        val p = camadas.pernas.pixels
        saia = (40..43).none { y -> (17..29).any { x -> p[y * W + x] ushr 24 == 0 && t[y * W + x] ushr 24 == 0 && (12 until x).any { a -> p[y * W + a] ushr 24 != 0 || t[y * W + a] ushr 24 != 0 } && (x + 1..33).any { b -> p[y * W + b] ushr 24 != 0 } } }
        for (y in 0 until H) for (x in 0 until W) {
            val i = y * W + x
            if (p[i] ushr 24 == 0) continue
            if (saia || x < MEIO_DAS_PERNAS) pernaF[i] = p[i] else pernaT[i] = p[i]
        }
        // A arma, separada do escudo, da adaga da cintura e da corda.
        val a = camadas.arma?.pixels?.copyOf()
        var segunda: IntArray? = null
        var corda = -1
        var corDela = 0
        val pontas = intArrayOf(0, 0)
        if (a != null) when (tipo) {
            TipoDeArma.MARTELO -> segunda = tirarOEscudo(a)
            TipoDeArma.ADAGAS -> {
                for (y in 0 until H) for (x in 20 until W) a[y * W + x] = 0
                segunda = a
            }
            TipoDeArma.ARCO -> {
                corda = (12..18).maxBy { x -> (0 until H).count { y -> a[y * W + x] ushr 24 != 0 && a[y * W + x + 1] ushr 24 == 0 && a[y * W + x - 1] ushr 24 == 0 } }
                val linhas = (0 until H).filter { y -> a[y * W + corda] ushr 24 != 0 }
                corDela = a[linhas[linhas.size / 2] * W + corda].let { cor ->
                    linhas.map { a[it * W + corda] }.groupingBy { it }.eachCount().maxBy { it.value }.key.takeIf { it != 0 } ?: cor
                }
                val dela = linhas.filter { a[it * W + corda] == corDela }
                pontas[0] = dela.first()
                pontas[1] = dela.last()
                for (y in dela) a[y * W + corda] = 0
            }
            else -> Unit
        }
        peca = a
        outraPeca = segunda
        colunaDaCorda = corda
        pontasDaCorda = pontas
        corDaCorda = corDela
        comprimento = when {
            a == null -> 0f
            tipo == TipoDeArma.BESTA -> CABO_X - (0 until W).first { x -> (0 until H).any { y -> a[y * W + x] ushr 24 != 0 } }
            else -> CABO_Y - (0 until H).first { y -> (0 until W).any { x -> a[y * W + x] ushr 24 != 0 } }
        }
    }

    /** Os 4 tons de um pedaço do desenho, do escuro ao claro; null se ele está vazio. */
    private fun tons(de: IntArray, xs: IntRange, ys: IntRange): IntArray? {
        val cores = ArrayList<Int>()
        for (y in ys) for (x in xs) if (de[y * W + x] ushr 24 != 0) cores += de[y * W + x]
        if (cores.size < 6) return null
        cores.sortBy { 3 * Cor.vermelho(it) + 6 * Cor.verde(it) + Cor.azul(it) }
        fun em(f: Float) = cores[((cores.size - 1) * f).roundToInt()]
        return intArrayOf(em(0.08f), em(0.35f), em(0.65f), em(0.92f))
    }

    /** Tira o escudo da peça do martelo e devolve ele: o que está à esquerda do cabo, e as beiras dele por cima do cabo. */
    private fun tirarOEscudo(a: IntArray): IntArray {
        val doCabo = HashSet<Int>()
        for (y in (12..16) + (39..41)) for (x in 11..14) if (a[y * W + x] ushr 24 != 0) doCabo += a[y * W + x]
        val escudo = IntArray(W * H)
        for (y in 16 until H) for (x in 0..16) {
            val i = y * W + x
            if (a[i] ushr 24 == 0) continue
            if (x < 11 || (x > 13 && a[i] !in doCabo) || (a[i] !in doCabo && x in 11..13 && a[y * W + 9] ushr 24 != 0 && a[y * W + 10] ushr 24 != 0)) {
                escudo[i] = a[i]
                a[i] = 0
            }
        }
        // O cabo que o escudo cobria volta, com as cores da linha de cima.
        for (y in 17..40) for (x in 12..13) if (a[y * W + x] ushr 24 == 0) a[y * W + x] = a[(y - 1) * W + x]
        return escudo
    }

    // ---- As medidas de uma pose ------------------------------------------------------------------

    /** Quanto o tronco, nesta altura [y] do desenho grande, vai para a frente: em pixels da luta, inteiros, para o desenho não tremer. */
    private fun inclinacao(pose: PoseDaLuta, y: Float): Int =
        if (pose.inclina == 0f) 0 else (tan(pose.inclina * PoseDaLuta.GRAU) * max(0f, QUADRIL - y) / FATOR).roundToInt()

    private fun descida(pose: PoseDaLuta): Int = (pose.desce / FATOR).roundToInt()

    /** O ombro da arma nesta pose, no desenho grande (x para a direita, y para baixo). */
    private fun ombroX(pose: PoseDaLuta, x: Float) = x - inclinacao(pose, OMBRO_Y) * FATOR
    private fun ombroY(pose: PoseDaLuta) = OMBRO_Y + descida(pose) * FATOR

    /** Onde está a mão da arma nesta pose: pixels da luta, a partir dos pés, para a frente e para baixo (negativo: para cima). */
    fun maoEm(pose: PoseDaLuta): Ponta {
        val x = ombroX(pose, OMBRO_X) - pose.maoX
        val y = ombroY(pose) + pose.maoY
        return Ponta((PES_X - x) / FATOR, (y - PES_Y) / FATOR)
    }

    /** Onde está o ponto da arma a [parte] do comprimento dela (0 a mão, 1 a ponta), como em [maoEm]. */
    fun pontaEm(pose: PoseDaLuta, parte: Float = 1f): Ponta = daMao(maoEm(pose), pose.arma, parte)

    /** A outra mão, como em [maoEm]. */
    fun outraMaoEm(pose: PoseDaLuta): Ponta {
        val m = outraMao(pose)
        return Ponta((PES_X - m.x) / FATOR, (m.y - PES_Y) / FATOR)
    }

    /** A ponta do que a outra mão segura (a segunda adaga), como em [pontaEm]. */
    fun outraPontaEm(pose: PoseDaLuta, parte: Float = 1f): Ponta = daMao(outraMaoEm(pose), pose.outra, parte)

    private fun daMao(m: Ponta, graus: Float, parte: Float): Ponta {
        val d = comprimento * parte / FATOR
        val a = graus * PoseDaLuta.GRAU
        return Ponta(m.x + sin(a) * d, m.y - cos(a) * d)
    }

    /** A outra mão no desenho grande: na haste, um palmo para o lado da ponta; nas outras armas, onde a pose diz. */
    private fun outraMao(pose: PoseDaLuta): Ponta {
        val ox = ombroX(pose, OUTRO_OMBRO_X)
        val oy = ombroY(pose)
        if (!haste || pose.semArma || pose.livre) return Ponta(ox - pose.outraX, oy + pose.outraY)
        val mx = ombroX(pose, OMBRO_X) - pose.maoX
        val my = oy + pose.maoY
        val a = pose.arma * PoseDaLuta.GRAU
        var g = PALMO
        while (g > 2f && distancia(ox, oy, mx - sin(a) * g, my - cos(a) * g) > BRACO + ANTEBRACO) g -= 1f
        return Ponta(mx - sin(a) * g, my - cos(a) * g)
    }

    class Ponta(val x: Float, val y: Float)

    /** A arma sozinha, em pé e no tamanho da luta: a que voa quando ele a joga. */
    val armaSolta: Sprite? by lazy {
        val a = peca ?: return@lazy null
        val xs = (0 until W).filter { x -> (0 until H).any { y -> a[y * W + x] ushr 24 != 0 } }
        val ys = (0 until H).filter { y -> (0 until W).any { x -> a[y * W + x] ushr 24 != 0 } }
        if (xs.isEmpty()) return@lazy null
        val w = xs.last() - xs.first() + 1
        val h = ys.last() - ys.first() + 1
        reduzido(Sprite(w, h, IntArray(w * h) { a[(ys.first() + it / w) * W + xs.first() + it % w] }), FATOR)
    }

    /** Se as duas mãos dão golpes (as adagas). */
    val duas: Boolean get() = tipo == TipoDeArma.ADAGAS

    // ---- O desenho -------------------------------------------------------------------------------

    /** O herói nesta [pose], virado para a esquerda, com os pés no ponto certo. */
    fun figura(pose: PoseDaLuta): Figura {
        val chave = pose.arredondada()
        prontas[chave]?.let { return it }
        if (prontas.size >= GUARDADAS) prontas.clear()
        return montar(chave).also { prontas[chave] = it }
    }

    private fun montar(pose: PoseDaLuta): Figura {
        val corpo = IntArray(LARGO * ALTO)
        val desce = descida(pose)
        // 1. O que a outra mão segura fica na frente do corpo quando é escudo ou arco; a segunda adaga, atrás dele.
        val ox = ombroX(pose, OUTRO_OMBRO_X)
        val oy = ombroY(pose)
        val mx = ombroX(pose, OMBRO_X) - pose.maoX
        val my = oy + pose.maoY
        val longeDaqui = outraMao(pose)
        val hx = longeDaqui.x
        val hy = longeDaqui.y
        // Apontada para trás, a arma passa por trás da cabeça e das costas: o rosto nunca some atrás dela.
        val atras = tipo != TipoDeArma.ARCO && tipo != TipoDeArma.GRIMORIO && tipo != TipoDeArma.BESTA && pose.arma < -8f && pose.arma > -150f
        val longe = IntArray(LARGO * ALTO)
        braco(longe, ox, oy, hx, hy, escurecer = 0.34f)
        if (tipo == TipoDeArma.ADAGAS && !pose.semArma) girada(longe, outraPeca, hx, hy, pose.outra, 0.22f)
        maoEm(longe, hx, hy, 0.22f)
        // 2. O corpo, da frente para trás: elmo, tronco, rosto, pernas, capa.
        corpoInteiro(corpo, pose, desce)
        por(corpo, longe, porBaixo = true)
        if (atras && !pose.semArma) {
            val arma = IntArray(LARGO * ALTO)
            girada(arma, peca, mx, my, pose.arma, 0f)
            por(corpo, arma, porBaixo = true)
        }
        // 3. O braço da arma, por cima, com uma sombra no corpo em volta dele.
        val perto = IntArray(LARGO * ALTO)
        if (tipo == TipoDeArma.MARTELO && !pose.semArma) {
            val escudo = IntArray(LARGO * ALTO)
            girada(escudo, outraPeca, hx, hy, pose.outra, 0f)
            por(corpo, escudo, porBaixo = false)
        }
        if (tipo == TipoDeArma.ARCO) {
            val arco = IntArray(LARGO * ALTO)
            if (!pose.semArma) {
                girada(arco, peca, hx, hy, pose.arma, 0f)
                cordaDoArco(arco, hx, hy, mx, my, pose)
            }
            maoEm(arco, hx, hy, 0.1f)
            por(corpo, arco, porBaixo = false)
            braco(perto, ombroX(pose, OMBRO_X), oy, mx, my, 0f)
            maoEm(perto, mx, my, 0f)
        } else {
            braco(perto, ombroX(pose, OMBRO_X), oy, mx, my, 0f)
            if (!pose.semArma && !atras) {
                if (tipo == TipoDeArma.GRIMORIO && pose.aberto >= 0.5f) livroAberto(perto, mx, my, pose)
                else girada(perto, peca, mx, my, pose.arma - if (tipo == TipoDeArma.BESTA) 90f else 0f, 0f)
            }
            maoEm(perto, mx, my, 0f)
        }
        por(corpo, perto, porBaixo = false)
        return pronta(corpo, pose)
    }

    /** Junta a camada [cima] no [corpo]. Por cima, ela escurece o corpo em volta: o braço e a arma se separam do peito. */
    private fun por(corpo: IntArray, cima: IntArray, porBaixo: Boolean) {
        if (porBaixo) {
            for (i in corpo.indices) if (corpo[i] == 0) corpo[i] = cima[i]
            return
        }
        for (y in 1 until ALTO - 1) for (x in 1 until LARGO - 1) {
            val i = y * LARGO + x
            if (cima[i] != 0 || corpo[i] == 0) continue
            if (cima[i - 1] != 0 || cima[i + 1] != 0 || cima[i - LARGO] != 0 || cima[i + LARGO] != 0) {
                corpo[i] = Cor.misturar(corpo[i], CONTORNO, if (cima[i - LARGO] != 0 || cima[i - 1] != 0) 0.62f else 0.4f)
            }
        }
        for (i in corpo.indices) if (cima[i] != 0) corpo[i] = cima[i]
    }

    /** O elmo, o tronco, o rosto, as pernas e a capa, cada um com o seu jeito de se mexer. */
    private fun corpoInteiro(destino: IntArray, pose: PoseDaLuta, desce: Int) {
        val d = desce * FATOR
        val quadril = QUADRIL + d
        val aCapa = pose.capa * PoseDaLuta.GRAU
        val cosCapa = cos(aCapa)
        val senCapa = sin(aCapa)
        val dobra = 0.45f * d
        val cabeca = (pose.cabeca / FATOR).roundToInt() * FATOR
        for (py in 0 until ALTO) {
            val topo = (py - ZERO_Y) * FATOR + PES_Y
            if (topo > PES_Y || topo < -24f) continue
            // Os deslocamentos são os mesmos na linha inteira, em pixels da luta: o desenho não ferve.
            val inclinado = inclinacao(pose, topo + FATOR / 2 - d) * FATOR
            fun daPerna(pe: Float, sobe: Float): Float {
                val k = ((topo + FATOR / 2 - quadril) / (PES_Y - sobe - quadril)).coerceIn(0f, 1f)
                return ((pe * k + (0.5f * sobe + dobra) * sin(k * PI.toFloat())) / FATOR).roundToInt() * FATOR
            }
            val dxF = daPerna(pose.peF, pose.sobeF)
            val dxT = daPerna(pose.peT, pose.sobeT)
            for (px in 0 until LARGO) {
                val esquerda = (px - ZERO_X) * FATOR + PES_X
                if (esquerda < -22f || esquerda > 74f) continue
                var r = 0
                var g = 0
                var b = 0
                var n = 0
                var ar = 0
                var ag = 0
                var ab = 0
                var acesos = 0
                for (j in 0..2) for (i in 0..2) {
                    val x = esquerda + (i + 0.5f) * FATOR / 3f
                    val y = topo + (j + 0.5f) * FATOR / 3f
                    val yt = y - d
                    var c = ler(elmo, x + inclinado + cabeca, yt)
                    if (c == 0) c = ler(tronco, x + inclinado, yt)
                    if (c == 0) c = ler(rosto, x + inclinado + cabeca, yt)
                    if (c == 0) {
                        if (saia) {
                            val lado = ((x - 15f) / 18f).coerceIn(0f, 1f)
                            c = ler(pernaF, x + dxF + (dxT - dxF) * lado, daAltura(y, quadril, min(pose.sobeF, pose.sobeT), d))
                        } else {
                            c = ler(pernaF, x + dxF, daAltura(y, quadril, pose.sobeF, d))
                            if (c == 0) c = ler(pernaT, x + dxT, daAltura(y, quadril, pose.sobeT, d))
                        }
                    }
                    if (c == 0 && pano != null) {
                        // A capa gira em volta do ombro e ondula cada vez mais para a ponta.
                        val dx = x + inclinacao(pose, CAPA_Y) * FATOR - CAPA_X
                        val dy = yt - CAPA_Y
                        val l = dx * senCapa + dy * cosCapa
                        val h = dx * cosCapa - dy * senCapa - max(0f, l) / 26f * (1.2f + senCapa * 2.4f) * sin(pose.onda - l * 0.3f)
                        c = ler(pano, CAPA_X + h, CAPA_Y + l)
                    }
                    if (c == 0) continue
                    val cr = Cor.vermelho(c)
                    val cg = Cor.verde(c)
                    val cb = Cor.azul(c)
                    n++
                    r += cr
                    g += cg
                    b += cb
                    val maior = max(cr, max(cg, cb))
                    if (maior > 200 && maior - min(cr, min(cg, cb)) > 60) {
                        acesos++
                        ar += cr
                        ag += cg
                        ab += cb
                    }
                }
                if (n < 4) continue
                destino[py * LARGO + px] = if (acesos * 3 >= n) cor(ar / acesos, ag / acesos, ab / acesos) else cor(r / n, g / n, b / n)
            }
        }
        olho(destino, pose, desce, cabeca)
    }

    /** O olho some na redução: volta como dois pontos escuros e o branco atrás deles, se o elmo não cobre. */
    private fun olho(destino: IntArray, pose: PoseDaLuta, desce: Int, cabeca: Float) {
        if (ler(elmo, OLHO_X, OLHO_Y) != 0 || ler(tronco, OLHO_X, OLHO_Y) != 0) return
        for (k in 0..1) {
            val y = OLHO_Y + k * FATOR
            val py = paraY(y) + desce
            val px = paraX(OLHO_X - cabeca) - inclinacao(pose, (py - ZERO_Y) * FATOR + PES_Y + FATOR / 2 - desce * FATOR)
            if (py !in 1 until ALTO - 1 || px !in 1 until LARGO - 2) continue
            destino[py * LARGO + px] = CONTORNO
            if (k == 0) destino[py * LARGO + px + 1] = Cor.misturar(destino[py * LARGO + px + 1].takeIf { it != 0 } ?: BRANCO, BRANCO, 0.7f)
        }
    }

    /** A linha do desenho grande que está na altura [y] da perna: ela encolhe quando o quadril desce ou o pé sobe. */
    private fun daAltura(y: Float, quadril: Float, sobe: Float, d: Float): Float {
        if (y <= quadril) return y - d
        val k = (y - quadril) / (PES_Y - sobe - quadril)
        return if (k >= 1f) H.toFloat() else QUADRIL + k * (PES_Y - QUADRIL)
    }

    private fun ler(de: IntArray, x: Float, y: Float): Int {
        val xx = floor(x).toInt()
        val yy = floor(y).toInt()
        if (xx < 0 || yy < 0 || xx >= W || yy >= H) return 0
        val c = de[yy * W + xx]
        return if (c ushr 24 < 128) 0 else c
    }

    /** A [peca] girada [graus] em volta do cabo, que fica em ([hx], [hy]). */
    private fun girada(destino: IntArray, peca: IntArray?, hx: Float, hy: Float, graus: Float, escuro: Float) {
        if (peca == null) return
        val a = graus * PoseDaLuta.GRAU
        val c = cos(a)
        val s = sin(a)
        val raio = 34f
        val x0 = max(0, paraX(hx - raio))
        val x1 = min(LARGO - 1, paraX(hx + raio))
        val y0 = max(0, paraY(hy - raio))
        val y1 = min(ALTO - 1, paraY(hy + raio))
        for (py in y0..y1) for (px in x0..x1) {
            var r = 0
            var g = 0
            var b = 0
            var n = 0
            for (j in 0..2) for (i in 0..2) {
                val dx = (px - ZERO_X + (i + 0.5f) / 3f) * FATOR + PES_X - hx
                val dy = (py - ZERO_Y + (j + 0.5f) / 3f) * FATOR + PES_Y - hy
                val cor = ler(peca, CABO_X + dx * c - dy * s, CABO_Y + dx * s + dy * c)
                if (cor == 0) continue
                n++
                r += Cor.vermelho(cor)
                g += Cor.verde(cor)
                b += Cor.azul(cor)
            }
            if (n < 4) continue
            val cor = cor(r / n, g / n, b / n)
            destino[py * LARGO + px] = if (escuro > 0f) Cor.misturar(cor, CONTORNO, escuro) else cor
        }
    }

    /** A mão, com o meio dela no cabo da arma. */
    private fun maoEm(destino: IntArray, hx: Float, hy: Float, escuro: Float) {
        for (py in max(0, paraY(hy - 5f))..min(ALTO - 1, paraY(hy + 5f))) for (px in max(0, paraX(hx - 5f))..min(LARGO - 1, paraX(hx + 5f))) {
            var r = 0
            var g = 0
            var b = 0
            var n = 0
            for (j in 0..2) for (i in 0..2) {
                val x = (px - ZERO_X + (i + 0.5f) / 3f) * FATOR + PES_X - hx + CABO_X
                val y = (py - ZERO_Y + (j + 0.5f) / 3f) * FATOR + PES_Y - hy + CABO_Y
                val cor = ler(mao, x, y)
                if (cor == 0) continue
                n++
                r += Cor.vermelho(cor)
                g += Cor.verde(cor)
                b += Cor.azul(cor)
            }
            if (n < 5) continue
            val cor = cor(r / n, g / n, b / n)
            destino[py * LARGO + px] = if (escuro > 0f) Cor.misturar(cor, CONTORNO, escuro) else cor
        }
    }

    /** O braço, do ombro ([sx], [sy]) até a mão: a manga até o cotovelo, que dobra para baixo e para a frente, e o antebraço. */
    private fun braco(destino: IntArray, sx: Float, sy: Float, hx: Float, hy: Float, escurecer: Float) {
        val dx = hx - sx
        val dy = hy - sy
        val d = max(0.1f, sqrt(dx * dx + dy * dy))
        val alcance = BRACO + ANTEBRACO
        var ex = (sx + hx) / 2f
        var ey = (sy + hy) / 2f
        if (d < alcance) {
            // As duas dobras possíveis do cotovelo: fica a mais baixa (e, com a mão no alto, a da frente).
            val a = (BRACO * BRACO - ANTEBRACO * ANTEBRACO + d * d) / (2f * d)
            val h = sqrt(max(0f, BRACO * BRACO - a * a))
            val mx = sx + dx / d * a
            val my = sy + dy / d * a
            val x1 = mx - dy / d * h
            val y1 = my + dx / d * h
            val x2 = mx + dy / d * h
            val y2 = my - dx / d * h
            val primeiro = (y1 - x1 * 0.45f) >= (y2 - x2 * 0.45f)
            ex = if (primeiro) x1 else x2
            ey = if (primeiro) y1 else y2
        }
        val x0 = max(0, paraX(min(sx, min(ex, hx)) - 4f))
        val x1 = min(LARGO - 1, paraX(max(sx, max(ex, hx)) + 4f))
        val y0 = max(0, paraY(min(sy, min(ey, hy)) - 4f))
        val y1 = min(ALTO - 1, paraY(max(sy, max(ey, hy)) + 4f))
        for (py in y0..y1) for (px in x0..x1) {
            var r = 0
            var g = 0
            var b = 0
            var n = 0
            for (j in 0..2) for (i in 0..2) {
                val x = (px - ZERO_X + (i + 0.5f) / 3f) * FATOR + PES_X
                val y = (py - ZERO_Y + (j + 0.5f) / 3f) * FATOR + PES_Y
                var cor = doOsso(x, y, ex, ey, hx, hy, 2.5f, 2.1f, antebraco)
                if (cor == 0) cor = doOsso(x, y, sx, sy, ex, ey, 3.2f, 2.6f, manga)
                if (cor == 0) continue
                n++
                r += Cor.vermelho(cor)
                g += Cor.verde(cor)
                b += Cor.azul(cor)
            }
            if (n < 4) continue
            val cor = cor(r / n, g / n, b / n)
            destino[py * LARGO + px] = if (escurecer > 0f) Cor.misturar(cor, CONTORNO, escurecer) else cor
        }
    }

    /** A cor do ponto ([x], [y]) num pedaço do braço, com a luz de cima e da esquerda; 0 fora dele. */
    private fun doOsso(x: Float, y: Float, x0: Float, y0: Float, x1: Float, y1: Float, g0: Float, g1: Float, tons: IntArray): Int {
        val vx = x1 - x0
        val vy = y1 - y0
        val k = (((x - x0) * vx + (y - y0) * vy) / max(0.01f, vx * vx + vy * vy)).coerceIn(0f, 1f)
        val ox = x - x0 - vx * k
        val oy = y - y0 - vy * k
        val g = g0 + (g1 - g0) * k
        val d2 = ox * ox + oy * oy
        if (d2 > g * g) return 0
        val luz = -(ox * 0.4f + oy * 0.9f) / g
        return tons[if (luz > 0.55f) 3 else if (luz > 0.05f) 2 else if (luz > -0.55f) 1 else 0]
    }

    /** A corda do arco: das pontas dele até a mão que puxa (ou reta, solta), com a flecha enquanto está puxada. */
    private fun cordaDoArco(destino: IntArray, hx: Float, hy: Float, mx: Float, my: Float, pose: PoseDaLuta) {
        if (colunaDaCorda < 0) return
        val a = pose.arma * PoseDaLuta.GRAU
        val c = cos(a)
        val s = sin(a)
        fun daPeca(x: Float, y: Float): Pair<Float, Float> {
            val dx = x - CABO_X
            val dy = y - CABO_Y
            return (hx + dx * c + dy * s) to (hy - dx * s + dy * c)
        }
        val (tx, ty) = daPeca(colunaDaCorda + 0.5f, pontasDaCorda[0].toFloat())
        val (bx, by) = daPeca(colunaDaCorda + 0.5f, pontasDaCorda[1] + 1f)
        if (pose.corda > 0.1f) {
            linha(destino, tx, ty, mx, my, corDaCorda)
            linha(destino, mx, my, bx, by, corDaCorda)
            // A flecha: da mão até um pouco além do arco.
            val vx = hx - mx
            val vy = hy - my
            val d = max(1f, sqrt(vx * vx + vy * vy))
            linha(destino, mx, my, hx + vx / d * 5f, hy + vy / d * 5f, Paleta.MADEIRA2)
            linha(destino, hx + vx / d * 5f, hy + vy / d * 5f, hx + vx / d * 8f, hy + vy / d * 8f, Paleta.PEDRA3)
        } else {
            linha(destino, tx, ty, bx, by, corDaCorda)
        }
    }

    private fun linha(destino: IntArray, x0: Float, y0: Float, x1: Float, y1: Float, cor: Int) {
        val ax = (x0 - PES_X) / FATOR + ZERO_X
        val ay = (y0 - PES_Y) / FATOR + ZERO_Y
        val bx = (x1 - PES_X) / FATOR + ZERO_X
        val by = (y1 - PES_Y) / FATOR + ZERO_Y
        val passos = ceil(max(abs(bx - ax), abs(by - ay))).toInt().coerceAtLeast(1)
        for (k in 0..passos) {
            val x = floor(ax + (bx - ax) * k / passos).toInt()
            val y = floor(ay + (by - ay) * k / passos).toInt()
            if (x in 1 until LARGO - 1 && y in 1 until ALTO - 1) destino[y * LARGO + x] = cor
        }
    }

    /** O livro aberto na mão: as duas páginas claras, a lombada no meio e a capa por fora, na cor dele. */
    private fun livroAberto(destino: IntArray, hx: Float, hy: Float, pose: PoseDaLuta) {
        val capa = peca?.let { tons(it, 4..14, 16..26) } ?: return
        val cx = paraX(hx) - 1
        val cy = paraY(hy) - 4
        for (dy in -4..3) for (dx in -7..7) {
            val x = cx + dx
            // As páginas sobem para as beiras, como um V aberto.
            val y = cy + dy - abs(dx) / 3
            if (x !in 1 until LARGO - 1 || y !in 1 until ALTO - 1) continue
            val beira = abs(dx) == 7 || dy == 3
            destino[y * LARGO + x] = when {
                beira -> capa[if (dy == 3) 0 else 1]
                dx == 0 -> capa[1]
                dy == -4 -> PAGINA_CLARA
                (dy == -2 || dy == 0) && abs(dx) in 2..5 -> PAGINA_ESCRITA
                else -> if (dx < 0) PAGINA_CLARA else PAGINA
            }
        }
    }

    private fun distancia(x0: Float, y0: Float, x1: Float, y1: Float): Float = sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0))

    private fun paraX(x: Float) = floor((x - PES_X) / FATOR + ZERO_X).toInt()
    private fun paraY(y: Float) = floor((y - PES_Y) / FATOR + ZERO_Y).toInt()

    private fun cor(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    /** Gira e estica o corpo inteiro, se a pose pede, põe o contorno e recorta. */
    private fun pronta(corpo: IntArray, pose: PoseDaLuta): Figura {
        val img = Imagem(LARGO, ALTO)
        if (pose.gira == 0f && pose.estica == 0f && pose.volta == 0f) {
            corpo.copyInto(img.pixels)
        } else {
            val a = pose.gira * PoseDaLuta.GRAU
            val c = cos(a)
            val s = sin(a)
            val meioY = ZERO_Y - 12f
            val alto = 1f + pose.estica
            // De lado para quem olha, o corpo que gira fica fino, mas nunca some.
            val virado = cos(pose.volta * PoseDaLuta.GRAU).let { if (abs(it) < 0.52f) (if (it < 0f) -0.34f else 0.34f) else it }
            val largo = (1f - pose.estica * 0.7f) * virado
            for (y in 0 until ALTO) for (x in 0 until LARGO) {
                val dx = (x + 0.5f - ZERO_X) / largo
                // Esticado, os pés ficam no chão.
                val dy = (y + 0.5f - ZERO_Y) / alto + ZERO_Y - meioY
                val ox = floor(ZERO_X + dx * c - dy * s).toInt()
                val oy = floor(meioY + dx * s + dy * c).toInt()
                if (ox in 0 until LARGO && oy in 0 until ALTO) img.pixels[y * LARGO + x] = corpo[oy * LARGO + ox]
            }
        }
        contornar(img, CONTORNO)
        var x0 = LARGO
        var y0 = ALTO
        var x1 = 0
        var y1 = 0
        for (y in 0 until ALTO) for (x in 0 until LARGO) {
            if (img.pixels[y * LARGO + x] ushr 24 == 0) continue
            x0 = min(x0, x)
            y0 = min(y0, y)
            x1 = max(x1, x)
            y1 = max(y1, y)
        }
        val recorte = Sprite.desenhar(x1 - x0 + 1, y1 - y0 + 1) { imagem(img, -x0, -y0) }
        return Figura(recorte, ZERO_X - x0, ZERO_Y - 1 - y0, olhaParaEsquerda = true)
    }

    companion object {
        private const val W = Heroi.LARGURA
        private const val H = Heroi.ALTURA

        /** Quantos pixels do desenho grande cabem num pixel da luta. */
        const val FATOR = 1.6f

        /** Os pés no desenho grande. */
        private const val PES_X = 22f
        private const val PES_Y = 48f

        /** A folha em que o corpo é montado, em pixels da luta, e os pés nela. */
        private const val LARGO = 92
        private const val ALTO = 84
        private const val ZERO_X = 48
        private const val ZERO_Y = 60

        /** As juntas, no desenho grande: os ombros, o quadril, o cabo da arma (o meio da mão) e o ombro da capa. */
        private const val OMBRO_X = 24f
        private const val OMBRO_Y = 24.5f
        private const val OUTRO_OMBRO_X = 20.5f
        private const val QUADRIL = 34f
        private const val CABO_X = 13f
        private const val CABO_Y = 30f
        private const val CAPA_X = 27f
        private const val CAPA_Y = 22f
        private const val MEIO_DAS_PERNAS = 24
        private const val INICIO_DO_LENCO = 29

        private const val BRACO = 7.4f
        private const val ANTEBRACO = 7.6f

        /** A distância entre as duas mãos na haste. */
        private const val PALMO = 10f

        private const val GUARDADAS = 260

        /** O olho, no desenho grande do rosto. */
        private const val OLHO_X = 19.4f
        private const val OLHO_Y = 15.2f

        private val CONTORNO = Cor.rgb(0x1A1420)
        private val BRANCO = Cor.rgb(0xF8F8F8)
        private val PAGINA = Cor.rgb(0xE4D8BC)
        private val PAGINA_CLARA = Cor.rgb(0xF8F0DC)
        private val PAGINA_ESCRITA = Cor.rgb(0xB8A88C)
    }
}
