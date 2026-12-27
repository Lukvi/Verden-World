package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PropertyPolicy;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** O que há para vender em cada lugar: casas que o mundo já constrói e terrenos vazios em volta. */
public final class RealEstate {
    /** Área em coordenadas do mundo. {@code base} é o piso; a porta é o bloco de fora, voltado para a rua. */
    public record Offer(String id, PropertyPolicy.Kind kind, int minX, int minZ, int maxX, int maxZ,
                        int base, int floors, int doorX, int doorZ) { }

    /** Lado de um lote. */
    public static final int LOT_SIZE = 13;
    private static final int MAX_LOTS = 3;

    private record Key(VerdenTerrain terrain, String id) { }

    private static final Map<Key, List<Offer>> CACHE = new ConcurrentHashMap<>();

    private RealEstate() { }

    /** Distância do centro até a borda construída do lugar. */
    public static int radius(Location at) {
        for (CityStructures.Spec spec : CityStructures.specs())
            if (spec.id().equals(at.id)) return spec.radius() > 0 ? spec.radius() : 360;
        return Math.max(60, at.flatRadius);
    }

    public static List<Offer> offers(VerdenTerrain terrain, Location at) {
        return CACHE.computeIfAbsent(new Key(terrain, at.id), key -> {
            List<Offer> offers = new ArrayList<>(houses(terrain, at));
            offers.addAll(lots(terrain, at));
            return List.copyOf(offers);
        });
    }

    private static List<Offer> houses(VerdenTerrain terrain, Location at) {
        CityStructures.Plan plan = CityStructures.plan(terrain, at.id);
        if (plan == null) return List.of();
        List<CityStructures.Building> homes = plan.buildings.stream()
                .filter(b -> b.use() == CityStructures.Use.HOUSE || b.use() == CityStructures.Use.MANOR)
                .sorted(Comparator.comparingInt(CityStructures.Building::seed)
                        .thenComparingInt(CityStructures.Building::x0).thenComparingInt(CityStructures.Building::z0))
                .toList();
        List<Offer> result = new ArrayList<>();
        int small = 0, big = 0, manor = 0;
        for (CityStructures.Building b : homes) {
            PropertyPolicy.Kind kind = PropertyPolicy.houseKind(b.x1() - b.x0() + 1, b.z1() - b.z0() + 1,
                    b.floors(), b.use() == CityStructures.Use.MANOR);
            if (kind == PropertyPolicy.Kind.SMALL_HOUSE && small++ >= 3) continue;
            if (kind == PropertyPolicy.Kind.BIG_HOUSE && big++ >= 2) continue;
            if (kind == PropertyPolicy.Kind.MANOR && manor++ >= 1) continue;
            int midX = b.x0() + (b.x1() - b.x0() + 1) / 2, midZ = b.z0() + (b.z1() - b.z0() + 1) / 2;
            int doorX = b.face() == CityStructures.Face.WEST ? b.x0() - 1
                    : b.face() == CityStructures.Face.EAST ? b.x1() + 1 : midX;
            int doorZ = b.face() == CityStructures.Face.NORTH ? b.z0() - 1
                    : b.face() == CityStructures.Face.SOUTH ? b.z1() + 1 : midZ;
            result.add(new Offer(at.id + ":casa:" + b.x0() + "," + b.z0(), kind, at.x + b.x0(), at.z + b.z0(),
                    at.x + b.x1(), at.z + b.z1(), b.base(), b.floors(), at.x + doorX, at.z + doorZ));
        }
        return result;
    }

    /** Terrenos planos e secos logo depois da borda, um em cada direção. */
    private static List<Offer> lots(VerdenTerrain terrain, Location at) {
        List<Offer> result = new ArrayList<>();
        int radius = radius(at);
        for (int direction = 0; direction < 8 && result.size() < MAX_LOTS; direction++) {
            // Ordem que espalha os lotes: leste, oeste, sul, norte e depois as diagonais.
            double angle = new int[]{0, 4, 2, 6, 1, 5, 3, 7}[direction] * Math.PI / 4;
            for (int distance = radius + 24; distance <= radius + 120; distance += 12) {
                int x = at.x + (int) Math.round(Math.cos(angle) * distance) - LOT_SIZE / 2;
                int z = at.z + (int) Math.round(Math.sin(angle) * distance) - LOT_SIZE / 2;
                int base = flatGround(terrain, x, z);
                if (base == Integer.MIN_VALUE) continue;
                result.add(new Offer(at.id + ":lote:" + x + "," + z, PropertyPolicy.Kind.LOT, x, z,
                        x + LOT_SIZE - 1, z + LOT_SIZE - 1, base, 0, x + LOT_SIZE / 2, z - 1));
                break;
            }
        }
        return result;
    }

    /** Altura do piso se o quadrado for plano, seco e fora de cidades; senão {@code Integer.MIN_VALUE}. */
    private static int flatGround(VerdenTerrain terrain, int x0, int z0) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int x = x0 - 2; x <= x0 + LOT_SIZE + 1; x += 4)
            for (int z = z0 - 2; z <= z0 + LOT_SIZE + 1; z += 4) {
                Column column = terrain.sample(x, z);
                if (column.water != Column.NO_WATER || CityStructures.covers(terrain, x, z))
                    return Integer.MIN_VALUE;
                low = Math.min(low, column.surface);
                high = Math.max(high, column.surface);
            }
        return high - low <= 2 ? high + 1 : Integer.MIN_VALUE;
    }
}
