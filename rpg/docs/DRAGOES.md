# Os Altos Dragões

> Gerado a partir dos dados do jogo por `ferramentas/.../GerarDragoes.kt`. Não edite à mão:
> mude os dados em `core/.../combate/Dragoes.kt` e `Especializacoes.kt` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.

Os dragões perderam a Guerra do Céu contra Paimon e juraram nunca mais lutar no mundo dos homens. Mas cada um pode dar o seu coração, o **Coração do Dragão**, a um mortal por ciclo. O herói escolhe um dos 4 antes do Castelo do Eclipse e vence a prova dele; depois disso, os outros três o recusam. A história de cada um está em [HISTORIA.md](HISTORIA.md#os-4-altos-dragões). Os números são *sugestão*, para acertar depois de jogar.

![Os 4 Altos Dragões](prova-visual/dragoes.png)

## Como é a prova

- **Um duelo.** O herói vai sozinho; os companheiros só assistem. É uma luta com chefe, com as mesmas marcas no chão e as mesmas regras de justiça (veja [CHEFES.md](CHEFES.md#como-funciona)), e mais uma regra própria de cada dragão.
- **O dragão segura a força.** Nenhum golpe dele tira mais de 25% da vida do herói, e nenhum rouba vida.
- **"Basta!"** Quando a vida do dragão chega a 33%, ele para e dá o coração. O herói não mata o dragão: vencer é aguentar até ali.
- **Ninguém morre.** Se o herói cair, o dragão para a luta, e dá para tentar de novo sem perder nada.
- **O nível.** O dragão mede a força pelo herói: a prova é no nível do herói, e nunca abaixo do nível da tabela.
- **As marcas.** Cada dragão tem marcas que nenhum chefe nem outro dragão tem, a não ser o círculo, a linha e o leque parados dos monstros comuns.

## Resumo

| Dragão | Onde | Nível | Testa | A regra | Marcas só dele |
| --- | --- | --- | --- | --- | --- |
| **Voltheron**, o Dragão da Tempestade | Pico da Tempestade, Montes de Ferro | 42 | A coragem | Não fuja. | Leque que gira, Leque com finta, Linha que quica, Chuva que cresce, Metade que anda |
| **Nerissa**, a Dragoa das Marés | Gruta das Marés, Costa das Gaivotas | 50 | A compaixão | Salve os pescadores. | Metade que vai e volta, Tiros que seguem o herói, Anel que gira, Círculo que quica, Zona inteira que cresce |
| **Hjalmira**, a Dragoa do Gelo | Palácio de Gelo, Tundra de Cristal | 66 | A verdade | Ache a verdadeira. | Leque que cresce, Xadrez que cresce, Parede que gira, Zona inteira com finta |
| **Ignavar**, o Dragão do Fogo | Coração do Vulcão, Terras de Cinza | 82 | A resistência | Aguente. | Roda que fica, Linha que cresce, Tiros que ficam, Chuva que fecha, Cruz |

## Voltheron, o Dragão da Tempestade

*A coragem · nível 42 · Pico da Tempestade, Montes de Ferro*

**O covil.** O topo da montanha: um platô de pedra sem árvores, debaixo da tempestade. Três pedras de ferro saem do chão e chamam os raios: um raio marcado perto de uma pedra cai nela, e não no herói. A borda é um penhasco, e o vento empurra para lá.

**A regra.** Não fuja. Voltheron respeita quem não foge: longe dele por mais de 5 s, ele ruge "COVARDE!", e o próximo raio cai em cima do herói, mesmo perto de uma pedra de ferro. Sair da zona acaba a prova. Na primeira vez que a vida do herói acaba, ele grita "LEVANTA!", e o herói levanta com 25% da vida.

**O padrão.** Luta de perto, com as garras e a cauda, e deixa a tempestade cuidar de quem fica longe: os raios caem sempre longe dele. Nunca solta o sopro. Quando enche o peito, é só para assustar, e quem foge do sopro corre para a cauda.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Trovão** | 100% da vida | Testa o herói com as garras e a cauda. A tempestade só ronca. |
| 2. **A Tempestade** | 66% da vida | Abre as asas e chama a tempestade: os raios caem pelo platô inteiro, menos perto dele, e o vento sopra para a borda. |
| 3. **Basta!** | 33% da vida | Para, com o sopro preso na garganta, e dá o coração. |

**Bônus.**

- **Senhor do Céu.** Os raios nunca caem perto dele: quanto mais longe dele, mais raios.
- **Asas Abertas** (fase 2). Fica 20% mais rápido, e cada raio que cai perto do herói deixa Voltheron mais bravo: +10% de dano por 3 s.

**Golpes.** Em negrito, as marcas que nenhum chefe nem outro dragão tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Garra do Trovão** | 1 | Leque, 0,6 s | 3 s | 9% | Um golpe de garra na frente dele, rápido como o trovão. |
| **Chicote da Cauda** | 1 | **Leque que gira**, 0,9 s | 8 s | 12% | A cauda varre em volta dele, como um ponteiro. Ande no mesmo sentido que ela. *Empurrão.* |
| **Sopro Contido** | 1 | **Leque com finta**, 1,2 s | 12 s | 14% | Enche o peito, e aparecem duas marcas: o leque enorme do sopro, na frente, e o da cauda, atrás. Ele nunca solta o sopro: só a marca da cauda enche e cai. Quem foge do sopro corre para a cauda. |
| **Raio Saltador** | 1 | **Linha que quica**, 0,9 s | 10 s | 12% | Um raio cai numa pedra de ferro e salta de pedra em pedra, riscando o chão entre elas. Quem é pego fica tonto por 0,5 s. *Atordoado.* |
| **Chuva de Raios** | 2 | **Chuva que cresce**, 1,4 s | 15 s | 16% | As nuvens baixam: os círculos crescem pelo platô, longe dele, e os raios caem todos juntos. Perto de uma pedra de ferro, o raio vai para a pedra. |
| **Vendaval** | 2 | **Metade que anda**, 1,4 s | 14 s | 10% | Bate as asas: o vento varre o platô de um lado ao outro e empurra para a borda. *Empurrão.* |

**Ponto fraco.** A coragem: depois de cada Sopro Contido, ele fica 2 s de peito aberto. Quem ficou na frente dele, sem fugir do sopro, acerta com 50% a mais.

**Coração da Tempestade.** O que o herói ganha com o coração de Voltheron:

- **Nos golpes:** Os golpes dão choque: a cada 5 golpes que acertam, um raio pula do alvo para até 2 inimigos perto, com 50%.
- **O poder:** Bate mais alto que qualquer coroa: uma vez por luta, quando a vida cai abaixo de 25%, um trovão sai do herói, com 200% em volta, e ele fica 3 s sem levar dano.
- **Na ult:** A ult vira raio e atordoa por 1 s quem ela acertar.
- **Nas armas:** O metal fica branco como as escamas dele, com veias de raio douradas. A empunhadura ganha escamas de ouro, como a coroa, e faíscas pulam em volta.
- **No fim:** As chuvas lavam os Campos Escarlates, e anões e humanos fazem as pazes. Os ventos levam os barcos.

## Nerissa, a Dragoa das Marés

*A compaixão · nível 50 · Gruta das Marés, Costa das Gaivotas*

**O covil.** Uma gruta do mar, com poças, pedras altas e a água funda no fundo, onde ela descansa. A maré sobe a luta inteira: a água deixa lento, e só as pedras altas ficam secas até o fim.

**A regra.** Salve os pescadores. Três pescadores estão presos nas redes, no fundo da gruta, e a maré sobe até um de cada vez, quando a vida dela chega a 85%, 65% e 45%. O herói tem 15 s para soltar o pescador: é só ficar 1 s do lado dele. Enquanto o herói solta um pescador, ela não ataca. Se a água cobre um pescador, ela mesma para a luta, salva o pescador e se cura 15%.

**O padrão.** Luta como a maré: vem, bate três vezes e volta para a água funda, onde descansa 3 s. Nunca ataca quem está salvando alguém.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **Maré Baixa** | 100% da vida | A água só molha os pés. Ela ataca devagar, quase com pena. |
| 2. **A Maré Sobe** | 66% da vida | A água sobe até a cintura, e as ondas ficam maiores. |
| 3. **Basta...** | 33% da vida | Para, olhando os pescadores a salvo, e dá o coração. |

**Bônus.**

- **Mãe das Águas.** Na água funda, recupera 1% da vida por segundo.
- **Correnteza** (fase 2). As poças viram correnteza: na água, o herói é puxado devagar para o fundo da gruta.

**Golpes.** Em negrito, as marcas que nenhum chefe nem outro dragão tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Barbatana** | 1 | Leque, 0,6 s | 3 s | 8% | Um tapa de barbatana na frente dela. |
| **Ressaca** | 1 | **Metade que vai e volta**, 1,4 s | 12 s | 12% | A onda cobre metade da gruta e volta pelo mesmo caminho. Cuidado na volta. *Empurrão.* |
| **Bolhas de Espuma** | 1 | **Tiros que seguem o herói**, 0,8 s | 8 s | 8% | Sopra bolhas que flutuam atrás do herói e estouram quando param. Quem é pego fica molhado e lento. *Lentidão.* |
| **Sorvedouro** | 1 | **Anel que gira**, 1 s | 12 s | 10% | A água gira num anel em volta dela, com um vão que gira junto. Ande com o vão. Quem é pego é puxado para perto dela. *Puxão.* |
| **Pérola da Maré** | 2 | **Círculo que quica**, 0,9 s | 10 s | 12% | Cospe uma pérola enorme, que rola pela gruta e quica nas paredes e nas pedras. |
| **Maré Cheia** | 2 | **Zona inteira que cresce**, 1,8 s | 20 s | 18% | A água sobe das poças e cobre a gruta inteira. Só as pedras altas não pegam. |

**Ponto fraco.** As ondas: depois de três golpes, ela descansa 3 s na água funda, e é a hora de bater. E, a cada pescador que o herói salva, ela fica 3 s olhando, sem se defender, e leva 50% a mais.

**Coração das Marés.** O que o herói ganha com o coração de Nerissa:

- **Nos golpes:** Os golpes molham: os inimigos molhados ficam 15% mais lentos, e 5% do dano volta como vida.
- **O poder:** Sabe esperar a maré: depois de 3 s sem levar dano, o herói recupera 1% da vida por segundo.
- **Na ult:** A ult vira água: empurra os inimigos e cura o herói em 10% da vida.
- **Nas armas:** O metal fica azul-cobalto, com a borda branca e brilho de pérola, como ela. A empunhadura ganha escamas azul-escuras, e bolhas sobem em volta.
- **No fim:** A névoa dos lagos se abre pela primeira vez em séculos, e os pescadores de Brumal veem o fundo, com o templo afogado.

## Hjalmira, a Dragoa do Gelo

*A verdade · nível 66 · Palácio de Gelo, Tundra de Cristal*

**O covil.** Um salão de gelo com 6 espelhos altos, que seguram os tiros como pilares. O chão é liso: o herói escorrega um pouco quando para.

**A regra.** Ache a verdadeira. Em cada espelho mora um reflexo de Hjalmira, e ela ataca pelos reflexos: as marcas saem dos espelhos, nunca dela. Só a verdadeira tem sombra no chão. Bater num reflexo deixa o herói tonto por 0,5 s e racha o espelho.

**O padrão.** Fica longe, parada, e ataca pelos espelhos: cada golpe sai de um reflexo diferente. A cada 12 s, troca de lugar com um reflexo, e é preciso achar a sombra de novo.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Labirinto** | 100% da vida | Dois reflexos acordam nos espelhos. |
| 2. **As Lembranças** | 66% da vida | Os espelhos mostram lembranças congeladas, e os reflexos passam a 4. |
| 3. **Basta.** | 33% da vida | Para, e os reflexos somem um por um. Ela dá o coração. |

**Bônus.**

- **Sangue Frio.** Não fica lenta nem tonta: nada a apressa.
- **Mil Reflexos** (fase 2). Troca de lugar com um reflexo a cada 8 s, e não a cada 12.

**Golpes.** Em negrito, as marcas que nenhum chefe nem outro dragão tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Agulha de Gelo** | 1 | Linha, 0,6 s | 3 s | 8% | Uma agulha de gelo sai de um espelho, em linha reta. Nunca sai dela. |
| **Sopro do Reflexo** | 1 | **Leque que cresce**, 1 s | 9 s | 14% | Um reflexo sopra o frio: o leque nasce pequeno, no espelho, e cresce. Quem é pego fica lento. *Lentidão.* |
| **Geada** | 1 | **Xadrez que cresce**, 1,3 s | 14 s | 12% | O gelo cresce nos quadrados marcados, do meio para fora. Quem fica num deles fica preso por 1 s. *Preso.* |
| **Reflexos** | 1 | Sem marca | 20 s | — | Acorda 2 reflexos nos espelhos: até 2 na fase 1 e 4 na fase 2. |
| **Labirinto que Gira** | 2 | **Parede que gira**, 1,4 s | 16 s | 14% | Os espelhos giram em volta do salão como uma parede, com um vão. Ande junto com o vão. |
| **Lembrança Congelada** | 2 | **Zona inteira com finta**, 2 s | 20 s | 20% | Duas lembranças aparecem no chão, cada uma com o seu abrigo. Só uma é verdade: a que enche. Corra para o abrigo dela. |

**Ponto fraco.** A sombra: acertar a verdadeira faz os reflexos piscarem por 2 s, e nesse tempo ela leva 50% a mais.

**Coração do Gelo.** O que o herói ganha com o coração de Hjalmira:

- **Nos golpes:** Os golpes esfriam: o quarto golpe seguido no mesmo alvo o congela por 1 s. Num chefe, deixa lento.
- **O poder:** Não esquece nada: as marcas dos golpes dos inimigos ficam 20% mais tempo no chão para o herói.
- **Na ult:** A ult vira gelo e deixa os inimigos presos por 1,5 s.
- **Nas armas:** O metal fica branco-azulado como o gelo, com a borda de cristal. A empunhadura ganha escamas claras, e flocos de neve giram em volta.
- **No fim:** O gelo derrete as lembranças, e o mundo lembra de cada herói esquecido. As estátuas são dos heróis, não dos reis.

## Ignavar, o Dragão do Fogo

*A resistência · nível 82 · Coração do Vulcão, Terras de Cinza*

**O covil.** Uma caverna no meio do vulcão, com rios de lava e pilares de basalto. A lava queima. Os pilares seguram os tiros, e cada golpe grande dele racha um deles.

**A regra.** Aguente. No coração do vulcão, as poções fervem: o herói não usa poção nesta prova. E a lava que os golpes dele deixam no chão não esfria: quanto mais a luta demora, menos chão sobra. Quando a vida dele chega a um terço, ele quase solta o fogo inteiro, uma vez, e para.

**O padrão.** Não voa: anda devagar, arrastando as asas queimadas, e cada passo treme a caverna. Não descansa nem recua: emenda um golpe no outro, e cada golpe grande deixa mais lava no chão.

| Fase | Começa com | O que muda |
| --- | --- | --- |
| 1. **O Velho** | 100% da vida | Luta devagar, quase cansado. Mas cada golpe pesa. |
| 2. **A Fúria** | 66% da vida | Lembra da Guerra do Céu e acorda o vulcão: as pedras em brasa começam a cair do teto. |
| 3. **Basta!** | 33% da vida | Enche o peito, e a zona inteira acende, sem abrigo nenhum. No último instante, ele fecha a boca, para e dá o coração. |

**Bônus.**

- **Pele de Magma.** Não queima e não fica lento.
- **Mil Anos de Raiva** (fase 2). Ataca 20% mais rápido.

**Golpes.** Em negrito, as marcas que nenhum chefe nem outro dragão tem.

| Golpe | Fase | Marca | Recarga | Dano | O que faz |
| --- | --- | --- | --- | --- | --- |
| **Garra em Brasa** | 1 | Leque, 0,6 s | 3 s | 10% | Um golpe de garra em brasa na frente dele. *Queimadura.* |
| **Pisada do Vulcão** | 1 | **Roda que fica**, 1 s | 9 s | 12% | Pisa forte: o chão racha em volta dele, e a lava sobe pelas rachaduras e fica 4 s. *Queimadura.* |
| **Rio de Lava** | 1 | **Linha que cresce**, 0,9 s | 10 s | 14% | Abre uma fenda que cresce dele até a borda, e a lava corre por ela. *Queimadura.* |
| **Bolas de Lava** | 1 | **Tiros que ficam**, 0,9 s | 8 s | 10% | Cospe bolas de lava que caem em volta e viram poças, que ficam até o fim da prova. Os pilares seguram. |
| **O Vulcão Acorda** | 2 | **Chuva que fecha**, 1,5 s | 16 s | 16% | As pedras em brasa caem do teto, da borda para o meio: perto dele é o último lugar a cair. *Queimadura.* |
| **Asas Queimadas** | 2 | **Cruz**, 1,1 s | 12 s | 18% | Abre o que sobrou das asas: o fogo sai em cruz, para os quatro lados. Fique entre as faixas. *Queimadura.* |

**Ponto fraco.** As costas: depois de cada Pisada do Vulcão, ele fica 2 s preso na rachadura que abriu, e leva 50% a mais pelas costas.

**Coração do Fogo.** O que o herói ganha com o coração de Ignavar:

- **Nos golpes:** Os golpes queimam: o alvo perde mais 30% do dano em 3 s.
- **O poder:** Aguenta o pior: o herói recebe 15% menos dano, e as queimaduras não pegam nele.
- **Na ult:** A ult vira fogo e deixa o chão em brasa por 3 s.
- **Nas armas:** O metal fica negro como a obsidiana, com rachaduras de lava acesas. A empunhadura ganha escamas cor de carvão, e brasas sobem em volta.
- **No fim:** As forjas do mundo se acendem de novo, e as Terras de Cinza florescem: cinza vira adubo.

## A bênção: as classes com o dragão

O coração do dragão é uma especialização: a classe vira uma versão avançada, ligada ao dragão. Como o herói troca de classe quando troca de arma, vale para as 10 classes. Cada classe com o dragão tem o elemento dele nos golpes, 1 bônus a mais e 2 habilidades novas, uma simples e uma forte, que a proficiência 10 libera e que entram nas opções da montagem. As ults das armas ganham o elemento do dragão, e as armas mudam de cara.

### Os nomes

| Classe | Voltheron | Nerissa | Hjalmira | Ignavar |
| --- | --- | --- | --- | --- |
| **Espadachim** | Espadachim da Tempestade | Espadachim das Marés | Espadachim do Gelo | Espadachim do Fogo |
| **Lanceiro** | Lanceiro da Tempestade | Lanceiro das Marés | Lanceiro do Gelo | Lanceiro do Fogo |
| **Guerreiro** | Guerreiro da Tempestade | Guerreiro das Marés | Guerreiro do Gelo | Guerreiro do Fogo |
| **Guardião** | Guardião da Tempestade | Guardião das Marés | Guardião do Gelo | Guardião do Fogo |
| **Arqueiro** | Arqueiro da Tempestade | Arqueiro das Marés | Arqueiro do Gelo | Arqueiro do Fogo |
| **Caçador** | Caçador da Tempestade | Caçador das Marés | Caçador do Gelo | Caçador do Fogo |
| **Assassino** | Assassino da Tempestade | Assassino das Marés | Assassino do Gelo | Assassino do Fogo |
| **Mago Elemental** | Mago da Tempestade | Mago das Marés | Mago do Gelo | Mago do Fogo |
| **Clérigo** | Clérigo da Tempestade | Clérigo das Marés | Clérigo do Gelo | Clérigo do Fogo |
| **Mago das Sombras** | Bruxo da Tempestade | Bruxo das Marés | Bruxo do Gelo | Bruxo do Fogo |

### Espadachim

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Espadachim da Tempestade | Os críticos soltam um raio de 60%, que pula para 2 inimigos perto, e o herói fica 10% mais rápido por 2 s. | **Corte Faiscante** (5 s). 2 cortes de 80% de raio, e o segundo atordoa por 0,5 s. Cada corte que acerta dá 1 carga à espada, até 6. | **Lâmina Trovejante** (14 s). Gasta as cargas: um raio cai no alvo, com 150% mais 25% por carga, e pula para 2 inimigos perto, atordoando. |
| **Nerissa** | Espadachim das Marés | A maré sobe: cada golpe seguido no mesmo alvo causa 5% a mais, até 25%. No máximo, o golpe seguinte cura 5% da vida. | **Corte da Maré** (5 s). Corte de ida e volta: 90% na ida, que molha, e 90% na volta, que puxa o alvo. Num alvo já molhado, a volta é crítica. | **Guarda da Maré** (12 s). Por 2 s, desvia os golpes de frente. Depois, solta tudo numa onda de 100% mais 40% por golpe desviado, que empurra. |
| **Hjalmira** | Espadachim do Gelo | O sangramento vira geada: quem sangra fica 20% mais lento, e os críticos nele congelam por 0,5 s. | **Talho de Geada** (5 s). 120% de gelo, sangramento e lentidão por 3 s. Se o alvo já estava lento, fica preso por 1 s. | **Duelo Congelado** (14 s). Crava a espada: o gelo prende todos em volta por 2 s. Cada golpe num inimigo preso é crítico e solta cacos de 40%. |
| **Ignavar** | Espadachim do Fogo | Os críticos queimam, e os golpes num alvo que queima têm 15% a mais de chance de crítico. | **Corte em Brasa** (5 s). 130% de fogo e queimadura. Num alvo que já queima, a brasa explode: 80% em volta, e a queimadura recomeça. | **Dança das Chamas** (12 s). Gira por 2 s com a espada em chamas: 70% por giro e queimadura em volta. Ao parar, solta uma onda de fogo de 150%. |

### Lanceiro

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Lanceiro da Tempestade | O Salto cai como um raio: atordoa por 1 s onde pousa e solta raios de 60% em 2 inimigos perto. | **Estocada Elétrica** (5 s). 150% de raio em linha. Da ponta, o raio pula para 2 inimigos perto, e cada salto tira 1 s da recarga da forte. | **Relâmpago** (10 s). Vira raio e cruza o campo sem poder ser atingido: 150% em todos no caminho, que ficam atordoados por 0,5 s. |
| **Nerissa** | Lanceiro das Marés | A lança alcança mais longe, e os golpes da ponta molham e empurram. Quem bate numa parede fica atordoado por 1 s. | **Estocada da Onda** (5 s). 130% de água em linha, que molha e empurra. A onda volta 1 s depois, com 60%, e puxa quem foi empurrado. | **Onda Montante** (14 s). Uma onda sobe da lança e cruza o campo levando o herói na crista, sem ser atingido: 180% e lentidão na linha. |
| **Hjalmira** | Lanceiro do Gelo | As estocadas causam 25% a mais em inimigos lentos e atravessam os presos, acertando quem está atrás. | **Estocada de Gelo** (5 s). 140% de gelo em linha. O primeiro inimigo fica preso por 1 s, e os outros da linha ficam lentos por 3 s. | **Cerca de Gelo** (14 s). Lanças de gelo cercam o herói por 4 s: quem chega perto leva 100% e fica preso. No fim, elas voam para fora, com 80%. |
| **Ignavar** | Lanceiro do Fogo | Os inimigos que queimam recebem 20% a mais da lança, e as estocadas neles passam a queimadura para a linha toda. | **Estocada Ardente** (5 s). 130% de fogo em linha, e todos da linha queimam. A ponta fica acesa: o próximo golpe normal causa 50% a mais. | **Salto da Fornalha** (12 s). Salta sem poder ser atingido e cai num círculo de brasa: 180% e queimadura. Quem fica no círculo queima mais forte. |

### Guerreiro

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Guerreiro da Tempestade | Cada inimigo que o machado atordoa solta um trovão de 60% em volta, que pode atordoar outros, em cadeia. | **Golpe do Trovão** (5 s). 160% de raio de cima para baixo: o alvo fica atordoado por 0,5 s, e o trovão empurra os inimigos perto. | **Fúria da Tempestade** (16 s). Por 6 s, cada golpe solta um raio de 60% num inimigo perto, e o herói anda 20% mais rápido. Cada um que cai soma 1 s. |
| **Nerissa** | Guerreiro das Marés | 10% do dano dos golpes volta como vida. Com a vida cheia, o que sobra vira um escudo de água, até 15% da vida. | **Puxão da Maré** (6 s). 140% em volta, e a água puxa os inimigos para a frente do herói e os molha. O próximo golpe neles causa 30% a mais. | **Quebra-Mar** (14 s). Bate o machado no chão: uma onda de 200% empurra todos e cura 10% da vida. 1 s depois, a onda volta e puxa todos. |
| **Hjalmira** | Guerreiro do Gelo | Os inimigos presos ou lentos recebem 30% a mais, e quem cai congelado explode em cacos que deixam lentos os de perto. | **Golpe de Inverno** (5 s). 170% de gelo, e o alvo fica lento por 3 s. Se ele já estava lento, congela por 1 s. | **Couraça de Gelo** (16 s). Por 8 s, recebe 30% menos dano, e quem bate de perto fica lento. No fim, a couraça estoura: 150% de gelo em volta. |
| **Ignavar** | Guerreiro do Fogo | Abaixo da metade da vida, os golpes queimam e causam 20% a mais, e as queimaduras curam o herói em 10% do dano. | **Machado em Brasa** (5 s). 160% de fogo e queimadura forte. Se o alvo já queimava, a queimadura que faltava vira dano na hora. | **Fúria Vulcânica** (16 s). Por 6 s, cada golpe explode em fogo em volta, com 50%, o herói não é empurrado, e cada explosão cura 1% da vida. |

### Guardião

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Guardião da Tempestade | Cada bloqueio dá choque de 50% em quem atacou e guarda 1 carga no escudo, até 5. | **Martelo do Trovão** (5 s). 140% de raio e atordoamento de 1 s. Gasta as cargas do escudo: mais 30% por carga, que salta para os inimigos perto. | **Para-raios** (14 s). Por 4 s, chama os inimigos para si e recebe 30% menos dano. Cada golpe que leva solta um raio de 100% em quem bateu. |
| **Nerissa** | Guardião das Marés | Parado, com o escudo erguido, recupera 1% da vida por segundo, e cada bloqueio molha e empurra quem atacou. | **Escudo de Espuma** (6 s). Bate o escudo: uma onda de 100% na frente, que molha, empurra e deixa lento. Os tiros na onda voltam para quem atirou. | **Bolha da Maré** (16 s). Uma bolha protege o herói por 4 s e segura dano de até 30% da vida. Ao estourar, cura o que sobrou e empurra todos. |
| **Hjalmira** | Guardião do Gelo | Quem acertar o escudo fica lento por 2 s. Quem acertar de novo, ainda lento, fica preso por 1 s. | **Escudo Gélido** (6 s). Bate com o escudo: 100% de gelo, e o alvo fica preso por 1 s. O escudo ganha uma camada de gelo que segura 1 golpe. | **Muralha de Gelo** (14 s). Ergue uma parede de gelo por 5 s: segura tiros e golpes e deixa lento quem bate. Quando quebra, os cacos causam 120%. |
| **Ignavar** | Guardião do Fogo | O escudo esquenta: quem acerta o herói de perto queima, e cada inimigo queimando perto dele causa 5% menos dano. | **Martelada Ardente** (5 s). 150% de fogo e queimadura, e o chão fica em brasa por 3 s. Em cima da brasa, o herói recebe 15% menos dano. | **Forja Viva** (14 s). Por 5 s, recebe 40% menos dano e queima quem está em volta, com 40% por segundo. No fim, tudo explode: 150% de fogo. |

### Arqueiro

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Arqueiro da Tempestade | As flechas críticas viram raio e pulam para 1 inimigo perto. Cada salto deixa o herói 10% mais rápido por 2 s. | **Flecha Faísca** (4 s). 130% de raio, que pula para 2 inimigos perto. Se acertar os 2, volta ao primeiro e o atordoa por 0,5 s. | **Céu Carregado** (14 s). Atira para o alto: por 3 s, raios de 90% caem na área e atordoam por 0,3 s. As flechas que passam por ela viram raio. |
| **Nerissa** | Arqueiro das Marés | Cada esquiva recupera 2% da vida, e a flecha seguinte molha, empurra e deixa lento. | **Flecha de Espuma** (5 s). 120% de água, que atravessa os inimigos, molha e deixa lentos. A cada inimigo atravessado, ela fica 20% mais forte. | **Chuva da Maré** (12 s). Flechas de água chovem numa área por 3 s: 60% por segundo e lentidão. A chuva puxa para o meio e cura 1% por inimigo. |
| **Hjalmira** | Arqueiro do Gelo | Os tiros em inimigos lentos são sempre críticos, e cada crítico deixa no chão um caco de gelo que prende quem pisa. | **Flecha de Geada** (5 s). 120% de gelo e lentidão por 3 s. Ao acertar, a flecha se parte em 3 lascas de 40% que deixam lentos os de perto. | **Flecha Glacial** (14 s). Mira por 1 s e atira uma flecha de 250% que atravessa tudo e congela por 2 s. Num alvo já lento, causa 350%. |
| **Ignavar** | Arqueiro do Fogo | As flechas acesas queimam o alvo e põem fogo no trigo, e as flechas que passam pelo fogo causam 20% a mais. | **Flecha Acesa** (5 s). 130% de fogo e queimadura. Num alvo que já queima, a flecha explode: 70% em volta, e todos perto queimam. | **Leque de Fogo** (12 s). 5 flechas de fogo em leque, com 90% cada, que deixam o chão em brasa. As flechas no mesmo alvo somam a queimadura. |

### Caçador

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Caçador da Tempestade | Os alvos marcados dão choque: cada virote neles pula para 1 inimigo perto e passa a marca para ele. | **Virote Elétrico** (5 s). 120% de raio e atordoamento de 0,5 s. Num alvo marcado, o raio pula para 3 inimigos perto e atordoa todos. | **Armadilha de Raio** (12 s). Uma armadilha de raio: quem pisa solta raios em volta por 3 s, com 80% por segundo, e todos atingidos ficam marcados. |
| **Nerissa** | Caçador das Marés | Os inimigos presos recebem 20% a mais, e os molhados ficam presos 1 s a mais nas armadilhas e nas redes. | **Anzol** (6 s). Um virote com anzol: 120%, molha e puxa o alvo para perto. Se ele estava marcado, fica preso por 1 s ao chegar. | **Rede da Maré** (12 s). Joga uma rede molhada numa área: prende todos por 2 s e deixa lentos por mais 3 s. O herói cura 3% por inimigo preso. |
| **Hjalmira** | Caçador do Gelo | As armadilhas congelam: quem pisa fica preso 1 s a mais, e o gelo se espalha e deixa lentos os inimigos perto. | **Virote de Gelo** (5 s). 110% de gelo e lentidão por 3 s. Num alvo marcado, prende por 1 s, e o próximo virote nele é crítico. | **Campo de Gelo** (14 s). Congela o chão numa área por 5 s: os inimigos escorregam, ficam lentos e recebem 30% a mais. Quem sai dele fica preso. |
| **Ignavar** | Caçador do Fogo | As armadilhas explodem em fogo, com 60% em volta e queimadura, e deixam o chão em brasa por 3 s. | **Virote Incendiário** (5 s). 120% de fogo e queimadura, e o fogo pega no trigo. Um virote numa armadilha a explode na hora, com o dobro. | **Minas de Brasa** (14 s). Espalha 3 minas de fogo em volta: cada uma explode com 150% e deixa o chão em brasa. Uma explosão acende as outras. |

### Assassino

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Assassino da Tempestade | Depois de sair das sombras, fica 30% mais rápido por 3 s, e os golpes nesse tempo atordoam por 0,3 s. | **Estalo** (4 s). Some num estalo e aparece do lado do alvo, com 2 golpes de 70% de raio. Se o alvo cair, a recarga zera. | **Trovão Silencioso** (14 s). Some por 2 s e volta com um raio no alvo: 300% e atordoamento de 1 s. Pelas costas, o raio pula para 2 inimigos perto. |
| **Nerissa** | Assassino das Marés | Quando um alvo envenenado cai, o veneno passa para os 2 inimigos mais perto, e o herói recupera 3% da vida. | **Picada de Água-Viva** (5 s). 90% e veneno de água-viva por 4 s: o alvo fica lento, e cada golpe que ele dá no herói o fere de volta com 30%. | **Névoa do Mar** (14 s). Uma névoa salgada por 4 s: os inimigos perdem o herói, e cada golpe dele lá dentro é crítico e recupera 2% da vida. |
| **Hjalmira** | Assassino do Gelo | O primeiro golpe em cada inimigo o congela por 1 s, e os golpes pelas costas deixam lento. | **Corte Frio** (5 s). Um corte silencioso de 130% de gelo. Pelas costas, prende por 1 s e deixa um reflexo de gelo que distrai o alvo. | **Estilhaçar** (14 s). 150% de gelo. Num alvo preso ou congelado, 300%, e os cacos causam 100% em volta e congelam quem já estava lento. |
| **Ignavar** | Assassino do Fogo | Os críticos deixam uma brasa no alvo, que explode em 2 s com 60% em volta. As brasas no mesmo alvo se somam. | **Facas Acesas** (4 s). Arremessa 3 facas acesas em leque, com 60% de fogo e queimadura. Elas ficam no chão e explodem em 2 s, com 40%. | **Cinza ao Vento** (14 s). Vira cinza por 1,5 s e cruza os inimigos sem levar dano: cada um leva 120% de fogo e queima. O próximo golpe é crítico. |

### Mago Elemental

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Mago da Tempestade | A Corrente Elétrica salta por 2 inimigos a mais, os raios atordoam por 0,5 s, e cada salto causa 10% a mais. | **Centelha** (4 s). 130% de raio no alvo, que salta para 2 inimigos perto. Cada inimigo atordoado que ela acerta tira 1 s das recargas. | **Olho da Tempestade** (16 s). Abre uma tempestade por 4 s: a cada 0,5 s, um raio de 100% cai num inimigo. No centro, o herói fica 30% mais rápido. |
| **Nerissa** | Mago das Marés | Os inimigos molhados recebem 30% a mais de raio e de gelo, e o fogo neles vira vapor, que cega por 1 s. | **Jato d'Água** (4 s). 120% de água em linha, que molha e empurra. Se empurrar o alvo contra outro inimigo, os dois ficam atordoados por 1 s. | **Tromba d'Água** (14 s). Uma tromba d'água gira numa área por 3 s, puxando para o meio, com 70% por segundo. No fim, joga todos para o alto. |
| **Hjalmira** | Mago do Gelo | As magias de gelo têm 25% de chance de congelar por 1 s, e os inimigos congelados recebem crítico de todas as magias. | **Estaca de Gelo** (5 s). Uma estaca sai do chão embaixo do alvo: 140% de gelo, e ele fica preso por 1 s. Ela fica 3 s no lugar e segura tiros. | **Prisão de Cristal** (16 s). Prende o alvo num cristal por 3 s. Quando quebra, os cacos causam 200% em volta, mais a metade do dano que ele levou. |
| **Ignavar** | Mago do Fogo | As queimaduras das magias duram o dobro, e quem cai queimando explode com 60% de fogo em volta. | **Língua de Fogo** (4 s). 150% de fogo numa linha curta, e queimadura. Cada inimigo que já queimava deixa a próxima Língua 20% mais forte. | **Boca do Vulcão** (14 s). Depois de 1 s, o chão explode numa área: 250% de fogo, joga os inimigos para cima, e a lava fica no chão por 3 s. |

### Clérigo

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Clérigo da Tempestade | As curas soltam um trovão de 60% em volta e deixam o herói 20% mais rápido por 3 s. | **Raio Ligeiro** (4 s). 130% de raio, que pula para 1 inimigo perto. O herói anda 20% mais rápido por 2 s e recupera 2% da vida. | **Tempestade Protetora** (14 s). Por 5 s, raios giram em volta do herói: 60% por segundo em quem chega perto. Ele recebe 20% menos dano e não fica tonto. |
| **Nerissa** | Clérigo das Marés | As curas voltam como a maré: mais 20% da cura em 4 s, e cada cura molha e empurra os inimigos perto. | **Fonte da Maré** (5 s). Uma fonte brota no chão por 4 s: cura 3% da vida por segundo a quem está nela e molha os inimigos que entram. | **Maré Alta** (16 s). Uma onda sai do herói: 150% de água em volta, empurra os inimigos e cura 25% da vida. 2 s depois, volta e cura mais 10%. |
| **Hjalmira** | Clérigo do Gelo | As curas deixam um escudo de gelo de 10% da vida por 4 s. Quando ele quebra, os inimigos perto ficam lentos. | **Lasca de Cristal** (4 s). 130% de gelo, e o alvo causa 15% menos dano por 4 s. A lasca volta ao herói como um escudo de 5% da vida. | **Santuário de Gelo** (16 s). Um círculo de gelo por 5 s: dentro, o herói recebe 40% menos dano e cura 2% por segundo, e os inimigos ficam lentos. |
| **Ignavar** | Clérigo do Fogo | Cada cura queima os inimigos perto com 50% de fogo, e cada inimigo queimando dá ao herói 1% da vida por segundo. | **Brasa Viva** (5 s). 120% de fogo e queimadura, e o herói recupera 4% da vida. Se o alvo já queimava, recupera 8%. | **Fogueira** (14 s). Acende uma fogueira por 6 s: cura 2% por segundo perto dela e queima com 60% quem chega. No fim, explode com 150%. |

### Mago das Sombras

| Com | Classe nova | Bônus | Simples | Forte |
| --- | --- | --- | --- | --- |
| **Voltheron** | Bruxo da Tempestade | Os amaldiçoados dão choque: cada magia neles pula para 1 inimigo perto e passa a maldição para ele. | **Raio Negro** (4 s). 120% de raio e de Trevas, que drena vida. Num alvo amaldiçoado, atordoa por 0,5 s e drena o dobro. | **Nuvem Negra** (16 s). Uma nuvem negra segue o alvo por 5 s: um raio de 70% por segundo, e ele não foge. Se ele cair, a nuvem passa a outro. |
| **Nerissa** | Bruxo das Marés | Os molhados devolvem o dobro de vida às magias que drenam, e as maldições neles duram 2 s a mais. | **Afogar** (5 s). 100% de água, e o alvo causa 25% menos dano por 4 s. Se ele cair nesse tempo, o herói recupera 5% da vida. | **Fundo do Mar** (16 s). Puxa os inimigos de uma área para o fundo por 2 s: não atacam e perdem 60% por segundo. Voltam molhados e amaldiçoados. |
| **Hjalmira** | Bruxo do Gelo | As maldições esfriam: o amaldiçoado fica 20% mais lento e, se ficar preso, a maldição pula para o inimigo mais perto. | **Toque Gélido** (4 s). 110% de gelo e de Trevas, que drena vida e deixa lento por 3 s. Num alvo já lento, ele fica preso por 1 s. | **Inverno Negro** (16 s). Uma nevasca negra numa área por 4 s: 50% por segundo e lentidão. Quem fica 2 s seguidos nela congela por 1 s. |
| **Ignavar** | Bruxo do Fogo | As maldições queimam, e a queimadura de um amaldiçoado drena vida para o herói. | **Chama Negra** (5 s). 120% de fogo e de Trevas, e uma queimadura que drena vida. Se o alvo cair queimando, a chama pula para o mais perto. | **Cinzas Negras** (16 s). Chove cinza quente numa área por 4 s: 60% por segundo e queimadura. Os inimigos erram 30% dos golpes e não veem o herói. |

## As armas com o dragão

Depois da bênção, as armas do herói ganham traços do dragão: o metal muda de cor, a empunhadura ganha escamas e o elemento brilha em volta. Vale para as 70 armas, e o desenho de cada uma muda um pouco.

- **Voltheron.** O metal fica branco como as escamas dele, com veias de raio douradas. A empunhadura ganha escamas de ouro, como a coroa, e faíscas pulam em volta.
- **Nerissa.** O metal fica azul-cobalto, com a borda branca e brilho de pérola, como ela. A empunhadura ganha escamas azul-escuras, e bolhas sobem em volta.
- **Hjalmira.** O metal fica branco-azulado como o gelo, com a borda de cristal. A empunhadura ganha escamas claras, e flocos de neve giram em volta.
- **Ignavar.** O metal fica negro como a obsidiana, com rachaduras de lava acesas. A empunhadura ganha escamas cor de carvão, e brasas sobem em volta.

![As armas com o dragão](prova-visual/catalogo-armas-dos-dragoes.png)

