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

O diagnóstico mede dados reais do terreno, do atlas e das chamadas dos renderizadores, mas não enxerga fachadas em perspectiva, interiores, móveis, colisões ou aparência 3D das construções. A grade regional do SVG é uma amostragem cartográfica, não uma captura de chunks. Os alertas são heurísticas para apontar onde vale investigar, não reprovações automáticas de cânone ou qualidade artística.

As plantas locais já capturam a saída real dos renderizadores de 14 assentamentos com estruturas próprias, sobrepostas à amostragem do terreno. As métricas de conectividade de ruas isolam a malha comum do mod para não confundir pisos de edifícios com vias; pavimentações específicas de cada cidade ainda aparecem como parte da arquitetura na contagem. A análise de fachadas, interiores, colisões e perspectiva 3D ainda depende de conectar uma execução visual do cliente Minecraft para salvar imagens de referência. Localidades sem renderizador arquitetônico próprio ainda não possuem planta individual de estruturas.
