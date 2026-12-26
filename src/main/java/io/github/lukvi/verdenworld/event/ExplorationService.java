package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.ArrivalBannerPolicy;
import io.github.lukvi.verdenworld.network.VerdenArrivalBannerPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.LocationDiscoveryPolicy;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.ExplorationScanPolicy;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Registra células de exploração e a primeira chegada a localidades nomeadas.
 * Recompensas e raios são adaptações de gameplay, não fatos canônicos.
 */
public final class ExplorationService {

    /** Localidade em que cada jogador está; vale só para a sessão. */
    private static final Map<UUID, Location> CURRENT = new HashMap<>();

    private ExplorationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ExplorationService::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                CURRENT.remove(handler.player.getUuid()));
    }

    private static void tick(ServerWorld world) {
        long persistentTime = PlayerProgressState.persistentWorldTime(world);
        if (!ExplorationScanPolicy.shouldScan(persistentTime)) return;
        if (world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;

        PlayerProgressState state = PlayerProgressState.get(world);
        List<Location> locations = VerdenWorldMod.terrain().locations;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;

            boolean newArea = state.discoverArea(player.getUuid(), player.getBlockX(), player.getBlockZ());
            if (newArea) PlayerSkillEvents.award(
                    world, player, PlayerProgress.Skill.EXPLORATION, LocationDiscoveryPolicy.EXPERIENCE_PER_AREA);

            long worldDay = VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld();
            VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(persistentTime);
            Location inside = CURRENT.get(player.getUuid());
            if (inside != null && !ArrivalBannerPolicy.stillInside(
                    inside, player.getBlockX(), player.getBlockZ())) {
                CURRENT.remove(player.getUuid());
                inside = null;
            }
            int discovered = 0;
            Location arrival = null;
            int arrivalExperience = 0;
            for (Location location : locations) {
                if (!LocationDiscoveryPolicy.isWithinDiscoveryRange(
                        location, player.getBlockX(), player.getBlockZ())) continue;
                boolean first = state.discoverLocation(player.getUuid(), location.id, worldDay);
                if (first) {
                    PlayerSkillEvents.award(world, player,
                            PlayerProgress.Skill.EXPLORATION, LocationDiscoveryPolicy.EXPERIENCE_PER_LOCATION);
                    discovered++;
                }
                // Uma descoberta tem prioridade; senão, só anuncia quem vem de fora.
                if (first || (inside == null && arrival == null)) {
                    arrival = location;
                    arrivalExperience = first ? LocationDiscoveryPolicy.EXPERIENCE_PER_LOCATION : 0;
                }
            }

            if (arrival != null) {
                CURRENT.put(player.getUuid(), arrival);
                ServerPlayNetworking.send(player, new VerdenArrivalBannerPayload(arrival.name, arrival.kind,
                        arrival.isSettlement(), date.dayOfMonth(), (int) date.monthNumber(), arrivalExperience,
                        arrival.x, arrival.z));
            }
            if (discovered > 0) {
                player.sendMessage(Text.literal("Novo local descoberto: " + arrival.name + "  ·  +"
                        + LocationDiscoveryPolicy.totalExperience(newArea, discovered) + " XP Exploração")
                        .formatted(Formatting.GOLD), true);
            } else if (newArea) {
                player.sendMessage(Text.literal("Nova área explorada  ·  +"
                        + LocationDiscoveryPolicy.EXPERIENCE_PER_AREA
                        + " XP Exploração").formatted(Formatting.GOLD), true);
            }
        }
    }
}
