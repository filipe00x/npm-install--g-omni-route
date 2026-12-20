package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.TipoDeArma
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Aviso no chão: a área que um ataque vai acertar. [carga] vai de 0 a 1 até o golpe sair; quem sair da
 * área a tempo não leva dano. As posições são em pixels do mapa.
 */
sealed class Aviso(val carga: Float) {
    abstract fun dentro(x: Float, y: Float): Boolean

    /** Uma elipse no chão (um pouco achatada, como os círculos vistos de cima e de frente). */
    class Circulo(val cx: Float, val cy: Float, val raio: Float, carga: Float) : Aviso(carga) {
        val raioY get() = raio * ACHATAMENTO
        override fun dentro(x: Float, y: Float) = naElipse(x, y, cx, cy, raio, raioY)
    }

    /** Uma faixa reta de ([x0], [y0]) até ([x1], [y1]): uma investida ou um mergulho. */
    class Linha(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val largura: Float, carga: Float) : Aviso(carga) {
        override fun dentro(x: Float, y: Float): Boolean {
            val vx = x1 - x0
            val vy = y1 - y0
            val comp2 = vx * vx + vy * vy
            if (comp2 == 0f) return distancia(x, y, x0, y0) <= largura / 2
            val t = (((x - x0) * vx + (y - y0) * vy) / comp2).coerceIn(0f, 1f)
            return distancia(x, y, x0 + vx * t, y0 + vy * t) <= largura / 2
        }
    }

    companion object {
        /** A altura de um círculo no chão, comparada com a largura. */
        const val ACHATAMENTO = 0.7f
    }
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
    /** Tocou num monstro: ele vira o alvo. */
    val alvo: Inimigo? = null,
) {
    companion object {
        val NADA = Comando()
    }
}

/** O ataque normal de cada tipo de arma: até onde alcança, o dano e quantos segundos entre um golpe e outro. */
class AtaqueDaArma(val alcance: Float, val dano: Int, val cadencia: Float, val aDistancia: Boolean) {
    companion object {
        fun de(tipo: TipoDeArma): AtaqueDaArma = when (tipo) {
            TipoDeArma.ESPADA -> AtaqueDaArma(18f, 6, 0.5f, aDistancia = false)
            TipoDeArma.LANCA -> AtaqueDaArma(24f, 6, 0.6f, aDistancia = false)
            TipoDeArma.MACHADO -> AtaqueDaArma(18f, 8, 0.7f, aDistancia = false)
            TipoDeArma.MARTELO -> AtaqueDaArma(16f, 8, 0.75f, aDistancia = false)
            TipoDeArma.ADAGAS -> AtaqueDaArma(14f, 4, 0.32f, aDistancia = false)
            TipoDeArma.ARCO -> AtaqueDaArma(90f, 5, 0.6f, aDistancia = true)
            TipoDeArma.BESTA -> AtaqueDaArma(80f, 7, 0.8f, aDistancia = true)
            TipoDeArma.CAJADO -> AtaqueDaArma(80f, 6, 0.7f, aDistancia = true)
            TipoDeArma.CETRO -> AtaqueDaArma(70f, 5, 0.6f, aDistancia = true)
            TipoDeArma.GRIMORIO -> AtaqueDaArma(75f, 6, 0.65f, aDistancia = true)
        }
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
    /** Segundos de recarga da simples, da forte e da habilidade do peito (0 sem armadura no peito). */
    val recargaSimples: Float = 6f,
    val recargaForte: Float = 10f,
    val recargaPeito: Float = 0f,
    var pocoes: Int = 3,
    /** Quanto o dano dele é multiplicado: o nível e o ataque (ou o poder mágico) do equipamento. */
    val forca: Float = 1f,
    /** A parte do dano dos monstros que a defesa do equipamento segura, de 0 a 1. */
    val defesa: Float = 0f,
    /** Se a proficiência já liberou a forte (a primeira forte vem na proficiência 2). */
    val temForte: Boolean = true,
    /** Quanto da vida máxima cada poção cura. */
    val curaDaPocao: Float = 0.4f,
    /** A parte do dano mágico e de fogo dos monstros que a resistência segura, de 0 a 1. */
    val resistencia: Float = 0f,
    /** A chance de cada golpe normal ser crítico, de 0 a 1 (o CRÍTICO do equipamento). */
    val chanceDeCritico: Float = 0f,
    /** Quanto o passo dele é multiplicado (a VELOCIDADE do equipamento). */
    val velocidade: Float = 1f,
    /** Segundos para cada carga da esquiva voltar. */
    val recargaDaEsquiva: Float = Esquiva.RECARGA,
) {
    val ataque = AtaqueDaArma.de(tipo)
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
    val vidaMax: Int = NivelDoMonstro.vida(especie, nivel)
    var vida: Int = vidaMax

    /** Quanto o dano dele é multiplicado pelo nível: a vida de referência do nível, em centésimos. */
    val forca: Float = NivelDoMonstro.forca(especie, nivel)

    /** A parte do dano do herói que ele segura. */
    val defesa: Float get() = especie.defesa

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

    /** Segundos piscando de branco, depois de levar um golpe. */
    var piscando = 0f
        internal set

    /** A mira do ataque que está preparando e onde ele termina. */
    internal var miraX = 0f
    internal var miraY = 0f
    internal var fimX = 0f
    internal var fimY = 0f
    internal var bate = false
    internal var acertou = false
    internal var recarga = 0f
    internal var chamar = 0f
    internal var angulo = 0f
    internal var fogoAcumulado = 0f

    /** Para que lado ele contorna os obstáculos (1 ou −1): o último que serviu. */
    internal var desvio = 1f

    /** O ponto do caminho para onde ele anda quando algo fica no meio, e até quando vale essa conta. */
    internal var rumoX = 0f
    internal var rumoY = 0f
    internal var rumoAte = -1f

    /** Altura do voo, em pixels acima da sombra. */
    var altura = if (especie.voa) ALTURA_DO_VOO else 0f
        internal set

    val vivo get() = estado != Estado.MORTO
    val raio get() = RAIO.getValue(especie)

    /** O aviso no chão do ataque que ele está preparando. */
    fun aviso(): Aviso? {
        if (estado != Estado.PREPARANDO) return null
        val duracao = PREPARO.getValue(especie)
        val carga = (tempo / duracao).coerceIn(0f, 1f)
        return when (especie) {
            Especie.JAVALI, Especie.CORVO -> Aviso.Linha(x, y, fimX, fimY, if (especie == Especie.JAVALI) 13f else 9f, carga)
            Especie.ESPANTALHO, Especie.BONECO -> Aviso.Circulo(x, y, RAIO_DO_PULO, carga)
            Especie.DIABRETE -> null
        }
    }

    /** Quanto falta para o golpe que ele prepara sair, em segundos. */
    val faltaParaOGolpe get() = PREPARO.getValue(especie) - tempo

    companion object {
        const val ALTURA_DO_VOO = 12f
        const val RAIO_DO_PULO = 22f
        internal val RAIO = mapOf(
            Especie.JAVALI to 10f, Especie.ESPANTALHO to 8f, Especie.CORVO to 6f, Especie.DIABRETE to 7f, Especie.BONECO to 7f,
        )
        internal val PREPARO = mapOf(
            Especie.JAVALI to 0.9f, Especie.ESPANTALHO to 0.7f, Especie.CORVO to 0.45f, Especie.DIABRETE to 0.6f,
            // O boneco do treino avisa com folga: é ali que o herói aprende a sair do chão vermelho.
            Especie.BONECO to 1.3f,
        )
    }
}

/** De quem é o tiro e como ele é desenhado. */
enum class TipoDeTiro { BOLA_DE_FOGO, FLECHA, MAGIA }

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
) {
    var x = x
        internal set
    var y = y
        internal set
    val origemX = x
    val origemY = y

    /** Onde o tiro vai parar, se uma árvore, pedra ou casa estiver no caminho; null se chega. */
    internal var bloqueio: Bloqueio? = null
    var andou = 0f
        internal set
    val comprimento = distancia(x, y, paraX, paraY)

    /** Direção, para o desenho. */
    val dx get() = (paraX - origemX) / max(comprimento, 0.001f)
    val dy get() = (paraY - origemY) / max(comprimento, 0.001f)

    /** Segundos até a bola de fogo cair. */
    val faltaParaCair get() = (comprimento - andou) / Batalha.VELOCIDADE_DA_BOLA

    /** A bola de fogo marca no chão onde vai cair, se nada estiver no caminho. */
    fun aviso(): Aviso? {
        if (tipo != TipoDeTiro.BOLA_DE_FOGO || bloqueio != null) return null
        return Aviso.Circulo(paraX, paraY, Batalha.RAIO_DA_EXPLOSAO, (andou / max(comprimento, 1f)).coerceIn(0f, 1f))
    }
}

/** Como um número que sobe na tela é pintado. */
enum class TipoDeNumero { DANO, CRITICO, NO_HEROI, FOGO, CURA, OURO, AVISO }

/** Efeitos que só aparecem no desenho: números, cortes, impactos, ondas e moedas. */
sealed class Efeito(val x: Float, val y: Float, val duracao: Float) {
    var idade = 0f
        internal set
    val fracao get() = (idade / duracao).coerceIn(0f, 1f)

    /** Um número (ou uma palavra curta) que sobe de onde aconteceu. */
    class Numero(x: Float, y: Float, val texto: String, val tipo: TipoDeNumero) : Efeito(x, y, 0.9f)

    /** O rastro da arma: um crescente na frente do herói. */
    class Corte(x: Float, y: Float, val esquerda: Boolean, val forte: Boolean) : Efeito(x, y, 0.22f)

    /** Um tiro que bateu numa árvore ou pedra, uma explosão de fogo ou um monstro que bateu em alguma coisa. */
    class Impacto(x: Float, y: Float, val fogo: Boolean) : Efeito(x, y, 0.4f)

    /** A onda de uma habilidade de área. */
    class Onda(x: Float, y: Float, val raio: Float, val ult: Boolean) : Efeito(x, y, if (ult) 0.6f else 0.4f)

    /** Moedas que caem do monstro e voam até o herói. */
    class Moeda(x: Float, y: Float, val valor: Int) : Efeito(x, y, 1f)

    /** Penas: os corvos chegando ou caindo. */
    class Penas(x: Float, y: Float) : Efeito(x, y, 0.6f)
}

/**
 * A luta no terreno. Ela acontece no próprio mapa da região: os monstros andam por ele e tudo o que está
 * nele conta (veja [Campo]). O herói anda com o direcional (ou tocando no chão) e ataca sozinho o monstro
 * mais perto, ou o que o jogador tocar; os botões usam as habilidades, a esquiva e a poção.
 *
 * A luta fica dentro de uma zona redonda em volta de onde começou: sair dela é fugir. Tudo é
 * determinístico: o mesmo começo, com os mesmos comandos, dá sempre a mesma luta.
 */
class Batalha(
    val mapa: MapaRegiao,
    val heroi: Lutador,
    monstros: List<Inimigo>,
    /** O centro da zona da luta, em pixels do mapa. */
    val zonaX: Float = heroi.x,
    val zonaY: Float = heroi.y,
    val zonaRaio: Float = ZONA,
    semente: Int = 1,
    /** Quanto o ouro dos monstros é multiplicado (a Moll acha mais ouro). */
    val bonusDeOuro: Float = 1f,
    /** Nas lutas da história e dos chefes não dá para fugir: a borda da zona segura o herói. */
    val podeFugir: Boolean = true,
) {
    val campo = Campo.de(mapa)
    val inimigos = monstros.toMutableList()
    val tiros = mutableListOf<Tiro>()
    val efeitos = mutableListOf<Efeito>()
    private val sorte = Random(semente)

    var tempo = 0f
        private set
    var ouro = 0
        private set
    var fugiu = false
        private set

    /** Segundos de câmera lenta que ainda faltam (a esquiva perfeita e a ult). */
    var lento = 0f
        private set

    /** Segundos de tremor da tela (um monstro que bateu numa pedra, a ult). */
    var tremor = 0f
        private set

    /** O que aconteceu na luta até agora, para medir o equilíbrio. */
    val estatisticas = Estatisticas()

    /** Onde os monstros viram o herói pela última vez. */
    private var vistoX = heroi.x
    private var vistoY = heroi.y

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
    private fun veOHeroi(m: Inimigo) =
        heroi.escondidoHa < Emboscada.PERDE_DE_VISTA || distancia(heroi.x, heroi.y, m.x, m.y) < 20f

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

    private fun avancar(dt: Float, c: Comando) {
        // Depois da vitória, o herói ainda anda e as moedas ainda voam; fugir ou cair encerra tudo.
        if (fugiu || !heroi.vivo) return
        if (!vitoria) {
            estatisticas.tempoReal += dt
            estatisticas.tempoDeJogo += dt
        }
        tempo += dt
        // Na câmera lenta, só o herói anda no tempo normal.
        val dtMundo = if (lento > 0f) dt * LENTIDAO else dt
        lento = max(0f, lento - dt)
        tremor = max(0f, tremor - dt)
        heroiPasso(dt, c)
        for (m in inimigos.toList()) inimigoPasso(m, dtMundo)
        tirosPasso(dtMundo)
        campo.fogo.passo(dtMundo)
        for (e in efeitos) e.idade += dt
        efeitos.removeAll { it.idade >= it.duracao }
        val longe = distancia(heroi.x, heroi.y, zonaX, zonaY)
        if (longe > zonaRaio) {
            if (podeFugir) {
                fugiu = true
            } else {
                val k = (zonaRaio - 0.5f) / longe
                heroi.x = zonaX + (heroi.x - zonaX) * k
                heroi.y = zonaY + (heroi.y - zonaY) * k
            }
        }
    }

    // ---- O herói -------------------------------------------------------------------------------

    private fun heroiPasso(dt: Float, c: Comando) {
        val h = heroi
        h.faltaAtaque = max(0f, h.faltaAtaque - dt)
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
        h.esquiva.passo(dt)
        for (e in h.rastro) e.idade += dt
        h.rastro.removeAll { it.idade > DURACAO_DO_ECO }
        if (c.alvo != null && c.alvo.vivo) h.alvo = c.alvo

        // A poção leva um instante para beber: ele anda devagar e não ataca. Esquivar cancela.
        if (c.pocao && h.pocoes > 0 && h.vida < h.vidaMax && h.bebendo <= 0f && h.faltaPocao <= 0f && h.arrancada <= 0f) {
            h.bebendo = DURACAO_DA_POCAO
        }

        // A esquiva: uma arrancada para onde ele anda (ou para a frente, se está parado).
        if (c.esquivar && h.arrancada <= 0f && h.esquiva.usar()) {
            h.bebendo = 0f
            esquivar(c)
        }
        if (h.bebendo > 0f) {
            h.bebendo = max(0f, h.bebendo - dt)
            if (h.bebendo == 0f) beber()
        }

        if (h.arrancada > 0f) {
            val passo = min(dt, h.arrancada)
            h.arrancada -= passo
            val d = campo.deslizar(h.x, h.y, h.arrancadaX, h.arrancadaY, VELOCIDADE_DA_ARRANCADA * passo)
            h.x = d.x
            h.y = d.y
            if (h.rastro.isEmpty() || distancia(h.rastro.last().x, h.rastro.last().y, h.x, h.y) >= 9f) {
                h.rastro += Eco(h.x, h.y, h.esquerda)
            }
            if (d.distancia < VELOCIDADE_DA_ARRANCADA * passo * 0.5f) h.arrancada = 0f
        } else {
            andar(dt, c)
        }

        // Escondido no trigo ou num arbusto? Logo depois de atacar, não.
        h.revelado = max(0f, h.revelado - dt)
        h.escondidoHa = if (h.revelado <= 0f && campo.esconde(h.x, h.y)) h.escondidoHa + dt else 0f
        // Os monstros ainda o veem no primeiro segundo escondido: a última posição vista já é no meio do trigo.
        if (h.escondidoHa < Emboscada.PERDE_DE_VISTA) {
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

        if (h.bebendo > 0f) return
        if (c.simples) simples()
        if (c.forte) forte()
        if (c.ult) ult()
        if (c.peito) peito()
        atacar()
    }

    private var fogoNoHeroi = 0f
    private var energiaDaVida = 0f
    private var magiaDoAr = 0f

    /** Golpes normais que acertaram e ainda não viraram energia. */
    private var golpesSemEnergia = 0

    private fun beber() {
        val h = heroi
        h.pocoes--
        h.faltaPocao = RECARGA_DA_POCAO
        estatisticas.pocoes++
        val cura = min(h.vidaMax - h.vida, (h.vidaMax * h.curaDaPocao).roundToInt())
        h.vida += cura
        numero(h.x, h.y - 24f, "+$cura", TipoDeNumero.CURA)
    }

    private fun esquivar(c: Comando) {
        val h = heroi
        var dx = c.dx
        var dy = c.dy
        if (dx == 0f && dy == 0f) dx = if (h.esquerda) -1f else 1f
        val n = sqrt(dx * dx + dy * dy)
        h.arrancadaX = dx / n
        h.arrancadaY = dy / n
        h.arrancada = Esquiva.DISTANCIA / VELOCIDADE_DA_ARRANCADA
        h.invulneravel = Esquiva.INVULNERAVEL
        if (dx != 0f) h.esquerda = dx < 0f
        h.rastro += Eco(h.x, h.y, h.esquerda)
        estatisticas.esquivas++
        // Escapou de um ataque marcado? Perto do golpe, é a esquiva perfeita.
        var perfeita = false
        var desviou = false
        for (m in inimigos) {
            val a = m.aviso() ?: continue
            if (!a.dentro(h.x, h.y)) continue
            desviou = true
            if (Esquiva.perfeita(m.faltaParaOGolpe, estavaNaArea = true)) perfeita = true
        }
        for (t in tiros) {
            val a = t.aviso() ?: continue
            if (!a.dentro(h.x, h.y)) continue
            desviou = true
            if (Esquiva.perfeita(t.faltaParaCair, estavaNaArea = true)) perfeita = true
        }
        when {
            perfeita -> {
                estatisticas.perfeitas++
                ganharEnergia(Esquiva.ENERGIA_PERFEITA)
                h.critico = true
                lento = DURACAO_DA_LENTIDAO
                numero(h.x, h.y - 26f, "PERFEITA!", TipoDeNumero.AVISO)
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
        val sozinho = dx == 0f && dy == 0f && alvo != null && alvo === h.alvo && (!aoAlcance(alvo) || tiroBloqueado(alvo))
        if (sozinho && alvo != null) {
            rumoDoHeroi(alvo)
            dx = rumoX - h.x
            dy = rumoY - h.y
        }
        val n = sqrt(dx * dx + dy * dy)
        h.andando = n > 0f
        if (n == 0f) return
        if (abs(dx) > 0.01f) h.esquerda = dx < 0f
        val bebendo = if (h.bebendo > 0f) 0.5f else 1f
        val v = VELOCIDADE_DO_HEROI * h.velocidade * bebendo * campo.velocidade(h.x, h.y) * dt
        val ux = dx / n
        val uy = dy / n
        if (!sozinho) {
            mover(ux * v, uy * v)
            return
        }
        // Indo sozinho até o alvo, ele nunca sai da zona: fugir é só quando o jogador quer.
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
    private fun moverNaZona(mx: Float, my: Float): Float {
        val h = heroi
        val x0 = h.x
        val y0 = h.y
        mover(mx, my)
        val longe = distancia(h.x, h.y, zonaX, zonaY)
        val limite = zonaRaio - 2f
        if (longe > limite) {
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
    private fun tiroBloqueado(m: Inimigo) =
        heroi.ataque.aDistancia && !m.especie.voa && campo.linhaDeTiro(heroi.x, heroi.y, m.x, m.y) != null

    /** Se o monstro está ao alcance do ataque normal do herói (mais [extra] pixels). */
    fun aoAlcance(m: Inimigo, extra: Float = 0f) =
        distancia(heroi.x, heroi.y, m.x, m.y) <= heroi.ataque.alcance + m.raio + extra

    private fun virarPara(m: Inimigo) {
        if (abs(m.x - heroi.x) > 1f) heroi.esquerda = m.x < heroi.x
    }

    /** O ataque normal, sozinho, no alvo que estiver ao alcance. */
    private fun atacar() {
        val h = heroi
        if (h.faltaAtaque > 0f || h.arrancada > 0f) return
        val m = alvo ?: return
        if (!aoAlcance(m)) return
        // Atrás de uma árvore ou pedra: não adianta atirar.
        if (tiroBloqueado(m)) return
        h.faltaAtaque = h.ataque.cadencia
        h.golpe = DURACAO_DO_GOLPE
        virarPara(m)
        val sorteado = h.chanceDeCritico > 0f && sorte.nextFloat() < h.chanceDeCritico
        val critico = h.critico || sorteado || (h.escondido && m.estado != Estado.DORMINDO)
        val emboscada = h.escondido
        h.critico = false
        var dano = h.ataque.dano * (1f + h.combo.bonusDeDano) * h.forca
        if (critico) dano *= multiplicadorDoCritico()
        if (emboscada) dano *= 1f + Emboscada.BONUS
        if (h.ataque.aDistancia) {
            val tipo = if (h.tipo == TipoDeArma.ARCO || h.tipo == TipoDeArma.BESTA) TipoDeTiro.FLECHA else TipoDeTiro.MAGIA
            // O tiro sai da mão; colado numa árvore ou pedra, sai do meio do herói.
            val mao = h.x + (if (h.esquerda) -6f else 6f)
            val x = if (campo.linhaDeTiro(h.x, h.y, mao, h.y) == null) mao else h.x
            tiros += Tiro(tipo, x, h.y, m.x, m.y, dano.roundToInt(), alvo = m, critico = critico)
        } else {
            efeitos += Efeito.Corte(h.x + (if (h.esquerda) -9f else 9f), h.y - 9f, h.esquerda, forte = false)
            acertarComGolpe(m, dano, critico)
        }
        if (emboscada) numero(h.x, h.y - 28f, "EMBOSCADA!", TipoDeNumero.AVISO)
        // Atacar revela onde ele está: a emboscada vale só para o primeiro golpe.
        h.revelado = REVELADO
        h.escondidoHa = 0f
    }

    /** O crítico causa 1,5 vez o dano; o do Arqueiro, o dobro. */
    private fun multiplicadorDoCritico() = if (heroi.tipo == TipoDeArma.ARCO) 2f else 1.5f

    /**
     * Um golpe normal que acertou, com o dano [bruto] (antes da defesa do monstro). Conta no combo; o terceiro
     * da sequência bate mais forte e empurra. Cada golpe enche a magia, e a cada dois, a energia.
     */
    private fun acertarComGolpe(m: Inimigo, bruto: Float, critico: Boolean) {
        val h = heroi
        val finalizador = h.combo.acertou(tempo)
        ganharMagia(if (finalizador) MAGIA_DO_FINALIZADOR else MAGIA_POR_GOLPE)
        golpesSemEnergia++
        if (golpesSemEnergia >= Energia.GOLPES_POR_PONTO) {
            golpesSemEnergia = 0
            ganharEnergia(Energia.POR_GOLPE)
        }
        val dano = danoNoMonstro(m, if (finalizador) bruto * FINALIZADOR else bruto)
        ferir(m, dano, critico)
        if (finalizador && m.vivo) empurrar(m, h.x, h.y, Empurrao.DO_FINALIZADOR, dano)
    }

    /** O dano de um golpe do herói depois da defesa do monstro e da diferença de nível. */
    private fun danoNoMonstro(m: Inimigo, bruto: Float): Int =
        max(1, (bruto * (1f - m.defesa) * Paridade.danoDoHeroi(m.nivel - heroi.nivel)).roundToInt())

    private fun ganharEnergia(quanto: Int) {
        heroi.energia = min(Energia.MAXIMA, heroi.energia + quanto)
    }

    /** A energia de uma habilidade que acertou [alvos] monstros: 2 por monstro, até 3. */
    private fun energiaDaHabilidade(alvos: Int) {
        if (alvos > 0) ganharEnergia(Energia.POR_HABILIDADE * min(alvos, Energia.ALVOS_DA_HABILIDADE))
    }

    private fun ganharMagia(quanto: Int) {
        heroi.magia = min(heroi.magiaMax, heroi.magia + quanto)
    }

    /** A simples: um golpe forte no alvo (1,8 vez o ataque normal). */
    private fun simples() {
        val h = heroi
        if (h.faltaSimples > 0f || h.magia < CUSTO_SIMPLES) return
        val m = alvo ?: return
        if (!aoAlcance(m, extra = 8f)) return
        h.magia -= CUSTO_SIMPLES
        h.faltaSimples = h.recargaSimples
        h.golpe = DURACAO_DO_GOLPE * 1.5f
        virarPara(m)
        efeitos += Efeito.Corte(h.x + (if (h.esquerda) -10f else 10f), h.y - 9f, h.esquerda, forte = true)
        energiaDaHabilidade(1)
        val dano = danoNoMonstro(m, h.ataque.dano * 1.8f * (1f + h.combo.bonusDeDano) * h.forca)
        ferir(m, dano, critico = false)
        if (m.vivo) empurrar(m, h.x, h.y, 14f, dano)
    }

    /** A forte: um golpe em volta do herói, que acerta e empurra todos os monstros perto. */
    private fun forte() {
        val h = heroi
        if (!h.temForte || h.faltaForte > 0f || h.magia < CUSTO_FORTE) return
        h.magia -= CUSTO_FORTE
        h.faltaForte = h.recargaForte
        h.golpe = DURACAO_DO_GOLPE * 2f
        efeitos += Efeito.Onda(h.x, h.y, RAIO_DA_FORTE, ult = false)
        val bruto = h.ataque.dano * 2.4f * (1f + h.combo.bonusDeDano) * h.forca
        var alvos = 0
        for (m in inimigos.filter { it.vivo && distancia(h.x, h.y, it.x, it.y) <= RAIO_DA_FORTE + it.raio }) {
            alvos++
            val dano = danoNoMonstro(m, bruto)
            ferir(m, dano, critico = false)
            if (m.vivo) empurrar(m, h.x, h.y, 20f, dano)
        }
        energiaDaHabilidade(alvos)
    }

    /** A ult: com a energia cheia, uma explosão grande em volta do herói. */
    private fun ult() {
        val h = heroi
        if (!h.ultPronta) return
        h.energia = 0
        estatisticas.ults++
        h.golpe = DURACAO_DO_GOLPE * 2.5f
        h.invulneravel = max(h.invulneravel, 0.6f)
        lento = max(lento, 0.4f)
        tremor = 0.4f
        efeitos += Efeito.Onda(h.x, h.y, RAIO_DA_ULT, ult = true)
        val bruto = h.ataque.dano * 5f * h.forca
        for (m in inimigos.filter { it.vivo && distancia(h.x, h.y, it.x, it.y) <= RAIO_DA_ULT + it.raio }) {
            val dano = danoNoMonstro(m, bruto)
            ferir(m, dano, critico = true)
            if (m.vivo) empurrar(m, h.x, h.y, 30f, dano)
        }
    }

    /** A habilidade do peito: um escudo que segura o dano por um tempo. */
    private fun peito() {
        val h = heroi
        if (h.recargaPeito <= 0f || h.faltaPeito > 0f) return
        h.faltaPeito = h.recargaPeito
        h.escudo = max(1, (h.vidaMax * ESCUDO).roundToInt())
        h.duracaoDoEscudo = DURACAO_DO_ESCUDO
        ganharEnergia(Energia.POR_HABILIDADE)
        numero(h.x, h.y - 28f, "ESCUDO", TipoDeNumero.AVISO)
    }

    /** O herói apanha. A esquiva e o escudo protegem; levar dano zera o combo e enche a energia. */
    private fun ferirHeroi(dano: Int, deX: Float, deY: Float, deFogo: Boolean = false, magico: Boolean = false): Boolean {
        val h = heroi
        // Ganha a luta, acabou o perigo: o fogo que sobrou no trigo só queima o chão.
        if (vitoria) return false
        if (!deFogo && h.invulneravel > 0f) return false
        // A defesa segura os golpes físicos; a resistência, os mágicos e os de fogo.
        val reducao = if (magico) h.resistencia else h.defesa
        var resto = if (deFogo) dano else max(1, (dano * (1f - reducao)).roundToInt())
        if (h.escudo > 0) {
            val segura = min(h.escudo, resto)
            h.escudo -= segura
            resto -= segura
            if (resto == 0) {
                numero(h.x, h.y - 26f, "0", TipoDeNumero.AVISO)
                return true
            }
        }
        h.vida = max(0, h.vida - resto)
        estatisticas.danoRecebido += resto
        if (!deFogo) estatisticas.golpesLevados++
        h.apanhou = 0.25f
        if (!deFogo) h.combo.levouDano()
        // A energia também enche apanhando: 1 a cada [Energia.VIDA_POR_PONTO]% da vida máxima perdida.
        energiaDaVida += resto * 100f / h.vidaMax / Energia.VIDA_POR_PONTO
        if (energiaDaVida >= 1f) {
            val e = energiaDaVida.toInt()
            energiaDaVida -= e
            ganharEnergia(e)
        }
        numero(h.x + (h.x - deX).coerceIn(-4f, 4f), h.y - 24f, "-$resto", if (deFogo) TipoDeNumero.FOGO else TipoDeNumero.NO_HEROI)
        return true
    }

    // ---- Os monstros ---------------------------------------------------------------------------

    /** O dano de um golpe do monstro: a % da vida de referência do nível dele, e a diferença de nível. */
    private fun danoDe(m: Inimigo) = danoDoGolpe(m, DANO.getValue(m.especie))

    private fun danoDoGolpe(m: Inimigo, porcento: Float) =
        max(1, (porcento * m.forca * Paridade.danoDoMonstro(m.nivel - heroi.nivel)).roundToInt())

    /** Um monstro leva dano. Morto, ele solta moedas. */
    private fun ferir(m: Inimigo, dano: Int, critico: Boolean, deFogo: Boolean = false) {
        if (!m.vivo) return
        estatisticas.danoCausado += min(dano, m.vida)
        m.vida = max(0, m.vida - dano)
        m.piscando = 0.15f
        val tipo = when {
            deFogo -> TipoDeNumero.FOGO
            critico -> TipoDeNumero.CRITICO
            else -> TipoDeNumero.DANO
        }
        numero(m.x + (sorte.nextFloat() - 0.5f) * 6f, m.y - 22f - m.altura, if (critico) "$dano!" else "$dano", tipo)
        // O espantalho acorda com o primeiro golpe.
        if (m.estado == Estado.DORMINDO) mudar(m, Estado.ANDANDO)
        if (m.vida == 0) {
            mudar(m, Estado.MORTO)
            if (heroi.alvo === m) heroi.alvo = null
            val valor = ((m.nivel * 3 + 1) * bonusDeOuro * m.peso).roundToInt()
            if (valor > 0) {
                ouro += valor
                efeitos += Efeito.Moeda(m.x, m.y - m.altura, valor)
            }
            if (m.especie == Especie.CORVO) efeitos += Efeito.Penas(m.x, m.y - m.altura)
        }
    }

    /**
     * Empurra o monstro para longe de ([deX], [deY]). Contra uma árvore, pedra, cerca ou casa, ele fica
     * tonto e leva o dano do impacto; na água rasa, fica encharcado; no fogo, começa a queimar.
     */
    private fun empurrar(m: Inimigo, deX: Float, deY: Float, distancia: Float, danoDoGolpe: Int) {
        val r = Empurrao.aplicar(campo, m.x, m.y, m.x - deX, m.y - deY, distancia, m.especie)
        m.x = r.x
        m.y = r.y
        if (r.bateuEm != null) {
            val impacto = max(1, (danoDoGolpe * Empurrao.IMPACTO).roundToInt())
            efeitos += Efeito.Impacto(m.x + (m.x - deX).coerceIn(-6f, 6f), m.y - 6f, fogo = false)
            tremor = max(tremor, 0.15f)
            ferir(m, impacto, critico = false)
            if (m.vivo) atordoar(m, r.tonto)
        }
        if (r.encharcado) {
            m.encharcado = ENCHARCADO
            m.queimando = 0f
        }
        if (r.pegouFogo) m.queimando = Incendio.QUEIMADURA
    }

    private fun atordoar(m: Inimigo, segundos: Float) {
        m.tonto = segundos
        mudar(m, Estado.TONTO)
        numero(m.x, m.y - 30f - m.altura, "TONTO!", TipoDeNumero.AVISO)
    }

    private fun mudar(m: Inimigo, estado: Estado) {
        m.estado = estado
        m.tempo = 0f
        m.acertou = false
    }

    private fun inimigoPasso(m: Inimigo, dt: Float) {
        m.tempo += dt
        m.piscando = max(0f, m.piscando - dt)
        m.encharcado = max(0f, m.encharcado - dt)
        if (!m.vivo) return
        if (m.especie.voa) {
            val base = if (m.estado == Estado.ATACANDO && m.especie == Especie.CORVO) 3f else Inimigo.ALTURA_DO_VOO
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
            // O espantalho pegando fogo corre sem rumo e põe fogo no trigo por onde passa.
            if (m.especie == Especie.ESPANTALHO && m.estado != Estado.FUGINDO && m.estado != Estado.TONTO) {
                mudar(m, Estado.FUGINDO)
                m.angulo = sorte.nextFloat() * 2f * PI.toFloat()
            }
        }

        when (m.estado) {
            Estado.TONTO -> {
                m.tonto -= dt
                if (m.tonto <= 0f) mudar(m, Estado.ANDANDO)
            }
            Estado.FUGINDO -> fugir(m, dt)
            else -> when (m.especie) {
                Especie.JAVALI -> javali(m, dt)
                Especie.ESPANTALHO -> espantalho(m, dt)
                Especie.CORVO -> corvo(m, dt)
                Especie.DIABRETE -> diabrete(m, dt)
                Especie.BONECO -> boneco(m, dt)
            }
        }
    }

    /**
     * Anda na direção dada, deslizando pelas paredes (quem voa passa por cima). Se algo segura o passo, contorna
     * pelos lados. Devolve se andou.
     */
    private fun andarMonstro(m: Inimigo, dx: Float, dy: Float, velocidade: Float, dt: Float): Boolean {
        val n = sqrt(dx * dx + dy * dy)
        if (n < 0.001f) return false
        val lento = if (m.encharcado > 0f) Campo.NA_AGUA else 1f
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
        // Os monstros não saem da zona da luta: na borda, voltam para dentro.
        val longe = distancia(m.x, m.y, zonaX, zonaY)
        val limite = zonaRaio - BORDA_DOS_MONSTROS
        if (longe > limite && longe > distancia(x0, y0, zonaX, zonaY)) {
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

    private fun passoDoMonstro(m: Inimigo, mx: Float, my: Float) {
        if (pisavel(m, m.x + mx, m.y)) m.x += mx
        if (pisavel(m, m.x, m.y + my)) m.y += my
    }

    /** Se o monstro pode estar no ponto: quem anda e quem voa alto, como o [Campo] diz; quem voa baixo, desviando do alto. */
    private fun pisavel(m: Inimigo, x: Float, y: Float) =
        if (m.especie.voaBaixo) campo.livreVoandoBaixo(x, y) else campo.podePisar(x, y, m.especie.voa)

    private fun javali(m: Inimigo, dt: Float) {
        val h = heroi
        val d = distancia(m.x, m.y, h.x, h.y)
        when (m.estado) {
            Estado.PREPARANDO -> {
                m.esquerda = m.fimX < m.x
                if (m.tempo >= Inimigo.PREPARO.getValue(m.especie)) mudar(m, Estado.ATACANDO)
            }
            Estado.ATACANDO -> {
                // A investida: reta até o fim marcado no chão.
                val falta = distancia(m.x, m.y, m.fimX, m.fimY)
                val passo = min(falta, VELOCIDADE_DA_INVESTIDA * dt)
                if (falta > 0.5f) {
                    m.x += (m.fimX - m.x) / falta * passo
                    m.y += (m.fimY - m.y) / falta * passo
                }
                if (!m.acertou && distancia(m.x, m.y, h.x, h.y) < m.raio + 5f) {
                    m.acertou = true
                    if (ferirHeroi(danoDe(m), m.x, m.y)) empurrarHeroi(m.fimX - m.miraX, m.fimY - m.miraY, 14f)
                }
                if (falta - passo <= 0.5f) {
                    if (m.bate) {
                        efeitos += Efeito.Impacto(m.x + (if (m.esquerda) -9f else 9f), m.y - 5f, fogo = false)
                        tremor = max(tremor, 0.25f)
                        ferir(m, max(1, (m.vidaMax * DANO_DA_BATIDA).roundToInt()), critico = false)
                        if (m.vivo) atordoar(m, m.especie.tontoAoBater)
                    } else {
                        mudar(m, Estado.DESCANSANDO)
                    }
                }
            }
            Estado.DESCANSANDO -> if (m.tempo >= 1f) {
                mudar(m, Estado.ANDANDO)
                m.recarga = 1.2f
            }
            else -> {
                m.recarga -= dt
                // Raspa o casco e marca a linha da investida até onde ela vai parar. Se o caminho está
                // fechado logo na frente (uma cerca, uma pedra), ele contorna andando.
                val caminho = if (veOHeroi(m) && d < 110f && m.recarga <= 0f) {
                    campo.deslizar(m.x, m.y, h.x - m.x, h.y - m.y, ALCANCE_DA_INVESTIDA).takeIf { it.distancia >= 30f }
                } else {
                    null
                }
                if (caminho != null) {
                    m.miraX = m.x
                    m.miraY = m.y
                    m.fimX = caminho.x
                    m.fimY = caminho.y
                    m.bate = caminho.bateuEm != null
                    mudar(m, Estado.PREPARANDO)
                } else if (veOHeroi(m)) {
                    // Sem espaço para investir, chega mais perto ou contorna o que está no meio.
                    if (d > 18f) perseguir(m, h.x, h.y, 26f, dt)
                } else {
                    vagar(m, dt, 18f)
                }
            }
        }
    }

    private fun espantalho(m: Inimigo, dt: Float) {
        val h = heroi
        val d = distancia(m.x, m.y, h.x, h.y)
        when (m.estado) {
            Estado.DORMINDO -> if (d < 34f && !h.escondido) {
                numero(m.x, m.y - 36f, "!", TipoDeNumero.AVISO)
                mudar(m, Estado.PREPARANDO)
            }
            Estado.PREPARANDO -> if (m.tempo >= Inimigo.PREPARO.getValue(m.especie)) {
                // O pulo: cai em volta de onde estava.
                if (Aviso.Circulo(m.x, m.y, Inimigo.RAIO_DO_PULO, 1f).dentro(h.x, h.y)) {
                    ferirHeroi(danoDe(m), m.x, m.y)
                }
                efeitos += Efeito.Onda(m.x, m.y, Inimigo.RAIO_DO_PULO, ult = false)
                mudar(m, Estado.DESCANSANDO)
            }
            Estado.DESCANSANDO -> if (m.tempo >= 0.8f) {
                mudar(m, Estado.ANDANDO)
                m.recarga = 2.5f
            }
            else -> {
                m.recarga -= dt
                m.chamar -= dt
                if (m.chamar <= 0f) {
                    m.chamar = 8f
                    if (inimigos.count { it.vivo && it.especie == Especie.CORVO } < 2) chamarCorvos(m)
                }
                if (m.recarga <= 0f && d < 28f && veOHeroi(m)) {
                    mudar(m, Estado.PREPARANDO)
                } else if (veOHeroi(m)) {
                    // Anda aos pulinhos, apoiado no pau.
                    if (d > 16f && (m.tempo * 3f).toInt() % 2 == 0) perseguir(m, h.x, h.y, 30f, dt)
                } else {
                    vagar(m, dt, 12f)
                }
            }
        }
    }

    /**
     * O boneco de palha do treino do Piaro: não sai do lugar. Quando o herói chega perto, o Piaro gira o
     * cajado em volta dele, com o chão marcado em vermelho; quem sair a tempo não leva nada.
     */
    private fun boneco(m: Inimigo, dt: Float) {
        val h = heroi
        when (m.estado) {
            Estado.PREPARANDO -> if (m.tempo >= Inimigo.PREPARO.getValue(m.especie)) {
                if (Aviso.Circulo(m.x, m.y, Inimigo.RAIO_DO_PULO, 1f).dentro(h.x, h.y)) ferirHeroi(danoDe(m), m.x, m.y)
                efeitos += Efeito.Onda(m.x, m.y, Inimigo.RAIO_DO_PULO, ult = false)
                mudar(m, Estado.DESCANSANDO)
            }
            Estado.DESCANSANDO -> if (m.tempo >= 2.2f) mudar(m, Estado.ANDANDO)
            else -> if (distancia(m.x, m.y, h.x, h.y) < 36f) mudar(m, Estado.PREPARANDO)
        }
    }

    private fun chamarCorvos(m: Inimigo) {
        for (lado in listOf(-1f, 1f)) {
            val c = Inimigo(Especie.CORVO, m.x + lado * 22f, m.y - 10f, nivel = m.nivel, invocado = true)
            c.recarga = 1.2f + sorte.nextFloat()
            c.angulo = if (lado < 0) PI.toFloat() else 0f
            inimigos += c
            efeitos += Efeito.Penas(c.x, c.y - c.altura)
        }
        numero(m.x, m.y - 36f, "CROC!", TipoDeNumero.AVISO)
    }

    private fun fugir(m: Inimigo, dt: Float) {
        if (m.queimando <= 0f) {
            mudar(m, Estado.ANDANDO)
            return
        }
        // Corre sem rumo, virando de vez em quando e quando bate em alguma coisa.
        if (sorte.nextFloat() < dt * 1.5f) m.angulo += (sorte.nextFloat() - 0.5f) * 2.5f
        if (!andarMonstro(m, cos(m.angulo), sin(m.angulo), 46f, dt)) m.angulo += PI.toFloat() * (0.5f + sorte.nextFloat())
        campo.fogo.acender(Campo.tile(m.x), Campo.tile(m.y))
    }

    private fun corvo(m: Inimigo, dt: Float) {
        val h = heroi
        when (m.estado) {
            Estado.PREPARANDO -> {
                m.esquerda = m.fimX < m.x
                if (m.tempo >= Inimigo.PREPARO.getValue(m.especie)) mudar(m, Estado.ATACANDO)
            }
            Estado.ATACANDO -> {
                val falta = distancia(m.x, m.y, m.fimX, m.fimY)
                val passo = min(falta, 150f * dt)
                if (falta > 0.5f) {
                    m.x += (m.fimX - m.x) / falta * passo
                    m.y += (m.fimY - m.y) / falta * passo
                }
                if (!m.acertou && distancia(m.x, m.y, h.x, h.y) < 9f) {
                    m.acertou = true
                    ferirHeroi(danoDe(m), m.x, m.y)
                }
                if (falta - passo <= 0.5f) {
                    mudar(m, Estado.ANDANDO)
                    m.recarga = 2.2f + sorte.nextFloat() * 1.5f
                    m.angulo = atan2(m.y - h.y, m.x - h.x)
                }
            }
            else -> {
                // Voa em volta do herói (ou de onde ele foi visto) e mergulha.
                m.recarga -= dt
                val cx = if (veOHeroi(m)) h.x else vistoX
                val cy = if (veOHeroi(m)) h.y else vistoY
                m.angulo += dt * 1.6f
                val ax = cx + cos(m.angulo) * 44f
                val ay = cy + sin(m.angulo) * 30f
                andarMonstro(m, ax - m.x, ay - m.y, 70f, dt)
                if (m.recarga <= 0f && veOHeroi(m)) {
                    val dx = h.x - m.x
                    val dy = h.y - m.y
                    val n = max(1f, sqrt(dx * dx + dy * dy))
                    m.miraX = m.x
                    m.miraY = m.y
                    m.fimX = m.x + dx / n * (n + 18f)
                    m.fimY = m.y + dy / n * (n + 18f)
                    mudar(m, Estado.PREPARANDO)
                }
            }
        }
    }

    private fun diabrete(m: Inimigo, dt: Float) {
        val h = heroi
        val ve = veOHeroi(m)
        val alvoX = if (ve) h.x else vistoX
        val alvoY = if (ve) h.y else vistoY
        val d = distancia(m.x, m.y, alvoX, alvoY)
        when (m.estado) {
            Estado.PREPARANDO -> {
                m.esquerda = m.miraX < m.x
                if (m.tempo >= Inimigo.PREPARO.getValue(m.especie)) {
                    atirar(m)
                    mudar(m, Estado.ANDANDO)
                    m.recarga = 2.4f + sorte.nextFloat() * 0.8f
                }
            }
            else -> {
                m.recarga -= dt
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
                andarMonstro(m, dx / n * perto - dy / n * 0.6f * lado, dy / n * perto + dx / n * 0.6f * lado, 34f, dt)
                m.esquerda = alvoX < m.x
                if (m.recarga <= 0f && d < 150f) {
                    // Sem ver o herói, atira onde ele foi visto: no trigo, isso vira um incêndio.
                    m.miraX = alvoX
                    m.miraY = alvoY
                    mudar(m, Estado.PREPARANDO)
                }
            }
        }
    }

    private fun atirar(m: Inimigo) {
        val t = Tiro(TipoDeTiro.BOLA_DE_FOGO, m.x, m.y, m.miraX, m.miraY, danoDe(m), magico = true)
        t.bloqueio = campo.linhaDeTiro(t.x, t.y, t.paraX, t.paraY)
        tiros += t
    }

    /** Anda à toa, devagar. */
    private fun vagar(m: Inimigo, dt: Float, velocidade: Float) {
        if (sorte.nextFloat() < dt * 0.8f) m.angulo = sorte.nextFloat() * 2f * PI.toFloat()
        if (!andarMonstro(m, cos(m.angulo), sin(m.angulo), velocidade, dt)) m.angulo += PI.toFloat()
    }

    private fun empurrarHeroi(dx: Float, dy: Float, distancia: Float) {
        val d = campo.deslizar(heroi.x, heroi.y, dx, dy, distancia)
        heroi.x = d.x
        heroi.y = d.y
    }

    // ---- Os tiros ------------------------------------------------------------------------------

    private fun tirosPasso(dt: Float) {
        for (t in tiros.toList()) {
            val velocidade = if (t.tipo == TipoDeTiro.BOLA_DE_FOGO) VELOCIDADE_DA_BOLA else VELOCIDADE_DA_FLECHA
            // As flechas e magias do herói seguem o monstro.
            val paraX = t.alvo?.takeIf { it.vivo }?.x ?: t.paraX
            val paraY = t.alvo?.takeIf { it.vivo }?.y ?: t.paraY
            val falta = distancia(t.x, t.y, paraX, paraY)
            val passo = min(falta, velocidade * dt)
            val nx = if (falta > 0f) t.x + (paraX - t.x) / falta * passo else t.x
            val ny = if (falta > 0f) t.y + (paraY - t.y) / falta * passo else t.y
            // Uma árvore, pedra ou casa no caminho para o tiro.
            val bloqueio = campo.linhaDeTiro(t.x, t.y, nx, ny)
            if (bloqueio != null && !(t.alvo?.especie?.voa ?: false)) {
                tiros.remove(t)
                efeitos += Efeito.Impacto(bloqueio.x, bloqueio.y - 8f, fogo = t.tipo == TipoDeTiro.BOLA_DE_FOGO)
                if (t.tipo != TipoDeTiro.BOLA_DE_FOGO) numero(bloqueio.x, bloqueio.y - 20f, "BLOQUEADO", TipoDeNumero.AVISO)
                continue
            }
            t.x = nx
            t.y = ny
            t.andou += passo
            if (t.tipo == TipoDeTiro.BOLA_DE_FOGO) {
                // Acerta o herói no caminho ou explode onde ia cair.
                val noHeroi = distancia(t.x, t.y, heroi.x, heroi.y) < 7f && heroi.invulneravel <= 0f
                if (noHeroi || falta - passo <= 0.5f) {
                    tiros.remove(t)
                    explodir(t)
                }
            } else if (falta - passo <= 0.5f) {
                tiros.remove(t)
                val m = t.alvo
                if (m != null && m.vivo) acertarComGolpe(m, t.dano.toFloat(), t.critico)
            }
        }
    }

    private fun explodir(t: Tiro) {
        efeitos += Efeito.Impacto(t.x, t.y - 4f, fogo = true)
        if (Aviso.Circulo(t.x, t.y, RAIO_DA_EXPLOSAO, 1f).dentro(heroi.x, heroi.y)) {
            if (ferirHeroi(t.dano, t.x, t.y, magico = t.magico) && heroi.escudo == 0) heroi.queimando = Incendio.QUEIMADURA
        }
        campo.fogo.acenderEm(t.x, t.y)
    }

    private fun numero(x: Float, y: Float, texto: String, tipo: TipoDeNumero) {
        efeitos += Efeito.Numero(x, y, texto, tipo)
    }

    companion object {
        /** Passo da simulação, em segundos. */
        const val PASSO = 1f / 60f

        /** Raio da zona da luta, em pixels: sair dela é fugir. */
        const val ZONA = 140f

        /** Os monstros andam até tantos pixels da borda da zona. */
        const val BORDA_DOS_MONSTROS = 10f

        /** Segundos até refazer a conta do caminho em volta de um obstáculo. */
        const val REFAZ_O_RUMO = 0.3f

        /** Os giros tentados para contornar um obstáculo, em radianos, para um lado e para o outro. */
        private val DESVIOS = floatArrayOf(0.8f, 1.6f, 2.3f)

        const val VELOCIDADE_DO_HEROI = 62f
        const val VELOCIDADE_DA_ARRANCADA = 260f
        const val VELOCIDADE_DA_INVESTIDA = 175f
        const val ALCANCE_DA_INVESTIDA = 110f
        const val VELOCIDADE_DA_BOLA = 95f
        const val VELOCIDADE_DA_FLECHA = 220f
        const val RAIO_DA_EXPLOSAO = 11f
        const val RAIO_DA_FORTE = 30f
        const val RAIO_DA_ULT = 58f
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

        /** O terceiro golpe da sequência bate esta vez o normal. */
        const val FINALIZADOR = 1.5f

        /** Segundos bebendo a poção, e até poder beber outra. */
        const val DURACAO_DA_POCAO = 0.5f
        const val RECARGA_DA_POCAO = 6f

        /** O javali que bate numa pedra perde esta parte da vida. */
        const val DANO_DA_BATIDA = 0.05f

        /** O dano de cada ataque dos monstros, em % da vida de referência do nível deles. */
        val DANO = mapOf(
            Especie.JAVALI to 12f, Especie.ESPANTALHO to 9f, Especie.CORVO to 7f, Especie.DIABRETE to 9f, Especie.BONECO to 6f,
        )
    }
}
