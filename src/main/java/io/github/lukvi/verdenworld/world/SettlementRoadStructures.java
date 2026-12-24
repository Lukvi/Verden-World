package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Malha de ruas de gameplay para tornar os assentamentos legíveis e conectados.
 * Não define traçados históricos/canônicos: organiza vias locais em torno dos pontos do atlas.
 */
public final class SettlementRoadStructures {
    private SettlementRoadStructures() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ,
                              int maxX, int maxZ, Trees.Sink out) {
        Column column = new Column();
        for (Location location : terrain.locations) {
            if (!location.isSettlement() || location.pending) continue;
            // Capitais e Montainezz possuem malhas viárias próprias nos seus
            // renderizadores. A grade genérica atravessava lotes e calçadas;
            // essas cidades usam somente suas ruas desenhadas por bairro.
            if (location.isCapital() || "cidade-montanha".equals(location.kind)) continue;
            int radius = localRadius(location);
            if (location.x + radius < minX || location.x - radius > maxX
                    || location.z + radius < minZ || location.z - radius > maxZ) continue;
            int spacing = streetSpacing(location);
            int localHalfWidth = 1;
            String road = roadBlock(location);
            int x0 = Math.max(minX, location.x - radius), x1 = Math.min(maxX, location.x + radius);
            int z0 = Math.max(minZ, location.z - radius), z1 = Math.min(maxZ, location.z + radius);
            int sidewalkWidth = 1;
            String sidewalk = location.isCapital() ? "minecraft:stone_bricks"
                    : "cidade-montanha".equals(location.kind) ? "minecraft:stone"
                    : "minecraft:gravel";
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
                int dx = x - location.x, dz = z - location.z;
                int laneX = laneDistance(dx, spacing), laneZ = laneDistance(dz, spacing);
                // O eixo central é a avenida principal; as ruas dos quarteirões são mais estreitas.
                int halfWidthX = dx == 0 ? 2 : localHalfWidth;
                int halfWidthZ = dz == 0 ? 2 : localHalfWidth;
                boolean avenue = laneX <= halfWidthX || laneZ <= halfWidthZ;
                boolean footpath = (laneX > halfWidthX && laneX <= halfWidthX + sidewalkWidth)
                        || (laneZ > halfWidthZ && laneZ <= halfWidthZ + sidewalkWidth);
                if (!avenue && !footpath) continue;
                terrain.sample(x, z, column);
                if (column.sea || column.hasWater() || column.river || column.lake || column.beach) continue;
                // Ruas e calçadas substituem a camada superficial: não podem virar plataformas sobre a grama.
                out.set(x, column.surface, z, avenue ? road : sidewalk);
            }
            streetFurniture(terrain, location, minX, minZ, maxX, maxZ, spacing, localHalfWidth, out);
        }
    }

    /** Escala a malha pelo porte do assentamento para evitar ruas dominando vilas pequenas. */
    private static int localRadius(Location location) {
        if (location.isCapital()) return 210;
        if ("cidade-montanha".equals(location.kind)) return 150;
        return 76;
    }

    private static int streetSpacing(Location location) {
        // O espaçamento acompanha o raio urbano: a malha de vilas pequenas
        // precisa de mais de uma rua transversal para formar quarteirões.
        if (location.isCapital()) return 100;
        if ("cidade-montanha".equals(location.kind)) return 72;
        return 48;
    }

    /** Iluminação pública discreta em cruzamentos; adereço genérico de gameplay, não costume canônico. */
    private static void streetFurniture(VerdenTerrain terrain, Location location, int minX, int minZ,
                                        int maxX, int maxZ, int spacing, int halfWidth, Trees.Sink out) {
        Column column = new Column();
        int radius = localRadius(location);
        for (int gx = firstGridIndex(minX, location.x, spacing) - 1;
             gx <= firstGridIndex(maxX, location.x, spacing) + 1; gx++) {
            int ix = location.x + gx * spacing;
            for (int gz = firstGridIndex(minZ, location.z, spacing) - 1;
                 gz <= firstGridIndex(maxZ, location.z, spacing) + 1; gz++) {
                int iz = location.z + gz * spacing;
                long hash = (gx * 0x9E3779B97F4A7C15L) ^ (gz * 0xC2B2AE3D27D4EB4FL) ^ location.id.hashCode();
                int sideX = (hash & 1) == 0 ? 1 : -1;
                int sideZ = (hash & 2) == 0 ? 1 : -1;
                int x = ix + sideX * (halfWidth + 3), z = iz + sideZ * (halfWidth + 3);
                if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
                if (Math.abs(x - location.x) > radius || Math.abs(z - location.z) > radius) continue;
                terrain.sample(x, z, column);
                if (column.sea || column.hasWater() || column.river || column.lake || column.beach) continue;
                int y = column.surface + 1;
                String post = location.isCapital() ? "minecraft:stone_brick_wall"
                        : "minecraft:oak_fence";
                out.set(x, y, z, post);
                out.set(x, y + 1, z, post);
                out.set(x, y + 2, z, post);
                out.set(x, y + 3, z, "verden_world:street_lamp");

                // Banco público no lado oposto do cruzamento; adaptação urbana de gameplay.
                int benchX = ix - sideX * (halfWidth + 3);
                int benchZ = iz - sideZ * (halfWidth + 3);
                if (benchX >= minX && benchX <= maxX && benchZ >= minZ && benchZ <= maxZ
                        && Math.abs(benchX - location.x) <= radius
                        && Math.abs(benchZ - location.z) <= radius) {
                    terrain.sample(benchX, benchZ, column);
                    if (!column.sea && !column.hasWater() && !column.river && !column.lake && !column.beach)
                        out.set(benchX, column.surface + 1, benchZ, "verden_world:verden_bench");
                }
            }
        }
    }

    /** Índice da malha para coordenadas negativas, sem truncamento em direção a zero. */
    public static int firstGridIndex(int coordinate, int center, int spacing) {
        if (spacing <= 0) throw new IllegalArgumentException("spacing must be positive");
        long index = Math.floorDiv((long) coordinate - center, (long) spacing);
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, index));
    }

    private static int laneDistance(int offset, int spacing) {
        int distance = Math.floorMod(offset + spacing / 2, spacing) - spacing / 2;
        return Math.abs(distance);
    }

    private static String roadBlock(Location location) {
        if (location.isCapital()) return "minecraft:cobblestone";
        if ("cidade-montanha".equals(location.kind)) return "minecraft:stone_bricks";
        if ("vila-porto".equals(location.kind) || "ilha-vila".equals(location.kind))
            return "minecraft:gravel";
        return "minecraft:dirt_path";
    }
}
