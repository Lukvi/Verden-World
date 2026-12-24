package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Porto da baía de Jord: cais robusto de madeira e pedra, iluminação por lanternas,
 * atividade naval e quartel austero com bandeiras. Baseado nas cenas do Prelúdio.
 * A disposição exata do conjunto é adaptação para o mapa jogável.
 */
public final class PortoJordStructures {
    private PortoJordStructures() { }
    private static final int HALF = 190;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("porto_jord");
        if (loc == null || maxX < loc.x - HALF - 12 || minX > loc.x + HALF + 12
                || maxZ < loc.z - HALF - 12 || minZ > loc.z + HALF + 12) return;
        barracks(t, loc.x - 62, loc.z - 35, minX, minZ, maxX, maxZ, out);
        stores(t, loc.x + 55, loc.z + 48, minX, minZ, maxX, maxZ, out);
        dock(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        yard(t, loc.x - 8, loc.z - 5, minX, minZ, maxX, maxZ, out);
        cargoHandling(t, loc.x + 92, loc.z + 4, minX, minZ, maxX, maxZ, out);
        shipwright(t, loc.x + 120, loc.z - 78, minX, minZ, maxX, maxZ, out);
        docksideInn(t, loc.x + 112, loc.z + 105, minX, minZ, maxX, maxZ, out);
    }

    private static void barracks(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1, hx = 24, hz = 17;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++)
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= 8; y++) {
                    boolean gate = z == cz + hz && Math.abs(x - cx) <= 2 && y <= 4;
                    if (!gate) put(out, x, base + y, z, y == 8 ? "minecraft:polished_andesite" : "minecraft:stone_bricks",
                            minX, minZ, maxX, maxZ);
                }
                if (edge) put(out, x, base + 9, z, "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
            }
        // Pátio interno de treinamento e organização de tropas.
        for (int x = Math.max(minX, cx - 15); x <= Math.min(maxX, cx + 15); x++)
            for (int z = Math.max(minZ, cz - 9); z <= Math.min(maxZ, cz + 9); z++)
                if (Math.floorMod(x + z, 7) == 0)
                    put(out, x, base + 1, z, "minecraft:gravel", minX, minZ, maxX, maxZ);
        for (int dx : new int[]{-19, 19}) for (int dz : new int[]{-12, 12}) {
            put(out, cx + dx, base + 10, cz + dz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 11, cz + dz, "minecraft:red_wool", minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-8, 8}) {
            for (int y = 1; y <= 5; y++)
                put(out, cx + dx, base + y, cz - hz, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 6, cz - hz, "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,18,14,3,minX,minZ,maxX,maxZ,out);
    }

    private static void stores(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int x = Math.max(minX, cx - 14); x <= Math.min(maxX, cx + 14); x++)
            for (int z = Math.max(minZ, cz - 11); z <= Math.min(maxZ, cz + 11); z++) {
                boolean edge = x == cx - 14 || x == cx + 14 || z == cz - 11 || z == cz + 11;
                put(out, x, base, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
                if (edge) for (int y = 1; y <= 6; y++) {
                    boolean door = z == cz + 11 && Math.abs(x - cx) <= 2 && y <= 3;
                    if (!door) put(out, x, base + y, z, "minecraft:spruce_planks", minX, minZ, maxX, maxZ);
                }
                put(out, x, base + 7, z, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
            }
        for (int dx : new int[]{-8, 0, 8}) for (int dz : new int[]{-5, 4})
            put(out, cx + dx, base + 1, cz + dz, "minecraft:barrel", minX, minZ, maxX, maxZ);
    
        SettlementInteriorStructures.furnishWorkplace(t,cx,cz,18,14,0,minX,minZ,maxX,maxZ,out);
    }


    /** Oficina coberta de carpintaria naval, com área de trabalho e estoque de madeira. */
    private static void shipwright(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                   int maxX, int maxZ, Trees.Sink out) {
        if (!portBuilding(t, cx, cz, 14, 10, 8, "minecraft:spruce_planks",
                "minecraft:dark_oak_planks", 3, minX, minZ, maxX, maxZ, out)) return;
        int base = t.sample(cx, cz).surface + 1;
        // Bancada externa de corte, cavaletes e madeira pronta para reparos.
        for (int dx : new int[]{-9, 9}) {
            put(out, cx + dx, base + 1, cz + 13, "minecraft:oak_log[axis=x]", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, cz + 13, "minecraft:oak_slab[type=top]", minX, minZ, maxX, maxZ);
        }
        for (int i = 0; i < 4; i++) {
            put(out, cx - 10 + i * 3, base + 1, cz - 13, "minecraft:spruce_log[axis=x]", minX, minZ, maxX, maxZ);
            put(out, cx - 10 + i * 3, base + 2, cz - 13, "minecraft:oak_slab[type=top]", minX, minZ, maxX, maxZ);
        }
        put(out, cx - 11, base + 1, cz + 5, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 11, base + 1, cz + 5, "verden_world:wooden_crate", minX, minZ, maxX, maxZ);
        put(out, cx + 11, base + 1, cz - 5, "minecraft:chest", minX, minZ, maxX, maxZ);
        put(out, cx, base + 9, cz, "minecraft:chain", minX, minZ, maxX, maxZ);
        put(out, cx, base + 8, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        // Um mastro de demonstração identifica a oficina a partir do cais.
        for (int y = 1; y <= 7; y++)
            put(out, cx + 12, base + y, cz - 8, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
        put(out, cx + 12, base + 7, cz - 8, "minecraft:blue_banner", minX, minZ, maxX, maxZ);
    }

    /** Estalagem portuária de dois pavimentos baixos, com salão, cozinha e quartos sugeridos. */
    private static void docksideInn(VerdenTerrain t, int cx, int cz, int minX, int minZ,
                                    int maxX, int maxZ, Trees.Sink out) {
        if (!portBuilding(t, cx, cz, 12, 9, 8, "minecraft:dark_oak_planks",
                "minecraft:spruce_planks", 5, minX, minZ, maxX, maxZ, out)) return;
        int base = t.sample(cx, cz).surface + 1;
        // Varanda frontal e toldo vermelho escuro, voltados para o caminho do cais.
        for (int dx = -9; dx <= 9; dx++) {
            put(out, cx + dx, base + 1, cz + 11, "minecraft:spruce_slab[type=bottom]", minX, minZ, maxX, maxZ);
            if (Math.floorMod(dx, 2) == 0)
                put(out, cx + dx, base + 6, cz + 10, "minecraft:red_wool", minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-9, 9}) {
            for (int y = 2; y <= 5; y++)
                put(out, cx + dx, base + y, cz + 10, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 6, cz + 10, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
        }
        // Chaminé lateral e lareira do salão.
        for (int y = 1; y <= 10; y++) {
            put(out, cx - 9, base + y, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
            put(out, cx - 7, base + y, cz - 5, "minecraft:bricks", minX, minZ, maxX, maxZ);
        }
        for (int z = cz - 6; z <= cz - 4; z++)
            put(out, cx - 8, base + 1, z, "minecraft:bricks", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 2, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        put(out, cx - 8, base + 10, cz - 5, "minecraft:campfire[lit=true]", minX, minZ, maxX, maxZ);
        // Mesas adicionais no salão, sem ocupar a passagem central da entrada.
        for (int dx : new int[]{-5, 5}) {
            put(out, cx + dx, base + 1, cz + 2, "another_furniture:oak_table", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 1, cz + 3, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 1, cz - 1, "another_furniture:oak_chair", minX, minZ, maxX, maxZ);
        }
        put(out, cx, base + 1, cz + 8, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx + 2, base + 1, cz + 8, "minecraft:barrel", minX, minZ, maxX, maxZ);
        put(out, cx, base + 9, cz, "minecraft:lantern[hanging=true]", minX, minZ, maxX, maxZ);
        put(out, cx, base + 10, cz + 10, "minecraft:dark_oak_sign", minX, minZ, maxX, maxZ);
    }

    /**
     * Edifício portuário reutilizável. Limpa o volume interno antes de mobiliar,
     * evitando que o relevo original atravesse o piso em construções maiores.
     */
    private static boolean portBuilding(VerdenTerrain t, int cx, int cz, int hx, int hz, int height,
                                        String wall, String roof, int role,
                                        int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column ground = t.sample(cx, cz);
        if (ground.sea || ground.hasWater() || ground.beach) return false;
        int base = ground.surface + 1;
        for (int x = Math.max(minX, cx - hx); x <= Math.min(maxX, cx + hx); x++) {
            for (int z = Math.max(minZ, cz - hz); z <= Math.min(maxZ, cz + hz); z++) {
                boolean edge = x == cx - hx || x == cx + hx || z == cz - hz || z == cz + hz;
                put(out, x, base, z, "minecraft:stone_bricks", minX, minZ, maxX, maxZ);
                if (!edge) {
                    Column inside = t.sample(x, z);
                    if (!inside.sea && !inside.hasWater())
                        for (int y = base + 1; y <= base + height - 1; y++)
                            put(out, x, y, z, "minecraft:air", minX, minZ, maxX, maxZ);
                } else {
                    for (int y = 1; y <= height; y++) {
                        boolean doorway = z == cz + hz && Math.abs(x - cx) <= 2 && y <= 3;
                        boolean window = y >= 3 && y <= 5 && (z == cz - hz || x == cx - hx || x == cx + hx)
                                && Math.floorMod(x + z, 5) <= 1;
                        if (!doorway)
                            put(out, x, base + y, z, window ? "minecraft:glass_pane" : wall,
                                    minX, minZ, maxX, maxZ);
                    }
                }
                put(out, x, base + height + 1, z, roof, minX, minZ, maxX, maxZ);
            }
        }
        for (int dx : new int[]{-hx + 2, hx - 2}) {
            for (int dz : new int[]{-hz + 2, hz - 2}) {
                put(out, cx + dx, base + height + 2, cz + dz, "minecraft:spruce_fence", minX, minZ, maxX, maxZ);
                put(out, cx + dx, base + height + 3, cz + dz, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
        SettlementInteriorStructures.furnishWorkplace(t, cx, cz, hx * 2 - 4, hz * 2 - 4,
                role, minX, minZ, maxX, maxZ, out);
        return true;
    }

    private static void dock(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int bx = 0, bz = 0, best = Integer.MAX_VALUE;
        for (int r = 40; r <= 360; r += 20) for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            int x = cx + d[0] * r, z = cz + d[1] * r;
            Column c = t.sample(x, z);
            if ((c.sea || c.hasWater()) && r < best) { best = r; bx = d[0]; bz = d[1]; }
        }
        if (best == Integer.MAX_VALUE) return;
        int length = best + 70;
        for (int i = 0; i <= length; i++) {
            int x = cx + bx * i, z = cz + bz * i;
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            Column c = t.sample(x, z);
            int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
            String deck = i % 4 == 0 ? "minecraft:dark_oak_planks" : "minecraft:oak_planks";
            // Cais principal com cinco blocos de largura para circulação e carga.
            for (int across = -2; across <= 2; across++) {
                int px = x + (bz == 0 ? 0 : across);
                int pz = z + (bx == 0 ? 0 : across);
                put(out, px, y, pz, deck, minX, minZ, maxX, maxZ);
            }
            if (i % 10 == 0) {
                for (int side : new int[]{-2, 2}) {
                    int px = x + (bz == 0 ? 0 : side), pz = z + (bx == 0 ? 0 : side);
                    put(out, px, y + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                }
                put(out, x, y + 2, z, "minecraft:lantern", minX, minZ, maxX, maxZ);
            }
        }
        // Berços transversais ampliam a área útil de atracação.
        for (int berth : new int[]{Math.max(0, best - 5), best + 22, best + 48}) {
            for (int along = -9; along <= 9; along++) {
                int x = cx + bx * (berth + along), z = cz + bz * (berth + along);
                for (int side = -5; side <= 5; side++) {
                    int px = x + (bz == 0 ? 0 : side), pz = z + (bx == 0 ? 0 : side);
                    if (px < minX || px > maxX || pz < minZ || pz > maxZ) continue;
                    Column c = t.sample(px, pz);
                    int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
                    put(out, px, y, pz, "minecraft:dark_oak_planks", minX, minZ, maxX, maxZ);
                }
            }
        }
        // Plataformas laterais de carga e amarração de embarcações.
        for (int side : new int[]{-8, 8}) for (int i = Math.max(0, best - 15); i <= length - 10; i++) {
            int x = cx + bx * i + (bz == 0 ? 0 : side);
            int z = cz + bz * i + (bx == 0 ? 0 : side);
            if (x >= minX && x <= maxX && z >= minZ && z <= maxZ) {
                Column c = t.sample(x, z);
                int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
                put(out, x, y, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void yard(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            Column p = t.sample(cx + dx, cz + dz);
            if (!p.sea && !p.hasWater())
                put(out, cx + dx, p.surface, cz + dz, "minecraft:gravel", minX, minZ, maxX, maxZ);
        }
    }

    /** Pátio logístico aberto: pilhas de carga, pontos de amarração e guincho manual. */
    private static void cargoHandling(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater()) return;
        int base = c.surface + 1;
        for (int dx = -15; dx <= 15; dx++) for (int dz = -12; dz <= 12; dz++) {
            if (Math.abs(dx) == 15 || Math.abs(dz) == 12)
                put(out, cx + dx, base - 1, cz + dz, "minecraft:coarse_dirt", minX, minZ, maxX, maxZ);
        }
        int[][] stacks = {{-9,-6},{-3,-6},{5,-6},{10,5},{-8,6},{2,6}};
        for (int i = 0; i < stacks.length; i++) {
            int x = cx + stacks[i][0], z = cz + stacks[i][1];
            String block = i % 3 == 0 ? "verden_world:wooden_crate" : i % 2 == 0 ? "minecraft:barrel" : "minecraft:chest";
            put(out, x, base + 1, z, block, minX, minZ, maxX, maxZ);
            put(out, x + 1, base + 1, z, "minecraft:barrel", minX, minZ, maxX, maxZ);
            if (i % 3 == 0) put(out, x, base + 2, z, "minecraft:barrel", minX, minZ, maxX, maxZ);
        }
        for (int dx : new int[]{-13, 13}) for (int dz : new int[]{-9, 0, 9}) {
            put(out, cx + dx, base + 1, cz + dz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
            put(out, cx + dx, base + 2, cz + dz, "minecraft:chain", minX, minZ, maxX, maxZ);
        }
        // Estrutura simples de içamento manual junto ao pátio.
        for (int dx : new int[]{-5, 5}) for (int y = 1; y <= 7; y++)
            put(out, cx + dx, base + y, cz, "minecraft:spruce_log", minX, minZ, maxX, maxZ);
        for (int dx = -5; dx <= 5; dx++)
            put(out, cx + dx, base + 7, cz, "minecraft:spruce_log", minX, minZ, maxX, maxZ);
        put(out, cx, base + 6, cz, "minecraft:chain", minX, minZ, maxX, maxZ);
        put(out, cx, base + 5, cz, "minecraft:lantern", minX, minZ, maxX, maxZ);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
