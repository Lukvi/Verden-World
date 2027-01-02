package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Os ofícios: vagas, expediente do dia, salário e promoções. */
public final class CareerPolicy {
    private CareerPolicy() { }

    public enum Career {
        MENSAGEIRO("Mensageiro", "Levar recados de balcão em balcão.", 8, 0xFF8FC8E8),
        COZINHEIRO("Cozinheiro", "Abastecer a cozinha e entregar marmitas.", 12, 0xFFE8B45C),
        FERREIRO("Ajudante de ferreiro", "Trazer material para a forja.", 14, 0xFFC9A98F),
        CACADOR("Caçador", "Limpar os arredores e trazer o que sobrar.", 14, 0xFF9CC98A),
        GUARDA("Guarda", "Fazer a ronda e encarar o que aparecer.", 12, 0xFFB9B4E8);

        public final String title, pitch;
        public final int wage, color;

        Career(String title, String pitch, int wage, int color) {
            this.title = title;
            this.pitch = pitch;
            this.wage = wage;
            this.color = color;
        }
    }

    public static Career career(String name) {
        for (Career career : Career.values()) if (career.name().equals(name)) return career;
        return null;
    }

    private static final String[] RANKS = {"Aprendiz", "Oficial", "Mestre"};
    /** Expedientes pagos para chegar a cada posto. */
    private static final int[] NEEDED = {0, 3, 9};

    public static int rank(int shifts) {
        int rank = 0;
        while (rank + 1 < NEEDED.length && shifts >= NEEDED[rank + 1]) rank++;
        return rank;
    }

    public static String rankName(int rank) {
        return RANKS[Math.max(0, Math.min(RANKS.length - 1, rank))];
    }

    /** Quantos expedientes faltam para subir; zero no último posto. */
    public static int toNextRank(int shifts) {
        int rank = rank(shifts);
        return rank + 1 < NEEDED.length ? NEEDED[rank + 1] - shifts : 0;
    }

    /**
     * @param streak dias seguidos já pagos antes deste; cada um vale 10%, até 50%
     * @param quick  o chamado urgente foi atendido a tempo
     */
    public static int pay(Career career, int rank, int streak, boolean quick) {
        double pay = career.wage * (rank == 0 ? 1.0 : rank == 1 ? 1.5 : 2.25);
        pay *= 1.0 + 0.1 * Math.max(0, Math.min(5, streak));
        if (quick) pay *= 1.5;
        return (int) Math.round(pay);
    }

    public enum Kind { VISIT, BRING, HUNT }

    /** Um lugar da cidade aonde o expediente pode mandar. */
    public record Point(String name, int x, int y, int z) { }

    /**
     * @param target item pedido, presa ou nome do lugar
     * @param urgent tem prazo e vale um extra
     */
    public record Task(Kind kind, String target, int amount, int x, int y, int z, boolean urgent) { }

    public static final long URGENT_TICKS = 20L * 90;
    private static final String[][] FOODS = {{"minecraft:bread", "3"}, {"minecraft:apple", "3"},
            {"minecraft:baked_potato", "4"}, {"minecraft:cooked_beef", "3"}, {"minecraft:cooked_cod", "3"}};
    private static final String[][] FORGE = {{"minecraft:cobblestone", "16"}, {"minecraft:coal", "8"},
            {"minecraft:raw_iron", "4"}, {"minecraft:iron_ingot", "3"}, {"minecraft:copper_ingot", "5"}};
    private static final String[][] SPOILS = {{"minecraft:rotten_flesh", "3"}, {"minecraft:bone", "3"},
            {"minecraft:string", "3"}, {"minecraft:leather", "2"}};
    public static final String ZOMBIE = "zumbis", SKELETON = "esqueletos", SPIDER = "aranhas", MONSTER = "monstros";

    /** O expediente do dia: duas tarefas para o aprendiz, uma a mais a cada posto. */
    public static List<Task> shift(Career career, int rank, long seed, List<Point> points) {
        Random random = new Random(seed * 0x9E3779B97F4A7C15L + career.ordinal());
        List<Point> route = new ArrayList<>(points);
        java.util.Collections.shuffle(route, random);
        List<Task> tasks = new ArrayList<>();
        int count = 2 + rank;
        for (int i = 0; i < count; i++) {
            boolean last = i == count - 1;
            Kind kind = switch (career) {
                case MENSAGEIRO -> Kind.VISIT;
                case COZINHEIRO, FERREIRO -> last ? Kind.VISIT : Kind.BRING;
                case CACADOR -> i % 2 == 0 ? Kind.HUNT : Kind.BRING;
                case GUARDA -> last ? Kind.HUNT : Kind.VISIT;
            };
            if (kind == Kind.VISIT && route.isEmpty()) kind = Kind.HUNT;
            if (kind == Kind.VISIT) {
                Point point = route.remove(0);
                tasks.add(new Task(kind, point.name(), 1, point.x(), point.y(), point.z(), false));
            } else if (kind == Kind.BRING) {
                String[][] pool = career == Career.FERREIRO ? FORGE : career == Career.CACADOR ? SPOILS : FOODS;
                String[] pick = pool[(random.nextInt(pool.length) + i) % pool.length];
                tasks.add(new Task(kind, pick[0], Integer.parseInt(pick[1]) + rank, 0, 0, 0, false));
            } else {
                String[] prey = {ZOMBIE, SKELETON, SPIDER, MONSTER};
                String pick = career == Career.GUARDA ? MONSTER : prey[random.nextInt(prey.length)];
                tasks.add(new Task(kind, pick, 2 + rank + (pick.equals(MONSTER) ? 1 : 0), 0, 0, 0, false));
            }
        }
        // De vez em quando, quem já não é aprendiz recebe um chamado com pressa.
        if (rank > 0 && random.nextInt(3) == 0)
            for (int i = 0; i < tasks.size(); i++) {
                Task task = tasks.get(i);
                if (task.kind() != Kind.VISIT) continue;
                tasks.set(i, new Task(task.kind(), task.target(), 1, task.x(), task.y(), task.z(), true));
                break;
            }
        return tasks;
    }
}
