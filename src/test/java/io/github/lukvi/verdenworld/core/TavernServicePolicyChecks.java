package io.github.lukvi.verdenworld.core;

public final class TavernServicePolicyChecks {
    private TavernServicePolicyChecks() { }

    public static void main(String[] args) {
        check(TavernServicePolicy.TRAVEL_STEW_PRICE == 4, "refeição tem preço positivo e definido");
        check(TavernServicePolicy.isTavernHost("villaes_tavern_host"), "Lina pode atender pedidos");
        check(!TavernServicePolicy.isTavernHost("market_vendor"), "mercadores comuns não usam balcão da taverna");
        check(!TavernServicePolicy.isTavernHost(null), "perfil ausente não é estalajadeiro");
        check(TavernServicePolicy.shouldHandleOrder("villaes_tavern_host", 1, false),
                "moeda no inventário direciona a interação para o pedido");
        check(!TavernServicePolicy.shouldHandleOrder("villaes_tavern_host", 0, false),
                "sem Mønters a interação continua sendo conversa");
        check(TavernServicePolicy.shouldHandleOrder("villaes_tavern_host", 0, true),
                "modo criativo pode pedir refeição sem moeda");
        check(!TavernServicePolicy.shouldHandleOrder("local", 10, false),
                "moedas não ativam pedido em residentes comuns");
        check(TavernServicePolicy.shouldHandleOrder("villaes_tavern_host", 0, false, true),
                "pedido explícito mostra o cardápio mesmo sem saldo");
        check(!TavernServicePolicy.shouldHandleOrder("villaes_tavern_host", 10, false, false),
                "carregar moedas não intercepta uma conversa comum");
        check(!TavernServicePolicy.shouldHandleOrder("local", 10, false, true),
                "pedido explícito não ativa atendimento em residentes comuns");
        check(!TavernServicePolicy.canAffordMeal(3, false), "três Mønters não pagam a refeição");
        check(TavernServicePolicy.canAffordMeal(4, false), "preço exato paga a refeição");
        check(TavernServicePolicy.canAffordMeal(9, false), "saldo maior paga a refeição");
        check(TavernServicePolicy.canAffordMeal(0, true), "modo criativo não exige saldo");
        check(!TavernServicePolicy.canAffordMeal(-1, false), "saldo negativo não paga a refeição");
        System.out.println("TavernServicePolicyChecks: OK (16 checks)");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
