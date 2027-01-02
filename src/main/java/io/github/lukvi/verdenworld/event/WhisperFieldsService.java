package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.WhisperFields;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** À noite os Campos Sussurrantes respiram: luzes sobem da espiral, os sinos tocam e algo fala baixo. */
public final class WhisperFieldsService {
    private WhisperFieldsService() { }

    private static final int WHISPERS = 8;

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WhisperFieldsService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 5L != 2L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Location at = VerdenWorldMod.terrain().byId.get("campos_sussurrantes");
        if (at == null) return;
        var random = world.getRandom();
        lakeFireflies(world);
        for (var player : world.getPlayers()) {
            double dx = player.getX() - at.x, dz = player.getZ() - at.z, far = Math.sqrt(dx * dx + dz * dz);
            if (far > 120) continue;
            boolean night = world.isNight();
            // Luzes só sobre o braço que brilha, para desenhar a espiral no ar.
            for (int i = 0, made = 0; i < 40 && made < (night ? 10 : 2); i++) {
                int x = random.nextInt(2 * WhisperFields.SPIRAL) - WhisperFields.SPIRAL;
                int z = random.nextInt(2 * WhisperFields.SPIRAL) - WhisperFields.SPIRAL;
                if (x * x + z * z > WhisperFields.SPIRAL * WhisperFields.SPIRAL
                        || WhisperFields.band(x, z) != WhisperFields.Band.GLOW
                        || !world.getChunkManager().isChunkLoaded((at.x + x) >> 4, (at.z + z) >> 4)) continue;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, at.x + x, at.z + z);
                world.spawnParticles(player, night ? VerdenParticles.FIREFLY : ParticleTypes.WHITE_ASH, false,
                        at.x + x + 0.5, y + 0.8 + random.nextDouble() * 2.5, at.z + z + 0.5, 1, 0.4, 0.5, 0.4, 0.01);
                made++;
            }
            if (night && far < 28 && world.getTime() % 300L == 2L) {
                world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        SoundCategory.AMBIENT, 1.4F, 0.6F + random.nextFloat() * 0.5F);
                player.sendMessage(Text.translatable("message.verden_world.sussurro." + random.nextInt(WHISPERS))
                        .formatted(Formatting.ITALIC, Formatting.AQUA), true);
            }
        }
    }
    /** Vaga-lumes sobre o trapiche e a margem do Lago Ged. */
    private static void lakeFireflies(ServerWorld world) {
        if (!world.isNight()) return;
        int[] dock = io.github.lukvi.verdenworld.world.LakeShore.dock(VerdenWorldMod.terrain());
        if (dock == null) return;
        var random = world.getRandom();
        for (var player : world.getPlayers()) {
            if (Math.hypot(player.getX() - dock[0], player.getZ() - dock[1]) > 80) continue;
            for (int i = 0; i < 4; i++)
                world.spawnParticles(player, VerdenParticles.FIREFLY, false, dock[0] + random.nextGaussian() * 16,
                        world.getSeaLevel() + 12 + random.nextDouble() * 3, dock[1] + random.nextGaussian() * 16,
                        1, 0.3, 0.3, 0.3, 0.01);
        }
    }
}
