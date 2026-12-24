# Decisões do sistema de personagem

## Decisões confirmadas pelo autor

Estas regras são decisões de produto para o Sistema de Personagem de Verden-World e prevalecem sobre propostas anteriores incompatíveis.

| Tema | Decisão |
|---|---|
| Nível geral | Ilimitado, sem nível máximo fixo |
| Atributos | Pontos livres distribuídos manualmente pelo jogador |
| Redistribuição | Permitida por meio de um item específico consumível |
| Morte | Não remove XP, níveis, pontos de atributo, habilidades ou maestrias |

## Regras obrigatórias de implementação

### Nível geral ilimitado
- Implementação inicial: XP acumulado para o nível N = 100 × (N − 1)²; o nível é derivado por raiz inteira e armazenado com precisão arbitrária (`BigInteger`).
- Cada nível acima do primeiro concede 1 ponto livre de atributo. Esse é o primeiro balanceamento funcional e pode ser ajustado em testes de jogo.
- Não implementar um teto de nível como 100, 200 ou outro valor fixo.
- A progressão deve continuar após qualquer marco de nível.
- A curva de XP deve crescer de maneira sustentável, sem tornar os primeiros níveis excessivamente lentos nem permitir evolução trivial nos níveis altos.
- O nível deve ser derivado do XP total, evitando armazenar XP e nível como valores independentes que possam divergir.
- A implementação deve usar aritmética segura (long, verificações de overflow e saturação defensiva) para saves de longa duração. Um limite técnico de representação numérica não deve ser apresentado como nível máximo de gameplay.
- XP do personagem, XP vanilla do Minecraft e XP das habilidades de atividades devem permanecer economias distintas.

### Distribuição livre de atributos
- Os pontos concedidos para atributos ficam disponíveis para distribuição manual na ficha.
- O jogador escolhe quais atributos aumentar; não há distribuição automática baseada em classe, raça, arma ou atividade.
- A interface deve mostrar pontos disponíveis, valores atuais e efeitos derivados antes da confirmação.
- O servidor valida toda alteração; o cliente nunca decide ou persiste os valores definitivos.
- A concessão de 1 ponto por nível e a curva 100 × (N − 1)² estão implementadas como parâmetros de gameplay. Os efeitos descritos na seção “Efeitos dos atributos” são coeficientes próprios do mod, nunca valores canônicos. O balanceamento pode ser revisado com testes de jogo.

### Redistribuição por item
- A redistribuição não é gratuita pela interface.
- Uma operação de redistribuição exige um item próprio, consumido pelo servidor somente depois de validar a operação.
- A falha de validação não pode consumir o item nem alterar a ficha.
- A redistribuição altera a distribuição dos pontos de atributo, mas não apaga XP, nível, habilidades, maestrias, magias aprendidas, conquistas ou histórico.
- O item foi definido como **Selo de Reorientação**, com ícone pixel art próprio e consumo validado pelo servidor. Receita de sobrevivência implementada: 1 Eco Fragmentado (Echo Shard), 2 ametistas, 2 lingotes de ouro, 2 lápis-lazúli e 1 papel. A receita é desbloqueada ao obter um Echo Shard. O custo é uma adaptação de gameplay, não um elemento canônico dos livros.

### Morte sem perda de progressão
- Morrer não remove XP de personagem, nível, pontos livres, atributos distribuídos, habilidades, maestrias, magias aprendidas, títulos ou conquistas.
- Não criar penalidade de morte própria para o sistema de personagem.
- As consequências normais configuradas pelo Minecraft/modpack (por exemplo, drops de inventário) permanecem independentes; não devem ser confundidas com perda de progressão.

## Separação dos sistemas existentes

O projeto já possui progressão de atividades (PlayerProgress / SkillProgress), ficha de RPG baseada no catálogo canônico e progressão de habilidades/magias. Essas partes não são intercambiáveis:

- **Nível geral do personagem:** progressão ampla e ilimitada, implementada em sistema próprio com XP persistente e nível derivado.
- **Atributos:** pontos distribuíveis livremente; primeira camada implementada e integrada a combate, vida, Aura, mobilidade e afinidade social.
- **Habilidades de atividades:** a progressão cozy existente, atualmente com níveis próprios limitados a 10 e marcos de maestria próprios. Não alterar esse limite por inferência a partir da decisão de nível geral ilimitado.
- **Ficha canônica:** raça, classe, subclasse e perícias são dados da referência RPG e devem continuar fiéis ao catálogo canônico. A liberdade de distribuir atributos não remove escolhas canônicas nem cria restrições de equipamento.
- **Magias e habilidades de classe:** aprendizado e uso devem continuar respeitando o catálogo canônico; atributos poderão influenciar cálculos quando houver regra de gameplay validada.

## Efeitos dos atributos — adaptação de gameplay

Os efeitos abaixo são coeficientes próprios do mod para tornar a distribuição útil no Minecraft. Eles **não** são regras atribuídas ao Tomo nem alteram a ficha canônica. Todos usam saturação para impedir crescimento descontrolado:

| Atributo | Efeito no jogo | Limite |
|---|---|---|
| Força | Dano corpo a corpo +1% por ponto | +50% |
| Destreza | Velocidade de ataque +0,5% por ponto | +25% |
| Vitalidade | Vida máxima +0,5 por ponto | +40 |
| Inteligência | Dano mágico +0,5% e custo de Aura −0,5% por ponto | +25% em cada efeito |
| Sabedoria | Reduz 1 tick do intervalo de regeneração de Aura por ponto | mínimo de 40 ticks (2 s) |
| Espírito | Aura máxima +2 por ponto | +100 |
| Agilidade | Velocidade de movimento +0,5% por ponto | +25% |
| Carisma | Afinidade diária adicional +1 a cada 10 pontos, em interações já limitadas a uma por dia | +3 |

Força, Destreza e Agilidade usam modificadores persistentes identificados pelo namespace do mod. Vitalidade soma vida máxima sem substituir a fórmula de HP do Tomo. Inteligência, Sabedoria e Espírito atuam no fluxo autoritativo de habilidades/Aura do servidor. Carisma só altera a afinidade diária com moradores, sem multiplicar XP Social.

Os valores são parâmetros iniciais de balanceamento, cobertos por `CharacterAttributePolicyChecks`; devem ser reavaliados em testes de jogo. A redistribuição remove e reaplica os modificadores imediatamente.

## Persistência e segurança

- Todos os dados pertencentes ao personagem devem ser persistidos por UUID no estado do mundo.
- Morte, respawn, reconexão e reinicialização do servidor não podem reiniciar nem reduzir a progressão.
- Migrações de save devem preservar dados antigos; ausência de novos campos deve produzir valores iniciais seguros.
- Operações de distribuição e redistribuição são autoritativas no servidor e devem ser atômicas.
- Testes de núcleo devem cobrir progressão além do antigo nível 100, distribuição de pontos, redistribuição válida/inválida, consumo atômico do item e preservação integral após morte/respawn.

## Ordem de implementação

1. Definir e testar a curva ilimitada de XP e o modelo de pontos disponíveis.
2. Persistir XP geral, nível derivado, atributos distribuídos e pontos livres.
3. Integrar a ficha e a interface /verden para consulta e distribuição manual.
4. Implementar o item de redistribuição com validação e consumo atômico.
5. Integrar atributos aos cálculos de vida, combate, defesa, magia e atividades sem contradizer o cânone.
6. Garantir explicitamente que morte/respawn não modifica nenhum dado de progressão.
7. Balancear com testes de jogo e manter os sistemas de atividades e ficha canônica separados.

## Estado

A primeira implementação do núcleo já está na branch: XP geral separado, curva ilimitada com `BigInteger`, 1 ponto por nível, distribuição livre validada no servidor, tela de desenvolvimento no painel Pessoa, selo consumível com ícone pixel art próprio e integração do nível à fórmula canônica de HP. A primeira camada dos oito atributos também está conectada: modificadores de combate/mobilidade, vida, dano mágico, custo/regeneração/capacidade de Aura e afinidade diária. Os coeficientes são adaptações de gameplay e têm testes puros; ainda exigem validação de build e balanceamento em cliente. O selo possui receita de sobrevivência com ingrediente raro (Echo Shard), desbloqueada ao obter esse item. A validação visual e de balanceamento em jogo continua pendente.

Este documento registra as quatro decisões confirmadas e separa as regras do autor das adaptações de gameplay. O núcleo de progressão e a primeira camada de efeitos dos oito atributos estão implementados; o balanceamento final, a origem do Selo em sobrevivência e a inspeção visual no cliente Minecraft continuam pendentes.
