# Catálogo de mods — Verden-World 1.21.1 / Fabric

Este catálogo separa dependências obrigatórias, recomendações e experimentos. Compatibilidade declarada na página do mod não substitui testes com o gerador de mundo, os NPCs e os demais mods do pacote.

## Obrigatórios

Os três mods de móveis já estão declarados em `depends` no `fabric.mod.json`. Sem eles, o Fabric Loader deve impedir a inicialização:

- [Handcrafted](https://modrinth.com/mod/handcrafted) — móveis e decoração.
- [Another Furniture](https://modrinth.com/mod/another-furniture) — móveis de estilo vanilla; seus assentos merecem teste com os habitantes.
- [Immersive Furniture](https://modrinth.com/mod/immersive-furniture) — móveis configuráveis e interativos.

Versões de referência e instruções: [MODS_OBRIGATORIOS.md](MODS_OBRIGATORIOS.md).

## Recomendações — desempenho

| Mod | Onde instalar | O que melhora | Decisão |
|---|---|---|---|
| [Lithium](https://modrinth.com/mod/lithium) | Cliente e servidor | Otimiza a lógica do jogo e operações de entidades/blocos. | Recomendado para teste inicial. |
| [FerriteCore](https://modrinth.com/mod/ferrite-core) | Cliente e servidor | Reduz uso de memória. | Recomendado para teste inicial. |
| [ModernFix](https://modrinth.com/mod/modernfix) | Cliente e servidor | Memória, inicialização e correções. | Recomendado; validar junto dos outros. |
| [Sodium](https://modrinth.com/mod/sodium) | Cliente | Renderização e FPS. | Recomendado. |
| [ImmediatelyFast](https://modrinth.com/mod/immediatelyfast) | Cliente | Acelera renderização de elementos em modo imediato. | Recomendado. |
| [Entity Culling](https://modrinth.com/mod/entityculling) | Cliente | Evita renderizar entidades e blocos ocultos. | Recomendado; verificar nomes/entidades importantes. |
| [Iridium](https://modrinth.com/mod/iridiummod) | Cliente e/ou servidor, conforme recursos usados | Otimizações adicionais de entidades, partículas e lógica. | Experimental: sobrepõe funções de Sodium, Entity Culling, ImmediatelyFast e Dynamic FPS; usar somente após comparar configurações. |

**Não empilhar cegamente otimizadores.** Iridium detecta alguns mods sobrepostos e desativa recursos duplicados, mas a configuração precisa ser testada. O ganho de FPS depende do hardware e da cena. Faça backup dos mundos antes de testar otimizações que alterem processamento.

### Não incluir ainda no pacote-base

- **C2ME:** pode acelerar geração/carregamento de chunks por paralelismo. Como Verden usa gerador próprio e terreno determinístico, precisa de testes específicos de consistência, salvamento e geração antes de recomendação geral.
- Mods que alterem despawn, random ticks, IA de aldeões ou simulação de entidades: podem alterar a população e as rotinas de Verden. Avaliar um por vez.

## Recomendações — vida cotidiana e jogabilidade

| Mod | Onde instalar | Uso em Verden | Decisão |
|---|---|---|---|
| [SitOnEverything](https://modrinth.com/mod/sitoneverything) | Servidor ou singleplayer; cliente opcional | Permite sentar em blocos e entidades, inclusive conteúdo modificado. Pode ajudar a dar uso real a cadeiras e NPCs. | Prioridade alta para teste com `verden_world:resident`; requer Fabric API e Architectury API. |
| [Farm & Charm](https://modrinth.com/mod/HJetCzWo) | Cliente e servidor | Agricultura mais profunda, fertilizantes, irrigação, espantalhos, cochos, novas culturas e panelas de cozinha. | Prioridade alta; tratar como sistema de agricultura/cozinha complementar. |
| [Comforts](https://modrinth.com/mod/comforts) | Cliente e servidor | Sacos de dormir e redes sem alterar o ponto de renascimento. | Recomendado para viagens e acampamentos. |
| [AmbientSounds](https://modrinth.com/project/ambientsounds) | Cliente | Paisagens sonoras ambientais; depende de CreativeCore. | Recomendado como camada de atmosfera, sujeito a ajuste de volume e sobreposição sonora. |
| [Soundscape](https://modrinth.com/mod/soundscape) | Cliente e servidor | Discos ambientais e jukebox/boombox. | Opcional; verificar a política de conteúdo de áudio e evitar depender de streaming externo. |
| [Take a Seat!](https://modrinth.com/mod/Gg7qMzxE) | Cliente | Animações de sentar para o jogador. | Opcional; é cosmético e não substitui a mecânica de assento de NPCs. |

### Mods que exigem decisão antes de entrar

- **Farmer's Delight Refabricated:** ótima alternativa para cozinha e preparo de alimentos. Comparar com Farm & Charm antes de instalar ambos, para evitar duas progressões de cozinha concorrentes.
- **Seasons:** pode acrescentar calendário agrícola, mas o mundo de Verden já possui calendário próprio. Só adotar após planejar integração; não queremos duas datas/estações independentes.
- **Novos mods de geração de mundo:** não instalar no pacote-base. Verden tem seu próprio continente, biomas e localidades; mods que substituem ou ampliam worldgen podem descaracterizar o mapa.

## Ordem de integração proposta

1. Testar o pacote obrigatório de móveis em mundo de desenvolvimento.
2. Instalar SitOnEverything e confirmar se moradores podem sentar, levantar, navegar e retomar rotinas sem ficarem presos.
3. Adicionar Farm & Charm e revisar receitas/itens para evitar duplicação desnecessária com o conteúdo de Verden.
4. Adicionar Comforts e testar descanso em viagem.
5. Adicionar otimizações em grupos pequenos: primeiro Lithium + FerriteCore + ModernFix; depois Sodium + ImmediatelyFast + Entity Culling.
6. Comparar tempos de inicialização, uso de memória, FPS, MSPT/TPS, geração de chunks e comportamento dos NPCs antes/depois.

## Regras de compatibilidade e distribuição

- O catálogo não significa que todos os mods estão integrados ao código do Verden-World.
- Mods client-side não devem ser exigidos pelo servidor nem declarados como dependência obrigatória do mod principal.
- Mods de servidor/mecânica precisam estar presentes onde a jogabilidade depende deles.
- Não copiar JARs, texturas, modelos ou código de terceiros para este repositório sem autorização/licença compatível.
- Para um modpack distribuível, usar manifest com downloads das plataformas oficiais e respeitar as condições de cada projeto.
- O Verden-World continua responsável por seu mapa, dados canônicos, habitantes e sistemas próprios; os mods externos ampliam a experiência, não substituem o cânone.

## Fontes consultadas

As páginas oficiais de cada projeto acima descrevem versões compatíveis com Minecraft 1.21.1 e seus recursos. A seleção é uma triagem inicial; versões exatas devem ser fixadas no manifesto do modpack depois do teste de integração.
