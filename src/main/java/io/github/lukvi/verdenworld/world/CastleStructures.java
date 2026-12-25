package io.github.lukvi.verdenworld.world;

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
 * Os quatro castelos dos reinos, com interiores percorríveis.
 * Dos livros: o Zigurate de Arenito e sua sala do trono (Flerin); o Castelo do Crepúsculo, seus
 * vitrais, piso em espiral e trono de ferro sobre três degraus (Jord); Partenon, o Palácio Branco,
 * com seis andares, biblioteca, adega e quarto de banho (Veroogh); os Muros de Terror e suas
 * masmorras (Nagdaar). Plantas, medidas e a disposição dos cômodos são adaptações de gameplay.
 *
 * <p>Diferente das outras construções, estes blocos substituem o que houver no lugar, inclusive com
 * ar, e as demais construções não entram na área reservada de cada castelo.
 */
public final class CastleStructures {
    /** Separa o bloco do identificador da tabela de saque de um baú. */
    public static final String LOOT = "#loot=";

    public record Site(String location, String kingdom, String name, int dx, int dz, int halfX, int halfZ) { }

    public static final List<Site> SITES = List.of(
            new Site("flerin", "flerin", "Zigurate de Arenito", 72, -12, 58, 66),
            new Site("jord", "jord", "Castelo do Crepúsculo", 45, -55, 68, 72),
            new Site("veroogh", "veroogh", "Partenon, o Palácio Branco", 8, -45, 64, 58),
            new Site("muros_terror", "nagdaar", "Muros de Terror", 0, 0, 70, 62));

    private record Voxel(int x, int y, int z, String id) { }

    private record Key(VerdenTerrain terrain, String location) { }

    private static final Map<Key, Map<Long, List<Voxel>>> CACHE = new ConcurrentHashMap<>();

    private CastleStructures() { }

    /** Verdadeiro quando o ponto pertence a um castelo e nenhuma outra construção deve ocupá-lo. */
    public static boolean reserved(VerdenTerrain terrain, int x, int z) {
        for (Site site : SITES) {
            Location at = terrain.byId.get(site.location());
            if (at != null && Math.abs(x - at.x - site.dx()) <= site.halfX()
                    && Math.abs(z - at.z - site.dz()) <= site.halfZ()) return true;
        }
        return false;
    }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (Site site : SITES) {
            Location at = terrain.byId.get(site.location());
            if (at == null) continue;
            int cx = at.x + site.dx(), cz = at.z + site.dz();
            if (maxX < cx - site.halfX() || minX > cx + site.halfX()
                    || maxZ < cz - site.halfZ() || minZ > cz + site.halfZ()) continue;
            Map<Long, List<Voxel>> chunks = CACHE.computeIfAbsent(new Key(terrain, site.location()),
                    key -> build(terrain, site, cx, cz));
            for (int x = minX >> 4; x <= maxX >> 4; x++)
                for (int z = minZ >> 4; z <= maxZ >> 4; z++)
                    for (Voxel v : chunks.getOrDefault(key(x, z), List.of()))
                        if (v.x() >= minX && v.x() <= maxX && v.z() >= minZ && v.z() <= maxZ)
                            out.set(v.x(), v.y(), v.z(), v.id());
        }
    }

    private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    private static Map<Long, List<Voxel>> build(VerdenTerrain terrain, Site site, int cx, int cz) {
        Plan plan = new Plan();
        Column center = terrain.sample(cx, cz);
        int base = center.surface + 1;
        // Limpa o terreno da área e nivela o pátio antes de erguer o castelo.
        int hx = site.halfX(), hz = site.halfZ();
        for (int x = -hx; x <= hx; x++)
            for (int z = -hz; z <= hz; z++) {
                int surface = terrain.sample(cx + x, cz + z).surface;
                for (int y = surface + 1 - base; y < 0; y++) plan.set(x, y, z, "minecraft:stone");
                for (int y = 0; y <= Math.max(3, surface + 8 - base); y++) plan.set(x, y, z, "minecraft:air");
            }
        switch (site.kingdom()) {
            case "flerin" -> zigurate(plan);
            case "jord" -> jord(plan);
            case "veroogh" -> veroogh(plan);
            default -> nagdaar(plan);
        }
        Map<Long, List<Voxel>> chunks = new HashMap<>();
        plan.blocks.forEach((packed, id) -> {
            int x = cx + (int) ((packed >> 40) - 2048), y = base + (int) (((packed >> 20) & 0xfffff) - 2048);
            int z = cz + (int) ((packed & 0xfffff) - 2048);
            if (y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
                chunks.computeIfAbsent(key(x >> 4, z >> 4), k -> new ArrayList<>()).add(new Voxel(x, y, z, id));
        });
        return chunks;
    }

    // ------------------------------------------------------------------ pincel

    /** Planta em memória: aqui o último bloco desenhado vence, o que permite portas, vãos e escadas. */
    private static final class Plan {
        final Map<Long, String> blocks = new HashMap<>();

        void set(int x, int y, int z, String id) {
            blocks.put(((long) (x + 2048) << 40) | ((long) (y + 2048) << 20) | (z + 2048), id);
        }

        void box(int x0, int y0, int z0, int x1, int y1, int z1, String id) {
            for (int x = x0; x <= x1; x++)
                for (int y = y0; y <= y1; y++)
                    for (int z = z0; z <= z1; z++) set(x, y, z, id);
        }

        void walls(int x0, int y0, int z0, int x1, int y1, int z1, String id) {
            box(x0, y0, z0, x1, y1, z0, id);
            box(x0, y0, z1, x1, y1, z1, id);
            box(x0, y0, z0, x0, y1, z1, id);
            box(x1, y0, z0, x1, y1, z1, id);
        }
    }

    private record Look(String wall, String trim, String floor, String pillar, String roof, String glass,
                        String banner, String carpet, String wood, String lamp, String loot) { }

    // ------------------------------------------------------------------ cômodos

    private enum Room {
        STAIRS, LIBRARY, DINING, KITCHEN, ARMORY, BARRACKS, GUEST, ROYAL, BATH, CELLAR, WAR, STUDY, TREASURY, CHAPEL
    }

    private static void chandelier(Plan p, int x, int ceiling, int z, int drop) {
        for (int y = 1; y < drop; y++) p.set(x, ceiling - y, z, "minecraft:chain");
        p.set(x, ceiling - drop, z, "minecraft:lantern[hanging=true]");
    }

    private static void chest(Plan p, int x, int y, int z, String facing, String loot) {
        p.set(x, y, z, "minecraft:chest[facing=" + facing + "]" + LOOT + "verden_world:chests/" + loot);
    }

    private static void bed(Plan p, int x, int y, int z, String colour) {
        p.set(x, y, z, "minecraft:" + colour + "_bed[facing=north,part=head]");
        p.set(x, y, z + 1, "minecraft:" + colour + "_bed[facing=north,part=foot]");
    }

    /** Mobília de um cômodo. O retângulo é o espaço livre interno; y é o primeiro bloco sobre o piso. */
    private static void furnish(Plan p, Room room, int x0, int z0, int x1, int z1, int y, int height, Look look) {
        int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2;
        for (int x : new int[]{x0 + 2, x1 - 2}) for (int z : new int[]{z0 + 2, z1 - 2}) chandelier(p, x, y + height - 1, z, 2);
        switch (room) {
            case LIBRARY -> {
                for (int x = x0; x <= x1; x += 3) p.box(x, y, z0 + 2, x, y + 3, z1 - 2, "minecraft:bookshelf");
                p.box(x0, y, z0, x1, y + 3, z0, "minecraft:bookshelf");
                p.box(x0 + 1, y, mz, x1 - 1, y + 3, mz, "minecraft:air");
                p.set(mx, y, mz, "minecraft:lectern[facing=south]");
                chest(p, x1, y, z1, "west", "library");
            }
            case DINING -> {
                p.box(mx - 1, y, z0 + 2, mx, y, z1 - 2, look.wood() + "_slab[type=top]");
                for (int z = z0 + 2; z <= z1 - 2; z += 2) {
                    p.set(mx - 2, y, z, look.wood() + "_stairs[facing=west]");
                    p.set(mx + 1, y, z, look.wood() + "_stairs[facing=east]");
                    if (z % 4 == 0) p.set(mx, y + 1, z, "minecraft:candle[candles=3,lit=true]");
                }
            }
            case KITCHEN -> {
                for (int x = x0; x <= x1; x += 2) p.set(x, y, z0, x % 4 == 0 ? "minecraft:smoker[facing=south]" : "minecraft:furnace[facing=south]");
                p.set(x0, y, z1, "minecraft:water_cauldron[level=3]");
                p.box(mx - 2, y, mz, mx + 2, y, mz, look.wood() + "_slab[type=top]");
                p.box(x1, y, z0 + 2, x1, y + 1, z1 - 2, "minecraft:barrel");
                chest(p, x0 + 2, y, z1, "north", "kitchen");
            }
            case ARMORY -> {
                for (int x = x0; x <= x1; x += 3) {
                    p.set(x, y, z0, "minecraft:smithing_table");
                    p.set(x, y + 2, z0, "minecraft:iron_block");
                    p.set(x, y, z1, "minecraft:grindstone[face=floor]");
                }
                p.set(mx, y, mz, "minecraft:anvil");
                chest(p, x0, y, mz, "east", look.loot());
                chest(p, x1, y, mz, "west", look.loot());
            }
            case BARRACKS -> {
                for (int x = x0 + 1; x <= x1 - 1; x += 3) {
                    bed(p, x, y, z0, "brown");
                    bed(p, x, y, z1 - 1, "brown");
                    p.set(x + 1, y, z0, "minecraft:barrel");
                }
                chest(p, mx, y, mz, "south", "barracks");
            }
            case GUEST, ROYAL -> {
                String colour = room == Room.ROYAL ? "red" : "white";
                p.box(x0 + 1, y, z0 + 1, x1 - 1, y, z1 - 1, look.carpet());
                bed(p, mx, y, z0, colour);
                bed(p, mx + 1, y, z0, colour);
                p.box(x0, y, z0, x0, y + 2, z0 + 3, "minecraft:bookshelf");
                p.set(mx - 1, y, z0, "minecraft:lantern");
                chest(p, x1, y, z0, "west", room == Room.ROYAL ? "treasury" : "bedroom");
                p.set(mx, y, z1 - 2, look.wood() + "_slab[type=top]");
                p.set(mx, y, z1 - 3, look.wood() + "_stairs[facing=north]");
                if (room == Room.ROYAL) p.box(x1, y, mz, x1, y + height - 2, mz, look.banner());
            }
            case BATH -> {
                p.walls(mx - 3, y, mz - 3, mx + 3, y, mz + 3, "minecraft:smooth_quartz");
                p.box(mx - 2, y - 1, mz - 2, mx + 2, y - 1, mz + 2, "minecraft:prismarine_bricks");
                p.box(mx - 2, y, mz - 2, mx + 2, y, mz + 2, "minecraft:water");
                p.set(mx, y, mz + 3, "minecraft:smooth_quartz_slab");
                p.set(x0, y, z0, "minecraft:water_cauldron[level=3]");
                p.box(x1, y, z0, x1, y + 1, z0 + 2, "minecraft:barrel");
            }
            case CELLAR -> {
                for (int x = x0; x <= x1; x += 3) p.box(x, y, z0, x, y + 2, z1 - 2, "minecraft:barrel[facing=east]");
                p.box(x0, y, mz, x1, y + 2, mz, "minecraft:air");
                chest(p, x1, y, z1, "west", "cellar");
            }
            case WAR -> {
                p.box(mx - 3, y, mz - 2, mx + 3, y, mz + 2, look.wood() + "_slab[type=top]");
                p.set(mx, y, mz, "minecraft:cartography_table");
                for (int x = mx - 3; x <= mx + 3; x += 2) {
                    p.set(x, y, mz - 3, look.wood() + "_stairs[facing=north]");
                    p.set(x, y, mz + 3, look.wood() + "_stairs[facing=south]");
                }
                for (int x = x0; x <= x1; x += 4) p.box(x, y + 1, z0, x, y + height - 2, z0, look.banner());
                chest(p, x0, y, z1, "east", look.loot());
            }
            case STUDY -> {
                p.box(x0, y, z0, x1, y + 2, z0, "minecraft:bookshelf");
                p.set(mx, y, mz, "minecraft:lectern[facing=south]");
                p.set(mx + 2, y, mz, "minecraft:brewing_stand");
                p.set(mx - 2, y, mz, "minecraft:enchanting_table");
                chest(p, x1, y, z1, "west", "library");
            }
            case TREASURY -> {
                for (int x = x0 + 1; x <= x1 - 1; x += 3) {
                    chest(p, x, y, z0, "south", "treasury");
                    p.set(x, y, z1, "minecraft:gold_block");
                }
                p.set(mx, y, mz, "minecraft:amethyst_block");
            }
            case CHAPEL -> {
                p.box(mx, y, z0 + 2, mx, y, z1, look.carpet());
                p.set(mx, y, z0, "minecraft:gold_block");
                p.set(mx, y + 1, z0, "minecraft:candle[candles=4,lit=true]");
                for (int z = z0 + 3; z <= z1 - 1; z += 2) for (int x = x0 + 1; x <= x1 - 1; x++)
                    if (Math.abs(x - mx) > 1) p.set(x, y, z, look.wood() + "_stairs[facing=south]");
            }
            case STAIRS -> { }
        }
    }

    // ------------------------------------------------------------------ torre de menagem

    /**
     * Prédio de vários andares: corredor central, quartos dos dois lados, poço de escadas a sudoeste
     * e um salão do trono ocupando o norte dos dois primeiros andares.
     */
    private static void keep(Plan p, int halfX, int halfZ, int ground, int storey, Room[][] rooms, Look look) {
        int floors = rooms.length, top = ground + floors * storey;
        p.box(-halfX, ground - 1, -halfZ, halfX, ground - 1, halfZ, look.floor());
        p.box(-halfX, ground, -halfZ, halfX, top, halfZ, "minecraft:air");
        p.walls(-halfX, ground, -halfZ, halfX, top, halfZ, look.wall());
        for (int f = 0; f <= floors; f++) {
            int y = ground + f * storey - 1;
            if (f > 0) p.box(-halfX + 1, y, -halfZ + 1, halfX - 1, y, halfZ - 1, f == floors ? look.trim() : look.floor());
            p.walls(-halfX - 1, y, -halfZ - 1, halfX + 1, y, halfZ + 1, look.trim());
        }
        for (int f = 0; f < floors; f++) {
            int y = ground + f * storey, ceil = y + storey - 2;
            // Janelas altas e arqueadas em toda a fachada.
            for (int x = -halfX + 5; x <= halfX - 5; x += 7) for (int z : new int[]{-halfZ, halfZ}) window(p, x, y, z, true, storey, look);
            for (int z = -halfZ + 5; z <= halfZ - 5; z += 7) for (int x : new int[]{-halfX, halfX}) window(p, x, y, z, false, storey, look);
            // Corredor com colunas e duas portas por lado.
            int south = halfZ - 1, start = f < 2 ? -2 : -halfZ + 1, mid = (start + south) / 2;
            for (int x : new int[]{-5, 5}) p.box(x, y, start, x, ceil, south, look.wall());
            p.box(-4, y, start, 4, y, south, "minecraft:air");
            p.box(-1, y, start, 1, y, south, look.carpet());
            for (int z = start + 4; z < south; z += 8) {
                for (int x : new int[]{-4, 4}) p.box(x, y, z, x, ceil, z, look.pillar());
                chandelier(p, 0, ceil + 1, z, 2);
            }
            for (int side : new int[]{-1, 1}) {
                int inner = side * 6, outer = side * (halfX - 1);
                int x0 = Math.min(inner, outer), x1 = Math.max(inner, outer);
                p.box(x0, y, mid, x1, ceil, mid, look.wall());
                p.box(x0, y, start - 1, x1, ceil, start - 1, look.wall());
                for (int half = 0; half < 2; half++) {
                    int z0 = half == 0 ? start : mid + 1, z1 = half == 0 ? mid - 1 : south;
                    int door = (z0 + z1) / 2;
                    p.box(side * 5, y, door - 1, side * 5, y + 2, door + 1, "minecraft:air");
                    p.set(side * 5, y + 3, door, look.trim());
                    Room room = rooms[f][(side < 0 ? 0 : 1) * 2 + half];
                    furnish(p, room, x0, z0, x1, z1, y, storey, look);
                    // Nenhum móvel na frente da porta.
                    p.box(Math.min(side * 6, side * 7), y, door - 1, Math.max(side * 6, side * 7), y + 2, door + 1, "minecraft:air");
                }
            }
        }
        // Escadas no quarto sudoeste, alternando de sentido a cada andar.
        for (int f = 0; f + 1 < floors; f++) {
            int y = ground + f * storey;
            boolean goingSouth = f % 2 == 0;
            int x0 = goingSouth ? -halfX + 2 : -halfX + 6;
            int from = goingSouth ? halfZ - storey - 4 : halfZ - 4;
            flight(p, x0, x0 + 2, from, y, goingSouth ? 1 : -1, storey, look);
        }
    }

    /** Lance de escada: abre o piso de cima e deixa três blocos livres sobre cada degrau. */
    private static void flight(Plan p, int x0, int x1, int z, int y, int direction, int rise, Look look) {
        String stair = look.wood() + "_stairs[facing=" + (direction > 0 ? "south" : "north") + "]";
        for (int i = 0; i < rise; i++) {
            int step = z + i * direction;
            p.box(x0, y + i + 1, step, x1, y + i + 3, step, "minecraft:air");
            p.box(x0, y + i, step, x1, y + i, step, stair);
            if (i > 0) p.box(x0, y + i - 1, step, x1, y + i - 1, step, look.floor());
        }
    }

    private static void window(Plan p, int x, int y, int z, boolean alongX, int storey, Look look) {
        for (int i = 0; i <= 1; i++) {
            int wx = alongX ? x + i : x, wz = alongX ? z : z + i;
            p.box(wx, y + 1, wz, wx, y + storey - 3, wz, look.glass());
            p.set(wx, y + storey - 2, wz, look.trim());
        }
    }

    /** Salão do trono em dois andares: colunas, piso em espiral, trono elevado sobre três degraus. */
    private static void throneHall(Plan p, int halfX, int halfZ, int ground, int storey, Look look,
                                   String mosaicA, String mosaicB, String seat, String back) {
        int x0 = -halfX + 1, x1 = halfX - 1, z0 = -halfZ + 1, z1 = -4, ceil = ground + 2 * storey - 2;
        p.box(x0, ground, z0, x1, ceil, z1, "minecraft:air");
        p.box(x0, ground, -3, x1, ceil, -3, look.wall());
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            double radius = Math.hypot(x, z - (z0 + 6)), angle = Math.atan2(z - (z0 + 6), x);
            boolean arm = Math.floorMod((int) Math.floor(radius / 3.0 - angle * 2.0 / Math.PI), 2) == 0;
            p.set(x, ground - 1, z, arm ? mosaicA : mosaicB);
        }
        p.box(-3, ground, -3, 3, ground + 5, -3, "minecraft:air");
        p.box(-4, ground, -3, -4, ground + 6, -3, look.pillar());
        p.box(4, ground, -3, 4, ground + 6, -3, look.pillar());
        p.box(-4, ground + 6, -3, 4, ground + 6, -3, look.trim());
        for (int z = z0 + 5; z <= z1 - 3; z += 7) {
            for (int x : new int[]{-halfX + 7, -8, 8, halfX - 7}) {
                p.box(x, ground, z, x, ceil, z, look.pillar());
                p.set(x, ground + 4, z + 1, look.lamp());
            }
            chandelier(p, 0, ceil + 1, z + 3, 5);
            p.box(x0, ground + 1, z, x0, ceil - 1, z + 2, look.banner());
            p.box(x1, ground + 1, z, x1, ceil - 1, z + 2, look.banner());
        }
        p.box(-1, ground, z0 + 9, 1, ground, z1, look.carpet());
        for (int step = 0; step < 3; step++)
            p.box(-7 + step, ground + step, z0, 7 - step, ground + step, z0 + 8 - step * 2, look.trim());
        p.box(-1, ground + 3, z0 + 2, 1, ground + 3, z0 + 2, back);
        p.set(0, ground + 3, z0 + 2, seat);
        p.box(-1, ground + 3, z0 + 1, 1, ground + 7, z0 + 1, back);
        for (int x : new int[]{-4, 4}) {
            p.box(x, ground + 3, z0 + 1, x, ground + 8, z0 + 1, look.pillar());
            p.set(x, ground + 9, z0 + 1, "minecraft:lantern");
        }
    }

    /** Torre redonda com escada em caracol de lajes e mirante no alto. */
    private static void tower(Plan p, int cx, int cz, int ground, int radius, int height, Look look, int doorX, int doorZ) {
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
            double d = Math.hypot(x, z);
            if (d > radius + 0.4) continue;
            boolean edge = d > radius - 1.1;
            p.set(cx + x, ground - 1, cz + z, look.floor());
            p.box(cx + x, ground, cz + z, cx + x, ground + height, cz + z, edge ? look.wall() : "minecraft:air");
            p.set(cx + x, ground + height + 1, cz + z, edge && Math.floorMod(x + z, 2) == 0 ? look.wall() : "minecraft:air");
            if (!edge) p.set(cx + x, ground + height, cz + z, look.floor());
        }
        for (int y = ground + 4; y < ground + height - 3; y += 6)
            for (int[] side : new int[][]{{radius, 0}, {-radius, 0}, {0, radius}, {0, -radius}})
                p.box(cx + side[0], y, cz + side[1], cx + side[0], y + 2, cz + side[1], look.glass());
        int[][] ring = {{-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {2, -1}, {2, 0}, {2, 1},
                {2, 2}, {1, 2}, {0, 2}, {-1, 2}, {-2, 2}, {-2, 1}, {-2, 0}, {-2, -1}};
        p.box(cx, ground, cz, cx, ground + height - 1, cz, look.pillar());
        for (int step = 0; step <= height * 2 - 1; step++) {
            int[] at = ring[step % ring.length];
            int y = ground + step / 2;
            for (int[] o : new int[][]{{0, 0}, {Integer.signum(at[0]), 0}, {0, Integer.signum(at[1])}}) {
                int x = cx + at[0] + o[0], z = cz + at[1] + o[1];
                p.box(x, y + 1, z, x, y + 3, z, "minecraft:air");
                p.set(x, y, z, look.wood() + "_slab[type=" + (step % 2 == 0 ? "bottom" : "top") + "]");
            }
            if (step % 16 == 8) p.set(cx, y + 2, cz, "minecraft:sea_lantern");
        }
        p.box(cx + doorX * (radius - 1) - 1, ground, cz + doorZ * (radius - 1) - 1,
                cx + doorX * radius + 1, ground + 3, cz + doorZ * radius + 1, "minecraft:air");
        p.set(cx, ground + height + 1, cz, look.pillar());
        p.set(cx, ground + height + 2, cz, "minecraft:lantern");
    }

    private static void cone(Plan p, int cx, int cz, int y, int radius, String roof) {
        for (int layer = 0; layer <= radius * 2; layer++) {
            double r = radius + 1 - layer / 2.0;
            for (int x = -radius - 1; x <= radius + 1; x++) for (int z = -radius - 1; z <= radius + 1; z++) {
                double d = Math.hypot(x, z);
                if (d <= r && d > r - 1.6) p.set(cx + x, y + layer, cz + z, roof);
            }
        }
    }

    /** Muralha de cinco blocos de espessura com passadiço, ameias, escadas e portão ao sul. */
    private static void curtain(Plan p, int halfX, int halfZ, int ground, int height, Look look) {
        for (int i = 0; i < 4; i++) {
            int inset = i;
            boolean parapet = i == 0 || i == 3;
            p.walls(-halfX + inset, ground, -halfZ + inset, halfX - inset, ground + height - 1, halfZ - inset, look.wall());
            if (parapet && i == 0)
                for (int x = -halfX; x <= halfX; x += 3) for (int z : new int[]{-halfZ, halfZ}) p.box(x, ground + height, z, x, ground + height + 1, z, look.wall());
            if (parapet && i == 0)
                for (int z = -halfZ; z <= halfZ; z += 3) for (int x : new int[]{-halfX, halfX}) p.box(x, ground + height, z, x, ground + height + 1, z, look.wall());
        }
        p.box(-4, ground, halfZ - 4, 4, ground + 6, halfZ, "minecraft:air");
        p.box(-5, ground, halfZ, 5, ground + 8, halfZ, look.trim());
        p.box(-4, ground, halfZ, 4, ground + 6, halfZ, "minecraft:air");
        for (int x = -4; x <= 4; x++) p.box(x, ground + 6, halfZ - 2, x, ground + 6, halfZ - 2, "minecraft:iron_bars[east=true,west=true]");
        for (int x : new int[]{-6, 6}) p.box(x, ground + 2, halfZ + 1, x, ground + 6, halfZ + 1, look.banner());
        // Subida ao passadiço, encostada por dentro na muralha oeste.
        for (int i = 0; i < height; i++) {
            p.box(-halfX + 4, ground + i, -i, -halfX + 5, ground + i, -i, look.wood() + "_stairs[facing=north]");
            p.box(-halfX + 4, ground, -i, -halfX + 5, ground + i - 1, -i, look.wall());
        }
        p.box(-halfX + 4, ground + height - 1, -height - 2, -halfX + 5, ground + height - 1, -height, look.wall());
    }

    /** Masmorra sob o piso térreo, com celas gradeadas dos dois lados e escada de acesso. */
    private static void dungeon(Plan p, int halfX, int halfZ, int ground, Look look) {
        int floor = ground - 8;
        p.box(-halfX, floor - 1, -halfZ, halfX, ground - 2, halfZ, "minecraft:cobbled_deepslate");
        p.box(-halfX + 2, floor, -halfZ + 2, halfX - 2, floor + 4, halfZ - 2, "minecraft:air");
        for (int z = -halfZ + 8; z <= halfZ - 14; z += 7) for (int side : new int[]{-1, 1}) {
            int front = side * 8, back = side * (halfX - 2);
            p.box(Math.min(front, back), floor, z, Math.max(front, back), floor + 4, z, look.wall());
            for (int dz = 1; dz <= 6; dz++) if (dz != 3) p.box(front, floor, z + dz, front, floor + 3, z + dz, "minecraft:iron_bars[north=true,south=true]");
            p.set(side * (halfX - 3), floor, z + 2, "minecraft:hay_block");
            p.set(side * (halfX - 3), floor, z + 5, "minecraft:cauldron");
        }
        for (int z = -halfZ + 6; z <= halfZ - 6; z += 8) {
            p.set(0, floor + 4, z, "minecraft:soul_lantern[hanging=true]");
            for (int x : new int[]{-6, 6}) p.box(x, floor, z, x, floor + 4, z, look.pillar());
        }
        chest(p, -2, floor, -halfZ + 2, "south", "dungeon");
        // Escada descendo a partir do térreo, ao fundo do quarto sudeste.
        String stair = look.wood() + "_stairs[facing=north]";
        for (int i = 0; i < 8; i++) {
            int z = halfZ - 11 + i;
            p.box(halfX - 5, floor + i, z, halfX - 3, floor + i + 3, z, "minecraft:air");
            p.box(halfX - 5, floor + i - 1, z, halfX - 3, floor + i - 1, z, "minecraft:cobbled_deepslate");
        }
        for (int i = 0; i < 8; i++) p.box(halfX - 5, floor + i, halfZ - 4 - i, halfX - 3, floor + i, halfZ - 4 - i, stair);
        for (int i = 0; i < 8; i++) p.box(halfX - 5, floor + i + 1, halfZ - 4 - i, halfX - 3, floor + i + 3, halfZ - 4 - i, "minecraft:air");
    }

    private static void entrance(Plan p, int halfZ, int ground, Look look) {
        p.box(-4, ground, halfZ - 1, 4, ground + 6, halfZ + 1, "minecraft:air");
        for (int x : new int[]{-5, 5}) {
            p.box(x, ground, halfZ + 1, x, ground + 8, halfZ + 1, look.pillar());
            p.set(x, ground + 9, halfZ + 1, "minecraft:lantern");
        }
        p.box(-5, ground + 7, halfZ, 5, ground + 8, halfZ + 1, look.trim());
    }

    // ------------------------------------------------------------------ os quatro castelos

    /** Jord: pedra negra no alto de uma colina, torres pontiagudas e vitrais vermelhos e púrpura. */
    private static void jord(Plan p) {
        Look look = new Look("minecraft:polished_blackstone_bricks", "minecraft:chiseled_polished_blackstone",
                "minecraft:deepslate_tiles", "minecraft:polished_basalt", "minecraft:blackstone",
                "minecraft:red_stained_glass", "minecraft:purple_wool", "minecraft:red_carpet",
                "minecraft:dark_oak", "minecraft:soul_lantern", "armory_jord");
        int hill = 12;
        for (int level = 0; level < hill; level++) {
            int grow = (hill - 1 - level);
            p.box(-52 - grow, level, -50 - grow, 52 + grow, level, 46 + grow, level % 3 == 0 ? "minecraft:deepslate" : "minecraft:stone");
        }
        // Escadaria monumental pela face sul.
        for (int i = 0; i < hill; i++) {
            int z = 46 + hill - i;
            p.box(-6, i + 1, z, 6, i + 14, z, "minecraft:air");
            p.box(-6, i, z, 6, i, z, "minecraft:polished_blackstone_brick_stairs[facing=north]");
        }
        Room[][] rooms = {
                {Room.STAIRS, Room.DINING, Room.ARMORY, Room.KITCHEN},
                {Room.STAIRS, Room.LIBRARY, Room.WAR, Room.STUDY},
                {Room.STAIRS, Room.GUEST, Room.ROYAL, Room.TREASURY}};
        curtain(p, 50, 46, hill, 10, look);
        keep(p, 30, 32, hill, 8, rooms, look);
        dungeon(p, 30, 32, hill, look);
        throneHall(p, 30, 32, hill, 8, look, "minecraft:polished_blackstone", "minecraft:deepslate_tiles",
                "minecraft:polished_blackstone_stairs[facing=north]", "minecraft:iron_block");
        entrance(p, 32, hill, look);
        // Alternam-se vitrais púrpura sobre os vermelhos.
        for (int f = 0; f < 3; f++) for (int x = -25; x <= 25; x += 14) for (int z : new int[]{-32, 32})
            if (Math.abs(x) > 6 || z < 0) p.box(x, hill + f * 8 + 1, z, x + 1, hill + f * 8 + 5, z, "minecraft:purple_stained_glass");
        // Sacada do rei, voltada para a cidade.
        p.box(-8, hill + 15, 33, 8, hill + 15, 37, look.trim());
        for (int x = -8; x <= 8; x++) p.set(x, hill + 16, 37, "minecraft:polished_blackstone_brick_wall");
        p.box(-1, hill + 16, 32, 1, hill + 18, 32, "minecraft:air");
        // Estátuas de guerreiros guardando o corredor.
        for (int x : new int[]{-3, 3}) {
            p.set(x, hill, 2, look.trim());
            p.set(x, hill + 1, 2, "minecraft:waxed_weathered_cut_copper");
            p.set(x, hill + 2, 2, "minecraft:waxed_exposed_copper");
        }
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tower(p, sx * 36, sz * 34, hill, 6, sz < 0 ? 44 : 36, look, -sx, 0);
            cone(p, sx * 36, sz * 34, hill + (sz < 0 ? 46 : 38), 6, look.roof());
            // Gárgulas sobre a torre de menagem.
            p.set(sx * 31, hill + 23, sz * 33, "minecraft:polished_blackstone_brick_wall");
            p.set(sx * 31, hill + 24, sz * 33, "minecraft:wither_skeleton_skull");
        }
        for (int layer = 0; layer <= 14; layer++)
            p.walls(-28 + layer * 2, hill + 24 + layer, -30 + layer * 2, 28 - layer * 2, hill + 24 + layer, 30 - layer * 2, look.roof());
    }

    /** Veroogh: pedra clara quase branca, seis andares, bandeiras roxas e grandes janelas. */
    private static void veroogh(Plan p) {
        Look look = new Look("minecraft:quartz_bricks", "minecraft:smooth_quartz", "minecraft:polished_diorite",
                "minecraft:quartz_pillar", "minecraft:smooth_quartz", "minecraft:light_blue_stained_glass",
                "minecraft:purple_wool", "minecraft:purple_carpet", "minecraft:spruce", "minecraft:lantern",
                "armory_veroogh");
        Room[][] rooms = {
                {Room.STAIRS, Room.DINING, Room.ARMORY, Room.KITCHEN},
                {Room.STAIRS, Room.LIBRARY, Room.WAR, Room.STUDY},
                {Room.STAIRS, Room.CHAPEL, Room.CELLAR, Room.BARRACKS},
                {Room.STAIRS, Room.GUEST, Room.GUEST, Room.BATH},
                {Room.STAIRS, Room.ROYAL, Room.TREASURY, Room.LIBRARY},
                {Room.STAIRS, Room.GUEST, Room.GUEST, Room.BATH}};
        p.box(-64, -1, -58, 64, -1, 58, "minecraft:polished_diorite");
        curtain(p, 58, 52, 0, 8, look);
        keep(p, 30, 32, 0, 7, rooms, look);
        dungeon(p, 30, 32, 0, look);
        throneHall(p, 30, 32, 0, 7, look, "minecraft:polished_diorite", "minecraft:smooth_quartz",
                "minecraft:quartz_stairs[facing=north]", "minecraft:amethyst_block");
        entrance(p, 32, 0, look);
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tower(p, sx * 36, sz * 34, 0, 6, 54, look, -sx, 0);
            cone(p, sx * 36, sz * 34, 56, 6, "minecraft:purpur_block");
        }
        for (int x = -24; x <= 24; x += 12) p.box(x, 22, 33, x + 2, 36, 33, look.banner());
        for (int x = -30; x <= 30; x += 3) for (int z : new int[]{-32, 32}) p.set(x, 43, z, look.wall());
    }

    /** Nagdaar: paredes imensas de pedra cinzenta e negra, corredores de tochas e masmorra. */
    private static void nagdaar(Plan p) {
        Look look = new Look("minecraft:stone_bricks", "minecraft:polished_blackstone_bricks", "minecraft:polished_andesite",
                "minecraft:polished_deepslate", "minecraft:deepslate_tiles", "minecraft:gray_stained_glass",
                "minecraft:green_wool", "minecraft:gray_carpet", "minecraft:dark_oak", "minecraft:lantern",
                "armory_nagdaar");
        Room[][] rooms = {
                {Room.STAIRS, Room.BARRACKS, Room.ARMORY, Room.KITCHEN},
                {Room.STAIRS, Room.DINING, Room.WAR, Room.BARRACKS},
                {Room.STAIRS, Room.ROYAL, Room.GUEST, Room.TREASURY}};
        curtain(p, 66, 58, 0, 18, look);
        keep(p, 32, 32, 0, 7, rooms, look);
        dungeon(p, 32, 32, 0, look);
        throneHall(p, 32, 32, 0, 7, look, "minecraft:polished_andesite", "minecraft:blackstone",
                "minecraft:blackstone_stairs[facing=north]", "minecraft:gilded_blackstone");
        entrance(p, 32, 0, look);
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tower(p, sx * 39, sz * 36, 0, 7, 40, look, -sx, 0);
            tower(p, sx * 62, sz * 54, 0, 6, 28, look, -sx, 0);
        }
        for (int x = -30; x <= 30; x += 3) for (int z : new int[]{-32, 32}) p.set(x, 21, z, look.wall());
        p.box(-4, -1, 33, 4, -1, 62, "minecraft:polished_blackstone");
        for (int z = 38; z <= 52; z += 7) for (int x : new int[]{-6, 6}) {
            p.box(x, 0, z, x, 1, z, "minecraft:dark_oak_fence");
            p.set(x, 2, z, "minecraft:lantern");
        }
    }

    /** Flerin: zigurate de arenito em cinco terraços, com a sala do trono no topo. */
    private static void zigurate(Plan p) {
        Look look = new Look("minecraft:cut_sandstone", "minecraft:chiseled_sandstone", "minecraft:smooth_sandstone",
                "minecraft:quartz_pillar", "minecraft:smooth_red_sandstone", "minecraft:yellow_stained_glass",
                "minecraft:yellow_wool", "minecraft:orange_carpet", "minecraft:acacia", "minecraft:lantern",
                "armory_flerin");
        int[] half = {48, 40, 32, 24, 18};
        int storey = 8;
        for (int level = 0; level < half.length; level++) {
            int r = half[level], y = level * storey;
            p.box(-r, y - 1, -r, r, y - 1, r, look.floor());
            p.box(-r, y, -r, r, y + storey - 2, r, "minecraft:air");
            p.walls(-r, y, -r, r, y + storey - 2, r, "minecraft:mud_bricks");
            p.walls(-r, y + storey - 2, -r, r, y + storey - 2, r, look.trim());
            p.box(-r, y + storey - 1, -r, r, y + storey - 1, r, look.floor());
            p.walls(-r, y + storey, -r, r, y + storey, r, look.wall());
            for (int i = -r + 6; i <= r - 6; i += 8) for (int side : new int[]{-r, r}) {
                if (level > 0 || side < 0 || Math.abs(i) > 6) p.box(i, y + 2, side, i + 1, y + 4, side, "minecraft:air");
                p.box(side, y + 2, i, side, y + 4, i + 1, "minecraft:air");
            }
            for (int x = -r + 8; x <= r - 8; x += 10) for (int z = -r + 8; z <= r - 8; z += 10) {
                p.box(x, y, z, x, y + storey - 2, z, look.pillar());
                p.set(x + 1, y + 3, z, "minecraft:lantern");
            }
        }
        // Térreo: salão de audiências, cozinha, guarda e adega.
        for (int side : new int[]{-1, 1}) {
            p.box(side * 20, 0, -46, side * 20, 6, 46, look.wall());
            p.box(side * 21, 0, 0, side * 46, 6, 0, look.wall());
            for (int z : new int[]{-36, -12, 12, 36}) p.box(side * 20, 0, z - 1, side * 20, 3, z + 1, "minecraft:air");
        }
        furnish(p, Room.ARMORY, -46, 14, -26, 44, 0, 8, look);
        furnish(p, Room.DINING, 24, 14, 44, 44, 0, 8, look);
        furnish(p, Room.KITCHEN, 24, -44, 44, -24, 0, 8, look);
        furnish(p, Room.BARRACKS, -44, -44, -24, -24, 0, 8, look);
        p.box(-3, 0, -30, 3, 0, 47, look.carpet());
        // Biblioteca dos Mubarak, Alto Comando e aposentos.
        furnish(p, Room.LIBRARY, 6, -36, 36, -8, 8, 8, look);
        furnish(p, Room.STUDY, 6, 8, 36, 36, 8, 8, look);
        furnish(p, Room.WAR, -2, -28, 28, -4, 16, 8, look);
        furnish(p, Room.GUEST, 8, 6, 28, 28, 16, 8, look);
        furnish(p, Room.ROYAL, 4, -22, 22, -4, 24, 8, look);
        furnish(p, Room.BATH, 4, 4, 22, 22, 24, 8, look);
        // Escada interna em zigue-zague, no canto sudoeste do núcleo.
        for (int level = 0; level + 1 < half.length; level++) {
            boolean goingSouth = level % 2 == 0;
            int x0 = goingSouth ? -16 : -12, from = goingSouth ? 2 : 9;
            p.box(x0, level * storey, from - 1, x0 + 2, level * storey + 2, from - 1, "minecraft:air");
            flight(p, x0, x0 + 2, from, level * storey, goingSouth ? 1 : -1, storey, look);
        }
        // Sala do trono: pedestal de mármore, trono de pedra branca e ouro, tapeçarias douradas.
        int top = 4 * storey;
        p.box(-5, top, -16, 5, top, -10, "minecraft:polished_diorite");
        p.box(-3, top + 1, -16, 3, top + 1, -13, "minecraft:smooth_quartz");
        p.set(0, top + 2, -14, "minecraft:quartz_stairs[facing=north]");
        p.box(-1, top + 2, -15, 1, top + 5, -15, "minecraft:smooth_quartz");
        p.set(0, top + 6, -15, "minecraft:gold_block");
        for (int x : new int[]{-1, 1}) p.set(x, top + 2, -14, "minecraft:gold_block");
        p.box(-1, top, -9, 1, top, 16, look.carpet());
        for (int x : new int[]{-17, 17}) for (int z = -14; z <= 10; z += 8) p.box(x, top + 1, z, x, top + 5, z + 2, look.banner());
        // Entrada sul e escadaria.
        p.box(-4, 0, 48, 4, 6, 48, "minecraft:air");
        for (int x : new int[]{-6, 6}) {
            p.box(x, 0, 49, x, 8, 49, look.pillar());
            p.set(x, 9, 49, "minecraft:gold_block");
        }
        for (int x = -56; x <= 56; x++) for (int z : new int[]{-64, 64}) if (z < 0 || Math.abs(x) > 8) p.box(x, 0, z, x, 3, z, look.wall());
        for (int z = -64; z <= 64; z++) for (int x : new int[]{-56, 56}) p.box(x, 0, z, x, 3, z, look.wall());
        p.box(-3, -1, 49, 3, -1, 66, "minecraft:smooth_sandstone");
    }
}
