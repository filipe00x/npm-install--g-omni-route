package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.telas.Luz

/**
 * Um passo da história. O jogo guarda o [id] do passo em que o jogador está; ao voltar, ele recomeça
 * daquele passo.
 */
sealed class Passo(val id: String) {
    /**
     * As falas [de] a [ate] (inclusive) da [cena], com o herói no tile ([coluna], [linha]) do mapa e a
     * [luz] da hora. [desvio] diz o que acontece numa pergunta; [junta] é quem entra no grupo no fim.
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
    ) : Passo(id)

    /**
     * Uma luta da história: não dá para fugir, e quem cai tenta de novo. A vitória paga a
     * [experiencia] da cena, além da dos monstros.
     */
    class Luta(id: String, val encontro: Encontro, val experiencia: Int = 0) : Passo(id)

    /** O baú do Piaro: a escolha da primeira classe. */
    class Classe(id: String) : Passo(id)

    /** O jogo livre no mapa da região: a vila, as missões e a estrada. */
    class Livre(id: String) : Passo(id)
}

/**
 * Numa pergunta, escolher a opção [opcao] toca a [cena] e volta para a mesma pergunta (a última fala
 * da cena repete as opções). É o "Recusar" da bênção.
 */
class Desvio(val opcao: Int, val cena: String)

/** A ordem da história: o prólogo inteiro e, depois dele, o jogo livre no Vale do Trigo. */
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
        Passo.Conversa("morro", "prologo.morro", 0, 8, Luz.ENTARDECER, 19, 5),
        Passo.Conversa("ataque", "prologo.ataque", 0, 3, Luz.NOITE, 21, 12),
        Passo.Luta("ataque.luta", Encontros.ATAQUE, experiencia = 200),
        Passo.Conversa("ataque.depois", "prologo.ataque", 4, 6, Luz.NOITE, 21, 12),
        Passo.Conversa("bencao", "prologo.bencao", 0, 6, Luz.FEIXE, 17, 21, desvio = Desvio(1, "prologo.recusa")),
        Passo.Conversa("partida", "prologo.partida", 0, 10, Luz.DIA, 11, 2, junta = Companheiro.AKARI),
        Passo.Livre("vale"),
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

    /** Confere as falas: cada conversa aponta para falas que existem. */
    internal fun conferir() {
        for (p in PASSOS) if (p is Passo.Conversa) {
            val cena = Historia.cena(p.cena)
            require(p.de in cena.falas.indices && p.ate in p.de..cena.falas.lastIndex) { "Falas fora da cena em ${p.id}" }
            p.desvio?.let { Historia.cena(it.cena) }
        }
    }
}
