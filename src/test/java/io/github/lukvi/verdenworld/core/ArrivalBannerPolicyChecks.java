package io.github.lukvi.verdenworld.core;

public final class ArrivalBannerPolicyChecks {
    public static void main(String[] args) {
        check(ArrivalBannerPolicy.opacity(0) == 0F, "começa invisível");
        check(ArrivalBannerPolicy.opacity(ArrivalBannerPolicy.FADE_IN_TICKS) == 1F, "fica opaco");
        check(ArrivalBannerPolicy.opacity(ArrivalBannerPolicy.TOTAL_TICKS) == 0F, "some no fim");
        check(ArrivalBannerPolicy.skyProgress(6, 0) == 0F, "sol nasce às 6h");
        check(ArrivalBannerPolicy.skyProgress(12, 0) == 0.5F, "meio-dia no alto");
        check(ArrivalBannerPolicy.skyProgress(0, 0) == 0.5F, "meia-noite no alto");
        check(ArrivalBannerPolicy.isNight(18) && !ArrivalBannerPolicy.isNight(6), "limites da noite");
        check(!ArrivalBannerPolicy.stillInside(null, 0, 0), "sem local");
        check(ArrivalBannerPolicy.kindLabel("deserto").equals("Deserto"), "tipo do deserto");
        check(ArrivalBannerPolicy.line("Flerin", true, 12).equals(ArrivalBannerPolicy.mood(true, 12)), "frase padrão");
        System.out.println("ArrivalBannerPolicyChecks: OK");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
