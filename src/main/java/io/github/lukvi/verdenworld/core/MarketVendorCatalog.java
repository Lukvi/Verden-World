package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Bancas atendidas por comerciantes físicos. Coordenadas relativas às praças
 * construídas em cada capital; são adaptações de gameplay, não pontos canônicos.
 */
public final class MarketVendorCatalog {
    public record Stall(String locationId, int index, int xOffset, int zOffset) {
        public String tag() {
            return "verden_market_vendor_" + locationId + "_" + index;
        }
    }

    private static final List<Stall> STALLS = List.of(
            new Stall("flerin", 0, 213, 56),
            new Stall("flerin", 1, 257, 56),
            new Stall("flerin", 2, 235, 103),
            new Stall("veroogh", 0, -117, 96),
            new Stall("veroogh", 1, -105, 96),
            new Stall("veroogh", 2, -93, 96),
            new Stall("jord", 0, -158, 111),
            new Stall("jord", 1, -145, 111),
            new Stall("jord", 2, -132, 111)
    );

    private MarketVendorCatalog() { }

    public static List<Stall> stalls() {
        return STALLS;
    }
}
