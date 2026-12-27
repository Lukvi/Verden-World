package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/** Muzaloth e Motry: toda cela, cama e baú precisa ligar-se à entrada. */
public final class StrongholdChecks {
    private record Cell(int x, int y, int z) { }

    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        walk(t, "muzaloth", 42);
        walk(t, "motry", 46);
    }

    private static void walk(VerdenTerrain t, String id, int entranceZ) {
        Location at = t.byId.get(id);
        Map<Cell, String> blocks = new HashMap<>();
        // Como no gerador: a última colocação vale.
        StrongholdStructures.render(t, at.x - 64, at.z - 64, at.x + 64, at.z + 64,
                (x, y, z, b) -> blocks.put(new Cell(x - at.x, y, z - at.z), b));
        Cell start = new Cell(0, at.targetY() + 1, entranceZ);
        HashSet<Cell> seen = new HashSet<>();
        ArrayDeque<Cell> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Cell c = queue.poll();
            for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                Cell n = new Cell(c.x + d[0], c.y + d[1], c.z + d[2]);
                // Só atravessa o que a fortaleza escavou: a rocha em volta nunca é colocada como ar.
                if (!open(blocks.get(n)) || !seen.add(n)) continue;
                if (Math.abs(n.x) <= 64 && Math.abs(n.z) <= 64) queue.add(n);
            }
        }
        int targets = 0, closed = 0;
        for (var e : blocks.entrySet()) {
            String b = e.getValue();
            if (!b.startsWith("minecraft:chest") && !b.contains("_bed[") && !b.equals("minecraft:hay_block")) continue;
            targets++;
            Cell above = new Cell(e.getKey().x, e.getKey().y + 1, e.getKey().z);
            if (!seen.contains(above)) closed++;
        }
        if (targets == 0 || closed > 0)
            throw new AssertionError(id + ": " + closed + " de " + targets + " camas, celas ou baús sem acesso");
        System.out.println("StrongholdChecks " + id + ": " + targets + " pontos alcançáveis");
    }

    private static boolean open(String b) {
        return b != null && (b.equals("minecraft:air") || b.contains("_door") || b.contains("ladder")
                || b.contains("torch") || b.contains("lantern") || b.equals("minecraft:chain"));
    }
}
