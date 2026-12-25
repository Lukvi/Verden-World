package io.github.lukvi.verdenworld.core.sim;

/** Ofícios do catálogo VerdenSite. Progresso é independente das trilhas de atividade. */
public enum Profession {
    LUMBERJACK("lenhador", "Lenhador"),
    HUNTER("cacador", "Caçador"),
    HERBALIST("herborista", "Herborista"),
    MINER("minerador", "Minerador"),
    FISHERMAN("pescador", "Pescador"),
    BLACKSMITH("ferreiro", "Ferreiro"),
    COOK("cozinheiro", "Cozinheiro"),
    SCRIBE("escriba", "Escriba"),
    JEWELER("joalheiro", "Joalheiro"),
    ALCHEMIST("alquimista", "Alquimista");

    private final String id;
    private final String displayName;
    Profession(String id, String displayName) { this.id = id; this.displayName = displayName; }
    public String id() { return id; }
    public String displayName() { return displayName; }
}
