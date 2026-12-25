package io.github.lukvi.verdenworld.core;

/** Verifica células de descoberta, coordenadas negativas e visitas repetidas. */
public final class ExplorationProgressChecks {
    public static void main(String[] args) {
        ExplorationProgress empty = ExplorationProgress.empty();
        ExplorationProgress first = empty.discovering(12, 12);
        check(first != empty, "primeira visita cria novo progresso");
        check(first.discoveredAreas() == 1, "primeira visita conta uma área");
        check(first.hasVisited(63, 63), "pontos da mesma célula compartilham descoberta");
        check(first.discovering(63, 63) == first, "revisitar a mesma célula não cria nova descoberta");
        ExplorationProgress negative = first.discovering(-1, -1);
        check(negative.discoveredAreas() == 2, "coordenadas negativas usam divisão por piso");
        check(negative.hasVisited(-64, -64), "limite negativo da célula é consistente");
        ExplorationProgress restored = ExplorationProgress.fromVisitedCells(negative.toLongArray());
        check(restored.discoveredAreas() == 2, "células persistidas podem ser restauradas");
        check(restored.hasVisited(12, 12) && restored.hasVisited(-1, -1),
                "serialização mantém todas as áreas");

        long[] oversized = new long[ExplorationProgress.MAX_VISITED_CELLS + 128];
        for (int i = 0; i < oversized.length; i++) oversized[i] = i;
        ExplorationProgress boundedRestore = ExplorationProgress.fromVisitedCells(oversized);
        check(boundedRestore.discoveredAreas() == ExplorationProgress.MAX_VISITED_CELLS,
                "recuperação limita dados excessivos ou corrompidos");
        ExplorationProgress full = boundedRestore.discovering(1_000_000, 1_000_000);
        check(full == boundedRestore, "limite impede crescimento adicional do save");
        check(boundedRestore.discovering(0, 0) == boundedRestore,
                "revisitas continuam sem alocar um novo estado no limite");
        check(ExplorationProgress.fromVisitedCells(null) == ExplorationProgress.empty(),
                "dados ausentes recuperam estado vazio");
        System.out.println("ExplorationProgressChecks: OK");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
