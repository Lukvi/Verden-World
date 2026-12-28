package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/**
 * Coloca e mantém a corte nos castelos: governantes, arauto e guardas em postos fixos.
 * Ficam parados, só viram a cabeça para quem se aproxima.
 */
public final class CastleCourtService {
    private static final double SPAWN_RANGE = 56.0 * 56.0;

    private CastleCourtService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CastleCourtService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 10L != 0L) return;
        if (!(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            for (CastleStructures.Site site : CastleStructures.SITES) {
                var at = VerdenWorldMod.terrain().byId.get(site.location());
                if (at == null || Math.abs(player.getX() - at.x - site.dx()) > site.halfX() + 64
                        || Math.abs(player.getZ() - at.z - site.dz()) > site.halfZ() + 64) continue;
                for (CastleStructures.Post post : CastleStructures.posts(VerdenWorldMod.terrain(), site))
                    keep(world, player, post, site.location());
            }
        }
    }

    private static void keep(ServerWorld world, ServerPlayerEntity player, CastleStructures.Post post,
                             String locationId) {
        double dx = player.getX() - post.x() - 0.5, dz = player.getZ() - post.z() - 0.5;
        if (dx * dx + dz * dz > SPAWN_RANGE || Math.abs(player.getY() - post.y()) > 48) return;
        BlockPos feet = new BlockPos(post.x(), post.y(), post.z());
        // Só decide quando as entidades do trecho já foram carregadas, para não duplicar.
        if (!world.shouldTickEntity(feet)) return;
        var present = world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(feet).expand(1.0, 2.0, 1.0),
                resident -> resident.isAlive() && post.profile().equals(resident.getProfileId()));
        if (!present.isEmpty()) {
            lookAt(present.get(0), player, post.yaw());
            return;
        }
        VerdenResidentEntity resident = VerdenWorldMod.RESIDENT.create(world);
        if (resident == null) return;
        ResidentProfile profile = ResidentProfile.byId(post.profile());
        resident.assignProfile(profile);
        resident.assignIdentity(locationId);
        boolean guard = post.profile().startsWith("guard_");
        if (!guard) rename(resident, profile.displayName());
        resident.setCustomNameVisible(!guard);
        resident.equipStack(EquipmentSlot.MAINHAND, guard
                ? new ItemStack(VerdenWorldMod.GUARD_SPEAR) : ItemStack.EMPTY);
        resident.setAiDisabled(true);
        resident.setInvulnerable(true);
        resident.refreshPositionAndAngles(post.x() + 0.5, post.y(), post.z() + 0.5, post.yaw(), 0.0F);
        resident.setHeadYaw(post.yaw());
        resident.setBodyYaw(post.yaw());
        world.spawnEntity(resident);
    }

    /** Fixa o nome próprio do governante, para a conversa não sortear outro. */
    private static void rename(VerdenResidentEntity resident, String name) {
        NbtCompound data = resident.writeNbt(new NbtCompound());
        data.putString("verden_given_name", name);
        resident.readNbt(data);
    }

    private static void lookAt(VerdenResidentEntity resident, ServerPlayerEntity player, float rest) {
        float yaw = rest;
        if (resident.squaredDistanceTo(player) < 100.0) {
            float wanted = (float) (MathHelper.atan2(player.getZ() - resident.getZ(),
                    player.getX() - resident.getX()) * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
            yaw = rest + MathHelper.clamp(MathHelper.wrapDegrees(wanted - rest), -60.0F, 60.0F);
        }
        resident.setHeadYaw(yaw);
    }
}
