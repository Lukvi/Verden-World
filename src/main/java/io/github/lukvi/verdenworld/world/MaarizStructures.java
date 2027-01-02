package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Lugares de Maariz fora da muralha: o palácio do governante, em estilo colonial inspirado em Salvador, e a
 * fábrica de armas de fogo. A posição e o desenho são adaptações de gameplay.
 */
public final class MaarizStructures {
    public static final int PALACE_DX = 0, PALACE_DZ = -240, FACTORY_DX = 0, FACTORY_DZ = -60;
    public static final int MANSIONS_DZ = 270;
    private static final String[] REGIONS = {"tortuga", "sancarib", "manari", "bahabas", "sodom", "norona",
            "ilhabela", "golfo_davy", "estaleiro_sancarib"};

    private MaarizStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("maariz");
        if (city == null) return;
        Canvas palace = new Canvas(t, city.x + PALACE_DX, city.z + PALACE_DZ, minX, minZ, maxX, maxZ, out);
        if (!palace.outside(28)) palace(palace);
        Location tortuga = t.byId.get("tortuga");
        if (tortuga != null) {
            Canvas factory = new Canvas(t, tortuga.x + FACTORY_DX, tortuga.z + FACTORY_DZ, minX, minZ, maxX, maxZ, out);
            if (!factory.outside(48)) factory(factory);
        }
        // As mansões ficam logo ao sul da muralha da capital.
        Canvas mansions = new Canvas(t, city.x, city.z + MANSIONS_DZ, minX, minZ, maxX, maxZ, out);
        if (!mansions.outside(95)) barbaDouro(mansions);
        for (String id : REGIONS) {
            Location town = t.byId.get(id);
            if (town == null) continue;
            Canvas c = new Canvas(t, town.x, town.z, minX, minZ, maxX, maxZ, out);
            if (c.outside(100)) continue;
            switch (id) {
                case "tortuga" -> tortuga(c);
                case "sancarib" -> sancarib(c);
                case "manari" -> manari(c);
                case "bahabas" -> bahabas(c);
                case "sodom" -> sodom(c);
                case "norona" -> norona(c);
                case "ilhabela" -> ilhabela(c);
                case "golfo_davy" -> golfo(c);
                default -> estaleiro(c);
            }
        }
    }

    private static void clear(Canvas c, int hx, int hz, int base, int height) {
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            if (!c.sees(x, z)) continue;
            int ground = c.terrain.sample(c.cx + x, c.cz + z).surface;
            for (int y = Math.min(ground, base - 2); y < base - 1; y++) c.set(x, y, z, "minecraft:dirt");
            // Calçamento de pedra miúda, como o pé de moleque das ladeiras.
            c.set(x, base - 1, z, (x * 7 + z * 13 & 3) == 0 ? "minecraft:andesite" : "minecraft:cobblestone");
            for (int y = base; y <= Math.max(base + height, ground + 8); y++) c.set(x, y, z, "minecraft:air");
        }
    }

    private static void palace(Canvas c) {
        int g = c.ground(0, 0);
        if (g == Integer.MIN_VALUE) return;
        clear(c, 21, 17, g, 30);
        int top = g + 12;
        c.fill(-14, g, -10, 14, g, 8, "minecraft:polished_diorite");
        String[] color = {"minecraft:yellow_terracotta", "minecraft:light_blue_terracotta", "minecraft:pink_terracotta"};
        for (int x = -14; x <= 14; x++) for (int z = -10; z <= 8; z++) {
            boolean side = x == -14 || x == 14, end = z == -10 || z == 8;
            if (!side && !end) continue;
            int along = end ? x + 14 : z + 10;
            for (int y = g + 1; y <= top; y++) {
                boolean pillar = along % 4 == 0;
                boolean window = !pillar && along % 4 == 2 && (y >= g + 3 && y <= g + 4 || y >= g + 8 && y <= g + 9);
                String id = pillar || y == g + 6 || y == top ? "minecraft:smooth_quartz"
                        : window ? "minecraft:glass_pane" + (end ? "[east=true,west=true]" : "[north=true,south=true]")
                        : color[Math.floorMod((x + 14) / 10, 3)];
                c.set(x, y, z, id);
            }
        }
        // Telhado de telha, em degraus.
        for (int step = 0; step < 4; step++) {
            c.fill(-15 + step * 2, top + 1 + step, -11 + step * 2, 15 - step * 2, top + 1 + step, 9 - step * 2, "minecraft:bricks");
        }
        // Torre-mirante ao lado, alta como um elevador da cidade alta.
        for (int y = g; y <= g + 24; y++) for (int x = 16; x <= 20; x++) for (int z = -2; z <= 2; z++) {
            boolean wall = x == 16 || x == 20 || z == -2 || z == 2;
            if (wall) c.set(x, y, z, y % 6 == 0 ? "minecraft:smooth_quartz" : (x == 18 || z == 0) && y % 6 > 1 && y % 6 < 5
                    ? "minecraft:light_gray_stained_glass" : "minecraft:white_concrete");
        }
        c.fill(15, g + 25, -3, 21, g + 25, 3, "minecraft:bricks");
        c.set(18, g + 26, 0, "minecraft:lantern[hanging=false]");
        // Porta em arco, degraus, tapete até o trono e lanternas.
        c.fill(-2, g + 1, 8, 2, g + 4, 8, "minecraft:air");
        c.fill(-1, g + 5, 8, 1, g + 5, 8, "minecraft:air");
        c.fill(-3, g, 9, 3, g, 10, "minecraft:smooth_quartz");
        c.fill(-1, g, -6, 1, g, 8, "minecraft:red_wool");
        c.fill(-4, g, -9, 4, g, -7, "minecraft:chiseled_quartz_block");
        c.fill(-2, g + 1, -9, 2, g + 5, -9, "minecraft:red_wool");
        c.set(0, g + 6, -9, "minecraft:gold_block");
        for (int x = -10; x <= 10; x += 5) for (int z = -6; z <= 4; z += 10) {
            c.set(x, top - 1, z, "minecraft:chain[axis=y]");
            c.set(x, top - 2, z, "minecraft:lantern[hanging=true]");
        }
    }

    /** A grande fábrica de armas de Tortuga: três galpões, quatro chaminés e um pátio murado. */
    private static void factory(Canvas c) {
        int g = c.ground(0, 0);
        if (g == Integer.MIN_VALUE) return;
        clear(c, 42, 32, g, 40);
        // Muro do pátio, com portão ao sul.
        for (int x = -42; x <= 42; x++) for (int z = -32; z <= 32; z++) {
            if (Math.abs(x) != 42 && Math.abs(z) != 32 || z == 32 && Math.abs(x) <= 4) continue;
            for (int y = g; y <= g + 4; y++) c.set(x, y, z, "minecraft:bricks");
        }
        c.set(5, g + 3, 33, "minecraft:spruce_wall_sign[facing=south]" + CityStructures.SIGN + "Fábrica de|Armas|de Tortuga");
        hall(c, g, -37, -27, -15, 10, 11);
        hall(c, g, -10, -29, 10, 12, 15);
        hall(c, g, 15, -27, 37, 10, 11);
        for (int x : new int[]{-32, -5, 5, 32}) {
            c.fill(x - 2, g, -29, x + 2, g + 34, -26, "minecraft:bricks");
            c.set(x, g + 35, -28, "minecraft:campfire[facing=north,lit=true,signal_fire=true]");
            c.set(x + 1, g + 35, -27, "minecraft:campfire[facing=north,lit=true,signal_fire=true]");
        }
        // Pátio: caixas, canhões em fundição e postes.
        for (int x = -34; x <= 34; x += 6) for (int z = 18; z <= 26; z += 8) {
            if (Math.abs(x) < 8) continue;
            c.set(x, g, z, "minecraft:barrel[facing=up]");
            c.set(x + 1, g, z, "minecraft:barrel[facing=up]");
            c.set(x, g + 1, z, "minecraft:barrel[facing=up]");
            c.fill(x - 2, g, z + 3, x + 1, g, z + 3, "minecraft:polished_blackstone_wall");
        }
        for (int x = -36; x <= 36; x += 18) {
            c.fill(x, g, 14, x, g + 2, 14, "minecraft:spruce_fence");
            c.set(x, g + 3, 14, "minecraft:lantern[hanging=false]");
        }
    }

    private static void hall(Canvas c, int g, int x0, int z0, int x1, int z1, int height) {
        c.fill(x0, g - 1, z0, x1, g - 1, z1, "minecraft:stone_bricks");
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean side = x == x0 || x == x1, end = z == z0 || z == z1;
            if (!side && !end) continue;
            int along = end ? x - x0 : z - z0;
            for (int y = g; y < g + height; y++) {
                c.set(x, y, z, along % 6 == 0 ? "minecraft:polished_deepslate"
                        : along % 6 >= 2 && along % 6 <= 4 && (y - g) % 5 >= 2
                        ? "minecraft:iron_bars" + (end ? "[east=true,west=true]" : "[north=true,south=true]")
                        : "minecraft:bricks");
            }
        }
        int mid = (x0 + x1) / 2;
        for (int step = 0; step < 4; step++) {
            c.fill(x0 - 1 + step * 2, g + height + step, z0 - 1, x1 + 1 - step * 2, g + height + step, z1 + 1,
                    "minecraft:deepslate_tiles");
        }
        c.fill(mid - 2, g, z1, mid + 2, g + 4, z1, "minecraft:air");
        for (int z = z0 + 8; z <= z1 - 5; z += 5) {
            c.set(x0 + 3, g, z, "minecraft:smithing_table");
            c.set(x0 + 4, g, z, "minecraft:anvil[facing=east]");
            c.set(x1 - 3, g, z, "minecraft:blast_furnace[facing=west,lit=true]");
            c.set(x1 - 4, g, z, "minecraft:grindstone[face=floor,facing=west]");
            c.set(mid, g, z, "minecraft:fletching_table");
            c.set(mid, g + height - 2, z, "minecraft:lantern[hanging=true]");
        }
    }

    // ---- peças comuns ----

    /** Altura do chão firme em (x, z), ou MIN_VALUE se ali é água ou está fora do trecho. */
    private static int land(Canvas c, int x, int z) {
        return c.terrain.sample(c.cx + x, c.cz + z).surface <= VerdenTerrain.SEA ? Integer.MIN_VALUE : c.ground(x, z);
    }

    private static int mix(Canvas c, int x, int z) {
        int h = (c.cx + x) * 73856093 ^ (c.cz + z) * 19349663;
        h = (h ^ (h >>> 13)) * 1274126177;
        return Math.floorMod(h ^ (h >>> 16), 1000);
    }

    /** Troca o solo num círculo. */
    private static void soil(Canvas c, int radius, String... blocks) {
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            if (x * x + z * z > radius * radius || !c.sees(x, z)) continue;
            int y = c.terrain.sample(c.cx + x, c.cz + z).surface;
            if (y > VerdenTerrain.SEA) c.set(x, y, z, blocks[mix(c, x, z) % blocks.length]);
        }
    }

    /** Casa simples: paredes, porta ao sul, duas janelas e telhado em degraus. */
    private static void house(Canvas c, int x, int z, int hx, int hz, int height, String wall, String post, String roof) {
        int g = land(c, x, z);
        if (g == Integer.MIN_VALUE) return;
        c.fill(x - hx, g - 2, z - hz, x + hx, g, z + hz, "minecraft:cobblestone");
        for (int dx = -hx; dx <= hx; dx++) for (int dz = -hz; dz <= hz; dz++) {
            boolean side = Math.abs(dx) == hx, end = Math.abs(dz) == hz;
            for (int y = g + 1; y <= g + height; y++) {
                c.set(x + dx, y, z + dz, side && end ? post : side || end ? wall : "minecraft:air");
            }
        }
        for (int step = 0; step <= Math.min(hx, hz); step++) {
            c.fill(x - hx - 1 + step, g + height + 1 + step, z - hz - 1 + step, x + hx + 1 - step,
                    g + height + 1 + step, z + hz + 1 - step, roof);
        }
        c.fill(x, g + 1, z + hz, x, g + 2, z + hz, "minecraft:air");
        c.set(x - hx, g + 2, z, "minecraft:air");
        c.set(x + hx, g + 2, z, "minecraft:air");
        c.set(x + hx - 1, g + 1, z - hz + 1, "minecraft:barrel[facing=up]");
        c.set(x - hx + 1, g + 1, z - hz + 1, "minecraft:lantern[hanging=false]");
    }

    /** Palmeira torta pelo vento. */
    private static void palm(Canvas c, int x, int z) {
        int g = land(c, x, z);
        if (g == Integer.MIN_VALUE) return;
        int lean = mix(c, x, z) % 2 == 0 ? 1 : -1, top = 0;
        for (int y = 0; y < 7; y++) {
            top = y / 3 * lean;
            c.set(x + top, g + y, z, "minecraft:jungle_log[axis=y]");
        }
        for (int i = -3; i <= 3; i++) {
            int y = g + (Math.abs(i) == 3 ? 6 : 7);
            c.set(x + top + i, y, z, "minecraft:jungle_leaves[persistent=true]");
            c.set(x + top, y, z + i, "minecraft:jungle_leaves[persistent=true]");
        }
    }

    // ---- regiões ----

    /** Tavernas tortas amontoadas, vielas escuras e a fábrica de armas ao norte. */
    private static void tortuga(Canvas c) {
        for (int gx = -6; gx <= 6; gx++) for (int gz = -6; gz <= 6; gz++) {
            int x = gx * 11, z = gz * 11;
            if (x * x + z * z < 20 * 20 || x * x + z * z > 80 * 80) continue;
            if (Math.abs(x - FACTORY_DX) < 50 && Math.abs(z - FACTORY_DZ) < 40) continue;
            int g = land(c, x, z), seed = mix(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            house(c, x, z, 3, 3, 4, seed % 2 == 0 ? "minecraft:spruce_planks" : "minecraft:brown_terracotta",
                    "minecraft:dark_oak_log[axis=y]", "minecraft:dark_oak_planks");
            if (seed % 3 == 0) {
                // Segundo andar torto, avançando sobre a viela.
                int off = seed % 2 == 0 ? 1 : -1;
                c.fill(x - 3 + off, g + 6, z - 3, x + 3 + off, g + 9, z + 3, "minecraft:dark_oak_planks");
                c.fill(x - 2 + off, g + 6, z - 2, x + 2 + off, g + 8, z + 2, "minecraft:air");
                c.set(x + off, g + 7, z + 3, "minecraft:orange_stained_glass");
                c.set(x + 4 + off, g + 8, z, "minecraft:lantern[hanging=false]");
                c.set(x + 2, g + 3, z + 4, "minecraft:spruce_wall_sign[facing=south]" + CityStructures.SIGN
                        + "Taverna|" + new String[]{"Rum sem Fim", "Dente de Ouro", "Faca Cega"}[seed % 3 == 0 ? (seed / 3) % 3 : 0]);
            }
        }
    }

    /** Povoado do estaleiro: oficinas, pilhas de tábuas e casebres de artesãos. */
    private static void sancarib(Canvas c) {
        for (int gx = -5; gx <= 5; gx++) for (int gz = -5; gz <= 5; gz++) {
            int x = gx * 13, z = gz * 13, seed = mix(c, x, z);
            if (x * x + z * z < 22 * 22 || x * x + z * z > 76 * 76) continue;
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            if (seed % 3 == 0) {
                // Oficina aberta, com bancada, serra e madeira empilhada.
                for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-3, 3}) {
                    c.fill(x + dx, g, z + dz, x + dx, g + 4, z + dz, "minecraft:stripped_spruce_log[axis=y]");
                }
                c.fill(x - 5, g + 5, z - 4, x + 5, g + 5, z + 4, "minecraft:spruce_slab[type=bottom]");
                c.set(x - 2, g + 1, z, "minecraft:crafting_table");
                c.set(x - 1, g + 1, z, "minecraft:stonecutter[facing=south]");
                c.fill(x + 1, g + 1, z - 1, x + 3, g + 2, z + 1, "minecraft:spruce_log[axis=x]");
            } else {
                house(c, x, z, 3, 3, 3, "minecraft:spruce_planks", "minecraft:spruce_log[axis=y]", "minecraft:oak_planks");
            }
        }
    }

    /** Mansões exageradas, ruas largas e um mercado cheio de ouro roubado. */
    private static void barbaDouro(Canvas c) {
        for (int x = -80; x <= 80; x++) for (int z = -80; z <= 80; z++) {
            if (!c.sees(x, z) || Math.abs(x) > 4 && Math.abs(z) > 4) continue;
            int y = c.terrain.sample(c.cx + x, c.cz + z).surface;
            if (y > VerdenTerrain.SEA) c.set(x, y, z, Math.abs(x) == 4 || Math.abs(z) == 4
                    ? "minecraft:smooth_sandstone" : "minecraft:polished_diorite");
        }
        for (int x : new int[]{-52, -24, 24, 52}) for (int z : new int[]{-50, -22, 22, 50}) {
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            house(c, x, z, 8, 7, 9, "minecraft:quartz_block", "minecraft:yellow_glazed_terracotta[facing=south]",
                    "minecraft:red_nether_bricks");
            c.fill(x - 7, g + 5, z - 6, x + 7, g + 5, z + 6, "minecraft:spruce_planks");
            for (int dx = -6; dx <= 6; dx += 3) {
                c.fill(x + dx, g + 1, z + 9, x + dx, g + 4, z + 9, "minecraft:quartz_pillar[axis=y]");
                c.set(x + dx, g + 7, z + 7, "minecraft:yellow_stained_glass_pane[east=true,west=true]");
            }
            c.fill(x - 6, g + 5, z + 8, x + 6, g + 5, z + 9, "minecraft:smooth_quartz");
        }
        for (int x = -14; x <= 14; x += 7) for (int z : new int[]{-10, 10}) {
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x - 2, g, z, x - 2, g + 3, z, "minecraft:spruce_fence");
            c.fill(x + 2, g, z, x + 2, g + 3, z, "minecraft:spruce_fence");
            c.fill(x - 2, g + 4, z - 1, x + 2, g + 4, z + 1, "minecraft:yellow_wool");
            c.fill(x - 1, g, z, x + 1, g, z, "minecraft:barrel[facing=up]");
            c.set(x, g + 1, z, "minecraft:yellow_glazed_terracotta[facing=south]");
        }
    }

    /** Aldeia de caçadores na mata: casas sobre estacas, totens e a roda de ritual. */
    private static void manari(Canvas c) {
        for (int gx = -7; gx <= 7; gx++) for (int gz = -7; gz <= 7; gz++) {
            int x = gx * 11, z = gz * 11, seed = mix(c, x, z);
            if (x * x + z * z < 24 * 24 || x * x + z * z > 82 * 82) continue;
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            if (seed % 4 == 0) {
                for (int dx : new int[]{-3, 3}) for (int dz : new int[]{-3, 3}) {
                    c.fill(x + dx, g, z + dz, x + dx, g + 3, z + dz, "minecraft:jungle_log[axis=y]");
                }
                c.fill(x - 3, g + 3, z - 3, x + 3, g + 3, z + 3, "minecraft:jungle_planks");
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 || Math.abs(dz) == 2) c.fill(x + dx, g + 4, z + dz, x + dx, g + 6, z + dz, "minecraft:bamboo_planks");
                }
                c.fill(x, g + 4, z + 2, x, g + 5, z + 2, "minecraft:air");
                for (int step = 0; step <= 3; step++) c.fill(x - 3 + step, g + 7 + step, z - 3 + step, x + 3 - step, g + 7 + step, z + 3 - step, "minecraft:hay_block");
                c.fill(x, g, z + 4, x, g + 3, z + 4, "minecraft:ladder[facing=south]");
            } else {
                // Árvore alta: a mata cheia de olhos.
                int h = 6 + seed % 5;
                c.fill(x, g, z, x, g + h, z, "minecraft:jungle_log[axis=y]");
                for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz <= 10) c.set(x + dx, g + h, z + dz, "minecraft:jungle_leaves[persistent=true]");
                    if (dx * dx + dz * dz <= 4) c.set(x + dx, g + h + 1, z + dz, "minecraft:jungle_leaves[persistent=true]");
                }
            }
        }
        for (int i = 0; i < 8; i++) {
            int x = (int) Math.round(Math.cos(i * Math.PI / 4) * 16), z = (int) Math.round(Math.sin(i * Math.PI / 4) * 16);
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x, g, z, x, g + 2, z, "minecraft:stripped_jungle_log[axis=y]");
            c.set(x, g + 3, z, "minecraft:carved_pumpkin[facing=south]");
        }
        int g = land(c, 0, -10);
        if (g != Integer.MIN_VALUE) c.set(0, g, -10, "minecraft:campfire[facing=north,lit=true]");
    }

    /** Terreno plano, casinhas humildes, hortas e cercas: viver quieto. */
    private static void bahabas(Canvas c) {
        for (int gx = -60; gx <= 60; gx += 24) for (int gz = -60; gz <= 60; gz += 24) {
            int x = gx + mix(c, gx, gz) % 9 - 4, z = gz + mix(c, gz, gx) % 7 - 3;
            if (x * x + z * z < 20 * 20) continue;
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            house(c, x, z, 3, 3, 3, "minecraft:white_terracotta", "minecraft:oak_log[axis=y]", "minecraft:oak_planks");
            int fz = z + 9;
            g = land(c, x, fz);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x - 4, g - 1, fz - 3, x + 4, g - 1, fz + 3, "minecraft:farmland[moisture=7]");
            c.fill(x - 4, g, fz - 3, x + 4, g, fz + 3, "minecraft:wheat[age=7]");
            c.set(x, g - 1, fz, "minecraft:water[level=0]");
            c.set(x, g, fz, "minecraft:air");
            for (int dx = -5; dx <= 5; dx++) {
                c.set(x + dx, g, fz - 4, "minecraft:oak_fence");
                c.set(x + dx, g, fz + 4, "minecraft:oak_fence");
            }
            c.set(x + 6, g, fz, "minecraft:poppy");
        }
    }

    /** Terra rachada, cavernas fundas e o ringue onde se luta. */
    private static void sodom(Canvas c) {
        soil(c, 90, "minecraft:coarse_dirt", "minecraft:coarse_dirt", "minecraft:red_sand", "minecraft:terracotta",
                "minecraft:packed_mud", "minecraft:brown_terracotta");
        int g = land(c, 0, -34);
        if (g != Integer.MIN_VALUE) {
            for (int x = -16; x <= 16; x++) for (int z = -16; z <= 16; z++) {
                int d = (int) Math.round(Math.sqrt(x * x + z * z));
                if (d > 16) continue;
                if (d <= 9) {
                    c.fill(x, g - 4, z - 34, x, g + 4, z - 34, "minecraft:air");
                    c.set(x, g - 5, z - 34, "minecraft:red_sand");
                } else if (d <= 11) {
                    c.fill(x, g - 5, z - 34, x, g + 1, z - 34, "minecraft:blackstone");
                } else {
                    c.fill(x, g - 1, z - 34, x, g + Math.max(0, d - 13), z - 34, "minecraft:terracotta");
                }
            }
            for (int i = 0; i < 4; i++) c.fill(10 - i, g - 4, -34, 10 - i, g - 4 + Math.max(0, 3 - i), -34, "minecraft:blackstone_stairs[facing=east]");
            for (int x : new int[]{-13, 13}) c.set(x, g + 1, -34, "minecraft:campfire[facing=north,lit=true]");
        }
        for (int x = -56; x <= 56; x += 28) for (int z = -10; z <= 66; z += 26) {
            if (x * x + z * z < 20 * 20) continue;
            int y = land(c, x, z);
            if (y == Integer.MIN_VALUE) continue;
            if (mix(c, x, z) % 2 == 0) {
                // Boca de caverna num monte de rocha escura.
                for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
                    int h = 6 - (int) Math.round(Math.sqrt(dx * dx + dz * dz));
                    if (h >= 0) c.fill(x + dx, y - 1, z + dz, x + dx, y + h, z + dz, "minecraft:blackstone");
                }
                c.fill(x - 1, y, z - 3, x + 1, y + 2, z + 6, "minecraft:air");
                c.fill(x - 2, y - 7, z - 6, x + 2, y - 4, z - 1, "minecraft:air");
                for (int i = 0; i < 4; i++) c.fill(x - 1, y - 1 - i, z - i, x + 1, y + 1 - i, z - i, "minecraft:air");
                c.set(x, y - 7, z - 5, "minecraft:soul_lantern[hanging=false]");
            } else {
                house(c, x, z, 3, 3, 3, "minecraft:mud_bricks", "minecraft:blackstone", "minecraft:terracotta");
                c.set(x + 5, y, z, "minecraft:dead_bush");
            }
        }
    }

    /** Ilha na névoa: poucas cabanas na margem e uma mata fechada com algo antigo no meio. */
    private static void norona(Canvas c) {
        for (int x = -24; x <= 24; x += 4) for (int z = -24; z <= 24; z += 4) {
            int d = x * x + z * z, seed = mix(c, x, z);
            if (d < 9 * 9 || d > 24 * 24) continue;
            int g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            int h = 5 + seed % 3;
            c.fill(x, g, z, x, g + h, z, "minecraft:dark_oak_log[axis=y]");
            c.fill(x - 2, g + h, z - 2, x + 2, g + h, z + 2, "minecraft:dark_oak_leaves[persistent=true]");
            c.fill(x - 1, g + h + 1, z - 1, x + 1, g + h + 1, z + 1, "minecraft:dark_oak_leaves[persistent=true]");
        }
        // O que sobrou de uma casa que ninguém sabe de quem foi.
        int g = land(c, 0, 0);
        if (g != Integer.MIN_VALUE) {
            for (int x = -4; x <= 4; x++) for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) != 4 && Math.abs(z) != 3) continue;
                if (mix(c, x, z) % 3 != 0) c.fill(x, g, z, x, g + mix(c, x, z) % 2, z, "minecraft:mossy_cobblestone");
            }
            c.set(0, g, 0, "minecraft:soul_lantern[hanging=false]");
        }
        for (int[] p : new int[][]{{-34, 14}, {32, 18}, {4, 36}}) {
            house(c, p[0], p[1], 2, 2, 3, "minecraft:spruce_planks", "minecraft:spruce_log[axis=y]", "minecraft:mossy_cobblestone");
        }
    }

    /** Praia clara, palmeiras tortas, cabanas simples e redes balançando. */
    private static void ilhabela(Canvas c) {
        soil(c, 60, "minecraft:sand");
        for (int[] p : new int[][]{{-22, -12}, {20, -16}, {-18, 20}, {22, 16}, {0, -28}}) {
            house(c, p[0], p[1], 3, 2, 3, "minecraft:bamboo_planks", "minecraft:jungle_log[axis=y]", "minecraft:hay_block");
            int x = p[0] + 8, z = p[1], g = land(c, x, z);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x, g, z - 3, x, g + 2, z - 3, "minecraft:jungle_fence");
            c.fill(x, g, z + 3, x, g + 2, z + 3, "minecraft:jungle_fence");
            c.set(x, g + 2, z - 2, "minecraft:white_carpet");
            c.fill(x, g + 1, z - 1, x, g + 1, z + 1, "minecraft:white_wool");
            c.set(x, g + 2, z + 2, "minecraft:white_carpet");
        }
        for (int x = -42; x <= 42; x += 14) for (int z = -42; z <= 42; z += 14) {
            if (mix(c, x, z) % 2 == 0 && x * x + z * z > 14 * 14) palm(c, x + 3, z + 5);
        }
    }

    /** Ancoradouro de águas calmas, com trapiche, amarras e lanternas. */
    private static void golfo(Canvas c) {
        int g = land(c, 0, 0);
        int deck = VerdenTerrain.SEA + 1;
        for (int z = -6; z <= 66; z++) {
            c.fill(-2, deck, z, 2, deck, z, "minecraft:spruce_planks");
            if (z % 8 == 0) for (int x : new int[]{-3, 3}) {
                c.fill(x, deck - 6, z, x, deck + 1, z, "minecraft:spruce_log[axis=y]");
                c.set(x, deck + 2, z, "minecraft:lantern[hanging=false]");
            }
        }
        arena(c, deck);
        if (g != Integer.MIN_VALUE) house(c, -10, -10, 4, 3, 3, "minecraft:spruce_planks", "minecraft:spruce_log[axis=y]", "minecraft:spruce_planks");
    }

    /** Ruína de um trono sobre o mar: piso quebrado, colunas partidas, braseiros e beiradas sem parapeito. */
    private static void arena(Canvas c, int deck) {
        int cz = 78;
        for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d > 14.5 || !c.sees(x, cz + z)) continue;
            int seed = mix(c, x, cz + z);
            String floor = d > 11 && d < 12.4 ? "minecraft:polished_blackstone" : seed % 7 == 0 ? "minecraft:cracked_stone_bricks"
                    : seed % 11 == 0 ? "minecraft:mossy_stone_bricks" : "minecraft:stone_bricks";
            c.fill(x, deck + 1, cz + z, x, deck + 12, cz + z, "minecraft:air");
            c.set(x, deck, cz + z, floor);
            if (seed % 5 == 0 || d > 13) c.fill(x, deck - 6, cz + z, x, deck - 1, cz + z, "minecraft:mossy_stone_bricks");
        }
        // Colunas partidas em volta, cada uma com uma altura.
        int[] heights = {7, 3, 9, 5, 2, 8, 4, 6, 9, 3};
        for (int i = 0; i < 10; i++) {
            double a = (i + 0.5) * Math.PI / 5;
            int x = (int) Math.round(Math.sin(a) * 13), z = cz + (int) Math.round(Math.cos(a) * 13);
            if (z < cz - 10) continue;
            c.set(x, deck + 1, z, "minecraft:chiseled_stone_bricks");
            c.fill(x, deck + 2, z, x, deck + heights[i], z, "minecraft:quartz_pillar[axis=y]");
            c.set(x, deck + heights[i] + 1, z, heights[i] > 6 ? "minecraft:soul_lantern[hanging=false]" : "minecraft:quartz_slab[type=bottom]");
        }
        // O que restou da parede do trono, ao fundo.
        for (int x = -7; x <= 7; x++) {
            int h = Math.max(1, 8 - Math.abs(x) - mix(c, x, 91) % 3);
            c.fill(x, deck + 1, cz + 13, x, deck + h, cz + 13, Math.abs(x) % 3 == 0 ? "minecraft:stone_bricks" : "minecraft:cracked_stone_bricks");
        }
        c.fill(-1, deck + 1, cz + 11, 1, deck + 1, cz + 12, "minecraft:polished_blackstone");
        c.fill(-1, deck + 2, cz + 12, 1, deck + 4, cz + 12, "minecraft:iron_block");
        // Braseiros: fogo é a fraqueza dele.
        for (int x : new int[]{-7, 7}) for (int z : new int[]{cz - 7, cz + 7}) {
            c.set(x, deck + 1, z, "minecraft:campfire[facing=north,lit=true]");
        }
    }

    /** Estaleiro na praia: cascos em construção, pilhas de madeira e guindastes. */
    private static void estaleiro(Canvas c) {
        for (int ox : new int[]{-30, 0, 30}) {
            int g = land(c, ox, 0);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(ox, g, -12, ox, g, 12, "minecraft:dark_oak_log[axis=z]");
            for (int z = -10; z <= 10; z += 4) {
                int w = 6 - Math.abs(z) / 3;
                for (int side : new int[]{-1, 1}) {
                    c.fill(ox + side, g + 1, z, ox + side * w, g + 1, z, "minecraft:spruce_planks");
                    c.fill(ox + side * w, g + 1, z, ox + side * w, g + 5, z, "minecraft:stripped_spruce_log[axis=y]");
                    if (ox != 30) c.fill(ox + side * w, g + 2, z, ox + side * w, g + 3, z + 3, "minecraft:spruce_planks");
                }
            }
            c.fill(ox - 9, g, -4, ox - 9, g + 9, -4, "minecraft:spruce_log[axis=y]");
            c.fill(ox - 9, g + 9, -4, ox - 3, g + 9, -4, "minecraft:spruce_fence");
            c.set(ox - 3, g + 8, -4, "minecraft:chain[axis=y]");
            for (int i = 0; i < 3; i++) c.fill(ox + 8, g + i, 6 + i, ox + 12, g + i, 9, "minecraft:spruce_log[axis=x]");
            c.set(ox + 9, g, -6, "minecraft:crafting_table");
            c.set(ox + 10, g, -6, "minecraft:stonecutter[facing=south]");
        }
    }
}
