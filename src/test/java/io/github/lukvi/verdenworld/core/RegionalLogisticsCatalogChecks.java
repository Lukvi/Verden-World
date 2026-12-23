package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class RegionalLogisticsCatalogChecks {
    public static void main(String[] args) {
        check(RegionalLogisticsCatalog.all().size() == 100, "o pacote deve conter exatamente 100 novidades");
        check(RegionalLogisticsCatalog.all().stream().map(RegionalLogisticsCatalog.Feature::id).distinct().count() == 100,
                "cada novidade deve ter identificador único");
        for (RegionalLogisticsCatalog.Category category : RegionalLogisticsCatalog.Category.values()) {
            check(RegionalLogisticsCatalog.inCategory(category).size() == 10,
                    "cada categoria deve conter dez novidades: " + category);
        }
        check(RegionalLogisticsCatalog.unitWeight(RegionalProduction.COD) == 4,
                "peixe fresco deve ocupar mais capacidade que uma carga leve");
        check(RegionalLogisticsCatalog.shipmentCapacity(RegionalLogisticsCatalog.Mode.SEA) >= 8,
                "navios devem ter capacidade mínima de remessa");
        check(RegionalLogisticsCatalog.passengerSeats(RegionalLogisticsCatalog.Mode.ROAD) > 2,
                "serviços de carruagem devem ampliar assentos");
        check(RegionalLogisticsCatalog.marketDemand(RegionalProduction.BREAD) > 0,
                "bancas devem criar procura por mercadorias");

        RegionalTradeNetwork.Shipment heavy = new RegionalTradeNetwork.Shipment(
                "flerin", "okse", RegionalProduction.COD, 20, RegionalTradeNetwork.Mode.SEA);
        TransportManifest manifest = TransportManifest.load(heavy, 20);
        check(manifest.quantity() > 0 && manifest.totalWeight() <=
                        RegionalLogisticsCatalog.weightCapacity(RegionalLogisticsCatalog.Mode.SEA),
                "manifesto não pode ultrapassar o peso disponível");
        check(manifest.quantity() <= heavy.amount(), "manifesto não pode inventar mercadoria");

        Map<String, Map<String, Integer>> stocks = new HashMap<>();
        stocks.put("flerin", new HashMap<>(Map.of(RegionalProduction.COD, 80)));
        stocks.put("okse", new HashMap<>(Map.of(RegionalProduction.COD, 0)));
        var shipments = RegionalTradeNetwork.planDailyShipments(stocks);
        check(shipments.stream().anyMatch(s -> s.from().equals("flerin") && s.to().equals("okse")
                        && s.itemId().equals(RegionalProduction.COD) && s.amount() > 0
                        && s.mode() == RegionalTradeNetwork.Mode.SEA),
                "excedente de porto deve ser remetido por rota marítima");
        System.out.println("RegionalLogisticsCatalogChecks: OK — 100 novidades");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
