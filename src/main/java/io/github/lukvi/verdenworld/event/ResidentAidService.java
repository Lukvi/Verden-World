package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

import java.util.Map;

/**
 * Ajuda cotidiana opcional: o jogador pode compartilhar alimentos com um morador ferido.
 * É uma mecânica de gameplay, sem impor profissão, vínculo ou obrigação narrativa.
 */
public final class ResidentAidService {
    private static final float MINIMUM_MISSING_HEALTH = 2.0F;
    private static final Map<Item, Float> FOOD_HEALING = Map.ofEntries(
            Map.entry(Items.BREAD, 6.0F),
            Map.entry(Items.COOKED_BEEF, 8.0F),
            Map.entry(Items.COOKED_PORKCHOP, 8.0F),
            Map.entry(Items.COOKED_MUTTON, 7.0F),
            Map.entry(Items.COOKED_CHICKEN, 6.0F),
            Map.entry(Items.COOKED_COD, 6.0F),
            Map.entry(Items.COOKED_SALMON, 7.0F),
            Map.entry(Items.BAKED_POTATO, 4.0F),
            Map.entry(Items.APPLE, 3.0F),
            Map.entry(Items.CARROT, 2.0F)
    );

    private ResidentAidService() { }

    public static boolean tryHelp(ServerPlayerEntity player, VerdenResidentEntity resident, Hand hand) {
        ItemStack offered = player.getStackInHand(hand);
        Float healing = FOOD_HEALING.get(offered.getItem());
        if (healing == null || !resident.isAlive()) return false;

        float missingHealth = resident.getMaxHealth() - resident.getHealth();
        if (missingHealth < MINIMUM_MISSING_HEALTH) return false;

        resident.heal(healing);
        if (!player.getAbilities().creativeMode) offered.decrement(1);

        // Ajudar também é uma interação social: fortalece o vínculo uma vez por dia
        // e concede XP social sem permitir farm repetido alimentando o mesmo NPC.
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        long day = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime()).dayOfWorld();
        PlayerProgressState.VillagerBond previous =
                progress.villagerBond(player.getUuid(), resident.getUuid());
        boolean dailySocialReward = previous == null || day > previous.lastInteractionDay();
        progress.interactWithVillager(player.getUuid(), resident.getUuid(),
                resident.getResidentProfile().displayName(), day);
        if (dailySocialReward) progress.earn(player.getUuid(), PlayerProgress.Skill.SOCIAL, 2);

        player.sendMessage(Text.literal(resident.getResidentProfile().displayName()
                + ": Obrigado por compartilhar sua comida. Isso ajudou bastante.")
                .formatted(Formatting.GREEN), false);
        return true;
    }
}
