# Transportes de Verden — referências e implementação

## Referências nos livros

A implementação foi conferida em `verden.txt` e `Prelúdio e Agouro.txt`:

- **Cavalos e carroças:** `verden.txt` descreve carruagens e carroças em estradas, portões e ruas; há comboios de suprimentos e veículos puxados por animais.
- **Carruagem de passageiros:** `verden.txt`, no trajeto anunciado até Koold passando por Veroogh (linhas 1558–1560), confirma o uso entre localidades. A carruagem vista por Milly (linhas 1635–1639) é escura, tem detalhes dourados e é puxada por dois cavalos brancos. O desenho do mod usa esses elementos como referência visual, sem afirmar que toda carruagem de Verden seja igual.
- **Pequeno barco à vela:** `Prelúdio e Agouro.txt` (linhas 1500–1516) descreve a embarcação de Lysander como pequena, robusta e bem conservada; ele ajusta as velas, usa o leme e consulta um mapa para planejar a rota. A viagem prevê parada numa ilha para reabastecimento e revisão do caminho. As linhas 1528–1530 também mostram a tripulação reagindo à mudança do tempo.
- **Navios mercantes:** `verden.txt` (linhas 736–757) descreve o porto de Flerin, navios atracados, marinheiros, convés, caixas, barris, redes e suprimentos sujeitos a inspeção e tributo. A classificação como navio mercante é uma adaptação de gameplay para representar esse tráfego comercial.

## Implementado nesta etapa

- **Carruagem de passageiros:** entidade própria, inventário interno, modelo visual inicial, condutor NPC da ocupação Cocheiro, parelha de cavalos e um passageiro NPC adicional quando há outro morador próximo.
- **Pequeno barco à vela:** entidade navegável baseada na física de barco do Minecraft, modelo com casco, mastro, vela e leme; marinheiros/barqueiros podem aparecer como capitães com um tripulante quando disponível.
- **Navio mercante:** entidade de embarcação com porão/inventário persistente, modelo maior com convés, dois mastros e velas; capitães mercantes aparecem com um tripulante.
- **Carroça de carga e cavalos:** continuam integrados às rotinas anteriores.
- **Manifestos físicos:** carroças, carruagens, pequenos veleiros e navios mercantes recebem itens reais nos slots de inventário do veículo quando aparecem. A carga é selecionada pelo tipo de transporte, retirada do estoque persistente da localidade de origem e pode ser aberta, reorganizada e descarregada pelo jogador. O pequeno veleiro também possui porão acessível.
- Veículos são ativados perto dos jogadores, limitados por área e não forçam carregamento de chunks. Barcos só surgem em água já carregada.
- A economia também possui remessas simuladas por dia: excedentes seguem por ligações terrestres, fluviais e marítimas entre os estoques persistentes dos assentamentos. Essas ligações representam a rede de carroças, pequenos veleiros e navios mercantes em escala regional.

## Expansão de 100 novidades

O catálogo `100_NOVIDADES_TRANSPORTE_COMERCIO_VIAGEM.md` adiciona dez grupos: cargas, estações rodoviárias, instalações portuárias, melhorias navais, melhorias de carruagem, contratos comerciais, acontecimentos de rota, bancas de mercado, funções de tripulação e serviços de passageiros. Os pesos, limites de remessa, assentos e procura de mercado já influenciam a simulação.

## Limites e fidelidade

Os livros confirmam os tipos de transporte e alguns detalhes específicos descritos acima. Capacidades numéricas, inventários, frequência de aparecimento, comportamento autônomo, geometria exata, cores de todas as embarcações e rotas automáticas são decisões de gameplay, não fatos canônicos.

As remessas regionais continuam simuladas por localidade; além delas, os veículos materializados recebem manifestos físicos retirados do estoque local. A entrega automática do manifesto a outra localidade ainda não está ligada a uma rota física de longa distância. Os modelos atuais são montados com blocos vanilla como primeira versão. Ainda precisam de teste visual/funcional dentro do cliente Minecraft e, posteriormente, modelos, animações, sons e interação de embarque/desembarque mais refinados.


## Segurança do manifesto físico

O carregamento agora planeja os espaços livres antes de inserir mercadorias. Slots já ocupados pelo jogador nunca são sobrescritos; itens sem estoque, IDs inválidos e entradas repetidas são ignorados. A carruagem também recebe a identificação de sua localidade de origem, permitindo que a rotina de tentativa posterior encontre o estoque correto quando o veículo nasce antes de haver mercadorias disponíveis. Essas regras têm verificações automatizadas em `CargoSlotPlannerChecks`.
