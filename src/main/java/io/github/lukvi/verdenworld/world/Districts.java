package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Distritos que fazem as cidades crescerem. Os livros nomeiam Lóros, Khemi, Djar e Akhen (Flerin),
 * Cypries e Rosaux (Veroogh); os demais nomes, todos os limites e a arquitetura de cada lote são
 * adaptações de gameplay.
 */
public final class Districts {
    public enum Type { RESIDENTIAL, NOBLE, POOR, MARKET, CRAFT, BARRACKS, TEMPLE, FARM, CURIOS }

    public record District(String location, String name, boolean canonical, int dx, int dz,
                           int halfX, int halfZ, Type type) { }

    public static final List<District> ALL = build();

    private static List<District> build() {
        List<District> list = new ArrayList<>();
        // Flerin: dentro das muralhas, completando os vazios dos distritos que os livros citam.
        list.add(new District("flerin", "Distrito de Lóros", true, -240, 20, 110, 270, Type.POOR));
        list.add(new District("flerin", "Distrito de Djar", true, -40, -215, 85, 75, Type.TEMPLE));
        list.add(new District("flerin", "Distrito de Khemi", true, 150, -190, 100, 100, Type.MARKET));
        list.add(new District("flerin", "Distrito de Akhen", true, 245, 120, 105, 170, Type.CRAFT));
        list.add(new District("flerin", "Distrito Real", true, 70, 150, 55, 130, Type.NOBLE));
        // Veroogh.
        list.add(new District("veroogh", "Cypries", true, 460, 60, 120, 140, Type.CURIOS));
        list.add(new District("veroogh", "Distrito de Rosaux", true, -460, -40, 120, 140, Type.NOBLE));
        list.add(new District("veroogh", "Mercado das Peles", false, -40, 390, 160, 90, Type.MARKET));
        list.add(new District("veroogh", "Bairro das Forjas do Norte", false, 120, -375, 160, 90, Type.CRAFT));
        list.add(new District("veroogh", "Casario do Vale", false, -460, 270, 120, 100, Type.RESIDENTIAL));
        // Jord.
        list.add(new District("jord", "Mercado Noturno", false, -460, 40, 110, 140, Type.MARKET));
        list.add(new District("jord", "Quartéis da Legião das Espadas", false, 450, -40, 110, 130, Type.BARRACKS));
        list.add(new District("jord", "Bairro das Sacadas", false, 60, -420, 170, 90, Type.NOBLE));
        list.add(new District("jord", "Bairro das Forjas", false, -430, -250, 100, 100, Type.CRAFT));
        list.add(new District("jord", "Casario das Lanternas", false, 440, 250, 100, 110, Type.RESIDENTIAL));
        // Nagdaar.
        list.add(new District("nagdaar", "Cidade Baixa", false, -450, 0, 120, 200, Type.POOR));
        list.add(new District("nagdaar", "Distrito Abastado", false, 450, -40, 110, 150, Type.NOBLE));
        list.add(new District("nagdaar", "Praça do Mercado", false, 0, -370, 160, 90, Type.MARKET));
        list.add(new District("nagdaar", "Aquartelamento", false, 40, 380, 160, 90, Type.BARRACKS));
        // Cidade de montanha.
        list.add(new District("montainezz", "Aldeia dos Templos", false, -230, 0, 75, 100, Type.TEMPLE));
        list.add(new District("montainezz", "Encosta das Tendas", false, 230, 0, 75, 100, Type.RESIDENTIAL));
        // Vilas: um bairro novo e uma área de cultivo.
        for (String village : new String[]{"geerd", "hyjnottir", "hejury", "suttbahr", "verfaeg", "hjam", "okse"}) {
            list.add(new District(village, "Bairro Novo", false, -215, 0, 60, 90, Type.RESIDENTIAL));
            list.add(new District(village, "Campos de Cultivo", false, 215, 0, 60, 90, Type.FARM));
        }
        for (String village : new String[]{"villaes", "rodi"})
            list.add(new District(village, "Feira", false, 0, -235, 80, 55, Type.MARKET));
        // Arrabaldes: casario esparso e hortas entre as muralhas e os bairros.
        for (String capital : new String[]{"veroogh", "jord", "nagdaar"})
            for (int[] corner : new int[][]{{-420, -360}, {420, -360}, {-420, 360}, {420, 360}})
                // Cantos já ocupados por bairros próprios ficam de fora.
                if (!(capital.equals("jord") && corner[0] > 0 && corner[1] > 0) && !(capital.equals("jord") && corner[0] < 0 && corner[1] < 0)
                        && !(capital.equals("veroogh") && corner[0] < 0 && corner[1] > 0))
                    list.add(new District(capital, "Arrabaldes", false, corner[0], corner[1], 80, 75, Type.FARM));
        return List.copyOf(list);
    }

    private static final int LOT = 17;

    private record Lot(int x, int z, int index) { }

    private record Key(VerdenTerrain terrain, District district) { }

    private static final Map<Key, List<Lot>> PLANS = new ConcurrentHashMap<>();

    private Districts() { }

    private static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h = (h ^ (h >>> 16)) * 0x45d9f3b;
        return (h ^ (h >>> 16)) & 0x7fffffff;
    }

    /** Avenida do centro da cidade até o distrito: primeiro no eixo maior, depois no menor. */
    private static void avenue(Canvas c, District d, String road) {
        // Flerin já tem as próprias ruas até os distritos, dentro das muralhas.
        if (d.location().equals("flerin")) return;
        boolean alongX = Math.abs(d.dx()) >= Math.abs(d.dz());
        int bend = alongX ? d.dx() : d.dz(), end = alongX ? d.dz() : d.dx();
        for (int i = Math.min(0, bend); i <= Math.max(0, bend); i++)
            c.pave(alongX ? i : -2, alongX ? -2 : i, alongX ? i : 2, alongX ? 2 : i, road);
        for (int i = Math.min(0, end); i <= Math.max(0, end); i++)
            c.pave(alongX ? bend - 2 : i, alongX ? i : bend - 2, alongX ? bend + 2 : i, alongX ? i : bend + 2, road);
        for (int i = 40; i < Math.abs(bend); i += 24) {
            int at = Integer.signum(bend) * i;
            KingdomStructures.lampPost(c, alongX ? at : 4, alongX ? 4 : at, KingdomStructures.SOUTH);
        }
    }

    /** Distrito que contém o ponto, ou nulo. */
    public static District at(VerdenTerrain terrain, int x, int z) {
        for (District d : ALL) {
            Location l = terrain.byId.get(d.location());
            if (l != null && Math.abs(x - l.x - d.dx()) <= d.halfX() && Math.abs(z - l.z - d.dz()) <= d.halfZ()) return d;
        }
        return null;
    }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (District d : ALL) {
            Location at = terrain.byId.get(d.location());
            if (at == null) continue;
            int cx = at.x + d.dx(), cz = at.z + d.dz();
            // A avenida corre entre o centro e o distrito.
            if (maxX >= Math.min(at.x, cx) - 8 && minX <= Math.max(at.x, cx) + 8
                    && maxZ >= Math.min(at.z, cz) - 8 && minZ <= Math.max(at.z, cz) + 8)
                avenue(new Canvas(terrain, at, minX, minZ, maxX, maxZ, out), d, style(at, d).road());
            if (maxX < cx - d.halfX() - 2 || minX > cx + d.halfX() + 2
                    || maxZ < cz - d.halfZ() - 2 || minZ > cz + d.halfZ() + 2) continue;
            Canvas c = new Canvas(terrain, at, minX, minZ, maxX, maxZ, out);
            KingdomStructures.Style style = style(at, d);
            for (Lot lot : plan(terrain, d)) lot(c, d, lot, style, at);
        }
    }

    private static KingdomStructures.Style style(Location at, District d) {
        KingdomStructures.Style base = d.location().equals("flerin") ? KingdomStructures.EAST
                : d.location().equals("nagdaar") ? KingdomStructures.WEST : KingdomStructures.styleOf(at);
        if (d.type() != Type.POOR) return base;
        // Telhados de palha e madeira, como nas casas baixas descritas em Nagdaar.
        return d.location().equals("flerin")
                ? new KingdomStructures.Style("minecraft:mud_bricks", "minecraft:stripped_acacia_log", "minecraft:packed_mud",
                        "minecraft:packed_mud", "minecraft:cobblestone", base.lamp(), base.cloth())
                : new KingdomStructures.Style("minecraft:spruce_planks", "minecraft:dark_oak_log", "minecraft:hay_block",
                        "minecraft:coarse_dirt", "minecraft:coarse_dirt", base.lamp(), base.cloth());
    }

    /** Lotes livres do distrito, sempre iguais para o mesmo mapa. */
    static List<Lot> plan(VerdenTerrain terrain, District d) {
        return PLANS.computeIfAbsent(new Key(terrain, d), key -> {
            Location at = terrain.byId.get(d.location());
            int cx = at.x + d.dx(), cz = at.z + d.dz();
            int width = d.halfX() * 2 + 1, depth = d.halfZ() * 2 + 1;
            BitSet used = StreetLife.occupancy(terrain, cx - d.halfX(), cz - d.halfZ(), cx + d.halfX(), cz + d.halfZ());
            List<Lot> lots = new ArrayList<>();
            int index = 0;
            for (int x = -d.halfX() + LOT / 2; x <= d.halfX() - LOT / 2; x += LOT)
                for (int z = -d.halfZ() + LOT / 2; z <= d.halfZ() - LOT / 2; z += LOT) {
                    boolean free = true;
                    for (int px = x - 7; px <= x + 7 && free; px++)
                        for (int pz = z - 7; pz <= z + 7 && free; pz++) {
                            int ix = px + d.halfX(), iz = pz + d.halfZ();
                            free = ix >= 0 && iz >= 0 && ix < width && iz < depth && !used.get(ix * depth + iz)
                                    && !CastleStructures.reserved(terrain, cx + px, cz + pz);
                        }
                    if (!free || !level(terrain, cx + x, cz + z)) continue;
                    int hash = mix(cx + x, cz + z);
                    // Contorno arredondado e irregular, com vazios que viram quintais.
                    double ex = (double) x / d.halfX(), ez = (double) z / d.halfZ();
                    if (Math.pow(ex, 4) + Math.pow(ez, 4) > 0.95 + (hash & 15) / 40.0 || (hash >>> 4) % 13 == 0) continue;
                    lots.add(new Lot(d.dx() + x + (hash >>> 8) % 3 - 1, d.dz() + z + (hash >>> 12) % 3 - 1, index++));
                }
            return List.copyOf(lots);
        });
    }

    private static boolean level(VerdenTerrain t, int x, int z) {
        int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
        for (int dx = -6; dx <= 6; dx += 6)
            for (int dz = -6; dz <= 6; dz += 6) {
                var column = t.sample(x + dx, z + dz);
                if (column.sea || column.hasWater()) return false;
                low = Math.min(low, column.surface);
                high = Math.max(high, column.surface);
            }
        return high - low <= 4;
    }

    private static void lot(Canvas c, District d, Lot lot, KingdomStructures.Style s, Location at) {
        int x = lot.x(), z = lot.z(), n = lot.index();
        // Ruas ao redor do lote.
        c.pave(x - 8, z + 7, x + 8, z + 8, s.road());
        c.pave(x - 8, z - 8, x - 7, z + 8, s.road());
        if (n % 4 == 0) KingdomStructures.lampPost(c, x - 7, z + 7, s);
        switch (d.type()) {
            case MARKET -> { if (n % 3 == 0) house(c, x, z, s, d, n); else stalls(c, x, z, s, n); }
            case CURIOS -> { if (n % 4 == 3) stalls(c, x, z, s, n); else curioShop(c, x, z, s); }
            case NOBLE -> { if (n % 7 == 3) garden(c, x, z, s); else townhouse(c, x, z, s, d); }
            case CRAFT -> { if (n % 2 == 0) workshop(c, x, z, s, n); else house(c, x, z, s, d, n); }
            case BARRACKS -> { if (n % 3 == 2) drillYard(c, x, z); else barracks(c, x, z, s, d); }
            case TEMPLE -> { if (n % 11 == 4) shrine(c, x, z, s); else house(c, x, z, s, d, n); }
            case FARM -> { if (n % 5 == 2) house(c, x, z, s, d, n); else field(c, x, z, n); }
            case POOR -> {
                // Dois casebres apertados por lote.
                KingdomStructures.house(c, x - 3, z - 2, 3, 3, 3, s);
                KingdomStructures.house(c, x + 4, z + 1, 2, 3, 3, s);
            }
            case RESIDENTIAL -> { if (n % 9 == 5) garden(c, x, z, s); else house(c, x, z, s, d, n); }
        }
    }

    private static String loot(District d) {
        return switch (d.location()) {
            case "flerin" -> "home_flerin";
            case "veroogh" -> "home_veroogh";
            case "jord" -> "home_jord";
            case "nagdaar" -> "home_nagdaar";
            default -> "home_village";
        };
    }

    private static void chest(Canvas c, int x, int y, int z, String table) {
        c.set(x, y, z, "minecraft:chest[facing=south]" + CastleStructures.LOOT + "verden_world:chests/" + table);
    }

    private static void house(Canvas c, int x, int z, KingdomStructures.Style s, District d, int n) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        // Móveis primeiro: na geração, o primeiro bloco colocado prevalece.
        c.set(x - 2, g + 1, z - 2, "minecraft:red_bed[facing=north,part=head]");
        c.set(x - 2, g + 1, z - 1, "minecraft:red_bed[facing=north,part=foot]");
        if (n % 3 == 0) chest(c, x + 2, g + 1, z - 2, loot(d));
        KingdomStructures.house(c, x, z, 5 + n % 2, 4, 4 + n % 2, s);
    }

    /** Sobrado de dois andares com escada interna, quarto em cima e sala embaixo. */
    private static void townhouse(Canvas c, int x, int z, KingdomStructures.Style s, District d) {
        int base = c.ground(x, z);
        if (base == Integer.MIN_VALUE) return;
        int x0 = x - 5, x1 = x + 5, z0 = z - 5, z1 = z + 4;
        // Vãos e móveis antes das paredes e pisos.
        for (int i = 0; i < 5; i++) {
            c.set(x1 - 1, base + 1 + i, z0 + 2 + i, "minecraft:oak_stairs[facing=south]");
            c.set(x1 - 1, base + 5, z0 + 2 + i, i < 4 ? "minecraft:air" : "minecraft:oak_stairs[facing=south]");
        }
        c.set(x0 + 1, base + 6, z0 + 1, "minecraft:red_bed[facing=north,part=head]");
        c.set(x0 + 1, base + 6, z0 + 2, "minecraft:red_bed[facing=north,part=foot]");
        chest(c, x0 + 3, base + 6, z0 + 1, loot(d));
        c.set(x, base + 6, z0 + 1, "minecraft:bookshelf");
        c.set(x + 1, base + 6, z0 + 1, "minecraft:bookshelf");
        c.set(x0 + 1, base + 1, z0 + 1, "minecraft:smoker[facing=south]");
        c.set(x0 + 2, base + 1, z0 + 1, "minecraft:barrel");
        c.set(x - 1, base + 1, z, "minecraft:oak_fence");
        c.set(x - 1, base + 2, z, "minecraft:oak_pressure_plate");
        c.set(x - 2, base + 1, z, "minecraft:oak_stairs[facing=west]");
        c.set(x, base + 1, z, "minecraft:oak_stairs[facing=east]");
        c.set(x, base + 4, z, "minecraft:lantern[hanging=true]");
        c.set(x, base + 9, z, "minecraft:lantern[hanging=true]");
        FurnitureStructures.townhouse(c, x, z, base, s);
        c.footing(x0, z0, x1, z1, base, "minecraft:cobblestone");
        c.fill(x0, base, z0, x1, base, z1, s.floor());
        for (int y = base + 1; y <= base + 10; y++) {
            for (int px = x0; px <= x1; px++) for (int side : new int[]{z0, z1}) {
                if (side == z1 && px == x && y <= base + 2) continue;
                boolean window = (y == base + 2 || y == base + 7 || y == base + 8) && Math.abs(px - x) == 3;
                c.set(px, y, side, window ? "minecraft:glass" : px == x0 || px == x1 || y == base + 5 ? s.frame() : s.wall());
            }
            for (int pz = z0 + 1; pz < z1; pz++) for (int side : new int[]{x0, x1}) {
                boolean window = (y == base + 2 || y == base + 7 || y == base + 8) && Math.abs(pz - z) <= 1;
                c.set(side, y, pz, window ? "minecraft:glass" : y == base + 5 ? s.frame() : s.wall());
            }
        }
        // O vão da escada fica de fora: no gerador, um piso desenhado depois ocuparia o "ar" do vão.
        for (int px = x0 + 1; px < x1; px++) for (int pz = z0 + 1; pz < z1; pz++)
            if (!(px == x1 - 1 && pz >= z0 + 2 && pz <= z0 + 5)) c.set(px, base + 5, pz, s.floor());
        for (int layer = 0; layer <= 5; layer++) {
            int y = base + 11 + layer, a = z0 - 1 + layer, b = z1 + 1 - layer;
            c.fill(x0 - 1, y, a, x1 + 1, y, a, s.roof());
            c.fill(x0 - 1, y, b, x1 + 1, y, b, s.roof());
            if (a + 1 <= b - 1) for (int side : new int[]{x0, x1}) c.fill(side, y, a + 1, side, y, b - 1, s.wall());
        }
        c.set(x - 2, base + 1, z1 + 1, "minecraft:potted_fern");
        c.set(x + 2, base + 1, z1 + 1, "minecraft:potted_poppy");
    }

    private static void stalls(Canvas c, int x, int z, KingdomStructures.Style s, int n) {
        c.pave(x - 6, z - 6, x + 8, z + 6, s.road());
        String[] goods = {"minecraft:melon", "minecraft:pumpkin", "minecraft:hay_block", "minecraft:barrel",
                "minecraft:composter", "minecraft:cartography_table", "minecraft:brewing_stand"};
        for (int i = 0; i < 4; i++) {
            int sx = x - 5 + (i % 2) * 7, sz = z - 5 + (i / 2) * 7, g = c.ground(sx, sz);
            if (g == Integer.MIN_VALUE) continue;
            for (int px : new int[]{sx, sx + 3}) for (int pz : new int[]{sz, sz + 2})
                c.fill(px, g, pz, px, g + 2, pz, "minecraft:spruce_fence");
            for (int dx = 0; dx <= 3; dx++)
                c.fill(sx + dx, g + 3, sz, sx + dx, g + 3, sz + 2, dx % 2 == 0 ? s.cloth() : "minecraft:white_wool");
            c.set(sx + 1, g, sz + 1, "minecraft:barrel");
            c.set(sx + 2, g, sz + 1, "minecraft:spruce_planks");
            c.set(sx + 1, g + 1, sz + 1, goods[(n + i) % goods.length]);
        }
    }

    /** Antiquário de Cypries: estantes, cristais e curiosidades. */
    private static void curioShop(Canvas c, int x, int z, KingdomStructures.Style s) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx = -4; dx <= 4; dx += 2) c.set(x + dx, g + 1, z - 3, "minecraft:bookshelf");
        c.set(x - 3, g + 1, z, "minecraft:amethyst_block");
        c.set(x - 3, g + 2, z, "minecraft:amethyst_cluster");
        c.set(x + 3, g + 1, z, "minecraft:lectern[facing=south]");
        c.set(x + 3, g + 1, z - 2, "minecraft:skeleton_skull");
        chest(c, x, g + 1, z - 2, "curios");
        KingdomStructures.house(c, x, z, 6, 4, 4, s);
        c.fill(x - 3, g + 4, z + 5, x + 3, g + 4, z + 5, s.cloth());
    }

    private static void workshop(Canvas c, int x, int z, KingdomStructures.Style s, int n) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.pave(x - 6, z - 5, x + 6, z + 5, "minecraft:cobblestone");
        for (int px : new int[]{x - 5, x + 5}) for (int pz : new int[]{z - 4, z + 4})
            c.fill(px, g, pz, px, g + 3, pz, s.frame());
        c.fill(x - 6, g + 4, z - 5, x + 6, g + 4, z + 5, s.roof());
        String[][] tools = {{"minecraft:anvil", "minecraft:blast_furnace[facing=south]", "minecraft:grindstone[face=floor]"},
                {"minecraft:crafting_table", "minecraft:stonecutter", "minecraft:barrel"},
                {"minecraft:loom", "minecraft:water_cauldron[level=3]", "minecraft:composter"}};
        String[] kit = tools[n / 2 % tools.length];
        for (int i = 0; i < kit.length; i++) c.set(x - 3 + i * 3, g, z - 2, kit[i]);
        c.set(x, g + 3, z, "minecraft:lantern[hanging=true]");
    }

    private static void barracks(Canvas c, int x, int z, KingdomStructures.Style s, District d) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        for (int dx = -4; dx <= 4; dx += 4) {
            c.set(x + dx, g + 1, z - 3, "minecraft:brown_bed[facing=north,part=head]");
            c.set(x + dx, g + 1, z - 2, "minecraft:brown_bed[facing=north,part=foot]");
        }
        chest(c, x + 2, g + 1, z - 3, "barracks");
        KingdomStructures.house(c, x, z, 6, 5, 5, s);
    }

    private static void drillYard(Canvas c, int x, int z) {
        c.pave(x - 6, z - 6, x + 6, z + 6, "minecraft:gravel");
        for (int dx = -4; dx <= 4; dx += 4) {
            int g = c.ground(x + dx, z - 3);
            if (g == Integer.MIN_VALUE) continue;
            c.set(x + dx, g, z - 3, "minecraft:oak_fence");
            c.set(x + dx, g + 1, z - 3, "minecraft:hay_block");
            c.set(x + dx, g + 2, z - 3, "minecraft:carved_pumpkin[facing=south]");
        }
    }

    private static void shrine(Canvas c, int x, int z, KingdomStructures.Style s) {
        int g = c.ground(x, z);
        if (g == Integer.MIN_VALUE) return;
        c.footing(x - 6, z - 6, x + 6, z + 6, g, "minecraft:stone_bricks");
        c.fill(x - 6, g, z - 6, x + 6, g, z + 6, "minecraft:smooth_quartz");
        for (int px = x - 5; px <= x + 5; px += 5) for (int pz = z - 5; pz <= z + 5; pz += 5)
            if (px != x || pz != z) c.fill(px, g + 1, pz, px, g + 6, pz, "minecraft:quartz_pillar");
        c.fill(x - 6, g + 7, z - 6, x + 6, g + 7, z + 6, s.roof());
        c.set(x, g + 1, z, "minecraft:gold_block");
        c.set(x, g + 2, z, "minecraft:candle[candles=4,lit=true]");
    }

    private static void garden(Canvas c, int x, int z, KingdomStructures.Style s) {
        c.pave(x - 6, z - 6, x + 6, z + 6, "minecraft:moss_block");
        c.pave(x - 1, z - 6, x + 1, z + 6, s.road());
        for (int dx : new int[]{-4, 4}) for (int dz : new int[]{-4, 4}) {
            int g = c.ground(x + dx, z + dz);
            if (g == Integer.MIN_VALUE) continue;
            c.fill(x + dx, g, z + dz, x + dx, g + 2, z + dz, "minecraft:oak_log");
            c.fill(x + dx - 2, g + 3, z + dz - 2, x + dx + 2, g + 3, z + dz + 2, "minecraft:oak_leaves[persistent=true]");
            c.fill(x + dx - 1, g + 4, z + dz - 1, x + dx + 1, g + 4, z + dz + 1, "minecraft:oak_leaves[persistent=true]");
        }
    }

    private static void field(Canvas c, int x, int z, int n) {
        String[] crops = {"minecraft:wheat[age=7]", "minecraft:carrots[age=7]", "minecraft:potatoes[age=7]", "minecraft:beetroots[age=3]"};
        for (int dx = -6; dx <= 6; dx++)
            for (int dz = -6; dz <= 6; dz++) {
                int g = c.ground(x + dx, z + dz);
                if (g == Integer.MIN_VALUE) continue;
                if (Math.abs(dx) == 6 || Math.abs(dz) == 6) c.set(x + dx, g, z + dz, "minecraft:oak_fence");
                else if (dx == 0) c.set(x + dx, g, z + dz, "minecraft:hay_block");
                else {
                    // O solo troca o topo do terreno; a plantação vai por cima.
                    c.set(x + dx, g - 1, z + dz, "minecraft:farmland[moisture=7]");
                    c.set(x + dx, g, z + dz, crops[n % crops.length]);
                }
            }
    }
}
