package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.historia.Roteiro
import io.github.filipe00x.rpg.mundo.Regiao
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O que alguém diz no dia a dia, fora das cenas e das missões: cada conversa é uma lista de falas, e a cada
 * vez que o herói volta vem a seguinte. [depois] vale quando o chefe da área já caiu (vazio: continua [antes]).
 */
class Prosa(val antes: List<List<String>>, val depois: List<List<String>> = emptyList()) {
    /** As falas da conversa de número [vez]. */
    fun na(vez: Int, chefeVencido: Boolean): List<String> {
        val lista = if (chefeVencido && depois.isNotEmpty()) depois else antes
        return if (lista.isEmpty()) emptyList() else lista[vez.mod(lista.size)]
    }
}

/** O que há para fazer numa região, além do mapa: as missões, os bandos que rondam e a prosa do povo. */
class Contos(
    val regiao: Regiao,
    val missoes: List<Missao>,
    val bandos: List<Bando>,
    val prosas: Map<Personagem, Prosa>,
) {
    companion object {
        private val VAZIOS by lazy { Regiao.entries.associateWith { Contos(it, emptyList(), emptyList(), emptyMap()) } }

        /** Os contos da região [r] (o Vale do Trigo tem os dele em [Missoes], [Bandos] e [Falatorio]). */
        fun da(r: Regiao): Contos = when (r) {
            Regiao.BOSQUE_DOS_SUSSURROS -> ContosDoBosque.contos
            Regiao.ESTRADA_REAL -> ContosDaEstrada.contos
            Regiao.LAGOS_DE_NEVOA -> ContosDosLagos.contos
            else -> VAZIOS.getValue(r)
        }
    }
}

/**
 * Uma luta com o herói em ([c], [l]), em tiles, virado para ([dc], [dl]), e os [monstros] em leque na frente dele, do
 * outro lado da zona. Os de [dormindo] começam dormindo.
 */
internal fun emLeque(
    id: String, nome: String, regiao: Regiao, c: Float, l: Float, dc: Float, dl: Float, monstros: List<Especie>, dormindo: Set<Especie> = emptySet(),
    nivel: Int? = null, podeFugir: Boolean = true, semente: Int = 1, noMapa: String? = null,
): Encontro {
    val n = sqrt(dc * dc + dl * dl).coerceAtLeast(0.01f)
    val zc = c + dc / n * 2.6f
    val zl = l + dl / n * 1.9f
    val frente = atan2(dl, dc)
    val abre = when (monstros.size) {
        1, 2 -> 0.9f
        3 -> 0.95f
        else -> 0.8f
    }
    val postos = monstros.mapIndexed { i, e ->
        val a = frente + (i - (monstros.size - 1) / 2f) * abre
        // Os do meio do leque ficam um pouco atrás: eles não chegam todos juntos.
        val longe = if (i % 2 == 0) 3.1f else 2.5f
        Encontros.m(e, zc + cos(a) * longe, zl + sin(a) * longe * 0.68f, e in dormindo)
    }
    return Encontro(id, nome, regiao, c, l, zc, zl, postos, nivel, podeFugir, semente, noMapa)
}

/**
 * Escreve os contos de uma região. Os ids das missões e dos bandos ganham o [prefixo] na frente:
 *
 * ```
 * contos(Regiao.BOSQUE_DOS_SUSSURROS, "bosque") {
 *     missao("lobos", "Os lobos sem sombra", 36) {
 *         quem = HISA
 *         lugar = "a trilha dos lobos"
 *         luta(8.5f, 27.5f, 1f, 0f, LOBO, LOBO)
 *         pedido { HISA diz "..." }
 *         chegada { NARRADOR diz "..." }
 *         fim { HISA diz "..." }
 *     }
 * }
 * ```
 */
internal fun contos(regiao: Regiao, prefixo: String, escrever: EscritaDosContos.() -> Unit): Contos =
    EscritaDosContos(regiao, prefixo).apply(escrever).pronto()

internal class EscritaDosContos(private val regiao: Regiao, private val prefixo: String) {
    private val missoes = mutableListOf<Missao>()
    private val bandos = mutableListOf<Bando>()
    private val prosas = mutableMapOf<Personagem, Prosa>()

    /** Uma missão de nível [nivel]. Sem [EscritaDaMissao.quem], é um aviso do quadro. */
    fun missao(id: String, nome: String, nivel: Int, escrever: EscritaDaMissao.() -> Unit) {
        missoes += EscritaDaMissao(regiao, prefixo, id, nome, nivel, false, 100 + missoes.size * 7).apply(escrever).pronta()
    }

    /** A missão principal: o chefe da área, no teto da região. */
    fun principal(id: String, nome: String, escrever: EscritaDaMissao.() -> Unit) {
        missoes += EscritaDaMissao(regiao, prefixo, id, nome, regiao.teto, true, 100 + missoes.size * 7).apply(escrever).pronta()
    }

    /**
     * Um bando que ronda as [zonas] (vazio: qualquer área com monstros lá fora). Os monstros ficam juntos, na
     * ordem de [ARRUMACAO]; os de [dormindo] fingem que não estão ali.
     */
    fun bando(
        id: String, nome: String, monstros: List<Especie>, zonas: List<String> = emptyList(), aPartirDe: Int = 1, peso: Float = 1f,
        dormindo: Set<Especie> = emptySet(),
    ) {
        bandos += Bando(
            "$prefixo.$id", nome,
            monstros.mapIndexed { i, e -> ARRUMACAO[i % ARRUMACAO.size].let { (c, l) -> MonstroDoBando(e, c, l, e in dormindo) } },
            zonas, aPartirDe, peso,
        )
    }

    /** O dia a dia de [quem]. */
    fun prosa(quem: Personagem, escrever: EscritaDaProsa.() -> Unit) {
        val e = EscritaDaProsa().apply(escrever)
        prosas[quem] = Prosa(e.antes, e.depois)
    }

    fun pronto() = Contos(regiao, missoes, bandos, prosas)

    private companion object {
        val ARRUMACAO = listOf(0f to 0f, 1.4f to -0.7f, -1.3f to 0.6f, 0.5f to 1.3f, -0.7f to -1.2f)
    }
}

internal class EscritaDaProsa {
    val antes = mutableListOf<List<String>>()
    val depois = mutableListOf<List<String>>()

    /** Uma conversa de antes de o chefe da área cair (e de depois, se não houver outra). */
    fun antes(vararg falas: String) {
        antes += falas.toList()
    }

    /** Uma conversa de depois de o chefe da área cair. */
    fun depois(vararg falas: String) {
        depois += falas.toList()
    }
}

internal class EscritaDaMissao(
    private val regiao: Regiao,
    private val prefixo: String,
    private val id: String,
    private val nome: String,
    private val nivel: Int,
    private val principal: Boolean,
    private val semente: Int,
) {
    var descricao = ""

    /** Quem pede; sem ninguém, é um aviso do quadro. */
    var quem: Personagem? = null

    /** O lugar da luta, para "Vá até ...". */
    var lugar = ""

    /** O presente de quem pediu, na volta. */
    var ouro = 0
    var pocoes = 0

    /** O nível em que ela aparece; sem isto, uns níveis antes do nível dela. */
    var aPartirDe: Int? = null

    /** O lugar fechado em que a luta acontece; sem isto, o mapa de fora. */
    var noMapa: String? = null

    /** As missões que vêm antes desta (o id sem o prefixo). */
    fun depoisDe(vararg ids: String) {
        anteriores = ids.map { "$prefixo.$it" }
    }

    private var anteriores: List<String> = emptyList()
    private var pedido: List<Fala> = emptyList()
    private var lembrete: Fala? = null
    private val paradas = mutableListOf<Parada>()
    private var chegada: List<Fala> = emptyList()
    private var fim: List<Fala> = emptyList()
    private var encontro: Encontro? = null

    private fun falas(roteiro: Roteiro.() -> Unit): List<Fala> = Roteiro().apply(roteiro).falas.toList()

    fun pedido(roteiro: Roteiro.() -> Unit) {
        pedido = falas(roteiro)
    }

    fun lembrete(roteiro: Roteiro.() -> Unit) {
        lembrete = falas(roteiro).single()
    }

    /** Um lugar por onde a missão passa antes da luta: um rastro, uma pista, uma coisa para pegar. */
    fun parada(c: Int, l: Int, dica: String, noMapa: String? = null, roteiro: Roteiro.() -> Unit) {
        paradas += Parada(c, l, dica, falas(roteiro), noMapa)
    }

    fun chegada(roteiro: Roteiro.() -> Unit) {
        chegada = falas(roteiro)
    }

    fun fim(roteiro: Roteiro.() -> Unit) {
        fim = falas(roteiro)
    }

    /**
     * A luta: o herói começa em ([c], [l]), em tiles, virado para ([dc], [dl]), e os [monstros] ficam em leque
     * na frente dele, do outro lado da zona. Os de [dormindo] começam dormindo.
     */
    fun luta(c: Float, l: Float, dc: Float, dl: Float, vararg monstros: Especie, dormindo: Set<Especie> = emptySet(), podeFugir: Boolean = !principal) {
        encontro = emLeque("$prefixo.$id", nome, regiao, c, l, dc, dl, monstros.toList(), dormindo, nivel, podeFugir, semente, noMapa)
    }

    /**
     * Quem espera escondido até o herói chegar perto, pela ordem na luta; sem dizer quem, todos. Os outros monstros
     * ficam à vista no lugar da missão. Vem depois da [luta].
     */
    fun tocaia(vararg quais: Int) {
        val todos = encontro?.monstros?.indices ?: error("A tocaia da missão $id vem depois da luta")
        tocaia = if (quais.isEmpty()) todos.toSet() else quais.toSet()
    }

    private var tocaia: Set<Int> = emptySet()

    fun pronta() = Missao(
        "$prefixo.$id", nome, descricao, encontro ?: error("A missão $id não tem luta"), principal, quem, lugar, pedido, lembrete, chegada, fim,
        Presente(ouro, pocoes), anteriores, aPartirDe ?: antes(), paradas, tocaia,
    )

    /** Uns 15% da faixa da região antes do nível da missão, mas nunca antes do começo da região. */
    private fun antes(): Int = maxOf(regiao.niveis.first, nivel - (regiao.niveis.last - regiao.niveis.first) * 15 / 100)
}
