package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Expediente, salário e promoções. */
public final class CareerChecks {
    public static void main(String[] args) {
        var points = List.of(new CareerPolicy.Point("Padaria", 1, 64, 1), new CareerPolicy.Point("Forja", 9, 64, 1),
                new CareerPolicy.Point("Livraria", 1, 64, 9), new CareerPolicy.Point("Taverna", 9, 64, 9));
        for (CareerPolicy.Career career : CareerPolicy.Career.values())
            for (int rank = 0; rank < 3; rank++)
                for (long seed = 0; seed < 60; seed++) {
                    var shift = CareerPolicy.shift(career, rank, seed, points);
                    check(shift.size() == 2 + rank, "tamanho do expediente");
                    check(rank > 0 || shift.stream().noneMatch(CareerPolicy.Task::urgent), "aprendiz sem pressa");
                    check(shift.stream().allMatch(t -> t.amount() > 0), "tarefa com quantidade");
                    check(shift.stream().filter(t -> t.kind() == CareerPolicy.Kind.VISIT)
                            .map(CareerPolicy.Task::target).distinct().count()
                            == shift.stream().filter(t -> t.kind() == CareerPolicy.Kind.VISIT).count(),
                            "não visita o mesmo lugar duas vezes");
                    check(CareerPolicy.shift(career, rank, seed, points).equals(shift), "o dia não muda ao reler");
                }
        check(!CareerPolicy.shift(CareerPolicy.Career.MENSAGEIRO, 0, 1, List.of()).isEmpty(), "cidade sem balcão");
        check(CareerPolicy.rank(0) == 0 && CareerPolicy.rank(3) == 1 && CareerPolicy.rank(9) == 2, "postos");
        check(CareerPolicy.toNextRank(4) == 5 && CareerPolicy.toNextRank(20) == 0, "o que falta");
        var career = CareerPolicy.Career.GUARDA;
        check(CareerPolicy.pay(career, 2, 0, false) > CareerPolicy.pay(career, 0, 0, false), "posto paga mais");
        check(CareerPolicy.pay(career, 0, 9, false) == CareerPolicy.pay(career, 0, 5, false), "sequência tem teto");
        check(CareerPolicy.pay(career, 0, 0, true) > CareerPolicy.pay(career, 0, 0, false), "pressa paga");
        System.out.println("CareerChecks: ok");
    }

    private static void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what);
    }
}
