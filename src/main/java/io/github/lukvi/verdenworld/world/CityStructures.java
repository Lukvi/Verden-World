package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.CityRelief;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * As quatro capitais como cidades (e, com {@link VillageLayouts}, as vilas e portos): ruas tortas que acompanham o relevo, quarteirões de fachada
 * contínua, telhados, tavernas, estalagens, oficinas e lojas, muralhas e portões, o muro interno do
 * distrito real e as pontes de Flerin. Materiais e clima seguem os livros (adobe e mosaicos em
 * Flerin; pedra escura, telhados pontiagudos e lanternas em correntes negras em Jord; becos
 * lamacentos e telhados de palha e madeira em Nagdaar; mármore e luzes púrpuras em Veroogh).
 * O traçado, as medidas e os interiores são adaptações de gameplay.
 */
public final class CityStructures {
    /** Separa o bloco do texto de uma placa; as linhas são separadas por '|'. */
    public static final String SIGN = "#sign=";

    static final byte FREE = 0, STREET = 1, PLAZA = 2, WALL = 3, BUILDING = 4, BLOCKED = 5,
            YARD = 6, BRIDGE = 7, ROYAL_WALL = 8, TOWER = 9, ALLEY = 10;
    private static final int EXT = 600, SIZE = 2 * EXT + 1;

    enum Theme { ADOBE, DARK, RUGGED, MARBLE, TIMBER, FROST, CANAL, STRAW, HELLENIC }

    public enum Use { HOUSE, TAVERN, INN, FORGE, BAKERY, APOTHECARY, BOOKSHOP, SHOP, TEMPLE, BARRACKS, MANOR }

    enum Face { NORTH, SOUTH, WEST, EAST }

    record Spec(String id, Theme theme, int radius, int royal) { }

    private static final Use[] AVENUE = {Use.TAVERN, Use.SHOP, Use.HOUSE, Use.BAKERY, Use.SHOP, Use.HOUSE, Use.FORGE,
            Use.HOUSE, Use.INN, Use.SHOP, Use.HOUSE, Use.APOTHECARY, Use.HOUSE, Use.BOOKSHOP, Use.HOUSE, Use.TEMPLE};

    private static final List<Spec> CITIES = List.of(
            new Spec("flerin", Theme.ADOBE, 0, 0),
            new Spec("jord", Theme.DARK, 520, 205),
            new Spec("nagdaar", Theme.RUGGED, 500, 165),
            new Spec("veroogh", Theme.MARBLE, 535, 180));

    /** O quarteirão do mercado: lojas variadas, comida, bebida, ofícios e onde dormir. */
    private static final Use[] MARKET = {Use.SHOP, Use.TAVERN, Use.SHOP, Use.BAKERY, Use.SHOP, Use.SHOP, Use.TAVERN,
            Use.SHOP, Use.APOTHECARY, Use.SHOP, Use.FORGE, Use.SHOP, Use.INN, Use.SHOP, Use.BOOKSHOP};

    record Building(int x0, int z0, int x1, int z1, int base, int floors, Face face, Use use, int seed, String sign) { }

    private record Street(List<double[]> points, int half, int rank) { }

    private record Feature(int x, int z, int kind) { }

    static final class Plan {
        final byte[] cells = new byte[SIZE * SIZE];
        final short[] height = new short[SIZE * SIZE];
        final List<Building> buildings = new ArrayList<>();
        final Map<Long, List<Building>> byChunk = new HashMap<>();
        final Map<Long, List<Feature>> features = new HashMap<>();
    }

    private record Key(VerdenTerrain terrain, String id) { }

    /** Capitais e povoados com traçado próprio. */
    static List<Spec> specs() { return Holder.SPECS; }

    private static final class Holder {
        static final List<Spec> SPECS = java.util.stream.Stream.concat(CITIES.stream(),
                VillageLayouts.ALL.values().stream().map(l -> l.spec)).toList();
    }

    private static final Map<Key, Plan> PLANS = new ConcurrentHashMap<>();

    private CityStructures() { }

    // ------------------------------------------------------------------ limites

    private static double boundary(Spec s, double dx, double dz) {
        double a = Math.atan2(dz, dx);
        return s.radius() * (1 + 0.055 * Math.sin(3 * a + 1.2) + 0.03 * Math.sin(5 * a + s.radius()));
    }

    /** Distância até a borda, positiva dentro da cidade. */
    private static double inside(Spec s, int dx, int dz) {
        if (s.id().equals("flerin")) return Math.min(356 - Math.abs(dx), 296 - Math.abs(dz));
        return boundary(s, dx, dz) - Math.hypot(dx, dz);
    }

    /** Verdadeiro dentro dos muros de uma capital: os decoradores genéricos ficam de fora. */
    public static boolean covers(VerdenTerrain terrain, int x, int z) {
        for (Spec s : specs()) {
            Location at = terrain.byId.get(s.id());
            if (at == null) continue;
            int dx = x - at.x, dz = z - at.z;
            if (Math.abs(dx) <= EXT && Math.abs(dz) <= EXT && inside(s, dx, dz) > -8) return true;
        }
        return false;
    }

    static Plan plan(VerdenTerrain terrain, String id) {
        for (Spec s : specs())
            if (s.id().equals(id)) return PLANS.computeIfAbsent(new Key(terrain, id), k -> new Planner(terrain, s).build());
        return null;
    }

    public static List<Use> uses(VerdenTerrain terrain, String id) {
        return plan(terrain, id).buildings.stream().map(Building::use).toList();
    }

    private static int index(int dx, int dz) { return (dz + EXT) * SIZE + dx + EXT; }

    private static boolean in(int dx, int dz) { return Math.abs(dx) <= EXT && Math.abs(dz) <= EXT; }

    static byte cell(Plan plan, int dx, int dz) { return in(dx, dz) ? plan.cells[index(dx, dz)] : BLOCKED; }

    private static long chunk(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h = (h ^ (h >>> 16)) * 0x45d9f3b;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    // ------------------------------------------------------------------ planejamento

    private static final class Planner {
        private final VerdenTerrain terrain;
        private final Spec spec;
        private final Location at;
        /** Traçado da vila, ou nulo nas capitais. */
        private final VillageLayouts.Layout village;
        private final Plan plan = new Plan();
        private final List<Street> streets = new ArrayList<>();
        private final Column column = new Column();
        private int taverns, avenueCount, ringCount;
        private int shopSigns, drinkSigns, marketCount;
        /** Centros das praças de mercado: em volta delas só há comércio. */
        private final List<int[]> markets = new ArrayList<>();
        /** Quantos estabelecimentos de cada tipo a vila já tem. */
        private final Map<Use, Integer> trades = new HashMap<>();

        Planner(VerdenTerrain terrain, Spec spec) {
            this.terrain = terrain;
            this.spec = spec;
            this.at = terrain.byId.get(spec.id());
            this.village = VillageLayouts.ALL.get(spec.id());
        }

        /** Primeiro bloco livre sobre o terreno (ou sobre a água), com cache. */
        private int height(int dx, int dz) {
            int i = index(dx, dz);
            if (plan.height[i] == 0) {
                terrain.sample(at.x + dx, at.z + dz, column);
                int h = column.surface + 1;
                if (column.sea || column.hasWater()) h = -Math.max(column.water, column.surface) - 1;
                plan.height[i] = (short) h;
            }
            return plan.height[i];
        }

        /** As casas de Flerin são pequenas: a maior loja, a mais perto do mercado, vira a alfaiataria. */
        private void flerinTailor() {
            if (!spec.id().equals("flerin")) return;
            int best = -1, area = 0;
            double distance = Double.MAX_VALUE;
            for (int i = 0; i < plan.buildings.size(); i++) {
                Building b = plan.buildings.get(i);
                if (b.use() != Use.SHOP) continue;
                int size = (b.x1() - b.x0() + 1) * (b.z1() - b.z0() + 1);
                double d = Math.hypot((b.x0() + b.x1()) / 2.0 - 235, (b.z0() + b.z1()) / 2.0 - 78);
                if (size > area || size == area && d < distance) {
                    best = i;
                    area = size;
                    distance = d;
                }
            }
            if (best < 0) return;
            Building b = plan.buildings.get(best);
            plan.buildings.set(best, new Building(b.x0(), b.z0(), b.x1(), b.z1(), b.base(), b.floors(),
                    b.face(), b.use(), b.seed(), "Sedas e|Linhos"));
        }

        /** Toda cidade ou vila com lojas tem alfaiataria: sem uma, a loja mais central recebe a placa. */
        private void tailor() {
            int best = -1;
            double distance = Double.MAX_VALUE;
            for (int i = 0; i < plan.buildings.size(); i++) {
                Building b = plan.buildings.get(i);
                if (Trades.of(b.sign()) == Trades.Kind.TAILOR) return;
                // Placas próprias de um lugar (nomes dos livros) não são trocadas.
                if (b.use() != Use.SHOP || Trades.of(b.sign()) == null) continue;
                double d = Math.hypot((b.x0() + b.x1()) / 2.0, (b.z0() + b.z1()) / 2.0);
                if (d < distance) {
                    best = i;
                    distance = d;
                }
            }
            if (best < 0) return;
            Building b = plan.buildings.get(best);
            String sign = switch (spec.theme()) {
                case ADOBE -> "Sedas e|Linhos";
                case MARBLE -> "Ateliê";
                default -> "Alfaiataria";
            };
            plan.buildings.set(best, new Building(b.x0(), b.z0(), b.x1(), b.z1(), b.base(), b.floors(),
                    b.face(), b.use(), b.seed(), sign));
        }

        Plan build() {
            block();
            if (village != null) villageStreets();
            else if (spec.theme() == Theme.ADOBE) flerinStreets();
            else radialStreets();
            for (Street s : streets) paint(s);
            walls();
            plazas();
            fixed();
            // Primeiro as avenidas, onde ficam os estabelecimentos; depois ruas e becos.
            for (int rank = 0; rank <= 2; rank++)
                for (Street s : streets) if (s.rank() == rank) line(s);
            infill();
            yards();
            tailor();
            flerinTailor();
            for (Building b : plan.buildings)
                for (int x = (at.x + b.x0() - 2) >> 4; x <= (at.x + b.x1() + 2) >> 4; x++)
                    for (int z = (at.z + b.z0() - 2) >> 4; z <= (at.z + b.z1() + 2) >> 4; z++)
                        plan.byChunk.computeIfAbsent(chunk(x, z), k -> new ArrayList<>()).add(b);
            return plan;
        }

        /** Fora dos muros, castelos, marcos e pontos já usados pelo jogo não recebem construção. */
        private void block() {
            for (int dz = -EXT; dz <= EXT; dz++)
                for (int dx = -EXT; dx <= EXT; dx++)
                    if (inside(spec, dx, dz) < 1) plan.cells[index(dx, dz)] = BLOCKED;
            for (CastleStructures.Site site : CastleStructures.SITES) {
                if (!site.location().equals(spec.id())) continue;
                for (int dx = site.dx() - site.halfX() - 2; dx <= site.dx() + site.halfX() + 2; dx++)
                    for (int dz = site.dz() - site.halfZ() - 2; dz <= site.dz() + site.halfZ() + 2; dz++)
                        if (in(dx, dz)) plan.cells[index(dx, dz)] = BLOCKED;
            }
            // Jord encosta no mar: o Porto de Jord é o seu bairro da beira-mar, com traçado próprio.
            if (spec.id().equals("jord"))
                for (int dz = 0; dz <= EXT; dz++)
                    for (int dx = -EXT; dx <= EXT; dx++)
                        if (harbor(dx, dz)) plan.cells[index(dx, dz)] = BLOCKED;
            // Prédios nomeados de cada capital: o traçado os contorna.
            Trees.Sink taken = (x, y, z, id) -> {
                int dx = x - at.x, dz = z - at.z;
                if (!in(dx, dz) || id.equals("minecraft:air") || y < Math.abs(height(dx, dz)) - 1) return;
                // Guirlandas, vigas de portal e telhados altos das vilas não interrompem o que passa por baixo.
                if (village != null && y >= Math.abs(height(dx, dz)) + 3) return;
                for (int a = -1; a <= 1; a++)
                    for (int b = -1; b <= 1; b++)
                        if (in(dx + a, dz + b)) plan.cells[index(dx + a, dz + b)] = BLOCKED;
            };
            int x0 = at.x - 360, z0 = at.z - 300, x1 = at.x + 360, z1 = at.z + 300;
            // Montainezz: a Academia no terraço, os templos, os sinos e o portão sul ficam livres.
            if (spec.id().equals("montainezz"))
                for (int[] area : MontainezzStructures.RESERVED)
                    for (int x = area[0]; x <= area[2]; x++)
                        for (int z = area[1]; z <= area[3]; z++)
                            if (in(x, z)) plan.cells[index(x, z)] = BLOCKED;
            if (village != null) {
                VillageFeatures.render(terrain, spec.id(), x0, z0, x1, z1, taken);
                for (int[] k : village.keep) clearing(k[0], k[1], k[2]);
                return;
            }
            switch (spec.id()) {
                case "flerin" -> {
                    FlerinStructures.landmarks(terrain, x0, z0, x1, z1, taken);
                    // Destinos das rotinas dos habitantes, mantidos livres.
                    for (int[] p : new int[][]{{100, -98}, {260, 190}, {-300, -100}, {8, 12}, {-12, -7}, {13, -4}, {2, 14}, {34, 12}})
                        clearing(p[0], p[1], 3);
                }
                case "jord" -> {
                    JordStructures.landmarks(terrain, x0, z0, x1, z1, taken);
                    clearing(-145, 105, 3);
                }
                case "nagdaar" -> {
                    NagdaarStructures.landmarks(terrain, x0, z0, x1, z1, taken);
                    clearing(10, 150, 3);
                }
                default -> {
                    VerooghStructures.landmarks(terrain, x0, z0, x1, z1, taken);
                    clearing(16, 130, 3);
                }
            }
        }

        private void clearing(int dx, int dz, int r) {
            for (int x = dx - r; x <= dx + r; x++)
                for (int z = dz - r; z <= dz + r; z++)
                    if (in(x, z) && plan.cells[index(x, z)] != BLOCKED) plan.cells[index(x, z)] = PLAZA;
        }

        private static List<double[]> path(double[]... p) {
            List<double[]> out = new ArrayList<>();
            for (int i = 0; i + 1 < p.length; i++) {
                double len = Math.hypot(p[i + 1][0] - p[i][0], p[i + 1][1] - p[i][1]);
                for (double s = 0; s < len; s += 1) {
                    double f = s / len;
                    double x = p[i][0] + (p[i + 1][0] - p[i][0]) * f, z = p[i][1] + (p[i + 1][1] - p[i][1]) * f;
                    // Nenhuma rua medieval é uma régua.
                    out.add(new double[]{x + 3.5 * Math.sin(z / 31.0 + x / 83.0), z + 3.5 * Math.sin(x / 37.0 + z / 71.0)});
                }
            }
            return out;
        }

        private void flerinStreets() {
            streets.add(new Street(path(new double[]{0, -298}, new double[]{-14, -200}, new double[]{4, -100}, new double[]{8, 12}), 3, 0));
            streets.add(new Street(path(new double[]{-358, 0}, new double[]{-240, 8}, new double[]{-110, -6}, new double[]{8, 12}), 3, 0));
            streets.add(new Street(path(new double[]{8, 12}, new double[]{-24, 90}, new double[]{6, 190}, new double[]{-10, 294}), 3, 0));
            streets.add(new Street(path(new double[]{-350, -122}, new double[]{-150, -114}, new double[]{20, -124}, new double[]{180, -118}, new double[]{350, -126}), 2, 0));
            streets.add(new Street(path(new double[]{8, 30}, new double[]{140, 92}, new double[]{250, 70}, new double[]{352, 82}), 3, 0));
            // Passagens sobre o rio: cada uma vira uma ponte.
            for (int x : new int[]{-250, -90, 130, 270})
                streets.add(new Street(path(new double[]{x, -212}, new double[]{x, -98}), 2, 1));
            for (double z = -276; z < 290; z += 30) {
                if (Math.abs(z + 155) < 26) continue;
                // Lóros, a oeste, tem vielas estreitas e amontoadas.
                streets.add(new Street(path(new double[]{-350, z}, new double[]{-250, z + 9}, new double[]{-160, z - 4}), 1, 2));
                streets.add(new Street(path(new double[]{-160, z - 4}, new double[]{-40, z + 12}, new double[]{90, z - 8}, new double[]{230, z + 10}, new double[]{350, z}), 1, 1));
            }
            for (int x = -320; x <= 340; x += 46) {
                int j = mix(x, 7) % 17 - 8;
                streets.add(new Street(path(new double[]{x, -290}, new double[]{x + j, -240}, new double[]{x - j, -176}), 1, 2));
                streets.add(new Street(path(new double[]{x + j, -134}, new double[]{x - j, 40}, new double[]{x + j, 170}, new double[]{x, 290}), 1, 2));
            }
        }

        private void radialStreets() {
            int royal = spec.royal();
            double phase = spec.radius() * 0.37;
            // Avenidas do castelo às portas, serpenteando.
            double[] angles = spec.theme() == Theme.RUGGED
                    ? new double[]{117, 2, -88, 181, 45, -140} : new double[]{91, 2, -88, 181, 46, 134, -46, -136};
            for (int i = 0; i < angles.length; i++) {
                double base = Math.toRadians(angles[i]);
                List<double[]> points = new ArrayList<>();
                int from = spec.theme() == Theme.RUGGED ? 96 : 112;
                for (int r = from; r <= spec.radius() + 45; r++) {
                    double wiggle = (spec.theme() == Theme.RUGGED && i == 0 ? 0.015 : 0.085) * Math.sin(r / 62.0 + i + phase);
                    points.add(new double[]{r * Math.cos(base + wiggle), r * Math.sin(base + wiggle)});
                }
                streets.add(new Street(points, i < 4 ? 3 : 2, 0));
            }
            if (spec.theme() == Theme.RUGGED)
                streets.add(new Street(path(new double[]{-95, 140}, new double[]{-95, 240}), 2, 1));
            // Ruas em anel, irregulares: dentro do distrito real e na cidade ao redor.
            List<Double> radii = new ArrayList<>();
            radii.add(royal - 22.0);
            if (royal > 175) radii.add(royal - 62.0);
            radii.add(royal + 15.0);
            for (double r = royal + 49; r < spec.radius() - 14; r += 33) radii.add(r);
            for (int k = 0; k < radii.size(); k++) {
                double r0 = radii.get(k);
                List<double[]> points = new ArrayList<>();
                boolean inner = r0 <= royal + 16;
                int half = k % 3 == 2 ? 2 : 1;
                for (double a = 0; a <= 2 * Math.PI + 0.001; a += 1.2 / r0) {
                    double wob = inner ? 2 : 11;
                    double r = r0 + wob * Math.sin(3 * a + k * 1.7) + wob * 0.7 * Math.sin(7 * a + 2.3 * k)
                            + wob * 0.45 * Math.sin(13 * a + 4.1 * k);
                    // Trechos sem rua quebram o desenho de anel em esquinas e becos sem saída.
                    if (!inner && Math.sin(5 * a + k * 2.9) > 0.8) {
                        if (!points.isEmpty()) streets.add(new Street(points, half, 1));
                        points = new ArrayList<>();
                        continue;
                    }
                    points.add(new double[]{r * Math.cos(a), r * Math.sin(a)});
                }
                if (!points.isEmpty()) streets.add(new Street(points, half, 1));
            }
            // Becos radiais entre um anel e outro.
            for (int k = 2; k + 1 < radii.size(); k++) {
                double r0 = radii.get(k), r1 = radii.get(k + 1);
                int count = (int) (2 * Math.PI * r0 / 62);
                for (int i = 0; i < count; i++) {
                    double a = 2 * Math.PI * (i + (mix(k, i) % 70) / 100.0) / count;
                    double b = a + ((mix(i, k) % 9) - 4) / r0 * 3;
                    double m = (a + b) / 2 + ((mix(i, k * 5) % 9) - 4) / r0 * 3;
                    double rm = (r0 + r1) / 2;
                    streets.add(new Street(path(new double[]{(r0 - 3) * Math.cos(a), (r0 - 3) * Math.sin(a)},
                            new double[]{rm * Math.cos(m), rm * Math.sin(m)},
                            new double[]{(r1 + 3) * Math.cos(b), (r1 + 3) * Math.sin(b)}), 0, 2));
                }
            }
        }

        private void villageStreets() {
            for (double[][] p : village.main) streets.add(new Street(path(p), 2, 0));
            for (double[][] p : village.lanes) streets.add(new Street(path(p), 1, 1));
            for (double[][] p : village.alleys) streets.add(new Street(path(p), 0, 2));
        }

        private void paint(Street s) {
            int half = s.half();
            for (double[] p : s.points()) {
                int px = (int) Math.round(p[0]), pz = (int) Math.round(p[1]);
                for (int dx = -half - 1; dx <= half + 1; dx++)
                    for (int dz = -half - 1; dz <= half + 1; dz++) {
                        int x = px + dx, z = pz + dz;
                        if (!in(x, z) || dx * dx + dz * dz > (half + 0.6) * (half + 0.6)) continue;
                        int i = index(x, z);
                        if (plan.cells[i] != FREE && plan.cells[i] != STREET && plan.cells[i] != ALLEY) continue;
                        if (height(x, z) < 0) {
                            if (s.rank() < 2 && spec.id().equals("flerin") && half >= 2) plan.cells[i] = BRIDGE;
                            continue;
                        }
                        if (half > 0) plan.cells[i] = STREET;
                        else if (plan.cells[i] == FREE) plan.cells[i] = ALLEY;
                    }
            }
        }

        /** Área de Jord entregue ao porto e ao cais, em coordenadas da capital. */
        private boolean harbor(int dx, int dz) {
            Location port = terrain.byId.get("porto_jord");
            int px = port.x - at.x, pz = port.z - at.z;
            return inside(VillageLayouts.ALL.get("porto_jord").spec, dx - px, dz - pz) > -3
                    || (dz >= pz + 140 && Math.abs(dx - px) <= 172);
        }

        /** A muralha de Jord se abre para o mar. */
        private boolean seaFront(int dx, int dz) {
            return spec.id().equals("jord") && dz > 0 && (dz > 430 || harbor(dx, dz));
        }

        private void walls() {
            if (village == null ? spec.theme() == Theme.ADOBE : !village.walled) return;
            for (int dz = -EXT; dz <= EXT; dz++)
                for (int dx = -EXT; dx <= EXT; dx++) {
                    double edge = inside(spec, dx, dz);
                    double r = Math.hypot(dx, dz);
                    if (edge >= -2 && edge < 2) {
                        if (seaFront(dx, dz)) continue;
                        // Só há portões onde uma avenida cruza; Nagdaar tem apenas as portas sul e leste.
                        boolean gate = gateAt(dx, dz);
                        plan.cells[index(dx, dz)] = gate ? STREET : WALL;
                    } else if (spec.royal() > 0 && r >= spec.royal() - 1 && r < spec.royal() + 1) {
                        int i = index(dx, dz);
                        if (plan.cells[i] != BLOCKED && !avenue(dx, dz)) plan.cells[i] = ROYAL_WALL;
                    }
                }
            // Torres ao longo da muralha e guardando os portões do distrito real.
            int towers = (int) (2 * Math.PI * spec.radius() / 85);
            for (int i = 0; i < towers; i++) {
                double a = 2 * Math.PI * i / towers;
                double r = boundary(spec, Math.cos(a), Math.sin(a));
                tower((int) Math.round(r * Math.cos(a)), (int) Math.round(r * Math.sin(a)));
            }
            for (Street s : streets) {
                if (s.rank() != 0 || spec.royal() == 0) continue;
                for (double[] p : s.points()) {
                    if (Math.abs(Math.hypot(p[0], p[1]) - spec.royal()) > 0.6) continue;
                    double a = Math.atan2(p[1], p[0]), side = (s.half() + 5) / (double) spec.royal();
                    for (double b : new double[]{a - side, a + side})
                        tower((int) Math.round(spec.royal() * Math.cos(b)), (int) Math.round(spec.royal() * Math.sin(b)));
                }
            }
        }

        private void tower(int cx, int cz) {
            if (seaFront(cx, cz)) return;
            for (int x = cx - 3; x <= cx + 3; x++)
                for (int z = cz - 3; z <= cz + 3; z++)
                    if (in(x, z) && plan.cells[index(x, z)] != STREET) plan.cells[index(x, z)] = BLOCKED;
            feature(cx, cz, 9);
        }

        private boolean avenue(int dx, int dz) {
            for (Street s : streets) {
                if (s.rank() != 0) continue;
                for (double[] p : s.points())
                    if (Math.abs(p[0] - dx) <= s.half() && Math.abs(p[1] - dz) <= s.half()) return true;
            }
            return false;
        }

        private boolean gateAt(int dx, int dz) {
            if (village != null) return avenue(dx, dz);
            double a = Math.toDegrees(Math.atan2(dz, dx));
            double[] gates = spec.theme() == Theme.RUGGED ? new double[]{117, 2} : new double[]{91, 2, -88, 181};
            for (double g : gates) {
                double diff = Math.abs(((a - g) % 360 + 540) % 360 - 180);
                if (diff < 9 && avenue(dx, dz)) return true;
            }
            return false;
        }

        private void feature(int dx, int dz, int kind) {
            plan.features.computeIfAbsent(chunk((at.x + dx) >> 4, (at.z + dz) >> 4), k -> new ArrayList<>())
                    .add(new Feature(dx, dz, kind));
        }

        /** Praças de mercado com poço e bancas, sobre as avenidas. */
        private void plazas() {
            if (village != null) {
                for (VillageLayouts.Plaza p : village.plazas) {
                    int r = p.radius();
                    for (int x = -r; x <= r; x++)
                        for (int z = -r; z <= r; z++) {
                            if (x * x + z * z > r * r || !in(p.x() + x, p.z() + z)) continue;
                            int i = index(p.x() + x, p.z() + z);
                            if (plan.cells[i] != BLOCKED && height(p.x() + x, p.z() + z) > 0) plan.cells[i] = PLAZA;
                        }
                    if (p.stalls() > 0 || p.well()) markets.add(new int[]{p.x(), p.z(), r + 22});
                    if (p.well()) feature(p.x(), p.z(), 0);
                    int[][] spots = {{-9, -6}, {7, -8}, {-8, 7}, {8, 6}, {0, -11}, {0, 11}};
                    for (int k = 0; k < p.stalls(); k++) feature(p.x() + spots[k][0], p.z() + spots[k][1], 1);
                }
                return;
            }
            int placed = 0;
            for (Street s : streets) {
                if (s.rank() != 0 || placed >= 6) continue;
                double wanted = spec.theme() == Theme.ADOBE ? 0 : (placed % 2 == 0 ? spec.royal() + 115 : spec.radius() - 110);
                double[] p = null;
                for (double[] q : s.points())
                    if (spec.theme() == Theme.ADOBE ? Math.abs(q[0]) > 175 || Math.abs(q[1]) > 190
                            : Math.hypot(q[0], q[1]) >= wanted) { p = q; break; }
                if (p == null || inside(spec, (int) p[0], (int) p[1]) < 30) continue;
                int cx = (int) p[0], cz = (int) p[1];
                for (int x = -15; x <= 15; x++)
                    for (int z = -15; z <= 15; z++) {
                        if (x * x + z * z > 15 * 15 || !in(cx + x, cz + z)) continue;
                        int i = index(cx + x, cz + z);
                        if (plan.cells[i] != BLOCKED && height(cx + x, cz + z) > 0) plan.cells[i] = PLAZA;
                    }
                markets.add(new int[]{cx, cz, 52});
                feature(cx, cz, 0);
                for (int[] o : new int[][]{{-9, -6}, {7, -8}, {-8, 7}, {8, 6}, {0, -11}}) feature(cx + o[0], cz + o[1], 1);
                placed++;
            }
        }

        /** Estabelecimentos em pontos certos: tavernas citadas e os destinos dos habitantes. */
        private void fixed() {
            if (village != null) {
                for (VillageLayouts.Stamp s : village.stamps) {
                    int floors = s.use() == Use.TAVERN || s.use() == Use.INN || s.use() == Use.TEMPLE ? 2 : Math.min(2, village.floors);
                    int before = plan.buildings.size();
                    stamp(s.x(), s.z(), s.w(), s.d(), s.face(), s.use(), s.sign(), floors);
                    if (plan.buildings.size() > before) approach(plan.buildings.get(before));
                }
                return;
            }
            if (spec.id().equals("flerin")) {
                stamp(36, -76, 15, 12, Face.EAST, Use.TAVERN, "Taverna|Cervo de|Bronze", 3);
            }
        }

        /** Caminho reservado da porta até a rua, para as casas vizinhas não a fecharem. */
        private void approach(Building b) {
            int width = b.x1() - b.x0() + 1, depth = b.z1() - b.z0() + 1;
            int sx = b.face() == Face.WEST ? -1 : b.face() == Face.EAST ? 1 : 0;
            int sz = b.face() == Face.NORTH ? -1 : b.face() == Face.SOUTH ? 1 : 0;
            int x = sx < 0 ? b.x0() - 1 : sx > 0 ? b.x1() + 1 : b.x0() + width / 2;
            int z = sz < 0 ? b.z0() - 1 : sz > 0 ? b.z1() + 1 : b.z0() + depth / 2;
            for (int k = 0; k < 40 && in(x, z); k++, x += sx, z += sz) {
                byte c = plan.cells[index(x, z)];
                if (c != FREE && c != ALLEY) return;
                for (int side = -1; side <= 1; side++) {
                    int px = x + Math.abs(sz) * side, pz = z + Math.abs(sx) * side;
                    if (in(px, pz) && plan.cells[index(px, pz)] == FREE) plan.cells[index(px, pz)] = ALLEY;
                }
            }
        }

        private void stamp(int x, int z, int w, int d, Face face, Use use, String sign, int floors) {
            // Primeiro tenta o estabelecimento ampliado, sem sair de perto do lugar marcado.
            if (use == Use.SHOP || use == Use.TAVERN || use == Use.INN || use == Use.BAKERY) {
                int wide = Math.max(w, 13), deep = Math.max(d, 11);
                for (int ring = 0; ring <= 5; ring++)
                    for (int ox = -ring; ox <= ring; ox++)
                        for (int oz = -ring; oz <= ring; oz++) {
                            if (Math.max(Math.abs(ox), Math.abs(oz)) != ring) continue;
                            int x0 = x - (wide - w) / 2 + ox, z0 = z - (deep - d) / 2 + oz;
                            // A frente continua onde estava: o prédio cresce para os fundos.
                            if (face == Face.NORTH) z0 = z + oz;
                            else if (face == Face.SOUTH) z0 = z + d - deep + oz;
                            else if (face == Face.WEST) x0 = x + ox;
                            else x0 = x + w - wide + ox;
                            boolean sideways = face == Face.WEST || face == Face.EAST;
                            int sx = sideways ? deep : wide, sz = sideways ? wide : deep;
                            if (place(x0, z0, x0 + sx - 1, z0 + sz - 1, floors, face, use, sign, true)) return;
                        }
            }
            for (int ring = 0; ring <= 40; ring++)
                for (int ox = -ring; ox <= ring; ox++)
                    for (int oz = -ring; oz <= ring; oz++) {
                        if (Math.max(Math.abs(ox), Math.abs(oz)) != ring) continue;
                        if (place(x + ox, z + oz, x + ox + w - 1, z + oz + d - 1, floors, face, use, sign, true)) return;
                    }
        }

        private void line(Street s) {
            List<double[]> p = s.points();
            for (int i = 2; i + 2 < p.size(); i++) {
                double tx = p.get(i + 2)[0] - p.get(i - 2)[0], tz = p.get(i + 2)[1] - p.get(i - 2)[1];
                double len = Math.hypot(tx, tz);
                if (len < 0.01) continue;
                for (int side : new int[]{-1, 1}) front(s, p.get(i)[0], p.get(i)[1], -tz / len * side, tx / len * side);
            }
        }

        /** Tenta erguer uma casa com a fachada voltada para a rua naquele ponto. */
        private void front(Street s, double px, double pz, double nx, double nz) {
            int seed = mix((int) Math.round(px + nx * 9), (int) Math.round(pz + nz * 9));
            boolean alongZ = Math.abs(nx) > Math.abs(nz);
            Face face = alongZ ? (nx > 0 ? Face.WEST : Face.EAST) : (nz > 0 ? Face.NORTH : Face.SOUTH);
            boolean noble = Math.hypot(px, pz) < spec.royal();
            boolean poor = spec.theme() == Theme.ADOBE ? px < -160 : spec.theme() == Theme.RUGGED && !noble;
            int width = noble ? 11 + seed % 4 : poor ? 7 + seed % 3 : 7 + seed % 5;
            int depth = noble ? 10 + (seed >> 4) % 4 : poor ? 7 + (seed >> 4) % 2 : 7 + (seed >> 4) % 4;
            if (village != null) {
                width = 7 + seed % 5;
                depth = 7 + (seed >> 4) % 3;
            }
            // Estabelecimentos das avenidas precisam de um lote mais largo que o de uma casa pobre.
            Use[] avenue = village != null ? village.frontage : AVENUE;
            boolean market = !noble && market(px, pz);
            Use wanted = market ? MARKET[marketCount % MARKET.length]
                    : s.rank() == 0 && !noble ? avenue[avenueCount % avenue.length] : null;
            if (wanted != null && wanted != Use.HOUSE) {
                width = Math.max(width, 8 + seed % 3);
                depth = Math.max(depth, 7);
            }
            // Lojas, padarias e tavernas pedem salão, balcão e estoque: lote bem maior que o de uma casa.
            int big = wanted == Use.TAVERN || wanted == Use.INN ? 13 : wanted == Use.SHOP || wanted == Use.BAKERY ? 11 : 0;
            if (big > 0) {
                width = big + seed % 4;
                depth = big - 1 + (seed >> 4) % 3;
            }
            int deepest = depth;
            for (int back = s.half() + 1; back <= s.half() + 3; back++) {
                for (int d = deepest; d >= Math.min(deepest, 9); d -= 2)
                for (int w = width; w >= 7; w -= 2) {
                    int fx = (int) Math.round(px + nx * back), fz = (int) Math.round(pz + nz * back);
                    int x0, z0, x1, z1;
                    if (alongZ) {
                        z0 = fz - w / 2; z1 = z0 + w - 1;
                        x0 = nx > 0 ? fx : fx - d + 1; x1 = x0 + d - 1;
                    } else {
                        x0 = fx - w / 2; x1 = x0 + w - 1;
                        z0 = nz > 0 ? fz : fz - d + 1; z1 = z0 + d - 1;
                    }
                    if (!free(x0, z0, x1, z1)) continue;
                    Use use = wanted == null ? use(s, seed, px, pz, noble, w)
                            : w >= 7 || wanted == Use.SHOP ? wanted : Use.HOUSE;
                    if (village != null && !market) {
                        // Vila tem poucos de cada ofício, e quintais entre as casas.
                        if (use != Use.HOUSE && trades.getOrDefault(use, 0) >= limit(use)) use = Use.HOUSE;
                        if (use == Use.HOUSE && (seed >> 12) % 3 == 0) return;
                    }
                    // Comércio sempre tem balcão: o lote estreito é alargado ali mesmo ou vira casa.
                    if (commerce(use) && !House.hasCounter(use, w, d)) {
                        int ww = Math.max(w, 9), dd = Math.max(d, 9);
                        int gx0, gz0, gx1, gz1;
                        if (alongZ) {
                            gz0 = fz - ww / 2; gz1 = gz0 + ww - 1;
                            gx0 = nx > 0 ? fx : fx - dd + 1; gx1 = gx0 + dd - 1;
                        } else {
                            gx0 = fx - ww / 2; gx1 = gx0 + ww - 1;
                            gz0 = nz > 0 ? fz : fz - dd + 1; gz1 = gz0 + dd - 1;
                        }
                        if (free(gx0, gz0, gx1, gz1)) {
                            x0 = gx0; z0 = gz0; x1 = gx1; z1 = gz1;
                        } else use = Use.HOUSE;
                    }
                    int tavernsBefore = taverns;
                    if (place(x0, z0, x1, z1, floors(seed, px, pz, noble, use), face, use, sign(use), false)) {
                        // O ciclo da avenida só anda quando o estabelecimento encontra lugar.
                        if (market) marketCount++;
                        else if (wanted != null && (use == wanted || village != null)) avenueCount++;
                        if (use != Use.HOUSE) trades.merge(use, 1, Integer::sum);
                        return;
                    }
                    taverns = tavernsBefore;
                }
            }
        }

        private static boolean commerce(Use use) {
            return use == Use.SHOP || use == Use.TAVERN || use == Use.INN || use == Use.BAKERY;
        }

        private boolean market(double px, double pz) {
            for (int[] m : markets)
                if (Math.hypot(px - m[0], pz - m[1]) <= m[2]) return true;
            return false;
        }

        private static int limit(Use use) {
            return switch (use) {
                case SHOP -> 5;
                case FORGE -> 2;
                default -> 1;
            };
        }

        private int floors(int seed, double px, double pz, boolean noble, Use use) {
            int roll = (seed >> 8) % 100;
            if (village != null)
                return use == Use.TAVERN || use == Use.INN || use == Use.TEMPLE ? 2
                        : village.floors > 1 && roll < 45 ? 2 : 1;
            int floors = switch (spec.theme()) {
                case DARK -> noble ? 4 : 2 + (roll < 55 ? 1 : 0) + (roll < 20 ? 1 : 0);
                case MARBLE -> noble ? 3 : 2 + (roll < 45 ? 1 : 0);
                case RUGGED -> noble ? 3 : 1 + (roll < 60 ? 1 : 0) + (roll < 18 ? 1 : 0);
                case ADOBE -> px < -160 ? 2 + (roll < 45 ? 1 : 0) : 1 + (roll < 55 ? 1 : 0) + (roll < 12 ? 1 : 0);
                default -> 2;
            };
            return use == Use.TAVERN || use == Use.INN ? Math.max(2, floors) : use == Use.TEMPLE ? 2 : floors;
        }

        private Use use(Street s, int seed, double px, double pz, boolean noble, int width) {
            if (noble) return seed % 17 == 0 ? Use.BARRACKS : seed % 19 == 0 ? Use.TEMPLE : Use.MANOR;
            String district = village != null ? "" : district(px, pz);
            boolean wide = width >= 7;
            int n = ringCount++;
            if (village != null) return n % 23 == 11 ? Use.SHOP : Use.HOUSE;
            if (district.contains("Forjas") && n % 4 == 0) return Use.FORGE;
            if (district.contains("Mercado") && n % 3 == 0 || district.equals("Cypries") && n % 2 == 0) return Use.SHOP;
            if ((district.contains("Quart") || district.equals("Aquartelamento")) && n % 3 == 0) return Use.BARRACKS;
            if (district.contains("Djar") && n % 9 == 0) return Use.TEMPLE;
            if (district.contains("Khemi") && n % 5 == 0) return wide ? (n % 10 == 0 ? Use.TAVERN : Use.INN) : Use.SHOP;
            if (n % 41 == 17 && wide) return Use.TAVERN;
            if (n % 23 == 5) return Use.SHOP;
            if (wide && n % 97 == 31) return Use.FORGE;
            if (wide && n % 89 == 44) return Use.BAKERY;
            if (wide && n % 131 == 77) return Use.APOTHECARY;
            return Use.HOUSE;
        }

        private String district(double px, double pz) {
            Districts.District d = Districts.at(terrain, at.x + (int) px, at.z + (int) pz);
            return d == null ? "" : d.name();
        }

        private String sign(Use use) {
            return switch (use) {
                case TAVERN -> Trades.drink(spec.theme(), drinkSigns++).sign();
                case TEMPLE -> null;
                case INN -> spec.theme() == Theme.MARBLE && taverns++ == 0 ? "Estalagem do|Dragão|Dourado" : "Estalagem";
                case FORGE -> "Ferraria";
                case BAKERY -> "Padaria";
                case APOTHECARY -> "Boticário";
                case BOOKSHOP -> "Livraria";
                case SHOP -> Trades.shop(spec.theme(), shopSigns++).sign();
                default -> null;
            };
        }

        private boolean free(int x0, int z0, int x1, int z1) {
            if (!in(x0 - 2, z0 - 2) || !in(x1 + 2, z1 + 2)) return false;
            for (int z = z0; z <= z1; z++)
                for (int x = x0; x <= x1; x++) {
                    byte c = plan.cells[index(x, z)];
                    if (c != FREE && c != ALLEY) return false;
                }
            return true;
        }

        private boolean place(int x0, int z0, int x1, int z1, int floors, Face face, Use use, String sign, boolean force) {
            if (!free(x0, z0, x1, z1)) return false;
            // Becos estreitos atravessam os quarteirões: nenhuma casa fica sobre eles.
            for (int z = z0; z <= z1; z++)
                for (int x = x0; x <= x1; x++) if (plan.cells[index(x, z)] == ALLEY) return false;
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int x : new int[]{x0, (x0 + x1) / 2, x1})
                for (int z : new int[]{z0, (z0 + z1) / 2, z1}) {
                    int h = height(x, z);
                    if (h < 0) return false;
                    low = Math.min(low, h);
                    high = Math.max(high, h);
                }
            if (!force && high - low > (use == Use.MANOR || use == Use.BARRACKS || use == Use.TEMPLE ? 18 : 10)) return false;
            // O térreo fica na altura da soleira, para a porta abrir na rua.
            int doorX = face == Face.WEST ? x0 - 1 : face == Face.EAST ? x1 + 1 : x0 + (x1 - x0 + 1) / 2;
            int doorZ = face == Face.NORTH ? z0 - 1 : face == Face.SOUTH ? z1 + 1 : z0 + (z1 - z0 + 1) / 2;
            int street = height(doorX, doorZ);
            int base = street > 0 ? street : (low + high) / 2;
            for (int z = z0; z <= z1; z++)
                for (int x = x0; x <= x1; x++) plan.cells[index(x, z)] = BUILDING;
            plan.buildings.add(new Building(x0, z0, x1, z1, base, floors, face, use, mix(x0, z0), sign));
            return true;
        }

        /** Casas de fundos preenchem o miolo dos quarteirões, ligadas a um beco ou pátio. */
        private void infill() {
            for (int z = -EXT + 6; z < EXT - 12; z += 2)
                for (int x = -EXT + 6; x < EXT - 12; x += 2) {
                    int seed = mix(x, z);
                    if (village != null && (seed >> 14) % 9 != 0) continue;
                    // Nunca menos de 7: com 5 sobravam 3 blocos por dentro e mal se passava entre os móveis.
                    int w = 7 + seed % 3, d = 7 + (seed >> 5) % 3;
                    if (!free(x - 1, z - 1, x + w, z + d)) continue;
                    Face face = null;
                    for (int r = 2; r <= (Math.hypot(x, z) < spec.royal() ? 16 : 6) && face == null; r++) {
                        if (street(x + w / 2, z - r)) face = Face.NORTH;
                        else if (street(x + w / 2, z + d - 1 + r)) face = Face.SOUTH;
                        else if (street(x - r, z + d / 2)) face = Face.WEST;
                        else if (street(x + w - 1 + r, z + d / 2)) face = Face.EAST;
                    }
                    if (face == null || seed % 9 == 0) continue;
                    boolean noble = Math.hypot(x, z) < spec.royal();
                    Use use = noble ? Use.MANOR : Use.HOUSE;
                    place(x, z, x + w - 1, z + d - 1, Math.max(1, floors(seed, x, z, noble, use) - 1), face, use, null, false);
                }
        }

        private boolean street(int x, int z) {
            if (!in(x, z)) return false;
            byte c = plan.cells[index(x, z)];
            return c == STREET || c == ALLEY || c == PLAZA;
        }

        /** Pátios e jardins nos vazios que sobram. */
        private void yards() {
            for (int z = -EXT + 6; z < EXT - 6; z += 7)
                for (int x = -EXT + 6; x < EXT - 6; x += 7) {
                    int seed = mix(x, z);
                    int px = x + seed % 3 - 1, pz = z + (seed >> 3) % 3 - 1;
                    if (!free(px - 2, pz - 2, px + 2, pz + 2) || height(px, pz) < 0) continue;
                    plan.cells[index(px, pz)] = YARD;
                    feature(px, pz, 2 + (seed >> 6) % 6);
                }
        }
    }

    // ------------------------------------------------------------------ desenho

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Spec s : specs()) {
            Location at = terrain.byId.get(s.id());
            if (at == null || maxX < at.x - EXT || minX > at.x + EXT || maxZ < at.z - EXT || minZ > at.z + EXT) continue;
            Plan plan = plan(terrain, s.id());
            Painter paint = new Painter(terrain, s, at, plan, minX, minZ, maxX, maxZ, out);
            for (int x = minX; x <= maxX; x++)
                for (int z = minZ; z <= maxZ; z++)
                    if (in(x - at.x, z - at.z)) paint.column(x - at.x, z - at.z);
            List<Building> done = new ArrayList<>();
            for (int cx = minX >> 4; cx <= maxX >> 4; cx++)
                for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                    for (Building b : plan.byChunk.getOrDefault(chunk(cx, cz), List.of()))
                        if (!done.contains(b)) {
                            done.add(b);
                            new House(paint, b).build();
                        }
                }
            // Elementos pontuais podem avançar para o chunk vizinho.
            for (int cx = (minX >> 4) - 1; cx <= (maxX >> 4) + 1; cx++)
                for (int cz = (minZ >> 4) - 1; cz <= (maxZ >> 4) + 1; cz++)
                    for (Feature f : plan.features.getOrDefault(chunk(cx, cz), List.of())) paint.feature(f);
            if (VillageLayouts.ALL.containsKey(s.id()))
                VillageFeatures.render(terrain, s.id(), minX, minZ, maxX, maxZ, out);
        }
    }

    /** Pincel de uma cidade, recortado à área pedida. Coordenadas relativas ao centro. */
    static final class Painter {
        final VerdenTerrain terrain;
        final Spec spec;
        final Location at;
        final Plan plan;
        private final int minX, minZ, maxX, maxZ;
        private final Trees.Sink out;
        private final Column column = new Column();

        Painter(VerdenTerrain terrain, Spec spec, Location at, Plan plan, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
            this.terrain = terrain;
            this.spec = spec;
            this.at = at;
            this.plan = plan;
            this.minX = minX;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxZ = maxZ;
            this.out = out;
        }

        boolean visible(int dx, int dz) {
            int x = at.x + dx, z = at.z + dz;
            return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
        }

        void set(int dx, int y, int dz, String id) {
            if (visible(dx, dz) && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
                out.set(at.x + dx, y, at.z + dz, id);
        }

        int ground(int dx, int dz) {
            terrain.sample(at.x + dx, at.z + dz, column);
            return column.sea || column.hasWater() ? -Math.max(column.water, column.surface) - 1 : column.surface + 1;
        }

        byte cell(int dx, int dz) { return in(dx, dz) ? plan.cells[index(dx, dz)] : BLOCKED; }

        private String paving(int dx, int dz, byte cell) {
            int r = mix(dx, dz) % 100;
            return switch (spec.theme()) {
                case ADOBE -> dx < -160 ? (r < 80 ? "minecraft:cobblestone" : "minecraft:mossy_cobblestone")
                        : cell == PLAZA ? "minecraft:cut_sandstone" : r < 70 ? "minecraft:smooth_sandstone" : "minecraft:sandstone";
                case DARK -> r < 55 ? "minecraft:polished_blackstone_bricks" : r < 80 ? "minecraft:cobbled_deepslate" : "minecraft:blackstone";
                case MARBLE -> r < 60 ? "minecraft:polished_diorite" : r < 85 ? "minecraft:stone_bricks" : "minecraft:andesite";
                case TIMBER -> r < 50 ? "minecraft:cobblestone" : r < 75 ? "minecraft:mossy_cobblestone" : r < 90 ? "minecraft:gravel" : "minecraft:coarse_dirt";
                case FROST -> r < 55 ? "minecraft:stone_bricks" : r < 80 ? "minecraft:cobblestone" : "minecraft:andesite";
                case HELLENIC -> r < 50 ? "minecraft:polished_diorite" : r < 80 ? "minecraft:smooth_stone" : "minecraft:calcite";
                case CANAL -> r < 60 ? "minecraft:stone_bricks" : r < 80 ? "minecraft:polished_andesite" : "minecraft:bricks";
                case STRAW -> r < 45 ? "minecraft:coarse_dirt" : r < 75 ? "minecraft:packed_mud" : "minecraft:sand";
                case RUGGED -> cell == ALLEY || r < 45 ? (r % 3 == 0 ? "minecraft:coarse_dirt" : "minecraft:mud")
                        : r < 80 ? "minecraft:cobblestone" : "minecraft:mossy_cobblestone";
            };
        }

        private String stair() {
            return switch (spec.theme()) {
                case ADOBE -> "minecraft:sandstone_stairs";
                case DARK -> "minecraft:polished_blackstone_brick_stairs";
                case MARBLE -> "minecraft:stone_brick_stairs";
                case RUGGED -> "minecraft:cobblestone_stairs";
                case TIMBER -> "minecraft:cobblestone_stairs";
                case FROST -> "minecraft:stone_brick_stairs";
                case HELLENIC -> "minecraft:diorite_stairs";
                case CANAL -> "minecraft:stone_brick_stairs";
                case STRAW -> "minecraft:mud_brick_stairs";
            };
        }

        void column(int dx, int dz) {
            byte cell = cell(dx, dz);
            if (cell == BUILDING) indoorLight(dx, dz);
            if (cell == BLOCKED || cell == BUILDING) return;
            if (cell == FREE || cell == YARD) {
                soil(dx, dz);
                return;
            }
            int g = ground(dx, dz);
            if (cell == BRIDGE) {
                int deck = (int) Math.round(ground(dx, dz - 24) > 0 ? ground(dx, dz - 24) : at.targetY() + 1.0);
                double off = Math.abs(dz - CityRelief.riverZ(dx));
                int rise = off < 4 ? 1 : 0;
                set(dx, deck - 1 + rise, dz, "minecraft:cut_sandstone");
                boolean edge = cell(dx - 1, dz) != BRIDGE || cell(dx + 1, dz) != BRIDGE;
                if (edge) {
                    set(dx, deck + rise, dz, "minecraft:sandstone_wall");
                    if (mix(dz, 3) % 5 == 0) set(dx, deck + rise + 1, dz, "minecraft:lantern");
                }
                return;
            }
            if (g < 0) return;
            if (cell == WALL || cell == ROYAL_WALL) {
                wall(dx, dz, g, cell == ROYAL_WALL);
                return;
            }
            boolean puddle = puddle(dx, dz, g, cell);
            set(dx, g - 1, dz, puddle ? (spec.theme() == Theme.FROST ? "minecraft:ice" : "minecraft:water")
                    : paving(dx, dz, cell));
            streetLight(dx, dz, g);
            for (int y = g; y < g + 3; y++) set(dx, y, dz, "minecraft:air");
            // Ladeiras viram degraus: a escada sobe na direção do vizinho mais alto.
            if (cell != PLAZA) {
                String up = ground(dx + 1, dz) == g + 1 ? "east" : ground(dx - 1, dz) == g + 1 ? "west"
                        : ground(dx, dz + 1) == g + 1 ? "south" : ground(dx, dz - 1) == g + 1 ? "north" : null;
                if (up != null) set(dx, g, dz, stair() + "[facing=" + up + "]");
            }
            if (cell == STREET && gatePassage(dx, dz)) { gate(dx, dz, g); return; }
            lamp(dx, dz, g, cell);
            if (spec.id().equals("flerin")) quay(dx, dz, g);
        }

        /**
         * Luz que não se vê, numa grade sobre ruas e praças: a cidade fica legível à noite e não nascem
         * monstros nela. Nagdaar continua sombria.
         */
        private void streetLight(int dx, int dz, int g) {
            boolean dim = spec.theme() == Theme.RUGGED;
            int gap = dim ? 9 : 7;
            if (Math.floorMod(dx, gap) != 0 || Math.floorMod(dz, gap) != 0) return;
            set(dx, g + 3, dz, "minecraft:light[level=" + (dim ? 8 : 13) + ",waterlogged=false]");
        }

        /** O mesmo dentro das casas; onde houver parede ou piso, o bloco da casa toma o lugar. */
        private void indoorLight(int dx, int dz) {
            if (Math.floorMod(dx, 5) != 2 || Math.floorMod(dz, 5) != 2) return;
            int g = ground(dx, dz);
            if (g < 0) return;
            for (int y : new int[]{g + 3, g + 8})
                set(dx, y, dz, "minecraft:light[level=" + (spec.theme() == Theme.RUGGED ? 8 : 11) + ",waterlogged=false]");
        }

        /** Poças rasas em manchas, só onde a rua é plana em volta, para a água não escorrer. */
        private boolean puddle(int dx, int dz, int g, byte cell) {
            // Flerin é deserto e a água de Rodi fica toda nos canais.
            if (spec.theme() == Theme.ADOBE || spec.theme() == Theme.CANAL || cell != STREET && cell != ALLEY
                    || gatePassage(dx, dz)) return false;
            int px = Math.floorDiv(dx, 6), pz = Math.floorDiv(dz, 6);
            if (mix(px * 7 + 3, pz * 13 + 1) % 9 != 0) return false;
            int ox = Math.floorMod(dx, 6) - 3, oz = Math.floorMod(dz, 6) - 2;
            if (ox * ox + oz * oz * 2 > 4 + mix(dx, dz) % 2) return false;
            for (int x = -1; x <= 1; x++)
                for (int z = -1; z <= 1; z++) {
                    byte near = cell(dx + x, dz + z);
                    if (near != STREET && near != ALLEY && near != PLAZA || ground(dx + x, dz + z) != g) return false;
                }
            return true;
        }

        /** Miolo dos quarteirões: terra batida e pedrisco, com alguma grama. */
        private void soil(int dx, int dz) {
            if (spec.theme() == Theme.ADOBE || inside(spec, dx, dz) < 4) return;
            int g = ground(dx, dz);
            if (g < 0) return;
            int r = mix(dx / 3, dz / 3) % 100;
            String id = switch (spec.theme()) {
                case DARK -> r < 40 ? "minecraft:gravel" : r < 75 ? "minecraft:coarse_dirt" : "minecraft:cobbled_deepslate";
                case MARBLE -> r < 45 ? "minecraft:gravel" : r < 65 ? "minecraft:andesite" : r < 80 ? "minecraft:coarse_dirt" : null;
                case RUGGED -> r < 55 ? "minecraft:coarse_dirt" : r < 80 ? "minecraft:mud" : "minecraft:packed_mud";
                case FROST -> r < 65 ? "minecraft:snow_block" : null;
                case STRAW -> r < 45 ? "minecraft:sand" : r < 65 ? "minecraft:coarse_dirt" : null;
                case TIMBER -> r < 22 ? "minecraft:coarse_dirt" : null;
                default -> null;
            };
            if (id == null) return;
            set(dx, g - 1, dz, id);
            // Degrau nas ladeiras, para o miolo não virar parede.
            set(dx, g, dz, "minecraft:air");
        }

        private void quay(int dx, int dz, int g) {
            double off = Math.abs(dz - CityRelief.riverZ(dx));
            if (off > CityRelief.RIVER_HALF && off <= CityRelief.RIVER_HALF + 1) set(dx, g, dz, "minecraft:sandstone_wall");
        }

        /** Postes nas bordas das ruas: raros em Nagdaar, pendurados em correntes em Jord. */
        private void lamp(int dx, int dz, int g, byte cell) {
            if (cell == PLAZA || mix(dx, dz) % (spec.theme() == Theme.RUGGED ? 90 : 26) != 0) return;
            if (ground(dx + 1, dz) != g || ground(dx - 1, dz) != g) return;
            int side = cell(dx - 1, dz) == BUILDING ? 1 : cell(dx + 1, dz) == BUILDING ? -1 : 0;
            if (side == 0) return;
            switch (spec.theme()) {
                case DARK -> {
                    for (int y = g + 3; y <= g + 4; y++) set(dx, y, dz, "minecraft:chain[axis=y]");
                    set(dx - side, g + 4, dz, "minecraft:polished_blackstone_brick_wall");
                    set(dx, g + 5, dz, "minecraft:polished_blackstone_brick_slab");
                    set(dx - side, g + 5, dz, "minecraft:polished_blackstone_brick_slab");
                    set(dx, g + 2, dz, "minecraft:lantern[hanging=true]");
                }
                case HELLENIC -> {
                    // Coluna branca com um braseiro de luz.
                    for (int y = g; y <= g + 2; y++) set(dx, y, dz, "minecraft:diorite_wall");
                    set(dx, g + 3, dz, "minecraft:lantern");
                }
                case MARBLE -> {
                    set(dx, g, dz, "minecraft:diorite_wall");
                    set(dx, g + 1, dz, "minecraft:diorite_wall");
                    set(dx, g + 2, dz, "minecraft:lantern");
                    set(dx - side, g + 3, dz, "minecraft:purple_wall_banner[facing=" + (side < 0 ? "west" : "east") + "]");
                }
                case RUGGED, STRAW -> {
                    set(dx, g, dz, "minecraft:spruce_fence");
                    set(dx, g + 1, dz, "minecraft:torch");
                }
                case TIMBER, CANAL -> {
                    set(dx, g, dz, "minecraft:spruce_fence");
                    set(dx, g + 1, dz, "minecraft:spruce_fence");
                    set(dx, g + 2, dz, "minecraft:lantern");
                }
                case FROST -> {
                    set(dx, g, dz, "minecraft:stone_brick_wall");
                    set(dx, g + 1, dz, "minecraft:spruce_fence");
                    set(dx, g + 2, dz, "minecraft:spruce_fence");
                    set(dx, g + 3, dz, "minecraft:lantern");
                }
                case ADOBE -> {
                    set(dx, g, dz, "minecraft:sandstone_wall");
                    set(dx, g + 1, dz, "minecraft:sandstone_wall");
                    set(dx, g + 2, dz, "minecraft:lantern");
                }
            }
        }

        private boolean gatePassage(int dx, int dz) {
            var village = VillageLayouts.ALL.get(spec.id());
            if (village == null ? spec.theme() == Theme.ADOBE : !village.walled) return false;
            double edge = inside(spec, dx, dz);
            return edge >= -2 && edge < 2;
        }

        /**
         * Portaria: folha no meio da muralha, vão em arco, lampiões sob a verga e, por cima, a casa da
         * guarda com frestas e ameias.
         */
        private void gate(int dx, int dz, int g) {
            int top = g + (spec.radius() < 300 ? 6 : 12);
            int open = spec.radius() < 300 ? 5 : 8;
            // Junto às ombreiras o vão fica mais baixo: é o que desenha o arco.
            int jamb = jambDistance(dx, dz, 3);
            int clear = open - (jamb == 1 ? (open > 5 ? 3 : 2) : jamb == 2 ? 1 : 0);
            double edge = inside(spec, dx, dz);
            if (edge >= -0.75 && edge < 0.75) {
                String kingdom = switch (spec.theme()) {
                    case DARK -> "jord";
                    case MARBLE -> "veroogh";
                    case ADOBE -> "flerin";
                    default -> "nagdaar";
                };
                for (int y = g; y < g + clear; y++) set(dx, y, dz, "verden_world:portao_" + kingdom + "[open=false]");
            }
            boolean face = edge < -1 || edge >= 1;
            for (int y = g + clear; y < top; y++) set(dx, y, dz, face && y == g + clear ? gateAccent() : gateStone());
            if (!face && jamb > 2 && mix(dx, dz) % 5 == 0 && (edge < -0.75 || edge >= 0.75))
                set(dx, g + clear - 1, dz, "minecraft:lantern[hanging=true]");
            // Casa da guarda sobre o vão.
            set(dx, top, dz, gateStone());
            if (face) {
                set(dx, top + 1, dz, gateStone());
                set(dx, top + 2, dz, mix(dx, dz) % 3 == 0 ? "minecraft:iron_bars" : gateStone());
                set(dx, top + 3, dz, gateAccent());
            }
            set(dx, top + 4, dz, gateStone());
            if (face && Math.floorMod(dx + dz, 2) == 0) set(dx, top + 5, dz, gateStone());
            gateBanner(dx, dz, g);
        }

        private String gateStone() {
            return switch (spec.theme()) {
                case DARK -> "minecraft:deepslate_bricks";
                case MARBLE -> "minecraft:quartz_bricks";
                default -> "minecraft:stone_bricks";
            };
        }

        private String gateAccent() {
            return switch (spec.theme()) {
                case DARK -> "minecraft:polished_blackstone_bricks";
                case MARBLE -> "minecraft:quartz_pillar";
                default -> "minecraft:chiseled_stone_bricks";
            };
        }

        /** Distância até a muralha mais próxima, ou {@code reach} se não houver dentro dele. */
        private int jambDistance(int dx, int dz, int reach) {
            for (int r = 1; r < reach; r++)
                for (int x = -r; x <= r; x++)
                    for (int z = -r; z <= r; z++)
                        if (Math.max(Math.abs(x), Math.abs(z)) == r && cell(dx + x, dz + z) == WALL) return r;
            return reach;
        }

        private boolean besideGate(int dx, int dz) {
            for (int x = -4; x <= 4; x++)
                for (int z = -4; z <= 4; z++)
                    if (cell(dx + x, dz + z) == STREET && gatePassage(dx + x, dz + z)) return true;
            return false;
        }

        /** Estandartes com a fênix dourada na face externa dos portões de Jord. */
        private void gateBanner(int dx, int dz, int g) {
            if (!spec.id().equals("jord")) return;
            double edge = inside(spec, dx, dz);
            if (edge >= -0.9) return;
            boolean alongX = Math.abs(dx) > Math.abs(dz);
            if (Math.floorMod(alongX ? dz : dx, 4) != 0) return;
            int sx = alongX ? Integer.signum(dx) : 0, sz = alongX ? 0 : Integer.signum(dz);
            // Só pendura onde há verga atrás: a passagem do portão.
            if (cell(dx - sx, dz - sz) != STREET || !gatePassage(dx - sx, dz - sz)) return;
            String facing = alongX ? (sx > 0 ? "east" : "west") : (sz > 0 ? "south" : "north");
            set(dx, g + 9, dz, "verden_world:estandarte_jord[facing=" + facing + "]");
        }

        private void wall(int dx, int dz, int g, boolean royal) {
            String stone = switch (spec.theme()) {
                case DARK -> "minecraft:deepslate_bricks";
                case MARBLE -> "minecraft:quartz_bricks";
                default -> royal ? "minecraft:polished_blackstone_bricks" : "minecraft:stone_bricks";
            };
            if (spec.theme() != Theme.MARBLE && mix(dx, dz) % 9 == 0)
                stone = spec.theme() == Theme.DARK ? "minecraft:cracked_deepslate_bricks"
                        : royal ? "minecraft:cracked_polished_blackstone_bricks" : "minecraft:cracked_stone_bricks";
            int top = g + (royal ? 9 : spec.radius() < 300 ? 6 : 12);
            // Pilares dos portões: mais altos que a muralha, com faixas e um fogo no alto.
            if (!royal && besideGate(dx, dz)) {
                int high = top + 5;
                for (int y = g - 1; y < high; y++)
                    set(dx, y, dz, y == g || y == top - 1 || y == high - 1 ? gateAccent() : stone);
                if (Math.floorMod(dx + dz, 2) == 0) {
                    set(dx, high, dz, stone);
                    if (mix(dx, dz) % 4 == 0) set(dx, high + 1, dz, "minecraft:lantern");
                }
                return;
            }
            for (int y = g - 1; y < top; y++) set(dx, y, dz, stone);
            if (mix(dx / 2, dz / 2) % 2 == 0) set(dx, top, dz, stone);
            // Nagdaar: rochas pontiagudas no alto, contra qualquer fuga.
            else if (spec.theme() == Theme.RUGGED && !royal) set(dx, top, dz, "minecraft:pointed_dripstone[vertical_direction=up]");
        }

        void feature(Feature f) {
            int g = ground(f.x(), f.z());
            if (g < 0) return;
            int x = f.x(), z = f.z(), seed = mix(x, z);
            switch (f.kind()) {
                case 9 -> towerAt(x, z, g);
                case 0 -> { // poço
                    for (int a = -2; a <= 2; a++)
                        for (int b = -2; b <= 2; b++) {
                            boolean rim = Math.abs(a) == 2 || Math.abs(b) == 2;
                            if (Math.abs(a) == 2 && Math.abs(b) == 2) continue;
                            set(x + a, g, z + b, rim ? "minecraft:stone_bricks" : "minecraft:water");
                            if (!rim) set(x + a, g - 1, z + b, "minecraft:stone_bricks");
                        }
                    for (int y = g; y <= g + 3; y++) {
                        set(x - 2, y, z, "minecraft:spruce_fence");
                        set(x + 2, y, z, "minecraft:spruce_fence");
                    }
                    for (int a = -2; a <= 2; a++) set(x + a, g + 4, z, "minecraft:spruce_slab");
                    set(x, g + 3, z, "minecraft:lantern[hanging=true]");
                }
                case 1 -> { // banca de feira
                    String[] cloth = switch (spec.theme()) {
                        case DARK -> new String[]{"purple", "gray", "black"};
                        case MARBLE -> new String[]{"purple", "white", "light_blue"};
                        case RUGGED -> new String[]{"brown", "green", "gray"};
                        case FROST -> new String[]{"blue", "light_blue", "brown"};
                        case HELLENIC -> new String[]{"blue", "white", "light_blue"};
                        case TIMBER -> new String[]{"cyan", "red", "yellow", "lime"};
                        default -> new String[]{"orange", "red", "yellow", "cyan"};
                    };
                    String wool = "minecraft:" + cloth[seed % cloth.length] + "_wool";
                    for (int a : new int[]{-2, 2})
                        for (int b : new int[]{-1, 1})
                            for (int y = g; y < g + 3; y++) set(x + a, y, z + b, "minecraft:spruce_fence");
                    for (int a = -2; a <= 2; a++)
                        for (int b = -1; b <= 1; b++) set(x + a, g + 3, z + b, (a & 1) == 0 ? wool : "minecraft:white_wool");
                    String[] goods = {"minecraft:barrel", "minecraft:hay_block[axis=y]", "minecraft:melon", "minecraft:pumpkin", "verden_world:wooden_crate"};
                    for (int a = -1; a <= 1; a++) set(x + a, g, z + 1, goods[(seed + a + 1) % goods.length]);
                }
                default -> yard(x, z, g, f.kind(), seed);
            }
        }

        private void towerAt(int x, int z, int g) {
            String stone = spec.theme() == Theme.DARK ? "minecraft:deepslate_bricks"
                    : spec.theme() == Theme.MARBLE ? "minecraft:quartz_bricks" : "minecraft:stone_bricks";
            String roof = spec.theme() == Theme.DARK ? "minecraft:deepslate_tiles"
                    : spec.theme() == Theme.MARBLE ? "minecraft:purpur_block" : "minecraft:spruce_planks";
            for (int a = -3; a <= 3; a++)
                for (int b = -3; b <= 3; b++) {
                    if (Math.abs(a) == 3 && Math.abs(b) == 3) continue;
                    boolean shell = Math.abs(a) >= 2 || Math.abs(b) >= 2;
                    int low = ground(x + a, z + b);
                    if (low < 0) continue;
                    for (int y = Math.min(low, g) - 1; y < g + 18; y++) {
                        if (!shell && y > g + 1 && y != g + 12) continue;
                        boolean slit = shell && (a == 0 || b == 0) && (y - g) % 5 == 3;
                        set(x + a, y, z + b, slit ? "minecraft:iron_bars" : stone);
                    }
                }
            for (int k = 0; k <= 4; k++)
                for (int a = -4 + k; a <= 4 - k; a++)
                    for (int b = -4 + k; b <= 4 - k; b++)
                        if (Math.abs(a) + Math.abs(b) <= 6 - k) set(x + a, g + 18 + k * 2, z + b, roof);
            for (int k = 0; k <= 4; k++)
                for (int a = -3 + k; a <= 3 - k; a++)
                    for (int b = -3 + k; b <= 3 - k; b++)
                        if (Math.abs(a) + Math.abs(b) <= 5 - k) set(x + a, g + 19 + k * 2, z + b, roof);
        }

        private void yard(int x, int z, int g, int kind, int seed) {
            if (spec.theme() == Theme.ADOBE || spec.theme() == Theme.STRAW) {
                if (kind < 4) { // palmeira
                    for (int y = g; y < g + 6; y++) set(x, y, z, "minecraft:jungle_log");
                    for (int a = -2; a <= 2; a++) {
                        set(x + a, g + 6, z, "minecraft:jungle_leaves");
                        set(x, g + 6, z + a, "minecraft:jungle_leaves");
                    }
                    set(x, g + 7, z, "minecraft:jungle_leaves");
                } else if (kind == 4) {
                    set(x, g - 1, z, "minecraft:sand");
                    set(x, g, z, "minecraft:cactus");
                } else if (kind == 5) set(x, g, z, "minecraft:decorated_pot");
                else set(x, g, z, "minecraft:water_cauldron[level=3]");
                return;
            }
            if (kind < 4 && spec.theme() != Theme.RUGGED) {
                for (int y = g; y < g + 4; y++) set(x, y, z, "minecraft:spruce_log");
                for (int k = 0; k < 4; k++) {
                    int r = k < 2 ? 2 : 1;
                    for (int a = -r; a <= r; a++)
                        for (int b = -r; b <= r; b++)
                            if ((a != 0 || b != 0) && Math.abs(a) + Math.abs(b) <= r + k % 2) set(x + a, g + 2 + k, z + b, "minecraft:spruce_leaves");
                }
                set(x, g + 4, z, "minecraft:spruce_leaves");
                set(x, g + 6, z, "minecraft:spruce_leaves");
            } else if (kind == 4) {
                set(x, g, z, "minecraft:barrel");
                set(x + 1, g, z, "verden_world:wooden_crate");
            } else if (kind == 5) {
                set(x, g, z, "minecraft:hay_block[axis=x]");
                set(x, g, z + 1, "minecraft:composter");
            } else if (spec.theme() == Theme.TIMBER) {
                // Jardins floridos.
                String[] flowers = {"minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium",
                        "minecraft:pink_tulip", "minecraft:azure_bluet", "minecraft:orange_tulip"};
                for (int a = -1; a <= 1; a++)
                    for (int b = -1; b <= 1; b++) {
                        set(x + a, g - 1, z + b, "minecraft:grass_block");
                        set(x + a, g, z + b, flowers[mix(x + a, z + b) % flowers.length]);
                    }
            } else if (spec.theme() == Theme.RUGGED) {
                set(x, g - 1, z, "minecraft:coarse_dirt");
                set(x, g, z, "minecraft:dead_bush");
            } else {
                set(x, g - 1, z, "minecraft:moss_block");
                set(x, g, z, seed % 2 == 0 ? "minecraft:azalea" : "minecraft:fern");
            }
        }
    }
}
