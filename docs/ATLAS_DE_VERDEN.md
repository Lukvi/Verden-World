# Atlas de Verden

O item **Atlas de Verden** (`verden_world:world_map`) abre uma tela de visão geral do continente.

## Fonte dos dados

- O desenho-base é amostrado diretamente de `VerdenTerrain`, a mesma classe usada pelo gerador de chunks.
- A escala, a origem e a extensão vêm de `VerdenTerrain.width/height`, `ox/oy` e `bpp`.
- Os marcadores usam as coordenadas de `Location`; não existe uma segunda lista manual de posições.
- As cores distinguem oceano, água interior, planícies, campos, florestas, pântanos, deserto, badlands, neve, montanhas, taiga e gelo.

## Uso

1. Abra o Criativo e selecione a aba **Verden**.
2. Pegue o **Atlas de Verden** e use-o.
3. Clique em um marcador ou no nome de uma localidade para ver região, coordenadas X/Z e status cartográfico.
4. Role a lista lateral para consultar todas as localidades.

Capitais recebem marcadores maiores/dourados. A lista prioriza as capitais e depois organiza as demais localidades por nome. O atlas é uma visualização de acompanhamento; ele não altera a geração do mundo nem revela estruturas que ainda não foram implementadas.

## Limites desta primeira versão

- O mapa é uma prévia rasterizada em resolução reduzida para manter a interface leve.
- O atlas mostra a geografia-base e os pontos catalogados, não a geometria detalhada de cada construção.
- Próximas etapas podem adicionar zoom por região, camadas de rios/estradas, filtros por tipo de localidade e indicadores de conteúdo implementado.
