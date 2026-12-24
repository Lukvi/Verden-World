package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.SettlementLore;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Moradores comentam o dia quando o jogador passa perto. A fala aparece acima
 * da barra de itens, sem encher o chat. Desligue com -Dverden.barks=false.
 */
public final class ResidentBarkService {
    private static final int PLAYER_COOLDOWN = 600;
    private static final int RESIDENT_COOLDOWN = 2400;
    private static final Map<UUID, Integer> PLAYER_READY = new HashMap<>();
    private static final Map<UUID, Integer> RESIDENT_READY = new HashMap<>();

    private ResidentBarkService() { }

    public static void register() {
        if (!Boolean.parseBoolean(System.getProperty("verden.barks", "true"))) return;
        ServerTickEvents.END_SERVER_TICK.register(ResidentBarkService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            PLAYER_READY.clear();
            RESIDENT_READY.clear();
        });
    }

    private static void tick(MinecraftServer server) {
        int now = server.getTicks();
        if (now % 40 != 0) return;
        if (now % 6000 == 0) RESIDENT_READY.values().removeIf(ready -> ready <= now);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isSpectator() || player.getServerWorld().getRegistryKey() != World.OVERWORLD
                    || PLAYER_READY.getOrDefault(player.getUuid(), 0) > now
                    || player.getRandom().nextInt(3) != 0) continue;
            List<VerdenResidentEntity> near = player.getServerWorld().getEntitiesByClass(
                    VerdenResidentEntity.class, player.getBoundingBox().expand(6.0),
                    resident -> resident.isAlive() && !resident.isIntroductionCrowd()
                            && !resident.isSleeping()
                            && RESIDENT_READY.getOrDefault(resident.getUuid(), 0) <= now
                            && resident.canSee(player));
            if (near.isEmpty()) continue;
            VerdenResidentEntity resident = near.get(player.getRandom().nextInt(near.size()));
            String line = SettlementLore.bark(ResidentDialogueService.settlementId(resident),
                    player.getServerWorld().getTimeOfDay(), player.getServerWorld().isRaining(),
                    player.getRandom().nextInt(1000));
            resident.getLookControl().lookAt(player, 25.0F, 25.0F);
            player.sendMessage(Text.literal(resident.getResidentProfile().displayName() + ": ")
                    .formatted(Formatting.GOLD)
                    .append(Text.literal(line).formatted(Formatting.WHITE)), true);
            PLAYER_READY.put(player.getUuid(), now + PLAYER_COOLDOWN);
            RESIDENT_READY.put(resident.getUuid(), now + RESIDENT_COOLDOWN);
        }
    }
}
