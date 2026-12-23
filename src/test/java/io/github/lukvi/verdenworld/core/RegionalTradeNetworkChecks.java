package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class RegionalTradeNetworkChecks {
    public static void main(String[] args) {
        Set<String> settlements = Set.of(
                "jord", "nagdaar", "flerin", "veroogh", "montainezz", "geerd", "hyjnottir",
                "hejury", "okse", "rodi", "hjam", "suttbahr", "verfaeg", "villaes", "juttok",
                "oerr", "cambehy", "torre_merlim", "muzaloth", "minas_yettus", "maariz",
                "ost_sirener", "grandeza", "muros_terror", "porto_jord");
        check(RegionalTradeNetwork.reachableFrom("flerin").containsAll(settlements),
                "todos os assentamentos ativos devem estar conectados à rede");
        check(RegionalTradeNetwork.routes().stream().anyMatch(route -> route.mode() == RegionalTradeNetwork.Mode.SEA),
                "a rede deve conter rotas marítimas para navios mercantes");
        check(RegionalTradeNetwork.routes().stream().anyMatch(route -> route.mode() == RegionalTradeNetwork.Mode.ROAD),
                "a rede deve conter rotas terrestres para carruagens");
        check(RegionalTradeNetwork.routes().stream().anyMatch(route -> route.mode() == RegionalTradeNetwork.Mode.RIVER),
                "a rede deve conter conexões fluviais");

        Map<String, Map<String, Integer>> stocks = new HashMap<>();
        stocks.put("flerin", new HashMap<>(Map.of(RegionalProduction.COD, 80)));
        stocks.put("okse", new HashMap<>(Map.of(RegionalProduction.COD, 0)));
        var shipments = RegionalTradeNetwork.planDailyShipments(stocks);
        check(shipments.stream().anyMatch(s -> s.from().equals("flerin") && s.to().equals("okse")
                        && s.itemId().equals(RegionalProduction.COD) && s.amount() > 0
                        && s.mode() == RegionalTradeNetwork.Mode.SEA),
                "excedente do porto deve poder seguir por rota marítima");

        Map<String, Map<String, Integer>> noDeficit = Map.of(
                "flerin", Map.of(RegionalProduction.COD, 80),
                "okse", Map.of(RegionalProduction.COD, 60));
        check(RegionalTradeNetwork.planDailyShipments(noDeficit).stream()
                        .noneMatch(s -> s.from().equals("flerin") && s.to().equals("okse")),
                "não deve enviar mercadoria para um destino que já tem estoque suficiente");

        Map<String, Map<String, Integer>> lowStock = Map.of(
                "flerin", Map.of(RegionalProduction.COD, 20),
                "okse", Map.of(RegionalProduction.COD, 0));
        check(RegionalTradeNetwork.planDailyShipments(lowStock).isEmpty(),
                "não deve exportar abaixo da reserva mínima");

        System.out.println("RegionalTradeNetworkChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
