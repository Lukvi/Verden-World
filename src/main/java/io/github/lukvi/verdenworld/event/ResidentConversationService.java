package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Conversas variam com o vínculo e com o dia do mundo. */
public final class ResidentConversationService {
    private ResidentConversationService() { }
    public static void begin(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ResidentProfile profile = resident.getResidentProfile();
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        PlayerProgressState.VillagerBond bond = state.villagerBond(player.getUuid(), resident.getUuid());
        int affinity = bond == null ? 0 : bond.affinity();
        String greeting = affinity >= 3 ? profile.familiarGreeting() : profile.firstGreeting();
        player.sendMessage(Text.literal(profile.displayName() + ": " + greeting), false);
        long day = Math.floorDiv(player.getServerWorld().getTimeOfDay(), 24000L);
        String topic = ResidentAmbientDialogue.forDay(profile.id(), player, day);
        player.sendMessage(Text.literal(profile.displayName() + ": " + topic), false);
    }
}
