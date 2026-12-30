package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Quem mora junto vira família. Nomes e falas originais de gameplay. */
public final class FamilyPolicy {
    public static final int MAX_ADULTS = 4;
    /** Camas a esta distância contam como a mesma casa. */
    public static final int HOUSE_REACH = 6, HOUSE_HEIGHT = 5;

    public enum Role { PARTNER, RELATIVE, CHILD }

    public record Member(String name, Role role) { }

    private static final List<List<String>> EVENING = List.of(
            List.of("Já jantou?", "Estava te esperando."), List.of("Como foi o dia?", "Longo. Melhorou agora."),
            List.of("Trancou a porta?", "Duas vezes."), List.of("A lenha está acabando.", "Amanhã eu busco."));
    private static final List<String> CHILD = List.of(
            "Posso ficar mais um pouco?", "Olha o que eu achei!", "Quando eu crescer, vou ter uma espada.",
            "Não fui eu!");

    private FamilyPolicy() { }

    public static boolean sameHouse(int dx, int dy, int dz) {
        return Math.abs(dx) <= HOUSE_REACH && Math.abs(dz) <= HOUSE_REACH && Math.abs(dy) <= HOUSE_HEIGHT;
    }

    /** Os dois primeiros adultos formam um par na maioria das casas; nas outras são parentes. */
    public static Role role(int adultIndex, int house) {
        return adultIndex < 2 && Math.floorMod(house, 4) != 0 ? Role.PARTNER : Role.RELATIVE;
    }

    public static boolean hasChild(int house) {
        return Math.floorMod(house, 4) != 0 && Math.floorMod(house / 4, 2) == 0;
    }

    /** "Moro com Dagna (meu par) e Brom (a criança da casa)." vista por quem tem {@code self}. */
    public static String household(Role self, List<Member> others) {
        List<String> parts = new ArrayList<>();
        for (Member other : others) {
            String kind = other.role() == Role.CHILD ? "a criança da casa"
                    : self == Role.PARTNER && other.role() == Role.PARTNER ? "meu par" : "da família";
            parts.add(other.name() + " (" + kind + ")");
        }
        if (parts.isEmpty()) return "";
        String last = parts.remove(parts.size() - 1);
        return "Moro com " + (parts.isEmpty() ? last : String.join(", ", parts) + " e " + last) + ".";
    }

    public static String surname(String name) {
        int space = name.indexOf(' ');
        return space < 0 ? "" : name.substring(space + 1);
    }

    public static String first(String name) {
        int space = name.indexOf(' ');
        return space < 0 ? name : name.substring(0, space);
    }

    public static List<String> evening(int seed) {
        return EVENING.get(Math.floorMod(seed, EVENING.size()));
    }

    public static String childLine(int seed) {
        return CHILD.get(Math.floorMod(seed, CHILD.size()));
    }

    /** O que um parente diz sobre o que você fez a alguém da casa. Vazio quando não há o que dizer. */
    public static String kinMemory(GossipPolicy.Deed deed, String relative) {
        return switch (deed) {
            case ATTACK -> "\"Você bateu em " + relative + ", da minha família. Eu não esqueço.\"";
            case ERRAND, HUNT, DELIVERY, GIFT -> "\"" + relative + " contou lá em casa o que você fez. Obrigado.\"";
            default -> "";
        };
    }
}
