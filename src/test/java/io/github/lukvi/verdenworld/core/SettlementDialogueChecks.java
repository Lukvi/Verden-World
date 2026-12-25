package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.UUID;

/** Falas e encargos: cobertura das localidades e determinismo. */
public final class SettlementDialogueChecks {
    private static final List<String> BOOK_SETTLEMENTS = List.of("jord", "flerin", "nagdaar", "veroogh",
            "montainezz", "geerd", "villaes", "hejury", "okse", "verfaeg", "rodi", "hjam", "hyjnottir");

    public static void main(String[] args) throws Exception {
        VerdenTerrain terrain = VerdenTerrain.loadFromClasspath();
        for (String id : BOOK_SETTLEMENTS) {
            check(terrain.byId.containsKey(id), "localidade inexistente no mapa: " + id);
            check(SettlementLore.hasBookLore(id), "sem falas próprias: " + id);
            var lore = SettlementLore.of(id);
            check(lore.about().size() >= 3, "poucas respostas sobre " + id);
            for (String line : lore.day()) check(line.length() <= 60, "fala longa demais: " + line);
            for (String line : lore.night()) check(line.length() <= 60, "fala longa demais: " + line);
        }
        UUID resident = new UUID(7, 11);
        for (String id : BOOK_SETTLEMENTS) {
            check(ErrandPolicy.offer(id, resident, 3).equals(ErrandPolicy.offer(id, resident, 3)),
                    "encargo deve ser estável no dia");
            for (var errand : ErrandPolicy.options(id)) {
                check(errand.amount() > 0 && errand.amount() <= 64 && errand.monters() > 0, "encargo inválido em " + id);
            }
        }
        check(SettlementLore.about("flerin", -1) != null && SettlementLore.about(null, 99) != null, "índice seguro");
        check(!ErrandPolicy.options(null).isEmpty(), "encargo genérico ausente");
        System.out.println("SettlementDialogueChecks: " + BOOK_SETTLEMENTS.size() + " localidades com falas e encargos.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
