package io.github.lukvi.verdenworld.core;

public final class RegionalReputationPolicyChecks {
    private RegionalReputationPolicyChecks() { }

    public static void main(String[] args) {
        check(RegionalReputationPolicy.increase(0, 5) == 5, "pedido concluído concede reputação");
        check(RegionalReputationPolicy.increase(98, 5) == 100, "reputação tem limite superior");
        check(RegionalReputationPolicy.increase(-10, 5) == 5, "reputação inválida é normalizada");
        check(RegionalReputationPolicy.increase(30, 0) == 30, "ganho nulo não altera reputação");
        check(RegionalReputationPolicy.increase(30, -5) == 30, "ganho negativo não reduz reputação");
        check(RegionalReputationPolicy.discount(0) == 0, "sem reputação não há desconto");
        check(RegionalReputationPolicy.discount(24) == 0, "desconto não antecipa o primeiro marco");
        check(RegionalReputationPolicy.discount(25) == 1, "25 pontos concedem um Mønter de desconto");
        check(RegionalReputationPolicy.discount(100) == 4, "desconto é limitado a quatro Mønters");
        check(RegionalReputationPolicy.purchasePrice(5, 25) == 4, "desconto reduz preço de compra");
        check(RegionalReputationPolicy.purchasePrice(1, 100) == 1, "preço nunca chega a zero");
        check(RegionalReputationPolicy.purchasePrice(5, -50) == 5, "reputação negativa não concede bônus");
        check(RegionalReputationPolicy.salePrice(5, 0) == 2, "oferta base de venda preserva margem do comerciante");
        check(RegionalReputationPolicy.salePrice(5, 25) == 3, "reputação melhora o pagamento de venda");
        check(RegionalReputationPolicy.salePrice(5, 50) == 3, "oferta de venda respeita o preço de compra já descontado");
        check(RegionalReputationPolicy.salePrice(5, 100) == 1, "venda nunca supera o preço de compra com reputação máxima");
        check(RegionalReputationPolicy.salePrice(1, 0) == 1, "venda nunca paga valor negativo ou zero");
        check(RegionalReputationPolicy.salePrice(5, -50) == 2, "reputação inválida não aumenta pagamento");
        check(RegionalReputationPolicy.salePrice(3, 25, 1) == 1,
                "revenda não supera o custo de aquisição após alta do estoque");
        check(RegionalReputationPolicy.salePrice(3, 25, 2) == 2,
                "revenda respeita o custo efetivamente pago com desconto");
        check(RegionalReputationPolicy.salePrice(1, 25, 2) == 1,
                "queda do preço de mercado também reduz a oferta de revenda");
        check(RegionalReputationPolicy.salePrice(3, 25, 0) == 2,
                "itens sem custo de aquisição usam a oferta normal");

        for (int reputation = -100; reputation <= 200; reputation++) {
            int buy = RegionalReputationPolicy.purchasePrice(12, reputation);
            int sell = RegionalReputationPolicy.salePrice(12, reputation);
            check(sell <= buy, "vender nunca rende mais que comprar no mesmo nível de reputação");
        }
        System.out.println("RegionalReputationPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
