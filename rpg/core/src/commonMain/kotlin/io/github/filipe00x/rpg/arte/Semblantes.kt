package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.historia.Personagem
import io.github.filipe00x.rpg.mundo.MapaRegiao
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * Os traços do rosto de quem não tem um retrato desenhado à mão. A pele, o cabelo e a roupa vêm do [Elenco]; daqui vêm
 * o olhar, a barba, o que a pessoa usa na cabeça e o lugar que aparece atrás dela.
 */
internal object Semblantes {
    /** O verde, o azul e o castanho dos olhos do reino. */
    private const val VERDE = 0x4E9A48
    private const val AZUL = 0x4888D0
    private const val CASTANHO = 0x8A5A2C
    private const val AMBAR = 0xD0942C
    private const val CINZA = 0x8898A8
    private const val VIOLETA = 0x9060C8

    fun de(quem: Personagem): Semblante? = when (quem) {
        // Vila Aurora
        Personagem.AYAME -> Semblante(Fundo.TEMPLO, naCabeca = NaCabeca.TIARA, iris = AZUL)
        Personagem.TETSU -> Semblante(Fundo.FORJA, Olhar.SERIO, Barba.CHEIA, NaCabeca.FAIXA, CASTANHO, pano = 0xB84028)
        Personagem.INABA -> Semblante(Fundo.TRIGAL, Olhar.TRISTE, Barba.BIGODE, NaCabeca.PALHA, CASTANHO, idoso = true)

        // Valcoroa
        Personagem.ENSO -> Semblante(Fundo.TEMPLO, naCabeca = NaCabeca.MITRA, iris = CINZA, idoso = true)
        Personagem.RAIKA -> Semblante(Fundo.SALAO, Olhar.BRAVO, iris = VERDE, tapaOlho = true, cicatriz = true)
        Personagem.HIDEMARO -> Semblante(Fundo.TRONO, Olhar.TRISTE, Barba.CHEIA, NaCabeca.COROA, AZUL, idoso = true)
        Personagem.BIZEN -> Semblante(Fundo.OFICINA, Olhar.SERIO, Barba.BIGODE, iris = CASTANHO, idoso = true)
        Personagem.DAIGO -> Semblante(Fundo.CIDADE, Olhar.SERIO, Barba.CURTA, iris = CASTANHO)
        Personagem.NORI -> Semblante(Fundo.CIDADE, Olhar.ALEGRE, naCabeca = NaCabeca.FAIXA, iris = CASTANHO, pano = 0xD8A840)
        Personagem.KIKU -> Semblante(Fundo.CIDADE, Olhar.ALEGRE, naCabeca = NaCabeca.PALHA, iris = VERDE)
        Personagem.JUN -> Semblante(Fundo.SALAO, Olhar.ALEGRE, iris = AZUL, sardas = true)
        Personagem.TITA -> Semblante(Fundo.CIDADE, Olhar.ALEGRE, iris = AMBAR, sardas = true)

        // Aldeia do Musgo
        Personagem.HISA -> Semblante(Fundo.OFICINA, Olhar.SERIO, iris = VERDE, sardas = true)
        Personagem.KODA -> Semblante(Fundo.MATA, Olhar.TRISTE, Barba.CHEIA, iris = CASTANHO)
        Personagem.SHIHO -> Semblante(Fundo.MATA, Olhar.ALEGRE, iris = VERDE, idoso = true)
        Personagem.MIO -> Semblante(Fundo.MATA, iris = VERDE)
        Personagem.RIKU -> Semblante(Fundo.MATA, Olhar.TRISTE, iris = CASTANHO, sardas = true)

        // Brumal
        Personagem.TSUMUGI -> Semblante(Fundo.BRUMA, iris = 0xC4D0DC, idoso = true)
        Personagem.SABA -> Semblante(Fundo.BRUMA, Olhar.ALEGRE, Barba.CHEIA, NaCabeca.PALHA, AZUL, idoso = true)
        Personagem.NAGI -> Semblante(Fundo.BRUMA, Olhar.SERIO, naCabeca = NaCabeca.FAIXA, iris = AZUL, pano = 0x2C6C8C)
        Personagem.GORO -> Semblante(Fundo.BRUMA, Olhar.TRISTE, Barba.CURTA, NaCabeca.GORRO, CASTANHO, pano = 0x6C5C44)
        Personagem.SUMI -> Semblante(Fundo.BRUMA, Olhar.TRISTE, iris = CINZA, sardas = true)

        // Forja Funda
        Personagem.BROM -> Semblante(Fundo.FORJA, Olhar.BRAVO, Barba.LONGA, iris = AMBAR)
        Personagem.GRUM -> Semblante(Fundo.MINA, Olhar.ALEGRE, Barba.LONGA, iris = AZUL, idoso = true)

        // Porto Gaivota
        Personagem.ISANA -> Semblante(Fundo.PORTO, Olhar.BRAVO, naCabeca = NaCabeca.TRICORNE, iris = AMBAR, pano = 0x2C3A6C)
        Personagem.TERUO -> Semblante(Fundo.PORTO, Olhar.TRISTE, Barba.CHEIA, NaCabeca.GORRO, AZUL, idoso = true, pano = 0x34507C)

        // Oásis Dourado, Vila Geada e Refúgio de Aeloria
        Personagem.ZAHIR -> Semblante(Fundo.DESERTO, Olhar.ALEGRE, Barba.CAVANHAQUE, NaCabeca.TURBANTE, AMBAR, pano = 0xE8DCC0)
        Personagem.SHIMO -> Semblante(Fundo.NEVE, Olhar.SERIO, naCabeca = NaCabeca.GORRO, iris = AZUL, pano = 0x7A5438)
        Personagem.ELARIN -> Semblante(Fundo.RUINAS, Olhar.TRISTE, iris = VIOLETA, orelhasDeElfo = true)

        // Forte da Cinza
        Personagem.ITTETSU -> Semblante(Fundo.CINZAS, Olhar.TRISTE, Barba.CHEIA, NaCabeca.FAIXA, AMBAR, idoso = true, pano = 0x6A3A30)
        Personagem.TOMOE -> Semblante(Fundo.CINZAS, Olhar.BRAVO, iris = CINZA, cicatriz = true)

        // O Reino dos Mortos
        Personagem.ROKUMON -> Semblante(Fundo.ALEM, Olhar.SERIO, Barba.LONGA, NaCabeca.CAPUZ, 0x78E0D0, idoso = true, pano = 0x3C4460)
        Personagem.MAMORU -> Semblante(Fundo.ALEM, Olhar.SERIO, Barba.CURTA)
        Personagem.KOJI -> Semblante(Fundo.ALEM, Olhar.ALEGRE, Barba.CHEIA, NaCabeca.FAIXA)
        Personagem.ZENJI -> Semblante(Fundo.ALEM, barba = Barba.CAVANHAQUE, idoso = true)
        Personagem.RURI -> Semblante(Fundo.ALEM, naCabeca = NaCabeca.TIARA)
        else -> null
    }

    /** O herói no lugar onde está agora. */
    fun doHeroi(fundo: Fundo) = Semblante(fundo, Olhar.SERIO, iris = CASTANHO)

    /** O fundo do retrato do herói no mapa [m]; com fogo em volta, as brasas. */
    fun fundoDe(m: MapaRegiao, emChamas: Boolean = false): Fundo = if (emChamas) Fundo.BRASAS else when (m.terreno.bioma) {
        Bioma.VALE -> if (m.interior) Fundo.BRASAS else Fundo.TRIGAL
        Bioma.BOSQUE, Bioma.NINHO -> Fundo.MATA
        Bioma.ESTRADA -> Fundo.CIDADE
        Bioma.SALAO -> Fundo.SALAO
        Bioma.TEMPLO -> Fundo.TEMPLO
        Bioma.PALACIO -> Fundo.TRONO
        Bioma.FERRUGEM -> Fundo.FORJA
        Bioma.LAGOS, Bioma.BREJO, Bioma.AFUNDADO -> Fundo.BRUMA
        Bioma.MONTES, Bioma.MINA -> Fundo.MINA
        Bioma.COSTA, Bioma.NAVIO -> Fundo.PORTO
        Bioma.DESERTO, Bioma.TUMBA, Bioma.OURO -> Fundo.DESERTO
        Bioma.TUNDRA, Bioma.GELO -> Fundo.NEVE
        Bioma.AELORIA, Bioma.BIBLIOTECA -> Fundo.RUINAS
        Bioma.MORTOS -> Fundo.ALEM
        Bioma.ALTAR -> Fundo.TEMPLO
        // As Terras de Cinza, o vulcão e os castelos.
        else -> Fundo.CINZAS
    }

    /** O fundo do retrato de quem fala na região. */
    fun fundoDe(r: Regiao): Fundo = when (r) {
        Regiao.VALE_DO_TRIGO -> Fundo.TRIGAL
        Regiao.BOSQUE_DOS_SUSSURROS -> Fundo.MATA
        Regiao.ESTRADA_REAL -> Fundo.CIDADE
        Regiao.LAGOS_DE_NEVOA -> Fundo.BRUMA
        Regiao.MONTES_DE_FERRO -> Fundo.MINA
        Regiao.COSTA_DAS_GAIVOTAS -> Fundo.PORTO
        Regiao.DESERTO_DE_AMBAR -> Fundo.DESERTO
        Regiao.TUNDRA_DE_CRISTAL -> Fundo.NEVE
        Regiao.RUINAS_DE_AELORIA -> Fundo.RUINAS
        Regiao.TERRAS_DE_CINZA, Regiao.CASTELO_DO_ECLIPSE -> Fundo.CINZAS
        Regiao.REINO_DOS_MORTOS -> Fundo.ALEM
        Regiao.ALTAR_DOS_CEUS -> Fundo.TEMPLO
    }
}
