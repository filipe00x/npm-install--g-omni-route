package io.github.filipe00x.rpg.combate

/**
 * O jeito de o herói fazer uma habilidade (ou a ult): em que quadro ela sai ([contato]) e quantos dura ([quadros]), em
 * quadros de 1/30 s. As poses de cada gesto ficam na tela (veja `Movimentos.gesto`); aqui fica o tempo, que é regra.
 */
enum class GestoDaLuta(val contato: Int, val quadros: Int, vararg outros: Int) {
    /** Um corte largo, com o corpo inteiro. */
    CORTE(6, 17),

    /** O corte que volta: a lâmina sobe de baixo para cima. Vem logo atrás de um [CORTE]. */
    REVES(5, 16),

    /** Roda como um pião, com a arma esticada. */
    GIRO(5, 20),

    /** Uma estocada funda. */
    ESTOCADA(6, 16),

    /** Três estocadas seguidas, nos quadros 5, 9 e 13. */
    TRES_ESTOCADAS(5, 20, 9, 13),

    /** Corre curvado, com a arma na frente. */
    INVESTIDA(5, 17),

    /** Agacha e salta. */
    SALTO(4, 10),

    /** Ergue a arma e bate com tudo no chão. */
    PANCADA(8, 21),

    /** Joga a própria arma, que volta. */
    ARREMESSO(6, 18),

    /** Joga alguma coisa com a outra mão. */
    LANCAMENTO(5, 15),

    /** Mira e atira. */
    TIRO(8, 19),

    /** Atira para o céu. */
    TIRO_PARA_CIMA(8, 19),

    /** Salta para trás e atira no ar. */
    RECUO(5, 16),

    /** Ergue a arma para o céu. */
    ERGUER(8, 21),

    /** Crava a arma no chão. */
    CRAVAR(8, 21),

    /** Lança a magia para a frente. */
    LANCAR(7, 18),

    /** Segura a arma na frente enquanto ela cospe. */
    SOPRO(6, 24),

    /** Abre o peito e grita. */
    GRITO(6, 19),

    /** Ajoelha e reza. */
    REZA(9, 22),

    /** Um corte atrás do outro, a cada três quadros. */
    DANCA(4, 24, 7, 10, 13),

    /** Agacha e arma alguma coisa no chão. */
    ARMAR(7, 17),

    /** Some aqui e aparece ali. */
    PASSO(3, 11),
    ;

    /** Todos os quadros em que ele acerta, na ordem. */
    val contatos: List<Int> = listOf(contato) + outros.toList()
}
