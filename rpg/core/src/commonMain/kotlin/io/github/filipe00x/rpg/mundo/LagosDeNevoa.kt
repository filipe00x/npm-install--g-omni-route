package io.github.filipe00x.rpg.mundo

import io.github.filipe00x.rpg.arte.Bioma
import io.github.filipe00x.rpg.arte.Casas
import io.github.filipe00x.rpg.arte.Cidades
import io.github.filipe00x.rpg.arte.Construcoes
import io.github.filipe00x.rpg.arte.Estilo
import io.github.filipe00x.rpg.arte.Marcos
import io.github.filipe00x.rpg.arte.MarcosDosLagos
import io.github.filipe00x.rpg.arte.Natureza
import io.github.filipe00x.rpg.arte.Objetos
import io.github.filipe00x.rpg.arte.Placa
import io.github.filipe00x.rpg.arte.Salas
import io.github.filipe00x.rpg.arte.Solo
import io.github.filipe00x.rpg.gfx.Cor
import io.github.filipe00x.rpg.historia.Personagem

/**
 * Os Lagos de Névoa, a região 4 (níveis 135 a 200), 78×52 tiles. No meio do lago grande fica Brumal, a cidade em cima
 * de estacas, com a carroça da Panela Feliz na rua do meio; do lado de lá, num deque só dela, a casa da Tsumugi. A
 * noroeste, o campo dos retirantes, que fugiram do Brejo Faminto. Ao norte, a costa em que a água pega fogo sem queimar,
 * de frente para um chifre de pedra que sai do lago; ao sul, o juncal e o cemitério de barcos. A sudeste, o que o brejo
 * já comeu, a Vila Taboa, e a boca dele. A leste, a estrada dos Montes de Ferro, fechada pelo lodo da Bruxa.
 */
object LagosDeNevoa {
    const val ID = "lagos"

    /** Onde aparece quem vem da Estrada Real, dos Montes de Ferro, da casa da Tsumugi e do brejo. */
    val DA_ESTRADA = 1 to 26
    val DOS_MONTES = 72 to 19
    val DA_TSUMUGI = 48 to 11
    val DO_BREJO = 71 to 49

    /** De frente para o balcão da Panela Feliz, e a ponta do cais comprido. */
    val PANELA = 32 to 17
    val CAIS = 36 to 25

    private val LUZ_DO_FOGO = Cor.rgb(0xF8A848)
    private val LUZ_DA_LANTERNA = Cor.rgb(0xF8D078)
    private val FOGO_FATUO = Cor.rgb(0x78C8F0)
    private val LUZ_DO_CALDO = Cor.rgb(0x98E058)

    val mapa: MapaRegiao by lazy {
        Construtor(78, 52, Bioma.LAGOS, semente = 41).run {
            aguas()
            estradas()
            brumal()
            retirantes()
            norte()
            sul()
            brejo()
            gente()
            areas()
            natureza()
            fechar(ID, "Lagos de Névoa", Regiao.LAGOS_DE_NEVOA.faixa, DA_ESTRADA, clima = Clima.NEVOA, penumbra = 34, corDaPenumbra = Cor.rgb(0x1C2C3A))
        }
    }

    // ---- O lago, o riacho que desce das Pedras da Enguia e o lodo do sudeste. --------------------------------------

    private fun Construtor.aguas() {
        mancha(Solo.FLORES, 9f, 21.5f, 4f, 2f)
        mancha(Solo.AREIA, 33f, 19.5f, 19f, 13f)
        mancha(Solo.AREIA, 47f, 11.5f, 9f, 6.8f)
        mancha(Solo.AGUA, 33f, 19.5f, 18f, 12f)
        mancha(Solo.AGUA, 47f, 11.5f, 8f, 5.8f)
        rio(2.2f, 64 to 4, 60 to 8, 54 to 11, 50 to 12)
        mancha(Solo.AGUA, 65f, 4f, 3.6f, 2.4f)
        // O juncal e os poços dele.
        mancha(Solo.LAMA, 12f, 45f, 10f, 5f)
        mancha(Solo.AGUA, 14f, 49f, 4f, 1.9f)
        mancha(Solo.AGUA, 21.5f, 42.5f, 2.6f, 1.7f)
        mancha(Solo.LAMA, 9.5f, 33.5f, 5f, 2.8f)
        // O cemitério de barcos: areia, lodo e a água que sobrou.
        mancha(Solo.AREIA, 36f, 42.5f, 9f, 6f)
        mancha(Solo.AGUA, 35f, 49.4f, 5f, 1.8f)
        mancha(Solo.AGUA, 44.5f, 41f, 2.4f, 1.8f)
        // O que o brejo comeu.
        mancha(Solo.LAMA, 57f, 40f, 9.5f, 9f)
        mancha(Solo.LAMA, 71f, 38f, 6f, 12f)
        mancha(Solo.AGUA, 52f, 47.5f, 3f, 1.9f)
        mancha(Solo.AGUA, 63f, 36.5f, 2.2f, 1.7f)
        mancha(Solo.AGUA, 75f, 33.5f, 2.2f, 3f)
        mancha(Solo.AGUA, 66.5f, 46.5f, 2.4f, 1.6f)
    }

    private fun Construtor.estradas() {
        trilha(2, 0 to 26, 8 to 26, 13 to 18, 16 to 18)
        trilha(1, 13 to 19, 12 to 15, 10 to 13)
        // A costa do norte, por cima do lago, até as Pedras da Enguia.
        trilha(1, 11 to 11, 17 to 6, 24 to 4, 46 to 3, 56 to 4, 58 to 8, 62 to 11, 63 to 18)
        ponte(56, 8, 6)
        // O sul: o juncal, o cemitério de barcos e a volta pela margem.
        trilha(1, 8 to 27, 12 to 31, 24 to 34, 44 to 34, 53 to 28, 57 to 21)
        trilha(1, 11 to 31, 7 to 36, 9 to 41, 9 to 45, 15 to 45)
        trilha(1, 33 to 34, 32 to 40, 34 to 43)
        // O leste: a estrada dos Montes, a Vila Taboa e a boca do brejo.
        trilha(2, 53 to 19, 77 to 19)
        trilha(1, 53 to 29, 53 to 35, 55 to 40, 62 to 41, 69 to 41)
        trilha(1, 67 to 20, 68 to 27, 69 to 32, 69 to 48, 71 to 48)
    }

    // ---- Brumal: a rua em cima da água. ----------------------------------------------------------------------------

    private fun Construtor.brumal() {
        // Os deques: a rua, a passarela do oeste, a do leste, os dois cais e o da Tsumugi.
        area(Solo.MADEIRA, 20, 12, 26, 9)
        area(Solo.MADEIRA, 14, 17, 6, 2)
        area(Solo.MADEIRA, 46, 18, 7, 2)
        area(Solo.MADEIRA, 24, 21, 2, 5)
        area(Solo.MADEIRA, 36, 21, 2, 7)
        area(Solo.MADEIRA, 45, 8, 7, 5)
        area(Solo.MADEIRA, 48, 13, 2, 5)
        for ((c, l, n) in listOf(Triple(20, 21, 4), Triple(26, 21, 10), Triple(38, 21, 8), Triple(16, 19, 4), Triple(46, 20, 5), Triple(24, 26, 2), Triple(36, 28, 2), Triple(45, 13, 3), Triple(50, 13, 2))) {
            por(MarcosDosLagos.estacas(n), c, l, w = n, tipo = TipoDeObjeto.CERCA, noChao = true)
        }

        // As casas de tábua, a loja, a taverna e a estalagem.
        casa(Casas.casa(Estilo.PALAFITA, 3), 20, 12)
        predio("loja", "Loja de lã da Tsumugi", TipoDePonto.LOJA, Casas.casa(Estilo.PALAFITA, 3, Placa.LOJA, 1), 24, 12)
        predio(
            "panela", "A Panela Feliz", TipoDePonto.CASA, MarcosDosLagos.PANELA_FELIZ, 29, 13, w = 5, h = 3, porta = 3, solidez = TipoDeObjeto.PEDRA,
            texto = "A panela nunca sai do fogo. Você come duas tigelas, e o mundo fica menos grande. Vida e magia cheias.",
        )
        predio("estalagem", "Estalagem da Garoa", TipoDePonto.ESTALAGEM, Casas.casa(Estilo.PALAFITA, 4, Placa.ESTALAGEM, 1), 35, 12, w = 4)
        casa(Casas.casa(Estilo.PALAFITA, 3, variante = 2), 40, 12)
        quadro(44, 15)
        // O vapor do panelão e a fumaça da chaminé.
        fumaca(29, 13, 10, 12)
        fumaca(29, 13, 68, -20)
        lume(29, 15, LUZ_DO_FOGO, raio = 30, dx = 10, dy = 6)
        lume(32, 14, LUZ_DO_FOGO, raio = 34, dx = 4, dy = 8)

        // A rua: as mesas de fora, os barris, as redes e as lanternas.
        varios(Salas.MESA_REDONDA, TipoDeObjeto.CERCA, 28 to 18, 34 to 18, w = 2)
        varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 23 to 14, 34 to 15, 20 to 20, 45 to 20)
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 23 to 13, 39 to 14, 45 to 19)
        varios(MarcosDosLagos.REDE, TipoDeObjeto.CERCA, 41 to 18, w = 2)
        por(MarcosDosLagos.REDE, 27, 13, w = 2, tipo = TipoDeObjeto.CERCA)
        for ((c, l) in listOf(20 to 16, 27 to 20, 31 to 20, 40 to 20, 47 to 17, 52 to 17, 24 to 24, 37 to 27, 46 to 12)) {
            por(MarcosDosLagos.LANTERNA, c, l, tipo = TipoDeObjeto.CERCA)
            lume(c, l, LUZ_DA_LANTERNA, raio = 26, dx = 11, dy = -10)
        }
        galinheiro(42, 16, 2, 1)

        // Os barcos, amarrados aos cais; a barca da Nagi só volta quando alguém a traz.
        por(MarcosDosLagos.BARCO_DE_PESCA, 38, 24, w = 4, h = 2, tipo = TipoDeObjeto.CERCA)
        por(MarcosDosLagos.BOTE, 21, 23, w = 2, tipo = TipoDeObjeto.CERCA)
        por(MarcosDosLagos.BOTE_VERMELHO, 26, 25, w = 2, tipo = TipoDeObjeto.CERCA)
        passageiro(MarcosDosLagos.BOTE, 26, 23, w = 2, tipo = TipoDeObjeto.CERCA, desde = "missao.lagos.barca")

        // A casa da Tsumugi, num deque só dela.
        predio(
            "tear", "Casa da Tsumugi", TipoDePonto.TOCA, Casas.casa(Estilo.PALAFITA, 3, variante = 3), 47, 8,
            destino = Triple(CasaDaTsumugi.ID, CasaDaTsumugi.ENTRADA.first, CasaDaTsumugi.ENTRADA.second),
        )
        por(MarcosDosLagos.NOVELOS, 50, 10, tipo = TipoDeObjeto.CERCA)
        varios(
            Construcoes.VITORIA_REGIA, TipoDeObjeto.ENFEITE, 18 to 21, 19 to 24, 22 to 27, 29 to 24, 31 to 26, 32 to 24, 43 to 23, 45 to 25, 28 to 29,
            40 to 28, 25 to 10, 37 to 9, 41 to 11, 53 to 14, 43 to 10, 19 to 13, 17 to 15, noChao = true,
        )
    }

    // ---- O campo dos retirantes, que fugiram do brejo. --------------------------------------------------------------

    private fun Construtor.retirantes() {
        mancha(Solo.CAMINHO, 10f, 12.5f, 5f, 2.6f, sobre = Construtor.ABERTO)
        por(Marcos.FOGUEIRA, 10, 11, w = 2, tipo = TipoDeObjeto.CERCA)
        lume(10, 11, LUZ_DO_FOGO, raio = 36, dx = 16, dy = 8)
        for ((i, onde) in listOf(5 to 8, 9 to 7, 13 to 8, 4 to 12, 15 to 11, 6 to 15).withIndex()) {
            // Quando a Bruxa cai, metade volta para casa.
            val ate = if (i % 2 == 0) null else Regiao.LAGOS_DE_NEVOA.marcoDoChefe
            passageiro(MarcosDosLagos.barraca(i % 3), onde.first, onde.second, w = 2, h = 2, tipo = TipoDeObjeto.CASA, ate = ate)
        }
        por(MarcosDosLagos.VARAL, 7, 10, w = 2, tipo = TipoDeObjeto.CERCA)
        varios(Marcos.BANCO_DE_TORA, TipoDeObjeto.CERCA, 9 to 13, 13 to 12)
        por(Cidades.CARROCA, 2, 10, w = 3, tipo = TipoDeObjeto.PEDRA)
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 8 to 9, 14 to 14)
        por(Cidades.BARRIL, 12, 10, tipo = TipoDeObjeto.CERCA)
        passageiro(MarcosDosLagos.piaba(true), 9, 15, tipo = TipoDeObjeto.CERCA, desde = "missao.lagos.desenho.entregue")
        reservar(5, 10, 12, 6)
    }

    // ---- O norte: a costa dos fogos, o chifre e as Pedras da Enguia. -------------------------------------------------

    private fun Construtor.norte() {
        monumento(
            "chifre", "Chifre de pedra", MarcosDosLagos.CHIFRE_DE_PEDRA, 32, 9, 2, 1,
            "Um chifre de pedra sai do lago, da altura de uma casa. Chifre assim vem com uma cabeça. A cabeça está lá embaixo.",
            pc = 32, pl = 6,
        )
        por(MarcosDosLagos.BOTE, 50, 3, w = 2, tipo = TipoDeObjeto.CERCA)
        bau("fogos", 21, 2)
        // Sete pares de botas na areia, com a ponta para o lago, até alguém trazer os donos.
        for ((c, l) in listOf(17 to 7, 18 to 7, 20 to 7, 21 to 7, 22 to 7, 23 to 7, 24 to 7)) {
            passageiro(MarcosDosLagos.BOTAS, c, l, tipo = TipoDeObjeto.ENFEITE, ate = "missao.lagos.luzes", noChao = true)
        }
        varios(Natureza.ARVORE_MORTA, TipoDeObjeto.ARVORE, 29 to 0, 36 to 1, 44 to 0, 50 to 0, w = 2, h = 2)
        varios(Natureza.TABOA, TipoDeObjeto.ENFEITE, 26 to 7, 30 to 7, 34 to 7, 39 to 6, 44 to 6, 48 to 5)
        varios(MarcosDosLagos.CAIS_QUEBRADO, TipoDeObjeto.ENFEITE, 27 to 9, h = 3, noChao = true)
        varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 33 to 2, 42 to 2, noChao = true)
        for ((c, l) in listOf(27 to 7, 37 to 6, 42 to 6)) lume(c, l, FOGO_FATUO, raio = 18)
        // As pedras do riacho, em que as enguias se secam.
        varios(Construcoes.ROCHEDO, TipoDeObjeto.PEDRA, 55 to 1, 69 to 7, 66 to 12, 57 to 12, w = 2, h = 2)
        varios(Objetos.PEDRA, TipoDeObjeto.PEDRA, 60 to 5, 68 to 5, 59 to 11, 70 to 11)
        varios(Natureza.TABOA, TipoDeObjeto.ENFEITE, 62 to 6, 67 to 6, 63 to 2, 58 to 10)
        // Os potes amarrados na nascente, que temperam a água do campo.
        for ((i, onde) in listOf(61 to 7, 67 to 8, 68 to 10).withIndex()) {
            passageiro(MarcosDosLagos.pote(1 + i % 2), onde.first, onde.second, tipo = TipoDeObjeto.CERCA, ate = "missao.lagos.agua")
        }
        bau("enguia", 72, 3)
    }

    // ---- O sul: a margem dos salgueiros, o juncal e o cemitério de barcos. -------------------------------------------

    private fun Construtor.sul() {
        placa("lagos", 4, 24, "Lagos de Névoa. Brumal fica em cima da água. Siga as lanternas. Só as lanternas.")
        placa("sul", 15, 30, "Juncal, a oeste. Cemitério de Barcos, em frente. Quem ouvir um sino, conte até doze e volte.")
        // A carroça da família do Goro, atolada até o eixo.
        passageiro(MarcosDosLagos.CARROCA_COM_GENTE, 9, 30, w = 3, tipo = TipoDeObjeto.PEDRA, ate = "missao.lagos.retirantes")
        passageiro(Cidades.CARROCA_TOMBADA, 9, 30, w = 3, tipo = TipoDeObjeto.PEDRA, desde = "missao.lagos.retirantes", ate = "missao.lagos.retirantes.entregue")
        varios(Cidades.CAIXOTE, TipoDeObjeto.CERCA, 13 to 34)
        // O juncal: mais alto que gente.
        for ((c, l, r) in listOf(Triple(4f, 43f, 2.8f), Triple(18f, 47f, 3f), Triple(6f, 48f, 2.6f), Triple(17f, 40.5f, 2.4f), Triple(23f, 47f, 2f))) {
            mancha(Solo.TRIGO, c, l, r, r * 0.7f, sobre = setOf(Solo.GRAMA, Solo.LAMA))
        }
        varios(Natureza.TABOA, TipoDeObjeto.ENFEITE, 11 to 48, 17 to 48, 19 to 42, 24 to 43, 10 to 50, 16 to 51)
        passageiro(MarcosDosLagos.BOIA_NO_JUNCO, 10, 38, tipo = TipoDeObjeto.ENFEITE, ate = "missao.lagos.rede")
        bau("juncal", 2, 49)
        // Os barcos que o lago devolveu.
        varios(MarcosDosLagos.NAUFRAGIO, TipoDeObjeto.PEDRA, 27 to 37, 37 to 37, 41 to 45, 27 to 46, w = 4, h = 2)
        por(MarcosDosLagos.NOVELOS, 41, 39, tipo = TipoDeObjeto.CERCA)
        passageiro(MarcosDosLagos.FIO_NA_AREIA, 36, 39, w = 5, h = 3, tipo = TipoDeObjeto.ENFEITE, ate = "missao.lagos.fio", noChao = true)
        por(MarcosDosLagos.REDE, 33, 47, w = 2, tipo = TipoDeObjeto.CERCA)
        varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 31 to 39, 39 to 47, noChao = true)
        varios(Cidades.BARRIL, TipoDeObjeto.CERCA, 41 to 42, 26 to 44)
        bau("naufragio", 45, 49, pc = 44, pl = 49)
    }

    // ---- O sudeste: a Vila Taboa e a boca do brejo. -------------------------------------------------------------------

    private fun Construtor.brejo() {
        placa("taboa", 51, 31, "Vila Taboa. 43 moradores. (Embaixo, a carvão: 'e um brejo'.)")
        por(MarcosDosLagos.SINO_TORTO, 58, 35, w = 2, h = 2, tipo = TipoDeObjeto.PEDRA)
        varios(MarcosDosLagos.telhadoAfundado(0), TipoDeObjeto.CASA, 49 to 38, 58 to 45, w = 3, h = 2)
        por(MarcosDosLagos.telhadoAfundado(1), 61, 32, w = 3, h = 2, tipo = TipoDeObjeto.CASA)
        // A casa da Sumi, com a Piaba no telhado até alguém ir buscar.
        passageiro(MarcosDosLagos.PIABA_NO_TELHADO, 55, 36, w = 3, h = 2, tipo = TipoDeObjeto.CASA, ate = "missao.lagos.desenho")
        passageiro(MarcosDosLagos.telhadoAfundado(1), 55, 36, w = 3, h = 2, tipo = TipoDeObjeto.CASA, desde = "missao.lagos.desenho")
        varios(Construcoes.OSSOS, TipoDeObjeto.ENFEITE, 60 to 43, 66 to 34, 73 to 44, noChao = true)
        bau("taboa", 64, 49)

        // A última barca, encalhada no lodo.
        passageiro(MarcosDosLagos.BOTE, 73, 29, w = 2, tipo = TipoDeObjeto.CERCA, ate = "missao.lagos.barca")
        // Os potes com nome, em fila, até a boca.
        por(MarcosDosLagos.POTES, 72, 38, w = 2, tipo = TipoDeObjeto.CERCA)
        for ((i, onde) in listOf(67 to 36, 75 to 41, 68 to 44, 74 to 48).withIndex()) {
            por(MarcosDosLagos.pote(1 + i % 2), onde.first, onde.second, tipo = TipoDeObjeto.CERCA)
            lume(onde.first, onde.second, if (i % 2 == 0) Cor.rgb(0x9CCCF0) else Cor.rgb(0xB094E0), raio = 18)
        }
        lume(72, 38, Cor.rgb(0x9CCCF0), raio = 28, dx = 16)
        predio(
            "brejo", "Brejo Faminto", TipoDePonto.TOCA, MarcosDosLagos.BOCA_DO_BREJO, 70, 46, w = 4, h = 2, porta = 1,
            destino = Triple(BrejoFaminto.ID, BrejoFaminto.ENTRADA.first, BrejoFaminto.ENTRADA.second), solidez = TipoDeObjeto.PEDRA,
        )
        lume(70, 46, LUZ_DO_CALDO, raio = 34, dx = 32, dy = 8)
        bau("brejo", 76, 27, pc = 75, pl = 27)
    }

    private fun Construtor.gente() {
        morador(Personagem.BERTA, 34, 17, raio = 1, ate = "passo.panela")
        morador(Personagem.SABA, 37, 24, raio = 1)
        morador(Personagem.NAGI, 25, 23, raio = 1)
        morador(Personagem.GORO, 11, 13, raio = 1)
        morador(Personagem.SUMI, 8, 13, raio = 1)
    }

    private fun Construtor.areas() {
        passagem(
            "saida.estrada", "Estrada Real", TipoDePonto.SAIDA, 0, 25, 1, 4, 0, 26,
            Triple(EstradaReal.ID, EstradaReal.DOS_LAGOS.first, EstradaReal.DOS_LAGOS.second),
        )
        // A estrada dos Montes, com o lodo da Bruxa no meio.
        val chefe = Regiao.LAGOS_DE_NEVOA.marcoDoChefe
        passageiro(MarcosDosLagos.LODO_NA_ESTRADA, 75, 18, h = 4, ate = chefe)
        passagem(
            "saida.montes", "Montes de Ferro", TipoDePonto.SAIDA, 75, 18, 3, 4, 74, 19, null, exige = chefe,
            fechado = "O lodo respira no meio da estrada. Você pisa, e ele pisa de volta. Enquanto a Bruxa cozinhar, ele não seca.",
        )

        zona("Brumal", 14, 8, 39, 21)
        zona("Campo dos Retirantes", 1, 6, 17, 13)
        zona("Margem dos Salgueiros", 0, 29, 24, 9, niveis = 135..147)
        zona("Juncal", 0, 38, 26, 14, niveis = 140..153)
        zona("Cemitério de Barcos", 26, 35, 22, 17, niveis = 150..164)
        zona("Costa dos Fogos", 18, 0, 36, 8, niveis = 152..170)
        zona("Pedras da Enguia", 54, 0, 24, 16, niveis = 165..178)
        zona("Vila Taboa", 48, 30, 18, 22, niveis = 175..189)
        zona("Boca do Brejo", 66, 23, 12, 29, niveis = 185..198)
        zona("Estrada dos Montes", 60, 16, 18, 7, niveis = 178..190)
        lugar(Lugar("Brumal", "Loja, estalagem e quadro", TipoLugar.VILA, 32, 17, resumo = "Loja e estalagem"))
        lugar(Lugar("Estrada Real", "Região 3 · nível 75 a 135", TipoLugar.SAIDA, 0, 26, resumo = "Nível 75 a 135"))
        lugar(Lugar("Montes de Ferro", "Região 5 · nível 200 ou mais", TipoLugar.SAIDA, 77, 19, resumo = "Nível 200 ou mais"))
    }

    private fun Construtor.natureza() {
        val salgueiro = listOf(Natureza.ARVORE_SALGUEIRO)
        val doBrejo = listOf(Natureza.ARVORE_DO_BREJO, Natureza.ARVORE_MORTA, Natureza.ARVORE_DO_BREJO)
        // O lugar de cada luta fica aberto.
        reservar(5, 31, 10, 6)
        reservar(7, 42, 10, 6)
        reservar(23, 1, 23, 5)
        reservar(30, 40, 11, 6)
        reservar(60, 7, 12, 6)
        reservar(51, 37, 11, 6)
        reservar(67, 29, 9, 6)
        reservar(67, 39, 9, 5)
        reservar(52, 17, 26, 6)
        // Em volta da boca do brejo não sobrou salgueiro.
        mata(doBrejo, 71f, 51f, 9f, 2.4f, sobre = setOf(Solo.GRAMA, Solo.LAMA), rala = 0.03f)
        mata(doBrejo, 78f, 40f, 2.6f, 13f, sobre = setOf(Solo.GRAMA, Solo.LAMA), rala = 0.03f)
        borda(salgueiro, fundura = 4)
        mata(salgueiro, 5f, 19.5f, 4.4f, 2.6f)
        mata(salgueiro, 3f, 30f, 2.6f, 3f)
        mata(salgueiro, 19f, 36.5f, 4.6f, 2.4f)
        mata(salgueiro, 26f, 41f, 2.4f, 4f)
        mata(salgueiro, 48f, 37f, 2.6f, 5f)
        mata(salgueiro, 45f, 31.5f, 4f, 1.8f)
        mata(salgueiro, 58f, 26f, 5f, 2.6f)
        mata(salgueiro, 72f, 14.5f, 5f, 2.4f)
        mata(doBrejo, 64f, 28f, 2.6f, 3f)
        mata(doBrejo, 65f, 40f, 1.8f, 2.4f, sobre = setOf(Solo.LAMA, Solo.GRAMA))
        espalhar(10, doBrejo, TipoDeObjeto.ARVORE, 48, 30, 30, 22, lado = 2, sobre = setOf(Solo.GRAMA, Solo.LAMA))
        espalhar(14, listOf(Natureza.MOITA_DO_BREJO), TipoDeObjeto.ARBUSTO, 46, 28, 32, 24, sobre = setOf(Solo.GRAMA, Solo.LAMA))
        espalhar(20, listOf(Natureza.MOITA_DO_BREJO), TipoDeObjeto.ARBUSTO)
        espalhar(12, listOf(Construcoes.JUNCO), TipoDeObjeto.ENFEITE, 0, 38, 26, 14, sobre = setOf(Solo.LAMA, Solo.AGUA))
        espalhar(8, listOf(Objetos.PEDRA), TipoDeObjeto.PEDRA)
        espalhar(8, salgueiro, TipoDeObjeto.ARVORE, lado = 2)
    }
}
