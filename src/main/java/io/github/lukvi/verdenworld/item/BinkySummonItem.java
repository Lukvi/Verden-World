package io.github.lukvi.verdenworld.item;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Ferramenta de encenação/teste para o cavalo nomeado Binky.
 * É deliberadamente limitada ao modo criativo: os livros não definem um item
 * de invocação nem um ponto permanente de surgimento para o animal.
 */
public final class BinkySummonItem extends Item {
    public BinkySummonItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!user.getAbilities().creativeMode) return TypedActionResult.fail(stack);
        if (!world.isClient) {
            HorseEntity horse = EntityType.HORSE.create(world);
            if (horse == null) return TypedActionResult.fail(stack);
            double radians = Math.toRadians(user.getYaw());
            double x = user.getX() - Math.sin(radians) * 2.0D;
            double z = user.getZ() + Math.cos(radians) * 2.0D;
            horse.refreshPositionAndAngles(x, user.getY(), z, user.getYaw(), 0.0F);
            horse.setCustomName(Text.literal("Binky"));
            horse.setCustomNameVisible(true);
            world.spawnEntity(horse);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
