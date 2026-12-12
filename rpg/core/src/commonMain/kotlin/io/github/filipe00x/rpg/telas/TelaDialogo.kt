package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao

/**
 * Fala de um personagem sobre o mapa. Na cena de exemplo é o prólogo: no fim da tarde, a
 * Deusa aparece num feixe de luz sobre o camponês.
 */
class TelaDialogo(
    val mapa: MapaRegiao,
    val heroi: HeroiNoMapa,
    val falante: String,
    val retrato: Sprite,
    val texto: String,
    val capitulo: String,
    val pagina: Int = 0,
    /** Se há mais falas depois deste texto (mostra a seta de "continua" na última página). */
    val haMaisFalas: Boolean = true,
) {
    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    /**
     * Mapa ao entardecer, com o feixe de luz descendo até os pés do herói. O herói é
     * desenhado por último, com as cores normais: é ele que está iluminado.
     */
    private fun cena(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, heroiNaTelaY: Int, topoDoFeixe: Int = y) {
        val cam = Camera.focada(mapa, heroi.pesX, heroi.pesY, largura, altura, largura / 2, heroiNaTelaY)
        VistaDoMapa.desenhar(p, mapa, x, y, largura, altura, cam, heroi = null)
        Efeitos.entardecer(p, x, y, largura, altura)
        val pesX = x + heroi.pesX - cam.esquerda
        val pesY = y + heroi.pesY - cam.topo
        p.recortado(x, y, largura, altura) {
            Efeitos.feixeDeLuz(p, pesX, topoDoFeixe, pesY, 22)
            p.deslocado(x - cam.esquerda, y - cam.topo) { VistaDoMapa.desenharHeroi(p, heroi) }
        }
    }

    private fun paginas(larguraTexto: Int, linhasPorPagina: Int): List<List<String>> =
        Fontes.normal.quebrar(texto, larguraTexto).chunked(linhasPorPagina)

    private fun relogio(p: Pincel, ap: Aparelho) {
        val linhas = 4
        val alturaCaixa = Componentes.alturaDaCaixa(linhas)
        // Retrato no alto; o herói, no feixe de luz logo abaixo; e a caixa de texto na
        // faixa mais larga do círculo.
        val lado = retrato.largura + 6
        val yRetrato = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(lado / 2 + 1) + 1
        val yCaixa = ap.centroY - 6
        val meia = ap.meiaLarguraNaFaixa(yCaixa, yCaixa + alturaCaixa - 1) - 1
        val larguraCaixa = 2 * meia
        val xCaixa = ap.centroX - meia

        cena(p, 0, 0, ap.largura, ap.altura, heroiNaTelaY = yCaixa - 4, topoDoFeixe = yRetrato + lado)
        Componentes.retrato(p, ap.centroX - lado / 2, yRetrato, retrato)

        val todas = paginas(larguraCaixa - 12, linhas)
        val atual = todas.getOrElse(pagina) { emptyList() }
        Componentes.caixaDeTexto(
            p, xCaixa, yCaixa, larguraCaixa, atual, linhas,
            nome = falante, continua = pagina < todas.lastIndex || haMaisFalas,
        )
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val cena = ap.alturaDaCenaNoCelular
        p.retangulo(0, 0, w, topo, Paleta.PRETO)
        cena(p, 0, topo, w, cena, heroiNaTelaY = cena * 62 / 100)

        val yPainel = topo + cena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 7

        Componentes.retrato(p, 6, y, retrato)
        val xNome = 6 + retrato.largura + 6 + 8
        p.texto(falante, xNome, y + 8, Paleta.DESTAQUE)
        p.texto(capitulo, xNome, y + 21, Paleta.TEXTO_APAGADO)
        y += retrato.largura + 6 + 12

        val linhas = 5
        val larguraCaixa = w - 12
        val todas = paginas(larguraCaixa - 12, linhas)
        val atual = todas.getOrElse(pagina) { emptyList() }
        val altura = Componentes.caixaDeTexto(
            p, 6, y, larguraCaixa, atual, linhas,
            nome = null, continua = pagina < todas.lastIndex || haMaisFalas,
        )
        y += altura + 8
        p.textoCentro("Toque para continuar", w / 2, y, Paleta.TEXTO_APAGADO)
    }
}
