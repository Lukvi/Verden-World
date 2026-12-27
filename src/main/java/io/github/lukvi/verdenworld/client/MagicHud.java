package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicy;
import io.github.lukvi.verdenworld.core.SpellUi;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

/** Barra de magias: escolhida em destaque, botão de lançar, quatro espaços e Aura. */
final class MagicHud {
    /** Maior recarga vista em cada espaço, para o ponteiro de recarga. */
    private static final int[] TOTALS = new int[4];
    static int selected;

    private MagicHud() { }

    static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null || client.options.hudHidden || client.player.isSpectator()) return;
            if (client.currentScreen instanceof SpellWheelScreen || client.currentScreen instanceof GrimoireScreen) return;
            boolean any = false;
            for (int slot = 0; slot < 4; slot++) any |= !VerdenWorldClient.slotState(slot).isEmpty();
            if (!any) return;
            if (VerdenWorldClient.slotState(selected).isEmpty()) select(1);
            SpellUi.hud(new GuiPainter(context), context.getScaledWindowWidth(), context.getScaledWindowHeight(),
                    slots(), selected, VerdenWorldClient.aura(), Math.max(1, VerdenWorldClient.auraMaximum()),
                    VerdenWorldClient.castKeyName(), VerdenWorldClient.wheelKeyName(),
                    client.player.age + tickCounter.getTickDelta(false));
        });
    }

    /** Anda para o próximo espaço ocupado. */
    static void select(int step) {
        for (int i = 1; i <= 4; i++) {
            int next = Math.floorMod(selected + i * step, 4);
            if (!VerdenWorldClient.slotState(next).isEmpty()) {
                selected = next;
                return;
            }
        }
    }

    static SpellUi.Slot[] slots() {
        SpellUi.Slot[] slots = new SpellUi.Slot[4];
        for (int i = 0; i < 4; i++) {
            String state = VerdenWorldClient.slotState(i);
            int bar = state.indexOf('|');
            String effect = bar < 0 ? "" : state.substring(0, bar);
            int seconds = AbilityCooldownHudPolicy.secondsAt(VerdenWorldClient.cooldownsPacked(), i);
            if (seconds == 0) TOTALS[i] = 0;
            else TOTALS[i] = Math.max(TOTALS[i], seconds);
            float left = TOTALS[i] == 0 ? 0.0F : (float) seconds / TOTALS[i];
            slots[i] = new SpellUi.Slot(state.substring(bar + 1), effect, seconds, left, VerdenWorldClient.slotCost(i));
        }
        return slots;
    }
}
