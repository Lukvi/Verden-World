package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.nio.file.Path;
import java.util.List;

public final class MapRoadsChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of(args[0]));
        long start = System.currentTimeMillis();
        check(!MapRoads.lines(terrain).isEmpty(), "há estradas");
        long built = System.currentTimeMillis();
        Location a = terrain.byId.get("flerin"), b = terrain.byId.get("veroogh");
        List<int[]> route = MapData.route(terrain, a.x, a.z, b.x, b.z);
        long routed = System.currentTimeMillis();
        check(route.size() > 50, "a rota longa segue a estrada, não uma reta");
        check(route.get(0)[0] == a.x && route.get(route.size() - 1)[0] == b.x, "começa e termina nos pontos pedidos");
        double length = 0;
        for (int i = 1; i < route.size(); i++)
            length += Math.hypot(route.get(i)[0] - route.get(i - 1)[0], route.get(i)[1] - route.get(i - 1)[1]);
        double straight = Math.hypot(a.x - b.x, a.z - b.z);
        check(length >= straight * 0.99 && length < straight * 1.7, "sem voltas exageradas: " + length / straight);
        System.out.println("GPS pelas estradas: Flerin–Veroogh, " + route.size() + " pontos, "
                + Math.round(length) + " m (reta " + Math.round(straight) + "); malha em " + (built - start)
                + " ms, rota em " + (routed - built) + " ms.");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
