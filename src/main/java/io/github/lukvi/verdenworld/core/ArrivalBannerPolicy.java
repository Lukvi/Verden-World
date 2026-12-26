package io.github.lukvi.verdenworld.core;

/** Regras puras do cartão de chegada: quando reaparece, o que diz e como anima. */
public final class ArrivalBannerPolicy {
    /** Folga além do raio de descoberta, para o cartão não repetir na divisa. */
    public static final int LEAVE_MARGIN = 48;
    public static final int FADE_IN_TICKS = 12;
    public static final int HOLD_TICKS = 80;
    public static final int FADE_OUT_TICKS = 20;
    public static final int TOTAL_TICKS = FADE_IN_TICKS + HOLD_TICKS + FADE_OUT_TICKS;

    private ArrivalBannerPolicy() { }

    public static boolean stillInside(Location location, int x, int z) {
        long radius = LocationDiscoveryPolicy.discoveryRadius(location);
        if (radius <= 0) return false;
        long limit = radius + LEAVE_MARGIN;
        long dx = (long) x - location.x, dz = (long) z - location.z;
        return dx * dx + dz * dz <= limit * limit;
    }

    public static float opacity(float age) {
        if (age <= 0 || age >= TOTAL_TICKS) return 0F;
        if (age < FADE_IN_TICKS) return age / FADE_IN_TICKS;
        float left = TOTAL_TICKS - age;
        return left < FADE_OUT_TICKS ? left / FADE_OUT_TICKS : 1F;
    }

    public static boolean isNight(int hour) {
        return hour < 6 || hour >= 18;
    }

    /** Posição do sol (06h–18h) ou da lua (18h–06h) no arco, de 0 a 1. */
    public static float skyProgress(int hour, int minute) {
        int sinceSix = Math.floorMod(hour * 60 + minute - 360, 1440);
        return (sinceSix % 720) / 720F;
    }

    public static String mood(boolean settlement, int hour) {
        if (hour >= 5 && hour < 9) return settlement ? "A cidade está acordando" : "A manhã começa";
        if (hour >= 9 && hour < 17) return settlement ? "Dia de trabalho nas ruas" : "O sol vai alto";
        if (hour >= 17 && hour < 21) return settlement ? "Fim de expediente" : "Entardecer";
        return settlement ? "As ruas se aquietam" : "Noite aberta";
    }

    /** Frase própria de alguns lugares, a partir das descrições dos livros; senão, a da hora. */
    public static String line(String name, boolean settlement, int hour) {
        String place = switch (name) {
            case "Nagdaar" -> "Pedra cinzenta sob nuvens pesadas";
            case "Geerd" -> "Casas de pedra contra o vento e a neve";
            case "Interseção dos Rios" -> "Onde os rios verderinos se cruzam";
            case "Veroogh" -> "Torres sob o céu do Norte";
            default -> null;
        };
        if (place != null) return place;
        if (name.contains("Yettus")) return "Areia levada pelo vento seco";
        if (name.startsWith("Pântano")) return "Névoa acinzentada sobre águas escuras";
        return mood(settlement, hour);
    }

    public static String kindLabel(String kind) {
        return switch (kind) {
            case "capital" -> "Capital";
            case "cidade-montanha" -> "Cidade da montanha";
            case "vila" -> "Vila";
            case "vila-porto" -> "Vila portuária";
            case "vila-militar" -> "Vila militar";
            case "ilha-vila" -> "Vila insular";
            case "ilha-cidade" -> "Cidade insular";
            case "minas" -> "Minas";
            case "deserto" -> "Deserto";
            case "floresta" -> "Floresta";
            case "pântano" -> "Pântano";
            case "tundra-geleira" -> "Tundra";
            case "lago", "lago/confluência" -> "Lago";
            case "campos" -> "Campos";
            case "caverna" -> "Caverna";
            case "cordilheira" -> "Cordilheira";
            case "torre", "fortaleza-torre" -> "Torre";
            case "fortaleza" -> "Fortaleza";
            case "templo-ilha" -> "Templo insular";
            case "ilha-porto (piratas)" -> "Porto pirata";
            default -> kind.startsWith("ilha") ? "Ilha" : "Localidade";
        };
    }
}
