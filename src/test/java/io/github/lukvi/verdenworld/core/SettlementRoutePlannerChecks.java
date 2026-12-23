package io.github.lukvi.verdenworld.core;

import java.util.Map;

public final class SettlementRoutePlannerChecks {
    public static void main(String[] args) {
        Map<String, SettlementRoutePlanner.Position> positions = Map.of(
                "flerin", new SettlementRoutePlanner.Position(91200, 14000),
                "okse", new SettlementRoutePlanner.Position(-156000, 76800),
                "veroogh", new SettlementRoutePlanner.Position(-40800, -115200),
                "juttok", new SettlementRoutePlanner.Position(65200, -61200),
                "suttbahr", new SettlementRoutePlanner.Position(15200, -77200),
                "nagdaar", new SettlementRoutePlanner.Position(-145600, -43200),
                "jord", new SettlementRoutePlanner.Position(-48800, 99600));

        var direct = SettlementRoutePlanner.plan("flerin", "okse", positions);
        check(direct.isReachable(), "Flerin e Okse devem ter uma rota");
        check(direct.legs().size() == 1, "a ligação marítima direta deve ser escolhida");
        check(direct.legs().get(0).mode() == RegionalTradeNetwork.Mode.SEA,
                "a rota Flerin–Okse deve usar o mar");
        check(direct.legs().get(0).distance() > 0, "trecho deve usar coordenadas reais");
        check(direct.distance() == direct.legs().get(0).distance(), "distância total deve somar os trechos");

        var same = SettlementRoutePlanner.plan("flerin", "flerin", positions);
        check(same.isReachable() && same.legs().isEmpty() && same.distance() == 0,
                "origem igual ao destino não exige viagem");
        var missing = SettlementRoutePlanner.plan("flerin", "ilha_inexistente", positions);
        check(!missing.isReachable(), "destino sem coordenadas não pode gerar rota");

        var road = SettlementRoutePlanner.plan("nagdaar", "jord", positions);
        check(road.isReachable(), "rede terrestre deve encontrar rota");
        check(road.legs().stream().allMatch(leg -> leg.distance() > 0),
                "cada etapa deve ter distância válida");
        check(road.nextSettlement().equals(road.legs().get(0).to()),
                "próxima localidade deve corresponder ao primeiro trecho");

        expectFailure(() -> SettlementRoutePlanner.plan("", "flerin", positions));
        expectFailure(() -> SettlementRoutePlanner.plan("flerin", "okse", null));
        System.out.println("SettlementRoutePlannerChecks: OK");
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("entrada inválida deve ser rejeitada");
        } catch (IllegalArgumentException expected) { }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
