package io.github.lukvi.verdenworld.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Desenho das telas de magia (medalhões, HUD e roda). Java puro, sobre um pincel simples,
 * para o jogo e a prévia em imagem usarem o mesmo desenho.
 */
public final class SpellUi {
    public interface Painter {
        void fill(int x1, int y1, int x2, int y2, int argb);
        void text(String text, int x, int y, int argb);
        int width(String text);
        /** Figura branca de textures/gui/magic, tingida. */
        void glyph(String glyph, int x, int y, int size, int argb);
        /** Modelo 3D do feitiço centrado em (x, y). */
        void model(String form, String school, int x, int y, int size, float age);
    }

    /** O que um espaço mostra. */
    public record Slot(String name, String effect, int cooldown, float cooldownLeft, int cost) {
        public boolean empty() { return effect.isEmpty() && name.isEmpty(); }
    }

    public static final String[] KEYS = {"Z", "X", "C", "V"};

    private SpellUi() { }

    public static String glyph(String kind) {
        return switch (kind) {
            case "bolt", "flurry" -> "bolt";
            case "barrage", "tempest", "breath" -> "rain";
            case "nova", "push", "stunburst", "stun" -> "nova";
            case "summon" -> "summon";
            case "heal", "cleanse", "meal", "drink" -> "heal";
            case "ward", "brace", "shield" -> "shield";
            case "cleave", "imbue" -> "blade";
            case "speed", "leap", "flight", "stealth" -> "wing";
            case "vision", "treasure", "blind" -> "eye";
            case "root", "fear", "dance", "charm", "curse", "venom" -> "spiral";
            case "form" -> "paw";
            case "blink", "swap", "recall" -> "portal";
            case "revive", "drain", "sacrifice" -> "heart";
            case "coin", "pickpocket", "unlock" -> "coin";
            case "wall", "trap" -> "wall";
            case "totem" -> "totem";
            case "invis" -> "ghost";
            default -> "bolt";
        };
    }

    /** Figura de um efeito; cada magia do Grimório tem a sua. */
    public static String icon(String effect) {
        if (effect.startsWith("spell:")) return switch (effect.substring(6)) {
            case "pirocinese" -> "flame";
            case "vento" -> "gust";
            case "telecinese" -> "lift";
            case "gelo" -> "snow";
            case "hidrocinese" -> "drop";
            case "teletransporte" -> "portal";
            case "geocinese" -> "wall";
            case "defesa" -> "shield";
            case "areia" -> "sand";
            case "nevoa" -> "mist";
            case "hipnose" -> "spiral";
            case "invisibilidade" -> "ghost";
            case "luz" -> "sun";
            case "metamorfose" -> "paw";
            case "aura_explosiva" -> "blast";
            case "pragas" -> "bug";
            case "crono" -> "clock";
            case "cura" -> "heal";
            case "magia_negra" -> "skull";
            case "thuum" -> "dragon";
            default -> "bolt";
        };
        return glyph(ArcaneArts.look(effect)[1]);
    }

    public static String schoolName(String school) {
        return switch (school) {
            case "fire" -> "Fogo";
            case "frost" -> "Gelo";
            case "storm" -> "Tempestade";
            case "shadow" -> "Sombra";
            case "light" -> "Luz";
            case "nature" -> "Natureza";
            case "blood" -> "Sangue";
            case "sound" -> "Som";
            case "wind" -> "Vento";
            case "earth" -> "Terra";
            case "steel" -> "Aço";
            default -> "Arcano";
        };
    }

    public static int shade(int rgb, float factor) {
        int r = Math.min(255, (int) ((rgb >> 16 & 255) * factor));
        int g = Math.min(255, (int) ((rgb >> 8 & 255) * factor));
        int b = Math.min(255, (int) ((rgb & 255) * factor));
        return r << 16 | g << 8 | b;
    }

    /** Retângulo de cantos chanfrados. */
    public static void chamfer(Painter p, int x, int y, int w, int h, int cut, int argb) {
        for (int row = 0; row < cut; row++) {
            int inset = cut - row;
            p.fill(x + inset, y + row, x + w - inset, y + row + 1, argb);
            p.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, argb);
        }
        p.fill(x, y + cut, x + w, y + h - cut, argb);
    }

    /** Moldura de painel com filete dourado. */
    public static void panel(Painter p, int x, int y, int w, int h) {
        chamfer(p, x - 2, y - 2, w + 4, h + 4, 5, 0xFF0B0810);
        chamfer(p, x - 1, y - 1, w + 2, h + 2, 4, 0xFFB08A4C);
        chamfer(p, x, y, w, h, 4, 0xF41C1628);
    }

    /** Medalhão com a figura da magia na cor da escola. */
    public static void medallion(Painter p, int x, int y, int size, String effect, boolean lit) {
        String[] look = ArcaneArts.look(effect);
        int color = ArcaneArts.color(look[0]);
        int cut = Math.max(3, size / 5);
        chamfer(p, x, y, size, size, cut, 0xFF0B0810);
        chamfer(p, x + 1, y + 1, size - 2, size - 2, cut - 1, 0xFF000000 | shade(color, lit ? 1.0F : 0.45F));
        chamfer(p, x + 2, y + 2, size - 4, size - 4, cut - 2, 0xFF000000 | shade(color, 0.22F));
        chamfer(p, x + 4, y + 4, size - 8, size - 8, Math.max(1, cut - 3), 0xFF000000 | shade(color, 0.34F));
        p.fill(x + cut, y + 2, x + size - cut, y + 3, 0x60FFFFFF);
        int glyph = size - 8;
        p.glyph(icon(effect), x + 5, y + 5, glyph, 0xC0000000);
        p.glyph(icon(effect), x + 4, y + 4, glyph, 0xFF000000 | (lit ? shade(color, 1.15F) : 0x77707F));
    }

    public static String trim(Painter p, String text, int width) {
        if (p.width(text) <= width) return text;
        String cut = text;
        while (cut.length() > 1 && p.width(cut + "…") > width) cut = cut.substring(0, cut.length() - 1);
        return cut.stripTrailing() + "…";
    }

    public static List<String> wrap(Painter p, String text, int width, int maxLines) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split("\\s+")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (p.width(next) <= width || line.isEmpty()) {
                line = next;
                continue;
            }
            lines.add(line);
            line = word;
        }
        if (!line.isEmpty()) lines.add(line);
        if (lines.size() > maxLines) {
            lines = new ArrayList<>(lines.subList(0, maxLines));
            lines.set(maxLines - 1, trim(p, lines.get(maxLines - 1) + " …", width));
        }
        return lines;
    }

    /** Barra de magias no canto inferior direito, com a escolhida em destaque e o botão de lançar. */
    public static void hud(Painter p, int screenW, int screenH, Slot[] slots, int selected, int aura, int maximum,
                           String castKey, String wheelKey, float age) {
        int width = 138;
        int left = screenW - width - 6;
        int bottom = screenH - 6;
        Slot chosen = slots[selected];
        String[] look = ArcaneArts.look(chosen.effect());
        int color = chosen.empty() ? 0x8B7DA8 : ArcaneArts.color(look[0]);

        // Cartão da magia escolhida.
        int cardTop = bottom - 72;
        chamfer(p, left - 1, cardTop - 1, width + 2, 36, 4, 0xC0000000 | shade(color, 0.8F));
        chamfer(p, left, cardTop, width, 34, 3, 0xE0151020);
        if (!chosen.empty()) {
            medallion(p, left + 3, cardTop + 3, 28, chosen.effect(), chosen.cooldown() == 0 && aura >= chosen.cost());
        }
        p.text(trim(p, chosen.empty() ? "Espaço vazio" : chosen.name(), width - 38), left + 35, cardTop + 4,
                0xFFFFF0D0);
        String status = chosen.empty() ? "Abra o Grimório" : chosen.cooldown() > 0 ? "Recarga " + chosen.cooldown() + "s"
                : aura < chosen.cost() ? "Aura insuficiente" : "Pronta";
        p.text(trim(p, status, width - 38), left + 35, cardTop + 14,
                chosen.cooldown() > 0 || aura < chosen.cost() ? 0xFFE08A7A : 0xFF9BE59A);
        String button = "[" + castKey + "] MIRAR/LANÇAR";
        p.text(button, left + 35, cardTop + 24, 0xFF000000 | shade(color, 1.1F));

        // Quatro espaços.
        int rowTop = bottom - 34;
        for (int i = 0; i < 4; i++) {
            Slot slot = slots[i];
            int size = i == selected ? 30 : 26;
            int x = left + i * 35 + (i == selected ? 0 : 2);
            int y = rowTop + (i == selected ? 0 : 4);
            if (i == selected) chamfer(p, x - 2, y - 2, size + 4, size + 4, 7,
                    ((int) (150 + 80 * Math.sin(age * 0.25F))) << 24 | 0xFFE9B0);
            if (slot.empty()) {
                chamfer(p, x, y, size, size, 5, 0xD0100C18);
                p.text("+", x + size / 2 - 2, y + size / 2 - 4, 0xFF5E5670);
            } else {
                medallion(p, x, y, size, slot.effect(), aura >= slot.cost());
                if (slot.cooldown() > 0) {
                    int cover = Math.max(1, Math.round((size - 2) * slot.cooldownLeft()));
                    p.fill(x + 1, y + size - 1 - cover, x + size - 1, y + size - 1, 0xC0050309);
                    String seconds = Integer.toString(slot.cooldown());
                    p.text(seconds, x + (size - p.width(seconds)) / 2, y + size / 2 - 4, 0xFFFFFFFF);
                }
            }
            p.fill(x - 1, y + size - 9, x + 7, y + size + 1, 0xF0150F20);
            p.text(KEYS[i], x + 1, y + size - 8, 0xFFFFE4AD);
        }

        // Barra de Aura segmentada.
        int auraTop = cardTop - 10;
        chamfer(p, left - 1, auraTop - 1, width + 2, 9, 2, 0xFF0B0810);
        int filled = (width - 2) * Math.max(0, Math.min(aura, maximum)) / Math.max(1, maximum);
        p.fill(left + 1, auraTop, left + 1 + filled, auraTop + 7, 0xFF7656D8);
        p.fill(left + 1, auraTop, left + 1 + filled, auraTop + 2, 0xFFC4AEFF);
        if (filled > 3) {
            int shine = (int) (age * 1.5F) % Math.max(1, filled - 2);
            p.fill(left + 1 + shine, auraTop, left + 3 + shine, auraTop + 7, 0x70FFFFFF);
        }
        for (int mark = 1; mark < 10; mark++)
            p.fill(left + mark * width / 10, auraTop, left + mark * width / 10 + 1, auraTop + 7, 0x50000000);
        String amount = "Aura " + aura + "/" + maximum;
        p.text(amount, left + width - p.width(amount), auraTop - 11, 0xFFD9CCFF);
        String hint = "[" + wheelKey + "] roda";
        p.text(trim(p, hint, width - p.width(amount) - 6), left, auraTop - 11, 0xFF8F86A3);
    }

    /** Posições dos quatro espaços na roda: cima, direita, baixo, esquerda. */
    public static int[] wheelSpot(int screenW, int screenH, int slot) {
        int[][] offsets = {{0, -68}, {80, 0}, {0, 68}, {-80, 0}};
        return new int[] {screenW / 2 + offsets[slot][0], screenH / 2 + offsets[slot][1]};
    }

    public static int wheelPick(int screenW, int screenH, double mouseX, double mouseY, int current) {
        double dx = mouseX - screenW / 2.0;
        double dy = mouseY - screenH / 2.0;
        if (dx * dx + dy * dy < 20 * 20) return current;
        if (Math.abs(dx) > Math.abs(dy)) return dx > 0 ? 1 : 3;
        return dy > 0 ? 2 : 0;
    }

    public static void wheel(Painter p, int screenW, int screenH, Slot[] slots, int hovered, float age) {
        int cx = screenW / 2;
        int cy = screenH / 2;
        p.fill(0, 0, screenW, screenH, 0x8008060E);
        for (int ray = 0; ray < 120; ray++) {
            double a = Math.PI * 2 * ray / 120 + age * 0.01;
            int x = cx + (int) Math.round(Math.cos(a) * 68);
            int y = cy + (int) Math.round(Math.sin(a) * 68);
            p.fill(x, y, x + 2, y + 2, ray % 5 == 0 ? 0xFFE9C678 : 0x90B08A4C);
        }
        Slot active = slots[hovered];
        if (!active.empty()) {
            String school = ArcaneArts.look(active.effect())[0];
            p.model(SpellMesh.projectile(school), school, cx, cy, 52, age);
        }
        for (int i = 0; i < 4; i++) {
            Slot slot = slots[i];
            int[] at = wheelSpot(screenW, screenH, i);
            int size = i == hovered ? 44 : 36;
            int x = at[0] - size / 2;
            int y = at[1] - size / 2;
            if (i == hovered) chamfer(p, x - 3, y - 3, size + 6, size + 6, 10, 0xE0FFE9B0);
            if (slot.empty()) chamfer(p, x, y, size, size, 8, 0xE0100C18);
            else medallion(p, x, y, size, slot.effect(), slot.cooldown() == 0);
            p.fill(x - 2, y - 2, x + 9, y + 9, 0xF0150F20);
            p.text(KEYS[i], x + 1, y, 0xFFFFE4AD);
            if (slot.cooldown() > 0) {
                String seconds = slot.cooldown() + "s";
                p.text(seconds, at[0] - p.width(seconds) / 2, at[1] - 4, 0xFFFFFFFF);
            }
        }
        if (!active.empty()) {
            String[] look = ArcaneArts.look(active.effect());
            String line = SpellUi.schoolName(look[0]) + " · " + active.cost() + " de Aura";
            p.text(active.name(), cx - p.width(active.name()) / 2, cy + 98, 0xFFFFF0D0);
            p.text(line, cx - p.width(line) / 2, cy + 109,
                    0xFF000000 | ArcaneArts.color(look[0]));
        }
    }
}
