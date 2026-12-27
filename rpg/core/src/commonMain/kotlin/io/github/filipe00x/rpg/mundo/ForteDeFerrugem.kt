package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor

/**
 * O Forte de Ferrugem, no Ferro-Velho: 36×36 tiles. Do portão, um corredor de armaduras em pé leva ao pátio de
 * dentro: a oeste, a oficina, onde as peças se montam sozinhas; a leste, o depósito, com o que elas tomaram das
 * caravanas. No fundo, o salão, e no fim dele o trono de sucata do Barão.
 */
object ForteDeFerrugem {
    const val ID = "forte"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 17 to 31

    /** Onde ele começa a luta com o Barão, no tapete, de frente para o trono. */
    val HEROI_NA_ARENA = 18f to 13.5f

    private val BRASA = Cor.rgb(0xF09040)
    private val FERRUGEM = Cor.rgb(0xD87838)

    val mapa: MapaRegiao by lazy {
        Construtor(36, 36, Bioma.FERRUGEM, fundo = Solo.PAREDE, base = Solo.LADRILHO, semente = 34).run {
            // ---- O salão, o corredor, o pátio de dentro e as duas salas.
            area(Solo.LADRILHO, 8, 5, 20, 12)
            area(Solo.LADRILHO, 16, 17, 4, 17)
            area(Solo.LADRILHO, 13, 20, 10, 6)
            area(Solo.CASCALHO, 2, 19, 9, 8)
            area(Solo.LADRILHO, 11, 22, 2, 2)
            area(Solo.LADRILHO, 25, 19, 9, 8)
            area(Solo.LADRILHO, 23, 22, 2, 2)
            area(Solo.TAPETE, 17, 7, 2, 10)
            area(Solo.TAPETE, 15, 6, 6, 2)
            mancha(Solo.CASCALHO, 11f, 14f, 2.6f, 1.8f, sobre = setOf(Solo.LADRILHO))
            mancha(Solo.CASCALHO, 25f, 8f, 2.4f, 1.6f, sobre = setOf(Solo.LADRILHO))
            mancha(Solo.CASCALHO, 29f, 24f, 3f, 1.6f, sobre = setOf(Solo.LADRILHO))

            val ferro = Salas.Cores.FERRUGEM
            // ---- O salão do Barão: o trono, os panos rasgados e a guarda que não se mexe.
            por(Salas.trono(ferro), 17, 5, w = 2, tipo = TipoDeObjeto.PEDRA)
            varios(Cidades.SUCATA, TipoDeObjeto.CERCA, 14 to 5, 20 to 5, 9 to 15, 25 to 15, w = 2)
            varios(Salas.pano(ferro), TipoDeObjeto.ENFEITE, 10 to 4, 13 to 4, 22 to 4, 25 to 4)
            varios(Salas.coluna(ferro), TipoDeObjeto.PEDRA, 10 to 9, 25 to 9)
            varios(Salas.coluna(ferro, quebrada = true), TipoDeObjeto.PEDRA, 10 to 13, 25 to 13)
            varios(Cidades.ARMADURA_VAZIA, TipoDeObjeto.PEDRA, 8 to 6, 8 to 11, 27 to 6, 27 to 11)
            varios(Construcoes.BRASEIRO, TipoDeObjeto.CERCA, 13 to 6, 22 to 6, 11 to 16, 24 to 16)

            // ---- O corredor das armaduras.
            varios(Salas.pano(ferro), TipoDeObjeto.ENFEITE, 14 to 19, 21 to 19, 3 to 18, 9 to 18, 27 to 18, 31 to 18)
            varios(Cidades.ARMADURA_VAZIA, TipoDeObjeto.PEDRA, 16 to 18, 19 to 18, 16 to 28, 19 to 28)
            varios(Construcoes.BRASEIRO, TipoDeObjeto.CERCA, 13 to 25, 22 to 25)

            // ---- A oficina: as peças em cima da mesa, esperando quem as vista.
            varios(Salas.MESA, TipoDeObjeto.CERCA, 3 to 20, 7 to 20, w = 2)
            varios(Cidades.SUCATA, TipoDeObjeto.CERCA, 3 to 25, 8 to 25, w = 2)
            por(Salas.ARMEIRO, 5, 19, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Construcoes.BRASEIRO, 2, 22, tipo = TipoDeObjeto.CERCA)

            // ---- O depósito: a carga das caravanas.
            por(Construcoes.CARRINHO, 26, 19, w = 2, tipo = TipoDeObjeto.CERCA)
            varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 29 to 19, 30 to 19, 33 to 22, 25 to 26, 26 to 26)
            varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 32 to 19, 33 to 23, 31 to 26)
            varios(Salas.GRADE, TipoDeObjeto.CERCA, 33 to 20)
            bau("forte", 32, 25, pc = 31, pl = 25)

            // ---- A luz: os braseiros, os olhos das armaduras e a porta.
            for ((c, l) in listOf(13 to 6, 22 to 6, 11 to 16, 24 to 16, 13 to 25, 22 to 25, 2 to 22)) lume(c, l, BRASA, raio = 46, dy = 0)
            lume(17, 5, FERRUGEM, raio = 48, dx = 16)
            for ((c, l) in listOf(29 to 22, 6 to 23, 17 to 21)) lume(c, l, FERRUGEM, raio = 38)
            por(Construcoes.LUZ_DA_SAIDA, 16, 32, w = 4, h = 2, noChao = true)
            lume(17, 32, Cor.rgb(0xF0E0C0), raio = 38, dx = 16)

            passagem(
                "saida.forte", "Saída do forte", TipoDePonto.PASSAGEM, 15, 33, 6, 1, 17, 32,
                Triple(EstradaReal.ID, EstradaReal.DO_FORTE.first, EstradaReal.DO_FORTE.second),
            )
            zona("Salão do Barão", 6, 3, 24, 14, niveis = 135..135)
            zona("Oficina", 1, 17, 11, 11, niveis = 124..134)
            zona("Depósito", 24, 17, 11, 11, niveis = 124..134)
            zona("Corredor das Armaduras", 12, 17, 12, 18)
            lugar(Lugar("Saída do forte", "De volta ao Ferro-Velho", TipoLugar.SAIDA, 17, 33, resumo = "Para o Ferro-Velho"))

            fechar(ID, "Forte de Ferrugem", Regiao.ESTRADA_REAL.faixa, ENTRADA, interior = true, clima = Clima.POEIRA, penumbra = 88)
        }
    }
}
