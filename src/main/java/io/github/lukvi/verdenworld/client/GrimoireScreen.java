package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import java.text.Normalizer;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/** Códice portátil de consulta: exibe fielmente habilidades registradas no Tomo. */
public final class GrimoireScreen extends Screen {
    private static final int PANEL_W = 390;
    private static final int PANEL_H = 286;
    private static Set<String> learnedAbilities = Set.of();
    private static List<String> equippedAbilities = List.of();
    private static Set<String> pageLearnedAbilities = Set.of();
    private static Set<String> discoveredLore = Set.of();

    public static void updateAbilityState(String data) {
        String[] parts = data == null ? new String[0] : data.split(";", 4);
        Set<String> learned = new HashSet<>();
        if (parts.length > 0 && !parts[0].isBlank())
            learned.addAll(List.of(parts[0].split(",")));
        List<String> equipped = new ArrayList<>();
        if (parts.length > 1) equipped.addAll(List.of(parts[1].split(",", -1)));
        while (equipped.size() < 4) equipped.add("");
        learnedAbilities = Set.copyOf(learned);
        equippedAbilities = List.copyOf(equipped.subList(0, 4));
        Set<String> fromPages = new HashSet<>();
        if (parts.length > 2 && !parts[2].isBlank())
            fromPages.addAll(List.of(parts[2].split(",")));
        pageLearnedAbilities = Set.copyOf(fromPages);
        Set<String> lore = new HashSet<>();
        if (parts.length > 3 && !parts[3].isBlank()) lore.addAll(List.of(parts[3].split(",")));
        discoveredLore = Set.copyOf(lore);
    }
    private final RpgCanon canon = VerdenWorldMod.rpgCanon();
    private final List<RpgCanon.CharacterClass> classes = new ArrayList<>(canon.classes().values());
    private int classIndex;
    private int subclassIndex;
    private int abilityIndex;
    private int left;
    private int top;
    private boolean journalView;

    public GrimoireScreen() {
        super(Text.translatable("item.verden_world.grimoire"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA8000000);
        context.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFF17130F);
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF30271F);
        context.fill(left + 2, top + 2, left + PANEL_W - 2, top + 32, 0xFF59432D);
        context.drawTextWithShadow(textRenderer, Text.literal("GRIMÓRIO DE VERDEN"),
                left + 14, top + 11, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer, Text.literal("Compêndio de consulta · registros do Tomo"),
                left + 16, top + 43, 0xFFD8C9A8);
        drawButton(context, left + 16, top + 55, 174, 17, journalView ? "HABILIDADES" : "CATÁLOGO");
        drawButton(context, left + 200, top + 55, 174, 17, journalView ? "CADERNO DE DESCOBERTAS" : "CADERNO");

        if (journalView) {
            renderJournal(context);
            return;
        }

        RpgCanon.CharacterClass characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        if (subclasses.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Nenhuma subclasse registrada."),
                    left + 18, top + 90, 0xFFE5DDCC);
            return;
        }
        subclassIndex = Math.floorMod(subclassIndex, subclasses.size());
        RpgCanon.Subclass subclass = subclasses.get(subclassIndex);
        List<RpgCanon.Ability> abilities = subclass.abilities();
        abilityIndex = abilities.isEmpty() ? 0 : Math.floorMod(abilityIndex, abilities.size());

        drawSelector(context, "CAMINHO", characterClass.name() + " · CAC " + characterClass.cac(),
                top + 72);
        drawSelector(context, "TRILHA", subclass.name(), top + 104);

        drawWrapped(context, characterClass.summary(), left + 18, top + 137, PANEL_W - 36, 2, 10, 0xFFBFB39C);
        context.fill(left + 14, top + 163, left + PANEL_W - 14, top + 164, 0xFF756044);

        context.drawTextWithShadow(textRenderer,
                Text.literal("HABILIDADE " + (abilities.isEmpty() ? "0/0" : (abilityIndex + 1) + "/" + abilities.size())),
                left + 18, top + 176, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal("‹"), left + PANEL_W - 78, top + 176, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal("›"), left + PANEL_W - 28, top + 176, 0xFFFFD98E);

        if (abilities.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Nenhuma habilidade listada para esta trilha."),
                    left + 18, top + 196, 0xFFE5DDCC);
        } else {
            RpgCanon.Ability ability = abilities.get(abilityIndex);
            context.drawTextWithShadow(textRenderer, Text.literal(ability.name()),
                    left + 18, top + 196, 0xFFF0E5CE);
            drawWrapped(context, ability.description(), left + 18, top + 211, PANEL_W - 36, 2, 11, 0xFFE5DDCC);
        }

        if (!abilities.isEmpty()) {
            RpgCanon.Ability selected = abilities.get(abilityIndex);
            String selectedId = abilityId(characterClass.name(), subclass.name(), selected.name());
            int studyLevels = switch (selected.name()) {
                case "Raio de Luz" -> 3;
                case "Bola de Fogo" -> 4;
                case "Cura" -> 3;
                default -> -1;
            };
            boolean learned = learnedAbilities.contains(selectedId);
            drawButton(context, left + 16, top + 238, 142, 20,
                    studyLevels < 0 ? "EM ADAPTAÇÃO"
                            : learned ? "APRENDIDA" : "ESTUDAR · " + studyLevels + " níveis");
            for (int slot = 0; slot < 4; slot++) {
                boolean equipped = slot < equippedAbilities.size()
                        && selectedId.equals(equippedAbilities.get(slot));
                drawButton(context, left + 164 + slot * 51, top + 238, 47, 20,
                        "S" + (slot + 1) + (equipped ? " ✓" : ""));
            }
            context.drawTextWithShadow(textRenderer, Text.literal("Z / X / C / V: usar habilidades equipadas"),
                    left + 18, top + 263, 0xFFBFB39C);
        } else {
            context.drawTextWithShadow(textRenderer, Text.literal("Esta trilha ainda não possui habilidades listadas."),
                    left + 18, top + 263, 0xFFBFB39C);
        }
    }

    private void renderJournal(DrawContext context) {
        List<String> abilities = new ArrayList<>(learnedAbilities);
        abilities.sort(String::compareTo);
        List<String> relics = new ArrayList<>(discoveredLore);
        relics.sort(String::compareTo);
        context.drawTextWithShadow(textRenderer,
                Text.literal("CADERNO PESSOAL · " + (abilities.size() + relics.size()) + " descobertas"),
                left + 18, top + 88, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer,
                Text.literal("Conhecimentos e vestígios que você encontrou em Verden."),
                left + 18, top + 105, 0xFFD8C9A8);
        context.drawTextWithShadow(textRenderer, Text.literal("HABILIDADES ASSIMILADAS"),
                left + 18, top + 126, 0xFFFFD98E);
        if (abilities.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Nenhuma habilidade registrada."),
                    left + 22, top + 143, 0xFFBFB39C);
        } else {
            int visible = Math.min(4, abilities.size());
            for (int i = 0; i < visible; i++) {
                String id = abilities.get(i);
                int y = top + 143 + i * 17;
                String source = pageLearnedAbilities.contains(id) ? "PÁGINA" : "ESTUDO";
                context.fill(left + 15, y - 3, left + PANEL_W - 15, y + 13, 0xFF403529);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth(resolveAbilityName(id), 245)),
                        left + 22, y, 0xFFF0E5CE);
                context.drawTextWithShadow(textRenderer, Text.literal(source),
                        left + PANEL_W - 22 - textRenderer.getWidth(source), y,
                        pageLearnedAbilities.contains(id) ? 0xFF9FE0C0 : 0xFFFFD98E);
            }
            if (abilities.size() > 4)
                context.drawTextWithShadow(textRenderer, Text.literal("+" + (abilities.size() - 4) + " outras"),
                        left + 22, top + 211, 0xFFBFB39C);
        }
        context.drawTextWithShadow(textRenderer, Text.literal("RELÍQUIAS E MEMÓRIAS"),
                left + 18, top + 226, 0xFFFFD98E);
        if (relics.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("Ainda não há relíquias catalogadas."),
                    left + 22, top + 244, 0xFFBFB39C);
        } else {
            int visible = Math.min(2, relics.size());
            for (int i = 0; i < visible; i++) {
                String id = relics.get(i);
                int y = top + 244 + i * 17;
                context.fill(left + 15, y - 3, left + PANEL_W - 15, y + 13, 0xFF403529);
                context.drawTextWithShadow(textRenderer,
                        Text.literal(textRenderer.trimToWidth(loreTitle(id), PANEL_W - 48)),
                        left + 22, y, 0xFFE2D0A2);
            }
            if (relics.size() > 2)
                context.drawTextWithShadow(textRenderer, Text.literal("+" + (relics.size() - 2) + " outros vestígios"),
                        left + 22, top + 278, 0xFFBFB39C);
        }
    }

    private String loreTitle(String id) {
        return switch (id) {
            case "casthiel_tablet_first" -> "Tabuleta de Casthiel · Primeiro registro";
            case "casthiel_tablet_second" -> "Tabuleta de Casthiel · Continuação";
            default -> id;
        };
    }

    private String resolveAbilityName(String id) {
        for (RpgCanon.CharacterClass characterClass : classes) {
            for (RpgCanon.Subclass subclass : characterClass.subclasses().values()) {
                for (RpgCanon.Ability ability : subclass.abilities()) {
                    if (abilityId(characterClass.name(), subclass.name(), ability.name()).equals(id))
                        return ability.name() + " · " + subclass.name();
                }
            }
        }
        return id;
    }

    private void drawButton(DrawContext context, int x, int y, int width, int height, String label) {
        context.fill(x, y, x + width, y + height, 0xFF59432D);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(label), x + width / 2, y + 6, 0xFFFFE4AD);
    }

    private String abilityId(String characterClass, String subclass, String ability) {
        return slug(characterClass) + "." + slug(subclass) + "." + slug(ability);
    }

    private String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    private void drawSelector(DrawContext context, String label, String value, int y) {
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = (int) mouseX - left;
        int y = (int) mouseY - top;
        if (x < 0 || x > PANEL_W || y < 0 || y > PANEL_H) return super.mouseClicked(mouseX, mouseY, button);
        if (y >= 55 && y <= 72) {
            journalView = x >= 192;
            return true;
        }
        if (journalView) return true;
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
                int studyLevels = switch (ability.name()) {
                    case "Raio de Luz" -> 3;
                    case "Bola de Fogo" -> 4;
                    case "Cura" -> 3;
                    default -> -1;
                };
                if (studyLevels < 0 || learnedAbilities.contains(key)) return true;
                ClientPlayNetworking.send(new VerdenAbilityPayload("learn", key, -1));
                return true;
            }
            if (x >= 164 && x < 368) {
                if (!learnedAbilities.contains(key)) return true;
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
