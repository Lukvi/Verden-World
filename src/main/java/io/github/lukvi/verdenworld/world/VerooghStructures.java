package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Primeira composição urbana de Veroogh baseada nas descrições de Prelúdio e Agouro:
 * vale frio, portões de bronze, mármore/pedra clara, colunas, mercados e luz púrpura.
 * O desenho exato dos quarteirões e do recinto palaciano é adaptação de gameplay.
 */
public final class VerooghStructures {
    private static final int HALF_X = 330, HALF_Z = 270;

    private VerooghStructures() { }

    /** Só os prédios nomeados: ruas, casas, muralhas e castelo vêm de {@link CityStructures} e {@link CastleStructures}. */
    public static void landmarks(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("veroogh");
        if (city == null || maxX < city.x - 320 || minX > city.x + 320
                || maxZ < city.z - 280 || minZ > city.z + 280) return;
        marketSquare(t, city.x - 105, city.z + 90, minX, minZ, maxX, maxZ, out);
        civicFountain(t, city.x + 112, city.z + 12, minX, minZ, maxX, maxZ, out);
        courtyard(t, city.x - 215, city.z - 42, 0, minX, minZ, maxX, maxZ, out);
        courtyard(t, city.x + 210, city.z + 145, 1, minX, minZ, maxX, maxZ, out);
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("veroogh");
        if (city == null || maxX < city.x - HALF_X - 12 || minX > city.x + HALF_X + 12
                || maxZ < city.z - HALF_Z - 12 || minZ > city.z + HALF_Z + 12) return;

        int palaceX = city.x + 8, palaceZ = city.z - 45;
        outerWall(t, city.x, city.z, minX, minZ, maxX, maxZ, out);
        mainRoads(t, city.x, city.z, palaceX, palaceZ, minX, minZ, maxX, maxZ, out);
        marketSquare(t, city.x - 105, city.z + 90, minX, minZ, maxX, maxZ, out);
        civicFountain(t, city.x + 112, city.z + 12, minX, minZ, maxX, maxZ, out);
        courtyard(t, city.x - 215, city.z - 42, 0, minX, minZ, maxX, maxZ, out);
        courtyard(t, city.x + 210, city.z + 145, 1, minX, minZ, maxX, maxZ, out);
        palace(t, palaceX, palaceZ, minX, minZ, maxX, maxZ, out);

        // Quarteirões escalonados: as ruas deixam de formar fileiras perfeitamente
        // alinhadas. Alguns lotes dão lugar a pátios, oficinas e pequenas praças.
        for (int gx = -5; gx <= 5; gx++) for (int gz = -4; gz <= 4; gz++) {
            int hash = mix(gx * 37 + 11, gz * 53 - 7);
            int stagger = Math.floorMod(gz, 2) == 0 ? -9 : 9;
            int x = city.x + gx * 54 + stagger + Math.floorMod(hash, 13) - 6;
            int z = city.z + gz * 46 + Math.floorMod(hash >>> 5, 13) - 6;
            if (Math.floorMod(hash >>> 11, 13) == 0) continue;
            if (Math.abs(x - palaceX) < 88 && Math.abs(z - palaceZ) < 72) continue;
            if (Math.abs(x - (city.x - 105)) < 52 && Math.abs(z - (city.z + 90)) < 46) continue;
            if (Math.abs(x - (city.x + 112)) < 30 && Math.abs(z - (city.z + 12)) < 30) continue;
            if (Math.abs(x - (city.x - 215)) < 22 && Math.abs(z - (city.z - 42)) < 22) continue;
            if (Math.abs(x - (city.x + 210)) < 22 && Math.abs(z - (city.z + 145)) < 22) continue;
            building(t, x, z, 14 + Math.floorMod(hash >>> 9, 7),
                    13 + Math.floorMod(hash >>> 15, 7), 8 + Math.floorMod(hash >>> 21, 8),
                    hash, minX, minZ, maxX, maxZ, out);
        }
    }

    private static void outerWall(VerdenTerrain t, int cx, int cz,
                                  int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int west = cx - 305, east = cx + 305, north = cz - 235, south = cz + 235;
        int gate = cx + 20;
        for (int x = Math.max(minX, west); x <= Math.min(maxX, east); x++) {
            wall(t, x, north, minX, minZ, maxX, maxZ, out);
            if (Math.abs(x - gate) > 8) wall(t, x, south, minX, minZ, maxX, maxZ, out);
        }
        for (int z = Math.max(minZ, north); z <= Math.min(maxZ, south); z++) {
            wall(t, west, z, minX, minZ, maxX, maxZ, out);
            wall(t, east, z, minX, minZ, maxX, maxZ, out);
        }
        for (int x = west + 55; x < east; x += 75) {
            tower(t, x, north, minX, minZ, maxX, maxZ, out);
            if (Math.abs(x - gate) > 28) tower(t, x, south, minX, minZ, maxX, maxZ, out);
        }
        for (int z = north + 55; z < south; z += 75) {
            tower(t, west, z, minX, minZ, maxX, maxZ, out);
            tower(t, east, z, minX, minZ, maxX, maxZ, out);
        }
        gatehouse(t, gate, south, minX, minZ, maxX, maxZ, out);
    }

    private static void wall(VerdenTerrain t, int x, int z, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int y = 0; y < 8; y++) {
            String block = y == 7 ? "minecraft:quartz_slab"
                    : y == 0 ? "minecraft:polished_diorite" : "minecraft:quartz_bricks";
            put(out, x, base + y, z, block, minX, minZ, maxX, maxZ);
        }
        if (Math.floorMod(x + z, 7) == 0)
            put(out, x, base + 8, z, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
    }

    private static void tower(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            boolean edge = Math.abs(dx) == 4 || Math.abs(dz) == 4;
            for (int y = 0; y <= 12; y++) {
                if (edge || y == 12) {
                    boolean window = edge && y >= 5 && y <= 8 && (dx == 0 || dz == 0);
                    put(out, cx + dx, base + y, cz + dz,
                            window ? "minecraft:light_blue_stained_glass" :
                                    y == 12 ? "minecraft:quartz_slab" : "minecraft:quartz_bricks",
                            minX, minZ, maxX, maxZ);
                }
            }
        }
        for (int y = 13; y <= 16; y++)
            put(out, cx, base + y, cz, y == 16 ? "minecraft:purple_banner" : "minecraft:quartz_pillar",
                    minX, minZ, maxX, maxZ);
    }

    private static void gatehouse(VerdenTerrain t, int cx, int z, int minX, int minZ,
                                  int maxX, int maxZ, Trees.Sink out) {
        for (int side : new int[]{-9, 9}) {
            Column c = t.sample(cx + side, z);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            for (int y = 0; y <= 13; y++) {
                put(out, cx + side, base + y, z, y == 13 ? "minecraft:quartz_slab" : "minecraft:quartz_bricks",
                        minX, minZ, maxX, maxZ);
                put(out, cx + side, base + y, z - 1, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
            }
            put(out, cx + side, base + 14, z, "minecraft:purple_banner", minX, minZ, maxX, maxZ);
        }
        Column c = t.sample(cx, z);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -8; dx <= 8; dx++) {
            put(out, cx + dx, base + 11, z, "minecraft:waxed_cut_copper", minX, minZ, maxX, maxZ);
            if (Math.abs(dx) >= 6) put(out, cx + dx, base + 10, z, "minecraft:chiseled_quartz_block", minX, minZ, maxX, maxZ);
        }
        // Portões de bronze que sobem, ocupando todo o vão entre as colunas.
        for (int dx = -8; dx <= 8; dx++) {
            for (int y = 1; y <= 9; y++)
                put(out, cx + dx, base + y, z, "verden_world:portao_veroogh[open=false]", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 10, z, "minecraft:chiseled_quartz_block", minX, minZ, maxX, maxZ);
        }
    }

    /** Pequenas praças de bairro quebram a repetição dos quarteirões residenciais. */
    private static void courtyard(VerdenTerrain t, int cx, int cz, int variant,
                                  int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        String paving = variant == 0 ? "minecraft:polished_diorite" : "minecraft:quartz_bricks";
        for (int dx = -15; dx <= 15; dx++) for (int dz = -15; dz <= 15; dz++) {
            boolean rim = Math.abs(dx) == 15 || Math.abs(dz) == 15;
            boolean path = Math.abs(dx) <= 2 || Math.abs(dz) <= 2;
            boolean fountainBase = variant == 0 && Math.abs(dx) <= 2 && Math.abs(dz) <= 2;
            if (rim || path || fountainBase || Math.floorMod(dx * 7 + dz * 11 + variant, 5) == 0)
                put(out, cx + dx, base, cz + dz, paving, minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-10, 10}) for (int dz : new int[]{-10, 10}) {
            put(out, cx + dx, base + 1, cz + dz, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, cz + dz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
        if (variant == 0) {
            for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                put(out, cx + dx, base + 1, cz + dz,
                        rim ? "minecraft:quartz_bricks" : "minecraft:water", minX, minZ, maxX, maxZ);
                if (rim) put(out, cx + dx, base + 2, cz + dz,
                        "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
            }
            put(out, cx, base + 3, cz, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);
        } else {
            put(out, cx, base + 1, cz, "minecraft:chiseled_quartz_block", minX, minZ, maxX, maxZ);
            put(out, cx - 1, base + 1, cz, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            put(out, cx + 1, base + 1, cz, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            put(out, cx, base + 1, cz - 1, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
            put(out, cx, base + 1, cz + 1, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
        }
    }

    private static void mainRoads(VerdenTerrain t, int cx, int cz, int px, int pz,
                                  int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Avenida do portão acompanha o intervalo entre colunas de lotes;
        // a última perna conecta ao palácio sem cortar as casas residenciais.
        road(t, cx + 27, cz + 235, cx + 27, pz + 85, 8, minX, minZ, maxX, maxZ, out);
        road(t, cx + 27, pz + 85, px, pz + 85, 8, minX, minZ, maxX, maxZ, out);
        road(t, cx - 290, cz + 20, cx + 290, cz + 20, 6, minX, minZ, maxX, maxZ, out);
        road(t, cx - 260, cz - 120, cx + 260, cz - 120, 5, minX, minZ, maxX, maxZ, out);
        road(t, cx - 170, cz - 210, cx + 170, cz - 210, 5, minX, minZ, maxX, maxZ, out);
        for (int z = cz + 185; z >= cz - 195; z -= 38) {
            lamp(t, cx - 18, z, minX, minZ, maxX, maxZ, out);
            lamp(t, cx + 58, z, minX, minZ, maxX, maxZ, out);
        }
    }

    private static void road(VerdenTerrain t, int x1, int z1, int x2, int z2, int width,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / Math.max(1, steps);
            int z = z1 + (z2 - z1) * i / Math.max(1, steps);
            int dx = Integer.compare(x2, x1), dz = Integer.compare(z2, z1);
            int nx = -dz, nz = dx;
            for (int side = -width / 2; side <= width / 2; side++) {
                int px = x + nx * side;
                int pz = z + nz * side;
                Column c = t.sample(px, pz);
                if (!c.sea && !c.hasWater())
                    put(out, px, c.surface, pz,
                            Math.floorMod(px + pz, 13) == 0 ? "minecraft:polished_diorite" : "minecraft:smooth_quartz",
                            minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void palace(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                               int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, hx = 48, hz = 36;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= 15; y++) {
                    boolean door = z == cz + hz && Math.abs(x - cx) <= 1 && y <= 2;
                    boolean archWindow = y >= 6 && y <= 11 && Math.floorMod(x - cx, 12) >= 3
                            && Math.floorMod(x - cx, 12) <= 8 && (z == cz - hz || z == cz + hz);
                    if (!door) put(out, x, base + y, z, archWindow ? "minecraft:light_blue_stained_glass"
                            : y == 15 ? "minecraft:chiseled_quartz_block" : "minecraft:quartz_bricks",
                            minX, minZ, maxX, maxZ);
                }
                if (edge) put(out, x, base + 16, z, "minecraft:quartz_slab", minX, minZ, maxX, maxZ);
            }
        // Volume interno livre: evita vegetação e deixa os cômodos realmente exploráveis.
        for (int x = cx - hx + 1; x < cx + hx; x++)
            for (int z = cz - hz + 1; z < cz + hz; z++)
                for (int y = base + 1; y <= base + 15; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + hz, "minecraft:oak_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz + hz, "minecraft:oak_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);

        // Torres altas nos quatro cantos do palácio e uma torre central de referência.
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1})
            palaceTower(t, cx + sx * 40, cz + sz * 29, base, minX, minZ, maxX, maxZ, out);
        palaceTower(t, cx, cz, base + 7, minX, minZ, maxX, maxZ, out);

        // Colunas da fachada, varandas e estandartes púrpura.
        for (int x = cx - 30; x <= cx + 30; x += 15) {
            for (int y = 1; y <= 13; y++)
                put(out, x, base + y, cz + hz + 1, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
            put(out, x, base + 14, cz + hz + 1, "minecraft:quartz_slab", minX, minZ, maxX, maxZ);
            put(out, x, base + 9, cz + hz + 2, "minecraft:purple_banner", minX, minZ, maxX, maxZ);
        }
        for (int x = cx - 34; x <= cx + 34; x++)
            put(out, x, base + 4, cz + hz + 3, "minecraft:quartz_slab", minX, minZ, maxX, maxZ);
        for (int x : new int[]{cx - 20, cx + 20}) {
            put(out, x, base + 1, cz + hz + 4, "minecraft:quartz_stairs", minX, minZ, maxX, maxZ);
            put(out, x, base + 2, cz + hz + 4, "minecraft:quartz_stairs", minX, minZ, maxX, maxZ);
        }

        // Divisórias das quatro alas: salão, biblioteca, aposentos e cozinha.
        for (int y = 1; y <= 6; y++) {
            for (int z = cz - 25; z <= cz + 25; z++) {
                if (Math.abs(z - cz) > 2) {
                    put(out, cx - 18, base + y, z, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
                    put(out, cx + 18, base + y, z, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
                }
            }
            for (int x = cx - 18; x <= cx + 18; x++)
                if (Math.abs(x - cx) > 2)
                    put(out, x, base + y, cz + 3, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
        }
        SettlementInteriorStructures.furnishWorkplace(t, cx, cz, 84, 60, 4,
                minX, minZ, maxX, maxZ, out);
        // Salão do trono e audiência.
        put(out, cx, base + 1, cz - 22, "verden_world:trono_real[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz - 24, "minecraft:purple_banner", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz + 12, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-2, 2})
            put(out, cx + dx, base + 1, cz + 12, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        // Biblioteca, mapas e arquivo.
        for (int z = cz - 22; z <= cz - 8; z += 2) {
            put(out, cx + 30, base + 1, z, "verden_world:estante_grimorios[facing=east]", minX, minZ, maxX, maxZ);
            put(out, cx + 32, base + 1, z, "verden_world:estante_grimorios[facing=west]", minX, minZ, maxX, maxZ);
        }
        put(out, cx + 30, base + 1, cz - 5, "minecraft:lectern", minX, minZ, maxX, maxZ);
        put(out, cx + 32, base + 1, cz - 5, "verden_world:mesa_mapas", minX, minZ, maxX, maxZ);
        // Aposentos e cozinha.
        put(out, cx - 30, base + 1, cz + 14, "minecraft:blue_bed[facing=east,part=foot,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, cx - 29, base + 1, cz + 14, "minecraft:blue_bed[facing=east,part=head,occupied=false]", minX, minZ, maxX, maxZ);
        put(out, cx - 32, base + 1, cz + 14, "handcrafted:oak_nightstand", minX, minZ, maxX, maxZ);
        put(out, cx - 30, base + 1, cz - 18, "minecraft:smoker", minX, minZ, maxX, maxZ);
        put(out, cx - 32, base + 1, cz - 18, "minecraft:blast_furnace", minX, minZ, maxX, maxZ);
        put(out, cx - 30, base + 1, cz - 14, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx - 32, base + 1, cz - 14, "minecraft:cauldron", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-22, 0, 22})
            put(out, cx + dx, base + 13, cz + 2, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);

        // Telhado de quartzito em duas águas; as torres continuam acima da cobertura.
        int roofX0 = cx - hx - 1, roofX1 = cx + hx + 1;
        int roofZ0 = cz - hz - 1, roofZ1 = cz + hz + 1;
        int half = (roofX1 - roofX0) / 2;
        for (int dx = -half; dx <= half; dx++) {
            int x = cx + dx, rise = (half - Math.abs(dx) + 1) / 5;
            int y = base + 17 + rise;
            String stair = dx < 0 ? "minecraft:quartz_stairs[facing=west]"
                    : dx > 0 ? "minecraft:quartz_stairs[facing=east]" : "minecraft:quartz_block";
            for (int z = roofZ0; z <= roofZ1; z++) {
                boolean cornerTower = (Math.abs(x - (cx - 40)) <= 7 && Math.abs(z - (cz - 29)) <= 7)
                        || (Math.abs(x - (cx + 40)) <= 7 && Math.abs(z - (cz - 29)) <= 7)
                        || (Math.abs(x - (cx - 40)) <= 7 && Math.abs(z - (cz + 29)) <= 7)
                        || (Math.abs(x - (cx + 40)) <= 7 && Math.abs(z - (cz + 29)) <= 7);
                boolean centerTower = Math.abs(x - cx) <= 7 && Math.abs(z - cz) <= 7;
                if (!cornerTower && !centerTower)
                    put(out, x, y, z, stair, minX, minZ, maxX, maxZ);
            }
            int gable = Math.max(0, half - Math.abs(dx)) / 5;
            for (int dy = 0; dy < gable; dy++) {
                put(out, x, base + 17 + dy, roofZ0, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
                put(out, x, base + 17 + dy, roofZ1, "minecraft:quartz_bricks", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void palaceTower(VerdenTerrain t, int cx, int cz, int base, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            boolean edge = Math.abs(dx) == 7 || Math.abs(dz) == 7;
            for (int y = 0; y <= 25; y++) {
                if (edge || y == 25) {
                    boolean window = edge && y >= 9 && y <= 16 && (dx == 0 || dz == 0);
                    put(out, cx + dx, base + y, cz + dz,
                            window ? "minecraft:light_blue_stained_glass" :
                                    y == 25 ? "minecraft:quartz_slab" : "minecraft:quartz_bricks",
                            minX, minZ, maxX, maxZ);
                }
            }
        }
        for (int y = 26; y <= 30; y++)
            put(out, cx, base + y, cz, y == 30 ? "minecraft:purple_banner" : "minecraft:quartz_pillar",
                    minX, minZ, maxX, maxZ);
    }

    private static void marketSquare(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                     int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -28; dx <= 28; dx++) for (int dz = -22; dz <= 22; dz++)
            put(out, cx + dx, base, cz + dz, "minecraft:polished_diorite", minX, minZ, maxX, maxZ);
        for (int i = -2; i <= 2; i++) {
            int sx = cx + i * 12;
            for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
                put(out, sx + dx, base + 1, cz + dz, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
                String canopy = Math.floorMod(dx + i, 2) == 0 ? "minecraft:purple_wool" : "minecraft:white_wool";
                put(out, sx + dx, base + 5, cz + dz, canopy, minX, minZ, maxX, maxZ);
            }
            for (int x : new int[]{sx - 5, sx + 5})
                for (int z : new int[]{cz - 4, cz + 4})
                    for (int y = 1; y <= 4; y++)
                        put(out, x, base + y, z, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);

            // Balcão frontal e mercadorias distintas: comida, provisões, livros
            // e curiosidades mágicas, sem fixar um catálogo canônico de cada banca.
            for (int dx = -4; dx <= 4; dx++)
                put(out, sx + dx, base + 2, cz + 3, "minecraft:barrel", minX, minZ, maxX, maxZ);
            switch (Math.floorMod(i, 5)) {
                case 0 -> {
                    put(out, sx - 2, base + 2, cz + 1, "minecraft:hay_block", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz + 1, "minecraft:composter", minX, minZ, maxX, maxZ);
                }
                case 1 -> {
                    put(out, sx - 2, base + 2, cz + 1, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz + 1, "minecraft:lectern", minX, minZ, maxX, maxZ);
                }
                case 2 -> {
                    put(out, sx - 2, base + 2, cz + 1, "minecraft:amethyst_block", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz + 1, "minecraft:enchanting_table", minX, minZ, maxX, maxZ);
                }
                case 3 -> {
                    put(out, sx - 2, base + 2, cz + 1, "minecraft:smoker", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz + 1, "minecraft:barrel", minX, minZ, maxX, maxZ);
                }
                default -> {
                    put(out, sx - 2, base + 2, cz + 1, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
                    put(out, sx + 2, base + 2, cz + 1, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
                }
            }
            put(out, sx, base + 4, cz, "minecraft:chain", minX, minZ, maxX, maxZ);
            put(out, sx, base + 3, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        }
    }

    private static void civicFountain(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                      int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            boolean rim = Math.abs(dx) == 7 || Math.abs(dz) == 7;
            put(out, cx + dx, base, cz + dz, rim ? "minecraft:quartz_bricks" : "minecraft:polished_diorite",
                    minX, minZ, maxX, maxZ);
        }
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
            put(out, cx + dx, base + 1, cz + dz, edge ? "minecraft:quartz_block" : "minecraft:water",
                    minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 2, cz, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
        put(out, cx, base + 3, cz, "minecraft:water", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-5, 5}) for (int dz : new int[]{-5, 5})
            put(out, cx + dx, base + 2, cz + dz, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void lamp(VerdenTerrain t, int x, int z, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int y = c.surface + 1;
        put(out, x, y, z, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
        put(out, x, y + 1, z, "minecraft:purple_candle", minX, minZ, maxX, maxZ);
        put(out, x, y + 2, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void building(VerdenTerrain t, int cx, int cz, int w, int d, int height, int hash,
                                 int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String[] walls = {"minecraft:quartz_bricks", "minecraft:calcite", "minecraft:polished_diorite"};
        String wall = walls[Math.floorMod(hash, walls.length)];
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:polished_diorite", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean window = y >= 3 && y <= height - 2
                            && ((z == z0 || z == z1) && Math.floorMod(x - x0, 6) >= 2
                            && Math.floorMod(x - x0, 6) <= 3
                            || (x == x0 || x == x1) && Math.floorMod(z - z0, 6) >= 2
                            && Math.floorMod(z - z0, 6) <= 3);
                    boolean door = z == z1 && x == cx && y <= 2;
                    put(out, x, base + y, z, door ? "minecraft:oak_door[facing=south,half="
                                    + (y == 1 ? "lower" : "upper") + ",hinge=left,open=false,powered=false]"
                                    : window ? "minecraft:light_blue_stained_glass_pane" : wall,
                            minX, minZ, maxX, maxZ);
                }
            }
        // Telhados de duas águas em quartzito: as residências deixam de terminar
        // numa laje plana e ganham beiral, frontão e cumeeira contínua.
        int roofX0=x0-1, roofX1=x1+1, roofZ0=z0-1, roofZ1=z1+1;
        int roofHalf=(roofX1-roofX0)/2;
        for(int dx=-roofHalf;dx<=roofHalf;dx++) {
            int x=cx+dx, rise=(roofHalf-Math.abs(dx)+1)/4, roofY=base+height+1+rise;
            String roof=dx<0?"minecraft:quartz_stairs[facing=west]"
                    :dx>0?"minecraft:quartz_stairs[facing=east]":"minecraft:quartz_block";
            for(int z=roofZ0;z<=roofZ1;z++)
                put(out,x,roofY,z,roof,minX,minZ,maxX,maxZ);
            int gable=Math.max(0,roofHalf-Math.abs(dx))/4;
            for(int dy=0;dy<gable;dy++) {
                put(out,x,base+height+1+dy,roofZ0,"minecraft:quartz_bricks",minX,minZ,maxX,maxZ);
                put(out,x,base+height+1+dy,roofZ1,"minecraft:quartz_bricks",minX,minZ,maxX,maxZ);
            }
        }
        for(int z=roofZ0;z<=roofZ1;z++)
            put(out,cx,base+height+1+(roofHalf+1)/4,z,"minecraft:quartz_block",minX,minZ,maxX,maxZ);
        // Balcões pequenos e suportes de colunas nas fachadas.
        for (int x : new int[]{cx - w / 2 + 2, cx + w / 2 - 2}) {
            put(out, x, base + 2, z1 + 1, "minecraft:quartz_slab", minX, minZ, maxX, maxZ);
            for (int y = 1; y <= Math.min(height, 5); y++)
                put(out, x, base + y, z1 + 1, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-2, 2})
            put(out, cx + dx, base + height + 2, cz, "minecraft:purple_banner", minX, minZ, maxX, maxZ);

        // Interior funcional básico: entrada, mesa, assentos, armazenamento e luz.
        // É uma adaptação de gameplay; não fixa a decoração doméstica canônica de Veroogh.
        put(out, cx, base + 1, cz - 1, "minecraft:oak_slab[type=bottom]", minX, minZ, maxX, maxZ);
        put(out, cx - 1, base + 1, cz - 1, "minecraft:oak_stairs[facing=east]", minX, minZ, maxX, maxZ);
        put(out, cx + 1, base + 1, cz - 1, "minecraft:oak_stairs[facing=west]", minX, minZ, maxX, maxZ);
        put(out, cx - 2, base + 1, cz - 3, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 1, cz - 3, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx - 2, base + 1, cz + 2, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        put(out, cx, base + height, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        switch (Math.floorMod(hash >>> 4, 4)) {
            case 0 -> put(out, cx + 2, base + 1, cz + 2, "minecraft:crafting_table", minX, minZ, maxX, maxZ);
            case 1 -> put(out, cx + 2, base + 1, cz + 2, "minecraft:cartography_table", minX, minZ, maxX, maxZ);
            case 2 -> put(out, cx + 2, base + 1, cz + 2, "minecraft:loom", minX, minZ, maxX, maxZ);
            default -> put(out, cx + 2, base + 1, cz + 2, "minecraft:lectern", minX, minZ, maxX, maxZ);
        }
    
        SettlementInteriorStructures.clearHomeInterior(t,cx,cz,w,d,height,minX,minZ,maxX,maxZ,out);
        SettlementInteriorStructures.furnishHome(t,cx,cz,w,d,hash,minX,minZ,maxX,maxZ,out);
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
