package io.github.filipe00x.rpg.combate

/** Como a arma bate: é o que decide o desenho do acerto. */
enum class JeitoDaPancada {
    /** Uma lâmina que passa: o risco do corte atravessa o corpo. */
    CORTE,

    /** Uma ponta que entra: o risco vai na direção do golpe e sai do outro lado. */
    FURO,

    /** O peso que esmaga: a estrela e as pedras. */
    BAQUE,

    /** A magia que estoura: a luz, as faíscas e o anel. */
    MAGIA,
}

/** Como esta arma bate. */
val AtaqueDaArma.jeito: JeitoDaPancada
    get() = when (familia) {
        FamiliaDeArma.MARTELO -> JeitoDaPancada.BAQUE
        FamiliaDeArma.CAJADO, FamiliaDeArma.CETRO, FamiliaDeArma.GRIMORIO -> JeitoDaPancada.MAGIA
        FamiliaDeArma.ADAGAS -> JeitoDaPancada.CORTE
        else -> if (forma == FormaDoAtaque.ARCO) JeitoDaPancada.CORTE else JeitoDaPancada.FURO
    }

/**
 * O acerto de um golpe do herói, no peito de quem apanhou: o estouro que se vê de longe, na direção do golpe e nas cores
 * da arma. Só desenho. A [forca] 1 é a de um golpe comum; o 3º golpe, o crítico e as habilidades batem maior e ficam mais
 * tempo na tela.
 */
class Pancada internal constructor(
    x: Float,
    y: Float,
    /** A direção do golpe, no chão, em radianos. */
    val angulo: Float,
    val jeito: JeitoDaPancada,
    val cor1: Int,
    val cor2: Int,
    val forca: Float = 1f,
    /** Qual golpe da sequência (1, 2 ou 3): cada um corta para um lado. */
    val vez: Int = 1,
    val critico: Boolean = false,
) : Efeito(x, y, if (forca > 1.2f) 0.42f else 0.3f)
