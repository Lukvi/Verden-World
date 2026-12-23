package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Rede viária de Verden. Traçados são adaptações de gameplay entre localidades existentes.
 * Estradas são gravadas na camada superficial (não empilhadas sobre a grama) e seguem o relevo.
 */
public final class RoadNetworkStructures {
    private RoadNetworkStructures() { }

    private static final Route[] ROUTES = {
            new Route("Veroogh–Interseção", "veroogh", "intersecao_rios", 7, 0.055),
            new Route("Nagdaar–Interseção", "nagdaar", "intersecao_rios", 7, -0.045),
            new Route("Jord–Interseção", "jord", "intersecao_rios", 7, 0.035),
            new Route("Flerin–Interseção", "flerin", "intersecao_rios", 7, -0.040),
            new Route("Veroogh–Montainezz", "veroogh", "montainezz", 5, 0.025),
            new Route("Veroogh–Geerd", "veroogh", "geerd", 5, -0.035),
            new Route("Nagdaar–Hejury", "nagdaar", "hejury", 5, 0.025),
            new Route("Nagdaar–Hyjnottir", "nagdaar", "hyjnottir", 5, -0.025),
            new Route("Jord–Okse", "jord", "okse", 5, 0.030),
            new Route("Flerin–Verfaeg", "flerin", "verfaeg", 5, 0.025),
            new Route("Verfaeg–Villaes", "verfaeg", "villaes", 5, -0.025),
            new Route("Flerin–Rodi", "flerin", "rodi", 5, -0.030),
            new Route("Rodi–Hjam", "rodi", "hjam", 5, 0.025),
            new Route("Veroogh–Suttbahr", "veroogh", "suttbahr", 5, -0.025),
            new Route("Suttbahr–Flerin", "suttbahr", "flerin", 5, 0.030)
    };

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Route route : ROUTES) {
            Point a = location(t, route.from), b = location(t, route.to);
            if (a == null || b == null) continue;
            double dx = b.x - a.x, dz = b.z - a.z, length = Math.hypot(dx, dz);
            if (length < 1) continue;
            double bend = length * route.curve;
            Point control = new Point((a.x + b.x) * 0.5 - dz / length * bend,
                    (a.z + b.z) * 0.5 + dx / length * bend);
            double pad = 36;
            double loX = Math.min(a.x, Math.min(b.x, control.x)) - pad;
            double hiX = Math.max(a.x, Math.max(b.x, control.x)) + pad;
            double loZ = Math.min(a.z, Math.min(b.z, control.z)) - pad;
            double hiZ = Math.max(a.z, Math.max(b.z, control.z)) + pad;
            if (maxX < loX || minX > hiX || maxZ < loZ || minZ > hiZ) continue;

            // Primeiro localiza o trecho da curva próximo ao chunk; só esse trecho é rasterizado.
            double bestT = 0, best = Double.POSITIVE_INFINITY;
            double cx = (minX + maxX) * 0.5, cz = (minZ + maxZ) * 0.5;
            for (int i = 0; i <= 128; i++) {
                double q = i / 128.0;
                Point p = bezier(a, control, b, q);
                double d = sq(p.x - cx) + sq(p.z - cz);
                if (d < best) { best = d; bestT = q; }
            }
            if (best > 1050.0 * 1050.0) continue;
            double window = Math.min(0.20, 1050.0 / length + 1.0 / 128.0);
            double from = Math.max(0, bestT - window), to = Math.min(1, bestT + window);
            int steps = Math.max(1, (int)Math.ceil((to - from) * length / 1.5));
            for (int i = 0; i <= steps; i++) {
                double q = from + (to - from) * i / steps;
                Point p = bezier(a, control, b, q);
                double tx = 2 * ((1 - q) * (control.x - a.x) + q * (b.x - control.x));
                double tz = 2 * ((1 - q) * (control.z - a.z) + q * (b.z - control.z));
                double tangent = Math.max(0.001, Math.hypot(tx, tz));
                double nx = -tz / tangent, nz = tx / tangent;
                int px = (int)Math.round(p.x), pz = (int)Math.round(p.z);
                if (px < minX - 5 || px > maxX + 5 || pz < minZ - 5 || pz > maxZ + 5) continue;
                for (int side = -route.width / 2; side <= route.width / 2; side++) {
                    int x = (int)Math.round(px + nx * side), z = (int)Math.round(pz + nz * side);
                    if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                    Column c = t.sample(x, z);
                    if (c.sea || c.lake) continue; // não atravessa mares ou lagos; rios recebem ponte baixa.
                    String material;
                    int y;
                    if (c.river && c.hasWater()) {
                        material = "minecraft:stone_bricks";
                        y = c.water + 1;
                    } else {
                        y = c.surface;
                        int edge = Math.abs(side);
                        material = edge == route.width / 2 ? "minecraft:coarse_dirt"
                                : (route.width >= 7 && edge <= 1 ? "minecraft:gravel" : "minecraft:dirt_path");
                    }
                    if (y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y) {
                        // Limpa vegetação baixa e troncos no corredor para a via não passar sob copas.
                        for (int clear = 1; clear <= 5; clear++)
                            if (y + clear < VerdenTerrain.MAX_Y) out.set(x, y + clear, z, "minecraft:air");
                        out.set(x, y, z, material);
                    }
                }
            }
        }
    }

    private static Point location(VerdenTerrain t, String id) {
        var l = t.byId.get(id);
        return l == null ? null : new Point(l.x, l.z);
    }
    private static Point bezier(Point a, Point c, Point b, double t) {
        double u = 1 - t;
        return new Point(u * u * a.x + 2 * u * t * c.x + t * t * b.x,
                u * u * a.z + 2 * u * t * c.z + t * t * b.z);
    }
    private static double sq(double x) { return x * x; }

    private static final class Point {
        final double x, z;
        Point(double x, double z) { this.x = x; this.z = z; }
    }
    private static final class Route {
        final String name, from, to;
        final int width;
        final double curve;
        Route(String name, String from, String to, int width, double curve) {
            this.name = name; this.from = from; this.to = to; this.width = width; this.curve = curve;
        }
    }
}
