package io.github.filipe00x.rpg.gfx

/**
 * As fontes do jogo, desenhadas pixel a pixel (não vêm de nenhum arquivo externo).
 *
 * [normal]: célula de 11 linhas. As linhas 0 e 1 são dos acentos das maiúsculas,
 * as linhas 2 a 8 são o corpo das maiúsculas e as linhas 9 e 10, as descendentes
 * (g, j, p, q, y e a cedilha). As minúsculas ocupam as linhas 4 a 8.
 *
 * [mini]: 5 linhas, sem acentos, para números e rótulos curtos.
 */
object Fontes {
    val normal: Fonte by lazy { criarNormal() }
    val mini: Fonte by lazy { criarMini() }
}

private class Rascunho(val largura: Int, val linhas: Array<BooleanArray>) {
    fun acender(x: Int, y: Int) {
        if (x in 0 until largura && y in linhas.indices) linhas[y][x] = true
    }

    fun copia() = Rascunho(largura, Array(linhas.size) { linhas[it].copyOf() })

    fun glifo(dy: Int = 0) = Glifo(largura, linhas.size, BooleanArray(largura * linhas.size) { linhas[it / largura][it % largura] }, dy)
}

/** Lê blocos "caractere + linhas de # e ." separados por linha em branco. */
private fun ler(definicoes: String, alturaCelula: Int, primeiraLinha: Int): MutableMap<Char, Rascunho> {
    val mapa = mutableMapOf<Char, Rascunho>()
    for (bloco in definicoes.trimIndent().split(Regex("\n[ \t]*\n"))) {
        val linhas = bloco.lines().filter { it.isNotBlank() }
        if (linhas.isEmpty()) continue
        val caractere = linhas[0][0]
        val desenho = linhas.drop(1)
        val largura = desenho.maxOf { it.length }
        val rascunho = Rascunho(largura, Array(alturaCelula) { BooleanArray(largura) })
        for ((y, linha) in desenho.withIndex()) {
            for ((x, c) in linha.withIndex()) {
                if (c == '#') rascunho.acender(x, primeiraLinha + y)
            }
        }
        mapa[caractere] = rascunho
    }
    return mapa
}

private enum class Acento { AGUDO, GRAVE, CIRCUNFLEXO, TIL, CEDILHA }

private val ACENTUADAS: Map<Char, Pair<Char, Acento>> = mapOf(
    'á' to ('a' to Acento.AGUDO), 'à' to ('a' to Acento.GRAVE),
    'â' to ('a' to Acento.CIRCUNFLEXO), 'ã' to ('a' to Acento.TIL),
    'é' to ('e' to Acento.AGUDO), 'ê' to ('e' to Acento.CIRCUNFLEXO),
    'ó' to ('o' to Acento.AGUDO), 'ô' to ('o' to Acento.CIRCUNFLEXO), 'õ' to ('o' to Acento.TIL),
    'ú' to ('u' to Acento.AGUDO), 'ç' to ('c' to Acento.CEDILHA),
    'Á' to ('A' to Acento.AGUDO), 'À' to ('A' to Acento.GRAVE),
    'Â' to ('A' to Acento.CIRCUNFLEXO), 'Ã' to ('A' to Acento.TIL),
    'É' to ('E' to Acento.AGUDO), 'Ê' to ('E' to Acento.CIRCUNFLEXO),
    'Í' to ('I' to Acento.AGUDO),
    'Ó' to ('O' to Acento.AGUDO), 'Ô' to ('O' to Acento.CIRCUNFLEXO), 'Õ' to ('O' to Acento.TIL),
    'Ú' to ('U' to Acento.AGUDO), 'Ç' to ('C' to Acento.CEDILHA),
)

private fun pixelsDoAcento(acento: Acento, largura: Int): List<Pair<Int, Int>> {
    val c = (largura - 1) / 2
    return when (acento) {
        Acento.AGUDO -> listOf(c + 1 to 0, c to 1)
        Acento.GRAVE -> listOf(c - 1 to 0, c to 1)
        Acento.CIRCUNFLEXO ->
            if (largura % 2 == 1) listOf(c to 0, c - 1 to 1, c + 1 to 1)
            else listOf(c to 0, c + 1 to 0, c - 1 to 1, c + 2 to 1)
        Acento.TIL ->
            if (largura >= 5) listOf(0 to 1, 1 to 0, 2 to 0, 3 to 1, 4 to 0)
            else listOf(0 to 1, 1 to 0, 2 to 1, 3 to 0)
        Acento.CEDILHA -> listOf(c to 0, c - 1 to 1)
    }
}

private fun criarNormal(): Fonte {
    val glifos = ler(DESENHOS_NORMAL, alturaCelula = 11, primeiraLinha = 2)

    for ((letra, base) in ACENTUADAS) {
        val (original, acento) = base
        val r = glifos.getValue(original).copia()
        // Maiúsculas: acento nas linhas 0 e 1. Minúsculas: linhas 1 e 2, com uma linha
        // livre antes do corpo da letra. Cedilha: logo abaixo da linha de base.
        val topo = when {
            acento == Acento.CEDILHA -> 9
            original.isUpperCase() -> 0
            else -> 1
        }
        for ((x, y) in pixelsDoAcento(acento, r.largura)) r.acender(x, topo + y)
        glifos[letra] = r
    }

    // "í": haste do i sem o pingo, com o acento por cima.
    glifos['í'] = Rascunho(2, Array(11) { BooleanArray(2) }).apply {
        acender(1, 1)
        acender(0, 2)
        for (y in 4..8) acender(0, y)
    }
    glifos[' '] = Rascunho(3, Array(11) { BooleanArray(3) })

    return Fonte(
        altura = 11, topoMaiuscula = 2, alturaMaiuscula = 7, entrelinha = 11, espacamento = 1,
        glifos = glifos.mapValues { it.value.glifo() },
    )
}

private fun criarMini(): Fonte {
    val glifos = ler(DESENHOS_MINI, alturaCelula = 5, primeiraLinha = 0)
    glifos[' '] = Rascunho(2, Array(5) { BooleanArray(2) })
    val prontos = glifos.mapValues { it.value.glifo() }.toMutableMap()
    // A fonte pequena só tem maiúsculas, que enchem a célula: o acento fica nas 2 linhas de cima
    // dela (dy = -2) e a cedilha, nas 2 de baixo.
    for ((letra, base) in ACENTUADAS) {
        val (original, acento) = base
        val r = glifos[original] ?: continue
        if (!original.isUpperCase()) continue
        val novo = Rascunho(r.largura, Array(7) { BooleanArray(r.largura) })
        val linhaDaLetra = if (acento == Acento.CEDILHA) 0 else 2
        for (y in 0 until 5) for (x in 0 until r.largura) if (r.linhas[y][x]) novo.acender(x, linhaDaLetra + y)
        val linhaDoAcento = if (acento == Acento.CEDILHA) 5 else 0
        for ((x, y) in pixelsDoAcento(acento, r.largura)) novo.acender(x, linhaDoAcento + y)
        prontos[letra] = novo.glifo(dy = if (acento == Acento.CEDILHA) 0 else -2)
    }
    return Fonte(
        altura = 5, topoMaiuscula = 0, alturaMaiuscula = 5, entrelinha = 6, espacamento = 1,
        glifos = prontos,
    )
}

private val DESENHOS_NORMAL = """
    A
    .###.
    #...#
    #...#
    #####
    #...#
    #...#
    #...#

    B
    ####.
    #...#
    #...#
    ####.
    #...#
    #...#
    ####.

    C
    .###.
    #...#
    #....
    #....
    #....
    #...#
    .###.

    D
    ####.
    #...#
    #...#
    #...#
    #...#
    #...#
    ####.

    E
    #####
    #....
    #....
    ####.
    #....
    #....
    #####

    F
    #####
    #....
    #....
    ####.
    #....
    #....
    #....

    G
    .###.
    #...#
    #....
    #.###
    #...#
    #...#
    .####

    H
    #...#
    #...#
    #...#
    #####
    #...#
    #...#
    #...#

    I
    ###
    .#.
    .#.
    .#.
    .#.
    .#.
    ###

    J
    ....#
    ....#
    ....#
    ....#
    #...#
    #...#
    .###.

    K
    #...#
    #..#.
    #.#..
    ##...
    #.#..
    #..#.
    #...#

    L
    #....
    #....
    #....
    #....
    #....
    #....
    #####

    M
    #...#
    ##.##
    #.#.#
    #.#.#
    #...#
    #...#
    #...#

    N
    #...#
    ##..#
    #.#.#
    #..##
    #...#
    #...#
    #...#

    O
    .###.
    #...#
    #...#
    #...#
    #...#
    #...#
    .###.

    P
    ####.
    #...#
    #...#
    ####.
    #....
    #....
    #....

    Q
    .###.
    #...#
    #...#
    #...#
    #.#.#
    #..#.
    .##.#

    R
    ####.
    #...#
    #...#
    ####.
    #.#..
    #..#.
    #...#

    S
    .####
    #....
    #....
    .###.
    ....#
    ....#
    ####.

    T
    #####
    ..#..
    ..#..
    ..#..
    ..#..
    ..#..
    ..#..

    U
    #...#
    #...#
    #...#
    #...#
    #...#
    #...#
    .###.

    V
    #...#
    #...#
    #...#
    #...#
    #...#
    .#.#.
    ..#..

    W
    #...#
    #...#
    #...#
    #.#.#
    #.#.#
    ##.##
    #...#

    X
    #...#
    #...#
    .#.#.
    ..#..
    .#.#.
    #...#
    #...#

    Y
    #...#
    #...#
    .#.#.
    ..#..
    ..#..
    ..#..
    ..#..

    Z
    #####
    ....#
    ...#.
    ..#..
    .#...
    #....
    #####

    a
    ....
    ....
    .##.
    ...#
    .###
    #..#
    .###

    b
    #...
    #...
    ###.
    #..#
    #..#
    #..#
    ###.

    c
    ....
    ....
    .###
    #...
    #...
    #...
    .###

    d
    ...#
    ...#
    .###
    #..#
    #..#
    #..#
    .###

    e
    ....
    ....
    .##.
    #..#
    ####
    #...
    .###

    f
    .##
    #..
    ###
    #..
    #..
    #..
    #..

    g
    ....
    ....
    .###
    #..#
    #..#
    #..#
    .###
    ...#
    ###.

    h
    #...
    #...
    ###.
    #..#
    #..#
    #..#
    #..#

    i
    #
    .
    #
    #
    #
    #
    #

    j
    ..#
    ...
    ..#
    ..#
    ..#
    ..#
    ..#
    ..#
    ##.

    k
    #...
    #...
    #..#
    #.#.
    ##..
    #.#.
    #..#

    l
    #.
    #.
    #.
    #.
    #.
    #.
    .#

    m
    .....
    .....
    ##.#.
    #.#.#
    #.#.#
    #.#.#
    #.#.#

    n
    ....
    ....
    ###.
    #..#
    #..#
    #..#
    #..#

    o
    ....
    ....
    .##.
    #..#
    #..#
    #..#
    .##.

    p
    ....
    ....
    ###.
    #..#
    #..#
    #..#
    ###.
    #...
    #...

    q
    ....
    ....
    .###
    #..#
    #..#
    #..#
    .###
    ...#
    ...#

    r
    ....
    ....
    #.##
    ##..
    #...
    #...
    #...

    s
    ....
    ....
    .###
    #...
    .##.
    ...#
    ###.

    t
    .#.
    .#.
    ###
    .#.
    .#.
    .#.
    ..#

    u
    ....
    ....
    #..#
    #..#
    #..#
    #..#
    .###

    v
    .....
    .....
    #...#
    #...#
    .#.#.
    .#.#.
    ..#..

    w
    .....
    .....
    #...#
    #...#
    #.#.#
    #.#.#
    .#.#.

    x
    ....
    ....
    #..#
    #..#
    .##.
    #..#
    #..#

    y
    ....
    ....
    #..#
    #..#
    #..#
    #..#
    .###
    ...#
    .##.

    z
    ....
    ....
    ####
    ...#
    .##.
    #...
    ####

    0
    .###.
    #...#
    #..##
    #.#.#
    ##..#
    #...#
    .###.

    1
    .#.
    ##.
    .#.
    .#.
    .#.
    .#.
    ###

    2
    .###.
    #...#
    ....#
    ...#.
    ..#..
    .#...
    #####

    3
    ####.
    ....#
    ....#
    .###.
    ....#
    ....#
    ####.

    4
    ...#.
    ..##.
    .#.#.
    #..#.
    #####
    ...#.
    ...#.

    5
    #####
    #....
    ####.
    ....#
    ....#
    #...#
    .###.

    6
    .###.
    #....
    #....
    ####.
    #...#
    #...#
    .###.

    7
    #####
    ....#
    ...#.
    ..#..
    ..#..
    ..#..
    ..#..

    8
    .###.
    #...#
    #...#
    .###.
    #...#
    #...#
    .###.

    9
    .###.
    #...#
    #...#
    .####
    ....#
    ....#
    .###.

    .
    .
    .
    .
    .
    .
    .
    #

    ,
    ..
    ..
    ..
    ..
    ..
    ..
    .#
    #.

    !
    #
    #
    #
    #
    #
    .
    #

    ?
    .###.
    #...#
    ....#
    ...#.
    ..#..
    .....
    ..#..

    :
    .
    .
    .
    #
    .
    .
    #

    ;
    ..
    ..
    ..
    .#
    ..
    ..
    .#
    #.

    -
    ...
    ...
    ...
    ###
    ...
    ...
    ...

    '
    #
    #

    "
    #.#
    #.#

    (
    .#
    #.
    #.
    #.
    #.
    #.
    .#

    )
    #.
    .#
    .#
    .#
    .#
    .#
    #.

    /
    ..#
    ..#
    .#.
    .#.
    .#.
    #..
    #..

    %
    ##..#
    ##..#
    ...#.
    ..#..
    .#...
    #..##
    #..##

    +
    .....
    ..#..
    ..#..
    #####
    ..#..
    ..#..
    .....

    —
    .....
    .....
    .....
    #####
    .....
    .....
    .....

    ·
    .
    .
    .
    .
    #

    …
    .....
    .....
    .....
    .....
    .....
    .....
    #.#.#

    ×
    .....
    .....
    #...#
    .#.#.
    ..#..
    .#.#.
    #...#
"""

private val DESENHOS_MINI = """
    A
    .#.
    #.#
    ###
    #.#
    #.#

    B
    ##.
    #.#
    ##.
    #.#
    ##.

    C
    .##
    #..
    #..
    #..
    .##

    D
    ##.
    #.#
    #.#
    #.#
    ##.

    E
    ###
    #..
    ##.
    #..
    ###

    F
    ###
    #..
    ##.
    #..
    #..

    G
    .##
    #..
    #.#
    #.#
    .##

    H
    #.#
    #.#
    ###
    #.#
    #.#

    I
    ###
    .#.
    .#.
    .#.
    ###

    J
    ..#
    ..#
    ..#
    #.#
    .#.

    K
    #.#
    #.#
    ##.
    #.#
    #.#

    L
    #..
    #..
    #..
    #..
    ###

    M
    #...#
    ##.##
    #.#.#
    #...#
    #...#

    N
    #..#
    ##.#
    #.##
    #..#
    #..#

    O
    .#.
    #.#
    #.#
    #.#
    .#.

    P
    ##.
    #.#
    ##.
    #..
    #..

    Q
    .#.
    #.#
    #.#
    ##.
    .##

    R
    ##.
    #.#
    ##.
    #.#
    #.#

    S
    .##
    #..
    .#.
    ..#
    ##.

    T
    ###
    .#.
    .#.
    .#.
    .#.

    U
    #.#
    #.#
    #.#
    #.#
    ###

    V
    #.#
    #.#
    #.#
    #.#
    .#.

    W
    #...#
    #...#
    #.#.#
    ##.##
    #...#

    X
    #.#
    #.#
    .#.
    #.#
    #.#

    Y
    #.#
    #.#
    .#.
    .#.
    .#.

    Z
    ###
    ..#
    .#.
    #..
    ###

    0
    ###
    #.#
    #.#
    #.#
    ###

    1
    .#.
    ##.
    .#.
    .#.
    ###

    2
    ##.
    ..#
    .#.
    #..
    ###

    3
    ##.
    ..#
    .#.
    ..#
    ##.

    4
    #.#
    #.#
    ###
    ..#
    ..#

    5
    ###
    #..
    ##.
    ..#
    ##.

    6
    .##
    #..
    ###
    #.#
    ###

    7
    ###
    ..#
    .#.
    .#.
    .#.

    8
    ###
    #.#
    ###
    #.#
    ###

    9
    ###
    #.#
    ###
    ..#
    ##.

    /
    ..#
    ..#
    .#.
    #..
    #..

    %
    #.#
    ..#
    .#.
    #..
    #.#

    :
    .
    #
    .
    #
    .

    -
    ...
    ...
    ###
    ...
    ...

    +
    ...
    .#.
    ###
    .#.
    ...

    ·
    .
    .
    #
    .
    .

    ,
    ..
    ..
    ..
    .#
    #.

    '
    #
    #
    .
    .
    .

    (
    .#
    #.
    #.
    #.
    .#

    )
    #.
    .#
    .#
    .#
    #.

    .
    .
    .
    .
    .
    #

    !
    #
    #
    #
    .
    #

    ?
    ##.
    ..#
    .#.
    ...
    .#.
"""
