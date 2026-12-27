package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import io.github.filipe00x.rpg.jogo.Missao
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Os monstros de uma missão aceita, no lugar da luta, antes de ela começar. O herói os vê de longe, cuidando da vida:
 * uns andam de um lado para o outro, uns voam em roda, uns dormem. Os de [Missao.tocaia] ninguém vê, até a crônica
 * falar deles: aí saltam para fora, com poeira, um depois do outro.
 */
internal class Tocaia(val missao: Missao) {
    /** Um deles, no posto que vai ocupar na luta (em pixels do mapa). */
    private class Vulto(val especie: Especie, val x: Float, val y: Float, val dormindo: Boolean, val escondido: Boolean, val fase: Int)

    private val vultos = missao.encontro.postos.mapIndexed { i, m ->
        Vulto(m.especie, m.coluna * TILE, m.linha * TILE, m.dormindo, escondido = i in missao.tocaia, fase = i)
    }

    /** Segundos desde que eles viram o herói; negativo, ainda não viram. */
    private var viu = -1f

    /** Segundos desde que os escondidos saltaram para fora; negativo, ainda estão escondidos. */
    private var saiu = -1f
    private var t = 0f

    /** O herói chegou: quem está à vista se vira para ele. */
    fun acordar() {
        if (viu < 0f) viu = 0f
    }

    /** Quem estava escondido salta para fora. Devolve se alguém saiu agora. */
    fun surgir(): Boolean {
        if (saiu >= 0f) return false
        saiu = 0f
        return vultos.any { it.escondido }
    }

    /** O herói foi embora: cada um volta ao que fazia. */
    fun acalmar() {
        viu = -1f
    }

    fun atualizar(segundos: Float) {
        t += segundos
        if (viu >= 0f) viu += segundos
        if (saiu >= 0f) saiu += segundos
    }

    /** Se algum monstro à vista está a menos de [raio] pixels de ([x], [y]): ele viu o herói, venha de onde vier. */
    fun percebe(x: Float, y: Float, raio: Float): Boolean =
        vultos.any { v -> (!v.escondido || saiu >= 0f) && !v.dormindo && (v.x - x) * (v.x - x) + (v.y - y) * (v.y - y) < raio * raio }

    /**
     * O ponto que a câmera mostra enquanto o herói, em ([hx], [hy]), chega: o meio entre ele e os monstros, se couber
     * todo mundo; senão, só os monstros. Numa missão principal, o chefe, de frente.
     */
    fun enquadramento(hx: Float, hy: Float): Pair<Float, Float> {
        val chefe = vultos.maxBy { Bichos.de(it.especie).altura }
        if (missao.principal) return chefe.x to chefe.y - Bichos.de(chefe.especie).altura / 2f
        val x0 = vultos.minOf { it.x }
        val x1 = vultos.maxOf { it.x }
        val y0 = vultos.minOf { it.y - Bichos.de(it.especie).altura }
        val y1 = vultos.maxOf { it.y }
        return entre((hx + (x0 + x1) / 2f) / 2f, x1 - AO_LADO, x0 + AO_LADO) to entre((hy - MEIO_DO_HEROI + (y0 + y1) / 2f) / 2f, y1 - ACIMA, y0 + ACIMA)
    }

    /**
     * Quem aparece agora, para a fila do mapa. O herói está em ([hx], [hy]); [prontos], ele já disse "Lutar" e eles se
     * armam para o golpe. Cada um entra também em [emPe], para a sombra dele, e [pes] põe a grama na frente dos pés.
     */
    fun atores(
        p: Pincel, emPe: MutableList<EmPe>, hx: Float, hy: Float, prontos: Boolean, penumbra: Int, pes: (Int, Int, Int) -> Unit, aparece: (Float, Float) -> Boolean,
    ): List<Ator> = vultos.mapNotNull { v ->
        if (!aparece(v.x, v.y)) return@mapNotNull null
        // Os escondidos saltam um depois do outro.
        val surgiu = if (!v.escondido || prontos) SURGE else if (saiu < 0f) -1f else saiu - ESPERA - v.fase * 0.16f
        if (surgiu < 0f) return@mapNotNull null
        val (x, y, andando) = lugar(v)
        Ator((y + 3f).toInt(), desenhar(p, v, x, y, andando, surgiu, hx, hy, prontos, penumbra, emPe, pes))
    }

    /** [valor] entre [de] e [ate]; se os monstros não cabem (e [de] passa de [ate]), o meio deles. */
    private fun entre(valor: Float, de: Float, ate: Float): Float = if (de > ate) (de + ate) / 2f else valor.coerceIn(de, ate)

    /** Onde [v] está agora, e se está andando: enquanto não vê o herói, quem anda passeia e quem voa faz a roda. */
    private fun lugar(v: Vulto): Triple<Float, Float, Boolean> {
        if (v.dormindo || viu >= 0f || missao.principal) return Triple(v.x, v.y, false)
        if (Bichos.jeito(v.especie) == Jeito.VOA) {
            val a = t * 1.2f + v.fase * 2.1f
            return Triple(v.x + cos(a) * 9f, v.y + sin(a) * 4f, true)
        }
        // Uns segundos parado de um lado, uma caminhada curta, uns segundos parado do outro.
        val ciclo = (t + v.fase * 1.7f) % CICLO
        val k = when {
            ciclo < 2.2f -> 0f
            ciclo < 3.2f -> ciclo - 2.2f
            ciclo < 5.4f -> 1f
            else -> 1f - (ciclo - 5.4f).coerceAtMost(1f)
        }
        return Triple(v.x + (k - 0.5f) * PASSEIO, v.y, k > 0f && k < 1f)
    }

    private fun desenhar(
        p: Pincel, v: Vulto, x: Float, y: Float, andando: Boolean, surgiu: Float, hx: Float, hy: Float, prontos: Boolean, penumbra: Int,
        emPe: MutableList<EmPe>, pes: (Int, Int, Int) -> Unit,
    ): () -> Unit {
        val e = v.especie
        val jeito = Bichos.jeito(e)
        val bicho = Bichos.de(e)
        val ciclo = (t + v.fase * 1.7f) % CICLO
        val esquerda = when {
            v.dormindo && viu < 0f -> v.fase % 2 == 0
            viu >= 0f || abs(hx - x) + abs(hy - y) < PERTO -> hx < x
            jeito == Jeito.VOA -> sin(t * 1.2f + v.fase * 2.1f) > 0f
            else -> ciclo >= 5.4f || ciclo < 2.2f
        }
        val gesto = when {
            v.dormindo && !prontos -> Gesto.DORMINDO
            prontos -> Gesto.ARMANDO
            jeito == Jeito.VOA || jeito == Jeito.BOIA -> Bichos.batendo(e, t, v.fase)
            andando -> if ((t * 7f + v.fase).toInt() % 2 == 0) Gesto.PARADO else Gesto.ANDANDO
            // Parado, ele também respira.
            (t + v.fase * 0.4f) % 2.2f < 0.2f -> Gesto.ANDANDO
            else -> Gesto.PARADO
        }
        val f = bicho[gesto]
        val px = x.roundToInt()
        val py = y.roundToInt()
        // No ar: o voo, o pulo de quem viu o herói e o salto de quem saiu do esconderijo.
        val voo = when (jeito) {
            Jeito.VOA -> VOO + (sin(t * 5f + v.fase) * 1.5f).roundToInt()
            Jeito.BOIA -> 5 + (sin(t * 3f + v.fase) * 1.5f).roundToInt()
            else -> 0
        }
        val salto = when {
            v.escondido -> Cinema.fase(surgiu, 0f, SALTO).let { k -> (sin(k * PI.toFloat()) * 13f).roundToInt() }
            v.dormindo -> 0
            else -> Cinema.fase(viu - v.fase * 0.07f, 0f, 0.3f).let { k -> (sin(k * PI.toFloat()) * 5f).roundToInt() }
        }
        val largo = Bichos.sombra(e, 0f).first
        emPe += EmPe(f, px, py, esquerda, voo + salto, largo + 0.5f, voa = voo > 0)
        return {
            if (v.escondido && surgiu < SURGE) poeira(p, px, py, surgiu, bicho.base)
            if (gesto != Gesto.DORMINDO) Bichos.porBaixo(p, e, px, py, t)
            Bichos.aro(p, f, px, py - voo - salto, esquerda, penumbra)
            // Quem salta do esconderijo é só um vulto escuro no começo; as cores vêm no alto do pulo.
            f.desenhar(p, px, py - voo - salto, esquerda, if (v.escondido && surgiu < SALTO * 0.4f) ESCURO else null)
            if (gesto != Gesto.DORMINDO) Bichos.porCima(p, e, px, py - voo - salto, esquerda, t, v.fase + 3)
            if (voo + salto == 0) pes(px, py, largo + 1)
        }
    }

    /** A terra (e as folhas) que voam quando ele sai de onde estava. */
    private fun poeira(p: Pincel, x: Int, y: Int, s: Float, base: Int) {
        val k = s / SURGE
        for (i in 0 until 9) {
            val a = PI.toFloat() * (i + 0.5f) / 9f
            val d = (base + 9f) * Cinema.suave(k)
            val px = (x + cos(a) * d).roundToInt()
            val py = (y - sin(a) * d * 0.55f + k * k * 5f).roundToInt()
            p.circuloCheio(px, py, if (i % 2 == 0) 2 else 1, Cor.comAlfa(TERRA[i % TERRA.size], (210 * (1f - k)).toInt()))
        }
    }

    private companion object {
        /** Segundos entre a hora de sair e o primeiro salto. */
        const val ESPERA = 0.35f
        const val SALTO = 0.4f

        /** Quanto dura a aparição inteira. */
        const val SURGE = 0.7f
        const val CICLO = 6.4f

        /** Quantos pixels ele anda para lá e para cá. */
        const val PASSEIO = 9f

        /** A que distância ele acompanha o herói com os olhos, em pixels. */
        const val PERTO = 84f
        const val VOO = 10
        const val MEIO_DO_HEROI = 11f

        /** Até quantos pixels do meio da câmera um monstro ainda aparece inteiro, com a caixa de texto aberta. */
        const val AO_LADO = 78f
        const val ACIMA = 40f
        val ESCURO = Cor.rgb(0x18121C)
        val TERRA = intArrayOf(Cor.rgb(0x8A6A48), Cor.rgb(0xB89468), Cor.rgb(0x5C7C3C))
    }
}
