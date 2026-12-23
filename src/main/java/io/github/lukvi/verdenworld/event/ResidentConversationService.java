package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** Primeira camada de diálogo: respostas vêm do perfil e do vínculo individual jogador-morador. */
public final class ResidentConversationService {
    private ResidentConversationService() { }

    public static void begin(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ResidentProfile profile = resident.getResidentProfile();
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        PlayerProgressState.VillagerBond bond = state.villagerBond(player.getUuid(), resident.getUuid());
        int affinity = bond == null ? 0 : bond.affinity();
        String line = affinity >= 3 ? profile.familiarGreeting() : profile.firstGreeting();
        player.sendMessage(Text.literal(profile.displayName() + ": " + line), false);
    }
}
