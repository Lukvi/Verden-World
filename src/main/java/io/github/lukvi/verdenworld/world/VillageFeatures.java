package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Marcos de cada povoado, fora das casas: cais, canais, campos, estrebarias, portais, tendas. O
 * planejador desenha estas peças primeiro num "molde" para que ruas e casas as contornem. Adaptações
 * de gameplay sobre o que os livros contam de cada lugar.
 */
final class VillageFeatures {
    private VillageFeatures() { }

    private static final int REACH = 300;
    private static final String AIR = "minecraft:air";

    static void render(VerdenTerrain t, String id, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get(id);
        if (at == null) return;
        Canvas c = new Canvas(t, at, minX, minZ, maxX, maxZ, out);
        if (c.outside(REACH)) return;
        switch (id) {
            case "geerd" -> geerd(c);
            case "hyjnottir" -> hyjnottir(c);
            case "hejury" -> hejury(c);
            case "okse" -> okse(c);
            case "verfaeg" -> verfaeg(c);
            case "hjam" -> hjam(c);
            case "rodi" -> rodi(c);
            case "villaes" -> villaes(c);
            case "porto_jord" -> portoJord(c);
            case "juttok" -> {
                nets(c, 30, 56);
                nets(c, -48, 58);
                woodpile(c, 46, -22);
            }
            case "oerr" -> {
                woodpile(c, 40, -24);
                woodpile(c, -46, 26);
                pines(c, 100, 135, 40);
            }
            case "suttbahr" -> {
                field(c, 20, 56, 56, 78, "minecraft:wheat[age=7]");
                pen(c, -56, 56, -28, 76);
            }
            case "ost_sirener" -> {
                nets(c, 30, 56);
                woodpile(c, -46, 26);
            }
            default -> { }
        }
    }

    /**
     * Ponto da rua principal {@code index} onde a coordenada z (se {@code alongZ}) ou x vale
     * {@code at}, já com a mesma tortuosidade que o planejador dá às ruas.
     */
    private static int[] road(String id, int index, int at, boolean alongZ) {
        double[][] p = VillageLayouts.ALL.get(id).main.get(index);
        int k = alongZ ? 1 : 0;
        for (int i = 0; i + 1 < p.length; i++) {
            if (at < Math.min(p[i][k], p[i + 1][k]) || at > Math.max(p[i][k], p[i + 1][k]) || p[i][k] == p[i + 1][k]) continue;
            double f = (at - p[i][k]) / (p[i + 1][k] - p[i][k]);
            double x = p[i][0] + (p[i + 1][0] - p[i][0]) * f, z = p[i][1] + (p[i + 1][1] - p[i][1]) * f;
            return new int[]{(int) Math.round(x + 3.5 * Math.sin(z / 31.0 + x / 83.0)),
                    (int) Math.round(z + 3.5 * Math.sin(x / 37.0 + z / 71.0))};
        }
        return alongZ ? new int[]{0, at} : new int[]{at, 0};
    }

    private static void gateOn(Canvas c, String id, int index, int at, boolean alongZ, String name, String stone) {
        int[] p = road(id, index, at, alongZ);
        gate(c, p[0], p[1], alongZ, name, stone);
    }

    private static void archOn(Canvas c, String id, int index, int at, boolean alongZ) {
        int[] p = road(id, index, at, alongZ);
        arch(c, p[0], p[1], alongZ);
    }

    // ------------------------------------------------------------------ os povoados

    private static void geerd(Canvas c) {
        gateOn(c, "geerd", 0, -165, false, "Geerd", "minecraft:stone_bricks");
        gateOn(c, "geerd", 0, 165, false, "Geerd", "minecraft:stone_bricks");
        gateOn(c, "geerd", 1, -165, true, "Geerd", "minecraft:stone_bricks");
        gateOn(c, "geerd", 1, 165, true, "Geerd", "minecraft:stone_bricks");
        shed(c, -68, -32, 15, 12, "minecraft:spruce_log", "minecraft:spruce_planks", true);
        woodpile(c, -52, 26);
        woodpile(c, 38, -38);
        // A Floresta Brottus e as montanhas cercam a vila de pinheiros.
        pines(c, 178, 215, 130);
    }

    private static void hyjnottir(Canvas c) {
        int[] west = road("hyjnottir", 0, -156, false), east = road("hyjnottir", 0, 156, false),
                south = road("hyjnottir", 1, 156, true);
        sign(c, west[0], west[1] - 5, "Hyjnottir|Sob vigília", "west");
        sign(c, east[0], east[1] + 5, "Hyjnottir|Sob vigília", "east");
        sign(c, south[0] - 5, south[1], "Hyjnottir", "south");
        for (int[] p : new int[][]{{-48, 8}, {-28, 8}, {14, -12}, {-14, 14}}) brazier(c, p[0], p[1]);
        // Fogueiras ao ar livre enchem a vila de fumaça.
        for (int[] p : new int[][]{{-40, -12}, {36, 90}, {-96, 26}}) {
            int g = c.ground(p[0], p[1]);
            if (g != Integer.MIN_VALUE) c.set(p[0], g, p[1], "minecraft:campfire");
        }
        woodpile(c, 96, 34);
        cart(c, 68, 34);
        for (int[] p : new int[][]{{-80, -20}, {-78, 26}, {80, -26}, {30, 92}, {-22, -92}, {24, -86}}) deadBush(c, p[0], p[1]);
    }

    private static void hejury(Canvas c) {
        field(c, -102, -96, -36, -66, "minecraft:wheat[age=7]");
        field(c, 26, -100, 92, -66, "minecraft:carrots[age=7]");
        field(c, -100, 66, -32, 96, "minecraft:potatoes[age=7]");
        field(c, 30, 66, 94, 96, "minecraft:beetroots[age=3]");
        // Pomar de fruteiras a leste.
        for (int x = 90; x <= 114; x += 8)
            for (int z = 18; z <= 42; z += 8) tree(c, x, z, "minecraft:oak_log", "minecraft:flowering_azalea_leaves[persistent=true]", 3);
        watchtower(c, 112, -32);
        shed(c, -96, 16, 13, 11, "minecraft:oak_log", "minecraft:spruce_planks", true);
        cart(c, -58, 14);
        cart(c, 52, -14);
        pen(c, -100, -42, -80, -18);
    }

    private static void okse(Canvas c) {
        int shore = CityRelief.SHORE;
        sand(c, -185, -(shore + 75), 185, -(shore - 6));
        pier(c, 0, -(shore - 6), 0, -(shore + 100), 2);
        pier(c, -40, -(shore + 4), -40, -(shore + 66), 1);
        pier(c, 42, -(shore + 4), 42, -(shore + 66), 1);
        // Plataforma de carga na ponta do cais.
        deck(c, -12, -(shore + 108), 12, -(shore + 100));
        boat(c, -22, -(shore + 80), 9);
        boat(c, 22, -(shore + 72), 9);
        boat(c, -60, -(shore + 56), 7);
        boat(c, 62, -(shore + 90), 7);
        for (int[] p : new int[][]{{-112, -146}, {-128, -154}, {108, -148}, {132, -158}, {96, -170}}) rock(c, p[0], p[1]);
        shed(c, -84, -124, 13, 9, "minecraft:spruce_log", "minecraft:spruce_planks", false);
        shed(c, 58, -124, 13, 9, "minecraft:spruce_log", "minecraft:oak_planks", false);
        for (int[] p : new int[][]{{-20, -118}, {20, -118}, {-6, -124}}) cargo(c, p[0], p[1]);
        // Guirlandas floridas sobre as ruas principais.
        archOn(c, "okse", 0, 52, true);
        archOn(c, "okse", 0, 108, true);
        archOn(c, "okse", 1, -60, false);
        archOn(c, "okse", 1, 60, false);
        archOn(c, "okse", 0, -40, true);
        // Pátio das carroças na entrada sul.
        for (int[] p : new int[][]{{24, 160}, {38, 160}, {24, 174}, {38, 174}}) cart(c, p[0], p[1]);
    }

    private static void verfaeg(Canvas c) {
        // Campo arenoso onde as crianças brincam, junto às primeiras casas.
        for (int x = -62; x <= -18; x++)
            for (int z = 78; z <= 106; z++)
                if (c.sees(x, z)) c.pave(x, z, x, z, "minecraft:sand");
        for (int[] p : new int[][]{{-52, 86}, {-30, 98}, {-44, 100}}) cargo(c, p[0], p[1]);
        field(c, 20, 76, 58, 100, "minecraft:wheat[age=7]");
        cargo(c, 64, 80);
        cargo(c, 64, 92);
        // Cerca de entrada.
        for (int x = -90; x <= 90; x++) {
            if (Math.abs(x) <= 7) continue;
            post(c, x, 122, "minecraft:spruce_fence");
        }
        gateOn(c, "verfaeg", 0, 122, true, "Verfaeg", "minecraft:spruce_log");
        // Camelos e cavalos das caravanas amarrados junto ao saloon.
        pen(c, 36, -34, 52, -14);
        sign(c, 12, -16, "Saloon", "west");
    }

    private static void hjam(Canvas c) {
        ring(c, 124, "minecraft:sandstone_wall");
        String[] cloth = {"orange", "yellow", "red", "cyan", "white"};
        int i = 0;
        for (int[] p : new int[][]{{136, 26}, {150, 40}, {136, 56}, {156, 62}, {142, 76}}) tent(c, p[0], p[1], cloth[i++ % cloth.length]);
        for (int[] p : new int[][]{{150, 24}, {134, 40}, {160, 48}}) cargo(c, p[0], p[1]);
        brazier(c, 146, 52);
        pen(c, 136, -48, 160, -24);
    }

    private static void rodi(Canvas c) {
        int g = c.ground(0, 0);
        if (g == Integer.MIN_VALUE) return;
        int water = g - 3;
        for (int axis : new int[]{-41, 41})
            for (int along = -120; along <= 120; along++)
                for (int off = -3; off <= 3; off++) {
                    canal(c, axis + off, along, off, g, water);
                    // Nos cruzamentos a água passa sem margem no meio do outro canal.
                    if (Math.abs(Math.abs(along) - 41) > 2) canal(c, along, axis + off, off, g, water);
                }
        for (int axis : new int[]{-41, 41})
            for (int cross : new int[]{-82, 0, 82}) {
                bridge(c, axis, cross, true, g);
                bridge(c, cross, axis, false, g);
            }
        for (int[] p : new int[][]{{-41, -60}, {41, 24}, {-41, 100}, {41, -104}}) boat(c, p[0], p[1], water + 1, false);
        boat(c, 20, 41, water + 1, true);
        boat(c, -66, -41, water + 1, true);
        // Lamparinas em varais de ferro sobre a água.
        for (int axis : new int[]{-41, 41})
            for (int along : new int[]{-105, -62, -20, 20, 62, 105}) {
                lampLine(c, axis, along, true, g);
                lampLine(c, along, axis, false, g);
            }
    }

    private static void villaes(Canvas c) {
        for (int x = -200; x <= -40; x++)
            for (int z = 40; z <= 200; z++) {
                double d = (z - x) * 0.7071;
                if (d > CityRelief.SHORE - 10 && d < CityRelief.SHORE + 75 && c.sees(x, z)) sandAt(c, x, z);
            }
        pier(c, -90, 90, -142, 142, 2);
        deck(c, -150, 140, -136, 154);
        boat(c, -122, 148, 7);
        boat(c, -152, 122, 7);
        boat(c, -104, 140, 5);
        for (int[] p : new int[][]{{-80, 72}, {-72, 80}, {-84, 82}}) cargo(c, p[0], p[1]);
        nets(c, -70, 92);
        nets(c, -94, 68);
        cart(c, 34, 44);
    }

    private static void portoJord(Canvas c) {
        // Pátio de cargas cercado.
        for (int x = 84; x <= 124; x += 6)
            for (int z = 18; z <= 54; z += 7) cargo(c, x, z);
        crane(c, 100, -30);
        crane(c, 100, -56);
        // Cascos em construção sobre carreiras.
        hull(c, -112, 92, 17);
        hull(c, -112, 112, 13);
        woodpile(c, -88, 100);
        woodpile(c, -88, 112);
        waterfront(c);
        // A rua principal sobe do cais até as ruas da capital.
        c.pave(-3, -185, 3, -150, "minecraft:polished_blackstone_bricks");
        gateOn(c, "porto_jord", 0, -150, false, "Porto de|Jord", "minecraft:polished_blackstone_bricks");
        gateOn(c, "porto_jord", 0, 150, false, "Porto de|Jord", "minecraft:polished_blackstone_bricks");
    }

    /** Primeira linha de mar ao sul do ponto {@code dx}, relativa ao centro (busca binária até 300). */
    private static int shore(Canvas c, int dx) {
        int land = 0, sea = 300;
        while (sea - land > 1) {
            int mid = (land + sea) / 2;
            if (c.terrain.sample(c.cx + dx, c.cz + mid).sea) sea = mid;
            else land = mid;
        }
        return sea;
    }

    /**
     * Frente marítima do Porto de Jord: o cais robusto de madeira e pedra dos livros, com degraus
     * descendo da cidade, lanternas em postes rústicos e píeres sobre o mar.
     */
    private static void waterfront(Canvas c) {
        int deck = VerdenTerrain.SEA + 1;
        for (int x = -150; x <= 150; x++) {
            if (!c.seesColumn(x)) continue;
            int s = shore(c, x);
            if (s >= 300) continue;
            for (int z = s - 9; z <= s + 2; z++) {
                int floor = c.terrain.sample(c.cx + x, c.cz + z).surface + 1;
                for (int y = Math.min(floor, deck - 1); y < deck; y++) c.set(x, y, z, "minecraft:stone_bricks");
                c.set(x, deck, z, z >= s + 1 ? "minecraft:polished_blackstone_bricks" : "minecraft:stone_bricks");
                for (int y = deck + 1; y <= Math.max(deck + 4, floor + 2); y++) c.set(x, y, z, AIR);
            }
            // Degraus entre o nível do casario e o cais.
            int top = c.terrain.sample(c.cx + x, c.cz + s - 14).surface;
            for (int i = 0; i < 4; i++) {
                int z = s - 10 - i, y = Math.min(top, deck + 1 + i);
                if (y <= deck) { c.set(x, deck, z, "minecraft:stone_bricks"); continue; }
                for (int fill = deck; fill < y; fill++) c.set(x, fill, z, "minecraft:stone_bricks");
                c.set(x, y, z, "minecraft:stone_brick_stairs[facing=north]");
                for (int air = y + 1; air <= y + 4; air++) c.set(x, air, z, AIR);
            }
            if (Math.floorMod(x, 18) == 0) {
                for (int y = deck + 1; y <= deck + 3; y++) c.set(x, y, s - 7, "minecraft:spruce_fence");
                c.set(x, deck + 4, s - 7, "minecraft:lantern");
            }
        }
        // Bacia dragada diante do cais: a praia rasa do mapa não recebe navios.
        for (int x = -150; x <= 150; x++) {
            if (!c.seesColumn(x)) continue;
            int s = shore(c, x);
            if (s >= 300) continue;
            for (int z = s + 3; z <= s + 48; z++) {
                int surface = c.terrain.sample(c.cx + x, c.cz + z).surface;
                if (surface < VerdenTerrain.SEA - 3) continue;
                c.set(x, VerdenTerrain.SEA - 3, z, "minecraft:gravel");
                for (int y = VerdenTerrain.SEA - 2; y <= VerdenTerrain.SEA; y++) c.set(x, y, z, "minecraft:water");
                for (int y = VerdenTerrain.SEA + 1; y <= surface + 1; y++) c.set(x, y, z, AIR);
            }
        }
        // Caminhos das ruas do porto até os degraus.
        for (int street : new int[]{-70, 0, 70})
            for (int x = street - 2; x <= street + 2; x++) {
                if (!c.seesColumn(x)) continue;
                c.pave(x, 140, x, shore(c, x) - 14, "minecraft:polished_blackstone_bricks");
            }
        for (int x : new int[]{-105, -45, 25, 90}) {
            int s = shore(c, x);
            if (s >= 300) continue;
            int end = s + 46;
            for (int px = x - 3; px <= x + 3; px++)
                for (int z = s + 3; z <= end; z++) {
                    c.set(px, deck, z, "minecraft:spruce_planks");
                    for (int y = deck + 1; y <= deck + 3; y++) c.set(px, y, z, AIR);
                    if (Math.abs(px - x) == 3 && (z - s) % 8 == 0) {
                        int floor = Math.min(VerdenTerrain.SEA - 2, c.terrain.sample(c.cx + px, c.cz + z).surface + 1);
                        for (int y = floor; y < deck; y++) c.set(px, y, z, "minecraft:dark_oak_log");
                        c.set(px, deck + 1, z, "minecraft:dark_oak_fence");
                        if ((z - s) % 16 == 0) c.set(px, deck + 2, z, "minecraft:lantern");
                    }
                }
            boat(c, x + 9, end - 14, VerdenTerrain.SEA + 1, false, 13);
        }
    }

    // ------------------------------------------------------------------ peças

    private static void canal(Canvas c, int x, int z, int off, int g, int water) {
        if (!c.sees(x, z)) return;
        if (Math.abs(off) == 3) {
            // Margem de pedra; no cruzamento ela não fecha a água do outro canal.
            if (Math.abs(Math.abs(x) - 41) <= 2 || Math.abs(Math.abs(z) - 41) <= 2) return;
            for (int y = water - 3; y < g; y++) c.set(x, y, z, "minecraft:stone_bricks");
            return;
        }
        c.set(x, water - 3, z, "minecraft:stone_bricks");
        for (int y = water - 2; y <= water; y++) c.set(x, y, z, "minecraft:water");
        for (int y = water + 1; y <= g + 1; y++) c.set(x, y, z, AIR);
    }

    /** Ponte plana na altura da rua, de pedra ou de madeira; {@code alongX} é a direção de quem atravessa. */
    private static void bridge(Canvas c, int x, int z, boolean alongX, int g) {
        boolean stone = x == 0 || z == 0 || Math.abs(x) == Math.abs(z);
        for (int along = -3; along <= 3; along++)
            for (int across = -3; across <= 3; across++) {
                int bx = x + (alongX ? along : across), bz = z + (alongX ? across : along);
                c.set(bx, g - 1, bz, stone ? "minecraft:stone_bricks" : "minecraft:oak_planks");
                if (Math.abs(across) == 3 && Math.abs(along) <= 2)
                    c.set(bx, g, bz, stone ? "minecraft:stone_brick_wall" : "minecraft:oak_fence");
            }
    }

    private static void lampLine(Canvas c, int x, int z, boolean acrossX, int g) {
        for (int off = -3; off <= 3; off++) {
            int px = x + (acrossX ? off : 0), pz = z + (acrossX ? 0 : off);
            if (Math.abs(off) == 3) for (int y = g; y <= g + 4; y++) c.set(px, y, pz, "minecraft:iron_bars");
            else c.set(px, g + 4, pz, "minecraft:chain[axis=" + (acrossX ? "x" : "z") + "]");
        }
        c.set(x, g + 3, z, "minecraft:lantern[hanging=true]");
    }

    private static void sandAt(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE || g > VerdenTerrain.SEA + 7) return;
        c.set(x, g - 1, z, "minecraft:sand");
        c.set(x, g - 2, z, "minecraft:sandstone");
    }

    private static void sand(Canvas c, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++)
                if (c.sees(x, z)) sandAt(c, x, z);
    }

    /** Assoalho sobre estacas, logo acima da água (ou do chão, em terra firme). */
    private static void plank(Canvas c, int x, int z, boolean edgePost) {
        if (!c.sees(x, z)) return;
        int g = c.ground(x, z);
        int y = g == Integer.MIN_VALUE || g <= VerdenTerrain.SEA + 1 ? VerdenTerrain.SEA + 1 : g - 1;
        c.set(x, y, z, "minecraft:oak_planks");
        if (edgePost) {
            for (int below = y - 1; below > y - 8; below--) c.set(x, below, z, "minecraft:oak_log[axis=y]");
            c.set(x, y + 1, z, "minecraft:oak_fence");
            if (Math.floorMod(x * 3 + z, 14) == 0) c.set(x, y + 2, z, "minecraft:lantern");
        }
    }

    private static void pier(Canvas c, int x0, int z0, int x1, int z1, int half) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
        boolean alongZ = Math.abs(z1 - z0) >= Math.abs(x1 - x0);
        for (int i = 0; i <= steps; i++) {
            int x = x0 + (x1 - x0) * i / steps, z = z0 + (z1 - z0) * i / steps;
            for (int w = -half; w <= half; w++)
                plank(c, x + (alongZ ? w : 0), z + (alongZ ? 0 : w), Math.abs(w) == half && i % 7 == 3);
        }
    }

    private static void deck(Canvas c, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++)
                plank(c, x, z, (x == x0 || x == x1) && (z - z0) % 4 == 0);
    }

    private static void boat(Canvas c, int x, int z, int length) {
        boat(c, x, z, VerdenTerrain.SEA, false, length);
    }

    private static void boat(Canvas c, int x, int z, int y, boolean alongX) {
        boat(c, x, z, y, alongX, 7);
    }

    /** Barco parado: casco em ponta, mastro e vela. Não é uma entidade navegável. */
    private static void boat(Canvas c, int x, int z, int y, boolean alongX, int length) {
        int half = length / 2, beam = length >= 7 ? 2 : 1;
        for (int i = -half; i <= half; i++) {
            int w = Math.abs(i) == half ? 0 : Math.abs(i) == half - 1 ? Math.min(1, beam) : beam;
            for (int s = -w; s <= w; s++) {
                int px = x + (alongX ? i : s), pz = z + (alongX ? s : i);
                c.set(px, y, pz, "minecraft:spruce_planks");
                if (Math.abs(s) == w) c.set(px, y + 1, pz, "minecraft:dark_oak_slab");
            }
        }
        if (length < 7) return;
        for (int dy = 1; dy <= 6; dy++) c.set(x, y + dy, z, "minecraft:spruce_fence");
        for (int dy = 3; dy <= 5; dy++)
            for (int s = 1; s <= 6 - dy; s++)
                c.set(x + (alongX ? s : 0), y + dy, z + (alongX ? 0 : s), "minecraft:white_wool");
    }

    private static void post(Canvas c, int x, int z, String id) {
        if (!c.sees(x, z)) return;
        int g = c.ground(x, z);
        if (g != Integer.MIN_VALUE) c.set(x, g, z, id);
    }

    private static void ring(Canvas c, int radius, String id) {
        for (int x = -radius; x <= radius; x++)
            for (int z = -radius; z <= radius; z++) {
                if (Math.abs(Math.hypot(x, z) - radius) >= 0.6) continue;
                // Aberturas onde as ruas principais saem.
                if (Math.abs(x) < 12 || Math.abs(z) < 12) continue;
                post(c, x, z, id);
            }
    }

    /** Portal sobre a rua; {@code alongZ} indica que a rua corre no eixo z. */
    private static void gate(Canvas c, int x, int z, boolean alongZ, String name, String stone) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int side : new int[]{-5, 5})
            for (int y = g - 1; y <= g + 5; y++) c.set(x + (alongZ ? side : 0), y, z + (alongZ ? 0 : side), stone);
        for (int s = -5; s <= 5; s++) c.set(x + (alongZ ? s : 0), g + 6, z + (alongZ ? 0 : s), stone);
        c.set(x, g + 5, z, "minecraft:lantern[hanging=true]");
        for (int side : new int[]{-4, 4}) {
            int px = x + (alongZ ? side : 0), pz = z + (alongZ ? 0 : side);
            String facing = alongZ ? (side < 0 ? "east" : "west") : (side < 0 ? "south" : "north");
            c.set(px, g + 2, pz, "minecraft:spruce_wall_sign[facing=" + facing + "]" + CityStructures.SIGN + name);
        }
    }

    private static void sign(Canvas c, int x, int z, String text, String facing) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        int rotation = facing.equals("south") ? 0 : facing.equals("west") ? 4 : facing.equals("north") ? 8 : 12;
        c.set(x, g, z, "minecraft:spruce_sign[rotation=" + rotation + "]" + CityStructures.SIGN + text);
    }

    private static void brazier(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g != Integer.MIN_VALUE) c.set(x, g, z, "verden_world:braseiro_ferro");
    }

    private static void deadBush(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.set(x, g - 1, z, "minecraft:coarse_dirt");
        c.set(x, g, z, "minecraft:dead_bush");
    }

    private static void cargo(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.set(x, g, z, "verden_world:wooden_crate");
        c.set(x + 1, g, z, "minecraft:barrel[facing=up]");
        c.set(x, g, z + 1, "minecraft:barrel[facing=up]");
        c.set(x, g + 1, z, "verden_world:wooden_crate");
    }

    private static void woodpile(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dz = 0; dz <= 3; dz++)
            for (int dy = 0; dy < 2 - (dz == 0 || dz == 3 ? 1 : 0); dy++) c.set(x, g + dy, z + dz, "minecraft:spruce_log[axis=x]");
    }

    private static void cart(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx = -2; dx <= 1; dx++) c.set(x + dx, g, z, "minecraft:spruce_slab[type=top]");
        for (int dx : new int[]{-2, 1}) {
            c.set(x + dx, g, z - 1, "minecraft:spruce_trapdoor[facing=north,half=bottom,open=true]");
            c.set(x + dx, g, z + 1, "minecraft:spruce_trapdoor[facing=south,half=bottom,open=true]");
        }
        c.set(x - 1, g + 1, z, "minecraft:barrel[facing=up]");
        c.set(x, g + 1, z, "minecraft:hay_block[axis=x]");
        c.set(x + 2, g, z, "minecraft:spruce_fence");
        c.set(x + 3, g, z, "minecraft:spruce_fence");
    }

    private static void nets(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx = 0; dx <= 6; dx++) {
            if (dx % 3 == 0) for (int y = g; y <= g + 2; y++) c.set(x + dx, y, z, "minecraft:spruce_fence");
            else c.set(x + dx, g + 2, z, "minecraft:cobweb");
        }
        c.set(x + 1, g, z + 1, "minecraft:barrel[facing=up]");
    }

    private static void field(Canvas c, int x0, int z0, int x1, int z1, String crop) {
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                if (!c.sees(x, z)) continue;
                int g = c.ground(x, z);
                if (g == Integer.MIN_VALUE) continue;
                if (x == x0 || x == x1 || z == z0 || z == z1) {
                    c.set(x, g - 1, z, "minecraft:coarse_dirt");
                    if (x != (x0 + x1) / 2) c.set(x, g, z, "minecraft:oak_fence");
                } else if ((x - x0) % 5 == 0) c.set(x, g - 1, z, "minecraft:water");
                else {
                    c.set(x, g - 1, z, "minecraft:farmland[moisture=7]");
                    c.set(x, g, z, crop);
                }
            }
    }

    private static void pen(Canvas c, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                if (!c.sees(x, z)) continue;
                int g = c.ground(x, z);
                if (g == Integer.MIN_VALUE) continue;
                c.set(x, g - 1, z, "minecraft:coarse_dirt");
                if ((x == x0 || x == x1 || z == z0 || z == z1) && x != (x0 + x1) / 2) c.set(x, g, z, "minecraft:spruce_fence");
            }
        int g = c.ground(x0 + 2, z0 + 2);
        if (g == Integer.MIN_VALUE) return;
        c.set(x0 + 2, g, z0 + 2, "minecraft:hay_block[axis=x]");
        c.set(x0 + 3, g, z0 + 2, "minecraft:hay_block[axis=x]");
        c.set(x1 - 2, g, z0 + 2, "minecraft:water_cauldron[level=3]");
    }

    /** Estrebaria, galpão ou armazém aberto: postes, telhado em duas alturas e o que guarda. */
    private static void shed(Canvas c, int x0, int z0, int w, int d, String post, String roof, boolean animals) {
        int x1 = x0 + w - 1, z1 = z0 + d - 1;
        int g = c.ground(x0 + w / 2, z0 + d / 2);
        if (g == Integer.MIN_VALUE) return;
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                c.set(x, g - 1, z, "minecraft:coarse_dirt");
                boolean corner = (x == x0 || x == x1 || (x - x0) % 6 == 0) && (z == z0 || z == z1);
                if (corner) for (int y = g; y < g + 4; y++) c.set(x, y, z, post + "[axis=y]");
                c.set(x, g + 4, z, roof);
                if (x > x0 + 1 && x < x1 - 1 && z > z0 + 1 && z < z1 - 1) c.set(x, g + 5, z, roof);
            }
        for (int x = x0 + 2; x < x1 - 1; x += 4) {
            if (animals) {
                for (int z = z0 + 1; z <= z0 + 4; z++) c.set(x, g, z, "minecraft:spruce_fence");
                c.set(x + 1, g, z0 + 1, "minecraft:hay_block[axis=x]");
            } else {
                c.set(x, g, z0 + 1, "verden_world:wooden_crate");
                c.set(x, g + 1, z0 + 1, "verden_world:wooden_crate");
                c.set(x + 1, g, z0 + 1, "minecraft:barrel[facing=up]");
            }
        }
        c.set((x0 + x1) / 2, g + 3, (z0 + z1) / 2, "minecraft:lantern[hanging=true]");
    }

    private static void tent(Canvas c, int x, int z, String color) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        String wool = "minecraft:" + color + "_wool";
        for (int dz = -3; dz <= 3; dz++) {
            for (int side : new int[]{-3, 3}) c.set(x + side, g, z + dz, wool);
            for (int side : new int[]{-2, 2}) c.set(x + side, g + 1, z + dz, wool);
            for (int side : new int[]{-1, 1}) c.set(x + side, g + 2, z + dz, wool);
            c.set(x, g + 3, z + dz, wool);
        }
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -2; dz <= 2; dz++) c.set(x + dx, g, z + dz, "minecraft:" + color + "_carpet");
        c.set(x - 2, g, z - 2, "minecraft:barrel[facing=up]");
        c.set(x + 2, g, z - 2, "verden_world:wooden_crate");
    }

    private static void watchtower(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx : new int[]{-2, 2})
            for (int dz : new int[]{-2, 2})
                for (int y = g; y <= g + 12; y++) c.set(x + dx, y, z + dz, "minecraft:spruce_log[axis=y]");
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++) {
                if (!(dx == 0 && dz == 1)) c.set(x + dx, g + 9, z + dz, "minecraft:spruce_planks");
                if (Math.abs(dx) == 3 || Math.abs(dz) == 3) c.set(x + dx, g + 10, z + dz, "minecraft:spruce_fence");
                c.set(x + dx, g + 13, z + dz, "minecraft:spruce_slab");
            }
        for (int y = g; y <= g + 9; y++) {
            c.set(x, y, z, "minecraft:spruce_log[axis=y]");
            c.set(x, y, z + 1, "minecraft:ladder[facing=south]");
        }
        c.set(x, g + 12, z, "minecraft:lantern[hanging=true]");
    }

    private static void tree(Canvas c, int x, int z, String log, String leaves, int trunk) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int y = g; y < g + trunk; y++) c.set(x, y, z, log);
        for (int dy = 0; dy <= 2; dy++) {
            int r = dy == 2 ? 1 : 2;
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++)
                    if (Math.abs(dx) + Math.abs(dz) <= r + 1) c.set(x + dx, g + trunk + dy, z + dz, leaves);
        }
    }

    private static void pine(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int y = g; y < g + 6; y++) c.set(x, y, z, "minecraft:spruce_log");
        for (int k = 0; k <= 5; k++) {
            int r = k >= 4 ? 1 : k % 2 == 0 ? 2 : 1;
            for (int dx = -r; dx <= r; dx++)
                for (int dz = -r; dz <= r; dz++)
                    if ((dx != 0 || dz != 0) && Math.abs(dx) + Math.abs(dz) <= r + 1)
                        c.set(x + dx, g + 2 + k, z + dz, "minecraft:spruce_leaves[persistent=true]");
        }
        c.set(x, g + 6, z, "minecraft:spruce_leaves[persistent=true]");
        c.set(x, g + 7, z, "minecraft:spruce_leaves[persistent=true]");
    }

    /** Pinheiros espalhados num anel, longe das ruas principais que saem da vila. */
    private static void pines(Canvas c, int inner, int outer, int count) {
        for (int i = 0; i < count; i++) {
            int h = CityStructures.mix(i, inner);
            double a = 2 * Math.PI * (i + (h % 80) / 100.0) / count;
            int r = inner + (h >> 8) % Math.max(1, outer - inner);
            int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
            if (Math.abs(x) < 14 || Math.abs(z) < 14 || !c.sees(x, z)) continue;
            pine(c, x, z);
        }
    }

    private static void rock(Canvas c, int x, int z) {
        if (!c.sees(x, z)) return;
        int base = c.terrain.sample(c.cx + x, c.cz + z).surface;
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (int dy = 0; dy <= 4; dy++)
                    if (dx * dx + dz * dz + dy * dy * 2 <= 10 + CityStructures.mix(x + dx, z + dz) % 4)
                        c.set(x + dx, base + dy, z + dz, (dx + dz + dy & 1) == 0 ? "minecraft:andesite" : "minecraft:stone");
    }

    /** Pórtico com guirlanda sobre a rua; {@code alongZ} indica que a rua corre no eixo z. */
    private static void arch(Canvas c, int x, int z, boolean alongZ) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int s = -4; s <= 4; s++) {
            int px = x + (alongZ ? s : 0), pz = z + (alongZ ? 0 : s);
            if (Math.abs(s) == 4) for (int y = g; y < g + 4; y++) c.set(px, y, pz, "minecraft:oak_fence");
            c.set(px, g + 4, pz, "minecraft:flowering_azalea_leaves[persistent=true]");
            if (s == 0) c.set(px, g + 3, pz, "minecraft:lantern[hanging=true]");
        }
    }

    private static void crane(Canvas c, int x, int z) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int y = g; y <= g + 8; y++) c.set(x, y, z, "minecraft:dark_oak_log[axis=y]");
        for (int dx = 1; dx <= 6; dx++) c.set(x + dx, g + 8, z, "minecraft:dark_oak_log[axis=x]");
        for (int y = g + 4; y <= g + 7; y++) c.set(x + 6, y, z, "minecraft:chain[axis=y]");
        c.set(x + 6, g + 3, z, "minecraft:barrel[facing=up]");
    }

    private static void hull(Canvas c, int x, int z, int length) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int i = 0; i < length; i++) {
            if (i % 4 == 0) for (int dz = -3; dz <= 3; dz++) c.set(x + i, g, z + dz, "minecraft:stripped_oak_log[axis=z]");
            c.set(x + i, g + 1, z, "minecraft:dark_oak_planks");
            boolean rib = i % 3 == 0;
            for (int side : new int[]{-1, 1}) {
                c.set(x + i, g + 2, z + side, "minecraft:spruce_planks");
                if (rib) c.set(x + i, g + 3, z + 2 * side, "minecraft:spruce_fence");
                if (rib) c.set(x + i, g + 2, z + 2 * side, "minecraft:spruce_planks");
            }
        }
    }
}
