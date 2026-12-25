package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Regras de acesso físico ao mercado. O painel continua centralizado, mas
 * comprar/vender exige estar junto a uma banca da localidade correspondente.
 */
public final class MarketAccessPolicy {
    private MarketAccessPolicy() { }

    /** O mercado físico e suas bancas existem no Overworld do mod. */
    public static boolean isMarketDimension(String dimensionId) {
        return "minecraft:overworld".equals(dimensionId);
    }

    public static boolean isWithinStall(String locationId, int playerX, int playerZ,
                                        int locationX, int locationZ,
                                        List<MarketVendorCatalog.Stall> stalls, int radius) {
        if (locationId == null || locationId.isBlank() || stalls == null || radius < 0) return false;
        long maxDistanceSquared = (long) radius * radius;
        for (MarketVendorCatalog.Stall stall : stalls) {
            if (!locationId.equals(stall.locationId())) continue;
            long stallX = (long) locationX + stall.xOffset();
            long stallZ = (long) locationZ + stall.zOffset();
            long dx = (long) playerX - stallX;
            long dz = (long) playerZ - stallZ;
            // Limita cada eixo antes de elevar ao quadrado: coordenadas extremas
            // podem exceder sqrt(Long.MAX_VALUE) e causar overflow silencioso.
            if (Math.abs(dx) > radius || Math.abs(dz) > radius) continue;
            if (dx * dx + dz * dz <= maxDistanceSquared) return true;
        }
        return false;
    }
}
