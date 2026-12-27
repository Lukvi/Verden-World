package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.List;

/**
 * Fortalezas escavadas na rocha. Dos livros: Muzaloth é uma torre de blocos de pedra escura cravada
 * numa montanha de Koold, com ameias, neve, inúmeras janelas retangulares, um elevador de metal que
 * sobe por dentro da montanha, corredores largos, salões ovais com colunas e tochas, quartos e uma
 * haste metálica articulada no topo. Motry é o presídio esculpido na rocha de uma ilha, com muralhas
 * altas, torres e celas pequenas e úmidas, muitas sem janela. Plantas e medidas são adaptações.
 *
 * <p>Ao contrário do restante das construções, estas substituem o terreno (o gerador as aplica
 * por cima da rocha), então a última colocação vale: primeiro as paredes, depois o vazio.</p>
 */
public final class StrongholdStructures {
    private StrongholdStructures() { }

    private static final String DARK = "minecraft:deepslate_bricks", TILE = "minecraft:deepslate_tiles",
            POLISHED = "minecraft:polished_deepslate", AIR = "minecraft:air";

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location muzaloth = t.byId.get("muzaloth");
        if (muzaloth != null) {
            Canvas c = new Canvas(t, muzaloth, minX, minZ, maxX, maxZ, out);
            if (!c.outside(70)) muzaloth(c, muzaloth.targetY() + 1);
        }
        Location motry = t.byId.get("motry");
        if (motry != null) {
            Canvas c = new Canvas(t, motry, minX, minZ, maxX, maxZ, out);
            if (!c.outside(70)) motry(c, motry.targetY() + 1);
        }
    }

    /** Sala ou corredor: interior de (x0,y,z0) a (x1,y+h-1,z1); {@code oval} arredonda os cantos. */
    private record Room(int x0, int z0, int x1, int z1, int y, int h, boolean oval) {
        boolean has(int x, int z, int grow) {
            if (!oval) return x >= x0 - grow && x <= x1 + grow && z >= z0 - grow && z <= z1 + grow;
            double rx = (x1 - x0) / 2.0 + grow, rz = (z1 - z0) / 2.0 + grow;
            double dx = (x - (x0 + x1) / 2.0) / rx, dz = (z - (z0 + z1) / 2.0) / rz;
            return dx * dx + dz * dz <= 1.0;
        }
    }

    /** Primeiro todas as cascas, depois todos os vazios: passagens entre salas ficam abertas. */
    private static void carve(Canvas c, List<Room> rooms) {
        for (Room r : rooms)
            for (int x = r.x0 - 1; x <= r.x1 + 1; x++) for (int z = r.z0 - 1; z <= r.z1 + 1; z++)
                if (r.has(x, z, 1) && c.sees(x, z)) c.fill(x, r.y - 1, z, x, r.y + r.h, z, DARK);
        for (Room r : rooms)
            for (int x = r.x0; x <= r.x1; x++) for (int z = r.z0; z <= r.z1; z++)
                if (r.has(x, z, 0) && c.sees(x, z)) {
                    c.fill(x, r.y, z, x, r.y + r.h - 1, z, AIR);
                    c.set(x, r.y - 1, z, Math.floorMod(x * 3 + z * 5, 7) == 0 ? POLISHED : TILE);
                }
    }

    private static void pillar(Canvas c, int x, int y, int z, int h) {
        c.fill(x, y, z, x, y + h - 1, z, "minecraft:polished_deepslate_wall");
        c.set(x, y + h - 1, z, POLISHED);
        c.set(x, y, z, POLISHED);
        c.set(x, y + 2, z + 1, "minecraft:wall_torch[facing=south]");
    }

    private static void crates(Canvas c, int x, int y, int z) {
        c.set(x, y, z, "minecraft:barrel[facing=up]");
        c.set(x + 1, y, z, "minecraft:spruce_planks");
        c.set(x, y + 1, z, "minecraft:barrel[facing=up]");
        c.set(x, y, z + 1, "minecraft:barrel[facing=up]");
    }

    private static void bed(Canvas c, int x, int y, int headZ, int footZ, String colour) {
        String facing = headZ < footZ ? "north" : "south";
        c.set(x, y, footZ, "minecraft:" + colour + "_bed[facing=" + facing + ",part=foot]");
        c.set(x, y, headZ, "minecraft:" + colour + "_bed[facing=" + facing + ",part=head]");
    }

    private static void chest(Canvas c, int x, int y, int z, String facing, String loot) {
        c.set(x, y, z, "minecraft:chest[facing=" + facing + "]" + CastleStructures.LOOT + "verden_world:chests/" + loot);
    }

    // ------------------------------------------------------------------ Muzaloth

    /** Altura do topo da montanha acima do piso da entrada e da torre acima do topo. */
    static final int PEAK = CityRelief.MUZALOTH_RISE, TOWER = 28;

    private static void muzaloth(Canvas c, int g) {
        List<Room> rooms = new ArrayList<>();
        // Térreo: galeria de entrada, grande salão oval e alas de dormitórios e depósitos.
        rooms.add(new Room(-3, 15, 3, 43, g, 6, false));
        rooms.add(new Room(-18, -9, 18, 17, g, 9, true));
        rooms.add(new Room(-2, -12, 2, -8, g, 4, false));
        for (int side : new int[]{-1, 1}) {
            rooms.add(new Room(Math.min(side * 17, side * 33), 2, Math.max(side * 17, side * 33), 6, g, 4, false));
            for (int i = 0; i < 2; i++) {
                int a = side < 0 ? -32 + i * 8 : 21 + i * 8;
                rooms.add(new Room(a, -5, a + 5, 0, g, 4, false));
                rooms.add(new Room(a + 2, 1, a + 2, 1, g, 2, false));
                rooms.add(new Room(a, 8, a + 5, 13, g, 4, false));
                rooms.add(new Room(a + 2, 7, a + 2, 7, g, 2, false));
            }
        }
        // Dois pavimentos acima, cada um com salão oval e corredor até o elevador.
        for (int level : new int[]{g + 14, g + 28}) {
            rooms.add(new Room(-14, -5, 14, 17, level, level == g + 14 ? 8 : 7, true));
            rooms.add(new Room(-2, -12, 2, -3, level, 4, false));
            for (int side : new int[]{-1, 1}) {
                rooms.add(new Room(Math.min(side * 13, side * 26), 4, Math.max(side * 13, side * 26), 7, level, 4, false));
                rooms.add(new Room(side < 0 ? -26 : 18, -5, side < 0 ? -18 : 26, 2, level, 4, false));
                rooms.add(new Room(side * 22, 3, side * 22, 3, level, 2, false));
            }
        }
        carve(c, rooms);

        // Entrada no paredão sul: moldura e portão de ferro aberto ao centro.
        c.fill(-6, g - 1, 40, 6, g + 9, 43, DARK);
        c.fill(-3, g, 40, 3, g + 5, 43, AIR);
        for (int x : new int[]{-3, 3}) c.fill(x, g, 41, x, g + 5, 41, "minecraft:iron_bars");
        c.fill(-3, g + 4, 41, 3, g + 5, 41, "minecraft:iron_bars");
        for (int x : new int[]{-5, 5}) c.set(x, g + 3, 44, "minecraft:wall_torch[facing=south]");
        for (int z = 20; z <= 36; z += 8) {
            c.set(-3, g + 3, z, "minecraft:wall_torch[facing=east]");
            c.set(3, g + 3, z, "minecraft:wall_torch[facing=west]");
        }

        // Salão do térreo: colunas, caixotes, barris e armas encostadas.
        for (int x : new int[]{-11, -5, 5, 11}) for (int z : new int[]{-2, 10}) pillar(c, x, g, z, 9);
        crates(c, -15, g, 1);
        crates(c, 13, g, 6);
        crates(c, 7, g, -6);
        c.set(-8, g, -6, "minecraft:grindstone[face=floor,facing=south]");
        c.set(-7, g, -6, "minecraft:smithing_table");
        chest(c, -10, g, -5, "south", "barracks");
        c.fill(-2, g, 2, 2, g, 4, "minecraft:spruce_slab[type=bottom]");

        for (int side : new int[]{-1, 1}) for (int i = 0; i < 2; i++) {
            int a = side < 0 ? -32 + i * 8 : 21 + i * 8;
            for (int[] room : new int[][]{{-5, -4}, {13, 12}}) {
                if (side < 0) {
                    // Quarto: cama, baú ao pé e uma tocha.
                    bed(c, a + 1, g, room[0], room[1], "gray");
                    bed(c, a + 4, g, room[0], room[1], "brown");
                    chest(c, a + 3, g, room[0], room[0] < 0 ? "south" : "north", "bedroom");
                } else {
                    crates(c, a, g, Math.min(room[0], room[1]));
                    chest(c, a + 4, g, room[0], room[0] < 0 ? "south" : "north", i == 0 ? "kitchen" : "cellar");
                }
                c.set(a, g + 2, (room[0] + room[1]) / 2 + (room[0] < 0 ? 2 : -2), "minecraft:wall_torch[facing=east]");
            }
            c.set(side * 20 + i * side * 8, g + 3, 2, "minecraft:wall_torch[facing=south]");
        }

        // Pavimentos altos: refeitório no primeiro, arquivo e sala de planos no segundo.
        int one = g + 14, two = g + 28;
        for (int level : new int[]{one, two}) {
            for (int x : new int[]{-9, 9}) for (int z : new int[]{1, 11}) pillar(c, x, level, z, level == one ? 8 : 7);
            for (int side : new int[]{-1, 1}) {
                int x = side * 22;
                if (level == one) {
                    bed(c, x - 2, level, -5, -4, "gray");
                    bed(c, x + 2, level, -5, -4, "gray");
                } else {
                    c.fill(x - 4, level, -5, x + 4, level + 2, -5, "minecraft:bookshelf");
                }
                chest(c, x, level, -4, "south", level == one ? "bedroom" : "library");
                c.set(side * 26, level + 2, 0, "minecraft:wall_torch[facing=" + (side < 0 ? "east" : "west") + "]");
            }
        }
        for (int x = -6; x <= 6; x += 12) c.fill(x, one, 3, x, one, 9, "minecraft:spruce_slab[type=top]");
        chest(c, 0, one, 15, "north", "kitchen");
        c.fill(-3, two, 5, 3, two, 8, "minecraft:dark_oak_slab[type=top]");
        c.set(0, two + 1, 6, "minecraft:lantern");
        chest(c, 0, two, 15, "north", "curios");

        muzalothTower(c, g);
    }

    /** Poço do elevador, torre no cume, ameias, neve e a haste metálica do topo. */
    private static void muzalothTower(Canvas c, int g) {
        int summit = g + PEAK, roof = summit + TOWER;
        int cz = -14, r = 11;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            int corner = Math.abs(x) + Math.abs(z);
            if (corner > r * 2 - 4 || !c.sees(x, cz + z)) continue;
            boolean edge = Math.abs(x) == r || Math.abs(z) == r || corner == r * 2 - 4;
            // Fundação dentro do cume, para a torre nascer da rocha.
            c.fill(x, summit - 4, cz + z, x, summit - 1, cz + z, DARK);
            for (int y = summit; y < roof; y++) {
                int level = (y - summit) % 7;
                int along = Math.abs(x) == r ? z : x;
                boolean window = edge && corner < r * 2 - 4 && level >= 2 && level <= 4 && Math.floorMod(along + 1, 4) == 1;
                String block = window ? (Math.floorMod(along * 5 + y / 7, 3) == 0 ? "minecraft:yellow_stained_glass_pane" : "minecraft:black_stained_glass_pane")
                        : edge ? DARK : level == 6 ? "minecraft:spruce_planks" : AIR;
                c.set(x, y, cz + z, block);
            }
            c.set(x, roof, cz + z, edge ? DARK : (Math.floorMod(x * 7 + z * 3, 11) == 0 ? "minecraft:cobbled_deepslate" : TILE));
            if (edge) {
                c.set(x, roof + 1, cz + z, DARK);
                if (Math.floorMod(x + z, 2) == 0) c.set(x, roof + 2, cz + z, DARK);
            } else if (Math.floorMod(x * 31 + z * 17, 9) == 0) {
                c.set(x, roof + 1, cz + z, "minecraft:snow[layers=2]");
            }
        }
        for (int floor = 0; floor < 4; floor++) {
            int y = summit + floor * 7;
            c.set(-r + 1, y + 2, cz, "minecraft:wall_torch[facing=east]");
            c.set(r - 1, y + 2, cz, "minecraft:wall_torch[facing=west]");
            c.set(0, y + 2, cz + r - 1, "minecraft:wall_torch[facing=north]");
            crates(c, 6, y, cz + 5);
        }
        // Porta para o alto da montanha, ao sul da torre.
        c.fill(-1, summit, cz + r, 1, summit + 3, cz + r, AIR);

        // Poço: 3×3 livre, escada ao fundo, correntes da plataforma de metal.
        for (int x = -2; x <= 2; x++) for (int z = -16; z <= -12; z++) {
            boolean wall = Math.abs(x) == 2 || z == -16 || z == -12;
            c.fill(x, g - 1, z, x, roof, z, wall ? DARK : AIR);
        }
        c.fill(-1, g - 1, -15, 1, g - 1, -13, "minecraft:iron_block");
        for (int x : new int[]{-1, 1}) c.fill(x, g + 4, -13, x, roof - 1, -13, "minecraft:chain");
        c.fill(0, g, -15, 0, roof, -15, "minecraft:ladder[facing=south]");
        for (int y : new int[]{g, g + 14, g + 28, summit, summit + 7, summit + 14, summit + 21, roof + 1}) {
            c.fill(-1, y, -12, 1, y + 2, -12, AIR);
            c.set(1, y + 2, -13, "minecraft:lantern[hanging=false]");
        }
        // O patamar de saída no telhado e a haste articulada com os símbolos que pulsam.
        for (int x : new int[]{-2, 2}) c.fill(x, roof + 1, -16, x, roof + 1, -13, "minecraft:polished_deepslate_wall");
        for (int y = roof + 1; y <= roof + 9; y++)
            c.set(6, y, cz + 3, y % 3 == 0 ? "minecraft:chiseled_deepslate" : "minecraft:iron_bars");
        c.set(6, roof + 3, cz + 3, "minecraft:crying_obsidian");
        c.set(6, roof + 6, cz + 3, "minecraft:crying_obsidian");
        c.set(6, roof + 10, cz + 3, "minecraft:lightning_rod");
        for (int x : new int[]{-9, 9}) for (int z : new int[]{cz - 9, cz + 9}) {
            c.set(x, roof + 1, z, "minecraft:polished_deepslate");
            c.set(x, roof + 2, z, "minecraft:torch");
        }
    }

    // ------------------------------------------------------------------ Motry

    private static void motry(Canvas c, int g) {
        int top = g + CityRelief.MOTRY_RISE;
        List<Room> rooms = new ArrayList<>();
        // Túnel do cais até o pátio interno, duas galerias de celas e a sala da guarda.
        rooms.add(new Room(-2, 13, 2, 46, g, 5, false));
        rooms.add(new Room(-28, 9, 28, 13, g, 4, false));
        rooms.add(new Room(-28, -10, 28, -6, g, 4, false));
        rooms.add(new Room(-2, -20, 2, 9, g, 4, false));
        rooms.add(new Room(-8, -28, 8, -18, g, 6, false));
        List<int[]> cells = new ArrayList<>();
        for (int x = -28; x <= 24; x += 5) {
            if (x > -7 && x < 4) continue;
            // {x, z inicial, lado da galeria: -1 quando a cela fica ao norte dela}
            for (int[] cell : new int[][]{{x, 4, -1}, {x, 15, 1}, {x, -4, 1}, {x, -15, -1}}) {
                rooms.add(new Room(cell[0], cell[1], cell[0] + 3, cell[1] + 3, g, 3, false));
                cells.add(cell);
            }
        }
        carve(c, rooms);

        int i = 0;
        for (int[] cell : cells) {
            int x = cell[0], back = cell[2] < 0 ? cell[1] : cell[1] + 3;
            // Vão entre a cela e a galeria, fechado por grades, com porta de ferro.
            int bars = cell[2] < 0 ? cell[1] + 4 : cell[1] - 1;
            c.fill(x, g - 1, bars, x + 3, g - 1, bars, TILE);
            c.fill(x, g, bars, x + 3, g + 2, bars, "minecraft:iron_bars");
            c.set(x + 1, g, bars, "minecraft:iron_door[facing=south,half=lower]");
            c.set(x + 1, g + 1, bars, "minecraft:iron_door[facing=south,half=upper]");
            c.set(x + 2, g + 1, bars + (cell[2] < 0 ? 1 : -1), "minecraft:lever[face=wall,facing=" + (cell[2] < 0 ? "south" : "north") + "]");
            c.set(x + 2, g + 1, bars, "minecraft:polished_deepslate");
            c.set(x, g, back, "minecraft:hay_block");
            if (i % 3 == 0) c.set(x + 3, g, back, "minecraft:water_cauldron[level=1]");
            if (i % 4 == 1) c.set(x + 3, g, back, "minecraft:mossy_cobblestone");
            i++;
        }
        for (int x = -24; x <= 24; x += 12) for (int z : new int[]{11, -8}) c.set(x, g + 3, z, "minecraft:soul_lantern[hanging=true]");
        for (int z = 18; z <= 42; z += 8) c.set(0, g + 4, z, "minecraft:soul_lantern[hanging=true]");
        c.fill(-2, g, 44, 2, g + 4, 44, "minecraft:iron_bars");
        c.fill(-1, g, 44, 1, g + 2, 44, AIR);
        c.fill(-3, g, -24, 3, g, -23, "minecraft:spruce_slab[type=top]");
        chest(c, -7, g, -27, "south", "barracks");
        chest(c, 7, g, -27, "south", "dungeon");
        c.set(-7, g, -19, "minecraft:barrel[facing=up]");

        // Alto do rochedo: pátio, muralhas altas e quatro torres.
        for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
            if (!c.sees(x, z)) continue;
            int edge = Math.max(Math.abs(x), Math.abs(z));
            if (edge >= 33) {
                c.fill(x, top - 2, z, x, top + 8, z, DARK);
                if (edge == 34 && Math.floorMod(x + z, 2) == 0) c.set(x, top + 9, z, DARK);
            } else {
                c.set(x, top - 1, z, Math.floorMod(x * 3 + z, 9) == 0 ? "minecraft:cobblestone" : "minecraft:andesite");
            }
        }
        for (int tx : new int[]{-33, 33}) for (int tz : new int[]{-33, 33}) keepTower(c, tx, tz, top, 5, 18);
        keepTower(c, 0, 6, top, 7, 26);
        // Escada da sala da guarda ao pátio, dentro de um poço de pedra.
        for (int x = -1; x <= 1; x++) for (int z = -30; z <= -28; z++)
            c.fill(x, g, z, x, top + 2, z, x == 0 && z == -29 ? AIR : DARK);
        c.fill(0, g, -29, 0, top + 1, -29, "minecraft:ladder[facing=south]");
        c.fill(0, g, -28, 0, g + 1, -28, AIR);
        c.fill(0, top, -28, 0, top + 1, -28, AIR);
    }

    private static void keepTower(Canvas c, int cx, int cz, int base, int r, int height) {
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            if (!c.sees(cx + x, cz + z)) continue;
            boolean edge = Math.abs(x) == r || Math.abs(z) == r;
            for (int y = 0; y < height; y++) {
                boolean slit = edge && (x == 0 || z == 0) && y % 6 >= 3 && y % 6 <= 4;
                c.set(cx + x, base + y, cz + z, slit ? "minecraft:iron_bars" : edge ? DARK
                        : y % 6 == 5 ? "minecraft:spruce_planks" : AIR);
            }
            c.set(cx + x, base + height, cz + z, TILE);
            if (edge && Math.floorMod(x + z, 2) == 0) c.set(cx + x, base + height + 1, cz + z, DARK);
        }
        // Porta para o sul e escada interna.
        c.fill(cx - 1, base, cz + r, cx + 1, base + 2, cz + r, AIR);
        c.fill(cx, base, cz - r + 1, cx, base + height, cz - r + 1, "minecraft:ladder[facing=south]");
        for (int y = 2; y < height; y += 6) c.set(cx - r + 1, base + y, cz, "minecraft:wall_torch[facing=east]");
        c.set(cx, base + height + 1, cz, "minecraft:soul_lantern[hanging=false]");
    }
}
