package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.MarketVendorPresencePolicy;
import io.github.lukvi.verdenworld.core.WalkableTargetResolver;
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

/**
 * Comerciantes físicos nas praças de mercado de Flerin, Veroogh, Jord e Villaes.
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
                int minuteOfDay = MarketVendorCatalog.minuteOfDay(world.getTimeOfDay());
                if (!MarketVendorCatalog.isOpenAt(minuteOfDay)) {
                    serverPlayer.sendMessage(Text.translatable("message.verden_world.market_closed"), true);
                    return ActionResult.SUCCESS;
                }
                // Clique abre a banca; agachado, o mercado regional de antes.
                if (!serverPlayer.isSneaking() && hand == Hand.MAIN_HAND) {
                    stock(resident);
                    ShopTradeService.open(serverPlayer, resident, "");
                } else if (serverPlayer.isSneaking()) {
                    serverPlayer.sendMessage(Text.translatable(
                            "dialogue.verden_world.market_vendor.greeting"), false);
                    VerdenCommands.sendPanel(serverPlayer, 2);
                }
            }
            return ActionResult.SUCCESS;
        });
    }

    /** O que cada banca vende, na ordem das bancas da praça. */
    private static final String[][] GOODS = {{"BAKERY", "Banca de Pães"}, {"GREENGROCER", "Banca de Frutas"},
            {"BUTCHER", "Banca de Carnes"}, {"FISH", "Banca de Peixes"}, {"SPICES", "Banca de Temperos"},
            {"GROCER", "Banca de Mantimentos"}};

    private static void stock(VerdenResidentEntity vendor) {
        if (vendor.getCommandTags().stream().anyMatch(t -> t.startsWith(ShopTradeService.TRADE))) return;
        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            if (!vendor.getCommandTags().contains(stall.tag())) continue;
            String[] goods = GOODS[stall.index() % GOODS.length];
            vendor.addCommandTag(ShopTradeService.TOWN + stall.locationId());
            vendor.addCommandTag(ShopTradeService.TRADE + goods[0]);
            vendor.addCommandTag(ShopTradeService.SIGN + goods[1]);
            return;
        }
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || !MarketVendorCatalog.shouldUpdateAttention(world.getTime())
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        int minuteOfDay = MarketVendorCatalog.minuteOfDay(world.getTimeOfDay());
        boolean marketOpen = MarketVendorCatalog.isOpenAt(minuteOfDay);

        for (MarketVendorCatalog.Stall stall : MarketVendorCatalog.stalls()) {
            Location location = VerdenWorldMod.terrain().byId.get(stall.locationId());
            if (location == null || location.pending) continue;
            int x = location.x + stall.xOffset();
            int z = location.z + stall.zOffset();
            boolean playerNearby = world.getPlayers().stream().anyMatch(player ->
                    MarketVendorPresencePolicy.countsAsNearbyCustomer(
                            player.isSpectator(),
                            player.getX() - (x + 0.5),
                            player.getZ() - (z + 0.5)));
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;

            String stallTag = stall.tag();
            Box area = new Box(x - 4, world.getBottomY(), z - 4,
                    x + 4, world.getTopY(), z + 4);
            var existingVendors = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                    resident -> resident.isAlive() && resident.getCommandTags().contains(stallTag))
                    .stream()
                    .sorted((left, right) -> MarketVendorPresencePolicy.compareKeeperPriority(
                            left.squaredDistanceTo(x + 0.5, left.getY(), z + 0.5),
                            left.getUuid().toString(),
                            right.squaredDistanceTo(x + 0.5, right.getY(), z + 0.5),
                            right.getUuid().toString()))
                    .toList();
            if (!existingVendors.isEmpty()) {
                VerdenResidentEntity existing = existingVendors.get(0);
                for (int index = 0; index < existingVendors.size(); index++) {
                    VerdenResidentEntity candidate = existingVendors.get(index);
                    if (!MarketVendorPresencePolicy.shouldKeepVendorEntity(
                            marketOpen, playerNearby, index > 0)) {
                        candidate.discard();
                    }
                }
                if (!MarketVendorPresencePolicy.shouldKeepPresent(marketOpen, playerNearby)) {
                    continue;
                }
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
            if (!MarketVendorPresencePolicy.shouldKeepPresent(marketOpen, playerNearby)
                    || !MarketVendorCatalog.shouldRefreshStalls(world.getTime())) continue;
            BlockPos feet = findVendorSpawnPosition(world, x, z);
            if (feet == null) continue;
            int y = feet.getY();

            VerdenResidentEntity vendor = VerdenWorldMod.RESIDENT.create(world);
            if (vendor == null) continue;
            vendor.assignProfile(ResidentProfile.MARKET_VENDOR);
            vendor.assignIdentity(location.id);
            vendor.addCommandTag("verden_market_vendor");
            vendor.addCommandTag(stallTag);
            vendor.setCustomName(Text.translatable("entity.verden_world.market_vendor", Text.literal(location.name)));
            vendor.setCustomNameVisible(true);
            vendor.setAiDisabled(true);
            vendor.refreshPositionAndAngles(feet.getX() + 0.5, y, feet.getZ() + 0.5, 180.0F, 0.0F);
            if (world.isSpaceEmpty(vendor) && world.spawnEntity(vendor)) {
                VerdenWorldMod.LOG.debug("Mercador de gameplay criado em {} na banca {}",
                        location.name, stall.index() + 1);
            } else {
                // Uma entidade criada mas rejeitada por colisão/inserção não pode
                // permanecer no mundo como entidade órfã nem acumular tentativas.
                vendor.discard();
            }
        }
    }

    /**
     * A banca pode estar parcialmente ocupada por decoração ou por outro NPC.
     * Procura um piso seguro próximo sem carregar chunks e sem abandonar a banca
     * inteira por causa de um único bloco inválido.
     */
    private static BlockPos findVendorSpawnPosition(ServerWorld world, int targetX, int targetZ) {
        var offset = WalkableTargetResolver.nearest(targetX, targetZ, 4, (candidateX, candidateZ) -> {
            if (!world.getChunkManager().isChunkLoaded(candidateX >> 4, candidateZ >> 4)) return false;
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, candidateX, candidateZ);
            BlockPos feet = new BlockPos(candidateX, y, candidateZ);
            BlockPos head = feet.up();
            return world.getBlockState(feet).isAir() && world.getBlockState(head).isAir()
                    && world.getFluidState(feet).isEmpty() && world.getFluidState(head).isEmpty()
                    && ResidentPopulationService.isSafeResidentGround(world, feet.down());
        });
        return offset == null ? null : new BlockPos(offset.x(),
                world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, offset.x(), offset.z()), offset.z());
    }
}
