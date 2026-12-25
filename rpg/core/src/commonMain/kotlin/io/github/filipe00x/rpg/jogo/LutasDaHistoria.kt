package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie
import io.github.filipe00x.rpg.mundo.EstradaReal
import io.github.filipe00x.rpg.mundo.Regiao

/** As lutas da história depois do prólogo (as do prólogo estão em [Encontros]): nelas não dá para fugir. */
internal object LutasDaHistoria {
    /** Três acima de quem chega do Bosque: o Kazan bate mais forte do que parece. */
    const val NIVEL_DO_DUELO = 78

    /**
     * O duelo com o Kazan, no pátio da Guilda. Enquanto quem luta com arma na mão não tem golpes próprios, ele põe
     * na frente do herói as armaduras de treino da Guilda.
     */
    val DUELO: Encontro = emLeque(
        "duelo", "O duelo no pátio", Regiao.ESTRADA_REAL, EstradaReal.PATIO.first, EstradaReal.PATIO.second, 1f, 0f,
        listOf(Especie.ESPANTALHO, Especie.BONECO, Especie.ESPANTALHO), nivel = NIVEL_DO_DUELO, podeFugir = false, semente = 17,
    )
}
