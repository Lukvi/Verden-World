package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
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
    private record MarketSite(String locationId, int[][] vendorOffsets) { }

    private static final List<MarketSite> MARKETS = List.of(
            new MarketSite("flerin", new int[][]{{213, 56}, {257, 56}, {235, 103}}),
            new MarketSite("veroogh", new int[][]{{-117, 96}, {-105, 96}, {-93, 96}}),
            new MarketSite("jord", new int[][]{{-158, 111}, {-145, 111}, {-132, 111}})
    );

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
                serverPlayer.sendMessage(Text.literal(
                        "O mercador apresenta o estoque e os preços da região."), true);
                VerdenCommands.sendPanel(serverPlayer, 2);
            }
            return ActionResult.SUCCESS;
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 100L != 0L
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        if (world.getPlayers().isEmpty()) return;

        for (MarketSite site : MARKETS) {
            Location location = VerdenWorldMod.terrain().byId.get(site.locationId());
            if (location == null || location.pending) continue;
            for (int index = 0; index < site.vendorOffsets().length; index++) {
                int x = location.x + site.vendorOffsets()[index][0];
                int z = location.z + site.vendorOffsets()[index][1];
                if (world.getPlayers().stream().noneMatch(player -> {
                    double dx = player.getX() - (x + 0.5);
                    double dz = player.getZ() - (z + 0.5);
                    return dx * dx + dz * dz <= 144.0 * 144.0;
                })) continue;

                String stallTag = "verden_market_vendor_" + site.locationId() + "_" + index;
                Box area = new Box(x - 4, world.getBottomY(), z - 4,
                        x + 4, world.getTopY(), z + 4);
                VerdenResidentEntity existing = world.getEntitiesByType(VerdenWorldMod.RESIDENT, area,
                        resident -> resident.isAlive() && resident.getCommandTags().contains(stallTag))
                        .stream().findFirst().orElse(null);
                if (existing != null) {
                    if (world.getTime() % 200L == 0L) existing.swingHand(Hand.MAIN_HAND);
                    continue;
                }

                if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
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
                            location.name, index + 1);
                }
            }
        }
    }
}
