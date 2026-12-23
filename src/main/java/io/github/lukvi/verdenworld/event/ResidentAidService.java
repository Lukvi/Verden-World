package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.VerdenWorldMod;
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
            Map.entry(Items.CARROT, 2.0F),
            // Refeições próprias do mod também podem ser compartilhadas com moradores feridos.
            Map.entry(VerdenWorldMod.TRAVEL_STEW, 8.0F),
            Map.entry(VerdenWorldMod.MILITARY_RATION, 5.0F)
    );

    private ResidentAidService() { }

    public static boolean tryHelp(ServerPlayerEntity player, VerdenResidentEntity resident, Hand hand) {
        ItemStack offered = player.getStackInHand(hand);
        Float healing = FOOD_HEALING.get(offered.getItem());
        if (healing == null || !resident.isAlive()) return false;

        float missingHealth = resident.getMaxHealth() - resident.getHealth();
        if (missingHealth < MINIMUM_MISSING_HEALTH) return false;

        // Um vínculo duradouro torna o cuidado mais eficaz, sem substituir o alimento
        // nem criar cura gratuita. Os bônus são limitados e calculados no servidor.
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        PlayerProgressState.VillagerBond previous =
                progress.villagerBond(player.getUuid(), resident.getUuid());
        int affinity = previous == null ? 0 : previous.affinity();
        float healingBonus = io.github.lukvi.verdenworld.core.ResidentAidPolicy.healingBonus(affinity);
        resident.heal(healing + healingBonus);
        if (!player.getAbilities().creativeMode) offered.decrement(1);

        // Ajudar também é uma interação social: fortalece o vínculo uma vez por dia
        // e concede XP social sem permitir farm repetido alimentando o mesmo NPC.
        long day = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime()).dayOfWorld();
        boolean dailySocialReward = previous == null || day > previous.lastInteractionDay();
        progress.interactWithVillager(player.getUuid(), resident.getUuid(),
                resident.getResidentProfile().displayName(), day);
        if (dailySocialReward) progress.earn(player.getUuid(), PlayerProgress.Skill.SOCIAL, 2);

        String thanks = healingBonus > 0.0F
                ? ": Obrigado por compartilhar sua comida. Nossa amizade torna esses gestos ainda mais especiais."
                : ": Obrigado por compartilhar sua comida. Isso ajudou bastante.";
        player.sendMessage(Text.literal(resident.getResidentProfile().displayName() + thanks)
                .formatted(Formatting.GREEN), false);
        return true;
    }
}
