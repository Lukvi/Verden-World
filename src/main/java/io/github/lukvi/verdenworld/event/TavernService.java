package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.TavernServicePolicy;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;

/** Atendimento simples de refeições na taverna de Villaes; transações validadas no servidor. */
public final class TavernService {
    private TavernService() { }

    /**
     * Uma interação com Mønters no inventário solicita um ensopado de viagem.
     * Sem moeda, o NPC mantém o fluxo normal de conversa.
     */
    public static boolean tryServeTravelStew(ServerPlayerEntity player, VerdenResidentEntity resident) {
        if (!TavernServicePolicy.isTavernHost(resident.getProfileId())) return false;

        int available = countMonters(player);
        if (!TavernServicePolicy.shouldHandleOrder(resident.getProfileId(), available,
                player.getAbilities().creativeMode, player.isSneaking())) return false;
        if (!TavernServicePolicy.canAffordMeal(available, player.getAbilities().creativeMode)) {
            player.sendMessage(Text.literal("Lina: O cardápio de hoje tem ensopado de viagem por "
                    + TavernServicePolicy.TRAVEL_STEW_PRICE + " Mønters. Agache-se e interaja comigo para fazer o pedido.")
                    .formatted(Formatting.GOLD), false);
            return true;
        }

        if (!player.getAbilities().creativeMode
                && !removeMonters(player, TavernServicePolicy.TRAVEL_STEW_PRICE)) {
            // Revalida antes de entregar: uma falha de remoção nunca concede refeição gratuita.
            player.sendMessage(Text.literal("Não foi possível concluir o pagamento. Tente novamente.")
                    .formatted(Formatting.RED), false);
            return true;
        }

        player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.TRAVEL_STEW));
        // Feedback físico e sonoro confirma o atendimento sem alterar a transação.
        resident.swingHand(Hand.MAIN_HAND);
        resident.getWorld().playSound(null, resident.getBlockPos(), SoundEvents.ENTITY_VILLAGER_YES,
                SoundCategory.NEUTRAL, 0.45F, 1.1F);
        player.sendMessage(Text.literal("Lina: Aqui está seu ensopado. Que ele ajude a tornar sua viagem mais tranquila.")
                .formatted(Formatting.GREEN), false);
        return true;
    }

    private static int countMonters(ServerPlayerEntity player) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(VerdenWorldMod.MONTER)) {
                count = Math.min(Integer.MAX_VALUE, count + stack.getCount());
            }
        }
        return count;
    }

    private static boolean removeMonters(ServerPlayerEntity player, int amount) {
        if (amount <= 0 || countMonters(player) < amount) return false;
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().size() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isOf(VerdenWorldMod.MONTER)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.decrement(removed);
            if (stack.isEmpty()) player.getInventory().setStack(slot, ItemStack.EMPTY);
            remaining -= removed;
        }
        if (remaining != 0) return false;
        player.getInventory().markDirty();
        return true;
    }
}
