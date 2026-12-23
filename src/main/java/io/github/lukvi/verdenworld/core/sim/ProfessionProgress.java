package io.github.lukvi.verdenworld.core.sim;

import java.util.EnumMap;
import java.util.Map;

/** XP independente por ofício. Os ganhos atuais são adaptação de gameplay, não valores do RPG. */
public final class ProfessionProgress {
    private final EnumMap<Profession, Long> experience;

    public ProfessionProgress(Map<Profession, Long> values) {
        experience = new EnumMap<>(Profession.class);
        for (Profession profession : Profession.values())
            experience.put(profession, Math.max(0L, values.getOrDefault(profession, 0L)));
    }

    public static ProfessionProgress empty() { return new ProfessionProgress(Map.of()); }
    public long experience(Profession profession) { return experience.get(profession); }

    public ProfessionProgress add(Profession profession, long amount) {
        if (amount <= 0) return this;
        EnumMap<Profession, Long> updated = new EnumMap<>(experience);
        long current = updated.get(profession);
        updated.put(profession, Long.MAX_VALUE - current < amount ? Long.MAX_VALUE : current + amount);
        return new ProfessionProgress(updated);
    }

    public int level(Profession profession) {
        long xp = experience(profession), required = 20;
        int level = 0;
        while (xp >= required && level < 10_000) {
            xp -= required;
            level++;
            required += 15;
        }
        return level;
    }

    public long toNextLevel(Profession profession) {
        int level = level(profession);
        long threshold = 0;
        for (int i = 0; i <= level; i++) threshold += 20L + 15L * i;
        return threshold - experience(profession);
    }
}
