package io.github.lukvi.verdenworld.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Banco de prosa: assuntos, histórias, romance e missões em arquivos de texto.
 * Java puro; o formato está em docs/BANCO_DE_PROSA.md.
 */
public final class Prosa {
    public static final List<String> FILES = List.of("assuntos_vida", "assuntos_mundo", "assuntos_lugares",
            "historias", "romance", "missoes",
            "saudacoes", "ecos", "enigmas", "final", "rodas", "chamados", "lembrancas", "tramas", "ostrel");
    public static final List<String> TEMPERS =
            List.of("CORAJOSO", "CAUTELOSO", "GENTIL", "RANZINZA", "CURIOSO", "BRINCALHAO");
    public static final int DAILY_GAIN = 6;

    public record Item(String id, int amount) { }

    public record Choice(String label, String target, int gain, List<String> marks, Item take, Item give,
                         int monters, int xp, boolean postpone, String side) { }

    public record Node(List<String> lines, List<Choice> choices) { }

    /** @param conditions pares {@code chave=valor} ou palavras soltas, todos obrigatórios. */
    public record Scene(String id, String kind, String title, List<String> conditions, Map<String, Node> nodes) { }

    public record Topic(String id, String label, List<String> conditions, Map<String, String> answers,
                        List<Choice> followUps, List<String> replies) { }

    public record Mark(String npc, long day) { }

    /** Tudo o que decide se uma cena cabe agora. */
    public record Context(String temper, String place, boolean night, boolean rain, int affinity, String bond,
                          boolean romanceable, boolean taken, String npc, long day, Map<String, Mark> marks) { }

    public record Book(Map<String, Topic> topics, Map<String, Scene> scenes) { }

    private Prosa() { }

    public static Book load() {
        Map<String, Topic> topics = new LinkedHashMap<>();
        Map<String, Scene> scenes = new LinkedHashMap<>();
        for (String file : FILES) {
            String path = "/verden_world/prosa/" + file + ".prosa";
            try (InputStream in = Prosa.class.getResourceAsStream(path)) {
                if (in == null) throw new IllegalStateException("prosa ausente: " + path);
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                parse(file, reader.lines().toList(), topics, scenes);
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
        }
        return new Book(topics, scenes);
    }

    static void parse(String file, List<String> lines, Map<String, Topic> topics, Map<String, Scene> scenes) {
        Topic topic = null;
        Scene scene = null;
        Node node = null;
        List<String> shared = List.of();
        int number = 0;
        for (String raw : lines) {
            number++;
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("//")) continue;
            String where = file + ":" + number;
            if (line.startsWith("@@")) {
                // Condições válidas para tudo o que vem depois no arquivo.
                shared = words(line.substring(2));
            } else if (line.startsWith("==")) {
                String[] head = split(line.substring(2), "\\|", 2, where);
                topic = new Topic(head[0], head[1], new ArrayList<>(shared), new LinkedHashMap<>(),
                        new ArrayList<>(), new ArrayList<>());
                scene = null;
                if (topics.put(topic.id(), topic) != null) throw new IllegalStateException(where + " id repetido");
            } else if (line.startsWith("##")) {
                String[] head = split(line.substring(2), "\\|", 3, where);
                scene = new Scene(head[0], head[1], head[2], new ArrayList<>(shared), new LinkedHashMap<>());
                topic = null;
                node = new Node(new ArrayList<>(), new ArrayList<>());
                scene.nodes().put("inicio", node);
                if (scenes.put(scene.id(), scene) != null) throw new IllegalStateException(where + " id repetido");
            } else if (line.startsWith("@")) {
                (topic != null ? topic.conditions() : scene.conditions()).addAll(words(line.substring(1)));
            } else if (line.startsWith("#")) {
                node = new Node(new ArrayList<>(), new ArrayList<>());
                if (scene.nodes().put(line.substring(1).strip(), node) != null)
                    throw new IllegalStateException(where + " nó repetido");
            } else if (line.startsWith(":")) {
                node.lines().add(line.substring(1).strip());
            } else if (line.startsWith("&")) {
                // Fala do segundo morador numa conversa a três.
                node.lines().add("&" + line.substring(1).strip());
            } else if (line.startsWith(">")) {
                if (topic != null) {
                    String[] parts = split(line.substring(1), "::", 3, where);
                    topic.followUps().add(new Choice(parts[0], "", Integer.parseInt(parts[2].replace("+", "")),
                            List.of(), null, null, 0, 0, false, ""));
                    topic.replies().add(parts[1]);
                } else {
                    node.choices().add(choice(line.substring(1), where));
                }
            } else {
                int colon = line.indexOf(':');
                String temper = colon < 0 ? "" : line.substring(0, colon);
                if (topic == null || !TEMPERS.contains(temper)) throw new IllegalStateException(where + " " + line);
                topic.answers().put(temper, line.substring(colon + 1).strip());
            }
        }
    }

    private static List<String> words(String text) {
        List<String> words = new ArrayList<>();
        for (String word : text.strip().split("\\s+")) if (!word.isEmpty()) words.add(word);
        return words;
    }

    private static String[] split(String text, String by, int parts, String where) {
        String[] split = text.split(by);
        if (split.length != parts) throw new IllegalStateException(where + " esperava " + parts + " partes");
        for (int i = 0; i < split.length; i++) split[i] = split[i].strip();
        return split;
    }

    /** {@code texto -> nó +2 !marca !-apaga tirar=item*4 dar=item*1 monters=30 xp=10 adiar} */
    private static Choice choice(String text, String where) {
        String[] parts = split(text, "->", 2, where);
        String target = "";
        int gain = 0, monters = 0, xp = 0;
        List<String> marks = new ArrayList<>();
        Item take = null, give = null;
        boolean postpone = false;
        String side = "";
        for (String word : words(parts[1])) {
            if (word.startsWith("+")) gain = Integer.parseInt(word.substring(1));
            else if (word.startsWith("!")) marks.add(word.substring(1));
            else if (word.startsWith("tirar=")) take = item(word.substring(6));
            else if (word.startsWith("dar=")) give = item(word.substring(4));
            else if (word.startsWith("monters=")) monters = Integer.parseInt(word.substring(8));
            else if (word.startsWith("xp=")) xp = Integer.parseInt(word.substring(3));
            else if (word.equals("adiar")) postpone = true;
            else if (word.startsWith("lado=")) side = word.substring(5);
            else if (target.isEmpty()) target = word;
            else throw new IllegalStateException(where + " efeito desconhecido: " + word);
        }
        return new Choice(parts[0], target.equals("fim") ? "" : target, gain, marks, take, give, monters, xp, postpone, side);
    }

    private static Item item(String text) {
        String[] parts = text.split("\\*");
        return new Item(parts[0], parts.length > 1 ? Integer.parseInt(parts[1]) : 1);
    }

    public static boolean matches(List<String> conditions, Context c) {
        for (String condition : conditions) {
            int equals = condition.indexOf('=');
            String key = equals < 0 ? condition : condition.substring(0, equals);
            String value = equals < 0 ? "" : condition.substring(equals + 1);
            boolean ok = switch (key) {
                case "temp" -> List.of(value.split(",")).contains(c.temper());
                case "lugar" -> List.of(value.split(",")).contains(c.place());
                case "laco" -> List.of(value.split(",")).contains(c.bond());
                case "amizade" -> c.affinity() >= Integer.parseInt(value);
                case "noite" -> c.night();
                case "dia" -> !c.night();
                case "chuva" -> c.rain();
                case "seco" -> !c.rain();
                // Só adultos romanceáveis, e nunca com quem já tem outro par.
                case "romance" -> c.romanceable() && !c.taken();
                case "requer" -> c.marks().containsKey(value);
                case "sem" -> !c.marks().containsKey(value);
                case "mesmo" -> c.marks().containsKey(value) && c.marks().get(value).npc().equals(c.npc());
                case "outro" -> c.marks().containsKey(value) && !c.marks().get(value).npc().equals(c.npc());
                case "dias" -> {
                    String[] parts = value.split(":");
                    Mark mark = c.marks().get(parts[0]);
                    yield mark != null && c.day() - mark.day() >= Long.parseLong(parts[1]);
                }
                default -> throw new IllegalStateException("condição desconhecida: " + condition);
            };
            if (!ok) return false;
        }
        return true;
    }

    /** Tarefa em aberto: a cena que espera o jogador, o que levar, onde e com quem. */
    public record Task(String title, List<Item> items, String place, String npc, long daysLeft) { }

    /** O diário: arcos e encargos já começados cujo próximo passo ainda não foi dado. */
    public static List<Task> journal(Book book, Map<String, Mark> marks, long day) {
        List<Task> tasks = new ArrayList<>();
        for (Scene scene : book.scenes().values()) {
            boolean quest = scene.kind().equals("arco") || scene.kind().equals("encargo");
            // Encargo repetido volta a contar quando a marca de aceite é posta de novo.
            if (!quest || scene.kind().equals("arco") && marks.containsKey("feito." + scene.id())) continue;
            boolean open = false, blocked = false;
            String place = "", npc = "";
            long wait = 0;
            for (String condition : scene.conditions()) {
                String[] pair = condition.split("[=:]");
                switch (pair[0]) {
                    case "requer", "mesmo", "dias" -> {
                        Mark mark = marks.get(pair[1]);
                        if (mark == null) blocked = true;
                        else {
                            open = true;
                            if (pair[0].equals("mesmo")) npc = mark.npc();
                            if (pair[0].equals("dias"))
                                wait = Math.max(0, Long.parseLong(pair[2]) - (day - mark.day()));
                        }
                    }
                    case "sem" -> blocked |= marks.containsKey(pair[1]);
                    case "lugar" -> place = pair[1];
                    default -> { }
                }
            }
            if (!open || blocked) continue;
            List<Item> items = new ArrayList<>();
            for (Node node : scene.nodes().values())
                for (Choice choice : node.choices()) if (choice.take() != null) items.add(choice.take());
            tasks.add(new Task(scene.title(), items, place, npc, wait));
        }
        return tasks;
    }

    /** Quantas conversas completas diferentes os arquivos permitem (caminhos do início ao fim). */
    public static long paths(Book book) {
        long total = 0;
        for (Topic topic : book.topics().values()) total += (long) topic.answers().size() * topic.followUps().size();
        for (Scene scene : book.scenes().values())
            if (!Set.of("saudacao", "chamado").contains(scene.kind())) total += paths(scene, "inicio", 0);
        return total;
    }

    private static long paths(Scene scene, String id, int depth) {
        if (depth > 16) throw new IllegalStateException("cena em círculo: " + scene.id());
        Node node = scene.nodes().get(id);
        if (node == null) throw new IllegalStateException(scene.id() + " aponta para nó ausente: " + id);
        if (node.choices().isEmpty()) return 1;
        long total = 0;
        for (Choice choice : node.choices())
            total += choice.target().isEmpty() ? 1 : paths(scene, choice.target(), depth + 1);
        return total;
    }
}
