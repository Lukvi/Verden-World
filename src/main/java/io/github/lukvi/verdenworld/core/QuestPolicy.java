package io.github.lukvi.verdenworld.core;

import java.util.List;
import java.util.UUID;

/** Os três tipos de encargo: buscar, caçar e entregar. Regras e textos de jogo, não dos livros. */
public final class QuestPolicy {
    public static final int MAX_ACTIVE = 3;
    public static final String FETCH = "buscar", HUNT = "cacar", DELIVERY = "entregar";

    public record Quest(String kind, String itemId, String target, int amount, int monters,
                        int experience, String request) { }

    /** Um povoado para onde se pode mandar uma entrega. */
    public record Destination(String id, String name, double distance) { }

    private record Prey(String id, String name, int amount, int monters, String request) { }

    private static final List<Prey> PREY = List.of(
            new Prey("minecraft:zombie", "mortos-vivos", 5, 10, "Os mortos andam rondando de noite. Acabe com cinco deles."),
            new Prey("minecraft:spider", "aranhas", 4, 9, "As aranhas tomaram o celeiro. Dê um fim em quatro."),
            new Prey("minecraft:skeleton", "esqueletos", 4, 11, "Flechas vêm do escuro. Derrube quatro esqueletos."),
            new Prey("verden_world:bandit", "bandidos", 3, 16, "Bandidos atacam quem viaja. Três a menos já ajuda."),
            new Prey("verden_world:dire_wolf", "lobos ferozes", 3, 14, "Uma alcateia está matando o gado. Abata três lobos."));

    private QuestPolicy() { }

    /** Mesmo morador, mesmo dia: mesmo encargo. */
    public static Quest offer(String settlementId, UUID resident, long day, List<Destination> destinations) {
        // Embaralha os bits para que moradores parecidos não peçam sempre o mesmo tipo.
        long seed = (resident.getMostSignificantBits() * 31L + resident.getLeastSignificantBits() + day * 7L)
                * 0x9E3779B97F4A7C15L >>> 16;
        int kind = (int) Math.floorMod(seed, 3L);
        if (kind == 1) {
            Prey prey = PREY.get((int) Math.floorMod(seed / 3, (long) PREY.size()));
            return new Quest(HUNT, "", prey.id(), prey.amount(), prey.monters(), 20 + prey.monters() * 3,
                    prey.request());
        }
        if (kind == 2 && destinations != null && !destinations.isEmpty()) {
            Destination to = destinations.get((int) Math.floorMod(seed / 3, (long) destinations.size()));
            // Paga a viagem de ida e volta e ainda sobra.
            int monters = 8 + FastTravelPolicy.price(to.distance(), false) * 2;
            return new Quest(DELIVERY, "", to.id(), 1, monters, 20 + monters * 2,
                    "Preciso que uma encomenda chegue a " + to.name() + ". Entregue a qualquer morador de lá.");
        }
        ErrandPolicy.Errand errand = ErrandPolicy.offer(settlementId, resident, day);
        return new Quest(FETCH, errand.itemId(), "", errand.amount(), errand.monters(), errand.experience(),
                errand.request());
    }

    public static String preyName(String target) {
        return PREY.stream().filter(prey -> prey.id().equals(target)).map(Prey::name).findFirst().orElse("criaturas");
    }

    /** Arqueiros e chefes também contam como bandidos. */
    public static boolean countsAsPrey(String target, String killed) {
        return target.equals(killed) || "verden_world:bandit".equals(target) && killed.startsWith("verden_world:bandit");
    }
}
