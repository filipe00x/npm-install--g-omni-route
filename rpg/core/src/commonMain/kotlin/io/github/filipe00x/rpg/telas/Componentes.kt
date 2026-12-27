package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.gfx.Fonte
import io.github.filipe00x.rpg.gfx.Fontes
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite

/** Os números de um personagem que aparecem na tela. */
class Ficha(
    val nome: String,
    val nivel: Int,
    val vida: Int,
    val vidaMax: Int,
    val magia: Int = 0,
    val magiaMax: Int = 0,
    val experiencia: Int = 0,
    val experienciaProxima: Int = 0,
)

/** Peças de interface montadas a partir de [Interface], usadas por mais de uma tela. */
object Componentes {

    /** Altura de uma linha de texto da fonte normal. */
    val LINHA get() = Fontes.normal.entrelinha

    /**
     * Painel de baixo (no celular) ou do rodapé (no relógio): fundo escuro com borda dupla
     * em cima, como a moldura das janelas.
     */
    fun painel(p: Pincel, x: Int, y: Int, largura: Int, altura: Int) {
        p.retangulo(x, y, largura, altura, Paleta.JANELA_FUNDO)
        p.linhaH(x, y - 1, largura, Paleta.PRETO)
        p.linhaH(x, y, largura, Paleta.JANELA_BORDA)
        p.linhaH(x, y + 1, largura, Paleta.JANELA_BORDA_INTERNA)
    }

    /** "HP" + barra + "34/40" numa linha de 5 px de altura. Devolve a largura usada. */
    fun medidor(
        p: Pincel, x: Int, y: Int, rotulo: String, larguraBarra: Int,
        valor: Int, maximo: Int, cheia: Int, escura: Int, mostrarNumero: Boolean = true,
    ): Int {
        val mini = Fontes.mini
        var cx = x
        cx += p.texto(rotulo, cx, y, Paleta.TEXTO_APAGADO, mini) + 2
        Interface.barra(p, cx, y, larguraBarra, valor, maximo, cheia, escura)
        cx += larguraBarra
        if (mostrarNumero) {
            cx += 2
            cx += p.texto("$valor/$maximo", cx, y, Paleta.TEXTO, mini)
        }
        return cx - x
    }

    /** Largura que [medidor] vai ocupar. */
    fun larguraDoMedidor(rotulo: String, larguraBarra: Int, valor: Int, maximo: Int, mostrarNumero: Boolean = true): Int {
        val mini = Fontes.mini
        val numero = if (mostrarNumero) 2 + mini.largura("$valor/$maximo") else 0
        return mini.largura(rotulo) + 2 + larguraBarra + numero
    }

    /** Pontinhos que mostram qual de [total] opções está escolhida (para a coroa do relógio). */
    fun pontos(p: Pincel, cx: Int, y: Int, total: Int, atual: Int) {
        val passo = 7
        var x = cx - ((total - 1) * passo) / 2
        for (i in 0 until total) {
            p.retangulo(x - 2, y - 2, 5, 5, Paleta.PRETO)
            if (i == atual) {
                p.retangulo(x - 1, y - 1, 3, 3, Paleta.DESTAQUE)
            } else {
                p.retangulo(x - 1, y - 1, 3, 3, Paleta.JANELA_BORDA_INTERNA)
                p.ponto(x, y, Paleta.TEXTO_APAGADO)
            }
            x += passo
        }
    }

    /**
     * Setinhas dos dois lados de uma janela, dizendo que dá para girar a coroa e trocar. As pontas
     * ficam para fora (◀ valor ▶); cada seta ocupa 3 colunas, de [xEsquerda] − 2 a [xEsquerda] e de
     * [xDireita] a [xDireita] + 2. Elas também se tocam, para quem não tem a coroa: cada uma marca um
     * alvo ([Toque.Girar], com o [grupo]) bem maior que o desenho, do tamanho de um dedo.
     */
    fun setasDeGirar(p: Pincel, xEsquerda: Int, xDireita: Int, cy: Int, grupo: Int = 0) {
        for (i in 0 until 3) {
            p.linhaV(xEsquerda - 2 + i, cy - i, 2 * i + 1, Paleta.DESTAQUE)
            p.linhaV(xDireita + 2 - i, cy - i, 2 * i + 1, Paleta.DESTAQUE)
        }
        p.alvo(xEsquerda - 9, cy - 8, 11, 17, Toque.Girar(-1, grupo))
        p.alvo(xDireita - 1, cy - 8, 11, 17, Toque.Girar(1, grupo))
    }

    /**
     * Janela de texto com várias linhas. [nome], se houver, vira uma etiqueta dourada
     * por cima da borda. Mostra a seta de "continua" quando [continua] é verdadeiro.
     */
    fun caixaDeTexto(
        p: Pincel, x: Int, y: Int, largura: Int, linhas: List<String>, linhasVisiveis: Int,
        nome: String? = null, continua: Boolean = false,
    ): Int {
        val altura = alturaDaCaixa(linhasVisiveis, comNome = nome != null)
        Interface.janela(p, x, y, largura, altura)
        for ((i, linha) in linhas.take(linhasVisiveis).withIndex()) {
            p.texto(linha, x + 6, y + 3 + i * LINHA + (if (nome != null) 2 else 0), Paleta.TEXTO)
        }
        if (nome != null) etiqueta(p, x + 6, y - SOBE_DA_ETIQUETA, nome)
        if (continua) setaDeContinuar(p, x, y, largura, altura)
        return altura
    }

    /** O quanto a etiqueta do nome sobe acima da caixa: o bastante para não cobrir os acentos da primeira linha. */
    const val SOBE_DA_ETIQUETA = 9

    /** A seta de "continua", montada na borda de baixo da caixa: nunca em cima do texto. */
    fun setaDeContinuar(p: Pincel, x: Int, y: Int, largura: Int, altura: Int, bate: Int = 0) {
        val seta = Interface.SETA_CONTINUA
        p.sprite(seta, x + largura - seta.largura - 9, y + altura - 4 + bate)
    }

    fun alturaDaCaixa(linhas: Int, comNome: Boolean = true) = linhas * LINHA + 6 + (if (comNome) 2 else 0)

    /** Etiqueta com o nome de quem fala. */
    fun etiqueta(p: Pincel, x: Int, y: Int, nome: String) {
        val largura = Fontes.normal.largura(nome) + 10
        Interface.janela(p, x, y, largura, 13, destaque = true)
        p.texto(nome, x + 5, y + 1, Paleta.DESTAQUE)
    }

    /** Retrato numa moldura. */
    fun retrato(p: Pincel, x: Int, y: Int, retrato: Sprite) {
        val w = retrato.largura + 6
        val h = retrato.altura + 6
        Interface.janela(p, x, y, w, h)
        p.retangulo(x + 2, y + 2, w - 4, h - 4, Paleta.JANELA_FUNDO_CLARO)
        p.sprite(retrato, x + 3, y + 3)
    }

    /** Texto com contorno preto em volta, para ler em cima do cenário (números de dano). */
    fun textoComContorno(p: Pincel, texto: String, x: Int, y: Int, cor: Int, fonte: Fonte = Fontes.normal) {
        for (dy in -1..1) {
            for (dx in -1..1) {
                if (dx != 0 || dy != 0) p.texto(texto, x + dx, y + dy, Paleta.PRETO, fonte)
            }
        }
        p.texto(texto, x, y, cor, fonte)
    }

    /**
     * Barra curva na borda da tela redonda, entre os raios [raioInterno] e [raioExterno].
     * Os ângulos são em graus, com 0 à direita e 90 embaixo. A barra enche a partir de
     * [inicio] na direção de [fim], na proporção [fracao].
     */
    fun arco(
        p: Pincel, cx: Int, cy: Int, raioInterno: Int, raioExterno: Int,
        inicio: Float, fim: Float, fracao: Float, cheia: Int, escura: Int,
    ) {
        val vao = kotlin.math.abs(fim - inicio)
        val sentido = if (fim >= inicio) 1f else -1f
        val borda = raioExterno + 1
        for (y in cy - borda - 1..cy + borda) {
            for (x in cx - borda - 1..cx + borda) {
                val dx = x + 0.5f - cx
                val dy = y + 0.5f - cy
                val r = kotlin.math.sqrt(dx * dx + dy * dy)
                if (r < raioInterno - 1 || r >= borda + 1) continue
                val a = kotlin.math.atan2(dy, dx) * 57.29578f
                var rel = ((a - inicio) * sentido) % 360f
                if (rel < 0f) rel += 360f
                // Uma folga de 2 graus de cada lado vira a borda preta das pontas.
                val folga = 2.5f * 57.29578f / r
                if (rel > vao + folga && rel < 360f - folga) continue
                val ponta = rel > vao || rel > 360f - folga - 0.001f
                if (r < raioInterno || r >= borda || ponta) {
                    p.ponto(x, y, Paleta.PRETO)
                    continue
                }
                val t = rel / vao
                val cor = when {
                    t > fracao -> Paleta.BARRA_VAZIA
                    r >= raioExterno - 1 -> cheia
                    else -> escura
                }
                p.ponto(x, y, cor)
            }
        }
    }

    /**
     * Texto centralizado no relógio, de [y0] até [limite]: cada linha usa a largura que o círculo
     * deixa na altura dela. Se não couber tudo, a última linha termina em reticências. Devolve o y
     * logo abaixo da última linha escrita.
     */
    fun textoNoCirculo(
        p: Pincel, ap: Aparelho, texto: String, y0: Int, limite: Int, cor: Int, margem: Int = 7, passo: Int = 11,
    ): Int {
        var y = y0
        for (linha in linhasNoCirculo(ap, texto, y0, limite, margem, passo)) {
            p.textoCentro(linha, ap.centroX, y, cor, Fontes.normal)
            y += passo
        }
        return y
    }

    /** As linhas do [textoNoCirculo]. */
    private fun linhasNoCirculo(ap: Aparelho, texto: String, y0: Int, limite: Int, margem: Int, passo: Int): List<String> {
        val f = Fontes.normal
        val palavras = texto.split(' ').filter { it.isNotEmpty() }
        val linhas = mutableListOf<String>()
        var i = 0
        var y = y0
        while (i < palavras.size && y + passo <= limite) {
            val largura = 2 * ap.meiaLarguraNaFaixa(y, y + passo - 1) - 2 * margem
            var linha = palavras[i++]
            while (i < palavras.size && f.largura("$linha ${palavras[i]}") <= largura) linha += " " + palavras[i++]
            // A última linha que cabe, se ainda sobram palavras, termina em reticências.
            if (i < palavras.size && y + 2 * passo > limite) linha = caber("$linha ${palavras[i]}", largura)
            linhas += linha
            y += passo
        }
        return linhas
    }

    /** Se o [texto] inteiro cabe no [textoNoCirculo] com essas medidas. */
    fun cabeNoCirculo(ap: Aparelho, texto: String, y0: Int, limite: Int, margem: Int = 7, passo: Int = 11): Boolean =
        linhasNoCirculo(ap, texto, y0, limite, margem, passo).joinToString(" ") == texto.split(' ').filter { it.isNotEmpty() }.joinToString(" ")
}
