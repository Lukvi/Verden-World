package io.github.lukvi.verdenworld.core;

/** Evita que pontos de interesse isolados sejam tratados como cidades. */
public final class SettlementClearancePolicyChecks {
    private SettlementClearancePolicyChecks() { }

    public static void main(String[] args) {
        check(SettlementClearancePolicy.blocksEncounter(false, true, 0, 0, 20, 0, 72),
                "assentamento próximo bloqueia encontro");
        check(!SettlementClearancePolicy.blocksEncounter(false, false, 0, 0, 20, 0, 72),
                "ponto de interesse isolado não bloqueia encontro");
        check(!SettlementClearancePolicy.blocksEncounter(true, true, 0, 0, 20, 0, 72),
                "localidade pendente não bloqueia encontro");
        check(!SettlementClearancePolicy.blocksEncounter(false, true, 0, 0, 73, 0, 72),
                "distância além do raio permite encontro");
        check(!SettlementClearancePolicy.blocksEncounter(false, true, 0, 0, 72, 0, 72),
                "limite exato do raio é permitido");
        check(!SettlementClearancePolicy.blocksEncounter(false, true, 0, 0, 1, 1, 0),
                "raio inválido não bloqueia encontro");

        check(SettlementClearancePolicy.blocksEncounterAt(false, true, 0, 0, 20, 0, 72),
                "ponto de surgimento dentro do raio da cidade bloqueia encontro");
        check(!SettlementClearancePolicy.blocksEncounterAt(false, true, 0, 0, 72, 0, 72),
                "ponto de surgimento no limite da cidade é permitido");
        check(!SettlementClearancePolicy.blocksEncounterAt(false, false, 0, 0, 20, 0, 72),
                "ponto de interesse não bloqueia ponto de surgimento");
        check(!SettlementClearancePolicy.blocksEncounterAt(true, true, 0, 0, 20, 0, 72),
                "assentamento pendente não bloqueia ponto de surgimento");
        check(!SettlementClearancePolicy.blocksEncounterAt(false, true, 0, 0,
                Double.NaN, 0, 72), "coordenada inválida não bloqueia nem contamina o cálculo");
        System.out.println("SettlementClearancePolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
