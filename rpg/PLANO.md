# RPG para celular e Galaxy Watch 8: plano do jogo

> Rascunho 15, de 20/12/2026, feito a partir das suas respostas. Os itens marcados como *sugestão* são ideias minhas e podem mudar. Novidades desta versão: **o Vale do Trigo virou um mapa grande, para andar livre**. O herói vai aonde você toca, os moradores passeiam e conversam, e os bandos de monstros andam à vista: quando veem o herói, correm atrás dele, e a luta começa ali mesmo. Veja [O que já dá para jogar](#o-que-já-dá-para-jogar). Na versão 14, o jogo passou a rodar no relógio e no celular, do título ao Vale do Trigo. Na versão anterior, as 80 habilidades das classes com o dragão ganharam 2 ou 3 efeitos cada ([docs/DRAGOES.md](docs/DRAGOES.md)). A história completa está em [docs/HISTORIA.md](docs/HISTORIA.md), e as cenas de diálogo do jogo, hoje 78 cenas e 379 falas, em [docs/DIALOGOS.md](docs/DIALOGOS.md).

## Resumo

| | |
| --- | --- |
| Gênero | RPG de ação com história, em fantasia clássica. As lutas são em tempo real, no próprio terreno do mapa, contra vários monstros ao mesmo tempo, como no Albion |
| Aparelhos | Galaxy Watch 8 (Wear OS 6), nas telas de 438 e 480 px, e celulares Android. O progresso é o mesmo jogo nos dois, com telas próprias para cada um |
| Visual | Pixel art no estilo da era GBA (referência: Pokémon Emerald e Unbound), com arte própria, indo aos poucos para o estilo de fantasia sombria dos demônios (veja [Visual](#visual)) |
| Controle | Toque no chão para andar e desviar, e em botões grandes para as habilidades. No relógio, a bezel troca o alvo. Os golpes fortes dos monstros avisam antes, com uma área vermelha no chão |
| Sessões | Lutas de 30 s a 2 min, com salvamento automático depois de cada passo |
| Internet | Não usa: funciona offline e não pede nenhuma permissão |
| Publicação | APKs do relógio e do celular no GitHub (Releases) agora, e Play Store depois |
| Classes | 10 classes, cada uma ligada a um tipo de arma. Trocar de arma é trocar de classe |
| Habilidades | Na luta, 3 habilidades de arma: uma simples, uma forte e a ult, que vem da arma e enche com uma barra de energia. A peça de peito dá mais uma |
| Título | A definir. *Sugestão:* **Crônica dos Selos**, que já é o nome do app nos APKs de teste (veja [Nomes](#nomes)) |

## O que já dá para jogar

A primeira parte da v0.1 está pronta. Os APKs do relógio e do celular levam o jogo do título até o Vale do Trigo, onde o herói anda livre:

1. **Título e criação:** Continuar, Novo jogo e Opções, que liga e desliga a vibração. Na criação, você escolhe a aparência, e o nome vem pelo teclado do sistema.
2. **O prólogo inteiro:** o treino com o Piaro, a escolha da primeira classe no baú, o javali na estrada, a festa, o morro, o ataque à vila à noite, a bênção da Deusa e a partida, com a Akari no grupo. Recusar a bênção só adia: a Deusa pergunta de novo. São 3 lutas, e quem cai na história tenta de novo, sem perder nada.
3. **O Vale do Trigo, livre:** um mapa de 60 por 44 tiles, com 12 áreas, que o herói atravessa a pé. Toque no chão e ele anda até lá pelo caminho mais curto; arraste o dedo e ele vai atrás. Toque numa porta, numa placa, num baú ou num morador, e ele vai até lá e entra, lê, abre ou conversa. A câmera vai com o herói. Quando ele entra numa área, o nome dela desce do alto, com o nível dos monstros dali.
   - **A Vila Aurora** é segura: os bandos não entram nela. Lá ficam a casa da Vó Ume, com a cama que cura de graça; a estalagem, que cura e vende poções; a forja do Tetsu, com as armas e as armaduras do T1; o templo; e o quadro com 4 missões: Javalis na estrada, Espantalhos no trigal, Diabretes no rio e A ronda do vale. Cada missão dá XP e ouro, e repetir dá a metade. Na cabana do Piaro, fora da vila, o herói troca a simples e a forte.
   - **Os moradores** passeiam perto de casa e dizem coisas diferentes a cada conversa, e outras depois do chefe da área. A fala aparece por cima do mapa, que continua vivo atrás.
   - **Os bandos de monstros** andam à vista nas outras 11 áreas, do nível 1 ao 10: a cabana do Piaro, o trigal grande, a fazenda, o pomar, o moinho, a lagoa, os campos queimados, a beira do bosque, o cemitério, a pedreira e a Toca das Brasas. Perto do herói, o nível do bando aparece em cima dele: branco, amarelo ou vermelho, conforme o perigo. Quando um bando vê o herói, aparece um "!", o relógio vibra e o bando corre atrás dele. Se encostar, a tela pisca e a luta começa ali mesmo. Vencido, o bando some; quem foge deixa o bando quieto por um tempo. O espantalho do trigal finge ser um espantalho qualquer e só acorda com o herói bem perto. Os bandos mudam de lugar quando o herói descansa.
   - **5 baús** escondidos pelo vale, cada um com ouro e às vezes poções.
   - **O vale tem vida:** fumaça nas chaminés, as pás do moinho girando, galinhas ciscando, a água brilhando, o trigo balançando, borboletas nas flores e brasas perto da toca.

   A estrada para o Bosque dos Sussurros, a região 2, ainda está fechada por troncos queimados. A Toca das Brasas, onde está o chefe da área, vira a missão principal na próxima etapa.
4. **O menu:** a mochila, para equipar as peças; o status do herói e do grupo; a vibração; e sair para o título.
5. **Derrota numa missão ou contra um bando:** o herói acorda na estalagem e perde 10% do ouro, e os bandos mudam de lugar.
6. **Salvamento automático** depois de cada luta, de cada compra, de cada baú e de cada passo da história. No mapa, o jogo guarda onde o herói parou. Sair do app no meio da luta abre a pausa. Se o app for fechado de vez, a luta não fica salva: na história, ela recomeça; numa missão, o herói volta ao mapa.

Os controles são os de [Controles](#controles). No relógio, a coroa ou a bezel marca as opções e troca o alvo, e deslizar da borda esquerda para a direita volta. No celular, volta o gesto ou o botão de voltar. Na luta, voltar abre a pausa.

Os prints novos, no relógio de 44 mm, no de 40 mm e no celular, estão em `docs/prova-visual`. No relógio de 44 mm: [título](docs/prova-visual/relogio-44mm-titulo.png), [classe](docs/prova-visual/relogio-44mm-classe.png), [o mapa](docs/prova-visual/relogio-44mm-mapa.png), [a conversa no mapa](docs/prova-visual/relogio-44mm-mapa-fala.png), [um bando que viu o herói](docs/prova-visual/relogio-44mm-mapa-bando.png), [missões](docs/prova-visual/relogio-44mm-missoes.png) e [vitória](docs/prova-visual/relogio-44mm-vitoria.png). No celular: [o mapa](docs/prova-visual/celular-mapa.png) e [o bando](docs/prova-visual/celular-mapa-bando.png).

**O que falta na v0.1:**

- as missões com história: aceitar, ir até o lugar e lutar lá; e a missão principal, a do chefe da Toca das Brasas;
- o combate novo, mais longo e mais difícil, que está sendo feito agora;
- a região 2, com as suas missões;
- o efeito próprio de cada habilidade na luta. Hoje, toda simples é um golpe de 1,8 vez o ataque, e toda forte é um golpe em volta do herói que empurra os monstros. O efeito escrito de cada uma, como o sangramento da Investida, vem depois;
- os chefes e os companheiros no motor da luta, com o primeiro castelo;
- os APKs em Releases, com a assinatura definitiva.

## A história

A história inteira está em [docs/HISTORIA.md](docs/HISTORIA.md), e as falas de todas as cenas, em [docs/DIALOGOS.md](docs/DIALOGOS.md). Aqui fica o resumo.

**Em uma frase.** Um camponês, ou uma camponesa, recebe os poderes da deusa **Paimon** para matar o Rei Demônio e descobre que é a próxima colheita dela. O lema do jogo é *quem mata o rei herda a coroa*.

**A premissa.** O herói tem 17 anos, mora em Vila Aurora com a avó, a **Vó Ume**, e o irmão caçula, **Yuto**, e treina com **Piaro**, um velho mestre que já lutou com a lança. No Dia da Aurora, demônios atacam a vila, e Paimon desce num feixe de luz para dar a bênção ao herói: a Marca da Aurora, um sol dourado na mão. Só que o Rei Demônio não pode morrer enquanto houver um selo de pé: os 4 Arquidemônios e os seus 8 Altos Demônios.

**O ciclo, que o jogador descobre aos poucos.** O Rei Demônio é sempre o herói anterior. Cada demônio da cadeia que o herói mata enche a Marca, e quando ele mata o rei com a Marca cheia, a coroa se forma sobre a cabeça dele. Os quatro companheiros mais próximos viram os novos Arquidemônios. Assim, nenhum herói forte ameaça a Deusa, e o medo que o novo rei espalha faz o mundo rezar para ela. "Vocês plantam trigo. Eu planto heróis. E colho reis." Este é o 41º ciclo.

**O elenco.**

- **Os Quatro Fiéis**, os companheiros que a Igreja manda juntar: **Akari**, aprendiz do templo e amiga de infância (a fé); **Kazan**, mercenário de machado (a justiça); **Dona Berta**, cozinheira meio-ogra, de frigideira (a generosidade); e **Moll Mão-Leve**, batedora de carteiras, de adagas (a prudência). Cada um espelha um companheiro do herói anterior, que hoje é um Arquidemônio, e corre o risco de virar o próximo. Na luta, cada um dá um bônus passivo ao herói e, nas lutas importantes, luta ao lado dele.
- **Diabolus**, o Rei Demônio, foi **Julius**, o herói de 45 anos atrás e irmão mais velho da Vó Ume. Como Júlio César, que recusou a coroa três vezes, ele disse "não" à Deusa por três noites e aceitou na quarta. A coroa não o deixa falar da Deusa: quando tenta, a palavra sai embaralhada na caixa de texto.
- **Piaro** viu a Marca de Julius ficar vermelha na véspera da última luta e fugiu. Treina os jovens da vila porque sabe que o próximo herói vai sair dali. No Ato III, é o único que a luz da Deusa não prende, e morre quebrando a coroa com a lança que largou na fuga.
- **Sir Leonel**, o rival, "o Prometido" da Igreja, mata um Alto Demônio sem ter a Marca inteira e vira o próximo, na frente do herói. É a primeira vez que o jogador vê a regra do ciclo. Orgulhoso demais para pedir ajuda, toca o berrante tarde demais.
- E mais: **Frei Lourenço**, que prova que a profecia foi alterada e escreve a *Crônica dos Selos* (a frase que abre cada capítulo é dele); o **Hierofante Enso**, o único humano que sabe a verdade; e um povo com nome em cada cidade.

**O final.** Quando o herói mata o rei, a coroa se forma sobre ele, mas o Coração do Dragão e a lança do Piaro a quebram. O herói cai no Reino dos Mortos, solta a alma de Julius e sobe com ele ao Altar dos Céus. Lá, diz "Não" à última oferta da Deusa, toma o lugar dela e apaga a Marca do mundo. No epílogo, um ano depois, Vila Aurora festeja a colheita sem o Dia da Aurora.

### Atos

| Parte | Onde | O que acontece |
| --- | --- | --- |
| Prólogo: A Colheita | Vale do Trigo (níveis 1 a 10) | O treino com Piaro (é o tutorial da luta) e a escolha da primeira classe. Depois, o ataque à vila, a bênção de Paimon e a partida, com Akari |
| Ato I: A Marca da Aurora | Regiões 1 a 5 | Kazan e Dona Berta entram no grupo, e a Moll rouba a bolsa do herói. O Rei Demônio ataca Valcoroa, se mostra imortal e poupa o herói: "Volte quando estiver cheio". No fim, Sir Leonel vira o novo Carniceiro |
| Ato II: Os Doze Selos | Regiões 6 a 10 e os 4 castelos | A Moll entra no grupo. Os castelos, em qualquer ordem, e a prova obrigatória de um dos 4 Altos Dragões. Em cada castelo, uma lembrança da viagem de Julius. Na véspera, Piaro conta tudo |
| Ato III: A Queda do Rei | Castelo do Eclipse | A Galeria dos Reis, a luta contra Diabolus, a coroa sobre o herói e a morte de Piaro, que a quebra com a lança: "Dessa vez eu não fujo" |
| Ato IV: O Reino dos Mortos | Reino dos Mortos | O resgate da alma de Julius, e o berrante de Sir Leonel. Em Valcoroa, os companheiros contam a verdade ao povo |
| Final: O Altar dos Céus | Altar dos Céus | A luta em 3 fases contra a Deusa e a última escolha: "Não" ou "NÃO" |
| Epílogo: A Festa da Colheita | Vila Aurora, um ano depois | O mundo muda conforme o dragão escolhido |

## O mundo: 17 áreas

### 10 regiões comuns

Nomes e níveis são *sugestões*, menos a Vila Aurora. Cada região tem uma cidade, com a loja de equipamento (veja [Lojas](#lojas)).

| # | Região | Nível | Cidade | Chefe da área (missão principal) | Destaque |
| --- | --- | --- | --- | --- | --- |
| 1 | Vale do Trigo | 1–10 | Vila Aurora | Fagulho, o Diabrete-Mor | Vila natal, com o prólogo e o tutorial |
| 2 | Bosque dos Sussurros | 10–18 | Aldeia do Musgo | Tecelã de Sombras | Floresta antiga |
| 3 | Estrada Real | 18–26 | Valcoroa | Barão de Ferrugem | Capital do reino, com a guilda e o maior quadro de missões |
| 4 | Lagos de Névoa | 26–34 | Brumal | Bruxa do Brejo | Vilarejos de pescadores |
| 5 | Montes de Ferro | 34–42 | Forja Funda | Rachapedra, o ogro demoníaco | Minas dos anões e covil de Voltheron, o Dragão da Tempestade |
| 6 | Costa das Gaivotas | 42–50 | Porto Gaivota | Capitão Lodo | Porto e grutas marinhas, com o covil de Nerissa, a Dragoa das Marés |
| 7 | Deserto de Âmbar | 50–58 | Oásis Dourado | Rei Escaravelho | Dunas e oásis |
| 8 | Tundra de Cristal | 58–66 | Vila Geada | Uivo Branco | Neve eterna e covil de Hjalmira, a Dragoa do Gelo |
| 9 | Ruínas de Aeloria | 66–74 | Refúgio de Aeloria | Bibliotecário Oco | Antiga capital élfica |
| 10 | Terras de Cinza | 74–82 | Forte da Cinza | Fornalha Viva | Vulcão e covil de Ignavar, o Dragão do Fogo |

O nível mais alto de cada região é o **teto**: o herói para nele até vencer o chefe da área, que é a missão principal da região. A vitória levanta o teto para o da região seguinte e abre o caminho para ela.

### 4 regiões dos Arquidemônios

*Sugestão de tema:* cada Arquidemônio representa um pecado e corrompe a sua terra. Os castelos podem ser enfrentados em qualquer ordem, e cada um tem um nível recomendado.

| Arquidemônio (*sugestão de nome*) | Região | Castelo | Nível |
| --- | --- | --- | --- |
| Karzog, da Ira | Campos Escarlates, uma planície em guerra eterna | Fortaleza Escarlate | ~45 |
| Vorag, da Gula | Brejo Faminto, um pântano que devora tudo | Castelo Afundado | ~55 |
| Mamrak, da Ganância | Desfiladeiro Dourado, com seu ouro amaldiçoado | Cidadela de Ouro | ~65 |
| Lucendra, da Soberba | Picos de Obsidiana, acima das nuvens | Torre de Obsidiana | ~75 |

### 3 áreas especiais

| Área | Nível | Observação |
| --- | --- | --- |
| Castelo do Rei Demônio | 82–88 | Fica numa região própria, separada dos outros castelos |
| Reino dos Mortos | 88–94 | Onde está a alma do antigo herói |
| Altar dos Céus | 94–100 | Batalha final contra a Deusa |

## A cadeia de selos

Com os nomes do jogo (veja [Nomes](#nomes)):

```
Diabolus, o Rei Demônio ....... imortal enquanto houver um Arquidemônio vivo
├── Karzog, Arquidemônio da Ira ...... imortal enquanto houver um Alto Demônio dele vivo
│   ├── Rhazor, o Carniceiro
│   └── Skarna, a Lâmina Rubra
├── Vorag, Arquidemônio da Gula
│   ├── Bulgor, o Inchado
│   └── Vessa, a Sanguessuga
├── Mamrak, Arquidemônio da Ganância
│   ├── Kobrix, o Cobrador
│   └── Midra, a Moedeira
└── Lucendra, Arquidemônia da Soberba
    ├── Seraphel, o Espelho
    └── Varion, o Cavaleiro sem Rosto
```

São 5 castelos: 4 com um Arquidemônio e os seus 2 Altos Demônios em cada um, e um do Rei Demônio. Ao todo, o jogo tem 8 Altos Demônios, 4 Arquidemônios e 1 Rei.

**No jogo:**

- Cada castelo tem 3 alas. Os 2 Altos Demônios ficam em duas delas, que podem ser feitas em qualquer ordem, e o Arquidemônio fica na ala do topo.
- Um chefe protegido aparece com um ícone de selo. Dá para lutar com ele, mas a vida dele nunca cai abaixo de 1. É preciso fugir e quebrar os selos primeiro.
- O menu **Selos** mostra a árvore acima e marca quem já caiu.

## Os 4 Altos Dragões

![Os 4 Altos Dragões](docs/prova-visual/dragoes.png)

- Os dragões não tomam partido na guerra. Cada um vive num covil em uma das regiões comuns: **Voltheron**, o Dragão da Tempestade, no Pico da Tempestade, nos Montes de Ferro; **Nerissa**, a Dragoa das Marés, na Gruta das Marés, na Costa das Gaivotas; **Hjalmira**, a Dragoa do Gelo, no Palácio de Gelo, na Tundra de Cristal; e **Ignavar**, o Dragão do Fogo, no Coração do Vulcão, nas Terras de Cinza.
- **O desenho.** Os 4 têm uma cena de corpo inteiro, em 128×128, no mesmo estilo dos demônios, cada um no seu covil. Voltheron parte da imagem que você mandou, mas o desenho é original: é branco, com uma coroa de lâminas de ouro em volta da cabeça e a asa erguida, de pele escura com veias de raio douradas, e se debruça na borda do Pico da Tempestade para olhar o herói, pequeno lá embaixo, ao lado da pedra de ferro onde o raio cai. Nerissa manteve o corpo de serpente do mar, em S, e ganhou as cores e os enfeites do dragão-azul do mar, a lesma *Glaucus atlanticus*: as costas azul-cobalto com a risca escura, os lados prateados, o ventre branco e, no lugar das barbatanas, leques de dedos finos, debaixo da lua. Hjalmira está sentada de lado, como uma estátua, no Palácio de Gelo, com as asas de cristal fechadas e uma coroa de cristal, entre os espelhos, com a aurora no céu e o chão que reflete. E Ignavar, o mais velho, ronda baixo na caverna do vulcão, de obsidiana rachada de lava, com as asas queimadas, um chifre de carneiro e o outro quebrado, aceso por baixo pelo rio de lava.
- **A prova do dragão.** Para ganhar o poder de um dragão, o herói enfrenta a prova dele: um duelo, sozinho, no formato das lutas com chefe, com as mesmas marcas no chão e as mesmas regras de justiça. O dragão não usa toda a força: nenhum golpe dele tira mais de 25% da vida do herói. Quando a vida dele chega a um terço, ele diz "Basta!", para e dá o poder. Ninguém morre: o herói não mata o dragão, e, se o herói cair, o dragão para a luta, e dá para tentar de novo sem perder nada. A prova é no nível do herói, e nunca abaixo do nível mais alto da região do dragão: 16, 19, 27 e 35.
- **Cada prova testa uma coisa e tem uma regra própria:**
  - **Voltheron testa a coragem: "Não fuja."** Ele luta de perto e deixa a tempestade cuidar de quem fica longe: quem foge dele por mais de 5 s leva o próximo raio.
  - **Nerissa testa a compaixão: "Salve os pescadores."** A maré sobe na gruta, e o herói precisa soltar três pescadores presos nas redes. Enquanto ele solta um, ela não ataca.
  - **Hjalmira testa a verdade: "Ache a verdadeira."** Num labirinto de espelhos, ela ataca pelos reflexos, e só a verdadeira tem sombra no chão.
  - **Ignavar testa a resistência: "Aguente."** Sem poção, com a lava que não esfria, e, no fim, ele quase solta o fogo inteiro, uma vez, e para.
- Cada dragão tem 2 fases antes do "Basta!", 2 bônus, 6 golpes, um ponto fraco e marcas que nenhum chefe nem outro dragão tem. Está tudo em [docs/DRAGOES.md](docs/DRAGOES.md), gerado dos dados do jogo. Os números são *sugestão*, para acertar depois de jogar.
- **O dragão é obrigatório** antes do Castelo do Eclipse: só um dragão atravessa o Abismo de Cinzas.
- O herói só pode ter o poder de **um** dragão. Depois que ele aceita um, os outros três o recusam para sempre. A escolha muda as habilidades e dá motivo para jogar de novo.
- **O poder do dragão é uma especialização.** Ele transforma a classe numa versão avançada, ligada ao dragão, com habilidades e visual novos. Como o herói troca de classe quando troca de arma, a especialização vale para as 10 classes, e são 40 classes com o dragão. O nome junta a classe e o elemento: com Ignavar, o Espadachim vira **Espadachim do Fogo**; com Voltheron, o Arqueiro vira **Arqueiro da Tempestade**; e assim também com **das Marés** e **do Gelo**. O Mago Elemental vira só **Mago**, como o Mago do Gelo, e o Mago das Sombras vira **Bruxo**, como o Bruxo do Fogo.
- Em cada classe, a especialização dá o elemento do dragão nos ataques, 1 bônus de classe a mais e 2 habilidades novas, liberadas na proficiência 10: uma simples e uma forte, que entram nas opções da montagem. São 80 habilidades novas, e as ults das armas ganham o elemento do dragão. Cada habilidade tem 2 ou 3 efeitos e combina com o bônus e com a outra habilidade da classe. O raio guarda cargas e salta de inimigo em inimigo; a água molha, puxa e volta como a maré; o gelo deixa lento, depois prende e congela; e o fogo queima e faz explodir o que já está queimando.
- **O Coração do Dragão** dá também um poder do dragão, que vale em qualquer classe. O de Voltheron solta um trovão, uma vez por luta, quando a vida cai abaixo de 25%; o de Nerissa cura devagar depois de 3 s sem levar dano; o de Hjalmira deixa as marcas dos golpes dos inimigos 20% mais tempo no chão; e o de Ignavar tira 15% do dano recebido, e as queimaduras não pegam no herói.
- **As armas ganham o dragão, e isso já está no jogo.** Depois da bênção, o metal das 70 armas ganha a cor do dragão (branco com ouro, azul-cobalto com branco, branco-azulado ou obsidiana), a empunhadura ganha escamas e o elemento sobe em volta: faíscas com Voltheron, bolhas com Nerissa, flocos de neve com Hjalmira e brasas com Ignavar ([catalogo-armas-dos-dragoes.png](docs/prova-visual/catalogo-armas-dos-dragoes.png)). A forma de cada arma não muda, só a cara.
- **Na história:** o poder do dragão, o Coração do Dragão, é o que impede a Deusa de transformar o herói no novo Rei Demônio, e por isso a escolha pesa no final.
- *Sugestão para a batalha:* a Deusa é imune à Luz, o elemento dos poderes que ela mesma deu ao herói. Na luta final, quem faz a diferença são o poder do dragão e o antigo herói.

## Nomes

A deusa é **Paimon**, o mestre é **Piaro** e o Rei Demônio é **Diabolus**. A maior parte das pessoas do mundo tem nomes de mangá, como você pediu, e cada um quer dizer alguma coisa. Os cinco que você pediu para repensar ganharam nomes europeus, como nos animes de fantasia medieval, cada um inspirado numa figura histórica ou lendária parecida com ele: **Julius** (Júlio César), **Dona Berta** (Berta Pé-Grande), **Moll Mão-Leve** (Moll Cutpurse), **Sir Leonel** (Leonel, o cavaleiro do Graal) e **Frei Lourenço** (Lorenzo Valla). A lista completa, com o significado e a inspiração, está em [docs/HISTORIA.md](docs/HISTORIA.md#os-nomes). Os demônios, os dragões, os anões e os elfos têm nomes de outros povos. Você decidiu manter os nomes como estão:

| Quem | Nome |
| --- | --- |
| Título do jogo | **Crônica dos Selos**. Outras opções: O Ciclo de Paimon, Os Cinco Castelos e Herdeiros da Deusa |
| Rei Demônio | **Diabolus**, como você escolheu. O nome de herói dele era **Julius**, e é assim que ele volta a se chamar no Reino dos Mortos |
| Arquidemônios | **Karzog**, da Ira; **Vorag**, da Gula; **Mamrak**, da Ganância; e **Lucendra**, da Soberba |
| Altos Demônios de Karzog | Rhazor, o Carniceiro, e Skarna, a Lâmina Rubra |
| Altos Demônios de Vorag | Bulgor, o Inchado, e Vessa, a Sanguessuga |
| Altos Demônios de Mamrak | Kobrix, o Cobrador, e Midra, a Moedeira |
| Altos Demônios de Lucendra | Seraphel, o Espelho, e Varion, o Cavaleiro sem Rosto |
| Altos Dragões | **Ignavar** (fogo), **Hjalmira** (gelo), **Voltheron** (tempestade) e **Nerissa** (marés) |
| Regiões e cidades | As da tabela de [regiões](#10-regiões-comuns) |
| Vendedores | Os da tabela de [lojas](#lojas) |
| A família do herói | **Vó Ume**, a avó, irmã caçula de Julius, e **Yuto**, o irmão de 9 anos |
| Os Quatro Fiéis | **Akari**, **Kazan**, **Dona Berta** e **Moll Mão-Leve** |
| O rival | **Sir Leonel**, o Prometido, Cavaleiro da Aurora |
| A Igreja | **Hierofante Enso**, em Valcoroa, e **Madre Ayame**, em Vila Aurora |
| Aliados | **Frei Lourenço**, Raika, Rei Hidemaro, Vovó Carvalha, Vovô Grum, Comandante Tomoe e Rokumon, o barqueiro |
| Os nomes humanos dos Arquidemônios | Mamoru (Karzog), Koji (Vorag), Zenji (Mamrak) e Ruri (Lucendra) |
| Outros vilões | Fagulho, o Diabrete-Mor; Grilhão, o Carcereiro; e o Rei que Você Seria |
| Castelo do Rei Demônio | **Castelo do Eclipse** |

## Classes e armas

### Como funciona

- **A arma equipada define a classe.** Com adagas, o herói é Assassino; com um arco, é Arqueiro. Fora da batalha, dá para trocar de arma, e de classe, a qualquer momento.
- **Cada classe tem 5 bônus**, que valem enquanto a arma dela estiver equipada.
- **Cada tipo de arma tem a sua proficiência**, de 1 a 10. Ela sobe quando o herói luta com aquela arma, e os níveis de proficiência liberam as habilidades da classe. A proficiência de uma arma não se perde quando o herói troca de arma.
- **6 habilidades por classe:** 3 simples e 3 fortes, que chegam nas proficiências 1, 2, 4, 6, 8 e 10, alternando simples e forte. As simples voltam rápido (recarga de 4 a 6 s); as fortes batem mais, mas demoram mais (8 a 18 s).
- **Na batalha, o herói leva 3 habilidades de arma:** 1 simples e 1 forte, escolhidas antes da luta entre as que a proficiência já liberou, como na montagem de builds do Albion, e a **ult**, que vem da arma. Além delas, a peça de peito dá a habilidade ativa.
- **A ult é da arma, não da classe.** Cada uma das 70 armas tem a sua, e o forcado também: trocar a espada longa pelo sabre crescente troca a ult. Ela não tem recarga: enche com uma barra de energia (veja [Luta no terreno](#luta-no-terreno)).
- Armas de tier mais alto pedem mais proficiência: o número do tier. Uma espada T4, por exemplo, pede proficiência 4 com espadas.
- *Sugestão:* a proficiência sobe mais rápido contra inimigos do nível do herói ou acima, para não compensar ficar batendo em inimigos fracos.

### O mestre e a primeira classe

No Vale do Trigo mora Piaro, um velho mestre que já foi um guerreiro lendário. O treino com ele é o tutorial: o camponês experimenta as armas e, no fim, escolhe a primeira classe, que já começa com proficiência 2. Tudo isso acontece **antes** do ataque à vila e da bênção da Deusa. As outras armas aparecem depois, em lojas, baús e recompensas de missão.

Antes do treino, o herói só tem o forcado da fazenda, que conta como uma lança.

### As 10 classes

O que cada habilidade e cada ult faz, com as porcentagens e as recargas, está em [docs/HABILIDADES.md](docs/HABILIDADES.md), que é gerado a partir dos dados do jogo e nunca fica diferente dele. Aqui ficam os bônus e os nomes. O número antes de cada habilidade é a proficiência que a libera. Toda classe tem uma habilidade de movimento, marcada com ➜, entre as fortes, para fugir dos ataques ou chegar perto. É um primeiro rascunho: os valores vão ser ajustados nos testes.

**1. Espadachim (espada).** Equilibrado, rápido e mestre do contra-ataque.
- **Bônus:** +10% de ataque, +10% de velocidade (de movimento e de ataque) e +10% de chance de crítico. Tem 20% de chance de contra-atacar quando é atingido de perto, e os críticos causam sangramento.
- **Simples:** 1, Corte Duplo; 4, Talho; 8, Corte Giratório.
- **Fortes:** 2, ➜ Investida; 6, Guarda Alta; 10, Golpe Preciso.
- **Ults das 7 armas:** Riposta, Corte do Horizonte, Lua Cheia, Coluna Solar, Mordida do Dragão, Dança das Lâminas e Corte Vulcânico.

**2. Lanceiro (lança).** Alcance longo e golpes que furam defesas.
- **Bônus:** alcança mais longe que as outras armas de perto, e os golpes ignoram 25% da defesa do alvo. Tem também +10% de ataque, +10% de defesa e +25% de dano contra chefes.
- **Simples:** 1, Estocada; 4, Perfurar Fileira; 8, Quebra-Guarda.
- **Fortes:** 2, ➜ Salto; 6, Muralha de Lanças; 10, Varredura.
- **Ults das 7 armas:** Carga do Javali, Lança Celeste, Roda da Lua, Lança do Trovão, Mergulho do Dragão, Maremoto e Ceifa Tripla.

**3. Guerreiro (machado).** Dano bruto, e fica mais perigoso quando está ferido.
- **Bônus:** +20% de ataque e +15% de vida. Com a Fúria, quanto menos vida, mais dano, até +40%. Cada golpe tem 15% de chance de atordoar, e o Guerreiro recupera 5% da vida ao derrotar um inimigo.
- **Simples:** 1, Golpe Brutal; 4, Sede de Sangue; 8, Corte Baixo.
- **Fortes:** 2, ➜ Racha-Crânio; 6, Rodopio; 10, Grito de Guerra.
- **Ults das 7 armas:** Golpe do Lenhador, Fúria Imortal, Duas Luas, Fúria do Sol, Retalhar, Fenda de Magma e Ira do Bosque.

**4. Guardião (martelo e escudo).** O tanque: aguenta tudo e devolve.
- **Bônus:** +30% de vida, +25% de defesa, +15% de resistência mágica e 20% de chance de bloquear todo o dano de um golpe. Parado, ergue o escudo e recebe 15% menos dano.
- **Simples:** 1, Golpe de Escudo; 4, Martelada; 8, Eco do Escudo.
- **Fortes:** 2, ➜ Carga de Escudo; 6, Fortaleza; 10, Terremoto.
- **Ults das 7 armas:** Tempestade de Maça, Bastião, Muralha de Prata, Sol Invicto, Espelho de Escamas, Queda Vulcânica e Casca de Carvalho.

**5. Arqueiro (arco).** Críticos fortes e dano a distância.
- **Bônus:** +20% de chance de crítico, e os críticos causam o dobro do dano, em vez de 1,5 vez. Tem também +10% de velocidade, +10% de esquiva e +20% de dano contra inimigos voadores.
- **Simples:** 1, Tiro Certeiro; 4, Flecha Envenenada; 8, Tiro Triplo.
- **Fortes:** 2, ➜ Salto para Trás; 6, Chuva de Flechas; 10, Tiro Mirado.
- **Ults das 7 armas:** Abate, Tiro Distante, Leque de Luar, Flecha Trovejante, Mira do Dragão, Flecha Estelar e Estouro da Manada.

**6. Caçador (besta).** Marca a presa, arma armadilhas e acha mais tesouros.
- **Bônus:** o ataque normal marca o alvo, e alvos marcados recebem +20% de dano. Tem +15% de ataque, as armadilhas duram 50% a mais, e os inimigos deixam +15% de ouro e itens.
- **Simples:** 1, Marca do Caçador; 4, Virote Explosivo; 8, Tiro na Fraqueza.
- **Fortes:** 2, Armadilha de Ferro; 6, ➜ Rolamento com Rede; 10, Campo Minado.
- **Ults das 7 armas:** Tiro Relâmpago, Caçada Final, Saraivada, Sol a Pino, Bocarra, Barril Explosivo e Grande Pescaria.

**7. Assassino (adagas).** Rápido, venenoso e letal no primeiro golpe.
- **Bônus:** +20% de velocidade, e o primeiro ataque da luta, ou o primeiro depois de sair das sombras, causa o dobro do dano (+100%). Tem também +15% de chance de crítico, +15% de esquiva e 25% de chance de envenenar a cada golpe.
- **Simples:** 1, Golpe Furtivo; 4, Lâmina Venenosa; 8, Leque de Facas.
- **Fortes:** 2, ➜ Passo Sombrio; 6, Sombra; 10, Executar.
- **Ults das 7 armas:** Tempestade de Facas, Mil Cortes, Picada Lunar, Lâminas da Aurora, Frenesi do Dragão, Estouro de Obsidiana e Tempestade de Areia.

**8. Mago Elemental (cajado).** Fogo, gelo e raio, com dano em área.
- **Bônus:** +25% de poder mágico e +20% de magia (MP). Recupera magia 2 vezes mais rápido, as magias em área causam +15% de dano, e as magias têm 20% de chance de aplicar o efeito do elemento: queimadura, lentidão ou atordoamento.
- **Simples:** 1, Bola de Fogo; 4, Lança de Gelo; 8, Corrente Elétrica.
- **Fortes:** 2, ➜ Teleporte; 6, Muralha de Fogo; 10, Nevasca.
- **Ults das 7 armas:** Bosque de Espinhos, Tríade Elemental, Inverno Eterno, Supernova, Labareda do Dragão, Redemoinho e Meteoro.

**9. Clérigo (cetro).** Cura, protege e pune os demônios com a Luz.
- **Bônus:** as curas são 30% mais fortes, a Luz causa +20% de dano em demônios, e o Clérigo tem +15% de resistência mágica e +15% de magia (MP). Também recupera 1% da vida por segundo.
- **Simples:** 1, Luz Sagrada; 4, Prece; 8, Lança de Luz.
- **Fortes:** 2, Cura; 6, ➜ Passo de Luz; 10, Julgamento.
- **Ults das 7 armas:** Trilha de Luz, Raiar do Sol, Pérola Guardiã, Estrela Cadente, Voo Sagrado, Farol Sagrado e Milagre.

**10. Mago das Sombras (grimório).** Maldições, dreno de vida e dano ao longo do tempo.
- **Bônus:** +20% de poder mágico, e 10% do dano mágico causado volta como vida. As maldições duram 50% a mais, alvos com efeitos negativos recebem +20% de dano, e o Mago das Sombras recupera 10% da magia ao derrotar um inimigo.
- **Simples:** 1, Toque Sombrio; 4, Maldição da Fraqueza; 8, Seta Sombria.
- **Fortes:** 2, Praga; 6, ➜ Forma de Névoa; 10, Medo.
- **Ults das 7 armas:** Página Proibida, Olhar Maldito, Correntes Infernais, Abismo, Couraça Sombria, Nuvem de Corvos e Jardim Sombrio.

## Equipamento

Os números completos, com os atributos de cada tier, os preços, todas as habilidades e as lojas, estão em [docs/EQUIPAMENTO.md](docs/EQUIPAMENTO.md). Esse arquivo é gerado a partir dos dados do jogo e nunca fica diferente dele.

- **5 espaços:** arma, cabeça, peito, pés e capa. Todos aparecem no desenho do herói: na batalha, no mapa e na loja. *Sugestão:* um 6º espaço, de acessório (anel ou amuleto), sem desenho, fica para depois.
- **A arma define a classe.** Algumas armas vêm em par ou em conjunto, como as adagas e o martelo com escudo. São **70 armas**, 7 por classe. O forcado do começo não tem tier.
- **21 conjuntos de armadura**, 7 em cada uma das 3 linhas, que qualquer classe pode usar. Cada conjunto tem cabeça, peito, pés e capa, vendidos em separado:
  - **Placas**, com muita vida e defesa, mas que tiram um pouco de velocidade: Vanguarda, Cavaleiro, Guarda Lunar, Paladino Solar, Dragonário, Cavaleiro do Bosque e Guardião de Obsidiana.
  - **Couro**, com vida e defesa médias, crítico, esquiva e velocidade: Batedor, Rastreador, Lobo Sombrio, Serpe Alada, Caçador de Dragões, Corsário e Nômade das Dunas.
  - **Tecido**, com magia, poder mágico e resistência mágica: Alquimista, Viajante Arcano, Sábio, Oráculo Celeste, Arquimago Estelar, Vigia do Crepúsculo e Monge Peregrino.
- **As peças são equivalentes.** No mesmo tier, as peças de uma linha num mesmo espaço têm os mesmos atributos, e as armas de uma classe também. O que muda de uma para outra é a habilidade:
  - o **peito** dá uma habilidade **ativa**, que vira um botão a mais na luta, com recarga;
  - a **cabeça**, os **pés** e a **capa** dão uma **passiva** cada;
  - cada **arma** tem um **benefício** próprio.

  São 21 ativas, 63 passivas e 70 benefícios, todos diferentes. Os efeitos não mudam com o tier: só os atributos crescem. As peças se misturam, e as passivas se somam: dá para usar o capuz do Rastreador com as botas do Cavaleiro, por exemplo.
- **8 tiers, do T1 ao T8.** O desenho de uma peça é o mesmo em todos os tiers; só muda a gema engastada nela, que brilha no T7 e no T8. O tier multiplica os atributos do T1, até ×4,2 no T8, e pede um nível mínimo. As armas pedem também a proficiência com o tipo:

| Tier | Gema | Nível mínimo | Proficiência (armas) | Preço da arma | Conjunto completo |
| --- | --- | --- | --- | --- | --- |
| T1 | Quartzo | 1 | 1 | 60 | 130 |
| T2 | Âmbar | 3 | 2 | 150 | 315 |
| T3 | Jade | 6 | 3 | 320 | 675 |
| T4 | Safira | 9 | 4 | 600 | 1260 |
| T5 | Ametista | 15 | 5 | 1000 | 2100 |
| T6 | Rubi | 18 | 6 | 1600 | 3360 |
| T7 | Topázio, que brilha | 26 | 7 | 2500 | 5250 |
| T8 | Diamante, que brilha | 30 | 8 | 4000 | 8400 |

- **Os desenhos são próprios.** O nível de detalhe se inspira em RPGs como o Albion, mas nenhuma peça copia outro jogo.

### Lojas

Cada cidade tem um vendedor de equipamento, que vende as 70 armas e as 84 peças de armadura, todas no tier da cidade. O tier segue a faixa de nível da região; como são 10 cidades e 8 tiers, Forja Funda e Vila Geada repetem o tier da cidade anterior (decidido: fica assim). Os vendedores são *sugestões*:

| Cidade | Vendedor | Tier |
| --- | --- | --- |
| Vila Aurora | Tetsu, ferreiro | T1 |
| Aldeia do Musgo | Hisa, curtidora | T2 |
| Valcoroa | Mestre Bizen, armeiro do rei | T3 |
| Brumal | Tsumugi, tecelã | T4 |
| Forja Funda | Brom, ferreiro anão | T4 |
| Porto Gaivota | Capitã Isana, mercadora do porto | T5 |
| Oásis Dourado | Zahir, mercador de caravana | T6 |
| Vila Geada | Shimo, peleira | T6 |
| Refúgio de Aeloria | Elarin, armeiro élfico | T7 |
| Forte da Cinza | Ittetsu, o último ferreiro | T8 |

**Na tela da loja**, o vendedor fica atrás do balcão e o herói, na frente, já vestido com a peça escolhida. As abas são Armas, Placas, Couro e Tecido. Os atributos aparecem em verde quando são melhores que os da peça que o herói usa no mesmo espaço e em vermelho quando são piores. No relógio, a bezel troca a peça e um toque mostra a habilidade inteira; nas armas, outro toque mostra a ult que a arma dá. No celular, cabe a lista das peças do conjunto (ou das 7 armas da classe), a habilidade (nas armas, o benefício e a ult) e o botão de comprar.

## Criação do personagem

Antes da jornada, o jogador escolhe:

- **Herói ou heroína:** a heroína tem o rosto mais fino e cílios. A história é a mesma.
- **Nome:** pelo teclado do aparelho. No relógio, também dá para sortear um nome de uma lista.
- **Penteado:** 6 opções: espetado, longo, rabo de cavalo, trança, coque e chanel. Chapéus e elmos escondem a parte de cima.
- **Cor da pele:** 6 tons: clara, rosada, dourada, morena, bronze e escura.
- **Cor do cabelo:** 8 cores: castanho, preto, loiro, ruivo, grisalho, azul-noite, vermelho e verde-musgo.
- **Roupa inicial**, que o herói usa quando está sem armadura:
  - **Lenhador:** camisa, colete de couro e lenço vermelho;
  - **Lavrador:** chapéu de palha e túnica azul;
  - **Andarilho:** capa verde e túnica cor de ferrugem.

A aparência vale para todas as telas: mapa, batalha e diálogos. O equipamento vai por cima: a armadura substitui a roupa inicial, o elmo cobre o cabelo, e a arma aparece na mão, na batalha, ou nas costas, no mapa.

## Como se joga

### Controles

- Você **toca** em botões grandes e no chão do mapa e da luta.
- A **bezel** rola as listas e, na batalha, troca o alvo. No Watch 8 Classic ela é giratória; no Watch 8 comum, funciona a bezel por toque.
- No relógio, **deslizar para a direita** volta para a tela anterior, como em todo o Wear OS; na batalha, o gesto abre a pausa. No celular, o gesto ou o botão de voltar faz o mesmo.
- O relógio e o celular **vibram** quando o herói leva um golpe forte, quando sobe de nível e quando aparece um chefe.
- No mapa, você toca no chão e o herói anda até lá pelo caminho mais curto, desviando das casas, das cercas e da água; arrastando o dedo, ele vai atrás. Tocar numa porta, numa placa, num baú ou num morador leva o herói até lá e faz o que ele faz. No relógio, a coroa escolhe entre o que está perto, e a etiqueta embaixo confirma; no celular, o botão acima dos atalhos faz o mesmo.
- **No celular**, a cena fica em cima e os controles embaixo, ao alcance do polegar, como num console portátil de duas telas.

### Telas

1. **Título:** Continuar, Novo jogo e Opções.
2. **Criação do personagem:** nome, pele, cabelo e roupa inicial.
3. **Mapa do mundo:** as regiões ligadas por estradas. Toque numa região para entrar nela.
4. **Região:** um mapa grande em pixel art, que o herói atravessa a pé, com a vila, as áreas de monstros, os moradores, os bandos e os baús. No celular, a ficha do herói fica no alto e os atalhos embaixo; no relógio, a vida aparece no alto, e o botão do menu, no pé da tela.
5. **Vila:** a casa da família, a estalagem (para curar), a loja de equipamento (veja [Lojas](#lojas)), o quadro de missões e o templo da Deusa. O herói entra em cada um pela porta.
6. **Luta:** no próprio mapa da região, com a câmera afastada, o herói e os monstros se movendo em tempo real. No relógio, a vida e a magia acompanham a borda redonda da tela, e os botões de habilidade ficam embaixo.
7. **Antes da luta com chefe:** uma cena de uns 5 segundos mostra que a luta é com um chefe. A tela escurece, o selo do demônio se desenha atrás dele, e a silhueta sobe do escuro só com os olhos acesos. Um clarão e um tranco revelam o desenho de 128×128, com fogo no chão e brasas subindo, e o letreiro mostra o posto, o nome e o título, na cor do pecado. Por fim, o chefe provoca o herói pelo nome. O Leonel, que luta no lugar do Rhazor no fim do Ato I, entra com o letreiro de Cavaleiro da Aurora, nas cores frias da Aurora; o letreiro racha em brasa, quebra em cacos num clarão, e volta como o de Alto Demônio da Ira. No relógio, a fala fica no lugar do letreiro; no celular, entre faixas de cinema, o chefe aparece em dobro, e a fala fica embaixo do letreiro. Um toque pula para o fim. As provocações estão em [docs/DIALOGOS.md](docs/DIALOGOS.md#antes-das-lutas-com-chefe).
8. **Diálogos:** caixa de texto com o retrato do personagem em pixel art, sobre o mapa com a luz da cena (dia, fim de tarde, noite ou o feixe da Deusa). Toque para avançar. Quando o jogador escolhe a resposta, as opções aparecem na caixa, com uma seta.
9. **Menu:** status, equipamento (com o herói grande, mostrando cada peça), classes e proficiências, habilidades (a montagem da luta, no campo de treino), itens, selos e opções.

### Luta no terreno

A luta é em **tempo real**, como no Albion, com o visual da era GBA. Não é por turnos, e não existe uma tela de batalha separada: os monstros andam pelo mapa da região, e a luta começa ali mesmo, no terreno onde o herói está. Árvores, pedras, trigo, água e fogo mudam a luta.

A luta de exemplo, jogada do começo à vitória, está em movimento em [`docs/prova-visual/luta-relogio.gif`](docs/prova-visual/luta-relogio.gif).

- **Antes da luta:** no campo de treino do Piaro (no menu, em Habilidades), o herói monta a luta, de frente para um boneco de palha: escolhe a simples e a forte entre as 3 de cada e vê a ult da arma e a ativa do peito. As que a proficiência ainda não liberou aparecem com cadeado. No relógio, a bezel troca a opção e um toque mostra o texto inteiro.
- **A câmera:** na luta, ela se afasta para mostrar o terreno em volta: 15 tiles de lado no relógio de 44 mm, quase 14 no de 40 mm e 17 de largura no celular. Ela segue o herói com folga e só anda quando ele se afasta do meio, então o chão fica parado enquanto ele luta num lugar só. No relógio, perto da borda do mapa, ela passa um pouco da borda (ali aparece a mata fechada), para o herói não ficar atrás dos botões.
- **A zona da luta:** um círculo tracejado no chão. Perto da borda dele, o círculo fica vermelho; sair dele é fugir.
- **Mover:** no celular, com o direcional embaixo; no relógio, tocando no chão.
- **Atacar:** o herói ataca sozinho o monstro mais perto. Tocando num monstro, ele vira o alvo, e o herói vai até ele. Arco, besta, cajado, cetro e grimório atacam de longe, mas árvores, pedras e casas seguram os tiros; cercas e arbustos, não.
- **O combo:** o ataque normal vem em sequências de 3 golpes, e o terceiro **empurra** o monstro. Empurrado contra uma árvore, pedra, cerca ou casa, ele fica tonto. A cada 10 golpes seguidos sem levar dano, o dano sobe 5%, até +25%.
- **O terreno:**
  - **o trigo e os arbustos escondem:** parado lá dentro, o herói some para os monstros depois de 1 s (para você, ele continua à vista, apagado e com um contorno claro). O primeiro golpe de dentro do esconderijo é uma **emboscada**: +50% de dano, e crítico se o monstro estava acordado.
  - **o trigo pega fogo:** a bola de fogo do diabrete incendeia o trigo, e o fogo se espalha pelo campo e deixa cinzas. Quem pisa nas chamas queima. Na grama, no caminho e na água, o fogo para.
  - **a água rasa** deixa todo mundo mais lento e apaga o fogo; a funda não dá para atravessar, só pela ponte.
  - **o caminho** é mais rápido.
- **Habilidades de arma:** 3 botões. A **simples** e a **forte** são as que o herói escolheu antes da luta, cada uma com o seu tempo de recarga. O terceiro é a **ult** da arma. *Por enquanto, na luta de teste, a simples é um golpe forte no alvo, a forte acerta em volta do herói e a ult é uma explosão grande, que deixa o tempo lento; os efeitos próprios de cada habilidade (veja `docs/HABILIDADES.md`) entram depois.*
- **A ult e a energia:** a ult não tem recarga. A borda do botão dela é uma barra de energia, de 0 a 100, que enche no sentido do relógio: +1 por golpe que acerta, +4 por habilidade que acerta, +6 por ataque marcado no chão de que o herói escapa (+12 com a esquiva perfeita) e +1 a cada 2% da vida que ele perde. Cheia, a borda acende e o botão brilha. A energia que sobra fica para a próxima luta, então dá para guardar a ult para um chefe. A conta dá mais ou menos uma ult por luta comum.
- **Armadura:** a peça de peito dá uma habilidade ativa, num botão a mais, com recarga própria (na luta de teste, um escudo que segura 12 de dano).
- **Esquiva:** uma arrancada curta, de 2 tiles e meio, sem levar dano. Atravessa os monstros e para antes de árvores, pedras, cercas e da água funda. Tem 2 cargas, e cada uma volta em 3 s.
- **Desviar:** antes de um golpe, o monstro marca no chão a área que vai acertar, um círculo ou uma linha, que enche até o golpe sair. A bola de fogo marca onde vai cair; se uma árvore estiver no caminho, ela estoura na árvore.
- **Esquiva perfeita:** esquivar de dentro de um ataque marcado quando faltam 0,2 s ou menos para o golpe deixa o mundo lento por meio segundo (o herói, não), dá 12 de energia e deixa o próximo golpe crítico.
- **Poções:** um botão pequeno bebe uma poção, que cura 40% da vida.
- **Vitória:** as moedas voam dos monstros para o herói, e a janela da vitória mostra o ouro da luta. O fogo que sobrou no trigo só queima o chão.
- No relógio, os avisos no chão duram um pouco mais, porque a tela é pequena. *Sugestão:* uma opção de dificuldade deixa os avisos ainda mais longos.
- Cada luta tem de 1 a 5 monstros comuns, ou um chefe com ajudantes. Os chefes têm várias fases e ataques maiores, como chuvas de fogo e ondas que cobrem metade da zona da luta. Além do círculo e da linha dos monstros comuns, eles marcam no chão leques, rodas e anéis em volta de si, cruzes, tiros, fios, chuvas de círculos, tabuleiros, paredes, metade da zona e a zona inteira, com um abrigo. E as marcas se mexem: seguem o herói, giram, crescem, fecham, quicam, vão e voltam, caem em ordem, ficam no chão ou enganam com uma finta. Cada chefe tem a sua sala, o seu padrão de ataque, os seus bônus e um ponto fraco; a lista completa está em [docs/CHEFES.md](docs/CHEFES.md).
- **Fugir:** saindo da zona da luta, ou pelo menu de pausa, menos em lutas de chefe.
- *Sugestão de elementos:* Luz, Trevas, Fogo, Gelo e Raio. Demônios são fracos contra Luz.
- Efeitos fáceis de entender, cada um com o seu ícone: veneno, queimadura, sangramento, atordoado, lentidão, marca, maldição e escudo.
- **Os companheiros:** cada um dá um bônus passivo ao herói (a Akari cura depois da luta, o Kazan dá mais dano em chefes, a Dona Berta melhora as poções e a Moll acha mais ouro) e, nas lutas importantes, luta ao lado dele, controlado pelo jogo. As lutas importantes são as dos chefes de região, dos Altos Demônios, dos Arquidemônios, do Rei Demônio e do final. Os companheiros não morrem: quando a vida deles acaba, ficam de joelhos até o fim da luta. Os detalhes estão em [docs/HISTORIA.md](docs/HISTORIA.md#os-companheiros-na-luta).
- No Reino dos Mortos, o antigo herói, Julius, luta junto, controlado pelo jogo. Na luta final, lutam ele e os companheiros.
- Duração: lutas comuns levam de 30 s a 1 min, e chefes de 2 a 4 min.

**Os monstros do Vale do Trigo** usam o terreno de jeitos diferentes:

| Monstro | Como ataca | O terreno |
| --- | --- | --- |
| Javali Corrompido (nível 2) | Raspa o casco e investe em linha reta, com a linha marcada no chão | Se a investida bater numa árvore, pedra, cerca ou casa, ele fica tonto por 3 s |
| Espantalho Possuído (nível 3) | Espera parado no trigo, como um espantalho qualquer, e pula em quem passa perto. Chama corvos | O fogo dobra o dano nele, mas, queimando, ele corre sem rumo e põe fogo no trigo por onde passa |
| Corvo Agourento (nível 1) | Voa em volta do herói e mergulha em linha reta | Voa por cima de tudo, e as árvores não seguram os tiros contra ele |
| Diabrete (nível 2) | Fica longe, anda de lado e atira bolas de fogo | As bolas param em árvores, pedras e casas e põem fogo no trigo. Sem ver o herói escondido, atira onde o viu por último |

### Progressão

- O herói vai do nível 1 ao 100. A experiência vem das missões e dos monstros, e o ouro, das missões, dos monstros e das vendas.
- Cada nível pede mais experiência que o anterior: 60 × nível^1,5 + 40 pontos (100 para o nível 2, 1.660 para o 10, 59 mil para o 100). Do nível 1 ao 10 são 7.024 pontos.
- Uma missão paga 60% do que o nível dela pede, e um monstro, 3%. A missão principal, a do chefe da área, paga o dobro. Feita de novo, a missão paga a metade.
- A diferença de nível muda a experiência: contra quem está acima do herói, até 25% a mais; até 2 níveis abaixo, o normal; mais abaixo, 75%, 50%, 30% e, a partir de 6 níveis, 10%. Quem fica forte demais para a região ganha pouco nela.
- **O teto de nível.** Cada região tem um teto, o nível mais alto dela. No teto, a barra de experiência enche e para: só o chefe da área, a missão principal, levanta o teto para o da região seguinte. Depois das 10 regiões, o Castelo do Eclipse (88) e o Reino dos Mortos (94) também têm teto; o Altar dos Céus vai até o 100.
- O nível aumenta a vida, a magia e os atributos. As habilidades da classe vêm da proficiência com cada arma, e a ult vem da própria arma; veja [Classes e armas](#classes-e-armas).
- O equipamento tem 5 espaços, vai do T1 ao T8 e muda o visual do herói; veja [Equipamento](#equipamento).

### Missões de mundo

Cada vila tem um quadro com as missões da região:

- **Caça:** derrotar demônios inferiores.
- **Chefe médio:** enfrentar um demônio médio que aterroriza a região.
- **Resgate ou escolta:** uma historinha curta com 2 ou 3 lutas.
- **Patrulha:** missão repetível, para quem quer subir de nível.

Cada missão tem de 2 a 5 passos, como lutas, eventos e baús, e dura de 1 a 3 minutos.

### Inimigos

| Tipo | Onde aparece | Exemplos (*sugestão*) |
| --- | --- | --- |
| Monstros corrompidos | Regiões comuns | Gosma, Lobo Sombrio, Esqueleto, Aranha gigante |
| Demônios inferiores | Missões de todas as regiões | Diabrete, Cão infernal, Gárgula |
| Demônios médios | Chefes de missão | Cavaleiro Sombrio, Ogro demoníaco, Bruxa do Brejo |
| Altos Demônios (8) | Alas dos castelos | Chefes únicos |
| Arquidemônios (4) | Topo dos castelos | Chefes com várias fases |
| Rei Demônio | Castelo próprio | Chefe com várias fases |
| Deusa | Altar dos Céus | Chefe final, com várias fases |

### Sessões curtas

- O jogo salva sozinho depois de cada luta, de cada passo de missão e de cada compra. Se a tela apagar ou você sair, ele volta onde parou. Só uma luta pela metade não fica salva: se o app for fechado de vez, ela recomeça.
- Nada roda em segundo plano, então o jogo fechado não gasta bateria.

## Visual

- A pixel art segue o espírito da era GBA: tiles de 16×16, sprites coloridos com contorno, retratos nos diálogos e caixas de texto com moldura.
- **A arte é própria.** O jogo não copia sprites, interface, fontes nem músicas de Pokémon. Assim ele é 100% seu e pode ir para a Play Store sem problema de direitos autorais.
- **Nitidez:** cada pixel do jogo vira um bloco de 3×3 pixels da tela, o que dá uma área de 160×160 no Watch 8 de 44 mm e de 146×146 no de 40 mm. Num celular de 1080 px de largura, o bloco é de 5×5 e a área tem 216 pixels de largura. Na luta, o terreno usa blocos um pouco menores (2×2 no relógio e 4×4 nesse celular), para a câmera mostrar mais chão; a interface por cima continua nos blocos de sempre. A escala é inteira, então nada fica borrado.
- Na luta, o herói tem o tamanho do mapa, 20×22 pixels, com a arma na mão, em guarda ou golpeando; os monstros comuns, de 16×16 a 32×32 (o diabrete tem 27×30); e os chefes, de 48×48 a 64×64. Nas telas de criação e de equipamento, o herói aparece grande, com 44×48, para mostrar cada peça. A fonte pixelada também é própria e tem acentos e ç.
- **O herói muda com o equipamento:** ele é montado em camadas (corpo, cabelo, roupa ou armadura, capa, cabeça e arma), e a cor da pele e do cabelo vêm da criação do personagem. No mapa, o herói pequeno, de 20×22, também mostra as peças de cada conjunto e a arma nas costas.
- Cada região tem a sua paleta (floresta, neve, vulcão...). Alguns inimigos são variações de cor de outros, como nos jogos da época.
- **Como a arte é feita:** eu desenho os sprites pixel a pixel em scripts, na pasta `ferramentas/arte`. Os scripts sombreiam cada material e geram o código Kotlin com os desenhos; o jogo monta o herói em camadas e troca as cores da pele, do cabelo e do material na hora. *Opcional:* para chefes e retratos, dá para gerar ilustrações com a sua conta Higgsfield (gasta créditos seus) e convertê-las para pixel art.
- A tela do relógio é AMOLED, e preto economiza bateria. Os menus têm fundo escuro, e só as cenas de mapa e batalha são coloridas.
- **O estilo novo:** os 13 demônios da cadeia já têm desenho de corpo inteiro, em 128×128, num estilo de fantasia sombria, com mais detalhe e sombreado ([demonios.png](docs/prova-visual/demonios.png)), e os 4 Altos Dragões também ([dragoes.png](docs/prova-visual/dragoes.png)). Os retratos do Piaro e do Diabolus, em 64×64, seguem o mesmo estilo. Você aprovou levar o jogo inteiro para ele, em 4 fases, e pediu um visual caprichado também na luta:
  1. os retratos do elenco, em 64×64, no estilo do Piaro e do Diabolus;
  2. a apresentação de cada chefe, com o desenho de 128×128 na tela antes da luta (já está no jogo, veja o [catalogo-chefes.png](docs/prova-visual/catalogo-chefes.png)), e os chefes na luta com 64 a 96 pixels;
  3. o herói, os equipamentos e os monstros comuns redesenhados com uns 32 pixels de altura (hoje o herói tem 20×22). Maiores que isso, eles tapariam o terreno na tela do relógio, e a luta depende de ver o chão;
  4. os mapas, o chão e os efeitos da luta, como os golpes, os acertos, o fogo, a luz e o sangue.
- **Demônio tem cara de demônio:** nada de auréola, sol ou luz dourada de templo neles. A luz fria que vaza de Varion é a luz da Deusa, e faz parte da história dele. Os dragões não são demônios: neles vale o brilho do elemento, como o raio, a água, o gelo e a lava.

## Tecnologia

- Kotlin Multiplatform: um núcleo único com as regras, a arte e as telas, desenhadas por um desenhista próprio de pixel art com escala inteira. Por cima dele vêm 2 apps finos, o de Wear OS para o relógio e o de Android para o celular. *Sugestão:* uma versão web, para jogar no navegador.
- O jogo roda a 30 quadros por segundo, mas a tela só é redesenhada quando a imagem muda: num menu parado, o relógio não gasta nada desenhando. Na luta, a tela fica acesa; fora dela, apaga no tempo normal do aparelho.
- **Os apps:** um módulo Android, `app`, com 2 versões, `relogio` (Wear OS 3 ou mais novo) e `celular` (Android 8 ou mais novo). Cada uma é uma tela só, que amplia o quadro do núcleo em escala inteira e passa a ele os toques, a coroa e o voltar. Os apps não usam nenhuma biblioteca além do próprio Android: o APK do celular tem 274 KB, e o do relógio, 683 KB.
- Os testes do app rodam num Android simulado (o Robolectric), sem emulador. Eles abrem o jogo no relógio redondo e no celular, tocam, giram a coroa, abrem a pausa, conferem que a tela parada não é redesenhada e leem a partida salva no arquivo.
- *Próximo passo técnico:* passar para o Android Gradle Plugin 9, que pede o Gradle 9. Hoje o projeto usa o AGP 8.13 com o Gradle 8.14.
- O jogo não usa internet nem pede permissões. A meta é um APK com menos de 10 MB.
- As regras de batalha e de progressão têm testes automáticos, e os prints das telas nos dois tamanhos do Watch 8 e no celular são gerados aqui mesmo, sem emulador.
- O GitHub Actions compila os APKs a cada mudança. Quando sai uma versão (tag `v0.1.0`, por exemplo), ele publica os APKs do relógio e do celular, com o SHA-256 de cada um, em Releases.
- A assinatura é sempre a mesma: toda versão sai com a mesma chave, e a atualização instala por cima sem perder o progresso.

## Publicação e instalação

### Agora: GitHub Releases

Cada versão fica em <https://github.com/filipe00x/npm-install--g-omni-route/releases>, com os 2 APKs, `rpg-relogio.apk` e `rpg-celular.apk`, e o SHA-256 de cada um. O repositório já é público. Se quiser um link mais bonito, dá para renomear o repositório em *Settings* no GitHub, e o link antigo continua funcionando.

### Antes de Releases: os APKs de teste

Até a v0.1 sair em Releases, eu gero os APKs aqui e mando para você. Para gerar no seu computador, com o Android SDK instalado, rode `gradle :app:apks` na pasta `rpg`; os APKs saem em `rpg/build/apks`. A instalação é igual à de baixo.

**Um aviso:** os APKs de teste saem assinados com uma chave de depuração. O Android só instala uma versão por cima de outra com a mesma assinatura, então, quando a v0.1 sair com a chave definitiva, será preciso desinstalar a versão de teste antes, e o progresso dela se perde.

### Ferramentas

| Onde | Ferramenta | Para quê |
| --- | --- | --- |
| Relógio | Nenhuma | Basta ativar o modo desenvolvedor |
| Celular Android | **Wear Installer 2**, gratuito na Play Store e o mais simples. Alternativa: **Bugjaeger** | Enviar o APK do celular para o relógio pelo Wi-Fi |
| Computador (opcional) | **SDK Platform-Tools** do Google, com o `adb` | Fazer o mesmo pela linha de comando |

O Wear Installer 2 e o Bugjaeger são de outros desenvolvedores, não do Google. Eles só servem de ponte para o ADB e podem ser desinstalados depois.

### No relógio, pelo celular

1. **Ative o modo desenvolvedor no relógio.** Vá em Configurações › Sobre o relógio › Informações do software e toque 7 vezes em **Versão do software**.
2. **Ligue a depuração.** Em Configurações › Opções do desenvolvedor, ative **Depuração ADB** e **Depuração por Wi-Fi**. O relógio e o celular precisam estar na mesma rede Wi-Fi.
3. **Baixe o APK no celular.** Na página de Releases, toque em `rpg-relogio.apk`, na versão mais recente. Se o celular avisar que o arquivo pode ser perigoso, mande baixar assim mesmo. **Não instale esse APK no celular**, porque ele é para o relógio.
4. **Pareie o celular com o relógio.** Abra o Wear Installer 2. No relógio, em Depuração por Wi-Fi, toque em **Parear novo dispositivo** para ver o IP, a porta e o código de pareamento, e digite esses dados no app.
5. **Instale.** No app, escolha o APK baixado e mande instalar. O jogo aparece na lista de apps do relógio.
6. **Desligue a depuração** depois de instalar. Isso economiza bateria e faz o relógio parar de aceitar conexões.

### No relógio, pelo computador

```sh
adb pair IP:PORTA_DE_PAREAMENTO   # use o código de "Parear novo dispositivo"
adb connect IP:PORTA
adb install -r rpg-relogio.apk
```

### No celular

1. Na página de Releases, baixe `rpg-celular.apk` e abra o arquivo.
2. Se o Android pedir, permita que o navegador ou o app de arquivos instale apps.
3. Como o jogo ainda não está registrado no Google, o Android mostra um aviso. Faça o **fluxo avançado** uma vez: ele passa pelo modo desenvolvedor e, no fim, deixa instalar assim mesmo. Veja a regra no fim desta seção.
4. Se preferir, instale pelo computador com `adb install -r rpg-celular.apk`.

### Atualizações

Para atualizar, baixe o APK novo e instale de novo: no relógio, repita os passos 4 e 5; no celular, os passos 1 a 3. O progresso continua, porque toda versão sai com a mesma assinatura.

### A regra nova do Google no Brasil

Desde 30/09/2026, o Android no Brasil só instala normalmente apps de desenvolvedores verificados pelo Google. Apps sem registro ainda podem ser instalados pelo ADB, que é o caminho do relógio, ou pelo fluxo avançado, que pede uma configuração única no modo desenvolvedor e mostra um aviso antes de instalar. Estudantes e hobistas também podem registrar o jogo na distribuição limitada, sem taxa e sem documento, para instalar em até 20 aparelhos sem o aviso. Quando o jogo for para a Play Store, a sua conta passa pela verificação completa. Fonte: [Android developer verification](https://developer.android.com/developer-verification).

### Depois: Play Store

**Você:**

- cria a conta no Google Play Console (taxa única de US$ 25) e verifica a identidade;
- envia o pacote e responde ao questionário de classificação etária;
- se a conta for pessoal e nova, faz um teste fechado com 12 pessoas por 14 dias seguidos antes de liberar o jogo para todo mundo.

**Eu preparo:**

- o pacote AAB assinado;
- os textos da loja em português e inglês, os prints redondos e o ícone;
- a política de privacidade (o jogo não coleta dados).

Enquanto o teste fechado não termina, o teste interno da Play Store já permite instalar o jogo em até 100 contas convidadas.

## Etapas

| Etapa | Entrega |
| --- | --- |
| 0. Prova de visual | Prints no tamanho real do relógio e do celular: mapa, luta no terreno (com um GIF), diálogos com os retratos, criação do personagem, loja e o herói com os equipamentos. Servem para você aprovar o estilo antes de eu produzir o resto da arte |
| v0.1, a primeira versão jogável | **Em andamento.** Já está pronto o que está em [O que já dá para jogar](#o-que-já-dá-para-jogar). Entrega: prólogo com o mestre e a escolha da classe, a luta no terreno, as 10 classes com os bônus, as habilidades até a proficiência 4 e as ults das armas, regiões 1 e 2, missões, loja, um castelo completo (2 Altos Demônios e o Arquidemônio, cada um com a sua apresentação), os companheiros que já estiverem no grupo, com o bônus e a luta ao lado do herói nos chefes, salvamento e os APKs do relógio e do celular em Releases, com o guia de instalação |
| v0.2 | Regiões 3 a 6, o segundo castelo e as habilidades até a proficiência 8 |
| v0.3 | Regiões 7 a 10, castelos 3 e 4, os 4 Altos Dragões com as provas e as especializações, e a proficiência 10 |
| v0.4 | Castelo do Rei Demônio, a reviravolta, o Reino dos Mortos, o antigo herói, o Altar dos Céus e o final |
| v1.0 | Balanceamento, efeitos sonoros, acabamento e o pacote da Play Store |

## Decisões em aberto

1. **Confirmar o que eu entendi:**
   - cada castelo abriga o Arquidemônio e os seus 2 Altos Demônios, com 3 chefes por castelo;
   - o Rei Demônio é o antigo herói, corrompido pela Deusa;
   - no Reino dos Mortos e na luta final, o antigo herói luta junto e age sozinho;
   - a classe escolhida no treino é só a primeira, e depois o herói pode usar qualquer arma.
2. **Os golpes e os bônus de cada demônio:** a proposta está em [docs/CHEFES.md](docs/CHEFES.md). São 13 lutas (o Leonel luta no lugar do Rhazor), com 80 golpes e 27 bônus ligados ao pecado e à história de cada um: 2 fases nos Altos Demônios e 3 nos Arquidemônios e no Rei, um ponto fraco por chefe e o momento de um companheiro em quase todas as lutas. Cada chefe tem o seu padrão de ataque e pelo menos 2 marcas que nenhum outro tem, e os chefes do mesmo castelo não repetem marca. Os testes conferem que a luta é justa: quanto mais forte o golpe, mais tempo a marca fica no chão, as marcas que se mexem dão tempo de ler o caminho, e nenhum golpe tira mais de um terço da vida de uma vez. Falta você revisar e dizer o que mudar.
3. **Os dragões:** a proposta está em [docs/DRAGOES.md](docs/DRAGOES.md). Tem o desenho dos 4 ([dragoes.png](docs/prova-visual/dragoes.png)); as 4 provas, cada uma com o covil, a regra, as fases, os bônus, 6 golpes e o ponto fraco; e a bênção, com o Coração de cada dragão, as 40 classes com o dragão e as 80 habilidades novas. Os nomes das classes são proposta minha, como Espadachim do Fogo e Arqueiro das Marés, com Mago e Bruxo no lugar de Mago Elemental e Mago das Sombras (Mago do Gelo, Bruxo da Tempestade). Falta você revisar e dizer o que mudar.
4. **Som:** só vibração, ou também efeitos sonoros e música, que dariam para desligar?
5. **Ritmo da batalha:** depois de jogar a primeira versão, ajustamos o tempo dos avisos no chão, a velocidade dos monstros e quanto de energia cada coisa dá para a ult. Com o piloto automático dos testes, as lutas de agora duram:
   - o treino, uns 5 s;
   - o javali, uns 3 s;
   - o ataque à vila, de 10 a 16 s;
   - a missão Javalis na estrada, de 3 a 5 s.

   Uma pessoa leva mais tempo que o piloto, mas ainda fica longe da meta do [Resumo](#resumo), de 30 s a 2 min. *Sugestão:* depois de você jogar, dar mais vida aos monstros ou pôr mais monstros em cada luta.

**Já decidido:**

- **O estilo novo:** aprovado, nas 4 fases de [Visual](#visual), com a luta caprichada também. A apresentação dos chefes, da fase 2, já está no jogo.
- **Os demônios ficam como estão:** o Diabolus mantém a coroa em raios e a máscara de ouro, e o Seraphel manteve o desenho, agora com mais detalhes.
- **A luta da Ala do Carniceiro:** no fim do Ato I, o herói enfrenta Sir Leonel (era Rolando), já virando o novo Carniceiro, com desenho e apresentação próprios. A cena foi dividida em duas: *A Ala do Carniceiro*, antes da luta, e *Tarde demais*, depois, em que o jogador escolhe o que responder a Leonel antes de ele morrer. A apresentação do Rhazor continua pronta, mas nenhuma luta a usa.
- **O dragão:** é obrigatório antes do Castelo do Eclipse. A prova é um duelo em que o dragão não usa toda a força, e ninguém morre.
- **Piaro** morre no Ato III, numa morte preparada desde o prólogo: é o único que a luz da Deusa não prende, e quebra a coroa com a lança.
- **Os companheiros** dão um bônus passivo ao herói e lutam ao lado dele nas lutas importantes.
- **Os nomes ficam como estão:** o Rei Demônio é Diabolus, e o herói que ele foi, Julius. Os outros quatro que você marcou viraram Dona Berta, Moll Mão-Leve, Sir Leonel e Frei Lourenço. O resto do elenco continua com nomes de mangá, e ficam também os nomes dos demônios, dos dragões, das regiões, das cidades e do castelo.
- **História:** a história completa está em [docs/HISTORIA.md](docs/HISTORIA.md), e as cenas já estão no jogo, com o texto de cada fala ([docs/DIALOGOS.md](docs/DIALOGOS.md)). O elenco ganhou nomes de mangá, cada um com um significado, e os cinco repensados ganharam nomes de inspiração medieval.
- **Luta:** no próprio terreno do mapa da região, com a câmera afastada, como você escolheu.
- **Lojas:** ficam as 10 cidades com vendedor, e Forja Funda e Vila Geada repetem o tier da cidade anterior.
- **Combate:** o herói leva 3 habilidades de arma (uma simples, uma forte e a ult), além da ativa do peito. Cada classe tem 3 simples e 3 fortes, e a ult é de cada arma: 71 ults, contando a do forcado. A ult enche com uma barra de energia, e as outras têm recarga.
