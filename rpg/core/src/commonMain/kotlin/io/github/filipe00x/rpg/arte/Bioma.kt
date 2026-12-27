package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor

/** O jeito do chão de fundo de um [Bioma]: o que enche o mapa onde não há caminho, água nem pedra. */
enum class Textura {
    /** Tufos de capim, como no Vale do Trigo. */
    GRAMA,

    /** Capim com folhas secas e musgo: o chão da mata fechada. */
    MATA,

    /** Areia com ondinhas de vento. */
    AREIA,

    /** Neve fofa, com sombras azuladas e brilhos. */
    NEVE,

    /** Cinza de vulcão, com rachaduras e alguma brasa. */
    CINZA,

    /** Nuvem: o chão do Altar dos Céus. */
    NUVEM,
}

/** De que é feita a parede dos lugares fechados. */
enum class Parede {
    /** Rocha bruta, como na Toca das Brasas. */
    ROCHA,

    /** Blocos de pedra em fileiras, com a beira de cima lavrada: os castelos, as tumbas e as torres. */
    BLOCOS,

    /** Tábuas em pé: o navio e as casas. */
    TABUAS,

    /** Enxaimel: o reboco claro ([Bioma.areia]) entre as vigas de madeira, como na Guilda de Valcoroa. */
    ENXAIMEL,
}

/**
 * As cores e as texturas do chão de uma região. O [Terreno] desenha os mesmos tipos de solo em todo lugar; o
 * bioma diz a cor de cada um: a grama do Bosque é azulada, o "trigo" dos Lagos é junco e a neve da Tundra
 * ocupa o lugar da grama. Cada rampa vai do mais escuro ao mais claro.
 */
class Bioma(
    val textura: Textura = Textura.GRAMA,
    /** O chão de fundo, em 5 tons. */
    val grama: List<Int> = listOf(Paleta.GRAMA0, Paleta.GRAMA1, Paleta.GRAMA2, Paleta.GRAMA3, Paleta.GRAMA4),
    /** O caminho, a terra arada e as margens, em 4 tons. */
    val terra: List<Int> = listOf(Paleta.TERRA0, Paleta.TERRA1, Paleta.TERRA2, Paleta.TERRA3),
    /** O mato alto, em 4 tons: o trigo do Vale, a samambaia do Bosque, o junco dos Lagos. */
    val mato: List<Int> = listOf(Paleta.TRIGO0, Paleta.TRIGO1, Paleta.TRIGO2, Paleta.TRIGO3),
    /** Se o mato alto tem espigas (o trigo) ou folhas em leque (o resto). */
    val espigas: Boolean = false,
    /** A água, em 5 tons. */
    val agua: List<Int> = listOf(Paleta.AGUA0, Paleta.AGUA1, Paleta.AGUA2, Paleta.AGUA3, Paleta.AGUA4),
    /** A pedra da calçada, do cascalho, da rocha e das paredes, em 4 tons. */
    val pedra: List<Int> = listOf(Paleta.PEDRA0, Paleta.PEDRA1, Paleta.PEDRA2, Paleta.PEDRA3),
    /** As cores das pétalas. */
    val petalas: List<Int> = listOf(Paleta.FLOR_VERMELHA, Paleta.FLOR_BRANCA, Paleta.FLOR_AMARELA),
    /** A areia das praias e das dunas, em 4 tons. */
    val areia: List<Int> = AREIA_CLARA,
    /** O tapete, em 3 tons, e o fio dele. */
    val tapete: List<Int> = TAPETE_VERMELHO,
    /** O que se vê lá embaixo, num abismo: do fundo à beira, em 3 tons. */
    val abismo: List<Int> = ABISMO_ESCURO,
    val parede: Parede = Parede.ROCHA,
    /** Quantos tiles de altura tem a face da parede (a dos castelos é mais alta). */
    val alturaDaParede: Int = 1,
    /** Como é a mata que cerca o mapa, do lado de fora. */
    val beira: Beira = Beira(),
) {
    // As cores da rocha e do cascalho saem da mistura da pedra com a terra do lugar.
    internal val rejunte = Cor.misturar(pedra[0], terra[0], 0.4f)
    internal val pedraMorna = Cor.misturar(pedra[2], terra[3], 0.35f)
    internal val carvao = Cor.misturar(terra[0], Paleta.PRETO, 0.55f)
    internal val carvaoClaro = Cor.misturar(terra[0], pedra[0], 0.5f)
    internal val cinza = Cor.misturar(pedra[1], pedra[2], 0.5f)
    internal val cascalhoClaro = Cor.misturar(pedra[2], terra[2], 0.45f)
    internal val cascalhoEscuro = Cor.misturar(pedra[1], terra[1], 0.45f)
    internal val rochaMeio = Cor.misturar(pedra[1], terra[0], 0.45f)
    internal val rochaClara = Cor.misturar(pedra[2], terra[1], 0.4f)
    internal val rochaEscura = Cor.misturar(pedra[0], terra[0], 0.5f)
    internal val rochaSombra = Cor.misturar(pedra[0], Paleta.PRETO, 0.5f)

    /** O alto das paredes, quase preto: também a rocha maciça fora de um lugar fechado. */
    val topoDaParede = Cor.misturar(pedra[0], Paleta.PRETO, 0.72f)
    internal val veioDaParede = Cor.misturar(pedra[0], Paleta.PRETO, 0.45f)

    companion object {
        private fun cores(vararg c: Int) = c.map { Cor.rgb(it) }

        private val AREIA_CLARA = cores(0xB08C58, 0xD4B47C, 0xECD29C, 0xFAE8C4)
        private val TAPETE_VERMELHO = cores(0x4C1220, 0x86202E, 0xB03A3C, 0xE0B040)
        private val ABISMO_ESCURO = cores(0x06050A, 0x100D18, 0x282234)
        private val LAVA = cores(0x4A100C, 0xB42C10, 0xF06A18, 0xFFC848)

        /** A lava, em 4 tons: a mesma em todo lugar. */
        internal val TONS_DA_LAVA: List<Int> get() = LAVA

        /** Vale do Trigo: grama viva, terra clara e o trigo dourado. */
        val VALE = Bioma(espigas = true)

        /** Bosque dos Sussurros: mata funda, verde-azulada, com cogumelos que brilham. */
        val BOSQUE = Bioma(
            textura = Textura.MATA,
            grama = cores(0x143630, 0x205645, 0x317855, 0x509C66, 0x8ACA88),
            terra = cores(0x3E3026, 0x604A38, 0x856C50, 0xA8906E),
            mato = cores(0x16442F, 0x276C48, 0x42985F, 0x86D088),
            agua = cores(0x123044, 0x1D4E63, 0x2F7886, 0x5FB0B4, 0xC4F0E4),
            pedra = cores(0x2E3A3C, 0x4E5F60, 0x758886, 0xA6B8B0),
            petalas = cores(0x8CE8F0, 0xF4E07A, 0xD8A8F0),
            beira = Beira(Arvoredo.PINHEIRO, cores(0x0E2420, 0x16382E, 0x205040)),
        )

        /** Estrada Real: campos dourados de começo de outono e pedra clara. */
        val ESTRADA = Bioma(
            grama = cores(0x3C4E20, 0x5C7C30, 0x88A842, 0xB0C860, 0xDCE890),
            terra = cores(0x705038, 0xA88058, 0xD2AE80, 0xECD4A6),
            espigas = true,
            pedra = cores(0x45424A, 0x77727A, 0xA6A0A2, 0xD4CEC6),
            petalas = cores(0xE84830, 0xF8F4F0, 0x9468CC),
            beira = Beira(Arvoredo.OUTONO, cores(0x2C3618, 0x445424, 0x5C6E2C)),
        )

        /** Lagos de Névoa: brejo cinza-esverdeado, lama e junco. */
        val LAGOS = Bioma(
            grama = cores(0x22382F, 0x365546, 0x53775E, 0x7A9C7C, 0xACC4A4),
            terra = cores(0x35302C, 0x544B40, 0x776C5B, 0x9C907A),
            mato = cores(0x4A4A28, 0x75703A, 0xA0964E, 0xCCC07C),
            agua = cores(0x1E3438, 0x2F5054, 0x467274, 0x76A09C, 0xC8E0D8),
            pedra = cores(0x303A40, 0x525F66, 0x7A898E, 0xAAB8BA),
            petalas = cores(0xC8B8E8, 0xF0F0E8, 0x88B8E0),
            beira = Beira(Arvoredo.SALGUEIRO, cores(0x1A2A24, 0x263C32, 0x344E40)),
        )

        /** Montes de Ferro: capim ralo de montanha, cascalho e neve no alto. */
        val MONTES = Bioma(
            grama = cores(0x36402C, 0x525F3E, 0x748254, 0x98A470, 0xC4CC98),
            terra = cores(0x5A4A3E, 0x82705E, 0xA8967E, 0xCCBCA0),
            mato = cores(0x5C4A24, 0x866E38, 0xB09450, 0xD8C480),
            agua = cores(0x1C3A5C, 0x2C5C88, 0x4888B4, 0x88C0DC, 0xE0F4FC),
            pedra = cores(0x36363E, 0x5C5C64, 0x86868C, 0xBABABC),
            petalas = cores(0x7898E0, 0xF4F4F8, 0xE8C050),
            beira = Beira(Arvoredo.ROCHEDO, cores(0x2A2A30, 0x3C3C42, 0x505056)),
        )

        /** Costa das Gaivotas: grama de praia, areia clara e mar verde-água. */
        val COSTA = Bioma(
            grama = cores(0x1E5A3C, 0x328A50, 0x58B460, 0x88D47A, 0xC2F09E),
            terra = cores(0x9A7848, 0xC8A46C, 0xE4C690, 0xF6E0B4),
            mato = cores(0x4C6A2C, 0x7A943C, 0xA8BC54, 0xDCE48C),
            agua = cores(0x0E4A78, 0x1874A8, 0x2CA0C8, 0x70D4E0, 0xE4FCF8),
            pedra = cores(0x444A54, 0x727A84, 0xA2AAB0, 0xD4DADC),
            petalas = cores(0xF06090, 0xF8F8F4, 0xF8A040),
            beira = Beira(Arvoredo.PALMEIRA, cores(0x1A4830, 0x28683C, 0x3A8848)),
        )

        /** Deserto de Âmbar: dunas, arenito e o verde do oásis. */
        val DESERTO = Bioma(
            textura = Textura.AREIA,
            grama = cores(0x9A6A38, 0xC89654, 0xE2B872, 0xF0CE90, 0xFCE6B8),
            terra = cores(0x86582F, 0xAC7848, 0xC49664, 0xD8B484),
            mato = cores(0x4E6426, 0x7A9238, 0xA2B84E, 0xD2E080),
            agua = cores(0x0F5A6A, 0x1C8490, 0x34B0B0, 0x7CDCD0, 0xE0FCF0),
            pedra = cores(0x6A4830, 0x9A7048, 0xC49A68, 0xE8CA94),
            petalas = cores(0xF05878, 0xF8F0E0, 0xF8C838),
            areia = cores(0xB8824A, 0xD8A864, 0xEEC886, 0xFCE4B0),
            beira = Beira(Arvoredo.DUNA, cores(0xB4804A, 0xC89858, 0xDCB070)),
        )

        /** Tundra de Cristal: neve, gelo azul e cristais. */
        val TUNDRA = Bioma(
            textura = Textura.NEVE,
            grama = cores(0x7C96BC, 0xB0C6E0, 0xDCE8F4, 0xEEF5FC, 0xFFFFFF),
            terra = cores(0x5C6A86, 0x8496B0, 0xAABACE, 0xC8D6E4),
            mato = cores(0x5C7C94, 0x84A4BC, 0xB0CCDC, 0xE4F4FC),
            agua = cores(0x1C4470, 0x2C68A0, 0x4C94C8, 0x90CCE8, 0xE8FAFF),
            pedra = cores(0x3C4A64, 0x64789A, 0x94A8C4, 0xC8D8E8),
            petalas = cores(0x7CCCF4, 0xFFFFFF, 0xB8A8F0),
            beira = Beira(Arvoredo.PINHEIRO_NEVADO, cores(0x90A8C8, 0xB0C6DE, 0xCADAEC)),
        )

        /** Ruínas de Aeloria: grama prateada, mármore e folhas lilases. */
        val AELORIA = Bioma(
            textura = Textura.MATA,
            grama = cores(0x2C4048, 0x406664, 0x5E8E82, 0x8AB69E, 0xC4E0C0),
            terra = cores(0x645A70, 0x8E849A, 0xB8B0C0, 0xDCD8E2),
            mato = cores(0x544C7C, 0x7C70A6, 0xA89CCA, 0xDCD4F0),
            agua = cores(0x2C2C6C, 0x44489C, 0x6C78CC, 0xA4B4EC, 0xECF0FF),
            pedra = cores(0x565268, 0x8E8AA2, 0xC2BED0, 0xF0EEF4),
            petalas = cores(0xE8A0DC, 0xF8E8A0, 0xA0D0F8),
            tapete = cores(0x2A2050, 0x463880, 0x6858AC, 0xD8D0F0),
            beira = Beira(Arvoredo.LILAS, cores(0x263240, 0x36504E, 0x48685E)),
        )

        /** Terras de Cinza: chão de cinza, basalto e lava. */
        val CINZA = Bioma(
            textura = Textura.CINZA,
            grama = cores(0x1E1A1E, 0x342D31, 0x4C4347, 0x665B5D, 0x8C7F7D),
            terra = cores(0x3E2E2A, 0x5E4A42, 0x7E685C, 0xA08A7A),
            mato = cores(0x3A2420, 0x5C3A2C, 0x845840, 0xB08460),
            agua = cores(0x14181E, 0x202830, 0x303C46, 0x54646E, 0x8C9CA4),
            pedra = cores(0x1E1A22, 0x37313B, 0x544C58, 0x7A707E),
            petalas = cores(0xE8602C, 0xF8C050, 0xB83020),
            beira = Beira(Arvoredo.QUEIMADA, cores(0x141014, 0x201B1E, 0x2E272A)),
        )

        // ---- Os lugares fechados ----------------------------------------------------------------------

        /** O Ninho da Tecelã: raízes e pedra roxa, com teias. */
        val NINHO = Bioma(
            grama = cores(0x1A1424, 0x2C2238, 0x44364E, 0x625070, 0x8C789A),
            terra = cores(0x2C2230, 0x443648, 0x605064, 0x847088),
            pedra = cores(0x2A2236, 0x46385A, 0x6A5880, 0x9886AC),
        )

        /** Lagos: a cabana alagada da Bruxa do Brejo. */
        val BREJO = Bioma(
            grama = LAGOS.grama, terra = LAGOS.terra, mato = LAGOS.mato, agua = cores(0x1C3020, 0x2E4C2C, 0x48703C, 0x7CA05C, 0xCCE0A0),
            pedra = LAGOS.pedra, petalas = LAGOS.petalas, beira = LAGOS.beira,
        )

        /** As casas de Brumal por dentro: tábuas de palafita e um tapete azul, de lã. */
        val PALAFITA = Bioma(
            terra = cores(0x3A2C24, 0x5E4836, 0x86694E, 0xAE9070), agua = LAGOS.agua, pedra = LAGOS.pedra,
            tapete = cores(0x1C3450, 0x2C5478, 0x4480A4, 0xE8C860),
            parede = Parede.TABUAS, alturaDaParede = 3,
        )

        /** O salão da Guilda dos Aventureiros: tábuas, vigas e um tapete verde gasto de bota. */
        val SALAO = Bioma(
            terra = cores(0x3E2C20, 0x64482F, 0x8C6844, 0xB49068),
            pedra = cores(0x3A2C28, 0x5C4A40, 0x857060, 0xB49C84),
            areia = cores(0x8E7450, 0xB89C70, 0xD6BE92, 0xEAD8B4),
            tapete = cores(0x14301E, 0x28502E, 0x3E7242, 0xD8B048),
            parede = Parede.ENXAIMEL, alturaDaParede = 3,
        )

        /** O Grande Templo da Aurora: mármore, ouro e o tapete vermelho. */
        val TEMPLO = Bioma(
            terra = cores(0x7A6A70, 0xA49498, 0xCCBEBC, 0xEAE0D8),
            pedra = cores(0x706A80, 0xA49CA8, 0xCEC6C6, 0xF6F2E8),
            tapete = cores(0x5C1420, 0x98242E, 0xBC3C3C, 0xF0C850),
            parede = Parede.BLOCOS, alturaDaParede = 3,
        )

        /** O castelo do Rei Hidemaro: pedra clara e o tapete azul do reino. */
        val PALACIO = Bioma(
            terra = cores(0x4A5060, 0x6C7484, 0x949CAA, 0xC0C6CE),
            pedra = cores(0x464C60, 0x6E768C, 0x9CA4B4, 0xD2D6DC),
            tapete = cores(0x162650, 0x263E78, 0x385A9E, 0xE8BC48),
            parede = Parede.BLOCOS, alturaDaParede = 3,
        )

        /** O Forte do Pedágio, do Barão de Ferrugem: pedra cinza manchada de ferrugem. */
        val FERRUGEM = Bioma(
            terra = cores(0x4A2C1C, 0x7C4A2C, 0xA86C3E, 0xD09A64),
            pedra = cores(0x33333A, 0x5A5A62, 0x868488, 0xB8B4B4),
            tapete = cores(0x3E1C14, 0x703020, 0x98482C, 0xC89048),
            parede = Parede.BLOCOS, alturaDaParede = 3,
        )

        /** A Mina Funda, embaixo dos Montes de Ferro. */
        val MINA = Bioma(
            terra = cores(0x44342A, 0x6A5442, 0x92785E, 0xB89C7E),
            pedra = cores(0x302C2E, 0x544E4E, 0x7E7672, 0xAEA69E),
        )

        /** O navio encalhado do Capitão Lodo: tábuas molhadas, e a água entrando. */
        val NAVIO = Bioma(
            terra = cores(0x3A2A20, 0x5C4632, 0x826648, 0xAC8C66),
            agua = cores(0x123844, 0x1C5660, 0x2E7C80, 0x62ACA4, 0xC8ECE0),
            pedra = cores(0x2C2A2C, 0x4C4644, 0x746A62, 0xA0948A),
            tapete = cores(0x1C2C40, 0x2C4A66, 0x44708C, 0xD8B860),
            parede = Parede.TABUAS,
        )

        /** A Tumba do Escaravelho: arenito, ouro e areia nos cantos. */
        val TUMBA = Bioma(
            grama = DESERTO.grama, terra = DESERTO.terra, areia = DESERTO.areia,
            pedra = cores(0x54381F, 0x865F38, 0xB48A56, 0xE0BE84),
            tapete = cores(0x1C3C5C, 0x2C6088, 0x4488B0, 0xF0C848),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** O gelo por dentro: a Caverna do Uivo e o Palácio de Gelo. */
        val GELO = Bioma(
            textura = Textura.NEVE,
            grama = TUNDRA.grama, terra = cores(0x3C5478, 0x5C7CA4, 0x88A8CC, 0xB8D4EC), agua = TUNDRA.agua,
            pedra = cores(0x2C4468, 0x4C709C, 0x80A8D0, 0xC4E4F8),
            petalas = TUNDRA.petalas,
        )

        /** A Biblioteca de Aeloria: mármore, estantes e tapete roxo. */
        val BIBLIOTECA = Bioma(
            grama = AELORIA.grama, terra = AELORIA.terra, mato = AELORIA.mato, agua = cores(0x100E1C, 0x1C1830, 0x2C2648, 0x4C4470, 0x8C84B0),
            pedra = cores(0x4C465C, 0x7C768E, 0xAEA8BC, 0xE0DCE8),
            tapete = AELORIA.tapete, parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** O vulcão por dentro: basalto e lava. */
        val VULCAO = Bioma(
            textura = Textura.CINZA,
            grama = CINZA.grama, terra = CINZA.terra, agua = CINZA.agua,
            pedra = cores(0x241A1E, 0x40302F, 0x644C46, 0x907468),
            petalas = CINZA.petalas,
        )

        /** Fortaleza Escarlate, o castelo da Ira: pedra vermelha e estandartes. */
        val ESCARLATE = Bioma(
            terra = cores(0x3C1A18, 0x642C26, 0x8C4638, 0xB46C54),
            pedra = cores(0x341820, 0x5C2A30, 0x884448, 0xBC7470),
            tapete = cores(0x2A0C10, 0x54141A, 0x842024, 0xD89040),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** Castelo Afundado, o da Gula: pedra verde, água e algas. */
        val AFUNDADO = Bioma(
            terra = cores(0x1E3430, 0x34544C, 0x52786A, 0x80A490),
            agua = cores(0x0C2C3C, 0x144858, 0x1F6C78, 0x4CA09C, 0xB0E8D8),
            pedra = cores(0x1C3438, 0x34585A, 0x5A8480, 0x92B8AC),
            tapete = cores(0x24301C, 0x445428, 0x6C7C3C, 0xC8B060),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** Cidadela de Ouro, a da Ganância. */
        val OURO = Bioma(
            terra = cores(0x6A4414, 0x9C6C20, 0xCC9C38, 0xF0CC6C),
            pedra = cores(0x5C3C18, 0x946A24, 0xCCA03C, 0xF8DC80),
            tapete = cores(0x3A1450, 0x602480, 0x8C44AC, 0xF8D860),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** Torre de Obsidiana, a da Soberba: vidro preto e violeta. */
        val OBSIDIANA = Bioma(
            terra = cores(0x181424, 0x2A2240, 0x443862, 0x6A5C8C),
            pedra = cores(0x120E1C, 0x282038, 0x44385C, 0x786894),
            tapete = cores(0x1C1038, 0x34205C, 0x583888, 0xC8B0F0),
            abismo = cores(0x08060E, 0x140E22, 0x2C2044),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** Castelo do Eclipse, o do Rei Demônio. */
        val ECLIPSE = Bioma(
            terra = cores(0x201820, 0x382A36, 0x584454, 0x80687C),
            pedra = cores(0x1C1622, 0x352B3E, 0x574A62, 0x8A7A94),
            tapete = cores(0x380C18, 0x641424, 0x902434, 0xE0A040),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )

        /** Reino dos Mortos: grama azul-cinza, lanternas e o rio do esquecimento. */
        val MORTOS = Bioma(
            grama = cores(0x1A2030, 0x2A3448, 0x3E4C64, 0x5C6C86, 0x8C9CB4),
            terra = cores(0x2C2C3C, 0x464658, 0x646478, 0x8A8A9E),
            mato = cores(0x4A1828, 0x7C2438, 0xB43C4C, 0xF07878),
            agua = cores(0x0C1420, 0x182A40, 0x284868, 0x5C88A8, 0xC0E4F4),
            pedra = cores(0x20222E, 0x3C4050, 0x626878, 0x989EB0),
            petalas = cores(0xF05060, 0xE8E8F8, 0x90B8F8),
            tapete = cores(0x1C2030, 0x303850, 0x4C5878, 0xB8C4E0),
            beira = Beira(Arvoredo.SECA, cores(0x10141E, 0x1A2130, 0x262F42)),
        )

        /** Altar dos Céus: nuvem, mármore e o vazio azul lá embaixo. */
        val ALTAR = Bioma(
            textura = Textura.NUVEM,
            grama = cores(0x9CB4DC, 0xC4D6F0, 0xE8F0FC, 0xF8FBFF, 0xFFFFFF),
            terra = cores(0x8C7C94, 0xB8A8B8, 0xDCD0D8, 0xF4ECF0),
            pedra = cores(0x78709C, 0xA8A2C8, 0xD8D4EC, 0xFFFFFF),
            tapete = cores(0x4C2C6C, 0x7448A0, 0x9C70C8, 0xF8DC80),
            abismo = cores(0x2C4C8C, 0x4470B8, 0x7CA8E0),
            parede = Parede.BLOCOS, alturaDaParede = 2,
        )
    }
}

/** O que cerca um mapa do lado de fora: o tipo de árvore (ou de duna, ou de rochedo) e o chão embaixo. */
class Beira(
    val arvoredo: Arvoredo = Arvoredo.REDONDA,
    /** O chão da mata, em 3 tons. */
    val chao: List<Int> = listOf(Cor.rgb(0x16301E), Paleta.FOLHA1, Paleta.FOLHA2),
)

/** As matas que cercam os mapas; o desenho de cada uma está em [Natureza]. */
enum class Arvoredo {
    REDONDA,
    PINHEIRO,
    OUTONO,
    SALGUEIRO,
    ROCHEDO,
    PALMEIRA,
    DUNA,
    PINHEIRO_NEVADO,
    LILAS,
    QUEIMADA,
    SECA,
}
