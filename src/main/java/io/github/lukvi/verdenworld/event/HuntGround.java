package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CareerPolicy;
import io.github.lukvi.verdenworld.core.Location;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/**
 * O campo de caça de cada cidade, logo depois de onde os monstros voltam a nascer. Quem tem caça
 * pendente encontra as presas lá, sem levar perigo para dentro das ruas.
 */
final class HuntGround {
    private HuntGround() { }

    private static final String TAG = "verden_prey";

    static BlockPos of(Location town) {
        double radius = town.flatRadius * 0.7 + 28.0;
        int start = Math.floorMod(town.id.hashCode(), 16);
        for (int i = 0; i < 16; i++) {
            double angle = (start + i) * Math.PI / 8.0;
            int x = town.x + (int) (Math.cos(angle) * radius), z = town.z + (int) (Math.sin(angle) * radius);
            var column = VerdenWorldMod.terrain().sample(x, z);
            if (!column.sea && !column.hasWater()) return new BlockPos(x, column.surface + 1, z);
        }
        return new BlockPos(town.x + (int) radius, 70, town.z);
    }

    private static boolean near(ServerPlayerEntity player, BlockPos ground) {
        double dx = player.getX() - ground.getX(), dz = player.getZ() - ground.getZ();
        return dx * dx + dz * dz < 48.0 * 48.0;
    }

    /** Mantém algumas presas por perto enquanto faltar abater. */
    static void feed(ServerPlayerEntity player, BlockPos ground, String prey, int missing) {
        if (missing <= 0 || !near(player, ground)) return;
        ServerWorld world = player.getServerWorld();
        int around = world.getEntitiesByClass(HostileEntity.class, new Box(ground).expand(40.0),
                mob -> mob.isAlive() && mob.getCommandTags().contains(TAG)).size();
        if (around >= Math.min(3, missing)) return;
        EntityType<? extends HostileEntity> type = switch (prey) {
            case CareerPolicy.SKELETON -> EntityType.SKELETON;
            case CareerPolicy.SPIDER -> EntityType.SPIDER;
            case CareerPolicy.ZOMBIE -> EntityType.ZOMBIE;
            default -> world.random.nextBoolean() ? EntityType.ZOMBIE : EntityType.SPIDER;
        };
        spawn(world, type, ground, 14, TAG);
    }

    /** Um monstro num ponto seguro em volta do centro; null quando não há onde. */
    static <T extends HostileEntity> T spawn(ServerWorld world, EntityType<T> type, BlockPos centre, int spread,
                                             String tag) {
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos feet = ResidentPopulationService.findSafeStandPosition(world,
                    centre.getX() + world.random.nextInt(spread * 2 + 1) - spread,
                    centre.getZ() + world.random.nextInt(spread * 2 + 1) - spread);
            if (feet == null) continue;
            T mob = type.create(world);
            if (mob == null) return null;
            mob.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5,
                    world.random.nextFloat() * 360.0F, 0.0F);
            mob.initialize(world, world.getLocalDifficulty(feet), SpawnReason.EVENT, null);
            // De capacete, para não virar cinza ao sol antes de o caçador chegar.
            mob.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            mob.setEquipmentDropChance(EquipmentSlot.HEAD, 0.0F);
            mob.addCommandTag(tag);
            return world.spawnEntity(mob) ? mob : null;
        }
        return null;
    }
}
