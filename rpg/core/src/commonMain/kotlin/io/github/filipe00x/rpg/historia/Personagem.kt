package io.github.filipe00x.rpg.historia

/**
 * Quem fala nas cenas. [nome] vai na etiqueta da caixa de texto (o do herói é o nome escolhido na
 * criação); [quem] explica o personagem no docs/DIALOGOS.md. A história completa de cada um está no
 * docs/HISTORIA.md.
 */
enum class Personagem(val nome: String, val quem: String) {
    HEROI("{nome}", "O herói ou a heroína, com o nome escolhido na criação"),
    NARRADOR("Crônica", "A voz da Crônica dos Selos, escrita por Frei Lourenço"),

    // Vila Aurora
    VO_UME("Vó Ume", "A avó do herói, irmã caçula de Julius"),
    YUTO("Yuto", "O irmão caçula do herói, de 9 anos"),
    PIARO("Piaro", "O mestre, que lutou ao lado de Julius 45 anos atrás"),
    AYAME("Madre Ayame", "A sacerdotisa do Templo da Aurora"),
    TETSU("Tetsu", "O ferreiro de Vila Aurora"),
    INABA("Seu Inaba", "Lavrador que jura que os espantalhos andam de noite"),

    // Os Quatro Fiéis
    AKARI("Akari", "Aprendiz do Templo da Aurora e amiga de infância do herói"),
    KAZAN("Kazan", "Mercenário da Guilda de Valcoroa, nascido nos Campos Escarlates"),
    BERTA("Dona Berta", "A cozinheira meio-ogra da carroça-taverna Panela Feliz"),
    MOLL("Moll", "Moll Mão-Leve, batedora de carteiras do Beco das Gaivotas"),

    // Valcoroa
    LEONEL("Sir Leonel", "Cavaleiro da Aurora, o Prometido da Igreja, com a Luz Menor e o berrante"),
    LOURENCO("Frei Lourenço", "Copista do Grande Templo, que lê as palavras antigas, e autor da Crônica dos Selos"),
    ENSO("Hierofante", "Enso, o sumo sacerdote, que guarda o Livro dos Ciclos"),
    RAIKA("Raika", "A chefe da Guilda dos Aventureiros"),
    HIDEMARO("Rei Hidemaro", "O rei de Valcoroa"),
    BIZEN("Mestre Bizen", "O armeiro do rei"),
    DAIGO("Cabo Daigo", "O guarda do portão de Valcoroa"),
    NORI("Tia Nori", "Quem cuida das onze crianças da Casa do Beco"),
    KIKU("Kiku", "Vende frutas no mercado de Valcoroa e sabe da vida de todo mundo"),
    JUN("Jun", "Estreante da Guilda dos Aventureiros, que quase vai junto em toda missão"),
    TITA("Tita", "A menor da Casa do Beco, que treina para ser ladra"),

    // O povo das outras cidades
    CARVALHA("Vovó Carvalha", "O carvalho que fala, no Bosque dos Sussurros"),
    SUSSURRO("Sussurro", "Uma voz de 45 anos atrás, guardada nas árvores do bosque"),
    HISA("Hisa", "A curtidora da Aldeia do Musgo"),
    KODA("Seu Koda", "Lenhador da Aldeia do Musgo, que perdeu o machado do pai"),
    SHIHO("Dona Shiho", "A curandeira da Aldeia do Musgo, que entende de cogumelos"),
    MIO("Mio", "Criança da Aldeia do Musgo, que viu os vagalumes dourados entrarem pela janela"),
    RIKU("Riku", "A criança que os vagalumes dourados levaram para o ninho da Tecelã"),
    TSUMUGI("Tsumugi", "A tecelã de Brumal, que tece a Tapeçaria das Eras"),
    SABA("Seu Saba", "Pescador de Brumal, contador de histórias"),
    NAGI("Nagi", "A barqueira de Brumal, que não gosta de dever travessia"),
    GORO("Goro", "O chefe dos retirantes da Vila Taboa, que conta o seu povo toda noite"),
    SUMI("Sumi", "Criança da Vila Taboa, que parou de falar e desenha a carvão"),
    BROM("Brom", "O ferreiro anão de Forja Funda"),
    GRUM("Vovô Grum", "Anão de 300 anos, que já viu sete heróis"),
    ISANA("Capitã Isana", "A mercadora do porto de Porto Gaivota"),
    TERUO("Teruo do Farol", "O faroleiro de Porto Gaivota"),
    ZAHIR("Zahir", "Mercador de caravana do Oásis Dourado, que compra histórias"),
    SHIMO("Shimo", "A peleira de Vila Geada"),
    ELARIN("Elarin", "O armeiro élfico do Refúgio de Aeloria"),
    ITTETSU("Ittetsu", "O último ferreiro, no Forte da Cinza"),
    TOMOE("Tomoe", "A comandante do Forte da Cinza"),

    // Os dragões
    VOLTHERON("Voltheron", "O Alto Dragão da Tempestade"),
    NERISSA("Nerissa", "A Alta Dragoa das Marés"),
    HJALMIRA("Hjalmira", "A Alta Dragoa do Gelo"),
    IGNAVAR("Ignavar", "O Alto Dragão do Fogo"),

    // Os vilões
    PAIMON("Paimon", "A Senhora da Aurora, a Deusa"),
    DIABOLUS("Diabolus", "O Rei Demônio"),
    FAGULHO("Fagulho", "O Diabrete-Mor, chefe do ataque a Vila Aurora"),
    KARZOG("Karzog", "O Arquidemônio da Ira"),
    VORAG("Vorag", "O Arquidemônio da Gula"),
    MAMRAK("Mamrak", "O Arquidemônio da Ganância"),
    LUCENDRA("Lucendra", "A Arquidemônia da Soberba"),
    GRILHAO("Grilhão", "O Carcereiro do Reino dos Mortos"),
    SOMBRA("Sombra", "O Rei que Você Seria: a sombra do herói com a coroa"),

    // O Reino dos Mortos
    ROKUMON("Rokumon", "O barqueiro do Reino dos Mortos"),
    JULIUS("Julius", "O herói anterior, que foi o Rei Demônio"),
    MAMORU("Mamoru", "O homem que foi Karzog, capitão da guarda de Valcoroa"),
    KOJI("Koji", "O homem que foi Vorag, cozinheiro do grupo de Julius"),
    ZENJI("Zenji", "O homem que foi Mamrak, fundador da Casa do Beco"),
    RURI("Ruri", "A mulher que foi Lucendra, sacerdotisa do grupo de Julius"),
}
