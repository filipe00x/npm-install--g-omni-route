package io.github.filipe00x.rpg.itens

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.LinhaDeArmadura
import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * A loja de equipamento de uma cidade. Cada cidade tem um vendedor, e ele vende todas as armas e
 * todas as peças de armadura, só que no tier da cidade: quanto mais longe na jornada, maior o tier.
 * São 10 cidades para 8 tiers, então duas cidades repetem o tier da anterior: o tier segue a faixa
 * de nível da região.
 */
class Loja(val regiao: Regiao) {
    val tier: Tier get() = tierDa(regiao)

    /** O nome do vendedor (sugestão) e o ofício dele. */
    val vendedor: String get() = vendedorDa(regiao).first
    val oficio: String get() = vendedorDa(regiao).second

    fun armas(tipo: TipoDeArma): List<ItemDeArma> =
        Arma.entries.filter { it.temTier && it.tipo == tipo }.map { ItemDeArma(it, tier) }

    fun armaduras(linha: LinhaDeArmadura): List<ItemDeArmadura> =
        Conjunto.entries.filter { it.linha == linha }.flatMap { c -> Espaco.ARMADURA.map { ItemDeArmadura(c, it, tier) } }

    /** Tudo o que a loja vende: as 70 armas e as 84 peças de armadura. */
    val estoque: List<Item>
        get() = TipoDeArma.entries.flatMap { armas(it) } + LinhaDeArmadura.entries.flatMap { armaduras(it) }

    companion object {
        /** As lojas na ordem da jornada. */
        val TODAS: List<Loja> by lazy { Regiao.COM_CIDADE.map { Loja(it) } }

        /** O tier que a cidade vende. Os Montes de Ferro e a Tundra de Cristal repetem o tier anterior. */
        fun tierDa(r: Regiao): Tier = when (r) {
            Regiao.VALE_DO_TRIGO -> Tier.T1
            Regiao.BOSQUE_DOS_SUSSURROS -> Tier.T2
            Regiao.ESTRADA_REAL -> Tier.T3
            Regiao.LAGOS_DE_NEVOA, Regiao.MONTES_DE_FERRO -> Tier.T4
            Regiao.COSTA_DAS_GAIVOTAS -> Tier.T5
            Regiao.DESERTO_DE_AMBAR, Regiao.TUNDRA_DE_CRISTAL -> Tier.T6
            Regiao.RUINAS_DE_AELORIA -> Tier.T7
            // Nas áreas do fim não há loja: o equipamento é o do último ferreiro.
            Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE, Regiao.REINO_DOS_MORTOS, Regiao.ALTAR_DOS_CEUS -> Tier.T8
        }

        private fun vendedorDa(r: Regiao): Pair<String, String> = when (r) {
            Regiao.VALE_DO_TRIGO -> "Tetsu" to "ferreiro"
            Regiao.BOSQUE_DOS_SUSSURROS -> "Hisa" to "curtidora"
            Regiao.ESTRADA_REAL -> "Mestre Bizen" to "armeiro do rei"
            Regiao.LAGOS_DE_NEVOA -> "Tsumugi" to "tecelã"
            Regiao.MONTES_DE_FERRO -> "Brom" to "ferreiro anão"
            Regiao.COSTA_DAS_GAIVOTAS -> "Capitã Isana" to "mercadora do porto"
            Regiao.DESERTO_DE_AMBAR -> "Zahir" to "mercador de caravana"
            Regiao.TUNDRA_DE_CRISTAL -> "Shimo" to "peleira"
            Regiao.RUINAS_DE_AELORIA -> "Elarin" to "armeiro élfico"
            Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE, Regiao.REINO_DOS_MORTOS, Regiao.ALTAR_DOS_CEUS ->
                "Ittetsu" to "o último ferreiro"
        }
    }
}
