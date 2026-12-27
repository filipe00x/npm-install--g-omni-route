package io.github.filipe00x.rpg.gfx

/** Desenho pequeno em pixels, com transparência (cor 0). */
class Sprite(val largura: Int, val altura: Int, val pixels: IntArray) {

    operator fun get(x: Int, y: Int) = pixels[y * largura + x]

    /** O mesmo desenho com cores trocadas, como os jogos da época faziam para variar inimigos. */
    fun recolorir(trocas: Map<Int, Int>) =
        Sprite(largura, altura, IntArray(pixels.size) { trocas[pixels[it]] ?: pixels[it] })

    companion object {
        /**
         * Lê um desenho em texto: cada caractere é um pixel. O ponto ('.') é
         * transparente e os outros caracteres vêm da [paleta].
         */
        fun de(desenho: String, paleta: Map<Char, Int>): Sprite {
            val linhas = desenho.trimIndent().lines().map { it.trimEnd() }.filter { it.isNotEmpty() }
            val largura = linhas.maxOf { it.length }
            val pixels = IntArray(largura * linhas.size)
            for ((y, linha) in linhas.withIndex()) {
                for ((x, c) in linha.withIndex()) {
                    if (c == '.') continue
                    pixels[y * largura + x] = paleta[c] ?: error("A cor '$c' não está na paleta")
                }
            }
            return Sprite(largura, linhas.size, pixels)
        }

        /** Congela uma [Imagem] desenhada por código como sprite. */
        fun de(imagem: Imagem) = Sprite(imagem.largura, imagem.altura, imagem.pixels.copyOf())

        /** Desenha um sprite por código, com um [Pincel], numa área do tamanho dado. */
        fun desenhar(largura: Int, altura: Int, desenho: Pincel.() -> Unit): Sprite {
            val img = Imagem(largura, altura)
            Pincel(img).desenho()
            return de(img)
        }
    }
}
