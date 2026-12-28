package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.LifeContent;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.WildLife;
import io.github.lukvi.verdenworld.entity.VerdenCritterEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** Povoa o céu e os campos em volta dos jogadores, sempre em pequena quantidade. */
public final class WildLifeService {
    private WildLifeService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WildLifeService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 60 != 0 || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        Random random = world.getRandom();
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || !world.isSkyVisible(player.getBlockPos().up())) continue;
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = 14 + random.nextDouble() * 18;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
            // A vida de Flerin é cuidada por um serviço próprio.
            Location flerin = VerdenWorldMod.terrain().byId.get("flerin");
            if (flerin != null && Math.hypot(x - flerin.x, z - flerin.z) < 350) continue;
            BlockPos spot = new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z), z);
            if (Math.abs(spot.getY() - player.getBlockY()) > 16) continue;
            BlockState ground = world.getBlockState(spot.down());
            WildLife.Kind kind;
            boolean night = WildLife.active(WildLife.Kind.FROG, world.getTimeOfDay(), world.isRaining());
            if (world.getFluidState(spot.down()).isIn(FluidTags.WATER)) {
                boolean deep = world.getFluidState(spot.down(2)).isIn(FluidTags.WATER);
                kind = deep && (random.nextInt(3) != 0 || night) ? WildLife.Kind.FISH : WildLife.Kind.GULL;
            } else if (night && nearWater(world, spot)) {
                kind = WildLife.Kind.FROG;
            } else if (ground.isOf(Blocks.GRASS_BLOCK) || world.getBlockState(spot).isIn(BlockTags.FLOWERS)) {
                kind = random.nextBoolean() ? WildLife.Kind.BUTTERFLY : WildLife.Kind.SONGBIRD;
            } else {
                kind = WildLife.Kind.SONGBIRD; // ruas, telhados e copas
            }
            if (!WildLife.active(kind, world.getTimeOfDay(), world.isRaining())) continue;
            int present = world.getEntitiesByType(LifeContent.CRITTER, player.getBoundingBox().expand(64),
                    critter -> critter.variant().kind == kind).size();
            int room = WildLife.cap(kind) - present;
            if (room <= 0) continue;
            WildLife.Variant variant = choose(kind, x, z, random);
            int flock = Math.min(room, kind == WildLife.Kind.SONGBIRD ? 3 : 2);
            for (int i = 0; i < flock; i++) {
                VerdenCritterEntity critter = LifeContent.CRITTER.create(world);
                if (critter == null) break;
                double height = switch (kind) {
                    case GULL -> 10;
                    case SONGBIRD -> 4;
                    case BUTTERFLY -> 1;
                    case FROG -> 0.1;
                    case FISH -> -1.6; // dentro da água
                };
                critter.refreshPositionAndAngles(x + random.nextDouble() * 2, spot.getY() + height,
                        z + random.nextDouble() * 2, random.nextFloat() * 360F, 0F);
                if (!world.isSpaceEmpty(critter)) continue;
                critter.setUp(variant, kind == WildLife.Kind.FISH ? spot.down(2) : spot);
                world.spawnEntity(critter);
            }
        }
    }

    private static boolean nearWater(ServerWorld world, BlockPos spot) {
        for (BlockPos pos : BlockPos.iterate(spot.add(-4, -2, -4), spot.add(4, 0, 4))) {
            if (world.getFluidState(pos).isIn(FluidTags.WATER)) return true;
        }
        return false;
    }

    private static WildLife.Variant choose(WildLife.Kind kind, int x, int z, Random random) {
        return switch (kind) {
            case GULL -> WildLife.Variant.GAIVOTA;
            case SONGBIRD -> WildLife.Variant.byIndex(random.nextInt(3));
            case FROG -> WildLife.Variant.byIndex(WildLife.Variant.SAPO_VERDE.ordinal() + random.nextInt(3));
            case FISH -> WildLife.Variant.byIndex(WildLife.Variant.PEIXE_DOURADO.ordinal() + random.nextInt(3));
            case BUTTERFLY -> {
                // Perto de Montainezz, a borboleta cor de ipê.
                Location montainezz = VerdenWorldMod.terrain().byId.get("montainezz");
                if (montainezz != null && Math.hypot(x - montainezz.x, z - montainezz.z) < 500)
                    yield WildLife.Variant.BORBOLETA_IPE;
                yield random.nextBoolean() ? WildLife.Variant.BORBOLETA_DOURADA : WildLife.Variant.BORBOLETA_AZUL;
            }
        };
    }
}
