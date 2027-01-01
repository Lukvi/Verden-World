package io.github.lukvi.verdenworld.core;

/** A caverna dos seguidores de Mörk no Pântano Nadder: fenda entre raízes, salão, jaulas e saída desmoronada. */
public final class MorkeCave {
    private MorkeCave() { }

    public static final String SITE = "pantano_nadder";
    public static final int DEPTH = 20;
    private static final String AIR = "minecraft:air";

    /** Salas em coordenadas relativas ao centro: x0, z0, x1, z1, altura. */
    private static final int[][] ROOMS = {
            {-12, -12, 11, 9, 9}, {-32, -10, -16, 6, 5}, {-15, -4, -13, -1, 4},
            {-2, 10, 1, 13, 5}, {-5, 13, -2, 16, 5}, {-2, 16, 1, 18, 5},
            {12, -7, 16, -4, 4}, {16, -9, 19, -5, 4}, {19, -12, 22, -8, 4}, {22, -16, 34, -3, 8}};

    /** Altura do piso: enterrado sob o pântano. */
    public static int floor(VerdenTerrain t) {
        Location at = t.byId.get(SITE);
        if (at == null) return 40;
        Column c = new Column();
        t.sample(at.x, at.z, c);
        return Math.max(12, c.surface - DEPTH);
    }

    private static boolean open(int x, int z) {
        for (int[] r : ROOMS) if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) return true;
        return false;
    }

    private static int height(int x, int z) {
        int h = 0;
        for (int[] r : ROOMS) if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) h = Math.max(h, r[4]);
        return h;
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location at = t.byId.get(SITE);
        if (at == null || maxX < at.x - 40 || minX > at.x + 42 || maxZ < at.z - 24 || minZ > at.z + 52) return;
        int base = floor(t);
        Trees.Sink local = (x, y, z, id) -> {
            int wx = at.x + x, wz = at.z + z;
            if (wx >= minX && wx <= maxX && wz >= minZ && wz <= maxZ) out.set(wx, base + y, wz, id);
        };
        for (int x = minX - at.x; x <= maxX - at.x; x++)
            for (int z = minZ - at.z; z <= maxZ - at.z; z++) column(x, z, local);
        stairs(local);
        tree(local);
        hall(local);
        statue(local);
        door(local);
        cages(local);
        collapse(local);
    }

    private static String rock(int x, int y, int z) {
        long h = Trees.mix(x * 31 + y, z, 4321);
        int r = (int) ((h >>> 12) & 63);
        if (r == 0) return "verden_world:runa_morke_azul";
        if (r == 1) return "verden_world:runa_morke_roxa";
        return r < 24 ? "minecraft:blackstone" : r < 34 ? "minecraft:black_concrete_powder" : "minecraft:deepslate";
    }

    private static void column(int x, int z, Trees.Sink out) {
        if (open(x, z)) {
            int h = height(x, z);
            out.set(x, -1, z, ((Trees.mix(x, z, 99) >>> 5) & 7) == 0 ? "minecraft:blackstone" : "minecraft:deepslate_tiles");
            for (int y = 0; y < h; y++) out.set(x, y, z, AIR);
            for (int y = h; y <= h + 1; y++) out.set(x, y, z, rock(x, y, z));
            return;
        }
        int h = 0;
        for (int dx = -2; dx <= 2; dx++)
            for (int dz = -2; dz <= 2; dz++) h = Math.max(h, height(x + dx, z + dz));
        if (h > 0) for (int y = -1; y <= h + 1; y++) out.set(x, y, z, rock(x, y, z));
    }

    /** Descida estreita, um degrau por bloco, da raiz até o salão. */
    private static void stairs(Trees.Sink out) {
        for (int i = 0; i <= DEPTH; i++) {
            int z = 19 + i, y = i;
            for (int x = -2; x <= 2; x++) {
                out.set(x, y - 1, z, Math.abs(x) == 2 ? rock(x, y, z) : "minecraft:mud_bricks");
                for (int k = 0; k <= 4; k++) {
                    boolean wall = Math.abs(x) == 2 || k == 4;
                    if (wall && y + k > DEPTH + 1) continue;
                    out.set(x, y + k, z, wall ? (k == 2 ? "minecraft:muddy_mangrove_roots" : "minecraft:packed_mud") : AIR);
                }
            }
        }
    }

    /** A grande árvore sobre a fenda. */
    private static void tree(Trees.Sink out) {
        int top = DEPTH, mouth = 19 + DEPTH + 1;
        for (int y = 0; y < 16; y++) {
            int r = y < 3 ? 5 - y : 2;
            for (int x = -r; x <= r; x++)
                for (int z = -r; z <= r; z++)
                    if (x * x + z * z <= r * r + 1) out.set(x, top + y, mouth + 3 + z, "minecraft:dark_oak_wood");
        }
        for (int y = 0; y < 3; y++)
            for (int z = -1; z <= 4; z++)
                for (int x = -1; x <= 0; x++) out.set(x, top + y, mouth + z - 2, AIR);
        for (int x = -7; x <= 7; x++)
            for (int y = -2; y <= 3; y++)
                for (int z = -7; z <= 7; z++)
                    if (x * x / 49.0 + y * y / 9.0 + z * z / 49.0 <= 1 && ((Trees.mix(x, z, y + 7) >>> 9) & 7) != 0)
                        out.set(x, top + 16 + y, mouth + 3 + z, "minecraft:dark_oak_leaves[persistent=true]");
    }

    private static void hall(Trees.Sink out) {
        for (int[] p : new int[][] {{-9, -10}, {6, -10}, {9, -5}, {9, 3}, {4, 6}, {-7, 6}, {-10, -3}})
            for (int y = 0; y < 9; y++)
                out.set(p[0], y, p[1], y == 3 ? "verden_world:runa_morke_roxa" : "minecraft:polished_basalt");
        for (int x = -6; x <= 4; x++)
            for (int z = -8; z <= 2; z++) {
                int d = Math.max(Math.abs(x + 1), Math.abs(z + 3));
                if (d <= 4) out.set(x, 0, z, d == 4 ? "minecraft:polished_blackstone_slab" : "minecraft:polished_blackstone");
                if (d <= 2) out.set(x, 1, z, d == 2 ? "minecraft:polished_blackstone_slab" : "minecraft:polished_blackstone");
            }
        for (int x = -2; x <= 0; x++) out.set(x, 2, -3, "minecraft:crying_obsidian");
        for (int a = 0; a < 360; a += 12) {
            int x = -1 + (int) Math.round(7 * Math.cos(Math.toRadians(a)));
            int z = -2 + (int) Math.round(7 * Math.sin(Math.toRadians(a)));
            out.set(x, -1, z, a % 24 == 0 ? "verden_world:runa_morke_roxa" : "verden_world:runa_morke_azul");
        }
    }

    /** Olhos da estátua, em relação ao centro e ao piso: apagados até Fark os despertar. */
    public static final int[][] EYES = {{-2, 7, -10}, {0, 7, -10}};

    /** Mörk atrás do altar: corpo, asas abertas e coroa. */
    private static void statue(Trees.Sink out) {
        for (int y = 0; y < 7; y++)
            for (int x = -3; x <= 1; x++)
                if (y < 2 || x > -3 && x < 1) out.set(x, y, -11, "minecraft:polished_blackstone_bricks");
        for (int i = 1; i <= 7; i++)
            for (int y = Math.max(2, i / 2 + 1); y <= Math.min(8, 4 + i / 2 + (i & 1)); y++) {
                String feather = (i & 1) == 0 ? "minecraft:black_concrete" : "minecraft:obsidian";
                out.set(-2 - i, y, -12, feather);
                out.set(i, y, -12, feather);
            }
        for (int x = -2; x <= 0; x++)
            for (int y = 6; y <= 7; y++) out.set(x, y, -11, "minecraft:gilded_blackstone");
        for (int[] eye : EYES) out.set(eye[0], eye[1], eye[2], "minecraft:blackstone");
        for (int x = -3; x <= 1; x++)
            out.set(x, 8, -10, (x & 1) == 0 ? "minecraft:dark_oak_fence" : "minecraft:mangrove_roots");
    }

    /** Três selos: x, y, z em relação ao centro e ao piso. Ordem: fogo, gelo, tempestade. */
    public static final int[][] SEALS = {{-2, 1, 11}, {1, 1, 11}, {-5, 1, 15}};
    public static final String[] SEAL_IDS = {"selo_morke_fogo", "selo_morke_gelo", "selo_morke_tempestade"};

    /** A porta do salão só cede quando os três selos estão acesos. */
    private static void door(Trees.Sink out) {
        for (int x = -2; x <= 1; x++)
            for (int y = 0; y < 5; y++) out.set(x, y, 10, "minecraft:reinforced_deepslate");
        for (int i = 0; i < SEALS.length; i++) {
            out.set(SEALS[i][0], 0, SEALS[i][2], "minecraft:chiseled_polished_blackstone");
            out.set(SEALS[i][0], SEALS[i][1], SEALS[i][2], "verden_world:" + SEAL_IDS[i]);
        }
    }

    private static void cages(Trees.Sink out) {
        for (int x0 : new int[] {-31, -25, -20})
            for (int z0 : new int[] {-9, 2})
                for (int x = 0; x <= 3; x++)
                    for (int z = 0; z <= 3; z++) {
                        out.set(x0 + x, 3, z0 + z, "minecraft:iron_bars");
                        boolean edge = x == 0 || x == 3 || z == 0 || z == 3;
                        boolean door = x == 1 && z == (z0 < 0 ? 3 : 0);
                        if (edge && !door) for (int y = 0; y < 3; y++) out.set(x0 + x, y, z0 + z, "minecraft:iron_bars");
                    }
    }

    /** A saída que Luke derrubou: entulho, rachaduras e um rasgo até o céu. */
    private static void collapse(Trees.Sink out) {
        for (int x = 22; x <= 34; x++)
            for (int z = -16; z <= -3; z++) {
                double d = Math.hypot(x - 29, z + 10);
                int pile = (int) Math.max(0, 5 - d + ((Trees.mix(x, z, 17) >>> 7) & 1));
                for (int y = 0; y < pile; y++)
                    out.set(x, y, z, ((x + y + z) & 1) == 0 ? "minecraft:cobbled_deepslate" : "minecraft:gravel");
                if (d < 2.6) for (int y = Math.max(8, pile); y <= DEPTH + 6; y++) out.set(x, y, z, AIR);
                // Borda de rocha quebrada, acima da água do pântano, para o rasgo não inundar a caverna.
                if (d >= 2.6 && d < 4.0) {
                    int top = DEPTH + 2 + (int) ((Trees.mix(x, z, 23) >>> 9) & 1);
                    for (int y = 8; y <= top; y++)
                        out.set(x, y, z, ((x + y * 3 + z) % 5) == 0 ? "minecraft:cobbled_deepslate" : "minecraft:blackstone");
                }
                if (((x * 7 + z * 3) % 11) == 0) out.set(x, -1, z, "minecraft:black_concrete_powder");
            }
    }
}
