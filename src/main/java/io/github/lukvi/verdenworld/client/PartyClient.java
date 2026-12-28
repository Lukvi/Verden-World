package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.PartyUi;
import io.github.lukvi.verdenworld.network.VerdenJournalRequestPayload;
import io.github.lukvi.verdenworld.network.VerdenPartyPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** O grupo no cliente: painel no canto, tecla e dados para a tela. */
final class PartyClient {
    private static List<PartyUi.Member> members = List.of();
    /** Jogadores do grupo: aparecem só no painel. */
    private static List<PartyUi.Member> players = List.of();

    private PartyClient() { }

    static List<PartyUi.Member> members() { return members; }

    static void register() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.party", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.player != null && client.currentScreen == null)
                    ClientPlayNetworking.send(new VerdenJournalRequestPayload("grupo:abrir"));
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenPartyPayload.ID, (payload, context) -> {
            members = read(payload.data(), "members");
            players = read(payload.data(), "players");
            if (payload.data().getBoolean("open") && !(context.client().currentScreen instanceof PartyScreen))
                context.client().setScreen(new PartyScreen());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            members = List.of();
            players = List.of();
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (members.isEmpty() && players.isEmpty() || client.player == null || client.options.hudHidden || client.currentScreen != null
                    || client.getDebugHud().shouldShowDebugHud()) return;
            List<PartyUi.Member> all = new ArrayList<>(players);
            all.addAll(members);
            PartyUi.hud(new GuiPainter(context), 6, 40, all);
        });
    }

    private static List<PartyUi.Member> read(NbtCompound data, String key) {
        List<PartyUi.Member> result = new ArrayList<>();
        for (NbtElement element : data.getList(key, NbtElement.COMPOUND_TYPE)) {
            NbtCompound e = (NbtCompound) element;
            List<String> abilities = new ArrayList<>();
            NbtList list = e.getList("abilities", NbtElement.STRING_TYPE);
            for (int i = 0; i < list.size(); i++) abilities.add(list.getString(i));
            result.add(new PartyUi.Member(e.getString("id"), e.getString("name"), text(e, "race", "?"),
                    text(e, "class", "?"), text(e, "subclass", "?"), e.getInt("level"), e.getString("temperament"),
                    e.getString("friendship"), e.getFloat("health"), e.getFloat("maxHealth"), e.getString("status"),
                    e.getString("stance"), text(e, "kind", "cleave"), text(e, "school", "steel"), abilities,
                    e.getString("recent"), e.getBoolean("waiting"), e.getBoolean("hired")));
        }
        return result;
    }

    private static String text(NbtCompound e, String key, String fallback) {
        return e.getString(key).isEmpty() ? fallback : e.getString(key);
    }
}
