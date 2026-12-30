package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Lugares de "Prelúdio e Agouro" que ainda não existiam no mundo. A posição exata e as medidas são
 * adaptações de gameplay.
 *
 * <p>Taverna Aldiva, numa clareira da Floresta Brottus: dois andares de madeira, telhado coberto de
 * musgo, janelas pequenas com cortinas de linho, chaminé, letreiro dourado, a pequena escadaria, o
 * sino na porta, o balcão com muitas bebidas, mesas em desordem, candelabros e a sala do mapa em
 * cima.</p>
 *
 * <p>Mansão de Beric Greyridge, no frio de Koold: madeira escura e pedra, telhado inclinado, colunas
 * na entrada, vitrais escurecidos, porta de ferro, escadaria de pedra, tapeçarias, muitos quartos com
 * camas de dossel e o salão de baile de colunas brancas e luz azulada. Os fundos ficaram queimados
 * pelo incêndio da noite do baile.</p>
 *
 * <p>Aqui o último bloco escrito vale: primeiro se limpa a área, depois se constrói.</p>
 */
public final class BookLandmarksStructures {
    private BookLandmarksStructures() { }

    /** Deslocamento de cada lugar em relação à localidade do mapa. */
    public static final int ALDIVA_DX = 200, ALDIVA_DZ = 150, MANSION_DX = 260, MANSION_DZ = -200;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Canvas inn = canvas(t, "floresta_brottus", ALDIVA_DX, ALDIVA_DZ, minX, minZ, maxX, maxZ, out);
        if (inn != null && !inn.outside(36)) aldiva(inn);
        Canvas manor = canvas(t, "koold", MANSION_DX, MANSION_DZ, minX, minZ, maxX, maxZ, out);
        if (manor != null && !manor.outside(56)) mansion(manor);
    }

    private static Canvas canvas(VerdenTerrain t, String id, int dx, int dz, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get(id);
        if (at == null) return null;
        return new Canvas(t, at.x + dx, at.z + dz, minX, minZ, maxX, maxZ, out);
    }

    /** Aplaina o chão e tira árvores e encosta de cima da área do prédio. */
    private static void clearing(Canvas c, int hx, int hz, int base, int height, String top) {
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            if (!c.sees(x, z)) continue;
            int ground = c.terrain.sample(c.cx + x, c.cz + z).surface;
            for (int y = Math.min(ground, base - 2); y < base - 1; y++) c.set(x, y, z, "minecraft:dirt");
            c.set(x, base - 1, z, top);
            for (int y = base; y <= Math.max(base + height, ground + 8); y++) c.set(x, y, z, "minecraft:air");
        }
    }

    private static void door(Canvas c, int x, int y, int z, String wood, String facing, String hinge) {
        String id = "minecraft:" + wood + "_door[facing=" + facing + ",hinge=" + hinge + ",open=false,powered=false,half=";
        c.set(x, y, z, id + "lower]");
        c.set(x, y + 1, z, id + "upper]");
    }

    private static String sign(String wood, String facing, String text) {
        return "minecraft:" + wood + "_wall_sign[facing=" + facing + "]" + CityStructures.SIGN + text;
    }

    private static void chandelier(Canvas c, int x, int ceiling, int z, int drop, String lantern) {
        for (int i = 1; i < drop; i++) c.set(x, ceiling - i, z, "minecraft:chain[axis=y]");
        c.set(x, ceiling - drop, z, "minecraft:" + lantern + "[hanging=true]");
    }

    // ---------------------------------------------------------------- Taverna Aldiva

    private static void aldiva(Canvas c) {
        int ground = c.ground(0, 0);
        if (ground == Integer.MIN_VALUE) return;
        clearing(c, 26, 24, ground, 22, "minecraft:grass_block");
        int b = ground + 2, up = b + 6, top = up + 6, x0 = -11, x1 = 11, z0 = -8, z1 = 8;
        // Embasamento de pedra e os dois pisos.
        c.fill(x0, ground - 1, z0, x1, b - 1, z1, "minecraft:cobblestone");
        c.fill(x0, b, z0, x1, b, z1, "minecraft:spruce_planks");
        c.fill(x0, up, z0, x1, up, z1, "minecraft:spruce_planks");
        // Paredes de madeira com vigas aparentes e janelas pequenas, de cortina de linho.
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean side = x == x0 || x == x1, end = z == z0 || z == z1;
            if (!side && !end) continue;
            int along = end ? x - x0 : z - z0;
            for (int y = b + 1; y < top; y++) {
                int level = (y - b) % 6;
                String id = (side && end) || along % 5 == 0 ? "minecraft:stripped_spruce_log[axis=y]"
                        : level == 0 ? "minecraft:stripped_spruce_wood"
                        : along % 5 == 2 && (level == 2 || level == 3) ? "minecraft:glass_pane"
                        : "minecraft:oak_planks";
                c.set(x, y, z, id);
                if (id.equals("minecraft:glass_pane") && level == 3)
                    c.set(x + (x == x0 ? 1 : x == x1 ? -1 : 0), y + 1, z + (z == z0 ? 1 : z == z1 ? -1 : 0),
                            "minecraft:white_wall_banner[facing=" + (x == x0 ? "east" : x == x1 ? "west"
                                    : z == z0 ? "south" : "north") + "]");
            }
        }
        // Telhado de duas águas tomado de musgo.
        for (int i = 0; i <= 9; i++) {
            int zn = z0 - 1 + i, zs = z1 + 1 - i, y = top + i;
            for (int x = x0 - 1; x <= x1 + 1; x++) {
                boolean moss = Math.floorMod(x * 7 + i * 13, 5) == 0;
                if (i < 9) {
                    c.set(x, y, zn, moss ? "minecraft:mossy_cobblestone_stairs[facing=south]" : "minecraft:dark_oak_stairs[facing=south]");
                    c.set(x, y, zs, moss ? "minecraft:mossy_cobblestone_stairs[facing=north]" : "minecraft:dark_oak_stairs[facing=north]");
                    if (moss) { c.set(x, y + 1, zn, "minecraft:moss_carpet"); c.set(x, y + 1, zs, "minecraft:moss_carpet"); }
                } else c.set(x, y, zn, "minecraft:dark_oak_slab[type=bottom]");
            }
            for (int z = zn + 1; z < zs; z++) for (int x : new int[]{x0, x1}) c.set(x, y, z, "minecraft:spruce_planks");
        }
        // Escadaria da entrada e porta dupla, com o sino que tilinta.
        for (int step = 1; step <= 2; step++) for (int x = -2; x <= 2; x++) {
            c.fill(x, ground - 1, z1 + step, x, b - step - 1, z1 + step, "minecraft:cobblestone");
            c.set(x, b - step + 1, z1 + step, "minecraft:cobblestone_stairs[facing=north]");
        }
        door(c, 0, b + 1, z1, "spruce", "north", "left");
        door(c, 1, b + 1, z1, "spruce", "north", "right");
        c.set(-1, b + 3, z1 - 1, "minecraft:bell[attachment=single_wall,facing=south]");
        c.set(0, b + 4, z1 + 1, sign("birch", "south", "~ Taverna ~|Aldiva"));
        for (int x : new int[]{-3, 4}) {
            c.set(x, b + 3, z1 + 1, "minecraft:yellow_wall_banner[facing=south]");
        }
        // O balcão, a prateleira de bebidas e os bancos.
        for (int x = x0 + 3; x <= -2; x++) {
            c.set(x, b + 1, z0 + 4, "minecraft:stripped_dark_oak_log[axis=x]");
            if (x % 2 == 0) c.set(x, b + 1, z0 + 5, "verden_world:tavern_stool");
            c.set(x, b + 2, z0 + 4, x % 3 == 0 ? "verden_world:canecas" : x % 3 == -1 ? "minecraft:candle[candles=2,lit=true]" : "minecraft:air");
            c.set(x, b + 1, z0 + 1, "minecraft:barrel[facing=south]");
            c.set(x, b + 2, z0 + 1, x % 2 == 0 ? "minecraft:brewing_stand" : "handcrafted:berry_jam_jar[facing=south,jars=3]");
            c.set(x, b + 3, z0 + 1, "minecraft:spruce_trapdoor[facing=south,half=bottom,open=false]");
            c.set(x, b + 4, z0 + 1, "handcrafted:terracotta_cup[facing=south,pieces=" + (2 + Math.floorMod(x, 4)) + "]");
        }
        // Lareira na parede oeste, com a chaminé atravessando o telhado.
        for (int y = b + 1; y <= top + 10; y++) for (int z = -1; z <= 1; z++) c.set(x0 - 1, y, z, "minecraft:cobblestone");
        c.set(x0, b + 1, 0, "minecraft:campfire[lit=true,facing=east]");
        c.set(x0, b + 2, 0, "minecraft:air");
        for (int z : new int[]{-1, 1}) for (int y = b + 1; y <= b + 2; y++) c.set(x0, y, z, "minecraft:cobblestone");
        c.fill(x0, b + 3, -1, x0, b + 3, 1, "minecraft:stone_bricks");
        c.set(x0 - 1, top + 11, 0, "minecraft:campfire[lit=true,facing=east]");
        // Mesas e cadeiras em desordem.
        int[][] tables = {{-7, 2}, {-3, 4}, {3, -3}, {7, 1}, {2, 3}, {7, -5}};
        for (int i = 0; i < tables.length; i++) {
            int x = tables[i][0], z = tables[i][1];
            c.set(x, b + 1, z, "verden_world:tavern_table");
            if (i % 2 == 0) c.set(x, b + 2, z, "verden_world:canecas");
            c.set(x - 1, b + 1, z + (i % 3 == 0 ? 1 : 0), "handcrafted:oak_chair[facing=east]");
            c.set(x + 1, b + 1, z - (i % 3 == 1 ? 1 : 0), "handcrafted:spruce_chair[facing=west]");
            if (i % 2 == 1) c.set(x, b + 1, z + 1, "verden_world:tavern_stool");
        }
        for (int x : new int[]{-6, 5}) chandelier(c, x, up, 0, 2, "lantern");
        // Escada encostada na parede leste.
        for (int i = 0; i < 6; i++) {
            int z = 4 - i;
            c.set(x1 - 1, up, z, "minecraft:air");
            c.fill(x1 - 1, b + 1, z, x1 - 1, b + i, z, "minecraft:spruce_planks");
            c.set(x1 - 1, b + i + 1, z, "minecraft:spruce_stairs[facing=north]");
        }
        // Em cima: a sala da grande mesa do mapa, atrás de uma porta, e dois quartos.
        c.fill(-1, up + 1, z0 + 1, -1, up + 5, z1 - 1, "minecraft:spruce_planks");
        door(c, -1, up + 1, 0, "dark_oak", "west", "left");
        for (int x = -8; x <= -4; x++) for (int z = -1; z <= 1; z++)
            c.set(x, up + 1, z, x == -6 && z == 0 ? "verden_world:mesa_mapas" : "minecraft:dark_oak_slab[type=top]");
        for (int x = -7; x <= -5; x += 2) {
            c.set(x, up + 2, 1, "minecraft:candle[candles=3,lit=true]");
            c.set(x, up + 1, -3, "handcrafted:dark_oak_chair[facing=south]");
            c.set(x, up + 1, 3, "handcrafted:dark_oak_chair[facing=north]");
        }
        chandelier(c, -6, top, 0, 2, "lantern");
        c.fill(0, up + 1, -1, x1 - 3, up + 5, -1, "minecraft:spruce_planks");
        for (int[] room : new int[][]{{z0 + 1, -5}, {z1 - 1, 4}}) {
            c.set(5, up + 1, room[0], "minecraft:red_bed[facing=" + (room[0] < 0 ? "north" : "south") + ",part=head]");
            c.set(5, up + 1, room[0] + (room[0] < 0 ? 1 : -1), "minecraft:red_bed[facing=" + (room[0] < 0 ? "north" : "south") + ",part=foot]");
            c.set(7, up + 1, room[0], "minecraft:chest[facing=" + (room[0] < 0 ? "south" : "north") + "]"
                    + CastleStructures.LOOT + "verden_world:chests/bedroom");
            c.set(3, up + 1, room[0], "minecraft:lantern[hanging=false]");
        }
        c.fill(x0 + 1, top, z0 + 1, x1 - 1, top, z1 - 1, "minecraft:spruce_planks");
        // Trilha de terra batida pela clareira.
        for (int z = z1 + 3; z <= 24; z++) c.fill(-1, ground - 1, z, 1, ground - 1, z, "minecraft:dirt_path");
    }

    // ---------------------------------------------------------------- Mansão de Beric Greyridge

    private static void mansion(Canvas c) {
        int ground = c.ground(0, 0);
        if (ground == Integer.MIN_VALUE) return;
        clearing(c, 44, 40, ground, 46, "minecraft:snow_block");
        int b = ground, up = b + 9, top = b + 18, x0 = -32, x1 = 32, z0 = -23, z1 = 21;
        c.fill(x0, b - 1, z0, x1, b, z1, "minecraft:stone_bricks");
        c.fill(x0 + 1, b, z0 + 1, x1 - 1, b, z1 - 1, "minecraft:polished_andesite");
        for (int[] wing : new int[][]{{x0 + 1, -22}, {22, x1 - 1}})
            c.fill(wing[0], up, z0 + 1, wing[1], up, z1 - 1, "minecraft:dark_oak_planks");
        c.fill(-21, up, 7, 21, up, z1 - 1, "minecraft:dark_oak_planks");
        // Paredes: pedra embaixo, madeira escura em cima, janelas altas de vitral escuro.
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            boolean side = x == x0 || x == x1, end = z == z0 || z == z1;
            if (!side && !end || !c.sees(x, z)) continue;
            int along = end ? x - x0 : z - z0;
            for (int y = b + 1; y <= top; y++) {
                int level = (y - b) % 9;
                String id = (side && end) || along % 6 == 0 ? "minecraft:dark_oak_log[axis=y]"
                        : (along % 6 == 3 || along % 6 == 2 || along % 6 == 4) && level >= 2 && level <= 6 ? "minecraft:gray_stained_glass_pane"
                        : y <= up ? "minecraft:stone_bricks" : "minecraft:dark_oak_planks";
                c.set(x, y, z, id);
            }
        }
        // Telhado muito inclinado, carregado de neve.
        for (int i = 0; i <= 23; i++) {
            int zn = z0 - 1 + i, zs = z1 + 1 - i, y = top + 1 + i * 3 / 4;
            for (int x = x0 - 1; x <= x1 + 1; x++) for (int z : new int[]{zn, zs}) {
                c.set(x, y, z, "minecraft:deepslate_tiles");
                c.set(x, y - 1, z, "minecraft:deepslate_tiles");
                if (Math.floorMod(x + z * 3, 3) != 0) c.set(x, y + 1, z, "minecraft:snow[layers=" + (2 + Math.floorMod(x + i, 3)) + "]");
            }
            for (int z = zn + 1; z < zs; z++) for (int x : new int[]{x0, x1}) c.set(x, y, z, "minecraft:dark_oak_planks");
        }
        porch(c, b, z1);
        ballroom(c, b, up, top);
        hall(c, b, up, z1);
        for (int side : new int[]{-1, 1}) wing(c, side, b, up, top);
        burnedBack(c, b, top);
        for (int[] pine : new int[][]{{-40, -30}, {-42, -12}, {-39, 8}, {-41, 28}, {40, -28}, {42, -6}, {39, 16}, {41, 34},
                {-24, 36}, {24, 37}, {-14, -37}, {18, -38}}) pine(c, pine[0], b, pine[1]);
        for (int z = z1 + 6; z <= 40; z++) c.fill(-3, b - 1, z, 3, b - 1, z, "minecraft:gravel");
    }

    /** Colunas como sentinelas, degraus e a porta de ferro. */
    private static void porch(Canvas c, int b, int z1) {
        for (int x : new int[]{-9, -5, 5, 9}) {
            c.fill(x, b, z1 + 4, x, b + 8, z1 + 4, "minecraft:polished_deepslate");
            c.set(x, b + 9, z1 + 4, "minecraft:chiseled_deepslate");
        }
        c.fill(-10, b + 10, z1 + 1, 10, b + 10, z1 + 5, "minecraft:dark_oak_planks");
        c.fill(-10, b, z1 + 1, 10, b, z1 + 4, "minecraft:stone_bricks");
        for (int x = -3; x <= 3; x++) c.set(x, b, z1 + 5, "minecraft:stone_brick_stairs[facing=north]");
        c.fill(-2, b + 1, z1, 2, b + 4, z1, "minecraft:chiseled_deepslate");
        door(c, 0, b + 1, z1, "iron", "north", "left");
        door(c, 1, b + 1, z1, "iron", "north", "right");
        c.set(-1, b + 2, z1 + 1, "minecraft:polished_blackstone_button[face=wall,facing=south]");
        c.set(-1, b + 2, z1 - 1, "minecraft:polished_blackstone_button[face=wall,facing=north]");
        for (int x : new int[]{-3, 3}) c.set(x, b + 4, z1 + 1, "minecraft:soul_wall_torch[facing=south]");
    }

    /** O salão de baile: teto alto, colunas de mármore branco, lustres azulados e o luar. */
    private static void ballroom(Canvas c, int b, int up, int top) {
        for (int x = -20; x <= 20; x++) for (int z = -22; z <= 5; z++)
            c.set(x, b, z, Math.floorMod(x + z, 2) == 0 ? "minecraft:polished_diorite" : "minecraft:smooth_quartz");
        for (int x : new int[]{-15, -8, 8, 15}) for (int z : new int[]{-17, -9, -1}) {
            c.fill(x, b + 1, z, x, top - 1, z, "minecraft:quartz_pillar[axis=y]");
            c.set(x, top - 1, z, "minecraft:chiseled_quartz_block");
        }
        c.fill(-20, top, -22, 20, top, 6, "minecraft:dark_oak_planks");
        for (int x : new int[]{-12, 0, 12}) for (int z : new int[]{-13, -4}) {
            chandelier(c, x, top, z, 5, "soul_lantern");
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                c.set(x + d[0], top - 4, z + d[1], "minecraft:spruce_fence");
                c.set(x + d[0], top - 5, z + d[1], "minecraft:soul_lantern[hanging=true]");
            }
        }
        // Músicos ao fundo e a mesa principal com as taças.
        c.fill(-6, b + 1, -21, 6, b + 1, -19, "minecraft:dark_oak_slab[type=bottom]");
        c.set(-3, b + 2, -20, "minecraft:note_block");
        c.set(0, b + 2, -21, "minecraft:jukebox");
        c.set(3, b + 2, -20, "minecraft:note_block");
        for (int z = -14; z <= -6; z++) for (int x : new int[]{-18, 18}) {
            c.set(x, b + 1, z, "minecraft:dark_oak_slab[type=top]");
            if (z % 3 == 0) c.set(x, b + 2, z, "minecraft:candle[candles=3,lit=true]");
            else if (z % 2 == 0) c.set(x, b + 2, z, "handcrafted:terracotta_cup[facing=south,pieces=3]");
        }
        // Divisas com as alas e com o vestíbulo.
        for (int x : new int[]{-21, 21}) c.fill(x, b + 1, -22, x, top, 6, "minecraft:stone_bricks");
        c.fill(-21, b + 1, 6, 21, top, 6, "minecraft:stone_bricks");
        c.fill(-3, b + 1, 6, 3, b + 6, 6, "minecraft:air");
        for (int x : new int[]{-21, 21}) c.fill(x, b + 1, -1, x, b + 3, 1, "minecraft:air");
    }

    /** O vestíbulo, com a enorme escadaria de pedra e o tapete espesso. */
    private static void hall(Canvas c, int b, int up, int z1) {
        for (int z = 7; z <= z1 - 1; z++) c.fill(-2, b + 1, z, 2, b + 1, z, "minecraft:red_carpet");
        // Dois lances, um de cada lado do caminho do salão.
        for (int side : new int[]{-1, 1}) for (int i = 0; i < 9; i++) for (int w = 6; w <= 9; w++) {
            int x = side * w, z = 17 - i;
            c.set(x, up, z, "minecraft:air");
            c.fill(x, b + 1, z, x, b + i, z, "minecraft:stone_bricks");
            c.set(x, b + 1 + i, z, "minecraft:stone_brick_stairs[facing=north]");
        }
        for (int side : new int[]{-1, 1}) {
            for (int z : new int[]{10, 15}) c.set(side * 20, b + 4, z,
                    "minecraft:purple_wall_banner[facing=" + (side < 0 ? "east" : "west") + "]");
            c.fill(side * 21, b + 1, 7, side * 21, b + 17, z1 - 1, "minecraft:dark_oak_planks");
            c.fill(side * 21, b + 1, 12, side * 21, b + 3, 14, "minecraft:air");
            c.fill(side * 21, up + 1, 12, side * 21, up + 3, 14, "minecraft:air");
            chandelier(c, side * 12, up, 13, 3, "lantern");
        }
        c.fill(-20, b + 18, 7, 20, b + 18, z1 - 1, "minecraft:dark_oak_planks");
        c.set(3, b + 3, z1 - 1, sign("dark_oak", "north", "Mansão|Greyridge"));
    }

    /** Uma ala: corredor com tapeçarias e castiçais e, dos dois andares, quartos com camas de dossel. */
    private static void wing(Canvas c, int side, int b, int up, int top) {
        int hallX = side * 23, wall = side * 25;
        String inward = side < 0 ? "east" : "west", outward = side < 0 ? "west" : "east";
        c.fill(Math.min(side * 22, side * 31), top, -22, Math.max(side * 22, side * 31), top, 20, "minecraft:dark_oak_planks");
        for (int floor : new int[]{b, up}) {
            for (int z = -22; z <= 20; z++) {
                c.fill(Math.min(side * 22, side * 24), floor + 1, z, Math.max(side * 22, side * 24), floor + 1, z, "minecraft:gray_carpet");
                c.fill(wall, floor + 1, z, wall, floor + 8, z, "minecraft:dark_oak_planks");
            }
            for (int room = 0; room < 4; room++) {
                int z = -22 + room * 11;
                if (room > 0) c.fill(Math.min(wall, side * 31), floor + 1, z - 1, Math.max(wall, side * 31), floor + 8, z - 1, "minecraft:dark_oak_planks");
                door(c, wall, floor + 1, z + 4, "dark_oak", outward, "left");
                // Cama de dossel encostada na parede de fora.
                c.set(side * 31, floor + 1, z + 4, "minecraft:blue_bed[facing=" + outward + ",part=head]");
                c.set(side * 30, floor + 1, z + 4, "minecraft:blue_bed[facing=" + outward + ",part=foot]");
                for (int[] post : new int[][]{{31, 3}, {31, 5}, {29, 3}, {29, 5}})
                    c.fill(side * post[0], floor + 1, z + post[1], side * post[0], floor + 3, z + post[1], "minecraft:dark_oak_fence");
                c.fill(Math.min(side * 29, side * 31), floor + 4, z + 3, Math.max(side * 29, side * 31), floor + 4, z + 5, "minecraft:blue_wool");
                c.set(side * 31, floor + 1, z + 7, "minecraft:chest[facing=" + inward + "]"
                        + CastleStructures.LOOT + "verden_world:chests/bedroom");
                c.set(side * 27, floor + 1, z, "handcrafted:dark_oak_desk[facing=south]");
                c.set(side * 27, floor + 2, z, "minecraft:candle[candles=2,lit=true]");
                c.set(side * 27, floor + 1, z + 1, "handcrafted:dark_oak_chair[facing=north]");
                c.set(side * 26, floor + 4, z + 7, "minecraft:red_wall_banner[facing=" + outward + "]");
                c.set(side * 28, floor + 8, z + 4, "minecraft:lantern[hanging=true]");
                c.set(side * 22, floor + 3, z + 7, "minecraft:soul_wall_torch[facing=" + outward + "]");
            }
        }
        // Lustres no meio do corredor; a subida é pela escadaria do vestíbulo.
        chandelier(c, hallX, up, -6, 2, "lantern");
        chandelier(c, hallX, top, -6, 2, "lantern");
    }

    /** O incêndio do baile: os fundos da ala leste ficaram carbonizados e sem telhado. */
    private static void burnedBack(Canvas c, int b, int top) {
        for (int x = 15; x <= 33; x++) for (int z = -24; z <= -8; z++) {
            if (!c.sees(x, z)) continue;
            int reach = (x - 15) + (-8 - z);
            if (reach < 8) continue;
            int noise = Math.floorMod(x * 31 + z * 17, 13);
            // O telhado e o alto das paredes desabaram.
            for (int y = top - 3 + noise % 5; y <= top + 20; y++) c.set(x, y, z, "minecraft:air");
            boolean edge = x >= 32 || z <= -23;
            if (edge) for (int y = b + 1; y < top - 3 + noise % 5; y++)
                if (Math.floorMod(x + y * 3 + z, 4) != 0) c.set(x, y, z, noise % 3 == 0 ? "minecraft:blackstone" : "minecraft:cobbled_deepslate");
            if (x > 21 && x < 32 && z > -23) {
                if (noise < 4) c.set(x, b + 1, z, noise < 2 ? "minecraft:coal_block" : "minecraft:basalt[axis=x]");
                if (noise == 12) c.set(x, b + 2, z, "minecraft:cobweb");
            }
        }
    }

    private static void pine(Canvas c, int x, int b, int z) {
        if (!c.near(x, z, 4)) return;
        c.fill(x, b, z, x, b + 9, z, "minecraft:spruce_log[axis=y]");
        for (int y = 3; y <= 11; y++) {
            int r = y >= 10 ? 0 : 1 + (11 - y) % 3;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
                if (Math.abs(dx) + Math.abs(dz) <= r + 1 && !(dx == 0 && dz == 0 && y <= 9))
                    c.set(x + dx, b + y, z + dz, "minecraft:spruce_leaves[persistent=true]");
        }
    }
}
