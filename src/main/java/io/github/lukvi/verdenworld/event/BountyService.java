package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CrimePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Caçadores de recompensa: fora das cidades, vão atrás de quem fugiu da prisão ou tem a cabeça cara.
 * Podem ser derrotados; se vencerem, entregam o preso à guarda.
 */
public final class BountyService {
    public static final String HUNTER = "verden_cacador";
    private static final int STEP = 10, WARNING = 600, REST = 12000, PURSE = 12;
    /** Distância de uma cidade a partir da qual a estrada é deles. */
    private static final double WILD = 220.0;

    private static final class Hunt {
        final List<UUID> hunters = new ArrayList<>();
        int exposed;
        long next, hit;
    }

    private static final Map<UUID, Hunt> HUNTS = new HashMap<>();

    private BountyService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(BountyService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> HUNTS.clear());
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof VerdenResidentEntity hunter && hunter.getCommandTags().contains(HUNTER)
                    && source.getAttacker() instanceof ServerPlayerEntity player) {
                hunter.dropStack(new ItemStack(VerdenWorldMod.MONTER, PURSE));
                player.sendMessage(Text.literal("§7Um caçador a menos. A bolsa dele ficou no chão."), true);
            }
        });
    }

    private static boolean wild(ServerPlayerEntity player) {
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            if (Math.hypot(place.x - player.getX(), place.z - player.getZ()) < WILD) return false;
        }
        return true;
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : List.copyOf(world.getPlayers())) {
            if (now % 200 == 0) sweep(world, player);
            boolean target = !player.isCreative() && !player.isSpectator() && !player.isDead()
                    && !PrisonService.jailed(player) && !CutsceneDirector.busy(player.getUuid())
                    && CrimePolicy.hunted(CrimeState.get(world).record(player.getUuid()).points(),
                    PrisonService.fugitive(player));
            Hunt hunt = HUNTS.get(player.getUuid());
            if (!target) {
                if (hunt != null) dismiss(world, hunt);
                continue;
            }
            if (hunt == null) HUNTS.put(player.getUuid(), hunt = new Hunt());
            if (hunt.hunters.isEmpty()) {
                if (now < hunt.next || !wild(player)) {
                    hunt.exposed = 0;
                } else if ((hunt.exposed += STEP) >= WARNING) {
                    hunt.exposed = 0;
                    ambush(world, player, hunt);
                }
            } else {
                chase(world, player, hunt, now);
            }
        }
    }

    private static void ambush(ServerWorld world, ServerPlayerEntity player, Hunt hunt) {
        for (int attempt = 0; attempt < 24 && hunt.hunters.size() < 2; attempt++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 14.0 + world.getRandom().nextInt(8);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * radius);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            for (int dy = 4; dy >= -4; dy--) {
                BlockPos feet = new BlockPos(x, player.getBlockY() + dy, z);
                if (!ShopLifeService.standable(world, feet) || !world.getFluidState(feet).isEmpty()) continue;
                VerdenResidentEntity hunter = VerdenWorldMod.RESIDENT.create(world);
                if (hunter == null) return;
                hunter.assignProfile(ResidentProfile.byId("traveler"));
                hunter.assignIdentity("jord");
                hunter.setCustomName(Text.literal("§cCaçador de recompensa"));
                hunter.equipStack(EquipmentSlot.MAINHAND, new ItemStack(hunt.hunters.isEmpty()
                        ? Items.IRON_SWORD : Items.IRON_AXE));
                hunter.addCommandTag(HUNTER);
                hunter.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, 0.0F, 0.0F);
                world.spawnEntity(hunter);
                hunt.hunters.add(hunter.getUuid());
                break;
            }
        }
        if (hunt.hunters.isEmpty()) return;
        if (world.getEntity(hunt.hunters.get(0)) instanceof VerdenResidentEntity leader)
            leader.say("Sua cabeça vale um bom dinheiro!", 80);
        player.sendMessage(Text.literal("§cCaçadores de recompensa encontraram você."), false);
    }

    private static void chase(ServerWorld world, ServerPlayerEntity player, Hunt hunt, long now) {
        VerdenResidentEntity closest = null;
        for (int i = hunt.hunters.size() - 1; i >= 0; i--) {
            if (!(world.getEntity(hunt.hunters.get(i)) instanceof VerdenResidentEntity hunter) || !hunter.isAlive()
                    || hunter.squaredDistanceTo(player) > 60.0 * 60.0) {
                var gone = world.getEntity(hunt.hunters.remove(i));
                if (gone != null && gone.isAlive()) gone.discard();
                continue;
            }
            hunter.getLookControl().lookAt(player, 30.0F, 30.0F);
            if (hunter.squaredDistanceTo(player) > 4.0)
                ShopLifeService.walk(hunter, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.80);
            if (closest == null || hunter.squaredDistanceTo(player) < closest.squaredDistanceTo(player))
                closest = hunter;
        }
        if (hunt.hunters.isEmpty()) {
            // Vencidos ou despistados: por um tempo ninguém tenta de novo.
            hunt.next = now + REST;
            return;
        }
        if (closest == null || closest.squaredDistanceTo(player) > 7.0 || now < hunt.hit) return;
        hunt.hit = now + 30;
        if (player.getHealth() <= 8.0F) {
            dismiss(world, hunt);
            hunt.next = now + REST;
            player.sendMessage(Text.literal("§cOs caçadores amarram você e entregam à guarda."), false);
            CrimeService.jail(player, CrimeState.get(world).record(player.getUuid()));
        } else {
            closest.swingHand(Hand.MAIN_HAND);
            player.damage(world.getDamageSources().mobAttack(closest), 3.0F);
        }
    }

    private static void dismiss(ServerWorld world, Hunt hunt) {
        for (UUID id : hunt.hunters) {
            var hunter = world.getEntity(id);
            if (hunter != null) hunter.discard();
        }
        hunt.hunters.clear();
        hunt.exposed = 0;
    }

    /** Caçadores que sobraram de outra sessão. */
    private static void sweep(ServerWorld world, ServerPlayerEntity player) {
        Set<UUID> active = new HashSet<>();
        for (Hunt hunt : HUNTS.values()) active.addAll(hunt.hunters);
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(player.getBlockPos()).expand(96.0),
                        r -> r.getCommandTags().contains(HUNTER) && !active.contains(r.getUuid()))
                .forEach(VerdenResidentEntity::discard);
    }
}
