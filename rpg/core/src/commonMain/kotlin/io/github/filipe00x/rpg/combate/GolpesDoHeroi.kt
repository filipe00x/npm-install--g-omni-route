package io.github.filipe00x.rpg.combate

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O golpe normal que o herói está dando, do preparo até a volta. A tela desenha cada [quadro] dele (de 1/30 s):
 * o preparo, o rastro, o contato (no quadro [contato], quando o golpe acerta ou o tiro sai) e a volta.
 */
class GolpeDoHeroi internal constructor(
    val ataque: AtaqueDaArma,
    /** A posição deste golpe na sequência de 3: o 3º é a assinatura da família. */
    val posicao: Int,
    angulo: Float,
    internal val alvo: Inimigo,
    /** O elemento deste golpe (o cajado dos elementos troca a cada golpe); null nas outras armas. */
    val elemento: Propriedade? = null,
) {
    val terceiro: Boolean get() = posicao == 3

    /** Para onde o golpe vai, em radianos, no chão (0 é a direita; o y cresce para baixo). */
    var angulo = angulo
        internal set

    /** Segundos desde o começo do golpe. */
    var idade = 0f
        internal set

    /** O quadro do golpe, contado do 0. */
    val quadro: Int get() = (idade * 30f + 0.001f).toInt()

    /** O quadro em que o golpe acerta (ou o tiro sai). */
    val contato: Int = if (terceiro) ataque.familia.contatoDoTerceiro else ataque.familia.contato

    /** Quantos quadros o golpe dura (cabe na cadência da arma). */
    val quadros: Int = max(
        contato + 2,
        min(if (terceiro) ataque.familia.quadrosDoTerceiro else ataque.familia.quadros, (ataque.cadencia * 30f).toInt()),
    )

    /** O golpe já acertou (ou o tiro já saiu). */
    var saiu = false
        internal set

    /** Onde o alvo estava no contato (ou agora, antes dele). */
    var alvoX = alvo.x
        internal set
    var alvoY = alvo.y
        internal set

    /** De onde o herói saiu no avanço do 3º (a estocada longa, o atravessar), para os ecos. */
    var deX = 0f
        internal set
    var deY = 0f
        internal set

    /** Quantos monstros o golpe pegou no contato (0: errou). */
    var pegou = 0
        internal set

    internal var extras = 0
    internal var critico = false
    internal var dobra = false
    internal var bruto = 0f

    /** Já contou no combo (os golpes de vários tiros contam uma vez só). */
    internal var contou = false

    val acabou: Boolean get() = quadro >= quadros
}

/**
 * Uma marca no chão deixada por um golpe do herói: a fenda da obsidiana (uma linha que queima) ou o chão em
 * brasa do malho. Quem pisa nela começa a queimar.
 */
class ChaoDoHeroi internal constructor(
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float,
    /** O raio do círculo (no chão em brasa) ou a largura da fenda. */
    val raio: Float,
    val circulo: Boolean,
    val duracao: Float,
) {
    var idade = 0f
        internal set
    val fracao: Float get() = (idade / duracao).coerceIn(0f, 1f)

    fun dentro(x: Float, y: Float): Boolean =
        if (circulo) naElipse(x, y, x0, y0, raio, raio * Aviso.ACHATAMENTO) else naFaixa(x, y, x0, y0, x1, y1, raio)
}

/** O jeito de uma partícula que sai de um golpe (só desenho). */
enum class TipoDeParticula(val duracao: Float) {
    /** 2 fios de palha que voam do forcado. */
    PALHA(0.5f),

    /** 2 lascas que voam do machado. */
    LASCAS(0.45f),

    /** O anel de poeira da pancada, na cor do chão. */
    POEIRA(0.4f),

    /** 2 brasas que sobem (queimar). */
    BRASAS(0.4f),

    /** Um floco (frio). */
    FLOCO(0.3f),

    /** Uma gota vermelha que cai (sangrar). */
    GOTA_VERMELHA(0.3f),

    /** Uma gota azul (encharcar). */
    GOTA_AZUL(0.3f),

    /** Uma bolha verde (veneno). */
    BOLHA(0.4f),

    /** Um "+" claro (luz). */
    LUZ(0.35f),

    /** Um ponto verde que voa até o herói (drenar). */
    DRENO(0.3f),

    /** 3 pontos de luz que voam do alvo até o herói (a cura do selo). */
    CURA(0.35f),

    /** Areia levantada (as jambiyas). */
    AREIA(0.4f),

    /** Uma rachadura no contorno (rachar). */
    RACHADURA(0.3f),
}

/** Partículas de um golpe ou de uma propriedade, saindo de ([x], [y]) para o lado [angulo]. */
class Particulas internal constructor(x: Float, y: Float, val tipo: TipoDeParticula, val cor: Int, val angulo: Float = 0f) :
    Efeito(x, y, tipo.duracao)

/** Um anel que abre de 0 até [raio] (o tremor, o estouro do orbe, o selo). */
class AnelDoGolpe internal constructor(x: Float, y: Float, val raio: Float, val cor: Int, val selo: Boolean = false) :
    Efeito(x, y, if (selo) 0.5f else 0.32f)

/** O feixe do cetro, da mão até o alvo: nasce de uma vez e afina até sumir. */
class Feixe internal constructor(x: Float, y: Float, val paraX: Float, val paraY: Float, val cor1: Int, val cor2: Int) :
    Efeito(x, y, 8f / 30f)

/** O raio do choque, em zigue-zague, de um monstro a outro. */
class RaioDoChoque internal constructor(x: Float, y: Float, val paraX: Float, val paraY: Float) : Efeito(x, y, 6f / 30f)

/** A corda do arpão, do herói até o monstro puxado. */
class Corda internal constructor(x: Float, y: Float, internal val monstro: Inimigo) : Efeito(x, y, 0.2f) {
    val paraX: Float get() = monstro.x
    val paraY: Float get() = monstro.y - 6f
}

/** A estrela do cetro da estrela, caindo no alvo. */
class EstrelaCadente internal constructor(x: Float, y: Float, val raio: Float) : Efeito(x, y, 0.45f)

/** A flecha cravada no monstro por meio segundo. */
class Cravada internal constructor(internal val monstro: Inimigo, val dx: Float, val dy: Float, val cor: Int) :
    Efeito(monstro.x, monstro.y, 0.5f) {
    val noX: Float get() = monstro.x
    val noY: Float get() = monstro.y - 8f - monstro.altura
}

/** O escudo do martelo segurando um golpe de frente. */
class Aparo internal constructor(x: Float, y: Float) : Efeito(x, y, 7f / 30f)

/**
 * O golpe normal do herói: escolhe o alvo, dá o golpe da família quadro a quadro, solta os tiros e aplica o
 * que a arma faz a mais (as propriedades e os especiais). Também cuida do que essas armas deixam nos monstros
 * (lentidão, prisão, sangramento, veneno, rachaduras, marca, cegueira) e do escudo do martelo.
 */
internal class GolpesDoHeroi(private val b: Batalha) {
    private val h: Lutador get() = b.heroi
    private val a: AtaqueDaArma get() = h.ataque

    /** O golpe de agora (null entre um golpe e outro). */
    var atual: GolpeDoHeroi? = null
        private set

    /** As fendas e o chão em brasa que os golpes deixaram. */
    val chao = mutableListOf<ChaoDoHeroi>()

    /** Quando saiu o último golpe (o escudo do martelo só segura enquanto o herói ataca). */
    private var ultimoGolpe = -99f

    /** A fúria do machado de batalha: acertos seguidos, até [FURIA_MAXIMA]. */
    var furia = 0
        private set

    /** Segundos que o herói está parado (o arco élfico carrega). */
    private var parado = 0f

    /** O próximo elemento do cajado dos elementos. */
    private var elemento = 0

    /** O herói atacou há pouco: o escudo do martelo está na frente e o cetro das asas corre mais. */
    fun atacando(): Boolean = atual != null || b.tempo - ultimoGolpe < ATACANDO

    /** A cadência de agora: a fúria do machado de batalha acelera. */
    fun cadencia(): Float = if (a.tem(Especial.FURIA)) a.cadencia / (1f + 0.05f * furia) else a.cadencia

    /** O golpe do herói de agora, com a força e o combo, antes da defesa do monstro. */
    private fun golpeBase(): Float = a.dano * (1f + h.combo.bonusDeDano) * h.forca

    // ---- O golpe, quadro a quadro --------------------------------------------------------------

    /** Começa um golpe no monstro [m] (que já está ao alcance). */
    fun comecar(m: Inimigo) {
        val posicao = h.combo.comecou(b.tempo)
        val e = if (a.tem(Especial.ELEMENTOS)) ELEMENTOS[elemento++ % ELEMENTOS.size] else null
        val g = GolpeDoHeroi(a, posicao, atan2(m.y - h.y, m.x - h.x), m, e)
        g.deX = h.x
        g.deY = h.y
        atual = g
        h.faltaAtaque = cadencia()
        b.virarPara(m)
        b.registrar("golpe ${a.familia} $posicao")
    }

    /**
     * Larga o golpe (a esquiva, a poção, uma habilidade, um empurrão). Antes do contato, ele não conta: dá para
     * golpear logo de novo. Depois, só a volta da arma acaba (o que ainda ia sair, como o 2º sopro, não sai).
     */
    fun cancelar() {
        val g = atual ?: return
        atual = null
        if (g.saiu) return
        h.faltaAtaque = 0f
        h.combo.voltar(g.posicao)
    }

    /** O herói apanhou: a fúria recomeça (a sequência recomeça no combo). */
    fun apanhou() {
        furia = 0
    }

    /** Anda o golpe de agora, as marcas no chão e o tempo parado. */
    fun passo(dt: Float) {
        parado = if (h.andando) 0f else parado + dt
        for (c in chao) c.idade += dt
        chao.removeAll { it.idade >= it.duracao }
        if (chao.isNotEmpty()) for (m in b.inimigos) {
            if (m.vivo && !m.especie.voa && chao.any { it.dentro(m.x, m.y) }) queimar(m, QUEIMA_DO_CHAO)
        }
        val g = atual ?: return
        g.idade += dt
        if (!g.saiu) {
            antesDoContato(g)
            if (g.quadro >= g.contato) {
                g.saiu = true
                contato(g)
            }
        } else {
            depoisDoContato(g)
        }
        if (atual === g && g.acabou) atual = null
    }

    /** O avanço antes do contato: a estocada longa anda 12 px em 2 quadros; o atravessar passa para trás do alvo. */
    private fun antesDoContato(g: GolpeDoHeroi) {
        val m = g.alvo
        if (m.vivo) {
            g.alvoX = m.x
            g.alvoY = m.y
        }
        if (!g.terceiro) return
        when (g.ataque.terceiro) {
            Terceiro.ESTOCADA_LONGA -> while (g.extras < 2 && g.quadro >= 1 + g.extras) {
                g.extras++
                val falta = if (m.vivo) distancia(h.x, h.y, m.x, m.y) - b.corpo(m) - 1f else 6f
                val d = min(6f, max(0f, falta))
                if (d > 0f) {
                    h.rastro += Eco(h.x, h.y, h.esquerda)
                    b.moverNaZona(cos(g.angulo) * d, sin(g.angulo) * d)
                }
            }
            Terceiro.ATRAVESSAR -> if (g.extras == 0 && g.quadro >= 1) {
                g.extras = 1
                atravessar(g)
            }
            else -> Unit
        }
    }

    /** As adagas passam para trás do alvo, deixando 3 ecos; se não cabe (parede, borda), cortam de onde estão. */
    private fun atravessar(g: GolpeDoHeroi) {
        val m = g.alvo
        if (!m.vivo) return
        val dx = m.x - h.x
        val dy = m.y - h.y
        val n = max(1f, sqrt(dx * dx + dy * dy))
        for (alem in floatArrayOf(ATRAVESSA, ATRAVESSA * 0.6f)) {
            val x = m.x + dx / n * alem
            val y = m.y + dy / n * alem
            if (!b.campo.podePisar(x, y) || b.distanciaNaZona(x, y) > b.zonaRaio - 2f) continue
            g.deX = h.x
            g.deY = h.y
            for (k in 1..3) {
                val f = k / 4f
                h.rastro += Eco(h.x + (x - h.x) * f, h.y + (y - h.y) * f, h.esquerda)
            }
            h.x = x
            h.y = y
            h.invulneravel = max(h.invulneravel, 0.1f)
            h.esquerda = m.x < h.x
            g.angulo = atan2(m.y - h.y, m.x - h.x)
            return
        }
    }

    /** O golpe acerta (ou o tiro sai). */
    private fun contato(g: GolpeDoHeroi) {
        val m = g.alvo
        if (m.vivo) {
            g.alvoX = m.x
            g.alvoY = m.y
            g.angulo = atan2(m.y - h.y, m.x - h.x)
            b.virarPara(m)
        }
        decidir(g)
        ultimoGolpe = b.tempo
        b.registrar("contato ${a.forma}" + if (g.terceiro) " ${a.terceiro}" else "")
        when (a.forma) {
            FormaDoAtaque.ARCO, FormaDoAtaque.LINHA, FormaDoAtaque.CIRCULO -> deperto(g)
            FormaDoAtaque.SOPRO -> sopro(g)
            FormaDoAtaque.TIRO -> atirar(g)
            FormaDoAtaque.ORBE -> soltarTiro(g, TipoDeTiro.ORBE, g.angulo, if (g.terceiro) a.terceiro.dano else 1f)
            FormaDoAtaque.FEIXE -> feixe(g)
            FormaDoAtaque.MAO -> mao(g)
        }
        // Atacar revela onde ele está: a emboscada vale só para o primeiro golpe, e a sombra se desfaz.
        h.revelado = Batalha.REVELADO
        h.escondidoHa = 0f
        b.ults.apagar(Reforco.SOMBRA)
    }

    /** O crítico, a emboscada e a carga do arco élfico: decididos no contato. */
    private fun decidir(g: GolpeDoHeroi) {
        val m = g.alvo
        val chance = h.chanceDeCritico + if (a.tem(Propriedade.DRAGAO)) CRITICO_DO_DRAGAO else 0f
        val sorteado = chance > 0f && b.sorte.nextFloat() < chance
        val emboscada = h.escondido
        // A mira do dragão (a ult do arco de osso) deixa todo golpe crítico e 30% mais forte.
        g.critico = h.critico || sorteado || (emboscada && m.estado != Estado.DORMINDO) || b.ults.tiroCritico
        g.dobra = h.critico
        h.critico = false
        var bruto = golpeBase() * b.ults.maisDanoNoTiro
        if (g.critico) bruto *= b.multiplicadorDoCritico()
        if (emboscada) {
            bruto *= 1f + Emboscada.BONUS
            b.numero(h.x, h.y - 28f, "EMBOSCADA!", TipoDeNumero.AVISO)
        }
        if (a.tem(Especial.PARADO_CARREGA) && parado >= PARADO) {
            bruto *= 1.3f
            parado = 0f
        }
        g.bruto = bruto
    }

    /** Depois do contato: a 2ª estocada da rapieira, os tiques do sopro e os virotes da rajada. */
    private fun depoisDoContato(g: GolpeDoHeroi) {
        when {
            g.ataque.forma == FormaDoAtaque.SOPRO -> if (g.extras < 2 && g.quadro >= g.contato + 3 * (g.extras + 1)) {
                g.extras++
                tiqueDoSopro(g)
            }
            g.terceiro && g.ataque.terceiro == Terceiro.ESTOCADA_DUPLA -> if (g.extras == 0 && g.quadro >= g.contato + 3) {
                g.extras = 1
                val alvos = naLinha(g.angulo, a.alcance, a.largura).take(1)
                if (alvos.isNotEmpty()) bater(g, alvos, a.terceiro.dano)
            }
            g.ataque.tem(Especial.RAJADA) -> if (g.extras < 2 && g.quadro >= g.contato + 4 * (g.extras + 1)) {
                g.extras++
                virote(g, g.angulo, RAJADA)
            }
        }
    }

    // ---- De perto ------------------------------------------------------------------------------

    private fun deperto(g: GolpeDoHeroi) {
        val t = g.terceiro
        val alvos: List<Inimigo> = when {
            !t -> when (a.forma) {
                FormaDoAtaque.ARCO -> noArco(g.angulo, a.alcance, a.angulo)
                FormaDoAtaque.LINHA -> naLinha(g.angulo, a.alcance, a.largura).take(1 + a.atravessa)
                else -> noCirculo(
                    h.x + cos(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA,
                    h.y + sin(g.angulo) * AtaqueDaArma.CENTRO_DA_PANCADA, a.largura,
                )
            }
            else -> when (a.terceiro) {
                Terceiro.GIRO -> noArco(g.angulo, 22f, 360f)
                Terceiro.RODOPIO -> noArco(g.angulo, 24f, 360f)
                Terceiro.CEIFA -> noArco(g.angulo, 30f, 180f)
                Terceiro.TREMOR -> noCirculo(h.x, h.y, 30f)
                Terceiro.ESTOCADA_LONGA -> naLinha(g.angulo, a.alcanceDoTerceiro, 8f)
                Terceiro.TRES_PONTAS -> (-1..1).flatMap { naLinha(g.angulo + it * 10f * GRAU, 40f, 8f) }.distinct()
                Terceiro.ATRAVESSAR -> listOfNotNull(g.alvo.takeIf { it.vivo && distancia(h.x, h.y, it.x, it.y) <= a.alcance + it.raio + 8f })
                Terceiro.ARREMESSO -> emptyList()
                // A revirada do forcado e a estocada dupla da rapieira pegam o primeiro da linha.
                else -> if (a.forma == FormaDoAtaque.LINHA) naLinha(g.angulo, a.alcance, a.largura).take(1) else noArco(g.angulo, a.alcance, a.angulo)
            }
        }
        if (t && a.terceiro == Terceiro.ARREMESSO) {
            // O machado das duas luas vai 60 px e volta.
            contar(g)
            soltarTiro(g, TipoDeTiro.MACHADO, g.angulo, a.terceiro.dano)
            return
        }
        if (t && a.terceiro == Terceiro.TREMOR) {
            b.tremer(2f, 0.2f)
            b.efeitos += AnelDoGolpe(h.x, h.y, 30f, a.cor1)
        }
        if (t && a.tem(Especial.MEIA_LUA)) soltarTiro(g, TipoDeTiro.MEIA_LUA, g.angulo, 1f)
        if (t && a.tem(Especial.FACA_NO_TERCEIRO)) soltarTiro(g, TipoDeTiro.FACA, g.angulo, 1f)
        if (t && a.tem(Especial.FENDA)) {
            chao += ChaoDoHeroi(h.x, h.y, h.x + cos(g.angulo) * 30f, h.y + sin(g.angulo) * 30f, 6f, circulo = false, duracao = 1f)
        }
        if (t && a.tem(Especial.CHAO_EM_BRASA)) chao += ChaoDoHeroi(h.x, h.y, h.x, h.y, 16f, circulo = true, duracao = 2f)
        if (alvos.isEmpty()) {
            errou(g)
            return
        }
        val mult = if (t) a.terceiro.dano else 1f
        if (t && a.terceiro == Terceiro.ATRAVESSAR) {
            // Dois cortes pelas costas: são críticos.
            val bruto = if (g.critico) g.bruto else g.bruto * b.multiplicadorDoCritico()
            g.critico = true
            g.bruto = bruto
            bater(g, alvos, mult)
            if (alvos[0].vivo) bater(g, alvos, mult, contaNoCombo = false)
        } else {
            bater(g, alvos, mult)
        }
        // O passo do golpe: a espada avança 4 px, as adagas 6 (nunca para dentro do monstro).
        if (!t || a.terceiro != Terceiro.ATRAVESSAR) avancar(g, a.passo)
    }

    /** Os monstros vivos no arco de [raio] e [abertura] graus, virado para [angulo]. */
    fun noArco(angulo: Float, raio: Float, abertura: Float): List<Inimigo> = b.inimigos.filter { m ->
        if (!m.vivo) return@filter false
        val d = distancia(h.x, h.y, m.x, m.y)
        if (d > raio + m.raio && !b.encostado(m)) return@filter false
        abertura >= 360f || d < m.raio + 2f ||
            abs(diferencaDeAngulo(atan2(m.y - h.y, m.x - h.x), angulo)) <= abertura / 2f * GRAU
    }

    /** Os monstros vivos na estocada de [comprimento] × [largura], do mais perto ao mais longe. */
    fun naLinha(angulo: Float, comprimento: Float, largura: Float, deX: Float = h.x, deY: Float = h.y): List<Inimigo> {
        val ux = cos(angulo)
        val uy = sin(angulo)
        return b.inimigos.mapNotNull { m ->
            if (!m.vivo) return@mapNotNull null
            val dx = m.x - deX
            val dy = m.y - deY
            val ao = dx * ux + dy * uy
            val lado = abs(-dx * uy + dy * ux)
            // Do herói, quem está encostado no corpo dele está ao alcance de qualquer estocada.
            val chega = ao <= comprimento + m.raio || (deX == h.x && deY == h.y && b.encostado(m))
            if (ao >= -m.raio && chega && lado <= largura / 2f + m.raio) m to ao else null
        }.sortedBy { it.second }.map { it.first }
    }

    /** Os monstros vivos no círculo de [raio] em volta de ([x], [y]). */
    fun noCirculo(x: Float, y: Float, raio: Float): List<Inimigo> =
        b.inimigos.filter { it.vivo && distancia(x, y, it.x, it.y) <= raio + it.raio }

    /** Anda [px] pixels na direção do golpe (para trás, se negativo), sem entrar no alvo nem sair da zona. */
    private fun avancar(g: GolpeDoHeroi, px: Float) {
        if (px == 0f) return
        val m = g.alvo
        var d = px
        // O passo para no corpo do alvo (veja [Batalha.corpo]): o herói não empurra quem é firme andando.
        if (px > 0f && m.vivo) d = min(px, max(0f, distancia(h.x, h.y, m.x, m.y) - b.corpo(m) - 1f))
        if (abs(d) < 0.01f) return
        b.moverNaZona(cos(g.angulo) * d, sin(g.angulo) * d)
    }

    /** Um golpe de perto que pegou [alvos]: conta no combo uma vez e acerta cada um. */
    private fun bater(g: GolpeDoHeroi, alvos: List<Inimigo>, mult: Float, contaNoCombo: Boolean = true) {
        if (contaNoCombo) contar(g)
        g.pegou = max(g.pegou, alvos.size)
        for (m in alvos) {
            acertar(m, g, g.bruto * mult, h.x, h.y)
            pancada(m, g, g.angulo)
            when (a.familia) {
                FamiliaDeArma.FORCADO -> b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.PALHA, 0, g.angulo)
                FamiliaDeArma.MACHADO -> b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.LASCAS, 0, g.angulo)
                FamiliaDeArma.MARTELO -> if (!g.terceiro) b.efeitos += Particulas(m.x, m.y, TipoDeParticula.POEIRA, 0, g.angulo)
                else -> Unit
            }
        }
    }

    /** O estouro do acerto em [m], na altura do peito, para o lado [angulo]: maior no 3º golpe e no crítico. */
    private fun pancada(m: Inimigo, g: GolpeDoHeroi, angulo: Float) {
        val forca = (if (g.terceiro) 1.45f else 1f) + if (g.critico) 0.25f else 0f
        b.efeitos += Pancada(m.x, m.y - 9f * m.especie.porte - m.altura, angulo, g.ataque.jeito, g.ataque.cor1, g.ataque.cor2, forca, g.posicao, g.critico)
    }

    // ---- O sopro do cajado do dragão -----------------------------------------------------------

    private fun sopro(g: GolpeDoHeroi) = tiqueDoSopro(g)

    /** Um dos 3 tiques do sopro: o leque de [AtaqueDaArma.angulo] graus até [AtaqueDaArma.alcance] px. */
    private fun tiqueDoSopro(g: GolpeDoHeroi) {
        val alvos = noArco(g.angulo, a.alcance, a.angulo)
        if (alvos.isEmpty()) {
            if (g.extras == 2 && !g.contou) errou(g)
            return
        }
        if (!g.contou) contar(g)
        val mult = (if (g.terceiro) a.terceiro.dano else 1f) / 3f
        for (m in alvos) acertar(m, g, g.bruto * mult, h.x, h.y, contaParada = false)
        g.pegou = max(g.pegou, alvos.size)
    }

    // ---- Os tiros ------------------------------------------------------------------------------

    /** O arco solta a flecha (o crescente, 3 em leque); a besta, o virote (a de repetição, uma rajada). */
    private fun atirar(g: GolpeDoHeroi) {
        if (a.familia == FamiliaDeArma.ARCO) {
            val mult = if (g.terceiro) a.terceiro.dano else 1f
            if (g.terceiro && a.terceiro == Terceiro.LEQUE_DE_FLECHAS) {
                for (k in -1..1) soltarTiro(g, TipoDeTiro.FLECHA, g.angulo + k * 15f * GRAU, mult)
            } else {
                soltarTiro(g, TipoDeTiro.FLECHA, g.angulo, mult)
            }
            // A flecha carregada: o herói salta 8 px para trás.
            if (g.terceiro && a.terceiro == Terceiro.FLECHA_CARREGADA) {
                h.rastro += Eco(h.x, h.y, h.esquerda)
                avancar(g, -8f)
            }
        } else {
            virote(g, g.angulo, if (a.tem(Especial.RAJADA)) RAJADA else 1f)
            if (g.terceiro) b.fila.pedir(a.familia.vibracao, b.relogio)
        }
    }

    private fun virote(g: GolpeDoHeroi, angulo: Float, parte: Float) {
        val mult = parte * if (g.terceiro) a.terceiro.dano else 1f
        soltarTiro(g, TipoDeTiro.VIROTE, angulo, mult)
        // O coice: cada tiro recua 3 px.
        avancar(g, a.passo)
    }

    /** O grimório solta a mão de sombra (o do corvo, dois corvinhos em curvas opostas). */
    private fun mao(g: GolpeDoHeroi) {
        val mult = if (g.terceiro) a.terceiro.dano else 1f
        if (a.tem(Especial.CORVINHOS)) {
            soltarTiro(g, TipoDeTiro.CORVINHO, g.angulo, mult * CORVINHO).curva = 1f
            soltarTiro(g, TipoDeTiro.CORVINHO, g.angulo, mult * CORVINHO).curva = -1f
        } else {
            soltarTiro(g, TipoDeTiro.MAO, g.angulo, mult).curva = 1f
        }
    }

    /** Um tiro do golpe [g], saindo da mão do herói para o lado [angulo], com [mult] do golpe. */
    private fun soltarTiro(g: GolpeDoHeroi, tipo: TipoDeTiro, angulo: Float, mult: Float): Tiro {
        val mao = h.x + if (h.esquerda) -6f else 6f
        val x = if (b.campo.linhaDeTiro(h.x, h.y, mao, h.y) == null) mao else h.x
        val alcance = when (tipo) {
            TipoDeTiro.MEIA_LUA -> 50f
            TipoDeTiro.FACA -> 60f
            TipoDeTiro.MACHADO -> 60f
            TipoDeTiro.ORBE, TipoDeTiro.MAO, TipoDeTiro.CORVINHO -> a.alcance * 1.6f
            else -> a.alcance + 20f
        }
        val velocidade = when (tipo) {
            TipoDeTiro.MEIA_LUA -> 200f
            TipoDeTiro.FACA -> 260f
            TipoDeTiro.MACHADO -> 180f
            else -> a.velocidadeDoTiro
        }
        val t = Tiro(
            tipo, x, h.y, x + cos(angulo) * alcance, h.y + sin(angulo) * alcance, (g.bruto * mult).roundToInt(),
            alvo = g.alvo.takeIf { it.vivo }, critico = g.critico, velocidade = velocidade, dobraAPostura = g.dobra,
            golpe = g,
        )
        t.vx = cos(angulo)
        t.vy = sin(angulo)
        t.alcanceMaximo = alcance
        t.multiplicador = mult
        t.vira = when (tipo) {
            TipoDeTiro.FLECHA, TipoDeTiro.ORBE, TipoDeTiro.MAO, TipoDeTiro.CORVINHO -> a.vira
            else -> 0f
        }
        t.atravessa = when {
            tipo == TipoDeTiro.MEIA_LUA || tipo == TipoDeTiro.MACHADO -> 99
            !g.terceiro -> a.atravessa
            a.terceiro == Terceiro.FLECHA_CARREGADA -> 2 + a.atravessa
            a.terceiro == Terceiro.VIROTE_PESADO -> 99
            else -> a.atravessa
        }
        t.estouro = if (g.terceiro && tipo != TipoDeTiro.MEIA_LUA && tipo != TipoDeTiro.FACA) a.estouroDoTerceiro else 0f
        t.ricochetes = if (a.tem(Especial.RICOCHETE) && tipo == TipoDeTiro.ORBE) 1 else 0
        b.tiros += t
        b.registrar("tiro $tipo")
        return t
    }

    /** O cetro: o feixe acerta na hora (o 3º é o selo; o da estrela, a estrela; o da pérola salta). */
    private fun feixe(g: GolpeDoHeroi) {
        val m = g.alvo
        if (!m.vivo || distancia(h.x, h.y, m.x, m.y) > a.alcance + m.raio + 10f || b.tiroBloqueado(m)) {
            errou(g)
            return
        }
        val maoX = h.x + if (h.esquerda) -6f else 6f
        b.efeitos += Feixe(maoX, h.y - 12f, m.x, m.y - 8f - m.altura, a.cor1, a.cor2)
        if (!g.terceiro) {
            bater(g, listOf(m), 1f)
        } else {
            val alvos = noCirculo(m.x, m.y, 14f).ifEmpty { listOf(m) }
            if (a.terceiro == Terceiro.ESTRELA) {
                b.efeitos += EstrelaCadente(m.x, m.y, 14f)
                bater(g, alvos, a.terceiro.dano)
                for (o in alvos) if (o.vivo) atordoarControle(o, 0.5f)
            } else {
                b.efeitos += AnelDoGolpe(m.x, m.y, 14f, a.cor1, selo = true)
                bater(g, alvos, a.terceiro.dano)
                if (a.curaNoTerceiro > 0f) {
                    curar(a.curaNoTerceiro)
                    b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.CURA, a.cor1)
                }
            }
        }
        if (a.tem(Especial.RICOCHETE)) {
            val o = b.inimigos.filter { it.vivo && it !== m && distancia(m.x, m.y, it.x, it.y) <= 40f }
                .minByOrNull { distancia(m.x, m.y, it.x, it.y) }
            if (o != null) {
                b.efeitos += Feixe(m.x, m.y - 8f - m.altura, o.x, o.y - 8f - o.altura, a.cor1, a.cor2)
                acertar(o, g, g.bruto * 0.6f, m.x, m.y)
            }
        }
    }

    /** Anda um tiro do herói: os teleguiados viram atrás do alvo; o tiro para no que tocar, no obstáculo ou na borda. */
    fun tiroPasso(t: Tiro, dt: Float) {
        val alvo = t.alvo?.takeIf { it.vivo }
        if (t.voltando) {
            // O machado das duas luas volta para a mão.
            val dx = b.heroi.x - t.x
            val dy = b.heroi.y - t.y
            val n = sqrt(dx * dx + dy * dy)
            if (n < 6f) {
                remover(t)
                return
            }
            t.vx = dx / n
            t.vy = dy / n
        } else if (t.vira > 0f && alvo != null) {
            val quer = atan2(alvo.y - t.y, alvo.x - t.x)
            val tem = atan2(t.vy, t.vx)
            val d = diferencaDeAngulo(quer, tem)
            val giro = t.vira * GRAU * dt
            val novo = tem + d.coerceIn(-giro, giro)
            t.vx = cos(novo)
            t.vy = sin(novo)
        }
        val passo = t.velocidade * dt
        val nx = t.x + t.vx * passo
        val ny = t.y + t.vy * passo
        val bloqueio = b.campo.linhaDeTiro(t.x, t.y, nx, ny)
        if (bloqueio != null && !t.voltando && !(alvo?.especie?.voa ?: false)) {
            b.efeitos += Efeito.Impacto(bloqueio.x, bloqueio.y - 8f, fogo = false)
            b.numero(bloqueio.x, bloqueio.y - 20f, "BLOQUEADO", TipoDeNumero.AVISO)
            remover(t)
            return
        }
        t.x = nx
        t.y = ny
        t.andou += passo
        if (b.distanciaNaZona(t.x, t.y) > b.zonaRaio + Batalha.ALEM_DA_BORDA) {
            b.efeitos += Efeito.Puf(t.x, t.y - 8f)
            remover(t)
            return
        }
        for (m in b.inimigos) {
            if (!m.vivo || m in t.atingidos) continue
            if (distancia(t.x, t.y, m.x, m.y) > m.raio + 2f) continue
            t.atingidos += m
            acertarComTiro(t, m)
            if (t.atravessa > 0) {
                t.atravessa--
                continue
            }
            terminar(t, m)
            return
        }
        if (t.andou >= t.alcanceMaximo) {
            if (t.tipo == TipoDeTiro.MACHADO && !t.voltando) {
                t.voltando = true
                t.atingidos.clear()
                return
            }
            remover(t)
        }
    }

    /** Um tiro do herói pegou [m]. */
    private fun acertarComTiro(t: Tiro, m: Inimigo) {
        val g = t.golpe
        if (g == null) {
            // Um tiro sem golpe: a bola de fogo que o pavês devolveu.
            b.ferir(m, b.danoNoMonstro(m, t.dano.toFloat()), critico = false)
            return
        }
        if (!g.contou) contar(g)
        g.pegou++
        val empurra = when {
            a.tem(Especial.EMPURRA_A_FLECHA) -> if (g.terceiro) 20f else 8f
            g.terceiro -> a.empurraNoTerceiro
            else -> 0f
        }
        acertar(m, g, t.dano.toFloat(), t.x - t.vx * 4f, t.y - t.vy * 4f, empurraForcado = empurra, porTiro = true)
        pancada(m, g, atan2(t.vy, t.vx))
        if (t.tipo == TipoDeTiro.FLECHA || t.tipo == TipoDeTiro.VIROTE) {
            b.efeitos += Cravada(m, t.vx, t.vy, g.ataque.cor1)
        }
        if (t.tipo == TipoDeTiro.MAO || t.tipo == TipoDeTiro.CORVINHO) b.efeitos += AnelDoGolpe(m.x, m.y, 5f, g.ataque.cor1)
    }

    /** O tiro parou em [m]: o estouro (o orbe grande, o virote do sol) e o ricochete do orbe de coral. */
    private fun terminar(t: Tiro, m: Inimigo) {
        b.tiros.remove(t)
        val g = t.golpe ?: return
        if (t.estouro > 0f) {
            b.efeitos += AnelDoGolpe(t.x, t.y, t.estouro, g.ataque.cor1)
            for (o in noCirculo(t.x, t.y, t.estouro)) {
                if (o === m || o in t.atingidos) continue
                acertar(o, g, t.dano.toFloat(), t.x, t.y)
            }
            if (g.ataque.tem(Especial.CONGELA_LACAIOS)) {
                for (o in noCirculo(t.x, t.y, t.estouro)) if (o.vivo && o.especie.papel == Papel.LACAIO) congelar(o, 1f)
            }
        } else if (g.terceiro && g.ataque.tem(Especial.CONGELA_LACAIOS) && m.vivo && m.especie.papel == Papel.LACAIO) {
            congelar(m, 1f)
        }
        if (g.ataque.tem(Especial.ACENDE_O_TRIGO)) b.campo.fogo.acenderEm(t.x, t.y)
        if (t.ricochetes > 0) {
            val o = b.inimigos.filter { it.vivo && it !== m && distancia(t.x, t.y, it.x, it.y) <= 40f }
                .minByOrNull { distancia(t.x, t.y, it.x, it.y) } ?: return
            val r = Tiro(
                t.tipo, t.x, t.y, o.x, o.y, t.dano, alvo = o, critico = t.critico, velocidade = t.velocidade, golpe = g,
            )
            val ang = atan2(o.y - t.y, o.x - t.x)
            r.vx = cos(ang)
            r.vy = sin(ang)
            r.vira = t.vira
            r.alcanceMaximo = 50f
            r.atingidos += m
            r.multiplicador = t.multiplicador
            b.tiros += r
        }
    }

    /** O tiro some sem pegar ninguém: se nenhum tiro do mesmo golpe pegou, o golpe errou. */
    private fun remover(t: Tiro) {
        b.tiros.remove(t)
        val g = t.golpe ?: return
        if (!g.contou && b.tiros.none { it.golpe === g }) errou(g)
    }

    // ---- O acerto ------------------------------------------------------------------------------

    /** O golpe (ou o tiro dele) acertou: conta no combo, enche a magia e a energia; o 3º vibra. */
    private fun contar(g: GolpeDoHeroi) {
        if (g.contou) return
        g.contou = true
        val fim = h.combo.acertou(b.tempo, g.posicao)
        b.ganharMagia(if (fim) Batalha.MAGIA_DO_FINALIZADOR else Batalha.MAGIA_POR_GOLPE)
        b.golpeQueAcertou()
        if (fim && g.ataque.familia != FamiliaDeArma.BESTA) b.fila.pedir(g.ataque.familia.vibracao, b.relogio)
        if (g.ataque.tem(Especial.FURIA)) furia = min(FURIA_MAXIMA, furia + 1)
        if (fim) terceiroAcertou(g)
        b.registrar("acerto ${g.ataque.familia} ${g.posicao}")
    }

    /** O que o 3º golpe faz a mais, no herói: a cura do machado do sol e do lótus, o pulo do cetro das asas. */
    private fun terceiroAcertou(g: GolpeDoHeroi) {
        val a = g.ataque
        if (a.familia != FamiliaDeArma.CETRO && a.curaNoTerceiro > 0f) curar(a.curaNoTerceiro)
        if (a.tem(Especial.LOTUS)) {
            curar(0.02f)
            b.ganharEnergia(1)
        }
        if (a.tem(Especial.ASAS)) {
            val perto = b.inimigos.filter { it.vivo }.minByOrNull { distancia(h.x, h.y, it.x, it.y) }
            if (perto != null) {
                val ang = atan2(h.y - perto.y, h.x - perto.x)
                h.rastro += Eco(h.x, h.y, h.esquerda)
                b.moverNaZona(cos(ang) * 12f, sin(ang) * 12f)
            }
        }
    }

    /** O golpe não pegou ninguém: a sequência não anda (o próximo golpe tenta de novo). */
    private fun errou(g: GolpeDoHeroi) {
        h.combo.voltar(g.posicao)
        b.registrar("errou ${g.ataque.familia} ${g.posicao}")
    }

    /**
     * O golpe [g] acerta [m] com [bruto] (antes da defesa), vindo de ([deX], [deY]): o dano, a parada da luta,
     * a postura, o empurrão e o que a arma faz a mais.
     */
    private fun acertar(
        m: Inimigo,
        g: GolpeDoHeroi,
        bruto: Float,
        deX: Float,
        deY: Float,
        empurraForcado: Float? = null,
        porTiro: Boolean = false,
        contaParada: Boolean = true,
    ) {
        if (!m.vivo) return
        val a = g.ataque
        val t = g.terceiro
        val luz = a.tem(Propriedade.LUZ) && (m.especie.demonio || m.especie.mortoVivo)
        val dano = b.danoNoMonstro(m, if (luz) bruto * (1f + LUZ) else bruto)
        if (contaParada) {
            if (t || g.critico) {
                b.congelar(2, m)
                b.tremer(1f, 0.08f)
            } else if (a.cadencia >= Batalha.CADENCIA_RAPIDA) {
                b.congelar(1, m)
            }
        }
        b.ferir(m, dano, g.critico)
        b.ults.aoAcertar(m, g.critico, g)
        if (a.tem(Propriedade.DRENAR)) {
            curarVida(max(1, (dano * DRENO).roundToInt()))
            b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.DRENO, CorDoRastro.VERDE)
        }
        if (a.tem(Especial.ESCUDO_DO_DANO)) {
            h.escudo = min((h.vidaMax * 0.2f).roundToInt(), h.escudo + max(1, (dano * 0.05f).roundToInt()))
            h.duracaoDoEscudo = max(h.duracaoDoEscudo, 3f)
        }
        if (luz || a.tem(Propriedade.LUZ)) b.efeitos += Particulas(m.x, m.y - 10f - m.altura, TipoDeParticula.LUZ, a.cor2)
        if (!m.vivo) return
        // A postura: o 3º gasta o dobro (o tremor, o triplo); a arma pura, 10% a mais.
        val fator = when {
            t && a.terceiro == Terceiro.TREMOR -> 3f
            t || g.dobra -> Postura.DOBRO
            else -> 1f
        }
        b.danoDePostura(m, Postura.daArma(a.arma?.tipo ?: h.tipo) * fator * a.fatorDePostura)
        if (!m.vivo) return
        propriedades(m, g, dano)
        if (!m.vivo) return
        if (t) terceiroNoMonstro(m, g)
        if (!m.vivo) return
        val empurra = empurraForcado ?: if (t) a.empurraNoTerceiro else 0f
        if (empurra > 0f) b.empurrar(m, deX, deY, empurra, dano) else if (!porTiro) b.empurrinho(m, deX, deY)
    }

    /** O que o 3º faz a mais no monstro: a revirada, a queda dos lacaios, a marca, o puxão, a areia, a prisão. */
    private fun terceiroNoMonstro(m: Inimigo, g: GolpeDoHeroi) {
        val a = g.ataque
        when (a.terceiro) {
            Terceiro.REVIRADA -> m.revirado = REVIRADA
            Terceiro.TREMOR -> if (m.especie.papel == Papel.LACAIO) b.atordoar(m, 0.5f, "CAIU!")
            Terceiro.AGARRAR -> marcar(m, if (a.tem(Especial.OLHO)) 5f else 3f, 0.1f)
            else -> Unit
        }
        if (a.tem(Especial.PRENDE_NO_TERCEIRO)) prender(m, a.prende)
        if (a.tem(Especial.MARCA_NO_TERCEIRO)) marcar(m, 4f, 0.1f)
        if (a.tem(Especial.ATORDOA_DEMONIO) && m.especie.demonio) atordoarControle(m, 0.3f)
        if (a.tem(Especial.LANTERNA)) cegar(m, 0.5f)
        if (a.tem(Especial.AREIA)) {
            b.efeitos += Particulas(m.x, m.y, TipoDeParticula.AREIA, CorDoRastro.AREIA)
            for (o in noCirculo(m.x, m.y, 12f)) cegar(o, 1f)
        }
        if (a.tem(Especial.PUXA_NO_TERCEIRO)) {
            b.efeitos += Corda(h.x + if (h.esquerda) -6f else 6f, h.y - 10f, m)
            puxar(m, h.x, h.y, 20f)
        }
        if (a.tem(Especial.PUXA_VIZINHOS)) {
            for (o in b.inimigos) if (o.vivo && o !== m && distancia(o.x, o.y, m.x, m.y) <= 40f) puxar(o, m.x, m.y, 10f)
        }
    }

    /** As propriedades da arma (ou o elemento do cajado dos elementos) no monstro [m] que levou [dano]. */
    private fun propriedades(m: Inimigo, g: GolpeDoHeroi, dano: Int) {
        val a = g.ataque
        val lista = g.elemento?.let { listOf(it) } ?: a.propriedades
        if (lista.isEmpty()) return
        val sai = g.terceiro || b.sorte.nextFloat() < Propriedade.CHANCE
        for (p in lista) {
            if (p.sorteada && !sai) continue
            when (p) {
                Propriedade.QUEIMAR -> queimar(m, QUEIMA)
                Propriedade.FRIO -> esfriar(m, 2f)
                Propriedade.CHOQUE -> choque(m, g, dano)
                Propriedade.LUZ, Propriedade.DRENAR -> Unit
                Propriedade.DRAGAO -> if (g.critico) {
                    if (a.tem(Especial.SANGRA_NO_CRITICO)) sangrar(m) else queimar(m, QUEIMA)
                }
                Propriedade.SANGRAR -> sangrar(m)
                Propriedade.ENCHARCAR -> {
                    encharcar(m)
                    b.empurrinho(m, h.x, h.y)
                }
                Propriedade.RACHAR -> {
                    m.rachaduras = min(3, m.rachaduras + 1)
                    m.rachado = 4f
                    b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.RACHADURA, CorDoRastro.PRETO)
                }
                Propriedade.PRENDER -> prender(m, a.prende)
                Propriedade.VENENO -> envenenar(m)
                Propriedade.CEGAR -> cegar(m, 1f)
            }
            if (!m.vivo) return
        }
    }

    /** 40% do golpe salta para 1 monstro a até 30 px (mais 25% se ele está molhado). */
    private fun choque(m: Inimigo, g: GolpeDoHeroi, dano: Int) {
        val o = b.inimigos.filter { it.vivo && it !== m && distancia(m.x, m.y, it.x, it.y) <= 30f }
            .minByOrNull { distancia(m.x, m.y, it.x, it.y) } ?: return
        val molhado = if (o.encharcado > 0f) 1.25f else 1f
        b.efeitos += RaioDoChoque(m.x, m.y - 8f - m.altura, o.x, o.y - 8f - o.altura)
        b.ferir(o, max(1, (dano * 0.4f * molhado).roundToInt()), critico = false)
    }

    // ---- Os estados nos monstros ---------------------------------------------------------------

    fun queimar(m: Inimigo, segundos: Float) {
        if (m.encharcado > 0f) return
        if (m.queimaDaArma <= 0f) b.efeitos += Particulas(m.x, m.y - 8f, TipoDeParticula.BRASAS, CorDoRastro.LARANJA)
        m.queimaDaArma = max(m.queimaDaArma, segundos)
        b.campo.fogo.acenderEm(m.x, m.y)
    }

    internal fun esfriar(m: Inimigo, segundos: Float) {
        m.lento = max(m.lento, segundos)
        m.esfriou = 1f / 30f
        b.efeitos += Particulas(m.x, m.y - 12f - m.altura, TipoDeParticula.FLOCO, CorDoRastro.AZUL_GELO)
    }

    internal fun sangrar(m: Inimigo) {
        m.sangramentos = min(3, m.sangramentos + 1)
        m.sangrando = 4f
        b.efeitos += Particulas(m.x, m.y - 10f, TipoDeParticula.GOTA_VERMELHA, CorDoRastro.VERMELHO)
    }

    /** Encharcado: o fogo apaga nele, e o raio pega melhor. */
    internal fun encharcar(m: Inimigo) {
        m.encharcado = Batalha.ENCHARCADO
        m.queimando = 0f
        m.queimaDaArma = 0f
        b.efeitos += Particulas(m.x, m.y - 10f, TipoDeParticula.GOTA_AZUL, CorDoRastro.AZUL)
    }

    internal fun envenenar(m: Inimigo) {
        m.envenenado = 6f
        b.efeitos += Particulas(m.x, m.y - 12f, TipoDeParticula.BOLHA, CorDoRastro.VERDE)
    }

    /** Preso: não anda, mas ainda bate. Na elite e no chefe, vale a metade. */
    fun prender(m: Inimigo, segundos: Float) {
        m.preso = max(m.preso, controle(m, segundos))
    }

    fun cegar(m: Inimigo, segundos: Float) {
        m.cego = max(m.cego, segundos)
    }

    /** Marca: o monstro leva [mais] a mais de dano por [segundos] (fica a maior). */
    fun marcar(m: Inimigo, segundos: Float, mais: Float) {
        m.marcado = max(m.marcado, segundos)
        m.marca = max(m.marca, mais)
    }

    internal fun congelar(m: Inimigo, segundos: Float) {
        val s = controle(m, segundos)
        m.congelado = max(m.congelado, s)
        b.atordoar(m, s, "GELO!")
    }

    private fun atordoarControle(m: Inimigo, segundos: Float) = b.atordoar(m, controle(m, segundos))

    /** O controle vale a metade na elite e no chefe. */
    internal fun controle(m: Inimigo, segundos: Float): Float =
        if (m.especie.papel == Papel.ELITE || m.especie.papel == Papel.CHEFE) segundos / 2f else segundos

    /** Puxa [m] [distancia] px na direção de ([x], [y]), sem passar dele nem sair da zona. */
    internal fun puxar(m: Inimigo, x: Float, y: Float, distancia: Float) {
        if (m.especie.papel == Papel.CHEFE) return
        val dx = x - m.x
        val dy = y - m.y
        val n = sqrt(dx * dx + dy * dy)
        val d = min(distancia, n - m.raio - 6f)
        if (d <= 0f) return
        b.deslizarMonstro(m, dx / n * d, dy / n * d)
    }

    private fun curar(parte: Float) = curarVida(max(1, (h.vidaMax * parte).roundToInt()))

    private fun curarVida(quanto: Int) {
        val cura = min(h.vidaMax - h.vida, quanto)
        if (cura <= 0) return
        h.vida += cura
        h.curou = Batalha.PISCADA_DA_CURA
    }

    /**
     * Anda os estados que as armas deixam no monstro e o dano por tempo deles (o sangramento, o veneno e a
     * queimadura da arma), em tiques de [TIQUE] s. Devolve false se o monstro morreu disso.
     */
    fun estados(m: Inimigo, dt: Float): Boolean {
        m.lento = max(0f, m.lento - dt)
        m.esfriou = max(0f, m.esfriou - dt)
        m.preso = max(0f, m.preso - dt)
        m.cego = max(0f, m.cego - dt)
        m.revirado = max(0f, m.revirado - dt)
        m.congelado = max(0f, m.congelado - dt)
        m.desprotegido = max(0f, m.desprotegido - dt)
        m.medo = max(0f, m.medo - dt)
        m.marcado = max(0f, m.marcado - dt)
        if (m.marcado == 0f) m.marca = 0f
        m.rachado = max(0f, m.rachado - dt)
        if (m.rachado == 0f) m.rachaduras = 0
        m.sangrando = max(0f, m.sangrando - dt)
        if (m.sangrando == 0f) m.sangramentos = 0
        m.envenenado = max(0f, m.envenenado - dt)
        m.queimaDaArma = max(0f, m.queimaDaArma - dt)
        if (m.encharcado > 0f) m.queimaDaArma = 0f
        val g = a.dano * h.forca * Paridade.danoDoHeroi(Paridade.diferenca(m.nivel, h.nivel))
        val porSegundo = g * (
            SANGRAMENTO * m.sangramentos + (if (m.envenenado > 0f) VENENO else 0f) + (if (m.queimaDaArma > 0f) QUEIMADURA else 0f)
            )
        if (porSegundo <= 0f) {
            m.tique = 0f
            m.porTempo = 0f
            return true
        }
        m.tique += dt
        m.porTempo += porSegundo * dt
        if (m.tique < TIQUE) return true
        m.tique = 0f
        val d = m.porTempo.toInt()
        m.porTempo -= d
        if (d <= 0) return true
        val tipo = when {
            m.queimaDaArma > 0f -> TipoDeNumero.FOGO
            m.sangramentos > 0 -> TipoDeNumero.SANGRAMENTO
            else -> TipoDeNumero.VENENO
        }
        if (m.sangramentos > 0) b.efeitos += Particulas(m.x, m.y - 10f, TipoDeParticula.GOTA_VERMELHA, CorDoRastro.VERMELHO)
        if (m.envenenado > 0f) b.efeitos += Particulas(m.x, m.y - 12f, TipoDeParticula.BOLHA, CorDoRastro.VERDE)
        b.ferir(m, d, critico = false, porTempo = tipo)
        return m.vivo
    }

    // ---- O escudo do martelo -------------------------------------------------------------------

    /**
     * O escudo do martelo segura parte do dano de frente enquanto o herói ataca. Devolve o dano que passa.
     * O do sol solta luz em volta; o de escamas devolve uma parte a [quem] bateu.
     */
    fun bloquear(dano: Int, deX: Float, deY: Float, quem: Inimigo?): Int {
        if (a.bloqueio <= 0f || !atacando() || dano <= 0) return dano
        val frente = (deX - h.x) * (if (h.esquerda) -1f else 1f)
        if (frente < -2f) return dano
        val segura = (dano * a.bloqueio).roundToInt()
        if (segura <= 0) return dano
        b.efeitos += Aparo(h.x + if (h.esquerda) -7f else 7f, h.y - 10f)
        if (a.tem(Especial.LUZ_NO_BLOQUEIO)) {
            val luz = golpeBase() * 0.3f
            b.efeitos += AnelDoGolpe(h.x, h.y, 16f, a.cor1)
            for (m in noCirculo(h.x, h.y, 16f)) b.ferir(m, b.danoNoMonstro(m, luz), critico = false)
        }
        if (a.tem(Especial.DEVOLVE) && quem != null && quem.vivo) {
            b.ferir(quem, max(1, (segura * 0.1f).roundToInt()), critico = false)
        }
        return dano - segura
    }

    /** O pavês lunar devolve 20% das bolas de fogo que batem nele de frente. Devolve se devolveu. */
    fun devolver(t: Tiro): Boolean {
        if (!a.tem(Especial.REFLETE) || !atacando()) return false
        val frente = (t.origemX - h.x) * (if (h.esquerda) -1f else 1f)
        if (frente < -2f || b.sorte.nextFloat() >= 0.2f) return false
        val quem = t.dono?.takeIf { it.vivo } ?: return false
        val r = Tiro(TipoDeTiro.MAGIA, t.x, t.y, quem.x, quem.y, t.dano, alvo = quem, velocidade = 160f)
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

    companion object {
        private const val GRAU = (PI / 180.0).toFloat()

        /** O escudo do martelo fica na frente por tanto tempo depois do último golpe. */
        const val ATACANDO = 1f

        /** O frio deixa o monstro andando a esta parte da velocidade. */
        const val LENTIDAO = 0.7f

        /** As adagas passam tantos px para trás do alvo. */
        const val ATRAVESSA = 16f

        /** O arco élfico carrega depois de tantos segundos parado. */
        const val PARADO = 1f
        const val FURIA_MAXIMA = 5

        /** Cada virote da rajada da besta de repetição e cada corvinho, em parte do golpe. */
        const val RAJADA = 0.45f
        const val CORVINHO = 0.55f
        const val CRITICO_DO_DRAGAO = 0.1f

        /** A luz bate 25% a mais em demônios e mortos-vivos; o dreno devolve 5% do dano. */
        const val LUZ = 0.25f
        const val DRENO = 0.05f

        /** Segundos de queimadura da arma e do chão em brasa; segundos que o alvo da revirada fica no ar. */
        const val QUEIMA = 2f
        const val QUEIMA_DO_CHAO = 1f
        const val REVIRADA = 4f / 30f

        /** O dano por tempo, em golpes do herói por segundo: sangramento (por acúmulo), veneno e queimadura. */
        const val SANGRAMENTO = 0.3f
        const val VENENO = 0.25f
        const val QUEIMADURA = 0.3f
        const val TIQUE = 0.5f

        private val ELEMENTOS = listOf(Propriedade.QUEIMAR, Propriedade.FRIO, Propriedade.CHOQUE)
    }
}
