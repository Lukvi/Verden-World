package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.block.VerdenNoticeBoardBlock;
import io.github.lukvi.verdenworld.core.CrimePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.List;

/** Cartazes de procurado pendurados sobre os quadros e na praça das cidades onde há alguém na lista. */
public final class WantedPosterService {
    private static final String TAG = "verden_cartaz";
    private static final int PARCHMENT = 0xF0E3CC9A;

    private WantedPosterService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WantedPosterService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100 != 40 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            Box around = new Box(player.getBlockPos()).expand(48.0, 24.0, 48.0);
            List<Entity> posted = world.getEntitiesByType(EntityType.TEXT_DISPLAY, around,
                    e -> e.getCommandTags().contains(TAG)).stream().map(e -> (Entity) e).toList();
            Location town = town(player);
            List<CrimeState.Wanted> wanted = town == null ? List.of() : CrimeState.get(world).wantedIn(town.id);
            if (wanted.isEmpty()) {
                posted.forEach(Entity::discard);
                continue;
            }
            CrimeState.Wanted top = wanted.get(0);
            String text = "PROCURADO\n\n" + top.name() + "\n" + CrimePolicy.starsText(top.points())
                    + "\n\nRecompensa: " + CrimePolicy.fine(top.points()) + " Mønters";
            List<Vec3d> spots = new ArrayList<>(boards(world, player.getBlockPos()));
            if (Math.hypot(player.getX() - town.x, player.getZ() - town.z) < 40.0)
                spots.add(new Vec3d(town.x + 0.5,
                        world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, town.x, town.z) + 1.4, town.z + 0.5));
            for (Vec3d spot : spots) {
                Entity old = posted.stream().filter(e -> e.getPos().squaredDistanceTo(spot) < 0.5).findFirst()
                        .orElse(null);
                if (old != null && old.getCommandTags().contains(TAG + ":" + text.hashCode())) continue;
                if (old != null) old.discard();
                post(world, spot, text);
            }
        }
    }

    private static Location town(ServerPlayerEntity player) {
        Location nearest = null;
        double best = 260.0;
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            double distance = Math.hypot(place.x - player.getX(), place.z - player.getZ());
            if (distance < best) {
                best = distance;
                nearest = place;
            }
        }
        return nearest;
    }

    private static List<Vec3d> boards(ServerWorld world, BlockPos center) {
        List<Vec3d> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.iterate(center.add(-20, -4, -20), center.add(20, 6, 20))) {
            if (world.getBlockState(pos).getBlock() instanceof VerdenNoticeBoardBlock block
                    && block.kind().equals(BoardService.BOARD))
                found.add(new Vec3d(pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5));
        }
        return found;
    }

    /** Um texto flutuante com fundo de pergaminho; a entidade do próprio Minecraft, montada pelos dados. */
    private static void post(ServerWorld world, Vec3d spot, String text) {
        Entity poster = EntityType.TEXT_DISPLAY.create(world);
        if (poster == null) return;
        NbtCompound data = poster.writeNbt(new NbtCompound());
        data.putString("text", Text.Serialization.toJsonString(
                Text.literal(text).styled(style -> style.withColor(0x3B1F12)), world.getRegistryManager()));
        data.putString("billboard", "vertical");
        data.putInt("background", PARCHMENT);
        data.putBoolean("shadow", false);
        poster.readNbt(data);
        poster.setPosition(spot.x, spot.y, spot.z);
        poster.addCommandTag(TAG);
        poster.addCommandTag(TAG + ":" + text.hashCode());
        world.spawnEntity(poster);
    }
}
