# Economia regional viva — produção e comércio conectado

## Simulação diária

A economia calcula produção e consumo a partir dos perfis virtuais de moradores. Milhares de habitantes não precisam virar entidades carregadas para que suas localidades continuem funcionando.

- Agricultores: trigo e cenouras.
- Padeiros: pão.
- Carpinteiros: madeira.
- Pescadores: peixe.
- Curtidores: couro.
- Cozinheiros/estalajadeiros e criadores: refeições.
- Comerciantes e viajantes aumentam a procura por provisões.

Os estoques são persistidos por assentamento e mercadoria. O relógio avança uma vez por dia de Verden e impede duplicação após recarregar o mundo.

## Rede de transporte de mercadorias

A economia agora planeja remessas diárias entre assentamentos conectados:

- **Estradas:** ligam centros urbanos, vilas, fortalezas, oficinas e entrepostos; representam o tráfego de carroças e carruagens.
- **Rotas fluviais:** conectam entrepostos ribeirinhos e portos.
- **Rotas marítimas:** ligam Flerin, Okse, Juttok, Oerr, Ost Sirener, Maariz e Porto de Jord; representam pequenos veleiros e navios mercantes.
- Uma localidade exporta somente quando tem excedente acima da reserva mínima; o destino recebe apenas quando seu estoque está baixo.
- O planejamento usa os estoques do início do dia, limita o volume por remessa e impede que uma mercadoria recém-importada atravesse várias regiões no mesmo dia.
- Transferências são contabilizadas de forma conservativa: a quantidade retirada da origem é a mesma adicionada ao destino. Os estoques continuam persistentes e independentes do carregamento de chunks.

A rede inclui todos os assentamentos cadastrados, inclusive Flerin. As conexões e os volumes são **adaptações de gameplay**; não afirmam que os livros estabelecem cada estrada, porto intermediário, calendário de viagem ou quantidade comercial.

## Catálogo de conteúdo

A rede usa o catálogo de 100 novidades de transporte, comércio e viagem em `100_NOVIDADES_TRANSPORTE_COMERCIO_VIAGEM.md`. Pesos de carga, capacidade por modal, serviços de passageiros e procura das bancas são aplicados no cálculo das remessas e do consumo.

## Limites desta etapa

As remessas são uma simulação econômica diária, não ainda uma carga física visível dentro de cada carruagem ou navio. As entidades de transporte continuam tendo modelos e movimento demonstrativo local. O próximo passo é sincronizar manifestos e porões dos veículos com as remessas, criar atracação/partida em portos e expor preços/estoques nos balcões do painel.

As taxas de produção, consumo, reservas, capacidade e volume são adaptações de gameplay, não valores econômicos afirmados pelos livros.
