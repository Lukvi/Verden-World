package io.github.lukvi.verdenworld.world;

import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.Trees;
import io.github.lukvi.verdenworld.core.VerdenTerrain;

/**
 * Quadros de avisos nas áreas públicas já previstas nas estruturas.
 * As posições exatas dos quadros são adaptações de gameplay, não cânone geográfico.
 */
public final class NoticeBoardStructures {
    private NoticeBoardStructures() { }

    public static void render(VerdenTerrain terrain, int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        place(terrain, "flerin", 34, 12, minX, minZ, maxX, maxZ, out);
        place(terrain, "okse", 25, 16, minX, minZ, maxX, maxZ, out);
        place(terrain, "geerd", 27, -7, minX, minZ, maxX, maxZ, out);
        place(terrain, "hjam", 22, -12, minX, minZ, maxX, maxZ, out);
        place(terrain, "hejury", 15, -10, minX, minZ, maxX, maxZ, out);
        place(terrain, "hyjnottir", 0, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "porto_jord", 110, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "jord", -145, 105, minX, minZ, maxX, maxZ, out);
        place(terrain, "nagdaar", 8, 150, minX, minZ, maxX, maxZ, out);
        place(terrain, "veroogh", 14, 130, minX, minZ, maxX, maxZ, out);
        place(terrain, "montainezz", 20, 15, minX, minZ, maxX, maxZ, out);
        place(terrain, "suttbahr", 18, 12, minX, minZ, maxX, maxZ, out);
        place(terrain, "verfaeg", 0, 0, minX, minZ, maxX, maxZ, out);
        place(terrain, "villaes", 10, 8, minX, minZ, maxX, maxZ, out);
        place(terrain, "rodi", 18, 10, minX, minZ, maxX, maxZ, out);
        place(terrain, "juttok", 0, 0, minX, minZ, maxX, maxZ, out);
        for (Location location : terrain.locations)
            if (!LISTED.contains(location.id) && (location.isSettlement() || "intersecao_rios".equals(location.id)))
                place(terrain, location.id, 10, 8, minX, minZ, maxX, maxZ, out);
    }

    private static final java.util.Set<String> LISTED = java.util.Set.of("flerin", "okse", "geerd", "hjam", "hejury",
            "hyjnottir", "porto_jord", "jord", "nagdaar", "veroogh", "montainezz", "suttbahr", "verfaeg", "villaes",
            "rodi", "juttok");

    /** O ponto livre mais próximo do desejado: fora de construções e muros e longe dos outros. */
    private static int[] free(VerdenTerrain terrain, Location location, int dx, int dz, java.util.List<int[]> taken) {
        CityStructures.Plan plan = CityStructures.plan(terrain, location.id);
        for (int radius = 0; radius <= 30; radius++)
            for (int a = -radius; a <= radius; a++)
                for (int b = -radius; b <= radius; b++) {
                    if (Math.max(Math.abs(a), Math.abs(b)) != radius) continue;
                    int x = dx + a, z = dz + b;
                    if (taken.stream().anyMatch(t -> Math.abs(t[0] - x) < 3 && Math.abs(t[1] - z) < 3)) continue;
                    if (plan != null && !open(plan, x, z)) continue;
                    Column column = terrain.sample(location.x + x, location.z + z);
                    if (column.sea || column.hasWater()) continue;
                    return new int[]{x, z};
                }
        return null;
    }

    private static boolean open(CityStructures.Plan plan, int x, int z) {
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++) {
                byte cell = CityStructures.cell(plan, x + a, z + b);
                if (cell != CityStructures.FREE && cell != CityStructures.STREET && cell != CityStructures.PLAZA)
                    return false;
            }
        return true;
    }

    private static void place(VerdenTerrain terrain, String id, int dx, int dz,
                              int minX, int minZ, int maxX, int maxZ, Trees.Sink out) {
        Location location = terrain.byId.get(id);
        if (location == null || location.pending) return;
        // Nada disso se afasta muito do ponto pedido: poupa o plano das cidades longe do trecho.
        if (location.x + dx + 40 < minX || location.x + dx - 40 > maxX
                || location.z + dz + 40 < minZ || location.z + dz - 40 > maxZ) return;
        java.util.List<int[]> taken = new java.util.ArrayList<>();
        String[] blocks = {"verden_world:notice_board", "verden_world:cartaz_imoveis", "verden_world:posto_diligencia",
                "verden_world:wooden_crate"};
        int[][] wanted = {{0, 0}, {-4, 0}, {4, 0}, {0, 3}};
        for (int i = 0; i < blocks.length; i++) {
            int[] at = free(terrain, location, dx + wanted[i][0], dz + wanted[i][1], taken);
            if (at == null) continue;
            taken.add(at);
            int x = location.x + at[0], z = location.z + at[1];
            if (x < minX || x > maxX || z < minZ || z > maxZ) continue;
            out.set(x, terrain.sample(x, z).surface + 1, z, blocks[i]);
        }
        // Um ponto de luz discreto identifica o quadro à noite sem criar um marco monumental.
        int[] lamp = free(terrain, location, dx + 2, dz - 3, taken);
        if (lamp == null) return;
        int x = location.x + lamp[0], z = location.z + lamp[1];
        if (x < minX || x > maxX || z < minZ || z > maxZ) return;
        int base = terrain.sample(x, z).surface + 1;
        out.set(x, base, z, "minecraft:spruce_fence");
        out.set(x, base + 1, z, "minecraft:spruce_fence");
        out.set(x, base + 2, z, "minecraft:lantern");
    }
}
