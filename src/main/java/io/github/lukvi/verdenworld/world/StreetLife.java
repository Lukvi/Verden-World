package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vida de rua nas capitais e vilas: bancas com toldos na cor da região, barris de chuva,
 * canteiros, lamparinas e estandartes. Cada peça procura um espaço livre das construções,
 * para não nascer cortada por uma parede. Adaptação visual.
 */
public final class StreetLife {
    private static final Set<String> NO_MARKET = Set.of("flerin", "minas_yettus", "grandeza",
            "motry", "muros_terror", "muzaloth", "torre_merlim", "templo_casthiel", "chronyth", "karamarraw");
    private static final int AREA = 125, SIZE = AREA * 2 + 1;

    private interface Builder {
        void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out);
    }

    private static final List<Builder> BUILDERS = List.of(OkseStructures::render, PortoJordStructures::render,
            JordStructures::render, VerfaegStructures::render, NagdaarStructures::render, MontainezzStructures::render,
            GeerdStructures::render, VerooghStructures::render, HyjnottirStructures::render, HjamStructures::render,
            HejuryStructures::render, RodiStructures::render, VillaesStructures::render, KingdomStructures::render,
            FlerinStructures::render);

    /** Ruas: não impedem bancas, mas nenhuma casa nova pode ficar sobre elas. */
    private static final List<Builder> ROADS = List.of(SettlementRoadStructures::render, RegionalRoadStructures::render);

    enum Kind { STALL, BARREL, LAMP, BANNER, HOUSE }

    record Piece(Kind kind, int x, int z) { }

    private record Key(VerdenTerrain terrain, String id) { }

    private static final Map<Key, List<Piece>> PLANS = new ConcurrentHashMap<>();

    private StreetLife() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Location at : terrain.locations) {
            if (!at.isSettlement() || NO_MARKET.contains(at.id)) continue;
            Canvas c = new Canvas(terrain, at, minX, minZ, maxX, maxZ, out);
            if (c.outside(AREA + 4)) continue;
            KingdomStructures.Style style = KingdomStructures.styleOf(at);
            int index = 0;
            for (Piece p : plan(terrain, at)) {
                switch (p.kind()) {
                    case STALL -> stall(c, p.x(), p.z(), style, index++);
                    case BARREL -> barrel(c, p.x(), p.z());
                    case LAMP -> KingdomStructures.lampPost(c, p.x(), p.z(), style);
                    case BANNER -> banner(c, p.x(), p.z(), style);
                    case HOUSE -> home(c, p.x(), p.z(), style);
                }
            }
        }
    }

    /** Posições das peças, calculadas uma vez por localidade e sempre iguais para o mesmo mapa. */
    static List<Piece> plan(VerdenTerrain terrain, Location at) {
        return PLANS.computeIfAbsent(new Key(terrain, at.id), key -> {
            BitSet used = new BitSet(SIZE * SIZE);
            BitSet paved = new BitSet(SIZE * SIZE);
            Canvas probe = new Canvas(terrain, at, at.x - AREA, at.z - AREA, at.x + AREA, at.z + AREA, (x, y, z, id) -> { });
            int[] ground = new int[SIZE * SIZE];
            for (int x = -AREA; x <= AREA; x++)
                for (int z = -AREA; z <= AREA; z++) {
                    ground[index(x, z)] = probe.ground(x, z);
                    if (ground[index(x, z)] == Integer.MIN_VALUE) used.set(index(x, z));
                }
            Trees.Sink mark = (x, y, z, id) -> {
                int dx = x - at.x, dz = z - at.z;
                if (Math.abs(dx) > AREA || Math.abs(dz) > AREA || id.equals("minecraft:air")) return;
                int i = index(dx, dz);
                if (y >= ground[i] - 1) paved.set(i);
                if (y >= ground[i] || id.equals("minecraft:water")) used.set(i);
            };
            for (Builder builder : BUILDERS)
                builder.render(terrain, at.x - AREA, at.z - AREA, at.x + AREA, at.z + AREA, mark);
            for (Builder road : ROADS)
                road.render(terrain, at.x - AREA, at.z - AREA, at.x + AREA, at.z + AREA,
                        (x, y, z, id) -> {
                            int dx = x - at.x, dz = z - at.z;
                            if (Math.abs(dx) <= AREA && Math.abs(dz) <= AREA) paved.set(index(dx, dz));
                        });
            List<Piece> pieces = new ArrayList<>();
            for (int[] p : new int[][]{{-12, 7}, {-4, 9}, {8, 7}, {-12, -10}, {8, -10}}) place(pieces, used, Kind.STALL, p[0], p[1], 4, 3);
            for (int[] p : new int[][]{{-16, 5}, {16, 5}, {-16, -5}, {16, -5}, {6, 18}, {-6, -18}}) place(pieces, used, Kind.BARREL, p[0], p[1], 3, 1);
            for (int[] p : new int[][]{{-5, 22}, {5, 22}, {-5, -22}, {5, -22}, {-24, 5}, {24, -5}}) place(pieces, used, Kind.LAMP, p[0], p[1], 1, 1);
            for (int[] p : new int[][]{{-7, 30}, {5, 30}}) place(pieces, used, Kind.BANNER, p[0], p[1], 3, 1);
            neighbourhood(pieces, used, paved, ground, at);
            return List.copyOf(pieces);
        });
    }

    /** Bairros ao redor do centro: capitais crescem mais que vilas. */
    private static void neighbourhood(List<Piece> pieces, BitSet used, BitSet paved, int[] ground, Location at) {
        int wanted = at.isCapital() ? 90 : 24;
        BitSet blocked = (BitSet) used.clone();
        blocked.or(paved);
        for (int ring = 36; ring <= AREA - 10 && wanted > 0; ring += 17)
            for (int z = -ring; z <= ring && wanted > 0; z += 15)
                for (int x = -ring; x <= ring && wanted > 0; x += 16) {
                    // Só o anel atual, deixando livres as duas avenidas que saem da praça.
                    if (Math.max(Math.abs(x), Math.abs(z)) <= ring - 17 || Math.abs(x) < 9 || Math.abs(z) < 9) continue;
                    if (!free(blocked, x - 7, z - 6, 15, 14) || !level(ground, x, z)) continue;
                    for (int px = x - 7; px <= x + 7; px++)
                        for (int pz = z - 6; pz <= z + 7; pz++) { blocked.set(index(px, pz)); used.set(index(px, pz)); }
                    pieces.add(new Piece(Kind.HOUSE, x, z));
                    wanted--;
                }
    }

    private static boolean level(int[] ground, int x, int z) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int dx = -5; dx <= 5; dx += 5)
            for (int dz = -4; dz <= 4; dz += 4) {
                int g = ground[index(x + dx, z + dz)];
                if (g == Integer.MIN_VALUE) return false;
                low = Math.min(low, g);
                high = Math.max(high, g);
            }
        return high - low <= 3;
    }

    private static void home(Canvas c, int x, int z, KingdomStructures.Style style) {
        int variant = Math.floorMod(x * 31 + z * 17, 6);
        KingdomStructures.house(c, x, z, 4 + variant % 3, variant < 3 ? 3 : 4, 4 + variant % 2, style);
        c.pave(x - 1, z + (variant < 3 ? 4 : 5), x + 1, z + 7, style.road());
    }

    /** Colunas já tomadas por construções ou ruas num retângulo, em índice x * profundidade + z. */
    static BitSet occupancy(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ) {
        int width = maxX - minX + 1, depth = maxZ - minZ + 1;
        BitSet used = new BitSet(width * depth);
        Trees.Sink mark = (x, y, z, id) -> {
            int dx = x - minX, dz = z - minZ;
            if (dx >= 0 && dz >= 0 && dx < width && dz < depth && !id.equals("minecraft:air")) used.set(dx * depth + dz);
        };
        for (Builder builder : BUILDERS) builder.render(terrain, minX, minZ, maxX, maxZ, mark);
        for (Builder road : ROADS) road.render(terrain, minX, minZ, maxX, maxZ, mark);
        return used;
    }

    private static int index(int x, int z) { return (x + AREA) * SIZE + z + AREA; }

    /** Coloca a peça no espaço livre mais próximo do ponto desejado, com um bloco de folga. */
    private static void place(List<Piece> pieces, BitSet used, Kind kind, int x, int z, int width, int depth) {
        for (int ring = 0; ring <= 30; ring++)
            for (int dx = -ring; dx <= ring; dx++)
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring || !free(used, x + dx, z + dz, width, depth)) continue;
                    for (int px = 0; px < width; px++)
                        for (int pz = 0; pz < depth; pz++) used.set(index(x + dx + px, z + dz + pz));
                    pieces.add(new Piece(kind, x + dx, z + dz));
                    return;
                }
    }

    private static boolean free(BitSet used, int x, int z, int width, int depth) {
        for (int px = x - 1; px <= x + width; px++)
            for (int pz = z - 1; pz <= z + depth; pz++)
                if (Math.abs(px) > AREA || Math.abs(pz) > AREA || used.get(index(px, pz))) return false;
        return true;
    }

    private static void barrel(Canvas c, int x, int z) {
        int g = c.ground(x + 1, z);
        if (g == Integer.MIN_VALUE) return;
        c.set(x, g, z, z > 0 ? "minecraft:potted_poppy" : "minecraft:potted_fern");
        c.set(x + 1, g, z, "minecraft:water_cauldron[level=3]");
        c.set(x + 2, g, z, "minecraft:barrel");
    }

    private static void banner(Canvas c, int x, int z, KingdomStructures.Style style) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.fill(x, g, z, x, g + 7, z, "minecraft:spruce_fence");
        c.fill(x + 1, g + 4, z, x + 2, g + 7, z, style.cloth());
    }

    /** Banca de 4 x 3 com balcão, quatro postes e toldo listrado. */
    private static void stall(Canvas c, int x, int z, KingdomStructures.Style style, int index) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int px : new int[]{x, x + 3}) for (int pz : new int[]{z, z + 2})
            c.fill(px, g, pz, px, g + 2, pz, "minecraft:spruce_fence");
        for (int dx = 0; dx <= 3; dx++)
            c.fill(x + dx, g + 3, z, x + dx, g + 3, z + 2, dx % 2 == 0 ? style.cloth() : "minecraft:white_wool");
        String[] goods = {"minecraft:melon", "minecraft:pumpkin", "minecraft:hay_block", "minecraft:barrel", "minecraft:composter"};
        c.set(x + 1, g, z + 1, "minecraft:barrel");
        c.set(x + 2, g, z + 1, "minecraft:spruce_planks");
        c.set(x + 1, g + 1, z + 1, goods[index % goods.length]);
    }
}
