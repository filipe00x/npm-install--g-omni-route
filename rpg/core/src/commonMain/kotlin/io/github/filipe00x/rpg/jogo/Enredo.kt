package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.telas.Luz

/**
 * Um passo da história. O jogo guarda o [id] do passo em que o jogador está; ao voltar, ele recomeça
 * daquele passo.
 */
sealed class Passo(val id: String) {
    /**
     * As falas [de] a [ate] (inclusive) da [cena], com o herói no tile ([coluna], [linha]) do mapa e a
     * [luz] da hora. [desvio] diz o que acontece numa pergunta; [junta] é quem entra no grupo no fim.
     * [mapa] é o lugar fechado em que a cena acontece (a Toca), ou null no mapa de fora da região.
     */
    class Conversa(
        id: String,
        val cena: String,
        val de: Int,
        val ate: Int,
        val luz: Luz,
        val coluna: Int,
        val linha: Int,
        val desvio: Desvio? = null,
        val junta: Companheiro? = null,
        val mapa: String? = null,
    ) : Passo(id)

    /**
     * Uma luta da história: não dá para fugir, e quem cai tenta de novo. A vitória paga a
     * [experiencia] da cena, além da dos monstros.
     */
    class Luta(id: String, val encontro: Encontro, val experiencia: Int = 0) : Passo(id)

    /** O baú do Piaro: a escolha da primeira classe. */
    class Classe(id: String) : Passo(id)

    /**
     * O jogo livre no mapa da região: a vila, as missões e a estrada. Com [ate], o jogo livre dura até o
     * marco [ate] entrar na partida (a vitória sobre o chefe da área); aí a história continua.
     */
    class Livre(id: String, val ate: String? = null) : Passo(id)
}

/**
 * Numa pergunta, escolher a opção [opcao] toca a [cena] e volta para a mesma pergunta (a última fala
 * da cena repete as opções). É o "Recusar" da bênção.
 */
class Desvio(val opcao: Int, val cena: String)

/**
 * A ordem da história: o prólogo até a manhã depois do ataque, o jogo livre no Vale do Trigo até a
 * vitória sobre o Fagulho (a missão principal do Vale), a Toca, a partida com a Akari e a estrada.
 */
object Enredo {
    val PASSOS: List<Passo> = listOf(
        Passo.Conversa("acorda", "prologo.acorda", 0, 6, Luz.DIA, 8, 6),
        Passo.Conversa("treino", "prologo.treino", 0, 2, Luz.DIA, 4, 23),
        Passo.Luta("treino.luta", Encontros.TREINO, experiencia = 100),
        Passo.Conversa("treino.depois", "prologo.treino", 3, 8, Luz.DIA, 4, 23),
        Passo.Classe("classe"),
        Passo.Conversa("classe.depois", "prologo.treino", 9, 9, Luz.DIA, 4, 23),
        Passo.Conversa("javali", "prologo.javali", 0, 0, Luz.DIA, 11, 10),
        Passo.Luta("javali.luta", Encontros.JAVALI, experiencia = 120),
        Passo.Conversa("javali.depois", "prologo.javali", 1, 3, Luz.DIA, 11, 10),
        Passo.Conversa("festa", "prologo.festa", 0, 5, Luz.ENTARDECER, 11, 6),
        Passo.Conversa("morro", "prologo.morro", 0, 8, Luz.ENTARDECER, 21, 5),
        Passo.Conversa("ataque", "prologo.ataque", 0, 3, Luz.NOITE, 21, 12),
        Passo.Luta("ataque.luta", Encontros.ATAQUE, experiencia = 200),
        Passo.Conversa("ataque.depois", "prologo.ataque", 4, 6, Luz.NOITE, 21, 12),
        Passo.Conversa("bencao", "prologo.bencao", 0, 7, Luz.FEIXE, 17, 21, desvio = Desvio(1, "prologo.recusa")),
        Passo.Conversa("manha", "prologo.manha", 0, 7, Luz.DIA, 11, 6),
        Passo.Livre("vale", ate = Regiao.VALE_DO_TRIGO.marcoDoChefe),
        Passo.Conversa("toca", "prologo.toca", 0, 5, Luz.DIA, 15, 9, mapa = TocaDasBrasas.ID),
        Passo.Conversa("partida", "prologo.partida", 0, 9, Luz.DIA, 22, 12, junta = Companheiro.AKARI),
        Passo.Livre("estrada"),
    )

    private val porId = PASSOS.associateBy { it.id }

    val PRIMEIRO: String get() = PASSOS.first().id

    fun existe(id: String) = id in porId

    fun passo(id: String): Passo = porId[id] ?: PASSOS.first()

    /** O passo que vem depois de [id] (o último, o jogo livre, não tem depois: fica nele). */
    fun depois(id: String): Passo {
        val i = PASSOS.indexOfFirst { it.id == id }
        return PASSOS.getOrNull(i + 1) ?: PASSOS.last()
    }

    /** Se a história já chegou ao jogo livre. */
    fun livre(id: String) = passo(id) is Passo.Livre

    /** Se o jogo livre do passo [id] já acabou: o marco que ele esperava está nos [marcos]. */
    fun continua(id: String, marcos: Set<String>): Boolean = (passo(id) as? Passo.Livre)?.ate?.let { it in marcos } ?: false

    /**
     * O passo de uma partida salva numa versão antiga do jogo: lá, a partida vinha logo depois da bênção.
     * Quem parou nela, sem ter vencido o chefe do Vale, volta para a manhã seguinte.
     */
    fun ajustar(id: String, marcos: Set<String>): String =
        if (id == "partida" && Regiao.VALE_DO_TRIGO.marcoDoChefe !in marcos) "manha" else id

    /** Confere as falas: cada conversa aponta para falas que existem. */
    internal fun conferir() {
        for (p in PASSOS) if (p is Passo.Conversa) {
            val cena = Historia.cena(p.cena)
            require(p.de in cena.falas.indices && p.ate in p.de..cena.falas.lastIndex) { "Falas fora da cena em ${p.id}" }
            p.desvio?.let { Historia.cena(it.cena) }
        }
    }
}
