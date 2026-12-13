package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** Ato III, A Queda do Rei: o Castelo do Eclipse, a luta contra Diabolus e a reviravolta. */
internal val CENAS_DO_ATO_III: List<Cena> = listOf(
    cena("ato3.galeria", Parte.ATO_III, "A Galeria dos Reis", "Castelo do Eclipse") {
        AKARI diz "Retratos... de todos os reis demônios. Olhem as mãos deles."
        KAZAN diz "A marca. Todos têm a Marca da Aurora."
        MOLL diz "O último... 'Julius, de Vila Aurora'. {nome}... esse não é o seu tio-avô?"
        PIARO diz "É ele. E aquela na parede é a minha lança. Quarenta e cinco anos. Ele guardou mesmo."
    },
    cena("ato3.diabolus", Parte.ATO_III, "Diabolus", "Sala do trono do Eclipse") {
        DIABOLUS diz "Você veio {cheio|cheia}. Igual eu vim."
        DIABOLUS diz "Piaro. Você ficou velho. E pegou a lança de volta. Que bom."
        DIABOLUS diz "Não temos tempo. A {~Deusa} está olhando. Ela sempre olha."
        DIABOLUS diz "Lute. Lute de verdade. Se eu deixar você ganhar fácil, a {~coroa} percebe."
        DIABOLUS diz "Dorme, trigo, dorme... que a Aurora vem te ver..."
        DIABOLUS diz "Agora. Rápido. Antes que ela venha."
    },
    cena("ato3.julius", Parte.ATO_III, "Julius", "Sala do trono do Eclipse") {
        JULIUS diz "Você tem os olhos da Ume. Diz pra ela... que o lenço ficou bem em você."
        JULIUS diz "Não deixa ela te coroar. Me procura lá embaixo."
    },
    cena("ato3.colheita", Parte.ATO_III, "A colheita", "Sala do trono do Eclipse") {
        NARRADOR diz "Trombetas. Uma luz que não vinha de lugar nenhum encheu a sala, e a Senhora da Aurora desceu."
        PAIMON diz "{Meu campeão|Minha campeã}. Que colheita bonita."
        PAIMON diz "Doze selos. Um rei caído. A Marca cheia. Agora, a coroa. {Meu novo rei|Minha nova rainha}."
        AKARI diz "Senhora? Por que os meus olhos estão queimando?"
        KAZAN diz "O machado... tá pegando fogo na minha mão..."
        BERTA diz "Que fome... a fome de ogra que eu segurei a vida inteira... acordou..."
        MOLL diz "Os meus dedos tão virando ouro! ...Isso é ruim, né? Parece ruim."
        PAIMON diz "Os Quatro Fiéis. Todo rei precisa de uma corte."
        PAIMON diz "Vocês plantam trigo. Eu planto heróis. E colho reis."
        PAIMON diz "Quarenta ciclos, quarenta reis. E vocês sempre fazem essa mesma cara."
    },
    cena("ato3.piaro", Parte.ATO_III, "Dessa vez eu não fujo", "Sala do trono do Eclipse") {
        NARRADOR diz "A luz pesou sobre todos. Ninguém se mexia: nem {nome}, nem os Quatro Fiéis. Só quem nunca aceitou nada da Deusa."
        PAIMON diz "Piaro. O que fugiu. Aonde você pensa que vai?"
        PIARO diz "Você só segura quem você abençoou. Eu nunca aceitei nada seu. Nem quando era moço e burro."
        PIARO diz "Bater é fácil, {nome}. O difícil é não apanhar."
        PIARO diz "Hoje eu apanho."
        NARRADOR diz "A cada passo, a luz arrancava um pedaço dele. Piaro não parou."
        NARRADOR diz "O Coração do Dragão rugiu no peito de {nome}, e a coroa parou no ar."
        PIARO diz "Dessa vez eu não fujo!"
        NARRADOR diz "A lança que Julius guardou por quarenta e cinco anos atravessou a coroa."
        NARRADOR diz "A coroa rachou e se quebrou. Por um instante, o rosto da Deusa também rachou. Por trás dele, havia chifres."
        PIARO diz "Quarenta e cinco anos fugindo... disso? Hah."
        PIARO diz "Volta pra casa, {nome}. E diz pra Ume que eu ainda devo aquela..."
        NARRADOR diz "Piaro se desfez em vagalumes. Não dourados: verdes, como os do trigal."
        PAIMON diz "Um velho e um dragão. Que inconveniente."
        PAIMON diz "Então caia."
    },
)

/** Ato IV, O Reino dos Mortos: o resgate de Julius e, no mundo dos vivos, a verdade contada ao povo. */
internal val CENAS_DO_ATO_IV: List<Cena> = listOf(
    cena("ato4.margem", Parte.ATO_IV, "A margem", "Rio do Esquecimento") {
        ROKUMON diz "Moeda pra travessia? ...Ah. Você tá vivo. Que coisa irregular."
        ROKUMON diz "Não bebe dessa água. O último vivo que bebeu tá até hoje procurando o próprio nome."
        ROKUMON diz "Semana passada passou uma galinha por aqui. Viva, também. Que semana."
    },
    cena("ato4.cinza", Parte.ATO_IV, "Os Campos de Cinza", "Campos de Cinza") {
        INABA diz "{nome}! Eu avisei que os espantalhos andavam! Ninguém acreditou! Pelo menos aqui não tem espantalho."
        ROLANDO diz "{nome}. Me desculpa. Eu queria tanto ser o escolhido que nunca perguntei pra quê."
        ROLANDO diz "Não foi a escuridão que me queimou. Foi a luz."
        ROLANDO diz "Toma o meu berrante. Quando precisar, toca. Não espera tudo estar perdido, como eu."
        MAMORU diz "O escudo de Valcoroa, às suas ordens. Pela última vez. A ponte é por aqui."
        KOJI diz "Toma. Pão de alma. Não enche a barriga, mas enche o resto."
        ZENJI diz "A Ruri não tá aqui. A Deusa ficou com ela lá em cima. Tudo tem preço, lembra?"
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
    cena("ato4.reencontro", Parte.ATO_IV, "Julius e Piaro", "O fundo da Galeria") {
        JULIUS diz "Piaro. Você fugiu."
        PIARO diz "Fugi."
        JULIUS diz "Ainda bem. Alguém tinha que treinar o próximo."
        JULIUS diz "Esse lenço... a Ume guardou? Ela tinha doze anos quando eu parti. Chorou no portão."
        HEROI diz "Ela chora até hoje. Na frente do seu retrato."
        JULIUS diz "Então vamos dar um motivo melhor pra ela chorar. Eu vou com você."
    },
    cena("ato4.escada", Parte.ATO_IV, "A Escada das Almas", "A Escada das Almas") {
        MAMORU diz "Vão. A gente segura o Carcereiro."
        KOJI diz "E não vão com fome, viu?"
        ZENJI diz "E não paguem nada pra ela. Nem um centavo."
        PIARO diz "Vai, {nome}. Dessa vez quem fica sou eu."
        PIARO diz "E diz pra Ume que eu ainda devo aquela dança."
    },
    cena("ato4.praca", Parte.ATO_IV, "Enquanto isso: a praça", "Praça de Valcoroa", nota = "Entre os capítulos do Ato IV.") {
        AKARI diz "Povo de Valcoroa! A Senhora não é luz! Ela planta heróis e colhe reis! Eu sei, porque eu rezava pra ela!"
        ENSO diz "Prendam a herege!"
        KAZAN diz "Pode tentar. A ponte é estreita, e eu tô de mau humor."
    },
    cena("ato4.livro", Parte.ATO_IV, "Enquanto isso: o livro", "Valcoroa", nota = "Entre os capítulos do Ato IV.") {
        MOLL diz "O Livro dos Ciclos. Quarenta heróis, quarenta reis. Tudo anotado, com data e assinatura."
        LOURENCO diz "Que caligrafia horrível. E que verdade horrível. Vou copiar tudo. Com notas de rodapé."
        BERTA diz "E eu conto em cada taverna. Prato de sopa, e a verdade de sobremesa."
        HIDEMARO diz "Abram os portões! Que os refugiados entrem! ...Eu também tô com medo. Mas pelo menos é um medo meu."
        ENSO diz "Senhora? Senhora, eles não rezam mais! Responda! Eu te servi a vida inteira!"
        NARRADOR diz "Ninguém respondeu."
    },
)
