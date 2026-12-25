# Paisagem e biomas — revisão visual global

## Princípio

A forma do continente, as coordenadas, as localidades, os rios, os lagos e as regiões vêm dos dados cartográficos do projeto. Esta revisão não reposiciona esses elementos: melhora a leitura visual do terreno e acrescenta detalhes naturais coerentes com os biomas registrados.

Espécies, densidades, forma das copas e frequência das formações são **adaptações de ambientação para Minecraft**, não afirmações sobre a flora canônica dos livros.

## Florestas e campos

- Brottus, Gron, Verlaaf, Morke e Kartoffel têm densidades e combinações de árvores diferentes.
- Morke recebe copas mais fechadas e vegetação de sub-bosque; Brottus mistura carvalhos e bétulas; Gron e Verlaaf usam mais bétulas; Kartoffel e as áreas frias usam coníferas.
- Campos e pradarias recebem mais grama e flores, sem virar uma floresta contínua. Pradarias e alguns trechos de Gron/Verlaaf também recebem manchas floridas irregulares, com paletas locais e distribuição determinística para evitar padrões repetidos ou emendas entre chunks.
- Taigas recebem pequenas manchas esparsas de arbustos de frutas vermelhas, dando variedade ao chão da floresta sem transformar o sub-bosque em uma plantação.
- As paletas florais variam por bioma: pradarias e Brottus não repetem a mesma composição de Gron e Verlaaf.
- Sub-bosques úmidos de Morke, Gron, Brottus e pântanos podem receber pequenos agrupamentos de cogumelos, posicionados por células globais para não criar emendas entre chunks.
- Montanhas recebem afloramentos baixos de pedra; florestas podem ter agrupamentos muito mais raros de rocha coberta de musgo.
- A vegetação é determinística por coordenada: a mesma área mantém a mesma composição, inclusive nas bordas entre chunks.

## Pântanos e águas

- Pântanos recebem mais samambaias, musgo, orquídeas-azuis e árvores.
- Nadder, registrado como manguezal, recebe mangues e raízes aéreas em solo lodoso.
- Rios e margens podem receber pequenos grupos de cana-de-açúcar em vez de hastes isoladas; cada planta precisa ter água realmente adjacente.
- Lagos e áreas alagadas recebem vitórias-régias em baixa densidade.
- Fundos marinhos podem receber algas e ervas marinhas. A cobertura aquática é gerada separadamente da vegetação terrestre para preservar a consistência das verificações do terreno.

## Desertos e badlands

- Yettus recebe dunas de escala maior com deformação orgânica, reduzindo o padrão de ondulações paralelas repetitivas.
- Cactos e arbustos secos aparecem de forma espaçada, sem ocupar o platô das cidades.
- A região de badlands/mineração pode receber formações estratificadas de arenito e terracota, mantendo a paleta geológica do bioma.
- Dunas e desertos permanecem sem rochas aleatórias; os afloramentos são reservados a montanhas e florestas.
- Praias arenosas podem receber pequenas manchas de cascalho, mantendo a maior parte da faixa costeira arenosa.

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
6. Manchas floridas precisam permanecer determinísticas e limitadas a terreno seco com cobertura de grama.
7. O sub-bosque recebe variações localizadas de solo (podzol, terra grossa, lama e musgo) conforme a classe de bioma. São manchas superficiais determinísticas; não alteram a altura nem o raster geográfico.
8. Pradarias, campos e algumas clareiras recebem manchas pequenas de pétalas cor-de-rosa. A distribuição é uma adaptação visual do worldgen, não uma afirmação sobre flora específica do cânone.
9. A vegetação submersa acompanha a profundidade: seagrass mais frequente em águas costeiras rasas e manchas esparsas em leitos de rios e lagos; kelp fica reservado às águas mais profundas.
10. A inspeção visual dentro do Minecraft continua obrigatória: a compilação não substitui a avaliação de escala, densidade, silhueta e beleza.

## Estado

Esta é uma primeira passada ambiental global, não o acabamento final. A próxima rodada deve ser guiada por capturas reais do jogo e por comparação entre as regiões, ajustando densidades, escalas, transições e silhuetas sem alterar o cânone geográfico.


## Localidades com base textual

- **Okse:** primeira composição de assentamento fora de Flerin. Usa casas simples de madeira, jardins floridos, vasos, ruas de paralelepípedos floridos e palmeiras costeiras, conforme a descrição do vilarejo no Prelúdio. O cais e a malha exata das ruas são adaptações de gameplay; a costa é procurada no terreno em vez de presumir um ponto cardeal.
- **Geerd:** vila fria e acolhedora com casas de pedra, telhados inclinados cobertos de neve, hospedaria com lareira e estrebaria. O Porco Dourado é uma hospedaria nomeada no Prelúdio; a planta do povoado é adaptação.
- **Nagdaar:** composição inicial com cidade baixa de casas de pedra, telhados escurecidos por musgo/fuligem e becos estreitos, contrastando com distrito rico de mansões e ruas mais cuidadas. Essa divisão é descrita no Prelúdio; a posição relativa dos bairros e o traçado são adaptações.
- **Verfaeg:** vilarejo desértico com construções de pedra escura, campo arenoso próximo à entrada, cerca delimitadora e praça central, conforme a descrição do Prelúdio. O arranjo dos lotes e a planta da praça são adaptações.
- **Porto de Jord:** composição inicial do porto da baía com cais robusto de madeira, pedra e lanternas, área de carga e quartel austero com pátio e bandeiras. Elementos descritos nas cenas do Prelúdio; posição e planta do conjunto são adaptações para o mapa.
- **Flerin:** arquitetura e distritos continuam baseados nas descrições do Prelúdio e no atlas. A malha de ruas e a distribuição precisa dos lotes permanecem adaptações.

**Regra de expansão:** uma localidade só recebe arquitetura específica quando existe descrição textual ou confirmação do autor. Onde há apenas nome, posição e categoria no atlas, preservar o terreno e marcar a arquitetura como pendente em vez de inventar um estilo.

## Relevo contínuo entre biomas

A amostragem de terreno agora suaviza a máscara montanhosa entre pixels cartográficos vizinhos. Cadeias de montanhas ganham volume gradualmente e perdem altura em direção a campos e florestas, evitando degraus abruptos na fronteira entre classes. Pântanos e manguezais preservam relevo baixo; desertos mantêm dunas e planícies continuam onduladas sem virar serras. A forma final ainda precisa de comparação com prévias e inspeção em jogo.
