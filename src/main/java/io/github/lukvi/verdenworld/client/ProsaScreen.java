package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.core.TalkUi;
import io.github.lukvi.verdenworld.network.ProsaChoicePayload;
import io.github.lukvi.verdenworld.network.ProsaPayload;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.ArrayList;
import java.util.List;

/** A prosa usa o mesmo desenho da conversa ({@link TalkUi}), com respostas mais largas. */
public final class ProsaScreen extends Screen {
    private static final float LETTERS_PER_TICK = 2.2F;
    private ProsaPayload payload;
    private TalkUi.Layout layout;
    private List<List<String>> pages = List.of();
    /** A resposta escolhida aparece na voz do jogador antes da réplica. */
    private String said;
    private int ownPages;
    private int index, selected, age, pageStart, choicesStart = -1, waiting;
    private boolean skipped, hudWasHidden;
    private Perspective previous;

    ProsaScreen(ProsaPayload payload) {
        super(Text.literal(payload.card().getString("name")));
        this.payload = payload;
    }

    int entityId() {
        return payload.entityId();
    }

    void update(ProsaPayload next) {
        payload = next;
        arrange();
    }

    @Override
    protected void init() {
        if (previous == null) {
            hudWasHidden = client.options.hudHidden;
            previous = client.options.getPerspective();
            client.options.hudHidden = true;
            client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        }
        arrange();
    }

    private void arrange() {
        int optionW = Math.max(150, Math.min(230, width * 44 / 100));
        int count = Math.max(1, payload.labels().size());
        int row = Math.max(11, Math.min(18, (height - 76) / count));
        int top = height - 14 - count * row;
        List<PartyUi.Button> buttons = new ArrayList<>();
        for (int i = 0; i < payload.labels().size(); i++)
            buttons.add(new PartyUi.Button(payload.ids().get(i).split(":")[0], payload.labels().get(i),
                    width - optionW - 10, top + i * row, optionW, row - 2));
        layout = new TalkUi.Layout(width, height, 16, width - optionW - 42, buttons);
        pages = new ArrayList<>();
        if (said != null) pages.addAll(TalkUi.pages(new GuiPainter(null), List.of(said), layout.textW()));
        ownPages = pages.size();
        pages.addAll(TalkUi.pages(new GuiPainter(null), payload.lines(), layout.textW()));
        index = 0;
        selected = 0;
        waiting = 0;
        startPage();
    }

    private void startPage() {
        pageStart = age;
        choicesStart = -1;
        skipped = false;
    }

    private int typed(float time) {
        int all = TalkUi.length(pages.get(index));
        return skipped ? all : Math.min(all, (int) ((time - pageStart) * LETTERS_PER_TICK));
    }

    private boolean choosing() {
        return index == pages.size() - 1 && typed(age) >= TalkUi.length(pages.get(index));
    }

    @Override
    public void tick() {
        age++;
        if (waiting > 0) waiting--;
        Entity speaker = client.world == null ? null : client.world.getEntityById(payload.entityId());
        if (speaker == null || client.player == null || client.player.hurtTime > 0
                || client.player.squaredDistanceTo(speaker) > 81.0) {
            close();
            return;
        }
        if (choosing() && choicesStart < 0) choicesStart = age;
    }

    private void advance() {
        if (typed(age) < TalkUi.length(pages.get(index))) skipped = true;
        else if (index < pages.size() - 1) {
            index++;
            startPage();
        }
    }

    private void choose(int option) {
        if (option < 0 || option >= layout.options().size() || waiting > 0) return;
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.2F));
        if (payload.ids().get(option).equals("adeus")) {
            close();
            return;
        }
        waiting = 20;
        said = payload.labels().get(option);
        // Títulos do menu não são falas; perguntas e respostas são.
        String kind = payload.ids().get(option).split(":")[0];
        if (said.equals("Voltar") || !List.of("assunto", "conversar", "entregar", "voltar").contains(kind)) said = null;
        ClientPlayNetworking.send(new ProsaChoicePayload(payload.entityId(), option));
    }

    private int hovered(double mouseX, double mouseY) {
        for (int i = 0; i < layout.options().size(); i++)
            if (layout.options().get(i).contains(mouseX, mouseY)) return i;
        return -1;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        int over = hovered(mouseX, mouseY);
        if (over >= 0) selected = over;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (choosing()) choose(hovered(mouseX, mouseY));
        else advance();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // 32 espaço, 257 Enter, 265 cima, 264 baixo, 49 a 57 os números.
        if (keyCode == 32 || keyCode == 257) {
            if (choosing()) choose(selected);
            else advance();
            return true;
        }
        if ((keyCode == 264 || keyCode == 265) && !layout.options().isEmpty()) {
            selected = Math.floorMod(selected + (keyCode == 264 ? 1 : -1), layout.options().size());
            return true;
        }
        if (keyCode >= 49 && keyCode <= 57) {
            if (choosing()) choose(keyCode - 49);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        if (previous != null) {
            client.options.hudHidden = hudWasHidden;
            client.options.setPerspective(previous);
            previous = null;
        }
        super.removed();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        NbtCompound card = payload.card();
        float time = age + delta;
        float choices = choicesStart < 0 ? 0.0F : Math.min(1.0F, (time - choicesStart) / 7.0F);
        TalkUi.draw(new GuiPainter(context), layout, new TalkUi.Card(card.getString("name"), card.getString("role"),
                        card.getString("stage"), card.getInt("affinity"), card.getString("status"),
                        card.getString("temperament"), -1),
                pages.get(index), typed(time), Math.min(1.0F, time / 10.0F), index < pages.size() - 1,
                choices, selected, time, index < ownPages);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
