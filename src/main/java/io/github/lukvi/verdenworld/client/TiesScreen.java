package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.BondUi;
import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Tela dos laços: quem você conhece, o que já descobriu e o que falta. */
public final class TiesScreen extends Screen {
    private final List<BondUi.Tie> ties = new ArrayList<>();
    private int selected, scroll;

    public TiesScreen(NbtCompound data) {
        super(Text.literal("Seus laços"));
        for (NbtElement element : data.getList("ties", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            ties.add(new BondUi.Tie(e.getString("name"), e.getString("stage"), e.getInt("affinity"),
                    e.getString("status"), e.getString("temperament"), e.getString("role"), e.getString("likes"),
                    e.getString("dislikes"), e.getString("gifts"), e.getString("next")));
        }
    }

    private int left() { return (width - PartyUi.SCREEN_W) / 2; }

    private int top() { return (height - PartyUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var spot : BondUi.tieButtons(left(), top(), ties.size(), scroll)) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (spot.id().equals("aba_grupo"))
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload("grupo:abrir"));
                else if (spot.id().equals("aba_jogadores"))
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload("social:abrir"));
                else if (spot.id().startsWith("sel:")) selected = Integer.parseInt(spot.id().substring(4));
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(Math.max(0, ties.size() - BondUi.ROWS), scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        BondUi.ties(new GuiPainter(context), left(), top(), ties, selected, scroll, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() { return false; }
}
