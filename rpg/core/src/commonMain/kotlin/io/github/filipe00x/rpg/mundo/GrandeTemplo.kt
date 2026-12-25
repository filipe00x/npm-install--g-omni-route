package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * O Grande Templo da Aurora, em Valcoroa, 37×26 tiles. A nave de mármore, a oeste, com o tapete vermelho entre os
 * bancos, os vitrais e o altar do Hierofante; e a biblioteca, a leste, onde o Frei Lourenço escreve a *Crônica dos
 * Selos* e perde os óculos.
 */
object GrandeTemplo {
    const val ID = "templo"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 9 to 22

    /** No meio da biblioteca, na frente do atril. */
    val BIBLIOTECA = 27 to 15

    private val OURO = Cor.rgb(0xF8E0A0)
    private val VIDROS = listOf(Cor.rgb(0xF8B070), Cor.rgb(0xB890F0), Cor.rgb(0x90D8B0))

    val mapa: MapaRegiao by lazy {
        Construtor(37, 26, Bioma.TEMPLO, fundo = Solo.PAREDE, base = Solo.LADRILHO, semente = 32).run {
            // ---- A nave, a biblioteca e o corredor entre as duas.
            area(Solo.LADRILHO, 3, 6, 14, 17)
            area(Solo.LADRILHO, 8, 23, 4, 3)
            area(Solo.LADRILHO, 17, 14, 4, 2)
            area(Solo.MADEIRA, 20, 8, 14, 13)
            area(Solo.TAPETE, 9, 9, 2, 14)
            area(Solo.TAPETE, 7, 8, 6, 2)
            area(Solo.TAPETE, 25, 13, 5, 4)

            // ---- A nave: o altar, as colunas, os bancos dos fiéis e os vitrais.
            por(Salas.ALTAR, 8, 6, w = 4, tipo = TipoDeObjeto.PEDRA)
            varios(Salas.CANDELABRO, TipoDeObjeto.CERCA, 7 to 6, 12 to 6)
            for (l in listOf(10, 14, 18)) varios(Salas.coluna(Salas.Cores.TEMPLO), TipoDeObjeto.PEDRA, 4 to l, 15 to l)
            for (l in listOf(12, 14, 16, 18, 20)) varios(Salas.BANCO, TipoDeObjeto.CERCA, 6 to l, 12 to l, w = 2)
            for ((i, c) in listOf(4, 6, 13, 15).withIndex()) por(Salas.vitral(i), c, 5)
            varios(Salas.pano(Salas.Cores.TEMPLO), TipoDeObjeto.ENFEITE, 3 to 5, 16 to 5)

            // ---- A biblioteca: as estantes no fundo e no meio, o atril, a mesa e os livros pelo chão.
            for ((i, c) in listOf(21, 23, 25, 28, 30, 32).withIndex()) por(Salas.estante(variante = i), c, 8, w = 2, tipo = TipoDeObjeto.PEDRA)
            for ((i, onde) in listOf(20 to 12, 22 to 12, 31 to 12, 20 to 18, 22 to 18, 31 to 17).withIndex()) {
                por(Salas.estante(variante = i + 1), onde.first, onde.second, w = 2, tipo = TipoDeObjeto.PEDRA)
            }
            por(Salas.ATRIL, 27, 12, tipo = TipoDeObjeto.CERCA)
            por(Salas.MESA, 28, 18, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Salas.BANCO, 24, 19, w = 2, tipo = TipoDeObjeto.CERCA)
            varios(Salas.LIVROS, TipoDeObjeto.CERCA, 26 to 9, 24 to 13, 30 to 14, 26 to 18, 33 to 15, 22 to 20, 33 to 20, 30 to 10)
            por(Salas.CANDELABRO, 27, 8, tipo = TipoDeObjeto.CERCA)
            bau("biblioteca", 33, 18)

            // ---- A luz: os vitrais pintam o chão, e as velas fazem o resto.
            for ((i, c) in listOf(4, 6, 13, 15).withIndex()) lume(c, 7, VIDROS[i % 3], raio = 34, dy = 12)
            lume(8, 6, OURO, raio = 58, dx = 32)
            for ((c, l) in listOf(7 to 6, 12 to 6, 27 to 8)) lume(c, l, OURO, raio = 34, dy = -10)
            for ((c, l) in listOf(27 to 12, 28 to 18, 23 to 15, 32 to 14)) lume(c, l, OURO, raio = 40)
            por(Construcoes.LUZ_DA_SAIDA, 8, 24, w = 4, h = 2, noChao = true)
            lume(9, 24, Cor.rgb(0xF8F0D0), raio = 38, dx = 16)

            morador(Personagem.ENSO, 11, 10, raio = 1)
            morador(Personagem.LOURENCO, 28, 14)

            passagem(
                "saida.templo", "Porta do Templo", TipoDePonto.PASSAGEM, 7, 25, 6, 1, 9, 23,
                Triple(EstradaReal.ID, EstradaReal.DO_TEMPLO.first, EstradaReal.DO_TEMPLO.second),
            )
            zona("Biblioteca do Templo", 19, 5, 18, 18)
            zona("Grande Templo", 0, 0, 37, 26)
            lugar(Lugar("Porta do Templo", "De volta à rua", TipoLugar.SAIDA, 9, 25, resumo = "Para a rua"))

            fechar(ID, "Grande Templo", Regiao.ESTRADA_REAL.faixa, ENTRADA, interior = true, clima = Clima.POEIRA, penumbra = 46)
        }
    }
}
