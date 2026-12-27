package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.AbilityAdaptationPolicy;
import io.github.lukvi.verdenworld.core.GrimoireView;
import io.github.lukvi.verdenworld.core.GrimoireSpells;
import io.github.lukvi.verdenworld.core.SpellMastery;
import io.github.lukvi.verdenworld.core.SpellUi;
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
    private static final int PANEL_W = GrimoireView.WIDTH;
    private static final int PANEL_H = 232;
    private static final int PER_PAGE = GrimoireView.PER_PAGE;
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
    private int ticks;
    private int hovered = -1;
    private String dragging = "";
    private boolean moved;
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
            button(left + 102 + i * 64, top + 6, 62, 18, i == tab ? Text.literal("• ").append(label) : label, () -> {
                tab = chosen;
                page = 0;
                rebuild();
            });
        }
        if (tab == 0) buildPath();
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

    private List<Entry> shown() {
        return tab == 1 ? classAbilities() : tab == 2 ? spells() : List.of();
    }

    private int pages(List<Entry> entries) {
        return Math.max(1, (entries.size() + PER_PAGE - 1) / PER_PAGE);
    }

    private static boolean inside(int[] box, double x, double y) {
        return x >= box[0] && x < box[0] + box[2] && y >= box[1] && y < box[1] + box[3];
    }

    private int tileAt(double x, double y, List<Entry> entries) {
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < entries.size(); i++)
            if (inside(GrimoireView.tile(left, top, i), x, y)) return page * PER_PAGE + i;
        return -1;
    }

    private int slotAt(double x, double y) {
        for (int slot = 0; slot < 4; slot++)
            if (inside(GrimoireView.slotBox(left, top, slot), x, y)) return slot;
        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (tab != 0) {
            List<Entry> entries = shown();
            int tile = tileAt(mouseX, mouseY, entries);
            if (tile >= 0) {
                select(tile);
                dragging = entries.get(tile).id();
                moved = false;
                return true;
            }
            int slot = slotAt(mouseX, mouseY);
            if (slot >= 0) {
                if (button == 1) ClientPlayNetworking.send(new VerdenAbilityPayload("clear", "", slot));
                else {
                    int target = slot;
                    submitSelectedAbility("equip", target);
                }
                return true;
            }
            if (!entries.isEmpty() && inside(GrimoireView.actionButton(left, top), mouseX, mouseY)) {
                Entry entry = entries.get(Math.min(selected(), entries.size() - 1));
                if (!owned(entry)) submitSelectedAbility("learn", 0);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!dragging.isEmpty()) {
            moved = true;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!dragging.isEmpty()) {
            int slot = slotAt(mouseX, mouseY);
            if (moved && slot >= 0) ClientPlayNetworking.send(new VerdenAbilityPayload("equip", dragging, slot));
            dragging = "";
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (tab == 0 || vertical == 0) return false;
        page = Math.floorMod(page - (int) Math.signum(vertical), pages(shown()));
        return true;
    }

    @Override
    public void tick() {
        ticks++;
    }

    private int selected() {
        return tab == 1 ? abilityIndex : spellIndex;
    }

    private void select(int index) {
        if (tab == 1) abilityIndex = index;
        else spellIndex = index;
    }

    /** Habilidades da própria classe já vêm com o caminho; magias precisam ser compradas. */
    private boolean owned(Entry entry) {
        return tab == 1 || MagicClientState.learned.contains(entry.id());
    }

    private void drawBook(DrawContext context, int mouseX, int mouseY, float delta) {
        List<Entry> entries = shown();
        page = Math.floorMod(page, pages(entries));
        hovered = tileAt(mouseX, mouseY, entries);
        List<GrimoireView.Entry> view = new ArrayList<>();
        for (Entry ability : entries) {
            GrimoireSpells.Spell spell = GrimoireSpells.byId(ability.id());
            view.add(new GrimoireView.Entry(ability.id(), ability.name(), ability.description(), ability.effect(),
                    ability.aura(), ability.seconds(), owned(ability), spell == null ? 0 : spell.price(),
                    MagicClientState.slots.indexOf(ability.id()),
                    mastery(ability.id(), ruleSummary(ability.description()))));
        }
        int chosen = 0;
        if (entries.isEmpty()) moved = false;
        else chosen = Math.min(selected(), entries.size() - 1);
        GuiPainter painter = new GuiPainter(context);
        GrimoireView.draw(painter, left, top, new GrimoireView.State(view,
                chosen, page, MagicHud.slots(), hovered,
                new GrimoireView.Labels(tr("screen.verden_world.grimoire.choose_first"),
                        tr("screen.verden_world.grimoire.buy", "%s"), tr("screen.verden_world.grimoire.cost", "%s", "%s"),
                        tr("screen.verden_world.grimoire.equip_hint")), ticks + delta));
        int slotHover = slotAt(mouseX, mouseY);
        if (slotHover >= 0 && dragging.isEmpty()) context.drawTooltip(textRenderer, List.of(
                Text.translatable("screen.verden_world.grimoire.slot", slotHover + 1),
                Text.translatable("screen.verden_world.grimoire.slots")), mouseX, mouseY);
        if (pages(entries) > 1) context.drawTextWithShadow(textRenderer,
                Text.translatable("screen.verden_world.grimoire.page", page + 1, pages(entries)),
                left + 10, top + 180, 0xFF9C93AE);
        if (moved && !dragging.isEmpty()) {
            for (Entry entry : entries)
                if (entry.id().equals(dragging))
                    SpellUi.medallion(painter, mouseX - 14, mouseY - 14, 28, entry.effect(), true);
        } else if (hovered >= 0) {
            context.drawTooltip(textRenderer, Text.literal(entries.get(hovered).name()), mouseX, mouseY);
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
        context.fill(0, 0, width, height, 0xC00A0710);
        GuiPainter painter = new GuiPainter(context);
        SpellUi.panel(painter, left, top, PANEL_W, PANEL_H);
        painter.fill(left + 4, top + 4, left + PANEL_W - 4, top + 26, 0xFF33284A);
        painter.fill(left + 4, top + 26, left + PANEL_W - 4, top + 27, 0xFFB08A4C);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawTextWithShadow(textRenderer, Text.translatable("screen.verden_world.grimoire.title"),
                left + 10, top + 11, 0xFFFFD88A);
        String balance = tr("screen.verden_world.grimoire.balance", monters());
        if (textRenderer.getWidth(balance) < 122) context.drawTextWithShadow(textRenderer, balance,
                left + PANEL_W - 8 - textRenderer.getWidth(balance), top + 11, 0xFFE4D6FF);
        if (tab == 0) drawPath(context);
        else drawBook(context, mouseX, mouseY, delta);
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

    private String mastery(String id, String facts) {
        int uses = MagicClientState.uses.getOrDefault(id, 0);
        int next = SpellMastery.next(uses);
        String level = next == 0 ? tr("screen.verden_world.grimoire.level_max", SpellMastery.level(uses))
                : tr("screen.verden_world.grimoire.level", SpellMastery.level(uses), uses, next);
        return facts.isEmpty() ? level : level + " · " + facts;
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
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
