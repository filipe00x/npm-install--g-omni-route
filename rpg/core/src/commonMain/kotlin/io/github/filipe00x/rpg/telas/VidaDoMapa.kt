package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * O que vive num mapa sem ninguém mandar: a água que brilha, o vento no trigo, as galinhas, o moinho, a fumaça das
 * chaminés, as brasas e as borboletas. O mesmo mapa vivo serve para andar por ele e para as cenas da história. Nada
 * aqui guarda estado: tudo sai do tempo, então o mapa continua de onde estava.
 */
internal class VidaDoMapa(private val mapa: MapaRegiao) {
    /** Os tiles que aparecem na câmera (com um de folga), dentro do mapa. */
    private fun visiveis(largura: Int, altura: Int, c: Camera): Pair<IntRange, IntRange> {
        val c0 = (c.esquerda.floorDiv(TILE) - 1).coerceAtLeast(0)
        val c1 = ((c.esquerda + largura).floorDiv(TILE) + 1).coerceAtMost(mapa.terreno.colunas - 1)
        val l0 = (c.topo.floorDiv(TILE) - 1).coerceAtLeast(0)
        val l1 = ((c.topo + altura).floorDiv(TILE) + 1).coerceAtMost(mapa.terreno.linhas - 1)
        return (c0..c1) to (l0..l1)
    }

    private fun aparece(x: Float, y: Float, largura: Int, altura: Int, c: Camera, folga: Int = 40) =
        x > c.esquerda - folga && x < c.esquerda + largura + folga && y > c.topo - folga && y < c.topo + altura + folga + 30

    // ---- Rente ao chão --------------------------------------------------------------------------------------

    /** O brilho da água e o vento no trigo, logo depois do chão. */
    fun noChao(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val (colunas, linhas) = visiveis(largura, altura, c)
        // Dentro da caverna não venta: a palha fica parada.
        val vento = !mapa.interior
        for (l in linhas) for (col in colunas) {
            when (mapa.terreno[col, l]) {
                Solo.AGUA -> brilhoNaAgua(p, t, col, l)
                Solo.TRIGO -> if (vento) ventoNoTrigo(p, t, col, l)
                else -> Unit
            }
        }
    }

    /** Um brilho que pisca na água, num lugar e numa hora diferentes em cada tile. */
    private fun brilhoNaAgua(p: Pincel, t: Float, c: Int, l: Int) {
        val h = ruido(c, l, 77)
        val periodo = 1.8f + h.mod(7) * 0.35f
        val fase = (t + h.mod(100) / 37f) % periodo
        if (fase >= 0.45f) return
        val x = c * TILE + 3 + h.mod(10)
        val y = l * TILE + 3 + (h / 10).mod(10)
        val agua = mapa.terreno.bioma.agua
        p.ponto(x, y, agua[4])
        if (fase in 0.1f..0.3f) {
            p.ponto(x - 1, y, agua[3])
            p.ponto(x + 1, y, agua[3])
            p.ponto(x, y - 1, agua[3])
            p.ponto(x, y + 1, agua[3])
        }
    }

    /** O vento passando pelo trigo: uma onda de pontas claras que atravessa o campo. */
    private fun ventoNoTrigo(p: Pincel, t: Float, c: Int, l: Int) {
        for (k in 0 until 3) {
            val hx = ruido(c, l, 90 + k).mod(14) + 1
            val hy = ruido(c, l, 95 + k).mod(11) + 2
            val x = c * TILE + hx
            val onda = sin(t * 2.2f - x * 0.07f + l * 0.35f)
            if (onda < 0.6f) continue
            val y = l * TILE + hy
            val ponta = mapa.terreno.bioma.mato[3]
            p.ponto(x, y, ponta)
            p.ponto(x + 1, y - 1, ponta)
        }
    }

    // ---- Em pé ----------------------------------------------------------------------------------------------

    /** O moinho girando e as galinhas do terreiro, na fila de quem está mais na frente. */
    fun atores(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera): List<Ator> = buildList {
        val amb = mapa.ambientacao
        for ((mx, my) in amb.moinhos) {
            if (!aparece(mx.toFloat(), my.toFloat(), largura, altura, c, 60)) continue
            add(
                Ator(my - Construcoes.EIXO_Y + ALTURA_DO_MOINHO) {
                    val pas = Construcoes.pas((t * 5f).toInt())
                    p.sprite(pas, mx - pas.largura / 2, my - pas.altura / 2)
                },
            )
        }
        for ((zi, z) in amb.galinhas.withIndex()) {
            val quantas = if (z.largura * z.altura >= 6) 3 else 1
            for (k in 0 until quantas) {
                val g = galinha(t, zi * 10 + k, z.coluna, z.linha, z.largura, z.altura)
                if (!aparece(g.x, g.y, largura, altura, c)) continue
                add(
                    Ator(g.y.toInt() + 1) {
                        val s = if (g.ciscando) GALINHA_CISCANDO else GALINHA
                        p.sprite(s, g.x.roundToInt() - s.largura / 2, g.y.roundToInt() - s.altura + 1, espelhar = g.esquerda)
                    },
                )
            }
        }
    }

    private class Galinha(val x: Float, val y: Float, val esquerda: Boolean, val ciscando: Boolean)

    /** Onde está a galinha [semente] agora: a cada tanto ela corre para outro ponto do terreiro e cisca. */
    private fun galinha(t: Float, semente: Int, coluna: Int, linha: Int, largura: Int, altura: Int): Galinha {
        val ciclo = 2.6f + semente.mod(5) * 0.3f
        val tt = t + semente * 0.77f
        val i = floor(tt / ciclo).toInt()
        val f = tt / ciclo - i
        fun ponto(k: Int): Pair<Float, Float> {
            val x = coluna * TILE + 3 + ruido(semente, k, 3).mod((largura * TILE - 6).coerceAtLeast(1))
            val y = linha * TILE + 6 + ruido(semente, k, 4).mod((altura * TILE - 8).coerceAtLeast(1))
            return x.toFloat() to y.toFloat()
        }
        val (x0, y0) = ponto(i - 1)
        val (x1, y1) = ponto(i)
        val anda = (f / 0.35f).coerceAtMost(1f)
        val ciscando = anda >= 1f && (tt * 3f).toInt() % 3 == 0
        return Galinha(x0 + (x1 - x0) * anda, y0 + (y1 - y0) * anda, x1 < x0, ciscando)
    }

    // ---- Por cima de tudo -----------------------------------------------------------------------------------

    /** A fumaça das chaminés, as brasas da toca e as borboletas das flores. */
    fun porCima(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        val amb = mapa.ambientacao
        for ((i, f) in amb.fumacas.withIndex()) {
            val (sx, sy) = f
            for (k in 0 until 4) {
                val fase = (t * 0.32f + k / 4f + i * 0.13f) % 1f
                val x = sx + (sin(fase * 5f + i) * 2.5f + fase * 7f).roundToInt()
                val y = sy - (fase * 26f).roundToInt()
                p.circuloCheio(x, y, 1 + (fase * 3f).toInt(), Cor.comAlfa(FUMACA, (140 * (1f - fase)).toInt()))
            }
        }
        for ((zi, z) in amb.brasas.withIndex()) {
            for (k in 0 until 10) {
                val s = zi * 31 + k
                val periodo = 2.4f + ruido(s, 1, 9).mod(10) * 0.15f
                val fase = ((t + ruido(s, 2, 9).mod(100) / 40f) % periodo) / periodo
                val x0 = z.coluna * TILE + ruido(s, 3, 9).mod(z.largura * TILE)
                val y0 = (z.linha + z.altura) * TILE - ruido(s, 4, 9).mod(z.altura * TILE / 2 + 1)
                val x = x0 + (sin(fase * 9f + k) * 3f).roundToInt()
                val y = y0 - (fase * 30f).roundToInt()
                val cor = when {
                    fase < 0.3f -> BRASA_CLARA
                    fase < 0.7f -> BRASA
                    else -> Cor.comAlfa(BRASA, (255 * (1f - fase) * 2.5f).toInt().coerceIn(0, 255))
                }
                p.ponto(x, y, cor)
            }
        }
        borboletas(p, t, largura, altura, c)
    }

    /** Algumas borboletas sobre os tiles de flores à vista, batendo as asas. */
    private fun borboletas(p: Pincel, t: Float, largura: Int, altura: Int, camera: Camera) {
        val (colunas, linhas) = visiveis(largura, altura, camera)
        for (l in linhas) for (c in colunas) {
            if (mapa.terreno[c, l] != Solo.FLORES) continue
            val h = ruido(c, l, 41)
            if (h.mod(7) != 0) continue
            val x = c * TILE + TILE / 2 + (sin(t * 1.3f + h) * 7f).roundToInt()
            val y = l * TILE + 2 + (cos(t * 2.1f + h) * 4f).roundToInt()
            val cor = BORBOLETAS[h.mod(BORBOLETAS.size)]
            val aberta = (t * 9f + h).toInt() % 2 == 0
            p.ponto(x, y, Paleta.PRETO)
            if (aberta) {
                p.ponto(x - 1, y - 1, cor)
                p.ponto(x + 1, y - 1, cor)
                p.ponto(x - 1, y, cor)
                p.ponto(x + 1, y, cor)
            } else {
                p.ponto(x, y - 1, cor)
            }
        }
    }

    companion object {
        /** Do eixo das pás até o chão do moinho, em pixels do mapa. */
        private const val ALTURA_DO_MOINHO = 64

        private val FUMACA = Cor.rgb(0xB8B4BC)
        private val BRASA = Cor.rgb(0xE8601C)
        private val BRASA_CLARA = Cor.rgb(0xFFC048)
        private val BORBOLETAS = listOf(Cor.rgb(0xF8F8F8), Cor.rgb(0xF8D848), Cor.rgb(0x88C8F8), Cor.rgb(0xF89090))

        private val CORES_DA_GALINHA = mapOf(
            'w' to Cor.rgb(0xF4F0E8), 'g' to Cor.rgb(0xC8C0B4), 'r' to Cor.rgb(0xD83828),
            'y' to Cor.rgb(0xF0A830), 'k' to Cor.rgb(0x201818), 'o' to Cor.rgb(0xD88828),
        )

        /** A galinha, virada para a direita. */
        val GALINHA: Sprite by lazy {
            Sprite.de(
                """
                ....r..
                ...wky.
                w..ww..
                wwwwg..
                .wggg..
                ..o.o..
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }

        /** A galinha ciscando, com o bico no chão. */
        val GALINHA_CISCANDO: Sprite by lazy {
            Sprite.de(
                """
                .......
                w......
                ww.....
                wwwwr..
                .wggwky
                ..o.o..
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }

        /** A galinha correndo, com as asas abertas. */
        val GALINHA_CORRENDO: Sprite by lazy {
            Sprite.de(
                """
                .w..r..
                .ww.wky
                w.www..
                wwwwg..
                .wggg..
                .o...o.
                """.trimIndent(),
                CORES_DA_GALINHA,
            )
        }
    }
}
