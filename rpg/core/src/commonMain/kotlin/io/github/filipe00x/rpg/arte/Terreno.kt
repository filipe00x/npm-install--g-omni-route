package io.github.filipe00x.rpg.arte

const val TILE = 16

/** Tipos de chão do mapa. Cada um tem um caractere nos mapas em texto. */
enum class Solo(val simbolo: Char) {
    GRAMA(','),
    FLORES('\''),
    CAMINHO('='),
    TRIGO('w'),
    AGUA('~'),

    /** Terra arada, em sulcos: as hortas e a roça da fazenda. */
    ARADA('a'),

    /** As pedras da praça de Vila Aurora. Para os passos, vale como caminho. */
    CALCADA('#'),

    /** Os campos que queimaram na noite do ataque: carvão, cinza e alguma brasa. */
    QUEIMADO('x'),

    /** O cascalho da pedreira. */
    CASCALHO('r'),

    /** O chão de pedra das cavernas: escuro, com rachaduras e pedrinhas. */
    ROCHA('o'),

    /** A parede dos lugares fechados: rocha maciça ou blocos. Ninguém passa e nenhum tiro atravessa. */
    PAREDE('%'),

    /** Neve no chão, onde o fundo do mapa não é neve: o alto dos Montes de Ferro. */
    NEVE('n'),

    /** Areia: a praia e a beira do oásis. */
    AREIA('s'),

    /** Lama do brejo. */
    LAMA('l'),

    /** Tábuas: o cais, o convés e o chão das casas. */
    MADEIRA('m'),

    /** O piso de pedra lavrada dos castelos, das tumbas e das torres. */
    LADRILHO('t'),

    /** Tapete, com um fio dourado na beirada. */
    TAPETE('p'),

    /** Gelo liso: lagos congelados e o chão das cavernas da Tundra. */
    GELO('i'),

    /** Lava: ninguém atravessa andando, mas os tiros passam por cima. */
    LAVA('!'),

    /** O vazio: ninguém atravessa andando, mas os tiros passam por cima. */
    ABISMO('_'),
    ;

    /** Se o chão segura quem anda, mas deixa os tiros passarem (a lava e o vazio). */
    val seguraPasso: Boolean get() = this == LAVA || this == ABISMO

    companion object {
        fun de(c: Char) = entries.firstOrNull { it.simbolo == c } ?: error("Solo desconhecido: '$c'")
    }
}

/**
 * O chão de um mapa em tiles de 16×16: o solo de cada tile, o do fundo e as cores do lugar. Quem o desenha é o
 * [PintorDoChao].
 */
class Terreno(
    val colunas: Int,
    val linhas: Int,
    private val solos: Array<Solo>,
    /** O chão de fundo: a grama lá fora, a pedra nas cavernas. */
    val base: Solo = Solo.GRAMA,
    /** As cores do lugar. */
    val bioma: Bioma = Bioma.VALE,
) {
    operator fun get(c: Int, l: Int): Solo =
        solos[l.coerceIn(0, linhas - 1) * colunas + c.coerceIn(0, colunas - 1)]

    /** O chão do mapa, de colunas×16 por linhas×16 pixels. */
    fun desenhar(): ChaoPintado = ChaoPintado(this)

    companion object {
        /** O chão de um mapa escrito com os símbolos de [Solo], uma linha de texto por linha de tiles. */
        fun de(mapa: String, base: Solo = Solo.GRAMA, bioma: Bioma = Bioma.VALE): Terreno {
            val linhas = mapa.trimIndent().lines().filter { it.isNotBlank() }
            val colunas = linhas.first().length
            require(linhas.all { it.length == colunas }) { "Todas as linhas do mapa precisam ter $colunas colunas" }
            return Terreno(colunas, linhas.size, Array(colunas * linhas.size) { Solo.de(linhas[it / colunas][it % colunas]) }, base, bioma)
        }
    }
}
