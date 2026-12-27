package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Montainezz, a partir dos dois livros: cidade dos monges e sábios entre cordilheiras nevadas, com
 * portões, ruas de pedra, pequenos templos cercados de tendas, ipês rosas pelas montanhas, a Academia
 * do Norte (mármore, colunas, vitrais, pátio e arquivos), o Salão da Alvorada com lamparinas de
 * cristal, os aposentos do Grão-mestre, os sinos e a Casa da Paz no alto. A posição e as medidas de
 * cada conjunto são adaptação de gameplay.
 */
public final class MontainezzStructures {
    private static final int HALF = 330, SOUTH = 460;

    private MontainezzStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location city = t.byId.get("montainezz");
        if (city == null || maxX < city.x - HALF - 10 || minX > city.x + HALF + 10
                || maxZ < city.z - HALF - 10 || minZ > city.z + SOUTH + 10) return;
        int cx = city.x, cz = city.z;

        streets(t, cx, cz, minX, minZ, maxX, maxZ, out);
        // Casario de pedra no vale, em quatro quarteirões entre as ruas.
        residentialQuarter(t, cx - 72, cz + 80, 11, minX, minZ, maxX, maxZ, out);
        residentialQuarter(t, cx + 72, cz + 80, 29, minX, minZ, maxX, maxZ, out);
        residentialQuarter(t, cx - 78, cz - 48, 47, minX, minZ, maxX, maxZ, out);
        residentialQuarter(t, cx + 82, cz - 48, 63, minX, minZ, maxX, maxZ, out);

        academy(t, cx, cz, minX, minZ, maxX, maxZ, out);
        infirmary(t, cx + 56, cz - 160, minX, minZ, maxX, maxZ, out);
        masterQuarters(t, cx - 66, cz - 205, minX, minZ, maxX, maxZ, out);
        mountainTavern(t, cx + 36, cz + 148, minX, minZ, maxX, maxZ, out);
        bellTower(t, cx - 26, cz + 18, minX, minZ, maxX, maxZ, out);
        southGate(t, cx, cz + 182, minX, minZ, maxX, maxZ, out);
        peaceHouse(t, cx + CityRelief.PEAK_X, cz + CityRelief.PEAK_Z, minX, minZ, maxX, maxZ, out);
        lookout(t, cx + CityRelief.NAHY_X, cz + CityRelief.NAHY_Z, minX, minZ, maxX, maxZ, out);

        for (int[] temple : TEMPLES) {
            smallTemple(t, cx + temple[0], cz + temple[1], minX, minZ, maxX, maxZ, out);
            tents(t, cx + temple[0], cz + temple[1], minX, minZ, maxX, maxZ, out);
        }
    }

    private static final int[][] TEMPLES = {{-175, 160}, {175, 160}, {-150, -135}};

    /** Ruas, escadaria da Academia, trilha da Casa da Paz e a estrada que sobe pela passagem sul. */
    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        road(t, cx, cz + 440, cx, cz - 93, 6, minX, minZ, maxX, maxZ, out);
        road(t, cx - 215, cz + 14, cx + 215, cz + 14, 4, minX, minZ, maxX, maxZ, out);
        road(t, cx - 140, cz - 93, cx + 140, cz - 93, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx - 175, cz + 143, cx + 175, cz + 143, 3, minX, minZ, maxX, maxZ, out);
        road(t, cx - 140, cz - 93, cx - 145, cz - 120, 3, minX, minZ, maxX, maxZ, out);
        for (int x : new int[]{-140, 140})
            road(t, cx + x, cz - 93, cx + x, cz + 143, 3, minX, minZ, maxX, maxZ, out);
        stairway(t, cx, cz, minX, minZ, maxX, maxZ, out);
        spiral(t, cx + CityRelief.PEAK_X, cz + CityRelief.PEAK_Z, 93, 17, Math.PI, minX, minZ, maxX, maxZ, out);
        spiral(t, cx + CityRelief.NAHY_X, cz + CityRelief.NAHY_Z, 72, 7, 0.6, minX, minZ, maxX, maxZ, out);
        for (int z = cz - 84; z <= cz + 420; z += 34)
            streetLamp(t, cx + 5, z, minX, minZ, maxX, maxZ, out);
        for (int x = cx - 204; x <= cx + 204; x += 34)
            if (Math.abs(x - cx) > 40) streetLamp(t, x, cz + 18, minX, minZ, maxX, maxZ, out);
    }

    /** Escadaria larga do vale ao terraço da Academia, entre muros de arrimo. */
    private static void stairway(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        Column low = t.sample(cx, cz - 93), high = t.sample(cx, cz - 132);
        int foot = low.surface, top = high.surface, run = 34;
        for (int x = cx - 6; x <= cx + 6; x++) for (int i = 0; i <= run; i++) {
            int z = cz - 94 - i, y = foot + (top - foot) * i / run;
            int ahead = foot + (top - foot) * Math.min(run, i + 1) / run;
            for (int fill = Math.min(y, t.sample(x, z).surface); fill <= y; fill++)
                put(out, x, fill, z, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
            for (int air = y + 1; air <= y + 14; air++) put(out, x, air, z, "minecraft:air", minX, minZ, maxX, maxZ);
            if (Math.abs(x - cx) == 6) {
                put(out, x, y + 1, z, "minecraft:andesite_wall", minX, minZ, maxX, maxZ);
                if (i % 8 == 0) put(out, x, y + 2, z, "minecraft:soul_lantern", minX, minZ, maxX, maxZ);
            } else if (ahead > y)
                put(out, x, y + 1, z, "minecraft:stone_brick_stairs[facing=north]", minX, minZ, maxX, maxZ);
        }
        // Muro de arrimo do terraço, com parapeito, aberto só na escadaria.
        for (int x = cx - 85; x <= cx + 85; x++) {
            if (Math.abs(x - cx) <= 6) continue;
            int z = cz - 124;
            for (int y = t.sample(x, z + 4).surface; y <= top; y++) {
                put(out, x, y, z, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
                put(out, x, y, z + 1, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
            }
            put(out, x, top + 1, z + 1, "minecraft:andesite_wall", minX, minZ, maxX, maxZ);
        }
    }

    /** Trilha em caracol que sobe um cume acompanhando a encosta, com degraus de pedra. */
    private static void spiral(VerdenTerrain t, int cx, int cz, int from, int to, double start,
                               int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (maxX < cx - from - 4 || minX > cx + from + 4 || maxZ < cz - from - 4 || minZ > cz + from + 4) return;
        int steps = (int) (Math.PI * (from + to)) + 1;
        for (int i = 0; i <= steps; i++) {
            double f = (double) i / steps, angle = start + f * Math.PI * 2, radius = from + (to - from) * f;
            for (int side = -1; side <= 1; side++) {
                int x = cx + (int) Math.round(Math.cos(angle) * (radius + side));
                int z = cz + (int) Math.round(Math.sin(angle) * (radius + side));
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                int y = t.sample(x, z).surface;
                put(out, x, y, z, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
                for (int air = 1; air <= 3; air++) put(out, x, y + air, z, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void southGate(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                  int maxX, int maxZ, Trees.Sink out) {
        int base = t.sample(cx, cz).surface + 1;
        for (int side : new int[]{-1, 1})
            for (int dx = 5; dx <= 9; dx++) for (int dz = -2; dz <= 2; dz++) {
                int x = cx + side * dx, z = cz + dz;
                for (int y = t.sample(x, z).surface; y <= base + 11; y++)
                    put(out, x, y, z, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
                if (dx == 5 || dx == 9 || Math.abs(dz) == 2)
                    put(out, x, base + 12, z, "minecraft:andesite_wall", minX, minZ, maxX, maxZ);
                if (dx == 7 && dz == 0) put(out, x, base + 12, z, "minecraft:soul_lantern", minX, minZ, maxX, maxZ);
            }
        for (int x = cx - 4; x <= cx + 4; x++) {
            put(out, x, base + 7, cz, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
            put(out, x, base + 8, cz, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
            for (int y = base; y <= base + 6; y++) put(out, x, y, cz, "minecraft:air", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 6, cz, "minecraft:soul_lantern[hanging=true]", minX, minZ, maxX, maxZ);
        sign(out, cx + 4, base + 1, cz + 3, "Møntainezz", minX, minZ, maxX, maxZ);
    }

    /** Torre dos sinos do templo, ouvidos pela cidade inteira. */
    private static void bellTower(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                  int maxX, int maxZ, Trees.Sink out) {
        int base = t.sample(cx, cz).surface + 1;
        for (int dx : new int[]{-3, 3}) for (int dz : new int[]{-3, 3})
            for (int y = 0; y <= 14; y++)
                put(out, cx + dx, base + y, cz + dz, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
            int edge = Math.max(Math.abs(dx), Math.abs(dz));
            put(out, cx + dx, base + 15 + (4 - edge) / 2, cz + dz, "minecraft:spruce_slab", minX, minZ, maxX, maxZ);
        }
        for (int dx = -3; dx <= 3; dx++)
            put(out, cx + dx, base + 14, cz, "minecraft:spruce_log[axis=x]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 13, cz, "minecraft:bell[attachment=ceiling]", minX, minZ, maxX, maxZ);
    }

    /** Aposentos do Grão-mestre: mármore polido, estantes do chão ao teto, incenso e lareira. */
    private static void masterQuarters(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                       int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 17, 15, 7, "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks",
                minX, minZ, maxX, maxZ, out);
        int base = t.sample(cx, cz).surface + 1;
        for (int x = cx - 7; x <= cx + 7; x++)
            for (int y = 1; y <= 6; y++)
                put(out, x, base + y, cz - 6, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, cz - 6, "verden_world:lareira_pedra[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, cz - 6, "minecraft:air", minX, minZ, maxX, maxZ);
        put(out, cx + 4, base + 1, cz - 1, "minecraft:lectern[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx - 4, base + 1, cz - 1, "verden_world:mesa_mapas", minX, minZ, maxX, maxZ);
        put(out, cx - 4, base + 1, cz + 3, "minecraft:candle[candles=3,lit=true]", minX, minZ, maxX, maxZ);
    }

    /** Pedras no topo da montanha onde se senta para olhar o horizonte. */
    private static void lookout(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        for (int[] rock : new int[][]{{-4, -3, 2}, {-3, -4, 1}, {3, -4, 1}, {5, 1, 2}, {-5, 2, 1}, {1, 5, 1}}) {
            int y = t.sample(cx + rock[0], cz + rock[1]).surface;
            for (int i = 1; i <= rock[2]; i++)
                put(out, cx + rock[0], y + i, cz + rock[1], "minecraft:andesite", minX, minZ, maxX, maxZ);
        }
        int y = t.sample(cx, cz).surface;
        for (int dx = -1; dx <= 1; dx++)
            put(out, cx + dx, y + 1, cz, "minecraft:spruce_stairs[facing=south]", minX, minZ, maxX, maxZ);
    }

    private static void sign(Trees.Sink out, int x, int y, int z, String text,
                             int minX, int minZ, int maxX, int maxZ) {
        put(out, x, y, z, "minecraft:spruce_sign[rotation=0]#" + text, minX, minZ, maxX, maxZ);
    }

    /** Quarteirão doméstico compacto, com variação de fachadas e interiores mobiliados. */
    private static void residentialQuarter(VerdenTerrain t, int cx, int cz, int seed,
                                           int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int gx = -2; gx <= 2; gx++) for (int gz = -1; gz <= 1; gz++) {
            int hash = mix(gx * 73 + seed, gz * 97 - seed);
            if (Math.floorMod(hash, 9) == 0) continue;
            int x = cx + gx * 22 + Math.floorMod(hash >>> 5, 5) - 2;
            int z = cz + gz * 22 + Math.floorMod(hash >>> 11, 5) - 2;
            int w = 9 + Math.floorMod(hash >>> 17, 3) * 2;
            int d = 9 + Math.floorMod(hash >>> 23, 3) * 2;
            int[] bent = bend(t, x, z);
            x = bent[0];
            z = bent[1];
            house(t, x, z, w, d, hash, minX, minZ, maxX, maxZ, out);
        }
        // Vielas estreitas entre os lotes; os caminhos não atravessam as casas.
        for (int gx = -2; gx < 2; gx++)
            road(t, cx + gx * 22 + 11, cz - 34, cx + gx * 22 + 11, cz + 34, 2,
                    minX, minZ, maxX, maxZ, out);
        for (int gz = -1; gz < 1; gz++)
            road(t, cx - 56, cz + gz * 22 + 11, cx + 56, cz + gz * 22 + 11, 2,
                    minX, minZ, maxX, maxZ, out);
        for (int gx = -2; gx < 2; gx++) for (int gz = -1; gz < 1; gz++)
            if (Math.floorMod(gx + gz, 2) == 0)
                streetLamp(t, cx + gx * 22 + 11, cz + gz * 22 + 11,
                        minX, minZ, maxX, maxZ, out);
    }

    private static void house(VerdenTerrain t, int cx, int cz, int w, int d, int hash,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.river || c.lake || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String wall = Math.floorMod(hash, 3) == 0 ? "minecraft:polished_diorite"
                : Math.floorMod(hash, 3) == 1 ? "minecraft:polished_andesite" : "minecraft:calcite";
        String floor = Math.floorMod(hash >>> 4, 2) == 0 ? "minecraft:spruce_planks" : "minecraft:dark_oak_planks";
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, floor, minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= 4; y++) {
                    boolean door = z == z1 && x == cx && y <= 2;
                    boolean window = y >= 2 && y <= 3
                            && ((z == z0 || z == z1) && Math.abs(x - cx) == 2
                            || (x == x0 || x == x1) && Math.abs(z - cz) == 2);
                    if (!door) put(out, x, base + y, z,
                            window ? "minecraft:light_blue_stained_glass_pane" : wall,
                            minX, minZ, maxX, maxZ);
                }
            }
        // Telhado inclinado de madeira escura, com frontões fechados e chaminé.
        int rx0 = x0 - 1, rx1 = x1 + 1, rz0 = z0 - 1, rz1 = z1 + 1;
        int half = (rx1 - rx0) / 2;
        for (int dx = -half; dx <= half; dx++) {
            int x = cx + dx, rise = (half - Math.abs(dx) + 1) / 2;
            int roofY = base + 5 + rise;
            String stair = dx < 0 ? "minecraft:spruce_stairs[facing=west]"
                    : dx > 0 ? "minecraft:spruce_stairs[facing=east]" : "minecraft:spruce_planks";
            for (int z = rz0; z <= rz1; z++) put(out, x, roofY, z, stair, minX, minZ, maxX, maxZ);
            int gable = Math.max(0, half - Math.abs(dx)) / 2;
            for (int dy = 0; dy < gable; dy++) {
                put(out, x, base + 5 + dy, rz0, wall, minX, minZ, maxX, maxZ);
                put(out, x, base + 5 + dy, rz1, wall, minX, minZ, maxX, maxZ);
            }
        }
        for (int z = rz0; z <= rz1; z++)
            put(out, cx, base + 5 + (half + 1) / 2, z, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
        put(out, cx, base + 1, z1, "minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, z1, "minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-w / 4, w / 4}) {
            put(out, cx + dx, base + 1, z1 + 1, "minecraft:spruce_slab[type=bottom]", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, z1 + 1, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
        }
        int chimneyX = x0 + 1, chimneyZ = z0 + 1;
        for (int y = base + 4; y <= base + 7; y++)
            put(out, chimneyX, y, chimneyZ, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        put(out, chimneyX, base + 8, chimneyZ, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        // Limpa o volume interno para que folhas e plantas geradas antes da casa
        // não ocupem quartos nem impeçam a colocação do mobiliário.
        for (int x = x0 + 1; x < x1; x++)
            for (int z = z0 + 1; z < z1; z++)
                for (int y = base + 1; y <= base + 4; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        put(out, cx, base + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        SettlementInteriorStructures.furnishHome(t, cx, cz, w, d, hash, minX, minZ, maxX, maxZ, out);
    }

    /**
     * Entorta ruas e lotes juntos, para o casario seguir o vale em vez de formar uma grade. A
     * deformação é suave, então quem era vizinho continua vizinho.
     */
    private static int[] bend(VerdenTerrain t, int x, int z) {
        Location city = t.byId.get("montainezz");
        return new int[]{x + (int) Math.round(5 * Math.sin((z - city.z) / 29.0)),
                z + (int) Math.round(5 * Math.sin((x - city.x) / 37.0))};
    }

    private static void streetLamp(VerdenTerrain t, int x, int z, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        int[] bent = bend(t, x, z);
        x = bent[0];
        z = bent[1];
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater() || c.river || c.lake) return;
        for (int dy = 1; dy <= 3; dy++)
            put(out, x, c.surface + dy, z, "minecraft:andesite_wall", minX, minZ, maxX, maxZ);
        put(out, x, c.surface + 4, z, "minecraft:soul_lantern", minX, minZ, maxX, maxZ);
    }

    private static void road(VerdenTerrain t, int x1, int z1, int x2, int z2, int width,
                             int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(z2 - z1));
        int dx = Integer.compare(x2, x1), dz = Integer.compare(z2, z1);
        int nx = -dz, nz = dx;
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / Math.max(1, steps);
            int z = z1 + (z2 - z1) * i / Math.max(1, steps);
            int[] bent = bend(t, x, z);
            x = bent[0];
            z = bent[1];
            for (int side = -width / 2; side <= width / 2; side++) {
                int px = x + nx * side, pz = z + nz * side;
                Column c = t.sample(px, pz);
                if (c.sea || c.hasWater() || px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                int mix = Math.floorMod(mix(px, pz), 10);
                put(out, px, c.surface, pz, mix < 5 ? "minecraft:cobblestone" : mix < 8 ? "minecraft:andesite"
                        : "minecraft:gravel", minX, minZ, maxX, maxZ);
                for (int air = 1; air <= 3; air++)
                    put(out, px, c.surface + air, pz, "minecraft:air", minX, minZ, maxX, maxZ);
            }
        }
    }

    /** Academia de Discípulos do Norte: pátio com colunas, salão de vitrais, arquivos e estátuas. */
    private static void academy(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                int maxX, int maxZ, Trees.Sink out) {
        int hx = cx - 14, hz = cz - 196;
        building(t, hx, hz, 58, 30, 13, "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks",
                minX, minZ, maxX, maxZ, out);
        int base = t.sample(hx, hz).surface + 1;
        // Vitrais altos voltados para o pátio.
        for (int dx = -24; dx <= 24; dx += 6) {
            if (Math.abs(dx) < 6) continue;
            for (int y = 3; y <= 9; y++) for (int w = 0; w <= 1; w++)
                put(out, hx + dx + w, base + y, hz + 14,
                        y % 3 == 0 ? "minecraft:purple_stained_glass" : "minecraft:light_blue_stained_glass",
                        minX, minZ, maxX, maxZ);
        }
        // Arquivos do mosteiro ao fundo, do chão quase ao teto.
        for (int dx = -26; dx <= 26; dx++)
            for (int y = 1; y <= 7; y++)
                if (Math.floorMod(dx, 9) != 0)
                    put(out, hx + dx, base + y, hz - 13, "minecraft:bookshelf", minX, minZ, maxX, maxZ);
        // Pátio pavimentado com colunata dos dois lados e braseiros de chama pálida.
        for (int dx = -30; dx <= 30; dx++) for (int dz = 18; dz <= 68; dz++) {
            int x = hx + dx, z = hz + dz;
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            int y = t.sample(x, z).surface;
            put(out, x, y, z, (Math.floorMod(dx, 6) == 0 || Math.floorMod(dz, 6) == 0)
                    ? "minecraft:polished_andesite" : "minecraft:smooth_stone", minX, minZ, maxX, maxZ);
            for (int air = 1; air <= 10; air++) put(out, x, y + air, z, "minecraft:air", minX, minZ, maxX, maxZ);
            boolean column = Math.abs(dx) == 28 && Math.floorMod(dz, 7) == 0;
            if (column) {
                for (int h = 1; h <= 8; h++)
                    put(out, x, y + h, z, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
                put(out, x, y + 9, z, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
            }
            if (Math.abs(dx) >= 27) put(out, x, y + 10, z, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        }
        // Estátuas dos antigos mestres e postes de chama pálida.
        for (int dx : new int[]{-16, 16}) for (int dz : new int[]{30, 54}) {
            int x = hx + dx, z = hz + dz, y = t.sample(x, z).surface;
            put(out, x, y + 1, z, "minecraft:chiseled_stone_bricks", minX, minZ, maxX, maxZ);
            put(out, x, y + 2, z, "minecraft:diorite_wall", minX, minZ, maxX, maxZ);
            put(out, x, y + 3, z, "minecraft:polished_diorite", minX, minZ, maxX, maxZ);
            put(out, x + 3, y + 1, z, "minecraft:andesite_wall", minX, minZ, maxX, maxZ);
            put(out, x + 3, y + 2, z, "minecraft:soul_lantern", minX, minZ, maxX, maxZ);
        }
        sign(out, hx + 4, base, hz + 17, "Academia|do Norte", minX, minZ, maxX, maxZ);
    }

    /** Salão da Alvorada: a enfermaria junto à Academia, com camas às janelas e luz de cristal. */
    private static void infirmary(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                  int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 23, 31, 8, "minecraft:stone_bricks", "minecraft:polished_andesite",
                minX, minZ, maxX, maxZ, out);
        int base = t.sample(cx, cz).surface + 1;
        for (int dz = -11; dz <= 9; dz += 5) for (int side : new int[]{-1, 1}) {
            put(out, cx + side * 9, base + 1, cz + dz,
                    "minecraft:white_bed[facing=" + (side < 0 ? "west" : "east") + ",part=foot]", minX, minZ, maxX, maxZ);
            put(out, cx + side * 10, base + 1, cz + dz,
                    "minecraft:white_bed[facing=" + (side < 0 ? "west" : "east") + ",part=head]", minX, minZ, maxX, maxZ);
            for (int y = 2; y <= 4; y++)
                put(out, cx + side * 11, base + y, cz + dz, "minecraft:glass_pane", minX, minZ, maxX, maxZ);
            put(out, cx + side * 9, base + 1, cz + dz + 2, "minecraft:barrel", minX, minZ, maxX, maxZ);
        }
        for (int dz = -10; dz <= 10; dz += 5)
            put(out, cx, base + 8, cz + dz, "minecraft:sea_lantern", minX, minZ, maxX, maxZ);
        put(out, cx - 3, base + 1, cz - 13, "minecraft:brewing_stand", minX, minZ, maxX, maxZ);
        put(out, cx + 3, base + 1, cz - 13, "minecraft:water_cauldron[level=3]", minX, minZ, maxX, maxZ);
        sign(out, cx + 3, base, cz + 18, "Salão da|Alvorada", minX, minZ, maxX, maxZ);
    }

    /** A Casa da Paz, no cume: pavilhão redondo de colunas brancas, aberto para as nuvens. */
    private static void peaceHouse(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        if (maxX < cx - 20 || minX > cx + 20 || maxZ < cz - 20 || minZ > cz + 20) return;
        int base = t.sample(cx, cz).surface + 1;
        for (int dx = -18; dx <= 18; dx++) for (int dz = -18; dz <= 18; dz++) {
            double d = Math.hypot(dx, dz);
            if (d > 17.5) continue;
            int x = cx + dx, z = cz + dz;
            for (int y = Math.min(base - 1, t.sample(x, z).surface); y < base - 1; y++)
                put(out, x, y, z, "minecraft:cobblestone", minX, minZ, maxX, maxZ);
            put(out, x, base - 1, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
            for (int y = base; y <= base + 16; y++) put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
            if (d <= 13.5) {
                // Cúpula baixa sobre as colunas.
                int rise = (int) Math.round(Math.sqrt(13.5 * 13.5 - d * d) * 0.5);
                put(out, x, base + 8 + rise, z, d > 12 ? "minecraft:stone_brick_slab" : "minecraft:smooth_quartz",
                        minX, minZ, maxX, maxZ);
            }
        }
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            int x = cx + (int) Math.round(Math.cos(angle) * 12), z = cz + (int) Math.round(Math.sin(angle) * 12);
            for (int y = 0; y <= 9; y++) put(out, x, base + y, z, "minecraft:quartz_pillar", minX, minZ, maxX, maxZ);
        }
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            put(out, cx + (int) Math.round(Math.cos(angle) * 5), base, cz + (int) Math.round(Math.sin(angle) * 5),
                    "minecraft:white_carpet", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base, cz, "minecraft:candle[candles=4,lit=true]", minX, minZ, maxX, maxZ);
        sign(out, cx - 15, base, cz + 2, "Casa da Paz", minX, minZ, maxX, maxZ);
    }

    private static void smallTemple(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 19, 15, 6, "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int x : new int[]{cx - 7, cx - 2, cx + 3, cx + 8})
            for (int y = 1; y <= 7; y++)
                put(out, x, base + y, cz + 8, "minecraft:polished_andesite", minX, minZ, maxX, maxZ);
        for (int x = cx - 9; x <= cx + 9; x++)
            put(out, x, base + 8, cz + 8, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-5, 5})
            put(out, cx + dx, base + 7, cz - 8, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void tents(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                             int maxX, int maxZ, Trees.Sink out) {
        for (int i = 0; i < 4; i++) {
            int tx = cx + (i % 2 == 0 ? -28 : 28);
            int tz = cz + (i < 2 ? -20 : 20);
            Column c = t.sample(tx, tz);
            if (c.sea || c.hasWater()) continue;
            int base = c.surface + 1;
            for (int dx = -5; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) {
                int rise = Math.max(0, 3 - Math.abs(dx) / 2 - Math.abs(dz) / 3);
                if (rise > 0)
                    put(out, tx + dx, base + rise, tz + dz,
                            (i % 2 == 0) ? "minecraft:white_wool" : "minecraft:light_gray_wool",
                            minX, minZ, maxX, maxZ);
            }
            for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-3, 3})
                for (int y = 1; y <= 3; y++)
                    put(out, tx + dx, base + y, tz + dz, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
            put(out, tx, base + 1, tz, "minecraft:campfire[lit=false]", minX, minZ, maxX, maxZ);
        }
    }

    /** Pontos de plantio dos ipês rosas (cerejeiras do Minecraft) pelas encostas. */
    public static java.util.List<int[]> cherrySpots(int cityX, int cityZ) {
        java.util.List<int[]> spots = new java.util.ArrayList<>();
        int[][] groves = {{-175, 215}, {175, 215}, {-205, -135}, {-70, -285}, {60, -285}, {285, -135},
                {-285, 140}, {285, 140}, {-55, 215}, {60, 215}};
        for (int[] grove : groves)
            for (int dx = -18; dx <= 18; dx += 12)
                for (int dz = -12; dz <= 12; dz += 12)
                    spots.add(new int[]{cityX + grove[0] + dx + Math.floorMod(dz * 7 + dx, 5),
                            cityZ + grove[1] + dz + Math.floorMod(dx * 3 + dz, 7)});
        return spots;
    }

    /** Taverna de montanha: salão aquecido, balcão, cozinha e mobiliário de mods. */
    private static void mountainTavern(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                       int maxX, int maxZ, Trees.Sink out) {
        building(t, cx, cz, 24, 18, 8, "minecraft:stone_bricks", "minecraft:spruce_planks",
                minX, minZ, maxX, maxZ, out);
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        put(out, cx, base + 1, cz + 2, "verden_world:tavern_table", minX, minZ, maxX, maxZ);
        put(out, cx - 2, base + 1, cz + 2, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 1, cz + 2, "handcrafted:oak_chair", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 1, cz - 4, "minecraft:smoker", minX, minZ, maxX, maxZ);
        put(out, cx - 6, base + 1, cz - 8, "verden_world:lareira_pedra[facing=south]", minX, minZ, maxX, maxZ);
        put(out, cx + 8, base + 2, cz - 4, "verden_world:canecas", minX, minZ, maxX, maxZ);
        put(out, cx + 8, base + 1, cz - 4, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 6, base + 1, cz - 4, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx + 8, base + 1, cz + 4, "handcrafted:oak_shelf", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 1, cz + 4, "another_furniture:oak_drawer", minX, minZ, maxX, maxZ);
        // Chaminé exterior ligada à cozinha.
        for (int y = base + 5; y <= base + 10; y++)
            put(out, cx - 9, y, cz - 5, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
        put(out, cx - 9, base + 11, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        streetLamp(t, cx + 15, cz + 13, minX, minZ, maxX, maxZ, out);
    }

    private static void building(VerdenTerrain t, int cx, int cz, int w, int d, int height,
                                 String wall, String detail, int minX, int minZ,
                                 int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++)
            for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                if (edge) for (int y = 1; y <= height; y++) {
                    boolean door = z == z1 && x == cx && y <= 2;
                    boolean window = y >= 3 && y <= height - 2
                            && ((z == z0 || z == z1) && Math.abs(x - cx) <= 1);
                    if (!door) put(out, x, base + y, z, window ? "minecraft:glass_pane"
                            : y == height ? detail : wall, minX, minZ, maxX, maxZ);
                }
            }
        // Limpa o interior antes de mobiliar; folhas e plantas não podem ficar nos cômodos.
        for (int x = x0 + 1; x < x1; x++)
            for (int z = z0 + 1; z < z1; z++)
                for (int y = base + 1; y < base + height; y++)
                    put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
        // Telhado em níveis, com beiral e coroamento: evita a cobertura plana de escadas
        // que deixava todos os edifícios com a mesma silhueta quadrada.
        int roofX0 = x0 - 1, roofX1 = x1 + 1, roofZ0 = z0 - 1, roofZ1 = z1 + 1;
        for (int x = roofX0; x <= roofX1; x++) for (int z = roofZ0; z <= roofZ1; z++) {
            int rise = Math.min(4, Math.min(Math.min(x - roofX0, roofX1 - x),
                    Math.min(z - roofZ0, roofZ1 - z)));
            put(out, x, base + height + 1 + rise, z,
                    rise == 0 ? "minecraft:stone_brick_stairs" : "minecraft:stone_brick_slab",
                    minX, minZ, maxX, maxZ);
        }
        for (int x : new int[]{cx - 2, cx + 2}) {
            put(out, x, base + height + 5, cz, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
            put(out, x, base + height + 6, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 1, z1, "minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 2, z1, "minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false,powered=false]", minX, minZ, maxX, maxZ);
        // Pórtico e degraus da entrada principal.
        for (int x : new int[]{cx - w / 4, cx + w / 4})
            for (int y = 1; y <= Math.min(height, 7); y++)
                put(out, x, base + y, z1 + 1, detail, minX, minZ, maxX, maxZ);
        for (int step = 1; step <= 3; step++)
            for (int dx = -2; dx <= 2; dx++) {
                int sx = cx + dx, sz = z1 + step;
                Column ground = t.sample(sx, sz);
                if (!ground.sea && !ground.hasWater())
                    put(out, sx, ground.surface, sz, "minecraft:stone_brick_stairs[facing=south]", minX, minZ, maxX, maxZ);
            }
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,w,d,height,minX,minZ,maxX,maxZ,out);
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
