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
        check(RegionalReputationPolicy.salePrice(5, 0) == 4, "venda mantém a margem base do comerciante");
        check(RegionalReputationPolicy.salePrice(5, 25) == 5, "reputação melhora o pagamento de venda");
        check(RegionalReputationPolicy.salePrice(5, 100) == 8, "bônus de venda respeita o limite de reputação");
        check(RegionalReputationPolicy.salePrice(1, 0) == 1, "venda nunca paga valor negativo ou zero");
        check(RegionalReputationPolicy.salePrice(5, -50) == 4, "reputação inválida não aumenta pagamento");
        System.out.println("RegionalReputationPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
