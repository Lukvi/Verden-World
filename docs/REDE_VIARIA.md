# Rede viária de Verden

## Objetivo

Criar ligações legíveis entre as localidades já presentes no mapa, dando continuidade ao território fora dos núcleos urbanos. Os traçados são **adaptações de gameplay**: os livros e o mapa confirmam localidades e regiões, mas não definem o percurso exato destas estradas.

## Hierarquia

- **Estradas principais (7 blocos):** ligam capitais ao eixo comercial da Interseção dos Rios. Superfície predominantemente de cascalho, bordas de terra batida.
- **Estradas regionais (5 blocos):** conectam capitais às cidades e vilas próximas. Superfície de caminho de terra, com acostamento discreto.
- **Travessias fluviais:** nos trechos reconhecidos como rio, a via usa um tabuleiro de pedra, guarda-corpos laterais e pilares espaçados até o leito. Lagos e mar não são atravessados automaticamente.

## Ligações implementadas

| Região | Ligação | Classe |
|---|---|---|
| Centro/Norte | Veroogh — Interseção dos Rios | Principal |
| Centro/Oeste | Nagdaar — Interseção dos Rios | Principal |
| Centro/Sul | Jord — Interseção dos Rios | Principal |
| Centro/Leste | Flerin — Interseção dos Rios | Principal |
| Norte | Veroogh — Montainezz | Regional |
| Norte | Veroogh — Geerd | Regional |
| Oeste | Nagdaar — Hejury | Regional |
| Oeste | Nagdaar — Hyjnottir | Regional |
| Sul | Jord — Okse | Regional |
| Leste | Flerin — Verfaeg | Regional |
| Leste | Verfaeg — Villaes | Regional |
| Leste/Sul | Flerin — Rodi | Regional |
| Leste/Sul | Rodi — Hjam | Regional |
| Centro-Norte | Veroogh — Suttbahr | Regional |
| Centro-Leste | Suttbahr — Flerin | Regional |

## Pontes rodoviárias

Nas travessias reconhecidas como rio, o caminho deixa de ser apenas uma faixa de pedra: o tabuleiro fica acima da água, recebe guarda-corpos de alvenaria nas laterais e pilares de pedra espaçados descem até o leito. A estrutura acompanha o traçado da estrada e é gerada por chunk, sem precisar construir a ponte inteira de uma só vez. A largura e o tipo de rio ainda precisam de inspeção visual em jogo para calibrar vãos e apoios.

## Placas direcionais

As estradas recebem conjuntos de sinalização em intervalos regulares: dois nas rotas principais longas e um nos ramais regionais longos. Cada conjunto fica fora do leito da estrada, usa poste de madeira escura, base de pedra, iluminação e painéis com acabamento que varia conforme a região de destino (arenito/terracota para Flerin, pedra clara para Veroogh, pedra escura para Nagdaar e prismarina para a faixa costeira de Jord/Okse).

Os painéis incluem placas vanilla de madeira editáveis pelo jogador. Assim, o desenho e a orientação já aparecem no mundo, mas o texto pode ser personalizado dentro do próprio Minecraft — nomes de destinos, distâncias, avisos ou referências locais. A sinalização é posicionada pelo eixo tangente da estrada, com os dois sentidos opostos, e não por uma orientação fixa do mapa. A distribuição é determinística e respeita os limites de chunk.

O acabamento regional é uma escolha visual de gameplay, não uma afirmação de que esses materiais são usados oficialmente por cada governo.

## Pontos de descanso

Nas quatro estradas principais, o gerador tenta posicionar dois pequenos abrigos em clareiras de terreno estável, afastados da faixa de circulação. Cada abrigo tem piso de terra batida, cobertura aberta de madeira, bancos, barril e iluminação. O abrigo só é criado quando o local não está em água e a variação de altura é pequena. São estruturas de gameplay, não hospedarias ou construções canônicas.

## Regras de construção

1. O traçado usa curvas suaves entre coordenadas já existentes; não cria localidades nem altera suas posições.
2. A estrada substitui apenas a camada superficial do terreno, ficando nivelada à grama em vez de ser empilhada sobre ela.
3. Cada trecho acompanha a altura local do terreno, em vez de criar uma plataforma horizontal contínua.
4. O corredor limpa vegetação baixa e troncos na faixa de passagem para evitar estradas escondidas sob árvores.
5. A amostragem do traçado é mais densa para reduzir falhas entre blocos e manter a faixa contínua.
6. A largura varia conforme a hierarquia; as rotas principais são mais largas que os ramais.
7. A geração é determinística e limitada ao chunk atual, sem exigir que a rota inteira seja construída de uma vez.
8. As prévias arquitetônicas agora incluem as estradas, abrigos, a Interseção dos Rios, Muzaloth e o entorno do Templo Casthiel.
9. A rede deve ser revisada visualmente no jogo: a compilação verifica o código, mas não comprova que cada curva evita todos os acidentes geográficos.

## Paisagem rural junto às estradas

Nas quatro rotas principais, o gerador tenta posicionar pequenas parcelas agrícolas em campos planos, afastadas dos núcleos urbanos e de água. Cada parcela tem canteiros de trigo e cenoura, faixa de circulação, cercas, composteira, barril e iluminação discreta. A colocação depende da classe de terreno e da estabilidade local; em encostas, florestas densas, áreas alagadas ou perto de localidades, a parcela é omitida. São composições rurais de gameplay, não fazendas nomeadas ou propriedades estabelecidas no cânone.

## Próximas melhorias possíveis

- Pontes especiais para rios muito largos e vales profundos, com vãos e pilares adaptados à largura real.
- Marcos de distância com números e nomes derivados de distâncias verificadas.
- Pequenos pontos de comércio e viajantes com rotinas persistentes.
- Revisão visual no jogo de trechos que se aproximem demais de edifícios, encostas íngremes ou áreas alagadas.
