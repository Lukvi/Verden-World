# Acontecimentos no painel de Verden

## Interface única
A consulta de acontecimentos faz parte da tela inicial do painel aberto por `/verden`. Não foi criado um novo comando de consulta nem uma segunda interface. A tela recebe um snapshot do servidor pelo payload já usado pelo painel.

A página inicial exibe até dois anúncios da região da localidade mais próxima. Eventos ativos são destacados; os futuros mostram o dia de início. Quando não há anúncios, a tela informa isso sem inventar atividade.

## Persistência
As ocorrências ficam no `PersistentState` global do Overworld, junto ao progresso persistente já usado pelo mod. O limite é de 256 registros; IDs são únicos e a ordenação é determinística. Entradas inválidas são ignoradas individualmente no carregamento.

## Fronteira entre cânone e adaptação
Cada ocorrência declara a origem:
- `CANON_REFERENCE`: exige referência verificável aos livros, atlas ou outra fonte canônica.
- `GAMEPLAY_ADAPTATION`: conteúdo criado para o simulador, sem ser apresentado como fato literário.

O núcleo não gera eventos automaticamente. Não foram adicionados festivais, costumes, feiras ou acontecimentos regionais sem referência ou decisão explícita de design.

## Categorias
`COMMUNITY`, `TRADE`, `TRAVEL`, `DISCOVERY`, `WORLD_NOTICE` e `WEATHER` são categorias técnicas, não afirmações de que cada localidade pratica determinado costume.

## Limites desta entrega
O calendário já é persistente e a página inicial do painel mostra os anúncios regionais. Operadores já podem publicar avisos pela própria tela Início do painel; o servidor valida permissão, região, título, dia e duração. O bloco **Quadro de avisos de Verden** pode ser fabricado e colocado manualmente; ao interagir, abre o painel central. Quadros funcionais também são gerados nas áreas públicas já estruturadas de Flerin, Okse, Geerd, Hjam, Hejury, Hyjnottir e Porto de Jord. As posições exatas são adaptações de gameplay.

A publicação de um aviso cria prazos de entrega regional calculados pela distância entre localidades: caravanas mercantes em rotas terrestres e navios mercantes quando há ligação portuária/insular; viagens longas são atribuídas a viajantes. A agenda só mostra a notícia após a chegada prevista. Moradores podem repetir notícias que já alcançaram sua região. Essa circulação é uma simulação temporal persistente, ainda sem entidades de caravanas percorrendo fisicamente cada estrada. Essas funções deverão ser integradas ao mesmo painel e aos serviços existentes, sem multiplicar comandos.
