# Diagnóstico automático do mapa

O núcleo do projeto inclui uma ferramenta offline que analisa o terreno gerado e produz três arquivos:

- `relatorio.md`: resumo por assentamento, alertas heurísticos de terreno, distância até o assentamento vizinho mais próximo e presença do platô.
- `assentamentos.csv`: métricas numéricas para filtrar e comparar localidades em uma planilha.
- `mapa-geral.svg`: mapa regional amostrado por biomas e água, com as posições dos assentamentos coloridas pelo nível de revisão.

## Executar

A ferramenta usa Java puro e os mesmos rasters do gerador. A forma mais simples é executar primeiro as verificações do núcleo:

```bash
bash tools/run_checks.sh
```

Isso também executa `TerrainDiagnosticsChecks` e grava os arquivos em `build/verden-diagnostics-test/`.

Para gerar um relatório normal, com saída em uma pasta própria:

```bash
java -cp build/classes io.github.lukvi.verdenworld.core.TerrainDiagnostics src/main/resources/verden_world/maps build/verden-diagnostics
```

## Limites conhecidos

O diagnóstico mede dados reais do terreno e do atlas, mas não enxerga fachadas, interiores, móveis, colisões, decoração ou aparência 3D das construções. A grade regional do SVG é uma amostragem cartográfica, não uma captura de chunks. Os alertas são heurísticas para apontar onde vale investigar, não reprovações automáticas de cânone ou qualidade artística.

A próxima etapa de inspeção deve analisar footprints de edifícios e a malha de ruas por assentamento, e depois conectar o relatório a uma execução visual do cliente Minecraft para salvar imagens de referência.
