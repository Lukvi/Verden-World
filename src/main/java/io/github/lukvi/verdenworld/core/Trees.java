package io.github.lukvi.verdenworld.core;

/**
 * Vegetação arbórea determinística (Java puro). Cada árvore depende só da sua célula 4x4 global, então qualquer janela
 * (um chunk, ou duas vizinhas) desenha a mesma árvore do mesmo jeito e as copas cruzam as bordas de chunk sem emenda.
 * É uma expansão ambiental: densidade e espécies por bioma são escolhas minhas, não canon.
 */
public final class Trees {
    private Trees() { }

    /** Recebe cada bloco da árvore; quem implementa decide se escreve (o gerador só escreve sobre ar). */
    public interface Sink { void set(int x, int y, int z, String blockId); }

    private static final int CELL = 4, REACH = 3;
    private enum Kind { OAK, BIRCH, DARK_OAK, SPRUCE, JUNGLE, MANGROVE, CHERRY, AZALEA, PALM, NORTH_PINE, JORD_OAK, DRUID }

    private static double density(int biomeClass, int surface) {
        switch (biomeClass) {
            case VerdenTerrain.FOREST_BROTTUS: return 0.44;
            case VerdenTerrain.FOREST_MORKE: return 0.68;
            case VerdenTerrain.FOREST_GRON: return 0.52;
            case VerdenTerrain.FOREST_KARTOFFEL: return 0.42;
            case VerdenTerrain.FOREST_VERLAAF: return 0.42;
            case VerdenTerrain.SWAMP: return 0.20;
            case VerdenTerrain.MANGROVE: return 0.42;
            case VerdenTerrain.JUNGLE: return 0.64;
            case VerdenTerrain.SPARSE_JUNGLE: return 0.24;
            case VerdenTerrain.TAIGA: return 0.32;
            case VerdenTerrain.SNOW_TAIGA: return 0.30;
            case VerdenTerrain.PLAINS: return 0.008;
            case VerdenTerrain.MEADOW: return 0.012;
            case VerdenTerrain.SNOW_PLAINS: return 0.008;
            case VerdenTerrain.MOUNTAIN: return surface < 150 ? 0.12 : surface < 185 ? 0.035 : 0;
            default: return 0;
        }
    }

    private static Kind kind(int biomeClass, long variant) {
        switch (biomeClass) {
            case VerdenTerrain.FOREST_MORKE: return Kind.DARK_OAK;
            case VerdenTerrain.FOREST_BROTTUS: return ((variant >>> 34) & 3) == 0 ? Kind.BIRCH : Kind.OAK;
            case VerdenTerrain.FOREST_GRON: case VerdenTerrain.FOREST_VERLAAF: return Kind.BIRCH;
            case VerdenTerrain.MANGROVE: return Kind.MANGROVE;
            case VerdenTerrain.MOUNTAIN: return Kind.SPRUCE;
            case VerdenTerrain.FOREST_KARTOFFEL:
                // Kartoffel ganha bosques cromáticos: cerejeiras rosadas e copas floridas entre coníferas.
                int palette = (int) ((variant >>> 29) & 7);
                return palette == 0 ? Kind.CHERRY : palette == 1 ? Kind.AZALEA : Kind.SPRUCE;
            case VerdenTerrain.TAIGA: case VerdenTerrain.SNOW_TAIGA: case VerdenTerrain.SNOW_PLAINS: return Kind.SPRUCE;
            case VerdenTerrain.JUNGLE: case VerdenTerrain.SPARSE_JUNGLE: return Kind.JUNGLE;
            default: return Kind.OAK;
        }
    }

    static long mix(long a, long b, long salt) {
        long h = a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ salt * 0x165667B19E3779F9L ^ 0x5645524445L;
        h ^= h >>> 33; h *= 0xff51afd7ed558ccdL; h ^= h >>> 33; h *= 0xc4ceb9fe1a85ec53L; h ^= h >>> 33;
        return h;
    }

    /** Desenha todas as árvores que tocam a janela [minX..maxX] x [minZ..maxZ], recortando o que cai fora dela. */
    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Sink out) {
        Column c = new Column();
        int cx0 = Math.floorDiv(minX - REACH - CELL, CELL), cx1 = Math.floorDiv(maxX + REACH, CELL);
        int cz0 = Math.floorDiv(minZ - REACH - CELL, CELL), cz1 = Math.floorDiv(maxZ + REACH, CELL);
        for (int cx = cx0; cx <= cx1; cx++) for (int cz = cz0; cz <= cz1; cz++) {
            long h = mix(cx, cz, 1);
            int x = cx * CELL + (int) ((h >>> 8) & 3), z = cz * CELL + (int) ((h >>> 12) & 3);
            if (x < minX - REACH || x > maxX + REACH || z < minZ - REACH || z > maxZ + REACH) continue;
            t.sample(x, z, c);
            String region = region(t, x, z);
            double d = density(c.biomeClass, c.surface);
            // Tamareiras esparsas nas areias em volta de Flerin.
            boolean sand = region.equals("flerin") && c.topBlock != null && c.topBlock.endsWith("sand");
            if (sand) d = 0.035;
            if (d <= 0 || ((h >>> 20) & 0xFFFF) / 65536.0 >= d) continue;
            boolean grass = "minecraft:grass_block".equals(c.topBlock);
            boolean mangroveMud = c.biomeClass == VerdenTerrain.MANGROVE && "minecraft:mud".equals(c.topBlock);
            boolean alpineStone = c.biomeClass == VerdenTerrain.MOUNTAIN && "minecraft:stone".equals(c.topBlock);
            if (c.biomeClass == VerdenTerrain.FOREST_VERLAAF) {
                if (VerlaafFlora.clearing(t, x, z, new Column())) continue;
            }
            if (c.sea || c.river || c.lake || c.beach || c.hasWater() || c.flat > 0.02
                    || !(grass || mangroveMud || alpineStone || sand)) continue;
            Kind kind = sand ? Kind.PALM : kind(c.biomeClass, h);
            if (region.equals("veroogh") && kind == Kind.SPRUCE) kind = Kind.NORTH_PINE;
            if (region.equals("jord") && (kind == Kind.OAK || kind == Kind.DARK_OAK)) kind = Kind.JORD_OAK;
            if (c.biomeClass == VerdenTerrain.FOREST_VERLAAF && ((h >>> 40) & 3) == 0) kind = Kind.DRUID;
            grow(kind, x, c.surface + 1, z, mix(cx, cz, 2), minX, minZ, maxX, maxZ, out);
        }
    }

    /** Capital cuja paisagem tem árvore própria, num raio de 1200 blocos. */
    private static String region(VerdenTerrain t, int x, int z) {
        for (String id : new String[] {"flerin", "veroogh", "jord"}) {
            Location at = t.byId.get(id);
            if (at != null && Math.abs(x - at.x) < 1200 && Math.abs(z - at.z) < 1200) return id;
        }
        return "";
    }

    private static void put(Sink o, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x < minX || x > maxX || z < minZ || z > maxZ || y >= VerdenTerrain.MAX_Y) return;
        o.set(x, y, z, id);
    }

    private static void grow(Kind k, int x, int y, int z, long r, int minX, int minZ, int maxX, int maxZ, Sink o) {
        int rv = (int) ((r >>> 4) & 0xFF);
        String log, leaf; int h;
        switch (k) {
            case BIRCH: log = "minecraft:birch_log"; leaf = "minecraft:birch_leaves"; h = 5 + rv % 3; break;
            case DARK_OAK: log = "minecraft:dark_oak_log"; leaf = "minecraft:dark_oak_leaves"; h = 5 + rv % 3; break;
            case SPRUCE: log = "minecraft:spruce_log"; leaf = "minecraft:spruce_leaves"; h = 7 + rv % 5; break;
            case JUNGLE: log = "minecraft:jungle_log"; leaf = "minecraft:jungle_leaves"; h = 8 + rv % 7; break;
            case MANGROVE: log = "minecraft:mangrove_log"; leaf = "minecraft:mangrove_leaves"; h = 6 + rv % 4; break;
            case CHERRY: log = "minecraft:cherry_log"; leaf = "minecraft:cherry_leaves"; h = 6 + rv % 4; break;
            case PALM: log = "minecraft:stripped_jungle_log"; leaf = "minecraft:jungle_leaves"; h = 6 + rv % 4; break;
            case NORTH_PINE: log = "minecraft:spruce_log"; leaf = "minecraft:spruce_leaves"; h = 9 + rv % 4; break;
            case JORD_OAK: log = "minecraft:dark_oak_log"; leaf = "minecraft:dark_oak_leaves"; h = 6 + rv % 3; break;
            case DRUID: log = "minecraft:oak_wood"; leaf = "minecraft:azalea_leaves"; h = 8 + rv % 3; break;
            case AZALEA: log = "minecraft:oak_log"; leaf = "minecraft:flowering_azalea_leaves"; h = 5 + rv % 3; break;
            default: log = "minecraft:oak_log"; leaf = "minecraft:oak_leaves"; h = 4 + rv % 3; break;
        }
        if (k == Kind.PALM) {
            // Tronco curvado e copa de folhas longas que caem nas pontas.
            int lean = (rv & 1) == 0 ? 1 : -1;
            for (int dy = 0; dy < h; dy++) put(o, x + (dy > h / 2 ? lean : 0), y + dy, z, log, minX, minZ, maxX, maxZ);
            put(o, x, y + h / 2 + 1, z, log, minX, minZ, maxX, maxZ);
            int tx = x + lean, top = y + h;
            put(o, tx, top, z, leaf, minX, minZ, maxX, maxZ);
            put(o, tx, top + 1, z, leaf, minX, minZ, maxX, maxZ);
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
                for (int i = 1; i <= 2; i++) {
                    put(o, tx + d[0] * i, top - (i == 2 ? 0 : -0), z + d[1] * i, leaf, minX, minZ, maxX, maxZ);
                    if (i == 2) put(o, tx + d[0] * 2, top - 1, z + d[1] * 2, leaf, minX, minZ, maxX, maxZ);
                }
            return;
        }
        for (int dy = 0; dy < h; dy++) put(o, x, y + dy, z, log, minX, minZ, maxX, maxZ);
        if (k == Kind.DRUID) {
            // Raízes expostas, copa larga e cortinas de cipó com brotos floridos.
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) put(o, x + d[0], y, z + d[1], log, minX, minZ, maxX, maxZ);
            put(o, x + 1, y + h - 3, z, log, minX, minZ, maxX, maxZ);
            put(o, x - 1, y + h - 2, z, log, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 1, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h, z, 3, true, "minecraft:flowering_azalea_leaves", minX, minZ, maxX, maxZ);
            disc(o, x, y + h + 1, z, 2, true, leaf, minX, minZ, maxX, maxZ);
            for (int[] d : new int[][] {{3, 1}, {-3, -1}, {1, -3}, {-1, 3}})
                for (int i = 2; i <= 2 + (rv + d[0] + d[1] & 3); i++)
                    put(o, x + d[0], y + h - i, z + d[1], leaf, minX, minZ, maxX, maxZ);
            return;
        }
        if (k == Kind.NORTH_PINE) {
            // Pinheiro alto em andares, com neve sobre cada um.
            for (int ly = y + 3, width = 3; ly <= y + h; ly += 2, width = Math.max(1, width - (rv + ly & 1))) {
                disc(o, x, ly, z, width, true, leaf, minX, minZ, maxX, maxZ);
                for (int[] d : new int[][] {{width, 0}, {-width, 0}, {0, width}, {0, -width}})
                    put(o, x + d[0], ly + 1, z + d[1], "minecraft:snow", minX, minZ, maxX, maxZ);
            }
            put(o, x, y + h, z, leaf, minX, minZ, maxX, maxZ);
            put(o, x, y + h + 1, z, leaf, minX, minZ, maxX, maxZ);
            put(o, x, y + h + 2, z, "minecraft:snow", minX, minZ, maxX, maxZ);
            return;
        }
        if (k == Kind.JORD_OAK) {
            // Galhos retorcidos e copa rala e escura.
            int[][] arms = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int a = 0; a < 3; a++) {
                int[] d = arms[(rv + a) % 4];
                int by = y + h - 3 + a;
                put(o, x + d[0], by, z + d[1], log, minX, minZ, maxX, maxZ);
                put(o, x + d[0] * 2, by + 1, z + d[1] * 2, log, minX, minZ, maxX, maxZ);
                disc(o, x + d[0] * 2, by + 2, z + d[1] * 2, 1, true, leaf, minX, minZ, maxX, maxZ);
                put(o, x + d[0] * 2, by + 3, z + d[1] * 2, leaf, minX, minZ, maxX, maxZ);
            }
            disc(o, x, y + h, z, 1, false, leaf, minX, minZ, maxX, maxZ);
            return;
        }
        if (k == Kind.SPRUCE) {
            // cone: raio 0 no topo, crescendo para baixo (1,2,1,2,3...)
            int[] rad = {0, 1, 1, 2, 2, 3, 2, 3, 3, 3, 3, 3};
            for (int i = 0; i <= h - 2; i++) {
                int rr = Math.min(rad[Math.min(i, rad.length - 1)], 3), ly = y + h - i;
                disc(o, x, ly, z, rr, false, leaf, minX, minZ, maxX, maxZ);
            }
            put(o, x, y + h, z, leaf, minX, minZ, maxX, maxZ);
        } else if (k == Kind.DARK_OAK) {
            disc(o, x, y + h - 3, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 2, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 1, z, 2, false, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h, z, 1, true, leaf, minX, minZ, maxX, maxZ);
        } else if (k == Kind.MANGROVE) {
            disc(o, x, y + h - 2, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 1, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h, z, 2, false, leaf, minX, minZ, maxX, maxZ);
            // Raízes aéreas características do manguezal.
            for (int side = -1; side <= 1; side += 2) for (int drop = 1; drop <= 3; drop++) {
                put(o, x + side * 2, y + Math.max(0, 3 - drop), z, "minecraft:mangrove_roots", minX, minZ, maxX, maxZ);
                put(o, x, y + Math.max(0, 3 - drop), z + side * 2, "minecraft:mangrove_roots", minX, minZ, maxX, maxZ);
            }
        } else if (k == Kind.JUNGLE) {
            disc(o, x, y + h - 2, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 1, z, 3, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h, z, 2, false, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h + 1, z, 1, true, leaf, minX, minZ, maxX, maxZ);
        } else { // carvalho / bétula
            disc(o, x, y + h - 2, z, 2, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h - 1, z, 2, true, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h, z, 1, false, leaf, minX, minZ, maxX, maxZ);
            disc(o, x, y + h + 1, z, 1, true, leaf, minX, minZ, maxX, maxZ);
        }
    }

    /** Quadrado de lado 2r+1; cut=true tira os cantos (copa arredondada). */
    private static void disc(Sink o, int x, int y, int z, int r, boolean cut, String id, int minX, int minZ, int maxX, int maxZ) {
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (cut && r > 0 && Math.abs(dx) == r && Math.abs(dz) == r) continue;
            put(o, x + dx, y, z + dz, id, minX, minZ, maxX, maxZ);
        }
    }
}
