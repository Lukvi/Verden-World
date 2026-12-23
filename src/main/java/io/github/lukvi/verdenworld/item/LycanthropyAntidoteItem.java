package io.github.lukvi.verdenworld.item;

import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Antídoto experimental inspirado no composto vermelho usado por Franklin Kurt. */
public final class LycanthropyAntidoteItem extends Item {
    public LycanthropyAntidoteItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld)
                || !PlayerProgressState.get(serverWorld).cureLycanthropy(user.getUuid())) {
            user.sendMessage(Text.literal("O antídoto não encontra uma infecção ativa que ainda possa ser interrompida."), true);
            return TypedActionResult.fail(stack);
        }
        consume(stack, user);
        user.sendMessage(Text.literal("O antídoto interrompeu a licantropia antes da transformação.")
                .formatted(net.minecraft.util.Formatting.GREEN), false);
        return TypedActionResult.success(stack, false);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity target, Hand hand) {
        if (user.getWorld().isClient) return ActionResult.SUCCESS;
        if (!(user.getWorld() instanceof ServerWorld serverWorld)
                || !PlayerProgressState.get(serverWorld).cureLycanthropy(target.getUuid())) {
            user.sendMessage(Text.literal("Não há uma infecção tratável nessa pessoa."), true);
            return ActionResult.FAIL;
        }
        consume(stack, user);
        if (target instanceof PlayerEntity player) {
            player.sendMessage(Text.literal("O antídoto interrompeu a licantropia antes da transformação.")
                    .formatted(net.minecraft.util.Formatting.GREEN), false);
        } else {
            user.sendMessage(Text.literal("Você administrou o antídoto. A transformação foi impedida.")
                    .formatted(net.minecraft.util.Formatting.GREEN), false);
        }
        return ActionResult.SUCCESS;
    }

    private static void consume(ItemStack stack, PlayerEntity user) {
        if (!user.getAbilities().creativeMode) stack.decrement(1);
    }
}
