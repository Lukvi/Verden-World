# Verden-World

O projeto **Verden-World** pretende transformar Verden em um mundo jogável e persistente para Minecraft (Fabric 1.21.1): mapa geográfico compactado a 75% para aproximar regiões e valorizar cidades, habitantes, sociedade, profissões, economia, itens e outros conteúdos dos livros. O mundo deve existir independentemente do jogador, que começa livre para construir sua própria vida.

**Estado atual: versão experimental jogável em preparação — fundação geográfica, sistemas de mundo, painel central e introdução 3D completa (rua moderna, acidente encenado e encontro com Lys).** O gerador contempla relevo, oceanos, rios, lagos, biomas e 58 localidades posicionadas. A revisão visual amplia florestas, campos, pântanos, manguezais, desertos, badlands, geleiras, rios e lagos com vegetação e formações naturais próprias. Flerin recebe cinco distritos, muralhas, casas de adobe reinterpretadas, praça-oásis, zigurate Mubarak e edifícios religiosos/comerciais. As construções e a vegetação ainda são etapas experimentais, sujeitas a inspeção no Minecraft. A malha local de ruas já é gerada ao redor dos assentamentos; Villaes ganhou praça central, casas reorganizadas e caminho que procura uma praia real próxima. Consulte [Diagnóstico automático](docs/DIAGNOSTICO_AUTOMATICO.md), Consulte [Mapa de cobertura](docs/MAPA_DE_COBERTURA.md), [Visão e roteiro](docs/VISAO_E_ROTEIRO.md), [Paisagem e biomas](docs/PAISAGEM_E_BIOMAS.md) e [Arquitetura de Flerin](docs/ARQUITETURA_FLERIN.md).

## Escala e coordenadas
- 1 bloco = 1 m; 300 blocos por pixel do mapa colorido (escala geográfica 0,75). Continente ≈ 259 × 225 km; mundo todo ≈ 410 × 307 km. Distâncias entre regiões, rios e lagos foram reduzidas em 25%; casas, ruas e personagens continuam em escala normal do Minecraft.
- Origem (0,0) = centro do lago da **Interseção dos Rios**. X leste, Z sul. Nível do mar Y=63.
- As localidades não exibem obeliscos provisórios por padrão. Para depuração cartográfica, ative `-Dverden.markers=true`; capitais, localidades e posições pendentes recebem marcadores distintos.

## Como testar (ainda falta validação visual no cliente Minecraft)
1. Use a branch `feature/verden-panel-events` e obtenha o `.jar` da execução bem-sucedida mais recente na aba *Actions* → artefato `verden-world-jar`. Não use artefatos de execuções antigas ou de outras branches. (Alternativamente, compile com Gradle usando JDK 25 para executar o Loom; o bytecode do mod continua Java 21.)
2. Instale Minecraft **1.21.1**, Fabric Loader ≥ 0.16, **Fabric API**, **GeckoLib 4.9.6**, Handcrafted 4.0.3, Another Furniture 4.0.2 e Immersive Furniture 0.5.0+1.21.1. Coloque os JARs dessas dependências e `verden-world-*.jar` em `mods/`.
3. *Criar novo mundo → Mais opções → Tipo de mundo: clique no botão até aparecer **Verden**. Ative cheats.
4. A introdução começa numa rua moderna construída em 3D com blocos do Minecraft. O jogador observa o carro aproximar-se da faixa de pedestres e a cena do acidente é encenada sem violência gráfica; em seguida, desperta no salão construído com blocos reais e encontra Lys em modelo 3D GeckoLib. Ao concluir a conversa e escolher um nome, retorna ao ponto inicial em **Flerin**, onde começa a exploração livre. Use `/verden` para abrir o painel central (Início, Vida, Mundo, Pessoa, Pedidos, Cozinha e RPG). A aba Mundo permite abrir o Atlas. A aba Início também reúne anúncios locais; operadores podem publicar avisos pelo botão Novo aviso. `/verden tp <id>` permanece disponível apenas para operadores como ferramenta de depuração (ex.: `jord`, `nagdaar`, `flerin`, `veroogh`, `montainezz`). O item **Calendário de Verden** também pode ser obtido com `/give @p verden_world:calendar`; use-o com botão direito para consultar data e hora. Consulte [Painel de Verden](docs/PAINEL_DE_VERDEN.md) e [Acontecimentos no painel](docs/SISTEMA_DE_EVENTOS.md).
5. Ao gerar áreas novas, espere: tudo é gerado sob demanda. F3 mostra o local mais próximo.
- Opções JVM: `-Dverden.markers=true` (exibe obeliscos temporários de depuração), `-Dverden.pendingRivers=false` (sem os trechos de rio pendentes).


## Mods obrigatórios para jogar
Além do Fabric Loader e do Fabric API, esta configuração do Verden-World exige três mods de móveis: **Handcrafted 4.0.3**, **Another Furniture 4.0.2** e **Immersive Furniture 0.5.0** — todos para Fabric e Minecraft 1.21.1. Instale os três arquivos `.jar` na pasta `mods/` junto com o Verden-World. Sem qualquer um deles, o Fabric Loader impedirá a inicialização, intencionalmente.

Consulte [Início jogável](docs/INICIO_JOGAVEL.md) e [Mods obrigatórios e instalação](docs/MODS_OBRIGATORIOS.md) para os links oficiais, versões e observações de licença. Os JARs são distribuídos pelos próprios autores; o repositório Verden-World não os redistribui.


## Ecossistema de mods
O projeto mantém uma seleção de mods obrigatórios e complementares para ampliar decoração, vida cotidiana, agricultura, sons e desempenho. Consulte [Mods obrigatórios](docs/MODS_OBRIGATORIOS.md) e o [Catálogo de mods](docs/CATALOGO_MODS.md). Os complementares ainda não são dependências: entram após testes de compatibilidade com o gerador, habitantes e sistemas próprios de Verden.

## Estrutura
- `data/` — fontes canônicas editáveis (`locations.json`, `regions.json`, `biomes.csv`); `reference/` — os mapas originais.
- `tools/build_rasters.py` — gera deterministicamente os rasters em `src/main/resources/verden_world/maps/`.
- `src/main/java/.../core` — núcleo sem dependência de Minecraft (terreno determinístico); `.../world` — cola Fabric (gerador, bioma, comandos).
- `tools/run_checks.sh` — testes do núcleo; `tools/java/Preview.java` — imagens em `docs/images/`.
- Namespace: `verden_world` (não colide com outros mods Verden).

Veja `docs/DIVERGENCIAS_E_LIMITES.md`.

## Roupas, clima e alfaiatarias

- **Roupas:** um conjunto por região, simples ou sob medida (dura o triplo, protege mais e aceita cor).
- **Clima:** frio, calor, roupa molhada, nevasca e tempestade de areia; fogo, sopas, bebidas e teto ajudam.
- **Alfaiatarias:** vendem pela tela de loja, nas abas "Simples" e "Sob medida" (encomenda de 5 minutos).
- **Cantil e garrafa térmica:** seis goles; enchem na água e na fogueira.
- **Portões:** clique para erguer; descem sozinhos.

Ainda falta a conferência visual dentro do jogo.
