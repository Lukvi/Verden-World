package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.event.PlayerSkillEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Concede experiência apenas quando a pescaria realmente retorna itens. */
@Mixin(FishingBobberEntity.class)
public abstract class FishingBobberMixin {
    @Shadow public abstract PlayerEntity getPlayerOwner();
    @Shadow public abstract Entity getHookedEntity();

    @Inject(method = "use", at = @At("RETURN"))
    private void verden$awardFishingExperience(ItemStack usedItem,
                                                CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValueI() <= 0 || getHookedEntity() != null) return;

        FishingBobberEntity bobber = (FishingBobberEntity) (Object) this;
        World world = bobber.getWorld();
        PlayerEntity player = getPlayerOwner();
        if (!(world instanceof ServerWorld serverWorld)
                || !(player instanceof ServerPlayerEntity serverPlayer)) return;
        io.github.lukvi.verdenworld.event.FishingService.reeled(serverWorld, serverPlayer, bobber);
        if (player.isCreative() || player.isSpectator()) return;

        PlayerSkillEvents.award(serverWorld, serverPlayer, PlayerProgress.Skill.FISHING, 4);
    }
}
