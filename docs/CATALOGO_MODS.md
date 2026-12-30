> **Atualização:** o Country Roads foi retirado do perfil a pedido do dono; o que este documento diz sobre usá-lo não vale mais. Veja `modpack/README.md`.

## 14. Estradas orgânicas — Country Roads 1.0.0-beta.22 (JAR inspecionado)

- Arquivo recebido e inspecionado: `countryroads-1.0.0-beta.22-1.21.1-fabric.jar`. Manifesto: mod ID `countryroads`, versão `1.0.0-beta.22+1.21.1-fabric`, Fabric, Minecraft `>=1.21 <=1.21.1`, Java 21 e Fabric API. Não declara dependências adicionais obrigatórias.
- A versão recebida contém uma ponte medieval em Litematic e sete definições JSON de adereços: banco, fardos de feno, carroça de feno, carroça perdida, marco, esconderijo e santuário de beira de estrada.
- As tags de estrutura estão presentes no JAR, mas vêm vazias por padrão: `countryroads:villages`, `countryroads:not_villages` e `countryroads:destinations`. O Verden poderá acrescentar IDs de estruturas próprias por datapack, sem editar o JAR.
- O mod oferece caminhos que acompanham o relevo, pontes, túneis, passarelas e ligações entre aldeias; também inclui colocação manual de caminhos por estacas. A documentação upstream declara compatibilidade com Towns and Towers e outros geradores.
- **Licença verificada diretamente no JAR:** `LicenseRef-All-Rights-Reserved`. O texto permite uso no jogo, inclusão do JAR original e intacto em modpacks com crédito a Profet e link para a página oficial do CurseForge, e modificações apenas para uso próprio não distribuído. Proíbe redistribuir o JAR ou versões modificadas e apresentar qualquer parte como trabalho próprio. Portanto, o Verden não copiará nem incorporará código, assets ou arquivos do Country Roads.
- **Limite de integração:** as cidades canônicas do Verden são desenhadas diretamente por `VerdenChunkGenerator`, não são `StructureStart`. Portanto, não podem ser adicionadas às tags `countryroads:villages` ou `countryroads:destinations` sem uma futura camada de estruturas registradas. Não prometer conexões automáticas do Country Roads com Flerin, Jord ou as demais cidades.
- **Perfil escolhido:** Country Roads fica responsável somente pelas estradas secundárias entre vilas externas reconhecidas pelo mod (incluindo Towns and Towers, conforme a compatibilidade documentada). O Verden conserva sua malha principal e as ruas internas das localidades canônicas. RoadWeaver permanece instalado, mas sua previsão automática fica desligada no perfil fornecido para evitar uma segunda rede.
- **Configuração autoral:** `modpack/config/countryroads.json` reduz o alcance para 650 blocos, mantém pontes e sinalização, preserva ruas internas, desliga campos e acampamentos aleatórios e reduz adereços. As configurações de worldgen do Country Roads são copiadas para cada mundo na primeira inicialização; instalar antes de criar o mundo.
- **Estado:** JAR, licença e recursos identificados; configurações de coordenação adicionadas. Compatibilidade visual e segurança de rotas perto das cidades ainda dependem de teste em mundo descartável.


## 15. Interiores e mobiliário — Handcrafted 4.0.3 (JAR inspecionado)

- Arquivo recebido: `handcrafted-fabric-1.21.1-4.0.3.jar`. Manifesto: mod ID `handcrafted`, versão `4.0.3`, Minecraft `>=1.21`, Fabric API e Resourceful Lib `>=3.0.0`.
- O JAR contém um grande catálogo de mobiliário e decoração: cadeiras, bancos, sofás, mesas, escrivaninhas, armários, gavetas, prateleiras, camas e acabamentos, com modelos, texturas, receitas e sons. Não contém estruturas NBT prontas.
- **Licença verificada na página oficial (Terrarium License v1):** arquivos classificados como Code (incluindo recursos em `data/`, configurações, documentação e fontes) seguem MIT; todo o restante é All Rights Reserved. Assim, modelos, texturas, sons e demais assets visuais do JAR não podem ser copiados ou redistribuídos pelo Verden sem permissão. A inclusão do mod original e intacto no modpack deve preservar a atribuição e a distribuição oficial.
- **Plano seguro:** detectar Handcrafted como companheiro opcional; permitir que estruturas e interiores próprios do Verden referenciem blocos do mod somente quando ele estiver instalado; manter uma alternativa vanilla/Verden quando ausente. Não copiar modelos, texturas, sons ou código compilado do JAR.
- **Estado:** JAR e manifesto inspecionados; compatibilidade no Verden e teste in-game ainda não concluídos.

## 16. Agricultura e culinária — Farmer's Delight Refabricated 3.3.0 (JAR inspecionado)

- Arquivo recebido: `FarmersDelight-1.21.1-3.3.0+refabricated.jar`. Manifesto: mod ID `farmersdelight`, versão `1.21.1-3.3.0+refabricated`, Minecraft `>=1.21 <=1.21.1`, Fabric Loader `>=0.19` e Fabric API.
- O JAR inclui culturas, ingredientes, alimentos, utensílios, blocos e estações de preparo, receitas, loot tables, tags e integrações opcionais com EMI/REI/JEI. Há cinco pequenos NBTs de compostagem usados por casas de vilas.
- **Licença verificada diretamente no JAR:** MIT License, copyright 2020 Vectorwing. Exige manter o aviso de copyright e a licença em cópias ou partes substanciais. O arquivo de licença também identifica trechos de lógica derivados de NeoForge sob LGPL 2.1; arquivos individuais podem conter outros avisos, que devem ser respeitados.
- **Plano de integração:** adicionar detecção opcional de `farmersdelight`; planejar receitas, bancadas, atividades de cozinha, colheitas e comércio sem exigir o mod como dependência obrigatória. Recursos MIT podem ser adaptados após conferir avisos por arquivo; qualquer conteúdo de terceiros permanece sujeito à licença própria.
- **Estado:** JAR, manifesto e licença inspecionados; integração no código/datapack e teste in-game ainda não concluídos.

## 17. Estruturas atmosféricas — Structory 1.3.9 (JAR inspecionado; assets protegidos)

- Arquivo recebido: `Structory_1.21.x_v1.3.9.jar`. Manifesto: mod ID `structory`, versão `1.3.9`, Fabric, Minecraft `>=1.21` e Fabric API base.
- O JAR contém conteúdo próprio de geração de estruturas e peças NBT, além de definições de worldgen, pools, processadores, tags e loot tables. Não foi feita extração, cópia, adaptação ou análise de peças/arte.
- **Licença lida diretamente em `license.txt` (Stardust Labs License, última alteração indicada: 5 fev. 2023):** permite distribuir o mod original e não modificado dentro de modpacks públicos, desde que seja creditado e acompanhado de link; proíbe redistribuir o mod isoladamente ou distribuir versões modificadas. A licença permite add-ons de compatibilidade sem código de Stardust Labs e permite acrescentar estruturas ou alterar a geração sem alterar as estruturas próprias do Structory. Também proíbe usar propriedades, texturas, código e outras obras de Stardust Labs para treinar, configurar, testar, depurar ou augmentar sistemas de IA.
- **Plano seguro:** manter o JAR original e intacto como companheiro opcional; qualquer compatibilidade deverá ser um datapack/add-on inteiramente autoral, sem copiar ou alterar conteúdo do Structory e respeitando a restrição explícita relativa a IA. Não usar suas estruturas como material de referência para geração ou desenvolvimento assistido por IA.
- **Estado:** manifesto e licença verificados; conteúdo protegido não será extraído nem adaptado. Compatibilidade e teste in-game ainda não concluídos.


## 18. NPCs, fauna e exploração — lote recebido e inspecionado (Minecraft 1.21.1 / Fabric)

### RPG Dialogue 1.1.4, RPG Villagers 1.3.3 e RPG Errands 1.0.3

- JARs recebidos e manifestos verificados: IDs `rpg_dialogue`, `rpg_villagers` e `rpg_errands`; todos para Minecraft `~1.21.1`, Java 21 e Fabric Loader `>=0.19.3`.
- RPG Villagers e RPG Errands exigem RPG Dialogue `>=1.0.2`; a versão recebida (1.1.4) satisfaz o requisito. Os três exigem Fabric API.
- As licenças embutidas são proprietárias/All Rights Reserved, mas concedem expressamente: dependência via API, redistribuição dos JARs oficiais sem alteração em modpacks com crédito e criação de datapacks/resourcepacks próprios para conteúdo. Não permitem extrair assets/código, modificar, renomear ou redistribuir versões alteradas.
- O texto da licença autoriza expressamente conteúdo autoral de diálogo, murmúrios, trocas e tarefas. Isso permite estudar uma integração com residentes e atividades de Verden sem copiar conteúdo do mod.
- **Plano:** primeiro mapear o formato de dados e eventos públicos; manter NPCs externos separados dos residentes canônicos até existir uma ponte validada. Verden já possui população, rotinas e economia regionais, então não criar uma segunda população concorrente.
- **Estado:** JARs e dependências verificadas; detecção de presença adicionada. Datapacks autorais e integração de gameplay ainda não implementados nem testados in-game.

### Naturalist 2.0.7 e Mo' Animals 0.2.0

- IDs `naturalist` e `moanimals`; ambos têm builds Fabric para Minecraft 1.21.1 e Java 21. Licenças declaradas nos manifestos: MIT.
- Naturalist exige Fabric API `>=0.116.4+1.21.1` e Fabric Loader `>=0.19.3`. Mo' Animals exige Architectury `>=13.0.8`, Fabric API e Loader `>=0.18.4`.
- Os JARs podem permanecer originais no perfil do modpack; qualquer adaptação de código MIT deve preservar os avisos de copyright e licença. Nenhum asset foi copiado para o Verden.
- **Plano:** comparar listas de entidades, biomas e pesos de spawn com `WildlifePopulationService`; só depois definir limites e distribuição por região. Evitar sobreposição excessiva de espécies e saturação de entidades.
- **Estado:** manifestos e dependências verificados; detecção de presença e aviso de ajuste de spawn adicionados. Balanceamento e teste in-game pendentes.

### Mo' Structures 1.6.0 e YUNG's Better Dungeons 5.1.4

- IDs `mostructures` e `betterdungeons`; ambos possuem builds Fabric para Minecraft 1.21.1.
- Mo' Structures declara Architectury `>=13.0.8` e OmegaConfig `>=1.5.1`. YUNG's Better Dungeons declara Cloth Config 15.0.140 ou superior e YUNG's API `>=5.1.3`; os JARs recebidos (Cloth Config 15.0.166 e YUNG's API 5.1.9) satisfazem esses limites.
- Licenças declaradas: Mo' Structures LGPL-3.0; YUNG's Better Dungeons e YUNG's API LGPLv3. A integração do Verden não incorpora nem modifica arquivos protegidos dos mods.
- **Plano:** testar em mundo descartável, medir densidade e conflitos com MVS, Structory, Towns and Towers e a geração própria do Verden. Não ativar todos os geradores no perfil principal antes da avaliação.
- **Estado:** manifestos, dependências e licenças declaradas verificados; detecção de presença e aviso de worldgen adicionados. Teste de geração ainda pendente.

### Bibliotecas recebidas neste lote

- Architectury 13.0.12 satisfaz os requisitos declarados por Mo' Animals, Mo' Structures e OmegaConfig.
- YUNG's API 5.1.9 satisfaz YUNG's Better Dungeons.
- Cloth Config 15.0.166 satisfaz a versão mínima declarada pelo Better Dungeons.
- OmegaConfig 1.5.1 satisfaz Mo' Structures.
- Resourceful Lib 3.0.12 satisfaz Handcrafted 4.0.3.
- Fabric API 0.116.19+1.21.1 satisfaz a versão mínima declarada pelo Naturalist.
- Resourceful Lib declara MIT no manifesto. OmegaConfig declara apenas `LICENSE` no campo de licença do manifesto e o JAR recebido não contém texto de licença identificável; confirmar os termos na fonte oficial antes de redistribuir ou adaptar.
- Não adicionar bibliotecas duplicadas ao perfil: usar uma única cópia por mod ID e respeitar a versão mais alta exigida pelo conjunto selecionado.

## 19. Estado atual das integrações externas — dezembro de 2026

- **Fauna complementar:** `WildlifePopulationService` agora contabiliza entidades `MobEntity` do grupo `CREATURE` dentro do raio de controle, em vez de contar apenas uma lista fechada de espécies vanilla. Isso faz com que criaturas passivas de Naturalist e Mo' Animals também ocupem o limite local. A geração autoral do Verden continua escolhendo espécies vanilla; os mods externos continuam responsáveis por suas próprias espécies e regras de spawn. Pesos, biomas e densidade ainda precisam de testes in-game.
- **NPCs e diálogos:** o Verden não registra bindings genéricos para `minecraft:villager`. Seus residentes herdam `VillagerEntity` e já interceptam interação para serviços próprios; um binding amplo do RPG Dialogue poderia capturar cliques destinados a residentes Verden e aldeões vanilla. O serviço de compatibilidade agora emite um aviso explícito sobre esse risco. A ponte de diálogo deve usar seleção de entidade específica e preservar a precedência dos serviços existentes.
- **Geração de mundo:** Mo' Structures, Better Dungeons, MVS, Structory e Towns and Towers permanecem detectados como complementos opcionais. A detecção não significa que seus geradores estejam harmonizados. A validação exige mundos descartáveis separados e inspeção de densidade/posicionamento antes de qualquer perfil combinado.
- **Validação:** a CI do commit de detecção `8d4ebab1` foi concluída com sucesso. As alterações seguintes de fauna e avisos de interação ainda aguardam conclusão da CI; não há validação in-game registrada para este lote.


## 20. Bibliotecas adicionais recebidas — APIs, portais e biomas (Minecraft 1.21.1 / Fabric)

- **Cardinal Components API 6.1.3** — ID `cardinal-components`, licença MIT. O JAR agrega módulos para anexar dados a blocos, chunks, entidades, itens, níveis, placares e mundos. O manifesto não declara dependências obrigatórias adicionais. É uma biblioteca de infraestrutura; o Verden não passa a depender dela nem migra seus dados para CCA apenas por estar instalada.
- **Common Network 1.0.21** — ID `commonnetworking`, licença MIT. O manifesto declara Fabric Loader `>=0.14`, Fabric API, Minecraft `>=1.19.4` e Java `>=17`. Centraliza abstrações de rede para mods que a utilizam; não substitui os payloads Fabric já registrados pelo Verden.
- **Kyanite Portals 1.0.0** — ID `kyaniteportals`, licença MIT. API de criação de portais; exige Fabric Loader `>=0.18.2`, Fabric API e Minecraft entre 1.21 e 1.21.1. É uma API, não um conjunto de portais canônicos pronto para o mapa. Qualquer ligação entre regiões só será criada quando houver destino, regra de viagem e justificativa apoiados no material de Verden.
- **GlitchCore 2.1.0.2** — ID `glitchcore`, licença All Rights Reserved. Biblioteca de utilidades e abstração de loader; o manifesto exige Minecraft 1.21.1 e Java `>=21`, além de Fabric/Loader. Manter o JAR original e intacto; não incorporar código ou recursos.
- **TerraBlender 4.1.0.8** — ID `terrablender`, licença LGPLv3. Biblioteca para integração e distribuição de biomas; o manifesto declara Fabric, Minecraft 1.21.x e Java `>=17`. Não é, por si só, um pacote de biomas. O `BiomeSource` autoral de Verden ainda não possui uma ponte TerraBlender, portanto a instalação isolada não injeta biomas externos no continente nem comprova compatibilidade com o terreno.
- **Estado de integração:** os cinco IDs foram adicionados ao inventário de bibliotecas opcionais do Verden. Nenhum deles foi transformado em dependência obrigatória. O Verden não passa a exigir Cardinal Components, Common Network ou Kyanite Portals sem uma integração concreta; TerraBlender permanece apenas detectado e acompanhado por aviso explícito sobre a ausência de ponte de biomas. Os JARs de terceiros permanecem intactos.
- **Limite de validação:** os metadados acima foram lidos dos manifestos dos arquivos recebidos. Isso confirma IDs, versões, declarações de licença e requisitos declarados, mas não substitui a verificação das licenças completas quando aplicável, nem teste de inicialização ou teste in-game do modpack combinado.


## 21. Perfil coordenado de worldgen — Country Roads e RoadWeaver

- A malha principal do Verden continua autoral: as localidades são renderizadas diretamente em `VerdenChunkGenerator`, não como `StructureStart`. Portanto, não é correto afirmar que Country Roads ou RoadWeaver as conectarão automaticamente usando tags/whitelists de estruturas.
- O perfil de modpack escolhe Country Roads para ligações secundárias entre vilas externas. Sua documentação oficial lista Towns and Towers entre os mods compatíveis e permite configurar alcance, pontes, ruas internas, sinalização, acampamentos e adereços. A configuração global é copiada para o arquivo do mundo na primeira inicialização; por isso precisa ser instalada antes da criação do mundo.
- RoadWeaver permanece instalado, mas a configuração do perfil define `structurePrediction.enabled=false`. Isso evita uma segunda malha automática; não altera nem modifica o JAR. A tela de seleção do RoadWeaver repõe `#minecraft:village` ao fechar se a seleção estiver vazia, portanto não habilitar a previsão manualmente sem definir antes uma whitelist explícita.
- A configuração Country Roads usa alcance de 650 blocos, preserva ruas internas de vilas, mantém pontes e sinalização, desliga campos e acampamentos aleatórios e reduz adereços de beira de estrada. Esses valores são uma política inicial de equilíbrio, ainda sujeitos a inspeção visual.
- **Estado:** configurações autorais adicionadas ao diretório `modpack/config`; ainda precisam ser copiadas para a instância Fabric e validadas em mundo descartável. Nenhuma geração in-game foi declarada como concluída.
