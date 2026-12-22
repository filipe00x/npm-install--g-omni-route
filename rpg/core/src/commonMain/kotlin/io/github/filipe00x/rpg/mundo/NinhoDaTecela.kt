package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor

/**
 * O Ninho da Tecelã de Sombras, no sudeste do Bosque: 34×32 tiles. Da boca, um corredor de raízes sobe até a
 * encruzilhada: a oeste, a despensa, com os casulos em fila; a leste, a câmara dos fios, onde ficou o que ela tomou
 * dos viajantes. No fundo, a grande teia, no chão e nas paredes, onde ela espera.
 */
object NinhoDaTecela {
    const val ID = "ninho"

    /** Onde o herói aparece ao entrar. */
    val ENTRADA = 16 to 29

    /** Onde ele começa a luta com a Tecelã, já na câmara grande, e o meio dela. */
    val HEROI_NA_ARENA = 16.5f to 11.5f
    val CENTRO_DA_ARENA = 16.5f to 8.5f

    private val ROXO = Cor.rgb(0xB070F0)
    private val DOURADO = Cor.rgb(0xF8D860)

    val mapa: MapaRegiao by lazy {
        Construtor(34, 32, Bioma.NINHO, fundo = Solo.PAREDE, semente = 12).run {
            // ---- As salas e os corredores.
            mancha(Solo.ROCHA, 16.5f, 8.5f, 11.5f, 6f)
            trilha(4, 16 to 13, 16 to 18, 15 to 22, 16 to 30, solo = Solo.ROCHA)
            mancha(Solo.ROCHA, 6.5f, 20f, 4.8f, 3.6f)
            trilha(2, 6 to 20, 15 to 19, solo = Solo.ROCHA)
            mancha(Solo.ROCHA, 27.5f, 20.5f, 4.6f, 4f)
            trilha(2, 16 to 22, 27 to 21, solo = Solo.ROCHA)
            mancha(Solo.ARADA, 6.5f, 20.5f, 3f, 2f)
            mancha(Solo.CASCALHO, 27.5f, 21f, 2.6f, 1.8f)

            // ---- A grande teia da câmara, no chão, e os casulos em volta dela.
            por(Marcos.TEIA_GIGANTE, 13, 5, w = 8, h = 6, noChao = true)
            varios(Natureza.TEIA_NO_CHAO, TipoDeObjeto.ENFEITE, 9 to 6, 22 to 9, 10 to 11, w = 2, h = 2, noChao = true)
            varios(Natureza.CASULO, TipoDeObjeto.PEDRA, 8 to 6, 25 to 6, 9 to 11, 24 to 11)
            varios(Natureza.TEIA, TipoDeObjeto.CERCA, 6 to 8, 26 to 8, w = 2)
            varios(Natureza.PICO_DE_ROCHA, TipoDeObjeto.PEDRA, 13 to 4, 20 to 4, 7 to 10, 26 to 11, 14 to 20, 19 to 26)
            // Os olhos dela, no fundo: a fenda por onde a Tecelã desce.
            por(Natureza.TEIA, 16, 3, w = 2, tipo = TipoDeObjeto.CERCA)

            // ---- A despensa: os casulos em fila.
            varios(Natureza.CASULO, TipoDeObjeto.PEDRA, 3 to 18, 5 to 17, 7 to 17, 9 to 18, 3 to 22, 5 to 23)
            por(Natureza.TEIA_NO_CHAO, 5, 20, w = 2, h = 2, noChao = true)
            varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 8 to 22, 25 to 22, 15 to 24, noChao = true)

            // ---- A câmara dos fios: a bagagem dos viajantes.
            por(Construcoes.CARRINHO, 28, 18, w = 2, tipo = TipoDeObjeto.CERCA)
            por(Natureza.TEIA, 24, 18, w = 2, tipo = TipoDeObjeto.CERCA)
            bau("ninho", 30, 21, pc = 29, pl = 21)
            varios(Natureza.CRISTAL_ROXO, TipoDeObjeto.PEDRA, 24 to 23, 31 to 19, 3 to 20, 12 to 12, 21 to 13)
            varios(Natureza.COGUMELO_ROXO, TipoDeObjeto.CERCA, 18 to 24, 14 to 27, 9 to 21, 26 to 18)

            // ---- A luz: os cristais, a saída e os vagalumes dourados em volta dos casulos.
            for ((c, l) in listOf(24 to 23, 31 to 19, 3 to 20, 12 to 12, 21 to 13)) lume(c, l, ROXO, raio = 26)
            for ((c, l) in listOf(6 to 19, 9 to 7, 25 to 7)) lume(c, l, DOURADO, raio = 20)
            por(Construcoes.LUZ_DA_SAIDA, 15, 30, w = 4, h = 2, noChao = true)
            lume(16, 30, Cor.rgb(0xC8F0D8), raio = 36, dx = 16)

            passagem(
                "saida.ninho", "Saída do ninho", TipoDePonto.PASSAGEM, 14, 31, 6, 1, 16, 30,
                Triple(BosqueDosSussurros.ID, BosqueDosSussurros.DO_NINHO.first, BosqueDosSussurros.DO_NINHO.second),
            )

            zona("Câmara da Tecelã", 4, 1, 26, 13, niveis = 75..75)
            zona("Despensa", 1, 15, 11, 11, niveis = 68..74)
            zona("Câmara dos Fios", 22, 15, 11, 11, niveis = 68..74)
            zona("Corredor das Raízes", 12, 14, 10, 18)
            lugar(Lugar("Saída do ninho", "De volta ao Bosque", TipoLugar.SAIDA, 16, 31, resumo = "Para o bosque"))

            fechar(ID, "Ninho da Tecelã", Regiao.BOSQUE_DOS_SUSSURROS.faixa, ENTRADA, interior = true, clima = Clima.POEIRA, penumbra = 120)
        }
    }
}
