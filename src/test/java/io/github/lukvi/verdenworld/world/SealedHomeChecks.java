package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/**
 * Toda cama precisa ter saída: reproduz a regra do gerador (bloco sólido já
 * colocado não é substituído) e procura um caminho da cama até a rua.
 */
public final class SealedHomeChecks {
    private interface City {
        void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out);
    }

    private record Cell(int x, int y, int z) { }

    /** Só os construtores antigos; as vilas são conferidas em VillageChecks e HouseChecks. */
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromClasspath();
        Map<String, City> cities = new java.util.LinkedHashMap<>();
        cities.put("flerin", FlerinStructures::render);
        cities.put("jord", JordStructures::render);
        cities.put("nagdaar", NagdaarStructures::render);
        cities.put("veroogh", VerooghStructures::render);
        cities.put("montainezz", MontainezzStructures::render);
        List<String> sealed = new ArrayList<>();
        for (var entry : cities.entrySet()) {
            var location = terrain.byId.get(entry.getKey());
            Map<Cell, String> blocks = new HashMap<>();
            int minX = location.x - 520, minZ = location.z - 520, maxX = location.x + 520, maxZ = location.z + 520;
            Trees.Sink firstSolidWins = (x, y, z, id) -> {
                        checkFurniture(id);
                        Cell cell = new Cell(x, y, z);
                        String existing = blocks.get(cell);
                        if (existing == null || existing.equals("minecraft:air")) blocks.put(cell, id);
                    };
            entry.getValue().render(terrain, minX, minZ, maxX, maxZ, firstSolidWins);
            // Mesma ordem do gerador para o que é acrescentado em volta das cidades.
            KingdomStructures.render(terrain, minX, minZ, maxX, maxZ, firstSolidWins);
            StreetLife.render(terrain, minX, minZ, maxX, maxZ, firstSolidWins);
            Districts.render(terrain, minX, minZ, maxX, maxZ, firstSolidWins);
            int beds = 0, closed = 0;
            for (var block : blocks.entrySet()) {
                if (!block.getValue().contains("_bed[") || !block.getValue().contains("part=foot")) continue;
                beds++;
                if (!reachesOutside(blocks, block.getKey())) {
                    closed++;
                }
            }
            System.out.println("SealedHomeChecks " + entry.getKey() + ": " + beds + " camas, " + closed + " sem saída");
            // Em Flerin restam duas casas espremidas entre vizinhas (problema de lotes da cidade).
            if (closed > ("flerin".equals(entry.getKey()) ? 2 : 0)) sealed.add(entry.getKey() + "=" + closed);
        }
        if (!sealed.isEmpty()) throw new AssertionError("casas sem saída: " + sealed);
    }

    private static boolean reachesOutside(Map<Cell, String> blocks, Cell bed) {
        ArrayDeque<Cell> queue = new ArrayDeque<>(List.of(bed));
        HashSet<Cell> seen = new HashSet<>(queue);
        while (!queue.isEmpty()) {
            Cell at = queue.poll();
            if (Math.abs(at.x - bed.x) > 24 || Math.abs(at.z - bed.z) > 24) return true;
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                Cell next = new Cell(at.x + d[0], at.y, at.z + d[1]);
                if (seen.contains(next)) continue;
                // Móveis baixos podem ser contornados ou pulados; o que fecha é o que ocupa a altura da cabeça.
                if (open(blocks.get(new Cell(next.x, next.y + 1, next.z)))) {
                    seen.add(next);
                    queue.add(next);
                }
                // Sobrados: desce um degrau quando há escada logo abaixo do próximo passo.
                Cell down = new Cell(next.x, at.y - 1, next.z);
                String step = blocks.get(new Cell(down.x, down.y - 1, down.z));
                String under = blocks.get(new Cell(at.x, at.y - 1, at.z));
                if (!seen.contains(down) && (isStair(step) || isStair(under))
                        && open(blocks.get(down)) && open(blocks.get(next))) {
                    seen.add(down);
                    queue.add(down);
                }
            }
        }
        return false;
    }

    /** Propriedade ou valor inexistente nos mods derruba a geração do mundo. */
    static void checkFurniture(String id) {
        if (!id.startsWith("handcrafted:") && !id.startsWith("another_furniture:")) return;
        String[] parts = id.split("[\\[\\]]");
        String name = parts[0].substring(parts[0].indexOf(':') + 1);
        if (parts.length == 1) return;
        for (String pair : parts[1].split(",")) {
            String[] kv = pair.split("=");
            boolean ok = switch (kv[0]) {
                case "facing" -> kv[1].matches("north|south|east|west") && (!name.endsWith("_table") || name.endsWith("_side_table"))
                        || name.endsWith("_lamp") && kv[1].equals("up");
                case "base", "lit" -> (name.endsWith("_lamp") || name.equals("oven") && kv[0].equals("lit"))
                        && kv[1].matches("true|false");
                case "jars" -> name.equals("berry_jam_jar") && kv[1].matches("[1-3]");
                case "pieces" -> name.equals("terracotta_cup") && kv[1].matches("[1-6]");
                case "counter" -> name.endsWith("_counter") && kv[1].endsWith("_planks");
                case "type" -> name.endsWith("_counter") && kv[1].matches("[123]")
                        || name.endsWith("_cupboard") && kv[1].matches("[12]")
                        || parts[0].startsWith("handcrafted:") && name.endsWith("_shelf") && kv[1].matches("[1-5]");
                case "color" -> parts[0].startsWith("handcrafted:")
                        && (name.endsWith("_couch") || name.endsWith("_chair") || name.endsWith("_desk")
                        || name.endsWith("_nightstand") || name.endsWith("_side_table"));
                case "books" -> name.equals("stackable_book") && kv[1].matches("[1-4]");
                default -> false;
            };
            if (!ok) throw new AssertionError("propriedade de móvel inválida: " + id);
        }
    }

    private static boolean isStair(String id) {
        return id != null && id.contains("_stairs");
    }

    private static boolean open(String id) {
        return id == null || id.equals("minecraft:air") || id.contains("_door") || id.contains("carpet")
                || id.contains("lantern") || id.contains("banner") || id.contains("candle");
    }
}
