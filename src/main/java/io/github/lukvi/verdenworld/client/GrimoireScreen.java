package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.AbilityAdaptationPolicy;
import io.github.lukvi.verdenworld.core.ArcaneArts;
import io.github.lukvi.verdenworld.core.GrimoireSpells;
import io.github.lukvi.verdenworld.core.RpgCanon;
import io.github.lukvi.verdenworld.network.VerdenAbilityPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Grimório: escolher caminho, equipar habilidades de classe e comprar magias. */
public final class GrimoireScreen extends Screen {
    private static final int PANEL_W = 400;
    private static final int PANEL_H = 232;
    private static final int PER_PAGE = 8;
    /** Igual ao preço cobrado pelo servidor; a tela apenas informa. */
    private static final int CHANGE_PRICE = 20;

    private final RpgCanon canon = VerdenWorldMod.rpgCanon();
    private int tab;
    private String viewedClass = "";
    private String viewedSubclass = "";
    private int abilityIndex;
    private int spellIndex;
    private int page;
    private boolean awaitingState;
    private int left;
    private int top;

    private record Entry(String id, String name, String description, String effect, int aura, int seconds) { }

    public GrimoireScreen() {
        super(Text.translatable("item.verden_world.grimoire"));
    }

    @Override
    protected void init() {
        left = (width - PANEL_W) / 2;
        top = Math.max(2, (height - PANEL_H) / 2);
        if (viewedClass.isEmpty()) {
            awaitingState = MagicClientState.characterClass.isEmpty();
            ClientPlayNetworking.send(new VerdenAbilityPayload("state", "", 0));
            tab = MagicClientState.characterClass.isEmpty() ? 0 : 1;
            viewedClass = MagicClientState.characterClass.isEmpty()
                    ? canon.classes().keySet().stream().findFirst().orElse("") : MagicClientState.characterClass;
            viewedSubclass = MagicClientState.subclass;
        }
        rebuild();
    }

    /** O servidor mandou um estado novo. */
    void refresh() {
        if (awaitingState && !MagicClientState.characterClass.isEmpty()) {
            tab = 1;
            viewedClass = MagicClientState.characterClass;
            viewedSubclass = MagicClientState.subclass;
        }
        awaitingState = false;
        rebuild();
    }

    private void rebuild() {
        clearChildren();
        String[] tabs = {"screen.verden_world.grimoire.tab.path", "screen.verden_world.grimoire.tab.abilities",
                "screen.verden_world.grimoire.tab.spells"};
        for (int i = 0; i < tabs.length; i++) {
            int chosen = i;
            Text label = Text.translatable(tabs[i]);
            button(left + 150 + i * 82, top + 5, 80, 18, i == tab ? Text.literal("• ").append(label) : label, () -> {
                tab = chosen;
                page = 0;
                rebuild();
            });
        }
        if (tab == 0) buildPath();
        else if (tab == 1) buildList(classAbilities(), abilityIndex, index -> abilityIndex = index);
        else buildList(spells(), spellIndex, index -> spellIndex = index);
        for (int slot = 0; slot < 4; slot++) {
            int target = slot;
            String name = slotName(slot);
            button(left + 8 + slot * 97, top + PANEL_H - 22, 93, 18,
                    Text.literal(textRenderer.trimToWidth((slot + 1) + " " + (name.isEmpty() ? "—" : name), 86)),
                    () -> ClientPlayNetworking.send(new VerdenAbilityPayload("clear", "", target)));
        }
    }

    private void buildPath() {
        int row = 0;
        for (String name : canon.classes().keySet()) {
            // Duas colunas: são 17 classes e uma só passaria da tela.
            Text label = Text.literal(textRenderer.trimToWidth(name, 68));
            button(left + 8 + (row % 2) * 73, top + 30 + (row / 2) * 16, 71, 15, label, () -> {
                viewedClass = name;
                viewedSubclass = "";
                rebuild();
            });
            row++;
        }
        RpgCanon.CharacterClass chosen = canon.characterClass(viewedClass);
        if (chosen == null) return;
        row = 0;
        for (String name : chosen.subclasses().keySet()) {
            button(left + 158, top + 30 + row++ * 18, 106, 16,
                    Text.literal(textRenderer.trimToWidth(name, 100)), () -> {
                        viewedSubclass = name;
                        rebuild();
                    });
        }
        if (!chosen.subclasses().containsKey(viewedSubclass)
                || viewedSubclass.equals(MagicClientState.subclass)) return;
        Text label = MagicClientState.subclass.isEmpty()
                ? Text.translatable("screen.verden_world.grimoire.choose")
                : Text.translatable("screen.verden_world.grimoire.change", CHANGE_PRICE);
        button(left + 270, top + 182, 124, 20, label, () -> ClientPlayNetworking.send(
                new VerdenAbilityPayload("path", viewedClass + "|" + viewedSubclass, 0)));
    }

    private void buildList(List<Entry> entries, int selected, java.util.function.IntConsumer select) {
        int pages = Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.floorMod(page, pages);
        for (int i = page * PER_PAGE; i < Math.min(entries.size(), (page + 1) * PER_PAGE); i++) {
            int index = i;
            button(left + 8, top + 30 + (i % PER_PAGE) * 19, 140, 17,
                    Text.literal(textRenderer.trimToWidth(entries.get(i).name(), 134)), () -> {
                        select.accept(index);
                        rebuild();
                    });
        }
        if (pages > 1) {
            button(left + 8, top + 184, 20, 16, Text.literal("‹"), () -> {
                page--;
                rebuild();
            });
            button(left + 128, top + 184, 20, 16, Text.literal("›"), () -> {
                page++;
                rebuild();
            });
        }
        if (entries.isEmpty()) return;
        Entry entry = entries.get(Math.min(selected, entries.size() - 1));
        if (tab == 2 && !MagicClientState.learned.contains(entry.id())) {
            GrimoireSpells.Spell spell = GrimoireSpells.byId(entry.id());
            if (spell != null) button(left + 184, top + 180, 180, 20,
                    Text.translatable("screen.verden_world.grimoire.buy", spell.price()),
                    () -> submitSelectedAbility("learn", 0));
            return;
        }
        for (int slot = 0; slot < 4; slot++) {
            int target = slot;
            button(left + 156 + slot * 60, top + 180, 57, 20,
                    Text.translatable("screen.verden_world.grimoire.slot", slot + 1),
                    () -> submitSelectedAbility("equip", target));
        }
    }

    private void submitSelectedAbility(String action, int slot) {
        List<Entry> entries = tab == 1 ? classAbilities() : tab == 2 ? spells() : List.of();
        if (entries.isEmpty()) return;
        int selected = tab == 1 ? abilityIndex : spellIndex;
        ClientPlayNetworking.send(new VerdenAbilityPayload(action,
                entries.get(Math.min(selected, entries.size() - 1)).id(), slot));
    }

    private List<Entry> classAbilities() {
        List<Entry> entries = new ArrayList<>();
        RpgCanon.CharacterClass chosen = canon.characterClass(MagicClientState.characterClass);
        if (chosen == null) return entries;
        RpgCanon.Subclass trail = chosen.subclasses().get(MagicClientState.subclass);
        if (trail == null) return entries;
        for (RpgCanon.Ability ability : trail.abilities()) {
            var adaptation = AbilityAdaptationPolicy.resolve(chosen.name(), trail.name(),
                    ability.name(), ability.description());
            entries.add(new Entry(slug(chosen.name()) + "." + slug(trail.name()) + "." + slug(ability.name()),
                    ability.name(), ability.description(), adaptation.map(value -> value.effect()).orElse(""),
                    adaptation.map(value -> value.auraCost()).orElse(0),
                    adaptation.map(value -> value.cooldownTicks() / 20).orElse(0)));
        }
        return entries;
    }

    private List<Entry> spells() {
        List<Entry> entries = new ArrayList<>();
        for (var spell : GrimoireSpells.ALL)
            entries.add(new Entry(spell.id(), spell.name(), spell.description(), "spell:" + spell.key(),
                    spell.auraCost(), spell.cooldownTicks() / 20));
        return entries;
    }

    private String slotName(int slot) {
        String state = VerdenWorldClient.slotState(slot);
        return state.substring(state.indexOf('|') + 1);
    }

    private int monters() {
        if (client == null || client.player == null) return 0;
        int count = 0;
        for (int i = 0; i < client.player.getInventory().size(); i++) {
            var stack = client.player.getInventory().getStack(i);
            if (stack.isOf(VerdenWorldMod.MONTER)) count += stack.getCount();
        }
        return count;
    }

    private void button(int x, int y, int buttonWidth, int buttonHeight, Text label, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, pressed -> action.run())
                .dimensions(x, y, buttonWidth, buttonHeight).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xC00E0B14);
        context.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFF8B7048);
        context.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, 0xFF17131F);
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF221C2E);
        context.fill(left, top, left + PANEL_W, top + 27, 0xFF33284A);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.title"),
                left + 8, top + 10, 0xFFFFD88A);
        if (tab == 0) drawPath(context);
        else drawEntry(context, tab == 1 ? classAbilities() : spells(), tab == 1 ? abilityIndex : spellIndex);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.slots"),
                left + 8, top + PANEL_H - 31, 0xFF9C93AE);
    }

    private void drawPath(DrawContext context) {
        int x = left + 270;
        RpgCanon.CharacterClass chosen = canon.characterClass(viewedClass);
        if (chosen == null) return;
        RpgCanon.Subclass trail = chosen.subclasses().get(viewedSubclass);
        if (trail == null) {
            drawWrapped(context, chosen.summary(), x, top + 32, 124, 14, 0xFFE5DDCC);
            return;
        }
        int y = top + 32;
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(trail.name(), 124)),
                x, y, 0xFFFFD88A);
        y += 12;
        if (viewedSubclass.equals(MagicClientState.subclass)) {
            context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.current"),
                    x, y, 0xFF8FE08A);
            y += 12;
        }
        y = drawWrapped(context, tr("screen.verden_world.grimoire.weapons", trail.weapons()), x, y, 124, 3,
                0xFFBFB39C);
        y = drawWrapped(context, tr("screen.verden_world.grimoire.armor", trail.armor()), x, y, 124, 3,
                0xFFBFB39C) + 4;
        for (RpgCanon.Ability ability : trail.abilities()) {
            if (y > top + 170) break;
            y = drawWrapped(context, "• " + ability.name(), x, y, 124, 1, 0xFFE5DDCC);
        }
    }

    private void drawEntry(DrawContext context, List<Entry> entries, int selected) {
        int x = left + 156;
        if (entries.isEmpty()) {
            drawWrapped(context, tr("screen.verden_world.grimoire.choose_first"), x, top + 34, 236, 3, 0xFFE5DDCC);
            return;
        }
        Entry ability = entries.get(Math.min(selected, entries.size() - 1));
        Entry entry = ability;
        String[] look = ArcaneArts.look(entry.effect());
        context.fill(x, top + 31, x + 22, top + 53, 0xFF000000 | ArcaneArts.color(look[0]));
        context.fill(x + 1, top + 32, x + 21, top + 52, 0xFF140F1C);
        MagicHud.icon(context, x + 3, top + 34, look);
        context.drawTextWithShadow(textRenderer, Text.literal(textRenderer.trimToWidth(entry.name(), 208)),
                x + 28, top + 33, 0xFFFFD88A);
        context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.verden_world.grimoire.cost", entry.aura(), entry.seconds()),
                x + 28, top + 44, 0xFFB7A6E8);
        drawWrapped(context, entry.description(), x, top + 60, 236, 8, 0xFFE5DDCC);
        drawWrapped(context, ruleSummary(ability.description()), x, top + 146, 236, 2, 0xFFFFD98E);
        if (tab == 2) context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.verden_world.grimoire.balance", monters()), x, top + 166, 0xFFFFE4AD);
        if (entries.size() > PER_PAGE) context.drawCenteredTextWithShadow(textRenderer,
                Text.translatable("screen.verden_world.grimoire.page", page + 1,
                        (entries.size() + PER_PAGE - 1) / PER_PAGE), left + 78, top + 188, 0xFF9C93AE);
    }

    /** Resume apenas números e limites que já aparecem literalmente no texto do Tomo. */
    private String ruleSummary(String description) {
        var profile = io.github.lukvi.verdenworld.core.AbilityRuleProfile.parse(description);
        List<String> facts = new ArrayList<>();
        profile.damage().ifPresent(dice -> facts.add(tr("screen.verden_world.grimoire.rule.damage",
                dice.dice() + "d" + dice.sides() + (dice.modifier() > 0 ? "+" + dice.modifier()
                        : dice.modifier() < 0 ? Integer.toString(dice.modifier()) : ""))));
        if (profile.durationSeconds().isPresent()) facts.add(tr("screen.verden_world.grimoire.rule.duration",
                profile.durationSeconds().getAsInt() / 60));
        if (profile.usesPerDay().isPresent()) facts.add(tr("screen.verden_world.grimoire.rule.daily",
                profile.usesPerDay().getAsInt()));
        if (profile.usesPerWeek().isPresent()) facts.add(tr("screen.verden_world.grimoire.rule.weekly",
                profile.usesPerWeek().getAsInt()));
        if (profile.hitsToBreak().isPresent()) facts.add(tr("screen.verden_world.grimoire.rule.hits",
                profile.hitsToBreak().getAsInt()));
        return String.join(" · ", facts);
    }

    private static String tr(String key, Object... args) {
        return Text.translatable(key, args).getString();
    }

    private static String slug(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
    }

    /** Devolve a linha seguinte ao texto desenhado. */
    private int drawWrapped(DrawContext context, String value, int x, int y, int maxWidth, int maxLines, int color) {
        if (value == null || value.isBlank()) return y;
        var lines = textRenderer.wrapLines(StringVisitable.plain(value), maxWidth);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++, y += 10)
            context.drawTextWithShadow(textRenderer, lines.get(i), x, y, color);
        return y;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER) {
            submitSelectedAbility("equip", 0);
            return true;
        }
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_4) {
            submitSelectedAbility("equip", keyCode - GLFW.GLFW_KEY_1);
            return true;
        }
        if (tab != 0 && (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT)) {
            page += keyCode == GLFW.GLFW_KEY_LEFT ? -1 : 1;
            rebuild();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
