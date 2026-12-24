package io.github.filipe00x.rpg.telas

import io.github.filipe00x.rpg.arte.Bicho
import io.github.filipe00x.rpg.arte.Figura
import io.github.filipe00x.rpg.arte.Gesto
import io.github.filipe00x.rpg.arte.Monstros
import io.github.filipe00x.rpg.arte.Paleta
import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.combate.Estado
import io.github.filipe00x.rpg.combate.Inimigo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.gfx.Pincel
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/** Como o corpo de um monstro sai do lugar. */
internal enum class Jeito {
    /** Com os pés no chão, um depois do outro. */
    ANDA,

    /** Batendo as asas sem parar. */
    VOA,

    /** Aos pulos: encolhe no chão, estica no alto. */
    PULA,

    /** Sem asas e sem pés: o corpo ondula no ar. */
    BOIA,
}

/**
 * O corpo de cada espécie e o que ele faz em cada momento. A luta e o mapa desenham os monstros por aqui: o gesto vem
 * do que o monstro está fazendo, e cada um tem ainda um enfeite vivo (a brasa do cão, a névoa da enguia).
 */
internal object Bichos {
    fun de(e: Especie): Bicho = when (e) {
        Especie.JAVALI -> Monstros.JAVALI
        Especie.ESPANTALHO -> Monstros.ESPANTALHO
        Especie.CORVO -> Monstros.CORVO
        Especie.DIABRETE -> Monstros.DIABRETE
        Especie.BONECO -> Monstros.BONECO
        Especie.FAGULHO -> Monstros.FAGULHO
        Especie.ARANHICO -> Monstros.ARANHICO
        Especie.LOBO_SOMBRIO -> Monstros.LOBO_SOMBRIO
        Especie.TOCO_RAIVOSO -> Monstros.TOCO_RAIVOSO
        Especie.VAGEM_CUSPIDEIRA -> Monstros.VAGEM_CUSPIDEIRA
        Especie.BUFAMOFO -> Monstros.BUFAMOFO
        Especie.CERVO_NEGRO -> Monstros.CERVO_NEGRO
        Especie.TECELA -> Monstros.TECELA
        Especie.ELMO_SALTADOR -> Monstros.ELMO_SALTADOR
        Especie.ARMADURA_ERRANTE -> Monstros.ARMADURA_ERRANTE
        Especie.BESTEIRO_DE_LATA -> Monstros.BESTEIRO_DE_LATA
        Especie.CAO_INFERNAL -> Monstros.CAO_INFERNAL
        Especie.GARGULA -> Monstros.GARGULA
        Especie.CAVALEIRO_SOMBRIO -> Monstros.CAVALEIRO_SOMBRIO
        Especie.BARAO -> Monstros.BARAO
        Especie.GOSMA -> Monstros.GOSMA
        Especie.CAGADO_MORDEDOR -> Monstros.CAGADO_MORDEDOR
        Especie.ENGUIA -> Monstros.ENGUIA
        Especie.FATUO -> Monstros.FATUO
        Especie.PESCADOR_AFOGADO -> Monstros.PESCADOR_AFOGADO
        Especie.BRUXA -> Monstros.BRUXA
    }

    fun jeito(e: Especie): Jeito = when (e) {
        Especie.CORVO, Especie.DIABRETE, Especie.FAGULHO, Especie.GARGULA -> Jeito.VOA
        Especie.ENGUIA, Especie.FATUO -> Jeito.BOIA
        Especie.ELMO_SALTADOR, Especie.GOSMA -> Jeito.PULA
        else -> Jeito.ANDA
    }

    /** Quantas vezes por segundo as asas (ou as ondas do corpo) mudam de posição: quem é maior bate mais devagar. */
    private fun batidas(e: Especie): Float = when (e) {
        Especie.CORVO -> 9f
        Especie.DIABRETE -> 8f
        Especie.GARGULA, Especie.FATUO -> 6f
        Especie.FAGULHO -> 5f
        else -> 3.5f
    }

    /** Quem voa ou boia nunca para: o quadro vem do tempo [t]. Cada um no seu compasso, pela [fase]. */
    fun batendo(e: Especie, t: Float, fase: Int): Gesto = if ((t * batidas(e) + fase * 0.6f).toInt() % 2 == 0) Gesto.PARADO else Gesto.ANDANDO

    /** O pulo de quem anda aos pulos, de 0 (no chão) a 1 (no alto), na [volta] do pulo em radianos. */
    fun pulo(volta: Float): Float = abs(sin(volta))

    /** O gesto de [m] na luta, no segundo [t] dela. */
    fun gesto(m: Inimigo, t: Float): Gesto = when {
        m.estado == Estado.DORMINDO -> Gesto.DORMINDO
        m.quebrado || m.estado == Estado.TONTO || m.estado == Estado.DESCANSANDO -> Gesto.CANSADO
        m.estado == Estado.PREPARANDO -> Gesto.ARMANDO
        m.estado == Estado.ATACANDO -> Gesto.GOLPE
        // Congelado, ele fica como estava, sem bater asa nem trocar o pé.
        m.congelado > 0f -> Gesto.PARADO
        else -> when (jeito(m.especie)) {
            Jeito.VOA, Jeito.BOIA -> batendo(m.especie, t, m.nivel + (if (m.lado > 0f) 1 else 0))
            Jeito.PULA -> if (pulo(m.angulo * VOLTAS_DO_PULO) > 0.45f) Gesto.ANDANDO else Gesto.PARADO
            Jeito.ANDA -> pelaPassada(m.especie, m.x, m.y)
        }
    }

    /** O pé que está na frente sai do lugar em que o bicho está: ele só troca de pé quando anda, e o pé não escorrega. */
    fun pelaPassada(e: Especie, x: Float, y: Float): Gesto {
        val passada = max(4.5f, de(e).base * 0.62f)
        val n = floor(x / passada).toInt() + floor(y / (passada * 0.8f)).toInt()
        return if (n and 1 == 0) Gesto.PARADO else Gesto.ANDANDO
    }

    fun figura(m: Inimigo, t: Float): Figura = de(m.especie)[gesto(m, t)]

    /** Quantos pixels o corpo de [m] está acima da sombra por causa do pulo de quem anda aos pulos. */
    fun saltinho(m: Inimigo): Int = when {
        jeito(m.especie) != Jeito.PULA || m.congelado > 0f || m.preso > 0f -> 0
        m.estado == Estado.ANDANDO -> (pulo(m.angulo * VOLTAS_DO_PULO) * ALTURA_DO_PULINHO).roundToInt()
        m.estado == Estado.ATACANDO -> 4
        else -> 0
    }

    /** Metade da largura e metade da altura da sombra de [e], com o corpo [noAr] pixels acima do chão. */
    fun sombra(e: Especie, noAr: Float): Pair<Int, Int> {
        // Quem está no alto tem a sombra menor.
        val rx = (de(e).base + 1 - if (noAr > 8f) 1 else 0).coerceAtLeast(3)
        return rx to max(1, if (e.voa) rx / 4 else rx / 3)
    }

    /**
     * Um fio de luz em volta do corpo, num lugar de [penumbra] (0 a 255): sem ele, um bicho escuro some no chão da
     * caverna. Vai antes do corpo.
     */
    fun aro(p: Pincel, f: Figura, x: Int, y: Int, esquerda: Boolean, penumbra: Int) {
        if (penumbra < ESCURO_DEMAIS) return
        f.desenhar(p, x - 1, y, esquerda, ARO)
        f.desenhar(p, x + 1, y, esquerda, ARO)
        f.desenhar(p, x, y - 1, esquerda, ARO)
    }

    // ---- Os enfeites vivos -------------------------------------------------------------------------------------

    private val BRASA = intArrayOf(Cor.rgb(0xE8601C), Cor.rgb(0xFFA040), Cor.rgb(0xB02A18))
    private val NEVOA = Cor.rgb(0xDCE8EC)
    private val VERDE_FRIO = intArrayOf(Cor.rgb(0x9CF0C0), Cor.rgb(0x58C890), Cor.rgb(0xE0FFE8))
    private val MOFO = Cor.rgb(0xD888B0)
    private val CALDO = intArrayOf(Cor.rgb(0x88C038), Cor.rgb(0xB8E858))
    private val FUMO = Cor.rgb(0x18141A)
    private val FERRUGEM = Cor.rgb(0x9C5028)

    /** O que fica embaixo do corpo: a névoa em que a enguia nada, o clarão frio do fátuo no chão. */
    fun porBaixo(p: Pincel, e: Especie, x: Int, y: Int, t: Float) {
        when (e) {
            Especie.ENGUIA -> for (i in 0 until 4) {
                val anda = ((t * 5f + i * 13f) % 44f) - 22f
                val alfa = (90f * (1f - abs(anda) / 22f)).toInt()
                p.elipseCheia(x + anda.roundToInt(), y - 2 + i % 2 * 2, 8, 3, Cor.comAlfa(NEVOA, alfa))
            }
            Especie.FATUO -> {
                val r = 11 + (sin(t * 7f) * 1.5f).roundToInt()
                p.elipseCheia(x, y, r, r / 2, Cor.comAlfa(VERDE_FRIO[1], 45))
                p.elipseCheia(x, y, r - 4, (r - 4) / 2, Cor.comAlfa(VERDE_FRIO[0], 55))
            }
            else -> Unit
        }
    }

    /** O que sai do corpo o tempo todo. ([x], [y]) são os pés e [f] é a figura que acabou de ser desenhada. */
    fun porCima(p: Pincel, e: Especie, x: Int, y: Int, esquerda: Boolean, t: Float, fase: Int) {
        val b = de(e)
        val lado = if (esquerda) -1 else 1
        when (e) {
            Especie.CAO_INFERNAL -> solta(p, x - lado * 3, y - b.altura + 6, 3, 9f, 8, 1.3f, t, fase, BRASA)
            Especie.FAGULHO -> solta(p, x, y - b.altura / 2, 4, 18f, 14, 1f, t, fase, BRASA)
            Especie.FATUO -> solta(p, x, y - 10, 3, 12f, 7, 1.1f, t, fase, VERDE_FRIO)
            Especie.BRUXA -> solta(p, x - lado * 20, y - b.altura + 10, 3, 10f, 5, 0.9f, t, fase, CALDO)
            Especie.BUFAMOFO -> for (i in 0 until 2) {
                val k = (t * 0.45f + i * 0.5f + fase * 0.3f) % 1f
                val px = x - 8 + i * 15 + (sin(k * 7f + i) * 2.5f).roundToInt()
                p.ponto(px, y - 14 - (k * 9f).toInt(), Cor.comAlfa(MOFO, (190 * (1f - k)).toInt()))
            }
            Especie.CAVALEIRO_SOMBRIO -> for (i in 0 until 3) {
                val k = (t * 0.8f + i * 0.33f + fase * 0.2f) % 1f
                p.circuloCheio(x - lado * 4 + (sin(k * 5f + i * 2f) * 3f).roundToInt(), y - 14 - (k * 13f).toInt(), if (k < 0.5f) 1 else 0, Cor.comAlfa(FUMO, (150 * (1f - k)).toInt()))
            }
            Especie.BARAO, Especie.ARMADURA_ERRANTE -> {
                val k = (t * 0.7f + fase * 0.37f) % 1f
                p.ponto(x + (fase * 5 + (t * 0.7f + fase * 0.37f).toInt() * 7).mod(13) - 6, y - b.altura / 2 + (k * b.altura / 2f).toInt(), Cor.comAlfa(FERRUGEM, (220 * (1f - k)).toInt()))
            }
            else -> Unit
        }
    }

    /** [quantas] fagulhas que sobem [alto] pixels e somem, espalhadas por [larga] pixels para cada lado. */
    private fun solta(p: Pincel, x: Int, y: Int, quantas: Int, alto: Float, larga: Int, pressa: Float, t: Float, fase: Int, cores: IntArray) {
        for (i in 0 until quantas) {
            val volta = t * pressa + i / quantas.toFloat() + fase * 0.17f
            val k = volta % 1f
            val nasce = Cinema.sorte(i + volta.toInt() * 7, fase) * 2f - 1f
            val px = x + (nasce * larga + sin(k * 6f + i) * 1.5f).roundToInt()
            p.ponto(px, y - (k * alto).toInt(), Cor.comAlfa(cores[(i + volta.toInt()).mod(cores.size)], (235 * (1f - k)).toInt()))
        }
    }

    // ---- A boca, a besta, a concha: de onde o tiro sai ------------------------------------------------------------

    /** De onde sai o tiro de [e], armado: quantos pixels à frente dos pés e quantos acima deles. */
    fun boca(e: Especie): Pair<Int, Int> = when (e) {
        Especie.DIABRETE -> 8 to 14
        // A ponta do forcado, erguido atrás da cabeça.
        Especie.FAGULHO -> -19 to 49
        Especie.VAGEM_CUSPIDEIRA -> 9 to 22
        Especie.BESTEIRO_DE_LATA -> 9 to 8
        Especie.ENGUIA -> 20 to 28
        Especie.FATUO -> 0 to 34
        Especie.BRUXA -> -23 to 80
        else -> 8 to 12
    }

    /** Radianos do pulo por radiano da volta que o bicho dá em torno do herói (a volta anda a 1,6 por segundo). */
    private const val VOLTAS_DO_PULO = 4.6f
    private const val ALTURA_DO_PULINHO = 7f

    /** Meia volta: um pulo inteiro. */
    const val UM_PULO = PI.toFloat()

    /** A partir de quanta penumbra os corpos ganham o [aro], e a cor dele. */
    private const val ESCURO_DEMAIS = 60
    private val ARO = Cor.comAlfa(Cor.rgb(0xB4B0CC), 120)

    /** A cor das sombras no mapa. */
    val SOMBRA = Cor.comAlfa(Paleta.PRETO, 70)
}
