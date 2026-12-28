package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;

/**
 * Templo Yak. Dos livros: feito de pedras escuras, quase uma extensão da montanha, com torres
 * espiraladas, bandeiras azuis e douradas, colunas esculpidas, enormes portões de bronze, paredes
 * cobertas de runas que brilham, esculturas, vitrais e fontes onde se treina em silêncio. Chega-se a
 * ele por uma escada de pedra. Planta, medidas e materiais são adaptações de gameplay.
 */
final class YakTempleStructures {
    private YakTempleStructures() { }

    private static final String DARK = "minecraft:deepslate_bricks", CARVED = "minecraft:chiseled_deepslate",
            STONE = "minecraft:polished_blackstone_bricks", RUNE = "minecraft:verdant_froglight",
            BRONZE = "minecraft:waxed_cut_copper";

    static void render(Canvas city) {
        Canvas c = city;
        int tx = CityRelief.YAK_X, tz = CityRelief.YAK_Z;
        int b = c.ground(tx, tz);
        if (b == Integer.MIN_VALUE) return;
        stair(c, b);
        gates(c, tx, tz, b);
        hall(c, tx, tz, b);
        for (int x : new int[]{-26, 14}) for (int z : new int[]{-20, 20}) spiralTower(c, tx + x, tz + z, b);
        for (int x : new int[]{24, 33}) for (int z : new int[]{-24, 24}) NorthAcademyStructures.flag(c, tx + x, b, tz + z);
    }

    /** Escada de pedra da aldeia dos templos até o patamar, e o caminho que leva até ela. */
    private static void stair(Canvas c, int top) {
        int tz = CityRelief.YAK_Z, from = -300, to = CityRelief.YAK_X + 37;
        int foot = c.ground(from, tz);
        if (foot == Integer.MIN_VALUE) return;
        int run = from - to;
        for (int i = 0; i <= run; i++) for (int dz = -3; dz <= 3; dz++) {
            int x = from - i, z = tz + dz, y = foot - 1 + (top - foot) * i / run;
            if (!c.sees(x, z)) continue;
            int ground = c.ground(x, z) - 1;
            if (Math.abs(dz) == 3) {
                c.fill(x, Math.min(ground, y), z, x, y, z, STONE);
                c.set(x, y + 1, z, "minecraft:polished_blackstone_brick_wall");
                if (i % 6 == 3) c.set(x, y + 2, z, "minecraft:soul_lantern");
            } else {
                c.set(x, y + 1, z, "minecraft:polished_blackstone_brick_stairs[facing=west]");
                c.fill(x, Math.min(ground, y), z, x, y, z, STONE);
                c.fill(x, y + 2, z, x, y + 8, z, "minecraft:air");
            }
        }
        c.pave(from, tz - 2, -218, tz + 2, "minecraft:cobblestone");
    }

    private static void gates(Canvas c, int tx, int tz, int b) {
        int x = tx + 14;
        for (int side : new int[]{-1, 1}) {
            c.fill(x, b, tz + side * 4, x + 1, b + 10, tz + side * 5, "minecraft:waxed_oxidized_cut_copper");
            // Folhas do portão abertas para dentro, com as inscrições.
            for (int i = 1; i <= 3; i++)
                c.fill(x - i, b + 1, tz + side * 4, x - i, b + 8, tz + side * 4, i == 2 ? "minecraft:waxed_chiseled_copper" : BRONZE);
        }
        c.fill(x, b + 10, tz - 3, x + 1, b + 11, tz + 3, BRONZE);
        for (int z = -3; z <= 3; z++) c.fill(x, b + 1, tz + z, x + 1, b + 9, tz + z, "minecraft:air");
        for (int i = 2; i <= 20; i += 6) for (int side : new int[]{-1, 1}) {
            // Colunas esculpidas do adro.
            c.set(x + i, b, tz + side * 8, STONE);
            c.fill(x + i, b + 1, tz + side * 8, x + i, b + 6, tz + side * 8, "minecraft:polished_basalt[axis=y]");
            c.set(x + i, b + 3, tz + side * 8, CARVED);
            c.set(x + i, b + 7, tz + side * 8, CARVED);
            c.set(x + i, b + 8, tz + side * 8, "minecraft:soul_lantern");
        }
        c.set(x + 3, b, tz + 6, "minecraft:spruce_sign[rotation=12]#Templo Yak");
        for (int px = x + 1; px <= x + 22; px++) for (int z = -12; z <= 12; z++)
            c.set(px, b - 1, tz + z, Math.abs(z) <= 3 ? STONE : "minecraft:deepslate_tiles");
    }

    private static void hall(Canvas c, int tx, int tz, int b) {
        int x0 = tx - 26, x1 = tx + 14, z0 = tz - 20, z1 = tz + 20, h = 14;
        int cx = tx - 6;
        // Fonte central e quatro menores: água parada dentro de bordas de pedra.
        fountain(c, cx, tz, b, 4);
        for (int x : new int[]{tx - 19, tx + 7}) for (int z : new int[]{tz - 13, tz + 13}) fountain(c, x, z, b, 2);
        for (int x = tx - 20; x <= tx + 8; x += 7) for (int z : new int[]{tz - 8, tz + 8}) {
            c.fill(x, b + 1, z, x, b + h - 1, z, "minecraft:polished_basalt[axis=y]");
            c.set(x, b + 2, z, CARVED);
            c.set(x, b + 3, z, CARVED);
            c.set(x + 1, b + 4, z, "minecraft:soul_wall_torch[facing=east]");
        }
        // Almofadas de meditação.
        for (int x = -3; x <= 3; x += 3) for (int z : new int[]{-6, 6}) c.set(cx + x, b + 1, tz + z, "minecraft:blue_carpet");
        // A grande escultura sentada ao fundo, ladeada de braseiros.
        c.fill(x0 + 2, b + 1, tz - 3, x0 + 4, b + 2, tz + 3, STONE);
        c.fill(x0 + 2, b + 3, tz - 2, x0 + 3, b + 7, tz + 2, "minecraft:polished_deepslate");
        c.fill(x0 + 2, b + 8, tz - 1, x0 + 3, b + 10, tz + 1, "minecraft:polished_deepslate");
        c.set(x0 + 4, b + 3, tz - 2, "minecraft:polished_deepslate");
        c.set(x0 + 4, b + 3, tz + 2, "minecraft:polished_deepslate");
        c.set(x0 + 4, b + 9, tz, "minecraft:gold_block");
        for (int z : new int[]{-6, 6}) {
            c.set(x0 + 3, b + 1, tz + z, CARVED);
            c.set(x0 + 3, b + 2, tz + z, "minecraft:soul_campfire");
        }
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (!c.sees(x, z)) continue;
            boolean side = x == x0 || x == x1, end = z == z0 || z == z1;
            // Piso com mosaico em anéis.
            int ring = (int) Math.hypot(x - cx, z - tz);
            c.set(x, b, z, ring % 7 == 5 ? CARVED : ring % 7 == 6 ? STONE : "minecraft:deepslate_tiles");
            if (!side && !end) continue;
            int along = end ? x - x0 : z - z0;
            for (int y = 1; y <= h; y++) {
                String id = DARK;
                if (along % 8 == 0) id = STONE;
                else if (along % 8 >= 3 && along % 8 <= 5 && y >= 6 && y <= 11)
                    id = (y + along) % 3 == 0 ? "minecraft:yellow_stained_glass_pane" : "minecraft:blue_stained_glass_pane";
                else if ((y == 4 || y == 13) && along % 4 == 2) id = RUNE;
                else if (y == 3 || y == 5 || y == 12) id = CARVED;
                c.set(x, b + y, z, id);
            }
        }
        // Telhado em degraus, com lanternas penduradas por dentro.
        for (int step = 0; step <= 9; step++) {
            int ax = x0 - 1 + step * 2, bx = x1 + 1 - step * 2, az = z0 - 1 + step * 2, bz = z1 + 1 - step * 2;
            if (ax > bx || az > bz) break;
            int y = b + h + 1 + step;
            for (int x = ax; x <= bx; x++) for (int z = az; z <= bz; z++)
                if (x - ax < 2 || bx - x < 2 || z - az < 2 || bz - z < 2 || step == 9) c.set(x, y, z, "minecraft:deepslate_tiles");
        }
        for (int x = tx - 16; x <= tx + 4; x += 10) for (int z : new int[]{-3, 3}) {
            c.fill(x, b + h - 1, tz + z, x, b + h + 6, tz + z, "minecraft:chain");
            c.set(x, b + h - 2, tz + z, "minecraft:soul_lantern[hanging=true]");
        }
    }

    private static void fountain(Canvas c, int x, int z, int b, int r) {
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            double d = Math.hypot(dx, dz);
            if (d > r + 0.4) continue;
            if (d > r - 0.8) c.set(x + dx, b + 1, z + dz, "minecraft:polished_blackstone_brick_slab[type=bottom]");
            else if (dx != 0 || dz != 0) c.set(x + dx, b + 1, z + dz, "minecraft:water");
        }
        c.fill(x, b + 1, z, x, b + (r > 2 ? 4 : 2), z, CARVED);
        c.set(x, b + (r > 2 ? 5 : 3), z, "minecraft:soul_lantern");
    }

    /** Torre redonda com uma faixa de bronze que a envolve subindo em espiral. */
    private static void spiralTower(Canvas c, int x, int z, int b) {
        int r = 4, height = 27;
        for (int dx = -r - 1; dx <= r + 1; dx++) for (int dz = -r - 1; dz <= r + 1; dz++) {
            if (!c.sees(x + dx, z + dz)) continue;
            double d = Math.hypot(dx, dz), angle = Math.atan2(dz, dx) / (2 * Math.PI) + 0.5;
            for (int y = 0; y <= height; y++) {
                double turn = (y / 11.0 - angle) % 1.0;
                if (turn < 0) turn += 1;
                if (d <= r + 1.3 && d > r + 0.35 && turn < 0.13) c.set(x + dx, b + y, z + dz, BRONZE);
                else if (d <= r + 0.35 && d > r - 0.7)
                    c.set(x + dx, b + y, z + dz, y % 7 == 4 && (dx == 0 || dz == 0) ? "minecraft:yellow_stained_glass" : DARK);
            }
        }
        // Coruchéu também torcido.
        for (int step = 0; step <= 10; step++) {
            double rr = r + 0.6 - step * 0.48;
            int n = (int) Math.max(1, Math.round(rr * 7));
            for (int i = 0; i < n; i++) {
                double a = i * 2 * Math.PI / n;
                c.set(x + (int) Math.round(Math.cos(a) * rr), b + height + 1 + step, z + (int) Math.round(Math.sin(a) * rr),
                        (i + step) % 4 == 0 ? BRONZE : "minecraft:deepslate_tiles");
            }
        }
        c.fill(x, b + height + 11, z, x, b + height + 15, z, "minecraft:spruce_fence");
        c.fill(x + 1, b + height + 14, z, x + 3, b + height + 15, z, "minecraft:blue_wool");
        c.fill(x + 1, b + height + 13, z, x + 2, b + height + 13, z, "minecraft:yellow_wool");
    }
}
