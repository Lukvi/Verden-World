## 14. Estradas orgânicas — Country Roads 1.0.0-beta.22 (JAR inspecionado)

- Arquivo recebido e inspecionado: `countryroads-1.0.0-beta.22-1.21.1-fabric.jar`. Manifesto: mod ID `countryroads`, versão `1.0.0-beta.22+1.21.1-fabric`, Fabric, Minecraft `>=1.21 <=1.21.1`, Java 21 e Fabric API. Não declara dependências adicionais obrigatórias.
- A versão recebida contém uma ponte medieval em Litematic e sete definições JSON de adereços: banco, fardos de feno, carroça de feno, carroça perdida, marco, esconderijo e santuário de beira de estrada.
- As tags de estrutura estão presentes no JAR, mas vêm vazias por padrão: `countryroads:villages`, `countryroads:not_villages` e `countryroads:destinations`. O Verden poderá acrescentar IDs de estruturas próprias por datapack, sem editar o JAR.
- O mod oferece caminhos que acompanham o relevo, pontes, túneis, passarelas e ligações entre aldeias; também inclui colocação manual de caminhos por estacas. A documentação upstream declara compatibilidade com Towns and Towers e outros geradores.
- **Licença verificada diretamente no JAR:** `LicenseRef-All-Rights-Reserved`. O texto permite uso no jogo, inclusão do JAR original e intacto em modpacks com crédito a Profet e link para a página oficial do CurseForge, e modificações apenas para uso próprio não distribuído. Proíbe redistribuir o JAR ou versões modificadas e apresentar qualquer parte como trabalho próprio. Portanto, o Verden não copiará nem incorporará código, assets ou arquivos do Country Roads.
- **Plano de integração:** adicionar tags de estruturas Verden às tags de Country Roads por datapack; definir quais localidades canônicas recebem conexões e quais pontos de interesse recebem ramificações; manter ruas internas das cidades intactas; avaliar adereços regionais próprios do Verden usando o formato documentado, sem copiar os JSONs/arte do mod.
- **Risco:** Country Roads deve substituir, no perfil de teste, a geração viária concorrente do Verden. Não combinar os dois geradores no mesmo mundo. Configurações de geração são copiadas ao mundo quando ele é criado; mudanças de worldgen devem ser testadas em mundo descartável.
- **Estado:** JAR inspecionado; licença, tags e recursos identificados; integração no código/datapack e teste em cliente Minecraft ainda não concluídos.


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
