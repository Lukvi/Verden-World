package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.CampfireBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/** Sorteia poucos pontos por tick à procura de luzes e fogueiras por perto. */
public final class VerdenNightLights {
    private VerdenNightLights() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenNightLights::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.world != null && !AmbienceSettings.runs(client.world.getTime())) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        long time = Math.floorMod(world.getTimeOfDay(), 24000L);
        boolean night = time >= 13000L && time < 23000L;
        Random random = world.getRandom();
        BlockPos centre = client.player.getBlockPos();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < 180; i++) {
            pos.set(centre.getX() + random.nextInt(29) - 14, centre.getY() + random.nextInt(13) - 4,
                    centre.getZ() + random.nextInt(29) - 14);
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof CampfireBlock && state.get(CampfireBlock.LIT)) {
                for (int k = 0; k < 6; k++) {
                    world.addParticle(VerdenParticles.EMBER, pos.getX() + 0.25 + random.nextDouble() * 0.5,
                            pos.getY() + 0.5, pos.getZ() + 0.25 + random.nextDouble() * 0.5, 0, 0, 0);
                }
            } else if (night && !world.isRaining() && state.getLuminance() >= 12 && state.getFluidState().isEmpty()
                    && !state.isOpaqueFullCube(world, pos) && world.getLightLevel(LightType.SKY, pos) >= 8
                    && random.nextInt(3) == 0) {
                world.addParticle(VerdenParticles.MOTH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                        0, 0, 0);
            }
        }
    }
}
