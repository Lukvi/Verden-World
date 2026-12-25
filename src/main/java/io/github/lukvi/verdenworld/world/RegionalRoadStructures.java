package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Liga localidades próximas por caminhos regionais determinísticos.
 * Os traçados são adaptação de gameplay, não rotas históricas afirmadas pelo atlas.
 */
public final class RegionalRoadStructures {
    private static final int MAX_LINK = 38_000;
    private static final int HALF_WIDTH = 1;
    private static final Map<VerdenTerrain, List<Edge>> CACHE = new WeakHashMap<>();

    private RegionalRoadStructures() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        for (Edge edge : edges(terrain)) {
            int pad = HALF_WIDTH + 1;
            if (Math.max(edge.ax, edge.bx) + pad < minX || Math.min(edge.ax, edge.bx) - pad > maxX
                    || Math.max(edge.az, edge.bz) + pad < minZ || Math.min(edge.az, edge.bz) - pad > maxZ) continue;
            drawClipped(terrain, edge, minX, minZ, maxX, maxZ, out);
        }
    }

    /** Árvore geradora mínima por região: evita cruzamentos redundantes e liga os povoados entre si. */
    static List<Edge> edges(VerdenTerrain terrain) {
        synchronized (CACHE) {
            List<Edge> cached = CACHE.get(terrain);
            if (cached != null) return cached;
            Map<String, List<Location>> regions = new HashMap<>();
            for (Location l : terrain.locations) {
                if (!l.isSettlement() || l.pending || l.kind.startsWith("ilha")) continue;
                regions.computeIfAbsent(l.region, ignored -> new ArrayList<>()).add(l);
            }
            List<Edge> result = new ArrayList<>();
            for (List<Location> group : regions.values()) {
                List<Edge> candidates = new ArrayList<>();
                for (int i = 0; i < group.size(); i++) for (int j = i + 1; j < group.size(); j++) {
                    Location a = group.get(i), b = group.get(j);
                    double distance = Math.hypot(a.x - b.x, a.z - b.z);
                    if (distance <= MAX_LINK && !RoadNetworkStructures.isCuratedConnection(a.id, b.id))
                        candidates.add(new Edge(a, b, distance));
                }
                candidates.sort(Comparator.comparingDouble(e -> e.distance));
                int[] parent = new int[group.size()];
                for (int i = 0; i < parent.length; i++) parent[i] = i;
                for (Edge e : candidates) {
                    int a = group.indexOf(e.a), b = group.indexOf(e.b);
                    int ra = root(parent, a), rb = root(parent, b);
                    if (ra == rb) continue;
                    if (landRoute(terrain, e)) { parent[ra] = rb; result.add(e); }
                }
            }
            cached = List.copyOf(result);
            CACHE.put(terrain, cached);
            return cached;
        }
    }

    /**
     * Distância horizontal até o eixo da estrada regional mais próxima.
     * O cálculo reutiliza a rede determinística já usada pelo worldgen; não
     * carrega chunks nem amostra terreno adicional.
     */
    public static double distanceToRoad(VerdenTerrain terrain, double x, double z) {
        double bestSquared = Double.POSITIVE_INFINITY;
        for (Edge edge : edges(terrain)) {
            double dx = edge.bx - edge.ax;
            double dz = edge.bz - edge.az;
            double lengthSquared = dx * dx + dz * dz;
            double t = lengthSquared == 0.0 ? 0.0
                    : ((x - edge.ax) * dx + (z - edge.az) * dz) / lengthSquared;
            t = Math.max(0.0, Math.min(1.0, t));
            double nearestX = edge.ax + t * dx;
            double nearestZ = edge.az + t * dz;
            double offsetX = x - nearestX;
            double offsetZ = z - nearestZ;
            bestSquared = Math.min(bestSquared, offsetX * offsetX + offsetZ * offsetZ);
        }
        return Math.sqrt(bestSquared);
    }

    public static int connectionCount(VerdenTerrain terrain) { return edges(terrain).size(); }

    private static int root(int[] parent, int i) {
        while (parent[i] != i) { parent[i] = parent[parent[i]]; i = parent[i]; }
        return i;
    }

    /** Limite de água contínua que uma ponte regional pode vencer sem virar um viaduto. */
    static final int MAX_RIVER_BRIDGE_SPAN = 48;

    /**
     * Descarta ligações que atravessam mar, lagos ou trechos aquáticos extensos.
     * Rios estreitos continuam elegíveis para pontes; a validação usa a mesma
     * resolução de um bloco por ponto empregada pelo renderizador.
     */
    private static boolean landRoute(VerdenTerrain terrain, Edge e) {
        int steps = Math.max(1, (int) Math.ceil(e.distance));
        int riverRun = 0;
        Column c = new Column();
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            terrain.sample((int) Math.round(e.ax + (e.bx - e.ax) * t),
                    (int) Math.round(e.az + (e.bz - e.az) * t), c);
            if (c.sea || c.lake) return false;
            boolean riverWater = c.river && c.hasWater();
            if (riverWater) {
                riverRun++;
                if (riverRun > MAX_RIVER_BRIDGE_SPAN) return false;
            } else {
                // Água que não pertence a um rio identificado não deve ser
                // convertida silenciosamente em uma ponte regional.
                if (c.hasWater()) return false;
                riverRun = 0;
            }
        }
        return true;
    }

    private static void drawClipped(VerdenTerrain terrain, Edge e, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        double[] range = {0.0, 1.0};
        if (!clip(- (e.bx - e.ax), e.ax - minX + HALF_WIDTH, range)
                || !clip(e.bx - e.ax, maxX + HALF_WIDTH - e.ax, range)
                || !clip(- (e.bz - e.az), e.az - minZ + HALF_WIDTH, range)
                || !clip(e.bz - e.az, maxZ + HALF_WIDTH - e.az, range)) return;
        double dx = e.bx - e.ax, dz = e.bz - e.az;
        int steps = Math.max(1, (int) Math.ceil(e.distance * (range[1] - range[0])));
        Column col = new Column();
        for (int i = 0; i <= steps; i++) {
            double t = range[0] + (range[1] - range[0]) * i / steps;
            int x = (int) Math.round(e.ax + dx * t), z = (int) Math.round(e.az + dz * t);
            terrain.sample(x, z, col);
            if (col.sea) continue;
            boolean bridge = col.river || col.lake || col.hasWater();
            int bridgeY = bridge ? Math.max(col.surface, col.water) + 1 : 0;
            double length = Math.hypot(dx, dz);
            int px = length == 0 ? 0 : (int) Math.round(-dz / length);
            int pz = length == 0 ? 1 : (int) Math.round(dx / length);
            for (int w = -HALF_WIDTH; w <= HALF_WIDTH; w++) {
                int rx = x + px * w, rz = z + pz * w;
                if (rx < minX || rx > maxX || rz < minZ || rz > maxZ) continue;
                terrain.sample(rx, rz, col);
                if (col.sea && !bridge) continue;
                int roadY = bridge ? bridgeY : col.surface;
                String block = bridge ? "minecraft:oak_planks"
                        : (w == 0 ? "minecraft:gravel" : "minecraft:coarse_dirt");
                // A estrada substitui a superfície e abre gabarito para passagem:
                // árvores e folhagem não podem permanecer atravessando a faixa.
                for (int clear = 1; clear <= 5; clear++)
                    if (roadY + clear < VerdenTerrain.MAX_Y)
                        out.set(rx, roadY + clear, rz, "minecraft:air");
                out.set(rx, roadY, rz, block);
            }
        }
    }

    private static boolean clip(double p, double q, double[] range) {
        if (p == 0) return q >= 0;
        double r = q / p;
        if (p < 0) { if (r > range[1]) return false; if (r > range[0]) range[0] = r; }
        else { if (r < range[0]) return false; if (r < range[1]) range[1] = r; }
        return true;
    }

    static final class Edge {
        final Location a, b;
        final int ax, az, bx, bz;
        final double distance;
        Edge(Location a, Location b, double originalDistance) {
            this.a = a; this.b = b;
            double dx = b.x - a.x, dz = b.z - a.z;
            double length = Math.max(1.0, originalDistance);
            double ux = dx / length, uz = dz / length;
            // A rota regional termina na borda habitada, não atravessa o centro
            // da cidade. As ruas locais completam a ligação dentro do povoado.
            double approachA = a.isCapital() ? 270.0
                    : "cidade-montanha".equals(a.kind) ? 230.0 : Math.max(48.0, a.flatRadius + 16.0);
            double approachB = b.isCapital() ? 270.0
                    : "cidade-montanha".equals(b.kind) ? 230.0 : Math.max(48.0, b.flatRadius + 16.0);
            double trimA = Math.min(approachA, originalDistance * 0.18);
            double trimB = Math.min(approachB, originalDistance * 0.18);
            this.ax = (int)Math.round(a.x + ux * trimA);
            this.az = (int)Math.round(a.z + uz * trimA);
            this.bx = (int)Math.round(b.x - ux * trimB);
            this.bz = (int)Math.round(b.z - uz * trimB);
            this.distance = Math.hypot(this.bx - this.ax, this.bz - this.az);
        }
    }
}
