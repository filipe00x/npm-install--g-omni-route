package io.github.filipe00x.rpg.itens

import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import kotlin.math.roundToInt

/** Os atributos que o equipamento dá. Crítico, esquiva e velocidade são em porcentagem. */
enum class Atributo(val nome: String, val sigla: String, val porcentagem: Boolean = false) {
    VIDA("Vida", "VID"),
    MAGIA("Magia", "MAG"),
    ATAQUE("Ataque", "ATQ"),
    PODER_MAGICO("Poder mágico", "POD"),
    DEFESA("Defesa", "DEF"),
    RESISTENCIA("Resistência mágica", "RES"),
    CRITICO("Crítico", "CRI", porcentagem = true),
    ESQUIVA("Esquiva", "ESQ", porcentagem = true),
    VELOCIDADE("Velocidade", "VEL", porcentagem = true),
    ;

    /** O valor com sinal e, se for o caso, o "%": "+12", "-2%". */
    fun formatar(valor: Int): String = (if (valor >= 0) "+$valor" else "$valor") + if (porcentagem) "%" else ""
}

/** Um conjunto de atributos, na ordem de [Atributo]. Os que valem zero não aparecem. */
class Atributos(valores: Map<Atributo, Int>) {
    private val valores: Map<Atributo, Int> = Atributo.entries.mapNotNull { a -> valores[a]?.takeIf { it != 0 }?.let { a to it } }.toMap()

    operator fun get(a: Atributo): Int = valores[a] ?: 0

    operator fun plus(outros: Atributos): Atributos =
        Atributos(Atributo.entries.associateWith { this[it] + outros[it] })

    /** Os atributos que não são zero, na ordem de [Atributo]. */
    val lista: List<Pair<Atributo, Int>> get() = valores.toList()

    override fun equals(other: Any?): Boolean = other is Atributos && other.valores == valores
    override fun hashCode(): Int = valores.hashCode()
    override fun toString(): String = lista.joinToString(", ") { (a, v) -> "${a.nome} ${a.formatar(v)}" }

    companion object {
        val NENHUM = Atributos(emptyMap())

        fun de(vararg pares: Pair<Atributo, Int>) = Atributos(pares.toMap())
    }
}

/** Onde cada peça vai no corpo do herói. */
enum class Espaco(val nome: String) {
    ARMA("Arma"),
    CABECA("Cabeça"),
    PEITO("Peito"),
    PES("Pés"),
    CAPA("Capa"),
    ;

    companion object {
        val ARMADURA = listOf(CABECA, PEITO, PES, CAPA)
    }
}

/**
 * A força do equipamento. Todas as peças de uma mesma linha, num mesmo espaço e tier, têm os mesmos
 * atributos, e todas as armas de um mesmo tipo também: o que muda de uma para outra é a habilidade
 * (veja [Efeitos]). O tier multiplica os números; as porcentagens crescem mais devagar e dobram do T1
 * ao T8. A velocidade que as placas tiram não muda com o tier.
 */
object Forca {
    /** Quanto cada tier multiplica os números do T1. */
    val FATORES = floatArrayOf(1.0f, 1.3f, 1.6f, 2.0f, 2.4f, 2.9f, 3.5f, 4.2f)

    /** O nível mínimo para usar cada tier: o começo da faixa da primeira cidade que o vende. */
    val NIVEL_MINIMO = intArrayOf(1, 30, 75, 135, 270, 355, 535, 635)

    /** O preço de uma arma em cada tier, em ouro. As peças de armadura custam uma parte disso. */
    val PRECO_DA_ARMA = intArrayOf(60, 150, 320, 600, 1000, 1600, 2500, 4000)

    /** Que parte do preço de uma arma custa cada espaço. */
    private fun parteDoPreco(e: Espaco) = when (e) {
        Espaco.ARMA -> 1.0f
        Espaco.PEITO -> 0.8f
        Espaco.CABECA -> 0.5f
        Espaco.PES, Espaco.CAPA -> 0.4f
    }

    fun preco(espaco: Espaco, tier: Tier): Int {
        val bruto = PRECO_DA_ARMA[tier.ordinal] * parteDoPreco(espaco)
        // Arredonda para 5 (até 1000) ou 10 (acima), para os preços ficarem redondos na loja.
        val passo = if (bruto < 1000f) 5 else 10
        return (bruto / passo).roundToInt() * passo
    }

    fun nivelMinimo(tier: Tier) = NIVEL_MINIMO[tier.ordinal]

    /** A proficiência com o tipo de arma que cada tier pede: o número do tier. */
    fun proficienciaMinima(tier: Tier) = tier.numero

    private fun escalar(a: Atributo, valor: Int, tier: Tier): Int = when {
        // As placas pesam igual em qualquer tier.
        a == Atributo.VELOCIDADE && valor < 0 -> valor
        a.porcentagem -> (valor * (1f + tier.ordinal / 7f)).roundToInt()
        else -> (valor * FATORES[tier.ordinal]).roundToInt()
    }

    private fun escalar(base: Atributos, tier: Tier) =
        Atributos(base.lista.associate { (a, v) -> a to escalar(a, v, tier) })

    /** Os atributos de uma peça de armadura no T1, por linha e espaço. */
    fun baseDaArmadura(linha: LinhaDeArmadura, espaco: Espaco): Atributos {
        require(espaco != Espaco.ARMA) { "A arma não é peça de armadura" }
        return when (linha) {
            // Placas: muita vida e defesa, um pouco de resistência, e pesam (menos velocidade).
            LinhaDeArmadura.PLACAS -> when (espaco) {
                Espaco.PEITO -> Atributos.de(Atributo.VIDA to 400, Atributo.DEFESA to 16, Atributo.RESISTENCIA to 4, Atributo.VELOCIDADE to -2)
                Espaco.CABECA -> Atributos.de(Atributo.VIDA to 250, Atributo.DEFESA to 10, Atributo.RESISTENCIA to 3, Atributo.VELOCIDADE to -1)
                Espaco.PES -> Atributos.de(Atributo.VIDA to 200, Atributo.DEFESA to 8, Atributo.RESISTENCIA to 2, Atributo.VELOCIDADE to -2)
                else -> Atributos.de(Atributo.VIDA to 150, Atributo.DEFESA to 6, Atributo.RESISTENCIA to 3)
            }
            // Couro: vida e defesa médias, com crítico, esquiva e um pouco de velocidade.
            LinhaDeArmadura.COURO -> when (espaco) {
                Espaco.PEITO -> Atributos.de(Atributo.VIDA to 240, Atributo.DEFESA to 9, Atributo.CRITICO to 3, Atributo.ESQUIVA to 2)
                Espaco.CABECA -> Atributos.de(Atributo.VIDA to 150, Atributo.DEFESA to 6, Atributo.CRITICO to 2)
                Espaco.PES -> Atributos.de(Atributo.VIDA to 120, Atributo.DEFESA to 5, Atributo.ESQUIVA to 2, Atributo.VELOCIDADE to 2)
                else -> Atributos.de(Atributo.VIDA to 90, Atributo.DEFESA to 4, Atributo.CRITICO to 1, Atributo.ESQUIVA to 1)
            }
            // Tecido: magia, poder mágico e resistência, com pouca defesa.
            LinhaDeArmadura.TECIDO -> when (espaco) {
                Espaco.PEITO -> Atributos.de(Atributo.MAGIA to 24, Atributo.PODER_MAGICO to 10, Atributo.RESISTENCIA to 8, Atributo.DEFESA to 4)
                Espaco.CABECA -> Atributos.de(Atributo.MAGIA to 15, Atributo.PODER_MAGICO to 7, Atributo.RESISTENCIA to 5, Atributo.DEFESA to 2)
                Espaco.PES -> Atributos.de(Atributo.MAGIA to 12, Atributo.PODER_MAGICO to 5, Atributo.RESISTENCIA to 4, Atributo.DEFESA to 2)
                else -> Atributos.de(Atributo.MAGIA to 9, Atributo.PODER_MAGICO to 4, Atributo.RESISTENCIA to 5, Atributo.DEFESA to 1)
            }
        }
    }

    /** Os atributos de uma arma no T1. Todas as armas de um tipo têm os mesmos. */
    fun baseDaArma(tipo: TipoDeArma): Atributos = when (tipo) {
        TipoDeArma.ESPADA -> Atributos.de(Atributo.ATAQUE to 20, Atributo.CRITICO to 2)
        TipoDeArma.LANCA -> Atributos.de(Atributo.ATAQUE to 22, Atributo.DEFESA to 4)
        TipoDeArma.MACHADO -> Atributos.de(Atributo.ATAQUE to 25, Atributo.VIDA to 100)
        TipoDeArma.MARTELO -> Atributos.de(Atributo.ATAQUE to 16, Atributo.DEFESA to 14)
        TipoDeArma.ARCO -> Atributos.de(Atributo.ATAQUE to 20, Atributo.CRITICO to 3)
        TipoDeArma.BESTA -> Atributos.de(Atributo.ATAQUE to 23, Atributo.CRITICO to 2)
        TipoDeArma.ADAGAS -> Atributos.de(Atributo.ATAQUE to 18, Atributo.CRITICO to 3)
        TipoDeArma.CAJADO -> Atributos.de(Atributo.PODER_MAGICO to 24, Atributo.MAGIA to 10)
        TipoDeArma.CETRO -> Atributos.de(Atributo.PODER_MAGICO to 19, Atributo.RESISTENCIA to 8)
        TipoDeArma.GRIMORIO -> Atributos.de(Atributo.PODER_MAGICO to 22, Atributo.MAGIA to 12)
    }

    /** O forcado do começo: fraco, sem tier. */
    val FORCADO = Atributos.de(Atributo.ATAQUE to 8)

    fun daArmadura(linha: LinhaDeArmadura, espaco: Espaco, tier: Tier) = escalar(baseDaArmadura(linha, espaco), tier)

    fun daArma(tipo: TipoDeArma, tier: Tier) = escalar(baseDaArma(tipo), tier)
}
