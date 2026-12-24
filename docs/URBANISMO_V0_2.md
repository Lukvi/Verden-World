# Sistema urbano — primeira camada experimental (v0.2)

## O que entrou nesta etapa

O gerador de chunks agora chama `SettlementGenerator` depois do terreno, das árvores e da cobertura do solo. O sistema trabalha apenas com localidades habitadas reconhecidas no arquivo `locations.txt`:

- capitais;
- cidade de montanha;
- vilas;
- vilas portuárias e militares;
- assentamentos em ilhas.

Florestas, pântanos, lagos, acidentes geográficos, torres isoladas, reservas e pontos de mineração não recebem bairros residenciais automaticamente.

## Composição gerada

Cada assentamento recebe uma praça central pavimentada, com pequeno elemento de água e pontos de iluminação. Em torno dela, o gerador seleciona lotes de forma determinística, preservando dois eixos de circulação e um caminho sinuoso. As casas variam em largura, profundidade, altura, materiais regionais, janelas e telhados.

As casas da primeira versão incluem:
- fundação e piso;
- paredes com pilares;
- janelas;
- entrada com porta;
- telhado de duas águas;
- divisão interna simples;
- armazenamento, bancada de trabalho, fornalha, estante, assentos e iluminação.

As paletas iniciais são distintas para Nagdaar, Jord, Flerin e Veroogh/Koold. A densidade também varia por região; Nagdaar recebe maior ocupação e casas menores/mais compactas.

## Regras técnicas

- A planta de cada localidade é determinística, independente da ordem de geração dos chunks.
- O plano de casas é calculado uma vez e mantido em cache durante a sessão.
- Cada chunk escreve apenas os blocos que pertencem aos seus limites; casas podem cruzar bordas sem depender da ordem de geração.
- Os obeliscos de depuração ficam desligados por padrão.
- `-Dverden.settlements=false` desativa essa camada.
- `-Dverden.markers=true` reativa obeliscos para inspeção de coordenadas.

## Limitações intencionais desta etapa

Esta ainda não é a versão final das cidades. Não foram implementados nesta etapa:
- castelos completos e seus interiores especializados;
- tavernas, lojas, oficinas e mercados como edifícios próprios;
- NPCs e pontos de surgimento;
- mobiliário específico dos mods externos;
- adaptação de neve, iluminação urbana e relevo de cada bairro;
- atualização retroativa de chunks já gerados.

Os móveis usados agora são blocos vanilla, como substitutos provisórios. A integração com blocos de mods será feita por compatibilidade opcional, sem alterar os JARs dos mods externos.

## Validação necessária

O CI deve compilar o mod e executar as verificações existentes do núcleo. A validação visual e de desempenho em Minecraft 1.21.1 ainda precisa ser feita em mundo de teste. Como o terreno é de escala 1:1, a densidade, a quantidade de casas e o tempo de geração devem ser observados antes de ampliar os raios dos assentamentos.
