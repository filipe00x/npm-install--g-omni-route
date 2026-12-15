package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Terreno

/**
 * Região 1: o vale onde o camponês nasceu. Nomes provisórios.
 *
 * As lutas acontecem no próprio mapa, então ele tem de tudo um pouco: a vila no alto, o trigal
 * pequeno e o lago, o rio a leste com a ponte para o Bosque dos Sussurros e, ao sul, o trigal
 * grande e a cabana do Piaro.
 *
 * Legenda do chão: ',' grama, '\'' flores, '=' caminho, 'w' trigo, '~' água.
 */
object ValeDoTrigo {

    private val CHAO = """
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,,,,
        ,,,,,,,,,,,=,,,,',,,,,,,,~~~,,,,
        ,,,,,,',,,,=,,,,,,,,,,,',~~~,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,,,,
        ,,,,,,,,,,,=,,,,,',,,,,,,~~~,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,',,
        ,,,,,,============,,,,,,,~~~,,,,
        ,,',,,,,,,,=,,,,,,,',,,,,~~~,,,,
        ,,,,wwwwww,=,,,~~~~,,,,,,~~~,,,,
        ,,,,wwwwww,=,'~~~~~~,,,,~~~,,,,,
        ,,,,wwwwww,=,,~~~~~~,,,,~~~,,',,
        ,,,,wwwwww,=,,,~~~~,,,,,~~~,,,,,
        ,,,,,,,,,,,=============~~~=====
        ,,,,,,,,,,,=,,,,,,,,,,,,~~~,,,,,
        ,,,,,,,,,,,=,,,',,,,,,,,~~~,,',,
        ,,,,,,,,,,,=,,,,,,,,,,,,~~~,,,,,
        ,,,',,,,,,,=,,,,,,,,,,,,,~~~,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,,,,
        ,,,,,,,,,,,=,,wwwwwwwww,,~~~,,,,
        ,,,,,,,',,,=,wwwwwwwwww,,~~~,,,,
        ,,,,,,,,,,,=,wwwwwwwwww,'~~~,,,,
        ,,,,,,,,,,,=,wwwwwwwwww,,~~~,,,,
        ,,,=========,wwwwwwwwww,,~~~,,,,
        ,,,,,,,,,,,,,wwwwwwwwww,,~~~,,,,
        ,,,,,,',,,,,,,wwwwwwww,,,~~~,,,,
        ,,,,,,,,,,',,,,,,,,,,,,,,~~~,,,,
        ,,,,,,,,,,,,,,,,,,,,,',,,~~~,,,,
        ,,,,,,,,,,,,,,,,,,,,,,,,,~~~,,,,
    """

    /** Árvores (2×2 tiles), pelo tile de cima à esquerda. */
    private val ARVORES = listOf(
        // A vila e os arredores.
        0 to 0, 3 to 0, 7 to 0, 14 to 0, 17 to 0, 20 to 1,
        1 to 3, 4 to 3, 18 to 3, 0 to 6, 20 to 6, 1 to 9,
        20 to 9, 0 to 13, 3 to 14, 7 to 15, 14 to 15, 17 to 14, 20 to 15,
        // A margem oeste do rio e a beira do bosque, do outro lado.
        22 to 3, 23 to 16, 28 to 0, 30 to 2, 28 to 4, 30 to 7, 28 to 9,
        28 to 14, 30 to 16, 28 to 18, 30 to 20, 28 to 22, 30 to 24, 28 to 26,
        // O sul, em volta do trigal grande.
        0 to 24, 5 to 26, 9 to 25, 13 to 26, 17 to 25, 21 to 26,
    )

    private val ARBUSTOS = listOf(
        10 to 4, 5 to 5, 16 to 7, 9 to 13, 13 to 13, 19 to 13, 2 to 16,
        23 to 8, 22 to 14, 29 to 11, 8 to 20, 6 to 18, 12 to 24, 23 to 21, 16 to 26, 24 to 26, 1 to 21,
    )
    private val PEDRAS = listOf(12 to 10, 6 to 13, 16 to 16, 10 to 1, 10 to 21, 12 to 19, 23 to 19, 7 to 24, 20 to 25)

    val mapa: MapaRegiao by lazy {
        val objetos = buildList {
            add(ObjetoNoMapa(Objetos.CASA_VERMELHA, 7, 3, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Objetos.CASA_AZUL, 13, 3, 3, 3, TipoDeObjeto.CASA))
            // A cabana do Piaro, ao sul, com o caminho chegando na porta.
            add(ObjetoNoMapa(Objetos.CASA_AZUL, 2, 19, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Objetos.QUADRO, 12, 7, tipo = TipoDeObjeto.QUADRO))
            for (c in 4..9) add(ObjetoNoMapa(Objetos.CERCA, c, 7, tipo = TipoDeObjeto.CERCA))
            // A cerca do trigal grande, com uma porteira aberta no meio.
            for (c in listOf(13, 14, 15, 18, 19, 20, 21)) add(ObjetoNoMapa(Objetos.CERCA, c, 17, tipo = TipoDeObjeto.CERCA))
            add(ObjetoNoMapa(Objetos.PONTE, 24, 12, 3, 1, TipoDeObjeto.PONTE, noChao = true))
            for ((c, l) in ARVORES) add(ObjetoNoMapa(Objetos.ARVORE, c, l, 2, 2, TipoDeObjeto.ARVORE))
            for ((c, l) in ARBUSTOS) add(ObjetoNoMapa(Objetos.ARBUSTO, c, l, tipo = TipoDeObjeto.ARBUSTO))
            for ((c, l) in PEDRAS) add(ObjetoNoMapa(Objetos.PEDRA, c, l, tipo = TipoDeObjeto.PEDRA))
        }
        MapaRegiao(
            nome = "Vale do Trigo",
            niveis = Regiao.VALE_DO_TRIGO.faixa,
            terreno = Terreno.de(CHAO),
            objetos = objetos,
            lugares = listOf(
                Lugar(
                    "Vila Aurora", "Estalagem, loja e templo", TipoLugar.VILA, 8, 5,
                    marcadorColuna = 8, marcadorLinha = 4, resumo = "Estalagem e loja",
                ),
                Lugar("Quadro de missões", "4 missões do vale", TipoLugar.MISSOES, 12, 7),
                Lugar(
                    "Bosque dos Sussurros", "Região 2 · nível 3 ou mais", TipoLugar.SAIDA, 31, 12,
                    resumo = "Nível 3 ou mais",
                ),
            ),
        )
    }
}
