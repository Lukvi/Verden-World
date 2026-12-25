# Auditoria de Moog's Voyager Structures 4.2.9

## Arquivo recebido

- Nome: `mvs-4.2.9-1.21.jar`
- Mod ID: `mvs`
- Versão no manifesto: `4.2.9-1.21-fabric`
- Minecraft no manifesto: `>=1.21`; manifesto do JAR identifica 1.21.1.
- Loader: Fabric.
- Licença do manifesto: LGPL-3.0.
- Descrição do JAR: 80+ estruturas construídas com blocos e entidades vanilla.

## Inventário técnico

O JAR contém 251 templates `.nbt`, além de definições de estruturas, structure sets, template pools, processadores e tags de biomas. Amostras examinadas:

| Template | Dimensões (X×Y×Z) | Blocos salvos | Entidades |
|---|---:|---:|---:|
| Casa | 20×17×20 | 6.427 | 2 aldeões |
| Celeiro | 15×10×18 | 2.495 | 0 |
| Acampamento | 19×8×13 | 1.897 | 0 |
| Barraca azul | 11×10×8 | 792 | 0 |
| Fonte de pedra | 7×4×8 | 191 | 0 |
| Poço pequeno | 8×5×6 | 216 | 0 |
| Ruínas de castelo | 21×22×18 | 8.240 | 0 |
| Moinho pequeno | 5×8×6 | 240 | 0 |

As amostras acima usam blocos vanilla; os templates listados usam DataVersion 3953. A catedral modular examinada possui peças maiores e algumas peças antigas com DataVersion diferente, então não foi selecionada para qualquer teste imediato.

## Licenciamento — bloqueio de redistribuição dos NBT

O repositório oficial contém `COPYING.md`, que distingue o código/configuração (LGPL-3.0) dos arquivos `.nbt` (© FinnDog/Moog, All Rights Reserved). O documento proíbe extrair os NBT do JAR, modificá-los e redistribuí-los em outro mod, modpack ou datapack sem autorização escrita do titular.

Fonte: https://github.com/Moog-s-Mods/MoogsVoyagerStructures

Consequência: **nenhum NBT foi copiado para o Verden-World**. A licença do manifesto não substitui a restrição específica dos arquivos de estrutura. O JAR original pode ser instalado pelo usuário sem modificações, respeitando as condições do autor.

## Compatibilidade com Verden

O MVS inclui seus próprios structure sets e tags amplas de biomas do Overworld. Isso pode inserir construções sem curadoria no mapa do Verden, inclusive perto de localidades com arquitetura já planejada. A instalação foi registrada apenas como sugestão opcional em `fabric.mod.json`, não como dependência.

Plano de validação:
1. Criar instância e mundo descartáveis.
2. Instalar o JAR original e resolver as dependências declaradas pela página/loader.
3. Inspecionar quais biomas e localidades de Verden recebem as estruturas MVS.
4. Avaliar se a geração pode ser restringida por datapack sem extrair ou alterar os NBT protegidos.
5. Medir conflitos com cidades, estradas, interiores e estruturas próprias.
6. Não habilitar no mundo principal sem resultado visual satisfatório.

## Estado

- JAR recebido e inspecionado.
- 251 NBT identificados; amostras analisadas.
- Licença específica dos NBT confirmada no repositório oficial.
- Nenhum NBT redistribuído ou modificado.
- MVS adicionado somente à lista de sugestões opcionais.
- Teste dentro do Minecraft ainda pendente.
