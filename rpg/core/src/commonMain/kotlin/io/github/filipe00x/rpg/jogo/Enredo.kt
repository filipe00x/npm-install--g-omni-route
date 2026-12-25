package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.historia.Chefe
import io.github.filipe00x.rpg.historia.Historia
import io.github.filipe00x.rpg.historia.Parte
import io.github.filipe00x.rpg.mundo.BosqueDosSussurros
import io.github.filipe00x.rpg.mundo.CasaDaTsumugi
import io.github.filipe00x.rpg.mundo.EstradaReal
import io.github.filipe00x.rpg.mundo.GrandeTemplo
import io.github.filipe00x.rpg.mundo.GuildaDeValcoroa
import io.github.filipe00x.rpg.mundo.LagosDeNevoa
import io.github.filipe00x.rpg.mundo.Mapas
import io.github.filipe00x.rpg.mundo.NinhoDaTecela
import io.github.filipe00x.rpg.mundo.Regiao
import io.github.filipe00x.rpg.mundo.TocaDasBrasas
import io.github.filipe00x.rpg.telas.Luz

/**
 * Um passo da história. O jogo guarda o [id] do passo em que o jogador está; ao voltar, ele recomeça
 * daquele passo. Cada passo terminado deixa o [marco] dele na partida: portões, moradores e falas olham
 * esses marcos para saber até onde a história já foi.
 */
sealed class Passo(val id: String) {
    val marco: String get() = "passo.$id"

    /**
     * As falas [de] a [ate] (inclusive) da [cena], com o herói no tile ([coluna], [linha]) do mapa e a
     * [luz] da hora. [desvio] diz o que acontece numa pergunta; [junta] é quem entra no grupo no fim.
     * [mapa] é o id do mapa em que a cena acontece, ou null no mapa de fora da região em que o herói está.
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
     * Uma luta da história: não dá para fugir, e quem cai tenta de novo (ou volta para a cidade, se a
     * história já passou por um lugar em que o herói andava livre). A vitória paga a [experiencia] da cena,
     * além da dos monstros. Com [chefe], a apresentação dele vem antes, e a luta paga como uma missão
     * principal.
     */
    class Luta(id: String, val encontro: Encontro, val experiencia: Int = 0, val chefe: Chefe? = null) : Passo(id)

    /** O baú do Piaro: a escolha da primeira classe. */
    class Classe(id: String) : Passo(id)

    /**
     * O jogo livre no mapa: as vilas, as missões e as estradas. Com [ate], o jogo livre dura até esse marco
     * entrar na partida (a vitória sobre o chefe da área). Com [objetivo], até o herói chegar lá a pé.
     */
    class Livre(id: String, val ate: String? = null, val objetivo: Objetivo? = null) : Passo(id) {
        /** O marco que acaba com este jogo livre; null: ele não acaba. */
        val fim: String? get() = ate ?: objetivo?.let { marco }
    }
}

/**
 * Numa pergunta, escolher a opção [opcao] toca a [cena] e volta para a mesma pergunta. É o "Recusar" da
 * bênção e o ouro do Mamrak.
 */
class Desvio(val opcao: Int, val cena: String)

/**
 * Aonde a história manda o herói ir: o tile ([coluna], [linha]) do [mapa]. A seta aponta para lá, passando
 * de um mapa para outro se for preciso. [nome] é o título do que fazer e [dica], a frase do que fazer agora.
 * Quando ele chega a menos de [raio] tiles, a história continua. Com [nivel], o jogo antes pergunta se ele
 * quer entrar: [aviso] conta o que ele vê dali, com o nível recomendado.
 */
class Objetivo(
    val mapa: String,
    val coluna: Int,
    val linha: Int,
    val nome: String,
    val dica: String,
    val raio: Float = 2.5f,
    val nivel: Int? = null,
    val aviso: String = "",
)

/**
 * A ordem da história: o prólogo até a manhã depois do ataque, o jogo livre no Vale do Trigo até a
 * vitória sobre o Fagulho (a missão principal do Vale) e, dali em diante, uma região de cada vez: a história
 * leva o herói até um lugar, a cena acontece, ele fica livre para as missões, e o chefe da área abre a
 * estrada para a próxima.
 */
object Enredo {
    /** Uma cena inteira (ou as falas [de] a [ate]), no tile ([c], [l]) do [mapa]. */
    private fun cena(
        id: String, cena: String, mapa: String, c: Int, l: Int, luz: Luz = Luz.DIA, de: Int = 0, ate: Int = -1,
        junta: Companheiro? = null, desvio: Desvio? = null,
    ) = Passo.Conversa(id, cena, de, if (ate < 0) Historia.cena(cena).falas.lastIndex else ate, luz, c, l, desvio, junta, mapa)

    /** O jogo livre até o herói chegar a um lugar. */
    private fun ir(
        id: String, mapa: String, c: Int, l: Int, nome: String, dica: String, raio: Float = 2.5f, nivel: Int? = null, aviso: String = "",
    ) = Passo.Livre(id, objetivo = Objetivo(mapa, c, l, nome, dica, raio, nivel, aviso))

    /** O jogo livre na região até o chefe dela cair. */
    private fun ateOChefe(id: String, r: Regiao) = Passo.Livre(id, ate = r.marcoDoChefe)

    private val PROLOGO: List<Passo> = listOf(
        Passo.Conversa("acorda", "prologo.acorda", 0, 6, Luz.DIA, 8, 6),
        Passo.Conversa("treino", "prologo.treino", 0, 2, Luz.DIA, 4, 23),
        Passo.Luta("treino.luta", Encontros.TREINO, experiencia = 60),
        Passo.Conversa("treino.depois", "prologo.treino", 3, 8, Luz.DIA, 4, 23),
        Passo.Classe("classe"),
        Passo.Conversa("classe.depois", "prologo.treino", 9, 9, Luz.DIA, 4, 23),
        Passo.Conversa("javali", "prologo.javali", 0, 0, Luz.DIA, 11, 10),
        Passo.Luta("javali.luta", Encontros.JAVALI, experiencia = 80),
        Passo.Conversa("javali.depois", "prologo.javali", 1, 3, Luz.DIA, 11, 10),
        Passo.Conversa("festa", "prologo.festa", 0, 5, Luz.ENTARDECER, 11, 6),
        Passo.Conversa("morro", "prologo.morro", 0, 8, Luz.ENTARDECER, 22, 4),
        Passo.Conversa("ataque", "prologo.ataque", 0, 3, Luz.CHAMAS, 21, 12),
        Passo.Luta("ataque.luta", Encontros.ATAQUE, experiencia = 110),
        Passo.Conversa("ataque.depois", "prologo.ataque", 4, 6, Luz.CHAMAS, 21, 12),
        Passo.Conversa("bencao", "prologo.bencao", 0, 7, Luz.FEIXE, 17, 21, desvio = Desvio(1, "prologo.recusa")),
        Passo.Conversa("manha", "prologo.manha", 0, 7, Luz.DIA, 11, 6),
        ateOChefe("vale", Regiao.VALE_DO_TRIGO),
        Passo.Conversa("toca", "prologo.toca", 0, 5, Luz.DIA, 15, 9, mapa = TocaDasBrasas.ID),
        Passo.Conversa("partida", "prologo.partida", 0, 9, Luz.DIA, 22, 12, junta = Companheiro.AKARI),
    )

    private val BOSQUE: List<Passo> = listOf(
        ir(
            "bosque", BosqueDosSussurros.ID, BosqueDosSussurros.CARVALHA.first, BosqueDosSussurros.CARVALHA.second,
            "As vozes do bosque", "Siga a estrada do leste até o Bosque dos Sussurros.", raio = 3f,
        ),
        cena("sussurros", "ato1.sussurros", BosqueDosSussurros.ID, BosqueDosSussurros.CARVALHA.first, BosqueDosSussurros.CARVALHA.second),
        ateOChefe("bosque.livre", Regiao.BOSQUE_DOS_SUSSURROS),
        cena("tecela", "ato1.tecela", NinhoDaTecela.ID, NinhoDaTecela.HEROI_NA_ARENA.first.toInt(), NinhoDaTecela.HEROI_NA_ARENA.second.toInt()),
        cena("fogueira.akari", "acampamento.akari", BosqueDosSussurros.ID, BosqueDosSussurros.FOGUEIRA.first, BosqueDosSussurros.FOGUEIRA.second, Luz.NOITE),
    )

    private val ESTRADA: List<Passo> = listOf(
        ir(
            "valcoroa", GuildaDeValcoroa.ID, GuildaDeValcoroa.SALAO.first, GuildaDeValcoroa.SALAO.second,
            "A Guilda de Valcoroa", "Siga a Estrada Real até Valcoroa e entre na Guilda dos Aventureiros.",
        ),
        cena("guilda", "ato1.guilda", GuildaDeValcoroa.ID, GuildaDeValcoroa.SALAO.first, GuildaDeValcoroa.SALAO.second, ate = 2),
        Passo.Luta("duelo", LutasDaHistoria.DUELO, experiencia = LutasDaHistoria.NIVEL_DO_DUELO.let { Progressao.experienciaDaMissao(it, it) }),
        cena(
            "guilda.depois", "ato1.guilda", EstradaReal.ID, EstradaReal.PATIO.first.toInt(), EstradaReal.PATIO.second.toInt(), de = 3,
            junta = Companheiro.KAZAN,
        ),
        ir("praca", EstradaReal.ID, EstradaReal.PRACA.first, EstradaReal.PRACA.second, "O Cavaleiro da Aurora", "Tem muita gente gritando na praça da fonte. Vá ver quem é."),
        cena("leonel", "ato1.leonel", EstradaReal.ID, EstradaReal.PRACA.first, EstradaReal.PRACA.second),
        ir("mercado", EstradaReal.ID, EstradaReal.MERCADO.first, EstradaReal.MERCADO.second, "O mercado de Valcoroa", "Passe no mercado antes de pegar a estrada. É entre a Guilda e o portão."),
        cena("bolsa", "ato1.bolsa", EstradaReal.ID, EstradaReal.MERCADO.first, EstradaReal.MERCADO.second),
        ateOChefe("estrada.livre", Regiao.ESTRADA_REAL),
        ir("chamas", EstradaReal.ID, EstradaReal.PRACA.first, EstradaReal.PRACA.second, "Valcoroa em chamas", "Tem fumaça em cima da capital. Corra até a praça da fonte!"),
        cena("rei", "ato1.rei", EstradaReal.ID, EstradaReal.PRACA.first, EstradaReal.PRACA.second, Luz.CHAMAS),
        ir(
            "biblioteca", GrandeTemplo.ID, GrandeTemplo.BIBLIOTECA.first, GrandeTemplo.BIBLIOTECA.second,
            "A biblioteca do templo", "O Frei Lourenço achou algo sobre os selos. Vá à biblioteca do Grande Templo.",
        ),
        cena("selos", "ato1.selos", GrandeTemplo.ID, GrandeTemplo.BIBLIOTECA.first, GrandeTemplo.BIBLIOTECA.second),
        cena("carta.primeira", "cartas.primeira", EstradaReal.ID, EstradaReal.JARDIM.first, EstradaReal.JARDIM.second, Luz.ENTARDECER),
    )

    private val LAGOS: List<Passo> = listOf(
        ir(
            "brumal", LagosDeNevoa.ID, LagosDeNevoa.PANELA.first, LagosDeNevoa.PANELA.second,
            "A Panela Feliz", "Siga as lanternas até Brumal, a cidade em cima do lago. Tem cheiro de sopa.",
        ),
        cena("panela", "ato1.panela", LagosDeNevoa.ID, LagosDeNevoa.PANELA.first, LagosDeNevoa.PANELA.second, junta = Companheiro.BERTA),
        ir(
            "tear", CasaDaTsumugi.ID, CasaDaTsumugi.TAPETE.first, CasaDaTsumugi.TAPETE.second,
            "A Tapeçaria das Eras", "A Tsumugi quer ver você. A casa dela é a do deque do norte, em Brumal.",
        ),
        cena("tapecaria", "ato1.tapecaria", CasaDaTsumugi.ID, CasaDaTsumugi.TAPETE.first, CasaDaTsumugi.TAPETE.second),
        ateOChefe("lagos.livre", Regiao.LAGOS_DE_NEVOA),
        cena("fogueira.berta", "acampamento.berta", LagosDeNevoa.ID, LagosDeNevoa.PANELA.first, LagosDeNevoa.PANELA.second, Luz.NOITE),
        cena("fogueira.kazan", "acampamento.kazan", LagosDeNevoa.ID, LagosDeNevoa.CAIS.first, LagosDeNevoa.CAIS.second, Luz.NOITE),
    )

    /** O último passo: o jogo livre de quem já viu tudo o que existe da história. */
    private const val FIM = "fim"

    val PASSOS: List<Passo> = PROLOGO + BOSQUE + ESTRADA + LAGOS + Passo.Livre(FIM)

    private val porId = PASSOS.associateBy { it.id }

    val PRIMEIRO: String get() = PASSOS.first().id

    fun existe(id: String) = id in porId

    fun passo(id: String): Passo = porId[id] ?: PASSOS.first()

    /** O passo que vem depois de [id] (o último, o jogo livre, não tem depois: fica nele). */
    fun depois(id: String): Passo {
        val i = PASSOS.indexOfFirst { it.id == id }
        return PASSOS.getOrNull(i + 1) ?: PASSOS.last()
    }

    /** O capítulo que a conversa [c] abre: a primeira da história numa parte que tem frase de abertura. */
    fun capituloQueAbre(c: Passo.Conversa): Parte? {
        val parte = Historia.cena(c.cena).parte
        if (parte.abertura == null) return null
        return parte.takeIf { PASSOS.first { it is Passo.Conversa && Historia.cena(it.cena).parte == parte } === c }
    }

    /** Se a história já chegou ao jogo livre. */
    fun livre(id: String) = passo(id) is Passo.Livre

    /** Aonde a história manda ir no passo [id], se ele for o jogo livre com um lugar para chegar. */
    fun objetivo(id: String): Objetivo? = (passo(id) as? Passo.Livre)?.objetivo

    /** Se o passo [id] é o jogo livre que espera o chefe da região [r]: a missão principal dela está valendo. */
    fun esperaOChefe(id: String, r: Regiao): Boolean = (passo(id) as? Passo.Livre)?.ate == r.marcoDoChefe

    /** Se o jogo livre do passo [id] já acabou: o marco que ele esperava está nos [marcos]. */
    fun continua(id: String, marcos: Set<String>): Boolean = (passo(id) as? Passo.Livre)?.fim?.let { it in marcos } ?: false

    /**
     * O último jogo livre com um lugar para chegar antes do passo [id]: é para lá que volta quem cai numa luta
     * da história e prefere se preparar melhor. Null no prólogo.
     */
    fun retorno(id: String): Passo.Livre? {
        val i = PASSOS.indexOfFirst { it.id == id }
        for (k in i - 1 downTo 0) {
            val p = PASSOS[k]
            if (p is Passo.Livre) return p.takeIf { it.objetivo != null }
        }
        return null
    }

    /**
     * O passo de uma partida salva numa versão antiga do jogo. Lá, a partida vinha logo depois da bênção: quem
     * parou nela, sem ter vencido o chefe do Vale, volta para a manhã seguinte. E a história acabava na
     * estrada ("estrada"): quem chegou lá segue para o Bosque. Quem viu tudo o que existia ("fim") segue quando a
     * história ganha passos novos: do primeiro que ele ainda não viveu.
     */
    fun ajustar(id: String, marcos: Set<String>): String = when {
        id == "partida" && Regiao.VALE_DO_TRIGO.marcoDoChefe !in marcos -> "manha"
        id == "estrada" -> "bosque"
        id == FIM -> PASSOS.lastOrNull { it.marco in marcos && it.id != FIM }?.let { depois(it.id).id } ?: FIM
        existe(id) -> id
        else -> PRIMEIRO
    }

    /** Confere as falas: cada conversa aponta para falas que existem, e cada lugar, para um mapa que existe. */
    internal fun conferir() {
        for (p in PASSOS) when (p) {
            is Passo.Conversa -> {
                val cena = Historia.cena(p.cena)
                require(p.de in cena.falas.indices && p.ate in p.de..cena.falas.lastIndex) { "Falas fora da cena em ${p.id}" }
                p.desvio?.let { Historia.cena(it.cena) }
                p.mapa?.let { require(Mapas.existe(it)) { "${p.id}: sem o mapa $it" } }
            }
            is Passo.Livre -> p.objetivo?.let { require(Mapas.existe(it.mapa)) { "${p.id}: sem o mapa ${it.mapa}" } }
            else -> Unit
        }
        require(porId.size == PASSOS.size) { "Passos com o mesmo id" }
    }
}
