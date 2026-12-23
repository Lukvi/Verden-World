package io.github.lukvi.verdenworld.core.sim;

/**
 * Progresso pessoal nas atividades cotidianas.
 * A experiência é acumulada; níveis são derivados e não precisam ser salvos separadamente.
 */
public record LifeProgress(long farmingXp, long cookingXp, long fishingXp, long gatheringXp) {
    public static final LifeProgress EMPTY = new LifeProgress(0, 0, 0, 0);

    public LifeProgress {
        farmingXp = Math.max(0, farmingXp);
        cookingXp = Math.max(0, cookingXp);
        fishingXp = Math.max(0, fishingXp);
        gatheringXp = Math.max(0, gatheringXp);
    }

    public long experience(LifeSkill skill) {
        return switch (skill) {
            case FARMING -> farmingXp;
            case COOKING -> cookingXp;
            case FISHING -> fishingXp;
            case GATHERING -> gatheringXp;
        };
    }

    public LifeProgress add(LifeSkill skill, long amount) {
        if (amount <= 0) return this;
        return switch (skill) {
            case FARMING -> new LifeProgress(safeAdd(farmingXp, amount), cookingXp, fishingXp, gatheringXp);
            case COOKING -> new LifeProgress(farmingXp, safeAdd(cookingXp, amount), fishingXp, gatheringXp);
            case FISHING -> new LifeProgress(farmingXp, cookingXp, safeAdd(fishingXp, amount), gatheringXp);
            case GATHERING -> new LifeProgress(farmingXp, cookingXp, fishingXp, safeAdd(gatheringXp, amount));
        };
    }

    /** Nível 0 é iniciante. Cada nível exige 20 XP a mais que o anterior, em passos de 15. */
    public int level(LifeSkill skill) {
        long remaining = experience(skill);
        int level = 0;
        long required = 20;
        while (remaining >= required && level < 10_000) {
            remaining -= required;
            level++;
            required += 15;
        }
        return level;
    }

    public long experienceToNextLevel(LifeSkill skill) {
        int level = level(skill);
        long totalForNext = 0;
        for (int i = 0; i <= level; i++) totalForNext += 20L + i * 15L;
        return totalForNext - experience(skill);
    }

    private static long safeAdd(long a, long b) {
        return Long.MAX_VALUE - a < b ? Long.MAX_VALUE : a + b;
    }
}
