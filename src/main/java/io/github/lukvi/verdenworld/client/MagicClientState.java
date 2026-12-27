package io.github.lukvi.verdenworld.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/** Cópia local do caminho, das magias compradas e dos espaços; o servidor é quem manda. */
final class MagicClientState {
    static String characterClass = "";
    static String subclass = "";
    static List<String> learned = List.of();
    static List<String> slots = List.of();
    static Map<String, Integer> uses = Map.of();

    private MagicClientState() { }

    static void update(String data) {
        String[] lines = data.split("\n", -1);
        characterClass = lines.length > 0 ? lines[0] : "";
        subclass = lines.length > 1 ? lines[1] : "";
        learned = lines.length > 2 ? list(lines[2]) : List.of();
        slots = lines.length > 3 ? list(lines[3]) : List.of();
        Map<String, Integer> counted = new HashMap<>();
        for (String pair : lines.length > 4 ? list(lines[4]) : List.<String>of()) {
            int equals = pair.indexOf('=');
            if (equals > 0) counted.put(pair.substring(0, equals), Integer.parseInt(pair.substring(equals + 1)));
        }
        uses = counted;
    }

    private static List<String> list(String line) {
        return line.isEmpty() ? List.of() : new ArrayList<>(List.of(line.split(",", -1)));
    }
}
