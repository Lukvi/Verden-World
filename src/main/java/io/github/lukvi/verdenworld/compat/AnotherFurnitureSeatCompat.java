package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.world.World;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Integração opcional com os assentos do Another Furniture sem depender de sua
 * API no classpath de compilação. Os nomes são remapeados pelo Fabric Loader;
 * os próprios blocos e a entidade de assento continuam sendo os do mod parceiro.
 */
public final class AnotherFurnitureSeatCompat {
    private static final String MOD_ID = "another_furniture";
    private static final String SEAT_ENTITY_NAME =
            "com.starfish_studios.another_furniture.entity.SeatEntity";
    private static final String SEAT_BLOCK_NAME =
            "com.starfish_studios.another_furniture.block.SeatBlock";
    private static final double SEARCH_RADIUS_SQUARED = 6.25D;

    private static boolean resolutionAttempted;
    private static Constructor<?> seatConstructor;
    private static Class<?> seatEntityClass;
    private static Class<?> seatBlockClass;
    private static Method isSittableMethod;
    private static Method isSeatBlockedMethod;
    private static boolean resolutionWarningLogged;

    private AnotherFurnitureSeatCompat() { }

    /** Mantém o residente sentado enquanto sua agenda ainda é doméstica/social. */
    public static boolean isSeated(VerdenResidentEntity resident) {
        Entity vehicle = resident.getVehicle();
        resolveSeatApi();
        return vehicle != null && seatEntityClass != null && seatEntityClass.isInstance(vehicle);
    }

    /**
     * Procura um assento livre do Another Furniture próximo do residente.
     * Usa o SeatEntity oficial do mod para respeitar altura, rotação e saída.
     */
    public static boolean trySit(VerdenResidentEntity resident) {
        if (!(resident.getWorld() instanceof ServerWorld world)
                || !FabricLoader.getInstance().isModLoaded(MOD_ID)
                || resident.isLeashed()) return false;
        if (isSeated(resident)) return true;
        if (resident.hasVehicle()) return false;

        resolveSeatApi();
        if (seatConstructor == null || seatBlockClass == null || seatEntityClass == null) return false;

        BlockPos origin = resident.getBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        Mutable cursor = new Mutable();
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -2; dz <= 2; dz++) {
                cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                BlockPos seatPos = cursor.toImmutable();
                BlockState state = world.getBlockState(seatPos);
                if (!seatBlockClass.isInstance(state.getBlock())
                        || !isSittable(state.getBlock(), state)
                        || isSeatBlocked(world, seatPos)) continue;
                double distance = resident.squaredDistanceTo(seatPos.getX() + 0.5,
                        seatPos.getY() + 0.35, seatPos.getZ() + 0.5);
                if (distance <= SEARCH_RADIUS_SQUARED) candidates.add(seatPos);
            }

        candidates.sort(Comparator.comparingDouble(pos -> resident.squaredDistanceTo(
                pos.getX() + 0.5, pos.getY() + 0.35, pos.getZ() + 0.5)));
        for (BlockPos seatPos : candidates) {
            Box seatArea = new Box(seatPos).expand(0.35D, 0.35D, 0.35D);
            boolean occupied = !world.getOtherEntities(null, seatArea,
                    entity -> seatEntityClass.isInstance(entity) && entity.hasPassengers()).isEmpty();
            if (occupied) continue;

            try {
                Entity seat = (Entity) seatConstructor.newInstance(world, seatPos);
                if (!world.spawnEntity(seat)) continue;
                if (resident.startRiding(seat, true)) return true;
                // Deixe o SeatEntity vazio executar o próprio tick de limpeza:
                // o mod parceiro também atualiza o estado analógico do assento.
                // Descartá-lo imediatamente pode pular essa atualização.
            } catch (InstantiationException | IllegalAccessException
                     | InvocationTargetException | RuntimeException | LinkageError exception) {
                warnResolution("não foi possível criar um assento do Another Furniture", exception);
                return false;
            }
        }
        return false;
    }

    /** Libera o assento quando o residente muda para trabalho, compras ou viagem. */
    public static void standUp(VerdenResidentEntity resident) {
        Entity seat = resident.getVehicle();
        resolveSeatApi();
        if (seat == null || seatEntityClass == null || !seatEntityClass.isInstance(seat)) return;
        resident.stopRiding();
        // O próprio SeatEntity descarta-se no próximo tick e atualiza o sinal
        // analógico do bloco. Não o remova aqui para não deixar comparadores presos.
    }

    private static void resolveSeatApi() {
        if (resolutionAttempted) return;
        resolutionAttempted = true;
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) return;

        try {
            // Classes próprias do mod parceiro mantêm seus nomes no remapeamento
            // Fabric. Os tipos Minecraft dos parâmetros usam as classes já
            // remapeadas do runtime, evitando depender do namespace "named".
            seatEntityClass = Class.forName(SEAT_ENTITY_NAME);
            seatBlockClass = Class.forName(SEAT_BLOCK_NAME);
            seatConstructor = seatEntityClass.getConstructor(World.class, BlockPos.class);
            isSittableMethod = seatBlockClass.getMethod("isSittable", BlockState.class);
            isSeatBlockedMethod = seatBlockClass.getMethod("isSeatBlocked", World.class, BlockPos.class);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            warnResolution("API de assentos incompatível; moradores continuarão sem sentar automaticamente",
                    exception);
            seatConstructor = null;
            seatEntityClass = null;
            seatBlockClass = null;
            isSittableMethod = null;
            isSeatBlockedMethod = null;
        }
    }

    private static boolean isSittable(Object block, BlockState state) {
        try {
            return Boolean.TRUE.equals(isSittableMethod.invoke(block, state));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            warnResolution("não foi possível validar o estado do assento", exception);
            return false;
        }
    }

    private static boolean isSeatBlocked(World world, BlockPos pos) {
        try {
            return Boolean.TRUE.equals(isSeatBlockedMethod.invoke(null, world, pos));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            warnResolution("não foi possível validar o espaço acima do assento", exception);
            return true;
        }
    }

    private static void warnResolution(String message, Throwable exception) {
        if (resolutionWarningLogged) return;
        resolutionWarningLogged = true;
        VerdenWorldMod.LOG.warn("{}: {}", message, exception.toString());
    }
}
