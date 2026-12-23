# Carroça de carga — protótipo funcional

## O que já funciona nesta etapa

- O item **Carroça de carga** pode ser colocado no mundo sobre o bloco clicado; a posição é validada para impedir que a entidade apareça dentro de blocos ocupados.
- A entidade usa o inventário persistente de 27 espaços de um veículo de armazenamento vanilla.
- O inventário abre com interação e é salvo pelo próprio sistema de entidades do Minecraft.
- Para engatar: deixe a carroça próxima de um cavalo e clique no cavalo segurando uma guia. O mod transfere a guia para a carroça, usando o sistema de engate/leash já existente no Minecraft.
- A guia pode ser desengatada pelo comportamento padrão do veículo.

## Segurança de posicionamento

A colocação usa o topo do bloco clicado mesmo quando o jogador interage pela lateral. Antes de criar a entidade, o mod verifica se o espaço está livre; se estiver bloqueado, a colocação falha sem consumir o item.

## Limitação visual e física conhecida

Esta é uma primeira prova de funcionamento, não a versão final da carroça: por baixo, a entidade ainda reutiliza a entidade de baú sobre barco do Minecraft. Portanto, o modelo visível ainda é semelhante a um barco-baú e a movimentação terrestre não tem física própria de rodas/eixos. Isso foi escolhido para validar primeiro inventário, persistência e engate com cavalo sem introduzir um sistema de inventário experimental.

## Próxima etapa técnica

1. Substituir o modelo provisório por uma carroça de quatro rodas, eixo, plataforma e arreios.
2. Implementar física terrestre própria, com velocidade e arrasto condicionados ao cavalo e à carga.
3. Fazer o cavalo posicionar-se à frente da carroça e sincronizar rotação/tração.
4. Adicionar quebra/recuperação da carroça sem perder os itens transportados.
5. Integrar carroças e cargas à economia e às rotas comerciais dos assentamentos.

A entidade atual guarda os itens em NBT pelo sistema vanilla. A troca futura do modelo não deve alterar o formato do inventário nem apagar cargas existentes.
