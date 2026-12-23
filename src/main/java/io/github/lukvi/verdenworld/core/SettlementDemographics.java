package io.github.lukvi.verdenworld.core;

import java.util.Map;

/**
 * Escala demográfica de gameplay para os povoados mapeados de Verden.
 * Os números são parâmetros da adaptação Minecraft, não população canônica dos livros.
 */
public final class SettlementDemographics {
    public record Profile(String category, int residents, int households, int activeNpcCap) { }

    private SettlementDemographics() { }

    public static Profile profileForKind(String kind) {
        return switch (kind) {
            case "capital" -> new Profile("Capital", 1400, 420, 36);
            case "cidade-montanha" -> new Profile("Cidade", 550, 170, 30);
            case "ilha-cidade" -> new Profile("Cidade insular", 650, 200, 30);
            case "ilha-porto (piratas)" -> new Profile("Porto insular", 320, 100, 26);
            case "vila-porto" -> new Profile("Vila portuária", 180, 56, 22);
            case "vila-militar", "fortaleza" -> new Profile("Povoado militar", 160, 50, 22);
            case "vila" -> new Profile("Vila", 100, 32, 18);
            case "ilha-vila" -> new Profile("Vila insular", 60, 20, 16);
            case "reservas" -> new Profile("Comunidade isolada", 35, 12, 12);
            case "minas" -> new Profile("Assentamento mineiro", 110, 35, 16);
            case "fortaleza-torre" -> new Profile("Fortaleza-torre", 55, 18, 14);
            case "torre" -> new Profile("Posto de torre", 18, 6, 10);
            default -> new Profile("Sem povoamento", 0, 0, 0);
        };
    }

    public static int populationForKind(String kind) {
        return profileForKind(kind).residents();
    }

    public static int householdsForKind(String kind) {
        return profileForKind(kind).households();
    }

    public static int activeNpcCap(String kind) {
        return profileForKind(kind).activeNpcCap();
    }

    public static int totalPopulation(Map<String, String> settlementKinds) {
        return settlementKinds.values().stream().mapToInt(SettlementDemographics::populationForKind).sum();
    }
}
