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
