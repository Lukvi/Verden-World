package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Quebra de linhas estável para legendas reveladas letra a letra. */
public final class DialogueTextPolicy {
    private DialogueTextPolicy() { }

    /** Quebra o texto completo antes da revelação, para nenhuma palavra saltar de linha. */
    public static List<String> wrap(String text, int maxWidth, ToIntFunction<String> width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.trim().split("\\s+")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (line.isEmpty() || width.applyAsInt(candidate) <= maxWidth) {
                line = candidate;
            } else {
                lines.add(line);
                line = word;
            }
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }

    /** Total de caracteres das linhas que cabem na tela. */
    public static int length(List<String> lines, int maxLines) {
        int total = 0;
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) total += lines.get(i).length();
        return total;
    }

    /** Recorta as linhas já quebradas até o número de caracteres revelados. */
    public static List<String> reveal(List<String> lines, int maxLines, int characters) {
        List<String> shown = new ArrayList<>();
        int left = Math.max(0, characters);
        for (int i = 0; i < Math.min(maxLines, lines.size()) && left > 0; i++) {
            String line = lines.get(i);
            shown.add(line.substring(0, Math.min(left, line.length())));
            left -= line.length();
        }
        return shown;
    }
}
