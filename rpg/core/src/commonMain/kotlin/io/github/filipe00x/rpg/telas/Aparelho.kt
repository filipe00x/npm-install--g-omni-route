package io.github.filipe00x.rpg.telas

import kotlin.math.sqrt

/**
 * A tela em que o jogo roda. O jogo desenha em [largura]×[altura] pixels "lógicos" e a
 * plataforma amplia cada um em [escala]×[escala] pixels reais, sem suavizar. Sobra de
 * divisão (quando a tela não é múltipla da escala) vira uma borda preta em volta.
 *
 * A luta tem duas camadas: o **mundo** (o mapa, os monstros e os efeitos), desenhado com os pixels
 * menores, ampliados só [escalaDoMundo] vezes, para a câmera mostrar mais terreno; e a **interface**
 * por cima, transparente, na [escala] de sempre.
 */
class Aparelho private constructor(
    val nome: String,
    val redondo: Boolean,
    /** O tamanho da tela em pixels reais. */
    val larguraPx: Int,
    val alturaPx: Int,
    val largura: Int,
    val altura: Int,
    val escala: Int,
    /** Faixa de cima coberta pela barra de status do celular, em pixels lógicos. */
    val margemTopo: Int,
    /** Faixa de baixo coberta pela barra de gestos do celular, em pixels lógicos. */
    val margemBase: Int,
) {
    val centroX get() = largura / 2
    val centroY get() = altura / 2

    /** A borda preta da sobra, em pixels reais, à esquerda e em cima. */
    val sobraX get() = (larguraPx - largura * escala) / 2
    val sobraY get() = (alturaPx - altura * escala) / 2

    /**
     * Quantas vezes o mundo da luta é ampliado: uma a menos que a interface. No relógio de 44 mm, o
     * mundo tem 240×240 pixels (15 tiles de lado), em vez dos 160 da interface; no celular de 1080 px de
     * largura, 270 pixels de largura em vez de 216.
     */
    val escalaDoMundo get() = maxOf(1, escala - 1)

    /** O mundo cobre a tela inteira, a partir do canto de cima à esquerda (o último pixel pode sobrar). */
    val larguraDoMundo get() = (larguraPx + escalaDoMundo - 1) / escalaDoMundo
    val alturaDoMundo get() = (alturaPx + escalaDoMundo - 1) / escalaDoMundo

    /** Converte uma coordenada da interface para o mundo (o pixel do mundo embaixo do começo dela). */
    fun xNoMundo(x: Int) = (sobraX + x * escala).floorDiv(escalaDoMundo)
    fun yNoMundo(y: Int) = (sobraY + y * escala).floorDiv(escalaDoMundo)

    /** Converte uma coordenada do mundo para a interface. */
    fun xNaTela(xMundo: Int) = (xMundo * escalaDoMundo - sobraX).floorDiv(escala)
    fun yNaTela(yMundo: Int) = (yMundo * escalaDoMundo - sobraY).floorDiv(escala)

    /**
     * Metade da largura que aparece na linha de pixels [y]. Na tela redonda é a distância
     * do centro até a borda do círculo; na retangular, metade da largura toda.
     */
    fun meiaLarguraVisivel(y: Int): Int {
        if (!redondo) return largura / 2
        val r = largura / 2f
        val dy = y + 0.5f - altura / 2f
        val q = r * r - dy * dy
        return if (q <= 0f) 0 else sqrt(q).toInt()
    }

    /** O menor valor de [meiaLarguraVisivel] entre as linhas [y0] e [y1] (inclusive). */
    fun meiaLarguraNaFaixa(y0: Int, y1: Int): Int = (y0..y1).minOf { meiaLarguraVisivel(it) }

    /**
     * Última linha (de cima para baixo) em que a tela redonda ainda tem [meiaLargura]
     * pixels de cada lado do centro.
     */
    fun ultimaLinhaComMeiaLargura(meiaLargura: Int): Int {
        val r = largura / 2f
        val dy = sqrt((r * r - meiaLargura.toFloat() * meiaLargura).coerceAtLeast(0f))
        return (altura / 2f + dy - 0.5f).toInt()
    }

    /**
     * No celular: altura da cena de cima (mapa ou batalha). O painel de baixo precisa de
     * [PAINEL_CELULAR] pixels; a cena fica com o resto, até 6/5 da largura.
     */
    val alturaDaCenaNoCelular: Int
        get() = minOf(largura * 6 / 5, altura - margemTopo - margemBase - PAINEL_CELULAR)

    override fun toString() = "$nome: ${largura}×$altura × $escala"

    companion object {
        /** Altura do painel de baixo no celular, igual em todas as telas. */
        const val PAINEL_CELULAR = 206

        /**
         * Relógio redondo de [diametroPx] pixels. O Galaxy Watch8 de 44 mm (480 px) fica com
         * 160×160 lógicos; o de 40 mm (438 px), com 146×146.
         */
        fun relogio(diametroPx: Int, nome: String = "Relógio $diametroPx px"): Aparelho {
            val escala = maxOf(1, diametroPx / 128)
            val lado = diametroPx / escala
            return Aparelho(nome, redondo = true, diametroPx, diametroPx, lado, lado, escala, margemTopo = 0, margemBase = 0)
        }

        /**
         * Celular em pé, de [larguraPx]×[alturaPx]. Um de 1080×2400 fica com 216×480 lógicos
         * (escala 5). As margens são as barras do sistema, em pixels reais.
         */
        fun celular(
            larguraPx: Int,
            alturaPx: Int,
            barraDeStatusPx: Int = 0,
            barraDeGestosPx: Int = 0,
            nome: String = "Celular $larguraPx×$alturaPx",
        ): Aparelho {
            val escala = maxOf(1, larguraPx / 200)
            fun emLogicos(px: Int) = (px + escala - 1) / escala
            return Aparelho(
                nome, redondo = false, larguraPx, alturaPx, larguraPx / escala, alturaPx / escala, escala,
                margemTopo = emLogicos(barraDeStatusPx), margemBase = emLogicos(barraDeGestosPx),
            )
        }
    }
}
