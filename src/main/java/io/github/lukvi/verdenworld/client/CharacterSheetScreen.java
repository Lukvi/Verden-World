package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenCharacterSheetSubmitPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Tela inicial e editável da ficha RPG. As escolhas só são confirmadas após validação do servidor. */
public final class CharacterSheetScreen extends Screen {
    private static final int WIDTH = 420, HEIGHT = 370;
    private final RpgCanon canon = VerdenWorldMod.rpgCanon();
    private final List<RpgCanon.Race> races = new ArrayList<>(canon.races().values());
    private final List<RpgCanon.CharacterClass> classes = new ArrayList<>(canon.classes().values());
    private final List<String> skills = new ArrayList<>(canon.skills().keySet());
    private final List<String> selectedSkills = new ArrayList<>();
    private int raceIndex, classIndex, subclassIndex, abilityPage;
    private int left, top;
    private boolean editing;
    private boolean confirmRecreate;
    private boolean raceDetails;

    public CharacterSheetScreen(String data) {
        super(Text.literal("Ficha de personagem"));
        editing = data != null && !data.isBlank();
        if (editing) {
            String[] fields = data.split("\\|", -1);
            if (fields.length >= 3) {
                raceIndex = Math.max(0, races.indexOf(canon.race(fields[0])));
                classIndex = Math.max(0, classes.indexOf(canon.characterClass(fields[1])));
                var subs = new ArrayList<>(classes.get(classIndex).subclasses().keySet());
                subclassIndex = Math.max(0, subs.indexOf(fields[2]));
                if (fields.length > 3 && !fields[3].isBlank())
                    for (String skill : fields[3].split(","))
                        if (skills.contains(skill) && selectedSkills.size() < 3) selectedSkills.add(skill);
            }
        }
    }

    @Override protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xC0101713);
        context.fill(left - 5, top - 5, left + WIDTH + 5, top + HEIGHT + 5, 0xFF101713);
        context.fill(left - 3, top - 3, left + WIDTH + 3, top + HEIGHT + 3, 0xFF8B7048);
        context.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xFF17221C);
        context.fill(left, top, left + WIDTH, top + HEIGHT, 0xFF202A25);
        context.fill(left + 2, top + 2, left + WIDTH - 2, top + 31, 0xFF30463B);
        context.fill(left + 2, top + 29, left + WIDTH - 2, top + 31, 0xFF80613B);
        context.fill(left + 10, top + 7, left + 12, top + 25, 0xFFE3BC78);
        context.drawTextWithShadow(textRenderer, Text.literal(editing ? "SUA FICHA DE VERDEN" : "CRIE SEU PERSONAGEM"),
                left + 18, top + 11, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer, Text.literal("Escolha sua origem, caminho e até três perícias profissionais."),
                left + 16, top + 42, 0xFFD8D8C9);
        context.fill(left + 16, top + 58, left + WIDTH - 16, top + 59, 0xFF526454);

        var race = races.get(Math.floorMod(raceIndex, races.size()));
        var characterClass = classes.get(Math.floorMod(classIndex, classes.size()));
        List<RpgCanon.Subclass> subclasses = new ArrayList<>(characterClass.subclasses().values());
        subclassIndex = Math.floorMod(subclassIndex, subclasses.size());
        var subclass = subclasses.get(subclassIndex);

        row(context, "Raça", race.name(), 76);
        context.drawTextWithShadow(textRenderer, Text.literal("[i]"), left + WIDTH - 55, top + 76,
                raceDetails ? 0xFFFFD98E : 0xFFBFB39C);
        row(context, "Classe", characterClass.name() + "  ·  CAC " + characterClass.cac(), 108);
        row(context, "Subclasse", subclass.name(), 140);

        if (raceDetails) {
            context.drawTextWithShadow(textRenderer, Text.literal("DETALHES DA RAÇA · DADOS DO TOMO"),
                    left + 18, top + 164, 0xFFFFD98E);
            drawWrapped(context, "Características: " + fallback(race.description(), "Não descritas no Tomo."),
                    left + 18, top + 177, WIDTH - 36, 2, 10, 0xFFE5DDCC);
            drawWrapped(context, "Traço racial: " + fallback(race.racialTrait(), "Não definido no Tomo."),
                    left + 18, top + 199, WIDTH - 36, 1, 10, 0xFFE5DDCC);
            drawWrapped(context, "Desvantagens: " + fallback(race.disadvantages(), "Não descritas no Tomo."),
                    left + 18, top + 212, WIDTH - 36, 2, 10, 0xFFBFB39C);
        } else {
            String description = subclass.description().isBlank()
                    ? "Esta subclasse não possui descrição adicional no Tomo." : subclass.description();
            drawWrapped(context, description, left + 18, top + 164, WIDTH - 36, 2, 11, 0xFFBFB39C);

            List<RpgCanon.Ability> abilities = subclass.abilities();
            int pageCount = Math.max(1, abilities.size());
            abilityPage = Math.floorMod(abilityPage, pageCount);
            context.drawTextWithShadow(textRenderer, Text.literal("HABILIDADE " + (abilityPage + 1) + "/" + pageCount),
                    left + 18, top + 190, 0xFFFFD98E);
            context.drawTextWithShadow(textRenderer, Text.literal("‹"), left + WIDTH - 76, top + 190, 0xFFFFD98E);
            context.drawTextWithShadow(textRenderer, Text.literal("›"), left + WIDTH - 25, top + 190, 0xFFFFD98E);
            if (abilities.isEmpty()) {
                context.drawTextWithShadow(textRenderer, Text.literal("Nenhuma habilidade listada no Tomo."),
                        left + 18, top + 205, 0xFFE5DDCC);
            } else {
                RpgCanon.Ability ability = abilities.get(abilityPage);
                context.drawTextWithShadow(textRenderer, Text.literal(ability.name()),
                        left + 18, top + 205, 0xFFF0E5CE);
                drawWrapped(context, ability.description(), left + 18, top + 218, WIDTH - 36, 2, 11, 0xFFE5DDCC);
            }
        }

        String vitality = race.cvr() == null ? "CVR não definido no Tomo · HP ainda não calculável"
                : "CVR " + race.cvr() + " · HP " + canon.calculateHealth(race.name(), characterClass.name(), 1, 0).orElse(0)
                + " (nível 1, sem bônus de equipamento)";
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(vitality, WIDTH - 36)),
                left + 18, top + 244, 0xFFD6C39E);

        context.drawTextWithShadow(textRenderer, Text.literal("PERÍCIAS PROFISSIONAIS  (" + selectedSkills.size() + "/3)"),
                left + 18, top + 263, 0xFFFFD98E);
        for (int i = 0; i < skills.size(); i++) {
            int x = left + 18 + (i / 6) * 194;
            int y = top + 278 + (i % 6) * 10;
            boolean chosen = selectedSkills.contains(skills.get(i));
            context.drawTextWithShadow(textRenderer, Text.literal((chosen ? "✓ " : "□ ") + skills.get(i)),
                    x, y, chosen ? 0xFFFFD98E : 0xFFE5DDCC);
        }

        if (editing) {
            context.fill(left + 16, top + HEIGHT - 30, left + 150, top + HEIGHT - 9,
                    confirmRecreate ? 0xFF8A3D32 : 0xFF514536);
            context.drawCenteredTextWithShadow(textRenderer,
                    Text.literal(confirmRecreate ? "Confirmar do zero" : "Recriar do zero"),
                    left + 83, top + HEIGHT - 23, 0xFFFFE4AD);
        }
        context.fill(left + WIDTH - 126, top + HEIGHT - 30, left + WIDTH - 16, top + HEIGHT - 9, 0xFF80633D);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Salvar ficha"),
                left + WIDTH - 71, top + HEIGHT - 23, 0xFFFFE4AD);
        context.drawTextWithShadow(textRenderer, Text.literal("Equipamentos não são limitados pela classe."),
                left + 16, top + HEIGHT - 22, 0xFFBFB39C);
    }

    private void drawWrapped(DrawContext context, String value, int x, int y, int maxWidth,
                             int maxLines, int lineHeight, int color) {
        String source = value == null ? "" : value.trim().replaceAll("\\s+", " ");
        if (source.isEmpty() || maxLines <= 0) return;

        String[] words = source.split(" ");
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

    private String fallback(String value, String alternative) {
        return value == null || value.isBlank() ? alternative : value;
    }

    private void row(DrawContext context, String label, String value, int y) {
        context.fill(left + 14, top + y - 5, left + WIDTH - 14, top + y + 17, 0xFF29372F);
        context.fill(left + 14, top + y - 5, left + 16, top + y + 17, 0xFF80613B);
        context.drawTextWithShadow(textRenderer, Text.literal(label), left + 18, top + y, 0xFFBFB39C);
        context.drawTextWithShadow(textRenderer, Text.literal("‹"), left + 116, top + y, 0xFFFFD98E);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(value, WIDTH - 174)),
                left + 132, top + y, 0xFFF0E5CE);
        context.drawTextWithShadow(textRenderer, Text.literal("›"), left + WIDTH - 28, top + y, 0xFFFFD98E);
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int y = (int) mouseY - top;
        int x = (int) mouseX - left;
        if (x < 0 || x > WIDTH || y < 0 || y > HEIGHT) return super.mouseClicked(mouseX, mouseY, button);
        if (y >= 68 && y <= 91) {
            if (x >= WIDTH - 64 && x <= WIDTH - 42) raceDetails = !raceDetails;
            else raceIndex = Math.floorMod(raceIndex + (x < 128 ? -1 : 1), races.size());
            return true;
        }
        if (y >= 100 && y <= 123) {
            classIndex = Math.floorMod(classIndex + (x < 128 ? -1 : 1), classes.size());
            subclassIndex = 0;
            abilityPage = 0;
            return true;
        }
        if (y >= 132 && y <= 155) {
            subclassIndex = Math.floorMod(subclassIndex + (x < 128 ? -1 : 1),
                    classes.get(classIndex).subclasses().size());
            abilityPage = 0;
            return true;
        }
        if (y >= 184 && y <= 203 && x >= WIDTH - 88) {
            int count = new ArrayList<>(classes.get(classIndex).subclasses().values())
                    .get(subclassIndex).abilities().size();
            int pages = Math.max(1, count);
            abilityPage = Math.floorMod(abilityPage + (x < WIDTH - 48 ? -1 : 1), pages);
            return true;
        }
        if (y >= 274 && y < 342) {
            int col = x < 210 ? 0 : 1;
            int row = (y - 278) / 10;
            int index = col * 6 + row;
            if (index >= 0 && index < skills.size()) {
                String skill = skills.get(index);
                if (selectedSkills.contains(skill)) selectedSkills.remove(skill);
                else if (selectedSkills.size() < 3) selectedSkills.add(skill);
            }
            return true;
        }
        if (editing && y >= HEIGHT - 31 && y <= HEIGHT - 8 && x >= 16 && x <= 150) {
            if (!confirmRecreate) confirmRecreate = true;
            else {
                raceIndex = 0;
                classIndex = 0;
                subclassIndex = 0;
                abilityPage = 0;
                selectedSkills.clear();
                editing = false;
                confirmRecreate = false;
            }
            return true;
        }
        if (y >= HEIGHT - 31 && y <= HEIGHT - 8 && x >= WIDTH - 128) {
            var characterClass = classes.get(classIndex);
            String subclass = new ArrayList<>(characterClass.subclasses().keySet()).get(subclassIndex);
            ClientPlayNetworking.send(new VerdenCharacterSheetSubmitPayload(
                    races.get(raceIndex).name(), characterClass.name(), subclass, String.join(",", selectedSkills)));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}
