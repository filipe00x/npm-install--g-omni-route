package io.github.filipe00x.rpg.historia

/**
 * Todas as cenas do jogo, na ordem da história: do prólogo ao epílogo, depois as conversas do
 * acampamento, as cartas do Piaro e o povo das cidades. O enredo inteiro está no docs/HISTORIA.md;
 * as falas, no docs/DIALOGOS.md, que é gerado a partir daqui.
 */
object Historia {
    val cenas: List<Cena> by lazy {
        CENAS_DO_PROLOGO + CENAS_DO_ATO_I + CENAS_DO_ATO_II + CENAS_DO_ATO_III + CENAS_DO_ATO_IV +
            CENAS_DO_FINAL + CENAS_DO_ACAMPAMENTO + CENAS_DAS_CARTAS + CENAS_DO_POVO
    }

    private val porId: Map<String, Cena> by lazy { cenas.associateBy { it.id } }

    fun cena(id: String): Cena = porId[id] ?: error("Cena desconhecida: $id")

    fun daParte(parte: Parte): List<Cena> = cenas.filter { it.parte == parte }

    /** Todas as falas, de todas as cenas. */
    val falas: List<Fala> get() = cenas.flatMap { it.falas }
}
