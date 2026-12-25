package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie.ARMADURA_ERRANTE
import io.github.filipe00x.rpg.combate.Especie.BARAO
import io.github.filipe00x.rpg.combate.Especie.BESTEIRO_DE_LATA
import io.github.filipe00x.rpg.combate.Especie.CAO_INFERNAL
import io.github.filipe00x.rpg.combate.Especie.CAVALEIRO_SOMBRIO
import io.github.filipe00x.rpg.combate.Especie.ELMO_SALTADOR
import io.github.filipe00x.rpg.combate.Especie.GARGULA
import io.github.filipe00x.rpg.historia.Personagem.BIZEN
import io.github.filipe00x.rpg.historia.Personagem.DAIGO
import io.github.filipe00x.rpg.historia.Personagem.ENSO
import io.github.filipe00x.rpg.historia.Personagem.HIDEMARO
import io.github.filipe00x.rpg.historia.Personagem.JUN
import io.github.filipe00x.rpg.historia.Personagem.KIKU
import io.github.filipe00x.rpg.historia.Personagem.LEONEL
import io.github.filipe00x.rpg.historia.Personagem.LOURENCO
import io.github.filipe00x.rpg.historia.Personagem.NARRADOR
import io.github.filipe00x.rpg.historia.Personagem.NORI
import io.github.filipe00x.rpg.historia.Personagem.RAIKA
import io.github.filipe00x.rpg.historia.Personagem.TITA
import io.github.filipe00x.rpg.mundo.ForteDeFerrugem
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * O que há para fazer na Estrada Real: em Valcoroa, as armaduras vazias saíram andando. Elas roubam ferro das
 * caravanas, fazem fila, cobram pedágio e obedecem a alguém. As missões seguem o ferro, da estrada até o Forte de
 * Ferrugem, e no caminho a cidade conta, sem querer, o que faz com os heróis dela.
 */
internal object ContosDaEstrada {
    val contos: Contos = contos(Regiao.ESTRADA_REAL, "estrada") {
        missao("pedagio", "Pedágio", 79) {
            descricao = "Alguém de armadura cobra pedágio na estrada. Valcoroa não tem pedágio."
            quem = DAIGO
            lugar = "a estrada do outro lado do rio"
            ouro = 110
            luta(14.5f, 33.5f, 1f, 0f, ARMADURA_ERRANTE, ELMO_SALTADOR, BESTEIRO_DE_LATA)
            pedido {
                DAIGO diz "Você veio pela estrada do oeste? Então me diz uma coisa: cobraram pedágio de você lá?"
                DAIGO diz "Porque a gente não tem pedágio. E tem alguém de armadura cobrando, com a nossa bandeira."
            }
            lembrete { DAIGO diz "Fica do lado de lá do rio, depois da ponte de pedra. Não paga. É uma ordem. É um pedido." }
            parada(20, 33, "Leia a tábua nova, depois da ponte de pedra.") {
                NARRADOR diz "'Pedágio: uma peça de ferro por pessoa.' A letra é torta, como a de quem nunca teve dedos."
            }
            chegada {
                NARRADOR diz "Uma armadura enferrujada ergue a mão no meio da estrada. Dentro da luva não tem mão nenhuma."
            }
            fim {
                DAIGO diz "Vazia? Do elmo até a bota? Eu servi com gente assim, mas costumava ser modo de dizer."
                DAIGO diz "Tranquei o elmo numa cela. Ele não reclamou. É isso que me preocupa."
            }
        }
        missao("decreto", "Por decreto, devolvam", 86) {
            descricao = "Trinta armaduras saíram andando da oficina do Mestre Bizen. Em fila."
            quem = BIZEN
            lugar = "a clareira do Bosque de Outono"
            ouro = 130
            luta(9.5f, 16.5f, 1f, -0.3f, ARMADURA_ERRANTE, ARMADURA_ERRANTE, ARMADURA_ERRANTE)
            pedido {
                BIZEN diz "Por decreto real, eu fui roubado! Trinta armaduras! Tranquei a oficina, e de manhã, nada!"
                BIZEN diz "E a porta foi arrombada por dentro. Elas saíram andando, em fila. Em fila! Por decreto, me ajude."
            }
            lembrete { BIZEN diz "As marcas de bota vão para o Bosque de Outono, a noroeste. Por decreto, traga as peças inteiras." }
            parada(11, 26, "Siga as marcas de bota no Bosque de Outono.") {
                NARRADOR diz "Marcas de bota, duas a duas, no mesmo passo. Nenhuma é funda. Quem passou por aqui não pesa nada."
            }
            chegada {
                NARRADOR diz "As armaduras marcham em volta de uma árvore. Direita, esquerda. Não tem ninguém mandando."
            }
            fim {
                BIZEN diz "Sabe de que ferro elas eram? Do sino velho do Grande Templo. O Hierofante me vendeu barato."
                BIZEN diz "Por decreto, eu não disse isso. Por decreto, tome aqui o seu dinheiro."
            }
        }
        missao("carroca", "Quem chora na carroça?", 90) {
            descricao = "Uma carroça tombou na curva do sul. De noite, alguém chora lá dentro."
            lugar = "a Curva da Carroça"
            ouro = 150
            luta(11.5f, 43.5f, 1f, 0.25f, ELMO_SALTADOR, ARMADURA_ERRANTE, BESTEIRO_DE_LATA, ELMO_SALTADOR)
            tocaia(0, 2, 3)
            pedido {
                NARRADOR diz "\"A minha carroça tombou na curva, ao sul da estrada. De noite, alguém chora lá dentro. Eu não olhei.\""
                NARRADOR diz "\"Pago bem para quem olhar. Ass.: um carroceiro que corre muito.\""
            }
            parada(13, 36, "Procure pistas na trilha da curva, ao sul da estrada.") {
                NARRADOR diz "Penas brancas, uma atrás da outra. Você conhece a dona delas. E ela não anda: desfila."
            }
            chegada {
                NARRADOR diz "Na boleia, uma armadura faz carinho numa galinha com a luva vazia. A Rainha deixa. Ela nunca deixa."
                NARRADOR diz "O choro é o vento, passando por dentro do ferro. As outras armaduras ouvem e vêm buscar a irmã."
            }
            fim {
                NARRADOR diz "Quando a poeira baixou, a Rainha ficou um minuto do lado da armadura caída. Depois foi para o norte."
                NARRADOR diz "No quadro, um saquinho de moedas e um bilhete: 'Era só o vento, né? Diz que era o vento.'"
            }
        }
        missao("nota", "A nota que falta", 94) {
            descricao = "O Frei Lourenço quer saber o que diz a última lápide do cemitério."
            quem = LOURENCO
            lugar = "o Cemitério dos Cavaleiros"
            ouro = 160
            luta(74.5f, 15.5f, 0f, -1f, GARGULA, CAVALEIRO_SOMBRIO, CAVALEIRO_SOMBRIO, GARGULA, dormindo = setOf(GARGULA))
            tocaia(1, 2)
            pedido {
                LOURENCO diz "Um herói está enterrado no Cemitério dos Cavaleiros. É o que diz a nota 212. Só que ele 'subiu aos céus'."
                LOURENCO diz "Ou a nota mente, ou o céu mente. Leia a lápide para mim? Eu iria, mas tenho medo de sol."
            }
            lembrete { LOURENCO diz "O cemitério fica a leste dos muros, depois da muralha velha. A lápide é a do fundo. Leve um lápis!" }
            parada(70, 22, "Leia as lápides grandes, na entrada do cemitério.") {
                NARRADOR diz "Três heróis, lado a lado. Alguém lixou os nomes até a pedra ficar lisa. Dá para sentir as letras com o dedo."
            }
            chegada {
                NARRADOR diz "'Vazio. Ele subiu aos céus.' E embaixo, riscado com um prego: 'mentira'."
                NARRADOR diz "Atrás de você, o ferro range. Alguém guarda este lugar para que ninguém leia."
            }
            fim {
                LOURENCO diz "'Mentira'? Com um prego? Que fonte maravilhosa! Vai para o rodapé. Em letra bem miúda."
                LOURENCO diz "E não conte ao Hierofante. Ele acha que eu estou copiando receitas de bolo."
            }
        }
        missao("farinha", "A farinha da Casa do Beco", 101) {
            descricao = "A carroça da farinha foi saqueada na Ponte Velha. Levaram até as panelas."
            quem = NORI
            lugar = "a cabeceira da Ponte Velha"
            ouro = 90
            pocoes = 3
            luta(35.5f, 45.5f, 1f, 0f, ARMADURA_ERRANTE, BESTEIRO_DE_LATA, ARMADURA_ERRANTE, ELMO_SALTADOR)
            pedido {
                NORI diz "São onze crianças, e hoje não tem pão. A carroça da farinha não passou da Ponte Velha."
                NORI diz "Levaram as rodas, os pregos e as panelas. A farinha, largaram no chão. Quem rouba panela de órfão?"
            }
            lembrete { NORI diz "A Ponte Velha fica ao sul, onde a trilha encontra o rio. Se achar uma panela sem tampa, é nossa." }
            parada(45, 42, "Siga a trilha do sul, na direção da Ponte Velha.") {
                NARRADOR diz "Um rastro branco de farinha, com marcas de bota dos dois lados. Nenhuma pisou no branco."
            }
            chegada {
                NARRADOR diz "As armaduras vestem as panelas: uma é joelho, outra é ombro. Um funil virou nariz. Elas parecem felizes."
            }
            fim {
                NORI diz "Chegou a farinha! Todo mundo para a cozinha! Você também. Quem traz farinha come primeiro."
                NORI diz "Todo mês alguém deixa moedas na nossa janela, 'para o telhado da cozinha'. Nunca vi quem é. Só ouço o pulo."
            }
        }
        missao("contrato", "Contrato sem assinatura", 109) {
            descricao = "Três aventureiros foram atrás de um contrato. Voltaram três armaduras."
            quem = RAIKA
            lugar = "o acampamento da Muralha Velha"
            ouro = 200
            luta(76.5f, 36.5f, 1f, 0.05f, ARMADURA_ERRANTE, ARMADURA_ERRANTE, ARMADURA_ERRANTE, dormindo = setOf(ARMADURA_ERRANTE))
            pedido {
                RAIKA diz "Três dos meus pegaram um contrato sem assinatura. Eu mandei não pegar. Eles foram."
                RAIKA diz "Ontem, três armaduras vieram até a minha porta, bateram e caíram. Eram as deles. Vazias."
            }
            lembrete { RAIKA diz "Eles acamparam na Muralha Velha, a leste. Traz os três. Se não der, traz um motivo." }
            parada(69, 34, "Leia o papel preso na lança, na estrada do leste.") {
                NARRADOR diz "'Procura-se: corpo para armadura. Paga-se com descanso.' No lugar da assinatura, um dedo de ferrugem."
            }
            chegada {
                NARRADOR diz "Três camas e três pratos. Nenhuma pegada saindo. O ferro largado no chão se levanta e calça as luvas."
            }
            fim {
                RAIKA diz "Os três apareceram hoje no palheiro do estábulo. Vivos, de ceroula, sem lembrar de nada."
                RAIKA diz "Quem fez isso não quer gente. Quer uma forma para o ferro. Toma. E lê tudo antes de assinar."
            }
        }
        missao("capitao", "A armadura do capitão", 117) {
            descricao = "A armadura do Capitão Mamoru desceu do pedestal e saiu do castelo."
            quem = HIDEMARO
            lugar = "o portão da Muralha Velha"
            ouro = 260
            luta(73f, 32.5f, 0f, -1f, ARMADURA_ERRANTE, CAVALEIRO_SOMBRIO, ARMADURA_ERRANTE)
            tocaia(0, 2)
            pedido {
                HIDEMARO diz "A armadura do Capitão Mamoru ficava naquele pedestal. Ontem ela desceu. Eu olhei. Ela me olhou."
                HIDEMARO diz "Ele sumiu há quarenta e cinco anos. O Hierofante diz que tudo vai bem. Você vai lá ver se vai bem?"
            }
            lembrete { HIDEMARO diz "Ela foi para o portão velho, a leste. Seja gentil. Ela sempre foi gentil comigo." }
            parada(77, 28, "Procure o rastro da armadura junto da Muralha Velha.") {
                NARRADOR diz "Alguém deixou flores ao pé do muro. As marcas de bota dão a volta nelas, com cuidado, uma por uma."
            }
            chegada {
                NARRADOR diz "A armadura do capitão guarda o portão caído, de lança em pé, como quem nunca foi dispensado."
                NARRADOR diz "Duas outras saem de trás do muro. Essas não vieram guardar nada."
            }
            fim {
                HIDEMARO diz "Ela se ajoelhou para o castelo? E só depois desmontou? ...Era assim que ele me dava boa noite."
                HIDEMARO diz "Eu tinha nove anos. Ele me ensinou a não ter medo. Eu desaprendi. Tome. Por favor."
            }
        }
        missao("livro", "Não abra", 126) {
            descricao = "Roubaram um livro do templo. O Hierofante o quer de volta, fechado."
            quem = ENSO
            lugar = "a pilha de elmos do Ferro-Velho"
            ouro = 320
            luta(53.5f, 47.5f, 1f, 0f, BESTEIRO_DE_LATA, ELMO_SALTADOR, ELMO_SALTADOR, ARMADURA_ERRANTE)
            pedido {
                ENSO diz "Roubaram um livro do templo. Capa preta, fecho de ouro. Traga fechado, {meu filho|minha filha}."
                ENSO diz "Não é que você não possa abrir. É que você não precisa. A diferença é pequena, e chama-se fé."
            }
            lembrete { ENSO diz "As armaduras levaram tudo o que brilha para o Ferro-Velho, a sudeste. Esse livro brilha um pouco." }
            parada(58, 41, "Siga o que brilha, na trilha do Ferro-Velho.") {
                NARRADOR diz "Um rastro de coisas que brilham: colheres, medalhas, um dente de ouro. Tudo na direção da sucata."
            }
            chegada {
                NARRADOR diz "O livro está no alto de uma pilha de elmos. Na capa, risquinhos em grupos de cinco. São quarenta."
                NARRADOR diz "E, no fim da última fila, um espaço em branco, do tamanho de mais um."
            }
            fim {
                ENSO diz "Fechado. Muito bem. Você olhou a capa? Não faz mal. São só contas antigas da casa."
                ENSO diz "A Senhora gosta de quem obedece. Tome. É pela sua discrição."
            }
        }
        principal("barao", "O Barão de Ferrugem") {
            descricao = "No forte do Ferro-Velho, uma armadura feita de mil quer um corpo. O Barão."
            quem = RAIKA
            lugar = "o Forte de Ferrugem"
            noMapa = ForteDeFerrugem.ID
            ouro = 400
            depoisDe("contrato")
            luta(ForteDeFerrugem.HEROI_NA_ARENA.first, ForteDeFerrugem.HEROI_NA_ARENA.second, 0f, -1f, ELMO_SALTADOR, BARAO, BESTEIRO_DE_LATA)
            pedido {
                RAIKA diz "Já sei quem manda nelas. No Ferro-Velho tem um forte, e nele uma armadura feita com pedaço de todo mundo."
                RAIKA diz "Chamam de Barão. Ele junta ferro porque quer um corpo. Enquanto ele mandar, nenhuma caravana passa."
            }
            lembrete { RAIKA diz "O forte fica no Ferro-Velho, a sudeste. Leva poção. E não deixa ninguém lá dentro pegar o seu elmo." }
            chegada {
                NARRADOR diz "No trono de sucata, uma armadura feita de mil: uma ombreira daqui, um joelho dali, uma coroa de garfos."
                NARRADOR diz "Ela levanta a viseira para te ver melhor. Não tem ninguém lá dentro. E esse ninguém se levanta."
            }
            fim {
                RAIKA diz "Caiu tudo de uma vez? Até o elmo do Daigo, na cela? Então acabou. O bar é por minha conta. Uma rodada."
            }
        }

        // ---- Os bandos --------------------------------------------------------------------------------------
        bando("patrulha", "Patrulha vazia", listOf(ARMADURA_ERRANTE, ELMO_SALTADOR, ARMADURA_ERRANTE), listOf("Estrada do Oeste", "Ponte Velha", "Muralha Velha"))
        bando("elmos", "Elmos saltadores", listOf(ELMO_SALTADOR, ELMO_SALTADOR, ELMO_SALTADOR, ELMO_SALTADOR), listOf("Estrada do Oeste", "Bosque de Outono", "Curva da Carroça", "Oficina"))
        bando("caes", "Cães infernais", listOf(CAO_INFERNAL, CAO_INFERNAL), listOf("Bosque de Outono", "Curva da Carroça"))
        bando("matilha", "Uma matilha de brasa", listOf(CAO_INFERNAL, CAO_INFERNAL, CAO_INFERNAL), listOf("Curva da Carroça", "Muralha Velha"), aPartirDe = 84, peso = 0.6f)
        bando("cemiterio", "Guarda do cemitério", listOf(CAVALEIRO_SOMBRIO, GARGULA, GARGULA), listOf("Cemitério dos Cavaleiros"), dormindo = setOf(CAVALEIRO_SOMBRIO, GARGULA))
        bando("gargulas", "Gárgulas do muro", listOf(GARGULA, GARGULA, GARGULA), listOf("Cemitério dos Cavaleiros", "Muralha Velha"), aPartirDe = 92)
        bando("saque", "Saqueadores de lata", listOf(BESTEIRO_DE_LATA, ARMADURA_ERRANTE, ELMO_SALTADOR), listOf("Ponte Velha", "Ferro-Velho"))
        bando("sucata", "Ferro com fome", listOf(ARMADURA_ERRANTE, ARMADURA_ERRANTE, BESTEIRO_DE_LATA), listOf("Ferro-Velho", "Oficina", "Depósito"))
        bando("sombrio", "Cavaleiro sombrio", listOf(CAVALEIRO_SOMBRIO, BESTEIRO_DE_LATA), listOf("Muralha Velha", "Ferro-Velho", "Depósito"), aPartirDe = 112, peso = 0.5f)

        // ---- O dia a dia ------------------------------------------------------------------------------------
        prosa(DAIGO) {
            antes("Pode entrar. Limpa a bota. A cidade tá em guerra, mas o chão não tem culpa.")
            antes("Vinte anos neste portão. Já vi rei entrar, santo entrar e galinha entrar. Só a galinha me cumprimentou.")
            antes("O capitão de antigamente fazia a ronda a pé, toda noite. Mamoru. Meu pai batia continência até dormindo.")
            depois("O portão segurou. A cidade queimou por cima dele. Da próxima vez, eu peço um portão no céu.")
            depois("Ele passou voando por cima de mim. O Rei Demônio. E olhou para o portão como quem já guardou um.")
        }
        prosa(BIZEN) {
            antes("Por decreto real, este machado é excelente. Por decreto real, o preço também.")
            antes("A Hisa mandou dizer que decreto não costura? Por decreto, ela tem razão. Não conte que eu disse.")
            antes("Eu visto três reis e quarenta cavaleiros. Nenhum paga em dia. Por isso, você paga adiantado.")
            depois("Metade da oficina queimou. Por decreto, a outra metade agora se chama 'oficina nova'.")
            depois("Voltei a fazer armadura com ferro de arado. Fica feia. Mas não anda sozinha.")
        }
        prosa(NORI) {
            antes("Onze crianças e uma goteira. Se você sabe consertar telhado, a porta tá aberta.")
            antes("Quem fundou esta casa foi um ladrão, sabia? Zenji. Um dia ele seguiu um herói e nunca mais voltou.")
            antes("A menor quer ser ladra. Eu digo que ladrão bom não aparece. Ela diz que por isso eu não conheço nenhum.")
            depois("O fogo parou na nossa porta. Juro. Chegou, olhou, e deu a volta. Eu não sei explicar.")
            depois("Dormiram todos na cozinha, em volta da panela. Contei onze. Contei de novo só porque é bom.")
        }
        prosa(TITA) {
            antes("Roubei o seu botão. Toma de volta. Eu tô treinando.")
            antes("Ladrão de verdade anda pelo telhado. Eu sei porque de noite tem um que anda no nosso. Bem de levinho.")
            antes("Você é herói de verdade? Então fecha o olho. ...Não era nada. Pode abrir. Confere os bolsos.")
            depois("Eu vi o Rei Demônio! Ele tem chifre! E cara de sono. Ninguém me acredita na parte do sono.")
            depois("Roubei uma pena da asa dele. Mentira. Mas eu quase roubei.")
        }
        prosa(KIKU) {
            antes("Maçã! Pera! Fofoca! A fofoca é de graça, mas só pra quem leva a pera.")
            antes("Dizem que uma moça de capa roxa já levou a bolsa de meia cidade. Da minha banca, ela só leva maçã. E paga.")
            antes("Sabia que o rei dorme embaixo do trono? Eu sei porque eu vendo o travesseiro.")
            depois("Vendi mais água do que fruta esta semana. Queimou a banca do lado. Botei a minha no meio das duas.")
            depois("Dizem que o Rei Demônio chamou você pelo nome. Dizem, não. Eu tava embaixo da banca. Eu ouvi.")
        }
        prosa(JUN) {
            antes("Eu quase fui junto da última vez. Quase. Na próxima, eu vou. Quase com certeza.")
            antes("Treino aqui todo dia. O boneco já me venceu duas vezes, mas a segunda foi por pouco.")
            antes("O segredo é não ter medo. Eu ainda não sei o segredo. Eu só sei que é esse.")
            depois("Eu fui! No incêndio, eu fui! Carreguei três baldes e um gato. O gato não queria. Eu também não. Mas eu fui.")
            depois("Raika me deu uma missão de verdade: achar o dono do gato. Eu quase achei.")
        }
        prosa(RAIKA) {
            antes("Missão nova no quadro. E não, não paga em bênção.")
            antes("Perdi o olho num contrato de duas moedas. Por isso eu leio a letra miúda. Com o olho que sobrou.")
            antes("O Kazan é bom. Quando ele fala mal de você, é porque gostou. Quando elogia, corre.")
            depois("A Guilda ficou em pé. Metade do telhado não. Chove dentro, mas a cerveja rende.")
            depois("Contei os meus depois do fogo. Não faltou ninguém. Contei em voz alta, para ele ouvir de lá.")
        }
        prosa(LOURENCO) {
            antes("Já leu a minha última nota de rodapé? Tem quarenta páginas. É a melhor parte do livro.")
            antes("Falo com os livros, sim. O feio seria se eles respondessem e eu não ouvisse. Não é, querido? ...Ele concorda.")
            antes("Pus os óculos dentro de um livro sobre óculos. Agora preciso dos óculos para achar o livro.")
            depois("Tirei oitocentos livros do fogo. Li o título de cada um enquanto corria. Era uma questão de educação.")
            depois("O Rei Demônio leu a placa da fonte em voz alta. Em língua antiga. Sem errar uma vírgula. Isso me incomoda.")
        }
        prosa(ENSO) {
            antes("Fé é ordem, {meu filho|minha filha}. Quem tem fé não faz barulho.")
            antes("O mal existe para que a Senhora nos salve dele. É uma conta simples. Eu gosto de contas.")
            antes("Você reza? Reze em voz alta. Conte a ela para onde vai e com quem. Ela gosta de saber.")
            depois("A cidade queimou, e o templo não. Isso é um sinal. De quê, você decide. Mas decida certo.")
            depois("Dois Fiéis, e logo quatro. A Senhora conta com você. Ela conta com muita precisão.")
        }
        prosa(HIDEMARO) {
            antes("O Hierofante diz que tudo vai bem. Então tudo vai bem. Não vai? Vai. Claro que vai.")
            antes("Você viu alguém atrás de mim? Não? Olhou direito? Obrigado. Você é muito gentil.")
            antes("A coroa pesa. Todo rei diz isso, e eu achava que era poesia. É o pescoço, mesmo.")
            depois("Eu saí de baixo do trono! Depois que ele foi embora. Mas eu saí. Você contou isso para alguém? Conte.")
            depois("O Rei Demônio passou pelo meu trono e não sentou. Só passou a mão no encosto. Com pena. Pena de mim?")
        }
        prosa(LEONEL) {
            antes("O povo me aplaude porque precisa. É um serviço que eu presto. Você varreria a praça?")
            antes("Acordo antes do sol para rezar. Depois treino até ele se pôr. E a Senhora escolheu você. Que ela me explique.")
            antes("Este berrante só se toca quando tudo está perdido. Nunca toquei. Não pretendo dever isso a ninguém.")
        }
    }
}
