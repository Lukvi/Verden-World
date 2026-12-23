# Sistema de acontecimentos do mundo

## Objetivo
Dar ao mundo acontecimentos locais que possam ser descobertos, ignorados ou acompanhados pelo jogador. O mundo não deve transformar o jogador no protagonista obrigatório nem inventar acontecimentos do cânone.

## Fronteira entre cânone e gameplay
Cada ocorrência declara sua origem:
- Referência canônica: exige referência verificável a livro, atlas ou material canônico.
- Adaptação de gameplay: conteúdo criado para dar dinâmica ao mundo, sem ser apresentado como fato literário.

O modelo não cria feiras, festivais, guerras, costumes ou feriados por conta própria. Até existir fonte ou decisão de design, o catálogo permanece vazio.

## Primeira entrega técnica
O núcleo Java independente de Minecraft contém:
- WorldEvent: identidade, título, descrição, região, categoria, origem, referência, dia inicial e duração.
- WorldEventCalendar: linha do tempo imutável, ordenada deterministicamente, com consultas por dia e região.
- Fases futuras, ativas ou encerradas.
- Intervalos semiabertos: o dia inicial conta; o dia final não.
- Validação de IDs duplicados, duração, datas e referências canônicas.
- Testes isolados executados pelo script de verificações do núcleo.

O calendário não inventa nem agenda conteúdo automaticamente. A camada Fabric conecta o modelo ao relógio do mundo e salva/restaura ocorrências no `PersistentState` global já usado pelo mod. O item Calendário mostra os anúncios da região mais próxima; `/verden eventos` consulta a mesma lista.

## Categorias técnicas
COMMUNITY (necessidade coletiva), TRADE (movimentação comercial), TRAVEL (circulação), DISCOVERY (descoberta), WORLD_NOTICE (aviso público) e WEATHER (ocorrência climática). As categorias não afirmam que uma região pratica determinado costume.

## Próximas integrações
1. Persistência no PersistentState do Overworld.
2. Gerador determinístico de ocorrências de gameplay com regras explícitas, sem datas ou costumes canônicos inventados.
3. Quadros de avisos nas localidades, com informações disponíveis apenas naquela região.
4. Notícias e rumores propagados por viajantes e comerciantes.
5. Efeitos econômicos locais conectados aos estoques e pedidos comunitários.
6. Participação opcional do jogador, sem falha ou penalidade por ignorar um evento.

## Limites atuais
Esta entrega já inclui persistência Fabric e consulta textual pelo comando e pelo item Calendário. Ainda não há quadros físicos, geração automática, integração com economia/recompensas ou validação visual em cliente Minecraft.
