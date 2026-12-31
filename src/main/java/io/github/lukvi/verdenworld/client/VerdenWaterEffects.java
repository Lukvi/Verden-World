package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/** Procura água por perto em poucos pontos por tick; tudo só no cliente. */
public final class VerdenWaterEffects {
    private VerdenWaterEffects() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenWaterEffects::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.world != null && !AmbienceSettings.runs(client.world.getTime())) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getRegistryKey() != World.OVERWORLD) {
            return;
        }
        Random random = world.getRandom();
        BlockPos centre = client.player.getBlockPos();
        boolean sunny = WindPolicy.day(world.getTimeOfDay()) && !world.isRaining();
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int i = 0; i < 220; i++) {
            pos.set(centre.getX() + random.nextInt(41) - 20, centre.getY() + random.nextInt(21) - 12,
                    centre.getZ() + random.nextInt(41) - 20);
            FluidState water = world.getFluidState(pos);
            if (!water.isIn(FluidTags.WATER)) continue;
            double x = pos.getX() + random.nextDouble(), z = pos.getZ() + random.nextDouble();
            // Água caindo: desce a coluna até o pé, onde a espuma salta.
            if (!water.isStill() && world.getFluidState(pos.up()).isIn(FluidTags.WATER)) {
                BlockPos.Mutable foot = pos.mutableCopy();
                for (int down = 0; down < 24; down++) {
                    FluidState below = world.getFluidState(foot.down());
                    if (!below.isIn(FluidTags.WATER) || below.isStill()) break;
                    foot.move(0, -1, 0);
                }
                for (int k = 0; k < 5; k++) {
                    world.addParticle(VerdenParticles.FOAM, foot.getX() + random.nextDouble(), foot.getY() + 0.3,
                            foot.getZ() + random.nextDouble(), 0, 0, 0);
                }
                continue;
            }
            if (!water.isStill() || !world.getBlockState(pos.up()).isAir() || !world.isSkyVisible(pos.up())) continue;
            double surface = pos.getY() + water.getHeight() + 0.03;
            // Libélulas: raras, só com sol.
            if (sunny && random.nextInt(140) == 0) {
                world.addParticle(random.nextBoolean() ? VerdenParticles.BLUE_DRAGONFLY : VerdenParticles.RED_DRAGONFLY,
                        x, surface + 0.5 + random.nextDouble(), z, 0, 0, 0);
            }
            if (sunny && random.nextInt(3) == 0) {
                world.addParticle(VerdenParticles.GLINT, x, surface, z, 0, 0, 0);
            } else if (random.nextInt(60) == 0 && nearLeaves(world, pos)) {
                world.addParticle(VerdenParticles.FLOATING_LEAF, x, surface, z, 0, 0, 0);
            }
        }
    }

    private static boolean nearLeaves(ClientWorld world, BlockPos water) {
        for (BlockPos pos : BlockPos.iterate(water.add(-3, 1, -3), water.add(3, 6, 3))) {
            if (world.getBlockState(pos).isIn(BlockTags.LEAVES)) return true;
        }
        return false;
    }
}
