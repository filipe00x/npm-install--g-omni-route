package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Pedras
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.ruidoF
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.mundo.MapaRegiao
import kotlin.math.floor
import kotlin.math.sin

/**
 * O chão que se mexe por cima do chão pintado: a água, com malhas de luz que correm em dois sentidos e a espuma que
 * respira na margem, e o trigal, com as ondas do vento. Não guarda nada: tudo sai da hora.
 */
internal class AguaViva(private val mapa: MapaRegiao, private val t: Float) {
    private val chao = mapa.chao
    private val pixels = chao.imagem.pixels
    private val tons = mapa.terreno.bioma.agua

    // As duas malhas andam devagar, em sentidos diferentes.
    private val ax = floor(t * 3.4f).toInt()
    private val ay = floor(t * 1.1f).toInt()
    private val bx = floor(-t * 2.5f).toInt() + 17
    private val by = floor(t * 1.9f).toInt() + 29

    /** A cor da água, já com o movimento, num pixel dela. */
    fun cor(x: Int, y: Int): Int {
        val base = chao[x, y]
        val d = chao.agua(y * chao.largura + x)
        return if (d == 0) base else mexida(base, d - 1, x, y)
    }

    /** [d]: a distância até a margem, em quartos de pixel. */
    private fun mexida(base: Int, d: Int, x: Int, y: Int): Int {
        if (d < 22) {
            // A espuma: uma linha que vai e volta rente à margem, e outra, fraca, que chega de fora e se apaga nela.
            val vaivem = sin(t * 1.5f + ONDINHA[(x + y * 2) and 63] * 5f)
            val linha = 5.5f + 3.2f * vaivem
            if (d > linha - 2.2f && d < linha + 2.2f) return Cor.misturar(base, tons[4], 0.72f + 0.2f * vaivem)
            val chega = 1f - ((t * 0.32f + ONDINHA[(x * 2 - y) and 63] * 0.5f) % 1f)
            val fora = 4f + chega * 17f
            if (d > fora - 1.6f && d < fora + 1.6f) return Cor.misturar(base, tons[3], (1f - chega) * 0.7f)
        }
        val a = MALHA[((y + ay) * 2 and 63) * 64 + ((x + ax) and 63)]
        val b = MALHA[((y + by) * 2 and 63) * 64 + ((x + bx) and 63)]
        val juntas = minOf(a, b)
        // No raso a luz do fundo aparece mais; no fundo, só os cruzamentos das malhas brilham.
        val raso = if (d < 40) 1f else if (d < 90) 0.7f else 0.45f
        return when {
            juntas > 2 -> Cor.misturar(base, tons[4], 0.55f * raso + 0.15f)
            juntas > 1 -> Cor.misturar(base, tons[3], 0.45f * raso + 0.1f)
            a > 2 -> Cor.misturar(base, tons[3], if (d < 40) 0.22f else if (d < 90) 0.1f else 0.05f)
            else -> base
        }
    }

    /** Desenha a água e o vento no trigal que aparecem entre ([x0], [y0]) e ([x1], [y1]), em pixels do mapa. */
    fun desenhar(p: Pincel, x0: Int, y0: Int, x1: Int, y1: Int) {
        val vento = !mapa.interior
        val de = maxOf(0, x0)
        val ate = minOf(chao.largura, x1)
        for (l in maxOf(0, y0) / TILE..(minOf(chao.altura, y1) - 1) / TILE) for (c in de / TILE..(ate - 1) / TILE) {
            // A margem invade os tiles vizinhos: a água é vista por tile e meio em volta.
            if (chao.temAgua && temPerto(c, l, Solo.AGUA)) tileDaAgua(p, c * TILE, l * TILE)
            if (vento && temPerto(c, l, Solo.TRIGO)) trigal(p, c * TILE, l * TILE)
        }
    }

    private fun temPerto(c: Int, l: Int, s: Solo): Boolean {
        for (dl in -1..1) for (dc in -1..1) if (mapa.terreno[c + dc, l + dl] == s) return true
        return false
    }

    private fun tileDaAgua(p: Pincel, tx: Int, ty: Int) {
        for (y in ty until ty + TILE) {
            var i = y * chao.largura + tx
            for (x in tx until tx + TILE) {
                val d = chao.agua(i)
                if (d != 0) {
                    val base = pixels[i]
                    val cor = mexida(base, d - 1, x, y)
                    if (cor != base) p.ponto(x, y, cor)
                }
                i++
            }
        }
    }

    /** O vento no mato alto: faixas largas que atravessam o campo; dentro delas, as espigas se inclinam e clareiam. */
    private fun trigal(p: Pincel, tx: Int, ty: Int) {
        val ponta = mapa.terreno.bioma.mato[3]
        val trigo = mapa.terreno
        for (by in 0 until TILE step 4) for (bx in 0 until TILE step 4) {
            val x = tx + bx
            val y = ty + by
            val onda = sin(t * 1.7f - x * 0.055f + y * 0.022f + ONDINHA[(x / 4 + y / 4 * 5) and 63] * 0.7f)
            if (onda < 0.45f) continue
            if (trigo[(x + 2) / TILE, (y + 2) / TILE] != Solo.TRIGO) continue
            val forca = (onda - 0.45f) * 0.42f
            for (py in y until y + 4) for (px in maxOf(1, x) until x + 4) {
                val c = pixels[py * chao.largura + px - 1]
                p.ponto(px, py, Cor.misturar(c, ponta, forca))
            }
        }
    }

    private companion object {
        /** A malha de luz no fundo da água, 64×64: 3 no meio do fio, 0 fora dele. As células são largas e baixas. */
        val MALHA: ByteArray by lazy {
            val p = Pedras(64, 13, 13, 307, .95f)
            ByteArray(64 * 64) {
                val d = p.beira(it % 64, it / 64)
                (if (d < 0.75f) 3 else if (d < 1.7f) 2 else if (d < 2.6f) 1 else 0).toByte()
            }
        }

        /** Um ruído macio de 64 pixels, para a espuma não andar toda junta. */
        val ONDINHA: FloatArray by lazy {
            FloatArray(64) {
                val k = it / 8
                val f = (it % 8) / 8f
                val a = ruidoF(k, 0, 311)
                val b = ruidoF((k + 1) % 8, 0, 311)
                a + (b - a) * f * f * (3f - 2f * f)
            }
        }
    }
}
