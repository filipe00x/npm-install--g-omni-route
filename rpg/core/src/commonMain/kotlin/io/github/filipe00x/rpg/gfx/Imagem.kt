package io.github.filipe00x.rpg.gfx

/**
 * Imagem ARGB em memória. O jogo inteiro é desenhado numa destas, em baixa
 * resolução, e cada plataforma só amplia o resultado na tela, sem suavizar.
 */
class Imagem(val largura: Int, val altura: Int) {
    val pixels = IntArray(largura * altura)

    operator fun get(x: Int, y: Int): Int = pixels[y * largura + x]

    operator fun set(x: Int, y: Int, cor: Int) {
        pixels[y * largura + x] = cor
    }

    fun dentro(x: Int, y: Int) = x in 0 until largura && y in 0 until altura

    fun preencher(cor: Int) = pixels.fill(cor)
}
