package io.github.lukvi.verdenworld;

import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.Districts;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.server.world.ServerWorld;

final class SmokeTest {
    static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            try {
                ServerWorld world = server.getOverworld();
                VerdenWorldMod.LOG.info("SMOKE gerador={}", world.getChunkManager().getChunkGenerator().getClass().getSimpleName());
                for (var site : CastleStructures.SITES) {
                    var at = VerdenWorldMod.terrain().byId.get(site.location());
                    scan(world, site.name(), at.x + site.dx(), at.z + site.dz(), site.halfX(), site.halfZ());
                }
                for (String id : new String[]{"veroogh", "jord", "nagdaar", "flerin"}) {
                    var at = VerdenWorldMod.terrain().byId.get(id);
                    for (var d : Districts.ALL)
                        if (d.location().equals(id) && (d.canonical() || d.name().equals("Arrabaldes"))) {
                            scan(world, id + "/" + d.name(), at.x + d.dx(), at.z + d.dz(), 24, 24);
                        }
                }
                VerdenWorldMod.LOG.info("SMOKE fim");
            } catch (Throwable t) {
                VerdenWorldMod.LOG.error("SMOKE falhou", t);
            }
            server.stop(false);
        });
    }

    private static void scan(ServerWorld world, String name, int cx, int cz, int hx, int hz) {
        int chests = 0, empty = 0, items = 0;
        long start = System.currentTimeMillis();
        for (int x = (cx - hx) >> 4; x <= (cx + hx) >> 4; x++)
            for (int z = (cz - hz) >> 4; z <= (cz + hz) >> 4; z++)
                for (var be : world.getChunk(x, z).getBlockEntities().values())
                    if (be instanceof LootableContainerBlockEntity chest && chest.getLootTable() != null) {
                        chests++;
                        chest.generateLoot(null);
                        int n = 0;
                        for (int i = 0; i < chest.size(); i++) if (!chest.getStack(i).isEmpty()) n++;
                        items += n;
                        if (n == 0) empty++;
                    }
        VerdenWorldMod.LOG.info("SMOKE {}: baus={} vazios={} pilhas={} ms={}", name, chests, empty, items,
                System.currentTimeMillis() - start);
    }
}
