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

    private static final int SPAN = 62, CROWN = 81;

    /** Tabuleiro em arco: desce do meio do rio até encostar no chão das duas margens. */
    private static int deck(VerdenTerrain t, int x) {
        int end = t.surfaceY(x < 0 ? -SPAN : SPAN, 0) + 1;
        double k = (double) Math.abs(x) / SPAN;
        return (int) Math.round(CROWN + (end - CROWN) * k * k);
    }

    private static void bridge(VerdenTerrain t, int ax, int az, int bx, int bz, Trees.Sink o) {
        for (int x = -SPAN; x <= SPAN; x++) {
            int deck = deck(t, x);
            Column c = t.sample(x, 0);
            for (int z = -3; z <= 3; z++) {
                put(o, x, deck, z, Math.abs(z) == 3 ? "minecraft:stone_bricks" : "minecraft:cobblestone",
                        ax, az, bx, bz);
                put(o, x, deck - 1, z, "minecraft:stone_bricks", ax, az, bx, bz);
            }
            for (int z : new int[]{-4, 4}) {
                put(o, x, deck, z, "minecraft:stone_bricks", ax, az, bx, bz);
                put(o, x, deck + 1, z, "minecraft:mossy_stone_brick_wall", ax, az, bx, bz);
                if (Math.floorMod(x, 12) == 0) {
                    put(o, x, deck + 1, z, "minecraft:stone_bricks", ax, az, bx, bz);
                    put(o, x, deck + 2, z, "minecraft:lantern", ax, az, bx, bz);
                }
            }
            // Pilares a cada 16 blocos; entre eles, a pedra desce em curva formando os arcos.
            int fromPier = Math.floorMod(x + 8, 16);
            fromPier = Math.min(fromPier, 16 - fromPier);
            int bottom = fromPier <= 1 ? c.surface + 1 : deck - 1 - Math.max(0, 4 - fromPier / 2);
            for (int y = Math.max(bottom, c.surface + 1); y < deck - 1; y++)
                for (int z = -3; z <= 3; z++) put(o, x, y, z, "minecraft:stone_bricks", ax, az, bx, bz);
        }
    }

    private static void approaches(VerdenTerrain t, int ax, int az, int bx, int bz, Trees.Sink o) {
        for (int x : new int[]{-1, 1}) for (int i = SPAN + 1; i <= 100; i++) {
            int px = x * i;
            Column c = t.sample(px, 0);
            if (!c.sea && !c.hasWater()) {
                for (int z = -2; z <= 2; z++) put(o, px, c.surface, z, "minecraft:gravel", ax, az, bx, bz);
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
