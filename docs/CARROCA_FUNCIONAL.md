# Carroça de carga — protótipo funcional

## O que já funciona nesta etapa

- O item **Carroça de carga** pode ser colocado no mundo sobre o bloco clicado; a posição é validada para impedir que a entidade apareça dentro de blocos ocupados.
- O ícone do item agora tem um modelo 3D próprio: plataforma de madeira, laterais, quatro rodas e dois varais frontais.
- A entidade usa o inventário persistente de 27 espaços de um veículo de armazenamento vanilla.
- O inventário abre com interação e é salvo pelo próprio sistema de entidades do Minecraft.
- Para engatar: deixe a carroça próxima de um cavalo e clique no cavalo segurando uma guia. O mod transfere a guia para a carroça, usando o sistema de engate/leash já existente no Minecraft.
- A guia pode ser desengatada pelo comportamento padrão do veículo.

## Segurança de posicionamento

A colocação usa o topo do bloco clicado mesmo quando o jogador interage pela lateral. Antes de criar a entidade, o mod verifica se o espaço está livre; se estiver bloqueado, a colocação falha sem consumir o item.

## Limitação visual e física conhecida

Esta é uma primeira prova de funcionamento, não a versão final da carroça: por baixo, a entidade ainda reutiliza a entidade de baú sobre barco do Minecraft. Portanto, o modelo de quatro rodas existe por enquanto no ícone do item, mas a entidade colocada no mundo ainda aparece como barco-baú e a movimentação terrestre não tem física própria de rodas/eixos. Não considerar a carroça visualmente pronta até a entidade receber modelo e física próprios. Isso foi escolhido para validar primeiro inventário, persistência e engate com cavalo sem introduzir um sistema de inventário experimental.

## Próxima etapa técnica

1. Levar o modelo de quatro rodas do item para a entidade no mundo, com eixo, plataforma, rodas e arreios.
2. Implementar física terrestre própria, com velocidade e arrasto condicionados ao cavalo e à carga.
3. Fazer o cavalo posicionar-se à frente da carroça e sincronizar rotação/tração.
4. Adicionar quebra/recuperação da carroça sem perder os itens transportados.
5. Integrar carroças e cargas à economia e às rotas comerciais dos assentamentos.

A entidade atual guarda os itens em NBT pelo sistema vanilla. A troca futura do modelo não deve alterar o formato do inventário nem apagar cargas existentes.
