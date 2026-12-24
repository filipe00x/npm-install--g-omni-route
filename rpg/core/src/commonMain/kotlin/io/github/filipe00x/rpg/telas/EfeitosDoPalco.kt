package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Elenco
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Personagens
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.Lume
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// O que as marcações de todas as regiões usam: os figurantes e os efeitos que se repetem de uma cena para outra.

/** Quem passa pelas cenas sem nome nem fala. */
internal object Figurantes {
    val JAVALI: Desenho = Palco.de(Personagens.JAVALI)
    val ESPANTALHO: Desenho = Palco.de(Personagens.ESPANTALHO)
    val DIABRETE: Desenho = Palco.de(Personagens.DIABRETE_NA_LUTA)
    val BONECO: Desenho = Palco.de(Personagens.BONECO)

    val GALINHA: Desenho = { p, x, y, direcao, quadro, tinta ->
        val s = if (quadro % 2 == 0) VidaDoMapa.GALINHA else VidaDoMapa.GALINHA_CORRENDO
        p.sprite(s, x - s.largura / 2, y - s.altura + 1 - quadro % 2, espelhar = direcao == Direcao.ESQUERDA, tinta = tinta)
    }
}

/** Alguém do elenco como figurante, sem nome na cena. */
internal fun gente(quem: Personagem): Desenho = Palco.de(Elenco.de(quem)!!, null)

/** Quem dança pula sem parar, um depois do outro. */
internal fun Palco.danca(vararg quem: EmCena) {
    for ((i, e) in quem.withIndex()) {
        e.pular(2, 5f)
        e.olharPara(if ((t.toInt() + i) % 2 == 0) e.x + 20f else e.x - 20f, e.y)
    }
    depois(0.9f) { danca(*quem) }
}

/** A estrela de uma pancada seca. */
internal fun Palco.pancada(dc: Float, dl: Float) {
    val (x, y) = ponto(dc, dl)
    efeito(CamadaDoPalco.LUZ, 0.5f) { p, t ->
        val k = Cinema.fase(t, 0f, 0.3f)
        for (i in 0 until 8) {
            val a = i * Cinema.VOLTA / 8f + 0.3f
            val r0 = 4f + 12f * k
            val r1 = 4f + 20f * Cinema.suave(k)
            p.linha((x + cos(a) * r0).roundToInt(), (y + sin(a) * r0).roundToInt(), (x + cos(a) * r1).roundToInt(), (y + sin(a) * r1).roundToInt(), if (i % 2 == 0) Paleta.BRANCO else Cinema.OURO[3])
        }
        if (t < 0.12f) p.circuloCheio(x, y, 6, Paleta.BRANCO)
        Cinema.faiscas(p, t, x, y, 14, 26f, Cinema.OURO, semente = 31)
    }
}

/** Fogo e fagulhas de quem chega do meio das chamas. */
internal fun Palco.explosaoDeBrasa(dc: Float, dl: Float) {
    val (x, y) = ponto(dc, dl)
    efeito(CamadaDoPalco.LUZ, 1.1f) { p, t ->
        Cinema.brilho(p, x.toFloat(), y - 14f, 26f * Cinema.suave(Cinema.fase(t, 0f, 0.2f)), Fogo.CORES[2], 0.9f * (1f - Cinema.fase(t, 0.15f, 0.6f)))
        Cinema.onda(p, t, 0f, 0.5f, x, y - 12, 34f, 0.7f, 3f, Fogo.CORES[3])
        Cinema.faiscas(p, t, x, y - 14, 26, 34f, Fogo.CORES, semente = 3)
    }
}

/** O círculo de chamas em volta de quem ficou preso em ([dc], [dl]). */
internal fun Palco.cercaDeFogo(dc: Float, dl: Float) {
    val (x, y) = ponto(dc, dl)
    for (i in 0 until 9) {
        val a = i * Cinema.VOLTA / 9f
        val fx = x + (cos(a) * 15f).roundToInt()
        val fy = y + (sin(a) * 6f).roundToInt()
        // Na frente, o fogo é baixo: o rosto de quem pede socorro fica à vista.
        val alto = if (sin(a) > 0f) 7f else 15f
        efeito(CamadaDoPalco.MEIO, 60f, dl + sin(a) * 6f / 16f + (if (sin(a) > 0f) 0.3f else -0.2f)) { p, t ->
            Fogo.labareda(p, fx, fy, alto * Cinema.suave(Cinema.fase(t, 0f, 0.4f)), t, i * 7)
        }
    }
    luzes += Lume(x, y - 8, Fogo.CORES[2], 30)
}

/** A Marca da Aurora na mão do herói, que pisca como uma estrela. */
internal fun Palco.marcaNaMao(segundos: Float) {
    efeito(CamadaDoPalco.LUZ, segundos) { p, t ->
        val k = Cinema.suave(Cinema.fase(t, 0f, 0.5f)) * (1f - Cinema.fase(t, segundos - 0.5f, segundos))
        val x = heroi.x.roundToInt() - 5
        val y = (heroi.y - heroi.altura).roundToInt() - 8
        val pulso = 0.6f + 0.4f * sin(t * 4f)
        Cinema.brilho(p, x.toFloat(), y.toFloat(), 9f * k * (0.8f + 0.2f * pulso), Cinema.OURO[3], 0.75f * k)
        Cinema.estrela(p, x, y, if (pulso > 0.75f) 3 else 2, Cinema.OURO[3])
    }
}

/** Os vagalumes dourados que sobem do trigal: os olhos da Senhora. */
internal fun Palco.vagalumesDourados(dc: Float, dl: Float, largura: Float, quantos: Int) {
    val (x0, y0) = ponto(dc, dl)
    efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
        for (i in 0 until quantos) {
            val vida = 4f + 3f * Cinema.sorte(i, 51)
            val k = (t / vida + Cinema.sorte(i, 52)) % 1f
            val nasceu = Cinema.fase(t, 0f, 1.5f + Cinema.sorte(i, 53))
            val x = x0 + ((Cinema.sorte(i, 54) - 0.5f) * 2f * largura + sin(t * 1.3f + i * 2f) * 6f).roundToInt()
            val y = y0 + 14 - (k * 92f).roundToInt()
            val a = nasceu * sin(k * PI.toFloat()) * (0.65f + 0.35f * sin(t * 5f + i * 1.7f))
            if (a <= 0.03f) continue
            val perto = Cinema.sorte(i, 55) > 0.62f
            Cinema.brilho(p, x + 0.5f, y + 0.5f, if (perto) 7f else 4.5f, Cinema.OURO[2], 0.62f * a)
            p.ponto(x, y, Cor.comAlfa(Cinema.OURO[4], (255 * a).toInt()))
            p.ponto(x + 1, y, Cor.comAlfa(Cinema.OURO[3], (200 * a).toInt()))
            if (perto) {
                // Os mais perto têm as asinhas acesas.
                p.ponto(x, y + 1, Cor.comAlfa(Cinema.OURO[3], (220 * a).toInt()))
                p.ponto(x + 1, y + 1, Cor.comAlfa(Cinema.OURO[2], (180 * a).toInt()))
                p.ponto(x, y - 1, Cor.comAlfa(Cinema.OURO[3], (130 * a).toInt()))
                p.ponto(x - 1, y, Cor.comAlfa(Cinema.OURO[3], (130 * a).toInt()))
            }
        }
    }
}

/** Dois vagalumes dourados parados no escuro, um do lado do outro, que piscam juntos. Eles somem se a [forca] cai a zero. */
internal fun Palco.doisVagalumes(dc: Float, dl: Float, forca: () -> Float = { 1f }) {
    val (x, y) = ponto(dc, dl)
    efeito(CamadaDoPalco.LUZ, 600f) { p, t ->
        val pisca = t % 3.4f
        if (pisca in 2.9f..3.05f) return@efeito
        val a = Cinema.fase(t, 0f, 1.2f) * forca()
        for (lado in intArrayOf(-4, 4)) {
            Cinema.brilho(p, x + lado + 0.5f, y + 0.5f, 5f, Cinema.OURO[2], 0.7f * a)
            p.linhaH(x + lado - 1, y, 3, Cor.comAlfa(Cinema.OURO[4], (255 * a).toInt()))
        }
    }
}

internal fun poeiraDoBaque(p: Pincel, x: Int, y: Int, t: Float) {
    if (t > 0.6f) return
    val k = Cinema.suave(t / 0.6f)
    for (i in 0 until 14) {
        val lado = if (i % 2 == 0) 1 else -1
        val px = x + lado * (6 + (Cinema.sorte(i, 1) * 16f * k)).roundToInt()
        val py = y - (Cinema.sorte(i, 2) * 6f * k).roundToInt()
        p.circuloCheio(px, py, 1 + (2 * (1f - k)).toInt(), Cor.comAlfa(Cor.rgb(0xD8C8A0), (190 * (1f - k)).toInt()))
    }
}

/** O verde das folhas do carvalho e as cores das pétalas de uma festa. */
internal val FOLHAS = intArrayOf(Cor.rgb(0x58A048), Cor.rgb(0x88C858), Cor.rgb(0xC8B048), Cor.rgb(0x387838))
internal val PETALAS = intArrayOf(Cor.rgb(0xF8B8D0), Cor.rgb(0xFFF0F4), Cor.rgb(0xF888A8), Cor.rgb(0xFFE8A0))

/** O que cai do alto rodando devagar: as folhas que o carvalho solta quando fala, as pétalas que a praça joga. */
internal fun Palco.folhasCaindo(segundos: Float, cores: IntArray = FOLHAS) {
    val cx = origemX.roundToInt()
    val cy = origemY.roundToInt()
    efeito(CamadaDoPalco.LUZ, segundos) { p, t ->
        for (i in 0 until 26) {
            val vida = 3f + 2f * Cinema.sorte(i, 81)
            val k = (t / vida + Cinema.sorte(i, 82)) % 1f
            if (t / vida + Cinema.sorte(i, 82) < 1f && Cinema.sorte(i, 82) > 0.4f) continue
            val x = cx + ((Cinema.sorte(i, 83) - 0.5f) * 150f + sin(k * 11f + i) * 8f).roundToInt()
            val y = cy - 92 + (k * 108f).roundToInt()
            val vira = (k * 14f + i).toInt() % 2 == 0
            val cor = cores[i % cores.size]
            p.ponto(x, y, cor)
            if (vira) p.ponto(x + 1, y, cor) else p.ponto(x, y + 1, cor)
            if (vira) p.ponto(x - 1, y - 1, Cor.misturar(cor, Paleta.PRETO, 0.3f))
        }
    }
}
