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

Implementado:
- modelo imutável de progresso por habilidade;
- catálogo de dez habilidades sem classe obrigatória;
- curva de níveis, XP parcial e limite no nível 10;
- persistência por UUID no estado salvo do Overworld;
- XP inicial por atividades reais: colher plantações maduras, cortar troncos, minerar blocos da categoria de picareta e coletar folhas/flores;
- aviso discreto na barra de ação quando uma habilidade sobe de nível;
- comando `/verden habilidades` para consultar níveis e XP;
- verificações automatizadas do núcleo sem dependência de Minecraft.

Valores atuais de XP por ação:
- colheita madura: 4 XP em Agricultura;
- tronco: 3 XP em Silvicultura;
- bloco minerável por picareta: 2 XP em Mineração;
- folhas ou flores: 1 XP em Coleta.

Ações realizadas no Criativo não concedem XP. O progresso é salvo no mundo e permanece associado ao UUID do jogador.

Ainda por implementar:
- XP para pesca, culinária, artesanato, cuidado de animais, exploração e socialização;
- interface própria de habilidades;
- profissões opcionais, ferramentas especializadas, receitas e vantagens;
- balanceamento dos valores após testes prolongados no jogo.

As recompensas são pequenas de propósito. O objetivo é reconhecer atividades que o jogador já gosta de fazer, sem transformar o cotidiano cozy numa rotina de grind.
