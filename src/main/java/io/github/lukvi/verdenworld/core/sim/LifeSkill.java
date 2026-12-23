package io.github.lukvi.verdenworld.core.sim;

/** Habilidades cotidianas. Os nomes são mecânicos; não definem profissões nem posição social. */
public enum LifeSkill {
    FARMING("Agricultura"),
    COOKING("Culinária"),
    FISHING("Pesca"),
    GATHERING("Coleta");

    private final String displayName;
    LifeSkill(String displayName) { this.displayName = displayName; }
    public String displayName() { return displayName; }
}
