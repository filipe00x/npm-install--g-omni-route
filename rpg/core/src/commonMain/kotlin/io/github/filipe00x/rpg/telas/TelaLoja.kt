package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.arte.contornarColorido
import io.github.filipe00x.rpg.arte.ruidoF
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.itens.Atributo
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.itens.Item
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.itens.ItemDeArmadura
import io.github.filipe00x.rpg.itens.Loja
import io.github.filipe00x.rpg.mundo.Regiao

/** As abas da loja: as armas e as 3 linhas de armadura. */
enum class SecaoDaLoja(val rotulo: String, val linha: LinhaDeArmadura?) {
    ARMAS("Armas", null),
    PLACAS("Placas", LinhaDeArmadura.PLACAS),
    COURO("Couro", LinhaDeArmadura.COURO),
    TECIDO("Tecido", LinhaDeArmadura.TECIDO),
}

/**
 * A loja de equipamento de uma cidade. O vendedor fica atrás do balcão e o herói, na frente,
 * experimentando a peça escolhida. Tudo é do tier da cidade. Na aba de armas, os grupos são as
 * classes (7 armas cada); nas de armadura, os conjuntos da linha (4 peças cada). A peça mostra os
 * atributos, em verde ou vermelho comparados com o que o herói usa no mesmo espaço, e a habilidade.
 * No relógio, a bezel troca a peça e um toque nela vira a página da habilidade ([detalhes]).
 */
class TelaLoja(
    val loja: Loja,
    val aparencia: Aparencia,
    val equipamento: Equipamento,
    val nivel: Int,
    val ouro: Int,
    val secao: SecaoDaLoja,
    /** Na aba de armas, o tipo de arma; nas de armadura, o conjunto, entre os 7 da linha. */
    val grupo: Int,
    /** A peça escolhida na lista do grupo. */
    val selecionado: Int,
    val detalhes: Boolean = false,
) {
    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    private val conjuntos: List<Conjunto> = secao.linha?.let { l -> Conjunto.entries.filter { it.linha == l } } ?: emptyList()

    private val nomesDosGrupos: List<String> =
        if (secao == SecaoDaLoja.ARMAS) TipoDeArma.entries.map { it.classe } else conjuntos.map { it.nome }

    private val g = grupo.coerceIn(nomesDosGrupos.indices)

    /** As peças do grupo escolhido. */
    val itens: List<Item> =
        if (secao == SecaoDaLoja.ARMAS) {
            loja.armas(TipoDeArma.entries[g])
        } else {
            Espaco.ARMADURA.map { ItemDeArmadura(conjuntos[g], it, loja.tier) }
        }

    val item: Item = itens[selecionado.coerceIn(itens.indices)]

    /** O herói com a peça no corpo, no lugar da que estava no mesmo espaço. */
    private val provando: Equipamento = when (val i = item) {
        is ItemDeArmadura -> i.vestirEm(equipamento)
        is ItemDeArma -> i.empunharEm(equipamento)
    }

    private val heroi: Sprite by lazy { Heroi.grande(aparencia, provando) }

    /** Os atributos da peça que o herói usa agora no mesmo espaço. */
    private val atual: Atributos = when (val i = item) {
        is ItemDeArmadura -> vestidoNo(i.espaco)?.let { Forca.daArmadura(it.conjunto.linha, i.espaco, it.tier) } ?: Atributos.NENHUM
        is ItemDeArma -> equipamento.arma?.let { if (it.arma.temTier) Forca.daArma(it.arma.tipo, it.tier) else Forca.FORCADO } ?: Atributos.NENHUM
    }

    private fun vestidoNo(e: Espaco): Vestido? = when (e) {
        Espaco.CABECA -> equipamento.cabeca
        Espaco.PEITO -> equipamento.peito
        Espaco.PES -> equipamento.pes
        Espaco.CAPA -> equipamento.capa
        Espaco.ARMA -> null
    }

    /** O nome e o tier da peça que o herói usa agora no mesmo espaço: é com ela que as cores comparam. */
    private val nomeDoAtual: String
        get() = when (val i = item) {
            is ItemDeArmadura -> vestidoNo(i.espaco)?.let { "${ItemDeArmadura(it.conjunto, i.espaco, it.tier).nome} ${it.tier.nome}" }
            is ItemDeArma -> equipamento.arma?.let { if (it.arma.temTier) "${ItemDeArma(it.arma, it.tier).nome} ${it.tier.nome}" else it.arma.nome }
        } ?: "nada"

    /** O herói já usa esta mesma peça, no mesmo tier. */
    private fun equipado(i: Item): Boolean = when (i) {
        is ItemDeArmadura -> vestidoNo(i.espaco)?.let { it.conjunto == i.conjunto && it.tier == i.tier } == true
        is ItemDeArma -> equipamento.arma?.let { it.arma == i.arma && it.tier == i.tier } == true
    }

    private val nivelOk get() = nivel >= item.nivelMinimo
    private val podeComprar get() = nivelOk && ouro >= item.preco && !equipado(item)

    // ---- Textos da peça --------------------------------------------------------------------

    /** O nome da habilidade, a etiqueta (ativa, passiva ou benefício) e o que ela faz. */
    private class Habilidade(val nome: String, val etiqueta: String, val descricao: String)

    private val habilidade: Habilidade = when (val i = item) {
        is ItemDeArmadura -> i.ativa?.let { Habilidade(it.nome, "ATIVA · ${it.recarga} S", it.descricao) }
            ?: i.passiva!!.let { Habilidade(it.nome, "PASSIVA", it.descricao) }
        is ItemDeArma -> i.passiva!!.let { Habilidade(it.nome, "BENEFÍCIO", it.descricao) }
    }

    /** O que a peça pede: o nível e, nas armas, a proficiência com o tipo. */
    private val requisito: String
        get() = when (val i = item) {
            is ItemDeArma -> "NÍVEL ${i.nivelMinimo} · PROF. ${i.proficienciaMinima}"
            is ItemDeArmadura -> "NÍVEL ${i.nivelMinimo}"
        }

    private fun iconeDoEspaco(i: Item): Sprite = when (i) {
        is ItemDeArma -> iconeDoTipo(i.arma.tipo)
        is ItemDeArmadura -> when (i.espaco) {
            Espaco.CABECA -> Interface.CABECA
            Espaco.PEITO -> Interface.ARMADURA
            Espaco.PES -> Interface.PES
            else -> Interface.CAPA
        }
    }

    private fun iconeDoTipo(t: TipoDeArma): Sprite = when (t) {
        TipoDeArma.ESPADA -> Interface.ESPADA
        TipoDeArma.LANCA -> Interface.LANCA
        TipoDeArma.MACHADO -> Interface.MACHADO
        TipoDeArma.MARTELO -> Interface.ESCUDO
        TipoDeArma.ARCO -> Interface.ARCO
        TipoDeArma.BESTA -> Interface.BESTA
        TipoDeArma.ADAGAS -> Interface.ADAGAS
        TipoDeArma.CAJADO -> Interface.CAJADO
        TipoDeArma.CETRO -> Interface.CETRO
        TipoDeArma.GRIMORIO -> Interface.GRIMORIO
    }

    /**
     * Os atributos da peça numa linha, na fonte pequena: verde se for melhor do que o herói usa no
     * mesmo espaço, vermelho se for pior. Devolve a largura usada.
     */
    private fun atributos(p: Pincel, x: Int, y: Int, larguraMax: Int, centralizar: Boolean = false): Int {
        val m = Fontes.mini
        val partes = item.atributos.lista.map { (a, v) ->
            val cor = when {
                v > atual[a] -> Paleta.VIDA
                v < atual[a] -> Paleta.VIDA_INIMIGO
                else -> Paleta.TEXTO
            }
            "${a.sigla} ${a.formatar(v)}" to cor
        }
        val vao = 6
        // Se não couber, as siglas somem e ficam só os números.
        val total = partes.sumOf { m.largura(it.first) } + vao * (partes.size - 1)
        var cx = if (centralizar) x - minOf(total, larguraMax) / 2 else x
        for ((texto, cor) in partes) {
            cx += p.texto(texto, cx, y, cor, m) + vao
        }
        return total
    }

    // ---- Relógio ---------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val cx = ap.centroX
        val pesY = ap.altura * 52 / 100
        Interior.desenhar(p, 0, 0, w, ap.altura, chaoY = pesY - 8, loja = loja, balcao = false)

        // O vendedor e o tier no alto.
        val f = Fontes.normal
        val m = Fontes.mini
        val titulo = loja.vendedor
        val larguraTitulo = f.largura(titulo) + 30
        val yTitulo = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(larguraTitulo / 2 + 3) + 1
        Interface.janela(p, cx - larguraTitulo / 2, yTitulo, larguraTitulo, 14)
        val xTitulo = cx - larguraTitulo / 2 + 6
        p.texto(titulo, xTitulo, yTitulo + 1, Paleta.TEXTO)
        Gema.desenhar(p, xTitulo + f.largura(titulo) + 4, yTitulo + 3, loja.tier)
        p.texto(loja.tier.nome, xTitulo + f.largura(titulo) + 13, yTitulo + 5, Paleta.DESTAQUE, m)

        // O grupo (classe ou conjunto), com as setas: a bezel troca a peça, e o grupo vem junto.
        val grupoTexto = nomesDosGrupos[g].uppercase()
        val yGrupo = yTitulo + 18
        val lg = m.largura(grupoTexto)
        p.retangulo(cx - lg / 2 - 3, yGrupo - 2, lg + 6, m.altura + 4, Cor.comAlfa(Paleta.PRETO, 170))
        p.texto(grupoTexto, cx - lg / 2, yGrupo, Paleta.TEXTO, m)
        Componentes.setasDeGirar(p, cx - lg / 2 - 7, cx + lg / 2 + 6, yGrupo + 2)

        if (detalhes) {
            paginaDaHabilidade(p, ap, yGrupo + 12)
            return
        }

        // O herói experimentando a peça.
        p.elipseCheia(cx, pesY, 13, 2, Cor.comAlfa(Paleta.PRETO, 90))
        p.sprite(heroi, cx - Heroi.LARGURA / 2 + 2, pesY + 2 - Heroi.ALTURA)

        // Painel de baixo: nome, atributos, habilidade, preço e o botão.
        val yPainel = pesY + 5
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        var y = yPainel + 4
        val nomes = f.quebrar(item.nome, 2 * ap.meiaLarguraNaFaixa(y, y + 20) - 16).take(2)
        for (linha in nomes) {
            p.textoCentro(linha, cx, y, if (equipado(item)) Paleta.TEXTO_APAGADO else Paleta.DESTAQUE)
            y += 10
        }
        y += 2
        atributos(p, cx, y, 2 * ap.meiaLarguraNaFaixa(y, y + 5) - 8, centralizar = true)
        y += 8
        val h = habilidade
        val larguraH = f.largura(h.nome) + 4 + m.largura(h.etiqueta)
        val xh = cx - larguraH / 2
        p.texto(h.nome, xh, y, Paleta.TEXTO)
        p.texto(h.etiqueta, xh + f.largura(h.nome) + 4, y + 4, Paleta.TEXTO_APAGADO, m)
        y += 12

        // O botão de comprar, o mais embaixo que o círculo deixar.
        val larguraBotao = 78
        val base = minOf(ap.ultimaLinhaComMeiaLargura(larguraBotao / 2 + 2), ap.altura - 6)
        val yBotao = maxOf(y, base - 16)
        botaoDeComprar(p, cx - larguraBotao / 2, yBotao, larguraBotao, 16)
    }

    /** No relógio: a habilidade da peça, com o texto inteiro, e o que ela pede. */
    private fun paginaDaHabilidade(p: Pincel, ap: Aparelho, y0: Int) {
        val f = Fontes.normal
        val m = Fontes.mini
        val cx = ap.centroX
        Componentes.painel(p, 0, y0, ap.largura, ap.altura - y0)
        var y = y0 + 5
        p.textoCentro(item.nome, cx, y, Paleta.TEXTO_APAGADO, f)
        y += 12
        val h = habilidade
        p.textoCentro(h.nome, cx, y, Paleta.DESTAQUE, f)
        y += 11
        p.textoCentro(h.etiqueta, cx, y, Paleta.TEXTO_APAGADO, m)
        y += 9
        for (linha in f.quebrar(h.descricao, 2 * ap.meiaLarguraNaFaixa(y, y + 50) - 14).take(5)) {
            p.textoCentro(linha, cx, y, Paleta.TEXTO, f)
            y += 11
        }
        y += 2
        p.textoCentro(requisito, cx, y, if (nivelOk) Paleta.TEXTO_APAGADO else Paleta.VIDA_INIMIGO, m)
    }

    private fun botaoDeComprar(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        val f = Fontes.normal
        val rotulo = when {
            equipado(item) -> "Equipado"
            !nivelOk -> "Nível ${item.nivelMinimo}"
            else -> "${item.preco}"
        }
        Interface.janela(p, x, y, largura, altura, destaque = podeComprar)
        val cor = when {
            podeComprar -> Paleta.DESTAQUE
            equipado(item) -> Paleta.TEXTO_APAGADO
            else -> Paleta.VIDA_INIMIGO
        }
        val comMoeda = !equipado(item) && nivelOk
        val total = f.largura(rotulo) + if (comMoeda) Interface.MOEDA.largura + 3 else 0
        var tx = x + (largura - total) / 2
        val meio = y + altura / 2
        if (comMoeda) {
            p.sprite(Interface.MOEDA, tx, meio - Interface.MOEDA.altura / 2)
            tx += Interface.MOEDA.largura + 3
        }
        p.texto(rotulo, tx, meio - f.alturaMaiuscula / 2 - f.topoMaiuscula, cor, f)
    }

    // ---- Celular ---------------------------------------------------------------------------

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val alturaCena = ap.alturaDaCenaNoCelular
        p.retangulo(0, 0, w, topo, Paleta.PRETO)

        // A cena é desenhada na metade da resolução e ampliada 2×, como na criação do herói: o
        // herói fica grande sem misturar tamanhos de pixel.
        val meia = Imagem((w + 1) / 2, (alturaCena + 1) / 2)
        val q = Pincel(meia)
        val pesY = meia.altura - 5
        Interior.desenhar(q, 0, 0, meia.largura, meia.altura, chaoY = meia.altura * 58 / 100, loja = loja, balcao = true)
        q.elipseCheia(meia.largura * 70 / 100, pesY, 13, 2, Cor.comAlfa(Paleta.PRETO, 90))
        q.sprite(heroi, meia.largura * 70 / 100 - Heroi.LARGURA / 2 + 2, pesY + 2 - Heroi.ALTURA)
        p.recortado(0, topo, w, alturaCena) { p.ampliada(meia, 0, topo, 2) }

        // A placa da loja no alto: o vendedor, a cidade e o tier.
        val f = Fontes.normal
        val m = Fontes.mini
        val nome = "${loja.vendedor}, ${loja.oficio}"
        val sub = loja.regiao.cidade
        val larguraPlaca = maxOf(f.largura(nome), f.largura(sub)) + 16 + 34
        Interface.janela(p, 6, topo + 6, larguraPlaca, 27)
        p.texto(nome, 12, topo + 8, Paleta.TEXTO)
        p.texto(sub, 12, topo + 19, Paleta.TEXTO_APAGADO)
        // O tier com a gema, à direita da placa.
        val xTier = 6 + larguraPlaca - 30
        p.linhaV(xTier - 4, topo + 9, 21, Paleta.JANELA_BORDA_INTERNA)
        Gema.desenhar(p, xTier + 6, topo + 9, loja.tier, grande = true)
        p.textoCentro(loja.tier.nome, xTier + 12, topo + 22, Paleta.DESTAQUE, m)

        // Painel de baixo.
        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val base = ap.altura - ap.margemBase - 4
        var y = yPainel + 5

        // Abas.
        val larguraAba = (w - 12 - 3 * 3) / 4
        for ((i, s) in SecaoDaLoja.entries.withIndex()) {
            Interface.botao(p, 6 + i * (larguraAba + 3), y, larguraAba, 15, s.rotulo, selecionado = s == secao)
        }
        y += 18

        // O grupo: classe ou conjunto, com as setas e quantos há.
        val grupoTexto = nomesDosGrupos[g].uppercase()
        val contagem = "${g + 1}/${nomesDosGrupos.size}"
        val icone = if (secao == SecaoDaLoja.ARMAS) iconeDoTipo(TipoDeArma.entries[g]) else null
        val lg = m.largura(grupoTexto) + (if (icone != null) icone.largura + 4 else 0)
        var gx = w / 2 - lg / 2
        if (icone != null) {
            p.sprite(icone, gx, y - 1)
            gx += icone.largura + 4
        }
        p.texto(grupoTexto, gx, y + 1, Paleta.DESTAQUE, m)
        Componentes.setasDeGirar(p, w / 2 - lg / 2 - 7, w / 2 + lg / 2 + 6, y + 3)
        p.texto(contagem, w - 8 - m.largura(contagem), y + 1, Paleta.TEXTO_APAGADO, m)
        y += 10

        // A lista.
        val linha = 11
        val alturaLista = itens.size * linha + 4
        Interface.janela(p, 6, y, w - 12, alturaLista)
        for ((i, it) in itens.withIndex()) {
            val ly = y + 2 + i * linha
            val escolhido = i == selecionado.coerceIn(itens.indices)
            if (escolhido) p.retangulo(8, ly, w - 16, linha, Paleta.JANELA_FUNDO_CLARO)
            val ic = iconeDoEspaco(it)
            p.sprite(ic, 11 + (9 - ic.largura) / 2, ly + (linha - ic.altura) / 2)
            val cor = when {
                equipado(it) -> Paleta.TEXTO_APAGADO
                escolhido -> Paleta.DESTAQUE
                else -> Paleta.TEXTO
            }
            val preco = if (equipado(it)) "EQUIPADO" else "${it.preco}"
            val xp = w - 11 - m.largura(preco)
            p.texto(caber(it.nome, xp - Interface.MOEDA.largura - 6 - 23), 23, ly, cor, f)
            p.texto(preco, xp, ly + 3, if (equipado(it)) Paleta.TEXTO_APAGADO else Paleta.TEXTO, m)
            if (!equipado(it)) p.sprite(Interface.MOEDA, xp - Interface.MOEDA.largura - 2, ly + 2)
        }
        y += alturaLista + 4

        // A peça escolhida: atributos e habilidade.
        val alturaCompra = 20
        val alturaDetalhe = (base - alturaCompra - 4) - y
        Interface.janela(p, 6, y, w - 12, alturaDetalhe)
        var dy = y + 4
        atributos(p, 12, dy, w - 24)
        dy += 8
        val h = habilidade
        p.texto(h.nome, 12, dy, Paleta.DESTAQUE, f)
        p.texto(h.etiqueta, w - 12 - m.largura(h.etiqueta), dy + 4, Paleta.TEXTO_APAGADO, m)
        dy += 11
        val cabem = ((y + alturaDetalhe - 4) - dy) / 10
        for (l in f.quebrar(h.descricao, w - 26).take(cabem.coerceAtLeast(1))) {
            p.texto(l, 12, dy, Paleta.TEXTO, f)
            dy += 10
        }
        // No pé da janela, se sobrar lugar: a peça que o herói usa, com que as cores comparam.
        val yUsando = y + alturaDetalhe - 14
        if (!equipado(item) && dy + 2 <= yUsando) {
            p.linhaH(12, yUsando - 3, w - 24, Paleta.JANELA_BORDA_INTERNA)
            p.texto(caber("Usando: $nomeDoAtual", w - 24), 12, yUsando, Paleta.TEXTO_APAGADO, f)
        }

        // Ouro, o que a peça pede e o botão de comprar.
        val yCompra = base - alturaCompra
        p.sprite(Interface.MOEDA, 9, yCompra + 3)
        p.texto("$ouro", 18, yCompra + 1, Paleta.DESTAQUE, f)
        p.texto(requisito, 9, yCompra + 13, if (nivelOk) Paleta.TEXTO_APAGADO else Paleta.VIDA_INIMIGO, m)
        val larguraBotao = 86
        val xBotao = w - 6 - larguraBotao
        botaoDeComprar(p, xBotao, yCompra, larguraBotao, alturaCompra)
        if (podeComprar) {
            val c = "COMPRAR"
            p.texto(c, xBotao - 6 - m.largura(c), yCompra + 8, Paleta.TEXTO_APAGADO, m)
        }
    }
}

/** Corta [texto] com reticências para caber em [larguraMax] (os nomes mais longos nos celulares estreitos). */
private fun caber(texto: String, larguraMax: Int): String {
    val f = Fontes.normal
    if (f.largura(texto) <= larguraMax) return texto
    var corte = texto
    while (corte.isNotEmpty() && f.largura(corte.trimEnd() + "…") > larguraMax) corte = corte.dropLast(1)
    return corte.trimEnd() + "…"
}

/** A gema do tier, para as placas e etiquetas: um losango facetado nas cores da pedra do tier. */
internal object Gema {
    private val PEQUENA = listOf(
        "..k..",
        ".k3k.",
        "k332k",
        ".k1k.",
        "..k..",
    )
    private val GRANDE = listOf(
        "...k...",
        "..k3k..",
        ".k332k.",
        "k33221k",
        ".k221k.",
        "..k1k..",
        "...k...",
    )

    fun desenhar(p: Pincel, x: Int, y: Int, tier: Tier, grande: Boolean = false) {
        val desenho = if (grande) GRANDE else PEQUENA
        val r = tier.rampa
        for ((yy, linha) in desenho.withIndex()) {
            for ((xx, c) in linha.withIndex()) {
                val cor = when (c) {
                    'k' -> Cor.misturar(Cor.rgb(r[0]), Paleta.PRETO, 0.45f)
                    '1' -> Cor.rgb(r[1])
                    '2' -> Cor.rgb(r[2])
                    '3' -> Cor.rgb(r[3])
                    else -> continue
                }
                p.ponto(x + xx, y + yy, cor)
            }
        }
        // Nos tiers 7 e 8, a gema brilha: uma estrelinha no canto de cima.
        if (tier.brilha) {
            val bx = x + desenho[0].length - 2
            val by = y
            p.ponto(bx, by, Paleta.BRANCO)
            p.ponto(bx - 1, by, Cor.rgb(r[3]))
            p.ponto(bx + 1, by, Cor.rgb(r[3]))
            p.ponto(bx, by - 1, Cor.rgb(r[3]))
            p.ponto(bx, by + 1, Cor.rgb(r[3]))
        }
    }
}

/**
 * Quem vende em cada cidade (nomes são sugestões). Cada vendedor é montado como o herói do mapa,
 * com roupas da terra dele: o ferreiro do Vale usa colete de lenhador; a capitã do porto, o
 * tricórnio do Corsário; o mercador do deserto, o turbante do Nômade.
 */
internal object Vendedores {
    fun aparencia(r: Regiao): Pair<Aparencia, Equipamento> {
        fun v(c: Conjunto) = Vestido(c)
        return when (r) {
            Regiao.VALE_DO_TRIGO -> Aparencia("Tobias", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.LENHADOR) to Equipamento()
            Regiao.BOSQUE_DOS_SUSSURROS -> Aparencia("Ilsa", TomDePele.CLARA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.TRANCA) to
                Equipamento(peito = v(Conjunto.RASTREADOR))
            Regiao.ESTRADA_REAL -> Aparencia("Aldo", TomDePele.ROSADA, CorDoCabelo.GRISALHO, penteado = Penteado.CHANEL) to
                Equipamento(peito = v(Conjunto.CAVALEIRO))
            Regiao.LAGOS_DE_NEVOA -> Aparencia("Marta", TomDePele.DOURADA, CorDoCabelo.PRETO, genero = Genero.HEROINA, penteado = Penteado.COQUE) to
                Equipamento(peito = v(Conjunto.VIAJANTE))
            Regiao.MONTES_DE_FERRO -> Aparencia("Brom", TomDePele.BRONZE, CorDoCabelo.RUIVO) to
                Equipamento(cabeca = v(Conjunto.VANGUARDA), peito = v(Conjunto.VANGUARDA))
            Regiao.COSTA_DAS_GAIVOTAS -> Aparencia("Vera", TomDePele.MORENA, CorDoCabelo.PRETO, genero = Genero.HEROINA, penteado = Penteado.LONGO) to
                Equipamento(cabeca = v(Conjunto.CORSARIO), peito = v(Conjunto.CORSARIO))
            Regiao.DESERTO_DE_AMBAR -> Aparencia("Zahir", TomDePele.ESCURA, CorDoCabelo.PRETO) to
                Equipamento(cabeca = v(Conjunto.NOMADE), peito = v(Conjunto.NOMADE))
            Regiao.TUNDRA_DE_CRISTAL -> Aparencia("Olga", TomDePele.CLARA, CorDoCabelo.LOIRO, genero = Genero.HEROINA, penteado = Penteado.TRANCA) to
                Equipamento(peito = v(Conjunto.LOBO))
            Regiao.RUINAS_DE_AELORIA -> Aparencia("Elarin", TomDePele.CLARA, CorDoCabelo.GRISALHO, penteado = Penteado.LONGO) to
                Equipamento(peito = v(Conjunto.ARQUIMAGO))
            Regiao.TERRAS_DE_CINZA -> Aparencia("Ferrus", TomDePele.ESCURA, CorDoCabelo.GRISALHO) to
                Equipamento(peito = v(Conjunto.OBSIDIANA))
        }
    }

    fun sprite(r: Regiao): Sprite {
        val (a, eq) = aparencia(r)
        return Heroi.noMapa(a, eq)
    }
}

/**
 * O interior da loja: parede de tábuas com vigas, uma prateleira com elmos, um suporte com armas de
 * verdade (do tamanho das do herói, com a gema do tier da cidade), o chão de tábuas e, no celular, o
 * balcão com o vendedor atrás. Os elmos e as armas mudam de cidade para cidade. No relógio, sem
 * balcão, a prateleira desce para a esquerda e o herói fica no meio.
 */
internal object Interior {
    private val TABUA = listOf(Paleta.MADEIRA1, Cor.misturar(Paleta.MADEIRA1, Paleta.MADEIRA2, 0.55f))
    private val CHAO = listOf(Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.35f), Cor.misturar(Paleta.MADEIRA2, Paleta.MADEIRA3, 0.6f))

    /** Os tipos que ficam bem pendurados na parede: compridos e finos. */
    private val TIPOS_DA_PAREDE = listOf(TipoDeArma.ESPADA, TipoDeArma.MACHADO, TipoDeArma.ARCO, TipoDeArma.CETRO)

    /** As armas de cada tipo que cabem no suporte (as mais altas ficam de fora). */
    private val DA_PAREDE: Map<TipoDeArma, List<Arma>> by lazy {
        TIPOS_DA_PAREDE.associateWith { t ->
            Arma.entries.filter { it.temTier && it.tipo == t && it.peca.sprite.altura <= 37 && it.peca.sprite.largura <= 14 }
        }
    }

    fun desenhar(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, chaoY: Int, loja: Loja, balcao: Boolean) {
        p.recortado(x, y, largura, altura) {
            p.deslocado(x, y) {
                parede(p, largura, chaoY)
                if (balcao) {
                    prateleira(p, largura * 14 / 100, largura * 60 / 100, chaoY * 40 / 100, 3, loja)
                    suporteDeArmas(p, largura * 64 / 100, largura * 97 / 100, chaoY, loja)
                } else {
                    prateleira(p, largura * 9 / 100, largura * 35 / 100, chaoY * 64 / 100, 2, loja)
                    suporteDeArmas(p, largura * 64 / 100, largura * 90 / 100, chaoY, loja)
                }
                chao(p, largura, altura, chaoY)
                if (balcao) balcao(p, largura, chaoY, loja)
            }
        }
    }

    private fun parede(p: Pincel, w: Int, chaoY: Int) {
        val alturaTabua = 6
        for (yy in 0 until chaoY) {
            val t = yy / alturaTabua
            val r = yy % alturaTabua
            val baseCor = TABUA[t % 2]
            // As emendas das tábuas ficam em lugares diferentes em cada fileira.
            val emendaA = (t * 37 + 11) % 53
            for (xx in 0 until w) {
                val naEmenda = (xx + 53 - emendaA) % 53 == 0
                val cor = when {
                    r == 0 -> Paleta.MADEIRA0
                    naEmenda -> Paleta.MADEIRA0
                    r == 1 -> Cor.misturar(baseCor, Paleta.MADEIRA3, 0.35f)
                    r == alturaTabua - 1 -> Cor.misturar(baseCor, Paleta.MADEIRA0, 0.35f)
                    ruidoF(xx / 4, yy, 7) > 0.82f -> Cor.misturar(baseCor, Paleta.MADEIRA0, 0.25f)
                    else -> baseCor
                }
                p.ponto(xx, yy, cor)
            }
        }
        // Vigas nas pontas, e um rodapé escuro em cima do chão.
        for (vx in listOf(w * 6 / 100, w * 94 / 100 - 4)) {
            p.retangulo(vx, 0, 5, chaoY, Paleta.MADEIRA0)
            p.linhaV(vx + 1, 0, chaoY, Cor.misturar(Paleta.MADEIRA0, Paleta.MADEIRA1, 0.6f))
        }
        p.retangulo(0, chaoY - 3, w, 3, Paleta.MADEIRA0)
        p.linhaH(0, chaoY - 3, w, Cor.misturar(Paleta.MADEIRA0, Paleta.MADEIRA2, 0.5f))
    }

    private fun chao(p: Pincel, w: Int, h: Int, chaoY: Int) {
        val alturaTabua = 5
        for (yy in chaoY until h) {
            val t = (yy - chaoY) / alturaTabua
            val r = (yy - chaoY) % alturaTabua
            val baseCor = CHAO[t % 2]
            val emenda = (t * 29 + 7) % 41
            for (xx in 0 until w) {
                val cor = when {
                    r == alturaTabua - 1 -> Cor.misturar(baseCor, Paleta.MADEIRA0, 0.55f)
                    (xx + 41 - emenda) % 41 == 0 -> Cor.misturar(baseCor, Paleta.MADEIRA0, 0.55f)
                    r == 0 -> Cor.misturar(baseCor, Paleta.MADEIRA3, 0.3f)
                    else -> baseCor
                }
                p.ponto(xx, yy, cor)
            }
        }
        // A sombra da parede no chão.
        p.retangulo(0, chaoY, w, 2, Cor.comAlfa(Paleta.PRETO, 80))
    }

    /** Um desenho sozinho, com o contorno colorido, cortado no tamanho do desenho. */
    private fun sozinha(sprite: Sprite): Sprite {
        val img = Imagem(sprite.largura + 4, sprite.altura + 4)
        Pincel(img).sprite(sprite, 2, 2)
        contornarColorido(img)
        var x0 = img.largura
        var y0 = img.altura
        var x1 = -1
        var y1 = -1
        for (yy in 0 until img.altura) {
            for (xx in 0 until img.largura) {
                if (Cor.alfa(img[xx, yy]) == 0) continue
                x0 = minOf(x0, xx)
                y0 = minOf(y0, yy)
                x1 = maxOf(x1, xx)
                y1 = maxOf(y1, yy)
            }
        }
        if (x1 < 0) return Sprite(1, 1, IntArray(1))
        val corte = Imagem(x1 - x0 + 1, y1 - y0 + 1)
        for (yy in y0..y1) for (xx in x0..x1) corte[xx - x0, yy - y0] = img[xx, yy]
        return Sprite.de(corte)
    }

    /** Prateleira de [x0] a [x1], na altura [y], com [quantos] elmos de conjuntos que mudam de cidade para cidade. */
    private fun prateleira(p: Pincel, x0: Int, x1: Int, y: Int, quantos: Int, loja: Loja) {
        // Mãos-francesas embaixo da tábua.
        for (bx in listOf(x0 + 3, x1 - 5)) {
            p.retangulo(bx, y + 3, 2, 4, Paleta.MADEIRA0)
            p.ponto(bx + 2, y + 3, Paleta.MADEIRA0)
        }
        val conjuntos = Conjunto.entries
        val passo = (x1 - x0) / quantos
        for (i in 0 until quantos) {
            val c = conjuntos[(loja.regiao.ordinal * 5 + i * 7) % conjuntos.size]
            val elmo = sozinha(c.mapa.cabeca.sprite)
            val cx = x0 + passo / 2 + i * passo
            p.sprite(elmo, cx - elmo.largura / 2, y - elmo.altura + 1)
        }
        p.retangulo(x0, y, x1 - x0, 3, Paleta.MADEIRA2)
        p.linhaH(x0, y, x1 - x0, Paleta.MADEIRA3)
        p.linhaH(x0, y + 3, x1 - x0, Paleta.MADEIRA0)
        p.linhaH(x0, y + 4, x1 - x0, Cor.comAlfa(Paleta.PRETO, 70))
    }

    /**
     * Suporte de parede de [x0] a [x1] com 3 armas penduradas, de tipos diferentes, com a gema do
     * tier da loja. A barra passa pela frente delas, a um terço da altura, e fica no alto o bastante
     * para nenhuma arma tocar o rodapé.
     */
    private fun suporteDeArmas(p: Pincel, x0: Int, x1: Int, chaoY: Int, loja: Loja) {
        val r = loja.regiao.ordinal
        val armas = (0 until 3).map { i ->
            val daParede = DA_PAREDE.getValue(TIPOS_DA_PAREDE[(r + i) % TIPOS_DA_PAREDE.size])
            sozinha(daParede[(r * 3 + i * 2) % daParede.size].peca.recolorida(loja.tier.trocas).sprite)
        }
        val yBarra = chaoY - 5 - armas.maxOf { it.altura - it.altura / 3 }
        val passo = (x1 - x0) / 3
        for ((i, arma) in armas.withIndex()) {
            val cx = x0 + passo / 2 + i * passo
            p.sprite(arma, cx - arma.largura / 2, yBarra - arma.altura / 3)
        }
        // A barra, com as pontas presas na parede por dois suportes.
        p.retangulo(x0 - 1, yBarra, x1 - x0 + 2, 2, Paleta.MADEIRA3)
        p.linhaH(x0 - 1, yBarra + 2, x1 - x0 + 2, Paleta.MADEIRA0)
        for (bx in listOf(x0 - 2, x1)) {
            p.retangulo(bx, yBarra - 1, 2, 5, Paleta.MADEIRA0)
            p.ponto(bx, yBarra - 1, Cor.misturar(Paleta.MADEIRA0, Paleta.MADEIRA2, 0.5f))
        }
        p.linhaH(x0 - 1, yBarra + 3, x1 - x0 + 2, Cor.comAlfa(Paleta.PRETO, 60))
    }

    /** O balcão à esquerda, com o vendedor atrás, umas moedas e um livro de contas em cima. */
    private fun balcao(p: Pincel, w: Int, chaoY: Int, loja: Loja) {
        val x0 = w * 8 / 100
        val x1 = w * 46 / 100
        val topo = chaoY + 2
        val frente = 14
        val vendedor = Vendedores.sprite(loja.regiao)
        val vx = (x0 + x1) / 2
        // Atrás do balcão só aparecem a cabeça e o peito do vendedor.
        p.sprite(vendedor, vx - vendedor.largura / 2, topo + 5 - vendedor.altura)
        p.retangulo(x0, topo, x1 - x0, 3, Paleta.MADEIRA3)
        p.linhaH(x0, topo, x1 - x0, Cor.misturar(Paleta.MADEIRA3, Paleta.BRANCO, 0.25f))
        p.retangulo(x0, topo + 3, x1 - x0, frente, Paleta.MADEIRA1)
        var px = x0 + 4
        while (px < x1 - 1) {
            p.linhaV(px, topo + 3, frente, Paleta.MADEIRA0)
            px += 6
        }
        p.linhaH(x0, topo + 3, x1 - x0, Paleta.MADEIRA0)
        p.linhaH(x0, topo + 3 + frente, x1 - x0, Paleta.MADEIRA0)
        p.retangulo(x0, topo + 4 + frente, x1 - x0, 2, Cor.comAlfa(Paleta.PRETO, 90))
        // Moedas empilhadas e o livro de contas.
        val mx = x1 - 7
        for (i in 0 until 3) {
            p.linhaH(mx, topo - 1 - i, 4, if (i == 2) Paleta.OURO3 else Paleta.OURO2)
            p.ponto(mx + 3, topo - 1 - i, Paleta.OURO1)
        }
        p.retangulo(x0 + 3, topo - 2, 7, 2, Paleta.TELHA1)
        p.linhaH(x0 + 3, topo - 2, 7, Paleta.TELHA2)
        p.linhaH(x0 + 4, topo - 1, 5, Paleta.PAREDE3)
    }
}
