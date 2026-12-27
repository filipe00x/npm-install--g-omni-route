package io.github.filipe00x.rpg.gfx

import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Ferramentas de desenho sobre uma [Imagem], com recorte e deslocamento.
 *
 * Com [camada], a imagem é uma camada transparente que vai por cima de outra (a interface da luta, por
 * cima do mundo): o que se desenha translúcido sobre o vazio continua translúcido. Sem ela, o vazio
 * conta como preto, como sempre foi nas telas de uma camada só.
 */
class Pincel(val alvo: Imagem, val camada: Boolean = false) {
    private var recX0 = 0
    private var recY0 = 0
    private var recX1 = alvo.largura
    private var recY1 = alvo.altura

    /** Deslocamento somado a tudo que é desenhado (usado como câmera). */
    var dx = 0
    var dy = 0

    /**
     * A luz do quadro, nas telas que têm uma: o que se desenha [brilhando] também ilumina em volta. Sem ela (nos menus,
     * em alguns testes), nada muda no desenho.
     */
    var luz: CamadaDeLuz? = null
    private var brilho = 0f

    /** Executa [bloco] com tudo o que ele desenhar soltando luz, da cor de cada pixel, com esta [forca]. */
    fun brilhando(forca: Float = 1f, bloco: () -> Unit) {
        val antes = brilho
        brilho = if (luz == null) 0f else forca / 255f
        try {
            bloco()
        } finally {
            brilho = antes
        }
    }

    /** Um halo de luz em volta de ([x], [y]), nas coordenadas do desenho. */
    fun halo(x: Float, y: Float, raio: Float, cor: Int, forca: Float) {
        val l = luz ?: return
        l.brilho(x + dx + l.cameraX, y + dy + l.cameraY, raio, raio, cor, forca)
    }

    /** Um disco que engole a luz em volta de ([x], [y]): o eclipse continua preto no meio da coroa acesa. */
    fun breu(x: Float, y: Float, raio: Float) {
        val l = luz ?: return
        l.tapar(x + dx + l.cameraX, y + dy + l.cameraY, raio)
    }

    /** Um disco com luz própria em volta de ([x], [y]): o sol aparece com as cores dele, sem o escuro do mundo nem o clarão dos outros. */
    fun aceso(x: Float, y: Float, raio: Float) {
        val l = luz ?: return
        l.tapar(x + dx + l.cameraX, y + dy + l.cameraY, raio, aceso = true)
    }

    /** Limita o desenho a um retângulo, em coordenadas da imagem. */
    fun recortar(x: Int, y: Int, largura: Int, altura: Int) {
        recX0 = maxOf(0, x)
        recY0 = maxOf(0, y)
        recX1 = minOf(alvo.largura, x + largura)
        recY1 = minOf(alvo.altura, y + altura)
    }

    fun semRecorte() {
        recX0 = 0
        recY0 = 0
        recX1 = alvo.largura
        recY1 = alvo.altura
    }

    /**
     * Executa [bloco] desenhando só dentro deste retângulo (nas coordenadas atuais, com o
     * deslocamento) e também dentro do recorte que já existia. Depois volta ao recorte anterior.
     */
    fun recortado(x: Int, y: Int, largura: Int, altura: Int, bloco: () -> Unit) {
        val x0 = recX0
        val y0 = recY0
        val x1 = recX1
        val y1 = recY1
        recX0 = maxOf(x0, x + dx)
        recY0 = maxOf(y0, y + dy)
        recX1 = minOf(x1, x + dx + largura)
        recY1 = minOf(y1, y + dy + altura)
        try {
            bloco()
        } finally {
            recX0 = x0
            recY0 = y0
            recX1 = x1
            recY1 = y1
        }
    }

    /**
     * Os lugares de toque da tela. Enquanto desenha, cada tela marca aqui onde ficam os seus botões,
     * com uma [Alvo.chave] que diz o que o botão é; o jogo procura nesta lista o botão que o jogador
     * tocou. Sem a lista, marcar não faz nada (os prints, por exemplo, não precisam dela).
     */
    var alvos: MutableList<Alvo>? = null

    /** Marca um lugar de toque, nas coordenadas atuais (com o deslocamento). */
    fun alvo(x: Int, y: Int, largura: Int, altura: Int, chave: Any) {
        alvos?.add(Alvo(x + dx, y + dy, largura, altura, chave))
    }

    /** Marca um botão redondo, de centro ([cx], [cy]) e [raio], como um quadrado um pouco maior. */
    fun alvoRedondo(cx: Int, cy: Int, raio: Int, chave: Any) = alvo(cx - raio - 1, cy - raio - 1, 2 * raio + 3, 2 * raio + 3, chave)

    /** Executa [bloco] com tudo deslocado em ([ddx], [ddy]). */
    fun deslocado(ddx: Int, ddy: Int, bloco: () -> Unit) {
        dx += ddx
        dy += ddy
        try {
            bloco()
        } finally {
            dx -= ddx
            dy -= ddy
        }
    }

    fun ponto(x: Int, y: Int, cor: Int) {
        val ax = x + dx
        val ay = y + dy
        if (ax < recX0 || ay < recY0 || ax >= recX1 || ay >= recY1) return
        val a = cor ushr 24
        if (a == 0) return
        val i = ay * alvo.largura + ax
        alvo.pixels[i] = if (a == 0xFF) cor else misturar(alvo.pixels[i], cor, a)
        if (brilho > 0f) luz?.irradiar(ax, ay, cor, a * brilho)
    }

    /** O mesmo [ponto], que não solta luz nem dentro de [brilhando]: a fumaça no meio do fogo. */
    fun pontoApagado(x: Int, y: Int, cor: Int) {
        val antes = brilho
        brilho = 0f
        ponto(x, y, cor)
        brilho = antes
    }

    /** A [cor] translúcida, de opacidade [a], por cima do [fundo]. */
    private fun misturar(fundo: Int, cor: Int, a: Int): Int =
        if (camada && fundo ushr 24 != 0xFF) Cor.sobre(fundo, cor) else Cor.misturar(fundo, cor, a / 255f)

    /** Lê a cor já desenhada (com o deslocamento aplicado). Fora da imagem, devolve transparente. */
    fun ler(x: Int, y: Int): Int {
        val ax = x + dx
        val ay = y + dy
        return if (alvo.dentro(ax, ay)) alvo[ax, ay] else Cor.TRANSPARENTE
    }

    fun retangulo(x: Int, y: Int, largura: Int, altura: Int, cor: Int) {
        val x0 = maxOf(x + dx, recX0)
        val y0 = maxOf(y + dy, recY0)
        val x1 = minOf(x + dx + largura, recX1)
        val y1 = minOf(y + dy + altura, recY1)
        if (x0 >= x1 || y0 >= y1) return
        val a = cor ushr 24
        if (a == 0) return
        for (yy in y0 until y1) {
            val base = yy * alvo.largura
            for (xx in x0 until x1) {
                alvo.pixels[base + xx] = if (a == 0xFF) cor else misturar(alvo.pixels[base + xx], cor, a)
                if (brilho > 0f) luz?.irradiar(xx, yy, cor, a * brilho)
            }
        }
    }

    fun linhaH(x: Int, y: Int, largura: Int, cor: Int) = retangulo(x, y, largura, 1, cor)

    fun linhaV(x: Int, y: Int, altura: Int, cor: Int) = retangulo(x, y, 1, altura, cor)

    fun moldura(x: Int, y: Int, largura: Int, altura: Int, cor: Int) {
        linhaH(x, y, largura, cor)
        linhaH(x, y + altura - 1, largura, cor)
        linhaV(x, y + 1, altura - 2, cor)
        linhaV(x + largura - 1, y + 1, altura - 2, cor)
    }

    /** Linha entre dois pontos (Bresenham). */
    fun linha(x0: Int, y0: Int, x1: Int, y1: Int, cor: Int) {
        var x = x0
        var y = y0
        val ddx = kotlin.math.abs(x1 - x0)
        val ddy = -kotlin.math.abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var erro = ddx + ddy
        while (true) {
            ponto(x, y, cor)
            if (x == x1 && y == y1) break
            val e2 = 2 * erro
            if (e2 >= ddy) { erro += ddy; x += sx }
            if (e2 <= ddx) { erro += ddx; y += sy }
        }
    }

    fun circuloCheio(cx: Int, cy: Int, raio: Int, cor: Int) {
        for (yy in -raio..raio) {
            val meia = sqrt((raio * raio - yy * yy).toFloat() + raio * 0.8f).toInt()
            linhaH(cx - meia, cy + yy, 2 * meia + 1, cor)
        }
    }

    fun elipseCheia(cx: Int, cy: Int, raioX: Int, raioY: Int, cor: Int) {
        for (yy in -raioY..raioY) {
            // Uma elipse achatada até virar linha tem a largura inteira.
            val t = if (raioY == 0) 1f else 1f - (yy * yy).toFloat() / (raioY * raioY).toFloat()
            val meia = (raioX * sqrt(t.coerceAtLeast(0f))).roundToInt()
            linhaH(cx - meia, cy + yy, 2 * meia + 1, cor)
        }
    }

    fun sprite(s: Sprite, x: Int, y: Int, espelhar: Boolean = false, tinta: Int? = null) {
        // Só a parte do desenho que cai dentro do recorte.
        val ax = x + dx
        val ay = y + dy
        val sx0 = maxOf(0, recX0 - ax)
        val sy0 = maxOf(0, recY0 - ay)
        val sx1 = minOf(s.largura, recX1 - ax)
        val sy1 = minOf(s.altura, recY1 - ay)
        if (sx0 >= sx1 || sy0 >= sy1) return
        for (sy in sy0 until sy1) {
            for (sx in sx0 until sx1) {
                val c = s.pixels[sy * s.largura + if (espelhar) s.largura - 1 - sx else sx]
                if (c ushr 24 == 0) continue
                ponto(x + sx, y + sy, tinta ?: c)
            }
        }
    }

    /** Copia uma imagem inteira; só percorre a parte que cai dentro do recorte. */
    fun imagem(img: Imagem, x: Int, y: Int) {
        val ax = x + dx
        val ay = y + dy
        val x0 = maxOf(ax, recX0)
        val y0 = maxOf(ay, recY0)
        val x1 = minOf(ax + img.largura, recX1)
        val y1 = minOf(ay + img.altura, recY1)
        for (yy in y0 until y1) {
            val origem = (yy - ay) * img.largura - ax
            val destino = yy * alvo.largura
            for (xx in x0 until x1) {
                val c = img.pixels[origem + xx]
                val a = c ushr 24
                if (a == 0xFF) {
                    alvo.pixels[destino + xx] = c
                } else if (a != 0) {
                    alvo.pixels[destino + xx] = misturar(alvo.pixels[destino + xx], c, a)
                }
            }
        }
    }

    /** Copia uma imagem ampliada [fator] vezes, sem suavizar (cada pixel vira um quadrado). */
    fun ampliada(img: Imagem, x: Int, y: Int, fator: Int) {
        for (iy in 0 until img.altura) {
            for (ix in 0 until img.largura) {
                val c = img.pixels[iy * img.largura + ix]
                if (c ushr 24 == 0) continue
                retangulo(x + ix * fator, y + iy * fator, fator, fator, c)
            }
        }
    }

    /** Troca cada pixel de uma área pelo resultado de [filtro] (para escurecer, tingir etc.). */
    fun filtrar(x: Int, y: Int, largura: Int, altura: Int, filtro: (cor: Int, px: Int, py: Int) -> Int) {
        val x0 = maxOf(x + dx, recX0)
        val y0 = maxOf(y + dy, recY0)
        val x1 = minOf(x + dx + largura, recX1)
        val y1 = minOf(y + dy + altura, recY1)
        for (yy in y0 until y1) {
            for (xx in x0 until x1) {
                val i = yy * alvo.largura + xx
                alvo.pixels[i] = filtro(alvo.pixels[i], xx - dx, yy - dy)
            }
        }
    }

    /**
     * Escreve [texto] com o topo da célula da fonte em [y] e devolve a largura usada.
     * Em [Fonte.normal], as maiúsculas começam 2 linhas abaixo do topo (espaço dos acentos).
     */
    fun texto(texto: String, x: Int, y: Int, cor: Int, fonte: Fonte = Fontes.normal, sombra: Int = 0): Int {
        var cx = x
        for (c in texto) {
            val g = fonte.glifo(c)
            if (sombra != 0) glifo(g, cx + 1, y + 1, sombra)
            glifo(g, cx, y, cor)
            cx += g.largura + fonte.espacamento
        }
        return fonte.largura(texto)
    }

    /** Escreve [texto] centralizado horizontalmente em [cx]. */
    fun textoCentro(texto: String, cx: Int, y: Int, cor: Int, fonte: Fonte = Fontes.normal, sombra: Int = 0) =
        texto(texto, cx - fonte.largura(texto) / 2, y, cor, fonte, sombra)

    private fun glifo(g: Glifo, x: Int, y: Int, cor: Int) {
        for (gy in 0 until g.altura) {
            for (gx in 0 until g.largura) {
                if (g.aceso(gx, gy)) ponto(x + gx, y + g.dy + gy, cor)
            }
        }
    }
}
