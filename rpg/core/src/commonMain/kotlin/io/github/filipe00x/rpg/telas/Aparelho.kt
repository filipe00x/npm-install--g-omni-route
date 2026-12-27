package io.github.filipe00x.rpg.telas

import kotlin.math.sqrt

/**
 * A tela em que o jogo roda. O jogo desenha em [largura]×[altura] pixels "lógicos" e a
 * plataforma amplia cada um em [escala]×[escala] pixels reais, sem suavizar. Sobra de
 * divisão (quando a tela não é múltipla da escala) vira uma borda preta em volta.
 *
 * O mapa e a luta têm duas camadas: o **mundo** (o mapa, os monstros e os efeitos), numa imagem só dele, e a
 * **interface** por cima, transparente, na [escala] de sempre. No mapa do relógio, os pixels do mundo são menores
 * ([escalaDoMundo]), para a câmera mostrar mais terreno; no do celular, são do tamanho dos da interface. Na luta do
 * celular eles são maiores ([escalaDaLuta]): a câmera chega perto, e a arena enche a largura da tela.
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
     * Quantas vezes o mapa é ampliado. No relógio, uma a menos que a interface: no de 44 mm, o mundo tem 240×240 pixels
     * (15 tiles de lado), em vez dos 160 da interface. No celular, as mesmas da interface e das cenas: um pixel do mapa tem o
     * tamanho de um das letras, e num de 1080 px de largura cabem 13 tiles e meio de lado a lado.
     */
    val escalaDoMundo get() = if (redondo) maxOf(1, escala - 1) else escala

    /**
     * Quantas vezes o mundo é ampliado na luta. No relógio, como no mapa: a zona já enche o círculo. No celular,
     * o máximo que ainda deixa a zona inteira à vista ([LARGURA_DA_LUTA] pixels de lado a lado e [ALTURA_DA_LUTA]
     * entre o alvo e o painel): num de 1080×2400, 7 vezes, e quem luta fica quase duas vezes maior que no mapa.
     */
    val escalaDaLuta: Int = if (redondo) escalaDoMundo else {
        val livre = (altura - margemTopo - margemBase - PAINEL_DA_LUTA - TOPO_DA_LUTA) * escala
        maxOf(1, minOf(larguraPx / LARGURA_DA_LUTA, livre / ALTURA_DA_LUTA))
    }

    /** O mundo cobre a tela inteira, a partir do canto de cima à esquerda (o último pixel pode sobrar). */
    val larguraDoMundo get() = larguraEm(escalaDoMundo)
    val alturaDoMundo get() = alturaEm(escalaDoMundo)

    /** O tamanho da camada do mundo ampliada [em] vezes. */
    fun larguraEm(em: Int) = (larguraPx + em - 1) / em
    fun alturaEm(em: Int) = (alturaPx + em - 1) / em

    /** Converte uma coordenada da interface para o mundo ampliado [em] vezes (o pixel dele embaixo do começo dela). */
    fun xNoMundo(x: Int, em: Int = escalaDoMundo) = (sobraX + x * escala).floorDiv(em)
    fun yNoMundo(y: Int, em: Int = escalaDoMundo) = (sobraY + y * escala).floorDiv(em)

    /** Converte uma coordenada do mundo ampliado [em] vezes para a interface. */
    fun xNaTela(xMundo: Int, em: Int = escalaDoMundo) = (xMundo * em - sobraX).floorDiv(escala)
    fun yNaTela(yMundo: Int, em: Int = escalaDoMundo) = (yMundo * em - sobraY).floorDiv(escala)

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

        /** O que a câmera da luta tem de mostrar no celular, em pixels do mundo: a zona, com quem está na beira dela. */
        const val LARGURA_DA_LUTA = 152
        const val ALTURA_DA_LUTA = 130

        /** No celular, a faixa de cima da luta que o alvo e a pausa ocupam, em pixels lógicos. */
        const val TOPO_DA_LUTA = 34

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
