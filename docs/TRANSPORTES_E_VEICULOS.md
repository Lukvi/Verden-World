# Transportes de Verden — referências e implementação

## Referências nos livros

A leitura de `verden.txt` e `Prelúdio e Agouro.txt` confirma diferentes meios de deslocamento:

- **Cavalos:** personagens viajam montados; há mensageira a cavalo, bolsa de sela e encaminhamento da montaria ao estábulo.
- **Carroças:** aparecem em ruas, estradas e comboios; transportam mercadorias, suprimentos e pessoas. Há referências a animais de carga puxando veículos.
- **Carruagens:** usadas em deslocamentos de passageiros entre localidades. Uma delas é descrita como madeira escura com ornamentos dourados.
- **Navios:** aparecem em portos, com convés, marinheiros, carga, barris, caixas e redes.
- **Pequena embarcação à vela:** descrita como robusta e bem conservada, com velas, leme, mapa de rota e viagem marítima de vários dias.

Essas referências são o limite do que esta implementação trata como cânone. O desenho exato de carroças, arreios, carruagens, cascos, velas, rotas e cronogramas não é fixado quando os livros não o especificam.

## Implementado nesta etapa

- Reutilização da entidade de carroça de carga já existente, com inventário persistente e renderização própria.
- Moradores com ofícios de carroceiro, mercador ou comerciante podem aparecer conduzindo uma carroça puxada por cavalo.
- Mensageiros podem aparecer montados em cavalos.
- O transporte é materializado apenas perto de jogadores, limitado por jogador e sem forçar carregamento de chunks.
- O morador motorista é um perfil já existente da população; a rotina profissional não o retira da montaria.
- Rotas curtas locais são circuitos de demonstração e **adaptação de gameplay**, não rotas canônicas.

O cavalo como animal de tração da carroça é uma escolha técnica da adaptação Minecraft. Os livros mencionam animais de carga, mas não estabelecem que todo tipo de carroça use exclusivamente cavalos.

## Ainda pendente

- Carruagens de passageiros com assentos e condutor.
- Pequenos barcos e navios com tripulação, carga e rotas marítimas funcionais.
- Integração das viagens com estoque regional, notícias, pedidos, portos e eventos.
- Modelos e animações próprios para animais de tração, arreios, carroças e embarcações; o modelo atual da carroça é uma primeira versão feita com blocos vanilla.
- Teste visual e funcional dentro do cliente Minecraft.

## Princípio de fidelidade

Conteúdo confirmado nos livros é identificado como cânone. Geometria, rotas, frequências, capacidade, preços, comportamento autônomo e detalhes que os livros não especificam permanecem adaptações de gameplay, sem serem apresentados como fatos literários.
