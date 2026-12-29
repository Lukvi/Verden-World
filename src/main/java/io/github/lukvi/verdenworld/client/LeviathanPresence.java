package io.github.lukvi.verdenworld.client;

import io.github.lukvi.verdenworld.entity.VerdenLeviathanEntity;
import io.github.lukvi.verdenworld.particle.VerdenParticles;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/**
 * O leviatã se anuncia: rugido na primeira vez em que chega perto, bolhas pelo corpo, esteira na
 * superfície e uma explosão de água quando emerge. Os livros falam do rugido e das ondas fortes.
 */
public final class LeviathanPresence {
    private static final Set<Integer> ANNOUNCED = new HashSet<>();
    private static final Map<Integer, Boolean> NEAR_SURFACE = new HashMap<>();
    private static ClientWorld lastWorld;

    private LeviathanPresence() { }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(LeviathanPresence::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> forget());
    }

    private static void forget() {
        ANNOUNCED.clear();
        NEAR_SURFACE.clear();
        lastWorld = null;
    }

    private static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.player == null || client.isPaused() || world.getTime() % 2 != 0) return;
        if (world != lastWorld) {
            forget();
            lastWorld = world;
        }
        for (Entity entity : world.getEntities()) {
            if (!(entity instanceof VerdenLeviathanEntity leviathan) || !leviathan.isAlive()
                    || leviathan.squaredDistanceTo(client.player) > 96 * 96) continue;
            emit(world, leviathan, leviathan.squaredDistanceTo(client.player) < 48 * 48);
        }
    }

    private static void emit(ClientWorld world, VerdenLeviathanEntity leviathan, boolean close) {
        Random random = world.getRandom();
        double x = leviathan.getX(), y = leviathan.getY(), z = leviathan.getZ();
        if (close && ANNOUNCED.add(leviathan.getId())) {
            world.playSound(x, y, z, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 3.0F, 0.55F, false);
        }
        if (leviathan.isTouchingWater()) {
            for (int i = 0; i < 3; i++) {
                world.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, x + random.nextGaussian(),
                        y + random.nextDouble() * 1.5, z + random.nextGaussian(), 0, 0.05, 0);
            }
        }
        // Superfície da água até 10 blocos acima do corpo.
        BlockPos.Mutable pos = leviathan.getBlockPos().mutableCopy();
        int depth = 0;
        while (depth < 10 && world.getFluidState(pos).isIn(FluidTags.WATER)) {
            pos.move(0, 1, 0);
            depth++;
        }
        if (depth == 10 || !world.getBlockState(pos).isAir()) return;
        double surface = pos.getY() + 0.05;
        boolean near = depth <= 2;
        boolean was = NEAR_SURFACE.getOrDefault(leviathan.getId(), near);
        NEAR_SURFACE.put(leviathan.getId(), near);
        if (near && !was) { // emergiu
            for (int i = 0; i < 60; i++) {
                double angle = random.nextDouble() * Math.PI * 2, radius = 1 + random.nextDouble() * 2.5;
                world.addParticle(VerdenParticles.FOAM, x + Math.cos(angle) * radius, surface,
                        z + Math.sin(angle) * radius, 0, 0, 0);
                world.addParticle(ParticleTypes.SPLASH, x + random.nextGaussian() * 2, surface + 0.3,
                        z + random.nextGaussian() * 2, 0, 0.3, 0);
            }
            world.playSound(x, surface, z, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED,
                    SoundCategory.HOSTILE, 2.0F, 0.6F, false);
        }
        double moveX = x - leviathan.prevX, moveZ = z - leviathan.prevZ;
        if (depth <= 6 && moveX * moveX + moveZ * moveZ > 0.0009) { // esteira em V
            double length = Math.sqrt(moveX * moveX + moveZ * moveZ);
            double sideX = -moveZ / length, sideZ = moveX / length;
            for (int side = -1; side <= 1; side += 2) {
                double spread = 1 + random.nextDouble() * 2;
                world.addParticle(VerdenParticles.FOAM, x + sideX * side * spread - moveX / length * spread,
                        surface, z + sideZ * side * spread - moveZ / length * spread, 0, 0, 0);
            }
        }
    }
}
