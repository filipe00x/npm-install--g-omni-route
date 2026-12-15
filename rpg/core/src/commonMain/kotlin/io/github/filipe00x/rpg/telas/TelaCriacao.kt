package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel

/** O que se escolhe na criação do personagem. */
enum class CampoDaCriacao(val rotulo: String) {
    NOME("NOME"), GENERO("GÊNERO"), PELE("PELE"), CABELO("CABELO"), PENTEADO("PENTEADO"), ROUPA("ROUPA"),
}

/**
 * Criação do personagem, antes da jornada: nome, herói ou heroína, cor da pele, cor e corte do
 * cabelo e a roupa inicial (a que o herói usa sem armadura). O herói aparece grande e muda na hora.
 * No relógio, a bezel troca a opção do campo escolhido; no celular, tudo fica no painel.
 */
class TelaCriacao(
    val aparencia: Aparencia,
    val campo: CampoDaCriacao,
) {
    fun desenhar(p: Pincel, ap: Aparelho) = if (ap.redondo) relogio(p, ap) else celular(p, ap)

    private val heroi by lazy { Heroi.grande(aparencia) }

    /** Fundo: o Vale do Trigo ao amanhecer, com o herói de pé numa clareira. */
    private fun cenario(p: Pincel, largura: Int, altura: Int, pesY: Int) {
        CenarioBatalha.desenhar(p, 0, 0, largura, altura, horizonte = pesY - 12)
        CenarioBatalha.clareira(p, largura / 2, pesY - 1, 20, 4)
        p.elipseCheia(largura / 2, pesY, 13, 2, Cor.comAlfa(Paleta.PRETO, 80))
        p.sprite(heroi, largura / 2 - Heroi.LARGURA / 2 + 2, pesY + 2 - Heroi.ALTURA)
    }

    /** Amostra de cor, como uma pedrinha: o tom do meio, com luz no alto e sombra embaixo. */
    private fun amostra(p: Pincel, x: Int, y: Int, lado: Int, rampa: IntArray, escolhida: Boolean) {
        Interface.janela(p, x, y, lado, lado, destaque = escolhida)
        val i = x + 2
        val j = y + 2
        val l = lado - 4
        val faixa = maxOf(1, l / 8)
        p.retangulo(i, j, l, l, Cor.rgb(rampa[2]))
        p.retangulo(i, j, l, faixa, Cor.rgb(rampa[3]))
        p.retangulo(i, j, faixa, l, Cor.rgb(rampa[3]))
        p.retangulo(i, j + l - faixa, l, faixa, Cor.rgb(rampa[1]))
        p.retangulo(i + l - faixa, j + faixa, faixa, l - faixa, Cor.rgb(rampa[1]))
        // Nas amostras grandes, um brilho no canto de cima.
        if (l >= 12) p.retangulo(i + faixa + 1, j + faixa + 1, 2, 2, Cor.misturar(Cor.rgb(rampa[3]), Paleta.BRANCO, 0.5f))
    }

    // ---- Relógio ------------------------------------------------------------------------

    private fun relogio(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val cx = ap.centroX
        val pesY = ap.altura * 50 / 100
        cenario(p, w, ap.altura, pesY)

        // Nome numa plaquinha no alto.
        val fonte = Fontes.normal
        val nome = aparencia.nome
        val larguraNome = maxOf(fonte.largura(nome) + 14, 56)
        val yNome = ap.altura - 1 - ap.ultimaLinhaComMeiaLargura(larguraNome / 2 + 3) + 1
        Interface.janela(p, cx - larguraNome / 2, yNome, larguraNome, 15, destaque = campo == CampoDaCriacao.NOME)
        p.textoCentro(nome, cx, yNome + 2, if (campo == CampoDaCriacao.NOME) Paleta.DESTAQUE else Paleta.TEXTO)
        p.alvo(cx - larguraNome / 2, yNome - 2, larguraNome, 19, Toque.Nome)

        // Painel de baixo: as abas dos campos e a opção escolhida. As abas giram como um carrossel:
        // a escolhida fica no meio, com a de antes e a de depois dos lados.
        val yPainel = pesY + 6
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val m = Fontes.mini
        val abas = CampoDaCriacao.entries.filter { it != CampoDaCriacao.NOME }
        val atual = abas.indexOf(campo).coerceAtLeast(0)
        val yAbas = yPainel + 5
        val vao = 7
        val meio = abas[atual].rotulo
        p.texto(meio, cx - m.largura(meio) / 2, yAbas, Paleta.DESTAQUE, m)
        p.linhaH(cx - m.largura(meio) / 2 - 1, yAbas + m.altura + 1, m.largura(meio) + 2, Paleta.DESTAQUE)
        if (atual > 0) {
            val t = abas[atual - 1].rotulo
            val x = cx - m.largura(meio) / 2 - vao - m.largura(t)
            p.texto(t, x, yAbas, Paleta.TEXTO_APAGADO, m)
            p.alvo(x - 4, yAbas - 4, m.largura(t) + 7, m.altura + 7, Toque.Aba(abas[atual - 1].ordinal))
        }
        if (atual < abas.lastIndex) {
            val t = abas[atual + 1].rotulo
            val x = cx + (m.largura(meio) + 1) / 2 + vao
            p.texto(t, x, yAbas, Paleta.TEXTO_APAGADO, m)
            p.alvo(x - 3, yAbas - 4, m.largura(t) + 7, m.altura + 7, Toque.Aba(abas[atual + 1].ordinal))
        }

        val yValor = yAbas + 11
        fun girar(nome: String, total: Int, indice: Int) {
            val largura = fonte.largura(nome) + 16
            Interface.janela(p, cx - largura / 2, yValor, largura, 15, destaque = true)
            p.textoCentro(nome, cx, yValor + 2, Paleta.DESTAQUE)
            Componentes.setasDeGirar(p, cx - largura / 2 - 4, cx + largura / 2 + 3, yValor + 7, grupo = campo.ordinal)
            Componentes.pontos(p, cx, yValor + 22, total, indice)
        }
        when (campo) {
            CampoDaCriacao.PELE, CampoDaCriacao.NOME -> linhaDeAmostras(
                p, cx, yValor, TomDePele.entries.map { it.rampa }, aparencia.pele.ordinal, 12, aparencia.pele.nome,
                CampoDaCriacao.PELE,
            )
            CampoDaCriacao.CABELO -> linhaDeAmostras(
                p, cx, yValor, CorDoCabelo.entries.map { it.rampa }, aparencia.cabelo.ordinal, 10, aparencia.cabelo.nome,
                CampoDaCriacao.CABELO,
            )
            CampoDaCriacao.GENERO -> girar(aparencia.genero.nome, Genero.entries.size, aparencia.genero.ordinal)
            CampoDaCriacao.PENTEADO -> girar(aparencia.penteado.nome, Penteado.entries.size, aparencia.penteado.ordinal)
            CampoDaCriacao.ROUPA -> girar(aparencia.roupa.nome, RoupaInicial.entries.size, aparencia.roupa.ordinal)
        }

        // Botão para começar, o mais embaixo que o círculo deixar.
        val larguraBotao = 74
        val base = minOf(ap.ultimaLinhaComMeiaLargura(larguraBotao / 2 + 2), ap.altura - 8)
        Interface.botao(p, cx - larguraBotao / 2, base - 16, larguraBotao, 17, "Começar", selecionado = false)
        p.alvo(cx - larguraBotao / 2, base - 18, larguraBotao, 21, Toque.Confirmar)
    }

    /** Amostras lado a lado, com o nome da escolhida embaixo e setinhas de girar nas pontas. */
    private fun linhaDeAmostras(
        p: Pincel, cx: Int, y: Int, rampas: List<IntArray>, escolhida: Int, lado: Int, nome: String, c: CampoDaCriacao,
    ) {
        val vao = 2
        val total = rampas.size * lado + (rampas.size - 1) * vao
        var x = cx - total / 2
        for ((i, r) in rampas.withIndex()) {
            amostra(p, x, y, lado, r, i == escolhida)
            p.alvo(x - 1, y - 2, lado + vao, lado + 4, Toque.Valor(c.ordinal, i))
            x += lado + vao
        }
        Componentes.setasDeGirar(p, cx - total / 2 - 4, cx + total / 2 + 3, y + lado / 2, grupo = c.ordinal)
        p.textoCentro(nome, cx, y + lado + 1, Paleta.TEXTO)
    }

    // ---- Celular ------------------------------------------------------------------------

    private fun celular(p: Pincel, ap: Aparelho) {
        val w = ap.largura
        val topo = ap.margemTopo
        val alturaCena = ap.alturaDaCenaNoCelular
        p.retangulo(0, 0, w, topo, Paleta.PRETO)

        // A cena é desenhada na metade da resolução e ampliada 2×, para o herói ficar grande
        // sem misturar tamanhos de pixel. Arredonda para cima: com largura ímpar, a última
        // coluna também fica coberta (o recorte corta a sobra).
        val meia = Imagem((w + 1) / 2, (alturaCena + 1) / 2)
        val q = Pincel(meia)
        cenario(q, meia.largura, meia.altura, pesY = meia.altura * 86 / 100)
        p.recortado(0, topo, w, alturaCena) { p.ampliada(meia, 0, topo, 2) }
        val titulo = "Crie o seu herói"
        val f = Fontes.normal
        Interface.janela(p, w / 2 - f.largura(titulo) / 2 - 8, topo + 6, f.largura(titulo) + 16, 15)
        p.textoCentro(titulo, w / 2, topo + 8, Paleta.TEXTO)

        val yPainel = topo + alturaCena
        Componentes.painel(p, 0, yPainel, w, ap.altura - yPainel)
        val m = Fontes.mini
        val base = ap.altura - ap.margemBase - 4
        val alturaComecar = 24

        // Amostras grandes, boas para o dedo: as 8 cores de cabelo enchem a largura, se a altura deixar.
        val maisAmostras = CorDoCabelo.entries.size
        val fixos = (7 + 17) + (7 + 19) + (7 + 19 + 13)
        val livre = base - alturaComecar - (yPainel + 6) - fixos - 5 * 4
        val lado = minOf(22, (w - 12 - (maisAmostras - 1) * 4) / maisAmostras, livre / 2 - 7)
        val passo = lado + 4
        // O espaço que sobra no painel fica dividido entre os campos.
        val alturaDosCampos = fixos + 2 * (7 + lado)
        val vao = ((base - alturaComecar - (yPainel + 6) - alturaDosCampos) / 5).coerceIn(4, 14)
        var y = yPainel + 6

        fun rotulo(texto: String, c: CampoDaCriacao, x: Int = 8, avancar: Boolean = true) {
            p.texto(texto, x, y, if (campo == c) Paleta.DESTAQUE else Paleta.TEXTO_APAGADO, m)
            if (avancar) y += 7
        }

        // Nome.
        rotulo("NOME", CampoDaCriacao.NOME)
        Interface.janela(p, 6, y, w - 12, 17, destaque = campo == CampoDaCriacao.NOME)
        p.alvo(6, y, w - 12, 17, Toque.Nome)
        p.texto(aparencia.nome, 12, y + 3, Paleta.TEXTO)
        val dica = "TOQUE PARA ESCREVER"
        p.texto(dica, w - 12 - m.largura(dica), y + 6, Paleta.TEXTO_APAGADO, m)
        y += 17 + vao

        // Herói ou heroína e o penteado, lado a lado, cada um com setas de girar.
        val meiaLargura = (w - 12 - 6) / 2
        rotulo("GÊNERO", CampoDaCriacao.GENERO, avancar = false)
        rotulo("PENTEADO", CampoDaCriacao.PENTEADO, x = 6 + meiaLargura + 6 + 2)
        val lados = listOf(aparencia.genero.nome to CampoDaCriacao.GENERO, aparencia.penteado.nome to CampoDaCriacao.PENTEADO)
        for ((i, par) in lados.withIndex()) {
            val (texto, c) = par
            val x0 = 6 + i * (meiaLargura + 6) + 6
            val largura = meiaLargura - 12
            Interface.botao(p, x0, y, largura, 19, texto, selecionado = campo == c)
            p.alvo(x0, y, largura, 19, Toque.Girar(1, c.ordinal))
            Componentes.setasDeGirar(p, x0 - 3, x0 + largura + 2, y + 9, grupo = c.ordinal)
        }
        y += 19 + vao

        // Pele e cabelo.
        rotulo("PELE: " + aparencia.pele.nome.uppercase(), CampoDaCriacao.PELE)
        var x = 6
        for (t in TomDePele.entries) {
            amostra(p, x, y, lado, t.rampa, t == aparencia.pele)
            p.alvo(x - 2, y - 2, passo, lado + 4, Toque.Valor(CampoDaCriacao.PELE.ordinal, t.ordinal))
            x += passo
        }
        y += lado + vao
        rotulo("CABELO: " + aparencia.cabelo.nome.uppercase(), CampoDaCriacao.CABELO)
        x = 6
        for (c in CorDoCabelo.entries) {
            amostra(p, x, y, lado, c.rampa, c == aparencia.cabelo)
            p.alvo(x - 2, y - 2, passo, lado + 4, Toque.Valor(CampoDaCriacao.CABELO.ordinal, c.ordinal))
            x += passo
        }
        y += lado + vao

        // Roupa inicial.
        rotulo("ROUPA INICIAL", CampoDaCriacao.ROUPA)
        val larguraBotao = (w - 12 - 2 * 4) / 3
        for ((i, r) in RoupaInicial.entries.withIndex()) {
            Interface.botao(p, 6 + i * (larguraBotao + 4), y, larguraBotao, 19, r.nome, selecionado = r == aparencia.roupa)
            p.alvo(6 + i * (larguraBotao + 4), y, larguraBotao, 19, Toque.Valor(CampoDaCriacao.ROUPA.ordinal, i))
        }
        y += 22
        p.textoCentro(aparencia.roupa.descricao, w / 2, y - 2, Paleta.TEXTO_APAGADO)
        y += 10 + vao

        // Começar.
        val yComecar = maxOf(y, base - alturaComecar)
        Interface.botao(p, 30, yComecar, w - 60, alturaComecar, "Começar a jornada", Interface.SETA_DIREITA, selecionado = true)
        p.alvo(30, yComecar, w - 60, alturaComecar, Toque.Confirmar)
    }
}
