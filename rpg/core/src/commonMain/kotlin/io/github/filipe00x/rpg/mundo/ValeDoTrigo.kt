package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Aparencia
import io.github.filipe00x.rpg.arte.Arma
import io.github.filipe00x.rpg.arte.Conjunto
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.CorDoCabelo
import io.github.filipe00x.rpg.arte.Empunhada
import io.github.filipe00x.rpg.arte.Equipamento
import io.github.filipe00x.rpg.arte.Genero
import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Penteado
import io.github.filipe00x.rpg.arte.RoupaInicial
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.arte.Terreno
import io.github.filipe00x.rpg.arte.TomDePele
import io.github.filipe00x.rpg.arte.Vestido
import io.github.filipe00x.rpg.historia.Personagem

/**
 * Região 1: o vale onde o camponês nasceu, com 60×44 tiles para andar à vontade.
 *
 * No noroeste fica Vila Aurora: o templo no alto, a forja do Tetsu, a casa da Vó Ume, a casa azul, a
 * estalagem, a praça de pedra com o quadro de missões e o poço, o trigal pequeno e o lago. O rio desce
 * do norte ao sul. Do outro lado da ponte, a estrada leva à fazenda do Seu Inaba, ao moinho, ao pomar, à
 * lagoa dos sapos e à beira do Bosque dos Sussurros. Ao sul ficam a cabana do Piaro, o trigal grande, os
 * campos que queimaram no ataque, o cemitério com o memorial de Julius e, depois da segunda ponte, a
 * pedreira e a Toca das Brasas, onde o Fagulho se escondeu.
 *
 * As lutas acontecem no próprio mapa, então ele tem de tudo um pouco: trigo e arbustos para se esconder,
 * água rasa e funda, pedras, cercas e muros.
 *
 * Legenda do chão: ',' grama, '\'' flores, '=' caminho, 'w' trigo, '~' água, 'a' terra arada,
 * '#' calçada, 'x' chão queimado, 'r' cascalho.
 */
object ValeDoTrigo {
    /** O id do mapa do vale, na partida salva. */
    const val ID = "vale"

    private val CHAO = """
        ,,,,,,,,,,,,,,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,,,,,,,,,,,,,,',,,,,,,,~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,,,,',,,,,,,,,,,,,,,,',~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,',,,,,,,~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,',,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
        ,,,=======####======,,,,,~~~,,,,,,,,,,,,,,=,,,wwwwww###,,,,,
        ,,',,,,,,,####,,,,,',,,,,~~~,,,,,,,,,======,,wwwwwww,=,,,,,,
        ,,,,wwwwww####,~~~~,,,,,,~~~,,,,aaaa,=,,,,,,,wwwwwww,=,,,,,,
        ,,,,wwwwww,=,'~~~~~~,,,,~~~,,,,,aaaa,=,aaaa,,wwwwwww,=,,,,,,
        ,,,,wwwwww,=,,~~~~~~,,,,~~~,,',,aaaa,=,aaaa,,wwwwww,,=,,,,,,
        ,,,,wwwwww,=,,,~~~~,,,,,~~~,,,,,,,,,,=,,,,,,,,,,,,,,,=,,,,,,
        ,,,,,,,,,,,=============~~~=================================
        ,,,,,,,,,,,=,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,',,,,,,,,~~~,,',,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,',,,,,,,=,,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,=,,~~~~,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,~~~,,,,,,,,,,,,,,,,=,~~~~~~,,,,,,,,
        ,,,,,,,,,,,=,,wwwwwwwww,,~~~,,,,,,,,,,,,,,,,=,~~~~~~,,,,,,,,
        ,,,,,,,',,,=,wwwwwwwwww,,~~~,,,,,,,,,,,,,,,,=,~~~~~~,,,,,,,,
        ,,,,,,,,,,,=,wwwwwwwwww,'~~~,,,,,,,,,,,,,,,,=,,~~~~,,,,,,,,,
        ,,,,,,,,,,,=,wwwwwwwwww,,~~~,,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,=========,wwwwwwwwww,,~~~,,,,,,,,,,,,,'',=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,wwwwwwwwww,,~~~,,,,,,,,,,,,,'',=,,,,''',,,,,,,,
        ,,,,,,',,,,=,,wwwwwwww,,,~~~,,,,,,,,,,,,,,,,=,,,,''',,,,,,,,
        ,,,,,,,,,,'=,,,,,,,,,,,,,~~~,,,,,,''',,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,',,,~~~,,,,,,''',,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,xxxxx,,,,,~~~,,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,',,,,,,,,=,xxxxxxxxx,,,~~~~,,,,,,,,,,,,,,,=,,',,,,,,,,,,,,
        ,,,,,,,,,,,=,xxxxxxxxxx,,~~~~,,,,,,',,,,,,,,=,,,,,,,',,,,,,,
        ,,,,,,,,,,,=xxxxxxxxxxx,,~~~~,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,xxxxxxxxxx,,~~~~,,,,,,,,,',,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,xxxxxxxx,,,~~~~,,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,==,,,,xxxxx,,,,,~~~~,,,,,,,,,,,,,,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,=,,,,,,,,,,,,,,~~~~,,,,,,rrrrrrr,=,,,,,,,,,,,,,,,
        ,,,,,,,,,,,===============~~~~===rrrrrrrrrrr=rr,,,,,xxxxx,,,
        ,,,,,,,,,,,,,,,,,,,,,,,,,,~~~~,,rrrrrrrrrrrrrrrww,,xxxxxxx,,
        ,,,,,,,,,,,,,,,,,,,,,,,,,,~~~~,,rrrrrrrrrrrrrrrwww,xxxxxxx,,
        ,,,,,,,,,,,,,,,,,,,,',,,,,,~~~~,,rrrrrrrrrrrrrrrwwxxxxxxxw,,
        ,,,,',,,,,,,,,,,,,,,,,,,,,,~~~~,,,rrrrrrrrrrrrrrrwrxxxxxww,,
        ,,,,,,,,',,,,,',,,,,,,,,,,,~~~~,,,,,rrrrrrrrrrrrr,rwwwwwwww,
        ,,,,,,,,,,,,,,,,,,,,,,',,,,~~~~,,,,,,,rrrrrrrrr,,,~~~,,,,ww,
        ,,,,,,,,,,,,,,,,,,,,,,,,,,,~~~~,,,,,,,,,,,,,,,,,,,~~~,,,,,,,
        ,,,,,,,,,,,,,,,,,,,,,,,,,,,~~~~,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
    """

    /** Árvores (2×2 tiles), pelo tile de cima à esquerda. */
    private val ARVORES = listOf(
        // A vila e os arredores.
        0 to 0, 3 to 0, 7 to 0, 14 to 0, 17 to 0, 20 to 1,
        0 to 6, 20 to 6, 1 to 9,
        20 to 9, 0 to 13, 3 to 14, 7 to 15, 14 to 15, 17 to 14, 20 to 15,
        // A margem do rio.
        22 to 3, 23 to 16, 28 to 0, 30 to 2, 28 to 4, 30 to 7, 28 to 9,
        28 to 14, 30 to 16, 28 to 18, 30 to 20, 28 to 22, 30 to 24, 28 to 26,
        // Em volta do trigal grande.
        0 to 24, 5 to 26, 9 to 25,
        // A beira do bosque, a leste.
        56 to 0, 58 to 2, 56 to 4, 58 to 6, 56 to 8, 58 to 9,
        56 to 14, 58 to 16, 55 to 17, 57 to 19, 55 to 22, 58 to 23, 56 to 25, 58 to 27,
        // O sul.
        33 to 28, 38 to 30, 41 to 26, 48 to 29, 52 to 27, 55 to 29,
        0 to 38, 3 to 40, 6 to 42, 12 to 42, 14 to 38, 17 to 41, 21 to 37, 23 to 41,
    )

    /** As árvores que o fogo do ataque pegou: carvão, sem folha nenhuma. */
    private val QUEIMADAS = listOf(13 to 26, 17 to 25, 21 to 26, 15 to 29)

    private val FRUTEIRAS = listOf(
        32 to 15, 35 to 15, 38 to 15, 32 to 18, 35 to 18, 38 to 18, 32 to 21, 35 to 21, 38 to 21,
    )

    private val ARBUSTOS = listOf(
        10 to 4, 5 to 5, 16 to 7, 9 to 13, 13 to 13, 19 to 13, 2 to 16,
        23 to 8, 22 to 14, 29 to 11, 8 to 20, 6 to 18, 12 to 24, 23 to 21, 16 to 26, 24 to 26, 1 to 21,
        // Os novos.
        55 to 11, 57 to 13, 54 to 15, 43 to 14, 50 to 24, 36 to 24, 42 to 28, 32 to 30, 19 to 37, 12 to 38,
        24 to 38, 8 to 38, 46 to 31, 53 to 22,
    )
    private val PEDRAS = listOf(
        12 to 10, 6 to 13, 16 to 16, 10 to 21, 12 to 19, 23 to 19, 7 to 24, 20 to 25,
        // A pedreira.
        35 to 35, 39 to 36, 42 to 38, 44 to 39, 48 to 37, 37 to 38,
    )
    private val ROCHEDOS = listOf(
        // A pedreira e o paredão do sul.
        33 to 37, 40 to 39, 45 to 36, 36 to 40, 31 to 42, 35 to 42, 39 to 42, 43 to 42, 47 to 41,
        // As pedras em volta da toca.
        50 to 32, 56 to 32, 58 to 34, 58 to 37, 53 to 42, 55 to 41, 49 to 34,
    )
    /** Onde aparece quem volta do Bosque dos Sussurros: um passo para dentro da estrada do leste. */
    val DO_BOSQUE = 57 to 12

    /** Onde o herói acorda quando cai na luta com o Fagulho: na entrada da arena, a oeste da clareira. */
    val ENTRADA_DA_TOCA = 45 to 34

    /** Os fardos de feno na clareira da toca: abrigo contra as bolas de fogo, até queimarem. */
    val FENO_DA_TOCA = listOf(51 to 36, 57 to 36, 54 to 39)

    private val LAPIDES = listOf(2 to 30, 7 to 30, 2 to 33, 7 to 32, 4 to 36, 6 to 36)

    /** Os baús escondidos pelo vale: o id, o tile do baú e o tile de onde o herói o abre. */
    private val BAUS = listOf(
        Triple("bau.celeiro", 39 to 2, 39 to 3),
        Triple("bau.pomar", 40 to 22, 40 to 23),
        Triple("bau.lagoa", 53 to 20, 53 to 21),
        Triple("bau.cemiterio", 2 to 36, 3 to 36),
        Triple("bau.pedreira", 47 to 40, 46 to 40),
    )

    val mapa: MapaRegiao by lazy {
        val objetos = buildList {
            // A vila.
            add(ObjetoNoMapa(Construcoes.TEMPLO, 10, 0, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Construcoes.FORJA, 2, 3, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Objetos.CASA_VERMELHA, 7, 3, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Objetos.CASA_AZUL, 13, 3, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Construcoes.ESTALAGEM, 16, 3, 4, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Objetos.QUADRO, 12, 7, tipo = TipoDeObjeto.QUADRO))
            add(ObjetoNoMapa(Construcoes.POCO, 10, 8, tipo = TipoDeObjeto.PEDRA))
            for (c in 4..9) add(ObjetoNoMapa(Objetos.CERCA, c, 7, tipo = TipoDeObjeto.CERCA))
            // A cabana do Piaro, ao sul, com o caminho chegando na porta.
            add(ObjetoNoMapa(Objetos.CASA_AZUL, 2, 19, 3, 3, TipoDeObjeto.CASA))
            // A cerca do trigal grande, com uma porteira aberta no meio.
            for (c in listOf(13, 14, 15, 18, 19, 20, 21)) add(ObjetoNoMapa(Objetos.CERCA, c, 17, tipo = TipoDeObjeto.CERCA))
            add(ObjetoNoMapa(Objetos.PONTE, 24, 12, 3, 1, TipoDeObjeto.PONTE, noChao = true))
            add(ObjetoNoMapa(Construcoes.ponte(4), 26, 35, 4, 1, TipoDeObjeto.PONTE, noChao = true))
            // A fazenda: a casa, o celeiro, o galinheiro, o feno, o espantalho e o moinho.
            add(ObjetoNoMapa(Objetos.CASA_VERMELHA, 36, 4, 3, 3, TipoDeObjeto.CASA))
            add(ObjetoNoMapa(Construcoes.CELEIRO, 40, 3, 4, 3, TipoDeObjeto.CASA))
            for (c in 32..35) {
                add(ObjetoNoMapa(Objetos.CERCA, c, 2, tipo = TipoDeObjeto.CERCA))
                add(ObjetoNoMapa(Objetos.CERCA, c, 7, tipo = TipoDeObjeto.CERCA))
            }
            for ((c, l) in listOf(44 to 4, 46 to 3, 47 to 5)) add(ObjetoNoMapa(Construcoes.FENO, c, l, tipo = TipoDeObjeto.FENO))
            add(ObjetoNoMapa(Construcoes.ESPANTALHO, 48, 8, tipo = TipoDeObjeto.CERCA))
            add(ObjetoNoMapa(Construcoes.MOINHO, 52, 3, 3, 3, TipoDeObjeto.CASA))
            // A lagoa dos sapos.
            for ((c, l) in listOf(45 to 17, 52 to 18, 47 to 21, 51 to 15)) add(ObjetoNoMapa(Construcoes.JUNCO, c, l))
            for ((c, l) in listOf(48 to 17, 50 to 19)) add(ObjetoNoMapa(Construcoes.VITORIA_REGIA, c, l, noChao = true))
            // O cemitério: o muro baixo, com o portão a leste, as lápides, a árvore seca e o memorial.
            for (c in 1..9) {
                add(ObjetoNoMapa(Construcoes.MURO, c, 29, tipo = TipoDeObjeto.CERCA))
                add(ObjetoNoMapa(Construcoes.MURO, c, 37, tipo = TipoDeObjeto.CERCA))
            }
            for (l in 30..36) {
                add(ObjetoNoMapa(Construcoes.MURO, 1, l, tipo = TipoDeObjeto.CERCA))
                if (l != 33) add(ObjetoNoMapa(Construcoes.MURO, 9, l, tipo = TipoDeObjeto.CERCA))
            }
            for ((c, l) in LAPIDES) add(ObjetoNoMapa(Construcoes.LAPIDE, c, l, tipo = TipoDeObjeto.PEDRA))
            add(ObjetoNoMapa(Construcoes.MEMORIAL, 4, 31, 2, 2, TipoDeObjeto.PEDRA))
            add(ObjetoNoMapa(Construcoes.ARVORE_SECA, 7, 34, 2, 2, TipoDeObjeto.ARVORE))
            // Os campos queimados.
            for ((c, l) in listOf(19 to 28, 13 to 31, 21 to 30, 17 to 32)) add(ObjetoNoMapa(Construcoes.TOCO, c, l, tipo = TipoDeObjeto.CERCA))
            // A pedreira e a toca.
            add(ObjetoNoMapa(Construcoes.CARRINHO, 41, 35, 2, 1, TipoDeObjeto.CERCA))
            add(ObjetoNoMapa(Construcoes.TOCA, 53, 33, 3, 2, TipoDeObjeto.PEDRA))
            // A arena do Fagulho: os fardos que os diabretes roubaram da fazenda do Seu Inaba.
            for ((c, l) in FENO_DA_TOCA) add(ObjetoNoMapa(Construcoes.FENO, c, l, tipo = TipoDeObjeto.FENO))
            // As placas.
            for (pt in PLACAS) add(ObjetoNoMapa(Construcoes.PLACA, pt.coluna, pt.linha, tipo = TipoDeObjeto.CERCA))
            for ((_, t, _) in BAUS) add(ObjetoNoMapa(Construcoes.BAU, t.first, t.second, tipo = TipoDeObjeto.CERCA))
            // A natureza.
            for ((c, l) in ARVORES) add(ObjetoNoMapa(Objetos.ARVORE, c, l, 2, 2, TipoDeObjeto.ARVORE))
            for ((c, l) in QUEIMADAS) add(ObjetoNoMapa(Construcoes.ARVORE_QUEIMADA, c, l, 2, 2, TipoDeObjeto.ARVORE))
            for ((c, l) in FRUTEIRAS) add(ObjetoNoMapa(Construcoes.ARVORE_FRUTA, c, l, 2, 2, TipoDeObjeto.ARVORE))
            for ((c, l) in ARBUSTOS) add(ObjetoNoMapa(Objetos.ARBUSTO, c, l, tipo = TipoDeObjeto.ARBUSTO))
            for ((c, l) in PEDRAS) add(ObjetoNoMapa(Objetos.PEDRA, c, l, tipo = TipoDeObjeto.PEDRA))
            for ((c, l) in ROCHEDOS) add(ObjetoNoMapa(Construcoes.ROCHEDO, c, l, 2, 2, TipoDeObjeto.PEDRA))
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
                Lugar("Quadro de missões", "As missões do vale", TipoLugar.MISSOES, 12, 7),
                Lugar(
                    "Bosque dos Sussurros", "Região 2 · nível 30 ou mais", TipoLugar.SAIDA, 59, 12,
                    resumo = "Nível 30 ou mais",
                ),
            ),
            pontos = PONTOS + PLACAS + BAUS.map { (id, t, piso) -> Ponto(id, "Baú", TipoDePonto.BAU, t.first, t.second, piso.first, piso.second) },
            moradores = MORADORES,
            zonas = ZONAS,
            ambientacao = Ambientacao(
                fumacas = listOf(
                    // As chaminés: a da forja, a das casas e a da estalagem (em pixels do mapa).
                    (2 * TILE + 10) to (3 * TILE - 4),
                    (7 * TILE + 36) to (3 * TILE),
                    (13 * TILE + 36) to (3 * TILE),
                    (16 * TILE + 49) to (3 * TILE - 8),
                    (36 * TILE + 36) to (4 * TILE),
                    (2 * TILE + 36) to (19 * TILE),
                ),
                moinhos = listOf((52 * TILE + Construcoes.EIXO_X) to (6 * TILE - 64 + Construcoes.EIXO_Y)),
                galinhas = listOf(Zona("Galinheiro", 32, 3, 4, 4), Zona("Praça", 13, 9, 1, 2)),
                brasas = listOf(Zona("Toca", 51, 34, 7, 6), Zona("Campos", 14, 28, 8, 5)),
            ),
            inicio = 8 to 6,
            id = ID,
        )
    }

    // ---- Os pontos ------------------------------------------------------------------------------

    private val PONTOS = listOf(
        Ponto("casa", "Casa da Vó Ume", TipoDePonto.CASA, 7, 3, 8, 6, largura = 3, altura = 3),
        Ponto("forja", "Forja do Tetsu", TipoDePonto.LOJA, 2, 3, 3, 6, largura = 3, altura = 3),
        Ponto("estalagem", "Estalagem da Aurora", TipoDePonto.ESTALAGEM, 16, 3, 17, 6, largura = 4, altura = 3),
        Ponto("templo", "Templo da Aurora", TipoDePonto.TEMPLO, 10, 0, 11, 3, largura = 3, altura = 3),
        Ponto("quadro", "Quadro de missões", TipoDePonto.QUADRO, 12, 7, 12, 8),
        Ponto("cabana", "Cabana do Piaro", TipoDePonto.TREINO, 2, 19, 3, 22, largura = 3, altura = 3),
        Ponto(
            "memorial", "Memorial de Julius", TipoDePonto.MEMORIAL, 4, 31, 4, 33,
            texto = "\"Julius, o Herói da Aurora. Partiu há 45 anos para selar o Rei Demônio. Não voltou.\"",
            largura = 2, altura = 2,
        ),
        Ponto(
            "toca", "Toca das Brasas", TipoDePonto.TOCA, 53, 33, 54, 35, largura = 3, altura = 2,
            destino = TocaDasBrasas.ID, destinoColuna = TocaDasBrasas.ENTRADA.first, destinoLinha = TocaDasBrasas.ENTRADA.second,
        ),
        Ponto(
            "saida", "Bosque dos Sussurros", TipoDePonto.SAIDA, 59, 11, 59, 12, altura = 3,
            destino = BosqueDosSussurros.ID, destinoColuna = BosqueDosSussurros.DO_VALE.first, destinoLinha = BosqueDosSussurros.DO_VALE.second,
            exige = Regiao.VALE_DO_TRIGO.marcoDoChefe,
            fechado = "Troncos queimados fecham a estrada. Só passa quem vencer a coisa que se esconde na Toca das Brasas.",
        ),
    )

    private val PLACAS = listOf(
        Ponto(
            "placa.vila", "Placa", TipoDePonto.PLACA, 12, 11, 12, 12,
            texto = "Vila Aurora. Norte: o templo. Leste: a ponte e a fazenda. Sul: a cabana do Piaro.",
        ),
        Ponto(
            "placa.fazenda", "Placa", TipoDePonto.PLACA, 38, 11, 38, 12,
            texto = "Fazenda do Seu Inaba. Os espantalhos NÃO andam. Por enquanto.",
        ),
        Ponto(
            "placa.bosque", "Placa", TipoDePonto.PLACA, 56, 11, 56, 12,
            texto = "Bosque dos Sussurros. Quem entra ouve vozes. Quem sai não conta o que ouviu.",
        ),
        Ponto(
            "placa.cemiterio", "Placa", TipoDePonto.PLACA, 10, 32, 11, 32,
            texto = "Aqui descansa o povo do vale. Fale baixo.",
        ),
        Ponto(
            "placa.pedreira", "Placa", TipoDePonto.PLACA, 43, 33, 44, 33,
            texto = "Pedreira do Vale. Desde o ataque, quem desce não volta. Ass.: Tetsu.",
        ),
    )

    // ---- As áreas ---------------------------------------------------------------------------------

    // Os níveis crescem da vila para o sudeste: perto de casa, corvos e javalis novos; na pedreira e na
    // toca, os bandos mais fortes, já perto do teto do vale (30).
    private val ZONAS = listOf(
        Zona("Toca das Brasas", 49, 30, 11, 14, niveis = 23..29),
        Zona("Pedreira", 30, 32, 19, 12, niveis = 19..26),
        Zona("Cemitério", 0, 28, 11, 10, niveis = 15..22),
        Zona("Campos Queimados", 12, 26, 12, 9, niveis = 11..18),
        Zona("Moinho", 50, 0, 6, 10, niveis = 8..12),
        Zona("Fazenda do Seu Inaba", 30, 0, 20, 12, niveis = 5..9),
        Zona("Pomar", 31, 13, 10, 11, niveis = 5..11),
        Zona("Lagoa dos Sapos", 44, 14, 10, 9, niveis = 8..14),
        Zona("Beira do Bosque", 54, 0, 6, 30, niveis = 11..19),
        Zona("Cabana do Piaro", 0, 17, 11, 9, niveis = 1..3),
        Zona("Trigal Grande", 12, 17, 12, 9, niveis = 3..6),
        Zona("Vila Aurora", 0, 0, 24, 12),
    )

    // ---- Os moradores -----------------------------------------------------------------------------

    private val MORADORES = listOf(
        Morador(
            Personagem.VO_UME,
            Aparencia("Ume", cabelo = CorDoCabelo.GRISALHO, roupa = RoupaInicial.LAVRADOR, genero = Genero.HEROINA, penteado = Penteado.COQUE),
            Equipamento(), 6, 6, raio = 2, peleDoHeroi = true, velocidade = 1.1f,
        ),
        Morador(
            Personagem.YUTO,
            Aparencia("Yuto", roupa = RoupaInicial.LENHADOR, penteado = Penteado.ESPETADO),
            Equipamento(), 14, 7, raio = 3, peleDoHeroi = true, cabeloDoHeroi = true, crianca = true, velocidade = 2.6f,
        ),
        Morador(
            Personagem.AKARI,
            Aparencia("Akari", TomDePele.ROSADA, CorDoCabelo.RUIVO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.RABO),
            Equipamento(peito = Vestido(Conjunto.MONGE)), 14, 6, raio = 2,
        ),
        Morador(
            Personagem.AYAME,
            Aparencia("Ayame", TomDePele.CLARA, CorDoCabelo.PRETO, RoupaInicial.ANDARILHO, Genero.HEROINA, Penteado.LONGO),
            Equipamento(peito = Vestido(Conjunto.ORACULO)), 12, 4, raio = 1, velocidade = 1f,
        ),
        Morador(
            Personagem.TETSU,
            Aparencia("Tetsu", TomDePele.ESCURA, CorDoCabelo.PRETO, RoupaInicial.LENHADOR, Genero.HEROI, Penteado.ESPETADO),
            Equipamento(arma = Empunhada(Arma.MARTELO_E_ESCUDO_PIPA)), 4, 6, raio = 0,
        ),
        Morador(
            Personagem.PIARO,
            Aparencia("Piaro", TomDePele.MORENA, CorDoCabelo.GRISALHO, RoupaInicial.ANDARILHO, Genero.HEROI, Penteado.RABO),
            Equipamento(arma = Empunhada(Arma.CAJADO_DE_GALHO_VIVO)), 6, 22, raio = 1, velocidade = 1f,
        ),
        Morador(
            Personagem.INABA,
            Aparencia("Inaba", TomDePele.BRONZE, CorDoCabelo.GRISALHO, RoupaInicial.LAVRADOR, Genero.HEROI, Penteado.ESPETADO),
            Equipamento(), 34, 9, raio = 2, velocidade = 1.2f,
        ),
    )
}
