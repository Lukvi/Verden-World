package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.VoyageUi;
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
import java.util.UUID;

/** Tela do condutor (escolher destino) e painel durante a viagem. */
public final class VoyageScreen extends Screen {
    private final boolean trip, camping, event;
    private final UUID keeper;
    private final String title, message;
    private final int money;
    private final List<VoyageUi.Line> lines = new ArrayList<>();
    private boolean water;
    private int scroll;

    public VoyageScreen(NbtCompound data) {
        super(Text.literal("Viagem"));
        trip = data.getBoolean("trip");
        camping = data.getBoolean("camping");
        event = data.getBoolean("event");
        keeper = data.getUuid("keeper");
        title = data.getString("title");
        message = data.getString("message");
        money = data.getInt("money");
        for (NbtElement element : data.getList("lines", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            lines.add(new VoyageUi.Line(e.getString("id"), e.getString("name"), e.getString("time"),
                    e.getInt("price"), e.getBoolean("water")));
        }
        // Quem chamou o barqueiro começa na aba da água.
        water = data.getBoolean("water") || VoyageUi.tab(lines, false).isEmpty() && !lines.isEmpty();
    }

    private int left() { return (width - VoyageUi.SCREEN_W) / 2; }

    private int top() { return (height - VoyageUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            var buttons = event ? VoyageUi.eventButtons(left(), top(), lines) : trip ? VoyageUi.tripButtons(left(), top(), lines,
                    VoyageClient.state() != null
                    && (VoyageClient.state().boat() || VoyageClient.state().air()), camping)
                    : VoyageUi.counterButtons(left(), top(), lines, water, scroll);
            for (var spot : buttons) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (spot.id().startsWith("aba:")) {
                    water = spot.id().equals("aba:agua");
                    scroll = 0;
                } else {
                    String[] id = spot.id().split(":");
                    close();
                    // Se o condutor recusar, o servidor reabre a tela com o motivo.
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload(
                            "loja:" + id[0] + ":" + keeper + ":" + id[1]));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(VoyageUi.maxScroll(VoyageUi.tab(lines, water)),
                scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        GuiPainter painter = new GuiPainter(context);
        if (event) {
            VoyageUi.event(painter, left(), top(), title, message, lines, mouseX, mouseY);
            return;
        }
        if (!trip) {
            VoyageUi.counter(painter, left(), top(), title, money, message, lines, water, scroll, mouseX, mouseY);
            return;
        }
        var state = VoyageClient.state();
        if (state == null) {
            close();
            return;
        }
        VoyageUi.trip(painter, left(), top(), state.destination(), state.progress(),
                "Faltam " + VoyageUi.duration(state.seconds()), state.boat() || state.air(), lines, camping, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() { return false; }
}
