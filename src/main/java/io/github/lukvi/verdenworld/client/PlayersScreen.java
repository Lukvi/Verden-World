package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.core.PlayersUi;
import io.github.lukvi.verdenworld.core.SocialPolicy;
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

/** Os outros jogadores: amizade, grupo, namoro e casamento. */
public final class PlayersScreen extends Screen {
    private final List<PlayersUi.Other> others = new ArrayList<>();
    private int selected, scroll;

    public PlayersScreen(NbtCompound data) {
        super(Text.literal("Jogadores"));
        for (NbtElement element : data.getList("others", NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            List<SocialPolicy.Action> actions = new ArrayList<>();
            for (NbtElement action : e.getList("actions", NbtElement.COMPOUND_TYPE))
                actions.add(new SocialPolicy.Action(((NbtCompound) action).getString("id"),
                        ((NbtCompound) action).getString("label")));
            if (e.getString("id").equals(data.getString("selected"))) selected = others.size();
            others.add(new PlayersUi.Other(e.getString("id"), e.getString("name"), e.getString("about"),
                    e.getString("stage"), e.getString("status"), e.getBoolean("friend"), e.getBoolean("together"),
                    e.getString("ask"), actions));
        }
        scroll = Math.max(0, selected - PlayersUi.ROWS + 1);
    }

    private int left() { return (width - PartyUi.SCREEN_W) / 2; }

    private int top() { return (height - PartyUi.SCREEN_H) / 2; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (var spot : PlayersUi.buttons(left(), top(), others, selected, scroll)) {
                if (!spot.contains(mouseX, mouseY)) continue;
                client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                if (spot.id().equals("aba_grupo")) send("grupo:abrir");
                else if (spot.id().equals("aba_lacos")) send("laco:abrir");
                else if (spot.id().equals("aba_jogadores")) send("social:abrir");
                else if (spot.id().startsWith("sel:")) selected = Integer.parseInt(spot.id().substring(4));
                else send("social:" + spot.id() + ":" + others.get(selected).id());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static void send(String request) {
        ClientPlayNetworking.send(new VerdenJournalRequestPayload(request));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(Math.max(0, others.size() - PlayersUi.ROWS), scroll - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x77000000);
        PlayersUi.screen(new GuiPainter(context), left(), top(), others, selected, scroll, mouseX, mouseY);
    }

    @Override
    public boolean shouldPause() { return false; }
}
