package io.github.lukvi.verdenworld.core;

/** Conversões e leitura de direção usadas pelo atlas; sem dependência do cliente Minecraft. */
public final class AtlasNavigationPolicy {
    private static final String[] DIRECTIONS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};

    private AtlasNavigationPolicy() { }

    public record MapPoint(int x, int y) { }

    /** Converte coordenadas de mundo para pixels do raster cartográfico. */
    public static MapPoint mapPoint(double worldX, double worldZ, double originX, double originZ,
                                    double blocksPerPixel, int rasterWidth, int rasterHeight,
                                    int mapWidth, int mapHeight) {
        if (!Double.isFinite(worldX) || !Double.isFinite(worldZ)
                || !Double.isFinite(originX) || !Double.isFinite(originZ)
                || !Double.isFinite(blocksPerPixel) || blocksPerPixel <= 0
                || rasterWidth <= 0 || rasterHeight <= 0 || mapWidth <= 0 || mapHeight <= 0) {
            throw new IllegalArgumentException("Invalid atlas coordinate transform");
        }
        double rasterX = originX + worldX / blocksPerPixel;
        double rasterZ = originZ + worldZ / blocksPerPixel;
        int x = (int) Math.floor(rasterX / rasterWidth * mapWidth);
        int y = (int) Math.floor(rasterZ / rasterHeight * mapHeight);
        return new MapPoint(x, y);
    }

    public static double distanceBlocks(double fromX, double fromZ, double toX, double toZ) {
        requireFinite(fromX, fromZ, toX, toZ);
        return Math.hypot(toX - fromX, toZ - fromZ);
    }

    /** Direção em oito rumos, com L/O para leste/oeste em português. */
    public static String direction(double fromX, double fromZ, double toX, double toZ) {
        requireFinite(fromX, fromZ, toX, toZ);
        double dx = toX - fromX;
        double dz = toZ - fromZ;
        if (dx == 0.0 && dz == 0.0) return "AQUI";
        double bearing = Math.atan2(dx, -dz);
        int sector = Math.floorMod((int) Math.round(bearing / (Math.PI / 4.0)), 8);
        return DIRECTIONS[sector];
    }

    private static void requireFinite(double... values) {
        for (double value : values) {
            if (!Double.isFinite(value))
                throw new IllegalArgumentException("Atlas coordinates must be finite");
        }
    }
}
