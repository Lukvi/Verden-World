package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.core.WindPolicy;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Só no cliente: não pesa no servidor e respeita a opção de partículas do jogo. */
public final class VerdenWindEffects {
    private VerdenWindEffects() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenWindEffects::tick);
    }

    private static void tick(MinecraftClient client) {
        if (client.world != null && !AmbienceSettings.runs(client.world.getTime())) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getRegistryKey() != World.OVERWORLD
                || world.getTime() % 2 != 0 || !world.isSkyVisible(client.player.getBlockPos().up(2))) return;
        Random random = world.getRandom();
        BlockPos centre = client.player.getBlockPos();
        for (int i = 0; i < 6; i++) {
            fallingLeaf(world, centre.add(random.nextInt(33) - 16, 0, random.nextInt(33) - 16), random);
        }
        if (world.isRaining()) return;
        int x = centre.getX() + random.nextInt(29) - 14, z = centre.getZ() + random.nextInt(29) - 14;
        BlockPos top = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z), z);
        if (Math.abs(top.getY() - centre.getY()) > 10) return;
        BlockState ground = world.getBlockState(top.down());
        if (WindPolicy.dawn(world.getTimeOfDay()) && random.nextInt(3) == 0) {
            world.addParticle(VerdenParticles.MIST, x + 0.5, top.getY() + 0.5, z + 0.5, 0, 0, 0);
        } else if (WindPolicy.day(world.getTimeOfDay()) && ground.isOf(Blocks.GRASS_BLOCK) && random.nextInt(5) == 0) {
            world.addParticle(VerdenParticles.SEED, x + random.nextDouble(), top.getY() + 0.3 + random.nextDouble(),
                    z + random.nextDouble(), 0, 0, 0);
        }
    }

    /** Procura uma copa na coluna e solta a folha logo abaixo dela. */
    private static void fallingLeaf(ClientWorld world, BlockPos column, Random random) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dy = 12; dy >= 2; dy--) {
            BlockState state = world.getBlockState(pos.set(column.getX(), column.getY() + dy, column.getZ()));
            if (!state.isIn(BlockTags.LEAVES) || state.isOf(Blocks.CHERRY_LEAVES)) continue;
            if (!world.getBlockState(pos.down()).isAir() || random.nextInt(4) != 0) continue;
            boolean golden = state.isOf(Blocks.BIRCH_LEAVES) || state.isOf(Blocks.ACACIA_LEAVES);
            world.addParticle(golden ? VerdenParticles.GOLDEN_LEAF : VerdenParticles.GREEN_LEAF,
                    column.getX() + random.nextDouble(), column.getY() + dy - 0.1,
                    column.getZ() + random.nextDouble(), 0, 0, 0);
            return;
        }
    }
}
