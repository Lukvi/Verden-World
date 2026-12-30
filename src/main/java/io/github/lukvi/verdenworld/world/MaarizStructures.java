package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Lugares de Maariz fora da muralha: o palácio do governante, em estilo colonial inspirado em Salvador, e a
 * fábrica de armas de fogo. A posição e o desenho são adaptações de gameplay.
 */
public final class MaarizStructures {
    public static final int PALACE_DX = 0, PALACE_DZ = -240, FACTORY_DX = 245, FACTORY_DZ = 60;

    private MaarizStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("maariz");
        if (city == null) return;
        Canvas palace = new Canvas(t, city.x + PALACE_DX, city.z + PALACE_DZ, minX, minZ, maxX, maxZ, out);
        if (!palace.outside(28)) palace(palace);
        Canvas factory = new Canvas(t, city.x + FACTORY_DX, city.z + FACTORY_DZ, minX, minZ, maxX, maxZ, out);
        if (!factory.outside(24)) factory(factory);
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

    private static void factory(Canvas c) {
        int g = c.ground(0, 0);
        if (g == Integer.MIN_VALUE) return;
        clear(c, 16, 13, g, 26);
        c.fill(-12, g, -8, 12, g, 8, "minecraft:stone_bricks");
        for (int x = -12; x <= 12; x++) for (int z = -8; z <= 8; z++) {
            boolean side = x == -12 || x == 12, end = z == -8 || z == 8;
            if (!side && !end) continue;
            int along = end ? x + 12 : z + 8;
            for (int y = g + 1; y <= g + 7; y++) {
                c.set(x, y, z, along % 6 == 0 ? "minecraft:polished_deepslate"
                        : along % 6 >= 2 && along % 6 <= 4 && y >= g + 3 && y <= g + 5
                        ? "minecraft:iron_bars" + (end ? "[east=true,west=true]" : "[north=true,south=true]")
                        : "minecraft:bricks");
            }
        }
        for (int step = 0; step < 4; step++) {
            c.fill(-13, g + 8 + step, -9 + step * 2, 13, g + 8 + step, 9 - step * 2, "minecraft:deepslate_tiles");
        }
        // Duas chaminés com fogo no alto: a fumaça marca a fábrica de longe.
        for (int x : new int[]{-9, 9}) {
            c.fill(x - 1, g + 1, -7, x + 1, g + 18, -5, "minecraft:bricks");
            c.set(x, g + 19, -6, "minecraft:campfire[facing=north,lit=true,signal_fire=true]");
        }
        c.fill(-2, g + 1, 8, 2, g + 4, 8, "minecraft:air");
        c.set(3, g + 3, 9, "minecraft:spruce_wall_sign[facing=south]" + CityStructures.SIGN + "Fábrica de|Armas|de Maariz");
        // Bancadas, fornalhas, bigornas, rebolos e caixas de pólvora.
        for (int x = -10; x <= 6; x += 4) {
            c.set(x, g + 1, -3, "minecraft:smithing_table");
            c.set(x + 1, g + 1, -3, "minecraft:anvil[facing=north]");
            c.set(x, g + 1, 3, "minecraft:grindstone[face=floor,facing=north]");
            c.set(x + 1, g + 1, 3, "minecraft:fletching_table");
        }
        for (int x = -6; x <= 6; x += 3) c.set(x, g + 1, -7, "minecraft:blast_furnace[facing=south,lit=true]");
        for (int z = -3; z <= 6; z += 2) {
            c.set(11, g + 1, z, "minecraft:barrel[facing=up]");
            c.set(-11, g + 1, z, "minecraft:barrel[facing=up]");
        }
        for (int x = -8; x <= 8; x += 8) {
            c.set(x, g + 6, 0, "minecraft:chain[axis=y]");
            c.set(x, g + 5, 0, "minecraft:lantern[hanging=true]");
        }
    }
}
