package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;

/** Povo de cada morador comum, estável por indivíduo. Personagens com nome não mudam. */
enum ResidentPeople {
    HUMAN(1.0F, 1.0F), ELF(0.96F, 1.06F), DWARF(1.08F, 0.76F), TAUREN(1.18F, 1.16F), PANDAREN(1.14F, 1.02F);

    final float width, height;

    ResidentPeople(float width, float height) {
        this.width = width;
        this.height = height;
    }

    static ResidentPeople of(VerdenResidentEntity entity) {
        String look = VerdenResidentRenderer.lookOf(entity);
        if (!look.startsWith("local") && !look.equals("traveler") && !look.equals("market_vendor")) return HUMAN;
        return switch (Math.floorMod(entity.getUuid().hashCode() / 5, 10)) {
            case 0 -> ELF;
            case 1 -> DWARF;
            case 2 -> TAUREN;
            case 3 -> PANDAREN;
            default -> HUMAN;
        };
    }
}
