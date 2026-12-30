package io.github.lukvi.verdenworld.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import org.joml.Vector3f;

/** Vaga-lumes e névoa rasteira em Verlaaf, só em volta do jogador. */
final class NatureAmbience {
    private static final Identifier VERLAAF = Identifier.of("verden_world", "floresta_verlaaf");
    private static final DustParticleEffect MIST = new DustParticleEffect(new Vector3f(0.75F, 0.68F, 0.86F), 3.5F);

    static void register() { ClientTickEvents.END_CLIENT_TICK.register(NatureAmbience::tick); }

    private static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null || client.isPaused()) return;
        if (!client.world.getBiome(client.player.getBlockPos()).matchesId(VERLAAF)) return;
        var random = client.world.random;
        for (int i = 0; i < 3; i++) {
            double x = client.player.getX() + random.nextDouble() * 32 - 16;
            double z = client.player.getZ() + random.nextDouble() * 32 - 16;
            // O chão sob as copas, não o topo das árvores.
            int ground = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            if (Math.abs(ground - client.player.getY()) > 12) continue;
            if (!client.world.getBlockState(BlockPos.ofFloored(x, ground, z)).isAir()) continue;
            if (i == 0 && random.nextInt(3) == 0)
                client.world.addParticle(ParticleTypes.WAX_ON, x, ground + 0.8 + random.nextDouble() * 2.5, z, 0, 0.01, 0);
            else if (i > 0)
                client.world.addParticle(MIST, x, ground + 0.15 + random.nextDouble() * 0.5, z, 0, 0, 0);
        }
    }
}
