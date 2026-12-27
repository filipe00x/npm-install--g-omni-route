package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * A sala do trono do Castelo de Valcoroa, 20×21 tiles: o tapete azul entre as colunas, as armaduras dos capitães
 * encostadas nas paredes (falta uma) e o trono, que o Rei Hidemaro usa mais por baixo do que por cima.
 */
object CasteloDeValcoroa {
    const val ID = "castelo"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 9 to 17

    private val VELA = Cor.rgb(0xF8E0A8)

    val mapa: MapaRegiao by lazy {
        Construtor(20, 21, Bioma.PALACIO, fundo = Solo.PAREDE, base = Solo.LADRILHO, semente = 33).run {
            area(Solo.LADRILHO, 3, 6, 14, 12)
            area(Solo.LADRILHO, 8, 18, 4, 3)
            area(Solo.TAPETE, 9, 7, 2, 11)
            area(Solo.TAPETE, 7, 6, 6, 3)

            val azul = Salas.Cores.VALCOROA
            por(Salas.trono(azul), 9, 6, w = 2, tipo = TipoDeObjeto.PEDRA)
            for (l in listOf(9, 12, 15)) varios(Salas.coluna(azul), TipoDeObjeto.PEDRA, 5 to l, 14 to l)
            varios(Salas.pano(azul), TipoDeObjeto.ENFEITE, 4 to 5, 7 to 5, 12 to 5, 15 to 5)
            varios(Salas.CANDELABRO, TipoDeObjeto.CERCA, 7 to 7, 12 to 7)
            // As armaduras dos capitães. A do canto deixou só o pedestal.
            varios(Cidades.ARMADURA_VAZIA, TipoDeObjeto.PEDRA, 3 to 8, 3 to 12, 16 to 12, 3 to 16, 16 to 16)
            monumento(
                "pedestal", "Pedestal vazio", Cidades.MARCO_DA_ESTRADA, 16, 8, 1, 1,
                "'Capitão Mamoru, da guarda de Valcoroa.' No pó do pedestal, a marca de duas botas. Elas apontam para a porta.",
            )

            for ((c, l) in listOf(7 to 7, 12 to 7)) lume(c, l, VELA, raio = 44, dy = -10)
            lume(9, 6, VELA, raio = 40, dx = 16)
            for (c in listOf(4, 15)) lume(c, 11, Cor.rgb(0xA8C8F8), raio = 34)
            por(Construcoes.LUZ_DA_SAIDA, 8, 19, w = 4, h = 2, noChao = true)
            lume(9, 19, Cor.rgb(0xF0F0E0), raio = 38, dx = 16)

            morador(Personagem.HIDEMARO, 10, 9, raio = 3, velocidade = 2.2f)

            passagem(
                "saida.castelo", "Porta do Castelo", TipoDePonto.PASSAGEM, 7, 20, 6, 1, 9, 18,
                Triple(EstradaReal.ID, EstradaReal.DO_CASTELO.first, EstradaReal.DO_CASTELO.second),
            )
            zona("Sala do Trono", 0, 0, 20, 21)
            lugar(Lugar("Porta do Castelo", "De volta à rua", TipoLugar.SAIDA, 9, 20, resumo = "Para a rua"))

            fechar(ID, "Castelo de Valcoroa", Regiao.ESTRADA_REAL.faixa, ENTRADA, interior = true, penumbra = 44)
        }
    }
}
