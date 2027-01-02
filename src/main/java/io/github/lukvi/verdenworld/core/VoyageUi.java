package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela do condutor e barra da viagem. Java puro, sobre o pincel das outras telas, para o jogo e a
 * prévia em imagem (tools/previa/viagem.sh) usarem o mesmo desenho.
 */
public final class VoyageUi {
    public static final int SCREEN_W = 316, SCREEN_H = 214, ROWS = 5, ROW_H = 24, LIST_Y = 58;
    public static final int HUD_W = 232, HUD_H = 42;
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4;
    private static final int WOOD = 0xFF8A6238, SAIL = 0xFFE8DEC4, WATER = 0xFF5FA8D8;

    private VoyageUi() { }

    /** Um destino: o que o botão manda, como aparece e quanto custa. */
    public record Line(String id, String name, String time, int price, boolean water) { }

    public static String duration(long seconds) {
        long minutes = Math.max(1, Math.round(seconds / 60.0));
        return minutes < 60 ? minutes + " min" : minutes / 60 + " h " + minutes % 60 + " min";
    }

    private static boolean sky(List<Line> lines) {
        return !lines.isEmpty() && lines.get(0).id().startsWith("viagem_balao");
    }

    public static List<Line> tab(List<Line> lines, boolean water) {
        return lines.stream().filter(line -> line.water() == water).toList();
    }

    public static int maxScroll(List<Line> shown) {
        return Math.max(0, shown.size() - ROWS);
    }

    public static List<PartyUi.Button> counterButtons(int x, int y, List<Line> lines, boolean water, int scroll) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        buttons.add(new PartyUi.Button("aba:estrada", sky(lines) ? "Céu" : "Estrada", x + 10, y + 38, 70, 15));
        if (!sky(lines)) buttons.add(new PartyUi.Button("aba:agua", "Água", x + 84, y + 38, 70, 15));
        List<Line> shown = tab(lines, water);
        for (int row = 0; row < ROWS && scroll + row < shown.size(); row++)
            buttons.add(new PartyUi.Button(shown.get(scroll + row).id(), "", x + 10, y + LIST_Y + row * ROW_H,
                    SCREEN_W - 24, ROW_H - 3));
        return buttons;
    }

    public static void counter(SpellUi.Painter p, int x, int y, String title, int money, String message,
                               List<Line> lines, boolean water, int scroll, double mouseX, double mouseY) {
        frame(p, x, y, title, message);
        String purse = money + " Mønters";
        int purseX = x + SCREEN_W - 12 - p.width(purse);
        coin(p, purseX - 11, y + 9);
        p.text(purse, purseX, y + 9, GOLD);
        List<Line> shown = tab(lines, water);
        for (PartyUi.Button button : counterButtons(x, y, lines, water, scroll)) {
            boolean hover = button.contains(mouseX, mouseY);
            if (button.id().startsWith("aba:")) {
                PartyUi.tab(p, button, button.id().equals(water ? "aba:agua" : "aba:estrada"), hover);
                continue;
            }
            Line line = shown.get(scroll + (button.y() - y - LIST_Y) / ROW_H);
            boolean afford = money >= line.price();
            SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 3, hover ? GOLD : 0xFF4A3F63);
            SpellUi.chamfer(p, button.x() + 1, button.y() + 1, button.w() - 2, button.h() - 2, 2,
                    hover ? 0xFF3B2F57 : 0xFF221A33);
            if (sky(lines)) balloon(p, button.x() + 7, button.y() + 3);
            else vehicle(p, button.x() + 5, button.y() + 4, line.water());
            p.text(SpellUi.trim(p, line.name(), 150), button.x() + 26, button.y() + 7, hover ? GOLD : TEXT);
            p.text(line.time(), button.x() + 232 - p.width(line.time()), button.y() + 7, DIM);
            String price = line.price() == 0 ? "grátis" : String.valueOf(line.price());
            int priceX = button.x() + button.w() - 8 - p.width(price);
            coin(p, priceX - 11, button.y() + 7);
            p.text(price, priceX, button.y() + 7, afford ? GOLD : 0xFFE0707A);
        }
        if (shown.isEmpty())
            p.text(water ? "Nenhum barco sai daqui." : "Nenhuma estrada sai daqui.", x + 20, y + LIST_Y + 12, DIM);
        if (maxScroll(shown) > 0) {
            int track = ROWS * ROW_H - 3, thumb = Math.max(12, track * ROWS / shown.size());
            p.fill(x + SCREEN_W - 11, y + LIST_Y, x + SCREEN_W - 8, y + LIST_Y + track, 0xFF15101F);
            p.fill(x + SCREEN_W - 11, y + LIST_Y + (track - thumb) * scroll / maxScroll(shown),
                    x + SCREEN_W - 8, y + LIST_Y + (track - thumb) * scroll / maxScroll(shown) + thumb, 0xFFB08A4C);
        }
        String hint = maxScroll(shown) > 0 ? "Role para ver mais · Esc fecha" : "Clique no destino · Esc fecha";
        p.text(hint, x + (SCREEN_W - p.width(hint)) / 2, y + SCREEN_H - 17, DIM);
    }

    /** @param people passageiros para conversar: id do botão e nome. */
    public static List<PartyUi.Button> tripButtons(int x, int y, List<Line> people, boolean boat, boolean camping) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        buttons.add(new PartyUi.Button("viagem_painel:avancar", "Avançar trecho", x + 20, y + 96, 134, 20));
        buttons.add(new PartyUi.Button("viagem_painel:chegar", "Ir até a chegada", x + 162, y + 96, 134, 20));
        buttons.add(new PartyUi.Button("viagem_painel:descer", "Descer aqui", x + (boat ? 91 : 20), y + 120, 134, 20));
        if (!boat) buttons.add(new PartyUi.Button(camping ? "viagem_painel:seguir" : "viagem_painel:acampar",
                camping ? "Seguir viagem" : "Parar e acampar", x + 162, y + 120, 134, 20));
        for (int i = 0; i < Math.min(4, people.size()); i++)
            buttons.add(new PartyUi.Button(people.get(i).id(), people.get(i).name(),
                    x + 20 + (i % 2) * 142, y + 158 + (i / 2) * 18, 134, 16));
        return buttons;
    }

    public static void trip(SpellUi.Painter p, int x, int y, String destination, double progress, String remaining,
                            boolean boat, List<Line> people, boolean camping, double mouseX, double mouseY) {
        frame(p, x, y, "Rumo a " + destination, remaining);
        bar(p, x + 24, y + 54, SCREEN_W - 48, progress, boat);
        p.text("Partida", x + 24, y + 68, DIM);
        String end = SpellUi.trim(p, destination, 120);
        p.text(end, x + SCREEN_W - 24 - p.width(end), y + 68, GOLD);
        if (!people.isEmpty()) p.text("Conversar com:", x + 20, y + 146, DIM);
        for (PartyUi.Button button : tripButtons(x, y, people, boat, camping))
            PartyUi.button(p, button, button.contains(mouseX, mouseY), button.id().endsWith("descer"));
        String hint = "Esc volta à viagem";
        p.text(hint, x + (SCREEN_W - p.width(hint)) / 2, y + SCREEN_H - 15, DIM);
    }

    public static List<PartyUi.Button> eventButtons(int x, int y, List<Line> choices) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int i = 0; i < choices.size(); i++)
            buttons.add(new PartyUi.Button(choices.get(i).id(), choices.get(i).name(),
                    x + 58, y + 78 + i * 28, 200, 22));
        return buttons;
    }

    /** Um imprevisto na estrada: o que houve e o que fazer. */
    public static void event(SpellUi.Painter p, int x, int y, String title, String message, List<Line> choices,
                             double mouseX, double mouseY) {
        frame(p, x, y, title, message);
        for (PartyUi.Button button : eventButtons(x, y, choices))
            PartyUi.button(p, button, button.contains(mouseX, mouseY), button.id().endsWith("lutar"));
        String hint = "Esc fecha · tecla Y reabre";
        p.text(hint, x + (SCREEN_W - p.width(hint)) / 2, y + SCREEN_H - 15, DIM);
    }

    /** Barra do rodapé, com as teclas que valem durante a viagem. */
    public static void hud(SpellUi.Painter p, int x, int y, String destination, double progress, String remaining,
                           boolean boat, boolean air, String panelKey, String leaveKey) {
        SpellUi.panel(p, x, y, HUD_W, HUD_H);
        if (air) balloon(p, x + 9, y + 3);
        else vehicle(p, x + 7, y + 4, boat);
        p.text(SpellUi.trim(p, "Rumo a " + destination, HUD_W - 40 - p.width(remaining)), x + 28, y + 7, GOLD);
        p.text(remaining, x + HUD_W - 8 - p.width(remaining), y + 7, TEXT);
        bar(p, x + 10, y + 20, HUD_W - 20, progress, boat);
        int left = key(p, x + 10, y + 28, panelKey);
        p.text("Avançar / painel", left + 4, y + 30, TEXT);
        String leaveLabel = air ? "Saltar" : "Descer";
        if (leaveKey.isEmpty()) {
            p.text("Explore o navio", x + HUD_W - 10 - p.width("Explore o navio"), y + 30, DIM);
            return;
        }
        int leave = x + HUD_W - 10 - p.width(leaveLabel);
        p.text(leaveLabel, leave, y + 30, DIM);
        key(p, leave - 4 - keyWidth(p, leaveKey), y + 28, leaveKey);
    }

    private static void frame(SpellUi.Painter p, int x, int y, String title, String message) {
        SpellUi.panel(p, x, y, SCREEN_W, SCREEN_H);
        p.fill(x + 4, y + 4, x + SCREEN_W - 4, y + 34, 0xFF33284A);
        p.fill(x + 4, y + 34, x + SCREEN_W - 4, y + 35, 0xFFB08A4C);
        p.text(SpellUi.trim(p, title.toUpperCase(java.util.Locale.ROOT), 200), x + 12, y + 9, GOLD);
        p.text(SpellUi.trim(p, message, SCREEN_W - 24), x + 12, y + 22, TEXT);
    }

    private static int keyWidth(SpellUi.Painter p, String key) {
        return Math.max(12, p.width(key) + 7);
    }

    /** Desenha uma tecla e devolve onde ela termina. */
    private static int key(SpellUi.Painter p, int x, int y, String key) {
        int w = keyWidth(p, key);
        SpellUi.chamfer(p, x, y, w, 12, 2, 0xFF6E6685);
        SpellUi.chamfer(p, x, y, w, 10, 2, 0xFFEDE7F5);
        p.text(key, x + (w - p.width(key)) / 2 + 1, y + 2, 0xFF241D33);
        return x + w;
    }

    private static void bar(SpellUi.Painter p, int x, int y, int w, double progress, boolean boat) {
        int filled = (int) Math.round(w * Math.max(0, Math.min(1, progress)));
        p.fill(x, y, x + w, y + 4, 0xFF0B0810);
        p.fill(x, y + 1, x + filled, y + 3, boat ? WATER : GOLD);
        p.fill(x + filled - 2, y - 2, x + filled + 2, y + 6, TEXT);
    }

    private static void coin(SpellUi.Painter p, int x, int y) {
        SpellUi.chamfer(p, x, y, 8, 8, 2, 0xFF9C7426);
        SpellUi.chamfer(p, x + 1, y + 1, 6, 6, 1, 0xFFFFD24A);
        p.fill(x + 3, y + 2, x + 5, y + 6, 0xFF9C7426);
    }

    private static void balloon(SpellUi.Painter p, int x, int y) {
        SpellUi.chamfer(p, x, y, 12, 10, 4, 0xFFC0483C);
        p.fill(x + 4, y, x + 8, y + 10, SAIL);
        p.fill(x + 3, y + 10, x + 4, y + 12, WOOD);
        p.fill(x + 8, y + 10, x + 9, y + 12, WOOD);
        p.fill(x + 3, y + 12, x + 9, y + 15, WOOD);
    }

    /** Figurinha de 16x12: carroça ou barco à vela. */
    private static void vehicle(SpellUi.Painter p, int x, int y, boolean boat) {
        if (boat) {
            p.fill(x + 7, y, x + 8, y + 8, WOOD);
            for (int row = 0; row < 6; row++) p.fill(x + 8, y + 1 + row, x + 10 + row, y + 2 + row, SAIL);
            p.fill(x + 1, y + 8, x + 15, y + 9, WOOD);
            p.fill(x + 3, y + 9, x + 13, y + 11, WOOD);
            p.fill(x, y + 11, x + 16, y + 12, WATER);
        } else {
            p.fill(x + 3, y + 1, x + 13, y + 7, WOOD);
            p.fill(x + 5, y + 2, x + 11, y + 4, SAIL);
            p.fill(x + 13, y + 6, x + 16, y + 7, WOOD);
            for (int wheel : new int[]{x + 2, x + 10}) {
                SpellUi.chamfer(p, wheel, y + 6, 6, 6, 2, GOLD);
                p.fill(wheel + 2, y + 8, wheel + 4, y + 10, 0xFF241D33);
            }
        }
    }
}
