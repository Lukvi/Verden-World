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
        System.out.println("TerrainDiagnosticsChecks: relatório, CSV e mapa regional gerados.");
    }
}
