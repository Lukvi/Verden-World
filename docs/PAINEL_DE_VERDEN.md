# Painel de Verden

O comando de jogador `/verden` abre uma interface única, sem espalhar subcomandos de consulta pelo jogo.

## Abas

- **Início:** resumo da jornada, calendário, localidade mais próxima e até dois anúncios ativos/futuros da região.
- **Vida:** níveis, barras de progresso e bônus de maestria das dez habilidades de atividade do mod (camada cozy, separada das regras de classe do RPG de mesa). Cada habilidade recebe +1 XP por recompensa nos níveis 3, 6 e 9 (até +3 XP).
- **Mundo:** região mais próxima, distância, áreas descobertas e atalho para o Atlas.
- **Pessoa:** nome, coordenadas, moradores conhecidos e os quatro vínculos mais próximos, com nível de afinidade.
- **Pedidos:** três tarefas comunitárias iniciais, com entrega de itens, recompensas em Mønters e experiência na habilidade correspondente.
- **Cozinha:** caderno reservado para receitas descobertas.
- **RPG:** códice navegável das classes e subclasses do Tomo.

## Pedidos comunitários

Os primeiros pedidos são permanentes, individuais e sem prazo. Cada um só pode ser concluído uma vez por jogador. A entrega é validada e consumida no servidor; itens não são removidos se o jogador não possuir a quantidade exigida. As conclusões são salvas no estado persistente do mundo.

- 8 pães para a estalagem: 6 Mønters e 35 XP de culinária.
- 16 trigos para Flerin: 5 Mønters e 30 XP de agricultura.
- 12 toras de carvalho para as casas: 5 Mønters e 30 XP de silvicultura.

O servidor envia ao cliente um retrato dos dados persistentes do jogador por payload Fabric S2C. A tela não pausa o mundo. O Atlas retorna ao painel ao ser fechado. O comando administrativo `/verden tp <local>` continua disponível apenas para operadores, como ferramenta de teste de localidades.

Os pedidos são uma primeira base de tarefas da comunidade, não um sistema de prazo diário nem uma promessa de moradores individuais com diálogos próprios.


## Relações com moradores

Ao interagir com um aldeão, o jogador registra o primeiro encontro e recebe a experiência social inicial. Voltar a conversar com o mesmo morador em dias diferentes do mundo aumenta a afinidade em um ponto por dia; interações repetidas no mesmo dia não acumulam pontos. Os vínculos são individuais por jogador e persistem no mundo, incluindo o nome personalizado do aldeão (ou sua posição como identificação, quando ele não tem nome), a afinidade e o último dia de interação.

Faixas exibidas no painel: Conhecido (1–2), Amigo (3–6), Próximo (7–13) e Confidente (14+). A aba Pessoa mostra os quatro moradores com maior afinidade. Presentes, missões pessoais e diálogos ainda não fazem parte desta primeira versão.


## Habitantes com aparência de jogadores

Flerin recebe três moradores iniciais persistentes: **Amália**, **Tomás** e **Ivo**. Eles usam uma entidade própria baseada na IA social e na navegação de aldeões, mas são renderizados com o modelo humanoide de jogador do Minecraft e skins individuais em formato 64×64. Os nomes e perfis permanecem associados à entidade quando o mundo é salvo e carregado.

Cada perfil mantém dados separados da aparência: ocupação, temperamento, interesses, estilo de conversa e falas próprias. Ao interagir, o morador responde com uma saudação coerente com sua personalidade; quando a afinidade cresce, passa a usar uma fala de reencontro. Isso cria uma base para rotinas, preferências, diálogos ramificados, memória por jogador e relações pessoais. A afinidade atual continua sendo individual por jogador e reaproveita o registro persistente da aba Pessoa.

As primeiras rotinas diárias também estão implementadas: Amália alterna entre o ponto de trabalho da padaria, a praça e sua casa; Tomás visita os campos, descansa e passa pela praça; Ivo segue para a oficina, encontra os moradores na praça e retorna para casa. Os horários usam o relógio do mundo e os habitantes caminham até os destinos usando navegação. Os pontos de trabalho são aproximações de gameplay dentro da planta experimental de Flerin, não coordenadas canônicas. Os três perfis e suas ocupações são conteúdo inicial de gameplay, não afirmações sobre personagens do cânone literário. A primeira implementação ainda usa a navegação, agenda e interação vanilla de aldeões; árvores de diálogo com escolhas, memória de assuntos já conversados, animações exclusivas, roupas por estação e rotinas personalizadas serão desenvolvidos depois. O modelo atual usa a silhueta clássica de jogador; suporte a braços slim pode ser acrescentado como variação de perfil.


## Ficha de personagem e equipamento

A ficha de personagem já pode ser aberta pela aba Pessoa do painel e é individual/persistente, com nome, raça, classe, subclasse e até três perícias profissionais validadas pelo servidor. O cálculo de HP segue a fórmula documentada no Tomo quando os dados necessários existem; raças sem CVR definido não recebem um valor inventado.

**Equipamento é livre no Minecraft.** Raça, classe e subclasse não restringem armas, proteções, ferramentas ou instrumentos. As listas de equipamento do catálogo de RPG servem apenas como referência temática para a criação de itens. A ficha define identidade e habilidades, não permissões de inventário.

A tela de criação/edição e o salvamento da ficha estão implementados. A integração automática do Atlas com um fluxo de primeira abertura ainda pode ser refinada.


## Agenda local

A tela Início consulta os acontecimentos persistentes do mundo e exibe apenas os que pertencem à região da localidade mais próxima. Ocorrências ativas são destacadas; futuras mostram o dia de início. A ausência de anúncios é mostrada explicitamente. Operadores podem abrir o formulário Novo aviso na mesma tela para publicar uma adaptação de gameplay; o servidor valida os campos. A consulta e a publicação usam o fluxo do painel, sem criar comandos ou uma segunda interface. Consulte [Sistema de acontecimentos](SISTEMA_DE_EVENTOS.md).


### Notícias regionais e quadros físicos
A agenda da aba Início agora distingue avisos locais de notícias recebidas por caravana, navio mercante ou viajantes. O prazo de chegada depende da distância entre os centros regionais; notícias ainda em trânsito não aparecem antes da hora. Moradores podem comentar notícias já recebidas. Quadros físicos em localidades com praça/largo estruturado abrem o mesmo painel `/verden`.


### Mercado e pedidos situacionais
A aba Mundo mostra estoque e preço regional de nove mercadorias: trigo, pão, madeira, peixe, ensopado de viagem, cenoura, frango assado, couro e caixote. As cotações mudam com o dia, estoque transacionado e eventos locais; compra e venda de uma unidade são feitas no próprio painel, em duas páginas. O formulário de operador permite classificar novos acontecimentos (comunidade, comércio, viagem, descoberta, clima ou aviso geral). A aba Pedidos pode exibir uma necessidade temporária gerada por um evento ativo ou pela escassez semanal de estoque na região. Os moradores iniciais também alteram seus destinos de rotina em resposta a eventos locais de Flerin.


### Atlas e diário de descobertas
Quando aberto pela aba Mundo do painel, o atlas recebe o registro de localidades descobertas pelo jogador. Marcadores e nomes registrados ganham uma marca visual própria, e a localidade selecionada informa se já foi registrada no diário. O mapa aberto diretamente pelo item de mapa continua disponível sem exigir sincronização do painel; nesse caso, não apresenta um estado pessoal que o servidor ainda não enviou.

### Rotinas dos figurantes
Além das agendas individuais de Amália, Tomás, Ivo e Lina, figurantes genéricos próximos às localidades agora alternam deslocamentos de atividade, convivência em pontos públicos e pausas. Viajantes recebem um percurso curto de gameplay. Eventos de comércio, comunidade, viagem e descoberta atraem habitantes para áreas públicas; chuva, tempestade e eventos de clima interrompem seus deslocamentos. Esses pontos e horários são adaptações, não residências ou profissões canônicas. O serviço só consulta localidades e chunks carregados.
