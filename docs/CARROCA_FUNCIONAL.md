# Carroça de carga — protótipo funcional

## O que já funciona nesta etapa

- O item **Carroça de carga** pode ser colocado no mundo sobre o bloco clicado; a posição é validada para impedir que a entidade apareça dentro de blocos ocupados.
- O ícone do item e a entidade colocada no mundo têm modelos 3D próprios: plataforma de madeira, laterais, quatro rodas e dois varais frontais.
- A carroça agora usa um tipo de entidade próprio, sem substituir barcos-baú comuns; o inventário de 27 espaços e o suporte a guia são herdados da implementação vanilla.
- A entidade usa o inventário persistente de 27 espaços de um veículo de armazenamento vanilla.
- O inventário abre com interação e é salvo pelo próprio sistema de entidades do Minecraft.
- Para engatar: deixe a carroça próxima de um cavalo e clique no cavalo segurando uma guia. O mod transfere a guia para a carroça, usando o sistema de engate/leash já existente no Minecraft.
- A guia pode ser desengatada pelo comportamento padrão do veículo.

## Segurança de posicionamento

A colocação usa o topo do bloco clicado mesmo quando o jogador interage pela lateral. Antes de criar a entidade, o mod verifica se o espaço está livre; se estiver bloqueado, a colocação falha sem consumir o item.

## Limitação visual e física conhecida

Esta é uma primeira prova de funcionamento, não a versão final da carroça: a entidade própria ainda herda a base de inventário, colisão e movimentação de ChestBoatEntity. O modelo 3D de quatro rodas já é renderizado no mundo, mas a física ainda é a de um veículo aquático e não simula rodas, eixos, peso da carga ou tração terrestre. A aparência também é uma primeira composição feita com modelos de blocos vanilla; proporções e acabamento precisam de inspeção dentro do Minecraft. Isso foi escolhido para validar primeiro inventário, persistência e engate com cavalo sem introduzir um sistema de inventário experimental.

## Próxima etapa técnica

1. Substituir a composição provisória de blocos por um modelo refinado, com eixos, cubos de roda e arreios.
2. Implementar física terrestre própria, com velocidade e arrasto condicionados ao cavalo e à carga.
3. Fazer o cavalo posicionar-se à frente da carroça e sincronizar rotação/tração.
4. Adicionar quebra/recuperação da carroça sem perder os itens transportados.
5. Integrar carroças e cargas à economia e às rotas comerciais dos assentamentos.

A entidade atual guarda os itens em NBT pelo sistema vanilla. A troca futura do modelo não deve alterar o formato do inventário nem apagar cargas existentes.
