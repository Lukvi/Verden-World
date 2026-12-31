package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** Depois da chuva: as copas continuam pingando e, de dia, abre um arco-íris. */
public final class VerdenRainEffects {
    private static final int AFTER_TICKS = 1800;
    private static final int[] COLOURS = {0xF0524A, 0xF59A3C, 0xF7DF4E, 0x62D468, 0x4AA8F0, 0x5A66DC, 0x9A5AD0};

    private static ClientWorld lastWorld;
    private static boolean wasRaining;
    private static int after;

    private VerdenRainEffects() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenRainEffects::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> lastWorld = null);
    }

    private static void tick(MinecraftClient client) {
        if (AmbienceSettings.off()) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        boolean raining = world.isRaining();
        if (world != lastWorld) { // entrar num mundo não conta como fim de chuva
            lastWorld = world;
            wasRaining = raining;
            after = 0;
        }
        if (wasRaining && !raining) after = AFTER_TICKS;
        wasRaining = raining;
        if (after > 0) after--;
        if (raining || after > 0) drip(world, client.player.getBlockPos());
        if (after > 0 && !raining && world.getTime() % 10 == 0 && WindPolicy.day(world.getTimeOfDay())
                && world.isSkyVisible(client.player.getBlockPos().up(2))) {
            rainbow(world, client);
        }
    }

    private static void drip(ClientWorld world, BlockPos centre) {
        Random random = world.getRandom();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < 60; i++) {
            pos.set(centre.getX() + random.nextInt(25) - 12, centre.getY() + random.nextInt(12) - 1,
                    centre.getZ() + random.nextInt(25) - 12);
            if (!world.getBlockState(pos).isIn(BlockTags.LEAVES) || !world.getBlockState(pos.down()).isAir()) continue;
            world.addParticle(ParticleTypes.FALLING_WATER, pos.getX() + random.nextDouble(), pos.getY() - 0.05,
                    pos.getZ() + random.nextDouble(), 0, 0, 0);
        }
    }

    /** O arco fica no lado oposto ao sol, como o de verdade. */
    private static void rainbow(ClientWorld world, MinecraftClient client) {
        Random random = world.getRandom();
        // O sol nasce a leste (+x) e se põe a oeste.
        double side = Math.floorMod(world.getTimeOfDay(), 24000L) < 6000L ? -1 : 1;
        double x = client.player.getX() + side * 70;
        double baseY = client.player.getY() - 6;
        double z = client.player.getZ();
        for (int band = 0; band < COLOURS.length; band++) {
            double radius = 52 - band * 1.6;
            for (int i = 0; i < 6; i++) {
                double angle = random.nextDouble() * Math.PI;
                // A cor viaja nos três valores de velocidade, que este tipo não usa para mover.
                world.addImportantParticle(VerdenParticles.RAINBOW, true, x, baseY + Math.sin(angle) * radius,
                        z + Math.cos(angle) * radius, ((COLOURS[band] >> 16) & 255) / 255.0,
                        ((COLOURS[band] >> 8) & 255) / 255.0, (COLOURS[band] & 255) / 255.0);
            }
        }
    }
}
