package io.github.lukvi.verdenworld.core;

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
