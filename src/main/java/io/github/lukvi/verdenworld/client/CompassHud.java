package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CompassPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.network.VerdenCompassPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.world.World;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

/** Bússola no topo da tela: rumos, lugares próximos e o destino do encargo. N liga e desliga. */
public final class CompassHud {
    private static final int HALF_WIDTH = 91;
    private static final int RANGE = 1200;
    private static Set<String> discovered = Set.of();
    private static Set<String> errands = Set.of();
    private static boolean available;
    private static boolean enabled = true;

    /** Objetivo exato de um trabalho em andamento. */
    public record Mission(String name, int x, int z) { }

    private static java.util.List<Mission> missions = java.util.List.of();

    private CompassHud() { }

    public static void register() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.verden_world.compass", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, "category.verden_world"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) enabled = !enabled;
        });
        ClientPlayNetworking.registerGlobalReceiver(VerdenCompassPayload.ID, (payload, context) -> {
            discovered = payload.discovered().isEmpty() ? Set.of() : Set.of(payload.discovered().split(","));
            errands = payload.errand().isEmpty() ? Set.of() : Set.of(payload.errand().split(","));
            var next = new java.util.ArrayList<Mission>();
            for (String line : payload.goals().split("\n")) {
                String[] part = line.split("\t", 3);
                if (part.length == 3)
                    next.add(new Mission(part[2], Integer.parseInt(part[0]), Integer.parseInt(part[1])));
            }
            missions = java.util.List.copyOf(next);
            available = true;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            discovered = Set.of();
            errands = Set.of();
            missions = java.util.List.of();
            available = false;
        });
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context, tickCounter.getTickDelta(false)));
    }

    /** Objetivos dos trabalhos em andamento, para o mapa GPS. */
    public static java.util.List<Mission> missions() { return missions; }

    /** Se o servidor já contou os objetivos desde que se entrou no mundo. */
    public static boolean ready() { return available; }

    /** Lugares de encargos em andamento. */
    public static Set<String> errands() { return errands; }

    private static void render(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!available || !enabled || client.player == null || client.world == null || client.options.hudHidden
                || client.currentScreen != null || client.getDebugHud().shouldShowDebugHud()
                || client.world.getRegistryKey() != World.OVERWORLD) return;
        float yaw = client.player.getYaw(delta);
        int centre = context.getScaledWindowWidth() / 2, top = 4;

        context.fill(centre - HALF_WIDTH - 4, top, centre + HALF_WIDTH + 4, top + 13, 0x66000000);
        context.fill(centre - HALF_WIDTH - 4, top, centre + HALF_WIDTH + 4, top + 1, 0xFFB8955D);
        context.fill(centre - HALF_WIDTH - 4, top + 12, centre + HALF_WIDTH + 4, top + 13, 0xFF80613B);
        context.fill(centre, top + 1, centre + 1, top + 3, 0xFFFFDFA2);

        // Rumos e marcas a cada 15 graus (0 = sul no Minecraft).
        for (int angle = 0; angle < 360; angle += 15) {
            float relative = CompassPolicy.wrap(angle - yaw);
            if (!CompassPolicy.visible(relative)) continue;
            int x = centre + CompassPolicy.offset(relative, HALF_WIDTH);
            String letter = switch (angle) {
                case 0 -> "S";
                case 90 -> "O";
                case 180 -> "N";
                case 270 -> "L";
                default -> null;
            };
            if (letter == null) context.fill(x, top + 5, x + 1, top + 8, 0x88E0D9C9);
            else context.drawCenteredTextWithShadow(client.textRenderer, letter, x, top + 3,
                    angle == 180 ? 0xFFFF9A7A : 0xFFF0EEE8);
        }

        Location focus = null;
        float best = CompassPolicy.FOCUS;
        int focusDistance = 0;
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending) continue;
            boolean known = discovered.contains(place.id);
            boolean target = errands.contains(place.id);
            if (!place.isSettlement() && !known && !target) continue;
            double dx = place.x + 0.5 - client.player.getX(), dz = place.z + 0.5 - client.player.getZ();
            int distance = (int) Math.sqrt(dx * dx + dz * dz);
            if (distance > RANGE && !target) continue;
            float relative = CompassPolicy.relative(dx, dz, yaw);
            // O destino do encargo nunca some: fora do campo, fica preso na ponta da barra.
            if (!CompassPolicy.visible(relative) && !target) continue;
            int x = centre + CompassPolicy.offset(relative, HALF_WIDTH);
            int size = place.isCapital() ? 3 : 2;
            int color = target ? 0xFFFFD34D : known ? 0xFFB9D99A : 0xFFE4E0D2;
            int y = top + 16;
            context.fill(x - size, y - size, x + size + 1, y + size + 1, color);
            // Lugar ainda não descoberto aparece vazado.
            if (!known && !target) context.fill(x - size + 1, y - size + 1, x + size, y + size, 0xFF101914);
            if (Math.abs(relative) < best) {
                best = Math.abs(relative);
                focus = place;
                focusDistance = distance;
            }
        }
        if (focus != null) {
            String name = discovered.contains(focus.id) || errands.contains(focus.id) ? focus.name : "Lugar desconhecido";
            context.drawCenteredTextWithShadow(client.textRenderer, name + " · " + focusDistance + " m",
                    centre, top + 22, 0xFFFFDFA2);
        }
    }
}
