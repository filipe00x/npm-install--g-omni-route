package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.jogo.Progressao
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Aviso no chão: a área que um ataque vai acertar. [carga] vai de 0 a 1 até o golpe sair; quem sair da
 * área a tempo não leva dano. [falta] é quanto falta para o golpe, em segundos: nos últimos
 * [Esquiva.JANELA_PERFEITA] s a marca pisca (é a janela da esquiva perfeita). A marca [soEfeito] não
 * machuca, só prende ou deixa lento: ela é roxa, e não vermelha. As posições são em pixels do mapa.
 */
sealed class Aviso(val carga: Float, val falta: Float, val soEfeito: Boolean) {
    abstract fun dentro(x: Float, y: Float): Boolean

    /** Uma elipse no chão (um pouco achatada, como os círculos vistos de cima e de frente). */
    class Circulo(
        val cx: Float,
        val cy: Float,
        val raio: Float,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        val raioY get() = raio * ACHATAMENTO
        override fun dentro(x: Float, y: Float) = naElipse(x, y, cx, cy, raio, raioY)
    }

    /** Uma faixa reta de ([x0], [y0]) até ([x1], [y1]): uma investida ou um mergulho. */
    class Linha(
        val x0: Float,
        val y0: Float,
        val x1: Float,
        val y1: Float,
        val largura: Float,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        override fun dentro(x: Float, y: Float) = naFaixa(x, y, x0, y0, x1, y1, largura)
    }

    /**
     * Um leque com a ponta em ([cx], [cy]), virado para [direcao] e aberto [abertura] (os dois em radianos,
     * medidos no chão, sem o achatamento), até [raio] pixels.
     */
    class Leque(
        val cx: Float,
        val cy: Float,
        val raio: Float,
        val direcao: Float,
        val abertura: Float,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        override fun dentro(x: Float, y: Float): Boolean {
            val dx = x - cx
            val dy = (y - cy) / ACHATAMENTO
            val d = sqrt(dx * dx + dy * dy)
            if (d > raio) return false
            if (d < 2f) return true
            return abs(diferencaDeAngulo(atan2(dy, dx), direcao)) <= abertura / 2f
        }
    }

    /** Um anel em volta de ([cx], [cy]): de [raioDentro] até [raio] pega; bem perto e longe, não. */
    class Anel(
        val cx: Float,
        val cy: Float,
        val raioDentro: Float,
        val raio: Float,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        override fun dentro(x: Float, y: Float) =
            naElipse(x, y, cx, cy, raio, raio * ACHATAMENTO) && !naElipse(x, y, cx, cy, raioDentro, raioDentro * ACHATAMENTO)
    }

    /**
     * Uma parede de ([x0], [y0]) até ([x1], [y1]), com [largura] pixels, e um vão de [vao] pixels em [vaoEm]
     * (de 0, no começo, a 1, no fim). Quem está no vão não leva nada.
     */
    class Parede(
        val x0: Float,
        val y0: Float,
        val x1: Float,
        val y1: Float,
        val largura: Float,
        val vao: Float,
        val vaoEm: Float,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        override fun dentro(x: Float, y: Float): Boolean {
            if (!naFaixa(x, y, x0, y0, x1, y1, largura)) return false
            val vx = x1 - x0
            val vy = y1 - y0
            val comp = sqrt(vx * vx + vy * vy)
            if (comp < 1f) return true
            val ao = ((x - x0) * vx + (y - y0) * vy) / comp
            return abs(ao - vaoEm * comp) > vao / 2f
        }
    }

    /**
     * O chão em casas de [casa] pixels, como um tabuleiro, até [raio] pixels de ([cx], [cy]): caem só as
     * casas pares (ou só as ímpares, sem [pares]). As casas seguem a grade dos tiles.
     */
    class Xadrez(
        val cx: Float,
        val cy: Float,
        val raio: Float,
        val casa: Float,
        val pares: Boolean,
        carga: Float,
        falta: Float = SEM_PRAZO,
        soEfeito: Boolean = false,
    ) : Aviso(carga, falta, soEfeito) {
        /** Se a casa da coluna [c] e da linha [l] cai. */
        fun cai(c: Int, l: Int) = ((c + l) % 2 == 0) == pares

        override fun dentro(x: Float, y: Float): Boolean {
            if (!naElipse(x, y, cx, cy, raio, raio * ACHATAMENTO)) return false
            return cai(kotlin.math.floor(x / casa).toInt(), kotlin.math.floor(y / casa).toInt())
        }
    }

    companion object {
        /** A altura de um círculo no chão, comparada com a largura. */
        const val ACHATAMENTO = 0.7f

        /** O [falta] das marcas sem prazo: elas nunca piscam. */
        const val SEM_PRAZO = 99f
    }
}

/** Se ([x], [y]) está na faixa reta de ([x0], [y0]) até ([x1], [y1]), de [largura] pixels. */
internal fun naFaixa(x: Float, y: Float, x0: Float, y0: Float, x1: Float, y1: Float, largura: Float): Boolean {
    val vx = x1 - x0
    val vy = y1 - y0
    val comp2 = vx * vx + vy * vy
    if (comp2 == 0f) return distancia(x, y, x0, y0) <= largura / 2
    val t = (((x - x0) * vx + (y - y0) * vy) / comp2).coerceIn(0f, 1f)
    return distancia(x, y, x0 + vx * t, y0 + vy * t) <= largura / 2
}

/** A diferença entre dois ângulos, de −π a π. */
internal fun diferencaDeAngulo(a: Float, b: Float): Float {
    var d = (a - b) % (2f * PI.toFloat())
    if (d > PI.toFloat()) d -= 2f * PI.toFloat()
    if (d < -PI.toFloat()) d += 2f * PI.toFloat()
    return d
}

/** O que o jogador manda o herói fazer num instante: a direção para andar e os botões apertados. */
class Comando(
    /** A direção do direcional (ou do toque no chão); (0, 0) é ficar parado. */
    val dx: Float = 0f,
    val dy: Float = 0f,
    val esquivar: Boolean = false,
    val simples: Boolean = false,
    val forte: Boolean = false,
    val ult: Boolean = false,
    val peito: Boolean = false,
    val pocao: Boolean = false,
    /** Tocou num monstro: ele vira o alvo (na carga da ult, o alvo dela). */
    val alvo: Inimigo? = null,
    /** A mira da ult, na carga: o ângulo no chão, em radianos (no celular, o arrasto a partir do botão). */
    val mira: Float? = null,
    /** Nas ults de ponto, a distância da mira, de 0 a 1 do alcance. */
    val alcanceDaMira: Float? = null,
    /** Passos da coroa na carga da ult: vira a mira de 15 em 15° ou troca o alvo dela. */
    val giro: Int = 0,
    /** O dedo voltou ao botão da ult: a carga acaba sem soltar, e a energia volta. */
    val cancelarUlt: Boolean = false,
) {
    companion object {
        val NADA = Comando()
    }
}

/** Um eco do herói na arrancada da esquiva: o rastro que fica para trás e some. */
class Eco(val x: Float, val y: Float, val esquerda: Boolean) {
    var idade = 0f
        internal set
}

/**
 * O herói na luta. As posições são em pixels do mapa, nos pés. [tipo] é o tipo da arma que ele usa (o
 * forcado do começo conta como lança).
 */
class Lutador(
    val nome: String,
    val nivel: Int,
    val tipo: TipoDeArma,
    val vidaMax: Int,
    val magiaMax: Int,
    var x: Float,
    var y: Float,
    /** As habilidades dos dois botões. Sem escolha, valem as duas da própria [arma]. */
    simples: HabilidadeDeLuta? = null,
    forte: HabilidadeDeLuta? = null,
    /** Segundos de recarga da habilidade do peito (0 sem armadura no peito). */
    val recargaPeito: Float = 0f,
    var pocoes: Int = 3,
    /** Quanto o dano dele é multiplicado: o nível e o ataque (ou o poder mágico) do equipamento. */
    val forca: Float = 1f,
    /** A parte do dano dos monstros que a defesa do equipamento segura, de 0 a 1. */
    val defesa: Float = 0f,
    /** Quanto da vida máxima cada poção cura. */
    val curaDaPocao: Float = Batalha.CURA_DA_POCAO,
    /** A parte do dano mágico e de fogo dos monstros que a resistência segura, de 0 a 1. */
    val resistencia: Float = 0f,
    /** A chance de cada golpe normal ser crítico, de 0 a 1 (o CRÍTICO do equipamento). */
    val chanceDeCritico: Float = 0f,
    /** Quanto o passo dele é multiplicado (a VELOCIDADE do equipamento). */
    val velocidade: Float = 1f,
    /** Segundos para cada carga da esquiva voltar. */
    val recargaDaEsquiva: Float = Esquiva.RECARGA,
    /** A arma que ele usa: muda o golpe normal (veja [AtaqueDaArma]). Sem ela, vale a básica do [tipo]. */
    val arma: Arma? = null,
) {
    /** O golpe normal: a forma, o alcance, o ritmo e o 3º golpe da arma. */
    val ataque: AtaqueDaArma = if (arma != null) AtaqueDaArma.de(arma) else AtaqueDaArma.de(tipo)

    /** A arma na mão: a dele ou, sem ela, a básica do [tipo]. */
    val naMao: Arma = arma ?: Habilidades.armaBasica(tipo)
    val simples: HabilidadeDeLuta = simples ?: Habilidades.daArma(naMao).simples
    val forte: HabilidadeDeLuta = forte ?: Habilidades.daArma(naMao).forte

    /** Segundos de recarga de cada uma. */
    val recargaSimples: Float get() = simples.recarga.toFloat()
    val recargaForte: Float get() = forte.recarga.toFloat()
    var vida = vidaMax
    var magia = magiaMax
    var energia = 0

    var esquerda = false
    val esquiva = Esquiva(recarga = recargaDaEsquiva)
    val combo = Combo()

    /** Segundos que faltam para acabar de beber a poção (0 se não está bebendo). */
    var bebendo = 0f
        internal set

    /** Quanto falta para poder beber outra poção. */
    var faltaPocao = 0f
        internal set

    /** Segundos que ainda faltam da pose do golpe (o desenho com a arma para a frente). */
    var golpe = 0f
        internal set

    /** Quanto falta para cada recarga acabar, em segundos. */
    var faltaAtaque = 0f
        internal set
    var faltaSimples = 0f
        internal set
    var faltaForte = 0f
        internal set
    var faltaPeito = 0f
        internal set

    /** Segundos que faltam da arrancada da esquiva, e a direção dela. */
    var arrancada = 0f
        internal set
    internal var arrancadaX = 0f
    internal var arrancadaY = 0f

    var invulneravel = 0f
        internal set

    /** Segundos de queimadura que ainda faltam. */
    var queimando = 0f
        internal set

    /** Dano que o escudo da habilidade do peito ainda segura. */
    var escudo = 0
        internal set

    /** Segundos que o escudo ainda dura. */
    var duracaoDoEscudo = 0f
        internal set

    /** O próximo golpe é crítico: veio de uma esquiva perfeita. */
    var critico = false
        internal set

    /** Há quanto tempo está escondido no trigo ou num arbusto (0 se não está). */
    var escondidoHa = 0f
        internal set

    /** Segundos em que não consegue se esconder, depois de atacar. */
    var revelado = 0f
        internal set

    var andando = false
        internal set

    /** Segundos piscando de vermelho, depois de apanhar. */
    var apanhou = 0f
        internal set

    /** Segundos piscando de verde, depois de beber a poção. */
    var curou = 0f
        internal set

    /** Segundos que faltam do empurrão de um golpe (sem controle), a direção e a rapidez dele. */
    var empurrado = 0f
        internal set
    internal var empurraoX = 0f
    internal var empurraoY = 0f
    internal var rapidezDoEmpurrao = 0f

    var alvo: Inimigo? = null
        internal set

    val rastro = mutableListOf<Eco>()

    val escondido get() = escondidoHa > 0f
    val vivo get() = vida > 0
    val ultPronta get() = energia >= Energia.MAXIMA
}

/** O que o monstro está fazendo. */
enum class Estado {
    /** O espantalho no trigo, fingindo ser um espantalho qualquer. */
    DORMINDO,
    ANDANDO,

    /** Preparando o ataque: o aviso está no chão. */
    PREPARANDO,
    ATACANDO,
    DESCANSANDO,
    TONTO,

    /** Pegando fogo e correndo (o espantalho). */
    FUGINDO,
    MORTO,
}

/** Um monstro na luta. As posições são em pixels do mapa, nos pés (ou na sombra, para quem voa). */
class Inimigo(
    val especie: Especie,
    var x: Float,
    var y: Float,
    dormindo: Boolean = false,
    /** O nível do monstro: acima do da espécie, ele tem mais vida e bate mais forte. */
    val nivel: Int = especie.nivel,
    /** Chamado na luta por outro monstro (os corvos do espantalho): não conta para a experiência nem dá ouro. */
    val invocado: Boolean = false,
) {
    /** O invocado (o corvo que o espantalho chama) tem só [NivelDoMonstro.VIDA_DO_INVOCADO] da vida. */
    val vidaMax: Int = (NivelDoMonstro.vida(especie, nivel) * if (invocado) NivelDoMonstro.VIDA_DO_INVOCADO else 1f).toInt().coerceAtLeast(1)
    var vida: Int = vidaMax

    /** Quanto o dano dele é multiplicado pelo nível: a vida de referência do nível, em centésimos. */
    val forca: Float = NivelDoMonstro.forca(especie, nivel)

    /** A parte do dano do herói que ele segura. */
    val defesa: Float get() = when {
        semDefesa -> 0f
        desprotegido > 0f -> max(0f, especie.defesa - Batalha.DESPROTEGIDO)
        else -> especie.defesa
    }

    /** O golpe de agora passa por cima da defesa (só enquanto ele acerta). */
    internal var semDefesa = false

    /** O quanto ele ameaça, para a experiência e o ouro (0 se foi chamado na luta). */
    val peso: Float get() = if (invocado) 0f else especie.papel.peso
    var estado = if (dormindo) Estado.DORMINDO else Estado.ANDANDO
        internal set

    /** Segundos no estado de agora. */
    var tempo = 0f
        internal set
    var esquerda = true
        internal set
    var tonto = 0f
        internal set
    var queimando = 0f
        internal set
    var encharcado = 0f
        internal set

    /**
     * Segundos piscando de branco, depois de levar um golpe (o crítico pisca de amarelo no fim). Conta no relógio
     * de verdade: nem a parada do golpe nem a câmera lenta esticam o branco, que tapava o rastro da arma.
     */
    var piscando = 0f
        internal set
    var piscadaCritica = false
        internal set

    /** O tranco depois do branco: segundos que faltam e a direção (de quem bateu para ele), no relógio de verdade. */
    var tranco = 0f
        internal set
    var trancoX = 0f
        internal set
    var trancoY = 0f
        internal set

    /** Quando ele levou o último golpe, no relógio da luta: a barra de vida só fica no alvo e em quem apanhou há pouco. */
    var apanhouEm = -99f
        internal set

    /**
     * O que as armas do herói deixam nele (veja [GolpesDoHeroi]), em segundos que faltam: lento (o frio),
     * preso (não anda, mas bate), cego (erra metade dos golpes), congelado, marcado (leva [marca] a mais),
     * rachado ([rachaduras] acúmulos de 10%), sangrando ([sangramentos] acúmulos), envenenado, queimando pela
     * arma (a do chão é [queimando]) e no ar (a revirada do forcado).
     */
    var lento = 0f
        internal set
    var preso = 0f
        internal set
    var cego = 0f
        internal set
    var congelado = 0f
        internal set
    var marcado = 0f
        internal set
    var marca = 0f
        internal set
    var rachado = 0f
        internal set
    var rachaduras = 0
        internal set
    var sangrando = 0f
        internal set
    var sangramentos = 0
        internal set
    var envenenado = 0f
        internal set
    var queimaDaArma = 0f
        internal set
    var revirado = 0f
        internal set

    /**
     * O que as ults deixam nele (veja [UltsDoHeroi]): fraco (a página proibida: causa [UltsDoHeroi.FRAQUEZA] a
     * menos), olhado (o olhar maldito: não salta nem foge), confuso (os corvos: erra 30% dos golpes) e a ferida
     * da ult, que tira [feridaPorSegundo] por segundo enquanto dura e pode passar a um vizinho ([contagio]).
     */
    var fraco = 0f
        internal set

    /** Quanto mais fraco ele bate enquanto [fraco] dura (0,3: 30%). */
    internal var fraqueza = 0f

    /** Segundos com a defesa baixa e segundos de medo (ele foge do herói), das habilidades. */
    var desprotegido = 0f
        internal set
    var medo = 0f
        internal set

    /** Ele já começou algum golpe nesta luta? (O golpe furtivo pega melhor quem ainda não viu o perigo.) */
    var jaAtacou = false
        internal set

    /** O que o herói já ganhou por esquivar do golpe de agora. */
    internal var esquivado = Desvio.NENHUM
    var olhado = 0f
        internal set
    var confuso = 0f
        internal set
    var ferida = 0f
        internal set
    var tipoDaFerida = TipoDeNumero.SANGRAMENTO
        internal set
    internal var feridaPorSegundo = 0f
    internal var contagio = 0f
    internal var tiqueDaFerida = 0f

    /** Um instante de brilho azul quando o frio pega. */
    var esfriou = 0f
        internal set

    /** O dano por tempo das armas: o tique de [GolpesDoHeroi.TIQUE] s e o que já se juntou. */
    internal var tique = 0f
    internal var porTempo = 0f

    /** A barra de postura cheia (veja [Postura]); a do chefe cresce a cada quebra. */
    var posturaMax: Float = especie.postura.toFloat()
        internal set

    /** O que resta da postura: quando zera, ela quebra. */
    var postura: Float = posturaMax
        internal set

    /** Quebrado: a postura zerou, e ele fica atordoado e leva [Postura.QUEBRADO] a mais de dano. */
    var quebrado = false
        internal set

    /** Segundos da piscada laranja da quebra. */
    var quebrou = 0f
        internal set

    /** Quantas vezes a postura do chefe quebrou na fase de agora. */
    var quebras = 0
        internal set

    /** Segundos encolhido, depois de perder o golpe que preparava. */
    var encolhido = 0f
        internal set

    /** O preparo de agora não se interrompe: ele já foi interrompido vezes demais. */
    var firme = false
        internal set

    /** Segundos em que bater num obstáculo não o deixa tonto de novo. */
    var semTonto = 0f
        internal set

    /** Segundos imune a controle (a elite e o chefe, depois de um controle): o escudinho cinza. */
    var imuneAControle = 0f
        internal set

    /** Segundos desde o último dano de postura, e as interrupções seguidas. */
    internal var semDanoDePostura = 0f
    internal var interrupcoes = 0

    /** O golpe que ele prepara, solta ou de que descansa (null no resto do tempo). */
    var golpe: GolpeDoMonstro? = null
        internal set

    /** A ficha de ataque que ele segura (veja [FichaDeAtaque]). */
    var ficha: FichaDeAtaque? = null
        internal set

    /** Segundos de preparo do golpe de agora, já com o ritmo da luta. */
    internal var preparoTotal = 0f

    /** O que falta de recarga de cada golpe da espécie, na ordem de [Especie.golpes]. */
    internal val recargas = FloatArray(especie.golpes.size) { especie.golpes[it].primeira }

    /** Ele não ataca mais nesta luta (os bonecos dos prints e dos testes). */
    fun amansar() = recargas.fill(Float.MAX_VALUE)

    /** A mira do golpe que está preparando, onde a linha dele termina e de onde ele saiu. */
    internal var miraX = 0f
    internal var miraY = 0f
    internal var fimX = 0f
    internal var fimY = 0f
    internal var saidaX = 0f
    internal var saidaY = 0f

    /** Para onde o leque aponta, em radianos, no chão. */
    internal var direcao = 0f
    internal var bate = false
    internal var acertou = false
    internal var angulo = 0f
    internal var fogoAcumulado = 0f

    /** Para que lado ele anda em volta do herói, esperando a vez (1 ou −1). */
    internal var lado = 1f

    /** Para que lado ele contorna os obstáculos (1 ou −1): o último que serviu. */
    internal var desvio = 1f

    /** O ponto do caminho para onde ele anda quando algo fica no meio, e até quando vale essa conta. */
    internal var rumoX = 0f
    internal var rumoY = 0f
    internal var rumoAte = -1f

    /** Altura do voo, em pixels acima da sombra. */
    var altura = if (especie.voa) ALTURA_DO_VOO else 0f
        internal set

    /** Segundos que faltam para ele acabar de entrar na zona, no começo da luta (veja [Batalha.ENTRADA]). */
    var entrando = 0f
        internal set

    /** De onde ele entra e até onde anda. */
    internal var entradaDeX = 0f
    internal var entradaDeY = 0f
    internal var entradaX = 0f
    internal var entradaY = 0f

    val vivo get() = estado != Estado.MORTO
    val raio get() = especie.raio

    /**
     * A área do golpe que ele prepara, com marca no chão ou sem (os golpes leves); null fora do preparo e nos
     * golpes que não têm área (os tiros marcam o chão quando saem).
     */
    fun areaDoGolpe(): Aviso? {
        val g = golpe ?: return null
        if (estado != Estado.PREPARANDO) return null
        if (g.execucao == Execucao.TIRO || g.execucao == Execucao.OUTRA) return null
        return area(g, cargaDoGolpe, faltaParaOGolpe)
    }

    /** O aviso no chão do golpe que ele está preparando (os golpes leves não marcam o chão). */
    fun aviso(): Aviso? = if (golpe?.leve == true) null else areaDoGolpe()

    internal fun area(g: GolpeDoMonstro, carga: Float, falta: Float): Aviso {
        val tamanho = g.tamanho * especie.porte
        return when (g.forma) {
            FormaDoGolpe.CIRCULO -> Aviso.Circulo(miraX, miraY, tamanho, carga, falta)
            FormaDoGolpe.LINHA -> Aviso.Linha(x, y, fimX, fimY, tamanho, carga, falta)
            FormaDoGolpe.LEQUE -> Aviso.Leque(x, y, tamanho, direcao, g.abertura * GRAU, carga, falta)
            FormaDoGolpe.RODA -> Aviso.Circulo(x, y, tamanho, carga, falta)
            FormaDoGolpe.ANEL -> Aviso.Anel(x, y, g.abertura * especie.porte, tamanho, carga, falta)
        }
    }

    /** Quanto falta para o golpe que ele prepara sair, em segundos. */
    val faltaParaOGolpe get() = if (estado == Estado.PREPARANDO) preparoTotal - tempo else 0f

    /** Quanto do preparo já passou, de 0 a 1. */
    val cargaDoGolpe get() = if (estado == Estado.PREPARANDO && preparoTotal > 0f) (tempo / preparoTotal).coerceIn(0f, 1f) else 0f

    /** O brilho de aviso: uma estrelinha branca nos últimos [BRILHO] s de todo preparo. */
    val brilho get() = golpe != null && estado == Estado.PREPARANDO && faltaParaOGolpe <= BRILHO

    companion object {
        const val ALTURA_DO_VOO = 12f
        const val RAIO_DO_PULO = 22f

        /** Segundos de brilho antes do golpe leve. */
        const val BRILHO = 0.2f
        internal const val GRAU = (PI / 180.0).toFloat()
    }
}

/** De quem é o tiro e como ele é desenhado. */
enum class TipoDeTiro {
    /** A bola de fogo do diabrete. */
    BOLA_DE_FOGO,

    /** A flecha do arco. */
    FLECHA,

    /** A bola de fogo que o pavês lunar devolveu. */
    MAGIA,

    /** O virote da besta: mais grosso e mais rápido que a flecha. */
    VIROTE,

    /** O orbe do cajado: vira atrás do alvo, com 2 brilhos atrás. */
    ORBE,

    /** A mão de sombra do grimório: vai em S até o alvo. */
    MAO,

    /** A meia-lua do sabre crescente: atravessa tudo. */
    MEIA_LUA,

    /** A faca reta do punhal e facas. */
    FACA,

    /** O machado das duas luas, girando, na ida e na volta. */
    MACHADO,

    /** Os 2 corvinhos do grimório do corvo. */
    CORVINHO,
}

/**
 * Um tiro voando: a bola de fogo do diabrete ou a flecha e a magia do herói. Ele para na primeira árvore,
 * pedra ou casa do caminho; o que chega ao fim explode ali (a bola de fogo põe fogo no trigo).
 */
class Tiro(
    val tipo: TipoDeTiro,
    x: Float,
    y: Float,
    /** Para onde vai e até onde vai. */
    val paraX: Float,
    val paraY: Float,
    val dano: Int,
    /** O monstro que a flecha persegue (os tiros do herói vão no alvo). */
    internal val alvo: Inimigo? = null,
    internal val critico: Boolean = false,
    /** Dano mágico (a resistência segura), e não físico (a defesa segura). */
    internal val magico: Boolean = false,
    /** Pixels por segundo. */
    val velocidade: Float = if (tipo == TipoDeTiro.BOLA_DE_FOGO) Batalha.VELOCIDADE_DA_BOLA else Batalha.VELOCIDADE_DA_FLECHA,
    /** O raio da explosão da bola de fogo. */
    val raio: Float = Batalha.RAIO_DA_EXPLOSAO,
    /** A flecha que saiu depois da esquiva perfeita gasta o dobro da postura. */
    internal val dobraAPostura: Boolean = false,
    /** O golpe do herói que soltou o tiro (null nos tiros dos monstros). */
    internal val golpe: GolpeDoHeroi? = null,
) {
    var x = x
        internal set
    var y = y
        internal set
    val origemX = x
    val origemY = y

    /** Para onde o tiro do herói voa agora (ele vira atrás do alvo). */
    var vx = 0f
        internal set
    var vy = 0f
        internal set

    /** Até onde o tiro do herói vai, quantos graus por segundo vira atrás do alvo e quantos ainda atravessa. */
    internal var alcanceMaximo = 0f
    internal var vira = 0f
    internal var atravessa = 0

    /** A parte do golpe que o tiro leva, o raio do estouro no fim e os saltos que ainda dá (o orbe de coral). */
    internal var multiplicador = 1f
    internal var estouro = 0f
    internal var ricochetes = 0

    /** Para que lado a mão de sombra faz o S (1 ou −1). */
    var curva = 0f
        internal set

    /** O machado das duas luas voltando para a mão. */
    var voltando = false
        internal set

    /** Quem o tiro já acertou (os que atravessam não acertam o mesmo duas vezes). */
    internal val atingidos = mutableListOf<Inimigo>()

    /** O monstro que atirou (o pavês lunar devolve o tiro para ele). */
    internal var dono: Inimigo? = null

    /** O que ele atirou: fogo, a não ser que a espécie atire outra coisa. */
    val municao: Municao get() = dono?.especie?.municao ?: Municao.FOGO

    /** O tiro é do herói, mesmo sem golpe (a bola de fogo devolvida). */
    internal var doHeroi = false

    /** O que o herói já ganhou por esquivar dele. */
    internal var esquivado = Desvio.NENHUM

    /** Onde o tiro vai parar, se uma árvore, pedra ou casa estiver no caminho; null se chega. */
    internal var bloqueio: Bloqueio? = null
    var andou = 0f
        internal set
    val comprimento = distancia(x, y, paraX, paraY)

    /** Direção, para o desenho: a do voo, nos tiros do herói; a da linha, nos dos monstros. */
    val dx get() = if (golpe != null || doHeroi) vx else (paraX - origemX) / max(comprimento, 0.001f)
    val dy get() = if (golpe != null || doHeroi) vy else (paraY - origemY) / max(comprimento, 0.001f)

    /** Segundos até a bola de fogo cair. */
    val faltaParaCair get() = (comprimento - andou) / velocidade

    /** A bola de fogo marca no chão onde vai cair, se nada estiver no caminho. */
    fun aviso(): Aviso? {
        if (tipo != TipoDeTiro.BOLA_DE_FOGO || bloqueio != null) return null
        return Aviso.Circulo(paraX, paraY, raio, (andou / max(comprimento, 1f)).coerceIn(0f, 1f), faltaParaCair)
    }
}

/** Como um número que sobe na tela é pintado. */
enum class TipoDeNumero { DANO, CRITICO, NO_HEROI, FOGO, CURA, OURO, AVISO, QUEBROU, PERFEITA, SANGRAMENTO, VENENO }

/** Efeitos que só aparecem no desenho: números, cortes, impactos, ondas e moedas. */
sealed class Efeito(val x: Float, val y: Float, val duracao: Float) {
    var idade = 0f
        internal set
    val fracao get() = (idade / duracao).coerceIn(0f, 1f)

    /**
     * Um número (ou uma palavra curta) que sobe [SOBE] pixels em [SUBIDA] s, rápido no começo e devagar no fim.
     * Os golpes seguidos no mesmo monstro ([dono]) viram um número só, somado.
     */
    class Numero(
        x: Float,
        y: Float,
        texto: String,
        tipo: TipoDeNumero,
        internal val dono: Any? = null,
        internal var valor: Int = 0,
        duracao: Float = DURACAO,
    ) : Efeito(x, y, duracao) {
        var texto = texto
            internal set
        var tipo = tipo
            internal set

        /** Quando ele somou o último golpe, no relógio da luta (o número cresce: pulsa 2 quadros). */
        var cresceu = -1f
            internal set

        /** Quantos pixels ele já subiu. */
        val subiu: Float get() {
            val f = (idade / SUBIDA).coerceIn(0f, 1f)
            return SOBE * (1f - (1f - f) * (1f - f))
        }

        companion object {
            const val DURACAO = 0.75f
            const val SUBIDA = 0.6f
            const val SOBE = 10f

            /** O número do dano que pinga dura mais: ele soma no lugar enquanto pinga (veja [Batalha.numeroQuePinga]). */
            const val DURACAO_DO_QUE_PINGA = 1.2f
        }
    }

    /** O rastro da arma: um crescente na frente do herói. */
    class Corte(x: Float, y: Float, val esquerda: Boolean, val forte: Boolean) : Efeito(x, y, 0.22f)

    /**
     * Um tiro que bateu numa árvore ou pedra, uma explosão de fogo ou um monstro que bateu em alguma coisa. Do
     * [demonio] não sai luz santa: as faíscas são de brasa. O que o tiro de um monstro espalha é da cor da [municao].
     */
    class Impacto(x: Float, y: Float, val fogo: Boolean, val demonio: Boolean = false, val municao: Municao? = null) : Efeito(x, y, 0.4f)

    /** A onda de uma habilidade de área (a de um [demonio] é de brasa e fumaça, nunca dourada). */
    class Onda(x: Float, y: Float, val raio: Float, val ult: Boolean, val demonio: Boolean = false) : Efeito(x, y, if (ult) 0.6f else 0.4f)

    /** Moedas que caem do monstro e voam até o herói. */
    class Moeda(x: Float, y: Float, val valor: Int) : Efeito(x, y, 1f)

    /** Penas: os corvos chegando ou caindo. */
    class Penas(x: Float, y: Float) : Efeito(x, y, 0.6f)

    /** A marca de um golpe que acabou de sair: brilha um instante, para o jogador ver o que aconteceu (a do [demonio], em brasa). */
    class Marca(val aviso: Aviso, val demonio: Boolean = false) : Efeito(0f, 0f, 0.12f)

    /** Uma nuvem de fumaça preta: o diabrete sumindo ou aparecendo. */
    class Fumaca(x: Float, y: Float) : Efeito(x, y, 0.45f)

    /** Um "puf" de 2 pixels: o tiro que passou da borda da zona e sumiu. */
    class Puf(x: Float, y: Float) : Efeito(x, y, 0.2f)

    /**
     * A morte de um monstro: ele pisca de branco 2 quadros e vira fumaça. O animal corrompido solta um fiapo
     * roxo (a corrupção saindo); o demônio vira fumaça vermelho-escura e preta, com brasas.
     */
    class Morte(x: Float, y: Float, val especie: Especie, val altura: Float, val esquerda: Boolean) :
        Efeito(x, y, duracaoDa(especie.papel)) {
        companion object {
            fun duracaoDa(p: Papel) = when (p) {
                Papel.ELITE -> 0.6f
                Papel.CHEFE -> 1.5f
                else -> 0.35f
            }
        }
    }
}

/**
 * A luta no terreno. Ela acontece no próprio mapa da região: os monstros andam por ele e tudo o que está
 * nele conta (veja [Campo]). O herói anda com o direcional (ou tocando no chão) e ataca sozinho o monstro
 * mais perto, ou o que o jogador tocar; os botões usam as habilidades, a esquiva e a poção.
 *
 * A luta fica dentro de uma zona no chão, uma elipse achatada como as marcas ([Aviso.ACHATAMENTO]), que cabe
 * inteira na tela: ninguém sai dela, nem o herói (fugir é pela pausa), e os empurrões, as corridas, os
 * saltos e os tiros param na borda. Tudo é determinístico: o mesmo começo, com os mesmos comandos, dá
 * sempre a mesma luta.
 */
class Batalha(
    val mapa: MapaRegiao,
    val heroi: Lutador,
    monstros: List<Inimigo>,
    /**
     * Onde a luta quer o centro da zona, em pixels do mapa: onde o herói está, normalmente. O centro de verdade
     * ([zonaX], [zonaY]) fica dentro do mapa e longe do que bloqueia (veja [centroDaZona]).
     */
    zonaX: Float = heroi.x,
    zonaY: Float = heroi.y,
    /** A metade da largura da zona; a altura é [Aviso.ACHATAMENTO] dela. */
    val zonaRaio: Float = ZONA,
    semente: Int = 1,
    /** Quanto o ouro dos monstros é multiplicado (a Moll acha mais ouro). */
    val bonusDeOuro: Float = 1f,
    /** Se a pausa oferece "Fugir" (nas lutas da história e dos chefes, não). Andando, ninguém foge. */
    val podeFugir: Boolean = true,
    /** As fichas de ataque e o tempo das marcas da região (veja [Ritmo]). */
    val ritmo: Ritmo = Ritmo.LIVRE,
    /** Quanto as marcas duram a mais: no relógio, que é menor, elas duram 25% a mais. */
    val escalaDosAvisos: Float = 1f,
) {
    val campo = Campo.de(mapa)
    private val centro = centroDaZona(campo, zonaX, zonaY, zonaRaio)

    /** O centro da zona da luta, em pixels do mapa (veja [centroDaZona]). */
    val zonaX: Float = centro.first
    val zonaY: Float = centro.second
    val inimigos = monstros.toMutableList()
    val tiros = mutableListOf<Tiro>()
    val efeitos = mutableListOf<Efeito>()
    internal val sorte = Random(semente)

    /** Segundos de luta, sem os congelamentos (os testes podem pular o começo, em que ninguém ataca). */
    var tempo = 0f
        internal set
    var ouro = 0
        private set
    var fugiu = false
        private set

    /** Segundos de câmera lenta que ainda faltam (a esquiva perfeita e a ult). */
    var lento = 0f
        private set

    /**
     * Segundos que ainda faltam do filtro azul da esquiva perfeita (só dela: a câmera lenta da ult não tinge a tela,
     * para o impacto não ficar leitoso).
     */
    var azul = 0f
        private set

    /** Segundos de tremor da tela que ainda faltam (veja [forcaDoTremor]). */
    var tremor = 0f
        private set
    private var forcaInicialDoTremor = 0f
    private var duracaoDoTremor = 0f

    /** Quantos pixels do mundo a tela treme agora: a força cai em linha até zero. */
    val forcaDoTremor: Float get() = if (duracaoDoTremor <= 0f) 0f else forcaInicialDoTremor * (tremor / duracaoDoTremor)

    /** O chute da câmera no golpe pesado no herói: pixels do mundo na direção do golpe, voltando a zero. */
    private var chute = 0f
    private var chuteDx = 0f
    private var chuteDy = 0f
    val chuteX: Float get() = chuteDx * (chute / DURACAO_DO_CHUTE)
    val chuteY: Float get() = chuteDy * (chute / DURACAO_DO_CHUTE)

    /** Segundos de congelamento (o golpe que para a luta um instante): só os efeitos andam. */
    var congelado = 0f
        private set

    /** O monstro que treme no congelamento. */
    var quemTreme: Inimigo? = null
        private set

    /** Segundos da câmera lenta da vitória (tudo a [CAMERA_LENTA] da velocidade). */
    var cameraLenta = 0f
        private set

    /** Segundos até a ult sair: a tela escurece, menos o herói, e a forma dela aparece no chão. */
    val ultCarregando: Float get() = ults.falta

    /** Segundos de verdade desde o começo, com os congelamentos. */
    var relogio = 0f
        private set

    /** A fila de toques de vibração (o jogo tira cada um na hora, com [tirarVibracao]). */
    internal val fila = FilaDeVibracao()
    val vibracoes: List<Toque> get() = fila.pendentes

    /** O próximo toque de vibração que chegou na hora, em milissegundos (0 se nenhum). */
    fun tirarVibracao(): Int = fila.tirar(relogio)

    /** Os botões apertados há pouco, que ainda valem por [BUFFER] s (na hora do congelamento, por exemplo). */
    private var querEsquivar = 0f
    private var querSimples = 0f
    private var querForte = 0f
    private var querUlt = 0f
    private var querPeito = 0f
    private var querPocao = 0f
    private var esquivaDx = 0f
    private var esquivaDy = 0f

    /** Os congelamentos recentes, no [relogio] (para o limite de 25% do tempo parado). */
    private val comecoDosCongelamentos = FloatArray(CONGELAMENTOS_GUARDADOS) { -99f }
    private val fimDosCongelamentos = FloatArray(CONGELAMENTOS_GUARDADOS) { -99f }
    private var ultimoCongelamento = 0

    /** A vida baixa: quando cruzou os 25%, quantos avisos já vibraram e quando vibra o próximo. */
    private var vidaBaixa = false
    private var avisosDaVidaBaixa = 0
    private var proximoAvisoDaVida = 0f

    init {
        fila.pedir(Vibracao.COMECO, 0f)
    }

    /**
     * O pulinho do herói para dentro da zona, no começo, se ele ficou perto da borda (ou fora dela): os
     * segundos que faltam e de onde ele saiu. Enquanto pula, ele não faz nada.
     */
    var pulinho = 0f
        private set
    var pulinhoDeX = 0f
        private set
    var pulinhoDeY = 0f
        private set

    /** O que aconteceu na luta até agora, para medir o equilíbrio. */
    val estatisticas = Estatisticas()

    /** O golpe normal do herói, quadro a quadro (veja [GolpesDoHeroi]). */
    internal val golpes = GolpesDoHeroi(this)

    /** A ult da arma do herói: a carga com a mira, o disparo e o que ela deixa (veja [UltsDoHeroi]). */
    internal val ults = UltsDoHeroi(this)

    /** Os dois botões de habilidade: o que está saindo agora e a última que saiu (veja [HabilidadesDoHeroi]). */
    internal val habilidades = HabilidadesDoHeroi(this)

    /** O golpe normal que o herói está dando agora, para a tela desenhar (null entre um e outro). */
    val golpeDoHeroi: GolpeDoHeroi? get() = golpes.atual

    /** O quadro (de 1/30 s) do golpe normal de agora, desde o começo do preparo; −1 entre um golpe e outro. */
    val golpeQuadro: Int get() = golpes.atual?.quadro ?: -1

    /** As fendas e o chão em brasa que os golpes do herói deixaram. */
    val chaoDoHeroi: List<ChaoDoHeroi> get() = golpes.chao

    /** Se a luta guarda o [registro] (só nos testes: a luta do jogo não guarda). */
    var registrando = false

    /** O que o herói fez, golpe a golpe, com o quadro (de 1/30 s) em que aconteceu. */
    val registro = mutableListOf<String>()

    internal fun registrar(evento: String) {
        if (registrando) registro += "${(tempo * 30f).roundToInt()} $evento"
    }

    /** Onde os monstros viram o herói pela última vez. */
    private var vistoX = heroi.x
    private var vistoY = heroi.y

    /** As fichas de cada pote que estão com os monstros agora, e quando saiu a última pesada. */
    private val fichasEmUso = IntArray(FichaDeAtaque.entries.size)
    private var inicioDaPesada = -99f

    /** Quando cada pote volta a dar ficha, depois de receber uma de volta (veja [DESCANSO_DO_POTE]). */
    private val poteLivreEm = FloatArray(FichaDeAtaque.entries.size)

    /** Quantas fichas do pote [f] estão com os monstros agora. */
    fun fichasEmUso(f: FichaDeAtaque): Int = fichasEmUso[f.ordinal]

    val vitoria get() = inimigos.none { it.vivo }
    val acabou get() = vitoria || fugiu || !heroi.vivo

    /** Os avisos no chão: os ataques que os monstros preparam e onde as bolas de fogo vão cair. */
    val avisos: List<Aviso> get() = inimigos.mapNotNull { it.aviso() } + tiros.mapNotNull { it.aviso() }

    /** O monstro que o herói ataca agora: o que o jogador escolheu, ou o mais perto que ele vê. */
    val alvo: Inimigo? get() = heroi.alvo?.takeIf { it.vivo } ?: maisPerto()

    private fun maisPerto(): Inimigo? = inimigos
        .filter { it.vivo && it.estado != Estado.DORMINDO }
        .minByOrNull { distancia(heroi.x, heroi.y, it.x, it.y) }

    /** Os monstros não veem o herói escondido há mais de [Emboscada.PERDE_DE_VISTA] s, a não ser bem de perto. */
    private fun veOHeroi(m: Inimigo) = !ults.tem(Reforco.SOMBRA) &&
        (heroi.escondidoHa < Emboscada.PERDE_DE_VISTA || distancia(heroi.x, heroi.y, m.x, m.y) < 20f)

    /** Avança a luta [segundos], em passos de no máximo [PASSO] s. */
    fun passo(segundos: Float, comando: Comando = Comando.NADA) {
        var falta = segundos
        var primeiro = true
        while (falta > 0f) {
            val dt = min(PASSO, falta)
            falta -= dt
            // Os botões valem uma vez só, no primeiro passo; a direção vale o tempo todo.
            avancar(dt, if (primeiro) comando else Comando(comando.dx, comando.dy, alvo = comando.alvo))
            primeiro = false
        }
    }

    private fun avancar(dtReal: Float, c: Comando) {
        // Depois da vitória, o herói ainda anda e as moedas ainda voam; fugir ou cair encerra tudo.
        if (fugiu || !heroi.vivo) return
        if (!vitoria) estatisticas.tempoReal += dtReal
        relogio += dtReal
        tremor = max(0f, tremor - dtReal)
        for (m in inimigos) {
            m.piscando = baixar(m.piscando, dtReal)
            m.tranco = baixar(m.tranco, dtReal)
            m.quebrou = baixar(m.quebrou, dtReal)
        }
        chute = max(0f, chute - dtReal)
        guardarBotoes(c, dtReal)
        // O congelamento e a ult carregando param a luta: só os efeitos andam.
        if (congelado > 0f || ults.carregando) {
            // A sobra do arredondamento não vira mais um passo parado.
            congelado -= dtReal
            if (congelado <= SOBRA) congelado = 0f
            if (ults.carregando) cargaDaUlt(c, dtReal)
            envelhecerEfeitos(dtReal)
            return
        }
        quemTreme = null
        // Na câmera lenta da vitória, tudo anda devagar.
        val dt = if (cameraLenta > 0f) {
            cameraLenta = max(0f, cameraLenta - dtReal)
            dtReal * CAMERA_LENTA
        } else {
            dtReal
        }
        if (!vitoria) estatisticas.tempoDeJogo += dt
        tempo += dt
        // Na câmera lenta da esquiva perfeita, só o herói anda no tempo normal.
        val dtMundo = if (lento > 0f) dt * LENTIDAO else dt
        lento = max(0f, lento - dt)
        azul = max(0f, azul - dt)
        heroiPasso(dt, c)
        if (!vitoria) encherAosPoucos(dt * Energia.POR_SEGUNDO)
        // O que a ult deixou (as ondas, as quedas, as zonas, os reforços) anda no tempo do herói.
        ults.passo(dt)
        for (m in inimigos.toList()) inimigoPasso(m, dtMundo)
        separar()
        tirosPasso(dtMundo)
        campo.fogo.passo(dtMundo)
        envelhecerEfeitos(dt)
        avisarDaVidaBaixa()
        // A borda da zona segura o herói: fugir é só pela pausa.
        segurarNaZona(zonaRaio, zonaRaio - 0.5f)
    }

    /** Desconta [dt] de um tempo que corre para zero; a sobra do arredondamento acaba nele (não vira mais um quadro). */
    private fun baixar(t: Float, dt: Float): Float = if (t - dt <= SOBRA) 0f else t - dt

    /**
     * Se o herói passou de [ate] do centro da zona, volta para [limite], e nunca para cima do que bloqueia: uma
     * esquiva na borda podia deixá-lo dentro de uma casa ou da água, sem como sair andando.
     */
    private fun segurarNaZona(ate: Float, limite: Float) {
        val h = heroi
        if (distanciaNaZona(h.x, h.y) <= ate && campo.podePisar(h.x, h.y)) return
        val (x, y) = pontoNaZona(h.x, h.y, limite) { px, py -> campo.podePisar(px, py) } ?: return
        h.x = x
        h.y = y
    }

    /** O ponto mais perto de ([x], [y]) em que o herói pode ficar: dentro da zona e fora do que bloqueia. */
    internal fun lugarSeguro(x: Float, y: Float): Pair<Float, Float>? =
        pontoNaZona(x, y, zonaRaio - 2f) { px, py -> campo.podePisar(px, py) }

    /**
     * A distância de ([x], [y]) ao centro da zona, medida como se ela fosse redonda: a vertical conta
     * dividida pelo [Aviso.ACHATAMENTO]. Até [zonaRaio], o ponto está dentro.
     */
    fun distanciaNaZona(x: Float, y: Float): Float {
        val dx = x - zonaX
        val dy = (y - zonaY) / Aviso.ACHATAMENTO
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Encurta o caminho de ([x0], [y0]) até ([x1], [y1]) para ele acabar dentro da zona, a [limite] do
     * centro. Devolve a parte do caminho que fica (1 é o caminho inteiro).
     */
    private fun ateABorda(x0: Float, y0: Float, x1: Float, y1: Float, limite: Float): Float {
        if (distanciaNaZona(x1, y1) <= limite) return 1f
        if (distanciaNaZona(x0, y0) > limite) return 0f
        var dentro = 0f
        var fora = 1f
        repeat(12) {
            val k = (dentro + fora) / 2f
            if (distanciaNaZona(x0 + (x1 - x0) * k, y0 + (y1 - y0) * k) <= limite) dentro = k else fora = k
        }
        return dentro
    }

    /**
     * O começo da luta: o herói perto da borda (a menos de [PERTO_DA_BORDA]) ou fora dela dá um pulinho para
     * dentro, e os monstros de fora entram pela borda mais perto, andando [ENTRADA] s (até lá, não atacam).
     * Quem dorme vai direto para dentro.
     */
    private fun prepararOComeco() {
        val h = heroi
        if (distanciaNaZona(h.x, h.y) > zonaRaio - PERTO_DA_BORDA) {
            pontoNaZona(h.x, h.y, zonaRaio - PERTO_DA_BORDA - 4f) { x, y -> campo.podePisar(x, y) }?.let { (x, y) ->
                pulinhoDeX = h.x
                pulinhoDeY = h.y
                pulinho = PULINHO
                h.x = x
                h.y = y
                vistoX = x
                vistoY = y
            }
        }
        val limite = zonaRaio - BORDA_DOS_MONSTROS
        for (m in inimigos) {
            val longe = distanciaNaZona(m.x, m.y)
            if (longe <= limite) continue
            val (x, y) = pontoNaZona(m.x, m.y, limite - 4f) { px, py -> pisavel(m, px, py) } ?: continue
            if (m.estado == Estado.DORMINDO) {
                m.x = x
                m.y = y
                continue
            }
            // Ele aparece logo fora da borda, na linha que vem do centro, e anda até o ponto de dentro.
            if (longe > zonaRaio + FORA_DA_ENTRADA) {
                val k = (zonaRaio + FORA_DA_ENTRADA) / longe
                m.x = zonaX + (m.x - zonaX) * k
                m.y = zonaY + (m.y - zonaY) * k
            }
            m.entradaDeX = m.x
            m.entradaDeY = m.y
            m.entradaX = x
            m.entradaY = y
            m.entrando = ENTRADA
            if (abs(x - m.x) > 0.5f) m.esquerda = x < m.x
        }
    }

    /** O monstro entrando na zona: anda em linha até o ponto de dentro, sem fazer mais nada. */
    private fun entrar(m: Inimigo, dt: Float) {
        m.entrando = max(0f, m.entrando - dt)
        val f = 1f - m.entrando / ENTRADA
        m.x = m.entradaDeX + (m.entradaX - m.entradaDeX) * f
        m.y = m.entradaDeY + (m.entradaY - m.entradaDeY) * f
    }

    /**
     * O ponto da zona, a até [limite] do centro, mais perto de ([x], [y]) em que [pode]: primeiro na linha
     * até o centro, depois em volta dela. Null se não achar nenhum.
     */
    private fun pontoNaZona(x: Float, y: Float, limite: Float, pode: (Float, Float) -> Boolean): Pair<Float, Float>? {
        val longe = distanciaNaZona(x, y)
        val k = if (longe > limite) limite / longe else 1f
        val bx = zonaX + (x - zonaX) * k
        val by = zonaY + (y - zonaY) * k
        for (passo in 0..12) {
            // Na linha até o centro, um pouco mais para dentro a cada passo; e, em volta, de 8 em 8 pixels.
            val f = 1f - passo * 0.07f
            val px = zonaX + (bx - zonaX) * f
            val py = zonaY + (by - zonaY) * f
            if (pode(px, py)) return px to py
            for (i in 0 until 8) {
                val a = i * PI.toFloat() / 4f
                val qx = px + cos(a) * 8f
                val qy = py + sin(a) * 8f
                if (distanciaNaZona(qx, qy) <= limite && pode(qx, qy)) return qx to qy
            }
        }
        return null
    }

    private fun envelhecerEfeitos(dt: Float) {
        for (e in efeitos) e.idade += dt
        efeitos.removeAll { it.idade >= it.duracao }
    }

    /** Guarda os botões apertados agora: eles valem por [BUFFER] s, até dar para usar. */
    private fun guardarBotoes(c: Comando, dt: Float) {
        querEsquivar = max(0f, querEsquivar - dt)
        querSimples = max(0f, querSimples - dt)
        querForte = max(0f, querForte - dt)
        querUlt = max(0f, querUlt - dt)
        querPeito = max(0f, querPeito - dt)
        querPocao = max(0f, querPocao - dt)
        if (c.esquivar) {
            querEsquivar = BUFFER
            esquivaDx = c.dx
            esquivaDy = c.dy
        }
        if (c.simples) querSimples = BUFFER
        if (c.forte) querForte = BUFFER
        if (c.ult) querUlt = BUFFER
        if (c.peito) querPeito = BUFFER
        if (c.pocao) querPocao = BUFFER
        if (c.alvo != null && c.alvo.vivo) heroi.alvo = c.alvo
        // Depois que a ult sai, a mira e a coroa ainda viram os canais (a labareda, a saraivada, a tempestade).
        if (!ults.carregando) {
            if (c.giro != 0) ults.girar(c.giro)
            if (c.mira != null) ults.mirar(c.mira, null, null)
        }
    }

    /**
     * Para a luta por [quadros] quadros de 1/30 s; [quem] treme no lugar. Não soma (vale o maior) e a luta
     * nunca fica parada mais que [PARADO_NA_JANELA] do tempo em [JANELA_DO_CONGELAMENTO] s.
     */
    internal fun congelar(quadros: Int, quem: Inimigo? = null) {
        var s = quadros / 30f
        if (s <= congelado) return
        val desde = relogio + s - JANELA_DO_CONGELAMENTO
        var usado = 0f
        for (i in 0 until CONGELAMENTOS_GUARDADOS) {
            val a = max(comecoDosCongelamentos[i], desde)
            val b = min(fimDosCongelamentos[i], relogio)
            if (b > a) usado += b - a
        }
        s = min(s, PARADO_NA_JANELA * JANELA_DO_CONGELAMENTO - usado)
        if (s <= congelado) return
        // O congelamento de agora, se havia, acaba aqui e começa o maior.
        if (congelado > 0f) fimDosCongelamentos[ultimoCongelamento] = relogio
        ultimoCongelamento = (ultimoCongelamento + 1) % CONGELAMENTOS_GUARDADOS
        comecoDosCongelamentos[ultimoCongelamento] = relogio
        fimDosCongelamentos[ultimoCongelamento] = relogio + s
        congelado = s
        quemTreme = quem
    }

    /** A tela treme com [forca] pixels por [duracao] s (fica o tremor mais forte). */
    internal fun tremer(forca: Float, duracao: Float) {
        if (forca < forcaDoTremor) return
        forcaInicialDoTremor = min(forca, TREMOR_MAXIMO)
        duracaoDoTremor = duracao
        tremor = duracao
    }

    /** O chute da câmera: 2 pixels na direção ([dx], [dy]) do golpe, voltando em [DURACAO_DO_CHUTE] s. */
    private fun chutar(dx: Float, dy: Float) {
        val n = sqrt(dx * dx + dy * dy)
        if (n < 0.01f) return
        chuteDx = dx / n * FORCA_DO_CHUTE
        chuteDy = dy / n * FORCA_DO_CHUTE
        chute = DURACAO_DO_CHUTE
    }

    /** Abaixo de 25% da vida, vibra o aviso; ele repete a cada 5 s, no máximo 2 vezes. */
    private fun avisarDaVidaBaixa() {
        val h = heroi
        if (!h.vivo || vitoria || h.vida >= h.vidaMax * VIDA_BAIXA) {
            vidaBaixa = false
            return
        }
        if (!vidaBaixa) {
            vidaBaixa = true
            avisosDaVidaBaixa = 0
            proximoAvisoDaVida = relogio
        }
        if (avisosDaVidaBaixa < 3 && relogio >= proximoAvisoDaVida) {
            fila.pedir(Vibracao.VIDA_BAIXA, relogio)
            avisosDaVidaBaixa++
            proximoAvisoDaVida = relogio + 5f
        }
    }

    // ---- O herói -------------------------------------------------------------------------------

    private fun heroiPasso(dt: Float, c: Comando) {
        val h = heroi
        // A fúria imortal e o frenesi batem 2 vezes mais rápido: a recarga e o golpe andam em dobro.
        h.faltaAtaque = max(0f, h.faltaAtaque - dt * ults.rapidez)
        h.faltaSimples = max(0f, h.faltaSimples - dt)
        h.faltaForte = max(0f, h.faltaForte - dt)
        h.faltaPeito = max(0f, h.faltaPeito - dt)
        h.faltaPocao = max(0f, h.faltaPocao - dt)
        h.golpe = max(0f, h.golpe - dt)
        if (h.duracaoDoEscudo > 0f) {
            h.duracaoDoEscudo = max(0f, h.duracaoDoEscudo - dt)
            if (h.duracaoDoEscudo == 0f) h.escudo = 0
        }
        // O Mago Elemental puxa a magia do ar: 1 por segundo.
        if (h.tipo == TipoDeArma.CAJADO) {
            magiaDoAr += dt * MAGIA_DO_MAGO
            if (magiaDoAr >= 1f) {
                val m = magiaDoAr.toInt()
                magiaDoAr -= m
                ganharMagia(m)
            }
        }
        h.invulneravel = max(0f, h.invulneravel - dt)
        h.apanhou = max(0f, h.apanhou - dt)
        h.curou = max(0f, h.curou - dt)
        h.esquiva.passo(dt)
        for (e in h.rastro) e.idade += dt
        h.rastro.removeAll { it.idade > DURACAO_DO_ECO }
        // No pulinho do começo, ele não faz nada (os botões ficam guardados).
        if (pulinho > 0f) {
            pulinho = max(0f, pulinho - dt)
            return
        }

        // A poção leva um instante para beber: ele anda devagar e não ataca. Esquivar cancela.
        if (querPocao > 0f && h.pocoes > 0 && h.vida < h.vidaMax && h.bebendo <= 0f && h.faltaPocao <= 0f &&
            h.arrancada <= 0f && h.empurrado <= 0f
        ) {
            querPocao = 0f
            h.bebendo = DURACAO_DA_POCAO
            golpes.cancelar()
            habilidades.cancelar()
        }

        // A esquiva: uma arrancada para onde ele anda (ou para a frente, se está parado). Empurrado, ele
        // não tem controle: a esquiva fica guardada e sai logo depois.
        if (querEsquivar > 0f && h.arrancada <= 0f && h.empurrado <= 0f && !ults.ocupado && h.esquiva.usar()) {
            querEsquivar = 0f
            h.bebendo = 0f
            golpes.cancelar()
            habilidades.cancelar()
            if (c.dx != 0f || c.dy != 0f) esquivar(c.dx, c.dy) else esquivar(esquivaDx, esquivaDy)
        }
        if (h.bebendo > 0f) {
            h.bebendo = max(0f, h.bebendo - dt)
            if (h.bebendo == 0f) beber()
        }

        if (h.empurrado > 0f) {
            val passo = min(dt, h.empurrado)
            h.empurrado -= passo
            val d = campo.deslizar(h.x, h.y, h.empurraoX, h.empurraoY, h.rapidezDoEmpurrao * passo)
            h.x = d.x
            h.y = d.y
            // O empurrão nunca tira o herói da zona: fugir é só pela pausa.
            segurarNaZona(zonaRaio - 2f, zonaRaio - 2f)
        } else if (h.arrancada > 0f) {
            val passo = min(dt, h.arrancada)
            h.arrancada -= passo
            val d = campo.deslizar(h.x, h.y, h.arrancadaX, h.arrancadaY, VELOCIDADE_DA_ARRANCADA * passo)
            h.x = d.x
            h.y = d.y
            // O rastro: uma cópia a cada passo; a tela mostra as de 2 e 4 quadros atrás.
            h.rastro += Eco(h.x, h.y, h.esquerda)
            if (d.distancia < VELOCIDADE_DA_ARRANCADA * passo * 0.5f) h.arrancada = 0f
        } else if (!ults.ocupado) {
            andar(dt, c)
        } else {
            h.andando = false
        }

        // Escondido no trigo ou num arbusto? Logo depois de atacar, não.
        h.revelado = max(0f, h.revelado - dt)
        h.escondidoHa = if (h.revelado <= 0f && campo.esconde(h.x, h.y)) h.escondidoHa + dt else 0f
        // Os monstros ainda o veem no primeiro segundo escondido: a última posição vista já é no meio do trigo.
        if (h.escondidoHa < Emboscada.PERDE_DE_VISTA && !ults.tem(Reforco.SOMBRA)) {
            vistoX = h.x
            vistoY = h.y
        }

        // O fogo do chão queima, a água rasa apaga.
        val col = Campo.tile(h.x)
        val lin = Campo.tile(h.y)
        if (campo.fogo.queimando(col, lin)) h.queimando = Incendio.QUEIMADURA
        if (campo.aguaRasa(col, lin)) h.queimando = 0f
        if (h.queimando > 0f) {
            h.queimando = max(0f, h.queimando - dt)
            fogoNoHeroi += Incendio.DANO_POR_SEGUNDO * h.vidaMax * dt
            if (fogoNoHeroi >= 1f) {
                val d = fogoNoHeroi.toInt()
                fogoNoHeroi -= d
                ferirHeroi(d, h.x, h.y, deFogo = true)
            }
        }

        if (h.bebendo > 0f || h.empurrado > 0f) return
        val livre = !ults.ocupado
        if (querSimples > 0f && habilidades.comecar(false, c, avisa = querSimples >= BUFFER - SOBRA)) querSimples = 0f
        if (querForte > 0f && habilidades.comecar(true, c, avisa = querForte >= BUFFER - SOBRA)) querForte = 0f
        if (livre && querUlt > 0f && ult()) querUlt = 0f
        if (querPeito > 0f && peito()) querPeito = 0f
        golpes.passo(dt * ults.rapidez)
        habilidades.passo(dt * ults.rapidez, c)
        // Saltando, correndo, num canal da ult ou no meio de uma habilidade, ele não dá golpes normais.
        if (livre && !ults.canalizando && habilidades.atual == null) atacar()
    }

    private var fogoNoHeroi = 0f

    /** A parte da energia que ainda não fechou um ponto (a do tempo e a da vida perdida). */
    private var restoDaEnergia = 0f
    private var magiaDoAr = 0f

    private fun beber() {
        val h = heroi
        h.pocoes--
        h.faltaPocao = RECARGA_DA_POCAO
        estatisticas.pocoes++
        val cura = min(h.vidaMax - h.vida, (h.vidaMax * h.curaDaPocao).roundToInt())
        h.vida += cura
        h.curou = PISCADA_DA_CURA
        numero(h.x, h.y - 24f, "+${Paridade.milhar(cura)}", TipoDeNumero.CURA)
    }

    private fun esquivar(paraX: Float, paraY: Float) {
        val h = heroi
        var dx = paraX
        var dy = paraY
        if (dx == 0f && dy == 0f) dx = if (h.esquerda) -1f else 1f
        val n = sqrt(dx * dx + dy * dy)
        h.arrancadaX = dx / n
        h.arrancadaY = dy / n
        h.arrancada = Esquiva.DISTANCIA / VELOCIDADE_DA_ARRANCADA
        h.invulneravel = Esquiva.INVULNERAVEL
        if (dx != 0f) h.esquerda = dx < 0f
        h.rastro += Eco(h.x, h.y, h.esquerda)
        estatisticas.esquivas++
        // Escapou de um ataque marcado? Perto do golpe, é a esquiva perfeita. Cada golpe só vale uma vez de cada
        // jeito: com tantas cargas, ir e voltar dentro da mesma área encheria a ult sozinho.
        var perfeita = false
        var desviou = false
        for (m in inimigos) {
            val a = m.areaDoGolpe() ?: continue
            if (!a.dentro(h.x, h.y)) continue
            val agora = if (Esquiva.perfeita(m.faltaParaOGolpe, estavaNaArea = true)) Desvio.PERFEITO else Desvio.COMUM
            if (agora <= m.esquivado) continue
            if (agora == Desvio.PERFEITO) perfeita = true
            if (m.esquivado == Desvio.NENHUM) desviou = true
            m.esquivado = agora
        }
        for (t in tiros) {
            val a = t.aviso() ?: continue
            if (!a.dentro(h.x, h.y)) continue
            val agora = if (Esquiva.perfeita(t.faltaParaCair, estavaNaArea = true)) Desvio.PERFEITO else Desvio.COMUM
            if (agora <= t.esquivado) continue
            if (agora == Desvio.PERFEITO) perfeita = true
            if (t.esquivado == Desvio.NENHUM) desviou = true
            t.esquivado = agora
        }
        when {
            perfeita -> {
                estatisticas.perfeitas++
                ganharEnergia(Esquiva.ENERGIA_PERFEITA)
                h.critico = true
                lento = DURACAO_DA_LENTIDAO
                azul = DURACAO_DA_LENTIDAO
                numero(h.x, h.y - 26f, "PERFEITA!", TipoDeNumero.PERFEITA)
                fila.pedir(Vibracao.PERFEITA, relogio)
            }
            desviou -> ganharEnergia(Energia.POR_DESVIO)
        }
    }

    private fun andar(dt: Float, c: Comando) {
        val h = heroi
        var dx = c.dx
        var dy = c.dy
        val alvo = alvo
        // Sem direção, o herói vai sozinho até o alvo que o jogador tocou, até ficar ao alcance.
        val noGesto = habilidades.atual != null
        val sozinho = !noGesto && dx == 0f && dy == 0f && alvo != null && alvo === h.alvo && (!aoAlcance(alvo) || tiroBloqueado(alvo))
        if (sozinho && alvo != null) {
            rumoDoHeroi(alvo)
            dx = rumoX - h.x
            dy = rumoY - h.y
        }
        val n = sqrt(dx * dx + dy * dy)
        h.andando = n > 0f
        if (n == 0f) return
        // No meio de uma habilidade, ele continua virado para onde ela vai.
        if (abs(dx) > 0.01f && !noGesto) h.esquerda = dx < 0f
        val bebendo = if (h.bebendo > 0f) 0.5f else 1f
        val asas = if (h.ataque.tem(Especial.ASAS) && golpes.atacando()) 1.1f else 1f
        val v = VELOCIDADE_DO_HEROI * h.velocidade * h.ataque.velocidadeDoHeroi * asas * bebendo * campo.velocidade(h.x, h.y) *
            ults.passoDoHeroi * habilidades.passoDoHeroi * dt
        val ux = dx / n
        val uy = dy / n
        // Na borda da zona, ele desliza por ela: fugir é só pela pausa.
        if (!sozinho) {
            moverNaZona(ux * v, uy * v)
            return
        }
        if (moverNaZona(ux * v, uy * v) >= v * 0.5f) return
        // Indo sozinho até o alvo, contorna o que estiver no caminho (uma cerca, uma pedra).
        for (a in DESVIOS) for (k in 0..1) {
            val sinal = if (k == 0) desvioDoHeroi else -desvioDoHeroi
            val gx = ux * cos(a * sinal) - uy * sin(a * sinal)
            val gy = ux * sin(a * sinal) + uy * cos(a * sinal)
            if (moverNaZona(gx * v, gy * v) >= v * 0.5f) {
                desvioDoHeroi = sinal
                return
            }
        }
    }

    /** Para que lado o herói contorna os obstáculos (1 ou −1): o último que serviu. */
    private var desvioDoHeroi = 1f

    /** Para onde o herói anda, indo sozinho até o alvo, e até quando vale essa conta. */
    private var rumoX = 0f
    private var rumoY = 0f
    private var rumoAte = -1f
    private var rumoDoAlvo: Inimigo? = null

    /** Em linha reta, se dá; senão, pelo caminho mais curto em volta do que estiver no meio. */
    private fun rumoDoHeroi(alvo: Inimigo) {
        val h = heroi
        if (campo.linhaLivre(h.x, h.y, alvo.x, alvo.y)) {
            rumoX = alvo.x
            rumoY = alvo.y
            rumoAte = -1f
            return
        }
        if (tempo < rumoAte && rumoDoAlvo === alvo) return
        val r = campo.rumo(h.x, h.y, alvo.x, alvo.y)
        rumoX = r?.first ?: alvo.x
        rumoY = r?.second ?: alvo.y
        rumoAte = tempo + REFAZ_O_RUMO
        rumoDoAlvo = alvo
    }

    /** Move o herói como [mover], mas sem sair da zona: na borda, ele desliza por ela. Devolve quanto andou. */
    internal fun moverNaZona(mx: Float, my: Float): Float {
        val h = heroi
        val x0 = h.x
        val y0 = h.y
        mover(mx, my)
        val longe = distanciaNaZona(h.x, h.y)
        val limite = zonaRaio - 2f
        // Só corrige quem vai para fora: de volta para dentro, sempre pode.
        if (longe > limite && longe > distanciaNaZona(x0, y0)) {
            val k = limite / longe
            val x = zonaX + (h.x - zonaX) * k
            val y = zonaY + (h.y - zonaY) * k
            if (campo.podePisar(x, y)) {
                h.x = x
                h.y = y
            } else {
                h.x = x0
                h.y = y0
            }
        }
        return distancia(x0, y0, h.x, h.y)
    }

    /** Move o herói, deslizando pelas paredes: tenta o x e o y separados. Devolve quanto andou. */
    private fun mover(mx: Float, my: Float): Float {
        val h = heroi
        val x0 = h.x
        val y0 = h.y
        if (campo.podePisar(h.x + mx, h.y)) h.x += mx
        if (campo.podePisar(h.x, h.y + my)) h.y += my
        return distancia(x0, y0, h.x, h.y)
    }

    /** Se o tiro do herói até o monstro bate numa árvore ou pedra no meio do caminho. */
    internal fun tiroBloqueado(m: Inimigo) =
        heroi.ataque.aDistancia && !m.especie.voa && campo.linhaDeTiro(heroi.x, heroi.y, m.x, m.y) != null

    /** Se o monstro está ao alcance do ataque normal do herói (mais [extra] pixels). */
    fun aoAlcance(m: Inimigo, extra: Float = 0f) =
        distancia(heroi.x, heroi.y, m.x, m.y) <= heroi.ataque.alcance + m.raio + extra || encostado(m)

    /**
     * O monstro [m] está encostado no corpo do herói (veja [corpo]): qualquer arma o alcança, mesmo a curta
     * contra quem voa em cima (o corpo o deixa mais longe de cima para baixo).
     */
    internal fun encostado(m: Inimigo) = m.vivo && noCorpo(m, m.x, m.y) <= corpo(m) + ENCOSTADO

    internal fun virarPara(m: Inimigo) {
        if (abs(m.x - heroi.x) > 1f) heroi.esquerda = m.x < heroi.x
    }

    /**
     * O ataque normal, sozinho, no alvo que estiver ao alcance: começa o golpe da arma, que acerta (ou solta
     * o tiro) alguns quadros depois (veja [GolpesDoHeroi]).
     */
    private fun atacar() {
        val h = heroi
        if (h.faltaAtaque > 0f || h.arrancada > 0f || golpes.atual != null) return
        val m = alvo ?: return
        if (!aoAlcance(m)) return
        // Atrás de uma árvore ou pedra: não adianta atirar.
        if (tiroBloqueado(m)) return
        golpes.comecar(m)
    }

    /** O crítico causa 1,5 vez o dano; o do Arqueiro, o dobro. */
    internal fun multiplicadorDoCritico() = if (heroi.tipo == TipoDeArma.ARCO) 2f else 1.5f

    /** Um golpe normal acertou. */
    internal fun golpeQueAcertou() = ganharEnergia(Energia.POR_GOLPE)

    /** O empurrãozinho de cada golpe: o lacaio vai 10 px, o comum 4; ele só desliza, sem bater em nada. */
    internal fun empurrinho(m: Inimigo, deX: Float, deY: Float) {
        val ate = when (m.especie.papel) {
            Papel.LACAIO -> EMPURRAO_NO_LACAIO
            Papel.COMUM, Papel.ATIRADOR, Papel.CONJURADOR -> EMPURRAO_NO_COMUM
            else -> 0f
        }
        if (ate <= 0f || m.quebrado) return
        val d = campo.deslizar(m.x, m.y, m.x - deX, m.y - deY, ate, m.especie.voa && !m.especie.voaBaixo)
        val k = ateABorda(m.x, m.y, d.x, d.y, zonaRaio - BORDA_DOS_MONSTROS)
        m.x += (d.x - m.x) * k
        m.y += (d.y - m.y) * k
    }

    /**
     * O dano de um golpe do herói depois da defesa do monstro e da diferença de nível. A marca e as rachaduras
     * das armas aumentam o dano.
     */
    internal fun danoNoMonstro(m: Inimigo, bruto: Float): Int {
        // No descanso depois de um golpe, o monstro leva mais: é a hora de punir. Quebrado, mais ainda.
        val descanso = if (m.estado == Estado.DESCANSANDO) DESCANSO else 1f
        val quebrado = if (m.quebrado) 1f + Postura.QUEBRADO else 1f
        val armas = (1f + m.marca) * (1f + RACHADURA * m.rachaduras) * (if (ults.tem(Reforco.GRITO)) 1f + UltsDoHeroi.NO_GRITO else 1f)
        return max(1, (bruto * descanso * quebrado * armas * (1f - m.defesa) * Paridade.danoDoHeroi(Paridade.diferenca(m.nivel, heroi.nivel))).roundToInt())
    }

    internal fun ganharEnergia(quanto: Int) {
        heroi.energia = min(Energia.MAXIMA, heroi.energia + quanto)
    }

    /** Soma uma parte de ponto de energia; ela só entra na barra quando fecha pontos inteiros. */
    private fun encherAosPoucos(quanto: Float) {
        restoDaEnergia += quanto
        if (restoDaEnergia < 1f) return
        val pontos = restoDaEnergia.toInt()
        restoDaEnergia -= pontos
        ganharEnergia(pontos)
    }

    internal fun ganharMagia(quanto: Int) {
        heroi.magia = min(heroi.magiaMax, heroi.magia + quanto)
    }

    /**
     * A ult: com a energia cheia, a luta para e a tela escurece [CARGA_DA_ULT] s (o arco élfico, [CARGA_DO_ARCO_ELFICO]), menos o
     * herói, que carrega; a forma da ult aparece no chão, na mira. Mirando, a carga espera até [CARGA_MAXIMA]. Depois
     * ela sai com a forma e o que a arma faz (veja [UltsDoHeroi]). Devolve se começou.
     */
    private fun ult(): Boolean {
        val h = heroi
        if (!h.ultPronta || ults.carregando) return false
        // As de alvo precisam de um monstro ao alcance: sem ele, a energia fica guardada.
        if (!ults.podeComecar()) {
            if (querUlt >= BUFFER - SOBRA) numero(h.x, h.y - 26f, "LONGE", TipoDeNumero.AVISO)
            return false
        }
        h.energia = 0
        estatisticas.ults++
        golpes.cancelar()
        habilidades.cancelar()
        val carga = if (ults.arma == Arma.ARCO_ELFICO) CARGA_DO_ARCO_ELFICO else CARGA_DA_ULT
        h.golpe = carga + DURACAO_DO_GOLPE
        ults.comecar(carga)
        fila.pedir(Vibracao.ULT, relogio)
        return true
    }

    /** A carga da ult, com a luta parada: a mira, a coroa, o toque num monstro, o cancelar e o soltar já. */
    private fun cargaDaUlt(c: Comando, dt: Float) {
        if (c.cancelarUlt) {
            cancelarUlt()
            return
        }
        when {
            c.giro != 0 -> ults.girar(c.giro)
            c.mira != null || c.alvo != null -> ults.mirar(c.mira, c.alcanceDaMira, c.alvo)
        }
        // Tocar a ult de novo solta na hora.
        if (c.ult) {
            querUlt = 0f
            ults.soltarAgora()
        }
        if (ults.passoDaCarga(dt)) soltarUlt()
    }

    private fun soltarUlt() {
        val h = heroi
        h.golpe = DURACAO_DO_GOLPE * 2.5f
        lento = max(lento, 0.4f)
        ults.soltar()
    }

    /** A carga foi cancelada: nada sai e a energia volta inteira. */
    private fun cancelarUlt() {
        ults.cancelar()
        heroi.energia = Energia.MAXIMA
        heroi.golpe = 0f
        estatisticas.ults--
        querUlt = 0f
    }

    /** A habilidade do peito: um escudo que segura o dano por um tempo. Devolve se saiu. */
    private fun peito(): Boolean {
        val h = heroi
        if (h.recargaPeito <= 0f || h.faltaPeito > 0f) return false
        h.faltaPeito = h.recargaPeito
        h.escudo = max(1, (h.vidaMax * ESCUDO).roundToInt())
        h.duracaoDoEscudo = DURACAO_DO_ESCUDO
        ganharEnergia(Energia.POR_HABILIDADE)
        numero(h.x, h.y - 28f, "ESCUDO", TipoDeNumero.AVISO)
        return true
    }

    /**
     * O herói apanha. A esquiva e o escudo protegem; levar dano zera o combo e enche a energia. O golpe [leve]
     * treme pouco a tela e não vibra; o pesado treme mais e dá um chute na câmera.
     */
    private fun ferirHeroi(
        dano: Int,
        deX: Float,
        deY: Float,
        deFogo: Boolean = false,
        magico: Boolean = false,
        leve: Boolean = false,
        /** O monstro que bateu (o escudo de escamas devolve uma parte a ele). */
        quem: Inimigo? = null,
        /** Veio de um tiro (a riposta só revida golpes de perto). */
        tiro: Boolean = false,
    ): Boolean {
        val h = heroi
        // Ganha a luta, acabou o perigo: o fogo que sobrou no trigo só queima o chão.
        if (vitoria) return false
        if (!deFogo && h.invulneravel > 0f) return false
        // Os reforços da ult seguram, revidam ou diminuem o golpe.
        @Suppress("NAME_SHADOWING")
        val dano = ults.aoApanhar(dano, deX, deY, quem, tiro, deFogo)
        if (dano <= 0) return false
        // O escudo do martelo segura parte do golpe de frente, enquanto o herói ataca.
        val passa = if (deFogo) dano else golpes.bloquear(dano, deX, deY, quem)
        // A defesa segura os golpes físicos; a resistência, os mágicos e os de fogo.
        val reducao = if (magico) h.resistencia else h.defesa
        var resto = if (deFogo) passa else max(1, (passa * (1f - reducao)).roundToInt())
        if (h.escudo > 0) {
            val segura = min(h.escudo, resto)
            h.escudo -= segura
            resto -= segura
            if (resto == 0) {
                numero(h.x, h.y - 26f, "0", TipoDeNumero.AVISO)
                return true
            }
        }
        // A fúria imortal não deixa cair abaixo de 1; o milagre levanta o herói uma vez.
        h.vida = max(min(h.vida, ults.vidaMinima), h.vida - resto)
        if (h.vida == 0) ults.levantar()
        ults.depoisDeApanhar(resto, quem)
        estatisticas.danoRecebido += resto
        if (!deFogo) estatisticas.golpesLevados++
        // O fogo que pinga não pisca: o corpo e a arma continuam à vista, com as labaredas por cima.
        if (!deFogo) h.apanhou = PISCADA_DO_HEROI
        if (!deFogo) {
            h.combo.levouDano()
            golpes.apanhou()
            if (!leve && h.bebendo > 0f) {
                // O golpe pesado tira a poção da boca: ela não se perde, mas o tempo de beber, sim (e a recarga não corre).
                h.bebendo = 0f
                numero(h.x, h.y - 30f, "ENGASGOU!", TipoDeNumero.AVISO)
            }
            val parte = resto.toFloat() / h.vidaMax
            if (parte >= GOLPE_QUE_PARA) congelar(3)
            if (leve) {
                tremer(1f, 0.1f)
            } else {
                tremer(2f, 0.2f)
                chutar(h.x - deX, h.y - deY)
                when {
                    parte >= GOLPE_FORTE_NO_HEROI -> fila.pedir(Vibracao.GOLPE_FORTE, relogio)
                    parte >= GOLPE_QUE_PARA -> fila.pedir(Vibracao.GOLPE_MEDIO, relogio)
                }
            }
        }
        // A energia também enche apanhando: 1 a cada [Energia.VIDA_POR_PONTO]% da vida máxima perdida.
        encherAosPoucos(resto * 100f / h.vidaMax / Energia.VIDA_POR_PONTO)
        if (deFogo) {
            numeroQuePinga(h, h.x, h.y - 24f, resto, TipoDeNumero.FOGO, sinal = "-")
        } else {
            numero(h.x + (h.x - deX).coerceIn(-4f, 4f), h.y - 24f, "-${Paridade.milhar(resto)}", TipoDeNumero.NO_HEROI)
        }
        return true
    }

    // ---- Os monstros ---------------------------------------------------------------------------

    /** O dano de um golpe do monstro: a % da vida de referência do nível dele, e a diferença de nível. */
    private fun danoDoGolpe(m: Inimigo, porcento: Float) = max(
        1,
        (
            min(porcento * NivelDoMonstro.fatorDoDano(m.nivel), TETO_DO_GOLPE) * m.forca * Paridade.danoDoMonstro(Paridade.diferenca(m.nivel, heroi.nivel)) *
                (if (m.fraco > 0f) 1f - m.fraqueza else 1f)
            ).roundToInt(),
    )

    /**
     * Um monstro leva dano: pisca de branco 2 quadros (o crítico, mais 1 de amarelo). Os golpes seguidos no
     * mesmo monstro viram um número só. Morto, ele vira fumaça e solta moedas; o último a cair para a luta um
     * instante e deixa a câmera lenta.
     */
    internal fun ferir(m: Inimigo, dano: Int, critico: Boolean, deFogo: Boolean = false, porTempo: TipoDeNumero? = null) {
        if (!m.vivo) return
        // O dano por tempo das armas (o sangramento, o veneno, a queimadura) é como o do fogo: não pisca.
        val semPiscar = deFogo || porTempo != null
        estatisticas.danoCausado += min(dano, m.vida)
        if (!semPiscar) estatisticas.maiorGolpe = max(estatisticas.maiorGolpe, dano)
        m.vida = max(0, m.vida - dano)
        m.apanhouEm = relogio
        if (!semPiscar) {
            m.piscando = if (critico) PISCADA_DO_CRITICO else PISCADA_DO_GOLPE
            m.piscadaCritica = critico
            // Depois do branco, o tranco: ele vai 2 pixels para trás e volta.
            val dx = m.x - heroi.x
            val dy = m.y - heroi.y
            val d = sqrt(dx * dx + dy * dy)
            m.tranco = TRANCO
            m.trancoX = if (d < 0.01f) (if (m.esquerda) 1f else -1f) else dx / d
            m.trancoY = if (d < 0.01f) 0f else dy / d
        }
        val tipo = when {
            porTempo != null -> porTempo
            deFogo -> TipoDeNumero.FOGO
            critico -> TipoDeNumero.CRITICO
            else -> TipoDeNumero.DANO
        }
        val junto = if (semPiscar) null else efeitos.lastOrNull {
            it is Efeito.Numero && it.dono === m && it.idade < JUNTA_NUMEROS &&
                (it.tipo == TipoDeNumero.DANO || it.tipo == TipoDeNumero.CRITICO)
        } as Efeito.Numero?
        if (semPiscar) {
            numeroQuePinga(m, m.x, m.y - 22f - m.altura, dano, tipo)
        } else if (junto != null) {
            junto.valor += dano
            // O número que já estava cresce e volta para perto de onde nasceu, em vez de outro empilhar em cima.
            junto.cresceu = relogio
            junto.idade = min(junto.idade, JUNTA_NUMEROS / 3f)
            if (critico) junto.tipo = TipoDeNumero.CRITICO
            junto.texto = Paridade.milhar(junto.valor) + if (junto.tipo == TipoDeNumero.CRITICO) "!" else ""
        } else {
            numero(m.x + (sorte.nextFloat() - 0.5f) * 6f, m.y - 22f - m.altura, Paridade.milhar(dano) + if (critico) "!" else "", tipo, m, dano)
        }
        // O espantalho acorda com o primeiro golpe.
        if (m.estado == Estado.DORMINDO) mudar(m, Estado.ANDANDO)
        if (m.vida == 0) {
            mudar(m, Estado.MORTO)
            if (heroi.alvo === m) heroi.alvo = null
            val valor = Progressao.ouroDoMonstro(m.nivel, m.peso, bonusDeOuro)
            if (valor > 0) {
                ouro += valor
                efeitos += Efeito.Moeda(m.x, m.y - m.altura, valor)
            }
            efeitos += Efeito.Morte(m.x, m.y, m.especie, m.altura, m.esquerda)
            if (m.especie == Especie.CORVO) efeitos += Efeito.Penas(m.x, m.y - m.altura)
            val papel = m.especie.papel
            if (papel == Papel.ELITE) fila.pedir(Vibracao.ELITE_MORRE, relogio)
            if (papel == Papel.CHEFE) fila.pedir(Vibracao.CHEFE_MORRE, relogio)
            // A morte da elite, do chefe ou do último monstro: a luta para um instante e fica lenta.
            if (vitoria || papel == Papel.ELITE || papel == Papel.CHEFE) {
                congelar(4, m)
                cameraLenta = CAMERA_LENTA_DA_VITORIA
            }
        }
    }

    /**
     * Empurra o monstro para longe de ([deX], [deY]). Contra uma árvore, pedra, cerca ou casa, ele leva o dano
     * do impacto e fica tonto (veja [baterNoObstaculo]); na água rasa, fica encharcado; no fogo, começa a
     * queimar. O bruto e a elite só vão quando estão quebrados, e o chefe nunca (veja [Postura.empurrao]).
     */
    internal fun empurrar(m: Inimigo, deX: Float, deY: Float, distancia: Float, danoDoGolpe: Int) {
        val ate = Postura.empurrao(m.especie.papel, distancia, m.quebrado)
        if (ate <= 0f) return
        val r = Empurrao.aplicar(campo, m.x, m.y, m.x - deX, m.y - deY, ate, m.especie)
        // O empurrão para na borda da zona; se parou antes do obstáculo, não bate nele.
        val k = ateABorda(m.x, m.y, r.x, r.y, zonaRaio - BORDA_DOS_MONSTROS)
        m.x += (r.x - m.x) * k
        m.y += (r.y - m.y) * k
        if (r.bateuEm != null && k >= 1f) {
            val impacto = max(1, (danoDoGolpe * Empurrao.IMPACTO).roundToInt())
            efeitos += Efeito.Impacto(m.x + (m.x - deX).coerceIn(-6f, 6f), m.y - 6f, fogo = false, demonio = m.especie.demonio)
            tremer(2f, 0.25f)
            ferir(m, impacto, critico = false)
            if (m.vivo) baterNoObstaculo(m, r.tonto)
        }
        if (r.encharcado) {
            m.encharcado = ENCHARCADO
            m.queimando = 0f
        }
        if (r.pegouFogo) m.queimando = Incendio.QUEIMADURA
    }

    /**
     * Empurrado contra uma árvore, pedra, cerca ou casa, o monstro fica tonto, mas só uma vez a cada
     * [Postura.SEM_TONTO] s: os empurrões seguintes só machucam. Na elite e no chefe, é controle (veja [Postura.controle]).
     */
    private fun baterNoObstaculo(m: Inimigo, segundos: Float) {
        if (m.semTonto > 0f || m.imuneAControle > 0f) return
        val papel = m.especie.papel
        val s = Postura.controle(papel, segundos)
        m.semTonto = s + Postura.SEM_TONTO
        val imune = Postura.imuneDepoisDoControle(papel)
        if (imune > 0f) m.imuneAControle = s + imune
        atordoar(m, s)
    }

    /** Deixa o monstro tonto por [segundos] (quem já está tonto fica pelo maior dos dois tempos). */
    internal fun atordoar(m: Inimigo, segundos: Float, aviso: String = "TONTO!", tipo: TipoDeNumero = TipoDeNumero.AVISO) {
        m.tonto = if (m.estado == Estado.TONTO) max(m.tonto, segundos) else segundos
        m.encolhido = 0f
        mudar(m, Estado.TONTO)
        numero(m.x, m.y - 30f - m.altura, aviso, tipo)
    }

    /**
     * O dano de postura de um golpe do herói. Zerada, a postura quebra; senão, o golpe pode fazer o monstro
     * perder o golpe que prepara (veja [Postura.interrompe]), a não ser que ele esteja firme.
     */
    internal fun danoDePostura(m: Inimigo, quanto: Float) {
        if (!m.vivo || m.quebrado || quanto <= 0f) return
        m.semDanoDePostura = 0f
        m.postura = max(0f, m.postura - quanto)
        when {
            m.postura <= 0f -> quebrar(m)
            m.estado == Estado.PREPARANDO && !m.firme && Postura.interrompe(m.especie.papel, m.postura, m.posturaMax) -> interromper(m)
        }
    }

    /** A postura quebrou: atordoado, levando mais dano, piscando de laranja. */
    private fun quebrar(m: Inimigo) {
        estatisticas.quebras++
        val papel = m.especie.papel
        if (papel == Papel.CHEFE) m.quebras++
        m.postura = 0f
        m.quebrado = true
        m.quebrou = PISCADA_DA_QUEBRA
        m.interrupcoes = 0
        tremer(2f, TREMOR_DA_QUEBRA)
        congelar(4, m)
        fila.pedir(Vibracao.QUEBRA, relogio)
        atordoar(m, Postura.quebra(papel), "QUEBROU!", TipoDeNumero.QUEBROU)
    }

    /** Acabou a quebra: a barra volta cheia (a do chefe, maior a cada quebra). */
    private fun recompor(m: Inimigo) {
        m.quebrado = false
        m.posturaMax = m.especie.postura * (1f + Postura.CRESCE_NO_CHEFE * m.quebras)
        m.postura = m.posturaMax
        m.semDanoDePostura = 0f
    }

    /** O golpe do herói fez o monstro perder o golpe que preparava: ele encolhe um instante e tenta de novo depois. */
    private fun interromper(m: Inimigo) {
        estatisticas.interrupcoes++
        m.interrupcoes++
        mudar(m, Estado.ANDANDO)
        m.encolhido = Postura.ENCOLHE
    }

    /** Troca o estado do monstro. Saindo do golpe (tonto, morto, fugindo), ele devolve a ficha. */
    private fun mudar(m: Inimigo, estado: Estado) {
        val noGolpe = estado == Estado.PREPARANDO || estado == Estado.ATACANDO || estado == Estado.DESCANSANDO
        if (!noGolpe && m.golpe != null) encerrarGolpe(m)
        if (m.estado == Estado.TONTO && estado != Estado.TONTO && m.quebrado) recompor(m)
        if (!m.especie.voa) m.altura = 0f
        m.estado = estado
        m.tempo = 0f
        m.acertou = false
    }

    private fun inimigoPasso(m: Inimigo, dt: Float) {
        m.tempo += dt
        m.encharcado = max(0f, m.encharcado - dt)
        if (!m.vivo) return
        if (m.entrando > 0f) return entrar(m, dt)
        if (!golpes.estados(m, dt)) return
        if (!ults.estados(m, dt)) return
        for (i in m.recargas.indices) m.recargas[i] = max(0f, m.recargas[i] - dt)
        m.semTonto = max(0f, m.semTonto - dt)
        m.imuneAControle = max(0f, m.imuneAControle - dt)
        // A postura volta sozinha depois de um tempo sem apanhar.
        if (!m.quebrado) {
            m.semDanoDePostura += dt
            if (m.semDanoDePostura >= Postura.VOLTA_DEPOIS && m.postura < m.posturaMax) {
                m.postura = min(m.posturaMax, m.postura + m.posturaMax * Postura.VOLTA_POR_SEGUNDO * dt)
            }
        }
        if (m.especie.voa) {
            val base = when {
                // Quem luta como o corvo desce no mergulho e pousa no descanso.
                m.especie.jeito == Especie.CORVO && m.estado == Estado.ATACANDO -> 3f
                m.especie.jeito == Especie.CORVO && m.estado == Estado.DESCANSANDO -> 0f
                else -> Inimigo.ALTURA_DO_VOO
            }
            m.altura += (base - m.altura) * min(1f, dt * 8f)
        }

        // O fogo: quem anda no chão pega fogo no trigo em chamas; a água apaga.
        val col = Campo.tile(m.x)
        val lin = Campo.tile(m.y)
        if (!m.especie.voa) {
            if (campo.fogo.queimando(col, lin)) m.queimando = Incendio.QUEIMADURA
            if (campo.aguaRasa(col, lin)) m.queimando = 0f
        }
        if (m.queimando > 0f) {
            m.queimando = max(0f, m.queimando - dt)
            m.fogoAcumulado += Incendio.DANO_POR_SEGUNDO * m.vidaMax * m.especie.contraFogo * dt * 2f
            if (m.fogoAcumulado >= 1f) {
                val d = m.fogoAcumulado.toInt()
                m.fogoAcumulado -= d
                ferir(m, d, critico = false, deFogo = true)
                if (!m.vivo) return
            }
            // O espantalho (e o que mais for de palha ou de lenha) pegando fogo corre sem rumo e o espalha.
            if (m.especie.jeito == Especie.ESPANTALHO && m.especie.contraFogo > 1f && m.especie.papel != Papel.ELITE && m.estado != Estado.FUGINDO && m.estado != Estado.TONTO) {
                mudar(m, Estado.FUGINDO)
                m.angulo = sorte.nextFloat() * 2f * PI.toFloat()
            }
        }

        // Encolhido, depois de perder o golpe, ele não faz nada por um instante.
        if (m.encolhido > 0f) {
            m.encolhido = max(0f, m.encolhido - dt)
            return
        }
        when (m.estado) {
            Estado.TONTO -> {
                m.tonto -= dt
                if (m.tonto <= 0f) mudar(m, Estado.ANDANDO)
            }
            Estado.FUGINDO -> fugir(m, dt)
            Estado.PREPARANDO -> preparar(m)
            Estado.ATACANDO -> golpear(m, dt)
            Estado.DESCANSANDO -> if (m.tempo >= (m.golpe?.descanso ?: 0f)) mudar(m, Estado.ANDANDO)
            Estado.DORMINDO -> dormir(m)
            else -> when (m.especie.jeito) {
                Especie.JAVALI -> javali(m, dt)
                Especie.ESPANTALHO -> espantalho(m, dt)
                Especie.CORVO -> corvo(m, dt)
                Especie.DIABRETE -> diabrete(m, dt)
                else -> boneco(m)
            }
        }
    }

    // ---- O golpe do monstro: ficha, preparo, golpe e descanso ----------------------------------

    /** O que deu a tentativa de começar um golpe. */
    private enum class Tentativa {
        /** Começou o preparo. */
        FOI,

        /** Podia, mas o pote da ficha está vazio: espera em volta. */
        SEM_FICHA,

        /** Não pode agora (recarga, distância, nível). */
        NAO,
    }

    /** Tenta começar o golpe [g] mirando em ([alvoX], [alvoY]), que fica a [d] pixels. */
    private fun tentar(m: Inimigo, g: GolpeDoMonstro, d: Float, alvoX: Float = heroi.x, alvoY: Float = heroi.y): Tentativa {
        val i = m.especie.golpes.indexOf(g)
        if (i < 0 || m.recargas[i] > 0f || m.nivel < g.nivelMinimo || d > g.alcance * m.especie.porte) return Tentativa.NAO
        // Sob o olhar maldito, ele não salta nem foge.
        if (m.olhado > 0f && (g.execucao == Execucao.SALTO || g == GolpesDosMonstros.PULO_PARA_TRAS)) return Tentativa.NAO
        // No começo da luta, os monstros esperam um instante: é a hora da emboscada.
        if (tempo < INICIO_DOS_ATAQUES) return Tentativa.NAO
        if (!pegarFicha(m, g)) return Tentativa.SEM_FICHA
        comecar(m, g, alvoX, alvoY)
        return Tentativa.FOI
    }

    /**
     * Pega uma ficha do pote do golpe. Os lacaios usam o pote leve até nos golpes marcados; a elite e o chefe
     * têm a própria ficha pesada. Com duas fichas pesadas, a segunda só sai [ESPACO_DAS_PESADAS] s depois.
     */
    private fun pegarFicha(m: Inimigo, g: GolpeDoMonstro): Boolean {
        var f = g.ficha ?: return true
        if (m.especie.papel == Papel.LACAIO) f = FichaDeAtaque.LEVE
        if (f == FichaDeAtaque.PESADA && (m.especie.papel == Papel.ELITE || m.especie.papel == Papel.CHEFE)) return true
        val k = f.ordinal
        if (fichasEmUso[k] >= fichasDoPote(f) || tempo < poteLivreEm[k]) return false
        if (f == FichaDeAtaque.PESADA && fichasEmUso[k] > 0 && tempo - inicioDaPesada < ESPACO_DAS_PESADAS) return false
        fichasEmUso[k]++
        if (f == FichaDeAtaque.PESADA) inicioDaPesada = tempo
        m.ficha = f
        return true
    }

    /**
     * Quantas fichas o pote [f] tem nesta luta: as do ritmo da região e, a partir do nível [NIVEL_DA_FICHA_A_MAIS],
     * uma ficha leve a mais (mais pressão de perto).
     */
    private fun fichasDoPote(f: FichaDeAtaque): Int {
        if (f != FichaDeAtaque.LEVE) return ritmo.fichas(f)
        var n = ritmo.fichas(f) + if (nivelDaLuta >= NIVEL_DA_FICHA_A_MAIS) 1 else 0
        // Os potes que ninguém vivo usa emprestam as fichas ao leve: um bando só de lacaios ataca junto.
        for (outro in POTES_QUE_EMPRESTAM) if (inimigos.none { it.vivo && usaOPote(it, outro) }) n += ritmo.fichas(outro)
        return n
    }

    /** Se o monstro tem algum golpe que pega ficha do pote [f] (o lacaio só pega do leve). */
    private fun usaOPote(m: Inimigo, f: FichaDeAtaque): Boolean {
        if (m.especie.papel == Papel.LACAIO) return f == FichaDeAtaque.LEVE
        val proprio = m.especie.papel == Papel.ELITE || m.especie.papel == Papel.CHEFE
        return m.especie.golpes.any { it.ficha == f && !(proprio && f == FichaDeAtaque.PESADA) }
    }

    /** Segundos até o pote [f] dar outra ficha: menos nas lutas de nível mais alto (veja [NivelDoMonstro.rampa]). */
    private fun descansoDoPote(f: FichaDeAtaque): Float {
        val comeco = DESCANSO_NO_COMECO[f.ordinal]
        return comeco + (DESCANSO_DO_POTE[f.ordinal] - comeco) * NivelDoMonstro.rampa(nivelDaLuta)
    }

    /** O nível da luta: o do monstro mais forte do começo. */
    private val nivelDaLuta: Int = inimigos.maxOfOrNull { it.nivel } ?: 1

    /** O golpe acabou (ou foi cortado): a recarga começa e a ficha volta para o pote. */
    private fun encerrarGolpe(m: Inimigo) {
        val g = m.golpe ?: return
        val i = m.especie.golpes.indexOf(g)
        if (i >= 0) {
            val folga = g.recargaMaxima - g.recarga
            m.recargas[i] = (g.recarga + if (folga > 0f) folga * sorte.nextFloat() else 0f) * NivelDoMonstro.fatorDaRecarga(m.nivel)
        }
        m.ficha?.let {
            fichasEmUso[it.ordinal]--
            poteLivreEm[it.ordinal] = tempo + descansoDoPote(it)
        }
        m.ficha = null
        m.golpe = null
        m.firme = false
    }

    /** Começa o preparo: a mira, a linha da corrida ou o ponto do salto ficam marcados. */
    private fun comecar(m: Inimigo, g: GolpeDoMonstro, alvoX: Float, alvoY: Float) {
        m.golpe = g
        m.jaAtacou = true
        m.esquivado = Desvio.NENHUM
        m.preparoTotal = g.preparo(ritmo, escalaDosAvisos)
        // Interrompido vezes demais seguidas, ele fica firme neste preparo.
        m.firme = m.interrupcoes >= Postura.INTERRUPCOES_ATE_FIRMAR
        if (m.firme) m.interrupcoes = 0
        m.miraX = alvoX
        m.miraY = alvoY
        m.saidaX = m.x
        m.saidaY = m.y
        m.direcao = atan2((alvoY - m.y) / Aviso.ACHATAMENTO, alvoX - m.x)
        m.bate = false
        if (abs(alvoX - m.x) > 0.5f) m.esquerda = alvoX < m.x
        when (g.execucao) {
            Execucao.CORRIDA -> {
                val dx = alvoX - m.x
                val dy = alvoY - m.y
                val n = max(1f, sqrt(dx * dx + dy * dy))
                val comprimento = if (g.comprimento > 0f) g.comprimento * m.especie.porte else n + g.alem
                if (m.especie.voa) {
                    m.fimX = m.x + dx / n * comprimento
                    m.fimY = m.y + dy / n * comprimento
                } else {
                    // A linha vai até onde a corrida para: uma árvore, uma pedra, uma cerca.
                    val c = campo.deslizar(m.x, m.y, dx, dy, comprimento)
                    m.fimX = c.x
                    m.fimY = c.y
                    m.bate = c.bateuEm != null
                }
                // A corrida para na borda da zona.
                val k = ateABorda(m.x, m.y, m.fimX, m.fimY, zonaRaio - BORDA_DOS_MONSTROS)
                if (k < 1f) {
                    m.fimX = m.x + (m.fimX - m.x) * k
                    m.fimY = m.y + (m.fimY - m.y) * k
                    m.bate = false
                }
            }
            Execucao.SALTO -> {
                // Cai onde o herói está, até o alcance do salto, num chão em que dá para pisar.
                var x = alvoX
                var y = alvoY
                val n = distancia(m.x, m.y, x, y)
                val alcance = g.alcance * m.especie.porte
                if (n > alcance) {
                    x = m.x + (x - m.x) / n * alcance
                    y = m.y + (y - m.y) / n * alcance
                }
                // E nunca fora da zona.
                var k = ateABorda(m.x, m.y, x, y, zonaRaio - BORDA_DOS_MONSTROS)
                while (k > 0f && !pisavel(m, m.x + (x - m.x) * k, m.y + (y - m.y) * k)) k -= 0.1f
                m.miraX = m.x + (x - m.x) * max(0f, k)
                m.miraY = m.y + (y - m.y) * max(0f, k)
            }
            else -> Unit
        }
        mudar(m, Estado.PREPARANDO)
    }

    /** O preparo: a marca enche. O círculo que segue anda atrás do herói; o salto sai no fim. */
    private fun preparar(m: Inimigo) {
        val g = m.golpe ?: return mudar(m, Estado.ANDANDO)
        val falta = m.preparoTotal - m.tempo
        if (g.segue && falta > GolpeDoMonstro.PARA_DE_SEGUIR) {
            m.miraX += (heroi.x - m.miraX) * 0.08f
            m.miraY += (heroi.y - m.miraY) * 0.08f
        }
        if (g.execucao == Execucao.SALTO && falta <= DURACAO_DO_SALTO) {
            val k = (1f - falta / DURACAO_DO_SALTO).coerceIn(0f, 1f)
            m.x = m.saidaX + (m.miraX - m.saidaX) * k
            m.y = m.saidaY + (m.miraY - m.saidaY) * k
            m.altura = sin(k * PI.toFloat()) * ALTURA_DO_SALTO
        }
        if (m.tempo >= m.preparoTotal) soltar(m, g)
    }

    /** O preparo acabou: o golpe sai. */
    private fun soltar(m: Inimigo, g: GolpeDoMonstro) {
        // O golpe saiu: as interrupções seguidas acabaram.
        m.interrupcoes = 0
        when (g.execucao) {
            Execucao.AREA, Execucao.SALTO -> {
                if (g.execucao == Execucao.SALTO) {
                    m.x = m.miraX
                    m.y = m.miraY
                    m.altura = 0f
                }
                val a = m.area(g, 1f, 0f)
                if (a.dentro(heroi.x, heroi.y) && !errouCego(m) &&
                    ferirHeroi(danoDoGolpe(m, g.dano), m.x, m.y, magico = g.magico, leve = g.leve, quem = m)
                ) {
                    empurrarHeroi(heroi.x - m.x, heroi.y - m.y, g.empurraOHeroi)
                }
                if (!g.leve) efeitos += Efeito.Marca(a, demonio = m.especie.demonio)
                if (g.forma == FormaDoGolpe.RODA || g.forma == FormaDoGolpe.CIRCULO) {
                    if (!g.leve) efeitos += Efeito.Onda(m.x, m.y, g.tamanho * m.especie.porte, ult = false, demonio = m.especie.demonio)
                }
            }
            Execucao.TIRO -> atirar(m, g)
            Execucao.OUTRA -> when (g) {
                GolpesDosMonstros.CHAMAR_CORVOS -> chamarAjuda(m)
                GolpesDosMonstros.PULO_PARA_TRAS -> puloParaTras(m, g)
                else -> Unit
            }
            Execucao.CORRIDA -> Unit
        }
        mudar(m, Estado.ATACANDO)
    }

    /** Cego (a areia, a lanterna), o monstro erra metade dos golpes. Devolve se errou. */
    private fun errouCego(m: Inimigo): Boolean {
        val chance = max(if (m.cego > 0f) 0.5f else 0f, if (m.confuso > 0f) UltsDoHeroi.CONFUSAO else 0f)
        if (chance <= 0f || sorte.nextFloat() >= chance) return false
        numero(heroi.x, heroi.y - 26f, "ERROU", TipoDeNumero.AVISO)
        return true
    }

    /** O golpe em si. A corrida anda pela linha marcada; o resto só mostra a pose. */
    private fun golpear(m: Inimigo, dt: Float) {
        val g = m.golpe ?: return mudar(m, Estado.ANDANDO)
        if (g.execucao != Execucao.CORRIDA) {
            if (m.tempo >= g.ativo) mudar(m, Estado.DESCANSANDO)
            return
        }
        val h = heroi
        val falta = distancia(m.x, m.y, m.fimX, m.fimY)
        // Preso pelas raízes, ele não sai do lugar: a corrida espera.
        val passo = if (m.preso > 0f) 0f else min(falta, g.velocidade * dt)
        if (falta > 0.5f) {
            m.x += (m.fimX - m.x) / falta * passo
            m.y += (m.fimY - m.y) / falta * passo
        }
        if (!m.acertou && distancia(m.x, m.y, h.x, h.y) < g.tamanho * m.especie.porte / 2f + 4f) {
            m.acertou = true
            if (!errouCego(m) && ferirHeroi(danoDoGolpe(m, g.dano), m.x, m.y, magico = g.magico, leve = g.leve, quem = m)) {
                empurrarHeroi(m.fimX - m.saidaX, m.fimY - m.saidaY, g.empurraOHeroi)
            }
        }
        if (falta - passo > 0.5f) return
        if (m.bate) {
            // Bateu numa árvore, pedra, cerca ou casa: fica tonto. É a hora de bater nele.
            efeitos += Efeito.Impacto(m.x + (if (m.esquerda) -9f else 9f), m.y - 5f, fogo = false, demonio = m.especie.demonio)
            tremer(2f, 0.25f)
            ferir(m, max(1, (m.vidaMax * DANO_DA_BATIDA).roundToInt()), critico = false)
            // É a janela principal: ele perde metade da postura e fica tonto, sempre (é culpa dele).
            if (m.vivo) danoDePostura(m, m.posturaMax / 2f)
            if (m.vivo) {
                m.semTonto = m.especie.tontoAoBater + Postura.SEM_TONTO
                atordoar(m, m.especie.tontoAoBater)
            }
        } else {
            mudar(m, Estado.DESCANSANDO)
        }
    }

    // ---- O andar dos monstros ------------------------------------------------------------------

    /**
     * Anda na direção dada, deslizando pelas paredes (quem voa passa por cima). Se algo segura o passo, contorna
     * pelos lados. Devolve se andou.
     */
    private fun andarMonstro(m: Inimigo, dx: Float, dy: Float, velocidade: Float, dt: Float): Boolean {
        val n = sqrt(dx * dx + dy * dy)
        if (n < 0.001f || m.preso > 0f) return false
        val lento = (if (m.encharcado > 0f) Campo.NA_AGUA else 1f) * (if (m.lento > 0f) GolpesDoHeroi.LENTIDAO else 1f)
        val v = velocidade * campo.velocidade(m.x, m.y, m.especie.voa) * lento * dt
        val x0 = m.x
        val y0 = m.y
        var ux = dx / n
        var uy = dy / n
        passoDoMonstro(m, ux * v, uy * v)
        if (distancia(x0, y0, m.x, m.y) < v * 0.5f) {
            m.x = x0
            m.y = y0
            contorno@ for (a in DESVIOS) for (k in 0..1) {
                val sinal = if (k == 0) m.desvio else -m.desvio
                val gx = ux * cos(a * sinal) - uy * sin(a * sinal)
                val gy = ux * sin(a * sinal) + uy * cos(a * sinal)
                passoDoMonstro(m, gx * v, gy * v)
                if (distancia(x0, y0, m.x, m.y) >= v * 0.5f) {
                    m.desvio = sinal
                    ux = gx
                    uy = gy
                    break@contorno
                }
                m.x = x0
                m.y = y0
            }
        }
        val mx = ux * v
        if (abs(mx) > 0.01f) m.esquerda = mx < 0f
        segurarNaBorda(m, x0, y0)
        return m.x != x0 || m.y != y0
    }

    /** Anda até ([x], [y]): em linha reta, se dá; senão, pelo caminho mais curto (quem voa vai reto). */
    private fun perseguir(m: Inimigo, x: Float, y: Float, velocidade: Float, dt: Float): Boolean {
        if (m.especie.voa || campo.linhaLivre(m.x, m.y, x, y)) return andarMonstro(m, x - m.x, y - m.y, velocidade, dt)
        if (tempo >= m.rumoAte) {
            val r = campo.rumo(m.x, m.y, x, y)
            m.rumoX = r?.first ?: x
            m.rumoY = r?.second ?: y
            m.rumoAte = tempo + REFAZ_O_RUMO
        }
        return andarMonstro(m, m.rumoX - m.x, m.rumoY - m.y, velocidade, dt)
    }

    /** Os monstros não saem da zona da luta: quem passou da borda, vindo de ([x0], [y0]), volta para ela. */
    private fun segurarNaBorda(m: Inimigo, x0: Float, y0: Float) {
        val longe = distanciaNaZona(m.x, m.y)
        val limite = zonaRaio - BORDA_DOS_MONSTROS
        if (longe <= limite || longe <= distanciaNaZona(x0, y0)) return
        val k = limite / longe
        val x = zonaX + (m.x - zonaX) * k
        val y = zonaY + (m.y - zonaY) * k
        if (pisavel(m, x, y)) {
            m.x = x
            m.y = y
        } else {
            m.x = x0
            m.y = y0
        }
    }

    /** O passo de quem cede lugar a outro monstro: como o de andar, sem passar da borda da zona. */
    private fun ceder(m: Inimigo, mx: Float, my: Float) {
        val x0 = m.x
        val y0 = m.y
        passoDoMonstro(m, mx, my)
        segurarNaBorda(m, x0, y0)
    }

    private fun passoDoMonstro(m: Inimigo, mx: Float, my: Float) {
        // Quem ficou num lugar em que não podia estar (um empurrão, um salto) sai dali andando.
        val preso = !pisavel(m, m.x, m.y)
        if (preso || pisavel(m, m.x + mx, m.y)) m.x += mx
        if (preso || pisavel(m, m.x, m.y + my)) m.y += my
    }

    /**
     * Se andar até ([x], [y]) do jeito do [passoDoMonstro] (um eixo de cada vez, cada um só se estiver livre) deixa
     * [m] mais longe do herói que [d] (medido como em [noCorpo]).
     */
    private fun afasta(m: Inimigo, x: Float, y: Float, d: Float): Boolean {
        val preso = !pisavel(m, m.x, m.y)
        val px = if (preso || pisavel(m, x, m.y)) x else m.x
        val py = if (preso || pisavel(m, px, y)) y else m.y
        return noCorpo(m, px, py) > d
    }

    /** O ponto da volta do corpo do herói (de raio [k], achatada como em [noCorpo]) no ângulo [a]. */
    private fun pontoDoCorpo(m: Inimigo, a: Float, k: Float): Pair<Float, Float> {
        val y = heroi.y + sin(a) * k
        return (heroi.x + cos(a) * k) to (heroi.y + (y - heroi.y) * achatamentoDoCorpo(m, y))
    }

    /** Se o monstro pode estar no ponto: quem anda e quem voa alto, como o [Campo] diz; quem voa baixo, desviando do alto. */
    private fun pisavel(m: Inimigo, x: Float, y: Float) =
        if (m.especie.voaBaixo) campo.livreVoandoBaixo(x, y) else campo.podePisar(x, y, m.especie.voa)

    /**
     * Sem ficha, o monstro de perto espera a vez em volta do herói: a 40–60 px, andando de lado a 60% da
     * velocidade, virado para ele.
     */
    private fun rodear(m: Inimigo, dt: Float, velocidade: Float) {
        val h = heroi
        val dx = m.x - h.x
        val dy = m.y - h.y
        val d = max(1f, sqrt(dx * dx + dy * dy))
        val radial = when {
            d < ESPERA_PERTO -> 1f
            d > ESPERA_LONGE -> -1f
            else -> 0f
        }
        val mx = dx / d * radial - dy / d * m.lado
        val my = dy / d * radial + dx / d * m.lado
        if (!andarMonstro(m, mx, my, velocidade * 0.6f, dt)) m.lado = -m.lado
        m.esquerda = h.x < m.x
    }

    /** Os monstros ficam a pelo menos [SEPARACAO] pixels um do outro: assim os desenhos não se cobrem. */
    private fun separar() {
        val n = inimigos.size
        for (i in 0 until n) {
            val a = inimigos[i]
            if (!separavel(a)) continue
            for (j in i + 1 until n) {
                val b = inimigos[j]
                if (!separavel(b)) continue
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d2 = dx * dx + dy * dy
                val minima = separacao(a, b)
                if (d2 >= minima * minima) continue
                val d = sqrt(d2)
                val ux = if (d < 0.01f) 1f else dx / d
                val uy = if (d < 0.01f) 0f else dy / d
                val meio = (minima - d) / 2f
                ceder(a, -ux * meio, -uy * meio)
                ceder(b, ux * meio, uy * meio)
            }
        }
        // Ninguém sobe em cima do herói: quem chegou mais perto que o corpo dele volta para fora, e o herói e o
        // golpe da arma ficam à vista. Só os monstros cedem; o herói nunca fica preso (e a esquiva atravessa).
        val h = heroi
        val limite = zonaRaio - BORDA_DOS_MONSTROS
        // Na névoa, ele passa por dentro de todos.
        if (h.vivo && !ults.tem(Reforco.NEVOA)) for (m in inimigos) {
            if (!separavel(m)) continue
            val k = corpo(m)
            val d = noCorpo(m, m.x, m.y)
            if (d >= k) continue
            val achata = achatamentoDoCorpo(m, m.y)
            val dx = m.x - h.x
            val dy = (m.y - h.y) / achata
            val ux = if (d < 0.01f) (if (m.esquerda) 1f else -1f) else dx / d
            val uy = if (d < 0.01f) 0f else dy / d
            var tx = m.x + ux * (k - d)
            var ty = m.y + uy * (k - d) * achata
            // Para fora, sem passar da borda da zona (que o herói pode passar e os monstros não): ali, ele volta
            // para a borda e contorna o herói por ela, para o lado em que já está.
            val fora = distanciaNaZona(tx, ty)
            if (fora > limite) {
                tx = zonaX + (tx - zonaX) * limite / fora
                ty = zonaY + (ty - zonaY) * limite / fora
                val falta = k - noCorpo(m, tx, ty)
                if (falta > 0f) {
                    val a2 = Aviso.ACHATAMENTO * Aviso.ACHATAMENTO
                    var vx = -(ty - zonaY) / a2
                    var vy = tx - zonaX
                    val n = max(0.01f, sqrt(vx * vx + vy * vy))
                    val lado = if (vx * (tx - h.x) + vy * (ty - h.y) >= 0f) 1f else -1f
                    vx = vx / n * lado
                    vy = vy / n * lado
                    tx += vx * falta
                    ty += vy * falta
                    val depois = distanciaNaZona(tx, ty)
                    if (depois > limite) {
                        tx = zonaX + (tx - zonaX) * limite / depois
                        ty = zonaY + (ty - zonaY) * limite / depois
                    }
                }
            }
            // O caminho direto para fora, se ele afasta mesmo (o monstro anda um eixo de cada vez: com um lado
            // bloqueado, só o outro conta).
            if (afasta(m, tx, ty, d)) {
                passoDoMonstro(m, tx - m.x, ty - m.y)
                continue
            }
            // Preso entre o herói e o que bloqueia (uma árvore, a água, a borda): escorrega pela volta do corpo,
            // aos poucos, para o primeiro lado em que há lugar livre, sem nunca entrar mais nele (antes, o passo
            // cortava por dentro da volta e, com um eixo bloqueado, ia para cima do herói).
            val angulo = atan2(dy, dx)
            for (giro in GIROS_DO_CORPO) {
                val (lx, ly) = pontoDoCorpo(m, angulo + giro, k)
                if (!pisavel(m, lx, ly) || distanciaNaZona(lx, ly) > limite) continue
                val (sx, sy) = pontoDoCorpo(m, angulo + sign(giro) * DESLIZE_NO_CORPO / k, k)
                if (distanciaNaZona(sx, sy) > limite || !afasta(m, sx, sy, d)) continue
                passoDoMonstro(m, sx - m.x, sy - m.y)
                break
            }
        }
        // E ninguém fica fora da zona: quem passou da borda volta um pouco a cada passo.
        for (m in inimigos) {
            if (!separavel(m)) continue
            val longe = distanciaNaZona(m.x, m.y)
            if (longe <= limite + 1f) continue
            val k = min(1f, (longe - limite) / longe)
            passoDoMonstro(m, (zonaX - m.x) * k, (zonaY - m.y) * k)
        }
    }

    /**
     * O corpo do monstro [m]: a distância do centro dele ao do herói abaixo da qual ele não chega (16 a 18 px nos
     * pequenos, mais nos grandes). No chão achatado, conta menos de cima para baixo; quem voa fica do lado do
     * herói, não em cima dele (veja [separar]).
     */
    internal fun corpo(m: Inimigo): Float = when (m.especie.papel) {
        Papel.LACAIO -> CORPO_DO_LACAIO
        Papel.BRUTO -> CORPO_DO_BRUTO
        Papel.ELITE -> CORPO_DA_ELITE + (m.especie.porte - 1f) * CORPO_DO_PORTE
        Papel.CHEFE -> CORPO_DO_CHEFE
        else -> CORPO
    }

    /** A distância mínima entre dois monstros: 14 px entre os pequenos, mais entre os grandes (sem empilhar). */
    private fun separacao(a: Inimigo, b: Inimigo): Float = max(SEPARACAO, (corpo(a) + corpo(b)) / 2f - 4f)

    /** A distância de ([x], [y]) ao herói na conta do corpo do monstro [m] (veja [achatamentoDoCorpo]). */
    internal fun noCorpo(m: Inimigo, x: Float, y: Float): Float {
        val dx = x - heroi.x
        val dy = (y - heroi.y) / achatamentoDoCorpo(m, y)
        return sqrt(dx * dx + dy * dy)
    }

    /** Quanto o corpo conta de cima para baixo para [m] na altura [y] (veja [CORPO_NA_FRENTE]). */
    internal fun achatamentoDoCorpo(m: Inimigo, y: Float): Float = when {
        m.especie.voa -> CORPO_NO_AR
        y > heroi.y -> CORPO_NA_FRENTE
        else -> CORPO_ATRAS
    }

    /** Quem dorme, quem está entrando na zona e quem está correndo ou saltando num golpe não é afastado. */
    private fun separavel(m: Inimigo): Boolean {
        if (!m.vivo || m.estado == Estado.DORMINDO || m.entrando > 0f) return false
        val e = m.golpe?.execucao ?: return true
        return !(m.estado == Estado.ATACANDO && e == Execucao.CORRIDA) && !(m.estado == Estado.PREPARANDO && e == Execucao.SALTO)
    }

    // ---- Cada espécie --------------------------------------------------------------------------

    /** O javali: chifrada colado no herói, investida de longe. Sem ficha, espera em volta. */
    private fun javali(m: Inimigo, dt: Float) {
        val h = heroi
        if (!veOHeroi(m)) {
            vagar(m, dt, 18f)
            return
        }
        val d = distancia(m.x, m.y, h.x, h.y)
        if (tentar(m, GolpesDosMonstros.CHIFRADA, d) == Tentativa.FOI) return
        // Raspa o casco e marca a linha da investida, se tem espaço para correr.
        var esperando = false
        if (d >= ESPACO_DA_INVESTIDA) {
            val caminho = campo.deslizar(m.x, m.y, h.x - m.x, h.y - m.y, GolpesDosMonstros.INVESTIDA.comprimento)
            if (caminho.distancia >= ESPACO_DA_INVESTIDA) {
                when (tentar(m, GolpesDosMonstros.INVESTIDA, d)) {
                    Tentativa.FOI -> return
                    Tentativa.SEM_FICHA -> esperando = true
                    Tentativa.NAO -> Unit
                }
            }
        }
        if (esperando) {
            rodear(m, dt, VELOCIDADE_DO_JAVALI)
        } else if (d > corpo(m) + 1f) {
            // Sem espaço para investir, chega mais perto ou contorna o que está no meio.
            perseguir(m, h.x, h.y, VELOCIDADE_DO_JAVALI, dt)
        }
    }

    /** Quem se finge de enfeite (o espantalho, o toco, o cogumelo) só acorda com o herói bem perto. */
    private fun dormir(m: Inimigo) {
        if (distancia(m.x, m.y, heroi.x, heroi.y) >= 34f || heroi.escondido) return
        numero(m.x, m.y - 36f, "!", TipoDeNumero.AVISO)
        mudar(m, Estado.ANDANDO)
    }

    /** O espantalho: salta em quem passa, varre a palha de perto e chama corvos. */
    private fun espantalho(m: Inimigo, dt: Float) {
        val h = heroi
        val d = distancia(m.x, m.y, h.x, h.y)
        if (!veOHeroi(m)) {
            vagar(m, dt, 12f)
            return
        }
        val ajuda = m.especie.ajuda
        if (ajuda != null && inimigos.count { it.vivo && it.especie == ajuda } < 2 &&
            tentar(m, GolpesDosMonstros.CHAMAR_CORVOS, d) == Tentativa.FOI
        ) {
            return
        }
        if (tentar(m, GolpesDosMonstros.VARRIDA, d) == Tentativa.FOI) return
        when (tentar(m, GolpesDosMonstros.SALTO, d)) {
            Tentativa.FOI -> return
            Tentativa.SEM_FICHA -> if (d < ESPERA_LONGE + 10f) {
                rodear(m, dt, 30f)
                return
            }
            Tentativa.NAO -> Unit
        }
        // Anda aos pulinhos, apoiado no pau.
        if (d > corpo(m) + 1f && (m.tempo * 3f).toInt() % 2 == 0) perseguir(m, h.x, h.y, 30f, dt)
    }

    /**
     * O boneco de palha do treino do Piaro: não sai do lugar. Quando o herói chega perto, o Piaro gira o
     * cajado em volta dele, com o chão marcado em vermelho; quem sair a tempo não leva nada.
     */
    private fun boneco(m: Inimigo) {
        tentar(m, GolpesDosMonstros.GIRO_DO_CAJADO, distancia(m.x, m.y, heroi.x, heroi.y))
    }

    /**
     * Chama 2 ajudantes (os corvos do espantalho, os elmos da armadura), que chegam pela borda da zona e não valem
     * nada. Nunca passa de [MAXIMO_DE_VIVOS] vivos.
     */
    private fun chamarAjuda(m: Inimigo) {
        val quem = m.especie.ajuda ?: return
        val vivos = inimigos.count { it.vivo }
        val quantos = min(2, MAXIMO_DE_VIVOS - vivos)
        if (quantos <= 0) return
        val base = atan2(m.y - zonaY, m.x - zonaX)
        for (k in 0 until quantos) {
            val a = base + if (k == 0) -0.5f else 0.5f
            val r = zonaRaio - BORDA_DOS_MONSTROS - 4f
            var x = zonaX + cos(a) * r
            var y = zonaY + sin(a) * r * Aviso.ACHATAMENTO
            // Quem anda no chão chega por onde dá para pisar.
            if (!quem.voa && !campo.podePisar(x, y)) pontoNaZona(x, y, r) { px, py -> campo.podePisar(px, py) }?.let { (px, py) ->
                x = px
                y = py
            }
            val c = Inimigo(quem, x, y, nivel = m.nivel, invocado = true)
            c.recargas[0] = 1.2f + sorte.nextFloat()
            c.angulo = a
            c.lado = if (k == 0) 1f else -1f
            inimigos += c
            efeitos += if (quem == Especie.CORVO) Efeito.Penas(c.x, c.y - c.altura) else Efeito.Puf(c.x, c.y - 6f)
        }
        numero(m.x, m.y - 36f, m.especie.grito, TipoDeNumero.AVISO)
    }

    /**
     * O medo: [m] larga o que estava fazendo e corre para longe do herói por [segundos]. A elite e o chefe não têm
     * medo, mas perdem o passo.
     */
    internal fun assustar(m: Inimigo, segundos: Float) {
        if (m.especie.papel == Papel.ELITE || m.especie.papel == Papel.CHEFE || m.especie == Especie.BONECO) {
            m.lento = max(m.lento, segundos)
            return
        }
        if (m.estado == Estado.TONTO) return
        m.medo = max(m.medo, segundos)
        mudar(m, Estado.FUGINDO)
        numero(m.x, m.y - 34f - m.altura, "!!", TipoDeNumero.AVISO)
    }

    private fun fugir(m: Inimigo, dt: Float) {
        if (m.medo > 0f && m.queimando <= 0f) {
            // Para longe do herói; encurralado, corre de lado.
            val a = atan2(m.y - heroi.y, m.x - heroi.x)
            if (!andarMonstro(m, cos(a), sin(a), VELOCIDADE_DO_MEDO, dt)) {
                andarMonstro(m, cos(a + PI.toFloat() / 2f * m.lado), sin(a + PI.toFloat() / 2f * m.lado), VELOCIDADE_DO_MEDO, dt)
            }
            return
        }
        if (m.queimando <= 0f) {
            mudar(m, Estado.ANDANDO)
            return
        }
        // Corre sem rumo, virando de vez em quando e quando bate em alguma coisa.
        if (sorte.nextFloat() < dt * 1.5f) m.angulo += (sorte.nextFloat() - 0.5f) * 2.5f
        if (!andarMonstro(m, cos(m.angulo), sin(m.angulo), 46f, dt)) m.angulo += PI.toFloat() * (0.5f + sorte.nextFloat())
        campo.fogo.acender(Campo.tile(m.x), Campo.tile(m.y))
    }

    /** O corvo voa em volta do herói (ou de onde ele foi visto), mergulha e, colado, bica. */
    private fun corvo(m: Inimigo, dt: Float) {
        val h = heroi
        val ve = veOHeroi(m)
        val cx = if (ve) h.x else vistoX
        val cy = if (ve) h.y else vistoY
        m.angulo += dt * 1.6f * m.lado
        val ax = cx + cos(m.angulo) * 44f
        val ay = cy + sin(m.angulo) * 30f
        andarMonstro(m, ax - m.x, ay - m.y, 70f, dt)
        if (!ve) return
        val d = distancia(m.x, m.y, h.x, h.y)
        if (tentar(m, GolpesDosMonstros.BICADA, d) == Tentativa.FOI) return
        tentar(m, GolpesDosMonstros.MERGULHO, d)
    }

    /** O diabrete fica longe, anda de lado e atira. Com o herói perto demais, some e aparece mais longe. */
    private fun diabrete(m: Inimigo, dt: Float) {
        val h = heroi
        val ve = veOHeroi(m)
        val alvoX = if (ve) h.x else vistoX
        val alvoY = if (ve) h.y else vistoY
        val d = distancia(m.x, m.y, alvoX, alvoY)
        if (tentar(m, GolpesDosMonstros.PULO_PARA_TRAS, distancia(m.x, m.y, h.x, h.y)) == Tentativa.FOI) return
        // Fica longe: nem perto demais, nem longe demais, e anda de lado.
        val dx = alvoX - m.x
        val dy = alvoY - m.y
        val n = max(1f, d)
        val lado = if ((tempo / 3f).toInt() % 2 == 0) 1f else -1f
        val perto = when {
            d < 55f -> -1f
            d > 95f -> 1f
            else -> 0f
        }
        andarMonstro(m, dx / n * perto - dy / n * 0.6f * lado, dy / n * perto + dx / n * 0.6f * lado, VELOCIDADE_DO_DIABRETE, dt)
        m.esquerda = alvoX < m.x
        // Sem ver o herói, atira onde ele foi visto: no trigo, isso vira um incêndio.
        if (tentar(m, GolpesDosMonstros.RAJADA_TRIPLA, d, alvoX, alvoY) == Tentativa.FOI) return
        tentar(m, GolpesDosMonstros.BOLA_DE_FOGO, d, alvoX, alvoY)
    }

    /** O tiro sai onde o herói está agora (ou onde foi visto) e marca o chão por pelo menos o voo mínimo. */
    private fun atirar(m: Inimigo, g: GolpeDoMonstro) {
        val ve = veOHeroi(m)
        // Cego, ele atira mais ou menos para o lado do herói.
        val erro = if (m.cego > 0f) (sorte.nextFloat() - 0.5f) * 40f else 0f
        val ax = (if (ve) heroi.x else vistoX) + erro
        val ay = (if (ve) heroi.y else vistoY) - erro * 0.5f
        val dx = ax - m.x
        val dy = ay - m.y
        val n = max(1f, sqrt(dx * dx + dy * dy))
        val voo = g.marca(ritmo, escalaDosAvisos, GolpeDoMonstro.VOO_MINIMO)
        val velocidade = min(g.velocidade, n / voo)
        for (k in 0 until g.tiros) {
            val giro = if (g.tiros == 1) 0f else (k - (g.tiros - 1) / 2f) * g.abertura / (g.tiros - 1) * Inimigo.GRAU
            var px = dx * cos(giro) - dy * sin(giro)
            var py = dx * sin(giro) + dy * cos(giro)
            // As do lado caem na borda, se iam passar dela: a marca fica com o centro dentro da zona.
            val ate = ateABorda(m.x, m.y, m.x + px, m.y + py, zonaRaio)
            px *= ate
            py *= ate
            val t = Tiro(
                TipoDeTiro.BOLA_DE_FOGO, m.x, m.y, m.x + px, m.y + py, danoDoGolpe(m, g.dano),
                magico = g.magico, velocidade = velocidade, raio = g.tamanho * m.especie.porte,
            )
            t.bloqueio = campo.linhaDeTiro(t.x, t.y, t.paraX, t.paraY)
            t.dono = m
            tiros += t
        }
    }

    /** O diabrete some numa fumaça preta e aparece uns 40 px mais longe do herói. */
    private fun puloParaTras(m: Inimigo, g: GolpeDoMonstro) {
        efeitos += Efeito.Fumaca(m.x, m.y - m.altura)
        val dx = m.x - heroi.x
        val dy = m.y - heroi.y
        val n = max(1f, sqrt(dx * dx + dy * dy))
        val passos = 8
        for (i in 0 until passos) {
            val x0 = m.x
            val y0 = m.y
            passoDoMonstro(m, dx / n * g.tamanho / passos, dy / n * g.tamanho / passos)
            if (distanciaNaZona(m.x, m.y) > zonaRaio - BORDA_DOS_MONSTROS) {
                m.x = x0
                m.y = y0
                break
            }
        }
        efeitos += Efeito.Fumaca(m.x, m.y - m.altura)
    }

    /** Anda à toa, devagar. */
    private fun vagar(m: Inimigo, dt: Float, velocidade: Float) {
        if (sorte.nextFloat() < dt * 0.8f) m.angulo = sorte.nextFloat() * 2f * PI.toFloat()
        if (!andarMonstro(m, cos(m.angulo), sin(m.angulo), velocidade, dt)) m.angulo += PI.toFloat()
    }

    /** O golpe joga o herói [distancia] pixels na direção ([dx], [dy]), em [DURACAO_DO_EMPURRAO] s, sem controle. */
    private fun empurrarHeroi(dx: Float, dy: Float, distancia: Float) {
        val n = sqrt(dx * dx + dy * dy)
        // Firme atrás das lanças, nada o tira do lugar.
        if (n < 0.01f || distancia <= 0f || ults.tem(Reforco.LANCAS)) return
        val h = heroi
        h.empurraoX = dx / n
        h.empurraoY = dy / n
        h.rapidezDoEmpurrao = distancia / DURACAO_DO_EMPURRAO
        h.empurrado = DURACAO_DO_EMPURRAO
        h.arrancada = 0f
        golpes.cancelar()
        habilidades.cancelar()
    }

    // ---- Os tiros ------------------------------------------------------------------------------

    private fun tirosPasso(dt: Float) {
        for (t in tiros.toList()) {
            if (t !in tiros) continue
            // Os tiros do herói voam pelo golpe dele (veja [GolpesDoHeroi.tiroPasso]).
            if (t.golpe != null || t.doHeroi) {
                golpes.tiroPasso(t, dt)
                continue
            }
            val velocidade = t.velocidade
            val falta = distancia(t.x, t.y, t.paraX, t.paraY)
            val passo = min(falta, velocidade * dt)
            val nx = if (falta > 0f) t.x + (t.paraX - t.x) / falta * passo else t.x
            val ny = if (falta > 0f) t.y + (t.paraY - t.y) / falta * passo else t.y
            // Uma árvore, pedra ou casa no caminho para o tiro.
            val bloqueio = campo.linhaDeTiro(t.x, t.y, nx, ny)
            if (bloqueio != null) {
                tiros.remove(t)
                efeitos += Efeito.Impacto(bloqueio.x, bloqueio.y - 8f, fogo = t.municao.queima, municao = t.municao)
                continue
            }
            t.x = nx
            t.y = ny
            t.andou += passo
            // Um pouco depois da borda da zona, o tiro some num puf.
            if (distanciaNaZona(t.x, t.y) > zonaRaio + ALEM_DA_BORDA) {
                tiros.remove(t)
                efeitos += Efeito.Puf(t.x, t.y - 6f)
                continue
            }
            // Acerta o herói no caminho ou explode onde ia cair. O pavês lunar pode devolver.
            val noHeroi = distancia(t.x, t.y, heroi.x, heroi.y) < 7f && heroi.invulneravel <= 0f
            if (noHeroi && (golpes.devolver(t) || ults.devolver(t))) {
                tiros.remove(t)
                continue
            }
            if (noHeroi || falta - passo <= 0.5f) {
                tiros.remove(t)
                explodir(t)
            }
        }
    }

    /** Desliza o monstro ([dx], [dy]) sem bater em nada e sem sair da zona (o puxão do arpão e do eclipse). */
    internal fun deslizarMonstro(m: Inimigo, dx: Float, dy: Float) {
        val n = sqrt(dx * dx + dy * dy)
        if (n < 0.01f) return
        val d = campo.deslizar(m.x, m.y, dx, dy, n, m.especie.voa && !m.especie.voaBaixo)
        val k = ateABorda(m.x, m.y, d.x, d.y, zonaRaio - BORDA_DOS_MONSTROS)
        m.x += (d.x - m.x) * k
        m.y += (d.y - m.y) * k
    }

    private fun explodir(t: Tiro) {
        val demonio = t.dono?.especie?.demonio == true
        efeitos += Efeito.Impacto(t.x, t.y - 4f, fogo = t.municao.queima, demonio = demonio, municao = t.municao)
        val area = Aviso.Circulo(t.x, t.y, t.raio, 1f)
        efeitos += Efeito.Marca(area, demonio)
        if (area.dentro(heroi.x, heroi.y)) {
            if (ferirHeroi(t.dano, t.x, t.y, magico = t.magico, quem = t.dono, tiro = true) && heroi.escudo == 0 && t.municao.queima) {
                heroi.queimando = max(heroi.queimando, Incendio.QUEIMADURA_DO_TIRO)
            }
        }
        if (t.municao.queima) campo.fogo.acenderEm(t.x, t.y)
    }

    /** Um número que sobe. Na tela cabem [MAXIMO_DE_NUMEROS]: o mais velho sai. */
    internal fun numero(
        x: Float,
        y: Float,
        texto: String,
        tipo: TipoDeNumero,
        dono: Any? = null,
        valor: Int = 0,
        duracao: Float = Efeito.Numero.DURACAO,
    ) {
        var quantos = 0
        var velho: Efeito? = null
        for (e in efeitos) {
            if (e !is Efeito.Numero) continue
            quantos++
            if (velho == null || e.idade > velho.idade) velho = e
        }
        if (quantos >= MAXIMO_DE_NUMEROS && velho != null) efeitos.remove(velho)
        efeitos += Efeito.Numero(x, y, texto, tipo, dono, valor, duracao)
    }

    /**
     * O dano que pinga (o fogo, o veneno, o sangramento) de um [dono] vira um número pequeno só, que soma e muda
     * no lugar enquanto pinga, em vez de uma fila de "-1 -2 -1" subindo. [sinal] vai na frente ("-" no herói).
     */
    private fun numeroQuePinga(dono: Any, x: Float, y: Float, dano: Int, tipo: TipoDeNumero, sinal: String = "") {
        val junto = efeitos.lastOrNull { it is Efeito.Numero && it.dono === dono && it.tipo == tipo } as Efeito.Numero?
        if (junto != null) {
            junto.valor += dano
            junto.texto = sinal + Paridade.milhar(junto.valor)
            // Fica no alto da subida, sem voltar a subir, enquanto pinga.
            junto.idade = min(junto.idade, Efeito.Numero.SUBIDA)
        } else {
            numero(x, y, sinal + Paridade.milhar(dano), tipo, dono, dano, Efeito.Numero.DURACAO_DO_QUE_PINGA)
        }
    }

    // Depois de todas as propriedades: o herói e os monstros entram na zona.
    init {
        prepararOComeco()
    }

    companion object {
        /** Passo da simulação, em segundos. */
        const val PASSO = 1f / 60f

        /**
         * Raio da zona da luta, em pixels: a metade da largura da elipse de 144 × 101, a mesma no relógio e no
         * celular. Com a cabeça de quem luta, ela cabe na tela do relógio menor, longe dos botões.
         */
        const val ZONA = 72f

        /** Mais perto que isto da borda, no começo, o herói dá um pulinho para dentro, em [PULINHO] s. */
        const val PERTO_DA_BORDA = 12f
        const val PULINHO = 0.25f

        /** Os monstros de fora entram andando [ENTRADA] s, desde [FORA_DA_ENTRADA] pixels fora da borda. */
        const val ENTRADA = 0.5f
        const val FORA_DA_ENTRADA = 10f

        /** Os tiros somem um pouco depois da borda da zona, num "puf". */
        const val ALEM_DA_BORDA = 4f

        /** A parte da zona que pode estar bloqueada (casas, troncos, água funda) sem ela mudar de lugar. */
        const val BLOQUEIO_MAXIMO = 0.25f

        /** A folga entre a zona e a borda do mapa, em pixels. */
        const val FOLGA_DO_MAPA = 8f

        /** As distâncias, em pixels, em que a zona bloqueada procura um lugar mais livre, em 8 direções. */
        private val PASSOS_DA_ZONA = floatArrayOf(16f, 32f, 48f)

        /**
         * O centro da zona de [raio] para a luta que começa em ([x], [y]): dentro do mapa, a [FOLGA_DO_MAPA] da
         * borda (na altura, com o [Aviso.ACHATAMENTO]); e, se mais de [BLOQUEIO_MAXIMO] dela estiver bloqueada,
         * o lugar mais livre a 16, 32 ou 48 pixels dali, em 8 direções.
         */
        fun centroDaZona(campo: Campo, x: Float, y: Float, raio: Float): Pair<Float, Float> {
            val inicio = dentroDoMapa(campo, x, y, raio)
            var melhor = inicio
            var menor = bloqueio(campo, inicio.first, inicio.second, raio)
            if (menor <= BLOQUEIO_MAXIMO) return inicio
            for (d in PASSOS_DA_ZONA) {
                for (i in 0 until 8) {
                    val a = i * PI.toFloat() / 4f
                    val c = dentroDoMapa(campo, inicio.first + cos(a) * d, inicio.second + sin(a) * d, raio)
                    val b = bloqueio(campo, c.first, c.second, raio)
                    if (b < menor) {
                        menor = b
                        melhor = c
                    }
                }
            }
            return melhor
        }

        private fun dentroDoMapa(campo: Campo, x: Float, y: Float, raio: Float): Pair<Float, Float> {
            val largura = campo.colunas * TILE.toFloat()
            val altura = campo.linhas * TILE.toFloat()
            val rx = raio + FOLGA_DO_MAPA
            val ry = raio * Aviso.ACHATAMENTO + FOLGA_DO_MAPA
            val cx = if (largura < 2f * rx) largura / 2f else x.coerceIn(rx, largura - rx)
            val cy = if (altura < 2f * ry) altura / 2f else y.coerceIn(ry, altura - ry)
            return cx to cy
        }

        /**
         * A parte da zona de [raio] com o centro em ([cx], [cy]) em que não dá para pisar (casas, troncos, água
         * funda, fora do mapa), contada de 4 em 4 pixels.
         */
        fun bloqueio(campo: Campo, cx: Float, cy: Float, raio: Float): Float {
            val ry = raio * Aviso.ACHATAMENTO
            var total = 0
            var bloqueados = 0
            var y = cy - ry + 2f
            while (y < cy + ry) {
                var x = cx - raio + 2f
                while (x < cx + raio) {
                    if (naElipse(x, y, cx, cy, raio, ry)) {
                        total++
                        if (!campo.podePisar(x, y)) bloqueados++
                    }
                    x += 4f
                }
                y += 4f
            }
            return if (total == 0) 0f else bloqueados.toFloat() / total
        }

        /** Os monstros andam até tantos pixels da borda da zona. */
        const val BORDA_DOS_MONSTROS = 10f

        /** Segundos até refazer a conta do caminho em volta de um obstáculo. */
        const val REFAZ_O_RUMO = 0.3f

        /** Os giros tentados para contornar um obstáculo, em radianos, para um lado e para o outro. */
        private val DESVIOS = floatArrayOf(0.8f, 1.6f, 2.3f)

        const val VELOCIDADE_DO_HEROI = 62f
        const val VELOCIDADE_DA_ARRANCADA = 260f
        const val VELOCIDADE_DA_INVESTIDA = 175f
        const val ALCANCE_DA_INVESTIDA = 100f
        const val VELOCIDADE_DA_BOLA = 95f
        const val VELOCIDADE_DA_FLECHA = 220f
        const val RAIO_DA_EXPLOSAO = 11f

        /** Quantos pontos a defesa de um monstro desprotegido perde (0,3: 30 pontos). */
        const val DESPROTEGIDO = 0.3f

        /** Com medo, o monstro corre a tantos px/s. */
        const val VELOCIDADE_DO_MEDO = 54f
        const val DURACAO_DO_GOLPE = 0.16f
        const val DURACAO_DO_ECO = 0.3f
        const val DURACAO_DA_LENTIDAO = 0.5f

        /** Na câmera lenta, o mundo anda a esta fração do tempo. */
        const val LENTIDAO = 0.35f
        const val ENCHARCADO = 3f

        /** O escudo do peito segura esta parte da vida máxima, por [DURACAO_DO_ESCUDO] s. */
        const val ESCUDO = 0.15f
        const val DURACAO_DO_ESCUDO = 4f
        const val REVELADO = 1.5f
        const val CUSTO_SIMPLES = 3
        const val CUSTO_FORTE = 6

        /** A magia que cada golpe normal que acerta dá, e a do terceiro golpe da sequência. */
        const val MAGIA_POR_GOLPE = 1
        const val MAGIA_DO_FINALIZADOR = 2

        /** A magia que o Mago Elemental ganha por segundo. */
        const val MAGIA_DO_MAGO = 1f

        /** Cada rachadura das armas aumenta o dano que o monstro leva nesta parte. */
        const val RACHADURA = 0.1f

        /** Segundos bebendo a poção, e até poder beber outra. */
        /**
         * A poção: beber leva [DURACAO_DA_POCAO] s (um golpe pesado interrompe, e ela não se perde), cura
         * [CURA_DA_POCAO] da vida e só deixa beber outra depois de [RECARGA_DA_POCAO] s.
         */
        const val DURACAO_DA_POCAO = 0.8f
        const val RECARGA_DA_POCAO = 10f
        const val CURA_DA_POCAO = 0.3f

        /** O javali que bate numa pedra perde esta parte da vida. */
        const val DANO_DA_BATIDA = 0.05f

        /** O maior golpe de cada espécie, em % da vida de referência do nível dela. */
        val DANO: Map<Especie, Float> = Especie.entries.associateWith { e -> e.golpes.maxOf { it.dano } }

        /** No descanso depois de um golpe, o monstro leva esta vez o dano. */
        const val DESCANSO = 1.25f

        /** Segundos da piscada laranja e do tremor da quebra de postura. */
        const val PISCADA_DA_QUEBRA = 0.1f
        const val TREMOR_DA_QUEBRA = 0.15f

        /** As piscadas do golpe (2 quadros brancos), do crítico (mais 1 amarelo) e da cura (2 verdes). */
        const val PISCADA_DO_GOLPE = 2f / 30f
        const val PISCADA_DO_CRITICO = 3f / 30f
        const val PISCADA_DA_CURA = 2f / 30f

        /** O herói que apanha: 1 quadro branco e depois o vermelho, ao todo este tempo. */
        const val PISCADA_DO_HEROI = 0.25f

        /** Segundos que um botão apertado ainda vale, esperando a hora de sair. */
        const val BUFFER = 0.15f

        /** As armas mais rápidas que isto só param a luta no 3º golpe do combo. */
        const val CADENCIA_RAPIDA = 0.4f

        /** A luta nunca fica parada mais que esta parte do tempo, numa janela destes segundos. */
        const val PARADO_NA_JANELA = 0.25f

        /** Menos que isto de parada é sobra de arredondamento. */
        internal const val SOBRA = 1e-4f
        const val JANELA_DO_CONGELAMENTO = 2f
        private const val CONGELAMENTOS_GUARDADOS = 16

        /** O tremor mais forte, em pixels do mundo, e o chute da câmera no golpe pesado. */
        const val TREMOR_MAXIMO = 4f
        const val FORCA_DO_CHUTE = 2f
        const val DURACAO_DO_CHUTE = 0.1f

        /** A câmera lenta da vitória: dura tanto e anda a esta parte da velocidade. */
        const val CAMERA_LENTA_DA_VITORIA = 0.4f
        const val CAMERA_LENTA = 0.3f

        /** Segundos de tela escura antes da ult sair (a do arco élfico mira por 1 s). */
        const val CARGA_DA_ULT = 1.25f
        const val CARGA_DO_ARCO_ELFICO = 1.6f

        /** Mirando, a carga da ult pode durar até tanto, e cada mexida na mira deixa pelo menos [JANELA_DA_MIRA]. */
        const val CARGA_MAXIMA = 2.6f
        const val JANELA_DA_MIRA = 0.4f

        /** Golpes de 8% da vida ou mais param a luta e vibram; de 15%, vibram mais. */
        const val GOLPE_QUE_PARA = 0.08f
        const val GOLPE_FORTE_NO_HEROI = 0.15f

        /** O empurrão no herói: leve, pesado, e quanto tempo leva. */
        const val EMPURRAO_LEVE = 6f
        const val EMPURRAO_PESADO = 14f
        const val DURACAO_DO_EMPURRAO = 0.12f

        /** O empurrãozinho de cada golpe do herói no lacaio e no comum. */
        const val EMPURRAO_NO_LACAIO = 10f
        const val EMPURRAO_NO_COMUM = 4f

        /** Os golpes no mesmo monstro a menos disto viram um número só; e cabem tantos números na tela. */
        const val JUNTA_NUMEROS = 0.5f

        /** Segundos do tranco de quem apanhou, depois do branco. */
        const val TRANCO = 0.12f
        const val MAXIMO_DE_NUMEROS = 6

        /** Os monstros só atacam depois disto, no começo da luta. */
        const val INICIO_DOS_ATAQUES = 0.6f

        /**
         * Um golpe de monstro nunca passa desta % da vida de referência, mesmo com o fator do dano do nível (veja
         * [NivelDoMonstro.fatorDoDano]).
         */
        const val TETO_DO_GOLPE = 25f

        /** A partir deste nível, o pote leve tem uma ficha a mais. */
        const val NIVEL_DA_FICHA_A_MAIS = 15

        /** Abaixo desta parte da vida, a vida está baixa (a tela avisa e o relógio vibra). */
        const val VIDA_BAIXA = 0.25f

        /** Os potes que emprestam as fichas ao leve quando nenhum monstro vivo os usa (veja [fichasDoPote]). */
        private val POTES_QUE_EMPRESTAM = listOf(FichaDeAtaque.PESADA, FichaDeAtaque.TIRO)

        /** Com duas fichas pesadas, a segunda só sai tantos segundos depois da primeira. */
        const val ESPACO_DAS_PESADAS = 0.6f

        /**
         * Segundos que cada pote (na ordem de [FichaDeAtaque]) espera, depois de uma ficha voltar, para dar outra:
         * com três atiradores, as bolas de fogo vinham uma atrás da outra, sem tempo de ler a próxima marca. Nas
         * lutas de nível 1 a espera é a do começo; daí ela diminui até o [NivelDoMonstro.NIVEL_DA_VIDA_CHEIA].
         */
        val DESCANSO_DO_POTE = floatArrayOf(0.45f, 0.15f, 0.7f)
        val DESCANSO_NO_COMECO = floatArrayOf(0.7f, 0.25f, 0.9f)

        /** Os monstros pequenos ficam pelo menos a esta distância um do outro; os grandes, mais (veja [separacao]). */
        const val SEPARACAO = 14f

        /** Os giros (em volta do herói) que o monstro preso tenta para sair do corpo dele, e quanto anda por passo. */
        private val GIROS_DO_CORPO = floatArrayOf(0.7f, -0.7f, 1.4f, -1.4f, 2.1f, -2.1f)
        const val DESLIZE_NO_CORPO = 2f

        /** Até quantos pixels além do corpo do herói um monstro conta como encostado nele. */
        const val ENCOSTADO = 3f

        /** O corpo dos monstros, em pixels do centro deles ao do herói (veja [corpo]). */
        const val CORPO = 18f
        const val CORPO_DO_LACAIO = 16f
        const val CORPO_DO_BRUTO = 22f
        const val CORPO_DA_ELITE = 24f

        /** Quanto o corpo cresce a cada 1 a mais no porte da espécie (os chefes de área). */
        const val CORPO_DO_PORTE = 14f
        const val CORPO_DO_CHEFE = 28f

        /**
         * De cima para baixo, o corpo conta diferente: quem está na frente do herói (mais abaixo na tela) fica a
         * um corpo inteiro, para o desenho dele não subir nas pernas do herói; quem está atrás pode chegar mais
         * (o herói é desenhado por cima); e quem voa fica do lado, não em cima.
         */
        const val CORPO_NA_FRENTE = 1f
        const val CORPO_ATRAS = 0.6f
        const val CORPO_NO_AR = 1.5f

        /** Quem espera a vez fica entre estas distâncias do herói. */
        const val ESPERA_PERTO = 40f
        const val ESPERA_LONGE = 60f

        /** No máximo tantos monstros vivos ao mesmo tempo, contando os chamados. */
        const val MAXIMO_DE_VIVOS = 5

        /** O salto do espantalho: os últimos segundos do preparo, no ar, e a altura. */
        const val DURACAO_DO_SALTO = 0.25f
        const val ALTURA_DO_SALTO = 10f

        /** O javali só investe com tanto espaço livre na frente. */
        const val ESPACO_DA_INVESTIDA = 30f
        const val VELOCIDADE_DO_JAVALI = 34f
        const val VELOCIDADE_DO_DIABRETE = 40f
    }
}
