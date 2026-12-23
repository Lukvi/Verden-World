# Rede viária de Verden

## Objetivo

Criar ligações legíveis entre as localidades já presentes no mapa, dando continuidade ao território fora dos núcleos urbanos. Os traçados são **adaptações de gameplay**: os livros e o mapa confirmam localidades e regiões, mas não definem o percurso exato destas estradas.

## Hierarquia

- **Estradas principais (7 blocos):** ligam capitais ao eixo comercial da Interseção dos Rios. Superfície predominantemente de cascalho, bordas de terra batida.
- **Estradas regionais (5 blocos):** conectam capitais às cidades e vilas próximas. Superfície de caminho de terra, com acostamento discreto.
- **Travessias fluviais:** nos trechos reconhecidos como rio, a via usa pedra para formar uma passagem baixa. Lagos e mar não são atravessados automaticamente.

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

## Regras de construção

1. O traçado usa curvas suaves entre coordenadas já existentes; não cria localidades nem altera suas posições.
2. A estrada substitui apenas a camada superficial do terreno, ficando nivelada à grama em vez de ser empilhada sobre ela.
3. Cada trecho acompanha a altura local do terreno, em vez de criar uma plataforma horizontal contínua.
4. A largura varia conforme a hierarquia; as rotas principais são mais largas que os ramais.
5. A geração é determinística e limitada ao chunk atual, sem exigir que a rota inteira seja construída de uma vez.
6. A rede deve ser revisada visualmente no jogo: a compilação verifica o código, mas não comprova que cada curva evita todos os acidentes geográficos.

## Próximas melhorias possíveis

- Pontes específicas para rios largos e vales profundos.
- Marcos de distância e pequenos postos de descanso em rotas longas.
- Ramais para pontos de interesse e fazendas, quando houver evidência cartográfica ou confirmação do cânone.
- Revisão de trechos que se aproximem demais de edifícios, encostas íngremes ou áreas alagadas.
