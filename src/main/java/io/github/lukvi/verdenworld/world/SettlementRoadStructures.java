package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Malha de ruas de gameplay para tornar os assentamentos legíveis e conectados.
 * Não define traçados históricos/canônicos: organiza vias locais em torno dos pontos do atlas.
 */
public final class SettlementRoadStructures {
    private SettlementRoadStructures() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column column = new Column();
        for (Location location : terrain.locations) {
            if (!location.isSettlement() || location.pending) continue;
            int radius = location.isCapital() ? 250
                    : "cidade-montanha".equals(location.kind) ? 190 : 112;
            if (location.x + radius < minX || location.x - radius > maxX
                    || location.z + radius < minZ || location.z - radius > maxZ) continue;
            int spacing = location.isCapital() ? 72 : 48;
            int halfWidth = location.isCapital() ? 3 : 2;
            String road = roadBlock(location);
            int x0 = Math.max(minX, location.x - radius), x1 = Math.min(maxX, location.x + radius);
            int z0 = Math.max(minZ, location.z - radius), z1 = Math.min(maxZ, location.z + radius);
            int sidewalkWidth = location.isCapital() ? 2 : 1;
            String sidewalk = location.isCapital() ? "minecraft:stone_bricks"
                    : "cidade-montanha".equals(location.kind) ? "minecraft:stone"
                    : "minecraft:gravel";
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
                int dx = x - location.x, dz = z - location.z;
                int laneX = laneDistance(dx, spacing), laneZ = laneDistance(dz, spacing);
                boolean avenue = laneX <= halfWidth || laneZ <= halfWidth;
                boolean footpath = (laneX > halfWidth && laneX <= halfWidth + sidewalkWidth && laneZ <= halfWidth)
                        || (laneZ > halfWidth && laneZ <= halfWidth + sidewalkWidth && laneX <= halfWidth);
                if (!avenue && !footpath) continue;
                terrain.sample(x, z, column);
                if (column.sea || column.hasWater() || column.river || column.lake || column.beach) continue;
                out.set(x, column.surface + 1, z, avenue ? road : sidewalk);
            }
        }
    }

    private static int laneDistance(int offset, int spacing) {
        int distance = Math.floorMod(offset + spacing / 2, spacing) - spacing / 2;
        return Math.abs(distance);
    }

    private static String roadBlock(Location location) {
        if (location.isCapital()) return "minecraft:cobblestone";
        if ("cidade-montanha".equals(location.kind)) return "minecraft:stone_bricks";
        if ("vila-porto".equals(location.kind) || "ilha-vila".equals(location.kind))
            return "minecraft:gravel";
        return "minecraft:dirt_path";
    }
}
