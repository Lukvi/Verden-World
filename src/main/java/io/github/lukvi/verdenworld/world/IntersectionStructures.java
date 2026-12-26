package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Interseção dos Rios: travessia, comércio fluvial e pesca descritos no Prelúdio.
 * A lagoa central permanece pequena; o marco é a ponte e a vida nas margens.
 * A implantação métrica exata é adaptação de gameplay.
 */
public final class IntersectionStructures {
    private IntersectionStructures() { }
    private static final int R = 115;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        if (maxX < -R || minX > R || maxZ < -R || minZ > R) return;
        bridge(t, minX, minZ, maxX, maxZ, out);
        approaches(t, minX, minZ, maxX, maxZ, out);
        marketBank(t, -84, -44, minX, minZ, maxX, maxZ, out, 0);
        marketBank(t, 84, -44, minX, minZ, maxX, maxZ, out, 1);
        waymarker(t, -58, 28, minX, minZ, maxX, maxZ, out);
        fishingLanding(t, 0, 62, minX, minZ, maxX, maxZ, out);
    }

    /**
     * Onde a ponte começa e termina: só o trecho molhado mais os encontros em terra.
     * {início, fim, primeira água, última água}.
     */
    private static int[] span(VerdenTerrain t) {
        int first = 0, last = 0;
        for (int x = -90; x <= 90; x++) {
            boolean wet = t.sample(x, -3).hasWater() || t.sample(x, 0).hasWater() || t.sample(x, 3).hasWater();
            if (wet) {
                first = Math.min(first, x);
                last = Math.max(last, x);
            }
        }
        return new int[]{first - RAMP, last + RAMP, first, last};
    }

    private static final int RAMP = 14, TOP = 80;

    /** Altura do piso em meios blocos: rampa suave nas pontas e tabuleiro quase plano no meio. */
    private static int deckHalf(VerdenTerrain t, int x, int[] span) {
        int end = x - span[0] < span[1] - x ? span[0] : span[1];
        double start = t.surfaceY(end, 0) + 0.5;
        double k = Math.min(1, Math.abs(x - end) / (RAMP + 4.0));
        return (int) Math.round(2 * (start + (TOP - start) * k * k * (3 - 2 * k)));
    }

    private static void bridge(VerdenTerrain t, int ax, int az, int bx, int bz, Trees.Sink o) {
        int[] span = span(t);
        int from = span[2] - 1, to = span[3] + 1;
        int arches = Math.max(2, Math.round((to - from) / 17F));
        double width = (to - from) / (double) arches;
        for (int x = span[0]; x <= span[1]; x++) {
            int half = deckHalf(t, x, span);
            int deck = half / 2;          // último bloco inteiro
            boolean slab = half % 2 != 0; // meio bloco por cima
            int ground = Math.min(t.surfaceY(x, -3), t.surfaceY(x, 3));

            // Quanto falta para o pilar mais próximo e onde estamos dentro do arco.
            double along = (x - from) / width;
            double toPier = x < from || x > to ? 99 : Math.abs(along - Math.round(along)) * width;
            int soffit = ground + 1; // fora do rio, maciço até o chão
            if (x >= from && x <= to && toPier > 1.5) {
                double u = 2 * (along - Math.floor(along)) - 1;
                u = Math.max(-1, Math.min(1, u * width / (width - 3)));
                int spring = 74;
                soffit = spring + (int) Math.round((deck - 1 - spring) * Math.sqrt(1 - u * u));
            }
            for (int z = -4; z <= 4; z++) {
                boolean face = Math.abs(z) == 4;
                for (int y = soffit; y < deck; y++) {
                    // Aduelas escuras desenham a curva de cada arco nas duas faces.
                    String stone = face && y == soffit && toPier > 1.5 && x > from && x < to
                            ? "minecraft:deepslate_bricks"
                            : Math.floorMod(x * 7 + y * 13 + z, 11) == 0 ? "minecraft:mossy_stone_bricks"
                            : "minecraft:stone_bricks";
                    put(o, x, y, z, stone, ax, az, bx, bz);
                }
                String floor = face ? "minecraft:stone_bricks"
                        : Math.abs(z) == 3 ? "minecraft:polished_andesite" : "minecraft:cobblestone";
                put(o, x, deck, z, floor, ax, az, bx, bz);
                if (slab && !face) put(o, x, deck + 1, z, (Math.abs(z) == 3 ? "minecraft:polished_andesite_slab"
                        : "minecraft:cobblestone_slab") + "[type=bottom]", ax, az, bx, bz);
            }
            // Parapeito baixo; as ligações vão no estado porque o gerador não as calcula.
            int rail = deck + (slab ? 2 : 1);
            for (int z : new int[]{-4, 4}) {
                if (slab) put(o, x, deck + 1, z, "minecraft:stone_bricks", ax, az, bx, bz);
                put(o, x, rail, z, "minecraft:stone_brick_wall[east=low,west=low,up=false]", ax, az, bx, bz);
            }
        }
        for (int i = 0; i <= arches; i++) pier(t, (int) Math.round(from + i * width), span, ax, az, bx, bz, o);
        for (int end : new int[]{span[0], span[1]}) gate(t, end, ax, az, bx, bz, o);
    }

    /** Pilar com talha-mar em ponta dos dois lados e um lampião no parapeito. */
    private static void pier(VerdenTerrain t, int x, int[] span, int ax, int az, int bx, int bz, Trees.Sink o) {
        int deck = deckHalf(t, x, span) / 2;
        for (int side : new int[]{-1, 1}) {
            for (int out = 5; out <= 7; out++) {
                int reach = 7 - out; // 2, 1, 0: a ponta
                for (int dx = -reach; dx <= reach; dx++) {
                    int z = side * out;
                    int top = Math.min(deck - 2, 77 - (out - 5));
                    for (int y = t.surfaceY(x + dx, z) + 1; y <= top; y++)
                        put(o, x + dx, y, z, y <= 74 ? "minecraft:mossy_cobblestone" : "minecraft:stone_bricks",
                                ax, az, bx, bz);
                    put(o, x + dx, top + 1, z, "minecraft:stone_brick_slab[type=bottom]", ax, az, bx, bz);
                }
            }
            int z = side * 4, rail = (deckHalf(t, x, span) + 1) / 2 + 1;
            put(o, x, rail, z, "minecraft:chiseled_stone_bricks", ax, az, bx, bz);
            put(o, x, rail + 1, z, "minecraft:lantern", ax, az, bx, bz);
        }
    }

    /** Par de marcos de pedra em cada entrada, largo o bastante para as carroças. */
    private static void gate(VerdenTerrain t, int x, int ax, int az, int bx, int bz, Trees.Sink o) {
        for (int z : new int[]{-5, -4, 4, 5}) {
            int ground = t.surfaceY(x, z);
            for (int y = ground + 1; y <= ground + 4; y++)
                put(o, x, y, z, y == ground + 4 ? "minecraft:chiseled_stone_bricks" : "minecraft:stone_bricks",
                        ax, az, bx, bz);
            put(o, x, ground + 5, z, Math.abs(z) == 4 ? "minecraft:lantern" : "minecraft:stone_brick_slab[type=bottom]",
                    ax, az, bx, bz);
        }
    }

    private static void approaches(VerdenTerrain t, int ax, int az, int bx, int bz, Trees.Sink o) {
        int[] span = span(t);
        for (int x = -100; x <= 100; x++) {
            if (x >= span[0] && x <= span[1]) continue;
            Column c = t.sample(x, 0);
            if (!c.sea && !c.hasWater()) {
                for (int z = -3; z <= 3; z++) put(o, x, c.surface, z, "minecraft:gravel", ax, az, bx, bz);
            }
        }
    }

    private static void marketBank(VerdenTerrain t, int x, int z, int ax, int az, int bx, int bz, Trees.Sink o, int style) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int b = c.surface + 1;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -5; dz <= 5; dz++) {
            put(o, x + dx, b, z + dz, "minecraft:coarse_dirt", ax, az, bx, bz);
            if (Math.abs(dx) == 7 || Math.abs(dz) == 5) put(o, x + dx, b + 1, z + dz, "minecraft:oak_fence", ax, az, bx, bz);
        }
        for (int dx = -5; dx <= 5; dx++) {
            put(o, x + dx, b + 4, z, style == 0 ? "minecraft:orange_wool" : "minecraft:yellow_wool", ax, az, bx, bz);
            if (dx % 5 == 0) put(o, x + dx, b + 1, z, "minecraft:oak_fence", ax, az, bx, bz);
        }
        for (int dx : new int[]{-4, 0, 4}) {
            put(o, x + dx, b + 1, z + 2, "minecraft:barrel", ax, az, bx, bz);
            put(o, x + dx, b + 1, z - 2, "minecraft:chest", ax, az, bx, bz);
        }
        put(o, x, b + 1, z, "minecraft:campfire", ax, az, bx, bz);
    }

    private static void waymarker(VerdenTerrain t, int x, int z, int ax, int az, int bx, int bz, Trees.Sink o) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int b = c.surface + 1;
        for (int y = 0; y <= 4; y++) put(o, x, b + y, z, "minecraft:stripped_oak_log", ax, az, bx, bz);
        put(o, x + 1, b + 3, z, "minecraft:oak_sign[rotation=4]", ax, az, bx, bz);
        put(o, x - 1, b + 3, z, "minecraft:oak_sign[rotation=12]", ax, az, bx, bz);
        put(o, x, b + 5, z, "minecraft:blue_banner", ax, az, bx, bz);
    }

    private static void fishingLanding(VerdenTerrain t, int x, int z, int ax, int az, int bx, int bz, Trees.Sink o) {
        Column c = t.sample(x, z);
        if (c.sea || c.hasWater()) return;
        int b = c.surface + 1;
        for (int i = 0; i <= 20; i++) {
            int px = x + i / 4;
            Column edge = t.sample(px, z + i);
            int y = edge.hasWater() ? edge.water + 1 : edge.surface + 1;
            for (int w = -2; w <= 2; w++) put(o, px + w, y, z + i, "minecraft:oak_planks", ax, az, bx, bz);
        }
        for (int dx : new int[]{-2, 2}) for (int i = 0; i <= 20; i += 5) {
            int px = x + i / 4 + dx;
            Column edge = t.sample(px, z + i);
            int y = edge.hasWater() ? edge.water + 1 : edge.surface + 1;
            put(o, px, y + 1, z + i, "minecraft:oak_fence", ax, az, bx, bz);
        }
        put(o, x - 4, b + 1, z + 2, "minecraft:barrel", ax, az, bx, bz);
        put(o, x + 4, b + 1, z + 2, "minecraft:barrel", ax, az, bx, bz);
        // Pequena canoa cenográfica construída com blocos válidos (barcos vanilla são entidades, não blocos).
        put(o, x, b + 1, z + 5, "minecraft:spruce_slab", ax, az, bx, bz);
        for (int dz = 2; dz <= 4; dz++) {
            put(o, x - 1, b + 1, z + dz, "minecraft:spruce_slab", ax, az, bx, bz);
            put(o, x + 1, b + 1, z + dz, "minecraft:spruce_slab", ax, az, bx, bz);
        }
        put(o, x, b + 1, z + 2, "minecraft:spruce_slab", ax, az, bx, bz);
        put(o, x, b + 2, z + 3, "minecraft:oak_fence", ax, az, bx, bz);
    }

    private static void put(Trees.Sink o, int x, int y, int z, String id, int ax, int az, int bx, int bz) {
        if (x >= ax && x <= bx && z >= az && z <= bz && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
            o.set(x, y, z, id);
    }
}
