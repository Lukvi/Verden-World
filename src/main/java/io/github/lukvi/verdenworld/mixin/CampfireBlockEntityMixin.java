package io.github.lukvi.verdenworld.mixin;

import io.github.lukvi.verdenworld.CampBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A fogueira de viajante cozinha como a do jogo: usa o mesmo tipo de entidade de bloco. */
@Mixin(BlockEntityType.class)
public abstract class CampfireBlockEntityMixin {
    @Inject(method = "supports", at = @At("HEAD"), cancellable = true)
    private void verden$supportsTravelerCampfire(BlockState state, CallbackInfoReturnable<Boolean> info) {
        if ((Object) this == BlockEntityType.CAMPFIRE && state.isOf(CampBlocks.CAMPFIRE)) info.setReturnValue(true);
    }
}
