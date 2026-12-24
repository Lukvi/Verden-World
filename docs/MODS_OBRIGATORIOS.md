# Mods obrigatórios — Verden-World (Minecraft 1.21.1 / Fabric)

Esta configuração exige os quatro mods abaixo, além do Fabric Loader e Fabric API. O Fabric Loader bloqueia a inicialização se alguma dependência declarada estiver ausente. Instale sempre arquivos Fabric para Minecraft 1.21.1.

| Mod | Versão da configuração | Link oficial |
|---|---:|---|
| GeckoLib | 4.9.6 | https://modrinth.com/mod/geckolib |
| Handcrafted | 4.0.3 | https://modrinth.com/mod/handcrafted |
| Another Furniture | 4.0.2 | https://modrinth.com/mod/another-furniture |
| Immersive Furniture | 0.5.0+1.21.1 | https://modrinth.com/mod/immersive-furniture/version/0.5.0%2B1.21.1 |

## Instalação

1. Instale Minecraft Java 1.21.1, Fabric Loader 0.16.0 ou superior e Fabric API compatível.
2. Baixe os quatro mods da tabela. Confirme que cada arquivo selecionado é para Fabric e Minecraft 1.21.1.
3. Coloque os quatro JARs na pasta `mods/`.
4. Coloque o JAR do Verden-World na mesma pasta.
5. Inicie o perfil Fabric 1.21.1.

## Por que são dependências?

- **GeckoLib** anima o modelo 3D de Lys e outros personagens articulados.
- **Handcrafted**, **Another Furniture** e **Immersive Furniture** fornecem o conjunto de móveis escolhido para a ambientação e a vida cotidiana.

## Licenças e redistribuição

Os projetos têm licenças próprias. Para respeitar os autores, este repositório não incorpora nem redistribui os arquivos JAR de terceiros. Baixe-os diretamente das páginas oficiais. Um pacote de instalação pode conter o manifesto, instruções e links, mas não cópias dos JARs sem autorização dos titulares.

## Uso nas construções geradas

- **Another Furniture:** cadeiras, mesas, gavetas, bancos e prateleiras são colocados nos interiores residenciais e comerciais.
- **Handcrafted:** cadeiras, bancos, escrivaninhas, criados-mudos e prateleiras complementam os mesmos interiores.
- **Immersive Furniture:** os residentes podem usar os assentos compatíveis encontrados no mundo. A colocação automática de modelos da biblioteca online ainda não está habilitada; ela depende dos dados de cada peça e do registro de mobiliário do próprio mod.

## Compatibilidade

A geração de móveis do Another Furniture e do Handcrafted usa os IDs de bloco oficiais dos projetos. A validação automatizada confere a presença desses blocos nos layouts residenciais e de trabalho; a orientação, as animações e a interação final ainda precisam de teste visual dentro do cliente Minecraft.
