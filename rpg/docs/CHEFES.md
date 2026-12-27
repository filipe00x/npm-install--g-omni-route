# Os chefes na luta

> Gerado a partir dos dados do jogo por `ferramentas/.../GerarChefes.kt`. Não edite à mão:
> mude os dados em `core/.../combate/LutasDeChefe.kt` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.

São 13 lutas: 8 Altos Demônios (o Leonel no lugar do Rhazor), 4 Arquidemônios e o Rei Demônio, com 80 golpes e 27 bônus. Os números são *sugestão*, para acertar depois de jogar.

## Como funciona

- **As fases.** Os Altos Demônios têm 2 fases; os Arquidemônios e o Rei, 3. Cada fase começa quando a vida do chefe cai até um ponto e traz golpes ou bônus novos, que ficam até o fim.
- **Os bônus.** O que o chefe tem de especial, a luta inteira ou a partir de uma fase.
- **Os golpes.** Antes de cada golpe, o chefe marca no chão a área que vai acertar, e a marca enche até o golpe sair. O dano é a parte da vida máxima do herói que um acerto tira, com o herói no nível do castelo. No relógio, a marca dura 25% a mais, porque a tela é pequena.
- **As marcas se mexem.** Cada marca tem uma forma e um movimento: ela pode seguir o herói, andar, girar, crescer, fechar, quicar, ir e voltar, cair em ordem, ficar no chão ou enganar com uma finta. Nas que se mexem, o tempo da marca conta até ela começar a se mexer; nas que seguem o herói, conta depois que ela para.
- **O padrão.** Cada chefe tem o seu jeito de escolher e encadear os golpes, e pelo menos 2 marcas que nenhum outro chefe tem. Os chefes do mesmo castelo não repetem marca nenhuma, a não ser o círculo, a linha e o leque parados dos monstros comuns.
- **O ponto fraco.** Cada chefe tem um, que o terreno da sala ou o jeito de lutar dele deixa ver.
- **Os companheiros.** Nas lutas com chefe, eles lutam ao lado do herói (veja [HISTORIA.md](HISTORIA.md#os-companheiros-na-luta)), e quase todo chefe tem um momento com um deles.
- **Sem fuga.** Não dá para fugir de uma luta com chefe. Um chefe protegido por selo pode ser enfrentado, mas a vida dele nunca cai abaixo de 1.
- **As regras de justiça**, que os testes conferem: nenhuma marca dura menos de 0,5 s; um golpe de 15% ou mais tem pelo menos 0,7 s de marca, e um de 25% ou mais, 1,2 s; as formas grandes têm pelo menos 1 s, a meia zona, 1,4 s, e a zona inteira, 1,6 s; as marcas que se mexem têm pelo menos 0,8 s antes de começar, e a finta, 1 s; e nenhum golpe tira mais de um terço da vida de uma vez.

### As marcas no chão

| Marca | Como é | Grande |
| --- | --- | --- |
| **Círculo** | Um círculo no chão. É só sair de dentro. |  |
| **Linha** | Uma faixa reta, quase sempre saindo do chefe. Saia para o lado. |  |
| **Leque** | Um leque na frente do chefe. Vá para o lado ou para as costas dele. |  |
| **Roda** | Uma roda em volta do próprio chefe. Fique longe dele. |  |
| **Anel** | Um anel em volta do chefe. Bem perto dele e longe dele, não pega. |  |
| **Cruz** | Duas faixas que se cruzam no chefe. Fique entre elas. |  |
| **Tiros** | Vários tiros pequenos que saem do chefe. Pilares, árvores e pedras seguram. |  |
| **Fio** | Um fio liga o chefe ao herói. Um obstáculo no meio, ou a distância, quebra o fio. |  |
| **Linhas** | Várias faixas que cruzam a zona de um lado ao outro. Fique entre elas. | sim |
| **Chuva** | Vários círculos espalhados pela zona. | sim |
| **Xadrez** | O chão em quadrados, como um tabuleiro. Só os quadrados marcados caem. | sim |
| **Parede** | Uma parede que atravessa a zona de um lado ao outro. Ache o vão. | sim |
| **Metade** | Metade da zona da luta. Corra para a outra metade. | sim |
| **Zona inteira** | A zona inteira, menos o abrigo que a luta mostra. | sim |
| **Cópia** | A mesma área da habilidade do herói que o chefe copiou. |  |
| **Sem marca** | Não machuca: chama ajudantes ou muda a luta. |  |

### Como a marca se mexe

| Movimento | Como é | Chefes |
| --- | --- | --- |
| **Parada** | A marca aparece e o golpe sai ali mesmo. | 13 |
| **Segue o herói** | A marca anda atrás do herói e só para pouco antes do golpe. Quando ela parar, saia de baixo. | 4 |
| **Anda** | A marca, ou o abrigo dela, atravessa a zona de um lado ao outro. Saia do caminho ou passe pelo vão. | 4 |
| **Gira** | A marca gira em volta do chefe, como um ponteiro. Ande no mesmo sentido que ela. | 4 |
| **Cresce** | A marca nasce pequena e cresce até o tamanho todo. Saia antes que ela chegue. | 4 |
| **Fecha** | A marca vem da borda e fecha para o meio. Fique onde ela não chega. | 3 |
| **Quica** | Bate nas paredes e nos obstáculos e muda de direção. | 2 |
| **Vai e volta** | Vai até o fim e volta para o chefe pelo mesmo caminho. Cuidado na volta. | 5 |
| **Em ordem** | Várias marcas com números, que caem uma depois da outra. Vá para a que já caiu. | 5 |
| **Fica** | Depois do golpe, a área continua machucando por alguns segundos. | 5 |
| **Finta** | Aparecem duas marcas, mas só a que enche cai de verdade. A outra é de mentira. | 2 |

### O que os golpes deixam no herói

| Efeito | O que faz | Golpes |
| --- | --- | --- |
| **Sangramento** | Perde um pouco de vida a cada segundo, por 4 s. | 5 |
| **Veneno** | Perde um pouco de vida a cada segundo, por 6 s. | 1 |
| **Queimadura** | Perde um pouco de vida a cada segundo, por 3 s. | 7 |
| **Lentidão** | Anda mais devagar. | 6 |
| **Atordoado** | Não anda nem ataca por um instante. | 2 |
| **Preso** | Não sai do lugar por um instante. | 2 |
| **Marca** | O chefe acha o herói mesmo escondido, e alguns golpes pesam mais nele. | 1 |
| **Maldição** | As curas curam a metade. | 1 |
| **Trancado** | Uma habilidade do herói fica sem poder ser usada. | 1 |
| **Empurrão** | Vai para longe. Contra uma parede ou um pilar, fica tonto. | 4 |
| **Puxão** | É puxado até a frente do chefe. | 3 |

## Resumo

| Chefe | Nível | Golpes | Marcas únicas | Ponto fraco | Companheiro |
| --- | --- | --- | --- | --- | --- |
| **Leonel** | 43 | 7 | Linha que gira, Chuva em ordem, Anel que cresce | Os pilares | Akari |
| **Skarna** | 44 | 6 | Linha com finta, Roda que segue o herói, Metade que gira | A esquiva perfeita |  |
| **Karzog** | 46 | 7 | Parede que anda, Metade que fica | As costas | Kazan |
| **Bulgor** | 54 | 5 | Círculo que segue o herói, Leque que fica, Chuva | A terra seca | Dona Berta |
| **Vessa** | 54 | 5 | Fio, Círculo que fica, Círculo em ordem | As árvores |  |
| **Vorag** | 56 | 6 | Cruz que cresce, Zona inteira que fecha | A boca da barriga | Dona Berta |
| **Kobrix** | 64 | 6 | Linha que fica, Leque que vai e volta, Linhas em ordem, Leque em ordem, Parede que fecha | Pagar em dia | Moll |
| **Midra** | 64 | 5 | Tiros que quicam, Xadrez em ordem, Roda que cresce | As moedas frias | Moll |
| **Mamrak** | 66 | 7 | Tiros, Círculo com finta, Linha que segue o herói, Anel que fecha, Metade com finta | As estátuas | Moll |
| **Seraphel** | 74 | 7 | Cópia, Tiros que vão e voltam, Linhas que quicam | Guardar as habilidades | Kazan |
| **Varion** | 74 | 5 | Linha em ordem, Linha que anda, Xadrez | As Ordens | Akari |
| **Lucendra** | 76 | 7 | Tiros que giram, Círculo que cresce, Anel, Linhas que andam, Metade | Os vagalumes | Akari |
| **Diabolus** | 88 | 7 | Leque que segue o herói, Cruz que gira, Linhas que vão e voltam, Zona inteira que anda | A falha de herói | Piaro |

## Ira: Fortaleza Escarlate

O **Rhazor**, o primeiro Alto Demônio da Ira, não tem luta: no fim do Ato I, Sir Leonel já o matou e, virando o novo Carniceiro, luta no lugar dele, com o cutelo, o gancho e a corrida em linha reta.

### Leonel, o Novo Carniceiro

*Alto Demônio da Ira · nível 43 · Ala do Carniceiro*

**A sala.** Um salão de pedra com 4 pilares e ganchos de carne pendurados no teto. Os pilares seguram os tiros e o gancho, e cada um aguenta 2 batidas da Corrida Cega antes de cair.

**O padrão.** Avança sempre, sem parar. De longe, joga o gancho; de perto, corta; e, se o herói se esconde atrás de um pilar, corre contra ele. Quando o herói foge para longe, gira a corrente.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Carniceiro** | 100% da vida | Luta com o cutelo e o gancho, como o Rhazor lutava. A armadura de cavaleiro ainda cobre metade do corpo. |
| 2. **O Prometido** | 50% da vida | A máscara de javali fecha no rosto. Ele puxa a espada de cavaleiro com a mão que ainda é dele e fica 20% mais rápido. |

**Bônus.**

- **Braço que não Para.** Não é empurrado e não fica tonto com os golpes do herói. Só um pilar o derruba.
- **O Cavaleiro Resiste** (fase 2). A cada 20 s, o cavaleiro que ainda está lá dentro segura o braço: Leonel para por 2 s e leva 50% a mais.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Cutelada** | 1 | Leque, 0,6 s | 3 s | 10% | Um golpe largo de cutelo na frente dele. *Sangramento.* |
| **Corrida Cega** | 1 | Linha, 1 s | 8 s | 20% | Corre em linha reta e só para quando bate em alguma coisa. Se bater num pilar, fica tonto por 3 s. |
| **Fisgada** | 1 | Linha que vai e volta, 0,8 s | 10 s | 8% | Joga o gancho de carne preso na corrente. O gancho vai até o fim da linha e volta, puxando quem pegar até a frente dele. Um pilar no caminho segura o gancho. *Puxão.* |
| **Corrente do Açougue** | 1 | **Linha que gira**, 1 s | 12 s | 14% | Gira o gancho na corrente em volta dele, e a corrente varre a sala como um ponteiro. Atrás de um pilar, não pega. |
| **Chuva de Ganchos** | 2 | **Chuva em ordem**, 1,2 s | 14 s | 12% | Corta as correntes do teto, uma de cada vez: os ganchos de carne caem nos círculos, na ordem dos números. |
| **Berrante Tardio** | 2 | **Anel que cresce**, 1,2 s | 20 s | 10% | Toca o berrante: o som sai num anel que cresce até a borda da sala e empurra quem pega. Fique bem perto dele ou atravesse o anel com a esquiva. Depois, 2 Cavaleiros Caídos levantam para responder ao chamado. *Empurrão.* |
| **Espada do Prometido** | 2 | Leque, 0,8 s | 12 s | 3 × 10% | Corta 3 vezes com a espada de cavaleiro, cada corte com a sua marca. |

**Ponto fraco.** Os pilares: a Corrida Cega que bate num pilar deixa Leonel tonto por 3 s. Fique com um pilar nas costas e saia da frente na hora.

**Ajudantes.** Cavaleiros Caídos, os Cavaleiros da Aurora que Karzog matou: 2 a cada Berrante Tardio, no máximo 4. Lentos e de escudo, caem com poucos golpes.

**Akari** (fase 2). Ela chama Leonel pelo nome cada vez que o cavaleiro resiste, e a pausa dura 3 s em vez de 2.

### Skarna, a Lâmina Rubra

*Alta Demônia da Ira · nível 44 · Ala dos Duelos*

**A sala.** Um salão comprido e vazio, com as marcas dos duelos riscadas nas paredes. Não tem onde se esconder: é um duelo.

**O padrão.** Duelo de verdade: ataca em sequências curtas e rápidas. Golpe que acerta puxa outro logo depois; quando o herói esquiva, ela recua um passo e tenta uma finta.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Duelista** | 100% da vida | Luta com uma lâmina só e não larga o herói. |
| 2. **Sem Capa** | 50% da vida | Joga a capa fora e luta com duas lâminas: fica 20% mais rápida, e a Estocada Rubra vem duas vezes seguidas. |

**Bônus.**

- **Rancor.** Marca o herói no começo da luta e só ataca ele. Nem a provocação do Kazan a tira do herói.
- **Sangue Quente.** Cada golpe que acerta o herói a deixa 10% mais rápida, até 50%.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Estocada Rubra** | 1 | Linha, 0,5 s | 2 s | 8% | Uma estocada longa e rápida com a lâmina fina. *Sangramento.* |
| **Finta Rubra** | 1 | **Linha com finta**, 1 s | 7 s | 12% | Mostra duas estocadas, uma de cada lado do herói. Só a marca que enche de vermelho é de verdade. |
| **Ciranda de Aço** | 1 | **Roda que segue o herói**, 0,6 s | 9 s | 3 × 9% | Gira como um pião e anda atrás do herói: a roda em volta dela corta 3 vezes, uma a cada parada. |
| **Passo Vermelho** | 1 | Círculo, 0,5 s | 12 s | 12% | Some num rastro vermelho e aparece atrás do herói. O corte vem logo depois, marcado no chão. |
| **Meia-Lua Rubra** | 2 | **Metade que gira**, 1,5 s | 18 s | 24% | Passa a lâmina numa meia-lua que cobre metade da zona e gira meia volta em volta dela. Ande no mesmo sentido da lâmina, sempre na metade livre. |
| **Círculo do Duelo** | 2 | Sem marca | 25 s | — | Risca no chão uma roda de sangue em volta dela e do herói. Por 10 s, ninguém entra nem sai: os companheiros ficam do lado de fora. |

**Ponto fraco.** A esquiva perfeita: zera o Sangue Quente e a deixa parada por 1 s. É a primeira lição do Piaro: o difícil é não apanhar.

### Karzog

*Arquidemônio da Ira · nível 46 · Topo da Fortaleza*

**A sala.** O pátio no alto da fortaleza, com braseiros acesos e a vista dos Campos em guerra. Os braseiros seguram os tiros, e quem é empurrado contra um deles fica tonto.

**O padrão.** Uma muralha: anda devagar, sempre virado para o herói, e só ataca de perto. Fecha o caminho com a parede de escudos, empurra o herói contra os braseiros e deixa os mortos e o fogo fazerem o resto.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Capitão** | 100% da vida | Luta de escudo e montante, como quando era o escudo do grupo de Julius, e chama os mortos. |
| 2. **A Guerra** | 66% da vida | A juba de fogo cresce, e as brasas começam a cair. |
| 3. **A Vila** | 33% da vida | A lembrança toma o pátio. O escudo racha e passa a segurar só 25% do dano. |

**Bônus.**

- **Escudo que Chora.** O escudo grudado no braço, com o rosto de lava que chora, segura 50% do dano que vem pela frente. Pelas costas, nada.
- **Guerra sem Fim.** Os Soldados Mortos que caem levantam de novo depois de 12 s.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Escudada** | 1 | Leque, 0,6 s | 3 s | 10% | Bate com o escudo na frente dele. |
| **Montante Partido** | 1 | Círculo, 1 s | 7 s | 18% | Desce o montante quebrado num círculo na frente dele. Quem é pego fica atordoado por 0,5 s. *Atordoado.* |
| **Paredão** | 1 | **Parede que anda**, 1,2 s | 12 s | 12% | Ergue o escudo e chama os mortos para a fileira: uma parede de escudos atravessa o pátio de um lado ao outro, com um vão. Quem não acha o vão é empurrado até a borda. *Empurrão.* |
| **Toque de Guerra** | 1 | Sem marca | 20 s | — | Bate o montante no escudo, e 3 Soldados Mortos levantam do chão. |
| **Chuva de Brasas** | 2 | Chuva que fica, 1,4 s | 14 s | 15% | A juba de fogo solta brasas, que caem nos círculos marcados e deixam o chão queimando por 4 s. *Queimadura.* |
| **Grito do Escudo** | 3 | Roda, 1,2 s | 12 s | 10% | O rosto de lava do escudo grita por socorro: uma roda em volta dele, que empurra e deixa lento. *Empurrão, Lentidão.* |
| **Vila em Chamas** | 3 | **Metade que fica**, 1,8 s | 16 s | 25% | Metade do pátio vira a vila em chamas que ninguém salvou e continua queimando por 5 s. A cada vez, muda de lado. *Queimadura.* |

**Ponto fraco.** As costas: o escudo só protege a frente. Quando o Kazan chama a atenção dele, Karzog dá as costas para o herói.

**Ajudantes.** Soldados Mortos dos Campos Escarlates: 3 a cada Toque de Guerra, no máximo 6. São fracos, mas levantam de novo enquanto Karzog estiver de pé.

**Kazan** (fase 2). Karzog oferece a ele a força da raiva: "Deixa ela crescer, garoto." Kazan larga o machado no chão, de propósito, e fica 5 s parado. Depois o pega de volta e passa a causar 20% a mais até o fim da luta.

## Gula: Castelo Afundado

### Bulgor, o Inchado

*Alto Demônio da Gula · nível 54 · Ala do Lamaçal*

**A sala.** Um lamaçal dentro do castelo, com ilhas de terra seca. As poças rasas deixam todo mundo lento, e as touceiras de junco escondem como o trigo.

**O padrão.** Emboscada: fica parado dentro da água, esperando. Usa a língua em quem fica longe e engole quem chega perto. Quando o herói foge para a terra seca, pula atrás dele.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Fome** | 100% da vida | Come tudo o que chega perto. |
| 2. **A Vila Afunda** | 50% da vida | A vila das costas dele desaba na água. Mais leve, ele pula mais vezes, e o Engolir pede 12 toques para escapar. |

**Bônus.**

- **Barriga sem Fundo.** Tudo o que ele engole cura 5% da vida dele: girinos, sapos e o herói.
- **Couro de Lodo.** Dentro da água, leva 30% menos dano.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Língua** | 1 | Linha, 0,7 s | 5 s | 10% | A língua comprida sai em linha reta e puxa quem pegar até a boca. *Puxão.* |
| **Engolir** | 1 | Leque, 1 s | 12 s | 5% por s | Abre a boca enorme na frente dele. Quem é pego é engolido e perde 5% da vida por segundo até escapar: tocando rápido 8 vezes, ou quando alguém bate na barriga dele. *Preso.* |
| **Barrigada** | 1 | **Círculo que segue o herói**, 0,8 s | 10 s | 22% | Pula alto, e a sombra dele segue o herói pelo chão. Quando a sombra para, ele cai de barriga ali. O chão treme, e quem está perto fica lento. *Lentidão.* |
| **Arroto** | 2 | **Leque que fica**, 1 s | 14 s | 12% | Arrota na frente dele um bafo verde e podre, que fica no ar por 5 s e envenena quem passa. *Veneno.* |
| **Girinos** | 2 | **Chuva**, 1,2 s | 20 s | 8% | Cospe 4 girinos para o alto, que caem nos círculos marcados. Os que ficam 15 s na água viram sapos, e ele come os sapos para se curar. |

**Ponto fraco.** A terra seca: fora da água, ele perde o Couro de Lodo, e uma Barrigada na terra o deixa de barriga para cima por 2 s.

**Ajudantes.** Girinos: 4 de cada vez, a partir da fase 2. Caem com um golpe, mas, se ficarem 15 s na água, viram sapos.

**Dona Berta** (fase 1). Quando o herói é engolido, ela corre e bate na barriga do sapo com a frigideira: "Cospe, sapo mal-educado!" É o jeito mais rápido de escapar.

### Vessa, a Sanguessuga

*Alta Demônia da Gula · nível 54 · Ala do Bosque Afogado*

**A sala.** Árvores mortas dentro da água rasa, com uma poça de sangue no meio. As árvores seguram os tiros e o fio vermelho.

**O padrão.** Foge e drena: luta de longe, liga o fio e espalha os gomos pelo caminho. Quando o herói chega perto, afunda na poça de sangue e sobe longe dele.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Bruxa** | 100% da vida | Rouba vida de longe, com um fio só. |
| 2. **O Capuz Abre** | 50% da vida | O capuz de anéis abre: agora são dois fios de uma vez, e ela some na poça de sangue. |

**Bônus.**

- **Coração Roubado.** O coração no buraco do peito bate e a cura 1% da vida por segundo. Cada crítico do herói faz o coração falhar e para a cura por 4 s.
- **Sede.** Toda a vida que ela rouba vira vida dela.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Fio Vermelho** | 1 | **Fio**, 0,8 s | 9 s | 3% por s | Um fio de sangue liga a garra dela ao herói e rouba 3% da vida por segundo. Quebra atrás de uma árvore, ou quando o herói se afasta bastante. |
| **Mordida de Lampreia** | 1 | Leque, 0,6 s | 4 s | 12% | A boca de lampreia morde na frente dela. *Sangramento.* |
| **Gomos** | 1 | **Círculo que fica**, 1 s | 11 s | 10% | Solta 3 gomos de sanguessuga perto do herói. Eles ficam no chão por 6 s, mordendo quem pisa. *Sangramento.* |
| **Transfusão** | 2 | Zona inteira, 1,6 s | 18 s | 15% | Puxa o sangue da zona inteira. Só atrás de uma árvore não pega. |
| **Mergulho no Sangue** | 2 | **Círculo em ordem**, 0,9 s | 12 s | 3 × 10% | Afunda na poça de sangue e sobe 3 vezes perto do herói, na ordem dos números. |

**Ponto fraco.** As árvores: atrás delas, o fio quebra e a Transfusão não pega. Cada fio quebrado a deixa tonta por 1 s.

### Vorag

*Arquidemônio da Gula · nível 56 · Cozinha Afundada*

**A sala.** A cozinha no alto do castelo, alagada até o joelho, com um caldeirão gigante no meio, que segura os tiros. A cada fase, a água sobe.

**O padrão.** Não sai do caldeirão, no meio da cozinha: tudo sai dele para fora, e quem chega perto apanha da concha. A cada 15 s, para para comer, e a boca da barriga fica aberta.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cozinheiro** | 100% da vida | Luta com a concha e o caldeirão, chorando enquanto come. |
| 2. **A Fome** | 66% da vida | A água sobe até a cintura e deixa todo mundo mais lento, e as gavinhas acordam. |
| 3. **O Brejo** | 33% da vida | A água sobe da borda para o meio, e a cozinha seca encolhe até a ilha do caldeirão. |

**Bônus.**

- **Nada Enche.** A cada 15 s, para e come o que tiver perto (pedaços da casa, musgo e os próprios ajudantes) e cura 4%. Um ajudante comido cura 8%.
- **Pança de Ferro.** Não é empurrado e não fica tonto.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Conchada** | 1 | Leque, 0,9 s | 4 s | 15% | Bate com a concha de pau gigante na frente dele. |
| **Caldeirão Fervendo** | 1 | Chuva que fica, 1,3 s | 12 s | 14% | Vira o caldeirão: o ensopado fervendo cai nos círculos marcados e deixa poças quentes por 4 s. *Queimadura.* |
| **Banquete** | 1 | Sem marca | 20 s | — | Chama 4 Comilões, bocas do brejo com pernas, que correm atrás de comida. |
| **Mordida da Fome** | 2 | Linha, 1,2 s | 14 s | 25% | Avança de boca aberta em linha reta e cura o mesmo que tirar. |
| **Gavinhas** | 2 | **Cruz que cresce**, 1 s | 12 s | 14% | As gavinhas pretas, cheias de boquinhas, saem dele em cruz e crescem até a borda, agarrando quem estiver no caminho. *Lentidão.* |
| **O Brejo Sobe** | 3 | **Zona inteira que fecha**, 2 s | 20 s | 20% | A água funda sobe da borda para o meio. Só a ilha em volta do caldeirão fica seca; quem fica na água é puxado para o fundo e cuspido na margem. |

**Ponto fraco.** A boca da barriga: quando ele para para comer, ela fica aberta, e os golpes ali causam 50% a mais. E os Comilões derrubados longe dele não viram comida.

**Ajudantes.** Comilões: 4 a cada Banquete. Mordem pouco, mas, se chegarem perto dele, viram comida.

**Dona Berta** (fase 3). Antes da fase 3, ela serve a ele o ensopado de quando tinha seis anos. Vorag para de comer, chora e fica parado por 6 s, e o Nada Enche acaba até o fim da luta.

## Ganância: Cidadela de Ouro

### Kobrix, o Cobrador

*Alto Demônio da Ganância · nível 64 · Ala do Cartório*

**A sala.** Corredores estreitos entre pilhas de livros-caixa, que seguram os tiros.

**O padrão.** Cobra com juros: quanto mais dívida o herói tem, mais forte vem o próximo golpe. Risca o chão, carimba em volta dele e lê a conta linha por linha; quando a dívida está alta, fecha o livro.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cobrador** | 100% da vida | Anda nas pernas de pau e anota tudo. |
| 2. **Os Quatro Braços** | 50% da vida | Quebra as pernas de pau e anda nos quatro braços, baixo e rápido. Agora ele penhora e fecha a conta. |

**Bônus.**

- **Conta Aberta.** Cada golpe que o herói leva vira uma dívida no livro: +10% no próximo golpe dele, até +50%. Ficar 6 s sem levar dano zera a conta.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Pisão** | 1 | Círculo, 0,6 s | 3 s | 9% | Pisa com a perna de pau onde o herói está. |
| **Pena Vermelha** | 1 | **Linha que fica**, 0,8 s | 7 s | 10% | Risca no chão uma linha de tinta vermelha, que fica molhada por 5 s. Quem é pego, ou pisa nela, fica marcado por 6 s, e cada dívida dele conta em dobro. *Marca.* |
| **Lanterna de Tinteiro** | 1 | **Leque que vai e volta**, 0,8 s | 6 s | 12% | Balança a lanterna de fogo verde na frente dele, para um lado e de volta para o outro. *Queimadura.* |
| **Cobrança** | 1 | **Linhas em ordem**, 1,1 s | 11 s | 14% | Abre o livro-caixa e lê a conta em voz alta: as linhas de letras vermelhas atravessam o corredor uma de cada vez, na ordem dos números. |
| **Penhora** | 2 | **Leque em ordem**, 0,9 s | 16 s | 4 × 6% | Os quatro braços carimbam em volta dele, um lado de cada vez, na ordem dos números. Quem é carimbado tem a habilidade forte penhorada: o botão fica trancado por 8 s. *Trancado.* |
| **Fechamento do Mês** | 2 | **Parede que fecha**, 2 s | 22 s | 20% | Fecha o livro: as duas capas vêm dos lados como duas paredes e cobram 4% por dívida anotada, até 20%. Só o vão do meio, onde as capas não se encostam, não pega. |

**Ponto fraco.** Pagar em dia: 6 s sem levar dano zeram a conta. E, empurrado contra uma pilha de livros nas pernas de pau, ele cai e fica tonto por 2 s.

**Moll** (fase 1). Uma vez em cada fase, ela rouba a pena dele: "Assina aqui... ué, cadê a pena?" Por 10 s, ele não anota dívida nenhuma.

### Midra, a Moedeira

*Alta Demônia da Ganância · nível 64 · Ala da Casa da Moeda*

**A sala.** Fornalhas e bigornas entre montes de moedas. As bigornas seguram os tiros, e os montes de moedas escondem como o trigo.

**O padrão.** Martela no ritmo da forja: um, dois, três, e de novo. Cada golpe deixa mais moedas no chão, e cada moeda a deixa mais dura: quanto mais a luta demora, mais cheia de moedas fica a sala.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Cunhadora** | 100% da vida | Martela e cospe moedas. |
| 2. **A Boca Abre** | 50% da vida | A moeda do corpo racha mais, a boca de dentes abre, e ela tenta cunhar o herói. |

**Bônus.**

- **Casco de Moedas.** Cada moeda no chão dá a ela 2% de defesa, até 30%.
- **Baba de Ouro.** Por onde anda, deixa um rastro de ouro derretido, que queima por 3 s.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Martelo de Cunhar** | 1 | Círculo, 0,9 s | 5 s | 16% | Bate o martelo de cunhar onde o herói está, soltando faíscas. |
| **Moeda Quente** | 1 | **Tiros que quicam**, 0,9 s | 10 s | 8% | Cospe 5 moedas em brasa, que quicam nas paredes e nas bigornas até esfriar. Onde param, ficam no chão. |
| **Tenaz em Brasa** | 1 | Linha que vai e volta, 0,8 s | 7 s | 14% | Estica a tenaz em linha reta, com a moeda em brasa na ponta, e a puxa de volta. *Queimadura.* |
| **Cunhagem** | 2 | **Xadrez em ordem**, 1,4 s | 15 s | 12% | O chão vira uma forma de cunhar: os quadrados com 1 descem como prensas, e os com 2 logo depois. Quem é pego vira moeda por 2 s, sem poder se mexer. *Preso.* |
| **Fornalha** | 2 | **Roda que cresce**, 1,2 s | 13 s | 18% | Abre a boca de dentes, e o calor da fornalha sai numa roda que cresce até a metade da sala. *Queimadura.* |

**Ponto fraco.** As moedas frias: cada uma que o herói pega vale ouro e tira 2% da defesa dela. Ganância contra ganância.

**Moll** (fase 1). Ela corre atrás das moedas frias ("Isso aqui é meu, né?") e tira 2 do chão a cada 10 s.

### Mamrak

*Arquidemônio da Ganância · nível 66 · Cofre do Topo*

**A sala.** O cofre no alto da cidadela, com uma balança gigante e estátuas de ouro de gente de verdade. As estátuas seguram os tiros e são o abrigo do Leilão.

**O padrão.** Não luta de perto: paga para os outros lutarem. Fica longe, atrás das estátuas, joga com a sorte do herói e, quando perde, aposta mais alto.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Nobre** | 100% da vida | Luta de longe, com as seis mãos. |
| 2. **A Oferta** | 66% da vida | Para a luta e oferece 10 mil moedas para o herói ir embora. Um baú aparece no meio do cofre: tocar nele é aceitar, e o herói vira estátua de ouro, num fim de brincadeira ("Tudo tem preço."). Para recusar, é só voltar a lutar. |
| 3. **O Leilão** | 33% da vida | A máscara de ouro racha, e ele põe o cofre inteiro em leilão. |

**Bônus.**

- **Tudo Tem Preço.** Uma vez em cada fase, quando apanha muito, paga para não apanhar: ergue um escudo de moedas que segura 10% da vida dele.
- **Mãos de Ladrão.** A cada 15 s, uma das seis mãos rouba o combo do herói, e o dano a mais do combo volta a zero.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Troco** | 1 | **Tiros**, 0,6 s | 3 s | 8% | Joga o troco: 3 moedas em leque, de uma vez. |
| **Balança** | 1 | **Círculo com finta**, 1,1 s | 7 s | 18% | Pesa o herói: um círculo embaixo de cada prato da balança. Só o do prato mais pesado, o que enche, cai de verdade. |
| **Toque de Ouro** | 1 | **Linha que segue o herói**, 0,9 s | 9 s | 12% | Aponta o dedo, que segue o herói por 1 s e para: o toque sai em linha reta. Quem é pego fica dourado e lento; no terceiro toque, vira estátua por 2 s. *Lentidão.* |
| **Estátuas** | 1 | Sem marca | 22 s | — | Acorda 2 Estátuas de Ouro, gente que ele transformou, para lutar por ele. |
| **Bolsa Aberta** | 2 | **Anel que fecha**, 1 s | 12 s | 8% | Abre a bolsa: um anel de moedas vem da borda e fecha até ele, puxando o herói e as moedas do chão. Fique bem perto dele ou atravesse o anel com a esquiva. *Puxão.* |
| **Cara ou Coroa** | 2 | **Metade com finta**, 1,6 s | 15 s | 25% | Joga a moeda para o alto e marca as duas metades da zona. Quando a moeda cai, só a metade dela, cara ou coroa, enche e apanha. |
| **Leilão** | 3 | Zona inteira, 2 s | 22 s | 28% | "Dou-lhe uma, dou-lhe duas..." A cada batida do martelo, a marca enche um terço. No "três", a zona inteira apanha, menos atrás das estátuas. |

**Ponto fraco.** As estátuas: cada Estátua de Ouro derrubada volta a ser gente por um instante e foge, e Mamrak perde 5% da vida junto.

**Ajudantes.** Estátuas de Ouro: 2 de cada vez, lentas e duras. Derrubadas, voltam a ser gente e fogem.

**Moll** (fase 2). Na Oferta, ela descobre que ele é o Zenji da Casa do Beco ("...Zenji? O da casa?"). Ela rouba a chave do cofre de uma das mãos dele, e o Tudo Tem Preço acaba até o fim da luta.

## Soberba: Torre de Obsidiana

### Seraphel, o Espelho

*Alto Demônio da Soberba · nível 74 · Ala dos Espelhos*

**A sala.** Um salão cercado de espelhos altos, que seguram os tiros. No chão de vidro, só quem é de verdade tem sombra.

**O padrão.** Espelha o herói: fica do outro lado da sala, sempre na mesma distância, e responde a cada habilidade com a mesma, logo depois. Quem ataca sem pensar apanha do próprio golpe.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Espelho** | 100% da vida | Copia o que vê o herói fazer. |
| 2. **O Salão** | 50% da vida | O rosto de espelho racha mais, e ele se divide em cópias. |

**Bônus.**

- **Cópia Perfeita.** Copia a simples, a forte e a ult do herói, mas só depois de ver o herói usar cada uma nesta luta. A energia da ult dele enche como a do herói.
- **Vaidade.** Cada crítico do herói racha o rosto dele, e ele para por 1,5 s para se olhar no espelho de mão.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Arma Espelhada** | 1 | **Cópia**, 0,5 s | 2 s | 8% | Ataca com uma cópia de vidro da arma do herói, como o ataque normal dele. |
| **Reflexo da Simples** | 1 | **Cópia**, 0,6 s | 5 s | 10% | A simples do herói, copiada. |
| **Reflexo da Forte** | 1 | **Cópia**, 0,9 s | 12 s | 16% | A forte do herói, copiada. |
| **Reflexo da Ult** | 1 | **Cópia**, 1,5 s | 30 s | 28% | A ult da arma do herói, copiada, quando a energia dele enche. |
| **Asas de Cacos** | 1 | **Tiros que vão e voltam**, 0,9 s | 9 s | 10% | Sacode as asas: os cacos de espelho voam longe e voltam para as asas pelo mesmo caminho. *Sangramento.* |
| **Reflexo Partido** | 2 | **Linhas que quicam**, 1,2 s | 14 s | 14% | Os espelhos da sala jogam de um para o outro o reflexo partido do rosto dele: 3 faixas que quicam de espelho em espelho. |
| **Salão dos Reflexos** | 2 | Sem marca | 25 s | — | Vira 3 iguais. As cópias não têm sombra, quebram com um golpe e repetem os golpes dele, com a metade do dano. |

**Ponto fraco.** Guardar as habilidades: o que ele não viu, ele não copia. E cada crítico o faz parar para se olhar.

**Ajudantes.** As cópias do Salão dos Reflexos: 2 de cada vez, a partir da fase 2.

**Kazan** (fase 2). No Salão dos Reflexos, ele olha para o chão ("O que tem sombra é o que apanha.") e sempre vai no de verdade, que fica com a atenção presa nele.

### Varion, o Cavaleiro sem Rosto

*Alto Demônio da Soberba · nível 74 · Pátio das Ordens*

**A sala.** Um pátio com estandartes da Aurora rasgados e colunas de obsidiana. As colunas seguram os tiros e a luz.

**O padrão.** Sempre a mesma ordem: corte, corte, avançar, fenda, e de novo. Quem decora a ordem sabe o que vem. Na fase 2, a Luz Fria entra no fim da ordem.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Cavaleiro** | 100% da vida | Luta em ordem, golpe a golpe, sempre no mesmo ritmo. |
| 2. **A Luz Vaza** | 50% da vida | A armadura racha mais, e a luz fria vaza pelos cristais dos ombros. |

**Bônus.**

- **Feito de Luz.** As habilidades de Luz curam Varion, em vez de machucar.
- **Não Sente Dor.** Não sofre sangramento, veneno nem queimadura.
- **Ordens.** A cada 30 s, para por 2 s com a cabeça inclinada, como quem ouve alguém. Nesse tempo, leva 50% a mais.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Corte Ordenado** | 1 | Leque, 0,7 s | 3 s | 12% | Um corte de espada na frente dele, sempre no mesmo ritmo. |
| **Ordem de Avançar** | 1 | **Linha em ordem**, 1 s | 9 s | 2 × 12% | Avança duas vezes em L, como o cavalo no tabuleiro: as duas faixas têm números. Atravessa os estandartes e só para nas colunas. |
| **Fenda de Luz** | 1 | **Linha que anda**, 1,2 s | 11 s | 16% | A fenda do elmo abre, e uma faixa de luz fria anda pelo pátio, de uma borda à outra. Atrás de uma coluna, não pega. *Lentidão.* |
| **Luz Fria** | 2 | **Xadrez**, 1,4 s | 13 s | 14% | O pátio vira um tabuleiro, e a luz fria, sem cor nenhuma, cai em todas as casas de uma cor. Fique nas da outra. |
| **Escudeiros sem Rosto** | 2 | Sem marca | 22 s | — | Chama 2 Escudeiros sem Rosto: armaduras vazias, com a mesma luz por dentro. |

**Ponto fraco.** As Ordens: quando ele para para ouvir, leva 50% a mais. E nada de Luz: o ataque normal e as outras habilidades machucam.

**Ajudantes.** Escudeiros sem Rosto: 2 de cada vez, a partir da fase 2. Armaduras vazias, com luz por dentro.

**Akari** (fase 1). Na primeira vez que ela usa a luz contra ele, Varion se cura. Ela percebe na hora ("Ele... gosta da luz?") e passa a só cuidar do herói.

### Lucendra

*Arquidemônia da Soberba · nível 76 · Topo da Torre*

**A sala.** Um círculo de obsidiana acima das nuvens. A borda é o vazio: quem cai volta pelo vento, mas perde 10% da vida.

**O padrão.** Fica no meio da torre, no ar, e luta de longe: espirais de vidro negro, preces embaixo do herói e o vento empurrando para a borda. Perto dela, quase nada pega.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **A Sacerdotisa** | 100% da vida | Reza e atira do alto, sem pressa. |
| 2. **O Céu Abre** | 66% da vida | As nuvens abrem, e o vento das asas sopra para a borda. |
| 3. **A Véspera** | 33% da vida | Ela lembra da noite em que aceitou, e a torre inteira escurece. |

**Bônus.**

- **Ouvidos da Deusa.** Ela conhece as orações da Akari palavra por palavra: cada cura da Akari no herói cura Lucendra também.
- **Olhos da Deusa.** Vagalumes dourados voam em volta dela, e cada um tira 10% do dano que ela leva, até 5. Um golpe derruba um vagalume.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Espiral de Obsidiana** | 1 | **Tiros que giram**, 0,9 s | 5 s | 10% | As seis asas soltam cacos de vidro negro numa espiral, que gira em volta dela. |
| **Prece Invertida** | 1 | **Círculo que cresce**, 1,1 s | 8 s | 16% | Reza o rosário preto ao contrário: um círculo nasce embaixo do herói e cresce a cada conta. Quem é pego fica amaldiçoado por 6 s. *Maldição.* |
| **Ajoelhe** | 1 | **Anel**, 1 s | 10 s | 10% | Abre as seis asas: um anel de sombra em volta dela. Bem perto dela, não pega. Quem é pego cai de joelhos por 1 s. *Atordoado.* |
| **Vagalumes** | 1 | Sem marca | 25 s | — | Chama de volta os vagalumes dourados, até 5. |
| **As Nuvens Abrem** | 2 | **Linhas que andam**, 1,6 s | 15 s | 20% | As nuvens abrem em faixas, e a luz do eclipse anda pela torre de uma borda à outra. Fique no vão entre as faixas. |
| **Vento das Asas** | 2 | **Metade**, 1,4 s | 14 s | 10% | Bate as seis asas: o vento varre metade da torre e empurra para a borda. *Empurrão.* |
| **Eu Aceitei** | 3 | Zona inteira, 2,2 s | 22 s | 32% | A zona inteira apanha, menos embaixo das asas dela: o único lugar seguro é ao lado dela. |

**Ponto fraco.** Os vagalumes: derrubados, deixam de protegê-la. E, na fase 3, o lugar mais seguro é bem perto dela.

**Ajudantes.** Vagalumes dourados, os olhos da Deusa: até 5. Não atacam; só protegem.

**Akari** (fase 3). Ela ouve Lucendra rezar as orações dela, palavra por palavra. Na fase 3, para de usar as orações da Igreja e reza com as próprias palavras: as curas dela voltam a ser só do herói, e o Ouvidos da Deusa acaba.

## O Rei: Castelo do Eclipse

### Diabolus

*Rei Demônio · nível 88 · Sala do Trono*

**A sala.** Uma sala enorme sob a lua de sangue, com as espadas dos heróis antigos fincadas no chão. O trono faz sombra, e a sombra é o abrigo da Lua de Sangue.

**O padrão.** Luta como o herói que foi: lê o herói, esquiva das habilidades fortes e pune quem ataca sem pensar. Na fase 2, cada golpe da espada abre caminho para um da coroa.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **Julius** | 100% da vida | Luta como o espadachim que foi, só com a espada. |
| 2. **A Coroa** | 60% da vida | Entre uma fase e a outra, cantarola a canção de ninar de Aurora. Depois, luta com o poder da coroa. |
| 3. **Antes que Ela Venha** | 15% da vida | Para de se defender: "Rápido. Antes que ela venha." |

**Bônus.**

- **O Herói que Foi.** Tem a esquiva do herói, com 2 cargas que voltam em 6 s, e a usa para escapar das habilidades fortes.
- **A Mão que Hesita.** Uma vez na luta, o golpe que derrubaria o herói para no ar ("Ainda não."), e o herói fica com 1 de vida.
- **Proteção da Coroa** (fase 2). Os efeitos ruins duram a metade nele.

**Golpes.** Em negrito, as marcas que nenhum outro chefe tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Esgrima de Julius** | 1 | **Leque que segue o herói**, 0,6 s | 4 s | 3 × 10% | Três cortes rápidos da espada longa. Entre um e outro, ele vira para onde o herói está, e cada corte tem a sua marca. |
| **Guarda Antiga** | 1 | Leque, 1 s | 9 s | 14% | Fica em guarda por 1 s, com a espada na frente. Quem ataca de frente nessa hora é aparado e leva o corte de volta. |
| **Investida da Aurora** | 1 | Linha, 0,8 s | 8 s | 18% | Avança em linha reta com a espada na frente, como o herói que ele foi. |
| **Coroa de Raios** | 2 | **Cruz que gira**, 1,2 s | 10 s | 22% | Os raios da coroa disparam em cruz, a partir dele, e giram um quarto de volta. Ande junto com o vão entre eles. *Queimadura.* |
| **Canção de Ninar** | 2 | Roda, 1,5 s | 18 s | — | Cantarola a canção de ninar de Aurora. Quem está perto fica com sono, 50% mais lento por 4 s. *Lentidão.* |
| **Reis Passados** | 2 | **Linhas que vão e voltam**, 1,3 s | 16 s | 16% | As espadas dos heróis antigos saem do chão, atravessam a sala em 4 linhas marcadas e voltam para o lugar delas. |
| **Lua de Sangue** | 2 | **Zona inteira que anda**, 2 s | 20 s | 30% | A lua de sangue atravessa o céu e queima a sala inteira. Só a sombra do trono não pega, e a sombra anda pelo chão junto com a lua. |

**Ponto fraco.** A falha de herói: depois da Investida da Aurora, ele fica 1,5 s de costas, sem esquiva, como todo herói que avança demais.

**Piaro** (fase 2). Ele acerta a coroa com a lança que Julius guardou por 45 anos, e Diabolus fica tonto por 3 s: "Você veio buscar, Piaro."

