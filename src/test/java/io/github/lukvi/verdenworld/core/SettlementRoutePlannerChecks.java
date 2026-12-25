package io.github.lukvi.verdenworld.core;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class SettlementRoutePlannerChecks {
    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromDir(Path.of("src/main/resources/verden_world/maps"));
        Map<String, SettlementRoutePlanner.Position> positions = new HashMap<>();
        for (Location location : terrain.locations)
            positions.put(location.id, new SettlementRoutePlanner.Position(location.x, location.z));

        var direct = SettlementRoutePlanner.plan("flerin", "okse", positions);
        check(direct.isReachable(), "Flerin e Okse devem ter uma rota");
        check(direct.legs().size() == 1, "a ligação marítima direta deve ser escolhida");
        check(direct.legs().get(0).mode() == RegionalTradeNetwork.Mode.SEA,
                "a rota Flerin–Okse deve usar o mar");
        check(direct.legs().get(0).distance() > 0, "trecho deve usar coordenadas reais do mapa");
        check(direct.distance() == direct.legs().get(0).distance(), "distância total deve somar os trechos");

        var same = SettlementRoutePlanner.plan("flerin", "flerin", positions);
        check(same.isReachable() && same.legs().isEmpty() && same.distance() == 0,
                "origem igual ao destino não exige viagem");

        var road = SettlementRoutePlanner.plan("nagdaar", "jord", positions);
        check(road.isReachable(), "rede terrestre deve encontrar rota");
        check(road.legs().stream().allMatch(leg -> leg.distance() > 0),
                "cada etapa deve ter distância válida");
        check(road.nextSettlement().equals(road.legs().get(0).to()),
                "próxima localidade deve corresponder ao primeiro trecho");
        check(road.legs().stream().allMatch(leg -> leg.mode() == RegionalTradeNetwork.Mode.ROAD),
                "Nagdaar–Jord deve permanecer em rotas terrestres");

        expectFailure(() -> SettlementRoutePlanner.plan("", "flerin", positions));
        expectFailure(() -> SettlementRoutePlanner.plan("flerin", "ilha_inexistente", positions));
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
