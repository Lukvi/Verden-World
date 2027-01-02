package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.WhaleContent;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.entity.WhaleEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/** De tempos em tempos, uma baleia e o filhote aparecem no mar fundo, à vista de quem está perto. */
public final class WhaleService {
    private WhaleService() { }

    private static long next;

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(WhaleService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 100L != 37L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        long now = world.getTime();
        System.out.println("SMOKE servico t=" + now + " next=" + next + " jogadores=" + world.getPlayers().size()
                + " baleias=" + world.getEntitiesByType(WhaleContent.WHALE, whale -> true).size());
        // Relógio de outro mundo aberto antes na mesma sessão: recomeça.
        if (next > now + 6000) next = 0;
        if (now < next || world.getPlayers().isEmpty()
                || !world.getEntitiesByType(WhaleContent.WHALE, whale -> true).isEmpty()) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (world.getRandom().nextInt(4) != 0) continue;
            boolean ok = appear(world, player);
            System.out.println("SMOKE tentativa ok=" + ok + " em " + player.getBlockPos().toShortString());
            if (ok) {
                next = now + 3600;
                return;
            }
        }
    }

    public static boolean appear(ServerWorld world, ServerPlayerEntity player) {
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        var random = world.getRandom();
        for (int tries = 0; tries < 16; tries++) {
            double a = random.nextDouble() * Math.PI * 2, far = 45 + random.nextInt(35);
            double x = player.getX() + Math.cos(a) * far, z = player.getZ() + Math.sin(a) * far;
            // Nada de lado em relação a quem olha: é o melhor ângulo do salto.
            float yaw = (float) Math.toDegrees(a) + (random.nextBoolean() ? 0 : 180);
            if (!openSea(world, terrain, x, z, yaw)) continue;
            spawn(world, x, z, yaw, false);
            double side = Math.toRadians(yaw);
            spawn(world, x + Math.cos(side) * 7, z + Math.sin(side) * 7, yaw, true);
            player.sendMessage(Text.translatable("message.verden_world.baleia.surge")
                    .formatted(Formatting.ITALIC, Formatting.AQUA), true);
            return true;
        }
        return false;
    }

    /** Mar fundo aqui e por um bom trecho à frente, em chunks já carregados. */
    private static boolean openSea(ServerWorld world, VerdenTerrain terrain, double x, double z, float yaw) {
        if (!world.getChunkManager().isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) return false;
        double r = Math.toRadians(yaw);
        for (int step = -1; step <= 6; step++) {
            Column column = terrain.sample((int) (x - Math.sin(r) * step * 70), (int) (z + Math.cos(r) * step * 70));
            if (!column.sea || column.surface > VerdenTerrain.SEA - 12) return false;
        }
        return true;
    }

    private static void spawn(ServerWorld world, double x, double z, float yaw, boolean calf) {
        WhaleEntity whale = WhaleContent.WHALE.create(world);
        if (whale == null) return;
        whale.refreshPositionAndAngles(x, VerdenTerrain.SEA - 5, z, yaw, 0);
        whale.start(yaw, calf);
        world.spawnEntity(whale);
    }
}
