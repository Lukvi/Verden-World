package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.core.SpellFeedback;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gestos de conjuração nos braços de jogadores e humanoides. */
@Mixin(BipedEntityModel.class)
public abstract class CastPoseMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void verdenWorld$castPose(LivingEntity entity, float limbAngle, float limbDistance, float age,
                                      float headYaw, float headPitch, CallbackInfo info) {
        SpellFeedback.Pose pose = SpellFeedback.pose(entity.getId(), entity.getWorld().getTime());
        if (pose == null) return;
        float progress = pose.progress();
        switch (pose.gesture()) {
            case "charge" -> {
                float tremble = (float) Math.sin(age * 2.2F) * 0.06F * progress;
                rightArm.pitch = -1.35F + tremble;
                leftArm.pitch = -1.35F - tremble;
                rightArm.yaw = -0.35F;
                leftArm.yaw = 0.35F;
            }
            case "raise" -> {
                rightArm.pitch = -2.85F;
                leftArm.pitch = -2.85F;
                rightArm.roll = 0.25F;
                leftArm.roll = -0.25F;
            }
            case "slam" -> {
                float swing = Math.min(1.0F, progress * 2.5F);
                rightArm.pitch = -2.7F + 2.2F * swing;
                leftArm.pitch = -2.7F + 2.2F * swing;
            }
            case "sweep" -> {
                rightArm.pitch = -1.45F;
                rightArm.yaw = 1.0F - 2.0F * Math.min(1.0F, progress * 2.0F);
            }
            default -> {
                rightArm.pitch = -1.57F + headPitch * ((float) Math.PI / 180);
                rightArm.yaw = headYaw * ((float) Math.PI / 180);
            }
        }
    }
}
