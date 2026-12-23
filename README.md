# Verden-World

O projeto **Verden-World** pretende transformar Verden em um mundo jogável e persistente para Minecraft (Fabric 1.21.1): mapa em escala 1:1, habitantes, sociedade, profissões, economia, itens e outros conteúdos dos livros. O mundo deve existir independentemente do jogador, que começa livre para construir sua própria vida.

**Estado atual: versão experimental — fundação geográfica + primeira composição visual de Flerin.** O gerador contempla relevo, oceanos, rios, lagos, biomas, árvores por bioma e as 58 localidades posicionadas. A branch `feature/flerin-visual-pass` acrescenta muralhas, casas de adobe reinterpretadas, praça, barracas de mercado, ruas, zigurate Mubarak e Câmara de Areia. Esta é uma composição inicial: interiores, esculturas detalhadas, escolas, igrejas, habitantes, economia e profissões ainda serão desenvolvidos. Consulte [Visão e roteiro](docs/VISAO_E_ROTEIRO.md) e [Arquitetura de Flerin](docs/ARQUITETURA_FLERIN.md).

## Escala e coordenadas
- 1 bloco = 1 m; 400 blocos por pixel do mapa colorido (provisório). Continente ≈ 345 × 300 km; mundo todo ≈ 546 × 410 km.
- Origem (0,0) = centro do lago da **Interseção dos Rios**. X leste, Z sul. Nível do mar Y=63.
- Obelisco **dourado** (topo) = capital; **glowstone** = localidade; **terracota laranja** = posição provisória/pendente.

## Como testar (precisa ser feito por você: o mod não foi compilado nem rodado onde foi escrito)
1. Para testar a composição visual de Flerin, use a branch `feature/flerin-visual-pass` e obtenha o `.jar` da execução bem-sucedida mais recente na aba *Actions* → artefato `verden-world-jar`. Não use artefatos de execuções anteriores a essa branch. (Alternativamente, compile com `gradle build` usando Java 21.)
2. Instale Minecraft **1.21.1**, Fabric Loader ≥ 0.16 e **Fabric API**. Coloque `verden-world-*.jar` e o Fabric API em `mods/`.
3. *Criar novo mundo → Mais opções → Tipo de mundo: clique no botão até aparecer **Verden**. Ative cheats.
4. Você nasce em **Flerin**. Comandos: `/verden list`, `/verden tp <id>` (ex.: `jord`, `nagdaar`, `flerin`, `veroogh`, `montainezz`), `/verden where`, `/verden calendario` (meses mecânicos de 28 dias). O item **Calendário de Verden** também pode ser obtido com `/give @p verden_world:calendar`; use-o com botão direito para consultar data e hora.
5. Ao gerar áreas novas, espere: tudo é gerado sob demanda. F3 mostra o local mais próximo.
- Opções JVM: `-Dverden.markers=false` (sem obeliscos), `-Dverden.pendingRivers=false` (sem os trechos de rio pendentes).

## Estrutura
- `data/` — fontes canônicas editáveis (`locations.json`, `regions.json`, `biomes.csv`); `reference/` — os mapas originais.
- `tools/build_rasters.py` — gera deterministicamente os rasters em `src/main/resources/verden_world/maps/`.
- `src/main/java/.../core` — núcleo sem dependência de Minecraft (terreno determinístico); `.../world` — cola Fabric (gerador, bioma, comandos).
- `tools/run_checks.sh` — testes do núcleo; `tools/java/Preview.java` — imagens em `docs/images/`.
- Namespace: `verden_world` (não colide com outros mods Verden).

Veja `docs/DIVERGENCIAS_E_LIMITES.md`.
