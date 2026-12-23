# Produção física nas oficinas

## Estado da implementação

Os três residentes de demonstração podem transformar insumos em produtos quando chegam ao destino de trabalho e encontram:

1. uma estação compatível com seu perfil;
2. um baú ou barril próximo;
3. os insumos necessários no inventário;
4. espaço livre para o produto.

A produção ocorre no servidor, consome os insumos do inventário e deposita os resultados no mesmo armazenamento. O intervalo mínimo atual é de 1.200 ticks por residente. O instante da última produção é persistido na entidade, portanto sair e voltar ao mundo não reinicia o intervalo.

| Perfil | Estações aceitas | Insumo | Produto |
|---|---|---|---|
| Amália — padeira | Fornalha, defumador | 3 trigo | 1 pão |
| Tomás — agricultor | Composteira | 4 sementes de trigo | 1 farinha de osso |
| Ivo — carpinteiro | Bancada de trabalho | 1 tronco de carvalho | 4 tábuas de carvalho |

Os produtos **farinha de osso** e **tábuas de carvalho** também estão cadastrados no mercado regional e podem ser comprados ou vendidos pela aba Mundo do painel. A negociação exige proximidade física de uma banca atendida em Flerin, Veroogh ou Jord. A interface continua sendo o painel `/verden`, sem uma segunda tela de loja.

## Consignação física para o mercado

Baús ou barris renomeados para **Consignação** (ou **Consignação de Verden**) e colocados a até quatro blocos de uma banca funcionam como ponto de consignação. Recipientes sem esse nome explícito são ignorados, para evitar que o sistema retire itens de baús comuns do jogador. A cada 200 ticks, o servidor consulta somente bancas cujos chunks já estão carregados e transfere pão, farinha de osso e tábuas de carvalho para o estoque persistente da região. São as saídas correspondentes às três receitas de oficina.

Cada produto tem limite compartilhado de oito unidades por região a cada ciclo, independentemente do número de bancas, e respeita o teto regional de 100.000 unidades. Os itens são removidos do inventário físico antes de creditar o estoque comercial; assim, a mesma unidade não permanece no baú e na banca. Todos os baús/barris elegíveis próximos são considerados em ordem de distância; um mesmo armazenamento só é processado uma vez por ciclo, mesmo se estiver ao alcance de mais de uma banca. O sistema não cria transporte automático: o jogador ou os moradores ainda precisam levar os produtos até o ponto de consignação. Essa logística é uma adaptação de gameplay, não um fato canônico.

## Limites e segurança

- Enquanto o intervalo de produção estiver ativo, a rotina não procura estações nem baús a cada ciclo; o menor cooldown do perfil é verificado antes das buscas físicas.

- A busca só consulta chunks já carregados.
- O morador precisa estar próximo à estação; não há produção remota.
- A seleção considera em conjunto estação e armazenamento: um baú sem insumos ou sem espaço não faz uma oficina inutilizável bloquear outra combinação válida próxima.
- A capacidade do armazenamento é validada por uma política isolada e testável: insumos suficientes e espaço para toda a saída são requisitos simultâneos.
- O serviço não cria itens: entradas reais são retiradas do armazenamento.
- A chave região/produto/dia é validada antes de qualquer remoção física; entradas com separadores ambíguos, campos vazios ou dias negativos não são persistidas nem consumidas.

O estoque regional persistente é limitado a 100.000 unidades por mercadoria e região/dia. Atualizações usam aritmética de 64 bits antes do limite, evitando overflow e valores negativos mesmo diante de entradas inválidas. Essa proteção é uma regra técnica de segurança do estado, não uma regra canônica de Verden.
O carregamento do estado também valida chaves e valores persistidos e limita a 4.096 registros. Registros antigos são removidos fora da janela de três dias quando a limpeza é necessária; se ainda houver excesso, os registros mais antigos são descartados em ordem determinística até respeitar o limite rígido. A leitura seleciona os registros mais recentes sem depender da ordem interna do NBT e mantém a memória limitada ao teto. Dados malformados não interrompem o carregamento do mundo.
- Se não houver insumos ou espaço para o resultado, nada é consumido e o intervalo não é iniciado.
- A estação precisa corresponder ao ofício; um morador não usa a oficina de outro.
- O serviço não altera inventários de jogadores diretamente nem substitui as receitas normais de fabricação.

## Fronteira canônica

As receitas, os tempos e as associações entre moradores e estações são adaptações de gameplay. Não afirmam que esses personagens, suas oficinas ou essas práticas existam nos livros *Prelúdio* e *Agouro*.

A lista de estações é intencionalmente restrita: alto-forno não é usado para assar alimentos, cortador de pedras não transforma madeira em tábuas e tear não é uma oficina de carpintaria. Essas combinações foram removidas para que a proximidade física não implique receitas sem relação com a estação.
