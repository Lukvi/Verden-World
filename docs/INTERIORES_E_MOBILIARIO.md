# Interiores e mobiliário dos assentamentos

## Princípio
As construções devem ser utilizáveis por dentro, não apenas fachadas. A camada comum de mobiliário complementa as plantas de cada localidade sem substituir os elementos arquitetônicos próprios.

## Implementação
- Moradias recebem camas completas, baús, mesas e bancos próprios de Verden, bancadas de trabalho, barris, estantes e iluminação suspensa.
- Lojas, oficinas e edifícios de serviço recebem balcões, assentos, armazenamento, uma estação coerente com a função e iluminação.
- A disposição é determinística por coordenada/variante, respeita os limites do chunk e usa o piso calculado pela estrutura.
- Flerin e Villaes preservam seus interiores específicos existentes e agora recebem peças adicionais de Handcrafted e Another Furniture; a camada comum amplia sobretudo as localidades que antes tinham apenas mobiliário mínimo.
- A composição é adaptação de gameplay. Não estabelece novos detalhes canônicos dos livros.

## Validação
`SettlementInteriorChecks` verifica quantidade mínima de mobiliário, camas com estados completos, uso de blocos próprios de Verden e determinismo. A inspeção visual no cliente ainda é necessária para confirmar posicionamento, orientação e interação dos móveis dos mods.
