package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/**
 * Ato II, Os Doze Selos: as regiões 6 a 10, os 4 castelos em qualquer ordem e a véspera do Castelo do
 * Eclipse. As cenas com nota "depois do Nº castelo" dependem de quantos castelos caíram, não de quais.
 */
internal val CENAS_DO_ATO_II: List<Cena> = listOf(
    cena("ato2.fianca", Parte.ATO_II, "A fiança", "Porto Gaivota") {
        VERA diz "Olha quem caiu na minha rede! A Mão-Leve, roubando o meu próprio navio. Que audácia. Eu gosto."
        BIA diz "Ei! {O camponês|A camponesa} da bolsa! Paga a minha fiança? Eu te devolvo. Com juros."
        BIA diz "Fechado. Eu vou junto até pagar a dívida. E os juros. E os juros dos juros."
        BIA diz "Tudo o que eu ganho vai pra Casa do Beco, em Valcoroa. É um orfanato. Quem fundou foi um tal de Mamede."
        BIA diz "Partiu com o Herói da Aurora e nunca voltou. Igual a todo mundo que vale a pena."
        CLARA diz "Carta do Templo! O Hierofante diz que os Quatro Fiéis estão reunidos. Que honra!"
        BIA diz "Quatro Fiéis? Ninguém me disse que tinha cargo. Paga quanto?"
    },
    cena("ato2.nerissa", Parte.ATO_II, "A Dragoa das Marés", "Gruta das Marés") {
        NERISSA diz "Mais um... mais um... a maré sempre traz mais um."
        NERISSA diz "As marés voltam. Os heróis também. Mas nunca como partiram... nunca como partiram."
        NERISSA diz "Salve os pescadores antes que a água suba, pequeno. É a minha prova. A água não espera."
    },
    cena("ato2.zahir", Parte.ATO_II, "Uma história por outra", "Oásis Dourado") {
        ZAHIR diz "Três moedas por uma boa história. Cinco, se for verdadeira. Qual é a sua?"
        ZAHIR diz "Bela. Pago cinco. E dou uma de troco: era uma vez um herói que matou um rei e ficou com a coroa."
        ZAHIR diz "Por que ficou? Porque coroa não se joga fora, meu amigo. Coroa a gente veste. Ou ela veste a gente."
    },
    cena("ato2.hjalmira", Parte.ATO_II, "A lembrança no gelo", "Palácio de Gelo") {
        HJALMIRA diz "Eu guardo tudo no gelo. Inclusive o que a sua deusa quer que o mundo esqueça."
        HJALMIRA diz "Olhe. Este é o dia em que o último herói venceu."
        HEROI diz "Esse lenço... é igual ao meu."
        CLARA diz "Muita gente usa lenço vermelho, {nome}."
        HJALMIRA diz "A menina tem razão. Muita gente usa. Mas só um estava ali."
    },
    cena("ato2.aeloria", Parte.ATO_II, "O texto antigo", "Biblioteca de Aeloria") {
        ELARIN diz "Aeloria caiu há duzentos e oitenta anos. O nosso herói matou o rei e, no dia seguinte, era rei."
        ELARIN diz "Depois, a luz caiu do céu e queimou a cidade. Dizem que foi o último golpe dele. A luz não era dele."
        ANSELMO diz "Por todos os rodapés! O texto antigo da profecia! Diz: 'a coroa cairá SOBRE o mais digno.'"
        ANSELMO diz "Não 'diante'. 'Sobre'. ...Erro de copista. Com certeza. Erro de copista."
        DARIO diz "Frei, o senhor tá suando."
    },
    cena("ato2.ignavar", Parte.ATO_II, "O Dragão do Fogo", "Coração do Vulcão") {
        IGNAVAR diz "Eu lutei contra ela antes de existirem homens. Perdi as asas. Quer saber o que ela é?"
        IGNAVAR diz "Não. Você ainda não quer. Ninguém quer, até ser tarde."
        IGNAVAR diz "Me vença, se quiser o meu coração. E não espere que eu facilite. Nunca facilitei pra ninguém."
    },
    cena("ato2.karzog", Parte.ATO_II, "Karzog, da Ira", "Fortaleza Escarlate, o topo") {
        KARZOG diz "Mais um herói! Quando a vila queima, ninguém vem. Mas pra matar, todo mundo vem!"
        KARZOG diz "Você, garoto do machado. Sinto a sua raiva daqui. É linda. Deixe ela crescer."
        DARIO diz "Eu deixei. A vida inteira. E olha onde ela me trouxe: até você."
        DARIO diz "Hoje eu luto por eles. Não contra você."
        KARZOG diz "Karel... era esse o meu nome? Eu era o escudo... de alguém..."
        KARZOG diz "Diga ao Piaro... que eu teria fugido também."
    },
    cena("ato2.vorag", Parte.ATO_II, "Vorag, da Gula", "Castelo Afundado") {
        VORAG diz "Fome... tanta fome... eu como, e como, e nada enche... por quê?"
        FARTURA diz "Esse jeito de segurar a colher... Bartolo? É você, Bartolo?"
        FARTURA diz "Você me deu o último pão quando eu tinha seis anos. Eu fiz o seu ensopado. Do jeito que você ensinava."
        VORAG diz "Esse cheiro... cebola... louro... e uma pitada de... de..."
        FARTURA diz "De pimenta-do-reino. Você dizia que era pra dar coragem."
        VORAG diz "Estou... satisfeito. Pela primeira vez em quarenta e cinco anos."
    },
    cena("ato2.mamrak", Parte.ATO_II, "Mamrak, da Ganância", "Cidadela de Ouro") {
        MAMRAK diz "Negócio, herói! Dez mil moedas pra você dar meia-volta. Ninguém precisa sangrar. Que tal?"
        escolha("Aceitar o ouro", "Recusar")
        BIA diz "Essa voz... o quadro na parede da Casa do Beco... Mamede? Você é o Mamede?"
        MAMRAK diz "A menina da casa do beco. Cresceu. O telhado da cozinha ainda pinga?"
        BIA diz "Pinga. Eu pago o conserto todo mês. Com dinheiro roubado. Igual você ensinou."
        MAMRAK diz "Tudo tem preço, menina. Até a Deusa cobra o dela."
        MAMRAK diz "A conta... finalmente fechou. Cuida da casa, menina."
    },
    cena("ato2.ouro", Parte.ATO_II, "Se aceitar o ouro", "Cidadela de Ouro", nota = "Um fim de brincadeira: o jogo volta para antes da escolha.") {
        MAMRAK diz "Tudo tem preço, herói. O seu foi barato."
        NARRADOR diz "{nome} virou uma bela estátua de ouro, que até hoje enfeita a Cidadela. Fim. (Ou não: tente de novo.)"
    },
    cena("ato2.lucendra", Parte.ATO_II, "Lucendra, da Soberba", "Torre de Obsidiana") {
        LUCENDRA diz "A Senhora fala com você toda noite, não fala, Clara? Falava comigo também."
        CLARA diz "Como você sabe o meu nome? Como você sabe das minhas orações?"
        LUCENDRA diz "'Senhora, guie {nome}. Senhora, hoje {ele|ela} comeu pouco.' Que fofo. Ela me conta tudo, menina."
        NARRADOR diz "O elmo de Varion caiu. Dentro não havia rosto. Só luz, a mesma luz do feixe que salvou Tito."
        LUCENDRA diz "Ajoelhe, {nome}. Todos ajoelham no fim. Elian ajoelhou."
        LUCENDRA diz "Eu aceitei... pra ficar ao lado dele. Pra sempre. ...Que tola."
    },
    cena("ato2.nome", Parte.ATO_II, "O nome no livro", "Biblioteca do Grande Templo", nota = "Depois do 1º castelo, qualquer que seja.") {
        ANSELMO diz "Achei! O nome que o Arquidemônio disse antes de morrer. Está aqui, entre os companheiros do Herói da Aurora."
        CLARA diz "Deve ser outra pessoa com o mesmo nome."
        ANSELMO diz "Deve. Deve ser. Vou... fazer uma nota."
    },
    cena("ato2.confissao", Parte.ATO_II, "A confissão", "Morro do Vigia", nota = "Depois do 2º castelo.") {
        HEROI diz "Mestre. Os Arquidemônios eram os companheiros do meu tio-avô, não eram?"
        PIARO diz "Eram meus amigos. Todos eles. Karel, Bartolo, Mamede, Lúcia. E o Elian."
        PIARO diz "Na véspera do castelo do rei, eu vi uma coisa. E fugi antes de o sol nascer. Larguei até a lança."
        HEROI diz "O que o senhor viu?"
        PIARO diz "Ainda não. Eu ainda não tenho coragem. Me perdoa."
        VO_CIDA diz "Piaro! Tá aí no frio de novo? Entra, que eu fiz bolo. E você me deve uma dança há quarenta e cinco anos."
        PIARO diz "E vou continuar devendo, Cida."
    },
    cena("ato2.sonho", Parte.ATO_II, "O sonho dos dragões", "Um sonho", nota = "Depois do 3º castelo.") {
        VOLTHERON diz "PEQUENO!"
        NERISSA diz "Calma, Voltheron... calma..."
        HJALMIRA diz "Depois do último selo, ela vem. É lógico. É inevitável."
        IGNAVAR diz "Escolha um de nós antes disso. Ou faça como o outro: recuse os quatro. E veja no que dá."
    },
    cena("ato2.festa", Parte.ATO_II, "O herói vai subir aos céus", "Praça de Valcoroa", nota = "Depois do 4º castelo.") {
        AMBROSIO diz "Povo de Valcoroa! Doze selos quebrados! O herói vai subir aos céus, como todos antes dele!"
        BIA diz "'Como todos antes dele.' Ele disse isso sorrindo. Conheço esse sorriso. É de quem já contou o dinheiro."
    },
    cena("ato2.vespera", Parte.ATO_II, "A véspera", "Acampamento diante do Abismo") {
        PIARO diz "Quarenta e cinco anos atrás, numa noite igual a esta, eu estava de vigia."
        PIARO diz "A Marca do Elian brilhou vermelha. E ele disse, dormindo: 'Sim, minha Senhora. Eu aceito.'"
        PIARO diz "Eu não entendi. Fiquei com medo. E fugi antes de o sol nascer."
        PIARO diz "No dia seguinte, o rei caiu. E o Elian nunca mais voltou. Nem os outros."
        CLARA diz "A Senhora não... a Senhora nunca faria..."
        PIARO diz "Eu não sei o que ela faria, menina. Só sei o que eu fiz. Me desculpem. Cada um de vocês."
        DARIO diz "O senhor tá aqui agora. É o que conta."
        FARTURA diz "E vai comer antes de dormir, que ninguém enfrenta rei de barriga vazia."
        PIARO diz "Dessa vez eu não fujo."
    },
)
