package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.combate.Habilidades
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.itens.Espaco
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.itens.Item
import io.github.filipe00x.rpg.itens.ItemDeArma
import io.github.filipe00x.rpg.itens.ItemDeArmadura
import io.github.filipe00x.rpg.itens.Loja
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
 * atributos, em verde ou vermelho comparados com o que o herói usa no mesmo espaço, e a habilidade;
 * as armas mostram tudo o que dão ao herói: a habilidade simples, a forte, a ult e o benefício. No
 * relógio, a bezel troca a peça e um toque nela vira a página da habilidade ([detalhes]); nas armas,
 * cada toque passa para a próxima ([dom]). No celular, as quatro ficam numa fileira de botões.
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
    /** Nas armas, qual das [DONS_DA_ARMA] coisas que ela dá está aberta: a simples, a forte, a ult ou o benefício. */
    val dom: Int = 0,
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

    /** O nome da habilidade, a etiqueta (ativa, passiva ou benefício), o que ela faz e o desenho do botão dela. */
    private class Habilidade(val nome: String, val etiqueta: String, val descricao: String, val icone: Sprite, val cor: Int = Paleta.DESTAQUE)

    /** Tudo o que a peça dá: nas armaduras, uma habilidade; nas armas, a simples, a forte, a ult e o benefício. */
    private val dons: List<Habilidade> = when (val i = item) {
        is ItemDeArmadura -> listOf(
            i.ativa?.let { Habilidade(it.nome, "ATIVA · ${it.recarga} S", it.descricao, IconesDasHabilidades.PEITO) }
                ?: i.passiva!!.let { Habilidade(it.nome, "PASSIVA", it.descricao, iconeDoEspaco(i)) },
        )
        is ItemDeArma -> Habilidades.daArma(i.arma).let { listOf(it.simples, it.forte) }.map {
            Habilidade(it.nome, "${it.espaco.nome.uppercase()} · ${it.recarga} S", it.descricao, IconesDasHabilidades.de(it))
        } + Habilidades.ultDa(i.arma).let { Habilidade(it.nome, "ULT · ENERGIA", it.descricao, IconesDasHabilidades.de(it), Paleta.ENERGIA_CLARA) } +
            i.passiva!!.let { Habilidade(it.nome, "BENEFÍCIO", it.descricao, IconesDasHabilidades.BENEFICIO, Paleta.VIDA) }
    }

    /** A que está aberta agora. */
    private val habilidade: Habilidade = dons[dom.coerceIn(dons.indices)]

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

    private fun iconeDoTipo(t: TipoDeArma): Sprite = IconesDasHabilidades.daArma(t)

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
        // A loja com o vendedor atrás do balcão e o herói no tapete, provando a peça.
        Interior.relogio(p, w, pesY, loja, heroi)

        // O vendedor e o tier no alto.
        val f = Fontes.normal
        val m = Fontes.mini
        val titulo = loja.vendedor
        val larguraTitulo = f.largura(titulo) + 30
        val yTitulo = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(larguraTitulo / 2 + 3) + 1
        Interface.janela(p, cx - larguraTitulo / 2, yTitulo, larguraTitulo, 14)
        // No relógio, um toque no vendedor passa para a próxima aba (armas, placas, couro, tecido).
        p.alvo(cx - larguraTitulo / 2, yTitulo - 3, larguraTitulo, 18, Toque.Aba((secao.ordinal + 1) % SecaoDaLoja.entries.size))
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
        Componentes.setasDeGirar(p, cx - lg / 2 - 7, cx + lg / 2 + 6, yGrupo + 2, grupo = 1)

        if (detalhes) {
            p.alvo(0, yGrupo + 10, w, ap.altura - yGrupo - 10, Toque.Detalhes)
            paginaDaHabilidade(p, ap, yGrupo + 12, habilidade)
            return
        }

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
        // Um toque no herói ou na peça abre a página da habilidade.
        p.alvo(0, yGrupo + 10, w, yBotao - 2 - (yGrupo + 10), Toque.Detalhes)
        botaoDeComprar(p, cx - larguraBotao / 2, yBotao, larguraBotao, 16)
        p.alvo(cx - larguraBotao / 2, yBotao - 2, larguraBotao, 20, Toque.Confirmar)
    }

    /** No relógio: uma habilidade da peça, com o desenho e o texto inteiro, e o que a peça pede. */
    private fun paginaDaHabilidade(p: Pincel, ap: Aparelho, y0: Int, h: Habilidade) {
        val f = Fontes.normal
        val m = Fontes.mini
        val cx = ap.centroX
        Componentes.painel(p, 0, y0, ap.largura, ap.altura - y0)
        var y = y0 + 5
        p.textoCentro(item.nome, cx, y, Paleta.TEXTO_APAGADO, f)
        y += 12
        val larguraDoNome = h.icone.largura + 4 + f.largura(h.nome)
        p.sprite(h.icone, cx - larguraDoNome / 2, y + 6 - h.icone.altura / 2)
        p.texto(h.nome, cx - larguraDoNome / 2 + h.icone.largura + 4, y, h.cor, f)
        y += 14
        p.textoCentro(h.etiqueta, cx, y, Paleta.TEXTO_APAGADO, m)
        y += 9
        // O texto vai até onde o requisito ainda cabe, embaixo; no relógio menor, corta com reticências.
        y = Componentes.textoNoCirculo(p, ap, h.descricao, y, ap.ultimaLinhaComMeiaLargura(36) - 9, Paleta.TEXTO)
        y += 2
        if (dons.size > 1) Componentes.pontos(p, cx, y0 + 1, dons.size, dom.coerceIn(dons.indices))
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
        // O painel é mais alto que o das outras telas: as armas mostram quatro coisas, com o texto inteiro. A cena tem o
        // mesmo tamanho em todas as abas, para nada pular ao trocar.
        val alturaCena = minOf(ap.alturaDaCenaNoCelular, ap.altura - topo - ap.margemBase - PAINEL)
        p.retangulo(0, 0, w, topo, Paleta.PRETO)

        // A cena é desenhada na metade da resolução e ampliada 2×, como na criação do herói: o
        // herói e o vendedor ficam grandes sem misturar tamanhos de pixel.
        val meia = Imagem((w + 1) / 2, (alturaCena + 1) / 2)
        val lugar = Interior.celular(Pincel(meia), meia.largura, meia.altura, loja, heroi)
        p.recortado(0, topo, w, alturaCena) { p.ampliada(meia, 0, topo, 2) }

        // No alto, como na criação: a cidade e o tier da loja, com a gema.
        val f = Fontes.normal
        val m = Fontes.mini
        val cidade = loja.regiao.cidade
        val larguraTitulo = f.largura(cidade) + 16 + 9 + m.largura(loja.tier.nome)
        val xTitulo = w / 2 - larguraTitulo / 2
        Interface.janela(p, xTitulo, topo + 6, larguraTitulo, 15)
        p.texto(cidade, xTitulo + 8, topo + 8, Paleta.TEXTO)
        val xGema = xTitulo + 8 + f.largura(cidade) + 4
        Gema.desenhar(p, xGema, topo + 11, loja.tier)
        p.texto(loja.tier.nome, xGema + 7, topo + 11, Paleta.DESTAQUE, m)

        // O nome do vendedor, numa etiqueta em cima da cabeça dele, como nos diálogos; nas telas baixas, onde ali já está o
        // nome da cidade, numa placa na frente do balcão.
        val nome = "${loja.vendedor}, ${loja.oficio}"
        val larguraNome = f.largura(nome) + 10
        val xNome = (lugar.vendedorX * 2 - larguraNome / 2).coerceIn(4, w - 4 - larguraNome)
        val yNome = (topo + lugar.vendedorTopo * 2 - 15).let { if (it >= topo + 23) it else topo + alturaCena - 24 }
        Componentes.etiqueta(p, xNome, yNome, nome)

        // Painel de baixo.
        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val base = ap.altura - ap.margemBase - 4
        var y = yPainel + 5

        // Abas.
        val larguraAba = (w - 12 - 3 * 3) / 4
        for ((i, s) in SecaoDaLoja.entries.withIndex()) {
            Interface.botao(p, 6 + i * (larguraAba + 3), y, larguraAba, 15, s.rotulo, selecionado = s == secao)
            p.alvo(6 + i * (larguraAba + 3), y - 2, larguraAba, 18, Toque.Aba(i))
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
        Componentes.setasDeGirar(p, w / 2 - lg / 2 - 7, w / 2 + lg / 2 + 6, y + 3, grupo = 1)
        p.texto(contagem, w - 8 - m.largura(contagem), y + 1, Paleta.TEXTO_APAGADO, m)
        y += 10

        // A lista.
        val linha = 11
        val alturaLista = itens.size * linha + 4
        Interface.janela(p, 6, y, w - 12, alturaLista)
        for ((i, it) in itens.withIndex()) {
            val ly = y + 2 + i * linha
            val escolhido = i == selecionado.coerceIn(itens.indices)
            p.alvo(8, ly, w - 16, linha, Toque.Opcao(i))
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
        val fundo = y + alturaDetalhe - 4
        // Nas armas, uma fileira com o que ela dá: tocar num desenho abre o texto dele.
        if (dons.size > 1) {
            val vao = 3
            val lado = (w - 24 - vao * (dons.size - 1)) / dons.size
            for ((i, d) in dons.withIndex()) {
                val bx = 12 + i * (lado + vao)
                Interface.janela(p, bx, dy, lado, ALTURA_DO_DOM, destaque = d === habilidade)
                p.sprite(d.icone, bx + (lado - d.icone.largura) / 2, dy + (ALTURA_DO_DOM - d.icone.altura) / 2)
                p.alvo(bx - 1, dy - 2, lado + 2, ALTURA_DO_DOM + 4, Toque.Valor(GRUPO_DOS_DONS, i))
            }
            dy += ALTURA_DO_DOM + 2
        }
        val h = habilidade
        p.texto(caber(h.nome, w - 28 - m.largura(h.etiqueta)), 12, dy, h.cor, f)
        p.texto(h.etiqueta, w - 12 - m.largura(h.etiqueta), dy + 4, Paleta.TEXTO_APAGADO, m)
        dy += 11
        dy = descricaoNaJanela(p, h.descricao, 12, dy, w - 26, ((fundo - dy) / 10).coerceAtLeast(1))
        // No pé da janela, se sobrar lugar: a peça que o herói usa, com que as cores comparam.
        val yUsando = y + alturaDetalhe - 14
        // (A linha de cima vai até dy, com as pernas do g e do p: o traço fica 1 px abaixo disso.)
        if (!equipado(item) && dy + 4 <= yUsando) {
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
        p.alvo(xBotao, yCompra, larguraBotao, alturaCompra, Toque.Confirmar)
        if (podeComprar) {
            val c = "COMPRAR"
            p.texto(c, xBotao - 6 - m.largura(c), yCompra + 8, Paleta.TEXTO_APAGADO, m)
        }
    }

    /**
     * Escreve até [linhas] linhas de [texto] a partir de [y]; se não couber tudo, a última termina em
     * reticências. Devolve o y de baixo.
     */
    private fun descricaoNaJanela(p: Pincel, texto: String, x: Int, y: Int, largura: Int, linhas: Int): Int {
        val f = Fontes.normal
        val todas = f.quebrar(texto, largura)
        var dy = y
        for ((i, l) in todas.take(linhas).withIndex()) {
            val corta = i == linhas - 1 && todas.size > linhas
            p.texto(if (corta) caber(l + " " + todas[i + 1], largura) else l, x, dy, Paleta.TEXTO, f)
            dy += 10
        }
        return dy
    }

    companion object {
        /** Quantas coisas uma arma dá ao herói: a simples, a forte, a ult e o benefício. */
        const val DONS_DA_ARMA = 4

        /** O grupo dos toques nos desenhos do que a arma dá. */
        const val GRUPO_DOS_DONS = 2

        /** A altura do painel de baixo do celular: as 7 armas do grupo e o texto mais longo cabem inteiros. */
        private const val PAINEL = 234
        private const val ALTURA_DO_DOM = 19
    }
}

/** Corta [texto] com reticências para caber em [larguraMax] (os nomes mais longos nos celulares estreitos). */
internal fun caber(texto: String, larguraMax: Int): String {
    val f = Fontes.normal
    if (f.largura(texto) <= larguraMax) return texto
    var corte = texto
    while (corte.isNotEmpty() && f.largura(corte.trimEnd() + "…") > larguraMax) corte = corte.dropLast(1)
    return corte.trimEnd() + "…"
}
