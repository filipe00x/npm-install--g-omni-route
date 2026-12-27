package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.gfx.Sprite
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Os passarinhos no chão, em grupos de dois a quatro: ciscam, dão pulinhos e, quando o herói chega perto, fogem voando
 * todos juntos. Depois de um tempo, com ele longe, voltam.
 */
internal class Passarinhos(private val mapa: MapaRegiao) {
    private class Grupo(val x: Int, val y: Int, val semente: Int) {
        /** Quando fugiram; negativo, estão no chão. */
        var fugaEm = -1f
        var lado = 1
    }

    private val penas: Map<Char, Int>? = when (mapa.terreno.bioma) {
        Bioma.VALE, Bioma.ESTRADA -> PARDAL
        Bioma.BOSQUE, Bioma.LAGOS, Bioma.AELORIA -> AZULAO
        Bioma.COSTA, Bioma.TUNDRA -> GAIVOTA
        Bioma.MONTES, Bioma.DESERTO -> CORVO
        else -> null
    }.takeIf { !mapa.interior }

    private val grupos: List<Grupo> = if (penas == null) emptyList() else buildList {
        val ocupados = mapa.objetos.filter { !it.noChao || it.tipo.bloqueiaPasso }
        for (l in 2 until mapa.terreno.linhas - 2) for (c in 2 until mapa.terreno.colunas - 2) {
            val h = ruido(c, l, 451)
            if (h.mod(UM_EM) != 0) continue
            val solo = mapa.terreno[c, l]
            if (solo != Solo.GRAMA && solo != Solo.CAMINHO && solo != Solo.FLORES && solo != Solo.AREIA && solo != Solo.NEVE) continue
            // Um grupo ocupa quase dois tiles: nada em cima, nem água do lado.
            val cabe = (-1..1).all { d -> mapa.terreno[c + d, l] != Solo.AGUA } &&
                ocupados.none { o -> c in o.coluna - 1..o.coluna + o.larguraTiles && l in o.linha - 1..o.linha + o.alturaTiles }
            if (cabe) add(Grupo(c * TILE + TILE / 2, l * TILE + TILE - 4, h))
        }
    }

    /** Os tiles em que os grupos pousam. */
    internal val pousos: List<Pair<Int, Int>> get() = grupos.map { it.x / TILE to it.y / TILE }

    private val sprites = penas?.let { cores -> DESENHOS.map { Sprite.de(it.trimIndent(), cores) } } ?: emptyList()

    /** O herói está em ([hx], [hy]) no segundo [t]. */
    fun atualizar(t: Float, hx: Float, hy: Float) {
        for (g in grupos) {
            val longe = abs(hx - g.x) + abs(hy - g.y)
            if (g.fugaEm < 0f) {
                if (longe < SUSTO) {
                    g.fugaEm = t
                    g.lado = if (hx <= g.x) 1 else -1
                }
            } else if (t - g.fugaEm > VOLTAM && longe > LONGE) {
                g.fugaEm = -1f
            }
        }
    }

    private fun quantos(g: Grupo) = 2 + (g.semente / 7).mod(3)

    private fun aparece(g: Grupo, largura: Int, altura: Int, c: Camera, folga: Int) =
        g.x > c.esquerda - folga && g.x < c.esquerda + largura + folga && g.y > c.topo - folga && g.y < c.topo + altura + folga

    /** Os que estão no chão, na fila de quem está mais na frente. */
    fun atores(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera): List<Ator> = buildList {
        for (g in grupos) {
            if (g.fugaEm >= 0f || !aparece(g, largura, altura, c, 24)) continue
            for (i in 0 until quantos(g)) {
                val h = ruido(g.semente, i, 5)
                // De tempos em tempos, um pulinho para outro ponto; entre um e outro, cisca.
                val ciclo = 1.3f + h.mod(9) * 0.12f
                val vez = ((t + h.mod(50) / 10f) / ciclo).toInt()
                val f = (t + h.mod(50) / 10f) / ciclo - vez
                fun ponto(k: Int): Pair<Float, Float> {
                    val r = ruido(g.semente + i * 31, k / 2, 6)
                    return g.x + (i - quantos(g) / 2f) * 7f + r.mod(9) - 4 to g.y + (r / 9).mod(7) - 3f
                }
                val (x0, y0) = ponto(vez)
                val (x1, y1) = ponto(vez + 1)
                val pulo = Cinema.fase(f, 0.8f, 1f)
                val x = x0 + (x1 - x0) * pulo
                val y = y0 + (y1 - y0) * pulo
                val noAr = if (pulo > 0f && (x0 != x1 || y0 != y1)) (3f * 4f * pulo * (1f - pulo)).roundToInt() else 0
                val cisca = noAr == 0 && f < 0.7f && ((f * ciclo * 6f).toInt() + i) % 3 == 0
                val s = sprites[if (cisca) 1 else 0]
                add(
                    Ator(y.roundToInt() + 1) {
                        p.linhaH(x.roundToInt() - 1, y.roundToInt() + 1, 3, SOMBRA)
                        p.sprite(s, x.roundToInt() - s.largura / 2, y.roundToInt() + 1 - s.altura - noAr, espelhar = if (pulo > 0f) x1 < x0 else h % 2 == 0)
                    },
                )
            }
        }
    }

    /** Os que fogem, por cima de tudo, com a sombra deles correndo no chão. */
    fun porCima(p: Pincel, t: Float, largura: Int, altura: Int, c: Camera) {
        for (g in grupos) {
            if (g.fugaEm < 0f || !aparece(g, largura, altura, c, 160)) continue
            for (i in 0 until quantos(g)) {
                val h = ruido(g.semente, i, 8)
                val idade = t - g.fugaEm - i * 0.06f
                if (idade !in 0f..DURACAO_DO_VOO) continue
                val k = idade / DURACAO_DO_VOO
                val x = g.x + (i - quantos(g) / 2f) * 7f + g.lado * (28f + h.mod(20)) * idade * (0.6f + idade)
                val sobe = (44f + h.mod(17)) * idade * (0.8f + 0.35f * idade)
                val y = g.y - sobe + sin(t * 6f + i) * 1.5f
                val a = (255 * (1f - Cinema.fase(k, 0.75f, 1f))).toInt()
                p.linhaH(x.roundToInt() - 1, g.y - (sobe * 0.25f).roundToInt(), 3, Cor.comAlfa(Paleta.PRETO, (60 * (1f - k)).toInt()))
                val s = sprites[2 + ((idade * 15f).toInt() + i) % 2]
                if (a >= 250) {
                    p.sprite(s, x.roundToInt() - s.largura / 2, y.roundToInt() - s.altura, espelhar = g.lado < 0)
                } else {
                    for (yy in 0 until s.altura) for (xx in 0 until s.largura) {
                        val cor = s[if (g.lado < 0) s.largura - 1 - xx else xx, yy]
                        if (cor ushr 24 != 0) p.ponto(x.roundToInt() - s.largura / 2 + xx, y.roundToInt() - s.altura + yy, Cor.comAlfa(cor, a))
                    }
                }
            }
        }
    }

    companion object {
        /** Um grupo em cada tantos tiles bons. */
        private const val UM_EM = 29

        /** A quantos pixels do herói eles se assustam, e a quantos já podem voltar. */
        private const val SUSTO = 40f
        private const val LONGE = 190f

        /** Segundos até poderem voltar. */
        private const val VOLTAM = 18f
        private const val DURACAO_DO_VOO = 1.7f

        private val SOMBRA = Cor.comAlfa(Paleta.PRETO, 60)

        private fun penas(costas: Int, peito: Int, asa: Int, bico: Int) = mapOf(
            'c' to Cor.rgb(costas), 'p' to Cor.rgb(peito), 'a' to Cor.rgb(asa), 'b' to Cor.rgb(bico), 'k' to Cor.rgb(0x181418),
        )

        private val PARDAL = penas(0x9A6438, 0xECD8B0, 0x6A4024, 0xE8A030)
        private val AZULAO = penas(0x3C78C8, 0xF0B068, 0x24508C, 0x40383C)
        private val GAIVOTA = penas(0xF4F6F8, 0xFFFFFF, 0x98A4B4, 0xF0A030)
        private val CORVO = penas(0x3A3644, 0x544E60, 0x242030, 0x706870)

        /** Em pé, ciscando e as duas batidas da asa; todos olham para a direita. */
        private val DESENHOS = listOf(
            """
            ...cc.
            ...kcb
            aaacp.
            .aapp.
            ..k.k.
            """,
            """
            ......
            aaa...
            .aacc.
            ..ppkc
            ..k.kb
            """,
            """
            .a.a...
            .aaa...
            ..accc.
            acccpkb
            ..pp...
            """,
            """
            .......
            ...ccc.
            acccpkb
            .aapp..
            .aa....
            """,
        )
    }
}
