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
 * Quem um chefe era antes de virar demônio, para o letreiro que racha e troca: as mesmas três linhas do
 * letreiro (o posto, o nome e o título).
 */
class Identidade(val posto: String, val nome: String, val titulo: String)

/**
 * Os chefes que têm a apresentação antes da luta: os 8 Altos Demônios e os 4 Arquidemônios (os doze
 * selos) e o Rei Demônio. Estão na ordem dos castelos, cada Arquidemônio depois dos seus dois Altos
 * Demônios. O Leonel vem logo depois do Rhazor: no fim do Ato I, ele mata o Rhazor, vira o novo
 * Carniceiro e é com ele que o herói luta pelo selo (veja [selo]).
 *
 * O letreiro da apresentação tem três linhas: o [nomeDoPosto] em cima, o [nome] grande e o [titulo]
 * embaixo. O título é o apelido dos Altos Demônios e, nos Arquidemônios e no Rei, o castelo onde a luta
 * acontece. [fala] é a provocação antes da luta, com as mesmas marcas das falas da história (veja
 * [Texto]): `{nome}` e `{parado|parada}`. Quem tem [antes] entra com o letreiro de quem era, que racha e
 * troca pelo de demônio.
 */
enum class Chefe(
    val nome: String,
    val titulo: String,
    val posto: Posto,
    val pecado: Pecado?,
    val feminino: Boolean,
    val fala: String,
    val antes: Identidade? = null,
) {
    RHAZOR(
        "Rhazor", "o Carniceiro", Posto.ALTO_DEMONIO, Pecado.IRA, feminino = false,
        "Carne nova no gancho! Fica {parado|parada}, que eu corto reto.",
    ),
    LEONEL(
        "Leonel", "o Novo Carniceiro", Posto.ALTO_DEMONIO, Pecado.IRA, feminino = false,
        "Corre, {nome}... Eu não consigo parar o braço.",
        antes = Identidade("Cavaleiro da Aurora", "Sir Leonel", "o Prometido"),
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

    /**
     * O selo que cai quando o chefe morre. O do Leonel é o do Rhazor: quem mata um Alto Demônio sem a
     * Marca inteira vira o próximo no lugar dele, com o selo junto.
     */
    val selo: Chefe get() = if (this == LEONEL) RHAZOR else this

    /** A linha de cima do letreiro: "Alto Demônio da Ira", "Arquidemônia da Soberba" ou "Rei Demônio". */
    val nomeDoPosto: String
        get() = when (posto) {
            Posto.ALTO_DEMONIO -> (if (feminino) "Alta Demônia" else "Alto Demônio") + " da " + pecado?.nome
            Posto.ARQUIDEMONIO -> (if (feminino) "Arquidemônia" else "Arquidemônio") + " da " + pecado?.nome
            Posto.REI_DEMONIO -> "Rei Demônio"
        }
}
