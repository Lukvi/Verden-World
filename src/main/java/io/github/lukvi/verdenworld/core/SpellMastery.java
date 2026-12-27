package io.github.lukvi.verdenworld.core;

/** Nível de cada magia pelo número de usos. Valores de gameplay. */
public final class SpellMastery {
    public static final int MAX_LEVEL = 3;
    private static final int[] NEEDED = {0, 10, 35};

    private SpellMastery() { }

    public static int level(int uses) {
        return uses >= NEEDED[2] ? 3 : uses >= NEEDED[1] ? 2 : 1;
    }

    /** Usos necessários para o próximo nível; 0 quando já está no máximo. */
    public static int next(int uses) {
        int level = level(uses);
        return level >= MAX_LEVEL ? 0 : NEEDED[level];
    }

    public static float power(int level) { return 1.0F + 0.15F * (level - 1); }

    public static float reach(int level) { return 1.0F + 0.15F * (level - 1); }

    public static int cooldown(int ticks, int level) {
        return Math.round(ticks * (1.0F - 0.1F * (level - 1)));
    }

    /** Magias caras pedem um instante de conjuração antes de sair. */
    public static int chargeTicks(int auraCost) {
        return auraCost >= 40 ? 24 : auraCost >= 28 ? 16 : 0;
    }
}
