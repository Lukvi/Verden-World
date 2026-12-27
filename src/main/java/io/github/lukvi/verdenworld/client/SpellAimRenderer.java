package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.ArcaneArts;
import io.github.lukvi.verdenworld.core.SpellAim;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

/** Círculo no chão enquanto a tecla de lançar está segurada. */
final class SpellAimRenderer {
    static boolean aiming;

    private SpellAimRenderer() { }

    static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!aiming || client.player == null || context.matrixStack() == null || context.consumers() == null)
                return;
            String state = VerdenWorldClient.slotState(MagicHud.selected);
            int bar = state.indexOf('|');
            if (bar <= 0) return;
            String effect = state.substring(0, bar);
            SpellAim aim = SpellAim.of(effect);
            float delta = context.tickCounter().getTickDelta(false);
            Vec3d at = aim.range() == 0 ? client.player.getLerpedPos(delta)
                    : client.player.raycast(aim.range(), delta, false).getPos();
            Vec3d camera = context.camera().getPos();
            MatrixStack matrices = context.matrixStack();
            matrices.push();
            matrices.translate(at.x - camera.x, at.y - camera.y + 0.08, at.z - camera.z);
            matrices.scale(aim.radius(), aim.radius(), aim.radius());
            SpellRenderer.draw(matrices, context.consumers(), "circle", ArcaneArts.look(effect)[0],
                    client.player.age + delta, 0.75F);
            matrices.pop();
        });
    }
}
