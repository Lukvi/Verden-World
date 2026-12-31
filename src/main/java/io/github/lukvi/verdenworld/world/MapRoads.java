package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.WeakHashMap;

/**
 * As estradas do mundo vistas pelo GPS: as rotas principais e as regionais, como o gerador as traça.
 * A rota longa vai até a estrada, segue por ela e sai perto do destino.
 */
public final class MapRoads {
    /** Distância entre os pontos de uma estrada reta. */
    private static final int PIECE = 48;
    /** Andar fora da estrada "custa" mais, mas não é proibido. */
    private static final double OFF_ROAD = 1.6;

    private record Graph(List<List<int[]>> lines, int[] x, int[] z, int[][] next) { }

    private static final WeakHashMap<VerdenTerrain, Graph> CACHE = new WeakHashMap<>();

    private record Built(VerdenTerrain terrain, List<List<int[]>> lines) { }

    private static volatile Built latest;

    private MapRoads() { }

    /** As estradas como linhas, ou nada se ainda não foram calculadas; não faz esperar. */
    public static List<List<int[]>> ready(VerdenTerrain terrain) {
        // Sem tocar no cache, que outra linha de execução pode estar preenchendo.
        Built built = latest;
        return built == null || built.terrain() != terrain ? List.of() : built.lines();
    }

    /** Calcula a malha; a primeira vez demora, então chame fora da tela de jogo. */
    public static List<List<int[]>> lines(VerdenTerrain terrain) { return graph(terrain).lines(); }

    private static synchronized Graph graph(VerdenTerrain terrain) {
        Graph cached = CACHE.get(terrain);
        if (cached != null) return cached;
        List<List<int[]>> lines = new ArrayList<>();
        for (RoadNetworkStructures.Connection link : RoadNetworkStructures.connections()) {
            var path = RoadNetworkStructures.roadPath(terrain, link.from(), link.to());
            Location a = terrain.byId.get(link.from()), b = terrain.byId.get(link.to());
            if (path == null || a == null || b == null) continue;
            List<int[]> line = new ArrayList<>();
            line.add(new int[]{a.x, a.z});
            for (var p : path) line.add(new int[]{(int) Math.round(p.x()), (int) Math.round(p.z())});
            line.add(new int[]{b.x, b.z});
            lines.add(line);
        }
        for (var edge : RegionalRoadStructures.edges(terrain)) {
            int pieces = Math.max(1, (int) Math.ceil(Math.hypot(edge.bx - edge.ax, edge.bz - edge.az) / PIECE));
            List<int[]> line = new ArrayList<>();
            for (int i = 0; i <= pieces; i++)
                line.add(new int[]{edge.ax + (int) Math.round((edge.bx - edge.ax) * (i / (double) pieces)),
                        edge.az + (int) Math.round((edge.bz - edge.az) * (i / (double) pieces))});
            lines.add(line);
        }
        lines.replaceAll(MapRoads::thin);
        // Pontos iguais (as cidades onde estradas se encontram) viram um só nó.
        java.util.Map<Long, Integer> ids = new java.util.HashMap<>();
        List<int[]> points = new ArrayList<>();
        List<List<Integer>> links = new ArrayList<>();
        for (List<int[]> line : lines) {
            int before = -1;
            for (int[] p : line) {
                int id = ids.computeIfAbsent((long) p[0] << 32 ^ p[1] & 0xFFFFFFFFL, k -> {
                    points.add(p);
                    links.add(new ArrayList<>());
                    return points.size() - 1;
                });
                if (before >= 0 && before != id) {
                    links.get(before).add(id);
                    links.get(id).add(before);
                }
                before = id;
            }
        }
        int[] x = new int[points.size()], z = new int[points.size()];
        int[][] next = new int[points.size()][];
        for (int i = 0; i < x.length; i++) {
            x[i] = points.get(i)[0];
            z[i] = points.get(i)[1];
            next[i] = links.get(i).stream().mapToInt(Integer::intValue).toArray();
        }
        cached = new Graph(List.copyOf(lines), x, z, next);
        CACHE.put(terrain, cached);
        latest = new Built(terrain, cached.lines());
        return cached;
    }

    /** Um ponto a cada {@value #PIECE}/2 blocos basta às curvas suaves e poupa a tela. */
    private static List<int[]> thin(List<int[]> line) {
        List<int[]> kept = new ArrayList<>();
        kept.add(line.get(0));
        for (int i = 1; i < line.size() - 1; i++) {
            int[] last = kept.get(kept.size() - 1);
            if (Math.hypot(line.get(i)[0] - last[0], line.get(i)[1] - last[1]) >= PIECE / 2.0) kept.add(line.get(i));
        }
        kept.add(line.get(line.size() - 1));
        return List.copyOf(kept);
    }

    /** Pontos de (fx, fz) a (tx, tz), pelas estradas quando compensa. */
    static List<int[]> route(VerdenTerrain terrain, int fx, int fz, int tx, int tz) {
        Graph g = graph(terrain);
        int n = g.x().length;
        double[] cost = new double[n];
        int[] from = new int[n];
        PriorityQueue<double[]> open = new PriorityQueue<>((a, b) -> Double.compare(a[0], b[0]));
        for (int i = 0; i < n; i++) {
            cost[i] = OFF_ROAD * Math.hypot(g.x()[i] - fx, g.z()[i] - fz);
            from[i] = -1;
            open.add(new double[]{cost[i], i});
        }
        double best = OFF_ROAD * Math.hypot(tx - fx, tz - fz);
        int last = -1;
        while (!open.isEmpty()) {
            double[] head = open.poll();
            int here = (int) head[1];
            if (head[0] > cost[here]) continue;
            if (head[0] >= best) break;
            double arrive = cost[here] + OFF_ROAD * Math.hypot(tx - g.x()[here], tz - g.z()[here]);
            if (arrive < best) {
                best = arrive;
                last = here;
            }
            for (int to : g.next()[here]) {
                double walk = cost[here] + Math.hypot(g.x()[to] - g.x()[here], g.z()[to] - g.z()[here]);
                if (walk >= cost[to]) continue;
                cost[to] = walk;
                from[to] = here;
                open.add(new double[]{walk, to});
            }
        }
        List<int[]> path = new ArrayList<>();
        path.add(new int[]{tx, tz});
        for (int i = last; i >= 0; i = from[i]) path.add(new int[]{g.x()[i], g.z()[i]});
        path.add(new int[]{fx, fz});
        java.util.Collections.reverse(path);
        return path;
    }
}
