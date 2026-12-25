package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 100 tarefas domésticas rotativas: cinco atividades para cada um de vinte ofícios. */
public final class HouseholdActivityCatalog {
    public record Activity(String occupation, int rotation, String action) { }
    private static final List<Activity> ALL = build();
    private static final Map<String,List<Activity>> INDEX = index();
    private HouseholdActivityCatalog() { }
    private static List<Activity> build() {
        List<Activity> out = new ArrayList<>();
        add(out,"Ferreiro","Afiar ferramentas de uso doméstico","Reparar a tranca da porta","Ajustar dobradiças","Preparar ganchos para utensílios","Guardar carvão e ferramentas");
        add(out,"Armeiro","Limpar e guardar equipamentos","Revisar fivelas e correias","Organizar o suporte de armas","Reparar uma bainha","Separar peças para manutenção");
        add(out,"Alfaiate","Remendar roupas da família","Dobrar tecidos limpos","Separar roupas para lavar","Reparar uma cortina","Organizar linhas e agulhas");
        add(out,"Carpinteiro","Consertar um banco da casa","Ajustar a mesa de refeições","Reparar uma gaveta","Organizar lenha para o fogão","Lixar uma peça de madeira");
        add(out,"Pedreiro","Verificar pequenas rachaduras","Limpar a entrada da casa","Repor pedras soltas no caminho","Revisar a lareira","Guardar ferramentas de alvenaria");
        add(out,"Padeiro","Preparar massa para o dia seguinte","Guardar farinha em local seco","Limpar a bancada da cozinha","Separar lenha para o forno","Dividir pão com os vizinhos");
        add(out,"Cozinheiro","Preparar uma refeição simples","Lavar panelas e utensílios","Guardar os ingredientes","Preparar caldo para amanhã","Organizar a despensa");
        add(out,"Agricultor","Separar sementes para o plantio","Reparar cestos de colheita","Guardar ferramentas do campo","Preparar alimentos da família","Verificar o armazenamento de grãos");
        add(out,"Criador de animais","Preparar ração para a manhã","Limpar botas e aventais","Reparar uma pequena cerca","Separar lã e couro","Guardar baldes e escovas");
        add(out,"Pescador","Remendar uma rede em casa","Limpar e guardar anzóis","Preparar iscas para amanhã","Secar roupas de trabalho","Organizar cestos de pescado");
        add(out,"Mercador","Conferir os pequenos gastos da casa","Separar mercadorias para amanhã","Guardar moedas e recibos","Embalar uma encomenda","Organizar caixas vazias");
        add(out,"Escriba","Atualizar o livro doméstico","Escrever uma carta para parentes","Organizar papéis e pergaminhos","Anotar despesas da semana","Ler notícias recebidas");
        add(out,"Bibliotecário","Ler com os familiares","Reparar a capa de um livro","Organizar volumes da casa","Copiar uma receita ou anotação","Guardar livros emprestados");
        add(out,"Guarda","Revisar botas e equipamento","Preparar a refeição do turno","Limpar uma lanterna","Guardar o uniforme","Verificar a fechadura da casa");
        add(out,"Mensageiro","Organizar cartas recebidas","Preparar a bolsa de entregas","Escrever uma mensagem familiar","Separar mapas e rotas","Conferir recados para amanhã");
        add(out,"Médico","Organizar um pequeno estojo de cuidados","Preparar compressas limpas","Repor ervas e ataduras","Lavar instrumentos","Anotar orientações para pacientes");
        add(out,"Herbalista","Secar ervas para uso doméstico","Organizar frascos e folhas","Preparar um unguento simples","Separar plantas para infusão","Revisar o pequeno jardim");
        add(out,"Estalajadeiro","Preparar roupas de cama","Conferir a limpeza dos quartos","Organizar mantimentos da casa","Reparar uma vela ou lamparina","Anotar reservas do dia seguinte");
        add(out,"Joalheiro","Limpar ferramentas delicadas","Guardar gemas e metais","Reparar um fecho de adorno","Organizar pequenas caixas","Polir uma peça familiar");
        add(out,"Curtidor","Tratar uma peça de couro doméstica","Limpar e guardar avental","Reparar uma correia","Organizar raspadores e moldes","Estender couro para secagem");
        return List.copyOf(out);
    }
    private static void add(List<Activity> out,String occupation,String... actions) {
        if(actions.length!=5) throw new IllegalArgumentException("Cinco tarefas domésticas por ofício");
        for(int i=0;i<5;i++) out.add(new Activity(occupation,i,actions[i]));
    }
    private static Map<String,List<Activity>> index() {
        Map<String,List<Activity>> map=new HashMap<>();
        for(Activity a:ALL) map.computeIfAbsent(key(a.occupation()),ignored->new ArrayList<>()).add(a);
        map.replaceAll((k,v)->List.copyOf(v));
        return Map.copyOf(map);
    }
    private static String key(String value) { return value.trim().toLowerCase(Locale.ROOT); }
    public static Activity forResident(String occupation,long day,int memberIndex) {
        String normalized=key(occupation);
        List<Activity> list=INDEX.get(normalized);
        if(list==null) {
            String fallback = normalized.contains("ferre") || normalized.contains("armeir") || normalized.contains("sapateir") || normalized.contains("oleir") || normalized.contains("tecel") ? "ferreiro"
                    : normalized.contains("carpint") || normalized.contains("carroceir") || normalized.contains("construtor") ? "carpinteiro"
                    : normalized.contains("pedreir") || normalized.contains("mineir") ? "pedreiro"
                    : normalized.contains("padeir") ? "padeiro"
                    : normalized.contains("cozin") || normalized.contains("estalaj") ? "cozinheiro"
                    : normalized.contains("agric") || normalized.contains("criador") || normalized.contains("tratador") ? "agricultor"
                    : normalized.contains("pesc") || normalized.contains("marin") || normalized.contains("barqueir") || normalized.contains("estivad") || normalized.contains("redes") ? "pescador"
                    : normalized.contains("merc") || normalized.contains("comerci") || normalized.contains("capit") ? "mercador"
                    : normalized.contains("guarda") || normalized.contains("soldado") ? "guarda"
                    : normalized.contains("escrib") || normalized.contains("copist") || normalized.contains("erudito") || normalized.contains("astr") || normalized.contains("aprendiz") ? "escriba"
                    : normalized.contains("bibliotec") || normalized.contains("encadern") ? "bibliotecário"
                    : normalized.contains("medic") || normalized.contains("curandeir") ? "médico"
                    : normalized.contains("herbal") || normalized.contains("coletor") ? "herbalista"
                    : normalized.contains("joalh") || normalized.contains("cartógrafo") || normalized.contains("artesão") ? "joalheiro"
                    : normalized.contains("curt") || normalized.contains("caçador") || normalized.contains("rastreador") ? "curtidor"
                    : "carpinteiro";
            list=INDEX.get(fallback);
        }
        return list.get(Math.floorMod((int)(day+memberIndex),5));
    }
    public static List<Activity> all() { return ALL; }
    public static int size() { return ALL.size(); }
}
