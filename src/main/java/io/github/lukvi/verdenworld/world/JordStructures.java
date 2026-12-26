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

    /** Só os prédios nomeados: ruas, casas, muralhas e castelo vêm de {@link CityStructures} e {@link CastleStructures}. */
    public static void landmarks(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("jord");
        if (city == null || maxX < city.x - 320 || minX > city.x + 320
                || maxZ < city.z - 280 || minZ > city.z + 280) return;
        market(t, city.x - 145, city.z + 105, minX, minZ, maxX, maxZ, out);
        barracks(t, city.x + 170, city.z + 75, minX, minZ, maxX, maxZ, out);
        forge(t, city.x - 215, city.z - 105, minX, minZ, maxX, maxZ, out);
        forge(t, city.x - 75, city.z + 190, minX, minZ, maxX, maxZ, out);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("jord");
        if (city == null || maxX < city.x - HALF_X - 12 || minX > city.x + HALF_X + 12
                || maxZ < city.z - HALF_Z - 12 || minZ > city.z + HALF_Z + 12) return;

        // Ruas primeiro; o castelo e os edifícios têm prioridade sobre o piso viário.
        streets(t, city.x, city.z, minX, minZ, maxX, maxZ, out);
        castle(t, city.x + 45, city.z - 55, minX, minZ, maxX, maxZ, out);
        market(t, city.x - 145, city.z + 105, minX, minZ, maxX, maxZ, out);
        barracks(t, city.x + 170, city.z + 75, minX, minZ, maxX, maxZ, out);
        for (int gx = -3; gx <= 3; gx++) for (int gz = -3; gz <= 3; gz++) {
            int h = mix(gx * 43 + 3, gz * 61 - 5);
            int rowStagger = Math.floorMod(gz, 2) == 0 ? -9 : 9;
            int columnStagger = Math.floorMod(gx, 2) == 0 ? -4 : 4;
            int x = city.x + gx * 62 + rowStagger + Math.floorMod(h, 11) - 5;
            int z = city.z + gz * 60 + columnStagger + Math.floorMod(h >>> 7, 11) - 5;
            if (Math.abs(x - (city.x + 45)) < 90 && Math.abs(z - (city.z - 55)) < 82) continue;
            if (Math.abs(x - (city.x - 145)) < 42 && Math.abs(z - (city.z + 105)) < 32) continue;
            if (Math.abs(x - (city.x + 170)) < 34 && Math.abs(z - (city.z + 75)) < 26) continue;
            if (Math.abs(x - (city.x - 215)) < 24 && Math.abs(z - (city.z - 105)) < 22) continue;
            if (Math.abs(x - (city.x - 75)) < 24 && Math.abs(z - (city.z + 190)) < 22) continue;
            building(t, x, z, 10 + Math.floorMod(h >>> 13, 9),
                    9 + Math.floorMod(h >>> 19, 8), 9 + Math.floorMod(h >>> 25, 9),
                    h, minX, minZ, maxX, maxZ, out);
        }
        forge(t, city.x - 215, city.z - 105, minX, minZ, maxX, maxZ, out);
        forge(t, city.x - 75, city.z + 190, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        // Ruas correm nos intervalos entre os lotes, não sob as fachadas.
        // O traçado varia alguns blocos ao longo do percurso para evitar uma malha rígida.
        for (int k = 0; k <= 5; k++) {
            int baseX = cx - 155 + k * 62;
            for (int z = Math.max(minZ, cz - 245); z <= Math.min(maxZ, cz + 245); z++) {
                int segment = Math.floorDiv(z, 16);
                int x = baseX + Math.floorMod(mix(segment, k + 91), 7) - 3;
                for (int lane = -1; lane <= 1; lane++)
                    lane(t, x + lane, z, minX, minZ, maxX, maxZ, out);
            }
        }
        for (int k = 0; k <= 5; k++) {
            int baseZ = cz - 150 + k * 60;
            for (int x = Math.max(minX, cx - 260); x <= Math.min(maxX, cx + 260); x++) {
                int segment = Math.floorDiv(x, 17);
                int z = baseZ + Math.floorMod(mix(segment, k + 137), 7) - 3;
                for (int lane = -1; lane <= 1; lane++)
                    lane(t, x, z + lane, minX, minZ, maxX, maxZ, out);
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
                    boolean door = z == z1 && x == cx && y <= 2;
                    put(out, x, base + y, z, door ? "minecraft:dark_oak_door[facing=south,half="
                                    + (y == 1 ? "lower" : "upper") + ",hinge=left,open=false,powered=false]"
                                    : window ? "minecraft:gray_stained_glass_pane" : wall,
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
    
        SettlementInteriorStructures.clearHomeInterior(t,cx,cz,w,d,height,minX,minZ,maxX,maxZ,out);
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
        // Pátio interno limpo: árvores e plantas não podem atravessar o castelo.
        for (int x = Math.max(minX, cx - hx + 1); x < Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz + 1); z < Math.min(maxZ, cz + hz); z++)
                for (int y = base + 1; y <= base + 17; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        // Quatro torres góticas e uma torre de menagem mais alta.
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1})
            castleTower(t, cx + sx * 56, cz + sz * 43, base, 31, minX, minZ, maxX, maxZ, out);
        castleTower(t, cx, cz - 3, base, 42, minX, minZ, maxX, maxZ, out);
        // O pátio mantém-se aberto; o paço central recebe salões e alas interiores completas.
        castleKeep(t, cx, cz + 20, minX, minZ, maxX, maxZ, out);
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

    /** Paço habitável do Castelo do Crepúsculo: salões, alas e telhado fechado. */
    private static void castleKeep(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, hx = 21, hz = 15, height = 12;
        int x0 = cx - hx, x1 = cx + hx, z0 = cz - hz, z1 = cz + hz;
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean door = z == z1 && Math.abs(x - cx) <= 1 && y <= 2;
                    boolean window = y >= 5 && y <= 8
                            && ((z == z0 || z == z1) && Math.abs(x - cx) <= 2
                            || (x == x0 || x == x1) && Math.abs(z - cz) <= 2);
                    if (!door) put(out, x, base + y, z,
                            window ? "minecraft:purple_stained_glass_pane"
                                    : y == height ? "minecraft:chiseled_polished_blackstone"
                                    : "minecraft:polished_blackstone_bricks",
                            minX, minZ, maxX, maxZ);
                }
            }
        // Remove vegetação herdada do terreno dentro do paço antes de construir as alas.
        for (int x = Math.max(minX, x0 + 1); x < Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0 + 1); z < Math.min(maxZ, z1); z++)
                for (int y = base + 1; y < base + height; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        // Divisórias baixas criam alas funcionais sem fechar o grande salão central.
        for (int y = 1; y <= 5; y++) {
            for (int z = cz - 10; z <= cz + 10; z++) {
                if (Math.abs(z - cz) > 1) {
                    put(out, cx - 11, base + y, z, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                    put(out, cx + 11, base + y, z, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
                }
            }
            for (int x = cx - 11; x <= cx + 11; x++)
                if (Math.abs(x - cx) > 1)
                    put(out, x, base + y, cz, "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 1, z1, "minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, z1, "minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);

        // Salão do trono e mesa de conselho.
        put(out, cx, base + 2, cz - 8, "verden_world:trono_real[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 3, cz - 10, "minecraft:gray_banner", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + 4, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-2, 2})
            put(out, cx + dx, base + 1, cz + 4, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        // Biblioteca e sala de mapas na ala norte.
        for (int z = cz - 12; z <= cz - 5; z += 2) {
            put(out, cx + 15, base + 1, z, "verden_world:estante_grimorios[facing=east]", minX, minZ, maxX, maxZ);
            put(out, cx + 17, base + 1, z, "verden_world:estante_grimorios[facing=west]", minX, minZ, maxX, maxZ);
        }
        put(out, cx + 15, base + 1, cz - 3, "minecraft:lectern", minX, minZ, maxX, maxZ);
        put(out, cx + 17, base + 1, cz - 3, "verden_world:mesa_mapas", minX, minZ, maxX, maxZ);
        // Quartos e armazenamento na ala sul.
        put(out, cx + 15, base + 1, cz + 9, "minecraft:black_bed[facing=east,part=foot,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, cx + 16, base + 1, cz + 9, "minecraft:black_bed[facing=east,part=head,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, cx + 18, base + 1, cz + 9, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx - 15, base + 1, cz + 9, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx - 17, base + 1, cz + 9, "minecraft:chest", minX, minZ, maxX, maxZ);
        // Cozinha e arsenal na ala oeste.
        put(out, cx - 15, base + 1, cz - 8, "minecraft:smoker", minX, minZ, maxX, maxZ);
        put(out, cx - 17, base + 1, cz - 8, "minecraft:blast_furnace", minX, minZ, maxX, maxZ);
        put(out, cx - 15, base + 1, cz - 5, "minecraft:cauldron", minX, minZ, maxX, maxZ);
        put(out, cx - 17, base + 1, cz - 5, "minecraft:anvil", minX, minZ, maxX, maxZ);
        put(out, cx - 16, base + 1, cz + 1, "minecraft:grindstone", minX, minZ, maxX, maxZ);
        // Iluminação suspensa e mobiliário de mod para o salão.
        for (int dx : new int[]{-8, 0, 8})
            put(out, cx + dx, base + 9, cz + 2, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        SettlementInteriorStructures.furnishWorkplace(t, cx, cz, 42, 30, 3,
                minX, minZ, maxX, maxZ, out);

        // Telhado gótico de duas águas, com cumeeira alta e beirais.
        int roofX0 = x0 - 1, roofX1 = x1 + 1, roofZ0 = z0 - 1, roofZ1 = z1 + 1;
        int half = (roofX1 - roofX0) / 2;
        for (int dx = -half; dx <= half; dx++) {
            int x = cx + dx, rise = (half - Math.abs(dx) + 1) / 2;
            int y = base + height + 1 + rise;
            String stair = dx < 0 ? "minecraft:polished_blackstone_brick_stairs[facing=west]"
                    : dx > 0 ? "minecraft:polished_blackstone_brick_stairs[facing=east]"
                    : "minecraft:polished_blackstone_bricks";
            for (int z = roofZ0; z <= roofZ1; z++) put(out, x, y, z, stair, minX, minZ, maxX, maxZ);
            int gableHeight = Math.max(0, half - Math.abs(dx)) / 2;
            for (int dy = 0; dy < gableHeight; dy++) {
                put(out, x, base + height + 1 + dy, roofZ0, "minecraft:polished_blackstone_bricks",
                        minX, minZ, maxX, maxZ);
                put(out, x, base + height + 1 + dy, roofZ1, "minecraft:polished_blackstone_bricks",
                        minX, minZ, maxX, maxZ);
            }
        }
        for (int z = roofZ0; z <= roofZ1; z++)
            put(out, cx, base + height + 1 + (half + 1) / 2, z,
                    "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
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
        // Torres defensivas realmente exploráveis: pisos em vários níveis,
        // escada em espiral, baús de guarnição e luz em cada patamar.
        for (int level = 1; level < height - 2; level += 8) {
            for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++)
                if (dx * dx + dz * dz <= 64)
                    put(out, cx + dx, base + level, cz + dz,
                            "minecraft:polished_blackstone_bricks", minX, minZ, maxX, maxZ);
            int sx = (level / 8) % 2 == 0 ? -5 : 5;
            int sz = (level / 8) % 2 == 0 ? 5 : -5;
            for (int step = 0; step < 7; step++) {
                int dx = sx + (step < 4 ? step - 2 : 2 - (step - 4));
                int dz = sz + (step < 4 ? 2 - step : step - 5);
                put(out, cx + dx, base + level + 1 + step, cz + dz,
                        "minecraft:polished_blackstone_brick_stairs[facing=" + (step < 4 ? "north" : "east") + "]",
                        minX, minZ, maxX, maxZ);
            }
            put(out, cx + 5, base + level + 1, cz - 5, "minecraft:barrel", minX, minZ, maxX, maxZ);
            put(out, cx - 5, base + level + 1, cz + 5, "minecraft:chest", minX, minZ, maxX, maxZ);
            put(out, cx, base + level + 2, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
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
                if (!(dz == 7 && Math.abs(dx) <= 1 && y <= 2))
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
