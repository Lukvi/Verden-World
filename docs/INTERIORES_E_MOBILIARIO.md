# Interiores e mobiliário dos assentamentos

## Princípio
As construções devem ser utilizáveis por dentro, não apenas fachadas. A camada comum de mobiliário complementa as plantas de cada localidade sem substituir os elementos arquitetônicos próprios.

## Implementação
- Moradias recebem camas completas, baús, mesas e bancos próprios de Verden, bancadas de trabalho, barris, estantes e iluminação suspensa.
- Lojas, oficinas e edifícios de serviço recebem balcões, assentos, armazenamento, uma estação coerente com a função e iluminação.
- A carpintaria naval do Porto de Jord usa um perfil próprio: stonecutter para corte, crafting table para montagem, barris para ferragens/peças e madeira preparada; não reutiliza por engano o perfil de cartografia.
- O mobiliário de interiores usa peças reais de Another Furniture e Handcrafted (mesas, cadeiras, gavetas, prateleiras, escrivaninhas e bancos), além de móveis próprios de Verden. Os blocos dos mods são dependências obrigatórias do pacote-base.
- A disposição é determinística por coordenada/variante, respeita os limites do chunk e usa o piso calculado pela estrutura.
- Nas moradias, mesa e assentos ficam agrupados fora do eixo central; o corredor de circulação entre entrada e fundo permanece desobstruído.
- Flerin e Villaes preservam seus interiores específicos existentes; a camada comum amplia sobretudo as localidades que antes tinham apenas mobiliário mínimo.
- A composição é adaptação de gameplay. Não estabelece novos detalhes canônicos dos livros.

## Validação
`SettlementInteriorChecks` verifica quantidade mínima de mobiliário, camas com estados completos, uso de blocos próprios de Verden, móveis dos mods, determinismo, corredor central livre e as estações específicas da carpintaria naval.
