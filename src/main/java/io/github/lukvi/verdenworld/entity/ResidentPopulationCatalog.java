package io.github.lukvi.verdenworld.entity;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import java.util.ArrayList;
import java.util.List;

/**
 * População adicional original da adaptação Minecraft.
 * Nomes, ocupações e perfis abaixo são conteúdo de gameplay, não personagens canônicos.
 */
public final class ResidentPopulationCatalog {
    public record Entry(ResidentProfile profile, String settlementId, int offsetX, int offsetZ) { }

    private static final String[] SETTLEMENT_IDS = {
            "jord", "nagdaar", "flerin", "veroogh", "montainezz",
            "geerd", "hejury", "okse", "rodi", "hjam"
    };
    private static final String[] SETTLEMENT_NAMES = {
            "Jord", "Nagdaar", "Flerin", "Veroogh", "Montainezz",
            "Geerd", "Hejury", "Okse", "Rodi", "Hjam"
    };
    private static final String[][] NAMES = {
            {"Aldric", "Beren", "Cael", "Darian", "Edric", "Faram", "Guil", "Hadrien", "Isolde", "Jorvan"},
            {"Keld", "Maev", "Neris", "Ordan", "Perrin", "Quorin", "Ravik", "Sigrid", "Torven", "Ulrika"},
            {"Aveline", "Brina", "Ciro", "Dália", "Eron", "Fiora", "Gael", "Helena", "Íria", "Jasmin"},
            {"Kaelen", "Liora", "Marek", "Nália", "Odran", "Petra", "Ruan", "Selene", "Tavian", "Vera"},
            {"Alwen", "Bastian", "Célia", "Dorian", "Elira", "Fenn", "Garen", "Hilda", "Iven", "Juna"},
            {"Korin", "Lys", "Miro", "Nara", "Olin", "Pavel", "Quela", "Rurik", "Sana", "Teren"},
            {"Urian", "Vaska", "Willem", "Yara", "Zoren", "Adela", "Bran", "Cássia", "Darek", "Emina"},
            {"Félix", "Gilda", "Hugo", "Inara", "Jarek", "Katia", "Leomar", "Mirela", "Nuno", "Odete"},
            {"Piero", "Rina", "Sandro", "Tália", "Ulric", "Vânia", "Wes", "Ysolda", "Zélio", "Ariane"},
            {"Breno", "Cora", "Dimas", "Elena", "Fábio", "Greta", "Hélio", "Iara", "Júlio", "Kira"}
    };
    private static final String[][] OCCUPATIONS = {
            {"Ferreiro", "Guarda", "Comerciante", "Padeiro", "Alfaiate", "Pedreiro", "Escriba", "Cozinheira", "Armeiro", "Carpinteiro"},
            {"Guarda", "Armeiro", "Ferreiro", "Caçador", "Curtidor", "Mercador", "Cozinheiro", "Agricultor", "Pedreiro", "Mensageiro"},
            {"Padeira", "Agricultor", "Carpinteiro", "Ferreiro", "Herbalista", "Mercador", "Criador", "Cozinheiro", "Costureira", "Escriba"},
            {"Joalheiro", "Pedreiro", "Mercador", "Alfaiate", "Escriba", "Guarda", "Padeiro", "Cozinheiro", "Artesão", "Jardineiro"},
            {"Bibliotecário", "Aprendiz", "Encadernador", "Cozinheiro", "Guarda", "Tecelão", "Comerciante", "Copista", "Jardineiro", "Mensageiro"},
            {"Agricultor", "Criador", "Carpinteiro", "Padeiro", "Lenhador", "Mercador", "Ferreiro", "Costureira", "Herbalista", "Guarda"},
            {"Agricultor", "Caçador", "Curtidor", "Carpinteiro", "Padeiro", "Criador", "Mercador", "Guarda", "Herbalista", "Oleiro"},
            {"Pescador", "Marinheiro", "Estivador", "Comerciante", "Construtor naval", "Padeiro", "Cozinheiro", "Guarda portuário", "Cartógrafo", "Remendão de redes"},
            {"Barqueiro", "Pescador", "Mercador", "Carpinteiro", "Cozinheiro", "Padeiro", "Guarda de canais", "Alfaiate", "Florista", "Escriba"},
            {"Agricultor", "Criador", "Caçador", "Pescador", "Carpinteiro", "Padeiro", "Herbalista", "Mercador", "Guarda", "Ferreiro"}
    };
    private static final String[] TEMPERAMENTS = {
            "Reservado, mas atencioso", "Curioso e observador", "Bem-humorado e sociável",
            "Paciente e metódico", "Direto e trabalhador", "Gentil e prestativo",
            "Desconfiado com desconhecidos", "Falante e expansivo", "Discreto e perspicaz",
            "Orgulhoso do próprio ofício"
    };
    private static final String[] INTERESTS = {
            "Histórias de viagem e comércio", "Família e costumes locais", "Ferramentas e ofícios",
            "Culinária e ingredientes", "Música e festas populares", "Mapas e notícias regionais",
            "Plantas e animais", "Arquitetura e artesanato", "Lendas e livros antigos",
            "Estradas e acontecimentos"
    };
    private static final int[][] OFFSETS = {
            {-18,-12}, {-6,-20}, {9,-18}, {20,-8}, {22,8},
            {10,20}, {-8,21}, {-21,10}, {-14,2}, {2,8}
    };
    private ResidentPopulationCatalog() { }

    private record SettlementSpec(String id, String name, String kind) { }

    private static final List<SettlementSpec> SETTLEMENTS = List.of(
            new SettlementSpec("jord", "Jord", "capital"),
            new SettlementSpec("nagdaar", "Nagdaar", "capital"),
            new SettlementSpec("flerin", "Flerin", "capital"),
            new SettlementSpec("veroogh", "Veroogh", "capital"),
            new SettlementSpec("montainezz", "Montainezz", "cidade-montanha"),
            new SettlementSpec("geerd", "Geerd", "vila"),
            new SettlementSpec("hyjnottir", "Hyjnottir", "vila"),
            new SettlementSpec("hejury", "Hejury", "vila"),
            new SettlementSpec("okse", "Okse", "vila-porto"),
            new SettlementSpec("suttbahr", "Suttbahr", "vila"),
            new SettlementSpec("verfaeg", "Verfaeg", "vila"),
            new SettlementSpec("villaes", "Villaes", "vila"),
            new SettlementSpec("rodi", "Rodi", "vila"),
            new SettlementSpec("hjam", "Hjam", "vila"),
            new SettlementSpec("juttok", "Juttok", "ilha-vila"),
            new SettlementSpec("oerr", "Oerr", "vila"),
            new SettlementSpec("cambehy", "Cambehy", "reservas"),
            new SettlementSpec("torre_merlim", "Torre de Merlim", "torre"),
            new SettlementSpec("muzaloth", "Muzaloth", "fortaleza-torre"),
            new SettlementSpec("minas_yettus", "Minas de Yettus", "minas"),
            new SettlementSpec("maariz", "Barba D'Ouro", "ilha-porto (piratas)"),
            new SettlementSpec("ost_sirener", "Ost Sirener", "ilha-cidade"),
            new SettlementSpec("grandeza", "Grandeza", "vila-militar"),
            new SettlementSpec("muros_terror", "Muros de Terror", "fortaleza"),
            new SettlementSpec("porto_jord", "Porto de Jord", "vila-porto"),
            new SettlementSpec("tortuga", "Tortuga", "ilha-porto (piratas)"),
            new SettlementSpec("sancarib", "Sancarib", "ilha-porto (piratas)"),
            new SettlementSpec("manari", "Manari", "vila"),
            new SettlementSpec("bahabas", "Bahabas", "vila"),
            new SettlementSpec("sodom", "Sodom", "ilha-porto (piratas)"),
            new SettlementSpec("norona", "Norona", "reservas"),
            new SettlementSpec("ilhabela", "Ilhabela", "ilha-vila")
    );
    private static final String[] LEGACY_IDS = {
            "jord", "nagdaar", "flerin", "veroogh", "montainezz",
            "geerd", "hejury", "okse", "rodi", "hjam"
    };
    private static final String[] FIRST_NAMES = {
            "Aldren", "Ari", "Bastien", "Belora", "Caius", "Calista", "Darian", "Delya",
            "Edrin", "Elowen", "Farlan", "Fenra", "Galen", "Gavri", "Hadrian", "Ilena",
            "Isen", "Jorik", "Kaela", "Kellan", "Liora", "Lorcan", "Maelin", "Maren",
            "Neris", "Niall", "Orla", "Orren", "Perrin", "Quilla", "Ronan", "Rowena",
            "Soren", "Sylva", "Tavian", "Tessa", "Uria", "Veyra", "Willem", "Ysolda"
    };
    private static final String[] SURNAMES = {
            "Avelar", "Barrow", "Belmont", "Briar", "Calder", "Cantar", "Carrow", "Dorn",
            "Duvall", "Edevane", "Elderg", "Falk", "Farrel", "Fenn", "Galdor", "Garrick",
            "Grell", "Hale", "Harth", "Hollis", "Iver", "Kerr", "Kestrel", "Lorne",
            "Marlowe", "Merrick", "Morn", "Norr", "Oakley", "Orwyn", "Pell", "Quill",
            "Raven", "Rook", "Sable", "Sallow", "Thorne", "Tolland", "Varden", "Voss",
            "Wain", "Weller", "Whitlock", "Wick", "Windrow", "Wolfe", "Yarrow", "Aster",
            "Briarwood", "Cairn", "Dale", "Ember", "Frost", "Greystone", "Hearth", "Ironwood",
            "Lark", "Miller", "North", "Pike", "Reed", "Stone", "Vale", "West"
    };
    private static final List<Entry> ENTRIES = build();
    private static final java.util.Map<String, List<Entry>> BY_SETTLEMENT = indexEntries();

    private static List<Entry> build() {
        List<Entry> entries = new ArrayList<>();
        for (int town = 0; town < SETTLEMENTS.size(); town++) {
            SettlementSpec settlement = SETTLEMENTS.get(town);
            int population = io.github.lukvi.verdenworld.core.SettlementDemographics.populationForKind(settlement.kind());
            for (int person = 0; person < population; person++) {
                int legacyTown = java.util.Arrays.asList(LEGACY_IDS).indexOf(settlement.id());
                boolean legacy = legacyTown >= 0 && person < 10;
                String id = "resident_" + settlement.id() + "_"
                        + (person < 10 ? String.format(java.util.Locale.ROOT, "%02d", person + 1)
                        : String.format(java.util.Locale.ROOT, "%04d", person + 1));
                String name = legacy ? NAMES[legacyTown][person] : generatedName(town, person);
                String occupation = legacy ? OCCUPATIONS[legacyTown][person] : generatedOccupation(settlement.kind(), person);
                String skinName = switch (Math.floorMod(person + town, 3)) {
                    case 0 -> "amalia";
                    case 1 -> "tomas";
                    default -> "ivo";
                };
                ResidentProfile profile = new ResidentProfile(
                        id, name, VerdenWorldMod.id("textures/entity/residents/" + skinName + ".png"),
                        occupation, TEMPERAMENTS[Math.floorMod(person + town, TEMPERAMENTS.length)],
                        INTERESTS[Math.floorMod(person * 3 + town, INTERESTS.length)],
                        "Conversa a partir de sua rotina como " + occupation.toLowerCase(java.util.Locale.ROOT) + ".",
                        "Olá! Trabalho como " + occupation.toLowerCase(java.util.Locale.ROOT)
                                + " por aqui em " + settlement.name() + ".",
                        "Que bom encontrar você novamente. O trabalho de " + occupation.toLowerCase(java.util.Locale.ROOT)
                                + " continua por aqui em " + settlement.name() + "."
                );
                int[] offset = legacy ? OFFSETS[person] : gridOffset(person, population, settlement.kind(), town);
                entries.add(new Entry(profile, settlement.id(), offset[0], offset[1]));
            }
        }
        return List.copyOf(entries);
    }

    private static String generatedName(int settlementIndex, int personIndex) {
        int first = Math.floorMod(personIndex + settlementIndex * 11, FIRST_NAMES.length);
        int family = Math.floorMod(personIndex / FIRST_NAMES.length + settlementIndex * 7, SURNAMES.length);
        return FIRST_NAMES[first] + " " + SURNAMES[family];
    }

    private static String generatedOccupation(String kind, int personIndex) {
        String[] pool = switch (kind) {
            case "capital" -> new String[]{"Ferreiro", "Armeiro", "Alfaiate", "Carpinteiro", "Pedreiro", "Padeiro",
                    "Cozinheiro", "Agricultor", "Criador de animais", "Pescador", "Mercador", "Escriba",
                    "Bibliotecário", "Guarda", "Mensageiro", "Médico", "Herbalista", "Estalajadeiro",
                    "Joalheiro", "Curtidor", "Sapateiro", "Oleiro", "Tecelão", "Carroceiro", "Cocheiro"};
            case "cidade-montanha" -> new String[]{"Mineiro", "Ferreiro", "Pedreiro", "Armeiro", "Carpinteiro",
                    "Mercador", "Padeiro", "Guarda", "Joalheiro", "Tecelão", "Escriba", "Cozinheiro"};
            case "ilha-cidade" -> new String[]{"Pescador", "Marinheiro", "Mercador", "Estivador", "Construtor naval",
                    "Cartógrafo", "Cozinheiro", "Padeiro", "Guarda portuário", "Alfaiate", "Escriba", "Artesão"};
            case "ilha-porto (piratas)" -> new String[]{"Marinheiro", "Capitão mercante", "Pescador", "Estivador",
                    "Construtor naval", "Mercador", "Cozinheiro", "Ferreiro", "Remendão de redes", "Cartógrafo"};
            case "vila-porto" -> new String[]{"Pescador", "Barqueiro", "Marinheiro", "Estivador", "Padeiro",
                    "Carpinteiro", "Mercador", "Cozinheiro", "Guarda do cais", "Remendão de redes"};
            case "ilha-vila" -> new String[]{"Pescador", "Barqueiro", "Criador de animais", "Agricultor",
                    "Carpinteiro", "Padeiro", "Mercador", "Herbalista"};
            case "vila-militar", "fortaleza" -> new String[]{"Guarda", "Soldado", "Armeiro", "Ferreiro",
                    "Cozinheiro", "Tratador de montarias", "Mensageiro", "Pedreiro", "Curandeiro"};
            case "reservas" -> new String[]{"Guardião", "Caçador", "Herbalista", "Criador de animais",
                    "Coletor", "Curandeiro", "Rastreador"};
            case "torre" -> new String[]{"Erudito", "Escriba", "Astrônomo", "Aprendiz", "Guarda", "Cozinheiro"};
            case "fortaleza-torre" -> new String[]{"Guarda", "Erudito", "Ferreiro", "Cozinheiro",
                    "Mensageiro", "Pedreiro", "Aprendiz"};
            case "minas" -> new String[]{"Mineiro", "Ferreiro", "Carpinteiro", "Carroceiro",
                    "Cozinheiro", "Mercador", "Pedreiro", "Guarda"};
            default -> new String[]{"Agricultor", "Criador de animais", "Carpinteiro", "Padeiro",
                    "Herbalista", "Mercador", "Guarda", "Caçador", "Costureiro", "Cozinheiro"};
        };
        return pool[Math.floorMod(personIndex * 7 + personIndex / 11, pool.length)];
    }

    private static int[] gridOffset(int person, int population, String kind, int town) {
        int columns = Math.max(1, (int) Math.ceil(Math.sqrt(population) * 1.35));
        int rows = (population + columns - 1) / columns;
        int spacing = switch (kind) {
            case "capital", "ilha-cidade" -> 24;
            case "cidade-montanha", "ilha-porto (piratas)" -> 22;
            case "vila", "vila-porto", "vila-militar" -> 18;
            default -> 16;
        };
        int column = person % columns;
        int row = person / columns;
        int jitterX = Math.floorMod(person * 13 + town * 5, 7) - 3;
        int jitterZ = Math.floorMod(person * 17 + town * 3, 7) - 3;
        return new int[]{
                (column - (columns - 1) / 2) * spacing + jitterX,
                (row - (rows - 1) / 2) * spacing + jitterZ
        };
    }

    private static java.util.Map<String, List<Entry>> indexEntries() {
        java.util.Map<String, List<Entry>> indexed = new java.util.HashMap<>();
        for (Entry entry : ENTRIES) indexed.computeIfAbsent(entry.settlementId(), ignored -> new ArrayList<>()).add(entry);
        indexed.replaceAll((id, entries) -> List.copyOf(entries));
        return java.util.Map.copyOf(indexed);
    }

    public static List<Entry> entries() { return ENTRIES; }

    public static List<ResidentProfile> profiles() {
        return ENTRIES.stream().map(Entry::profile).toList();
    }

    public static List<Entry> inSettlement(String settlementId) {
        return BY_SETTLEMENT.getOrDefault(settlementId, List.of());
    }

    public static List<Entry> nearbyInSettlement(String settlementId, double x, double z, double radius, int limit) {
        if (limit <= 0 || radius < 0) return List.of();
        double radiusSquared = radius * radius;
        return inSettlement(settlementId).stream()
                .filter(entry -> {
                    double dx = entry.offsetX() - x;
                    double dz = entry.offsetZ() - z;
                    return dx * dx + dz * dz <= radiusSquared;
                })
                .sorted(java.util.Comparator.comparingDouble(entry -> {
                    double dx = entry.offsetX() - x;
                    double dz = entry.offsetZ() - z;
                    return dx * dx + dz * dz;
                }))
                .limit(limit).toList();
    }

    public static ResidentProfile find(String id) {
        return ENTRIES.stream().map(Entry::profile).filter(profile -> profile.id().equals(id)).findFirst().orElse(null);
    }

    public static int size() { return ENTRIES.size(); }
    public static int worldPopulationExcludingFlerin() {
        return SETTLEMENTS.stream().filter(settlement -> !settlement.id().equals("flerin"))
                .mapToInt(settlement -> io.github.lukvi.verdenworld.core.SettlementDemographics.populationForKind(settlement.kind()))
                .sum();
    }
    public static List<String> activeSettlementIds() {
        return SETTLEMENTS.stream().map(SettlementSpec::id).toList();
    }
    public static String kindForSettlement(String id) {
        return SETTLEMENTS.stream().filter(settlement -> settlement.id().equals(id))
                .findFirst().map(SettlementSpec::kind).orElse("sem povoamento");
    }
    public static int worldPopulation() {
        return SETTLEMENTS.stream().mapToInt(settlement -> io.github.lukvi.verdenworld.core.SettlementDemographics.populationForKind(settlement.kind())).sum();
    }
    public static int populationForSettlement(String id) {
        return SETTLEMENTS.stream().filter(settlement -> settlement.id().equals(id))
                .findFirst().map(settlement -> io.github.lukvi.verdenworld.core.SettlementDemographics.populationForKind(settlement.kind()))
                .orElse(0);
    }
    public static int settlementRadius(String id) {
        List<Entry> entries = inSettlement(id);
        int max = 0;
        for (Entry entry : entries) max = Math.max(max, Math.max(Math.abs(entry.offsetX()), Math.abs(entry.offsetZ())));
        return max;
    }
}
