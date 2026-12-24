package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Casas
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Estilo
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Placa
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.arte.TILE
import io.github.filipe00x.rpg.historia.Personagem

/**
 * A Estrada Real, a região 3 (níveis 75 a 135), 84×54 tiles. A estrada larga corre do Bosque, a oeste, aos Lagos,
 * a leste, e passa pela porta de Valcoroa, a capital: uma cidade de muralhas brancas, com o castelo no alto, o
 * Grande Templo e a Guilda aos lados dele, a praça da fonte no meio, o mercado e as casas embaixo. O rio serve de
 * fosso, a oeste. Fora dos muros ficam o Bosque de Outono e a curva da carroça, do lado de lá do rio; a Ponte Velha,
 * ao sul; o Cemitério dos Cavaleiros e a Muralha Velha, a leste; e o Ferro-Velho, a sudeste, com o forte do Barão.
 */
object EstradaReal {
    const val ID = "estrada"

    /** Onde aparece quem vem do Bosque e dos Lagos. */
    val DO_BOSQUE = 1 to 33
    val DOS_LAGOS = 78 to 33

    /** Na frente da porta de cada lugar em que se entra. */
    val DO_CASTELO = 47 to 10
    val DO_TEMPLO = 35 to 10
    val DA_GUILDA = 57 to 10
    val DO_FORTE = 69 to 44

    /** A praça, ao sul da Fonte do Herói, com espaço dos dois lados. */
    val PRACA = 50 to 17

    /** O corredor do mercado, entre as duas filas de bancas. */
    val MERCADO = 56 to 21

    /** O canto do pátio da Guilda em que o herói começa o duelo, virado para o leste. */
    val PATIO = 56.5f to 13.5f

    /** O jardim ao lado da fonte, onde o grupo senta no fim do dia. */
    val JARDIM = 43 to 17

    /** O marco de quando a cidade começa a queimar (o Barão caiu) e o de quando o fogo se apaga. */
    private val FOGO_COMECA = Regiao.ESTRADA_REAL.marcoDoChefe
    private const val FOGO_ACABA = "passo.rei"

    val mapa: MapaRegiao by lazy {
        Construtor(84, 54, Bioma.ESTRADA, semente = 3).run {
            rio(2.6f, 26 to 0, 24 to 12, 25 to 22, 25 to 33, 28 to 40, 31 to 46, 30 to 53)
            campos()
            estradas()
            cidade()
            oeste()
            sul()
            leste()
            ferroVelho()
            gente()
            areas()
            natureza()
            fechar(ID, "Estrada Real", Regiao.ESTRADA_REAL.faixa, DO_BOSQUE, clima = Clima.NUVENS)
        }
    }

    // ---- O chão: os campos dourados, a cidade calçada, a estrada e as trilhas. --------------------------------

    private fun Construtor.campos() {
        mancha(Solo.TRIGO, 36f, 38.4f, 4.4f, 2.2f)
        mancha(Solo.TRIGO, 55f, 37.6f, 4f, 1.9f)
        mancha(Solo.FLORES, 9f, 9f, 4f, 3f)
        mancha(Solo.FLORES, 38f, 49f, 4f, 2.4f)
        mancha(Solo.FLORES, 59f, 31f, 3.4f, 1.2f)
        mancha(Solo.FLORES, 36f, 30.6f, 4f, 1.4f)
        mancha(Solo.TRIGO, 41.5f, 42.4f, 2.6f, 1.3f)
        // O chão do cemitério, da muralha caída e do pátio do forte.
        mancha(Solo.CASCALHO, 79f, 37f, 4f, 2.2f)
        mancha(Solo.CASCALHO, 55.5f, 47f, 6f, 3.4f)
        area(Solo.CASCALHO, 61, 43, 21, 8)
        mancha(Solo.ROCHA, 69f, 48f, 5f, 2.4f)
        // Dentro dos muros.
        area(Solo.CALCADA, 31, 9, 33, 2)
        area(Solo.CALCADA, 45, 11, 4, 17)
        area(Solo.CALCADA, 40, 12, 14, 7)
        area(Solo.CALCADA, 31, 15, 9, 2)
        area(Solo.CALCADA, 50, 18, 13, 7)
        area(Solo.CALCADA, 31, 25, 33, 2)
        area(Solo.AREIA, 55, 11, 9, 6)
        mancha(Solo.FLORES, 34f, 19.4f, 3f, 1.7f, sobre = Construtor.ABERTO)
        mancha(Solo.FLORES, 42.4f, 20.6f, 2.4f, 1.3f, sobre = Construtor.ABERTO)
        mancha(Solo.FLORES, 53f, 6.6f, 1.6f, 1.4f, sobre = Construtor.ABERTO)
        reservar(30, 4, 34, 24)
    }

    private fun Construtor.estradas() {
        trilha(2, 0 to 33, 83 to 33)
        ponteDePedra(22, 33, 6)
        // O portão e a descida até a estrada.
        trilha(2, 46 to 28, 46 to 32, solo = Solo.CALCADA)
        // As trilhas de fora: o bosque, a curva da carroça e a ponte velha, o ferro-velho e o cemitério.
        trilha(1, 12 to 32, 11 to 26, 7 to 20, 12 to 12, 18 to 7)
        trilha(1, 13 to 35, 12 to 41, 16 to 45, 27 to 45)
        ponte(28, 45, 6)
        trilha(1, 33 to 45, 44 to 45, 46 to 40, 47 to 35)
        trilha(1, 60 to 35, 60 to 40, 56 to 43, 52 to 46)
        trilha(2, 60 to 40, 63 to 45, 69 to 45)
        trilha(2, 72 to 32, 72 to 23)
        trilha(1, 73 to 23, 74 to 16, 75 to 8)
        trilha(1, 36 to 17, 36 to 24)
    }

    // ---- Valcoroa. ----------------------------------------------------------------------------------------------

    private fun Construtor.cidade() {
        // A muralha: o norte, os lados e o sul, com as torres nos cantos e dos dois lados do portão.
        val muro = Cidades.muralha()
        val muroEmPe = Cidades.muralhaEmPe()
        fileira(muro, 30, 3, 63, 3, TipoDeObjeto.PEDRA)
        fileira(muroEmPe, 29, 4, 29, 27, TipoDeObjeto.PEDRA)
        fileira(muroEmPe, 64, 4, 64, 27, TipoDeObjeto.PEDRA)
        fileira(muro, 30, 28, 43, 28, TipoDeObjeto.PEDRA)
        fileira(muro, 50, 28, 63, 28, TipoDeObjeto.PEDRA)
        varios(Cidades.TORRE_DA_MURALHA, TipoDeObjeto.PEDRA, 28 to 3, 64 to 3, 28 to 28, 64 to 28, 44 to 28, 48 to 28, w = 2)
        por(Cidades.ARCO_DO_PORTAO, 46, 28, w = 2)
        varios(Cidades.mastro(0), TipoDeObjeto.CERCA, 43 to 30, 50 to 30)

        // A rua de cima: o templo, o castelo e a guilda.
        predio(
            "templo", "Grande Templo", TipoDePonto.TOCA, Cidades.GRANDE_TEMPLO, 32, 5, w = 7, h = 4,
            destino = Triple(GrandeTemplo.ID, GrandeTemplo.ENTRADA.first, GrandeTemplo.ENTRADA.second),
        )
        predio(
            "castelo", "Castelo de Valcoroa", TipoDePonto.TOCA, Cidades.CASTELO, 42, 5, w = 10, h = 4,
            destino = Triple(CasteloDeValcoroa.ID, CasteloDeValcoroa.ENTRADA.first, CasteloDeValcoroa.ENTRADA.second),
        )
        predio(
            "guilda", "Guilda dos Aventureiros", TipoDePonto.TOCA, Casas.casa(Estilo.CAPITAL, 5, Placa.GUILDA, 1), 55, 6, w = 5,
            destino = Triple(GuildaDeValcoroa.ID, GuildaDeValcoroa.ENTRADA.first, GuildaDeValcoroa.ENTRADA.second),
        )
        quadro(53, 9)
        varios(Cidades.mastro(0), TipoDeObjeto.CERCA, 44 to 9, 50 to 9)
        varios(Cidades.mastro(3), TipoDeObjeto.CERCA, 32 to 9, 38 to 9)
        fumaca(55, 6, 80 - 12, -11)

        // A praça da fonte.
        monumento(
            "fonte", "Fonte do Herói", Cidades.FONTE_DO_HEROI, 45, 14, 4, 2,
            "Na placa do herói, um nome foi raspado e escrito por cima. E de novo. E de novo. Embaixo: 'Subiu aos céus.'",
        )
        varios(Marcos.LAMPIAO, TipoDeObjeto.CERCA, 40 to 12, 53 to 12, 40 to 18, 49 to 20, 49 to 24, 44 to 20, 44 to 24)
        varios(Salas.BANCO, TipoDeObjeto.CERCA, 41 to 13, 51 to 13, w = 2)

        // A armaria do Mestre Bizen e o jardim.
        predio("armaria", "Armaria do Mestre Bizen", TipoDePonto.LOJA, Casas.casa(Estilo.CAPITAL, 4, Placa.LOJA), 32, 12, w = 4)
        casa(Casas.casa(Estilo.CAPITAL, 3, variante = 2), 37, 11)
        fumaca(32, 12, 64 - 12, -11)
        fumaca(37, 11, 48 - 12, -11)
        por(Salas.ARMEIRO, 31, 17, w = 2, tipo = TipoDeObjeto.CERCA)
        por(Salas.BANCO, 38, 20, w = 2, tipo = TipoDeObjeto.CERCA)

        // As casas de baixo.
        predio(
            "beco", "Casa do Beco", TipoDePonto.CASA, Casas.casa(Estilo.CAPITAL, 4, variante = 3), 31, 22, w = 4,
            texto = "Onze crianças e uma panela só. Você come um prato, segura a escada da goteira e sai com a vida e a magia cheias.",
        )
        predio("estalagem", "Estalagem do Escudo", TipoDePonto.ESTALAGEM, Casas.casa(Estilo.CAPITAL, 4, Placa.ESTALAGEM, 1), 37, 22, w = 4)
        casa(Casas.casa(Estilo.CAPITAL, 3), 41, 22)
        fumaca(31, 22, 64 - 12, -11)
        fumaca(37, 22, 64 - 12, -11)

        // O mercado: duas filas de bancas e as mercadorias pelo chão.
        for ((i, c) in listOf(51, 54, 57, 60).withIndex()) por(Cidades.banca(i), c, 19, w = 2, tipo = TipoDeObjeto.CERCA)
        for ((i, c) in listOf(51, 54, 57).withIndex()) por(Cidades.banca(i + 2), c, 23, w = 2, tipo = TipoDeObjeto.CERCA)
        por(Cidades.CARROCA, 60, 23, w = 3, tipo = TipoDeObjeto.PEDRA)
        varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 50 to 19, 59 to 23, 63 to 19)
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 53 to 19, 62 to 19, 50 to 23)

        // O pátio da Guilda, com as armas no fundo e a cerca do lado do mercado.
        por(Salas.ARMEIRO, 62, 11, w = 2, tipo = TipoDeObjeto.CERCA)
        varios(Cidades.mastro(1), TipoDeObjeto.CERCA, 54 to 11, 54 to 16)
        fileira(Objetos.CERCA, 54, 17, 63, 17, vaos = setOf(58 to 17, 59 to 17))
        varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 63 to 16)

        // As árvores da cidade, plantadas uma a uma.
        val outono = listOf(Natureza.ARVORE_DE_OUTONO, Natureza.ARVORE_DOURADA)
        for ((i, onde) in listOf(30 to 6, 39 to 6, 52 to 6, 61 to 6, 30 to 11, 33 to 18, 42 to 19, 34 to 20).withIndex()) {
            por(outono[i % 2], onde.first, onde.second, 2, 2, TipoDeObjeto.ARVORE)
        }

        // O ataque do Rei Demônio: o fogo nos telhados, do castelo ao mercado, até ele ir embora.
        for ((c, l) in listOf(43 to 6, 50 to 5, 56 to 7, 38 to 11, 33 to 13, 39 to 22, 42 to 22, 33 to 22, 34 to 6)) {
            incendio(c, l, 20f, FOGO_COMECA, FOGO_ACABA)
        }
        for ((c, l) in listOf(52 to 19, 58 to 23, 61 to 19)) incendio(c, l, 15f, FOGO_COMECA, FOGO_ACABA)
    }

    // ---- O lado de lá do rio: o Bosque de Outono e a Curva da Carroça. --------------------------------------------

    private fun Construtor.oeste() {
        placa("estrada", 4, 32, "Estrada Real. Valcoroa fica depois da ponte. Quem usa armadura, levante a viseira.")
        varios(Cidades.MARCO_DA_ESTRADA, TipoDeObjeto.CERCA, 10 to 32, 21 to 35)
        // A tábua do pedágio some quando o cobrador cai.
        passageiro(Construcoes.PLACA, 20, 32, tipo = TipoDeObjeto.CERCA, ate = "missao.estrada.pedagio")
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 19 to 35)
        varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 18 to 35)
        bau("outono", 19, 5)
        por(Cidades.CARROCA_TOMBADA, 13, 39, w = 3, tipo = TipoDeObjeto.PEDRA)
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 17 to 40, 11 to 39)
        por(Cidades.BARRIL, 16, 41, tipo = TipoDeObjeto.CERCA)
        bau("curva", 4, 49)
        varios(Natureza.ROCHEDO_PARDO, TipoDeObjeto.PEDRA, 3 to 14, 17 to 21, 5 to 42, w = 2, h = 2)
    }

    // ---- Ao sul da estrada: o moinho, os campos e a Ponte Velha. --------------------------------------------------

    private fun Construtor.sul() {
        placa("sul", 48, 35, "Ao sul, a Ponte Velha. A leste, a Muralha Velha e o Ferro-Velho. Volte antes do sino.")
        por(Construcoes.MOINHO, 40, 37, w = 3, h = 3, tipo = TipoDeObjeto.CASA)
        moinho(40 * TILE + Construcoes.EIXO_X, 40 * TILE - 64 + Construcoes.EIXO_Y)
        varios(Construcoes.FENO, TipoDeObjeto.FENO, 44 to 38, 39 to 40)
        por(Cidades.CARROCA, 40, 46, w = 3, tipo = TipoDeObjeto.PEDRA)
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 35 to 43, 41 to 43)
        varios(Cidades.MARCO_DA_ESTRADA, TipoDeObjeto.CERCA, 30 to 32, 54 to 35, 68 to 32)
        bau("ponte", 47, 50)
    }

    // ---- A leste: o Cemitério dos Cavaleiros e a Muralha Velha. ---------------------------------------------------

    private fun Construtor.leste() {
        for ((i, l) in listOf(5, 8, 11, 14, 17).withIndex()) for (c in listOf(67, 69, 78, 80)) {
            if (c == 78 && l in 8..11) continue
            por(Construcoes.LAPIDE, c + i % 2, l, tipo = TipoDeObjeto.CERCA)
        }
        varios(Construcoes.LAPIDE, TipoDeObjeto.CERCA, 72 to 5, 78 to 21, 81 to 21)
        fileira(Objetos.CERCA, 67, 2, 82, 2)
        monumento(
            "herois", "Lápides lixadas", Construcoes.MEMORIAL, 69, 20, 2, 2,
            "Três heróis da Aurora. Alguém lixou os nomes até a pedra ficar lisa. As datas ficaram: uma a cada geração.",
        )
        monumento("vazia", "Lápide vazia", Construcoes.MEMORIAL, 76, 9, 2, 2, "'Vazio. Ele subiu aos céus.' E embaixo, riscado com um prego: 'mentira'.")
        fileira(Construcoes.MURO, 67, 23, 82, 23, vaos = setOf(72 to 23, 73 to 23, 79 to 23))
        varios(Construcoes.ARVORE_SECA, TipoDeObjeto.ARVORE, 66 to 6, 80 to 4, 66 to 17, 80 to 19, 70 to 4, w = 2, h = 2)
        bau("cemiterio", 81, 11, pc = 81, pl = 12)

        // A muralha de antes desta, com o portão caído, e o acampamento vazio.
        fileira(
            Cidades.muralha(), 66, 26, 82, 26, TipoDeObjeto.PEDRA,
            vaos = setOf(68 to 26, 70 to 26, 71 to 26, 72 to 26, 73 to 26, 74 to 26, 75 to 26, 79 to 26, 80 to 26),
        )
        varios(Cidades.TORRE_QUEBRADA, TipoDeObjeto.PEDRA, 70 to 26, 74 to 26, w = 2)
        por(Construcoes.ROCHEDO, 79, 25, w = 2, h = 2, tipo = TipoDeObjeto.PEDRA)
        por(Marcos.FOGUEIRA, 81, 38, w = 2, tipo = TipoDeObjeto.CERCA)
        varios(Marcos.BANCO_DE_TORA, TipoDeObjeto.CERCA, 79 to 39)
        por(Marcos.LENHA, 75, 39, w = 2, tipo = TipoDeObjeto.CERCA)
        varios(Salas.OSSOS, TipoDeObjeto.ENFEITE, 77 to 39)
    }

    // ---- O Ferro-Velho e o forte do Barão. -------------------------------------------------------------------------

    private fun Construtor.ferroVelho() {
        placa("ferro", 62, 38, "Ferro-Velho. Deixe o ferro e leve a vida. (A letra é torta, e a tinta é ferrugem.)")
        predio(
            "forte", "Forte de Ferrugem", TipoDePonto.TOCA, Cidades.FORTE_DE_FERRUGEM, 66, 40, w = 6,
            destino = Triple(ForteDeFerrugem.ID, ForteDeFerrugem.ENTRADA.first, ForteDeFerrugem.ENTRADA.second), solidez = TipoDeObjeto.PEDRA,
        )
        fileira(Cidades.muralha(1), 63, 42, 65, 42, TipoDeObjeto.PEDRA)
        fileira(Cidades.muralha(1), 72, 42, 82, 42, TipoDeObjeto.PEDRA)
        varios(Cidades.mastro(2), TipoDeObjeto.CERCA, 65 to 43, 72 to 43)
        varios(Cidades.ARMADURA_VAZIA, TipoDeObjeto.PEDRA, 66 to 47, 72 to 47, 66 to 50, 72 to 50, 75 to 44, 79 to 44)
        varios(Cidades.SUCATA, TipoDeObjeto.CERCA, 50 to 42, 60 to 43, 61 to 49, 51 to 50, 57 to 51, 74 to 46, 79 to 47, 76 to 50, 63 to 51, w = 2)
        varios(Construcoes.ARVORE_SECA, TipoDeObjeto.ARVORE, 53 to 40, 47 to 46, 81 to 43, w = 2, h = 2)
        bau("ferro", 81, 50, pc = 80, pl = 50)
    }

    private fun Construtor.gente() {
        morador(Personagem.DAIGO, 49, 30, raio = 1)
        morador(Personagem.BIZEN, 36, 16)
        morador(Personagem.NORI, 35, 26)
        morador(Personagem.TITA, 32, 26, raio = 3)
        morador(Personagem.KIKU, 54, 21, raio = 1)
        morador(Personagem.JUN, 61, 15)
        morador(Personagem.LEONEL, 43, 16, desde = "passo.leonel", ate = "passo.rei")
    }

    private fun Construtor.areas() {
        passagem(
            "saida.bosque", "Bosque dos Sussurros", TipoDePonto.SAIDA, 0, 32, 1, 4, 0, 33,
            Triple(BosqueDosSussurros.ID, BosqueDosSussurros.DA_ESTRADA.first, BosqueDosSussurros.DA_ESTRADA.second),
        )
        // A estrada para os Lagos, fechada pelos escudos do Barão.
        val chefe = Regiao.ESTRADA_REAL.marcoDoChefe
        for (l in 32..35) passageiro(Cidades.SUCATA, 81, l, w = 2, ate = chefe)
        passagem(
            "saida.lagos", "Lagos de Névoa", TipoDePonto.SAIDA, 81, 32, 3, 4, 80, 33,
            Triple(LagosDeNevoa.ID, LagosDeNevoa.DA_ESTRADA.first, LagosDeNevoa.DA_ESTRADA.second), exige = chefe,
            fechado = "Escudos enferrujados fecham a estrada, encaixados uns nos outros. Quando você tira um, outro toma o lugar.",
        )

        zona("Valcoroa", 28, 0, 38, 29)
        zona("Portas de Valcoroa", 27, 29, 38, 8)
        zona("Estrada do Oeste", 4, 29, 19, 8, niveis = 75..84)
        zona("Bosque de Outono", 1, 1, 23, 28, niveis = 76..90)
        zona("Curva da Carroça", 1, 37, 24, 16, niveis = 80..94)
        zona("Cemitério dos Cavaleiros", 66, 1, 18, 24, niveis = 90..106)
        zona("Ponte Velha", 25, 37, 24, 16, niveis = 94..108)
        zona("Muralha Velha", 66, 25, 18, 14, niveis = 104..120)
        zona("Ferro-Velho", 49, 37, 35, 16, niveis = 114..130)
        lugar(Lugar("Valcoroa", "Guilda, armaria e quadro", TipoLugar.VILA, 46, 17, resumo = "Guilda e armaria"))
        lugar(Lugar("Bosque dos Sussurros", "Região 2 · nível 30 a 75", TipoLugar.SAIDA, 0, 33, resumo = "Nível 30 a 75"))
        lugar(Lugar("Lagos de Névoa", "Região 4 · nível 135 ou mais", TipoLugar.SAIDA, 83, 33, resumo = "Nível 135 ou mais"))
    }

    private fun Construtor.natureza() {
        val outono = listOf(Natureza.ARVORE_DE_OUTONO, Natureza.ARVORE_DE_OUTONO, Natureza.ARVORE_DOURADA)
        // O lugar de cada luta fica aberto.
        reservar(13, 30, 11, 8)
        reservar(7, 12, 10, 8)
        reservar(9, 41, 11, 7)
        reservar(69, 7, 12, 11)
        reservar(34, 42, 11, 7)
        reservar(66, 27, 16, 12)
        reservar(50, 42, 12, 9)
        reservar(31, 29, 34, 1)
        borda(outono, fundura = 4)
        mata(outono, 4.5f, 6f, 3.4f, 5f)
        mata(outono, 19f, 14f, 3.6f, 5f)
        mata(outono, 18f, 26f, 4f, 3f)
        mata(outono, 4f, 25f, 3f, 3.4f)
        mata(outono, 5f, 46f, 4f, 3.4f)
        mata(outono, 20f, 50f, 5f, 3f)
        mata(outono, 21f, 40f, 2.6f, 2.6f)
        mata(outono, 36f, 51.5f, 4f, 2f)
        for ((c, l) in listOf(32 to 30, 38 to 30, 52 to 30, 57 to 29, 62 to 30, 51 to 36, 63 to 35)) {
            por(outono[(c + l) % 3], c, l, 2, 2, TipoDeObjeto.ARVORE)
        }
        espalhar(24, listOf(Natureza.MOITA_DE_OUTONO), TipoDeObjeto.ARBUSTO)
        espalhar(10, outono, TipoDeObjeto.ARVORE, 1, 1, 24, 52, lado = 2)
        espalhar(8, listOf(Natureza.PEDRA_PARDA_), TipoDeObjeto.PEDRA)
        espalhar(8, listOf(Natureza.MOITA_SECA), TipoDeObjeto.ARBUSTO, 66, 1, 17, 22)
    }
}
