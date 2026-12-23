# Vida cotidiana — primeira fundação

Este documento separa o que já funciona no mod do que ainda é planejamento. Nenhum item, cultivo, receita ou costume abaixo deve ser tratado como cânone literário sem uma passagem de fonte que o confirme.

## Direção

O jogador chega a Verden como uma pessoa comum, sem dinheiro, propriedade ou profissão. Flerin é o ponto de nascimento padrão atual; a seleção de região inicial poderá ser adicionada futuramente. A experiência deve permitir construir uma vida sem exigir que o jogador siga uma campanha heroica.

## Implementado nesta etapa

- Registro de quatro trilhas independentes de atividades: agricultura, culinária, pesca e coleta.
- Experiência persistida por jogador no arquivo de dados do mundo.
- Níveis derivados da experiência, sem armazenar estado redundante.
- Colher uma cultura vanilla madura concede experiência de agricultura (3 XP); quebrar mudas, colher no Criativo ou jogar fora do mundo Verden não concede progresso.
- Comando `/verden habilidades` consulta nível, XP acumulado e XP restante para o próximo nível.
- Testes puros para progressão, independência entre habilidades, XP negativo e overflow.

## Limites intencionais

- A etapa não adiciona culturas, sementes, alimentos, receitas, estações de cozinha ou blocos novos.
- Culinária, pesca e coleta estão registradas como trilhas, mas ainda não concedem experiência.
- O ganho de XP por colheita é uma regra de gameplay, não um costume canônico dos livros.
- O sistema não concede profissão automaticamente. Habilidade e profissão são conceitos separados.
- A agricultura ainda usa as culturas padrão do Minecraft; integração com cultivos próprios e calendários sazonais exige dados confiáveis sobre regiões, clima e fontes alimentares.

## Próximos passos recomendados

1. Consolidar catálogo de alimentos, plantas, bebidas e ingredientes com referências aos trechos dos livros.
2. Implementar preparo culinário a partir de ingredientes confirmados, com receitas declarativas e estações adequadas.
3. Expandir agricultura com culturas e condições regionais somente quando sustentadas pelo cânone ou explicitamente marcadas como adaptação de gameplay.
4. Depois, integrar pesca e coleta ao mesmo modelo de dados e progressão.
5. Ligar produção, armazenamento, moradores e comércio sem criar recursos ou hábitos contraditórios com a ambientação.

## Referências literárias iniciais

- *Prelúdio e Agouro*: Hejury é descrito como vilarejo de terra fértil e clima ameno, com agricultura de frutas, verduras e legumes; a produção é enviada a Jord.
- *Prelúdio e Agouro*: há referências a pão com queijo, refeições com carnes assadas, frutas silvestres e nozes, além de turuifu (xarope de frutas vermelhas com água gaseificada, morango e amora).
- *verden.txt*: há descrições de pesca com lanças improvisadas em rios, peixes assados em gravetos, pão rústico e queijo salgado.
- *verden.txt*: a Taverna Aldiva, na Floresta Brottus, é descrita com teto de madeira coberto de musgo, paredes de madeira, pequenas janelas e lareira; o interior tem mesas e cadeiras, comida e bebidas.

As referências acima são pontos de partida, não uma lista exaustiva nem autorização para inventar receitas adicionais.
