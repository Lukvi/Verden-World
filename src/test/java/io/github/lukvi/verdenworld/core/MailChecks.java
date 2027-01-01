package io.github.lukvi.verdenworld.core;

/** As cartas cabem numa página e o presente é modesto. */
public final class MailChecks {
    public static void main(String[] args) {
        for (MailPolicy.Kind kind : MailPolicy.Kind.values())
            for (int seed = 0; seed < 42; seed++) {
                String body = MailPolicy.body(kind, "Estalagem do Viajante", "Porto de Jord",
                        "Especiarias do Deserto", "Testador", seed);
                check(body.contains("Testador") && body.length() <= 256, "carta longa: " + body.length() + " " + body);
                var gift = MailPolicy.gift(kind, seed);
                check(gift.count() >= 1 && gift.count() <= 10, "presente");
            }
        check(MailPolicy.onDuty(720) && !MailPolicy.onDuty(0) && !MailPolicy.onDuty(19 * 60), "horário");
        System.out.println("MailChecks: ok");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
