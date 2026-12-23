# Paisagem e biomas — revisão visual global

## Princípio

A forma do continente, as coordenadas, as localidades, os rios, os lagos e as regiões vêm dos dados cartográficos do projeto. Esta revisão não reposiciona esses elementos: melhora a leitura visual do terreno e acrescenta detalhes naturais coerentes com os biomas registrados.

Espécies, densidades, forma das copas e frequência das formações são **adaptações de ambientação para Minecraft**, não afirmações sobre a flora canônica dos livros.

## Florestas e campos

- Brottus, Gron, Verlaaf, Morke e Kartoffel têm densidades e combinações de árvores diferentes.
- Morke recebe copas mais fechadas e vegetação de sub-bosque; Brottus mistura carvalhos e bétulas; Gron e Verlaaf usam mais bétulas; Kartoffel e as áreas frias usam coníferas.
- Campos e pradarias recebem mais grama e flores, sem virar uma floresta contínua.
- As paletas florais variam por bioma: pradarias e Brottus não repetem a mesma composição de Gron e Verlaaf.
- Sub-bosques úmidos de Morke, Gron, Brottus e pântanos podem receber pequenos agrupamentos de cogumelos, posicionados por células globais para não criar emendas entre chunks.
- Montanhas recebem afloramentos baixos de pedra; florestas podem ter agrupamentos muito mais raros de rocha coberta de musgo.
- A vegetação é determinística por coordenada: a mesma área mantém a mesma composição, inclusive nas bordas entre chunks.

## Pântanos e águas

- Pântanos recebem mais samambaias, musgo, orquídeas-azuis e árvores.
- Nadder, registrado como manguezal, recebe mangues e raízes aéreas em solo lodoso.
- Rios e margens podem receber cana-de-açúcar apenas quando há água adjacente.
- Lagos e áreas alagadas recebem vitórias-régias em baixa densidade.
- Fundos marinhos podem receber algas e ervas marinhas. A cobertura aquática é gerada separadamente da vegetação terrestre para preservar a consistência das verificações do terreno.

## Desertos e badlands

- Yettus recebe dunas de escala maior com deformação orgânica, reduzindo o padrão de ondulações paralelas repetitivas.
- Cactos e arbustos secos aparecem de forma espaçada, sem ocupar o platô das cidades.
- A região de badlands/mineração pode receber formações estratificadas de arenito e terracota, mantendo a paleta geológica do bioma.
- Dunas e desertos permanecem sem rochas aleatórias; os afloramentos são reservados a montanhas e florestas.

## Neve, montanhas e geleiras

- Campos nevados recebem manchas de neve; taigas frias combinam neve, vegetação rasteira e coníferas.
- As encostas mais baixas das montanhas podem receber pinheiros; a vegetação desaparece gradualmente nas altitudes mais elevadas.
- A área glacial de Koold recebe torres de gelo esparsas, usando gelo compactado e gelo azul.
- Encostas montanhosas recebem pequenos afloramentos irregulares de pedra, andesito e diorito; florestas podem receber raros agrupamentos baixos de rocha coberta de musgo.

## Localidades

- Os obeliscos de validação cartográfica deixam de aparecer por padrão. Podem ser reativados com `-Dverden.markers=true` quando forem úteis para depuração.
- Platôs de localidades continuam protegidos contra vegetação e formações naturais invasivas.
- Construções urbanas devem ser desenvolvidas por localidade, com referência documental. Não preencher o continente com cidades genéricas.

## Critérios de validação

1. A geração deve ser determinística entre chunks e entre sessões.
2. Plantas terrestres não podem nascer no mar, dentro da água ou fora da superfície.
3. Plantas aquáticas só podem substituir água ou ocupar a superfície da água.
4. Árvores e formações naturais não devem invadir platôs de cidades.
5. O relevo cartográfico e a posição das localidades não podem ser alterados por esta camada decorativa.
6. A inspeção visual dentro do Minecraft continua obrigatória: a compilação não substitui a avaliação de escala, densidade, silhueta e beleza.

## Estado

Esta é uma primeira passada ambiental global, não o acabamento final. A próxima rodada deve ser guiada por capturas reais do jogo e por comparação entre as regiões, ajustando densidades, escalas, transições e silhuetas sem alterar o cânone geográfico.
