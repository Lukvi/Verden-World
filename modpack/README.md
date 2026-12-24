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

As versões de referência, dependências e links oficiais estão em [docs/CATALOGO_MODS.md](../docs/CATALOGO_MODS.md) e [docs/MODS_OBRIGATORIOS.md](../docs/MODS_OBRIGATORIOS.md).

Baixe os arquivos JAR diretamente das páginas dos autores. Este repositório não redistribui arquivos de terceiros.

- O caixote decorativo de Verden também está liberado como assento no SitOnEverything; isso é uma conveniência de gameplay, não transforma o bloco em móvel com inventário.


## RoadWeaver — perfil experimental, não usar no mundo principal

Versão de referência: [RoadWeaver 2.3.2 para Fabric 1.21.1](https://modrinth.com/mod/roadweaver/version/zeuoLu1S). Licença MIT. Download sempre pela página oficial.

RoadWeaver gera estradas automaticamente entre estruturas, mas o Verden-World já tem uma malha própria. **Não instale este mod no perfil principal por enquanto.** Ele pode remover árvores, cortar/preencher terreno e sobrepor caminhos; além disso, o autor informa que estradas não são geradas em chunks já carregados.

Para avaliação:
1. Duplique a instância e crie um mundo descartável com seed/configuração equivalente.
2. Não reutilize o save principal.
3. Desative a geração de estradas própria apenas nesse perfil de teste.
4. Configure uma whitelist explícita para estruturas de Verden e confira a dependência Cloth Config na versão escolhida.
5. Compare o resultado em áreas urbanas, rurais, florestas, encostas e travessias de rios antes de recomendar o mod.

RoadWeaver está marcado como sugestão opcional no `fabric.mod.json`, não como dependência obrigatória. A avaliação técnica está em [docs/CATALOGO_MODS.md](../docs/CATALOGO_MODS.md).

## Biblioteca de modelos externos

As fontes CC0 selecionadas para arquitetura e decoração estão documentadas em [docs/BIBLIOTECA_ASSETS_EXTERNOS.md](../docs/BIBLIOTECA_ASSETS_EXTERNOS.md). Os modelos originais ainda não foram adicionados ao resource pack: FBX/OBJ/glTF não são modelos de bloco vanilla, então precisam passar por importação, conversão, otimização e inspeção visual antes de qualquer integração.
