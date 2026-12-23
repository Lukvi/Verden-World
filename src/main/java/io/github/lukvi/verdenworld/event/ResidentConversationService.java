package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.ResidentHouseholdCatalog;
import io.github.lukvi.verdenworld.core.HouseholdActivityCatalog;
import io.github.lukvi.verdenworld.core.CommunityActivityCatalog;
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
        ResidentHouseholdCatalog.Household home = ResidentHouseholdCatalog.forResident(profile.id());
        if (home != null) {
            player.sendMessage(Text.literal(profile.displayName() + ": " + home.summaryFor(profile.id())), false);
            var chore = HouseholdActivityCatalog.forResident(profile.occupation(), day, 0);
            if (chore != null) player.sendMessage(Text.literal(profile.displayName() + ": Em casa, hoje vou " + chore.action().toLowerCase(java.util.Locale.ROOT) + "."), false);
        }
        var communityActivity = CommunityActivityCatalog.forResident(profile.id(), profile.occupation(), day);
        player.sendMessage(Text.literal(profile.displayName() + ": Depois, pretendo "
                + communityActivity.description() + "."), false);
    }
}
