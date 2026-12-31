package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.LanternFestival;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Enche o céu da capital durante a Noite das lanternas. */
public final class VerdenLanternSky {
    private static boolean announced;

    private VerdenLanternSky() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenLanternSky::tick);
    }

    private static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || AmbienceSettings.off()
                || world.getRegistryKey() != World.OVERWORLD || world.getTime() % 3 != 0 || world.isRaining()) {
            return;
        }
        for (Location city : VerdenWorldMod.terrain().locations) {
            if (!city.isCapital()) continue;
            double px = client.player.getX(), pz = client.player.getZ();
            if (Math.hypot(px - city.x, pz - city.z) > 300 || !LanternFestival.active(city.id, world.getTimeOfDay())) {
                continue;
            }
            Random random = world.getRandom();
            if (!announced) {
                announced = true;
                client.player.sendMessage(Text.literal("É a Noite das lanternas em " + city.name + "."), true);
                world.playSound(px, client.player.getY(), pz, SoundEvents.BLOCK_BELL_RESONATE,
                        SoundCategory.AMBIENT, 1.0F, 1.0F, false);
            }
            // Metade sai do coração da cidade; metade, das ruas à volta de quem assiste.
            boolean near = random.nextBoolean();
            int x = (int) (near ? px : city.x) + random.nextInt(91) - 45;
            int z = (int) (near ? pz : city.z) + random.nextInt(91) - 45;
            int ground = world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)
                    ? world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z) : (int) client.player.getY();
            world.addImportantParticle(VerdenParticles.LANTERN, true, x + random.nextDouble(), ground + 1.5,
                    z + random.nextDouble(), 0, 0, 0);
            return;
        }
        announced = false;
    }
}
