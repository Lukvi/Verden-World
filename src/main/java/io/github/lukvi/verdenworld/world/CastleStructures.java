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

    /** Lugar fixo de um membro da corte: o perfil, o bloco onde ficam os pés e para onde olha. */
    public record Post(String profile, int x, int y, int z, float yaw) { }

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
        final List<Post> posts = new ArrayList<>();

        void post(String profile, int x, int y, int z, float yaw) {
            posts.add(new Post(profile, x, y, z, yaw));
        }

        /** Dois guardas, um de cada lado do eixo, olhando para o mesmo lado. */
        void guards(String profile, int x, int y, int z, float yaw) {
            post(profile, -x, y, z, yaw);
            post(profile, x, y, z, yaw);
        }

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

    /**
     * Mobília com Handcrafted, Another Furniture e os blocos de Verden. O meio de cada parede
     * e a cruz central ficam livres, para que as portas nunca sejam bloqueadas; salas grandes
     * repetem os conjuntos até preencher o espaço.
     */
    private static void furnish(Plan p, Room room, int x0, int z0, int x1, int z1, int y, int height, Look look) {
        int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2;
        Fit f = new Fit(look);
        for (int x : new int[]{x0 + 3, x1 - 3}) for (int z : new int[]{z0 + 3, z1 - 3}) chandelier(p, x, y + height - 1, z, 3);
        switch (room) {
            case LIBRARY -> {
                for (int x = x0; x <= x1; x++) if (Math.abs(x - mx) > 2) {
                    p.box(x, y, z0, x, y + 3, z0, "minecraft:bookshelf");
                    p.box(x, y, z1, x, y + 3, z1, "minecraft:bookshelf");
                }
                for (int x = x0 + 3; x <= x1 - 3; x += 4) if (Math.abs(x - mx) > 2)
                    for (int z = z0 + 3; z <= z1 - 3; z++) if (Math.abs(z - mz) > 2) p.box(x, y, z, x, y + 2, z, "minecraft:bookshelf");
                p.set(mx + 2, y, mz + 2, f.hc("desk[facing=north,color=" + f.color + "]"));
                p.set(mx + 2, y, mz + 3, f.hc("chair[facing=north,color=" + f.color + "]"));
                p.set(mx + 2, y + 1, mz + 2, "handcrafted:stackable_book[facing=south,books=3]");
                p.set(mx - 2, y, mz - 2, "minecraft:lectern[facing=south]");
                chest(p, x1, y, z1 - 1, "west", "library");
            }
            case DINING -> {
                for (int x : columns(x0, x1)) {
                    for (int z = z0 + 3; z <= z1 - 3; z++) {
                        if (Math.abs(z - mz) <= 1) continue;
                        p.set(x, y, z, f.hc("table[color=" + f.color + ",shape=" + (z == z0 + 3 || z == mz + 2 ? "north_side"
                                : z == z1 - 3 || z == mz - 2 ? "south_side" : "north_south_center") + "]"));
                        p.set(x - 1, y, z, f.hc("chair[facing=east,color=" + f.color + "]"));
                        p.set(x + 1, y, z, f.hc("chair[facing=west,color=" + f.color + "]"));
                        if (Math.floorMod(z, 3) == 0) p.set(x, y + 1, z, "handcrafted:white_crockery_combo[facing=south]");
                        else if (Math.floorMod(z, 3) == 1) p.set(x, y + 1, z, "minecraft:candle[candles=3,lit=true]");
                    }
                }
                sideboards(p, f, x0, z0, x1, z1, y);
            }
            case KITCHEN -> {
                for (int x = x0; x <= x1; x++) if (Math.abs(x - mx) > 2) {
                    switch (Math.floorMod(x - x0, 4)) {
                        case 0 -> p.set(x, y, z0, "handcrafted:oven[facing=south]");
                        case 1 -> p.set(x, y, z0, "minecraft:smoker[facing=south]");
                        default -> {
                            p.set(x, y, z0, f.hc("counter[facing=south,counter=" + f.wood + "_planks,type=" + (1 + Math.floorMod(x, 3)) + "]"));
                            p.set(x, y + 1, z0, "handcrafted:wood_crockery_combo[facing=south]");
                        }
                    }
                    p.set(x, y + 2, z0, "handcrafted:kitchen_hood[facing=south]");
                    p.set(x, y, z1, x % 2 == 0 ? "minecraft:barrel[facing=up]" : f.hc("cupboard[facing=north,type=1]"));
                    if (x % 2 == 0) p.set(x, y + 1, z1, "handcrafted:berry_jam_jar[facing=north,jars=3]");
                }
                for (int x : columns(x0, x1)) for (int z = z0 + 4; z <= z1 - 4; z++) if (Math.abs(z - mz) > 1)
                    p.set(x, y, z, f.hc("counter[facing=east,counter=" + f.wood + "_planks,type=2]"));
                p.set(x0, y, z0 + 2, "minecraft:water_cauldron[level=3]");
                chest(p, x0, y, z1 - 2, "east", "kitchen");
            }
            case ARMORY -> {
                for (int x = x0; x <= x1; x += 2) if (Math.abs(x - mx) > 2) {
                    p.set(x, y, z0, x % 4 == 0 ? "minecraft:smithing_table" : "minecraft:grindstone[face=floor,facing=south]");
                    p.set(x, y + 2, z0, f.af("shelf[facing=south]"));
                    p.set(x, y, z1, "verden_world:wooden_crate");
                }
                for (int x : columns(x0, x1)) for (int z = z0 + 4; z <= z1 - 4; z += 3) if (Math.abs(z - mz) > 1) {
                    p.set(x, y, z, "minecraft:spruce_fence");
                    p.set(x, y + 1, z, "minecraft:chain[axis=y]");
                    p.set(x + 1, y, z, "minecraft:anvil[facing=east]");
                }
                chest(p, x0, y, z0 + 2, "east", look.loot());
                chest(p, x1, y, z1 - 2, "west", look.loot());
            }
            case BARRACKS -> {
                for (int x = x0 + 1; x <= x1 - 1; x += 3) if (Math.abs(x - mx) > 2) {
                    bed(p, x, y, z0, f.color);
                    bed(p, x, y, z1 - 1, f.color);
                    p.set(x + 1, y, z0, f.hc("nightstand[facing=south,color=" + f.color + "]"));
                    p.set(x + 1, y, z1, "minecraft:barrel[facing=up]");
                }
                for (int x : columns(x0, x1)) for (int z = z0 + 5; z <= z1 - 5; z += 6) if (Math.abs(z - mz) > 2)
                    tableSet(p, f, x, y, z);
                chest(p, x0, y, z0 + 3, "east", "barracks");
            }
            case GUEST, ROYAL -> {
                boolean royal = room == Room.ROYAL;
                p.box(x0 + 2, y, z0 + 2, x1 - 2, y, z1 - 2, look.carpet());
                int bx = x0 + 2;
                fancyBed(p, f, bx, y, z0, "left");
                fancyBed(p, f, bx + 1, y, z0, "right");
                p.set(bx - 1, y, z0, f.hc("nightstand[facing=south,color=" + f.color + "]"));
                p.set(bx + 2, y, z0, f.hc("nightstand[facing=south,color=" + f.color + "]"));
                p.set(bx - 1, y + 1, z0, "minecraft:lantern");
                // Guarda-roupa, escrivaninha, sofá e mesinha.
                p.set(x1, y, z0, f.hc("cupboard[facing=west,type=2]"));
                p.set(x1, y + 1, z0, f.hc("cupboard[facing=west,type=2]"));
                p.set(x1, y, z0 + 1, f.hc("drawer[facing=west]"));
                p.set(x0, y, z1 - 2, f.hc("desk[facing=east,color=" + f.color + "]"));
                p.set(x0 + 1, y, z1 - 2, f.hc("chair[facing=west,color=" + f.color + "]"));
                p.set(x1, y, z1 - 2, "minecraft:bookshelf");
                p.set(x1, y + 1, z1 - 2, "handcrafted:stackable_book[facing=west,books=2]");
                for (int x = x1 - 4; x <= x1 - 2; x++) p.set(x, y, z1, f.hc("couch[facing=north,color=" + f.color + "]"));
                p.set(x1 - 3, y, z1 - 2, f.hc("side_table[facing=north,color=" + f.color + "]"));
                p.set(x0, y, z1, "minecraft:flowering_azalea");
                if (royal) {
                    for (int x : columns(x0, x1)) for (int z = mz + 3; z <= z1 - 5; z += 5) tableSet(p, f, x, y, z);
                    p.box(x0, y, z0 + 3, x0, y + 2, z0 + 4, "minecraft:bookshelf");
                    p.box(x1, y, mz + 3, x1, y + height - 3, mz + 3, look.banner());
                }
                chest(p, x1, y, z0 + 3, "west", royal ? "treasury" : "bedroom");
            }
            case BATH -> {
                p.walls(mx - 4, y, mz - 4, mx + 4, y, mz + 4, "minecraft:smooth_quartz_slab");
                p.box(mx - 3, y - 1, mz - 3, mx + 3, y - 1, mz + 3, "minecraft:prismarine_bricks");
                p.box(mx - 2, y - 1, mz - 2, mx + 2, y - 1, mz + 2, "minecraft:water");
                for (int x = x0; x <= x1; x += 2) if (Math.abs(x - mx) > 2) {
                    p.set(x, y, z0, "minecraft:water_cauldron[level=3]");
                    p.set(x, y, z1, f.hc("bench[facing=north,color=" + f.color + "]"));
                    p.set(x, y + 2, z0, f.af("shelf[facing=south]"));
                }
                p.set(x0, y, z0 + 2, f.hc("cupboard[facing=east,type=1]"));
                p.set(x1, y, z0 + 2, "minecraft:flowering_azalea");
            }
            case CELLAR -> {
                for (int x = x0; x <= x1; x += 3) if (Math.abs(x - mx) > 1)
                    for (int z = z0; z <= z1; z++) if (Math.abs(z - mz) > 1) {
                        p.set(x, y, z, "minecraft:barrel[facing=east]");
                        p.set(x, y + 1, z, z % 2 == 0 ? "minecraft:barrel[facing=east]" : "handcrafted:berry_jam_jar[facing=east,jars=3]");
                        if (x + 1 <= x1 && z % 3 == 0) p.set(x + 1, y, z, "verden_world:wooden_crate");
                    }
                chest(p, mx + 2, y, z1, "north", "cellar");
            }
            case WAR -> {
                for (int x = mx - 3; x <= mx + 3; x++) for (int z = mz - 2; z <= mz + 2; z++)
                    p.set(x, y, z, look.wood() + "_slab[type=top]");
                p.set(mx, y, mz, "minecraft:cartography_table");
                p.set(mx - 2, y + 1, mz, "minecraft:white_carpet");
                p.set(mx + 2, y + 1, mz, "minecraft:candle[candles=4,lit=true]");
                for (int x = mx - 3; x <= mx + 3; x += 2) {
                    p.set(x, y, mz - 3, f.hc("chair[facing=south,color=" + f.color + "]"));
                    p.set(x, y, mz + 3, f.hc("chair[facing=north,color=" + f.color + "]"));
                }
                for (int x = x0 + 1; x <= x1 - 1; x += 4) if (Math.abs(x - mx) > 2) {
                    p.box(x, y + 2, z0, x, y + height - 3, z0, look.banner());
                    p.set(x, y, z0, f.hc("drawer[facing=south]"));
                }
                sideboards(p, f, x0, z0, x1, z1, y);
                chest(p, x0, y, z1 - 2, "east", look.loot());
            }
            case STUDY -> {
                for (int x = x0; x <= x1; x++) if (Math.abs(x - mx) > 2) p.box(x, y, z0, x, y + 2, z0, "minecraft:bookshelf");
                for (int x : columns(x0, x1)) for (int z = z0 + 4; z <= z1 - 3; z += 5) if (Math.abs(z - mz) > 1) {
                    p.set(x, y, z, f.hc("desk[facing=south,color=" + f.color + "]"));
                    p.set(x, y + 1, z, "handcrafted:stackable_book[facing=south,books=" + (1 + Math.floorMod(x + z, 4)) + "]");
                    p.set(x, y, z + 1, f.hc("chair[facing=north,color=" + f.color + "]"));
                    p.set(x + 1, y, z, f.hc("side_table[facing=south,color=" + f.color + "]"));
                }
                p.set(x0, y, mz - 3, "minecraft:enchanting_table");
                p.set(x1, y, mz - 3, "minecraft:brewing_stand");
                sideboards(p, f, x0, z0, x1, z1, y);
                chest(p, x1, y, z1 - 2, "west", "library");
            }
            case TREASURY -> {
                for (int x = x0 + 1; x <= x1 - 1; x += 3) if (Math.abs(x - mx) > 2) {
                    chest(p, x, y, z0, "south", "treasury");
                    p.set(x, y, z1, "minecraft:gold_block");
                    p.set(x, y + 1, z1, "handcrafted:golden_thin_pot");
                }
                for (int x : columns(x0, x1)) for (int z = z0 + 4; z <= z1 - 4; z += 4) if (Math.abs(z - mz) > 1) {
                    p.set(x, y, z, "verden_world:marmore_coluna");
                    p.set(x, y + 1, z, "handcrafted:golden_wide_pot");
                }
                p.set(mx + 2, y, mz + 2, "minecraft:amethyst_block");
            }
            case CHAPEL -> {
                p.box(mx - 1, y, z0 + 2, mx + 1, y, z1, look.carpet());
                p.box(mx - 3, y, z0, mx + 3, y, z0, "minecraft:gold_block");
                for (int x = mx - 3; x <= mx + 3; x += 2) p.set(x, y + 1, z0, "minecraft:candle[candles=4,lit=true]");
                for (int z = z0 + 4; z <= z1 - 2; z += 2) if (Math.abs(z - mz) > 1)
                    for (int x = x0 + 1; x <= x1 - 1; x++)
                        if (Math.abs(x - mx) > 2) p.set(x, y, z, f.hc("dining_bench[facing=north]"));
                chest(p, x0, y, z0 + 2, "east", "curios");
            }
            case STAIRS -> { }
            case LOUNGE -> {
                // Lareira na parede norte, ao lado da porta.
                int fx = x0 + 3;
                p.box(fx - 2, y, z0, fx + 2, y + 3, z0, "minecraft:bricks");
                p.box(fx - 1, y, z0, fx + 1, y + 1, z0, "minecraft:air");
                p.set(fx, y, z0, "minecraft:campfire[lit=true]");
                for (int x = fx - 1; x <= fx + 1; x++) p.set(x, y, z0 + 3, f.hc("couch[facing=north,color=" + f.color + "]"));
                for (int x : columns(x0, x1)) for (int z = z0 + 5; z <= z1 - 3; z += 6) if (Math.abs(z - mz) > 2) {
                    p.box(x - 2, y, z - 2, x + 2, y, z + 2, look.carpet());
                    p.set(x, y, z, f.af("table"));
                    p.set(x, y + 1, z, "handcrafted:terracotta_cup[facing=south,pieces=3]");
                    p.set(x - 2, y, z, "another_furniture:" + f.color + "_sofa[facing=east]");
                    p.set(x + 2, y, z, "another_furniture:" + f.color + "_sofa[facing=west]");
                    p.set(x, y, z - 2, f.hc("chair[facing=south,color=" + f.color + "]"));
                }
                for (int x : new int[]{x0, x1}) {
                    p.set(x, y, z1, "minecraft:flowering_azalea");
                    p.set(x, y, z0 + 2, "another_furniture:" + f.color + "_lamp[base=true,facing=up,lit=true]");
                }
                sideboards(p, f, x0, z0, x1, z1, y);
                chest(p, x1, y, z0, "west", "bedroom");
            }
            case GALLERY -> {
                String[] art = {"red", "blue", "green", "purple", "orange", "cyan"};
                for (int x = x0 + 1, n = 0; x + 2 <= x1; x += 5, n++) {
                    if (Math.abs(x + 1 - mx) <= 3) continue;
                    p.box(x, y + 1, z0 - 1, x + 2, y + 4, z0 - 1, "minecraft:gold_block");
                    p.box(x + 1, y + 2, z0 - 1, x + 1, y + 3, z0 - 1, "minecraft:" + art[n % art.length] + "_glazed_terracotta");
                }
                for (int x : columns(x0, x1)) for (int z = z0 + 4; z <= z1 - 3; z += 5) if (Math.abs(z - mz) > 1) {
                    p.set(x, y, z, "verden_world:marmore_coluna");
                    p.set(x, y + 1, z, "handcrafted:" + (z % 2 == 0 ? "blue_glazed_thick_pot" : "white_glazed_wide_pot"));
                    p.set(x, y, z + 2, f.hc("bench[facing=north,color=" + f.color + "]"));
                }
                chest(p, x0, y, z1 - 2, "east", "curios");
            }
            case DRESSING -> {
                for (int z = z0; z <= z1; z++) if (Math.abs(z - mz) > 1) {
                    p.set(x0, y, z, f.hc("cupboard[facing=east,type=1]"));
                    p.set(x0, y + 1, z, f.hc("cupboard[facing=east,type=2]"));
                    p.set(x1, y, z, f.af("drawer[facing=west]"));
                }
                p.box(mx - 2, y, mz - 2, mx + 2, y, mz + 2, look.carpet());
                p.set(mx + 2, y, z0, "minecraft:loom[facing=south]");
                p.set(mx - 2, y, z0 + 1, "another_furniture:" + f.color + "_tall_stool");
                chest(p, mx + 2, y, z1, "north", "bedroom");
            }
            case ASSEMBLY -> {
                p.box(mx - 1, y, z0 + 5, mx + 1, y, z1, look.carpet());
                p.box(mx - 4, y, z0 + 1, mx + 4, y, z0 + 2, look.trim());
                p.set(mx, y + 1, z0 + 2, "minecraft:lectern[facing=south]");
                for (int z = z0 + 7; z <= z1 - 3; z += 3) if (Math.abs(z - mz) > 1)
                    for (int x = x0 + 2; x <= x1 - 2; x++)
                        if (Math.abs(x - mx) > 2) p.set(x, y, z, f.hc("dining_bench[facing=north]"));
                for (int x = x0 + 2; x <= x1 - 2; x += 8) p.box(x, y + 1, z0, x, y + height - 2, z0, look.banner());
            }
        }
    }

    /** Madeira e cor dos móveis, tiradas do estilo do castelo. */
    private static final class Fit {
        final String wood, color;

        Fit(Look look) {
            wood = look.wood().substring(look.wood().indexOf(':') + 1);
            color = look.carpet().substring(look.carpet().indexOf(':') + 1).replace("_carpet", "");
        }

        String hc(String piece) { return "handcrafted:" + wood + "_" + piece; }

        String af(String piece) { return "another_furniture:" + wood + "_" + piece; }
    }

    /** Fileiras de móveis: o centro de cada metade da sala, repetido nas salas largas. */
    private static List<Integer> columns(int x0, int x1) {
        List<Integer> xs = new ArrayList<>();
        int mx = (x0 + x1) / 2;
        for (int x = x0 + 2; x <= x1 - 2; x += 5) if (Math.abs(x - mx) >= 2) xs.add(x);
        return xs;
    }

    /** Gavetas, louça e prateleiras encostadas nas paredes leste e oeste. */
    private static void sideboards(Plan p, Fit f, int x0, int z0, int x1, int z1, int y) {
        int mz = (z0 + z1) / 2;
        for (int z = z0 + 4; z <= z1 - 4; z += 2) if (Math.abs(z - mz) > 2) {
            p.set(x0, y, z, f.hc("drawer[facing=east]"));
            p.set(x0, y + 1, z, "handcrafted:white_crockery_combo[facing=east]");
            p.set(x1, y + 2, z, f.hc("shelf[facing=west,type=" + (1 + Math.floorMod(z, 5)) + "]"));
        }
    }

    private static void tableSet(Plan p, Fit f, int x, int y, int z) {
        p.set(x, y, z, f.af("table"));
        p.set(x, y + 1, z, "handcrafted:terracotta_cup[facing=south,pieces=2]");
        p.set(x - 1, y, z, f.af("chair[facing=east]"));
        p.set(x + 1, y, z, f.af("chair[facing=west]"));
    }

    private static void fancyBed(Plan p, Fit f, int x, int y, int z, String shape) {
        String bed = f.hc("fancy_bed[facing=north,color=" + f.color + ",shape=" + shape + ",part=");
        p.set(x, y, z, bed + "head]");
        p.set(x, y, z + 1, bed + "foot]");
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

    private static final Map<Key, List<Post>> POSTS = new ConcurrentHashMap<>();

    /** Os postos da corte de um castelo, já em coordenadas do mundo. */
    public static List<Post> posts(VerdenTerrain terrain, Site site) {
        Location at = terrain.byId.get(site.location());
        if (at == null) return List.of();
        return POSTS.computeIfAbsent(new Key(terrain, site.location()), key -> {
            int cx = at.x + site.dx(), cz = at.z + site.dz(), base = terrain.sample(cx, cz).surface + 1;
            Plan plan = new Plan();
            switch (site.kingdom()) {
                case "flerin" -> zigurate(plan);
                case "jord" -> jord(plan);
                case "veroogh" -> veroogh(plan);
                default -> nagdaar(plan);
            }
            return plan.posts.stream()
                    .map(p -> new Post(p.profile(), cx + p.x(), base + p.y(), cz + p.z(), p.yaw())).toList();
        });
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

        // Corte: a rainha diante do trono, o arauto e a guarda nas portas e corredores.
        p.post("rainha_harley", 0, storey + 3, -51, 0);
        p.post("arauto", 6, storey, -41, 90);
        p.guards("guard_veroogh", 7, storey, -44, 0);
        p.guards("guard_veroogh", 6, storey, 2, 0);
        p.guards("guard_veroogh", 3, 0, 49, 0);
        for (int f : new int[]{0, 1, 5}) p.guards("guard_veroogh", 47, f * storey, 0, 0);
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
        p.set(0, y + 3, -52, "verden_world:trono_real[facing=south]");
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
     * altas com vitrais cobertas por cortinas, longos corredores que se cruzam, estátuas de
     * guerreiros, colunas negras e a porta de madeira escura do salão do trono, com o piso em
     * espiral e o trono sobre três degraus. O salão ocupa sozinho a metade norte, com pé-direito duplo.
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

        jordThrone(p, hill, storey, look);

        // A mesma planta em todos os andares: galeria central, dois corredores e salas regulares.
        String[][] front = {
                {"Cozinha", "Adega", "Sala da guarda", "Armaria", "Refeitório"},
                {"Sala de música", "Salão de jantar real", "Alojamento dos criados", "Galeria dos antepassados", "Capela do castelo"},
                {"Gabinete do rei", "Aposentos do rei Konge", "Quarto de vestir", "Sala de audiências", "Aposentos da família real"},
                {"Alojamento da Guarda Real", "Sala de armas da Guarda", "Quarto de banho", "Sala de estar", "Quarto dos capitães"}};
        Room[][] kinds = {
                {Room.KITCHEN, Room.CELLAR, Room.BARRACKS, Room.ARMORY, Room.DINING},
                {Room.LOUNGE, Room.DINING, Room.BARRACKS, Room.GALLERY, Room.CHAPEL},
                {Room.STUDY, Room.ROYAL, Room.DRESSING, Room.LOUNGE, Room.ROYAL},
                {Room.BARRACKS, Room.ARMORY, Room.BATH, Room.LOUNGE, Room.GUEST}};
        for (int f = 0; f < floors; f++) {
            int y = hill + f * storey, ceil = y + storey - 2;
            room(p, front[f][0], kinds[f][0], -16, -2, -6, 13, y, storey, "OL", look);
            room(p, front[f][1], kinds[f][1], -16, 19, -6, 34, y, storey, "OL", look);
            room(p, front[f][2], kinds[f][2], -33, 19, -22, 34, y, storey, "L", look);
            room(p, front[f][3], kinds[f][3], 6, -2, 16, 13, y, storey, "OL", look);
            room(p, front[f][4], kinds[f][4], 6, 19, 16, 34, y, storey, "OL", look);
            // Salas das escadas, uma de cada lado.
            for (int side : new int[]{-1, 1}) {
                p.walls(side < 0 ? -34 : 21, y, -3, side < 0 ? -21 : 34, ceil, 14, look.wall());
                passage(p, side < 0 ? -22 : 19, 4, side < 0 ? -19 : 22, 6, y, look);
                p.chambers.add(new Chamber("Escadaria " + (side < 0 ? "oeste" : "leste"), side < 0 ? -25 : 22, y, 8, side < 0 ? -22 : 25, 12));
            }
            // Corredores com lanternas e, no central, colunas negras e estátuas de guerreiros.
            for (int x : new int[]{-19, 0, 19}) for (int z = 2; z <= 32; z += 6) chandelier(p, x, ceil + 1, z, 2);
            for (int z = 2; z <= 32; z += 10) for (int x : new int[]{-4, 4}) {
                if (Math.abs(z - (x < 0 ? 5 : 26)) < 3) continue;
                p.box(x, y, z, x, ceil, z, look.pillar());
            }
            for (int[] statue : new int[][]{{-4, 16}, {4, 16}}) {
                p.set(statue[0], y, statue[1], look.trim());
                p.set(statue[0], y + 1, statue[1], "minecraft:waxed_weathered_cut_copper");
                p.set(statue[0], y + 2, statue[1], "minecraft:waxed_exposed_copper");
            }
        }
        p.chambers.add(new Chamber("Antessala das colunas", -3, hill, -2, 3, 10));
        p.chambers.add(new Chamber("Descida às masmorras", 22, hill, 19, 27, 34));
        // Sala com a descida para as masmorras, a leste.
        p.walls(21, hill, 18, 34, hill + storey - 2, 35, look.wall());
        passage(p, 19, 25, 22, 27, hill, look);
        for (int i = 0; i < 8; i++) p.box(29, hill - 8 + i + 1, 32 - i, 31, hill - 8 + i + 3, 32 - i, "minecraft:air");
        for (int i = 0; i < 8; i++) p.box(29, hill - 8 + i, 32 - i, 31, hill - 8 + i, 32 - i, look.wood() + "_stairs[facing=north]");
        int f1 = hill + storey;
        room(p, "Depósito de tapeçarias", Room.CELLAR, 22, 19, 33, 34, f1, storey, "O", look);
        for (int f = 2; f < floors; f++)
            room(p, f == 2 ? "Biblioteca dos conselheiros" : "Quarto de hóspedes da torre", f == 2 ? Room.LIBRARY : Room.GUEST,
                    22, 19, 33, 34, hill + f * storey, storey, "O", look);

        // Metade norte dos dois andares de cima, sobre o salão do trono.
        String[][] back = {
                {"Sala do conselho", "Sala de mapas", "Biblioteca", "Tesouro"},
                {"Quarto de hóspedes 1", "Quarto de hóspedes 2", "Quarto de hóspedes 3", "Quarto de hóspedes 4"}};
        Room[][] backKinds = {{Room.WAR, Room.STUDY, Room.LIBRARY, Room.TREASURY}, {Room.GUEST, Room.GUEST, Room.GUEST, Room.GUEST}};
        for (int f = 2; f < floors; f++) {
            int y = hill + f * storey;
            room(p, back[f - 2][0], backKinds[f - 2][0], -33, -35, -6, -21, y, storey, "L", look);
            room(p, back[f - 2][1], backKinds[f - 2][1], -33, -19, -6, -5, y, storey, "L", look);
            room(p, back[f - 2][2], backKinds[f - 2][2], 6, -35, 33, -21, y, storey, "O", look);
            room(p, back[f - 2][3], backKinds[f - 2][3], 6, -19, 33, -5, y, storey, "O", look);
            passage(p, -4, -5, 4, -3, y, look);
            for (int z = -32; z <= -8; z += 6) chandelier(p, 0, y + storey - 1, z, 2);
        }
        stairwell(p, 26, -2, hill, storey, floors, look);
        stairwell(p, -32, -2, hill, storey, floors, look);

        // Sacada do rei, voltada para a cidade.
        int f2 = hill + 2 * storey;
        p.box(-8, f2 - 1, 37, 8, f2 - 1, 41, look.trim());
        for (int x = -8; x <= 8; x++) p.set(x, f2, 41, "minecraft:polished_blackstone_brick_wall");
        for (int z = 37; z <= 40; z++) for (int x : new int[]{-8, 8}) p.set(x, f2, z, "minecraft:polished_blackstone_brick_wall");
        passage(p, -1, 34, 1, 37, f2, look);
        p.chambers.add(new Chamber("Sacada do rei", -7, f2, 38, 7, 40));

        // Corte de Jord: o rei no alto dos três degraus e a guarda de armadura escura.
        p.post("rei_konge", 0, hill + 3, -32, 0);
        p.post("arauto", -6, hill, -18, -90);
        p.guards("guard_jord", 8, hill, -26, 0);
        p.guards("guard_jord", 2, hill, -1, 0);
        p.guards("guard_jord", 5, hill, 40, 0);
        p.guards("guard_jord", 3, f2, 33, 0);

        // Portão de ferro e a grande porta.
        p.box(-4, hill, 35, 4, hill + 6, 37, "minecraft:air");
        for (int x = -4; x <= 4; x++) p.box(x, hill + 5, 36, x, hill + 6, 36, "minecraft:iron_bars[east=true,west=true]");
        for (int x : new int[]{-6, 6}) p.box(x, hill, 37, x, hill + 12, 37, look.pillar());
        // Vitrais púrpura e cortinas pesadas cobrindo as janelas por dentro.
        for (int f = 0; f < floors; f++) for (int x = -29; x <= 25; x += 16) for (int z : new int[]{-36, 36}) {
            if (Math.abs(x) < 8 && z > 0 || f < 2 && z < 0) continue;
            int base = hill + f * storey, inside = z + (z < 0 ? 1 : -1);
            p.box(x, base + 1, z, x + 2, base + 5, z, "minecraft:purple_stained_glass");
            for (int dx = 0; dx <= 2; dx++) for (int dy = 1; dy <= 5; dy++)
                p.set(x + dx, base + dy, inside, "another_furniture:black_curtain[facing=" + (z < 0 ? "south" : "north")
                        + ",horizontal=" + (dx == 0 ? "left" : dx == 2 ? "right" : "middle")
                        + ",vertical=" + (dy == 5 ? "up" : "down") + ",open=false]");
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
        // O salão vai de parede a parede: nada o atravessa nem sobra cômodo morto ao redor.
        p.box(-33, y, z0, 33, ceil, z1, "minecraft:air");
        p.box(-33, y, -4, 33, ceil, -4, look.wall());
        // Porta imensa de madeira escura reforçada.
        p.box(-4, y, -4, 4, y + 6, -3, "minecraft:air");
        for (int x : new int[]{-5, 5}) p.box(x, y, -4, x, y + 7, -4, "minecraft:dark_oak_log[axis=y]");
        p.box(-5, y + 7, -4, 5, y + 7, -4, "minecraft:iron_block");
        for (int x = -33; x <= 33; x++) for (int z = z0; z <= z1; z++) {
            double radius = Math.hypot(x, z - (z0 + 7)), angle = Math.atan2(z - (z0 + 7), x);
            boolean arm = Math.floorMod((int) Math.floor(radius / 3.0 - angle * 2.0 / Math.PI), 2) == 0;
            p.set(x, y - 1, z, arm ? "minecraft:polished_blackstone" : "minecraft:polished_deepslate");
        }
        for (int z = z0 + 8; z <= z1 - 3; z += 6) {
            for (int x : new int[]{-18, 18}) p.box(x, y, z, x, ceil, z, look.pillar());
            for (int x : new int[]{-9, 9}) chandelier(p, x, ceil + 1, z, 5);
            // Grandes tapeçarias nas paredes.
            for (int x : new int[]{-33, 33}) p.box(x, y + 2, z - 1, x, ceil - 2, z + 1, look.banner());
            for (int x : new int[]{-23, 23}) p.set(x, y, z, "verden_world:braseiro_ferro");
        }
        p.box(-1, y, z0 + 9, 1, y, z1 + 1, "minecraft:red_carpet");
        for (int step = 0; step < 3; step++)
            p.box(-7 + step, y + step, z0, 7 - step, y + step, z0 + 8 - step * 2, look.trim());
        p.set(0, y + 3, z0 + 2, "handcrafted:dark_oak_chair[facing=south,color=red]");
        p.box(-1, y + 3, z0 + 1, 1, y + 8, z0 + 1, "minecraft:iron_block");
        for (int x : new int[]{-3, 3}) {
            p.box(x, y + 3, z0 + 1, x, y + 10, z0 + 1, look.pillar());
            p.set(x, y + 11, z0 + 1, "minecraft:soul_lantern");
        }
        // Armário baixo de madeira antiga embutido na parede lateral.
        for (int z = z0 + 4; z <= z0 + 6; z++) p.set(33, y, z, "handcrafted:dark_oak_drawer[facing=west]");
        chest(p, 33, y, z0 + 7, "west", "treasury");
        p.chambers.add(new Chamber("Salão do trono", -20, y, -26, 20, -8));
    }

    // ------------------------------------------------------------------ Zigurate de Arenito

    /**
     * Zigurate de Arenito: degraus dourados com uma escadaria que sobe em espiral por fora,
     * corredor de afrescos, arco de mármore e ouro para o grande salão e, no topo, a sala do trono
     * de janelas amplas. Por dentro, cada andar tem um salão central, salas dos dois lados e a
     * escada numa sala própria a oeste, que não atravessa a sala do trono.
     */
    private static void zigurate(Plan p) {
        Look look = new Look("minecraft:cut_sandstone", "minecraft:chiseled_sandstone", "minecraft:smooth_sandstone",
                "minecraft:quartz_pillar", "minecraft:smooth_red_sandstone", "minecraft:yellow_stained_glass",
                "minecraft:yellow_wool", "minecraft:orange_carpet", "minecraft:acacia", "minecraft:lantern",
                "armory_flerin");
        int[] half = {48, 41, 34, 27, 20};
        int storey = 8, top = 4 * storey;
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
        }

        String[][] names = {
                {"Armaria", "Sala da guarda", "Cozinha", "Despensa", "Refeitório", "Alojamento dos servos", "Sala dos curandeiros", "Banhos dos servos"},
                {"Biblioteca de pergaminhos", "Sala dos escribas", "Sala de estudos", "Arquivo do reino",
                        "Sala do conselho", "Alto Comando", "Salão de refeições dos nobres", "Sala de música"},
                {"Quarto de hóspedes 1", "Quarto de hóspedes 2", "Banhos", "Sala de estar",
                        "Quarto de hóspedes 3", "Quarto de hóspedes 4", "Sala dos nobres", "Quarto de vestir"},
                {"Aposentos da rainha Lena", "Santuário", "Antecâmara real", "Sala de jantar da família",
                        "Aposentos do príncipe", "Tesouro dos Mubarak", "Gabinete da rainha", "Banho real"}};
        Room[][] kinds = {
                {Room.ARMORY, Room.BARRACKS, Room.KITCHEN, Room.CELLAR, Room.DINING, Room.BARRACKS, Room.STUDY, Room.BATH},
                {Room.LIBRARY, Room.STUDY, Room.STUDY, Room.LIBRARY, Room.WAR, Room.WAR, Room.DINING, Room.LOUNGE},
                {Room.GUEST, Room.GUEST, Room.BATH, Room.LOUNGE, Room.GUEST, Room.GUEST, Room.LOUNGE, Room.DRESSING},
                {Room.ROYAL, Room.CHAPEL, Room.LOUNGE, Room.DINING, Room.ROYAL, Room.TREASURY, Room.STUDY, Room.BATH}};
        for (int level = 0; level < 4; level++) {
            int h = half[level] - 1, y = level * storey;
            List<int[]> north = bands(-h, 10, level < 2 ? 3 : 2);
            List<int[]> west = new ArrayList<>(north), east = new ArrayList<>(north);
            east.add(new int[]{12, 19});
            west.add(new int[]{21, h});
            east.add(new int[]{21, h});
            int n = 0;
            for (int[] band : west) room(p, names[level][n % 4], kinds[level][n++ % 4], -h, band[0], -13, band[1], y, storey, "L", look);
            // Os três ou quatro primeiros nomes vão a oeste; os demais, a leste.
            int m = 0;
            for (int[] band : east) room(p, names[level][4 + m % 4] + (m >= 4 ? " II" : ""), kinds[level][4 + m++ % 4], 13, band[0], h, band[1], y, storey, "O", look);
            // Sala da escada.
            p.walls(-h - 1, y, 11, -12, y + storey - 2, 20, look.wall());
            passage(p, -13, 12, -11, 14, y, look);
            p.chambers.add(new Chamber("Escadaria do " + (level + 1) + "º degrau", -h, y, 12, -13, 13));
        }

        // Térreo: corredor dos afrescos, arco de mármore e ouro e o salão da assembleia.
        room(p, "Grande salão da assembleia", Room.ASSEMBLY, -11, -47, 11, 19, 0, storey, "", look);
        passage(p, -12, 3, -10, 5, 0, look);
        for (int[] band : bands(-47, 10, 3)) {
            int mz = (band[0] + band[1]) / 2;
            passage(p, -14, mz - 1, -11, mz + 1, 0, look);
            passage(p, 11, mz - 1, 14, mz + 1, 0, look);
        }
        passage(p, -14, 33, -11, 35, 0, look);
        passage(p, 11, 33, 14, 35, 0, look);
        passage(p, 11, 14, 14, 16, 0, look);
        p.box(-11, 0, 21, 11, 6, 47, "minecraft:air");
        for (int x : new int[]{-12, 12}) p.box(x, 0, 21, x, 6, 47, look.wall());
        passage(p, -13, 33, -11, 35, 0, look);
        passage(p, 11, 33, 13, 35, 0, look);
        String[] fresco = {"orange", "yellow", "brown", "red"};
        for (int z = 23; z <= 44; z += 7) for (int x : new int[]{-12, 12}) {
            if (Math.abs(z + 1 - 34) < 4) continue;
            p.box(x, 2, z, x, 4, z + 2, "minecraft:" + fresco[(z / 7) % fresco.length] + "_glazed_terracotta");
        }
        for (int z = 25; z <= 45; z += 5) for (int x : new int[]{-7, 7}) {
            p.box(x, 0, z, x, 6, z, look.pillar());
            p.set(x, 0, z + 1, "minecraft:candle[candles=4,lit=true]");
            chandelier(p, x / 2, 7, z, 2);
        }
        p.box(-1, 0, 21, 1, 0, 47, look.carpet());
        p.box(-11, 0, 20, 11, 6, 20, look.wall());
        p.box(-4, 0, 20, 4, 5, 20, "minecraft:air");
        for (int x : new int[]{-5, 5}) p.box(x, 0, 20, x, 6, 20, "minecraft:smooth_quartz");
        p.box(-5, 6, 20, 5, 6, 20, "minecraft:gold_block");
        p.box(-1, 0, 17, 1, 0, 20, look.carpet());
        // Salões centrais dos degraus do meio.
        String[] halls = {"Galeria dos pergaminhos", "Galeria dos hóspedes", "Salão da família Mubarak"};
        for (int level = 1; level < 4; level++) {
            int h = half[level] - 1, y = level * storey;
            p.chambers.add(new Chamber(halls[level - 1], -10, y, -h, 10, h));
            p.box(-1, y, -h, 1, y, h, look.carpet());
            for (int z = -h + 4; z <= h - 4; z += 7) {
                for (int x : new int[]{-8, 8}) {
                    p.box(x, y, z, x, y + storey - 2, z, look.pillar());
                    p.set(x, y, z + 2, "handcrafted:acacia_bench[facing=" + (x < 0 ? "east" : "west") + ",color=orange]");
                    p.set(x, y, z - 2, "handcrafted:terracotta_wide_pot");
                }
                chandelier(p, 0, y + storey - 1, z, 2);
            }
        }

        zigurateThrone(p, top, storey, look);
        stairwell(p, -19, 12, 0, storey, half.length, look);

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

    /** Divide o intervalo em faixas iguais separadas por uma parede. */
    private static List<int[]> bands(int from, int to, int count) {
        List<int[]> out = new ArrayList<>();
        int size = (to - from + 1 - (count - 1)) / count, at = from;
        for (int i = 0; i < count; i++) {
            int end = i == count - 1 ? to : at + size - 1;
            out.add(new int[]{at, end});
            at = end + 2;
        }
        return out;
    }

    /** Topo: vestíbulo com a escada ao sul e, atrás da porta imponente, a sala do trono livre. */
    private static void zigurateThrone(Plan p, int top, int storey, Look look) {
        // Janelas amplas e arqueadas.
        for (int i = -15; i <= 9; i += 8) {
            p.box(i, top + 1, -20, i + 4, top + 4, -20, "minecraft:air");
            p.box(i + 1, top + 5, -20, i + 3, top + 5, -20, "minecraft:air");
        }
        for (int i = -15; i <= 1; i += 8) for (int x : new int[]{-20, 20}) {
            p.box(x, top + 1, i, x, top + 4, i + 4, "minecraft:air");
            p.box(x, top + 5, i + 1, x, top + 5, i + 3, "minecraft:air");
        }
        // Parede e porta entre o vestíbulo e o trono.
        p.box(-19, top, 11, 19, top + storey - 2, 11, look.wall());
        p.box(-3, top, 11, 3, top + 4, 11, "minecraft:air");
        for (int x : new int[]{-4, 4}) p.box(x, top, 11, x, top + 5, 11, "minecraft:smooth_quartz");
        p.box(-4, top + 5, 11, 4, top + 5, 11, "minecraft:gold_block");
        // Enorme mosaico de Lys na parede oeste da sala do trono.
        String[] lys = {"yellow", "lime", "light_blue", "pink", "orange"};
        for (int z = -8; z <= 8; z++) for (int y = 0; y <= 6; y++)
            if (z * z / 72.0 + (y - 3) * (y - 3) / 12.0 <= 1)
                p.set(-20, top + y, z - 2, "minecraft:" + lys[Math.floorMod(z * 3 + y * 5, lys.length)] + "_glazed_terracotta");
        // Trono de pedra branca, ouro e pedras preciosas sobre o pedestal de mármore.
        p.box(-5, top, -19, 5, top, -13, "minecraft:polished_diorite");
        p.box(-3, top + 1, -19, 3, top + 1, -15, "minecraft:smooth_quartz");
        p.set(0, top + 2, -17, "verden_world:trono_real[facing=south]");
        // Poltronas da corte e tapeçarias entre as janelas.
        for (int x : new int[]{-3, 3}) p.set(x, top + 2, -16, "verden_world:poltrona_real[facing=south]");
        for (int x : new int[]{-9, 7}) p.set(x, top + 4, -19, "verden_world:tapecaria_flerin[facing=south]");
        p.box(-1, top + 2, -18, 1, top + 5, -18, "minecraft:smooth_quartz");
        p.set(0, top + 6, -18, "minecraft:gold_block");
        p.set(0, top + 4, -17, "minecraft:emerald_block");
        for (int x : new int[]{-1, 1}) p.set(x, top + 2, -17, "minecraft:gold_block");
        p.box(-1, top, -12, 1, top, 19, look.carpet());
        for (int z = -12; z <= 6; z += 6) for (int x : new int[]{-12, 12}) {
            p.box(x, top, z, x, top + storey - 2, z, look.pillar());
            chandelier(p, x / 2, top + storey - 1, z, 2);
            p.set(x < 0 ? x - 3 : x + 3, top, z, "handcrafted:golden_wide_pot");
        }
        for (int z = -16; z <= 4; z += 10) p.box(19, top + 1, z + 8, 19, top + 5, z + 8, look.banner());
        for (int x : new int[]{-8, 8}) p.set(x, top, -16, "verden_world:braseiro_ferro");
        // Vestíbulo: bancos para quem espera a audiência.
        for (int x = 6; x <= 16; x += 2) p.set(x, top, 19, "handcrafted:acacia_bench[facing=north,color=orange]");
        p.box(-3, top, 20, 3, top + 3, 20, "minecraft:air");
        p.chambers.add(new Chamber("Sala do trono", -10, top, -10, 10, 8));
        p.chambers.add(new Chamber("Vestíbulo do trono", -10, top, 13, 16, 18));
        p.chambers.add(new Chamber("Parapeito", -18, top, 21, 18, 26));

        // Corte de Flerin: a rainha Lena no pedestal, o arauto e os cavaleiros com lanças.
        p.post("rainha_lena", 0, top + 2, -16, 0);
        p.post("arauto", 5, top, 8, 180);
        p.guards("guard_flerin", 7, top, -11, 0);
        p.guards("guard_flerin", 5, top, 14, 0);
        p.guards("guard_flerin", 3, 0, 53, 0);
        // Cúpula baixa sobre a sala do trono.
        pitched(p, -20, -20, 20, 20, top + 8, 4, look.roof());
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
        p.guards("guard_nagdaar", 3, 0, 61, 0);
        p.guards("guard_nagdaar", 5, 0, 36, 0);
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
        p.set(0, y + 3, -28, "verden_world:trono_real[facing=south]");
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

        // Corte de Nagdaar: Kizaki no trono de osso, o Cavaleiro Esmeralda ao lado e a guarda.
        p.post("rei_kizaki", 0, y + 3, -27, 0);
        p.post("cavaleiro_esmeralda", 5, y, -18, 45);
        p.guards("guard_nagdaar", 10, y, -20, 0);
        p.guards("guard_nagdaar", 10, y, 20, 0);
    }
}
