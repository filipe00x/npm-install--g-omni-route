package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.itens.Forca
import io.github.filipe00x.rpg.jogo.Progressao
import kotlin.math.abs

/**
 * As medidas de par: como seria um herói no [nivel] com o equipamento que a loja da região vende. A vida dos
 * monstros e o dano deles são contados nessas medidas, então a luta dura o mesmo em todos os níveis.
 *
 * - **G**: o golpe automático da espada de par. A vida dos monstros é medida em G.
 * - **VR**: a vida de referência, a de um herói de couro de par. O dano dos monstros é medido em % de VR.
 *
 * As contas usam o poder do nível, L (veja [Progressao.poder]), e vão ×10: no nível 1, G = 80 e VR = 1.000; no
 * 1000, G = 643 e VR = 11.860.
 */
object Paridade {
    /** O tier de par: o último que o herói já pode comprar antes deste nível (no nível 1, o T1). */
    fun tier(nivel: Int): Tier {
        var t = 0
        for (i in Forca.NIVEL_MINIMO.indices) if (Forca.NIVEL_MINIMO[i] < nivel) t = i
        return Tier.entries[t]
    }

    /** O fator dos atributos do tier de par. */
    fun fator(nivel: Int): Float = Forca.FATORES[tier(nivel).ordinal]

    /** O golpe padrão do nível: 10 × 6 × (1 + 0,035(L − 1)) × (1 + F/3). */
    fun golpe(nivel: Int): Float = 60f * (1f + 0.035f * (Progressao.poder(nivel) - 1f)) * (1f + fator(nivel) / 3f)

    /** A vida de referência do nível: 10 × (60 + 10L + 30F). */
    fun vidaDeReferencia(nivel: Int): Float = 10f * (60f + 10f * Progressao.poder(nivel) + 30f * fator(nivel))

    /** A diferença de poder (dL) entre o monstro e o herói: positiva quando o monstro é mais forte. */
    fun diferenca(nivelDoMonstro: Int, nivelDoHeroi: Int): Float = Progressao.diferenca(nivelDoHeroi, nivelDoMonstro)

    /** Quanto o dano do monstro muda com [dL] (veja [diferenca]): 10% por ponto de poder, de 0,4 a 1,6. */
    fun danoDoMonstro(dL: Float): Float = (1f + 0.10f * dL).coerceIn(0.4f, 1.6f)

    /** Quanto o dano do herói no monstro muda com [dL] (veja [diferenca]): 6% por ponto de poder, de 0,64 a 1,36. */
    fun danoDoHeroi(dL: Float): Float = (1f - 0.06f * dL).coerceIn(0.64f, 1.36f)

    /** Um número de vida ou dano como na tela: inteiro, com ponto de milhar (12.700). */
    fun milhar(n: Int): String {
        val s = abs(n).toString()
        val b = StringBuilder()
        for (i in s.indices) {
            if (i > 0 && (s.length - i) % 3 == 0) b.append('.')
            b.append(s[i])
        }
        return if (n < 0) "-$b" else b.toString()
    }
}
