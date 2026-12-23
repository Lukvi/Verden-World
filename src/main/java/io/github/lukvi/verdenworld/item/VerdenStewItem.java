package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

/** Ensopado simples de viagem: item de gameplay, não receita estabelecida pelo cânone. */
public final class VerdenStewItem extends Item {
    public VerdenStewItem(Settings settings) {
        super(settings);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (result.isEmpty() && user instanceof PlayerEntity player
                && !player.getAbilities().creativeMode) {
            return new ItemStack(Items.BOWL);
        }
        return result;
    }
}
