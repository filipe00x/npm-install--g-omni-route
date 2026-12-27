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
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O acerto na tela, no tamanho das coisas do mapa: uma estrela de uns 11 pixels em três desenhos (cheia, aberta e as
 * faíscas), que dura 6 quadros. O corte estica a estrela no rumo da lâmina; a ponta, no rumo da estocada; o peso abre oito
 * pontas e levanta terra; a magia estoura na cor dela. A força de um golpe quem mostra é o corpo do herói e o tranco do
 * monstro: o acerto só marca onde pegou.
 */
internal object PancadaNaTela {
    private const val PI_F = PI.toFloat()

    fun desenhar(p: Pincel, e: Pancada) {
        val q = e.idade * 30f
        val fase = if (q < 2f) 0 else if (q < 4f) 1 else if (q < 6f) 2 else return
        val x = e.x.roundToInt()
        val y = e.y.roundToInt()
        val forte = e.forca > 1.2f
        val magia = e.jeito == JeitoDaPancada.MAGIA
        val tons = if (magia || colorida(e.cor1)) TonsDoGolpe.de(e.cor1, e.cor2) else null
        // O branco no meio, e nas pontas a cor: laranja no aço, a do elemento nos outros.
        val claro = tons?.claro ?: AMARELO
        val ponta = tons?.meio ?: LARANJA
        // A direção do golpe na tela (o chão é achatado).
        val rumo = atan2(sin(e.angulo) * EfeitosDeGolpe.ACHATAMENTO, cos(e.angulo))
        val lado = if (cos(e.angulo) < 0f) -1f else 1f
        val raio = (if (forte) 7 else 5) + if (e.critico) 3 else 0
        when (e.jeito) {
            JeitoDaPancada.CORTE -> {
                // O 1º golpe desce, o 2º sobe, o 3º vem deitado.
                val a = (if (e.vez == 1) 0.8f else if (e.vez == 2) -0.7f else 0.2f) * lado + if (lado < 0f) PI_F else 0f
                estrela(p, x, y, raio, 4, fase, claro, ponta)
                risco(p, x, y, a, raio + 3, fase, claro, ponta)
            }
            JeitoDaPancada.FURO -> {
                estrela(p, x, y, raio - 1, 4, fase, claro, ponta)
                risco(p, x, y, rumo, raio + 4, fase, claro, ponta)
            }
            JeitoDaPancada.BAQUE -> {
                estrela(p, x, y, raio + 1, 8, fase, claro, ponta)
                torroes(p, e, q, if (forte) 6 else 4)
            }
            JeitoDaPancada.MAGIA -> {
                estrela(p, x, y, raio, 8, fase, claro, ponta)
                // O anel de pontos que abre.
                val d = 3f + q * 1.6f * if (forte) 1.3f else 1f
                for (i in 0 until 8) {
                    val a = i * PI_F / 4f + e.vez * 0.4f
                    p.ponto((e.x + cos(a) * d).roundToInt(), (e.y + sin(a) * d * 0.85f).roundToInt(), if (i % 2 == 0) claro else ponta)
                }
            }
        }
        if (fase > 0) faiscas(p, e, q, rumo, claro, ponta, if (forte) 5 else 3)
        if (e.critico && fase == 0) risco(p, x, y, -PI_F / 4f, raio + 3, 0, claro, ponta)
    }

    /** A estrela de [raio] pixels e quatro ou oito [pontas]: cheia na [fase] 0, só as pontas na 1, nada na 2. */
    fun estrela(p: Pincel, x: Int, y: Int, raio: Int, pontas: Int, fase: Int, claro: Int, ponta: Int) {
        if (fase == 2) return
        val meio = raio / 2
        for (d in 0..raio) {
            if (fase == 1 && d < raio - 2) continue
            val cor = if (d >= raio - 1) ponta else if (d > 1) claro else Paleta.BRANCO
            p.ponto(x + d, y, cor)
            p.ponto(x - d, y, cor)
            p.ponto(x, y + d, cor)
            p.ponto(x, y - d, cor)
        }
        val fim = if (pontas == 8) meio + 1 else meio
        for (d in 1..fim) {
            if (fase == 1 && d < fim) continue
            val cor = if (d == fim) ponta else claro
            for (a in intArrayOf(-1, 1)) for (b in intArrayOf(-1, 1)) p.ponto(x + a * d, y + b * d, cor)
        }
        if (fase == 0) p.retangulo(x - 1, y - 1, 3, 3, Paleta.BRANCO)
    }

    /** Um risco que atravessa a estrela no rumo [a], com [comp] pixels para cada lado; ele se abre no meio e some. */
    private fun risco(p: Pincel, x: Int, y: Int, a: Float, comp: Int, fase: Int, claro: Int, ponta: Int) {
        val ux = cos(a)
        val uy = sin(a)
        for (d in -comp..comp) {
            val k = abs(d)
            if (fase == 1 && k < comp / 2 || fase == 2 && k < comp - 1) continue
            val px = (x + ux * d).roundToInt()
            val py = (y + uy * d).roundToInt()
            p.ponto(px, py, if (k >= comp - 2) ponta else if (k > 3) claro else Paleta.BRANCO)
            // No meio, dois pixels de grossura.
            if (fase == 0 && k < comp / 2) if (abs(ux) > abs(uy)) p.ponto(px, py + 1, claro) else p.ponto(px + 1, py, claro)
        }
    }

    /** As faíscas que saem no rumo do golpe e caem. */
    private fun faiscas(p: Pincel, e: Pancada, q: Float, rumo: Float, claro: Int, ponta: Int, quantas: Int) {
        val semente = (e.x * 7).toInt() + (e.y * 3).toInt() + e.vez * 31
        for (i in 0 until quantas) {
            val a = rumo + (Cinema.sorte(i, semente) - 0.5f) * 2.2f
            val d = (4f + 5f * Cinema.sorte(i, semente + 5)) * (0.5f + q / 6f)
            p.ponto((e.x + cos(a) * d).roundToInt(), (e.y + sin(a) * d + q * q * 0.12f).roundToInt(), if (i % 2 == 0) claro else ponta)
        }
    }

    /** Os torrões que o peso arranca: sobem dos pés e caem. */
    private fun torroes(p: Pincel, e: Pancada, q: Float, quantos: Int) {
        val semente = (e.x * 5).toInt() + e.vez * 13
        for (i in 0 until quantos) {
            val vx = (Cinema.sorte(i, semente) - 0.5f) * 5f
            val vy = 2.4f + 1.4f * Cinema.sorte(i, semente + 3)
            val px = (e.x + vx * (1f + q)).roundToInt()
            val py = (e.y + 7f - vy * q + 0.42f * q * q).roundToInt()
            p.ponto(px, py, if (i % 2 == 0) Paleta.PEDRA3 else Paleta.PEDRA1)
            if (i % 3 == 0) p.ponto(px + 1, py, Paleta.PEDRA1)
        }
    }

    /** Se a cor tem cor de verdade (a dos elementos), e não é o branco ou a prata do aço. */
    private fun colorida(c: Int): Boolean {
        val m = maxOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c))
        return m - minOf(Cor.vermelho(c), Cor.verde(c), Cor.azul(c)) > 70
    }

    private val AMARELO = Cor.rgb(0xFCE890)
    private val LARANJA = Cor.rgb(0xF08C30)
}
