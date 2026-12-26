package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CityAtmospherePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.LocationDiscoveryPolicy;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.LightType;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import org.joml.Vector3f;

/** Névoa, pétalas e luzes ao redor de quem está numa das cidades marcantes. */
public final class CityAtmosphereService {
    private static final ParticleEffect PURPLE_LIGHT =
            new DustParticleEffect(new Vector3f(0.62F, 0.32F, 0.92F), 1.1F);

    private CityAtmosphereService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CityAtmosphereService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 10 != 0 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        int hour = VerdenCalendar.atDayTicks(world.getTimeOfDay()).hour();
        for (ServerPlayerEntity player : world.getPlayers()) {
            for (Location location : VerdenWorldMod.terrain().locations) {
                CityAtmospherePolicy.Mood mood = CityAtmospherePolicy.moodFor(location.id);
                if (mood == CityAtmospherePolicy.Mood.NONE || !LocationDiscoveryPolicy.isWithinDiscoveryRange(
                        location, player.getBlockX(), player.getBlockZ())) continue;
                if (mood != CityAtmospherePolicy.Mood.RIVER_FIREFLIES)
                    emit(world, player, mood, CityAtmospherePolicy.density(mood, hour));
                emitFireflies(world, player, CityAtmospherePolicy.fireflies(mood, hour));
                break;
            }
        }
    }

    private static void emitFireflies(ServerWorld world, ServerPlayerEntity player, int amount) {
        Random random = world.getRandom();
        for (int i = 0; i < amount; i++) {
            double x = player.getX() + random.nextDouble() * 24 - 12;
            double y = player.getY() + 0.4 + random.nextDouble() * 2.5;
            double z = player.getZ() + random.nextDouble() * 24 - 12;
            // Aceita a sombra das árvores, mas não o interior das casas.
            BlockPos pos = BlockPos.ofFloored(x, y, z);
            if (!world.isAir(pos) || world.getLightLevel(LightType.SKY, pos) < 9) continue;
            world.spawnParticles(player, VerdenParticles.FIREFLY, false, x, y, z, 1, 0.1, 0.1, 0.1, 0.01);
        }
    }

    private static void emit(ServerWorld world, ServerPlayerEntity player,
                             CityAtmospherePolicy.Mood mood, int amount) {
        Random random = world.getRandom();
        for (int i = 0; i < amount; i++) {
            double x = player.getX() + random.nextDouble() * 32 - 16;
            double z = player.getZ() + random.nextDouble() * 32 - 16;
            double y = player.getY() + switch (mood) {
                case JORD_FOG -> random.nextDouble() * 2.5;
                case MONTAINEZZ_PETALS -> 3 + random.nextDouble() * 5;
                default -> 1 + random.nextDouble() * 4;
            };
            // Só a céu aberto, para nada aparecer dentro das casas.
            if (!world.isSkyVisible(BlockPos.ofFloored(x, y, z))) continue;
            ParticleEffect effect = switch (mood) {
                // Névoa baixa misturada à fumaça das forjas.
                case JORD_FOG -> i % 4 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD;
                // Pétalas dos ipês rosas (partícula de cerejeira como substituta).
                case MONTAINEZZ_PETALS -> ParticleTypes.CHERRY_LEAVES;
                default -> PURPLE_LIGHT;
            };
            world.spawnParticles(player, effect, false, x, y, z, 1, 0.3, 0.1, 0.3, 0.005);
        }
    }
}
