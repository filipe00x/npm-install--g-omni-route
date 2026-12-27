package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Imagem
import io.github.filipe00x.rpg.gfx.Sprite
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
 * Uma pose do corpo da luta. As distâncias são em pixels de um corpo de 44×48, sempre "para a frente" (para onde o herói
 * olha) e "para baixo"; os ângulos, em graus. [CorpoDaLuta] é que passa elas para os pixels inteiros do boneco.
 */
data class PoseDaLuta(
    /** A mão da arma, a partir do ombro. */
    val maoX: Float = 11f,
    val maoY: Float = 6f,
    /** A arma: 0 em pé, 90 apontada para a frente, 180 para baixo, −60 para trás, por cima do ombro. */
    val arma: Float = 0f,
    /** A outra mão (o escudo, a segunda adaga, o arco), a partir do outro ombro, e o ângulo do que ela segura. */
    val outraX: Float = 6f,
    val outraY: Float = 8f,
    val outra: Float = 0f,
    /** Quanto o tronco vai para a frente (negativo: para trás). */
    val inclina: Float = 0f,
    /** Quanto o quadril desce: os joelhos dobram. */
    val desce: Float = 0f,
    /** Os pés, para a frente do lugar de sempre, e quanto cada um sai do chão. [peF] é a perna da frente. */
    val peF: Float = 0f,
    val peT: Float = 0f,
    val sobeF: Float = 0f,
    val sobeT: Float = 0f,
    /** Quanto a capa voa para trás (0 caída) e a fase da ondulação dela. */
    val capa: Float = 0f,
    val onda: Float = 0f,
    /** A cabeça, para a frente do lugar dela. */
    val cabeca: Float = 0f,
    /** A corda do arco e da besta: 0 solta, 1 toda puxada. O livro: 0 fechado, 1 aberto. */
    val corda: Float = 0f,
    val aberto: Float = 0f,
    /** O corpo inteiro girado para a frente (o rolamento, a queda) e esticado (negativo: achatado). */
    val gira: Float = 0f,
    val estica: Float = 0f,
    /** Quanto ele virou em volta de si mesmo, como um pião: 180 é de costas para o alvo, 360 a volta inteira. */
    val volta: Float = 0f,
    /** O corpo no ar e para a frente do lugar dele, em pixels da luta: quem desenha é que soma. */
    val pulo: Float = 0f,
    val avanca: Float = 0f,
    /** A mão está vazia: a arma foi arremessada. */
    val semArma: Boolean = false,
    /** A outra mão larga a haste (nas armas de duas mãos) e vai para onde [outraX] e [outraY] dizem. */
    val livre: Boolean = false,
    /** Encolhido como uma bola: é o rolamento da esquiva, que dá a volta de [gira]. */
    val bola: Boolean = false,
) {
    /** Esta pose com as pernas de [outra]: ele golpeia, bebe ou atira andando. */
    fun comPernasDe(outra: PoseDaLuta) = copy(peF = outra.peF, peT = outra.peT, sobeF = outra.sobeF, sobeT = outra.sobeT, desce = max(desce * 0.5f, outra.desce))

    /** A mesma pose com os braços e a arma apontados [graus] para cima (negativo: para baixo). */
    fun apontada(graus: Float): PoseDaLuta {
        if (graus == 0f) return this
        val c = cos(graus * GRAU)
        val s = sin(graus * GRAU)
        return copy(
            maoX = maoX * c + maoY * s, maoY = maoY * c - maoX * s, arma = arma - graus,
            outraX = outraX * c + outraY * s, outraY = outraY * c - outraX * s, outra = outra - graus,
            inclina = inclina - graus * 0.12f,
        )
    }

    companion object {
        const val GRAU = (PI / 180.0).toFloat()
    }
}

/**
 * O corpo do herói na luta: o mesmo boneco do mapa (20×22), com a roupa, o cabelo e a arma de verdade, montado em qualquer
 * [PoseDaLuta]. Nada nele é girado, encolhido ou misturado: cada parte anda em pixels inteiros, como num desenho feito à
 * mão. Inclinar é empurrar linhas, agachar é descer o tronco sobre as pernas, a passada afasta as botas, a capa escorrega
 * para trás, e o braço é uma linha de 2 pixels do ombro até a mão, nos tons da manga. Só a arma muda de direção, e ela é
 * traçada de novo em cada uma das 16 ([ArmasDaLuta]).
 *
 * As partes nunca são espelhadas, só a pose: a luz vem sempre de cima e da esquerda, como no resto do mapa.
 */
class CorpoDaLuta(aparencia: Aparencia, eq: Equipamento) {
    private val partes = Heroi.partesDoMapa(aparencia, eq)
    private val empunhada = eq.arma
    val arma: Arma? = eq.arma?.arma
    val tipo: TipoDeArma? = arma?.tipo

    /** Se as duas mãos seguram a mesma haste, e se são duas armas, uma em cada mão (as adagas). */
    private val haste = arma == Arma.FORCADO || tipo == TipoDeArma.LANCA || tipo == TipoDeArma.MACHADO || tipo == TipoDeArma.CAJADO
    val duas: Boolean get() = tipo == TipoDeArma.ADAGAS

    /** Da mão até a ponta da arma, em pixels da luta. */
    val comprimento: Float = arma?.let { ArmasDaLuta.comprimento(it).toFloat() } ?: 0f

    /** A cabeça inteira (com o cabelo comprido, que cai nas costas) de frente e de costas, e o tronco sem os braços. */
    private val cabeca = junta(partes.rosto, partes.cabelo)
    private val nuca = junta(partes.nuca, partes.cabeloDeCostas)
    private val tronco = pedaco(partes.peito) { x, y -> y < CINTURA && x in 6..13 }
    private val braco = pedaco(partes.peito) { x, y -> y in OMBRO until CINTURA && (x < 6 || x > 13) }

    /** As pernas (o que a roupa tem da cintura para baixo) com as botas: a da esquerda e a da direita da tela. */
    private val pernas = junta(partes.peito, partes.botas)
    private val pernaE = pedaco(pernas) { x, y -> y >= CINTURA && x < MEIO }
    private val pernaD = pedaco(pernas) { x, y -> y >= CINTURA && x >= MEIO }

    /** Uma saia até o chão (os mantos): o vão entre as pernas fica cheio. */
    private val saia = partes.peito[9, 19] != 0 && partes.peito[10, 19] != 0

    /** Os tons de cada braço, do ombro à mão: o ombro, a manga, o punho e a mão, cada um com o claro e o escuro. */
    private val tonsD = tons(14, 15)
    private val tonsE = tons(5, 4)

    private val prontas = HashMap<Posto, Figura>()

    // ---- As partes -------------------------------------------------------------------------------

    private fun junta(baixo: Imagem, cima: Imagem) = Imagem(L, A).also { img ->
        // O queixo fica dentro da gola: do rosto, só vale o que está acima dos ombros.
        for (i in img.pixels.indices) img.pixels[i] = if (cima.pixels[i] != 0) cima.pixels[i] else if (baixo === partes.peito || i / L < PESCOCO) baixo.pixels[i] else 0
    }

    private fun pedaco(de: Imagem, vale: (Int, Int) -> Boolean) = Imagem(L, A).also { img ->
        for (y in 0 until A) for (x in 0 until L) if (vale(x, y)) img[x, y] = de[x, y]
    }

    /** O claro e o escuro de cada altura do braço, da coluna de [dentro] e da de [fora]; o que falta vem de cima. */
    private fun tons(dentro: Int, fora: Int): Array<IntArray> {
        val p = partes.peito
        var ultimo = (OMBRO until CINTURA).firstNotNullOfOrNull { y -> p[dentro, y].takeIf { it != 0 } ?: p[fora, y].takeIf { it != 0 } } ?: CONTORNO
        return Array(CINTURA - OMBRO) { k ->
            val a = p[dentro, OMBRO + k].takeIf { it != 0 } ?: p[fora, OMBRO + k].takeIf { it != 0 } ?: ultimo
            val b = p[fora, OMBRO + k].takeIf { it != 0 } ?: a
            ultimo = a
            if (luz(a) >= luz(b)) intArrayOf(a, b) else intArrayOf(b, a)
        }
    }

    private fun luz(c: Int) = 3 * Cor.vermelho(c) + 6 * Cor.verde(c) + Cor.azul(c)

    // ---- As medidas de uma pose ------------------------------------------------------------------

    /** Quantos pixels os ombros vão para a frente, a cabeça vai para a frente, e o corpo desce. */
    private fun ombros(p: PoseDaLuta): Int = comSinal(p.inclina, if (abs(p.inclina) < 5.5f) 0 else if (abs(p.inclina) < 14.5f) 1 else if (abs(p.inclina) < 27f) 2 else 3)
    private fun rosto(p: PoseDaLuta): Int = ombros(p) + comSinal(p.inclina, if (abs(p.inclina) > 17f) 1 else 0) + (p.cabeca / 1.6f).roundToInt()
    private fun descida(p: PoseDaLuta): Int = ((p.desce - 1f) / 2.2f).roundToInt().coerceIn(0, 3) + if (p.estica >= 0.05f) -1 else if (p.estica <= -0.05f) 1 else 0

    private fun comSinal(de: Float, n: Int) = if (de < 0f) -n else n

    /** Uma mão: [f] pixels do meio do corpo para a frente, na [linha] do boneco (21 é a sola), com a arma a tantos [graus]. */
    private class Mao(val f: Float, val linha: Float, val graus: Float, val recolhida: Boolean = false)

    private fun linhaDe(y: Float) = if (y >= 0f) 13f + y * 0.47f else 13f + y * 0.75f

    /**
     * A mão da arma. A cabeça do boneco é grande: a mão no alto passa do lado dela, e a arma toda recolhida para trás fica
     * por cima da cabeça, com a mão atrás.
     */
    private fun mao(p: PoseDaLuta): Mao {
        val ty = descida(p)
        val tf = ombros(p)
        var f = 1.25f + (p.maoX - 4f) * (if (p.maoX >= 4f) 0.75f else 0.525f) + tf
        var l = linhaDe(p.maoY) + ty
        var g = p.arma
        if (tipo == TipoDeArma.ARCO || tipo == TipoDeArma.GRIMORIO) return aoLado(f, l, g, tf, ty)
        val w = degrau((-g - 25f) / 25f) * degrau((-p.maoY - 2f) / 4f)
        if (w <= 0f) return aoLado(f, l, g, tf, ty)
        f += (6f + tf - f) * w
        l += (3.4f + ty - l) * w
        g += (max(g, -RECOLHIDA) - g) * w
        return Mao(f, l, g, recolhida = w > 0.5f)
    }

    /** No alto, a mão que está na frente do rosto vai para o lado da cabeça. */
    private fun aoLado(f: Float, l: Float, g: Float, tf: Int, ty: Int): Mao {
        val alto = degrau((11f + ty - l) / 2.5f)
        val lado = if (f >= -1f) max(f, 6.6f + tf) else min(f, -6.6f + tf)
        return Mao(f + (lado - f) * alto, l, g)
    }

    /** A outra mão: na haste, um palmo atrás da primeira; nas outras armas, onde a pose diz. */
    private fun outraMao(p: PoseDaLuta): Mao {
        if (naHaste(p)) {
            val m = mao(p)
            val a = m.graus * PoseDaLuta.GRAU
            // Em pé, as mãos ficam juntas: a de baixo não chega ao chão.
            val palmo = PALMO_EM_PE + (PALMO - PALMO_EM_PE) * sin(a) * sin(a)
            return Mao(m.f - sin(a) * palmo, m.linha + cos(a) * palmo, m.graus)
        }
        val x = p.outraX
        val f = if (x <= 4f) -5f + (x - 4f) * 0.4f else if (x <= 16f) -5f + 15f * degrau((x - 4f) / 12f) else 10f + (x - 16f) * 0.5f
        val tf = ombros(p)
        val ty = descida(p)
        return aoLado(f + tf, linhaDe(p.outraY) + ty, p.outra, tf, ty)
    }

    private fun naHaste(p: PoseDaLuta) = haste && !p.semArma && !p.livre

    private fun degrau(k: Float): Float = k.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }

    /** Um ponto do corpo, em pixels da luta, a partir dos pés: [x] para a frente e [y] para baixo (negativo: para cima). */
    class Ponta(val x: Float, val y: Float)

    /** Onde está a mão da arma nesta pose. */
    fun maoEm(pose: PoseDaLuta): Ponta = mao(pose).let { Ponta(it.f, it.linha - SOLA) }

    /** Onde está o ponto da arma a [parte] do comprimento dela (0 a mão, 1 a ponta). */
    fun pontaEm(pose: PoseDaLuta, parte: Float = 1f): Ponta = pontaDe(mao(pose), parte)

    /** A outra mão, e a ponta do que ela segura (a segunda adaga). */
    fun outraMaoEm(pose: PoseDaLuta): Ponta = outraMao(pose).let { Ponta(it.f, it.linha - SOLA) }
    fun outraPontaEm(pose: PoseDaLuta, parte: Float = 1f): Ponta = pontaDe(outraMao(pose), parte)

    private fun pontaDe(m: Mao, parte: Float): Ponta {
        val a = m.graus * PoseDaLuta.GRAU
        return Ponta(m.f + sin(a) * comprimento * parte, m.linha - SOLA - cos(a) * comprimento * parte)
    }

    // ---- A pose em pixels inteiros ---------------------------------------------------------------

    /** De que lado se vê o corpo: na volta, ele passa por todos. */
    private enum class Vista { FRENTE, PARA_CA, COSTAS }

    /** Onde vai uma mão, e o que ela segura: a direção na tela (de 16), espelhada ou não, e o comprimento em oitavos. */
    private data class Pega(val f: Int, val linha: Int, val direcao: Int, val espelhada: Boolean, val oitavos: Int)

    /** Tudo o que muda no desenho, em pixels inteiros: duas poses com o mesmo posto são o mesmo desenho. */
    private data class Posto(
        val esquerda: Boolean, val vista: Vista, val rostoF: Int, val ombrosF: Int, val desce: Int,
        val peF: Int, val peT: Int, val sobeF: Int, val sobeT: Int, val capa: Int, val onda: Int,
        val mao: Pega, val outra: Pega, val recolhida: Boolean, val solta: Boolean, val corda: Int, val aberto: Boolean,
        val semArma: Boolean, val haste: Boolean, val livre: Boolean, val bola: Int, val deitado: Boolean,
    )

    private fun posto(p: PoseDaLuta, esquerda: Boolean): Posto {
        val rola = p.bola && abs(p.gira) in 30f..330f
        val volta = ((p.volta % 360f) + 360f) % 360f
        val quarto = ((volta + 45f) / 90f).toInt() % 4
        // De costas para o alvo, ele olha para o outro lado da tela.
        val olha = if (quarto == 2) !esquerda else esquerda
        val m = mao(p)
        val o = outraMao(p)
        val solta = !naHaste(p) && !duas && tipo != TipoDeArma.MARTELO && tipo != TipoDeArma.ARCO && p.outraX <= 5f && p.outraY in 7f..13f
        fun peca(m: Mao): Pega {
            val v = volta * PoseDaLuta.GRAU
            val c = cos(v)
            val s = sin(v)
            val a = m.graus * PoseDaLuta.GRAU
            // A arma na tela: a volta leva o que está na frente para perto de quem olha, e depois para longe.
            val dx = sin(a) * c * if (esquerda) -1f else 1f
            val dy = -cos(a) + sin(a) * s * DEITADO
            val f = m.f * c * if (olha == esquerda) 1f else -1f
            return Pega(
                f.roundToInt(), (m.linha + m.f * s * DEITADO).roundToInt(), ArmasDaLuta.direcaoDe(atan2(dx, -dy) / PoseDaLuta.GRAU),
                espelhada = (if (esquerda) -c else c) < 0f, oitavos = (sqrt(dx * dx + dy * dy) * 8f).roundToInt().coerceIn(4, 8),
            )
        }
        return Posto(
            esquerda = olha, vista = if (quarto == 1) Vista.PARA_CA else if (quarto == 3) Vista.COSTAS else Vista.FRENTE,
            rostoF = rosto(p), ombrosF = ombros(p), desce = descida(p),
            peF = (p.peF / PASSADA).roundToInt().coerceIn(-5, 5), peT = (p.peT / PASSADA).roundToInt().coerceIn(-5, 5),
            sobeF = (p.sobeF / 2.2f).roundToInt(), sobeT = (p.sobeT / 2.2f).roundToInt(),
            capa = (p.capa / 9f).roundToInt().coerceIn(-3, 7), onda = if (p.capa > 14f) floor(p.onda / 1.6f).toInt() and 1 else 0,
            mao = peca(m), outra = peca(o), recolhida = m.recolhida && quarto != 1, solta = solta,
            corda = if (tipo == TipoDeArma.ARCO || tipo == TipoDeArma.BESTA) (p.corda * 4f).roundToInt() else 0, aberto = p.aberto >= 0.5f,
            semArma = p.semArma || arma == null, haste = naHaste(p), livre = p.livre,
            bola = if (rola) 1 + ((((p.gira + 45f) / 90f).toInt() % 4) + 4) % 4 else 0, deitado = !p.bola && abs(p.gira) > 45f,
        )
    }

    // ---- O desenho -------------------------------------------------------------------------------

    /** O herói nesta [pose], olhando para a direita ou para a [esquerda], com os pés no ponto certo. */
    fun figura(pose: PoseDaLuta, esquerda: Boolean = false): Figura {
        val chave = posto(pose, esquerda)
        prontas[chave]?.let { return it }
        if (prontas.size >= GUARDADAS) prontas.clear()
        val img = when {
            chave.bola > 0 -> bola(chave)
            chave.vista == Vista.COSTAS -> deCostas(chave)
            else -> deFrente(chave)
        }
        return recortada(if (chave.deitado) deitada(img, chave.esquerda) else img, esquerda).also { prontas[chave] = it }
    }

    /** A coluna da esquerda de um bloco de 2 pixels a [f] pixels do meio do corpo, para a frente. */
    private fun coluna(f: Int, esquerda: Boolean) = if (esquerda) 9 - f else 9 + f

    private fun Imagem.pinta(x: Int, y: Int, cor: Int) {
        val px = x + PES_X - 10
        val py = y + PES_Y - SOLA
        if (cor != 0 && px in 1 until LARGO - 1 && py in 1 until ALTO - 1) this[px, py] = cor
    }

    /** Uma linha de uma parte do boneco, [dx] pixels para o lado e [dy] para baixo. */
    private fun Imagem.linha(de: Imagem, y: Int, dx: Int, dy: Int) {
        for (x in 0 until L) pinta(x + dx, y + dy, de[x, y])
    }

    private fun folha() = Imagem(LARGO, ALTO)

    /** Põe [cima] por cima desta folha. */
    private fun Imagem.sob(cima: Imagem): Imagem {
        for (i in pixels.indices) if (cima.pixels[i] != 0) pixels[i] = cima.pixels[i]
        return this
    }

    private fun contornada(img: Imagem): Imagem = img.also { contornarColorido(it) }

    private fun deFrente(q: Posto): Imagem {
        val s = if (q.esquerda) -1 else 1
        val corpo = folha()
        capa(corpo, q, s)
        pernas(corpo, q, s)
        // Cada braço vai na mão que está do lado dele.
        val trocadas = q.outra.f > q.mao.f && !q.solta
        val direita = if (trocadas) q.outra else q.mao
        val esquerda = if (trocadas) q.mao else q.outra
        // Na haste erguida, o braço de trás taparia o rosto: ele fica caído, e quem segura é o da frente.
        val caido = q.solta || q.haste && (q.recolhida || esquerda.linha < 13 + q.desce)
        val outroNaFrente = !caido && !q.recolhida && esquerda.f > -4
        val tonsF = if (q.esquerda) tonsE else tonsD
        val tonsT = if (q.esquerda) tonsD else tonsE
        if (caido) {
            for (y in OMBRO until CINTURA) for (x in 0 until L) if ((x < MEIO) != q.esquerda) corpo.pinta(x + s * q.ombrosF, y + q.desce, braco[x, y])
        } else if (!outroNaFrente) {
            braco(corpo, tonsT, -5 + q.ombrosF, 14 + q.desce, esquerda, q.esquerda)
        }
        for (y in PESCOCO until CINTURA) corpo.linha(tronco, y, s * if (y < 16) q.ombrosF else metade(q.ombrosF), q.desce)
        if (q.recolhida) braco(corpo, tonsF, 5 + q.ombrosF, 14 + q.desce, direita, q.esquerda)
        cabeca(corpo, cabeca, q, s, if (q.vista == Vista.PARA_CA) 0 else s)
        val daMao = if (q.semArma || tipo == TipoDeArma.ARCO || tipo == TipoDeArma.GRIMORIO) null else empunhada(q.mao, q)
        if (q.recolhida) {
            val base = if (daMao == null) folha() else contornada(daMao)
            return comOOutro(base.sob(contornada(corpo)), q)
        }
        val base = contornada(corpo.copia())
        if (daMao != null) base.sob(contornada(daMao))
        val bracos = folha()
        if (outroNaFrente) braco(bracos, tonsT, -5 + q.ombrosF, 14 + q.desce, esquerda, q.esquerda)
        braco(bracos, tonsF, 5 + q.ombrosF, 14 + q.desce, direita, q.esquerda)
        base.sob(aparada(bracos, corpo, daMao))
        return comOOutro(base, q)
    }

    private fun Imagem.copia() = Imagem(largura, altura).also { pixels.copyInto(it.pixels) }

    private fun metade(n: Int) = if (n >= 0) (n + 1) / 2 else -((1 - n) / 2)

    /** Os braços com contorno: por cima do corpo, só do lado da sombra; por cima da arma, nenhum. */
    private fun aparada(bracos: Imagem, corpo: Imagem, arma: Imagem?): Imagem {
        val com = contornada(bracos.copia())
        for (y in 1 until ALTO) for (x in 1 until LARGO) {
            val i = y * LARGO + x
            if (com.pixels[i] == 0 || bracos.pixels[i] != 0) continue
            val naSombra = bracos.pixels[i - 1] != 0 || bracos.pixels[i - LARGO] != 0
            if (corpo.pixels[i] != 0 && !naSombra || arma != null && arma.pixels[i] != 0) com.pixels[i] = 0
        }
        return com
    }

    /** A capa, por trás de tudo: cada linha escorrega para trás, mais embaixo, e a barra sobe com o vento. */
    private fun capa(img: Imagem, q: Posto, s: Int) {
        val c = partes.capa ?: return
        for (y in PESCOCO until A) {
            val k = (y - PESCOCO) / 7f
            val dx = -s * (q.capa * k).roundToInt() + if (y < 16) s * q.ombrosF else 0
            img.linha(c, y, dx, q.desce.coerceAtMost(2) - (abs(q.capa) * k * k * 0.35f).roundToInt() - if (y > 17) q.onda else 0)
        }
    }

    /** As pernas: a bota anda o passo inteiro, a canela metade e a cintura quase nada. */
    private fun pernas(img: Imagem, q: Posto, s: Int) {
        val frente = if (q.esquerda) pernaE else pernaD
        val tras = if (q.esquerda) pernaD else pernaE
        for (k in 0..1) {
            val perna = if (k == 0) tras else frente
            val passo = if (k == 0) q.peT else q.peF
            val sobe = if (k == 0) q.sobeT else q.sobeF
            if (q.desce < 0) for (x in 0 until L) img.pinta(x, 17, perna[x, 18])
            for (y in CINTURA until A) {
                val anda = when (y) { 18 -> 0.25f; 19 -> 0.6f; else -> 1f }
                img.linha(perna, y, s * (passo * anda).roundToInt(), if (y > 18) -sobe else 0)
            }
        }
        if (!saia) return
        for (y in 18..20) {
            val py = y + PES_Y - SOLA
            val xs = (PES_X - 14..PES_X + 14).filter { img[it, py] != 0 }
            if (xs.isNotEmpty()) for (x in xs.first()..xs.last()) if (img[x, py] == 0) img[x, py] = partes.peito[9, 19]
        }
    }

    /** A cabeça: ela não muda de forma, só anda. [olha] vira o rosto um pixel para o lado, por dentro do recorte. */
    private fun cabeca(img: Imagem, de: Imagem, q: Posto, s: Int, olha: Int) {
        for (y in 0 until A) {
            var x0 = L
            var x1 = -1
            if (olha != 0 && y in 4 until PESCOCO) for (x in 0 until L) if (de[x, y] != 0) {
                x0 = min(x0, x)
                x1 = x
            }
            val vira = x1 - x0 >= 7
            // O cabelo comprido fica um pouco para trás quando ele avança.
            val atraso = if (y > PESCOCO && q.capa >= 4) -s else 0
            for (x in 0 until L) {
                val c = if (vira && x in x0 + 2..x1 - 2 && de[x - olha, y] != 0) de[x - olha, y] else de[x, y]
                img.pinta(x + s * q.rostoF + atraso, y + q.desce, c)
            }
        }
    }

    /** Um braço: blocos de 2×2 do ombro até a mão, nos tons do ombro, da manga, do punho e da mão. */
    private fun braco(img: Imagem, tons: Array<IntArray>, f0: Int, y0: Int, ate: Pega, esquerda: Boolean) {
        val n = max(1, max(abs(ate.f - f0), abs(ate.linha - y0)))
        for (i in 0..n) {
            val t = i / n.toFloat()
            val f = floor(f0 + (ate.f - f0) * t + 0.5f).toInt()
            val y = floor(y0 + (ate.linha - y0) * t + 0.5f).toInt()
            mao(img, tons[if (i == n) 3 else if (t < 0.34f) 0 else if (t < 0.67f) 1 else 2], f, y, esquerda)
        }
    }

    /** Um bloco de 2×2: o claro do lado da luz. */
    private fun mao(img: Imagem, tons: IntArray, f: Int, y: Int, esquerda: Boolean) {
        val x = coluna(f, esquerda)
        for (j in 0..1) {
            img.pinta(x, y + j, tons[0])
            img.pinta(x + 1, y + j, tons[1])
        }
    }

    /** A arma na mão, na folha do corpo, sem contorno. */
    private fun empunhada(m: Pega, q: Posto): Imagem? {
        val e = empunhada ?: return null
        return folha().also { por(it, ArmasDaLuta.tracar(e.arma, m.direcao, m.espelhada, m.oitavos / 8f, q.corda / 4f, e.dragao, e.tier), m, q.esquerda) }
    }

    /** Cola na folha um desenho que tem a mão no meio. */
    private fun por(img: Imagem, de: Imagem, m: Pega, esquerda: Boolean) {
        val x0 = coluna(m.f, esquerda) + (if (esquerda) 0 else 1) - de.largura / 2
        for (y in 0 until de.altura) for (x in 0 until de.largura) img.pinta(x0 + x, m.linha + y - de.altura / 2, de[x, y])
    }

    private fun colado(s: Sprite, m: Pega, esquerda: Boolean, dx: Int = 0, dy: Int = 0) = contornada(folha().also { img ->
        val x0 = coluna(m.f, esquerda) + (if (esquerda) -dx else 1 + dx) - s.largura / 2
        for (y in 0 until s.altura) for (x in 0 until s.largura) img.pinta(x0 + x, m.linha + dy + y - s.altura / 2, s[x, y])
    })

    /** O que cada família tem de próprio: o escudo, a segunda adaga, o arco com a corda, o livro. */
    private fun comOOutro(base: Imagem, q: Posto): Imagem {
        val a = arma ?: return base
        if (q.semArma) return base
        val tonsF = if (q.esquerda) tonsE else tonsD
        val tonsT = if (q.esquerda) tonsD else tonsE
        when (a.tipo) {
            // Com a outra mão ocupada (a poção), o escudo vai para as costas.
            TipoDeArma.MARTELO -> ArmasDaLuta.escudo(a)?.let {
                if (q.livre) return colado(it, q.outra.copy(f = q.ombrosF - 4, linha = 16 + q.desce), q.esquerda).sob(base)
                base.sob(colado(it, q.outra, q.esquerda))
            }
            TipoDeArma.ADAGAS -> {
                empunhada(q.outra, q)?.let { base.sob(contornada(it)) }
                mao(base, tonsT[3], q.outra.f, q.outra.linha, q.esquerda)
                mao(base, tonsF[3], q.mao.f, q.mao.linha, q.esquerda)
            }
            TipoDeArma.ARCO -> {
                empunhada(q.outra.copy(direcao = q.mao.direcao, espelhada = q.mao.espelhada), q)?.let { base.sob(contornada(it)) }
                if (q.corda > 0) corda(base, a, q)
                mao(base, tonsF[3], q.outra.f, q.outra.linha, q.esquerda)
                if (q.corda > 0) mao(base, tonsT[3], q.mao.f, q.mao.linha, q.esquerda)
            }
            TipoDeArma.BESTA -> mao(base, tonsF[3], max(q.mao.f, q.outra.f), if (q.outra.f > q.mao.f) q.outra.linha else q.mao.linha, q.esquerda)
            TipoDeArma.GRIMORIO -> if (q.aberto) livroAberto(base, a, q) else base.sob(colado(ArmasDaLuta.livro(a), q.mao, q.esquerda, 1, -1))
            else -> Unit
        }
        return base
    }

    /** A corda puxada: das pontas do arco até a mão que puxa, e a flecha dela até um pouco além do arco. */
    private fun corda(img: Imagem, a: Arma, q: Posto) {
        val x = coluna(q.outra.f, q.esquerda) + if (q.esquerda) 0 else 1
        val mx = coluna(q.mao.f, q.esquerda) + if (q.esquerda) 0 else 1
        val v = ArmasDaLuta.curvaDoArco(a, ArmasDaLuta.MEIO_ARCO)
        for (u in listOf(-ArmasDaLuta.MEIO_ARCO, ArmasDaLuta.MEIO_ARCO)) {
            val (dx, dy) = ArmasDaLuta.lugar(q.mao.direcao, q.mao.espelhada, u, v)
            risco(img, x + dx.roundToInt(), q.outra.linha + dy.roundToInt(), mx, q.mao.linha, ArmasDaLuta.corDaCorda(a))
        }
        val vx = (x - mx).toFloat()
        val vy = (q.outra.linha - q.mao.linha).toFloat()
        val d = max(1f, sqrt(vx * vx + vy * vy))
        val fx = x + (vx / d * 4f).roundToInt()
        val fy = q.outra.linha + (vy / d * 4f).roundToInt()
        risco(img, mx, q.mao.linha, fx, fy, Paleta.MADEIRA2)
        risco(img, fx, fy, fx + (vx / d * 1.6f).roundToInt(), fy + (vy / d * 1.6f).roundToInt(), Paleta.BRANCO)
    }

    private fun risco(img: Imagem, x0: Int, y0: Int, x1: Int, y1: Int, cor: Int) {
        val n = max(1, max(abs(x1 - x0), abs(y1 - y0)))
        for (i in 0..n) img.pinta(x0 + ((x1 - x0) * i / n.toFloat()).roundToInt(), y0 + ((y1 - y0) * i / n.toFloat()).roundToInt(), cor)
    }

    /** O livro aberto na mão: as duas páginas claras, que sobem para as beiras, e a capa por fora, na cor dele. */
    private fun livroAberto(base: Imagem, a: Arma, q: Posto) {
        val (escura, clara) = ArmasDaLuta.capaDoLivro(a)
        val img = folha()
        val x = coluna(q.mao.f, q.esquerda) + 1
        for (dy in -4..2) for (dx in -5..5) {
            val y = q.mao.linha - 1 + dy - abs(dx) / 3
            img.pinta(x + dx, y, when {
                dy == 2 -> escura
                abs(dx) == 5 || dx == 0 && dy > -4 -> clara
                dx == 0 -> 0
                (dy == -2 || dy == 0) && abs(dx) in 2..3 -> PAGINA_ESCRITA
                dx < 0 -> PAGINA_CLARA
                else -> PAGINA
            })
        }
        base.sob(contornada(img))
    }

    /** O corpo visto de trás, no meio de uma volta: a capa cobre as costas, e a arma passa do outro lado dele. */
    private fun deCostas(q: Posto): Imagem {
        val s = if (q.esquerda) -1 else 1
        val corpo = folha()
        pernas(corpo, q, s)
        for (y in PESCOCO until CINTURA) corpo.linha(partes.peito, y, s * if (y < 16) q.ombrosF else 0, q.desce)
        cabeca(corpo, nuca, q, s, 0)
        partes.capa?.let { c -> for (y in PESCOCO until A) corpo.linha(c, y, if (y < 16) s * q.ombrosF else 0, q.desce.coerceAtMost(1) - if (y > 17) q.onda else 0) }
        val atras = folha()
        val lado = if (q.mao.f < 0) -1 else 1
        val daMao = if (q.semArma || tipo == TipoDeArma.GRIMORIO) null else empunhada(q.mao, q)
        if (daMao != null) atras.sob(contornada(daMao))
        val b = folha()
        braco(b, if ((lado > 0) != q.esquerda) tonsD else tonsE, 5 * lado + q.ombrosF, 14 + q.desce, q.mao, q.esquerda)
        return atras.sob(contornada(b)).sob(contornada(corpo))
    }

    /** Encolhido para rolar: a cabeça, a capa em volta e as botas, em quartos de volta exatos. */
    private fun bola(q: Posto): Imagem {
        val o = Imagem(BOLA, BOLA)
        val c = partes.capa
        val clara = c?.get(5, 15)?.takeIf { it != 0 } ?: partes.peito[8, 15].takeIf { it != 0 } ?: tonsE[1][0]
        val escura = c?.get(5, 18)?.takeIf { it != 0 } ?: partes.peito[8, 17].takeIf { it != 0 } ?: tonsE[1][1]
        for (y in 0 until BOLA) for (x in 0 until BOLA) {
            val d = (x - 7) * (x - 7) + (y - 7) * (y - 7)
            if (d <= 36) o[x, y] = if (d <= 26) clara else escura
        }
        for (y in 0..10) for (x in 0..11) {
            val cor = cabeca[x + 4, y + 2]
            if (cor != 0 && (x - 5) * (x - 5) + (y - 6) * (y - 6) <= 40) o[x + 2, y + 1] = cor
        }
        for (y in 0..1) for (x in 0..9) if (partes.botas[x + 5, y + 20] != 0) o[x + 3, y + 12] = partes.botas[x + 5, y + 20]
        val k = if (q.esquerda) (4 - (q.bola - 1)) % 4 else q.bola - 1
        val img = folha()
        for (y in 0 until BOLA) for (x in 0 until BOLA) {
            val (ox, oy) = when (k) {
                0 -> x to y
                1 -> y to BOLA - 1 - x
                2 -> BOLA - 1 - x to BOLA - 1 - y
                else -> BOLA - 1 - y to x
            }
            if (o[ox, oy] != 0) img[PES_X - 7 + x, PES_Y - BOLA + 1 + y] = o[ox, oy]
        }
        return contornada(img)
    }

    /** Caído de lado: o corpo inteiro num quarto de volta exato, encostado no chão. */
    private fun deitada(de: Imagem, esquerda: Boolean): Imagem {
        val img = folha()
        var baixo = 0
        val meio = PES_Y - 9
        fun cada(faz: (Int, Int, Int) -> Unit) {
            for (y in 0 until ALTO) for (x in 0 until LARGO) if (de[x, y] != 0) {
                val dx = if (esquerda) y - meio else meio - y
                val dy = if (esquerda) PES_X - x else x - PES_X
                faz(PES_X + dx, meio + dy, de[x, y])
            }
        }
        cada { _, y, _ -> baixo = max(baixo, y) }
        cada { x, y, cor -> if (img.dentro(x, y + PES_Y - baixo)) img[x, y + PES_Y - baixo] = cor }
        return img
    }

    /** Corta a folha em volta do desenho e guarda onde ficam os pés. */
    private fun recortada(img: Imagem, esquerda: Boolean): Figura {
        var x0 = LARGO
        var y0 = ALTO
        var x1 = 0
        var y1 = 0
        for (y in 0 until ALTO) for (x in 0 until LARGO) {
            if (img.pixels[y * LARGO + x] == 0) continue
            x0 = min(x0, x)
            y0 = min(y0, y)
            x1 = max(x1, x)
            y1 = max(y1, y)
        }
        val recorte = Sprite.desenhar(x1 - x0 + 1, y1 - y0 + 1) { imagem(img, -x0, -y0) }
        return Figura(recorte, PES_X - x0, PES_Y - y0, olhaParaEsquerda = esquerda)
    }

    private val giradas = HashMap<Int, Figura>()

    /** A arma sozinha, a tantos [graus], com contorno e a mão no ponto dos pés da figura: a que voa quando ele a joga. */
    fun armaSolta(graus: Float, esquerda: Boolean = false): Figura? {
        val e = empunhada ?: return null
        val k = ArmasDaLuta.direcaoDe(graus)
        return giradas.getOrPut(if (esquerda) k + 16 else k) {
            val img = contornada(ArmasDaLuta.tracar(e.arma, k, esquerda, dragao = e.dragao, tier = e.tier))
            // O meio da arma fica no meio da volta, e não a mão.
            val meio = comprimento * 0.4f
            Figura(Sprite.de(img), ArmasDaLuta.MEIO + (ArmasDaLuta.seno(k) * meio).roundToInt(), ArmasDaLuta.MEIO - (ArmasDaLuta.cosseno(k) * meio).roundToInt(), esquerda)
        }
    }

    companion object {
        private const val L = DesenhosDoMapa.LARGURA
        private const val A = DesenhosDoMapa.ALTURA

        /** As linhas do boneco: a sola, a cintura, os ombros e o pescoço; e a coluna do meio. */
        private const val SOLA = 21
        private const val CINTURA = 18
        private const val OMBRO = 14
        private const val PESCOCO = 13
        private const val MEIO = 10

        /** A folha em que o corpo é montado, e os pés nela. */
        private const val LARGO = 112
        private const val ALTO = 88
        private const val PES_X = 56
        private const val PES_Y = 60

        /** A distância entre as duas mãos na haste (deitada e em pé), e quanto a pose afasta os pés para cada pixel do boneco. */
        private const val PALMO = 5.2f
        private const val PALMO_EM_PE = 2.8f
        private const val PASSADA = 2.6f

        /** Recolhida atrás da cabeça, a arma aponta no máximo tantos graus para trás. */
        private const val RECOLHIDA = 62f

        /** Quanto a volta achata: o que está na frente desce na tela, e o que está atrás sobe. */
        private const val DEITADO = 0.4f

        private const val BOLA = 15
        private const val GUARDADAS = 320

        private val CONTORNO = Cor.rgb(0x1A1420)
        private val PAGINA = Cor.rgb(0xE4D8BC)
        private val PAGINA_CLARA = Cor.rgb(0xF8F0DC)
        private val PAGINA_ESCRITA = Cor.rgb(0xB8A88C)
    }
}
