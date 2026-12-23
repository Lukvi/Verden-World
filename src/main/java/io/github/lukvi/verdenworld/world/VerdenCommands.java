package io.github.lukvi.verdenworld.world;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Column;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.core.VerdenTerrain;
import io.github.lukvi.verdenworld.core.WorldEvent;
import io.github.lukvi.verdenworld.core.RegionalMarket;
import io.github.lukvi.verdenworld.core.RegionalReputationPolicy;
import io.github.lukvi.verdenworld.core.MarketQuote;
import io.github.lukvi.verdenworld.event.CommunityRequestService;
import io.github.lukvi.verdenworld.network.VerdenPanelPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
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
                .then(CommandManager.literal("intro").requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("reset")
                                .executes(context -> resetIntroduction(context.getSource()))))
                .then(CommandManager.literal("tp").requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("local", StringArgumentType.word())
                                .suggests((context, builder) -> CommandSource.suggestMatching(
                                        VerdenWorldMod.terrain().byId.keySet(), builder))
                                .executes(context -> teleport(context.getSource(),
                                        StringArgumentType.getString(context, "local"))))));
    }

    private static int resetIntroduction(ServerCommandSource source) {
        try {
            ServerPlayerEntity player = source.getPlayerOrThrow();
            if (!io.github.lukvi.verdenworld.event.IntroductionService.resetIntroduction(player)) {
                source.sendError(Text.literal("Este comando só funciona em um mundo Verden."));
                return 0;
            }
            source.sendFeedback(() -> Text.literal("Introdução reiniciada. Cenários temporários reconstruídos."), false);
            return 1;
        } catch (Exception exception) {
            source.sendError(Text.literal("Use este comando dentro do jogo, como jogador."));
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
        sendPanel(player, 0);
    }

    /** Abre o mesmo painel central em uma aba contextual, sem criar uma interface paralela. */
    public static void sendPanel(ServerPlayerEntity player, int initialTab) {
        PlayerProgressState saved = PlayerProgressState.get(player.getServerWorld());
        PlayerProgress progress = saved.get(player.getUuid());
        ServerWorld overworld = player.getServerWorld().getServer().getOverworld();
        long calendarTicks = PlayerProgressState.persistentWorldTime(player.getServerWorld());
        VerdenCalendar.Date date = VerdenCalendar.atWorldTicks(calendarTicks);
        VerdenCalendar.ClockTime clock = VerdenCalendar.atDayTicks(overworld.getTimeOfDay());
        VerdenTerrain terrain = VerdenWorldMod.terrain();
        int x = player.getBlockX();
        int z = player.getBlockZ();
        Location nearest = terrain.nearestLocation(x, z);
        double distance = Math.hypot(nearest.x - x, nearest.z - z) / 1000.0;

        StringBuilder data = new StringBuilder();
        String characterName = IntroductionProgressState.get(player.getServerWorld()).characterName(player.getUuid());
        if (characterName.isBlank()) characterName = player.getName().getString();
        data.append(characterName.replace(';', ',')).append(';')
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
        data.append(';');
        var localEvents = saved.regionalNews(nearest.region, date.dayOfWorld(), 3);
        for (int i = 0; i < localEvents.size(); i++) {
            if (i > 0) data.append('|');
            var news = localEvents.get(i);
            WorldEvent event = news.event();
            String safeTitle = event.title().replace(';', ' ').replace('|', ' ').replace('~', ' ');
            String safeCarrier = "moradores locais".equals(news.carrier()) ? ""
                    : news.carrier().replace(';', ' ').replace('|', ' ').replace('~', ' ');
            data.append(safeTitle).append('~').append(event.startDay()).append('~')
                    .append(event.durationDays()).append('~')
                    .append(event.phaseOn(date.dayOfWorld()) == WorldEvent.Phase.ACTIVE ? 'A' : 'F')
                    .append('~').append(safeCarrier);
        }
        data.append(';').append(date.dayOfWorld()).append(';').append(player.hasPermissionLevel(2));
        var activeLocalEvents = saved.worldEvents().activeOn(date.dayOfWorld(), nearest.region.toLowerCase(java.util.Locale.ROOT));
        int regionalReputation = saved.regionalReputation(player.getUuid(), nearest.region);
        var marketQuotes = RegionalMarket.snapshot(nearest.region, date.dayOfWorld(), activeLocalEvents).stream()
                .map(quote -> {
                    MarketQuote stocked = RegionalMarket.withStock(quote,
                            saved.marketStock(nearest.region, quote.itemId(), date.dayOfWorld(), quote.stock()));
                    return new MarketQuote(stocked.itemId(), stocked.label(), stocked.stock(),
                            RegionalReputationPolicy.purchasePrice(stocked.priceMonters(), regionalReputation));
                }).toList();
        data.append(';').append(RegionalMarket.serialize(marketQuotes));
        data.append(';').append(CommunityRequestService.panelRegionalRequest(
                saved, player.getUuid(), nearest.region, date.dayOfWorld()));
        data.append(';').append(regionalReputation);
        data.append(';').append(saved.discoveredLocationCount(player.getUuid()));
        String[] recentDiscoveries = saved.recentlyDiscoveredLocations(player.getUuid(), 1);
        data.append(';');
        if (recentDiscoveries.length > 0) {
            Location lastDiscovery = terrain.byId.get(recentDiscoveries[0]);
            if (lastDiscovery != null) {
                String safeLocationName = lastDiscovery.name.replace(';', ' ')
                        .replace('|', ' ').replace('~', ' ');
                data.append(safeLocationName).append('~')
                        .append(saved.firstLocationDiscoveryDay(player.getUuid(), lastDiscovery.id));
            }
        }
        data.append(';');
        String[] journey = saved.recentlyDiscoveredLocations(player.getUuid(), 8);
        boolean firstJourneyEntry = true;
        for (String locationId : journey) {
            Location discovered = terrain.byId.get(locationId);
            if (discovered == null) continue;
            if (!firstJourneyEntry) data.append('|');
            String safeName = discovered.name.replace(';', ' ').replace('|', ' ').replace('~', ' ');
            data.append(safeName).append('~')
                    .append(saved.firstLocationDiscoveryDay(player.getUuid(), discovered.id));
            firstJourneyEntry = false;
        }
        data.append(';');
        boolean firstKnownLocation = true;
        for (Location location : terrain.locations) {
            if (!saved.hasDiscoveredLocation(player.getUuid(), location.id)) continue;
            if (!firstKnownLocation) data.append(',');
            data.append(location.id);
            firstKnownLocation = false;
        }
        data.append(';');
        var characterSheet = saved.characterSheet(player.getUuid());
        String raceName = characterSheet.getString("race");
        String className = characterSheet.getString("class");
        String subclassName = characterSheet.getString("subclass");
        var professionalSkills = characterSheet.getCompound("professional_skills");
        int skillCount = Math.min(3, Math.max(0, professionalSkills.getInt("skill_count")));
        StringBuilder skillSummary = new StringBuilder();
        for (int i = 0; i < skillCount; i++) {
            if (i > 0) skillSummary.append(" · ");
            skillSummary.append(professionalSkills.getString("skill_" + i));
        }
        int baseHealth = VerdenWorldMod.rpgCanon()
                .calculateHealth(raceName, className, 1, 0).orElse(-1);
        data.append(';').append(raceName.replace(';', ' '))
                .append(';').append(className.replace(';', ' '))
                .append(';').append(subclassName.replace(';', ' '))
                .append(';').append(skillSummary.toString().replace(';', ' '))
                .append(';').append(baseHealth);
        ServerPlayNetworking.send(player, new VerdenPanelPayload(data.toString(),
                Math.max(0, Math.min(7, initialTab))));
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
