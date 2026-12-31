package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.NightSkyPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** Estrelas cadentes em noites limpas e aurora sobre o Norte. */
public final class VerdenNightSky {
    private static int starTicks;
    private static double starX, starY, starZ, stepX, stepZ;

    private VerdenNightSky() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenNightSky::tick);
    }

    private static void tick(MinecraftClient client) {
        if (AmbienceSettings.off()) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getRegistryKey() != World.OVERWORLD
                || world.isRaining() || !NightSkyPolicy.night(world.getTimeOfDay())
                || !world.isSkyVisible(client.player.getBlockPos().up(2))) {
            starTicks = 0;
            return;
        }
        Random random = world.getRandom();
        double px = client.player.getX(), py = client.player.getY(), pz = client.player.getZ();
        // Em média, uma estrela cadente a cada 30 segundos.
        if (starTicks == 0 && random.nextInt(600) == 0) {
            double angle = random.nextDouble() * Math.PI * 2;
            starX = px + Math.cos(angle) * 55;
            starZ = pz + Math.sin(angle) * 55;
            starY = py + 38 + random.nextInt(14);
            stepX = -Math.sin(angle) * 2.2;
            stepZ = Math.cos(angle) * 2.2;
            starTicks = 18;
        }
        if (starTicks > 0) {
            starTicks--;
            for (int i = 0; i < 3; i++) {
                double back = i / 3.0;
                world.addImportantParticle(VerdenParticles.SHOOTING_STAR, true, starX - stepX * back,
                        starY + 0.5 * back, starZ - stepZ * back, stepX * 0.12, -0.06, stepZ * 0.12);
            }
            starX += stepX;
            starY -= 0.5;
            starZ += stepZ;
        }
        float strength = NightSkyPolicy.auroraStrength(world.getTimeOfDay());
        if (world.getTime() % 4 == 0 && random.nextFloat() < strength && nearNorth(px, pz)) {
            double x = px + random.nextInt(121) - 60;
            // Faixa ondulada ao norte (z negativo) do jogador.
            double z = pz - 58 + Math.sin(x / 19.0 + world.getTime() / 400.0) * 11;
            world.addImportantParticle(VerdenParticles.AURORA, true, x, py + 30 + random.nextInt(6), z, 0, 0, 0);
        }
    }

    private static boolean nearNorth(double x, double z) {
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (NightSkyPolicy.northern(location.id)
                    && Math.hypot(x - location.x, z - location.z) < NightSkyPolicy.NORTH_RANGE) return true;
        }
        return false;
    }
}
