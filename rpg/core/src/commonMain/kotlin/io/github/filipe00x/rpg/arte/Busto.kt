package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** O que a boca faz num quadro do retrato. */
enum class Boca { FECHADA, MEIA, ABERTA }

/** O lugar que aparece atrás de um retrato. */
internal enum class Fundo { TRIGAL, TEMPLO, FORJA, MATA, CIDADE, TRONO, SALAO, OFICINA, BRUMA, MINA, PORTO, DESERTO, NEVE, RUINAS, CINZAS, ALEM, BRASAS }

internal enum class Barba { NENHUMA, CURTA, CHEIA, LONGA, BIGODE, CAVANHAQUE }

internal enum class Olhar { CALMO, SERIO, BRAVO, TRISTE, ALEGRE }

internal enum class NaCabeca { NADA, PALHA, CAPUZ, COROA, MITRA, TURBANTE, TRICORNE, FAIXA, TIARA, GORRO }

/** O rosto de alguém: os traços que o desenho pequeno do mapa não mostra. */
internal class Semblante(
    val fundo: Fundo,
    val olhar: Olhar = Olhar.CALMO,
    val barba: Barba = Barba.NENHUMA,
    val naCabeca: NaCabeca = NaCabeca.NADA,
    val iris: Int = 0x7A4E26,
    val idoso: Boolean = false,
    val tapaOlho: Boolean = false,
    val cicatriz: Boolean = false,
    val sardas: Boolean = false,
    val orelhasDeElfo: Boolean = false,
    /** A cor do pano do que vai na cabeça, quando tem pano. */
    val pano: Int = 0xB03028,
)

/**
 * O busto de frente, 40×40, montado em camadas: o fundo do lugar, o cabelo de trás, a roupa, o rosto, a barba, o cabelo
 * da frente e o que vai na cabeça. A figura ganha um contorno escuro por fora, como os retratos desenhados à mão. A luz
 * vem sempre do alto, à esquerda.
 */
internal class Busto(
    private val a: Aparencia,
    private val peito: Vestido?,
    private val s: Semblante,
    private val crianca: Boolean = false,
    private val alma: Boolean = false,
    private val fechados: Boolean = false,
    private val boca: Boca = Boca.FECHADA,
    /** A peça da cabeça do herói, que o [chapeuDoConjunto] desenha de frente. */
    private val chapeu: Vestido? = null,
) {
    private val fundo = Imagem(L, L)
    internal val fig = Imagem(L, L)
    internal val figura = Pincel(fig)
    private val mulher = a.genero == Genero.HEROINA
    private val pele = a.pele.rampa
    private val cabelo = a.cabelo.rampa

    // O rosto: a criança tem a cabeça mais redonda e mais baixa.
    private val cy = if (crianca) 20.8f else 19.8f
    private val rx = if (crianca) 6.8f else if (mulher) 6.2f else 6.6f
    private val ry = if (crianca) 6.9f else 7.6f
    private val queixo = if (crianca) 0.32f else if (mulher) 0.62f else 0.38f
    private val olhosY = if (crianca) 19 else 17
    private val bocaY = if (crianca) 25 else 24

    private fun f(x: Int, y: Int, c: Int) {
        if (x in 0 until L && y in 0 until L) fundo[x, y] = Cor.rgb(c)
    }

    internal fun p(x: Int, y: Int, c: Int) {
        if (x in 0 until L && y in 0 until L) fig[x, y] = Cor.rgb(c)
    }

    internal fun tem(x: Int, y: Int) = x in 0 until L && y in 0 until L && fig[x, y] ushr 24 != 0

    fun montar(): Sprite {
        pintarFundo()
        cabeloDeTras()
        roupa()
        pescoco()
        orelhas()
        rosto()
        feicoes()
        pelosDoRosto()
        cabeloDaFrente()
        naCabeca()
        extras()
        if (alma) for (i in fig.pixels.indices) if (fig.pixels[i] ushr 24 != 0) fig.pixels[i] = emAlma(fig.pixels[i])
        return compor(fundo, fig, if (alma) Cor.rgb(0x48B8B0) else CONTORNO)
    }

    private fun emAlma(c: Int): Int {
        val luz = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 2550f
        return Cor.rgb(tom(ALMA, luz * 1.15f))
    }

    // ---- A roupa --------------------------------------------------------------------------------------------

    private val ombroY get() = if (crianca) 32 else 29

    private fun ombros(cor: (x: Int, y: Int, dx: Float) -> Int) {
        val abre = if (crianca) 1.7f else if (mulher) 2.1f else 2.5f
        val base = if (crianca) 5.6f else if (mulher) 7f else 8.2f
        for (y in ombroY until L) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            if (abs(dx) <= minOf(19.5f, base + (y - ombroY) * abre)) p(x, y, cor(x, y, dx))
        }
    }

    private fun panos(rampa: IntArray, y: Int, dx: Float, dobra: Float = 0.1f): Int =
        tom(rampa, 0.66f - (y - ombroY) / 24f - abs(dx) / 80f + (if (dx < 0) 0.1f else -0.05f) + dobra * sin(dx * 0.9f + (y - ombroY) * 0.25f))

    private fun roupa() {
        val v = peito
        if (v == null) roupaSimples() else when (v.conjunto.linha) {
            LinhaDeArmadura.PLACAS -> placas(CoresDaRoupa.de(v))
            LinhaDeArmadura.COURO -> couro(CoresDaRoupa.de(v))
            LinhaDeArmadura.TECIDO -> tecido(CoresDaRoupa.de(v))
        }
    }

    private fun roupaSimples() {
        val y0 = ombroY
        when (a.roupa) {
            RoupaInicial.LAVRADOR -> {
                val azul = intArrayOf(0x16264E, 0x24407C, 0x3A64B0, 0x5C8CD8)
                ombros { x, y, dx ->
                    when {
                        abs(dx) < 3.4f - (y - y0) * 0.9f -> pele[if (dx > 0.5f) 1 else 2]
                        abs(dx) < 4.8f - (y - y0) * 0.9f -> if (dx < 0) 0xF0D070 else 0xC09030
                        abs(abs(dx) - 6.4f) < 0.9f && y > y0 + 1 -> if (dx < 0) 0x7A5430 else 0x5A3A20
                        else -> panos(azul, y, dx)
                    }
                }
            }
            RoupaInicial.LENHADOR -> {
                val camisa = intArrayOf(0x8A7A60, 0xB4A486, 0xDCCDAE, 0xF4ECD6)
                val couro = intArrayOf(0x2E1C10, 0x4C3018, 0x6E4826, 0x926238)
                ombros { _, y, dx -> if (abs(dx) in 4.6f..11.5f) panos(couro, y, dx) else panos(camisa, y, dx) }
                // O lenço vermelho, com o nó e a ponta para o lado.
                val pano = intArrayOf(0x6A1418, 0x9C2226, 0xCC3A34, 0xEE6A54)
                for (y in y0 - 1..y0 + 3) for (x in 0 until L) {
                    val dx = x + 0.5f - CX
                    val dy = y + 0.5f - (y0 + 1.2f)
                    if ((dx / 6.6f) * (dx / 6.6f) + (dy / 2.6f) * (dy / 2.6f) <= 1f) p(x, y, tom(pano, 0.62f - dx / 22f - dy / 7f + 0.12f * sin(dx * 1.7f)))
                }
                figura.poligono(listOf(22f to y0 + 2f, 25f to y0 + 2f, 29f to y0 + 8f, 25f to y0 + 7f)) { x, _ -> Cor.rgb(pano[if (x < 26) 2 else 1]) }
                p(22, y0 + 2, pano[0]); p(23, y0 + 3, pano[0])
            }
            RoupaInicial.ANDARILHO -> {
                val capa = intArrayOf(0x142A1C, 0x22482C, 0x347040, 0x529A58)
                val tunica = intArrayOf(0x4A2414, 0x74381E, 0xA0542C, 0xC87844)
                ombros { _, y, dx ->
                    val abertura = 1.6f + (y - y0) * 0.55f
                    if (abs(dx) < abertura) panos(tunica, y, dx) else if (abs(dx) < abertura + 1f) capa[0] else panos(capa, y, dx, 0.16f)
                }
                // A gola dobrada e o broche.
                for (x in 13..26) for (y in y0 - 2..y0 + 1) {
                    val dx = x + 0.5f - CX
                    if (abs(dx) > 2.4f - (y - y0) && abs(dx) < 7f - abs(y - y0) * 0.6f) p(x, y, tom(capa, 0.75f - dx / 20f - (y - y0) * 0.12f))
                }
                for ((x, y, c) in listOf(Triple(19, y0 + 2, 0xFFE890), Triple(20, y0 + 2, 0xE0A830), Triple(19, y0 + 3, 0xE0A830), Triple(20, y0 + 3, 0x9A6A18))) p(x, y, c)
            }
        }
    }

    private fun placas(c: CoresDaRoupa) {
        val y0 = ombroY
        ombros { _, y, dx ->
            when {
                abs(dx) < 0.6f -> c.cor[4]
                abs(dx) < 1.5f && dx > 0 -> c.cor[0]
                else -> tom(c.cor, 0.7f - (y - y0) / 26f - dx / 40f - abs(dx) / 40f)
            }
        }
        // As ombreiras: duas cúpulas com o friso embaixo.
        for (lado in intArrayOf(-1, 1)) {
            val ox = CX + lado * 12.4f
            val oy = y0 + 4.6f
            for (y in y0 - 3 until L) for (x in 0 until L) {
                val nx = (x + 0.5f - ox) / 6.6f
                val ny = (y + 0.5f - oy) / 5.6f
                val d = nx * nx + ny * ny
                if (d > 1f) continue
                val luz = 0.62f - nx * 0.34f - ny * 0.42f
                p(x, y, if (ny > 0.52f && d < 0.98f) tom(c.friso, luz + 0.35f) else if (d > 0.8f && ny > -0.3f) c.cor[0] else tom(c.cor, luz))
            }
        }
        // O gorjal, em volta do pescoço.
        for (y in y0 - 2..y0 + 2) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            val meia = 4.4f + (y - y0 + 2) * 0.7f
            if (abs(dx) <= meia) p(x, y, if (y == y0 - 2 || abs(dx) > meia - 1f) tom(c.friso, 0.75f - dx / 14f) else tom(c.cor, 0.7f - dx / 12f - (y - y0) * 0.06f))
        }
        gema(c, y0 + 6)
    }

    private fun couro(c: CoresDaRoupa) {
        val y0 = ombroY
        ombros { x, y, dx ->
            val gola = 3.2f - (y - y0) * 0.55f
            when {
                abs(dx) < gola -> if (y < y0 + 2) pele[1] else 0x3A2A24
                abs(dx) < gola + 1.4f -> tom(c.friso, 0.8f - dx / 14f)
                // A bandoleira atravessa o peito.
                abs(dx + (y - y0) * 0.95f - 6f) < 1.7f -> if (abs(dx + (y - y0) * 0.95f - 6f) > 1.1f) c.cor[0] else tom(c.friso, 0.55f + ((x + y) % 4 == 0).let { if (it) 0.35f else 0f })
                else -> tom(c.cor, 0.64f - (y - y0) / 26f - abs(dx) / 60f + (if (dx < 0) 0.1f else -0.04f) + (if (abs(dx) in 8.6f..9.6f) -0.3f else 0f))
            }
        }
        // A gola levantada.
        for (lado in intArrayOf(-1, 1)) figura.poligono(
            listOf(CX + lado * 3f to y0 + 1.5f, CX + lado * 4f to y0 - 3.4f, CX + lado * 7.4f to y0 - 1.6f, CX + lado * 8.4f to y0 + 2.4f),
        ) { x, y -> Cor.rgb(tom(c.cor, if (lado < 0) 0.85f - (y - y0) * 0.08f else 0.45f - (x - 24) * 0.02f)) }
        gema(c, y0 + 4)
    }

    private fun tecido(c: CoresDaRoupa) {
        val y0 = ombroY
        ombros { _, y, dx ->
            val gola = 4.2f - (y - y0) * 0.62f
            when {
                abs(dx) < gola -> if (y < y0 + 2) pele[if (dx > 0) 1 else 2] else tom(c.friso, 0.3f)
                abs(dx) < gola + 2f -> tom(c.friso, 0.85f - dx / 12f - (y - y0) / 40f)
                else -> panos(c.cor, y, dx, 0.2f)
            }
        }
        // A pala dos ombros, com a barra.
        for (y in y0 + 1..y0 + 6) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            val borda = y0 + 6.2f - (abs(dx) - 6f) * 0.25f
            if (abs(dx) in 5.4f..17f && tem(x, y) && y + 0.5f <= borda) p(x, y, if (y + 1.5f > borda) tom(c.friso, 0.7f - dx / 40f) else panos(c.cor, y - 3, dx, 0.12f))
        }
        gema(c, y0 + 5)
    }

    private fun gema(c: CoresDaRoupa, y: Int) {
        val g = c.gema
        for ((x, dy, i) in listOf(Triple(19, 0, 3), Triple(20, 0, 2), Triple(19, 1, 2), Triple(20, 1, 1))) p(x, y + dy, g[i])
        for ((x, dy) in listOf(18 to 0, 18 to 1, 21 to 0, 21 to 1, 19 to -1, 20 to -1, 19 to 2, 20 to 2)) p(x, y + dy, c.friso[if (dy < 1) 2 else 0])
    }

    // ---- O rosto --------------------------------------------------------------------------------------------

    private fun pescoco() {
        val meia = if (crianca) 2.3f else if (mulher) 2.4f else 3.2f
        for (y in 24 until ombroY + 1) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            if (abs(dx) <= meia) p(x, y, pele[if (y < 28 || dx > 1f) 1 else 2])
        }
    }

    internal fun naFace(x: Int, y: Int): Pair<Float, Float>? {
        var nx = (x + 0.5f - CX) / rx
        val ny = (y + 0.5f - cy) / ry
        if (ny > 0.18f) nx *= 1 + (ny - 0.18f) * queixo
        return if (nx * nx + ny * ny <= 1f) nx to ny else null
    }

    private fun orelhas() {
        val y = olhosY + 1
        if (s.orelhasDeElfo) {
            figura.poligono(listOf(14.5f to y + 0.5f, 6.4f to y - 4.4f, 9.4f to y + 1.6f, 14f to y + 4.2f)) { x, yy -> Cor.rgb(pele[if (yy > y + 1) 1 else if (x < 9) 3 else 2]) }
            figura.poligono(listOf(25.5f to y + 0.5f, 33.6f to y - 4.4f, 30.6f to y + 1.6f, 26f to y + 4.2f)) { _, yy -> Cor.rgb(pele[if (yy > y) 0 else 1]) }
            return
        }
        val esq = (CX - rx - 0.6f).roundToInt()
        val dir = (CX + rx - 0.4f).roundToInt()
        for (k in 0..3) {
            p(esq, y + k, pele[if (k < 2) 2 else 1])
            p(dir, y + k, pele[if (k == 1) 0 else 1])
        }
    }

    private fun rosto() {
        for (y in 0 until L) for (x in 0 until L) {
            val (nx, ny) = naFace(x, y) ?: continue
            val luz = -0.55f * nx - 0.35f * ny + 0.55f
            p(x, y, pele[if (luz > 0.95f) 3 else if (luz > 0.35f) 2 else if (luz > -0.25f) 1 else 0])
        }
    }

    private fun feicoes() {
        val y = olhosY
        val e = if (mulher && !crianca) 16 else 15
        val d = 22
        // As bochechas.
        if (mulher || crianca) for ((x, yy) in listOf(e to y + 4, e + 1 to y + 4, d + 1 to y + 4, d + 2 to y + 4)) p(x, yy, mescla(pele[2], 0xF07070, 0.42f))
        if (s.sardas) for ((x, yy) in listOf(e to y + 3, e + 2 to y + 4, d to y + 4, d + 2 to y + 3)) p(x, yy, mescla(pele[1], 0xB05030, 0.4f))
        if (s.idoso) {
            for (x in 18..22) p(x, y - 3, pele[1])
            for ((x, yy) in listOf(e to y + 3, e + 1 to y + 3, d + 1 to y + 3, d + 2 to y + 3, 16 to y + 6, 24 to y + 6, 16 to y + 7, 24 to y + 7)) p(x, yy, pele[1])
        }
        olho(e, y, -1)
        if (s.tapaOlho) tapaOlho(d, y) else olho(d, y, 1)
        sobrancelhas(e, d, y - if (mulher || crianca) 2 else 2)
        // O nariz: a sombra do lado direito e a ponta.
        p(21, y + 3, pele[1])
        if (!crianca) p(21, y + 4, pele[1])
        p(20, y + if (crianca) 4 else 5, pele[1])
        aBoca()
        if (s.cicatriz) for (k in 0..5) p(d + 2 - k / 3, y - 3 + k + (if (k > 2) 2 else 0), mescla(pele[2], 0xF8D8D0, 0.55f))
    }

    private fun olho(x0: Int, y: Int, lado: Int) {
        val fora = if (lado < 0) x0 else x0 + 2
        val dentro = if (lado < 0) x0 + 2 else x0
        val meio = x0 + 1
        val cilio = if (a.pele == TomDePele.ESCURA) 0x0E080C else 0x1C1018
        val escura = mescla(s.iris, 0x100810, 0.5f)
        val grande = mulher || crianca
        val alto = if (grande) 2 else 1
        if (fechados) {
            for (x in x0..x0 + 2) p(x, y + alto, cilio)
            return
        }
        if (s.olhar == Olhar.ALEGRE && !grande) {
            p(x0, y + 1, cilio); p(meio, y, cilio); p(x0 + 2, y + 1, cilio)
            return
        }
        for (x in x0..x0 + 2) p(x, y, cilio)
        p(fora, y + 1, 0xFAF6F0)
        p(meio, y + 1, s.iris)
        p(dentro, y + 1, if (s.idoso && !grande) cilio else escura)
        if (grande) {
            if (mulher) p(fora + lado, y - 1, cilio)
            p(meio, y + 2, escura)
            p(dentro, y + 2, cilio)
        }
    }

    private fun sobrancelhas(e: Int, d: Int, y: Int) {
        val c = if (a.cabelo == CorDoCabelo.GRISALHO) cabelo[1] else cabelo[if (a.cabelo == CorDoCabelo.PRETO) 1 else 0]
        for ((x0, lado) in listOf(e to -1, d to 1)) {
            val dentro = if (lado < 0) x0 + 2 else x0
            for (x in x0..x0 + 2) {
                val dy = when (s.olhar) {
                    Olhar.CALMO, Olhar.ALEGRE -> if (x == x0 + 1) -1 else 0
                    Olhar.SERIO -> 0
                    Olhar.BRAVO -> if (x == dentro) 1 else 0
                    Olhar.TRISTE -> if (x == dentro) -1 else 0
                }
                p(x, y + dy, c)
                if (s.idoso || s.olhar == Olhar.BRAVO && !mulher) p(x, y + dy - 1, c)
            }
        }
    }

    private fun aBoca() {
        val y = bocaY
        val linha = mescla(pele[0], 0x6A1C20, 0.5f)
        val labio = if (mulher) 0xC8505C else mescla(pele[1], 0xB04848, 0.4f)
        when (boca) {
            Boca.FECHADA -> {
                for (x in 18..21) p(x, y, linha)
                when (s.olhar) {
                    Olhar.CALMO, Olhar.ALEGRE -> { p(17, y - 1, linha); p(22, y - 1, linha) }
                    Olhar.BRAVO, Olhar.TRISTE -> { p(17, y + 1, linha); p(22, y + 1, linha) }
                    Olhar.SERIO -> p(22, y, linha)
                }
                if (mulher) for (x in 18..21) p(x, y + if (x in 19..20) 1 else 0, labio)
                else p(20, y + 2, pele[1])
            }
            Boca.MEIA -> {
                for (x in 18..21) p(x, y, 0x3A1218)
                for (x in 18..21) p(x, y + 1, labio)
            }
            Boca.ABERTA -> {
                for (x in 18..21) p(x, y, if (x in 19..20) 0xF4ECE4 else 0x3A1218)
                for (x in 18..21) p(x, y + 1, if (x in 19..20) 0xB84850 else 0x3A1218)
                for (x in 19..20) p(x, y + 2, labio)
            }
        }
    }

    private fun tapaOlho(x0: Int, y: Int) {
        for (yy in y - 1..y + 2) for (x in x0 - 1..x0 + 3) if (!((yy == y - 1 || yy == y + 2) && (x == x0 - 1 || x == x0 + 3))) p(x, yy, if (yy == y - 1) 0x3A3444 else 0x1A1620)
        // A tira, de um lado ao outro da testa.
        for (k in 0..9) p(x0 - 1 - k, y - 2 - k * 2 / 5, 0x1A1620)
        for (k in 1..3) p(x0 + 3 + k, y - 1 - k, 0x1A1620)
    }

    private fun pelosDoRosto() {
        if (s.barba == Barba.NENHUMA) return
        val y = bocaY
        // A barba escura some na pele se for do tom do cabelo: só a grisalha é clara.
        val claro = if (a.cabelo == CorDoCabelo.GRISALHO) 0.62f else 0.4f
        fun fio(x: Int, yy: Int) = tom(cabelo, claro - (x - 20) / 26f + 0.2f * sin(x * 1.9f + yy * 0.7f))
        fun bigode(largura: Int) {
            for (x in 20 - largura until 20 + largura) {
                val cai = abs(x + 0.5f - CX) > largura - 1.2f
                p(x, y - 1 + if (cai) 1 else 0, fio(x, y))
                if (abs(x + 0.5f - CX) < largura - 1.5f && abs(x + 0.5f - CX) > 0.6f) p(x, y - 2, fio(x, y - 2))
            }
        }
        when (s.barba) {
            Barba.CURTA -> for (yy in y - 2..y + 5) for (x in 12..28) {
                val (nx, ny) = naFace(x, yy) ?: continue
                val borda = hypot(nx, ny)
                if ((borda > 0.72f || ny > 0.72f) && (x + yy) % 2 == 0) p(x, yy, mescla(pele[1], cabelo[1], 0.6f))
            }
            Barba.CHEIA, Barba.LONGA -> {
                val longa = s.barba == Barba.LONGA
                val fim = if (longa) 37f else 30.5f
                for (yy in y - 4..fim.toInt()) for (x in 8..32) {
                    val dx = abs(x + 0.5f - CX)
                    val t = (yy - (y - 4)) / (fim - (y - 4))
                    val meia = if (longa) 7.4f - t * t * 5.6f + (if (t > 0.35f) 0.8f else 0f) else 7f - t * t * 4.6f
                    val dentro = if (yy < y - 1) meia - 1.6f else if (yy < y + 1) 2.6f else -1f
                    if (dx <= meia && dx >= dentro) p(x, yy, fio(x, yy))
                }
                bigode(4)
                when (boca) {
                    Boca.FECHADA -> for (x in 18..21) p(x, y, 0x4A2420)
                    Boca.MEIA -> for (x in 18..21) p(x, y, 0x2A0C12)
                    Boca.ABERTA -> for (x in 18..21) {
                        p(x, y, 0x2A0C12)
                        p(x, y + 1, if (x in 19..20) 0xB84850 else 0x2A0C12)
                    }
                }
            }
            Barba.BIGODE -> {
                bigode(4)
                for ((x, yy) in listOf(15 to y, 14 to y - 1, 24 to y, 25 to y - 1)) p(x, yy, cabelo[2])
            }
            Barba.CAVANHAQUE -> {
                bigode(3)
                for (yy in y + 2..y + 6) for (x in 17..22) if (abs(x + 0.5f - CX) < 3f - (yy - y - 2) * 0.5f) p(x, yy, fio(x, yy))
            }
            Barba.NENHUMA -> Unit
        }
    }

    // ---- O cabelo -------------------------------------------------------------------------------------------

    /** Os fios brilham em listras finas, que seguem a curva da cabeça. */
    private fun fio(x: Int, y: Int, base: Float = 0.6f): Int {
        val dx = x + 0.5f - CX
        return tom(cabelo, base - dx / 24f - (y - 8) / 70f + 0.22f * sin(abs(dx) * 1.6f + y * 0.3f))
    }

    private val desce = if (crianca) 1f else 0f

    private fun cabeloDeTras() {
        when (a.penteado) {
            Penteado.LONGO, Penteado.TRANCA -> for (y in 14..33) for (x in 0 until L) if (abs(x + 0.5f - CX) < 8.4f) p(x, y, cabelo[if (x % 3 == 0) 1 else 0])
            Penteado.CHANEL -> for (y in 14..26) for (x in 0 until L) if (abs(x + 0.5f - CX) < 8.2f) p(x, y, cabelo[0])
            Penteado.RABO -> {
                figura.poligono(listOf(25f to 8f, 30f to 9f, 34f to 15f, 34.4f to 24f, 32.4f to 31f, 29.6f to 35f, 30f to 26f, 28.6f to 17f)) { x, y ->
                    Cor.rgb(tom(cabelo, 0.55f - (x - 31) / 9f + 0.22f * sin(x * 1.5f - y * 0.4f)))
                }
            }
            Penteado.ESPETADO, Penteado.COQUE -> Unit
        }
    }

    private fun cranio(x: Int, y: Int, folga: Float = 0f): Boolean {
        val nx = (x + 0.5f - CX) / (rx + 1.7f + folga)
        val ny = (y + 0.5f - 15.2f - desce) / (8.6f + folga)
        return nx * nx + ny * ny <= 1f
    }

    private fun cabeloDaFrente() {
        val coberto = (chapeu != null && chapeu.conjunto != Conjunto.ARQUIMAGO) || s.naCabeca == NaCabeca.CAPUZ || s.naCabeca == NaCabeca.TURBANTE || s.naCabeca == NaCabeca.MITRA || s.naCabeca == NaCabeca.GORRO
        // Até onde o cabelo desce na testa, em cada coluna.
        val franja: (Float) -> Float = when (a.penteado) {
            Penteado.ESPETADO -> { dx -> 13.2f + ESPETOS[(dx + 20f).toInt() % ESPETOS.size] * 0.9f + (if (abs(dx) > 5f) 2.4f else 0f) }
            Penteado.LONGO -> { dx -> 11.6f + abs(dx) * 0.8f + (if (abs(dx) > 5f) 3f else 0f) }
            Penteado.RABO -> { dx -> 12.4f + (6f - dx).coerceIn(0f, 12f) * 0.24f + (if (abs(dx) > 5.6f) 3f else 0f) }
            Penteado.TRANCA -> { dx -> 12.4f + (dx + 6f).coerceIn(0f, 12f) * 0.24f + (if (abs(dx) > 5.6f) 3f else 0f) }
            Penteado.COQUE -> { dx -> 12.2f + abs(dx) * 0.28f + (if (abs(dx) > 5.4f) 3f else 0f) }
            Penteado.CHANEL -> { dx -> 15f + (if ((dx + 20f).toInt() % 3 == 0) 0.9f else 0f) + (if (abs(dx) > 5f) 6f else 0f) }
        }
        for (y in 3..22) for (x in 0 until L) {
            val dx = x + 0.5f - CX
            if (cranio(x, y) && y + 0.5f < franja(dx) + desce) p(x, y, fio(x, y))
        }
        when (a.penteado) {
            Penteado.ESPETADO -> if (!coberto) for ((i, ponta) in PONTAS.withIndex()) {
                val (px, py, meia) = ponta
                val ang = atan2(py - 15f, px - CX)
                val bx = CX + kotlin.math.cos(ang) * 6.4f
                val by = 15f + sin(ang) * 6.6f + desce
                val nx = -sin(ang) * meia
                val ny = kotlin.math.cos(ang) * meia
                figura.poligono(listOf(bx - nx to by - ny, px to py + desce, bx + nx to by + ny)) { x, y -> Cor.rgb(fio(x, y, if (i < 3) 0.74f else 0.52f)) }
            }
            Penteado.LONGO -> mechas(ate = 34f, abre = 0.07f)
            Penteado.CHANEL -> mechas(ate = 26f, abre = -0.02f)
            Penteado.TRANCA -> {
                mechas(ate = 21f, abre = 0f)
                for (k in 0..5) {
                    val y = 21.5f + k * 2.7f
                    val x = 11.6f + sin(k * 0.8f) * 0.5f
                    for (yy in y.toInt()..(y + 2.8f).toInt()) for (xx in (x - 2.4f).toInt()..(x + 2.4f).toInt()) {
                        val nx = (xx + 0.5f - x) / 2.5f
                        val ny = (yy + 0.5f - y - 1.4f) / 1.7f
                        if (abs(nx) + ny * ny <= 1.1f) p(xx, yy, cabelo[if (ny < -0.2f) 3 else if (nx < 0) 2 else 1])
                    }
                    for (d in -1..1) p((x + d * 1.4f).toInt(), (y + 2.8f - abs(d)).toInt(), cabelo[0])
                }
                for (x in 10..13) p(x, 38, 0xC83A34)
            }
            Penteado.RABO -> {
                mechas(ate = 19f, abre = 0f)
                for ((x, y, c) in listOf(Triple(27, 9, 0xE05048), Triple(28, 9, 0xE05048), Triple(28, 10, 0xB02A2C), Triple(29, 10, 0xB02A2C), Triple(28, 11, 0x801A20))) if (!coberto) p(x, y + desce.toInt(), c)
            }
            Penteado.COQUE -> if (!coberto && s.naCabeca != NaCabeca.PALHA) {
                for (y in 1..9) for (x in 14..26) {
                    val nx = (x + 0.5f - CX) / 4.2f
                    val ny = (y + 0.5f - 5.4f - desce) / 3.4f
                    if (nx * nx + ny * ny <= 1f) p(x, y, tom(cabelo, 0.7f - nx * 0.24f - ny * 0.2f + 0.2f * sin(atan2(ny, nx) * 3f + hypot(nx, ny) * 5f)))
                }
                for (i in 0..9) p(15 + i, 9 - i / 2 + desce.toInt(), if (i < 4) 0xC89048 else 0x86582C)
            }
        }
    }

    /** As mechas que descem dos dois lados do rosto até [ate]. */
    private fun mechas(ate: Float, abre: Float) {
        for (y in 13..ate.toInt()) for (x in 0 until L) {
            val dx = abs(x + 0.5f - CX)
            val fora = rx + 2.2f + (y - 14) * abre
            val dentro = rx - 0.7f + (if (y > 25) (y - 25) * 0.22f else 0f) + (if (ate < 30f && y > ate - 3f) (y - ate + 3f) * -0.35f else 0f)
            val bico = ate - abs(dx - (fora + dentro) / 2f) * 1.6f
            if (dx in dentro..fora && y <= bico + 1f) p(x, y, fio(x, y))
        }
    }

    // ---- O que vai na cabeça --------------------------------------------------------------------------------

    private fun naCabeca() {
        if (chapeu != null) {
            chapeuDoConjunto(chapeu)
            return
        }
        when (s.naCabeca) {
            NaCabeca.NADA -> Unit
            NaCabeca.PALHA -> {
                val palha = intArrayOf(0x7A5418, 0xB4842C, 0xE0B84C, 0xF8E08C)
                for (x in 12..28) for (y in 12..14) if (tem(x, y + desce.toInt())) fig[x, y + desce.toInt()] = Cor.misturar(fig[x, y + desce.toInt()], Paleta.PRETO, 0.28f)
                elipse(CX, 7.6f + desce, 7.4f, 5.6f) { x, y, nx, ny -> if (y > 8 + desce) (if (nx < 0) 0xCC3A34 else 0x9C2226) else tom(palha, 0.66f - nx * 0.3f - ny * 0.2f + if ((x + y * 2) % 3 == 0) -0.14f else 0f) }
                elipse(CX, 11.4f + desce, 15.4f, 3f) { x, y, nx, ny -> tom(palha, 0.62f - nx * 0.22f - ny * 0.34f + if ((x * 2 + y) % 5 == 0) -0.16f else 0f) }
                for (x in 14..25) p(x, (9.6f + desce).toInt(), if (x < 20) 0xCC3A34 else 0x9C2226)
            }
            NaCabeca.CAPUZ -> {
                val r = rampaDe(s.pano)
                for (y in 3..34) for (x in 0 until L) {
                    val nx = (x + 0.5f - CX) / 10.6f
                    val ny = (y + 0.5f - 17f) / 13f
                    val ix = (x + 0.5f - CX) / 7.6f
                    val iy = (y + 0.5f - 20f) / 9.4f
                    if (nx * nx + ny * ny <= 1f && ix * ix + iy * iy > 1f && y < 31) p(x, y, tom(r, 0.6f - nx * 0.3f - ny * 0.24f + 0.12f * sin(x * 0.8f + y * 0.5f) - if (ix * ix + iy * iy < 1.35f) 0.4f else 0f))
                    else if (ix * ix + iy * iy <= 1f && y < 15) fig[x, y] = Cor.misturar(if (tem(x, y)) fig[x, y] else Cor.rgb(r[0]), Paleta.PRETO, 0.5f)
                }
            }
            NaCabeca.COROA -> {
                for (x in 12..27) for (y in 4..10) {
                    val dente = when ((x - 12) % 5) { 2 -> 4; 1, 3 -> 6; else -> 7 }
                    if (y >= dente) p(x, y, tom(OURO, 0.72f - (x - 20) / 22f - (y - 7) / 12f))
                }
                for ((x, c) in listOf(14 to 0xD83848, 19 to 0x4890E0, 20 to 0x4890E0, 24 to 0xD83848)) p(x, 8, c)
                for (x in 12..27) p(x, 10, OURO[1])
            }
            NaCabeca.MITRA -> {
                val pano = intArrayOf(0x8C84A4, 0xBCB6CC, 0xE4E0EC, 0xFFFFFF)
                figura.poligono(listOf(12.4f to 13f, 12f to 6f, 20f to -3f, 28f to 6f, 27.6f to 13f)) { x, y ->
                    Cor.rgb(if (abs(x + 0.5f - CX) < 1.3f || y >= 11) tom(OURO, 0.75f - (x - 20) / 24f) else tom(pano, 0.7f - (x - 20) / 20f))
                }
                for ((x, y, c) in listOf(Triple(19, 6, 0x70B0F0), Triple(20, 6, 0x3870C0), Triple(19, 7, 0x3870C0), Triple(20, 7, 0x204A90))) p(x, y, c)
                for (y in 13..28) for (x in intArrayOf(12, 27)) p(x, y, if (y > 26) OURO[2] else pano[if (x < 20) 2 else 1])
            }
            NaCabeca.TURBANTE -> {
                val r = rampaDe(s.pano)
                elipse(CX, 9.4f, 10f, 6.4f) { x, y, nx, ny -> tom(r, 0.62f - nx * 0.26f - ny * 0.24f + 0.26f * sin((x - 20) * 0.55f + (y - 9) * 1.15f)) }
                for ((x, y, c) in listOf(Triple(19, 9, 0xFFE890), Triple(20, 9, 0xE0A830), Triple(19, 10, 0x40C8A8), Triple(20, 10, 0x1E7A68), Triple(19, 11, 0xE0A830), Triple(20, 11, 0x9A6A18))) p(x, y, c)
                for (k in 0..3) p(21 + k, 7 - k, 0xF4F0E4)
            }
            NaCabeca.TRICORNE -> {
                val r = rampaDe(s.pano)
                figura.poligono(listOf(3f to 8f, 11f to 5f, 14f to 1.4f, 26f to 1.4f, 29f to 5f, 37f to 8f, 30f to 13f, 20f to 11f, 10f to 13f)) { x, y ->
                    val aba = 11.4f - abs(x + 0.5f - CX) * 0.08f
                    Cor.rgb(if (y + 1f > aba || y < 2) tom(OURO, 0.7f - (x - 20) / 30f) else tom(r, 0.6f - (x - 20) / 40f - (y - 5) / 16f))
                }
                // A pluma.
                figura.poligono(listOf(27f to 7f, 31f to 0f, 37f to -1f, 35f to 4f, 29f to 8f)) { x, y -> Cor.rgb(if ((x + y) % 3 == 0) 0xC8C0D0 else 0xF4F0F8) }
                for ((x, y, c) in listOf(Triple(19, 5, 0xF4F0E4), Triple(20, 5, 0xF4F0E4), Triple(18, 6, 0xF4F0E4), Triple(21, 6, 0xF4F0E4), Triple(19, 7, 0xF4F0E4), Triple(20, 7, 0xD0C8C0))) p(x, y, c)
            }
            NaCabeca.FAIXA -> {
                val r = rampaDe(s.pano)
                for (y in 10..12) for (x in 0 until L) if (cranio(x, y, 0.2f)) p(x, y + desce.toInt(), tom(r, 0.72f - (x - 20) / 18f - (y - 11) * 0.16f))
                figura.poligono(listOf(27f to 11f, 33f to 12.5f, 34f to 17f, 30f to 14.4f)) { x, _ -> Cor.rgb(r[if (x < 31) 1 else 2]) }
            }
            NaCabeca.TIARA -> {
                for (x in 14..25) p(x, (11.4f + abs(x + 0.5f - CX) * 0.22f).toInt(), tom(OURO, 0.85f - (x - 20) / 16f))
                for ((x, y, c) in listOf(Triple(19, 12, 0xA8E8FF), Triple(20, 12, 0x4898E0), Triple(19, 13, 0x4898E0), Triple(20, 13, 0x2458A0))) p(x, y, c)
            }
            NaCabeca.GORRO -> {
                val r = rampaDe(s.pano)
                elipse(CX, 7.6f, 8.6f, 6.4f) { x, y, nx, ny -> tom(r, 0.6f - nx * 0.3f - ny * 0.2f + if ((x * 3 + y * 5) % 7 < 2) 0.16f else 0f) }
                val pelo = intArrayOf(0x8A8478, 0xBDB6A6, 0xE6E0D2, 0xFFFFFF)
                for (y in 9..13) for (x in 9..30) if (abs(x + 0.5f - CX) < 10.4f - abs(y - 11) * 0.8f) p(x, y, tom(pelo, 0.62f - (x - 20) / 30f + if ((x * 5 + y * 3) % 4 == 0) -0.3f else 0.1f))
                for (y in 13..24) for (x in 0 until L) if (abs(x + 0.5f - CX) in rx + 0.2f..rx + 3.4f - (y - 13) * 0.12f) p(x, y, tom(pelo, 0.6f - (x - 20) / 40f + if ((x * 5 + y * 3) % 4 == 0) -0.3f else 0.1f))
            }
        }
    }

    private fun extras() {
        if (s.barba == Barba.LONGA) {
            // O anel de metal que prende a barba.
            for (x in 18..21) for (y in 33..34) p(x, y, tom(OURO, 0.8f - (x - 18) * 0.2f - (y - 33) * 0.2f))
        }
    }

    private inline fun elipse(cx: Float, cy: Float, rx: Float, ry: Float, cor: (x: Int, y: Int, nx: Float, ny: Float) -> Int) {
        for (y in (cy - ry).toInt() - 1..(cy + ry).toInt() + 1) for (x in (cx - rx).toInt() - 1..(cx + rx).toInt() + 1) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - cy) / ry
            if (nx * nx + ny * ny <= 1f) p(x, y, cor(x, y, nx, ny))
        }
    }

    // ---- O fundo --------------------------------------------------------------------------------------------

    private fun pintarFundo() {
        when (s.fundo) {
            Fundo.TRIGAL -> {
                ceu(0x3A78C8, 0x5A9AE0, 0x86BCEE, 0xB8DCF8)
                nuvem(7f, 7f, 6f, 2.2f); nuvem(32f, 5f, 7f, 2f)
                espigas(28, 0x7A5A1E, 0xB8903A, 0xE2C060, 0xF8E49A)
            }
            Fundo.TEMPLO -> {
                // O vitral: gomos de vidro em volta de uma luz, com o chumbo entre eles.
                for (y in 0 until L) for (x in 0 until L) {
                    val dx = x + 0.5f - 20f
                    val dy = y + 0.5f - 15f
                    val d = hypot(dx, dy)
                    val gomo = ((atan2(dy, dx) / PI.toFloat() + 1f) * 6f)
                    val chumbo = d < 18f && (gomo % 1f < 0.09f || abs(d - 11f) < 0.6f)
                    f(x, y, when {
                        d > 18.6f -> if ((x + y / 4 * 3) % 7 == 0 || y % 4 == 0) 0x1C1830 else 0x2C2848
                        d > 17.6f || chumbo -> 0x14101E
                        else -> VITRAL[(gomo.toInt() + if (d > 11f) 1 else 0) % VITRAL.size].let { mescla(it, 0xFFF4D0, (0.5f - d / 40f).coerceAtLeast(0f)) }
                    })
                }
            }
            Fundo.FORJA -> {
                clarao(34f, 26f, 26f, 0x120A10, 0x32141A, 0x7A2A1C, 0xD86A28, 0xFFC860)
                faiscas(0xFFE08A, 0xF08030)
                for (x in 27..39) for (y in 31..34) f(x, y, if (y == 31) 0x5A5A6A else 0x2A2A36)
                for (x in 31..36) for (y in 35..39) f(x, y, 0x22222C)
            }
            Fundo.MATA -> {
                ceu(0x123830, 0x1C5444, 0x2E7858, 0x58A078)
                for ((cx, larg) in listOf(4 to 7, 12 to 5, 29 to 6, 36 to 8)) for (y in 3..39) for (x in 0 until L) {
                    val m = ((y - 3) % 11) * 0.42f + (y - 3) * 0.06f
                    if (abs(x - cx) < minOf(larg.toFloat(), m + 0.6f)) f(x, y, if (x < cx) 0x1A4A3C else 0x0E3028)
                }
                for ((x, y) in listOf(8 to 9, 32 to 13, 26 to 5, 6 to 24, 35 to 27)) vagalume(x, y)
            }
            Fundo.CIDADE -> {
                ceu(0x4878B8, 0x74A0D4, 0xA8C8E8, 0xDCE8F4)
                for ((x0, w, topo) in listOf(Triple(0, 7, 12), Triple(29, 8, 8), Triple(9, 4, 18), Triple(37, 3, 16))) {
                    for (y in topo until L) for (x in x0 until x0 + w) f(x, y, if ((x + y / 3 * 2) % 5 == 0 || y % 3 == 0) 0x8088A0 else if (x < x0 + w / 2) 0xB8C0D0 else 0x9AA4BA)
                    for (k in 0..w) for (y in topo - w + k * 1 until topo) if (abs(k - w / 2f) * 2 < (y - topo + w) * 1.1f) f(x0 + k, y, if (k < w / 2) 0x4A6AB0 else 0x304880)
                }
            }
            Fundo.TRONO -> {
                for (y in 0 until L) for (x in 0 until L) {
                    val onda = sin(x * 0.75f) * 0.5f + 0.5f
                    f(x, y, tom(intArrayOf(0x300810, 0x561018, 0x8A1C24, 0xB83438), onda * 0.8f + 0.1f - y / 160f))
                }
                for (x in 0 until L) { f(x, 2, OURO[2]); f(x, 3, OURO[1]); if (x % 4 < 2) f(x, 4, OURO[2]) }
                for (y in 6 until L) for (x in intArrayOf(5, 6, 33, 34)) f(x, y, OURO[if (x == 5 || x == 33) 2 else 1])
            }
            Fundo.SALAO -> {
                for (y in 0 until L) for (x in 0 until L) f(x, y, tom(intArrayOf(0x24140E, 0x3C2214, 0x583420, 0x75482C), 0.45f + (if (x % 7 == 0) -0.4f else 0f) + 0.14f * sin(y * 0.6f + x / 7 * 2f)))
                // Os avisos pregados na parede e um escudo.
                for ((x0, y0) in listOf(2 to 6, 7 to 14, 31 to 21)) for (y in y0..y0 + 6) for (x in x0..x0 + 5) f(x, y, if (y == y0 && x == x0 + 2) 0xC83838 else if ((y - y0) % 2 == 0 && x in x0 + 1..x0 + 4 && y > y0) 0x8A7A5A else 0xE4D6B0)
                for (y in 4..17) for (x in 29..38) {
                    val nx = abs(x + 0.5f - 34f) / 5f
                    val ny = (y - 4) / 13f
                    if (nx <= 1f - ny * ny * 0.95f) f(x, y, if (nx > 0.75f - ny * ny * 0.95f) 0x9AA0B0 else if (x < 34) 0x3868A8 else 0x284A80)
                }
            }
            Fundo.OFICINA -> {
                for (y in 0 until L) for (x in 0 until L) f(x, y, if (y % 5 == 0 || (x + y / 5 * 4) % 8 == 0) 0x3A3A4C else 0x565A70)
                for ((x0, c) in listOf(3 to 0xC8D0DC, 9 to 0xE0B050, 31 to 0xC8D0DC, 36 to 0xB08050)) {
                    for (y in 5..21) f(x0, y, if (y < 16) c else 0x5E3A1C)
                    for (x in x0 - 1..x0 + 1) f(x, 16, 0x8A6420)
                }
                for (x in 0 until L) { f(x, 3, 0x5E3A1C); f(x, 4, 0x3A2210) }
            }
            Fundo.BRUMA -> {
                ceu(0x4A5C70, 0x6E8494, 0x9AB0B8, 0xC4D4D4)
                for ((x, topo) in listOf(3 to 14, 5 to 9, 8 to 17, 31 to 12, 34 to 7, 37 to 15)) {
                    for (y in topo until L) f(x, y, 0x3E5A4C)
                    for (y in topo - 3..topo) f(x, y, 0x6A4A30)
                }
                for (y in 26 until L) for (x in 0 until L) if (y % 3 == 0 && (x + y * 3) % 11 < 7) f(x, y, 0xDCE8E8) else if (y > 30) f(x, y, 0x5E7C8A)
            }
            Fundo.MINA -> {
                clarao(6f, 12f, 22f, 0x100C16, 0x221C2A, 0x43362E, 0x86602E, 0xF0C060)
                for ((x, y) in listOf(33 to 9, 36 to 24, 30 to 15, 3 to 29)) for (k in 0..2) { f(x + k, y - k, 0x78C8F0); f(x + k, y - k + 1, 0x3878B0); f(x + 1, y - 2 - k, 0xC8F0FF) }
                for (y in 0 until L) for (x in intArrayOf(0, 1, 38, 39)) f(x, y, if (x % 2 == 0) 0x5E3A1C else 0x3A2210)
                for (x in 0 until L) { f(x, 0, 0x7A4E28); f(x, 1, 0x4A2C16) }
                for ((x, y) in listOf(6 to 11, 6 to 12, 7 to 11, 7 to 12)) f(x, y, 0xFFF6C8)
            }
            Fundo.PORTO -> {
                ceu(0x3A8CC8, 0x64B0E0, 0x9CD4F0, 0xD8F0F8)
                nuvem(8f, 6f, 7f, 2.2f)
                for (y in 23 until L) for (x in 0 until L) f(x, y, if ((x * 2 + y * 5) % 13 < 2) 0x9CDCF0 else if (y < 25) 0x4898C8 else 0x2A6CA4)
                for (y in 2 until 30) { f(33, y, 0x7A4E28); f(34, y, 0x4A2C16) }
                for (y in 5..17) for (x in 25..33) if (x > 33 - (y - 4) * 0.7f) f(x, y, if (y % 4 == 0) 0xD0C4A8 else 0xF4ECD8)
            }
            Fundo.DESERTO -> {
                ceu(0xD87838, 0xF0A048, 0xF8C870, 0xFCE4A4)
                disco(31f, 11f, 5f, 0xFFF8DC)
                for (x in 0 until L) {
                    val topo = (26 + 3.4f * sin(x * 0.17f + 0.6f)).roundToInt()
                    for (y in topo until L) f(x, y, if (y == topo) 0xFCE0A0 else if (sin(x * 0.17f + 0.6f + y * 0.1f) > 0.2f) 0xE0A858 else 0xB87C38)
                }
            }
            Fundo.NEVE -> {
                ceu(0x4A6490, 0x7494BC, 0xA8C4DC, 0xDCE8F2)
                for ((cx, topo) in listOf(5 to 8, 34 to 5, 28 to 17)) for (y in topo until L) for (x in 0 until L) if (abs(x - cx) < ((y - topo) % 9) * 0.6f + (y - topo) * 0.07f + 0.5f) f(x, y, if ((y - topo) % 9 < 3) 0xF4FAFF else 0x34586E)
                for (i in 0 until 22) f((i * 17 + 5) % L, (i * 11 + 3) % L, 0xFFFFFF)
            }
            Fundo.RUINAS -> {
                ceu(0x1E1A44, 0x3A3070, 0x6A549C, 0xA888C0)
                for (x0 in intArrayOf(2, 32)) for (y in 7 until L) for (x in x0..x0 + 5) f(x, y, if (y < 9) 0xE8E4F4 else if ((x - x0) % 2 == 0) 0xC0B8D8 else 0x8C84AC)
                for (x in 0 until L) if (hypot(x - 20f, 0f) > 11f) { f(x, 5, 0xE8E4F4); f(x, 6, 0xA8A0C4) }
                for ((x, y) in listOf(10 to 12, 29 to 9, 12 to 27, 28 to 25, 9 to 20)) { f(x, y, 0x80F0E0); f(x, y + 1, 0x80F0E0); f(x + 1, y, 0x3AA0A0) }
            }
            Fundo.CINZAS -> {
                ceu(0x1E1016, 0x3E1A1C, 0x742C20, 0xC05828)
                for (x in 0 until L) {
                    val topo = (30 - (9 - abs(x - 31)).coerceAtLeast(0) * 1.3f).roundToInt()
                    for (y in topo until L) f(x, y, if (abs(x - 31) < 2 && y < topo + 12) 0xFF9838 else 0x1A1014)
                }
                for (i in 0 until 18) f((i * 13 + 2) % L, (i * 7 + 4) % 34, if (i % 3 == 0) 0xFFA040 else 0x9A8888)
            }
            Fundo.ALEM -> {
                ceu(0x0A1C20, 0x12302F, 0x1E4C48, 0x2E6C64)
                for (i in 0 until 9) { val x = (i * 19 + 4) % L; val y = (i * 13 + 5) % 30; f(x, y, 0x9CF0E0); f(x + 1, y, 0x3E9C90); f(x - 1, y, 0x3E9C90); f(x, y - 1, 0x3E9C90); f(x, y + 1, 0x3E9C90) }
                for (y in 30 until L) for (x in 0 until L) if ((x + y) % 2 == 0) f(x, y, 0x3E9C90)
            }
            Fundo.BRASAS -> {
                clarao(20f, 34f, 34f, 0x140608, 0x3A0C10, 0x7E1E16, 0xD85A20, 0xFFC050)
                faiscas(0xFFE08A, 0xF06020)
            }
        }
    }

    private fun ceu(vararg rampa: Int) {
        for (y in 0 until L) for (x in 0 until L) f(x, y, pontilhado(rampa, 0.08f + y / 34f, x, y))
    }

    private fun clarao(cx: Float, cy: Float, raio: Float, vararg rampa: Int) {
        for (y in 0 until L) for (x in 0 until L) f(x, y, pontilhado(rampa, 1f - hypot(x + 0.5f - cx, y + 0.5f - cy) / raio, x, y))
    }

    private fun faiscas(clara: Int, escura: Int) {
        for (i in 0 until 14) f((i * 23 + 7) % L, (i * 17 + 3) % 33, if (i % 3 == 0) clara else escura)
    }

    private fun nuvem(cx: Float, cy: Float, rx: Float, ry: Float) {
        for (y in 0 until L) for (x in 0 until L) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - cy) / ry
            if (nx * nx + ny * ny < 1f) f(x, y, if (ny < 0.1f) 0xFFFFFF else 0xE0ECF8)
        }
    }

    private fun disco(cx: Float, cy: Float, r: Float, c: Int) {
        for (y in 0 until L) for (x in 0 until L) if (hypot(x + 0.5f - cx, y + 0.5f - cy) < r) f(x, y, c)
    }

    private fun espigas(topo: Int, vararg r: Int) {
        for (x in 0 until L) {
            val t = topo + x * 7 % 3
            for (y in t until L) f(x, y, tom(r, 0.75f - (y - t) / 16f + if (x % 2 == 1) 0.15f else 0f))
            f(x, t - 1, r[if (x % 2 == 1) 2 else 3])
            if (x % 3 == 0) f(x, t - 2, r[2])
        }
    }

    private fun vagalume(x: Int, y: Int) {
        f(x, y, 0xFFF6B0)
        for ((dx, dy) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) f(x + dx, y + dy, 0x9AC060)
    }

    internal companion object {
        const val L = 40
        const val CX = 20f
        private val ESPETOS = intArrayOf(0, 1, 2, 1, 0, 2, 3, 1, 0, 1, 2)

        /** As pontas do cabelo espetado: onde acabam e a meia largura da base. */
        private val PONTAS = listOf(
            Triple(9.4f, 12.6f, 2.4f), Triple(10.6f, 7.6f, 2.8f), Triple(14.4f, 4.2f, 3f), Triple(19f, 2.2f, 3f),
            Triple(24.4f, 3f, 3f), Triple(28.6f, 6.6f, 2.8f), Triple(30.4f, 11.6f, 2.4f),
        )
        val OURO = intArrayOf(0x6E4A0E, 0xB8861C, 0xF0C434, 0xFFEC9C)
        private val VITRAL = intArrayOf(0x3A68B8, 0xC89838, 0x5A3A98, 0xB84858, 0x3A9088, 0xD8B050)
        private val ALMA = intArrayOf(0x0E2A2E, 0x1E4A4E, 0x3A7A80, 0x62A8AC, 0x9CD8D4, 0xE0FFF8)
        private val BAYER = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

        /** O contorno dos retratos: quase preto, como nos desenhados à mão. */
        val CONTORNO = Cor.rgb(0x140E1C)

        /** Só o fundo, para quem não tem corpo de gente. */
        fun fundo(f: Fundo): Imagem = Busto(Aparencia(), null, Semblante(f)).let {
            it.pintarFundo()
            it.fundo
        }

        /** A [figura] na frente do [fundo], com o contorno em volta. */
        fun compor(fundo: Imagem, figura: Imagem, contorno: Int = CONTORNO): Sprite {
            fun tem(x: Int, y: Int) = x in 0 until L && y in 0 until L && figura[x, y] ushr 24 != 0
            val img = Imagem(L, L)
            for (y in 0 until L) for (x in 0 until L) img[x, y] = when {
                tem(x, y) -> figura[x, y]
                tem(x - 1, y) || tem(x + 1, y) || tem(x, y - 1) || tem(x, y + 1) -> contorno
                else -> fundo[x, y]
            }
            return Sprite.de(img)
        }

        fun tom(r: IntArray, v: Float): Int = r[(v.coerceIn(0f, 1f) * (r.size - 1) + 0.5f).toInt().coerceAtMost(r.size - 1)]

        fun pontilhado(r: IntArray, v: Float, x: Int, y: Int): Int {
            val k = v.coerceIn(0f, 0.9999f) * (r.size - 1)
            val i = k.toInt()
            return r[if (k - i > (BAYER[(y and 3) * 4 + (x and 3)] + 0.5f) / 16f) i + 1 else i]
        }

        /** Quatro tons de um pano a partir de uma cor só. */
        fun rampaDe(c: Int): IntArray = intArrayOf(
            mescla(c, 0x0A0614, 0.62f), mescla(c, 0x0A0614, 0.32f), c, mescla(c, 0xFFF4E0, 0.36f),
        )
    }
}

/** [t] de [b] em cima de [a], as duas em 0xRRGGBB. */
internal fun mescla(a: Int, b: Int, t: Float): Int = Cor.misturar(a, b, t) and 0xFFFFFF

/** As cores de uma peça do peito, tiradas do desenho dela: o material de que é feita, o friso e a gema do tier. */
internal class CoresDaRoupa(val cor: IntArray, val friso: IntArray, val gema: IntArray) {
    companion object {
        private val guardadas = HashMap<Pair<Conjunto, Tier>, CoresDaRoupa>()

        fun de(v: Vestido): CoresDaRoupa = guardadas.getOrPut(v.conjunto to v.tier) {
            val porCor = HashMap<Int, MutableList<Int>>()
            val marcas = DesenhosDoHeroi.GEMA_MARCADORA.toSet()
            for (px in v.conjunto.desenho.tronco.sprite.pixels) {
                if (px ushr 24 == 0) continue
                val c = px and 0xFFFFFF
                if (c in marcas) continue
                val maior = maxOf(Cor.vermelho(px), Cor.verde(px), Cor.azul(px))
                val menor = minOf(Cor.vermelho(px), Cor.verde(px), Cor.azul(px))
                if (maior < 36) continue
                porCor.getOrPut(familia(px, maior, menor)) { mutableListOf() } += c
            }
            val familias = porCor.values.sortedByDescending { it.size }
            val total = familias.sumOf { it.size }.coerceAtLeast(1)
            val principal = degraus(familias.first(), 5)
            val outra = familias.drop(1).firstOrNull { it.size * 100 >= total * 7 }
            CoresDaRoupa(principal, if (outra != null) degraus(outra, 4) else degraus(familias.first().map { mescla(it, 0xFFF0C0, 0.4f) }, 4), v.tier.rampa)
        }

        private fun familia(px: Int, maior: Int, menor: Int): Int {
            val croma = maior - menor
            if (croma * 100 < maior * 20) return -1
            val r = Cor.vermelho(px)
            val g = Cor.verde(px)
            val b = Cor.azul(px)
            val h = when (maior) {
                r -> (g - b).toFloat() / croma
                g -> 2f + (b - r).toFloat() / croma
                else -> 4f + (r - g).toFloat() / croma
            }
            return ((h + 6.5f) % 6f).toInt()
        }

        /** [quantos] tons, do escuro ao claro, tirados das [cores] que aparecem no desenho. */
        private fun degraus(cores: List<Int>, quantos: Int): IntArray {
            val ordem = cores.sortedBy { ((it shr 16) and 255) * 3 + ((it shr 8) and 255) * 6 + (it and 255) }
            val r = IntArray(quantos) { ordem[((it + 0.5f) / quantos * ordem.size).toInt().coerceAtMost(ordem.lastIndex)] }
            // Um desenho de poucas cores ainda ganha sombra e brilho.
            r[0] = mescla(r[0], 0x0A0814, 0.3f)
            r[quantos - 1] = mescla(r[quantos - 1], 0xFFFFFF, 0.18f)
            return r
        }
    }
}
