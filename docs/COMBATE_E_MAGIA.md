# Combate e magia: desenho do sistema

Números e reações são adaptações para Minecraft; não são cânone do Tomo.

## Ciclo de luta
1. **Pressionar:** golpes carregados enchem a postura do inimigo.
2. **Quebrar:** com a guarda quebrada o alvo quase para e recebe mais dano mágico.
3. **Combinar:** uma magia marca; um segundo elemento reage e consome a marca.
4. **Administrar:** Aura e recargas limitam a repetição; o corpo a corpo cobre o intervalo.

## Pilares
| Pilar | Regra |
| --- | --- |
| Recursos | Vida, Aura, recargas; fôlego só se a esquiva exigir |
| Atributos | Os já existentes (Força, Inteligência, Espírito etc.) |
| Armas | Lâmina: ritmo. Machado e maça: postura. Lança: alcance. Arco: marcar de longe |
| Elementos | Fogo, Luz, Som; depois Gelo, Vento, Água, Terra e Trevas |
| Inimigos | Fraqueza, resistência, postura própria e um golpe anunciado |
| Progressão | Aprender no Grimório, evoluir por uso, escolher uma especialização por escola |
| Leitura | Todo estado tem partícula e som; HUD só durante o combate |

## Entrega 1 (implementada)
| Marca + golpe | Reação | Efeito |
| --- | --- | --- |
| Fogo + Luz | Clarão | +35% de dano e alvo brilhando |
| Fogo + Som | Explosão ressonante | 50% do dano nos hostis a até 3 blocos |
| Luz + Som | Prisma | Lentidão e fraqueza por 4 s |

A ordem das marcas não importa. A marca dura 6 s. Postura máxima: 10 + metade da
vida (teto 120). Quebra: 3 s, +50% de dano mágico, depois 5 s de imunidade.

## Entrega 2 (implementada)
| Marca + golpe | Reação | Efeito |
| --- | --- | --- |
| Gelo + Fogo | Choque térmico | +35% de dano |
| Gelo + Som | Estilhaço | 15 de postura |
| Gelo + Luz | Prisma | Lentidão e fraqueza |

Fraquezas (+25%): troll e Fogo, cavaleiro renegado e Som, lobisomem e Luz, leviatã e Gelo.
Postura: troll, cavaleiro e leviatã 150%; arqueiro 60%. Armas: maça 160%, machado 140%,
alabarda 120%. Vento e Hidrocinese causam 10 de postura.

## Próximas entregas
1. Golpes anunciados dos inimigos.
2. Forma de obter o coração de dragão (Thu'um).
3. HUD de combate temporário: Aura, recargas, postura e marca do alvo.
4. Animações e modelos de conjuração; projéteis visíveis com desvio possível.
5. Esquiva, aparo, especializações e chefes com fases.
