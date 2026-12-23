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
}
