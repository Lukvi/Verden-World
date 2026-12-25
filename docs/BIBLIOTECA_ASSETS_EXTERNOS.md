# Biblioteca externa de assets — Verden-World

Este documento registra fontes externas aprovadas para avaliação. Os pacotes originais não devem ser despejados diretamente no resource pack nem convertidos em massa sem validação visual e técnica.

## Pacotes selecionados

### Quaternius — Medieval Village MegaKit

- Fonte oficial: https://quaternius.com/packs/medievalvillagemegakit.html
- Download do autor: https://quaternius.itch.io/medieval-village-megakit
- Licença declarada: CC0 1.0.
- Catálogo oficial: 304 modelos.
- Formatos anunciados: FBX, OBJ, Blend e glTF.
- Conteúdo: paredes modulares, pisos, telhados, escadas, portas, janelas, trepadeiras e peças de arquitetura.
- Versão Standard gratuita anunciada no itch.io: ZIP de 153 MB. Versões Pro e Source são pagas.

**Uso previsto em Verden:** fonte de peças arquitetônicas para prototipar fachadas, volumes, telhados e interiores. Não deve substituir a identidade regional: cada conjunto precisa ser selecionado conforme a arquitetura documentada de Flerin, Jord, Veroogh, Montainezz, Rodi e demais localidades.

### Quaternius — Fantasy Props MegaKit

- Fonte oficial: https://quaternius.com/packs/fantasypropsmegakit
- Download do autor: https://quaternius.itch.io/fantasy-props-megakit
- Licença declarada: CC0 1.0.
- Catálogo oficial: 211 modelos.
- Formatos anunciados: FBX, OBJ, Blend e glTF.
- Conteúdo: mobiliário, livros, ferramentas, armas, vegetais, poções, baús e bancas.
- Versão Standard gratuita anunciada no itch.io: ZIP de 143 MB. Versões Pro e Source são pagas.

**Uso previsto em Verden:** mobiliar interiores e dar variedade a oficinas, lojas, cozinhas, tavernas, bibliotecas e mercados. Priorizar objetos que combinem com a escala e o estilo pixelado/cúbico do Minecraft.

### Kenney — Fantasy Town Kit

- Fonte oficial: https://kenney.nl/assets/fantasy-town-kit
- Licença declarada: CC0 1.0.
- Catálogo oficial: 160 peças.
- Atualização 2.0: kit completamente refeito.
- Conteúdo: kit 3D estilizado para cidades medievais, paredes e construções.

**Uso previsto em Verden:** biblioteca complementar para comparar silhuetas e módulos de edifícios. A página oficial consultada não especifica os formatos de exportação; confirmar o conteúdo do ZIP antes de definir conversores.

## Compatibilidade com Minecraft

Os pacotes Quaternius e Kenney são bibliotecas de modelos 3D, não mods Fabric prontos. Minecraft Java 1.21.1 não carrega FBX, OBJ ou glTF como modelos de bloco vanilla. A conversão exige uma estratégia de renderização compatível com o jogo.

O projeto já possui GeckoLib 4.9.6. A avaliação deve comparar:
1. Importação do modelo original em uma ferramenta compatível, preservando os arquivos fonte.
2. Conversão/otimização de malhas, materiais e texturas para um formato aceito pelo renderer escolhido.
3. Renderização em uma cena de teste com escala Minecraft, colisão e iluminação realistas.
4. Medição de quantidade de polígonos, draw calls, memória de textura e impacto em chunks.
5. Comparação com o estilo visual atual do Verden-World antes de selecionar qualquer asset para uso em construções.

Não converter automaticamente centenas de modelos e não gerar centenas de blocos novos só para expor cada peça. Primeiro selecionar um pequeno conjunto coerente: parede, janela, porta, telhado, mesa, cadeira, estante, cama, baú e luminária.

## Regras de integração

- Preservar o arquivo original e sua licença junto ao material de origem.
- Manter um registro por asset: autor, URL oficial, licença, nome do arquivo, hash, formato e modificações feitas.
- CC0 permite reutilização ampla, mas não dispensa registrar a procedência para auditoria.
- Não copiar materiais Pro/Source pagos quando apenas a versão Standard gratuita foi obtida.
- Não incluir arquivos binários grandes no histórico Git sem necessidade. Preferir um pacote de assets versionado externamente ou um fluxo de download documentado, com hashes e licenças.
- Não usar assets de terceiros como substitutos indiscriminados de arquitetura canônica; a referência textual/cartográfica de Verden prevalece.
- Não declarar uma construção aprovada por passar em compilação: precisa de screenshot no cliente e inspeção de dentro e de fora.

## Estado da aquisição

As páginas oficiais, as quantidades e as licenças foram verificadas. Os arquivos ZIP ainda não estão no repositório. A obtenção do ZIP do itch.io depende do fluxo de download da própria plataforma; não usar mirrors não oficiais. O arquivo do Kenney deve ser obtido pela página oficial do autor. A conversão e integração ficam pendentes até que os arquivos possam ser inspecionados localmente.
