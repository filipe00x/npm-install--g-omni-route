package io.github.filipe00x.rpg.arte

import io.github.filipe00x.rpg.gfx.Cor

/**
 * Cores do jogo, no espírito das telas da era GBA: cada material tem uma
 * "rampa" do mais escuro (0) ao mais claro.
 */
object Paleta {
    val PRETO = Cor.rgb(0x000000)
    val CONTORNO = Cor.rgb(0x241C2C)
    val BRANCO = Cor.rgb(0xF8F8F8)

    // Grama
    val GRAMA0 = Cor.rgb(0x1E4826)
    val GRAMA1 = Cor.rgb(0x2F7034)
    val GRAMA2 = Cor.rgb(0x4C9E44)
    val GRAMA3 = Cor.rgb(0x72C058)
    val GRAMA4 = Cor.rgb(0xA8E07C)

    // Terra do caminho
    val TERRA0 = Cor.rgb(0x6A4C30)
    val TERRA1 = Cor.rgb(0xA27C52)
    val TERRA2 = Cor.rgb(0xCDA674)
    val TERRA3 = Cor.rgb(0xE6C894)

    // Trigo
    val TRIGO0 = Cor.rgb(0x7A5418)
    val TRIGO1 = Cor.rgb(0xB8862C)
    val TRIGO2 = Cor.rgb(0xDDB244)
    val TRIGO3 = Cor.rgb(0xF6DC7C)

    // Água
    val AGUA0 = Cor.rgb(0x1C3E78)
    val AGUA1 = Cor.rgb(0x2C62B0)
    val AGUA2 = Cor.rgb(0x4488D8)
    val AGUA3 = Cor.rgb(0x7CBCF4)
    val AGUA4 = Cor.rgb(0xD4F0FC)

    // Copa das árvores
    val FOLHA0 = Cor.rgb(0x14321C)
    val FOLHA1 = Cor.rgb(0x22562C)
    val FOLHA2 = Cor.rgb(0x347C3A)
    val FOLHA3 = Cor.rgb(0x52A44A)
    val FOLHA4 = Cor.rgb(0x86CC6A)

    // Madeira
    val MADEIRA0 = Cor.rgb(0x3C2416)
    val MADEIRA1 = Cor.rgb(0x664026)
    val MADEIRA2 = Cor.rgb(0x925E36)
    val MADEIRA3 = Cor.rgb(0xBC844C)

    // Telhado vermelho
    val TELHA0 = Cor.rgb(0x561818)
    val TELHA1 = Cor.rgb(0x8E2A26)
    val TELHA2 = Cor.rgb(0xBE4232)
    val TELHA3 = Cor.rgb(0xE06A4C)

    // Telhado azul
    val ARDOSIA0 = Cor.rgb(0x1E2A4E)
    val ARDOSIA1 = Cor.rgb(0x2E4478)
    val ARDOSIA2 = Cor.rgb(0x4464A4)
    val ARDOSIA3 = Cor.rgb(0x6C8CCC)

    // Parede de reboco
    val PAREDE0 = Cor.rgb(0x76665A)
    val PAREDE1 = Cor.rgb(0xB49E86)
    val PAREDE2 = Cor.rgb(0xDCCCAE)
    val PAREDE3 = Cor.rgb(0xF4ECD6)

    // Pedra
    val PEDRA0 = Cor.rgb(0x363846)
    val PEDRA1 = Cor.rgb(0x5E6474)
    val PEDRA2 = Cor.rgb(0x8890A0)
    val PEDRA3 = Cor.rgb(0xB8C0CC)

    // Pele
    val PELE0 = Cor.rgb(0x7E4630)
    val PELE1 = Cor.rgb(0xC0784E)
    val PELE2 = Cor.rgb(0xEEAE84)
    val PELE3 = Cor.rgb(0xF8D4B4)

    // Cabelo castanho (o herói)
    val CABELO0 = Cor.rgb(0x2E1A10)
    val CABELO1 = Cor.rgb(0x5A3418)
    val CABELO2 = Cor.rgb(0x885224)
    val CABELO3 = Cor.rgb(0xB07636)

    // Túnica azul (o herói)
    val TUNICA0 = Cor.rgb(0x1C2450)
    val TUNICA1 = Cor.rgb(0x2E468E)
    val TUNICA2 = Cor.rgb(0x466CC4)
    val TUNICA3 = Cor.rgb(0x78A0E6)

    // Ouro (a bênção da Deusa)
    val OURO0 = Cor.rgb(0x7E5410)
    val OURO1 = Cor.rgb(0xC08E1C)
    val OURO2 = Cor.rgb(0xF0C434)
    val OURO3 = Cor.rgb(0xFFEC9C)

    // Tecido branco (a Deusa)
    val VESTE0 = Cor.rgb(0x7C84A8)
    val VESTE1 = Cor.rgb(0xAEB8D4)
    val VESTE2 = Cor.rgb(0xDCE2F2)
    val VESTE3 = Cor.rgb(0xFFFFFF)

    // Demônio (pele rubra)
    val DEMONIO0 = Cor.rgb(0x3E0E1E)
    val DEMONIO1 = Cor.rgb(0x7C1E36)
    val DEMONIO2 = Cor.rgb(0xBA3650)
    val DEMONIO3 = Cor.rgb(0xE66A78)

    // Asas e sombras roxas
    val ROXO0 = Cor.rgb(0x2C1638)
    val ROXO1 = Cor.rgb(0x4C2A5E)
    val ROXO2 = Cor.rgb(0x74468E)
    val ROXO3 = Cor.rgb(0xA274BE)

    // Chifres e garras
    val OSSO1 = Cor.rgb(0xB0A07C)
    val OSSO2 = Cor.rgb(0xE8DCBC)

    val OLHO_DEMONIO = Cor.rgb(0xFFE848)

    // Céu
    val CEU0 = Cor.rgb(0x4C8EE0)
    val CEU1 = Cor.rgb(0x74B0F0)
    val CEU2 = Cor.rgb(0xA8D6F8)
    val NUVEM = Cor.rgb(0xF4FAFF)
    val NUVEM_SOMBRA = Cor.rgb(0xC4DCF0)

    // Flores
    val FLOR_VERMELHA = Cor.rgb(0xE84848)
    val FLOR_AMARELA = Cor.rgb(0xF8D838)
    val FLOR_BRANCA = Cor.rgb(0xF8F4F0)

    // Interface (fundo escuro: na tela AMOLED, pixel preto fica apagado)
    val JANELA_FUNDO = Cor.rgb(0x0E1628)
    val JANELA_FUNDO_CLARO = Cor.rgb(0x1A2848)
    val JANELA_BORDA = Cor.rgb(0xE6DABC)
    val JANELA_BORDA_INTERNA = Cor.rgb(0x34467A)
    val TEXTO = Cor.rgb(0xF6F0E0)
    val TEXTO_APAGADO = Cor.rgb(0x98A2BE)
    val DESTAQUE = Cor.rgb(0xF8CC40)
    val VIDA = Cor.rgb(0x58D068)
    val VIDA_ESCURA = Cor.rgb(0x2E8A44)
    val VIDA_INIMIGO = Cor.rgb(0xF07048)
    val VIDA_INIMIGO_ESCURA = Cor.rgb(0xA83A2C)
    val MAGIA = Cor.rgb(0x58A8F8)
    val MAGIA_ESCURA = Cor.rgb(0x2C64B4)

    /** A energia da ult: violeta, para não confundir com a vida, a magia e o dourado da esquiva. */
    val ENERGIA = Cor.rgb(0xC070F8)
    val ENERGIA_CLARA = Cor.rgb(0xEAC2FF)
    val ENERGIA_ESCURA = Cor.rgb(0x5C2C86)
    val BARRA_VAZIA = Cor.rgb(0x1C2236)
}
