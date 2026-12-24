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
        // Três bairros residenciais compactos conectados às vias principais.
        residentialQuarter(t, city.x - 160, city.z + 92, 11, minX, minZ, maxX, maxZ, out);
        residentialQuarter(t, city.x + 132, city.z - 72, 29, minX, minZ, maxX, maxZ, out);
        residentialQuarter(t, city.x + 80, city.z + 180, 47, minX, minZ, maxX, maxZ, out);
        road(t, city.x - 105, city.z + 92, city.x - 105, city.z + 45, 3, minX, minZ, maxX, maxZ, out);
        road(t, city.x + 132, city.z - 106, city.x - 5, city.z - 106, 3, minX, minZ, maxX, maxZ, out);
        road(t, city.x + 80, city.z + 214, city.x - 5, city.z + 214, 3, minX, minZ, maxX, maxZ, out);
        academy(t, city.x - 70, city.z + 42, minX, minZ, maxX, maxZ, out);
        infirmary(t, city.x + 82, city.z + 42, minX, minZ, maxX, maxZ, out);
        mountainTavern(t, city.x + 15, city.z + 95, minX, minZ, maxX, maxZ, out);
        road(t, city.x + 15, city.z + 108, city.x + 15, city.z + 53, 2, minX, minZ, maxX, maxZ, out);
        peaceHouse(t, city.x + 238, city.z - 178, minX, minZ, maxX, maxZ, out);

        smallTemple(t, city.x - 175, city.z - 110, minX, minZ, maxX, maxZ, out);
        smallTemple(t, city.x + 15, city.z - 178, minX, minZ, maxX, maxZ, out);
        smallTemple(t, city.x + 172, city.z + 130, minX, minZ, maxX, maxZ, out);

        tents(t, city.x - 175, city.z - 110, minX, minZ, maxX, maxZ, out);
        tents(t, city.x + 15, city.z - 178, minX, minZ, maxX, maxZ, out);
        tents(t, city.x + 172, city.z + 130, minX, minZ, maxX, maxZ, out);
        cherryGroves(t, city.x - 175, city.z - 110, minX, minZ, maxX, maxZ, out);
        cherryGroves(t, city.x + 15, city.z - 178, minX, minZ, maxX, maxZ, out);
        cherryGroves(t, city.x + 172, city.z + 130, minX, minZ, maxX, maxZ, out);
    }

    /** Quarteirão doméstico compacto, com variação de fachadas e interiores mobiliados. */
    private static void residentialQuarter(VerdenTerrain t, int cx, int cz, int seed,
                                           int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int gx = -2; gx <= 2; gx++) for (int gz = -1; gz <= 1; gz++) {
            int hash = mix(gx * 73 + seed, gz * 97 - seed);
            if (Math.floorMod(hash, 9) == 0) continue;
            int x = cx + gx * 22 + Math.floorMod(hash >>> 5, 5) - 2;
            int z = cz + gz * 22 + Math.floorMod(hash >>> 11, 5) - 2;
            int w = 9 + Math.floorMod(hash >>> 17, 3) * 2;
            int d = 9 + Math.floorMod(hash >>> 23, 3) * 2;
            house(t, x, z, w, d, hash, minX, minZ, maxX, maxZ, out);
        }
        // Vielas estreitas entre os lotes; os caminhos não atravessam as casas.
        for (int gx = -2; gx < 2; gx++)
            road(t, cx + gx * 22 + 11, cz - 34, cx + gx * 22 + 11, cz + 34, 2,
                    minX, minZ, maxX, maxZ, out);
        for (int gz = -1; gz < 1; gz++)
            road(t, cx - 56, cz + gz * 22 + 11, cx + 56, cz + gz * 22 + 11, 2,
                    minX, minZ, maxX, maxZ, out);
        for (int gx = -2; gx < 2; gx++) for (int gz = -1; gz < 1; gz++)
            if (Math.floorMod(gx + gz, 2) == 0)
                streetLamp(t, cx + gx * 22 + 11, cz + gz * 22 + 11,
                        minX, minZ, maxX, maxZ, out);
    }

    private static void house(VerdenTerrain t, int cx, int cz, int w, int d, int hash,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.river || c.lake || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String wall = Math.floorMod(hash, 3) == 0 ? "minecraft:stone_bricks"
                : Math.floorMod(hash, 3) == 1 ? "minecraft:polished_andesite" : "minecraft:spruce_planks";
        String floor = Math.floorMod(hash >>> 4, 2) == 0 ? "minecraft:spruce_planks" : "minecraft:dark_oak_planks";
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, floor, minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= 4; y++) {
                    boolean door = z == z1 && x == cx && y <= 2;
                    boolean window = y >= 2 && y <= 3
                            && ((z == z0 || z == z1) && Math.abs(x - cx) == 2
                            || (x == x0 || x == x1) && Math.abs(z - cz) == 2);
                    if (!door) put(out, x, base + y, z,
                            window ? "minecraft:light_blue_stained_glass_pane" : wall,
                            minX, minZ, maxX, maxZ);
                }
            }
        // Telhado inclinado de madeira escura, com frontões fechados e chaminé.
        int rx0 = x0 - 1, rx1 = x1 + 1, rz0 = z0 - 1, rz1 = z1 + 1;
        int half = (rx1 - rx0) / 2;
        for (int dx = -half; dx <= half; dx++) {
            int x = cx + dx, rise = (half - Math.abs(dx) + 1) / 2;
            int roofY = base + 5 + rise;
            String stair = dx < 0 ? "minecraft:spruce_stairs[facing=west]"
                    : dx > 0 ? "minecraft:spruce_stairs[facing=east]" : "minecraft:spruce_planks";
            for (int z = rz0; z <= rz1; z++) put(out, x, roofY, z, stair, minX, minZ, maxX, maxZ);
            int gable = Math.max(0, half - Math.abs(dx)) / 2;
            for (int dy = 0; dy < gable; dy++) {
                put(out, x, base + 5 + dy, rz0, wall, minX, minZ, maxX, maxZ);
                put(out, x, base + 5 + dy, rz1, wall, minX, minZ, maxX, maxZ);
            }
        }
        for (int z = rz0; z <= rz1; z++)
            put(out, cx, base + 5 + (half + 1) / 2, z, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, z1, "minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, z1, "minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-w / 4, w / 4}) {
            put(out, cx + dx, base + 1, z1 + 1, "minecraft:spruce_slab[type=bottom]", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, z1 + 1, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
        }
        int chimneyX = x0 + 1, chimneyZ = z0 + 1;
        for (int y = base + 4; y <= base + 7; y++)
            put(out, chimneyX, y, chimneyZ, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        put(out, chimneyX, base + 8, chimneyZ, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        // Limpa o volume interno para que folhas e plantas geradas antes da casa
        // não ocupem quartos nem impeçam a colocação do mobiliário.
        for (int x = x0 + 1; x < x1; x++)
            for (int z = z0 + 1; z < z1; z++)
                for (int y = base + 1; y <= base + 4; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        put(out, cx, base + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        SettlementInteriorStructures.furnishHome(t, cx, cz, w, d, hash, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        road(t, cx - 250, cz + 45, cx + 220, cz + 45, 4, minX, minZ, maxX, maxZ, out);
        road(t, cx - 5, cz - 245, cx - 5, cz + 245, 4, minX, minZ, maxX, maxZ, out);
        road(t, cx - 175, cz - 110, cx + 15, cz - 178, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx + 15, cz - 178, cx + 172, cz + 130, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx + 82, cz + 42, cx + 238, cz - 178, 3, minX, minZ, maxX, maxZ, out);
        // Lanternas de pedra aquecem as duas artérias sem transformar a cidade
        // inteira em um corredor excessivamente iluminado.
        for (int x = cx - 210; x <= cx + 210; x += 42)
            streetLamp(t, x, cz + 53, minX, minZ, maxX, maxZ, out);
        for (int z = cz - 210; z <= cz + 210; z += 42)
            streetLamp(t, cx + 4, z, minX, minZ, maxX, maxZ, out);
    }

    private static void streetLamp(VerdenTerrain t, int x, int z, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater() || c.river || c.lake) return;
        for (int dy = 1; dy <= 3; dy++)
            put(out, x, c.surface + dy, z, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        put(out, x, c.surface + 4, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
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

    /** Pequenos bosques ornamentais de cerejeiras vanilla, em grupos orgânicos junto aos templos. */
    private static void cherryGroves(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                     int maxX, int maxZ, Trees.Sink out) {
        for (int gx = -1; gx <= 1; gx++) for (int gz = -1; gz <= 1; gz++) {
            int h = mix(gx * 71 + 5, gz * 97 - 9);
            if (Math.floorMod(h, 4) == 0) continue;
            int x = cx + gx * 22 + Math.floorMod(h >>> 6, 9) - 4;
            int z = cz + gz * 22 + Math.floorMod(h >>> 12, 9) - 4;
            if (Math.hypot(x - cx, z - cz) < 25) continue;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater() || c.river || c.lake) continue;
            int base = c.surface + 1;
            int height = 5 + Math.floorMod(h >>> 18, 3);
            // Tronco principal e três galhos curtos; a copa é irregular, não um cubo.
            for (int y = 0; y < height; y++)
                put(out, x, base + y, z, "minecraft:cherry_log", minX, minZ, maxX, maxZ);
            put(out, x + 1, base + height - 2, z, "minecraft:cherry_log[axis=x]", minX, minZ, maxX, maxZ);
            put(out, x - 1, base + height - 1, z + 1, "minecraft:cherry_log[axis=x]", minX, minZ, maxX, maxZ);
            put(out, x, base + height - 1, z - 1, "minecraft:cherry_log[axis=z]", minX, minZ, maxX, maxZ);
            for (int layer = -1; layer <= 2; layer++) {
                int radius = layer <= 0 ? 3 : layer == 1 ? 2 : 1;
                int y = base + height - 2 + layer;
                for (int dx = -radius; dx <= radius; dx++)
                    for (int dz = -radius; dz <= radius; dz++) {
                        int distance = dx * dx + dz * dz;
                        if (distance > radius * radius + 1) continue;
                        if (Math.abs(dx) == radius && Math.abs(dz) == radius
                                && Math.floorMod(h + dx * 13 + dz * 17 + layer, 3) == 0) continue;
                        put(out, x + dx, y, z + dz, "minecraft:cherry_leaves", minX, minZ, maxX, maxZ);
                    }
            }
            // Pétalas só aparecem em solo compatível, sem flutuar sobre pedra ou gelo.
            Column petalGround = new Column();
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                int patch = mix(x + dx * 11, z + dz * 7 + h);
                if (Math.floorMod(patch, 7) != 0) continue;
                t.sample(x + dx, z + dz, petalGround);
                String top = petalGround.topBlock;
                if ("minecraft:grass_block".equals(top) || "minecraft:coarse_dirt".equals(top)
                        || "minecraft:podzol".equals(top) || "minecraft:dirt".equals(top))
                    put(out, x + dx, petalGround.surface + 1, z + dz,
                            "minecraft:pink_petals", minX, minZ, maxX, maxZ);
            }
        }
    }

    /** Taverna de montanha: salão aquecido, balcão, cozinha e mobiliário de mods. */
    private static void mountainTavern(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                       int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 24, 18, 8, "minecraft:stone_bricks", "minecraft:spruce_planks",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        put(out, cx, base + 1, cz + 2, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 2, base + 1, cz + 2, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 1, cz + 2, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 1, cz - 4, "minecraft:smoker", minX, minZ, maxX, maxZ);
        put(out, cx - 6, base + 1, cz - 4, "minecraft:campfire", minX, minZ, maxX, maxZ);
        put(out, cx + 8, base + 1, cz - 4, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 6, base + 1, cz - 4, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx + 8, base + 1, cz + 4, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 1, cz + 4, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        // Chaminé exterior ligada à cozinha.
        for (int y = base + 5; y <= base + 10; y++)
            put(out, cx - 9, y, cz - 5, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        put(out, cx - 9, base + 11, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        streetLamp(t, cx + 15, cz + 13, minX, minZ, maxX, maxZ, out);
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
                    boolean door = z == z1 && x == cx && y <= 2;
                    boolean window = y >= 3 && y <= height - 2
                            && ((z == z0 || z == z1) && Math.abs(x - cx) <= 1);
                    if (!door) put(out, x, base + y, z, window ? "minecraft:glass_pane"
                            : y == height ? detail : wall, minX, minZ, maxX, maxZ);
                }
            }
        // Limpa o interior antes de mobiliar; folhas e plantas não podem ficar nos cômodos.
        for (int x = x0 + 1; x < x1; x++)
            for (int z = z0 + 1; z < z1; z++)
                for (int y = base + 1; y < base + height; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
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
        put(out, cx, base + 1, z1, "minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, z1, "minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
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
