# Itens de RPG e objetos dos livros

Este catálogo reúne famílias de equipamento e objetos de Verden para ampliar o inventário do Minecraft. As referências do RPG de mesa ajudam a identificar a estética e os tipos de itens, mas **não serão convertidas em restrições de equipamento**.

## Regra fundamental de equipamento no Minecraft

- Qualquer personagem pode usar qualquer arma, proteção, ferramenta ou instrumento.
- Raça, classe e subclasse não bloqueiam itens, não exigem proficiência para equipar e não impedem combinações diferentes.
- As descrições de armas e proteções no catálogo do RPG são referências de ambientação, não regras de permissão.
- Instrumentos mágicos e focos podem ter habilidades especiais próprias, mas não são obrigatórios para equipar ou jogar.

## Famílias de itens para o inventário

- **Armas corpo a corpo:** adagas, machados, espadas curtas e longas, espadas, lanças e martelos.
- **Armas à distância:** arcos, flechas, bestas e armas de fogo com pólvora.
- **Defesa:** escudos, armaduras leves e pesadas, vestes e vestes de couro.
- **Focos e instrumentos:** cajados, varinhas, banjo, flauta, tambor, cartas de baralho, livros de magia, papiros e pena de escritura.
- **Materiais e ferramentas:** pólvora, componentes de escrita e materiais de fabricação associados a esses itens.

Essas famílias não são exclusivas de nenhuma classe. A aparência, receitas, durabilidade e efeitos dos itens serão implementados no Minecraft; os efeitos mágicos só serão atribuídos quando houver fundamento nas habilidades ou nos livros.

## Objetos nomeados e artefatos narrativos

- **Lumina:** espada ligada a Vindheed. É uma arma nomeada que pode aparecer como descoberta narrativa.
- **Espada rúnica:** referência a equipamento específico; não presumir que qualquer runa ou efeito possa ser reproduzido sem fonte.
- **Tabuletas de Casthiel:** relíquias de exploração e lore, que podem ser encontradas em ruínas, igrejas ou locais ligados à história.

## Grimório de Verden — primeira implementação

O item **Grimório de Verden** já pode ser fabricado com livro, fragmento de ametista, tinta e pena. Ao usá-lo, abre um compêndio portátil que permite consultar classes, subclasses e habilidades registradas no Tomo, sem precisar abrir o painel central.

- A interface é de consulta: não concede habilidades nem altera a ficha.
- O catálogo apresenta os textos de habilidade disponíveis no cânone, preservando diferenças entre caminhos.
- As categorias de aprendizado do grimório (Iniciais, Médios, Avançados e Outras), a aprendizagem por Mønters/Mestre e a execução real de feitiços ainda não estão implementadas. Não são simuladas por uma lista inventada.
- A receita é uma adaptação de crafting do Minecraft, não uma receita canônica dos livros.

## Criação de personagem e ficha

1. Na primeira entrada do jogador no mundo, se ainda não existir ficha salva, a criação será aberta automaticamente.
2. Depois de criada, a ficha poderá ser aberta novamente pelo painel para consulta e edição, ou recriada do zero mediante confirmação.
3. A ficha inclui raça, classe, subclasse e até três perícias profissionais; o nome visual do jogador continua sendo o nome da conta, salvo futura opção explícita de nome de personagem.
4. Toda seleção será validada no servidor e persistida por jogador.
5. A ficha exibirá os atributos conhecidos no Tomo, incluindo CAC, CVR quando definido e HP calculado pela fórmula publicada.
6. Editar ou recriar a ficha não apagará inventário, construções, exploração, relações com moradores nem habilidades de atividades.
7. Equipamento fica livre: o jogador pode equipar qualquer item independentemente da ficha.
8. Fechar a tela durante a criação não confirmará uma ficha incompleta; ao entrar novamente, a criação será apresentada outra vez.

## Fronteira de cânone

- **Referências do RPG:** nomes de classes, habilidades, famílias de equipamento e descrições preservadas no catálogo.
- **Adaptação Minecraft:** modelos, receitas, durabilidade, animações, interface, combate e integração com inventário.
- **Conteúdo específico de personagem/lore:** Lumina, espadas rúnicas e tabuletas permanecem objetos especiais, mas podem ser obtidos conforme a progressão narrativa.

Fonte estrutural: `Lukvi/VerdenSite/dados.js`, seção `CLASSES`, commit `cee4fd8ddbe661c76d5c245089f2db9f0361c843`. Consulte também `RPG_CANONICO_E_ADAPTACAO.md`.


## Sistema de Aura e habilidades — primeira adaptação jogável

Esta etapa inaugura a camada de habilidades utilizáveis. Os números abaixo são **balanceamento provisório do Minecraft**, não valores publicados no RPG de mesa.

### Recurso de Aura
- Reserva inicial e máxima: **100 Aura**.
- Regeneração passiva: **1 Aura a cada 4 segundos** (15 por minuto).
- A Aura é persistida por jogador e sincronizada com o HUD.
- Não há regeneração acumulada enquanto a reserva já está cheia.
- Ações sem Aura suficiente não são executadas e não consomem recurso.

### Slots e controles
- Quatro espaços persistentes para habilidades aprendidas.
- O grimório permite solicitar aprendizado e equipar uma habilidade em um dos quatro espaços.
- Teclas padrão: **Z, X, C e V** para executar os espaços 1–4.
- Aprender as três primeiras habilidades adaptadas custa esmeraldas como substituto provisório de Mønters; o custo é pago uma única vez.

### Habilidades com execução inicial
| Habilidade do Tomo | Adaptação Minecraft | Custo | Recarga |
| --- | --- | ---: | ---: |
| Raio de Luz | Dano mágico direcionado, com partículas de luz | 15 Aura | 2 s |
| Bola de Fogo | Dano mágico e queimadura no alvo | 22 Aura | 4 s |
| Cura | Recupera 6 pontos de vida do usuário | 18 Aura | 5 s |

Os danos e a cura acima são valores de conversão para Minecraft; não substituem os dados de dados/dano do RPG. A identificação e o texto original das habilidades continuam vindo do catálogo do Tomo.

### Limites desta etapa
- As outras habilidades canônicas aparecem no grimório, mas ficam marcadas como **em adaptação** e não podem ser compradas/equipadas até receberem um efeito funcional.
- A validação e o consumo são feitos no servidor.
- Ainda faltam a interface completa de gerenciamento dos quatro espaços, aprendizado com NPCs/Mestres, economia própria de Mønters, efeitos avançados, área/linha de visão, animações específicas, custos variáveis por categoria e sistema de progressão/recuperação mais elaborado.
- Equipamentos continuam livres: nenhuma classe bloqueia o uso de armas, armaduras ou ferramentas.


## Objetos nomeados incorporados ao inventário

A primeira leva de objetos específicos dos livros foi registrada como conteúdo de inventário:

- **Lumina:** espada associada a Trinity e à técnica Vindheed. No Minecraft, usa atributos-base de espada de diamante como adaptação de combate; não recebe automaticamente um ataque mágico ou a habilidade Vindheed.
- **A Virtuosa:** espada rúnica de Hethephéres, com atributos-base de espada de ferro como adaptação. A Runa da Fúria não é concedida pelo simples ato de possuir/equipar a arma.
- **Cilindro de pressão de Dan:** item representativo dos cilindros de vapor/gás pressurizado usados em seu equipamento mecânico. Como adaptação de gameplay, é consumível e libera um impulso de pressão em área, empurrando entidades próximas que possam ser deslocadas, sem causar dano nem destruir blocos. Consome uma unidade e tem recarga de 100 ticks.
- **Dardo explosivo de Dan:** item representativo da munição disparada pelo mecanismo no punho esquerdo. Como adaptação de gameplay, funciona como ataque de curto alcance: causa 7 pontos de dano direto e 2 de dano em área; também empurra entidades não vivas deslocáveis. Ao atingir blocos, só quebra materiais com dureza até 1,5, sem entidade de bloco e respeitando a permissão de construção. Consome uma unidade e tem recarga de 24 ticks. Possui receita própria.

Os quatro itens são registrados e aparecem no grupo criativo de Verden, mas **não possuem receita, não são entregues ao jogador no início e não são distribuídos aleatoriamente**. Isso evita transformar equipamento de personagens específicos em loot comum. Os modelos atuais reutilizam ícones vanilla como placeholders visuais; arte própria, efeitos especiais e obtenção narrativa ainda faltam.

## Itens de viagem e expedição observados em Prelúdio

- **Poção de cura:** frasco de líquido vermelho usado por Trinity para tratar ferimentos leves no início da história. No Minecraft, recupera dois corações por uso; a quantidade é uma adaptação de gameplay. Não possui receita nem distribuição inicial.
- **Ração militar:** alimento levado por Caesar durante a expedição. Foi implementado como comida simples; nutrição e saturação são parâmetros de gameplay. Não possui receita nesta etapa.


## Segunda leva de itens extraídos dos livros

- **Poção Ferticilios:** poção avermelhada vendida como tratamento de ferimentos e recuperação de vitalidade. A implementação recupera quatro corações e aplica regeneração por dez segundos; números e duração são adaptações de gameplay.
- **Pó de fada:** substância luminosa usada na lamparina da oficina secreta de Dan. O item existe no inventário; iluminação, consumo e receitas ainda não foram implementados.
- **Caderno de couro negro:** caderno encontrado por Dan e Trinity na sala secreta. É um artefato narrativo sem interação por enquanto; não foi inventada uma função para seu conteúdo.
- **Adaga de lâmina curva:** arma descrita entre os objetos de Marie. Usa atributos de espada curta como adaptação de combate, sem afirmar origem ou propriedades mágicas.

Os quatro itens ficam disponíveis no grupo criativo, sem receitas ou distribuição automática.

## Conteúdo narrativo adicional

- **Binky:** cavalo nomeado nos livros. O item de invocação é uma ferramenta exclusivamente criativa para teste/encenação; não cria localização canônica nem disponibilidade em sobrevivência.
- **Coroa drenadora de vitalidade:** artefato ligado ao episódio do elfo. Está registrada como item narrativo, sem atributos, maldição ou drenagem implementados até que os detalhes mecânicos sejam definidos a partir do texto.


## Blocos inspirados nos cenários

- **Lamparina de pó de fada:** bloco luminoso colocável inspirado na lamparina da oficina secreta de Dan. É uma adaptação de construção; não consome pó de fada nem presume uma receita descrita no livro.
- **Cristal luminoso de âmbar:** bloco decorativo com luz própria para representar os cristais/veios luminosos da mina subterrânea. Disponível para construção, sem geração automática em uma mina ainda não posicionada no mapa.


A lamparina de pó de fada também recebeu uma receita de fabricação de gameplay (pó de fada, pepitas de ferro e tocha). Essa receita é uma conveniência de jogo, não uma receita atribuída aos livros.


## Cozinha e comércio — expansão de gameplay

O **Ensopado de viagem** agora possui dez receitas alternativas de bancada: carne bovina, frango, coelho, porco, carneiro, bacalhau, salmão e peixe tropical cozidos, além de duas versões de legumes. As versões com proteína combinam tigela, proteína, cenoura e batata; a versão vegetal usa beterraba, cenoura e batata. As variações produzem o mesmo item; são opções de conveniência culinária, não pratos ou receitas atribuídos aos livros. O caderno de cozinha do painel /verden apresenta os ingredientes e informa que o ensopado também pode ser negociado no mercado regional.

O painel regional agora oferece nove mercadorias (trigo, pão, madeira, peixe, ensopado, cenoura, frango assado, couro e caixote), com compra e venda em duas páginas de cinco linhas no máximo. Preços, estoque e disponibilidade são sistemas de gameplay.


## Integração de economia com habilidades

Aprender habilidades já implementadas no sistema de Aura agora custa Mønters, a moeda de Verden. O servidor verifica e remove o item `verden_world:monter`; esmeraldas vanilla não são aceitas como substitutas. Os valores de aprendizagem são adaptações de gameplay e não preços ou regras monetárias descritos nos livros.

Ajudar um morador ferido com alimento também fortalece o vínculo com aquele personagem e concede experiência de Social uma vez por dia por morador. Essa progressão é uma mecânica de convivência, não uma relação canônica estabelecida pelos livros.

## Exploração e progressão cotidiana

A primeira visita a cada célula de 64×64 blocos no mundo de Verden concede 3 XP de Exploração e é salva no progresso individual. O painel usa esse registro para exibir quantas áreas o jogador já descobriu. O tamanho da área e a recompensa são parâmetros de gameplay, não medidas ou recompensas estabelecidas pelo cânone.

## Habilidades ligadas às atividades do mundo

A progressão cotidiana reconhece várias ações, sem exigir profissão escolhida:
- Culturas maduras quebradas desenvolvem **Agricultura** (+4 XP).
- Troncos desenvolvem **Silvicultura** (+3 XP).
- Blocos marcados como mineráveis por picareta desenvolvem **Mineração** (+2 XP).
- Folhas e flores coletadas desenvolvem **Coleta** (+1 XP).
- Alimentar animais com um item válido de reprodução/desenvolvimento, quando não estão em período de reprodução, desenvolve **Cuidado de animais** (+3 XP).
- O primeiro encontro com um aldeão (incluindo os residentes de Verden, que usam a IA de aldeão) registra o contato e concede **Socialização** (+8 XP). Um novo dia de convivência concede +2 XP, enquanto interações repetidas no mesmo dia não repetem a recompensa.

Os valores são adaptações de gameplay. A exploração permanece em serviço separado: a primeira visita a cada célula de 64×64 blocos concede 3 XP e é persistida.


## Objetos decorativos e expansão de atividades

O **Caixote de madeira** é um bloco decorativo de gameplay, fabricável com tábuas. Não tem inventário nem representa um móvel ou objeto citado nos livros. O ensopado de viagem ganhou receitas de porco, carneiro, salmão e legumes; são variações de conveniência, não receitas canônicas. O mercado passou a negociar também cenouras, frango assado, couro e caixotes, com paginação no painel para acessar todas as nove mercadorias. Caixotes decorativos também aparecem junto aos quadros comunitários e em áreas de comércio/armazenamento de Flerin, Jord e Porto de Jord.
