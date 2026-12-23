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

### Efeitos, alcance e feedback
- **Raio de Luz:** traço luminoso entre conjurador e alvo, faíscas no percurso, clarão e som cristalino no impacto.
- **Bola de Fogo:** rastro de chamas e fumaça, explosão visual no impacto, queimadura e som de disparo/impacto.
- **Cura:** partículas de coração e brilho ascendente, acompanhados por som suave.
- Habilidades direcionadas exigem linha de visão: blocos sólidos impedem atingir entidades atrás deles.
- A regeneração e a sincronização da Aura funcionam mesmo quando o jogador está no Nether ou no End; o estado continua persistido por jogador.

### Limites desta etapa
- As outras habilidades canônicas aparecem no grimório, mas ficam marcadas como **em adaptação** e não podem ser aprendidas até receberem um efeito funcional.
- A validação, o consumo de Aura e a aplicação dos efeitos são feitos no servidor.
- Os feitiços ainda são resolvidos instantaneamente: o rastro visual representa o percurso, mas não é um projétil físico que possa ser interceptado.
- Ainda faltam aprendizado com NPCs/Mestres, economia própria de Mønters, progressão/recuperação mais elaborada e efeitos específicos para as demais habilidades.
- Equipamentos continuam livres: nenhuma classe bloqueia o uso de armas, armaduras ou ferramentas.
