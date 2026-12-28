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
import io.github.filipe00x.rpg.combate.CorridaDaUlt
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.FormaDaUlt
import io.github.filipe00x.rpg.combate.FormaDoAtaque
import io.github.filipe00x.rpg.combate.GestoDaLuta
import io.github.filipe00x.rpg.combate.GolpeDoHeroi
import io.github.filipe00x.rpg.combate.GolpesDaUlt
import io.github.filipe00x.rpg.combate.HabilidadeEmCurso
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
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O herói da luta em movimento: a cada instante, escolhe a pose dele (o golpe, a habilidade, a ult, a esquiva, a dor, a
 * poção, a corrida, a guarda). A troca é seca, de um desenho para o outro, como em todo mundo no mapa. Quem desenha
 * pergunta daqui a figura, o lado, onde estão a mão e a ponta da arma, e o rastro que ela deixa.
 */
internal class HeroiNaLuta(private val batalha: Batalha, aparencia: Aparencia, equipamento: Equipamento) {
    val corpo: CorpoDaLuta by lazy { CorpoDaLuta(aparencia, equipamento) }
    private val rastro by lazy { RastroDaArma(corpo) }
    private val h get() = batalha.heroi
    private val f: FamiliaDeArma get() = h.ataque.familia

    // ---- O que ele lembra de um quadro para o outro ----------------------------------------------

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

    /** A poeira que o corpo levanta: no arranque da esquiva, na queda de um salto e na pancada do 3º golpe. */
    class Poeira(val x: Float, val y: Float, val lado: Int) {
        var idade = 0f
    }

    val poeiras = ArrayList<Poeira>()
    private var bateu: GolpeDoHeroi? = null

    private fun levanta(x: Float, y: Float) {
        poeiras += Poeira(x, y, -1)
        poeiras += Poeira(x, y, 1)
    }

    /** Anda [dt] segundos: as pernas e a poeira. */
    fun acompanhar(dt: Float) {
        val dx = h.x - antesX
        val dy = (h.y - antesY) / Aviso.ACHATAMENTO
        val andou = sqrt(dx * dx + dy * dy)
        antesX = h.x
        antesY = h.y
        val anda = h.andando && andou > 0.05f
        if (anda) {
            fase += min(andou, 6f) / PASSADA * 2f * PI.toFloat()
            // Andar para o lado das costas do alvo é recuar, sem virar.
            if (abs(dx) > 0.2f) paraTras = (dx < 0f) != h.esquerda
        }
        correndo = (correndo + (if (anda) dt else -dt) * 9f).coerceIn(0f, 1f)
        val arranca = h.arrancada > 0f
        if (arranca && !arrancava) {
            esquivouHa = 0f
            esquivouParaTras = abs(h.arrancadaX) > 0.2f && (h.arrancadaX < 0f) != h.esquerda
            levanta(h.x, h.y)
        }
        arrancava = arranca
        esquivouHa += dt
        val salta = batalha.ults.pecas.any { it is SaltoDaUlt }
        if (saltava && !salta) {
            pousouHa = 0f
            levanta(h.x, h.y)
        }
        saltava = salta
        // O passo do 3º golpe bate no chão.
        val g = batalha.golpeDoHeroi
        if (g != null && g !== bateu && g.terceiro && g.quadro >= g.contato) {
            bateu = g
            if (!g.ataque.aDistancia) levanta(h.x + if (h.esquerda) -6f else 6f, h.y)
        }
        pousouHa += dt
        if (batalha.vitoria && h.vivo) venceuHa = max(0f, venceuHa) + dt
        if (!h.vivo) caiuHa += dt
        for (p in poeiras) p.idade += dt
        poeiras.removeAll { it.idade > POEIRA }
    }

    // ---- Quem manda na pose ----------------------------------------------------------------------

    /** A pose de agora. */
    fun pose(): PoseDaLuta {
        val t = batalha.relogio
        if (!h.vivo) return Movimentos.caindo(f, (caiuHa / QUEDA).coerceIn(0f, 1f))
        if (batalha.pulinho > 0f) return Movimentos.entrando(f, 1f - batalha.pulinho / Batalha.PULINHO)
        daUlt()?.let { return it }
        val pernas = if (correndo > 0.4f) Movimentos.correndo(f, fase, paraTras) else null
        batalha.habilidades.atual?.let { a ->
            val pose = daHabilidade(a)
            return if (pernas != null && pose.pulo == 0f && pose.volta == 0f) pose.comPernasDe(pernas) else pose
        }
        val g = batalha.golpeDoHeroi
        if (g != null && batalha.golpeQuadro >= 0) {
            val pose = doGolpe(g, quadroDe(g))
            // Andando, os braços golpeiam e as pernas correm.
            return if (pernas != null && pose.pulo == 0f && pose.volta == 0f) pose.comPernasDe(pernas) else pose
        }
        if (venceuHa >= 0f) return Movimentos.vitoria(f, venceuHa)
        if (esquivouHa < ROLAMENTO) return Movimentos.esquivando(f, esquivouHa / ROLAMENTO, esquivouParaTras)
        if (h.apanhou > 0f || h.empurrado > 0f) return Movimentos.apanhando(f, 1f - h.apanhou / Batalha.PISCADA_DO_HEROI)
        if (h.bebendo > 0f) {
            val pose = Movimentos.bebendo(f, 1f - h.bebendo / Batalha.DURACAO_DA_POCAO)
            return if (pernas != null) pose.comPernasDe(pernas) else pose
        }
        return pernas ?: if (h.vida < h.vidaMax * POUCA_VIDA) Movimentos.cansado(f, t) else Movimentos.parado(f, t)
    }

    /** O quadro do golpe [g], com a parte quebrada. */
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
        // A arma aponta para o alvo mais em cima ou mais embaixo na tela, do começo ao fim do golpe.
        val certa = if (pose.volta % 360f != 0f) pose else pose.apontada(elevacao(g.angulo))
        return if (voando) certa.copy(semArma = true) else certa
    }

    /** Quantos graus a direção [angulo] (no mapa) sobe na tela: os braços vão no máximo até [ELEVACAO]. */
    private fun elevacao(angulo: Float): Float {
        val graus = atan2(-sin(angulo), abs(cos(angulo))) / PoseDaLuta.GRAU
        return ((graus.coerceIn(-ELEVACAO, ELEVACAO)) / 12f).roundToInt() * 12f
    }

    // ---- As habilidades --------------------------------------------------------------------------

    private var gestoFeito: GestoDaLuta? = null
    private var movimentoDoGesto: Movimento? = null

    /** A pose de um gesto no quadro [q]. */
    private fun doGesto(gesto: GestoDaLuta, q: Float): PoseDaLuta {
        val m = movimentoDoGesto?.takeIf { gestoFeito == gesto } ?: Movimentos.gesto(gesto, f).also {
            movimentoDoGesto = it
            gestoFeito = gesto
        }
        return m.em(q)
    }

    /** A pose da habilidade que está saindo: o gesto dela, virado para o alvo; no preparo, ele treme juntando força. */
    private fun daHabilidade(a: HabilidadeEmCurso): PoseDaLuta =
        if (a.preparando) Movimentos.carregando(a.gestoAgora, f, batalha.relogio) else noGesto(a, a.noGesto * 30f)

    private fun noGesto(a: HabilidadeEmCurso, q: Float): PoseDaLuta {
        val pose = doGesto(a.gestoAgora, q)
        return if (a.gestoAgora in MIRADOS && pose.volta % 360f == 0f) pose.apontada(elevacao(a.angulo)) else pose
    }

    /**
     * O rastro da lâmina nos gestos que cortam o ar de cima a baixo, nos tons [cs] do elemento: a habilidade tem o corte
     * grande dela, e este é o que liga a arma a ele.
     */
    fun rastroDaHabilidade(p: Pincel, a: HabilidadeEmCurso, x: Int, y: Int, cs: IntArray) {
        if (a.preparando || f == FamiliaDeArma.ARCO || f == FamiliaDeArma.BESTA || f == FamiliaDeArma.GRIMORIO) return
        val g = a.gestoAgora
        if (g != GestoDaLuta.CORTE && g != GestoDaLuta.REVES && g != GestoDaLuta.PANCADA && g != GestoDaLuta.CRAVAR) return
        val c = g.contato.toFloat()
        val q = floor(a.noGesto * 30f + 0.01f) - c
        if (q < -1f || q > 6f) return
        val tons = TonsDoGolpe(cs[4], cs[3], cs[2])
        val grosso = if (corpo.duas) 4 else if (a.forte) 7 else 5
        rastro.corte(p, x, y, h.esquerda, tons, q, noGesto(a, c - 1f), noGesto(a, c), grosso, curto = f == FamiliaDeArma.MARTELO)
        if (corpo.duas) rastro.corte(p, x, y, h.esquerda, tons, q, noGesto(a, c - 1f), noGesto(a, c), grosso, segunda = true)
    }

    /** De onde a habilidade sai: a mão que joga, a mão livre de quem segura o livro, o arco, ou a ponta da arma. */
    fun fonte(a: HabilidadeEmCurso, pose: PoseDaLuta, x: Int, y: Int): Pair<Int, Int> = when {
        a.gestoAgora == GestoDaLuta.LANCAMENTO || a.gestoAgora == GestoDaLuta.ARMAR -> outraMao(pose, x, y)
        f == FamiliaDeArma.GRIMORIO || f == FamiliaDeArma.ARCO -> outraMao(pose, x, y)
        else -> ponta(pose, x, y)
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
            p is CorridaDaUlt && !p.chegou -> return if (p.visual == Visual.RECUO) doGesto(GestoDaLuta.RECUO, GestoDaLuta.RECUO.contato + 4f * p.andou / p.comprimento)
            else Movimentos.investindo(f, p.andou / PASSADA * 2f * PI.toFloat())
            p is CadeiaDaUlt && p.teleporta -> return Movimentos.gesto(GestoDaLuta.DANCA, f).em(GestoDaLuta.DANCA.contato + (p.idade * 30f) % 9f)
            p is GolpesDaUlt && p.prende && !p.soltou -> return Movimentos.gesto(GestoDaLuta.DANCA, f).em(GestoDaLuta.DANCA.contato + (p.idade * 30f) % 9f)
            p is CanalDaUlt -> return Movimentos.gesto(GestoDaLuta.SOPRO, f).em(GestoDaLuta.SOPRO.contato + (p.idade * 30f) % 12f)
            p is ZonaDaUlt && p.noHeroi && (p.visual == Visual.TEMPESTADE_DE_MACA || p.visual == Visual.RODOPIO) -> return Movimentos.gesto(GestoDaLuta.GIRO, f).em(5f + (p.idade * 24f) % 6f)
        }
        // Depois de um salto, a arma está cravada no chão por um instante.
        if (pousouHa < POUSO && (desde < 90f || batalha.golpeDoHeroi == null && batalha.habilidades.atual == null)) return Movimentos.pousando(f, pousouHa * 30f)
        val q = gestoDaUlt.contato + desde
        return if (desde >= 0f && q < gestoDaUlt.quadros) Movimentos.gesto(gestoDaUlt, f).em(q) else null
    }

    // ---- O desenho -------------------------------------------------------------------------------

    /** O desenho de agora, para o herói, os ecos e os contornos: ele já vem virado para o lado certo. */
    fun figura(pose: PoseDaLuta, esquerda: Boolean = h.esquerda): Figura = corpo.figura(pose, esquerda)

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

    /**
     * O rastro da arma no golpe de agora, com os pés em ([x], [y]). [atras] é só a metade do anel de uma volta que passa por
     * trás do corpo; o resto se desenha depois dele.
     */
    fun rastro(p: Pincel, x: Int, y: Int, atras: Boolean) {
        val g = batalha.golpeDoHeroi ?: return
        val a = g.ataque
        if (a.forma != FormaDoAtaque.ARCO && a.forma != FormaDoAtaque.CIRCULO && a.forma != FormaDoAtaque.LINHA) return
        val t = if (g.terceiro) a.terceiro else null
        if (t == Terceiro.ARREMESSO) return
        val q = floor(quadroDe(g) + 0.01f)
        val c = g.contato.toFloat()
        val tons = tonsDe(a)
        if (t == Terceiro.GIRO || t == Terceiro.RODOPIO) {
            val giro = t == Terceiro.GIRO
            rastro.volta(p, x, y, h.esquerda, tons, q, if (giro) c - 4f else c - 1f, if (giro) c - 1f else 10f, atras, some = !giro) { doGolpe(g, it) }
            if (!giro) return
        }
        if (atras) return
        val preparo = doGolpe(g, c - 1f)
        val contato = doGolpe(g, c)
        if (a.forma == FormaDoAtaque.LINHA && t != Terceiro.CEIFA && t != Terceiro.REVIRADA || t == Terceiro.ESTOCADA_DUPLA) {
            val longa = t == Terceiro.ESTOCADA_LONGA
            // As duas estocadas seguidas da rapieira: a primeira sai três quadros antes do contato.
            val idade = if (t == Terceiro.ESTOCADA_DUPLA && q < c) q - 3f else q - c
            rastro.estocada(p, mao(contato, x, y), ponta(contato, x, y), tons, idade, if (longa) 11f else 6f)
            if (t == Terceiro.TRES_PONTAS) for (d in floatArrayOf(-0.35f, 0.35f)) {
                val dx = cos(g.angulo + d)
                val dy = sin(g.angulo + d) * EfeitosDeGolpe.ACHATAMENTO
                RastroDaArma.lente(p, x + dx * 12f, y - 8f + dy * 12f, x + dx * 38f, y - 8f + dy * 38f, tons, idade)
            }
            return
        }
        val martelo = a.familia == FamiliaDeArma.MARTELO
        val adagas = corpo.duas
        // A pancada do escudo é um empurrão reto: quem conta é o corpo.
        if (martelo && g.posicao == 2) return
        val grosso = if (adagas) 3 else if (a.familia == FamiliaDeArma.MACHADO || martelo || g.terceiro) 6 else 5
        if (!adagas || g.posicao != 2) rastro.corte(p, x, y, h.esquerda, tons, q - c, preparo, contato, grosso, curto = martelo)
        if (adagas && g.posicao != 1) rastro.corte(p, x, y, h.esquerda, tons, q - c, preparo, contato, grosso, segunda = true)
    }

    private var tons: TonsDoGolpe? = null
    private var tonsDaArma: AtaqueDaArma? = null

    private fun tonsDe(a: AtaqueDaArma): TonsDoGolpe {
        if (tonsDaArma !== a) {
            tonsDaArma = a
            tons = TonsDoGolpe.de(a.cor1, a.cor2)
        }
        return tons!!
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

    /** A poeira no chão: três desenhos cheios, cada vez menores, no tom claro do chão ([cor]) e no escuro dele. */
    fun poeira(p: Pincel, cor: (x: Int, y: Int) -> Pair<Int, Int>) {
        for (d in poeiras) {
            val k = (d.idade * 30f / 3f).toInt()
            val x = (d.x + d.lado * (4f + d.idade * 34f)).roundToInt()
            val y = (d.y - d.idade * 10f).roundToInt()
            val (clara, escura) = cor(d.x.roundToInt(), d.y.roundToInt())
            when (k) {
                0 -> {
                    p.circuloCheio(x, y - 1, 2, escura)
                    p.circuloCheio(x - d.lado * 2, y - 2, 2, clara)
                    p.linhaH(x - 1, y - 3, 2, clara)
                }
                1 -> {
                    p.circuloCheio(x, y - 1, 1, escura)
                    p.circuloCheio(x - d.lado * 3, y - 2, 1, clara)
                    p.ponto(x + d.lado * 2, y - 3, clara)
                }
                2 -> {
                    p.retangulo(x, y - 2, 2, 1, clara)
                    p.ponto(x - d.lado * 3, y - 3, clara)
                }
            }
        }
    }

    companion object {
        /** Do chão ao alto da cabeça, em guarda. */
        const val ALTURA = 23

        /** Quantos pixels ele anda em dois passos. */
        private const val PASSADA = 21f

        /** Quanto dura o rolamento da esquiva (a arrancada é mais curta: ele acaba de levantar depois dela). */
        private const val ROLAMENTO = 0.3f
        private const val QUEDA = 0.8f
        private const val POUSO = 0.4f
        private const val POUCA_VIDA = 0.2f
        private const val ELEVACAO = 60f
        private const val POEIRA = 0.3f

        /** Os gestos que apontam para o alvo; os outros são para o céu, para o chão ou para o corpo dele. */
        private val MIRADOS = setOf(
            GestoDaLuta.CORTE, GestoDaLuta.REVES, GestoDaLuta.ESTOCADA, GestoDaLuta.TRES_ESTOCADAS, GestoDaLuta.INVESTIDA, GestoDaLuta.ARREMESSO, GestoDaLuta.LANCAMENTO,
            GestoDaLuta.TIRO, GestoDaLuta.LANCAR, GestoDaLuta.SOPRO, GestoDaLuta.RECUO,
        )

        private val VIDRO = Cor.rgb(0xD8ECF4)
        private val CONTORNO_DO_VIDRO = Cor.rgb(0x1A1420)
    }
}
