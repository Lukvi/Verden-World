package io.github.lukvi.verdenworld.core;

/**
 * Pequenas áreas de descanso junto aos assentamentos.
 * São adaptações de gameplay, não estabelecem praças ou costumes canônicos.
 * O desenho é determinístico e só ocupa terreno plano, seco e livre no mundo final.
 */
public final class SettlementPocketParks {
    private static final int RADIUS = 145;
    private SettlementPocketParks() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        for (Location location : terrain.locations) {
            if (!location.isSettlement() || location.pending) continue;
            // Dois pequenos espaços por núcleo; capitais recebem um terceiro ponto de descanso.
            park(terrain, location, location.x - 58, location.z - 42, minX, minZ, maxX, maxZ, out, 0);
            park(terrain, location, location.x + 62, location.z + 38, minX, minZ, maxX, maxZ, out, 1);
            if (location.isCapital())
                park(terrain, location, location.x + 8, location.z - 104, minX, minZ, maxX, maxZ, out, 2);
        }
    }

    private static void park(VerdenTerrain terrain, Location location, int cx, int cz,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out, int variant) {
        if (cx + 5 < minX || cx - 5 > maxX || cz + 5 < minZ || cz - 5 > maxZ) return;
        if (Math.abs(cx - location.x) > RADIUS || Math.abs(cz - location.z) > RADIUS) return;
        Column center = terrain.sample(cx, cz);
        if (!dryGrass(center)) return;
        int baseY = center.surface;
        Column column = new Column();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            int x = cx + dx, z = cz + dz;
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            terrain.sample(x, z, column);
            if (!dryGrass(column) || Math.abs(column.surface - baseY) > 2) continue;
            int y = column.surface + 1;
            boolean path = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
            if (path) {
                out.set(x, y, z, "minecraft:gravel");
            } else if ((Math.abs(dx) == 3 || Math.abs(dz) == 3)
                    && ((dx + dz + variant) & 1) == 0) {
                String flower = switch (Math.floorMod(dx * 7 + dz * 11 + variant, 4)) {
                    case 0 -> "minecraft:poppy";
                    case 1 -> "minecraft:cornflower";
                    case 2 -> "minecraft:azure_bluet";
                    default -> "minecraft:oxeye_daisy";
                };
                out.set(x, y, z, flower);
            }
        }
        // Bancos e iluminação ficam nas laterais do caminho; não alteram a topografia.
        placeIfDry(terrain, cx - 2, cz + 2, baseY, minX, minZ, maxX, maxZ, out,
                "minecraft:oak_stairs[facing=east]");
        placeIfDry(terrain, cx + 2, cz + 2, baseY, minX, minZ, maxX, maxZ, out,
                "minecraft:oak_stairs[facing=west]");
        placeIfDry(terrain, cx - 3, cz - 3, baseY, minX, minZ, maxX, maxZ, out, "minecraft:oak_fence");
        placeIfDry(terrain, cx - 3, cz - 3, baseY + 1, minX, minZ, maxX, maxZ, out, "minecraft:lantern");
    }

    private static void placeIfDry(VerdenTerrain terrain, int x, int z, int baseY,
                                   int minX, int minZ, int maxX, int maxZ,
                                   Trees.Sink out, String block) {
        if (x < minX || x > maxX || z < minZ || z > maxZ) return;
        Column c = terrain.sample(x, z);
        if (!dryGrass(c) || Math.abs(c.surface - baseY) > 2) return;
        int y = block.equals("minecraft:lantern") ? c.surface + 2 : c.surface + 1;
        out.set(x, y, z, block);
    }

    private static boolean dryGrass(Column c) {
        if (c.sea || c.hasWater() || c.river || c.lake || c.beach) return false;
        String top = c.topBlock == null ? "" : c.topBlock;
        return top.equals("minecraft:grass_block") || top.equals("minecraft:podzol")
                || top.equals("minecraft:coarse_dirt") || top.equals("minecraft:moss_block");
    }
}
