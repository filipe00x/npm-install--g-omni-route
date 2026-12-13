package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** O final, no Altar dos Céus, e o epílogo, na Festa da Colheita do ano seguinte. */
internal val CENAS_DO_FINAL: List<Cena> = listOf(
    cena("final.altar", Parte.FINAL, "O Altar dos Céus", "Altar dos Céus") {
        NARRADOR diz "No alto da Escada, {nome} tocou o berrante de Rolando. Desta vez, antes de tudo estar perdido."
        NARRADOR diz "Responderam quatro rugidos. Os companheiros vinham no dragão, e os outros três dragões vinham junto."
        PAIMON diz "Vieram pela escada dos mortos. Que mau gosto."
        JULIUS diz "Olá, Senhora. Lembra de mim? Você me deu uma coroa. Eu vim devolver."
        IGNAVAR diz "O pacto era com uma deusa. Não estou vendo deusa nenhuma aqui."
        PAIMON diz "Vocês querem ver o que eu sou? Então vejam."
    },
    cena("final.lucia", Parte.FINAL, "A Rainha do Abismo", "Altar dos Céus") {
        NARRADOR diz "A coroa de raios virou chifres. O manto estrelado abriu um buraco no céu."
        RURI diz "Julius... me perdoa. Eu escolhi a Senhora. Escolhi errado."
        JULIUS diz "Eu te perdoei faz tempo, Ruri. Agora segura ela pra gente."
        RURI diz "Com prazer."
    },
    cena("final.oferta", Parte.FINAL, "A última oferta", "Altar dos Céus") {
        PAIMON diz "Senta ao meu lado, {nome}. Nunca mais medo. Nunca mais fome. Nunca mais colheita ruim."
        escolha("Não", "NÃO")
        PAIMON diz "Quarenta ciclos... e ninguém nunca me disse não."
    },
    cena("final.trono", Parte.FINAL, "O trono vazio", "Altar dos Céus") {
        JULIUS diz "Acabou. O trono é seu, {nome}. O que vai fazer com ele?"
        HEROI diz "A primeira coisa? Apagar essa marca. De mim e do mundo."
        NARRADOR diz "Os selos se quebraram de uma vez. Os demônios feitos de medo sumiram como fumaça ao amanhecer."
        JULIUS diz "Esperei quarenta e cinco anos pra ouvir isso. Agora eu posso dormir."
    },
    cena("epilogo.festa", Parte.EPILOGO, "Um ano depois", "Praça de Vila Aurora") {
        AKARI diz "Bem-vindo à Festa da Colheita, {forasteiro|forasteira}! Este ano não tem Dia da Aurora. Só a festa."
        YUTO diz "Olha, {moço|moça}! Espada de verdade! Quem fez foi o Tetsu! ...O Brom ajudou."
        TETSU diz "O B-Brom não ajudou! Ele só deu umas dicas. Muitas dicas. Todas boas."
        BERTA diz "Quem tá com fome não paga! Quem não tá também não, que hoje é festa!"
        MOLL diz "Como tesoureira do reino, eu declaro: a festa tá no orçamento. Mais ou menos."
        KAZAN diz "Como capitão da guarda, eu declaro: ninguém toca na sopa antes do brinde ao herói."
        LOURENCO diz "E como cronista, eu declaro: a Crônica dos Selos está pronta. Ela termina numa colheita."
        AYAME diz "O templo agora é escola. As crianças aprendem a ler, e ninguém aprende a ter medo."
        VO_UME diz "Toca a música! Eu vou dançar. Sozinha? Não, minha filha. Não tô sozinha, não."
        VO_UME diz "Obrigada pela ajuda no trigo, {moço|moça}. Volta ano que vem, tá? ...Eu sei que volta."
        NARRADOR diz "No trigal, ao amanhecer, os vagalumes eram verdes. Comuns. Só vagalumes."
    },
)
