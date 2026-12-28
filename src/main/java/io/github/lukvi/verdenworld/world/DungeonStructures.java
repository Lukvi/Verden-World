package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.List;

/**
 * Masmorras dos selos: entrada em ruínas, antessala com selos elementais, porta de ardósia reforçada,
 * corredor e salão do chefe. A Ruína do Selo e o Templo do Selo são criações de gameplay; o Amálgama
 * (Koold) e Razor (Karamarraw) vêm dos livros, com planta, posição exata e mecânicas adaptadas.
 *
 * <p>Coordenadas relativas ao centro. Substitui o terreno: primeiro cascas, depois vazios e mobília.</p>
 */
public final class DungeonStructures {
    public static final int DOOR_Z = -5, ALTAR_Z = -24, STAIR_TOP_Z = 23, DEPTH = 14;

    /** Elemento de cada selo e sua posição (o bloco que acende fica sobre o pedestal). */
    public record Seal(String element, int dx, int dz) { }

    public enum Site {
        RUIN("ruina_do_selo", 68054, 10846, 80, false,
                "minecraft:cut_sandstone", "minecraft:sandstone", "minecraft:chiseled_sandstone",
                "minecraft:deepslate_tiles", "minecraft:soul_lantern", "Ruína do Selo|Três selos:|fogo, gelo|e tempestade",
                List.of(new Seal("fire", -5, 1), new Seal("ice", 5, 1), new Seal("storm", -4, -3))),
        AMALGAM("caverna_do_amalgama", 14265, -93936, 68, true,
                "minecraft:deepslate", "minecraft:packed_ice", "minecraft:blackstone",
                "minecraft:snow_block", "minecraft:soul_lantern", "Algo pulsa|lá embaixo.|Leve fogo.|Volte vivo.",
                List.of(new Seal("fire", -5, 1), new Seal("fire", 5, 1), new Seal("storm", -4, -3))),
        RAZOR("circulo_de_razor", -15500, 126600, 94, false,
                "minecraft:polished_blackstone_bricks", "minecraft:blackstone", "minecraft:chiseled_polished_blackstone",
                "minecraft:polished_blackstone", "minecraft:soul_lantern", "Nada cresce|aqui.|Não aceite|o acordo.",
                List.of(new Seal("light", -5, 1), new Seal("light", 5, 1), new Seal("fire", -4, -3))),
        CASTHIEL("templo_do_selo", -185030, 15721, 75, false,
                "minecraft:quartz_bricks", "minecraft:smooth_quartz", "minecraft:chiseled_quartz_block",
                "minecraft:calcite", "minecraft:lantern", "O selo de|Casthiel pede|quatro forças",
                List.of(new Seal("light", -5, 1), new Seal("ice", 5, 1), new Seal("storm", -4, -3),
                        new Seal("fire", 4, -3)));

        public final String id;
        /** Centro e primeiro bloco livre na superfície. */
        public final int x, z, ground;
        public final boolean cave;
        final String wall, rough, carved, tile, lamp, sign;
        public final List<Seal> seals;

        Site(String id, int x, int z, int ground, boolean cave, String wall, String rough, String carved,
             String tile, String lamp, String sign, List<Seal> seals) {
            this.id = id;
            this.x = x;
            this.z = z;
            this.ground = ground;
            this.cave = cave;
            this.wall = wall;
            this.rough = rough;
            this.carved = carved;
            this.tile = tile;
            this.lamp = lamp;
            this.sign = sign;
            this.seals = seals;
        }

        /** Piso das salas. */
        public int floor() {
            return ground - DEPTH;
        }
    }

    private static final String AIR = "minecraft:air";
    public static final String DOOR = "minecraft:reinforced_deepslate";

    private DungeonStructures() { }

    private record Room(int x0, int z0, int x1, int z1, int h) { }

    private static final class Brush {
        private final Site site;
        private final int minX, minZ, maxX, maxZ;
        private final Trees.Sink out;

        Brush(Site site, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
            this.site = site;
            this.minX = minX;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxZ = maxZ;
            this.out = out;
        }

        void set(int dx, int y, int dz, String id) {
            int x = site.x + dx, z = site.z + dz;
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) out.set(x, y, z, id);
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, String id) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
                for (int y = y0; y <= y1; y++) set(x, y, z, id);
        }
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Site site : Site.values()) {
            if (maxX < site.x - 16 || minX > site.x + 16 || maxZ < site.z - 38 || minZ > site.z + 30) continue;
            build(new Brush(site, minX, minZ, maxX, maxZ, out), site);
        }
    }

    private static void build(Brush b, Site site) {
        int g = site.ground, f = site.floor();
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room(-7, -4, 7, 8, 6));        // antessala dos selos
        rooms.add(new Room(-1, -11, 1, DOOR_Z, 3));  // corredor da porta
        rooms.add(new Room(-11, -34, 11, -12, 9));   // salão do chefe

        // Superfície: limpa o ar e faz o pátio, com base maciça para encostas.
        b.fill(-7, g, 8, 7, g + 7, 28, AIR);
        for (int x = -6; x <= 6; x++) for (int z = 9; z <= 27; z++) {
            b.fill(x, g - 8, z, x, g - 2, z, site.rough);
            b.set(x, g - 1, z, Math.floorMod(x * 7 + z * 3, 11) < 3 ? site.rough : site.wall);
        }
        for (Room r : rooms) b.fill(r.x0 - 1, f - 1, r.z0 - 1, r.x1 + 1, f + r.h, r.z1 + 1, site.wall);
        for (int z = 9; z < STAIR_TOP_Z; z++) {
            int feet = g - (STAIR_TOP_Z - z);
            b.fill(-2, feet - 2, z, 2, Math.min(g - 1, feet + 4), z, site.wall);
        }
        for (Room r : rooms) b.fill(r.x0, f, r.z0, r.x1, f + r.h - 1, r.z1, AIR);
        for (int z = 9; z < STAIR_TOP_Z; z++) {
            int feet = g - (STAIR_TOP_Z - z);
            b.fill(-1, feet, z, 1, feet + 3, z, AIR);
            b.fill(-1, feet - 1, z, 1, feet - 1, z, "minecraft:stone_brick_stairs[facing=south]");
        }
        for (Room r : rooms)
            for (int x = r.x0; x <= r.x1; x++) for (int z = r.z0; z <= r.z1; z++)
                b.set(x, f - 1, z, Math.floorMod(x * 3 + z * 5, 7) == 0 ? site.carved : site.tile);

        // Pilares quebrados, lanternas e a placa da entrada.
        int[][] pillars = {{-6, 9, 5}, {6, 9, 3}, {-6, 18, 2}, {6, 18, 6}, {-6, 27, 4}, {6, 27, 1}};
        for (int[] p : pillars) {
            b.fill(p[0], g, p[1], p[0], g + p[2] - 1, p[1], site.wall);
            b.set(p[0], g + p[2], p[1], p[2] > 3 ? "minecraft:lantern" : site.carved);
        }
        b.set(3, g, 24, "minecraft:oak_sign[rotation=0]" + CityStructures.SIGN + site.sign);

        // Selos, oferendas e porta.
        for (Seal seal : site.seals) {
            b.set(seal.dx, f, seal.dz, site.carved);
            b.set(seal.dx, f + 1, seal.dz, switch (seal.element) {
                case "fire" -> "minecraft:campfire[lit=false]";
                case "ice" -> "minecraft:cauldron";
                case "light" -> "minecraft:tinted_glass";
                default -> "minecraft:lightning_rod[facing=up]";
            });
        }
        b.set(6, f, 7, "minecraft:chest[facing=west]" + CastleStructures.LOOT + "verden_world:chests/seal_offerings");
        b.fill(-1, f, DOOR_Z, 1, f + 2, DOOR_Z, DOOR);
        for (int[] lamp : new int[][]{{-7, -4}, {7, -4}, {-7, 8}, {7, 8}}) b.set(lamp[0], f, lamp[1], "minecraft:lantern");

        // Salão: quatro pilares que servem de abrigo, estrado e o altar.
        for (int sx : new int[]{-6, 5}) for (int sz : new int[]{-29, -18}) {
            b.fill(sx, f, sz, sx + 1, f + 8, sz + 1, site.wall);
            b.fill(sx, f + 2, sz, sx + 1, f + 2, sz + 1, site.carved);
        }
        for (int x = -3; x <= 3; x++) for (int z = ALTAR_Z - 3; z <= ALTAR_Z + 3; z++)
            if (x * x + (z - ALTAR_Z) * (z - ALTAR_Z) <= 10) b.set(x, f - 1, z, site.carved);
        if (site.cave) cave(b, site, f);
        if (site == Site.RAZOR) deadCircle(b, g);
        b.set(0, f, ALTAR_Z, "minecraft:lodestone");
        for (int x : new int[]{-11, 11}) for (int z = -32; z <= -14; z += 6) b.set(x, f, z, site.lamp);
        for (int x : new int[]{-8, 0, 8}) b.set(x, f, -34, site.lamp);
    }

    /** Cantos arredondados de gelo e rocha e estalactites: o salão vira caverna. */
    private static void cave(Brush b, Site site, int f) {
        for (int x = -11; x <= 11; x++) for (int z = -34; z <= -12; z++) {
            double edge = x * x / 132.0 + (z + 23.0) * (z + 23.0) / 132.0;
            if (edge > 1.0 && Math.abs(x) < 11 && z > -34)
                b.fill(x, f, z, x, f + 8, z, Math.floorMod(x * 5 + z, 4) == 0 ? site.rough : site.wall);
            else if (Math.floorMod(x * 13 + z * 7, 17) == 0)
                b.fill(x, f + 8 - Math.floorMod(x + z, 3), z, x, f + 8, z, site.rough);
        }
    }

    /** O círculo acinzentado onde nada cresce, em volta da entrada. */
    private static void deadCircle(Brush b, int g) {
        for (int x = -14; x <= 14; x++) for (int z = 4; z <= 32; z++) {
            double d = Math.hypot(x, z - 18);
            if (d > 14 || (Math.abs(x) <= 6 && z >= 9 && z <= 27)) continue;
            b.fill(x, g - 6, z, x, g - 2, z, "minecraft:blackstone");
            b.set(x, g - 1, z, d > 12 ? "minecraft:coarse_dirt"
                    : Math.floorMod(x * 3 + z * 7, 5) == 0 ? "minecraft:soul_soil" : "minecraft:light_gray_concrete_powder");
            b.fill(x, g, z, x, g + 7, z, AIR);
        }
    }
}
