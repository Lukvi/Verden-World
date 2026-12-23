package io.github.lukvi.verdenworld.core;

/**
 * Progressão orgânica de uma habilidade do jogador.
 *
 * O XP é acumulado por atividade, não por classe escolhida. Níveis são
 * derivados do XP total, evitando estados inconsistentes ao salvar/carregar.
 * A integração com eventos e persistência Minecraft fica na camada de jogo.
 */
public record SkillProgress(long experience) {
    public static final int MAX_LEVEL = 10;
    private static final long[] LEVEL_THRESHOLDS = {
            0L, 100L, 300L, 600L, 1_000L, 1_500L,
            2_100L, 2_800L, 3_600L, 4_500L, 5_500L
    };

    public SkillProgress {
        if (experience < 0L) throw new IllegalArgumentException("XP não pode ser negativo");
    }

    public static SkillProgress empty() {
        return new SkillProgress(0L);
    }

    public int level() {
        for (int level = MAX_LEVEL; level >= 1; level--) {
            if (experience >= LEVEL_THRESHOLDS[level]) return level;
        }
        return 0;
    }

    public boolean isMaxLevel() {
        return level() == MAX_LEVEL;
    }

    /**
     * Bônus permanente de maestria: +1 XP por recompensa a cada três níveis
     * (níveis 3, 6 e 9). O bônus é aplicado no próximo ganho, não no ganho
     * que acabou de desbloquear o marco.
     */
    public int masteryBonus() {
        return level() / 3;
    }

    /** XP já acumulado dentro do nível atual. */
    public long experienceIntoLevel() {
        int level = level();
        return experience - LEVEL_THRESHOLDS[level];
    }

    /** XP necessário para completar o nível atual; zero no nível máximo. */
    public long experienceToNextLevel() {
        int level = level();
        return level == MAX_LEVEL ? 0L : LEVEL_THRESHOLDS[level + 1] - LEVEL_THRESHOLDS[level];
    }

    public double progressToNextLevel() {
        long needed = experienceToNextLevel();
        return needed == 0L ? 1.0 : (double) experienceIntoLevel() / needed;
    }

    public SkillProgress addingExperience(long amount) {
        if (amount < 0L) throw new IllegalArgumentException("Não é possível remover XP por esta operação");
        if (amount == 0L || isMaxLevel()) return this;
        long capped = Math.min(LEVEL_THRESHOLDS[MAX_LEVEL], experience);
        long added = amount > LEVEL_THRESHOLDS[MAX_LEVEL] - capped
                ? LEVEL_THRESHOLDS[MAX_LEVEL] : capped + amount;
        return new SkillProgress(added);
    }

    public static long thresholdForLevel(int level) {
        if (level < 0 || level > MAX_LEVEL) throw new IllegalArgumentException("Nível fora do intervalo: " + level);
        return LEVEL_THRESHOLDS[level];
    }
}
