package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.core.SpellFeedback;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tremor curto da câmera nos impactos de magia. Não mexe na mira do jogador. */
@Mixin(Camera.class)
public abstract class SpellShakeMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Shadow public abstract float getYaw();

    @Shadow public abstract float getPitch();

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void verdenWorld$shake(BlockView area, Entity focused, boolean thirdPerson, boolean inverseView,
                                   float tickDelta, CallbackInfo info) {
        if (focused == null) return;
        long now = System.currentTimeMillis();
        float strength = SpellFeedback.shakeAt(focused.getX(), focused.getY(), focused.getZ(), now);
        if (strength <= 0.01F) return;
        setRotation(getYaw() + (float) Math.sin(now * 0.09) * strength,
                getPitch() + (float) Math.cos(now * 0.117) * strength * 0.7F);
    }
}
