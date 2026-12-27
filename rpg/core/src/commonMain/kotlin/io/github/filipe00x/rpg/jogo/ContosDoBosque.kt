package io.github.filipe00x.rpg.jogo

import io.github.filipe00x.rpg.combate.Especie.ARANHICO
import io.github.filipe00x.rpg.combate.Especie.BUFAMOFO
import io.github.filipe00x.rpg.combate.Especie.CERVO_NEGRO
import io.github.filipe00x.rpg.combate.Especie.LOBO_SOMBRIO
import io.github.filipe00x.rpg.combate.Especie.TECELA
import io.github.filipe00x.rpg.combate.Especie.TOCO_RAIVOSO
import io.github.filipe00x.rpg.combate.Especie.VAGEM_CUSPIDEIRA
import io.github.filipe00x.rpg.historia.Personagem.CARVALHA
import io.github.filipe00x.rpg.historia.Personagem.HISA
import io.github.filipe00x.rpg.historia.Personagem.KODA
import io.github.filipe00x.rpg.historia.Personagem.MIO
import io.github.filipe00x.rpg.historia.Personagem.NARRADOR
import io.github.filipe00x.rpg.historia.Personagem.RIKU
import io.github.filipe00x.rpg.historia.Personagem.SHIHO
import io.github.filipe00x.rpg.mundo.NinhoDaTecela
import io.github.filipe00x.rpg.mundo.Regiao

/**
 * O que há para fazer no Bosque dos Sussurros: as crianças da aldeia somem à noite, atrás de vagalumes dourados.
 * As missões seguem o rastro delas, da beira da estrada até o ninho da Tecelã.
 */
internal object ContosDoBosque {
    val contos: Contos = contos(Regiao.BOSQUE_DOS_SUSSURROS, "bosque") {
        missao("lobos", "Lobos sem sombra", 34) {
            descricao = "Três lobos rondam o curtume. A lua bate neles e não faz sombra."
            quem = HISA
            lugar = "a toca da Trilha dos Lobos"
            ouro = 60
            luta(10.5f, 26.5f, -1f, 0.35f, LOBO_SOMBRIO, LOBO_SOMBRIO, LOBO_SOMBRIO)
            pedido {
                HISA diz "Você caça? Então escuta. Três lobos rondam o meu curtume toda noite. Até aí, normal."
                HISA diz "Só que a lua bate neles e não faz sombra. Couro sem sombra eu não compro. Eu tenho é medo."
            }
            lembrete { HISA diz "A trilha deles começa ao sul da estrada, perto da entrada do bosque. Olha pro chão, não pro bicho." }
            parada(7, 19, "Siga as pegadas na Trilha dos Lobos.") {
                NARRADOR diz "As pegadas vão até uma pedra e param. Do outro lado dela, continuam. Como se a pedra não estivesse ali."
            }
            chegada {
                NARRADOR diz "Três lobos comem em silêncio. O sol passa entre as folhas, passa por eles e chega inteiro ao chão."
            }
            fim {
                HISA diz "Sumiram quando caíram? Nem pelo, nem osso? ...Então não eram lobos. Eram o que sobrou deles."
                HISA diz "Toma. É do meu bolso, não do de nobre nenhum. E dorme de porta fechada."
            }
        }
        missao("machado", "O machado que foi embora", 40) {
            descricao = "O Seu Koda cravou o machado do pai num toco. O toco saiu andando."
            quem = KODA
            lugar = "a Clareira dos Cogumelos"
            ouro = 70
            luta(48.5f, 8.5f, 1f, -0.4f, TOCO_RAIVOSO, BUFAMOFO, TOCO_RAIVOSO, dormindo = setOf(TOCO_RAIVOSO))
            pedido {
                KODA diz "Eu não perdi o meu machado. Ele foi embora. Cravei num toco, virei as costas, e o toco saiu andando."
                KODA diz "Pode rir. Era o machado do meu pai. No cabo tem a marca da mão dele. Traz de volta?"
            }
            lembrete { KODA diz "O toco foi pro nordeste, pros lados dos cogumelos. Vai batendo o pé, que ele responde." }
            parada(45, 13, "Siga os sulcos no caminho dos cogumelos.") {
                NARRADOR diz "Sulcos fundos na terra, de raiz arrastada. Alguma coisa passou por aqui sem ter pé."
            }
            chegada {
                NARRADOR diz "O machado está lá, cravado num toco. O toco se vira devagar. Ele tem cara, e não é boa."
            }
            fim {
                KODA diz "É ele! Olha aqui a marca da mão do velho. ...Cabe direitinho na minha. Nunca tinha reparado."
                KODA diz "Sabe o que é pior? Acho que o toco só queria que alguém tirasse o machado dele."
            }
        }
        missao("sopa", "Três febres, três cogumelos", 45) {
            descricao = "A Dona Shiho precisa de três cogumelos-lua. Eles só crescem onde alguma coisa grande dorme."
            quem = SHIHO
            lugar = "o fundo da Clareira dos Cogumelos"
            pocoes = 2
            depoisDe("machado")
            luta(52.5f, 9.5f, 0.2f, -1f, BUFAMOFO, BUFAMOFO, VAGEM_CUSPIDEIRA, dormindo = setOf(BUFAMOFO))
            tocaia(2)
            pedido {
                SHIHO diz "Tenho três doentes e metade de um remédio. A outra metade brilha no escuro."
                SHIHO diz "Preciso de três cogumelos-lua, da Clareira. Colhe com calma: eles sentem pressa."
            }
            lembrete { SHIHO diz "Três cogumelos-lua, no nordeste. Com calma, hein? Doente espera. Cogumelo assustado, não." }
            parada(48, 8, "Colha o primeiro cogumelo-lua, na Clareira.") {
                NARRADOR diz "Um. Ele se apaga quando você toca e acende de novo na sua mão."
            }
            parada(52, 5, "Colha o segundo cogumelo-lua, mais para o fundo.") {
                NARRADOR diz "Dois. Este está quente, como uma testa com febre."
            }
            parada(56, 11, "Colha o último cogumelo-lua, perto da mata.") {
                NARRADOR diz "Três. Atrás de você, alguma coisa grande respira fundo. Todos os outros cogumelos se apagam."
            }
            chegada {
                NARRADOR diz "O que parecia um morro se levanta. Tem chapéu, tem sono interrompido e não veio sozinho."
            }
            fim {
                SHIHO diz "Perfeitos! E você voltou com todos os dedos, que é mais do que eu esperava."
                SHIHO diz "A primeira tigela já foi. A febre baixou antes de a sopa esfriar. Leva estes vidros."
            }
        }
        missao("santuario", "Os olhos riscados", 49) {
            descricao = "Um devoto paga para saber quem riscou os olhos da Senhora, no santuário velho."
            lugar = "o Santuário Esquecido"
            luta(31.5f, 6.5f, 1f, 0.2f, ARANHICO, CERVO_NEGRO, ARANHICO, ARANHICO)
            tocaia()
            pedido {
                NARRADOR diz "\"Riscaram os olhos da Senhora, no santuário ao norte. Pago a quem achar o culpado. Ass.: um devoto.\""
            }
            chegada {
                NARRADOR diz "Os cortes são velhos e fundos, de faca. Embaixo deles alguém escreveu: ELA VÊ POR AQUI."
                NARRADOR diz "Um galho estala. Um cervo de galhada negra abaixa a cabeça, com um pano de reza preso nos chifres."
            }
            fim {
                NARRADOR diz "No pano de reza há um nome bordado: Koji. E, atrás da estátua, a marca de uma fogueira de 45 anos."
                NARRADOR diz "Ninguém apareceu para pagar. O dinheiro estava no degrau, em moedas novas, sem uma pegada em volta."
            }
        }
        missao("sandalia", "A sandália", 53) {
            descricao = "Riku seguiu uns vagalumes dourados e não voltou. Mio viu tudo e não contou para ninguém."
            quem = MIO
            lugar = "o Charco das Vagens"
            ouro = 80
            luta(28.5f, 35.5f, 0.4f, 1f, VAGEM_CUSPIDEIRA, VAGEM_CUSPIDEIRA, BUFAMOFO, VAGEM_CUSPIDEIRA)
            pedido {
                MIO diz "Riku dorme na cama do lado da minha. Dormia. Uns vagalumes dourados entraram pela janela."
                MIO diz "Eu fingi que tava dormindo. Riku foi atrás deles. Eu não contei pra ninguém até hoje."
                MIO diz "Eles foram pro charco. Você procura? Eu não consigo. Eu já tentei três vezes."
            }
            lembrete { MIO diz "O charco é pro sul, depois da fogueira. Se achar Riku, diz que eu não tô com raiva." }
            parada(29, 27, "Procure o rastro de Riku no caminho do charco.") {
                NARRADOR diz "Pegadas pequenas na lama. Um pé calçado e o outro descalço. Elas não correm. Elas passeiam."
            }
            parada(28, 32, "Siga as pegadas até a beira do charco.") {
                NARRADOR diz "Uma sandália, com um nó torto na tira. Em volta dela, a lama secou, lisa como vidro."
            }
            chegada {
                NARRADOR diz "As vagens do charco se abrem ao mesmo tempo, como quem espirra. Elas estavam esperando visita."
            }
            fim {
                MIO diz "É essa. O nó fui eu que dei. Eu sempre dou errado."
                MIO diz "Então Riku passou por lá andando. Andando é bom, né? Andando é vivo."
            }
        }
        missao("carroca", "O couro que não chegou", 58) {
            descricao = "Uma carroça de couro saiu para Valcoroa há dez dias. Não chegou."
            quem = HISA
            lugar = "a Mata Funda"
            ouro = 110
            depoisDe("lobos")
            luta(51.5f, 17.5f, 1f, -0.3f, ARANHICO, TOCO_RAIVOSO, ARANHICO, TOCO_RAIVOSO)
            pedido {
                HISA diz "Mandei couro pra Valcoroa faz dez dias. O dinheiro não veio, e o carroceiro também não."
                HISA diz "O couro eu perdoo. O carroceiro tem duas filhas. Procura por ele na estrada do leste?"
            }
            lembrete { HISA diz "A carroça saiu pela estrada do leste. Procura a marca das rodas, na Mata Funda." }
            parada(46, 19, "Procure as marcas da carroça na estrada do leste.") {
                NARRADOR diz "As marcas das rodas saem da estrada, retas, sem casco de cavalo. Alguém puxou a carroça por um fio."
            }
            chegada {
                NARRADOR diz "A carroça está pendurada entre dois pinheiros, embrulhada em seda. Dentro, alguém ronca. Em cima, alguém anda."
            }
            fim {
                HISA diz "Chegou aqui dormindo, com o meu couro de travesseiro! As filhas não largam mais a perna dele."
                HISA diz "A sua parte eu tiro do pagamento. E tiro com gosto, coisa que eu nunca disse na vida."
            }
        }
        missao("vagalumes", "Ouro que chama", 64) {
            descricao = "A Vovó Carvalha pede que alguém siga um vagalume dourado. Com os olhos, não com os pés."
            quem = CARVALHA
            lugar = "a beira do Reino das Teias"
            pocoes = 2
            ouro = 60
            depoisDe("sandalia")
            luta(47.5f, 30.5f, 1f, 0.4f, ARANHICO, CERVO_NEGRO, ARANHICO, BUFAMOFO, ARANHICO)
            tocaia(0, 1, 2, 4)
            pedido {
                CARVALHA diz "Vagalume... é verde. Sempre... foi... verde. Esses... são de ouro. Eles não... piscam. Eles... chamam."
                CARVALHA diz "Siga um. Com os... olhos. Não... com o coração. E me conte... aonde... ele leva."
            }
            lembrete { CARVALHA diz "Na Mata... Funda. Quando... o sol... cansa. Siga... a luz... de ouro." }
            parada(52, 21, "Procure uma luz dourada na Mata Funda.") {
                NARRADOR diz "Uma luz dourada pousa num tronco, espera você chegar perto e voa até o seguinte. Espera de novo."
            }
            parada(47, 27, "Siga a luz dourada para o sul.") {
                NARRADOR diz "Em cada tronco há marcas de mão, na altura de uma criança. São dezenas. Todas do mesmo lado."
            }
            chegada {
                NARRADOR diz "A luz pousa num fio e some. O fio treme. Lá em cima, a copa inteira começa a descer."
            }
            fim {
                CARVALHA diz "Um vagalume... não sabe... o nome... de uma criança. Esses... sabiam."
                CARVALHA diz "Quem... sabe? Só quem... escuta... as rezas... delas. Pense... nisso. Devagar... como eu."
            }
        }
        principal("tecela", "Os fios da Tecelã") {
            descricao = "As crianças da aldeia estão no ninho da Tecelã de Sombras, no sudeste do bosque."
            quem = SHIHO
            lugar = "o Ninho da Tecelã"
            noMapa = NinhoDaTecela.ID
            ouro = 150
            depoisDe("vagalumes")
            luta(NinhoDaTecela.HEROI_NA_ARENA.first, NinhoDaTecela.HEROI_NA_ARENA.second, 0f, -1f, ARANHICO, TECELA, ARANHICO, ARANHICO)
            tocaia()
            pedido {
                SHIHO diz "Sete crianças em um mês. A aldeia dorme de janela pregada, e elas somem do mesmo jeito."
                SHIHO diz "O ninho fica no sudeste, onde a mata embranquece de teia. Ninguém daqui voltou de lá."
            }
            lembrete { SHIHO diz "Siga as teias, no sudeste. Eu deixo sete tigelas na mesa. Não me faça guardar nenhuma." }
            chegada {
                NARRADOR diz "Sete casulos pequenos, em fila. Em volta de cada um, um vagalume dourado, parado, como quem vigia."
                NARRADOR diz "O teto se mexe. Ela é a sombra inteira da câmara, e a sombra tem oito pernas."
            }
            fim {
                SHIHO diz "Sete tigelas vazias! E duas pediram mais. Não me olha assim, é a fumaça da panela."
            }
        }

        // ---- Os bandos --------------------------------------------------------------------------------------
        bando("lobos", "Lobos sombrios", listOf(LOBO_SOMBRIO, LOBO_SOMBRIO), listOf("Trilha dos Lobos", "Mata Funda"))
        bando("matilha", "Uma matilha", listOf(LOBO_SOMBRIO, LOBO_SOMBRIO, LOBO_SOMBRIO), listOf("Trilha dos Lobos"), aPartirDe = 36, peso = 0.6f)
        bando("aranhicos", "Aranhiços da copa", listOf(ARANHICO, ARANHICO, ARANHICO, ARANHICO), listOf("Mata Funda", "Reino das Teias", "Santuário Esquecido", "Despensa"))
        bando("tocos", "Tocos raivosos", listOf(TOCO_RAIVOSO, TOCO_RAIVOSO), listOf("Clareira dos Cogumelos", "Mata Funda", "Poço dos Ecos"))
        bando("vagens", "Vagens cuspideiras", listOf(VAGEM_CUSPIDEIRA, VAGEM_CUSPIDEIRA, VAGEM_CUSPIDEIRA), listOf("Charco das Vagens"))
        bando("mofo", "Bufamofos", listOf(BUFAMOFO, ARANHICO, BUFAMOFO), listOf("Clareira dos Cogumelos", "Charco das Vagens", "Poço dos Ecos"), dormindo = setOf(BUFAMOFO))
        bando("cervo", "Cervos de galhada negra", listOf(CERVO_NEGRO, ARANHICO, CERVO_NEGRO), listOf("Santuário Esquecido", "Mata Funda"), aPartirDe = 44, peso = 0.5f)
        bando("fios", "O que vive nas teias", listOf(ARANHICO, ARANHICO, BUFAMOFO, ARANHICO), listOf("Reino das Teias", "Despensa", "Câmara dos Fios"), dormindo = setOf(BUFAMOFO))

        // ---- O dia a dia ------------------------------------------------------------------------------------
        prosa(HISA) {
            antes("Couro bom é couro de quem trabalha. Nobre usa veludo e chora quando chove.")
            antes("A minha porta tem três trancas. Lobo não abre tranca. Vagalume, eu já não sei.")
            antes("Quer couro barato? Compra em Valcoroa. Quer couro que dure? Senta aí e espera.")
            depois("Dormi de janela aberta ontem. Acordei com frio e feliz.")
            depois("Se passar em Valcoroa, diz pro Bizen que decreto não costura.")
        }
        prosa(KODA) {
            antes("Peço licença pra árvore antes de cortar. Aqui, às vezes, ela responde que não.")
            antes("Meu pai dizia: machado se afia de manhã, língua se afia de noite.")
            antes("De noite a mata fala com voz de gente. Eu respondo boa noite. Nunca se sabe.")
            depois("Fiz sete camas novas. Com grade. As mães pediram a grade. Eu também.")
            depois("Uma galinha dormiu no meu telhado e foi embora sem pagar. Tinha cara de quem conhece o mundo.")
        }
        prosa(SHIHO) {
            antes("Cogumelo azul cura febre. O vermelho cura saudade. O roxo cura tudo, de uma vez só.")
            antes("Você tem cara de quem não toma remédio. Eu conheço o tipo. Eu enterro o tipo.")
            antes("Vieram rezar aqui por essas crianças. Rezaram com o nome de cada uma. E sumiu mais uma.")
            depois("Elas comem por dois e falam por quatro. É o melhor barulho que eu já ouvi.")
            depois("Riku tem febre de contar história. Pra essa eu não faço remédio.")
        }
        prosa(MIO) {
            antes("Vagalume de verdade é verde. Eu sei porque eu contei.", "Os outros eu não consegui contar. Eles não deixavam.")
            antes("Você tem espada de verdade? Pesa? Posso não segurar e só olhar?")
            depois("Riku ronca agora. Antes não roncava. Eu gosto.")
            depois("A gente dorme com a janela fechada e a mão dada. Só por enquanto.")
        }
        prosa(RIKU) {
            antes("A aranha não deixava a gente ter frio. Eu acho que ela também tava presa lá.")
            depois("A aranha não deixava a gente ter frio. Eu acho que ela também tava presa lá.")
            depois("O vagalume sabia o meu nome. O de verdade, que só a mãe usa quando briga.")
        }
        prosa(CARVALHA) {
            antes("Volte... sempre... que quiser. Eu... não... vou... a lugar... nenhum.")
            antes("O rapaz... do lenço... prometeu... voltar. Todos... prometem. Eu... guardo... as promessas.")
            antes("As raízes... ouvem... tudo. Lá no fundo... tem uma escada... que sobe. Estranho... não é?")
            depois("O bosque... está... mais leve. Obrigada. Agora... me deixe... dormir... uns dez anos.")
            depois("Ela... tecia... porque mandavam. Quem... mandava... ainda... tece.")
        }
    }
}
