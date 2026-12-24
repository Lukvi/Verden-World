# Moradias próprias dos habitantes

Cada morador permanente recebe um endereço residencial próprio a partir de uma casa já construída na localidade. O endereço salvo é a posição da cama (normalizada para a parte principal da cama), não a posição em que o NPC apareceu.

- A atribuição procura camas em casas existentes num raio horizontal limitado de 48 blocos e até 16 blocos acima/abaixo do ponto de surgimento.
- Cada casa só pode ser atribuída a um morador por vez. Uma área de exclusão ao redor do endereço impede que duas camas do mesmo edifício sejam tratadas como duas casas; residentes já carregados reservam o edifício inteiro.
- O endereço é persistido no NBT da entidade e validado quando o chunk da casa está carregado.
- Moradores antigos cujo endereço apontava apenas para o ponto de spawn passam por migração: o endereço incorreto é descartado e uma cama residencial disponível é atribuída.
- Se não houver casa disponível, um novo habitante permanente não é criado naquele ponto. Viajantes e patrulhas não recebem uma casa civil por esse sistema.
- Na agenda, atividades HOME/REST levam à própria cama atribuída. O NPC não substitui a residência por uma cama aleatória próxima ou por um waypoint genérico da cidade.
- A busca de aproximação à cama continua usando o raio local de 12 blocos e não força carregamento de chunks.

A atribuição de residência é uma adaptação de gameplay. Ela não cria fatos sobre moradias, famílias ou personagens canônicos dos livros.
