# Mods obrigatórios — Verden-World (Minecraft 1.21.1 / Fabric)

Esta branch exige os três mods abaixo. O Fabric Loader bloqueia a inicialização se algum estiver ausente. Instale versões Fabric para Minecraft 1.21.1.

| Mod | Versão fixada para a configuração | Link oficial |
|---|---:|---|
| Handcrafted | 4.0.3 | https://modrinth.com/mod/handcrafted |
| Another Furniture | 4.0.2 | https://modrinth.com/mod/another-furniture |
| Immersive Furniture | 0.5.0+1.21.1 | https://modrinth.com/mod/immersive-furniture/version/0.5.0%2B1.21.1 |

## Instalação

1. Instale Minecraft Java 1.21.1, Fabric Loader (0.16.0 ou superior) e Fabric API.
2. Baixe as versões Fabric indicadas acima. Confira se a página do arquivo selecionado identifica explicitamente Minecraft 1.21.1 e Fabric.
3. Coloque os três arquivos JAR na pasta `mods/`.
4. Coloque o JAR do Verden-World na mesma pasta.
5. Inicie o perfil Fabric 1.21.1.

Se um dos três mods estiver ausente, o jogo não inicia com esta versão do Verden-World. Isso é intencional: são dependências obrigatórias, não recomendações.

## Por que estes três?

- **Handcrafted** oferece um catálogo amplo de móveis e decoração.
- **Another Furniture** acrescenta móveis de estilo vanilla e assentos; a integração de entidades sentadas será validada no jogo antes de ser considerada concluída.
- **Immersive Furniture** permite criar e usar móveis personalizados, com suporte a estados e interações.

## Licenças e redistribuição

Os projetos indicam licenças diferentes: Handcrafted usa Terrarium Licence, Another Furniture usa licença personalizada e Immersive Furniture usa GPL-3.0-only. Para respeitar os autores, este repositório não incorpora nem redistribui os arquivos JAR de terceiros. Baixe-os diretamente das páginas oficiais. Um ZIP de instalação pode conter esta lista e os links, mas não deve incluir cópias dos JARs sem autorização expressa dos respectivos titulares.

## Nota técnica

As dependências são declaradas em `fabric.mod.json`:
- `handcrafted`
- `another_furniture`
- `immersive_furniture`

O projeto ainda precisa de testes de integração dentro do cliente Minecraft para verificar conflitos, receitas, renderização e comportamento de NPCs. A simples exigência de dependências não significa que todos os móveis já estejam integrados à IA dos habitantes.
