package io.github.lukvi.verdenworld.core;

/** Regras da venda direta de refeição pela responsável da taverna de Villaes.
 * Preço e interação são adaptações de gameplay, não preços ou costumes canônicos.
 */
public final class TavernServicePolicy {
    public static final int TRAVEL_STEW_PRICE = 4;

    private TavernServicePolicy() { }

    public static boolean isTavernHost(String profileId) {
        return "villaes_tavern_host".equals(profileId);
    }

    public static boolean canAffordMeal(int availableMonters, boolean creativeMode) {
        return creativeMode || availableMonters >= TRAVEL_STEW_PRICE;
    }

    /**
     * Pedido exige intenção explícita: agachar e interagir com Lina.
     * Carregar moedas não deve interceptar uma conversa comum.
     */
    public static boolean shouldHandleOrder(String profileId, int availableMonters,
                                             boolean creativeMode, boolean explicitOrder) {
        return isTavernHost(profileId) && explicitOrder;
    }

    /** Compatibilidade com verificações antigas do fluxo automático por saldo. */
    public static boolean shouldHandleOrder(String profileId, int availableMonters, boolean creativeMode) {
        return isTavernHost(profileId) && (availableMonters > 0 || creativeMode);
    }
}
