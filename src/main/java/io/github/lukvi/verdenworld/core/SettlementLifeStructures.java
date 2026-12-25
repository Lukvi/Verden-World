package io.github.lukvi.verdenworld.core;

/**
 * Pequenos pontos utilitários de bairro, distribuídos fora do miolo construído.
 * Cada assentamento recebe dois candidatos determinísticos; só são colocados em
 * terreno seco, plano e livre. São detalhes genéricos de gameplay, não cânone.
 */
public final class SettlementLifeStructures {
    private static final String[] PROPS = {
            "minecraft:barrel", "minecraft:composter", "minecraft:hay_block",
            "minecraft:cauldron", "minecraft:flower_pot", "minecraft:crafting_table",
            "minecraft:loom", "minecraft:cartography_table", "minecraft:fletching_table",
            "minecraft:smithing_table", "minecraft:stonecutter", "minecraft:grindstone",
            "minecraft:lectern", "minecraft:bookshelf", "minecraft:chest",
            "minecraft:oak_log"
    };
    private static final double[] COS = {0.70710678, -0.70710678};
    private static final double[] SIN = {0.70710678, 0.70710678};

    private SettlementLifeStructures() { }

    /** Dois pontos candidatos por assentamento, até 116 para 58 localidades. */
    public static int candidateCount(VerdenTerrain terrain) {
        int count = 0;
        for (Location l : terrain.locations)
            if (l.isSettlement() && !l.pending) count += 2;
        return count;
    }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column center = new Column(), sample = new Column();
        for (Location l : terrain.locations) {
            if (!l.isSettlement() || l.pending) continue;
            int baseRadius = l.isCapital() ? 150
                    : "cidade-montanha".equals(l.kind) ? 112 : 58;
            for (int slot = 0; slot < 2; slot++) {
                long hash = Trees.mix(l.x + slot * 7919, l.z - slot * 3571,
                        l.id.hashCode() * 0x5DEECE66DL + 0x51F15EL);
                double angleX = COS[slot], angleZ = SIN[slot];
                int distance = (int)Math.round(baseRadius * (0.78 + ((hash >>> 20) & 7) * 0.012));
                int x = l.x + (int)Math.round(angleX * distance)
                        + Math.floorMod((int)(hash >>> 8), 7) - 3;
                int z = l.z + (int)Math.round(angleZ * distance)
                        + Math.floorMod((int)(hash >>> 16), 7) - 3;
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                terrain.sample(x, z, center);
                if (!suitable(center) || center.surface + 2 >= VerdenTerrain.MAX_Y) continue;
                boolean level = true;
                for (int dx = -1; dx <= 1 && level; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        terrain.sample(x + dx, z + dz, sample);
                        if (!suitable(sample) || Math.abs(sample.surface - center.surface) > 1) {
                            level = false;
                            break;
                        }
                    }
                }
                if (!level) continue;
                int variant = (int)Math.floorMod(hash >>> 32, PROPS.length);
                String prop = PROPS[variant];
                if ("minecraft:oak_log".equals(prop)
                        && ("minecraft:snow_block".equals(center.topBlock)
                        || "minecraft:sand".equals(center.topBlock)
                        || "minecraft:red_sand".equals(center.topBlock))) continue;
                out.set(x, center.surface + 1, z, prop);
            }
        }
    }

    private static boolean suitable(Column c) {
        if (c.sea || c.hasWater() || c.river || c.lake || c.beach) return false;
        String top = c.topBlock == null ? "" : c.topBlock;
        return top.equals("minecraft:grass_block") || top.equals("minecraft:podzol")
                || top.equals("minecraft:coarse_dirt") || top.equals("minecraft:moss_block")
                || top.equals("minecraft:sand") || top.equals("minecraft:red_sand")
                || top.equals("minecraft:snow_block");
    }
}
