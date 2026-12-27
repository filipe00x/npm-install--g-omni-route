package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import kotlin.math.sqrt

/** Uma rampa de cores com os tons do meio: entre dois tons vizinhos há [PASSOS] degraus, sem pontilhado. */
internal class Escala(cores: List<Int>) {
    private val tons = IntArray((cores.size - 1) * PASSOS + 1) { i ->
        val k = (i / PASSOS).coerceAtMost(cores.size - 2)
        Cor.misturar(cores[k], cores[k + 1], (i - k * PASSOS) / PASSOS.toFloat())
    }

    /** A cor do degrau [i] (cada tom da rampa tem [PASSOS] degraus). */
    fun de(i: Int): Int = tons[if (i < 0) 0 else if (i > tons.lastIndex) tons.lastIndex else i]

    /** A cor do tom [v]: 0 é o primeiro da rampa, 1 é o segundo, 1,5 é o meio do caminho entre o segundo e o terceiro. */
    fun em(v: Float): Int = de((v * PASSOS + 0.5f).toInt())

    companion object {
        const val PASSOS = 8
    }
}

/**
 * Ruído liso, sem grãos, que se repete a cada [lado] pixels (uma potência de 2). É ele que faz as manchas largas da
 * grama, as dunas, os montes de neve e o recorte das margens. Vai de 0 a 1, com a média em 0,5.
 */
internal class RuidoLiso(private val lado: Int, celula: Int, semente: Int, oitavas: Int = 1) {
    private val mascara = lado - 1
    private val v = FloatArray(lado * lado)

    init {
        require(lado and mascara == 0 && lado % celula == 0) { "Um ruído de $lado não se repete em células de $celula" }
        var tamanho = celula
        var peso = 1f
        var soma = 0f
        repeat(oitavas) { oitava ->
            val n = lado / tamanho
            for (y in 0 until lado) {
                val gy = y / tamanho
                val fy = macio((y % tamanho) / tamanho.toFloat())
                for (x in 0 until lado) {
                    val gx = x / tamanho
                    val fx = macio((x % tamanho) / tamanho.toFloat())
                    val a = ruidoF(gx, gy, semente + oitava)
                    val b = ruidoF((gx + 1) % n, gy, semente + oitava)
                    val c = ruidoF(gx, (gy + 1) % n, semente + oitava)
                    val d = ruidoF((gx + 1) % n, (gy + 1) % n, semente + oitava)
                    val cima = a + (b - a) * fx
                    v[y * lado + x] += peso * (cima + (c + (d - c) * fx - cima) * fy)
                }
            }
            soma += peso
            peso *= 0.5f
            tamanho = maxOf(1, tamanho / 2)
        }
        for (i in v.indices) v[i] /= soma
    }

    operator fun get(x: Int, y: Int): Float = v[(y and mascara) * lado + (x and mascara)]

    /** O relevo no ponto, como se o ruído fosse um monte iluminado do alto à esquerda: positivo na encosta clara. */
    fun relevo(x: Int, y: Int): Float = this[x + 1, y + 2] - this[x - 1, y - 2]

    private fun macio(k: Float) = k * k * (3f - 2f * k)
}

/**
 * Pedras de formato irregular, encaixadas umas nas outras, que se repetem a cada [lado] pixels: o chão das cavernas, o
 * cascalho, a crosta da lava. Cada ponto sabe de que pedra é, a que distância está da beira dela e se dá para a luz.
 */
internal class Pedras(private val lado: Int, larguraDaPedra: Int, alturaDaPedra: Int, semente: Int, desordem: Float = 0.78f) {
    private val mascara = lado - 1
    private val sorte = FloatArray(lado * lado)
    private val beira = FloatArray(lado * lado)
    private val luz = FloatArray(lado * lado)

    init {
        require(lado and mascara == 0) { "$lado não é potência de 2" }
        val nx = lado / larguraDaPedra
        val ny = lado / alturaDaPedra
        val cw = lado / nx.toFloat()
        val ch = lado / ny.toFloat()
        val media = (cw + ch) / 2f
        for (y in 0 until lado) for (x in 0 until lado) {
            // As contas são feitas com as pedras esticadas até ficarem redondas.
            val px = (x + 0.5f) / cw
            val py = (y + 0.5f) / ch
            val cx = px.toInt()
            val cy = py.toInt()
            var d1 = 99f
            var ax = 0f
            var ay = 0f
            var qual = 0
            for (dy in -2..2) for (dx in -2..2) {
                val gx = (cx + dx).mod(nx)
                val gy = (cy + dy).mod(ny)
                val sx = cx + dx + 0.5f + (ruidoF(gx, gy, semente) - 0.5f) * desordem
                val sy = cy + dy + 0.5f + (ruidoF(gx, gy, semente + 1) - 0.5f) * desordem
                val d = (sx - px) * (sx - px) + (sy - py) * (sy - py)
                if (d < d1) {
                    d1 = d
                    ax = sx
                    ay = sy
                    qual = gy * nx + gx
                }
            }
            // A beira é a linha no meio do caminho até a pedra vizinha.
            var b = 99f
            for (dy in -2..2) for (dx in -2..2) {
                val gx = (cx + dx).mod(nx)
                val gy = (cy + dy).mod(ny)
                val sx = cx + dx + 0.5f + (ruidoF(gx, gy, semente) - 0.5f) * desordem
                val sy = cy + dy + 0.5f + (ruidoF(gx, gy, semente + 1) - 0.5f) * desordem
                val ex = sx - ax
                val ey = sy - ay
                val e = sqrt(ex * ex + ey * ey)
                if (e < 0.001f) continue
                b = minOf(b, (((ax + sx) / 2f - px) * ex + ((ay + sy) / 2f - py) * ey) / e)
            }
            val i = y * lado + x
            sorte[i] = ruidoF(qual, 3, semente + 2)
            beira[i] = b * media
            val fx = px - ax
            val fy = py - ay
            val f = sqrt(fx * fx + fy * fy)
            luz[i] = if (f < 0.001f) 0f else (-0.55f * fx - 0.83f * fy) / f
        }
    }

    private fun i(x: Int, y: Int) = (y and mascara) * lado + (x and mascara)

    /** O sorteio da pedra deste ponto, de 0 a 1: o mesmo na pedra inteira. */
    fun sorte(x: Int, y: Int): Float = sorte[i(x, y)]

    /** A distância até a beira da pedra, em pixels. */
    fun beira(x: Int, y: Int): Float = beira[i(x, y)]

    /** 1 no canto da pedra virado para a luz, −1 no canto da sombra. */
    fun luz(x: Int, y: Int): Float = luz[i(x, y)]
}

/** Uma textura de degraus de tom, feita de carimbos espalhados, que se repete a cada [lado] pixels. */
internal class Trama(val lado: Int, fundo: Int = 0) {
    private val mascara = lado - 1
    private val v = ByteArray(lado * lado) { fundo.toByte() }

    init {
        require(lado and mascara == 0) { "$lado não é potência de 2" }
    }

    operator fun get(x: Int, y: Int): Int = v[(y and mascara) * lado + (x and mascara)].toInt()

    operator fun set(x: Int, y: Int, tom: Int) {
        v[(y and mascara) * lado + (x and mascara)] = tom.toByte()
    }

    /** Põe o [desenho] com o canto em ([x], [y]); cada letra vale o tom que [tons] diz, e o ponto não pinta nada. */
    fun carimbar(x: Int, y: Int, desenho: List<String>, espelhar: Boolean = false, tons: (Char) -> Int) {
        for ((dy, linha) in desenho.withIndex()) for (k in linha.indices) {
            val c = linha[if (espelhar) linha.lastIndex - k else k]
            if (c != '.') this[x + k, y + dy] = tons(c)
        }
    }
}

/** Os ruídos e as pedras que todos os mapas usam. Cada um é feito uma vez só, quando alguém precisa dele. */
internal object Texturas {
    /** Manchas de uns 4 tiles. */
    val LARGO by lazy { RuidoLiso(256, 64, 901, oitavas = 3) }

    /** Manchas de um tile. */
    val MEDIO by lazy { RuidoLiso(128, 16, 917, oitavas = 2) }

    /** O recorte das margens: ondas de uns 13 pixels, com um tremido por cima. */
    val RECORTE_X by lazy { RuidoLiso(128, 16, 931, oitavas = 2) }
    val RECORTE_Y by lazy { RuidoLiso(128, 16, 947, oitavas = 2) }

    /** As lajes do chão das cavernas. */
    val LAJES by lazy { Pedras(128, 21, 14, 61) }

    /** As pedrinhas do cascalho. */
    val PEDRINHAS by lazy { Pedras(64, 6, 4, 71) }

    /** As placas da lava, da lama seca e do gelo. */
    val PLACAS by lazy { Pedras(128, 16, 11, 83, desordem = 0.9f) }

    /** Os blocos da rocha bruta, na face das paredes das cavernas. */
    val BLOCOS by lazy { Pedras(128, 11, 9, 97) }

    /** A altura das folhas de grama na beira de cada coluna de pixels, de 0 a 3. */
    val LAMINAS = IntArray(256) { x -> intArrayOf(0, 1, 2, 1, 3, 1, 2, 0)[ruido(x, 5, 109) % 8] }

    /** O capim: tufos claros e escuros, em degraus de tom para mais e para menos. */
    val CAPIM by lazy { capim(cheio = 74, semente = 211) }

    /** O capim ralo e desencontrado do chão da mata. */
    val CAPIM_DA_MATA by lazy { capim(cheio = 52, semente = 223) }

    private fun capim(cheio: Int, semente: Int) = Trama(128).apply {
        for (gy in 0 until 18) for (gx in 0 until 18) {
            val r = ruido(gx, gy, semente)
            if (r % 100 >= cheio) continue
            val x = gx * 128 / 18 + (r / 100) % 6
            val y = gy * 128 / 18 + (r / 700) % 6
            carimbar(x, y, TUFOS[(r / 5000) % TUFOS.size], espelhar = (r / 50000) % 2 == 0) {
                when (it) {
                    'a' -> 5
                    'b' -> 3
                    'c' -> -3
                    else -> -5
                }
            }
        }
    }

    /** Pinceladas curtas na terra batida. */
    val RISCOS by lazy {
        Trama(64).apply {
            for (k in 0 until 64) {
                val r = ruido(k, 1, 229)
                val x = r % 64
                val y = (r / 64) % 64
                val tom = if ((r / 4096) % 5 < 2) 2 else -2
                for (dx in 0 until 3 + (r / 20000) % 5) this[x + dx, y] = tom
            }
        }
    }

    /** O trigal visto de cima: espigas em pé, umas na frente das outras. Tons da rampa do mato, em degraus. */
    val TRIGAL by lazy {
        Trama(64, fundo = 5).apply {
            for (gy in 0 until 16) for (gx in 0 until 16) {
                val r = ruido(gx, gy, 233)
                val x = gx * 4 + (gy % 2) * 2 + r % 2
                val y = gy * 4 + (r / 2) % 2
                carimbar(x, y, ESPIGAS[(r / 8) % ESPIGAS.size]) { tomDaEspiga(it) }
            }
        }
    }

    /** O mato alto das outras regiões: folhas em leque, moita na frente de moita. */
    val FOLHAGEM by lazy {
        Trama(64, fundo = 4).apply {
            for (gy in 0 until 14) for (gx in 0 until 10) {
                val r = ruido(gx, gy, 239)
                val x = gx * 64 / 10 + (gy % 2) * 3 + r % 2
                val y = gy * 64 / 14 + (r / 2) % 2
                carimbar(x, y, LEQUES[(r / 8) % LEQUES.size], espelhar = (r / 64) % 2 == 0) { tomDaEspiga(it) }
            }
        }
    }

    private fun tomDaEspiga(c: Char) = when (c) {
        'a' -> 24
        'b' -> 18
        'c' -> 11
        else -> 6
    }

    private val TUFOS = listOf(
        listOf("..a..", "a.b.a", ".bcb.", ".ddd."),
        listOf(".a.a", ".bab", "cbbc", ".dd."),
        listOf("a..", "b.a", ".bb", ".d."),
        listOf(".a", "ab", ".c"),
        listOf("a...a", ".b.b.", ".cbc.", "..d.."),
        listOf("c.c", ".c."),
    )

    private val ESPIGAS = listOf(
        listOf(".a.", "ab.", "abc", "abc", ".bd", ".c."),
        listOf(".a.", "aa.", "abc", ".bc", ".bd", ".cd"),
        listOf("..a", ".ab", ".ab", ".bc", ".bc", ".cd"),
    )

    private val LEQUES = listOf(
        listOf("a...a..", ".a.ba.a", "b.bab.b", ".bcbcb.", "..cdc..", "...d..."),
        listOf("..a....", "a.ba.a.", ".abab.b", "b.bcbc.", ".cbcd..", "..dd..."),
        listOf(".a..a.a", "..aba.b", "b.bab.c", ".bcbcb.", "..ccd..", "...d..."),
    )
}
