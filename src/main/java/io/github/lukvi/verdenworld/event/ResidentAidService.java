package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

/**
 * Ajuda cotidiana opcional: um jogador pode alimentar um morador ferido.
 * É uma mecânica de gameplay, sem impor profissão, vínculo ou obrigação narrativa.
 */
public final class ResidentAidService {
    private static final float MINIMUM_MISSING_HEALTH = 4.0F;
    private static final float HEAL_AMOUNT = 6.0F;

    private ResidentAidService() { }

    public static boolean tryHelp(ServerPlayerEntity player, VerdenResidentEntity resident, Hand hand) {
        ItemStack offered = player.getStackInHand(hand);
        if (!offered.isOf(Items.BREAD) || !resident.isAlive()) return false;

        float missingHealth = resident.getMaxHealth() - resident.getHealth();
        if (missingHealth < MINIMUM_MISSING_HEALTH) return false;

        resident.heal(HEAL_AMOUNT);
        if (!player.getAbilities().creativeMode) offered.decrement(1);

        player.sendMessage(Text.literal(resident.getResidentProfile().displayName()
                + ": Obrigado pela ajuda. Eu precisava recuperar as forças.")
                .formatted(Formatting.GREEN), false);
        return true;
    }
}
