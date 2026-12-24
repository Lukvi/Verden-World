package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.List;

/**
 * Lugares do mapa que não tinham construção. Onde os livros descrevem (Grandeza, Motry, Casthiel,
 * Muzaloth, Maariz, Karamarraw) a descrição é seguida; plantas, medidas e materiais, e todos os
 * demais lugares, são adaptações de gameplay.
 */
public final class KingdomStructures {
    private KingdomStructures() { }

    /** Materiais de um estilo regional. */
    record Style(String wall, String frame, String roof, String floor, String road, String lamp, String cloth) { }

    static final Style NORTH = new Style("minecraft:stone_bricks", "minecraft:spruce_log", "minecraft:spruce_planks",
            "minecraft:spruce_planks", "minecraft:cobblestone", "minecraft:lantern", "minecraft:blue_wool");
    static final Style SOUTH = new Style("minecraft:bricks", "minecraft:oak_log", "minecraft:dark_oak_planks",
            "minecraft:oak_planks", "minecraft:gravel", "minecraft:lantern", "minecraft:green_wool");
    static final Style WEST = new Style("minecraft:cobbled_deepslate", "minecraft:dark_oak_log", "minecraft:dark_oak_planks",
            "minecraft:dark_oak_planks", "minecraft:coarse_dirt", "minecraft:soul_lantern", "minecraft:red_wool");
    static final Style EAST = new Style("minecraft:smooth_sandstone", "minecraft:stripped_acacia_log", "minecraft:terracotta",
            "minecraft:cut_sandstone", "minecraft:sandstone", "minecraft:lantern", "minecraft:orange_wool");
    static final Style FROST = new Style("minecraft:deepslate_bricks", "minecraft:spruce_log", "minecraft:snow_block",
            "minecraft:spruce_planks", "minecraft:cobblestone", "minecraft:soul_lantern", "minecraft:light_blue_wool");

    public static final List<String> IDS = List.of("grandeza", "motry", "templo_casthiel", "muzaloth", "torre_merlim",
            "muros_terror", "maariz", "ost_sirener", "chronyth", "minas_yettus", "suttbahr", "juttok", "oerr", "karamarraw");

    static Style styleFor(Location at) {
        String region = at.region;
        if (region.startsWith("Koold")) return FROST;
        if (region.startsWith("Veroogh")) return NORTH;
        if (region.startsWith("Nagdaar")) return WEST;
        if (region.startsWith("Yettus") || region.startsWith("Flerin")) return EAST;
        return SOUTH;
    }

    /** Estilo próprio de cada cidade, para os bairros novos combinarem com o que já existe. */
    static Style styleOf(Location at) {
        return switch (at.id) {
            case "veroogh" -> new Style("minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:purpur_block",
                    "minecraft:polished_diorite", "minecraft:polished_diorite", "minecraft:lantern", "minecraft:purple_wool");
            case "jord", "porto_jord" -> new Style("minecraft:deepslate_bricks", "minecraft:polished_blackstone", "minecraft:deepslate_tiles",
                    "minecraft:dark_oak_planks", "minecraft:cobblestone", "minecraft:lantern", "minecraft:green_wool");
            case "rodi" -> new Style("minecraft:bricks", "minecraft:stripped_oak_log", "minecraft:red_terracotta",
                    "minecraft:oak_planks", "minecraft:stone_bricks", "minecraft:lantern", "minecraft:yellow_wool");
            case "hjam" -> new Style("minecraft:sandstone", "minecraft:stripped_acacia_log", "minecraft:smooth_red_sandstone",
                    "minecraft:cut_sandstone", "minecraft:sandstone", "minecraft:lantern", "minecraft:orange_wool");
            case "okse", "villaes" -> new Style("minecraft:oak_planks", "minecraft:spruce_log", "minecraft:spruce_planks",
                    "minecraft:oak_planks", "minecraft:gravel", "minecraft:lantern", "minecraft:cyan_wool");
            default -> styleFor(at);
        };
    }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (String id : IDS) {
            Location at = terrain.byId.get(id);
            if (at == null) continue;
            Canvas c = new Canvas(terrain, at, minX, minZ, maxX, maxZ, out);
            if (c.outside(130)) continue;
            int base = c.ground(0, 0);
            if (base == Integer.MIN_VALUE) continue;
            Style style = styleFor(at);
            switch (id) {
                case "grandeza" -> grandeza(c, base);
                case "motry" -> motry(c, base);
                case "templo_casthiel" -> casthiel(c, base);
                case "muzaloth" -> mountainTower(c, base, 17, 62);
                case "torre_merlim" -> wizardTower(c, base);
                case "muros_terror" -> terrorFortress(c, base);
                case "maariz" -> pirateTown(c, base);
                case "ost_sirener" -> village(c, base, NORTH, 14);
                case "chronyth" -> arena(c, base);
                case "minas_yettus" -> mine(c, base);
                case "karamarraw" -> ruins(c, base);
                default -> village(c, base, style, 12);
            }
        }
    }

    // ------------------------------------------------------------------ peças comuns

    /** Casa com embasamento, pilares de madeira, janelas, porta ao sul e telhado em degraus. */
    static void house(Canvas c, int x, int z, int halfX, int halfZ, int height, Style s) {
        int base = c.ground(x, z);
        if (base == Integer.MIN_VALUE) return;
        int x0 = x - halfX, x1 = x + halfX, z0 = z - halfZ, z1 = z + halfZ;
        c.footing(x0, z0, x1, z1, base, "minecraft:cobblestone");
        c.fill(x0, base, z0, x1, base, z1, s.floor());
        int top = base + height;
        for (int y = base + 1; y <= top; y++) {
            for (int px = x0; px <= x1; px++) for (int side : new int[]{z0, z1}) {
                boolean door = side == z1 && Math.abs(px - x) <= 0 && y <= base + 2;
                boolean window = y == base + 2 && Math.abs(px - x) == halfX - 2;
                boolean post = px == x0 || px == x1;
                if (!door) c.set(px, y, side, post ? s.frame() : window ? "minecraft:glass" : y == top ? s.frame() : s.wall());
            }
            for (int pz = z0 + 1; pz < z1; pz++) for (int side : new int[]{x0, x1}) {
                boolean window = y == base + 2 && Math.abs(pz - z) <= 0;
                c.set(side, y, pz, window ? "minecraft:glass" : y == top ? s.frame() : s.wall());
            }
        }
        // Telhado de duas águas com beiral.
        for (int layer = 0; layer <= halfZ + 1; layer++) {
            int y = top + 1 + layer, a = z0 - 1 + layer, b = z1 + 1 - layer;
            c.fill(x0 - 1, y, a, x1 + 1, y, a, s.roof());
            c.fill(x0 - 1, y, b, x1 + 1, y, b, s.roof());
            if (a + 1 <= b - 1) for (int side : new int[]{x0, x1}) c.fill(side, y, a + 1, side, y, b - 1, s.wall());
        }
        // Interior: cama não é simulada; mesa, barril, fornalha e luz.
        c.set(x - halfX + 1, base + 1, z - halfZ + 1, "minecraft:barrel");
        c.set(x + halfX - 1, base + 1, z - halfZ + 1, "minecraft:furnace");
        c.set(x, base + 1, z - halfZ + 1, "minecraft:crafting_table");
        c.set(x + halfX - 1, base + 1, z + halfZ - 1, s.lamp());
        c.set(x + 1, base + 1, z1 + 1, "minecraft:barrel");
    }

    static void lampPost(Canvas c, int x, int z, Style s) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.fill(x, g, z, x, g + 2, z, "minecraft:spruce_fence");
        c.set(x, g + 3, z, s.lamp());
    }

    /** Muralha com ameias; o portão fica no meio do lado sul. */
    static void walls(Canvas c, int base, int halfX, int halfZ, int height, String block) {
        for (int side = 0; side < 4; side++) {
            boolean alongX = side < 2;
            int fixed = side == 0 ? -halfZ : side == 1 ? halfZ : side == 2 ? -halfX : halfX;
            int length = alongX ? halfX : halfZ;
            for (int i = -length; i <= length; i++) {
                for (int thick = -1; thick <= 1; thick++) {
                    int x = alongX ? i : fixed + thick, z = alongX ? fixed + thick : i;
                    boolean gate = side == 1 && Math.abs(i) <= 3;
                    if (!gate) c.footing(x, z, x, z, base, block);
                    for (int y = gate ? base + 6 : base; y < base + height; y++) c.set(x, y, z, block);
                    if (thick != 0 && Math.floorMod(i, 3) == 0) c.set(x, base + height, z, block);
                }
            }
        }
        for (int x : new int[]{-halfX, halfX}) for (int z : new int[]{-halfZ, halfZ})
            tower(c, x, z, base, 4, height + 6, block);
    }

    /** Torre oca quadrada de cantos chanfrados, com frestas, ameias e luz no topo. */
    static void tower(Canvas c, int x, int z, int base, int radius, int height, String block) {
        // Escada de mão antes dos pisos: na geração, o primeiro bloco colocado prevalece.
        for (int y = 1; y <= height; y++) c.set(x, base + y, z - radius + 1, "minecraft:ladder[facing=south]");
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            int corner = Math.abs(dx) + Math.abs(dz);
            if (corner > radius * 2 - 2) continue;
            boolean edge = Math.abs(dx) == radius || Math.abs(dz) == radius || corner == radius * 2 - 2;
            c.footing(x + dx, z + dz, x + dx, z + dz, base, block);
            c.set(x + dx, base, z + dz, block);
            for (int y = 1; y <= height; y++) {
                boolean slit = (dx == 0 || dz == 0) && y % 6 >= 3 && y % 6 <= 4;
                boolean door = dz == radius && Math.abs(dx) <= 1 && y <= 3;
                if (door) continue;
                if (edge) c.set(x + dx, base + y, z + dz, slit ? "minecraft:glass" : block);
                else if (y % 8 == 0) c.set(x + dx, base + y, z + dz, "minecraft:spruce_planks");
            }
            if (edge && Math.floorMod(dx + dz, 2) == 0) c.set(x + dx, base + height + 1, z + dz, block);
        }
        c.set(x, base + height - (height % 8) + 1, z, "minecraft:lantern");
    }

    static void village(Canvas c, int base, Style s, int count) {
        c.pave(-2, -55, 2, 55, s.road());
        c.pave(-55, -2, 55, 2, s.road());
        c.pave(-9, -9, 9, 9, s.road());
        int[][] lots = {{-18, -16}, {18, -16}, {-18, 17}, {18, 17}, {-36, -16}, {36, 17}, {36, -16}, {-36, 17},
                {-16, -38}, {16, 38}, {16, -38}, {-16, 38}, {-52, -16}, {52, 17}};
        for (int i = 0; i < Math.min(count, lots.length); i++)
            house(c, lots[i][0], lots[i][1], 5 + i % 2, 4, 4 + (i % 3 == 0 ? 1 : 0), s);
        // Poço da praça.
        c.fill(-2, base, -2, 2, base, 2, "minecraft:stone_bricks");
        c.set(0, base, 0, "minecraft:water_cauldron[level=3]");
        for (int x : new int[]{-2, 2}) c.fill(x, base + 1, 0, x, base + 3, 0, "minecraft:spruce_fence");
        c.fill(-2, base + 4, -1, 2, base + 4, 1, s.roof());
        for (int x : new int[]{-8, 8}) for (int z : new int[]{-8, 8}) lampPost(c, x, z, s);
    }

    // ------------------------------------------------------------------ lugares

    /** Vilarejo militar entre quatro muralhas: praça de pedra cinza riscada, sino de bronze e jaula. */
    private static void grandeza(Canvas c, int base) {
        walls(c, base, 52, 44, 11, "minecraft:stone_bricks");
        c.pave(-30, -22, 30, 22, "minecraft:polished_andesite");
        for (int line = -30; line <= 30; line += 10) c.pave(line, -22, line, 22, "minecraft:stone_bricks");
        for (int line = -22; line <= 22; line += 11) c.pave(-30, line, 30, line, "minecraft:stone_bricks");
        c.pave(-3, 22, 3, 60, "minecraft:cobblestone");
        for (int x : new int[]{-3, 3}) for (int z : new int[]{-2, 2}) {
            c.fill(x, base, z, x, base + 7, z, "minecraft:spruce_log");
            c.set(x, base + 8, z, "minecraft:iron_block");
        }
        c.fill(-3, base + 8, -2, 3, base + 8, 2, "minecraft:spruce_planks");
        c.set(0, base + 7, 0, "minecraft:gold_block");
        c.set(0, base + 6, 0, "minecraft:bell[attachment=ceiling]");
        // Jaula de grades grossas ao lado do sino.
        for (int x = 8; x <= 15; x++) for (int z = -4; z <= 3; z++) {
            boolean edge = x == 8 || x == 15 || z == -4 || z == 3;
            c.set(x, base, z, "minecraft:iron_block");
            if (edge && (x + z) % 2 == 0) c.fill(x, base + 1, z, x, base + 4, z, "minecraft:iron_bars");
            c.set(x, base + 5, z, "minecraft:iron_bars");
        }
        for (int x = -38; x <= 38; x += 19) {
            house(c, x, -33, 7, 5, 5, NORTH);
            if (x != 0) house(c, x, 32, 6, 4, 4, NORTH);
        }
        house(c, -41, 0, 6, 8, 5, NORTH);
        house(c, 41, 0, 6, 8, 5, NORTH);
        for (int x : new int[]{-28, 28}) for (int z : new int[]{-20, 20}) lampPost(c, x, z, NORTH);
    }

    /** Fortaleza esculpida na rocha: muralhas altas, torres e celas pequenas sem janela. */
    private static void motry(Canvas c, int base) {
        walls(c, base, 34, 30, 16, "minecraft:deepslate_bricks");
        c.pave(-31, -27, 31, 27, "minecraft:stone");
        tower(c, 0, -14, base, 8, 34, "minecraft:deepslate_bricks");
        for (int row : new int[]{6, 16}) for (int x = -28; x <= 22; x += 7) {
            c.fill(x, base, row, x + 6, base, row + 6, "minecraft:stone_bricks");
            c.fill(x, base + 1, row, x, base + 4, row + 6, "minecraft:deepslate_bricks");
            c.fill(x + 6, base + 1, row, x + 6, base + 4, row + 6, "minecraft:deepslate_bricks");
            c.fill(x, base + 1, row + 6, x + 6, base + 4, row + 6, "minecraft:deepslate_bricks");
            for (int bar = x + 1; bar <= x + 5; bar++)
                if (bar != x + 3) c.fill(bar, base + 1, row, bar, base + 3, row, "minecraft:iron_bars");
            c.fill(x, base + 4, row, x + 6, base + 4, row + 6, "minecraft:cobbled_deepslate");
            c.set(x + 1, base + 1, row + 5, "minecraft:hay_block");
        }
        for (int x : new int[]{-20, 20}) for (int z : new int[]{-20, 0}) lampPost(c, x, z, FROST);
    }

    /** Templo com colunata e, logo atrás, o cemitério De Tous Les Anges. */
    private static void casthiel(Canvas c, int base) {
        String stone = "minecraft:smooth_quartz";
        c.footing(-18, -6, 18, 38, base, "minecraft:stone_bricks");
        c.fill(-18, base, -6, 18, base, 38, stone);
        c.fill(-13, base + 1, 0, 13, base + 1, 32, "minecraft:polished_diorite");
        for (int y = base + 2; y <= base + 13; y++) {
            for (int x = -13; x <= 13; x++) if (Math.abs(x) > 2 || y > base + 8) c.set(x, y, 32, stone);
            for (int x = -13; x <= 13; x++) if (Math.abs(x) > 2 || y > base + 8) c.set(x, y, 0, stone);
            for (int z = 1; z < 32; z++) for (int x : new int[]{-13, 13}) {
                boolean window = z % 6 == 3 && y >= base + 5 && y <= base + 10;
                c.set(x, y, z, window ? "minecraft:light_blue_stained_glass" : stone);
            }
        }
        for (int z = 4; z <= 28; z += 6) for (int x : new int[]{-8, 8}) {
            c.fill(x, base + 2, z, x, base + 13, z, "minecraft:quartz_pillar");
            c.set(x, base + 2, z + 1, "minecraft:lantern");
        }
        for (int layer = 0; layer <= 13; layer++)
            for (int x : new int[]{-14 + layer, 14 - layer}) c.fill(x, base + 14 + layer / 2, -1, x, base + 14 + layer / 2, 33, "minecraft:waxed_cut_copper");
        c.fill(-3, base + 2, 3, 3, base + 2, 4, stone);
        c.set(0, base + 3, 3, "minecraft:gold_block");
        // Colunata diante da entrada sul.
        for (int x = -12; x <= 12; x += 6) c.fill(x, base + 1, 37, x, base + 10, 37, "minecraft:quartz_pillar");
        c.fill(-14, base + 11, 33, 14, base + 11, 38, stone);
        // Cemitério atrás do templo: lápides com brasões de metal escurecido.
        c.pave(-2, -52, 2, -7, "minecraft:gravel");
        for (int x = -24; x <= 24; x += 6) for (int z = -48; z <= -14; z += 7) {
            if (Math.abs(x) < 4) continue;
            int g = c.ground(x, z);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x, g, z, x, g + 1, z, "minecraft:stone_bricks");
            c.set(x, g + 2, z, "minecraft:iron_trapdoor");
            c.pave(x - 1, z + 1, x + 1, z + 2, "minecraft:coarse_dirt");
        }
        for (int z = -50; z <= -10; z += 2) for (int x : new int[]{-28, 28}) {
            int g = c.ground(x, z);
            if (g != Integer.MIN_VALUE) c.set(x, g, z, "minecraft:spruce_fence");
        }
        for (int z = -46; z <= -12; z += 12) for (int x : new int[]{-4, 4}) lampPost(c, x, z, NORTH);
    }

    /** Muzaloth: torre de blocos escuros, ameias, neve e janelas retangulares acesas. */
    private static void mountainTower(Canvas c, int base, int radius, int height) {
        String dark = "minecraft:deepslate_bricks";
        for (int step = 0; step < 5; step++) {
            int r = radius + 12 - step * 3;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++)
                if (x * x + z * z <= r * r) {
                    c.footing(x, z, x, z, base + step * 3, "minecraft:stone");
                    c.fill(x, base + step * 3, z, x, base + step * 3 + 2, z, step % 2 == 0 ? "minecraft:stone" : "minecraft:andesite");
                }
        }
        int top = base + 15;
        // Três corpos que afinam para o alto. Janelas primeiro, porque o primeiro bloco prevalece.
        int[] radii = {radius, radius - 4, radius - 8};
        int[] heights = {height / 2, height / 3, height / 4};
        int y0 = top;
        for (int body = 0; body < radii.length; body++) {
            int r = radii[body], h = heights[body];
            for (int y = y0 + 4; y < y0 + h - 3; y += 7)
                for (int i = -r + 3; i <= r - 4; i += 5)
                    for (int side : new int[]{-r, r}) {
                        String pane = Math.floorMod(i + y + side, 3) == 0 ? "minecraft:black_stained_glass" : "minecraft:orange_stained_glass";
                        if (!(body == 0 && side == r && Math.abs(i) <= 2 && y < y0 + 5)) c.fill(i, y, side, i + 1, y + 2, side, pane);
                        c.fill(side, y, i, side, y + 2, i + 1, pane);
                    }
            tower(c, 0, 0, y0, r, h, dark);
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++)
                if (Math.abs(x) + Math.abs(z) < r * 2 - 2) c.set(x, y0 + h + 1, z, "minecraft:snow[layers=2]");
            y0 += h;
        }
    }

    private static void wizardTower(Canvas c, int base) {
        tower(c, 0, 0, base, 7, 46, "minecraft:stone_bricks");
        for (int layer = 0; layer <= 8; layer++) {
            int r = 8 - layer;
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++)
                if (Math.max(Math.abs(x), Math.abs(z)) == r && Math.abs(x) + Math.abs(z) <= r * 2 - 1)
                    c.fill(x, base + 48 + layer * 2, z, x, base + 49 + layer * 2, z, "minecraft:purple_concrete");
        }
        c.set(0, base + 66, 0, "minecraft:amethyst_block");
        c.pave(-2, 8, 2, 40, "minecraft:cobblestone");
    }

    private static void terrorFortress(Canvas c, int base) {
        walls(c, base, 70, 56, 18, "minecraft:polished_blackstone_bricks");
        tower(c, 0, -26, base, 11, 40, "minecraft:polished_blackstone_bricks");
        c.pave(-4, -14, 4, 62, "minecraft:polished_blackstone");
        for (int x : new int[]{-40, 40}) for (int z : new int[]{-28, 24}) house(c, x, z, 9, 6, 6, WEST);
        for (int x : new int[]{-9, 9}) for (int z = 0; z <= 48; z += 12) {
            lampPost(c, x, z, WEST);
            int g = c.ground(x, z + 4);
            if (g != Integer.MIN_VALUE) {
                c.fill(x, g, z + 4, x, g + 7, z + 4, "minecraft:dark_oak_fence");
                c.fill(x, g + 5, z + 5, x, g + 7, z + 6, "minecraft:red_wool");
            }
        }
    }

    /** Ilha dos piratas: casario de madeira, taverna grande e cais cheio de embarcações. */
    private static void pirateTown(Canvas c, int base) {
        Style s = new Style("minecraft:spruce_planks", "minecraft:dark_oak_log", "minecraft:dark_oak_planks",
                "minecraft:spruce_planks", "minecraft:coarse_dirt", "minecraft:lantern", "minecraft:black_wool");
        village(c, base, s, 10);
        house(c, 0, -26, 12, 8, 6, s);
        c.fill(-3, base + 7, -17, 3, base + 8, -17, "minecraft:red_wool");
        // Cais: passarela que segue até encontrar o mar, a leste.
        int shore = -1;
        for (int x = 40; x <= 2000 && shore < 0; x += 4) if (c.ground(x, 0) == Integer.MIN_VALUE) shore = x;
        if (shore > 0 && shore < 110) {
            int deck = VerdenTerrain.SEA + 1;
            c.fill(shore - 6, deck, -3, shore + 18, deck, 3, "minecraft:spruce_planks");
            for (int x = shore; x <= shore + 18; x += 6) for (int z : new int[]{-3, 3}) {
                c.fill(x, deck - 8, z, x, deck - 1, z, "minecraft:spruce_log");
                c.set(x, deck + 1, z, "minecraft:spruce_fence");
                c.set(x, deck + 2, z, "minecraft:lantern");
            }
        }
    }

    private static void arena(Canvas c, int base) {
        int outer = 46;
        for (int x = -outer; x <= outer; x++) for (int z = -outer; z <= outer; z++) {
            double d = Math.hypot(x, z);
            if (d > outer + 0.5) continue;
            if (d <= 24) { c.pave(x, z, x, z, "minecraft:sand"); continue; }
            boolean passage = Math.abs(x) <= 2 || Math.abs(z) <= 2;
            int tier = (int) ((d - 24) / 3);
            int top = base + 2 + tier;
            c.footing(x, z, x, z, base, "minecraft:stone_bricks");
            for (int y = passage ? base + 4 : base; y <= top; y++) c.set(x, y, z, "minecraft:stone_bricks");
            if (d > outer - 2) c.fill(x, top + 1, z, x, top + (Math.floorMod(x + z, 6) < 3 ? 7 : 4), z, "minecraft:stone_bricks");
        }
        for (int[] p : new int[][]{{0, -23}, {0, 23}, {-23, 0}, {23, 0}}) lampPost(c, p[0], p[1], NORTH);
    }

    private static void mine(Canvas c, int base) {
        for (int x = -12; x <= 12; x++) for (int z = -22; z <= -6; z++) {
            int rise = Math.max(0, 11 - Math.abs(x) / 2 - Math.abs(z + 14) / 2);
            boolean adit = Math.abs(x) <= 2;
            c.footing(x, z, x, z, base, "minecraft:terracotta");
            for (int y = 0; y <= rise; y++)
                if (!adit || y > 4) c.set(x, base + y, z, (x + y) % 5 == 0 ? "minecraft:andesite" : "minecraft:terracotta");
        }
        for (int z = -20; z <= -5; z += 5) {
            for (int x : new int[]{-3, 3}) c.fill(x, base, z, x, base + 4, z, "minecraft:spruce_log");
            c.fill(-3, base + 5, z, 3, base + 5, z, "minecraft:spruce_log");
            c.set(-2, base, z, "minecraft:lantern");
        }
        for (int z = -18; z <= 18; z++) c.set(0, base, z, "minecraft:rail");
        for (int[] p : new int[][]{{-8, 2}, {-10, 4}, {9, 8}, {11, 3}}) {
            int g = c.ground(p[0], p[1]);
            if (g != Integer.MIN_VALUE) c.fill(p[0], g, p[1], p[0] + 1, g + 1, p[1] + 1, "minecraft:barrel");
        }
        house(c, -22, 14, 6, 4, 4, EAST);
        house(c, 22, 14, 6, 4, 4, EAST);
    }

    /** Karamarraw: ruínas entre rochas e árvores retorcidas; nada habitado. */
    private static void ruins(Canvas c, int base) {
        // Morros de rocha.
        for (int[] hill : new int[][]{{-28, -20, 16}, {30, 12, 20}, {-8, 34, 12}}) {
            int r = hill[2];
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                int rise = (int) (r * 0.9 - Math.hypot(x, z) * 0.9) + Math.floorMod(x * 5 + z * 3, 3) - 1;
                int g = c.ground(hill[0] + x, hill[1] + z);
                if (rise >= 0 && g != Integer.MIN_VALUE)
                    c.fill(hill[0] + x, g, hill[1] + z, hill[0] + x, g + rise, hill[1] + z,
                            Math.floorMod(x + z * 7, 5) == 0 ? "minecraft:blackstone" : "minecraft:stone");
            }
        }
        for (int i = 0; i < 160; i++) {
            int x = Math.floorMod(i * 47, 121) - 60, z = Math.floorMod(i * 61, 113) - 56;
            int g = c.ground(x, z);
            if (g == Integer.MIN_VALUE) continue;
            if (i % 3 == 0) { // árvore seca retorcida
                c.fill(x, g, z, x, g + 3, z, "minecraft:dark_oak_log");
                c.fill(x + 1, g + 3, z, x + 1, g + 5, z, "minecraft:dark_oak_log");
                c.set(x + 2, g + 5, z, "minecraft:dark_oak_log");
                c.set(x - 1, g + 3, z, "minecraft:dark_oak_log");
            } else if (i % 3 == 1) { // rocha
                c.fill(x - 1, g, z - 1, x + 1, g + 1, z + 1, "minecraft:blackstone");
                c.set(x, g + 2, z, "minecraft:blackstone");
            } else if (i % 9 == 2) { // pilar quebrado
                c.fill(x, g, z, x, g + 1 + i % 5, z, "minecraft:mossy_stone_bricks");
            }
        }
    }
}
