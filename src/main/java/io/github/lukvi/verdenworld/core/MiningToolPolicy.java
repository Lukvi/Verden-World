package io.github.lukvi.verdenworld.core;

/** Regras de XP da mineração; a ferramenta considerada é a que realmente executa a quebra. */
public final class MiningToolPolicy {
    private MiningToolPolicy() { }

    public static boolean awardsMiningExperience(boolean pickaxeMineable, boolean mainHandPickaxe) {
        return pickaxeMineable && mainHandPickaxe;
    }
}
