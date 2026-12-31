package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Tela de compra e venda de uma loja ou taverna. Java puro; o ícone de cada item é do cliente. */
public final class ShopUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4;
    /** A tela do contrabandista ganha um cabeçalho cor de vinho. */
    public static final String SHADY_TITLE = "Por baixo da mesa";
    public static final int ROWS = 6, ICON_X = 14, LIST_Y = 56, ICON_Y = 59, ROW_H = 25;

    /** @param owned quantos desse item o jogador carrega */
    public record Offer(String name, int count, int price, int buyback, int owned, String note) { }

    public record Action(String id, String label) { }

    /**
     * @param view    balcao, trabalho ou dados
     * @param tabs    abas que esta pessoa oferece; vazio quando ela só faz uma coisa
     * @param text    parágrafos das abas que não são o balcão
     * @param dice    os dois dados do jogador e os dois da casa; null antes da primeira jogada
     */
    public record Counter(String title, String keeper, int money, String message, List<String> tabs, String view,
                          List<Offer> offers, List<String> text, List<Action> actions, int[] dice) { }

    private ShopUi() { }

    public static List<PartyUi.Button> buttons(int x, int y, Counter counter, int scroll) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int i = 0; i < counter.tabs().size(); i++) {
            String tab = counter.tabs().get(i);
            buttons.add(new PartyUi.Button("ver:" + tab, switch (tab) {
                case "balcao" -> "Balcão";
                case "roupas" -> "Simples";
                case "atelie" -> "Sob medida";
                case "quarto" -> "Quarto";
                default -> "Trabalho";
            },
                    x + 10 + i * 62, y + 37, 58, 15));
        }
        boolean rack = counter.view().equals("roupas") || counter.view().equals("atelie");
        if (counter.view().equals("balcao") || rack) {
            String from = rack ? "@" + counter.view() : "";
            for (int row = 0; row < ROWS && scroll + row < counter.offers().size(); row++) {
                int top = y + LIST_Y + row * ROW_H;
                buttons.add(new PartyUi.Button("comprar" + from + ":" + (scroll + row), "Comprar", x + PartyUi.SCREEN_W - 122,
                        top + 3, 54, 17));
                buttons.add(new PartyUi.Button("vender" + from + ":" + (scroll + row), "Vender", x + PartyUi.SCREEN_W - 64,
                        top + 3, 54, 17));
            }
            if (!rack) return buttons;
        }
        int count = counter.actions().size();
        // Destinos de viagem não cabem numa fileira: duas colunas.
        if (counter.view().equals("viagem")) {
            int w = (PartyUi.SCREEN_W - 28) / 2;
            for (int i = 0; i < count; i++)
                buttons.add(new PartyUi.Button(counter.actions().get(i).id(), counter.actions().get(i).label(),
                        x + 12 + (i % 2) * (w + 4), y + LIST_Y + 4 + (i / 2) * 19, w, 17));
            return buttons;
        }
        for (int i = 0; i < count; i++) {
            int w = Math.min(96, (PartyUi.SCREEN_W - 24) / count - 4);
            int left = x + (PartyUi.SCREEN_W - count * (w + 4)) / 2 + i * (w + 4);
            buttons.add(new PartyUi.Button(counter.actions().get(i).id(), counter.actions().get(i).label(), left,
                    y + PartyUi.SCREEN_H - 28, w, 18));
        }
        return buttons;
    }

    private static void die(SpellUi.Painter p, int x, int y, int value, int color) {
        SpellUi.chamfer(p, x, y, 30, 30, 4, 0xFF0B0810);
        SpellUi.chamfer(p, x + 1, y + 1, 28, 28, 3, color);
        int[][] pips = switch (value) {
            case 1 -> new int[][] {{1, 1}};
            case 2 -> new int[][] {{0, 0}, {2, 2}};
            case 3 -> new int[][] {{0, 0}, {1, 1}, {2, 2}};
            case 4 -> new int[][] {{0, 0}, {2, 0}, {0, 2}, {2, 2}};
            case 5 -> new int[][] {{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}};
            default -> new int[][] {{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}};
        };
        for (int[] pip : pips)
            p.fill(x + 6 + pip[0] * 7, y + 6 + pip[1] * 7, x + 10 + pip[0] * 7, y + 10 + pip[1] * 7, 0xFF241D33);
    }

    public static void screen(SpellUi.Painter p, int x, int y, Counter counter, int scroll, double mouseX,
                              double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        boolean shady = counter.title().equals(SHADY_TITLE);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 34, shady ? 0xFF43202C : 0xFF33284A);
        p.fill(x + 4, y + 34, x + PartyUi.SCREEN_W - 4, y + 35, shady ? 0xFF8E3A45 : 0xFFB08A4C);
        String purse = counter.money() + " Monters";
        int purseX = x + PartyUi.SCREEN_W - 12 - p.width(purse);
        p.text(purse, purseX, y + 9, GOLD);
        p.text(SpellUi.trim(p, counter.title().toUpperCase(java.util.Locale.ROOT), purseX - x - 24), x + 12, y + 9,
                GOLD);
        p.text(SpellUi.trim(p, counter.message().isEmpty() ? counter.keeper() : counter.message(),
                PartyUi.SCREEN_W - 24), x + 12, y + 22, counter.message().isEmpty() ? DIM : TEXT);

        List<PartyUi.Button> buttons = buttons(x, y, counter, scroll);
        for (PartyUi.Button button : buttons)
            if (button.id().startsWith("ver:"))
                PartyUi.tab(p, button, button.id().equals("ver:" + counter.view()), button.contains(mouseX, mouseY));
        boolean rack = counter.view().equals("roupas") || counter.view().equals("atelie");
        if (counter.view().equals("balcao") || rack) {
            goods(p, x, y, counter, buttons.stream().filter(b -> b.id().startsWith("comprar")
                    || b.id().startsWith("vender")).toList(), scroll, mouseX, mouseY);
            for (PartyUi.Button button : buttons)
                if (button.id().startsWith("conjunto") || button.id().startsWith("retirar")
                        || button.id().startsWith("cor@"))
                    PartyUi.button(p, button, button.contains(mouseX, mouseY), false);
        } else {
            card(p, x, y, counter);
            for (PartyUi.Button button : buttons)
                if (!button.id().startsWith("ver:"))
                    PartyUi.button(p, button, button.contains(mouseX, mouseY), button.id().startsWith("desistir"));
        }
    }

    private static void card(SpellUi.Painter p, int x, int y, Counter counter) {
        SpellUi.chamfer(p, x + 8, y + LIST_Y, PartyUi.SCREEN_W - 16, PartyUi.SCREEN_H - LIST_Y - 34, 4, 0xFF15101F);
        int line = y + LIST_Y + 10;
        for (String paragraph : counter.text()) {
            for (String text : SpellUi.wrap(p, paragraph, PartyUi.SCREEN_W - 40, 6)) {
                p.text(text, x + 20, line, TEXT);
                line += 11;
            }
            line += 5;
        }
        if (!counter.view().equals("dados") || counter.dice() == null) return;
        int[] dice = counter.dice();
        boolean won = DicePolicy.wins(dice[0], dice[1], dice[2], dice[3]);
        int top = y + 124;
        p.text("Você: " + (dice[0] + dice[1]), x + 50, top - 12, won ? GOLD : DIM);
        p.text("Casa: " + (dice[2] + dice[3]), x + PartyUi.SCREEN_W - 116, top - 12, won ? DIM : GOLD);
        die(p, x + 40, top, dice[0], won ? 0xFFFFE9B0 : 0xFFD8D2E0);
        die(p, x + 76, top, dice[1], won ? 0xFFFFE9B0 : 0xFFD8D2E0);
        die(p, x + PartyUi.SCREEN_W - 126, top, dice[2], won ? 0xFFD8D2E0 : 0xFFFFE9B0);
        die(p, x + PartyUi.SCREEN_W - 90, top, dice[3], won ? 0xFFD8D2E0 : 0xFFFFE9B0);
    }

    private static void goods(SpellUi.Painter p, int x, int y, Counter counter, List<PartyUi.Button> buttons,
                              int scroll, double mouseX, double mouseY) {
        List<Offer> offers = counter.offers();
        for (int row = 0; row < ROWS && scroll + row < offers.size(); row++) {
            Offer offer = offers.get(scroll + row);
            int top = y + LIST_Y + row * ROW_H;
            SpellUi.chamfer(p, x + 8, top, PartyUi.SCREEN_W - 16, ROW_H - 2, 3, 0xFF241D33);
            // Moldura do ícone do item.
            SpellUi.chamfer(p, x + 11, top + 1, 22, 21, 3, 0xFF100C18);
            String name = offer.count() > 1 ? offer.count() + "× " + offer.name() : offer.name();
            p.text(SpellUi.trim(p, name, 150), x + 39, top + 3, TEXT);
            String price = offer.price() + " Monters" + (offer.note().isEmpty() ? "" : " · " + offer.note())
                    + (offer.owned() > 0 ? " · você tem " + offer.owned() : "");
            p.text(SpellUi.trim(p, price, 150), x + 39, top + 13, DIM);
        }
        for (PartyUi.Button button : buttons) {
            if (button.id().startsWith("ver:")) continue;
            Offer offer = offers.get(Integer.parseInt(button.id().substring(button.id().indexOf(':') + 1)));
            boolean buy = button.id().startsWith("comprar");
            boolean able = buy ? counter.money() >= offer.price()
                    : offer.buyback() > 0 && offer.owned() >= offer.count();
            if (able) {
                PartyUi.button(p, button, button.contains(mouseX, mouseY), false);
                continue;
            }
            // Apagado: falta dinheiro ou mercadoria.
            SpellUi.chamfer(p, button.x(), button.y(), button.w(), button.h(), 3, 0xFF2E283A);
            p.text(button.label(), button.x() + (button.w() - p.width(button.label())) / 2,
                    button.y() + (button.h() - 7) / 2, 0xFF5E576C);
        }
        // Quanto a casa paga aparece ao passar o mouse sobre "Vender".
        for (PartyUi.Button button : buttons) {
            if (!button.id().startsWith("vender") || !button.contains(mouseX, mouseY)) continue;
            Offer offer = offers.get(Integer.parseInt(button.id().substring(button.id().indexOf(':') + 1)));
            String pays = offer.buyback() > 0 ? "A casa paga " + offer.buyback() : "A casa não compra";
            int w = p.width(pays) + 10, left = button.x() + button.w() - w;
            SpellUi.chamfer(p, left, button.y() - 14, w, 13, 3, 0xF80B0810);
            p.text(pays, left + 5, button.y() - 11, GOLD);
        }
        if (offers.size() > ROWS) {
            int track = ROWS * ROW_H - 2, thumb = Math.max(12, track * ROWS / offers.size());
            int at = y + LIST_Y + (track - thumb) * scroll / (offers.size() - ROWS);
            p.fill(x + PartyUi.SCREEN_W - 6, at, x + PartyUi.SCREEN_W - 4, at + thumb, 0xFFB08A4C);
        }
    }
}
