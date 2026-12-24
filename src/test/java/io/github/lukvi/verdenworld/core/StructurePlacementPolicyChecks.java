package io.github.lukvi.verdenworld.core;

public final class StructurePlacementPolicyChecks {
    private StructurePlacementPolicyChecks() { }

    public static void main(String[] args) {
        check(StructurePlacementPolicy.overlapsReservedArea(false, 0, 0, 220, 256,
                400, -20, 430, 20), "estrutura próxima invade o buffer do assentamento");
        check(!StructurePlacementPolicy.overlapsReservedArea(false, 0, 0, 220, 256,
                477, -20, 500, 20), "estrutura fora do buffer não deve ser bloqueada");
        check(StructurePlacementPolicy.overlapsReservedArea(false, 0, 0, 220, 256,
                476, 0, 500, 20), "limite da área reservada é inclusivo");
        check(!StructurePlacementPolicy.overlapsReservedArea(true, 0, 0, 220, 256,
                0, 0, 20, 20), "localidade pendente não reserva terreno");
        check(!StructurePlacementPolicy.overlapsReservedArea(false, 0, 0, 0, 256,
                0, 0, 20, 20), "ponto sem platô não reserva terreno");
        check(!StructurePlacementPolicy.overlapsReservedArea(false, 0, 0, 220, -1,
                0, 0, 20, 20), "buffer inválido não reserva terreno");

        check(StructurePlacementPolicy.intersectsBounds(0, 0, 0, 10, 10, 10,
                10, 5, 5, 20, 15, 15), "caixas que compartilham um bloco colidem");
        check(!StructurePlacementPolicy.intersectsBounds(0, 0, 0, 10, 10, 10,
                10, 11, 5, 20, 15, 15), "caixas separadas verticalmente não colidem");
        check(!StructurePlacementPolicy.intersectsBounds(0, 0, 0, 10, 10, 10,
                11, 0, 0, 20, 10, 10), "caixas separadas horizontalmente não colidem");

        check(!StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                "a:house", 0, 0, "b:ruin", 0, 0), "ID menor vence de forma estável");
        check(StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                "b:ruin", 0, 0, "a:house", 0, 0), "ID maior cede a prioridade");
        check(!StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                "a:house", 1, 0, "a:house", 2, 0), "origem menor vence no empate de ID");
        check(StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                "a:house", 2, 0, "a:house", 1, 0), "origem maior cede no empate de ID");
        check(!StructurePlacementPolicy.shouldSuppressCurrentForOverlap(
                "a:house", 1, 2, "a:house", 1, 2), "a mesma origem não se suprime");
        System.out.println("StructurePlacementPolicyChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
