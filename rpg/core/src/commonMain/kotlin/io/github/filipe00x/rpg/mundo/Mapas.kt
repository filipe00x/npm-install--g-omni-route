package io.github.filipe00x.rpg.mundo

/**
 * Todos os mapas por onde o herói anda: o de fora de cada região e os lugares fechados dentro dela (a
 * Toca das Brasas). A partida guarda o id do mapa ([MapaRegiao.id]); sem ele, o herói está no mapa de
 * fora da região.
 */
object Mapas {
    /** O mapa de fora da região [r]. As regiões que ainda não têm mapa usam o do Vale do Trigo. */
    fun daRegiao(r: Regiao): MapaRegiao = when (r) {
        Regiao.VALE_DO_TRIGO -> ValeDoTrigo.mapa
        else -> ValeDoTrigo.mapa
    }

    /** Os lugares fechados da região [r]. */
    fun interiores(r: Regiao): List<MapaRegiao> = when (r) {
        Regiao.VALE_DO_TRIGO -> listOf(TocaDasBrasas.mapa)
        else -> emptyList()
    }

    /** O mapa de id [id], ou null se ele não existe. */
    fun de(id: String): MapaRegiao? = when (id) {
        ValeDoTrigo.ID -> ValeDoTrigo.mapa
        TocaDasBrasas.ID -> TocaDasBrasas.mapa
        else -> null
    }

    /** Se o mapa de id [id] é o de fora de alguma região. */
    fun deFora(id: String): Boolean = Regiao.entries.any { daRegiao(it).id == id }
}
