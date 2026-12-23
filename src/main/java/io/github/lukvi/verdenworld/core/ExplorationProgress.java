package io.github.lukvi.verdenworld.core;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Registro imutável de áreas já visitadas.
 * Uma descoberta cobre uma célula de 64x64 blocos (quatro chunks por lado),
 * para incentivar viagens reais sem premiar cada pequeno passo.
 */
public final class ExplorationProgress {
    public static final int CELL_SIZE = 64;
    /** Limite por jogador para impedir que viagens muito longas inflem indefinidamente o save. */
    public static final int MAX_VISITED_CELLS = 65_536;
    private static final ExplorationProgress EMPTY = new ExplorationProgress(Set.of());
    private final Set<Long> visitedCells;

    private ExplorationProgress(Set<Long> cells) {
        this.visitedCells = Collections.unmodifiableSet(new HashSet<>(cells));
    }

    public static ExplorationProgress empty() {
        return EMPTY;
    }

    public static ExplorationProgress fromVisitedCells(long[] cells) {
        if (cells == null || cells.length == 0) return EMPTY;
        Set<Long> values = new HashSet<>();
        // NBT pode estar corrompido ou ter sido editado externamente: limitar e
        // ordenar a recuperação torna o tamanho do save previsível e determinístico.
        long[] ordered = cells.clone();
        java.util.Arrays.sort(ordered);
        for (long cell : ordered) {
            values.add(cell);
            if (values.size() >= MAX_VISITED_CELLS) break;
        }
        return values.isEmpty() ? EMPTY : new ExplorationProgress(values);
    }

    public boolean hasVisited(int blockX, int blockZ) {
        return visitedCells.contains(cellKey(blockX, blockZ));
    }

    /** Retorna o mesmo objeto se a área já foi descoberta. */
    public ExplorationProgress discovering(int blockX, int blockZ) {
        long key = cellKey(blockX, blockZ);
        if (visitedCells.contains(key) || visitedCells.size() >= MAX_VISITED_CELLS) return this;
        Set<Long> next = new HashSet<>(visitedCells);
        next.add(key);
        return new ExplorationProgress(next);
    }

    public int discoveredAreas() {
        return visitedCells.size();
    }

    public long[] toLongArray() {
        long[] result = new long[visitedCells.size()];
        int index = 0;
        for (long value : visitedCells) result[index++] = value;
        return result;
    }

    private static long cellKey(int blockX, int blockZ) {
        int cellX = Math.floorDiv(blockX, CELL_SIZE);
        int cellZ = Math.floorDiv(blockZ, CELL_SIZE);
        return ((long) cellX << 32) | (cellZ & 0xffffffffL);
    }
}
