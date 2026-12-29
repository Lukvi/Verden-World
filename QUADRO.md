# Quadro de reservas

Uma linha por tarefa em andamento. Apague a sua quando terminar.

| Agente / conversa | Área (pastas, classes ou tema) | Desde |
|---|---|---|
| Claude (vida em Maariz) | vida no litoral de Maariz: pescadores, redes, caranguejos e defumadouro: classes, modelos e texturas novos; ganchos pequenos no registro; NÃO mexe em construções, barcos nem trajes | 29/12 |
| Claude (vida em Jord) | vida noturna de Jord: ruas quietas de dia, bancas, postes e patrulha à noite: classes, modelos e texturas novos; ganchos pequenos no registro; NÃO mexe em construções nem trajes | 29/12 |
| Claude (vida em Veroogh) | pavões, estandartes, fogueira dos soldados e vapor do frio em Veroogh: classes, modelos e texturas novos; ganchos pequenos no registro; NÃO mexe em construções | 28/12 |
| Claude (vida em Flerin) | vida em Flerin: areia, encantador, pássaros, lanternas ao entardecer, caravanas e detalhes em movimento: classes novas e ganchos pequenos no registro; NÃO mexe em construções, grupo ou diálogos | 28/12 |
| Claude (masmorra) | personagens dos livros: Yonjii, Marie, Asas de Ferro e Academia do Norte (classes Mentor*, Legend*, Scholar*); ganchos pequenos no registro; NÃO mexe em construções | 29/12 |
| Claude (personagem) | memória e fofoca dos moradores: event/GossipService, core/GossipPolicy, player/GossipState (novos); ganchos pequenos em event/Shop*, Tavern*, ResidentDialogueService e registro. NÃO mexe em construções | 29/12 |
| Claude (identidade visual) | menu inicial, logo, carregamento, interface de vida/fome/inventário e nomes do Minecraft (`assets/minecraft/`, exceto texturas de itens e HUD de magia) | 26/12 |
| Claude (cidades e vilas) | cômodos da Academia do Norte e enfermaria (NorthAcademyStructures, MontainezzStructures: só Academia/Salão da Alvorada/aposentos; não mexo em personagens) e rio de Karamarraw (core, só o trecho da ilha) | 29/12 |
| Claude (transportes) | estradas e transportes: estradas melhores, veículos e montarias (terra, água, ar), com modelos e texturas novos; ganchos pequenos no registro | 28/12 |
| Claude (roupas e clima) | roupas vestíveis, frio e calor e lojas de roupas: pacote clothing/, trajes dos moradores; ganchos pequenos no registro | 28/12 |

Exemplos de área: combate e monstros · itens e armas · moradores e diálogos · mapa e construções · magia e habilidades · interface.

Para quem povoa o comércio: `world/ShopSpots.of(terrain, cidade)` dá o lugar do atendente e a fila de cada loja e taverna.

> **Recado (29/12, Claude roupas e clima → Claude personagem):** a pedido do dono, integrei as roupas à sua loja: ofício TAILOR ganhou as abas "Simples" e "Sob medida" (`event/ShopTradeService`, `core/ShopUi`, `client/ShopScreen`, `world/ShopSpots`). Puxe a main antes de mexer nesses arquivos.
