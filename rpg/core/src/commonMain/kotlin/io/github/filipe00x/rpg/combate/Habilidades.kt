package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TipoDeArma

/** Os dois espaços das habilidades de luta, um para cada botão. A ult não entra aqui: ela tem o botão dela. */
enum class EspacoDeHabilidade(val nome: String) {
    /** Golpes do dia a dia, com recarga curta (4 a 6 s). */
    SIMPLES("Simples"),

    /** Mais fortes, com recarga maior (8 a 18 s): controle, defesa, movimento ou dano grande. */
    FORTE("Forte"),
}

/** O que as habilidades têm em comum: um nome e o que ela faz. */
sealed class Habilidade(val nome: String, val descricao: String)

/**
 * Uma habilidade que sai de um dos dois botões da luta. As porcentagens comparam com um ataque normal, e [recarga]
 * está em segundos. [proficiencia] é o nível de proficiência com o tipo de arma que a libera.
 */
sealed class HabilidadeDeLuta(
    nome: String,
    descricao: String,
    val espaco: EspacoDeHabilidade,
    val proficiencia: Int,
    val recarga: Int,
    /** Habilidade de movimento: chega perto ou foge. */
    val movimento: Boolean,
) : Habilidade(nome, descricao) {
    /** O que o herói faz com o corpo e o que acontece em cada golpe dela. */
    internal abstract val coreografia: Coreografia
}

/** Uma habilidade da classe: serve com qualquer arma do tipo. Toda classe tem uma de movimento, entre as fortes. */
class HabilidadeDaClasse(
    nome: String,
    descricao: String,
    espaco: EspacoDeHabilidade,
    proficiencia: Int,
    recarga: Int,
    movimento: Boolean = false,
) : HabilidadeDeLuta(nome, descricao, espaco, proficiencia, recarga, movimento) {
    internal override val coreografia: Coreografia by lazy { EfeitosDasClasses.de(this) }
}

/** Uma habilidade que é só da [arma]: trocar de arma troca a habilidade. Ela vale desde o primeiro dia. */
class HabilidadeDaArma internal constructor(
    nome: String,
    descricao: String,
    espaco: EspacoDeHabilidade,
    recarga: Int,
    movimento: Boolean,
    val arma: Arma,
    internal override val coreografia: Coreografia,
) : HabilidadeDeLuta(nome, descricao, espaco, proficiencia = 1, recarga, movimento)

/** As duas habilidades de uma arma: a rápida e a forte. */
class HabilidadesDaArma internal constructor(val simples: HabilidadeDaArma, val forte: HabilidadeDaArma)

/**
 * A ult de uma arma. Não tem recarga: gasta a [Energia] inteira. Ela tem uma [forma] no chão, com tamanho, uma
 * [mira] (o alvo, a frente ou o herói) e um [elemento] (veja Ults.kt).
 */
class Ult(
    nome: String,
    descricao: String,
    val forma: FormaDaUlt = FormaDaUlt.Reforco,
    val mira: Mira = Mira.HEROI,
    val elemento: Elemento = Elemento.FISICO,
) : Habilidade(nome, descricao)

/**
 * A barra de energia da ult. Ela enche quando o herói acerta, desvia e apanha. Cheia, o botão
 * da ult acende, e usar a ult gasta a barra toda. O que sobrar de uma luta fica para a próxima,
 * então dá para guardar a ult para um chefe. A conta dá uma ult por luta comum e 2 ou 3 por chefe.
 */
object Energia {
    const val MAXIMA = 100

    /** A barra também enche sozinha, um pouco por segundo de luta. */
    const val POR_SEGUNDO = 1

    /** Cada ataque normal que acerta. */
    const val POR_GOLPE = 1

    /** Cada monstro que uma habilidade acerta, até [ALVOS_DA_HABILIDADE] por uso. */
    const val POR_HABILIDADE = 4
    const val ALVOS_DA_HABILIDADE = 3

    /**
     * Cada golpe marcado de que a esquiva tira o herói, uma vez por golpe (a perfeita dá
     * [Esquiva.ENERGIA_PERFEITA]).
     */
    const val POR_DESVIO = 3

    /** Ganha 1 de energia a cada tantos % da vida máxima que perde. */
    const val VIDA_POR_PONTO = 1

    /**
     * Quanto a barra ganha com o que aconteceu em tantos [segundos] de luta, sem passar do máximo. [habilidades]
     * conta os monstros acertados pelas habilidades.
     */
    fun ganho(segundos: Int, golpes: Int, habilidades: Int, desvios: Int, vidaPerdidaPorCento: Int): Int =
        segundos * POR_SEGUNDO + golpes * POR_GOLPE + habilidades * POR_HABILIDADE + desvios * POR_DESVIO +
            vidaPerdidaPorCento / VIDA_POR_PONTO
}

/**
 * O que o herói leva para a luta: uma simples e uma forte. Sem escolha (null), vale a da própria arma, que muda com
 * ela; no lugar dela pode ir uma da classe, entre as que a proficiência já liberou. A ult vem da arma e a habilidade
 * ativa, da peça de peito.
 */
class Montagem(val simples: HabilidadeDaClasse? = null, val forte: HabilidadeDaClasse? = null) {
    init {
        require(simples == null || simples.espaco == EspacoDeHabilidade.SIMPLES) { "${simples?.nome} não é simples" }
        require(forte == null || forte.espaco == EspacoDeHabilidade.FORTE) { "${forte?.nome} não é forte" }
    }

    /** Se as duas já estão liberadas para quem tem essa proficiência. */
    fun valeCom(proficiencia: Int) = (simples?.proficiencia ?: 0) <= proficiencia && (forte?.proficiencia ?: 0) <= proficiencia

    /** A habilidade de cada botão com a [arma] na mão. */
    fun simplesCom(arma: Arma): HabilidadeDeLuta = simples ?: Habilidades.daArma(arma).simples
    fun forteCom(arma: Arma): HabilidadeDeLuta = forte ?: Habilidades.daArma(arma).forte

    companion object {
        /** As duas da arma, seja qual for. */
        val DA_ARMA = Montagem()
    }
}

/**
 * As habilidades de cada arma e de cada classe, e a ult de cada arma. As 70 armas (e o forcado) têm cada uma as
 * suas duas habilidades e a sua ult: trocar de arma troca as três. Cada classe tem ainda 3 simples e 3 fortes, que
 * podem ir no lugar das da arma; a proficiência as libera nesta ordem: simples no 1, forte no 2, simples no 4,
 * forte no 6, simples no 8 e forte no 10.
 */
object Habilidades {
    /** Os níveis de proficiência que liberam as habilidades da classe, na ordem. */
    val PROFICIENCIAS = listOf(1, 2, 4, 6, 8, 10)

    /** As 6 habilidades da classe, na ordem em que a proficiência as libera. */
    fun daClasse(t: TipoDeArma): List<HabilidadeDaClasse> = CLASSES.getValue(t)

    fun simples(t: TipoDeArma) = daClasse(t).filter { it.espaco == EspacoDeHabilidade.SIMPLES }

    fun fortes(t: TipoDeArma) = daClasse(t).filter { it.espaco == EspacoDeHabilidade.FORTE }

    /** As que já estão liberadas com essa proficiência. */
    fun liberadas(t: TipoDeArma, proficiencia: Int) = daClasse(t).filter { it.proficiencia <= proficiencia }

    /** As duas habilidades da arma. */
    fun daArma(a: Arma): HabilidadesDaArma = HabilidadesDasArmas.de(a)

    /** A ult da arma. */
    fun ultDa(a: Arma): Ult = ULTS.getValue(a)

    /** A arma que representa o [tipo] quando ninguém diz qual é: a mais simples dele. */
    fun armaBasica(tipo: TipoDeArma): Arma = Arma.entries.first { it.tipo == tipo && it != Arma.FORCADO }

    // ---- As classes -------------------------------------------------------------------------

    private val CLASSES: Map<TipoDeArma, List<HabilidadeDaClasse>> by lazy {
        TipoDeArma.entries.associateWith { t ->
            val (s1, f2, s4, f6, s8, f10) = classe(t)
            listOf(
                s1.para(EspacoDeHabilidade.SIMPLES, 1), f2.para(EspacoDeHabilidade.FORTE, 2),
                s4.para(EspacoDeHabilidade.SIMPLES, 4), f6.para(EspacoDeHabilidade.FORTE, 6),
                s8.para(EspacoDeHabilidade.SIMPLES, 8), f10.para(EspacoDeHabilidade.FORTE, 10),
            )
        }
    }

    /** Uma habilidade ainda sem espaço nem proficiência: a ordem em [classe] decide os dois. */
    private class Rascunho(val nome: String, val recarga: Int, val descricao: String, val movimento: Boolean) {
        fun para(espaco: EspacoDeHabilidade, proficiencia: Int) =
            HabilidadeDaClasse(nome, descricao, espaco, proficiencia, recarga, movimento)
    }

    private class Seis(
        val s1: Rascunho, val f2: Rascunho, val s4: Rascunho, val f6: Rascunho, val s8: Rascunho, val f10: Rascunho,
    ) {
        operator fun component1() = s1
        operator fun component2() = f2
        operator fun component3() = s4
        operator fun component4() = f6
        operator fun component5() = s8
        operator fun component6() = f10
    }

    private fun h(nome: String, recarga: Int, descricao: String) = Rascunho(nome, recarga, descricao, movimento = false)

    /** Uma habilidade de movimento. */
    private fun m(nome: String, recarga: Int, descricao: String) = Rascunho(nome, recarga, descricao, movimento = true)

    /** Na ordem: simples (1), forte (2), simples (4), forte (6), simples (8) e forte (10). */
    private fun classe(t: TipoDeArma): Seis = when (t) {
        TipoDeArma.ESPADA -> Seis(
            h("Corte Duplo", 4, "2 golpes rápidos de 70%."),
            m("Investida", 8, "Avança até o alvo sem levar dano no caminho e causa 120% com sangramento."),
            h("Talho", 5, "110% e sangramento por 4 s."),
            h("Guarda Alta", 12, "Por 2 s, bloqueia os golpes de frente e revida cada um com 100%."),
            h("Corte Giratório", 6, "80% em todos os inimigos em volta."),
            h("Golpe Preciso", 12, "250%, sempre crítico."),
        )
        TipoDeArma.LANCA -> Seis(
            h("Estocada", 4, "140% em linha reta, ignorando toda a defesa."),
            m("Salto", 12, "Pula até um ponto do campo sem poder ser atingido no ar e cai com 200% em volta."),
            h("Perfurar Fileira", 6, "100% em todos os inimigos numa linha longa."),
            h("Muralha de Lanças", 14, "Por 3 s, revida com 80% cada golpe de perto e não pode ser empurrado."),
            h("Quebra-Guarda", 6, "100% e reduz a defesa do alvo em 30% por 6 s."),
            h("Varredura", 10, "150% em todos em volta, e os inimigos são jogados para longe."),
        )
        TipoDeArma.MACHADO -> Seis(
            h("Golpe Brutal", 5, "Um golpe pesado de 160%."),
            m("Racha-Crânio", 12, "Salta até o alvo, causa 180% e atordoa por 1,5 s."),
            h("Sede de Sangue", 6, "120%, e recupera em vida a metade do dano causado."),
            h("Rodopio", 10, "Gira por 2 s, com 60% por giro em volta, e dá para andar enquanto gira."),
            h("Corte Baixo", 4, "110% e lentidão por 3 s."),
            h("Grito de Guerra", 18, "+30% de ataque e de velocidade de ataque por 8 s."),
        )
        TipoDeArma.MARTELO -> Seis(
            h("Golpe de Escudo", 6, "100% e atordoa por 1 s."),
            m("Carga de Escudo", 10, "Corre até o alvo, empurra e atordoa por 1 s."),
            h("Martelada", 5, "150%, e o alvo causa 20% menos dano por 5 s."),
            h("Fortaleza", 14, "Recebe 50% menos dano por 4 s."),
            h("Eco do Escudo", 5, "Bate no escudo: 70% em volta e lentidão por 2 s."),
            h("Terremoto", 14, "150% em toda a volta e atordoa por 1,5 s."),
        )
        TipoDeArma.ARCO -> Seis(
            h("Tiro Certeiro", 4, "150%, nunca erra."),
            m("Salto para Trás", 8, "Pula para longe do alvo e atira uma flecha de 120%."),
            h("Flecha Envenenada", 5, "100% e veneno por 6 s."),
            h("Chuva de Flechas", 10, "Uma área que causa 70% por segundo durante 3 s."),
            h("Tiro Triplo", 5, "3 flechas de 70% em leque."),
            h("Tiro Mirado", 14, "Mira parado por 1 s e atira uma flecha de 300%, sempre crítica."),
        )
        TipoDeArma.BESTA -> Seis(
            h("Marca do Caçador", 6, "80%, e o alvo recebe 25% a mais de dano por 8 s."),
            h("Armadilha de Ferro", 10, "Deixa uma armadilha no chão: o primeiro inimigo que pisar nela fica preso por 2 s e sofre 80%."),
            h("Virote Explosivo", 6, "120% no alvo e 60% em volta."),
            m("Rolamento com Rede", 12, "Rola para trás e joga uma rede que prende o alvo por 2 s."),
            h("Tiro na Fraqueza", 6, "150%, ou 250% num alvo marcado."),
            h("Campo Minado", 14, "Espalha 3 armadilhas explosivas em volta. Cada uma causa 120% em área quando pisam nela."),
        )
        TipoDeArma.ADAGAS -> Seis(
            h("Golpe Furtivo", 5, "150%, ou 250% num alvo que ainda não atacou."),
            m("Passo Sombrio", 8, "Some e reaparece atrás do alvo, e o próximo golpe causa 50% a mais."),
            h("Lâmina Venenosa", 5, "90% e veneno forte por 6 s."),
            h("Sombra", 16, "Fica invisível por 3 s, os monstros perdem o alvo, e o próximo golpe é crítico."),
            h("Leque de Facas", 4, "Arremessa 5 facas em leque, com 50% cada."),
            h("Executar", 14, "150%, e derruba na hora um inimigo comum com menos de 20% da vida. Em chefes, causa 300%."),
        )
        TipoDeArma.CAJADO -> Seis(
            h("Bola de Fogo", 4, "150% de fogo e queimadura."),
            m("Teleporte", 10, "Some e aparece num ponto próximo, deixando uma explosão de gelo de 80% onde estava."),
            h("Lança de Gelo", 5, "130% de gelo em linha e lentidão."),
            h("Muralha de Fogo", 12, "Uma parede de fogo por 4 s: quem passa por ela sofre 60% por segundo e queima."),
            h("Corrente Elétrica", 5, "90% de raio, que salta por até 4 inimigos."),
            h("Nevasca", 16, "60% de gelo por segundo numa área grande, durante 4 s, com chance de congelar."),
        )
        TipoDeArma.CETRO -> Seis(
            h("Luz Sagrada", 4, "140% de Luz."),
            h("Cura", 12, "Recupera 35% da vida e tira os efeitos negativos."),
            h("Prece", 5, "Recupera 10% da vida, e o herói recebe 10% menos dano por 4 s."),
            m("Passo de Luz", 10, "Um salto curto que deixa o herói protegido de dano por 1 s."),
            h("Lança de Luz", 5, "120% de Luz em linha."),
            h("Julgamento", 14, "220% de Luz em área, e atordoa demônios por 1,5 s."),
        )
        TipoDeArma.GRIMORIO -> Seis(
            h("Toque Sombrio", 4, "120% de Trevas, que drena vida."),
            h("Praga", 14, "Uma nuvem que causa 50% de Trevas por segundo numa área, durante 6 s."),
            h("Maldição da Fraqueza", 6, "60% de Trevas, e o alvo causa 30% menos dano por 8 s."),
            m("Forma de Névoa", 12, "Vira névoa por 1,5 s, anda mais rápido e não pode ser atingido."),
            h("Seta Sombria", 5, "3 setas de Trevas de 60% que procuram os inimigos mais perto."),
            h("Medo", 16, "Os inimigos em volta fogem por 2 s e recebem 20% a mais de dano nesse tempo."),
        )
    }

    // ---- As ults das armas ------------------------------------------------------------------

    private val ULTS: Map<Arma, Ult> by lazy { Arma.entries.associateWith { ult(it) } }

    private fun u(nome: String, descricao: String, forma: FormaDaUlt, mira: Mira, elemento: Elemento = Elemento.FISICO) =
        Ult(nome, descricao, forma, mira, elemento)

    private val REFORCO = FormaDaUlt.Reforco
    private fun heroi(raio: Float) = FormaDaUlt.NoHeroi(raio)
    private fun ponto(raio: Float, ate: Float = 100f) = FormaDaUlt.NoPonto(raio, ate)
    private fun cone(abertura: Float, raio: Float) = FormaDaUlt.Cone(abertura, raio)
    private fun linha(comprimento: Float, largura: Float) = FormaDaUlt.Linha(comprimento, largura)
    private fun alvo(ate: Float) = FormaDaUlt.Alvo(ate)

    /** As de perto: 24 px, saltando até o alvo se ele estiver a até 60 px. */
    private val PERTO = FormaDaUlt.Alvo(24f, salta = 60f)
    private val A = Mira.ALVO
    private val F = Mira.FRENTE
    private val H = Mira.HEROI

    @Suppress("LongMethod")
    private fun ult(a: Arma): Ult = when (a) {
        // A arma do camponês, antes do treino com o Piaro.
        Arma.FORCADO -> u("Revirar o Feno", "Gira o forcado e joga longe os inimigos em volta, com 150%.", heroi(40f), H)

        // Espadachim
        Arma.ESPADA_DA_VANGUARDA -> u("Riposta", "Por 4 s, não leva dano de golpes de perto e revida cada um com 150%.", REFORCO, H)
        Arma.ESPADA_LONGA -> u("Corte do Horizonte", "Um corte enorme em meia-lua na frente, com 300% em todos os inimigos que pegar.", cone(180f, 56f), A)
        Arma.SABRE_CRESCENTE -> u("Lua Cheia", "Solta 3 ondas de luar em leque, com 180% cada, que atravessam os inimigos.", cone(40f, 110f), A, Elemento.LUA)
        Arma.FLAMBERGA_SOLAR -> u("Coluna Solar", "Crava a espada no chão: uma coluna de Luz causa 350% em volta e queima demônios por 5 s.", heroi(44f), H, Elemento.LUZ)
        Arma.PRESA_DE_DRAGAO -> u("Mordida do Dragão", "Salta no alvo: 2 cortes cruzados de 200% e sangramento forte por 8 s.", PERTO, A, Elemento.SANGUE)
        Arma.RAPIEIRA_DO_CORSARIO -> u("Dança das Lâminas", "Salta entre até 6 inimigos em volta, com 80% em cada, e não pode ser atingido enquanto isso.", heroi(56f), H)
        Arma.LAMINA_DE_OBSIDIANA -> u("Corte Vulcânico", "Um corte de lava em volta: 280% e queimadura forte por 6 s.", heroi(40f), H, Elemento.FOGO)

        // Lanceiro
        Arma.LANCA_DE_JAVALI -> u("Carga do Javali", "Corre em linha reta atravessando os inimigos, com 250%, e empurra todos.", FormaDaUlt.Investida(110f, 16f), A)
        Arma.LANCA_DE_GUERRA -> u("Lança Celeste", "Uma lança de luz voa reta pela zona, com 400% no primeiro inimigo e 200% nos outros.", linha(150f, 10f), A)
        Arma.GLAIVE_LUNAR -> u("Roda da Lua", "Gira a glaive por 3 s, com 90% por giro em volta, puxando os inimigos para perto.", heroi(32f), H, Elemento.LUA)
        Arma.LANCA_DOS_RAIOS -> u("Lança do Trovão", "Arremessa a lança, que cai como um raio: 300% em área e atordoa por 2 s.", ponto(34f), A, Elemento.RAIO)
        Arma.LANCA_DRAGAO -> u("Mergulho do Dragão", "Salta bem alto e cai com a lança: 350% numa área e queimadura.", ponto(36f, 90f), A, Elemento.FOGO)
        Arma.TRIDENTE_DAS_MARES -> u("Maremoto", "Uma onda larga avança na frente: 250%, empurra e causa lentidão por 4 s.", linha(100f, 16f), A, Elemento.AGUA)
        Arma.ALABARDA -> u("Ceifa Tripla", "3 golpes largos em volta, com 150% cada. O último derruba e atordoa por 1,5 s.", heroi(34f), H)

        // Guerreiro
        Arma.MACHADO_BARBADO -> u("Golpe do Lenhador", "Salta no alvo com um golpe de cima para baixo de 400%, que atordoa por 2 s.", PERTO, A)
        Arma.MACHADO_DE_BATALHA -> u("Fúria Imortal", "Por 6 s, ataca 2 vezes mais rápido e não cai abaixo de 1 de vida.", REFORCO, H, Elemento.SANGUE)
        Arma.MACHADO_DAS_DUAS_LUAS -> u("Duas Luas", "Arremessa o machado, que vai e volta, com 200% na ida e na volta.", linha(90f, 12f), A, Elemento.LUA)
        Arma.MACHADO_DO_SOL -> u("Fúria do Sol", "Por 8 s, cada golpe solta 50% de Luz em volta do alvo e recupera 2% da vida.", REFORCO, H, Elemento.LUZ)
        Arma.MACHADO_SERRILHADO -> u("Retalhar", "Salta no alvo: 5 golpes rápidos de 80%, com sangramento forte.", PERTO, A, Elemento.SANGUE)
        Arma.MACHADO_DE_OBSIDIANA -> u("Fenda de Magma", "Bate no chão e abre 3 fendas de lava em leque: 250% e queimadura em quem estiver nelas.", cone(40f, 80f), A, Elemento.FOGO)
        Arma.MACHADO_DO_BOSQUE -> u("Ira do Bosque", "Raízes saem do chão em volta: 200%, prendem por 2 s e devolvem 30% do dano em vida.", heroi(40f), H, Elemento.NATUREZA)

        // Guardião
        Arma.MACA_E_BROQUEL -> u("Tempestade de Maça", "6 golpes de 70% em quem estiver na frente, bloqueando tudo de frente enquanto isso.", cone(90f, 30f), A)
        Arma.MARTELO_E_ESCUDO_PIPA -> u("Bastião", "Por 4 s, não recebe dano e, no fim, devolve metade do dano bloqueado aos inimigos em volta.", REFORCO, H)
        Arma.MARTELO_E_PAVES_LUNAR -> u("Muralha de Prata", "Por 5 s, um escudo de luar absorve dano igual a 50% da vida máxima e devolve os projéteis.", REFORCO, H, Elemento.LUA)
        Arma.MALHO_E_ESCUDO_DO_SOL -> u("Sol Invicto", "Por 6 s, bloqueia tudo de frente, cada bloqueio solta 120% de Luz em volta, e o herói recupera 3% da vida por segundo.", REFORCO, H, Elemento.LUZ)
        Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> u("Espelho de Escamas", "Por 6 s, devolve todo o dano recebido a quem atacou.", REFORCO, H, Elemento.AGUA)
        Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> u("Queda Vulcânica", "Salta na direção do alvo e bate no chão: 300% em área, atordoa por 2 s e deixa o chão em brasa por 4 s.", ponto(40f, 40f), A, Elemento.FOGO)
        Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> u("Casca de Carvalho", "Um escudo de 40% da vida máxima por 8 s, e quem acertar o herói fica preso por 1 s.", REFORCO, H, Elemento.NATUREZA)

        // Arqueiro
        Arma.ARCO_DE_CACA -> u("Abate", "3 flechas pesadas no alvo, com 200% cada, uma a cada 0,3 s.", alvo(120f), A)
        Arma.ARCO_RECURVO -> u("Tiro Distante", "Uma flecha reta que para no primeiro inimigo e causa mais dano quanto mais longe vai, até 500%.", linha(150f, 8f), A)
        Arma.ARCO_CRESCENTE -> u("Leque de Luar", "5 flechas de luar em leque, com 150% cada, que atravessam os inimigos.", cone(50f, 110f), A, Elemento.LUA)
        Arma.ARCO_DOS_RAIOS -> u("Flecha Trovejante", "Uma flecha que vira raio e salta por até 8 inimigos da zona, com 200% em cada.", alvo(110f), A, Elemento.RAIO)
        Arma.ARCO_DE_OSSO_DE_DRAGAO -> u("Mira do Dragão", "Por 6 s, todos os tiros são críticos e causam 30% a mais.", REFORCO, H, Elemento.FOGO)
        Arma.ARCO_ELFICO -> u("Flecha Estelar", "Mira por 1 s e atira uma flecha que atravessa a zona, com 350% em todos na linha.", linha(150f, 12f), A)
        Arma.ARCO_DE_CHIFRE -> u("Estouro da Manada", "Uma flecha que explode em ondas: 250% em área, jogando os inimigos para longe.", ponto(40f), A)

        // Caçador
        Arma.BESTA_LEVE -> u("Tiro Relâmpago", "3 virotes seguidos no alvo e em 2 inimigos perto dele, com 180% cada, e recua um passo.", alvo(110f), A)
        Arma.BESTA_DE_CACA -> u("Caçada Final", "Marca o alvo e atira 5 virotes de 90% nele, em 2 s.", alvo(120f), A)
        Arma.BESTA_DE_REPETICAO -> u("Saraivada", "Por 4 s, atira sem parar na frente: 3 virotes de 60% por segundo, andando devagar.", cone(30f, 100f), A)
        Arma.BESTA_PESADA_DO_SOL -> u("Sol a Pino", "Um virote explode no alto e cai como Luz numa área: 300%, e os inimigos ficam cegos por 2 s.", ponto(44f), A, Elemento.LUZ)
        Arma.BESTA_MANDIBULA -> u("Bocarra", "Lança uma armadilha gigante que morde o primeiro inimigo: prende por 4 s e causa 400%.", linha(110f, 10f), A)
        Arma.BESTA_DE_MAO_DO_CORSARIO -> u("Barril Explosivo", "Rola um barril até o alvo, que explode com 350% em área e derruba os inimigos.", ponto(40f, 80f), A, Elemento.FOGO)
        Arma.BESTA_ARPAO -> u("Grande Pescaria", "O arpão puxa todos os inimigos de uma linha até o herói, com 200% e atordoamento de 1 s.", linha(120f, 12f), A, Elemento.AGUA)

        // Assassino
        Arma.PUNHAL_E_FACAS -> u("Tempestade de Facas", "Arremessa 12 facas em volta, com 60% cada, e some por 1 s.", heroi(50f), H)
        Arma.ADAGAS_GEMEAS -> u("Mil Cortes", "Some e acerta 8 golpes de 40% em inimigos sorteados em volta, sem poder ser atingido.", heroi(56f), H)
        Arma.KRIS_LUNARES -> u("Picada Lunar", "Salta no alvo: 4 golpes de 80% e um veneno de 300% em 6 s, que passa para quem estiver perto.", PERTO, A, Elemento.VENENO)
        Arma.ADAGAS_DO_SOL -> u("Lâminas da Aurora", "Salta no alvo: 5 golpes de Luz de 90%. Em demônios, cada golpe atordoa por 0,3 s.", PERTO, A, Elemento.LUZ)
        Arma.GARRAS_DE_DRAGAO -> u("Frenesi do Dragão", "Por 5 s, ataca 2 vezes mais rápido, e todo crítico causa sangramento forte.", REFORCO, H, Elemento.SANGUE)
        Arma.PUNHAIS_DE_OBSIDIANA -> u("Estouro de Obsidiana", "Crava os punhais no alvo, e 2 s depois eles explodem com 400% em área.", alvo(116f), A, Elemento.FOGO)
        Arma.JAMBIYAS_DO_DESERTO -> u("Tempestade de Areia", "Some numa nuvem de areia por 3 s: os inimigos dentro erram os golpes, e o herói acerta 6 de 60%.", heroi(40f), H, Elemento.AREIA)

        // Mago Elemental
        Arma.CAJADO_DE_GALHO_VIVO -> u("Bosque de Espinhos", "Espinhos saem do chão numa área: 250%, e os inimigos ficam presos por 2 s.", ponto(44f), A, Elemento.NATUREZA)
        Arma.CAJADO_DOS_ELEMENTOS -> u("Tríade Elemental", "Fogo, gelo e raio caem um depois do outro numa área, com 120% cada e os 3 efeitos.", ponto(40f), A, Elemento.FOGO)
        Arma.CAJADO_DA_LUA -> u("Inverno Eterno", "Congela os inimigos em volta por 2 s com 150% de gelo, e o chão fica gelado por 3 s.", heroi(56f), H, Elemento.GELO)
        Arma.CAJADO_DO_SOL -> u("Supernova", "Depois de 1 s, uma explosão de fogo em volta do herói, com 350%. Enquanto isso, ele anda devagar.", heroi(52f), H, Elemento.FOGO)
        Arma.CAJADO_DO_DRAGAO -> u("Labareda do Dragão", "Um cone de fogo na frente, com 100% por segundo durante 3 s, que segue o alvo.", cone(60f, 60f), A, Elemento.FOGO)
        Arma.CAJADO_DE_CORAL -> u("Redemoinho", "Um redemoinho de água puxa os inimigos para o meio por 3 s, com 80% por segundo.", ponto(40f), A, Elemento.AGUA)
        Arma.CAJADO_DE_BRASA -> u("Meteoro", "Depois de 1,5 s, um meteoro cai com 300% de fogo numa área e acende o trigo.", ponto(48f), A, Elemento.FOGO)

        // Clérigo
        Arma.BORDAO_DO_PEREGRINO -> u("Trilha de Luz", "Por 8 s, deixa um rastro de luz que cura 2% da vida por segundo e causa 40% de Luz por segundo em quem pisar.", REFORCO, H, Elemento.LUZ)
        Arma.CETRO_DO_SOL_NASCENTE -> u("Raiar do Sol", "Uma onda de Luz sai do herói: 250% em volta e cura 25% da vida.", heroi(44f), H, Elemento.LUZ)
        Arma.CETRO_DA_PEROLA -> u("Pérola Guardiã", "Por 8 s, uma pérola gira em volta do herói: 60% de Luz em quem tocar e cura 3% por segundo.", heroi(30f), H, Elemento.LUZ)
        Arma.CETRO_DA_ESTRELA -> u("Estrela Cadente", "Uma estrela cai no alvo: 400% de Luz, e ele fica atordoado por 2 s.", ponto(24f, 110f), A, Elemento.LUZ)
        Arma.CETRO_DAS_ASAS -> u("Voo Sagrado", "Voa para longe do perigo sem poder ser atingido, cura 30% da vida e causa 150% de Luz onde pousa.", ponto(30f), F, Elemento.LUZ)
        Arma.LANTERNA_SAGRADA -> u("Farol Sagrado", "Brilha forte: os demônios em volta ficam tontos por 2 s e levam 50% a mais por 6 s; os outros ficam cegos.", heroi(52f), H, Elemento.LUZ)
        Arma.CETRO_DO_LOTUS -> u("Milagre", "Recupera toda a vida e, se o herói cair nos 30 s seguintes, ele volta com metade da vida.", REFORCO, H, Elemento.LUZ)

        // Mago das Sombras
        Arma.LIVRO_DE_FIVELAS -> u("Página Proibida", "As páginas voam num leque na frente: os inimigos pegos causam 30% menos dano e recebem 20% a mais por 8 s.", cone(90f, 80f), A, Elemento.TREVAS)
        Arma.GRIMORIO_DO_OLHO -> u("Olhar Maldito", "Um olho se abre sobre o alvo por 6 s: ele recebe 40% a mais de dano e não pode saltar nem fugir.", alvo(120f), A, Elemento.TREVAS)
        Arma.GRIMORIO_ACORRENTADO -> u("Correntes Infernais", "Correntes saem do chão e prendem até 5 inimigos em volta por 3 s, com 80% de Trevas por segundo.", heroi(56f), H, Elemento.TREVAS)
        Arma.GRIMORIO_DO_ECLIPSE -> u("Abismo", "Abre um buraco escuro que puxa os inimigos e causa 280% de Trevas, drenando 30% do dano.", ponto(36f, 90f), A, Elemento.TREVAS)
        Arma.GRIMORIO_DE_ESCAMAS -> u("Couraça Sombria", "Por 6 s, recebe 40% menos dano, e quem acertar o herói sofre 80% de Trevas.", REFORCO, H, Elemento.TREVAS)
        Arma.GRIMORIO_DO_CORVO -> u("Nuvem de Corvos", "Por 5 s, corvos atacam os inimigos em volta com 50% de Trevas a cada 0,5 s, e eles erram 30% dos golpes.", heroi(56f), H, Elemento.TREVAS)
        Arma.GRIMORIO_DE_RAIZES -> u("Jardim Sombrio", "Raízes negras prendem os inimigos numa área por 3 s e drenam 60% de Trevas por segundo.", ponto(44f), A, Elemento.TREVAS)
    }
}
