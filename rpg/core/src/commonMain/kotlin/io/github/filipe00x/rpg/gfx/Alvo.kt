package io.github.filipe00x.rpg.gfx

/**
 * Um lugar de toque: o retângulo de um botão na tela, em pixels lógicos, e a [chave] que diz o que ele
 * é. Quem desenha o botão marca o alvo (veja [Pincel.alvo]); quem trata o toque procura a chave.
 */
class Alvo(val x: Int, val y: Int, val largura: Int, val altura: Int, val chave: Any) {
    val centroX get() = x + largura / 2
    val centroY get() = y + altura / 2

    fun contem(px: Int, py: Int) = px >= x && py >= y && px < x + largura && py < y + altura

    /** A distância do ponto até a borda do retângulo (0 dentro dele). */
    fun distancia(px: Int, py: Int): Int {
        val ex = maxOf(x - px, 0, px - (x + largura - 1))
        val ey = maxOf(y - py, 0, py - (y + altura - 1))
        return maxOf(ex, ey)
    }

    companion object {
        /** Folga, em pixels lógicos, para o dedo que tocou um pouco fora do botão. */
        const val FOLGA = 3

        /**
         * O alvo tocado em ([px], [py]): o último marcado que contém o ponto (o que foi desenhado por
         * cima) ou, se nenhum contém, o mais perto até [FOLGA] pixels.
         */
        fun em(alvos: List<Alvo>, px: Int, py: Int): Alvo? =
            alvos.lastOrNull { it.contem(px, py) }
                ?: alvos.filter { it.distancia(px, py) <= FOLGA }.minByOrNull { it.distancia(px, py) }
    }
}
