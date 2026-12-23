package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import io.github.lukvi.verdenworld.world.VerdenCommands;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.List;

/**
 * Comerciantes físicos nas praças de mercado documentadas de Flerin, Veroogh e Jord.
 * A presença e o atendimento são adaptações de gameplay; as transações continuam
 * sendo validadas pelo mercado regional e pela aba Mundo do painel /verden.
 */
public final class MarketVendorService {
    private MarketVendorService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(MarketVendorService::tick);

        // O mesmo NPC abre diretamente a aba comercial do painel; não há uma segunda loja/UI.
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!(target instanceof VerdenResidentEntity resident)
                    || !ResidentProfile.MARKET_VENDOR.id().equals(resident.getProfileId())) {
                return ActionResult.PASS;
            }
            if (world.isClient) return ActionResult.SUCCESS;
            if (player instanceof ServerPlayerEntity serverPlayer) {
                long dayTime = Math.floorMod(world.getTimeOfDay(), 24000L);
                int minuteOfDay = (int) (dayTime * MarketVendorCatalog.MINUTES_PER_DAY / 24000L);
                if (!MarketVendorCatalog.isOpenAt(minuteOfDay)) {
                    serverPlayer.sendMessage(Text.literal(
                            "A banca está fechada. O mercado retorna às 06:00."), true);
                    return ActionResult.SUCCESS;
                }
                serverPlayer.sendMessage(Text.literal(
                        ResidentProfile.MARKET_VENDOR.firstGreeting()), false);
                VerdenCommands.sendPanel(serverPlayer, 2);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 100L != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        int minuteOfDay = (int) (Math.floorMod(world.getTimeOfDay(), 24000L)
                * MarketVendorCatalog.MINUTES_PER_DAY / 24000L);
        boolean marketOpen = MarketVendorCatalog.isOpenAt(minuteOfDay);

        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            Location location = VerdenWorldMod.terrain().byId.get(stall.locationId());
            if (location == null || location.pending) continue;
                int x = location.x + stall.xOffset();
                int z = location.z + stall.zOffset();
                boolean playerNearby = world.getPlayers().stream().anyMatch(player -> {
                    double dx = player.getX() - (x + 0.5);
                    double dz = player.getZ() - (z + 0.5);
                    return dx * dx + dz * dz <= 144.0 * 144.0;
                });
                if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

                String stallTag = stall.tag();
                Box area = new Box(x - 4, world.getBottomY(), z - 4,
                        x + 4, world.getTopY(), z + 4);
                VerdenResidentEntity existing = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                        resident -> resident.isAlive() && resident.getCommandTags().contains(stallTag))
                        .stream().findFirst().orElse(null);
                if (existing != null) {
                    if (!marketOpen) {
                        existing.discard();
                        continue;
                    }
                    if (!playerNearby) continue;
                    if (world.getTime() % 20L == 0L) {
                        var customer = world.getPlayers().stream()
                                .filter(player -> existing.squaredDistanceTo(player) <= 64.0D)
                                .min(java.util.Comparator.comparingDouble(existing::squaredDistanceTo))
                                .orElse(null);
                        if (customer != null) existing.getLookControl().lookAt(customer, 30.0F, 30.0F);
                    }
                    if (world.getTime() % 100L == 0L) existing.swingHand(Hand.MAIN_HAND);
                    continue;
                }

                // Bancas fechadas não mantêm comerciantes parados durante a noite.
                // A presença de jogador só é necessária para materializar a entidade.
                if (!marketOpen || !playerNearby) continue;
                int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos feet = new BlockPos(x, y, z);
                BlockPos head = feet.up();
                BlockPos floor = feet.down();
                if (!world.getBlockState(feet).isAir() || !world.getBlockState(head).isAir()
                        || !world.getFluidState(feet).isEmpty() || !world.getFluidState(head).isEmpty()
                        || !world.getBlockState(floor).isSolidBlock(world, floor)) continue;

                VerdenResidentEntity vendor = VerdenWorldMod.RESIDENT.create(world);
                if (vendor == null) continue;
                vendor.assignProfile(ResidentProfile.MARKET_VENDOR);
                vendor.assignIdentity(location.id);
                vendor.addCommandTag("verden_market_vendor");
                vendor.addCommandTag(stallTag);
                vendor.setCustomName(Text.literal("Mercador de " + location.name));
                vendor.setCustomNameVisible(true);
                vendor.setAiDisabled(true);
                vendor.refreshPositionAndAngles(x + 0.5, y, z + 0.5, 180.0F, 0.0F);
                if (world.isSpaceEmpty(vendor) && world.spawnEntity(vendor)) {
                    VerdenWorldMod.LOG.debug("Mercador de gameplay criado em {} na banca {}",
                            location.name, stall.index() + 1);
                }
        }
    }
}
