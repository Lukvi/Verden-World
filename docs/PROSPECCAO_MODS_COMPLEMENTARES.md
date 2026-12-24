# Prospecção de mods complementares — Verden-World

**Alvo técnico:** Minecraft Java 1.21.1, Fabric, Java 21.  
**Estado:** lista de avaliação; nenhum candidato abaixo está aprovado para o perfil principal até inspeção do JAR, dependências, licença e teste em mundo descartável.

O objetivo não é acumular mods redundantes. O Verden-World deve coordenar o conjunto: detectar presença, fornecer datapacks/configurações autorais, conectar atividades aos sistemas próprios e evitar duplicação de worldgen, economias e rotinas de NPCs.

## Próxima leva prioritária para baixar e inspecionar

| Prioridade | Mod | Contribuição | Observações |
|---|---|---|---|
| Alta | [RPG Villagers](https://modrinth.com/mod/rpg-villagers) + [RPG Dialogue](https://modrinth.com/mod/rpg-dialogue) + [RPG Errands](https://modrinth.com/mod/rpg-errands) | Nomes, conversas entre habitantes, reputação, pousadas, recados e tarefas diárias. | Ecossistema modular; requer RPG Dialogue. Licença ARR: usar JAR original intacto, sem copiar conteúdo. Avaliar convivência com residentes do Verden. |
| Alta | [Naturalist](https://modrinth.com/mod/naturalist) | Fauna terrestre, aquática e pequenos animais, com comportamentos e variantes. | Fabric 1.21.1 confirmado; licença Custom. Inspecionar termos e tabela de spawn. |
| Alta | [More Animals](https://modrinth.com/mod/moanimals) | Aves, gaivotas, patos e pequenos elementos de fauna. | Fabric 1.21.1; MIT. Comparar espécies e spawns com Naturalist para evitar excesso. |
| Alta | [Mo' Structures](https://modrinth.com/mod/mo-structures) | Castelos, ruínas, mini-masmorras e estruturas com lore. | Fabric 1.21.1; LGPL-3.0-only; requer Architectury API. Testar densidade e posicionamento. |
| Alta | [YUNG's Better Dungeons](https://modrinth.com/mod/yungs-better-dungeons) | Reformula masmorras e adiciona catacumbas, fortalezas de mortos-vivos e cavernas de aranhas. | Fabric 1.21.1; LGPL-3.0-only. Validar sobreposição com Structory e MVS. |
| Média-alta | [Repurposed Structures](https://modrinth.com/mod/repurposed-structures-fabric) | Variações de estruturas vanilla por bioma, incluindo fortalezas na selva. | Fabric 1.21.1; LGPL-3.0-only. |
| Média-alta | [Serene Seasons](https://modrinth.com/mod/serene-seasons) | Estações, mudanças de folhagem, temperatura, neve e crescimento de plantações. | Fabric 1.21.1; ARR; requer GlitchCore + Fabric API. Adaptar às zonas climáticas canônicas de Verden. |
| Média-alta | [Let's Do: Farm & Charm](https://modrinth.com/mod/HJetCzWo) | Agricultura aprofundada, fertilização, irrigação, espantalhos, cochos, carrinhos e cozinha rural. | Fabric 1.21.1; licença Custom. Comparar com Farmer's Delight antes de selecionar ambos. |
| Média | [Small Ships](https://modrinth.com/mod/small-ships) | Barcos maiores, veleiros, docas, construção e reparo de navios. | Fabric 1.21.1; ARR. Útil para rotas marítimas e comércio, se encaixar na geografia e lore. |
| Média | [Map Atlases](https://www.curseforge.com/minecraft/mc-mods/map-atlases) | Atlas cartográfico físico baseado em mapas vanilla. | Fabric 1.21.1; GPL-3.0. Avaliar integração com mapa e bússola do Verden. |
| Média | [OhSit](https://modrinth.com/project/cTFSG2fX) ou [Sitting+](https://www.curseforge.com/minecraft/mc-mods/sitting/files/5939915) | Mais poses e animações de descanso para jogadores. | Escolher um só após teste. OhSit é LGPL-3.0-only e requer PlayerAnimator; Sitting+ tem licença ARR. |
| Média | [Immersive Furniture](https://modrinth.com/modpack/immersive-furniture) | Móveis customizáveis, estados interativos, iluminação e biblioteca comunitária. | Fabric 1.21.1; GPL-3.0-only. Testar duplicação com Handcrafted e Another Furniture. |

## Alternativas de NPCs e missões — escolher uma linha

- [Mebahel's RPG — Villager Quests & Companions](https://modrinth.com/mod/mebahels-rpg-villager-quests-and-companions): quests com escolhas, companheiros recrutáveis, contratos repetíveis, diário e editor. Fabric 1.21.1; ARR e dependência Mebahel's API. Alternativa ao conjunto RPG Villagers/Errands.
- [Talkbox](https://modrinth.com/mod/talkbox): diálogos ramificados, quests, trocas, relações e cutscenes. Suporte declarado a 1.21.1 e Fabric, mas é recente e ARR; precisa de inspeção técnica.
- [RPG Villagers + RPG Errands]: mais próximo de vida cotidiana de aldeia, reputação e pequenas tarefas recorrentes.

O Verden já possui entidades de residentes, rotinas, população e economia regional. Nenhum mod de NPC deve substituir esses sistemas sem comparação técnica. Preferir integrar conversas/tarefas a residentes ou usar NPCs externos em papéis separados.

## Outras opções para estudo

- [Sprout & Soil](https://www.curseforge.com/minecraft/mc-mods/sprout-and-soil): 40 culturas, 12 árvores frutíferas e mais de 100 pratos; Fabric 1.21.1. Avaliar sobreposição com Farmer's Delight e Farm & Charm.
- [Animal Husbandry](https://modrinth.com/project/animalhusbandry): cuidados, saúde, genética, alimentação e reprodução animal; confirmar release exata, licença e dependências.
- [CreatureCorner](https://modrinth.com/mod/creaturecorner/): pombos, aves, borboletas, sapos e fauna menor; LGPL-3.0-only. Confirmar build 1.21.1 e compatibilidade com Naturalist/More Animals.
- [Soundscape](https://modrinth.com/project/soundscape): discos de ambiente e música temática; Fabric 1.21.1, ARR. Verificar política de áudio e distribuição do JAR.
- [Coinage](https://modrinth.com/mod/coinages) e [Notches Currency](https://modrinth.com/mod/notches-currency/): sistemas de moedas/lojas. Não adicionar ambos: Verden já possui o Monter e sistemas de mercado/economia regional. Só avaliar se houver integração sem criar moedas concorrentes.
- [KJ Animation](https://www.curseforge.com/minecraft/mc-mods/kj-animation): animações de corpo inteiro para jogadores; Fabric 1.21.1 e LGPLv3. Avaliar compatibilidade com PlayerAnimator, GeckoLib e animações existentes.

## Regras de seleção e compatibilidade

1. Baixar versões Fabric exatas para 1.21.1; não presumir compatibilidade a partir de versões Forge/NeoForge.
2. Inspecionar o manifesto Fabric, dependências, licença embutida, arquivos de dados, NBTs, modelos, texturas e tags.
3. Nunca copiar conteúdo ARR, ND ou assets com licença custom sem permissão expressa. Incluir JAR original intacto somente quando os termos permitirem.
4. Evitar empilhar geradores de estruturas/estradas sem plano de distribuição e testes de densidade.
5. Escolher no máximo uma solução principal por função quando houver sobreposição (NPC/quests, economia, estações, culinária, animações).
6. Testar em instância e mundo descartáveis; não usar o save principal.
7. O Verden-World coordena a compatibilidade do lado dele: APIs, eventos, tags, datapacks, configs e detecção. Não modificar JARs externos protegidos.
8. Registrar versão inspecionada, licença, dependências, decisão e resultado dos testes no catálogo.

## Fontes consultadas

Páginas oficiais Modrinth/CurseForge vinculadas nos nomes dos mods acima. Esta prospecção identifica candidatos; não significa que os mods foram baixados, instalados, testados em conjunto ou aprovados para distribuição.
