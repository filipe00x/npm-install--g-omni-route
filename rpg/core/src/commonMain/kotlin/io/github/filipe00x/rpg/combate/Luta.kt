package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A esquiva: uma arrancada curta na direção em que o herói anda, sem levar dano no caminho. Tem
 * [CARGAS] cargas, que voltam uma de cada vez, uma a cada [RECARGA] segundo. Ela para antes de árvores, pedras,
 * cercas e da água funda, mas atravessa os monstros.
 *
 * **Esquiva perfeita:** quem esquiva de dentro de um ataque marcado no chão quando faltam
 * [JANELA_PERFEITA] segundos ou menos para o golpe deixa o tempo mais lento por meio segundo, ganha
 * [ENERGIA_PERFEITA] de energia para a ult (bem mais que num desvio comum) e o próximo golpe é crítico.
 */
class Esquiva(
    cargas: Int = CARGAS,
    /** Segundos para cada carga voltar (a esquiva do equipamento encurta). */
    val recarga: Float = RECARGA,
) {
    var cargas = cargas.coerceIn(0, CARGAS)
        private set

    /** Segundos até a próxima carga voltar (0 com as cargas cheias). */
    var falta = 0f
        private set

    /** Gasta uma carga. Devolve false se não havia nenhuma. */
    fun usar(): Boolean {
        if (cargas == 0) return false
        if (cargas == CARGAS) falta = recarga
        cargas--
        return true
    }

    /** As cargas voltam uma de cada vez. */
    fun passo(segundos: Float) {
        var resto = segundos
        while (resto > 0f && cargas < CARGAS) {
            if (resto < falta) {
                falta -= resto
                return
            }
            resto -= falta
            cargas++
            falta = if (cargas < CARGAS) recarga else 0f
        }
    }

    companion object {
        const val CARGAS = 5
        const val RECARGA = 1f

        /** A recarga mais curta que o equipamento consegue. */
        const val RECARGA_MINIMA = 0.6f

        /** Pixels que a arrancada percorre: dois tiles e meio. */
        const val DISTANCIA = 40f

        /** Segundos sem levar dano, do começo da arrancada. */
        const val INVULNERAVEL = 0.25f

        const val JANELA_PERFEITA = 0.2f
        /** A energia da esquiva perfeita, no lugar da do desvio comum. */
        const val ENERGIA_PERFEITA = 8

        /** Se a esquiva foi perfeita: saiu de dentro da área marcada quando faltava pouco para o golpe. */
        fun perfeita(faltaParaOGolpe: Float, estavaNaArea: Boolean) =
            estavaNaArea && faltaParaOGolpe >= 0f && faltaParaOGolpe <= JANELA_PERFEITA
    }
}

/** O que a esquiva já valeu contra um golpe: cada golpe dá a energia do desvio e a da esquiva perfeita uma vez só. */
internal enum class Desvio { NENHUM, COMUM, PERFEITO }

/**
 * O combo. O ataque normal vem em sequências de 3 golpes; o terceiro é o **finalizador**, que empurra o
 * monstro (veja [Empurrao]). Se o herói demora mais de [JANELA] segundos entre dois golpes, a sequência
 * recomeça.
 *
 * Além da sequência, o combo conta os golpes seguidos sem levar dano. A cada 10, o dano sobe 5%, até
 * +25%. Levar dano ou ficar [ESFRIA] segundos sem acertar zera a contagem.
 */
class Combo {
    /** Golpes seguidos sem levar dano. */
    var golpes = 0
        private set

    /** A posição do último golpe na sequência de 3 (0 antes do primeiro). */
    var naSequencia = 0
        private set

    private var ultimo = Float.NEGATIVE_INFINITY

    /** Conta um golpe que acertou no instante [tempo], em segundos. Devolve true se foi o finalizador. */
    fun acertou(tempo: Float): Boolean {
        val intervalo = tempo - ultimo
        return acertou(tempo, if (intervalo > JANELA || naSequencia == 3) 1 else naSequencia + 1)
    }

    /**
     * Conta um golpe que acertou no instante [tempo], na [posicao] (de 1 a 3) que o golpe tem na sequência: a
     * arma conta a sequência desde o começo do golpe (um tiro pode chegar depois do golpe seguinte sair).
     * Devolve true se foi o finalizador.
     */
    fun acertou(tempo: Float, posicao: Int): Boolean {
        if (tempo - ultimo > ESFRIA) golpes = 0
        naSequencia = posicao
        golpes++
        ultimo = tempo
        return naSequencia == 3
    }

    /** A posição do último golpe que começou e quando ele começou: a arma conta a sequência desde o começo. */
    private var comecado = 0
    private var inicio = Float.NEGATIVE_INFINITY

    /** Um golpe começa no instante [tempo]: devolve a posição dele na sequência de 3. */
    fun comecou(tempo: Float): Int {
        val posicao = if (tempo - inicio > JANELA || comecado >= 3) 1 else comecado + 1
        comecado = posicao
        inicio = tempo
        return posicao
    }

    /** O golpe na [posicao] errou ou foi largado antes de sair: a sequência volta um passo. */
    fun voltar(posicao: Int) {
        if (comecado == posicao) comecado = posicao - 1
    }

    fun levouDano() {
        golpes = 0
        naSequencia = 0
        comecado = 0
    }

    /** Quanto o dano sobe: 5% a cada 10 golpes, até 25%. */
    val bonusDeDano: Float get() = min(golpes / 10, 5) * 0.05f

    companion object {
        const val JANELA = 1.2f
        const val ESFRIA = 3f
    }
}

/**
 * Empurrões. O finalizador do combo e algumas habilidades jogam o monstro para trás. Se ele bate numa
 * árvore, pedra, cerca ou casa, fica **tonto** e leva um dano extra, do impacto. Se cai na água rasa,
 * fica **encharcado**: mais lento, e o fogo nele apaga. Se cai no fogo, começa a queimar.
 */
object Empurrao {
    /** Pixels que o finalizador empurra. */
    const val DO_FINALIZADOR = 24f

    /** Segundos tonto depois de bater em alguma coisa. */
    const val TONTO = 1.5f

    /** O dano do impacto, como fração do golpe que empurrou. */
    const val IMPACTO = 0.3f

    /** Empurra o monstro que está em ([x], [y]) na direção ([dx], [dy]). */
    fun aplicar(campo: Campo, x: Float, y: Float, dx: Float, dy: Float, distancia: Float, especie: Especie): Resultado {
        // Quem voa baixo bate nas árvores, pedras e casas como quem anda: dá para encurralar.
        val alto = especie.voa && !especie.voaBaixo
        val d = campo.deslizar(x, y, dx, dy, distancia, alto)
        val bateu = d.bateuEm?.takeIf { !alto && it.bloqueiaPasso }
        val c = Campo.tile(d.x)
        val l = Campo.tile(d.y)
        return Resultado(
            x = d.x, y = d.y, bateuEm = bateu,
            tonto = if (bateu != null) especie.tontoAoBater else 0f,
            encharcado = !especie.voa && campo.aguaRasa(c, l),
            pegouFogo = !especie.voa && campo.fogo.queimando(c, l),
        )
    }

    class Resultado(
        val x: Float,
        val y: Float,
        val bateuEm: TipoDeObjeto?,
        /** Segundos que o monstro fica tonto (0 se não bateu). */
        val tonto: Float,
        val encharcado: Boolean,
        val pegouFogo: Boolean,
    )
}

/**
 * A postura dos monstros, a barra amarela embaixo da vida. Os golpes do herói gastam a barra; quando ela zera,
 * a postura **quebra**: o monstro fica atordoado e leva [QUEBRADO] a mais de dano. Depois de [VOLTA_DEPOIS] s
 * sem levar dano de postura, a barra volta a encher.
 *
 * Os fracos perdem o golpe que preparam quando apanham (o lacaio sempre; o comum, o atirador e o conjurador,
 * com a postura abaixo da metade). Interrompido [INTERRUPCOES_ATE_FIRMAR] vezes seguidas, o monstro fica firme
 * no próximo preparo. Os brutos, as elites e os chefes ficam firmes sempre: com eles, a janela é a quebra.
 */
object Postura {
    /** O dano de postura do golpe automático de cada arma. */
    fun daArma(tipo: TipoDeArma): Float = when (tipo) {
        TipoDeArma.ESPADA, TipoDeArma.LANCA, TipoDeArma.BESTA -> 10f
        TipoDeArma.MACHADO -> 14f
        TipoDeArma.MARTELO -> 16f
        TipoDeArma.ADAGAS, TipoDeArma.CETRO -> 6f
        TipoDeArma.ARCO -> 7f
        TipoDeArma.CAJADO, TipoDeArma.GRIMORIO -> 8f
    }

    /** O 3º golpe do combo e o golpe depois da esquiva perfeita gastam o dobro. */
    const val DOBRO = 2f

    /** O dano de postura das habilidades, por alvo. */
    const val DA_HABILIDADE = 20f
    const val DA_HABILIDADE_QUE_ATORDOA = 50f
    const val DA_ULT = 80f

    /** Segundos sem levar dano de postura até a barra voltar, e a parte dela que enche por segundo. */
    const val VOLTA_DEPOIS = 3f
    const val VOLTA_POR_SEGUNDO = 0.25f

    /** Quebrado, o monstro leva 30% a mais. */
    const val QUEBRADO = 0.3f

    /** A barra do chefe cresce 25% a cada quebra (e volta ao normal na troca de fase). */
    const val CRESCE_NO_CHEFE = 0.25f

    /** Segundos que o monstro encolhe quando perde o golpe que preparava. */
    const val ENCOLHE = 0.15f

    /** Interrompido tantas vezes seguidas, o monstro fica firme no próximo preparo. */
    const val INTERRUPCOES_ATE_FIRMAR = 2

    /** Segundos, depois de ficar tonto por bater num obstáculo, em que ele não fica tonto assim de novo. */
    const val SEM_TONTO = 6f

    /** Até onde o bruto e a elite quebrados são empurrados. */
    const val EMPURRAO_QUEBRADO = 16f

    /** Segundos de atordoamento da quebra. */
    fun quebra(p: Papel): Float = when (p) {
        Papel.LACAIO -> 1f
        Papel.COMUM, Papel.ATIRADOR, Papel.CONJURADOR -> 1.5f
        Papel.BRUTO -> 2.5f
        Papel.ELITE, Papel.CHEFE -> 3f
    }

    /** Se um golpe que deixou a postura em [postura] (de [maxima]) faz o monstro perder o golpe que prepara. */
    fun interrompe(p: Papel, postura: Float, maxima: Float): Boolean = when (p) {
        Papel.LACAIO -> true
        Papel.COMUM, Papel.ATIRADOR, Papel.CONJURADOR -> postura < maxima / 2f
        Papel.BRUTO, Papel.ELITE, Papel.CHEFE -> false
    }

    /** Até onde vai um empurrão de [distancia]: os fracos vão sempre; o bruto e a elite, só quebrados; o chefe, nunca. */
    fun empurrao(p: Papel, distancia: Float, quebrado: Boolean): Float = when (p) {
        Papel.LACAIO, Papel.COMUM, Papel.ATIRADOR, Papel.CONJURADOR -> distancia
        Papel.BRUTO, Papel.ELITE -> if (quebrado) min(distancia, EMPURRAO_QUEBRADO) else 0f
        Papel.CHEFE -> 0f
    }

    /** O controle (atordoar, prender, congelar) dura metade na elite e no chefe. */
    fun controle(p: Papel, segundos: Float): Float = if (p == Papel.ELITE || p == Papel.CHEFE) segundos / 2f else segundos

    /** Segundos imune a controle depois de um controle: a elite, 4; o chefe, 6; os outros, nada. */
    fun imuneDepoisDoControle(p: Papel): Float = when (p) {
        Papel.ELITE -> 4f
        Papel.CHEFE -> 6f
        else -> 0f
    }
}

/**
 * A emboscada: o primeiro golpe de quem está escondido (no trigo ou num arbusto) é crítico e dá
 * [BONUS] a mais de dano. Os monstros perdem de vista o herói escondido depois de [PERDE_DE_VISTA]
 * segundos e não conseguem mirar os tiros nele.
 */
object Emboscada {
    const val BONUS = 0.5f
    const val PERDE_DE_VISTA = 1f

    fun vale(campo: Campo, x: Float, y: Float) = campo.esconde(x, y)
}

/**
 * O papel de um monstro na luta: quanto ele aguenta e quanto vale. A vida é medida em golpes padrão do nível
 * (o G de [Paridade]): um lacaio cai em uns 3,5 s de golpes automáticos de par, um comum em 9, um bruto em 13,
 * antes do fator de [NivelDoMonstro.VIDA] (que estica a luta: as habilidades, a ult e os golpes em área a encurtam).
 * A [defesa] tira essa parte do dano do herói; a [postura] é o quanto ele aguenta antes de cambalear; o
 * [peso] mede a ameaça, para a experiência e o ouro.
 */
enum class Papel(val vidaEmG: Float, val defesa: Float, val postura: Int, val peso: Float) {
    LACAIO(7f, 0f, 10, 0.4f),
    COMUM(16f, 0.10f, 60, 1.0f),
    BRUTO(20f, 0.25f, 120, 1.8f),
    ATIRADOR(10f, 0f, 40, 0.8f),
    CONJURADOR(12f, 0f, 40, 1.0f),
    ELITE(48f, 0.20f, 240, 4.5f),
    CHEFE(152f, 0.20f, 450, 15f),
}

/** O que um monstro que ataca de longe atira: o desenho do tiro, e se ele põe fogo onde cai. */
enum class Municao(val queima: Boolean = false) {
    FOGO(true),
    VIROTE,
    SEMENTE,
    AGUA,

    /** A chama pálida do fátuo: gelada, não queima nada. */
    CHAMA_FRIA,

    /** O caldo do caldeirão da Bruxa do Brejo. */
    CALDO,
}

/**
 * Os monstros e o que cada um faz com o terreno, por região. No Vale do Trigo, os animais e os espantalhos que a
 * corrupção dos demônios tomou, e os diabretes que vieram com ela. As espécies das outras regiões têm corpo, tamanho
 * e tiro próprios, mas por enquanto lutam como uma das primeiras (veja [como]), até ganharem o kit delas.
 */
enum class Especie(
    val nome: String,
    /** O nível do monstro quando o encontro não diz outro. */
    val nivel: Int,
    val papel: Papel,
    /** Quem voa passa por cima de tudo: obstáculos, água funda e cercas. */
    val voa: Boolean,
    val ataque: String,
    val terreno: String,
    /** Segundos que fica tonto quando é empurrado contra alguma coisa. */
    val tontoAoBater: Float = Empurrao.TONTO,
    /** Quanto o fogo machuca: 2 é o dobro. */
    val contraFogo: Float = 1f,
    /** Quanto a vida da espécie muda em relação à do papel, de 0,8 a 1,2. */
    val ajuste: Float = 1f,
    /** Os níveis em que ela aparece (os do Vale do Trigo, de 1 a 30). */
    val faixa: IntRange = 1..30,
    /** Voa baixo: árvores, pedras e casas seguram, e ela não fica sobre a água funda (dá para encurralar). */
    val voaBaixo: Boolean = false,
    /** A parte do dano do herói que ela segura. */
    val defesa: Float = papel.defesa,
    /** Quanto ela aguenta de golpes antes de cambalear. */
    val postura: Int = papel.postura,
    /** Demônio (a luz das armas bate mais nele). */
    val demonio: Boolean = false,
    /** Morto-vivo (a luz também bate mais). */
    val mortoVivo: Boolean = false,
    /** A espécie que empresta os golpes e o jeito de andar entre eles; null para quem tem os seus. */
    val como: Especie? = null,
    /** O raio do corpo, em pixels: até onde os golpes do herói contam que ele vai. */
    val raio: Float = 7f,
    /** O tamanho: a área, o alcance e a corrida dos golpes crescem com ele (os chefes de área são maiores). */
    val porte: Float = 1f,
    val municao: Municao = Municao.FOGO,
) {
    JAVALI(
        "Javali Corrompido", nivel = 3, papel = Papel.BRUTO, voa = false,
        ataque = "Raspa o casco e investe em linha reta, com a linha marcada no chão.",
        terreno = "Se a investida bater numa árvore, pedra, cerca ou casa, ele fica tonto por 3 s.",
        tontoAoBater = 3f,
        raio = 10f,
    ),
    ESPANTALHO(
        "Espantalho Possuído", nivel = 5, papel = Papel.COMUM, voa = false,
        ataque = "Espera parado no trigo, como um espantalho qualquer, e pula em quem passa perto. Chama corvos.",
        terreno = "O fogo dobra o dano nele, mas, queimando, ele põe fogo no trigo em volta.",
        contraFogo = 2f,
        raio = 8f,
    ),
    CORVO(
        "Corvo Agourento", nivel = 1, papel = Papel.LACAIO, voa = true,
        ataque = "Voa em bando e mergulha em linha reta.",
        terreno = "Voa por cima de tudo: nem a água nem as árvores o param, mas também não se esconde.",
        raio = 6f,
    ),
    DIABRETE(
        "Diabrete", nivel = 3, papel = Papel.CONJURADOR, voa = true,
        ataque = "Fica longe, anda de lado e atira bolas de fogo.",
        terreno = "As bolas de fogo param em árvores, pedras e casas, e põem fogo no trigo e nos arbustos.",
        voaBaixo = true,
        demonio = true,
    ),

    /** O boneco de palha do treino do Piaro: só existe no tutorial. */
    BONECO(
        "Boneco de Treino", nivel = 1, papel = Papel.COMUM, voa = false,
        ataque = "Não sai do lugar. Quando o herói chega perto, o Piaro gira o cajado em volta dele.",
        terreno = "É só palha: o fogo dobra o dano nele.",
        contraFogo = 2f,
        ajuste = 0.8f,
        faixa = 1..5,
    ),

    /** O chefe da Toca das Brasas: o dobro de um diabrete, de barriga cheia. */
    FAGULHO(
        "Fagulho", nivel = 30, papel = Papel.ELITE, voa = true,
        ataque = "Atira fogo três vezes seguidas, some na fumaça quando o herói encosta e ri dos dois.",
        terreno = "Voa baixo: as pilastras da toca param as bolas de fogo, mas não param o Fagulho.",
        voaBaixo = true, faixa = 25..35, demonio = true, como = DIABRETE, raio = 12f, porte = 1.3f,
    ),

    // ---- Bosque dos Sussurros ----------------------------------------------------------------------

    ARANHICO(
        "Aranhiço da Copa", nivel = 30, papel = Papel.LACAIO, voa = false,
        ataque = "Corre em volta do herói e dá o bote em linha reta.",
        terreno = "Se o bote bater numa árvore, fica tonto. O fogo machuca mais.",
        contraFogo = 1.5f, faixa = 30..75, como = CORVO, raio = 7f,
    ),
    LOBO_SOMBRIO(
        "Lobo Sombrio", nivel = 34, papel = Papel.BRUTO, voa = false,
        ataque = "Agacha, põe as orelhas para trás e dá o bote. A matilha espera a vez em volta.",
        terreno = "O bote que acaba numa árvore deixa o lobo tonto.",
        tontoAoBater = 3f, contraFogo = 1.5f, faixa = 30..75, como = JAVALI, raio = 9f,
    ),
    TOCO_RAIVOSO(
        "Toco Raivoso", nivel = 38, papel = Papel.COMUM, voa = false,
        ataque = "Parece um toco qualquer até alguém passar. Pula de raiz, varre com os galhos e acorda os aranhiços que moram nele.",
        terreno = "O fogo dobra o dano nele, mas, queimando, ele corre e espalha o fogo no mato.",
        contraFogo = 2f, faixa = 30..75, como = ESPANTALHO, raio = 9f,
    ),
    VAGEM_CUSPIDEIRA(
        "Vagem Cuspideira", nivel = 42, papel = Papel.CONJURADOR, voa = false,
        ataque = "Incha e cospe sementes duras. De perto, some na terra e brota mais longe.",
        terreno = "As árvores e as pedras param as sementes.",
        contraFogo = 2f, faixa = 30..75, como = DIABRETE, raio = 8f, municao = Municao.SEMENTE,
    ),
    BUFAMOFO(
        "Bufamofo", nivel = 40, papel = Papel.COMUM, voa = false,
        ataque = "Dorme feito cogumelo de enfeite. Acordado, pula em cima do herói e bufa mofo em volta.",
        terreno = "O fogo dobra o dano nele e queima o mofo.",
        contraFogo = 2f, faixa = 30..75, como = ESPANTALHO, raio = 8f,
    ),
    CERVO_NEGRO(
        "Cervo Negro", nivel = 50, papel = Papel.BRUTO, voa = false,
        ataque = "Bate o casco, baixa a galhada e investe em linha reta.",
        terreno = "A galhada prende na árvore: é a hora de bater.",
        tontoAoBater = 3f, faixa = 44..75, como = JAVALI, raio = 11f,
    ),
    TECELA(
        "Tecelã de Sombras", nivel = 75, papel = Papel.ELITE, voa = false,
        ataque = "Salta da teia em cima do herói, varre o chão com as patas e chama as filhas.",
        terreno = "O fogo machuca mais. Os casulos do ninho param o salto dela.",
        contraFogo = 1.5f, faixa = 70..80, como = ESPANTALHO, raio = 18f, porte = 1.5f,
    ),

    // ---- Estrada Real ------------------------------------------------------------------------------

    ELMO_SALTADOR(
        "Elmo Saltador", nivel = 75, papel = Papel.LACAIO, voa = false,
        ataque = "Anda aos pulos em volta do herói e morde com a viseira.",
        terreno = "Se o pulo acabar numa pedra, fica tonto, com o som de um sino.",
        faixa = 75..135, como = CORVO, raio = 7f,
    ),
    ARMADURA_ERRANTE(
        "Armadura Errante", nivel = 85, papel = Papel.COMUM, voa = false,
        ataque = "Fica parada como sucata, salta com a espada na mão e bate no peito para chamar os elmos.",
        terreno = "É ferro: o fogo mal esquenta.",
        contraFogo = 0.5f, faixa = 75..135, como = ESPANTALHO, raio = 8f,
    ),
    BESTEIRO_DE_LATA(
        "Besteiro de Lata", nivel = 90, papel = Papel.ATIRADOR, voa = false,
        ataque = "Fica longe e atira virotes. De perto, recua levantando poeira.",
        terreno = "Árvores, pedras e muros seguram os virotes.",
        contraFogo = 0.5f, faixa = 75..135, como = DIABRETE, raio = 7f, municao = Municao.VIROTE,
    ),
    CAO_INFERNAL(
        "Cão Infernal", nivel = 95, papel = Papel.BRUTO, voa = false,
        ataque = "Acende a crina e investe em linha reta.",
        terreno = "O fogo não faz nada nele. A pedra, sim.",
        tontoAoBater = 3f, contraFogo = 0f, faixa = 75..135, demonio = true, como = JAVALI, raio = 10f,
    ),
    GARGULA(
        "Gárgula", nivel = 100, papel = Papel.COMUM, voa = true,
        ataque = "Rodeia o herói pelo alto e mergulha com as garras.",
        terreno = "Voa por cima de tudo. Depois do mergulho, demora a levantar.",
        faixa = 90..135, demonio = true, como = CORVO, raio = 7f,
    ),
    CAVALEIRO_SOMBRIO(
        "Cavaleiro Sombrio", nivel = 110, papel = Papel.COMUM, voa = false,
        ataque = "Salta com a alabarda erguida e varre quem estiver perto.",
        terreno = "O escudo é pesado: ele não pula longe.",
        faixa = 100..135, demonio = true, como = ESPANTALHO, raio = 9f,
    ),
    BARAO(
        "Barão de Ferrugem", nivel = 135, papel = Papel.ELITE, voa = false,
        ataque = "Arrasta a espada, salta com ela por cima da cabeça e chama os elmos do pátio.",
        terreno = "É ferro velho: o fogo mal esquenta.",
        contraFogo = 0.5f, faixa = 130..140, como = ESPANTALHO, raio = 14f, porte = 1.35f,
    ),

    // ---- Lagos de Névoa ----------------------------------------------------------------------------

    GOSMA(
        "Gosma do Lago", nivel = 135, papel = Papel.LACAIO, voa = false,
        ataque = "Pula em volta do herói e se atira de boca aberta.",
        terreno = "É quase toda água: o fogo faz pouco.",
        contraFogo = 0.5f, faixa = 135..200, como = CORVO, raio = 7f,
    ),
    CAGADO_MORDEDOR(
        "Cágado Mordedor", nivel = 145, papel = Papel.BRUTO, voa = false,
        ataque = "Entra no casco e rola em linha reta.",
        terreno = "Se bater numa árvore ou numa pedra, vira de barriga para cima.",
        tontoAoBater = 3f, faixa = 135..200, como = JAVALI, raio = 11f,
    ),
    ENGUIA(
        "Enguia da Névoa", nivel = 150, papel = Papel.ATIRADOR, voa = true,
        ataque = "Enche as bochechas e cospe água. De perto, mergulha na névoa e sai mais longe.",
        terreno = "Nada na névoa como se fosse água: nada no chão a segura.",
        voaBaixo = true, contraFogo = 0.5f, faixa = 135..200, como = DIABRETE, raio = 8f, municao = Municao.AGUA,
    ),
    FATUO(
        "Fátuo do Brejo", nivel = 160, papel = Papel.CONJURADOR, voa = true,
        ataque = "Chama para perto, atira a chama fria e se apaga para acender em outro lugar.",
        terreno = "A chama dele é gelada: não queima o junco.",
        voaBaixo = true, contraFogo = 0f, faixa = 135..200, mortoVivo = true, como = DIABRETE, raio = 7f, municao = Municao.CHAMA_FRIA,
    ),
    PESCADOR_AFOGADO(
        "Pescador Afogado", nivel = 170, papel = Papel.COMUM, voa = false,
        ataque = "Salta com o arpão na mão, varre com o cabo e chama o que mora na rede.",
        terreno = "Está encharcado: o fogo faz pouco.",
        contraFogo = 0.5f, faixa = 135..200, mortoVivo = true, como = ESPANTALHO, raio = 8f,
    ),
    BRUXA(
        "Bruxa do Brejo", nivel = 200, papel = Papel.ELITE, voa = false,
        ataque = "Atira o caldo da concha, três vezes seguidas, e some no vapor quando alguém chega perto.",
        terreno = "As vigas da cabana param o caldo.",
        faixa = 195..205, demonio = true, como = DIABRETE, raio = 14f, porte = 1.3f, municao = Municao.CALDO,
    ),
    ;

    /** Quem manda no jeito de lutar: ela mesma, ou a espécie de [como]. */
    val jeito: Especie get() = como ?: this

    /** Quem ela chama quando grita, para quem luta como o espantalho; null não chama ninguém. */
    val ajuda: Especie?
        get() = when (this) {
            ESPANTALHO -> CORVO
            TOCO_RAIVOSO, TECELA -> ARANHICO
            ARMADURA_ERRANTE, BARAO -> ELMO_SALTADOR
            PESCADOR_AFOGADO -> GOSMA
            else -> null
        }

    /** O grito de quem chama. */
    val grito: String
        get() = when (this) {
            TOCO_RAIVOSO -> "TOC TOC!"
            TECELA -> "TSSSS!"
            ARMADURA_ERRANTE, BARAO -> "CLANC!"
            PESCADOR_AFOGADO -> "GLUB!"
            else -> "CROC!"
        }

    /** A vida no nível da própria espécie. */
    val vida: Int get() = NivelDoMonstro.vida(this, nivel)

    /** Os golpes da espécie (veja [GolpesDosMonstros]). */
    val golpes: List<GolpeDoMonstro> get() = GolpesDosMonstros.da(this)
}

/**
 * A força de um monstro pelo nível dele, nas medidas de [Paridade]: a vida é a do papel em golpes padrão do
 * nível, e a força é a vida de referência em centésimos, porque o dano dos golpes é medido em % dela.
 */
object NivelDoMonstro {
    /**
     * A vida de todos os monstros é multiplicada por [VIDA]: com o herói de par, as lutas acabavam em 13 s, e a
     * meta é de 25 a 50 s num bando (plano 2.1). Nos primeiros níveis (o prólogo e o começo do Vale), o fator
     * sobe aos poucos, de [VIDA_NO_COMECO] no nível 1 até [VIDA] no [NIVEL_DA_VIDA_CHEIA]: as primeiras lutas
     * continuam ganháveis por quem ainda esquiva mal.
     */
    const val VIDA = 2.5f

    /** O monstro invocado no meio da luta (o corvo do espantalho) vem com esta fração da vida: ele só atrapalha. */
    const val VIDA_DO_INVOCADO = 0.4f
    const val VIDA_NO_COMECO = 2f
    const val NIVEL_DA_VIDA_CHEIA = 10

    /**
     * Quanto do endurecimento já vale no [nivel]: 0 no nível 1 e 1 do [NIVEL_DA_VIDA_CHEIA] em diante. A vida, o
     * dano e a pressão dos monstros sobem com ele, para o prólogo continuar ganhável por quem esquiva mal.
     */
    fun rampa(nivel: Int): Float = ((nivel - 1).toFloat() / (NIVEL_DA_VIDA_CHEIA - 1)).coerceIn(0f, 1f)

    /** O fator da vida no [nivel] (veja [VIDA]). */
    fun fatorDaVida(nivel: Int): Float = VIDA_NO_COMECO + (VIDA - VIDA_NO_COMECO) * rampa(nivel)

    /** O fator do dano dos golpes no [nivel]: de [DANO_NO_COMECO] a [DANO] (a % da tabela dos golpes vezes isto). */
    fun fatorDoDano(nivel: Int): Float = DANO_NO_COMECO + (DANO - DANO_NO_COMECO) * rampa(nivel)
    const val DANO_NO_COMECO = 1.25f
    const val DANO = 1.4f

    /** O tempo entre os golpes (a recarga) no [nivel]: de [PRESSAO_NO_COMECO] a [PRESSAO] da recarga da tabela. */
    fun fatorDaRecarga(nivel: Int): Float = PRESSAO_NO_COMECO + (PRESSAO - PRESSAO_NO_COMECO) * rampa(nivel)
    const val PRESSAO_NO_COMECO = 0.8f
    const val PRESSAO = 0.55f

    fun vida(e: Especie, nivel: Int): Int =
        (e.papel.vidaEmG * Paridade.golpe(nivel) * e.ajuste * fatorDaVida(nivel)).roundToInt().coerceAtLeast(1)

    fun forca(e: Especie, nivel: Int): Float = Paridade.vidaDeReferencia(nivel) / 100f
}
