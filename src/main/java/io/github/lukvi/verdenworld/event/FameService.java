package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/** Liga os feitos aos títulos e avisa quando um novo é conquistado. */
final class FameService {
    private FameService() { }

    static FamePolicy.Deeds deeds(ServerPlayerEntity player) {
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        int best = 0;
        for (Location location : VerdenWorldMod.terrain().locations) {
            best = Math.max(best, progress.regionalReputation(player.getUuid(), location.region));
        }
        return FameState.get(player.getServerWorld()).deeds(player.getUuid(), best);
    }

    /** Anuncia os títulos que não estavam na lista tirada antes do feito. */
    static void announceNew(ServerPlayerEntity player, List<String> before) {
        for (String title : FamePolicy.unlocked(deeds(player))) {
            if (!before.contains(title)) player.sendMessage(Text.literal(
                    "Novo título: " + title + ". Escolha no diário (J).").formatted(Formatting.GOLD), false);
        }
    }
}
