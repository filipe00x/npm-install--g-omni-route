package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.CorpoDaLuta
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.PoseDaLuta
import io.github.filipe00x.rpg.combate.AtaqueDaArma
import io.github.filipe00x.rpg.combate.FamiliaDeArma
import io.github.filipe00x.rpg.combate.Propriedade
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Os três tons do golpe de uma arma, do claro ao escuro: os mesmos em que ela é desenhada, sem brilho nem transparência. */
internal class TonsDoGolpe(val claro: Int, val meio: Int, val escuro: Int) {
    companion object {
        private val ACO = TonsDoGolpe(Cor.rgb(0xE8F0FA), Cor.rgb(0x9CB8E0), Cor.rgb(0x5C70A0))

        /** Das cores do ataque: o metal limpo dá o azul do aço; a obsidiana, o fogo que corre nela. */
        fun de(cor1: Int, cor2: Int): TonsDoGolpe = when {
            luz(cor1) < 0.25f -> TonsDoGolpe(Cor.misturar(cor2, Paleta.BRANCO, 0.5f), cor2, cor1)
            cinza(cor1) -> if (cinza(cor2)) ACO else TonsDoGolpe(ACO.claro, Cor.misturar(ACO.meio, cor2, 0.4f), cor2)
            else -> TonsDoGolpe(Cor.misturar(cor1, Paleta.BRANCO, 0.6f), cor1, if (luz(cor2) < luz(cor1)) cor2 else Cor.misturar(cor1, Paleta.CONTORNO, 0.35f))
        }

        private fun luz(c: Int) = (Cor.vermelho(c) * 3 + Cor.verde(c) * 6 + Cor.azul(c)) / 2550f

        /** Se a cor é de metal limpo (branca, prata), sem cor própria. */
        private fun cinza(c: Int): Boolean {
            val m = maxOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c))
            return m > 170 && m - minOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c)) < 48
        }
    }
}

/** Se o golpe desta arma tem luz própria (a magia e os elementos): só eles brilham; o aço, não. */
internal val AtaqueDaArma.acende: Boolean
    get() = familia == FamiliaDeArma.CAJADO || familia == FamiliaDeArma.CETRO || familia == FamiliaDeArma.GRIMORIO ||
        propriedades.any { it == Propriedade.QUEIMAR || it == Propriedade.CHOQUE || it == Propriedade.LUZ || it == Propriedade.FRIO }

/**
 * O rastro que a arma deixa no ar: uma meia-lua chapada em três tons da própria arma, fina nas pontas e com poucos pixels
 * no meio, da direção em que ela estava no preparo até a do contato. Aparece inteira no golpe, no instante seguinte só
 * resta a metade da frente, e depois uns fiapos. Ela nunca cobre o herói: o arco é maior que o corpo.
 */
internal class RastroDaArma(private val corpo: CorpoDaLuta) {
    /**
     * O corte com os pés do herói em ([x], [y]), a [idade] quadros do contato: vai da ponta da arma na pose do [preparo] até
     * a da pose do [contato], com [grosso] pixels no meio. [segunda] é a adaga da outra mão; no [curto], só o fim dele.
     */
    fun corte(
        p: Pincel, x: Int, y: Int, esquerda: Boolean, tons: TonsDoGolpe, idade: Float, preparo: PoseDaLuta, contato: PoseDaLuta, grosso: Int,
        segunda: Boolean = false, curto: Boolean = false,
    ) {
        val fase = faseDe(idade) ?: return
        val de = if (segunda) corpo.outraPontaEm(preparo) else corpo.pontaEm(preparo)
        val ate = if (segunda) corpo.outraPontaEm(contato) else corpo.pontaEm(contato)
        val a1 = anguloDe(ate)
        var a0 = anguloDe(de)
        val s = if (esquerda) -1 else 1
        // A cauda começa um pouco antes de onde a arma estava, sem passar por trás nem por baixo do corpo.
        a0 = if (a1 > a0) max(a0 - 26f, -62f) else min(a0 + 26f, 170f)
        if (curto) a0 = if (a1 > a0) max(a0, a1 - 90f) else min(a0, a1 + 90f)
        if (abs(a1 - a0) < 20f) return
        val dx = ate.x - PEITO_X
        val dy = ate.y - PEITO_Y
        val r = (sqrt(dx * dx + dy * dy) + 1.5f).coerceIn(13f, 30f)
        arco(p, x + s * (PEITO_X + contato.avanca), y + PEITO_Y - contato.pulo, r, r * 0.9f, a0, a1, s, tons, grosso, fase)
    }

    /** O ângulo de um ponto em volta do peito, em graus: 0 para cima, 90 para a frente, até 270; o corte passa sempre pela frente. */
    private fun anguloDe(a: CorpoDaLuta.Ponta): Float {
        val g = atan2(a.x - PEITO_X, -(a.y - PEITO_Y)) * 180f / PI_F
        return if (g < -90f) g + 360f else g
    }

    /**
     * O anel de uma volta, deitado em roda do herói: um pedaço que acompanha a arma do quadro [inicio] ao [fim]. [atras]
     * desenha só a metade que passa por trás dele. Se [some], ele ainda se desfaz depois do fim.
     */
    fun volta(p: Pincel, x: Int, y: Int, esquerda: Boolean, tons: TonsDoGolpe, quadro: Float, inicio: Float, fim: Float, atras: Boolean, some: Boolean, poseEm: (Float) -> PoseDaLuta) {
        if (quadro < inicio || quadro > fim && !some) return
        val fase = if (quadro <= fim) 0 else (faseDe(quadro - fim + 1f) ?: return)
        val pose = poseEm(min(quadro, fim))
        val alcance = (corpo.pontaEm(poseEm(inicio)).x - 0.5f).coerceIn(14f, 26f)
        val s = if (esquerda) -1 else 1
        // Na elipse deitada, 90 graus é a frente dele, e 180 é o lado de quem olha.
        val a1 = pose.volta + 108f
        arco(p, x + s * pose.avanca, y - pose.pulo - 5.5f, alcance, alcance * DEITADO, a1 - 104f, a1, s, tons, 3, fase, if (atras) -1 else 1)
    }

    /**
     * A estocada: dois fios de ar que correm do lado da haste, da [mao] até a [ponta], e a ponta de luz que passa [alem]
     * pixels dela. A arma continua à vista no meio.
     */
    fun estocada(p: Pincel, mao: Pair<Int, Int>, ponta: Pair<Int, Int>, tons: TonsDoGolpe, idade: Float, alem: Float) {
        val fase = faseDe(idade) ?: return
        val vx = (ponta.first - mao.first).toFloat()
        val vy = (ponta.second - mao.second).toFloat()
        val c = max(1f, sqrt(vx * vx + vy * vy))
        val ux = vx / c
        val uy = vy / c
        lente(p, ponta.first - ux * 2f, ponta.second - uy * 2f, ponta.first + ux * alem, ponta.second + uy * alem, tons, idade)
        if (fase == 2) return
        for (i in 2..c.toInt()) for (l in intArrayOf(-1, 1)) {
            val t = i / c
            // Eles se fecham para a ponta, e quebram num lugar de cada lado.
            if (fase == 1 && t < 0.55f || abs(t - if (l < 0) 0.5f else 0.36f) < 0.07f) continue
            val abre = 4f - 1.6f * t
            p.ponto((mao.first + ux * i - uy * abre * l).roundToInt(), (mao.second + uy * i + ux * abre * l).roundToInt(), if (l * ux < 0f) tons.claro else tons.meio)
        }
    }

    companion object {
        /** O peito, de onde saem os braços: o centro de todo corte, a partir dos pés. */
        private const val PEITO_X = 2.5f
        private const val PEITO_Y = -9f
        private const val DEITADO = 0.43f
        private const val PI_F = PI.toFloat()

        /** Em que desenho o rastro está, a tantos quadros do contato: inteiro, a metade da frente, os fiapos, ou nenhum. */
        private fun faseDe(q: Float): Int? = if (q < -0.6f) null else if (q < 2f) 0 else if (q < 3f) 1 else if (q < 5f) 2 else null

        /** Um risco de luz que nasce fino, engrossa até 3 pixels e fecha em ponta. */
        fun lente(p: Pincel, x0: Float, y0: Float, x1: Float, y1: Float, tons: TonsDoGolpe, idade: Float) {
            val fase = faseDe(idade) ?: return
            val vx = x1 - x0
            val vy = y1 - y0
            val n = max(1, max(abs(vx), abs(vy)).roundToInt())
            val deitada = abs(vx) >= abs(vy)
            for (i in 0..n) {
                val t = i / n.toFloat()
                if (fase == 1 && t < 0.4f || fase == 2 && (t < 0.5f || i % 4 > 1)) continue
                val px = (x0 + vx * t).roundToInt()
                val py = (y0 + vy * t).roundToInt()
                val grossa = fase == 0 && t in 0.12f..0.62f
                if (grossa) for (l in intArrayOf(-1, 1)) p.ponto(if (deitada) px else px + l, if (deitada) py + l else py, if (l < 0) tons.claro else tons.meio)
                p.ponto(px, py, if (fase == 2) tons.meio else if (grossa) Paleta.BRANCO else tons.claro)
            }
        }

        /** Uma meia-lua que voa no rumo ([dx], [dy]) com a frente em ([x], [y]): grossa no meio, fina nas pontas, com o fio claro na frente. */
        fun lua(p: Pincel, x: Float, y: Float, dx: Float, dy: Float, raio: Float, grosso: Float, tons: TonsDoGolpe) {
            val cx = x - dx * raio
            val cy = y - dy * raio
            for (py in (cy - raio).toInt() - 1..(cy + raio).toInt() + 1) for (px in (cx - raio).toInt() - 1..(cx + raio).toInt() + 1) {
                val vx = px - cx
                val vy = py - cy
                val d = sqrt(vx * vx + vy * vy)
                val fundo = raio - d
                if (fundo < -0.5f || fundo > grosso) continue
                val frente = (vx * dx + vy * dy) / max(0.1f, d)
                if (frente < 0.2f) continue
                val largura = max(1f, grosso * ((frente - 0.2f) / 0.8f).pow(0.7f))
                if (fundo > largura - 0.4f) continue
                val f = (fundo + 0.4f) / largura
                p.ponto(px, py, if (f < 0.45f) tons.claro else if (f < 0.8f) tons.meio else tons.escuro)
            }
        }

        /**
         * A meia-lua em si, em volta de ([cx], [cy]), do ângulo [a0] (a cauda) ao [a1] (a arma), em graus: 0 é para cima, e
         * 90 é a frente de quem bate ([s] diz o lado). [metade] corta o que fica em cima (1: só embaixo) ou embaixo (−1).
         */
        fun arco(
            p: Pincel, cx: Float, cy: Float, rx: Float, ry: Float, a0: Float, a1: Float, s: Int, tons: TonsDoGolpe, grosso: Int, fase: Int, metade: Int = 0,
        ) {
            val lo = min(a0, a1)
            val hi = max(a0, a1)
            val total = a1 - a0
            for (y in (cy - ry - 1f).toInt() - 1..(cy + ry + 1f).toInt() + 1) for (x in (cx - rx - 1f).toInt() - 1..(cx + rx + 1f).toInt() + 1) {
                val dy = y - cy
                if (metade > 0 && dy < 0f || metade < 0 && dy >= 0f) continue
                val dx = (x - cx) * s
                val nx = dx / rx
                val ny = dy / ry
                val fora = sqrt(nx * nx + ny * ny)
                val fundo = (1f - fora) * rx
                if (fundo < -0.4f || fundo > grosso + 0.6f) continue
                var a = atan2(nx, -ny) * 180f / PI_F
                while (a < lo) a += 360f
                while (a - 360f >= lo) a -= 360f
                if (a > hi) continue
                val t = (a - a0) / total
                val largura = when (fase) {
                    0 -> grosso * min(1f, t / 0.55f).pow(0.8f) * if (t < 0.85f) 1f else 1f - (t - 0.85f) * 2.2f
                    1 -> if (t < 0.4f) continue else (grosso - 1) * min(1f, (t - 0.4f) / 0.35f).pow(0.8f) * if (t < 0.9f) 1f else 1f - (t - 0.9f) * 3f
                    else -> if (t < 0.55f || ((a - lo) * rx / 57.3f).toInt() % 5 > 2) continue else 1f
                }.coerceAtLeast(1f)
                if (fundo > largura - 0.4f) continue
                // A cauda se desfaz em pontos.
                if (fase == 0 && t < 0.1f && (x + y).mod(2) != 0) continue
                val f = (fundo + 0.4f) / largura
                val cor = when {
                    fase == 2 -> if (t > 0.8f) tons.meio else tons.escuro
                    t > 0.45f -> if (f < 0.5f) tons.claro else tons.meio
                    f < 0.34f && t > 0.22f -> tons.claro
                    f < 0.8f -> tons.meio
                    else -> tons.escuro
                }
                p.ponto(x, y, cor)
            }
        }
    }
}
