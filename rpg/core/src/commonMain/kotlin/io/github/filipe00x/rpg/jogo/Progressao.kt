package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.itens.Atributo
import io.github.filipe00x.rpg.itens.Atributos

/**
 * As contas da progressão: a experiência de cada nível, a vida e a magia, a força e a defesa que o
 * nível e o equipamento dão na luta e a proficiência com as armas. A força dos monstros de cada nível
 * fica em [io.github.filipe00x.rpg.combate.NivelDoMonstro]. São valores de rascunho, para ajustar jogando.
 */
object Progressao {
    const val NIVEL_MAXIMO = 50
    const val PROFICIENCIA_MAXIMA = 10

    /** A primeira classe, escolhida no treino do Piaro, já começa com esta proficiência. */
    const val PROFICIENCIA_DA_PRIMEIRA_CLASSE = 2

    /** Poções que cabem na mochila. */
    const val POCOES_MAXIMAS = 5
    const val PRECO_DA_POCAO = 20

    /** A experiência que falta para passar do [nivel] para o seguinte: 40, 60, 80... */
    fun experienciaPara(nivel: Int): Int = 20 * nivel + 20

    /** A vida máxima: cresce 5 por nível, mais a vida do equipamento. No nível 3, sem armadura, 40. */
    fun vidaMaxima(nivel: Int, eq: Atributos): Int = 25 + 5 * nivel + eq[Atributo.VIDA]

    /** A magia máxima: cresce 1 por nível, mais a magia do equipamento. */
    fun magiaMaxima(nivel: Int, eq: Atributos): Int = 12 + nivel + eq[Atributo.MAGIA]

    /** Os tipos de arma que batem com o poder mágico, e não com o ataque. */
    fun magico(t: TipoDeArma) = t == TipoDeArma.CAJADO || t == TipoDeArma.CETRO || t == TipoDeArma.GRIMORIO

    /**
     * Quanto o dano do herói é multiplicado: +6% por nível depois do primeiro e +1% por ponto de
     * ataque (ou de poder mágico, nas armas de magia) do equipamento.
     */
    fun forca(nivel: Int, tipo: TipoDeArma, eq: Atributos): Float {
        val atributo = if (magico(tipo)) eq[Atributo.PODER_MAGICO] else eq[Atributo.ATAQUE]
        return 1f + 0.06f * (nivel - 1) + atributo / 100f
    }

    /** A parte do dano que a defesa segura: defesa / (defesa + 80), até 60%. */
    fun defesa(eq: Atributos): Float {
        val d = eq[Atributo.DEFESA].coerceAtLeast(0)
        return (d / (d + 80f)).coerceAtMost(0.6f)
    }

    /** A chance de crítico do equipamento, de 0 a 1. */
    fun critico(eq: Atributos): Float = (eq[Atributo.CRITICO] / 100f).coerceIn(0f, 0.6f)

    /**
     * Quantos pontos de uso a arma precisa para a proficiência passar de [proficiencia] para a
     * seguinte: 6 por nível (12 para ir do 2 ao 3).
     */
    fun usoPara(proficiencia: Int): Int = 6 * proficiencia

    /**
     * Os pontos de uso que derrotar um monstro do [nivelDoMonstro] dá à arma. Como no plano, contra
     * monstros muito mais fracos que o herói, a proficiência não sobe.
     */
    fun usoPorMonstro(nivelDoHeroi: Int, nivelDoMonstro: Int): Int = if (nivelDoMonstro >= nivelDoHeroi - 2) 1 else 0
}
