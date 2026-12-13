package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** Ato III, A Queda do Rei: o Castelo do Eclipse, a luta contra Morvhan e a reviravolta. */
internal val CENAS_DO_ATO_III: List<Cena> = listOf(
    cena("ato3.galeria", Parte.ATO_III, "A Galeria dos Reis", "Castelo do Eclipse") {
        CLARA diz "Retratos... de todos os reis demônios. Olhem as mãos deles."
        DARIO diz "A marca. Todos têm a Marca da Aurora."
        BIA diz "O último... 'Elian, de Vila Aurora'. {nome}... esse não é o seu tio-avô?"
        PIARO diz "É ele. E aquela na parede é a minha lança. Quarenta e cinco anos. Ele guardou mesmo."
    },
    cena("ato3.morvhan", Parte.ATO_III, "Morvhan", "Sala do trono do Eclipse") {
        MORVHAN diz "Você veio {cheio|cheia}. Igual eu vim."
        MORVHAN diz "Piaro. Você ficou velho. E pegou a lança de volta. Que bom."
        MORVHAN diz "Não temos tempo. A {~Deusa} está olhando. Ela sempre olha."
        MORVHAN diz "Lute. Lute de verdade. Se eu deixar você ganhar fácil, a {~coroa} percebe."
        MORVHAN diz "Dorme, trigo, dorme... que a Aurora vem te ver..."
        MORVHAN diz "Agora. Rápido. Antes que ela venha."
    },
    cena("ato3.elian", Parte.ATO_III, "Elian", "Sala do trono do Eclipse") {
        ELIAN diz "Você tem os olhos da Cida. Diz pra ela... que o lenço ficou bem em você."
        ELIAN diz "Não deixa ela te coroar. Me procura lá embaixo."
    },
    cena("ato3.colheita", Parte.ATO_III, "A colheita", "Sala do trono do Eclipse") {
        NARRADOR diz "Trombetas. Uma luz que não vinha de lugar nenhum encheu a sala, e a Senhora da Aurora desceu."
        PAIMON diz "{Meu campeão|Minha campeã}. Que colheita bonita."
        PAIMON diz "Doze selos. Um rei caído. A Marca cheia. Agora, a coroa. {Meu novo rei|Minha nova rainha}."
        CLARA diz "Senhora? Por que os meus olhos estão queimando?"
        DARIO diz "O machado... tá pegando fogo na minha mão..."
        FARTURA diz "Que fome... que fome estranha..."
        BIA diz "Os meus dedos tão virando ouro! ...Isso é ruim, né? Parece ruim."
        PAIMON diz "Os Quatro Fiéis. Todo rei precisa de uma corte."
        PAIMON diz "Vocês plantam trigo. Eu planto heróis. E colho reis."
        PAIMON diz "Quarenta ciclos, quarenta reis. E vocês sempre fazem essa mesma cara."
    },
    cena("ato3.piaro", Parte.ATO_III, "Dessa vez eu não fujo", "Sala do trono do Eclipse") {
        NARRADOR diz "O Coração do Dragão rugiu no peito de {nome}, e a coroa parou no ar."
        PIARO diz "Dessa vez eu não fujo!"
        NARRADOR diz "Piaro se jogou entre a luz e {nome}. A lança brilhou uma vez. Depois, não havia mais Piaro."
        NARRADOR diz "A coroa rachou e se quebrou. Por um instante, o rosto da Deusa também rachou. Por trás dele, havia chifres."
        PAIMON diz "Um velho e um dragão. Que inconveniente."
        PAIMON diz "Então caia."
    },
)

/** Ato IV, O Reino dos Mortos: o resgate de Elian e, no mundo dos vivos, a verdade contada ao povo. */
internal val CENAS_DO_ATO_IV: List<Cena> = listOf(
    cena("ato4.margem", Parte.ATO_IV, "A margem", "Rio do Esquecimento") {
        BARNABE diz "Moeda pra travessia? ...Ah. Você tá vivo. Que coisa irregular."
        BARNABE diz "Não bebe dessa água. O último vivo que bebeu tá até hoje procurando o próprio nome."
        BARNABE diz "Semana passada passou uma galinha por aqui. Viva, também. Que semana."
    },
    cena("ato4.cinza", Parte.ATO_IV, "Os Campos de Cinza", "Campos de Cinza") {
        JUCA diz "{nome}! Eu avisei que os espantalhos andavam! Ninguém acreditou! Pelo menos aqui não tem espantalho."
        AURELIO diz "{nome}. Me desculpa. Eu queria tanto ser o escolhido que nunca perguntei pra quê."
        AURELIO diz "Não foi a escuridão que me queimou. Foi a luz."
        KAREL diz "O escudo de Valcoroa, às suas ordens. Pela última vez. A ponte é por aqui."
        BARTOLO diz "Toma. Pão de alma. Não enche a barriga, mas enche o resto."
        MAMEDE diz "A Lúcia não tá aqui. A Deusa ficou com ela lá em cima. Tudo tem preço, lembra?"
    },
    cena("ato4.piaro", Parte.ATO_IV, "Piaro", "A ponte") {
        PIARO diz "Demorou. Já tava achando que você ia ficar lá em cima, de rei."
        HEROI diz "Mestre! O senhor..."
        PIARO diz "Morri. É. Doeu menos do que fugir. Vem, que ele tá lá no fundo."
    },
    cena("ato4.correntes", Parte.ATO_IV, "A Galeria das Correntes", "Galeria das Correntes") {
        NARRADOR diz "Correntes de luz, centenas delas, subindo até onde a vista não alcança. Em cada uma, um herói da Aurora."
        GRILHAO diz "Ninguém sai. Ninguém sobe. As correntes alimentam a Senhora. É a ordem."
        PIARO diz "Ordem? Passei quarenta e cinco anos obedecendo ao medo. Chega."
    },
    cena("ato4.sombra", Parte.ATO_IV, "O Rei que Você Seria", "O fundo da Galeria") {
        SOMBRA diz "Olha pra mim. Eu sou você com a coroa. Eu sou o que ia acontecer."
        SOMBRA diz "Por que lutar? A coroa é quente. A coroa é segura. Ninguém manda num rei."
        HEROI diz "Manda, sim. Ela manda."
    },
    cena("ato4.reencontro", Parte.ATO_IV, "Elian e Piaro", "O fundo da Galeria") {
        ELIAN diz "Piaro. Você fugiu."
        PIARO diz "Fugi."
        ELIAN diz "Ainda bem. Alguém tinha que treinar o próximo."
        ELIAN diz "Esse lenço... a Cida guardou? Ela tinha doze anos quando eu parti. Chorou no portão."
        HEROI diz "Ela chora até hoje. Na frente do seu retrato."
        ELIAN diz "Então vamos dar um motivo melhor pra ela chorar. Eu vou com você."
    },
    cena("ato4.escada", Parte.ATO_IV, "A Escada das Almas", "A Escada das Almas") {
        KAREL diz "Vão. A gente segura o Carcereiro."
        BARTOLO diz "E não vão com fome, viu?"
        MAMEDE diz "E não paguem nada pra ela. Nem um centavo."
        PIARO diz "Vai, {nome}. Dessa vez quem fica sou eu."
        PIARO diz "E diz pra Cida que eu ainda devo aquela dança."
    },
    cena("ato4.praca", Parte.ATO_IV, "Enquanto isso: a praça", "Praça de Valcoroa", nota = "Entre os capítulos do Ato IV.") {
        CLARA diz "Povo de Valcoroa! A Senhora não é luz! Ela planta heróis e colhe reis! Eu sei, porque eu rezava pra ela!"
        AMBROSIO diz "Prendam a herege!"
        DARIO diz "Pode tentar. A ponte é estreita, e eu tô de mau humor."
    },
    cena("ato4.livro", Parte.ATO_IV, "Enquanto isso: o livro", "Valcoroa", nota = "Entre os capítulos do Ato IV.") {
        BIA diz "O Livro dos Ciclos. Quarenta heróis, quarenta reis. Tudo anotado, com data e assinatura."
        ANSELMO diz "Que caligrafia horrível. E que verdade horrível. Vou copiar tudo. Com notas de rodapé."
        FARTURA diz "E eu conto em cada taverna. Prato de sopa, e a verdade de sobremesa."
        ORMUNDO diz "Abram os portões! Que os refugiados entrem! ...Eu também tô com medo. Mas pelo menos é um medo meu."
        AMBROSIO diz "Senhora? Senhora, eles não rezam mais! Responda! Eu te servi a vida inteira!"
        NARRADOR diz "Ninguém respondeu."
    },
)
