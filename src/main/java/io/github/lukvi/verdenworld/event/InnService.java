package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.InnPolicy;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

/**
 * Quarto pago por dia nas estalagens. Vencido o prazo, quem ainda está nos quartos é levado à rua;
 * o que ficou no baú espera a próxima diária.
 */
public final class InnService {
    private InnService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(InnService::tick);
    }

    private static String key(ServerPlayerEntity player, BlockPos counter) {
        return player.getUuidAsString() + "|" + counter.asLong();
    }

    private static long now(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getTime();
    }

    static void describe(ServerPlayerEntity player, BlockPos counter, List<String> text, List<String[]> actions) {
        InnState.Room room = InnState.get(player.getServer()).rooms.get(key(player, counter));
        long now = now(player);
        int left = room == null ? 0 : InnPolicy.daysLeft(room.paidUntil, now);
        if (left > 0) {
            text.add("Seu quarto, lá em cima, está pago por mais " + left + (left == 1 ? " dia." : " dias."));
            text.add("O baú do quarto guarda suas coisas. Quando o prazo vence, você desce e elas ficam trancadas.");
            actions.add(new String[] {"bau@quarto:0", "Abrir baú"});
        } else {
            text.add("Um quarto lá em cima, com cama e baú: " + InnPolicy.PRICE + " Monters por dia.");
            if (room != null && !room.chest.isEmpty()) text.add("Suas coisas continuam guardadas. Pague para reavê-las.");
        }
        actions.add(new String[] {"alugar@quarto:0", left > 0 ? "+1 dia" : "Alugar"});
    }

    static String rent(ServerPlayerEntity player, BlockPos counter, ShopSpots.Rooms place) {
        InnState state = InnState.get(player.getServer());
        String key = key(player, counter);
        long now = now(player), before = state.rooms.containsKey(key) ? state.rooms.get(key).paidUntil : 0;
        long paid = InnPolicy.extend(before, now);
        if (paid == before) return "Não recebo mais de " + InnPolicy.MAX_DAYS + " dias adiantados.";
        boolean free = player.getAbilities().creativeMode;
        if (!free && ShopTradeService.count(player, VerdenWorldMod.MONTER) < InnPolicy.PRICE) return "Faltam Monters.";
        if (!free) ShopTradeService.remove(player, VerdenWorldMod.MONTER, InnPolicy.PRICE);
        InnState.Room room = state.room(key);
        room.paidUntil = paid;
        room.warned = false;
        room.bounds = new int[] {place.minX(), place.minY(), place.minZ(), place.maxX(), place.maxY(), place.maxZ()};
        room.door = new int[] {place.door().x(), place.door().y(), place.door().z()};
        state.markDirty();
        return "Quarto seu. Suba e descanse.";
    }

    static void openChest(ServerPlayerEntity player, BlockPos counter) {
        InnState.Room room = InnState.get(player.getServer()).rooms.get(key(player, counter));
        if (room == null || !InnPolicy.active(room.paidUntil, now(player))) return;
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, who) -> GenericContainerScreenHandler.createGeneric9x3(syncId, inventory, room.chest),
                Text.literal("Baú do quarto")));
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 20L != 0L) return;
        InnState state = InnState.get(world.getServer());
        if (state.rooms.isEmpty()) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            String prefix = player.getUuidAsString() + "|";
            state.rooms.forEach((key, room) -> {
                if (!key.startsWith(prefix) || room.paidUntil == 0) return;
                long left = room.paidUntil - world.getTime();
                if (left > 0) {
                    if (left < 2400 && !room.warned) {
                        room.warned = true;
                        player.sendMessage(Text.literal("Sua diária na estalagem acaba em menos de dois minutos.")
                                .formatted(Formatting.GOLD), false);
                    }
                } else if (inside(player, room.bounds)) {
                    // Sai da cama antes, senão o jogo o devolve ao quarto.
                    if (player.isSleeping()) player.wakeUp(true, true);
                    player.requestTeleport(room.door[0] + 0.5D, room.door[1], room.door[2] + 0.5D);
                    player.sendMessage(Text.literal("\"O prazo acabou.\" O estalajadeiro leva você até a porta.")
                            .formatted(Formatting.GOLD), false);
                }
            });
        }
    }

    private static boolean inside(ServerPlayerEntity player, int[] b) {
        int x = player.getBlockX(), y = player.getBlockY(), z = player.getBlockZ();
        return x >= b[0] && y >= b[1] && z >= b[2] && x <= b[3] && y <= b[4] && z <= b[5];
    }
}
