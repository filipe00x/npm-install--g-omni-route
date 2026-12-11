package io.github.filipe00x.rpg.gfx

/** Operações com cores ARGB. As cores do jogo ficam em [Paleta]. */
object Cor {
    const val TRANSPARENTE = 0
    private const val OPACO = -0x1000000 // 0xFF000000

    /** Cor opaca a partir de 0xRRGGBB. */
    fun rgb(rgb: Int): Int = rgb or OPACO

    /** A mesma cor com outra opacidade (0 a 255). */
    fun comAlfa(cor: Int, alfa: Int): Int = (cor and 0xFFFFFF) or (alfa.coerceIn(0, 255) shl 24)

    fun alfa(cor: Int) = cor ushr 24
    fun vermelho(cor: Int) = (cor shr 16) and 0xFF
    fun verde(cor: Int) = (cor shr 8) and 0xFF
    fun azul(cor: Int) = cor and 0xFF

    /** Mistura [de] e [para]: t = 0 devolve [de]; t = 1 devolve [para]. O resultado é opaco. */
    fun misturar(de: Int, para: Int, t: Float): Int {
        val u = t.coerceIn(0f, 1f)
        fun canal(x: Int, y: Int) = (x + (y - x) * u + 0.5f).toInt()
        return rgb(
            (canal(vermelho(de), vermelho(para)) shl 16) or
                (canal(verde(de), verde(para)) shl 8) or
                canal(azul(de), azul(para)),
        )
    }
}
