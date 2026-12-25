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
- XP por colher plantações maduras, cortar troncos, minerar blocos, coletar folhas/flores, alimentar animais, conhecer aldeões, explorar áreas novas, pescar, fabricar itens e produzir alimentos;
- exploração registrada em células de 64 × 64 blocos, com cada área recompensada uma única vez por jogador;
- primeira chegada a cada localidade nomeada do mapa registrada individualmente, com raio baseado na área construída e limite de 512 localidades por jogador;
- primeiro dia de visita preservado no diário de exploração; saves antigos mantêm as descobertas sem inventar uma data retroativa;
- última localidade descoberta e dia da visita exibidos na página inicial do painel `/verden`;
- aba `Viagem` no painel `/verden`, com as oito descobertas mais recentes e suas datas; a lista é uma janela do histórico persistente, não substitui nem limita o total salvo;
- limite de 65.536 células descobertas por jogador, com recuperação determinística e limitada de dados persistidos para evitar crescimento ilimitado do save;
- primeiro encontro com cada aldeão registrado por UUID (+8 XP); novo dia de convivência concede +2 XP, sem repetir recompensas no mesmo dia;
- fabricação de itens por jogadores desenvolve Artesanato; obtenção de itens com componente de alimento por fabricação/smelt desenvolve Culinária;
- aviso discreto na barra de ação quando uma habilidade sobe de nível ou desbloqueia maestria;
- maestria automática nos níveis 3, 6 e 9 de cada habilidade: cada marco concede +1 XP em futuros ganhos daquela habilidade (até +3 XP por recompensa);
- consulta de níveis, XP e bônus de maestria na aba Vida do painel `/verden`;
- verificações automatizadas do núcleo para curva de XP e descoberta de áreas, incluindo limites de coordenadas negativas.

Valores atuais de XP por ação:
- colheita madura: 4 XP em Agricultura;
- tronco: 3 XP em Silvicultura;
- bloco minerável por picareta: 2 XP em Mineração;
- folhas ou flores: 1 XP em Coleta;
- alimentar animal adulto com item aceito por ele: 3 XP em Cuidado de Animais;
- primeiro encontro com cada aldeão: 8 XP em Socialização;
- descobrir uma nova área de 64 × 64 blocos: 3 XP em Exploração;
- descobrir pela primeira vez uma localidade nomeada e não pendente: 10 XP em Exploração;
- fabricar item não alimentício: 2 XP em Artesanato por resultado fabricado;
- produzir alimento por crafting ou smelting: 3 XP em Culinária por resultado produzido;
- recolher uma pescaria com itens: 4 XP em Pesca.

Ações realizadas no Criativo não concedem XP. O progresso, as áreas descobertas e os primeiros encontros ficam salvos por jogador no estado persistente do mundo.

Ainda por implementar:
- balanceamento dos valores após testes prolongados no jogo;
- interface própria de habilidades;
- escolhas de especialização e vantagens de gameplay específicas por habilidade;\n- profissões opcionais, ferramentas especializadas e receitas;
- balanceamento dos valores após testes prolongados no jogo.

As recompensas são pequenas de propósito. O objetivo é reconhecer atividades que o jogador já gosta de fazer, sem transformar o cotidiano cozy numa rotina de grind.

## Separação entre progressão cozy e RPG canônico

As dez habilidades de atividade deste mod (agricultura, coleta, pesca, culinária, artesanato, mineração, silvicultura, cuidado animal, exploração e socialização) são uma camada própria de simulação cozy. Seus níveis e bônus de maestria (+1 XP por marco nos níveis 3, 6 e 9) **não são classes, subclasses nem regras importadas do RPG de mesa**.

O sistema de personagem do RPG canônico é separado: raça, classe, subclasse, até três perícias e habilidades próprias da classe/subclasse. Seus dados estão em `data/verden_world/rpg/canon.json` e são consultados pela aba RPG. A integração de ficha, combate e poderes ainda será implementada respeitando esse catálogo.
