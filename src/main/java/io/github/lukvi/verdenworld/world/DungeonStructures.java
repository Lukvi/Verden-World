package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.List;

/**
 * Ruína do Selo: masmorra perto de Flerin. Escada na ruína, antessala com três selos elementais,
 * porta de ardósia reforçada, corredor e salão do Guardião. Criação de gameplay, não dos livros.
 *
 * <p>Coordenadas relativas a (X, Z). Substitui o terreno: primeiro cascas, depois vazios e mobília.</p>
 */
public final class DungeonStructures {
    public static final int X = 68054, Z = 10846;
    /** Primeiro bloco livre na superfície e no piso das salas. */
    public static final int GROUND = 80, FLOOR = GROUND - 14;
    public static final int DOOR_Z = -5, ALTAR_Z = -24;
    public static final int STAIR_TOP_Z = 23;

    /** Elemento de cada selo e sua posição (o bloco que acende fica sobre o pedestal). */
    public record Seal(String element, int dx, int dz) { }

    public static final List<Seal> SEALS = List.of(
            new Seal("fire", -5, 1), new Seal("ice", 5, 1), new Seal("storm", -4, -3));

    private static final String WALL = "minecraft:cut_sandstone", ROUGH = "minecraft:sandstone",
            CARVED = "minecraft:chiseled_sandstone", TILE = "minecraft:deepslate_tiles", AIR = "minecraft:air";
    public static final String DOOR = "minecraft:reinforced_deepslate";

    private DungeonStructures() { }

    private record Room(int x0, int z0, int x1, int z1, int h) { }

    private static final class Brush {
        private final int minX, minZ, maxX, maxZ;
        private final Trees.Sink out;

        Brush(int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
            this.minX = minX;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxZ = maxZ;
            this.out = out;
        }

        void set(int dx, int y, int dz, String id) {
            int x = X + dx, z = Z + dz;
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) out.set(x, y, z, id);
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, String id) {
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++)
                for (int y = y0; y <= y1; y++) set(x, y, z, id);
        }
    }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (maxX < X - 16 || minX > X + 16 || maxZ < Z - 38 || minZ > Z + 30) return;
        Brush b = new Brush(minX, minZ, maxX, maxZ, out);
        int g = GROUND, f = FLOOR;
        List<Room> rooms = new ArrayList<>();
        rooms.add(new Room(-7, -4, 7, 8, 6));        // antessala dos selos
        rooms.add(new Room(-1, -11, 1, DOOR_Z, 3));  // corredor da porta
        rooms.add(new Room(-11, -34, 11, -12, 9));   // salão do Guardião

        // Superfície: limpa o ar e pavimenta o pátio em ruínas.
        b.fill(-7, g, 8, 7, g + 7, 28, AIR);
        for (int x = -6; x <= 6; x++) for (int z = 9; z <= 27; z++) {
            b.fill(x, g - 4, z, x, g - 2, z, ROUGH);
            b.set(x, g - 1, z, Math.floorMod(x * 7 + z * 3, 11) < 3 ? ROUGH : WALL);
        }
        for (Room r : rooms) b.fill(r.x0 - 1, f - 1, r.z0 - 1, r.x1 + 1, f + r.h, r.z1 + 1, WALL);
        for (int z = 9; z < STAIR_TOP_Z; z++) {
            int feet = g - (STAIR_TOP_Z - z);
            b.fill(-2, feet - 2, z, 2, Math.min(g - 1, feet + 4), z, WALL);
        }
        for (Room r : rooms) b.fill(r.x0, f, r.z0, r.x1, f + r.h - 1, r.z1, AIR);
        for (int z = 9; z < STAIR_TOP_Z; z++) {
            int feet = g - (STAIR_TOP_Z - z);
            b.fill(-1, feet, z, 1, feet + 3, z, AIR);
            b.fill(-1, feet - 1, z, 1, feet - 1, z, "minecraft:sandstone_stairs[facing=south]");
        }
        for (Room r : rooms)
            for (int x = r.x0; x <= r.x1; x++) for (int z = r.z0; z <= r.z1; z++)
                b.set(x, f - 1, z, Math.floorMod(x * 3 + z * 5, 7) == 0 ? CARVED : TILE);

        // Pilares quebrados, lanternas e a placa da entrada.
        int[][] pillars = {{-6, 9, 5}, {6, 9, 3}, {-6, 18, 2}, {6, 18, 6}, {-6, 27, 4}, {6, 27, 1}};
        for (int[] p : pillars) {
            b.fill(p[0], g, p[1], p[0], g + p[2] - 1, p[1], WALL);
            b.set(p[0], g + p[2], p[1], p[2] > 3 ? "minecraft:lantern" : CARVED);
        }
        b.set(3, g, 24, "minecraft:oak_sign[rotation=0]" + CityStructures.SIGN
                + "Ruína do Selo|Três selos:|fogo, gelo|e tempestade");

        // Selos, oferendas e porta.
        for (Seal seal : SEALS) {
            b.set(seal.dx, f, seal.dz, CARVED);
            b.set(seal.dx, f + 1, seal.dz, switch (seal.element) {
                case "fire" -> "minecraft:campfire[lit=false]";
                case "ice" -> "minecraft:cauldron";
                default -> "minecraft:lightning_rod[facing=up]";
            });
        }
        b.set(6, f, 7, "minecraft:chest[facing=west]" + CastleStructures.LOOT + "verden_world:chests/seal_offerings");
        b.fill(-1, f, DOOR_Z, 1, f + 2, DOOR_Z, DOOR);
        for (int[] lamp : new int[][]{{-7, -4}, {7, -4}, {-7, 8}, {7, 8}}) b.set(lamp[0], f, lamp[1], "minecraft:lantern");

        // Salão: quatro pilares que servem de abrigo, estrado e o altar.
        for (int sx : new int[]{-6, 5}) for (int sz : new int[]{-29, -18}) {
            b.fill(sx, f, sz, sx + 1, f + 8, sz + 1, WALL);
            b.fill(sx, f + 2, sz, sx + 1, f + 2, sz + 1, CARVED);
        }
        for (int x = -3; x <= 3; x++) for (int z = ALTAR_Z - 3; z <= ALTAR_Z + 3; z++)
            if (x * x + (z - ALTAR_Z) * (z - ALTAR_Z) <= 10) b.set(x, f - 1, z, CARVED);
        b.set(0, f, ALTAR_Z, "minecraft:lodestone");
        for (int x : new int[]{-11, 11}) for (int z = -32; z <= -14; z += 6) b.set(x, f, z, "minecraft:soul_lantern");
        for (int x : new int[]{-8, 0, 8}) b.set(x, f, -34, "minecraft:soul_lantern");
    }
}
