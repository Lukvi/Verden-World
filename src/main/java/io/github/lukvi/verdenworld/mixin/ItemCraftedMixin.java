package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.event.PlayerSkillEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reconhece itens realmente obtidos por fabricação, culinária ou forja. */
@Mixin(Item.class)
public abstract class ItemCraftedMixin {
    @Inject(method = "onCraftByPlayer", at = @At("TAIL"))
    private void verden$awardProductionExperience(ItemStack stack, World world,
                                                   PlayerEntity player, CallbackInfo ci) {
        if (!(world instanceof ServerWorld serverWorld)
                || !(player instanceof ServerPlayerEntity serverPlayer)
                || player.isCreative() || player.isSpectator()
                || stack.isEmpty()) return;

        if (stack.contains(DataComponentTypes.FOOD)) {
            PlayerSkillEvents.award(serverWorld, serverPlayer, PlayerProgress.Skill.COOKING, 3);
        } else {
            PlayerSkillEvents.award(serverWorld, serverPlayer, PlayerProgress.Skill.CRAFTING, 2);
        }
    }
}
