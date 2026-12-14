# Os chefes na luta

> Gerado a partir dos dados do jogo por `ferramentas/.../GerarChefes.kt`. Não edite à mão:
> mude os dados em `core/.../combate/LutasDeChefe.kt` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.

São 13 lutas: 8 Altos Demônios (o Leonel no lugar do Rhazor), 4 Arquidemônios e o Rei Demônio, com 77 golpes e 27 bônus. Os números são *sugestão*, para acertar depois de jogar.

## Como funciona

- **As fases.** Os Altos Demônios têm 2 fases; os Arquidemônios e o Rei, 3. Cada fase começa quando a vida do chefe cai até um ponto e traz golpes ou bônus novos, que ficam até o fim.
- **Os bônus.** O que o chefe tem de especial, a luta inteira ou a partir de uma fase.
- **Os golpes.** Antes de cada golpe, o chefe marca no chão a área que vai acertar, e a marca enche até o golpe sair. O dano é a parte da vida máxima do herói que um acerto tira, com o herói no nível do castelo. No relógio, a marca dura 25% a mais, porque a tela é pequena.
- **O ponto fraco.** Cada chefe tem um, que o terreno da sala ou o jeito de lutar dele deixa ver.
- **Os companheiros.** Nas lutas com chefe, eles lutam ao lado do herói (veja [HISTORIA.md](HISTORIA.md#os-companheiros-na-luta)), e quase todo chefe tem um momento com um deles.
- **Sem fuga.** Não dá para fugir de uma luta com chefe. Um chefe protegido por selo pode ser enfrentado, mas a vida dele nunca cai abaixo de 1.
- **As regras de justiça**, que os testes conferem: nenhuma marca dura menos de 0,5 s; um golpe de 15% ou mais tem pelo menos 0,7 s de marca, e um de 25% ou mais, 1,2 s; a meia zona tem pelo menos 1,4 s, e a zona inteira, 1,6 s; e nenhum golpe tira mais de um terço da vida de uma vez.

### As marcas no chão

| Marca | Como é | Grande |
| --- | --- | --- |
| **Círculo** | Um círculo no chão. É só sair de dentro. |  |
| **Linha** | Uma faixa reta que sai do chefe. Saia para o lado. |  |
| **Leque** | Um leque na frente do chefe. Vá para o lado ou para as costas dele. |  |
| **Roda** | Uma roda grande em volta do próprio chefe. Fique longe dele. |  |
| **Cruz** | Duas faixas que se cruzam no chefe. Fique entre elas. |  |
| **Linhas** | Várias faixas que cruzam a zona de um lado ao outro. Fique entre elas. | sim |
| **Chuva** | Vários círculos pela zona, que caem um depois do outro. | sim |
| **Metade** | Metade da zona da luta. Corra para a outra metade. | sim |
| **Zona inteira** | A zona inteira, menos o abrigo que a luta mostra. | sim |
| **Cópia** | A mesma área da habilidade do herói que o chefe copiou. |  |
| **Sem marca** | Não machuca: chama ajudantes ou muda a luta. |  |

### O que os golpes deixam no herói

| Efeito | O que faz | Golpes |
| --- | --- | --- |
| **Sangramento** | Perde um pouco de vida a cada segundo, por 4 s. | 5 |
| **Veneno** | Perde um pouco de vida a cada segundo, por 6 s. | 1 |
| **Queimadura** | Perde um pouco de vida a cada segundo, por 3 s. | 7 |
| **Lentidão** | Anda mais devagar. | 6 |
| **Atordoado** | Não anda nem ataca por um instante. | 2 |
| **Preso** | Não sai do lugar por um instante. | 3 |
| **Marca** | O chefe acha o herói mesmo escondido, e alguns golpes pesam mais nele. | 1 |
| **Maldição** | As curas curam a metade. | 1 |
| **Trancado** | Uma habilidade do herói fica sem poder ser usada. | 1 |
| **Empurrão** | Vai para longe. Contra uma parede ou um pilar, fica tonto. | 4 |
| **Puxão** | É puxado até a frente do chefe. | 3 |

## Resumo

| Chefe | Nível | Sala | Fases | Golpes | Ponto fraco | Companheiro |
| --- | --- | --- | --- | --- | --- | --- |
| **Leonel** | 13 | Ala do Carniceiro | 2 | 6 | Os pilares | Akari |
| **Skarna** | 14 | Ala dos Duelos | 2 | 5 | A esquiva perfeita |  |
| **Karzog** | 15 | Topo da Fortaleza | 3 | 7 | As costas | Kazan |
| **Bulgor** | 20 | Ala do Lamaçal | 2 | 5 | A terra seca | Dona Berta |
| **Vessa** | 20 | Ala do Bosque Afogado | 2 | 5 | As árvores |  |
| **Vorag** | 21 | Cozinha Afundada | 3 | 6 | A boca da barriga | Dona Berta |
| **Kobrix** | 26 | Ala do Cartório | 2 | 6 | Pagar em dia | Moll |
| **Midra** | 26 | Ala da Casa da Moeda | 2 | 5 | As moedas frias | Moll |
| **Mamrak** | 27 | Cofre do Topo | 3 | 7 | As estátuas | Moll |
| **Seraphel** | 32 | Ala dos Espelhos | 2 | 6 | Guardar as habilidades | Kazan |
| **Varion** | 32 | Pátio das Ordens | 2 | 5 | As Ordens | Akari |
| **Lucendra** | 33 | Topo da Torre | 3 | 7 | Os vagalumes | Akari |
| **Diabolus** | 40 | Sala do Trono | 3 | 7 | A falha de herói | Piaro |

## Ira: Fortaleza Escarlate

O **Rhazor**, o primeiro Alto Demônio da Ira, não tem luta: no fim do Ato I, Sir Leonel já o matou e, virando o novo Carniceiro, luta no lugar dele, com o cutelo, o gancho e a corrida em linha reta.

### Leonel, o Novo Carniceiro

*Alto Demônio da Ira · nível 13 · Ala do Carniceiro*

**A sala.** Um salão de pedra com 4 pilares e ganchos de carne pendurados no teto. Os pilares seguram os tiros e o gancho, e cada um aguenta 2 batidas da Corrida Cega antes de cair.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Carniceiro** | 100% da vida | Luta com o cutelo e o gancho, como o Rhazor lutava. A armadura de cavaleiro ainda cobre metade do corpo. |
| 2. **O Prometido** | 50% da vida | A máscara de javali fecha no rosto. Ele puxa a espada de cavaleiro com a mão que ainda é dele e fica 20% mais rápido. |

**Bônus.**

- **Braço que não Para.** Não é empurrado e não fica tonto com os golpes do herói. Só um pilar o derruba.
- **O Cavaleiro Resiste** (fase 2). A cada 20 s, o cavaleiro que ainda está lá dentro segura o braço: Leonel para por 2 s e leva 50% a mais.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Cutelada** | 1 | Leque, 0,6 s | 3 s | 10% | Um golpe largo de cutelo na frente dele. *Sangramento.* |
| **Corrida Cega** | 1 | Linha, 1 s | 8 s | 20% | Corre em linha reta e só para quando bate em alguma coisa. Se bater num pilar, fica tonto por 3 s. |
| **Fisgada** | 1 | Linha, 0,8 s | 10 s | 8% | Joga o gancho de carne preso na corrente e puxa quem pegar até a frente dele. Um pilar no caminho segura o gancho. *Puxão.* |
| **Chuva de Ganchos** | 2 | Chuva, 1,2 s | 14 s | 12% | Corta as correntes do teto, e os ganchos de carne caem nos círculos marcados. |
| **Berrante Tardio** | 2 | Roda, 1,2 s | 20 s | 10% | Toca o berrante. O som empurra todo mundo para longe, e 2 Cavaleiros Caídos levantam para responder ao chamado. *Empurrão.* |
| **Espada do Prometido** | 2 | Leque, 0,8 s | 12 s | 3 × 10% | Corta 3 vezes com a espada de cavaleiro, cada corte com a sua marca. |

**Ponto fraco.** Os pilares: a Corrida Cega que bate num pilar deixa Leonel tonto por 3 s. Fique com um pilar nas costas e saia da frente na hora.

**Ajudantes.** Cavaleiros Caídos, os Cavaleiros da Aurora que Karzog matou: 2 a cada Berrante Tardio, no máximo 4. Lentos e de escudo, caem com poucos golpes.

**Akari** (fase 2). Ela chama Leonel pelo nome cada vez que o cavaleiro resiste, e a pausa dura 3 s em vez de 2.

### Skarna, a Lâmina Rubra

*Alta Demônia da Ira · nível 14 · Ala dos Duelos*

**A sala.** Um salão comprido e vazio, com as marcas dos duelos riscadas nas paredes. Não tem onde se esconder: é um duelo.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Duelista** | 100% da vida | Luta com uma lâmina só e não larga o herói. |
| 2. **Sem Capa** | 50% da vida | Joga a capa fora e luta com duas lâminas: fica 20% mais rápida, e a Estocada Rubra vem duas vezes seguidas. |

**Bônus.**

- **Rancor.** Marca o herói no começo da luta e só ataca ele. Nem a provocação do Kazan a tira do herói.
- **Sangue Quente.** Cada golpe que acerta o herói a deixa 10% mais rápida, até 50%.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Estocada Rubra** | 1 | Linha, 0,5 s | 2 s | 8% | Uma estocada longa e rápida com a lâmina fina. *Sangramento.* |
| **Ciranda de Aço** | 1 | Círculo, 0,6 s | 9 s | 3 × 9% | Gira 3 vezes, e cada giro corta um círculo onde o herói está. |
| **Passo Vermelho** | 1 | Círculo, 0,5 s | 12 s | 12% | Some num rastro vermelho e aparece atrás do herói. O corte vem logo depois, marcado no chão. |
| **Meia-Lua Rubra** | 2 | Metade, 1,5 s | 18 s | 25% | Passa a lâmina numa meia-lua que corta metade da zona inteira. |
| **Círculo do Duelo** | 2 | Sem marca | 25 s | — | Risca no chão uma roda de sangue em volta dela e do herói. Por 10 s, ninguém entra nem sai: os companheiros ficam do lado de fora. |

**Ponto fraco.** A esquiva perfeita: zera o Sangue Quente e a deixa parada por 1 s. É a primeira lição do Piaro: o difícil é não apanhar.

### Karzog

*Arquidemônio da Ira · nível 15 · Topo da Fortaleza*

**A sala.** O pátio no alto da fortaleza, com braseiros acesos e a vista dos Campos em guerra. Os braseiros seguram os tiros, e quem é empurrado contra um deles fica tonto.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Capitão** | 100% da vida | Luta de escudo e montante, como quando era o escudo do grupo de Julius, e chama os mortos. |
| 2. **A Guerra** | 66% da vida | A juba de fogo cresce, e as brasas começam a cair. |
| 3. **A Vila** | 33% da vida | A lembrança toma o pátio. O escudo racha e passa a segurar só 25% do dano. |

**Bônus.**

- **Escudo que Chora.** O escudo grudado no braço, com o rosto de lava que chora, segura 50% do dano que vem pela frente. Pelas costas, nada.
- **Guerra sem Fim.** Os Soldados Mortos que caem levantam de novo depois de 12 s.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Escudada** | 1 | Leque, 0,6 s | 3 s | 10% | Bate com o escudo na frente dele. |
| **Montante Partido** | 1 | Círculo, 1 s | 7 s | 18% | Desce o montante quebrado num círculo na frente dele. Quem é pego fica atordoado por 0,5 s. *Atordoado.* |
| **Paredão** | 1 | Linha, 1 s | 10 s | 12% | Avança com o escudo na frente, numa faixa larga, e empurra tudo o que estiver no caminho. *Empurrão.* |
| **Toque de Guerra** | 1 | Sem marca | 20 s | — | Bate o montante no escudo, e 3 Soldados Mortos levantam do chão. |
| **Chuva de Brasas** | 2 | Chuva, 1,4 s | 14 s | 15% | A juba de fogo solta brasas, que caem nos círculos marcados e deixam o chão queimando por 4 s. *Queimadura.* |
| **Grito do Escudo** | 3 | Roda, 1,2 s | 12 s | 10% | O rosto de lava do escudo grita por socorro: uma roda em volta dele, que empurra e deixa lento. *Empurrão, Lentidão.* |
| **Vila em Chamas** | 3 | Metade, 1,8 s | 16 s | 25% | Metade do pátio vira a vila em chamas que ninguém salvou. A cada vez, muda de lado. *Queimadura.* |

**Ponto fraco.** As costas: o escudo só protege a frente. Quando o Kazan chama a atenção dele, Karzog dá as costas para o herói.

**Ajudantes.** Soldados Mortos dos Campos Escarlates: 3 a cada Toque de Guerra, no máximo 6. São fracos, mas levantam de novo enquanto Karzog estiver de pé.

**Kazan** (fase 2). Karzog oferece a ele a força da raiva: "Deixa ela crescer, garoto." Kazan larga o machado no chão, de propósito, e fica 5 s parado. Depois o pega de volta e passa a causar 20% a mais até o fim da luta.

## Gula: Castelo Afundado

### Bulgor, o Inchado

*Alto Demônio da Gula · nível 20 · Ala do Lamaçal*

**A sala.** Um lamaçal dentro do castelo, com ilhas de terra seca. As poças rasas deixam todo mundo lento, e as touceiras de junco escondem como o trigo.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Fome** | 100% da vida | Come tudo o que chega perto. |
| 2. **A Vila Afunda** | 50% da vida | A vila das costas dele desaba na água. Mais leve, ele pula mais vezes, e o Engolir pede 12 toques para escapar. |

**Bônus.**

- **Barriga sem Fundo.** Tudo o que ele engole cura 5% da vida dele: girinos, sapos e o herói.
- **Couro de Lodo.** Dentro da água, leva 30% menos dano.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Língua** | 1 | Linha, 0,7 s | 5 s | 10% | A língua comprida sai em linha reta e puxa quem pegar até a boca. *Puxão.* |
| **Engolir** | 1 | Leque, 1 s | 12 s | 5% por s | Abre a boca enorme na frente dele. Quem é pego é engolido e perde 5% da vida por segundo até escapar: tocando rápido 8 vezes, ou quando alguém bate na barriga dele. *Preso.* |
| **Barrigada** | 1 | Círculo, 1,2 s | 10 s | 22% | Pula alto e cai de barriga onde o herói estava. O chão treme, e quem está perto fica lento. *Lentidão.* |
| **Arroto** | 2 | Metade, 1,4 s | 14 s | 12% | Um bafo verde e podre que cobre metade da zona e envenena. *Veneno.* |
| **Girinos** | 2 | Sem marca | 20 s | — | Cospe 4 girinos na água. Em 15 s, eles viram sapos, e ele come os sapos para se curar. |

**Ponto fraco.** A terra seca: fora da água, ele perde o Couro de Lodo, e uma Barrigada na terra o deixa de barriga para cima por 2 s.

**Ajudantes.** Girinos: 4 de cada vez, a partir da fase 2. Caem com um golpe, mas, se ficarem 15 s na água, viram sapos.

**Dona Berta** (fase 1). Quando o herói é engolido, ela corre e bate na barriga do sapo com a frigideira: "Cospe, sapo mal-educado!" É o jeito mais rápido de escapar.

### Vessa, a Sanguessuga

*Alta Demônia da Gula · nível 20 · Ala do Bosque Afogado*

**A sala.** Árvores mortas dentro da água rasa, com uma poça de sangue no meio. As árvores seguram os tiros e o fio vermelho.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Bruxa** | 100% da vida | Rouba vida de longe, com um fio só. |
| 2. **O Capuz Abre** | 50% da vida | O capuz de anéis abre: agora são dois fios de uma vez, e ela some na poça de sangue. |

**Bônus.**

- **Coração Roubado.** O coração no buraco do peito bate e a cura 1% da vida por segundo. Cada crítico do herói faz o coração falhar e para a cura por 4 s.
- **Sede.** Toda a vida que ela rouba vira vida dela.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Fio Vermelho** | 1 | Linha, 0,8 s | 9 s | 3% por s | Um fio de sangue liga a garra dela ao herói e rouba 3% da vida por segundo. Quebra atrás de uma árvore, ou quando o herói se afasta bastante. |
| **Mordida de Lampreia** | 1 | Leque, 0,6 s | 4 s | 12% | A boca de lampreia morde na frente dela. *Sangramento.* |
| **Gomos** | 1 | Chuva, 1 s | 11 s | 10% | Solta gomos de sanguessuga, que caem nos círculos marcados e ficam no chão por 5 s, mordendo quem pisa. *Sangramento.* |
| **Transfusão** | 2 | Zona inteira, 1,6 s | 18 s | 15% | Puxa o sangue da zona inteira. Só atrás de uma árvore não pega. |
| **Mergulho no Sangue** | 2 | Círculo, 1 s | 12 s | 18% | Afunda na poça de sangue e sai embaixo do herói. |

**Ponto fraco.** As árvores: atrás delas, o fio quebra e a Transfusão não pega. Cada fio quebrado a deixa tonta por 1 s.

### Vorag

*Arquidemônio da Gula · nível 21 · Cozinha Afundada*

**A sala.** A cozinha no alto do castelo, alagada até o joelho, com um caldeirão gigante no meio, que segura os tiros. A cada fase, a água sobe.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cozinheiro** | 100% da vida | Luta com a concha e o caldeirão, chorando enquanto come. |
| 2. **A Fome** | 66% da vida | A água sobe até a cintura e deixa todo mundo mais lento, e as gavinhas acordam. |
| 3. **O Brejo** | 33% da vida | Uma metade da cozinha afunda de cada vez. |

**Bônus.**

- **Nada Enche.** A cada 15 s, para e come o que tiver perto (pedaços da casa, musgo e os próprios ajudantes) e cura 4%. Um ajudante comido cura 8%.
- **Pança de Ferro.** Não é empurrado e não fica tonto.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Conchada** | 1 | Leque, 0,9 s | 4 s | 15% | Bate com a concha de pau gigante na frente dele. |
| **Caldeirão Fervendo** | 1 | Chuva, 1,3 s | 12 s | 14% | Vira o caldeirão: o ensopado fervendo cai nos círculos marcados e deixa poças quentes por 4 s. *Queimadura.* |
| **Banquete** | 1 | Sem marca | 20 s | — | Chama 4 Comilões, bocas do brejo com pernas, que correm atrás de comida. |
| **Mordida da Fome** | 2 | Linha, 1,2 s | 14 s | 25% | Avança de boca aberta em linha reta e cura o mesmo que tirar. |
| **Gavinhas** | 2 | Cruz, 1 s | 12 s | 14% | As gavinhas pretas, cheias de boquinhas, saem dele em cruz e agarram quem estiver no caminho. *Lentidão.* |
| **O Brejo Sobe** | 3 | Metade, 2 s | 20 s | 20% | Metade da cozinha vira água funda por 8 s. Quem fica lá é puxado para o fundo e cuspido na margem. |

**Ponto fraco.** A boca da barriga: quando ele para para comer, ela fica aberta, e os golpes ali causam 50% a mais. E os Comilões derrubados longe dele não viram comida.

**Ajudantes.** Comilões: 4 a cada Banquete. Mordem pouco, mas, se chegarem perto dele, viram comida.

**Dona Berta** (fase 3). Antes da fase 3, ela serve a ele o ensopado de quando tinha seis anos. Vorag para de comer, chora e fica parado por 6 s, e o Nada Enche acaba até o fim da luta.

## Ganância: Cidadela de Ouro

### Kobrix, o Cobrador

*Alto Demônio da Ganância · nível 26 · Ala do Cartório*

**A sala.** Corredores estreitos entre pilhas de livros-caixa, que seguram os tiros.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cobrador** | 100% da vida | Anda nas pernas de pau e anota tudo. |
| 2. **Os Quatro Braços** | 50% da vida | Quebra as pernas de pau e anda nos quatro braços, baixo e rápido. Agora ele penhora e fecha a conta. |

**Bônus.**

- **Conta Aberta.** Cada golpe que o herói leva vira uma dívida no livro: +10% no próximo golpe dele, até +50%. Ficar 6 s sem levar dano zera a conta.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Pisão** | 1 | Círculo, 0,6 s | 3 s | 9% | Pisa com a perna de pau onde o herói está. |
| **Pena Vermelha** | 1 | Linha, 0,8 s | 7 s | 10% | Risca uma linha de tinta vermelha no chão. Quem é pego fica marcado por 6 s, e cada dívida dele conta em dobro. *Marca.* |
| **Lanterna de Tinteiro** | 1 | Leque, 0,7 s | 6 s | 12% | Balança na frente dele a lanterna de fogo verde. *Queimadura.* |
| **Cobrança** | 1 | Cruz, 1 s | 11 s | 14% | Abre o livro-caixa e lê a conta em voz alta: duas faixas de letras vermelhas, em cruz. |
| **Penhora** | 2 | Linha, 0,9 s | 16 s | 6% | Joga a corrente do livro. Quem é pego tem a habilidade forte penhorada: o botão fica trancado por 8 s. *Trancado.* |
| **Fechamento do Mês** | 2 | Zona inteira, 2 s | 22 s | 20% | Fecha o livro, e a zona inteira paga 4% por dívida anotada, até 20%. Atrás das pilhas de livros, não pega. |

**Ponto fraco.** Pagar em dia: 6 s sem levar dano zeram a conta. E, empurrado contra uma pilha de livros nas pernas de pau, ele cai e fica tonto por 2 s.

**Moll** (fase 1). Uma vez em cada fase, ela rouba a pena dele: "Assina aqui... ué, cadê a pena?" Por 10 s, ele não anota dívida nenhuma.

### Midra, a Moedeira

*Alta Demônia da Ganância · nível 26 · Ala da Casa da Moeda*

**A sala.** Fornalhas e bigornas entre montes de moedas. As bigornas seguram os tiros, e os montes de moedas escondem como o trigo.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Cunhadora** | 100% da vida | Martela e cospe moedas. |
| 2. **A Boca Abre** | 50% da vida | A moeda do corpo racha mais, a boca de dentes abre, e ela tenta cunhar o herói. |

**Bônus.**

- **Casco de Moedas.** Cada moeda no chão dá a ela 2% de defesa, até 30%.
- **Baba de Ouro.** Por onde anda, deixa um rastro de ouro derretido, que queima por 3 s.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Martelo de Cunhar** | 1 | Círculo, 0,9 s | 5 s | 16% | Bate o martelo de cunhar onde o herói está, soltando faíscas. |
| **Chuva de Moedas** | 1 | Chuva, 1,2 s | 10 s | 8% | Cospe moedas em brasa para o alto. Elas caem nos círculos marcados e, por 6 s, quem pisa nelas gruda por 1 s. Depois, esfriam. *Preso.* |
| **Tenaz em Brasa** | 1 | Leque, 0,7 s | 7 s | 14% | Aperta na frente dela a tenaz com a moeda em brasa. *Queimadura.* |
| **Cunhagem** | 2 | Círculo, 1,5 s | 15 s | 10% | Marca um círculo embaixo do herói. Quem fica nele vira moeda por 2 s, sem poder se mexer. *Preso.* |
| **Fornalha** | 2 | Roda, 1,2 s | 13 s | 18% | Abre a boca de dentes, e o calor da fornalha sai numa roda em volta dela. *Queimadura.* |

**Ponto fraco.** As moedas frias: cada uma que o herói pega vale ouro e tira 2% da defesa dela. Ganância contra ganância.

**Moll** (fase 1). Ela corre atrás das moedas frias ("Isso aqui é meu, né?") e tira 2 do chão a cada 10 s.

### Mamrak

*Arquidemônio da Ganância · nível 27 · Cofre do Topo*

**A sala.** O cofre no alto da cidadela, com uma balança gigante e estátuas de ouro de gente de verdade. As estátuas seguram os tiros e são o abrigo do Leilão.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Nobre** | 100% da vida | Luta de longe, com as seis mãos. |
| 2. **A Oferta** | 66% da vida | Para a luta e oferece 10 mil moedas para o herói ir embora. Um baú aparece no meio do cofre: tocar nele é aceitar, e o herói vira estátua de ouro, num fim de brincadeira ("Tudo tem preço."). Para recusar, é só voltar a lutar. |
| 3. **O Leilão** | 33% da vida | A máscara de ouro racha, e ele põe o cofre inteiro em leilão. |

**Bônus.**

- **Tudo Tem Preço.** Uma vez em cada fase, quando apanha muito, paga para não apanhar: ergue um escudo de moedas que segura 10% da vida dele.
- **Mãos de Ladrão.** A cada 15 s, uma das seis mãos rouba o combo do herói, e o dano a mais do combo volta a zero.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Troco** | 1 | Linha, 0,6 s | 3 s | 8% | Joga o troco: 3 moedas em linha reta, de uma vez. |
| **Balança** | 1 | Círculo, 1,1 s | 7 s | 18% | Pesa o herói: dois círculos no chão, um de cada prato. Só o mais escuro, o mais pesado, cai de verdade. |
| **Toque de Ouro** | 1 | Linha, 0,9 s | 9 s | 12% | Aponta o dedo: quem é pego fica dourado e lento. No terceiro toque, vira estátua por 2 s. *Lentidão.* |
| **Estátuas** | 1 | Sem marca | 22 s | — | Acorda 2 Estátuas de Ouro, gente que ele transformou, para lutar por ele. |
| **Bolsa Aberta** | 2 | Roda, 1 s | 12 s | 8% | Abre a bolsa e puxa para perto dele o herói e as moedas do chão. *Puxão.* |
| **Cara ou Coroa** | 2 | Metade, 1,6 s | 15 s | 25% | Joga a moeda para o alto. Se der cara, a metade da esquerda apanha; se der coroa, a da direita. |
| **Leilão** | 3 | Zona inteira, 2 s | 22 s | 28% | "Dou-lhe uma, dou-lhe duas..." A cada batida do martelo, a marca enche um terço. No "três", a zona inteira apanha, menos atrás das estátuas. |

**Ponto fraco.** As estátuas: cada Estátua de Ouro derrubada volta a ser gente por um instante e foge, e Mamrak perde 5% da vida junto.

**Ajudantes.** Estátuas de Ouro: 2 de cada vez, lentas e duras. Derrubadas, voltam a ser gente e fogem.

**Moll** (fase 2). Na Oferta, ela descobre que ele é o Zenji da Casa do Beco ("...Zenji? O da casa?"). Ela rouba a chave do cofre de uma das mãos dele, e o Tudo Tem Preço acaba até o fim da luta.

## Soberba: Torre de Obsidiana

### Seraphel, o Espelho

*Alto Demônio da Soberba · nível 32 · Ala dos Espelhos*

**A sala.** Um salão cercado de espelhos altos, que seguram os tiros. No chão de vidro, só quem é de verdade tem sombra.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Espelho** | 100% da vida | Copia o que vê o herói fazer. |
| 2. **O Salão** | 50% da vida | O rosto de espelho racha mais, e ele se divide em cópias. |

**Bônus.**

- **Cópia Perfeita.** Copia a simples, a forte e a ult do herói, mas só depois de ver o herói usar cada uma nesta luta. A energia da ult dele enche como a do herói.
- **Vaidade.** Cada crítico do herói racha o rosto dele, e ele para por 1,5 s para se olhar no espelho de mão.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Arma Espelhada** | 1 | Cópia, 0,5 s | 2 s | 8% | Ataca com uma cópia de vidro da arma do herói, como o ataque normal dele. |
| **Reflexo da Simples** | 1 | Cópia, 0,6 s | 5 s | 10% | A simples do herói, copiada. |
| **Reflexo da Forte** | 1 | Cópia, 0,9 s | 12 s | 16% | A forte do herói, copiada. |
| **Reflexo da Ult** | 1 | Cópia, 1,5 s | 30 s | 28% | A ult da arma do herói, copiada, quando a energia dele enche. |
| **Asas de Cacos** | 1 | Chuva, 1 s | 9 s | 10% | Sacode as asas de cacos de espelho, e os cacos caem nos círculos marcados. *Sangramento.* |
| **Salão dos Reflexos** | 2 | Sem marca | 25 s | — | Vira 3 iguais. As cópias não têm sombra, quebram com um golpe e repetem os golpes dele, com a metade do dano. |

**Ponto fraco.** Guardar as habilidades: o que ele não viu, ele não copia. E cada crítico o faz parar para se olhar.

**Ajudantes.** As cópias do Salão dos Reflexos: 2 de cada vez, a partir da fase 2.

**Kazan** (fase 2). No Salão dos Reflexos, ele olha para o chão ("O que tem sombra é o que apanha.") e sempre vai no de verdade, que fica com a atenção presa nele.

### Varion, o Cavaleiro sem Rosto

*Alto Demônio da Soberba · nível 32 · Pátio das Ordens*

**A sala.** Um pátio com estandartes da Aurora rasgados e colunas de obsidiana. As colunas seguram os tiros e a luz.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cavaleiro** | 100% da vida | Luta em ordem, golpe a golpe, sempre no mesmo ritmo. |
| 2. **A Luz Vaza** | 50% da vida | A armadura racha mais, e a luz fria vaza pelos cristais dos ombros. |

**Bônus.**

- **Feito de Luz.** As habilidades de Luz curam Varion, em vez de machucar.
- **Não Sente Dor.** Não sofre sangramento, veneno nem queimadura.
- **Ordens.** A cada 30 s, para por 2 s com a cabeça inclinada, como quem ouve alguém. Nesse tempo, leva 50% a mais.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Corte Ordenado** | 1 | Leque, 0,7 s | 3 s | 12% | Um corte de espada na frente dele, sempre no mesmo ritmo. |
| **Ordem de Avançar** | 1 | Linha, 1 s | 9 s | 20% | Avança em linha reta sem desviar de nada. Atravessa os estandartes e só para nas colunas. |
| **Fenda de Luz** | 1 | Linha, 1,2 s | 11 s | 16% | A fenda do elmo solta um raio de luz fria em linha reta. *Lentidão.* |
| **Luz Fria** | 2 | Chuva, 1,4 s | 13 s | 14% | Levanta a espada, e raios de uma luz fria, sem cor nenhuma, caem nos círculos marcados. |
| **Escudeiros sem Rosto** | 2 | Sem marca | 22 s | — | Chama 2 Escudeiros sem Rosto: armaduras vazias, com a mesma luz por dentro. |

**Ponto fraco.** As Ordens: quando ele para para ouvir, leva 50% a mais. E nada de Luz: o ataque normal e as outras habilidades machucam.

**Ajudantes.** Escudeiros sem Rosto: 2 de cada vez, a partir da fase 2. Armaduras vazias, com luz por dentro.

**Akari** (fase 1). Na primeira vez que ela usa a luz contra ele, Varion se cura. Ela percebe na hora ("Ele... gosta da luz?") e passa a só cuidar do herói.

### Lucendra

*Arquidemônia da Soberba · nível 33 · Topo da Torre*

**A sala.** Um círculo de obsidiana acima das nuvens. A borda é o vazio: quem cai volta pelo vento, mas perde 10% da vida.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Sacerdotisa** | 100% da vida | Reza e atira do alto, sem pressa. |
| 2. **O Céu Abre** | 66% da vida | As nuvens abrem, e o vento das asas sopra para a borda. |
| 3. **A Véspera** | 33% da vida | Ela lembra da noite em que aceitou, e a torre inteira escurece. |

**Bônus.**

- **Ouvidos da Deusa.** Ela conhece as orações da Akari palavra por palavra: cada cura da Akari no herói cura Lucendra também.
- **Olhos da Deusa.** Vagalumes dourados voam em volta dela, e cada um tira 10% do dano que ela leva, até 5. Um golpe derruba um vagalume.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Raio de Obsidiana** | 1 | Linha, 0,9 s | 5 s | 14% | Um raio de vidro negro sai das asas em linha reta. |
| **Prece Invertida** | 1 | Círculo, 1,1 s | 8 s | 16% | Reza o rosário preto ao contrário: um círculo embaixo do herói, que amaldiçoa por 6 s. *Maldição.* |
| **Ajoelhe** | 1 | Roda, 1 s | 10 s | 10% | Abre as seis asas: uma roda em volta dela. Quem é pego cai de joelhos por 1 s. *Atordoado.* |
| **Vagalumes** | 1 | Sem marca | 25 s | — | Chama de volta os vagalumes dourados, até 5. |
| **As Nuvens Abrem** | 2 | Metade, 1,8 s | 15 s | 26% | As nuvens abrem sobre metade da torre, e a luz do eclipse cai ali. |
| **Vento das Asas** | 2 | Linha, 1,2 s | 14 s | 10% | Bate as seis asas: uma faixa larga de vento, que empurra para a borda. *Empurrão.* |
| **Eu Aceitei** | 3 | Zona inteira, 2,2 s | 22 s | 32% | A zona inteira apanha, menos embaixo das asas dela: o único lugar seguro é ao lado dela. |

**Ponto fraco.** Os vagalumes: derrubados, deixam de protegê-la. E, na fase 3, o lugar mais seguro é bem perto dela.

**Ajudantes.** Vagalumes dourados, os olhos da Deusa: até 5. Não atacam; só protegem.

**Akari** (fase 3). Ela ouve Lucendra rezar as orações dela, palavra por palavra. Na fase 3, para de usar as orações da Igreja e reza com as próprias palavras: as curas dela voltam a ser só do herói, e o Ouvidos da Deusa acaba.

## O Rei: Castelo do Eclipse

### Diabolus

*Rei Demônio · nível 40 · Sala do Trono*

**A sala.** Uma sala enorme sob a lua de sangue, com as espadas dos heróis antigos fincadas no chão. O trono faz sombra, e a sombra é o abrigo da Lua de Sangue.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **Julius** | 100% da vida | Luta como o espadachim que foi, só com a espada. |
| 2. **A Coroa** | 60% da vida | Entre uma fase e a outra, cantarola a canção de ninar de Aurora. Depois, luta com o poder da coroa. |
| 3. **Antes que Ela Venha** | 15% da vida | Para de se defender: "Rápido. Antes que ela venha." |

**Bônus.**

- **O Herói que Foi.** Tem a esquiva do herói, com 2 cargas que voltam em 6 s, e a usa para escapar das habilidades fortes.
- **A Mão que Hesita.** Uma vez na luta, o golpe que derrubaria o herói para no ar ("Ainda não."), e o herói fica com 1 de vida.
- **Proteção da Coroa** (fase 2). Os efeitos ruins duram a metade nele.

**Golpes.**

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Esgrima de Julius** | 1 | Leque, 0,6 s | 4 s | 3 × 10% | Três cortes rápidos da espada longa, cada um com a sua marca. |
| **Guarda Antiga** | 1 | Leque, 1 s | 9 s | 14% | Fica em guarda por 1 s, com a espada na frente. Quem ataca de frente nessa hora é aparado e leva o corte de volta. |
| **Investida da Aurora** | 1 | Linha, 0,8 s | 8 s | 18% | Avança em linha reta com a espada na frente, como o herói que ele foi. |
| **Coroa de Raios** | 2 | Cruz, 1,2 s | 10 s | 22% | Os raios da coroa disparam em cruz, a partir dele. *Queimadura.* |
| **Canção de Ninar** | 2 | Roda, 1,5 s | 18 s | — | Cantarola a canção de ninar de Aurora. Quem está perto fica com sono, 50% mais lento por 4 s. *Lentidão.* |
| **Reis Passados** | 2 | Linhas, 1,3 s | 16 s | 16% | As espadas dos heróis antigos saem do chão e voam pela sala, em 4 linhas marcadas. |
| **Lua de Sangue** | 2 | Zona inteira, 2 s | 20 s | 30% | A lua de sangue brilha forte e queima a sala inteira, menos a sombra do trono. |

**Ponto fraco.** A falha de herói: depois da Investida da Aurora, ele fica 1,5 s de costas, sem esquiva, como todo herói que avança demais.

**Piaro** (fase 2). Ele acerta a coroa com a lança que Julius guardou por 45 anos, e Diabolus fica tonto por 3 s: "Você veio buscar, Piaro."

