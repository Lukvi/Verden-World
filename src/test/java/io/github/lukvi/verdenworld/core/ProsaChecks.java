package io.github.lukvi.verdenworld.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Todo o banco de prosa precisa carregar, fechar os caminhos e caber na tela. */
public final class ProsaChecks {
    private static final int LABEL = 36;

    public static void main(String[] args) {
        Prosa.Book book = Prosa.load();
        Set<String> marks = new HashSet<>();
        for (Prosa.Scene scene : book.scenes().values())
            for (Prosa.Node node : scene.nodes().values())
                for (Prosa.Choice choice : node.choices()) {
                    marks.addAll(choice.marks());
                    // Tomar um lado marca os dois moradores.
                    if (!choice.side().isEmpty()) marks.addAll(java.util.List.of("apoiou", "contrariou"));
                }
        Prosa.Context any = new Prosa.Context("GENTIL", "flerin", false, false, 60, "NONE", true, false,
                "a", 9, Map.of());
        long lines = 0;
        // "espera" é posta pelo serviço quando há uma entrega pendente com aquele morador.
        marks.add("espera");
        marks.add("lembra");
        // Cada resposta de um assunto pode virar lembrança.
        book.topics().keySet().forEach(id -> java.util.stream.IntStream.rangeClosed(1, 4)
                .forEach(i -> marks.add("disse." + id + "." + i)));
        for (Prosa.Scene scene : book.scenes().values())
            if (scene.kind().equals("chamado"))
                check(scene.nodes().get("inicio").lines().get(0).length() <= 60, "chamado longo: " + scene.id());
        for (Prosa.Topic topic : book.topics().values()) {
            check(topic.label().length() <= LABEL, "rótulo longo: " + topic.label());
            check(topic.answers().keySet().containsAll(Prosa.TEMPERS), "faltam temperamentos: " + topic.id());
            check(topic.followUps().size() == 4, "o assunto precisa de 4 respostas: " + topic.id());
            topic.followUps().forEach(c -> check(c.label().length() <= LABEL, "resposta longa: " + c.label()));
            Prosa.matches(topic.conditions(), any);
            lines += topic.answers().size() + topic.replies().size() + topic.followUps().size();
        }
        // Regra do mod: missão não usa item vanilla, e todo item citado tem modelo próprio.
        for (Prosa.Scene scene : book.scenes().values())
            for (Prosa.Node node : scene.nodes().values())
                for (Prosa.Choice c : node.choices())
                    for (Prosa.Item item : new Prosa.Item[] {c.take(), c.give()})
                        if (item != null) check(item.id().startsWith("verden_world:") && Prosa.class.getResource(
                                "/assets/verden_world/models/item/" + item.id().substring(13) + ".json") != null,
                                "item sem modelo do mod em " + scene.id() + ": " + item.id());
        for (Prosa.Scene scene : book.scenes().values()) {
            check(scene.title().length() <= LABEL, "título longo: " + scene.title());
            for (String condition : scene.conditions()) {
                String[] pair = condition.split("[=:]");
                if (Set.of("requer", "sem", "mesmo", "outro", "dias").contains(pair[0]) && !pair[1].startsWith("feito."))
                    check(marks.contains(pair[1]), scene.id() + " espera marca que ninguém põe: " + pair[1]);
            }
            Prosa.matches(scene.conditions(), any);
            Set<String> reached = new HashSet<>(Set.of("inicio"));
            for (Prosa.Node node : scene.nodes().values()) {
                check(!node.lines().isEmpty(), "nó mudo em " + scene.id());
                check(node.choices().size() <= 4, "escolhas demais em " + scene.id());
                check(node.choices().isEmpty() || node.choices().stream().anyMatch(c -> c.take() == null),
                        "falta saída sem item em " + scene.id());
                lines += node.lines().size() + node.choices().size();
                boolean trio = scene.kind().equals("roda");
                check(trio || node.lines().stream().noneMatch(l -> l.startsWith("&")), "segunda voz fora de roda: " + scene.id());
                check(trio || node.choices().stream().allMatch(c -> c.side().isEmpty()), "lado fora de roda: " + scene.id());
                check(node.choices().stream().allMatch(c -> Set.of("", "A", "B", "AB").contains(c.side())), "lado inválido: " + scene.id());
                for (Prosa.Choice c : node.choices()) {
                    check(c.label().length() <= LABEL, "escolha longa: " + c.label());
                    reached.add(c.target().isEmpty() ? "inicio" : c.target());
                }
            }
            check(reached.containsAll(scene.nodes().keySet()), "nó solto em " + scene.id());
            if (scene.kind().equals("romance"))
                check(scene.conditions().contains("romance") || scene.conditions().stream()
                        .anyMatch(c -> c.startsWith("laco=") && !c.contains("NONE")), "romance sem trava: " + scene.id());
        }
        for (int path = 0; path < 3; path++) play(book, path);
        long paths = Prosa.paths(book);
        check(paths >= 2000, "banco pequeno: " + paths);
        System.out.println("ProsaChecks: " + book.topics().size() + " assuntos, " + book.scenes().size()
                + " cenas, " + lines + " falas e escolhas, " + paths + " conversas possíveis.");
    }

    /** Joga os arcos do começo ao fim, para provar que nenhum passo fica sem saída. */
    private static void play(Prosa.Book book, int path) {
        Map<String, Prosa.Mark> marks = new HashMap<>();
        long day = 0;
        for (int turn = 0; turn < 80; turn++, day++) {
            for (Prosa.Scene scene : book.scenes().values()) {
                if (!Set.of("arco", "encargo", "eco", "final").contains(scene.kind())
                        || marks.containsKey("feito." + scene.id())) continue;
                String npc = "n-" + scene.id(), place = "flerin", temper = "GENTIL";
                for (String condition : scene.conditions()) {
                    String[] pair = condition.split("[=:]");
                    if (pair[0].equals("mesmo") && marks.containsKey(pair[1])) npc = marks.get(pair[1]).npc();
                    if (pair[0].equals("lugar")) place = pair[1].split(",")[0];
                    if (pair[0].equals("temp")) temper = pair[1].split(",")[0];
                }
                Prosa.Context c = new Prosa.Context(temper, place, scene.conditions().contains("noite"), false, 60,
                        "NONE", true, false, npc, day, marks);
                if (!Prosa.matches(scene.conditions(), c)) continue;
                Prosa.Node node = scene.nodes().get("inicio");
                while (node != null && !node.choices().isEmpty()) {
                    var forward = node.choices().stream().filter(x -> !x.postpone()).toList();
                    Prosa.Choice choice = forward.get(Math.min(path, forward.size() - 1));
                    for (String mark : choice.marks())
                        if (mark.startsWith("-")) marks.remove(mark.substring(1));
                        else marks.put(mark, new Prosa.Mark(npc, day));
                    node = choice.target().isEmpty() ? null : scene.nodes().get(choice.target());
                }
                marks.put("feito." + scene.id(), new Prosa.Mark(npc, day));
                Prosa.journal(book, marks, day);
            }
        }
        for (String end : new String[] {"a1.fim", "a2.fim", "a3.fim", "a4.fim", "a5.fim", "f.fim",
                "j.epilogo", "g.epilogo", "b.epilogo", "v.epilogo"})
            check(marks.containsKey(end), "arco sem como terminar no caminho " + path + ": " + end);
        check(Prosa.journal(book, marks, day).isEmpty(), "diário com sobra: " + Prosa.journal(book, marks, day));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
