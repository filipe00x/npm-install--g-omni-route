package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.Esquiva
import io.github.filipe00x.rpg.itens.Atributo
import io.github.filipe00x.rpg.itens.Atributos
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Uma etapa da jornada: uma região, ou uma das áreas do fim. O nível do herói para no [teto] até o
 * [chefe] cair, e a vitória sobre ele deixa o [marco] na partida.
 */
class Etapa(val nome: String, val teto: Int, val chefe: String, val marco: String)

/**
 * As contas da progressão: a experiência de cada nível e de cada luta, o teto de nível de cada etapa
 * da jornada, a vida e a magia, a força e a defesa que o nível e o equipamento dão na luta e a
 * proficiência com as armas. A força dos monstros de cada nível fica em
 * [io.github.filipe00x.rpg.combate.NivelDoMonstro].
 *
 * Os níveis vão de 1 a 1000, mas as contas da luta são feitas no [poder] do nível, de 1 a 100: a escala em que
 * o combate foi medido. Vida e dano vão ×10 na fonte, para todo nível mudar um número na tela.
 */
object Progressao {
    const val NIVEL_MAXIMO = 1000
    const val PROFICIENCIA_MAXIMA = 10

    /** A primeira classe, escolhida no treino do Piaro, já começa com esta proficiência. */
    const val PROFICIENCIA_DA_PRIMEIRA_CLASSE = 2

    /** Poções que cabem na mochila. */
    const val POCOES_MAXIMAS = 5
    const val PRECO_DA_POCAO = 30

    /** Poções que o herói leva para cada luta (as outras ficam na mochila). */
    const val POCOES_POR_LUTA = 3

    /** Os níveis das áreas do fim, depois das 10 regiões. */
    val NIVEIS_DO_ECLIPSE: IntRange get() = Regiao.CASTELO_DO_ECLIPSE.niveis
    val NIVEIS_DO_REINO_DOS_MORTOS: IntRange get() = Regiao.REINO_DOS_MORTOS.niveis
    val NIVEIS_DO_ALTAR: IntRange get() = Regiao.ALTAR_DOS_CEUS.niveis

    /**
     * As etapas da jornada, na ordem: as 10 regiões, o Castelo do Eclipse e o Reino dos Mortos. O
     * Altar dos Céus não tem teto: ele vai até o [NIVEL_MAXIMO].
     */
    val ETAPAS: List<Etapa> = Regiao.entries.filter { it != Regiao.ALTAR_DOS_CEUS }.map { Etapa(it.nome, it.teto, it.chefe, it.marcoDoChefe) }

    /** A etapa em que o herói está: a primeira cujo chefe ainda não caiu. Depois do Reino dos Mortos, nenhuma. */
    fun etapa(marcos: Set<String>): Etapa? = ETAPAS.firstOrNull { it.marco !in marcos }

    /** O nível mais alto que o herói pode ter agora: o teto da [etapa] em que ele está. */
    fun teto(marcos: Set<String>): Int = etapa(marcos)?.teto ?: NIVEL_MAXIMO

    /**
     * O poder do [nivel]: a escala de 1 a 100 em que as contas da luta foram feitas, L(n) = 100 × (n/1000)^(2/3).
     * Do nível 1 ao 2 são +0,59 de poder; do 999 ao 1000, +0,07. Todas as contas de nível passam por ele, com as
     * casas decimais.
     */
    fun poder(nivel: Int): Float = (100.0 * (nivel.coerceIn(1, NIVEL_MAXIMO) / 1000.0).pow(2.0 / 3.0)).toFloat()

    /** A diferença de poder (dL) entre o [nivelDoAlvo] e o [nivelDoHeroi]: positiva quando o alvo é mais forte. */
    fun diferenca(nivelDoHeroi: Int, nivelDoAlvo: Int): Float = poder(nivelDoAlvo) - poder(nivelDoHeroi)

    /**
     * A experiência que falta para passar do [nivel] para o seguinte: 40 + 6 × n^1,3. São 46 no nível 1, 160 no 10,
     * 2.429 no 100 e 47.638 no 999; do 1 ao 1000, 20,7 milhões.
     */
    fun experienciaPara(nivel: Int): Int = (40.0 + 6.0 * nivel.toDouble().pow(1.3)).roundToInt()

    /**
     * Quantas lutas cada nível pede (a meta do ritmo): (3,5 + 0,03L) / (15 × (n/1000)^(1/3)). No Vale, uma luta
     * por nível; no meio do jogo, meia. Para o jogo durar mais, aumente o 3,5: muda todas as regiões por igual.
     */
    fun lutasPorNivel(nivel: Int): Float {
        val n = nivel.coerceIn(1, NIVEL_MAXIMO)
        return ((3.5 + 0.03 * poder(n)) / (15.0 * (n / 1000.0).pow(1.0 / 3.0))).toFloat()
    }

    /**
     * A experiência de um monstro de peso 1 no [nivel]: 70% da experiência vem das lutas, e um bando de par pesa
     * 4,6, então cada ponto de peso vale E(n) × 0,152 / f(n).
     */
    private fun porPeso(nivel: Int): Float = experienciaPara(nivel) * 0.152f / lutasPorNivel(nivel)

    /**
     * Quanto a diferença de poder muda a experiência de uma luta ou missão. Contra quem é mais forte que o herói,
     * 5% a mais por ponto de poder, até 25%. Até 2 pontos abaixo, o normal. Mais abaixo que isso, cai rápido: 75%,
     * 50%, 30% e, com mais de 5 pontos, 10%. Quem fica forte demais para a região ganha pouco nela e é empurrado
     * para a próxima.
     */
    fun fatorDeNivel(nivelDoHeroi: Int, nivelDoAlvo: Int): Float {
        val d = -diferenca(nivelDoHeroi, nivelDoAlvo)
        return when {
            d < 0f -> (1f - 0.05f * d).coerceAtMost(1.25f)
            d <= 2f -> 1f
            d <= 3f -> 0.75f
            d <= 4f -> 0.5f
            d <= 5f -> 0.3f
            else -> 0.1f
        }
    }

    /**
     * A experiência de derrotar um monstro: a de peso 1 no nível dele, vezes o [peso] (os monstros de elite e os
     * chefes valem mais) e o [fatorDeNivel]. Pelo menos 1. No nível 1 são 3; no 30, 101; no 999, 16.710.
     */
    fun experienciaDoMonstro(nivelDoHeroi: Int, nivelDoMonstro: Int, peso: Float = 1f): Int =
        (porPeso(nivelDoMonstro) * peso * fatorDeNivel(nivelDoHeroi, nivelDoMonstro)).roundToInt().coerceAtLeast(1)

    /**
     * O prêmio em experiência de uma missão do [nivelDaMissao]: o mesmo que 3 lutas de par (13,8 de peso), vezes o
     * [fatorDeNivel]. A missão principal, a do chefe da área, paga o dobro.
     */
    fun experienciaDaMissao(nivelDoHeroi: Int, nivelDaMissao: Int, principal: Boolean = false): Int =
        (13.8f * porPeso(nivelDaMissao) * (if (principal) 2f else 1f) * fatorDeNivel(nivelDoHeroi, nivelDaMissao))
            .roundToInt()

    /** O prêmio em ouro de uma missão do [nivelDaMissao]: 30 no nível 3, 130 no 30. A principal paga o dobro. */
    fun ouroDaMissao(nivelDaMissao: Int, principal: Boolean = false): Int =
        ((15.0 + 6.0 * poder(nivelDaMissao).toDouble().pow(1.3)) * (if (principal) 2.0 else 1.0) / 5.0).roundToInt() * 5

    /** O ouro que um monstro do [nivel] deixa cair: 3 por ponto de poder, mais 1, vezes o [peso] e o [bonus]. */
    fun ouroDoMonstro(nivel: Int, peso: Float, bonus: Float = 1f): Int = ((poder(nivel) * 3f + 1f) * bonus * peso).roundToInt()

    /**
     * A vida máxima: 600, mais 100 por ponto de poder, mais metade da vida do equipamento. No nível 1, sem armadura,
     * 700; com o couro de par, 1.000; no 1000, com o couro de par, 11.860.
     */
    fun vidaMaxima(nivel: Int, eq: Atributos): Int = (600f + 100f * poder(nivel)).roundToInt() + eq[Atributo.VIDA] / 2

    /** A magia máxima: 12, mais 1 por ponto de poder, mais a magia do equipamento. A magia não vai ×10. */
    fun magiaMaxima(nivel: Int, eq: Atributos): Int = 12 + poder(nivel).roundToInt() + eq[Atributo.MAGIA]

    /** Os tipos de arma que batem com o poder mágico, e não com o ataque. */
    fun magico(t: TipoDeArma) = t == TipoDeArma.CAJADO || t == TipoDeArma.CETRO || t == TipoDeArma.GRIMORIO

    /**
     * Quanto o dano do herói é multiplicado: 3,5% por ponto de poder depois do primeiro, vezes 1 + ataque/60 (ou
     * poder mágico/60, nas armas de magia). A arma pesa: trocar de tier dá de 7 a 11% de dano.
     */
    fun forca(nivel: Int, tipo: TipoDeArma, eq: Atributos): Float {
        val atributo = if (magico(tipo)) eq[Atributo.PODER_MAGICO] else eq[Atributo.ATAQUE]
        return (1f + 0.035f * (poder(nivel) - 1f)) * (1f + atributo.coerceAtLeast(0) / 60f)
    }

    /**
     * A parte do dano dos golpes físicos que a defesa segura: defesa / (defesa + 75 + 2,6 × poder), até 60%.
     * O divisor cresce com o nível: com o equipamento de par, placas seguram uns 33%, couro 22% e tecido 10%.
     */
    fun defesa(eq: Atributos, nivel: Int): Float = reducao(eq[Atributo.DEFESA], nivel)

    /** A parte do dano mágico e de fogo que a resistência segura, na mesma conta da [defesa]. */
    fun resistencia(eq: Atributos, nivel: Int): Float = reducao(eq[Atributo.RESISTENCIA], nivel)

    private fun reducao(valor: Int, nivel: Int): Float {
        val v = valor.coerceAtLeast(0)
        return (v / (v + 75f + 2.6f * poder(nivel))).coerceAtMost(0.6f)
    }

    /** A chance de crítico do equipamento, de 0 a 1. */
    fun critico(eq: Atributos): Float = (eq[Atributo.CRITICO] / 100f).coerceIn(0f, 0.6f)

    /** Os segundos para uma carga da esquiva voltar: 3,5 s, menos a esquiva do equipamento em %, no mínimo 2 s. */
    fun recargaDaEsquiva(eq: Atributos): Float =
        (Esquiva.RECARGA * (1f - eq[Atributo.ESQUIVA] / 100f)).coerceIn(Esquiva.RECARGA_MINIMA, Esquiva.RECARGA)

    /** Quanto a velocidade do equipamento muda o passo do herói: 1 + velocidade/100, entre 0,85 e 1,2. */
    fun velocidade(eq: Atributos): Float = (1f + eq[Atributo.VELOCIDADE] / 100f).coerceIn(0.85f, 1.2f)

    /**
     * Quantos pontos de uso a arma precisa para a proficiência passar de [proficiencia] para a
     * seguinte: 6 por nível (12 para ir do 2 ao 3).
     */
    fun usoPara(proficiencia: Int): Int = 6 * proficiencia

    /**
     * Os pontos de uso que derrotar um monstro do [nivelDoMonstro] dá à arma. Como no plano, contra
     * monstros muito mais fracos que o herói (2 pontos de poder abaixo), a proficiência não sobe.
     */
    fun usoPorMonstro(nivelDoHeroi: Int, nivelDoMonstro: Int): Int = if (diferenca(nivelDoHeroi, nivelDoMonstro) >= -2f) 1 else 0
}
