package io.github.lukvi.verdenworld.core;

/**
 * Separa a origem de uma habilidade: classe/subclasse concede capacidades inatas;
 * o grimório registra somente aquisições independentes.
 */
public final class AbilityOwnershipPolicy {
    public enum Origin { CLASS_INNATE, GRIMOIRE_PURCHASED }

    private AbilityOwnershipPolicy() { }

    public static boolean canLearn(Origin origin) {
        return origin == Origin.GRIMOIRE_PURCHASED;
    }

    public static boolean canUse(Origin origin, boolean purchased, boolean matchingClassPath) {
        if (origin == null) return false;
        return switch (origin) {
            case CLASS_INNATE -> matchingClassPath;
            case GRIMOIRE_PURCHASED -> purchased;
        };
    }
}
