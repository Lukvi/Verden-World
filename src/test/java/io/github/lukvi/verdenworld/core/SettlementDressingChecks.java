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
        Location villaes = terrain.byId.get("villaes");
        if (villaes == null) throw new AssertionError("Villaes precisa existir no atlas");
        Map<String, String> compactVillage = new HashMap<>();
        SettlementDressing.render(terrain, villaes.x - 130, villaes.z - 130,
                villaes.x + 130, villaes.z + 130,
                (x, y, z, id) -> compactVillage.put(x + "," + y + "," + z, id));
        for (String key : compactVillage.keySet()) {
            String[] coords = key.split(",");
            int x = Integer.parseInt(coords[0]), z = Integer.parseInt(coords[2]);
            if (Math.abs(x - villaes.x) > 68 || Math.abs(z - villaes.z) > 68)
                throw new AssertionError("a decoração de uma vila pequena ultrapassou o núcleo compacto: " + key);
        }
        Map<String, String> repeat = new HashMap<>();
        SettlementDressing.render(terrain, -120_000, -120_000, 120_000, 120_000,
                (x, y, z, id) -> repeat.put(x + "," + y + "," + z, id));
        if (!whole.equals(repeat)) throw new AssertionError("decoração não determinística");
        // Cada janela representa o território que o chunk atual pode escrever.
        // Nenhum detalhe secundário pode vazar para o chunk vizinho.
        Map<String, String> leftChunk = new HashMap<>();
        SettlementDressing.render(terrain, -256, -256, -1, 255,
                (x, y, z, id) -> {
                    if (x < -256 || x > -1 || z < -256 || z > 255)
                        throw new AssertionError("detalhe vegetal vazou do chunk à esquerda: " + x + "," + z);
                    leftChunk.put(x + "," + y + "," + z, id);
                });
        Map<String, String> rightChunk = new HashMap<>();
        SettlementDressing.render(terrain, 0, -256, 255, 255,
                (x, y, z, id) -> {
                    if (x < 0 || x > 255 || z < -256 || z > 255)
                        throw new AssertionError("detalhe vegetal vazou do chunk à direita: " + x + "," + z);
                    rightChunk.put(x + "," + y + "," + z, id);
                });
        Map<String, String> leftRepeat = new HashMap<>();
        SettlementDressing.render(terrain, -256, -256, -1, 255,
                (x, y, z, id) -> leftRepeat.put(x + "," + y + "," + z, id));
        if (!leftChunk.equals(leftRepeat))
            throw new AssertionError("decoração de chunk não é determinística");
        Map<String, String> rightRepeat = new HashMap<>();
        SettlementDressing.render(terrain, 0, -256, 255, 255,
                (x, y, z, id) -> rightRepeat.put(x + "," + y + "," + z, id));
        if (!rightChunk.equals(rightRepeat))
            throw new AssertionError("decoração de chunk não é determinística");
        System.out.println("SettlementDressingChecks: " + whole.size()
                + " detalhes únicos, " + plants + " elementos vegetais; determinismo e bordas OK.");
    }
}
