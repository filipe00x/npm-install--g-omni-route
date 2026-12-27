package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bicho
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Figurino
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.Heroi
import io.github.filipe00x.rpg.arte.Monstros
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Campo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.historia.Fala
import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.jogo.Direcao
import io.github.filipe00x.rpg.mundo.Lume
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Uma grandeza que vai devagar até onde a marcação manda: o feixe que se abre, o fogo que apaga. */
class Regua(valor: Float = 0f) {
    var valor = valor
        private set
    private var alvo = valor
    private var porSegundo = 1f

    /** Vai até [para] em [segundos]. */
    fun ir(para: Float, segundos: Float) {
        alvo = para
        porSegundo = abs(para - valor) / maxOf(segundos, 0.01f)
    }

    fun por(v: Float) {
        valor = v
        alvo = v
    }

    internal fun andar(dt: Float) {
        valor = if (valor < alvo) minOf(alvo, valor + porSegundo * dt) else maxOf(alvo, valor - porSegundo * dt)
    }
}

/** O desenho de alguém em cena, com os pés em (x, y): para onde olha, o quadro do andar e uma tinta por cima (ou null). */
typealias Desenho = (p: Pincel, x: Int, y: Int, direcao: Direcao, quadro: Int, tinta: Int?) -> Unit

/**
 * Alguém em cena: onde estão os pés, em pixels do mapa, e o que está fazendo. [alto] vai dos pés ao alto da cabeça. Quem
 * é [solene] não dá pulinhos para falar, e os quadros do desenho dele são o tempo: a capa e o fogo nunca param.
 */
class EmCena internal constructor(
    val quem: Personagem?, private val desenho: Desenho, x: Float, y: Float, val alto: Int, val voa: Boolean = false, val solene: Boolean = false,
) {
    var x = x
        internal set
    var y = y
        internal set

    /** O lugar marcado: para onde vai quem entra em cena, e onde fica quem andou até outro canto. */
    var lugarX = x
        private set
    var lugarY = y
        private set
    var direcao = Direcao.BAIXO
        internal set

    /** Se está em cena; quem ainda vai entrar, ou já saiu, não aparece. */
    var visivel = true
        internal set

    /** Pixels acima do chão: quem voa, e o herói erguido pela luz. */
    private val reguaDaAltura = Regua()
    val altura: Float get() = reguaDaAltura.valor

    /** De 0 (inteiro) a 1 (desfeito em cinza). */
    private val reguaDaCinza = Regua()
    val desfeito: Float get() = reguaDaCinza.valor

    internal fun alto(pixels: Float, segundos: Float = 0f) = if (segundos <= 0f) reguaDaAltura.por(pixels) else reguaDaAltura.ir(pixels, segundos)

    internal fun desfazer(segundos: Float) = reguaDaCinza.ir(1f, segundos)

    /** Sentado ou caído: o desenho fica mais baixo, sem andar. */
    var caido = false
        internal set

    /** Uma lembrança: o vulto de luz de quem já passou por aqui, que aparece e some devagar. */
    var lembranca = false
        private set
    private val reguaDoVulto = Regua()

    /** Aparece como lembrança (ou some, com [forca] 0) em [segundos]. */
    internal fun lembrar(forca: Float, segundos: Float) {
        lembranca = true
        reguaDoVulto.ir(forca, segundos)
    }

    internal var balao: Balao? = null
    internal var tempoDoBalao = 0f

    private var alvoX = x
    private var alvoY = y
    private var velocidade = 0f
    private var tempoAndando = 0f
    private var someNoFim = false
    private var pulos = 0
    private var tempoDoPulo = 0f
    private var alturaDoPulo = 4f

    val andando: Boolean get() = velocidade > 0f

    internal fun irPara(nx: Float, ny: Float, tilesPorSegundo: Float, some: Boolean = false) {
        lugarX = nx
        lugarY = ny
        alvoX = nx
        alvoY = ny
        velocidade = tilesPorSegundo * TILE
        someNoFim = some
        tempoAndando = 0f
    }

    internal fun por(nx: Float, ny: Float) {
        x = nx
        y = ny
        velocidade = 0f
    }

    internal fun pular(vezes: Int, alto: Float = 4f) {
        pulos = vezes
        tempoDoPulo = 0f
        alturaDoPulo = alto
    }

    // O voo de quem levou uma pancada: de onde saiu, quanto dura, a que altura chega e quantas voltas dá.
    private var voo = 0f
    private var duracaoDoVoo = 0f
    private var saiuDeX = 0f
    private var saiuDeY = 0f
    private var altoDoVoo = 0f
    private var voltasDoVoo = 0f

    /** Se está girando no ar, depois de uma pancada. */
    val arremessado: Boolean get() = duracaoDoVoo > 0f

    internal fun arremessar(nx: Float, ny: Float, segundos: Float, alto: Float, voltas: Float) {
        irPara(nx, ny, 0f)
        saiuDeX = x
        saiuDeY = y
        voo = 0f
        duracaoDoVoo = segundos
        altoDoVoo = alto
        voltasDoVoo = voltas * if (nx >= x) 1f else -1f
        pulos = 0
    }

    internal fun olharPara(ox: Float, oy: Float) {
        val dx = ox - x
        val dy = oy - y
        if (abs(dx) < 2f && abs(dy) < 2f) return
        direcao = when {
            abs(dx) >= abs(dy) * 0.55f -> if (dx > 0) Direcao.DIREITA else Direcao.ESQUERDA
            else -> if (dy > 0) Direcao.BAIXO else Direcao.CIMA
        }
    }

    internal fun atualizar(dt: Float) {
        tempoDoBalao += dt
        reguaDaAltura.andar(dt)
        reguaDaCinza.andar(dt)
        reguaDoVulto.andar(dt)
        if (pulos > 0) {
            tempoDoPulo += dt
            if (tempoDoPulo >= pulos * TEMPO_DO_PULO) pulos = 0
        }
        if (arremessado) {
            voo += dt
            val k = (voo / duracaoDoVoo).coerceAtMost(1f)
            x = saiuDeX + (alvoX - saiuDeX) * k
            y = saiuDeY + (alvoY - saiuDeY) * k
            if (k >= 1f) {
                duracaoDoVoo = 0f
                caido = true
            }
            return
        }
        if (velocidade <= 0f) return
        tempoAndando += dt
        val dx = alvoX - x
        val dy = alvoY - y
        val d = sqrt(dx * dx + dy * dy)
        val passo = velocidade * dt
        if (d <= passo) {
            x = alvoX
            y = alvoY
            velocidade = 0f
            if (someNoFim) visivel = false
            return
        }
        x += dx / d * passo
        y += dy / d * passo
        direcao = if (abs(dx) >= abs(dy) * 0.55f) (if (dx > 0) Direcao.DIREITA else Direcao.ESQUERDA) else if (dy > 0) Direcao.BAIXO else Direcao.CIMA
    }

    /** O quanto os pés estão fora do chão agora, com o pulo. */
    internal fun noAr(): Float = altura + when {
        arremessado -> (voo / duracaoDoVoo).let { 4f * altoDoVoo * it * (1f - it) }
        pulos > 0 -> sin((tempoDoPulo % TEMPO_DO_PULO) / TEMPO_DO_PULO * PI.toFloat()) * alturaDoPulo
        else -> 0f
    }

    /** O quadro do desenho no segundo [t]. */
    private fun quadroEm(t: Float): Int = when {
        solene -> (t * QUADROS_POR_SEGUNDO).toInt()
        // Quem voa bate as asas o tempo todo; ferido, não.
        voa -> if (caido) CAIDO else (t * BATIDAS_POR_SEGUNDO).toInt()
        velocidade > 0f -> (tempoAndando * velocidade / TILE * 2.2f).toInt()
        caido -> 0
        else -> Andar.parado(t, quem?.ordinal ?: 3)
    }

    /** Se está de pé (ou andando) no chão, inteiro: só assim faz a sombra do corpo e pisa na grama. */
    internal val noChao: Boolean get() = !voa && !arremessado && !lembranca && desfeito <= 0f

    // A figura do quadro de agora, para a sombra: só é desenhada de novo quando ele muda.
    private var figuraDeAgora: Figura? = null
    private var quadroDaFigura = 0
    private var direcaoDaFigura = Direcao.BAIXO

    /** O desenho dele no segundo [t], sem tinta, recortado numa folha: é dele que sai a silhueta da sombra. */
    internal fun figura(t: Float): Figura {
        val quadro = quadroEm(t)
        val f = figuraDeAgora
        if (f != null && quadro == quadroDaFigura && direcao == direcaoDaFigura) return f
        quadroDaFigura = quadro
        direcaoDaFigura = direcao
        val folha = Imagem(FOLHA, FOLHA)
        desenho(Pincel(folha), FOLHA / 2, FOLHA - 8, direcao, quadro, null)
        return Figura(Sprite.de(folha), FOLHA / 2, FOLHA - 8).also { figuraDeAgora = it }
    }

    internal fun desenhar(p: Pincel, t: Float, tremor: Int = 0, tinta: Int? = null) {
        val quadro = quadroEm(t)
        val flutua = if (voa && !caido) sin(t * 5f + lugarX) * 1.6f else 0f
        // Quem caiu ofega: o corpo sobe e desce um pixel.
        val ofega = if (caido && !voa && sin(t * 4.5f) > 0.3f) 1 else 0
        val px = x.roundToInt() + tremor
        val py = (y - noAr() - flutua).roundToInt() - ofega + if (caido && !voa) 1 else 0
        when {
            arremessado -> p.girando(px, py, alto, voltasDoVoo * Cinema.VOLTA * voo / duracaoDoVoo) { q, qx, qy -> desenho(q, qx, qy, direcao, quadro, tinta) }
            caido && !voa && desfeito <= 0f && !lembranca -> p.ajoelhado(px, py) { q, qx, qy -> desenho(q, qx, qy, direcao, quadro, tinta) }
            desfeito > 0f -> p.desfazendo(desfeito, px, py, alto) { q, qx, qy -> desenho(q, qx, qy, direcao, quadro, null) }
            lembranca -> p.vulto(px, py, alto, t, reguaDoVulto.valor) { q, qx, qy -> desenho(q, qx, qy, direcao, quadro, null) }
            else -> desenho(p, px, py, direcao, quadro, tinta)
        }
    }

    internal companion object {
        const val TEMPO_DO_PULO = 0.2f

        /** Os quadros por segundo de quem é solene, e as batidas de asa de quem voa. */
        const val QUADROS_POR_SEGUNDO = 12f
        const val BATIDAS_POR_SEGUNDO = 5f

        /** O quadro de um bicho ferido, sem forças. */
        const val CAIDO = -2
    }
}

/** O desenho de alguém numa folha à parte, com os pés em ([FOLHA] / 2, [FOLHA] − 8), para mexer nas cores dele. */
private inline fun naFolha(bloco: (Pincel, Int, Int) -> Unit): Imagem = Imagem(FOLHA, FOLHA).also { bloco(Pincel(it), FOLHA / 2, FOLHA - 8) }

private const val FOLHA = 72

/** Quantos pixels o corpo desce quando alguém põe o joelho no chão. */
private const val JOELHO = 5

/** Alguém de joelhos: as pernas somem debaixo do corpo, que desce. */
private inline fun Pincel.ajoelhado(x: Int, y: Int, bloco: (Pincel, Int, Int) -> Unit) {
    val corpo = naFolha(bloco)
    val pes = FOLHA - 8
    val ultima = pes - JOELHO
    for (sy in 0..ultima) for (sx in 0 until FOLHA) {
        val c = corpo[sx, sy]
        if (c ushr 24 != 0) ponto(x - FOLHA / 2 + sx, y - pes + sy + JOELHO, if (sy == ultima) Paleta.CONTORNO else c)
    }
}

/** Alguém que roda no ar em volta da própria cintura. */
private inline fun Pincel.girando(x: Int, y: Int, alto: Int, angulo: Float, bloco: (Pincel, Int, Int) -> Unit) {
    val corpo = Imagem(FOLHA, FOLHA).also { bloco(Pincel(it), FOLHA / 2, (FOLHA + alto) / 2) }
    Cinema.girado(this, Sprite.de(corpo), x.toFloat(), y - alto / 2f, angulo, 1f)
}

/** Alguém que vira cinza de cima para baixo: primeiro perde a cor, depois se esfarela, e as cinzas sobem da beira. */
private inline fun Pincel.desfazendo(k: Float, x: Int, y: Int, alto: Int, bloco: (Pincel, Int, Int) -> Unit) {
    val corpo = naFolha(bloco)
    val pes = FOLHA - 8
    val corte = pes - alto + ((alto + 6) * Cinema.fase(k, 0.2f, 1f)).toInt()
    val semCor = Cinema.fase(k, 0f, 0.3f)
    for (sy in maxOf(0, corte - 5) until FOLHA) for (sx in 0 until FOLHA) {
        val c = corpo[sx, sy]
        if (c ushr 24 == 0) continue
        // Na beira do corte, o corpo já está cheio de furos.
        if (sy < corte + 5 && Cinema.sorte(sx * 7 + sy * 3, 9) > (sy - corte + 5) / 10f) continue
        val luz = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 10
        val cinza = Cor.rgb(((50 + luz * 5 / 9) shl 16) or ((46 + luz * 5 / 9) shl 8) or (50 + luz * 5 / 9))
        val brasa = if (sy < corte + 6 && semCor >= 1f && (sx + sy) % 3 == 0) Cor.rgb(0xF08838) else 0
        ponto(x - FOLHA / 2 + sx, y - pes + sy, if (brasa != 0) brasa else Cor.misturar(c, cinza, semCor))
    }
    if (semCor < 1f) return
    for (i in 0 until 34) {
        val f = (k * 3.4f + Cinema.sorte(i, 5)) % 1f
        val px = x + ((Cinema.sorte(i, 6) - 0.5f) * 26f + f * 34f * Cinema.sorte(i, 7)).roundToInt()
        val py = y - pes + corte + (Cinema.sorte(i, 8) * 6f - f * 34f).roundToInt()
        val a = (235 * (1f - f) * (1f - Cinema.fase(k, 0.9f, 1f))).toInt()
        ponto(px, py, Cor.comAlfa(if (i % 4 == 0) Cor.rgb(0xF08838) else if (i % 2 == 0) Cor.rgb(0xB0A8A8) else Cor.rgb(0x6C6468), a))
    }
}

/** O vulto de uma lembrança: só luz, em quatro tons frios, com um halo em volta, as pernas que somem no chão e as linhas que tremem. */
private inline fun Pincel.vulto(x: Int, y: Int, alto: Int, t: Float, forca: Float, bloco: (Pincel, Int, Int) -> Unit) {
    val corpo = naFolha(bloco)
    val pes = FOLHA - 8
    for (sy in 0 until FOLHA) {
        val some = (1f - Cinema.fase((sy - pes + alto).toFloat(), alto * 0.55f, alto + 3f)) * forca
        if (some <= 0.02f) continue
        val treme = (sin(t * 3f + sy * 0.4f) * 0.7f).roundToInt()
        for (sx in 0 until FOLHA) {
            val c = corpo[sx, sy]
            val px = x - FOLHA / 2 + sx + treme
            val py = y - pes + sy
            if (c ushr 24 == 0) {
                val vizinho = (sx > 0 && corpo[sx - 1, sy] ushr 24 != 0) || (sx < FOLHA - 1 && corpo[sx + 1, sy] ushr 24 != 0) ||
                    (sy > 0 && corpo[sx, sy - 1] ushr 24 != 0) || (sy < FOLHA - 1 && corpo[sx, sy + 1] ushr 24 != 0)
                if (vizinho) ponto(px, py, Cor.comAlfa(VULTO[2], (120 * some).toInt()))
                continue
            }
            val luz = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 10
            ponto(px, py, Cor.comAlfa(VULTO[if (luz < 48) 0 else if (luz < 100) 1 else if (luz < 160) 2 else 3], (238 * some).toInt()))
        }
    }
}

private val VULTO = intArrayOf(Cor.rgb(0x10384C), Cor.rgb(0x2C7C94), Cor.rgb(0x78D0D8), Cor.rgb(0xEAFFFC))

/**
 * O palco de uma conversa da história: quem está em cena, em volta do herói, no próprio mapa. Quem fala pula e olha
 * para o herói; os outros olham para quem fala. A [marcacao] diz onde cada um fica, quem entra andando, quem vai
 * embora e o que acontece em cada fala. Sem marcação, cada um acha um lugar livre perto do herói.
 */
class Palco(
    val mapa: MapaRegiao,
    val coluna: Int,
    val linha: Int,
    desenhoDoHeroi: Desenho,
    private val marcacao: Marcacao,
    falas: List<Fala>,
    private val de: Int,
    private val ate: Int,
    private val figurinoDe: (Personagem) -> Desenho?,
) {
    /** Os pés do herói no começo da cena: as marcações contam os tiles a partir daqui. */
    val origemX = coluna * TILE + TILE / 2f
    val origemY = (linha + 1) * TILE - 2f

    val heroi = EmCena(Personagem.HEROI, desenhoDoHeroi, origemX, origemY, ALTURA_DE_GENTE)

    private val gente = LinkedHashMap<Personagem, EmCena>()
    private val extras = mutableListOf<EmCena>()

    /** Quem está no palco agora, fora o herói. */
    val emCena: List<EmCena> get() = gente.values.filter { it.visivel } + extras.filter { it.visivel }

    private val campo by lazy { Campo.de(mapa) }
    private val chao = NoChaoDoMapa(mapa)
    private val passos = PassosNoChao(mapa)

    /** Segundos desde que o palco se abriu. */
    var t = 0f
        private set

    /** Quem fala agora; null no narrador e em quem não está em cena. */
    var falando: EmCena? = null
        private set
    private var ultimoAFalar: EmCena? = null
    private var escrevendo = false

    // A câmera, em pixels a partir do herói.
    private var focoX = 0f
    private var focoY = 0f
    private var alvoDoFocoX = 0f
    private var alvoDoFocoY = 0f
    private var pressaDoFoco = 3f

    private var inicioDoTranco = -9f
    private var forcaDoTranco = 0f
    private var duracaoDoTranco = 0.4f

    /** A luz da Deusa sobre o herói: de 0 (nada) a 1 (aberta). Só na luz do feixe. */
    val feixe = Regua()

    /** O tempo parado: em 1, o fogo, a fumaça e quem voa param no ar, e a cor vai embora. */
    val parado = Regua()

    /** O feixe contrariado: fino e vermelho. */
    val zanga = Regua()

    /** O tamanho do incêndio, de 0 (apagado) a 1. */
    val fogo = Regua(1f)

    /** O branco que toma a tela e vai embora. */
    val clarao = Regua()

    /** O quanto a noite já caiu sobre o entardecer, de 0 a 1. */
    val noite = Regua()

    /** Uma lembrança: o mundo de agora fica frio e escuro, e os vultos de luz aparecem por cima. */
    val memoria = Regua()

    /** As luzes que a marcação acendeu: uma fogueira, os lampiões da festa. */
    val luzes = mutableListOf<Lume>()

    /** O tempo do fogo e de quem voa, que para com o [parado]. */
    var tempoDoFogo = 0f
        private set

    private class NaAgenda(val quando: Float, val acao: Palco.() -> Unit)
    private val agenda = mutableListOf<NaAgenda>()

    /** Os objetos do mapa que mudam de desenho durante a cena: o rosto do carvalho que fala. */
    internal val trocas = HashMap<Sprite, () -> Sprite>()

    /** De quem é a fala de agora, mesmo que não esteja em cena. */
    var dono: Personagem? = null
        private set

    /** Se [quem] está falando agora, com as letras ainda saindo. */
    fun falaAgora(quem: Personagem) = escrevendo && dono == quem

    /** O instante de cada acontecimento que a marcação anotou, para um efeito que muda no meio da cena. */
    private val instantes = HashMap<String, Float>()

    /** Anota que [nome] acontece agora. */
    internal fun anota(nome: String) {
        instantes[nome] = t
    }

    /** Segundos desde que [nome] aconteceu, ou −1 se ainda não aconteceu. */
    internal fun desde(nome: String): Float = instantes[nome]?.let { t - it } ?: -1f

    /** Os efeitos em volta dos atores: no chão, atrás e na frente deles, ou por cima da luz. */
    internal val efeitos = mutableListOf<EfeitoNoPalco>()

    init {
        val primeiras = LinkedHashMap<Personagem, Int>()
        for (i in de..ate) falas[i].quem.let { if (it != Personagem.HEROI && it !in primeiras) primeiras[it] = i }
        for (quem in marcacao.lugares.keys) if (quem !in primeiras) primeiras[quem] = de
        val ocupados = mutableListOf(0f to 0f)
        ocupados += marcacao.lugares.values
        for ((quem, primeira) in primeiras) {
            val desenho = figurinoDe(quem) ?: continue
            val marcado = marcacao.lugares[quem]
            val (dc, dl) = marcado ?: LUGARES.firstOrNull { livre(it, ocupados) }?.also { ocupados += it } ?: continue
            val alto = when {
                quem in QUEM_VOA -> ALTURA_DE_DEMONIO
                quem == Personagem.DIABOLUS -> ReiDemonio.ALTURA
                else -> ALTURA_DE_GENTE
            }
            val quemEmCena = EmCena(
                quem, desenho, origemX + dc * TILE, origemY + dl * TILE, alto, voa = quem in QUEM_VOA, solene = quem == Personagem.DIABOLUS,
            )
            if (quem in QUEM_VOA) quemEmCena.alto(4f)
            gente[quem] = quemEmCena
            quemEmCena.olharPara(heroi.x, heroi.y)
            // Sem marcação, quem só fala no meio da conversa chega andando.
            if (marcado == null && primeira - de >= ENTRA_DEPOIS) quemEmCena.visivel = false
        }
    }

    private var comecou = false

    /** Abre a cena: o que a marcação manda antes da primeira fala. */
    fun comecar() {
        if (comecou) return
        comecou = true
        marcacao.comeco?.invoke(this)
    }

    private fun livre(l: Pair<Float, Float>, ocupados: List<Pair<Float, Float>>): Boolean {
        if (ocupados.any { abs(it.first - l.first) < 1.2f && abs(it.second - l.second) < 0.8f }) return false
        val x = origemX + l.first * TILE
        val y = origemY + l.second * TILE
        return campo.podePisar(x, y) && campo.podePisar(x - 5f, y) && campo.podePisar(x + 5f, y)
    }

    /** Se os pés em ([x], [y]) pisam em chão livre. */
    internal fun podePisar(x: Float, y: Float) = campo.podePisar(x, y)

    // ---- O que a marcação pode pedir ------------------------------------------------------------------------

    fun ator(quem: Personagem): EmCena? = if (quem == Personagem.HEROI) heroi else gente[quem]

    /** Faz [acao] daqui a [segundos]. */
    fun depois(segundos: Float, acao: Palco.() -> Unit) {
        agenda += NaAgenda(t + segundos, acao)
    }

    /** [quem] entra vindo de ([dc], [dl]) (em tiles, a partir do herói) e anda até o lugar dele. */
    fun entra(quem: Personagem, dc: Float, dl: Float, tilesPorSegundo: Float = 5f) {
        val a = ator(quem) ?: return
        a.por(origemX + dc * TILE, origemY + dl * TILE)
        a.visivel = true
        a.irPara(a.lugarX, a.lugarY, tilesPorSegundo)
    }

    /** O lugar de [quem] passa a ser ([dc], [dl]), sem sair do canto: vale para a próxima entrada. */
    fun muda(quem: Personagem, dc: Float, dl: Float) {
        val a = ator(quem) ?: return
        val x = a.x
        val y = a.y
        a.irPara(origemX + dc * TILE, origemY + dl * TILE, 1f)
        a.por(x, y)
    }

    /** [quem] ainda não está em cena: vai entrar depois. */
    fun espera(quem: Personagem) {
        ator(quem)?.visivel = false
    }

    /** [quem] anda até ([dc], [dl]); com [some], sai de cena ao chegar. */
    fun vai(quem: Personagem, dc: Float, dl: Float, tilesPorSegundo: Float = 4f, some: Boolean = false) {
        ator(quem)?.irPara(origemX + dc * TILE, origemY + dl * TILE, tilesPorSegundo, some)
    }

    /** Uma pancada joga [quem] até ([dc], [dl]): o corpo roda no ar, a [alto] pixels do chão, e cai de joelhos. */
    fun arremessa(quem: Personagem, dc: Float, dl: Float, segundos: Float = 0.7f, alto: Float = 28f, voltas: Float = 1f) {
        val a = ator(quem) ?: return
        a.arremessar(origemX + dc * TILE, origemY + dl * TILE, segundos, alto, voltas)
        depois(segundos) {
            tranco(4f, 0.35f)
            val x = a.x.roundToInt()
            val y = a.y.roundToInt()
            efeito(CamadaDoPalco.LUZ, 0.7f) { p, t -> poeiraDoBaque(p, x, y, t) }
        }
    }

    fun pula(quem: Personagem, vezes: Int = 2, alto: Float = 5f) {
        ator(quem)?.pular(vezes, alto)
    }

    fun balao(quem: Personagem, b: Balao) {
        val a = ator(quem) ?: return
        a.balao = b
        a.tempoDoBalao = 0f
    }

    fun olha(quem: Personagem, direcao: Direcao) {
        ator(quem)?.direcao = direcao
    }

    /** O aparelho treme na mão. */
    var aoVibrar: (Int) -> Unit = {}

    fun vibra(milissegundos: Int) = aoVibrar(milissegundos)

    /**
     * Nesta fala o retrato de quem fala não aparece: ou só se ouve a voz, ou o que acontece no palco é maior que ele. Com
     * [soNoRelogio], ele some só onde fica em cima da cena; no celular o retrato mora no painel.
     */
    fun semRetrato(soNoRelogio: Boolean = false) {
        if (soNoRelogio) cobreAcena = true else retratoSome = true
    }

    private var retratoSome = false
    private var cobreAcena = false

    /** Se o retrato de quem fala aparece na fala de agora, neste aparelho. */
    fun mostraRetrato(ap: Aparelho): Boolean = !retratoSome && !(cobreAcena && ap.redondo)

    /** A tela treme. */
    fun tranco(forca: Float, segundos: Float = 0.4f) {
        inicioDoTranco = t
        forcaDoTranco = forca
        duracaoDoTranco = segundos
    }

    /** A câmera vai para ([dc], [dl]), em tiles a partir do herói; [pressa] maior chega mais rápido. */
    fun foco(dc: Float, dl: Float, pressa: Float = 3f) {
        alvoDoFocoX = dc * TILE
        alvoDoFocoY = dl * TILE
        pressaDoFoco = pressa
    }

    /** A câmera já começa em ([dc], [dl]). */
    fun corta(dc: Float, dl: Float) {
        foco(dc, dl)
        focoX = alvoDoFocoX
        focoY = alvoDoFocoY
    }

    /** Uma figura sem nome que passa pela cena (a galinha, um javali, um diabrete) de um ponto a outro. */
    fun passa(desenho: Desenho, dc0: Float, dl0: Float, dc1: Float, dl1: Float, tilesPorSegundo: Float, voa: Boolean = false, some: Boolean = true): EmCena {
        val e = EmCena(null, desenho, origemX + dc0 * TILE, origemY + dl0 * TILE, ALTURA_DE_GENTE, voa)
        if (voa) e.alto(10f)
        extras += e
        if (dc0 != dc1 || dl0 != dl1) e.irPara(origemX + dc1 * TILE, origemY + dl1 * TILE, tilesPorSegundo, some)
        return e
    }

    /** Uma figura sem nome parada em ([dc], [dl]): alguém da vila ao fundo, um diabrete no ar. */
    fun figurante(desenho: Desenho, dc: Float, dl: Float, voa: Boolean = false): EmCena =
        passa(desenho, dc, dl, dc, dl, 0f, voa)

    /** A lembrança de alguém que já passou por aqui: um vulto de luz em ([dc], [dl]), que aparece em [segundos]. */
    fun lembranca(desenho: Desenho, dc: Float, dl: Float, segundos: Float = 0.8f): EmCena =
        figurante(desenho, dc, dl).also { it.lembrar(0.9f, segundos) }

    /** Todo mundo em cena pula junto. */
    fun todosPulam(vezes: Int = 3, alto: Float = 6f) {
        for (e in gente.values + extras) if (e.visivel && !e.andando && !e.caido) e.pular(vezes, alto)
    }

    /** [quem] cai sentado (ou se levanta). */
    fun cai(quem: Personagem, caido: Boolean = true) {
        ator(quem)?.caido = caido
    }

    /** [quem] se desfaz em cinza, de cima para baixo. */
    fun desfaz(quem: Personagem, segundos: Float) {
        ator(quem)?.desfazer(segundos)
    }

    /** [quem] sobe (ou desce) até [pixels] acima do chão. */
    fun ergue(quem: Personagem, pixels: Float, segundos: Float) {
        ator(quem)?.alto(pixels, segundos)
    }

    /** Um efeito no mapa, que recebe os segundos desde que começou. [dl] é a linha dele na fila de quem está na frente. */
    internal fun efeito(camada: CamadaDoPalco, duracao: Float, dl: Float = 0f, desenho: (Pincel, Float) -> Unit) {
        efeitos += EfeitoNoPalco(camada, t, duracao, (origemY + dl * TILE).roundToInt(), desenho)
    }

    /** O ponto do mapa a ([dc], [dl]) tiles do herói, em pixels. */
    fun ponto(dc: Float, dl: Float): Pair<Int, Int> = (origemX + dc * TILE).roundToInt() to (origemY + dl * TILE).roundToInt()

    // ---- O andamento ----------------------------------------------------------------------------------------

    /** Começa a fala [indice]: quem fala entra em cena, pula e olha para o herói; os outros olham para quem fala. */
    fun fala(indice: Int, fala: Fala, grito: Boolean) {
        val a = ator(fala.quem)
        falando = a
        dono = fala.quem
        retratoSome = false
        cobreAcena = false
        if (a != null) {
            if (!a.visivel) {
                // Chega andando pelo lado em que vai ficar.
                val lado = if (a.x >= origemX) 1f else -1f
                entra(fala.quem, (a.x - origemX) / TILE + lado * 5f, (a.y - origemY) / TILE, if (grito) 7f else 5f)
            } else if ((a !== ultimoAFalar || grito) && !a.solene) {
                a.pular(if (grito) 3 else 1, if (grito) 6f else 3f)
            }
            val olhaPara = if (a === heroi) ultimoAFalar ?: gente.values.firstOrNull { it.visivel } else heroi
            if (olhaPara != null && !a.andando) a.olharPara(olhaPara.x, olhaPara.y)
            for (e in listOf(heroi) + gente.values) if (e !== a && e.visivel && !e.andando && !e.caido) e.olharPara(a.x, a.y)
            ultimoAFalar = a
            when {
                grito -> balao(fala.quem, Balao.SUSTO)
                fala.texto.startsWith("...") -> balao(fala.quem, Balao.PENSA)
            }
        }
        if (grito) tranco(3f, 0.35f)
        marcacao.falas[indice]?.invoke(this)
    }

    fun atualizar(dt: Float, escrevendo: Boolean) {
        comecar()
        t += dt
        this.escrevendo = escrevendo
        if (agenda.isNotEmpty()) {
            val agora = agenda.filter { it.quando <= t }
            agenda.removeAll(agora)
            for (a in agora) a.acao(this)
        }
        heroi.atualizar(dt)
        for (a in gente.values) a.atualizar(dt)
        for (a in extras) a.atualizar(dt)
        for (e in listOf(heroi) + gente.values + extras) if (e.visivel && e.noChao && e.noAr() < 1f) passos.andou(e, e.x, e.y, e.direcao, t)
        extras.removeAll { !it.visivel }
        efeitos.removeAll { t - it.inicio >= it.duracao }
        val k = (pressaDoFoco * dt).coerceAtMost(1f)
        focoX += (alvoDoFocoX - focoX) * k
        focoY += (alvoDoFocoY - focoY) * k
        tempoDoFogo += dt * (1f - parado.valor)
        for (r in arrayOf(feixe, parado, zanga, fogo, clarao, noite, memoria)) r.andar(dt)
    }

    /** O ponto do mapa para onde a câmera olha: os pés do herói mais o passeio da câmera e o tranco. */
    fun focoDaCamera(): Pair<Int, Int> {
        val (tx, ty) = Cinema.tranco(t, inicioDoTranco, duracaoDoTranco, forcaDoTranco)
        return (origemX + focoX).roundToInt() + tx to (origemY + focoY).roundToInt() + ty
    }

    // ---- O desenho ------------------------------------------------------------------------------------------

    /** O herói sozinho, por cima da luz: quem o facho ilumina. */
    internal fun desenharHeroi(p: Pincel) {
        if (heroi.visivel) heroi.desenhar(p, tempoDoFogo)
    }

    /** As sombras de quem está em cena, na luz de [ceu], e o que o chão responde aos passos. [jaEscuro]: veja [NoChaoDoMapa]. */
    internal fun sombras(p: Pincel, ceu: LuzDoCeu, jaEscuro: (Int, Int) -> Float) {
        chao.ceu = ceu
        passos.noChao(p, t)
        for (e in listOf(heroi) + gente.values + extras) {
            if (!e.visivel || e.desfeito >= 1f || e.lembranca || passos.noMato(e.x, e.y) || passos.naAgua(e.x, e.y)) continue
            val x = e.x.roundToInt()
            val y = e.y.roundToInt()
            val alto = e.noAr().roundToInt()
            if (e.noChao) chao.sombra(p, e.figura(tempoDoFogo), x, y, esquerda = false, alto, if (e.caido) 9f else null, jaEscuro = jaEscuro)
            else chao.contato(p, x + 0.5f, y + 0.4f, maxOf(3.5f, 8f - alto / 6f), 0.36f * (1f - e.desfeito))
        }
        for (f in efeitos) if (f.camada == CamadaDoPalco.CHAO) f.desenho(p, t - f.inicio)
    }

    /** As folhinhas e as gotas que saltam dos pés de quem anda. */
    internal fun passosPorCima(p: Pincel) = passos.porCima(p, t)

    /** O que o chão põe na frente dos pés de [e]: os fios de grama, o trigo ou a água rasa. */
    private fun pes(p: Pincel, e: EmCena) {
        // De joelhos, o corpo já está baixo: nada passa na frente dele.
        if (!e.noChao || e.caido || e.noAr() > 1f) return
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        when {
            // Numa cena, o trigo só cobre as botas: quem fala tem de aparecer.
            passos.noMato(e.x, e.y) -> passos.matoNaFrente(p, x, y, t, alto = 3)
            passos.naAgua(e.x, e.y) -> passos.aguaNaFrente(p, x, y, t)
            else -> chao.grama(p, x, y, if (e.solene) 13 else 7)
        }
    }

    internal fun atores(p: Pincel, comHeroi: Boolean = true): List<Ator> = buildList {
        val todos = (if (comHeroi) listOf(heroi) else emptyList()) + gente.values + extras
        for (e in todos) if (e.visivel && e.desfeito < 1f && !e.lembranca) {
            // Quem fala balança de leve enquanto o texto se escreve.
            add(Ator(e.y.roundToInt() + 3) {
                val fala = e === falando && escrevendo && !e.andando && (t * 7f).toInt() % 2 == 0
                if (fala) p.deslocado(0, -1) { e.desenhar(p, tempoDoFogo) } else e.desenhar(p, tempoDoFogo)
                pes(p, e)
            })
        }
        for (f in efeitos) if (f.camada == CamadaDoPalco.MEIO) add(Ator(f.base) { f.desenho(p, t - f.inicio) })
    }

    /** Os vultos das lembranças, por cima da luz da cena: a luz deles é deles. */
    internal fun lembrancas(p: Pincel) {
        for (e in gente.values + extras) if (e.visivel && e.lembranca) e.desenhar(p, t)
    }

    /** Os balões e a seta de quem fala, por cima da luz da cena. */
    internal fun baloes(p: Pincel) {
        for (e in listOf(heroi) + gente.values) {
            val b = e.balao ?: continue
            if (!e.visivel) continue
            if (!b.desenhar(p, e.x.roundToInt(), (e.y - e.noAr()).roundToInt() - e.alto - 1, e.tempoDoBalao)) e.balao = null
        }
        val a = falando ?: return
        if (a.balao != null || !a.visivel || a === heroi || a.desfeito > 0f) return
        setaDeQuemFala(p, a.x.roundToInt(), (a.y - a.noAr()).roundToInt() - a.alto - 3, t)
    }

    internal companion object {
        /** A altura de um adulto no mapa, dos pés ao alto da cabeça. */
        const val ALTURA_DE_GENTE = 23

        /** A do Fagulho, com os chifres. */
        const val ALTURA_DE_DEMONIO = 33

        /** A setinha dourada que balança em cima de quem fala, com a ponta logo abaixo de [y]. */
        fun setaDeQuemFala(p: Pincel, x: Int, y: Int, t: Float) {
            val topo = y - if ((t * 3f).toInt() % 2 == 0) 0 else 1
            for (k in 0..2) p.linhaH(x - 2 + k, topo + k - 1, 5 - 2 * k, Paleta.DESTAQUE)
            p.linhaH(x - 3, topo - 2, 7, Paleta.PRETO)
            for (k in 0..2) {
                p.ponto(x - 3 + k, topo + k - 1, Paleta.PRETO)
                p.ponto(x + 3 - k, topo + k - 1, Paleta.PRETO)
            }
            p.ponto(x, topo + 2, Paleta.PRETO)
        }

        /** As falas de uma cena de desvio (a recusa da bênção) contam a partir daqui na marcação. */
        const val DESVIO = 100

        /** A partir desta fala, contando do começo, quem ainda não apareceu chega andando. */
        private const val ENTRA_DEPOIS = 4

        private val QUEM_VOA = setOf(Personagem.FAGULHO)

        /** Os lugares em volta do herói, em tiles, do melhor para o pior: dos lados dele, onde a caixa não cobre. */
        private val LUGARES = listOf(
            2f to 0f, -2f to 0f, 3.2f to -1f, -3.2f to -1f, 2f to -1f, -2f to -1f, 3.4f to 0f, -3.4f to 0f, 1f to -2f, -1f to -2f, 2.4f to 1f, -2.4f to 1f,
        )

        /** O desenho de quem anda no mapa, com um [Andar]. */
        fun de(andar: Andar): Desenho = { p, x, y, direcao, quadro, tinta -> andar.desenhar(p, x, y, direcao, quadro, tinta) }

        /** O desenho de uma figura que só tem um lado (um bicho, um demônio). */
        fun de(f: Figura): Desenho = { p, x, y, direcao, _, tinta ->
            f.desenhar(p, x, y, esquerda = direcao == Direcao.ESQUERDA, tinta = tinta)
        }

        /** O desenho de um monstro: anda (ou bate as asas), respira parado e se curva ferido. */
        fun de(b: Bicho): Desenho = { p, x, y, direcao, quadro, tinta ->
            val gesto = when {
                quadro == EmCena.CAIDO -> Gesto.CANSADO
                quadro % 2 != 0 -> Gesto.ANDANDO
                else -> Gesto.PARADO
            }
            b[gesto].desenhar(p, x, y, esquerda = direcao == Direcao.ESQUERDA, tinta = tinta)
        }

        /** O desenho de alguém do elenco, com a pele e o cabelo da família do herói quando for o caso. */
        fun de(f: Figurino, heroi: io.github.filipe00x.rpg.arte.Aparencia?): Desenho {
            val passos = f.andando(heroi)
            return de(if (f.crianca) Andar.crianca(passos) else Andar.de(passos))
        }

        /** O desenho de quem não é gente, mas entra em cena. */
        fun deQuem(quem: Personagem): Desenho? = when (quem) {
            Personagem.FAGULHO -> de(Monstros.FAGULHO)
            Personagem.DIABOLUS -> ReiDemonio.DESENHO
            else -> null
        }

        /** Um desenho parado, com os pés no meio da base. */
        fun de(s: Sprite): Desenho = { p, x, y, direcao, _, tinta ->
            p.sprite(s, x - s.largura / 2, y - s.altura + 1, espelhar = direcao == Direcao.ESQUERDA, tinta = tinta)
        }
    }
}

/** Onde um efeito do palco se desenha: rente ao chão, na fila de quem está mais na frente, ou por cima da luz. */
internal enum class CamadaDoPalco { CHAO, MEIO, LUZ }

/** Um efeito preso ao mapa: recebe os segundos desde que começou. */
internal class EfeitoNoPalco(
    val camada: CamadaDoPalco,
    val inicio: Float,
    val duracao: Float,
    /** A linha do chão, em pixels do mapa, para a camada do meio. */
    val base: Int = 0,
    val desenho: (Pincel, Float) -> Unit,
)

/** A marcação de uma cena: onde cada um fica, como a cena abre e o que acontece em cada fala (pelo índice dela na cena). */
class Marcacao(
    val lugares: Map<Personagem, Pair<Float, Float>> = emptyMap(),
    val comeco: (Palco.() -> Unit)? = null,
    val falas: Map<Int, Palco.() -> Unit> = emptyMap(),
) {
    companion object {
        val LIVRE = Marcacao()
    }
}

/** Quem escreve uma [Marcacao]: `VO_UME em (2f to 0f)`, `comeco { … }`, `fala(3) { sai(TETSU) }`. */
internal class EscritaDaMarcacao {
    private val lugares = LinkedHashMap<Personagem, Pair<Float, Float>>()
    private var abre: (Palco.() -> Unit)? = null
    private val falas = HashMap<Int, Palco.() -> Unit>()

    /** O lugar de alguém, em tiles a partir do herói. */
    infix fun Personagem.em(lugar: Pair<Float, Float>) {
        lugares[this] = lugar
    }

    /** O que acontece quando a cena abre, antes da primeira fala. */
    fun comeco(acao: Palco.() -> Unit) {
        abre = acao
    }

    /** O que acontece quando a fala [indice] da cena começa (nas cenas de desvio, [Palco.DESVIO] + o índice). */
    fun fala(indice: Int, acao: Palco.() -> Unit) {
        falas[indice] = acao
    }

    fun pronta() = Marcacao(lugares, abre, falas)
}

internal fun marcacao(bloco: EscritaDaMarcacao.() -> Unit): Marcacao = EscritaDaMarcacao().apply(bloco).pronta()
