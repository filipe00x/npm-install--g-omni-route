package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** Ato I, A Marca da Aurora: as regiões 1 a 5, o ataque a Valcoroa e a queda de Aurélio. */
internal val CENAS_DO_ATO_I: List<Cena> = listOf(
    cena("ato1.sussurros", Parte.ATO_I, "Os sussurros", "Bosque dos Sussurros") {
        CLARA diz "Ouviu? As árvores estão falando. Dizem que o bosque guarda a voz de quem passa por ele."
        SUSSURRO diz "...nenhum de nós volta sozinho. Jura? Jura..."
        SUSSURRO diz "...Bartolo, para de comer o pão da viagem..."
        CARVALHA diz "Mais... um... com... a... marca."
        CARVALHA diz "O outro... dormiu... na minha sombra. Chorava... dormindo."
        HEROI diz "Que outro?"
        CARVALHA diz "Um rapaz... com esse... lenço. Faz... quarenta e cinco... invernos. Ontem."
    },
    cena("ato1.tecela", Parte.ATO_I, "Os vagalumes", "Ninho da Tecelã de Sombras") {
        CLARA diz "As crianças estão bem! Foram os vagalumes, {nome}. A Deusa mandou os vagalumes pra te guiar até elas."
        HEROI diz "As crianças disseram que foram os vagalumes que levaram elas até a aranha."
        CLARA diz "...A Senhora escreve certo por linhas tortas."
    },
    cena("ato1.guilda", Parte.ATO_I, "O Escolhido", "Guilda de Valcoroa") {
        GILDA diz "Bem-vindo à Guilda. Aqui ninguém é escolhido de ninguém. Aqui a gente escolhe o pagamento."
        DARIO diz "Então esse é o Escolhido? A Deusa mandou {um lavrador|uma lavradora}. Que generosa."
        DARIO diz "Enterrei a minha família nos Campos Escarlates. Nenhuma deusa desceu lá. Vamos ver o que você sabe fazer."
        DARIO diz "Tá. Você bate bem, pra quem segura enxada. Eu vou junto. Pelo pagamento, não pela Deusa."
        GILDA diz "E ninguém me chama de Gilda da Guilda. O último que chamou tá limpando estábulo até hoje."
    },
    cena("ato1.aurelio", Parte.ATO_I, "O Cavaleiro da Aurora", "Praça de Valcoroa") {
        AURELIO diz "Então é você. {O lavrador|A lavradora} da Marca. O Hierofante disse que a Senhora tem senso de humor."
        AURELIO diz "Treinei a vida inteira pra isto. Você colheu trigo. Fique fora do meu caminho."
        CLARA diz "Ele é sempre assim?"
        DARIO diz "Não. Às vezes ele é pior."
    },
    cena("ato1.bolsa", Parte.ATO_I, "A bolsa", "Mercado de Valcoroa") {
        BIA diz "Opa! Desculpa, esbarrei! ...E obrigada pela bolsa!"
        HEROI diz "Ei! Volta aqui!"
        BIA diz "Pelos telhados, {camponês|camponesa}! Se me pegar, eu devolvo. Com juros!"
        BIA diz "Quase, hein? Gostei de você. Até a próxima!"
    },
    cena("ato1.rei", Parte.ATO_I, "O Rei Demônio", "Praça de Valcoroa, em chamas") {
        ORMUNDO diz "O Rei Demônio! Guardas! Guardas! ...Alguém me ajuda a sair debaixo do trono?"
        MORVHAN diz "Valcoroa. Sempre cheia de estátuas de heróis. Nenhuma de rei."
        AURELIO diz "Pela Senhora da Aurora! Morra, monstro!"
        MORVHAN diz "Imortal, cavaleiro. Enquanto houver selos, eu não caio. Nem por você, nem por ninguém."
        MORVHAN diz "Mostre a mão, {nome}. ...Essa marca. Então ela já escolheu."
        MORVHAN diz "Ainda não. Volte quando estiver {cheio|cheia}."
        HEROI diz "Você queimou a minha vila!"
        MORVHAN diz "Não fui eu que queimei a sua vila."
        MORVHAN diz "E diga ao Piaro que eu ainda guardo a lança dele."
    },
    cena("ato1.selos", Parte.ATO_I, "Doze selos e uma coroa", "Biblioteca do Grande Templo") {
        ANSELMO diz "Visitas! Cuidado com essa pilha, ela tem trezentos anos e um péssimo humor."
        ANSELMO diz "O rei não morre enquanto houver um Arquidemônio vivo. E nenhum Arquidemônio morre com os seus dois Altos Demônios vivos."
        ANSELMO diz "Doze selos e uma coroa. A profecia diz: 'Quebra os doze selos, e a coroa cairá diante do mais digno.'"
        ANSELMO diz "Curioso, aliás. Li a crônica de cada herói da Aurora. Nenhum tem túmulo. Todos 'subiram aos céus'."
        ANSELMO diz "Isso vai numa nota de rodapé. Eu adoro uma nota de rodapé."
        AMBROSIO diz "Herói não precisa de rodapé, frei. Precisa de fé."
        AMBROSIO diz "Vá com a bênção da Igreja, {nome}. A doutrina pede os Quatro Fiéis ao seu lado. Conto dois. Faltam dois."
    },
    cena("ato1.panela", Parte.ATO_I, "A Panela Feliz", "Brumal") {
        FARTURA diz "Chega mais, meu filho! Tem sopa pra todo mundo, e quem disser que tá sem fome come em dobro."
        FARTURA diz "Esse é o herói? Tá magro demais pra salvar o mundo. Senta. Come."
        FARTURA diz "Eu já passei fome, sabe? No tempo do outro herói. Um cozinheiro grandão me deu o último pão dele."
        FARTURA diz "Nunca esqueci. Desde então, ninguém passa fome perto da minha panela."
        FARTURA diz "Vão pro brejo? Então eu vou junto. Herói de barriga vazia não acerta nem porta."
        CLARA diz "Três dos Quatro Fiéis! O Hierofante vai ficar tão feliz."
        DARIO diz "Toda vez que a Igreja fica feliz, eu conto os meus dedos."
    },
    cena("ato1.tapecaria", Parte.ATO_I, "A Tapeçaria das Eras", "Casa da Marta, em Brumal") {
        MARTA diz "Chega perto, que os meus olhos já não alcançam. Minha família tece esta tapeçaria há séculos."
        MARTA diz "Um painel pra cada herói da Aurora. E, depois de cada herói, um Rei Demônio. Assim é o mundo."
        HEROI diz "Os reis têm as mesmas cores dos heróis."
        MARTA diz "Têm? Deve ser falta de linha. Lã vermelha é cara."
    },
    cena("ato1.grum", Parte.ATO_I, "Sete heróis", "Forja Funda") {
        GRUM diz "Outra marca da Aurora! É a oitava que eu vejo. Senta, bebe. Não, você não. Você é novo demais."
        GRUM diz "Sete heróis passaram por aqui. Nenhum voltou pra pagar a cerveja."
        GRUM diz "Os reis demônios também nunca pagaram. Engraçado, né? ...Engraçado."
        BROM diz "De Vila Aurora? Amigo do Tobias? Aquele que faz ferradura? Hah! Isto aqui é forja de verdade."
    },
    cena("ato1.voltheron", Parte.ATO_I, "O Dragão da Tempestade", "Pico da Tempestade") {
        VOLTHERON diz "PEQUENO! Subiu a minha montanha no meio da MINHA tempestade. Ou é coragem, ou é burrice."
        VOLTHERON diz "A sua deusa cheira a enxofre, pequeno. Sempre cheirou."
        CLARA diz "Blasfêmia! A Senhora é luz!"
        VOLTHERON diz "O raio também é luz, menina. E queima."
        VOLTHERON diz "Dragão não luta guerra de homem. Mas posso dar o meu coração a um de vocês. Prove que merece."
    },
    cena("ato1.carniceiro", Parte.ATO_I, "A Ala do Carniceiro", "Fortaleza Escarlate") {
        DARIO diz "Os Campos Escarlates. Os mortos levantam toda noite pra lutar de novo. Meu pai tá em algum lugar aí."
        AURELIO diz "Fiquem longe! Este dever é meu! O Carniceiro caiu pela minha espada!"
        AURELIO diz "A luz... está entrando em mim... por que dói? Senhora? SENHORA?"
        NARRADOR diz "A armadura de Aurélio rachou. Por dentro, o cavaleiro já era outra coisa: o novo Carniceiro."
        AURELIO diz "A luz... queima... por dentro..."
        CLARA diz "A Madre diz que a luz só queima quem tem trevas no coração."
        DARIO diz "Ou a fé dele tinha dente."
    },
)
