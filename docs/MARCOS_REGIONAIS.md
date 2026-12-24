# Marcos regionais de Verden

A camada regional acrescenta estruturas físicas aos pontos do atlas que não são capitais ou cidades já cobertas por plantas próprias. As posições continuam ancoradas nos dados cartográficos existentes.

## Cobertura (41 pontos)
- **Povoados e instalações:** Juttok, Oerr, Suttbahr, Grandeza, Cambehy, Torre de Merlim e Minas de Yettus.
- **Portos e ilhas:** Maariz, Ost Sirener, Xasof, Barvyl, Lolity, Aslogy, Motry, Chronyth, Runes, Belins, Pilares de Maariz e Ilha Frajorn.
- **Fortificações e ruínas:** Karamarraw, Muros de Terror.
- **Florestas:** Brottus, Morke, Gron, Kartoffel e Verlaaf.
- **Pântanos:** Kapenge, Palusfor e Nadder.
- **Paisagens:** Deserto Yettus, Koold, Lagos Ged e Ois, Campos Malditos, Campos Sussurrantes, Campos Verderinos, cavernas Gelada, Órme, Fulys e Frajorn, e a cordilheira Andens Spids.

## Tipos de composição
Povoados menores recebem casas com interiores; portos recebem cais e armazéns; reservas recebem cabanas e passarelas; minas e cavernas recebem entradas reforçadas; florestas recebem acampamentos e trilhas; pântanos recebem passarelas elevadas; desertos recebem poços e acampamentos; lagos recebem píeres; campos recebem celeiros e moinhos; montanhas recebem mirantes; ilhas recebem faróis, ruínas ou estruturas específicas.

## Restrições de fidelidade
As estruturas são adaptações de gameplay para dar presença física aos pontos do mapa. Elas não afirmam novas organizações, personagens ou acontecimentos canônicos além do que os livros estabelecem. Os pontos e nomes vêm do atlas; a posição dos assentamentos existentes não é alterada.

## Validação
`RegionalLandmarkChecks` confirma que os 41 pontos estão presentes no atlas e que os povoados menores recebem construções. As prévias visuais incluem uma seleção representativa desses ambientes.

## Cobertura integral do atlas

A cobertura física é dividida entre 17 âncoras com estruturas próprias já existentes (capitais, cidades, Interseção dos Rios, Muzaloth e Templo Casthiel) e os 41 marcos regionais deste catálogo. O teste automatizado exige que a união corresponda aos **58/58 pontos** do atlas e que os 41 marcos regionais emitam pelo menos **400 colocações**; a inclusão futura de uma nova localidade exige também decidir sua cobertura arquitetônica.
