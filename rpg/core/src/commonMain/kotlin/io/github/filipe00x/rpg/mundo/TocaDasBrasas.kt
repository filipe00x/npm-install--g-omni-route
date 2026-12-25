package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.gfx.Cor

/**
 * O interior da Toca das Brasas, no sudeste do Vale do Trigo: 32×28 tiles. Da boca, um túnel quente
 * serpenteia para o norte, com um bolsão onde o Fagulho guarda o que roubou, até a câmara do ninho. Lá
 * dentro há o chão queimado no meio (onde ele cospe fogo), a palha roubada da fazenda nos dois cantos de
 * cima (pega fogo e esconde), a poça a oeste, os fardos de feno, pilares de pedra e, no fundo, a fenda do
 * covil, por onde ele entra e sai.
 *
 * Legenda do chão: 'o' pedra, '%' parede, 'x' chão queimado, 'w' palha, '~' água rasa.
 */
object TocaDasBrasas {
    /** O id do mapa, na partida salva. */
    const val ID = "toca"

    /** Onde o herói aparece ao entrar: no fim do túnel, logo depois da boca. */
    val ENTRADA = 15 to 25

    /** Onde o herói sai no vale: um passo à frente da boca da toca. */
    val SAIDA_NO_VALE = 54 to 36

    /** A boca da câmara do ninho: onde o herói acorda se cair na luta com o Fagulho. */
    val ENTRADA_DA_ARENA = 15 to 15

    /**
     * Onde o herói começa a luta com o Fagulho, já dentro da câmara. A zona da luta (raio de 72 px: 4,5
     * tiles de lado e uns 3 de altura) cobre as colunas 11 a 20 e as linhas 5 a 11, em volta do centro.
     */
    val HEROI_NA_ARENA = 15.5f to 10.5f

    /** O meio da câmara do ninho: o centro da zona da luta. */
    val CENTRO_DA_ARENA = 15.5f to 8f

    /** A fenda do covil, no fundo da câmara (fora da zona): de onde o Fagulho sai. */
    val FENDA_DO_COVIL = 15.5f to 3.5f

    /** Os fardos de feno que os diabretes roubaram da fazenda, dentro da zona: abrigo contra o fogo, até queimarem. */
    val FENO = listOf(12 to 7, 18 to 7, 15 to 5)

    /** Os pilares de pedra (2×2) da câmara: abrigo que não queima. */
    val PILARES = listOf(6 to 8, 24 to 9)

    private val CHAO = """
        %%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
        %%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%
        %%%%%%%%%%%%oooooooo%%%%%%%%%%%%
        %%%%%%%%oooooooooooooooo%%%%%%%%
        %%%%%owwwwooooooooooowwwwoo%%%%%
        %%%%owwwwwooxxxxxxxxoowwwwwo%%%%
        %%%owwwwwooxxxxxxxxxxoowwwwwo%%%
        %%%owwwwooxxxxxxxxxxxxoowwwwo%%%
        %%%ooooooxxxxxxxxxxxxxxoooooo%%%
        %%%ooooooxxxxxxxxxxxxxxoooooo%%%
        %%%oo~~~~oxxxxxxxxxxxxooooooo%%%
        %%%%o~~~~ooxxxxxxxxxxooooooo%%%%
        %%%%%ooooooooxxxxxxoooooooo%%%%%
        %%%%%%%oooooooooooooooooo%%%%%%%
        %%%%%%%%%%oooooooooooo%%%%%%%%%%
        %%%%%%%%%%%%%oooooo%%%%%%%%%%%%%
        %%%%%%%%%%%%%ooooooo%%%%%%%%%%%%
        %%%%%%%%%%%%%%oooooooo%%%%%%%%%%
        %%%%%%%%%%%%%%%%oooooooo%%%%%%%%
        %%%%%%%%%%%%%%%%%%ooxxxooo%%%%%%
        %%%%%%%%%%%%%%%%%%%ooxxxooooo%%%
        %%%%%%%%%%%%%%%%%%ooooooooooo%%%
        %%%%%%%%%%%%%%%%ooooooo%%%oo%%%%
        %%%%%%%%%%%%%%ooooooo%%%%%%%%%%%
        %%%%%%%%%%%%%oooooo%%%%%%%%%%%%%
        %%%%%%%%%%%%%oooooo%%%%%%%%%%%%%
        %%%%%%%%%%%%%%oooo%%%%%%%%%%%%%%
        %%%%%%%%%%%%%%oooo%%%%%%%%%%%%%%
    """

    private val ESTALAGMITES = listOf(13 to 25, 23 to 18, 27 to 8, 5 to 12, 28 to 21, 8 to 3)
    private val OSSOS = listOf(8 to 4, 23 to 5, 19 to 23, 4 to 9)
    private val BRASEIROS = listOf(12 to 3, 19 to 3, 22 to 19, 26 to 12)

    /** O baú do bolsão: o que o Fagulho roubou da vila. */
    private val BAU = Triple("bau.toca", 27 to 20, 26 to 20)

    val mapa: MapaRegiao by lazy {
        val objetos = buildList {
            add(ObjetoNoMapa(Construcoes.FENDA, 14, 1, 3, 1))
            add(ObjetoNoMapa(Construcoes.LUZ_DA_SAIDA, 14, 26, 4, 2, noChao = true))
            for ((c, l) in FENO) add(ObjetoNoMapa(Construcoes.FENO, c, l, tipo = TipoDeObjeto.FENO))
            for ((c, l) in PILARES) add(ObjetoNoMapa(Construcoes.ROCHEDO, c, l, 2, 2, TipoDeObjeto.PEDRA))
            for ((c, l) in ESTALAGMITES) add(ObjetoNoMapa(Construcoes.ESTALAGMITE, c, l, tipo = TipoDeObjeto.PEDRA))
            for ((c, l) in OSSOS) add(ObjetoNoMapa(Construcoes.OSSOS, c, l, noChao = true))
            for ((c, l) in BRASEIROS) add(ObjetoNoMapa(Construcoes.BRASEIRO, c, l, noChao = true))
            add(ObjetoNoMapa(Construcoes.BAU, BAU.second.first, BAU.second.second, tipo = TipoDeObjeto.CERCA))
            add(ObjetoNoMapa(Objetos.PEDRA, 17, 24, tipo = TipoDeObjeto.PEDRA))
        }
        MapaRegiao(
            nome = "Toca das Brasas",
            niveis = Regiao.VALE_DO_TRIGO.faixa,
            terreno = Terreno.de(CHAO, base = Solo.ROCHA),
            objetos = objetos,
            lugares = listOf(
                Lugar("Saída da toca", "De volta ao Vale do Trigo", TipoLugar.SAIDA, 15, 27, resumo = "Para o vale"),
            ),
            pontos = listOf(
                Ponto(
                    "saida.toca", "Saída da toca", TipoDePonto.PASSAGEM, 14, 27, ENTRADA.first, ENTRADA.second + 1, largura = 4,
                    destino = ValeDoTrigo.ID, destinoColuna = SAIDA_NO_VALE.first, destinoLinha = SAIDA_NO_VALE.second,
                ),
                Ponto(BAU.first, "Baú", TipoDePonto.BAU, BAU.second.first, BAU.second.second, BAU.third.first, BAU.third.second),
            ),
            zonas = listOf(
                Zona("Ninho do Fagulho", 3, 2, 26, 13, niveis = 30..30),
                Zona("Túnel da Toca", 12, 15, 18, 13, niveis = 27..30),
            ),
            ambientacao = Ambientacao(
                brasas = listOf(Zona("Ninho", 8, 3, 16, 10), Zona("Túnel", 19, 18, 6, 4)),
                lumes = BRASEIROS.map { (c, l) -> Lume(c * TILE + 8, l * TILE + 8, Cor.rgb(0xF07028), 46) } + listOf(
                    // A fenda do covil, a luz do dia na boca do túnel e o clarão do ninho.
                    Lume(15 * TILE + 8, 2 * TILE, Cor.rgb(0xF05820), 92),
                    Lume(16 * TILE, 27 * TILE, 0, 70),
                    Lume(12 * TILE, 9 * TILE, Cor.rgb(0xD85020), 40),
                    Lume(20 * TILE, 9 * TILE, Cor.rgb(0xD85020), 40),
                ),
                clima = Clima.POEIRA, penumbra = 104, corDaPenumbra = Cor.rgb(0x1A0A10),
            ),
            inicio = ENTRADA,
            interior = true,
            id = ID,
        )
    }
}
