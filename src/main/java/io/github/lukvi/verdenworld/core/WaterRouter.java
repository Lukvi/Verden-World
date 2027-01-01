package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Caminho por água (A* numa grade), para o barco não atravessar terra. */
public final class WaterRouter {
    public interface Water { boolean at(int x, int z); }

    private static final int CELL = 8;
    private static final int MAX_CELLS = 60_000;
    private static final int HARBOR_RADIUS = 640;

    private WaterRouter() { }

    private record Node(long key, double cost, double score) { }

    /** Célula de água navegável mais próxima (centro e vizinhos molhados), ou null. */
    public static VoyagePath.Point harbor(Water water, int x, int z) {
        for (int r = 0; r <= HARBOR_RADIUS / CELL; r++)
            for (int i = -r; i <= r; i++)
                for (int k = -r; k <= r; k++) {
                    if (Math.max(Math.abs(i), Math.abs(k)) != r) continue;
                    int cx = Math.floorDiv(x, CELL) + i, cz = Math.floorDiv(z, CELL) + k;
                    if (open(water, cx, cz)) return new VoyagePath.Point(cx * CELL + CELL / 2, cz * CELL + CELL / 2);
                }
        return null;
    }

    private static boolean open(Water water, int cx, int cz) {
        int x = cx * CELL + CELL / 2, z = cz * CELL + CELL / 2;
        return water.at(x, z) && water.at(x + 2, z) && water.at(x - 2, z)
                && water.at(x, z + 2) && water.at(x, z - 2);
    }

    /** Todos os pontos do trecho reto entre dois centros precisam ser água. */
    private static boolean clear(Water water, int cx, int cz, int nx, int nz) {
        for (int s = 1; s <= 4; s++) {
            int x = cx * CELL + CELL / 2 + (nx - cx) * CELL * s / 4, z = cz * CELL + CELL / 2 + (nz - cz) * CELL * s / 4;
            if (!water.at(x, z)) return false;
        }
        return true;
    }

    public static List<VoyagePath.Point> route(Water water, VoyagePath.Point from, VoyagePath.Point to) {
        return search(water, from, to, 0);
    }

    /**
     * Ponto a até {@code length} blocos, em linha reta, todo por água. Escolhe a direção que vai mais
     * longe e, entre iguais, a mais próxima da preferida. Devolve {x, z}.
     */
    public static double[] openWater(Water water, double x, double z, double preferX, double preferZ, int length) {
        double[] best = {x, z};
        double bestScore = -1;
        for (int k = 0; k < 16; k++) {
            double dx = Math.cos(k * Math.PI / 8), dz = Math.sin(k * Math.PI / 8);
            int reach = 0;
            while (reach + 3 <= length && water.at((int) Math.floor(x + dx * (reach + 3)),
                    (int) Math.floor(z + dz * (reach + 3)))) reach += 3;
            double score = reach + dx * preferX + dz * preferZ;
            if (reach > 0 && score > bestScore) {
                bestScore = score;
                best = new double[]{x + dx * reach, z + dz * reach};
            }
        }
        return best;
    }

    /** Passeio de ida e volta até o ponto mais distante alcançável em cerca de {@code reach} blocos. */
    public static List<VoyagePath.Point> tour(Water water, VoyagePath.Point from, int reach) {
        List<VoyagePath.Point> out = search(water, from, null, reach / (double) CELL);
        if (out == null || out.size() < 16) return null;
        List<VoyagePath.Point> result = new ArrayList<>(out);
        for (int i = out.size() - 2; i >= 0; i--) result.add(out.get(i));
        return result;
    }

    private static List<VoyagePath.Point> search(Water water, VoyagePath.Point from, VoyagePath.Point to,
                                                 double limit) {
        if (to == null) to = from;
        boolean wander = limit > 0;
        int gx = Math.floorDiv((int) to.x(), CELL), gz = Math.floorDiv((int) to.z(), CELL);
        long start = key(Math.floorDiv((int) from.x(), CELL), Math.floorDiv((int) from.z(), CELL));
        long goal = key(gx, gz);
        Map<Long, Double> cost = new HashMap<>();
        Map<Long, Long> parent = new HashMap<>();
        PriorityQueue<Node> frontier = new PriorityQueue<>((a, b) -> Double.compare(a.score, b.score));
        cost.put(start, 0.0);
        frontier.add(new Node(start, 0, 0));
        int visited = 0;
        long farthest = start;
        double farthestDistance = 0;
        int sx = x(start), sz = z(start);
        while (!frontier.isEmpty() && visited++ < MAX_CELLS) {
            Node node = frontier.poll();
            if (node.cost > cost.get(node.key)) continue;
            if (!wander && node.key == goal) return trace(parent, goal);
            double away = Math.hypot(x(node.key) - sx, z(node.key) - sz);
            if (away > farthestDistance) {
                farthestDistance = away;
                farthest = node.key;
            }
            int cx = x(node.key), cz = z(node.key);
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    int nx = cx + dx, nz = cz + dz;
                    long next = key(nx, nz);
                    double g = node.cost + Math.hypot(dx, dz);
                    if (g >= cost.getOrDefault(next, Double.MAX_VALUE) || (wander && g > limit)
                            || !open(water, nx, nz) || !clear(water, cx, cz, nx, nz)) continue;
                    cost.put(next, g);
                    parent.put(next, node.key);
                    frontier.add(new Node(next, g, wander ? g : g + 1.2 * Math.hypot(gx - nx, gz - nz)));
                }
        }
        return wander && farthestDistance > 0 ? trace(parent, farthest) : null;
    }

    private static List<VoyagePath.Point> trace(Map<Long, Long> parent, long end) {
        List<VoyagePath.Point> result = new ArrayList<>();
        for (Long k = end; k != null; k = parent.get(k))
            result.add(new VoyagePath.Point(x(k) * CELL + CELL / 2, z(k) * CELL + CELL / 2));
        Collections.reverse(result);
        return result;
    }

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private static int x(long key) {
        return (int) (key >> 32);
    }

    private static int z(long key) {
        return (int) key;
    }
}
