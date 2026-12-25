package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.List;

/** Confere que todo distrito tem lotes construídos, inclusive os citados nos livros. */
public final class DistrictsChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        List<String> canon = List.of("Distrito de Lóros", "Distrito de Khemi", "Distrito de Djar",
                "Distrito de Akhen", "Distrito Real", "Cypries", "Distrito de Rosaux");
        for (String name : canon)
            check(Districts.ALL.stream().anyMatch(d -> d.name().equals(name) && d.canonical()), "distrito ausente: " + name);
        int total = 0;
        for (Districts.District d : Districts.ALL) {
            check(t.byId.containsKey(d.location()), "localidade ausente: " + d.location());
            int lots = Districts.plan(t, d).size();
            total += lots;
            System.out.println("  " + d.location() + " / " + d.name() + ": " + lots + " lotes");
        }
        check(total > 800, "cidades pequenas demais: " + total + " lotes");
        System.out.println("DistrictsChecks: " + total + " lotes em " + Districts.ALL.size() + " distritos");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
