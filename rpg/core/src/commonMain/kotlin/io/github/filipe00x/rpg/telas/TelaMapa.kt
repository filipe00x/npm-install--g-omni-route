package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.Lugar
import io.github.filipe00x.rpg.mundo.MapaRegiao

/**
 * Mapa da região. No relógio, a coroa troca o lugar escolhido e um toque leva o herói até lá.
 * No celular, os lugares viram botões no painel de baixo.
 */
class TelaMapa(
    val mapa: MapaRegiao,
    val heroi: HeroiNoMapa,
    val ficha: Ficha,
    val selecionado: Int,
) {
    private val lugar: Lugar get() = mapa.lugares[selecionado]

    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    private fun camera(ap: Aparelho, largura: Int, altura: Int, telaY: Int) = Camera.focada(
        mapa,
        focoX = lugar.coluna * TILE + TILE / 2,
        focoY = lugar.linha * TILE + TILE / 2,
        largura = largura, altura = altura,
        telaX = largura / 2, telaY = telaY,
    )

    /** Os balões dos lugares; tocar num deles o escolhe ([Toque.Opcao]). */
    private fun marcadores(p: Pincel) {
        for ((i, l) in mapa.lugares.withIndex()) {
            if (i != selecionado) VistaDoMapa.marcador(p, l, selecionado = false)
            p.alvo(l.marcadorColuna * TILE - 2, (l.marcadorLinha - 1) * TILE, TILE + 4, 2 * TILE, Toque.Opcao(i))
        }
        VistaDoMapa.marcador(p, lugar, selecionado = true)
    }

    private fun relogio(p: Pincel, ap: Aparelho) {
        val cam = camera(ap, ap.largura, ap.altura, telaY = ap.altura * 47 / 100)
        VistaDoMapa.desenhar(p, mapa, 0, 0, ap.largura, ap.altura, cam, heroi, ::marcadores)

        // Nome da região no alto.
        val fonte = Fontes.normal
        val larguraTitulo = fonte.largura(mapa.nome) + 14
        val alturaTitulo = 15
        val yTitulo = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(larguraTitulo / 2 + 2)
        Interface.janela(p, ap.centroX - larguraTitulo / 2, yTitulo, larguraTitulo, alturaTitulo)
        p.textoCentro(mapa.nome, ap.centroX, yTitulo + 2, Paleta.TEXTO)
        // No relógio, o nome da região abre o menu.
        p.alvo(ap.centroX - larguraTitulo / 2, yTitulo - 3, larguraTitulo, alturaTitulo + 5, Toque.Menu)

        // Lugar escolhido, o mais embaixo que couber no círculo.
        val largura = maxOf(fonte.largura(lugar.nome), fonte.largura(lugar.resumo)) + 16
        val altura = 26
        val base = minOf(ap.ultimaLinhaComMeiaLargura(largura / 2 + 2), ap.altura - 13)
        val x = ap.centroX - largura / 2
        val y = base - altura + 1
        Interface.janela(p, x, y, largura, altura, destaque = true)
        p.alvo(x, y, largura, altura, Toque.Confirmar)
        p.textoCentro(lugar.nome, ap.centroX, y + 2, Paleta.DESTAQUE)
        p.textoCentro(lugar.resumo, ap.centroX, y + 12, Paleta.TEXTO_APAGADO)
        Componentes.setasDeGirar(p, x - 3, x + largura + 2, y + altura / 2)
        Componentes.pontos(p, ap.centroX, base + 5, mapa.lugares.size, selecionado)
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val cena = ap.alturaDaCenaNoCelular
        p.retangulo(0, 0, w, topo, Paleta.PRETO)
        val cam = camera(ap, w, cena, telaY = cena * 45 / 100)
        VistaDoMapa.desenhar(p, mapa, 0, topo, w, cena, cam, heroi, ::marcadores)

        val yPainel = topo + cena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 6

        // Região e níveis.
        p.texto(mapa.nome, 8, y, Paleta.DESTAQUE)
        val niveis = mapa.niveis
        p.texto(niveis, w - 8 - Fontes.normal.largura(niveis), y, Paleta.TEXTO_APAGADO)
        y += 15

        // Um botão por lugar.
        for ((i, l) in mapa.lugares.withIndex()) {
            val sel = i == selecionado
            val alturaBotao = 35
            Interface.janela(p, 6, y, w - 12, alturaBotao, destaque = sel)
            p.alvo(6, y, w - 12, alturaBotao, Toque.Opcao(i))
            val icone = VistaDoMapa.iconeDo(l)
            Interface.janela(p, 11, y + 7, 20, 20)
            p.sprite(icone, 21 - icone.largura / 2, y + 17 - icone.altura / 2)
            p.texto(l.nome, 37, y + 4, if (sel) Paleta.DESTAQUE else Paleta.TEXTO)
            p.texto(l.descricao, 37, y + 16, Paleta.TEXTO_APAGADO)
            if (sel) {
                val seta = Interface.SETA_DIREITA
                p.sprite(seta, w - 18, y + alturaBotao / 2 - seta.altura / 2)
            }
            y += alturaBotao + 4
        }

        // Ficha do herói.
        y += 2
        val alturaFicha = 31
        Interface.janela(p, 6, y, w - 12, alturaFicha)
        p.texto(ficha.nome, 12, y + 3, Paleta.TEXTO)
        p.texto("Nv ${ficha.nivel}", 12 + Fontes.normal.largura(ficha.nome) + 6, y + 3, Paleta.DESTAQUE)
        Componentes.medidor(
            p, w - 12 - 6 - Componentes.larguraDoMedidor("XP", 40, 0, 1, mostrarNumero = false), y + 7,
            "XP", 40, ficha.experiencia, ficha.experienciaProxima, Paleta.DESTAQUE, Paleta.OURO1, mostrarNumero = false,
        )
        val yBarras = y + 19
        val usado = Componentes.medidor(p, 12, yBarras, "HP", 46, ficha.vida, ficha.vidaMax, Paleta.VIDA, Paleta.VIDA_ESCURA)
        Componentes.medidor(p, 12 + usado + 10, yBarras, "MP", 34, ficha.magia, ficha.magiaMax, Paleta.MAGIA, Paleta.MAGIA_ESCURA)
        y += alturaFicha + 6

        // Atalhos.
        val larguraAtalho = (w - 12 - 4) / 2
        Interface.botao(p, 6, y, larguraAtalho, 24, "Mochila", Interface.POCAO)
        p.alvo(6, y, larguraAtalho, 24, Toque.Mochila)
        Interface.botao(p, 6 + larguraAtalho + 4, y, larguraAtalho, 24, "Menu", Interface.CASA)
        p.alvo(6 + larguraAtalho + 4, y, larguraAtalho, 24, Toque.Menu)
    }
}
