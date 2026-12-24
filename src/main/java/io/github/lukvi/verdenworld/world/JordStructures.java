package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Primeira composição da capital de Jord baseada em Prelúdio e Agouro:
 * ruas estreitas de pedra escura, edifícios altos e compactos, gárgulas,
 * lamparinas a óleo, forjas, mercados e o Castelo do Crepúsculo gótico.
 * A planta dos bairros e a posição de cada edifício são adaptações de gameplay.
 */
public final class JordStructures {
    private static final int HALF_X = 320, HALF_Z = 300;

    private JordStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("jord");
        if (city == null || maxX < city.x - HALF_X - 12 || minX > city.x + HALF_X + 12
                || maxZ < city.z - HALF_Z - 12 || minZ > city.z + HALF_Z + 12) return;

        castle(t, city.x + 45, city.z - 55, minX, minZ, maxX, maxZ, out);
        streets(t, city.x, city.z, minX, minZ, maxX, maxZ, out);
        market(t, city.x - 145, city.z + 105, minX, minZ, maxX, maxZ, out);
        barracks(t, city.x + 170, city.z + 75, minX, minZ, maxX, maxZ, out);
        for (int gx = -3; gx <= 3; gx++) for (int gz = -3; gz <= 3; gz++) {
            int h = mix(gx * 43 + 3, gz * 61 - 5);
            int x = city.x + gx * 62 + Math.floorMod(h, 15) - 7;
            int z = city.z + gz * 60 + Math.floorMod(h >>> 7, 15) - 7;
            if (Math.abs(x - (city.x + 45)) < 90 && Math.abs(z - (city.z - 55)) < 82) continue;
            if (Math.abs(x - (city.x - 145)) < 42 && Math.abs(z - (city.z + 105)) < 32) continue;
            if (Math.abs(x - (city.x + 170)) < 34 && Math.abs(z - (city.z + 75)) < 26) continue;
            if (Math.abs(x - (city.x - 215)) < 20 && Math.abs(z - (city.z - 105)) < 18) continue;
            if (Math.abs(x - (city.x - 75)) < 20 && Math.abs(z - (city.z + 190)) < 18) continue;
            building(t, x, z, 12 + Math.floorMod(h >>> 13, 6),
                    10 + Math.floorMod(h >>> 19, 6), 10 + Math.floorMod(h >>> 25, 8),
                    h, minX, minZ, maxX, maxZ, out);
        }
        forge(t, city.x - 215, city.z - 105, minX, minZ, maxX, maxZ, out);
        forge(t, city.x - 75, city.z + 190, minX, minZ, maxX, maxZ, out);
        bakery(t, city.x + 235, city.z + 180, minX, minZ, maxX, maxZ, out);
        clothier(t, city.x - 235, city.z + 185, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        // Ruas principais ainda estreitas; vielas sinuosas quebram o traçado regular.
        for (int k = -2; k <= 2; k++) {
            int baseX = cx - 190 + k * 88;
            for (int z = Math.max(minZ, cz - 245); z <= Math.min(maxZ, cz + 245); z++) {
                int segment = Math.floorDiv(z, 16);
                int x = baseX + Math.floorMod(mix(segment, k + 91), 9) - 4;
                lane(t, x, z, minX, minZ, maxX, maxZ, out);
            }
        }
        for (int k = -2; k <= 2; k++) {
            int baseZ = cz - 170 + k * 82;
            for (int x = Math.max(minX, cx - 260); x <= Math.min(maxX, cx + 260); x++) {
                int segment = Math.floorDiv(x, 17);
                int z = baseZ + Math.floorMod(mix(segment, k + 137), 9) - 4;
                lane(t, x, z, minX, minZ, maxX, maxZ, out);
            }
        }
        // Lamparinas de luz amarelada ao longo dos cruzamentos e becos.
        for (int x = cx - 220; x <= cx + 220; x += 55)
            for (int z = cz - 210; z <= cz + 210; z += 62)
                lamp(t, x + Math.floorMod(mix(x, z), 7) - 3, z, minX, minZ, maxX, maxZ, out);
    }

    private static void lane(VerdenTerrain t, int x, int z, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int h = mix(x, z);
        String block = Math.floorMod(h, 13) == 0 ? "minecraft:mossy_cobblestone"
                : Math.floorMod(h, 17) == 0 ? "minecraft:stone_bricks" : "minecraft:cobblestone";
        put(out, x, c.surface, z, block, minX, minZ, maxX, maxZ);
    }

    private static void lamp(VerdenTerrain t, int x, int z, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int y = c.surface + 1;
        put(out, x, y, z, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        put(out, x, y + 1, z, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
        put(out, x, y + 2, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
        put(out, x, y + 3, z, "minecraft:chain", minX, minZ, maxX, maxZ);
    }

    private static void building(VerdenTerrain t, int cx, int cz, int w, int d, int height, int hash,
                                 int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String[] walls = {"minecraft:stone_bricks", "minecraft:deepslate_bricks", "minecraft:cobbled_deepslate"};
        String wall = walls[Math.floorMod(hash, walls.length)];
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:polished_deepslate", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean window = y >= 4 && y <= height - 3
                            && ((z == z0 || z == z1) && Math.floorMod(x - x0, 6) >= 2
                            && Math.floorMod(x - x0, 6) <= 3);
                    put(out, x, base + y, z, window ? "minecraft:gray_stained_glass_pane" : wall,
                            minX, minZ, maxX, maxZ);
                }
                int roofRise = Math.min(5, Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z)));
                put(out, x, base + height + 1 + roofRise, z, "minecraft:deepslate_tiles",
                        minX, minZ, maxX, maxZ);
            }
        // Telhados pontiagudos e gárgulas simplificadas nos cantos.
        for (int dx : new int[]{-w / 2 + 1, w / 2 - 1})
            for (int dz : new int[]{-d / 2 + 1, d / 2 - 1}) {
                put(out, cx + dx, base + height + 2, cz + dz, "minecraft:cobbled_deepslate_wall", minX, minZ, maxX, maxZ);
                put(out, cx + dx, base + height + 3, cz + dz, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
            }
        for (int dx : new int[]{-w / 2 + 2, w / 2 - 2})
            put(out, cx + dx, base + 2, z1 + 1, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
    
        SettlementInteriorStructures.furnishHome(t,cx,cz,w,d,hash,minX,minZ,maxX,maxZ,out);
    }

    private static void castle(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                               int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, hx = 65, hz = 52;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= 17; y++) {
                    boolean window = y >= 7 && y <= 12 && Math.floorMod(x - cx, 17) >= 6
                            && Math.floorMod(x - cx, 17) <= 10 && (z == cz - hz || z == cz + hz);
                    put(out, x, base + y, z, window ? "minecraft:purple_stained_glass_pane"
                            : y == 17 ? "minecraft:polished_blackstone_brick_slab"
                            : "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                }
            }
        // Quatro torres góticas e uma torre de menagem mais alta.
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1})
            castleTower(t, cx + sx * 56, cz + sz * 43, base, 31, minX, minZ, maxX, maxZ, out);
        castleTower(t, cx, cz - 3, base, 42, minX, minZ, maxX, maxZ, out);
        castleGreatHall(t, cx, cz + 27, base, minX, minZ, maxX, maxZ, out);
        // Pátio e portão de ferro voltados para a cidade.
        for (int x = cx - 15; x <= cx + 15; x++) {
            for (int z = cz + hz + 1; z <= cz + hz + 25; z++) {
                Column floor = t.sample(x, z);
                if (!floor.sea && !floor.hasWater())
                    put(out, x, floor.surface, z, "minecraft:deepslate_bricks", minX, minZ, maxX, maxZ);
            }
        }
        for (int dx : new int[]{-6, 6})
            for (int y = 1; y <= 9; y++)
                put(out, cx + dx, base + y, cz + hz + 1, "minecraft:iron_bars", minX, minZ, maxX, maxZ);
        for (int x = cx - 6; x <= cx + 6; x++)
            put(out, x, base + 10, cz + hz + 1, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
        for (int x = cx - 24; x <= cx + 24; x += 12)
            put(out, x, base + 18, cz + hz - 1, "minecraft:gray_banner", minX, minZ, maxX, maxZ);
    }

    /** Grande salão interno do Castelo do Crepúsculo: piso, paredes, trono, conselho e iluminação. */
    private static void castleGreatHall(VerdenTerrain t, int cx, int cz, int base,
                                        int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int hx = 21, hz = 14;
        for (int x = cx - hx; x <= cx + hx; x++) {
            for (int z = cz - hz; z <= cz + hz; z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= 9; y++) {
                    boolean doorway = z == cz + hz && Math.abs(x - cx) <= 2 && y <= 4;
                    if (doorway) continue;
                    boolean window = y >= 4 && y <= 7 && (x == cx - hx || x == cx + hx)
                            && Math.floorMod(z - cz, 7) >= 2 && Math.floorMod(z - cz, 7) <= 4;
                    put(out, x, base + y, z, window ? "minecraft:purple_stained_glass_pane"
                            : "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                }
            }
        }
        // Cobertura alta e contínua, com vigas aparentes e lanternas pendentes.
        for (int x = cx - hx; x <= cx + hx; x++) for (int z = cz - hz; z <= cz + hz; z++) {
            put(out, x, base + 10, z, "minecraft:polished_blackstone_brick_slab[type=bottom]",
                    minX, minZ, maxX, maxZ);
        }
        for (int x : new int[]{cx - 14, cx - 7, cx, cx + 7, cx + 14}) {
            put(out, x, base + 9, cz, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
        }
        // Estrado e assento do governante na extremidade norte.
        for (int dx = -5; dx <= 5; dx++) for (int dz = -2; dz <= 1; dz++)
            put(out, cx + dx, base + 1, cz - 10 + dz, "minecraft:polished_blackstone",
                    minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz - 10, "minecraft:dark_oak_stairs[facing=south,half=bottom,shape=straight]",
                minX, minZ, maxX, maxZ);
        put(out, cx, base + 3, cz - 11, "minecraft:dark_oak_trapdoor[facing=north,half=bottom,open=false,powered=false,waterlogged=false]",
                minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-3, 3}) {
            put(out, cx + dx, base + 2, cz - 10, "minecraft:polished_blackstone_brick_wall",
                    minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 3, cz - 10, "minecraft:purple_banner",
                    minX, minZ, maxX, maxZ);
        }
        // Mesa de conselho, assentos e mesas laterais.
        for (int z = cz - 3; z <= cz + 4; z += 2) {
            put(out, cx, base + 1, z, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
            put(out, cx - 2, base + 1, z, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
            put(out, cx + 2, base + 1, z, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        }
        for (int x : new int[]{cx - 15, cx + 15}) {
            put(out, x, base + 1, cz - 2, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
            put(out, x, base + 1, cz + 3, "minecraft:chest", minX, minZ, maxX, maxZ);
            put(out, x, base + 5, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        }
        for (int x : new int[]{cx - 10, cx, cx + 10})
            put(out, x, base + 9, cz + 6, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
    }

    private static void castleTower(VerdenTerrain t, int cx, int cz, int base, int height,
                                    int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
            boolean edge = Math.abs(dx) == 9 || Math.abs(dz) == 9;
            for (int y = 0; y <= height; y++) {
                if (edge || y == height) {
                    boolean slit = edge && y >= 8 && y <= height - 4 && (dx == 0 || dz == 0);
                    put(out, cx + dx, base + y, cz + dz,
                            slit ? "minecraft:purple_stained_glass_pane"
                                    : y == height ? "minecraft:polished_blackstone_brick_stairs"
                                    : "minecraft:polished_blackstone_bricks",
                            minX, minZ, maxX, maxZ);
                }
            }
        }
        for (int y = height + 1; y <= height + 5; y++)
            put(out, cx, base + y, cz, y == height + 5 ? "minecraft:gray_banner" : "minecraft:deepslate_brick_wall",
                    minX, minZ, maxX, maxZ);
    }

    private static void market(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                               int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -32; dx <= 32; dx++) for (int dz = -22; dz <= 22; dz++)
            put(out, cx + dx, base, cz + dz, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
        for (int i = -2; i <= 2; i++) {
            int sx = cx + i * 13;
            for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
                put(out, sx + dx, base + 1, cz + dz, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
                put(out, sx + dx, base + 5, cz + dz,
                        i % 2 == 0 ? "minecraft:gray_wool" : "minecraft:black_wool", minX, minZ, maxX, maxZ);
            }
            for (int x : new int[]{sx - 5, sx + 5}) for (int z : new int[]{cz - 4, cz + 4})
                for (int y = 1; y <= 4; y++)
                    put(out, x, base + y, z, "minecraft:dark_oak_fence", minX, minZ, maxX, maxZ);

            // Bancas recebem mobiliário e utensílios distintos; são pontos de
            // comércio cenográficos e interativos, sem fixar mercadorias canônicas.
            switch (i) {
                case -2 -> {
                    put(out, sx - 2, base + 2, cz, "verden_world:wooden_crate", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz, "minecraft:composter", minX, minZ, maxX, maxZ);
                    put(out, sx, base + 2, cz - 2, "minecraft:hay_block", minX, minZ, maxX, maxZ);
                }
                case -1 -> {
                    put(out, sx - 2, base + 2, cz, "minecraft:smoker", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz, "verden_world:wooden_crate", minX, minZ, maxX, maxZ);
                }
                case 0 -> {
                    put(out, sx - 2, base + 2, cz, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
                }
                case 1 -> {
                    put(out, sx - 2, base + 2, cz, "minecraft:loom", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz, "minecraft:barrel", minX, minZ, maxX, maxZ);
                }
                default -> {
                    put(out, sx - 2, base + 2, cz, "minecraft:fletching_table", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz, "minecraft:barrel", minX, minZ, maxX, maxZ);
                }
            }
            put(out, sx, base + 6, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
    }

    private static void barracks(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 44, 30, 9, 91, minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -25; dx <= 25; dx++) for (int dz = -18; dz <= 18; dz++)
            if (Math.abs(dx) == 25 || Math.abs(dz) == 18)
                put(out, cx + dx, base + 1, cz + dz, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        for (int x = cx - 10; x <= cx + 10; x += 10)
            put(out, x, base + 10, cz + 16, "minecraft:gray_banner", minX, minZ, maxX, maxZ);

        // Interior funcional: armazenamento e bancadas de manutenção.
        // A disposição é uma adaptação de gameplay da construção já existente.
        put(out, cx - 13, base + 1, cz - 7, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 13, base + 1, cz - 7, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx - 13, base + 1, cz + 7, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx + 13, base + 1, cz + 7, "minecraft:smithing_table", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz - 8, "minecraft:grindstone", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + 8, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
        put(out, cx, base + 6, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,44,30,3,minX,minZ,maxX,maxZ,out);
    }

    private static void forge(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -8; dx <= 8; dx++) for (int dz = -7; dz <= 7; dz++) {
            boolean edge = Math.abs(dx) == 8 || Math.abs(dz) == 7;
            put(out, cx + dx, base, cz + dz, "minecraft:deepslate_bricks", minX, minZ, maxX, maxZ);
            if (edge) for (int y = 1; y <= 6; y++)
                put(out, cx + dx, base + y, cz + dz, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
        }
        put(out, cx - 3, base + 1, cz, "minecraft:blast_furnace", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz, "minecraft:anvil", minX, minZ, maxX, maxZ);
        put(out, cx + 3, base + 1, cz, "minecraft:smithing_table", minX, minZ, maxX, maxZ);
        // Chaminé aberta com braseiro no topo: a fumaça deve permanecer visível acima das forjas.
        for (int y = 2; y <= 6; y++) {
            put(out, cx + 4, base + y, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
            put(out, cx + 6, base + y, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
            put(out, cx + 5, base + y, cz - 6, "minecraft:bricks", minX, minZ, maxX, maxZ);
            put(out, cx + 5, base + y, cz - 4, "minecraft:bricks", minX, minZ, maxX, maxZ);
        }
        put(out, cx + 5, base + 6, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
        put(out, cx + 5, base + 7, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
    }


    /** Padaria de bairro com balcão de venda, forno, estoque e pequena área de refeições. */
    private static void bakery(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                               int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, hx = 8, hz = 7, height = 7;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = Math.abs(x - cx) == hx || Math.abs(z - cz) == hz;
                put(out, x, base, z, "minecraft:polished_deepslate", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean door = z == cz + hz && Math.abs(x - cx) <= 1 && y <= 3;
                    boolean window = y >= 3 && y <= 5 && ((z == cz - hz || z == cz + hz)
                            && Math.abs(x - cx) >= 3 && Math.abs(x - cx) <= 5);
                    if (!door) put(out, x, base + y, z, window ? "minecraft:gray_stained_glass_pane"
                            : "minecraft:deepslate_bricks", minX, minZ, maxX, maxZ);
                }
                int rise = Math.min(3, Math.min(Math.min(x - (cx - hx), cx + hx - x),
                        Math.min(z - (cz - hz), cz + hz - z)));
                put(out, x, base + height + 1 + rise, z,
                        rise == 3 ? "minecraft:dark_oak_planks" : "minecraft:deepslate_tiles",
                        minX, minZ, maxX, maxZ);
                if (!edge) for (int y = base + 1; y <= base + height; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        // Balcão de atendimento voltado para a entrada, com espaço livre atrás.
        put(out, cx - 3, base + 1, cz + 3, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + 3, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
        put(out, cx + 3, base + 1, cz + 3, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
        // Produção: duas estações de preparo e armazenamento separado dos alimentos.
        put(out, cx - 5, base + 1, cz - 3, "minecraft:smoker[facing=east]", minX, minZ, maxX, maxZ);
        put(out, cx - 3, base + 1, cz - 3, "minecraft:smoker[facing=east]", minX, minZ, maxX, maxZ);
        put(out, cx + 5, base + 1, cz - 3, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, cx + 5, base + 1, cz - 1, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, cx + 3, base + 1, cz - 3, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, cx - 1, base + 1, cz - 2, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
        put(out, cx - 1, base + 1, cz - 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 1, base + 1, cz - 2, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx, base + 5, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        // Chaminé exterior com saída acima da cobertura.
        for (int y = 1; y <= 10; y++)
            put(out, cx - 6, base + y, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
        put(out, cx - 6, base + 11, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-5, 5}) {
            put(out, cx + dx, base + 1, cz + hz + 1, "minecraft:stone_brick_slab[type=top]", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, cz + hz + 1, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 8, cz + hz + 1, "minecraft:dark_oak_sign", minX, minZ, maxX, maxZ);
    }

    /** Alfaiataria com área de costura, exposição e estoque em gavetas e prateleiras. */
    private static void clothier(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, hx = 7, hz = 7, height = 7;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = Math.abs(x - cx) == hx || Math.abs(z - cz) == hz;
                put(out, x, base, z, "minecraft:polished_deepslate", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean door = z == cz + hz && Math.abs(x - cx) <= 1 && y <= 3;
                    boolean window = y >= 3 && y <= 5 && (x == cx - hx || x == cx + hx);
                    if (!door) put(out, x, base + y, z, window ? "minecraft:purple_stained_glass_pane"
                            : "minecraft:cobbled_deepslate", minX, minZ, maxX, maxZ);
                }
                int rise = Math.min(3, Math.min(Math.min(x - (cx - hx), cx + hx - x),
                        Math.min(z - (cz - hz), cz + hz - z)));
                put(out, x, base + height + 1 + rise, z,
                        rise == 3 ? "minecraft:dark_oak_planks" : "minecraft:deepslate_tiles",
                        minX, minZ, maxX, maxZ);
                if (!edge) for (int y = base + 1; y <= base + height; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        // Bancada de trabalho e tear com área de circulação.
        put(out, cx - 4, base + 1, cz - 3, "handcrafted:oak_desk", minX, minZ, maxX, maxZ);
        put(out, cx - 1, base + 1, cz - 3, "minecraft:loom[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx + 3, base + 1, cz - 3, "minecraft:loom[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx + 5, base + 1, cz - 1, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        put(out, cx + 5, base + 1, cz + 1, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        // Exposição na frente e assentos de espera junto à parede.
        put(out, cx - 4, base + 1, cz + 3, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
        put(out, cx + 1, base + 1, cz + 3, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
        put(out, cx - 4, base + 1, cz + 4, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 1, base + 1, cz + 4, "handcrafted:oak_bench", minX, minZ, maxX, maxZ);
        put(out, cx - 5, base + 1, cz - 1, "minecraft:barrel[facing=up,open=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 5, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        // Faixa de tecido colorida sob o beiral marca a loja na rua.
        for (int dx = -5; dx <= 5; dx++)
            put(out, cx + dx, base + 6, cz + hz + 1,
                    Math.floorMod(dx, 2) == 0 ? "minecraft:purple_wool" : "minecraft:gray_wool",
                    minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-6, 6})
            put(out, cx + dx, base + 1, cz + hz + 1, "minecraft:stone_brick_slab[type=top]",
                    minX, minZ, maxX, maxZ);
        put(out, cx, base + 8, cz + hz + 1, "minecraft:dark_oak_sign", minX, minZ, maxX, maxZ);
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
