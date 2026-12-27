package io.github.filipe00x.rpg.gfx

/**
 * O desenho de uma letra. [dy] desloca o desenho na vertical: na fonte pequena, os acentos das
 * maiúsculas ficam acima da célula (dy negativo).
 */
class Glifo(val largura: Int, val altura: Int, private val bits: BooleanArray, val dy: Int = 0) {
    fun aceso(x: Int, y: Int) = bits[y * largura + x]
}

/** Fonte de pixels com largura variável. Os desenhos das letras ficam em [Fontes]. */
class Fonte(
    /** Altura da célula de cada letra. */
    val altura: Int,
    /** Linha da célula onde começa o corpo das maiúsculas. */
    val topoMaiuscula: Int,
    /** Altura do corpo das maiúsculas. */
    val alturaMaiuscula: Int,
    /** Distância entre o topo de uma linha de texto e o da seguinte. */
    val entrelinha: Int,
    /** Espaço entre uma letra e a próxima. */
    val espacamento: Int,
    private val glifos: Map<Char, Glifo>,
) {
    fun glifo(c: Char): Glifo = glifos[c] ?: glifos.getValue('?')

    fun tem(c: Char) = c in glifos

    fun largura(texto: String): Int =
        if (texto.isEmpty()) 0 else texto.sumOf { glifo(it).largura } + espacamento * (texto.length - 1)

    /** Quebra [texto] em linhas que cabem em [larguraMax], sem cortar palavras. */
    fun quebrar(texto: String, larguraMax: Int): List<String> {
        val linhas = mutableListOf<String>()
        for (paragrafo in texto.split('\n')) {
            var atual = ""
            for (palavra in paragrafo.split(' ').filter { it.isNotEmpty() }) {
                val tentativa = if (atual.isEmpty()) palavra else "$atual $palavra"
                if (atual.isEmpty() || largura(tentativa) <= larguraMax) {
                    atual = tentativa
                } else {
                    linhas += atual
                    atual = palavra
                }
            }
            linhas += atual
        }
        return linhas
    }
}
