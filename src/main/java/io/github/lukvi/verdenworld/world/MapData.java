package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;

/** O que o mapa GPS sabe das cidades: desenho das ruas e prédios, estabelecimentos e rotas. */
public final class MapData {
    private MapData() { }

    /** Raio em volta do centro que a planta de uma cidade cobre. */
    public static final int EXT = 600;

    public enum Kind {
        TAVERN("Tavernas e bares"), INN("Estalagens"), FOOD("Comida"), SHOP("Lojas"), TAILOR("Alfaiatarias"),
        ARMS("Armas e ferreiros"), HEALTH("Boticas e enfermarias"), BOOKS("Livros e saber"),
        TEMPLE("Templos"), LANDMARK("Lugares marcantes"), STATION("Carruagens e barcos");

        public final String label;

        Kind(String label) { this.label = label; }
    }

    /** Um ponto de interesse; {@code x, z} é a calçada diante da porta, onde se chega. */
    public record Poi(String town, String name, Kind kind, int x, int z) { }

    private record Key(VerdenTerrain terrain, String town) { }

    private static final Map<Key, List<Poi>> CACHE = new ConcurrentHashMap<>();

    /** Cidades e vilas com planta própria. */
    public static List<String> towns(VerdenTerrain terrain) {
        return CityStructures.specs().stream().map(CityStructures.Spec::id)
                .filter(terrain.byId::containsKey).toList();
    }

    /** O que já foi calculado, sem travar quem desenha; vazio enquanto a planta não fica pronta. */
    public static List<Poi> ready(VerdenTerrain terrain, String town) {
        return CACHE.getOrDefault(new Key(terrain, town), List.of());
    }

    public static List<Poi> pois(VerdenTerrain terrain, String town) {
        List<Poi> cached = CACHE.get(new Key(terrain, town));
        if (cached != null) return cached;
        List<Poi> list = new ArrayList<>();
        Location at = terrain.byId.get(town);
        CityStructures.Plan plan = CityStructures.plan(terrain, town);
        if (at != null && plan != null) for (CityStructures.Building b : plan.buildings) {
            Kind kind = kind(b);
            if (kind == null) continue;
            boolean alongX = b.face() == CityStructures.Face.NORTH || b.face() == CityStructures.Face.SOUTH;
            int half = ((alongX ? b.x1() - b.x0() : b.z1() - b.z0()) + 1) / 2;
            int x = switch (b.face()) { case NORTH, SOUTH -> b.x0() + half; case WEST -> b.x0() - 2; case EAST -> b.x1() + 2; };
            int z = switch (b.face()) { case NORTH -> b.z0() - 2; case SOUTH -> b.z1() + 2; default -> b.z0() + half; };
            String name = b.sign() == null ? plain(b.use()) : b.sign().replace('|', ' ');
            list.add(new Poi(town, name, kind, at.x + x, at.z + z));
        }
        if (at != null && town.equals("montainezz")) {
            list.add(new Poi(town, "Academia de Discípulos do Norte", Kind.LANDMARK, at.x, at.z - 176));
            list.add(new Poi(town, "Salão da Alvorada (enfermaria)", Kind.HEALTH, at.x + 56, at.z - 143));
        }
        if (at != null) {
            StationSpots.carriage(terrain, at).ifPresent(spot -> list.add(new Poi(town,
                    "Estação de carruagens", Kind.STATION, (int) spot.x(), (int) spot.z())));
            StationSpots.quay(terrain, at).ifPresent(quay -> list.add(new Poi(town,
                    "Cais dos barcos", Kind.STATION, (int) quay.shore().x(), (int) quay.shore().z())));
        }
        List<Poi> result = List.copyOf(list);
        CACHE.put(new Key(terrain, town), result);
        return result;
    }

    private static Kind kind(CityStructures.Building b) {
        Trades.Kind trade = Trades.of(b.sign());
        return switch (b.use()) {
            case TAVERN -> Kind.TAVERN;
            case INN -> Kind.INN;
            case BAKERY -> Kind.FOOD;
            case FORGE -> Kind.ARMS;
            case APOTHECARY -> Kind.HEALTH;
            case BOOKSHOP -> Kind.BOOKS;
            case TEMPLE -> Kind.TEMPLE;
            case SHOP -> trade == null ? Kind.SHOP : switch (trade) {
                case TAILOR -> Kind.TAILOR;
                case ARMS -> Kind.ARMS;
                case TAVERN, BAR, TEA, WINE -> Kind.TAVERN;
                case GREENGROCER, BUTCHER, FISH, SPICES, GROCER -> Kind.FOOD;
                default -> Kind.SHOP;
            };
            default -> null;
        };
    }

    private static String plain(CityStructures.Use use) {
        return switch (use) {
            case TAVERN -> "Taverna";
            case INN -> "Estalagem";
            case BAKERY -> "Padaria";
            case FORGE -> "Ferraria";
            case APOTHECARY -> "Botica";
            case BOOKSHOP -> "Livraria";
            case TEMPLE -> "Templo";
            default -> "Loja";
        };
    }

    /** Cor (ARGB) da planta naquele ponto, ou 0 onde aparece o terreno. */
    public static int cityColor(VerdenTerrain terrain, String town, int x, int z) {
        Location at = terrain.byId.get(town);
        if (at == null || Math.abs(x - at.x) > EXT || Math.abs(z - at.z) > EXT) return 0;
        CityStructures.Plan plan = CityStructures.plan(terrain, town);
        if (plan == null) return 0;
        int dx = x - at.x, dz = z - at.z;
        return switch (CityStructures.cell(plan, dx, dz)) {
            case CityStructures.STREET, CityStructures.ALLEY -> 0xFFE9E5DA;
            case CityStructures.PLAZA -> 0xFFD8CCAA;
            case CityStructures.BRIDGE -> 0xFFB89B72;
            case CityStructures.WALL, CityStructures.TOWER, CityStructures.ROYAL_WALL -> 0xFF4A3B2E;
            case CityStructures.BUILDING -> building(plan, dx, dz);
            default -> 0;
        };
    }

    private static int building(CityStructures.Plan plan, int dx, int dz) {
        for (var list : List.of(plan.byChunk.getOrDefault(chunk(dx >> 4, dz >> 4), List.of())))
            for (CityStructures.Building b : list)
                if (dx >= b.x0() && dx <= b.x1() && dz >= b.z0() && dz <= b.z1()) {
                    boolean edge = dx == b.x0() || dx == b.x1() || dz == b.z0() || dz == b.z1();
                    Kind kind = kind(b);
                    int color = kind == null ? 0xFF8F8478 : color(kind);
                    return edge ? darker(color) : color;
                }
        return 0xFF8F8478;
    }

    private static long chunk(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    private static int darker(int c) {
        return 0xFF000000 | ((c >> 16 & 255) * 2 / 3 << 16) | ((c >> 8 & 255) * 2 / 3 << 8) | ((c & 255) * 2 / 3);
    }

    public static int color(Kind kind) {
        return switch (kind) {
            case TAVERN -> 0xFFD9822B;
            case INN -> 0xFFC4513D;
            case FOOD -> 0xFF7FAE4A;
            case SHOP -> 0xFF3E9E8E;
            case TAILOR -> 0xFFB45AA8;
            case ARMS -> 0xFF6E7884;
            case HEALTH -> 0xFFE06A7C;
            case BOOKS -> 0xFF5572B8;
            case TEMPLE -> 0xFFE3C45A;
            case LANDMARK -> 0xFFFFF0C0;
            case STATION -> 0xFFF2B33D;
        };
    }

    // ------------------------------------------------------------------ rota

    private static final int STEP = 3, SIDE = 2 * EXT / STEP + 1;

    /**
     * Caminho de um ponto a outro. Dentro de uma mesma cidade segue ruas e praças; fora disso é uma
     * reta. Devolve pontos {x, z}, do início ao destino.
     */
    public static List<int[]> route(VerdenTerrain terrain, int fromX, int fromZ, int toX, int toZ) {
        for (String town : towns(terrain)) {
            Location at = terrain.byId.get(town);
            if (Math.abs(fromX - at.x) >= EXT || Math.abs(fromZ - at.z) >= EXT
                    || Math.abs(toX - at.x) >= EXT || Math.abs(toZ - at.z) >= EXT) continue;
            CityStructures.Plan plan = CityStructures.plan(terrain, town);
            if (plan == null) break;
            return search(plan, at, fromX, fromZ, toX, toZ);
        }
        return MapRoads.route(terrain, fromX, fromZ, toX, toZ);
    }

    private static int node(int dx, int dz) { return (dz + EXT) / STEP * SIDE + (dx + EXT) / STEP; }

    private static List<int[]> search(CityStructures.Plan plan, Location at, int fx, int fz, int tx, int tz) {
        int start = node(fx - at.x, fz - at.z), goal = node(tx - at.x, tz - at.z);
        float[] cost = new float[SIDE * SIDE];
        int[] from = new int[SIDE * SIDE];
        Arrays.fill(cost, Float.MAX_VALUE);
        cost[start] = 0;
        from[start] = -1;
        PriorityQueue<long[]> open = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        open.add(new long[]{0, start});
        while (!open.isEmpty()) {
            long[] head = open.poll();
            int here = (int) head[1];
            if (here == goal) break;
            int hx = here % SIDE, hz = here / SIDE;
            for (int ox = -1; ox <= 1; ox++) for (int oz = -1; oz <= 1; oz++) {
                if (ox == 0 && oz == 0) continue;
                int nx = hx + ox, nz = hz + oz;
                if (nx < 0 || nz < 0 || nx >= SIDE || nz >= SIDE) continue;
                int next = nz * SIDE + nx;
                float walk = cost[here] + (ox != 0 && oz != 0 ? 1.414F : 1F)
                        * weight(CityStructures.cell(plan, nx * STEP - EXT, nz * STEP - EXT));
                if (walk >= cost[next]) continue;
                cost[next] = walk;
                from[next] = here;
                float guess = walk + (float) Math.hypot(nx - goal % SIDE, nz - goal / SIDE);
                open.add(new long[]{(long) (guess * 100), next});
            }
        }
        List<int[]> path = new ArrayList<>();
        path.add(new int[]{tx, tz});
        for (int n = from[goal]; n > 0 && n != start; n = from[n])
            path.add(new int[]{at.x + n % SIDE * STEP - EXT, at.z + n / SIDE * STEP - EXT});
        path.add(new int[]{fx, fz});
        java.util.Collections.reverse(path);
        return path;
    }

    private static float weight(byte cell) {
        return switch (cell) {
            case CityStructures.STREET, CityStructures.ALLEY, CityStructures.PLAZA, CityStructures.BRIDGE -> 1F;
            case CityStructures.BUILDING -> 14F;
            case CityStructures.WALL, CityStructures.TOWER, CityStructures.ROYAL_WALL -> 30F;
            case CityStructures.BLOCKED -> 6F;
            default -> 2.5F;
        };
    }
}
