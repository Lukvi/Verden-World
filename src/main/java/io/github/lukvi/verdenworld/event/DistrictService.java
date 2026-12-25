package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.Districts;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Mostra o nome do castelo ou do distrito quando o jogador entra nele. */
public final class DistrictService {
    private static final Map<UUID, String> CURRENT = new HashMap<>();

    private DistrictService() { }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) return;
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (!(player.getServerWorld().getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) continue;
                String name = nameAt(VerdenWorldMod.terrain(), player.getBlockX(), player.getBlockZ());
                String previous = CURRENT.put(player.getUuid(), name);
                if (!name.isEmpty() && !name.equals(previous)) player.sendMessage(Text.literal(name), true);
            }
        });
    }

    private static String nameAt(VerdenTerrain terrain, int x, int z) {
        for (CastleStructures.Site site : CastleStructures.SITES) {
            Location at = terrain.byId.get(site.location());
            if (at != null && Math.abs(x - at.x - site.dx()) <= site.halfX()
                    && Math.abs(z - at.z - site.dz()) <= site.halfZ()) return site.name();
        }
        Districts.District district = Districts.at(terrain, x, z);
        if (district == null) return "";
        return district.name() + " — " + terrain.byId.get(district.location()).name;
    }
}
