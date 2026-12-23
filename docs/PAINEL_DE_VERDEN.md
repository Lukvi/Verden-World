# Painel de Verden

O comando de jogador `/verden` abre uma interface única, sem espalhar subcomandos de consulta pelo jogo.

## Abas

- **Início:** resumo da jornada, calendário e localidade mais próxima.
- **Vida:** níveis e barras de progresso das dez habilidades.
- **Mundo:** região mais próxima, distância, áreas descobertas e atalho para o Atlas.
- **Pessoa:** nome, coordenadas e moradores conhecidos; inventário, propriedades e relações serão integrados nesta área.
- **Pedidos:** três tarefas comunitárias iniciais, com entrega de itens, recompensas em esmeraldas e experiência na habilidade correspondente.
- **Cozinha:** caderno reservado para receitas descobertas.

## Pedidos comunitários

Os primeiros pedidos são permanentes, individuais e sem prazo. Cada um só pode ser concluído uma vez por jogador. A entrega é validada e consumida no servidor; itens não são removidos se o jogador não possuir a quantidade exigida. As conclusões são salvas no estado persistente do mundo.

- 8 pães para a estalagem: 6 esmeraldas e 35 XP de culinária.
- 16 trigos para Flerin: 5 esmeraldas e 30 XP de agricultura.
- 12 toras de carvalho para as casas: 5 esmeraldas e 30 XP de silvicultura.

O servidor envia ao cliente um retrato dos dados persistentes do jogador por payload Fabric S2C. A tela não pausa o mundo. O Atlas retorna ao painel ao ser fechado. O comando administrativo `/verden tp <local>` continua disponível apenas para operadores, como ferramenta de teste de localidades.

Os pedidos são uma primeira base de tarefas da comunidade, não um sistema de prazo diário nem uma promessa de moradores individuais com diálogos próprios.
