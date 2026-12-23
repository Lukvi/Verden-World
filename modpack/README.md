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
