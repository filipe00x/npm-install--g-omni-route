# Guia de otimização do smartwatch

Ajustes que deixam o relógio mais rápido e fazem a bateria durar mais, do mais importante para o menos importante. Os nomes dos menus mudam entre marcas, modelos e versões do sistema. Se não achar um item com o nome exato, procure algo parecido no mesmo menu.

## O que mais gasta bateria

1. **Tela:** brilho alto, tela sempre ligada, tempo longo até apagar e a tela acendendo sozinha com o movimento do braço.
2. **Sensores ligados o tempo todo:** frequência cardíaca contínua, oxigênio no sangue (SpO2), estresse e temperatura.
3. **Rádios:** GPS, rede móvel (modelos LTE), Wi-Fi do relógio e reconexões de Bluetooth.
4. **Notificações e vibração** de apps que você nem lê.
5. **Mostradores e blocos** que atualizam muito ou têm animação.
6. **Assistente de voz** ouvindo a palavra de ativação o tempo todo.

## Lista rápida (vale para qualquer marca)

- [ ] Mostrador de fundo preto, como o Meridiano. Em tela AMOLED, pixel preto fica apagado.
- [ ] Brilho automático.
- [ ] Tela apagando em 10 ou 15 segundos.
- [ ] Tela sempre ligada desligada, ou ligada só quando precisar.
- [ ] "Levantar o pulso para acordar" desligado, se a tela acende sem você querer.
- [ ] Frequência cardíaca medida a cada 10 minutos (ou no modo "inteligente"), e não de forma contínua, a menos que você precise.
- [ ] SpO2 e estresse automáticos só se você usa esses dados.
- [ ] Notificações só dos apps importantes.
- [ ] Palavra de ativação do assistente ("Ok Google", "Oi Bixby" e similares) desligada.
- [ ] Modo hora de dormir (ou "não perturbe" noturno) programado.
- [ ] Apps, blocos e mostradores que você não usa, removidos.
- [ ] Sistema do relógio e app do celular atualizados.
- [ ] No **celular**, o app do relógio sem restrição de bateria (veja [Desconexões](#desconexões-e-notificações-atrasadas)).

## Wear OS (Samsung Galaxy Watch, Google Pixel Watch e outros)

### Tela

- **Configurações › Tela:** ative o brilho automático, use 15 segundos no tempo limite e decida sobre a **Tela sempre ativa** (Always On). Com o Meridiano ela gasta pouco, porque o modo ambiente acende menos de 4% dos pixels, mas desligada ainda gasta menos.
- **Gestos de despertar** (levantar o pulso, tocar na tela): desligue o que acende a tela sem querer.

### Agilidade

- **Animações mais curtas.** Se você ativou as opções do desenvolvedor para instalar o Meridiano, entre em **Configurações › Opções do desenvolvedor** e coloque **Escala de animação da janela**, **Escala de animação de transição** e **Escala de duração do animador** em **0,5x**. Os menus abrem na metade do tempo e o relógio parece bem mais rápido. Depois desligue a **Depuração ADB** e a **Depuração por Wi-Fi**.
- **Menos apps e blocos.** Desinstale os apps que você não usa (pela Play Store do relógio ou pelo app do relógio no celular). Nos blocos (tiles), toque e segure para remover os que não usa: cada bloco pode atualizar em segundo plano.
- **Reinicie de vez em quando.** Se o relógio ficar lento, segure o botão lateral e reinicie.

### Bateria e saúde

- **Economia de energia:** no Galaxy Watch, fica em Configurações › Bateria (ou Bateria e manutenção do dispositivo). No Pixel Watch, fica em Configurações › Bateria. Use quando precisar esticar a carga.
- **Modo hora de dormir:** desliga a tela sempre ativa, o gesto de levantar o pulso e as notificações durante a noite. Ele fica nas configurações rápidas (deslize de cima para baixo).
- **Samsung Health no relógio › Configurações › Medições** (o nome pode variar): na frequência cardíaca, escolha medir a cada 10 minutos em repouso em vez de continuamente. Desligue a medição contínua de estresse e o oxigênio no sangue durante o sono, se você não usa.
- **Outros relógios Wear OS:** procure as mesmas opções de monitoramento contínuo no app de saúde do relógio (Fitbit, Mobvoi Health etc.).

### Conectividade

- **Wi-Fi do relógio:** deixe em "Automático" ou desligado. Pelo Bluetooth com o celular, o relógio já recebe tudo.
- **Rede móvel (modelos LTE):** desligue quando estiver com o celular por perto.
- **Assistente:** desligue a detecção de "Ok Google"/"Hey Google" e de "Oi Bixby".

### Notificações

No celular, abra o app do relógio (Galaxy Wearable, Pixel Watch ou o equivalente) e, em **Notificações**, deixe ligados só os apps que importam. Isso economiza bateria dos dois aparelhos.

## Amazfit (Zepp OS)

- **App Zepp › Perfil › seu relógio › Monitoramento de saúde:** frequência cardíaca com intervalo maior (por exemplo, a cada 30 minutos). Estresse e SpO2 automáticos, só se usar.
- **App Zepp › Notificações de apps:** só os importantes.
- **No relógio, Configurações › Tela:** tela sempre ativa desligada, brilho automático e "levantar o pulso" conforme o uso.
- **Modo de economia de bateria:** em Configurações › Bateria.
- **Papel de parede do Meridiano:** na loja de mostradores do app Zepp, escolha um mostrador de foto personalizável e envie uma imagem de [`papeis-de-parede/`](papeis-de-parede/).

## Xiaomi, Redmi e Mi Band (Mi Fitness)

- **App Mi Fitness › seu dispositivo › Monitoramento de saúde:** frequência cardíaca automática com intervalo maior. Estresse e SpO2 noturno, só se usar.
- **Notificações de apps:** só os importantes.
- **No relógio, Configurações › Tela:** tela sempre ativa desligada, tempo limite curto e "levantar o pulso" conforme o uso.
- **Papel de parede do Meridiano:** em Mostradores, escolha um mostrador com foto/fundo personalizável e use uma imagem de [`papeis-de-parede/`](papeis-de-parede/). Nas pulseiras, de tela estreita e retangular, o anel redondo fica cortado: nelas, prefira um fundo preto liso.

## Huawei e Honor (Huawei Health / Honor Health)

- **App Saúde › Dispositivos › seu relógio › Monitoramento de saúde:** na frequência cardíaca contínua (TruSeen), use o modo **Inteligente** em vez de **Tempo real**. Ligue TruSleep, TruRelax (estresse) e SpO2 automático só se usar.
- **No relógio, Configurações › Tela e brilho:** tela sempre ativa desligada e brilho automático.
- **Economia de energia:** em Configurações › Bateria.
- **Papel de parede do Meridiano:** em App Saúde › Dispositivos › Mostradores › Meus mostradores, abra o mostrador **Galeria**, toque em **+** e escolha uma imagem de [`papeis-de-parede/`](papeis-de-parede/).

## Garmin

- **Oxímetro de pulso (Pulse Ox):** desligado, ou só durante o sono.
- **Luz de fundo e tela:** brilho menor e tempo limite curto. Nos modelos AMOLED, desligue o modo sempre ligado.
- **Gesto de levantar o pulso:** desligue se a tela acende à toa.
- **Gerenciador de energia / Economizador de bateria:** nas configurações do relógio.
- **Papel de parede do Meridiano:** o app oficial **Face It** (Connect IQ) cria um mostrador com foto. Use uma imagem de [`papeis-de-parede/`](papeis-de-parede/).

## Apple Watch

O Apple Watch só funciona pareado com iPhone. Este guia e o Meridiano são para relógios usados com celular Android.

## Problemas comuns

### A bateria caiu muito de um dia para o outro

Veja na tela de bateria do relógio (ou no app do celular) quem está gastando mais. Normalmente é um app novo, um mostrador com animação, o GPS que ficou ligado depois de um treino ou um sensor em modo contínuo.

### Desconexões e notificações atrasadas

O Android costuma "otimizar" o app do relógio no celular e fechá-lo em segundo plano. As reconexões gastam bateria dos dois aparelhos. No celular, abra Configurações › Apps › (app do relógio: Galaxy Wearable, Pixel Watch, Zepp, Mi Fitness, Saúde, Garmin Connect…) › Bateria e escolha **Sem restrições**. Em celulares Xiaomi, Huawei e alguns outros, também permita a **inicialização automática** do app.

### O relógio está lento

Reinicie, libere espaço (músicas e apps baixados no relógio), remova blocos e apps que não usa e confira se há atualização do sistema. No Wear OS, a dica das animações em 0,5x é a que mais muda a sensação de velocidade.
