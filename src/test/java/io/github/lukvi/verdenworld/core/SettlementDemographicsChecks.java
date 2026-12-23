package io.github.lukvi.verdenworld.core;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SettlementDemographicsChecks {
    private SettlementDemographicsChecks() { }

    public static void main(String[] args) {
        require(SettlementDemographics.populationForKind("capital") == 1400, "capital deve ser grande");
        require(SettlementDemographics.populationForKind("cidade-montanha") == 550, "cidade média");
        require(SettlementDemographics.populationForKind("vila") == 100, "vila menor que cidade");
        require(SettlementDemographics.populationForKind("ilha-vila") == 60, "povoado insular pequeno");
        require(SettlementDemographics.populationForKind("torre") == 18, "posto isolado");
        require(SettlementDemographics.populationForKind("capital")
                > SettlementDemographics.populationForKind("cidade-montanha"), "capital > cidade");
        require(SettlementDemographics.populationForKind("cidade-montanha")
                > SettlementDemographics.populationForKind("vila"), "cidade > vila");
        require(SettlementDemographics.activeNpcCap("capital")
                > SettlementDemographics.activeNpcCap("vila"), "capacidade ativa acompanha porte");

        Map<String, String> kinds = new LinkedHashMap<>();
        kinds.put("jord", "capital");
        kinds.put("nagdaar", "capital");
        kinds.put("veroogh", "capital");
        kinds.put("flerin", "capital");
        kinds.put("montainezz", "cidade-montanha");
        for (int i = 0; i < 9; i++) kinds.put("vila_" + i, "vila");
        kinds.put("okse", "vila-porto");
        kinds.put("porto_jord", "vila-porto");
        kinds.put("juttok", "ilha-vila");
        kinds.put("cambehy", "reservas");
        kinds.put("torre_merlim", "torre");
        kinds.put("muzaloth", "fortaleza-torre");
        kinds.put("minas_yettus", "minas");
        kinds.put("maariz", "ilha-porto (piratas)");
        kinds.put("ost_sirener", "ilha-cidade");
        kinds.put("grandeza", "vila-militar");
        kinds.put("muros_terror", "fortaleza");
        require(SettlementDemographics.totalPopulation(kinds) == 8978,
                "população de gameplay das localidades incluindo Flerin deve ser 8.978");
        require(SettlementDemographics.householdsForKind("capital") == 420, "capital deve ter 420 lares");
        require(SettlementDemographics.populationForKind("floresta") == 0,
                "acidentes geográficos não devem gerar moradores urbanos");
        System.out.println("SettlementDemographicsChecks: OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
