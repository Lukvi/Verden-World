package io.github.lukvi.verdenworld.world;

import static io.github.lukvi.verdenworld.world.CastleStructures.LOOT;
import static io.github.lukvi.verdenworld.world.CityStructures.SIGN;

/**
 * Um prédio de cidade, voltado para a rua. {@code u} corre ao longo da fachada, {@code v} entra no
 * prédio (0 é a fachada, -1 é a rua) e {@code y} conta a partir do piso do térreo.
 */
final class House {
    private static final int STOREY = 4;

    private final CityStructures.Painter paint;
    private final CityStructures.Building b;
    private final CityStructures.Theme theme;
    private final int width, depth, seed, base, floors;
    private final boolean alongX, noble;
    private final String front, into, plusU, minusU;
    private final String wall, frame, floor, foundation, roofBlock, roofStairs, pane;

    House(CityStructures.Painter paint, CityStructures.Building b) {
        this.paint = paint;
        this.b = b;
        this.theme = paint.spec.theme();
        this.seed = b.seed();
        this.base = b.base();
        this.floors = b.floors();
        this.noble = b.use() == CityStructures.Use.MANOR;
        this.alongX = b.face() == CityStructures.Face.NORTH || b.face() == CityStructures.Face.SOUTH;
        this.width = (alongX ? b.x1() - b.x0() : b.z1() - b.z0()) + 1;
        this.depth = (alongX ? b.z1() - b.z0() : b.x1() - b.x0()) + 1;
        this.front = b.face().name().toLowerCase(java.util.Locale.ROOT);
        this.into = switch (b.face()) {
            case NORTH -> "south";
            case SOUTH -> "north";
            case WEST -> "east";
            case EAST -> "west";
        };
        this.plusU = alongX ? "east" : "south";
        this.minusU = alongX ? "west" : "north";
        switch (theme) {
            case ADOBE -> {
                wall = pick(seed, "minecraft:terracotta", "minecraft:smooth_sandstone", "minecraft:mud_bricks",
                        "minecraft:white_terracotta", "minecraft:terracotta", "minecraft:packed_mud", "minecraft:smooth_sandstone",
                        "minecraft:yellow_terracotta", "minecraft:orange_terracotta");
                frame = pick(seed >> 3, "minecraft:cut_sandstone", "minecraft:stripped_acacia_log[axis=y]", "minecraft:mud_bricks");
                floor = "minecraft:smooth_sandstone";
                foundation = "minecraft:sandstone";
                roofBlock = "minecraft:smooth_sandstone";
                roofStairs = "minecraft:smooth_sandstone_stairs";
                pane = "minecraft:" + pick(seed >> 6, "orange", "cyan", "yellow", "red", "light_blue", "lime") + "_stained_glass_pane";
            }
            case DARK -> {
                wall = pick(seed, "minecraft:deepslate_bricks", "minecraft:stone_bricks", "minecraft:tuff_bricks",
                        "minecraft:deepslate_bricks", "minecraft:cobbled_deepslate", "minecraft:polished_tuff");
                frame = pick(seed >> 3, "minecraft:polished_blackstone", "minecraft:dark_oak_log[axis=y]", "minecraft:polished_deepslate");
                floor = "minecraft:dark_oak_planks";
                foundation = "minecraft:cobbled_deepslate";
                String roof = pick(seed >> 6, "deepslate_tile", "deepslate_tile", "polished_blackstone_brick", "dark_oak");
                roofStairs = "minecraft:" + roof + "_stairs";
                roofBlock = roof.equals("dark_oak") ? "minecraft:dark_oak_planks" : "minecraft:" + roof + "s";
                pane = seed % 7 == 0 ? "minecraft:purple_stained_glass_pane" : "minecraft:glass_pane";
            }
            case MARBLE -> {
                wall = pick(seed, "minecraft:calcite", "minecraft:smooth_quartz", "minecraft:polished_diorite",
                        "minecraft:white_terracotta", "minecraft:calcite", "minecraft:quartz_bricks");
                frame = pick(seed >> 3, "minecraft:quartz_pillar[axis=y]", "minecraft:stripped_spruce_log[axis=y]", "minecraft:stone_bricks");
                floor = "minecraft:spruce_planks";
                foundation = "minecraft:stone_bricks";
                String roof = pick(seed >> 6, "deepslate_brick", "stone_brick", "deepslate_tile", "dark_prismarine", "stone_brick", "purpur", "spruce", "deepslate_brick");
                roofStairs = "minecraft:" + roof + "_stairs";
                roofBlock = switch (roof) {
                    case "spruce" -> "minecraft:spruce_planks";
                    case "purpur" -> "minecraft:purpur_block";
                    case "dark_prismarine" -> "minecraft:dark_prismarine";
                    default -> "minecraft:" + roof + "s";
                };
                pane = "minecraft:" + (seed % 3 == 0 ? "purple" : seed % 3 == 1 ? "light_blue" : "white") + "_stained_glass_pane";
            }
            case TIMBER -> {
                if (paint.spec.id().equals("maariz")) {
                    // Sobrados coloridos com molduras brancas e telha de barro, inspirados em Salvador.
                    wall = pick(seed, "minecraft:yellow_terracotta", "minecraft:light_blue_terracotta",
                            "minecraft:pink_terracotta", "minecraft:lime_terracotta", "minecraft:orange_terracotta",
                            "minecraft:white_concrete", "minecraft:cyan_terracotta", "minecraft:yellow_concrete");
                    frame = "minecraft:smooth_quartz";
                    floor = "minecraft:spruce_planks";
                    foundation = "minecraft:stone_bricks";
                    roofStairs = "minecraft:brick_stairs";
                    roofBlock = "minecraft:bricks";
                    pane = "minecraft:glass_pane";
                } else {
                    wall = pick(seed, "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
                            "minecraft:oak_planks", "minecraft:spruce_planks");
                    frame = pick(seed >> 3, "minecraft:spruce_log[axis=y]", "minecraft:stripped_oak_log[axis=y]", "minecraft:oak_log[axis=y]");
                    floor = "minecraft:spruce_planks";
                    foundation = "minecraft:cobblestone";
                    String roof = pick(seed >> 6, "spruce", "oak", "dark_oak", "spruce");
                    roofStairs = "minecraft:" + roof + "_stairs";
                    roofBlock = "minecraft:" + roof + "_planks";
                    pane = "minecraft:glass_pane";
                }
            }
            case FROST -> {
                wall = pick(seed, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:andesite",
                        "minecraft:stone_bricks");
                frame = pick(seed >> 3, "minecraft:dark_oak_log[axis=y]", "minecraft:spruce_log[axis=y]", "minecraft:polished_andesite");
                floor = "minecraft:spruce_planks";
                foundation = "minecraft:cobblestone";
                String roof = pick(seed >> 6, "spruce", "dark_oak", "deepslate_tile");
                roofStairs = "minecraft:" + roof + "_stairs";
                // Cumeeira coberta de neve.
                roofBlock = "minecraft:snow_block";
                pane = "minecraft:glass_pane";
            }
            case HELLENIC -> {
                // Grécia antiga: paredes caiadas, cunhais em coluna e telha de barro.
                wall = pick(seed, "minecraft:calcite", "minecraft:smooth_quartz", "minecraft:white_terracotta",
                        "minecraft:calcite", "minecraft:smooth_sandstone", "minecraft:calcite");
                frame = "minecraft:quartz_pillar[axis=y]";
                floor = "minecraft:polished_diorite";
                foundation = "minecraft:stone_bricks";
                String roof = pick(seed >> 6, "brick", "granite", "brick");
                roofStairs = "minecraft:" + roof + "_stairs";
                roofBlock = roof.equals("brick") ? "minecraft:bricks" : "minecraft:granite";
                pane = "minecraft:glass_pane";
            }
            case CANAL -> {
                wall = pick(seed, "minecraft:orange_terracotta", "minecraft:yellow_terracotta", "minecraft:light_blue_terracotta",
                        "minecraft:lime_terracotta", "minecraft:red_terracotta", "minecraft:white_terracotta", "minecraft:pink_terracotta");
                frame = pick(seed >> 3, "minecraft:stripped_dark_oak_log[axis=y]", "minecraft:stone_bricks", "minecraft:bricks");
                floor = "minecraft:oak_planks";
                foundation = "minecraft:stone_bricks";
                String roof = pick(seed >> 6, "brick", "dark_oak", "spruce");
                roofStairs = "minecraft:" + roof + "_stairs";
                roofBlock = roof.equals("brick") ? "minecraft:bricks" : "minecraft:" + roof + "_planks";
                pane = seed % 2 == 0 ? "minecraft:glass_pane" : "minecraft:white_stained_glass_pane";
            }
            case STRAW -> {
                wall = pick(seed, "minecraft:cobbled_deepslate", "minecraft:spruce_planks", "minecraft:polished_tuff",
                        "minecraft:dark_oak_planks");
                frame = pick(seed >> 3, "minecraft:dark_oak_log[axis=y]", "minecraft:spruce_log[axis=y]");
                floor = "minecraft:packed_mud";
                foundation = "minecraft:cobbled_deepslate";
                roofStairs = "minecraft:hay_block[axis=x]";
                roofBlock = "minecraft:hay_block[axis=x]";
                pane = "minecraft:spruce_fence";
            }
            default -> {
                wall = noble ? "minecraft:polished_blackstone_bricks"
                        : pick(seed, "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:mossy_cobblestone",
                        "minecraft:andesite", "minecraft:packed_mud", "minecraft:cracked_stone_bricks");
                frame = pick(seed >> 3, "minecraft:spruce_log[axis=y]", "minecraft:dark_oak_log[axis=y]", "minecraft:stone_bricks");
                floor = "minecraft:spruce_planks";
                foundation = "minecraft:cobblestone";
                String roof = noble ? "polished_blackstone_brick" : pick(seed >> 6, "thatch", "spruce", "dark_oak", "dark_oak", "mud_brick");
                roofStairs = roof.equals("thatch") ? "minecraft:hay_block[axis=x]" : "minecraft:" + roof + "_stairs";
                roofBlock = roof.equals("thatch") ? "minecraft:hay_block[axis=x]"
                        : roof.endsWith("brick") ? "minecraft:" + roof + "s" : "minecraft:" + roof + "_planks";
                pane = "minecraft:iron_bars";
            }
        }
    }

    private static String pick(int seed, String... options) {
        return options[Math.floorMod(seed, options.length)];
    }

    // ------------------------------------------------------------------ pincel local

    private int x(int u, int v) {
        return switch (b.face()) {
            case NORTH, SOUTH -> b.x0() + u;
            case WEST -> b.x0() + v;
            case EAST -> b.x1() - v;
        };
    }

    private int z(int u, int v) {
        return switch (b.face()) {
            case NORTH -> b.z0() + v;
            case SOUTH -> b.z1() - v;
            case WEST, EAST -> b.z0() + u;
        };
    }

    private void put(int u, int v, int y, String id) {
        paint.set(x(u, v), base + y, z(u, v), id);
    }

    private String connect(String id, boolean front) {
        boolean eastWest = front == alongX;
        return id + (eastWest ? "[east=true,west=true]" : "[north=true,south=true]");
    }

    private String loot(String table) {
        return "minecraft:chest[facing=" + front + "]" + LOOT + "verden_world:chests/" + table;
    }

    private String home() { return "home_" + paint.spec.id(); }

    // ------------------------------------------------------------------ construção

    void build() {
        shell();
        if (theme == CityStructures.Theme.ADOBE) flatRoof();
        else gableRoof();
        door();
        furnish();
        upstairs();
        stairs();
        facade();
    }

    private void shell() {
        for (int u = 0; u < width; u++)
            for (int v = 0; v < depth; v++) {
                int ground = paint.ground(x(u, v), z(u, v));
                int from = ground < 0 ? -6 : Math.min(-1, ground - base - 1);
                for (int y = from; y < -1; y++) put(u, v, y, foundation);
                put(u, v, -1, floor);
                boolean edgeU = u == 0 || u == width - 1, edgeV = v == 0 || v == depth - 1;
                for (int y = 0; y < floors * STOREY; y++) {
                    int level = y % STOREY;
                    if (edgeU || edgeV) {
                        String id = wall;
                        if (edgeU && edgeV) id = frame;
                        else if (level == 3 && theme != CityStructures.Theme.ADOBE) id = frame;
                        else if (shopWindow(u, v, y)) id = connect(pane, true);
                        else if (window(u, v, level, y / STOREY, edgeV)) id = connect(pane, edgeV);
                        put(u, v, y, id);
                    } else if (level == 3 && y < floors * STOREY - 1) put(u, v, y, floor);
                    else put(u, v, y, "minecraft:air");
                }
            }
    }

    /** Estabelecimento com espaço para balcão, salão e estoque. */
    static boolean hasCounter(CityStructures.Use use, int width, int depth) {
        return width >= 9 && depth >= 9 && (use == CityStructures.Use.TAVERN || use == CityStructures.Use.INN
                || use == CityStructures.Use.SHOP || use == CityStructures.Use.BAKERY);
    }

    /** Vitrine: a fachada do térreo envidraçada, menos junto à porta (placa e lanterna pedem parede). */
    private boolean shopWindow(int u, int v, int y) {
        return v == 0 && y >= (b.use() == CityStructures.Use.SHOP || b.use() == CityStructures.Use.BAKERY ? 0 : 1)
                && y <= 2 && u > 0 && u < width - 1 && Math.abs(u - doorU()) > 1
                && hasCounter(b.use(), width, depth);
    }

    private boolean window(int u, int v, int level, int storey, boolean alongFront) {
        boolean tall = noble || theme == CityStructures.Theme.MARBLE || theme == CityStructures.Theme.HELLENIC;
        if (level != 1 && !(tall && level == 2)) return false;
        if (theme == CityStructures.Theme.RUGGED && !noble && storey == 0 && level != 1) return false;
        int at = alongFront ? u : v, length = alongFront ? width : depth;
        return at > 0 && at < length - 1 && (at + seed) % 3 == 0;
    }

    private int doorU() { return width / 2; }

    private void door() {
        String wood = wood();
        int u = doorU();
        put(u, 0, 0, "minecraft:" + wood + "_door[facing=" + into + ",half=lower]");
        put(u, 0, 1, "minecraft:" + wood + "_door[facing=" + into + ",half=upper]");
        put(u, 0, -1, floor);
        put(u, -1, -1, theme == CityStructures.Theme.ADOBE ? "minecraft:cut_sandstone" : foundation);
        for (int y = 0; y < 3; y++) put(u, -1, y, "minecraft:air");
        put(u, 1, 0, "minecraft:air");
        put(u, 1, 1, "minecraft:air");
    }

    private void stairs() {
        for (int y = 0; y < (floors - 1) * STOREY + 1 && floors > 1; y++)
            put(width - 2, depth - 2, y, "minecraft:ladder[facing=" + front + "]");
    }

    private void flatRoof() {
        int top = floors * STOREY - 1;
        for (int u = 0; u < width; u++)
            for (int v = 0; v < depth; v++) {
                put(u, v, top, roofBlock);
                boolean edge = u == 0 || v == 0 || u == width - 1 || v == depth - 1;
                if (edge) put(u, v, top + 1, (u + v + seed) % 4 == 0 ? "minecraft:sandstone_wall" : wall);
            }
        // Vasos para a água da chuva, plantas e, em alguns telhados, uma pequena cúpula.
        if (seed % 11 == 0 && width >= 7 && depth >= 7) {
            for (int k = 0; k < 3; k++)
                for (int u = width / 2 - 2 + k; u <= width / 2 + 2 - k; u++)
                    for (int v = depth / 2 - 2 + k; v <= depth / 2 + 2 - k; v++) put(u, v, top + 1 + k, "minecraft:smooth_sandstone");
            put(width / 2, depth / 2, top + 4, "minecraft:cut_sandstone_slab");
        } else {
            put(1, 1, top + 1, "minecraft:decorated_pot");
            if (seed % 3 == 0) put(width - 2, depth - 2, top + 1, "minecraft:potted_cactus");
            if (seed % 4 == 1) put(1, depth - 2, top + 1, "minecraft:water_cauldron[level=2]");
        }
    }

    /** Telhado de duas águas: a cumeeira corre com a rua ou mostra a empena na fachada. */
    private void gableRoof() {
        int top = floors * STOREY;
        boolean facingStreet = width <= 8 && (seed >> 9) % 3 != 0 || depth > width + 2;
        int span = facingStreet ? width : depth, length = facingStreet ? depth : width;
        for (int s = 0; s < span; s++) {
            int rise = Math.min(s, span - 1 - s);
            boolean ridge = s == span - 1 - s;
            String slope = s < span - 1 - s ? (facingStreet ? plusU : into) : (facingStreet ? minusU : front);
            String id = ridge ? roofBlock : roofStairs.contains("_stairs") ? roofStairs + "[facing=" + slope + "]" : roofStairs;
            for (int l = 0; l < length; l++) {
                int u = facingStreet ? s : l, v = facingStreet ? l : s;
                put(u, v, top + rise, id);
                // Empenas fechadas e sótão vazio sob as águas.
                boolean gable = l == 0 || l == length - 1;
                for (int y = top; y < top + rise; y++)
                    put(u, v, y, gable ? (y == top + 1 && s == span / 2 ? connect(pane, facingStreet) : wall) : "minecraft:air");
            }
        }
        if (seed % 3 == 0 || theme == CityStructures.Theme.FROST && seed % 3 == 1) { // chaminé com fumaça
            int u = 1, v = depth - 2, high = top + Math.min(span / 2, 3) + 1;
            for (int y = top - 1; y < high; y++) put(u, v, y, "minecraft:cobblestone");
            put(u, v, high, "minecraft:campfire[lit=true,facing=" + front + "]");
        }
    }

    private void furnish() {
        int back = depth - 2, right = width - 2;
        put(1, 1, 0, hc("drawer[facing=" + plusU + "]"));
        put(1, 1, 1, "another_furniture:" + color() + "_lamp[base=true,facing=up,lit=true]");
        if (hasCounter(b.use(), width, depth)) {
            business(back, right);
            return;
        }
        switch (b.use()) {
            case TAVERN, INN -> {
                put(1, 3, 0, "verden_world:notice_board"); // contratos pregados na taverna
                put(right, 3, 0, "verden_world:espelho");
                for (int u = 1; u <= right - 2; u++) put(u, depth - 3, 0, "minecraft:barrel[facing=up]");
                for (int u = 1; u <= right - 2; u++) {
                    put(u, depth - 3, 1, u % 2 == 0 ? "handcrafted:terracotta_cup[facing=" + front + ",pieces=" + (1 + u % 4) + "]"
                            : "handcrafted:berry_jam_jar[facing=" + front + ",jars=2]");
                    put(u, back, 2, af("shelf[facing=" + front + "]"));
                }
                put(1, back, 0, loot("cellar"));
                put(2, back, 0, "minecraft:barrel[facing=" + front + "]");
                for (int u = 2; u <= right; u += 3)
                    for (int v = 2; v <= depth - 5; v += 3) {
                        // O corredor entre a porta e o fundo fica sempre livre.
                        if (u == doorU()) continue;
                        put(u, v, 0, "verden_world:tavern_table");
                        if (u - 1 != doorU()) put(u - 1, v, 0, "verden_world:tavern_stool");
                        if (u + 1 <= right && u + 1 != doorU()) put(u + 1, v, 0, "verden_world:tavern_stool");
                    }
                put(right, 1, 0, "minecraft:campfire[lit=true,facing=" + minusU + "]");
                put(width / 2, depth / 2, 2, "minecraft:lantern[hanging=true]");
                for (int y = 3; y < STOREY - 1; y++) put(width / 2, depth / 2, y, "minecraft:chain[axis=y]");
            }
            case FORGE -> {
                put(1, back, 0, "minecraft:blast_furnace[facing=" + front + "]");
                put(2, back, 0, "minecraft:furnace[facing=" + front + "]");
                put(1, 2, 0, "minecraft:anvil[facing=" + plusU + "]");
                put(right, 2, 0, "minecraft:grindstone[face=floor,facing=" + front + "]");
                put(3, back, 0, "minecraft:water_cauldron[level=3]");
                put(1, depth - 3, 0, loot("barracks"));
                put(right, 1, 0, "minecraft:smithing_table");
                put(1, back, 1, af("shelf[facing=" + front + "]"));
            }
            case BAKERY -> {
                put(1, back, 0, "minecraft:smoker[facing=" + front + "]");
                put(2, back, 0, "minecraft:furnace[facing=" + front + "]");
                put(3, back, 0, loot("kitchen"));
                put(right, 2, 0, "minecraft:hay_block[axis=y]");
                put(1, depth - 4, 0, "minecraft:crafting_table");
                put(2, depth - 4, 0, hc("counter[facing=" + front + ",counter=" + wood() + "_planks,type=1]"));
                put(2, depth - 4, 1, "minecraft:cake");
                put(1, back, 1, "handcrafted:wood_crockery_combo[facing=" + front + "]");
            }
            case APOTHECARY -> {
                put(1, back, 0, "minecraft:brewing_stand");
                put(2, back, 0, "minecraft:water_cauldron[level=3]");
                put(3, back, 0, loot("curios"));
                for (int v = 2; v < back; v++) put(1, v, 0, v % 2 == 0 ? "minecraft:potted_allium" : "minecraft:potted_fern");
                put(right, 2, 0, hc("desk[facing=" + minusU + ",color=" + color() + "]"));
                put(right, 2, 1, "handcrafted:stackable_book[facing=" + front + ",books=2]");
            }
            case BOOKSHOP -> {
                for (int u = 1; u < right; u++)
                    for (int y = 0; y < 2; y++) put(u, back, y, "minecraft:bookshelf");
                put(1, 2, 0, "minecraft:lectern[facing=" + front + "]");
                put(right, 3, 0, hc("desk[facing=" + minusU + ",color=" + color() + "]"));
                put(right - 1, 3, 0, hc("chair[facing=" + plusU + ",color=" + color() + "]"));
                put(right, 2, 0, loot("library"));
            }
            case SHOP -> {
                if (trade() != null) {
                    stock(trade(), back, right);
                    return;
                }
                for (int u = 1; u <= right - 2; u++) put(u, depth - 3, 0, u % 2 == 0 ? "verden_world:wooden_crate" : "minecraft:barrel[facing=up]");
                put(1, back, 0, loot(theme == CityStructures.Theme.MARBLE ? "curios" : home()));
                put(2, back, 0, "minecraft:bookshelf");
                put(3, back, 0, "handcrafted:" + (seed % 2 == 0 ? "blue_glazed_thick_pot" : "terracotta_wide_pot"));
                for (int u = 1; u <= right - 2; u++) put(u, back, 2, af("shelf[facing=" + front + "]"));
            }
            case TEMPLE -> {
                put(width / 2, back, 0, "minecraft:chiseled_stone_bricks");
                put(width / 2, back, 1, "minecraft:candle[candles=3,lit=true]");
                put(width / 2, back - 1, 0, "minecraft:lectern[facing=" + front + "]");
                for (int v = 3; v < back - 2; v += 2)
                    for (int u = 1; u <= right; u++)
                        if (Math.abs(u - width / 2) > 0) put(u, v, 0, hc("dining_bench[facing=" + into + "]"));
                put(1, back, 0, "minecraft:candle[candles=4,lit=true]");
            }
            case BARRACKS -> {
                for (int u = 2; u <= right - 1; u += 2) bed(u, back - 1, 0, "gray");
                put(1, back, 0, loot("barracks"));
                put(right, 2, 0, loot("armory_" + paint.spec.id()));
                put(1, 3, 0, "minecraft:smithing_table");
                put(1, back - 2, 0, "verden_world:wooden_crate");
            }
            default -> {
                put(1, back, 0, "handcrafted:oven[facing=" + front + "]");
                put(2, back, 0, hc("counter[facing=" + front + ",counter=" + wood() + "_planks,type=" + (1 + Math.floorMod(seed, 3)) + "]"));
                put(2, back, 1, "handcrafted:" + (seed % 2 == 0 ? "wood" : "white") + "_crockery_combo[facing=" + front + "]");
                put(3, back, 0, hc("cupboard[facing=" + front + ",type=" + (1 + Math.floorMod(seed, 2)) + "]"));
                put(1, depth / 2, 0, af("table"));
                put(1, depth / 2, 1, "handcrafted:terracotta_cup[facing=" + front + ",pieces=2]");
                put(2, depth / 2, 0, af("chair[facing=" + minusU + "]"));
                put(right, depth / 2 - 1, 0, hc("side_table[facing=" + minusU + ",color=" + color() + "]"));
                if (floors == 1 && depth >= 8 && width >= 6) {
                    // Parede com porta separando a sala e a cozinha do quarto.
                    int wallV = depth - 5;
                    wallAcross(wallV, 0, width / 2);
                    bed(right, wallV + 1, 0, "red");
                    put(1, back, 0, loot(home()));
                    put(1, wallV - 1, 0, "minecraft:furnace[facing=" + front + "]");
                    put(2, back, 0, "minecraft:bookshelf");
                } else if (floors == 1) {
                    bed(right, 1, 0, "red");
                    put(1, depth - 3, 0, loot(home()));
                }
                if (noble) {
                    for (int y = 0; y < 3; y++) put(right, depth / 2, y, "minecraft:bookshelf");
                    for (int u = 2; u <= right - 1; u++)
                        for (int v = 2; v <= depth - 4; v++) put(u, v, 0, "minecraft:red_carpet");
                }
            }
        }
    }

    private Trades.Kind trade() { return Trades.of(b.sign()); }

    /** Balcão no fundo, mercadoria nas prateleiras e as ferramentas do ofício. */
    private void stock(Trades.Kind kind, int back, int right) {
        for (int u = 1; u <= right - 2; u++)
            put(u, depth - 3, 0, hc("counter[facing=" + front + ",counter=" + wood() + "_planks,type=1]"));
        for (int u = 1; u <= right - 2; u++) put(u, back, 2, af("shelf[facing=" + front + "]"));
        put(1, back, 0, loot(theme == CityStructures.Theme.MARBLE ? "curios" : home()));
        String[] goods = goods(kind);
        for (int u = 2, i = 0; u <= right - 1; u++, i++) put(u, back, 0, goods[i % goods.length]);
        for (int v = 2, i = 1; v < depth - 4; v++, i++) put(1, v, 0, goods[i % goods.length]);
        put(1, depth - 3, 1, display(kind));
        put(2, depth - 3, 1, display(kind));
    }

    /**
     * Planta de um estabelecimento: estoque na parede do fundo, corredor de quem atende, balcão com
     * passagem à direita, salão dos fregueses e o caminho da porta ao balcão livre para a fila.
     */
    private void business(int back, int right) {
        boolean drink = b.use() == CityStructures.Use.TAVERN || b.use() == CityStructures.Use.INN;
        int counter = depth - 4, mid = doorU();
        String top = hc("counter[facing=" + front + ",counter=" + wood() + "_planks,type=1]");
        Trades.Kind kind = trade();
        String[] stock = drink ? new String[]{"minecraft:barrel[facing=" + front + "]", "minecraft:barrel[facing=up]"}
                : b.use() == CityStructures.Use.BAKERY
                ? new String[]{"minecraft:smoker[facing=" + front + "]", "minecraft:hay_block[axis=y]", "minecraft:furnace[facing=" + front + "]", "minecraft:barrel[facing=up]"}
                : kind == null ? new String[]{"verden_world:wooden_crate", "minecraft:barrel[facing=up]"} : goods(kind);
        put(1, back, 0, loot(drink || b.use() == CityStructures.Use.BAKERY ? "cellar"
                : theme == CityStructures.Theme.MARBLE ? "curios" : home()));
        // O canto da direita fica livre para a escada.
        for (int u = 2; u <= width - 4; u++) {
            put(u, back, 0, stock[(u - 2) % stock.length]);
            if (u % 3 != 0) put(u, back, 1, drink ? "minecraft:barrel[facing=" + front + "]" : u % 2 == 0 ? "verden_world:wooden_crate" : "minecraft:barrel[facing=up]");
            put(u, back, 2, af("shelf[facing=" + front + "]"));
        }
        for (int u = 1; u <= width - 4; u++) {
            put(u, counter, 0, top);
            if (u != mid && u % 2 == 1)
                put(u, counter, 1, drink ? "handcrafted:terracotta_cup[facing=" + front + ",pieces=" + (1 + u % 4) + "]"
                        : b.use() == CityStructures.Use.BAKERY ? "minecraft:cake" : kind == null ? "minecraft:flower_pot" : display(kind));
        }
        for (int u = 3; u < width - 2; u += 5) put(u, depth / 2, 2, "minecraft:lantern[hanging=true]");
        for (int u = 3; u < width - 2; u += 5) put(u, depth / 2, 3, floors > 1 ? floor : "minecraft:chain[axis=y]");
        if (drink) {
            put(right, counter - 1, 0, "minecraft:campfire[lit=true,facing=" + minusU + "]");
            put(1, counter - 1, 0, "verden_world:notice_board");
            for (int v = 2; v <= counter - 3; v += 2)
                for (int u : new int[]{2, mid - 3, mid + 3, width - 3}) {
                    if (u < 2 || u > width - 3 || Math.abs(u - mid) < 3) continue;
                    put(u, v, 0, "verden_world:tavern_table");
                    put(u - 1, v, 0, "verden_world:tavern_stool");
                    put(u + 1, v, 0, "verden_world:tavern_stool");
                }
            // Banquetas junto ao balcão, fora do caminho da fila.
            for (int u = 2; u <= width - 5; u += 2) if (Math.abs(u - mid) > 1) put(u, counter - 1, 0, "verden_world:tavern_stool");
            return;
        }
        String[] wares = b.use() == CityStructures.Use.BAKERY
                ? new String[]{"minecraft:barrel[facing=up]", "minecraft:hay_block[axis=y]", "minecraft:composter[level=7]"} : stock;
        // Expositores nas duas paredes, a mostra atrás da vitrine e ilhas no meio do salão.
        for (int v = 2; v <= counter - 2; v++)
            for (int u : new int[]{1, right}) {
                put(u, v, 0, wares[(v + u) % wares.length]);
                if (v % 2 == 0) put(u, v, 1, kind == null ? "minecraft:flower_pot" : display(kind));
                put(u, v, 2, af("shelf[facing=" + (u == 1 ? plusU : minusU) + "]"));
            }
        for (int u = 2; u <= width - 3; u++)
            if (Math.abs(u - mid) > 1) {
                put(u, 1, 0, "minecraft:barrel[facing=up]");
                put(u, 1, 1, kind == null ? "minecraft:flower_pot" : display(kind));
            }
        for (int v = 3; v <= counter - 3; v++)
            for (int u : new int[]{mid - 3, mid + 3}) {
                if (u < 3 || u > width - 4) continue;
                put(u, v, 0, wares[v % wares.length]);
            }
    }

    private String[] goods(Trades.Kind kind) {
        return switch (kind) {
            case GREENGROCER -> new String[]{"minecraft:melon", "minecraft:pumpkin", "minecraft:composter[level=7]", "minecraft:hay_block[axis=y]"};
            case BUTCHER -> new String[]{"minecraft:smoker[facing=" + front + "]", "minecraft:barrel[facing=up]", "minecraft:cauldron"};
            case FISH -> new String[]{"minecraft:water_cauldron[level=3]", "minecraft:barrel[facing=up]"};
            case TAILOR -> new String[]{"minecraft:loom[facing=" + front + "]", "minecraft:white_wool", "minecraft:" + color() + "_wool"};
            case JEWELER -> new String[]{"minecraft:glass", "minecraft:amethyst_block", "minecraft:grindstone[face=floor,facing=" + front + "]"};
            case CARPENTER -> new String[]{"minecraft:crafting_table", "minecraft:stripped_" + wood() + "_log[axis=x]", "minecraft:stonecutter[facing=" + front + "]"};
            case POTTER -> new String[]{"minecraft:decorated_pot", "minecraft:furnace[facing=" + front + "]", "handcrafted:terracotta_wide_pot"};
            case WEAVER -> new String[]{"minecraft:loom[facing=" + front + "]", "minecraft:red_wool", "minecraft:yellow_wool", "minecraft:blue_wool"};
            case ARMS -> new String[]{"minecraft:grindstone[face=floor,facing=" + front + "]", "minecraft:anvil[facing=" + plusU + "]", "minecraft:smithing_table"};
            case MAPS -> new String[]{"minecraft:cartography_table", "minecraft:bookshelf", "minecraft:lectern[facing=" + front + "]"};
            case ARCANE -> new String[]{"minecraft:brewing_stand", "minecraft:amethyst_block", "minecraft:bookshelf"};
            case FLOWERS -> new String[]{"minecraft:potted_allium", "minecraft:potted_poppy", "minecraft:potted_blue_orchid", "minecraft:potted_cornflower"};
            case LEATHER -> new String[]{"minecraft:cauldron", "minecraft:barrel[facing=up]", "minecraft:fletching_table"};
            case CANDLES -> new String[]{"minecraft:lantern", "minecraft:soul_lantern", "minecraft:candle[candles=4,lit=true]"};
            case SPICES -> new String[]{"minecraft:composter[level=7]", "minecraft:decorated_pot", "minecraft:barrel[facing=up]"};
            default -> new String[]{"verden_world:wooden_crate", "minecraft:barrel[facing=up]", "minecraft:composter[level=4]"};
        };
    }

    /** O que fica sobre o balcão. */
    private String display(Trades.Kind kind) {
        return switch (kind) {
            case JEWELER, ARCANE -> "minecraft:amethyst_cluster[facing=up]";
            case FLOWERS -> "minecraft:potted_dandelion";
            case CANDLES -> "minecraft:candle[candles=3,lit=true]";
            case POTTER -> "minecraft:flower_pot";
            case MAPS, TAILOR, WEAVER -> "handcrafted:stackable_book[facing=" + front + ",books=1]";
            default -> "handcrafted:terracotta_cup[facing=" + front + ",pieces=2]";
        };
    }

    /** Lugar na calçada, diante da fachada, só onde a rua continua livre ao lado. */
    private boolean sidewalk(int u) {
        if (u < 0 || u >= width || Math.abs(u - doorU()) <= 1) return false;
        if (paint.plan == null) return false; // prédio avulso, sem cidade em volta
        byte beyond = paint.cell(x(u, -2), z(u, -2)), here = paint.cell(x(u, -1), z(u, -1));
        boolean wide = beyond == CityStructures.STREET || beyond == CityStructures.PLAZA;
        return wide && (here == CityStructures.STREET || here == CityStructures.PLAZA)
                && paint.ground(x(u, -1), z(u, -1)) == base;
    }

    /** Toldo listrado, mesas de rua nas casas de bebida e mercadoria na porta das lojas. */
    private void storefront() {
        Trades.Kind kind = trade();
        boolean drink = b.use() == CityStructures.Use.TAVERN;
        boolean shop = b.use() == CityStructures.Use.SHOP || b.use() == CityStructures.Use.BAKERY;
        if (!drink && !shop) return;
        String cloth = switch (kind == null ? Trades.Kind.GROCER : kind) {
            case TAVERN, WINE -> "red";
            case BAR -> "black";
            case TEA, GREENGROCER -> "green";
            case BUTCHER -> "brown";
            case FISH, MAPS -> "blue";
            case JEWELER, ARCANE -> "purple";
            case FLOWERS -> "pink";
            case SPICES, CANDLES -> "yellow";
            default -> pick(seed >> 4, "orange", "cyan", "red", "light_blue");
        };
        for (int u = 1; u < width - 1; u++)
            put(u, -1, 3, "minecraft:" + ((u & 1) == 0 ? cloth : "white") + "_wool");
        if (drink) {
            for (int u : new int[]{1, width - 3}) {
                if (!sidewalk(u) || !sidewalk(u + 1)) continue;
                put(u, -1, 0, "verden_world:tavern_table");
                put(u + 1, -1, 0, "verden_world:tavern_stool");
            }
            if (sidewalk(0)) put(0, -1, 0, "minecraft:barrel[facing=up]");
            return;
        }
        String[] goods = kind == null ? new String[]{"minecraft:barrel[facing=up]", "verden_world:wooden_crate"} : goods(kind);
        int i = 0;
        for (int u : new int[]{1, 2, width - 3, width - 2})
            if (sidewalk(u)) put(u, -1, 0, goods[i++ % goods.length]);
    }

    private String wood() {
        return switch (theme) {
            case ADOBE -> "acacia";
            case HELLENIC -> "birch";
            case DARK, STRAW -> "dark_oak";
            case TIMBER -> "oak";
            default -> "spruce";
        };
    }

    private String color() {
        return switch (theme) {
            case ADOBE -> pick(seed >> 5, "orange", "yellow", "red");
            case DARK -> pick(seed >> 5, "purple", "black", "red");
            case MARBLE -> pick(seed >> 5, "purple", "white", "light_blue");
            case HELLENIC -> pick(seed >> 5, "blue", "white", "light_blue");
            default -> pick(seed >> 5, "green", "brown", "red");
        };
    }

    private String hc(String piece) { return "handcrafted:" + wood() + "_" + piece; }

    private String af(String piece) { return "another_furniture:" + wood() + "_" + piece; }

    private void bed(int u, int v, int y, String color) {
        if (v < 1 || v + 1 > depth - 2 || u < 1 || u > width - 2) return;
        put(u, v, y, "minecraft:" + color + "_bed[facing=" + into + ",part=foot]");
        put(u, v + 1, y, "minecraft:" + color + "_bed[facing=" + into + ",part=head]");
    }

    private void upstairs() {
        for (int storey = 1; storey < floors; storey++) {
            int y = storey * STOREY;
            put(width / 2, depth / 2, y + 2, "minecraft:lantern[hanging=true]");
            if (storey == floors - 1 && theme == CityStructures.Theme.ADOBE) put(width / 2, depth / 2, y + 2, "minecraft:lantern[hanging=true]");
            boolean inn = b.use() == CityStructures.Use.INN || b.use() == CityStructures.Use.TAVERN;
            if (inn && width >= 9 && depth >= 9) {
                inn(storey, y);
                continue;
            }
            // Dois cômodos por andar nas casas fundas.
            if (depth >= 8 && width >= 5) wallAcross(depth / 2, y, width / 2);
            bed(1, 1, y, inn ? "brown" : noble ? "purple" : "red");
            if (inn) for (int u = 3; u <= width - 3; u += 2) bed(u, 1, y, "brown");
            put(1, depth - 2, y, loot(noble ? (storey == 1 ? "bedroom" : "treasury") : inn ? "bedroom" : home()));
            put(2, depth - 2, y, seed % 2 == 0 ? "minecraft:bookshelf" : hc("cupboard[facing=" + front + ",type=2]"));
            put(width - 2, 1, y, hc("nightstand[facing=" + into + ",color=" + color() + "]"));
            put(width - 2, depth / 2 - 1, y, hc("desk[facing=" + minusU + ",color=" + color() + "]"));
            put(width - 3, depth / 2 - 1, y, hc("chair[facing=" + plusU + ",color=" + color() + "]"));
        }
    }

    /** Parede interna de fachada a fachada lateral, com uma porta de dois blocos em {@code gap}. */
    private void wallAcross(int v, int y, int gap) {
        for (int u = 1; u <= width - 2; u++)
            for (int dy = 0; dy < STOREY - 1; dy++)
                put(u, v, y + dy, u == gap && dy < 2 ? "minecraft:air" : wall);
        put(gap, v - 1, y, "minecraft:air");
        put(gap, v - 1, y + 1, "minecraft:air");
        put(gap, v + 1, y, "minecraft:air");
        put(gap, v + 1, y + 1, "minecraft:air");
    }

    /** Andar de estalagem: corredor no meio e um quarto com cama e baú de cada lado. */
    private void inn(int storey, int y) {
        int mid = width / 2;
        for (int v = 1; v <= depth - 2; v++)
            for (int side : new int[]{mid - 1, mid + 1})
                for (int dy = 0; dy < STOREY - 1; dy++) put(side, v, y + dy, wall);
        for (int from = 1; from + 1 <= depth - 2; from += 4) {
            int to = Math.min(from + 2, depth - 2);
            if (depth - 2 - to < 3) to = depth - 2; // a sobra vai para o último quarto
            if (to < depth - 2)
                for (int dy = 0; dy < STOREY - 1; dy++)
                    for (int u = 1; u <= width - 2; u++)
                        if (u < mid - 1 || u > mid + 1) put(u, to + 1, y + dy, wall);
            for (int side : new int[]{mid - 1, mid + 1}) {
                put(side, from, y, "minecraft:air");
                put(side, from, y + 1, "minecraft:air");
            }
            bed(1, from, y, "brown");
            bed(width - 2, from, y, "brown");
            if (from + 2 <= to) {
                put(1, to, y, loot("bedroom"));
                if (to < depth - 2) put(width - 2, to, y, "minecraft:barrel[facing=up]");
            }
            put(mid, from + 1, y + 2, "minecraft:lantern[hanging=true]");
            if (to == depth - 2) break;
        }
        // O último quarto da direita abraça a escada.
        put(width - 3, depth - 2, y, "minecraft:air");
        put(width - 3, depth - 2, y + 1, "minecraft:air");
    }

    /** Placas, toldos, sacadas e gárgulas na frente, sobre a rua. */
    private void facade() {
        if (b.sign() != null) {
            put(doorU() - 1, -1, 1, "minecraft:spruce_wall_sign[facing=" + front + "]" + SIGN + b.sign());
            put(doorU() + 1, -1, 2, "minecraft:lantern");
            put(doorU() + 1, -1, 1, "minecraft:spruce_trapdoor[facing=" + front + ",half=top,open=false]");
        }
        storefront();
        boolean awning = b.sign() != null && (b.use() == CityStructures.Use.TAVERN
                || b.use() == CityStructures.Use.SHOP || b.use() == CityStructures.Use.BAKERY);
        if (theme == CityStructures.Theme.ADOBE) {
            if (!awning && (b.sign() != null || seed % 3 == 0)) {
                String cloth = pick(seed >> 4, "orange", "red", "yellow", "cyan", "white", "blue");
                for (int u = 1; u < width - 1; u++) put(u, -1, 3, "minecraft:" + ((u & 1) == 0 ? cloth : "white") + "_wool");
            }
            return;
        }
        if (theme == CityStructures.Theme.HELLENIC) {
            // Cornija de mármore sobre o térreo, no lugar das sacadas de madeira.
            if (!awning) for (int u = 0; u < width; u++) put(u, -1, STOREY - 1, "minecraft:smooth_quartz_slab[type=top]");
            return;
        }
        if (!awning && theme == CityStructures.Theme.CANAL && floors >= 2 && seed % 3 != 1) { // sacada florida de Rodi
            for (int u = 1; u < width - 1; u++) {
                put(u, -1, STOREY - 1, "minecraft:spruce_slab[type=top]");
                put(u, -1, STOREY, (u + seed) % 3 == 0 ? "minecraft:potted_poppy" : connect("minecraft:spruce_fence", true));
            }
        }
        if (!awning && floors >= 2 && seed % 3 == 1) { // sacada
            for (int u = 1; u < width - 1; u++) {
                put(u, -1, STOREY - 1, "minecraft:spruce_slab[type=top]");
                put(u, -1, STOREY, connect(theme == CityStructures.Theme.MARBLE ? "minecraft:iron_bars" : "minecraft:spruce_fence", true));
            }
        }
        if (theme == CityStructures.Theme.DARK && floors >= 3) { // gárgulas nas quinas
            for (int u : new int[]{0, width - 1})
                put(u, -1, floors * STOREY - 1, "minecraft:polished_blackstone_brick_stairs[facing=" + into + ",half=top]");
        }
        if (theme == CityStructures.Theme.MARBLE && seed % 5 == 2)
            put(1, -1, 3, "minecraft:purple_wall_banner[facing=" + front + "]");
    }
}
