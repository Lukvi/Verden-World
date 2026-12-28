package io.github.lukvi.verdenworld.core;

/** Aves e borboletas do ar livre: variantes e quando cada grupo aparece. */
public final class WildLife {
    public enum Kind { SONGBIRD, GULL, BUTTERFLY }

    public enum Variant {
        SABIA("sabia", Kind.SONGBIRD), AZULAO("azulao", Kind.SONGBIRD), CANARIO("canario", Kind.SONGBIRD),
        GAIVOTA("gaivota", Kind.GULL), BORBOLETA_DOURADA("borboleta_dourada", Kind.BUTTERFLY),
        BORBOLETA_AZUL("borboleta_azul", Kind.BUTTERFLY), BORBOLETA_IPE("borboleta_ipe", Kind.BUTTERFLY);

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
        };
    }

    /** De dia e sem chuva; as gaivotas continuam sob chuva. */
    public static boolean active(Kind kind, long timeOfDay, boolean raining) {
        long time = Math.floorMod(timeOfDay, 24000L);
        boolean day = time < 12500L || time > 23200L;
        return day && (kind == Kind.GULL || !raining);
    }
}
