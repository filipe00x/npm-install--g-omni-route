package io.github.filipe00x.rpg.historia

import io.github.filipe00x.rpg.historia.Personagem.*

/** As conversas opcionais à fogueira do acampamento, uma por companheiro em cada ato. */
internal val CENAS_DO_ACAMPAMENTO: List<Cena> = listOf(
    cena("acampamento.akari", Parte.ACAMPAMENTO, "Akari: a oração", "Acampamento", nota = "Ato I.") {
        AKARI diz "Você reza, {nome}? Eu rezo toda noite. Às vezes sinto que ela responde."
        HEROI diz "E o que ela diz?"
        AKARI diz "Pergunta de você. Sempre de você. Se comeu, se dormiu, se ficou forte. Ela cuida de você, sabia?"
    },
    cena("acampamento.kazan", Parte.ACAMPAMENTO, "Kazan: a família", "O píer de Brumal", nota = "Ato I.") {
        KAZAN diz "Minha mãe fazia pão de milho. Meu pai consertava cerca. Minha irmã roubava o meu cavalo de pau."
        KAZAN diz "Um dia os mortos levantaram. Eu tinha dez anos. Fui o único que correu rápido o bastante."
        KAZAN diz "Não conta pra ninguém que eu falei disso. Principalmente pra Moll. Ela cobra pelos segredos."
    },
    cena("acampamento.berta", Parte.ACAMPAMENTO, "Dona Berta: o ensopado", "Brumal, sem a Bruxa", nota = "Ato I.") {
        BERTA diz "Quer saber o segredo do meu ensopado? Cebola, louro e paciência. E uma pitada de pimenta-do-reino, pra dar coragem."
        BERTA diz "Quem me ensinou foi o cozinheiro do outro herói. Ele dizia: barriga cheia não briga com ninguém."
        KAZAN diz "Eu brigo de barriga cheia."
        BERTA diz "Você briga até dormindo, meu filho."
    },
    cena("acampamento.moll", Parte.ACAMPAMENTO, "Moll: a Casa do Beco", "Acampamento", nota = "Ato II.") {
        MOLL diz "Na Casa do Beco tem onze crianças. O telhado da cozinha pinga. A menor quer ser ladra igual a mim."
        MOLL diz "Eu disse pra ela ser tesoureira. É a mesma coisa, só que com chapéu."
        MOLL diz "Tá vendo este caderno? Tudo o que eu já roubei: de quem, quanto e quando. Um dia eu devolvo. Com juros."
        MOLL diz "Se eu morrer nessa história, alguém leva o meu dinheiro pra lá. Você, Kazan."
        KAZAN diz "Por que eu?"
        MOLL diz "Porque você é o único aqui que não sabe roubar. Ainda."
    },
    cena("acampamento.akari2", Parte.ACAMPAMENTO, "Akari: a dúvida", "Acampamento", nota = "Ato II, depois da Torre de Obsidiana.") {
        AKARI diz "Ela sabia as minhas orações, {nome}. Palavra por palavra. Como a Lucendra sabia?"
        AKARI diz "Eu contava tudo pra Senhora. Aonde a gente ia, quem a gente vencia. Tudo."
        HEROI diz "Você só rezou, Akari."
        AKARI diz "Eu sei. É isso que me dá medo."
    },
)

/** As cartas que o Piaro manda de Vila Aurora, sempre com um recado da Vó Ume no fim. */
internal val CENAS_DAS_CARTAS: List<Cena> = listOf(
    cena("cartas.primeira", Parte.CARTAS, "A primeira carta", "Uma carta de Vila Aurora", nota = "Ato I, depois de Valcoroa.") {
        PIARO diz "{nome}. A Ume mandou dizer que a Rainha voltou e fugiu de novo. Eu mandei dizer que não me importo."
        PIARO diz "Ouvi falar de Valcoroa. Ouvi o recado. Não pergunte. Ainda não."
        VO_UME diz "P.S.: Ele se importa, sim. Tá comendo pouco. Come você, {nome}. Beijo da vó."
    },
    cena("cartas.segunda", Parte.CARTAS, "A segunda carta", "Uma carta de Vila Aurora", nota = "Ato II.") {
        PIARO diz "O Tetsu fez uma ferradura que ficou boa. Não conta pro Brom."
        PIARO diz "Cuida dos outros três. E da Akari. Principalmente da Akari. Quem reza muito, escuta muito."
        VO_UME diz "P.S.: O Yuto fez uma espada de pau igual à sua arma. Dorme abraçado com ela. Volta logo."
    },
)

/** O que o povo de cada cidade diz quando o herói conversa com ele, fora das cenas da história. */
internal val CENAS_DO_POVO: List<Cena> = listOf(
    cena("povo.aurora", Parte.POVO, "Vila Aurora", "Vila Aurora") {
        TETSU diz "B-bem-vindo à forja! Tudo T1, tudo honesto. O Brom de Forja Funda que se cuide."
        INABA diz "Espantalho de dia é bicho bobo. De noite é que ele mostra quem é."
        VO_UME diz "Viu a Rainha por aí? Se vir, diz que o milho dela tá aqui e que eu não tô brava. Mentira, eu tô."
    },
    cena("povo.musgo", Parte.POVO, "Aldeia do Musgo", "Aldeia do Musgo") {
        HISA diz "Couro bom é couro de quem trabalha. Nobre usa veludo e chora quando chove."
        CARVALHA diz "Volte... sempre... que quiser. Eu... não... vou... a lugar... nenhum."
        KODA diz "Peço licença pra árvore antes de cortar. Aqui, às vezes, ela responde que não."
        SHIHO diz "Cogumelo azul cura febre. O vermelho cura saudade. O roxo cura tudo, de uma vez só."
        MIO diz "Vagalume de verdade é verde. Eu sei porque eu contei."
        RIKU diz "A aranha não deixava a gente ter frio. Eu acho que ela também tava presa lá."
    },
    cena("povo.valcoroa", Parte.POVO, "Valcoroa", "Valcoroa") {
        BIZEN diz "Por decreto real, este machado é excelente. Por decreto real, o preço também."
        RAIKA diz "Missão nova no quadro. E não, não paga em bênção."
        HIDEMARO diz "O Hierofante diz que tudo vai bem. Então tudo vai bem. Não vai? Vai. Claro que vai."
        LOURENCO diz "Já leu a minha última nota de rodapé? Tem quarenta páginas. É a melhor parte do livro."
        DAIGO diz "Pode entrar. Limpa a bota. A cidade tá em guerra, mas o chão não tem culpa."
        NORI diz "Onze crianças e uma goteira. Se você sabe consertar telhado, a porta tá aberta."
        KIKU diz "Maçã! Pera! Fofoca! A fofoca é de graça, mas só pra quem leva a pera."
        JUN diz "Eu quase fui junto da última vez. Quase. Na próxima, eu vou. Quase com certeza."
        TITA diz "Roubei o seu botão. Toma de volta. Eu tô treinando."
    },
    cena("povo.brumal", Parte.POVO, "Brumal", "Brumal") {
        TSUMUGI diz "Falta um painel na tapeçaria: o seu. Ainda não sei se te teço de herói ou de outra coisa."
        SABA diz "Já pesquei um peixe deste tamanho! E um templo! Com uma estátua de chifre! Ninguém acredita..."
        NAGI diz "Travessia é uma moeda. Pra quem foge do brejo, é de graça. E eu não pergunto duas vezes."
        GORO diz "Quarenta e três. Eu conto toda noite, antes de dormir. Se eu errar a conta, eu conto de novo."
        SUMI diz "..."
    },
    cena("povo.forja", Parte.POVO, "Forja Funda", "Forja Funda") {
        BROM diz "Martelo de anão não erra. Quando erra, foi o prego que se mexeu."
        GRUM diz "Na minha idade, a gente lembra de tudo. Até do que não quer."
    },
    cena("povo.porto", Parte.POVO, "Porto Gaivota", "Porto Gaivota") {
        ISANA diz "Tudo tem preço no porto, até o vento. Pra você, preço de amigo: o dobro."
        ISANA diz "Uma galinha com cara de dona do mundo embarcou no meu navio ontem. Pagou a passagem com um ovo."
        TERUO diz "Acendo o farol toda noite, pra quem não volta. Vai que um dia eles voltam."
    },
    cena("povo.oasis", Parte.POVO, "Oásis Dourado", "Oásis Dourado") {
        ZAHIR diz "Tenho tapetes, tâmaras e espadas. E histórias. As histórias são as mais caras."
        ZAHIR diz "Vi uma galinha atravessando o deserto. Sozinha. Respeitei."
    },
    cena("povo.geada", Parte.POVO, "Vila Geada", "Vila Geada") {
        SHIMO diz "Frio. Compra."
        SHIMO diz "Bom. Volta."
    },
    cena("povo.aeloria", Parte.POVO, "Refúgio de Aeloria", "Refúgio de Aeloria") {
        ELARIN diz "Os elfos vivem muito. Isso é bom pra lembrar e ruim pra esquecer."
    },
    cena("povo.cinza", Parte.POVO, "Forte da Cinza", "Forte da Cinza") {
        ITTETSU diz "O último ferreiro forja a última arma. Depois, descansa. Ainda não."
        TOMOE diz "Eu não acredito em herói. Acredito em muralha. Muralha não vira rei."
    },
)
