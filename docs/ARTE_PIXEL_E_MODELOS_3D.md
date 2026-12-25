# Arte dos itens — pixel art e modelos 3D

A pipeline de recursos do Verden World cria, durante `processResources`, dois recursos para cada item com modelo próprio:

- **Textura pixel art 32×32:** PNG com transparência, paleta por material, contorno escuro, luz/sombra em pixels inteiros e detalhes específicos por família e identificador do item. O filtro permanece nearest-neighbour; não há suavização.
- **Modelo 3D low-poly:** JSON nativo de modelo de item do Minecraft, com elementos cuboides separados para lâmina, guarda, cabo, pomo, cabeça de machado/martelo, placas de escudo, lombada/capas de livros, frascos e outros volumes. Não usa `minecraft:item/diamond_sword`, `minecraft:item/enchanted_book` ou outros pais vanilla como substituto visual.

As texturas e os modelos são gerados no diretório de recursos processados do Gradle, portanto não são confundidos com arquivos-fonte editáveis em `src/main/resources`. O pipeline é determinístico: o mesmo ID sempre produz a mesma arte.

## Escopo desta etapa

Esta é a primeira passagem integrada da direção visual: estabelece arte pixelada própria e geometria tridimensional nativa para o catálogo de itens existente. A geometria é low-poly/cuboide, adequada ao estilo Minecraft; não é uma malha orgânica de alta contagem de polígonos. A revisão visual dentro do cliente continua necessária, especialmente para escala na mão, GUI, armadura e itens com silhuetas muito particulares.

## Como validar

Execute `./gradlew clean processResources` e confira:

- `build/resources/main/assets/verden_world/textures/item/` — PNGs originais 32×32;
- `build/resources/main/assets/verden_world/models/item/` — modelos com elementos 3D e textura `verden_world:item/<id>`.

Depois execute `./gradlew build` e faça inspeção no cliente Minecraft em GUI, primeira pessoa, terceira pessoa e chão.
