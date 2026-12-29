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

    private record Key(VerdenTerrain terrain, String town) { }

    private static final Map<Key, List<Shop>> CACHE = new ConcurrentHashMap<>();

    /** Estabelecimentos com balcão de uma cidade ou vila; lista vazia se ela não tiver planta. */
    public static List<Shop> of(VerdenTerrain terrain, String town) {
        return CACHE.computeIfAbsent(new Key(terrain, town), k -> build(terrain, town));
    }

    /** Piso interno da alfaiataria de Flerin, do fundo para a porta. */
    public static List<Point> flerinTailor(VerdenTerrain terrain) {
        CityStructures.Plan plan = CityStructures.plan(terrain, "flerin");
        var at = terrain.byId.get("flerin");
        if (plan == null || at == null) return List.of();
        for (CityStructures.Building b : plan.buildings) {
            if (b.use() != CityStructures.Use.SHOP || !"Sedas e|Linhos".equals(b.sign())) continue;
            boolean alongX = b.face() == CityStructures.Face.NORTH || b.face() == CityStructures.Face.SOUTH;
            int width = (alongX ? b.x1() - b.x0() : b.z1() - b.z0()) + 1;
            int depth = (alongX ? b.z1() - b.z0() : b.x1() - b.x0()) + 1;
            List<Point> floor = new ArrayList<>();
            // Do fundo para a porta, sem a coluna do meio, que fica livre para passar.
            for (int v = depth - 2; v >= 1; v--)
                for (int u = 1; u <= width - 2; u++)
                    if (u != width / 2) floor.add(point(at.x, at.z, b, u, v));
            return List.copyOf(floor);
        }
        return List.of();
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
            if (!House.hasCounter(b.use(), width, depth)) continue;
            List<Point> queue = new ArrayList<>();
            for (int v = depth - 5; v >= -2; v--) queue.add(point(at.x, at.z, b, width / 2, v));
            float yaw = switch (b.face()) { case NORTH -> 180; case SOUTH -> 0; case WEST -> 90; case EAST -> -90; };
            Trades.Kind kind = Trades.of(b.sign());
            shops.add(new Shop(b.use(), kind == null ? "" : kind.name(), b.sign() == null ? "" : b.sign(),
                    point(at.x, at.z, b, width / 2, depth - 3), yaw, List.copyOf(queue)));
        }
        return List.copyOf(shops);
    }

    private static Point point(int cx, int cz, CityStructures.Building b, int u, int v) {
        int dx = switch (b.face()) { case NORTH, SOUTH -> b.x0() + u; case WEST -> b.x0() + v; case EAST -> b.x1() - v; };
        int dz = switch (b.face()) { case NORTH -> b.z0() + v; case SOUTH -> b.z1() - v; default -> b.z0() + u; };
        return new Point(cx + dx, b.base(), cz + dz);
    }
}
