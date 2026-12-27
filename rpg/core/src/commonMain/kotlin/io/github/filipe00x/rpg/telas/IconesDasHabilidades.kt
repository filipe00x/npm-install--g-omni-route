package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Interface
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.combate.EspacoDeHabilidade
import io.github.filipe00x.rpg.combate.Habilidade
import io.github.filipe00x.rpg.combate.HabilidadeDaClasse
import io.github.filipe00x.rpg.combate.Ult
import io.github.filipe00x.rpg.gfx.Sprite

/**
 * O ícone de cada habilidade nos botões e nas listas. Por enquanto só as do Espadachim e a ult
 * da espada longa têm desenho próprio; as outras usam o ícone do espaço: um corte para as
 * simples, uma explosão dourada para as fortes e uma estrela violeta para as ults.
 */
object IconesDasHabilidades {
    private val PROPRIOS: Map<String, Sprite> by lazy {
        mapOf(
            "Corte Duplo" to Interface.CORTE_DUPLO,
            "Investida" to Interface.INVESTIDA,
            "Talho" to Interface.TALHO,
            "Guarda Alta" to Interface.GUARDA_ALTA,
            "Corte Giratório" to Interface.CORTE_GIRATORIO,
            "Golpe Preciso" to Interface.GOLPE_PRECISO,
            "Corte do Horizonte" to Interface.CORTE_DO_HORIZONTE,
        )
    }

    /** Os nomes das habilidades que já têm ícone próprio. */
    val comIconeProprio: Set<String> get() = PROPRIOS.keys

    fun de(h: Habilidade): Sprite = PROPRIOS[h.nome] ?: when (h) {
        is HabilidadeDaClasse -> if (h.espaco == EspacoDeHabilidade.SIMPLES) Interface.HABILIDADE_SIMPLES else Interface.HABILIDADE_FORTE
        is Ult -> Interface.ULT
    }

    /** O ícone do tipo de arma, que é também o da classe. */
    fun daArma(t: TipoDeArma): Sprite = when (t) {
        TipoDeArma.ESPADA -> Interface.ESPADA
        TipoDeArma.LANCA -> Interface.LANCA
        TipoDeArma.MACHADO -> Interface.MACHADO
        TipoDeArma.MARTELO -> Interface.ESCUDO
        TipoDeArma.ARCO -> Interface.ARCO
        TipoDeArma.BESTA -> Interface.BESTA
        TipoDeArma.ADAGAS -> Interface.ADAGAS
        TipoDeArma.CAJADO -> Interface.CAJADO
        TipoDeArma.CETRO -> Interface.CETRO
        TipoDeArma.GRIMORIO -> Interface.GRIMORIO
    }
}
