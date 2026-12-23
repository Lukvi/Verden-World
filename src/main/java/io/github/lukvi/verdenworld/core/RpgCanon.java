package io.github.lukvi.verdenworld.core;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Catálogo de regras do Tomo de Raças e Classes do VerdenSite.
 *
 * Os textos de habilidades são preservados como dados canônicos; esta classe não
 * converte seus efeitos em mecânicas de Minecraft por conta própria.
 */
public final class RpgCanon {
    private static final String RESOURCE = "data/verden_world/rpg/canon.json";

    public record Race(String name, Integer cvr, String group, String description,
                       String disadvantages, String racialTrait) { }

    public record Ability(String name, String description) { }

    public record Subclass(String name, String weapons, String armor,
                           String description, List<Ability> abilities) {
        public Subclass {
            abilities = List.copyOf(abilities);
        }
    }

    public record CharacterClass(String name, int cac, String summary,
                                 Map<String, Subclass> subclasses) {
        public CharacterClass {
            subclasses = Collections.unmodifiableMap(new LinkedHashMap<>(subclasses));
        }
    }

    private final String sourceCommit;
    private final Map<String, Race> races;
    private final Map<String, CharacterClass> classes;
    private final Map<String, String> skills;

    private RpgCanon(String sourceCommit, Map<String, Race> races,
                     Map<String, CharacterClass> classes, Map<String, String> skills) {
        this.sourceCommit = sourceCommit;
        this.races = Collections.unmodifiableMap(new LinkedHashMap<>(races));
        this.classes = Collections.unmodifiableMap(new LinkedHashMap<>(classes));
        this.skills = Collections.unmodifiableMap(new LinkedHashMap<>(skills));
    }

    public static RpgCanon load() {
        InputStream stream = RpgCanon.class.getClassLoader().getResourceAsStream(RESOURCE);
        if (stream == null) throw new IllegalStateException("Catálogo canônico não encontrado: " + RESOURCE);
        try (InputStream in = stream;
             InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return parse(JsonParser.parseReader(reader).getAsJsonObject());
        } catch (Exception exception) {
            throw new IllegalStateException("Falha ao carregar o catálogo RPG canônico de Verden", exception);
        }
    }

    private static RpgCanon parse(JsonObject root) {
        String sourceCommit = root.getAsJsonObject("source").get("commit").getAsString();
        Map<String, Race> races = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("races").entrySet()) {
            JsonObject value = entry.getValue().getAsJsonObject();
            Integer cvr = value.has("cvr") && !value.get("cvr").isJsonNull()
                    ? value.get("cvr").getAsInt() : null;
            races.put(entry.getKey(), new Race(entry.getKey(), cvr,
                    string(value, "grupo"), string(value, "atributos"),
                    string(value, "desvantagens"), string(value, "racial")));
        }

        Map<String, CharacterClass> classes = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("classes").entrySet()) {
            JsonObject value = entry.getValue().getAsJsonObject();
            Map<String, Subclass> subclasses = new LinkedHashMap<>();
            JsonObject subValues = value.getAsJsonObject("subs");
            for (Map.Entry<String, JsonElement> subEntry : subValues.entrySet()) {
                JsonObject sub = subEntry.getValue().getAsJsonObject();
                List<Ability> abilities = new ArrayList<>();
                JsonArray listed = sub.getAsJsonArray("hab");
                for (JsonElement abilityValue : listed) {
                    String raw = abilityValue.getAsString();
                    int separator = raw.indexOf('|');
                    String name = separator < 0 ? raw : raw.substring(0, separator);
                    String description = separator < 0 ? "" : raw.substring(separator + 1);
                    abilities.add(new Ability(name, description));
                }
                subclasses.put(subEntry.getKey(), new Subclass(subEntry.getKey(),
                        string(sub, "armas"), string(sub, "prot"),
                        string(sub, "desc"), abilities));
            }
            classes.put(entry.getKey(), new CharacterClass(entry.getKey(),
                    value.get("cac").getAsInt(), string(value, "resumo"), subclasses));
        }

        Map<String, String> skills = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("skills").entrySet()) {
            skills.put(entry.getKey(), entry.getValue().getAsString());
        }
        if (races.isEmpty() || classes.isEmpty()) {
            throw new IllegalArgumentException("O catálogo precisa conter raças e classes.");
        }
        return new RpgCanon(sourceCommit, races, classes, skills);
    }

    private static String string(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : "";
    }

    public String sourceCommit() { return sourceCommit; }
    public Map<String, Race> races() { return races; }
    public Map<String, CharacterClass> classes() { return classes; }
    public Map<String, String> skills() { return skills; }

    public Race race(String name) { return races.get(name); }
    public CharacterClass characterClass(String name) { return classes.get(name); }

    public boolean hasSubclass(String className, String subclassName) {
        CharacterClass characterClass = classes.get(className);
        return characterClass != null && characterClass.subclasses().containsKey(subclassName);
    }

    /**
     * Fórmula publicada no Tomo: HP = CVR × CAC + bônus de equipamento + nível × 5.
     * Retorna vazio quando a raça não possui CVR definido no cânone (ex.: Nørder).
     */
    public OptionalInt calculateHealth(String raceName, String className, int level, int equipmentBonus) {
        Race race = races.get(raceName);
        CharacterClass characterClass = classes.get(className);
        if (race == null || characterClass == null || race.cvr() == null || level < 1) {
            return OptionalInt.empty();
        }
        long health = (long) race.cvr() * characterClass.cac()
                + equipmentBonus + (long) level * 5L;
        return OptionalInt.of((int) Math.max(1L, Math.min(Integer.MAX_VALUE, health)));
    }

    public int subclassCount() {
        return classes.values().stream().mapToInt(value -> value.subclasses().size()).sum();
    }
}
