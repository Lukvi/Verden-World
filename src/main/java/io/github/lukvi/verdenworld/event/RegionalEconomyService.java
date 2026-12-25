package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.entity.ResidentPopulationCatalog.Entry;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketQuote;
import io.github.lukvi.verdenworld.core.RegionalEconomyPolicy;
import io.github.lukvi.verdenworld.core.RegionalMarket;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Liquida a produção e o consumo regionais uma vez por dia, sem carregar chunks. */
public final class RegionalEconomyService {
    private static final int MAX_CATCH_UP_DAYS = 28;
    private RegionalEconomyService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(RegionalEconomyService::tick);
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD
                || Math.floorMod(world.getTime(), VerdenCalendar.TICKS_PER_DAY) != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;

        long currentDay = VerdenCalendar.atWorldTicks(
                PlayerProgressState.persistentWorldTime(world)).dayOfWorld();
        PlayerProgressState state = PlayerProgressState.get(world);
        long lastDay = state.lastRegionalEconomyDay();
        if (currentDay <= lastDay) return;
        long firstDay = lastDay == 0L ? currentDay
                : Math.max(lastDay + 1L, currentDay - MAX_CATCH_UP_DAYS + 1L);

        Map<String, List<Location>> regions = new LinkedHashMap<>();
        for (Location location : VerdenWorldMod.terrain().locations) {
            if (location.pending || !location.isSettlement() || location.region == null
                    || location.region.isBlank()) continue;
            String region = location.region.trim().toLowerCase(Locale.ROOT);
            regions.computeIfAbsent(region, ignored -> new ArrayList<>()).add(location);
        }

        for (long day = firstDay; day <= currentDay; day++) {
            for (Map.Entry<String, List<Location>> entry : regions.entrySet()) {
                String region = entry.getKey();
                List<io.github.lukvi.verdenworld.core.WorldEvent> events =
                        state.worldEvents().activeOn(day, region);
                List<MarketQuote> baseline = RegionalMarket.snapshot(region, day, events);
                int settlementCount = entry.getValue().size();
                for (MarketQuote quote : baseline) {
                    int delta = RegionalEconomyPolicy.dailyNetChange(
                            quote.itemId(), settlementCount, events, day);
                    state.settleMarketStock(region, quote.itemId(), day, quote.stock(), delta);
                }
            }
            state.markRegionalEconomyDay(day);
        }
    }
}
