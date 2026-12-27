package io.github.filipe00x.rpg.combate

import kotlin.math.max

/**
 * Os padrões de vibração da luta, do menos para o mais importante: quando dois chegam juntos, fica o de
 * baixo. Cada número é um toque, em milissegundos; os toques de um padrão saem a [FilaDeVibracao.INTERVALO]
 * segundos um do outro. O golpe leve no herói não vibra; a vitória e o nível novo vibram no jogo, depois da luta.
 */
enum class Vibracao(vararg val toques: Int) {
    /**
     * O 3º golpe da sequência (só ele vibra), um por família: a espada, a lança e o forcado, 15 ms; o arco e o
     * cetro, 10; o cajado, 12; a besta, 20 (no disparo); o machado, 25; o martelo, 35; as adagas e o grimório,
     * dois toques. O pulso também diz que a arma mudou.
     */
    TERCEIRO_LEVE(10),
    TERCEIRO_CAJADO(12),
    TERCEIRO(15),
    TERCEIRO_BESTA(20),
    TERCEIRO_MACHADO(25),
    TERCEIRO_MARTELO(35),
    TERCEIRO_ADAGAS(8, 8),
    TERCEIRO_GRIMORIO(10, 10),
    COMECO(20),

    /** O herói levou um golpe de 8% da vida ou mais. */
    GOLPE_MEDIO(35),

    /** O herói levou um golpe de 15% da vida ou mais. */
    GOLPE_FORTE(60),
    PERFEITA(12, 12),
    QUEBRA(25),
    ULT(30, 60),
    ELITE_MORRE(40),
    FASE_DO_CHEFE(90),
    CHEFE_MORRE(40, 40, 40),

    /** A vida caiu abaixo de 25%. */
    VIDA_BAIXA(20, 20, 20),
}

/** Um toque de [ms] milissegundos, que sai no segundo [em] do relógio da luta. */
class Toque(val em: Float, val ms: Int)

/**
 * A fila dos toques de vibração. O jogo tira cada toque na hora dele ([tirar]) e o manda para o aparelho.
 * Nunca saem dois toques a menos de [INTERVALO] s; se um padrão chega com outro ainda na fila, fica o mais
 * importante (o resto do outro cai).
 */
class FilaDeVibracao {
    private val fila = ArrayDeque<Toque>()
    private var importancia = -1
    private var ultimo = -INTERVALO

    /** Os toques que ainda vão sair, na ordem. */
    val pendentes: List<Toque> get() = fila

    /** Põe o padrão [v] na fila, no segundo [agora] (ou logo depois do último toque). */
    fun pedir(v: Vibracao, agora: Float) {
        if (fila.isNotEmpty()) {
            if (v.ordinal <= importancia) return
            fila.clear()
        }
        importancia = v.ordinal
        var em = max(agora, ultimo + INTERVALO)
        for (ms in v.toques) {
            fila.addLast(Toque(em, ms))
            em += INTERVALO
        }
    }

    /**
     * O próximo toque que já chegou na hora, em milissegundos (0 se nenhum). Conta da hora em que o último
     * saiu de verdade: mesmo tirando com atraso, dois toques nunca saem a menos de [INTERVALO] s.
     */
    fun tirar(agora: Float): Int {
        val t = fila.firstOrNull() ?: return 0
        if (t.em > agora + FOLGA || agora < ultimo + INTERVALO - FOLGA) return 0
        fila.removeFirst()
        ultimo = agora
        if (fila.isEmpty()) importancia = -1
        return t.ms
    }

    companion object {
        /** Segundos, no mínimo, entre o começo de dois toques. */
        const val INTERVALO = 0.12f
        private const val FOLGA = 1e-4f
    }
}
