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
            new Site("veroogh", "veroogh", "Partenon, o Palácio Branco", 8, -45, 88, 76),
            new Site("nagdaar", "nagdaar", "Muros de Terror", 0, 0, 70, 62));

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
        final List<Chamber> chambers = new ArrayList<>();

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
        STAIRS, LIBRARY, DINING, KITCHEN, ARMORY, BARRACKS, GUEST, ROYAL, BATH, CELLAR, WAR, STUDY, TREASURY, CHAPEL,
        LOUNGE, GALLERY, DRESSING, ASSEMBLY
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
            case LOUNGE -> {
                p.box(mx - 2, y, mz - 2, mx + 2, y, mz + 2, look.carpet());
                p.box(mx - 2, y, z0, mx + 2, y + 3, z0, "minecraft:bricks");
                p.box(mx - 1, y, z0, mx + 1, y + 1, z0, "minecraft:air");
                p.set(mx, y, z0, "minecraft:campfire[lit=true]");
                for (int x = mx - 3; x <= mx + 3; x += 6) for (int z = mz - 1; z <= mz + 1; z++)
                    p.set(x, y, z, look.wood() + "_stairs[facing=" + (x < mx ? "west" : "east") + "]");
                p.set(x0, y, z1, "minecraft:flowering_azalea");
                p.set(x1, y, z1, "minecraft:flowering_azalea");
                // Salas amplas ganham mais mesas e poltronas.
                for (int x = x0 + 3; x <= x1 - 3; x += 8) for (int z = z0 + 5; z <= z1 - 3; z += 8) {
                    if (Math.abs(x - mx) < 6 && Math.abs(z - mz) < 6) continue;
                    p.box(x - 1, y, z - 1, x + 1, y, z + 1, look.carpet());
                    p.set(x, y, z, look.wood() + "_fence");
                    p.set(x, y + 1, z, look.wood() + "_pressure_plate");
                    p.set(x - 2, y, z, look.wood() + "_stairs[facing=west]");
                    p.set(x + 2, y, z, look.wood() + "_stairs[facing=east]");
                }
                chest(p, x1, y, z0, "west", "bedroom");
            }
            case GALLERY -> {
                String[] art = {"red", "blue", "green", "purple", "orange", "cyan"};
                for (int x = x0 + 1, n = 0; x + 2 <= x1; x += 5, n++) {
                    p.box(x, y + 1, z0 - 1, x + 2, y + 4, z0 - 1, "minecraft:gold_block");
                    p.box(x + 1, y + 2, z0 - 1, x + 1, y + 3, z0 - 1, "minecraft:" + art[n % art.length] + "_glazed_terracotta");
                }
                for (int x = x0 + 2; x <= x1 - 2; x += 5) {
                    p.set(x, y, mz, "minecraft:chiseled_stone_bricks");
                    p.set(x, y + 1, mz, "minecraft:flower_pot");
                }
                chest(p, x0, y, z1, "east", "curios");
            }
            case DRESSING -> {
                p.box(x0, y, z0, x0, y + 2, z1 - 3, "minecraft:barrel[facing=east]");
                p.box(x1, y, z0 + 1, x1, y + 2, z0 + 3, "minecraft:light_blue_stained_glass_pane[north=true,south=true]");
                p.box(mx - 2, y, mz - 2, mx + 2, y, mz + 2, look.carpet());
                p.set(mx, y, z0, "minecraft:loom");
                chest(p, x1, y, z1, "west", "bedroom");
            }
            case ASSEMBLY -> {
                p.box(mx - 1, y, z0 + 5, mx + 1, y, z1, look.carpet());
                p.box(mx - 4, y, z0 + 1, mx + 4, y, z0 + 2, look.trim());
                p.set(mx, y + 1, z0 + 2, "minecraft:lectern[facing=south]");
                for (int z = z0 + 7; z <= z1 - 3; z += 3) for (int x = x0 + 2; x <= x1 - 2; x++)
                    if (Math.abs(x - mx) > 2) p.set(x, y, z, look.wood() + "_stairs[facing=south]");
                for (int x = x0 + 2; x <= x1 - 2; x += 8) p.box(x, y + 1, z0, x, y + height - 2, z0, look.banner());
            }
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

    // ------------------------------------------------------------------ salas, andares e escadas

    /** Um cômodo do castelo, em coordenadas relativas; serve às verificações. */
    record Chamber(String name, int x0, int y, int z0, int x1, int z1) { }

    /** Os cômodos do castelo, com o nome de cada um. */
    static List<Chamber> chambers(VerdenTerrain terrain, Site site) {
        Plan plan = new Plan();
        switch (site.kingdom()) {
            case "flerin" -> zigurate(plan);
            case "jord" -> jord(plan);
            case "veroogh" -> veroogh(plan);
            default -> nagdaar(plan);
        }
        return plan.chambers;
    }

    /**
     * Cômodo murado de interior (x0..x1, z0..z1), com portas nos lados indicados (N, S, L, O)
     * e a mobília do tipo. O piso é o do andar.
     */
    private static void room(Plan p, String name, Room type, int x0, int z0, int x1, int z1, int y, int storey,
                             String doors, Look look) {
        int ceil = y + storey - 2;
        p.box(x0 - 1, y, z0 - 1, x1 + 1, ceil, z0 - 1, look.wall());
        p.box(x0 - 1, y, z1 + 1, x1 + 1, ceil, z1 + 1, look.wall());
        p.box(x0 - 1, y, z0 - 1, x0 - 1, ceil, z1 + 1, look.wall());
        p.box(x1 + 1, y, z0 - 1, x1 + 1, ceil, z1 + 1, look.wall());
        p.box(x0, y, z0, x1, ceil, z1, "minecraft:air");
        furnish(p, type, x0, z0, x1, z1, y, storey, look);
        for (char door : doors.toCharArray()) door(p, door, x0, z0, x1, z1, y, look);
        p.chambers.add(new Chamber(name, x0, y, z0, x1, z1));
    }

    /** Porta de três blocos no meio de um lado, com moldura e passagem livre dos dois lados. */
    private static void door(Plan p, char side, int x0, int z0, int x1, int z1, int y, Look look) {
        int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2;
        switch (side) {
            case 'N' -> passage(p, mx - 1, z0 - 2, mx + 1, z0 + 1, y, look);
            case 'S' -> passage(p, mx - 1, z1 - 1, mx + 1, z1 + 2, y, look);
            case 'O' -> passage(p, x0 - 2, mz - 1, x0 + 1, mz + 1, y, look);
            default -> passage(p, x1 - 1, mz - 1, x1 + 2, mz + 1, y, look);
        }
    }

    private static void passage(Plan p, int x0, int z0, int x1, int z1, int y, Look look) {
        p.box(x0, y, z0, x1, y + 3, z1, "minecraft:air");
        p.box(x0, y - 1, z0, x1, y - 1, z1, look.floor());
    }

    /**
     * Escada em U dentro de um poço de 7 x 8: patamar de chegada ao norte, um lance desce ao sul
     * pela esquerda e o outro volta pela direita. Liga {@code floors} andares a partir de y.
     */
    private static void stairwell(Plan p, int x0, int z0, int y, int storey, int floors, Look look) {
        int half = storey / 2, run = z0 + 2, south = run + half;
        for (int f = 0; f < floors; f++) {
            int base = y + f * storey;
            p.box(x0, base, z0, x0 + 6, base + storey - 2, z0 + 1, "minecraft:air");
            p.box(x0, base - 1, z0, x0 + 6, base - 1, z0 + 1, look.floor());
            if (f + 1 == floors) break;
            p.box(x0 + 3, base, run, x0 + 3, base + storey - 1, south - 1, look.wall());
            p.box(x0, base + half, south, x0 + 6, base + storey - 1, south + 1, "minecraft:air");
            p.box(x0, base + half - 1, south, x0 + 6, base + half - 1, south + 1, look.floor());
            for (int i = 0; i < half; i++) {
                int zw = run + i, ze = south - 1 - i;
                p.box(x0, base + i + 1, zw, x0 + 2, base + i + 3, zw, "minecraft:air");
                p.box(x0, base + i, zw, x0 + 2, base + i, zw, look.wood() + "_stairs[facing=south]");
                p.box(x0 + 4, base + half + i + 1, ze, x0 + 6, base + half + i + 3, ze, "minecraft:air");
                p.box(x0 + 4, base + half + i, ze, x0 + 6, base + half + i, ze, look.wood() + "_stairs[facing=north]");
            }
            p.set(x0 + 3, base + storey - 1, south, "minecraft:lantern[hanging=true]");
        }
    }

    /** Volume de um prédio: paredes externas, um piso por andar, cimalhas e janelas altas. */
    private static void block(Plan p, int x0, int z0, int x1, int z1, int y, int storey, int floors, int bay, Look look) {
        int top = y + floors * storey;
        p.box(x0, y - 1, z0, x1, y - 1, z1, look.floor());
        p.box(x0, y, z0, x1, top, z1, "minecraft:air");
        p.walls(x0, y, z0, x1, top, z1, look.wall());
        for (int f = 1; f <= floors; f++) {
            int slab = y + f * storey - 1;
            p.box(x0 + 1, slab, z0 + 1, x1 - 1, slab, z1 - 1, look.floor());
            p.walls(x0 - 1, slab, z0 - 1, x1 + 1, slab, z1 + 1, look.trim());
        }
        for (int f = 0; f < floors; f++) {
            int base = y + f * storey;
            for (int x = x0 + bay / 2 + 1; x < x1 - 2; x += bay) {
                arched(p, x, base, z0, true, storey, look);
                arched(p, x, base, z1, true, storey, look);
            }
            for (int z = z0 + bay / 2 + 1; z < z1 - 2; z += bay) {
                arched(p, x0, base, z, false, storey, look);
                arched(p, x1, base, z, false, storey, look);
            }
        }
    }

    /** Janela arqueada de três blocos, com o do meio mais alto. */
    private static void arched(Plan p, int x, int y, int z, boolean alongX, int storey, Look look) {
        for (int i = 0; i < 3; i++) {
            int wx = alongX ? x + i : x, wz = alongX ? z : z + i;
            p.box(wx, y + 1, wz, wx, y + storey - (i == 1 ? 3 : 4), wz, look.glass());
            p.set(wx, y + storey - (i == 1 ? 2 : 3), wz, look.trim());
        }
    }

    /** Telhado em degraus que fecha o topo de um volume, com beiral. */
    private static void pitched(Plan p, int x0, int z0, int x1, int z1, int y, int max, String roof) {
        for (int layer = 0; layer <= max; layer++) {
            int ax = x0 - 1 + layer * 2, bx = x1 + 1 - layer * 2, az = z0 - 1 + layer * 2, bz = z1 + 1 - layer * 2;
            if (ax > bx || az > bz) return;
            if (layer == max) p.box(ax, y + layer, az, bx, y + layer, bz, roof);
            else {
                p.walls(ax, y + layer, az, bx, y + layer, bz, roof);
                p.walls(ax + 1, y + layer, az + 1, bx - 1, y + layer, bz - 1, roof);
            }
        }
    }

    // ------------------------------------------------------------------ Partenon, o Palácio Branco

    /**
     * Partenon: pedra clara, torres, bandeiras roxas, janelas arqueadas, corredores de mármore com
     * tapeçarias e pinturas, salão do trono de teto pintado e chão espelhado, trono de prata e
     * cristal e, no sexto andar, os muitos quartos de hóspedes com quarto de banho, adega e biblioteca.
     */
    private static void veroogh(Plan p) {
        Look look = new Look("minecraft:calcite", "minecraft:smooth_quartz", "minecraft:polished_diorite",
                "minecraft:quartz_pillar", "minecraft:purpur_block", "minecraft:light_blue_stained_glass",
                "minecraft:purple_wool", "minecraft:purple_carpet", "minecraft:spruce", "minecraft:lantern",
                "armory_veroogh");
        int storey = 8, floors = 7;
        block(p, -72, -56, 72, 44, 0, storey, floors, 9, look);
        for (int f = 0; f < floors; f++) {
            int y = f * storey, ceil = y + storey - 2;
            for (int side : new int[]{-1, 1}) {
                // Parede entre o corpo central e a ala, e o corredor de mármore da ala.
                p.box(side * 25, y, -55, side * 25, ceil, 43, look.wall());
                p.box(side * 44, y, -55, side * 44, ceil, 43, look.wall());
                p.box(side * 50, y, -55, side * 50, ceil, 43, look.wall());
                p.box(side * 47, y, -54, side * 47, y, 42, look.carpet());
                for (int z = -50; z <= 40; z += 10) {
                    chandelier(p, side * 47, ceil + 1, z, 2);
                    p.box(side * 49, y + 2, z + 3, side * 49, y + 4, z + 4, look.banner());
                }
                // Passagem entre o corpo central e o corredor.
                for (int x = 25; x <= 45; x++) p.box(side * x, y, 18, side * x, y + 4, 22, "minecraft:air");
                p.box(side * 26, y, 17, side * 43, ceil, 17, look.wall());
                p.box(side * 26, y, 23, side * 43, ceil, 23, look.wall());
                p.box(side * 25, y, 18, side * 25, y + 4, 22, "minecraft:air");
                p.box(side * 26, y, 20, side * 45, y, 20, look.carpet());
            }
        }
        // Saguão de entrada (térreo), antessalas e galerias: colunas finas dos dois lados.
        for (int f = 0; f < floors; f++) {
            int y = f * storey;
            p.box(-2, y, 1, 2, y, 42, look.carpet());
            for (int z = 16; z <= 38; z += 7) for (int x : new int[]{-12, 12}) {
                p.box(x, y, z, x, y + storey - 2, z, look.pillar());
                chandelier(p, x / 2, y + storey - 1, z, 2);
            }
            p.chambers.add(new Chamber(f == 0 ? "Saguão de entrada" : "Salão do " + f + "º andar", -10, y, 14, 10, 40));
        }
        p.box(-4, 0, 44, 4, 6, 44, "minecraft:air");
        for (int x : new int[]{-6, 6}) {
            p.box(x, 0, 45, x, 14, 45, look.pillar());
            p.box(x * 2, 6, 45, x * 2, 14, 45, look.banner());
        }
        p.box(-7, 7, 44, 7, 8, 45, look.trim());
        for (int x = -30; x <= 30; x += 6) p.box(x, 0, 47, x, 22, 47, look.pillar());
        p.box(-30, 23, 45, 30, 24, 47, look.trim());

        // Térreo: serviço. Cozinha, adega e portas de serviço ao norte.
        room(p, "Cozinha real", Room.KITCHEN, -23, -54, -2, -2, 0, storey, "S", look);
        room(p, "Despensa", Room.CELLAR, 2, -54, 23, -2, 0, storey, "S", look);
        p.box(-14, 0, -56, -12, 3, -55, "minecraft:air");
        Room[] west = {Room.BARRACKS, Room.ARMORY, Room.BARRACKS};
        Room[] east = {Room.DINING, Room.BATH, Room.BARRACKS};
        String[] westNames = {"Alojamento da guarda", "Armaria", "Sala da guarda"};
        String[] eastNames = {"Refeitório dos criados", "Lavanderia", "Alojamento dos criados"};
        int[][] three = {{-54, -24}, {-22, 10}, {12, 42}};
        for (int i = 0; i < 3; i++) {
            room(p, westNames[i], west[i], -71, three[i][0], -51, three[i][1], 0, storey, "L", look);
            room(p, eastNames[i], east[i], 51, three[i][0], 71, three[i][1], 0, storey, "O", look);
        }
        room(p, "Oficina do palácio", Room.STUDY, -43, -54, -26, 16, 0, storey, "L", look);
        room(p, "Celeiro", Room.CELLAR, 26, -54, 43, 16, 0, storey, "S", look);

        // Segundo e terceiro pisos, alas: banquete, conselho, galerias e tesouro.
        String[][] wingNames = {
                {"Salão de banquetes", "Sala de música", "Sala do conselho", "Gabinete da rainha", "Sala de audiências privadas", "Sala de mapas"},
                {"Galeria das pinturas", "Capela", "Tesouro real", "Arquivo do reino", "Galeria das tapeçarias", "Sala das relíquias"}};
        Room[][] wingRooms = {
                {Room.DINING, Room.LOUNGE, Room.WAR, Room.STUDY, Room.LOUNGE, Room.WAR},
                {Room.GALLERY, Room.CHAPEL, Room.TREASURY, Room.LIBRARY, Room.GALLERY, Room.TREASURY}};
        for (int f = 1; f <= 2; f++) {
            int y = f * storey;
            for (int i = 0; i < 3; i++) {
                room(p, wingNames[f - 1][i], wingRooms[f - 1][i], -71, three[i][0], -51, three[i][1], y, storey, "L", look);
                room(p, wingNames[f - 1][i + 3], wingRooms[f - 1][i + 3], 51, three[i][0], 71, three[i][1], y, storey, "O", look);
            }
            room(p, f == 1 ? "Sala de espera oeste" : "Mirante oeste", Room.LOUNGE, -43, -54, -26, 16, y, storey, f == 1 ? "L" : "S", look);
            room(p, f == 1 ? "Sala de espera leste" : "Mirante leste", Room.LOUNGE, 26, -54, 43, 16, y, storey, f == 1 ? "O" : "S", look);
        }
        verooghThrone(p, storey, look);

        // Os cômodos entre o saguão e as alas, em cada andar (no de hospedagem já há quartos).
        String[][] front = {
                {"Posto da guarda do portão", "Sala dos arautos"}, {"Vestíbulo dos nobres", "Sala de recepção"},
                {"Sala de música da corte", "Sala dos retratos"}, null,
                {"Arquivo da biblioteca", "Sala dos mapas antigos"}, {"Oratório real", "Sala das joias"}};
        Room[][] frontRooms = {
                {Room.ARMORY, Room.STUDY}, {Room.LOUNGE, Room.DINING}, {Room.LOUNGE, Room.GALLERY}, null,
                {Room.LIBRARY, Room.WAR}, {Room.CHAPEL, Room.TREASURY}};
        for (int f = 0; f < front.length; f++) {
            if (front[f] == null) continue;
            room(p, front[f][0], frontRooms[f][0], -43, 25, -26, 42, f * storey, storey, "O", look);
            room(p, front[f][1], frontRooms[f][1], 26, 25, 43, 42, f * storey, storey, "L", look);
        }

        // Quarto andar (ala de hospedagem), sétimo piso (o "sexto andar" dos hóspedes ilustres).
        guestFloor(p, "Hospedagem do 3º andar", 3 * storey, storey, look);
        room(p, "Sala de estar dos hóspedes", Room.LOUNGE, -23, -54, 23, -2, 3 * storey, storey, "S", look);

        // Biblioteca.
        room(p, "Grande biblioteca", Room.LIBRARY, -23, -54, 23, -2, 4 * storey, storey, "S", look);
        String[] study = {"Escritório dos escribas", "Sala dos eruditos", "Enfermaria", "Observatório", "Sala de leitura", "Ateliê"};
        Room[] studyRooms = {Room.STUDY, Room.LIBRARY, Room.BARRACKS, Room.STUDY, Room.LOUNGE, Room.DRESSING};
        for (int i = 0; i < 3; i++) {
            room(p, study[i], studyRooms[i], -71, three[i][0], -51, three[i][1], 4 * storey, storey, "L", look);
            room(p, study[i + 3], studyRooms[i + 3], 51, three[i][0], 71, three[i][1], 4 * storey, storey, "O", look);
        }

        // Aposentos reais.
        int royal = 5 * storey;
        room(p, "Aposentos da rainha", Room.ROYAL, -23, -54, 23, -28, royal, storey, "S", look);
        room(p, "Antecâmara da rainha", Room.LOUNGE, -23, -26, 23, -2, royal, storey, "NS", look);
        String[] apart = {"Quarto de vestir", "Banho real", "Sala de jantar privada", "Sala de estar real", "Gabinete privado", "Quarto da aia"};
        Room[] apartRooms = {Room.DRESSING, Room.BATH, Room.DINING, Room.LOUNGE, Room.STUDY, Room.GUEST};
        for (int i = 0; i < 3; i++) {
            room(p, apart[i], apartRooms[i], -71, three[i][0], -51, three[i][1], royal, storey, "L", look);
            room(p, apart[i + 3], apartRooms[i + 3], 51, three[i][0], 71, three[i][1], royal, storey, "O", look);
        }

        // Sexto andar: muitos quartos, quarto de banho, adega e biblioteca.
        int sixth = 6 * storey;
        guestFloor(p, "Quarto do 6º andar", sixth, storey, look);
        room(p, "Quarto de banho", Room.BATH, -23, -54, -9, -2, sixth, storey, "S", look);
        room(p, "Biblioteca do 6º andar", Room.LIBRARY, -7, -54, 9, -2, sixth, storey, "S", look);
        room(p, "Adega", Room.CELLAR, 11, -54, 23, -2, sixth, storey, "S", look);

        // Duas escadarias no saguão, do térreo ao sexto andar.
        stairwell(p, -23, 2, 0, storey, floors, look);
        stairwell(p, 17, 2, 0, storey, floors, look);

        // Telhado, frontão e torres.
        pitched(p, -72, -56, 72, 44, floors * storey, 10, look.roof());
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            int cx = sx * 78, cz = sz < 0 ? -62 : 50;
            tower(p, cx, cz, 0, 7, 76, look, -sx, 0);
            cone(p, cx, cz, 78, 7, look.roof());
            p.box(cx - sx * 8, 60, cz, cx - sx * 8, 72, cz, look.banner());
        }
        // Muro baixo do terreno, com o portão principal ao sul e as portas de serviço ao norte.
        for (int x = -87; x <= 87; x++) for (int z : new int[]{-74, 74}) if (Math.abs(x) > (z > 0 ? 9 : 3)) p.box(x, 0, z, x, 3, z, look.wall());
        for (int z = -74; z <= 74; z++) for (int x : new int[]{-87, 87}) p.box(x, 0, z, x, 3, z, look.wall());
        p.box(-4, -1, 45, 4, -1, 76, "minecraft:polished_andesite");
    }

    /** Quartos dos dois lados do corredor das alas. */
    private static void guestFloor(Plan p, String name, int y, int storey, Look look) {
        int[][] outer = {{-54, -37}, {-35, -18}, {-16, 4}, {6, 24}, {26, 42}};
        int[][] inner = {{-54, -37}, {-35, -18}, {-16, 16}, {24, 42}};
        int n = 1;
        for (int side : new int[]{-1, 1}) {
            for (int[] z : outer)
                room(p, name + " " + n++, Room.GUEST, side < 0 ? -71 : 51, z[0], side < 0 ? -51 : 71, z[1], y, storey, side < 0 ? "L" : "O", look);
            for (int[] z : inner)
                room(p, name + " " + n++, Room.GUEST, side < 0 ? -43 : 26, z[0], side < 0 ? -26 : 43, z[1], y, storey, side < 0 ? "O" : "L", look);
        }
    }

    /** Salão do trono de dois andares: colunas altas, teto arqueado pintado, chão como espelho. */
    private static void verooghThrone(Plan p, int storey, Look look) {
        int y = storey, ceil = 3 * storey - 2;
        p.box(-24, y, -55, 24, ceil, 0, "minecraft:air");
        p.box(-24, y, 0, 24, ceil, 0, look.wall());
        p.box(-4, y, 0, 4, y + 6, 0, "minecraft:air");
        p.box(-5, y + 7, 0, 5, y + 7, 0, "minecraft:gold_block");
        for (int x = -24; x <= 24; x++) for (int z = -55; z <= -1; z++) {
            p.set(x, y - 1, z, Math.floorMod(x / 6 + z / 6, 2) == 0 ? "minecraft:smooth_quartz" : "minecraft:polished_diorite");
            // Teto arqueado pintado com as cenas do reino.
            int arch = Math.abs(x) / 6;
            String[] paint = {"light_blue", "white", "yellow", "purple", "blue"};
            p.box(x, ceil - arch + 1, z, x, ceil, z, "minecraft:" + paint[Math.floorMod(z / 7 + arch, paint.length)] + "_terracotta");
        }
        for (int z = -44; z <= -6; z += 8) for (int x : new int[]{-13, 13}) {
            p.box(x, y, z, x + (x < 0 ? -1 : 1), ceil - 2, z + 1, look.pillar());
            p.set(x + (x < 0 ? 1 : -1), y + 4, z, "minecraft:soul_lantern");
            p.box(x < 0 ? -24 : 24, y + 2, z + 2, x < 0 ? -24 : 24, ceil - 5, z + 4, look.banner());
        }
        for (int z = -40; z <= -10; z += 10) chandelier(p, 0, ceil + 1, z, 5);
        for (int step = 0; step < 3; step++)
            p.box(-9 + step, y + step, -55, 9 - step, y + step, -46 - step * 2, "minecraft:smooth_quartz");
        // O trono de prata e cristal.
        p.set(0, y + 3, -52, "minecraft:quartz_stairs[facing=north]");
        for (int x : new int[]{-1, 1}) p.set(x, y + 3, -52, "minecraft:iron_block");
        p.box(-1, y + 3, -53, 1, y + 6, -53, "minecraft:iron_block");
        p.box(-2, y + 5, -53, 2, y + 9, -54, "minecraft:glass");
        p.box(-1, y + 7, -53, 1, y + 9, -53, "minecraft:amethyst_block");
        for (int x : new int[]{-6, 6}) p.box(x, y + 3, -53, x, y + 9, -53, look.banner());
        p.box(-1, y, -46, 1, y, -1, look.carpet());
        p.chambers.add(new Chamber("Salão do trono", -20, y, -44, 20, -4));
    }

    // ------------------------------------------------------------------ Castelo do Crepúsculo

    /**
     * Castelo do Crepúsculo: pedra negra no alto de uma colina, escadaria e portão de ferro, janelas
     * altas e arqueadas com vitrais vermelhos e púrpura cobertas por cortinas, corredores que se
     * estendem como um labirinto, estátuas de guerreiros, colunas negras entalhadas e a porta de
     * madeira escura do salão do trono, com o piso em espiral e o trono sobre três degraus.
     */
    private static void jord(Plan p) {
        Look look = new Look("minecraft:polished_blackstone_bricks", "minecraft:chiseled_polished_blackstone",
                "minecraft:deepslate_tiles", "minecraft:polished_basalt", "minecraft:blackstone",
                "minecraft:red_stained_glass", "minecraft:purple_wool", "minecraft:red_carpet",
                "minecraft:dark_oak", "minecraft:soul_lantern", "armory_jord");
        int hill = 12, storey = 9, floors = 4;
        for (int level = 0; level < hill; level++) {
            int grow = hill - 1 - level;
            p.box(-52 - grow, level, -50 - grow, 52 + grow, level, 46 + grow, level % 3 == 0 ? "minecraft:deepslate" : "minecraft:stone");
        }
        for (int i = 0; i < hill; i++) {
            int z = 46 + hill - i;
            p.box(-6, i + 1, z, 6, i + 14, z, "minecraft:air");
            p.box(-6, i, z, 6, i, z, "minecraft:polished_blackstone_brick_stairs[facing=north]");
        }
        // Pátio de pedras soltas com vegetação rasteira entre os vãos.
        for (int x = -46; x <= 46; x++) for (int z = -42; z <= 42; z++) {
            int r = Math.floorMod(x * 31 + z * 17 + x * z, 23);
            p.set(x, hill - 1, z, r < 4 ? "minecraft:cracked_polished_blackstone_bricks" : r < 7 ? "minecraft:coarse_dirt"
                    : r < 9 ? "minecraft:mossy_cobblestone" : "minecraft:cobbled_deepslate");
        }
        curtain(p, 50, 46, hill, 8, look);
        block(p, -34, -36, 34, 36, hill, storey, floors, 8, look);
        dungeon(p, 34, 36, hill, look);

        // Térreo: um labirinto de pedra entre o portão e o salão do trono.
        int y = hill, ceil = y + storey - 2;
        p.box(-33, y, -3, 33, ceil, 35, "minecraft:cobbled_deepslate");
        int[][] maze = {
                {-5, 26, 5, 37}, {-22, 27, -5, 30}, {-22, 14, -19, 27}, {-22, 14, 14, 17},
                {11, 17, 14, 27}, {11, 24, 22, 27}, {19, 8, 22, 24}, {0, 8, 22, 11}, {-6, -3, 6, 11}};
        for (int[] m : maze) {
            p.box(m[0], y, m[1], m[2], y + 5, m[3], "minecraft:air");
            p.box(m[0], y - 1, m[1], m[2], y - 1, m[3], "minecraft:deepslate_tiles");
            for (int x = m[0] + 1; x <= m[2]; x += 6) for (int z = m[1] + 1; z <= m[3]; z += 6) chandelier(p, x, y + 6, z, 2);
        }
        for (int[] statue : new int[][]{{-4, 27}, {4, 27}, {-22, 16}, {14, 26}, {22, 10}}) {
            p.set(statue[0], y, statue[1], look.trim());
            p.set(statue[0], y + 1, statue[1], "minecraft:waxed_weathered_cut_copper");
            p.set(statue[0], y + 2, statue[1], "minecraft:waxed_exposed_copper");
        }
        // Antessala de colunas negras entalhadas.
        for (int z = -1; z <= 7; z += 4) for (int x : new int[]{-5, 5}) p.box(x, y, z, x, y + 5, z, look.pillar());
        p.chambers.add(new Chamber("Antessala das colunas", -4, y, -2, 4, 9));
        room(p, "Sala da guarda", Room.BARRACKS, -32, 2, -24, 34, y, storey, "", look);
        passage(p, -23, 19, -22, 21, y, look);
        room(p, "Armaria", Room.ARMORY, -17, 20, -8, 24, y, storey, "", look);
        passage(p, -19, 21, -17, 23, y, look);
        room(p, "Cozinha", Room.KITCHEN, -17, 0, -8, 12, y, storey, "", look);
        passage(p, -13, 12, -11, 14, y, look);
        room(p, "Refeitório", Room.DINING, -4, 19, 9, 24, y, storey, "", look);
        passage(p, 1, 17, 3, 19, y, look);
        room(p, "Adega", Room.CELLAR, 9, -1, 17, 6, y, storey, "", look);
        passage(p, 12, 6, 14, 8, y, look);
        // Sala com a descida para as masmorras.
        p.box(25, y, 20, 33, ceil, 35, "minecraft:air");
        for (int i = 0; i < 8; i++) p.box(29, y - 8 + i + 1, 32 - i, 31, y - 8 + i + 3, 32 - i, "minecraft:air");
        for (int i = 0; i < 8; i++) p.box(29, y - 8 + i, 32 - i, 31, y - 8 + i, 32 - i, look.wood() + "_stairs[facing=north]");
        passage(p, 22, 24, 25, 26, y, look);
        p.chambers.add(new Chamber("Descida às masmorras", 25, y, 20, 28, 35));

        jordThrone(p, hill, storey, look);
        // Galeria sobre o salão do trono, por onde se passa da escadaria ao segundo piso.
        int gallery = hill + storey;
        p.box(-33, gallery - 1, -6, 33, gallery - 1, -5, look.trim());
        p.box(-33, gallery, -6, 33, gallery + 3, -5, "minecraft:air");
        for (int x = -24; x <= 24; x++) p.set(x, gallery, -7, "minecraft:polished_blackstone_brick_wall");
        passage(p, -1, -5, 1, -2, gallery, look);
        passage(p, 25, -14, 25, -13, hill, look);

        // Segundo piso: salão de jantar do rei, capela e galeria sobre o labirinto.
        int f1 = hill + storey;
        room(p, "Salão de jantar real", Room.DINING, -32, 1, -8, 34, f1, storey, "L", look);
        room(p, "Capela do castelo", Room.CHAPEL, 8, 1, 32, 18, f1, storey, "O", look);
        room(p, "Galeria dos antepassados", Room.GALLERY, 8, 20, 32, 34, f1, storey, "O", look);
        // Terceiro piso: aposentos do rei com a sacada, conselho, biblioteca.
        int f2 = hill + 2 * storey;
        room(p, "Aposentos do rei Konge", Room.ROYAL, -16, 18, 16, 34, f2, storey, "N", look);
        room(p, "Sala do conselho", Room.WAR, -32, -34, -2, -12, f2, storey, "S", look);
        room(p, "Biblioteca", Room.LIBRARY, 2, -34, 32, -12, f2, storey, "S", look);
        room(p, "Gabinete do rei", Room.STUDY, -32, 14, -19, 34, f2, storey, "L", look);
        room(p, "Tesouro", Room.TREASURY, 19, 14, 32, 34, f2, storey, "O", look);
        // Sacada do rei, voltada para a cidade.
        p.box(-8, f2 - 1, 37, 8, f2 - 1, 41, look.trim());
        for (int x = -8; x <= 8; x++) p.set(x, f2, 41, "minecraft:polished_blackstone_brick_wall");
        for (int z = 37; z <= 40; z++) for (int x : new int[]{-8, 8}) p.set(x, f2, z, "minecraft:polished_blackstone_brick_wall");
        passage(p, -1, 34, 1, 37, f2, look);
        p.chambers.add(new Chamber("Sacada do rei", -7, f2, 38, 7, 40));
        // Quarto piso: hóspedes, quarto de banho e a Guarda Real.
        int f3 = hill + 3 * storey;
        int n = 1;
        for (int x = -32; x <= 20; x += 13)
            room(p, "Quarto de hóspedes " + n++, Room.GUEST, x, -34, x + 11, -20, f3, storey, "S", look);
        room(p, "Quarto de banho", Room.BATH, -32, -12, -18, -5, f3, storey, "L", look);
        room(p, "Alojamento da Guarda Real", Room.BARRACKS, -32, 16, -8, 34, f3, storey, "N", look);
        room(p, "Sala de armas da Guarda", Room.ARMORY, 8, 16, 32, 34, f3, storey, "N", look);

        stairwell(p, 26, -14, hill, storey, floors, look);
        stairwell(p, -32, -14, f1, storey, 3, look);

        // Portão de ferro e a grande porta.
        p.box(-4, hill, 36, 4, hill + 6, 37, "minecraft:air");
        for (int x = -4; x <= 4; x++) p.box(x, hill + 5, 36, x, hill + 6, 36, "minecraft:iron_bars[east=true,west=true]");
        for (int x : new int[]{-6, 6}) p.box(x, hill, 37, x, hill + 12, 37, look.pillar());
        // Vitrais púrpura alternados e cortinas espessas cobrindo as janelas por dentro.
        for (int f = 0; f < floors; f++) for (int x = -29; x <= 25; x += 16) for (int z : new int[]{-36, 36}) {
            if (Math.abs(x) < 8 && z > 0) continue;
            int base = hill + f * storey;
            p.box(x, base + 1, z, x + 2, base + 5, z, "minecraft:purple_stained_glass");
            p.box(x, base + 1, z + (z < 0 ? 1 : -1), x, base + 6, z + (z < 0 ? 1 : -1), "minecraft:black_wool");
        }
        pitched(p, -34, -36, 34, 36, hill + floors * storey, 14, "minecraft:deepslate_tiles");
        // Contrafortes, gárgulas e torres pontiagudas.
        for (int x = -30; x <= 30; x += 12) for (int z : new int[]{-37, 37}) {
            if (Math.abs(x) < 10 && z > 0) continue;
            p.box(x, hill, z, x, hill + floors * storey - 4, z, look.pillar());
            p.set(x, hill + floors * storey - 2, z + Integer.signum(z), "minecraft:polished_blackstone_brick_wall");
        }
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tower(p, sx * 41, sz * 38, hill, 6, sz < 0 ? 54 : 44, look, -sx, 0);
            cone(p, sx * 41, sz * 38, hill + (sz < 0 ? 56 : 46), 6, look.roof());
        }
    }

    private static void jordThrone(Plan p, int ground, int storey, Look look) {
        int y = ground, ceil = ground + 2 * storey - 2, z0 = -35, z1 = -5;
        p.box(-24, y, z0, 24, ceil, z1, "minecraft:air");
        p.box(-25, y, z0, -25, ceil, z1, look.wall());
        p.box(25, y, z0, 25, ceil, z1, look.wall());
        p.box(-33, y, -4, 33, ceil, -4, look.wall());
        // Porta imensa de madeira escura reforçada.
        p.box(-4, y, -4, 4, y + 6, -4, "minecraft:air");
        for (int x : new int[]{-5, 5}) p.box(x, y, -4, x, y + 7, -4, "minecraft:dark_oak_log[axis=y]");
        p.box(-5, y + 7, -4, 5, y + 7, -4, "minecraft:iron_block");
        for (int x = -24; x <= 24; x++) for (int z = z0; z <= z1; z++) {
            double radius = Math.hypot(x, z - (z0 + 7)), angle = Math.atan2(z - (z0 + 7), x);
            boolean arm = Math.floorMod((int) Math.floor(radius / 3.0 - angle * 2.0 / Math.PI), 2) == 0;
            p.set(x, y - 1, z, arm ? "minecraft:polished_blackstone" : "minecraft:polished_deepslate");
        }
        for (int z = z0 + 8; z <= z1 - 3; z += 6) {
            for (int x : new int[]{-12, 12}) p.box(x, y, z, x, ceil, z, look.pillar());
            for (int x : new int[]{-5, 5}) chandelier(p, x, ceil + 1, z, 7);
            for (int x : new int[]{-24, 24}) p.box(x, y + 1, z - 1, x, ceil - 1, z + 1, look.banner());
        }
        p.box(-1, y, z0 + 9, 1, y, z1, "minecraft:red_carpet");
        for (int step = 0; step < 3; step++)
            p.box(-7 + step, y + step, z0, 7 - step, y + step, z0 + 8 - step * 2, look.trim());
        p.set(0, y + 3, z0 + 2, "minecraft:polished_blackstone_stairs[facing=north]");
        p.box(-1, y + 3, z0 + 1, 1, y + 8, z0 + 1, "minecraft:iron_block");
        for (int x : new int[]{-3, 3}) {
            p.box(x, y + 3, z0 + 1, x, y + 10, z0 + 1, look.pillar());
            p.set(x, y + 11, z0 + 1, "minecraft:soul_lantern");
        }
        // Armário baixo embutido na parede lateral.
        chest(p, 24, y, z0 + 5, "west", "treasury");
        p.set(24, y + 1, z0 + 5, "minecraft:dark_oak_trapdoor[facing=west,open=true]");
        p.chambers.add(new Chamber("Salão do trono", -20, y, -28, 20, -8));
    }

    // ------------------------------------------------------------------ Zigurate de Arenito

    /**
     * Zigurate de Arenito: degraus dourados com uma escadaria que sobe em espiral, corredor de
     * afrescos, arco de mármore e ouro para o grande salão, corredores iluminados por velas e,
     * no topo, a espaçosa sala do trono de janelas amplas e arqueadas e o parapeito.
     */
    private static void zigurate(Plan p) {
        Look look = new Look("minecraft:cut_sandstone", "minecraft:chiseled_sandstone", "minecraft:smooth_sandstone",
                "minecraft:quartz_pillar", "minecraft:smooth_red_sandstone", "minecraft:yellow_stained_glass",
                "minecraft:yellow_wool", "minecraft:orange_carpet", "minecraft:acacia", "minecraft:lantern",
                "armory_flerin");
        int[] half = {48, 41, 34, 27, 20};
        int storey = 8;
        for (int level = 0; level < half.length; level++) {
            int r = half[level], y = level * storey;
            p.box(-r, y - 1, -r, r, y - 1, r, look.floor());
            p.box(-r, y, -r, r, y + storey - 2, r, "minecraft:air");
            p.walls(-r, y, -r, r, y + storey - 2, r, look.wall());
            p.box(-r, y + storey - 1, -r, r, y + storey - 1, r, look.floor());
            p.walls(-r, y + storey - 1, -r, r, y + storey - 1, r, look.trim());
            // Parapeito de cada degrau.
            for (int i = -r; i <= r; i += 2) for (int side : new int[]{-r, r}) {
                p.set(i, y + storey, side, "minecraft:sandstone_wall");
                p.set(side, y + storey, i, "minecraft:sandstone_wall");
            }
            if (level + 1 < half.length) for (int i = -r + 5; i <= r - 7; i += 9) for (int side : new int[]{-r, r}) {
                arched(p, i, y, side, true, storey, look);
                arched(p, side, y, i, false, storey, look);
            }
            for (int i = -r + 6; i <= r - 6; i += 9) for (int side : new int[]{-r + 1, r - 1}) {
                p.set(i, y, side, "minecraft:candle[candles=3,lit=true]");
                p.set(side, y, i, "minecraft:candle[candles=3,lit=true]");
            }
        }
        // Térreo: corredor dos afrescos, arco de mármore e ouro e o salão da assembleia.
        p.box(-5, 0, 22, -5, 6, 47, look.wall());
        p.box(5, 0, 22, 5, 6, 47, look.wall());
        String[] fresco = {"orange", "yellow", "brown", "red"};
        for (int z = 25; z <= 44; z += 4) for (int x : new int[]{-5, 5}) {
            p.box(x, 2, z, x, 4, z + 2, "minecraft:" + fresco[(z / 4) % fresco.length] + "_glazed_terracotta");
            chandelier(p, 0, 7, z, 2);
        }
        for (int z : new int[]{26, 38}) {
            p.box(-5, 0, z, -5, 3, z + 2, "minecraft:air");
            p.box(5, 0, z, 5, 3, z + 2, "minecraft:air");
        }
        p.box(-4, 0, 22, 4, 6, 47, "minecraft:air");
        p.box(-1, 0, 22, 1, 0, 47, look.carpet());
        room(p, "Grande salão da assembleia", Room.ASSEMBLY, -7, -30, 20, 20, 0, storey, "", look);
        p.box(-4, 0, 21, 4, 5, 21, "minecraft:air");
        for (int x : new int[]{-5, 5}) p.box(x, 0, 21, x, 6, 21, "minecraft:smooth_quartz");
        p.box(-5, 6, 21, 5, 6, 21, "minecraft:gold_block");
        String[] west = {"Armaria", "Sala da guarda", "Cozinha", "Despensa"};
        Room[] westRooms = {Room.ARMORY, Room.BARRACKS, Room.KITCHEN, Room.CELLAR};
        String[] east = {"Refeitório", "Alojamento dos servos", "Sala dos curandeiros", "Depósito de água"};
        Room[] eastRooms = {Room.DINING, Room.BARRACKS, Room.STUDY, Room.BATH};
        int[][] four = {{23, 45}, {0, 21}, {-23, -2}, {-45, -25}};
        for (int i = 0; i < 4; i++) {
            room(p, west[i], westRooms[i], -45, four[i][0], -24, four[i][1], 0, storey, "L", look);
            room(p, east[i], eastRooms[i], 24, four[i][0], 45, four[i][1], 0, storey, "O", look);
        }
        // Segundo degrau: pergaminhos e conselho.
        room(p, "Biblioteca de pergaminhos", Room.LIBRARY, -6, -38, 38, -12, 8, storey, "S", look);
        room(p, "Sala do conselho", Room.WAR, -6, 12, 38, 38, 8, storey, "N", look);
        room(p, "Alto Comando", Room.WAR, -38, -38, -10, -16, 8, storey, "S", look);
        room(p, "Sala dos escribas", Room.STUDY, -38, 18, -10, 38, 8, storey, "N", look);
        room(p, "Salão de refeições dos nobres", Room.DINING, 14, -7, 38, 7, 8, storey, "O", look);
        // Terceiro degrau: hóspedes e banhos.
        int n = 1;
        for (int x : new int[]{-6, 8, 22}) {
            room(p, "Quarto de hóspedes " + n++, Room.GUEST, x, -31, x + 9, -16, 16, storey, "S", look);
            room(p, "Quarto de hóspedes " + n++, Room.GUEST, x, 16, x + 9, 31, 16, storey, "N", look);
        }
        room(p, "Banhos", Room.BATH, -31, -31, -10, -14, 16, storey, "S", look);
        room(p, "Sala de estar", Room.LOUNGE, -31, 16, -10, 31, 16, storey, "N", look);
        // Quarto degrau: os aposentos da família Mubarak.
        room(p, "Aposentos da rainha Lena", Room.ROYAL, -4, -24, 24, -10, 24, storey, "S", look);
        room(p, "Aposentos do príncipe", Room.ROYAL, -4, 10, 24, 24, 24, storey, "N", look);
        room(p, "Santuário", Room.CHAPEL, -24, -24, -8, -8, 24, storey, "S", look);
        room(p, "Tesouro dos Mubarak", Room.TREASURY, 12, -6, 24, 6, 24, storey, "O", look);
        stairwell(p, -18, -4, 0, storey, half.length, look);

        // Topo: a sala do trono.
        int top = 4 * storey;
        for (int i = -15; i <= 9; i += 8) {
            p.box(i, top + 1, -20, i + 4, top + 4, -20, "minecraft:air");
            p.box(i + 1, top + 5, -20, i + 3, top + 5, -20, "minecraft:air");
            for (int x : new int[]{-20, 20}) {
                p.box(x, top + 1, i, x, top + 4, i + 4, "minecraft:air");
                p.box(x, top + 5, i + 1, x, top + 5, i + 3, "minecraft:air");
            }
        }
        // Mosaico de Lys na parede sul.
        String[] lys = {"yellow", "lime", "light_blue", "pink", "orange"};
        for (int x = -8; x <= 8; x++) for (int y = 0; y <= 6; y++)
            if (x * x / 64.0 + (y - 3) * (y - 3) / 12.0 <= 1 && !(y < 4 && Math.abs(x) < 4))
                p.set(x, top + y, 20, "minecraft:" + lys[Math.floorMod(x * 3 + y * 5, lys.length)] + "_stained_glass");
        p.box(-3, top, 20, 3, top + 3, 20, "minecraft:air");
        p.box(-5, top, -18, 5, top, -12, "minecraft:polished_diorite");
        p.box(-3, top + 1, -18, 3, top + 1, -15, "minecraft:smooth_quartz");
        p.set(0, top + 2, -16, "minecraft:quartz_stairs[facing=north]");
        p.box(-1, top + 2, -17, 1, top + 5, -17, "minecraft:smooth_quartz");
        p.set(0, top + 6, -17, "minecraft:gold_block");
        p.set(0, top + 5, -16, "minecraft:emerald_block");
        for (int x : new int[]{-1, 1}) p.set(x, top + 2, -16, "minecraft:gold_block");
        p.box(-1, top, -11, 1, top, 18, look.carpet());
        for (int z = -14; z <= 10; z += 8) for (int x : new int[]{-12, 12}) {
            p.box(x, top, z, x, top + 5, z, look.pillar());
            p.box(x < 0 ? -19 : 19, top + 1, z, x < 0 ? -19 : 19, top + 5, z + 2, look.banner());
            chandelier(p, x / 2, top + 7, z, 2);
        }
        p.chambers.add(new Chamber("Sala do trono", -10, top, -10, 10, 16));
        p.box(-3, top, 20, 3, top + 3, 20, "minecraft:air");
        p.chambers.add(new Chamber("Parapeito", -18, top, 21, 18, 26));
        // Cúpula baixa sobre a sala do trono.
        pitched(p, -20, -20, 20, 20, top + 8, 4, look.roof());

        // Escadaria em espiral por fora: cada degrau do zigurate é vencido por uma face diferente.
        for (int level = 0; level < half.length - 1; level++) {
            int r = half[level], y = level * storey, side = level % 4;
            for (int i = 0; i < storey; i++) {
                int along = -10 + i;
                for (int out = 1; out <= 3; out++) {
                    int x = side == 0 ? along : side == 1 ? r + out : side == 2 ? -along : -r - out;
                    int z = side == 0 ? r + out : side == 1 ? -along : side == 2 ? -r - out : along;
                    String face = side == 0 ? "east" : side == 1 ? "north" : side == 2 ? "west" : "south";
                    p.box(x, y, z, x, y + i - 1, z, look.wall());
                    p.set(x, y + i, z, "minecraft:sandstone_stairs[facing=" + face + "]");
                    p.box(x, y + i + 1, z, x, y + i + 4, z, "minecraft:air");
                }
            }
            // Abre o parapeito na chegada do lance.
            for (int along = -3; along <= 1; along++) {
                int x = side == 0 ? along : side == 1 ? r : side == 2 ? -along : -r;
                int z = side == 0 ? r : side == 1 ? -along : side == 2 ? -r : along;
                p.set(x, y + storey, z, "minecraft:air");
            }
        }
        // Entrada sul.
        p.box(-4, 0, 48, 4, 5, 48, "minecraft:air");
        for (int x : new int[]{-6, 6}) {
            p.box(x, 0, 49, x, 8, 49, look.pillar());
            p.set(x, 9, 49, "minecraft:gold_block");
        }
        for (int x = -56; x <= 56; x++) for (int z : new int[]{-64, 64}) if (z < 0 || Math.abs(x) > 8) p.box(x, 0, z, x, 3, z, look.wall());
        for (int z = -64; z <= 64; z++) for (int x : new int[]{-56, 56}) p.box(x, 0, z, x, 3, z, look.wall());
        p.box(-3, -1, 49, 3, -1, 66, "minecraft:smooth_sandstone");
    }

    // ------------------------------------------------------------------ Muros de Terror

    /**
     * Fortaleza de Nagdaar: muralhas duplas, pedra negra e cinzenta, torres altas, corredores com
     * chamas esverdeadas, masmorras fundas, quartos com estante ao lado da cama e, no alto, o enorme
     * salão do trono de osso e metal negro, com caveiras e a mesa de mapas de obsidiana.
     */
    private static void nagdaar(Plan p) {
        Look look = new Look("minecraft:deepslate_bricks", "minecraft:polished_blackstone",
                "minecraft:stone_bricks", "minecraft:blackstone", "minecraft:deepslate_tiles",
                "minecraft:iron_bars", "minecraft:green_wool", "minecraft:green_carpet",
                "minecraft:spruce", "minecraft:soul_lantern", "armory_nagdaar");
        int storey = 9, floors = 5;
        curtain(p, 66, 58, 0, 16, look);
        curtain(p, 50, 44, 0, 10, look);
        block(p, -32, -32, 32, 32, 0, storey, floors, 11, look);
        dungeon(p, 32, 32, 0, look);
        int y = 0, ceil = y + storey - 2;
        // Térreo: salão de entrada e a descida às masmorras.
        for (int z = -20; z <= 26; z += 9) for (int x : new int[]{-7, 7}) {
            p.box(x, y, z, x, ceil, z, look.pillar());
            p.set(x + (x < 0 ? 1 : -1), y + 3, z, "minecraft:soul_wall_torch[facing=" + (x < 0 ? "east" : "west") + "]");
        }
        p.box(-4, 0, 31, 4, 6, 33, "minecraft:air");
        for (int x = -4; x <= 4; x++) p.box(x, 6, 32, x, 6, 32, "minecraft:iron_bars[east=true,west=true]");
        p.chambers.add(new Chamber("Salão de entrada", -5, 0, -24, 5, 28));
        room(p, "Armaria", Room.ARMORY, -30, -30, -12, -12, 0, storey, "L", look);
        room(p, "Quartel dos soldados", Room.BARRACKS, -30, -10, -12, 14, 0, storey, "L", look);
        room(p, "Depósito", Room.CELLAR, 12, -30, 30, -12, 0, storey, "O", look);
        room(p, "Sala dos carcereiros", Room.STUDY, 12, -10, 30, 6, 0, storey, "O", look);
        p.chambers.add(new Chamber("Descida às masmorras", 22, 0, 14, 26, 30));
        for (int i = 0; i < 8; i++) p.box(27, -8 + i + 1, 28 - i, 29, -8 + i + 3, 28 - i, "minecraft:air");
        for (int i = 0; i < 8; i++) p.box(27, -8 + i, 28 - i, 29, -8 + i, 28 - i, "minecraft:spruce_stairs[facing=north]");
        // Andares do meio.
        room(p, "Refeitório", Room.DINING, -30, -30, -12, 8, 9, storey, "L", look);
        room(p, "Sala dos generais", Room.WAR, -10, -30, 10, -12, 9, storey, "S", look);
        room(p, "Cozinha", Room.KITCHEN, 12, -30, 30, -6, 9, storey, "O", look);
        room(p, "Galeria dos estandartes", Room.GALLERY, -9, 14, 9, 30, 9, storey, "N", look);
        room(p, "Alojamento da guarda", Room.BARRACKS, 12, -4, 30, 30, 9, storey, "O", look);
        room(p, "Sala de mapas", Room.WAR, -30, -30, -2, -10, 18, storey, "S", look);
        room(p, "Biblioteca", Room.LIBRARY, 2, -30, 30, -10, 18, storey, "S", look);
        room(p, "Aposentos do Cavaleiro Esmeralda", Room.ROYAL, -22, 12, -8, 30, 18, storey, "N", look);
        room(p, "Conselho", Room.WAR, 12, 12, 30, 30, 18, storey, "N", look);
        int n = 1;
        for (int x = -30; x <= 10; x += 21)
            room(p, "Quarto de hóspedes " + n++, Room.GUEST, x, -30, x + 19, -14, 27, storey, "S", look);
        room(p, "Quarto de banho", Room.BATH, -30, 14, -12, 30, 27, storey, "N", look);
        room(p, "Aposentos do rei", Room.ROYAL, 12, 14, 30, 30, 27, storey, "N", look);
        stairwell(p, -30, 16, 0, storey, 3, look);
        stairwell(p, 14, -2, 18, storey, 3, look);
        room(p, "Tesouro de Nagdaar", Room.TREASURY, -9, 14, 9, 30, 27, storey, "N", look);

        nagdaarThrone(p, 4 * storey, look);

        // Chamas esverdeadas pelos corredores.
        for (int f = 0; f < 4; f++) for (int x = -27; x <= 27; x += 9) for (int z : new int[]{-31, 31}) {
            p.set(x, f * storey, z, "minecraft:lime_candle[candles=4,lit=true]");
        }
        pitched(p, -32, -32, 32, 32, floors * storey + 5, 8, look.roof());
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tower(p, sx * 39, sz * 37, 0, 6, 66, look, -sx, 0);
            cone(p, sx * 39, sz * 37, 68, 6, look.roof());
            tower(p, sx * 62, sz * 54, 0, 5, 26, look, -sx, 0);
        }
    }

    private static void nagdaarThrone(Plan p, int y, Look look) {
        // O salão ocupa o último andar inteiro e sobe além dele.
        p.box(-31, y, -31, 31, y + 12, 31, "minecraft:air");
        p.walls(-32, y + 9, -32, 32, y + 13, 32, look.wall());
        p.box(-31, y + 13, -31, 31, y + 13, 31, look.floor());
        for (int z = -18; z <= 22; z += 10) for (int x : new int[]{-14, 14}) {
            p.box(x, y, z, x + 1, y + 12, z + 1, look.pillar());
            p.box(x < 0 ? -31 : 31, y + 2, z, x < 0 ? -31 : 31, y + 9, z + 2, look.banner());
            p.set(x + (x < 0 ? 2 : -1), y, z, "minecraft:lime_candle[candles=4,lit=true]");
            chandelier(p, x / 2, y + 13, z, 5);
        }
        p.box(-2, y, -20, 2, y, 29, look.carpet());
        for (int step = 0; step < 3; step++)
            p.box(-8 + step, y + step, -31, 8 - step, y + step, -22 - step * 2, look.trim());
        // Trono de osso e metal negro.
        p.set(0, y + 3, -28, "minecraft:polished_blackstone_stairs[facing=north]");
        p.box(-1, y + 3, -29, 1, y + 9, -29, "minecraft:netherite_block");
        for (int x : new int[]{-2, 2}) {
            p.box(x, y + 3, -28, x, y + 7, -28, "minecraft:bone_block[axis=y]");
            p.set(x, y + 8, -28, "minecraft:skeleton_skull");
        }
        for (int x = -3; x <= 3; x += 3) p.set(x, y + 10, -29, "minecraft:skeleton_skull");
        // Mesa de obsidiana com o grande mapa.
        p.box(-22, y, 6, -18, y, 12, "minecraft:obsidian");
        p.set(-20, y + 1, 9, "minecraft:white_carpet");
        chest(p, -28, y, 9, "east", "treasury");
        p.chambers.add(new Chamber("Salão do trono", -10, y, -18, 10, 24));
    }
}
