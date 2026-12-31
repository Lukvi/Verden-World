package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Solta uma lanterna à frente do jogador, visível a quem estiver por perto. */
public final class SkyLanternItem extends Item {
    public SkyLanternItem(Settings settings) {
        super(settings);
    }

    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (world instanceof ServerWorld server) {
            Vec3d at = player.getEyePos().add(player.getRotationVector().multiply(1.6)).add(0, -0.3, 0);
            for (ServerPlayerEntity viewer : server.getPlayers()) {
                server.spawnParticles(viewer, VerdenParticles.LANTERN, true, at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
            world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.PLAYERS,
                    0.4F, 1.6F);
            player.getItemCooldownManager().set(this, 10);
            if (!player.getAbilities().creativeMode) stack.decrement(1);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
