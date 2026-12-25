package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.GrimoireSpells;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.text.Normalizer;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Códice portátil de consulta: exibe fielmente habilidades registradas no Tomo. */
public final class GrimoireScreen extends Screen {
    private static final int PANEL_W = 390;
    private static final int PANEL_H = 306;
    private final RpgCanon canon = VerdenWorldMod.rpgCanon();
    private final List<RpgCanon.CharacterClass> classes = withGrimoire(canon);
    private int classIndex;
    private int subclassIndex;
    private int abilityIndex;
    private int left;
    private int top;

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
        context.fill(0, 0, width, height, 0xC0101713);
        context.fill(left - 5, top - 5, left + PANEL_W + 5, top + PANEL_H + 5, 0xFF101713);
        context.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFF8B7048);
        context.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, 0xFF17221C);
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF202A25);
        context.fill(left + 2, top + 2, left + PANEL_W - 2, top + 32, 0xFF30463B);
        context.fill(left + 2, top + 30, left + PANEL_W - 2, top + 32, 0xFF80613B);
        context.fill(left + 10, top + 7, left + 12, top + 26, 0xFFE3BC78);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.title"),
                left + 18, top + 11, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.subtitle"),
                left + 16, top + 43, 0xFFD8D8C9);
        context.fill(left + 14, top + 58, left + PANEL_W - 14, top + 59, 0xFF526454);

        // Um Tomo incompleto ou um arquivo de dados temporariamente vazio não pode
        // derrubar a tela: apresente um estado vazio legível e preserve a navegação.
        if (classes.isEmpty()) {
            context.fill(left + 14, top + 76, left + PANEL_W - 14, top + 266, 0xFF18221D);
            context.fill(left + 18, top + 80, left + 20, top + 262, 0xFF80613B);
            drawMagicSigil(context, left + 30, top + 94, "arcano");
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.title"),
                    left + 56, top + 98, 0xFFF0E5CE);
            drawWrapped(context, tr("screen.verden_world.grimoire.empty.description"),
                    left + 30, top + 128, PANEL_W - 60, 4, 12, 0xFFBFB39C);
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.abilities"),
                    left + 30, top + 190, 0xFFBFB39C);
            return;
        }

        RpgCanon.CharacterClass characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        if (subclasses.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.empty.subclass"),
                    left + 18, top + 90, 0xFFE5DDCC);
            return;
        }
        subclassIndex = Math.floorMod(subclassIndex, subclasses.size());
        RpgCanon.Subclass subclass = subclasses.get(subclassIndex);
        List<RpgCanon.Ability> abilities = subclass.abilities();
        abilityIndex = abilities.isEmpty() ? 0 : Math.floorMod(abilityIndex, abilities.size());

        drawSelector(context, tr("screen.verden_world.grimoire.path"), characterClass.cac() == 0 ? characterClass.name()
                : characterClass.name() + " · CAC " + characterClass.cac(),
                top + 72);
        drawSelector(context, tr("screen.verden_world.grimoire.trail"), subclass.name(), top + 104);

        drawWrapped(context, characterClass.summary(), left + 18, top + 137, PANEL_W - 36, 2, 10, 0xFFBFB39C);
        context.fill(left + 14, top + 163, left + PANEL_W - 14, top + 164, 0xFF756044);

        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.verden_world.grimoire.ability_count", abilities.isEmpty() ? "0/0" : (abilityIndex + 1) + "/" + abilities.size()),
                left + 18, top + 176, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal("‹"), left + PANEL_W - 78, top + 176, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal("›"), left + PANEL_W - 28, top + 176, 0xFFFFD98E);

        if (abilities.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.no_trail_abilities"),
                    left + 18, top + 196, 0xFFE5DDCC);
        } else {
            RpgCanon.Ability ability = abilities.get(abilityIndex);
            drawMagicSigil(context, left + 18, top + 196, ability.name() + " " + ability.description());
            context.drawTextWithShadow(textRenderer, Text.literal(ability.name()),
                    left + 40, top + 196, 0xFFF0E5CE);
            drawWrapped(context, ability.description(), left + 40, top + 211, PANEL_W - 58, 2, 11, 0xFFE5DDCC);
            drawWrapped(context, ruleSummary(ability.description()), left + 40, top + 234,
                    PANEL_W - 58, 1, 10, 0xFFFFD98E);
        }

        if (!abilities.isEmpty()) {
            RpgCanon.Ability selected = abilities.get(abilityIndex);
            String selectedId = abilityId(characterClass.name(), subclass.name(), selected.name());
            // O servidor é a fonte de verdade para custo, pré-requisitos e disponibilidade.
            // Não duplicar preços nem inferir implementação pelo nome da habilidade na interface.
            if (showingSpells())
                drawButton(context, left + 16, top + 254, 142, 20, tr("screen.verden_world.grimoire.learn"));
            else
                drawButton(context, left + 16, top + 254, 142, 20, tr("screen.verden_world.grimoire.equip"));

            for (int slot = 0; slot < 4; slot++)
                drawButton(context, left + 164 + slot * 51, top + 254, 47, 20, Text.translatable("screen.verden_world.grimoire.slot", slot + 1).getString());
            context.drawTextWithShadow(textRenderer,
                    Text.translatable("screen.verden_world.grimoire.controls.primary"),
                    left + 18, top + 278, 0xFFBFB39C);
            context.drawTextWithShadow(textRenderer,
                    Text.translatable("screen.verden_world.grimoire.controls.secondary"),
                    left + 18, top + 290, 0xFFBFB39C);
        } else {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.empty_trail"),
                    left + 18, top + 263, 0xFFBFB39C);
        }
    }

    /** Resume apenas números e limites que já aparecem literalmente no texto do Tomo. */
    private String ruleSummary(String description) {
        var profile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(description);
        List<String> facts = new ArrayList<>();
        profile.damage().ifPresent(dice -> facts.add(Text.translatable(
                "screen.verden_world.grimoire.rule.damage", dice.dice() + "d" + dice.sides()
                        + (dice.modifier() > 0 ? "+" + dice.modifier()
                        : dice.modifier() < 0 ? Integer.toString(dice.modifier()) : "")).getString()));
        if (profile.durationSeconds().isPresent()) facts.add(Text.translatable(
                "screen.verden_world.grimoire.rule.duration", profile.durationSeconds().getAsInt() / 60).getString());
        if (profile.usesPerDay().isPresent()) facts.add(Text.translatable(
                "screen.verden_world.grimoire.rule.daily", profile.usesPerDay().getAsInt()).getString());
        if (profile.usesPerWeek().isPresent()) facts.add(Text.translatable(
                "screen.verden_world.grimoire.rule.weekly", profile.usesPerWeek().getAsInt()).getString());
        if (profile.hitsToBreak().isPresent()) facts.add(Text.translatable(
                "screen.verden_world.grimoire.rule.hits", profile.hitsToBreak().getAsInt()).getString());
        return facts.isEmpty() ? tr("screen.verden_world.grimoire.rule.unspecified")
                : String.join(" · ", facts);
    }

    /**
     * Sigilos pixel art próprios para distinguir visualmente famílias de efeitos.
     * A classificação é apenas uma adaptação de interface; não altera o cânone nem a mecânica.
     */
    private static String tr(String key) { return Text.translatable(key).getString(); }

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
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFF536B57);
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
        context.fill(left + 14, y - 5, left + PANEL_W - 14, y + 19, 0xFF29372F);
        context.fill(left + 14, y - 5, left + 16, y + 19, 0xFF80613B);
        context.drawTextWithShadow(textRenderer, Text.literal(label), left + 18, y, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal("‹"), left + 111, y, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer,
                Text.literal(textRenderer.trimToWidth(value, PANEL_W - 165)),
                left + 128, y, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("›"), left + PANEL_W - 27, y, 0xFFFFD98E);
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
            context.drawTextWithShadow(textRenderer, Text.literal(lines.get(i)), x, y + i * lineHeight, color);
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
            // Enter aprende uma magia do Grimório; numa habilidade inata, equipa.
            if (showingSpells()) submitSelectedAbility("learn", -1);
            else submitSelectedAbility("equip", 0);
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
        if (y >= 252 && y <= 276) {
            List<RpgCanon.Subclass> subclasses = new ArrayList<>(classes.get(classIndex).subclasses().values());
            if (subclasses.isEmpty() || subclasses.get(subclassIndex).abilities().isEmpty()) return true;
            RpgCanon.Ability ability = subclasses.get(subclassIndex).abilities().get(abilityIndex);
            String key = abilityId(classes.get(classIndex).name(), subclasses.get(subclassIndex).name(), ability.name());
            if (x >= 16 && x <= 158) {
                ClientPlayNetworking.send(new VerdenAbilityPayload(
                        showingSpells() ? "learn" : "equip", key, showingSpells() ? -1 : 0));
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

    /** Magias do Grimório são compradas; habilidades de classe já são inatas. */
    private boolean showingSpells() {
        return !classes.isEmpty() && classes.get(Math.floorMod(classIndex, classes.size()))
                .name().equals(GrimoireSpells.BOOK);
    }

    @Override
    public boolean shouldPause() { return false; }
}
