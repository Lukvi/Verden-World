package io.github.lukvi.verdenworld.core;

/** As marcas que o Marcador grava. Os bônus são adaptação de gameplay. */
public final class MarkPolicy {
    public static final int PRICE = 4;

    public enum Mark {
        VIGOR("vigor", 4.0D), PASSO("passo", 0.12D), GUARDA("guarda", 4.0D), FORCA("forca", 2.0D);

        public final String id;
        public final double amount;

        Mark(String id, double amount) {
            this.id = id;
            this.amount = amount;
        }
    }

    private MarkPolicy() { }

    /** A marca com esse identificador, ou null. */
    public static Mark byId(String id) {
        for (Mark mark : Mark.values()) if (mark.id.equals(id)) return mark;
        return null;
    }
}
