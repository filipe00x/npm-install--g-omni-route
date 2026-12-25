package io.github.filipe00x.rpg.combate

/**
 * O que aconteceu numa luta, contado pela [Batalha] para medir o equilíbrio: quanto o herói apanhou e
 * bateu, o que ele gastou e quanto tempo levou. Só leitura; conta até a luta acabar.
 */
class Estatisticas {
    /** Vida que o herói perdeu (o escudo e a esquiva não contam). */
    var danoRecebido = 0
        internal set

    /** Vida que os monstros perderam, e o maior golpe do herói (o fogo não conta). */
    var danoCausado = 0
        internal set
    var maiorGolpe = 0
        internal set
    var pocoes = 0
        internal set
    var ults = 0
        internal set

    /** Vida que as ults tiraram dos monstros. */
    var danoDaUlt = 0
        internal set
    var esquivas = 0
        internal set
    var perfeitas = 0
        internal set

    /** Vezes que a postura de um monstro quebrou, e golpes de monstro perdidos no preparo. */
    var quebras = 0
        internal set
    var interrupcoes = 0
        internal set

    /** Golpes dos monstros que acertaram o herói (o fogo do chão não conta). */
    var golpesLevados = 0
        internal set

    /** Segundos que o jogador viu passar, com os congelamentos dos golpes. */
    var tempoReal = 0f
        internal set

    /** Segundos de luta no relógio do herói. */
    var tempoDeJogo = 0f
        internal set
}
