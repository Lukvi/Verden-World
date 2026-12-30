package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.ExploredMap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ExploredMapChecks {
    public static void main(String[] args) throws IOException {
        Path folder = Files.createTempDirectory("verden-mapa");
        ExploredMap map = new ExploredMap(folder);
        check(map.region(0, 0, false) == null && map.peek(5, 5) == 0, "mapa novo não tem nada");
        map.set(5, 5, 0xFF112233);
        map.set(-1, -257, 0xFF445566);
        map.close();

        ExploredMap again = new ExploredMap(folder);
        check(again.has(0, 0) && again.has(-1, -2), "regiões gravadas são reconhecidas");
        check(again.region(0, 0, false).colors[5 + 5 * ExploredMap.SIDE] == 0xFF112233, "cor lida de volta");
        check(again.region(-1, -2, false) != null && again.peek(-1, -257) == 0xFF445566, "coordenadas negativas");
        // Muitas regiões: as antigas saem da memória e voltam do disco.
        for (int i = 1; i <= 260; i++) again.set(i * ExploredMap.SIDE, 0, 0xFF000000 | i);
        check(!again.isLoaded(1, 0), "a mais antiga saiu da memória");
        check(again.region(1, 0, false).colors[0] == (0xFF000000 | 1), "e volta inteira");
        again.close();

        try (var files = Files.walk(folder)) {
            files.sorted(java.util.Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
        }
        System.out.println("Mapa explorado: gravação e leitura verificadas.");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
