# Revisão visual e urbanística

Esta revisão responde aos testes no jogo que apontaram relevo excessivamente plano, áreas urbanas grandes demais, pavimentação elevada e casas dispersas.

## Princípios
- O relevo natural não deve ser nivelado por quilômetros para acomodar cidades.
- Núcleos urbanos recebem apenas uma área de implantação limitada; o terreno ao redor continua variado.
- Ruas e praças substituem o bloco superficial do terreno, em vez de serem colocadas uma camada acima dele.
- Moradias devem ter escala doméstica, interiores úteis e telhados completos.
- Ruas devem conectar quarteirões e pontos de interesse, não atravessar lotes aleatoriamente.
- Elementos não confirmados nos livros/atlas são adaptações de gameplay, nunca novos fatos canônicos.

## Alterações desta passagem
- Capitais: raio de nivelamento reduzido de 520 m para 220 m, com transição de 160 m.
- Interseção dos Rios: lago reduzido para 560 x 420 m, centrado na confluência.
- Nagdaar: cidade baixa reorganizada em núcleo compacto; moradias menores; distrito rico reduzido a quatro mansões; becos alinhados entre as fileiras. A muralha externa de pedra e ameias foi preservada.
- Geerd: casas, hospedaria, lojas e estrebaria reduzidas e aproximadas.
- Hyjnottir: número de casas reduzido e agrupado em bairros menores, com vias conectadas ao mercado.
- Hejury: moradias reduzidas e reagrupadas em torno do largo.
- Hjam: núcleo residencial reduzido e reordenado em torno do mercado.
- Verfaeg: perímetro e praça reduzidos, com expansão residencial menor.
- Okse: lotes residenciais e armazéns aproximados do núcleo comercial; o cais ainda pode alcançar a água.
- Pavimentações de ruas e praças em várias localidades ajustadas para ficar ao nível da superfície. Cais e pisos elevados de edifícios continuam elevados intencionalmente.

## Relevo
A camada regional combina frequências continentais, colinas locais e campos de cristas. Pântanos permanecem baixos; planícies e pradarias recebem ondulação moderada; florestas e regiões frias recebem colinas mais marcadas; desertos mantêm dunas; áreas montanhosas preservam cristas fortes.

## Validação
- O núcleo de cada capital é testado em área pequena, sem exigir um platô plano de vários quilômetros.
- O teste de árvores em Jord verifica apenas o núcleo urbano, permitindo vegetação natural fora dele.
- A Interseção dos Rios é testada como lago e quanto à sua margem compacta.
- O script de verificações compila todas as classes de estruturas de assentamentos.

## Ainda precisa de inspeção no jogo
A geração procedural não pode ser considerada visualmente aprovada apenas por passar nos testes. É necessário criar um mundo novo e conferir continuidade das estradas em encostas, encaixe das fundações, telhados/fundações entre chunks, proporção dos bairros, margens do lago e diversidade de relevo em viagens longas.

Nenhuma arquitetura, costume ou distribuição urbana sem fonte foi promovida a cânone por esta revisão.

## Infraestrutura global e interiores

- A malha viária curvada conecta quinze pares de localidades; as ligações já cobertas deixam de receber uma segunda estrada reta sobreposta.
- Placas direcionais, abrigos, pontes e propriedades rurais dão escala ao espaço entre cidades.
- Moradias e edifícios de serviço recebem mobiliário interno determinístico: camas completas, armazenamento, mesas, bancos, estações de trabalho, estantes e iluminação.
- A Interseção dos Rios, Muzaloth e o entorno do Templo Casthiel recebem estruturas dedicadas.
- Pré-visualizações superiores da implantação são produzidas no CI como artefato separado; ainda não substituem teste dentro do Minecraft.

## Correções da rodada de teste — 24/12/2026

- Os dados-fonte e o arquivo de localidades embarcado foram alinhados. Os platôs agora usam raios menores: capitais 200/140, Montainezz 190/120, vilas 30/130, portos 40/150 e cidades/fortalezas especiais com valores próprios (valores do mapa-fonte, aplicados à escala global de 0,75). O primeiro valor é o núcleo nivelado; o segundo é a transição para o relevo natural.
- Nagdaar: ruas reposicionadas nos intervalos entre lotes, com vielas mais largas; variação de implantação aumentada; casas populares e mansões recebem telhados inclinados e chaminés; a torre de menagem ganhou cobertura e mobiliário.
- Montainezz: três bairros residenciais compactos foram adicionados, com ruas internas, ligações às vias principais, iluminação e uma taverna de montanha; as casas recebem telhados e interiores; bosques de cerejeiras usam troncos/folhas vanilla e pétalas em solo compatível. A neve do núcleo urbano foi quebrada por manchas de pedra, cascalho e terra compactada, mantendo o entorno frio.
- Jord: ruas foram deslocadas para os intervalos entre os lotes; o Castelo do Crepúsculo recebeu um pequeno platô próprio e um paço interno com salão, biblioteca, aposentos, cozinha, arsenal e telhado.
- Veroogh: o palácio recebeu divisórias, cômodos funcionais, mobiliário, entrada e cobertura, preservando as torres como marcos acima do telhado.
- Flerin e Villaes: interiores residenciais passaram a incorporar também peças de Handcrafted e Another Furniture.
- Castelos, pátios e pisos podem substituir flores, neve e vegetação rasteira, sem sobrepor blocos sólidos nem água.
- O sistema de residentes agora procura o piso térreo a partir da superfície geográfica, inclusive em casas; rotinas e bancos públicos usam a mesma referência, evitando o topo de telhados e muralhas. O limite foi ampliado para 16 moradores em vilas, 24 em Montainezz e 32 em capitais, com pequenos lotes de surgimento por ciclo.

Estas alterações ainda exigem validação visual em mundo novo. A aprovação das verificações automáticas não substitui conferir a geração real, o desempenho e a navegação dos NPCs no Minecraft.
- Nagdaar: as ruas principais agora são desenhadas antes dos lotes, evitando que o piso viário atravesse as casas. O distrito popular mantém vielas estreitas, a taverna tem salão/cozinha, e as mansões passam pela limpeza de interior antes de receber camas, assentos, estantes e armários.
- Jord: ruas são desenhadas antes do castelo; o pátio e o paço do Castelo do Crepúsculo limpam vegetação interna antes de receber divisórias e mobiliário. As residências também limpam folhas/plantas antes da mobília.
- Casas de Geerd, Hejury, Hjam, Hyjnottir, Okse, Rodi e Verfaeg: a geração agora limpa o volume interno antes de mobiliar, evitando árvores e plantas dentro dos cômodos. As casas de Jord e Veroogh recebem o mesmo tratamento.
- Interiores residenciais: o layout compartilhado foi refeito para casas pequenas 7×7 e maiores, separando cama, baú, mesa, assento, estação doméstica, prateleira e gaveteiro; os móveis de Handcrafted e Another Furniture deixam de disputar as mesmas posições.
- Verificação automatizada ampliada: SettlementInteriorChecks agora renderiza plantas reais de Nagdaar, Jord, Veroogh e Montainezz e contabiliza peças de mobiliário dos mods, exigindo pelo menos 200 colocações únicas nas plantas dessas cidades.
- Nagdaar: as casas populares agora variam entre quatro alvenarias, três acabamentos de janela, quatro tipos de porta e quatro paletas de telhado inclinado; chaminés mudam de canto e fachadas recebem pequenos alpendres. O distrito rico mantém mansões com interiores limpos.
- Jord: as cinco torres do Castelo do Crepúsculo receberam pisos internos em vários níveis, escadas, iluminação e armazenamento de guarnição; o paço central mantém salão, biblioteca, alojamento, cozinha e arsenal.
- Veroogh: as casas residenciais trocaram lajes planas por telhados completos de duas águas em quartzito, com beirais e frontões; o palácio continua com suas alas e salas mobiliadas.
- Villaes: as seis cabanas agora limpam árvores/folhagens internas antes de colocar cama, baú, mesa, gavetas, prateleiras, cadeiras e iluminação dos mods.
- Jord: os lotes residenciais agora alternam o recuo entre fileiras e variam mais a largura, profundidade e altura das casas, mantendo a malha de becos entre as fachadas.
- Veroogh: os quarteirões foram escalonados em fileiras alternadas, com lotes de tamanhos e alturas diferentes e dois pátios públicos de bairro; uma praça recebe fonte murada com água contida e a outra um jardim formal.
- Ruas: a malha genérica foi retirada das quatro capitais e de Montainezz, que já têm ruas próprias desenhadas entre os lotes. As rotas inter-regionais e regionais agora terminam antes dos bairros externos, em vez de atravessar fachadas e calçadas.
- Nagdaar: os becos dos quarteirões populares são pavimentados antes das casas, com os lotes levemente escalonados; a rua vertical da cidade baixa foi alinhada aos intervalos reais entre fachadas.
