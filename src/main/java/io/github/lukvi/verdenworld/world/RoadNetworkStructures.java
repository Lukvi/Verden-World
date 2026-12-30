package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import java.util.ArrayList;
import java.util.List;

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

    /** Identifica ligações já desenhadas pela malha curvada para evitar uma segunda estrada sobreposta. */
    public static boolean isCuratedConnection(String a, String b) {
        for (Route route : ROUTES) {
            if ((route.from.equals(a) && route.to.equals(b))
                    || (route.from.equals(b) && route.to.equals(a))) return true;
        }
        return false;
    }

    /** Primeira estrada com pavimento próprio; as demais entram uma de cada vez. */
    public static boolean isPaved(String from, String to) {
        return "flerin".equals(from) && "intersecao_rios".equals(to);
    }

    public record Connection(String from, String to) { }
    /** Ligações principais cartografadas, expostas para auditoria topológica. */
    public static List<Connection> connections() {
        List<Connection> result = new ArrayList<>();
        for (Route route : ROUTES) result.add(new Connection(route.from, route.to));
        return List.copyOf(result);
    }

    public static int routeCount() { return ROUTES.length; }

    /**
     * Trajeto pela malha viária, para viagens. Começa e termina fora do tecido construído,
     * onde a estrada desenhada acaba. Null quando não há ligação por estrada.
     */
    public static List<io.github.lukvi.verdenworld.core.VoyagePath.Point> roadPath(
            VerdenTerrain terrain, String from, String to) {
        java.util.Map<String, Double> cost = new java.util.HashMap<>();
        java.util.Map<String, Route> via = new java.util.HashMap<>();
        java.util.Map<String, String> previous = new java.util.HashMap<>();
        java.util.Set<String> open = new java.util.HashSet<>();
        cost.put(from, 0.0);
        open.add(from);
        while (!open.isEmpty()) {
            String current = java.util.Collections.min(open, java.util.Comparator.comparingDouble(cost::get));
            open.remove(current);
            for (Route route : ROUTES) {
                String next = route.from.equals(current) ? route.to : route.to.equals(current) ? route.from : null;
                Point a = location(terrain, route.from), b = location(terrain, route.to);
                if (next == null || a == null || b == null) continue;
                double total = cost.get(current) + Math.hypot(b.x - a.x, b.z - a.z);
                if (total >= cost.getOrDefault(next, Double.MAX_VALUE)) continue;
                cost.put(next, total);
                via.put(next, route);
                previous.put(next, current);
                open.add(next);
            }
        }
        if (from.equals(to) || !via.containsKey(to)) return null;
        List<io.github.lukvi.verdenworld.core.VoyagePath.Point> result = new ArrayList<>();
        for (String node = to; !node.equals(from); node = previous.get(node)) {
            Route route = via.get(node);
            Point a = location(terrain, route.from), b = location(terrain, route.to);
            double dx = b.x - a.x, dz = b.z - a.z, length = Math.hypot(dx, dz), bend = length * route.curve;
            Point control = new Point((a.x + b.x) * 0.5 - dz / length * bend,
                    (a.z + b.z) * 0.5 + dx / length * bend);
            int steps = (int) Math.ceil(length / 6.0);
            // O laço anda do destino para a origem; a lista é invertida no fim.
            boolean forward = node.equals(route.to);
            for (int i = steps; i >= 0; i--) {
                double q = (forward ? i : steps - i) / (double) steps;
                Point p = bezier(a, control, b, q);
                result.add(new io.github.lukvi.verdenworld.core.VoyagePath.Point(p.x, p.z));
            }
        }
        java.util.Collections.reverse(result);
        Point start = location(terrain, from), end = location(terrain, to);
        double trimStart = settlementTrim(terrain.byId.get(from)), trimEnd = settlementTrim(terrain.byId.get(to));
        result.removeIf(p -> Math.hypot(p.x() - start.x, p.z() - start.z) < trimStart
                || Math.hypot(p.x() - end.x, p.z() - end.z) < trimEnd);
        return result.size() < 2 ? null : result;
    }
    /** Mede endpoints, água e continuidade amostral das rotas curvas, sem alterar o traçado. */
    public record RouteWaterStats(String name, boolean sea, boolean lake, boolean river,
                                  long sampledPoints, long waterSamples, int maxWaterRun,
                                  double meanAbsoluteGrade, double maxAbsoluteGrade, int steepSamples) { }
    public record RouteStats(int defined, int missingEndpoints, int crossingSea, int crossingLake,
                             int crossingRiver, long sampledPoints, long waterSamples, int maxWaterRun,
                             List<RouteWaterStats> routes) { }

    public static RouteStats routeStats(VerdenTerrain terrain) {
        int missing = 0, seaRoutes = 0, lakeRoutes = 0, riverRoutes = 0;
        long sampledPoints = 0, waterSamples = 0;
        int maxWaterRun = 0;
        List<RouteWaterStats> routeDetails = new ArrayList<>();
        for (Route route : ROUTES) {
            Point a = location(terrain, route.from), b = location(terrain, route.to);
            if (a == null || b == null) { missing++; continue; }
            double dx = b.x - a.x, dz = b.z - a.z, length = Math.hypot(dx, dz);
            if (length < 1) continue;
            double bend = length * route.curve;
            Point control = new Point((a.x + b.x) * 0.5 - dz / length * bend,
                    (a.z + b.z) * 0.5 + dx / length * bend);
            boolean sea = false, lake = false, river = false;
            int waterRun = 0, routeMaxWaterRun = 0;
            long routeSamples = 0, routeWaterSamples = 0;
            double gradeSum = 0.0, maxGrade = 0.0;
            int gradeSamples = 0, steepSamples = 0, previousSurface = Integer.MIN_VALUE;
            int steps = Math.max(1, (int)Math.ceil(length));
            for (int i = 0; i <= steps; i++) {
                double q = i / (double) steps;
                Point point = bezier(a, control, b, q);
                Column column = terrain.sample((int)Math.round(point.x), (int)Math.round(point.z));
                sampledPoints++;
                routeSamples++;
                sea |= column.sea;
                lake |= column.lake;
                river |= column.river && column.hasWater();
                if (previousSurface != Integer.MIN_VALUE) {
                    double grade = Math.abs(column.surface - previousSurface);
                    gradeSum += grade;
                    maxGrade = Math.max(maxGrade, grade);
                    gradeSamples++;
                    if (grade > 0.15) steepSamples++;
                }
                previousSurface = column.surface;
                boolean wet = column.sea || column.lake || (column.river && column.hasWater());
                if (wet) {
                    waterSamples++;
                    routeWaterSamples++;
                    waterRun++;
                    routeMaxWaterRun = Math.max(routeMaxWaterRun, waterRun);
                    maxWaterRun = Math.max(maxWaterRun, waterRun);
                } else waterRun = 0;
            }
            if (sea) seaRoutes++;
            if (lake) lakeRoutes++;
            if (river) riverRoutes++;
            routeDetails.add(new RouteWaterStats(route.name, sea, lake, river,
                    routeSamples, routeWaterSamples, routeMaxWaterRun,
                    gradeSamples == 0 ? 0.0 : gradeSum / gradeSamples, maxGrade, steepSamples));
        }
        return new RouteStats(ROUTES.length, missing, seaRoutes, lakeRoutes, riverRoutes,
                sampledPoints, waterSamples, maxWaterRun, List.copyOf(routeDetails));
    }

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
            // As estradas inter-regionais terminam antes do tecido construído.
            // As ruas próprias de cada cidade fazem a ligação final entre portão,
            // bairros e praça central sem cortar lotes residenciais.
            double trimA = settlementTrim(t.byId.get(route.from));
            double trimB = settlementTrim(t.byId.get(route.to));
            double routeStart = Math.min(0.45, trimA / length);
            double routeEnd = Math.max(0.55, 1.0 - trimB / length);
            if (routeStart >= routeEnd) continue;
            double from = Math.max(routeStart, bestT - window);
            double to = Math.min(routeEnd, bestT + window);
            if (from > to) continue;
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
                Column centerColumn = t.sample(px, pz);
                boolean bridge = centerColumn.river && centerColumn.hasWater();
                // A travessia é mais estreita que a estrada: tabuleiro de cinco blocos,
                // sem transformar o leito inteiro numa plataforma de pedra.
                int halfWidth = bridge ? 2 : route.width / 2;
                // Trecho pavimentado: passo de meio bloco para não deixar frestas nas diagonais.
                boolean paved = isPaved(route.from, route.to);
                double sideStep = paved && !bridge ? 0.5 : 1.0;
                for (double offset = -halfWidth; offset <= halfWidth; offset += sideStep) {
                    int side = (int)Math.round(offset);
                    int x = (int)Math.round(px + nx * offset), z = (int)Math.round(pz + nz * offset);
                    if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                    Column c = t.sample(x, z);
                    if (c.sea || c.lake) continue;
                    boolean overRiver = bridge && c.river && c.hasWater();
                    String material;
                    int y;
                    if (overRiver) {
                        y = centerColumn.water + 1;
                        int edge = Math.abs(side);
                        material = edge == halfWidth ? "minecraft:stone_brick_slab[type=bottom]"
                                : edge == halfWidth - 1 ? "minecraft:stone_bricks" : "minecraft:stone_brick_slab[type=top]";
                    } else {
                        y = c.surface;
                        int edge = Math.abs(side);
                        material = edge == route.width / 2 ? "minecraft:coarse_dirt"
                                : (route.width >= 7 && edge <= 1 ? "minecraft:gravel" : "minecraft:dirt_path");
                        if (paved) material = edge == route.width / 2 ? "minecraft:cobblestone"
                                : edge == 1 ? "verden_world:estrada_sulco" : "verden_world:estrada_pavimento";
                    }
                    if (y <= VerdenTerrain.MIN_Y || y >= VerdenTerrain.MAX_Y) continue;
                    for (int clear = 1; clear <= 5; clear++)
                        if (y + clear < VerdenTerrain.MAX_Y) out.set(x, y + clear, z, "minecraft:air");
                    out.set(x, y, z, material);
                    if (overRiver) {
                        // Guarda-corpos baixos e interrompidos: preservam a vista do rio.
                        if (Math.abs(side) == halfWidth && i % 4 == 0)
                            out.set(x, y + 1, z, "minecraft:stone_brick_wall");
                        // Apoios mais espaçados reduzem a aparência de grade/palafita repetitiva.
                        if (side == 0 && i % 10 == 0)
                            for (int support = y - 1; support > c.surface; support--)
                                out.set(x, support, z, "minecraft:stone_bricks");
                    }
                }
            }
        }
        renderDirectionSigns(t, minX, minZ, maxX, maxZ, out);
        renderRestStops(t, minX, minZ, maxX, maxZ, out);
    }

    /**
     * Placas direcionais periódicas. Cada conjunto usa setas físicas e placas editáveis
     * pelo jogador; o material de destaque identifica a rota sem depender de texto fixo.
     * A posição é determinística e os destinos são os nomes reais das localidades.
     */
    private static void renderDirectionSigns(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Route route : ROUTES) {
            Point a = location(t, route.from), b = location(t, route.to);
            if (a == null || b == null) continue;
            double dx = b.x - a.x, dz = b.z - a.z, length = Math.hypot(dx, dz);
            if (length < 700) continue;
            double bend = length * route.curve;
            Point control = new Point((a.x + b.x) * 0.5 - dz / length * bend,
                    (a.z + b.z) * 0.5 + dx / length * bend);
            // Um marco por trecho longo; estradas principais recebem dois.
            double[] marks = route.width >= 7 ? new double[]{0.28, 0.72} : new double[]{0.50};
            for (double q : marks) {
                Point p = bezier(a, control, b, q);
                double tx = 2 * ((1 - q) * (control.x - a.x) + q * (b.x - control.x));
                double tz = 2 * ((1 - q) * (control.z - a.z) + q * (b.z - control.z));
                double tangent = Math.max(0.001, Math.hypot(tx, tz));
                double nx = -tz / tangent, nz = tx / tangent;
                // A placa fica fora do acostamento, sem ocupar a faixa de circulação.
                int x = (int)Math.round(p.x + nx * (route.width / 2.0 + 4));
                int z = (int)Math.round(p.z + nz * (route.width / 2.0 + 4));
                if (x + 8 < minX || x - 8 > maxX || z + 8 < minZ || z - 8 > maxZ) continue;
                Column ground = t.sample(x, z);
                if (ground.sea || ground.river || ground.lake || ground.hasWater()) continue;
                int base = ground.surface + 1;
                // Base de pedra e poste de madeira escura, com pequena moldura.
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                for (int y = 1; y <= 4; y++)
                    put(out, x, base + y, z, "minecraft:stripped_spruce_log", minX, minZ, maxX, maxZ);
                String accent = signAccent(route);
                // Dois braços seguem o eixo real da estrada, em sentidos opostos.
                int armX = (int)Math.round(tx / tangent * 2), armZ = (int)Math.round(tz / tangent * 2);
                int boardY = base + 3;
                put(out, x + armX, boardY, z + armZ, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                put(out, x - armX, boardY, z - armZ, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                put(out, x + armX * 2, boardY, z + armZ * 2, accent, minX, minZ, maxX, maxZ);
                put(out, x - armX * 2, boardY, z - armZ * 2, accent, minX, minZ, maxX, maxZ);
                put(out, x + armX * 2, boardY + 1, z + armZ * 2, "minecraft:spruce_slab[type=bottom]", minX, minZ, maxX, maxZ);
                put(out, x - armX * 2, boardY + 1, z - armZ * 2, "minecraft:spruce_slab[type=bottom]", minX, minZ, maxX, maxZ);
                // Placas vanilla editáveis pelo jogador ficam voltadas para o caminho.
                int towardPost = signRotation(-armX, -armZ);
                int towardPostOpposite = signRotation(armX, armZ);
                put(out, x + armX * 2, boardY, z + armZ * 2,
                        "minecraft:oak_sign[rotation=" + towardPost + "]", minX, minZ, maxX, maxZ);
                put(out, x - armX * 2, boardY, z - armZ * 2,
                        "minecraft:oak_sign[rotation=" + towardPostOpposite + "]", minX, minZ, maxX, maxZ);
                // Ponteiras metálicas destacam visualmente os dois sentidos da rota.
                String arrow = "minecraft:" + (route.width >= 7 ? "gold_block" : "cut_copper");
                put(out, x + armX * 2, boardY - 1, z + armZ * 2, arrow, minX, minZ, maxX, maxZ);
                put(out, x - armX * 2, boardY - 1, z - armZ * 2, arrow, minX, minZ, maxX, maxZ);
                put(out, x, base + 5, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static String signAccent(Route route) {
        if ("flerin".equals(route.from) || "flerin".equals(route.to)) return "minecraft:orange_terracotta";
        if ("veroogh".equals(route.from) || "veroogh".equals(route.to)) return "minecraft:quartz_pillar";
        if ("nagdaar".equals(route.from) || "nagdaar".equals(route.to)) return "minecraft:polished_blackstone";
        if ("jord".equals(route.from) || "jord".equals(route.to) || "okse".equals(route.from) || "okse".equals(route.to))
            return "minecraft:prismarine_bricks";
        return "minecraft:dark_oak_planks";
    }

    private static int direction(double dx, double dz) {
        if (Math.abs(dx) > Math.abs(dz)) return dx >= 0 ? 1 : 3;
        return dz >= 0 ? 2 : 0;
    }
    private static String facingName(int direction) {
        return new String[]{"north", "east", "south", "west"}[direction & 3];
    }
    private static int signRotation(double dx, double dz) {
        int d = direction(dx, dz);
        return new int[]{8, 12, 0, 4}[d];
    }

    /** Abrigos de descanso nas rotas principais; adaptação de gameplay, não marco canônico. */
    private static void renderRestStops(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Route route : ROUTES) {
            if (route.width < 7) continue;
            Point a = location(t, route.from), b = location(t, route.to);
            if (a == null || b == null) continue;
            double dx = b.x - a.x, dz = b.z - a.z, length = Math.hypot(dx, dz);
            if (length < 1) continue;
            double bend = length * route.curve;
            Point control = new Point((a.x + b.x) * 0.5 - dz / length * bend, (a.z + b.z) * 0.5 + dx / length * bend);
            for (double q : new double[]{0.34, 0.67}) {
                Point p = bezier(a, control, b, q);
                double tx = 2 * ((1 - q) * (control.x - a.x) + q * (b.x - control.x));
                double tz = 2 * ((1 - q) * (control.z - a.z) + q * (b.z - control.z));
                double tangent = Math.max(0.001, Math.hypot(tx, tz));
                int cx = (int)Math.round(p.x - tz / tangent * 18), cz = (int)Math.round(p.z + tx / tangent * 18);
                if (cx + 6 < minX || cx - 6 > maxX || cz + 6 < minZ || cz - 6 > maxZ) continue;
                Column center = t.sample(cx, cz);
                if (center.sea || center.lake || center.river || center.hasWater()) continue;
                int base = center.surface; boolean suitable = true;
                for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                    Column col = t.sample(cx + x, cz + z);
                    if (col.sea || col.lake || col.river || col.hasWater() || Math.abs(col.surface - base) > 1) suitable = false;
                }
                if (!suitable) continue;
                for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
                    Column col = t.sample(cx + x, cz + z);
                    put(out, cx + x, col.surface, cz + z, Math.abs(x) == 4 || Math.abs(z) == 4 ? "minecraft:coarse_dirt" : "minecraft:dirt_path", minX, minZ, maxX, maxZ);
                }
                for (int sx : new int[]{-3, 3}) for (int sz : new int[]{-3, 3})
                    for (int y = 1; y <= 4; y++) put(out, cx + sx, base + y, cz + sz, "minecraft:oak_log", minX, minZ, maxX, maxZ);
                for (int d = -4; d <= 4; d++) {
                    put(out, cx + d, base + 5, cz - 4, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                    put(out, cx + d, base + 5, cz + 4, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                    put(out, cx - 4, base + 5, cz + d, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                    put(out, cx + 4, base + 5, cz + d, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                }
                put(out, cx - 2, base + 1, cz, "minecraft:spruce_stairs[facing=east]", minX, minZ, maxX, maxZ);
                put(out, cx + 2, base + 1, cz, "minecraft:spruce_stairs[facing=west]", minX, minZ, maxX, maxZ);
                put(out, cx, base + 1, cz + 2, "minecraft:barrel", minX, minZ, maxX, maxZ);
                put(out, cx, base + 4, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
                put(out, cx, base + 1, cz - 4, "minecraft:oak_sign[rotation=8]", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void put(Trees.Sink out, int x, int y, int z, String block, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y) out.set(x, y, z, block);
    }

    /** Distância em que a estrada inter-regional entrega o caminho às ruas da localidade. */
    private static double settlementTrim(io.github.lukvi.verdenworld.core.Location location) {
        if (location.isCapital()) return 270.0;
        if ("cidade-montanha".equals(location.kind)) return 230.0;
        return Math.max(48.0, location.flatRadius + 16.0);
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
