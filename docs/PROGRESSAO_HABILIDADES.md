# Progressão de habilidades

## Princípio

O personagem não escolhe uma classe no início e não recebe uma profissão imposta. As habilidades crescem conforme o jogador pratica atividades no mundo. Isso permite combinar vida cotidiana e RPG: alguém pode cultivar, cozinhar, pescar, explorar, cuidar de animais e também minerar, sem bloquear caminhos de progressão.

## Habilidades previstas

- Agricultura
- Coleta e forrageamento
- Pesca
- Culinária
- Artesanato
- Mineração
- Silvicultura
- Cuidado de animais
- Exploração
- Social

A lista é conteúdo de gameplay, não uma afirmação sobre profissões ou instituições canônicas de Verden.

## Curva atual

O modelo técnico possui 11 estados, do nível 0 ao nível 10. O XP total necessário para alcançar cada nível é:

| Nível | XP total |
|---:|---:|
| 0 | 0 |
| 1 | 100 |
| 2 | 300 |
| 3 | 600 |
| 4 | 1.000 |
| 5 | 1.500 |
| 6 | 2.100 |
| 7 | 2.800 |
| 8 | 3.600 |
| 9 | 4.500 |
| 10 | 5.500 |

O nível é sempre derivado do XP total, e o progresso é limitado ao nível 10. O modelo é imutável e independente de Minecraft, o que permite testar a curva sem carregar o jogo.

## Estado da implementação

Implementado no núcleo Java:
- modelo imutável de progresso por habilidade;
- catálogo de dez habilidades sem classe obrigatória;
- ganho de XP, cálculo de nível e progresso parcial;
- limite de nível e validação de valores inválidos;
- verificações automatizadas sem dependência de Minecraft.

Ainda não integrado:
- salvar os dados no perfil persistente do jogador;
- conceder XP a partir de ações reais (colheita, pesca, cozinha, mineração etc.);
- interface de habilidades e feedback de evolução;
- profissões opcionais, ferramentas especializadas, receitas e vantagens.

Essas integrações devem ser adicionadas em etapas, com recompensas pequenas e sem transformar o jogo cozy numa rotina de grind.
