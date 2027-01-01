package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Onde as pessoas ficam em cada loja e taverna: quem atende atrás do balcão e a fila diante dele.
 * Coordenadas de mundo, pés no piso. Serve a quem for povoar o comércio.
 */
public final class ShopSpots {
    private ShopSpots() { }

    public record Point(int x, int y, int z) { }

    /**
     * @param use   TAVERN, INN, SHOP ou BAKERY
     * @param trade ofício ou tipo de casa ({@code Trades.Kind}), ou vazio para placas próprias
     * @param yaw   para onde o atendente olha (a porta); quem está na fila olha no sentido oposto
     * @param queue do balcão para a rua; os últimos pontos ficam na calçada
     */
    public record Shop(CityStructures.Use use, String trade, String sign, Point attendant, float yaw, List<Point> queue) { }

    /** Os andares de cima de uma estalagem ou taverna e o ponto da rua diante dela. */
    public record Rooms(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, Point door) { }

    /** Quartos da casa cujo balcão é {@code counter}; null quando ela não tem andar de cima para hóspedes. */
    public static Rooms rooms(VerdenTerrain terrain, String town, int x, int y, int z) {
        CityStructures.Plan plan = CityStructures.plan(terrain, town);
        var at = terrain.byId.get(town);
        if (plan == null || at == null) return null;
        for (CityStructures.Building b : plan.buildings) {
            int minX = at.x + b.x0(), minZ = at.z + b.z0(), maxX = at.x + b.x1(), maxZ = at.z + b.z1();
            if (x < minX || x > maxX || z < minZ || z > maxZ || y != b.base()) continue;
            if (b.floors() < 2 || maxX - minX < 8 || maxZ - minZ < 8
                    || b.use() != CityStructures.Use.TAVERN && b.use() != CityStructures.Use.INN) return null;
            for (Shop shop : of(terrain, town))
                if (shop.attendant().x() == x && shop.attendant().z() == z && !shop.queue().isEmpty())
                    return new Rooms(minX, b.base() + 3, minZ, maxX, b.base() + b.floors() * 4, maxZ,
                            shop.queue().get(shop.queue().size() - 1));
        }
        return null;
    }

    private record Key(VerdenTerrain terrain, String town) { }

    private static final Map<Key, List<Shop>> CACHE = new ConcurrentHashMap<>();

    /** Estabelecimentos com balcão de uma cidade ou vila; lista vazia se ela não tiver planta. */
    public static List<Shop> of(VerdenTerrain terrain, String town) {
        return CACHE.computeIfAbsent(new Key(terrain, town), k -> build(terrain, town));
    }

    private static List<Shop> build(VerdenTerrain terrain, String town) {
        CityStructures.Plan plan = CityStructures.plan(terrain, town);
        var at = terrain.byId.get(town);
        if (plan == null || at == null) return List.of();
        List<Shop> shops = new ArrayList<>();
        for (CityStructures.Building b : plan.buildings) {
            boolean alongX = b.face() == CityStructures.Face.NORTH || b.face() == CityStructures.Face.SOUTH;
            int width = (alongX ? b.x1() - b.x0() : b.z1() - b.z0()) + 1;
            int depth = (alongX ? b.z1() - b.z0() : b.x1() - b.x0()) + 1;
            // A alfaiataria de Flerin é pequena demais para balcão, mas tem alfaiate.
            boolean counter = House.hasCounter(b.use(), width, depth);
            // As alfaiatarias grandes têm balcão como as outras; só a pequena fica encostada no fundo.
            boolean small = !counter && town.equals("flerin") && "Sedas e|Linhos".equals(b.sign());
            if (!small && !counter) continue;
            int back = small ? 2 : 3;
            List<Point> queue = new ArrayList<>();
            for (int v = depth - back - 2; v >= -2; v--) queue.add(point(at.x, at.z, b, width / 2, v));
            float yaw = switch (b.face()) { case NORTH -> 180; case SOUTH -> 0; case WEST -> 90; case EAST -> -90; };
            Trades.Kind kind = Trades.of(b.sign());
            shops.add(new Shop(b.use(), kind == null ? "" : kind.name(), b.sign() == null ? "" : b.sign(),
                    point(at.x, at.z, b, width / 2, depth - back), yaw, List.copyOf(queue)));
        }
        return List.copyOf(shops);
    }

    private static Point point(int cx, int cz, CityStructures.Building b, int u, int v) {
        int dx = switch (b.face()) { case NORTH, SOUTH -> b.x0() + u; case WEST -> b.x0() + v; case EAST -> b.x1() - v; };
        int dz = switch (b.face()) { case NORTH -> b.z0() + v; case SOUTH -> b.z1() - v; default -> b.z0() + u; };
        return new Point(cx + dx, b.base(), cz + dz);
    }
}
