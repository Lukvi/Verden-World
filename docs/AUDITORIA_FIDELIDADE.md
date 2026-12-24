# Auditoria de fidelidade — Verden-World

Atualizado em 2026-12-23. Esta auditoria compara o texto de *Verden Af — Prelúdio* e *Agouro*, o Guia de Cartografia do Continente Verden e os dados/código atuais do mod.

## Regra de leitura

- **CANÔNICO**: descrito diretamente nos livros ou no Guia de Cartografia.
- **ADAPTAÇÃO DE GAMEPLAY**: disposição, dimensões, preços ou funcionamento criados para tornar o mundo jogável, sem contrariar o texto.
- **PENDENTE**: fontes insuficientes, nomes divergentes ou posição cartográfica não confirmada. Não converter em cânone por conveniência.

## Correções feitas nesta rodada

### 1. Moeda Mønter

**Cânone:** a moeda corrente é o Mønter, representado como moeda dourada marcada com a letra “M”. O texto oferece referências de escala econômica: cinco moedas equivalem a um mês de trabalho de Aldo; Caesar recebe 80 Mønters por mês em Jord; marinheiros de Flerin recebem cerca de 150 por mês; uma hospedagem para três custa 75; guardar dois cavalos por uma semana custa 160; uma recompensa pode superar 10.000.

**Antes:** o mercado e os pedidos comunitários pagavam e cobravam esmeraldas, moeda vanilla que não pertence à economia descrita nos livros.

**Agora:** existe o item físico `verden_world:monter`; compras, vendas e recompensas dos pedidos usam Mønters. O jogador não recebe moedas iniciais. A moeda agora possui textura pixel art própria 16×16, com medalhão dourado e marca “M”, e modelo de item com UV completo. A textura não reutiliza o atlas vanilla nem o atlas provisório do mod.

**Adaptação:** os preços dos quatro produtos do mercado e a fórmula de variação de estoque continuam sendo valores de gameplay, não preços canônicos. Os exemplos dos livros passam a servir como referências de escala, não como uma tabela universal de preços.

### 2. Veroogh — capital do Norte

**Cânone observado:** vale protegido por montanhas nevadas; portões maciços de bronze com relevos de Sne e Natur; construções altas de mármore e pedra clara; colunas sustentando templos e palácios; ruas pavimentadas, mercado movimentado, barracas, mercadores, carregadores, viajantes, cavalos e carroças; luzes púrpuras em tochas e candelabros; lojas com runas e janelas coloridas.

**Antes:** a localidade existia nos dados cartográficos, mas o gerador não chamava uma estrutura urbana própria para Veroogh.

**Agora:** `VerooghStructures` gera muralhas claras, portões de cobre encerado como aproximação visual do bronze, ruas largas de pedra clara, quarteirões de edifícios altos, janelas, balcões, mercado, fonte, estandartes púrpura e um conjunto palaciano com torres. As bancas do mercado agora têm balcões, iluminação suspensa e mercadorias cenográficas distintas — provisões, livros, curiosidades mágicas e utensílios — para que o espaço pareça um mercado em funcionamento, não apenas uma fileira de toldos. A malha residencial foi adensada para reduzir os grandes vazios entre edifícios e dar continuidade ao tecido urbano.

**Adaptação:** planta dos quarteirões, dimensões, posição do palácio, fonte e muralhas. Os portões são uma representação em blocos metálicos, não uma reprodução literal dos relevos de Sne e Natur; esses relevos ainda precisam de arte/escultura própria.

### 3. Jord — capital e Castelo do Crepúsculo

**Cânone observado:** capital sombria, mas movimentada; ruas estreitas e sinuosas de paralelepípedos; edifícios altos e compactos de pedra escura; lamparinas a óleo; névoa misturada à fumaça das forjas; mercados e ferrarias; telhados pontiagudos com gárgulas esculpidas; bandeiras gastas; Castelo do Crepúsculo colossal, negro, gótico, com torres pontiagudas e ameias.

**Antes:** havia composição para o Porto de Jord, mas não uma composição própria para a capital de Jord.

**Agora:** `JordStructures` gera ruas sinuosas de pedra, edifícios compactos e altos, telhados inclinados, detalhes de gárgulas, lamparinas, mercado, forjas com chaminés fumegantes, quartel e Castelo do Crepúsculo em pedra negra. A quantidade de edifícios foi aumentada e os telhados receberam maior elevação para formar silhuetas mais pontiagudas.

**Adaptação:** planta dos bairros, posição do castelo, mercado, quartel e forjas. A heráldica exata de Jord e a escultura individual das gárgulas ainda precisam de assets próprios.

### Nagdaar — capital murada

**Cânone observado:** a capital é protegida por muralhas e portão metálico, com patrulhas; a cidade baixa é escura e empobrecida, feita de casas de pedra, ruelas escuras e telhados cobertos de musgo e fuligem. O distrito rico contrasta com mansões imponentes e ruas bem cuidadas.

**Agora:** `NagdaarStructures` amplia o bairro baixo para formar um tecido mais contínuo de casas pequenas, becos e travessas. A muralha medieval monumental de pedra, ameias, torres e portão permanece como elemento dominante; o distrito abastado conserva lotes mais amplos e mansões de pedra escura.

**Adaptação:** o traçado exato da muralha, a posição dos bairros, a distribuição de casas e mansões e a geometria do portão são composição de gameplay. Musgo e fuligem são representados por manchas de blocos sobre os telhados, não por uma cobertura uniforme.

### 4. Montainezz — cidade montanhosa

**Cânone observado:** cidade no extremo noroeste, entre montanhas imponentes; neblina, ruas de pedra, tendas em torno de pequenos templos, ipês rosas abundantes nas montanhas, druidas e monges em meditação; Casa da Paz no alto das montanhas; Academia de Discípulos do Norte; Salão da Alvorada como enfermaria com iluminação suave de cristal.

**Antes:** a localidade existia no mapa, mas não tinha composição urbana própria no gerador.

**Agora:** `MontainezzStructures` gera caminhos de pedra, pequenos templos com tendas, bosques de cerejeiras como representação provisória dos ipês rosas, Academia, Salão da Alvorada e Casa da Paz em terraço elevado. Os edifícios receberam telhados em níveis, beirais, pórticos e escadarias para quebrar a aparência de caixas retangulares. O Salão da Alvorada ganhou janelas azuladas que deixam visível a iluminação de cristal.

**Adaptação:** posição exata dos edifícios, caminhos, tendas e bosques; telhados em níveis, pórticos e escadarias são soluções visuais para o jogo, não plantas arquitetônicas descritas no livro. Cerejeiras são uma substituição visual de gameplay para a espécie de ipê descrita; não significam que a árvore canônica seja uma cerejeira.

### 5. Habitantes iniciais

Amália, Tomás e Ivo são perfis originais criados para dar vida à primeira vila. Não são personagens dos livros. O código agora declara isso explicitamente em `ResidentProfile`; seus diálogos e ocupações devem permanecer conteúdo original opcional, nunca ser apresentados como fatos do cânone.

**Rotinas e desempenho:** os três perfis têm agendas diárias de gameplay e podem reagir a eventos locais, como clima ruim ou dias de comércio. As agendas, horários, destinos e ocupações são provisórios e não canônicos. A rotina agora evita forçar o carregamento de chunks apenas para consultar um destino; quando a área não está carregada, a tentativa fica para a próxima atualização. Cada habitante também persiste o último destino e só recalcula o caminho quando ele muda ou quando a navegação termina. Isso reduz interrupções e trabalho repetido, sem teletransportar os NPCs.

**População ambiente:** localidades não pendentes recebem habitantes genéricos de forma gradual quando um jogador está por perto. O sistema respeita chunks já carregados, verifica espaço seguro para surgir e limita a população local a seis entidades residentes, incluindo os moradores nomeados de Flerin. Esses figurantes não recebem nome próprio, origem, história ou costumes específicos; são uma camada de presença cotidiana e não acrescentam cânone. Uma parcela ocasional recebe o arquétipo genérico de **Viajante**, com falas sobre estradas e deslocamentos; é um papel de gameplay, não um personagem dos livros nem uma rota oficial. Habitantes genéricos e viajantes usam a textura padrão do jogador disponibilizada pela versão do Minecraft, enquanto Amália, Tomás e Ivo mantêm suas texturas próprias. A geração é feita durante o jogo e não altera retroativamente chunks antigos.

**Fauna ambiente:** o serviço experimental adiciona coelhos, raposas, lobos, cabras e sapos em áreas próximas de viajantes, escolhendo espécies a partir do bioma efetivamente amostrado pelo terreno (deserto, pântano, montanhas, florestas, taigas e planícies). Mantém limite de oito animais gerenciados na área próxima de cada jogador, tenta criar no máximo um por ciclo, não força carregamento de chunks e evita áreas muito próximas de localidades mapeadas. São espécies vanilla usadas como adaptação de ecossistema; a distribuição exata ainda não é cânone e deve ser refinada com a fauna descrita nas fontes quando houver referência específica.

**Diversidade ecológica ampliada (adaptação de gameplay):** a fauna ambiente agora também considera porcos e galinhas em florestas/jungles, ovelhas e cavalos em planícies e prados, além de cavalos e galinhas em savanas. A seleção continua vinculada ao bioma amostrado e ao limite local de oito animais gerenciados por jogador. Essas espécies são animais vanilla usados como primeira representação de ecossistemas; não afirmam que cada espécie exista em todas as regiões descritas nos livros. A distribuição fina ainda depende de conferência das fontes de fauna e de testes visuais no jogo.

**Vínculos sociais:** a interação direta com um morador agora é registrada no estado persistente do jogador. O primeiro contato cria o vínculo e interações em dias diferentes aumentam a afinidade; repetir a conversa no mesmo dia não concede progresso adicional. Isso corrige a ligação que faltava entre o diálogo e o sistema de relações já existente. Uma interação válida por morador e por dia também concede 1 XP de Socialização. Os níveis de afinidade, o XP e o ritmo de progressão são mecânicas de gameplay, não relações canônicas dos livros.

### Atenção social entre habitantes

**Adaptação de gameplay:** habitantes genéricos podem ocasionalmente voltar o olhar para outro habitante próximo. A navegação e as atividades continuam sob a IA-base de aldeões; o comportamento acrescenta apenas um sinal visual discreto de percepção social, sem criar rotas, profissões ou relações canônicas.

### 8. Marcos de afinidade nas conversas

**Adaptação de gameplay:** os perfis originais de Amália, Tomás e Ivo agora têm falas próprias quando a afinidade com o jogador alcança os marcos 5 e 10. As falas são exibidas no momento em que o marco é atingido, não em toda conversa posterior. Habitantes genéricos recebem uma resposta neutra. A progressão continua limitada a uma interação por morador por dia.

**Limite de fidelidade:** nomes, personalidades, falas e marcos são conteúdo original do mod. Não são diálogos, relações ou acontecimentos atribuídos aos personagens dos livros. Os valores 5 e 10 são parâmetros de gameplay, não medidas canônicas de amizade.

### 7. Conversas contextuais — clima e período do dia

**Adaptação de gameplay:** as conversas com habitantes agora podem incluir uma observação curta sobre o ambiente imediato. Tempestades e chuva recebem comentários próprios; em tempo seco, o diálogo pode variar entre manhã e noite. A observação é complementar à saudação, aos vínculos sociais, aos ferimentos e aos rumores regionais.

**Limite de fidelidade:** essas falas são ambientação dinâmica criada para o mod. Não estabelecem costumes, crenças, horários de trabalho ou fatos meteorológicos específicos do cânone. Não alteram o clima nem concedem vantagens mecânicas.

### 6. Instrumento de exploração — Bússola de localidades

**Adaptação de gameplay:** foi criado o item `verden_world:travel_compass`, fabricável com uma bússola vanilla e quatro papéis. Ao ser usado, consulta as localidades não pendentes do atlas e informa ao jogador o destino mapeado mais próximo, a distância aproximada e a direção em oito pontos cardeais. Não teleporta, não altera o mapa e não revela localidades marcadas como pendentes. O item é uma ferramenta de navegação criada para o mod, não um objeto citado nos livros.

## Divergências e lacunas que continuam abertas

### Flerin

- **Cânone:** adobe nas moradias, mosaicos nas janelas, vasos para água da chuva, ornamentos coloridos, cactos e arbustos; zigurate Mubarak de múltiplos terraços, inscrições e relevos; cinco distritos: Real, Lóros, Khemi, Djar e Akhen.
- **Cânone de Lóros:** extremo oeste, junto à saída para Yettus; ruas estreitas de paralelepípedos, casas e lojas amontoadas, vielas escuras e uma pequena praça com fonte antiga parcialmente coberta por musgo.
- **Estado do mod:** a composição de Flerin foi refinada com adobe/argila compactada como base das moradias, janelas de vidro colorido como representação dos mosaicos, vasos de água no nível dos pátios, ornamentos coloridos e vegetação de deserto. Lóros agora tem casas mais próximas, algumas com dois pavimentos, vielas estreitas de paralelepípedos e uma pequena praça com fonte envelhecida. O zigurate mantém seis terraços escalonados, escadaria monumental e relevos de arenito; removi os blocos de ouro que não tinham apoio textual. A Câmara de Arenito/Areia está unificada como o mesmo edifício, conforme confirmação do autor, e recebeu colunata jônica estilizada à esquerda, além do salão, mesa em U, tapeçarias e abóbada.
- **Adaptação:** os blocos representam materiais e mosaicos de forma aproximada; o desenho de cada padrão, a posição exata dos vasos, a distribuição dos terraços, o traçado sinuoso das vielas e a posição da praça/fonte não são coordenadas ou projetos técnicos descritos no texto. A posição dos cinco distritos continua sendo uma planta de gameplay, respeitando as relações cardeais e de vizinhança conhecidas.

### Hjam — povoado entre as dunas

**Cânone observado:** Hjam é visto ao longe entre as dunas, com construções simples. Comerciantes viajam até o vilarejo em montarias, carregando cestos e sacolas; o comércio está ligado também a acampamentos de caravana em Yettus, com tendas compartilhadas sustentadas por paus e cordas.

**Agora:** `HjamStructures` mantém casas pequenas e simples e substitui o conjunto de lojas permanentes por tendas de comércio temporárias, com cestos, fardos e barris. O poço e as antigas lojas fixas deixaram de ser gerados no arranjo principal.

**Adaptação:** materiais, quantidade de casas, posição da área de troca e desenho das tendas. O livro não fixa uma planta nem o material exato das casas; a composição deve permanecer modesta, sem transformar Hjam numa cidade monumental.

### Hyjnottir — vilarejo sob controle de Nagdaar

**Cânone observado:** construções de rochas desgastadas, fumaça e suor no ambiente, mercado improvisado na praça, poucos comerciantes e consumidores desconfiados; o vilarejo está sob controle repressivo de Nagdaar.

**Agora:** `HyjnottirStructures` foi reduzida para um núcleo mais compacto, com casas de pedra, vias de pedra desgastada, mercado improvisado e pequenos pontos de fogo/fumaça.

**Adaptação:** distribuição das casas, edifícios de serviço e pontos de fogo. Eles não representam instituições ou estabelecimentos nomeados no livro. A atmosfera política é contexto narrativo; a arquitetura não deve receber fortificações ou monumentos não descritos.

### Suttbahr — arquitetura ainda não definida

**Cânone observado:** o Guia de Cartografia situa Suttbahr ao norte de Flerin e a leste de Veroogh, na região de transição entre esses territórios.

**Pendente:** nas passagens localizadas até agora, não há descrição arquitetônica suficiente para definir materiais, telhados, estilo urbano ou edifícios característicos. Por isso, não criei uma estrutura própria nem atribuí a Suttbahr uma estética de Flerin ou Veroogh. O marcador cartográfico permanece, mas a arquitetura aguarda fonte textual mais específica.

### Rodi — cidade dos canais

**Cânone observado:** Rodi é construída sobre canais; as fachadas são coloridas, as janelas antigas, as construções iluminadas por lamparinas penduradas em varais de ferro. Há gôndolas amarradas aos cais, pequenas pontes de madeira e uma taverna junto à água.

**Agora:** `RodiStructures` gera uma malha de canais estreitos e quarteirões com quatro casas menores cada, deixando vielas e espaços livres no miolo. As pontes agora cruzam os canais perpendicularmente, alternando madeira e pedra; as fachadas recebem sacadas com floreiras, há pontos de amarração e gôndolas decorativas, e a taverna fica junto à água. A composição também considera a descrição de barqueiros, feirantes, redes entre janelas, passagens estreitas, cais e construções baixas na saída para campos úmidos e salgueiros.

**Adaptação:** a quantidade e o traçado dos canais, a posição da taverna, a paleta exata das fachadas, a distribuição dos quarteirões e a forma dos barcos. As gôndolas são blocos decorativos, não embarcações com navegação autônoma. O texto descreve os elementos urbanos e a vida cotidiana, mas não fornece planta ou coordenadas de cada canal.

### Villaes — povoado costeiro

**Cânone observado:** o Guia de Cartografia corrige o nome para Villaes. No livro, Villaes Praianas é descrita como pequeno vilarejo à beira-mar, com cabanas de madeira, praia, grande porto com embarcações de vários tamanhos, marinheiros movimentando caixotes e uma taverna pequena e muito deteriorada.

**Agora:** `VillaesStructures` gera cabanas de madeira, caminhos de praia, cais com plataforma de carga e uma taverna deliberadamente precária.

**Adaptação e cautela cartográfica:** o nome e a posição da localidade no conjunto de dados estão marcados como GUIA, não CANON. O código procura água e praia próximas antes de desenhar o cais; se a posição do ponto no mapa estiver deslocada em relação à costa, o porto poderá precisar de reposicionamento após inspeção do mapa. O traçado do cais e a distribuição das cabanas não são coordenadas canônicas.

### Mapa, rios e localidades

O Guia de Cartografia confirma nomes e relações geográficas, mas nem todos os traçados e coordenadas do mod estão igualmente confirmados. Os próprios dados do mod classificam alguns elementos como `CANON`, `GUIA`, `MAPA`, `HIPOTESE` ou `GUIA-POS?`.

- Rio Kejne está marcado como CANON.
- Rio Synor está marcado como GUIA.
- Rio Mak está marcado como HIPOTESE.
- Rio Real, Rio Dash e Rio Údrio estão marcados como MAPA, com trechos adicionais pendentes.
- Algumas ilhas e localidades ainda têm posição provisória, por exemplo Lolity, pilares de Maariz e Grandeza.

Esses estados devem continuar visíveis na documentação e no trabalho cartográfico. A presença de um nome no mapa não torna sua coordenada exata canônica. O Guia também determina correções de nomenclatura como Villaes, Rio Synor, Motry, Floresta Verlaaf, Arena Chronyth e Pântano Nadder; os dados atuais já usam essas formas.

### Calendário

O mod já usa meses de 28 dias. Os nomes dos meses e a duração total do ano não foram inferidos automaticamente. O calendário continua numerando meses mecanicamente até que a fonte determine a estrutura completa.

### Economia e mercado

O mercado atual oferece trigo, pão, madeira e peixe em todas as regiões. Isso é apenas a primeira camada de gameplay. Os livros mostram diferenças regionais de remuneração e serviços, além de mercados, estalagens, estábulos, comerciantes, produtos e cartazes de recompensa. Ainda falta uma economia realmente regional, com catálogo de bens e serviços específicos por cidade, empregos, salários, hospedagem e transporte.

### Caravanas e circulação

O sistema de notícias simula o tempo de viagem de mensageiros e transportadores, mas isso não cria entidades físicas de comerciantes ou caravanas percorrendo as estradas. As carroças já existentes são utilizáveis pelo jogador; ainda não há uma rede de caravanas autônomas visíveis.

### Campanha e personagem livre

O mundo deve continuar permitindo personagem livre: nome e aparência definidos pelo jogador, sem dinheiro, propriedade, profissão, origem ou história predefinida. Sistemas de ficha/RPG e conteúdo narrativo não devem impor uma identidade pronta ao personagem nem substituir a liberdade do modo de mundo aberto.

## Próxima ordem de fidelidade

1. Fazer a arte própria do Mønter com o “M” dourado.
2. Revisar Flerin distrito por distrito, incluindo a inspeção visual do zigurate, das casas de adobe e dos cinco bairros.
3. Encontrar descrições adicionais de Suttbahr antes de definir sua arquitetura; revisar a posição costeira de Villaes no mapa e inspecionar Hjam, Rodi e Hyjnottir.
5. Revisar rios e posições provisórias contra o mapa cartográfico de referência.
6. Depois, expandir serviços, NPCs, mercados locais, hospedarias, estábulos, transporte e circulação física de mercadorias.

## Validação

As novas composições Veroogh, Montainezz e Jord têm verificações automatizadas de blocos e compilação. Isso confirma que o código gera os elementos esperados no modelo de mundo; não substitui inspeção visual dentro do Minecraft. Até que o mundo seja aberto e inspecionado, a qualidade visual final deve ser considerada **ainda não validada em jogo**.


### Encontros de estrada — adaptação de gameplay

`RoadEncounterService` pode criar um viajante genérico em áreas afastadas de localidades, de forma ocasional e limitada a um viajante próximo por jogador. A verificação usa o gerador de Verden, evita localidades pendentes e só considera posições em chunks já carregados, com espaço livre, chão sólido e sem fluidos. O viajante usa o perfil genérico existente e pode conversar com o jogador; não recebe nome próprio, destino, rota, história ou vínculo com personagem canônico. A aparição não afirma que exista uma estrada naquele ponto: é um encontro de viagem em área selvagem. Quando há espaço seguro, o viajante pode surgir junto de um pequeno abrigo improvisado de troncos, lã e fogueira; o abrigo só é construído em posições vazias, sobre chão sólido, e nunca substitui blocos do terreno. A estrutura é uma ambientação de gameplay, não um acampamento ou arquitetura descritos nos livros. A composição e o posicionamento ainda precisam de inspeção visual dentro do jogo.


### Licantropo — criatura documentada e encontro regional

**Cânone observado:** em *Prelúdio e Agouro*, licantropos aparecem com pelagem escura, garras, força e velocidade predatórias e capacidade de regeneração. Há uma aparição associada ao Pântano Palusfor. O texto descreve a licantropia como infecção transmitida quando o licantropo fere alguém. A vítima pode apresentar alterações antes da lua cheia; a transformação monstruosa ocorre quando a lua cheia chega. Um antídoto experimental pode interromper a infecção se administrado a tempo.

**Agora:** foi registrada a entidade hostil `verden_world:lycanthrope`, com vida, velocidade, dano e alcance superiores aos de um lobo comum, além de regeneração gradual. O encontro é raro, noturno e restrito ao entorno do Pântano Palusfor, verificando o bioma de pântano e evitando carregar chunks.

**Adaptação/provisório:** frequência, atributos, raio de encontro e regeneração por pulsos são parâmetros de gameplay. A renderização usa temporariamente o modelo e a textura agressiva de lobo do Minecraft; ainda não representa fielmente a anatomia híbrida descrita nos livros. A mordida causa infecção, não transformação imediata. A infecção é persistida para jogadores e habitantes genéricos; sintomas prévios são avisados três dias antes da lua cheia e a transformação é processada quando a data chega, inclusive se o alvo ou o chunk só voltar a carregar depois. Habitantes genéricos infectados são substituídos pelo licantropo; personagens nomeados são protegidos. O jogador recebe efeitos temporários de força, velocidade e resistência, mas a transformação visual ainda não está implementada. O dia 14 de cada mês de 28 dias como lua cheia, os efeitos do jogador e a receita do Antídoto Experimental de Franklin são adaptações de gameplay, não datas ou fórmulas fixadas pelo texto. O antídoto pode tratar a infecção antes da transformação, mas não reverte uma transformação já concluída. Não se deve interpretar a aparição como uma distribuição ampla da espécie por todo o continente.


### Ajuda direta a habitantes — adaptação de gameplay

Habitantes feridos podem receber ajuda diretamente do jogador: ao interagir com um morador que perdeu pelo menos quatro pontos de vida segurando pão, o jogador oferece uma unidade e recupera até seis pontos de vida do NPC. A ação é opcional, não substitui a conversa normal quando o morador não precisa de ajuda e não cria profissão, origem ou obrigação para o personagem do jogador. A cura por alimento e os valores numéricos são mecânicas de gameplay; não são regras médicas ou costumes estabelecidos pelos livros. A interação usa a própria entidade residente e não gera moradores extras nem altera estruturas do mundo.


### Pequenos grupos de fauna — adaptação de gameplay

Algumas espécies passivas selecionadas (coelhos, cabras, porcos, galinhas e ovelhas) podem surgir ocasionalmente em pares, em vez de aparecerem sempre isoladas. O segundo animal só é criado quando há espaço seguro, o chunk já está carregado, o bioma local é o mesmo do primeiro animal e o limite de fauna próximo do jogador ainda permite. Predadores e sapos continuam surgindo individualmente. O grupo tem no máximo dois indivíduos nesta primeira implementação.

**Limite de fidelidade:** a formação dos pares, a chance de surgimento e o limite de dois são adaptações de ambientação para o Minecraft. Não estabelecem comportamento, organização ou distribuição de espécies no cânone de Verden. A fauna continua usando espécies vanilla e precisa de inspeção visual no jogo.



### Placa direcional de estrada — adaptação funcional de gameplay

Foi adicionado o item fabricável `verden_world:road_sign`, uma placa de madeira escura que usa o editor nativo de placas do Minecraft. O jogador pode colocá-la e escrever/alterar livremente o destino, a direção, distâncias ou avisos nas linhas disponíveis. A placa é incluída no grupo criativo de Verden e pode ser fabricada com tábuas de carvalho escuro e gravetos.

**Limite de fidelidade e escopo:** o item fornece sinalização personalizável, mas não cria uma rede automática de estradas nem posiciona placas no mundo por conta própria. O atlas atual fornece localidades, não um traçado de caminhos confirmado entre elas; gerar rotas e placas automáticas agora poderia inventar conexões geográficas. A distribuição automática será retomada quando os caminhos puderem ser derivados de dados cartográficos verificados ou explicitamente aprovados pelo autor. O uso do modelo de placa vanilla escura é uma primeira identidade visual, ainda sujeita a uma textura própria e inspeção no Minecraft.


### Ensopado de viagem — adaptação de gameplay

Foi adicionado o item consumível `verden_world:travel_stew`, fabricado com tigela, carne bovina cozida, cenoura e batata. Recupera 7 pontos de fome, usa saturação 0,8 e devolve a tigela após o consumo. A receita é uma composição prática de ingredientes vanilla para dar ao jogador uma refeição preparada e portátil.

**Limite de fidelidade:** os ingredientes, valores nutricionais, nome e receita são adaptações de gameplay; não afirmam que exista essa receita, prato ou costume nos livros de Verden. O item não concede efeitos especiais nem altera a liberdade de criação do personagem. A textura atual reaproveita o ícone vanilla de ensopado de cogumelos e ainda não é arte final própria.


### Interiores domésticos de Villaes — adaptação funcional de gameplay

**Cânone observado:** Villaes é descrita como um pequeno povoado costeiro de cabanas de madeira, com praia, porto de carga e uma taverna deteriorada. A fonte sustenta o caráter simples das moradias, mas não fornece plantas internas nem lista de móveis.

**Agora:** as cabanas geradas recebem camas utilizáveis, baús para pertences, iluminação e pequenos tapetes. O mobiliário varia entre unidades; algumas recebem defumador e bancada de trabalho, outras tear ou barris. Isso cria interiores acessíveis e úteis sem transformar o povoado em uma cidade sofisticada.

**Limite de fidelidade:** camas, baús, lanternas, tapetes, defumadores, bancadas, teares e a distribuição de móveis são adaptações de gameplay, não objetos ou costumes confirmados no texto. A composição é determinística e só afeta chunks gerados/regerados; construções já existentes não são remodeladas retroativamente. A validação automatizada confirma os blocos esperados, mas a inspeção visual no Minecraft ainda é necessária.
