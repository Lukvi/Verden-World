package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/** Tela de compra e venda de uma loja ou taverna. Java puro; o ícone de cada item é do cliente. */
public final class ShopUi {
    private static final int GOLD = 0xFFFFD88A, TEXT = 0xFFF0EEE8, DIM = 0xFFA79FB4;
    public static final int ROWS = 6, ICON_X = 14, ICON_Y = 43, ROW_H = 27;

    /** @param owned quantos desse item o jogador carrega */
    public record Offer(String name, int count, int price, int buyback, int owned) { }

    private ShopUi() { }

    public static List<PartyUi.Button> buttons(int x, int y, int offers, int scroll) {
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int row = 0; row < ROWS && scroll + row < offers; row++) {
            int top = y + 40 + row * ROW_H;
            buttons.add(new PartyUi.Button("comprar:" + (scroll + row), "Comprar", x + PartyUi.SCREEN_W - 122,
                    top + 4, 54, 17));
            buttons.add(new PartyUi.Button("vender:" + (scroll + row), "Vender", x + PartyUi.SCREEN_W - 64,
                    top + 4, 54, 17));
        }
        return buttons;
    }

    public static void screen(SpellUi.Painter p, int x, int y, String title, String keeper, int money,
                              String message, List<Offer> offers, int scroll, double mouseX, double mouseY) {
        SpellUi.panel(p, x, y, PartyUi.SCREEN_W, PartyUi.SCREEN_H);
        p.fill(x + 4, y + 4, x + PartyUi.SCREEN_W - 4, y + 34, 0xFF33284A);
        p.fill(x + 4, y + 34, x + PartyUi.SCREEN_W - 4, y + 35, 0xFFB08A4C);
        String purse = money + " Monters";
        int purseX = x + PartyUi.SCREEN_W - 12 - p.width(purse);
        p.text(purse, purseX, y + 9, GOLD);
        p.text(SpellUi.trim(p, title.toUpperCase(java.util.Locale.ROOT), purseX - x - 24), x + 12, y + 9, GOLD);
        p.text(SpellUi.trim(p, message.isEmpty() ? keeper : message, PartyUi.SCREEN_W - 24), x + 12, y + 22,
                message.isEmpty() ? DIM : TEXT);

        List<PartyUi.Button> buttons = buttons(x, y, offers.size(), scroll);
        for (int row = 0; row < ROWS && scroll + row < offers.size(); row++) {
            Offer offer = offers.get(scroll + row);
            int top = y + 40 + row * ROW_H;
            SpellUi.chamfer(p, x + 8, top, PartyUi.SCREEN_W - 16, ROW_H - 2, 3, 0xFF241D33);
            // Moldura do ícone do item.
            SpellUi.chamfer(p, x + 11, top + 2, 22, 21, 3, 0xFF100C18);
            String name = offer.count() > 1 ? offer.count() + "× " + offer.name() : offer.name();
            p.text(SpellUi.trim(p, name, 150), x + 39, top + 4, TEXT);
            String price = offer.price() + " Monters" + (offer.owned() > 0 ? " · você tem " + offer.owned() : "");
            p.text(SpellUi.trim(p, price, 150), x + 39, top + 15, DIM);
        }
        for (PartyUi.Button button : buttons) {
            Offer offer = offers.get(Integer.parseInt(button.id().substring(button.id().indexOf(':') + 1)));
            boolean buy = button.id().startsWith("comprar");
            boolean able = buy ? money >= offer.price() : offer.buyback() > 0 && offer.owned() >= offer.count();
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
            Offer offer = offers.get(Integer.parseInt(button.id().substring(7)));
            String pays = offer.buyback() > 0 ? "A casa paga " + offer.buyback() : "A casa não compra";
            int w = p.width(pays) + 10, left = button.x() + button.w() - w;
            SpellUi.chamfer(p, left, button.y() - 14, w, 13, 3, 0xF80B0810);
            p.text(pays, left + 5, button.y() - 11, GOLD);
        }
        if (offers.size() > ROWS) {
            int track = ROWS * ROW_H - 2, thumb = Math.max(12, track * ROWS / offers.size());
            int at = y + 40 + (track - thumb) * scroll / (offers.size() - ROWS);
            p.fill(x + PartyUi.SCREEN_W - 6, at, x + PartyUi.SCREEN_W - 4, at + thumb, 0xFFB08A4C);
        }
    }
}
