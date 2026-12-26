package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Entra pela porta de cada tipo de prédio e exige que camas e baús sejam alcançáveis a pé. */
public final class HouseChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        var at = t.byId.get("flerin");
        StringBuilder failures = new StringBuilder();
        int built = 0;
        for (CityStructures.Theme theme : CityStructures.Theme.values())
            for (CityStructures.Use use : CityStructures.Use.values())
                for (int width = 7; width <= 13; width++)
                    for (int depth = 7; depth <= 13; depth++)
                        for (int floors = 1; floors <= 3; floors++) {
                            var spec = new CityStructures.Spec("flerin", theme, 500, 100);
                            Map<String, String> blocks = new HashMap<>();
                            var paint = new CityStructures.Painter(t, spec, at, null, at.x - 64, at.z - 64,
                                    at.x + 64, at.z + 64, (x, y, z, id) -> blocks.put((x - at.x) + "," + y + "," + (z - at.z), id));
                            int base = paint.ground(0, 0) + 1;
                            int seed = width * 31 + depth * 7 + floors + use.ordinal();
                            new House(paint, new CityStructures.Building(0, 0, width - 1, depth - 1, base, floors,
                                    CityStructures.Face.NORTH, use, seed, null)).build();
                            built++;
                            String problem = walk(blocks, width, depth, base);
                            if (problem != null && failures.length() < 1500)
                                failures.append('\n').append(theme).append(' ').append(use).append(' ')
                                        .append(width).append('x').append(depth).append('x').append(floors).append(": ").append(problem);
                        }
        if (!failures.isEmpty()) throw new AssertionError("interiores com defeito:" + failures);
        System.out.println("HouseChecks: ok (" + built + " prédios)");
    }

    private static boolean open(String id) {
        return id == null || id.equals("minecraft:air") || id.contains("_door[") || id.contains("carpet")
                || id.contains("ladder") || id.contains("lantern") || id.contains("candle");
    }

    private static String walk(Map<String, String> blocks, int width, int depth, int base) {
        Set<String> seen = new HashSet<>();
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{width / 2, base, 0});
        while (!queue.isEmpty()) {
            int[] c = queue.poll();
            if (c[0] < 0 || c[0] >= width || c[2] < 0 || c[2] >= depth || !seen.add(c[0] + "," + c[1] + "," + c[2])) continue;
            boolean onLadder = String.valueOf(blocks.get(c[0] + "," + c[1] + "," + c[2])).contains("ladder");
            for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}}) {
                if (d[1] != 0 && !onLadder) continue;
                int x = c[0] + d[0], y = c[1] + d[1], z = c[2] + d[2];
                String here = blocks.get(x + "," + y + "," + z), head = blocks.get(x + "," + (y + 1) + "," + z);
                if (!open(here) || !(open(head))) continue;
                String below = blocks.get(x + "," + (y - 1) + "," + z);
                boolean ladder = String.valueOf(here).contains("ladder") || String.valueOf(below).contains("ladder");
                if (!ladder && (below == null || below.equals("minecraft:air"))) continue;
                queue.add(new int[]{x, y, z});
            }
        }
        for (var e : blocks.entrySet()) {
            if (!e.getValue().contains("chest") && !e.getValue().contains("part=foot")) continue;
            String[] p = e.getKey().split(",");
            int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]);
            boolean reached = false;
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
                if (Math.abs(dx) + Math.abs(dz) <= 2 && seen.contains((x + dx) + "," + y + "," + (z + dz))) reached = true;
            if (!reached) return (e.getValue().contains("chest") ? "baú" : "cama") + " sem acesso em " + e.getKey();
        }
        return null;
    }
}
