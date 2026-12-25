package io.github.lukvi.verdenworld.core;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Conjunto imutável de habilidades de um personagem.
 *
 * Todas começam no nível zero. Não existe classe ou profissão obrigatória:
 * o jogador desenvolve cada habilidade conforme as atividades que pratica.
 */
public final class PlayerProgress {
    public enum Skill {
        FARMING,
        FORAGING,
        FISHING,
        COOKING,
        CRAFTING,
        MINING,
        WOODCUTTING,
        ANIMAL_CARE,
        EXPLORATION,
        SOCIAL,
        COMBAT,
        DEFENSE
    }

    private static final PlayerProgress EMPTY = new PlayerProgress(Map.of());
    private final Map<Skill, SkillProgress> skills;

    private PlayerProgress(Map<Skill, SkillProgress> source) {
        EnumMap<Skill, SkillProgress> copy = new EnumMap<>(Skill.class);
        for (Skill skill : Skill.values()) {
            copy.put(skill, source.getOrDefault(skill, SkillProgress.empty()));
        }
        this.skills = Collections.unmodifiableMap(copy);
    }

    public static PlayerProgress empty() {
        return EMPTY;
    }

    public SkillProgress skill(Skill skill) {
        return skills.get(Objects.requireNonNull(skill, "skill"));
    }

    public Map<Skill, SkillProgress> skills() {
        return skills;
    }

    /** Retorna um novo progresso sem modificar o estado anterior. */
    public PlayerProgress earning(Skill skill, long experience) {
        Objects.requireNonNull(skill, "skill");
        if (experience < 0L) throw new IllegalArgumentException("XP não pode ser negativo");
        if (experience == 0L) return this;

        SkillProgress current = skill(skill);
        SkillProgress updated = current.addingExperience(experience);
        if (updated == current) return this;
        EnumMap<Skill, SkillProgress> next = new EnumMap<>(skills);
        next.put(skill, updated);
        return new PlayerProgress(next);
    }

    public int totalLevels() {
        return skills.values().stream().mapToInt(SkillProgress::level).sum();
    }

    public int developedSkills() {
        return (int) skills.values().stream().filter(progress -> progress.level() > 0).count();
    }
}
