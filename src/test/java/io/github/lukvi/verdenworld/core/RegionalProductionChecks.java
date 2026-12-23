package io.github.lukvi.verdenworld.core;

import java.util.Map;

public final class RegionalProductionChecks {
    public static void main(String[] args) {
        Map<String, Integer> production = RegionalProduction.dailyNet(1200, Map.of(
                "Agricultor", 40, "Padeiro", 80, "Carpinteiro", 12,
                "Pescador", 16, "Curtidor", 8, "Cozinheiro", 12,
                "Criador de animais", 10, "Mercador", 15));
        check(production.getOrDefault(RegionalProduction.WHEAT, 0) > 0, "agricultores devem produzir trigo");
        check(production.getOrDefault(RegionalProduction.BREAD, 0) > 0, "padeiros devem produzir pão após a demanda");
        check(production.getOrDefault(RegionalProduction.OAK_LOG, 0) > 0, "carpinteiros devem produzir madeira");
        check(production.getOrDefault(RegionalProduction.COD, 0) > 0, "pescadores devem produzir peixe");
        check(production.getOrDefault(RegionalProduction.LEATHER, 0) > 0, "curtidores devem produzir couro");
        check(production.getOrDefault(RegionalProduction.TRAVEL_STEW, 0) > 0, "cozinheiros devem produzir refeições");
        check(production.get(RegionalProduction.BREAD) < 16, "a demanda diária deve reduzir o estoque de pão");
        check(RegionalProduction.dailyNet(0, Map.of()).isEmpty(), "assentamento sem população/ofícios não deve gerar mercadorias");
        Map<String, Integer> ordinary = RegionalProduction.dailyNet(1200, Map.of("Padeiro", 80), 100);
        Map<String, Integer> market = RegionalProduction.dailyNet(1200, Map.of("Padeiro", 80), 200);
        check(market.get(RegionalProduction.BREAD) < ordinary.get(RegionalProduction.BREAD),
                "festival deve aumentar consumo de pão nas bancas");
        expectFailure(() -> RegionalProduction.dailyNet(10, Map.of(), 501));
        System.out.println("RegionalProductionChecks: OK");
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("multiplicador inválido deve ser rejeitado");
        } catch (IllegalArgumentException expected) { }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
