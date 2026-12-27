package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

/** Confere se a inspeção offline produz relatórios estáveis e legíveis. */
public final class TerrainDiagnosticsChecks {
    public static void main(String[] args) throws Exception {
        Path output = Path.of("build/verden-diagnostics-test");
        TerrainDiagnostics.main(new String[]{args[0], output.toString()});
        Path report = output.resolve("relatorio.md");
        Path csv = output.resolve("assentamentos.csv");
        Path map = output.resolve("mapa-geral.svg");
        if (!Files.isRegularFile(report) || Files.size(report) < 500)
            throw new AssertionError("relatório ausente ou incompleto");
        if (!Files.isRegularFile(csv) || Files.readAllLines(csv).size() < 5)
            throw new AssertionError("CSV sem assentamentos");
        String svg = Files.readString(map);
        if (!svg.startsWith("<svg") || !svg.contains("VERDEN") || !svg.contains("Jord"))
            throw new AssertionError("mapa SVG incompleto");
        String text = Files.readString(report);
        if (!text.contains("Declividade") || !text.toLowerCase(java.util.Locale.ROOT).contains("platô") || !text.contains("Veroogh"))
            throw new AssertionError("relatório não contém métricas essenciais");
        if (!text.contains("## Acessibilidade por localidade\n\n| Localidade | Ligações no grafo |\n|---|---:|\n") || text.contains("\\n## Acessibilidade"))
            throw new AssertionError("tabela de acessibilidade não foi formatada como Markdown");
        if (!text.contains("Inclinação média") || !text.contains("Pico local") || !text.contains("Trechos íngremes"))
            throw new AssertionError("relatório de rotas não contém métricas de inclinação");
        if (!text.contains("Rotas principais definidas: 15") || !text.contains("Ligações regionais adicionais previstas:") || !text.contains("Total de traçados planejados:") || !text.contains("Rotas principais que cruzam mar:") || !text.contains("Rotas principais que cruzam lagos:") || !text.contains("Rotas principais que cruzam rios:") || !text.contains("Amostras sobre água nos traçados principais:") || !text.contains("Maior sequência contínua de amostras aquáticas:") || !text.contains("Travessias por rota principal") || !text.contains("Veroogh–Interseção") || !text.contains("não garantia de continuidade navegável"))
            throw new AssertionError("relatório não distingue rotas planejadas de conectividade real");

        // Montainezz é uma cidade de montanha, mas seus quarteirões precisam de
        // uma plataforma habitável; a encosta deve ficar fora do núcleo construído.
        boolean foundMontainezz = false;
        for (String line : Files.readAllLines(csv)) {
            if (!line.startsWith("\"montainezz\",")) continue;
            String[] fields = line.split(",", -1);
            double meanSlope = Double.parseDouble(fields[10]);
            int altitudeRange = Integer.parseInt(fields[9]) - Integer.parseInt(fields[8]);
            if (meanSlope > 0.12 || altitudeRange > 30)
                throw new AssertionError("núcleo de Montainezz ainda está íngreme demais: slope=" + meanSlope
                        + ", amplitude=" + altitudeRange + " blocos");
            foundMontainezz = true;
        }
        if (!foundMontainezz) throw new AssertionError("Montainezz ausente do CSV de diagnóstico");
        System.out.println("TerrainDiagnosticsChecks: relatório, CSV, mapa regional e núcleo habitável de Montainezz OK.");
    }
}
