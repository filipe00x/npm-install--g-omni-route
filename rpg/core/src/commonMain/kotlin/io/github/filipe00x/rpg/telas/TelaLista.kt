package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Uma opção de uma [TelaLista]. */
class ItemDaLista(
    val texto: String,
    val icone: Sprite? = null,
    /** O texto pequeno da direita: o preço, o nível, "feita". */
    val detalhe: String = "",
    /** O que a opção faz, embaixo dela (no relógio, só o da escolhida). */
    val descricao: String = "",
    /** Apagada, quando não dá para escolher agora (falta ouro, falta nível). */
    val ativo: Boolean = true,
)

/**
 * Uma tela de escolher: o título, um texto, as opções e, no alto, um desenho (o herói, a arma). Serve
 * para o título do jogo, a vila, a estalagem, o quadro de missões, o baú das classes, o fim da luta e o
 * menu.
 *
 * No relógio, as opções giram como um carrossel: a escolhida fica no meio, numa placa com as setas dos
 * lados ([Toque.Girar]), e um toque nela escolhe ([Toque.Confirmar]). No celular, as opções viram uma
 * lista de botões ([Toque.Opcao]) e, se houver [botao], ele fica no pé da tela ([Toque.Confirmar]).
 */
class TelaLista(
    val titulo: String,
    val itens: List<ItemDaLista>,
    val selecionado: Int = 0,
    val texto: String = "",
    val figura: Sprite? = null,
    /** O rótulo do botão do celular. Sem ele, um toque numa opção já a escolhe. */
    val botao: String? = null,
    /** O ouro do herói, no canto. */
    val ouro: Int? = null,
    /** A cena atrás do desenho: o Vale de dia, ou escura (o fim da luta perdida, o menu). */
    val escuro: Boolean = false,
) {
    private val sel = if (itens.isEmpty()) 0 else selecionado.coerceIn(itens.indices)
    internal val escolhido: ItemDaLista? get() = itens.getOrNull(sel)

    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    /** O fundo do alto: o Vale, com o [figura] de pé numa clareira. */
    private fun cena(p: Pincel, largura: Int, altura: Int, pesY: Int) {
        CenarioBatalha.desenhar(p, 0, 0, largura, altura, horizonte = pesY - 12)
        val f = figura
        if (f != null) {
            CenarioBatalha.clareira(p, largura / 2, pesY - 1, 20, 4)
            p.elipseCheia(largura / 2, pesY, 12, 2, Cor.comAlfa(Paleta.PRETO, 80))
            p.sprite(f, largura / 2 - f.largura / 2, pesY + 2 - f.altura)
        }
        if (escuro) p.filtrar(0, 0, largura, altura) { cor, _, _ -> Cor.misturar(cor, Paleta.PRETO, 0.55f) }
    }

    // ---- Relógio --------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val cx = ap.centroX
        val f = Fontes.normal
        val m = Fontes.mini
        // A cena vai até um pouco abaixo do meio; com um texto comprido, o painel sobe. Com descrições
        // (três linhas embaixo da placa), o herói sobe um pouco para elas caberem.
        val linhasDoTexto = if (texto.isEmpty()) 0 else minOf(3, f.quebrar(texto, w - 40).size)
        val comDescricao = itens.any { it.descricao.isNotEmpty() }
        val parteDaCena = if (figura == null) 40 else if (comDescricao) 47 else 50
        val yPainel = ap.altura * parteDaCena / 100 - linhasDoTexto * 5
        cena(p, w, yPainel, yPainel - 4)

        val fimDoTitulo = tituloNoRelogio(p, ap)
        val ouro = ouro
        if (ouro != null) {
            val t = "$ouro"
            val larguraOuro = Interface.MOEDA.largura + 3 + m.largura(t) + 6
            val yOuro = fimDoTitulo + 3
            p.retangulo(cx - larguraOuro / 2, yOuro - 2, larguraOuro, m.altura + 4, Cor.comAlfa(Paleta.PRETO, 170))
            p.sprite(Interface.MOEDA, cx - larguraOuro / 2 + 3, yOuro - 1)
            p.texto(t, cx - larguraOuro / 2 + 3 + Interface.MOEDA.largura + 3, yOuro, Paleta.DESTAQUE, m)
        }

        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 5
        if (texto.isNotEmpty()) {
            y = Componentes.textoNoCirculo(p, ap, texto, y, y + linhasDoTexto * 11, Paleta.TEXTO, passo = 11) + 2
        }

        // A placa da opção escolhida, com as setas e os pontos.
        val e = escolhido ?: return
        placa(p, ap, y)
        y += ALTURA_DA_PLACA + 3

        // Embaixo, o detalhe e a descrição da escolhida, até onde o círculo deixar.
        val limite = ap.ultimaLinhaComMeiaLargura(30) - (if (itens.size > 1) 8 else 0)
        if (e.detalhe.isNotEmpty()) {
            p.textoCentro(e.detalhe, cx, y, if (e.ativo) Paleta.TEXTO_APAGADO else Paleta.VIDA_INIMIGO, m)
            y += 8
        }
        if (e.descricao.isNotEmpty() && y + 11 <= limite) {
            y = Componentes.textoNoCirculo(p, ap, e.descricao, y, limite, Paleta.TEXTO_APAGADO)
        }
        if (itens.size > 1) Componentes.pontos(p, cx, maxOf(y + 3, limite + 3), itens.size, sel)
    }

    /**
     * A placa da opção escolhida no relógio, com o alto em [y] e as setas de girar dos lados. Com [abre] menor que 1,
     * ela ainda está se abrindo do meio para as pontas.
     */
    internal fun placa(p: Pincel, ap: Aparelho, y: Int, abre: Float = 1f) {
        if (abre < 1f) {
            val meia = (abre * ap.largura / 2).toInt()
            p.recortado(ap.centroX - meia, y, 2 * meia, ALTURA_DA_PLACA + 1) { placa(p, ap, y) }
            return
        }
        val e = escolhido ?: return
        val f = Fontes.normal
        val cx = ap.centroX
        val largura = minOf(
            maxOf(f.largura(e.texto) + 16 + (e.icone?.let { it.largura + 4 } ?: 0), 70),
            2 * ap.meiaLarguraNaFaixa(y, y + ALTURA_DA_PLACA + 1) - 22,
        )
        val x = cx - largura / 2
        Interface.janela(p, x, y, largura, ALTURA_DA_PLACA, destaque = e.ativo)
        p.alvo(x, y, largura, ALTURA_DA_PLACA, Toque.Confirmar)
        val icone = e.icone
        val larguraConteudo = f.largura(e.texto) + (icone?.let { it.largura + 4 } ?: 0)
        var tx = cx - minOf(larguraConteudo, largura - 8) / 2
        if (icone != null) {
            p.sprite(icone, tx, y + ALTURA_DA_PLACA / 2 - icone.altura / 2)
            tx += icone.largura + 4
        }
        p.texto(caber(e.texto, x + largura - 4 - tx), tx, y + 3, if (e.ativo) Paleta.DESTAQUE else Paleta.TEXTO_APAGADO)
        if (itens.size > 1) Componentes.setasDeGirar(p, x - 3, x + largura + 2, y + ALTURA_DA_PLACA / 2)
    }

    /**
     * O título no alto, como o nome da região no mapa. O que não cabe numa linha perto da borda (o nome
     * do jogo, o quadro de missões) vira uma placa de duas linhas, quebrada no espaço mais perto do meio.
     * Devolve a linha logo abaixo da placa.
     */
    private fun tituloNoRelogio(p: Pincel, ap: Aparelho): Int {
        val f = Fontes.normal
        val cx = ap.centroX
        val maxima = 2 * ap.meiaLarguraVisivel(14) - 8
        val palavras = titulo.split(' ').filter { it.isNotEmpty() }
        val umaLinha = f.largura(titulo) + 14
        if (umaLinha <= maxima || palavras.size < 2) {
            val largura = minOf(umaLinha, maxima)
            val y = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(largura / 2 + 2)
            Interface.janela(p, cx - largura / 2, y, largura, 15)
            p.textoCentro(caber(titulo, largura - 8), cx, y + 2, Paleta.TEXTO)
            return y + 15
        }
        val (primeira, segunda) = (1 until palavras.size)
            .map { palavras.take(it).joinToString(" ") to palavras.drop(it).joinToString(" ") }
            .minBy { (a, b) -> maxOf(f.largura(a), f.largura(b)) }
        val largura = minOf(maxOf(f.largura(primeira), f.largura(segunda)) + 14, maxima)
        val y = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(largura / 2 + 2)
        Interface.janela(p, cx - largura / 2, y, largura, 25)
        p.textoCentro(caber(primeira, largura - 8), cx, y + 2, Paleta.TEXTO)
        p.textoCentro(caber(segunda, largura - 8), cx, y + 12, Paleta.TEXTO)
        return y + 25
    }

    // ---- Celular --------------------------------------------------------------------------

    /** As descrições que as [linhas] cortariam no aparelho [ap]. */
    internal fun cortadas(ap: Aparelho): List<String> = itens.filter {
        Fontes.normal.largura(it.descricao) > ap.largura - 12 - (if (it.icone != null) 28 else 12)
    }.map { "\"${it.descricao}\" não cabe na linha" }

    /** As opções do celular, da [primeiro] em diante, uma por linha a partir de [y0]. Devolve a linha logo abaixo delas. */
    internal fun linhas(p: Pincel, ap: Aparelho, y0: Int, primeiro: Int, quantas: Int, alturaItem: Int): Int {
        val w = ap.largura
        val m = Fontes.mini
        var y = y0
        for (i in primeiro until primeiro + quantas) {
            val it = itens[i]
            val marcada = i == sel && (botao != null || itens.size > 1)
            Interface.janela(p, 6, y, w - 12, alturaItem, destaque = marcada)
            p.alvo(6, y, w - 12, alturaItem, Toque.Opcao(i))
            var tx = 12
            val icone = it.icone
            if (icone != null) {
                p.sprite(icone, 12 + (11 - icone.largura) / 2, y + alturaItem / 2 - icone.altura / 2)
                tx = 28
            }
            val corTexto = when {
                !it.ativo -> Paleta.TEXTO_APAGADO
                marcada -> Paleta.DESTAQUE
                else -> Paleta.TEXTO
            }
            val xDetalhe = w - 12 - m.largura(it.detalhe)
            val yTexto = if (alturaItem >= 30) y + 4 else y + (alturaItem - 10) / 2
            p.texto(caber(it.texto, xDetalhe - 6 - tx), tx, yTexto, corTexto)
            if (it.detalhe.isNotEmpty()) {
                p.texto(it.detalhe, xDetalhe, yTexto + 3, if (it.ativo) Paleta.TEXTO_APAGADO else Paleta.VIDA_INIMIGO, m)
            }
            if (alturaItem >= 30 && it.descricao.isNotEmpty()) {
                p.texto(caber(it.descricao, w - 12 - tx), tx, y + 16, Paleta.TEXTO_APAGADO)
            }
            y += alturaItem + 3
        }
        return y
    }

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val f = Fontes.normal
        val m = Fontes.mini
        p.retangulo(0, 0, w, topo, Paleta.PRETO)

        // As opções ficam com o espaço que precisarem; a cena, com o resto, até a altura de sempre. Nas
        // listas de marcar e confirmar (com [botao]), as linhas são baixas e a descrição da marcada fica
        // numa janela embaixo; nas outras, cada linha leva a descrição dela.
        val base = ap.altura - ap.margemBase - 4
        val linhasDoTexto = if (texto.isEmpty()) emptyList() else f.quebrar(texto, w - 24)
        val comDescricao = itens.any { it.descricao.isNotEmpty() }
        val alturaItem = if (comDescricao && botao == null && itens.size <= 5) 30 else 20
        val alturaBotao = if (botao != null) 24 else 0
        val alturaDescricao = if (comDescricao && alturaItem < 30) 50 else 0
        val fixo = 8 + (if (linhasDoTexto.isEmpty()) 0 else linhasDoTexto.size * 10 + 6) + alturaDescricao +
            (if (alturaBotao > 0) alturaBotao + 6 else 0)
        val cenaMinima = 70
        val cabem = ((base - topo - cenaMinima - fixo) / (alturaItem + 3)).coerceAtLeast(1)
        val visiveis = minOf(itens.size, cabem)
        val alturaCena = minOf(ap.alturaDaCenaNoCelular, base - topo - fixo - visiveis * (alturaItem + 3)).coerceAtLeast(cenaMinima)
        // Se não couberem todas, a lista mostra uma janela em volta da marcada.
        val primeiro = (sel - visiveis / 2).coerceIn(0, maxOf(0, itens.size - visiveis))

        // A cena na metade da resolução, ampliada 2×, como na criação do herói.
        val meia = Imagem((w + 1) / 2, (alturaCena + 1) / 2)
        cena(Pincel(meia), meia.largura, meia.altura, pesY = meia.altura * 86 / 100)
        p.recortado(0, topo, w, alturaCena) { p.ampliada(meia, 0, topo, 2) }
        Interface.janela(p, w / 2 - f.largura(titulo) / 2 - 8, topo + 6, f.largura(titulo) + 16, 15)
        p.textoCentro(titulo, w / 2, topo + 8, Paleta.TEXTO)
        val ouro = ouro
        if (ouro != null) {
            val t = "$ouro"
            val larguraOuro = Interface.MOEDA.largura + 3 + f.largura(t) + 10
            Interface.janela(p, w - 6 - larguraOuro, topo + 25, larguraOuro, 15)
            p.sprite(Interface.MOEDA, w - 6 - larguraOuro + 5, topo + 29)
            p.texto(t, w - 6 - larguraOuro + 5 + Interface.MOEDA.largura + 3, topo + 27, Paleta.DESTAQUE)
        }

        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 6
        if (linhasDoTexto.isNotEmpty()) {
            for (l in linhasDoTexto) {
                p.texto(l, 12, y, Paleta.TEXTO)
                y += 10
            }
            y += 6
        }

        // As opções.
        y = linhas(p, ap, y, primeiro, visiveis, alturaItem)
        // As setinhas de que a lista continua, em cima e embaixo.
        if (primeiro > 0) for (i in 0 until 3) p.linhaH(w / 2 - i, yPainel + 2 + i, 2 * i + 1, Paleta.TEXTO_APAGADO)
        if (primeiro + visiveis < itens.size) p.sprite(Interface.SETA_BAIXO, w / 2 - Interface.SETA_BAIXO.largura / 2, y - 3)

        // Nas listas de marcar e confirmar, a descrição da marcada fica numa janela embaixo.
        if (alturaDescricao > 0) {
            val e = escolhido
            Interface.janela(p, 6, y, w - 12, alturaDescricao - 4)
            if (e != null) {
                var dy = y + 4
                for (l in f.quebrar(e.descricao, w - 24).take(4)) {
                    p.texto(l, 12, dy, Paleta.TEXTO)
                    dy += 10
                }
            }
            y += alturaDescricao
        }

        val rotulo = botao
        if (rotulo != null) {
            val yBotao = maxOf(y + 2, base - alturaBotao)
            val ativo = escolhido?.ativo == true
            Interface.botao(p, 30, yBotao, w - 60, alturaBotao, rotulo, Interface.SETA_DIREITA, selecionado = ativo)
            p.alvo(30, yBotao, w - 60, alturaBotao, Toque.Confirmar)
        }
    }

    companion object {
        /** A altura da placa da opção escolhida, no relógio. */
        internal const val ALTURA_DA_PLACA = 17
    }
}

/**
 * A cena de um menu que é um momento do jogo (o título, a vitória, a derrota): desenha tudo, inclusive as opções da
 * [TelaLista], com a [placa][TelaLista.placa] do relógio ou as [linhas][TelaLista.linhas] do celular.
 */
interface CenaDeMenu {
    /**
     * Quando as opções aparecem, em segundos desde que a cena começou. Antes disso, um toque em qualquer lugar pula
     * direto para cá.
     */
    val pronta: Float

    /** Quando a cena já contou tudo: com as opções na tela, um toque fora delas pula para cá. */
    val fim: Float get() = pronta

    /** Desenha a cena [t] segundos depois de ela começar, com as opções de [lista]. */
    fun desenhar(p: Pincel, lista: TelaLista, t: Float)

    /** Os textos das opções e da cena que não cabem inteiros na tela, para os testes. */
    fun problemas(lista: TelaLista): List<String> = emptyList()
}
