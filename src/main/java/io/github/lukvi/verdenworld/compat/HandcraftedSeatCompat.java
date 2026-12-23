package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Integração com as cadeiras do Handcrafted por sua interface SittableBlock e
 * entidade Seat oficiais. Não adiciona dependência de compilação ao mod.
 */
public final class HandcraftedSeatCompat {
    private static final String MOD_ID = "handcrafted";
    private static final String SEAT_ENTITY_NAME =
            "earth.terrarium.handcrafted.common.entities.Seat";
    private static final String SITTABLE_BLOCK_NAME =
            "earth.terrarium.handcrafted.common.blocks.base.SittableBlock";
    private static final double SEARCH_RADIUS_SQUARED = 6.25D;

    private static boolean resolutionAttempted;
    private static Class<?> seatEntityClass;
    private static Class<?> sittableBlockClass;
    private static Method seatFactory;
    private static Method removeSeatMethod;
    private static boolean resolutionWarningLogged;

    private HandcraftedSeatCompat() { }

    public static boolean isSeated(VerdenResidentEntity resident) {
        Entity vehicle = resident.getVehicle();
        resolveSeatApi();
        return vehicle != null && seatEntityClass != null && seatEntityClass.isInstance(vehicle);
    }

    public static boolean trySit(VerdenResidentEntity resident) {
        if (!(resident.getWorld() instanceof ServerWorld world)
                || !FabricLoader.getInstance().isModLoaded(MOD_ID)
                || resident.isLeashed()) return false;
        if (isSeated(resident)) return true;
        if (resident.hasVehicle()) return false;

        resolveSeatApi();
        if (seatFactory == null || removeSeatMethod == null
                || seatEntityClass == null || sittableBlockClass == null) return false;

        BlockPos origin = resident.getBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        Mutable cursor = new Mutable();
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -2; dz <= 2; dz++) {
                cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                BlockPos seatPos = cursor.toImmutable();
                if (!sittableBlockClass.isInstance(world.getBlockState(seatPos).getBlock())) continue;

                BlockPos above = seatPos.up();
                BlockPos aboveHead = above.up();
                if (!world.getBlockState(above).getCollisionShape(world, above).isEmpty()
                        || !world.getBlockState(aboveHead).getCollisionShape(world, aboveHead).isEmpty()) continue;
                double distance = resident.squaredDistanceTo(seatPos.getX() + 0.5,
                        seatPos.getY() + 0.35, seatPos.getZ() + 0.5);
                if (distance <= SEARCH_RADIUS_SQUARED) candidates.add(seatPos);
            }

        candidates.sort(Comparator.comparingDouble(pos -> resident.squaredDistanceTo(
                pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5)));
        for (BlockPos seatPos : candidates) {
            Box seatArea = new Box(seatPos).expand(0.5D, 0.5D, 0.5D);
            boolean occupied = !world.getOtherEntities(null, seatArea,
                    entity -> seatEntityClass.isInstance(entity) && entity.hasPassengers()).isEmpty();
            if (occupied) continue;

            try {
                // null permite que a própria entidade do Handcrafted controle a rotação.
                Entity seat = (Entity) seatFactory.invoke(null, world, seatPos, null);
                if (!world.spawnEntity(seat)) continue;
                if (resident.startRiding(seat, true)) return true;
                removeSeatMethod.invoke(seat);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
                warnResolution("não foi possível criar um assento do Handcrafted", exception);
                return false;
            }
        }
        return false;
    }

    public static void standUp(VerdenResidentEntity resident) {
        Entity seat = resident.getVehicle();
        resolveSeatApi();
        if (seat == null || seatEntityClass == null || !seatEntityClass.isInstance(seat)) return;
        // O Seat marca a remoção no removePassenger e limpa sua própria posição no próximo tick.
        resident.stopRiding();
    }

    private static void resolveSeatApi() {
        if (resolutionAttempted) return;
        resolutionAttempted = true;
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) return;

        try {
            seatEntityClass = Class.forName(SEAT_ENTITY_NAME);
            sittableBlockClass = Class.forName(SITTABLE_BLOCK_NAME);
            seatFactory = seatEntityClass.getMethod("of", World.class, BlockPos.class, Direction.class);
            removeSeatMethod = seatEntityClass.getMethod("removeSeat");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            warnResolution("API de assentos incompatível; moradores continuarão sem usar cadeiras Handcrafted",
                    exception);
            seatEntityClass = null;
            sittableBlockClass = null;
            seatFactory = null;
            removeSeatMethod = null;
        }
    }

    private static void warnResolution(String message, Throwable exception) {
        if (resolutionWarningLogged) return;
        resolutionWarningLogged = true;
        VerdenWorldMod.LOG.warn("{}: {}", message, exception.toString());
    }
}
