# Painel de Verden

O comando de jogador `/verden` abre uma interface única, sem espalhar subcomandos de consulta pelo jogo.

## Abas

- **Início:** resumo da jornada, calendário e localidade mais próxima.
- **Vida:** níveis e barras de progresso das dez habilidades.
- **Mundo:** região mais próxima, distância, áreas descobertas e atalho para o Atlas.
- **Pessoa:** nome, coordenadas, moradores conhecidos e os quatro vínculos mais próximos, com nível de afinidade.
- **Pedidos:** três tarefas comunitárias iniciais, com entrega de itens, recompensas em esmeraldas e experiência na habilidade correspondente.
- **Cozinha:** caderno reservado para receitas descobertas.

## Pedidos comunitários

Os primeiros pedidos são permanentes, individuais e sem prazo. Cada um só pode ser concluído uma vez por jogador. A entrega é validada e consumida no servidor; itens não são removidos se o jogador não possuir a quantidade exigida. As conclusões são salvas no estado persistente do mundo.

- 8 pães para a estalagem: 6 esmeraldas e 35 XP de culinária.
- 16 trigos para Flerin: 5 esmeraldas e 30 XP de agricultura.
- 12 toras de carvalho para as casas: 5 esmeraldas e 30 XP de silvicultura.

O servidor envia ao cliente um retrato dos dados persistentes do jogador por payload Fabric S2C. A tela não pausa o mundo. O Atlas retorna ao painel ao ser fechado. O comando administrativo `/verden tp <local>` continua disponível apenas para operadores, como ferramenta de teste de localidades.

Os pedidos são uma primeira base de tarefas da comunidade, não um sistema de prazo diário nem uma promessa de moradores individuais com diálogos próprios.


## Relações com moradores

Ao interagir com um aldeão, o jogador registra o primeiro encontro e recebe a experiência social inicial. Voltar a conversar com o mesmo morador em dias diferentes do mundo aumenta a afinidade em um ponto por dia; interações repetidas no mesmo dia não acumulam pontos. Os vínculos são individuais por jogador e persistem no mundo, incluindo o nome personalizado do aldeão (ou sua posição como identificação, quando ele não tem nome), a afinidade e o último dia de interação.

Faixas exibidas no painel: Conhecido (1–2), Amigo (3–6), Próximo (7–13) e Confidente (14+). A aba Pessoa mostra os quatro moradores com maior afinidade. Presentes, missões pessoais e diálogos ainda não fazem parte desta primeira versão.
