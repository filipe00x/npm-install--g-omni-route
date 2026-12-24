package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * As ults das armas (a parte B do adendo do combate): cada uma tem uma forma no chão, com tamanho e direção, e
 * o que ela faz. As contas de distância e de ângulo são feitas no chão, sem o achatamento da vista (o y dividido
 * por [Aviso.ACHATAMENTO]), como as da zona: o círculo da ult é a mesma elipse que a tela desenha.
 */

/** De onde a ult mira (o B.1 do adendo). */
enum class Mira {
    /** O alvo de agora (o do nome no alto da tela); sem alvo, a frente do herói. */
    ALVO,

    /** A frente do herói, ou para onde o jogador mirar. */
    FRENTE,

    /** Centrada no herói: não tem direção. */
    HEROI,
}

/** O elemento da ult: muda as cores e as partículas e, na Luz, bate 25% a mais em demônios e mortos-vivos. */
enum class Elemento { FISICO, FOGO, GELO, RAIO, LUZ, TREVAS, NATUREZA, AGUA, LUA, SANGUE, AREIA, VENENO }

/** A forma da ult no chão e o tamanho dela, em pixels do mapa (o círculo é achatado ×0,7, como as marcas). */
sealed class FormaDaUlt {
    /** O mais longe do herói que ela chega (nenhuma passa de [MAIS_LONGE]). */
    abstract val alcance: Float

    /** Um círculo em volta do herói. */
    class NoHeroi(val raio: Float) : FormaDaUlt() {
        override val alcance get() = raio
    }

    /** Um círculo de [raio] num ponto a até [ate] px do herói (o alvo, se ele estiver ao alcance). */
    class NoPonto(val raio: Float, val ate: Float) : FormaDaUlt() {
        override val alcance get() = ate + raio
    }

    /** Um leque de [abertura] graus até [raio] px. */
    class Cone(val abertura: Float, val raio: Float) : FormaDaUlt() {
        override val alcance get() = raio
    }

    /** Uma faixa reta de [comprimento] × [largura] px, saindo do herói. */
    class Linha(val comprimento: Float, val largura: Float) : FormaDaUlt() {
        override val alcance get() = comprimento
    }

    /** O herói corre [comprimento] px, e a faixa de [largura] em volta dele pega quem estiver no caminho. */
    class Investida(val comprimento: Float, val largura: Float) : FormaDaUlt() {
        override val alcance get() = comprimento
    }

    /** Um monstro a até [ate] px; as de perto ([ate] 24) saltam até ele se estiver a até [salta] px. */
    class Alvo(val ate: Float, val salta: Float = 0f) : FormaDaUlt() {
        override val alcance get() = max(ate, salta + ate)
    }

    /** Sem área: um reforço no herói. */
    object Reforco : FormaDaUlt() {
        override val alcance get() = 0f
    }

    companion object {
        /** Nenhuma ult acerta além disto, em pixels do mapa. */
        const val MAIS_LONGE = 150f
    }
}

/** Como a tela desenha cada parte da ult (o desenho fica em telas/UltsNaTela). */
enum class Visual {
    // As ondas e os leques
    GIRO, CORTE, COLUNA, LAVA, RAIZES, CEIFA, RODA_DA_LUA, RAIAR, FAROL, INVERNO, PAGINAS, ESTOURO, EXPLOSAO,
    TROVAO, LUZ, ESPINHOS, ABISMO, BASTIAO, SOL,

    // As faixas e os tiros
    MEIA_LUA, LANCA_DE_LUZ, MAREMOTO, MACHADO, FENDA, FLECHA, FLECHA_DE_LUAR, FLECHA_ESTELAR, VIROTE, MANDIBULA,
    ARPAO, FACA, PUNHAL,

    // As quedas (com atraso)
    RAIO, ESTRELA, METEORO, SOL_A_PINO, BARRIL, TRIADE_FOGO, TRIADE_GELO, TRIADE_RAIO,

    // As zonas que ficam
    CHAO_GELADO, BRASA, REDEMOINHO, JARDIM, AREIA, SUPERNOVA, FENDA_ACESA,

    // De perto, no alvo
    MORDIDA, MACHADADA, RETALHO, PICADA, AURORA,

    // O que mexe o herói
    SALTO, VOO, INVESTIDA, RECUO, DANCA, MIL_CORTES, CORRENTE_DE_RAIO,

    // O reforço que acende no herói
    AURA,

    // Os canais (seguem o alvo enquanto duram)
    TEMPESTADE_DE_MACA, SARAIVADA, LABAREDA,

    // Nos monstros
    OLHO, CORRENTES, CRAVADO,
}

/** Os reforços que as ults deixam no herói por um tempo. */
enum class Reforco {
    RIPOSTA, FURIA_IMORTAL, FURIA_DO_SOL, FRENESI, MIRA_DO_DRAGAO, BASTIAO, MURALHA, SOL_INVICTO, ESPELHO, CASCA,
    COURACA, MILAGRE, GUARDA, TRILHA, PEROLA, CORVOS, SUMIDO,
}

// ---- As partes da ult ----------------------------------------------------------------------------

/**
 * Uma parte da ult que dura um tempo: a onda que abre, a faixa que corre, a queda que espera, a zona que fica. A
 * tela desenha cada uma pelo [visual] e pelo [elemento]; o dano sai quando a parte passa por cada monstro.
 */
sealed class PecaDaUlt(val visual: Visual, val elemento: Elemento, duracao: Float) {
    var duracao = duracao
        internal set
    var idade = 0f
        internal set
    val fracao: Float get() = if (duracao <= 0f) 1f else (idade / duracao).coerceIn(0f, 1f)
    internal var acabou = false

    internal abstract fun passo(u: UltsDoHeroi, dt: Float)
}

/** Uma onda que abre de ([x], [y]) até [raio], num leque de [abertura] (2π: o círculo) virado para [angulo]. */
class OndaDaUlt internal constructor(
    val x: Float,
    val y: Float,
    val raio: Float,
    val angulo: Float,
    val abertura: Float,
    visual: Visual,
    elemento: Elemento,
    duracao: Float,
    private val aoPegar: (Inimigo) -> Unit,
) : PecaDaUlt(visual, elemento, duracao) {
    internal val pegos = mutableSetOf<Inimigo>()

    /** O raio de agora: abre rápido e freia no fim. */
    val raioAgora: Float get() = raio * (1f - (1f - fracao) * (1f - fracao))

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        val r = raioAgora
        for (m in u.vivos()) {
            if (m in pegos || !u.naOnda(m, x, y, r, angulo, abertura)) continue
            pegos += m
            aoPegar(m)
        }
        if (idade >= duracao) acabou = true
    }
}

/**
 * Uma faixa reta de ([x], [y]) no [angulo] (no chão), de [comprimento] × [largura]: a ponta corre a [velocidade]
 * px/s e pega cada monstro quando passa por ele. [paraNoPrimeiro] para no primeiro; [volta] volta ao ponto de
 * partida e pega de novo na volta.
 */
class FaixaDaUlt internal constructor(
    val x: Float,
    val y: Float,
    val angulo: Float,
    val comprimento: Float,
    val largura: Float,
    private val velocidade: Float,
    val paraNoPrimeiro: Boolean,
    val volta: Boolean,
    visual: Visual,
    elemento: Elemento,
    /** Segundos que a faixa fica no chão depois de chegar (as fendas de lava). */
    val fica: Float = 0f,
    private val aoPegar: (Inimigo, Float) -> Unit,
) : PecaDaUlt(visual, elemento, (if (volta) 2f else 1f) * comprimento / velocidade + RASTRO + fica) {
    private val naIda = mutableSetOf<Inimigo>()
    private val naVolta = mutableSetOf<Inimigo>()

    /** Até onde a ponta chegou (na volta, onde ela está voltando). */
    var frente = 0f
        private set

    /** Onde ela parou (no primeiro que pegou), ou −1. */
    var parou = -1f
        private set

    /** Se a ponta já está voltando. */
    var voltando = false
        private set

    /** O ponto ([x], [y]) mais [d] pixels no chão. */
    fun xEm(d: Float) = x + cos(angulo) * d
    fun yEm(d: Float) = y + sin(angulo) * d * Aviso.ACHATAMENTO

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        val ida = comprimento / velocidade
        val antes = frente
        if (parou >= 0f) {
            frente = parou
        } else if (idade <= ida || !volta) {
            frente = min(comprimento, velocidade * idade)
        } else {
            voltando = true
            frente = max(0f, comprimento - velocidade * (idade - ida))
        }
        if (parou < 0f) {
            val pegos = u.vivos().mapNotNull { m ->
                val ao = u.naFaixa(m, x, y, angulo, comprimento, largura) ?: return@mapNotNull null
                val pega = if (!voltando) m !in naIda && ao <= frente + m.raio else m !in naVolta && ao >= frente - m.raio && ao <= antes + m.raio
                if (pega) m to ao else null
            }.sortedBy { if (voltando) -it.second else it.second }
            for ((m, ao) in pegos) {
                if (voltando) naVolta += m else naIda += m
                aoPegar(m, ao)
                if (paraNoPrimeiro) {
                    parou = max(0f, ao)
                    frente = parou
                    duracao = idade + RASTRO
                    break
                }
            }
        }
        if (idade >= duracao) acabou = true
    }

    companion object {
        /** Segundos que o rastro fica depois que a ponta chega. */
        const val RASTRO = 0.25f
    }
}

/** Uma queda que espera [atraso] s em ([x], [y]) e então cai (o raio, a estrela, o meteoro, o barril). */
class QuedaDaUlt internal constructor(
    val x: Float,
    val y: Float,
    val raio: Float,
    val atraso: Float,
    visual: Visual,
    elemento: Elemento,
    /** De onde a queda vem (o barril rola do herói até o ponto). */
    val deX: Float = x,
    val deY: Float = y,
    private val aoCair: () -> Unit,
) : PecaDaUlt(visual, elemento, atraso + DEPOIS) {
    var caiu = false
        private set

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        if (!caiu && idade >= atraso) {
            caiu = true
            aoCair()
        }
        if (idade >= duracao) acabou = true
    }

    companion object {
        /** Segundos que o desenho da queda fica depois que ela cai. */
        const val DEPOIS = 0.3f
    }
}

/**
 * Uma área que fica no chão por um tempo e age a cada [tique] s (o primeiro, na hora): o redemoinho, as raízes,
 * o chão gelado ou em brasa, a nuvem de areia, a roda da glaive. [noHeroi] anda com ele. Com [comprimento], é
 * uma faixa no [angulo] em vez de um círculo.
 */
class ZonaDaUlt internal constructor(
    x: Float,
    y: Float,
    val raio: Float,
    duracao: Float,
    private val tique: Float,
    visual: Visual,
    elemento: Elemento,
    val noHeroi: Boolean = false,
    val angulo: Float = 0f,
    val comprimento: Float = 0f,
    private val aoAcabar: ((ZonaDaUlt) -> Unit)? = null,
    private val aoTique: (ZonaDaUlt) -> Unit,
) : PecaDaUlt(visual, elemento, duracao) {
    var x = x
        private set
    var y = y
        private set
    /** Quantas vezes ela age: na hora e a cada [tique] s, até o fim. */
    private val vezes = if (tique >= duracao) 0 else (duracao / tique).roundToInt()
    private var feitas = 0

    override fun passo(u: UltsDoHeroi, dt: Float) {
        if (noHeroi) {
            x = u.heroi.x
            y = u.heroi.y
        }
        while (feitas < vezes && idade >= feitas * tique - 0.0001f) {
            feitas++
            aoTique(this)
        }
        idade += dt
        if (idade >= duracao) {
            aoAcabar?.invoke(this)
            acabou = true
        }
    }

    /** Se [m] está dentro da zona. */
    internal fun dentro(u: UltsDoHeroi, m: Inimigo): Boolean =
        if (comprimento > 0f) u.naFaixa(m, x, y, angulo, comprimento, raio * 2f) != null else u.noCirculo(m, x, y, raio)
}

/** Um tiro da ult que segue [alvo] (ou vai até ([paraX], [paraY]), sem alvo) e age quando chega. */
class ProjetilDaUlt internal constructor(
    x: Float,
    y: Float,
    alvo: Inimigo?,
    val paraX: Float,
    val paraY: Float,
    private val velocidade: Float,
    visual: Visual,
    elemento: Elemento,
    private val aoChegar: (Inimigo?) -> Unit,
) : PecaDaUlt(visual, elemento, VIDA) {
    var x = x
        private set
    var y = y
        private set
    var alvo = alvo
        private set

    /** Para onde ele voa agora (no mundo, em radianos), para o desenho. */
    var angulo = 0f
        private set

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        var m = alvo
        if (m != null && !m.vivo) {
            // Morreu antes: procura outro bem perto, ou cai onde ele estava.
            m = u.vivos().filter { distanciaNoChao(it.x, it.y, m!!.x, m!!.y) <= 30f }
                .minByOrNull { distanciaNoChao(it.x, it.y, x, y) }
            alvo = m
            if (m == null) {
                acabou = true
                return
            }
        }
        val tx = m?.x ?: paraX
        val ty = (m?.let { it.y - 6f - it.altura } ?: paraY)
        val dx = tx - x
        val dy = ty - y
        val d = sqrt(dx * dx + dy * dy)
        val passo = velocidade * dt
        angulo = atan2(dy, dx)
        if (d <= passo + (m?.raio ?: 1f)) {
            x = tx
            y = ty
            acabou = true
            aoChegar(m)
            return
        }
        x += dx / d * passo
        y += dy / d * passo
        if (idade >= duracao) acabou = true
    }

    companion object {
        const val VIDA = 2f
    }
}

/** Golpes de perto no [alvo]: [vezes] golpes, um a cada [intervalo] s (o primeiro, na hora). */
class GolpesDaUlt internal constructor(
    val alvo: Inimigo,
    val vezes: Int,
    val intervalo: Float,
    visual: Visual,
    elemento: Elemento,
    private val aoGolpe: (Inimigo, Int) -> Unit,
) : PecaDaUlt(visual, elemento, (vezes - 1) * intervalo + DEPOIS) {
    var feitos = 0
        private set

    /** Segundos desde o último golpe, para o desenho do corte. */
    val desdeOUltimo: Float get() = idade - (feitos - 1) * intervalo

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        while (feitos < vezes && idade >= feitos * intervalo) {
            if (alvo.vivo) aoGolpe(alvo, feitos)
            feitos++
        }
        if (idade >= duracao) acabou = true
    }

    companion object {
        const val DEPOIS = 0.2f
    }
}

/** O herói salta de ([deX], [deY]) até ([paraX], [paraY]) em [duracao] s, intocável, e pousa. */
class SaltoDaUlt internal constructor(
    val deX: Float,
    val deY: Float,
    val paraX: Float,
    val paraY: Float,
    duracao: Float,
    val altura: Float,
    visual: Visual,
    elemento: Elemento,
    private val aoPousar: () -> Unit,
) : PecaDaUlt(visual, elemento, duracao) {
    /** A altura do herói agora, em pixels. */
    val alturaAgora: Float get() = sin(fracao * PI.toFloat()) * altura

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        val h = u.heroi
        val f = fracao
        h.x = deX + (paraX - deX) * f
        h.y = deY + (paraY - deY) * f
        h.invulneravel = max(h.invulneravel, 0.15f)
        if (idade >= duracao) {
            acabou = true
            aoPousar()
        }
    }
}

/** O herói corre [comprimento] px no [angulo] (no chão) e pega quem estiver na faixa de [largura]. */
class CorridaDaUlt internal constructor(
    val deX: Float,
    val deY: Float,
    val angulo: Float,
    val comprimento: Float,
    val largura: Float,
    private val velocidade: Float,
    visual: Visual,
    elemento: Elemento,
    private val aoPassar: (Inimigo) -> Unit,
) : PecaDaUlt(visual, elemento, comprimento / velocidade + 0.5f) {
    private val pegos = mutableSetOf<Inimigo>()

    /** Quanto já andou. */
    var andou = 0f
        private set
    var chegou = false
        private set

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        if (chegou) {
            if (idade >= duracao) acabou = true
            return
        }
        val h = u.heroi
        val passo = min(velocidade * dt, comprimento - andou)
        val foi = u.batalha.moverNaZona(cos(angulo) * passo, sin(angulo) * passo * Aviso.ACHATAMENTO)
        andou += passo
        h.rastro += Eco(h.x, h.y, h.esquerda)
        h.invulneravel = max(h.invulneravel, 0.1f)
        for (m in u.vivos()) {
            if (m in pegos || distanciaNoChao(h.x, h.y, m.x, m.y) > largura / 2f + m.raio + 4f) continue
            pegos += m
            aoPassar(m)
        }
        if (andou >= comprimento - 0.01f || foi < passo * 0.3f) {
            chegou = true
            duracao = idade + 0.3f
        }
    }
}

/**
 * Uma corrente de saltos: a cada [intervalo] s, [proximo] escolhe o próximo monstro (ou null, e acaba) e
 * [aoSaltar] age nele. Com [teleporta], o herói aparece ao lado de cada um (a dança das lâminas, os mil cortes);
 * sem, é o raio que pula de um para outro.
 */
class CadeiaDaUlt internal constructor(
    val maximo: Int,
    val intervalo: Float,
    val teleporta: Boolean,
    visual: Visual,
    elemento: Elemento,
    /** De onde a corrente sai (o herói, na hora). */
    val deX: Float,
    val deY: Float,
    private val proximo: (Int, Inimigo?) -> Inimigo?,
    private val aoSaltar: (Inimigo, Int) -> Unit,
) : PecaDaUlt(visual, elemento, maximo * intervalo + DEPOIS) {
    /** Os pontos por onde a corrente passou, na ordem (para o desenho). */
    val caminho = mutableListOf<Pair<Float, Float>>()

    /** Quando cada salto aconteceu (na [idade]). */
    val quando = mutableListOf<Float>()
    private var ultimo: Inimigo? = null
    private var saltos = 0

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        while (saltos < maximo && idade >= saltos * intervalo) {
            val m = proximo(saltos, ultimo)
            if (m == null) {
                saltos = maximo
                duracao = min(duracao, idade + DEPOIS)
                break
            }
            if (teleporta) u.aoLadoDe(m)
            caminho += m.x to (m.y - 8f - m.altura)
            quando += idade
            aoSaltar(m, saltos)
            ultimo = m
            saltos++
        }
        if (teleporta && saltos < maximo) u.heroi.invulneravel = max(u.heroi.invulneravel, 0.15f)
        if (idade >= duracao) acabou = true
    }

    companion object {
        const val DEPOIS = 0.3f
    }
}

/**
 * Um canal que dura [duracao] s, num leque de [abertura] × [raio] em volta do herói que segue o alvo (ou a mira
 * do jogador), agindo a cada [tique] s: a tempestade de maça, a saraivada, a labareda.
 */
class CanalDaUlt internal constructor(
    angulo: Float,
    val abertura: Float,
    val raio: Float,
    duracao: Float,
    private val tique: Float,
    /** O passo do herói enquanto o canal dura (1: normal). */
    val passoDoHeroi: Float,
    visual: Visual,
    elemento: Elemento,
    alvo: Inimigo?,
    private val aoTique: (CanalDaUlt) -> Unit,
) : PecaDaUlt(visual, elemento, duracao) {
    var angulo = angulo
        internal set
    var alvo = alvo
        internal set

    /** O jogador mirou: o canal para de seguir o alvo. */
    internal var mirado = false
    private val vezes = (duracao / tique).roundToInt()
    private var feitas = 0

    override fun passo(u: UltsDoHeroi, dt: Float) {
        val h = u.heroi
        val m = alvo?.takeIf { it.vivo } ?: u.batalha.alvo
        alvo = m
        if (m != null && !mirado) angulo = anguloNoChao(h.x, h.y, m.x, m.y)
        h.esquerda = cos(angulo) < 0f
        while (feitas < vezes && idade >= feitas * tique - 0.0001f) {
            feitas++
            aoTique(this)
        }
        idade += dt
        if (idade >= duracao) acabou = true
    }
}

/** Uma marca num monstro que dura um tempo (o olho, as correntes, o punhal cravado). */
class MarcaNoMonstro internal constructor(
    val monstro: Inimigo,
    duracao: Float,
    visual: Visual,
    elemento: Elemento,
    private val aoAcabar: (() -> Unit)? = null,
) : PecaDaUlt(visual, elemento, duracao) {
    /** Onde ele estava da última vez que esteve vivo. */
    var x = monstro.x
        private set
    var y = monstro.y
        private set

    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        if (monstro.vivo) {
            x = monstro.x
            y = monstro.y
        }
        if (idade >= duracao) {
            acabou = true
            aoAcabar?.invoke()
        }
    }
}

/** Uma ação marcada para daqui a [atraso] s (os golpes da ceifa tripla, as flechas do abate). Não aparece. */
internal class AgendaDaUlt(atraso: Float, private val acao: () -> Unit) : PecaDaUlt(Visual.LUZ, Elemento.FISICO, atraso) {
    override fun passo(u: UltsDoHeroi, dt: Float) {
        idade += dt
        if (idade >= duracao) {
            acabou = true
            acao()
        }
    }
}

// ---- Os efeitos da ult que só aparecem ----------------------------------------------------------------

/** O clarão da ult: o mundo inteiro pisca na cor do elemento. */
class ClaraoDaUlt internal constructor(x: Float, y: Float, val elemento: Elemento, val forte: Boolean) :
    Efeito(x, y, if (forte) 0.22f else 0.12f)

/** O acerto da ult num monstro: o estouro na cor do elemento. */
class AcertoDaUlt internal constructor(x: Float, y: Float, val elemento: Elemento, val grande: Boolean) :
    Efeito(x, y, if (grande) 0.3f else 0.2f)

/** O que fica no chão depois da ult: a cratera, a geada, a luz, a lava, a marca do corte. */
class RestoDaUlt internal constructor(
    x: Float,
    y: Float,
    val raio: Float,
    val elemento: Elemento,
    val visual: Visual,
    val angulo: Float = 0f,
    val abertura: Float = DUAS_PI,
    val comprimento: Float = 0f,
    duracao: Float = RESTO,
) : Efeito(x, y, duracao)

/**
 * O impacto da ult: o instante em que ela pega de verdade (a onda que abre, a queda que cai, a zona que estoura,
 * a faixa que corre, o golpe que acerta). Por [IMPACTO] s, a forma inteira se enche de luz na tela; a onda de
 * choque e o que voa duram até o fim do efeito.
 *
 * A forma: com [comprimento], uma faixa de [largura] no [angulo], que enche atrás da ponta (a [velocidade] px/s;
 * 0, de uma vez); senão, um círculo de [raio] (ou o leque de [abertura] virado para o [angulo]). [forte] é o
 * impacto principal da ult; os golpes miúdos (cada flecha, cada corte da dança) não são fortes.
 */
class ImpactoDaUlt internal constructor(
    x: Float,
    y: Float,
    val raio: Float,
    val elemento: Elemento,
    val visual: Visual,
    val forte: Boolean = true,
    val angulo: Float = 0f,
    val abertura: Float = DUAS_PI,
    val comprimento: Float = 0f,
    val largura: Float = 0f,
    val velocidade: Float = 0f,
) : Efeito(x, y, DEPOIS_DO_IMPACTO + (if (velocidade > 0f) comprimento / velocidade else 0f)) {
    /** Segundos até a ponta da faixa chegar ao fim (0 nas outras formas). */
    val corre: Float get() = if (velocidade > 0f) comprimento / velocidade else 0f
}

/** Um ponto do rastro de luz do bordão. */
class PontoDaTrilha(val x: Float, val y: Float) {
    var idade = 0f
        internal set
}

private const val DUAS_PI = (2.0 * PI).toFloat()
private const val GRAU = (PI / 180.0).toFloat()

/** Segundos que o resto da ult fica no chão. */
const val RESTO = 1.4f

/** Segundos em que a forma da ult fica cheia de luz no impacto; [DEPOIS_DO_IMPACTO], até o que voa cair. */
const val IMPACTO = 0.22f
const val DEPOIS_DO_IMPACTO = 0.5f

/** Segundos que a cratera do meteoro fica no chão. */
const val CRATERA = 4f

/** A distância no chão (sem o achatamento) de ([x0], [y0]) até ([x1], [y1]). */
internal fun distanciaNoChao(x0: Float, y0: Float, x1: Float, y1: Float): Float {
    val dx = x1 - x0
    val dy = (y1 - y0) / Aviso.ACHATAMENTO
    return sqrt(dx * dx + dy * dy)
}

/** O ângulo no chão de ([x0], [y0]) para ([x1], [y1]). */
internal fun anguloNoChao(x0: Float, y0: Float, x1: Float, y1: Float): Float =
    atan2((y1 - y0) / Aviso.ACHATAMENTO, x1 - x0)

// ---- A ult do herói ----------------------------------------------------------------------------------

/**
 * A ult do herói na luta: a carga (a mira, o alvo e quem vai ser pego), o disparo de cada arma e as partes que
 * duram (as ondas, as faixas, as quedas, as zonas, os reforços).
 */
internal class UltsDoHeroi(internal val batalha: Batalha) {
    private val b get() = batalha
    val heroi: Lutador get() = b.heroi
    private val h get() = b.heroi

    /** A arma da ult: a do herói ou, sem ela, a básica do tipo. */
    val arma: Arma = b.heroi.arma ?: Arma.entries.first { it.tipo == b.heroi.tipo && it != Arma.FORCADO }
    val ult: Ult = Habilidades.ultDa(arma)
    val forma: FormaDaUlt get() = ult.forma

    // ---- A carga -----------------------------------------------------------------------------------

    /** Segundos que faltam para a ult sair (0 fora da carga). */
    var falta = 0f
        private set

    /** Segundos desde que a carga começou. */
    var carga = 0f
        private set

    /** Segundos de carga até agora, contando o que ainda falta (a carga cresce quando o jogador mira). */
    var cargaTotal = 0f
        private set

    /** A mira: o ângulo no chão, em radianos. */
    var angulo = 0f
        private set

    /** O monstro da mira (nas de ponto e de alvo). */
    var alvo: Inimigo? = null
        private set

    /** O centro das de ponto. */
    var pontoX = 0f
        private set
    var pontoY = 0f
        private set

    /** Os monstros que a ult vai pegar com a mira de agora. */
    var pegos: List<Inimigo> = emptyList()
        private set

    /** O jogador mexeu na mira. */
    var mirou = false
        private set

    val carregando: Boolean get() = falta > 0f

    /** No relógio da luta ([Batalha.relogio], que anda na carga): quando a última carga começou e quando a ult saiu. */
    var comecouEm = -9f
        private set
    var soltouEm = -9f
        private set

    // ---- O que dura -----------------------------------------------------------------------------

    val pecas = mutableListOf<PecaDaUlt>()
    private val novas = mutableListOf<PecaDaUlt>()
    private val reforcos = FloatArray(Reforco.entries.size)
    val trilha = mutableListOf<PontoDaTrilha>()

    /** O dano que o bastião segurou. */
    private var bloqueado = 0f

    /** Onde a pérola está, em volta do herói (radianos), e quando ela pode tocar cada monstro de novo. */
    var anguloDaPerola = 0f
        private set
    private val toquesDaPerola = mutableMapOf<Inimigo, Float>()
    val perolaX: Float get() = h.x + cos(anguloDaPerola) * ORBITA_DA_PEROLA
    val perolaY: Float get() = h.y + sin(anguloDaPerola) * ORBITA_DA_PEROLA * Aviso.ACHATAMENTO
    private var tiqueDoReforco = 0f
    private var tiqueDosCorvos = 0f
    private var tiqueDaTrilha = 0f

    /** O corvo que bateu por último e onde (para o desenho do mergulho). */
    var corvoEm: Inimigo? = null
        private set
    var corvoHa = 9f
        private set

    /** A primeira pancada da ult para a luta um instante; as outras, não. */
    private var parou = false

    fun tem(r: Reforco) = reforcos[r.ordinal] > 0f
    fun falta(r: Reforco) = reforcos[r.ordinal]

    /** A altura do herói no salto da ult, em pixels (0 no chão). */
    val alturaDoHeroi: Float get() = pecas.firstNotNullOfOrNull { (it as? SaltoDaUlt)?.alturaAgora } ?: 0f

    /** O herói está preso à ult (saltando, correndo, dançando entre os alvos, golpeando de perto). */
    val ocupado: Boolean get() = pecas.any {
        it is SaltoDaUlt || (it is CorridaDaUlt && !it.chegou) || (it is CadeiaDaUlt && it.teleporta) || it is GolpesDaUlt
    }

    /** Um canal está aberto: o herói não dá golpes normais. */
    val canalizando: Boolean get() = pecas.any { it is CanalDaUlt || (it is ZonaDaUlt && it.noHeroi && it.visual != Visual.SUPERNOVA) }

    /** O passo do herói agora (os canais e a supernova o deixam lento). */
    val passoDoHeroi: Float get() {
        var p = 1f
        for (c in pecas) {
            if (c is CanalDaUlt) p = min(p, c.passoDoHeroi)
            if (c is ZonaDaUlt && c.visual == Visual.SUPERNOVA) p = min(p, 0.5f)
        }
        return p
    }

    /** Quantas vezes mais rápido ele bate (a fúria imortal e o frenesi). */
    val rapidez: Float get() = if (tem(Reforco.FURIA_IMORTAL) || tem(Reforco.FRENESI)) 2f else 1f

    /** O herói sumiu (as facas): fica apagado. */
    val sumido: Boolean get() = tem(Reforco.SUMIDO)

    // ---- As contas de forma -------------------------------------------------------------------------

    /** Os monstros que a ult pode pegar: vivos, na zona e com o corpo a até [FormaDaUlt.MAIS_LONGE] do herói. */
    fun vivos(): List<Inimigo> = b.inimigos.filter {
        it.vivo && b.distanciaNaZona(it.x, it.y) <= b.zonaRaio + it.raio &&
            distanciaNoChao(h.x, h.y, it.x, it.y) <= FormaDaUlt.MAIS_LONGE + it.raio
    }

    /** Quanto dá para ir de ([x], [y]) no [angulo] (no chão) até a borda da zona. */
    fun ateABorda(x: Float, y: Float, angulo: Float): Float {
        val px = x - b.zonaX
        val py = (y - b.zonaY) / Aviso.ACHATAMENTO
        val ux = cos(angulo)
        val uy = sin(angulo)
        val meio = px * ux + py * uy
        val c = px * px + py * py - b.zonaRaio * b.zonaRaio
        val disc = meio * meio - c
        if (disc <= 0f) return 0f
        return max(0f, -meio + sqrt(disc))
    }

    /** As ults feitas de várias faixas num leque: os ângulos (em volta da mira), o comprimento e a largura. */
    class Faixas(val angulos: List<Float>, val comprimento: Float, val largura: Float)

    val faixas: Faixas? = when (arma) {
        Arma.SABRE_CRESCENTE -> Faixas(listOf(-15f, 0f, 15f).map { it * GRAU }, 110f, 16f)
        Arma.MACHADO_DE_OBSIDIANA -> Faixas(listOf(-15f, 0f, 15f).map { it * GRAU }, 80f, 10f)
        Arma.ARCO_CRESCENTE -> Faixas(listOf(-20f, -10f, 0f, 10f, 20f).map { it * GRAU }, 110f, 8f)
        Arma.PUNHAL_E_FACAS -> Faixas((0 until 12).map { it * 30f * GRAU }, 50f, 12f)
        else -> null
    }

    /** Se [m] está em alguma das [faixas], com a mira no [a]. */
    private fun nasFaixas(m: Inimigo, fx: Faixas, a: Float) =
        fx.angulos.any { naFaixa(m, h.x, h.y, a + it, min(fx.comprimento, ateABorda(h.x, h.y, a + it)), fx.largura) != null }

    /** Se [m] está no círculo (achatado) de centro ([cx], [cy]). */
    fun noCirculo(m: Inimigo, cx: Float, cy: Float, raio: Float) = distanciaNoChao(cx, cy, m.x, m.y) <= raio + m.raio

    /** Se [m] está na onda de raio [r] e no leque de [abertura] virado para [angulo]. */
    fun naOnda(m: Inimigo, cx: Float, cy: Float, r: Float, angulo: Float, abertura: Float): Boolean {
        val d = distanciaNoChao(cx, cy, m.x, m.y)
        if (d > r + m.raio) return false
        if (abertura >= DUAS_PI - 0.01f || d < m.raio + 2f) return true
        val folga = asin(min(1f, m.raio / d))
        return abs(diferencaDeAngulo(anguloNoChao(cx, cy, m.x, m.y), angulo)) <= abertura / 2f + folga
    }

    /** Quanto [m] está adiante na faixa (no chão), ou null se ele está fora dela. */
    fun naFaixa(m: Inimigo, x0: Float, y0: Float, angulo: Float, comprimento: Float, largura: Float): Float? {
        val dx = m.x - x0
        val dy = (m.y - y0) / Aviso.ACHATAMENTO
        val ao = dx * cos(angulo) + dy * sin(angulo)
        val lado = -dx * sin(angulo) + dy * cos(angulo)
        if (ao < -m.raio || ao > comprimento + m.raio) return null
        if (abs(lado) > largura / 2f + m.raio) return null
        return ao
    }

    /** O ângulo da frente do herói, no chão. */
    private fun frente(): Float = if (h.esquerda) PI.toFloat() else 0f

    // ---- A carga e a mira ---------------------------------------------------------------------------

    /** A carga começa: a mira vai no alvo (ou na frente), e a luta para. */
    fun comecar(duracao: Float) {
        comecouEm = b.relogio
        carga = 0f
        falta = duracao
        cargaTotal = duracao
        mirou = false
        mirarSozinho()
    }

    /** A mira de sempre: o alvo de agora (A), a frente (F) ou o herói (H). */
    private fun mirarSozinho() {
        val m = b.alvo
        angulo = when (ult.mira) {
            Mira.HEROI -> frente()
            Mira.ALVO -> if (m != null) anguloNoChao(h.x, h.y, m.x, m.y) else frente()
            // O voo foge do monstro mais perto.
            Mira.FRENTE -> maisPerto(h.x, h.y)?.let { anguloNoChao(it.x, it.y, h.x, h.y) } ?: frente()
        }
        alvo = when (val f = forma) {
            is FormaDaUlt.NoPonto -> if (ult.mira == Mira.ALVO) m else null
            is FormaDaUlt.Alvo -> m?.takeIf { aoAlcance(it, f) } ?: vivos().filter { aoAlcance(it, f) }
                .minByOrNull { distanciaNoChao(h.x, h.y, it.x, it.y) }
            else -> null
        }
        alvo?.let { angulo = anguloNoChao(h.x, h.y, it.x, it.y) }
        if (forma is FormaDaUlt.Cone || forma is FormaDaUlt.Linha || forma is FormaDaUlt.Investida) angulo = corrigir(angulo)
        pontoNoAngulo(null)
        atualizar()
    }

    private fun aoAlcance(m: Inimigo, f: FormaDaUlt.Alvo) =
        distanciaNoChao(h.x, h.y, m.x, m.y) <= max(f.ate, f.salta) + m.raio

    private fun maisPerto(x: Float, y: Float): Inimigo? = vivos().minByOrNull { distanciaNoChao(x, y, it.x, it.y) }

    /**
     * O ponto das de ponto: o alvo, se ele está ao alcance; senão, na direção da mira, a [fracao] do alcance (ou
     * na distância do alvo, sem passar do alcance). Nunca fora da zona.
     */
    private fun pontoNoAngulo(fracao: Float?) {
        val f = forma as? FormaDaUlt.NoPonto ?: return
        val m = alvo
        val d = when {
            fracao != null -> f.ate * fracao.coerceIn(0f, 1f)
            m != null -> min(f.ate, distanciaNoChao(h.x, h.y, m.x, m.y))
            ult.mira == Mira.FRENTE -> f.ate
            else -> f.ate * 0.6f
        }
        var x = h.x + cos(angulo) * d
        var y = h.y + sin(angulo) * d * Aviso.ACHATAMENTO
        // Dentro da zona: a borda puxa o ponto para dentro.
        val longe = b.distanciaNaZona(x, y)
        if (longe > b.zonaRaio) {
            val k = b.zonaRaio / longe
            x = b.zonaX + (x - b.zonaX) * k
            y = b.zonaY + (y - b.zonaY) * k
        }
        pontoX = x
        pontoY = y
    }

    /**
     * A mira esperta: se não há monstro na forma no [a], mas há um a até 20° dele (e ao alcance), vira para ele.
     */
    private fun corrigir(a: Float): Float {
        if (preve(a, pontoX, pontoY, alvo).isNotEmpty()) return a
        val alcance = forma.alcance
        val perto = vivos().filter { distanciaNoChao(h.x, h.y, it.x, it.y) <= alcance + it.raio }
            .map { it to diferencaDeAngulo(anguloNoChao(h.x, h.y, it.x, it.y), a) }
            .filter { abs(it.second) <= CORRECAO }
            .minByOrNull { abs(it.second) } ?: return a
        return a + perto.second
    }

    /** O jogador mexeu na mira durante a carga: o ângulo, a distância (nas de ponto, de 0 a 1) ou o monstro. */
    fun mirar(angulo: Float?, distancia: Float?, monstro: Inimigo?) {
        if (!carregando) {
            // Depois de sair, a mira ainda vira os canais (a labareda e a saraivada seguem a coroa).
            if (angulo != null) {
                for (c in pecas) if (c is CanalDaUlt) {
                    c.angulo = angulo
                    c.mirado = true
                }
            }
            return
        }
        when {
            monstro != null && monstro.vivo -> {
                alvo = monstro
                this.angulo = anguloNoChao(h.x, h.y, monstro.x, monstro.y)
                pontoNoAngulo(null)
            }
            angulo != null -> {
                val f = forma
                this.angulo = if (f is FormaDaUlt.Cone || f is FormaDaUlt.Linha || f is FormaDaUlt.Investida) corrigir(angulo) else angulo
                if (f is FormaDaUlt.NoPonto) {
                    alvo = null
                    pontoNoAngulo(distancia ?: 0.75f)
                }
                // Nas de alvo, a mira escolhe o monstro ao alcance mais perto dessa direção.
                if (f is FormaDaUlt.Alvo) {
                    vivos().filter { aoAlcance(it, f) }
                        .minByOrNull { abs(diferencaDeAngulo(anguloNoChao(h.x, h.y, it.x, it.y), angulo)) }
                        ?.let { alvo = it }
                }
            }
            else -> return
        }
        mirou = true
        // Mirando, a carga espera mais um pouco, até o máximo.
        val resta = (Batalha.CARGA_MAXIMA - carga).coerceAtLeast(0f)
        val quer = min(resta, max(falta, Batalha.JANELA_DA_MIRA))
        cargaTotal += quer - falta
        falta = quer
        atualizar()
    }

    /**
     * A coroa girou [passos] durante a carga: as de direção viram de 15° em 15°; as de ponto e alvo trocam o
     * monstro. Depois que a ult sai, ela vira os canais.
     */
    fun girar(passos: Int) {
        if (passos == 0) return
        if (!carregando) {
            for (c in pecas) if (c is CanalDaUlt) {
                c.angulo += passos * PASSO_DA_COROA
                c.mirado = true
            }
            return
        }
        when (forma) {
            is FormaDaUlt.Cone, is FormaDaUlt.Linha, is FormaDaUlt.Investida ->
                mirar(angulo + passos * PASSO_DA_COROA, null, null)
            is FormaDaUlt.NoPonto, is FormaDaUlt.Alvo -> {
                val lista = vivos().sortedBy { anguloNoChao(h.x, h.y, it.x, it.y) }
                if (lista.isEmpty()) return
                val i = lista.indexOf(alvo).let { if (it < 0) 0 else it }
                mirar(null, null, lista[(i + passos).mod(lista.size)])
            }
            else -> Unit
        }
    }

    /** Anda a carga [dt] s (com a luta parada). Devolve true quando é hora de soltar. */
    fun passoDaCarga(dt: Float): Boolean {
        carga += dt
        falta -= dt
        // Os monstros não andam na carga, mas o alvo pode ter morrido (o fogo do chão).
        if (alvo?.vivo == false) mirarSozinho()
        return falta <= Batalha.SOBRA
    }

    /** Solta agora (o segundo toque na ult). */
    fun soltarAgora() {
        if (carregando) falta = 0f
    }

    /** Cancela a carga (o dedo voltou ao botão): nada sai. */
    fun cancelar() {
        falta = 0f
        carga = 0f
        pegos = emptyList()
    }

    private fun atualizar() {
        pegos = preve(angulo, pontoX, pontoY, alvo)
    }

    /** Quem a ult pegaria com essa mira. */
    private fun preve(a: Float, px: Float, py: Float, m: Inimigo?): List<Inimigo> {
        val todos = vivos()
        faixas?.let { fx -> return todos.filter { nasFaixas(it, fx, a) } }
        return when (val f = forma) {
            is FormaDaUlt.NoHeroi -> {
                val dentro = todos.filter { noCirculo(it, h.x, h.y, f.raio) }.sortedBy { distanciaNoChao(h.x, h.y, it.x, it.y) }
                when (arma) {
                    Arma.RAPIEIRA_DO_CORSARIO -> dentro.take(6)
                    Arma.GRIMORIO_ACORRENTADO -> dentro.take(5)
                    else -> dentro
                }
            }
            is FormaDaUlt.NoPonto -> {
                val raio = if (arma == Arma.GRIMORIO_DO_ECLIPSE) ABISMO_PUXA else f.raio
                todos.filter { noCirculo(it, px, py, raio) }
            }
            is FormaDaUlt.Cone -> todos.filter { naOnda(it, h.x, h.y, f.raio, a, f.abertura * GRAU) }
            is FormaDaUlt.Linha -> {
                val comprimento = min(f.comprimento, ateABorda(h.x, h.y, a))
                val na = todos.mapNotNull { o -> naFaixa(o, h.x, h.y, a, comprimento, f.largura)?.let { o to it } }.sortedBy { it.second }
                if (arma == Arma.ARCO_RECURVO || arma == Arma.BESTA_MANDIBULA) na.take(1).map { it.first } else na.map { it.first }
            }
            is FormaDaUlt.Investida -> {
                val comprimento = min(f.comprimento, ateABorda(h.x, h.y, a) - 2f)
                todos.filter { naFaixa(it, h.x, h.y, a, comprimento, f.largura) != null }
            }
            is FormaDaUlt.Alvo -> {
                val alvo = m?.takeIf { it.vivo && aoAlcance(it, f) } ?: return emptyList()
                when (arma) {
                    Arma.BESTA_LEVE -> listOf(alvo) + vizinhos(alvo, todos, 40f, 2)
                    Arma.PUNHAIS_DE_OBSIDIANA -> listOf(alvo) + todos.filter { it !== alvo && noCirculo(it, alvo.x, alvo.y, 32f) }
                    Arma.ARCO_DOS_RAIOS -> corrente(alvo, todos)
                    else -> listOf(alvo)
                }
            }
            FormaDaUlt.Reforco -> emptyList()
        }
    }

    private fun vizinhos(m: Inimigo, todos: List<Inimigo>, ate: Float, quantos: Int) =
        todos.filter { it !== m && distanciaNoChao(m.x, m.y, it.x, it.y) <= ate + it.raio }
            .sortedBy { distanciaNoChao(m.x, m.y, it.x, it.y) }.take(quantos)

    /** A corrente do arco dos raios: do primeiro, salta para o mais perto que ainda não pegou, a até 60 px. */
    private fun corrente(primeiro: Inimigo, todos: List<Inimigo>): List<Inimigo> {
        val lista = mutableListOf(primeiro)
        while (lista.size < CORRENTE) {
            val u = lista.last()
            val o = todos.filter { it !in lista && distanciaNoChao(u.x, u.y, it.x, it.y) <= SALTO_DO_RAIO + it.raio }
                .minByOrNull { distanciaNoChao(u.x, u.y, it.x, it.y) } ?: break
            lista += o
        }
        return lista
    }

    /** As de alvo só começam com um monstro ao alcance (senão a energia ficaria perdida no ar). */
    fun podeComecar(): Boolean {
        val f = forma as? FormaDaUlt.Alvo ?: return true
        return vivos().any { aoAlcance(it, f) }
    }

    /** Se vale soltar agora: as de alvo, com 1 monstro na mira; as outras, com 2 (ou todos os que restam). */
    fun valeAPena(): Boolean {
        val vivos = b.inimigos.count { it.vivo }
        if (vivos == 0 || !podeComecar()) return false
        val precisa = if (forma is FormaDaUlt.Alvo) 1 else min(2, vivos)
        return quantosPegaria() >= precisa
    }

    /** Quantos monstros a ult pegaria agora, com a mira sozinha (o Piloto decide por isso). */
    fun quantosPegaria(): Int {
        if (forma == FormaDaUlt.Reforco) return vivos().count { distanciaNoChao(h.x, h.y, it.x, it.y) <= 48f + it.raio }
        val a0 = angulo
        val m0 = alvo
        val px = pontoX
        val py = pontoY
        val p0 = pegos
        mirarSozinho()
        val n = pegos.size
        angulo = a0
        alvo = m0
        pontoX = px
        pontoY = py
        pegos = p0
        return n
    }

    // ---- O disparo ----------------------------------------------------------------------------------

    /** A carga acabou: a ult sai, com a forma e a mira de agora. */
    fun soltar() {
        soltouEm = b.relogio
        falta = 0f
        parou = false
        if (alvo?.vivo == false) mirarSozinho()
        if (ult.mira != Mira.HEROI) h.esquerda = cos(angulo) < 0f
        h.invulneravel = max(h.invulneravel, 0.4f)
        b.tremer(3f, 0.35f)
        b.efeitos += ClaraoDaUlt(h.x, h.y, ult.elemento, forte = true)
        soltarDaArma()
        pegos = emptyList()
    }

    @Suppress("CyclomaticComplexMethod", "LongMethod")
    private fun soltarDaArma() {
        val a = angulo
        val px = pontoX
        val py = pontoY
        val hx = h.x
        val hy = h.y
        val e = ult.elemento
        when (arma) {
            Arma.FORCADO -> onda(hx, hy, 40f, Visual.GIRO) { m -> empurrar(m, hx, hy, 40f, bater(m, 150f)) }

            // Espadachim
            Arma.ESPADA_DA_VANGUARDA -> reforcar(Reforco.RIPOSTA, 4f)
            Arma.ESPADA_LONGA -> onda(hx, hy, 56f, Visual.CORTE, a, 180f * GRAU, 0.2f) { m -> bater(m, 300f) }
            Arma.SABRE_CRESCENTE -> leque(a, 330f, Visual.MEIA_LUA) { m -> bater(m, 180f) }
            Arma.FLAMBERGA_SOLAR -> onda(hx, hy, 44f, Visual.COLUNA, duracao = 0.28f) { m ->
                bater(m, 350f)
                if (m.especie.demonio) b.golpes.queimar(m, 5f)
            }
            Arma.PRESA_DE_DRAGAO -> perto { m ->
                golpes(m, 2, 0.18f, Visual.MORDIDA) { o, _ -> bater(o, 200f) }
                ferida(m, FORTE, 8f, TipoDeNumero.SANGRAMENTO)
            }
            Arma.RAPIEIRA_DO_CORSARIO -> {
                val lista = vivos().filter { noCirculo(it, hx, hy, 56f) }.sortedBy { distanciaNoChao(hx, hy, it.x, it.y) }.take(6)
                cadeia(lista.size, 0.2f, true, Visual.DANCA, { i, _ -> lista.getOrNull(i)?.takeIf { it.vivo } }) { m, _ -> bater(m, 80f) }
            }
            Arma.LAMINA_DE_OBSIDIANA -> onda(hx, hy, 40f, Visual.LAVA) { m ->
                bater(m, 280f)
                ferida(m, FORTE, 6f, TipoDeNumero.FOGO)
            }

            // Lanceiro
            Arma.LANCA_DE_JAVALI -> corrida(a, 110f, 16f, 340f, Visual.INVESTIDA) { m -> empurrar(m, h.x, h.y, 24f, bater(m, 250f)) }
            Arma.LANCA_DE_GUERRA -> {
                var primeiro = true
                faixa(hx, hy, a, 150f, 10f, 520f, Visual.LANCA_DE_LUZ) { m, _ ->
                    bater(m, if (primeiro) 400f else 200f)
                    primeiro = false
                }
            }
            Arma.GLAIVE_LUNAR -> zona(hx, hy, 32f, 3f, 0.5f, Visual.RODA_DA_LUA, noHeroi = true, impacto = true) { z ->
                for (m in vivos()) if (z.dentro(this, m)) {
                    bater(m, 90f)
                    puxar(m, z.x, z.y, 10f)
                }
            }
            Arma.LANCA_DOS_RAIOS -> queda(px, py, 34f, 0.4f, Visual.RAIO) {
                onda(px, py, 34f, Visual.TROVAO, duracao = 0.14f) { m ->
                    bater(m, 300f)
                    atordoar(m, 2f)
                }
            }
            Arma.LANCA_DRAGAO -> salto(px, py, 0.8f, 40f, Visual.SALTO) {
                onda(h.x, h.y, 36f, Visual.EXPLOSAO) { m ->
                    bater(m, 350f)
                    b.golpes.queimar(m, 3f)
                }
            }
            Arma.TRIDENTE_DAS_MARES -> faixa(hx, hy, a, 100f, 16f, 240f, Visual.MAREMOTO) { m, _ ->
                val d = bater(m, 250f)
                if (m.vivo) {
                    empurrarPara(m, a, 24f, d)
                    m.lento = max(m.lento, 4f)
                    m.encharcado = Batalha.ENCHARCADO
                    m.queimando = 0f
                    m.queimaDaArma = 0f
                }
            }
            Arma.ALABARDA -> for (i in 0..2) depois(i * 0.4f) {
                val cx = h.x
                val cy = h.y
                onda(cx, cy, 34f, Visual.CEIFA, duracao = 0.16f) { m ->
                    bater(m, 150f)
                    if (i == 2) atordoar(m, 1.5f)
                }
            }

            // Guerreiro
            Arma.MACHADO_BARBADO -> perto { m ->
                golpes(m, 1, 0f, Visual.MACHADADA) { o, _ ->
                    bater(o, 400f)
                    atordoar(o, 2f)
                }
            }
            Arma.MACHADO_DE_BATALHA -> reforcar(Reforco.FURIA_IMORTAL, 6f)
            Arma.MACHADO_DAS_DUAS_LUAS -> faixa(hx, hy, a, 90f, 12f, 260f, Visual.MACHADO, volta = true) { m, _ -> bater(m, 200f) }
            Arma.MACHADO_DO_SOL -> reforcar(Reforco.FURIA_DO_SOL, 8f)
            Arma.MACHADO_SERRILHADO -> perto { m ->
                golpes(m, 5, 0.2f, Visual.RETALHO) { o, _ -> bater(o, 80f) }
                ferida(m, FORTE, 8f, TipoDeNumero.SANGRAMENTO)
            }
            Arma.MACHADO_DE_OBSIDIANA -> {
                val fx = faixas ?: return
                leque(a, 400f, Visual.FENDA) { m ->
                    bater(m, 250f)
                    b.golpes.queimar(m, 3f)
                }
                // As fendas ficam acesas 2 s: quem pisa nelas queima.
                depois(fx.comprimento / 400f) {
                    for (k in fx.angulos) {
                        val ak = a + k
                        val comprimento = min(fx.comprimento, ateABorda(hx, hy, ak))
                        zona(hx, hy, fx.largura / 2f, 2f, 0.5f, Visual.FENDA_ACESA, angulo = ak, comprimento = comprimento) { z ->
                            for (m in vivos()) if (z.dentro(this, m)) b.golpes.queimar(m, 1f)
                        }
                    }
                }
            }
            Arma.MACHADO_DO_BOSQUE -> onda(hx, hy, 40f, Visual.RAIZES) { m ->
                val d = bater(m, 200f)
                b.golpes.prender(m, 2f)
                drenar(d, 0.3f)
            }

            // Guardião
            Arma.MACA_E_BROQUEL -> {
                reforcar(Reforco.GUARDA, 2f)
                canal(a, 90f, 30f, 2f, 2f / 6f, 0.5f, Visual.TEMPESTADE_DE_MACA) { c ->
                    for (m in vivos()) if (naOnda(m, h.x, h.y, c.raio, c.angulo, c.abertura * GRAU)) bater(m, 70f)
                }
            }
            Arma.MARTELO_E_ESCUDO_PIPA -> {
                bloqueado = 0f
                reforcar(Reforco.BASTIAO, 4f)
            }
            Arma.MARTELO_E_PAVES_LUNAR -> {
                reforcar(Reforco.MURALHA, 5f)
                escudo(0.5f, 5f)
            }
            Arma.MALHO_E_ESCUDO_DO_SOL -> reforcar(Reforco.SOL_INVICTO, 6f)
            Arma.MARTELO_E_ESCUDO_DE_ESCAMAS -> reforcar(Reforco.ESPELHO, 6f)
            Arma.MALHO_E_ESCUDO_DE_OBSIDIANA -> salto(px, py, 0.45f, 18f, Visual.SALTO) {
                val cx = h.x
                val cy = h.y
                onda(cx, cy, 40f, Visual.EXPLOSAO) { m ->
                    bater(m, 300f)
                    atordoar(m, 2f)
                }
                zona(cx, cy, 40f, 4f, 0.5f, Visual.BRASA) { z ->
                    for (m in vivos()) if (z.dentro(this, m)) b.golpes.queimar(m, 1f)
                }
            }
            Arma.MARTELO_DE_RAIZ_E_ESCUDO_DE_CASCA -> {
                reforcar(Reforco.CASCA, 8f)
                escudo(0.4f, 8f)
            }

            // Arqueiro
            Arma.ARCO_DE_CACA -> {
                val m = alvo ?: return
                for (i in 0..2) depois(i * 0.3f) { projetil(m, Visual.FLECHA, 340f) { o -> o?.let { bater(it, 200f) } } }
            }
            Arma.ARCO_RECURVO -> faixa(hx, hy, a, 150f, 8f, 600f, Visual.FLECHA, paraNoPrimeiro = true) { m, ao ->
                // 100% e mais 100% a cada 30 px que a flecha andou, até 500%.
                bater(m, min(500f, 100f + 100f * floor(max(0f, ao) / 30f)))
            }
            Arma.ARCO_CRESCENTE -> leque(a, 420f, Visual.FLECHA_DE_LUAR) { m -> bater(m, 150f) }
            Arma.ARCO_DOS_RAIOS -> {
                val primeiro = alvo ?: return
                val todos = vivos()
                val lista = corrente(primeiro, todos)
                cadeia(lista.size, 0.07f, false, Visual.CORRENTE_DE_RAIO, { i, _ -> lista.getOrNull(i)?.takeIf { it.vivo } }) { m, _ ->
                    bater(m, 200f)
                }
            }
            Arma.ARCO_DE_OSSO_DE_DRAGAO -> reforcar(Reforco.MIRA_DO_DRAGAO, 6f)
            Arma.ARCO_ELFICO -> faixa(hx, hy, a, 150f, 12f, 800f, Visual.FLECHA_ESTELAR) { m, _ -> bater(m, 350f) }
            Arma.ARCO_DE_CHIFRE -> projetil(null, Visual.FLECHA, 360f, px, py) {
                onda(px, py, 40f, Visual.ESTOURO) { m -> empurrar(m, px, py, 40f, bater(m, 250f)) }
            }

            // Caçador
            Arma.BESTA_LEVE -> {
                val m = alvo ?: return
                val lista = listOf(m) + vizinhos(m, vivos(), 40f, 2)
                for ((i, o) in lista.withIndex()) depois(i * 0.1f) { projetil(o, Visual.VIROTE, 420f) { x -> x?.let { bater(it, 180f) } } }
                // O coice: recua 30 px, para longe do alvo.
                corrida(anguloNoChao(m.x, m.y, hx, hy), 30f, 0f, 300f, Visual.RECUO) { }
            }
            Arma.BESTA_DE_CACA -> {
                val m = alvo ?: return
                b.golpes.marcar(m, 4f, 0.1f)
                for (i in 0..4) depois(i * 0.4f) { projetil(m, Visual.VIROTE, 420f) { o -> o?.let { bater(it, 90f) } } }
            }
            Arma.BESTA_DE_REPETICAO -> canal(a, 30f, 100f, 4f, 1f / 3f, 0.5f, Visual.SARAIVADA) { c ->
                val dentro = vivos().filter { naOnda(it, h.x, h.y, c.raio, c.angulo, c.abertura * GRAU) }
                val m = c.alvo?.takeIf { it in dentro } ?: dentro.randomOrNull(b.sorte)
                if (m != null) projetil(m, Visual.VIROTE, 450f) { o -> o?.let { bater(it, 60f) } }
            }
            Arma.BESTA_PESADA_DO_SOL -> queda(px, py, 44f, 0.6f, Visual.SOL_A_PINO) {
                onda(px, py, 44f, Visual.LUZ) { m ->
                    bater(m, 300f)
                    b.golpes.cegar(m, 2f)
                }
            }
            Arma.BESTA_MANDIBULA -> faixa(hx, hy, a, 110f, 10f, 480f, Visual.MANDIBULA, paraNoPrimeiro = true) { m, _ ->
                bater(m, 400f)
                b.golpes.prender(m, 4f)
            }
            Arma.BESTA_DE_MAO_DO_CORSARIO -> {
                val rola = distanciaNoChao(hx, hy, px, py) / 160f
                queda(px, py, 40f, rola + 0.5f, Visual.BARRIL, hx, hy) {
                    onda(px, py, 40f, Visual.EXPLOSAO) { m ->
                        bater(m, 350f)
                        atordoar(m, 1f, "CAIU!")
                    }
                }
            }
            Arma.BESTA_ARPAO -> faixa(hx, hy, a, 120f, 12f, 520f, Visual.ARPAO) { m, _ ->
                bater(m, 200f)
                if (m.vivo) {
                    puxar(m, h.x, h.y, distanciaNoChao(h.x, h.y, m.x, m.y))
                    atordoar(m, 1f)
                }
            }

            // Assassino
            Arma.PUNHAL_E_FACAS -> {
                leque(a, 300f, Visual.FACA) { m -> bater(m, 60f) }
                reforcar(Reforco.SUMIDO, 1f)
                h.invulneravel = max(h.invulneravel, 1f)
            }
            Arma.ADAGAS_GEMEAS -> cadeia(8, 0.2f, true, Visual.MIL_CORTES, { _, _ ->
                vivos().filter { noCirculo(it, hx, hy, 56f) }.randomOrNull(b.sorte)
            }) { m, _ -> bater(m, 40f) }
            Arma.KRIS_LUNARES -> perto { m ->
                golpes(m, 4, 0.15f, Visual.PICADA) { o, _ -> bater(o, 80f) }
                ferida(m, 50f, 6f, TipoDeNumero.VENENO, contagio = true)
            }
            Arma.ADAGAS_DO_SOL -> perto { m ->
                golpes(m, 5, 0.15f, Visual.AURORA) { o, _ ->
                    bater(o, 90f)
                    if (o.especie.demonio) atordoar(o, 0.3f)
                }
            }
            Arma.GARRAS_DE_DRAGAO -> reforcar(Reforco.FRENESI, 5f)
            Arma.PUNHAIS_DE_OBSIDIANA -> {
                val m = alvo ?: return
                projetil(m, Visual.PUNHAL, 400f) { o ->
                    val cravado = o ?: return@projetil
                    marca(cravado, 2f, Visual.CRAVADO) {
                        onda(cravado.x, cravado.y, 32f, Visual.EXPLOSAO) { x -> bater(x, 400f) }
                    }
                }
            }
            Arma.JAMBIYAS_DO_DESERTO -> {
                h.invulneravel = max(h.invulneravel, 3f)
                zona(hx, hy, 40f, 3f, 0.5f, Visual.AREIA, noHeroi = true, impacto = true) { z ->
                    for (m in vivos()) if (z.dentro(this, m)) {
                        b.golpes.cegar(m, 0.6f)
                        bater(m, 60f)
                    }
                }
            }

            // Mago Elemental
            Arma.CAJADO_DE_GALHO_VIVO -> queda(px, py, 44f, 0.25f, Visual.ESPINHOS) {
                onda(px, py, 44f, Visual.ESPINHOS) { m ->
                    bater(m, 250f)
                    b.golpes.prender(m, 2f)
                }
            }
            Arma.CAJADO_DOS_ELEMENTOS -> {
                queda(px, py, 40f, 0.2f, Visual.TRIADE_FOGO) {
                    onda(px, py, 40f, Visual.EXPLOSAO, elemento = Elemento.FOGO, duracao = 0.14f) { m ->
                        bater(m, 120f, Elemento.FOGO)
                        b.golpes.queimar(m, 2f)
                    }
                }
                queda(px, py, 40f, 0.45f, Visual.TRIADE_GELO) {
                    onda(px, py, 40f, Visual.INVERNO, elemento = Elemento.GELO, duracao = 0.14f) { m ->
                        bater(m, 120f, Elemento.GELO)
                        esfriar(m, 2f)
                    }
                }
                queda(px, py, 40f, 0.7f, Visual.TRIADE_RAIO) {
                    onda(px, py, 40f, Visual.TROVAO, elemento = Elemento.RAIO, duracao = 0.14f) { m ->
                        bater(m, 120f, Elemento.RAIO)
                        atordoar(m, 0.5f)
                    }
                }
            }
            Arma.CAJADO_DA_LUA -> {
                onda(hx, hy, 56f, Visual.INVERNO) { m ->
                    bater(m, 150f)
                    congelar(m, 2f)
                }
                zona(hx, hy, 56f, 3f, 0.25f, Visual.CHAO_GELADO) { z ->
                    for (m in vivos()) if (z.dentro(this, m)) m.lento = max(m.lento, 0.4f)
                }
            }
            Arma.CAJADO_DO_SOL -> zona(hx, hy, 52f, 1f, 9f, Visual.SUPERNOVA, noHeroi = true, aoAcabar = { z ->
                onda(z.x, z.y, 52f, Visual.EXPLOSAO, duracao = 0.26f) { m ->
                    bater(m, 350f)
                    b.golpes.queimar(m, 2f)
                }
            }) { }
            Arma.CAJADO_DO_DRAGAO -> canal(a, 60f, 60f, 3f, 0.25f, 0.4f, Visual.LABAREDA) { c ->
                for (m in vivos()) if (naOnda(m, h.x, h.y, c.raio, c.angulo, c.abertura * GRAU)) {
                    bater(m, 25f)
                    b.golpes.queimar(m, 2f)
                }
            }
            Arma.CAJADO_DE_CORAL -> zona(px, py, 40f, 3f, 0.25f, Visual.REDEMOINHO, impacto = true) { z ->
                for (m in vivos()) if (z.dentro(this, m)) {
                    bater(m, 20f)
                    puxar(m, z.x, z.y, 5f)
                }
            }
            Arma.CAJADO_DE_BRASA -> queda(px, py, 48f, 1.5f, Visual.METEORO) {
                onda(px, py, 48f, Visual.EXPLOSAO, duracao = 0.26f) { m ->
                    bater(m, 300f)
                    b.golpes.queimar(m, 2f)
                }
                b.efeitos += RestoDaUlt(px, py, 48f, e, Visual.METEORO, duracao = CRATERA)
                // O meteoro acende o trigo em volta.
                for (k in 0 until 8) {
                    val ak = k * 45f * GRAU
                    b.campo.fogo.acenderEm(px + cos(ak) * 24f, py + sin(ak) * 24f * Aviso.ACHATAMENTO)
                }
                b.campo.fogo.acenderEm(px, py)
            }

            // Clérigo
            Arma.BORDAO_DO_PEREGRINO -> {
                trilha.clear()
                reforcar(Reforco.TRILHA, 8f)
            }
            Arma.CETRO_DO_SOL_NASCENTE -> {
                onda(hx, hy, 44f, Visual.RAIAR) { m -> bater(m, 250f) }
                curar(0.25f)
            }
            Arma.CETRO_DA_PEROLA -> {
                anguloDaPerola = 0f
                reforcar(Reforco.PEROLA, 8f)
            }
            Arma.CETRO_DA_ESTRELA -> queda(px, py, 24f, 0.5f, Visual.ESTRELA) {
                onda(px, py, 24f, Visual.LUZ, duracao = 0.12f) { m ->
                    bater(m, 400f)
                    atordoar(m, 2f)
                }
            }
            Arma.CETRO_DAS_ASAS -> {
                curar(0.3f)
                salto(px, py, 0.6f, 30f, Visual.VOO) {
                    onda(h.x, h.y, 30f, Visual.LUZ) { m -> bater(m, 150f) }
                }
            }
            Arma.LANTERNA_SAGRADA -> onda(hx, hy, 52f, Visual.FAROL) { m ->
                // A lanterna não machuca: os demônios ficam tontos e marcados; os outros, cegos.
                if (m.especie.demonio) {
                    atordoar(m, 2f)
                    b.golpes.marcar(m, 6f, 0.5f)
                } else {
                    b.golpes.cegar(m, 2f)
                }
                b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, e, grande = false)
            }
            Arma.CETRO_DO_LOTUS -> {
                curar(1f)
                reforcar(Reforco.MILAGRE, 30f)
            }

            // Mago das Sombras
            Arma.LIVRO_DE_FIVELAS -> onda(hx, hy, 80f, Visual.PAGINAS, a, 90f * GRAU, 0.3f) { m ->
                m.fraco = max(m.fraco, 8f)
                b.golpes.marcar(m, 8f, 0.2f)
                b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, e, grande = false)
            }
            Arma.GRIMORIO_DO_OLHO -> {
                val m = alvo ?: return
                marca(m, 6f, Visual.OLHO)
                b.golpes.marcar(m, 6f, 0.4f)
                m.olhado = max(m.olhado, 6f)
                b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, e, grande = true)
            }
            Arma.GRIMORIO_ACORRENTADO -> {
                val lista = vivos().filter { noCirculo(it, hx, hy, 56f) }.sortedBy { distanciaNoChao(hx, hy, it.x, it.y) }.take(5)
                for (m in lista) {
                    marca(m, 3f, Visual.CORRENTES)
                    b.golpes.prender(m, 3f)
                    ferida(m, 80f, 3f, TipoDeNumero.FOGO)
                    b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, e, grande = false)
                }
            }
            Arma.GRIMORIO_DO_ECLIPSE -> zona(px, py, ABISMO_PUXA, 1f, 0.1f, Visual.ABISMO, aoAcabar = { z ->
                onda(z.x, z.y, 36f, Visual.ABISMO, duracao = 0.16f) { m -> drenar(bater(m, 280f), 0.3f) }
            }) { z ->
                for (m in vivos()) if (z.dentro(this, m)) puxar(m, z.x, z.y, 5f)
            }
            Arma.GRIMORIO_DE_ESCAMAS -> reforcar(Reforco.COURACA, 6f)
            Arma.GRIMORIO_DO_CORVO -> {
                tiqueDosCorvos = 0f
                reforcar(Reforco.CORVOS, 5f)
            }
            Arma.GRIMORIO_DE_RAIZES -> zona(px, py, 44f, 3f, 0.25f, Visual.JARDIM, impacto = true) { z ->
                for (m in vivos()) if (z.dentro(this, m)) {
                    b.golpes.prender(m, 0.35f)
                    drenar(bater(m, 15f), 0.3f)
                }
            }
        }
    }

    // ---- As peças -----------------------------------------------------------------------------------

    private fun juntar(p: PecaDaUlt) {
        novas += p
    }

    private fun onda(
        x: Float,
        y: Float,
        raio: Float,
        visual: Visual,
        angulo: Float = 0f,
        abertura: Float = DUAS_PI,
        duracao: Float = 0.22f,
        elemento: Elemento = ult.elemento,
        forte: Boolean = true,
        aoPegar: (Inimigo) -> Unit,
    ) {
        juntar(OndaDaUlt(x, y, raio, angulo, abertura, visual, elemento, duracao, aoPegar))
        b.efeitos += RestoDaUlt(x, y, raio, elemento, visual, angulo, abertura)
        b.efeitos += ImpactoDaUlt(x, y, raio, elemento, visual, forte, angulo, abertura)
    }

    /** O impacto miúdo de um golpe que acerta (cada flecha, cada corte da dança, cada mordida). */
    private fun impactoMiudo(m: Inimigo, raio: Float, visual: Visual) {
        b.efeitos += ImpactoDaUlt(m.x, m.y, raio, ult.elemento, visual, forte = false)
    }

    private fun faixa(
        x: Float,
        y: Float,
        angulo: Float,
        comprimento: Float,
        largura: Float,
        velocidade: Float,
        visual: Visual,
        paraNoPrimeiro: Boolean = false,
        volta: Boolean = false,
        fica: Float = 0f,
        aoPegar: (Inimigo, Float) -> Unit,
    ) {
        val ate = min(comprimento, ateABorda(x, y, angulo))
        if (ate < 4f) return
        if (paraNoPrimeiro) {
            juntar(
                FaixaDaUlt(x, y, angulo, ate, largura, velocidade, true, volta, visual, ult.elemento, fica) { m, ao ->
                    b.efeitos += ImpactoDaUlt(m.x, m.y, 18f, ult.elemento, visual)
                    aoPegar(m, ao)
                },
            )
            return
        }
        juntar(FaixaDaUlt(x, y, angulo, ate, largura, velocidade, false, volta, visual, ult.elemento, fica, aoPegar))
        b.efeitos += ImpactoDaUlt(
            x, y, 0f, ult.elemento, visual, angulo = angulo, comprimento = ate, largura = max(largura, 8f), velocidade = velocidade,
        )
    }

    /** As [faixas] da arma, saindo do herói em volta do [angulo]. */
    private fun leque(angulo: Float, velocidade: Float, visual: Visual, aoPegar: (Inimigo) -> Unit) {
        val fx = faixas ?: return
        for (k in fx.angulos) faixa(h.x, h.y, angulo + k, fx.comprimento, fx.largura, velocidade, visual) { m, _ -> aoPegar(m) }
    }

    private fun queda(x: Float, y: Float, raio: Float, atraso: Float, visual: Visual, deX: Float = x, deY: Float = y, aoCair: () -> Unit) {
        juntar(QuedaDaUlt(x, y, raio, atraso, visual, ult.elemento, deX, deY, aoCair))
    }

    private fun zona(
        x: Float,
        y: Float,
        raio: Float,
        duracao: Float,
        tique: Float,
        visual: Visual,
        noHeroi: Boolean = false,
        angulo: Float = 0f,
        comprimento: Float = 0f,
        impacto: Boolean = false,
        aoAcabar: ((ZonaDaUlt) -> Unit)? = null,
        aoTique: (ZonaDaUlt) -> Unit,
    ) {
        juntar(ZonaDaUlt(x, y, raio, duracao, tique, visual, ult.elemento, noHeroi, angulo, comprimento, aoAcabar, aoTique))
        if (impacto) b.efeitos += ImpactoDaUlt(x, y, raio, ult.elemento, visual)
    }

    private fun projetil(m: Inimigo?, visual: Visual, velocidade: Float, paraX: Float = 0f, paraY: Float = 0f, aoChegar: (Inimigo?) -> Unit) {
        val sai = h.y - 10f
        juntar(
            ProjetilDaUlt(h.x + if (h.esquerda) -6f else 6f, sai, m, paraX, paraY, velocidade, visual, ult.elemento) { o ->
                if (o != null) impactoMiudo(o, 12f, visual)
                aoChegar(o)
            },
        )
    }

    private fun golpes(m: Inimigo, vezes: Int, intervalo: Float, visual: Visual, aoGolpe: (Inimigo, Int) -> Unit) {
        h.esquerda = m.x < h.x
        // O golpe único (a machadada) estoura grande; os seguidos, cada um um pouco.
        val raio = if (vezes == 1) 26f else 14f
        juntar(
            GolpesDaUlt(m, vezes, intervalo, visual, ult.elemento) { o, i ->
                if (vezes == 1) b.efeitos += ImpactoDaUlt(o.x, o.y, raio, ult.elemento, visual) else impactoMiudo(o, raio, visual)
                aoGolpe(o, i)
            },
        )
    }

    private fun salto(x: Float, y: Float, duracao: Float, altura: Float, visual: Visual, aoPousar: () -> Unit) {
        val (px, py) = b.lugarSeguro(x, y) ?: (h.x to h.y)
        if (abs(px - h.x) > 0.5f) h.esquerda = px < h.x
        juntar(SaltoDaUlt(h.x, h.y, px, py, duracao, altura, visual, ult.elemento, aoPousar))
    }

    private fun corrida(angulo: Float, comprimento: Float, largura: Float, velocidade: Float, visual: Visual, aoPassar: (Inimigo) -> Unit) {
        if (visual != Visual.RECUO) h.esquerda = cos(angulo) < 0f
        val ate = min(comprimento, ateABorda(h.x, h.y, angulo) - 2f)
        if (ate < 2f) return
        juntar(CorridaDaUlt(h.x, h.y, angulo, ate, largura, velocidade, visual, ult.elemento, aoPassar))
        if (visual != Visual.RECUO) {
            b.efeitos += ImpactoDaUlt(
                h.x, h.y, 0f, ult.elemento, visual, angulo = angulo, comprimento = ate, largura = max(largura, 12f), velocidade = velocidade,
            )
        }
    }

    private fun cadeia(
        maximo: Int,
        intervalo: Float,
        teleporta: Boolean,
        visual: Visual,
        proximo: (Int, Inimigo?) -> Inimigo?,
        aoSaltar: (Inimigo, Int) -> Unit,
    ) {
        if (maximo <= 0) return
        if (teleporta) h.invulneravel = max(h.invulneravel, maximo * intervalo + 0.2f)
        juntar(
            CadeiaDaUlt(maximo, intervalo, teleporta, visual, ult.elemento, h.x, h.y - 10f, proximo) { m, i ->
                impactoMiudo(m, 14f, visual)
                aoSaltar(m, i)
            },
        )
    }

    private fun canal(
        angulo: Float,
        abertura: Float,
        raio: Float,
        duracao: Float,
        tique: Float,
        passo: Float,
        visual: Visual,
        aoTique: (CanalDaUlt) -> Unit,
    ) {
        juntar(CanalDaUlt(angulo, abertura, raio, duracao, tique, passo, visual, ult.elemento, alvo ?: b.alvo, aoTique))
        b.efeitos += ImpactoDaUlt(h.x, h.y, raio, ult.elemento, visual, angulo = angulo, abertura = abertura * GRAU)
    }

    private fun marca(m: Inimigo, duracao: Float, visual: Visual, aoAcabar: (() -> Unit)? = null) {
        juntar(MarcaNoMonstro(m, duracao, visual, ult.elemento, aoAcabar))
        if (visual != Visual.CRAVADO) b.efeitos += ImpactoDaUlt(m.x, m.y, 18f, ult.elemento, visual)
    }

    private fun depois(segundos: Float, acao: () -> Unit) {
        if (segundos <= 0f) acao() else juntar(AgendaDaUlt(segundos, acao))
    }

    /** As de perto: salta até o alvo, se ele está a até 60 px; senão, bate em quem estiver na frente. */
    private fun perto(acao: (Inimigo) -> Unit) {
        val f = forma as? FormaDaUlt.Alvo
        val alcance = f?.salta ?: 0f
        val m = alvo?.takeIf { it.vivo && distanciaNoChao(h.x, h.y, it.x, it.y) <= alcance + it.raio }
            ?: vivos().filter { naOnda(it, h.x, h.y, 24f, frente(), 120f * GRAU) }.minByOrNull { distanciaNoChao(h.x, h.y, it.x, it.y) }
            ?: return
        val d = distanciaNoChao(h.x, h.y, m.x, m.y)
        if (d <= m.raio + 14f) {
            acao(m)
            return
        }
        val a = anguloNoChao(h.x, h.y, m.x, m.y)
        val chega = m.raio + 9f
        salto(m.x - cos(a) * chega, m.y - sin(a) * chega * Aviso.ACHATAMENTO, 0.14f + d / 500f, 8f, Visual.SALTO) {
            if (m.vivo) acao(m)
        }
    }

    // ---- O que a ult faz nos monstros e no herói ------------------------------------------------------

    /**
     * Uma pancada da ult em [m]: [pct] da escala da ult (100% = 2,5 golpes padrão do herói, vezes o fator da vida
     * dos monstros no nível do herói, para a ult continuar varrendo os lacaios), no [elemento]. A Luz bate 25% a
     * mais em demônios e mortos-vivos. A primeira pancada para a luta um instante.
     */
    fun bater(m: Inimigo, pct: Float, elemento: Elemento = ult.elemento): Int {
        if (!m.vivo) return 0
        val luz = elemento == Elemento.LUZ && (m.especie.demonio || m.especie.mortoVivo)
        val bruto = pct * POR_CENTO * h.forca * NivelDoMonstro.fatorDaVida(h.nivel) * (if (luz) 1f + GolpesDoHeroi.LUZ else 1f)
        val dano = b.danoNoMonstro(m, bruto)
        val grande = pct >= 150f
        b.ferir(m, dano, critico = grande)
        b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, elemento, grande)
        b.estatisticas.danoDaUlt += dano
        if (!parou && grande) {
            parou = true
            b.congelar(4, m)
        }
        if (m.vivo) b.danoDePostura(m, Postura.DA_ULT * min(1f, pct / 300f))
        return dano
    }

    private fun empurrar(m: Inimigo, deX: Float, deY: Float, distancia: Float, dano: Int) {
        if (m.vivo) b.empurrar(m, deX, deY, distancia, dano)
    }

    /** Empurra [m] [distancia] px no [angulo] (no chão). */
    private fun empurrarPara(m: Inimigo, angulo: Float, distancia: Float, dano: Int) {
        empurrar(m, m.x - cos(angulo) * 10f, m.y - sin(angulo) * 10f * Aviso.ACHATAMENTO, distancia, dano)
    }

    private fun puxar(m: Inimigo, x: Float, y: Float, distancia: Float) = b.golpes.puxar(m, x, y, distancia)

    private fun atordoar(m: Inimigo, segundos: Float, aviso: String = "TONTO!") {
        if (m.vivo) b.atordoar(m, b.golpes.controle(m, segundos), aviso)
    }

    private fun congelar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.congelar(m, segundos)
    }

    private fun esfriar(m: Inimigo, segundos: Float) {
        if (m.vivo) b.golpes.esfriar(m, segundos)
    }

    /**
     * Uma ferida que dura: [pct] por segundo da escala da ult, por [segundos] (a mordida, o retalho, o veneno da
     * kris, a lava). Com [contagio], a cada 2 s ela passa a 1 vizinho a até 30 px.
     */
    private fun ferida(m: Inimigo, pct: Float, segundos: Float, tipo: TipoDeNumero, contagio: Boolean = false) {
        if (!m.vivo) return
        m.feridaPorSegundo = max(m.feridaPorSegundo, pct * POR_CENTO * h.forca)
        m.ferida = max(m.ferida, segundos)
        m.tipoDaFerida = tipo
        if (contagio) m.contagio = CONTAGIO
    }

    private fun drenar(dano: Int, parte: Float) {
        if (dano > 0) curarVida(max(1, (dano * parte).roundToInt()))
    }

    private fun curar(parte: Float) = curarVida(max(1, (h.vidaMax * parte).roundToInt()))

    private fun curarVida(quanto: Int) {
        val cura = min(h.vidaMax - h.vida, quanto)
        if (cura <= 0) return
        h.vida += cura
        h.curou = Batalha.PISCADA_DA_CURA
    }

    private fun escudo(parte: Float, segundos: Float) {
        h.escudo = max(h.escudo, (h.vidaMax * parte).roundToInt())
        h.duracaoDoEscudo = max(h.duracaoDoEscudo, segundos)
    }

    private fun reforcar(r: Reforco, segundos: Float) {
        reforcos[r.ordinal] = max(reforcos[r.ordinal], segundos)
        b.numero(h.x, h.y - 30f, NOMES_DOS_REFORCOS[r] ?: ult.nome.uppercase(), TipoDeNumero.AVISO)
        // O reforço acende no herói: a aura estoura em volta dele.
        if (r != Reforco.SUMIDO) b.efeitos += ImpactoDaUlt(h.x, h.y, RAIO_DA_AURA, ult.elemento, Visual.AURA)
    }

    /** Põe o herói ao lado de [m], do lado de onde ele vem (a dança das lâminas e os mil cortes). */
    fun aoLadoDe(m: Inimigo) {
        val a = anguloNoChao(h.x, h.y, m.x, m.y)
        val d = m.raio + 9f
        for (lado in floatArrayOf(1f, -1f)) {
            val x = m.x + cos(a) * d * lado
            val y = m.y + sin(a) * d * lado * Aviso.ACHATAMENTO
            val lugar = b.lugarSeguro(x, y) ?: continue
            h.rastro += Eco(h.x, h.y, h.esquerda)
            h.x = lugar.first
            h.y = lugar.second
            h.esquerda = m.x < h.x
            return
        }
    }

    // ---- O passo ------------------------------------------------------------------------------------

    /** Anda as partes da ult e os reforços [dt] s (com a luta andando). */
    fun passo(dt: Float) {
        if (pecas.isNotEmpty() || novas.isNotEmpty()) {
            pecas += novas
            novas.clear()
            for (p in pecas.toList()) if (!p.acabou) p.passo(this, dt)
            pecas += novas
            novas.clear()
            pecas.removeAll { it.acabou }
        }
        passoDosReforcos(dt)
    }

    private fun passoDosReforcos(dt: Float) {
        for (r in Reforco.entries) {
            val antes = reforcos[r.ordinal]
            if (antes <= 0f) continue
            reforcos[r.ordinal] = max(0f, antes - dt)
            if (reforcos[r.ordinal] == 0f) acabouOReforco(r)
        }
        tiqueDoReforco += dt
        val tique = tiqueDoReforco >= TIQUE
        if (tique) tiqueDoReforco -= TIQUE
        if (tique && tem(Reforco.SOL_INVICTO)) curar(0.03f * TIQUE)
        if (tem(Reforco.TRILHA)) {
            tiqueDaTrilha += dt
            val ultimo = trilha.lastOrNull()
            if (ultimo == null || distanciaNoChao(ultimo.x, ultimo.y, h.x, h.y) >= 4f || tiqueDaTrilha >= 0.25f) {
                tiqueDaTrilha = 0f
                trilha += PontoDaTrilha(h.x, h.y)
            }
            if (tique) {
                curar(0.02f * TIQUE)
                for (m in vivos()) {
                    if (trilha.any { distanciaNoChao(it.x, it.y, m.x, m.y) <= 6f + m.raio }) bater(m, 40f * TIQUE)
                }
            }
        }
        for (p in trilha) p.idade += dt
        trilha.removeAll { it.idade > VIDA_DA_TRILHA }
        if (tem(Reforco.PEROLA)) {
            anguloDaPerola += dt * DUAS_PI / VOLTA_DA_PEROLA
            for (k in toquesDaPerola.keys.toList()) toquesDaPerola[k] = toquesDaPerola.getValue(k) - dt
            if (tique) curar(0.03f * TIQUE)
            for (m in vivos()) {
                if ((toquesDaPerola[m] ?: 0f) > 0f || distanciaNoChao(perolaX, perolaY, m.x, m.y) > 6f + m.raio) continue
                toquesDaPerola[m] = 1f
                bater(m, 60f)
            }
        } else if (toquesDaPerola.isNotEmpty()) {
            toquesDaPerola.clear()
        }
        corvoHa += dt
        if (tem(Reforco.CORVOS)) {
            tiqueDosCorvos += dt
            for (m in vivos()) if (noCirculo(m, h.x, h.y, 56f)) m.confuso = max(m.confuso, 0.6f)
            if (tiqueDosCorvos >= 0.5f) {
                tiqueDosCorvos -= 0.5f
                val m = vivos().filter { noCirculo(it, h.x, h.y, 56f) }.randomOrNull(b.sorte)
                if (m != null) {
                    corvoEm = m
                    corvoHa = 0f
                    bater(m, 50f)
                }
            }
        }
    }

    private fun acabouOReforco(r: Reforco) {
        when (r) {
            // O bastião acaba devolvendo metade do que segurou, em volta.
            Reforco.BASTIAO -> {
                val dano = bloqueado * 0.5f
                bloqueado = 0f
                val cx = h.x
                val cy = h.y
                onda(cx, cy, 40f, Visual.BASTIAO) { m ->
                    if (dano > 0f) {
                        val d = b.danoNoMonstro(m, dano)
                        b.ferir(m, d, critico = true)
                        b.efeitos += AcertoDaUlt(m.x, m.y - 8f - m.altura, Elemento.FISICO, grande = true)
                        b.estatisticas.danoDaUlt += d
                    }
                    empurrar(m, cx, cy, 20f, 0)
                }
            }
            Reforco.TRILHA -> Unit
            else -> Unit
        }
    }

    // ---- O que a ult muda nos golpes e no dano -------------------------------------------------------

    /**
     * O herói vai apanhar [dano] de ([deX], [deY]): os reforços seguram, devolvem ou revidam. Devolve o dano que
     * passa (0: nada passa).
     */
    fun aoApanhar(dano: Int, deX: Float, deY: Float, quem: Inimigo?, deTiro: Boolean, deFogo: Boolean): Int {
        if (dano <= 0) return dano
        var resto = dano
        val frente = (deX - h.x) * (if (h.esquerda) -1f else 1f) >= -2f
        // O bastião segura tudo, até o fogo do chão, e guarda o que segurou.
        if (tem(Reforco.BASTIAO)) {
            bloqueado += resto
            if (!deFogo) b.numero(h.x, h.y - 26f, "0", TipoDeNumero.AVISO)
            return 0
        }
        if (deFogo) return dano
        // A riposta segura os golpes de perto e revida.
        if (tem(Reforco.RIPOSTA) && quem != null && !deTiro && distanciaNoChao(h.x, h.y, quem.x, quem.y) <= DE_PERTO + quem.raio) {
            riposta(quem)
            return 0
        }
        if ((tem(Reforco.GUARDA) || tem(Reforco.SOL_INVICTO)) && frente) {
            b.efeitos += Aparo(h.x + if (h.esquerda) -7f else 7f, h.y - 10f)
            if (tem(Reforco.SOL_INVICTO)) {
                val cx = h.x
                val cy = h.y
                onda(cx, cy, 30f, Visual.SOL, duracao = 0.16f, forte = false) { m -> bater(m, 120f, Elemento.LUZ) }
            }
            b.numero(h.x, h.y - 26f, "0", TipoDeNumero.AVISO)
            return 0
        }
        if (tem(Reforco.COURACA)) {
            resto = max(1, (resto * 0.6f).roundToInt())
            if (quem != null && quem.vivo) bater(quem, 80f, Elemento.TREVAS)
        }
        if (tem(Reforco.CASCA) && quem != null && quem.vivo) b.golpes.prender(quem, 1f)
        return resto
    }

    /** O herói perdeu [dano] de vida para [quem]: o espelho devolve tudo. */
    fun depoisDeApanhar(dano: Int, quem: Inimigo?) {
        if (tem(Reforco.ESPELHO) && quem != null && quem.vivo && dano > 0) {
            b.ferir(quem, dano, critico = false)
            b.efeitos += AcertoDaUlt(quem.x, quem.y - 8f - quem.altura, Elemento.LUA, grande = false)
        }
    }

    /** A vida mínima do herói agora (a fúria imortal não deixa cair abaixo de 1). */
    val vidaMinima: Int get() = if (tem(Reforco.FURIA_IMORTAL)) 1 else 0

    /** O herói caiu: o milagre o levanta com metade da vida, uma vez. Devolve se levantou. */
    fun levantar(): Boolean {
        if (!tem(Reforco.MILAGRE)) return false
        reforcos[Reforco.MILAGRE.ordinal] = 0f
        h.vida = max(1, h.vidaMax / 2)
        h.curou = Batalha.PISCADA_DA_CURA
        h.invulneravel = max(h.invulneravel, 1f)
        b.numero(h.x, h.y - 30f, "MILAGRE!", TipoDeNumero.PERFEITA)
        b.efeitos += ClaraoDaUlt(h.x, h.y, Elemento.LUZ, forte = true)
        b.efeitos += ImpactoDaUlt(h.x, h.y, RAIO_DA_AURA + 8f, Elemento.LUZ, Visual.AURA)
        return true
    }

    /** A riposta: um corte de 120° e 24 px para o lado de quem bateu, com 150%. */
    private fun riposta(quem: Inimigo) {
        val a = anguloNoChao(h.x, h.y, quem.x, quem.y)
        h.esquerda = quem.x < h.x
        b.efeitos += Aparo(h.x + if (h.esquerda) -7f else 7f, h.y - 10f)
        b.numero(h.x, h.y - 26f, "RIPOSTA!", TipoDeNumero.PERFEITA)
        onda(h.x, h.y, 24f, Visual.CORTE, a, 120f * GRAU, 0.1f, forte = false) { m -> bater(m, 150f) }
    }

    /** O último golpe normal que soltou a luz da fúria do sol (um golpe que pega 3 solta uma vez só). */
    private var golpeDoSol: Any? = null

    /** O golpe normal [golpe] acertou [m]: a fúria do sol solta luz, o frenesi faz sangrar no crítico. */
    fun aoAcertar(m: Inimigo, critico: Boolean, golpe: Any) {
        if (tem(Reforco.FURIA_DO_SOL) && golpe !== golpeDoSol) {
            golpeDoSol = golpe
            val cx = m.x
            val cy = m.y
            onda(cx, cy, 24f, Visual.SOL, duracao = 0.12f, forte = false) { o -> bater(o, 50f, Elemento.LUZ) }
            curar(0.02f)
        }
        if (tem(Reforco.FRENESI) && critico && m.vivo) ferida(m, FORTE, 8f, TipoDeNumero.SANGRAMENTO)
    }

    /** O golpe normal sai crítico (a mira do dragão)? E com quanto a mais de dano. */
    val tiroCritico: Boolean get() = tem(Reforco.MIRA_DO_DRAGAO)
    val maisDanoNoTiro: Float get() = if (tem(Reforco.MIRA_DO_DRAGAO)) 1.3f else 1f

    /** A muralha de prata devolve os tiros que batem no herói. Devolve se devolveu. */
    fun devolver(t: Tiro): Boolean {
        if (!tem(Reforco.MURALHA)) return false
        val quem = t.dono?.takeIf { it.vivo } ?: return false
        val r = Tiro(TipoDeTiro.MAGIA, t.x, t.y, quem.x, quem.y, t.dano, alvo = quem, velocidade = 180f)
        val ang = atan2(quem.y - t.y, quem.x - t.x)
        r.vx = cos(ang)
        r.vy = sin(ang)
        r.vira = 360f
        r.alcanceMaximo = 200f
        r.doHeroi = true
        b.tiros += r
        b.efeitos += Aparo(h.x + if (h.esquerda) -7f else 7f, h.y - 10f)
        return true
    }

    /**
     * A ferida da ult em [m] (o sangramento forte, o veneno da kris, as trevas, a lava): tiques de [TIQUE] s.
     * Devolve false se ele morreu disso.
     */
    fun estados(m: Inimigo, dt: Float): Boolean {
        m.fraco = max(0f, m.fraco - dt)
        m.olhado = max(0f, m.olhado - dt)
        m.confuso = max(0f, m.confuso - dt)
        if (m.ferida <= 0f) {
            m.feridaPorSegundo = 0f
            m.contagio = 0f
            return true
        }
        m.ferida = max(0f, m.ferida - dt)
        m.tiqueDaFerida += dt
        if (m.contagio > 0f) {
            m.contagio -= dt
            if (m.contagio <= 0f) {
                m.contagio = CONTAGIO
                val o = vivos().filter { it !== m && it.ferida <= 0f && distanciaNoChao(m.x, m.y, it.x, it.y) <= 30f + it.raio }
                    .minByOrNull { distanciaNoChao(m.x, m.y, it.x, it.y) }
                if (o != null) {
                    o.feridaPorSegundo = m.feridaPorSegundo
                    o.ferida = max(o.ferida, m.ferida)
                    o.tipoDaFerida = m.tipoDaFerida
                    o.contagio = CONTAGIO
                    b.efeitos += Particulas(o.x, o.y - 12f, TipoDeParticula.BOLHA, CorDoRastro.VERDE)
                }
            }
        }
        if (m.tiqueDaFerida < TIQUE) return true
        m.tiqueDaFerida -= TIQUE
        val d = b.danoNoMonstro(m, m.feridaPorSegundo * TIQUE)
        b.ferir(m, d, critico = false, porTempo = m.tipoDaFerida)
        b.estatisticas.danoDaUlt += d
        return m.vivo
    }

    companion object {
        /** 1% da ult, em dano bruto por ponto de força: 100% = 2,5 golpes padrão (60 × força). */
        const val POR_CENTO = 2.5f * 60f / 100f

        /** A riposta revida os golpes de quem está a até tanto do herói. */
        const val DE_PERTO = 40f

        /** O monstro fraco (a página proibida) causa tanto a menos. */
        const val FRAQUEZA = 0.3f

        /** Os corvos fazem o monstro errar tanto dos golpes. */
        const val CONFUSAO = 0.3f

        /** O dano por tempo forte (o sangramento e a queimadura): 0,3 golpe padrão por segundo, em % da ult. */
        const val FORTE = 0.3f * 60f / POR_CENTO

        /** A mira esperta corrige até tanto (radianos). */
        val CORRECAO = 20f * GRAU

        /** Um passo da coroa vira a mira tanto (radianos). */
        val PASSO_DA_COROA = 15f * GRAU

        /** O arco dos raios pega até 8 (o primeiro e 7 saltos de até 60 px). */
        const val CORRENTE = 8
        const val SALTO_DO_RAIO = 60f

        /** O abismo puxa quem está a até tanto do ponto. */
        const val ABISMO_PUXA = 56f

        /** O veneno da kris passa a um vizinho a cada tanto. */
        const val CONTAGIO = 2f
        const val TIQUE = 0.25f

        /** A pérola gira a tantos px do herói, uma volta a cada tantos segundos. */
        const val ORBITA_DA_PEROLA = 24f
        const val VOLTA_DA_PEROLA = 1.2f

        /** Segundos que cada ponto do rastro de luz fica no chão. */
        const val VIDA_DA_TRILHA = 2.5f

        /** O raio da aura que estoura em volta do herói quando um reforço acende. */
        const val RAIO_DA_AURA = 26f

        private val NOMES_DOS_REFORCOS = mapOf(
            Reforco.RIPOSTA to "RIPOSTA",
            Reforco.FURIA_IMORTAL to "IMORTAL!",
            Reforco.FURIA_DO_SOL to "FÚRIA DO SOL",
            Reforco.FRENESI to "FRENESI!",
            Reforco.MIRA_DO_DRAGAO to "MIRA DO DRAGÃO",
            Reforco.BASTIAO to "BASTIÃO",
            Reforco.MURALHA to "MURALHA",
            Reforco.SOL_INVICTO to "SOL INVICTO",
            Reforco.ESPELHO to "ESPELHO",
            Reforco.CASCA to "CASCA",
            Reforco.COURACA to "COURAÇA",
            Reforco.MILAGRE to "MILAGRE",
            Reforco.TRILHA to "TRILHA DE LUZ",
            Reforco.PEROLA to "PÉROLA",
            Reforco.CORVOS to "CORVOS!",
        )
    }
}
