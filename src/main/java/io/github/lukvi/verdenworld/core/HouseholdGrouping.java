package io.github.lukvi.verdenworld.core;

/** Distribui habitantes em lares de três ou quatro pessoas, sem perder moradores. */
public final class HouseholdGrouping {
    public record Assignment(int householdIndex, int memberIndex, int householdSize) { }
    private HouseholdGrouping() { }

    public static Assignment assignment(int population, int households, int personIndex) {
        if (population <= 0 || households <= 0 || personIndex < 0 || personIndex >= population)
            throw new IllegalArgumentException("Índices de população/domícilio inválidos");
        if (households > population) throw new IllegalArgumentException("Mais casas que moradores");
        int base = population / households;
        int remainder = population % households;
        int largerHouseholds = remainder;
        int largerSpan = largerHouseholds * (base + 1);
        if (personIndex < largerSpan) {
            int house = personIndex / (base + 1);
            int member = personIndex % (base + 1);
            return new Assignment(house, member, base + 1);
        }
        int offset = personIndex - largerSpan;
        int house = largerHouseholds + offset / base;
        int member = offset % base;
        return new Assignment(house, member, base);
    }
}
