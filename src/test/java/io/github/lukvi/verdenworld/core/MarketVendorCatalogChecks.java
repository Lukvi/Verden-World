package io.github.lukvi.verdenworld.core;

import java.util.HashSet;
import java.util.Set;

/** Garante que as bancas do mercado tenham IDs, coordenadas e relógio estáveis. */
public final class MarketVendorCatalogChecks {
    public static void main(String[] args) {
        var stalls = MarketVendorCatalog.stalls();
        if (MarketVendorCatalog.minuteOfDay(0L) != 360
                || MarketVendorCatalog.minuteOfDay(6000L) != 720
                || MarketVendorCatalog.minuteOfDay(13999L) != 1199
                || MarketVendorCatalog.minuteOfDay(14000L) != 1200
                || MarketVendorCatalog.minuteOfDay(18000L) != 0
                || MarketVendorCatalog.minuteOfDay(-1L) != 359)
            throw new AssertionError("conversão do relógio Minecraft para minutos do dia inválida");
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
        if (stalls.size() != 19)
            throw new AssertionError("esperadas dezenove bancas, encontradas " + stalls.size());
        Set<String> tags = new HashSet<>();
        Set<String> positions = new HashSet<>();
        Set<String> locations = new HashSet<>();
        for (var stall : stalls) {
            if (!Set.of("flerin", "veroogh", "jord", "villaes").contains(stall.locationId()))
                throw new AssertionError("localidade sem mercado documentado: " + stall.locationId());
            int maxIndex = switch (stall.locationId()) {
                case "flerin" -> 5;
                case "veroogh", "jord" -> 4;
                default -> 2;
            };
            if (stall.index() < 0 || stall.index() > maxIndex)
                throw new AssertionError("índice de banca inválido: " + stall);
            if (!tags.add(stall.tag()))
                throw new AssertionError("tag de banca duplicada: " + stall.tag());
            if (!positions.add(stall.locationId() + ":" + stall.xOffset() + ":" + stall.zOffset()))
                throw new AssertionError("duas bancas ocupam a mesma posição: " + stall);
            locations.add(stall.locationId());
        }
        if (!locations.equals(Set.of("flerin", "veroogh", "jord", "villaes")))
            throw new AssertionError("catálogo não cobre as quatro localidades previstas: " + locations);
        Set<String> expectedFrontPositions = Set.of(
                "flerin:213:56", "flerin:257:56", "flerin:213:100",
                "flerin:257:100", "flerin:235:53", "flerin:235:103",
                "veroogh:-129:96", "veroogh:-117:96", "veroogh:-105:96",
                "veroogh:-93:96", "veroogh:-81:96",
                "jord:-171:111", "jord:-158:111", "jord:-145:111",
                "jord:-132:111", "jord:-119:111",
                "villaes:-5:-5", "villaes:5:-5", "villaes:0:5");
        Set<String> actualFrontPositions = new HashSet<>();
        for (var stall : stalls)
            actualFrontPositions.add(stall.locationId() + ":" + stall.xOffset() + ":" + stall.zOffset());
        if (!actualFrontPositions.equals(expectedFrontPositions))
            throw new AssertionError("comerciantes não estão alinhados às frentes das bancas construídas");
        for (var expected : java.util.Map.of("flerin", 6L, "veroogh", 5L, "jord", 5L, "villaes", 3L).entrySet()) {
            long actual = stalls.stream().filter(stall -> expected.getKey().equals(stall.locationId())).count();
            if (actual != expected.getValue())
                throw new AssertionError(expected.getKey() + " deveria ter " + expected.getValue()
                        + " bancas, mas possui " + actual);
        }
        long villaesStalls = stalls.stream().filter(stall -> "villaes".equals(stall.locationId())).count();
        if (villaesStalls != 3 || stalls.stream().filter(stall -> "villaes".equals(stall.locationId()))
                .anyMatch(stall -> Math.abs(stall.xOffset()) > 8 || Math.abs(stall.zOffset()) > 8))
            throw new AssertionError("Villaes precisa de três bancas dentro da praça central");
        System.out.println("MarketVendorCatalogChecks: dezenove bancas em quatro localidades, relógio, tags e coordenadas únicas OK.");
    }
}
