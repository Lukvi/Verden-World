package io.github.lukvi.verdenworld.core;

/**
 * Varia o material da camada superficial em manchas pequenas de sub-bosque.
 * Não altera altura, relevo ou bioma cartográfico; é uma adaptação visual determinística.
 */
public final class ForestFloor {
    private ForestFloor() { }

    public static String surfaceBlock(Column column, int x, int z, String original) {
        if (column.beach && "minecraft:sand".equals(original)) {
            int cell = 9;
            int gx = Math.floorDiv(x, cell), gz = Math.floorDiv(z, cell);
            long h = Trees.mix(gx, gz, 8819);
            int cx = gx * cell + 2 + Math.floorMod((int) (h >>> 8), cell - 4);
            int cz = gz * cell + 2 + Math.floorMod((int) (h >>> 14), cell - 4);
            int dx = x - cx, dz = z - cz;
            int radius = 1 + (int) ((h >>> 32) & 1);
            if (dx * dx + dz * dz <= radius * radius
                    && ((h >>> 20) & 0xFFFF) / 65536.0 < 0.16) {
                long grain = Trees.mix(x, z, h);
                return ((grain >>> 42) & 3) == 0 ? "minecraft:gravel" : "minecraft:coarse_dirt";
            }
            return original;
        }
        if (!"minecraft:grass_block".equals(original)) return original;

        int biome = column.biomeClass;
        String podzol = null;
        String coarse = null;
        String moss = null;
        switch (biome) {
            case VerdenTerrain.FOREST_MORKE:
                podzol = "minecraft:podzol";
                coarse = "minecraft:coarse_dirt";
                break;
            case VerdenTerrain.FOREST_KARTOFFEL:
            case VerdenTerrain.TAIGA:
            case VerdenTerrain.SNOW_TAIGA:
                podzol = "minecraft:podzol";
                coarse = "minecraft:coarse_dirt";
                break;
            case VerdenTerrain.FOREST_BROTTUS:
                coarse = "minecraft:coarse_dirt";
                podzol = "minecraft:podzol";
                break;
            case VerdenTerrain.FOREST_GRON:
            case VerdenTerrain.FOREST_VERLAAF:
                coarse = "minecraft:coarse_dirt";
                moss = "minecraft:moss_block";
                break;
            case VerdenTerrain.SWAMP:
                coarse = "minecraft:mud";
                moss = "minecraft:moss_block";
                break;
            case VerdenTerrain.MANGROVE:
                coarse = "minecraft:mud";
                moss = "minecraft:muddy_mangrove_roots";
                break;
            default:
                return original;
        }

        // Células globais formam manchas orgânicas e idênticas nas bordas dos chunks.
        int cell = 11;
        int gx = Math.floorDiv(x, cell), gz = Math.floorDiv(z, cell);
        long h = Trees.mix(gx, gz, 6203);
        int cx = gx * cell + 2 + Math.floorMod((int) (h >>> 8), cell - 4);
        int cz = gz * cell + 2 + Math.floorMod((int) (h >>> 14), cell - 4);
        int dx = x - cx, dz = z - cz;
        int radius = 2 + (int) ((h >>> 32) & 1);
        if (dx * dx + dz * dz > radius * radius) return original;
        if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.48) return original;

        int variant = (int) ((Trees.mix(x, z, h) >>> 40) & 7);
        if (moss != null && variant == 0) return moss;
        if (podzol != null && variant <= 4) return podzol;
        if (coarse != null && variant <= 6) return coarse;
        return original;
    }
}
