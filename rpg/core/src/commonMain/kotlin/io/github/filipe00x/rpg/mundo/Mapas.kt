package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.historia.Personagem

/**
 * Um mapa da jornada: o [id], a [regiao] a que ele pertence e, num lugar fechado, o id do mapa em que fica a
 * entrada dele ([pai]). O mapa só se monta quando o herói chega: são dezenas, e o relógio tem pouca memória.
 */
class RegistroDeMapa(
    val id: String,
    val regiao: Regiao,
    val pai: String? = null,
    /** O que o herói sente ao entrar, enquanto o chefe da área está de pé e depois que ele cai. */
    val aoEntrar: String? = null,
    val depoisDoChefe: String? = null,
    montar: () -> MapaRegiao,
) {
    val mapa: MapaRegiao by lazy(montar)

    /** Um lugar fechado: uma caverna, um castelo. */
    val interior: Boolean get() = pai != null
}

/**
 * Todos os mapas por onde o herói anda: o de fora de cada região e os lugares fechados dentro dela (a Toca das
 * Brasas, o ninho da Tecelã, a Guilda de Valcoroa). A partida guarda o id do mapa ([MapaRegiao.id]); sem ele, o herói está no mapa de
 * fora da região.
 */
object Mapas {
    val TODOS: List<RegistroDeMapa> = listOf(
        RegistroDeMapa(ValeDoTrigo.ID, Regiao.VALE_DO_TRIGO) { ValeDoTrigo.mapa },
        RegistroDeMapa(
            TocaDasBrasas.ID, Regiao.VALE_DO_TRIGO, pai = ValeDoTrigo.ID,
            aoEntrar = "Lá no fundo, alguma coisa grande respira devagar.",
            depoisDoChefe = "O ninho está quieto. Só ficou o cheiro de feno queimado.",
        ) { TocaDasBrasas.mapa },
        RegistroDeMapa(BosqueDosSussurros.ID, Regiao.BOSQUE_DOS_SUSSURROS) { BosqueDosSussurros.mapa },
        RegistroDeMapa(
            NinhoDaTecela.ID, Regiao.BOSQUE_DOS_SUSSURROS, pai = BosqueDosSussurros.ID,
            aoEntrar = "Os fios tremem a cada passo. Alguém já sabe que você chegou.",
            depoisDoChefe = "As teias secaram. O silêncio agora é só silêncio.",
        ) { NinhoDaTecela.mapa },
        RegistroDeMapa(EstradaReal.ID, Regiao.ESTRADA_REAL) { EstradaReal.mapa },
        RegistroDeMapa(GuildaDeValcoroa.ID, Regiao.ESTRADA_REAL, pai = EstradaReal.ID) { GuildaDeValcoroa.mapa },
        RegistroDeMapa(GrandeTemplo.ID, Regiao.ESTRADA_REAL, pai = EstradaReal.ID) { GrandeTemplo.mapa },
        RegistroDeMapa(CasteloDeValcoroa.ID, Regiao.ESTRADA_REAL, pai = EstradaReal.ID) { CasteloDeValcoroa.mapa },
        RegistroDeMapa(
            ForteDeFerrugem.ID, Regiao.ESTRADA_REAL, pai = EstradaReal.ID,
            aoEntrar = "Uma fila de armaduras vazias. Quando você passa, os elmos viram para olhar.",
            depoisDoChefe = "As armaduras caíram onde estavam. Agora são só ferro.",
        ) { ForteDeFerrugem.mapa },
        RegistroDeMapa(LagosDeNevoa.ID, Regiao.LAGOS_DE_NEVOA) { LagosDeNevoa.mapa },
        RegistroDeMapa(CasaDaTsumugi.ID, Regiao.LAGOS_DE_NEVOA, pai = LagosDeNevoa.ID) { CasaDaTsumugi.mapa },
        RegistroDeMapa(
            BrejoFaminto.ID, Regiao.LAGOS_DE_NEVOA, pai = LagosDeNevoa.ID,
            aoEntrar = "Lá no fundo, alguém mexe uma panela e cantarola. O brejo inteiro ronca, como barriga.",
            depoisDoChefe = "O fogo verde apagou. Pela primeira vez, a água do brejo deixa ver o fundo.",
        ) { BrejoFaminto.mapa },
    )

    private val porId = TODOS.associateBy { it.id }
    private val deForaPorRegiao = TODOS.filter { !it.interior }.associateBy { it.regiao }

    /** Se a região já tem mapa. */
    fun tem(r: Regiao): Boolean = r in deForaPorRegiao

    /** O id do mapa de fora da região [r]. */
    fun idDeFora(r: Regiao): String = (deForaPorRegiao[r] ?: deForaPorRegiao.getValue(Regiao.VALE_DO_TRIGO)).id

    /** O mapa de fora da região [r]. */
    fun daRegiao(r: Regiao): MapaRegiao = porId.getValue(idDeFora(r)).mapa

    /** Os lugares fechados da região [r]. */
    fun interiores(r: Regiao): List<MapaRegiao> = TODOS.filter { it.interior && it.regiao == r }.map { it.mapa }

    fun existe(id: String): Boolean = id in porId

    /** O mapa de id [id], ou null se ele não existe. */
    fun de(id: String): MapaRegiao? = porId[id]?.mapa

    /** Se o mapa de id [id] é o de fora de alguma região. */
    fun deFora(id: String): Boolean = porId[id]?.interior == false

    /** A região do mapa de id [id], ou null se ele não existe. */
    fun regiaoDe(id: String): Regiao? = porId[id]?.regiao

    /** O mapa em que fica a entrada do lugar fechado [id], ou null no mapa de fora. */
    fun paiDe(id: String): String? = porId[id]?.pai

    /** Quem está agora no mapa de id [id], para quem tem estes [marcos]: os moradores que a história já trouxe e quem não anda. */
    fun gente(id: String, marcos: Set<String>): List<Personagem> {
        val m = de(id) ?: return emptyList()
        return m.moradores.filter { it.presente(marcos) }.map { it.quem } + m.pontos.mapNotNull { it.quem }
    }

    /**
     * O id do mapa da região [r] em que [quem] está agora, para quem tem estes [marcos]: o de fora ou um lugar
     * fechado (a guilda, o templo). Null se ninguém o encontra na região.
     */
    fun ondeEsta(quem: Personagem, r: Regiao, marcos: Set<String>): String? =
        TODOS.filter { it.regiao == r }.sortedBy { it.interior }.firstOrNull { quem in gente(it.id, marcos) }?.id

    /** O que o herói sente ao entrar no mapa [id], para quem tem estes [marcos]; null: nada de especial. */
    fun aoEntrar(id: String, marcos: Set<String>): String? {
        val r = porId[id] ?: return null
        return if (r.regiao.marcoDoChefe in marcos) r.depoisDoChefe else r.aoEntrar
    }

    /**
     * Quem está no mapa [de] e quer chegar ao mapa [para]: o id do próximo mapa do caminho. Dentro da mesma
     * região, o caminho entra e sai pelos lugares fechados; entre regiões, segue a estrada, uma de cada vez.
     * Null quando já chegou.
     */
    fun rumo(de: String, para: String): String? {
        if (de == para) return null
        val daqui = porId[de] ?: return null
        val alvo = porId[para] ?: return null
        // Do alvo para fora: o próprio, o lugar em que ele fica, o mapa de fora.
        val cadeia = generateSequence(alvo) { r -> r.pai?.let { porId[it] } }.toList()
        val i = cadeia.indexOfFirst { it.id == de }
        if (i > 0) return cadeia[i - 1].id
        daqui.pai?.let { return it }
        val passo = if (alvo.regiao.ordinal > daqui.regiao.ordinal) 1 else -1
        return Regiao.entries.getOrNull(daqui.regiao.ordinal + passo)?.let { deForaPorRegiao[it]?.id }
    }
}
