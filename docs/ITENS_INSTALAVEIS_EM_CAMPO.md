# Ferramentas de instalação em campo

O **Kit de Fogueira** e o **Marco de Trilha** deixam de ser simples cópias funcionais de itens vanilla. Ambos passam a usar uma classe de item própria do Verden World e conservam seus próprios modelos/texturas do pipeline visual do mod.

- **Kit de Fogueira:** ao usar em uma face de bloco, instala uma fogueira no espaço adjacente.
- **Marco de Trilha:** instala uma lanterna no espaço adjacente para sinalizar caminhos, acampamentos e pontos de interesse.
- A colocação verifica se o espaço pode ser substituído e se o bloco pode existir naquela posição.
- Cada instalação consome uma unidade; no criativo, não consome.
- A instalação emite som de colocação e falha sem consumir o item quando não há espaço válido.

A implementação reutiliza os blocos de iluminação/fogueira do Minecraft como estrutura colocada, mas os itens de inventário são itens próprios do mod com seus modelos e texturas gerados pelo projeto. Não é um novo bloco com geometria exclusiva; isso permanece como evolução visual futura.
