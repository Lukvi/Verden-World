package io.github.lukvi.verdenworld.core;

/**
 * Ambientação vegetal leve ao redor de assentamentos.
 * A distribuição é uma adaptação visual de gameplay: não define jardins, costumes ou
 * espécies botânicas canônicas. Células globais garantem o mesmo resultado em qualquer chunk.
 */
public final class SettlementDressing {
    private static final int CELL = 13;
    private SettlementDressing() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column column = new Column();
        for (Location location : terrain.locations) {
            if (!location.isSettlement() || location.pending) continue;
            int radius = localRadius(location);
            if (location.x + radius < minX || location.x - radius > maxX
                    || location.z + radius < minZ || location.z - radius > maxZ) continue;
            int gx0 = Math.max(Math.floorDiv(location.x - radius - CELL, CELL),
                    Math.floorDiv(minX - CELL, CELL));
            int gx1 = Math.min(Math.floorDiv(location.x + radius + CELL, CELL),
                    Math.floorDiv(maxX + CELL, CELL));
            int gz0 = Math.max(Math.floorDiv(location.z - radius - CELL, CELL),
                    Math.floorDiv(minZ - CELL, CELL));
            int gz1 = Math.min(Math.floorDiv(location.z + radius + CELL, CELL),
                    Math.floorDiv(maxZ + CELL, CELL));
            for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
                long hash = Trees.mix(gx, gz, location.id.hashCode() * 31L + 0x51A7L);
                if (((hash >>> 20) & 0xFFFF) >= 10_500) continue; // ~16% das células
                int x = gx * CELL + 2 + Math.floorMod((int) (hash >>> 8), CELL - 4);
                int z = gz * CELL + 2 + Math.floorMod((int) (hash >>> 14), CELL - 4);
                if (Math.abs(x - location.x) > radius || Math.abs(z - location.z) > radius
                        || x < minX || x > maxX || z < minZ || z > maxZ) continue;
                terrain.sample(x, z, column);
                if (column.sea || column.hasWater() || column.river || column.lake
                        || column.beach || column.surface + 2 >= VerdenTerrain.MAX_Y) continue;
                String top = column.topBlock == null ? "" : column.topBlock;
                if (top.equals("minecraft:grass_block") || top.equals("minecraft:podzol")
                        || top.equals("minecraft:coarse_dirt") || top.equals("minecraft:moss_block")) {
                    plantPatch(x, z, column.surface + 1, hash, minX, minZ, maxX, maxZ, out);
                    // Mobiliário ambiental raro: postes baixos de luz e pequenos pontos de descanso.
                    // São adereços genéricos de gameplay, sem estabelecer costumes de qualquer povo.
                    int roll = (int) ((hash >>> 36) & 63);
                    if (roll == 0) {
                        out.set(x, column.surface + 1, z, "minecraft:oak_fence");
                        out.set(x, column.surface + 2, z, "minecraft:oak_fence");
                        out.set(x, column.surface + 3, z, "minecraft:lantern");
                    } else if (roll == 1) {
                        out.set(x, column.surface + 1, z, "minecraft:barrel");
                    } else if (roll == 2) {
                        out.set(x, column.surface + 1, z, "minecraft:oak_log");
                        out.set(x + 1, column.surface + 1, z, "minecraft:oak_log");
                    }
                } else if (top.equals("minecraft:sand") || top.equals("minecraft:red_sand")) {
                    if (((hash >>> 36) & 3) == 0) out.set(x, column.surface + 1, z, "minecraft:dead_bush");
                } else if (top.equals("minecraft:snow_block")) {
                    if (((hash >>> 38) & 3) == 0) out.set(x, column.surface + 1, z, "minecraft:snow");
                }
            }
        }
    }

    /** A ambientação acompanha o porte do núcleo, em vez de criar um anel vegetal uniforme. */
    private static int localRadius(Location location) {
        if (location.isCapital()) return 190;
        if ("cidade-montanha".equals(location.kind)) return 135;
        return 68;
    }

    private static void plantPatch(int x, int z, int y, long hash,\n                                   int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int variant = (int) ((hash >>> 40) & 7);
        String plant = switch (variant) {
            case 0 -> "minecraft:short_grass";
            case 1 -> "minecraft:fern";
            case 2 -> "minecraft:dandelion";
            case 3 -> "minecraft:poppy";
            case 4 -> "minecraft:azure_bluet";
            case 5 -> "minecraft:cornflower";
            case 6 -> "minecraft:oxeye_daisy";
            default -> "minecraft:allium";
        };
        out.set(x, y, z, plant);
        // O ponto principal pertence a esta janela; os detalhes adicionais também
        // precisam respeitar seus limites para não escrever no chunk vizinho.
        if (((hash >>> 48) & 3) == 0) {
            if (x + 1 <= maxX)
                out.set(x + 1, y, z, "minecraft:short_grass");
            if (z + 1 <= maxZ)
                out.set(x, y, z + 1, variant % 2 == 0 ? "minecraft:fern" : "minecraft:short_grass");
        } else if (((hash >>> 50) & 7) == 0 && z + 1 <= maxZ) {
            out.set(x, y, z + 1, "minecraft:pink_petals");
        }
    }
}
