# RPG para celular e Galaxy Watch 8: plano do jogo

> Rascunho 3, de 12/12/2026, feito a partir das suas respostas. Os itens marcados como *sugestão* são ideias minhas e podem mudar. Novidades desta versão: o mestre Piaro e a deusa Paimon, a heroína, as minhas sugestões para os outros nomes (veja [Nomes](#nomes)) e o equipamento novo: 21 conjuntos e 70 armas equivalentes, que se diferenciam pelas habilidades, em 8 tiers, com um vendedor em cada cidade.

## Resumo

| | |
| --- | --- |
| Gênero | RPG de ação com história, em fantasia clássica. As batalhas são em tempo real, numa arena, contra vários monstros ao mesmo tempo, como no Albion |
| Aparelhos | Galaxy Watch 8 (Wear OS 6), nas telas de 438 e 480 px, e celulares Android. O progresso é o mesmo jogo nos dois, com telas próprias para cada um |
| Visual | Pixel art no estilo da era GBA (referência: Pokémon Emerald e Unbound), com arte própria |
| Controle | Toque no chão para andar e desviar, e em botões grandes para as habilidades. No relógio, a bezel troca o alvo. Os golpes fortes dos monstros avisam antes, com uma área vermelha no chão |
| Sessões | Lutas de 30 s a 2 min, com salvamento automático depois de cada passo |
| Internet | Não usa: funciona offline e não pede nenhuma permissão |
| Publicação | APKs do relógio e do celular no GitHub (Releases) agora, e Play Store depois |
| Classes | 10 classes, cada uma ligada a um tipo de arma. Trocar de arma é trocar de classe |
| Título | A definir. *Sugestão:* **Crônica dos Selos** (veja [Nomes](#nomes)) |

## A história

**Premissa.** Um camponês, ou uma camponesa, treina com **Piaro**, um velho mestre do Vale do Trigo que já foi um guerreiro lendário. Pouco depois, o herói sobrevive a um ataque de demônios à sua vila e recebe poderes da deusa **Paimon** para matar o Rei Demônio. Só que o Rei Demônio não pode morrer enquanto os 4 Arquidemônios estiverem vivos, e cada Arquidemônio não pode morrer enquanto os seus 2 Altos Demônios estiverem vivos.

**A reviravolta.** Quando o herói mata o Rei Demônio, descobre que a Deusa também é maligna. Ela quer transformá-lo no próximo Rei Demônio, porque um herói forte ameaça o poder dela. O Rei Demônio que ele acabou de matar era o herói anterior, que teve o mesmo destino. O camponês desce ao Reino dos Mortos para resgatar a alma desse antigo herói, e os dois sobem juntos ao Altar dos Céus para enfrentar a Deusa.

**Final.** O camponês vence, toma o lugar da Deusa e cria um mundo de paz, quebrando o ciclo.

**Piaro** lutou ao lado do herói anterior, o atual Rei Demônio, e sabe mais do que conta. **Paimon**, na demonologia, é um dos reis do inferno, então o nome já anuncia a reviravolta para quem conhece. O nome é de domínio público, mas muita gente o conhece pela mascote de Genshin Impact.

### Atos

| Ato | Onde | O que acontece |
| --- | --- | --- |
| Prólogo | Vale do Trigo | Piaro treina o camponês (é o tutorial de batalha) e, no fim do treino, o jogador escolhe a primeira classe. Depois, demônios atacam a vila e Paimon dá os poderes ao camponês |
| I. A jornada | Regiões 1 a 5 | Missões contra demônios inferiores e médios. O herói descobre a cadeia de selos. *Sugestão:* ele encontra o Rei Demônio, que se mostra imortal e o poupa, uma pista do que vem depois |
| II. Os quatro selos | Regiões 6 a 10 e as 4 regiões dos Arquidemônios | Os 4 castelos, em qualquer ordem, e a escolha de um dos 4 Altos Dragões |
| III. A queda do Rei | Castelo do Rei Demônio | Luta contra o Rei, que agora pode morrer, e a revelação da Deusa |
| IV. O Reino dos Mortos | Reino dos Mortos | Resgate do antigo herói, que passa a lutar ao lado do jogador |
| Final | Altar dos Céus | Batalha em várias fases contra a Deusa, seguida do final e dos créditos |

## O mundo: 17 áreas

### 10 regiões comuns

Nomes e níveis são *sugestões*, menos a Vila Aurora. Cada região tem uma cidade, com a loja de equipamento (veja [Lojas](#lojas)).

| # | Região | Nível | Cidade | Destaque |
| --- | --- | --- | --- | --- |
| 1 | Vale do Trigo | 1–4 | Vila Aurora | Vila natal, com o prólogo e o tutorial |
| 2 | Bosque dos Sussurros | 3–7 | Aldeia do Musgo | Floresta antiga |
| 3 | Estrada Real | 6–10 | Valcoroa | Capital do reino, com a guilda e o maior quadro de missões |
| 4 | Lagos de Névoa | 9–13 | Brumal | Vilarejos de pescadores |
| 5 | Montes de Ferro | 12–16 | Forja Funda | Minas dos anões e covil de Voltheron, o Dragão da Tempestade |
| 6 | Costa das Gaivotas | 15–19 | Porto Gaivota | Porto e grutas marinhas, com o covil de Nerissa, a Dragoa das Marés |
| 7 | Deserto de Âmbar | 18–23 | Oásis Dourado | Dunas e oásis |
| 8 | Tundra de Cristal | 22–27 | Vila Geada | Neve eterna e covil de Hjalmira, a Dragoa do Gelo |
| 9 | Ruínas de Aeloria | 26–31 | Refúgio de Aeloria | Antiga capital élfica |
| 10 | Terras de Cinza | 30–35 | Forte da Cinza | Vulcão e covil de Ignavar, o Dragão do Fogo |

### 4 regiões dos Arquidemônios

*Sugestão de tema:* cada Arquidemônio representa um pecado e corrompe a sua terra. Os castelos podem ser enfrentados em qualquer ordem, e cada um tem um nível recomendado.

| Arquidemônio (*sugestão de nome*) | Região | Castelo | Nível |
| --- | --- | --- | --- |
| Karzog, da Ira | Campos Escarlates, uma planície em guerra eterna | Fortaleza Escarlate | ~14 |
| Vorag, da Gula | Brejo Faminto, um pântano que devora tudo | Castelo Afundado | ~20 |
| Mamrak, da Ganância | Desfiladeiro Dourado, com seu ouro amaldiçoado | Cidadela de Ouro | ~26 |
| Lucendra, da Soberba | Picos de Obsidiana, acima das nuvens | Torre de Obsidiana | ~32 |

### 3 áreas especiais

| Área | Nível | Observação |
| --- | --- | --- |
| Castelo do Rei Demônio | ~38–40 | Fica numa região própria, separada dos outros castelos |
| Reino dos Mortos | ~40–45 | Onde está a alma do antigo herói |
| Altar dos Céus | ~45–50 | Batalha final contra a Deusa |

## A cadeia de selos

Com os nomes que eu sugiro (veja [Nomes](#nomes)):

```
Morvhan, o Rei Demônio ........ imortal enquanto houver um Arquidemônio vivo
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

- Os dragões não tomam partido na guerra. Cada um vive num covil em uma das regiões comuns.
- Para ganhar o poder de um dragão, o herói enfrenta a prova dele, que pode ser uma luta ou um desafio.
- O herói só pode ter o poder de **um** dragão. Depois que ele aceita um, os outros três o recusam para sempre. A escolha muda as habilidades e dá motivo para jogar de novo.
- **O poder do dragão é uma especialização.** Ele transforma a classe numa versão avançada, ligada ao dragão, com habilidades e visual novos. Como o herói troca de classe quando troca de arma, a especialização vale para as 10 classes. Com o Dragão do Fogo, por exemplo, o Espadachim vira um Espadachim de fogo e o Arqueiro, um Arqueiro de fogo.
- Em cada classe, a especialização dá o elemento do dragão nos ataques, 1 bônus de classe a mais e 2 habilidades novas, liberadas na proficiência 10. O equipamento do herói ganha detalhes do dragão, como escamas e uma aura.
- *Sugestão de elementos e nomes:* Ignavar, o Dragão do Fogo (Terras de Cinza); Hjalmira, a Dragoa do Gelo (Tundra de Cristal); Voltheron, o Dragão da Tempestade (Montes de Ferro); e Nerissa, a Dragoa das Marés (Costa das Gaivotas). Os nomes das versões avançadas das classes ficam para quando chegarmos aos dragões.
- **As armas ganham o dragão.** Depois da bênção, as armas do herói ganham traços do dragão que a deu, como escamas, a cor e a aura do elemento. Vale para as 70 armas, e o desenho de cada uma muda um pouco.
- *Sugestão para a história:* o poder do dragão é o que impede a Deusa de transformar o herói no novo Rei Demônio, e por isso a escolha pesa no final. Para funcionar, o dragão teria de ser obrigatório antes do Castelo do Rei Demônio.
- *Sugestão para a batalha:* a Deusa é imune à Luz, o elemento dos poderes que ela mesma deu ao herói. Na luta final, quem faz a diferença são o poder do dragão e o antigo herói.

## Nomes

A deusa é **Paimon** e o mestre é **Piaro**. Os outros nomes são *sugestões* minhas, para você aprovar ou trocar:

| Quem | Sugestão |
| --- | --- |
| Título do jogo | **Crônica dos Selos**. Outras opções: O Ciclo de Paimon, Os Cinco Castelos e Herdeiros da Deusa |
| Rei Demônio | **Morvhan**. O nome de herói dele era **Elian**, e é assim que ele volta a se chamar no Reino dos Mortos |
| Arquidemônios | **Karzog**, da Ira; **Vorag**, da Gula; **Mamrak**, da Ganância; e **Lucendra**, da Soberba |
| Altos Demônios de Karzog | Rhazor, o Carniceiro, e Skarna, a Lâmina Rubra |
| Altos Demônios de Vorag | Bulgor, o Inchado, e Vessa, a Sanguessuga |
| Altos Demônios de Mamrak | Kobrix, o Cobrador, e Midra, a Moedeira |
| Altos Demônios de Lucendra | Seraphel, o Espelho, e Varion, o Cavaleiro sem Rosto |
| Altos Dragões | **Ignavar** (fogo), **Hjalmira** (gelo), **Voltheron** (tempestade) e **Nerissa** (marés) |
| Regiões e cidades | As da tabela de [regiões](#10-regiões-comuns) |
| Vendedores | Os da tabela de [lojas](#lojas) |

## Classes e armas

### Como funciona

- **A arma equipada define a classe.** Com adagas, o herói é Assassino; com um arco, é Arqueiro. Fora da batalha, dá para trocar de arma, e de classe, a qualquer momento.
- **Cada classe tem 5 bônus**, que valem enquanto a arma dela estiver equipada.
- **Cada tipo de arma tem a sua proficiência**, de 1 a 10. Ela sobe quando o herói luta com aquela arma, e os níveis de proficiência liberam as habilidades da classe. A proficiência de uma arma não se perde quando o herói troca de arma.
- As habilidades chegam nas proficiências 1, 2, 4, 6, 8 e 10. A de nível 10 é o golpe mais forte da classe.
- Na batalha, o herói leva 3 habilidades da classe, escolhidas entre as que a proficiência já liberou, como na montagem de builds do Albion.
- Armas de tier mais alto pedem mais proficiência: o número do tier. Uma espada T4, por exemplo, pede proficiência 4 com espadas.
- *Sugestão:* a proficiência sobe mais rápido contra inimigos do nível do herói ou acima, para não compensar ficar batendo em inimigos fracos.

### O mestre e a primeira classe

No Vale do Trigo mora Piaro, um velho mestre que já foi um guerreiro lendário. O treino com ele é o tutorial: o camponês experimenta as armas e, no fim, escolhe a primeira classe, que já começa com proficiência 2. Tudo isso acontece **antes** do ataque à vila e da bênção da Deusa. As outras armas aparecem depois, em lojas, baús e recompensas de missão.

Antes do treino, o herói só tem o forcado da fazenda, que conta como uma lança.

### As 10 classes

Os números das habilidades são a proficiência que as libera. As porcentagens comparam com um ataque normal, e o tempo entre parênteses é a recarga. É um primeiro rascunho: os valores vão ser ajustados nos testes. Toda classe tem uma habilidade de movimento, marcada com ➜, para fugir dos ataques ou chegar perto.

**1. Espadachim (espada).** Equilibrado, rápido e mestre do contra-ataque.
- **Bônus:** +10% de ataque, +10% de velocidade (de movimento e de ataque) e +10% de chance de crítico. Tem 20% de chance de contra-atacar quando é atingido de perto, e os críticos causam sangramento.
- **Habilidades:**
  - 1, Corte Duplo: 2 golpes rápidos de 70% (4 s).
  - 2, Guarda Alta: por 2 s, bloqueia os golpes de frente e revida cada um (12 s).
  - 4, ➜ Investida: avança até o alvo sem levar dano no caminho e causa 120% com sangramento (8 s).
  - 6, Corte Giratório: 100% em todos os inimigos em volta (10 s).
  - 8, Golpe Preciso: 220%, sempre crítico (12 s).
  - 10, Dança das Lâminas: salta entre até 6 inimigos, com 80% em cada, e não pode ser atingido enquanto isso (40 s).

**2. Lanceiro (lança).** Alcance longo e golpes que furam defesas.
- **Bônus:** alcança mais longe que as outras armas de perto, e os golpes ignoram 25% da defesa do alvo. Tem também +10% de ataque, +10% de defesa e +25% de dano contra chefes.
- **Habilidades:**
  - 1, Estocada: 140% em linha reta, ignorando toda a defesa (4 s).
  - 2, Muralha de Lanças: por 3 s, revida com 80% cada golpe de perto e não pode ser empurrado (14 s).
  - 4, Perfurar Fileira: 120% em todos os inimigos numa linha longa (8 s).
  - 6, ➜ Salto: pula até um ponto da arena sem poder ser atingido no ar e cai com 200% em volta (12 s).
  - 8, Quebra-Guarda: 120% e reduz a defesa do alvo em 40% por 6 s (12 s).
  - 10, Lança Celeste: uma lança de luz que atravessa a arena, com 400% no primeiro inimigo e 200% nos outros (40 s).

**3. Guerreiro (machado).** Dano bruto, e fica mais perigoso quando está ferido.
- **Bônus:** +20% de ataque e +15% de vida. Com a Fúria, quanto menos vida, mais dano, até +40%. Cada golpe tem 15% de chance de atordoar, e o Guerreiro recupera 5% da vida ao derrotar um inimigo.
- **Habilidades:**
  - 1, Golpe Brutal: 160% (5 s).
  - 2, Grito de Guerra: +30% de ataque por 8 s (20 s).
  - 4, Rodopio: gira por 2 s causando 60% por giro em volta, e dá para andar enquanto gira (10 s).
  - 6, ➜ Racha-Crânio: salta até o alvo, causa 180% e atordoa por 1,5 s (12 s).
  - 8, Sede de Sangue: 150%, e recupera em vida a metade do dano causado (14 s).
  - 10, Fúria Imortal: por 6 s, ataca 2 vezes mais rápido e não cai abaixo de 1 de vida (45 s).

**4. Guardião (martelo e escudo).** O tanque: aguenta tudo e devolve.
- **Bônus:** +30% de vida, +25% de defesa, +15% de resistência mágica e 20% de chance de bloquear todo o dano de um golpe. Parado, ergue o escudo e recebe 15% menos dano.
- **Habilidades:**
  - 1, Golpe de Escudo: 100% e atordoa por 1 s (6 s).
  - 2, Fortaleza: recebe 50% menos dano por 4 s (14 s).
  - 4, ➜ Carga de Escudo: corre até o alvo, empurra e atordoa por 1 s (10 s).
  - 6, Muralha de Fé: um escudo que absorve dano igual a 30% da vida máxima, por 6 s (18 s).
  - 8, Terremoto: 110% em toda a volta e atordoa por 1 s (14 s).
  - 10, Bastião: por 4 s, não recebe dano e, no fim, devolve metade do dano bloqueado aos inimigos em volta (45 s).

**5. Arqueiro (arco).** Críticos fortes e dano a distância.
- **Bônus:** +20% de chance de crítico, e os críticos causam o dobro do dano, em vez de 1,5 vez. Tem também +10% de velocidade, +10% de esquiva e +20% de dano contra inimigos voadores.
- **Habilidades:**
  - 1, Tiro Certeiro: 150%, nunca erra (4 s).
  - 2, Chuva de Flechas: uma área que causa 70% por segundo durante 3 s (10 s).
  - 4, ➜ Salto para Trás: pula para longe do alvo e atira uma flecha de 100% (8 s).
  - 6, Flecha Envenenada: 110% e veneno forte por 6 s (8 s).
  - 8, Tiro Triplo: 3 flechas de 90% em leque (10 s).
  - 10, Flecha Estelar: carrega por 1 s e atira uma flecha que atravessa a arena, com 350% em todos na linha (40 s).

**6. Caçador (besta).** Marca a presa, arma armadilhas e acha mais tesouros.
- **Bônus:** o ataque normal marca o alvo, e alvos marcados recebem +20% de dano. Tem +15% de ataque, as armadilhas duram 50% a mais, e os inimigos deixam +15% de ouro e itens.
- **Habilidades:**
  - 1, Marca do Caçador: o alvo recebe 25% a mais de dano por 8 s (6 s).
  - 2, Armadilha de Ferro: deixa uma armadilha no chão, e o primeiro inimigo que pisar nela fica preso por 2 s e sofre 80% (10 s).
  - 4, Virote Explosivo: 120% no alvo e 60% em volta (8 s).
  - 6, ➜ Rolamento com Rede: rola para trás e joga uma rede que prende o alvo por 2 s (12 s).
  - 8, Tiro na Fraqueza: 220%, ou 330% num alvo marcado (12 s).
  - 10, Caçada Final: 5 virotes de 90% no alvo marcado, em 2 s (40 s).

**7. Assassino (adagas).** Rápido, venenoso e letal no primeiro golpe.
- **Bônus:** +20% de velocidade, e o primeiro ataque da luta, ou o primeiro depois de sair das sombras, causa o dobro do dano (+100%). Tem também +15% de chance de crítico, +15% de esquiva e 25% de chance de envenenar a cada golpe.
- **Habilidades:**
  - 1, Golpe Furtivo: 150%, ou 250% num alvo que ainda não atacou (5 s).
  - 2, ➜ Passo Sombrio: some e reaparece atrás do alvo (6 s).
  - 4, Lâmina Venenosa: 100% e veneno forte por 8 s (8 s).
  - 6, Sombra: fica invisível por 3 s, os monstros perdem o alvo, e o próximo golpe é crítico (16 s).
  - 8, Executar: 120%, e derruba na hora um inimigo comum com menos de 20% da vida. Em chefes, causa 300% (14 s).
  - 10, Mil Cortes: some e acerta 8 golpes de 40% em inimigos aleatórios, sem poder ser atingido (40 s).

**8. Mago Elemental (cajado).** Fogo, gelo e raio, com dano em área.
- **Bônus:** +25% de poder mágico e +20% de magia (MP). Recupera magia 2 vezes mais rápido, as magias em área causam +15% de dano, e as magias têm 20% de chance de aplicar o efeito do elemento: queimadura, lentidão ou atordoamento.
- **Habilidades:**
  - 1, Bola de Fogo: 150% de fogo e queimadura (4 s).
  - 2, Lança de Gelo: 130% de gelo em linha e lentidão (6 s).
  - 4, ➜ Teleporte: some e aparece num ponto próximo (10 s).
  - 6, Corrente Elétrica: 110% de raio, que salta por até 5 inimigos (10 s).
  - 8, Nevasca: 60% de gelo por segundo numa área grande, durante 4 s, com chance de congelar (16 s).
  - 10, Meteoro: depois de 1,5 s, 300% de fogo numa área enorme (40 s).

**9. Clérigo (cetro).** Cura, protege e pune os demônios com a Luz.
- **Bônus:** as curas são 30% mais fortes, a Luz causa +20% de dano em demônios, e o Clérigo tem +15% de resistência mágica e +15% de magia (MP). Também recupera 1% da vida por segundo.
- **Habilidades:**
  - 1, Luz Sagrada: 140% de Luz (4 s).
  - 2, Cura: recupera 35% da vida (10 s).
  - 4, ➜ Passo de Luz: um salto curto que deixa o herói protegido de dano por 1 s (10 s).
  - 6, Purificar: tira os efeitos negativos e recupera 20% da vida (14 s).
  - 8, Julgamento: 220% de Luz em área, e atordoa demônios por 1,5 s (14 s).
  - 10, Milagre: recupera toda a vida e, se o herói cair nos 30 s seguintes, ele volta com metade da vida (60 s).

**10. Mago das Sombras (grimório).** Maldições, dreno de vida e dano ao longo do tempo.
- **Bônus:** +20% de poder mágico, e 10% do dano mágico causado volta como vida. As maldições duram 50% a mais, alvos com efeitos negativos recebem +20% de dano, e o Mago das Sombras recupera 10% da magia ao derrotar um inimigo.
- **Habilidades:**
  - 1, Toque Sombrio: 120% de Trevas, que drena vida (4 s).
  - 2, Maldição da Fraqueza: o alvo causa 30% menos dano por 8 s (10 s).
  - 4, ➜ Forma de Névoa: vira névoa por 1,5 s, anda mais rápido e não pode ser atingido (12 s).
  - 6, Praga: uma nuvem que causa dano de Trevas numa área por 6 s (14 s).
  - 8, Medo: os inimigos em volta fogem por 2 s (18 s).
  - 10, Abismo: abre um buraco escuro que puxa os inimigos e causa 280% de Trevas, drenando 30% do dano (45 s).

## Equipamento

Os números completos, com os atributos de cada tier, os preços, todas as habilidades e as lojas, estão em [docs/EQUIPAMENTO.md](docs/EQUIPAMENTO.md). Esse arquivo é gerado a partir dos dados do jogo e nunca fica diferente dele.

- **5 espaços:** arma, cabeça, peito, pés e capa. Todos aparecem no desenho do herói: na batalha, no mapa e na loja. *Sugestão:* um 6º espaço, de acessório (anel ou amuleto), sem desenho, fica para depois.
- **A arma define a classe.** Algumas armas vêm em par ou em conjunto, como as adagas e o martelo com escudo. São **70 armas**, 7 por classe. O forcado do começo não tem tier.
- **21 conjuntos de armadura**, 7 em cada uma das 3 linhas, que qualquer classe pode usar. Cada conjunto tem cabeça, peito, pés e capa, vendidos em separado:
  - **Placas**, com muita vida e defesa, mas que tiram um pouco de velocidade: Vanguarda, Cavaleiro, Guarda Lunar, Paladino Solar, Dragonário, Cavaleiro do Bosque e Guardião de Obsidiana.
  - **Couro**, com vida e defesa médias, crítico, esquiva e velocidade: Batedor, Rastreador, Lobo Sombrio, Serpe Alada, Caçador de Dragões, Corsário e Nômade das Dunas.
  - **Tecido**, com magia, poder mágico e resistência mágica: Alquimista, Viajante Arcano, Sábio, Oráculo Celeste, Arquimago Estelar, Vigia do Crepúsculo e Monge Peregrino.
- **As peças são equivalentes.** No mesmo tier, as peças de uma linha num mesmo espaço têm os mesmos atributos, e as armas de uma classe também. O que muda de uma para outra é a habilidade:
  - o **peito** dá uma habilidade **ativa**, que vira um botão a mais na arena, com recarga;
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

Cada cidade tem um vendedor de equipamento, que vende as 70 armas e as 84 peças de armadura, todas no tier da cidade. O tier segue a faixa de nível da região; como são 10 cidades e 8 tiers, Forja Funda e Vila Geada repetem o tier da cidade anterior (veja [Decisões em aberto](#decisões-em-aberto)). Os vendedores são *sugestões*:

| Cidade | Vendedor | Tier |
| --- | --- | --- |
| Vila Aurora | Tobias, ferreiro | T1 |
| Aldeia do Musgo | Ilsa, curtidora | T2 |
| Valcoroa | Mestre Aldo, armeiro do rei | T3 |
| Brumal | Marta, tecelã | T4 |
| Forja Funda | Brom, ferreiro anão | T4 |
| Porto Gaivota | Capitã Vera, mercadora do porto | T5 |
| Oásis Dourado | Zahir, mercador de caravana | T6 |
| Vila Geada | Olga, peleira | T6 |
| Refúgio de Aeloria | Elarin, armeiro élfico | T7 |
| Forte da Cinza | Ferrus, o último ferreiro | T8 |

**Na tela da loja**, o vendedor fica atrás do balcão e o herói, na frente, já vestido com a peça escolhida. As abas são Armas, Placas, Couro e Tecido. Os atributos aparecem em verde quando são melhores que os da peça que o herói usa no mesmo espaço e em vermelho quando são piores. No relógio, a bezel troca a peça e um toque mostra a habilidade inteira. No celular, cabe a lista das peças do conjunto (ou das 7 armas da classe), a habilidade e o botão de comprar.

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

- Você **toca** em botões grandes e no chão do mapa ou da arena.
- A **bezel** rola as listas e, na batalha, troca o alvo. No Watch 8 Classic ela é giratória; no Watch 8 comum, funciona a bezel por toque.
- No relógio, **deslizar para a direita** volta para a tela anterior, como em todo o Wear OS; na batalha, o gesto abre a pausa. No celular, o gesto ou o botão de voltar faz o mesmo.
- O relógio e o celular **vibram** quando o herói leva um golpe forte, quando sobe de nível e quando aparece um chefe.
- No mapa, você toca no destino e o herói anda sozinho até lá.
- **No celular**, a cena fica em cima e os controles embaixo, ao alcance do polegar, como num console portátil de duas telas.

### Telas

1. **Título:** Continuar, Novo jogo e Opções.
2. **Criação do personagem:** nome, pele, cabelo e roupa inicial.
3. **Mapa do mundo:** as regiões ligadas por estradas. Toque numa região para entrar nela.
4. **Região:** um mapa em pixel art com 3 a 6 pontos, como vila, missões, castelo e covil. Toque num ponto e o herói vai até ele.
5. **Vila:** estalagem (para curar), loja de equipamento (veja [Lojas](#lojas)), quadro de missões e templo da Deusa.
6. **Batalha:** a arena, com o herói e os monstros se movendo em tempo real. No relógio, a vida e a magia acompanham a borda redonda da tela, e os botões de habilidade ficam embaixo.
7. **Diálogos:** caixa de texto com o retrato do personagem em pixel art. Toque para avançar.
8. **Menu:** status, equipamento (com o herói grande, mostrando cada peça), classes e proficiências, habilidades, itens, selos e opções.

### Batalha na arena

A batalha é em **tempo real**, como no Albion, com o visual da era GBA. Não é por turnos.

- **A arena:** quando a luta começa, abre uma arena com o terreno de onde o herói está. No Vale do Trigo é um campo com trigo e cercas; no Bosque dos Sussurros, uma clareira entre árvores; num castelo, um salão de pedra. No relógio, a arena é redonda e ocupa a tela inteira.
- **Mover:** toque no chão, e o herói anda até lá. No celular, também dá para usar um direcional na parte de baixo da tela.
- **Atacar:** toque num monstro para escolhê-lo como alvo. O herói chega perto, ou fica à distância com arco, besta e magias, e ataca sozinho.
- **Habilidades:** 3 botões com as habilidades da classe, cada uma com o seu tempo de recarga. Elas miram no alvo escolhido.
- **Armadura:** a peça de peito dá uma habilidade ativa, num botão a mais, com recarga própria.
- **Esquiva:** um 4º botão faz o herói rolar alguns passos sem levar dano. Não gasta magia e recarrega em 3 s.
- **Desviar:** antes de um golpe forte, o monstro marca no chão, em vermelho, a área que vai acertar: um círculo, um cone ou uma linha. Dá tempo de sair dali ou de usar a esquiva. Projéteis, como bolas de fogo, também podem ser desviados.
- **Poções:** um botão pequeno usa a poção escolhida, com tempo de recarga.
- No relógio, os avisos no chão duram um pouco mais, porque a tela é pequena. *Sugestão:* uma opção de dificuldade deixa os avisos ainda mais longos.
- Cada luta tem de 1 a 5 monstros comuns, ou um chefe com ajudantes. Os chefes têm várias fases e ataques maiores, como chuvas de fogo e ondas que cobrem metade da arena.
- **Fugir:** pelo menu de pausa, menos em lutas de chefe.
- *Sugestão de elementos:* Luz, Trevas, Fogo, Gelo e Raio. Demônios são fracos contra Luz.
- Efeitos fáceis de entender, cada um com o seu ícone: veneno, queimadura, sangramento, atordoado, lentidão, marca, maldição e escudo.
- No Reino dos Mortos e na luta final, o antigo herói luta junto, controlado pelo jogo.
- Duração: lutas comuns levam de 30 s a 1 min, e chefes de 2 a 4 min.

### Progressão

- O herói vai do nível 1 ao 50. XP e ouro vêm das missões.
- O nível aumenta a vida, a magia e os atributos. As habilidades vêm da proficiência com cada arma; veja [Classes e armas](#classes-e-armas).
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

- O jogo salva sozinho depois de cada luta, de cada passo de missão e de cada compra. Se a tela apagar ou você sair, ele volta exatamente onde parou.
- Nada roda em segundo plano, então o jogo fechado não gasta bateria.

## Visual

- A pixel art segue o espírito da era GBA: tiles de 16×16, sprites coloridos com contorno, retratos nos diálogos e caixas de texto com moldura.
- **A arte é própria.** O jogo não copia sprites, interface, fontes nem músicas de Pokémon. Assim ele é 100% seu e pode ir para a Play Store sem problema de direitos autorais.
- **Nitidez:** cada pixel do jogo vira um bloco de 3×3 pixels da tela, o que dá uma área de 160×160 no Watch 8 de 44 mm e de 146×146 no de 40 mm. Num celular de 1080 px de largura, o bloco é de 5×5 e a área tem 216 pixels de largura. A escala é inteira, então nada fica borrado.
- Na arena, o herói tem 26×26 pixels, com a arma; os monstros comuns, de 16×16 a 32×32 (o diabrete tem 27×30); e os chefes, de 48×48 a 64×64. Nas telas de criação e de equipamento, o herói aparece grande, com 44×48, para mostrar cada peça. A fonte pixelada também é própria e tem acentos e ç.
- **O herói muda com o equipamento:** ele é montado em camadas (corpo, cabelo, roupa ou armadura, capa, cabeça e arma), e a cor da pele e do cabelo vêm da criação do personagem. No mapa, o herói pequeno, de 20×22, também mostra as peças de cada conjunto e a arma nas costas.
- Cada região tem a sua paleta (floresta, neve, vulcão...). Alguns inimigos são variações de cor de outros, como nos jogos da época.
- **Como a arte é feita:** eu desenho os sprites pixel a pixel em scripts, na pasta `ferramentas/arte`. Os scripts sombreiam cada material e geram o código Kotlin com os desenhos; o jogo monta o herói em camadas e troca as cores da pele, do cabelo e do material na hora. *Opcional:* para chefes e retratos, dá para gerar ilustrações com a sua conta Higgsfield (gasta créditos seus) e convertê-las para pixel art.
- A tela do relógio é AMOLED, e preto economiza bateria. Os menus têm fundo escuro, e só as cenas de mapa e batalha são coloridas.

## Tecnologia

- Kotlin Multiplatform: um núcleo único com as regras, a arte e as telas, desenhadas por um desenhista próprio de pixel art com escala inteira. Por cima dele vêm 2 apps finos, o de Wear OS para o relógio e o de Android para o celular. *Sugestão:* uma versão web, para jogar no navegador.
- A batalha roda a 30 quadros por segundo. Fora dela, a tela só é redesenhada quando algo muda, para poupar bateria.
- O jogo não usa internet nem pede permissões. A meta é um APK com menos de 10 MB.
- As regras de batalha e de progressão têm testes automáticos, e os prints das telas nos dois tamanhos do Watch 8 e no celular são gerados aqui mesmo, sem emulador.
- O GitHub Actions compila os APKs a cada mudança. Quando sai uma versão (tag `v0.1.0`, por exemplo), ele publica os APKs do relógio e do celular, com o SHA-256 de cada um, em Releases.
- A assinatura é sempre a mesma: toda versão sai com a mesma chave, e a atualização instala por cima sem perder o progresso.

## Publicação e instalação

### Agora: GitHub Releases

Cada versão fica em <https://github.com/filipe00x/npm-install--g-omni-route/releases>, com os 2 APKs, `rpg-relogio.apk` e `rpg-celular.apk`, e o SHA-256 de cada um. O repositório já é público. Se quiser um link mais bonito, dá para renomear o repositório em *Settings* no GitHub, e o link antigo continua funcionando.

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
| 0. Prova de visual | Prints no tamanho real do relógio e do celular: mapa, arena de batalha, diálogo, criação do personagem, loja e o herói com os equipamentos. Servem para você aprovar o estilo antes de eu produzir o resto da arte |
| v0.1, a primeira versão jogável | Prólogo com o mestre e a escolha da classe, a batalha na arena, as 10 classes com os bônus e as habilidades até a proficiência 4, regiões 1 e 2, missões, loja, um castelo completo (2 Altos Demônios e o Arquidemônio), salvamento e os APKs do relógio e do celular em Releases, com o guia de instalação |
| v0.2 | Regiões 3 a 6, o segundo castelo e as habilidades até a proficiência 8 |
| v0.3 | Regiões 7 a 10, castelos 3 e 4, os 4 Altos Dragões com as especializações e a proficiência 10 |
| v0.4 | Castelo do Rei Demônio, a reviravolta, o Reino dos Mortos, o antigo herói, o Altar dos Céus e o final |
| v1.0 | Balanceamento, efeitos sonoros, acabamento e o pacote da Play Store |

## Decisões em aberto

1. **Confirmar o que eu entendi:**
   - cada castelo abriga o Arquidemônio e os seus 2 Altos Demônios, com 3 chefes por castelo;
   - o Rei Demônio é o antigo herói, corrompido pela Deusa;
   - no Reino dos Mortos e na luta final, o antigo herói luta junto e age sozinho;
   - a classe escolhida no treino é só a primeira, e depois o herói pode usar qualquer arma.
2. **Nomes:** aprovar ou trocar as minhas sugestões da seção [Nomes](#nomes), das regiões, das cidades e dos vendedores.
3. **O dragão** é obrigatório ou opcional antes do Castelo do Rei Demônio?
4. **Som:** só vibração, ou também efeitos sonoros e música, que dariam para desligar?
5. **Tiers das lojas:** são 10 cidades e 8 tiers. Hoje o tier segue a faixa de nível de cada região, e Forja Funda e Vila Geada repetem o tier da cidade anterior. A alternativa é só 8 cidades terem vendedor de equipamento, cada uma com um tier a mais que a anterior.
6. **Ritmo da batalha no relógio:** depois de jogar a primeira versão, ajustamos o tempo dos avisos no chão e a velocidade dos monstros.
