package io.github.lukvi.verdenworld.client;

import java.util.ArrayList;
import java.util.List;

/** Cópia local do caminho, das magias compradas e dos espaços; o servidor é quem manda. */
final class MagicClientState {
    static String characterClass = "";
    static String subclass = "";
    static List<String> learned = List.of();
    static List<String> slots = List.of();

    private MagicClientState() { }

    static void update(String data) {
        String[] lines = data.split("\n", -1);
        characterClass = lines.length > 0 ? lines[0] : "";
        subclass = lines.length > 1 ? lines[1] : "";
        learned = lines.length > 2 ? list(lines[2]) : List.of();
        slots = lines.length > 3 ? list(lines[3]) : List.of();
    }

    private static List<String> list(String line) {
        return line.isEmpty() ? List.of() : new ArrayList<>(List.of(line.split(",", -1)));
    }
}
