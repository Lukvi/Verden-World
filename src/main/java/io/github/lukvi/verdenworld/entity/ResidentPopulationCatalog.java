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
    private static final List<Entry> ENTRIES = build();

    private ResidentPopulationCatalog() { }

    private static List<Entry> build() {
        List<Entry> entries = new ArrayList<>(100);
        for (int town = 0; town < SETTLEMENT_IDS.length; town++) {
            for (int person = 0; person < 10; person++) {
                int index = town * 10 + person;
                String id = "resident_" + SETTLEMENT_IDS[town] + "_" + String.format(java.util.Locale.ROOT, "%02d", person + 1);
                String name = NAMES[town][person];
                String occupation = OCCUPATIONS[town][person];
                String skinName = switch (index % 3) {
                    case 0 -> "amalia";
                    case 1 -> "tomas";
                    default -> "ivo";
                };
                ResidentProfile profile = new ResidentProfile(
                        id,
                        name,
                        VerdenWorldMod.id("textures/entity/residents/" + skinName + ".png"),
                        occupation,
                        TEMPERAMENTS[index % TEMPERAMENTS.length],
                        INTERESTS[(index * 3 + town) % INTERESTS.length],
                        "Conversa a partir de sua rotina como " + occupation.toLowerCase(java.util.Locale.ROOT) + ".",
                        "Olá! Trabalho como " + occupation.toLowerCase(java.util.Locale.ROOT)
                                + " por aqui em " + SETTLEMENT_NAMES[town] + ".",
                        "Que bom encontrar você novamente. O trabalho de " + occupation.toLowerCase(java.util.Locale.ROOT)
                                + " continua por aqui em " + SETTLEMENT_NAMES[town] + "."
                );
                int[] offset = OFFSETS[person];
                entries.add(new Entry(profile, SETTLEMENT_IDS[town], offset[0], offset[1]));
            }
        }
        if (entries.size() != 100) throw new IllegalStateException("O catálogo populacional deve ter 100 habitantes.");
        return List.copyOf(entries);
    }

    public static List<Entry> entries() { return ENTRIES; }

    public static List<ResidentProfile> profiles() {
        return ENTRIES.stream().map(Entry::profile).toList();
    }

    public static List<Entry> inSettlement(String settlementId) {
        return ENTRIES.stream().filter(entry -> entry.settlementId().equals(settlementId)).toList();
    }

    public static ResidentProfile find(String id) {
        return ENTRIES.stream().map(Entry::profile).filter(profile -> profile.id().equals(id)).findFirst().orElse(null);
    }

    public static int size() { return ENTRIES.size(); }
}
