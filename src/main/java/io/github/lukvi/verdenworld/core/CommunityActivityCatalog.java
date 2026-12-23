package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Mil atividades comunitárias rotativas para os habitantes.
 * São ganchos de rotina/conversa da adaptação Minecraft; não acrescentam fatos ao cânone.
 */
public final class CommunityActivityCatalog {
    public enum Pillar {
        HOME, SOCIETY, CITY, ECONOMY, EXPLORATION,
        COMBAT, MAGIC, KNOWLEDGE, COZY, EVENTS
    }

    public record Activity(String id, Pillar pillar, String scene, String action,
                           String destination, String description, int rotationIndex) { }

    private record Spec(Pillar pillar, String[] scenes, String[] actions, String[] destinations) { }

    private static final List<Spec> SPECS = List.of(
        spec(Pillar.HOME,
            new String[]{"cozinha","quarto","despensa","pátio","lavanderia","sala comum","horta doméstica","telhado","oficina caseira","entrada da casa"},
            new String[]{"preparar uma refeição simples","organizar roupas e cobertas","conferir os mantimentos","varrer e arrumar o espaço","reparar um objeto de uso diário","separar lenha para a noite","cuidar das plantas em vasos","limpar ferramentas domésticas","preparar o quarto para visitas","anotar o que falta comprar"},
            new String[]{"home","home","home","home","home","home","home","home","home","home"}),
        spec(Pillar.SOCIETY,
            new String[]{"praça","fonte pública","banco da rua","pátio comunitário","salão de encontros","ponte principal","jardim público","entrada da vila","largo do poço","varanda da estalagem"},
            new String[]{"cumprimentar os vizinhos","levar notícias a outra família","ajudar alguém com uma carga","convidar moradores para conversar","mediar um pequeno desentendimento","acompanhar uma pessoa idosa","organizar uma visita","acolher recém-chegados","compartilhar histórias locais","verificar se alguém precisa de ajuda"},
            new String[]{"square","square","square","square","square","square","square","square","square","square"}),
        spec(Pillar.CITY,
            new String[]{"forja","alfaiataria","carpintaria","biblioteca","templo","estábulo","lavanderia pública","mercado coberto","casa de cura","posto de guarda"},
            new String[]{"limpar e preparar a bancada","separar ferramentas por tamanho","repor materiais de trabalho","verificar encomendas pendentes","organizar o espaço para clientes","reparar um equipamento de uso comum","registrar entradas e saídas","preparar o local para o próximo turno","conferir a segurança do estabelecimento","ajudar um aprendiz a praticar"},
            new String[]{"workshop","workshop","workshop","library","temple","stable","square","market","clinic","guard_post"}),
        spec(Pillar.ECONOMY,
            new String[]{"banca de alimentos","armazém","balcão de encomendas","caravana","doca de carga","oficina de produção","feira semanal","depósito de ferramentas","cooperativa agrícola","balcão de trocas"},
            new String[]{"contar o estoque disponível","negociar um preço justo","preparar uma encomenda","embalar mercadorias frágeis","registrar uma entrega","comparar a qualidade dos produtos","separar mercadorias para transporte","repor os itens mais procurados","calcular o custo dos materiais","procurar um fornecedor local"},
            new String[]{"market","warehouse","market","caravan","port","workshop","market","warehouse","farm","market"}),
        spec(Pillar.EXPLORATION,
            new String[]{"marco da estrada","trilha da floresta","margem do rio","entrada de caverna","acampamento antigo","mirante","ruínas","cruzamento de caminhos","posto de viajantes","passagem na montanha"},
            new String[]{"conferir marcas de trilha","registrar uma mudança no caminho","recolher amostras seguras","procurar sinais de viajantes","atualizar um mapa de viagem","verificar um abrigo abandonado","observar rastros sem persegui-los","marcar um ponto de água","preparar provisões para uma expedição","relatar uma descoberta à comunidade"},
            new String[]{"road","trail","river","cave","camp","overlook","ruins","road","inn","mountain_pass"}),
        spec(Pillar.COMBAT,
            new String[]{"pátio de treino","muralha","portão da cidade","campo de patrulha","arsenal","arena de treino","posto avançado","ponte vigiada","alvo de arquearia","sala de equipamento"},
            new String[]{"praticar uma sequência de golpes","inspecionar o estado da armadura","treinar defesa com escudo","revisar os sinais de patrulha","afiar e limpar uma arma","praticar deslocamento e esquiva","organizar turnos de vigia","treinar combate em dupla","conferir os alvos de treino","registrar lições de uma patrulha"},
            new String[]{"training_yard","wall","gate","patrol","armory","arena","outpost","bridge","archery_range","armory"}),
        spec(Pillar.MAGIC,
            new String[]{"sala de estudos arcanos","círculo de prática","observatório","santuário","arquivo de grimórios","jardim de reagentes","câmara de foco","pátio silencioso","mesa de runas","sala do mestre"},
            new String[]{"revisar o controle de Aura","praticar uma técnica já aprendida","organizar componentes conhecidos","anotar o resultado de um exercício","limpar instrumentos de estudo","comparar anotações de feitiços","preparar um espaço seguro de treino","meditar antes de uma prática","revisar os limites de uma habilidade","discutir uma técnica com o mestre"},
            new String[]{"arcane_hall","training_circle","observatory","temple","library","garden","arcane_hall","square","workshop","arcane_hall"}),
        spec(Pillar.KNOWLEDGE,
            new String[]{"biblioteca","escritório do escriba","sala de mapas","arquivo histórico","mesa de encadernação","escola local","observatório","sala de leitura","arquivo de bestiário","coleção de artefatos"},
            new String[]{"copiar um trecho de referência","catalogar um livro devolvido","restaurar uma página danificada","comparar duas fontes antigas","atualizar um mapa anotado","organizar materiais de aula","registrar observações do céu","preparar uma leitura pública","classificar relatos de criaturas","descrever um artefato sem alterar sua origem"},
            new String[]{"library","scribe","map_room","archive","workshop","school","observatory","library","archive","museum"}),
        spec(Pillar.COZY,
            new String[]{"horta","pomar","galinheiro","margem de pesca","cozinha comunitária","jardim de flores","estufa","curral","pomar de frutas silvestres","canteiro de ervas"},
            new String[]{"regar uma fileira de plantas","colher apenas o que amadureceu","alimentar os animais","reparar uma rede de pesca","preparar uma receita familiar","plantar flores sazonais","separar sementes para o próximo ciclo","escovar e cuidar de um animal","recolher frutos caídos","secar ervas para uso culinário"},
            new String[]{"farm","orchard","stable","river","kitchen","garden","greenhouse","stable","orchard","garden"}),
        spec(Pillar.EVENTS,
            new String[]{"praça em dia de feira","salão de celebração","largo das lanternas","pátio de ofícios","chegada de viajantes","cozinha de festival","palco comunitário","bancas de artesãos","ponto de encontro","rua decorada"},
            new String[]{"montar uma banca para o evento","preparar decoração reutilizável","acender lanternas ao anoitecer","exibir um trabalho artesanal","orientar visitantes recém-chegados","preparar porções para compartilhar","organizar apresentações locais","ajudar artesãos a expor produtos","divulgar a programação do dia","recolher e guardar os materiais depois"},
            new String[]{"market","square","square","square","road","kitchen","square","market","square","square"})
    );

    private static final List<Activity> ALL = build();
    private static final Map<Pillar, List<Activity>> BY_PILLAR = index();

    private CommunityActivityCatalog() { }

    private static Spec spec(Pillar pillar, String[] scenes, String[] actions, String[] destinations) {
        if (scenes.length != 10 || actions.length != 10 || destinations.length != 10)
            throw new IllegalArgumentException("Cada pilar precisa de dez cenas, ações e destinos");
        return new Spec(pillar, scenes.clone(), actions.clone(), destinations.clone());
    }

    private static List<Activity> build() {
        List<Activity> out = new ArrayList<>(1_000);
        for (Spec spec : SPECS) {
            for (int scene = 0; scene < 10; scene++) {
                for (int action = 0; action < 10; action++) {
                    String id = spec.pillar().name().toLowerCase(Locale.ROOT)
                            + "_" + (scene + 1) + "_" + (action + 1);
                    String description = spec.actions()[action] + " em " + spec.scenes()[scene];
                    out.add(new Activity(id, spec.pillar(), spec.scenes()[scene],
                            spec.actions()[action], spec.destinations()[scene], description,
                            scene * 10 + action));
                }
            }
        }
        return List.copyOf(out);
    }

    private static Map<Pillar, List<Activity>> index() {
        Map<Pillar, List<Activity>> map = new EnumMap<>(Pillar.class);
        for (Activity activity : ALL)
            map.computeIfAbsent(activity.pillar(), ignored -> new ArrayList<>()).add(activity);
        map.replaceAll((pillar, activities) -> List.copyOf(activities));
        return Map.copyOf(map);
    }

    public static List<Activity> all() { return ALL; }
    public static List<Activity> forPillar(Pillar pillar) { return BY_PILLAR.getOrDefault(pillar, List.of()); }
    public static int size() { return ALL.size(); }

    /** Seleciona uma tarefa estável por morador/dia, sem aleatoriedade ou estado global. */
    public static Activity forResident(String residentId, String occupation, long day) {
        if (residentId == null || residentId.isBlank() || occupation == null || day < 0)
            throw new IllegalArgumentException("Identidade, ofício e dia são obrigatórios");
        Pillar pillar = pillarForOccupation(occupation);
        List<Activity> activities = forPillar(pillar);
        int index = Math.floorMod(residentId.hashCode() + (int) Math.floorMod(day, 100L), activities.size());
        return activities.get(index);
    }

    public static Pillar pillarForOccupation(String occupation) {
        String value = occupation.toLowerCase(Locale.ROOT);
        if (contains(value, "mago", "feitice", "arcan", "brux", "encant")) return Pillar.MAGIC;
        if (contains(value, "guarda", "soldado", "cavale", "mercen", "patrul")) return Pillar.COMBAT;
        if (contains(value, "explor", "cartóg", "rastread", "caçador", "batedor")) return Pillar.EXPLORATION;
        if (contains(value, "bibliotec", "escrib", "professor", "erudito", "copist")) return Pillar.KNOWLEDGE;
        if (contains(value, "merc", "comerci", "caravan", "banque", "negoci")) return Pillar.ECONOMY;
        if (contains(value, "ferreiro", "carpinte", "alfai", "oleiro", "artes", "pedreir", "construt")) return Pillar.CITY;
        if (contains(value, "agric", "fazend", "pesc", "cozin", "criador", "jardine", "herbal", "tratador")) return Pillar.COZY;
        if (contains(value, "estalaj", "domést", "empregad", "lavadeir")) return Pillar.HOME;
        if (contains(value, "sacerd", "sacrist", "mensage", "diplom", "curande")) return Pillar.SOCIETY;
        return Pillar.EVENTS;
    }

    private static boolean contains(String value, String... fragments) {
        for (String fragment : fragments) if (value.contains(fragment)) return true;
        return false;
    }

    public static boolean hasUniqueIds() {
        Set<String> ids = new HashSet<>();
        for (Activity activity : ALL) if (!ids.add(activity.id())) return false;
        return true;
    }
}
