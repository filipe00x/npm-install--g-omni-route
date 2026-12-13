package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** As conversas opcionais à fogueira do acampamento, uma por companheiro em cada ato. */
internal val CENAS_DO_ACAMPAMENTO: List<Cena> = listOf(
    cena("acampamento.clara", Parte.ACAMPAMENTO, "Clara: a oração", "Acampamento", nota = "Ato I.") {
        CLARA diz "Você reza, {nome}? Eu rezo toda noite. Às vezes sinto que ela responde."
        HEROI diz "E o que ela diz?"
        CLARA diz "Pergunta de você. Sempre de você. Se comeu, se dormiu, se ficou forte. Ela cuida de você, sabia?"
    },
    cena("acampamento.dario", Parte.ACAMPAMENTO, "Dario: a família", "Acampamento", nota = "Ato I.") {
        DARIO diz "Minha mãe fazia pão de milho. Meu pai consertava cerca. Minha irmã roubava o meu cavalo de pau."
        DARIO diz "Um dia os mortos levantaram. Eu tinha dez anos. Fui o único que correu rápido o bastante."
        DARIO diz "Não conta pra ninguém que eu falei disso. Principalmente pra Bia. Ela cobra pelos segredos."
    },
    cena("acampamento.fartura", Parte.ACAMPAMENTO, "Dona Fartura: o ensopado", "Acampamento", nota = "Ato I.") {
        FARTURA diz "Quer saber o segredo do meu ensopado? Cebola, louro e paciência. E uma pitada de pimenta-do-reino, pra dar coragem."
        FARTURA diz "Quem me ensinou foi o cozinheiro do outro herói. Ele dizia: barriga cheia não briga com ninguém."
        DARIO diz "Eu brigo de barriga cheia."
        FARTURA diz "Você briga até dormindo, meu filho."
    },
    cena("acampamento.bia", Parte.ACAMPAMENTO, "Bia: a Casa do Beco", "Acampamento", nota = "Ato II.") {
        BIA diz "Na Casa do Beco tem onze crianças. O telhado da cozinha pinga. A menor quer ser ladra igual a mim."
        BIA diz "Eu disse pra ela ser tesoureira. É a mesma coisa, só que com chapéu."
        BIA diz "Se eu morrer nessa história, alguém leva o meu dinheiro pra lá. Você, Dario."
        DARIO diz "Por que eu?"
        BIA diz "Porque você é o único aqui que não sabe roubar. Ainda."
    },
    cena("acampamento.clara2", Parte.ACAMPAMENTO, "Clara: a dúvida", "Acampamento", nota = "Ato II, depois da Torre de Obsidiana.") {
        CLARA diz "Ela sabia as minhas orações, {nome}. Palavra por palavra. Como a Lucendra sabia?"
        CLARA diz "Eu contava tudo pra Senhora. Aonde a gente ia, quem a gente vencia. Tudo."
        HEROI diz "Você só rezou, Clara."
        CLARA diz "Eu sei. É isso que me dá medo."
    },
)

/** As cartas que o Piaro manda de Vila Aurora, sempre com um recado da Vó Cida no fim. */
internal val CENAS_DAS_CARTAS: List<Cena> = listOf(
    cena("cartas.primeira", Parte.CARTAS, "A primeira carta", "Uma carta de Vila Aurora", nota = "Ato I, depois de Valcoroa.") {
        PIARO diz "{nome}. A Cida mandou dizer que a Rainha voltou e fugiu de novo. Eu mandei dizer que não me importo."
        PIARO diz "Ouvi falar de Valcoroa. Ouvi o recado. Não pergunte. Ainda não."
        VO_CIDA diz "P.S.: Ele se importa, sim. Tá comendo pouco. Come você, {nome}. Beijo da vó."
    },
    cena("cartas.segunda", Parte.CARTAS, "A segunda carta", "Uma carta de Vila Aurora", nota = "Ato II.") {
        PIARO diz "O Tobias fez uma ferradura que ficou boa. Não conta pro Brom."
        PIARO diz "Cuida dos outros três. E da Clara. Principalmente da Clara. Quem reza muito, escuta muito."
        VO_CIDA diz "P.S.: O Tito fez uma espada de pau igual à sua arma. Dorme abraçado com ela. Volta logo."
    },
)

/** O que o povo de cada cidade diz quando o herói conversa com ele, fora das cenas da história. */
internal val CENAS_DO_POVO: List<Cena> = listOf(
    cena("povo.aurora", Parte.POVO, "Vila Aurora", "Vila Aurora") {
        TOBIAS diz "B-bem-vindo à forja! Tudo T1, tudo honesto. O Brom de Forja Funda que se cuide."
        JUCA diz "Espantalho de dia é bicho bobo. De noite é que ele mostra quem é."
        VO_CIDA diz "Viu a Rainha por aí? Se vir, diz que o milho dela tá aqui e que eu não tô brava. Mentira, eu tô."
    },
    cena("povo.musgo", Parte.POVO, "Aldeia do Musgo", "Aldeia do Musgo") {
        ILSA diz "Couro bom é couro de quem trabalha. Nobre usa veludo e chora quando chove."
        CARVALHA diz "Volte... sempre... que quiser. Eu... não... vou... a lugar... nenhum."
    },
    cena("povo.valcoroa", Parte.POVO, "Valcoroa", "Valcoroa") {
        ALDO diz "Por decreto real, este machado é excelente. Por decreto real, o preço também."
        GILDA diz "Missão nova no quadro. E não, não paga em bênção."
        ORMUNDO diz "O Hierofante diz que tudo vai bem. Então tudo vai bem. Não vai? Vai. Claro que vai."
        ANSELMO diz "Já leu a minha última nota de rodapé? Tem quarenta páginas. É a melhor parte do livro."
    },
    cena("povo.brumal", Parte.POVO, "Brumal", "Brumal") {
        MARTA diz "Falta um painel na tapeçaria: o seu. Ainda não sei se te teço de herói ou de outra coisa."
        TAINHA diz "Já pesquei um peixe deste tamanho! E um templo! Com uma estátua de chifre! Ninguém acredita..."
    },
    cena("povo.forja", Parte.POVO, "Forja Funda", "Forja Funda") {
        BROM diz "Martelo de anão não erra. Quando erra, foi o prego que se mexeu."
        GRUM diz "Na minha idade, a gente lembra de tudo. Até do que não quer."
    },
    cena("povo.porto", Parte.POVO, "Porto Gaivota", "Porto Gaivota") {
        VERA diz "Tudo tem preço no porto, até o vento. Pra você, preço de amigo: o dobro."
        VERA diz "Uma galinha com cara de dona do mundo embarcou no meu navio ontem. Pagou a passagem com um ovo."
        TIAO diz "Acendo o farol toda noite, pra quem não volta. Vai que um dia eles voltam."
    },
    cena("povo.oasis", Parte.POVO, "Oásis Dourado", "Oásis Dourado") {
        ZAHIR diz "Tenho tapetes, tâmaras e espadas. E histórias. As histórias são as mais caras."
        ZAHIR diz "Vi uma galinha atravessando o deserto. Sozinha. Respeitei."
    },
    cena("povo.geada", Parte.POVO, "Vila Geada", "Vila Geada") {
        OLGA diz "Frio. Compra."
        OLGA diz "Bom. Volta."
    },
    cena("povo.aeloria", Parte.POVO, "Refúgio de Aeloria", "Refúgio de Aeloria") {
        ELARIN diz "Os elfos vivem muito. Isso é bom pra lembrar e ruim pra esquecer."
    },
    cena("povo.cinza", Parte.POVO, "Forte da Cinza", "Forte da Cinza") {
        FERRUS diz "O último ferreiro forja a última arma. Depois, descansa. Ainda não."
        BRIGIDA diz "Eu não acredito em herói. Acredito em muralha. Muralha não vira rei."
    },
)
