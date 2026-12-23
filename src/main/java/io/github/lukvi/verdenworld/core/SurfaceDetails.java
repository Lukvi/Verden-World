package io.github.lukvi.verdenworld.core;

/** Plantas de porte e estruturas vegetais que ocupam mais de um bloco. */
public final class SurfaceDetails {
    private SurfaceDetails() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        renderRockOutcrops(t, minX, minZ, maxX, maxZ, out);
        renderCacti(t, minX, minZ, maxX, maxZ, out);
        renderReeds(t, minX, minZ, maxX, maxZ, out);
        renderBadlandsButtes(t, minX, minZ, maxX, maxZ, out);
        renderIceSpikes(t, minX, minZ, maxX, maxZ, out);
    }

    /**
     * Afloramentos baixos quebram a repetição de superfícies planas em encostas e florestas.
     * A posição vem de células globais, portanto os conjuntos não mudam nas bordas dos chunks.
     */
    private static void renderRockOutcrops(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 22, reach = 3;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 4409);
            int x = gx * cell + 3 + Math.floorMod((int) (h >>> 8), cell - 6);
            int z = gz * cell + 3 + Math.floorMod((int) (h >>> 14), cell - 6);
            if (x < minX - reach || x > maxX + reach || z < minZ - reach || z > maxZ + reach) continue;
            t.sample(x, z, c);
            boolean mountain = c.biomeClass == VerdenTerrain.MOUNTAIN;
            boolean forest = c.biomeClass == VerdenTerrain.FOREST_BROTTUS
                    || c.biomeClass == VerdenTerrain.FOREST_MORKE
                    || c.biomeClass == VerdenTerrain.FOREST_GRON
                    || c.biomeClass == VerdenTerrain.FOREST_KARTOFFEL
                    || c.biomeClass == VerdenTerrain.FOREST_VERLAAF
                    || c.biomeClass == VerdenTerrain.TAIGA;
            double chance = mountain ? 0.24 : forest ? 0.045 : 0.0;
            if (chance == 0.0 || ((h >>> 20) & 0xFFFF) / 65536.0 >= chance) continue;
            int radius = 1 + (int) ((h >>> 32) & 1);
            int height = 1 + (int) ((h >>> 40) & 1);
            for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1) continue;
                int px = x + dx, pz = z + dz;
                if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                t.sample(px, pz, c);
                if (c.sea || c.hasWater() || c.flat > 0.12 || c.beach) continue;
                boolean valid = mountain ? c.biomeClass == VerdenTerrain.MOUNTAIN
                        : (c.biomeClass == VerdenTerrain.FOREST_BROTTUS
                        || c.biomeClass == VerdenTerrain.FOREST_MORKE
                        || c.biomeClass == VerdenTerrain.FOREST_GRON
                        || c.biomeClass == VerdenTerrain.FOREST_KARTOFFEL
                        || c.biomeClass == VerdenTerrain.FOREST_VERLAAF
                        || c.biomeClass == VerdenTerrain.TAIGA);
                if (!valid) continue;
                for (int dy = 0; dy < height; dy++) {
                    String block;
                    if (mountain) {
                        block = ((h >>> 44) & 3) == 0 ? "minecraft:andesite"
                                : (((h >>> 46) & 3) == 0 ? "minecraft:diorite" : "minecraft:stone");
                    } else {
                        block = dy == 0 && ((h >>> 48) & 3) == 0
                                ? "minecraft:mossy_cobblestone" : "minecraft:cobblestone";
                    }
                    put(out, px, c.surface + 1 + dy, pz, block, minX, minZ, maxX, maxZ);
                }
            }
        }
    }

    /** Formações estratificadas de arenito e terracota nas áreas de badlands/mineração. */
    private static void renderBadlandsButtes(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 48, reach = 6;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        String[] bands = {"minecraft:red_sandstone", "minecraft:red_terracotta", "minecraft:orange_terracotta",
                "minecraft:yellow_terracotta", "minecraft:white_terracotta", "minecraft:brown_terracotta"};
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 1901);
            if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.18) continue;
            int x = gx * cell + 6 + Math.floorMod((int) (h >>> 8), cell - 12), z = gz * cell + 6 + Math.floorMod((int) (h >>> 14), cell - 12);
            int baseRadius = 2 + (int) ((h >>> 32) & 3), height = 10 + (int) ((h >>> 40) & 15);
            if (x < minX - baseRadius || x > maxX + baseRadius || z < minZ - baseRadius || z > maxZ + baseRadius) continue;
            for (int dx = -baseRadius; dx <= baseRadius; dx++) for (int dz = -baseRadius; dz <= baseRadius; dz++) {
                if (dx * dx + dz * dz > baseRadius * baseRadius + 1) continue;
                int px = x + dx, pz = z + dz;
                if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                t.sample(px, pz, c);
                if (c.sea || c.hasWater() || c.flat > 0.15 || c.biomeClass != VerdenTerrain.BADLANDS) continue;
                for (int dy = 0; dy <= height; dy++) {
                    int radius = dy < height * 0.68 ? baseRadius
                            : Math.max(1, baseRadius - (int) ((dy - height * 0.68) / (height * 0.32) * (baseRadius - 1)));
                    if (dx * dx + dz * dz > radius * radius + 1) continue;
                    String block = dy == height ? "minecraft:cut_red_sandstone" : bands[(dy / 3 + (int) (h & 3)) % bands.length];
                    put(out, px, c.surface + 1 + dy, pz, block, minX, minZ, maxX, maxZ);
                }
            }
        }
    }

    /** Torres de gelo esparsas dão identidade própria ao campo glacial de Koold. */
    private static void renderIceSpikes(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 36, reach = 4;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 2701);
            if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.20) continue;
            int x = gx * cell + 4 + Math.floorMod((int) (h >>> 8), cell - 8), z = gz * cell + 4 + Math.floorMod((int) (h >>> 14), cell - 8);
            int baseRadius = 1 + (int) ((h >>> 32) & 2), height = 13 + (int) ((h >>> 40) & 23);
            if (x < minX - baseRadius || x > maxX + baseRadius || z < minZ - baseRadius || z > maxZ + baseRadius) continue;
            for (int dx = -baseRadius; dx <= baseRadius; dx++) for (int dz = -baseRadius; dz <= baseRadius; dz++) {
                int px = x + dx, pz = z + dz;
                if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                t.sample(px, pz, c);
                if (c.sea || c.hasWater() || c.flat > 0.15 || c.biomeClass != VerdenTerrain.ICE_SPIKES) continue;
                for (int dy = 0; dy <= height; dy++) {
                    int radius = Math.max(0, baseRadius - (int) Math.floor((dy / (double) height) * (baseRadius + 1)));
                    if (dx * dx + dz * dz > radius * radius) continue;
                    String block = dy == height ? "minecraft:snow_block"
                            : (dy % 7 == 0 ? "minecraft:blue_ice" : "minecraft:packed_ice");
                    put(out, px, c.surface + 1 + dy, pz, block, minX, minZ, maxX, maxZ);
                }
            }
        }
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id,
                            int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }

    /** Cactos espaçados em células de 8 m: evita agrupamentos acidentais e costuras entre chunks. */
    private static void renderCacti(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 8;
        int x0 = Math.floorDiv(minX, cell), x1 = Math.floorDiv(maxX, cell);
        int z0 = Math.floorDiv(minZ, cell), z1 = Math.floorDiv(maxZ, cell);
        Column c = new Column();
        for (int gx = x0; gx <= x1; gx++) for (int gz = z0; gz <= z1; gz++) {
            long h = Trees.mix(gx, gz, 991);
            if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.20) continue;
            int x = gx * cell + 2 + (int) ((h >>> 8) & 3);
            int z = gz * cell + 2 + (int) ((h >>> 12) & 3);
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            t.sample(x, z, c);
            if (c.sea || c.hasWater() || c.flat > 0.25
                    || (c.biomeClass != VerdenTerrain.DESERT && c.biomeClass != VerdenTerrain.BADLANDS)
                    || !("minecraft:sand".equals(c.topBlock) || "minecraft:red_sand".equals(c.topBlock))) continue;
            int height = 1 + (int) ((h >>> 40) & 3);
            for (int dy = 1; dy <= height; dy++) out.set(x, c.surface + dy, z, "minecraft:cactus");
        }
    }

    /** Canaviais surgem em pequenos grupos nas margens, não como hastes isoladas distribuídas ao acaso. */
    private static void renderReeds(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 13, reach = 4;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column(), n = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 177);
            if (((h >>> 20) & 0xFFFF) / 65536.0 > 0.24) continue;
            int ax = gx * cell + 3 + Math.floorMod((int) (h >>> 8), cell - 6);
            int az = gz * cell + 3 + Math.floorMod((int) (h >>> 14), cell - 6);
            t.sample(ax, az, c);
            if (!validReedGround(c) || !hasAdjacentWater(t, ax, az, c, n)) continue;
            int count = 2 + (int) ((h >>> 38) & 3);
            for (int i = 0; i < count; i++) {
                int x = ax + (int) ((h >>> (i * 7 % 48)) & 3) - 1;
                int z = az + (int) ((h >>> ((i * 9 + 11) % 48)) & 3) - 1;
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                t.sample(x, z, c);
                if (!validReedGround(c) || !hasAdjacentWater(t, x, z, c, n)) continue;
                int height = 1 + (int) ((Trees.mix(x, z, h) >>> 40) & 1);
                for (int dy = 1; dy <= height; dy++) out.set(x, c.surface + dy, z, "minecraft:sugar_cane");
            }
        }
    }

    private static boolean validReedGround(Column c) {
        return !c.sea && !c.hasWater() && c.flat <= 0.2
                && (c.biomeClass == VerdenTerrain.SWAMP || c.biomeClass == VerdenTerrain.MANGROVE
                || c.biomeClass == VerdenTerrain.PLAINS || c.biomeClass == VerdenTerrain.MEADOW);
    }

    private static boolean hasAdjacentWater(VerdenTerrain t, int x, int z, Column ground, Column neighbor) {
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : dirs) {
            t.sample(x + d[0], z + d[1], neighbor);
            if (!neighbor.sea && neighbor.hasWater() && neighbor.water > ground.surface) return true;
        }
        return false;
    }
}
