package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

/** Garante que as bancas do mercado tenham IDs e coordenadas estáveis e sem colisões. */
public final class MarketVendorCatalogChecks {
    public static void main(String[] args) {
        var stalls = MarketVendorCatalog.stalls();
        if (!MarketVendorCatalog.isOpenAt(360) || !MarketVendorCatalog.isOpenAt(1199)
                || MarketVendorCatalog.isOpenAt(359) || MarketVendorCatalog.isOpenAt(1200)
                || !MarketVendorCatalog.isOpenAt(24 * 60 + 360)
                || MarketVendorCatalog.isOpenAt(-1))
            throw new AssertionError("horário comercial deve respeitar abertura inclusiva, fechamento exclusivo e dias cíclicos");
        if (!MarketVendorCatalog.shouldUpdateAttention(0)
                || !MarketVendorCatalog.shouldUpdateAttention(20)
                || MarketVendorCatalog.shouldUpdateAttention(21)
                || !MarketVendorCatalog.shouldRefreshStalls(100)
                || MarketVendorCatalog.shouldRefreshStalls(120)
                || !MarketVendorCatalog.shouldRefreshStalls(-100))
            throw new AssertionError("atenção deve atualizar a cada 20 ticks e bancas a cada 100 ticks");
        if (stalls.size() != 9)
            throw new AssertionError("esperadas nove bancas, encontradas " + stalls.size());
        Set<String> tags = new HashSet<>();
        Set<String> positions = new HashSet<>();
        Set<String> locations = new HashSet<>();
        for (var stall : stalls) {
            if (!Set.of("flerin", "veroogh", "jord").contains(stall.locationId()))
                throw new AssertionError("localidade sem mercado documentado: " + stall.locationId());
            if (stall.index() < 0 || stall.index() > 2)
                throw new AssertionError("índice de banca inválido: " + stall);
            if (!tags.add(stall.tag()))
                throw new AssertionError("tag de banca duplicada: " + stall.tag());
            if (!positions.add(stall.locationId() + ":" + stall.xOffset() + ":" + stall.zOffset()))
                throw new AssertionError("duas bancas ocupam a mesma posição: " + stall);
            locations.add(stall.locationId());
        }
        if (!locations.equals(Set.of("flerin", "veroogh", "jord")))
            throw new AssertionError("catálogo não cobre as três localidades previstas: " + locations);
        System.out.println("MarketVendorCatalogChecks: nove bancas, tags e coordenadas únicas OK.");
    }
}
