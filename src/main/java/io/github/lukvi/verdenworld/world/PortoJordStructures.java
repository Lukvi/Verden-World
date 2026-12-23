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
        accessRoutes(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    /** Rotas de serviço conectam quartel, pátio, depósitos e acesso ao cais. */
    private static void accessRoutes(VerdenTerrain t,int cx,int cz,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        route(t,cx-40,cz-24,cx-8,cz-5,minX,minZ,maxX,maxZ,out);
        route(t,cx-8,cz-5,cx+48,cz+34,minX,minZ,maxX,maxZ,out);
        route(t,cx+48,cz+34,cx+92,cz+4,minX,minZ,maxX,maxZ,out);
        route(t,cx-8,cz-5,cx,cz,minX,minZ,maxX,maxZ,out);
    }

    private static void route(VerdenTerrain t,int x0,int z0,int x1,int z1,int minX,int minZ,int maxX,int maxZ,Trees.Sink out) {
        int steps=Math.max(Math.abs(x1-x0),Math.abs(z1-z0));
        double dx=x1-x0,dz=z1-z0,length=Math.max(1.0,Math.hypot(dx,dz));
        for(int i=0;i<=steps;i++) {
            double u=i/(double)Math.max(1,steps),drift=Math.sin(Math.PI*u)*3.0;
            int x=(int)Math.round(x0+dx*u-(dz/length)*drift);
            int z=(int)Math.round(z0+dz*u+(dx/length)*drift);
            for(int w=-1;w<=1;w++) {
                int px=(int)Math.round(x-(dz/length)*w),pz=(int)Math.round(z+(dx/length)*w);
                Column col=t.sample(px,pz);
                if(!col.sea&&!col.hasWater()) put(out,px,col.surface+1,pz,"minecraft:gravel",minX,minZ,maxX,maxZ);
            }
        }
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
                put(out, cx + dx, p.surface + 1, cz + dz, "minecraft:gravel", minX, minZ, maxX, maxZ);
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
            String block = i % 2 == 0 ? "minecraft:barrel" : "minecraft:chest";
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
