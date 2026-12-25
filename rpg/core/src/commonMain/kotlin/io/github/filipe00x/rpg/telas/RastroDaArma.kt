package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.CorpoDaLuta
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * O rastro que a arma deixa no ar: a faixa por onde a lâmina passou nos últimos quadros, da parte de dentro até a ponta.
 * Perto da lâmina ele é largo e branco; para trás, afina na direção da ponta, ganha a cor da arma e some. Como ele sai do
 * caminho de verdade da arma, cada golpe tem o seu desenho, e a arma e o rastro nunca se separam.
 */
internal class RastroDaArma(private val corpo: CorpoDaLuta) {
    private val cores = IntArray(L * A)

    /**
     * Desenha o rastro com os pés do herói em ([x], [y]). [poseEm] dá a pose de cada instante do movimento, e [quadro] é o
     * de agora; só conta o que foi feito entre os quadros [inicio] e [fim]. O rastro passa [alem] pixels da ponta da arma
     * (o alcance de verdade do golpe). Com [atras], só a parte da volta que passa por trás do herói; com false, a da frente.
     * No [giro], só vale o que ele fez já rodando, e o anel é fino e transparente: o herói continua à vista dentro dele.
     */
    fun desenhar(
        p: Pincel, x: Int, y: Int, esquerda: Boolean, cor1: Int, cor2: Int, quadro: Float, inicio: Float, fim: Float,
        alem: Float, atras: Boolean, segunda: Boolean = false, giro: Boolean = false, duracao: Float = DURACAO, poseEm: (Float) -> PoseDaLuta,
    ) {
        cores.fill(0)
        tintas(cor1, cor2)
        dentro = if (giro) DENTRO_DO_GIRO else DENTRO
        cheio = if (giro) 0.8f else 1f
        var algum = false
        var antes: Pedaco? = null
        var j = 0
        while (j * PASSO <= duracao) {
            val q = quadro - j * PASSO
            if (q < inicio - PASSO) break
            j++
            if (q > fim) continue
            val pose = poseEm(q)
            if (giro && pose.volta < COMECO_DO_GIRO) break
            val agora = pedaco(pose, alem, segunda)
            val novo = antes
            antes = agora
            if (novo == null) continue
            val andou = max(abs(novo.px - agora.px), abs(novo.py - agora.py))
            if (andou < 0.7f) continue
            if ((novo.fundo + agora.fundo < 0f) != atras) continue
            algum = true
            faixa(novo, agora, (quadro - q - PASSO) / duracao, PASSO / duracao, andou)
        }
        if (!algum) return
        val s = if (esquerda) -1 else 1
        for (yy in 0 until A) for (xx in 0 until L) {
            val c = cores[yy * L + xx]
            if (c != 0) p.ponto(x + s * (xx - MEIO), y + yy - CHAO, c)
        }
    }

    // As tintas do rastro de agora: o fio (a borda de fora e a frente), o corpo e o miolo.
    private var fio = 0
    private var corpoDoRastro = 0
    private var miolo = 0
    private var dentro = DENTRO
    private var cheio = 1f

    /** As cores da arma viram as do rastro: o aço limpo fica azulado, e a obsidiana, preta com o fio aceso. */
    private fun tintas(cor1: Int, cor2: Int) {
        when {
            luzDa(cor1) < 0.25f -> {
                fio = Cor.misturar(cor2, Paleta.BRANCO, 0.45f)
                corpoDoRastro = cor2
                miolo = cor1
            }
            else -> {
                fio = Cor.misturar(cor1, Paleta.BRANCO, 0.75f)
                corpoDoRastro = if (cinza(cor1)) ACO_CLARO else cor1
                miolo = if (cinza(cor2)) ACO else cor2
            }
        }
    }

    private fun luzDa(c: Int) = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 2550f

    /** Se a cor é de metal limpo (branca, prata), sem cor própria. */
    private fun cinza(c: Int): Boolean {
        val m = maxOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c))
        return m > 170 && m - minOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c)) < 40
    }

    /** A arma num instante: a parte de dentro da lâmina, a ponta e se ela passa por trás do herói (fundo negativo). */
    private class Pedaco(val dx: Float, val dy: Float, val px: Float, val py: Float, val fundo: Float)

    private fun pedaco(pose: PoseDaLuta, alem: Float, segunda: Boolean): Pedaco {
        val dentro = if (segunda) corpo.outraPontaEm(pose, dentro) else corpo.pontaEm(pose, dentro)
        val ponta = if (segunda) corpo.outraPontaEm(pose) else corpo.pontaEm(pose)
        val vx = ponta.x - dentro.x
        val vy = ponta.y - dentro.y
        val n = max(0.1f, sqrt(vx * vx + vy * vy))
        val tx = ponta.x + vx / n * alem
        val ty = ponta.y + vy / n * alem
        // Na volta, o que estava na frente vai para o fundo da tela e volta: um anel deitado em volta do herói.
        val v = pose.volta * PoseDaLuta.GRAU
        val c = cos(v)
        val f = sin(v)
        return Pedaco(
            pose.avanca + dentro.x * c, dentro.y - pose.pulo + dentro.x * f * DEITADO,
            pose.avanca + tx * c, ty - pose.pulo + tx * f * DEITADO, f,
        )
    }

    /** A faixa entre dois instantes, com a [idade] do mais novo e quanto ela cresce até o outro. */
    private fun faixa(a: Pedaco, b: Pedaco, idade: Float, cresce: Float, andou: Float) {
        val n = ceil(andou * 1.5f).toInt().coerceIn(1, 60)
        val m = ceil(max(abs(a.px - a.dx), abs(a.py - a.dy)) * 1.5f).toInt().coerceIn(2, 60)
        for (i in 0..n) {
            val u = i / n.toFloat()
            val velho = idade + cresce * u
            if (velho >= 1f) break
            val some = (if (velho < 0.3f) 1f else 1f - (velho - 0.3f) / 0.7f) * cheio
            val dx = a.dx + (b.dx - a.dx) * u
            val dy = a.dy + (b.dy - a.dy) * u
            val px = a.px + (b.px - a.px) * u
            val py = a.py + (b.py - a.py) * u
            val desde = (velho * velho * 0.9f * m).toInt()
            for (k in desde..m) {
                val v = k / m.toFloat()
                val xx = floor(dx + (px - dx) * v).toInt() + MEIO
                val yy = floor(dy + (py - dy) * v).toInt() + CHAO
                if (xx !in 0 until L || yy !in 0 until A) continue
                val cor: Int
                val forca: Int
                when {
                    // O fio: a frente da lâmina e a borda de fora.
                    v > 0.86f || velho < 0.07f -> {
                        cor = fio
                        forca = 250
                    }
                    v > 0.5f || velho < 0.16f -> {
                        cor = corpoDoRastro
                        forca = 205
                    }
                    else -> {
                        cor = miolo
                        forca = 125
                    }
                }
                val onde = yy * L + xx
                val alfa = (forca * some).toInt()
                if (cores[onde] ushr 24 < alfa) cores[onde] = Cor.comAlfa(cor, alfa)
            }
        }
    }

    companion object {
        /** A folha em que o rastro é montado, e os pés do herói nela. */
        private const val L = 160
        private const val A = 128
        private const val MEIO = 80
        private const val CHAO = 86

        /** De quanto em quanto do quadro ele olha para trás, e quantos quadros o rastro dura. */
        private const val PASSO = 0.25f
        const val DURACAO = 6f

        /** O rastro começa nesta parte da lâmina; o anel da volta é mais fino e achatado, e só vale com ele já rodando. */
        private const val DENTRO = 0.3f
        private const val DENTRO_DO_GIRO = 0.55f
        private const val DEITADO = 0.4f
        private const val COMECO_DO_GIRO = 60f

        private val ACO_CLARO = Cor.rgb(0xA4C8F8)
        private val ACO = Cor.rgb(0x5488DC)
    }
}
