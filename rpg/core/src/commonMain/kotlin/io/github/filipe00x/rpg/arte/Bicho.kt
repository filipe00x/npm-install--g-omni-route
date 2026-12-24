package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** O que o corpo de um monstro está fazendo: cada gesto tem o seu desenho. */
enum class Gesto {
    PARADO,

    /** O outro pé na frente, a outra batida de asas, a outra onda do corpo. */
    ANDANDO,

    /** Encolhido, juntando força: é este desenho que avisa que o golpe vem. */
    ARMANDO,
    GOLPE,

    /** Sem fôlego, depois do golpe ou tonto: a hora de bater. */
    CANSADO,

    /** Disfarçado de outra coisa, esperando alguém passar. */
    DORMINDO,
}

/**
 * Um monstro, com um desenho para cada [Gesto], sempre olhando para a direita. Cada desenho só é feito quando
 * alguém o pede pela primeira vez.
 */
class Bicho internal constructor(private val fazer: (Gesto) -> Figura) {
    private val prontas = arrayOfNulls<Figura>(Gesto.entries.size)

    operator fun get(g: Gesto): Figura = prontas[g.ordinal] ?: fazer(g).also { prontas[g.ordinal] = it }

    /** Quantos pixels há dos pés ao alto da cabeça, no desenho parado: em cima dela vão a barra de vida e os números. */
    val altura: Int by lazy {
        val f = get(Gesto.PARADO)
        val topo = (0 until f.altura).firstOrNull { y -> (0 until f.largura).any { x -> f.sprite[x, y] ushr 24 != 0 } } ?: 0
        f.pesY - topo + 1
    }

    /** Até onde o desenho parado vai para trás e para a frente dos pés: é onde o toque escolhe o monstro. */
    val atras: Int by lazy { get(Gesto.PARADO).let { f -> f.pesX - colunas(f, 0 until f.altura).first } }
    val frente: Int by lazy { get(Gesto.PARADO).let { f -> colunas(f, 0 until f.altura).last - f.pesX } }

    /** A metade da largura do que encosta no chão, para a sombra. */
    val base: Int by lazy {
        val f = get(Gesto.PARADO)
        val c = colunas(f, (f.pesY - 3).coerceAtLeast(0)..f.pesY.coerceAtMost(f.altura - 1))
        ((c.last - c.first + 1) / 2).coerceIn(3, 26)
    }

    /** Da primeira à última coluna pintada nas [linhas] de [f]. */
    private fun colunas(f: Figura, linhas: IntRange): IntRange {
        val pintadas = (0 until f.largura).filter { x -> linhas.any { y -> f.sprite[x, y] ushr 24 != 0 } }
        return if (pintadas.isEmpty()) f.pesX..f.pesX else pintadas.first()..pintadas.last()
    }

    companion object {
        /** Um monstro desenhado por código, numa tela de [w]×[h], com os pés em ([pesX], h − 2). */
        internal fun feito(w: Int, h: Int, pesX: Int, contorno: Int = Paleta.CONTORNO, desenho: Pincel.(Gesto) -> Unit) = Bicho { g ->
            val img = Imagem(w, h)
            Pincel(img).desenho(g)
            contornar(img, contorno)
            Figura(Sprite.de(img), pesX, h - 2)
        }

        /** Um monstro de um desenho só: os gestos saem dele, dobrado, esticado e inclinado. */
        internal fun dobrado(f: Figura, dormindo: Figura? = null) = Bicho { g -> if (g == Gesto.DORMINDO && dormindo != null) dormindo else dobrar(f, g) }

        /**
         * Um monstro de um desenho só e de asas abertas dos lados: além de se dobrar, ele as bate. As asas são o que
         * fica a mais de [corpo] pixels do [meio] do desenho, até a linha [ate].
         */
        internal fun deAsas(f: Figura, meio: Int, corpo: Int, ate: Int) = Bicho { g ->
            val pontas = when (g) {
                Gesto.ARMANDO -> 5
                Gesto.ANDANDO, Gesto.GOLPE -> -3
                Gesto.CANSADO -> -4
                else -> 3
            }
            dobrar(bater(f, meio, corpo, ate, pontas), if (g == Gesto.ANDANDO) Gesto.PARADO else g)
        }

        /** A figura [f] com as pontas das asas [sobe] pixels mais altas (ou mais baixas, se negativo). */
        private fun bater(f: Figura, meio: Int, corpo: Int, ate: Int, sobe: Int): Figura {
            val s = f.sprite
            val folga = 5
            val img = Imagem(s.largura, s.altura + folga)
            val ponta = max(meio, s.largura - 1 - meio) - corpo
            for (y in 0 until s.altura) for (x in 0 until s.largura) {
                val c = s[x, y]
                if (Cor.alfa(c) == 0) continue
                val fora = abs(x - meio) - corpo
                val dy = if (fora <= 0 || y > ate) 0 else (sobe * fora / ponta.toFloat()).roundToInt()
                val ny = y + folga - dy
                if (ny in 0 until img.altura) img[x, ny] = c
            }
            return Figura(Sprite.de(img), f.pesX, f.pesY + folga, f.olhaParaEsquerda)
        }

        /**
         * A figura [f] no gesto [g]: encolhida e inclinada para trás para armar o golpe, esticada para a frente nele,
         * arriada depois. As linhas saem inteiras, sem borrar o desenho.
         */
        internal fun dobrar(f: Figura, g: Gesto): Figura {
            val (alto, inclina) = when (g) {
                Gesto.ANDANDO -> 0.95f to 0f
                Gesto.ARMANDO -> 0.86f to -2.6f
                Gesto.GOLPE -> 1f to 3.4f
                Gesto.CANSADO -> 0.88f to 1.2f
                else -> return f
            }
            val s = f.sprite
            val h = max(1, (s.altura * alto).roundToInt())
            // Quem olha para a esquerda se inclina para a esquerda.
            val lado = if (f.olhaParaEsquerda) -1 else 1
            val folga = 5
            val img = Imagem(s.largura + 2 * folga, h)
            for (y in 0 until h) {
                val origem = (y * s.altura / h).coerceAtMost(s.altura - 1)
                val dx = (inclina * lado * (1f - y / h.toFloat())).roundToInt()
                for (x in 0 until s.largura) {
                    val c = s[x, origem]
                    if (Cor.alfa(c) != 0) img[x + folga + dx, y] = c
                }
            }
            return Figura(Sprite.de(img), f.pesX + folga, (f.pesY * h + s.altura / 2) / s.altura, f.olhaParaEsquerda)
        }
    }
}

// ---- As peças de que os corpos são feitos ----------------------------------------------------------------------

/** Um membro (perna, pescoço, rabo): vai de uma ponta à outra afinando de [g0] para [g1], com a luz por cima. */
internal fun Pincel.membro(x0: Float, y0: Float, x1: Float, y1: Float, g0: Float, g1: Float, rampa: List<Int>, luz: Float = 0.55f) {
    val passos = max(1, (sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0)) * 2f).toInt())
    for (k in 0..passos) {
        val t = k / passos.toFloat()
        val cx = x0 + (x1 - x0) * t
        val cy = y0 + (y1 - y0) * t
        val r = (g0 + (g1 - g0) * t) / 2f
        if (r <= 0.62f) {
            ponto(floor(cx).toInt(), floor(cy).toInt(), tomDaRampa(rampa, luz, 0, 0, pontilhado = false))
            continue
        }
        for (y in floor(cy - r).toInt()..ceil(cy + r).toInt()) for (x in floor(cx - r).toInt()..ceil(cx + r).toInt()) {
            val nx = (x + 0.5f - cx) / r
            val ny = (y + 0.5f - cy) / r
            if (nx * nx + ny * ny > 1.02f) continue
            ponto(x, y, tomDaRampa(rampa, luz - 0.2f * nx - 0.28f * ny, x, y, pontilhado = false))
        }
    }
}

/** Uma bola do corpo: a [esfera] sem pontilhado, que em desenho pequeno vira sujeira. */
internal fun Pincel.bola(cx: Float, cy: Float, rx: Float, ry: Float, rampa: List<Int>, brilho: Float = 0f) =
    esfera(cx, cy, rx, ry, rampa, brilho, pontilhado = false)

/** Um pedaço chapado, com a luz caindo da esquerda para a direita. */
internal fun Pincel.placa(vertices: List<Pair<Float, Float>>, rampa: List<Int>, luz: Float = 0.75f, cai: Float = 0.03f) {
    val x0 = vertices.minOf { it.first }
    val y0 = vertices.minOf { it.second }
    poligono(vertices) { x, y -> tomDaRampa(rampa, luz - cai * (x - x0) - cai * 0.6f * (y - y0), x, y, pontilhado = false) }
}

/** Um chifre: nasce grosso em ([x0], [y0]) e acaba em ponta, curvado por ([mx], [my]). */
internal fun Pincel.chifre(x0: Float, y0: Float, mx: Float, my: Float, x1: Float, y1: Float, grosso: Float, rampa: List<Int>) {
    val n = 14
    for (k in 0..n) {
        val t = k / n.toFloat()
        val a = (1 - t) * (1 - t)
        val b = 2 * t * (1 - t)
        val c = t * t
        val x = a * x0 + b * mx + c * x1
        val y = a * y0 + b * my + c * y1
        val r = grosso * (1f - t) / 2f
        if (r < 0.62f) ponto(floor(x).toInt(), floor(y).toInt(), rampa[rampa.lastIndex - if (t > 0.8f) 0 else 1]) else bola(x, y, r + 0.2f, r + 0.2f, rampa)
    }
}

/** Uma labareda de demônio, com a base em ([x], [y]): vermelha por fora, laranja por dentro. */
internal fun Pincel.labaredinha(x: Int, y: Int, alto: Int, tomba: Int = 0) {
    for (k in 0 until alto) {
        val meia = if (k < alto / 2) 1 else 0
        val dx = if (alto <= 1) 0 else tomba * k / (alto - 1)
        for (i in -meia..meia) ponto(x + i + dx, y - k, BRASAS[if (k == 0 || abs(i) == 1) 1 else if (k < alto - 2) 3 else 2])
    }
}

/** O fogo dos demônios, do carvão à brasa: vermelho e laranja, nunca o ouro da luz. */
internal val BRASAS = listOf(0x5A1410, 0xB02A18, 0xE8601C, 0xFFA040).map { Cor.rgb(it) }

internal fun rampa(vararg c: Int): List<Int> = c.map { Cor.rgb(it) }

// ---- As feras de quatro patas ------------------------------------------------------------------------------------

/** Onde ficaram a cabeça e o corpo de uma [fera], para os detalhes de cada uma. */
internal class Lugares(val cabecaX: Float, val cabecaY: Float, val corpoX: Float, val corpoY: Float, val chao: Float)

/** As medidas de um bicho de quatro patas, em pixels. */
internal class Fera(
    val pelo: List<Int>,
    val corpo: Float = 8f,
    val altura: Float = 4.4f,
    val peito: Float = 5f,
    val perna: Float = 7f,
    val grossa: Float = 2.4f,
    val pescoco: Float = 6f,
    val ergue: Float = 5f,
    val cabeca: Float = 3.8f,
    val focinho: Float = 4f,
    val rabo: Float = 7f,
    val olho: Int = 0xFF4A3C,
    val casco: List<Int>? = null,
)

/**
 * O corpo de uma fera virada para a direita, com o meio dele em [cx] e as patas em [chao]. Armando o bote, ela agacha e
 * recua; no golpe, estica as patas da frente e abre a boca; cansada, arria a cabeça. Os [detalhes] (orelhas, galhadas,
 * brasas) vêm por cima.
 */
internal fun Pincel.fera(m: Fera, g: Gesto, cx: Float, chao: Float, detalhes: Pincel.(Lugares, Gesto) -> Unit) {
    val escuro = m.pelo.take(m.pelo.size - 1)
    val desce = when (g) {
        Gesto.ARMANDO -> m.perna * 0.36f
        Gesto.CANSADO -> m.perna * 0.2f
        Gesto.GOLPE -> -m.perna * 0.24f
        Gesto.ANDANDO -> -0.7f
        else -> 0f
    }
    val recua = if (g == Gesto.ARMANDO) -2f else if (g == Gesto.GOLPE) 1.5f else 0f
    val estica = if (g == Gesto.GOLPE) 1.6f else 0f
    val x = cx + recua
    val y = chao - m.perna - m.altura + 1.5f + desce
    val tras = x - m.corpo + 2.4f
    val frente = x + m.corpo - 1.6f
    fun pata(qx: Float, passo: Float, longe: Boolean, daFrente: Boolean) {
        val rampa = if (longe) escuro else m.pelo
        val luz = if (longe) 0.3f else 0.55f
        val pe = m.casco ?: rampa
        val topo = y + m.altura * 0.35f
        when {
            g == Gesto.GOLPE && daFrente -> {
                membro(qx, topo, qx + m.perna * 0.85f, topo + m.perna * 0.45f, m.grossa, m.grossa * 0.7f, rampa, luz)
                membro(qx + m.perna * 0.85f, topo + m.perna * 0.45f, qx + m.perna * 1.1f, topo + m.perna * 0.6f, 1.6f, 1.4f, pe, luz)
            }
            g == Gesto.GOLPE -> membro(qx, topo, qx - m.perna * 0.75f, chao - 1f, m.grossa, m.grossa * 0.7f, rampa, luz)
            else -> {
                val joelhoX = qx + passo * 0.5f + if (g == Gesto.ARMANDO) (if (daFrente) 1.6f else -1.8f) else if (daFrente) 0.3f else -0.7f
                val joelhoY = (topo + chao) / 2f
                membro(qx, topo, joelhoX, joelhoY, m.grossa + 0.6f, m.grossa, rampa, luz)
                membro(joelhoX, joelhoY, qx + passo, chao - 0.8f, m.grossa, m.grossa * 0.8f, rampa, luz)
                membro(qx + passo, chao - 0.8f, qx + passo + 1f, chao - 0.6f, 1.6f, 1.5f, pe, luz)
            }
        }
    }
    val passo = if (g == Gesto.ANDANDO) 2.2f else 0f
    // As patas de longe, na sombra; o rabo; o corpo; as patas de perto.
    pata(tras + 2.2f, passo + 0.8f, longe = true, daFrente = false)
    pata(frente - 1.8f, -passo - 0.4f, longe = true, daFrente = true)
    if (m.rabo > 0f) {
        val sobe = if (g == Gesto.ARMANDO) -m.rabo * 0.75f else if (g == Gesto.CANSADO) m.rabo * 0.7f else if (g == Gesto.ANDANDO) m.rabo * 0.1f else m.rabo * 0.3f
        membro(tras - 1f, y - m.altura * 0.35f, tras - m.rabo, y - m.altura * 0.35f + sobe, m.grossa + 0.8f, 1.3f, m.pelo, 0.45f)
    }
    bola(x - m.corpo * 0.32f, y + 0.3f, m.corpo * 0.72f + estica, m.altura, m.pelo)
    bola(x + m.corpo * 0.42f, y - 0.2f, m.peito + estica * 0.6f, m.peito * 0.92f, m.pelo, 0.04f)
    pata(tras, -passo, longe = false, daFrente = false)
    pata(frente, passo, longe = false, daFrente = true)
    // O pescoço e a cabeça.
    val abaixa = when (g) {
        Gesto.ARMANDO -> m.ergue * 0.95f
        Gesto.CANSADO -> m.ergue * 1.5f
        Gesto.GOLPE -> m.ergue * 0.35f
        else -> 0f
    }
    val hx = frente + m.pescoco * 0.6f + if (g == Gesto.GOLPE) 2f else 0f
    val hy = y - m.ergue + abaixa
    membro(frente - 1.5f, y - m.peito * 0.35f, hx, hy, m.peito * 1.25f, m.cabeca * 1.45f, m.pelo, 0.5f)
    bola(hx, hy, m.cabeca, m.cabeca * 0.88f, m.pelo, 0.06f)
    val bx = hx + m.cabeca * 0.7f
    if (m.focinho > 0f) {
        if (g == Gesto.GOLPE || g == Gesto.ARMANDO) {
            // A boca aberta: o céu vermelho e os dentes.
            val abre = if (g == Gesto.GOLPE) 2.2f else 1f
            membro(bx, hy - 0.2f, bx + m.focinho, hy - 0.4f, m.cabeca * 0.95f, m.cabeca * 0.55f, m.pelo, 0.6f)
            membro(bx - 0.5f, hy + 1.2f + abre * 0.5f, bx + m.focinho * 0.8f, hy + 1.2f + abre, 1.6f, 1.2f, escuro, 0.5f)
            for (k in 0..m.focinho.toInt()) {
                val px = floor(bx + k * 0.95f).toInt()
                ponto(px, floor(hy + 1.2f).toInt(), if (k % 2 == 0) DENTE else GOELA)
            }
        } else {
            membro(bx, hy + 0.5f, bx + m.focinho, hy + 0.9f, m.cabeca, m.cabeca * 0.62f, m.pelo, 0.55f)
        }
        ponto(floor(bx + m.focinho + 0.2f).toInt(), floor(hy).toInt(), NARIZ)
    }
    detalhes(Lugares(hx, hy, x, y, chao), g)
    // O olho, aceso.
    val ox = floor(hx + m.cabeca * 0.35f).toInt()
    val oy = floor(hy - m.cabeca * 0.15f).toInt()
    if (g == Gesto.CANSADO) linhaH(ox - 1, oy, 2, m.pelo[0]) else {
        ponto(ox, oy, Cor.rgb(m.olho))
        ponto(ox - 1, oy, Cor.misturar(Cor.rgb(m.olho), m.pelo[0], 0.45f))
    }
}

private val DENTE = Cor.rgb(0xF0E8D8)
private val GOELA = Cor.rgb(0x8A1C28)
private val NARIZ = Cor.rgb(0x100C14)

// ---- Quem voa com asas de couro ------------------------------------------------------------------------------------

/** Uma asa de morcego: três dedos que saem do ombro ([x], [y]) e a pele entre eles. [lado] é −1 para trás. */
internal fun Pincel.asa(x: Float, y: Float, lado: Float, aberta: Float, tamanho: Float, pele: List<Int>, osso: Int) {
    // Aberta em 1, a asa está em cima; em 0, embaixo.
    val a0 = -1.25f * aberta - 0.05f
    val punhoX = x + lado * cos(a0) * tamanho * 0.45f
    val punhoY = y + sin(a0) * tamanho * 0.55f
    val pontas = (0..3).map { k ->
        val a = -1.1f * aberta + 0.25f + k * 0.42f
        punhoX + lado * cos(a) * tamanho * (0.72f - k * 0.1f) to punhoY + sin(a) * tamanho * 0.62f
    }
    val contorno = buildList {
        add(x to y)
        add(punhoX to punhoY)
        for ((k, q) in pontas.withIndex()) {
            add(q)
            // Entre um dedo e outro, a pele faz uma curva para dentro.
            pontas.getOrNull(k + 1)?.let { r -> add((q.first + r.first) / 2f - lado * tamanho * 0.1f to (q.second + r.second) / 2f - tamanho * 0.05f) }
        }
        add(x + lado * tamanho * 0.08f to y + tamanho * 0.3f)
    }
    poligono(contorno) { px, py -> tomDaRampa(pele, 0.72f - 0.55f * abs(px - x) / tamanho, px, py, pontilhado = false) }
    linha(x.toInt(), y.toInt(), punhoX.roundToInt(), punhoY.roundToInt(), osso)
    for (q in pontas) linha(punhoX.roundToInt(), punhoY.roundToInt(), q.first.roundToInt(), q.second.roundToInt(), osso)
}

// ---- Quem tem corpo de gente ------------------------------------------------------------------------------------------

/**
 * Um monstro com corpo de gente: o boneco da luta do herói com as roupas de [eq], e as cores dele (menos as da arma)
 * trocadas por [tingir]. A arma gira na mão como a dele: [angulos] são os graus em guarda, armando, no golpe e no cansaço. Os
 * [detalhes] (chifres, algas, uma rede) entram por cima, contados a partir dos pés.
 */
internal fun bichoComCorpoDeGente(
    aparencia: Aparencia,
    eq: Equipamento,
    angulos: List<Int> = listOf(8, -58, 104, 150),
    tingir: (Int) -> Int = { it },
    contorno: Int = Paleta.CONTORNO,
    detalhes: Pincel.(pesX: Int, pesY: Int, g: Gesto) -> Unit = { _, _, _ -> },
): Bicho {
    val corpo by lazy {
        val f = PosesDoGolpe.corpo(aparencia, eq)
        Figura(Sprite(f.largura, f.altura, IntArray(f.largura * f.altura) { i -> f.sprite[i % f.largura, i / f.largura].let { if (Cor.alfa(it) == 0) it else tingir(it) } }), f.pesX, f.pesY)
    }
    val arma by lazy { PosesDoGolpe.armaNaMao(eq) }
    return Bicho { g ->
        val pose = when (g) {
            Gesto.ARMANDO -> Pose(angulos[1], avanco = -2, sobe = 3)
            Gesto.GOLPE -> Pose(angulos[2], avanco = 3, sobe = 1, outraAvanco = 2)
            Gesto.CANSADO, Gesto.DORMINDO -> Pose(angulos[3], avanco = 1, sobe = -1)
            Gesto.ANDANDO -> Pose(angulos[0] + 5)
            Gesto.PARADO -> Pose(angulos[0])
        }
        val f = PosesDoGolpe.figura(corpo, arma, pose)
        val margem = 12
        val img = Imagem(f.largura + 2 * margem, f.altura + 2 * margem)
        val s = f.sprite
        for (y in 0 until s.altura) for (x in 0 until s.largura) {
            val c = s[x, y]
            if (Cor.alfa(c) != 0) img[x + margem, y + margem] = c
        }
        val pesX = margem + f.pesX
        val pesY = margem + f.pesY
        // Os detalhes têm contorno próprio, para não engrossar o do boneco.
        val camada = Imagem(img.largura, img.altura)
        Pincel(camada).detalhes(pesX, pesY, g)
        contornar(camada, contorno)
        Pincel(img).imagem(camada, 0, 0)
        Bicho.dobrar(Figura(Sprite.de(img), pesX, pesY), if (g == Gesto.DORMINDO) Gesto.CANSADO else g)
    }
}

/** Troca a cor pela da [rampa] de mesma claridade, com a [forca] de 0 (a cor de sempre) a 1 (só a rampa). */
internal fun banho(rampa: List<Int>, forca: Float): (Int) -> Int = { c ->
    val luz = (Cor.vermelho(c) * 0.35f + Cor.verde(c) * 0.5f + Cor.azul(c) * 0.15f) / 255f
    val alfa = Cor.alfa(c)
    Cor.comAlfa(Cor.misturar(c, tomDaRampa(rampa, luz * 1.1f, 0, 0, pontilhado = false), forca), alfa)
}
