package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.MoonStagContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.MoonStagEntity;
import io.github.lukvi.verdenworld.world.LakeShore;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * À noite, perto dos Campos Sussurrantes, da Interseção ou do Lago Ged, o Cervo de Luar aparece.
 * Quem se aproxima o vê saltar adiante; depois de quatro vezes ele se desfaz em luz e deixa um presente.
 */
public final class MoonStagService {
    private MoonStagService() { }

    private static final int HOPS = 4;

    private static final class Chase {
        UUID stag;
        int hops;
        long moved, seen;
        double heading, x, z;
    }

    private static final Map<UUID, Chase> CHASES = new HashMap<>();
    private static final Map<UUID, Long> REST = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(MoonStagService::tick);
    }

    private static int[][] places() {
        var terrain = VerdenWorldMod.terrain();
        java.util.List<int[]> out = new java.util.ArrayList<>();
        Location fields = terrain.byId.get("campos_sussurrantes");
        if (fields != null) out.add(new int[]{fields.x, fields.z});
        Location lakes = terrain.byId.get("intersecao_rios");
        if (lakes != null) out.add(new int[]{lakes.x, lakes.z});
        int[] dock = LakeShore.dock(terrain);
        if (dock != null) out.add(dock);
        return out.toArray(new int[0][]);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 10L != 6L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        long now = world.getTime();
        for (ServerPlayerEntity player : world.getPlayers()) {
            Chase chase = CHASES.get(player.getUuid());
            if (chase == null) {
                if (world.isNight() && !player.isSpectator() && now >= REST.getOrDefault(player.getUuid(), 0L))
                    appear(world, player, now);
                continue;
            }
            if (!(world.getEntity(chase.stag) instanceof MoonStagEntity stag) || !world.isNight()
                    || now - chase.seen > 2400 || stag.squaredDistanceTo(player) > 96 * 96) {
                end(world, player, chase, now, 1200);
                continue;
            }
            // Se o caminho travar, ele reaparece adiante num clarão.
            if (chase.hops > 0 && now - chase.moved > 120 && Math.hypot(stag.getX() - chase.x, stag.getZ() - chase.z) > 4) {
                burst(world, stag.getX(), stag.getY() + 1, stag.getZ(), 20);
                stag.getNavigation().stop();
                stag.refreshPositionAndAngles(chase.x, top(world, chase.x, chase.z), chase.z, stag.getYaw(), 0);
            }
            world.spawnParticles(player, ParticleTypes.END_ROD, true, stag.getX(), stag.getY() + 3.2, stag.getZ(),
                    3, 0.2, 1.2, 0.2, 0.01);
            if (stag.squaredDistanceTo(player) > 9 * 9 || now - chase.moved < 40) continue;
            if (chase.hops >= HOPS) {
                reward(world, player, stag);
                end(world, player, chase, now, 24000);
            } else hop(world, player, stag, chase, now);
        }
    }

    private static void appear(ServerWorld world, ServerPlayerEntity player, long now) {
        for (int[] place : places()) {
            if (Math.hypot(player.getX() - place[0], player.getZ() - place[1]) > 90) continue;
            var random = world.getRandom();
            for (int tries = 0; tries < 12; tries++) {
                double a = random.nextDouble() * Math.PI * 2;
                double x = player.getX() + Math.cos(a) * 20, z = player.getZ() + Math.sin(a) * 20;
                if (!dry(world, x, z)) continue;
                MoonStagEntity stag = MoonStagContent.MOON_STAG.create(world);
                if (stag == null) return;
                // UUID par: o modelo compartilhado com o cervo desenha a galhada.
                stag.setUuid(new UUID(random.nextLong(), random.nextLong() & ~1L));
                stag.refreshPositionAndAngles(x, top(world, x, z), z, random.nextFloat() * 360, 0);
                if (!world.spawnEntity(stag)) return;
                Chase chase = new Chase();
                chase.stag = stag.getUuid();
                chase.heading = a;
                chase.x = x;
                chase.z = z;
                chase.moved = chase.seen = now;
                CHASES.put(player.getUuid(), chase);
                burst(world, x, stag.getY() + 1, z, 40);
                world.playSound(null, stag.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                        SoundCategory.AMBIENT, 3.0F, 0.6F);
                player.sendMessage(Text.translatable("message.verden_world.cervo.surge")
                        .formatted(Formatting.ITALIC, Formatting.AQUA), true);
                return;
            }
            return;
        }
    }

    private static void hop(ServerWorld world, ServerPlayerEntity player, MoonStagEntity stag, Chase chase, long now) {
        var random = world.getRandom();
        double away = Math.atan2(stag.getZ() - player.getZ(), stag.getX() - player.getX());
        for (int tries = 0; tries < 12; tries++) {
            double a = away + (random.nextDouble() - 0.5) * (0.8 + tries * 0.3);
            double x = stag.getX() + Math.cos(a) * 20, z = stag.getZ() + Math.sin(a) * 20;
            if (!dry(world, x, z)) continue;
            chase.x = x;
            chase.z = z;
            chase.hops++;
            chase.moved = chase.seen = now;
            stag.getNavigation().startMovingTo(x, top(world, x, z), z, 1.5);
            world.playSound(null, stag.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.AMBIENT, 2.0F, 0.8F + chase.hops * 0.2F);
            return;
        }
    }

    private static boolean dry(ServerWorld world, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        if (!world.getChunkManager().isChunkLoaded(bx >> 4, bz >> 4)) return false;
        return world.getFluidState(new BlockPos(bx, top(world, x, z) - 1, bz)).isEmpty();
    }

    private static int top(ServerWorld world, double x, double z) {
        return world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
    }

    private static void burst(ServerWorld world, double x, double y, double z, int count) {
        world.spawnParticles(ParticleTypes.END_ROD, x, y, z, count, 0.5, 0.9, 0.5, 0.06);
    }

    private static void reward(ServerWorld world, ServerPlayerEntity player, MoonStagEntity stag) {
        burst(world, stag.getX(), stag.getY() + 1, stag.getZ(), 160);
        world.playSound(null, stag.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0F, 1.2F);
        // No lugar onde ele some nasce uma flor sussurrante.
        BlockPos at = stag.getBlockPos();
        var flower = Registries.BLOCK.get(VerdenWorldMod.id("flor_sussurrante")).getDefaultState();
        if (world.getBlockState(at).isAir() && flower.canPlaceAt(world, at) && !flower.isOf(Blocks.AIR))
            world.setBlockState(at, flower);
        ItemStack gift = new ItemStack(player.getInventory().count(MoonStagContent.MOON_ANTLER) > 0
                ? VerdenWorldMod.MONTER : MoonStagContent.MOON_ANTLER);
        if (gift.isOf(VerdenWorldMod.MONTER)) gift.setCount(12);
        if (!player.getInventory().insertStack(gift)) player.dropItem(gift, false);
        player.sendMessage(Text.translatable("message.verden_world.cervo.presente")
                .formatted(Formatting.ITALIC, Formatting.AQUA), false);
    }

    private static void end(ServerWorld world, ServerPlayerEntity player, Chase chase, long now, long rest) {
        var stag = world.getEntity(chase.stag);
        if (stag != null) {
            burst(world, stag.getX(), stag.getY() + 1, stag.getZ(), 30);
            stag.discard();
        }
        CHASES.remove(player.getUuid());
        REST.put(player.getUuid(), now + rest);
    }
}
