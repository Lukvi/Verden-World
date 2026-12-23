# Visão e roteiro de desenvolvimento

## Objetivo do projeto

Verden-World deve evoluir de um mapa de Verden para um mundo jogável e persistente dentro do Minecraft (Fabric 1.21.1). O mapa é a fundação, não o produto inteiro.

A experiência pretendida combina exploração livre com simulação de vida e sociedade. O mundo deve continuar funcionando sem depender da presença do jogador: habitantes têm suas próprias vidas, atividades e relações; localidades possuem dinâmica econômica; acontecimentos podem ocorrer mesmo quando o jogador não participa.

## Princípios que não devem ser perdidos

- **Fidelidade ao cânone:** nomes, itens, povos, criaturas, localidades, instituições e acontecimentos dos livros devem vir de material canônico verificável. Não inventar fatos de lore para preencher lacunas.
- **Separar cânone de expansão de gameplay:** sistemas necessários para o jogo podem ser criados, mas não devem ser apresentados como fatos dos livros. Registrar claramente o que é cânone e o que é uma adaptação mecânica.
- **Jogador livre:** o personagem é criado pelo jogador, que escolhe nome e aparência. Não começa com profissão, riqueza, propriedade, origem ou história predeterminadas.
- **Mundo independente:** o jogador não é o protagonista obrigatório da história de Verden. Os acontecimentos do mundo não devem esperar por ele.
- **Progressão orgânica:** profissões, moradia, comércio, relações e participação social devem ser possibilidades, não obrigações impostas por uma campanha linear.
- **Coerência geográfica:** preservar coordenadas, regiões, distâncias e posições das localidades já estabelecidas. Não criar cidades ou estruturas em locais incompatíveis com as fontes.
- **Desempenho e persistência:** simular apenas o necessário, salvar estados importantes e evitar recalcular ou carregar o continente inteiro.

## Estado atual

A fundação geográfica inclui terreno determinístico, relevo, água, biomas e cadastro de localidades. A revisão visual global acrescenta vegetação mais densa e variada, manguezais, vegetação aquática, dunas deformadas, formações de badlands e torres de gelo. Os marcadores de localidades são opcionais e ficam ocultos por padrão. Flerin recebe uma primeira composição dos cinco distritos, jardins do recinto real, zigurate, Câmara e núcleo religioso. A arquitetura e a paisagem ainda são experimentais e precisam de validação visual no cliente Minecraft. O calendário conta dias pelo tempo total do mundo e usa meses mecânicos de 28 dias; nomes dos meses e duração do ano continuam indefinidos até confirmação canônica.

## Sistemas previstos

### 1. Personagem e persistência
- Criação livre de nome e aparência.
- Início em Flerin, sem dinheiro, profissão ou propriedade.
- Calendário do mundo baseado no tempo total salvo pelo Minecraft; meses mecânicos de 28 dias, sem atribuir nomes ou duração de ano não confirmados. Comando atual: `/verden calendario`; o item **Calendário de Verden** também consulta a data e o horário ao ser usado. O item está disponível na aba Ferramentas do Criativo e pode ser obtido com `/give @p verden_world:calendar`.
- Dados persistentes próprios do jogador e do mundo, preparados para futuras relações, inventário, moradia e ocupações.
- Não impor uma origem ou biografia que o jogador não escolheu.

### 2. Habitantes e sociedade
- Habitantes com identidade, rotina, necessidades e ocupações.
- Casas e locais de trabalho associados a habitantes.
- Relações sociais e circulação entre localidades.
- População e atividades que existam independentemente do jogador.
- Simulação escalável: habitantes distantes podem usar atualizações simplificadas, sem precisar manter todos os NPCs ativos como entidades.
- **Base técnica iniciada:** `DailyRoutine` representa agendas diárias por intervalos de minutos, com atividade e destino opcionais. O modelo valida sobreposições, mantém os segmentos imutáveis e consulta horários por busca binária. Ele não atribui horários, profissões ou costumes a nenhum povo/NPC; cada perfil futuro deverá receber sua própria agenda com base no cânone ou em decisões de gameplay documentadas.
- **Cadastro de população iniciado:** `InhabitantProfile` guarda uma identidade técnica explícita, nome de exibição, referências opcionais de residência/trabalho e uma agenda. `PopulationDirectory` mantém um catálogo imutável, com consultas por ID, residência e local de trabalho. O catálogo ainda é uma estrutura em memória: a integração com os dados persistentes do mundo e a simulação temporal offline são etapas seguintes. Nenhum habitante é criado automaticamente e nenhum perfil canônico foi inventado.
- **Projeção temporal iniciada:** `PopulationSimulation` calcula, a partir do relógio do Minecraft, a atividade e a localidade prevista de cada perfil cadastrado. A projeção pode abranger toda a população ou apenas residentes de uma localidade, sem criar/carregar entidades. Atividades sem destino explícito só usam residência/trabalho quando a própria atividade é `HOME`/`WORK`; lacunas continuam indefinidas. Isso ainda não move NPCs, persiste população nem simula o tempo offline.

### 3. Profissões e economia
- Profissões acessíveis por escolha e progressão do jogador.
- Produção, compra, venda, estoques e circulação de mercadorias.
- Dinheiro e preços ligados à economia das localidades.
- Comércio e serviços operados também por habitantes.
- Não presumir que o jogador precisa trabalhar para progredir.

### 4. Itens, equipamentos e conteúdo dos livros
- Catalogar itens, materiais, equipamentos, artefatos e objetos nomeados que realmente aparecem nas fontes de Verden.
- Registrar origem canônica, descrição e referência antes de implementar cada conteúdo.
- Adaptar efeitos e receitas para Minecraft sem alterar a identidade do objeto.
- Novos itens puramente mecânicos devem ser identificados como conteúdo de gameplay, não como cânone literário.

### 5. Localidades, construções e viagens
- Construir as localidades a partir das referências disponíveis, respeitando o mapa.
- Dar função às casas, lojas, oficinas, hospedarias e demais espaços quando houver base canônica ou decisão de design documentada.
- Viagens, caminhos, transporte e circulação de pessoas entre regiões.
- Evitar preencher o continente com cidades genéricas só para ocupar espaço.

### 6. Acontecimentos e informação
- Eventos do mundo e acontecimentos canônicos tratados como estados ou ocorrências do mundo, não como uma sequência obrigatória de missões. A primeira camada autônoma gera eventos genéricos raros por região, identificados como adaptações de gameplay; ainda faltam consequências ambientais e participação autônoma de NPCs.
- Notícias, avisos, rumores e informações que circulem entre habitantes e localidades.
- O jogador pode descobrir, ignorar ou participar dos acontecimentos sem ser necessário para que eles existam.

## Ordem de implementação

A prioridade imediata foi ajustada para que o desenvolvimento produza mudanças visíveis e testáveis dentro do Minecraft:

1. **Concluir a paisagem natural global:** comparar florestas, campos, pântanos, manguezais, desertos, badlands, montanhas, geleiras, rios e costas; ajustar densidades e transições com capturas do jogo.
2. **Concluir Flerin:** validar a planta dos cinco distritos, melhorar fachadas, telhados, ruas, jardins, muralhas, marcos e interiores com base nos livros.
3. **Validar a experiência em jogo:** conferir escala, acessos, leitura visual, desempenho, colisões e estabilidade em mundo novo.
4. **Expandir a identidade visual:** construir outras localidades por etapas, sempre com referências canônicas e sem copiar uma mesma planta para todas.
5. **Adicionar conteúdo de vida:** interiores utilizáveis, lojas, oficinas, escolas, igrejas e demais espaços com função documentada.
6. **Implementar habitantes e sociedade:** identidade, residência, rotina, relações e simulação distante.
7. **Implementar vida econômica:** profissões, estoques, comércio, serviços e dinheiro.
8. **Adicionar itens, criaturas e equipamentos canônicos**, adaptando-os para Minecraft sem perder sua identidade.
9. **Polir a experiência:** interface, feedback, acessibilidade, balanceamento e desempenho.

A ordem pode mudar conforme os testes em jogo revelarem problemas, mas cada etapa deve entregar algo visível ou utilizável.

## Desenvolvimento equilibrado por cobertura

O projeto não deve aprofundar indefinidamente uma única categoria enquanto outras continuam sem funcionalidades básicas. O mapa `docs/MAPA_DE_COBERTURA.md` registra a cobertura atual por área, as lacunas e a próxima entrega pequena recomendada.

O desenvolvimento passa a usar ciclos curtos e alternados:
1. Escolher uma lacuna importante numa área pouco coberta.
2. Conferir as fontes canônicas e o código existente.
3. Implementar uma melhoria pequena, funcional e testável.
4. Atualizar o mapa de cobertura e a auditoria de fidelidade.
5. Alternar de área no ciclo seguinte, evitando polimento repetitivo enquanto houver lacunas básicas em outras partes.

A ordem geral continua abrangendo habitantes, natureza, construções, exploração, acontecimentos, sociedade, magia, itens e vida cotidiana. A prioridade de cada ciclo será decidida pela matriz de cobertura, não por acumular mais ideias dentro do sistema que já está mais desenvolvido. Correções de bugs, segurança, desempenho e dependências técnicas podem interromper o ciclo quando necessário.

**Próxima alternância recomendada:** sair de Habitantes e trabalhar em Natureza e ecossistemas, com um comportamento animal simples e verificável. Depois, avançar para exploração/estradas, vida cotidiana/interiores e sociedade/segurança. Essa sequência é uma recomendação de trabalho, não uma afirmação de cânone.

## Critério de qualidade

Cada etapa deve resultar em algo funcional e testável. É preferível um conjunto pequeno de habitantes com rotinas consistentes e persistentes a centenas de NPCs decorativos. Da mesma forma, é preferível implementar poucos itens com identidade e comportamento corretos a despejar conteúdo sem ligação com os livros.

Toda mudança que afete geografia ou cânone deve ser conferida contra as fontes do projeto antes de ser considerada concluída.
