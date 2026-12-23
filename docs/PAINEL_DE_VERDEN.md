# Painel de Verden

O comando de jogador `/verden` abre uma interface única, sem espalhar subcomandos de consulta pelo jogo.

## Abas

- **Início:** resumo da jornada, calendário e localidade mais próxima.
- **Vida:** níveis e barras de progresso das dez habilidades.
- **Mundo:** região mais próxima, distância, áreas descobertas e atalho para o Atlas.
- **Pessoa:** nome, coordenadas e moradores conhecidos; inventário, propriedades e relações serão integrados nesta área.
- **Cozinha:** caderno reservado para receitas descobertas.

O servidor envia ao cliente um retrato dos dados persistentes do jogador por um payload Fabric S2C. A tela não pausa o mundo. O comando administrativo `/verden tp <local>` continua disponível apenas para operadores, como ferramenta de teste de localidades.

As áreas ainda não implementadas aparecem como espaços reservados identificados; não exibem saldo, receitas, pedidos ou propriedades fictícios.
