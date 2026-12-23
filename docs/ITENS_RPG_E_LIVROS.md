# Itens de RPG e objetos dos livros

Este catálogo organiza a primeira leva de equipamento para o Minecraft a partir das restrições de armas e proteção do Tomo de Classes do VerdenSite. Ele é uma base de implementação, não uma lista de itens mágicos universais.

## Famílias de equipamento confirmadas no Tomo

- **Armas corpo a corpo:** adagas, machados de uma mão, espadas curtas e longas, espadas, lanças e martelos.
- **Armas à distância:** arcos e flechas, bestas e armas de fogo com pólvora (estas últimas aparecem nas restrições de subclasses de Pirata).
- **Defesa:** escudos, armaduras leves e pesadas, vestes e vestes de couro.
- **Focos e instrumentos:** cajados, varinhas, banjo mágico, flauta mágica, tambor mágico, cartas de baralho, livros de magia, papiros e pena de escritura.
- **Materiais associados:** pólvora e tinta de sangue mágico (descrita na restrição de Forfatter).

A presença de uma família na lista não significa que todos os exemplares sejam mágicos. Os instrumentos dos Bardos são obrigatórios para as respectivas subclasses; seus efeitos vêm das habilidades listadas no Tomo.

## Objetos nomeados e artefatos narrativos

- **Lumina:** espada ligada a Vindheed; manter como arma nomeada e específica, não como item inicial genérico.
- **Espada rúnica:** referência de uso específico; não presumir que qualquer jogador possa gravar ou ativar runas.
- **Tabuletas de Casthiel:** relíquias de exploração e lore, não equipamento comum.

## Como isso entra no jogo

1. A primeira abertura do mapa deve iniciar a criação da ficha: nome, raça, classe, subclasse compatível e até três perícias profissionais.
2. A seleção será validada no servidor e persistida por jogador. Fechar o mapa durante a criação não deve apagar escolhas já confirmadas.
3. A ficha exibirá CAC, CVR quando definido, HP calculado pela fórmula do Tomo, perícias escolhidas, equipamento permitido e habilidades da subclasse.
4. O inventário ganhará os itens de equipamento em etapas, começando por famílias comuns e instrumentos obrigatórios. A ficha não deve entregar automaticamente todo o equipamento de uma classe sem regra de início confirmada.
5. Itens nomeados dos livros e relíquias serão introduzidos em locais, missões ou eventos narrativos adequados, sem transformar objetos de personagens em equipamento genérico.

## Fronteira de cânone

- **Cânone confirmado:** famílias de armas/proteções, instrumentos obrigatórios e focos citados nas restrições das subclasses do Tomo.
- **Adaptação Minecraft:** modelos, receitas, durabilidade, animações, interface, forma de equipar e integração com o inventário.
- **Conteúdo específico de personagem/lore:** Lumina, espada rúnica e tabuletas de Casthiel permanecem especiais; não devem ser distribuídas como itens comuns.

Fonte estrutural: `Lukvi/VerdenSite/dados.js`, seção `CLASSES`, commit `cee4fd8ddbe661c76d5c245089f2db9f0361c843`. Consulte também `RPG_CANONICO_E_ADAPTACAO.md`.
