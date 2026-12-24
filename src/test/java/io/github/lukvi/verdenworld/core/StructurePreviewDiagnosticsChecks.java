package io.github.lukvi.verdenworld.core;

import java.nio.file.Files;
import java.nio.file.Path;

public final class StructurePreviewDiagnosticsChecks {
    public static void main(String[] args) throws Exception {
        Path output = Path.of("build/verden-diagnostics-test");
        StructurePreviewDiagnostics.main(new String[]{args[0], output.toString()});
        for (String id : new String[]{"flerin", "veroogh", "jord", "nagdaar", "montainezz", "geerd", "hyjnottir", "hejury", "okse", "verfaeg", "rodi", "hjam", "porto_jord", "villaes"}) {
            Path image = output.resolve("cidade-" + id + ".png");
            if (!Files.isRegularFile(image) || Files.size(image) < 2_000)
                throw new AssertionError("planta ausente ou pequena demais: " + id);
            byte[] header = Files.readAllBytes(image);
            if (header.length < 24 || header[0] != (byte) 137 || header[1] != 80
                    || header[2] != 78 || header[3] != 71)
                throw new AssertionError("PNG inválido: " + id);
        }
        String index = Files.readString(output.resolve("plantas-cidades.md"));
        if (!index.contains("Flerin") || !index.contains("Veroogh") || !index.contains("Jord") || !index.contains("Villaes"))
            throw new AssertionError("índice das plantas incompleto");
        if (!index.contains("Possíveis sobreposições entre piso de edifício e via"))
            throw new AssertionError("diagnóstico de colisão entre ruas e edifícios ausente");
        for (String id : new String[]{"flerin", "veroogh", "jord", "nagdaar", "montainezz", "geerd", "hyjnottir", "hejury", "okse", "verfaeg", "rodi", "hjam", "porto_jord", "villaes"}) {
            int start = index.indexOf("## " + switch (id) {
                case "porto_jord" -> "Porto de Jord";
                default -> Character.toUpperCase(id.charAt(0)) + id.substring(1);
            });
            if (start < 0 || index.indexOf("Possíveis sobreposições entre piso de edifício e via:", start) < 0)
                throw new AssertionError("métrica de conflito ausente para " + id);
        }
        System.out.println("StructurePreviewDiagnosticsChecks: quatorze plantas urbanas geradas.");
    }
}
