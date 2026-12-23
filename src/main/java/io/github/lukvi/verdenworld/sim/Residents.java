package io.github.lukvi.verdenworld.sim;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.sim.GameCalendar;
import io.github.lukvi.verdenworld.core.sim.Resident;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

/** Dá corpo (aldeão) só aos habitantes perto de um jogador; os demais existem apenas como dados. */
public final class Residents {
    private static final String TAG = "verden_resident";
    private static final Map<String, VillagerEntity> bodies = new HashMap<>();
    private static final List<Entity> orphans = new ArrayList<>();
    private Residents() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(Residents::tick);
        // Corpos que ficaram salvos (mundo fechado com o morador por perto) são removidos no tick seguinte.
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity.getCommandTags().contains(TAG) && !bodies.containsValue(entity)) orphans.add(entity);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> { bodies.values().forEach(Entity::discard); bodies.clear(); orphans.clear(); });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!entity.getCommandTags().contains(TAG)) return ActionResult.PASS;
            if (!world.isClient) for (Map.Entry<String, VillagerEntity> e : bodies.entrySet()) {
                if (e.getValue() != entity) continue;
                for (Resident r : SimData.registry().residents()) if (r.id().equals(e.getKey())) {
                    Resident.State s = r.stateAt(GameCalendar.hourOf(world.getTimeOfDay()), SimData.registry());
                    player.sendMessage(Text.literal(r.name() + " (" + r.occupation() + "): " + (s.walking() ? "indo para " : "em ") + s.destination().name()), false);
                }
            }
            return ActionResult.SUCCESS; // sem comércio de aldeão
        });
    }

    private static void tick(MinecraftServer server) {
        if (!orphans.isEmpty()) { orphans.forEach(Entity::discard); orphans.clear(); }
        if (server.getTicks() % 20 != 0 || !SimData.config().residents() || !Characters.isVerden(server)) return;
        ServerWorld world = server.getOverworld();
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        double hour = GameCalendar.hourOf(world.getTimeOfDay()), radius = SimData.config().residentRadius();
        for (Resident r : SimData.registry().residents()) {
            Location base = terrain.byId.get(r.locality());
            if (base == null) continue;
            Resident.State s = r.stateAt(hour, SimData.registry());
            double x = base.x + s.dx(), z = base.z + s.dz(), nearest = nearest(world, x, z);
            VillagerEntity body = bodies.get(r.id());
            if (body != null && (body.isRemoved() || nearest > radius + 32)) { body.discard(); bodies.remove(r.id()); body = null; }
            BlockPos at = BlockPos.ofFloored(x, 0, z);
            if (body == null) {
                if (nearest > radius || !world.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4)) continue;
                body = spawn(world, r, x, terrain.sample(at.getX(), at.getZ()).surface + 1, z);
                if (body == null) continue;
            }
            double gx = x - body.getX(), gz = z - body.getZ(), gap = Math.hypot(gx, gz);
            if (gap > 24) body.requestTeleport(x, terrain.sample(at.getX(), at.getZ()).surface + 1, z);
            else if (gap > 1.5) body.getNavigation().startMovingTo(x, terrain.sample(at.getX(), at.getZ()).surface + 1, z, 0.6);
        }
    }
    private static VillagerEntity spawn(ServerWorld world, Resident r, double x, double y, double z) {
        VillagerEntity v = EntityType.VILLAGER.create(world);
        if (v == null) return null;
        v.refreshPositionAndAngles(x, y, z, 0, 0);
        v.setCustomName(Text.literal(r.name()));
        v.setInvulnerable(true);
        v.addCommandTag(TAG);
        bodies.put(r.id(), v);
        if (!world.spawnEntity(v)) { bodies.remove(r.id()); return null; }
        return v;
    }
    private static double nearest(ServerWorld world, double x, double z) {
        double best = Double.MAX_VALUE;
        for (ServerPlayerEntity p : world.getPlayers()) best = Math.min(best, Math.hypot(p.getX() - x, p.getZ() - z));
        return best;
    }
}
