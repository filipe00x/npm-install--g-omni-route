# Equipamento

> Gerado a partir dos dados do jogo por `ferramentas/.../GerarEquipamento.kt`. Não edite à mão:
> mude os dados em `core/.../itens` e rode `gradle :ferramentas:run`, que refaz este arquivo e os prints.

## Como funciona

- **21 conjuntos de armadura**, 7 por linha (placas, couro e tecido), com 4 peças cada: cabeça, peito, pés e capa. São 84 peças.
- **70 armas**, 7 por classe. O forcado, a arma do camponês no começo, não tem tier nem benefício.
- **8 tiers**, do T1 ao T8. O desenho da peça é o mesmo em todos: só muda a cor da gema, que brilha no T7 e no T8.
- **Peças equivalentes.** No mesmo tier, as peças de uma linha num mesmo espaço do corpo têm os mesmos atributos, e as armas de uma classe também. O que diferencia uma peça da outra é a habilidade.
- **Habilidades.** O peito dá uma habilidade **ativa**: um botão a mais na luta, com recarga. Cabeça, pés e capa dão **passivas**. Cada arma tem um **benefício** próprio e dá a **ult** do herói, que enche com a energia da luta (veja [HABILIDADES.md](HABILIDADES.md)). Os efeitos não mudam com o tier: só os atributos crescem.
- **Lojas.** Cada cidade tem um vendedor de equipamento com as 154 peças (70 armas e 84 de armadura), todas no tier da cidade.

## Atributos

| Sigla | Atributo | Em % |
| --- | --- | --- |
| VID | Vida |  |
| MAG | Magia |  |
| ATQ | Ataque |  |
| POD | Poder mágico |  |
| DEF | Defesa |  |
| RES | Resistência mágica |  |
| CRI | Crítico | sim |
| ESQ | Esquiva | sim |
| VEL | Velocidade | sim |

## Tiers

Os números do T1 são multiplicados pelo fator do tier. As porcentagens crescem mais devagar e dobram do T1 ao T8. A velocidade que as placas tiram não muda com o tier. Para usar uma arma, além do nível, é preciso ter a proficiência com o tipo dela.

| Tier | Gema | Fator | % (crítico, esquiva, velocidade) | Nível mínimo | Proficiência (armas) |
| --- | --- | --- | --- | --- | --- |
| T1 | Quartzo | ×1 | ×1 | 1 | 1 |
| T2 | Âmbar | ×1,3 | ×1,14 | 10 | 2 |
| T3 | Jade | ×1,6 | ×1,29 | 18 | 3 |
| T4 | Safira | ×2 | ×1,43 | 26 | 4 |
| T5 | Ametista | ×2,4 | ×1,57 | 42 | 5 |
| T6 | Rubi | ×2,9 | ×1,71 | 50 | 6 |
| T7 ✦ | Topázio | ×3,5 | ×1,86 | 66 | 7 |
| T8 ✦ | Diamante | ×4,2 | ×2 | 74 | 8 |

✦ brilha.

## Preços

Em ouro. O conjunto completo é a soma das 4 peças de armadura.

| Tier | Arma | Peito | Cabeça | Pés | Capa | Conjunto completo |
| --- | --- | --- | --- | --- | --- | --- |
| T1 | 60 | 50 | 30 | 25 | 25 | 130 |
| T2 | 150 | 120 | 75 | 60 | 60 | 315 |
| T3 | 320 | 255 | 160 | 130 | 130 | 675 |
| T4 | 600 | 480 | 300 | 240 | 240 | 1260 |
| T5 | 1000 | 800 | 500 | 400 | 400 | 2100 |
| T6 | 1600 | 1280 | 800 | 640 | 640 | 3360 |
| T7 | 2500 | 2000 | 1250 | 1000 | 1000 | 5250 |
| T8 | 4000 | 3200 | 2000 | 1600 | 1600 | 8400 |

## Atributos das armaduras

### Placas

Placas: muita vida e defesa, um pouco de resistência mágica; pesam e tiram velocidade.

| Tier | Cabeça | Peito | Pés | Capa | Conjunto completo |
| --- | --- | --- | --- | --- | --- |
| T1 | VID +25 · DEF +10 · RES +3 · VEL -1% | VID +40 · DEF +16 · RES +4 · VEL -2% | VID +20 · DEF +8 · RES +2 · VEL -2% | VID +15 · DEF +6 · RES +3 | VID +100 · DEF +40 · RES +12 · VEL -5% |
| T2 | VID +33 · DEF +13 · RES +4 · VEL -1% | VID +52 · DEF +21 · RES +5 · VEL -2% | VID +26 · DEF +10 · RES +3 · VEL -2% | VID +20 · DEF +8 · RES +4 | VID +131 · DEF +52 · RES +16 · VEL -5% |
| T3 | VID +40 · DEF +16 · RES +5 · VEL -1% | VID +64 · DEF +26 · RES +6 · VEL -2% | VID +32 · DEF +13 · RES +3 · VEL -2% | VID +24 · DEF +10 · RES +5 | VID +160 · DEF +65 · RES +19 · VEL -5% |
| T4 | VID +50 · DEF +20 · RES +6 · VEL -1% | VID +80 · DEF +32 · RES +8 · VEL -2% | VID +40 · DEF +16 · RES +4 · VEL -2% | VID +30 · DEF +12 · RES +6 | VID +200 · DEF +80 · RES +24 · VEL -5% |
| T5 | VID +60 · DEF +24 · RES +7 · VEL -1% | VID +96 · DEF +38 · RES +10 · VEL -2% | VID +48 · DEF +19 · RES +5 · VEL -2% | VID +36 · DEF +14 · RES +7 | VID +240 · DEF +95 · RES +29 · VEL -5% |
| T6 | VID +73 · DEF +29 · RES +9 · VEL -1% | VID +116 · DEF +46 · RES +12 · VEL -2% | VID +58 · DEF +23 · RES +6 · VEL -2% | VID +44 · DEF +17 · RES +9 | VID +291 · DEF +115 · RES +36 · VEL -5% |
| T7 | VID +88 · DEF +35 · RES +11 · VEL -1% | VID +140 · DEF +56 · RES +14 · VEL -2% | VID +70 · DEF +28 · RES +7 · VEL -2% | VID +53 · DEF +21 · RES +11 | VID +351 · DEF +140 · RES +43 · VEL -5% |
| T8 | VID +105 · DEF +42 · RES +13 · VEL -1% | VID +168 · DEF +67 · RES +17 · VEL -2% | VID +84 · DEF +34 · RES +8 · VEL -2% | VID +63 · DEF +25 · RES +13 | VID +420 · DEF +168 · RES +51 · VEL -5% |

### Couro

Couro: vida e defesa médias, com crítico, esquiva e um pouco de velocidade.

| Tier | Cabeça | Peito | Pés | Capa | Conjunto completo |
| --- | --- | --- | --- | --- | --- |
| T1 | VID +15 · DEF +6 · CRI +2% | VID +24 · DEF +9 · CRI +3% · ESQ +2% | VID +12 · DEF +5 · ESQ +2% · VEL +2% | VID +9 · DEF +4 · CRI +1% · ESQ +1% | VID +60 · DEF +24 · CRI +6% · ESQ +5% · VEL +2% |
| T2 | VID +20 · DEF +8 · CRI +2% | VID +31 · DEF +12 · CRI +3% · ESQ +2% | VID +16 · DEF +7 · ESQ +2% · VEL +2% | VID +12 · DEF +5 · CRI +1% · ESQ +1% | VID +79 · DEF +32 · CRI +6% · ESQ +5% · VEL +2% |
| T3 | VID +24 · DEF +10 · CRI +3% | VID +38 · DEF +14 · CRI +4% · ESQ +3% | VID +19 · DEF +8 · ESQ +3% · VEL +3% | VID +14 · DEF +6 · CRI +1% · ESQ +1% | VID +95 · DEF +38 · CRI +8% · ESQ +7% · VEL +3% |
| T4 | VID +30 · DEF +12 · CRI +3% | VID +48 · DEF +18 · CRI +4% · ESQ +3% | VID +24 · DEF +10 · ESQ +3% · VEL +3% | VID +18 · DEF +8 · CRI +1% · ESQ +1% | VID +120 · DEF +48 · CRI +8% · ESQ +7% · VEL +3% |
| T5 | VID +36 · DEF +14 · CRI +3% | VID +58 · DEF +22 · CRI +5% · ESQ +3% | VID +29 · DEF +12 · ESQ +3% · VEL +3% | VID +22 · DEF +10 · CRI +2% · ESQ +2% | VID +145 · DEF +58 · CRI +10% · ESQ +8% · VEL +3% |
| T6 | VID +44 · DEF +17 · CRI +3% | VID +70 · DEF +26 · CRI +5% · ESQ +3% | VID +35 · DEF +15 · ESQ +3% · VEL +3% | VID +26 · DEF +12 · CRI +2% · ESQ +2% | VID +175 · DEF +70 · CRI +10% · ESQ +8% · VEL +3% |
| T7 | VID +53 · DEF +21 · CRI +4% | VID +84 · DEF +32 · CRI +6% · ESQ +4% | VID +42 · DEF +18 · ESQ +4% · VEL +4% | VID +32 · DEF +14 · CRI +2% · ESQ +2% | VID +211 · DEF +85 · CRI +12% · ESQ +10% · VEL +4% |
| T8 | VID +63 · DEF +25 · CRI +4% | VID +101 · DEF +38 · CRI +6% · ESQ +4% | VID +50 · DEF +21 · ESQ +4% · VEL +4% | VID +38 · DEF +17 · CRI +2% · ESQ +2% | VID +252 · DEF +101 · CRI +12% · ESQ +10% · VEL +4% |

### Tecido

Tecido: magia, poder mágico e resistência mágica, com pouca defesa.

| Tier | Cabeça | Peito | Pés | Capa | Conjunto completo |
| --- | --- | --- | --- | --- | --- |
| T1 | MAG +15 · POD +7 · DEF +2 · RES +5 | MAG +24 · POD +10 · DEF +4 · RES +8 | MAG +12 · POD +5 · DEF +2 · RES +4 | MAG +9 · POD +4 · DEF +1 · RES +5 | MAG +60 · POD +26 · DEF +9 · RES +22 |
| T2 | MAG +20 · POD +9 · DEF +3 · RES +7 | MAG +31 · POD +13 · DEF +5 · RES +10 | MAG +16 · POD +7 · DEF +3 · RES +5 | MAG +12 · POD +5 · DEF +1 · RES +7 | MAG +79 · POD +34 · DEF +12 · RES +29 |
| T3 | MAG +24 · POD +11 · DEF +3 · RES +8 | MAG +38 · POD +16 · DEF +6 · RES +13 | MAG +19 · POD +8 · DEF +3 · RES +6 | MAG +14 · POD +6 · DEF +2 · RES +8 | MAG +95 · POD +41 · DEF +14 · RES +35 |
| T4 | MAG +30 · POD +14 · DEF +4 · RES +10 | MAG +48 · POD +20 · DEF +8 · RES +16 | MAG +24 · POD +10 · DEF +4 · RES +8 | MAG +18 · POD +8 · DEF +2 · RES +10 | MAG +120 · POD +52 · DEF +18 · RES +44 |
| T5 | MAG +36 · POD +17 · DEF +5 · RES +12 | MAG +58 · POD +24 · DEF +10 · RES +19 | MAG +29 · POD +12 · DEF +5 · RES +10 | MAG +22 · POD +10 · DEF +2 · RES +12 | MAG +145 · POD +63 · DEF +22 · RES +53 |
| T6 | MAG +44 · POD +20 · DEF +6 · RES +15 | MAG +70 · POD +29 · DEF +12 · RES +23 | MAG +35 · POD +15 · DEF +6 · RES +12 | MAG +26 · POD +12 · DEF +3 · RES +15 | MAG +175 · POD +76 · DEF +27 · RES +65 |
| T7 | MAG +53 · POD +25 · DEF +7 · RES +18 | MAG +84 · POD +35 · DEF +14 · RES +28 | MAG +42 · POD +18 · DEF +7 · RES +14 | MAG +32 · POD +14 · DEF +4 · RES +18 | MAG +211 · POD +92 · DEF +32 · RES +78 |
| T8 | MAG +63 · POD +29 · DEF +8 · RES +21 | MAG +101 · POD +42 · DEF +17 · RES +34 | MAG +50 · POD +21 · DEF +8 · RES +17 | MAG +38 · POD +17 · DEF +4 · RES +21 | MAG +252 · POD +109 · DEF +37 · RES +93 |

## Atributos das armas

Todas as 7 armas de uma classe têm os mesmos atributos. O forcado dá ATQ +8.

| Tier | Espadachim (espada) | Lanceiro (lança) | Guerreiro (machado) | Guardião (martelo e escudo) | Arqueiro (arco) |
| --- | --- | --- | --- | --- | --- |
| T1 | ATQ +20 · CRI +2% | ATQ +22 · DEF +4 | VID +10 · ATQ +25 | ATQ +16 · DEF +14 | ATQ +20 · CRI +3% |
| T2 | ATQ +26 · CRI +2% | ATQ +29 · DEF +5 | VID +13 · ATQ +33 | ATQ +21 · DEF +18 | ATQ +26 · CRI +3% |
| T3 | ATQ +32 · CRI +3% | ATQ +35 · DEF +6 | VID +16 · ATQ +40 | ATQ +26 · DEF +22 | ATQ +32 · CRI +4% |
| T4 | ATQ +40 · CRI +3% | ATQ +44 · DEF +8 | VID +20 · ATQ +50 | ATQ +32 · DEF +28 | ATQ +40 · CRI +4% |
| T5 | ATQ +48 · CRI +3% | ATQ +53 · DEF +10 | VID +24 · ATQ +60 | ATQ +38 · DEF +34 | ATQ +48 · CRI +5% |
| T6 | ATQ +58 · CRI +3% | ATQ +64 · DEF +12 | VID +29 · ATQ +73 | ATQ +46 · DEF +41 | ATQ +58 · CRI +5% |
| T7 | ATQ +70 · CRI +4% | ATQ +77 · DEF +14 | VID +35 · ATQ +88 | ATQ +56 · DEF +49 | ATQ +70 · CRI +6% |
| T8 | ATQ +84 · CRI +4% | ATQ +92 · DEF +17 | VID +42 · ATQ +105 | ATQ +67 · DEF +59 | ATQ +84 · CRI +6% |

| Tier | Caçador (besta) | Assassino (adagas) | Mago Elemental (cajado) | Clérigo (cetro) | Mago das Sombras (grimório) |
| --- | --- | --- | --- | --- | --- |
| T1 | ATQ +23 · CRI +2% | ATQ +18 · CRI +3% | MAG +10 · POD +24 | POD +19 · RES +8 | MAG +12 · POD +22 |
| T2 | ATQ +30 · CRI +2% | ATQ +23 · CRI +3% | MAG +13 · POD +31 | POD +25 · RES +10 | MAG +16 · POD +29 |
| T3 | ATQ +37 · CRI +3% | ATQ +29 · CRI +4% | MAG +16 · POD +38 | POD +30 · RES +13 | MAG +19 · POD +35 |
| T4 | ATQ +46 · CRI +3% | ATQ +36 · CRI +4% | MAG +20 · POD +48 | POD +38 · RES +16 | MAG +24 · POD +44 |
| T5 | ATQ +55 · CRI +3% | ATQ +43 · CRI +5% | MAG +24 · POD +58 | POD +46 · RES +19 | MAG +29 · POD +53 |
| T6 | ATQ +67 · CRI +3% | ATQ +52 · CRI +5% | MAG +29 · POD +70 | POD +55 · RES +23 | MAG +35 · POD +64 |
| T7 | ATQ +81 · CRI +4% | ATQ +63 · CRI +6% | MAG +35 · POD +84 | POD +67 · RES +28 | MAG +42 · POD +77 |
| T8 | ATQ +97 · CRI +4% | ATQ +76 · CRI +6% | MAG +42 · POD +101 | POD +80 · RES +34 | MAG +50 · POD +92 |

## Os 21 conjuntos

### Placas

#### Vanguarda

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Brigantina da vanguarda | **Carga da Vanguarda** · ativa, recarga 16 s | Avança em linha reta, empurra quem estiver no caminho e causa 100% em cada um. |
| Cabeça | Chapéu de guerra com cota | **Linha de Frente** · passiva | Com 3 ou mais inimigos perto, recebe 10% menos dano. |
| Pés | Botas com grevas | **Passo Firme** · passiva | Não pode ser empurrado. |
| Capa | Meia-capa da vanguarda | **Estandarte** · passiva | +10% de ataque e de poder mágico nos primeiros 10 s de cada luta. |

#### Cavaleiro

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Armadura do cavaleiro | **Escudo de Honra** · ativa, recarga 20 s | Um escudo absorve dano igual a 20% da vida máxima por 6 s. O que sobrar vira vida. |
| Cabeça | Elmo com penacho | **Coragem** · passiva | Os atordoamentos duram metade do tempo. |
| Pés | Escarpes de aço | **Postura de Aço** · passiva | Por 2 s depois de esquivar, recebe 20% menos dano. |
| Capa | Capa vermelha | **Última Defesa** · passiva | Uma vez por luta, ao ficar com menos de 30% da vida, ganha um escudo de 20% da vida máxima. |

#### Guarda Lunar

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Couraça lunar | **Reflexo da Lua** · ativa, recarga 18 s | Por 3 s, devolve os projéteis e as magias que acertariam o herói. |
| Cabeça | Celada da lua | **Prata Lunar** · passiva | +15% de dano contra demônios e mortos-vivos. |
| Pés | Escarpes de prata | **Rastro de Luar** · passiva | A esquiva deixa um rastro de luar que causa lentidão nos inimigos. |
| Capa | Capa da noite | **Véu da Noite** · passiva | Os projéteis causam 20% menos dano. |

#### Paladino Solar

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Couraça do sol | **Clarão Solar** · ativa, recarga 22 s | 150% de Luz em volta e recupera 15% da vida. Demônios ficam atordoados por 1,5 s. |
| Cabeça | Elmo da coroa solar | **Coroa do Sol** · passiva | Os golpes têm 10% de chance de causar mais 50% de dano de Luz. |
| Pés | Escarpes de ouro | **Passo Radiante** · passiva | Cada esquiva recupera 3% da vida. |
| Capa | Manto do alvorecer | **Alvorecer** · passiva | Uma vez por luta, ao cair, o herói volta com 15% da vida. |

#### Dragonário

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Couraça de escamas | **Rugido do Dragão** · ativa, recarga 24 s | Os inimigos em volta fogem de medo por 2 s e causam 20% menos dano por 6 s. |
| Cabeça | Crânio de dragão | **Olhar do Dragão** · passiva | +20% de dano contra inimigos com medo ou atordoados. |
| Pés | Garras de dragão | **Garras** · passiva | A esquiva rasga os inimigos por onde passa, com 60% de dano. |
| Capa | Asas rasgadas | **Asas Rasgadas** · passiva | A esquiva tem 2 cargas: dá para usar duas vezes seguidas. |

#### Cavaleiro do Bosque

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Couraça de folhas de bronze | **Raízes do Bosque** · ativa, recarga 22 s | Raízes prendem os inimigos em volta por 2 s, e o herói recupera 3% da vida por segundo enquanto isso. |
| Cabeça | Elmo da galhada | **Galhada** · passiva | Quem acerta o herói de perto recebe de volta 15% do dano. |
| Pés | Grevas de raiz | **Enraizado** · passiva | Parado por 1 s, recupera 2% da vida por segundo. |
| Capa | Manto de folhas | **Folhas Caídas** · passiva | Ao ser atingido, tem 10% de chance de recuperar 5% da vida. |

#### Guardião de Obsidiana

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Couraça de obsidiana | **Erupção** · ativa, recarga 20 s | O chão em volta vira lava por 4 s: 50% de fogo por segundo e queimadura em quem pisar. |
| Cabeça | Elmo de chifres de obsidiana | **Chifres de Obsidiana** · passiva | Imune a queimadura. |
| Pés | Escarpes de obsidiana | **Brasas** · passiva | A esquiva deixa brasas no chão: 30% de fogo por segundo, por 2 s. |
| Capa | Capa de cinzas | **Coração de Magma** · passiva | Quem acerta o herói de perto tem 20% de chance de se queimar. |

### Couro

#### Batedor

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Gibão com bandoleira | **Corrida do Batedor** · ativa, recarga 15 s | +50% de velocidade por 4 s, e a esquiva fica pronta na hora. |
| Cabeça | Bandana de penas | **Olhos de Falcão** · passiva | +8% de chance de crítico. |
| Pés | Faixas de caminhada | **Pés Ligeiros** · passiva | +8% de velocidade, e o herói anda 20% mais rápido no mapa. |
| Capa | Capa curta de franjas | **Franjas ao Vento** · passiva | Depois de esquivar, +20% de velocidade por 2 s. |

#### Rastreador

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Gibão de placas de couro | **Camuflagem** · ativa, recarga 18 s | Parado, some por até 5 s e os monstros perdem o alvo. O primeiro golpe ao sair é crítico. |
| Cabeça | Capuz do rastreador | **Faro** · passiva | +15% de dano contra inimigos com menos da metade da vida. |
| Pés | Botas dobradas | **Passos Silenciosos** · passiva | O primeiro golpe de cada luta é sempre crítico. |
| Capa | Capa verde | **Paciência** · passiva | A cada 5 s sem ser atingido, o próximo golpe causa 30% a mais. |

#### Lobo Sombrio

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Manto de pele de lobo | **Uivo da Matilha** · ativa, recarga 25 s | Chama um lobo sombrio que luta junto por 10 s. Cada mordida causa 60% e sangramento. |
| Cabeça | Capuz de lobo | **Instinto** · passiva | +10% de esquiva com menos da metade da vida. |
| Pés | Botas de pele | **Caça em Matilha** · passiva | +5% de velocidade para cada inimigo perto, até +15%. |
| Capa | Pele do lobo sombrio | **Presas** · passiva | 15% de chance de causar sangramento a cada golpe. |

#### Serpe Alada

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Gibão de escamas de serpe | **Bote da Serpe** · ativa, recarga 15 s | Dá um bote até o alvo, causa 150% e veneno forte por 6 s, e volta para onde estava. |
| Cabeça | Gorro de crista | **Crista Venenosa** · passiva | Inimigos envenenados recebem 15% a mais de dano. |
| Pés | Botas altas de fivela | **Salto da Serpe** · passiva | A esquiva vai 50% mais longe. |
| Capa | Capa de membrana | **Membrana** · passiva | Recebe 15% menos dano de magias. |

#### Caçador de Dragões

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Casaco de escamas de dragão | **Arpão do Caçador** · ativa, recarga 16 s | Uma corrente puxa o alvo até o herói (ou o herói até um chefe): 120% e lentidão por 3 s. |
| Cabeça | Capuz com chifres | **Matador de Feras** · passiva | +20% de dano contra chefes. |
| Pés | Botas com garras | **Pés no Chão** · passiva | Imune a lentidão. |
| Capa | Capa de escamas | **Couro de Dragão** · passiva | Os golpes fortes, os que têm aviso vermelho, causam 15% menos dano. |

#### Corsário

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Casaco de capitão | **Bomba de Pólvora** · ativa, recarga 18 s | Joga uma bomba que explode em 1 s: 180% de fogo em área e atordoa por 1 s. |
| Cabeça | Tricórnio do corsário | **Sorte do Corsário** · passiva | Os inimigos deixam 20% a mais de ouro. |
| Pés | Botas de cano dobrado | **Pernas do Mar** · passiva | A esquiva recarrega 1 s mais rápido. |
| Capa | Capa do capitão | **Pilhagem** · passiva | Derrotar um inimigo recupera 4% da vida e 4% da magia. |

#### Nômade das Dunas

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Mantos do deserto | **Miragem** · ativa, recarga 20 s | Rola para trás e deixa uma miragem que atrai os inimigos por 3 s. Depois ela explode em areia: 100% e lentidão. |
| Cabeça | Turbante com véu | **Calor do Deserto** · passiva | Recebe 20% menos dano de fogo. |
| Pés | Botas enfaixadas | **Rastro de Areia** · passiva | Depois de esquivar, some por 1 s, e os monstros perdem o alvo. |
| Capa | Capa das dunas | **Sombra das Dunas** · passiva | Recebe 10% menos dano enquanto anda. |

### Tecido

#### Alquimista

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Casaco com avental | **Frasco de Ácido** · ativa, recarga 16 s | Joga um frasco: 120% em área, e o ácido tira 30% da defesa e da resistência por 6 s. |
| Cabeça | Cartola com óculos | **Óculos de Precisão** · passiva | Os efeitos negativos que o herói causa duram 30% a mais. |
| Pés | Botas de fivela | **Bolso na Bota** · passiva | As poções recarregam 30% mais rápido. |
| Capa | Capa de couro do alquimista | **Reação em Cadeia** · passiva | Os efeitos negativos que o herói causa têm 20% de chance de pular para outro inimigo perto. |

#### Viajante Arcano

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Casaco anil | **Salto Arcano** · ativa, recarga 12 s | Some e aparece no ponto escolhido, deixando uma explosão de 100% de dano mágico onde estava. |
| Cabeça | Chapéu de viajante | **Foco Arcano** · passiva | As habilidades gastam 15% menos magia. |
| Pés | Botas de viagem | **Passo Arcano** · passiva | A esquiva vira um teleporte curto, que atravessa os inimigos. |
| Capa | Capa de viagem | **Escudo Arcano** · passiva | No começo de cada luta, ganha um escudo de 10% da vida máxima. |

#### Sábio

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Manto roxo | **Runa do Saber** · ativa, recarga 28 s | Uma runa no chão por 6 s: dentro dela, as habilidades recarregam 2 vezes mais rápido e a magia volta 3% por segundo. |
| Cabeça | Chapéu do sábio | **Sabedoria** · passiva | +15% de experiência. |
| Pés | Sapatos de bico | **Passos Contados** · passiva | Cada esquiva tira 1 s da recarga das habilidades. |
| Capa | Capa das runas | **Runas de Proteção** · passiva | A cada 8 s, tira um efeito negativo do herói. |

#### Oráculo Celeste

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Túnica celeste | **Destino Desviado** · ativa, recarga 22 s | Nos 8 s seguintes, os 2 próximos golpes que acertariam o herói erram. |
| Cabeça | Véu do oráculo | **Presságio** · passiva | Os avisos vermelhos aparecem 0,3 s mais cedo. |
| Pés | Sandálias de ouro | **Leveza** · passiva | A esquiva deixa o herói intocável por 0,3 s a mais. |
| Capa | Manto do céu | **Graça Celeste** · passiva | As curas recebidas são 20% mais fortes. |

#### Arquimago Estelar

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Manto estelar | **Chuva de Estrelas** · ativa, recarga 20 s | Por 3 s, caem 6 estrelas em volta do alvo, cada uma com 70% de dano mágico. |
| Cabeça | Coroa de estrelas | **Alinhamento** · passiva | A cada 4 habilidades usadas, a próxima causa 50% a mais. |
| Pés | Sapatilhas estelares | **Poeira Estelar** · passiva | Depois de esquivar, a próxima habilidade causa 30% a mais. |
| Capa | Capa das constelações | **Constelação** · passiva | +1% de poder mágico a cada segundo de luta, até +15%. |

#### Vigia do Crepúsculo

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Manto do crepúsculo | **Revoada de Corvos** · ativa, recarga 18 s | Um bando de corvos voa em linha: 90% de Trevas e maldição por 6 s (o alvo causa 20% menos dano). |
| Cabeça | Capuz do corvo | **Máscara da Praga** · passiva | Imune a veneno. |
| Pés | Sapatos de prata | **Passo do Crepúsculo** · passiva | Cada esquiva solta um corvo que causa 50% de Trevas no inimigo mais perto. |
| Capa | Capa de penas de corvo | **Penas de Corvo** · passiva | Quem acerta o herói tem 15% de chance de ser amaldiçoado por 5 s. |

#### Monge Peregrino

| Peça | Nome | Habilidade | O que faz |
| --- | --- | --- | --- |
| Peito | Túnica açafrão | **Meditação** · ativa, recarga 25 s | Parado por até 3 s, recebe 50% menos dano e recupera 8% da vida e da magia por segundo. Andar cancela. |
| Cabeça | Chapéu de palha | **Mente Tranquila** · passiva | Recupera 1% da magia por segundo. |
| Pés | Sandálias de palha | **Peregrino** · passiva | Recupera 1% da vida por segundo enquanto anda. |
| Capa | Manto de retalhos | **Paz Interior** · passiva | Imune a maldição e a medo. |

## As 70 armas

O que cada ult faz está em [HABILIDADES.md](HABILIDADES.md).

### Espadachim (espada)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Espada da vanguarda | **Revide** | +10% de chance de contra-atacar. | Riposta |
| Espada longa | **Lâmina Longa** | Os golpes alcançam 20% mais longe. | Corte do Horizonte |
| Sabre crescente | **Corte Crescente** | A cada 4 golpes, solta uma onda de luar de 60% em linha. | Lua Cheia |
| Flamberga solar | **Chama Solar** | Os golpes em demônios queimam com Luz por 3 s. | Coluna Solar |
| Presa de dragão | **Presa** | Os sangramentos causam 50% a mais. | Mordida do Dragão |
| Rapieira do corsário | **Estocada Rápida** | +10% de velocidade de ataque. | Dança das Lâminas |
| Lâmina de obsidiana | **Fio Vulcânico** | 15% de chance de queimar o alvo. | Corte Vulcânico |

### Lanceiro (lança)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Lança de javali | **Contra-carga** | Quem avança contra o herói recebe 100% e para na hora. | Carga do Javali |
| Lança de guerra | **Perfuração** | Ignora mais 10% da defesa do alvo. | Lança Celeste |
| Glaive lunar | **Giro Lunar** | A cada 4 golpes, um giro de 70% em volta. | Roda da Lua |
| Lança dos raios | **Descarga** | 10% de chance de um raio atordoar o alvo por 1 s. | Lança do Trovão |
| Lança-dragão | **Bafo de Dragão** | +15% de dano nas habilidades em linha. | Mergulho do Dragão |
| Tridente das marés | **Maré** | 20% de chance de causar lentidão. | Maremoto |
| Alabarda | **Gancho** | +20% de dano contra inimigos atordoados ou presos. | Ceifa Tripla |

### Guerreiro (machado)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Machado barbado | **Pancada** | +10% de chance de atordoar. | Golpe do Lenhador |
| Machado de batalha | **Fúria Crescente** | A Fúria chega a +55% de dano, em vez de +40%. | Fúria Imortal |
| Machado das duas luas | **Duas Lâminas** | O ataque normal também acerta um segundo inimigo perto. | Duas Luas |
| Machado do sol | **Calor da Vitória** | Derrotar um inimigo recupera mais 5% da vida. | Fúria do Sol |
| Machado serrilhado | **Serrilha** | 25% de chance de causar sangramento. | Retalhar |
| Machado de obsidiana | **Lâmina de Magma** | As habilidades em área queimam os inimigos. | Fenda de Magma |
| Machado do bosque | **Seiva Viva** | Cada golpe que acerta recupera 1% da vida. | Ira do Bosque |

### Guardião (martelo e escudo)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Maça e broquel | **Broquel** | +5% de chance de bloquear. | Tempestade de Maça |
| Martelo e escudo pipa | **Escudo Pipa** | Bloqueia também os projéteis que vêm de frente. | Bastião |
| Martelo e pavês lunar | **Pavês** | Parado, recebe 25% menos dano, em vez de 15%. | Muralha de Prata |
| Malho e escudo do sol | **Escudo do Sol** | Cada bloqueio recupera 3% da vida. | Sol Invicto |
| Martelo e escudo de escamas | **Escamas Afiadas** | Cada bloqueio devolve 50% do dano a quem atacou. | Espelho de Escamas |
| Malho e escudo de obsidiana | **Peso da Obsidiana** | Os atordoamentos que o herói causa duram 0,5 s a mais. | Queda Vulcânica |
| Martelo de raiz e escudo de casca | **Casca Viva** | Os escudos que o herói ganha são 25% mais fortes. | Casca de Carvalho |

### Arqueiro (arco)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Arco de caça | **Caçada** | +15% de dano contra monstros corrompidos. | Abate |
| Arco recurvo | **Tiro Longo** | +15% de dano contra alvos longe. | Tiro Distante |
| Arco crescente | **Flecha da Lua** | A cada 5 flechas, uma atravessa todos os inimigos da linha. | Leque de Luar |
| Arco dos raios | **Flecha de Raio** | 15% de chance de um raio de 50% saltar para outro inimigo. | Flecha Trovejante |
| Arco de osso de dragão | **Osso de Dragão** | Os críticos causam 2,3 vezes o dano, em vez de 2. | Mira do Dragão |
| Arco élfico | **Pontaria Élfica** | +10% de chance de crítico. | Flecha Estelar |
| Arco de chifre | **Chifrada** | As flechas empurram os inimigos que estão perto. | Estouro da Manada |

### Caçador (besta)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Besta leve | **Recarga Rápida** | +15% de velocidade de ataque. | Tiro Relâmpago |
| Besta de caça | **Troféus** | Os inimigos deixam mais 10% de ouro e itens. | Caçada Final |
| Besta de repetição | **Rajada** | A cada 4 tiros, atira 2 virotes a mais. | Saraivada |
| Besta pesada do sol | **Virote Solar** | Os virotes atravessam o primeiro inimigo. | Sol a Pino |
| Besta mandíbula | **Mandíbula** | As armadilhas causam 50% a mais e prendem por mais 1 s. | Bocarra |
| Besta de mão do corsário | **Queima-roupa** | +25% de dano em inimigos perto. | Barril Explosivo |
| Besta-arpão | **Arpão** | A cada 5 tiros, o virote puxa o alvo até o herói. | Grande Pescaria |

### Assassino (adagas)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Punhal e facas | **Facas de Arremesso** | A cada 3 golpes, arremessa uma faca de 50% num inimigo longe. | Tempestade de Facas |
| Adagas gêmeas | **Gêmeas** | 20% de chance de acertar duas vezes. | Mil Cortes |
| Kris lunares | **Veneno da Lua** | O veneno causa 30% a mais. | Picada Lunar |
| Adagas do sol | **Ponta de Luz** | +15% de dano contra demônios. | Lâminas da Aurora |
| Garras de dragão | **Rasgo** | Os críticos causam sangramento forte. | Frenesi do Dragão |
| Punhais de obsidiana | **Estilhaços** | Os críticos estilhaçam: 40% nos inimigos em volta. | Estouro de Obsidiana |
| Jambiyas do deserto | **Vento do Deserto** | +10% de velocidade. | Tempestade de Areia |

### Mago Elemental (cajado)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Cajado de galho vivo | **Galho Vivo** | Cada habilidade usada recupera 2% da vida. | Bosque de Espinhos |
| Cajado dos elementos | **Elementos** | A chance de aplicar o efeito do elemento sobe de 20% para 30%. | Tríade Elemental |
| Cajado da lua | **Lua de Gelo** | As magias de gelo causam 20% a mais. | Inverno Eterno |
| Cajado do sol | **Sol Ardente** | As magias de fogo causam 20% a mais. | Supernova |
| Cajado do dragão | **Sopro do Dragão** | As magias em área ficam 25% maiores. | Labareda do Dragão |
| Cajado de coral | **Maré Mansa** | A magia volta 25% mais rápido. | Redemoinho |
| Cajado de brasa | **Brasa Eterna** | As queimaduras duram o dobro. | Meteoro |

### Clérigo (cetro)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Bordão do peregrino | **Bordão** | Os ataques normais recuperam 2% da vida. | Trilha de Luz |
| Cetro do sol nascente | **Aurora** | A Luz causa 15% a mais de dano. | Raiar do Sol |
| Cetro da pérola | **Pérola** | Cada cura também recupera 5% da magia. | Pérola Guardiã |
| Cetro da estrela | **Estrela Guia** | +10% de chance de crítico com a Luz. | Estrela Cadente |
| Cetro das asas | **Asas Protetoras** | Cada cura também dá um escudo de 5% da vida máxima. | Voo Sagrado |
| Lanterna sagrada | **Luz da Lanterna** | Demônios perto do herói causam 10% menos dano. | Farol Sagrado |
| Cetro do lótus | **Lótus** | A cura por segundo do Clérigo sobe de 1% para 2%. | Milagre |

### Mago das Sombras (grimório)

| Arma | Benefício | O que faz | Ult |
| --- | --- | --- | --- |
| Livro de fivelas | **Fivelas** | As maldições duram 2 s a mais. | Página Proibida |
| Grimório do olho | **Olho que Tudo Vê** | Inimigos amaldiçoados também ficam marcados (+10% de dano). | Olhar Maldito |
| Grimório acorrentado | **Correntes** | 15% de chance de o dano de Trevas prender o alvo por 1 s. | Correntes Infernais |
| Grimório do eclipse | **Eclipse** | O dreno de vida sobe de 10% para 15%. | Abismo |
| Grimório de escamas | **Escamas** | Recebe 10% menos dano enquanto houver um inimigo amaldiçoado. | Couraça Sombria |
| Grimório do corvo | **Corvo Faminto** | Derrotar um inimigo solta um corvo que causa 80% de Trevas em outro. | Nuvem de Corvos |
| Grimório de raízes | **Raízes Negras** | A Praga também causa lentidão. | Jardim Sombrio |

## Lojas

Cada loja vende tudo no tier da cidade. Os nomes das cidades (menos a Vila Aurora) e dos vendedores são **sugestões**.
São 10 cidades e 8 tiers: Forja Funda e Vila Geada repetem o tier da cidade anterior.

| Região | Níveis | Cidade | Vendedor | Tier | Nível mínimo do tier |
| --- | --- | --- | --- | --- | --- |
| 1. Vale do Trigo | 1 a 10 | Vila Aurora | Tetsu, ferreiro | T1 (quartzo) | 1 |
| 2. Bosque dos Sussurros | 10 a 18 | Aldeia do Musgo | Hisa, curtidora | T2 (âmbar) | 10 |
| 3. Estrada Real | 18 a 26 | Valcoroa | Mestre Bizen, armeiro do rei | T3 (jade) | 18 |
| 4. Lagos de Névoa | 26 a 34 | Brumal | Tsumugi, tecelã | T4 (safira) | 26 |
| 5. Montes de Ferro | 34 a 42 | Forja Funda | Brom, ferreiro anão | T4 (safira) | 26 |
| 6. Costa das Gaivotas | 42 a 50 | Porto Gaivota | Capitã Isana, mercadora do porto | T5 (ametista) | 42 |
| 7. Deserto de Âmbar | 50 a 58 | Oásis Dourado | Zahir, mercador de caravana | T6 (rubi) | 50 |
| 8. Tundra de Cristal | 58 a 66 | Vila Geada | Shimo, peleira | T6 (rubi) | 50 |
| 9. Ruínas de Aeloria | 66 a 74 | Refúgio de Aeloria | Elarin, armeiro élfico | T7 (topázio) | 66 |
| 10. Terras de Cinza | 74 a 82 | Forte da Cinza | Ittetsu, o último ferreiro | T8 (diamante) | 74 |
