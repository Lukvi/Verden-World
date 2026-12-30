package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.client.gps.GpsHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sobe as mensagens do chat para não ficarem atrás do minimapa; com o chat aberto, nada muda. */
@Mixin(ChatHud.class)
public abstract class ChatAboveMinimapMixin {
    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void verdenWorld$lift(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused,
                                  CallbackInfo info) {
        context.getMatrices().push();
        if (!focused) context.getMatrices().translate(0, -GpsHud.chatLift(), 0);
    }

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void verdenWorld$restore(DrawContext context, int currentTick, int mouseX, int mouseY, boolean focused,
                                     CallbackInfo info) {
        context.getMatrices().pop();
    }
}
