package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Primeira composição de Montainezz baseada no Prelúdio e Agouro:
 * cidade fria nas montanhas, ruas de pedra, pequenos templos com tendas,
 * ipês rosas, druidas e monges, Academia, Salão da Alvorada e Casa da Paz.
 * A posição exata de cada conjunto é adaptação de gameplay.
 */
public final class MontainezzStructures {
    private static final int HALF = 300;

    private MontainezzStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("montainezz");
        if (city == null || maxX < city.x - HALF - 10 || minX > city.x + HALF + 10
                || maxZ < city.z - HALF - 10 || minZ > city.z + HALF + 10) return;

        streets(t, city.x, city.z, minX, minZ, maxX, maxZ, out);
        academy(t, city.x - 70, city.z + 42, minX, minZ, maxX, maxZ, out);
        infirmary(t, city.x + 82, city.z + 42, minX, minZ, maxX, maxZ, out);
        peaceHouse(t, city.x + 238, city.z - 178, minX, minZ, maxX, maxZ, out);
        scriptorium(t, city.x - 210, city.z + 160, minX, minZ, maxX, maxZ, out);

        smallTemple(t, city.x - 175, city.z - 110, minX, minZ, maxX, maxZ, out);
        smallTemple(t, city.x + 15, city.z - 178, minX, minZ, maxX, maxZ, out);
        smallTemple(t, city.x + 172, city.z + 130, minX, minZ, maxX, maxZ, out);

        tents(t, city.x - 175, city.z - 110, minX, minZ, maxX, maxZ, out);
        tents(t, city.x + 15, city.z - 178, minX, minZ, maxX, maxZ, out);
        tents(t, city.x + 172, city.z + 130, minX, minZ, maxX, maxZ, out);
        cherryGroves(t, city.x, city.z, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        road(t, cx - 250, cz + 45, cx + 220, cz + 45, 4, minX, minZ, maxX, maxZ, out);
        road(t, cx - 5, cz - 245, cx - 5, cz + 245, 4, minX, minZ, maxX, maxZ, out);
        road(t, cx - 175, cz - 110, cx + 15, cz - 178, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx + 15, cz - 178, cx + 172, cz + 130, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx + 82, cz + 42, cx + 238, cz - 178, 3, minX, minZ, maxX, maxZ, out);
    }

    private static void road(VerdenTerrain t, int x1, int z1, int x2, int z2, int width,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
        int dx = Integer.compare(x2, x1), dz = Integer.compare(z2, z1);
        int nx = -dz, nz = dx;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / Math.max(1, steps);
            int z = z1 + (z2 - z1) * i / Math.max(1, steps);
            for (int side = -width / 2; side <= width / 2; side++) {
                int px = x + nx * side, pz = z + nz * side;
                Column c = t.sample(px, pz);
                if (!c.sea && !c.hasWater())
                    put(out, px, c.surface, pz,
                            Math.floorMod(px + pz, 9) == 0 ? "minecraft:polished_andesite" : "minecraft:stone_bricks",
                            minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void academy(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 58, 38, 11, "minecraft:stone_bricks", "minecraft:polished_andesite",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        // Pórtico de entrada e alas altas da Academia de Discípulos do Norte.
        for (int x : new int[]{cx - 20, cx - 7, cx + 7, cx + 20}) {
            for (int y = 1; y <= 13; y++)
                put(out, x, base + y, cz + 20, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
            put(out, x, base + 14, cz + 20, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        }
        for (int x = cx - 22; x <= cx + 22; x++)
            put(out, x, base + 14, cz + 20, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-23, 23}) {
            for (int y = 1; y <= 16; y++)
                put(out, cx + dx, base + y, cz - 12, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 17, cz - 12, "minecraft:chiseled_stone_bricks", minX, minZ, maxX, maxZ);
        }
    }

    private static void infirmary(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                  int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 30, 22, 7, "minecraft:calcite", "minecraft:polished_diorite",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        // Janelas altas de vidro azulado deixam as lamparinas de cristal visíveis do exterior.
        for (int x : new int[]{cx - 10, cx, cx + 10}) {
            for (int y = 3; y <= 6; y++)
                put(out, x, base + y, cz + 12, "minecraft:light_blue_stained_glass_pane", minX, minZ, maxX, maxZ);
            put(out, x, base + 7, cz + 12, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);
        }
        // Entrada discreta, com pequena escadaria e luz suave na fachada.
        for (int step = 1; step <= 3; step++)
            for (int dx = -2; dx <= 2; dx++) {
                int sx = cx + dx, sz = cz + 12 + step;
                Column ground = t.sample(sx, sz);
                if (!ground.sea && !ground.hasWater())
                    put(out, sx, ground.surface, sz, "minecraft:stone_brick_stairs[facing=south]", minX, minZ, maxX, maxZ);
            }
        for (int x : new int[]{cx - 8, cx + 8})
            for (int z : new int[]{cz - 5, cz + 5})
                put(out, x, base + 1, z, "minecraft:white_bed", minX, minZ, maxX, maxZ);
    }

    private static void peaceHouse(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        // Terraço elevado acompanha a encosta e separa a Casa da Paz do núcleo urbano.
        for (int dx = -24; dx <= 24; dx++) for (int dz = -18; dz <= 18; dz++)
            put(out, cx + dx, base - 1, cz + dz, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
        building(t, cx, cz, 34, 26, 9, "minecraft:stone_bricks", "minecraft:polished_andesite",
                minX, minZ, maxX, maxZ, out);
        for (int dx : new int[]{-17, 17}) for (int dz : new int[]{-13, 13})
            for (int y = 1; y <= 11; y++)
                put(out, cx + dx, base + y, cz + dz, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        // Escadaria de pedra conduz ao terraço elevado da Casa da Paz.
        for (int step = 1; step <= 8; step++) {
            int half = Math.max(2, 8 - step / 2);
            for (int dx = -half; dx <= half; dx++) {
                int sx = cx + dx, sz = cz + 14 + step;
                Column ground = t.sample(sx, sz);
                if (!ground.sea && !ground.hasWater())
                    put(out, sx, ground.surface, sz, "minecraft:stone_brick_stairs[facing=south]", minX, minZ, maxX, maxZ);
            }
        }
        for (int x = cx - 10; x <= cx + 10; x++)
            put(out, x, base + 10, cz - 14, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
    }


    /** Arquivo e scriptorium da Academia: leitura, cópia de mapas e estudo em grupo. */
    private static void scriptorium(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        Column ground = t.sample(cx, cz);
        if (ground.sea || ground.hasWater()) return;
        building(t, cx, cz, 38, 28, 9, "minecraft:spruce_planks", "minecraft:chiseled_stone_bricks",
                minX, minZ, maxX, maxZ, out);
        int base = ground.surface + 1;
        // Volume interno livre para circulação e para o mobiliário do arquivo.
        for (int x = Math.max(minX, cx - 17); x <= Math.min(maxX, cx + 17); x++)
            for (int z = Math.max(minZ, cz - 12); z <= Math.min(maxZ, cz + 12); z++) {
                Column inside = t.sample(x, z);
                if (inside.sea || inside.hasWater()) continue;
                for (int y = base + 1; y <= base + 8; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        // Estantes contínuas nas paredes laterais e ao fundo.
        for (int x = cx - 15; x <= cx + 15; x += 3) {
            put(out, x, base + 1, cz - 10, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
            put(out, x, base + 2, cz - 10, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        }
        for (int z = cz - 7; z <= cz + 7; z += 3) {
            put(out, cx - 15, base + 1, z, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
            put(out, cx + 15, base + 1, z, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        }
        // Mesas de leitura em duas fileiras, com cadeiras e luminárias próprias.
        for (int z of new int[]{cz - 3, cz + 5}) {
            for (int x of new int[]{cx - 8, cx, cx + 8}) {
                put(out, x, base + 1, z, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
                put(out, x, base + 1, z + 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
                put(out, x, base + 4, z, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
            }
        }
        // Mesa cartográfica central e púlpitos para consulta de volumes.
        put(out, cx, base + 1, cz + 1, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
        put(out, cx - 4, base + 1, cz + 1, "minecraft:lectern", minX, minZ, maxX, maxZ);
        put(out, cx + 4, base + 1, cz + 1, "minecraft:lectern", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz - 7, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 2, base + 1, cz - 7, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 1, cz - 7, "minecraft:barrel", minX, minZ, maxX, maxZ);
        // Fachada com escadaria larga e dois pilares de pedra clara.
        for (int dx of new int[]{-12, 12}) {
            for (int y = 1; y <= 10; y++)
                put(out, cx + dx, base + y, cz + 15, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 11, cz + 15, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);
        }
        for (int step = 1; step <= 4; step++)
            for (int dx = -4; dx <= 4; dx++) {
                int sx = cx + dx, sz = cz + 14 + step;
                Column stair = t.sample(sx, sz);
                if (!stair.sea && !stair.hasWater())
                    put(out, sx, stair.surface, sz, "minecraft:stone_brick_stairs[facing=south]",
                            minX, minZ, maxX, maxZ);
            }
        for (int dx : new int[]{-17, 17})
            for (int dz : new int[]{-11, 11})
                put(out, cx + dx, base + 10, cz + dz, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void smallTemple(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 19, 15, 6, "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int x : new int[]{cx - 7, cx - 2, cx + 3, cx + 8})
            for (int y = 1; y <= 7; y++)
                put(out, x, base + y, cz + 8, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
        for (int x = cx - 9; x <= cx + 9; x++)
            put(out, x, base + 8, cz + 8, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-5, 5})
            put(out, cx + dx, base + 7, cz - 8, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void tents(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        for (int i = 0; i < 4; i++) {
            int tx = cx + (i % 2 == 0 ? -28 : 28);
            int tz = cz + (i < 2 ? -20 : 20);
            Column c = t.sample(tx, tz);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
                int rise = Math.max(0, 3 - Math.abs(dx) / 2 - Math.abs(dz) / 3);
                if (rise > 0)
                    put(out, tx + dx, base + rise, tz + dz,
                            (i % 2 == 0) ? "minecraft:white_wool" : "minecraft:light_gray_wool",
                            minX, minZ, maxX, maxZ);
            }
            for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-3, 3})
                for (int y = 1; y <= 3; y++)
                    put(out, tx + dx, base + y, tz + dz, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
            put(out, tx, base + 1, tz, "minecraft:campfire[lit=false]", minX, minZ, maxX, maxZ);
        }
    }

    private static void cherryGroves(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                     int maxX, int maxZ, Trees.Sink out) {
        for (int gx = -3; gx <= 3; gx++) for (int gz = -3; gz <= 3; gz++) {
            int h = mix(gx * 71 + 5, gz * 97 - 9);
            if (Math.floorMod(h, 4) == 0) continue;
            int x = cx + gx * 72 + Math.floorMod(h >>> 6, 23) - 11;
            int z = cz + gz * 72 + Math.floorMod(h >>> 12, 23) - 11;
            if (Math.abs(x - cx) < 65 && Math.abs(z - cz) < 60) continue;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            int height = 5 + Math.floorMod(h >>> 18, 3);
            for (int y = 0; y < height; y++)
                put(out, x, base + y, z, "minecraft:cherry_log", minX, minZ, maxX, maxZ);
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++)
                for (int dy = -1; dy <= 2; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) > 5 || (Math.abs(dx) == 3 && Math.abs(dz) == 3)) continue;
                    put(out, x + dx, base + height - 1 + dy, z + dz,
                            "minecraft:cherry_leaves", minX, minZ, maxX, maxZ);
                }
        }
    }

    private static void building(VerdenTerrain t, int cx, int cz, int w, int d, int height,
                                 String wall, String detail, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean window = y >= 3 && y <= height - 2
                            && ((z == z0 || z == z1) && Math.abs(x - cx) <= 1);
                    put(out, x, base + y, z, window ? "minecraft:glass_pane"
                            : y == height ? detail : wall, minX, minZ, maxX, maxZ);
                }
            }
        // Telhado em níveis, com beiral e coroamento: evita a cobertura plana de escadas
        // que deixava todos os edifícios com a mesma silhueta quadrada.
        int roofX0 = x0 - 1, roofX1 = x1 + 1, roofZ0 = z0 - 1, roofZ1 = z1 + 1;
        for (int x = roofX0; x <= roofX1; x++) for (int z = roofZ0; z <= roofZ1; z++) {
            int rise = Math.min(4, Math.min(Math.min(x - roofX0, roofX1 - x),
                    Math.min(z - roofZ0, roofZ1 - z)));
            put(out, x, base + height + 1 + rise, z,
                    rise == 0 ? "minecraft:stone_brick_stairs" : "minecraft:stone_brick_slab",
                    minX, minZ, maxX, maxZ);
        }
        for (int x : new int[]{cx - 2, cx + 2}) {
            put(out, x, base + height + 5, cz, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
            put(out, x, base + height + 6, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
        // Pórtico e degraus da entrada principal.
        for (int x : new int[]{cx - w / 4, cx + w / 4})
            for (int y = 1; y <= Math.min(height, 7); y++)
                put(out, x, base + y, z1 + 1, detail, minX, minZ, maxX, maxZ);
        for (int step = 1; step <= 3; step++)
            for (int dx = -2; dx <= 2; dx++) {
                int sx = cx + dx, sz = z1 + step;
                Column ground = t.sample(sx, sz);
                if (!ground.sea && !ground.hasWater())
                    put(out, sx, ground.surface, sz, "minecraft:stone_brick_stairs[facing=south]", minX, minZ, maxX, maxZ);
            }
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,w,d,height,minX,minZ,maxX,maxZ,out);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id,
                            int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ)
            out.set(x, y, z, id);
    }

    private static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h ^= h >>> 16;
        h *= 0x45d9f3b;
        return h ^ (h >>> 16);
    }
}
