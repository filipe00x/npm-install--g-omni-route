package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.CorpoDaLuta
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Batalha
import io.github.filipe00x.rpg.combate.CadeiaDaUlt
import io.github.filipe00x.rpg.combate.CanalDaUlt
import io.github.filipe00x.rpg.combate.CorDoRastro
import io.github.filipe00x.rpg.combate.CorridaDaUlt
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.FormaDaUlt
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.combate.GolpeDoHeroi
import io.github.filipe00x.rpg.combate.GolpesDaUlt
import io.github.filipe00x.rpg.combate.Mira
import io.github.filipe00x.rpg.combate.SaltoDaUlt
import io.github.filipe00x.rpg.combate.Terceiro
import io.github.filipe00x.rpg.combate.TipoDeTiro
import io.github.filipe00x.rpg.combate.Visual
import io.github.filipe00x.rpg.combate.ZonaDaUlt
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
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
 * O herói da luta em movimento: a cada instante, escolhe a pose dele (o golpe, a habilidade, a ult, a esquiva, a dor, a
 * poção, a corrida, a guarda) e emenda uma na outra. Quem desenha pergunta daqui a figura, o lado, onde estão a mão e a
 * ponta da arma, e o rastro que ela deixa.
 */
internal class HeroiNaLuta(private val batalha: Batalha, aparencia: Aparencia, equipamento: Equipamento) {
    val corpo: CorpoDaLuta by lazy { CorpoDaLuta(aparencia, equipamento) }
    private val rastro by lazy { RastroDaArma(corpo) }
    private val h get() = batalha.heroi
    private val f: FamiliaDeArma get() = h.ataque.familia

    // ---- O que ele lembra de um quadro para o outro ----------------------------------------------

    /** A pose que estava na tela: as que não são de golpe chegam aos poucos na nova. */
    private var mostrada: PoseDaLuta? = null

    /** As pernas da corrida, em radianos, e quanto ele já está correndo (0 parado, 1 correndo). */
    private var fase = 0f
    private var correndo = 0f
    private var paraTras = false
    private var antesX = h.x
    private var antesY = h.y

    /** Há quanto tempo ele começou a última esquiva, venceu e caiu, em segundos. */
    private var esquivouHa = 9f
    private var arrancava = false
    private var esquivouParaTras = false
    private var venceuHa = -1f
    private var caiuHa = 0f
    private var pousouHa = 9f
    private var saltava = false

    /** A poeira dos passos. */
    class Poeira(val x: Float, val y: Float, val semente: Int) {
        var idade = 0f
    }

    val poeiras = ArrayList<Poeira>()
    private var passos = 0

    /** Anda [dt] segundos: as pernas, a poeira e a passagem de uma pose para a outra. */
    fun acompanhar(dt: Float) {
        val dx = h.x - antesX
        val dy = (h.y - antesY) / Aviso.ACHATAMENTO
        val andou = sqrt(dx * dx + dy * dy)
        antesX = h.x
        antesY = h.y
        val anda = h.andando && andou > 0.05f
        if (anda) {
            val antes = (fase / PI.toFloat()).toInt()
            fase += min(andou, 6f) / PASSADA * 2f * PI.toFloat()
            // Andar para o lado das costas do alvo é recuar, sem virar.
            if (abs(dx) > 0.2f) paraTras = (dx < 0f) != h.esquerda
            if ((fase / PI.toFloat()).toInt() != antes) poeiras += Poeira(h.x - dx * 2f, h.y, passos++)
        }
        correndo = (correndo + (if (anda) dt else -dt) * 9f).coerceIn(0f, 1f)
        val arranca = h.arrancada > 0f
        if (arranca && !arrancava) {
            esquivouHa = 0f
            esquivouParaTras = abs(h.arrancadaX) > 0.2f && (h.arrancadaX < 0f) != h.esquerda
            for (k in 0..2) poeiras += Poeira(h.x + (k - 1) * 4f, h.y, passos++)
        }
        arrancava = arranca
        esquivouHa += dt
        val salta = batalha.ults.pecas.any { it is SaltoDaUlt }
        if (saltava && !salta) pousouHa = 0f
        saltava = salta
        pousouHa += dt
        if (batalha.vitoria && h.vivo) venceuHa = max(0f, venceuHa) + dt
        if (!h.vivo) caiuHa += dt
        for (p in poeiras) p.idade += dt
        poeiras.removeAll { it.idade > POEIRA }
        val (pose, direta) = decidir()
        val antiga = mostrada?.semVoltas()
        mostrada = if (direta || antiga == null) pose else antiga.ate(pose, min(1f, dt * EMENDA))
    }

    /** A pose de agora. */
    fun pose(): PoseDaLuta {
        val (pose, direta) = decidir()
        return if (direta) pose else mostrada ?: pose
    }

    // ---- Quem manda na pose ----------------------------------------------------------------------

    /** A pose que vale agora, e se ela entra na hora (os golpes) ou aos poucos (o resto). */
    private fun decidir(): Pair<PoseDaLuta, Boolean> {
        val t = batalha.relogio
        if (!h.vivo) return Movimentos.caindo(f, (caiuHa / QUEDA).coerceIn(0f, 1f)) to true
        if (batalha.pulinho > 0f) return Movimentos.entrando(f, 1f - batalha.pulinho / Batalha.PULINHO) to true
        daUlt()?.let { return it to true }
        val pernas = if (correndo > 0f) Movimentos.correndo(f, fase, paraTras) else null
        val g = batalha.golpeDoHeroi
        if (g != null && batalha.golpeQuadro >= 0) {
            val pose = doGolpe(g, quadroDe(g))
            // Andando, os braços golpeiam e as pernas correm.
            return (if (pernas != null && correndo > 0.5f && pose.pulo == 0f && pose.volta == 0f) pose.comPernasDe(pernas) else pose) to true
        }
        if (venceuHa >= 0f) return Movimentos.vitoria(f, venceuHa) to false
        if (esquivouHa < ROLAMENTO) return Movimentos.esquivando(f, esquivouHa / ROLAMENTO, esquivouParaTras) to true
        if (h.apanhou > 0f || h.empurrado > 0f) return Movimentos.apanhando(f, 1f - h.apanhou / Batalha.PISCADA_DO_HEROI) to true
        if (h.bebendo > 0f) {
            val pose = Movimentos.bebendo(f, 1f - h.bebendo / Batalha.DURACAO_DA_POCAO)
            return (if (pernas != null) pose.comPernasDe(pernas) else pose) to false
        }
        val parado = if (h.vida < h.vidaMax * POUCA_VIDA) Movimentos.cansado(f, t) else Movimentos.parado(f, t)
        return (if (pernas == null) parado else parado.ate(pernas, correndo)) to false
    }

    /** O quadro do golpe [g], com a parte quebrada: a pose anda lisa mesmo quando a luta roda a 60 quadros. */
    private fun quadroDe(g: GolpeDoHeroi): Float = g.idade * 30f

    private var movimentoDe: Pair<AtaqueDaArma, Int>? = null
    private var movimento: Movimento? = null

    private fun movimentoDo(g: GolpeDoHeroi): Movimento {
        val chave = g.ataque to g.posicao
        movimento?.let { if (movimentoDe == chave) return it }
        return Movimentos.golpe(g.ataque, g.posicao).also {
            movimento = it
            movimentoDe = chave
        }
    }

    private fun doGolpe(g: GolpeDoHeroi, q: Float): PoseDaLuta {
        val pose = movimentoDo(g).em(q)
        val voando = batalha.tiros.any { it.golpe === g && it.tipo == TipoDeTiro.MACHADO }
        // A arma aponta para o alvo mais em cima ou mais embaixo na tela: aos poucos no preparo, e toda no contato.
        val c = g.contato.toFloat()
        val peso = if (q < c) q / c else 1f - ((q - c - 4f) / 6f).coerceIn(0f, 1f)
        val certa = if (pose.volta != 0f) pose else pose.apontada(elevacao(g.angulo) * peso)
        return if (voando) certa.copy(semArma = true) else certa
    }

    /** Quantos graus a direção [angulo] (no mapa) sobe na tela: os braços vão no máximo até [ELEVACAO]. */
    private fun elevacao(angulo: Float): Float {
        val graus = atan2(-sin(angulo), abs(cos(angulo))) / PoseDaLuta.GRAU
        return ((graus.coerceIn(-ELEVACAO, ELEVACAO)) / 12f).roundToInt() * 12f
    }

    // ---- A ult -----------------------------------------------------------------------------------

    /** O gesto de cada ult, pela forma dela e pela arma. */
    private val gestoDaUlt: GestoDaLuta by lazy {
        val u = batalha.ults
        val magia = f == FamiliaDeArma.CAJADO || f == FamiliaDeArma.CETRO || f == FamiliaDeArma.GRIMORIO
        val longe = f == FamiliaDeArma.ARCO || f == FamiliaDeArma.BESTA
        when (val forma = u.forma) {
            is FormaDaUlt.NoHeroi -> when {
                magia -> GestoDaLuta.ERGUER
                f == FamiliaDeArma.MARTELO -> GestoDaLuta.PANCADA
                f == FamiliaDeArma.FORCADO -> GestoDaLuta.PANCADA
                longe -> GestoDaLuta.SOPRO
                else -> GestoDaLuta.GIRO
            }
            is FormaDaUlt.NoPonto -> if (f == FamiliaDeArma.ARCO) GestoDaLuta.TIRO_PARA_CIMA else if (f == FamiliaDeArma.BESTA) GestoDaLuta.LANCAMENTO else if (magia) GestoDaLuta.ERGUER else GestoDaLuta.PANCADA
            is FormaDaUlt.Cone -> if (longe) GestoDaLuta.SOPRO else if (magia) GestoDaLuta.LANCAR else GestoDaLuta.CORTE
            is FormaDaUlt.Linha -> when {
                longe -> GestoDaLuta.TIRO
                magia -> GestoDaLuta.LANCAR
                f == FamiliaDeArma.LANCA -> GestoDaLuta.ESTOCADA
                else -> GestoDaLuta.CORTE
            }
            is FormaDaUlt.Investida -> GestoDaLuta.INVESTIDA
            is FormaDaUlt.Alvo -> if (longe) GestoDaLuta.TIRO else if (magia) GestoDaLuta.LANCAR else GestoDaLuta.DANCA
            FormaDaUlt.Reforco -> if (u.ult.mira == Mira.HEROI && f == FamiliaDeArma.CETRO) GestoDaLuta.REZA else GestoDaLuta.GRITO
        }
    }

    /** A pose da ult: o preparo tremendo na carga, o golpe quando ela sai, e o que o prende depois. */
    private fun daUlt(): PoseDaLuta? {
        val u = batalha.ults
        val t = batalha.relogio
        if (u.carregando) return Movimentos.carregando(gestoDaUlt, f, t)
        val desde = (t - u.soltouEm) * 30f
        for (p in u.pecas) when {
            p is SaltoDaUlt -> return if (p.visual == Visual.RECUO) Movimentos.gesto(GestoDaLuta.RECUO, f).em(GestoDaLuta.RECUO.contato + p.fracao * 4f - 1f).copy(pulo = 0f) else Movimentos.saltando(f, p.fracao)
            p is CorridaDaUlt && !p.chegou -> return Movimentos.investindo(f, p.andou / PASSADA * 2f * PI.toFloat())
            p is CadeiaDaUlt && p.teleporta -> return Movimentos.gesto(GestoDaLuta.DANCA, f).em(GestoDaLuta.DANCA.contato + (p.idade * 30f) % 9f)
            p is GolpesDaUlt -> return Movimentos.gesto(GestoDaLuta.DANCA, f).em(GestoDaLuta.DANCA.contato + (p.idade * 30f) % 9f)
            p is CanalDaUlt -> return Movimentos.gesto(GestoDaLuta.SOPRO, f).em(GestoDaLuta.SOPRO.contato + (p.idade * 30f) % 12f)
            p is ZonaDaUlt && p.noHeroi && p.visual == Visual.TEMPESTADE_DE_MACA -> return Movimentos.gesto(GestoDaLuta.GIRO, f).em(5f + (p.idade * 24f) % 6f)
        }
        // Depois de um salto, a arma está cravada no chão por um instante.
        if (pousouHa < POUSO && desde < 90f) return Movimentos.pousando(f, pousouHa * 30f)
        val q = gestoDaUlt.contato + desde
        return if (desde >= 0f && q < gestoDaUlt.quadros) Movimentos.gesto(gestoDaUlt, f).em(q) else null
    }

    // ---- O desenho -------------------------------------------------------------------------------

    /** O desenho de agora, para o herói, os ecos e os contornos. */
    fun figura(pose: PoseDaLuta): Figura = corpo.figura(pose)

    /** Onde o corpo fica, com o avanço e o pulo da pose, para os pés em ([x], [y]). */
    fun xDo(pose: PoseDaLuta, x: Int): Int = x + (if (h.esquerda) -pose.avanca else pose.avanca).roundToInt()
    fun yDo(pose: PoseDaLuta, y: Int): Int = y - pose.pulo.roundToInt()

    /** A ponta da arma (ou a [parte] dela) na tela, com os pés em ([x], [y]). */
    fun ponta(pose: PoseDaLuta, x: Int, y: Int, parte: Float = 1f): Pair<Int, Int> = naTela(pose, corpo.pontaEm(pose, parte), x, y)
    fun mao(pose: PoseDaLuta, x: Int, y: Int): Pair<Int, Int> = naTela(pose, corpo.maoEm(pose), x, y)
    fun outraMao(pose: PoseDaLuta, x: Int, y: Int): Pair<Int, Int> = naTela(pose, corpo.outraMaoEm(pose), x, y)

    private fun naTela(pose: PoseDaLuta, a: CorpoDaLuta.Ponta, x: Int, y: Int): Pair<Int, Int> {
        val s = if (h.esquerda) -1f else 1f
        val c = cos(pose.volta * PoseDaLuta.GRAU)
        return (xDo(pose, x) + s * a.x * c).roundToInt() to (yDo(pose, y) + a.y).roundToInt()
    }

    /** O rastro da arma no golpe de agora, com os pés em ([x], [y]): o pedaço que passa [atras] do herói ou o da frente. */
    fun rastro(p: Pincel, x: Int, y: Int, atras: Boolean) {
        val g = batalha.golpeDoHeroi ?: return
        val a = g.ataque
        if (a.forma != FormaDoAtaque.ARCO && a.forma != FormaDoAtaque.CIRCULO && a.forma != FormaDoAtaque.LINHA) return
        val q = quadroDe(g)
        val c = g.contato.toFloat()
        val t = if (g.terceiro) a.terceiro else null
        if (t == Terceiro.ARREMESSO) return
        // As estocadas têm o risco delas; a varrida, o giro e a pancada, a faixa da lâmina.
        val gira = t == Terceiro.GIRO || t == Terceiro.RODOPIO
        val varre = a.forma != FormaDoAtaque.LINHA || gira || t == Terceiro.CEIFA || t == Terceiro.REVIRADA
        if (!varre) {
            if (!atras) estocada(p, g, q, x, y)
            return
        }
        val inicio = if (gira) 1.8f else c - 1.6f
        val fim = when (t) {
            Terceiro.GIRO -> c + 1.4f
            Terceiro.RODOPIO -> 11f
            else -> c + 2.6f
        }
        val alcance = when (t) {
            Terceiro.GIRO -> 24f
            Terceiro.RODOPIO -> 26f
            Terceiro.CEIFA -> 32f
            else -> a.alcance + 4f
        }
        val noContato = corpo.pontaEm(movimentoDo(g).em(c))
        val alem = (alcance - noContato.x).coerceIn(1.5f, 10f)
        val pose = { q2: Float -> doGolpe(g, q2) }
        val duracao = if (g.terceiro) 7f else RastroDaArma.DURACAO
        val segunda = corpo.duas && g.posicao == 2
        rastro.desenhar(p, x, y, h.esquerda, a.cor1, a.cor2, q, inicio, fim, alem, atras, segunda, gira, duracao, pose)
        if (corpo.duas && t != null) rastro.desenhar(p, x, y, h.esquerda, a.cor2, a.cor1, q, inicio, fim, alem, atras, true, gira, duracao, pose)
    }

    /** O risco da estocada: um raio que sai da mão, passa da ponta e afina até sumir, com o ar furado na frente dele. */
    private fun estocada(p: Pincel, g: GolpeDoHeroi, q: Float, x: Int, y: Int) {
        val a = g.ataque
        val c = g.contato.toFloat()
        val k = (q - c + 1f) / 6f
        if (k < 0f || k >= 1f) return
        val pose = doGolpe(g, max(q, c))
        val (mx, my) = ponta(pose, x, y, 0.15f)
        val alcance = (if (g.terceiro && a.terceiro == Terceiro.ESTOCADA_LONGA) a.alcanceDoTerceiro else a.alcance) + 7f
        val leque = if (g.terceiro && a.terceiro == Terceiro.TRES_PONTAS) listOf(-0.17f, 0f, 0.17f) else listOf(0f)
        for (d in leque) {
            val ang = g.angulo + d
            val fx = x + cos(ang) * (alcance + 4f)
            val fy = y - 11f + sin(ang) * (alcance + 4f) * EfeitosDeGolpe.ACHATAMENTO
            EfeitosDeGolpe.raio(p, mx.toFloat(), my.toFloat(), fx, fy, (if (g.terceiro) 4.6f else 3.4f) * (1f - k), a.cor1, a.cor2, (255 * (1f - k * k)).toInt())
            // O ar furado: um anel de lado, na ponta, que abre e some.
            if (k in 0.15f..0.85f) {
                val r = 2f + (if (g.terceiro) 9f else 6f) * k
                Cinema.anel(p, fx.roundToInt(), fy.roundToInt(), r * 0.45f, r, 1.2f, Cor.comAlfa(a.cor1, (230 * (1f - k)).toInt()))
            }
        }
    }

    /** O frasco da poção na outra mão, enquanto ele bebe. */
    fun frasco(p: Pincel, pose: PoseDaLuta, x: Int, y: Int) {
        if (h.bebendo <= 0f) return
        val k = 1f - h.bebendo / Batalha.DURACAO_DA_POCAO
        if (k !in 0.08f..0.92f) return
        val (mx, my) = outraMao(pose, x, y)
        val s = if (h.esquerda) -1 else 1
        // Virado na boca: o gargalo para o rosto, o vidro para cima; o líquido vai acabando.
        val cheio = (3f * (1f - k)).roundToInt()
        p.linhaH(mx - s, my - 1, 1, Paleta.MADEIRA2)
        p.retangulo(mx - 2, my - 6, 5, 5, CONTORNO_DO_VIDRO)
        p.retangulo(mx - 1, my - 5, 3, 3, VIDRO)
        if (cheio > 0) p.retangulo(mx - 1, my - 2 - cheio, 3, cheio, Paleta.VIDA)
        p.ponto(mx - 1, my - 5, Paleta.BRANCO)
    }

    /** A poeira dos passos, no chão. */
    fun poeira(p: Pincel) {
        for (d in poeiras) {
            val k = d.idade / POEIRA
            val alfa = (150 * (1f - k)).toInt()
            for (i in 0..1) {
                val lado = (d.semente * 7 + i * 5) % 5 - 2
                p.circuloCheio((d.x + lado * (1f + k * 2f)).roundToInt(), (d.y - 1f - k * 4f - i).roundToInt(), if (k < 0.6f) 1 + i else 1, Cor.comAlfa(COR_DA_POEIRA, alfa))
            }
        }
    }

    companion object {
        /** Do chão ao alto da cabeça, em guarda. */
        const val ALTURA = 28

        /** Quantos pixels ele anda em dois passos. */
        private const val PASSADA = 21f

        /** Quão depressa uma pose vira a outra, por segundo, fora dos golpes. */
        private const val EMENDA = 20f

        /** Quanto dura o rolamento da esquiva (a arrancada é mais curta: ele acaba de levantar depois dela). */
        private const val ROLAMENTO = 0.3f
        private const val QUEDA = 0.8f
        private const val POUSO = 0.4f
        private const val POUCA_VIDA = 0.2f
        private const val ELEVACAO = 60f
        private const val POEIRA = 0.4f

        private val COR_DA_POEIRA = Cor.rgb(0xE0D0A8)
        private val VIDRO = Cor.rgb(0xD8ECF4)
        private val CONTORNO_DO_VIDRO = Cor.rgb(0x1A1420)
    }
}
