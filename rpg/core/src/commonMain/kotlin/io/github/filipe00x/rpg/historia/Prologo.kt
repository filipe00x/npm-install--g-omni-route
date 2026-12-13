package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** O prólogo, A Colheita: o dia da festa em Vila Aurora, o treino com o Piaro, o ataque e a bênção. */
internal val CENAS_DO_PROLOGO: List<Cena> = listOf(
    cena("prologo.acorda", Parte.PROLOGO, "Acorda!", "Casa da Vó Cida, de manhã") {
        VO_CIDA diz "Acorda, {nome}! O sol já levantou, o galo já cantou e a Rainha já fugiu de novo."
        HEROI diz "Bom dia, vó. Quem abriu o galinheiro?"
        TITO diz "Não fui eu! ...Eu só queria ver se ela sabia voar."
        VO_CIDA diz "Galinha não voa, Tito. Galinha foge. Igual homem quando tem louça pra lavar."
        VO_CIDA diz "Hoje é Festa da Colheita e Dia da Aurora. Quarenta e cinco anos que o seu tio-avô Elian subiu aos céus."
        TITO diz "E hoje o Mestre Piaro vai te treinar! Posso ver? Posso? Eu levo a minha espada!"
        VO_CIDA diz "Pode, se voltar inteiro. E você, {nome}, traz o trigo antes do pôr do sol. A festa não espera ninguém."
    },
    cena("prologo.treino", Parte.PROLOGO, "O treino", "Campo de treino do Piaro") {
        PIARO diz "Atrasado. O trigo acorda antes de você, {nome}, e o trigo nem tem perna."
        PIARO diz "Hoje você aprende a única coisa que importa numa luta: não morrer."
        PIARO diz "Ande até o boneco. Chegando perto, o braço faz o resto. Bater é fácil. O difícil é não apanhar."
        PIARO diz "Viu o chão ficar vermelho? É o golpe chegando. Saia de cima. Se sair no último instante, melhor ainda."
        TITO diz "Saiu no último instante! Mestre, viu? Saiu no último instante!"
        PIARO diz "Eu vi, Tito. Eu tenho dois olhos. Velhos, mas dois."
        PIARO diz "Agora, a escolha. Esse baú tem as armas de gente que eu conheci. Pegue a que combinar com você."
        HEROI diz "De quem eram?"
        PIARO diz "De quem não precisa mais delas. Escolha."
        PIARO diz "Hum. Boa escolha. Ou péssima. A gente descobre no primeiro javali."
    },
    cena("prologo.javali", Parte.PROLOGO, "O javali do trigal", "Trigal de Vila Aurora") {
        JUCA diz "Socorro! Javali no trigal! Comeu o meu chapéu, {nome}! Com a minha cabeça quase dentro!"
        JUCA diz "Você é bom nisso, hein? Agora, se um espantalho piscar pra você, corre. Eles andam de noite."
        HEROI diz "Seu Juca, espantalho não anda."
        JUCA diz "Não anda na sua frente. Por educação."
    },
    cena("prologo.festa", Parte.PROLOGO, "A festa", "Praça de Vila Aurora, ao entardecer") {
        CELESTINA diz "Há quarenta e cinco anos, um filho desta vila matou o Rei Demônio e subiu aos céus para servir à Senhora."
        CELESTINA diz "Aurora já deu três heróis ao mundo. Que a Deusa nos olhe com carinho, e que a colheita seja farta!"
        VO_CIDA diz "Aquele do retrato é o meu irmão. Elian. Tinha o seu sorriso, {nome}. E o mesmo gênio ruim."
        TOBIAS diz "C-Clara! Que vestido... quer dizer, que templo bonito. O vestido também. Eu vou embora."
        CLARA diz "O Tobias é um amor. Pena que só sabe conversar com bigorna."
        CLARA diz "Viu o Mestre Piaro? Foi embora de novo. Todo ano ele some no Dia da Aurora."
    },
    cena("prologo.morro", Parte.PROLOGO, "O morro", "Morro do Vigia, ao entardecer") {
        PIARO diz "Veio atrás de velho? Ninguém vem atrás de velho. Nem os anos, que já chegaram."
        HEROI diz "Por que o senhor nunca fica na festa?"
        PIARO diz "Porque eu conheci o rapaz do retrato. E ele não ia gostar dessa festa."
        PIARO diz "Escuta uma coisa, {nome}. E não conta pra Cida."
        PIARO diz "Se um dia o céu te oferecer alguma coisa... pergunte o preço."
        HEROI diz "O céu não vende nada, mestre."
        PIARO diz "É. É o que todo mundo acha."
        TITO diz "{nome}! Mestre! Olha quanto vagalume dourado no trigal! Parece que o céu caiu!"
        PIARO diz "Vagalumes dourados... Tito! Pra casa. Agora."
    },
    cena("prologo.ataque", Parte.PROLOGO, "O ataque", "Vila Aurora em chamas") {
        JUCA diz "Eu avisei! EU AVISEI! Os espantalhos tão andando!"
        VO_CIDA diz "Sai da minha horta, bicho feio! Essa vassoura já matou cobra maior que você!"
        FAGULHO diz "Que cheirinho bom de trigo queimado! Queima, queima, que a noite é longa!"
        PIARO diz "Pra trás de mim, todo mundo! {nome}, a ponte! Não deixa eles chegarem nas casas!"
        PIARO diz "Argh... Não para, {nome}! Ainda tenho um braço. Já lutei com menos."
        TITO diz "{nome}! Socorro! Tem fogo em volta! Eu não consigo sair!"
        HEROI diz "Tito! Aguenta! Eu tô indo!"
    },
    cena("prologo.bencao", Parte.PROLOGO, "A bênção", "O trigal em chamas") {
        NARRADOR diz "O fogo parou no ar. As chamas, os diabretes, até a fumaça. Só {nome} ainda se mexia."
        PAIMON diz "{Camponês|Camponesa} do Vale do Trigo... ouça a minha voz."
        PAIMON diz "Sou Paimon, a Senhora da Aurora. O fogo vai levar o seu irmão, a menos que você aceite a minha bênção."
        escolha("Aceitar", "Recusar")
        PAIMON diz "Então levante, {meu campeão|minha campeã}. A Aurora está com você."
        FAGULHO diz "Essa luz?! Ninguém me disse que ela vinha tão cedo!"
        TITO diz "Você brilhou, {nome}! Você brilhou inteiro!"
        NARRADOR diz "No morro, um cavaleiro sem rosto assistia. Quando a luz desceu, ele se curvou, como quem cumprimenta a dona da casa."
    },
    cena("prologo.recusa", Parte.PROLOGO, "Se recusar a bênção", "O trigal em chamas", nota = "Se o jogador tocar em Recusar. A escolha volta.") {
        PAIMON diz "Eu não ouvi direito, {nome}."
        escolha("Aceitar", "Recusar")
    },
    cena("prologo.partida", Parte.PROLOGO, "A partida", "Portão de Vila Aurora, de manhã") {
        CELESTINA diz "A Marca da Aurora! A Senhora escolheu de novo {um filho|uma filha} de Aurora!"
        CELESTINA diz "A doutrina pede que o herói não viaje só. Clara, minha filha, você será a primeira dos Quatro Fiéis."
        CLARA diz "Eu? ...Eu vou! Alguém tem que garantir que {nome} coma direito."
        PIARO diz "Me mostra a mão, {nome}."
        PIARO diz "...De novo, não."
        HEROI diz "Mestre? O que foi?"
        PIARO diz "Nada. Coisa de velho. Vai, que a estrada não anda sozinha."
        VO_CIDA diz "Toma. Era do Elian. Ele usava esse lenço no dia em que partiu."
        VO_CIDA diz "Ele não voltou. Você volta. Tá ouvindo, {nome}? VOLTA."
        TITO diz "Quando eu crescer, eu vou ser herói igual a você!"
        PIARO diz "Tomara que não, Tito. Tomara que não."
    },
)
