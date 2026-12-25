package io.github.lukvi.verdenworld.core;

/** Testes de projeção do jogador e orientação no Atlas de Verden. */
public final class AtlasNavigationPolicyChecks {
    public static void main(String[] args) {
        AtlasNavigationPolicy.MapPoint origin = AtlasNavigationPolicy.mapPoint(
                0, 0, 160, 120, 10, 320, 240, 320, 240);
        check(origin.x() == 160 && origin.y() == 120, "origem cartográfica");
        AtlasNavigationPolicy.MapPoint east = AtlasNavigationPolicy.mapPoint(
                100, 0, 160, 120, 10, 320, 240, 320, 240);
        check(east.x() == 170 && east.y() == 120, "posição a leste");
        AtlasNavigationPolicy.MapPoint west = AtlasNavigationPolicy.mapPoint(
                -100, 0, 160, 120, 10, 320, 240, 320, 240);
        check(west.x() == 150 && west.y() == 120, "posição a oeste");
        AtlasNavigationPolicy.MapPoint outside = AtlasNavigationPolicy.mapPoint(
                100_000, 0, 160, 120, 10, 320, 240, 320, 240);
        check(outside.x() > 320, "posições fora do raster não são projetadas falsamente na borda");

        check(AtlasNavigationPolicy.distanceBlocks(0, 0, 3, 4) == 5.0, "distância euclidiana");
        check("N".equals(AtlasNavigationPolicy.direction(0, 0, 0, -10)), "norte");
        check("NE".equals(AtlasNavigationPolicy.direction(0, 0, 10, -10)), "nordeste");
        check("L".equals(AtlasNavigationPolicy.direction(0, 0, 10, 0)), "leste");
        check("SE".equals(AtlasNavigationPolicy.direction(0, 0, 10, 10)), "sudeste");
        check("S".equals(AtlasNavigationPolicy.direction(0, 0, 0, 10)), "sul");
        check("SO".equals(AtlasNavigationPolicy.direction(0, 0, -10, 10)), "sudoeste");
        check("O".equals(AtlasNavigationPolicy.direction(0, 0, -10, 0)), "oeste");
        check("NO".equals(AtlasNavigationPolicy.direction(0, 0, -10, -10)), "noroeste");
        check("AQUI".equals(AtlasNavigationPolicy.direction(5, 5, 5, 5)), "mesma posição");
        boolean rejected = false;
        try {
            AtlasNavigationPolicy.mapPoint(0, 0, 0, 0, 0, 320, 240, 320, 240);
        } catch (IllegalArgumentException expected) {
            rejected = true;
        }
        check(rejected, "transformação inválida rejeitada");
        check(rejects(() -> AtlasNavigationPolicy.mapPoint(0, 0, Double.NaN, 0,
                10, 320, 240, 320, 240)), "origem não finita rejeitada");
        check(rejects(() -> AtlasNavigationPolicy.distanceBlocks(0, 0, Double.POSITIVE_INFINITY, 1)),
                "distância com coordenada infinita rejeitada");
        check(rejects(() -> AtlasNavigationPolicy.direction(0, 0, Double.NaN, 1)),
                "rumo com coordenada NaN rejeitado");
        System.out.println("AtlasNavigationPolicyChecks: OK");
    }

    private static boolean rejects(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
