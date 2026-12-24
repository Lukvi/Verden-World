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

O núcleo agora gera acontecimentos leves e raros de forma autônoma: em cada dia do mundo há uma chance de 1 em 5 de surgir uma ocorrência de gameplay numa localidade não pendente. As categorias possíveis são comunidade, comércio, viagem e descoberta. Esses textos são adaptações genéricas, não festivais, costumes ou fatos históricos canônicos. O dia processado fica persistido para impedir duplicatas após reinício. Ocorrências encerradas há mais de 28 dias são removidas junto de suas rotas de notícia, mantendo o armazenamento limitado.

## Categorias
`COMMUNITY`, `TRADE`, `TRAVEL`, `DISCOVERY`, `WORLD_NOTICE` e `WEATHER` são categorias técnicas, não afirmações de que cada localidade pratica determinado costume.

## Limites desta entrega
O calendário já é persistente e a página inicial do painel mostra os anúncios regionais. Operadores já podem publicar avisos pela própria tela Início do painel; o servidor valida permissão, região, título, dia e duração. O bloco **Quadro de avisos de Verden** pode ser fabricado e colocado manualmente; ao interagir, abre o painel central. Quadros funcionais também são gerados em dezesseis localidades: Flerin, Okse, Geerd, Hjam, Hejury, Hyjnottir, Porto de Jord, Jord, Nagdaar, Veroogh, Montainezz, Suttbahr, Verfaeg, Villaes, Rodi e Juttok. As posições exatas são adaptações de gameplay.

A publicação de um aviso cria prazos de entrega regional calculados pela distância entre localidades: caravanas mercantes em rotas terrestres e navios mercantes quando origem e destino possuem ligação portuária/insular; viagens longas são atribuídas a viajantes. A agenda só mostra a notícia após a chegada prevista e mantém o registro histórico mesmo depois do fim do acontecimento; entradas antigas são removidas pela retenção de 28 dias. Moradores podem repetir notícias que já alcançaram sua região. Essa circulação é uma simulação temporal persistente, ainda sem entidades de caravanas percorrendo fisicamente cada estrada. Essas funções deverão ser integradas ao mesmo painel e aos serviços existentes, sem multiplicar comandos.


### Economia e necessidades regionais
A aba Mundo apresenta nove mercadorias: trigo, pão, madeira, peixe, ensopado de viagem, cenoura, frango assado, couro e caixote. O estoque varia deterministicamente por região e dia; eventos locais de comércio, comunidade, viagem e clima alteram oferta e preço. Esses números são uma adaptação de gameplay, não valores econômicos estabelecidos no cânone. A aba Mundo permite comprar e vender uma unidade de cada bem diretamente no painel, distribuindo as nove cotações em duas páginas. A compra exige Mønters e estoque disponível; a venda exige o item no inventário. O preço de compra usa a cotação exibida e a venda paga uma unidade a menos (com mínimo de um Mønter), evitando arbitragem imediata. As transações são validadas no servidor, atualizam o inventário e alteram o estoque persistente daquela região até a virada do dia. A escassez provocada por compras encarece gradualmente o bem; o excedente de vendas reduz o preço. O estoque de cada região/dia é salvo no estado persistente do Overworld.

O formulário administrativo permite escolher entre comunidade, comércio, viagem, descoberta, clima e aviso geral. Eventos ativos também podem gerar um pedido comunitário temporário na aba Pedidos: comércio solicita madeira para cargas, eventos comunitários pedem pão, mau tempo mobiliza ajuda à colheita, viagens demandam provisões e descobertas podem pedir tochas. Os pedidos não têm prazo nem penalidade e só podem ser concluídos enquanto o acontecimento correspondente estiver ativo.

As rotinas de Amália, Tomás e Ivo reagem a acontecimentos ativos em Flerin: comércio, comunidade, viagem e descoberta os levam ao largo; mau tempo os recolhe em casa. Figurantes genéricos próximos a outras localidades também seguem uma agenda simples de atividade, convivência e pausa; eventos comunitários os aproximam de áreas públicas e eventos de clima interrompem o deslocamento. Horários e reações são adaptações de gameplay, sem atribuir profissão ou residência canônica.


### Atendimento físico nos mercados

Os mercados estruturados de Flerin, Veroogh e Jord recebem comerciantes genéricos de gameplay junto a três bancas por cidade. A geração é sob demanda: só ocorre perto de jogadores, em chunks já carregados, com validação de piso e espaço livre. Os comerciantes são persistentes e não recebem biografia, nome próprio ou hábitos apresentados como cânone.

Interagir com um comerciante abre diretamente a aba **Mundo** do painel `/verden`. A compra e a venda continuam usando o mesmo estoque regional, Mønters, preços e validação no servidor; não existe uma segunda tela nem um inventário paralelo de comerciante. A posição exata dos atendentes junto às bancas é adaptação de gameplay.

### Acontecimentos espontâneos — primeira camada

A cada virada de dia, o servidor processa no máximo uma tentativa de acontecimento espontâneo. Em média, a chance de 1/5 produz um evento, com duração de dois dias, associado a uma região de uma localidade válida. Os eventos podem gerar pedidos regionais já existentes e suas notícias percorrem os prazos da rede de circulação. Não alteram clima real, não criam entidades de caravanas e não afirmam fatos dos livros. A janela de retenção elimina eventos encerrados há mais de 28 dias e suas entregas; o marcador do último dia processado é persistente.


A escassez semanal de cenouras, frango assado, couro ou caixotes também pode gerar pedidos comunitários de reposição. Esses pedidos usam itens já fabricáveis/negociáveis, concedem Mønters e XP da habilidade relacionada e permanecem opcionais, sem prazo ou penalidade.

### Encontros físicos nas estradas

Os encontros com viajantes usam a malha determinística de estradas regionais já criada pelo worldgen. O ponto de surgimento precisa estar em terreno seguro, em chunk previamente carregado e no acostamento: entre 6 e 12 blocos do eixo da estrada. Isso evita materializar viajantes em clareiras aleatórias e mantém livre a faixa principal de passagem para carroças e outros viajantes.

O acampamento pequeno continua sendo ambientação temporária de gameplay; não estabelece postos, rotas históricas ou hábitos canônicos. A escolha da estrada reutiliza as ligações terrestres já calculadas pelo gerador e não cria nem carrega chunks adicionais. A proximidade é calculada pela distância ao segmento de estrada mais próximo.

A rotina dos viajantes e os diálogos permanecem conteúdo original de gameplay. A presença física deles não significa que uma caravana comercial completa já percorra a rede: carroças com física terrestre e comboios comerciais ainda são etapas futuras.

