package io.github.lukvi.verdenworld.core;

import java.util.List;

/** Desenho do Grimório: grade de magias, ficha com modelo 3D e os quatro espaços. */
public final class GrimoireView {
    public static final int WIDTH = 420;
    public static final int HEIGHT = 232;
    public static final int PER_PAGE = 20;
    private static final int COLUMNS = 5;
    private static final int TILE = 34;

    /** slot = espaço onde está equipada, ou -1. */
    public record Entry(String id, String name, String description, String effect, int aura, int seconds,
                        boolean owned, int price, int slot, String facts) { }

    /** Textos traduzidos; "%s" marca os números. */
    public record Labels(String choosePath, String buy, String cost, String equipHint) { }

    public record State(List<Entry> entries, int selected, int page, SpellUi.Slot[] slots, int hovered,
                        Labels labels, float age) { }

    private GrimoireView() { }

    public static int[] tile(int left, int top, int indexOnPage) {
        return new int[] {left + 9 + (indexOnPage % COLUMNS) * (TILE + 3), top + 34 + (indexOnPage / COLUMNS) * (TILE + 3),
                TILE, TILE};
    }

    public static int[] slotBox(int left, int top, int slot) {
        return new int[] {left + 9 + slot * 101, top + HEIGHT - 39, 98, 34};
    }

    public static int[] actionButton(int left, int top) {
        return new int[] {left + 201, top + 167, 210, 20};
    }

    public static void draw(SpellUi.Painter p, int left, int top, State state) {
        SpellUi.chamfer(p, left + 5, top + 30, 190, 158, 4, 0xC0100C18);
        if (state.entries().isEmpty()) {
            int y = top + 40;
            for (String line : SpellUi.wrap(p, state.labels().choosePath(), 174, 6)) {
                p.text(line, left + 13, y, 0xFFE5DDCC);
                y += 10;
            }
        }
        int first = state.page() * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int[] box = tile(left, top, i);
            if (first + i >= state.entries().size()) {
                if (!state.entries().isEmpty()) SpellUi.chamfer(p, box[0], box[1], TILE, TILE, 6, 0x40342A4A);
                continue;
            }
            Entry entry = state.entries().get(first + i);
            boolean selected = first + i == state.selected();
            if (selected) SpellUi.chamfer(p, box[0] - 2, box[1] - 2, TILE + 4, TILE + 4, 8, 0xFFFFE9B0);
            else if (first + i == state.hovered())
                SpellUi.chamfer(p, box[0] - 1, box[1] - 1, TILE + 2, TILE + 2, 7, 0xA0FFE9B0);
            SpellUi.medallion(p, box[0], box[1], TILE, entry.effect(), entry.owned());
            if (!entry.owned()) {
                // Cadeado.
                int x = box[0] + TILE - 12;
                int y = box[1] + TILE - 13;
                p.fill(x, y + 4, x + 10, y + 12, 0xFF0B0810);
                p.fill(x + 2, y, x + 8, y + 5, 0xFF0B0810);
                p.fill(x + 3, y + 1, x + 7, y + 5, 0xFFD9B25E);
                p.fill(x + 4, y + 2, x + 6, y + 5, 0xFF0B0810);
                p.fill(x + 1, y + 5, x + 9, y + 11, 0xFFD9B25E);
                p.fill(x + 4, y + 7, x + 6, y + 9, 0xFF0B0810);
            }
            if (entry.slot() >= 0) {
                p.fill(box[0] - 1, box[1] - 1, box[0] + 9, box[1] + 10, 0xFF0B0810);
                p.fill(box[0], box[1], box[0] + 8, box[1] + 9, 0xFFFFD36B);
                p.text(SpellUi.KEYS[entry.slot()], box[0] + 1, box[1] + 1, 0xFF2A1B06);
            }
        }
        drawSheet(p, left, top, state);
        for (int slot = 0; slot < 4; slot++) {
            int[] box = slotBox(left, top, slot);
            SpellUi.Slot equipped = state.slots()[slot];
            int color = equipped.empty() ? 0x6A5C86 : ArcaneArts.color(ArcaneArts.look(equipped.effect())[0]);
            SpellUi.chamfer(p, box[0] - 1, box[1] - 1, box[2] + 2, box[3] + 2, 5, 0xFF000000 | SpellUi.shade(color, 0.8F));
            SpellUi.chamfer(p, box[0], box[1], box[2], box[3], 4, 0xFF151020);
            if (equipped.empty()) {
                SpellUi.chamfer(p, box[0] + 3, box[1] + 3, 28, 28, 6, 0xFF241C36);
                p.text("+", box[0] + 15, box[1] + 13, 0xFF7C7298);
            } else {
                SpellUi.medallion(p, box[0] + 3, box[1] + 3, 28, equipped.effect(), true);
            }
            p.text("[" + SpellUi.KEYS[slot] + "]", box[0] + 35, box[1] + 6, 0xFFFFE4AD);
            p.text(SpellUi.trim(p, equipped.empty() ? "Vazio" : equipped.name(), 59), box[0] + 35, box[1] + 19,
                    equipped.empty() ? 0xFF7C7298 : 0xFFF2EAD8);
        }
    }

    private static void drawSheet(SpellUi.Painter p, int left, int top, State state) {
        int x = left + 201;
        int y = top + 30;
        SpellUi.chamfer(p, x - 2, y, 214, 134, 4, 0xC0100C18);
        if (state.entries().isEmpty()) return;
        Entry entry = state.entries().get(Math.max(0, Math.min(state.selected(), state.entries().size() - 1)));
        String[] look = ArcaneArts.look(entry.effect());
        int color = ArcaneArts.color(look[0]);

        // Vitrine do modelo 3D.
        SpellUi.chamfer(p, x + 2, y + 4, 62, 62, 6, 0xFF000000 | SpellUi.shade(color, 0.7F));
        SpellUi.chamfer(p, x + 3, y + 5, 60, 60, 5, 0xFF0D0A14);
        SpellUi.chamfer(p, x + 10, y + 12, 46, 46, 18, 0x30000000 | color);
        p.model(SpellMesh.projectile(look[0]), look[0], x + 33, y + 35, 46, state.age());

        int textX = x + 70;
        List<String> title = SpellUi.wrap(p, entry.name(), 138, 2);
        int line = y + 7;
        for (String part : title) {
            p.text(part, textX, line, 0xFFFFD88A);
            line += 10;
        }
        p.text(SpellUi.schoolName(look[0]), textX, line + 1, 0xFF000000 | color);
        p.text(SpellUi.trim(p, state.labels().cost().replaceFirst("%s", Integer.toString(entry.aura()))
                .replaceFirst("%s", Integer.toString(entry.seconds())), 138), textX, y + 40, 0xFFCFC6E0);
        meter(p, textX, y + 50, entry.aura() / 60.0F, 0xFF8B6CE0);
        meter(p, textX, y + 58, entry.seconds() / 120.0F, 0xFFD9A441);

        int text = y + 72;
        int room = entry.facts().isEmpty() ? 6 : 5;
        for (String part : SpellUi.wrap(p, entry.description(), 204, room)) {
            p.text(part, x + 3, text, 0xFFE5DDCC);
            text += 10;
        }
        if (!entry.facts().isEmpty())
            p.text(SpellUi.trim(p, entry.facts(), 204), x + 3, y + 123, 0xFFFFD98E);

        int[] button = actionButton(left, top);
        if (!entry.owned()) {
            SpellUi.chamfer(p, button[0] - 1, button[1] - 1, button[2] + 2, button[3] + 2, 5, 0xFFFFD36B);
            SpellUi.chamfer(p, button[0], button[1], button[2], button[3], 4, 0xFF4A3614);
            String label = state.labels().buy().replace("%s", Integer.toString(entry.price()));
            p.text(label, button[0] + (button[2] - p.width(label)) / 2, button[1] + 6, 0xFFFFE9B0);
        } else {
            String hint = SpellUi.trim(p, state.labels().equipHint(), button[2]);
            p.text(hint, button[0] + (button[2] - p.width(hint)) / 2, button[1] + 6, 0xFF9BE59A);
        }
    }

    private static void meter(SpellUi.Painter p, int x, int y, float amount, int argb) {
        p.fill(x, y, x + 134, y + 4, 0xFF2A2240);
        p.fill(x, y, x + Math.max(2, Math.round(134 * Math.min(1.0F, amount))), y + 4, argb);
    }
}
