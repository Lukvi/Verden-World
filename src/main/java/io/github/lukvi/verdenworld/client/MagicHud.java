package io.github.lukvi.verdenworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.AbilityCooldownHudPolicy;
import io.github.lukvi.verdenworld.core.ArcaneArts;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Barra de Aura e os quatro espaços de habilidade, no canto inferior direito. */
final class MagicHud {
    private static final int SIZE = 22;

    private MagicHud() { }

    static void register() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> render(context));
    }

    private static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.player.isSpectator()) return;
        boolean any = false;
        for (int slot = 0; slot < 4; slot++) any |= !VerdenWorldClient.slotState(slot).isEmpty();
        if (!any) return;

        int left = context.getScaledWindowWidth() - 4 * (SIZE + 2) - 4;
        int top = context.getScaledWindowHeight() - SIZE - 6;
        int width = 4 * (SIZE + 2) - 2;

        int maximum = Math.max(1, VerdenWorldClient.auraMaximum());
        int aura = VerdenWorldClient.aura();
        context.fill(left - 1, top - 9, left + width + 1, top - 2, 0xFF17131F);
        context.fill(left, top - 8, left + width * aura / maximum, top - 3, 0xFF8B6CE0);
        context.fill(left, top - 8, left + width * aura / maximum, top - 7, 0xFFD3C2FF);
        String amount = aura + "/" + maximum;
        context.drawTextWithShadow(client.textRenderer, Text.literal(amount),
                left + width - client.textRenderer.getWidth(amount), top - 18, 0xFFD3C2FF);

        for (int slot = 0; slot < 4; slot++) {
            int x = left + slot * (SIZE + 2);
            String state = VerdenWorldClient.slotState(slot);
            String effect = state.isEmpty() ? "" : state.substring(0, Math.max(0, state.indexOf('|')));
            String[] look = ArcaneArts.look(effect);
            int color = 0xFF000000 | ArcaneArts.color(look[0]);
            context.fill(x, top, x + SIZE, top + SIZE, state.isEmpty() ? 0xFF4A4450 : color);
            context.fill(x + 1, top + 1, x + SIZE - 1, top + SIZE - 1, 0xE0140F1C);
            if (!state.isEmpty()) {
                icon(context, x + 3, top + 3, look);
                int seconds = AbilityCooldownHudPolicy.secondsAt(VerdenWorldClient.cooldownsPacked(), slot);
                if (seconds > 0) {
                    context.fill(x + 1, top + 1, x + SIZE - 1, top + SIZE - 1, 0xB0000000);
                    context.drawCenteredTextWithShadow(client.textRenderer, Text.literal(Integer.toString(seconds)),
                            x + SIZE / 2, top + 7, 0xFFFFFFFF);
                }
            }
            String key = new String[] {"Z", "X", "C", "V"}[slot];
            context.drawTextWithShadow(client.textRenderer, Text.literal(key), x + 2, top + SIZE - 8, 0xFFFFE4AD);
        }
    }

    /** Figura branca de 16×16 tingida com a cor da escola. */
    static void icon(DrawContext context, int x, int y, String[] look) {
        Identifier texture = VerdenWorldMod.id("textures/gui/magic/" + glyph(look[1]) + ".png");
        int color = ArcaneArts.color(look[0]);
        RenderSystem.enableBlend();
        context.setShaderColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
        context.drawTexture(texture, x, y, 0.0F, 0.0F, 16, 16, 16, 16);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static String glyph(String kind) {
        return switch (kind) {
            case "bolt", "flurry" -> "bolt";
            case "barrage", "tempest", "breath" -> "rain";
            case "nova", "push", "stunburst", "stun" -> "nova";
            case "summon" -> "summon";
            case "heal", "cleanse", "meal", "drink" -> "heal";
            case "ward", "brace", "shield" -> "shield";
            case "cleave", "imbue" -> "blade";
            case "speed", "leap", "flight", "stealth" -> "wing";
            case "vision", "treasure", "blind" -> "eye";
            case "root", "fear", "dance", "charm", "curse", "venom" -> "spiral";
            case "form" -> "paw";
            case "blink", "swap", "recall" -> "portal";
            case "revive", "drain", "sacrifice" -> "heart";
            case "coin", "pickpocket", "unlock" -> "coin";
            case "wall", "trap" -> "wall";
            case "totem" -> "totem";
            case "invis" -> "ghost";
            default -> "bolt";
        };
    }
}
