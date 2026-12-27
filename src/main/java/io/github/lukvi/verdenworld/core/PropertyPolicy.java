package io.github.lukvi.verdenworld.core;

/** Preços e regras das casas e lotes à venda. */
public final class PropertyPolicy {
    public enum Kind {
        LOT("Lote", 30), SMALL_HOUSE("Casa pequena", 50), BIG_HOUSE("Casa grande", 90), MANOR("Casarão", 200);

        public final String title;
        public final int basePrice;

        Kind(String title, int basePrice) {
            this.title = title;
            this.basePrice = basePrice;
        }
    }

    /** Até esta área construída (em blocos) a casa é pequena. */
    public static final int SMALL_AREA = 49;

    private PropertyPolicy() { }

    public static Kind houseKind(int width, int depth, int floors, boolean noble) {
        if (noble) return Kind.MANOR;
        return width * depth <= SMALL_AREA && floors <= 2 ? Kind.SMALL_HOUSE : Kind.BIG_HOUSE;
    }

    /** Capitais custam o dobro; boa fama na região dá desconto. */
    public static int price(Kind kind, boolean capital, int reputation) {
        return RegionalReputationPolicy.purchasePrice(kind.basePrice * (capital ? 2 : 1), reputation);
    }

    /** Ponto cardeal de um deslocamento (x cresce para leste, z para o sul). */
    public static String direction(int dx, int dz) {
        String[] names = {"a leste", "a sudeste", "ao sul", "a sudoeste", "a oeste", "a noroeste", "ao norte", "a nordeste"};
        int sector = (int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4));
        return names[Math.floorMod(sector, 8)];
    }
}
