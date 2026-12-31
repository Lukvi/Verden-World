package io.github.lukvi.verdenworld.client;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/** Poeira, areia ou neve levantadas por quem corre ou cai. Vale para jogadores, montarias e criaturas. */
public final class VerdenFootDust {
    /** Altura do topo de uma queda em andamento, por entidade. */
    private static final Map<Integer, Double> PEAK = new HashMap<>();

    private VerdenFootDust() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(VerdenFootDust::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PEAK.clear());
    }

    private static void tick(MinecraftClient client) {
        if (client.world != null && !AmbienceSettings.runs(client.world.getTime())) return; // /efeitos
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused()) return;
        if (world.getTime() % 200 == 0) PEAK.keySet().removeIf(id -> world.getEntityById(id) == null);
        for (Entity entity : world.getEntities()) {
            // Criaturas minúsculas não levantam poeira.
            if (!(entity instanceof LivingEntity living) || living.getWidth() < 0.5F || living.isInvisible()
                    || living.isSneaking() || living.isTouchingWater()
                    || living.squaredDistanceTo(client.player) > 32 * 32) continue;
            if (!living.isOnGround()) {
                PEAK.merge(living.getId(), living.getY(), Math::max);
                continue;
            }
            Double peak = PEAK.remove(living.getId());
            double moveX = living.getX() - living.prevX, moveZ = living.getZ() - living.prevZ;
            boolean running = moveX * moveX + moveZ * moveZ > 0.05 && world.getTime() % 2 == 0;
            boolean landed = peak != null && peak - living.getY() > 1.6;
            if (!running && !landed) continue;
            puff(world, living, landed);
        }
    }

    private static void puff(ClientWorld world, LivingEntity living, boolean landed) {
        BlockPos below = BlockPos.ofFloored(living.getX(), living.getY() - 0.2, living.getZ());
        BlockState ground = world.getBlockState(below);
        boolean snow = ground.isIn(BlockTags.SNOW);
        boolean loose = snow || ground.isIn(BlockTags.SAND) || ground.isIn(BlockTags.DIRT)
                || ground.isOf(Blocks.GRAVEL) || ground.isOf(Blocks.DIRT_PATH);
        if (!loose) return;
        Random random = world.getRandom();
        int amount = landed ? 18 : 2;
        double reach = living.getWidth() * (landed ? 1.2 : 0.5);
        for (int i = 0; i < amount; i++) {
            double x = living.getX() + (random.nextDouble() - 0.5) * 2 * reach;
            double z = living.getZ() + (random.nextDouble() - 0.5) * 2 * reach;
            world.addParticle(new BlockStateParticleEffect(ParticleTypes.BLOCK, ground),
                    x, living.getY() + 0.1, z, 0, 0.1, 0);
            if (landed || random.nextInt(3) == 0) {
                world.addParticle(snow ? ParticleTypes.SNOWFLAKE : ParticleTypes.POOF,
                        x, living.getY() + 0.1, z, (x - living.getX()) * 0.05, 0.02, (z - living.getZ()) * 0.05);
            }
        }
    }
}
