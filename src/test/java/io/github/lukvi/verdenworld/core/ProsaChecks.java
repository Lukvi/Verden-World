package io.github.lukvi.verdenworld.core;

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
                for (Prosa.Choice choice : node.choices()) marks.addAll(choice.marks());
        Prosa.Context any = new Prosa.Context("GENTIL", "flerin", false, false, 60, "NONE", true, false,
                "a", 9, Map.of());
        long lines = 0;
        for (Prosa.Topic topic : book.topics().values()) {
            check(topic.label().length() <= LABEL, "rótulo longo: " + topic.label());
            check(topic.answers().keySet().containsAll(Prosa.TEMPERS), "faltam temperamentos: " + topic.id());
            check(topic.followUps().size() == 4, "o assunto precisa de 4 respostas: " + topic.id());
            topic.followUps().forEach(c -> check(c.label().length() <= LABEL, "resposta longa: " + c.label()));
            Prosa.matches(topic.conditions(), any);
            lines += topic.answers().size() + topic.replies().size() + topic.followUps().size();
        }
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
        long paths = Prosa.paths(book);
        check(paths >= 2000, "banco pequeno: " + paths);
        System.out.println("ProsaChecks: " + book.topics().size() + " assuntos, " + book.scenes().size()
                + " cenas, " + lines + " falas e escolhas, " + paths + " conversas possíveis.");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
