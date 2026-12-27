package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.arte.limiarBayer
import io.github.filipe00x.rpg.arte.ruido
import io.github.filipe00x.rpg.combate.Aviso
import io.github.filipe00x.rpg.combate.Efeito
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** O que sobra de um monstro quando ele cai. */
internal enum class Restos {
    /** Um bicho que a corrupção tomou: ela sai dele num fiapo roxo. */
    CORRUPCAO,

    /** Demônio: fumaça vermelho-escura, preta, e brasas. Sem luz nenhuma. */
    BRASAS,

    /** Armadura vazia: as peças se soltam e caem no chão. */
    FERRO,

    /** Palha, lenha, folha: voa para todo lado e desce devagar. */
    PALHA,
    FOLHAS,

    /** Gosma: um esparramo e pingos. */
    LODO,

    /** Quem já tinha morrido: a alma sobe, enfim. */
    ALMA,
}

/**
 * A queda de um monstro: dois quadros brancos, o corpo murcha e se desfaz em pontinhos, e o que ele tinha por dentro
 * sai. Quanto maior o monstro, maior o estrago.
 */
internal object Mortes {
    fun restos(e: Especie): Restos = when (e) {
        Especie.ESPANTALHO, Especie.BONECO -> Restos.PALHA
        Especie.TOCO_RAIVOSO, Especie.VAGEM_CUSPIDEIRA, Especie.BUFAMOFO -> Restos.FOLHAS
        Especie.ELMO_SALTADOR, Especie.ARMADURA_ERRANTE, Especie.BESTEIRO_DE_LATA, Especie.BARAO -> Restos.FERRO
        Especie.GOSMA -> Restos.LODO
        else -> if (e.demonio) Restos.BRASAS else if (e.mortoVivo) Restos.ALMA else Restos.CORRUPCAO
    }

    private const val QUADRO = 1f / 30f
    private val FUMACA = Cor.rgb(0x5A5460)
    private val FUMACA_CLARA = Cor.rgb(0x8A8490)
    private val FUMACA_ESCURA = Cor.rgb(0x18141A)
    private val FUMACA_VERMELHA = Cor.rgb(0x4A1418)
    private val BRASA = intArrayOf(Cor.rgb(0xE8601C), Cor.rgb(0xFFB040))
    private val ROXO = intArrayOf(Cor.rgb(0xA070E0), Cor.rgb(0xD0A8FF), Cor.rgb(0x5A2C88))
    private val FERRO = intArrayOf(Cor.rgb(0x8490A0), Cor.rgb(0x9C5028), Cor.rgb(0xC4CCD4), Cor.rgb(0x5C2C1C))
    private val PALHA = intArrayOf(Cor.rgb(0xCCA85C), Cor.rgb(0xA87C34), Cor.rgb(0xF0D890))
    private val FOLHA = intArrayOf(Cor.rgb(0x44803C), Cor.rgb(0x80B850), Cor.rgb(0x7A5234), Cor.rgb(0xD888B0))
    private val LODO = intArrayOf(Cor.rgb(0x4C9C8C), Cor.rgb(0x94DCC0), Cor.rgb(0x286464))
    private val ALMA = intArrayOf(Cor.rgb(0x4CC090), Cor.rgb(0xA4F4C8), Cor.rgb(0xF0FFF4))

    fun desenhar(p: Pincel, e: Efeito.Morte) {
        val x = e.x.roundToInt()
        val y = (e.y - e.altura).roundToInt()
        val bicho = Bichos.de(e.especie)
        val figura = bicho[Gesto.CANSADO]
        if (e.idade < 2 * QUADRO) {
            figura.desenhar(p, x, y, e.esquerda, Paleta.BRANCO)
            return
        }
        val f = ((e.idade - 2 * QUADRO) / (e.duracao - 2 * QUADRO)).coerceIn(0f, 1f)
        val restos = restos(e.especie)
        // O tamanho do estrago: 1 para um javali, mais para os chefes de área.
        val porte = (bicho.altura / 24f).coerceIn(0.8f, 3f)
        val chao = e.y.roundToInt()
        val k = Cinema.fase(f, 0f, 0.7f)
        if (k < 1f) murchar(p, figura, x, y + ((chao - y) * k).roundToInt(), e.esquerda, k, restos)
        val meio = y - bicho.altura / 2
        val alfa = (215 * (1f - f)).toInt()
        nuvem(p, x, meio, e, f, alfa, porte, restos)
        when (restos) {
            Restos.CORRUPCAO -> {
                // O fiapo roxo: sobe e balança.
                val alto = (6 * porte).roundToInt()
                val fy = meio - 4 - (f * 12f * porte).roundToInt()
                for (j in 0 until alto) {
                    val largo = if (j in 1 until alto - 2) 3 else 2
                    p.linhaH(x - 1 + (sin(f * 9f + j) * 1.4f).roundToInt(), fy + j, largo, Cor.comAlfa(ROXO[if (j < alto / 3) 1 else 0], alfa))
                }
            }
            Restos.BRASAS -> for (i in 0 until (5 * porte).toInt()) {
                val bx = x + (Cinema.sorte(i, 3) * 16f - 8f) * porte + sin(f * 8f + i) * 2f
                val by = meio - f * (9f + i % 4 * 4f) * porte
                p.ponto(bx.roundToInt(), by.roundToInt(), Cor.comAlfa(BRASA[i % 2], alfa))
            }
            Restos.FERRO -> pedacos(p, x, meio, chao, (6 * porte).toInt(), f, porte) { px, py, i ->
                val c = Cor.comAlfa(FERRO[i % FERRO.size], if (f < 0.7f) 255 else alfa * 3)
                p.retangulo(px - 1, py - 1, 3, 2 + i % 2, Paleta.CONTORNO.let { Cor.comAlfa(it, Cor.alfa(c)) })
                p.retangulo(px - 1, py - 1, 2, 1 + i % 2, c)
            }
            Restos.PALHA, Restos.FOLHAS -> {
                val cores = if (restos == Restos.PALHA) PALHA else FOLHA
                for (i in 0 until (9 * porte).toInt()) {
                    val a = i * 2.4f
                    val d = (5f + Cinema.sorte(i, 9) * 13f) * Cinema.suave(f) * porte
                    val px = (x + cos(a) * d + sin(f * 10f + i) * 1.5f).roundToInt()
                    val py = (meio + sin(a) * d * 0.7f - 7f * sin(f * PI.toFloat()) + f * f * 9f).roundToInt()
                    val cor = Cor.comAlfa(cores[i % cores.size], (255 * (1f - f * f)).toInt())
                    if (restos == Restos.PALHA) p.linha(px, py, px + if (i % 2 == 0) 2 else -2, py + (if ((f * 9f + i).toInt() % 2 == 0) 1 else -1), cor) else p.retangulo(px, py, 2, 1 + (f * 8f + i).toInt() % 2, cor)
                }
            }
            Restos.LODO -> {
                val r = (4f + 9f * Cinema.suave(f)) * porte
                p.elipseCheia(x, chao, r.roundToInt(), (r * Aviso.ACHATAMENTO * 0.6f).roundToInt(), Cor.comAlfa(LODO[0], alfa * 3 / 4))
                pedacos(p, x, meio, chao, 8, f, porte) { px, py, i -> p.circuloCheio(px, py, if (i % 3 == 0) 1 else 0, Cor.comAlfa(LODO[i % 3], alfa)) }
            }
            Restos.ALMA -> {
                // Uma chaminha com dois olhos, que sobe balançando.
                val ax = x + (sin(f * 8f) * 3f).roundToInt()
                val ay = meio - (Cinema.suave(f) * 22f * porte).roundToInt()
                for (j in 7 downTo 1) p.circuloCheio(ax + (sin(f * 14f + j) * 1.6f).roundToInt(), ay + j * 2, if (j < 3) 2 else if (j < 5) 1 else 0, Cor.comAlfa(ALMA[0], alfa * (9 - j) / 9))
                p.circuloCheio(ax, ay, 3, Cor.comAlfa(ALMA[1], alfa))
                p.circuloCheio(ax, ay - 1, 1, Cor.comAlfa(ALMA[2], alfa))
                p.ponto(ax - 1, ay, Cor.comAlfa(Paleta.CONTORNO, alfa))
                p.ponto(ax + 1, ay, Cor.comAlfa(Paleta.CONTORNO, alfa))
            }
        }
    }

    /** O corpo murchando: achata para o chão, alarga um pouco e se desfaz em pontinhos. */
    private fun murchar(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean, k: Float, restos: Restos) {
        val s = f.sprite
        val kx = 1f + 0.35f * k
        val ky = (1f - Cinema.acelera(k) * 0.8f).coerceAtLeast(0.15f)
        val espelha = esquerda != f.olhaParaEsquerda
        val alto = (f.pesY * ky).roundToInt()
        val para = if (espelha) s.largura - 1 - f.pesX else f.pesX
        val x0 = x - (para * kx).roundToInt()
        val largo = (s.largura * kx).roundToInt()
        val queimado = if (restos == Restos.BRASAS) FUMACA_ESCURA else if (restos == Restos.CORRUPCAO) ROXO[2] else FUMACA
        for (dy in 0..alto) {
            val sy = f.pesY - (dy / ky).toInt()
            if (sy !in 0 until s.altura) continue
            for (dx in 0 until largo) {
                val px = x0 + dx
                val py = y - dy
                if (limiarBayer(px, py) < k * 1.05f) continue
                val origem = (dx / kx).toInt().coerceIn(0, s.largura - 1)
                val c = s[if (espelha) s.largura - 1 - origem else origem, sy]
                if (Cor.alfa(c) == 0) continue
                p.ponto(px, py, Cor.misturar(c, queimado, 0.25f + 0.5f * k))
            }
        }
    }

    /** As bolas de fumaça que saem do corpo. */
    private fun nuvem(p: Pincel, x: Int, meio: Int, e: Efeito.Morte, f: Float, alfa: Int, porte: Float, restos: Restos) {
        for (i in 0 until (6 * porte).toInt()) {
            val px = x + ((i % 6 * 2 - 5) * porte).roundToInt() + ruido(i, e.x.toInt(), 3) % 3 - 1
            val py = meio + 2 - ((i % 3) * 2 * porte).roundToInt() - (f * 7f * porte).roundToInt()
            val r = (if (i % 2 == 0) 2 else 1) + if (porte > 1.8f) 1 else 0
            val cor = when (restos) {
                Restos.BRASAS -> if (i % 2 == 0) FUMACA_VERMELHA else FUMACA_ESCURA
                else -> if (i % 2 == 0) FUMACA else FUMACA_CLARA
            }
            p.circuloCheio(px, py, r, Cor.comAlfa(cor, alfa))
        }
    }

    /** [quantos] pedaços jogados para cima, que caem no [chao], quicam e param. */
    private fun pedacos(p: Pincel, x: Int, meio: Int, chao: Int, quantos: Int, f: Float, porte: Float, desenho: (Int, Int, Int) -> Unit) {
        for (i in 0 until quantos) {
            val lado = (i - (quantos - 1) / 2f) * 3.2f * porte
            val sobe = (10f + Cinema.sorte(i, 4) * 12f) * porte
            val cai = 1f + Cinema.sorte(i, 6) * 0.6f
            val t = f * 2f * cai
            // Um arco até o chão, e um quique baixinho depois.
            val k = if (t < 1f) t else 1f
            val altura = (chao - meio) * (1f - k) + sobe * 4f * k * (1f - k) + if (t in 1f..1.5f) 3f * sin((t - 1f) * 2f * PI.toFloat()) else 0f
            desenho((x + lado * Cinema.suave(k)).roundToInt(), (chao - abs(altura)).roundToInt() + i % 3 - 1, i)
        }
    }
}
