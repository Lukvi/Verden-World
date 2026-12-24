package io.github.lukvi.verdenworld.core;

/**
 * Detalhes de superfície determinísticos: vegetação rasteira, flores, neve, plantas aquáticas e cactos.
 * As espécies e densidades são escolhas de ambientação/gameplay, sem alterar a geografia do mapa.
 */
public final class GroundCover {
    private GroundCover() { }

    private static final String[] FLOWERS = {
            "minecraft:dandelion", "minecraft:poppy", "minecraft:azure_bluet",
            "minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium"
    };


    /** Blocos baixos que só podem permanecer quando apoiados por solo natural. */
    public static boolean isGroundVegetation(String id) {
        return switch (id) {
            case "minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern",
                    "minecraft:dandelion", "minecraft:poppy", "minecraft:azure_bluet", "minecraft:cornflower",
                    "minecraft:oxeye_daisy", "minecraft:allium", "minecraft:pink_tulip", "minecraft:white_tulip",
                    "minecraft:orange_tulip", "minecraft:red_tulip", "minecraft:blue_orchid", "minecraft:pink_petals",
                    "minecraft:moss_carpet", "minecraft:dead_bush", "minecraft:brown_mushroom",
                    "minecraft:red_mushroom", "minecraft:sweet_berry_bush", "minecraft:snow" -> true;
            default -> false;
        };
    }

    /** Solo que sustenta vegetação viva; caminhos e pisos construídos são excluídos. */
    public static boolean isNaturalGroundSupport(String id) {
        return switch (id) {
            case "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:rooted_dirt",
                    "minecraft:podzol", "minecraft:mycelium", "minecraft:moss_block", "minecraft:mud",
                    "minecraft:muddy_mangrove_roots", "minecraft:sand", "minecraft:red_sand",
                    "minecraft:snow_block" -> true;
            default -> false;
        };
    }

    /** Neve fina também pode repousar sobre rocha, cascalho, argila, gelo e terracota naturais. */
    private static boolean isSnowSupport(String id) {
        return isNaturalGroundSupport(id) || switch (id) {
            case "minecraft:stone", "minecraft:granite", "minecraft:diorite", "minecraft:andesite",
                    "minecraft:deepslate", "minecraft:tuff", "minecraft:calcite", "minecraft:gravel",
                    "minecraft:clay", "minecraft:ice", "minecraft:packed_ice", "minecraft:blue_ice",
                    "minecraft:terracotta", "minecraft:white_terracotta", "minecraft:orange_terracotta",
                    "minecraft:yellow_terracotta", "minecraft:red_terracotta", "minecraft:brown_terracotta" -> true;
            default -> id != null && (id.endsWith("_stone") || id.endsWith("_bricks"));
        };
    }

    public static boolean isSnowCover(String id) {
        return "minecraft:snow".equals(id);
    }

    public static boolean hasValidSupport(String plantId, String supportId) {
        if (supportId == null || "minecraft:air".equals(supportId) || "minecraft:water".equals(supportId)
                || "minecraft:lava".equals(supportId)) return false;
        return isSnowCover(plantId) ? isSnowSupport(supportId) : isNaturalGroundSupport(supportId);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        render(t, minX, minZ, maxX, maxZ, null, out);
    }

    /** Reutiliza as 256 colunas já amostradas pelo gerador de chunks. */
    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ,
                              Column[] sampledColumns, Trees.Sink out) {
        // Manchas floridas e pétalas são desenhadas primeiro; a cobertura individual completa os espaços livres.
        renderFlowerPatches(t, minX, minZ, maxX, maxZ, out);
        renderPetalPatches(t, minX, minZ, maxX, maxZ, out);
        Column temporary = sampledColumns == null ? new Column() : null;
        for (int x = minX; x <= maxX; x++) for (int z = minZ; z <= maxZ; z++) {
            long h = Trees.mix(x, z, 7);
            double r = ((h >>> 11) & 0xFFFF) / 65536.0;
            Column c;
            if (sampledColumns == null) {
                t.sample(x, z, temporary);
                c = temporary;
            } else {
                c = sampledColumns[(x - minX) * 16 + (z - minZ)];
            }

            // Plantas aquáticas são renderizadas separadamente por WaterCover.
            if (c.sea || c.hasWater()) continue;
            if (c.surface + 1 >= VerdenTerrain.MAX_Y) continue;
            String id = pick(c, r, h);
            if (id != null) out.set(x, c.surface + 1, z, id);
        }
        renderMushroomPatches(t, minX, minZ, maxX, maxZ, out);
    }

    /**
     * Manchas floridas de escala natural, ancoradas em células do mapa para permanecerem idênticas
     * quando a área é gerada em chunks separados. Frequência e paletas são adaptações visuais.
     */
    private static void renderFlowerPatches(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 19, reach = 5;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 1307);
            int cx = gx * cell + 5 + Math.floorMod((int) (h >>> 8), cell - 10);
            int cz = gz * cell + 5 + Math.floorMod((int) (h >>> 14), cell - 10);
            t.sample(cx, cz, c);
            int biome = c.biomeClass;
            double chance = biome == VerdenTerrain.MEADOW ? 0.34
                    : biome == VerdenTerrain.PLAINS ? 0.15
                    : biome == VerdenTerrain.FOREST_GRON || biome == VerdenTerrain.FOREST_VERLAAF ? 0.10 : 0.0;
            if (chance == 0.0 || ((h >>> 22) & 0xFFFF) / 65536.0 >= chance) continue;
            int count = 5 + (int) ((h >>> 38) & 7);
            for (int i = 0; i < count; i++) {
                int x = cx + (int) ((h >>> (i * 5 % 48)) & 7) - 3;
                int z = cz + (int) ((h >>> ((i * 7 + 11) % 48)) & 7) - 3;
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                t.sample(x, z, c);
                if (c.sea || c.hasWater() || c.flat > 0.12
                        || c.biomeClass != biome || !"minecraft:grass_block".equals(c.topBlock)) continue;
                long flowerSeed = Trees.mix(x, z, h + i);
                out.set(x, c.surface + 1, z, flower(flowerSeed, biome));
            }
        }
    }

    /**
     * Pequenas manchas de pétalas cor-de-rosa quebram a repetição dos campos e clareiras.
     * Frequência e distribuição são adaptações visuais, sem implicar uma espécie botânica do cânone.
     */
    private static void renderPetalPatches(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 17, reach = 4;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 2411);
            int cx = gx * cell + 4 + Math.floorMod((int) (h >>> 8), cell - 8);
            int cz = gz * cell + 4 + Math.floorMod((int) (h >>> 14), cell - 8);
            t.sample(cx, cz, c);
            int biome = c.biomeClass;
            double chance = biome == VerdenTerrain.MEADOW ? 0.22
                    : biome == VerdenTerrain.PLAINS ? 0.055
                    : biome == VerdenTerrain.FOREST_GRON || biome == VerdenTerrain.FOREST_VERLAAF ? 0.045 : 0.0;
            if (chance == 0.0 || ((h >>> 22) & 0xFFFF) / 65536.0 >= chance) continue;
            int count = 3 + (int) ((h >>> 38) & 5);
            for (int i = 0; i < count; i++) {
                int x = cx + (int) ((h >>> (i * 6 % 48)) & 7) - 3;
                int z = cz + (int) ((h >>> ((i * 7 + 13) % 48)) & 7) - 3;
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                t.sample(x, z, c);
                if (c.sea || c.hasWater() || c.flat > 0.12 || c.biomeClass != biome
                        || !"minecraft:grass_block".equals(c.topBlock)) continue;
                out.set(x, c.surface + 1, z, "minecraft:pink_petals");
            }
        }
    }

    /** Pequenos agrupamentos de cogumelos em sub-bosques úmidos; células globais evitam emendas entre chunks. */
    private static void renderMushroomPatches(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int cell = 13, reach = 2;
        int gx0 = Math.floorDiv(minX - reach, cell), gx1 = Math.floorDiv(maxX + reach, cell);
        int gz0 = Math.floorDiv(minZ - reach, cell), gz1 = Math.floorDiv(maxZ + reach, cell);
        Column c = new Column();
        for (int gx = gx0; gx <= gx1; gx++) for (int gz = gz0; gz <= gz1; gz++) {
            long h = Trees.mix(gx, gz, 883);
            if (((h >>> 18) & 0xFFFF) / 65536.0 > 0.12) continue;
            int cx = gx * cell + 3 + Math.floorMod((int) (h >>> 8), cell - 6);
            int cz = gz * cell + 3 + Math.floorMod((int) (h >>> 14), cell - 6);
            for (int i = 0; i < 4; i++) {
                int x = cx + (int) ((h >>> (24 + i * 5)) & 3) - 1;
                int z = cz + (int) ((h >>> (40 + i * 5)) & 3) - 1;
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                t.sample(x, z, c);
                int b = c.biomeClass;
                boolean forest = b == VerdenTerrain.FOREST_MORKE || b == VerdenTerrain.FOREST_GRON
                        || b == VerdenTerrain.FOREST_BROTTUS || b == VerdenTerrain.SWAMP;
                if (!forest || c.sea || c.hasWater() || c.flat > 0.12
                        || !"minecraft:grass_block".equals(c.topBlock)) continue;
                String mushroom = ((h >>> (52 - i)) & 1) == 0
                        ? "minecraft:brown_mushroom" : "minecraft:red_mushroom";
                out.set(x, c.surface + 1, z, mushroom);
            }
        }
    }

    private static String pick(Column c, double r, long h) {
        boolean grass = "minecraft:grass_block".equals(c.topBlock);
        switch (c.biomeClass) {
            case VerdenTerrain.PLAINS:
                return grass ? (r < 0.29 ? "minecraft:short_grass" : r < 0.345 ? flower(h, c.biomeClass) : null) : null;
            case VerdenTerrain.MEADOW:
                return grass ? (r < 0.34 ? "minecraft:short_grass" : r < 0.43 ? flower(h, c.biomeClass) : null) : null;
            case VerdenTerrain.FOREST_BROTTUS:
            case VerdenTerrain.FOREST_GRON:
            case VerdenTerrain.FOREST_VERLAAF:
                return grass ? (r < 0.23 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet"
                        : r < 0.405 ? flower(h, c.biomeClass)
                        : r < 0.412 ? mushroom(h) : null) : null;
            case VerdenTerrain.FOREST_MORKE:
                return grass ? (r < 0.17 ? "minecraft:short_grass"
                        : r < 0.32 ? "minecraft:fern"
                        : r < 0.39 ? "minecraft:moss_carpet"
                        : r < 0.405 ? mushroom(h) : null) : null;
            case VerdenTerrain.FOREST_KARTOFFEL:
                return grass ? (r < 0.19 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet" : null) : snowOrSparse(c, r);
            case VerdenTerrain.TAIGA:
                return grass ? (r < 0.19 ? "minecraft:short_grass"
                        : r < 0.32 ? "minecraft:fern"
                        : r < 0.35 ? "minecraft:moss_carpet"
                        : r < 0.39 ? "minecraft:sweet_berry_bush" : null) : snowOrSparse(c, r);
            case VerdenTerrain.SNOW_TAIGA:
                return grass ? (r < 0.14 ? "minecraft:snow"
                        : r < 0.26 ? "minecraft:short_grass"
                        : r < 0.35 ? "minecraft:fern"
                        : r < 0.39 ? "minecraft:sweet_berry_bush" : null) : snowOrSparse(c, r);
            case VerdenTerrain.JUNGLE:
            case VerdenTerrain.SPARSE_JUNGLE:
                return grass ? (r < 0.27 ? "minecraft:short_grass"
                        : r < 0.43 ? "minecraft:fern"
                        : r < 0.445 ? "minecraft:blue_orchid" : null) : null;
            case VerdenTerrain.SWAMP:
                return grass ? (r < 0.24 ? "minecraft:short_grass"
                        : r < 0.34 ? "minecraft:fern"
                        : r < 0.37 ? "minecraft:moss_carpet"
                        : r < 0.39 ? "minecraft:blue_orchid" : null) : null;
            case VerdenTerrain.MANGROVE:
                return r < 0.16 ? "minecraft:fern" : r < 0.22 ? "minecraft:moss_carpet" : null;
            case VerdenTerrain.DESERT:
                return r < 0.035 ? "minecraft:dead_bush" : null;
            case VerdenTerrain.BADLANDS:
                return r < 0.045 ? "minecraft:dead_bush" : null;
            case VerdenTerrain.SNOW_PLAINS:
            case VerdenTerrain.ICE_SPIKES:
                return r < 0.24 ? "minecraft:snow" : null;
            case VerdenTerrain.MOUNTAIN:
                return snowOrSparse(c, r);
            default:
                return null;
        }
    }

    private static String snowOrSparse(Column c, double r) {
        if ("minecraft:snow_block".equals(c.topBlock)) return null;
        return r < 0.26 ? "minecraft:snow" : null;
    }

    private static String flower(long h, int biome) {
        // Paletas por bioma evitam que toda pradaria e floresta tenha exatamente as mesmas flores.
        final String[] meadow = {"minecraft:oxeye_daisy", "minecraft:cornflower", "minecraft:allium",
                "minecraft:pink_tulip", "minecraft:white_tulip", "minecraft:orange_tulip", "minecraft:red_tulip"};
        final String[] brottus = {"minecraft:dandelion", "minecraft:poppy", "minecraft:azure_bluet",
                "minecraft:oxeye_daisy", "minecraft:cornflower"};
        final String[] gron = {"minecraft:oxeye_daisy", "minecraft:allium", "minecraft:azure_bluet",
                "minecraft:white_tulip", "minecraft:pink_tulip"};
        final String[] jungle = {"minecraft:blue_orchid", "minecraft:fern", "minecraft:azure_bluet"};
        String[] palette = biome == VerdenTerrain.MEADOW ? meadow
                : biome == VerdenTerrain.FOREST_GRON || biome == VerdenTerrain.FOREST_VERLAAF ? gron
                : biome == VerdenTerrain.JUNGLE || biome == VerdenTerrain.SPARSE_JUNGLE ? jungle : brottus;
        return palette[(int) ((h >>> 40) % palette.length)];
    }

    private static String mushroom(long h) {
        return ((h >>> 36) & 1) == 0 ? "minecraft:brown_mushroom" : "minecraft:red_mushroom";
    }

}