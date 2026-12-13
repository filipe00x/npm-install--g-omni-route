package io.github.filipe00x.rpg.historia

/** Os quatro pecados. Cada Arquidemônio nasce de um, e os seus dois Altos Demônios também. */
enum class Pecado(val nome: String) {
    IRA("Ira"),
    GULA("Gula"),
    GANANCIA("Ganância"),
    SOBERBA("Soberba"),
}

/** O lugar de um chefe entre os demônios. */
enum class Posto {
    ALTO_DEMONIO,
    ARQUIDEMONIO,
    REI_DEMONIO,
}

/**
 * Os chefes que têm a apresentação antes da luta: os 8 Altos Demônios e os 4 Arquidemônios (os doze
 * selos do Ato II) e o Rei Demônio. Estão na ordem dos castelos, cada Arquidemônio depois dos seus dois
 * Altos Demônios.
 *
 * O letreiro da apresentação tem três linhas: o [nomeDoPosto] em cima, o [nome] grande e o [titulo]
 * embaixo. O título é o apelido dos Altos Demônios e, nos Arquidemônios e no Rei, o castelo onde a luta
 * acontece. [fala] é a provocação antes da luta, com as mesmas marcas das falas da história (veja
 * [Texto]): `{nome}` e `{parado|parada}`.
 */
enum class Chefe(
    val nome: String,
    val titulo: String,
    val posto: Posto,
    val pecado: Pecado?,
    val feminino: Boolean,
    val fala: String,
) {
    RHAZOR(
        "Rhazor", "o Carniceiro", Posto.ALTO_DEMONIO, Pecado.IRA, feminino = false,
        "Carne nova no gancho! Fica {parado|parada}, que eu corto reto.",
    ),
    SKARNA(
        "Skarna", "a Lâmina Rubra", Posto.ALTO_DEMONIO, Pecado.IRA, feminino = true,
        "Marquei você. Agora eu nunca mais esqueço.",
    ),
    KARZOG(
        "Karzog", "Fortaleza Escarlate", Posto.ARQUIDEMONIO, Pecado.IRA, feminino = false,
        "Grite à vontade, {nome}. Ninguém vem. Ninguém nunca vem.",
    ),
    BULGOR(
        "Bulgor", "o Inchado", Posto.ALTO_DEMONIO, Pecado.GULA, feminino = false,
        "{Pequeno|Pequena}... {cheiroso|cheirosa}... cabe {inteiro|inteira}.",
    ),
    VESSA(
        "Vessa", "a Sanguessuga", Posto.ALTO_DEMONIO, Pecado.GULA, feminino = true,
        "Tanto sangue aí dentro... e você nem usa.",
    ),
    VORAG(
        "Vorag", "Castelo Afundado", Posto.ARQUIDEMONIO, Pecado.GULA, feminino = false,
        "Tanta fome... e você tem cheiro de pão quente.",
    ),
    KOBRIX(
        "Kobrix", "o Cobrador", Posto.ALTO_DEMONIO, Pecado.GANANCIA, feminino = false,
        "Conta aberta no seu nome. Cada golpe, juros.",
    ),
    MIDRA(
        "Midra", "a Moedeira", Posto.ALTO_DEMONIO, Pecado.GANANCIA, feminino = true,
        "Você daria uma moeda linda. Com a sua cara dos dois lados.",
    ),
    MAMRAK(
        "Mamrak", "Cidadela de Ouro", Posto.ARQUIDEMONIO, Pecado.GANANCIA, feminino = false,
        "Todo mundo tem um preço, {nome}. Vamos descobrir o seu.",
    ),
    SERAPHEL(
        "Seraphel", "o Espelho", Posto.ALTO_DEMONIO, Pecado.SOBERBA, feminino = false,
        "Olhe pra mim. Viu? Sou você. Só que {perfeito|perfeita}.",
    ),
    VARION(
        "Varion", "o Cavaleiro sem Rosto", Posto.ALTO_DEMONIO, Pecado.SOBERBA, feminino = false,
        "Eu não tenho rosto. Tenho ordens.",
    ),
    LUCENDRA(
        "Lucendra", "Torre de Obsidiana", Posto.ARQUIDEMONIO, Pecado.SOBERBA, feminino = true,
        "Ajoelhe, {nome}. Daqui de cima, todo mundo ajoelha.",
    ),
    DIABOLUS(
        "Diabolus", "Castelo do Eclipse", Posto.REI_DEMONIO, pecado = null, feminino = false,
        "Lute de verdade, {nome}. Ela está olhando.",
    ),
    ;

    /** A linha de cima do letreiro: "Alto Demônio da Ira", "Arquidemônia da Soberba" ou "Rei Demônio". */
    val nomeDoPosto: String
        get() = when (posto) {
            Posto.ALTO_DEMONIO -> (if (feminino) "Alta Demônia" else "Alto Demônio") + " da " + pecado?.nome
            Posto.ARQUIDEMONIO -> (if (feminino) "Arquidemônia" else "Arquidemônio") + " da " + pecado?.nome
            Posto.REI_DEMONIO -> "Rei Demônio"
        }
}
