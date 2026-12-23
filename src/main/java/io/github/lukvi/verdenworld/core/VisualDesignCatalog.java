package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Catálogo de briefs de produção visual; não representa assets já renderizados. */
public final class VisualDesignCatalog {
    public static final int TOTAL = 1000;
    public static final String SPECIFICATION_ONLY = "SPECIFICATION_ONLY";
    public static final class Entry {
        private final String id, category, categoryLabel, subject, treatment, treatmentLabel, brief;
        private Entry(String id,String category,String categoryLabel,String subject,String treatment,String treatmentLabel,String brief){
            this.id=id;this.category=category;this.categoryLabel=categoryLabel;this.subject=subject;this.treatment=treatment;this.treatmentLabel=treatmentLabel;this.brief=brief;
        }
        public String id(){return id;} public String category(){return category;} public String categoryLabel(){return categoryLabel;}
        public String subject(){return subject;} public String treatment(){return treatment;} public String treatmentLabel(){return treatmentLabel;}
        public String brief(){return brief;} public String status(){return SPECIFICATION_ONLY;}
    }
    private static final Map<String,List<String>> SUBJECTS = subjects();
    private static final String[] TREATMENTS={"material","silhouette","detail","motion","lighting"};
    private static final String[] TREATMENT_LABELS={"Materiais e superfícies","Silhueta e proporção","Detalhes e acabamento","Movimento e animação","Luz e atmosfera"};
    private static final String[] BRIEFS={
        "textura com variação de desgaste, relevo legível e resposta coerente à luz",
        "silhueta reconhecível à distância, proporções consistentes e leitura clara em movimento",
        "ornamentos funcionais, costuras, ferragens, inscrições e microdetalhes sem poluir a forma",
        "animação em ciclos naturais, transições suaves e resposta ao ambiente ou à interação",
        "sombreamento contextual, reflexos moderados, profundidade e integração com o ambiente"
    };
    private static final List<Entry> ENTRIES=build();
    private VisualDesignCatalog(){}
    private static Map<String,List<String>> subjects(){
        Map<String,List<String>> m=new LinkedHashMap<>();
        m.put("ARCHITECTURE", List.of("fachada de casa de pedra", "fachada de casa enxaimel", "fachada de casa de madeira", "fachada de mansão nobre", "fachada de hospedaria", "fachada de ferraria", "fachada de alfaiataria", "fachada de templo", "fachada de armazém", "fachada de torre de vigia"));
        m.put("INTERIORS", List.of("sala de estar familiar", "cozinha camponesa", "quarto de casal", "quarto infantil", "salão de hospedaria", "balcão de mercado", "oficina de ferreiro", "biblioteca de academia", "cripta antiga", "gabinete de mestre"));
        m.put("STREETS", List.of("rua residencial estreita", "avenida comercial", "beco de serviço", "praça central", "mercado ao ar livre", "ponte de pedra", "escadaria urbana", "rua de porto", "estrada rural", "pátio de castelo"));
        m.put("NATURE", List.of("carvalho antigo", "bétula de bosque", "pinheiro nevado", "salgueiro ribeirinho", "árvore de folhas rubras", "arbusto de frutos", "campo de flores", "samambaia de sombra", "fungo de caverna", "vegetação de pântano"));
        m.put("TERRAIN", List.of("encosta gramada", "colina rochosa", "falésia costeira", "duna de areia", "margem de rio", "leito de riacho", "solo pantanoso", "trilha montanhosa", "clareira florestal", "caverna calcária"));
        m.put("WEATHER", List.of("chuva fina", "temporal distante", "nevasca", "neblina matinal", "bruma de rio", "vento em campo aberto", "poeira de estrada", "calor sobre pedra", "geada matinal", "nuvens carregadas"));
        m.put("LIGHTING", List.of("luz de janela ao amanhecer", "luz dourada do entardecer", "luz fria da lua", "lamparina de óleo", "vela em candelabro", "braseiro de ferraria", "luz de vitral", "facho de tocha", "luz mágica ambiente", "luz de tempestade"));
        m.put("SKY", List.of("céu limpo de verão", "céu de inverno", "aurora distante", "crepúsculo violeta", "nascer do sol", "pôr do sol costeiro", "céu estrelado", "lua entre nuvens", "horizonte de montanhas", "horizonte marítimo"));
        m.put("MAGIC", List.of("runa de fogo", "runa de água", "runa de terra", "runa de vento", "selo de cura", "círculo de invocação", "glifo de proteção", "foco de aura", "portal arcano", "resíduo de feitiço"));
        m.put("COMBAT_VFX", List.of("impacto de espada", "choque de escudo", "golpe de martelo", "estocada de lança", "aparada perfeita", "esquiva rápida", "ferida mágica", "onda de choque", "projétil elemental", "explosão de aura"));
        m.put("CREATURES", List.of("lobo selvagem", "urso das montanhas", "corvo", "veado da floresta", "javali", "aranha de caverna", "criatura espectral", "licantropo", "serpente", "golem antigo"));
        m.put("NPC_APPEARANCE", List.of("camponês adulto", "criança de aldeia", "mercadora viajante", "ferreiro experiente", "guarda de muralha", "marinheiro de porto", "estudante de magia", "erudito idoso", "curandeira local", "nobre da capital"));
        m.put("CLOTHING", List.of("túnica de linho", "manto de lã", "vestido camponês", "roupa de mercador", "uniforme de guarda", "avental de ferreiro", "manto acadêmico", "roupa de marinheiro", "capa de viagem", "traje cerimonial"));
        m.put("ARMOR", List.of("cota de malha", "peitoral de placas", "gibão acolchoado", "elmo aberto", "elmo fechado", "ombreiras", "manoplas", "grevas", "escudo torre", "armadura cerimonial"));
        m.put("WEAPONS", List.of("espada longa", "espada curta", "rapieira", "sabre", "machado de batalha", "martelo de guerra", "maça", "alabarda", "arco longo", "besta"));
        m.put("TOOLS", List.of("martelo de ferreiro", "bigorna", "serrote de carpinteiro", "enxada", "foice", "vara de pesca", "agulha de costura", "frasco de alquimia", "pena de escrita", "bússola antiga"));
        m.put("VEHICLES", List.of("carroça de carga", "carruagem de passageiros", "carro de mão", "trenó", "carroça de feno", "carroça mercante", "liteira", "carro de guarda", "caravana", "arreio de cavalo"));
        m.put("SHIPS", List.of("barco de pesca", "barco à vela", "navio mercante", "barca fluvial", "bote de porto", "navio de cabotagem", "cais de madeira", "guindaste portuário", "vela remendada", "convés de tripulação"));
        m.put("UI", List.of("painel principal", "ficha de personagem", "barra de aura", "atalhos de habilidades", "janela de inventário", "painel de comércio", "painel de missões", "mapa regional", "diário de eventos", "janela de diálogo"));
        m.put("BOOKS_RELICS", List.of("grimório arcano", "página de conhecimento", "manuscrito antigo", "carta selada", "contrato amassado", "tábua de Casthiel", "relíquia de templo", "mapa de pergaminho", "livro de registros", "diário de viagem"));
        m.put("FURNITURE", List.of("mesa de carvalho", "cadeira de palha", "cama com dossel", "baú de viagem", "estante de livros", "banco de praça", "barril de mantimentos", "candelabro de ferro", "tapete tecido", "biombo de madeira"));
        return Collections.unmodifiableMap(m);
    }
    private static List<Entry> build(){
        List<Entry> out=new ArrayList<>(TOTAL); int n=1;
        for(var group:SUBJECTS.entrySet()){
            for(String subject:group.getValue()){
                for(int i=0;i<TREATMENTS.length;i++){
                    String id=group.getKey().toLowerCase(Locale.ROOT)+"_"+String.format(Locale.ROOT,"%04d",n++);
                    String brief=subject+": "+BRIEFS[i]+". "+TREATMENT_LABELS[i]+" aplicado especificamente a "+subject+".";
                    out.add(new Entry(id,group.getKey(),categoryLabel(group.getKey()),subject,TREATMENTS[i],TREATMENT_LABELS[i],brief));
                }
            }
        }
        return Collections.unmodifiableList(out);
    }
    private static String categoryLabel(String key) {
        return switch (key) {
            case "ARCHITECTURE" -> "Arquitetura";
            case "INTERIORS" -> "Interiores";
            case "STREETS" -> "Ruas e praças";
            case "NATURE" -> "Natureza";
            case "TERRAIN" -> "Terreno e geologia";
            case "WEATHER" -> "Clima e atmosfera";
            case "LIGHTING" -> "Iluminação";
            case "SKY" -> "Céu e horizonte";
            case "MAGIC" -> "Magia";
            case "COMBAT_VFX" -> "Efeitos de combate";
            case "CREATURES" -> "Criaturas";
            case "NPC_APPEARANCE" -> "Aparência de habitantes";
            case "CLOTHING" -> "Roupas e tecidos";
            case "ARMOR" -> "Armaduras";
            case "WEAPONS" -> "Armas";
            case "TOOLS" -> "Ferramentas e ofícios";
            case "VEHICLES" -> "Veículos terrestres";
            case "SHIPS" -> "Embarcações";
            case "UI" -> "Interface e HUD";
            case "BOOKS_RELICS" -> "Livros e relíquias";
            case "FURNITURE" -> "Mobiliário e decoração";
            default -> key;
        };
    }
    public static List<Entry> all(){return ENTRIES;}
    public static List<Entry> inCategory(String category){
        if(category==null)return List.of(); String key=category.trim().toUpperCase(Locale.ROOT);
        return ENTRIES.stream().filter(e->e.category().equals(key)).toList();
    }
    public static Entry byId(String id){
        if(id==null||id.isBlank())return null; String key=id.trim().toLowerCase(Locale.ROOT);
        return ENTRIES.stream().filter(e->e.id().equals(key)).findFirst().orElse(null);
    }
}
