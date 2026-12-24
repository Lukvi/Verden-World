package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.core.GrimoireSpells;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.text.Normalizer;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Códice portátil de consulta: exibe fielmente habilidades registradas no Tomo. */
public final class GrimoireScreen extends Screen {
    private static final int PANEL_W = 390;
    private static final int PANEL_H = 286;
    private final RpgCanon canon = VerdenWorldMod.rpgCanon();
    private final List<RpgCanon.CharacterClass> classes = withGrimoire(canon);
    private int classIndex;
    private int subclassIndex;
    private int abilityIndex;
    private int left;
    private int top;
    private final long openedAt = Util.getMeasuringTimeMs();

    /** As magias do Grimório abrem a tela; as habilidades de classe vêm depois. */
    private static List<RpgCanon.CharacterClass> withGrimoire(RpgCanon canon) {
        var categories = new java.util.LinkedHashMap<String, List<RpgCanon.Ability>>();
        for (var spell : GrimoireSpells.ALL)
            categories.computeIfAbsent(spell.category(), ignored -> new ArrayList<>()).add(new RpgCanon.Ability(
                    spell.name(), spell.description() + " (" + spell.price() + " Mønters, "
                    + spell.auraCost() + " de Aura)"));
        var subclasses = new java.util.LinkedHashMap<String, RpgCanon.Subclass>();
        categories.forEach((name, spells) -> subclasses.put(name, new RpgCanon.Subclass(name, "", "", "", spells)));
        var result = new ArrayList<RpgCanon.CharacterClass>();
        result.add(new RpgCanon.CharacterClass(GrimoireSpells.BOOK, 0,
                "Magias que qualquer um pode estudar, pagando em Mønters.", subclasses));
        result.addAll(canon.classes().values());
        return result;
    }

    public GrimoireScreen() {
        super(Text.translatable("item.verden_world.grimoire"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // O livro surge aos poucos: o fundo escurece em um quarto de segundo.
        float opening = Math.min(1.0F, (Util.getMeasuringTimeMs() - openedAt) / 250.0F);
        context.fill(0, 0, width, height, (int) (0xC0 * opening) << 24 | 0x100C0A);
        drawBook(context);
        context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.title"),
                left + PANEL_W / 2, top + 11, 0xFFFFE2A0);
        context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.subtitle"),
                left + 16, top + 43, 0xFF6B4A2B, false);
        context.fill(left + 14, top + 58, left + PANEL_W - 14, top + 59, 0xFFA8845A);

        // Um Tomo incompleto ou um arquivo de dados temporariamente vazio não pode
        // derrubar a tela: apresente um estado vazio legível e preserve a navegação.
        if (classes.isEmpty()) {
            context.fill(left + 14, top + 76, left + PANEL_W - 14, top + 266, 0xFFDDC794);
            context.fill(left + 18, top + 80, left + 20, top + 262, 0xFF8E6A3A);
            drawMagicSigil(context, left + 30, top + 94, "arcano");
            context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.title"),
                    left + 56, top + 98, 0xFF2E1C10, false);
            drawWrapped(context, tr("screen.verden_world.grimoire.empty.description"),
                    left + 30, top + 128, PANEL_W - 60, 4, 12, 0xFF6B4A2B);
            context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.abilities"),
                    left + 30, top + 190, 0xFF6B4A2B, false);
            return;
        }

        RpgCanon.CharacterClass characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        if (subclasses.isEmpty()) {
            context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.subclass"),
                    left + 18, top + 90, 0xFF3E2A18, false);
            return;
        }
        subclassIndex = Math.floorMod(subclassIndex, subclasses.size());
        RpgCanon.Subclass subclass = subclasses.get(subclassIndex);
        List<RpgCanon.Ability> abilities = subclass.abilities();
        abilityIndex = abilities.isEmpty() ? 0 : Math.floorMod(abilityIndex, abilities.size());

        drawSelector(context, tr("screen.verden_world.grimoire.path"), characterClass.cac() == 0 ? characterClass.name() : characterClass.name() + " · CAC " + characterClass.cac(),
                top + 72);
        drawSelector(context, tr("screen.verden_world.grimoire.trail"), subclass.name(), top + 104);

        drawWrapped(context, characterClass.summary(), left + 18, top + 137, PANEL_W - 36, 2, 10, 0xFF6B4A2B);
        context.fill(left + 14, top + 163, left + PANEL_W - 14, top + 164, 0xFFA8845A);

        context.drawText(textRenderer,
                Text.translatable("screen.verden_world.grimoire.ability_count", abilities.isEmpty() ? "0/0" : (abilityIndex + 1) + "/" + abilities.size()),
                left + 18, top + 176, 0xFF8A1F1F, false);
        context.drawText(textRenderer, Text.literal("‹"), left + PANEL_W - 78, top + 176, 0xFF8A1F1F, false);
        context.drawText(textRenderer, Text.literal("›"), left + PANEL_W - 28, top + 176, 0xFF8A1F1F, false);

        if (abilities.isEmpty()) {
            context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.no_trail_abilities"),
                    left + 18, top + 196, 0xFF3E2A18, false);
        } else {
            RpgCanon.Ability ability = abilities.get(abilityIndex);
            drawMagicSigil(context, left + 18, top + 196, ability.name() + " " + ability.description());
            context.drawText(textRenderer, Text.literal(ability.name()),
                    left + 40, top + 196, 0xFF2E1C10, false);
            drawWrapped(context, ability.description(), left + 40, top + 211, PANEL_W - 58, 2, 11, 0xFF3E2A18);
        }

        if (!abilities.isEmpty()) {
            RpgCanon.Ability selected = abilities.get(abilityIndex);
            String selectedId = abilityId(characterClass.name(), subclass.name(), selected.name());
            // O servidor é a fonte de verdade para custo, pré-requisitos e disponibilidade.
            // Não duplicar preços nem inferir implementação pelo nome da habilidade na interface.
            drawButton(context, left + 16, top + 238, 142, 20, tr("screen.verden_world.grimoire.learn"));

            for (int slot = 0; slot < 4; slot++)
                drawButton(context, left + 164 + slot * 51, top + 238, 47, 20, tr("screen.verden_world.grimoire.slot", slot + 1));
            context.drawText(textRenderer,
                    Text.translatable("screen.verden_world.grimoire.controls.primary"),
                    left + 18, top + 260, 0xFF6B4A2B, false);
            context.drawText(textRenderer,
                    Text.translatable("screen.verden_world.grimoire.controls.secondary"),
                    left + 18, top + 272, 0xFF6B4A2B, false);
        } else {
            context.drawText(textRenderer, Text.translatable("screen.verden_world.grimoire.empty_trail"),
                    left + 18, top + 263, 0xFF6B4A2B, false);
        }
    }

    /**
     * Sigilos pixel art próprios para distinguir visualmente famílias de efeitos.
     * A classificação é apenas uma adaptação de interface; não altera o cânone nem a mecânica.
     */
    private static String tr(String key, Object... args) { return Text.translatable(key, args).getString(); }

    /** Capa de couro com cantoneiras de latão, folhas empilhadas, pergaminho e fita marcadora. */
    private void drawBook(DrawContext context) {
        int right = left + PANEL_W, bottom = top + PANEL_H;
        context.fill(left - 11, top - 9, right + 11, bottom + 11, 0xFF1C0F0A);
        context.fill(left - 9, top - 7, right + 9, bottom + 9, 0xFF5A2E1E);
        context.fill(left - 6, top - 4, right + 6, bottom + 6, 0xFF3D1F14);
        for (int page = 4; page > 0; page--)
            context.fill(left + page, top + page, right + page, bottom + page, page % 2 == 0 ? 0xFFC9B488 : 0xFFEADBB4);
        context.fill(left, top, right, bottom, 0xFFE8D6AC);
        context.fillGradient(left, top, right, bottom, 0x00FFF4D6, 0x30A07840);
        context.fill(left, top, left + 6, bottom, 0x40603A20);
        context.fill(left + 2, top + 2, right - 2, top + 30, 0xFF5A2E1E);
        context.fill(left + 2, top + 30, right - 2, top + 32, 0xFFC49A4A);
        context.fill(right - 44, bottom - 3, right - 34, bottom + 20, 0xFF8E2430);
        context.fill(right - 44, bottom + 16, right - 40, bottom + 20, 0xFF3D1F14);
        for (int x : new int[]{left - 9, right - 5})
            for (int y : new int[]{top - 7, bottom - 5}) {
                context.fill(x, y, x + 14, y + 14, 0xFFC49A4A);
                context.fill(x + 4, y + 4, x + 10, y + 10, 0xFF7A5A24);
            }
    }

    private void drawMagicSigil(DrawContext context, int x, int y, String description) {
        String value = description.toLowerCase(Locale.ROOT);
        String[] pattern;
        int primary;
        int secondary;
        int highlight = 0xFFFFE7C2;
        if (value.contains("cura") || value.contains("curar") || value.contains("healing")) {
            primary = 0xFF4F9B78; secondary = 0xFFA7E2B2;
            pattern = new String[] {"00011000", "00011000", "00111100", "11111111",
                    "11111111", "00111100", "00011000", "00011000"};
        } else if (value.contains("fogo") || value.contains("chama") || value.contains("raio")
                || value.contains("relâmpago") || value.contains("fire")) {
            primary = 0xFFB85D36; secondary = 0xFFF0B45B;
            pattern = new String[] {"00011000", "00111100", "00101100", "01101110",
                    "01111110", "00111100", "00011000", "00010000"};
        } else if (value.contains("barreira") || value.contains("escudo")
                || value.contains("proteção") || value.contains("defesa")) {
            primary = 0xFF477EAA; secondary = 0xFF9ED2E7;
            pattern = new String[] {"00111100", "01111110", "11111111", "11111111",
                    "01111110", "00111100", "00011000", "00011000"};
        } else if (value.contains("invis") || value.contains("sombra") || value.contains("veneno")) {
            primary = 0xFF70559A; secondary = 0xFFC3A7E8;
            pattern = new String[] {"00011000", "01111110", "11011011", "10111101",
                    "10111101", "11011011", "01111110", "00011000"};
        } else {
            primary = 0xFF8065B5; secondary = 0xFFC6B4EF;
            pattern = new String[] {"00011000", "00111100", "01111110", "11111111",
                    "11111111", "01111110", "00111100", "00011000"};
        }
        context.fill(x, y, x + 18, y + 18, 0xFF111914);
        context.fill(x + 1, y + 1, x + 17, y + 17, 0xFF29332D);
        for (int row = 0; row < pattern.length; row++) {
            for (int col = 0; col < pattern[row].length(); col++) {
                if (pattern[row].charAt(col) == '1') {
                    int color = (row + col) % 3 == 0 ? secondary : primary;
                    context.fill(x + 2 + col * 2, y + 2 + row * 2,
                            x + 4 + col * 2, y + 4 + row * 2, color);
                }
            }
        }
        context.fill(x + 8, y + 8, x + 10, y + 10, highlight);
    }

    private void drawButton(DrawContext context, int x, int y, int width, int height, String label) {
        context.fill(x, y, x + width, y + height, 0xFF111914);
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF6E3A24);
        context.fill(x + 1, y + 1, x + width - 1, y + 2, 0xFFE3BC78);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + width / 2,
                y + Math.max(2, (height - 9) / 2), 0xFFFFE4AD);
    }

    private String abilityId(String characterClass, String subclass, String ability) {
        return slug(characterClass) + "." + slug(subclass) + "." + slug(ability);
    }

    private String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    private void drawSelector(DrawContext context, String label, String value, int y) {
        context.fill(left + 14, y - 5, left + PANEL_W - 14, y + 19, 0xFFD9C290);
        context.fill(left + 14, y - 5, left + 16, y + 19, 0xFF8E6A3A);
        context.drawText(textRenderer, Text.literal(label), left + 18, y, 0xFF6B4A2B, false);
        context.drawText(textRenderer, Text.literal("‹"), left + 111, y, 0xFF8A1F1F, false);
        context.drawText(textRenderer,
                Text.literal(textRenderer.trimToWidth(value, PANEL_W - 165)),
                left + 128, y, 0xFF2E1C10, false);
        context.drawText(textRenderer, Text.literal("›"), left + PANEL_W - 27, y, 0xFF8A1F1F, false);
    }

    private void drawWrapped(DrawContext context, String value, int x, int y, int maxWidth,
                             int maxLines, int lineHeight, int color) {
        if (value == null || value.isBlank() || maxLines <= 0) return;
        String[] words = value.trim().replaceAll("\\s+", " ").split(" ");
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        boolean truncated = false;

        for (int wordIndex = 0; wordIndex < words.length && !truncated; wordIndex++) {
            String remaining = words[wordIndex];
            String candidate = line.isEmpty() ? remaining : line + " " + remaining;
            if (textRenderer.getWidth(candidate) <= maxWidth) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }

            if (!line.isEmpty()) {
                lines.add(line.toString());
                line.setLength(0);
                if (lines.size() >= maxLines) {
                    truncated = true;
                    break;
                }
            }

            while (!remaining.isEmpty() && textRenderer.getWidth(remaining) > maxWidth) {
                String part = textRenderer.trimToWidth(remaining, maxWidth);
                if (part.isEmpty()) {
                    truncated = true;
                    break;
                }
                lines.add(part);
                remaining = remaining.substring(part.length());
                if (lines.size() >= maxLines) {
                    truncated = !remaining.isEmpty() || wordIndex < words.length - 1;
                    break;
                }
            }
            if (!truncated) line.append(remaining);
        }

        if (!truncated && !line.isEmpty()) {
            if (lines.size() < maxLines) lines.add(line.toString());
            else truncated = true;
        }
        if (truncated && !lines.isEmpty()) {
            int last = lines.size() - 1;
            String visible = lines.get(last);
            while (!visible.isEmpty() && textRenderer.getWidth(visible + "…") > maxWidth)
                visible = visible.substring(0, visible.length() - 1);
            lines.set(last, visible + "…");
        }
        for (int i = 0; i < lines.size(); i++)
            context.drawText(textRenderer, Text.literal(lines.get(i)), x, y + i * lineHeight, color, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Nunca bloquear Escape: o jogador precisa conseguir fechar a tela mesmo
        // quando o Tomo estiver sem dados.
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || classes.isEmpty()) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        RpgCanon.CharacterClass characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        if (keyCode == GLFW.GLFW_KEY_A || keyCode == GLFW.GLFW_KEY_D) {
            classIndex = Math.floorMod(classIndex + (keyCode == GLFW.GLFW_KEY_A ? -1 : 1), classes.size());
            subclassIndex = 0;
            abilityIndex = 0;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_W || keyCode == GLFW.GLFW_KEY_S) {
            if (!subclasses.isEmpty()) {
                subclassIndex = Math.floorMod(subclassIndex + (keyCode == GLFW.GLFW_KEY_W ? -1 : 1), subclasses.size());
                abilityIndex = 0;
            }
            return true;
        }
        if (subclasses.isEmpty()) return super.keyPressed(keyCode, scanCode, modifiers);
        RpgCanon.Subclass subclass = subclasses.get(Math.floorMod(subclassIndex, subclasses.size()));
        List<RpgCanon.Ability> abilities = subclass.abilities();
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT) {
            if (!abilities.isEmpty()) {
                abilityIndex = Math.floorMod(abilityIndex + (keyCode == GLFW.GLFW_KEY_LEFT ? -1 : 1), abilities.size());
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            submitSelectedAbility("learn", -1);
            return true;
        }
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_4) {
            submitSelectedAbility("equip", keyCode - GLFW.GLFW_KEY_1);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void submitSelectedAbility(String action, int slot) {
        if (classes.isEmpty()) return;
        RpgCanon.CharacterClass characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        if (subclasses.isEmpty()) return;
        RpgCanon.Subclass subclass = subclasses.get(Math.floorMod(subclassIndex, subclasses.size()));
        List<RpgCanon.Ability> abilities = subclass.abilities();
        if (abilities.isEmpty()) return;
        RpgCanon.Ability ability = abilities.get(Math.floorMod(abilityIndex, abilities.size()));
        String key = abilityId(characterClass.name(), subclass.name(), ability.name());
        ClientPlayNetworking.send(new VerdenAbilityPayload(action, key, slot));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        // O estado vazio também precisa ser seguro para cliques nas áreas dos seletores.
        if (classes.isEmpty()) return true;
        int x = (int) mouseX - left;
        int y = (int) mouseY - top;
        if (x < 0 || x > PANEL_W || y < 0 || y > PANEL_H) return super.mouseClicked(mouseX, mouseY, button);
        if (y >= 64 && y <= 88) {
            classIndex = Math.floorMod(classIndex + (x < 120 ? -1 : 1), classes.size());
            subclassIndex = 0;
            abilityIndex = 0;
            return true;
        }
        if (y >= 96 && y <= 120) {
            List<RpgCanon.Subclass> subclasses = new ArrayList<>(classes.get(classIndex).subclasses().values());
            if (!subclasses.isEmpty()) subclassIndex = Math.floorMod(subclassIndex + (x < 120 ? -1 : 1), subclasses.size());
            abilityIndex = 0;
            return true;
        }
        if (y >= 168 && y <= 190 && x >= PANEL_W - 92) {
            List<RpgCanon.Subclass> subclasses = new ArrayList<>(classes.get(classIndex).subclasses().values());
            if (!subclasses.isEmpty()) {
                int count = subclasses.get(subclassIndex).abilities().size();
                if (count > 0) abilityIndex = Math.floorMod(abilityIndex + (x < PANEL_W - 52 ? -1 : 1), count);
            }
            return true;
        }
        if (y >= 236 && y <= 260) {
            List<RpgCanon.Subclass> subclasses = new ArrayList<>(classes.get(classIndex).subclasses().values());
            if (subclasses.isEmpty() || subclasses.get(subclassIndex).abilities().isEmpty()) return true;
            RpgCanon.Ability ability = subclasses.get(subclassIndex).abilities().get(abilityIndex);
            String key = abilityId(classes.get(classIndex).name(), subclasses.get(subclassIndex).name(), ability.name());
            if (x >= 16 && x <= 158) {
                ClientPlayNetworking.send(new VerdenAbilityPayload("learn", key, -1));
                return true;
            }
            if (x >= 164 && x < 368) {
                int slot = Math.min(3, (x - 164) / 51);
                ClientPlayNetworking.send(new VerdenAbilityPayload("equip", key, slot));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
