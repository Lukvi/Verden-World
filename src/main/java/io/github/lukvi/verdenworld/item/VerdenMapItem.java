package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.client.VerdenMapScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Abre o atlas geral de Verden com as localidades e a geografia do mundo. */
public final class VerdenMapItem extends Item {
    public VerdenMapItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) MinecraftClient.getInstance().setScreen(new VerdenMapScreen());
        return TypedActionResult.success(stack, world.isClient);
    }
}