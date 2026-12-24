package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.JeitoDaPancada
import io.github.filipe00x.rpg.combate.Pancada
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

/**
 * O acerto na tela: cada jeito de bater tem o seu estouro. O corte atravessa o corpo num risco de luz; a ponta entra de um
 * lado e as faíscas saem do outro; o peso abre uma estrela e levanta pedras; a magia estoura em luz. Todos nascem no
 * tamanho cheio (é o quadro que se vê) e levam uns dez quadros para sumir.
 */
internal object PancadaNaTela {
    private const val PI_F = PI.toFloat()

    fun desenhar(p: Pincel, e: Pancada) {
        val f = e.fracao
        val q = e.idade * 30f
        val x = e.x
        val y = e.y
        val t = e.forca
        // A direção do golpe na tela (o chão é achatado).
        val dx = cos(e.angulo)
        val dy = sin(e.angulo) * EfeitosDeGolpe.ACHATAMENTO
        val rumo = atan2(dy, dx)
        val lado = if (dx < 0f) -1f else 1f
        val semente = (x * 7).toInt() + (y * 3).toInt() + e.vez * 31
        val some = 1f - f
        when (e.jeito) {
            JeitoDaPancada.CORTE -> {
                // O 1º golpe desce, o 2º sobe, o 3º cruza os dois.
                val inclina = when (e.vez) {
                    1 -> 0.78f
                    2 -> -0.62f
                    else -> 0.16f
                }
                risco(p, x, y, inclina, lado, 17f * t, 6.5f * t, f, q, e.cor1, e.cor2)
                if (t > 1.2f) risco(p, x, y, -0.95f, lado, 14f * t, 4.5f * t, max(0f, f - 0.08f), q - 1.5f, e.cor1, e.cor2)
                EfeitosDeGolpe.chispas(p, x, y, (7 * t).toInt() + 2, 20f * t, e.cor1, e.cor2, f, semente, rumo, 1.7f, gravidade = 6f)
            }
            JeitoDaPancada.FURO -> {
                // O risco entra na frente e passa: a ponta sai do outro lado.
                val k = min(1f, 0.55f + q / 4f)
                val comp = 15f * t
                EfeitosDeGolpe.raio(
                    p, x - dx * comp * 0.7f, y - dy * comp * 0.7f, x + dx * comp * k * 1.25f, y + dy * comp * k * 1.25f,
                    5.5f * t * some, e.cor1, e.cor2, (255 * min(1f, some * 1.6f)).toInt(), cheio = 0.42f,
                )
                // O anel do ar furado, de lado para quem bate.
                val r = (4f + 8f * Cinema.suave(f)) * t
                val alfa = (235 * some).toInt()
                if (alfa > 20) Cinema.anel(p, x.roundToInt(), y.roundToInt(), max(1f, r * (0.35f + 0.65f * abs(sin(rumo)))), max(1f, r * (0.35f + 0.65f * abs(cos(rumo)))), 1.4f * t, Cor.comAlfa(e.cor1, alfa))
                EfeitosDeGolpe.chispas(p, x + dx * 5f, y + dy * 5f, (8 * t).toInt() + 1, 24f * t, e.cor1, e.cor2, f, semente, rumo, 0.8f, gravidade = 5f, cauda = 7f)
            }
            JeitoDaPancada.BAQUE -> {
                val nasce = min(1f, 0.75f + q / 6f)
                EfeitosDeGolpe.estrela(p, x, y, 15f * t * nasce * (1f - f * f * 0.35f), 8, 0.2f + e.vez * 0.4f, e.cor1, e.cor2, (255 * min(1f, some * 1.7f)).toInt())
                EfeitosDeGolpe.ondaDeChoque(p, x.roundToInt(), y.roundToInt(), 20f * t, e.cor1, f, 2)
                // As pedras sobem e caem.
                for (i in 0 until (5 * t).toInt() + 1) {
                    val a = -PI_F / 2f + (Cinema.sorte(i, semente) - 0.5f) * 2.4f
                    val v = (12f + 12f * Cinema.sorte(i, semente + 3)) * t
                    val px = x + cos(a) * v * f * 1.5f
                    val py = y + sin(a) * v * f * 1.7f + 30f * f * f
                    val alfa = (255 * min(1f, some * 2f)).toInt()
                    p.retangulo(px.roundToInt(), py.roundToInt(), if (i % 2 == 0) 2 else 1, 2, Cor.comAlfa(if (i % 3 == 0) Paleta.PEDRA3 else Paleta.PEDRA1, alfa))
                }
            }
            JeitoDaPancada.MAGIA -> {
                val r = 11f * t
                if (q < 5f) EfeitosDeGolpe.estrela(p, x, y, r * (1.15f - q * 0.1f), 6, e.vez * 0.5f + q * 0.12f, e.cor1, e.cor2, (255 * (1f - q / 7f)).toInt())
                EfeitosDeGolpe.ondaDeChoque(p, x.roundToInt(), y.roundToInt(), r * 1.5f, e.cor1, f, 2)
                // Faíscas de magia que giram em volta e sobem.
                val n = (6 * t).toInt()
                for (i in 0 until n) {
                    val a = i * 2f * PI_F / n + f * 2.6f + e.vez
                    val d = r * (0.5f + 0.9f * Cinema.suave(f))
                    val alfa = (255 * some).toInt()
                    val px = (x + cos(a) * d).roundToInt()
                    val py = (y + sin(a) * d * 0.75f - f * 9f).roundToInt()
                    EfeitosDeGolpe.faisca(p, px, py, Cor.comAlfa(if (i % 2 == 0) e.cor1 else e.cor2, alfa), mais = i % 2 == 0, tamanho = if (f < 0.5f) 2 else 1)
                }
            }
        }
        // O clarão do primeiro instante; no crítico, dois riscos enormes que cruzam a tela, tortos.
        if (q < 2f) EfeitosDeGolpe.clarao(p, x.roundToInt(), y.roundToInt(), (6f * t).roundToInt(), e.cor1, 0.25f + q / 4f)
        if (e.critico && f < 0.75f) {
            val b = 30f * (1f - f * 0.8f)
            val alfa = (255 * (1f - f)).toInt()
            for (k in 0..1) {
                val a = 0.35f * lado + k * PI_F / 2f
                val ux = cos(a) * b * if (k == 0) 1f else 0.6f
                val uy = sin(a) * b * if (k == 0) 1f else 0.6f
                EfeitosDeGolpe.raio(p, x - ux, y - uy, x + ux, y + uy, 3.6f * some, e.cor1, e.cor2, alfa, cheio = 0.5f)
            }
        }
    }

    /** O risco do corte: inteiro no primeiro quadro, abre um pouco e afina até um fio. */
    private fun risco(p: Pincel, x: Float, y: Float, inclina: Float, lado: Float, comp: Float, grosso: Float, f: Float, q: Float, cor1: Int, cor2: Int) {
        if (q < 0f) return
        val ux = cos(inclina) * lado
        val uy = sin(inclina)
        val c = comp * (0.85f + 0.3f * Cinema.suave(min(1f, f * 1.6f)))
        // O risco escorrega na direção do corte enquanto some.
        val anda = f * 5f
        EfeitosDeGolpe.raio(
            p, x - ux * c + ux * anda, y - uy * c + uy * anda, x + ux * c + ux * anda, y + uy * c + uy * anda,
            grosso * (1f - f) * (1f - f * 0.4f), cor1, cor2, (255 * min(1f, (1f - f) * 2f)).toInt(), cheio = 0.55f,
        )
    }
}
