# Lys — primeiro modelo 3D cinematográfico

Primeira entrega de arte 3D criada para GeckoLib 4 / Minecraft 1.21.1.

- `geo/cinematic/lys.geo.json`: geometria cúbica e rig articulado.
- `animations/cinematic/lys.animation.json`: seis clips de atuação.
- `textures/cinematic/lys/lys_base.png`: atlas RGBA 128×128.
- Direção visual: figura adulta, silhueta elegante, cabelo longo, olhos âmbar, traje branco e prateado com pérolas.

## Regra visual obrigatória: Minecraft

A personagem deve parecer um modelo 3D que pertence ao Minecraft, não uma pessoa realista importada para o jogo.

- Construção por volumes geométricos cúbicos e planos articulados, com silhueta legível à distância.
- Proporções estilizadas compatíveis com entidades de Minecraft; evitar anatomia hiper-realista, pele/poros realistas, fios individuais simulados ou materiais PBR fotográficos.
- Texturas pintadas em atlas, com leitura limpa no tamanho em que a entidade aparece no jogo. O acabamento pode ser detalhado, mas precisa continuar estilizado e coerente com o mundo.
- Cabelo, mangas, saia, diadema e joias são volumes/peças do modelo; movimento vem de ossos e animações GeckoLib, não de simulação realista.
- A cinematografia pode usar enquadramentos, movimentos de câmera, iluminação e composição elaborados sem mudar a linguagem visual Minecraft do personagem e dos cenários.

## Estado honesto

Este é um primeiro modelo de produção estilizado com volumes cúbicos refinados, materiais texturizados e rig articulado. É um asset 3D real, não uma imagem conceitual, mas ainda é um blockout detalhado e não o acabamento final. Próximas passagens: refinamento facial e das mãos dentro da linguagem Minecraft, roupas com silhueta mais clara, UVs dedicadas, arquivo-fonte editável, integração na cena e inspeção dentro do jogo.

A aparência é uma proposta original desta adaptação e não estabelece cânone dos livros. Não há voz, lip-sync fonético ou atuação facial avançada nesta entrega.

## Teste no Minecraft

Com o mod carregado em um mundo de teste e comandos habilitados, invoque o ator com:

```mcfunction
/summon verden_world:lys_cinematic ~ ~ ~
```

A entidade fica imóvel, invulnerável e sem IA. Ela inicia em idle; os métodos de atuação `playSpeaking()`, `playWelcome()`, `playExplanation()`, `playEmpathy()` e `playFarewell()` já disparam clips sincronizados pelo GeckoLib para clientes próximos. A entidade ainda é um ator de teste, não está posicionada automaticamente na cena da introdução.

## Lys — direção visual atualizada

- Inspiração estética: Iemanjá, reinterpretada como uma figura serena e acolhedora de fantasia, sem reproduzir literalmente uma representação religiosa específica.
- Paleta: branco, prata, pérola e reflexos discretos de azul-marinho/água; pele quente e cabelo longo escuro para contraste.
- Silhueta: cabelos longos e fluidos, diadema prateado, joias de pérola e pingente inspirado em concha; vestido branco em camadas com acabamento prateado.
- Geometria atualizada com diadema, pérolas, brincos, pingente e cabelo posterior mais longo.
- Textura repintada em paleta branca/prateada; idle ganhou movimento suave de cabelo e tecido, como uma brisa marítima.

A referência a Iemanjá é uma direção visual solicitada pelo autor para a personagem fictícia Lys. Não transforma Lys em divindade de Verden nem adiciona religião ao cânone dos livros.
