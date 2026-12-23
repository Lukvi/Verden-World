package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class StructurePreviewDiagnosticsChecks {
    public static void main(String[] args) throws Exception {
        Path output = Path.of("build/verden-diagnostics-test");
        StructurePreviewDiagnostics.main(new String[]{args[0], output.toString()});
        for (String id : new String[]{"flerin", "veroogh", "jord", "nagdaar", "montainezz", "geerd", "hyjnottir", "hejury", "okse", "verfaeg", "rodi", "hjam", "porto_jord", "villaes"}) {
            Path image = output.resolve("cidade-" + id + ".svg");
            if (!Files.isRegularFile(image) || Files.size(image) < 2_000)
                throw new AssertionError("planta ausente ou pequena demais: " + id);
            String svg = Files.readString(image);
            if (!svg.startsWith("<svg") || !svg.contains("viewBox"))
                throw new AssertionError("SVG inválido: " + id);
        }
        String index = Files.readString(output.resolve("plantas-cidades.md"));
        if (!index.contains("Flerin") || !index.contains("Veroogh") || !index.contains("Jord") || !index.contains("Villaes"))
            throw new AssertionError("índice das plantas incompleto");
        System.out.println("StructurePreviewDiagnosticsChecks: quatorze plantas urbanas geradas.");
    }
}
