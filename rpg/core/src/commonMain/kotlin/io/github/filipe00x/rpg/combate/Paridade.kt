package io.github.filipe00x.rpg.combate

import io.github.filipe00x.rpg.arte.Tier
import io.github.filipe00x.rpg.itens.Forca

/**
 * As medidas de par: como seria um herói no [nivel] com o equipamento que a loja da região vende. A vida dos
 * monstros e o dano deles são contados nessas medidas, então a luta dura o mesmo em todos os níveis.
 *
 * - **G**: o golpe automático da espada de par. A vida dos monstros é medida em G.
 * - **VR**: a vida de referência, a de um herói de couro de par. O dano dos monstros é medido em % de VR.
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

    /** O golpe padrão do nível: 6 × (1 + 0,035(n − 1)) × (1 + F/3). */
    fun golpe(nivel: Int): Float = 6f * (1f + 0.035f * (nivel - 1)) * (1f + fator(nivel) / 3f)

    /** A vida de referência do nível: 60 + 10n + 30F. */
    fun vidaDeReferencia(nivel: Int): Float = 60f + 10f * nivel + 30f * fator(nivel)

    /** Quanto o dano do monstro muda com [d] = nível do monstro − nível do herói: 10% por nível, de 0,4 a 1,6. */
    fun danoDoMonstro(d: Int): Float = (1f + 0.10f * d).coerceIn(0.4f, 1.6f)

    /** Quanto o dano do herói no monstro muda com [d] = nível do monstro − nível do herói: 6% por nível, de 0,64 a 1,36. */
    fun danoDoHeroi(d: Int): Float = (1f - 0.06f * d).coerceIn(0.64f, 1.36f)
}
