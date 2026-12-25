package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/** Ruído determinístico: o mesmo pixel sempre recebe o mesmo valor, em todas as plataformas. */
fun ruido(x: Int, y: Int, semente: Int = 0): Int {
    var h = x * 374761393 + y * 668265263 + semente * 982451653
    h = (h xor (h ushr 13)) * 1274126177
    return (h xor (h ushr 16)) and 0x7FFFFFFF
}

/** [ruido] como número entre 0 e 1. */
fun ruidoF(x: Int, y: Int, semente: Int = 0): Float = ruido(x, y, semente) / 2147483647f

private val BAYER4 = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

/** Limiar do pontilhado ordenado (matriz de Bayer 4×4), entre 0 e 1. */
fun limiarBayer(x: Int, y: Int): Float = (BAYER4[(y and 3) * 4 + (x and 3)] + 0.5f) / 16f

/**
 * Cor de [rampa] para um [valor] entre 0 (escuro) e 1 (claro). Com [macio], há [Escala.PASSOS] degraus entre um tom e o
 * seguinte; sem ele, só os tons da rampa, em manchas de cor chapada.
 */
fun tomDaRampa(rampa: List<Int>, valor: Float, macio: Boolean = true): Int {
    val v = valor.coerceIn(0f, 1f) * (rampa.size - 1)
    if (!macio) return rampa[(v + 0.5f).toInt().coerceAtMost(rampa.lastIndex)]
    val i = v.toInt().coerceAtMost(rampa.lastIndex - 1).coerceAtLeast(0)
    if (rampa.size == 1) return rampa[0]
    return Cor.misturar(rampa[i], rampa[i + 1], ((v - i) * Escala.PASSOS + 0.5f).toInt() / Escala.PASSOS.toFloat())
}

/**
 * Elipse sombreada como uma esfera iluminada de cima e da esquerda.
 * [brilho] clareia ou escurece o volume inteiro.
 */
fun Pincel.esfera(
    cx: Float, cy: Float, rx: Float, ry: Float, rampa: List<Int>,
    brilho: Float = 0f, macio: Boolean = true,
) {
    for (y in floor(cy - ry).toInt()..ceil(cy + ry).toInt()) {
        for (x in floor(cx - rx).toInt()..ceil(cx + rx).toInt()) {
            val nx = (x + 0.5f - cx) / rx
            val ny = (y + 0.5f - cy) / ry
            val d2 = nx * nx + ny * ny
            if (d2 > 1f) continue
            val nz = sqrt(1f - d2)
            val luz = -0.55f * nx - 0.62f * ny + 0.56f * nz
            ponto(x, y, tomDaRampa(rampa, luz * 0.62f + 0.38f + brilho, macio))
        }
    }
}

/** Contorno de 1 pixel em volta de tudo que não é transparente na imagem. */
fun contornar(img: Imagem, cor: Int, diagonais: Boolean = false) {
    val original = img.pixels.copyOf()
    fun opaco(x: Int, y: Int) = img.dentro(x, y) && Cor.alfa(original[y * img.largura + x]) == 0xFF
    for (y in 0 until img.altura) {
        for (x in 0 until img.largura) {
            if (Cor.alfa(original[y * img.largura + x]) != 0) continue
            val vizinho = opaco(x - 1, y) || opaco(x + 1, y) || opaco(x, y - 1) || opaco(x, y + 1) ||
                (diagonais && (opaco(x - 1, y - 1) || opaco(x + 1, y - 1) || opaco(x - 1, y + 1) || opaco(x + 1, y + 1)))
            if (vizinho) img[x, y] = cor
        }
    }
}

// Vizinhos de um pixel do contorno: (dx, dy, se o contorno fica do lado da luz). Quando a figura está à
// direita ou embaixo do pixel, ele fica à esquerda ou em cima dela, que é o lado iluminado.
private val VIZINHOS_DO_CONTORNO = arrayOf(intArrayOf(1, 0, 1), intArrayOf(0, 1, 1), intArrayOf(-1, 0, 0), intArrayOf(0, -1, 0))

/**
 * Contorno colorido de 1 pixel: cada pixel do contorno pega a cor do vizinho mais escuro, misturada com
 * [escuro]. Do lado da luz (em cima e à esquerda) a mistura é mais fraca ([luz]); do outro, mais forte
 * ([sombra]). Fica menos duro que um contorno preto e separa melhor as cores da figura.
 */
fun contornarColorido(img: Imagem, escuro: Int = Cor.rgb(0x1A1420), luz: Float = 0.62f, sombra: Float = 0.8f) {
    val original = img.pixels.copyOf()
    for (y in 0 until img.altura) {
        for (x in 0 until img.largura) {
            if (Cor.alfa(original[y * img.largura + x]) != 0) continue
            var melhor = 0
            var menor = Int.MAX_VALUE
            var algum = false
            var todosDaLuz = true
            for (v in VIZINHOS_DO_CONTORNO) {
                val vx = x + v[0]
                val vy = y + v[1]
                if (!img.dentro(vx, vy)) continue
                val c = original[vy * img.largura + vx]
                if (Cor.alfa(c) == 0) continue
                algum = true
                if (v[2] == 0) todosDaLuz = false
                val soma = Cor.vermelho(c) + Cor.verde(c) + Cor.azul(c)
                if (soma < menor) {
                    menor = soma
                    melhor = c
                }
            }
            if (algum) img[x, y] = Cor.misturar(melhor, escuro, if (todosDaLuz) luz else sombra)
        }
    }
}

/** Preenche um polígono (lista de vértices x, y) com [cor]. */
fun Pincel.poligono(vertices: List<Pair<Float, Float>>, cor: (x: Int, y: Int) -> Int) {
    val minY = floor(vertices.minOf { it.second }).toInt()
    val maxY = ceil(vertices.maxOf { it.second }).toInt()
    for (y in minY..maxY) {
        val yc = y + 0.5f
        val cortes = mutableListOf<Float>()
        for (i in vertices.indices) {
            val (x0, y0) = vertices[i]
            val (x1, y1) = vertices[(i + 1) % vertices.size]
            if ((y0 <= yc && y1 > yc) || (y1 <= yc && y0 > yc)) {
                cortes += x0 + (yc - y0) / (y1 - y0) * (x1 - x0)
            }
        }
        cortes.sort()
        for (k in 0 until cortes.size - 1 step 2) {
            for (x in ceil(cortes[k] - 0.5f).toInt()..floor(cortes[k + 1] - 0.5f).toInt()) ponto(x, y, cor(x, y))
        }
    }
}

/**
 * O desenho grande [s] em tamanho de mapa: cada pixel novo resume um quadrado de [fator] pixels do velho. O que tem luz
 * própria (os olhos, uma rachadura acesa) vence o resto do quadrado, para não se perder.
 */
fun reduzido(s: Sprite, fator: Float, contorno: Int = Paleta.CONTORNO): Sprite {
    val w = (s.largura / fator).toInt() + 3
    val h = (s.altura / fator).toInt() + 3
    val img = Imagem(w, h)
    val lado = fator.toInt().coerceAtLeast(1)
    for (y in 1 until h - 1) for (x in 1 until w - 1) {
        val x0 = ((x - 1) * fator).toInt()
        val y0 = ((y - 1) * fator).toInt()
        var cheios = 0
        var r = 0
        var g = 0
        var b = 0
        var acesos = 0
        var ar = 0
        var ag = 0
        var ab = 0
        for (sy in y0..minOf(s.altura - 1, y0 + lado)) for (sx in x0..minOf(s.largura - 1, x0 + lado)) {
            val c = s[sx, sy]
            if (c ushr 24 < 128) continue
            val cr = Cor.vermelho(c)
            val cg = Cor.verde(c)
            val cb = Cor.azul(c)
            cheios++
            r += cr
            g += cg
            b += cb
            if (maxOf(cr, cg, cb) > 200 && maxOf(cr, cg, cb) - minOf(cr, cg, cb) > 60) {
                acesos++
                ar += cr
                ag += cg
                ab += cb
            }
        }
        val todos = (lado + 1) * (lado + 1)
        if (cheios * 100 < todos * 42) continue
        img[x, y] = if (acesos * 4 >= cheios) Cor.rgb(((ar / acesos) shl 16) or ((ag / acesos) shl 8) or (ab / acesos))
        else Cor.rgb(((r / cheios) shl 16) or ((g / cheios) shl 8) or (b / cheios))
    }
    contornar(img, contorno)
    return Sprite.de(img)
}
