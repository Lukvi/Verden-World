# Mapa de cobertura — Verden-World

Atualizado em 2026-12-23. Este documento mede a amplitude do mod, não a qualidade final de cada sistema. A classificação considera o código e a documentação da branch `feature/verden-panel-events`; não substitui testes dentro do Minecraft.

## Legenda

- **Base presente** — já existe uma implementação utilizável ou uma fundação técnica concreta.
- **Parcial** — há uma primeira funcionalidade, mas falta uma parte importante para entregar a experiência pretendida.
- **Inicial** — há protótipo, conteúdo isolado ou documentação, ainda sem sistema jogável abrangente.
- **Pendente** — não há implementação funcional suficiente para considerar a área coberta.
- **Validação pendente** — o código existe, mas precisa ser observado e testado no cliente Minecraft.

## Visão geral

| Área | Cobertura atual | Estado | Principal lacuna |
|---|---|---|---|
| Geografia e mundo | Terreno determinístico, biomas, rios, lagos e 58 localidades | Base presente; validação pendente | Inspeção visual, transições, escala e correções cartográficas |
| Habitantes e relações | Moradores nomeados e genéricos, viajantes, conversas, afinidade, ajuda, rotinas e gestos visíveis de trabalho/convívio | Parcial | Atividades variadas ligadas a objetos, persistência/simulação distante |
| Natureza e ecossistemas | Vegetação por bioma, fauna vanilla regional limitada e validação de superfícies seguras para animais e habitantes | Parcial | Comportamentos animais mais variados, interação com o ambiente e conferência da fauna canônica |
| Construções e localidades | Composições iniciais de várias cidades e vilas, além de alguns espaços públicos | Parcial; validação pendente | Interiores funcionais, serviços e inspeção visual de cada localidade |
| Exploração e viagens | Atlas, bússola, viajantes, acampamento e placa direcional editável | Parcial | Malha local de ruas presente; faltam estradas inter-regionais, distribuição automática de placas, transporte e circulação física entre regiões |
| Acontecimentos e missões | Calendário, avisos regionais, notícias em trânsito, pedidos comunitários e eventos espontâneos raros com sorteio regional equilibrado e maior chance de viajantes em eventos de viagem | Parcial | Mais consequências jogáveis, participação de NPCs e variedade de atividades |
| Sociedade e segurança | Relações individuais, reputação regional, patrulha de Nagdaar com rota curta e alerta local contra hostis/licantropos | Parcial | Leis, facções, conflitos sistêmicos e segurança em outras localidades |
| Magia e conhecimento | Referências de RPG no painel e algumas criaturas/efeitos especiais | Inicial | Sistema mágico jogável, aprendizado, fontes, custos e conteúdo fiel às obras |
| Itens e equipamentos | Mønter, calendário, bússola com região, quadro, antídoto, placa editável e ensopado consumível/comercializável com duas receitas | Parcial | Catálogo canônico, texturas próprias e variedade de equipamentos |
| Moradia e vida cotidiana | Casas geradas, rotinas iniciais, ajuda alimentar aos habitantes, habilidades cozy e pedidos, progressão por coleta/colheita/mineração/madeira/cuidado animal e primeiro contato social | Inicial | Comprar/alugar/construir moradia, mobiliar, cozinhar e atividades cotidianas |
| Interface e progressão | Painel `/verden`, códice de classes, ficha editável validada pelo servidor, perícias, HP-base e progressão por atividades | Parcial | Integrar atributos, nível, equipamento, combate e missões ao personagem |

## Diagnóstico por área

### 1. Geografia e mundo — base presente

**Já existe:** gerador próprio, relevo, biomas, hidrografia, localidades posicionadas, geração determinística e ferramentas de inspeção cartográfica.

**Falta:** validar no cliente Minecraft a escala, as transições, a leitura das regiões e a qualidade visual. Algumas posições e rios continuam explicitamente pendentes ou hipotéticos.

**Próxima entrega pequena:** roteiro de inspeção por região, com capturas e registro de problemas sem alterar coordenadas canônicas por conveniência.

### 2. Habitantes e relações — parcial

**Já existe:** Amália, Tomás e Ivo como perfis nomeados iniciais de gameplay em Flerin; Lina como NPC original de gameplay junto à taverna de Villaes; população genérica gradual em outras localidades; conversas contextuais; afinidade; marcos de diálogo; ajuda com alimentos variados; atenção social entre habitantes; viajantes genéricos; progressão de habilidades por atividades e cuidado de animais; rotinas iniciais em Flerin. Os figurantes genéricos não são apenas esses três: surgem quando o jogador se aproxima de uma localidade, com limite atual de dez habitantes por localidade. Os figurantes agora recebem quatro estilos de conversa (acolhedor, discreto, curioso e cauteloso), escolhidos de forma estável por localidade e ordem de surgimento. Esses estilos não criam nomes, profissões ou histórias.

**Já foi acrescentado:** ao chegar ao destino previsto na agenda, um morador em atividade de trabalho pode executar um gesto de mão; em período social, pode voltar a atenção para outro habitante próximo. Isso comunica visualmente a atividade sem conceder itens, inventário, profissão nova ou conhecimento. Eventos de clima levam os moradores para casa; eventos comunitários/comerciais direcionam a rotina à praça. Horários, pontos e gestos continuam sendo adaptações de gameplay, não cânone dos livros.

**Já foi acrescentado:** dezenove bancas físicas atendidas por comerciantes genéricos: seis em Flerin, cinco em Veroogh, cinco em Jord e três em Villaes. Eles surgem apenas perto de jogadores, não forçam carregamento de chunks e abrem a aba Mundo do painel central para usar o estoque e as transações regionais existentes. São papéis de gameplay, sem biografias ou costumes canônicos. Os habitantes usam agora geometria humanoide cúbica própria (`VerdenResidentModel`), sem `PlayerEntityModel` como aparência final; cada perfil seleciona sua textura PNG. O mercador possui skin pixel art 64×64 dedicada, e o renderer não usa fallback de aparência vanilla.

**Falta:** mais perfis nomeados originais em outras localidades (sem confundi-los com personagens dos livros), aparências realmente variadas para os figurantes, mais interações reais com objetos/estabelecimentos, aparência individual para Lina, variedade maior de ações e simulação simplificada fora de alcance.

**Próxima entrega pequena:** dar aparência individual a Lina e ampliar interações reais com objetos já presentes, sem atribuir profissões ou costumes canônicos sem fonte.

### 3. Natureza e ecossistemas — parcial

**Já existe:** vegetação determinística por bioma, cobertura de solo, formações naturais, plantas aquáticas e população limitada de animais vanilla. Coelhos, cabras, porcos, galinhas e ovelhas podem surgir ocasionalmente em pares, com verificação de bioma, espaço seguro, chunks carregados e teto local.

**Falta:** comportamentos animais mais variados, interação simples com o ambiente e revisão das espécies contra as descrições canônicas disponíveis.

**Próxima entrega pequena:** adicionar uma interação ambiental simples e observável, sem ampliar a quantidade de animais antes de conferir a fauna canônica.

### 4. Construções e localidades — parcial

**Já existe:** composições iniciais de Flerin, Veroogh, Jord, Nagdaar, Montainezz, Rodi, Hjam, Hyjnottir, Villaes e outras localidades com diferentes níveis de detalhe; alguns quadros de avisos e espaços públicos. As cabanas de Villaes agora recebem interiores mobiliados com camas utilizáveis, baús, iluminação e variações de mobiliário/estações de trabalho; a taverna também tem mesa comunitária, assentos, armazenamento, iluminação e defumador utilizável.

**Falta:** ampliar interiores funcionais para outras localidades, serviços que funcionem, identidade visual própria para localidades ainda pendentes e inspeção visual real. Suttbahr continua sem arquitetura específica por falta de fonte suficiente.

**Próxima entrega pequena:** validar visualmente Villaes no cliente e só então escolher outro edifício já documentado, sem inventar instituições ou serviços para preencher espaço.

### 5. Exploração e viagens — parcial

**Já existe:** Atlas, bússola que aponta para localidades mapeadas, viajantes ocasionais, acampamentos de estrada com orientação, paletas variadas e barril abastecido com provisões, e item de placa direcional fabricável/editável pelo editor nativo do Minecraft.

**Falta:** estradas legíveis e conectadas, distribuição automática de placas direcionais, transporte terrestre dedicado e viajantes/caravanas/navios que se desloquem fisicamente. A notícia em trânsito ainda é uma simulação temporal, não uma caravana visível. A bússola agora permite, com uso agachado, apontar para a próxima localidade mapeada quando o jogador já está dentro de um assentamento.

**Próxima entrega pequena:** definir um primeiro trecho de estrada de teste usando conexões cartográficas confirmadas ou aprovadas, então distribuir placas ao longo dele sem declarar rotas hipotéticas como cânone. A bússola ganhou uma função complementar para encontrar outra localidade sem confundir o jogador com o assentamento onde está.

### 6. Acontecimentos e missões — parcial

**Já existe:** calendário persistente, avisos administrativos regionais, notícias com prazo de chegada, pedidos permanentes e pedidos situacionais ligados a avisos/eventos.

**Já foi acrescentado:** uma tentativa diária persistente com chance de 1 em 5 de gerar ocorrência regional genérica de comunidade, comércio, viagem ou descoberta. Os eventos duram dois dias, podem gerar pedidos já existentes e distribuem notícias pela rede regional. Eventos antigos são limpos após a janela de retenção. Tudo isso é adaptação de gameplay.

**Falta:** consequências mais concretas no ambiente, participação autônoma de NPCs e variedade de atividades que não dependam apenas de pedidos. A conclusão de pedidos regionais também informa quando o pedido ficou indisponível ou quando a localidade não pôde ser identificada, em vez de falhar silenciosamente.

**Próxima entrega pequena:** fazer uma ocorrência selecionada produzir uma mudança observável e temporária, sem forçar participação do jogador.

### 7. Sociedade e segurança — parcial

**Já existe:** relações sociais individuais, reputação regional ligada ao comércio, estruturas de guarda em localidades específicas e entidades hostis pontuais. A patrulha de Nagdaar percorre pontos próximos ao portão, interrompe a ronda ao detectar uma criatura hostil num raio curto e emite um aviso sonoro/visual localizado, com recarga global para evitar alertas repetidos. O guarda possui textura pixel art procedural própria. A patrulha, a aparência e a reação são adaptações de gameplay; não definem leis ou hierarquias canônicas.

**Falta:** resposta efetiva das patrulhas às ameaças (o alerta atual não inicia combate), integração da reputação regional com segurança, regras de acesso, facções e relações sistêmicas entre localidades. Não criar leis, hierarquias ou facções como cânone sem referência.

**Próxima entrega pequena:** dar consequência segura ao alerta de Nagdaar sem transformar moradores comuns em combatentes nem inventar um sistema político.

### 8. Magia e conhecimento — inicial

**Já existe:** conteúdo de referência de classes e subclasses do catálogo atual do Tomo; moradores recebem identidade persistente com classe e subclasse desse catálogo (adaptação de gameplay). A seleção de raças não usa mais os marcadores de disponibilidade de material da campanha anterior ao Grande Alvorecer: segue evidências dos livros principais. A população genérica é humana; Tauren podem surgir raramente em Veroogh/Geerd, anões nas Minas de Yettus e pandarinos em Montainezz. A conversa exibe a identidade. Os ataques direcionados podem atingir qualquer criatura viva, inclusive habitantes; raio de luz e bola de fogo também colidem com blocos e podem quebrar materiais frágeis, respeitando resistência, blocos com entidade e permissão de modificação. O primeiro obstáculo bloqueia o impacto, evitando feitiços que atravessam paredes.

**Falta:** um sistema mágico próprio jogável, aprendizagem, fontes de conhecimento, limites, custos, progressão e integração com itens. As regras devem vir dos livros/Tomo; lacunas precisam ser perguntadas ao autor ou marcadas como adaptação.

**Próxima entrega pequena:** ampliar a consequência de ataques sem transformar toda habilidade em explosão: dano por tipo de alvo, resistência de materiais e reação social local. Conferir também a representação visual das raças antes de criar modelos ou proporções específicas.

### 9. Itens e equipamentos — parcial

**Já existe:** Mønter, calendário, bússola, quadro de avisos, antídoto experimental, placa direcional editável, ensopado consumível com retorno da tigela e itens usados em pedidos/mercados.

**Falta:** catálogo amplo de itens dos livros, texturas próprias, equipamentos com identidade e receitas fiéis. A moeda ainda usa textura provisória.

**Próxima entrega pequena:** produzir a arte própria do Mønter com o “M” dourado, sem abrir uma nova leva de itens antes de organizar o catálogo canônico. O ensopado de viagem já tem receita de gameplay com carne cozida, cenoura, batata e tigela; os nomes de bússola, placa e ensopado também estão completos em português e inglês.

### 10. Moradia e vida cotidiana — parcial

**Já existe:** casas geradas; cabanas e taverna de Villaes com camas, baús, iluminação, mesa comunitária, assentos e defumador utilizável; algumas rotinas de moradores, habilidades de atividade e pedidos comunitários. O jogador continua livre e sem propriedade/profissão inicial.

**Falta:** sistema de moradia do jogador, decoração colocável com função em maior variedade, cozinha integrada ao painel, necessidades leves e atividades cotidianas que deem propósito aos interiores.

**Próxima entrega pequena:** validar as cabanas dentro do Minecraft e depois levar o padrão funcional a outro edifício documentado, sem impor residência inicial ao jogador. O ensopado de viagem é apenas uma primeira peça culinária portátil, não substitui cozinha ou interiores funcionais.

### 11. Interface e progressão — parcial

**Já existe:** painel central único `/verden`, calendário, mundo, pessoa, pedidos, habilidades e referência de RPG.

**Falta:** completar a aba Cozinha, concluir telas de criação/identidade que forem realmente necessárias sem contrariar a liberdade do personagem, e integrar novos sistemas ao painel em vez de criar comandos paralelos.

**Próxima entrega pequena:** preencher uma função concreta da aba Cozinha quando houver uma receita/ciclo culinário mínimo implementado.

## Método de desenvolvimento equilibrado

A partir desta auditoria, o trabalho deve acontecer em ciclos curtos e alternados:

1. Selecionar uma lacuna de uma área com cobertura baixa.
2. Conferir livros, atlas e código antes de decidir a implementação.
3. Implementar uma entrega pequena, utilizável e testável.
4. Atualizar esta matriz e a auditoria de fidelidade.
5. Alternar para outra área no próximo ciclo; não continuar polindo a mesma categoria só porque há ideias adicionais.

**Regra de equilíbrio:** não iniciar uma segunda melhoria de aprofundamento numa área enquanto houver uma lacuna básica mais importante em outra, salvo correção de bug, segurança, desempenho ou dependência técnica.

**Regra de escopo:** uma entrega não precisa concluir uma área. Precisa acrescentar uma peça funcional sem criar uma promessa de sistema que ainda não existe.

**Regra de fidelidade:** toda novidade deve ser marcada como cânone confirmado, adaptação de gameplay ou pendência. Quando a fonte não definir arquitetura, costume, profissão, rota ou regra mágica, não transformar uma suposição em lore.

## Próxima prioridade recomendada

As entregas recentes ampliaram a rotina de Villaes, os acampamentos de estrada e a orientação por bússola. A próxima rodada deve sair de Exploração e itens e alternar para **Sociedade e segurança** (auditar estruturas de guarda já documentadas antes de programar patrulhas), **Acontecimentos** (uma ocorrência espontânea de gameplay com resposta opcional) e **Natureza** (interação ambiental simples). A ordem pode ser ajustada se a inspeção visual revelar uma falha crítica.

## Limites desta auditoria

- A classificação é documental e baseada no estado do código/documentação desta branch em 2026-12-23.
- “Base presente” não significa concluído, equilibrado ou visualmente aprovado.
- A compilação/CI valida código, não beleza, diversão ou fidelidade visual.
- A inspeção no Minecraft continua necessária para estruturas, paisagem, navegação e comportamento em jogo.


## Entrega recente — interiores domésticos em Villaes

As cabanas costeiras agora recebem interiores modestos e utilizáveis: camas, baús, iluminação, tapetes e variações de mobiliário, incluindo defumador, bancada, tear e barris. O arranjo é uma adaptação de gameplay; a fonte confirma cabanas de madeira simples, mas não define seus interiores. A nova verificação automatizada é executada no CI junto das demais checagens de estruturas. Isso melhora a cobertura de moradia sem impor uma casa inicial ao jogador ou alterar chunks antigos.


## Entrega recente — primeira NPC nomeada em Villaes

Lina é uma personagem original de gameplay posicionada diante da entrada da taverna de Villaes. Ela tem perfil e diálogos próprios, surge quando o jogador se aproxima da localidade e não exige comando. Seu nome, função e personalidade foram criados para o mod; não são apresentados como informação dos livros. A geração respeita chunks já carregados e procura um ponto seguro diante da entrada. A rotina específica de Lina foi acrescentada: ela permanece na taverna e alterna descanso, trabalho e convívio ao longo do dia. A aparência individual ainda está pendente.


## Entrega recente — rotina de Villaes e acampamentos de viagem

Lina agora recebe uma agenda diária de gameplay ligada à taverna de Villaes: descanso, trabalho e convívio em diferentes períodos. Eventos regionais podem mudar sua atividade para descanso em caso de clima ou convívio nos demais eventos. A rotina usa apenas o ponto já empregado para posicioná-la diante/próxima da taverna; não inventa uma residência para a NPC.

Os encontros de estrada agora podem montar o mesmo abrigo improvisado em duas orientações e três paletas de madeira/tecido. A área ocupada permanece pequena, e a construção só ocorre quando os espaços estão vazios e o solo é sólido. Trata-se de variedade visual de gameplay, não de um modelo de acampamento canônico.


## Entrega recente — orientação para uma segunda localidade

A bússola de localidades agora tem uma função contextual adicional: ao usá-la agachado enquanto estiver a menos de 40 blocos de uma localidade mapeada, ela ignora esse assentamento e aponta para a próxima localidade conhecida. O uso normal continua indicando a localidade mais próxima ou confirmando em qual assentamento o jogador está. Não há teleporte, rota inventada ou alteração do atlas.

Os nomes em inglês de bússola, placa direcional e ensopado de viagem foram completados. A receita do ensopado já existente foi conferida: é uma receita original de gameplay com tigela, carne bovina cozida, cenoura e batata; não é apresentada como receita dos livros.


### Equipamento visual dos habitantes
- Habitantes recebem equipamento de mão conforme o campo de armas da subclasse registrada no Tomo (por exemplo, arco, besta, espada, machado, lança, cajado ou varinha).
- O equipamento é uma adaptação visual de gameplay; não concede automaticamente habilidades, dano especial ou comportamento de combate da classe.
- Itens equipados não são deixados como saque quando o habitante morre.
- Subclasses sem arma física mapeável permanecem sem item na mão; não se inventam instrumentos ou objetos para preencher lacunas.


## Entrega recente — pequenos cuidados de exploração e ecologia

A fauna ambiente agora evita superfícies perigosas ao surgir, incluindo cactus, blocos de magma, fogueiras e fogo. Isso é uma proteção técnica de gameplay, não uma regra ecológica canônica. Acampamentos improvisados de viajantes ganharam um barril vazio de suprimentos, colocado apenas quando o espaço e o solo estão livres; o conteúdo continua sendo responsabilidade do jogador. A rede de notícias normaliza nomes de regiões e tipos de localidade antes de identificar portos/ilhas, evitando diferenças de maiúsculas/minúsculas e espaços que poderiam alterar o meio de entrega. Os prazos de viagem permanecem adaptações de gameplay.


## Entrega recente — culinária e comércio de provisões

O ensopado de viagem agora possui uma segunda receita de gameplay: tigela, bacalhau cozido, cenoura e batata. A receita original com carne bovina continua disponível. O ensopado também entrou no mercado regional, com estoque e preço variáveis; eventos de comércio e viagem aumentam sua oferta. Quando o estoque local cai suficientemente, pode surgir um pedido opcional de reposição que recompensa Mønters e experiência de culinária. Nenhuma dessas receitas ou cotações é apresentada como cânone dos livros.

A bússola de localidades também informa a região do destino, tanto ao confirmar a localidade atual quanto ao apontar a direção de outra. Isso acrescenta contexto geográfico sem inventar rotas ou alterar o atlas.


## Entrega recente — integração de provisões, comércio e orientação

O ensopado de viagem recebeu uma segunda receita com bacalhau cozido, mantendo a receita anterior com carne bovina. Também pode ser comprado e vendido no mercado regional; eventos de comércio e viagem aumentam sua oferta. Quando o estoque cai, pode surgir um pedido opcional de reposição que recompensa a habilidade de culinária. A bússola agora informa a região associada à localidade indicada.

A geração de acontecimentos espontâneos passou a sortear entre regiões distintas, em vez de sortear diretamente entre localidades. Isso evita favorecer regiões apenas porque possuem mais localidades cadastradas. Os IDs também recebem uma alternativa segura quando a região não produz caracteres ASCII válidos.

A validação de terreno para surgimento de habitantes e viajantes agora evita superfícies perigosas como cactus, magma e fogo; a mesma regra é aplicada aos pontos de apoio de acampamentos. São proteções técnicas de gameplay, não características canônicas de povos ou fauna.


## Entrega recente — partilha de alimentos e acampamentos úteis

A ajuda a habitantes feridos não depende mais apenas de pão: pão, carnes cozidas, peixes cozidos, batata assada, maçã e cenoura podem ser compartilhados. Cada alimento recupera uma quantidade diferente de vida; o item é consumido somente quando a ajuda é efetivamente prestada. Trata-se de uma adaptação opcional de gameplay.

Os acampamentos improvisados de viajantes agora abastecem seu barril com pequenas provisões: pão, tochas e uma porção extra de peixe cozido ou maçãs. O conteúdo é gerado uma vez junto com o acampamento e fica armazenado no bloco, tornando o encontro útil sem criar uma recompensa garantida de alto valor. O acampamento e seus suprimentos são conteúdo original de gameplay, não uma descrição de rotas ou costumes canônicos.


Os eventos regionais de viagem agora também têm consequência observável: enquanto estiverem ativos, aumentam a chance de surgir um viajante perto do jogador naquela região. O encontro continua limitado por distância de assentamentos, presença de outros viajantes, chunks carregados e terreno seguro. Isso conecta calendário, exploração e habitantes sem transformar o evento em uma rota canônica ou garantir uma aparição.

## Entrega recente — clima, fauna e ajuda cotidiana

A orientação de ajuda aos habitantes feridos agora informa corretamente todos os alimentos aceitos pela mecânica: pão, carnes e peixes cozidos, batata assada, maçã e cenoura. O aviso aparece a partir do mesmo limite mínimo de ferimento usado pelo serviço de ajuda, evitando oferecer uma instrução incompleta ou fora de hora.

A fauna ambiente agora reduz o surgimento de novos grupos durante chuva e o suspende durante tempestades fortes. Alguns animais de planície e ambientes compatíveis, incluindo cavalos, também podem surgir em pequenos pares. São ajustes de ambientação e distribuição de gameplay, não afirmações sobre comportamento ou fauna canônica.

## Entrega recente — interior funcional do quartel de Jord

O edifício já identificado no código como quartel recebeu armazenamento e bancadas utilizáveis: barris, baú, mesa de ferraria, rebolo, bancada de trabalho e iluminação. A disposição interna é uma adaptação de gameplay para aproveitar a construção existente; não acrescenta hierarquia militar, leis, facção ou informação política ao cânone. Como as demais estruturas, só aparece em chunks gerados depois da instalação/atualização.

## Entrega recente — rotinas, fauna e espaços públicos

Os habitantes de Flerin e a responsável pela taverna de Villaes agora procuram seus destinos de descanso quando chove ou há tempestade, mesmo que nenhum evento climático tenha sido publicado no calendário. A condição real do mundo tem prioridade sobre eventos sociais e comerciais, para que a rotina não mande os moradores para a praça durante um temporal.

A população ambiente ganhou mais pontos candidatos em torno das localidades, reduzindo a repetição dos mesmos pontos de surgimento. O serviço também aplica a regra de solo seguro e verifica o espaço ocupado antes de criar um habitante. Isso mantém a geração gradual e limitada aos chunks carregados.

A fauna ambiente agora considera vacas em alguns biomas florestais, de planície, prado, selva e savana, além das espécies já contempladas. Vacas também podem aparecer em pequenos grupos. A seleção por bioma, os limites locais e as restrições de clima continuam valendo. É uma primeira distribuição de gameplay com espécies vanilla, não uma declaração de fauna canônica.

## Entrega recente — mercado e patrulhas de Nagdaar

As cinco bancas do mercado de Jord agora têm conjuntos distintos de mobiliário funcional: armazenamento, preparo de alimentos, cartografia, tecelagem, artigos de arqueiro e itens cenográficos de abastecimento. A variedade é uma adaptação visual e de gameplay; não fixa quais produtos são vendidos oficialmente nos livros.

Nagdaar agora pode receber dois patrulheiros genéricos junto ao portão, com equipamento visual simples e uma ronda curta entre pontos próximos da entrada. A existência de patrulhas na cidade tem base textual; o número de figurantes, a aparência do equipamento, os pontos e o ritmo da ronda são adaptações de gameplay. Eles não são personagens nomeados e não estabelecem patente, uniforme oficial, lei ou organização militar além do que as fontes descrevem.

Como as demais entidades e estruturas, os patrulheiros surgem gradualmente quando a área está próxima e carregada; construções e conteúdo gerado não aparecem retroativamente em chunks antigos.


## Conteúdo específico dos livros — primeira leva de itens

Foram registrados no inventário quatro objetos nomeados/identificados nas referências narrativas: Lumina, A Virtuosa, cilindro de pressão de Dan e dardo explosivo de Dan. Lumina e A Virtuosa são itens de espada utilizáveis, com atributos vanilla adaptados apenas para o combate básico; as técnicas Vindheed e Runa da Fúria continuam separadas e não são ativadas automaticamente. Os dois dispositivos de Dan são itens de inventário sem efeito funcional nesta etapa. Todos ficam sem receita e sem distribuição inicial, preservando seu caráter associado a personagens específicos. Os modelos usam texturas vanilla provisórias.

## Conteúdo narrativo adicional: expedição e licantropos

A primeira cena de Prelúdio já fornece objetos concretos além das armas nomeadas: a poção vermelha que Trinity usa para tratar ferimentos leves e a ração militar carregada por Caesar na expedição. Ambos agora existem como itens; a poção recupera dois corações (conversão técnica) e a ração é alimento simples (nutrição adaptada). Nenhum deles tem receita ou é entregue no início.

O encontro descrito nos Campos Malditos confirma que o licantropo é uma criatura de grande porte, musculosa, com olhos negros, garras e presas, pele muito resistente e capacidade de regeneração. O mob agora usa modelo humanoide cúbico e textura pixel art próprios; `WolfEntity` permanece apenas como base técnica de navegação e seleção de alvos. A pelagem cinza é interpretação visual de gameplay, não uma cor afirmada pelo cânone. A regeneração é mais intensa à noite. Os encontros ambientais consideram tanto o Pântano Palusfor quanto os Campos Malditos, com biomas compatíveis de pântano, planície, floresta e prado. Frequência, raio, biomas elegíveis e parâmetros de combate continuam adaptações; não são taxas ou regras fixadas pelo livro. Ainda falta inspeção visual e ajuste fino da locomoção bípede no cliente.

## Segunda leva de objetos dos livros

Foram adicionados Poção Ferticilios, Pó de fada, Caderno de couro negro e Adaga de lâmina curva. Ferticilios recupera vida e aplica regeneração como adaptação de gameplay; pó de fada e caderno permanecem itens narrativos sem efeitos inventados; a adaga usa atributos básicos de arma curta. Nenhum dos quatro itens tem receita ou distribuição automática.


A ambientação recebeu dois blocos de construção luminosos: a lamparina associada ao pó de fada da oficina de Dan e o cristal de âmbar inspirado na iluminação da mina subterrânea. Ambos estão disponíveis para construção; não foram usados para inventar uma localização de estrutura nem uma receita narrativa.


## Entrega incremental — cozinha, mercado e painel

- **Vida cotidiana / culinária:** o Ensopado de viagem pode ser preparado com três proteínas alternativas (carne bovina, frango ou coelho cozidos), além de tigela, cenoura e batata. São receitas de gameplay e não receitas atribuídas aos livros.
- **Economia:** a quinta mercadoria do mercado, Ensopado de viagem, agora aparece no painel e pode ser comprada ou vendida. A interface anterior só desenhava quatro cotações embora o serviço já calculasse cinco.
- **Interface:** a aba Mundo passou a apresentar as cinco linhas do mercado com áreas de clique correspondentes; a aba Cozinha deixou de ser um espaço vazio e exibe a receita-base e suas variações.
- **Limites mantidos:** os três pratos produzem o mesmo item; não foi inventado um sistema de ingredientes perecíveis, cozinheiros NPC ou receitas canônicas. A integração visual com Farm & Charm ainda depende de inspeção dos IDs e de teste no cliente.

Esta entrega complementa, sem substituir, os sistemas já existentes de habitantes/rotinas, exploração/viagens e habilidades/magia. Essas três frentes continuam parciais e seguem no escopo do próximo ciclo, junto com moradia funcional, comércio físico com NPCs e validação visual no Minecraft.


## Integração entre magia, economia e convivência

- **Aprendizado mágico:** o custo de aprender habilidades implementadas agora é cobrado em Mønters, usando o item monetário de Verden. A cobrança deixou de aceitar esmeraldas vanilla, alinhando o serviço de habilidades ao mercado regional e às recompensas comunitárias. Os valores continuam adaptações de gameplay.
- **Ajuda a moradores:** oferecer alimento a um residente ferido agora também registra a interação no vínculo individual jogador-morador e concede 2 XP de Social, no máximo uma vez por morador por dia. A cura e o consumo do alimento continuam condicionados a um ferimento real; o limite diário evita exploração repetitiva.
- **Limites:** não foram atribuídas novas falas, relações ou histórias canônicas aos habitantes. O vínculo e a recompensa são mecânicas originais de gameplay.

## Exploração registrada e progressão

A exploração agora é registrada automaticamente no servidor enquanto o jogador percorre o mundo gerado por Verden. Cada célula de 64×64 blocos só é contabilizada na primeira visita daquele jogador; a descoberta concede 3 XP de Exploração e atualiza o contador persistente exibido no painel. O sistema ignora espectadores e não registra dimensões externas ou mundos que não usem o gerador de Verden. Tamanho da célula e recompensa são adaptações de gameplay. A primeira chegada a cada localidade nomeada válida também é registrada por jogador, usando o raio do platô construído como referência; concede 10 XP uma única vez e aumenta o contador de localidades descobertas na página inicial do painel. Quando uma nova área e uma localidade são descobertas no mesmo ciclo, a mensagem informa a soma das duas recompensas. O raio e os valores de XP são adaptações de gameplay, não fatos canônicos.

## Progressão por atividades cotidianas

Ações comuns agora alimentam as habilidades correspondentes: culturas maduras concedem 4 XP de Agricultura; troncos, 3 XP de Silvicultura; blocos mineráveis por picareta, 2 XP de Mineração; folhas e flores, 1 XP de Coleta. Alimentar animais com itens válidos concede 3 XP de Cuidado de animais, e conhecer moradores concede 8 XP na primeira interação e 2 XP em um novo dia. Pescar com sucesso concede 4 XP de Pesca; fabricar alimentos concede 3 XP de Culinária e outros itens fabricados concedem 2 XP de Artesanato. A quebra e as recompensas são processadas no servidor. Todos os valores são adaptações de gameplay, não regras dos livros.


## Expansão de objetos, cozinha e comércio

O caixote de madeira decorativo foi adicionado como bloco colocável, com receita usando tábuas de qualquer madeira. Ele é decorativo e não possui inventário. O ensopado de viagem recebeu dez variações de receita, incluindo porco, carneiro, bacalhau, salmão, peixe tropical e duas combinações de legumes, ampliando a cozinha sem atribuir essas receitas aos livros. O mercado regional passou de cinco para nove mercadorias e ganhou paginação no painel para manter todas as opções acessíveis sem comprimir a interface.


## Expansão transversal — construção, economia e sociedade

- Caixote decorativo fabricável, sem inventário, integrado visualmente a bancas de Flerin e Jord, ao pátio logístico do Porto de Jord e aos quadros comunitários.
- Mercado regional ampliado para nove mercadorias, com compra/venda e paginação no painel; testes do núcleo verificam IDs únicos, variação de estoque e disponibilidade dos novos produtos.
- Pedidos semanais podem responder à escassez de cenoura, frango assado, couro e caixotes, conectando agricultura, cozinha, artesanato e transporte à economia.
- Ensopado de viagem agora possui oito receitas alternativas, incluindo porco, carneiro, salmão e legumes.
- Figurantes genéricos recebem rotinas simples em localidades próximas; eventos comunitários influenciam seus destinos e eventos de clima pausam deslocamentos. A lógica não atribui profissões, residências ou histórias canônicas.
- Destinos de rotina verificam chunk carregado, espaço livre, piso sólido e ausência de fluido antes de iniciar navegação.
- O script de validação agora percorre os JSONs de recursos, valida as oito receitas do ensopado e verifica o conjunto de assets do caixote.


A classificação de localidades para população agora é compartilhada no modelo `Location`: capitais, cidades, vilas, portos-vila, vilas militares, ilhas-vila, ilhas-cidade e minas podem receber população; florestas, torres, acidentes geográficos e outros pontos de interesse não recebem habitantes civis automaticamente. Isso mantém trabalhadores nas minas sem transformar cada marco do mapa em uma vila improvisada. Quadros comunitários foram ampliados para dezesseis localidades e corrigidos para ficar apoiados no solo; cada quadro recebe um caixote decorativo de suprimentos.

A fauna ambiente agora considera a classificação real de assentamentos antes de evitar áreas urbanas: florestas, lagos, torres e outros pontos de interesse não são tratados como vilas para bloquear a vida selvagem. Eventos regionais de clima também suspendem novos grupos na região afetada. O spawn ignora jogadores espectadores, não usa plantações como piso e evita superfícies perigosas como magma, fogueiras e estalagmites.


### Aparência de licantropia em jogadores

A condição transformada é persistida no estado do jogador e replicada pelo servidor aos clientes que acompanham a entidade, inclusive fora do Overworld. O cliente acrescenta uma camada cúbica própria sobre a cabeça do jogador (focinho, orelhas e presas), sem substituir a skin nem ocultar o equipamento. A malha completa do corpo bestial ainda é uma etapa futura; esta camada é uma primeira representação visual, não uma transformação corporal completa.

A infecção por licantropia é registrada no primeiro ferimento causado por um licantropo. A transformação de gameplay ocorre na próxima lua cheia, considerada no dia 14 de cada mês de 28 dias; os três dias anteriores podem apresentar sintomas leves. O calendário lunar é uma adaptação de gameplay, enquanto a transmissão por ferimento e a transformação na lua cheia seguem os livros.

## Equipamentos e feedback de magia

Os cilindros de pressão de Dan agora podem ser usados como consumíveis: criam uma rajada que empurra entidades próximas, sem causar dano ou destruir terreno. Os dardos explosivos são ataques de curto alcance que atingem entidades vivas, empurram alvos deslocáveis e podem quebrar apenas blocos frágeis, sem entidade de bloco e com permissão de construção. Ambos têm receitas, consumo e recarga. As habilidades de raio, fogo e cura receberam feedback sonoro próprio além dos efeitos de partículas. Os comportamentos e valores são adaptações de gameplay.

A maioria dos moradores comuns agora aparece desarmada; viajantes e uma minoria determinística podem portar armas conforme a subclasse de gameplay, enquanto a patrulha de Nagdaar mantém seu equipamento de guarda. Isso reduz a aparência de que toda a população é formada por combatentes.


## Revisão de escala e malha urbana

A escala jogável do continente foi compactada para **75% da distância anterior**: a referência raster de 400 blocos por pixel passa a equivaler a 300 blocos por pixel. Coordenadas das localidades, rios, larguras fluviais e lagos são convertidas em conjunto; o relevo e os ruídos de terreno acompanham a mesma transformação. Assim, regiões ficam 25% mais próximas sem encolher casas, portas, móveis ou personagens.

Foi adicionada uma primeira malha determinística de ruas locais em torno das localidades habitadas. Capitais recebem vias de pedra/cobblestone; vilas recebem caminhos de terra; núcleos de montanha recebem ruas de pedra. A malha ocupa apenas espaços livres, preservando casas, canais, cais e construções específicas. O traçado é uma adaptação de gameplay, não uma afirmação de ruas canônicas nos livros.

Villaes recebeu seis cabanas reposicionadas em dois lados de um eixo de acesso, uma praça central e um caminho de cinco blocos de largura que procura a praia natural mais próxima em oito direções. A composição é mais legível e aproxima o jogador da costa; ainda precisa de inspeção visual dentro do cliente Minecraft.


### Manutenção dos bônus da forma bestial

A forma transformada é persistente no estado atual do sistema. Para que os bônus de força, velocidade e resistência não expirem enquanto a aparência continua ativa, o servidor os renova quando restam 100 ticks ou menos. A renovação é executada junto à atualização periódica do estado visual; não é feita a cada tick.


### Precisão da percepção de patrulha

O alerta de Nagdaar agora exige linha de visão e distância euclidiana de até 18 blocos. Isso evita que a forma cúbica da consulta inclua ameaças nos cantos do volume ou atrás de paredes. O raio e a regra de visibilidade são adaptações de gameplay.

A percepção de patrulha também reconhece o licantropo próprio do mod, cuja entidade usa `WolfEntity` apenas como base técnica e portanto não pertence à classe `HostileEntity`. A detecção permanece limitada a linha de visão e 18 blocos; isso é uma adaptação de gameplay.


### Recarga resiliente das oficinas

A recarga de produção dos moradores agora reconhece retrocessos no relógio do mundo como uma nova linha temporal, evitando que uma oficina fique bloqueada até alcançar um timestamp antigo. A política também rejeita intervalos nulos/negativos e protege o cálculo contra overflow. O registro do último ciclo continua persistente por morador; esse comportamento é uma proteção técnica de gameplay.

### Cadeia de trabalho agrícola

Tomás pode transformar excedente de sementes e cenouras em farinha de osso usando um composteiro próximo e um depósito com capacidade. A nova receita de cenouras amplia a utilização de colheitas; é uma regra de gameplay, não uma prática atribuída pelos livros.

### Estabilidade dos comerciantes físicos

Quando dados antigos ou duplicações de entidades deixam mais de um comerciante associado à mesma banca, o serviço agora preserva o que está mais próximo do ponto de atendimento. Empates são resolvidos pelo UUID, tornando a escolha repetível entre atualizações; distâncias inválidas não ganham prioridade. É uma regra técnica de consistência, sem alterar o cânone ou os preços do mercado.

### Identidade visual dos comerciantes

O perfil de comerciante agora utiliza uma textura pixel art procedural própria de 64×64, com gorro, roupa de trabalho, avental, bolsos, costuras e botas; o gorro usa regiões UV reservadas da sobrecamada para não reaproveitar os pixels do rosto, e o avental 3D usa uma região livre do atlas para não sobrepor o tronco ou as pernas. O modelo cúbico recebe gorro e avental em volumes 3D visíveis apenas nesse perfil; demais habitantes preservam a aparência anterior. A paleta é uma adaptação visual de gameplay, sem estabelecer uniforme ou costume canônico.

### Atenção social dos moradores

Durante atividades sociais, um residente continua priorizando outro morador próximo. Quando não há companhia local, passa a reconhecer o jogador mais próximo dentro de sete blocos, orientando o olhar e podendo fazer um gesto discreto. Jogadores espectadores são ignorados. É feedback de convivência de gameplay, sem criar falas ou relações canônicas.

### Atenção social com linha de visão

O reconhecimento de jogadores durante atividades sociais agora exige proximidade de até sete blocos e linha de visão real. O residente escolhe o jogador visível mais próximo, ignora espectadores e não tenta olhar através de paredes para um jogador que esteja obstruído. É um refinamento de comportamento de gameplay, sem estabelecer relações canônicas.

### Atendimento presencial na taverna

Quando Lina conclui a venda do ensopado de viagem, a entrega agora recebe confirmação física e sonora: animação breve de braço e resposta vocal discreta. O feedback só ocorre depois da cobrança e da entrega do item, preservando a validação da transação no servidor. É apresentação de gameplay, não uma nova fala canônica.

### Otimização das rotinas ambientais

Os destinos dos figurantes de localidades agora reutilizam por 200 ticks a aproximação caminhável calculada para cada residente e atividade. O cache é individual, limitado pela mesma política de capacidade já usada nas rotinas, considera a dimensão e só reutiliza posições em chunks carregados; a posição é revalidada antes do uso. Isso evita repetir a busca em raio de quatro blocos a cada ciclo de rotina, sem forçar geração de chunks nem manter destinos obsoletos por muito tempo. É uma otimização técnica de gameplay.

### Jardineira urbana de Verden

Adicionado um novo elemento de mobiliário para praças, ruas e pátios: jardineira em pedra com terra e folhagem cúbica em camadas. O bloco possui modelo JSON próprio, colisão correspondente ao vaso (sem transformar a folhagem em uma parede), textura pixel art de pedra e textura transparente dedicada às folhas. Pode ser fabricado com tijolos de pedra, quebrado para recuperar a própria peça e aparece no grupo de itens do mod. É conteúdo ambiental de gameplay, não uma nova referência canônica.

### Correções de compilação e integridade do CI

Corrigidos três problemas de compilação identificados no log real do Gradle: o seletor de alvos ofensivos agora usa `HostileEntity` (tipo disponível na API Yarn do projeto); o Leviatã herda o comportamento de respiração aquática de `WaterCreatureEntity`, sem tentar sobrescrever o método final de `LivingEntity`; e o serviço de encontros importa explicitamente `TravelerDeparturePolicy`. O workflow agora ativa `set -o pipefail` antes de enviar a saída do Gradle para `tee`, impedindo que falhas do compilador sejam mascaradas.

A transparência da folhagem também está registrada na camada `cutout` do cliente Fabric. Assim, os pixels transparentes não são tratados como uma superfície opaca; o teste estrutural confere o registro e preserva a colisão limitada ao vaso.

### Descanso sem disputa de espaço

As rotinas noturnas e de descanso continuam procurando camas reais nas residências atribuídas. A escolha da aproximação agora exclui blocos já ocupados por outro morador, e a cache revalida essa condição antes de reutilizar o destino. A consulta é limitada ao bloco candidato e só ocorre em chunk carregado; nenhum residente é teleportado nem qualquer construção é alterada. A exclusividade do ponto de espera é uma adaptação técnica de gameplay, não uma regra canônica.

### Integração da cozinha com a consignação regional

O ensopado de viagem preparado/obtido pelo jogador agora pode ser depositado em um contêiner identificado como consignação próximo a uma banca. A coleta transfere somente unidades efetivamente removidas para o estoque regional, respeitando cota, capacidade e persistência já existentes. O produto já possui cotação e negociação no mercado; esta alteração conecta também a entrega física. Trata-se de uma adaptação de gameplay, não de uma afirmação sobre costumes ou preços canônicos.

### Orientação de consignação no painel

A aba Mundo do painel `/verden` agora informa como preparar um depósito para o mercado regional: usar um baú ou barril com o nome personalizado «Consignação». A orientação fica junto das cotações e ações de compra/venda, reduzindo a dependência de documentação externa para descobrir a mecânica. O serviço continua validando a proximidade da banca, os produtos aceitos, a cota e o estoque persistente no servidor.

### Oficinas funcionais dos moradores de Flerin

As rotinas de Amália, Tomás e Ivo agora têm postos físicos alinhados aos destinos de trabalho: forno e defumador com barril na hospedaria oriental de Khemi; pátio agrícola irrigado com canteiros, composteira, defumador e depósito; e pátio aberto de carpintaria com bancada e barril em lote reservado de Lóros. As receitas existentes continuam sendo adaptações de gameplay: pão para Amália, compostagem e batata assada para Tomás. Ivo transforma toras em tábuas e, com tábuas e gravetos, fabrica mesas de taverna, banquetas e caixotes; esses três produtos entram no mercado regional e podem ser vendidos por consignação física. A produção só ocorre quando o morador alcança o posto e encontra os insumos e a capacidade de saída no depósito. A aba Vida do painel /verden resume os três ofícios e seus produtos. A localização e o mobiliário desses postos não acrescentam fatos ao cânone literário.

### Produção culinária com múltiplos ingredientes em Villaes

A política de oficinas agora aceita receitas com vários insumos no mesmo depósito, verifica a quantidade de cada ingrediente e consome todos de forma transacional. Se faltar qualquer ingrediente ou espaço para o produto, o inventário é restaurado e o tempo de produção não avança. A responsável pela taverna de Villaes pode preparar ensopado de viagem em um defumador usando tigela, carne bovina assada, cenoura e batata, correspondendo à receita culinária já existente no mod. A rotina chama a produção ao chegar ao destino de trabalho; a busca do depósito alcança os barris da taverna a até quatro blocos do defumador, sem carregar chunks adicionais. A aba Cozinha do painel `/verden` explica a estação, o depósito e os quatro insumos, além de lembrar que o produto pode seguir ao mercado. O serviço então valida a estação, o depósito, todos os ingredientes e o cooldown antes de consumir qualquer item. O produto segue para o mesmo sistema de estoque e consignação regional. É uma adaptação de gameplay para dar função produtiva à hospedaria; não estabelece detalhes canônicos sobre a personagem ou a rotina de Villaes.

### Ciclo econômico regional persistente

A economia deixou de reiniciar artificialmente a cada dia. Na virada do calendário, cada região com assentamentos liquida a produção e o consumo de suas mercadorias: estoques não vendidos passam para o dia seguinte, recebem a variação da atividade local e respondem a acontecimentos ativos (comércio, necessidades comunitárias, clima, viagens e exploração). O cálculo usa a quantidade de assentamentos como escala limitada, processa apenas localidades cadastradas e não força carregamento de chunks. A liquidação é idempotente e registra o último dia processado no estado persistente do mundo, com janela de recuperação limitada para saves que ficaram sem ticks.

O painel `/verden` já apresenta estoque e preço; agora as cotações usam os saldos liquidados. Os pedidos comunitários dinâmicos também consultam o estoque real, então compras, vendas, consignação e a atividade econômica dos assentamentos podem alterar quais necessidades aparecem. Produção/consumo, quantidades e efeitos de eventos são adaptações de gameplay, não dados econômicos afirmados pelos livros.
