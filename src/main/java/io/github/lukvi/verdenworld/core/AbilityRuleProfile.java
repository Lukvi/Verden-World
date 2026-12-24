package io.github.lukvi.verdenworld.core;

import java.util.EnumSet;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extrai somente limites escritos literalmente na descrição do Tomo.
 * É metadado de leitura: não cria custos, recargas, efeitos ou regras ausentes.
 */
public record AbilityRuleProfile(
        Set<Family> families,
        Optional<DiceRollPolicy.Expression> damage,
        OptionalInt durationSeconds,
        OptionalInt usesPerDay,
        OptionalInt usesPerWeek,
        OptionalInt hitsToBreak) {

    public enum Family {
        OFFENSE, HEALING, DEFENSE, SUMMON, CONTROL, MOBILITY, STEALTH, RESURRECTION, UTILITY
    }

    private static final Pattern DURATION = Pattern.compile(
            "(?i)(?:por\\s+até|dura(?:m)?|duração\\s*(?:de)?\\s*[:=]?|durante|por)\\s*(\\d{1,2})\\s*minutos?");
    private static final Pattern DAILY_USES = Pattern.compile(
            "(?i)(\\d+|uma|um|duas|dois|três|tres)\\s*(?:x|vez(?:es)?)\\s*(?:ao|por)\\s*dia");
    private static final Pattern WEEKLY_USES = Pattern.compile(
            "(?i)(\\d+|uma|um|uma)\\s*vez(?:es)?\\s*por\\s*semana");
    private static final Pattern HITS = Pattern.compile(
            "(?i)(?:suporta|suportam|aguenta|aguentam|resiste\\s+a|HP)\\s*(\\d{1,2})\\s*golpes");

    public AbilityRuleProfile {
        families = families == null || families.isEmpty()
                ? Set.of() : Set.copyOf(families);
        damage = damage == null ? Optional.empty() : damage;
        durationSeconds = durationSeconds == null ? OptionalInt.empty() : durationSeconds;
        usesPerDay = usesPerDay == null ? OptionalInt.empty() : usesPerDay;
        usesPerWeek = usesPerWeek == null ? OptionalInt.empty() : usesPerWeek;
        hitsToBreak = hitsToBreak == null ? OptionalInt.empty() : hitsToBreak;
    }

    public static AbilityRuleProfile parse(String description) {
        if (description == null || description.isBlank()) {
            return new AbilityRuleProfile(Set.of(), Optional.empty(), OptionalInt.empty(),
                    OptionalInt.empty(), OptionalInt.empty(), OptionalInt.empty());
        }

        String text = description.toLowerCase(java.util.Locale.ROOT);
        EnumSet<Family> families = EnumSet.noneOf(Family.class);

        if (text.matches("(?s).*(dano|causa|ferem|machucam|ataca|ataque|golpe ofensivo).*")
                || DiceRollPolicy.parseFirst(description).isPresent()) families.add(Family.OFFENSE);
        if (text.matches("(?s).*(cura|curar|restaura|curativa|cura.*vida|rouba vida|absorve).*"))
            families.add(Family.HEALING);
        if (text.matches("(?s).*(escudo|barreira|proteç|proteg|deflet|resiste|invulner|imune|imunidade|esquiva|dificulta ataques).*"))
            families.add(Family.DEFENSE);
        if (text.matches("(?s).*(invoca|conjura|evoca|golem|totem|fantasma de guerra|demônio).*"))
            families.add(Family.SUMMON);
        if (text.matches("(?s).*(paralisa|atordoa|cega|ensurdece|controla|possui|obedece|faz.*dançar|imobil|enreda|prende).*"))
            families.add(Family.CONTROL);
        if (text.matches("(?s).*(teleport|velocidade|parkour|voo|voar|arremessa.*até|move-se instantaneamente).*"))
            families.add(Family.MOBILITY);
        if (text.matches("(?s).*(invis|camuflagem|furtividade|passos silenciosos|funde-se ao ambiente).*"))
            families.add(Family.STEALTH);
        if (text.matches("(?s).*(ressusc|reviver|revive|retorna dos mortos).*"))
            families.add(Family.RESURRECTION);
        if (text.matches("(?s).*(destrancar|arrombamento|desarmar armadilhas|traduz idiomas|decifra enigmas|ganha .* por dia).*"))
            families.add(Family.UTILITY);

        Optional<DiceRollPolicy.Expression> damage = DiceRollPolicy.parseFirst(description);
        OptionalInt duration = capture(DURATION, description, 1, 60);
        OptionalInt daily = captureCount(DAILY_USES, description);
        OptionalInt weekly = captureCount(WEEKLY_USES, description);
        OptionalInt hits = capture(HITS, description, 1, 100);
        return new AbilityRuleProfile(families, damage, duration, daily, weekly, hits);
    }

    private static OptionalInt capture(Pattern pattern, String text, int min, int multiplier) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) return OptionalInt.empty();
        try {
            int value = Integer.parseInt(matcher.group(1));
            if (value < min || value > 10_000 / multiplier) return OptionalInt.empty();
            return OptionalInt.of(value * multiplier);
        } catch (NumberFormatException ignored) {
            return OptionalInt.empty();
        }
    }

    private static OptionalInt captureCount(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) return OptionalInt.empty();
        String raw = matcher.group(1).toLowerCase(java.util.Locale.ROOT);
        int value = switch (raw) {
            case "uma", "um" -> 1;
            case "duas", "dois" -> 2;
            case "três", "tres" -> 3;
            default -> {
                try { yield Integer.parseInt(raw); }
                catch (NumberFormatException ignored) { yield 0; }
            }
        };
        return value > 0 && value <= 100 ? OptionalInt.of(value) : OptionalInt.empty();
    }
}
