package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Poção vermelha de cura leve usada por Trinity no início de Prelúdio. */
public final class VerdenHealingPotionItem extends Item {
    public VerdenHealingPotionItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        // Não desperdiça um consumível quando o jogador já está com a vida cheia.
        // A condição é avaliada nos dois lados para manter o resultado previsto pelo cliente.
        if (user.getHealth() >= user.getMaxHealth()) {
            return TypedActionResult.fail(stack);
        }
        if (!world.isClient) {
            user.heal(4.0F);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
