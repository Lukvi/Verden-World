# Lys — modelo 3D para Minecraft

Modelo original em GeckoLib 4 para Minecraft 1.21.1.

- Geometria: `geo/cinematic/lys.geo.json`.
- Animações: `animations/cinematic/lys.animation.json`.
- Textura: `textures/cinematic/lys/lys_base.png`, atlas RGBA 128×128.
- Rig com tronco, cabeça, braços, tranças, cabelo posterior, saia, diadema e joias.
- Clips: idle, speaking, welcome, explain, empathy e farewell.

## Direção visual obrigatória

Lys deve parecer uma personagem 3D que pertence ao Minecraft: volumes cúbicos, proporções estilizadas, silhueta legível e textura pintada. Não usar anatomia hiper-realista, poros, fios individuais simulados ou materiais fotográficos.

A direção estética solicitada pelo autor é inspirada em Iemanjá, reinterpretada para a personagem fictícia: branco, prata e pérola como cores dominantes; cabelo longo escuro; pele quente; olhos âmbar; diadema e joias de pérola. Essa referência é apenas visual e não cria uma divindade ou religião no cânone de Verden.

## Integração atual

A entidade `verden_world:lys_cinematic` já é registrada e renderizada pelo GeckoLib. No estágio do salão, o servidor monta uma sala temporária com blocos nativos do Minecraft, posiciona Lys diante do jogador e dispara animações conforme a conversa. A tela de diálogo deixa o mundo 3D visível ao fundo. Ao concluir ou pular a introdução depois de chegar ao salão, a sala e a entidade são removidas e o jogador retorna à posição original.

Teste isolado:
```mcfunction
/summon verden_world:lys_cinematic ~ ~ ~
```

## Limites conhecidos desta entrega

- A cidade moderna e a sequência do acidente agora usam um set 3D temporário construído com blocos do Minecraft; o veículo ainda é uma composição de blocos, não uma entidade articulada.
- O salão e Lys são 3D reais. A câmera continua usando a perspectiva individual do jogador, mas agora percorre trajetórias interpoladas por estágio: aproximação na rua, tremor amortecido no impacto e órbitas suaves ao redor de Lys. Ainda não existe um rig de câmera independente nem trilhas editáveis de keyframes.
- Não há voz, trilha ou efeitos sonoros originais, lip-sync fonético ou expressões faciais avançadas. A redução do clarão e a velocidade do texto já estão disponíveis.
- O modelo ainda precisa de inspeção visual no cliente Minecraft e refinamento de rosto, mãos e silhueta das roupas.

Os assets são mantidos diretamente no repositório em JSON e PNG; o autor não precisa instalar Blockbench ou Blender, e o fluxo de produção não depende dessas ferramentas.
