package io.github.lukvi.verdenworld.core;

import java.util.List;

/**
 * Validação pura de capacidade de armazenamento para produção em oficinas.
 * Mantém a decisão testável sem depender das classes de inventário do Minecraft.
 */
public final class WorkshopStoragePolicy {
    private WorkshopStoragePolicy() { }

    public static boolean canProduce(int availableInput, int freeOutputCapacity,
                                     int requiredInput, int requiredOutput) {
        return availableInput >= requiredInput && freeOutputCapacity >= requiredOutput
                && requiredInput > 0 && requiredOutput > 0;
    }

    /** Valida uma receita com vários ingredientes no mesmo depósito. */
    public static boolean canProduce(List<Integer> availableInputs, int freeOutputCapacity,
                                     List<Integer> requiredInputs, int requiredOutput) {
        if (availableInputs == null || requiredInputs == null
                || availableInputs.size() != requiredInputs.size()
                || freeOutputCapacity < requiredOutput || requiredOutput <= 0) return false;
        for (int i = 0; i < requiredInputs.size(); i++) {
            Integer available = availableInputs.get(i);
            Integer required = requiredInputs.get(i);
            if (available == null || required == null || required <= 0 || available < required) {
                return false;
            }
        }
        return true;
    }

    /**
     * Dá preferência ao depósito de consignação apenas quando a coleta do
     * mercado realmente o alcança; armazenamento comum continua elegível.
     */
    public static boolean shouldPreferConsignmentStorage(boolean candidateMarked,
                                                         boolean candidateConnectedToMarket,
                                                         boolean selectedIsMarketConsignment) {
        return candidateMarked && candidateConnectedToMarket && !selectedIsMarketConsignment;
    }
}
