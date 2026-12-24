# Integração do pacote de mods — auditoria do lote de 24/12/2026

Este documento registra o conteúdo do arquivo `modspacs.zip` recebido em 24/12/2026 e define como o Verden-World deve organizá-lo. A auditoria foi feita pelos nomes dos arquivos e pelos manifestos `fabric.mod.json`; ela **não equivale a teste de inicialização, compatibilidade visual ou teste dentro do Minecraft**.

## Princípio de integração

Verden continua sendo a fonte de geografia, localidades, povos, clima, história e identidade visual. Mods externos podem ampliar sistemas e oferecer blocos, entidades ou estruturas, mas não redefinem o cânone. Conteúdo de gameplay que não esteja documentado em *Prelúdio* ou *Agouro* deve ser tratado como adaptação não-canônica, sem inventar ordens, religiões, povos, personagens ou acontecimentos.

- Manter os JARs de terceiros originais e intactos.
- Fazer integração por código, tags, datapacks e configurações autorais do Verden, respeitando cada licença.
- Nunca copiar modelos, texturas, sons, estruturas NBT ou outros assets protegidos para dentro do Verden.
- Não habilitar geradores concorrentes por padrão.
- Validar em mundos descartáveis antes de aprovar qualquer perfil combinado; nunca usar um save principal como bancada de teste.

## Inventário por função

### Terreno, biomas e estações

- Terralith (`terralith`) — ampliação de biomas e terreno.
- Biomes O' Plenty (`biomesoplenty`) — biomas adicionais.
- Dynamic Trees (`dynamictrees`) — crescimento arbóreo dinâmico.
- Serene Seasons (`sereneseasons`) — sazonalidade visual e ambiental.

**Diretriz:** a geografia e os biomas de Verden são autorais e devem continuar reconhecíveis. Terralith e Biomes O' Plenty alteram a composição do mundo; não devem ser ativados juntos sem validar a fonte de biomas, os climas, as tags e a distribuição regional. Dynamic Trees precisa de mapeamento por espécie/região. Serene Seasons ainda não está sincronizado ao calendário de Verden.

### Estruturas e geração de estradas

- Dungeons and Taverns (`mr_dungeons_andtaverns`).
- Towns and Towers (`t_and_t`).
- Moog's Voyager Structures (`mvs`).
- Structory (`structory`).
- Mo' Structures (`mostructures`).
- YUNG's Better Dungeons (`betterdungeons`).
- RoadWeaver (`roadweaver`).
- Country Roads (`countryroads`).

**Diretriz:** estruturas externas são conteúdo adicional de exploração, não substitutos de capitais, cidades ou locais descritos nos livros. A seleção deve considerar biomas, distância entre estruturas, densidade, relevo, regiões reservadas e colisão com as 58 localidades. RoadWeaver, Country Roads e a rede autoral do Verden não devem disputar o mesmo corredor. Cada gerador de estrada precisa de perfil isolado até existir mediação comprovada.

### Construção, decoração e vida cotidiana

- Macaw's Bridges (`mcwbridges`), Doors (`mcwdoors`) e Furniture (`mcwfurnitures`).
- Amendments (`amendments`), Supplementaries (`supplementaries`).
- Village Taverns (`village_taverns`).
- [Let's Do] Beachparty (`beachparty`).
- Carry On (`carryon`), RightClickHarvest (`rightclickharvest`).
- Handcrafted, Another Furniture e Immersive Furniture (dependências atuais do Verden).
- Farmer's Delight Refabricated já é reconhecido pelo projeto como complemento de cozinha.

**Diretriz:** aproveitar os blocos originais para enriquecer interiores, oficinas, tavernas, mercados, pontes, portos e residências somente quando o estilo e a função combinarem com a região. Não distribuir o mesmo mobiliário em todas as culturas. Conteúdo de praia deve ficar restrito a costas e localidades adequadas; móveis não substituem a arquitetura regional autoral.

### Habitantes, tarefas e fauna

- RPG Dialogue (`rpg_dialogue`), RPG Villagers (`rpg_villagers`) e RPG Errands (`rpg_errands`) são complementos já auditados em lote anterior; este ZIP não contém esses três JARs.
- Naturalist (`naturalist`) e Mo' Animals (`moanimals`) também foram auditados em lote anterior; não aparecem neste ZIP.

**Diretriz:** não criar uma segunda população que concorra com residentes canônicos. Diálogos e tarefas precisam ser ligados a entidades específicas e a atividades coerentes com a localidade. Fauna externa precisa de distribuição por bioma, limites de população e prevenção de competição com `WildlifePopulationService`.

### Combate, magia e progressão

- Archers (`archers`), Armory (`armory_rpgs`), Arsenal (`arsenal`), Paladins (`paladins`), Rogues (`rogues`), Wizards (`wizards`).
- Runes (`runes`), Relics (`relics_rpgs`), Skill Tree (`skill_tree_rpgs`), Pufferfish's Skills (`puffish_skills`).
- Spell Engine (`spell_engine`), Spell Power (`spell_power`), Better Combat (`bettercombat`), Combat Roll (`combat_roll`), Critical Strike (`critical_strike`).

**Diretriz:** são opções de sistema para o jogador. Não converter nomes de classes em ordens, castas, religiões ou organizações canônicas sem apoio textual. Magia, runas, relíquias e equipamentos precisam ser conciliados com os limites e descrições do material de Verden; conteúdos genéricos devem permanecer explicitamente não-canônicos.

### Atmosfera, interface, transporte e ferramentas

- AmbientSounds (`ambientsounds`), Sound Physics Remastered (`sound_physics_remastered`), Sounds (`sounds`), Immersive Melodies (`immersive_melodies`).
- EnhancedVisuals (`enhancedvisuals`), Subtle Effects (`subtle_effects`), Particle Rain (`particlerain`), Falling Leaves (`fallingleaves`).
- JourneyMap (`journeymap`), Immersive Aircraft (`immersive_aircraft`), WorldEdit (`worldedit`).
- Better Third Person, FirstPerson, NotEnoughAnimations, Eating Animation, Dynamic Crosshair, Dynamic Lights, LambDynamicLights, Continuity, Animatica, WaveyCapes.
- ImmediatelyFast e Not Enough Crashes.

**Diretriz:** efeitos de áudio, clima e partículas devem reforçar o ambiente sem substituir o desenho sonoro ou os acontecimentos próprios de Verden. JourneyMap é ferramenta do jogador, não substitui o Atlas autoral. Immersive Aircraft exige avaliação de tom, disponibilidade regional e impacto de mobilidade antes de ser integrado à progressão do mundo. WorldEdit é ferramenta administrativa, não conteúdo de geração.

## Dependências ausentes no ZIP

Os manifestos declaram dependências que não aparecem entre os 80 arquivos recebidos:

| Mod que precisa | Dependência ausente | Requisito declarado |
|---|---|---|
| LambDynamicLights | `lambdynlights_runtime` | `>=4.8.12+1.21.1` |
| Biomes O' Plenty | `glitchcore` | `>=2.1.0.0` |
| Biomes O' Plenty | `terrablender` | `>=4.1.0.0` |
| Deeper and Darker | `kyaniteportals` | `*` |
| JourneyMap | `commonnetworking` | `>=1.0.16-1.21` |
| Trinkets | `cardinal-components-base` | `>=3.0.0-0` |
| Trinkets | `cardinal-components-entity` | `>=3.0.0-0` |
| Macaw's Diagonal Fences | `diagonalblocks` | `*` |
| Lithostitched | `apollib` | `>=1.2.0` |
| Serene Seasons | `glitchcore` | `>=2.1.0.0` |

O pacote também contém duas cópias byte a byte idênticas de Fabric API `0.116.19+1.21.1`; manter apenas uma.

Os manifestos de Moonlight, MRU e Sounds exigem Fabric Loader `>=0.20.1`. O projeto declara atualmente `0.18.5` em `gradle.properties`; portanto, a versão do Loader do perfil final precisa ser elevada e validada antes de considerar este conjunto inicializável.

## Estado de validação

- Arquivo ZIP: 80 JARs enumerados; manifestos Fabric inspecionados.
- Dependências: ausências listadas acima; duplicata do Fabric API identificada.
- Licenças: os campos `license` dos manifestos foram registrados durante a auditoria; isso não substitui a leitura de cada licença antes de redistribuir ou adaptar qualquer conteúdo.
- Geração: nenhum dos novos geradores foi validado visualmente no Minecraft neste lote.
- Próxima etapa: fechar o perfil de dependências, separar perfis de worldgen, mapear blocos/entidades por função e só então implementar integrações regionais específicas.

