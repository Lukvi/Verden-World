package io.github.lukvi.verdenworld.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Rede autoral de comércio entre assentamentos cadastrados.
 * Modos e ligações são adaptações de gameplay, não rotas afirmadas pelos livros.
 */
public final class RegionalTradeNetwork {
    public enum Mode { ROAD, RIVER, SEA }
    public record Route(String from, String to, Mode mode) { }
    public record Shipment(String from, String to, String itemId, int amount, Mode mode) { }

    private static final int EXPORT_THRESHOLD = 24;
    private static final int IMPORT_THRESHOLD = 8;
    private static final List<Route> ROUTES = List.of(
            road("nagdaar", "geerd"),
            road("geerd", "hejury"),
            road("hejury", "hyjnottir"),
            road("hejury", "cambehy"),
            road("nagdaar", "muros_terror"),
            road("nagdaar", "jord"),
            road("jord", "grandeza"),
            road("jord", "montainezz"),
            road("montainezz", "veroogh"),
            road("montainezz", "torre_merlim"),
            road("montainezz", "muzaloth"),
            road("montainezz", "minas_yettus"),
            road("veroogh", "suttbahr"),
            road("veroogh", "verfaeg"),
            road("flerin", "veroogh"),
            road("flerin", "villaes"),
            road("flerin", "rodi"),
            road("rodi", "hjam"),
            road("rodi", "minas_yettus"),
            road("jord", "porto_jord"),
            road("oerr", "cambehy"),
            road("cambehy", "torre_merlim"),
            sea("flerin", "okse"),
            sea("okse", "juttok"),
            sea("juttok", "suttbahr"),
            sea("okse", "ost_sirener"),
            sea("ost_sirener", "maariz"),
            sea("ost_sirener", "oerr"),
            sea("flerin", "porto_jord"),
            river("flerin", "porto_jord")
    );

    private RegionalTradeNetwork() { }

    private static Route road(String a, String b) { return new Route(a, b, Mode.ROAD); }
    private static Route river(String a, String b) { return new Route(a, b, Mode.RIVER); }
    private static Route sea(String a, String b) { return new Route(a, b, Mode.SEA); }

    public static List<Route> routes() { return ROUTES; }

    /**
     * Planeja remessas diárias com base no estoque inicial de cada assentamento.
     * Mercadoria recém-importada não pode ser reexportada no mesmo dia.
     */
    public static List<Shipment> planDailyShipments(Map<String, Map<String, Integer>> stocks) {
        if (stocks == null || stocks.isEmpty()) return List.of();
        Map<String, Map<String, Integer>> remainingExport = new HashMap<>();
        for (Map.Entry<String, Map<String, Integer>> settlement : stocks.entrySet()) {
            Map<String, Integer> budget = new HashMap<>();
            for (String item : RegionalProduction.TRADE_GOODS) {
                int amount = Math.max(0, settlement.getValue().getOrDefault(item, 0));
                budget.put(item, Math.max(0, amount - EXPORT_THRESHOLD / 2));
            }
            remainingExport.put(settlement.getKey(), budget);
        }

        List<Shipment> shipments = new ArrayList<>();
        for (Route route : ROUTES) {
            Map<String, Integer> from = stocks.getOrDefault(route.from(), Map.of());
            Map<String, Integer> to = stocks.getOrDefault(route.to(), Map.of());
            for (String item : RegionalProduction.TRADE_GOODS) {
                int a = Math.max(0, from.getOrDefault(item, 0));
                int b = Math.max(0, to.getOrDefault(item, 0));
                String source;
                String destination;
                int surplus;
                int deficit;
                if (a >= EXPORT_THRESHOLD && b <= IMPORT_THRESHOLD) {
                    source = route.from(); destination = route.to(); surplus = a; deficit = b;
                } else if (b >= EXPORT_THRESHOLD && a <= IMPORT_THRESHOLD) {
                    source = route.to(); destination = route.from(); surplus = b; deficit = a;
                } else {
                    continue;
                }
                int budget = remainingExport.getOrDefault(source, Map.of()).getOrDefault(item, 0);
                RegionalLogisticsCatalog.Mode logisticsMode = RegionalLogisticsCatalog.Mode.valueOf(route.mode().name());
                int weightLimited = RegionalLogisticsCatalog.weightCapacity(logisticsMode)
                        / RegionalLogisticsCatalog.unitWeight(item);
                int amount = Math.min(RegionalLogisticsCatalog.shipmentCapacity(logisticsMode),
                        Math.min(weightLimited, Math.min(budget, Math.max(0, (surplus - deficit) / 4))));
                if (amount <= 0) continue;
                shipments.add(new Shipment(source, destination, item, amount, route.mode()));
                remainingExport.get(source).put(item, budget - amount);
            }
        }
        return List.copyOf(shipments);
    }

    /** Retorna os assentamentos alcançáveis pela rede, útil para validar conexões. */
    public static Set<String> reachableFrom(String start) {
        if (start == null || start.isBlank()) return Set.of();
        Set<String> visited = new HashSet<>();
        ArrayDeque<String> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            for (Route route : ROUTES) {
                String next = route.from().equals(current) ? route.to()
                        : route.to().equals(current) ? route.from() : null;
                if (next != null && visited.add(next)) queue.addLast(next);
            }
        }
        return Set.copyOf(visited);
    }
}
