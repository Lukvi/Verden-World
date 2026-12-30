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
    /** Regiões pobres, com casario apertado. */
    private static final String[] POOR = {"tortuga", "barba_douro", "manari", "bahabas", "sodom"};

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
        for (String id : POOR) {
            Location town = t.byId.get(id);
            if (town == null) continue;
            Canvas canvas = new Canvas(t, town.x, town.z, minX, minZ, maxX, maxZ, out);
            if (!canvas.outside(100)) slum(canvas, id.equals("tortuga"));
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

    /** Barracos colados uns nos outros, com becos estreitos e roupa estendida. */
    private static void slum(Canvas c, boolean tortuga) {
        String[] walls = {"minecraft:spruce_planks", "minecraft:brown_terracotta", "minecraft:oak_planks",
                "minecraft:terracotta", "minecraft:mud_bricks", "minecraft:stripped_spruce_wood"};
        for (int gx = -10; gx <= 10; gx++) for (int gz = -10; gz <= 10; gz++) {
            int x = gx * 8, z = gz * 8;
            // Praça livre no meio (é onde os moradores chegam) e o pátio da fábrica ao norte de Tortuga.
            if (x * x + z * z < 18 * 18 || x * x + z * z > 84 * 84) continue;
            if (tortuga && Math.abs(x - FACTORY_DX) < 44 && Math.abs(z - FACTORY_DZ) < 34) continue;
            int seed = Math.floorMod((c.cx + x) * 73856093 ^ (c.cz + z) * 19349663, 1000);
            int g = c.ground(x, z);
            if (g == Integer.MIN_VALUE || c.terrain.sample(c.cx + x, c.cz + z).surface <= VerdenTerrain.SEA) continue;
            String wall = walls[seed % walls.length];
            int h = seed % 5 == 0 ? 7 : 4;
            c.fill(x - 3, g - 1, z - 3, x + 3, g, z + 3, "minecraft:packed_mud");
            c.fill(x - 3, g + h + 2, z - 3, x + 3, g + 12, z + 3, "minecraft:air");
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                for (int y = g + 1; y <= g + h; y++) c.set(x + dx, y, z + dz, edge || y == g + 4 ? wall : "minecraft:air");
                c.set(x + dx, g + h + 1, z + dz, seed % 2 == 0 ? "minecraft:spruce_slab[type=bottom]"
                        : "minecraft:mud_brick_slab[type=bottom]");
            }
            // Porta aberta, uma janelinha, cama e barril: casa cheia e pobre.
            c.set(x, g + 1, z + 3, "minecraft:air");
            c.set(x, g + 2, z + 3, "minecraft:air");
            c.set(x - 3, g + 2, z, "minecraft:air");
            c.set(x + 2, g + 1, z - 2, "minecraft:barrel[facing=up]");
            c.set(x - 2, g + 1, z - 2, "minecraft:hay_block");
            c.set(x + 2, g + 3, z + 2, "minecraft:lantern[hanging=true]");
            if (seed % 3 == 0) {
                String[] cloth = {"minecraft:white_wool", "minecraft:red_wool", "minecraft:light_blue_wool"};
                c.set(x + 4, g + 3, z, cloth[seed % 3]);
            }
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
}
