# Sequência integrada dos cinco pilares — Verden World

Este documento acompanha uma única linha de desenvolvimento para transformar os sistemas do mod em um mundo jogável integrado. A sequência é incremental: cada etapa deve compilar, ter verificações automatizadas e preservar os saves existentes.

## Princípios de implementação

- Não mesclar PRs automaticamente nem descartar trabalho de outras linhas.
- Flerin continua plenamente incluída; Amália, Tomás e Ivo são moradores de demonstração, não protagonistas exclusivos.
- A população virtual continua desacoplada das entidades carregadas; ativação por proximidade e sem forçar carregamento de chunks.
- Nunca sobrescrever construções do jogador para criar casas ou estruturas.
- Separar cânone confirmado dos livros/RPG de adaptações de gameplay.
- O painel `/verden` permanece a interface central; evitar uma coleção de comandos.
- Manter compatibilidade com saves antigos e limitar o custo de simulação por tick.

## Pilar 1 — Residências e vida doméstica

### Já existente
- Catálogo de 8.978 residentes virtuais nas localidades, incluindo 1.400 em Flerin.
- Lares determinísticos de três ou quatro pessoas e tarefas domésticas por ocupação.
- Rotina noturna que procura camas reais próximas ao endereço familiar e escolhe uma posição caminhável ao lado delas.
- Profissionais procuram estações de trabalho compatíveis com o ofício (forja, tear, bancada, forno, composteira, púlpito, caldeirão e outras estações vanilla) quando existem próximas ao setor de trabalho.
- Destinos de estação são armazenados em cache por fase, com validade curta; a busca tem raio limitado e não força carregamento de chunks.
- Busca de camas limitada a chunks já carregados; destino doméstico antigo permanece como fallback.

### Próximas entregas
- Parcelas residenciais reservadas e construção segura de casas por tipo de assentamento.
- Interiores com camas, armazenamento, cozinha, iluminação e estações de trabalho.
- Ocupação de camas por família e rotina de repouso; uso real dos cômodos e objetos.
- Proteção explícita contra substituição de construções do jogador e contra geração em terreno inadequado.

## Pilar 2 — Economia e comércio
- Primeira camada de produção e consumo diário baseada nos perfis virtuais de cada assentamento; estoque persistente por mercadoria/localidade. Taxas classificadas como adaptação de gameplay. Detalhes em `docs/ECONOMIA_REGIONAL_VIVA.md`.

### Já existente em linhas de desenvolvimento relacionadas
- Modelo de moeda Mønter, cotações e estoque regional.
- Mercado regional com compra/venda validadas no servidor.
- Variação de preço por estoque e acontecimentos regionais.

### Próximas entregas
- Consolidar esses sistemas na mesma linha de desenvolvimento sem regredir itens, receitas, progressão ou saves.
- Produção e consumo por ofício, inventários de oficina e reposição de balcões.
- Comerciantes com ponto de atendimento e mercadorias ligadas à região.
- Transporte de cargas com consequências no estoque de origem e destino.

## Pilar 3 — Sociedade e habitantes

### Já existente
- Perfis persistentes, escala demográfica virtual, ativação por proximidade e agendas de ofício.
- Catálogo de atividades profissionais e domésticas.
- Conversas, vínculos e rotinas dos residentes.

### Próximas entregas
- Relações familiares persistentes e laços entre moradores.
- Rotinas que usam casas, estações de trabalho, hospedarias, praças e lojas.
- Viajantes, guardas, trabalhadores portuários e comerciantes com papéis reconhecíveis.
- Diferenciação de rotinas por idade e contexto, sem materializar a população inteira de uma vez.

### Transporte — primeira integração
- Catálogo separa cavalos, carroças, carruagens, pequenos barcos à vela e navios mercantes conforme referências literárias.
- Carroceiros, mercadores e comerciantes podem conduzir carroças de carga puxadas por cavalos; mensageiros podem viajar montados.
- A ativação é local, limitada e não força carregamento de chunks. Os circuitos de deslocamento são adaptações de gameplay.
- Carruagens de passageiros, pequenos barcos à vela e navios mercantes agora têm entidades, modelos iniciais e ativação de NPCs perto do jogador; capitães/condutores vêm dos ofícios de Cocheiro, Barqueiro, Marinheiro e Capitão mercante. Circuitos locais são adaptações, não rotas canônicas. Detalhes em `docs/TRANSPORTES_E_VEICULOS.md`.

## Pilar 4 — Acontecimentos e exploração

### Já existente em linhas de desenvolvimento relacionadas
- Calendário, eventos regionais, notícias com tempo de viagem, rede de informação e exploração persistente.
- Encontros de estrada, fauna e atividades de descoberta em áreas do mundo.

### Próximas entregas
- Consolidar os serviços e a interface de eventos com o calendário e o mercado.
- Acontecimentos que alterem estoque, pedidos, rotas e comportamento dos habitantes.
- Feiras, festivais, caravanas, embarcações e encontros com consequências verificáveis.
- Descobertas e recompensas conectadas ao códice, aos livros e aos locais exploráveis.

## Pilar 5 — RPG e acabamento visual

### Já existente
- Ficha, Aura, habilidades equipáveis, páginas de conhecimento, armas, técnicas, esquiva, aparo e combate.
- Catálogo de itens medievais, equipamentos e habilidades ligados aos dados do RPG.
- Modelos e texturas iniciais; alguns elementos ainda usam recursos provisórios.

### Próximas entregas
- Consolidar progressão, custos, requisitos e execução das habilidades canônicas.
- Mais comportamentos e padrões de combate, inimigos e encontros com contrajogo.
- Animações e efeitos próprios para golpes, feitiços, armas e ações dos NPCs.
- Modelos, texturas, sons e interface finalizados, seguidos de inspeção visual no cliente.

## Critérios de conclusão

Um pilar não será marcado como concluído apenas por existir um catálogo ou uma descrição. Deve haver:
1. comportamento de servidor efetivamente executável;
2. persistência quando necessária e migração segura;
3. integração com os demais pilares;
4. verificações automatizadas e build do mod;
5. teste visual/funcional no cliente Minecraft quando depender de apresentação ou navegação.

## Estado desta sequência

- [x] Linha única de desenvolvimento criada a partir da entrega de lares.
- [x] Primeira integração da rotina doméstica com camas existentes.
- [x] Primeira integração das rotinas profissionais com estações de trabalho reais, com fallback e cache limitado.
- [ ] Consolidação da linha divergente de economia, eventos e mundo.
- [x] Primeira circulação local de NPCs em montarias e carroças de carga, com limite de proximidade e sem forçar chunks.
- [x] Entidades iniciais de carruagem de passageiros, barco à vela e navio mercante com tripulação NPC e circuitos locais limitados.
- [ ] Navegação marítima avançada, portos funcionais e viagens regionais integradas ao estoque.
- [ ] Casas físicas, interiores e vida doméstica completa.
- [ ] Economia de produção, estoque e comércio autônomo.
- [ ] Sociedade e NPCs com espaços e relações funcionais.
- [ ] Eventos e exploração com consequências entre sistemas.
- [ ] RPG, arte, áudio e validação visual completos.

Este roteiro não declara como concluídas funcionalidades que ainda não foram implementadas.
