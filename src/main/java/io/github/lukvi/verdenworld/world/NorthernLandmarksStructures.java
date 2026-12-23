package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Marcos de Muzaloth e do cemitério de De Tous Les Anges.
 * As descrições materiais vêm do cânone; implantação e soluções de gameplay são adaptações.
 */
public final class NorthernLandmarksStructures {
    private NorthernLandmarksStructures() { }

    public static void render(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        tower(t, minX, minZ, maxX, maxZ, out);
        cemetery(t, minX, minZ, maxX, maxZ, out);
    }

    private static void tower(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("muzaloth");
        if (loc == null || maxX < loc.x - 48 || minX > loc.x + 48 || maxZ < loc.z - 48 || minZ > loc.z + 48) return;
        Column center = t.sample(loc.x, loc.z);
        if (center.sea || center.hasWater()) return;
        int base = center.surface + 1;
        int radius = 13;
        // Pátio de pedra irregular, sem criar uma plataforma quadrada gigante.
        for (int x = Math.max(minX, loc.x - 25); x <= Math.min(maxX, loc.x + 25); x++)
            for (int z = Math.max(minZ, loc.z - 25); z <= Math.min(maxZ, loc.z + 25); z++) {
                int dx = x - loc.x, dz = z - loc.z;
                if (dx * dx + dz * dz <= 25 * 25) {
                    Column c = t.sample(x, z);
                    if (!c.sea && !c.hasWater()) put(out, x, c.surface + 1, z,
                            Math.floorMod(x + z, 7) == 0 ? "minecraft:polished_deepslate" : "minecraft:deepslate_tiles", minX, minZ, maxX, maxZ);
                }
            }
        // Corpo principal: torre alta, retangular, com pavimentos legíveis pelas janelas.
        for (int y = 0; y <= 64; y++) {
            int inset = y < 48 ? 0 : (y < 56 ? 1 : 2);
            int r = radius - inset;
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                int ax = Math.abs(dx), az = Math.abs(dz);
                boolean edge = ax == r || az == r;
                if (!edge) continue;
                boolean windowBand = y >= 4 && y <= 58 && y % 7 >= 2 && y % 7 <= 4;
                boolean window = windowBand && ((ax == r && Math.floorMod(dz + 30, 9) == 0)
                        || (az == r && Math.floorMod(dx + 30, 9) == 0));
                String block = window ? "minecraft:gray_stained_glass" : "minecraft:polished_deepslate";
                put(out, loc.x + dx, base + y, loc.z + dz, block, minX, minZ, maxX, maxZ);
            }
            // Faixas de cornija distinguem os níveis e evitam uma parede lisa de 64 blocos.
            if (y > 0 && y % 8 == 0) {
                for (int d = -r - 1; d <= r + 1; d++) {
                    put(out, loc.x + d, base + y, loc.z - r - 1, "minecraft:deepslate_brick_slab", minX, minZ, maxX, maxZ);
                    put(out, loc.x + d, base + y, loc.z + r + 1, "minecraft:deepslate_brick_slab", minX, minZ, maxX, maxZ);
                    put(out, loc.x - r - 1, base + y, loc.z + d, "minecraft:deepslate_brick_slab", minX, minZ, maxX, maxZ);
                    put(out, loc.x + r + 1, base + y, loc.z + d, "minecraft:deepslate_brick_slab", minX, minZ, maxX, maxZ);
                }
            }
        }
        // Pisos internos em intervalos regulares; o vazio central preserva o poço do elevador.
        for (int floorY = 8; floorY <= 56; floorY += 8) {
            for (int dx = -11; dx <= 11; dx++) for (int dz = -11; dz <= 11; dz++) {
                if (Math.abs(dx) <= 2 && Math.abs(dz) <= 2) continue;
                String floor = Math.floorMod(dx + dz + floorY, 5) == 0
                        ? "minecraft:polished_deepslate" : "minecraft:deepslate_tiles";
                put(out, loc.x + dx, base + floorY, loc.z + dz, floor, minX, minZ, maxX, maxZ);
            }
            // Aberturas laterais estreitas deixam espaço para circulação entre os níveis.
            for (int step = 0; step < 4; step++)
                put(out, loc.x - 10 + step, base + floorY, loc.z + 9, "minecraft:air", minX, minZ, maxX, maxZ);
        }
        // Quatro torretas e ameias no coroamento.
        for (int sx : new int[]{-10, 10}) for (int sz : new int[]{-10, 10}) {
            for (int y = 48; y <= 72; y++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                if (edge) put(out, loc.x + sx + dx, base + y, loc.z + sz + dz,
                        "minecraft:deepslate_bricks", minX, minZ, maxX, maxZ);
            }
            for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) {
                if (Math.abs(dx) == 4 || Math.abs(dz) == 4)
                    put(out, loc.x + sx + dx, base + 73, loc.z + sz + dz, "minecraft:deepslate_brick_wall", minX, minZ, maxX, maxZ);
            }
        }
        // Cobertura de neve em pequenas manchas, não uma tampa uniforme.
        for (int dx = -12; dx <= 12; dx++) for (int dz = -12; dz <= 12; dz++) {
            if ((dx * 17 + dz * 11) % 13 == 0 && dx * dx + dz * dz < 150)
                put(out, loc.x + dx, base + 65, loc.z + dz, "minecraft:snow", minX, minZ, maxX, maxZ);
        }
        // Poço central vertical: eixo reservado à adaptação de elevador interno.
        for (int y = 1; y < 64; y++) {
            put(out, loc.x, base + y, loc.z, "minecraft:air", minX, minZ, maxX, maxZ);
            if (y % 8 == 0) put(out, loc.x + 1, base + y, loc.z, "minecraft:iron_block", minX, minZ, maxX, maxZ);
        }
        // Entrada destacada e escadaria curta de aproximação.
        for (int y = 1; y <= 4; y++) {
            put(out, loc.x, base + y, loc.z + radius, "minecraft:air", minX, minZ, maxX, maxZ);
            put(out, loc.x - 1, base + y, loc.z + radius, "minecraft:polished_deepslate", minX, minZ, maxX, maxZ);
            put(out, loc.x + 1, base + y, loc.z + radius, "minecraft:polished_deepslate", minX, minZ, maxX, maxZ);
        }
        for (int i = 1; i <= 12; i++) put(out, loc.x, base + 1, loc.z + radius + i,
                "minecraft:deepslate_brick_stairs[facing=north]", minX, minZ, maxX, maxZ);
    }

    private static void cemetery(VerdenTerrain t, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location loc = t.byId.get("templo_casthiel");
        if (loc == null || maxX < loc.x - 70 || minX > loc.x + 70 || maxZ < loc.z - 70 || minZ > loc.z + 70) return;
        // Pequeno cemitério ao lado do templo: caminhos de terra úmida e lápides diferentes.
        int cx = loc.x + 34, cz = loc.z + 8;
        Column center = t.sample(cx, cz);
        if (center.sea || center.hasWater()) return;
        for (int x = Math.max(minX, cx - 24); x <= Math.min(maxX, cx + 24); x++)
            for (int z = Math.max(minZ, cz - 20); z <= Math.min(maxZ, cz + 20); z++) {
                int dx = x - cx, dz = z - cz;
                if (dx * dx / 2 + dz * dz < 470) {
                    Column c = t.sample(x, z);
                    if (!c.sea && !c.hasWater()) {
                        String ground = Math.floorMod(x * 3 + z, 11) == 0 ? "minecraft:moss_block" : "minecraft:rooted_dirt";
                        put(out, x, c.surface + 1, z, ground, minX, minZ, maxX, maxZ);
                        if (Math.floorMod(x + z * 2, 19) == 0)
                            put(out, x, c.surface + 2, z, "minecraft:glow_lichen[up=true]", minX, minZ, maxX, maxZ);
                    }
                }
            }
        int[][] graves = {{-15,-10},{-7,-12},{3,-11},{12,-8},{-17,0},{-8,1},{2,0},{14,2},{-13,11},{-3,12},{8,11},{17,10}};
        for (int i = 0; i < graves.length; i++) {
            int x = cx + graves[i][0], z = cz + graves[i][1];
            Column c = t.sample(x, z);
            if (c.sea || c.hasWater()) continue;
            int y = c.surface + 1;
            String stone = i % 3 == 0 ? "minecraft:polished_andesite" : i % 3 == 1 ? "minecraft:stone_bricks" : "minecraft:andesite";
            put(out, x, y, z, stone, minX, minZ, maxX, maxZ);
            put(out, x, y + 1, z, i % 2 == 0 ? "minecraft:stone_brick_wall" : "minecraft:stone_brick_slab", minX, minZ, maxX, maxZ);
            if (i % 4 == 0) put(out, x, y + 2, z, "minecraft:stone_brick_wall", minX, minZ, maxX, maxZ);
            put(out, x + 1, y + 1, z, "minecraft:white_tulip", minX, minZ, maxX, maxZ);
            if (i % 3 == 0) put(out, x - 1, y + 1, z, "minecraft:azure_bluet", minX, minZ, maxX, maxZ);
        }
        // Caminho discreto entre a entrada do cemitério e a direção do templo.
        for (int i = 0; i <= 22; i++) {
            int x = cx - 22 + i, z = cz - 2;
            Column c = t.sample(x, z);
            if (!c.sea && !c.hasWater()) put(out, x, c.surface + 1, z,
                    "minecraft:coarse_dirt", minX, minZ, maxX, maxZ);
        }
    }

    private static void put(Trees.Sink out, int x, int y, int z, String id, int minX, int minZ, int maxX, int maxZ) {
        if (x >= minX && x <= maxX && z >= minZ && z <= maxZ && y > VerdenTerrain.MIN_Y && y < VerdenTerrain.MAX_Y)
            out.set(x, y, z, id);
    }
}
