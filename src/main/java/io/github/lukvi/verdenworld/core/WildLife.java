package io.github.lukvi.verdenworld.core;

/** Aves e borboletas do ar livre: variantes e quando cada grupo aparece. */
public final class WildLife {
    public enum Kind { SONGBIRD, GULL, BUTTERFLY, FROG, FISH }

    public enum Variant {
        SABIA("sabia", Kind.SONGBIRD), AZULAO("azulao", Kind.SONGBIRD), CANARIO("canario", Kind.SONGBIRD),
        GAIVOTA("gaivota", Kind.GULL), BORBOLETA_DOURADA("borboleta_dourada", Kind.BUTTERFLY),
        BORBOLETA_AZUL("borboleta_azul", Kind.BUTTERFLY), BORBOLETA_IPE("borboleta_ipe", Kind.BUTTERFLY),
        SAPO_VERDE("sapo_verde", Kind.FROG), SAPO_DO_BREJO("sapo_do_brejo", Kind.FROG),
        PERERECA_AZUL("perereca_azul", Kind.FROG), PEIXE_DOURADO("peixe_dourado", Kind.FISH),
        TRUTA_PRATEADA("truta_prateada", Kind.FISH), PEIXE_RUBRO("peixe_rubro", Kind.FISH);

        public final String id;
        public final Kind kind;

        Variant(String id, Kind kind) {
            this.id = id;
            this.kind = kind;
        }

        public static Variant byIndex(int index) {
            return values()[Math.floorMod(index, values().length)];
        }
    }

    private WildLife() { }

    /** Máximo de cada grupo perto de um jogador, para não pesar. */
    public static int cap(Kind kind) {
        return switch (kind) {
            case SONGBIRD -> 7;
            case GULL -> 4;
            case BUTTERFLY -> 6;
            case FROG -> 5;
            case FISH -> 5;
        };
    }

    /** Peixes sempre; sapos à noite ou na chuva; os do ar de dia, e só a gaivota voa sob chuva. */
    public static boolean active(Kind kind, long timeOfDay, boolean raining) {
        long time = Math.floorMod(timeOfDay, 24000L);
        boolean day = time < 12500L || time > 23200L;
        return switch (kind) {
            case FISH -> true;
            case FROG -> !day || raining;
            case GULL -> day;
            case SONGBIRD, BUTTERFLY -> day && !raining;
        };
    }
}
