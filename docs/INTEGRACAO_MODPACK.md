> **Atualização:** o Country Roads foi retirado do perfil a pedido do dono; o que este documento diz sobre usá-lo não vale mais. Veja `modpack/README.md`.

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
- Moog's Voyager Structures (`mvs`).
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
- Handcrafted, Another Furniture e Immersive Furniture (dependências atuais declaradas pelo Verden).
- Farmer's Delight Refabricated já é reconhecido pelo projeto como complemento de cozinha.

**Diretriz:** aproveitar os blocos originais para enriquecer interiores, oficinas, tavernas, mercados, pontes, portos e residências somente quando o estilo e a função combinarem com a região. Não distribuir o mesmo mobiliário em todas as culturas. Conteúdo de praia deve ficar restrito a costas e localidades adequadas; móveis não substituem a arquitetura regional autoral.

### Habitantes, tarefas e fauna

- RPG Dialogue, RPG Villagers e RPG Errands são complementos auditados em lote anterior; não aparecem neste ZIP.
- Naturalist e Mo' Animals também foram auditados em lote anterior; não aparecem neste ZIP.

**Diretriz:** não criar uma segunda população que concorra com residentes canônicos. Diálogos e tarefas precisam ser ligados a entidades específicas e a atividades coerentes com a localidade. Fauna externa precisa de distribuição por bioma, limites de população e prevenção de competição com o serviço de fauna do Verden.

### Combate, magia e progressão

- Archers, Armory, Arsenal, Paladins, Rogues e Wizards.
- Runes, Relics, Skill Tree e Pufferfish's Skills.
- Spell Engine, Spell Power, Better Combat, Combat Roll e Critical Strike.

**Diretriz:** são opções de sistema para o jogador. Não converter nomes de classes em ordens, castas, religiões ou organizações canônicas sem apoio textual. Magia, runas, relíquias e equipamentos precisam ser conciliados com os limites e descrições do material de Verden; conteúdos genéricos devem permanecer explicitamente não-canônicos.

### Atmosfera, interface, transporte e ferramentas

- AmbientSounds, Sound Physics Remastered, Sounds e Immersive Melodies.
- EnhancedVisuals, Subtle Effects, Particle Rain e Falling Leaves.
- JourneyMap, Immersive Aircraft e WorldEdit.
- Better Third Person, FirstPerson, NotEnoughAnimations, Eating Animation, Dynamic Crosshair, Dynamic Lights, LambDynamicLights, Continuity, Animatica e WaveyCapes.
- ImmediatelyFast e Not Enough Crashes.

**Diretriz:** efeitos de áudio, clima e partículas devem reforçar o ambiente sem substituir o desenho sonoro ou os acontecimentos próprios de Verden. JourneyMap é ferramenta do jogador, não substitui o Atlas autoral. Immersive Aircraft exige avaliação de tom, disponibilidade regional e impacto de mobilidade antes de ser integrado à progressão do mundo. WorldEdit é ferramenta administrativa, não conteúdo de geração.

## Dependências externas ausentes no lote

A revisão dos manifestos e dos conteúdos embutidos nos JARs separa dependências realmente ausentes das bibliotecas já empacotadas dentro de outros mods.

| Mod que precisa | Dependência ausente | Requisito declarado |
|---|---|---|
| Biomes O' Plenty | `glitchcore` | `>=2.1.0.0` |
| Biomes O' Plenty | `terrablender` | `>=4.1.0.0` |
| Serene Seasons | `glitchcore` | `>=2.1.0.0` |
| Deeper and Darker | `kyaniteportals` | `*` |

As seguintes dependências declaradas foram encontradas embutidas nos JARs do próprio lote e **não** devem ser baixadas em duplicidade: `lambdynlights_runtime` em LambDynamicLights, `commonnetworking` em JourneyMap, `cardinal-components-base/entity` em Trinkets, `diagonalblocks` em DiagonalFences e `apollib` em Lithostitched. A auditoria também identificou módulos auxiliares empacotados em seus mods-pai. O ZIP contém duas cópias byte a byte idênticas de Fabric API; o pacote de prévia mantém somente uma.

## Dependências declaradas pelo próprio Verden-World

O JAR compilado nesta etapa declara `fabric-api`, `handcrafted`, `another_furniture`, `immersive_furniture` e `geckolib >=4.9.6` como dependências obrigatórias. Nenhuma das quatro últimas está no lote atual. Handcrafted, Another Furniture e Immersive Furniture são integrações de mobiliário e podem ser investigadas para se tornarem opcionais com fallback seguro; não remover suas dependências do manifesto sem primeiro confirmar que todas as referências de classes/blocos estão protegidas. GeckoLib é usado diretamente pelas classes cinematográficas de Lys e precisa continuar presente ou ser isolado de forma compatível antes de ser opcionalizado.

## Loader e Java

Os manifestos de Moonlight, MRU e Sounds exigem Fabric Loader `>=0.20.1`. O perfil do modpack deve usar um Loader que satisfaça esse requisito e Java 21. O valor configurado no projeto/Gradle não substitui a verificação do Loader instalado na instância do jogador.

## Perfil de worldgen — regras antes de habilitar

1. Verden conserva a geração das 58 localidades canônicas e sua rede viária principal.
2. Não habilitar simultaneamente dois geradores externos para a mesma função sem um teste comparativo em mundos separados.
3. Terralith e Biomes O' Plenty devem ser tratados como perfis alternativos até a compatibilidade de biomas ser medida.
4. Dynamic Trees recebe mapeamento regional por espécie; não substituir indiscriminadamente todas as árvores.
5. Country Roads pode atuar em vilas externas compatíveis; não presumir que reconhece as localidades do Verden, que são geradas diretamente pelo chunk generator.
6. RoadWeaver permanece com geração automática desativada no perfil fornecido, evitando uma segunda rede concorrente.
7. Estruturas externas não podem ocupar regiões reservadas nem substituir capitais e marcos canônicos.
8. Cada perfil precisa de seed de teste própria, relatório de estruturas e inspeção visual.

## Estado de validação

- ZIP recebido: 80 JARs originais extraídos e auditados; duas cópias idênticas de Fabric API reduzidas a uma no pacote de prévia.
- Dependências: quatro ausências externas reais identificadas; bibliotecas embutidas não devem ser duplicadas.
- Dependências do Verden: quatro mods ausentes no lote (três de mobiliário e GeckoLib).
- CI do branch: verificações do núcleo, compilação e prévias automatizadas passaram no run registrado em 24/12/2026.
- Ainda não validado: inicialização do perfil completo, renderização de mobiliário, geração combinada de biomas/estruturas, rotas e interiores dentro do cliente Minecraft.
- Próxima entrega técnica: reduzir dependências obrigatórias de mobiliário somente após auditoria de todas as referências; preservar GeckoLib até existir isolamento seguro; fechar as quatro dependências externas e gerar novo ZIP somente quando o perfil puder ser inicializado.
