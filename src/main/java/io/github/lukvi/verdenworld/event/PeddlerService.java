package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.MarketVendorCatalog;
import io.github.lukvi.verdenworld.core.PeddlerPolicy;
import io.github.lukvi.verdenworld.core.WalkableTargetResolver;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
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
 * Mascates: comerciantes a céu aberto, de dia, nos povoados que não têm banca de praça. Clique abre a
 * mercadoria; agachado, só conversa. São adaptação de gameplay, sem nome próprio.
 */
public final class PeddlerService {
    static final String TAG = "verden_mascate";
    private static final String MARK = "verden_mascate_";

    private PeddlerService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(PeddlerService::tick);
        UseEntityCallback.EVENT.register((player, world, hand, target, hit) -> {
            if (!(target instanceof VerdenResidentEntity peddler) || !peddler.getCommandTags().contains(TAG))
                return ActionResult.PASS;
            if (world.isClient || hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity server))
                return ActionResult.SUCCESS;
            if (server.isSneaking()) ResidentDialogueService.open(server, peddler);
            else ShopTradeService.open(server, peddler, "");
            return ActionResult.SUCCESS;
        });
    }

    private static void tick(ServerWorld world) {
        if (world.getTime() % 100L != 60L || world.getRegistryKey() != World.OVERWORLD
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        boolean open = MarketVendorCatalog.isOpenAt(MarketVendorCatalog.minuteOfDay(world.getTimeOfDay()));
        for (Location town : VerdenWorldMod.terrain().locations) {
            if (!PeddlerPolicy.visits(town)) continue;
            if (world.getPlayers().stream().noneMatch(p -> !p.isSpectator()
                    && Math.abs(p.getX() - town.x) < 96 && Math.abs(p.getZ() - town.z) < 96)) continue;
            List<PeddlerPolicy.Ware> wares = PeddlerPolicy.wares(town);
            for (int i = 0; i < wares.size(); i++) place(world, town, i, wares.get(i), open);
        }
    }

    private static void place(ServerWorld world, Location town, int index, PeddlerPolicy.Ware ware, boolean open) {
        // Espalhados em volta do centro; cada um procura chão livre a céu aberto.
        int x = town.x + new int[] {9, -11, 3}[index], z = town.z + new int[] {7, 5, -12}[index];
        if (!world.shouldTickEntity(new BlockPos(x, 64, z))) return;
        String mark = MARK + town.id + "_" + index;
        List<? extends VerdenResidentEntity> found = world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                new Box(x - 20, world.getBottomY(), z - 20, x + 20, world.getTopY(), z + 20),
                r -> r.isAlive() && r.getCommandTags().contains(mark));
        for (int i = open ? 1 : 0; i < found.size(); i++) found.get(i).discard();
        if (!open || !found.isEmpty()) return;
        var spot = WalkableTargetResolver.nearest(x, z, 12, (cx, cz) -> {
            if (!world.getChunkManager().isChunkLoaded(cx >> 4, cz >> 4)) return false;
            BlockPos feet = new BlockPos(cx, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, cx, cz), cz);
            // Nada de telhado nem água: o chão tem de estar na altura da rua.
            return Math.abs(feet.getY() - VerdenWorldMod.terrain().sample(cx, cz).surface - 1) <= 2
                    && world.getFluidState(feet.down()).isEmpty() && world.getFluidState(feet).isEmpty()
                    && world.getBlockState(feet).isAir() && world.getBlockState(feet.up()).isAir()
                    && ResidentPopulationService.isSafeResidentGround(world, feet.down());
        });
        if (spot == null) return;
        VerdenResidentEntity peddler = VerdenWorldMod.RESIDENT.create(world);
        if (peddler == null) return;
        BlockPos feet = new BlockPos(spot.x(),
                world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, spot.x(), spot.z()), spot.z());
        peddler.assignProfile(ResidentProfile.ambientLocal(town.id, 40 + index));
        peddler.assignIdentity(town.id);
        peddler.setCustomName(Text.literal("Mascate · " + ware.sign()));
        peddler.setCustomNameVisible(true);
        peddler.setAiDisabled(true);
        peddler.addCommandTag(TAG);
        peddler.addCommandTag(mark);
        // Para o balcão de compra, o mascate vale como uma banca.
        peddler.addCommandTag("verden_market_vendor");
        peddler.addCommandTag(ShopTradeService.TOWN + town.id);
        peddler.addCommandTag(ShopTradeService.TRADE + ware.trade());
        peddler.addCommandTag(ShopTradeService.SIGN + ware.sign());
        peddler.refreshPositionAndAngles(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D, 180.0F, 0.0F);
        if (!world.isSpaceEmpty(peddler) || !world.spawnEntity(peddler)) peddler.discard();
    }
}
