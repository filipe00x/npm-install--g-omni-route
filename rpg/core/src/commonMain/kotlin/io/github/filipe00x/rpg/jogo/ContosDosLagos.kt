package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie.BRUXA
import io.github.filipe00x.rpg.combate.Especie.CAGADO_MORDEDOR
import io.github.filipe00x.rpg.combate.Especie.ENGUIA
import io.github.filipe00x.rpg.combate.Especie.FATUO
import io.github.filipe00x.rpg.combate.Especie.GOSMA
import io.github.filipe00x.rpg.combate.Especie.PESCADOR_AFOGADO
import io.github.filipe00x.rpg.historia.Personagem.BERTA
import io.github.filipe00x.rpg.historia.Personagem.GORO
import io.github.filipe00x.rpg.historia.Personagem.NAGI
import io.github.filipe00x.rpg.historia.Personagem.NARRADOR
import io.github.filipe00x.rpg.historia.Personagem.SABA
import io.github.filipe00x.rpg.historia.Personagem.SUMI
import io.github.filipe00x.rpg.historia.Personagem.TSUMUGI
import io.github.filipe00x.rpg.mundo.BrejoFaminto
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * O que há para fazer nos Lagos de Névoa: o Brejo Faminto comeu a Vila Taboa, e quarenta e três pessoas acamparam na
 * margem de Brumal. O Goro conta o seu povo toda noite, e a conta começa a dar errado. As missões vão da carroça atolada
 * até o caldeirão da Bruxa, que cozinha para outro; e, por baixo da água, o lago guarda um templo que alguém quis
 * esconder.
 */
internal object ContosDosLagos {
    val contos: Contos = contos(Regiao.LAGOS_DE_NEVOA, "lagos") {
        missao("retirantes", "Quem ficou na estrada", 139) {
            descricao = "Uma família ficou presa na margem, em cima da carroça. O lodo em volta anda."
            quem = GORO
            lugar = "a Margem dos Salgueiros"
            ouro = 180
            luta(7.5f, 33.5f, 1f, -0.1f, GOSMA, CAGADO_MORDEDOR, GOSMA)
            tocaia(0, 2)
            pedido {
                GORO diz "Saímos quarenta e três da Vila Taboa. Aqui, eu conto quarenta. Falta a carroça do meu irmão."
                GORO diz "Ela atolou na margem, ao sul da estrada. Eles subiram na lona. E o lodo em volta anda. Eu vi andar."
            }
            lembrete { GORO diz "É na Margem dos Salgueiros, ao sul da estrada. Grita que fui eu que mandei. Senão, eles não descem." }
            parada(12, 31, "Siga os sulcos da carroça, ao sul da estrada.") {
                NARRADOR diz "Sulcos fundos de roda e, do lado deles, um rastro liso e molhado. Alguma coisa vinha atrás, sem pressa."
            }
            chegada {
                NARRADOR diz "Três pessoas em cima da carroça, de mãos dadas. Um cágado do tamanho de uma mesa rói a roda."
                NARRADOR diz "'Não pisa no lodo!', grita alguém. O lodo ouviu. Ele se levanta dos dois lados."
            }
            fim {
                GORO diz "Quarenta e um. Quarenta e dois. Quarenta e três."
                GORO diz "Desculpa. É que eu gosto de dizer em voz alta. Toma. É pouco, mas é de todo mundo."
            }
        }
        missao("rede", "O peixe deste tamanho", 146) {
            descricao = "Um peixe levou a rede do Seu Saba. Ele jura que era do tamanho de um boi."
            quem = SABA
            lugar = "o Juncal"
            ouro = 200
            luta(8.5f, 45.5f, 1f, 0f, ENGUIA, GOSMA, ENGUIA, GOSMA)
            tocaia(1, 3)
            pedido {
                SABA diz "Um peixe deste tamanho levou a minha rede! Não, deste! Olha o meu braço: nem cabe no braço!"
                SABA diz "Ninguém acredita em mim. Traz a rede, o peixe e uma testemunha. De preferência, você."
            }
            lembrete { SABA diz "Ele puxou para o Juncal, a sudoeste. Se ele olhar para você, não pisca. Eu pisquei." }
            parada(8, 39, "Procure a rede do Seu Saba na trilha do Juncal.") {
                NARRADOR diz "Uma boia vermelha, presa num junco, da altura da sua cabeça. O peixe passou por aqui. Pelo ar."
            }
            chegada {
                NARRADOR diz "Não é peixe. É uma enguia do comprimento de uma carroça, e ela nada na névoa como se fosse água."
                NARRADOR diz "A rede está presa no rabo dela. E, no meio dos juncos, mais gente veio ver o que ia sobrar."
            }
            fim {
                SABA diz "A minha rede! E olha o que veio nela: duas mãos de pedra, juntas, rezando. Iguais às da Senhora!"
                SABA diz "Só que a Senhora não tem garra. ...Tem? Eu vou jogar de volta no lago. Toma. E esquece a mão."
            }
        }
        missao("luzes", "Luzes na água", 153) {
            descricao = "De noite, luzes azuis chamam gente para dentro do lago. E a gente vai."
            lugar = "a Costa dos Fogos"
            ouro = 230
            luta(26.5f, 4.5f, 1f, 0f, FATUO, GOSMA, FATUO, GOSMA)
            tocaia(1, 3)
            pedido {
                NARRADOR diz "\"A costa do norte pega fogo azul em cima da água. O meu marido foi ver. Voltou molhado e sem lembrar o meu nome.\""
                NARRADOR diz "\"Pago para alguém apagar aquilo. Não siga as luzes. Ass.: a mulher de quem seguiu.\""
            }
            parada(19, 6, "Siga a costa do norte, de frente para o lago.") {
                NARRADOR diz "Pares de botas na areia, um ao lado do outro, com a ponta virada para a água. Você conta sete."
            }
            chegada {
                NARRADOR diz "Chamas azuis dançam na beira da água. Duas, lá no fundo, são douradas. Essas não dançam: olham."
                NARRADOR diz "Você chega perto, e as douradas se apagam, juntas, como quem fecha os olhos. As azuis, não."
            }
            fim {
                NARRADOR diz "De manhã, sete pessoas acordaram descalças na praia, perguntando que dia era."
                NARRADOR diz "Todas juram que viram uma mulher linda, de costas, no meio do lago. Nenhuma viu o rosto dela."
            }
        }
        missao("fio", "Fio vermelho", 160) {
            descricao = "A barca da lã dorme no Cemitério de Barcos. Falta vermelho na tapeçaria."
            quem = TSUMUGI
            lugar = "o Cemitério de Barcos"
            ouro = 260
            luta(33.5f, 42.5f, 1f, 0f, PESCADOR_AFOGADO, ENGUIA, PESCADOR_AFOGADO)
            tocaia(1)
            pedido {
                TSUMUGI diz "Acabou a lã vermelha. Ela vinha numa barca de Valcoroa, e a barca dormiu no Cemitério, ao sul."
                TSUMUGI diz "Os meus olhos já não acham nada. Os meus dedos, sim. Me traz um novelo, e eu digo de quem ele é."
            }
            lembrete { TSUMUGI diz "Fica ao sul do lago, onde a areia guarda os barcos. Lã molhada cheira a ovelha triste. Siga o cheiro." }
            parada(33, 37, "Procure a barca da lã entre os barcos encalhados.") {
                NARRADOR diz "Um fio vermelho sai de um casco e corre pela areia, esticado. Do outro lado, alguém puxa, de leve."
            }
            chegada {
                NARRADOR diz "Dois afogados, sentados na areia, com a lã no colo. Um segura, o outro enrola. Nenhum lembra o ponto."
                NARRADOR diz "Eles olham para as suas mãos. Vivas. Quentes. Elas devem lembrar."
            }
            fim {
                TSUMUGI diz "Lã boa. Dá para um painel inteiro. Engraçado: toda vez que acaba o vermelho, é porque vem vindo um rei."
                TSUMUGI diz "Não faça essa cara. É só um jeito de falar. ...Me dê a sua mão? Preciso da medida."
            }
        }
        missao("sino", "O sino da água", 167) {
            descricao = "Toda noite um sino bate debaixo do lago, doze vezes. Os barcos não saem mais."
            quem = NAGI
            lugar = "a costa, perto do chifre de pedra"
            ouro = 290
            luta(39.5f, 4.5f, 1f, 0f, PESCADOR_AFOGADO, FATUO, PESCADOR_AFOGADO)
            tocaia()
            pedido {
                NAGI diz "Tem um sino embaixo do lago. Bate toda noite, doze vezes, e a água treme. Ninguém mais atravessa."
                NAGI diz "Sem travessia, os retirantes não saem daqui. Vai até o chifre, na costa do norte, e faz isso parar."
            }
            lembrete { NAGI diz "O chifre de pedra, na costa do norte. O som vem de lá. Se ele bater com você perto, não conta junto." }
            parada(32, 6, "Escute junto do chifre de pedra, na costa do norte.") {
                NARRADOR diz "Você encosta o ouvido no chifre. Um. Dois. Três... Doze. É o mesmo toque do Grande Templo de Valcoroa."
            }
            chegada {
                NARRADOR diz "O sino para. Na praia não tem ninguém, só a marca de muitos joelhos, em fila, virados para o lago."
                NARRADOR diz "Os donos dos joelhos saem da água, de mãos postas. Eles vieram para a reza, e você está no lugar deles."
            }
            fim {
                NAGI diz "Parou. Ontem eu ainda contei até doze sozinha, de costume."
                NAGI diz "Meu avô dizia que aqui era um vale seco, com um templo no meio. A água veio de noite, e nem tinha chovido."
            }
        }
        missao("agua", "Água parada", 174) {
            descricao = "A água do campo tem gosto de sopa. Quem bebe dorme e acorda olhando para o brejo."
            lugar = "a nascente das Pedras da Enguia"
            ouro = 320
            pocoes = 1
            luta(63.5f, 9.5f, 1f, 0f, GOSMA, CAGADO_MORDEDOR, FATUO, GOSMA)
            pedido {
                NARRADOR diz "\"A água do campo tem gosto de sopa. Boa, até. Mas quem bebe dorme, e acorda em pé, olhando para o brejo.\""
                NARRADOR diz "\"Ela vem das Pedras da Enguia, a nordeste. Alguém vá ver. Ass.: o campo inteiro, com sono.\""
            }
            parada(58, 7, "Siga a costa até a ponte do riacho, a nordeste.") {
                NARRADOR diz "Potinhos de barro amarrados embaixo da ponte, de boca aberta. De cada um sai um fio verde na correnteza."
            }
            chegada {
                NARRADOR diz "O pote maior ferve sem fogo, na beira da nascente. Em volta, os bichos bebem em fila, muito educados."
                NARRADOR diz "Eles param de beber. Olham para você, dos pés à cabeça. O cágado lambe o beiço."
            }
            fim {
                NARRADOR diz "A água do campo voltou a ter gosto de água. As crianças reclamaram."
                NARRADOR diz "No caco do pote maior, uma receita: 'Cebola, louro e paciência. O resto vem andando.'"
            }
        }
        missao("desenho", "O desenho da Sumi", 181) {
            descricao = "A Sumi não fala desde que o brejo chegou. Ela desenhou um telhado e uma cachorra."
            quem = SUMI
            lugar = "a Vila Taboa"
            ouro = 200
            pocoes = 2
            luta(53.5f, 41.5f, 1f, -0.2f, CAGADO_MORDEDOR, GOSMA, CAGADO_MORDEDOR)
            tocaia(1)
            pedido {
                NARRADOR diz "Sumi vira o papel para você: uma casa só com o telhado para fora do lodo. Em cima, uma cachorra."
                NARRADOR diz "Embaixo, uma seta para o sudeste e uma figura pequena, de arma na mão. Ela tem o seu cabelo."
                SUMI diz "..."
            }
            lembrete { NARRADOR diz "Sumi aponta para o sudeste, para a Vila Taboa. Depois late, sem fazer barulho." }
            parada(53, 34, "Entre na Vila Taboa, a sudeste do lago.") {
                NARRADOR diz "Telhados no meio do lodo, como ilhas. De um deles vem um latido rouco, de quem late faz três dias."
            }
            chegada {
                NARRADOR diz "A cachorra está em cima do telhado, igual ao desenho. Em volta, os cágados esperam que ela escorregue."
                NARRADOR diz "Ela vê você e abana o rabo. O telhado estala. O lodo embaixo dela abre um olho."
            }
            fim {
                NARRADOR diz "A cachorra se joga no colo da Sumi, e as duas rolam na terra. O campo inteiro para o que está fazendo."
                SUMI diz "Piaba! Piaba! Sua boba! Piaba!"
                GORO diz "Ela falou. Vocês ouviram? Ela falou! ...Quarenta e três e meio. A Piaba conta meio."
            }
        }
        missao("barca", "O último barco", 188) {
            descricao = "A barca da Nagi soltou a corda e foi sozinha para o brejo, contra a correnteza."
            quem = NAGI
            lugar = "a Boca do Brejo"
            ouro = 380
            luta(68.5f, 31.5f, 1f, 0f, PESCADOR_AFOGADO, CAGADO_MORDEDOR, PESCADOR_AFOGADO, FATUO)
            tocaia(1)
            pedido {
                NAGI diz "A minha outra barca soltou a corda de noite e foi para o brejo. Sozinha. Contra a correnteza."
                NAGI diz "Foi com ela que eu tirei o povo da Taboa. Quarenta e três, em seis viagens. Eu não deixo ela lá."
            }
            lembrete { NAGI diz "Boca do Brejo, a sudeste, depois da estrada dos Montes. Se ela não quiser vir, diz que eu não tô brava." }
            parada(68, 26, "Procure a barca na trilha da Boca do Brejo.") {
                NARRADOR diz "No lodo, o risco de um casco arrastado. Dos dois lados dele, marcas de mãos. Muitas. Elas empurravam."
            }
            chegada {
                NARRADOR diz "Os afogados estão sentados na barca, de remo na mão. Eles remam no seco, todos juntos, para lugar nenhum."
                NARRADOR diz "Esperam alguém dizer o caminho. Você respira, e todas as cabeças se viram."
            }
            fim {
                NAGI diz "Olha ela aí. Fedendo a brejo e com craca nova. A minha menina."
                NAGI diz "Sabe quem já atravessou nela? Uma galinha. Em pé, na proa. Não pagou. Eu não tive coragem de cobrar."
            }
        }
        missao("potes", "Nomes nos potes", 194) {
            descricao = "Toda manhã falta alguém no campo do Goro. No brejo, sobra um pote com nome."
            quem = GORO
            lugar = "a prateleira da Boca do Brejo"
            ouro = 460
            luta(68.5f, 41.5f, 1f, -0.1f, PESCADOR_AFOGADO, FATUO, PESCADOR_AFOGADO, PESCADOR_AFOGADO)
            tocaia()
            pedido {
                GORO diz "Anteontem, quarenta e três. Ontem, quarenta e dois. Hoje, quarenta e um. Some um por noite, da cama."
                GORO diz "E na beira do brejo apareceu uma prateleira de potes, com nome. Os nomes deles. Eu não consegui contar."
            }
            lembrete { GORO diz "Fica na Boca do Brejo, a sudeste. Traz os potes inteiros. Se tiver um com o meu nome, não me conta." }
            parada(69, 36, "Siga os potes acesos, na Boca do Brejo.") {
                NARRADOR diz "Um pote sozinho no caminho, com um nome riscado no barro: 'Goro'. Está vazio. Ainda."
            }
            chegada {
                NARRADOR diz "Dentro de cada pote, uma luz que respira. O último da fila está apagado. O nome nele é {nome}."
                NARRADOR diz "O barro do seu ainda está molhado. Quem escreveu não foi longe. Está saindo do lodo, de dedo sujo."
            }
            fim {
                GORO diz "Este ronca igual ao meu irmão. Está quente. Eles estão vivos aí dentro, não estão?"
                GORO diz "Então ainda dá para contar. Quarenta e três, com os potes. Agora falta quem fez isso."
            }
        }
        principal("bruxa", "A Bruxa do Brejo") {
            descricao = "No fundo do Brejo Faminto, uma bruxa faz sopa de gente para alguém com fome."
            quem = GORO
            lugar = "o Brejo Faminto"
            noMapa = BrejoFaminto.ID
            ouro = 600
            depoisDe("potes")
            luta(BrejoFaminto.HEROI_NA_ARENA.first, BrejoFaminto.HEROI_NA_ARENA.second, 0f, -1f, GOSMA, BRUXA, FATUO)
            tocaia(0, 2)
            pedido {
                GORO diz "É a Bruxa do Brejo. Ela guarda gente em pote, como conserva. Dizem que no caldeirão dela cabe uma casa."
                GORO diz "E ela nem come. Cozinha para outro, um que tem fome de um reino inteiro. Acaba com isso. Traz todo mundo."
            }
            lembrete { GORO diz "O brejo começa a sudeste, no fim dos potes acesos. Não come nada lá dentro. Nem se cheirar bem." }
            chegada {
                NARRADOR diz "No caldeirão cabe mesmo uma casa. Uma casa, aliás, já está lá dentro, com a luz da janela acesa."
                BERTA diz "Cebola, louro e paciência? Essa receita é do homem que me deu pão! Quem te ensinou isso, bruxa?"
                NARRADOR diz "'O patrão', diz a Bruxa, sem se virar. 'Ele acordou com fome.' Ela prova o caldo. 'Falta herói.'"
            }
            fim {
                GORO diz "Quarenta e um, quarenta e dois, quarenta e TRÊS! Saíram todos dos potes! De cabelo em pé e com fome!"
                BERTA diz "Com fome? Então senta todo mundo. Hoje a sopa é minha, e nesta panela só entra quem tá convidado."
            }
        }

        // ---- Os bandos --------------------------------------------------------------------------------------
        bando("gosmas", "Gosmas do lodo", listOf(GOSMA, GOSMA, GOSMA, GOSMA), listOf("Margem dos Salgueiros", "Juncal", "Vila Taboa", "Casas Engolidas"))
        bando("cagados", "Cágados mordedores", listOf(CAGADO_MORDEDOR, GOSMA, CAGADO_MORDEDOR), listOf("Margem dos Salgueiros", "Juncal", "Vila Taboa"))
        bando("enguias", "Enguias da névoa", listOf(ENGUIA, GOSMA, ENGUIA), listOf("Juncal", "Pedras da Enguia"))
        bando("rede", "A rede dos afogados", listOf(PESCADOR_AFOGADO, ENGUIA, PESCADOR_AFOGADO), listOf("Cemitério de Barcos", "Costa dos Fogos"))
        bando("naufragos", "Náufragos", listOf(PESCADOR_AFOGADO, GOSMA, PESCADOR_AFOGADO), listOf("Cemitério de Barcos", "Vila Taboa", "Boca do Brejo"), dormindo = setOf(PESCADOR_AFOGADO))
        bando("fogos", "Fogos-fátuos", listOf(FATUO, GOSMA, FATUO), listOf("Costa dos Fogos", "Cemitério de Barcos"))
        bando("pedras", "Donos da pedra quente", listOf(CAGADO_MORDEDOR, ENGUIA, CAGADO_MORDEDOR), listOf("Pedras da Enguia", "Estrada dos Montes"), dormindo = setOf(CAGADO_MORDEDOR))
        bando("procissao", "Uma procissão", listOf(PESCADOR_AFOGADO, FATUO, PESCADOR_AFOGADO), listOf("Estrada dos Montes", "Boca do Brejo", "Varal de Potes"))
        bando("vila", "Quem ficou na vila", listOf(CAGADO_MORDEDOR, PESCADOR_AFOGADO, GOSMA), listOf("Vila Taboa", "Casas Engolidas"), aPartirDe = 178)

        // ---- O dia a dia ------------------------------------------------------------------------------------
        prosa(TSUMUGI) {
            antes("Falta um painel na tapeçaria: o seu. Ainda não sei se te teço de herói ou de outra coisa.")
            antes("O herói eu teço no verão. O rei, no inverno seguinte. É sempre no seguinte. Já nem guardo o tear.")
            antes("Eu não vejo mais rosto. Vejo cor. A sua é forte. Engraçado. Eu já usei essa cor antes.")
            depois("Dizem que a névoa abriu um dedo, e que dá para ver o fundo do lago. Prefiro que me contem. Devagar.")
            depois("Comecei o seu painel. Os pés, por enquanto. Pé é fácil. O difícil é o que vai na cabeça.")
        }
        prosa(SABA) {
            antes("Já pesquei um peixe deste tamanho! E um templo! Com uma estátua de chifre! Ninguém acredita...")
            antes("Jogue a rede bem no meio do lago, e ela volta com os nós desfeitos. Tem alguém lá embaixo que desfaz nó.")
            antes("Uma vez pesquei uma vaca. Viva! Ela que me rebocou. Pode perguntar para a vaca.")
            depois("A água clareou! Vi a ponta de um telhado lá no fundo. De ouro! Agora vocês acreditam? ...Não.")
            depois("Hoje eu pesquei um peixe normal. Normalzinho. Fiquei tão sem graça que devolvi.")
        }
        prosa(BERTA) {
            antes("Senta, meu filho! Em pé não se come. Em pé se foge.")
            antes("Quarenta e três bocas e uma panela só. Ninguém repete antes de todo mundo comer. Depois, todo mundo repete.")
        }
        prosa(NAGI) {
            antes("Travessia é uma moeda. Pra quem foge do brejo, é de graça. E eu não pergunto duas vezes.")
            antes("Sou eu que acendo as lanternas. As amarelas. Se você vir uma azul, não fui eu.")
            antes("O lago é fundo no meio. Quanto? A minha corda tem cem braças. Não chegou. Alguma coisa puxou de volta.")
            depois("Levei metade da Taboa pra casa hoje, de graça. Eles cantaram o caminho todo. Canta mal, aquele povo.")
            depois("De noite ficou um silêncio grande. Bom. Mas eu ainda conto até doze.")
        }
        prosa(GORO) {
            antes("Quarenta e três. Eu conto toda noite, antes de dormir. Se eu errar a conta, eu conto de novo.")
            antes("O brejo não alagou a vila. Ele mastigou. Primeiro a ponte, depois a horta. As galinhas fugiram antes. Elas sabiam.")
            antes("O meu irmão trouxe a porta de casa nas costas. Só a porta. Diz que o resto a gente constrói em volta.")
            depois("Metade já voltou. A porta do meu irmão está de pé. Ainda falta a casa, mas a porta está de pé.")
            depois("Quarenta e três. Eu ainda conto. Agora é só porque eu gosto.")
        }
        prosa(SUMI) {
            antes("...")
            antes("(Ela mostra um desenho: um brejo de boca aberta, com dentes. No canto, uma casa bem pequena.)")
            antes("(Ela olha para a sua arma, depois para o sudeste. Depois guarda o carvão no bolso.)")
            depois("(Ela te dá um desenho. É você, sem arma nenhuma, tomando sopa.)")
            depois("(Ela desenhou a vila de novo, com as casas inteiras. O sol ocupa quase o papel todo.)")
        }
    }
}
