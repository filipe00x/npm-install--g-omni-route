package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.arte.TipoDeArma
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
 * [io.github.filipe00x.rpg.combate.NivelDoMonstro]. São valores de rascunho, para ajustar jogando.
 */
object Progressao {
    const val NIVEL_MAXIMO = 1000
    const val PROFICIENCIA_MAXIMA = 10

    /** A primeira classe, escolhida no treino do Piaro, já começa com esta proficiência. */
    const val PROFICIENCIA_DA_PRIMEIRA_CLASSE = 2

    /** Poções que cabem na mochila. */
    const val POCOES_MAXIMAS = 5
    const val PRECO_DA_POCAO = 20

    /** Os níveis das áreas do fim, depois das 10 regiões. */
    val NIVEIS_DO_ECLIPSE = 745..825
    val NIVEIS_DO_REINO_DOS_MORTOS = 825..910
    val NIVEIS_DO_ALTAR = 910..1000

    /**
     * As etapas da jornada, na ordem: as 10 regiões, o Castelo do Eclipse e o Reino dos Mortos. O
     * Altar dos Céus não tem teto: ele vai até o [NIVEL_MAXIMO].
     */
    val ETAPAS: List<Etapa> = Regiao.entries.map { Etapa(it.nome, it.teto, it.chefe, it.marcoDoChefe) } + listOf(
        Etapa("Castelo do Eclipse", NIVEIS_DO_ECLIPSE.last, "Diabolus", "chefe.castelo_do_eclipse"),
        Etapa("Reino dos Mortos", NIVEIS_DO_REINO_DOS_MORTOS.last, "o Rei que Você Seria", "chefe.reino_dos_mortos"),
    )

    /** A etapa em que o herói está: a primeira cujo chefe ainda não caiu. Depois do Reino dos Mortos, nenhuma. */
    fun etapa(marcos: Set<String>): Etapa? = ETAPAS.firstOrNull { it.marco !in marcos }

    /** O nível mais alto que o herói pode ter agora: o teto da [etapa] em que ele está. */
    fun teto(marcos: Set<String>): Int = etapa(marcos)?.teto ?: NIVEL_MAXIMO

    /**
     * A experiência que falta para passar do [nivel] para o seguinte. Cresce com o nível elevado a 1,5:
     * 100, 210, 352, 520... Do 1 ao 10 são 7.024 pontos; do 99 ao 100, mais de 59 mil.
     */
    fun experienciaPara(nivel: Int): Int = (60.0 * nivel.toDouble().pow(1.5) + 40.0).roundToInt()

    /**
     * Quanto a diferença de nível muda a experiência de uma luta ou missão. Contra quem está acima do
     * herói, 5% a mais por nível, até 25%. Até 2 níveis abaixo, o normal. Mais abaixo que isso, cai
     * rápido: 75%, 50%, 30% e, a partir de 6 níveis, 10%. Quem fica forte demais para a região ganha
     * pouco nela e é empurrado para a próxima.
     */
    fun fatorDeNivel(nivelDoHeroi: Int, nivelDoAlvo: Int): Float {
        val d = nivelDoHeroi - nivelDoAlvo
        return when {
            d < 0 -> (1f - 0.05f * d).coerceAtMost(1.25f)
            d <= 2 -> 1f
            d == 3 -> 0.75f
            d == 4 -> 0.5f
            d == 5 -> 0.3f
            else -> 0.1f
        }
    }

    /**
     * A experiência de derrotar um monstro: 3% do que o nível dele pede, vezes o [peso] (os monstros
     * de elite e os chefes valem mais) e o [fatorDeNivel]. Pelo menos 1.
     */
    fun experienciaDoMonstro(nivelDoHeroi: Int, nivelDoMonstro: Int, peso: Float = 1f): Int =
        (0.03f * experienciaPara(nivelDoMonstro) * peso * fatorDeNivel(nivelDoHeroi, nivelDoMonstro))
            .roundToInt().coerceAtLeast(1)

    /**
     * O prêmio em experiência de uma missão do [nivelDaMissao]: 60% do que o nível dela pede, vezes o
     * [fatorDeNivel]. A missão principal, a do chefe da área, paga o dobro.
     */
    fun experienciaDaMissao(nivelDoHeroi: Int, nivelDaMissao: Int, principal: Boolean = false): Int =
        (0.6f * experienciaPara(nivelDaMissao) * (if (principal) 2f else 1f) * fatorDeNivel(nivelDoHeroi, nivelDaMissao))
            .roundToInt()

    /** O prêmio em ouro de uma missão do [nivelDaMissao]: 30 no nível 2, 135 no 10. A principal paga o dobro. */
    fun ouroDaMissao(nivelDaMissao: Int, principal: Boolean = false): Int =
        ((15.0 + 6.0 * nivelDaMissao.toDouble().pow(1.3)) * (if (principal) 2.0 else 1.0) / 5.0).roundToInt() * 5

    /**
     * A vida máxima: 60, mais 10 por nível, mais metade da vida do equipamento. No nível 3, sem armadura, 90;
     * com o couro de par, 120. A armadura dá uns 20 a 45% da vida.
     */
    fun vidaMaxima(nivel: Int, eq: Atributos): Int = 60 + 10 * nivel + eq[Atributo.VIDA] / 2

    /** A magia máxima: cresce 1 por nível, mais a magia do equipamento. */
    fun magiaMaxima(nivel: Int, eq: Atributos): Int = 12 + nivel + eq[Atributo.MAGIA]

    /** Os tipos de arma que batem com o poder mágico, e não com o ataque. */
    fun magico(t: TipoDeArma) = t == TipoDeArma.CAJADO || t == TipoDeArma.CETRO || t == TipoDeArma.GRIMORIO

    /**
     * Quanto o dano do herói é multiplicado: 3,5% por nível depois do primeiro, vezes 1 + ataque/60 (ou poder
     * mágico/60, nas armas de magia). A arma pesa: trocar de tier dá de 7 a 11% de dano.
     */
    fun forca(nivel: Int, tipo: TipoDeArma, eq: Atributos): Float {
        val atributo = if (magico(tipo)) eq[Atributo.PODER_MAGICO] else eq[Atributo.ATAQUE]
        return (1f + 0.035f * (nivel - 1)) * (1f + atributo.coerceAtLeast(0) / 60f)
    }

    /**
     * A parte do dano dos golpes físicos que a defesa segura: defesa / (defesa + 75 + 2,6 × nível), até 60%.
     * O divisor cresce com o nível: com o equipamento de par, placas seguram uns 33%, couro 22% e tecido 10%.
     */
    fun defesa(eq: Atributos, nivel: Int): Float = reducao(eq[Atributo.DEFESA], nivel)

    /** A parte do dano mágico e de fogo que a resistência segura, na mesma conta da [defesa]. */
    fun resistencia(eq: Atributos, nivel: Int): Float = reducao(eq[Atributo.RESISTENCIA], nivel)

    private fun reducao(valor: Int, nivel: Int): Float {
        val v = valor.coerceAtLeast(0)
        return (v / (v + 75f + 2.6f * nivel)).coerceAtMost(0.6f)
    }

    /** A chance de crítico do equipamento, de 0 a 1. */
    fun critico(eq: Atributos): Float = (eq[Atributo.CRITICO] / 100f).coerceIn(0f, 0.6f)

    /** Os segundos para uma carga da esquiva voltar: 3 s, menos a esquiva do equipamento em %, no mínimo 1,8 s. */
    fun recargaDaEsquiva(eq: Atributos): Float = (3f * (1f - eq[Atributo.ESQUIVA] / 100f)).coerceIn(1.8f, 3f)

    /** Quanto a velocidade do equipamento muda o passo do herói: 1 + velocidade/100, entre 0,85 e 1,2. */
    fun velocidade(eq: Atributos): Float = (1f + eq[Atributo.VELOCIDADE] / 100f).coerceIn(0.85f, 1.2f)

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
