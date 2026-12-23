package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Testa volume, variedade e estabilidade das novas decorações de assentamentos. */
public final class SettlementDressingChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        Map<String, String> whole = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> whole.put(x + "," + y + "," + z, id));
        long plants = whole.values().stream().filter(v -> v.endsWith("_flower")
                || v.endsWith("_tulip") || v.equals("minecraft:short_grass")
                || v.equals("minecraft:tall_grass") || v.equals("minecraft:fern")
                || v.equals("minecraft:large_fern") || v.equals("minecraft:dead_bush")
                || v.equals("minecraft:pink_petals") || v.equals("minecraft:leaf_litter")
                || v.equals("minecraft:moss_carpet")).count();
        if (whole.size() < 500) throw new AssertionError("menos de 500 detalhes de assentamento: " + whole.size());
        if (plants < 300) throw new AssertionError("variedade vegetal insuficiente: " + plants);
        Map<String, String> repeat = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> repeat.put(x + "," + y + "," + z, id));
        if (!whole.equals(repeat)) throw new AssertionError("decoração não determinística");
        Map<String, String> split = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, -1, 120_000,
                (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
        SettlementDressing.render(terrain, 0, -120_000, 120_000, 120_000,
                (x, y, z, id) -> split.put(x + "," + y + "," + z, id));
        if (!whole.equals(split)) throw new AssertionError("decoração muda entre chunks/janelas");
        System.out.println("SettlementDressingChecks: " + whole.size()
                + " detalhes únicos, " + plants + " elementos vegetais; determinismo e bordas OK.");
    }
}
