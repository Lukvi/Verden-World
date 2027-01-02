package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.Appearance;
import io.github.lukvi.verdenworld.network.VerdenAppearancePayload;
import io.github.lukvi.verdenworld.network.VerdenAppearanceSubmitPayload;
import io.github.lukvi.verdenworld.network.VerdenCompassPayload;
import io.github.lukvi.verdenworld.player.AppearanceState;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Sincroniza a bússola e a aparência dos personagens com os clientes. */
public final class CompassService {
    private static final Set<UUID> HINTED = new HashSet<>();

    private CompassService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CompassService::tick);
        ServerPlayNetworking.registerGlobalReceiver(VerdenAppearanceSubmitPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            int packed = Appearance.unpack(payload.packed()).pack();
            AppearanceState.get(player.getServerWorld()).save(player.getUuid(), packed);
            sendLook(player, packed);
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 40L != 0L || world.getPlayers().isEmpty()) return;
        AppearanceState looks = AppearanceState.get(world);
        boolean verden = world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator;
        for (ServerPlayerEntity player : world.getPlayers()) {
            Integer packed = looks.look(player.getUuid());
            if (packed != null) sendLook(player, packed);
            if (!verden) continue;
            if (packed == null && HINTED.add(player.getUuid())) player.sendMessage(Text.literal(
                    "Para mudar a aparência, procure um espelho numa taverna. Contratos, casas e viagens ficam nos quadros e postos das cidades."), false);
            String targets = ErrandState.get(world).active(player.getUuid()).stream()
                    .map(ErrandState.Active::destination).distinct()
                    .collect(java.util.stream.Collectors.joining(","));
            ServerPlayNetworking.send(player, new VerdenCompassPayload(
                    String.join(",", PlayerProgressState.get(world).discoveredLocationIds(player.getUuid())),
                    targets, java.util.stream.Stream.concat(ParcelService.goals(player).stream(),
                                    java.util.stream.Stream.ofNullable(OwnTavernService.goal(player)))
                            .map(goal -> goal.x() + "\t" + goal.z() + "\t" + goal.name().replace('\n', ' '))
                            .collect(java.util.stream.Collectors.joining("\n"))));
        }
    }

    private static void sendLook(ServerPlayerEntity player, int packed) {
        VerdenAppearancePayload payload = new VerdenAppearancePayload(player.getUuid(), packed);
        ServerPlayNetworking.send(player, payload);
        for (ServerPlayerEntity viewer : PlayerLookup.tracking(player)) ServerPlayNetworking.send(viewer, payload);
    }
}
