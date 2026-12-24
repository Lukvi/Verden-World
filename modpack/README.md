# Perfil complementar do modpack Verden-World

Este diretório guarda configurações de mods complementares que podem ser copiadas para uma instância Fabric 1.21.1. Não contém JARs de terceiros.

## SitOnEverything

Copie `config/sitoneverything.json` para a pasta `config/` da instância depois de instalar SitOnEverything e Architectury API.

A configuração:
- libera assentos em escadas, lajes, carpetes e cadeiras de Another Furniture;
- bloqueia sentar em entidades por padrão, evitando que moradores, animais e montarias virem assentos acidentais;
- mantém desativado o gesto sneak + clique direito, para não conflitar com portas, baús e outros blocos interativos.

O Verden-World registra seus residentes no tag `another_furniture:can_sit_in_seats` e permite conduzi-los com guia. Segure uma guia, interaja com o residente e depois com uma cadeira compatível do Another Furniture para acomodá-lo. É uma ação manual do jogador; a IA ainda não escolhe cadeiras sozinha. SitOnEverything é para sentar o jogador, não para controlar a rotina dos NPCs.

## Pacote

As versões de referência, dependências e links oficiais estão em [docs/CATALOGO_MODS.md](../docs/CATALOGO_MODS.md), [docs/MODS_OBRIGATORIOS.md](../docs/MODS_OBRIGATORIOS.md) e [docs/PROSPECCAO_MODS_COMPLEMENTARES.md](../docs/PROSPECCAO_MODS_COMPLEMENTARES.md).

Baixe os arquivos JAR diretamente das páginas dos autores. Este repositório não redistribui arquivos de terceiros.

- O caixote decorativo de Verden também está liberado como assento no SitOnEverything; isso é uma conveniência de gameplay, não transforma o bloco em móvel com inventário.

## Farmer's Delight Refabricated — datapack opcional

O JAR de Farmer's Delight Refabricated 3.3.0 foi inspecionado: mod ID `farmersdelight`, Fabric para Minecraft 1.21.1, licença MIT, Fabric API e Fabric Loader `>=0.19`. Não copie o JAR para este repositório; instale-o intacto a partir da página oficial.

O datapack autoral `datapacks/verden_farmer_delight` acrescenta uma receita para preparar o item existente `verden_world:travel_stew` na panela do Farmer's Delight, usando batata, cenoura, beterraba e cogumelo marrom.

Para testar:
1. Instale Farmer's Delight Refabricated 3.3.0 e dependências exigidas pelo manifesto do JAR.
2. Copie a pasta `datapacks/verden_farmer_delight` para a pasta `datapacks/` de um mundo descartável.
3. Entre no mundo e execute `/reload`; confirme que o datapack aparece em `/datapack list`.
4. Abra uma panela do Farmer's Delight e confirme que a receita aparece e produz o ensopado de viagem.
5. Teste consumo, empilhamento e integração com a ficha/rotinas antes de promover a receita ao perfil recomendado.

Este é o primeiro conteúdo de integração por datapack. Ainda não representa uma integração completa de profissões, NPCs ou economia com Farmer's Delight.

## Perfil coordenado de estradas — Country Roads + RoadWeaver

O Verden mantém a malha principal entre suas localidades canônicas. Elas são construídas diretamente pelo `VerdenChunkGenerator`, não são registros `StructureStart`; por isso, os seletores e tags dos geradores externos não conseguem conectá-las automaticamente.

Para evitar três redes concorrentes, o perfil recomendado distribui as funções assim:

- **Verden-World:** ruas internas, vias regionais e ligações entre as cidades e localidades canônicas.
- **Country Roads 1.0.0-beta.22:** estradas secundárias entre vilas externas reconhecidas pelo mod, com pontes e caminhos de terreno. A compatibilidade oficial inclui Towns and Towers. As ruas internas das vilas ficam preservadas.
- **RoadWeaver 2.3.2:** permanece instalado, mas sua previsão automática de estruturas fica desativada no perfil recomendado. Assim não disputa as mesmas ligações com Country Roads nem com a malha do Verden.

Copie os arquivos de `config/` deste diretório para a pasta `config/` da instância **antes de criar um mundo**:

- `config/countryroads.json`: mantém pontes e sinalização, reduz o alcance das ligações externas, desliga campos e acampamentos aleatórios e limita os adereços de beira de estrada. A configuração de worldgen é copiada pelo Country Roads para cada mundo na primeira inicialização; alterações posteriores não redesenham rotas já planejadas.
- `config/roadweaver/roadweaver.json`: desliga a previsão automática de estruturas.
- Não abra nem reative a seleção de estruturas sem revisar os destinos: a tela do RoadWeaver repõe `#minecraft:village` quando a seleção fica vazia. Se a previsão for habilitada manualmente, escolha uma whitelist explícita antes.

Isso não desinstala nem altera os JARs. O jogador ainda pode usar o RoadWeaver manualmente após alterar suas configurações, mas deve fazer isso apenas em perfil de teste. As configurações fornecidas são um ponto de partida de compatibilidade, não prova de geração visual correta.

### Validação obrigatória

1. Copie as configurações para a instância e crie um mundo descartável com o gerador Verden.
2. Confira se as cidades canônicas mantêm ruas, praças e acessos internos.
3. Confira se Country Roads conecta apenas as vilas externas previstas, sem atravessar bairros, rios naturais ou estruturas protegidas.
4. Confirme que RoadWeaver não cria uma segunda rede automática.
5. Compare florestas, campos, encostas, pontes e regiões próximas a Flerin, Jord, Veroogh e demais localidades.
6. Só depois de inspeção visual e teste de exploração considerar o perfil pronto para um save importante.


## Biblioteca de modelos externos

As fontes CC0 selecionadas para arquitetura e decoração estão documentadas em [docs/BIBLIOTECA_ASSETS_EXTERNOS.md](../docs/BIBLIOTECA_ASSETS_EXTERNOS.md). Os modelos originais ainda não foram adicionados ao resource pack: FBX/OBJ/glTF não são modelos de bloco vanilla, então precisam passar por importação, conversão, otimização e inspeção visual antes de qualquer integração.

## MVS — Moog's Voyager Structures 4.2.9

O JAR 4.2.9 foi recebido e inspecionado. Ele adiciona suas próprias estruturas usando blocos vanilla, mas seus templates NBT têm licença All Rights Reserved conforme o `COPYING.md` oficial. Por isso, o Verden-World não extrai nem redistribui esses arquivos. Se quiser testar o MVS, instale o JAR original e suas dependências exatamente como publicado pelo autor, somente numa instância/mundo descartável. A sugestão é opcional; o mod não é exigido pelo Verden-World.

Não habilitar o MVS no save principal: seus structure sets podem gerar conteúdo sem curadoria em regiões que já possuem composição própria.

## Towns and Towers 1.13.11 — complemento opcional

O JAR Fabric/NeoForge 1.13.11 foi inspecionado para Minecraft 1.21.1. Ele deve ser instalado **intacto**, baixado da [página oficial do projeto](https://modrinth.com/mod/towns-and-towers), com [CristelLib](https://modrinth.com/mod/cristellib) 3.1.7 ou superior.

- Mod ID: `t_and_t`.
- Dependência: `cristellib >= 3.1.7`.
- Licença declarada no próprio JAR: **CC BY-NC-ND 4.0**.
- O JAR contém templates NBT próprios; eles não podem ser copiados, modificados ou redistribuídos dentro do Verden-World. O mod original pode ser incluído no modpack sem alterações, observando a atribuição e os demais termos da licença.
- O Verden-World pode ser modificado para detectar e conviver com Towns and Towers; qualquer adaptação será feita do nosso lado, sem alterar o JAR parceiro.

**Estado:** aprovado para perfil de teste isolado, ainda não aprovado para o perfil principal. Antes de recomendar o uso conjunto, comparar a geração de vilas, postos de saqueadores e navios com o mapa, as cidades e as estruturas próprias de Verden. Não testar em save importante.


## Lote complementar — NPCs, fauna e masmorras

Foram inspecionados os seguintes JARs Fabric para Minecraft 1.21.1:

- **NPCs e tarefas:** RPG Dialogue 1.1.4, RPG Villagers 1.3.3 e RPG Errands 1.0.3. Villagers e Errands exigem Dialogue >=1.0.2. Os JARs são proprietários, mas suas licenças permitem distribuir os arquivos oficiais intactos em modpacks com crédito e criar datapacks autorais de diálogos/tarefas.
- **Fauna:** Naturalist 2.0.7 e Mo' Animals 0.2.0; ambos declaram MIT. Mo' Animals exige Architectury >=13.0.8.
- **Estruturas e dungeons:** Mo' Structures 1.6.0 (LGPL-3.0) e YUNG's Better Dungeons 5.1.4 (LGPLv3). Better Dungeons exige YUNG's API >=5.1.3 e Cloth Config >=15.0.140.
- **Bibliotecas recebidas:** Architectury 13.0.12, YUNG's API 5.1.9, Cloth Config 15.0.166, OmegaConfig 1.5.1 e Resourceful Lib 3.0.12.

A detecção desses mods foi adicionada ao log de inicialização do Verden. Isso não significa que a integração de gameplay esteja pronta. NPCs externos permanecem separados dos residentes de Verden; a fauna precisa de balanceamento conjunto; e os novos geradores de estruturas devem ser testados isoladamente com MVS, Structory, Towns and Towers e worldgen próprio.

**Não habilite o conjunto de worldgen no save principal ainda.** Crie uma instância e um mundo descartáveis para medir distribuição, densidade e sobreposição. O catálogo técnico registra versões, dependências, licenças e plano de integração.
