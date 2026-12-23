package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Primeira composição de Okse, baseada na descrição do Prelúdio:
 * vilarejo praiano movimentado, casas rústicas de madeira, jardins floridos,
 * ruas adornadas com vasos/guirlandas e palmeiras na costa.
 *
 * A malha exata de ruas e lotes é adaptação de gameplay, não geografia canônica.
 */
public final class OkseStructures {
    private OkseStructures() { }
    private static final int HALF = 230;

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("okse");
        if (loc == null || maxX < loc.x - HALF - 12 || minX > loc.x + HALF + 12
                || maxZ < loc.z - HALF - 12 || minZ > loc.z + HALF + 12) return;

        streets(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        houses(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        gardens(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
        waterfront(t, loc.x, loc.z, minX, minZ, maxX, maxZ, out);
    }

    private static void streets(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Ruas principais em paralelepípedos, com pequenas variações e bordas de pedra.
        for (int k = -2; k <= 2; k++) {
            int z = cz + k * 42;
            for (int x = Math.max(minX, cx - HALF); x <= Math.min(maxX, cx + HALF); x++) {
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater() || c.beach) continue;
                String block = Math.floorMod(x + k * 13, 9) == 0 ? "minecraft:mossy_cobblestone" : "minecraft:cobblestone";
                put(out, x, c.surface + 1, z, block, minX, minZ, maxX, maxZ);
            }
        }
        for (int k = -2; k <= 2; k++) {
            int x = cx + k * 46;
            for (int z = Math.max(minZ, cz - HALF); z <= Math.min(maxZ, cz + HALF); z++) {
                Column c = t.sample(x, z);
                if (c.sea || c.hasWater() || c.beach) continue;
                put(out, x, c.surface + 1, z, Math.floorMod(z + k * 17, 11) == 0
                        ? "minecraft:mossy_cobblestone" : "minecraft:cobblestone", minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void houses(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        int index = 0;
        for (int gx = -2; gx <= 2; gx++) for (int gz = -2; gz <= 2; gz++) {
            int h = mix(gx, gz);
            if (Math.floorMod(h, 5) == 0) continue; // espaços abertos entre as casas
            int x = cx + gx * 76 + Math.floorMod(h, 17) - 8;
            int z = cz + gz * 76 + Math.floorMod(h >>> 5, 17) - 8;
            int w = 11 + Math.floorMod(h >>> 9, 5);
            int d = 10 + Math.floorMod(h >>> 13, 5);
            house(t, x, z, w, d, h, minX, minZ, maxX, maxZ, out);
            index++;
        }
    }

    private static void house(VerdenTerrain t, int cx, int cz, int w, int d, int h,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Column c = t.sample(cx, cz);
        if (c.sea || c.hasWater() || c.beach) return;
        int base = c.surface + 1, x0 = cx - w / 2, x1 = x0 + w - 1, z0 = cz - d / 2, z1 = z0 + d - 1;
        String[] woods = {"minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks"};
        String wall = woods[Math.floorMod(h >>> 3, woods.length)];
        String roof = (h & 1) == 0 ? "minecraft:spruce_stairs" : "minecraft:oak_stairs";
        for (int x = Math.max(minX, x0); x <= Math.min(maxX, x1); x++) for (int z = Math.max(minZ, z0); z <= Math.min(maxZ, z1); z++) {
            put(out, x, base, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
            if (edge) for (int dy = 1; dy <= 5; dy++) {
                boolean door = z == z1 && Math.abs(x - cx) <= 1 && dy <= 2;
                boolean window = dy == 3 && ((z == z0 || z == z1) && Math.abs(x - cx) <= 2
                        || (x == x0 || x == x1) && Math.abs(z - cz) <= 2);
                if (!door) put(out, x, base + dy, z, window ? "minecraft:glass_pane" : wall, minX, minZ, maxX, maxZ);
            }
            // Telhado inclinado simples, em madeira e sem volume excessivo.
            int edgeDist = Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z));
            if (edgeDist == 0) put(out, x, base + 6, z, roof, minX, minZ, maxX, maxZ);
            else if (edgeDist == 1) put(out, x, base + 7, z, roof, minX, minZ, maxX, maxZ);
            else if (edgeDist == 2) put(out, x, base + 8, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            else put(out, x, base + 8, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
        }
        // Varanda pequena e barris de apoio à atividade de pesca/comércio.
        for (int dx = -2; dx <= 2; dx++) put(out, cx + dx, base + 1, z1 + 2, "minecraft:oak_slab", minX, minZ, maxX, maxZ);
        put(out, cx + w / 2 + 1, base + 1, cz, "minecraft:barrel", minX, minZ, maxX, maxZ);
    }

    private static void gardens(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        String[] flowers = {"minecraft:cornflower", "minecraft:oxeye_daisy", "minecraft:allium",
                "minecraft:pink_tulip", "minecraft:azure_bluet", "minecraft:orange_tulip"};
        for (int gx = -2; gx <= 2; gx++) for (int gz = -2; gz <= 2; gz++) {
            int h = mix(gx + 41, gz - 13);
            if (Math.floorMod(h, 3) == 0) continue;
            int x = cx + gx * 76 + Math.floorMod(h >>> 7, 21) - 10;
            int z = cz + gz * 76 + Math.floorMod(h >>> 12, 21) - 10;
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater() || c.beach || c.flat > 0.9) continue;
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                int px = x + dx, pz = z + dz;
                Column p = t.sample(px, pz);
                if (p.sea || p.hasWater()) continue;
                if (edge) put(out, px, p.surface + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                else if ((mix(px, pz) & 3) == 0)
                    put(out, px, p.surface + 1, pz, flowers[Math.floorMod(mix(px, pz) >>> 4, flowers.length)],
                            minX, minZ, maxX, maxZ);
            }
            // Vasos nos acessos e junto às fachadas.
            for (int dx : new int[]{-4, 4}) {
                put(out, x + dx, c.surface + 1, z, "minecraft:flower_pot", minX, minZ, maxX, maxZ);
                put(out, x + dx, c.surface + 2, z, flowers[Math.floorMod(h >>> (dx < 0 ? 20 : 24), flowers.length)],
                        minX, minZ, maxX, maxZ);
            }
        }
    }

    private static void waterfront(VerdenTerrain t, int cx, int cz, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        // Procura água próxima em quatro direções; não presume qual lado da vila é a costa.
        int bestX = 0, bestZ = 0, best = Integer.MAX_VALUE;
        for (int r = 80; r <= 420; r += 20) for (int[] dir : new int[][]{{1,0},{-1,0},{0,1},{0,-1}}) {
            int x = cx + dir[0] * r, z = cz + dir[1] * r;
            Column c = t.sample(x, z);
            if ((c.sea || c.hasWater()) && r < best) { best = r; bestX = x; bestZ = z; }
        }
        if (best == Integer.MAX_VALUE) return;
        int dx = Integer.compare(bestX, cx), dz = Integer.compare(bestZ, cz);
        int endX = cx + dx * (best + 35), endZ = cz + dz * (best + 35);
        // Cais de madeira avança da vila até a margem, com postes e lanternas.
        int length = best + 35;
        for (int i = 0; i <= length; i++) {
            int x = cx + dx * i, z = cz + dz * i;
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            Column c = t.sample(x, z);
            int y = c.sea ? VerdenTerrain.SEA + 1 : c.surface + 1;
            put(out, x, y, z, "minecraft:oak_planks", minX, minZ, maxX, maxZ);
            if (i % 8 == 0) {
                for (int side = -1; side <= 1; side += 2) {
                    int px = x + (dz == 0 ? 0 : side), pz = z + (dx == 0 ? 0 : side);
                    put(out, px, y + 1, pz, "minecraft:oak_fence", minX, minZ, maxX, maxZ);
                }
            }
        }
        for (int i = 0; i <= length; i += 12) {
            int x = cx + dx * i, z = cz + dz * i;
            Column c = t.sample(x, z);
            int y = c.sea ? VerdenTerrain.SEA + 2 : c.surface + 2;
            put(out, x + (dz == 0 ? 2 : 0), y, z + (dx == 0 ? 2 : 0), "minecraft:lantern", minX, minZ, maxX, maxZ);
        }
        // Palmeiras marcam a borda costeira sem introduzir uma espécie tropical no interior do vilarejo.
        for (int i = 0; i <= length; i += 34) {
            int x = cx + dx * Math.max(0, best - 18), z = cz + dz * Math.max(0, best - 18);
            x += (dz == 0 ? (i - length / 2) : 0);
            z += (dx == 0 ? (i - length / 2) : 0);
            Column c = t.sample(x, z);
            if (!c.sea && !c.hasWater()) palm(x, z, c.surface + 1, minX, minZ, maxX, maxZ, out);
        }
    }

    private static void palm(int x, int z, int base, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        for (int y = 0; y < 7; y++) put(out, x, base + y, z, "minecraft:stripped_jungle_log", minX, minZ, maxX, maxZ);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) + Math.abs(dz) > 3) continue;
            put(out, x + dx, base + 6, z + dz, "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
        }
        for (int[] d : new int[][]{{3,0},{-3,0},{0,3},{0,-3},{2,2},{-2,2},{2,-2},{-2,-2}})
            put(out, x + d[0], base + 5, z + d[1], "minecraft:jungle_leaves", minX, minZ, maxX, maxZ);
    }

    private static int mix(int x, int z) {
        int h = x * 0x45d9f3b + z * 0x119de1f3;
        h = (h ^ (h >>> 16)) * 0x45d9f3b;
        return h ^ (h >>> 16);
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
