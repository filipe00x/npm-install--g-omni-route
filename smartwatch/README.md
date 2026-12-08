# Meridiano

Mostrador digital para relógios **Wear OS**, feito em [Watch Face Format](https://developer.android.com/training/wearables/wff) (o formato oficial do Google para mostradores). Foi pensado para ter cara de relógio de marca e gastar o mínimo de bateria: fundo preto de verdade, só desenho vetorial, fontes recortadas e uma tela sempre ligada que acende menos de 4% dos pixels.

| Tela interativa | Tela sempre ligada (ambiente) |
| :---: | :---: |
| <img src="docs/imagens/ativo.png" width="360" alt="Meridiano na tela interativa: 10:08, data, bateria, batimentos, passos e pôr do sol"> | <img src="docs/imagens/ambiente.png" width="360" alt="Meridiano no modo ambiente: só hora, data e índices, em traço fino"> |

**Prévia interativa:** a pasta [`preview/`](preview/) tem uma página que desenha o próprio `watchface.xml` no navegador, com hora ao vivo e todos os ajustes (veja [como abrir](#prévia-no-navegador)).

## Destaques

- **Hora grande e precisa.** Horas em seminegrito, minutos em traço leve, algarismos tabulares: os números não "dançam" quando mudam, e o bloco fica centrado também no formato 12 h (de 1 a 9 h o bloco se recentraliza sozinho).
- **Anel de segundos** que se preenche na cor do tema, com marcador do segundo atual. Dá para desligar.
- **Marca das 12 h** que fica vermelha quando a bateria está fraca.
- **4 complicações trocáveis**: três redondas (bateria, batimentos e passos por padrão) e uma inferior (nascer/pôr do sol). As redondas aceitam valor com arco de progresso, meta, texto curto, ícone ou imagem; a inferior aceita texto curto ou longo.
- **Toque na data** para abrir a agenda.
- **Português e inglês**; a data segue o idioma do relógio.

## Por que ele é otimizado

| | |
| --- | --- |
| Pixels acesos na tela sempre ligada | **3,8%** no pior caso medido (o Google recomenda no máximo 15%) |
| Pixels acesos na tela interativa | 11,3% no pior caso, com o anel de segundos cheio |
| Imagens bitmap | Nenhuma: anéis, arcos, índices e dois-pontos são vetoriais |
| Fontes | 48 KB no total (4 recortes da Barlow Semi Condensed com só os caracteres usados) |
| Memória na tela sempre ligada | cerca de 2,7 MiB numa tela de 480 × 480, pela fórmula oficial (limite: 10 MB) |
| Tamanho do APK | 77 KB, sem nenhuma linha de código executável |

Outras escolhas que economizam bateria:

- Em telas AMOLED, pixel preto fica apagado. O fundo é `#000000` puro, sem gradiente nem textura.
- No modo ambiente, as complicações e o anel de segundos somem, a hora passa para um traço fino e as cores ficam atenuadas. Os índices ficam a 43% de opacidade.
- As complicações ficam no fim do XML, o que permite ao sistema economizar uma camada de memória no modo ambiente.
- O anel de segundos é um único arco tracejado (não 60 desenhos), e pode ser desligado em Personalizar.

## Personalização

No relógio, toque e segure o mostrador e escolha **Personalizar** (ou **Editar**).

**8 cores:** Oceano, Âmbar, Sinal, Esmeralda, Coral, Lavanda, Ouro e Gelo.

<img src="docs/imagens/temas.png" alt="O mostrador nas oito cores" width="720">

**3 estilos de hora:** Bicolor (horas brancas, minutos na cor), Destaque (horas na cor) e Branco. Na imagem: Bicolor em Âmbar; Destaque em Esmeralda no formato 12 h; Branco em Gelo, sem anel de segundos.

<img src="docs/imagens/estilos.png" alt="Os três estilos de hora" width="720">

**Anel de segundos:** liga e desliga. **Complicações:** toque em cada uma para escolher o dado.

## Instalação

**Requisito:** relógio com **Wear OS 5 ou mais novo**. Para conferir, abra Configurações › Sistema › Sobre › Versões (no Galaxy Watch: Configurações › Sobre o relógio › Informações do software). Galaxy Watch 4 e mais novos e todos os Pixel Watch já receberam o Wear OS 5 por atualização.

O arquivo para instalar é [`dist/meridiano-1.0.0.apk`](dist/meridiano-1.0.0.apk) (77 KB, SHA-256 `d1789bf18fc562d23391ccae0ee62931d9f13eb10de6d3b5c1a02c13acff3dea`). Mostradores instalados fora da Play Store vão por ADB, o canal de depuração do Android. Dá para fazer tudo pelo celular.

O APK não tem código executável, não pede nenhuma permissão e não acessa a internet: são só o desenho em XML, quatro fontes e uma imagem de prévia. O único atalho próprio dele é tocar na data para abrir a agenda do relógio. Tocar numa complicação abre o app que fornece o dado, como em qualquer mostrador.

### Pelo celular Android (sem computador)

1. **Ative as opções do desenvolvedor no relógio.** Em Configurações › Sistema › Sobre › Versões, toque 7 vezes em **Número da versão**. No Galaxy Watch, o caminho é Configurações › Sobre o relógio › Informações do software, tocando 7 vezes em **Versão do software**.
2. **Ligue a depuração.** Em Configurações › Opções do desenvolvedor, ative **Depuração ADB** e **Depuração por Wi-Fi**. Relógio e celular precisam estar no mesmo Wi-Fi.
3. **Baixe o APK no celular.** No GitHub, abra `smartwatch/dist/meridiano-1.0.0.apk` e toque em *Download raw*. O arquivo não é instalado no celular, só enviado ao relógio.
4. **Instale com um app de ADB.** Use, por exemplo, o **Bugjaeger** ou o **Wear Installer 2**, ambos na Play Store. São apps de outros desenvolvedores, não do Google, e servem só de ponte para o ADB. Se preferir não instalar apps de terceiros, use o caminho pelo computador. No relógio, em Depuração por Wi-Fi, toque em **Parear novo dispositivo**. Digite no app do celular o IP, a porta e o código de pareamento que o relógio mostrar, conecte e instale o `meridiano-1.0.0.apk`.
5. **Ative o mostrador.** No relógio, toque e segure o mostrador atual, deslize até o fim e toque em **Adicionar** (+). Escolha **Meridiano**, que às vezes aparece em *Baixados*.

Depois de instalar, desligue a **Depuração ADB** e a **Depuração por Wi-Fi**: elas gastam bateria e deixam o relógio aceitando conexões. O app de ADB pode ser desinstalado do celular.

### Pelo computador

Use o `adb` oficial do Google, que vem no [SDK Platform-Tools](https://developer.android.com/tools/releases/platform-tools). Antes de instalar, confira se o arquivo é o mesmo deste repositório: o resultado de `sha256sum dist/meridiano-1.0.0.apk` (no macOS, `shasum -a 256`; no Windows, `certutil -hashfile dist\meridiano-1.0.0.apk SHA256`) tem que ser igual ao SHA-256 informado acima.

```sh
adb pair IP:PORTA_DE_PAREAMENTO      # código de "Parear novo dispositivo"
adb connect IP:PORTA
adb install -r dist/meridiano-1.0.0.apk
```

Para remover: `adb uninstall io.github.filipe00x.meridiano`, ou toque e segure o mostrador no seletor e escolha remover.

> **Atualizações:** o APK deste repositório é assinado com uma chave de desenvolvimento. Se depois você instalar uma versão compilada em outro lugar (pelo GitHub Actions, por exemplo) e der erro de assinatura, desinstale a anterior primeiro. Para não precisar disso, configure sua própria chave (veja [Compilação automática](#compilação-automática)).

### Meu relógio não é Wear OS

Amazfit, Xiaomi/Redmi, Huawei, Garmin e outros não instalam mostradores do Wear OS. Para eles há:

- [`papeis-de-parede/`](papeis-de-parede/): o anel do Meridiano nas 8 cores, em 480 × 480, para usar como fundo nos mostradores de "foto personalizada" desses relógios;
- [`GUIA-OTIMIZACAO.md`](GUIA-OTIMIZACAO.md): ajustes de bateria e desempenho por marca, que também valem para relógios Wear OS.

## Como o projeto funciona

```
smartwatch/
├── watchface/                 app Android só de recursos (sem código)
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── res/
│           ├── raw/watchface.xml      o mostrador (gerado)
│           ├── font/                  fontes recortadas
│           ├── drawable-nodpi/        imagem do seletor de mostradores
│           ├── xml/watch_face_info.xml
│           └── values*/strings.xml    textos em português e inglês (gerados)
├── tools/
│   ├── gerar_mostrador.py     gera watchface.xml e os textos (toda a geometria fica aqui)
│   ├── preparar_fontes.py     recorta as fontes e fixa os algarismos tabulares
│   ├── validar_mostrador.py   valida no XSD oficial da WFF e confere as referências
│   ├── validador/             validador XSD 1.1 (Java)
│   └── gerar_imagens.js       gera a imagem do seletor, as do README e os papéis de parede
├── preview/                   prévia interativa (renderizador de WFF em JavaScript)
├── papeis-de-parede/          fundos para relógios sem Wear OS
├── dist/                      APK pronto
└── fontes-originais/          Barlow Semi Condensed original e licença OFL
```

O `watchface.xml` não é editado à mão: ele é gerado por `tools/gerar_mostrador.py`. A geometria (raio dos anéis, centragem da hora, posição das complicações) é calculada no script, então mudar uma cor ou um tamanho é trocar uma constante. Para alterar e compilar:

```sh
cd smartwatch
python3 tools/gerar_mostrador.py      # regenera o XML e os textos
python3 tools/validar_mostrador.py    # XSD oficial + referências (precisa de JDK)
./gradlew :watchface:assembleRelease  # APK em watchface/build/outputs/apk/release/
node tools/gerar_imagens.js           # opcional: refaz as imagens (precisa do Playwright)
```

Para trocar as fontes, coloque os TTF em `fontes-originais/` e rode `python3 tools/preparar_fontes.py` (precisa de `fonttools`).

### Prévia no navegador

A página precisa ser servida por HTTP (o navegador não lê o XML direto do disco):

```sh
cd smartwatch
python3 -m http.server 8000
# abra http://localhost:8000/preview/
```

O renderizador da prévia (`preview/wff-preview.js`) interpreta o mesmo subconjunto da WFF que o Meridiano usa. Ele serve para ver e medir o design (inclusive a porcentagem de pixels acesos), mas não substitui o teste no relógio.

### Compilação automática

O workflow [`.github/workflows/meridiano.yml`](../.github/workflows/meridiano.yml) roda a cada mudança em `smartwatch/`. Ele confere se o XML gerado está em dia, valida no XSD oficial, compila o APK e o publica como artefato `meridiano-apk` na aba *Actions* do GitHub.

Para que os APKs do Actions saiam sempre com a mesma assinatura (e atualizem por cima sem desinstalar), crie uma chave uma vez:

```sh
keytool -genkeypair -v -keystore meridiano.jks -alias meridiano -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 meridiano.jks > meridiano.jks.base64
```

Depois cadastre em *Settings › Secrets and variables › Actions* os secrets `MERIDIANO_KEYSTORE_BASE64` (conteúdo do `.base64`), `MERIDIANO_KEYSTORE_PASSWORD`, `MERIDIANO_KEY_ALIAS` (`meridiano`) e `MERIDIANO_KEY_PASSWORD`. Guarde o `.jks` fora do repositório: quem tem a chave consegue publicar atualizações em seu nome.

## Créditos e licenças

- Fonte [Barlow Semi Condensed](https://github.com/jpt/barlow), de Jeremy Tribby, sob a SIL Open Font License 1.1 ([`fontes-originais/OFL.txt`](fontes-originais/OFL.txt)). As versões recortadas mantêm o aviso de copyright e a licença nos metadados.
- O XSD da Watch Face Format é baixado do repositório [google/watchface](https://github.com/google/watchface) (Apache 2.0) na hora da validação; ele não fica copiado aqui.
