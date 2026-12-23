# Escala populacional de Verden

## População por porte

Os números abaixo são parâmetros de gameplay da adaptação Minecraft. Não são censos
canônicos dos livros. A escala acompanha o porte do povoamento: capitais têm muito mais
habitantes que cidades médias, vilas e postos isolados.

| Tipo cartográfico | Habitantes simulados | Moradias estimadas | NPCs ativos simultaneamente perto do jogador |
|---|---:|---:|---:|
| Capital | 1.400 | 420 | 36 |
| Cidade-montanha | 550 | 170 | 30 |
| Cidade insular | 650 | 200 | 30 |
| Porto insular (Maariz) | 320 | 100 | 26 |
| Vila portuária | 180 | 56 | 22 |
| Vila | 100 | 32 | 18 |
| Povoado militar / fortaleza | 160 | 50 | 22 |
| Vila insular | 60 | 20 | 16 |
| Assentamento mineiro | 110 | 35 | 16 |
| Comunidade isolada | 35 | 12 | 12 |
| Fortaleza-torre | 55 | 18 | 14 |
| Posto de torre | 18 | 6 | 10 |

## Distribuição inicial cadastrada

A primeira expansão demográfica cobre Jord, Nagdaar, Veroogh, Montainezz, Geerd,
Hyjnottir, Hejury, Okse, Suttbahr, Verfaeg, Villaes, Rodi, Hjam, Juttok, Oerr,
Cambehy, Torre de Merlim, Muzaloth, Minas de Yettus, Maariz, Ost Sirener, Grandeza,
Muros de Terror e Porto de Jord.

A soma inicial dessas localidades é de **7.598 habitantes virtuais**. Flerin não entra
nesta expansão para não interferir no trabalho paralelo dedicado à cidade. Os três
moradores iniciais de Flerin continuam sob o sistema já existente.

## Simulação e desempenho

- Cada morador tem ID estável, nome gerado de forma determinística, profissão e perfil.
- As identidades distantes ficam no catálogo virtual; não são milhares de entidades
  carregadas nem recebem ticks individuais.
- As posições são distribuídas em malha ao redor do centro cartográfico da localidade,
  com espaçamento adaptado ao porte.
- Quando o jogador se aproxima, o servidor materializa um pequeno lote de moradores
  próximos, respeitando o limite ativo da categoria.
- O ID de cada morador materializado é salvo no estado persistente do mundo para evitar
  duplicações após descarregamento e reinício.
- Os NPCs continuam usando o modelo humanoide e as texturas atualmente disponíveis;
  a variedade de skins próprias ainda será uma etapa de arte posterior.

A quantidade simulada não significa que todos os moradores estejam visíveis ao mesmo
tempo. É justamente essa separação entre população virtual e entidades próximas que
permite representar cidades populosas sem manter milhares de entidades ativas.

## Fronteira de escopo

A lista de localidades e seus tipos vem do mapa de Verden. Os números populacionais,
a distribuição de nomes, sobrenomes e profissões são adaptações de gameplay, não fatos
canônicos. Nenhum arquivo de terreno, geração ou estrutura de Flerin/Nagdaar foi alterado.
