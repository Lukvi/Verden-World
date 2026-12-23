package io.github.lukvi.verdenworld.world;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.event.CommunityRequestService;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** O único comando de jogador abre o painel central; tp permanece como ferramenta administrativa. */
public final class VerdenCommands {
    private VerdenCommands() { }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("verden")
                .executes(context -> openPanel(context.getSource()))
                .then(CommandManager.literal("eventos").executes(context -> showEvents(context.getSource())))
                .then(CommandManager.literal("evento").requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("adicionar")
                                .then(CommandManager.argument("id", StringArgumentType.word())
                                        .then(CommandManager.argument("regiao", StringArgumentType.word())
                                                .then(CommandManager.argument("dia", LongArgumentType.longArg(1))
                                                        .then(CommandManager.argument("duracao", IntegerArgumentType.integer(1, 3650))
                                                                .then(CommandManager.argument("titulo", StringArgumentType.greedyString())
                                                                        .executes(context -> addWorldEvent(context.getSource(),
                                                                                StringArgumentType.getString(context, "id"),
                                                                                StringArgumentType.getString(context, "regiao"),
                                                                                LongArgumentType.getLong(context, "dia"),
                                                                                IntegerArgumentType.getInteger(context, "duracao"),
                                                                                StringArgumentType.getString(context, "titulo")))))))))
                .then(CommandManager.literal("tp").requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("local", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(
                                        VerdenWorldMod.terrain().byId.keySet(), builder))
                                .executes(context -> teleport(context.getSource(),
                                        StringArgumentType.getString(context, "local"))))));
    }

    private static int showEvents(ServerCommandSource source) {
        try {
            ServerPlayerEntity player = source.getPlayerOrThrow();
            PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
            VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime());
            Location nearest = VerdenWorldMod.terrain().nearestLocation(player.getBlockX(), player.getBlockZ());
            String region = nearest.region.toLowerCase(java.util.Locale.ROOT);
            var events = saved.worldEvents().upcomingFrom(date.dayOfWorld(), region, 8);
            source.sendFeedback(() -> Text.literal("Acontecimentos em " + nearest.name + " (" + region + "):"), false);
            if (events.isEmpty()) {
                source.sendFeedback(() -> Text.literal("Nenhum acontecimento anunciado para esta região."), false);
                return 1;
            }
            for (WorldEvent event : events) {
                String status = event.phaseOn(date.dayOfWorld()) == WorldEvent.Phase.ACTIVE
                        ? "Em andamento" : "A partir do dia " + event.startDay();
                source.sendFeedback(() -> Text.literal("• " + event.title() + " — " + status
                        + " (" + event.durationDays() + " dias)"), false);
            }
            return events.size();
        } catch (Exception exception) {
            source.sendError(Text.literal("Este comando precisa ser usado por um jogador."));
            return 0;
        }
    }

    private static int addWorldEvent(ServerCommandSource source, String id, String region,
                                     long startDay, int duration, String title) {
        try {
            WorldEvent event = new WorldEvent(id, title, title, region,
                    WorldEvent.Category.WORLD_NOTICE, WorldEvent.Origin.GAMEPLAY_ADAPTATION,
                    "Criado por administrador do mundo", startDay, duration);
            boolean added = PlayerProgressState.get(source.getWorld()).addWorldEvent(event);
            if (!added) {
                source.sendError(Text.literal("Já existe um acontecimento com o ID '" + id + "'."));
                return 0;
            }
            source.sendFeedback(() -> Text.literal("Acontecimento '" + title + "' registrado para "
                    + region + ", dia " + startDay + "."), true);
            return 1;
        } catch (IllegalArgumentException exception) {
            source.sendError(Text.literal("Dados inválidos: " + exception.getMessage()));
            return 0;
        }
    }

    private static int openPanel(ServerCommandSource source) {
        try {
            sendPanel(source.getPlayerOrThrow());
            return 1;
        } catch (Exception exception) {
            source.sendError(Text.literal("O painel de Verden só pode ser aberto por um jogador."));
            return 0;
        }
    }

    /** Reenvia o snapshot depois de uma ação executada no painel. */
    public static void sendPanel(ServerPlayerEntity player) {
        PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
        PlayerProgress progress = saved.get(player.getUuid());
        VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(player.getServerWorld().getTime());
        VerdenCalendar.ClockTime clock = VerdenCalendar.atDayTicks(player.getServerWorld().getTimeOfDay());
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        int x = player.getBlockX();
        int z = player.getBlockZ();
        Location nearest = terrain.nearestLocation(x, z);
        double distance = Math.hypot(nearest.x - x, nearest.z - z) / 1000.0;

        StringBuilder data = new StringBuilder();
        data.append(player.getName().getString().replace(';', ',')).append(';')
                .append(date.monthNumber()).append(';')
                .append(date.dayOfMonth()).append(';')
                .append(clock.formatted()).append(';')
                .append(saved.exploration(player.getUuid()).discoveredAreas()).append(';')
                .append(saved.knownVillagerCount(player.getUuid())).append(';')
                .append(nearest.name.replace(';', ',')).append(';')
                .append(nearest.region.replace(';', ',')).append(';')
                .append(String.format(java.util.Locale.ROOT, "%.1f", distance)).append(';')
                .append(x).append(';').append(z).append(';');
        for (int i = 0; i < PlayerProgress.Skill.values().length; i++) {
            if (i > 0) data.append(',');
            data.append(progress.skill(PlayerProgress.Skill.values()[i]).experience());
        }
        data.append(';').append(CommunityRequestService.completedMask(saved, player.getUuid())).append(';');
        var bonds = saved.closestVillagers(player.getUuid(), 4);
        for (int i = 0; i < bonds.size(); i++) {
            if (i > 0) data.append('|');
            var bond = bonds.get(i);
            String safeName = bond.name().replace(';', ' ').replace('|', ' ').replace('~', ' ');
            data.append(safeName).append('~').append(bond.affinity());
        }
        ServerPlayNetworking.send(player, new VerdenPanelPayload(data.toString()));
    }

    private static int teleport(ServerCommandSource source, String id) {
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        Location location = terrain.byId.get(id);
        if (location == null) {
            source.sendError(Text.literal("Localidade desconhecida: " + id));
            return 0;
        }
        try {
            ServerPlayerEntity player = source.getPlayerOrThrow();
            Column column = terrain.sample(location.x, location.z);
            int y = Math.max(column.surface, column.hasWater() ? column.water : column.surface) + 3;
            player.teleport(source.getServer().getOverworld(), location.x + 0.5, y,
                    location.z + 0.5, player.getYaw(), player.getPitch());
            source.sendFeedback(() -> Text.literal("Viagem até " + location.name + "."), false);
            return 1;
        } catch (Exception exception) {
            source.sendError(Text.literal("Não foi possível realizar a viagem."));
            return 0;
        }
    }
}
