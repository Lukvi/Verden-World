package io.github.lukvi.verdenworld.core;

/** Vegetação aquática determinística, separada da cobertura de terra firme. */
public final class WaterCover {
    private WaterCover() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ,
                              Column[] sampledColumns, Trees.Sink out) {
        Column temporary = sampledColumns == null ? new Column() : null;
        for (int x = minX; x <= maxX; x++) for (int z = minZ; z <= maxZ; z++) {
            Column c;
            if (sampledColumns == null) {
                t.sample(x, z, temporary);
                c = temporary;
            } else {
                c = sampledColumns[(x - minX) * 16 + (z - minZ)];
            }
            long h = Trees.mix(x, z, 701);
            double r = ((h >>> 13) & 0xFFFF) / 65536.0;
            if (c.sea) {
                int depth = c.water - c.surface;
                if (depth < 1) continue;
                if (depth <= 3) {
                    // A faixa rasa da costa recebe vegetação submersa mais frequente.
                    if (r < 0.08) out.set(x, c.surface + 1, z, "minecraft:seagrass");
                } else if (depth > 9 && r < 0.0035) {
                    int height = 2 + (int) ((h >>> 32) & 3);
                    for (int dy = 1; dy <= height && c.surface + dy < c.water; dy++)
                        out.set(x, c.surface + dy, z, "minecraft:kelp");
                } else if (r < 0.028) {
                    out.set(x, c.surface + 1, z, "minecraft:seagrass");
                }
            } else if (c.hasWater() && c.water > c.surface + 1
                    && (c.river || c.lake) && r < 0.025) {
                out.set(x, c.surface + 1, z, "minecraft:seagrass");
            } else if (c.hasWater() && c.water + 1 < VerdenTerrain.MAX_Y
                    && (c.lake || c.biomeClass == VerdenTerrain.SWAMP || c.biomeClass == VerdenTerrain.MANGROVE)
                    && r < (c.biomeClass == VerdenTerrain.MANGROVE ? 0.035 : 0.018)) {
                out.set(x, c.water + 1, z, "minecraft:lily_pad");
            }
        }
    }
}
