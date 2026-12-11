package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Imagem
import kotlin.math.min
import kotlin.math.sqrt

const val TILE = 16

/** Tipos de chão do mapa. Cada um tem um caractere nos mapas em texto. */
enum class Solo(val simbolo: Char) {
    GRAMA(','),
    FLORES('\''),
    CAMINHO('='),
    TRIGO('w'),
    AGUA('~'),
    ;

    companion object {
        fun de(c: Char) = entries.firstOrNull { it.simbolo == c } ?: error("Solo desconhecido: '$c'")
    }
}

/**
 * Chão de um mapa em tiles de 16×16. As texturas são geradas por código, com
 * bordas arredondadas entre os tipos de solo.
 */
class Terreno(val colunas: Int, val linhas: Int, private val solos: Array<Solo>) {

    operator fun get(c: Int, l: Int): Solo =
        solos[l.coerceIn(0, linhas - 1) * colunas + c.coerceIn(0, colunas - 1)]

    /** Grama e flores contam como o mesmo terreno para efeito de bordas. */
    private fun mesmaArea(a: Solo, b: Solo) =
        a == b || (a == Solo.GRAMA && b == Solo.FLORES) || (a == Solo.FLORES && b == Solo.GRAMA)

    /**
     * Distância (em pixels) do ponto (lx, ly) dentro do tile (c, l) até a borda da
     * área do mesmo solo. Fica negativa nos cantos arredondados, que são de fora.
     */
    private fun distanciaDaBorda(c: Int, l: Int, lx: Int, ly: Int, raio: Float): Float {
        val s = this[c, l]
        fun outro(dc: Int, dl: Int) = !mesmaArea(this[c + dc, l + dl], s)
        val px = lx + 0.5f
        val py = ly + 0.5f
        val n = outro(0, -1)
        val sul = outro(0, 1)
        val o = outro(-1, 0)
        val l2 = outro(1, 0)
        var d = Float.MAX_VALUE
        if (n) d = min(d, py)
        if (sul) d = min(d, TILE - py)
        if (o) d = min(d, px)
        if (l2) d = min(d, TILE - px)

        // Cantos convexos: arredonda com um círculo de raio [raio].
        fun canto(ativo: Boolean, cx: Float, cy: Float) {
            if (!ativo) return
            val ddx = px - cx
            val ddy = py - cy
            val dentroDoQuadrante = (cx < TILE / 2 && px < cx || cx > TILE / 2 && px > cx) &&
                (cy < TILE / 2 && py < cy || cy > TILE / 2 && py > cy)
            if (dentroDoQuadrante) d = min(d, raio - sqrt(ddx * ddx + ddy * ddy))
        }
        canto(n && o, raio, raio)
        canto(n && l2, TILE - raio, raio)
        canto(sul && o, raio, TILE - raio)
        canto(sul && l2, TILE - raio, TILE - raio)

        // Cantos côncavos: o vizinho diagonal é de outro solo.
        fun diagonal(dc: Int, dl: Int, cx: Float, cy: Float) {
            if (!outro(dc, 0) && !outro(0, dl) && outro(dc, dl)) {
                val ddx = px - cx
                val ddy = py - cy
                d = min(d, sqrt(ddx * ddx + ddy * ddy))
            }
        }
        diagonal(-1, -1, 0f, 0f)
        diagonal(1, -1, TILE.toFloat(), 0f)
        diagonal(-1, 1, 0f, TILE.toFloat())
        diagonal(1, 1, TILE.toFloat(), TILE.toFloat())
        return d
    }

    /** Desenha o chão inteiro numa imagem de colunas×16 por linhas×16 pixels. */
    fun desenhar(): Imagem {
        val img = Imagem(colunas * TILE, linhas * TILE)
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                for (ly in 0 until TILE) {
                    for (lx in 0 until TILE) {
                        val x = c * TILE + lx
                        val y = l * TILE + ly
                        img[x, y] = corDoPixel(c, l, lx, ly, x, y)
                    }
                }
            }
        }
        decorarGrama(img)
        return img
    }

    private fun corDoPixel(c: Int, l: Int, lx: Int, ly: Int, x: Int, y: Int): Int {
        val solo = this[c, l]
        return when (solo) {
            Solo.GRAMA, Solo.FLORES -> Paleta.GRAMA2
            Solo.CAMINHO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 4f)
                when {
                    d < 0f -> Paleta.GRAMA2
                    d < 1f -> Paleta.TERRA1
                    d < 2f -> if (limiarBayer(x, y) < 0.5f) Paleta.TERRA1 else Paleta.TERRA2
                    else -> {
                        val r = ruido(x, y, 11) % 100
                        when {
                            r < 4 -> Paleta.TERRA3
                            r < 6 -> Paleta.TERRA1
                            else -> Paleta.TERRA2
                        }
                    }
                }
            }
            Solo.AGUA -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 5f)
                when {
                    d < 0f -> Paleta.GRAMA2
                    d < 1f -> Paleta.GRAMA0
                    d < 2f -> Paleta.TERRA2
                    d < 3f -> Paleta.AGUA4
                    d < 5f -> if (limiarBayer(x, y) < (5f - d) / 2.5f) Paleta.AGUA3 else Paleta.AGUA2
                    else -> {
                        // Reflexos curtos na horizontal, em posições fixas.
                        val faixa = (y / 3 + ruido(x / 5, y / 3, 7) % 3)
                        val brilho = ruido(x / 4, y, 5) % 23 == 0 && faixa % 2 == 0
                        val fundo = d > 9f && limiarBayer(x, y) < ((d - 9f) / 6f).coerceAtMost(0.5f)
                        when {
                            brilho -> Paleta.AGUA3
                            fundo -> Paleta.AGUA1
                            else -> Paleta.AGUA2
                        }
                    }
                }
            }
            Solo.TRIGO -> {
                val d = distanciaDaBorda(c, l, lx, ly, raio = 2f)
                if (d < 0f) return Paleta.GRAMA2
                if (d < 1f) return Paleta.TRIGO0
                // Fileiras de espigas: cabeças claras em cima, hastes embaixo.
                val faixa = y / 5
                val desloc = if (faixa % 2 == 0) 0 else 2
                val col = (x + desloc) % 4
                val linha = y % 5
                when {
                    linha <= 1 -> when (col) {
                        1 -> Paleta.TRIGO3
                        0, 2 -> Paleta.TRIGO2
                        else -> Paleta.TRIGO1
                    }
                    col == 1 -> Paleta.TRIGO2
                    col == 3 -> Paleta.TRIGO0
                    else -> Paleta.TRIGO1
                }
            }
        }
    }

    /** Tufos de capim e flores sobre a grama, em posições fixas. */
    private fun decorarGrama(img: Imagem) {
        fun ehGrama(x: Int, y: Int): Boolean {
            if (!img.dentro(x, y)) return false
            val s = this[x / TILE, y / TILE]
            return (s == Solo.GRAMA || s == Solo.FLORES) && img[x, y] == Paleta.GRAMA2
        }
        fun pintar(x: Int, y: Int, cor: Int) {
            if (ehGrama(x, y)) img[x, y] = cor
        }
        for (y in 0 until img.altura) {
            for (x in 0 until img.largura) {
                if (!ehGrama(x, y)) continue
                val r = ruido(x, y, 3) % 1000
                when {
                    // Tufo claro em forma de "v" invertido, com sombra embaixo.
                    r < 9 -> {
                        pintar(x, y, Paleta.GRAMA3)
                        pintar(x - 1, y + 1, Paleta.GRAMA3)
                        pintar(x + 1, y + 1, Paleta.GRAMA3)
                        pintar(x, y + 1, Paleta.GRAMA1)
                    }
                    // Tufo escuro em "v".
                    r < 16 -> {
                        pintar(x, y, Paleta.GRAMA1)
                        pintar(x + 2, y, Paleta.GRAMA1)
                        pintar(x + 1, y + 1, Paleta.GRAMA1)
                    }
                    r < 19 -> pintar(x, y, Paleta.GRAMA4)
                }
            }
        }
        // Flores: algumas por tile, só nos tiles de flores.
        for (l in 0 until linhas) {
            for (c in 0 until colunas) {
                if (this[c, l] != Solo.FLORES) continue
                for (k in 0 until 4) {
                    val fx = c * TILE + 2 + ruido(c, l, 20 + k) % 12
                    val fy = l * TILE + 2 + ruido(c, l, 40 + k) % 12
                    val petala = when (ruido(c, l, 60 + k) % 3) {
                        0 -> Paleta.FLOR_VERMELHA
                        1 -> Paleta.FLOR_BRANCA
                        else -> Paleta.FLOR_AMARELA
                    }
                    pintar(fx, fy - 1, petala)
                    pintar(fx - 1, fy, petala)
                    pintar(fx + 1, fy, petala)
                    pintar(fx, fy + 1, Paleta.GRAMA1)
                    if (ehGrama(fx, fy)) img[fx, fy] = if (petala == Paleta.FLOR_AMARELA) Paleta.FLOR_BRANCA else Paleta.FLOR_AMARELA
                }
            }
        }
    }

    companion object {
        fun de(mapa: String): Terreno {
            val linhas = mapa.trimIndent().lines().filter { it.isNotBlank() }
            val colunas = linhas.first().length
            require(linhas.all { it.length == colunas }) { "Todas as linhas do mapa precisam ter $colunas colunas" }
            return Terreno(colunas, linhas.size, Array(colunas * linhas.size) { Solo.de(linhas[it / colunas][it % colunas]) })
        }
    }
}
