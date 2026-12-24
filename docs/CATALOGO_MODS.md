# Catálogo de mods — Verden-World 1.21.1 / Fabric

O catálogo distingue dependências obrigatórias, complementos recomendados e experiências que ainda precisam de teste. A compatibilidade declarada pelo autor não substitui teste conjunto com o gerador de Verden, as entidades residentes e os demais mods.

## 1. Móveis — obrigatórios

Os três projetos estão em `depends` no `fabric.mod.json`; a ausência de qualquer um bloqueia a inicialização:

- [Handcrafted 4.0.3 — Fabric 1.21.1](https://modrinth.com/mod/handcrafted/version/f0pKpUWd): móveis, decoração e interações.
- [Another Furniture 4.0.2 — Fabric 1.21.1](https://modrinth.com/mod/another-furniture/version/4.0.2): móveis de estilo vanilla; a versão registra que LivingEntities podem ser sentadas nos SeatBlocks.
- [Immersive Furniture 0.5.0 — Fabric 1.21.1](https://www.curseforge.com/minecraft/mc-mods/immersive-furniture/files/9777710): móveis criáveis e biblioteca de móveis.

Instruções: [MODS_OBRIGATORIOS.md](MODS_OBRIGATORIOS.md).

**Integração de assentos implementada:** residentes podem procurar e ocupar autonomamente cadeiras próximas durante atividades de descanso, permanência em casa e convivência. A IA tenta usar, nesta ordem, assentos do Another Furniture, Handcrafted e Immersive Furniture, respeitando os espaços livres e as entidades oficiais de cada mod; ao mudar para trabalho ou viagem, libera o assento. O jogador também pode conduzir um residente com guia até uma cadeira do Another Furniture. A integração usa reflexão e não exige APIs dos mods parceiros no classpath de compilação. A interação e as animações ainda precisam de teste visual dentro do cliente Minecraft.

**Uso em estruturas geradas:** interiores residenciais e locais de trabalho agora colocam blocos reais do Another Furniture e do Handcrafted (cadeiras, mesas, prateleiras, gavetas, escrivaninhas e bancos), mantendo itens próprios de Verden onde têm função específica. Esses blocos deixam de ser apenas dependências instaladas e passam a compor as casas. Immersive Furniture continua conectado à rotina de assentos; a colocação automática de peças da biblioteca online ainda exige integração de dados/BlockEntity e não é declarada como concluída.

## 2. Vida cotidiana e jogabilidade

| Mod e versão para 1.21.1 | Instalação | Uso pretendido | Estado |
|---|---|---|---|
| [SitOnEverything 1.2.0](https://www.curseforge.com/minecraft/mc-mods/sitoneverything/files/9298304) | Servidor/singleplayer; cliente opcional. Requer Fabric API e Architectury API. | Permitir que jogadores se sentem em blocos e entidades; testar com residentes e móveis. | Recomendado para teste. A mecânica padrão é interação do jogador, não agenda autônoma de NPC. |
| [Farm & Charm 1.1.29](https://modrinth.com/project/HJetCzWo/version/dBeMI34d) | Cliente e servidor. | Ampliar cultivo, grãos, frutas, mincer e cooking pot. | Recomendado; não substituirá automaticamente a agricultura própria de Verden. |
| [Comforts 9.0.4+1.21.1](https://modrinth.com/mod/comforts/version/lsjaY4WO) | Cliente e servidor. | Sacos de dormir e redes para viagens sem alterar o ponto de renascimento. | Recomendado para descanso do jogador em viagens. |
| [AmbientSounds 6.1.7](https://modrinth.com/mod/ambientsounds/version/OSWXxFCz) | Apenas cliente. Requer CreativeCore compatível. | Camada de áudio ambiental para biomas e espaços. | Recomendado; ajustar volume para não competir com áudio próprio. |

Farm & Charm usa licença personalizada; consulte as condições do projeto antes de redistribuir. SitOnEverything declara ARR e permite uso em modpacks. Comforts usa LGPL; AmbientSounds usa LGPL.

## 3. Estradas e conectividade — experimental

| Mod e versão | Instalação | Uso pretendido | Estado |
|---|---|---|---|
| [RoadWeaver 2.3.2 — Fabric 1.21.1](https://modrinth.com/mod/roadweaver/version/zeuoLu1S) | Cliente e servidor; licença MIT. | Avaliar caminhos entre estruturas, pontes, túneis, curvas Bezier, placas e decoração de beira de estrada. | **Somente perfil de teste isolado; não habilitar no mundo principal.** |

RoadWeaver é um gerador automático de estradas, não apenas um pacote decorativo. Ele pode cortar/ater rar terreno, remover árvores e construir estradas entre estruturas detectadas. O README do projeto informa que as estradas não são geradas em chunks já carregados. Isso o torna inadequado como correção automática de um mundo existente.

**Conflito conhecido com Verden:** o mod já possui `RoadNetworkStructures`, `RegionalRoadStructures` e `SettlementRoadStructures`. Executar RoadWeaver com a geração viária própria ligada pode sobrepor estradas, duplicar ligações ou produzir uma malha sem hierarquia. A configuração padrão de previsão de estruturas também precisa ser revisada para reconhecer IDs próprios de Verden, em vez de presumir apenas vilas vanilla.

Procedimento de teste:
1. Criar um mundo descartável com a mesma seed e configuração do perfil Verden.
2. Desativar a camada viária própria apenas nesse perfil de teste, sem alterar o mundo principal.
3. Configurar uma whitelist explícita de estruturas e excluir estruturas inadequadas.
4. Comparar caminhos, pontes, cortes, aterros, largura, materiais e desempenho.
5. Não aprovar a integração se a rede ignorar os caminhos canônicos/adaptados do atlas ou se alterar lotes e construções.

Versão e coordenadas Modrinth: `maven.modrinth:6jk8Pote:zeuoLu1S`. A página da versão declara Fabric 1.21.1 e licença MIT. Não declarar a integração como concluída até o teste dentro do cliente.

## 4. Otimização

| Mod e versão para 1.21.1 | Instalação | Benefício | Estado |
|---|---|---|---|
| [Lithium 0.15.4 Fabric](https://modrinth.com/mod/lithium/versions?g=1.21.1) | Cliente e servidor | Otimiza lógica, ticks e operações do mundo. | Primeiro grupo de testes. |
| [FerriteCore 7.0.3 Fabric](https://modrinth.com/mod/ferrite-core/version/7.0.3-fabric) | Cliente e servidor | Reduz uso de memória. | Primeiro grupo de testes. |
| [ModernFix 5.20.2+mc1.21.1](https://modrinth.com/mod/modernfix/version/5.20.2%2Bmc1.21.1) | Cliente e servidor | Otimizações gerais, memória e correções. | Primeiro grupo de testes. |
| [Sodium 0.6.9 Fabric](https://modrinth.com/mod/sodium/version/26nVNc41) | Apenas cliente | Renderização e FPS. | Segundo grupo de testes. |
| [ImmediatelyFast 1.6.15+1.21.1 Fabric](https://modrinth.com/mod/immediatelyfast/version/aLnBqxFW) | Apenas cliente | Acelera renderização imediata. | Segundo grupo de testes. |
| [Entity Culling 1.9.4](https://modrinth.com/mod/entityculling/version/mJOIGEOM) | Apenas cliente | Evita renderizar entidades/blocos ocultos. | Segundo grupo de testes; verificar renderização de entidades importantes. |

Não empilhar otimizadores sem comparar. Sodium, ImmediatelyFast e Entity Culling são principalmente otimizações de cliente; Lithium, FerriteCore e ModernFix também podem ajudar o servidor. O ganho varia conforme hardware, mundo e cena.

## 5. Bibliotecas necessárias aos complementos

- [Architectury API 13.0.11+ Fabric](https://modrinth.com/mod/architectury-api/version/13.0.11%2Bfabric): dependência de SitOnEverything na plataforma Fabric.
- [CreativeCore 2.13.54 Fabric](https://modrinth.com/mod/creativecore/version/Ise84NW9): dependência de AmbientSounds para 1.21.1.
- RoadWeaver declara `cloth-config2` em seu metadata Fabric de código-fonte; confirmar a dependência da versão distribuída antes de preparar o perfil definitivo.

As bibliotecas são sugestões opcionais no Verden-World porque só são necessárias se o usuário instalar o complemento correspondente.

## 6. Não incluir no pacote-base ainda

- **C2ME:** paraleliza geração/carregamento de chunks. O gerador próprio e determinístico de Verden exige testes específicos de consistência, salvamento e geração antes de recomendar.
- **Mods de estações:** Verden já tem calendário próprio. Não criar um segundo relógio/calendário independente.
- **Mods de worldgen:** podem alterar o continente, biomas e localidades.
- **Mods que alterem despawn, random ticks, IA de aldeões ou simulação de entidades:** podem interferir diretamente na população e nas rotinas.
- **Terrano:** gerador completo do Overworld, licença ARR. Não converter o mundo atual nem substituir o gerador de Verden sem uma migração planejada e um mundo novo de teste.

## 7. Plano de integração e validação

1. Inicializar um perfil limpo com os três mods obrigatórios; verificar tela inicial, carregamento de mundo, colocação/quebra de móveis, inventários e salvamento.
2. Adicionar SitOnEverything + Architectury API. Testar jogadores sentando em blocos, entidades e conteúdo modificado. Testar a integração de residentes guiados com os SeatBlocks de Another Furniture; a acomodação manual já foi conectada por tag de entidade. A IA ainda não escolhe assentos por conta própria.
3. Adicionar Farm & Charm + dependências próprias. Verificar cultivo, receitas, tags de alimentos, processamento e compatibilidade com itens/receitas de Verden.
4. Adicionar Comforts. Testar saco de dormir e rede em viagem, multiplayer e preservação do ponto de renascimento. O mod atende descanso do jogador; não substitui rotina de sono de residentes.
5. Medir baseline e depois instalar Lithium + FerriteCore + ModernFix. Em seguida, no cliente, Sodium + ImmediatelyFast + Entity Culling. Comparar FPS, memória, MSPT/TPS, inicialização e geração de chunks.
6. Testar RoadWeaver isoladamente, com a rede própria de Verden desativada apenas no perfil descartável; não ativar simultaneamente duas gerações de estradas.
7. Expandir vida cotidiana e ambiente em ciclos: gestos sociais e pausas de residentes; atividades agrícolas; animais e ecologia; sons ambientais no cliente; animações. Cada adição precisa de teste e não pode contradizer os livros.

## 8. Instrumentação do Verden-World

O mod reporta no log quais complementos opcionais foram detectados no ambiente. Essa detecção é informativa: não carrega classes externas, não cria dependência de compilação e não significa que uma integração funcional esteja pronta.


### Requisitos mínimos conjuntos — Towns and Towers 1.13.11 + CristelLib 3.1.7

Os JARs Fabric enviados foram inspecionados. Ambos declaram Minecraft 1.21.1, Fabric Loader **0.18.5 ou superior** e Fabric API **0.116.12+1.21.1 ou superior**. Towns and Towers declara `cristellib >=3.1.7`; o JAR CristelLib 3.1.7 satisfaz exatamente essa dependência. O perfil de teste deve usar no mínimo essas versões de Loader e Fabric API. O build do Verden foi alinhado a esse baseline em `gradle.properties`; isso não transforma CristelLib/Towns and Towers em dependências obrigatórias do Verden.

Licença dos dois JARs: **CC BY-NC-ND 4.0**. Mantê-los intactos; atribuição e links oficiais no modpack. Não extrair nem adaptar os templates NBT. Compatibilidade deve ser implementada no código/configuração do Verden.

## Licenças e distribuição

- Não copiar JARs, texturas, modelos ou código de terceiros para o repositório sem licença/autorização compatível.
- Para um modpack, gerar um manifesto que aponte para os downloads oficiais e respeite as condições de cada projeto.
- Mods client-side não devem ser exigidos pelo servidor nem declarados como dependência obrigatória do núcleo.
- Mods de jogabilidade que adicionem blocos/itens precisam estar presentes nos ambientes onde esses conteúdos são usados.
- O conteúdo externo amplia a experiência; não substitui o cânone, o mapa ou os sistemas próprios de Verden.

## 9. Animação 3D da introdução — obrigatória para o perfil cinematográfico

- [GeckoLib 4.9.6 — Fabric 1.21.1](https://modrinth.com/mod/geckolib/version/4.9.6): biblioteca de modelos e animações 3D por keyframes, com suporte a entidades, eventos de som e partículas. Licença MIT.
- O Verden-World passa a declarar GeckoLib como dependência obrigatória porque a produção cinematográfica usará modelos animados. A versão está fixada em `gradle.properties`; não atualizar sem validar o build e os arquivos exportados.
- Ferramenta de autoria: [Blockbench](https://www.blockbench.net/) com o plugin oficial **GeckoLib Models & Animations**. O projeto editável `.bbmodel` deve ser preservado junto aos exports.
- Blender é recomendado para estudos de composição, blockout de cenários, pintura e referências; não é requisito para executar o mod.
- A câmera cinematográfica, a direção dos planos, o controle de cena e a sincronização de áudio serão código próprio do Verden-World; GeckoLib não substitui esses sistemas.
- Não distribuir JARs de bibliotecas dentro do repositório. O manifesto/modpack deve apontar para a página oficial e respeitar a licença.
- Referências técnicas: [instalação oficial do GeckoLib](https://github.com/bernie-g/geckolib/wiki/Installation-%28Geckolib4%29) e [criação de modelos no Blockbench](https://github.com/bernie-g/geckolib/wiki/Making-Your-Models-%28Blockbench%29).

## 10. Integração de assentos — Immersive Furniture

- Os residentes procuram móveis próximos cuja classe base seja `BaseFurnitureBlock` e consultam a pose configurada em `FurnitureData`.
- Apenas poses `SITTING` são usadas; camas e poses de descanso deitado não são tratadas como cadeiras.
- A integração cria a entidade `SittingEntity` oficial do Immersive Furniture, respeitando rotação, dimensões e offsets do móvel, inclusive os deslocamentos de `FurnitureOffsetHolder`.
- A busca só consulta blocos em chunks já carregados. Um móvel ocupado não recebe outro residente; ao mudar de atividade, o morador desmonta e a entidade auxiliar do parceiro se limpa no tick seguinte.
- A API é resolvida em runtime por reflexão, sem dependência de compilação. Incompatibilidades são registradas uma vez e não impedem o funcionamento das integrações Another Furniture e Handcrafted.
- A integração foi baseada na API Fabric 1.21.1 do projeto parceiro; ainda requer validação em cliente Minecraft para confirmar posições e orientação de móveis reais.

## 11. Modelos 3D externos

Fontes CC0 aprovadas para avaliação, licenças, formatos, limitações de conversão e regras de procedência: [Biblioteca externa de assets](BIBLIOTECA_ASSETS_EXTERNOS.md). Os pacotes não são dependências Fabric nem podem ser carregados diretamente como modelos de bloco vanilla.


## 12. Estruturas adicionais — MVS 4.2.9 (avaliação isolada)

- Mod recebido para inspeção: **Moog's Voyager Structures 4.2.9-1.21 Fabric**, mod ID `mvs`, Minecraft 1.21.1, Fabric. A descrição do JAR anuncia 80+ estruturas feitas com blocos e entidades vanilla.
- Fonte: [repositório oficial](https://github.com/Moog-s-Mods/MoogsVoyagerStructures) e [página do projeto](https://www.curseforge.com/minecraft/mc-mods/moogs-voyager-structures).
- O JAR contém 251 templates NBT, além de definições de worldgen, pools, tags de biomas e structure sets. Os templates examinados incluem casas, celeiros, barracas, fontes, poços, acampamentos, ruínas e construções de exploração. Os arquivos usam blocos vanilla e DataVersion 3953 (compatível com a geração de dados de 1.21.1).
- **Restrição decisiva de licença:** o arquivo `COPYING.md` do repositório oficial esclarece que os arquivos `.nbt` são © FinnDog (Moog), All Rights Reserved. Não podem ser extraídos, redistribuídos, modificados ou incorporados a outro mod/modpack sem permissão escrita. A declaração LGPL-3.0 do manifesto/JAR não cobre os templates NBT. Portanto, nenhum NBT do MVS será copiado para Verden-World.
- O mod pode ser instalado separadamente, sem modificar seu JAR, para o próprio MVS fornecer as estruturas. Foi adicionado apenas como sugestão opcional (`suggests.mvs`), nunca como dependência obrigatória.
- **Risco de integração:** o MVS possui seus próprios structure sets e pode gerar construções em biomas do Overworld. No gerador customizado de Verden, isso pode adicionar estruturas sem curadoria, sobrepor o desenho das cidades ou poluir áreas naturais. A instalação deve ser avaliada em mundo descartável, nunca no save principal.
- Próximo teste: verificar quais biomas do Verden recebem as tags do MVS e se o perfil permite restringir a geração a áreas rurais/exploratórias, mantendo capitais, cidades e localidades canônicas livres. Não habilitar globalmente antes dessa inspeção.

**Resultado:** pacote inspecionado; templates NBT identificados; reutilização direta bloqueada pela licença; mod opcional documentado para teste isolado. Nenhuma estrutura MVS foi incorporada ao JAR do Verden-World.


## 13. Vilas, postos e navios — Towns and Towers 1.13.11

- Arquivo recebido e inspecionado: `t_and_t-fabric-neoforge-1.13.11.jar`.
- Fabric mod ID: `t_and_t`; versão 1.13.11; compatibilidade declarada com Minecraft 1.21.1+; dependência obrigatória `cristellib >= 3.1.7`.
- O JAR contém 840 templates NBT, além de definições de estruturas e pools de templates para vilas, postos de saqueadores, navios e construções associadas.
- **Licença verificada no JAR:** CC BY-NC-ND 4.0. Isso permite redistribuição do mod original sob as condições da licença, mas não a adaptação dos seus arquivos. Não extrair, modificar, copiar ou incorporar seus NBTs, modelos ou demais assets no Verden-World sem autorização separada.
- Fonte/download: [Towns and Towers no Modrinth](https://modrinth.com/mod/towns-and-towers). A distribuição em modpack deve manter o JAR intacto e incluir atribuição e link para a página do projeto, respeitando também os termos completos da licença.
- **Plano de compatibilidade:** adaptar o Verden-World, não o Towns and Towers. Detectar presença de `t_and_t`, evitar que o Verden duplique ou sobreponha estruturas equivalentes, revisar tags/biomas e oferecer configuração para restringir os structure sets do complemento quando tecnicamente possível.
- **Risco:** as estruturas de Towns and Towers são geradas pelo próprio mod e podem competir com vilas, localidades e composição regional de Verden. Por isso, somente perfil e mundo descartáveis até validar geração, densidade, localização, desempenho e convivência com estruturas próprias.
- **Estado:** arquivo inspecionado; dependência identificada; licença conferida; mod documentado como opcional. Compatibilidade em jogo ainda não validada. Não declarado como dependência obrigatória e não ativado no save principal.


## 14. Estradas orgânicas — Country Roads 1.0.0-beta.22 (avaliação prioritária)

- Versão identificada: **Country Roads 1.0.0-beta.22 para Fabric/Quilt, Minecraft 1.21.1**. Arquivo publicado em 18/12/2026: [página oficial do arquivo no CurseForge](https://www.curseforge.com/minecraft/mc-mods/country-roads/files/10417578).
- O projeto declara compatibilidade com **Towns and Towers** e com outros geradores de vilas. Suas estradas acompanham vales, rios e relevo, usando pontes, túneis, passarelas, placas, iluminação e caminhos secundários.
- **Integração técnica especialmente útil:** o mod oferece tags de estruturas configuráveis por datapack:
  - `countryroads:villages`: identifica estruturas que devem ser tratadas como assentamentos e receber conexão viária.
  - `countryroads:not_villages`: exclui estruturas que não devem ser tratadas como vilas.
  - `countryroads:destinations`: permite criar ramificações até estruturas de interesse, como torres, masmorras e postos.
- Também permite substituir definições JSON de adereços de beira de estrada por datapack. O Verden pode criar definições próprias do zero, usando seus blocos e materiais, sem copiar arquivos do mod.
- **Licença:** a página classifica a licença como personalizada e o repositório oficial declara “All rights reserved”. Portanto, não redistribuir o JAR, não copiar código/assets e não incluir conteúdo do mod no JAR do Verden. Instalação separada pelo usuário, a partir da página oficial, até que os termos completos autorizem outra forma de distribuição.
- **Decisão:** candidato prioritário para teste isolado com Towns and Towers. Não ativar junto da geração viária própria de Verden no mesmo perfil: isso pode duplicar caminhos, atravessar bairros ou competir com estradas canônicas.
- **Plano de integração no Verden-World:** criar tags datapack próprias para classificar assentamentos e destinos canônicos; configurar o Country Roads para conectar somente esses IDs; criar adereços próprios e regionais em JSON, sem reutilizar os modelos internos do mod; preservar ruas internas das cidades e testar limites das localidades.
- **Limitações:** estradas são geradas conforme chunks são explorados; chunks já habitados podem não receber a geração retroativamente. Alterações de worldgen devem ser avaliadas em mundo novo descartável.
- **Estado:** pesquisado e tecnicamente promissor; ainda não inspecionado o JAR localmente nem validado em cliente Minecraft com o gerador de Verden. Não declarar integração concluída.
