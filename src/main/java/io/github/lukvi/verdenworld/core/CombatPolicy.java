package io.github.lukvi.verdenworld.core;

/**
 * Regras de postura, marcas elementais e reações. Os números são adaptações de
 * jogo para Minecraft, não cânone do Tomo.
 */
public final class CombatPolicy {
    public static final int MARK_TICKS = 120;
    public static final int BREAK_TICKS = 60;
    public static final int IMMUNITY_TICKS = 100;
    public static final int DECAY_DELAY_TICKS = 60;
    public static final float BROKEN_MULTIPLIER = 1.5F;

    public enum Element { NONE, FIRE, LIGHT, SOUND, ICE }

    public enum Reaction { NONE, FLASH, RESONANT_BURST, PRISM, THERMAL_SHOCK, SHATTER }

    public record State(Element mark, long markUntil, float posture, long lastHit,
                        long brokenUntil, long immuneUntil) {
        public static final State EMPTY = new State(Element.NONE, 0, 0, 0, 0, 0);

        public boolean broken(long now) { return now < brokenUntil; }

        public Element markAt(long now) { return now < markUntil ? mark : Element.NONE; }

        /** Nada a lembrar: o alvo pode sair da memória do servidor. */
        public boolean idle(long now) {
            return markAt(now) == Element.NONE && now >= immuneUntil && postureAt(now) <= 0;
        }

        /** A postura se recupera 1 ponto a cada 4 ticks após uma pausa. */
        public float postureAt(long now) {
            long resting = Math.max(0, now - lastHit - DECAY_DELAY_TICKS);
            return Math.max(0, posture - resting / 4.0F);
        }
    }

    public record Magic(State next, float multiplier, Reaction reaction) { }

    public record Posture(State next, boolean justBroke) { }

    private CombatPolicy() { }

    public static Element elementOf(String effect) {
        return switch (effect) {
            case "fireball", "pirocinese", "thuum" -> Element.FIRE;
            case "gelo" -> Element.ICE;
            case "light_ray" -> Element.LIGHT;
            case "sonic_note" -> Element.SOUND;
            default -> Element.NONE;
        };
    }

    public static Reaction reaction(Element mark, Element hit) {
        if (mark == Element.NONE || hit == Element.NONE || mark == hit) return Reaction.NONE;
        if (mark == Element.ICE || hit == Element.ICE) {
            Element other = mark == Element.ICE ? hit : mark;
            return other == Element.FIRE ? Reaction.THERMAL_SHOCK
                    : other == Element.SOUND ? Reaction.SHATTER : Reaction.PRISM;
        }
        if (mark != Element.SOUND && hit != Element.SOUND) return Reaction.FLASH;
        if (mark != Element.LIGHT && hit != Element.LIGHT) return Reaction.RESONANT_BURST;
        return Reaction.PRISM;
    }

    /** Uma reação consome a marca; sem reação, o golpe marca o alvo. */
    public static Magic magicHit(State state, Element element, long now) {
        Reaction reaction = reaction(state.markAt(now), element);
        float multiplier = state.broken(now) ? BROKEN_MULTIPLIER : 1.0F;
        if (reaction == Reaction.FLASH || reaction == Reaction.THERMAL_SHOCK) multiplier *= 1.35F;
        Element mark = reaction == Reaction.NONE ? element : Element.NONE;
        long until = mark == Element.NONE ? 0 : now + MARK_TICKS;
        return new Magic(new State(mark, until, state.posture(), state.lastHit(),
                state.brokenUntil(), state.immuneUntil()), multiplier, reaction);
    }

    /** Fraqueza elemental e firmeza de guarda de cada inimigo (adaptação de jogo). */
    public record Foe(Element weakness, float postureScale) { }

    public static final float WEAKNESS_MULTIPLIER = 1.25F;

    public static Foe foe(String entityPath) {
        return switch (entityPath) {
            case "troll" -> new Foe(Element.FIRE, 1.5F);
            case "renegade_knight" -> new Foe(Element.SOUND, 1.5F);
            case "bandit_archer" -> new Foe(Element.NONE, 0.6F);
            case "lycanthrope" -> new Foe(Element.LIGHT, 1.0F);
            case "leviathan" -> new Foe(Element.ICE, 1.5F);
            default -> new Foe(Element.NONE, 1.0F);
        };
    }

    /** Armas pesadas abrem a guarda mais depressa. */
    public static float weaponPosture(String itemPath) {
        return switch (itemPath) {
            case "war_mace" -> 1.6F;
            case "war_axe" -> 1.4F;
            case "halberd" -> 1.2F;
            default -> 1.0F;
        };
    }

    public static float maxPosture(float maxHealth) {
        return Math.min(120.0F, 10.0F + Math.max(1.0F, maxHealth) * 0.5F);
    }

    /** Ao encher a barra a guarda quebra; depois o alvo fica imune por um tempo. */
    public static Posture postureHit(State state, float amount, float max, long now) {
        if (amount <= 0 || now < state.immuneUntil()) return new Posture(state, false);
        float posture = state.postureAt(now) + amount;
        if (posture < max) {
            return new Posture(new State(state.mark(), state.markUntil(), posture, now,
                    state.brokenUntil(), state.immuneUntil()), false);
        }
        long brokenUntil = now + BREAK_TICKS;
        return new Posture(new State(state.mark(), state.markUntil(), 0, now,
                brokenUntil, brokenUntil + IMMUNITY_TICKS), true);
    }
}
