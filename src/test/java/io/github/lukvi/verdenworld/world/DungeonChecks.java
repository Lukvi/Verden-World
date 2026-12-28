package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/** Ruína do Selo: a escada chega aos selos, a porta fecha o salão e o terreno em volta é seco e plano. */
public final class DungeonChecks {
    private record Cell(int x, int y, int z) { }

    public static void main(String[] args) throws Exception {
        VerdenTerrain t = VerdenTerrain.loadFromDir(Path.of(args[0]));
        for (var site : DungeonStructures.Site.values()) check(t, site);
        System.out.println("DungeonChecks ok");
    }

    private static void check(VerdenTerrain t, DungeonStructures.Site site) {
        int x0 = site.x, z0 = site.z;
        for (int dx = -13; dx <= 13; dx += 2) for (int dz = -35; dz <= 27; dz += 2) {
            var c = t.sample(x0 + dx, z0 + dz);
            if (c.sea || c.hasWater() || Math.abs(c.surface + 1 - site.ground) > 8 || c.surface < site.floor() + 9)
                throw new AssertionError(site.id + ": terreno ruim em " + dx + "," + dz + " y=" + c.surface);
        }
        Map<Cell, String> blocks = new HashMap<>();
        DungeonStructures.render(t, x0 - 64, z0 - 64, x0 + 64, z0 + 64,
                (x, y, z, id) -> blocks.put(new Cell(x - x0, y, z - z0), id));
        int f = site.floor();
        Cell altar = new Cell(0, f + 1, DungeonStructures.ALTAR_Z);
        var closed = flood(blocks, site);
        for (var seal : site.seals)
            require(closed.contains(new Cell(seal.dx() + 1, f + 1, seal.dz())), site.id + " selo " + seal.element());
        require(closed.contains(new Cell(5, f, 7)), site.id + " baú de oferendas");
        require(!closed.contains(altar), site.id + " salão aberto com a porta fechada");
        blocks.replaceAll((cell, id) -> id.equals(DungeonStructures.DOOR) ? "minecraft:air" : id);
        require(flood(blocks, site).contains(altar), site.id + " salão inacessível com a porta aberta");
    }

    private static HashSet<Cell> flood(Map<Cell, String> blocks, DungeonStructures.Site site) {
        HashSet<Cell> seen = new HashSet<>();
        ArrayDeque<Cell> queue = new ArrayDeque<>();
        Cell start = new Cell(0, site.ground, DungeonStructures.STAIR_TOP_Z);
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Cell c = queue.poll();
            for (int[] d : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                Cell n = new Cell(c.x + d[0], c.y + d[1], c.z + d[2]);
                if ("minecraft:air".equals(blocks.get(n)) && seen.add(n)) queue.add(n);
            }
        }
        return seen;
    }

    private static void require(boolean ok, String what) {
        if (!ok) throw new AssertionError("Ruína do Selo: " + what);
    }
}
