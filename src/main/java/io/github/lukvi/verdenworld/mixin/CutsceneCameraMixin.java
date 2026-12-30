package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.client.CutsceneCamera;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Durante uma cena, leva a câmera para o plano pedido. A entidade focada continua sendo o jogador,
 * em terceira pessoa, para o personagem aparecer na própria cena.
 */
@Mixin(Camera.class)
public abstract class CutsceneCameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Shadow protected abstract void setPos(double x, double y, double z);

    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void verdenWorld$cutscene(BlockView area, Entity focused, boolean thirdPerson, boolean inverseView,
                                      float tickDelta, CallbackInfo info) {
        var pose = CutsceneCamera.pose(focused, tickDelta);
        if (pose == null) return;
        setRotation(pose.yaw(), pose.pitch());
        setPos(pose.x(), pose.y(), pose.z());
    }
}
