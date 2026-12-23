package io.github.lukvi.verdenworld.compat;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.state.property.Properties;
import net.minecraft.world.World;
import net.minecraft.world.BlockView;
import org.joml.Vector3f;
import org.joml.Vector3i;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Integra os assentos definidos em móveis do Immersive Furniture.
 *
 * O mod parceiro constrói a entidade de assento a partir da pose declarada
 * nos dados do móvel. Esta compatibilidade usa essa mesma entidade e respeita
 * os offsets de móveis deslocados, sem depender de classes do parceiro no
 * classpath de compilação do Verden-World.
 */
public final class ImmersiveFurnitureSeatCompat {
    private static final String MOD_ID = "immersive_furniture";
    private static final String FURNITURE_BLOCK =
            "net.conczin.immersive_furniture.block.BaseFurnitureBlock";
    private static final String SITTING_ENTITY =
            "net.conczin.immersive_furniture.entity.SittingEntity";
    private static final String OFFSET_HOLDER =
            "net.conczin.immersive_furniture.block.entity.FurnitureOffsetHolder";
    private static final double SEARCH_RADIUS_SQUARED = 6.25D;

    private static boolean resolutionAttempted;
    private static boolean resolutionWarningLogged;
    private static Class<?> furnitureBlockClass;
    private static Class<?> sittingEntityClass;
    private static Class<?> offsetHolderClass;
    private static Method getFurnitureData;
    private static Method getClosestPose;
    private static Method getOffsetX;
    private static Method getOffsetY;
    private static Method getOffsetZ;
    private static Method poseOffset;
    private static Method poseType;
    private static Method poseRotation;
    private static Method vectorX;
    private static Method vectorY;
    private static Method vectorZ;
    private static Field furnitureSize;
    private static boolean unavailable;

    private ImmersiveFurnitureSeatCompat() { }

    public static boolean isSeated(VerdenResidentEntity resident) {
        EntityCheck:
        {
            var vehicle = resident.getVehicle();
            if (vehicle == null) return false;
            resolveApi();
            if (sittingEntityClass != null && sittingEntityClass.isInstance(vehicle)) return true;
        }
        return false;
    }

    public static boolean trySit(VerdenResidentEntity resident) {
        if (!(resident.getWorld() instanceof ServerWorld world)
                || !FabricLoader.getInstance().isModLoaded(MOD_ID)
                || resident.isLeashed()) return false;
        if (isSeated(resident)) return true;
        if (resident.hasVehicle()) return false;

        resolveApi();
        if (unavailable || furnitureBlockClass == null) return false;

        BlockPos origin = resident.getBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        Mutable cursor = new Mutable();
        for (int dx = -2; dx <= 2; dx++) for (int dy = -1; dy <= 1; dy++)
            for (int dz = -2; dz <= 2; dz++) {
                cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!world.getChunkManager().isChunkLoaded(cursor.getX() >> 4, cursor.getZ() >> 4)) continue;
                BlockPos pos = cursor.toImmutable();
                if (!furnitureBlockClass.isInstance(world.getBlockState(pos).getBlock())) continue;
                double distance = resident.squaredDistanceTo(pos.getX() + 0.5,
                        pos.getY() + 0.5, pos.getZ() + 0.5);
                if (distance <= SEARCH_RADIUS_SQUARED) candidates.add(pos);
            }

        candidates.sort(Comparator.comparingDouble(pos -> resident.squaredDistanceTo(
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)));
        for (BlockPos pos : candidates) {
            try {
                BlockState state = world.getBlockState(pos);
                Object data = getFurnitureData.invoke(state.getBlock(), state, (BlockView) world, pos);
                if (data == null) continue;

                Direction facing = state.get(Properties.HORIZONTAL_FACING);
                Vec3d subOffset = getSubOffset(world, pos);
                Vec3d click = new Vec3d(0.5 - subOffset.x, 0.5 - subOffset.y, 0.5 - subOffset.z);
                Object pose = getClosestPose.invoke(data, click, facing);
                if (pose == null || !"SITTING".equals(poseType.invoke(pose).toString())) continue;

                Object offsetObject = poseOffset.invoke(pose);
                Vector3f offset = (Vector3f) offsetObject;
                Vector3i size = (Vector3i) furnitureSize.get(data);
                float rotation = ((Number) poseRotation.invoke(pose)).floatValue();
                Vec3d seatPosition = new Vec3d(
                        pos.getX() + offset.x() + subOffset.x,
                        pos.getY() + offset.y() + subOffset.y,
                        pos.getZ() + offset.z() + subOffset.z);

                Box area = new Box(pos).expand(0.75D, 0.75D, 0.75D);
                if (!world.getOtherEntities(null, area, entity ->
                        sittingEntityClass.isInstance(entity) && entity.hasPassengers()).isEmpty()) continue;

                Constructor<?> constructor = sittingEntityClass.getConstructor(
                        World.class, Vec3d.class, BlockPos.class, Vector3i.class,
                        Direction.class, Vec3d.class);
                Object created = constructor.newInstance(world, seatPosition, pos, size, facing, resident.getPos());
                if (!(created instanceof net.minecraft.entity.Entity seat)) continue;
                seat.setYaw(rotation);
                if (!world.spawnEntity(seat)) continue;
                if (resident.startRiding(seat, true)) return true;
                seat.discard();
            } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
                warn("não foi possível usar um assento do Immersive Furniture", exception);
                return false;
            }
        }
        return false;
    }

    public static void standUp(VerdenResidentEntity resident) {
        var vehicle = resident.getVehicle();
        resolveApi();
        if (vehicle == null || sittingEntityClass == null || !sittingEntityClass.isInstance(vehicle)) return;
        // A SittingEntity do parceiro se descarta no próximo tick quando fica vazia.
        resident.stopRiding();
    }

    private static Vec3d getSubOffset(ServerWorld world, BlockPos pos) {
        Object blockEntity = world.getBlockEntity(pos);
        if (blockEntity == null || offsetHolderClass == null || !offsetHolderClass.isInstance(blockEntity)) {
            return Vec3d.ZERO;
        }
        try {
            double x = ((Number) getOffsetX.invoke(blockEntity)).doubleValue() / 16.0D - 0.5D;
            double y = ((Number) getOffsetY.invoke(blockEntity)).doubleValue() / 16.0D - 0.5D;
            double z = ((Number) getOffsetZ.invoke(blockEntity)).doubleValue() / 16.0D - 0.5D;
            return new Vec3d(x, y, z);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            warn("não foi possível ler o deslocamento do móvel", exception);
            return Vec3d.ZERO;
        }
    }

    private static void resolveApi() {
        if (resolutionAttempted) return;
        resolutionAttempted = true;
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
            unavailable = true;
            return;
        }
        try {
            furnitureBlockClass = Class.forName(FURNITURE_BLOCK);
            sittingEntityClass = Class.forName(SITTING_ENTITY);
            offsetHolderClass = Class.forName(OFFSET_HOLDER);
            for (Method method : furnitureBlockClass.getMethods()) {
                if (method.getName().equals("getData") && method.getParameterCount() == 3) {
                    getFurnitureData = method;
                    break;
                }
            }
            if (getFurnitureData == null) throw new NoSuchMethodException("BaseFurnitureBlock.getData");
            Class<?> dataClass = getFurnitureData.getReturnType();
            getClosestPose = dataClass.getMethod("getClosestPose", Vec3d.class, Direction.class);
            furnitureSize = dataClass.getField("size");
            Class<?> poseOffsetClass = getClosestPose.getReturnType();
            poseOffset = poseOffsetClass.getMethod("offset");
            poseType = poseOffsetClass.getMethod("pose");
            poseRotation = poseOffsetClass.getMethod("rotation");
            vectorX = Vector3f.class.getMethod("x");
            vectorY = Vector3f.class.getMethod("y");
            vectorZ = Vector3f.class.getMethod("z");
            getOffsetX = offsetHolderClass.getMethod("getSubOffsetX");
            getOffsetY = offsetHolderClass.getMethod("getSubOffsetY");
            getOffsetZ = offsetHolderClass.getMethod("getSubOffsetZ");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            unavailable = true;
            furnitureBlockClass = null;
            sittingEntityClass = null;
            warn("API de assentos incompatível; moradores continuarão usando os outros móveis disponíveis",
                    exception);
        }
    }

    private static void warn(String message, Throwable exception) {
        if (resolutionWarningLogged) return;
        resolutionWarningLogged = true;
        VerdenWorldMod.LOG.warn("{}: {}", message, exception.toString());
    }
}
