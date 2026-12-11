# RPG para Galaxy Watch 8: plano do jogo

> Rascunho 1, de 11/12/2026, feito a partir das suas respostas. Os itens marcados como *sugestão* são ideias minhas e podem mudar. As classes ficam para a próxima conversa.

## Resumo

| | |
| --- | --- |
| Gênero | RPG de turnos com história, em fantasia clássica |
| Relógio | Galaxy Watch 8 (Wear OS 6), nas telas de 438 e 480 px |
| Visual | Pixel art no estilo da era GBA (referência: Pokémon Emerald e Unbound), com arte própria |
| Controle | Toques em botões grandes, com a bezel para rolar listas. Não exige reflexo |
| Sessões | Lutas de 30 s a 2 min, com salvamento automático depois de cada passo |
| Internet | Não usa: funciona offline e não pede nenhuma permissão |
| Publicação | APK no GitHub (Releases) agora e Play Store depois |
| Título | A definir (veja [Decisões em aberto](#decisões-em-aberto)) |

## A história

**Premissa.** Um camponês sobrevive a um ataque de demônios à sua vila e recebe poderes da Deusa para matar o Rei Demônio. Só que o Rei Demônio não pode morrer enquanto os 4 Arquidemônios estiverem vivos, e cada Arquidemônio não pode morrer enquanto os seus 2 Altos Demônios estiverem vivos.

**A reviravolta.** Quando o herói mata o Rei Demônio, descobre que a Deusa também é maligna. Ela quer transformá-lo no próximo Rei Demônio, porque um herói forte ameaça o poder dela. O Rei Demônio que ele acabou de matar era o herói anterior, que teve o mesmo destino. O camponês desce ao Reino dos Mortos para resgatar a alma desse antigo herói, e os dois sobem juntos ao Altar dos Céus para enfrentar a Deusa.

**Final.** O camponês vence, toma o lugar da Deusa e cria um mundo de paz, quebrando o ciclo.

### Atos

| Ato | Onde | O que acontece |
| --- | --- | --- |
| Prólogo | Vila natal | Demônios atacam a vila, a Deusa dá os poderes ao camponês e começa o tutorial de batalha |
| I. A jornada | Regiões 1 a 5 | Missões contra demônios inferiores e médios. O herói descobre a cadeia de selos. *Sugestão:* ele encontra o Rei Demônio, que se mostra imortal e o poupa, uma pista do que vem depois |
| II. Os quatro selos | Regiões 6 a 10 e as 4 regiões dos Arquidemônios | Os 4 castelos, em qualquer ordem, e a escolha de um dos 4 Altos Dragões |
| III. A queda do Rei | Castelo do Rei Demônio | Luta contra o Rei, que agora pode morrer, e a revelação da Deusa |
| IV. O Reino dos Mortos | Reino dos Mortos | Resgate do antigo herói, que passa a lutar ao lado do jogador |
| Final | Altar dos Céus | Batalha em várias fases contra a Deusa, seguida do final e dos créditos |

## O mundo: 17 áreas

### 10 regiões comuns

Nomes e níveis são *sugestões*.

| # | Região | Nível | Destaque |
| --- | --- | --- | --- |
| 1 | Vale do Trigo | 1–4 | Vila natal, com o prólogo e o tutorial |
| 2 | Bosque dos Sussurros | 3–7 | Floresta antiga |
| 3 | Estrada Real | 6–10 | Capital do reino, com a guilda e o maior quadro de missões |
| 4 | Lagos de Névoa | 9–13 | Vilarejos de pescadores |
| 5 | Montes de Ferro | 12–16 | Minas dos anões e covil do Dragão da Tempestade |
| 6 | Costa das Gaivotas | 15–19 | Porto e grutas marinhas, com o covil do Dragão das Marés |
| 7 | Deserto de Âmbar | 18–23 | Dunas e oásis |
| 8 | Tundra de Cristal | 22–27 | Neve eterna e covil do Dragão do Gelo |
| 9 | Ruínas de Aeloria | 26–31 | Antiga capital élfica |
| 10 | Terras de Cinza | 30–35 | Vulcão e covil do Dragão do Fogo |

### 4 regiões dos Arquidemônios

*Sugestão de tema:* cada Arquidemônio representa um pecado e corrompe a sua terra. Os castelos podem ser enfrentados em qualquer ordem, e cada um tem um nível recomendado.

| Arquidemônio | Região | Castelo | Nível |
| --- | --- | --- | --- |
| Da Ira | Campos Escarlates, uma planície em guerra eterna | Fortaleza Escarlate | ~14 |
| Da Gula | Brejo Faminto, um pântano que devora tudo | Castelo Afundado | ~20 |
| Da Ganância | Desfiladeiro Dourado, com seu ouro amaldiçoado | Cidadela de Ouro | ~26 |
| Da Soberba | Picos de Obsidiana, acima das nuvens | Torre de Obsidiana | ~32 |

### 3 áreas especiais

| Área | Nível | Observação |
| --- | --- | --- |
| Castelo do Rei Demônio | ~38–40 | Fica numa região própria, separada dos outros castelos |
| Reino dos Mortos | ~40–45 | Onde está a alma do antigo herói |
| Altar dos Céus | ~45–50 | Batalha final contra a Deusa |

## A cadeia de selos

```
Rei Demônio ............ imortal enquanto houver um Arquidemônio vivo
├── Arquidemônio da Ira ...... imortal enquanto houver um Alto Demônio dele vivo
│   ├── Alto Demônio
│   └── Alto Demônio
├── Arquidemônio da Gula
│   ├── Alto Demônio
│   └── Alto Demônio
├── Arquidemônio da Ganância
│   ├── Alto Demônio
│   └── Alto Demônio
└── Arquidemônio da Soberba
    ├── Alto Demônio
    └── Alto Demônio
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
- *Sugestão de elementos:* Fogo, Gelo, Tempestade e Marés. Cada poder dá um bônus permanente e uma habilidade especial.
- *Sugestão para a história:* o poder do dragão é o que impede a Deusa de transformar o herói no novo Rei Demônio, e por isso a escolha pesa no final. Para funcionar, o dragão teria de ser obrigatório antes do Castelo do Rei Demônio.
- *Sugestão para a batalha:* a Deusa é imune à Luz, o elemento dos poderes que ela mesma deu ao herói. Na luta final, quem faz a diferença são o poder do dragão e o antigo herói.

## Como se joga no relógio

### Controles

- Você **toca** em botões grandes para tudo.
- A **bezel** rola as listas e troca a ação escolhida. No Watch 8 Classic ela é giratória; no Watch 8 comum, funciona a bezel por toque.
- **Deslizar para a direita** volta para a tela anterior, como em todo o Wear OS. Na batalha, o gesto pede confirmação, para ninguém fugir da luta sem querer.
- O relógio **vibra** em golpes críticos, quando o herói sobe de nível e quando aparece um chefe.
- Não há direcional virtual. No mapa, você toca no destino e o herói anda sozinho até lá.

### Telas

1. **Título:** Continuar, Novo jogo e Opções.
2. **Mapa do mundo:** as regiões ligadas por estradas. Toque numa região para entrar nela.
3. **Região:** um mapa em pixel art com 3 a 6 pontos, como vila, missões, castelo e covil. Toque num ponto e o herói vai até ele.
4. **Vila:** estalagem (para curar), loja, quadro de missões e templo da Deusa.
5. **Batalha:** o inimigo aparece grande no centro, as barras de vida acompanham a borda redonda da tela e as 4 ações ficam embaixo.
6. **Diálogos:** caixa de texto com o retrato do personagem em pixel art. Toque para avançar.
7. **Menu:** status, equipamento, habilidades, itens, selos e opções.

### Batalha (rascunho)

- Os turnos seguem a ordem de velocidade. Cada luta tem de 1 a 3 inimigos.
- As ações são **Atacar**, **Habilidade** (gasta MP), **Item** e **Defender**, que reduz o dano e recupera um pouco de MP. Também dá para **Fugir**, menos de chefes.
- *Sugestão de elementos:* Luz, Trevas, Fogo, Gelo e Raio. Demônios são fracos contra Luz.
- Poucos efeitos, fáceis de entender: veneno, queimadura, atordoado e escudo.
- No Reino dos Mortos e na luta final, o antigo herói luta junto e age sozinho, então os controles continuam os mesmos.
- Duração: lutas comuns levam de 30 s a 1 min, e chefes de 2 a 4 min.

### Progressão

- O herói vai do nível 1 ao 50. XP e ouro vêm das missões.
- Ele equipa arma, armadura e acessório.
- Habilidades de classe são desbloqueadas por nível. **As classes ficam para a próxima conversa.** Até lá, a v0.1 usa as habilidades da Bênção da Deusa: golpe sagrado, cura e escudo de luz.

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
- **Nitidez:** cada pixel do jogo vira um bloco de 3×3 pixels da tela, o que dá uma área de 160×160 no Watch 8 de 44 mm e de 146×146 no de 40 mm. A escala é inteira, então nada fica borrado.
- Inimigos comuns têm sprites de 32×32, e chefes de 48×48 a 64×64. A fonte pixelada também é própria e tem acentos e ç.
- Cada região tem a sua paleta (floresta, neve, vulcão...). Alguns inimigos são variações de cor de outros, como nos jogos da época.
- **Como a arte é feita:** eu desenho os sprites em código, pixel a pixel, e as imagens são geradas na compilação. *Opcional:* para chefes e retratos, dá para gerar ilustrações com a sua conta Higgsfield (gasta créditos seus) e convertê-las para pixel art.
- A tela do relógio é AMOLED, e preto economiza bateria. Os menus têm fundo escuro, e só as cenas de mapa e batalha são coloridas.

## Tecnologia

- App nativo de Wear OS em Kotlin, com Jetpack Compose for Wear OS e um desenhista próprio de pixel art (canvas com escala inteira).
- O jogo não usa internet nem pede permissões. A meta é um APK com menos de 10 MB.
- As regras de batalha e de progressão têm testes automáticos, e os prints das telas nos dois tamanhos do Watch 8 são gerados aqui mesmo, sem emulador.
- O GitHub Actions compila o APK a cada mudança. Quando sai uma versão (tag `v0.1.0`, por exemplo), ele publica o APK e o SHA-256 em Releases.
- A assinatura é sempre a mesma: toda versão sai com a mesma chave, e a atualização instala por cima sem perder o progresso.

## Publicação e instalação

### Agora: GitHub Releases

Cada versão fica em <https://github.com/filipe00x/npm-install--g-omni-route/releases>, com o APK e o SHA-256. O repositório já é público. Se quiser um link mais bonito, dá para renomear o repositório em *Settings* no GitHub, e o link antigo continua funcionando.

### Ferramentas

| Onde | Ferramenta | Para quê |
| --- | --- | --- |
| Relógio | Nenhuma | Basta ativar o modo desenvolvedor |
| Celular Android | **Wear Installer 2**, gratuito na Play Store e o mais simples. Alternativa: **Bugjaeger** | Enviar o APK do celular para o relógio pelo Wi-Fi |
| Computador (opcional) | **SDK Platform-Tools** do Google, com o `adb` | Fazer o mesmo pela linha de comando |

O Wear Installer 2 e o Bugjaeger são de outros desenvolvedores, não do Google. Eles só servem de ponte para o ADB e podem ser desinstalados depois.

### Passo a passo pelo celular

1. **Ative o modo desenvolvedor no relógio.** Vá em Configurações › Sobre o relógio › Informações do software e toque 7 vezes em **Versão do software**.
2. **Ligue a depuração.** Em Configurações › Opções do desenvolvedor, ative **Depuração ADB** e **Depuração por Wi-Fi**. O relógio e o celular precisam estar na mesma rede Wi-Fi.
3. **Baixe o APK no celular.** Na página de Releases, toque no arquivo `.apk` da versão mais recente. Se o celular avisar que o arquivo pode ser perigoso, mande baixar assim mesmo. **Não instale o APK no celular**, porque ele é para o relógio.
4. **Pareie o celular com o relógio.** Abra o Wear Installer 2. No relógio, em Depuração por Wi-Fi, toque em **Parear novo dispositivo** para ver o IP, a porta e o código de pareamento, e digite esses dados no app.
5. **Instale.** No app, escolha o APK baixado e mande instalar. O jogo aparece na lista de apps do relógio.
6. **Desligue a depuração** depois de instalar. Isso economiza bateria e faz o relógio parar de aceitar conexões.

### Pelo computador

```sh
adb pair IP:PORTA_DE_PAREAMENTO   # use o código de "Parear novo dispositivo"
adb connect IP:PORTA
adb install -r jogo.apk
```

### Atualizações

Para atualizar, baixe o APK novo e repita os passos 4 e 5. O progresso continua, porque toda versão sai com a mesma assinatura.

### A regra nova do Google no Brasil

Desde 30/09/2026, o Google exige que apps instalados em aparelhos Android certificados no Brasil sejam de desenvolvedores verificados. Instalar por ADB, que é o caminho acima, continua permitido. Quando o jogo for para a Play Store, a sua conta passa por essa verificação.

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
| 0. Prova de visual | 3 prints no tamanho real do relógio (mapa, batalha e diálogo), para você aprovar o estilo antes de eu produzir o resto da arte |
| v0.1, a primeira versão jogável | Prólogo, regiões 1 e 2, missões, loja, um castelo completo (2 Altos Demônios e o Arquidemônio), salvamento e o APK em Releases com o guia de instalação |
| v0.2 | Classes, regiões 3 a 6 e o segundo castelo |
| v0.3 | Regiões 7 a 10, castelos 3 e 4 e os 4 Altos Dragões |
| v0.4 | Castelo do Rei Demônio, a reviravolta, o Reino dos Mortos, o antigo herói, o Altar dos Céus e o final |
| v1.0 | Balanceamento, efeitos sonoros, acabamento e o pacote da Play Store |

## Decisões em aberto

1. **Confirmar o que eu entendi:**
   - cada castelo abriga o Arquidemônio e os seus 2 Altos Demônios, com 3 chefes por castelo;
   - o Rei Demônio é o antigo herói, corrompido pela Deusa;
   - no Reino dos Mortos e na luta final, o antigo herói luta junto e age sozinho.
2. **Classes:** quantas são, se o jogador escolhe no início ou mais tarde, e quais habilidades cada uma tem.
3. **Nomes:** do jogo, da Deusa, do Rei Demônio, dos Arquidemônios, dos dragões e das regiões. *Sugestões de título:* Herdeiro da Deusa, Os Cinco Castelos, A Lâmina do Camponês e Crônica dos Selos.
4. **O dragão** é obrigatório ou opcional antes do Castelo do Rei Demônio?
5. **Som:** só vibração, ou também efeitos sonoros e música, que dariam para desligar?
