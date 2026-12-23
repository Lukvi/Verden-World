package io.github.lukvi.verdenworld.core;

/**
 * Reputação regional conquistada ao apoiar comunidades.
 * Limiares e descontos são regras de gameplay, não cânone dos livros.
 */
public final class RegionalReputationPolicy {
    public static final int MAX_REPUTATION = 100;
    public static final int REQUEST_REWARD = 5;
    public static final int DISCOUNT_STEP = 25;

    private RegionalReputationPolicy() { }

    public static int increase(int current, int amount) {
        if (amount <= 0) return clamp(current);
        return (int) Math.min(MAX_REPUTATION, (long) clamp(current) + amount);
    }

    public static int discount(int reputation) {
        return clamp(reputation) / DISCOUNT_STEP;
    }

    public static int purchasePrice(int basePrice, int reputation) {
        if (basePrice <= 0) return 1;
        return Math.max(1, basePrice - discount(reputation));
    }

    /**
     * Comerciantes pagam melhor a quem conquistou confiança local.
     * O desconto de compra e o bônus de venda usam os mesmos marcos,
     * mantendo o benefício limitado e previsível.
     */
    public static int salePrice(int basePrice, int reputation) {
        if (basePrice <= 0) return 1;
        // A reputação melhora a oferta de venda, mas nunca pode permitir
        // comprar e revender o mesmo bem com lucro garantido.
        int purchaseCeiling = purchasePrice(basePrice, reputation);
        int vendorOffer = Math.max(1, basePrice / 2 + discount(reputation));
        return Math.min(purchaseCeiling, vendorOffer);
    }

    /**
     * Limita a revenda de um item comprado ao custo efetivamente pago por ele.
     * O custo viaja no componente do ItemStack, evitando arbitragem quando o
     * preço regional muda após a compra. Itens sem custo registrado usam a oferta normal.
     */
    public static int salePrice(int currentPrice, int reputation, int acquisitionPrice) {
        int offer = salePrice(currentPrice, reputation);
        return acquisitionPrice > 0 ? Math.min(offer, acquisitionPrice) : offer;
    }

    private static int clamp(int reputation) {
        return Math.max(0, Math.min(MAX_REPUTATION, reputation));
    }
}
