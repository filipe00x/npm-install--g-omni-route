package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.TipoDeObjeto
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A esquiva: uma arrancada curta na direção em que o herói anda, sem levar dano no caminho. Tem
 * [CARGAS] cargas, e cada uma volta em [RECARGA] segundos. Ela para antes de árvores, pedras, cercas e
 * da água funda, mas atravessa os monstros.
 *
 * **Esquiva perfeita:** quem esquiva de dentro de um ataque marcado no chão quando faltam
 * [JANELA_PERFEITA] segundos ou menos para o golpe deixa o tempo mais lento por meio segundo, ganha
 * [ENERGIA_PERFEITA] de energia para a ult (o dobro de um desvio comum) e o próximo golpe é crítico.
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
        const val CARGAS = 2
        const val RECARGA = 3.5f

        /** A recarga mais curta que o equipamento consegue. */
        const val RECARGA_MINIMA = 2f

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

/**
 * Os monstros e o que cada um faz com o terreno. Por enquanto, os do Vale do Trigo: os animais e os
 * espantalhos que a corrupção dos demônios tomou, e os diabretes que vieram com ela.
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
) {
    JAVALI(
        "Javali Corrompido", nivel = 3, papel = Papel.BRUTO, voa = false,
        ataque = "Raspa o casco e investe em linha reta, com a linha marcada no chão.",
        terreno = "Se a investida bater numa árvore, pedra, cerca ou casa, ele fica tonto por 3 s.",
        tontoAoBater = 3f,
    ),
    ESPANTALHO(
        "Espantalho Possuído", nivel = 5, papel = Papel.COMUM, voa = false,
        ataque = "Espera parado no trigo, como um espantalho qualquer, e pula em quem passa perto. Chama corvos.",
        terreno = "O fogo dobra o dano nele, mas, queimando, ele põe fogo no trigo em volta.",
        contraFogo = 2f,
    ),
    CORVO(
        "Corvo Agourento", nivel = 1, papel = Papel.LACAIO, voa = true,
        ataque = "Voa em bando e mergulha em linha reta.",
        terreno = "Voa por cima de tudo: nem a água nem as árvores o param, mas também não se esconde.",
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
    ;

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
    const val PRESSAO = 0.7f

    fun vida(e: Especie, nivel: Int): Int =
        (e.papel.vidaEmG * Paridade.golpe(nivel) * e.ajuste * fatorDaVida(nivel)).roundToInt().coerceAtLeast(1)

    fun forca(e: Especie, nivel: Int): Float = Paridade.vidaDeReferencia(nivel) / 100f
}
