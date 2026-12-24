package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.Clima
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O ar do mapa: o que cai, sobe e passa voando em cada região ([Clima]). Tudo se
 * desenha nos pixels da camada do mundo, por cima dos atores. As partículas não guardam nada de um quadro para o
 * outro: a posição de cada uma sai do tempo e da câmera, então elas ficam presas ao mundo quando o herói anda.
 */
internal object Ambiente {
    /** Um número de 0 a 1 para a partícula [k], sempre o mesmo. */
    private fun sorte(k: Int, s: Int): Float = ruido(k, s, 611).mod(4096) / 4096f

    /** A posição de uma partícula que anda [v] pixels por segundo e dá a volta numa faixa de [tamanho] pixels. */
    private fun volta(comeco: Float, v: Float, t: Float, camera: Int, tamanho: Float, folga: Int): Float =
        (comeco * tamanho + v * t - camera).mod(tamanho) - folga

    // ---- O clima --------------------------------------------------------------------------------------------

    fun clima(p: Pincel, clima: Clima, t: Float, largura: Int, altura: Int, camera: Camera) {
        when (clima) {
            // As sombras das nuvens e os bancos de névoa são luz: ficam na [Iluminacao].
            Clima.LIMPO, Clima.NUVENS, Clima.NEVOA -> Unit
            Clima.VAGALUMES -> vagalumes(p, t, largura, altura, camera)
            Clima.VENTO -> vento(p, t, largura, altura, camera)
            Clima.GAIVOTAS -> gaivotas(p, t, largura, altura, camera)
            Clima.AREIA -> areia(p, t, largura, altura, camera)
            Clima.NEVE -> neve(p, t, largura, altura, camera)
            Clima.RUNAS -> runas(p, t, largura, altura, camera)
            Clima.CINZAS -> cinzas(p, t, largura, altura, camera)
            Clima.ALMAS -> almas(p, t, largura, altura, camera)
            Clima.PENAS -> penas(p, t, largura, altura, camera)
            Clima.POEIRA -> poeira(p, t, largura, altura, camera)
        }
    }

    /** Passa por [n] partículas: a posição de cada uma na tela, com a velocidade e a folga pedidas. */
    private inline fun cada(
        n: Int, semente: Int, t: Float, largura: Int, altura: Int, c: Camera, folga: Int, vx: Float, vy: Float, desenho: (Int, Int, Int) -> Unit,
    ) {
        val w = (largura + 2 * folga).toFloat()
        val h = (altura + 2 * folga).toFloat()
        for (k in 0 until n) {
            // Cada uma tem o seu passo: de 70% a 130% da velocidade.
            val passo = 0.7f + 0.6f * sorte(k, semente + 2)
            val x = volta(sorte(k, semente), vx * passo, t, c.esquerda, w, folga)
            val y = volta(sorte(k, semente + 1), vy * passo, t, c.topo, h, folga)
            desenho(k, x.roundToInt(), y.roundToInt())
        }
    }

    private fun brilho(p: Pincel, x: Int, y: Int, cor: Int, f: Float) {
        p.ponto(x, y, Cor.comAlfa(Cor.misturar(cor, Paleta.BRANCO, 0.45f), (255 * f).toInt()))
        val halo = Cor.comAlfa(cor, (130 * f).toInt())
        p.ponto(x - 1, y, halo)
        p.ponto(x + 1, y, halo)
        p.ponto(x, y - 1, halo)
        p.ponto(x, y + 1, halo)
        p.halo(x + 0.5f, y + 0.5f, 9f, cor, 0.5f * f)
    }

    private val VERDE_DO_VAGALUME = Cor.rgb(0xB4F068)
    private val FOLHAS = intArrayOf(Cor.rgb(0x6CA858), Cor.rgb(0x9CBC58), Cor.rgb(0xC8B060))

    /** Os vagalumes do bosque são verdes e piscam; e uma folha cai de vez em quando. */
    private fun vagalumes(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        cada(15, 10, t, largura, altura, c, 16, 0f, 0f) { k, x0, y0 ->
            val x = x0 + (sin(t * 0.55f + k * 1.9f) * 11f + sin(t * 1.3f + k) * 3f).roundToInt()
            val y = y0 + (cos(t * 0.42f + k * 2.7f) * 8f).roundToInt()
            val f = sin(t * (1.2f + sorte(k, 13)) + k * 2.3f)
            if (f > 0f) brilho(p, x, y, VERDE_DO_VAGALUME, f)
        }
        cada(5, 20, t, largura, altura, c, 14, 5f, 11f) { k, x0, y ->
            val x = x0 + (sin(t * 1.7f + k * 2f) * 6f).roundToInt()
            val cor = FOLHAS[k % FOLHAS.size]
            p.ponto(x, y, cor)
            if (sin(t * 3.4f + k) > 0f) p.ponto(x + 1, y, cor) else p.ponto(x, y + 1, cor)
        }
    }

    /** Riscos de vento que atravessam a serra, com uma volta no meio, e uma pedrinha rolando. */
    private fun vento(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val risco = Cor.comAlfa(Paleta.BRANCO, 105)
        val fraco = Cor.comAlfa(Paleta.BRANCO, 50)
        cada(7, 50, t, largura, altura, c, largura, 150f, 4f) { k, x, y ->
            val n = 16 + ruido(k, 3, 7).mod(14)
            for (i in 0 until n) {
                val dy = (sin((i + k * 5) * 0.18f) * 2.4f).roundToInt()
                p.ponto(x - i, y + dy, if (i in 3..n - 5) risco else fraco)
            }
            if (k % 3 == 0) {
                // A volta do vento, na ponta.
                for (a in 0 until 7) p.ponto(x + 2 + (cos(a * 0.7f) * 3f).roundToInt(), y - 3 + (sin(a * 0.7f) * 3f).roundToInt(), fraco)
            }
        }
    }

    /** As gaivotas que passam no alto, com a sombra delas no chão. */
    private fun gaivotas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val corpo = Paleta.BRANCO
        val asa = Cor.rgb(0x8C98A8)
        val sombra = Cor.comAlfa(Paleta.PRETO, 60)
        cada(3, 60, t, largura, altura, c, 90, 30f, -7f) { k, x, y ->
            val bate = (sin(t * 5f + k * 2f) * 2f).roundToInt()
            for (i in 1..4) {
                val dy = if (i <= 2) -bate * i / 2 else -bate + (i - 2) * bate / 2
                p.ponto(x - i, y + dy + 42, sombra)
                p.ponto(x + i, y + dy + 42, sombra)
                p.ponto(x - i, y + dy, if (i == 4) asa else corpo)
                p.ponto(x + i, y + dy, if (i == 4) asa else corpo)
            }
            p.linhaH(x - 1, y, 3, corpo)
            p.ponto(x + 1, y + 1, asa)
            p.ponto(x + 2, y, Cor.rgb(0xF0A030))
        }
    }

    private fun areia(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val claro = Cor.comAlfa(Cor.rgb(0xFFF0C8), 190)
        val escuro = Cor.comAlfa(Cor.rgb(0xC89454), 160)
        cada(38, 74, t, largura, altura, c, 12, 118f, 9f) { k, x, y -> p.linhaH(x, y, 1 + k % 3, if (k % 2 == 0) claro else escuro) }
    }

    private fun neve(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val longe = Cor.comAlfa(Cor.rgb(0xD8E8F8), 190)
        cada(30, 80, t, largura, altura, c, 10, 6f, 19f) { k, x, y -> p.ponto(x + (sin(t + k) * 3f).roundToInt(), y, longe) }
        cada(20, 84, t, largura, altura, c, 10, 10f, 33f) { k, x0, y ->
            val x = x0 + (sin(t * 1.3f + k * 1.7f) * 5f).roundToInt()
            p.ponto(x, y, Paleta.BRANCO)
            p.ponto(x + 1, y, Paleta.BRANCO)
            p.ponto(x, y + 1, Paleta.BRANCO)
            p.ponto(x + 1, y + 1, longe)
        }
    }

    /** As runas de Aeloria: três desenhos de 3×5 que sobem devagar e se apagam. */
    private val RUNAS = arrayOf(intArrayOf(0b010, 0b110, 0b011, 0b010, 0b111), intArrayOf(0b101, 0b101, 0b010, 0b101, 0b101), intArrayOf(0b111, 0b100, 0b110, 0b001, 0b110))
    private val LILAS = Cor.rgb(0xC8A8F8)
    private val PETALA = Cor.rgb(0xF0B8E0)

    private fun runas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        cada(9, 90, t, largura, altura, c, 12, 0f, -6f) { k, x0, y ->
            val f = sin(t * 0.8f + k * 2.1f) * 0.5f + 0.35f
            if (f <= 0f) return@cada
            val x = x0 + (sin(t * 0.5f + k) * 4f).roundToInt()
            val cor = Cor.comAlfa(LILAS, (230 * f.coerceAtMost(1f)).toInt())
            val runa = RUNAS[k % RUNAS.size]
            for (yy in runa.indices) for (xx in 0..2) if (runa[yy] shr (2 - xx) and 1 == 1) p.ponto(x + xx, y + yy, cor)
        }
        cada(10, 94, t, largura, altura, c, 12, 8f, 12f) { k, x0, y ->
            val x = x0 + (sin(t * 1.4f + k * 1.9f) * 7f).roundToInt()
            p.ponto(x, y, PETALA)
            if (sin(t * 2.6f + k) > 0f) p.ponto(x + 1, y, Cor.rgb(0xD890C8)) else p.ponto(x, y - 1, Cor.rgb(0xD890C8))
        }
    }

    private val CINZA_CLARA = Cor.rgb(0xA8A0A0)
    private val CINZA_ESCURA = Cor.rgb(0x6C6468)
    private val BRASA_VIVA = Cor.rgb(0xFFC050)
    private val BRASA_FRIA = Cor.rgb(0xE05020)

    private fun cinzas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        cada(30, 100, t, largura, altura, c, 10, 7f, 13f) { k, x0, y ->
            val x = x0 + (sin(t * 0.9f + k * 1.3f) * 5f).roundToInt()
            p.ponto(x, y, if (k % 3 == 0) CINZA_ESCURA else CINZA_CLARA)
            if (k % 4 == 0) p.ponto(x + 1, y, CINZA_ESCURA)
        }
        cada(14, 104, t, largura, altura, c, 10, 5f, -27f) { k, x0, y ->
            val x = x0 + (sin(t * 2.1f + k * 2.2f) * 4f).roundToInt()
            p.ponto(x, y, if (sin(t * 6f + k * 3f) > 0f) BRASA_VIVA else BRASA_FRIA)
            p.halo(x + 0.5f, y + 0.5f, 6f, BRASA_FRIA, 0.35f)
        }
    }

    private val ALMA = Cor.rgb(0x90C8F8)

    private fun almas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        cada(11, 110, t, largura, altura, c, 16, 0f, -9f) { k, x0, y ->
            val f = 0.55f + 0.45f * sin(t * 0.9f + k * 1.7f)
            val x = x0 + (sin(t * 0.8f + k * 2.4f) * 6f).roundToInt()
            brilho(p, x, y, ALMA, f)
            // A cauda, que fica para trás.
            for (i in 1..5) {
                val dx = (sin(t * 0.8f + k * 2.4f - i * 0.16f) * 6f - sin(t * 0.8f + k * 2.4f) * 6f).roundToInt()
                p.ponto(x + dx, y + i + 1, Cor.comAlfa(ALMA, (150 * f * (1f - i / 6f)).toInt()))
            }
        }
    }

    private fun penas(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val pena = Cor.rgb(0xFFFFFF)
        val sombra = Cor.rgb(0xC8B8E8)
        val ouro = Cor.rgb(0xF8D878)
        cada(11, 120, t, largura, altura, c, 16, 2f, 9f) { k, x0, y ->
            val balanco = sin(t * 1.1f + k * 1.9f)
            val x = x0 + (balanco * 9f).roundToInt()
            val lado = if (cos(t * 1.1f + k * 1.9f) > 0f) 1 else -1
            p.ponto(x, y, pena)
            p.ponto(x + lado, y, pena)
            p.ponto(x + 2 * lado, y - 1, pena)
            p.ponto(x + lado, y + 1, sombra)
            p.ponto(x - lado, y + 1, if (k % 3 == 0) ouro else sombra)
        }
    }

    private fun poeira(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        cada(16, 130, t, largura, altura, c, 10, 2.5f, -2f) { k, x0, y0 ->
            val f = 0.5f + 0.5f * sin(t * 0.7f + k * 2.9f)
            val x = x0 + (sin(t * 0.35f + k) * 6f).roundToInt()
            val y = y0 + (cos(t * 0.3f + k * 1.4f) * 4f).roundToInt()
            p.ponto(x, y, Cor.comAlfa(Cor.rgb(0xE8DCC8), (40 + 90 * f).toInt()))
        }
    }
}
