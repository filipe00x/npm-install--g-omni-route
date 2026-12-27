package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.FigurasDosChefes
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.reduzido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.Lume
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O Diabolus em cena, com o dobro da altura de gente: a capa ondula, os olhos ardem, e um fogo quase preto sobe das
 * costas dele. Nada nele é dourado de luz: o fogo dele vai do preto ao vermelho.
 */
internal object ReiDemonio {
    /** Quantas vezes ele é menor aqui do que no desenho de corpo inteiro. */
    private const val FATOR = 2.6f

    /** Dos pés ao alto da coroa, em pixels. */
    const val ALTURA = 46

    val FOGO = intArrayOf(Cor.rgb(0x14040E), Cor.rgb(0x480818), Cor.rgb(0x9C1424), Cor.rgb(0xE4382C), Cor.rgb(0xFF9868))

    private val corpo: Sprite by lazy { reduzido(FigurasDosChefes.de(Chefe.DIABOLUS).sprite, FATOR, Cor.rgb(0x08040C)) }

    /** Os olhos, no desenho reduzido. */
    private val olhos: List<Pair<Int, Int>> by lazy {
        val peca = FigurasDosChefes.de(Chefe.DIABOLUS)
        val o = FigurasDosChefes.olhos(Chefe.DIABOLUS)
        (o.indices step 2).map { ((o[it] - peca.x) / FATOR).toInt() + 1 to ((o[it + 1] - peca.y) / FATOR).toInt() + 1 }.distinct()
    }

    /** Ele olha sempre de frente: quem se vira é quem está em volta. */
    val DESENHO: Desenho = { p, x, y, _, quadro, tinta -> desenhar(p, x, y, quadro / EmCena.QUADROS_POR_SEGUNDO, tinta) }

    private fun desenhar(p: Pincel, x: Int, y: Int, t: Float, tinta: Int?) {
        val s = corpo
        val x0 = x - s.largura / 2
        val y0 = y - s.altura + 2
        if (tinta == null) for (i in 0 until 7) {
            // As chamas das costas: as do meio são as mais altas.
            val lado = i - 3
            Fogo.labareda(p, x + lado * 5, y - 7 - (3 - abs(lado)) * 5, 17f - abs(lado) * 1.5f, t * 0.8f, i * 11 + 3, FOGO)
        }
        val ombros = s.altura * 34 / 100
        val meio = s.largura / 2
        for (sy in 0 until s.altura) {
            val solto = ((sy - ombros).toFloat() / (s.altura - ombros)).coerceIn(0f, 1f)
            for (dx in -2 until s.largura + 2) {
                // As beiras da capa vão e vêm; o corpo, no meio, não sai do lugar.
                val beira = ((abs(dx - meio) - 6) / 9f).coerceIn(0f, 1f)
                val sx = dx - (sin(t * 3.4f - sy * 0.2f + if (dx < meio) 0f else 1.4f) * 1.7f * beira * solto).roundToInt()
                if (sx !in 0 until s.largura) continue
                val c = s[sx, sy]
                if (c ushr 24 != 0) p.ponto(x0 + dx, y0 + sy, tinta ?: c)
            }
        }
        if (tinta != null) return
        val brasa = 0.6f + 0.4f * sin(t * 2.6f)
        for ((ox, oy) in olhos) p.ponto(x0 + ox, y0 + oy, Cor.misturar(FOGO[3], Cor.rgb(0xFFE0C8), brasa))
        for (i in 0 until 9) {
            val f = (t * (0.3f + 0.25f * Cinema.sorte(i, 171)) + Cinema.sorte(i, 172)) % 1f
            val px = x + ((Cinema.sorte(i, 173) - 0.5f) * 34f + sin(t * 2f + i) * 2f).roundToInt()
            p.ponto(px, y - 12 - (f * 44f).roundToInt(), Cor.comAlfa(FOGO[if (i % 3 == 0) 4 else 3], (230 * (1f - f)).toInt()))
        }
    }
}

/**
 * O Rei Demônio cai do céu no lugar dele: uma sombra cresce no chão, um risco vermelho desce, e o chão racha. Quem
 * estiver por perto leva o tranco.
 */
internal fun Palco.oReiDesce() {
    val rei = ator(Personagem.DIABOLUS) ?: return
    rei.por(rei.lugarX, rei.lugarY)
    rei.visivel = false
    val x = rei.lugarX.roundToInt()
    val y = rei.lugarY.roundToInt()
    efeito(CamadaDoPalco.CHAO, QUEDA) { p, t ->
        val k = Cinema.fase(t, 0f, QUEDA)
        p.elipseCheia(x, y, (4 + 13 * k).roundToInt(), (1 + 5 * k).roundToInt(), Cor.comAlfa(Paleta.PRETO, (90 + 130 * k).toInt()))
    }
    efeito(CamadaDoPalco.LUZ, QUEDA + 0.3f) { p, t ->
        // O risco: chega um instante antes dele e se desfaz depois.
        val k = Cinema.fase(t, QUEDA - 0.18f, QUEDA - 0.02f)
        val some = 1f - Cinema.fase(t, QUEDA, QUEDA + 0.3f)
        if (k > 0f) Cinema.coluna(p, x, y - 260, y - ((1f - k) * 200f).toInt(), 11f * some, t, ReiDemonio.FOGO, 0.9f * some)
    }
    depois(QUEDA - 0.14f) {
        rei.visivel = true
        rei.alto(150f)
        rei.alto(0f, 0.14f)
    }
    depois(QUEDA) {
        tranco(8f, 0.7f)
        vibra(170)
        clarao.por(0.7f)
        clarao.ir(0f, 0.35f)
        rachaduras(x, y)
        ondaEscura(x, y, 1f)
        luzes += Lume(x, y - 20, ReiDemonio.FOGO[3], 46)
    }
}

/** Segundos entre a sombra aparecer e o Rei Demônio pisar no chão. */
private const val QUEDA = 1.05f

/** As fendas que se abrem no chão em volta de ([x], [y]), com brasa dentro, que esfria devagar e não apaga. */
private fun Palco.rachaduras(x: Int, y: Int) {
    efeito(CamadaDoPalco.CHAO, 600f) { p, t ->
        val k = Cinema.suave(Cinema.fase(t, 0f, 0.22f))
        val calor = 0.35f + 0.65f * (1f - Cinema.fase(t, 0.6f, 4f)) + 0.12f * sin(t * 3f)
        for (i in 0 until 10) {
            val rumo = i * Cinema.VOLTA / 10f + (Cinema.sorte(i, 181) - 0.5f) * 0.5f
            var px = x
            var py = y
            val pedacos = 4 + (Cinema.sorte(i, 182) * 4f).toInt()
            for (j in 1..pedacos) {
                val r = j * (4.5f + 2.5f * Cinema.sorte(i * 9 + j, 183)) * k
                val a = rumo + (Cinema.sorte(i * 9 + j, 184) - 0.5f) * 0.7f
                val nx = x + (cos(a) * r).roundToInt()
                val ny = y + (sin(a) * r * 0.46f).roundToInt()
                p.linha(px, py, nx, ny, Cor.rgb(0x0C0408))
                if (j < pedacos - 1) {
                    p.linha(px, py + 1, nx, ny + 1, Cor.rgb(0x1C0810))
                    p.linha(px, py, nx, ny, Cor.comAlfa(ReiDemonio.FOGO[if (j < 3) 4 else 3], (255 * calor.coerceIn(0f, 1f)).toInt()))
                }
                px = nx
                py = ny
            }
        }
    }
}

/** A força dele varre o chão: anéis escuros, pedras no ar e poeira. [forca] 1 é a da chegada. */
internal fun Palco.ondaEscura(x: Int, y: Int, forca: Float) {
    val pedra = intArrayOf(Cor.rgb(0x302830), Cor.rgb(0x4C4450), Cor.rgb(0x746C78), Cor.rgb(0x9C94A0), Cor.rgb(0xC8C0C8))
    efeito(CamadaDoPalco.LUZ, 1.6f) { p, t ->
        for (k in 0 until 3) Cinema.onda(p, t, k * 0.1f, 0.6f, x, y, (56f + 34f * k) * forca, 0.42f, 4f - k, ReiDemonio.FOGO[4 - k])
        Cinema.brilho(p, x.toFloat(), y - 16f, 40f * forca, ReiDemonio.FOGO[3], 0.8f * (1f - Cinema.fase(t, 0f, 0.5f)))
        Cinema.faiscas(p, t, x, y - 4, (34 * forca).toInt(), 62f * forca, pedra, semente = 17, peso = 190f)
        Cinema.faiscas(p, t, x, y - 14, (30 * forca).toInt(), 70f * forca, ReiDemonio.FOGO, semente = 23, peso = 30f)
        poeiraDoBaque(p, x, y, t * 0.7f)
    }
}

/** Os raios do céu que ele escureceu: [quantos], com um clarão curto e fraco em cada um. */
internal fun Palco.raiosDoEclipse(quantos: Int, espera: Float = 0.5f) {
    if (quantos <= 0) return
    depois(espera) {
        val (hx, hy) = ponto(0f, 0f)
        val i = quantos * 7
        val x = hx + ((Cinema.sorte(i, 191) - 0.5f) * 170f).roundToInt()
        // Com o tempo parado, o céu também para.
        if (parado.valor <= 0.3f) {
            efeito(CamadaDoPalco.LUZ, 0.34f) { p, t ->
                val some = 1f - Cinema.fase(t, 0.12f, 0.34f)
                if (some > 0.3f || (t * 30f).toInt() % 2 == 0) {
                    Cinema.relampago(p, x + 14, hy - 220, x, hy - 58 - i % 23, i + (t * 16f).toInt(), Cor.comAlfa(Cor.rgb(0xD04068), (230 * some).toInt()), Cor.comAlfa(Cor.rgb(0xFFD8E0), (255 * some).toInt()))
                }
            }
            clarao.por(0.24f)
            clarao.ir(0f, 0.28f)
        }
        raiosDoEclipse(quantos - 1, 1.9f + 1.6f * Cinema.sorte(i, 192))
    }
}

/** Os doze selos que o mantêm vivo giram em volta dele: doze brasas, uma de cada vez, e depois todas juntas. */
internal fun Palco.osSelosEmVolta(segundos: Float) {
    val rei = ator(Personagem.DIABOLUS) ?: return
    efeito(CamadaDoPalco.LUZ, segundos) { p, t ->
        val some = 1f - Cinema.fase(t, segundos - 0.6f, segundos)
        for (i in 0 until 12) {
            val nasce = Cinema.suave(Cinema.fase(t, 0.1f + i * 0.07f, 0.4f + i * 0.07f)) * some
            if (nasce <= 0.02f) continue
            val a = i * Cinema.VOLTA / 12f + t * 1.1f
            val x = rei.x + cos(a) * 27f * nasce
            val y = rei.y - 25f + sin(a) * 9f
            // Os que passam por trás dele ficam mais apagados.
            val forca = nasce * if (sin(a) < 0f) 0.45f else 1f
            Cinema.brilho(p, x, y, 6f, ReiDemonio.FOGO[3], 0.7f * forca)
            Cinema.estrela(p, x.roundToInt(), y.roundToInt(), if (i % 3 == 0) 2 else 1, Cor.comAlfa(ReiDemonio.FOGO[3], (255 * forca).toInt()), Cor.comAlfa(ReiDemonio.FOGO[4], (255 * forca).toInt()))
        }
    }
}

/** A lança do Piaro na mão dele: uma lança de gente, com a fita vermelha, presa no fogo preto há quarenta e cinco anos. */
internal fun Palco.aLancaDoPiaro() {
    val rei = ator(Personagem.DIABOLUS) ?: return
    val aco = intArrayOf(Cor.rgb(0x586078), Cor.rgb(0x98A4B8), Cor.rgb(0xE8F0F8))
    efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
        val x = rei.x.roundToInt() + 21
        val pe = rei.y.roundToInt() - 1
        val alto = 54
        val k = Cinema.suave(Cinema.fase(t, 0.2f, 0.9f))
        Cinema.brilho(p, x + 0.5f, pe - alto * k * 0.5f, 20f * k, ReiDemonio.FOGO[2], 0.6f)
        for (i in 0 until 4) Fogo.labareda(p, x - 1 + i % 2 * 3, pe - i * 9, 11f * k, t * 0.8f, i * 13, ReiDemonio.FOGO)
        for (j in 0 until (alto * k).toInt()) {
            val y = pe - j
            when {
                j < 40 -> {
                    p.ponto(x, y, Cor.rgb(if (j % 9 == 0) 0x4A3020 else 0x8A5C38))
                    p.ponto(x + 1, y, Cor.rgb(0x5C3C24))
                }
                else -> {
                    // A ponta: larga embaixo, fina em cima.
                    val meia = if (j < 43) 1 else ((alto - j) * 3 / 11).coerceIn(0, 3)
                    for (d in -meia..meia + 1) p.ponto(x + d, y, if (d <= -meia || d >= meia + 1) aco[0] else if (d <= 0) aco[2] else aco[1])
                }
            }
        }
        // A fita que o Piaro amarrou, que ainda balança.
        if (k >= 0.8f) for (j in 0 until 9) {
            val fx = x - 1 - j
            val fy = pe - 39 + (j * 0.5f + sin(t * 4f + j * 0.6f) * 1.4f).roundToInt()
            p.ponto(fx, fy, Cor.rgb(0xD83848))
            p.ponto(fx, fy + 1, Cor.rgb(0x8C1C30))
        }
        if (t < 1.2f) Cinema.faiscas(p, t - 0.3f, x, pe - 46, 18, 26f, aco.let { intArrayOf(it[0], it[0], it[1], it[2], it[2]) }, semente = 41, peso = 20f)
    }
}
