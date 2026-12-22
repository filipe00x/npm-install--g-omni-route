package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Equipamento
import kotlin.math.abs
import kotlin.math.exp

/**
 * O andamento da cena em que o herói escolhe a classe, sem nenhum desenho (quem desenha é a [TelaDoDespertar]).
 *
 * São três momentos. No [Momento.BAU], o baú do Piaro treme, deixa a luz vazar e se abre de uma vez: as dez armas
 * voam e param num anel. Na [Momento.ESCOLHA], o anel gira com a coroa, com o dedo ou com um toque numa arma, e o
 * herói vira, por um instante, a lenda de cada uma. No [Momento.DESPERTAR], a arma escolhida desce para a mão dele.
 */
class Despertar(val aparencia: Aparencia, val equipamento: Equipamento) {
    enum class Momento { BAU, ESCOLHA, DESPERTAR }

    val lendas: List<Lenda> get() = Lendas.TODAS

    var momento = Momento.BAU
        private set

    /** Segundos desde o começo do momento de agora. */
    var t = 0f
        private set

    /** Segundos desde o começo da cena: move o que nunca para (os raios do céu, o pó, o círculo). */
    var tempo = 0f
        private set

    /** A arma de agora, na ordem de [Lendas.TODAS]. */
    var sel = 0
        private set

    /** A arma de antes da última troca. */
    var anterior = 0
        private set

    /** Segundos desde a última troca. */
    var desde = 0f
        private set

    /** O lado da última troca: 1 no sentido do relógio, -1 no outro. */
    var sentido = 1
        private set

    /** Onde o anel está, em armas: num número inteiro, a arma dele está no alto. Corre atrás da escolha. */
    var giro = 0f
        private set

    private var destino = 0

    val lenda: Lenda get() = lendas[sel]

    /**
     * Um toque em qualquer lugar já pode pular o que está se mexendo. No comecinho não pode: o toque que passou a
     * fala do Piaro, ou o segundo toque de um dedo apressado, não come a cena.
     */
    val podePular: Boolean get() = when (momento) {
        Momento.BAU -> t >= 0.5f
        Momento.ESCOLHA -> false
        Momento.DESPERTAR -> t >= 1f
    }

    /** Se a cena acabou e só espera o toque para a história seguir. */
    val pronto: Boolean get() = momento == Momento.DESPERTAR && t >= PRONTO

    private val pulsos = mutableListOf<Int>()

    /** As vibrações pedidas desde a última vez, em milissegundos. */
    fun tirarPulsos(): List<Int> {
        val lista = pulsos.toList()
        pulsos.clear()
        return lista
    }

    fun atualizar(segundos: Float) {
        val antes = t
        t += segundos
        tempo += segundos
        when (momento) {
            Momento.BAU -> {
                bater(PULSOS_DO_BAU, antes)
                if (t >= FIM_DO_BAU) comecarAEscolha()
            }
            Momento.ESCOLHA -> {
                desde += segundos
                val falta = destino - giro
                giro = if (abs(falta) < 0.004f) destino.toFloat() else giro + falta * (1f - exp(-segundos * 13f))
            }
            Momento.DESPERTAR -> bater(PULSOS_DO_DESPERTAR, antes)
        }
    }

    private fun bater(marcas: List<Pair<Float, Int>>, antes: Float) {
        for ((quando, ms) in marcas) if (antes < quando && t >= quando) pulsos += ms
    }

    private fun comecarAEscolha() {
        momento = Momento.ESCOLHA
        t = 0f
        desde = 0f
    }

    /** Gira o anel [passos] armas. Durante a abertura, pula para a escolha. */
    fun girar(passos: Int) {
        if (momento == Momento.DESPERTAR || passos == 0) return
        if (momento == Momento.BAU) comecarAEscolha()
        anterior = sel
        destino += passos
        sel = destino.mod(lendas.size)
        sentido = if (passos > 0) 1 else -1
        desde = 0f
        pulsos += PULSO_DO_GIRO
    }

    /** Leva o anel até a arma [i], pelo lado mais curto. */
    fun irPara(i: Int) {
        val n = lendas.size
        val passos = (i - sel).mod(n)
        girar(if (passos > n / 2) passos - n else passos)
    }

    /** Pula o que ainda está se mexendo: a abertura do baú ou o fim do despertar. */
    fun pular() {
        when (momento) {
            Momento.BAU -> comecarAEscolha()
            Momento.ESCOLHA -> Unit
            Momento.DESPERTAR -> t = maxOf(t, PRONTO)
        }
    }

    /** Escolhe a arma do alto do anel: ela desce para a mão do herói. */
    fun escolher() {
        if (momento != Momento.ESCOLHA) return
        giro = destino.toFloat()
        momento = Momento.DESPERTAR
        t = 0f
        pulsos += 40
    }

    companion object {
        // O baú: três trancos, cada um mais forte, e ele se abre.
        const val TRANCO_1 = 0.75f
        const val TRANCO_2 = 1.2f
        const val TRANCO_3 = 1.6f
        const val ABRE = 2.1f

        /** Quando a primeira arma sai do baú, o tempo entre uma e outra e quanto cada uma voa. */
        const val VOO = 2.2f
        const val ENTRE_VOOS = 0.055f
        const val DURACAO_DO_VOO = 0.8f

        /** Quando a câmera sobe atrás das armas e quando ela chega ao herói. */
        const val SUBIDA = 2.75f
        const val CHEGADA = 3.35f
        const val FIM_DO_BAU = 3.7f

        // O despertar: a energia se junta, a arma desce, a pancada, e a lenda aparece atrás do herói.
        const val DESCIDA = 0.65f
        const val PANCADA = 1.3f
        const val LENDA = 2.5f
        const val RESPOSTA = 3.15f
        const val PRONTO = 3.9f

        private const val PULSO_DO_GIRO = 14
        private val PULSOS_DO_BAU = listOf(TRANCO_1 to 25, TRANCO_2 to 40, TRANCO_3 to 60, 1.85f to 60, ABRE to 220, CHEGADA to 40)
        private val PULSOS_DO_DESPERTAR = listOf(0.3f to 25, 0.6f to 35, 0.85f to 45, 1.05f to 55, PANCADA to 260, LENDA to 180)
    }
}
