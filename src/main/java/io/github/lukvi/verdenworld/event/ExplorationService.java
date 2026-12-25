package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Registra células de exploração e a primeira chegada a localidades nomeadas.
 * Recompensas e raios são adaptações de gameplay, não fatos canônicos.
 */
public final class ExplorationService {

    private ExplorationService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(ExplorationService::tick);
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

            List<String> newLocations = new ArrayList<>();
            long worldDay = VerdenCalendar.atWorldTicks(persistentTime).dayOfWorld();
            for (Location location : locations) {
                if (!LocationDiscoveryPolicy.isWithinDiscoveryRange(
                        location, player.getBlockX(), player.getBlockZ())) continue;
                if (!state.discoverLocation(player.getUuid(), location.id, worldDay)) continue;
                PlayerSkillEvents.award(world, player,
                        PlayerProgress.Skill.EXPLORATION, LocationDiscoveryPolicy.EXPERIENCE_PER_LOCATION);
                newLocations.add(location.name);
            }

            if (!newLocations.isEmpty()) {
                String names = String.join(", ", newLocations);
                int totalExperience = LocationDiscoveryPolicy.totalExperience(newArea, newLocations.size());
                String areaNote = newArea ? " (inclui área nova)" : "";
                player.sendMessage(Text.literal("Novo local descoberto: " + names
                        + "  ·  +" + totalExperience + " XP Exploração" + areaNote)
                        .formatted(Formatting.GOLD), true);
            } else if (newArea) {
                player.sendMessage(Text.literal("Nova área explorada  ·  +"
                        + LocationDiscoveryPolicy.EXPERIENCE_PER_AREA
                        + " XP Exploração").formatted(Formatting.GOLD), true);
            }
        }
    }
}
