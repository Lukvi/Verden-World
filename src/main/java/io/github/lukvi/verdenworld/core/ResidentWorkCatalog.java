package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 100 ações cotidianas: 20 ofícios com cinco períodos diários cada. */
public final class ResidentWorkCatalog {
    public record WorkActivity(String occupation, int phase, String action, String destination,
                               int offsetX, int offsetZ, boolean animate) { }
    private static final List<WorkActivity> ACTIVITIES = build();
    private static final Map<String, List<WorkActivity>> BY_OCCUPATION = index();
    private ResidentWorkCatalog() { }

    private static List<WorkActivity> build() {
        List<WorkActivity> out = new ArrayList<>();
        role(out, "Ferreiro", new String[]{"Acender a forja","Forjar ferramentas","Almoçar na praça","Reparar ferragens","Conversar com vizinhos"}, -12, 4);
        role(out, "Armeiro", new String[]{"Preparar a oficina","Montar armas","Negociar encomendas","Ajustar lâminas e cabos","Recolher-se em casa"}, -14, 5);
        role(out, "Alfaiate", new String[]{"Abrir a oficina de costura","Cortar tecidos","Comprar linhas e tinturas","Costurar encomendas","Visitar a praça"}, 12, 5);
        role(out, "Carpinteiro", new String[]{"Separar madeira","Aplainar tábuas","Entregar peças","Montar móveis e carroças","Recolher ferramentas"}, -8, 12);
        role(out, "Pedreiro", new String[]{"Inspecionar a obra","Assentar pedras","Pausa para refeição","Reparar muros","Encontrar a comunidade"}, 8, -14);
        role(out, "Padeiro", new String[]{"Preparar o forno","Assar pães","Vender fornadas","Preparar doces","Fechar a padaria"}, 15, -5);
        role(out, "Cozinheiro", new String[]{"Buscar ingredientes","Preparar o almoço","Servir refeições","Preparar o jantar","Descansar"}, 5, 15);
        role(out, "Agricultor", new String[]{"Verificar os campos","Semear e regar","Levar a colheita ao mercado","Colher e armazenar","Voltar para a família"}, 20, 18);
        role(out, "Criador de animais", new String[]{"Abrir os currais","Alimentar os animais","Trocar produtos","Limpar estábulos","Recolher os rebanhos"}, 22, -18);
        role(out, "Pescador", new String[]{"Preparar redes","Pescar nas águas próximas","Vender o pescado","Consertar redes","Descansar após a pesca"}, -22, 18);
        role(out, "Mercador", new String[]{"Organizar a banca","Atender compradores","Conferir estoque","Negociar mercadorias","Fechar a banca"}, 14, 14);
        role(out, "Escriba", new String[]{"Abrir o livro de registros","Copiar documentos","Levar avisos à praça","Registrar contratos","Guardar os manuscritos"}, -5, -18);
        role(out, "Bibliotecário", new String[]{"Abrir a biblioteca","Organizar estantes","Orientar visitantes","Catalogar volumes","Fechar a biblioteca"}, -16, -12);
        role(out, "Guarda", new String[]{"Assumir o posto","Patrulhar as ruas","Trocar turno","Patrulhar os portões","Retornar ao alojamento"}, 0, -24);
        role(out, "Mensageiro", new String[]{"Recolher correspondência","Entregar cartas","Consultar o quadro público","Levar notícias ao bairro","Voltar para casa"}, 4, -20);
        role(out, "Médico", new String[]{"Preparar o consultório","Atender pacientes","Repor suprimentos","Visitar enfermos","Encerrar atendimentos"}, 18, 8);
        role(out, "Herbalista", new String[]{"Colher ervas","Secar plantas","Vender preparados","Preparar unguentos","Guardar os frascos"}, -18, 20);
        role(out, "Estalajadeiro", new String[]{"Abrir a estalagem","Preparar quartos","Servir o almoço","Receber viajantes","Encerrar a hospedaria"}, 20, 2);
        role(out, "Joalheiro", new String[]{"Separar gemas","Lapidar pedras","Negociar peças","Montar adornos","Guardar ferramentas"}, -20, -8);
        role(out, "Curtidor", new String[]{"Preparar tanques","Tratar couros","Trocar couro por mantimentos","Secar e dobrar peles","Limpar a oficina"}, 24, 10);
        return List.copyOf(out);
    }

    private static void role(List<WorkActivity> out, String occupation, String[] actions, int x, int z) {
        if (actions.length != 5) throw new IllegalArgumentException("Cinco ações por ofício");
        String[] destinations = {"work", "work", "market", "work", "square"};
        if (occupation.equals("Guarda") || occupation.equals("Mensageiro")) {
            destinations = new String[]{"work", "patrol", "square", "patrol", "home"};
        } else if (occupation.equals("Agricultor") || occupation.equals("Criador de animais")
                || occupation.equals("Pescador") || occupation.equals("Mineiro")) {
            destinations = new String[]{"work", "work", "market", "work", "home"};
        } else if (occupation.equals("Mercador") || occupation.equals("Padeiro")
                || occupation.equals("Estalajadeiro")) {
            destinations = new String[]{"market", "market", "market", "work", "home"};
        } else if (occupation.equals("Escriba") || occupation.equals("Bibliotecário")) {
            destinations = new String[]{"work", "work", "square", "work", "home"};
        }
        for (int phase = 0; phase < 5; phase++) {
            boolean animate = phase == 0 || phase == 1 || phase == 3;
            out.add(new WorkActivity(occupation, phase, actions[phase], destinations[phase],
                    x + (phase % 2 == 0 ? 0 : 2), z + (phase % 2 == 0 ? 0 : -2), animate));
        }
    }

    private static Map<String, List<WorkActivity>> index() {
        Map<String, List<WorkActivity>> map = new HashMap<>();
        for (WorkActivity a : ACTIVITIES)
            map.computeIfAbsent(key(a.occupation()), ignored -> new ArrayList<>()).add(a);
        map.replaceAll((k, v) -> List.copyOf(v));
        return Map.copyOf(map);
    }
    private static String key(String s) { return s.trim().toLowerCase(Locale.ROOT); }
    public static WorkActivity activityFor(String occupation, int phase) {
        List<WorkActivity> list = BY_OCCUPATION.get(key(occupation));
        return list == null || phase < 0 || phase >= 5 ? null : list.get(phase);
    }
    public static List<WorkActivity> all() { return ACTIVITIES; }
    public static int size() { return ACTIVITIES.size(); }
    public static int occupationCount() { return BY_OCCUPATION.size(); }
}