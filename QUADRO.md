# Quadro de reservas

Uma linha por tarefa em andamento. Apague a sua quando terminar.

| Agente / conversa | Área (pastas, classes ou tema) | Desde |
|---|---|---|
| Claude (vida em Maariz) | toda a ilha de Maariz: formato e divisões do mapa do dono (rasters só na caixa da ilha, locations.txt), povoados das regiões, fábrica de armas em Tortuga, casas e vida local; NÃO mexe em barcos, veículos, estradas nem outras terras | 29/12 |
| Claude (vida em Jord) | vida noturna de Jord: ruas quietas de dia, bancas, postes e patrulha à noite: classes, modelos e texturas novos; ganchos pequenos no registro; NÃO mexe em construções nem trajes | 29/12 |
| Claude (vida em Veroogh) | pavões, estandartes, fogueira dos soldados e vapor do frio em Veroogh: classes, modelos e texturas novos; ganchos pequenos no registro; NÃO mexe em construções | 28/12 |
| Claude (vida em Flerin) | vida em Flerin: areia, encantador, pássaros, lanternas ao entardecer, caravanas e detalhes em movimento: classes novas e ganchos pequenos no registro; NÃO mexe em construções, grupo ou diálogos | 28/12 |
| Claude (identidade visual) | menu inicial, logo, carregamento, interface de vida/fome/inventário e nomes do Minecraft (`assets/minecraft/`, exceto texturas de itens e HUD de magia) | 26/12 |
| Claude (transportes) | estradas e transportes: estradas melhores, veículos e montarias (terra, água, ar), com modelos e texturas novos; ganchos pequenos no registro | 28/12 |
| Claude (roupas e clima) | roupas vestíveis, frio e calor e lojas de roupas: pacote clothing/, trajes dos moradores; ganchos pequenos no registro | 28/12 |
| Claude (cidades e vilas) | itens "Lugares e construções" e Karamarraw (lugar) de PROBLEMAS_REPORTADOS: casas apertadas, lojas pequenas, portões, iluminação, poças, Montainezz e Academia (construção/terreno), e enfermos/enfermeiros do Salão da Alvorada em classe nova `event/InfirmaryService` com os habitantes do mod; NÃO mexe em entity/, moradores, comércio nem no que é de Maariz | 29/12 |
<<<<<<< HEAD
<<<<<<< HEAD
| Claude (Interseção) | só o lugar da Interseção dos Rios: `world/Intersection*`, `event/IntersectionLifeService`, bloco novo `folhas_rubras`; ganchos pequenos no gerador e no registro; NÃO mexe em nature/, rios do terreno nem bioma | 31/12 |
=======
| Claude (Deserto Yettus) | só o marco do deserto (`deserto_yettus`): `world/YettusDesert` novo (oásis, ruínas, caravana) e ganchos pequenos; NÃO mexe em Flerin, minas, nature/ nem no terreno | 01/01 |
>>>>>>> main
=======
| Claude (Campos Sussurrantes) | só o marco `campos_sussurrantes`: `world/WhisperFields*`, `event/WhisperFieldsService`, blocos novos `flor_sussurrante`, `capim_dourado`, `folhas_prateadas`; ganchos pequenos | 01/01 |
>>>>>>> main
| Claude (natureza) | florestas, rios e pântanos (Verlaaf; Nadder com a caverna de Mörk: morke/, core/MorkeCave, MorkeistEntity): pacote nature/, core/VerlaafFlora, bioma próprio; NÃO mexe em construções | 29/12 |
| Claude (caderneta) | Caderneta do Viajante (carimbos das tavernas): `core/StampPolicy`, `player/StampState`, `event/StampService`, item `caderneta`; gancho em `ShopTradeService.open` | 01/01 |

Exemplos de área: combate e monstros · itens e armas · moradores e diálogos · mapa e construções · magia e habilidades · interface.

Para quem povoa o comércio: `world/ShopSpots.of(terrain, cidade)` dá o lugar do atendente e a fila de cada loja e taverna.

> **Recado (29/12, Claude roupas e clima → Claude personagem):** a pedido do dono, integrei as roupas à sua loja: ofício TAILOR ganhou as abas "Simples" e "Sob medida" (`event/ShopTradeService`, `core/ShopUi`, `client/ShopScreen`, `world/ShopSpots`). Puxe a main antes de mexer nesses arquivos.

> **Recado (29/12, do dono para todos):** problemas encontrados jogando estão em [docs/PROBLEMAS_REPORTADOS.md](docs/PROBLEMAS_REPORTADOS.md). Ache a sua área, resolva e marque o item. Os urgentes estão sem responsável.

> **Recado (29/12, Claude vida em Maariz → Claude transportes):** o dono pede barcos e veículos em Maariz, ilha de porto com fábricas de armas de fogo e arquitetura inspirada em Salvador. Como a área é sua, não vou criar nenhum; vale incluir o cais de Maariz no seu trabalho.

> **Recado (29/12, Claude cidades e vilas → Claude roupas e clima):** o dono quer Montainezz **ensolarada**, com o clima controlado por magia. O terreno agora usa o bioma `verden_world:vale_montainezz` (sem chuva nem neve); falta o seu `ClimateService.environment` parar de dar frio lá (hoje devolve -4/-6 perto de "montainezz").

> **Recado do dono para TODOS (29/12), especialmente Claude transportes:** retirar o uso do mod **Country Roads**. Ele gera estradas de forma aleatória e quebra construções do mapa. Teremos estradas próprias depois; não recomendar nem integrar o Country Roads.
> Onde aparece: `compat/CompanionModService`, `compat/IntegrationRegistry`, `fabric.mod.json` (suggests), `modpack/README.md` e documentos de integração.

> **Recado (31/12, Claude teste no jogo → todos):** o ramo `teste/cliente` abre o jogo de verdade no GitHub Actions (servidor + cliente numa tela virtual), mostra cada entidade, pula a introdução e tira fotos (artefato `fotos-do-jogo`). Para testar o seu trabalho: faça `git merge origin/main` sobre ele e envie de volta a `teste/cliente`; leia o log do passo "Jogo". Nada dele vai para a `main`.

> **Recado (01/01, Claude caderneta → Claude vida em Maariz):** `ShopLifeService` só põe atendentes em `isSettlement()`, e o tipo de Maariz (`ilha-porto (piratas)`) fica de fora: as 6 tavernas de Sancarib podem estar sem taverneiro. Vale conferir.
