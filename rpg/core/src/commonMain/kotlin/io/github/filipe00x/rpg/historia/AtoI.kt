package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** Ato I, A Marca da Aurora: as regiões 1 a 5, o ataque a Valcoroa e a queda de Leonel. */
internal val CENAS_DO_ATO_I: List<Cena> = listOf(
    cena("ato1.sussurros", Parte.ATO_I, "Os sussurros", "Bosque dos Sussurros") {
        AKARI diz "Ouviu? As árvores estão falando. Dizem que o bosque guarda a voz de quem passa por ele."
        SUSSURRO diz "...nenhum de nós volta sozinho. Jura? Jura..."
        SUSSURRO diz "...Koji, para de comer o pão da viagem..."
        CARVALHA diz "Mais... um... com... a... marca."
        CARVALHA diz "O outro... dormiu... na minha sombra. Chorava... dormindo."
        HEROI diz "Que outro?"
        CARVALHA diz "Um rapaz... com esse... lenço. Faz... quarenta e cinco... invernos. Ontem."
    },
    cena("ato1.tecela", Parte.ATO_I, "Os vagalumes", "Ninho da Tecelã de Sombras") {
        AKARI diz "As crianças estão bem! Foram os vagalumes, {nome}. A Deusa mandou os vagalumes pra te guiar até elas."
        HEROI diz "As crianças disseram que foram os vagalumes que levaram elas até a aranha."
        AKARI diz "...A Senhora escreve certo por linhas tortas."
    },
    cena("ato1.guilda", Parte.ATO_I, "O Escolhido", "Guilda de Valcoroa") {
        RAIKA diz "Bem-vindo à Guilda. Aqui ninguém é escolhido de ninguém. Aqui a gente escolhe o pagamento."
        KAZAN diz "Então esse é o Escolhido? A Deusa mandou {um lavrador|uma lavradora}. Que generosa."
        KAZAN diz "Enterrei a minha família nos Campos Escarlates. Nenhuma deusa desceu lá. Vamos ver o que você sabe fazer."
        KAZAN diz "Tá. Você bate bem, pra quem segura enxada. Eu vou junto. Pelo pagamento, não pela Deusa."
        RAIKA diz "E ninguém me chama de Raika-chan. O último que chamou tá limpando estábulo até hoje."
    },
    cena("ato1.leonel", Parte.ATO_I, "O Cavaleiro da Aurora", "Praça de Valcoroa") {
        LEONEL diz "Então é você. {O lavrador|A lavradora} da Marca. O Hierofante disse que a Senhora tem senso de humor."
        LEONEL diz "A Igreja me criou pra ser o escolhido. Treinei a vida inteira. Você colheu trigo. Fique fora do meu caminho."
        AKARI diz "Ele é sempre assim?"
        KAZAN diz "Não. Às vezes ele é pior."
    },
    cena("ato1.bolsa", Parte.ATO_I, "A bolsa", "Mercado de Valcoroa") {
        MOLL diz "Opa! Desculpa, esbarrei! ...E obrigada pela bolsa!"
        HEROI diz "Ei! Volta aqui!"
        MOLL diz "Pelos telhados, {camponês|camponesa}! Se me pegar, eu devolvo. Com juros!"
        MOLL diz "Quase, hein? Gostei de você. Até a próxima!"
    },
    cena("ato1.rei", Parte.ATO_I, "O Rei Demônio", "Praça de Valcoroa, em chamas") {
        HIDEMARO diz "O Rei Demônio! Guardas! Guardas! ...Alguém me ajuda a sair debaixo do trono?"
        DIABOLUS diz "Valcoroa. Sempre cheia de estátuas de heróis. Nenhuma de rei."
        LEONEL diz "Pela Senhora da Aurora! Morra, monstro!"
        DIABOLUS diz "Imortal, cavaleiro. Enquanto houver selos, eu não caio. Nem por você, nem por ninguém."
        DIABOLUS diz "Mostre a mão, {nome}. ...Essa marca. Então ela já escolheu."
        DIABOLUS diz "Ainda não. Volte quando estiver {cheio|cheia}."
        HEROI diz "Você queimou a minha vila!"
        DIABOLUS diz "Não fui eu que queimei a sua vila."
        DIABOLUS diz "E diga ao Piaro que eu ainda guardo a lança dele."
    },
    cena("ato1.selos", Parte.ATO_I, "Doze selos e uma coroa", "Biblioteca do Grande Templo") {
        LOURENCO diz "Visitas! Cuidado com essa pilha, ela tem trezentos anos e um péssimo humor."
        LOURENCO diz "O rei não morre enquanto houver um Arquidemônio vivo. E nenhum Arquidemônio morre com os seus dois Altos Demônios vivos."
        LOURENCO diz "Doze selos e uma coroa. A profecia diz: 'Quebra os doze selos, e a coroa cairá diante do mais digno.'"
        LOURENCO diz "Curioso, aliás. Li a crônica de cada herói da Aurora. Nenhum tem túmulo. Todos 'subiram aos céus'."
        LOURENCO diz "Isso vai numa nota de rodapé. Eu adoro uma nota de rodapé."
        ENSO diz "Herói não precisa de rodapé, frei. Precisa de fé."
        ENSO diz "Vá com a bênção da Igreja, {nome}. A doutrina pede os Quatro Fiéis ao seu lado. Conto dois. Faltam dois."
    },
    cena("ato1.panela", Parte.ATO_I, "A Panela Feliz", "Brumal") {
        BERTA diz "Chega mais, meu filho! Tem sopa pra todo mundo, e quem disser que tá sem fome come em dobro."
        BERTA diz "Esse é o herói? Tá magro demais pra salvar o mundo. Senta. Come."
        BERTA diz "Eu já passei fome, sabe? Ninguém dava pão pra menina meio-ogra. Um cozinheiro grandão me deu o dele."
        BERTA diz "Nunca esqueci. Desde então, ninguém passa fome perto da minha panela."
        BERTA diz "Vão pro brejo? Então eu vou junto. Herói de barriga vazia não acerta nem porta."
        AKARI diz "Três dos Quatro Fiéis! O Hierofante vai ficar tão feliz."
        KAZAN diz "Toda vez que a Igreja fica feliz, eu conto os meus dedos."
    },
    cena("ato1.tapecaria", Parte.ATO_I, "A Tapeçaria das Eras", "Casa da Tsumugi, em Brumal") {
        TSUMUGI diz "Chega perto, que os meus olhos já não alcançam. Minha família tece esta tapeçaria há séculos."
        TSUMUGI diz "Um painel pra cada herói da Aurora. E, depois de cada herói, um Rei Demônio. Assim é o mundo."
        HEROI diz "Os reis têm as mesmas cores dos heróis."
        TSUMUGI diz "Têm? Deve ser falta de linha. Lã vermelha é cara."
    },
    cena("ato1.grum", Parte.ATO_I, "Sete heróis", "Forja Funda") {
        GRUM diz "Outra marca da Aurora! É a oitava que eu vejo. Senta, bebe. Não, você não. Você é novo demais."
        GRUM diz "Sete heróis passaram por aqui. Nenhum voltou pra pagar a cerveja."
        GRUM diz "Os reis demônios também nunca pagaram. Engraçado, né? ...Engraçado."
        BROM diz "De Vila Aurora? Amigo do Tetsu? Aquele que faz ferradura? Hah! Isto aqui é forja de verdade."
    },
    cena("ato1.voltheron", Parte.ATO_I, "O Dragão da Tempestade", "Pico da Tempestade") {
        VOLTHERON diz "PEQUENO! Subiu a minha montanha no meio da MINHA tempestade. Ou é coragem, ou é burrice."
        VOLTHERON diz "A sua deusa cheira a enxofre, pequeno. Sempre cheirou."
        AKARI diz "Blasfêmia! A Senhora é luz!"
        VOLTHERON diz "O raio também é luz, menina. E queima."
        VOLTHERON diz "Dragão não luta guerra de homem. Mas dou o meu coração a quem me aguentar. Sozinho. E eu não mato quem testo."
    },
    cena(
        "prova.voltheron", Parte.ATO_I, "A prova de Voltheron", "Pico da Tempestade",
        nota = "Só se o herói escolher Voltheron, agora ou no Ato II. O dragão para quando a vida dele chega a um terço.",
    ) {
        VOLTHERON diz "BASTA! Você caiu, levantou e não fugiu. E eu segurei o sopro: se não segurasse, não sobrava montanha."
        VOLTHERON diz "Toma o meu coração. Ele bate mais alto que qualquer coroa."
    },
    cena("ato1.carniceiro", Parte.ATO_I, "A Ala do Carniceiro", "Fortaleza Escarlate", nota = "Antes da luta com Leonel.") {
        KAZAN diz "Os Campos Escarlates. Os mortos levantam toda noite pra lutar de novo. Meu pai tá em algum lugar aí."
        NARRADOR diz "Do meio dos Campos, soou um berrante: o dos Cavaleiros da Aurora, que só se toca quando tudo está perdido."
        NARRADOR diz "Na Ala do Carniceiro, Rhazor estava caído, com uma espada no peito. Ao lado dele, de joelhos, Sir Leonel."
        LEONEL diz "Vocês ouviram... Eu toquei tarde demais. Fiquem longe! O Carniceiro caiu pela minha espada!"
        LEONEL diz "Olhem o pescoço dele. Um berrante da Aurora, igual ao meu. Ele também foi cavaleiro, {nome}."
        LEONEL diz "A luz... está entrando em mim... por que dói? Senhora? SENHORA?"
        NARRADOR diz "A armadura de Leonel rachou. A pele ficou cinza, e o braço da espada inchou como o de Rhazor."
        AKARI diz "Leonel, solta esse cutelo! Por favor!"
    },
    cena("ato1.tarde", Parte.ATO_I, "Tarde demais", "Fortaleza Escarlate", nota = "Depois da luta com Leonel.") {
        NARRADOR diz "O cutelo caiu. A máscara de osso rachou ao meio, e por baixo dela o olho de Leonel era azul de novo."
        LEONEL diz "Eu fiz tudo o que a Igreja mandou. Rezei, jejuei, matei o demônio... e a luz me deu isto."
        LEONEL diz "Eu sempre quis que alguém viesse quando eu tocasse. Vocês vieram. Tarde, como eu."
        escolha("Não foi tarde", "Descansa")
        LEONEL diz "A luz... queima... por dentro..."
        NARRADOR diz "O corpo virou cinza, e o primeiro selo se partiu. Do berrante, não sobrou nada. Nem cinza."
        NARRADOR diz "Na mão de {nome}, a Marca ficou um pouco mais laranja."
        AKARI diz "A Madre diz que a luz só queima quem tem trevas no coração."
        KAZAN diz "Ou a fé dele tinha dente."
        BERTA diz "Menino orgulhoso. Era só ter pedido ajuda. Ninguém precisa enfrentar demônio sozinho."
        NARRADOR diz "Em Valcoroa, a Igreja anunciou que faltou fé a Sir Leonel. Os sinos não tocaram por ele."
    },
)
