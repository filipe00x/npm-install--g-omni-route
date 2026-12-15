# Habilidades

> Gerado a partir dos dados do jogo por `ferramentas/.../GerarHabilidades.kt`. Não edite à mão:
> mude os dados em `core/.../combate` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.

## Como funciona

Na luta, você leva o herói pelo terreno e ele ataca sozinho o monstro mais perto. Além disso, ele tem 6 botões:

| Botão | De onde vem | Como volta |
| --- | --- | --- |
| **Simples** | Da classe: 1 entre as 3 simples | Recarga de 4 a 6 s |
| **Forte** | Da classe: 1 entre as 3 fortes | Recarga de 8 a 18 s |
| **Ult** | Da arma: cada uma tem a sua | Barra de energia |
| **Ativa do peito** | Da peça de peito (veja [EQUIPAMENTO.md](EQUIPAMENTO.md)) | Recarga da habilidade |
| **Esquiva** | Todos têm | Recarga curta |
| **Poção** | Da bolsa | Uma por vez, enquanto houver |

- **Proficiência.** As 6 habilidades de cada classe se liberam com a proficiência com o tipo da arma: 1, 2, 4, 6, 8 e 10, alternando simples e forte. A proficiência sobe usando a arma.
- **A montagem.** Antes da luta, no campo de treino do Piaro, o herói escolhe 1 simples e 1 forte entre as que já liberou. Durante a luta não dá para trocar.
- **Movimento.** Cada classe tem uma forte que também leva o herói pelo campo (uma investida, um salto, um teleporte), marcada com ➜ nas tabelas. Ela serve também para escapar dos ataques marcados no chão.
- **A ult.** Cada uma das 70 armas tem a sua ult, e o forcado também: trocar de arma troca a ult. Ela não tem recarga: gasta a barra de energia inteira.
- **A energia.** A barra vai de 0 a 100 e enche com o que o herói faz na luta. Cheia, o botão da ult acende. A energia que sobra fica para a próxima luta, então dá para guardar a ult para um chefe.

| O que acontece | Energia |
| --- | --- |
| Um golpe que acerta | +1 |
| Uma habilidade que acerta (a da classe ou a do peito), uma vez por uso | +4 |
| Um ataque marcado no chão de que o herói escapa, saindo da área ou com a esquiva | +6 |
| Dano sofrido | +1 a cada 2% da vida máxima |

Numa luta de uns 45 s, com 45 golpes, 9 habilidades que acertam, 3 desvios e 30% da vida perdida, o herói ganha 114 de energia: mais ou menos uma ult por luta.

## As 60 habilidades das classes

Em ordem de proficiência. ➜ move o herói.

### Espadachim (espada)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Corte Duplo** | 4 s | 2 golpes rápidos de 70%. |
| 2 | Forte | **Investida** ➜ | 8 s | Avança até o alvo sem levar dano no caminho e causa 120% com sangramento. |
| 4 | Simples | **Talho** | 5 s | 110% e sangramento por 4 s. |
| 6 | Forte | **Guarda Alta** | 12 s | Por 2 s, bloqueia os golpes de frente e revida cada um com 100%. |
| 8 | Simples | **Corte Giratório** | 6 s | 80% em todos os inimigos em volta. |
| 10 | Forte | **Golpe Preciso** | 12 s | 250%, sempre crítico. |

### Lanceiro (lança)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Estocada** | 4 s | 140% em linha reta, ignorando toda a defesa. |
| 2 | Forte | **Salto** ➜ | 12 s | Pula até um ponto do campo sem poder ser atingido no ar e cai com 200% em volta. |
| 4 | Simples | **Perfurar Fileira** | 6 s | 100% em todos os inimigos numa linha longa. |
| 6 | Forte | **Muralha de Lanças** | 14 s | Por 3 s, revida com 80% cada golpe de perto e não pode ser empurrado. |
| 8 | Simples | **Quebra-Guarda** | 6 s | 100% e reduz a defesa do alvo em 30% por 6 s. |
| 10 | Forte | **Varredura** | 10 s | 150% em todos em volta, e os inimigos são jogados para longe. |

### Guerreiro (machado)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Golpe Brutal** | 5 s | Um golpe pesado de 160%. |
| 2 | Forte | **Racha-Crânio** ➜ | 12 s | Salta até o alvo, causa 180% e atordoa por 1,5 s. |
| 4 | Simples | **Sede de Sangue** | 6 s | 120%, e recupera em vida a metade do dano causado. |
| 6 | Forte | **Rodopio** | 10 s | Gira por 2 s, com 60% por giro em volta, e dá para andar enquanto gira. |
| 8 | Simples | **Corte Baixo** | 4 s | 110% e lentidão por 3 s. |
| 10 | Forte | **Grito de Guerra** | 18 s | +30% de ataque e de velocidade de ataque por 8 s. |

### Guardião (martelo e escudo)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Golpe de Escudo** | 6 s | 100% e atordoa por 1 s. |
| 2 | Forte | **Carga de Escudo** ➜ | 10 s | Corre até o alvo, empurra e atordoa por 1 s. |
| 4 | Simples | **Martelada** | 5 s | 150%, e o alvo causa 20% menos dano por 5 s. |
| 6 | Forte | **Fortaleza** | 14 s | Recebe 50% menos dano por 4 s. |
| 8 | Simples | **Eco do Escudo** | 5 s | Bate no escudo: 70% em volta e lentidão por 2 s. |
| 10 | Forte | **Terremoto** | 14 s | 150% em toda a volta e atordoa por 1,5 s. |

### Arqueiro (arco)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Tiro Certeiro** | 4 s | 150%, nunca erra. |
| 2 | Forte | **Salto para Trás** ➜ | 8 s | Pula para longe do alvo e atira uma flecha de 120%. |
| 4 | Simples | **Flecha Envenenada** | 5 s | 100% e veneno por 6 s. |
| 6 | Forte | **Chuva de Flechas** | 10 s | Uma área que causa 70% por segundo durante 3 s. |
| 8 | Simples | **Tiro Triplo** | 5 s | 3 flechas de 70% em leque. |
| 10 | Forte | **Tiro Mirado** | 14 s | Mira parado por 1 s e atira uma flecha de 300%, sempre crítica. |

### Caçador (besta)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Marca do Caçador** | 6 s | 80%, e o alvo recebe 25% a mais de dano por 8 s. |
| 2 | Forte | **Armadilha de Ferro** | 10 s | Deixa uma armadilha no chão: o primeiro inimigo que pisar nela fica preso por 2 s e sofre 80%. |
| 4 | Simples | **Virote Explosivo** | 6 s | 120% no alvo e 60% em volta. |
| 6 | Forte | **Rolamento com Rede** ➜ | 12 s | Rola para trás e joga uma rede que prende o alvo por 2 s. |
| 8 | Simples | **Tiro na Fraqueza** | 6 s | 150%, ou 250% num alvo marcado. |
| 10 | Forte | **Campo Minado** | 14 s | Espalha 3 armadilhas explosivas em volta. Cada uma causa 120% em área quando pisam nela. |

### Assassino (adagas)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Golpe Furtivo** | 5 s | 150%, ou 250% num alvo que ainda não atacou. |
| 2 | Forte | **Passo Sombrio** ➜ | 8 s | Some e reaparece atrás do alvo, e o próximo golpe causa 50% a mais. |
| 4 | Simples | **Lâmina Venenosa** | 5 s | 90% e veneno forte por 6 s. |
| 6 | Forte | **Sombra** | 16 s | Fica invisível por 3 s, os monstros perdem o alvo, e o próximo golpe é crítico. |
| 8 | Simples | **Leque de Facas** | 4 s | Arremessa 5 facas em leque, com 50% cada. |
| 10 | Forte | **Executar** | 14 s | 150%, e derruba na hora um inimigo comum com menos de 20% da vida. Em chefes, causa 300%. |

### Mago Elemental (cajado)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Bola de Fogo** | 4 s | 150% de fogo e queimadura. |
| 2 | Forte | **Teleporte** ➜ | 10 s | Some e aparece num ponto próximo, deixando uma explosão de gelo de 80% onde estava. |
| 4 | Simples | **Lança de Gelo** | 5 s | 130% de gelo em linha e lentidão. |
| 6 | Forte | **Muralha de Fogo** | 12 s | Uma parede de fogo por 4 s: quem passa por ela sofre 60% por segundo e queima. |
| 8 | Simples | **Corrente Elétrica** | 5 s | 90% de raio, que salta por até 4 inimigos. |
| 10 | Forte | **Nevasca** | 16 s | 60% de gelo por segundo numa área grande, durante 4 s, com chance de congelar. |

### Clérigo (cetro)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Luz Sagrada** | 4 s | 140% de Luz. |
| 2 | Forte | **Cura** | 12 s | Recupera 35% da vida e tira os efeitos negativos. |
| 4 | Simples | **Prece** | 5 s | Recupera 10% da vida, e o herói recebe 10% menos dano por 4 s. |
| 6 | Forte | **Passo de Luz** ➜ | 10 s | Um salto curto que deixa o herói protegido de dano por 1 s. |
| 8 | Simples | **Lança de Luz** | 5 s | 120% de Luz em linha. |
| 10 | Forte | **Julgamento** | 14 s | 220% de Luz em área, e atordoa demônios por 1,5 s. |

### Mago das Sombras (grimório)

| Prof. | Espaço | Habilidade | Recarga | O que faz |
| --- | --- | --- | --- | --- |
| 1 | Simples | **Toque Sombrio** | 4 s | 120% de Trevas, que drena vida. |
| 2 | Forte | **Praga** | 14 s | Uma nuvem que causa 50% de Trevas por segundo numa área, durante 6 s. |
| 4 | Simples | **Maldição da Fraqueza** | 6 s | 60% de Trevas, e o alvo causa 30% menos dano por 8 s. |
| 6 | Forte | **Forma de Névoa** ➜ | 12 s | Vira névoa por 1,5 s, anda mais rápido e não pode ser atingido. |
| 8 | Simples | **Seta Sombria** | 5 s | 3 setas de Trevas de 60% que procuram os inimigos mais perto. |
| 10 | Forte | **Medo** | 16 s | Os inimigos em volta fogem por 2 s e recebem 20% a mais de dano nesse tempo. |

## As 71 ults

Uma por arma. A do forcado, a arma do camponês no começo da jornada, é **Revirar o Feno**: gira o forcado e joga longe os inimigos em volta, com 150%.

### Espadachim (espada)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Espada da vanguarda | **Riposta** | Por 4 s, não leva dano de golpes de perto e revida cada um com 150%. |
| Espada longa | **Corte do Horizonte** | Um corte enorme em meia-lua na frente, com 300% em todos os inimigos que pegar. |
| Sabre crescente | **Lua Cheia** | Solta 3 ondas de luar em leque, com 180% cada, que atravessam os inimigos. |
| Flamberga solar | **Coluna Solar** | Crava a espada no chão: uma coluna de Luz causa 350% em volta e queima demônios por 5 s. |
| Presa de dragão | **Mordida do Dragão** | 2 cortes cruzados de 200% e sangramento forte por 8 s. |
| Rapieira do corsário | **Dança das Lâminas** | Salta entre até 6 inimigos, com 80% em cada, e não pode ser atingido enquanto isso. |
| Lâmina de obsidiana | **Corte Vulcânico** | Um corte de lava em volta: 280% e queimadura forte por 6 s. |

### Lanceiro (lança)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Lança de javali | **Carga do Javali** | Corre em linha reta atravessando os inimigos, com 250%, e empurra todos. |
| Lança de guerra | **Lança Celeste** | Uma lança de luz atravessa o campo, com 400% no primeiro inimigo e 200% nos outros. |
| Glaive lunar | **Roda da Lua** | Gira a glaive por 3 s, com 90% por giro em volta, puxando os inimigos para perto. |
| Lança dos raios | **Lança do Trovão** | Arremessa a lança, que cai como um raio: 300% em área e atordoa por 2 s. |
| Lança-dragão | **Mergulho do Dragão** | Salta bem alto e cai com a lança: 350% numa área e queimadura. |
| Tridente das marés | **Maremoto** | Uma onda atravessa o campo: 250%, empurra e causa lentidão por 4 s. |
| Alabarda | **Ceifa Tripla** | 3 golpes largos em volta, com 150% cada. O último derruba e atordoa por 1,5 s. |

### Guerreiro (machado)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Machado barbado | **Golpe do Lenhador** | Um golpe de cima para baixo de 400%, que atordoa por 2 s. |
| Machado de batalha | **Fúria Imortal** | Por 6 s, ataca 2 vezes mais rápido e não cai abaixo de 1 de vida. |
| Machado das duas luas | **Duas Luas** | Arremessa o machado, que vai e volta em arco, com 200% na ida e na volta. |
| Machado do sol | **Fúria do Sol** | Por 8 s, cada golpe solta 50% de Luz em volta e recupera 2% da vida. |
| Machado serrilhado | **Retalhar** | 5 golpes rápidos de 80%, com sangramento forte. |
| Machado de obsidiana | **Fenda de Magma** | Bate no chão e abre 3 fendas de lava: 250% e queimadura em quem estiver nelas. |
| Machado do bosque | **Ira do Bosque** | Raízes saem do chão em volta: 200%, prendem por 2 s e devolvem 30% do dano em vida. |

### Guardião (martelo e escudo)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Maça e broquel | **Tempestade de Maça** | 6 golpes de 70% em quem estiver na frente, bloqueando tudo de frente enquanto isso. |
| Martelo e escudo pipa | **Bastião** | Por 4 s, não recebe dano e, no fim, devolve metade do dano bloqueado aos inimigos em volta. |
| Martelo e pavês lunar | **Muralha de Prata** | Por 5 s, um escudo de luar absorve dano igual a 50% da vida máxima e devolve os projéteis. |
| Malho e escudo do sol | **Sol Invicto** | Por 6 s, cada bloqueio solta 120% de Luz em volta, e o herói recupera 3% da vida por segundo. |
| Martelo e escudo de escamas | **Espelho de Escamas** | Por 6 s, devolve todo o dano recebido a quem atacou. |
| Malho e escudo de obsidiana | **Queda Vulcânica** | Salta e bate no chão: 300% em área, atordoa por 2 s e deixa o chão em brasa por 4 s. |
| Martelo de raiz e escudo de casca | **Casca de Carvalho** | Um escudo de 40% da vida máxima por 8 s, e quem acertar o herói fica preso por 1 s. |

### Arqueiro (arco)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Arco de caça | **Abate** | 3 flechas pesadas no alvo, com 200% cada, uma a cada 0,3 s. |
| Arco recurvo | **Tiro Distante** | Uma flecha que cruza o campo e causa mais dano quanto mais longe vai, até 500%. |
| Arco crescente | **Leque de Luar** | 5 flechas de luar em leque, com 150% cada, que atravessam os inimigos. |
| Arco dos raios | **Flecha Trovejante** | Uma flecha que vira raio e salta por até 8 inimigos, com 200% em cada. |
| Arco de osso de dragão | **Mira do Dragão** | Por 6 s, todos os tiros são críticos e causam 30% a mais. |
| Arco élfico | **Flecha Estelar** | Carrega por 1 s e atira uma flecha que atravessa o campo, com 350% em todos na linha. |
| Arco de chifre | **Estouro da Manada** | Uma flecha que explode em ondas: 250% em área, jogando os inimigos para longe. |

### Caçador (besta)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Besta leve | **Tiro Relâmpago** | 3 virotes seguidos no alvo e em 2 inimigos perto, com 180% cada, e recua um passo. |
| Besta de caça | **Caçada Final** | 5 virotes de 90% no alvo marcado, em 2 s. |
| Besta de repetição | **Saraivada** | Por 4 s, atira sem parar: 3 virotes de 60% por segundo no alvo. |
| Besta pesada do sol | **Sol a Pino** | Um virote explode no alto e cai como Luz numa área grande: 300%, e os inimigos ficam cegos por 2 s. |
| Besta mandíbula | **Bocarra** | Lança uma armadilha gigante que morde o alvo: prende por 4 s e causa 400%. |
| Besta de mão do corsário | **Barril Explosivo** | Joga um barril que explode com 350% em área e derruba os inimigos. |
| Besta-arpão | **Grande Pescaria** | O arpão puxa todos os inimigos de uma linha até o herói, com 200% e atordoamento de 1 s. |

### Assassino (adagas)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Punhal e facas | **Tempestade de Facas** | Arremessa 12 facas em volta, com 60% cada, e some por 1 s. |
| Adagas gêmeas | **Mil Cortes** | Some e acerta 8 golpes de 40% em inimigos aleatórios, sem poder ser atingido. |
| Kris lunares | **Picada Lunar** | 4 golpes de 80% e um veneno de 300% em 6 s, que passa para quem estiver perto. |
| Adagas do sol | **Lâminas da Aurora** | 5 golpes de Luz de 90%. Em demônios, cada golpe atordoa por 0,3 s. |
| Garras de dragão | **Frenesi do Dragão** | Por 5 s, ataca 2 vezes mais rápido, e todo crítico causa sangramento forte. |
| Punhais de obsidiana | **Estouro de Obsidiana** | Crava os punhais no alvo, e 2 s depois eles explodem com 400% em área. |
| Jambiyas do deserto | **Tempestade de Areia** | Some numa nuvem de areia por 3 s: os inimigos dentro erram os golpes, e o herói acerta 6 de 60%. |

### Mago Elemental (cajado)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Cajado de galho vivo | **Bosque de Espinhos** | Espinhos saem do chão numa área grande: 250%, e os inimigos ficam presos por 2 s. |
| Cajado dos elementos | **Tríade Elemental** | Fogo, gelo e raio caem juntos numa área, com 120% cada e os 3 efeitos. |
| Cajado da lua | **Inverno Eterno** | Congela todos os inimigos da luta por 2 s e causa 150% de gelo. |
| Cajado do sol | **Supernova** | Depois de 1 s, uma explosão de fogo em volta do herói, com 350%. |
| Cajado do dragão | **Labareda do Dragão** | Um cone de fogo enorme na frente, com 100% por segundo durante 3 s. |
| Cajado de coral | **Redemoinho** | Um redemoinho de água puxa os inimigos para o meio por 3 s, com 80% por segundo. |
| Cajado de brasa | **Meteoro** | Depois de 1,5 s, 300% de fogo numa área enorme. |

### Clérigo (cetro)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Bordão do peregrino | **Trilha de Luz** | Por 8 s, deixa um rastro de luz que cura 2% da vida por segundo e causa 40% de Luz. |
| Cetro do sol nascente | **Raiar do Sol** | Uma onda de Luz sai do herói: 250% em volta e cura 25% da vida. |
| Cetro da pérola | **Pérola Guardiã** | Por 8 s, uma pérola gira em volta do herói: 60% de Luz por segundo e cura 3% por segundo. |
| Cetro da estrela | **Estrela Cadente** | Uma estrela cai no alvo: 400% de Luz, e ele fica atordoado por 2 s. |
| Cetro das asas | **Voo Sagrado** | Voa até um ponto do campo sem poder ser atingido, cura 30% da vida e causa 150% de Luz onde pousa. |
| Lanterna sagrada | **Farol Sagrado** | A lanterna brilha forte: demônios em volta ficam atordoados por 2 s e recebem 50% a mais por 6 s. |
| Cetro do lótus | **Milagre** | Recupera toda a vida e, se o herói cair nos 30 s seguintes, ele volta com metade da vida. |

### Mago das Sombras (grimório)

| Arma | Ult | O que faz |
| --- | --- | --- |
| Livro de fivelas | **Página Proibida** | Todos os inimigos ficam amaldiçoados por 8 s: causam 30% menos dano e recebem 20% a mais. |
| Grimório do olho | **Olhar Maldito** | Um olho se abre sobre o alvo por 6 s: ele recebe 40% a mais de dano e não pode fugir. |
| Grimório acorrentado | **Correntes Infernais** | Correntes saem do chão e prendem até 5 inimigos por 3 s, com 80% de Trevas por segundo. |
| Grimório do eclipse | **Abismo** | Abre um buraco escuro que puxa os inimigos e causa 280% de Trevas, drenando 30% do dano. |
| Grimório de escamas | **Couraça Sombria** | Por 6 s, recebe 40% menos dano, e quem acertar o herói sofre 80% de Trevas. |
| Grimório do corvo | **Nuvem de Corvos** | Por 5 s, corvos atacam os inimigos com 50% de Trevas a cada 0,5 s, e eles erram 30% dos golpes. |
| Grimório de raízes | **Jardim Sombrio** | Raízes negras prendem os inimigos numa área grande por 3 s e drenam 60% de Trevas por segundo. |

