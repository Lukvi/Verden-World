package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Como um morador de Verden luta: usa as habilidades da própria subclasse, as mesmas do jogador.
 * Nomes e descrições vêm do Tomo; alcance, dano e recarga são adaptações de gameplay.
 */
public final class NpcCombatPolicy {
    public enum Form {
        STRIKE(3.5, 7), FLURRY(3.5, 3), SHOT(16, 6), VOLLEY(14, 4), BURST(5, 7), STORM(14, 3),
        CONTROL(7, 0), DRAIN(14, 6), BREATH(6, 4), HEAL(10, 0), WARD(0, 0), EMPOWER(0, 0), DASH(14, 0);

        private final double range;
        private final int damage;

        Form(double range, int damage) {
            this.range = range;
            this.damage = damage;
        }

        public double range() { return range; }

        public boolean offensive() { return ordinal() <= BREATH.ordinal(); }

        public boolean melee() { return this == STRIKE || this == FLURRY; }
    }

    public record Move(String name, Form form, String kind, String school, String arg,
                       int cooldownTicks, float damage) { }

    /** O que o morador vê no momento de escolher o golpe. */
    public record Situation(double distance, float health, boolean allyHurt, int crowd, String mark,
                            boolean retreating) { }

    public static final int GAP_TICKS = 40;

    private NpcCombatPolicy() { }

    /** Habilidades que fazem sentido numa luta; as de exploração e invocação ficam de fora. */
    public static Optional<Form> form(String kind) {
        return Optional.ofNullable(switch (kind) {
            case "cleave" -> Form.STRIKE;
            case "flurry" -> Form.FLURRY;
            case "bolt" -> Form.SHOT;
            case "barrage" -> Form.VOLLEY;
            case "nova", "push" -> Form.BURST;
            case "tempest" -> Form.STORM;
            case "root", "stunburst", "blind", "curse", "fear", "dance" -> Form.CONTROL;
            case "drain" -> Form.DRAIN;
            case "breath" -> Form.BREATH;
            case "heal" -> Form.HEAL;
            case "ward" -> Form.WARD;
            case "brace", "imbue", "form", "speed" -> Form.EMPOWER;
            case "leap", "blink" -> Form.DASH;
            default -> null;
        });
    }

    public static Optional<Move> move(String name, ArcaneArts.Art art, String description, int level) {
        return form(art.kind()).map(form -> {
            double base = DiceRollPolicy.parseFirst(description)
                    .map(dice -> dice.dice() * (dice.sides() + 1) / 2.0 + dice.modifier())
                    .orElse((double) form.damage);
            float damage = form.damage == 0 ? 0.0F : (float) (Math.max(2.0, Math.min(12.0, base)) * scale(level));
            int cooldown = Math.max(100, Math.min(900, art.cooldownSeconds() * 20));
            return new Move(name, form, art.kind(), art.school(), art.arg(), cooldown, damage);
        });
    }

    /** Novatos sabem duas habilidades; quem tem estrada usa todas. */
    public static List<Move> unlocked(List<Move> moves, int level) {
        return level >= 8 || moves.size() <= 2 ? List.copyOf(moves) : List.copyOf(moves.subList(0, 2));
    }

    public static double scale(int level) {
        return 0.7 + 0.03 * Math.max(1, Math.min(NpcSheet.MAX_LEVEL, level));
    }

    public static float basicDamage(int level) {
        return (float) (5.0 * scale(level));
    }

    /** O terceiro golpe de uma sequência sai mais forte e empurra. */
    public static float comboMultiplier(int step) {
        return Math.floorMod(step, 3) == 2 ? 1.6F : 1.0F;
    }

    /** Quem tem arco ou foco luta de longe; o resto depende do que sabe fazer. */
    public static boolean ranged(String weapon, List<Move> moves) {
        if (weapon.endsWith("bow") || weapon.equals("stick") || weapon.equals("blaze_rod")) return true;
        if (weapon.endsWith("sword") || weapon.endsWith("axe") || weapon.equals("trident")) return false;
        long far = moves.stream().filter(move -> move.form().offensive() && !move.form().melee()).count();
        long near = moves.stream().filter(move -> move.form().melee()).count();
        return far > near;
    }

    public static Optional<Move> choose(List<Move> moves, Predicate<Move> ready, Situation now) {
        List<Move> open = new ArrayList<>();
        for (Move move : moves) if (ready.test(move)) open.add(move);
        if (now.health() < 0.6F || now.allyHurt()) {
            Optional<Move> heal = first(open, Form.HEAL);
            if (heal.isPresent()) return heal;
        }
        if (now.health() < 0.55F) {
            Optional<Move> ward = first(open, Form.WARD);
            if (ward.isPresent()) return ward;
        }
        // Em retirada só vale o que protege ou afasta.
        if (now.retreating()) return first(open, Form.CONTROL).filter(move -> now.distance() <= move.form().range());
        open.removeIf(move -> move.form() == Form.HEAL || move.form() == Form.WARD);
        List<Move> reaching = open.stream()
                .filter(move -> move.form().offensive() && now.distance() <= move.form().range()).toList();
        // Combinação: responde à marca que já está no alvo, seja de quem for.
        if (!now.mark().isEmpty()) {
            for (Move move : reaching) {
                if (SpellCombos.react(now.mark(), SpellCombos.element(move.school())) != SpellCombos.Reaction.NONE)
                    return Optional.of(move);
            }
        }
        if (now.crowd() >= 2) {
            Optional<Move> area = reaching.stream().filter(move -> move.form() == Form.BURST
                    || move.form() == Form.BREATH || move.form() == Form.CONTROL || move.form() == Form.STORM)
                    .findFirst();
            if (area.isPresent()) return area;
        }
        Optional<Move> empower = first(open, Form.EMPOWER);
        if (empower.isPresent()) return empower;
        if (now.distance() > 5.0 && moves.stream().anyMatch(move -> move.form().melee())) {
            Optional<Move> dash = first(open, Form.DASH).filter(move -> now.distance() <= move.form().range());
            if (dash.isPresent()) return dash;
        }
        return reaching.stream().max((a, b) -> Float.compare(a.damage(), b.damage()));
    }

    private static Optional<Move> first(List<Move> moves, Form form) {
        return moves.stream().filter(move -> move.form() == form).findFirst();
    }
}
