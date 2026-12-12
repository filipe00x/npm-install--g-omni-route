package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Terreno

/**
 * Região 1: o vale onde o camponês nasceu. Nomes provisórios.
 *
 * Legenda do chão: ',' grama, '\'' flores, '=' caminho, 'w' trigo, '~' água.
 */
object ValeDoTrigo {

    private val CHAO = """
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,,',,,,,
        ,,,,,,',,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,',,,,
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,============,,,,
        ,,',,,,,,,,=,,,,,,,',,
        ,,,,wwwwww,=,,,~~~~,,,
        ,,,,wwwwww,=,'~~~~~~,,
        ,,,,wwwwww,=,,~~~~~~,,
        ,,,,wwwwww,=,,,~~~~,,,
        ,,,,,,,,,,,===========
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,',,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,
    """

    /** Árvores (2×2 tiles), pelo tile de cima à esquerda. */
    private val ARVORES = listOf(
        0 to 0, 3 to 0, 7 to 0, 14 to 0, 17 to 0, 20 to 1,
        1 to 3, 4 to 3, 18 to 3, 0 to 6, 20 to 6, 1 to 9,
        20 to 9, 0 to 13, 3 to 14, 7 to 15, 14 to 15, 17 to 14, 20 to 15,
    )

    private val ARBUSTOS = listOf(10 to 4, 5 to 5, 16 to 7, 9 to 13, 13 to 13, 19 to 13, 2 to 16)
    private val PEDRAS = listOf(12 to 10, 6 to 13, 16 to 16, 10 to 1)

    val mapa: MapaRegiao by lazy {
        val objetos = buildList {
            add(ObjetoNoMapa(Objetos.CASA_VERMELHA, 7, 3, 3, 3))
            add(ObjetoNoMapa(Objetos.CASA_AZUL, 13, 3, 3, 3))
            add(ObjetoNoMapa(Objetos.QUADRO, 12, 7))
            for (c in 4..9) add(ObjetoNoMapa(Objetos.CERCA, c, 7))
            for ((c, l) in ARVORES) add(ObjetoNoMapa(Objetos.ARVORE, c, l, 2, 2))
            for ((c, l) in ARBUSTOS) add(ObjetoNoMapa(Objetos.ARBUSTO, c, l))
            for ((c, l) in PEDRAS) add(ObjetoNoMapa(Objetos.PEDRA, c, l))
        }
        MapaRegiao(
            nome = "Vale do Trigo",
            niveis = "Nível 1 a 4",
            terreno = Terreno.de(CHAO),
            objetos = objetos,
            lugares = listOf(
                Lugar(
                    "Vila Aurora", "Estalagem, loja e templo", TipoLugar.VILA, 8, 5,
                    marcadorColuna = 8, marcadorLinha = 4, resumo = "Estalagem e loja",
                ),
                Lugar("Quadro de missões", "3 missões novas", TipoLugar.MISSOES, 12, 7),
                Lugar(
                    "Bosque dos Sussurros", "Região 2 · nível 3 ou mais", TipoLugar.SAIDA, 21, 12,
                    resumo = "Nível 3 ou mais",
                ),
            ),
        )
    }

    /**
     * Chão da arena das lutas no Vale (256×304 px): um campo com trigo nas bordas, flores e
     * uma clareira de terra batida no meio, onde a luta acontece. É maior que a tela do
     * celular, para a câmera nunca mostrar o que fica fora do chão.
     */
    private val CHAO_DA_ARENA = """
        wwwwwwwwwwwwwwww
        wwwwww,,,,wwwwww
        ww,,,,,,,,,,,,ww
        w,,,',,,,,,,',,w
        ,,,,,,,,,,,,,,,,
        ,,,,,,=====,,,,,
        ,,,,=========,,,
        ,',==========,,,
        ,,,===========,,
        ,,,===========',
        ,,,==========,,,
        ,,,,=========,,,
        ,,,,,=======,,,,
        ,,,,,,,,,,,,,,,,
        ,,',,,,,,,,,',,,
        ,,,,,,,,,,,,,,,,
        w,,,,,,,,,,,,,,w
        ww,,,,,',,,,,,ww
        wwwwwwwwwwwwwwww
    """

    /** A arena que abre quando uma luta começa no Vale do Trigo. */
    val arena: MapaRegiao by lazy {
        val objetos = buildList {
            for (c in 6..9) add(ObjetoNoMapa(Objetos.CERCA, c, 1))
            for ((c, l) in listOf(1 to 4, 14 to 4, 1 to 13, 14 to 15)) add(ObjetoNoMapa(Objetos.ARBUSTO, c, l))
            for ((c, l) in listOf(13 to 2, 2 to 15)) add(ObjetoNoMapa(Objetos.PEDRA, c, l))
        }
        MapaRegiao("Arena do Vale", "", Terreno.de(CHAO_DA_ARENA), objetos, lugares = emptyList())
    }
}
