package io.github.filipe00x.rpg.historia

/**
 * Quem fala nas cenas. [nome] vai na etiqueta da caixa de texto (o do herói é o nome escolhido na
 * criação); [quem] explica o personagem no docs/DIALOGOS.md. A história completa de cada um está no
 * docs/HISTORIA.md.
 */
enum class Personagem(val nome: String, val quem: String) {
    HEROI("{nome}", "O herói ou a heroína, com o nome escolhido na criação"),
    NARRADOR("Crônica", "A voz da Crônica dos Selos, escrita por Frei Anselmo"),

    // Vila Aurora
    VO_CIDA("Vó Cida", "A avó do herói, irmã caçula de Elian"),
    TITO("Tito", "O irmão caçula do herói, de 9 anos"),
    PIARO("Piaro", "O mestre, que lutou ao lado de Elian 45 anos atrás"),
    CELESTINA("Madre Celestina", "A sacerdotisa do Templo da Aurora"),
    TOBIAS("Tobias", "O ferreiro de Vila Aurora"),
    JUCA("Seu Juca", "Lavrador que jura que os espantalhos andam de noite"),

    // Os Quatro Fiéis
    CLARA("Clara", "Aprendiz do Templo da Aurora e amiga de infância do herói"),
    DARIO("Dario", "Mercenário da Guilda de Valcoroa, nascido nos Campos Escarlates"),
    FARTURA("Dona Fartura", "A cozinheira da carroça-taverna Panela Feliz"),
    BIA("Bia", "Bia Mão-Leve, ladra do Beco das Gaivotas"),

    // Valcoroa
    AURELIO("Aurélio", "Cavaleiro da Aurora, campeão da Igreja, com a Luz Menor"),
    ANSELMO("Frei Anselmo", "Historiador do Grande Templo e autor da Crônica dos Selos"),
    AMBROSIO("Hierofante", "Ambrósio, o sumo sacerdote, que guarda o Livro dos Ciclos"),
    GILDA("Gilda", "A chefe da Guilda dos Aventureiros"),
    ORMUNDO("Rei Ormundo", "O rei de Valcoroa"),
    ALDO("Mestre Aldo", "O armeiro do rei"),

    // O povo das outras cidades
    CARVALHA("Vovó Carvalha", "O carvalho que fala, no Bosque dos Sussurros"),
    SUSSURRO("Sussurro", "Uma voz de 45 anos atrás, guardada nas árvores do bosque"),
    ILSA("Ilsa", "A curtidora da Aldeia do Musgo"),
    MARTA("Marta", "A tecelã de Brumal, que tece a Tapeçaria das Eras"),
    TAINHA("Seu Tainha", "Pescador de Brumal, contador de histórias"),
    BROM("Brom", "O ferreiro anão de Forja Funda"),
    GRUM("Vovô Grum", "Anão de 300 anos, que já viu sete heróis"),
    VERA("Capitã Vera", "A mercadora do porto de Porto Gaivota"),
    TIAO("Tião do Farol", "O faroleiro de Porto Gaivota"),
    ZAHIR("Zahir", "Mercador de caravana do Oásis Dourado, que compra histórias"),
    OLGA("Olga", "A peleira de Vila Geada"),
    ELARIN("Elarin", "O armeiro élfico do Refúgio de Aeloria"),
    FERRUS("Ferrus", "O último ferreiro, no Forte da Cinza"),
    BRIGIDA("Brígida", "A comandante do Forte da Cinza"),

    // Os dragões
    VOLTHERON("Voltheron", "O Alto Dragão da Tempestade"),
    NERISSA("Nerissa", "A Alta Dragoa das Marés"),
    HJALMIRA("Hjalmira", "A Alta Dragoa do Gelo"),
    IGNAVAR("Ignavar", "O Alto Dragão do Fogo"),

    // Os vilões
    PAIMON("Paimon", "A Senhora da Aurora, a Deusa"),
    MORVHAN("Morvhan", "O Rei Demônio"),
    FAGULHO("Fagulho", "O Diabrete-Mor, chefe do ataque a Vila Aurora"),
    KARZOG("Karzog", "O Arquidemônio da Ira"),
    VORAG("Vorag", "O Arquidemônio da Gula"),
    MAMRAK("Mamrak", "O Arquidemônio da Ganância"),
    LUCENDRA("Lucendra", "A Arquidemônia da Soberba"),
    GRILHAO("Grilhão", "O Carcereiro do Reino dos Mortos"),
    SOMBRA("Sombra", "O Rei que Você Seria: a sombra do herói com a coroa"),

    // O Reino dos Mortos
    BARNABE("Barnabé", "O barqueiro do Reino dos Mortos"),
    ELIAN("Elian", "O herói anterior, que foi o Rei Demônio"),
    KAREL("Karel", "O homem que foi Karzog, capitão da guarda de Valcoroa"),
    BARTOLO("Bartolo", "O homem que foi Vorag, cozinheiro do grupo de Elian"),
    MAMEDE("Mamede", "O homem que foi Mamrak, fundador da Casa do Beco"),
    LUCIA("Lúcia", "A mulher que foi Lucendra, sacerdotisa do grupo de Elian"),
}
