package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.GossipPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.GossipState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Os moradores lembram e comentam: cumprimentam conforme o que você fez, cochicham quando você passa
 * e levam o assunto para a mesa da taverna.
 */
public final class GossipService {
    private static final int MUTTER_GAP = 600;
    private static final Map<UUID, Long> MUTTERED = new HashMap<>();

    /** Um assunto escolhido: o boato e o nome da cidade, vazio se foi aqui. */
    record Topic(GossipState.Rumor rumor, String where) { }

    private GossipService() { }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> MUTTERED.clear());
        ServerTickEvents.END_WORLD_TICK.register(GossipService::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            // Soco em briga de taverna ou no batedor de carteira não é agressão.
            if (player instanceof ServerPlayerEntity server && !server.isSpectator()
                    && entity instanceof VerdenResidentEntity resident && !resident.isInvulnerable()
                    && !resident.isIntroductionCrowd() && !PartyService.inParty(resident)
                    && !TavernLifeService.brawlTarget(resident)
                    && !resident.getCommandTags().contains(BountyService.HUNTER)) {
                remember(server, resident, GossipPolicy.Deed.ATTACK);
                record(server, resident.getBlockPos(), GossipPolicy.Deed.ATTACK);
                server.getServerWorld().spawnParticles(ParticleTypes.ANGRY_VILLAGER, resident.getX(),
                        resident.getY() + 2.0, resident.getZ(), 4, 0.3, 0.2, 0.3, 0.0);
                resident.say("Ei! Socorro!", 50);
            }
            return ActionResult.PASS;
        });
    }

    private static long day(ServerWorld world) {
        return world.getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    private static Location town(BlockPos pos) {
        Location nearest = null;
        double best = 900.0 * 900.0;
        for (Location candidate : VerdenWorldMod.terrain().locations) {
            if (candidate.pending || !candidate.isSettlement()) continue;
            double dx = candidate.x - pos.getX(), dz = candidate.z - pos.getZ(), distance = dx * dx + dz * dz;
            if (distance < best) {
                best = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    /** O feito cai na boca do povo da cidade mais próxima; no meio do mato ninguém viu. */
    static void record(ServerPlayerEntity player, BlockPos where, GossipPolicy.Deed deed) {
        Location town = town(where);
        if (town == null) return;
        GossipState.get(player.getServerWorld()).rumor(player.getUuid(), player.getGameProfile().getName(),
                town.id, deed, day(player.getServerWorld()));
    }

    static void remember(ServerPlayerEntity player, VerdenResidentEntity resident, GossipPolicy.Deed deed) {
        GossipState.get(player.getServerWorld()).remember(resident.getUuid(), player.getUuid(), deed,
                day(player.getServerWorld()));
    }

    /** O assunto mais quente que se conhece em {@code here} sobre um destes jogadores. */
    static Topic topic(ServerWorld world, BlockPos here, java.util.Collection<UUID> players) {
        Location town = town(here);
        if (town == null) return null;
        long today = day(world);
        Topic best = null;
        int score = Integer.MIN_VALUE;
        for (GossipState.Rumor rumor : GossipState.get(world).rumors) {
            if (!players.contains(rumor.player())) continue;
            Location origin = VerdenWorldMod.terrain().locations.stream()
                    .filter(place -> place.id.equals(rumor.town())).findFirst().orElse(null);
            if (origin == null) continue;
            boolean local = origin.id.equals(town.id);
            double distance = local ? 0 : Math.max(1.0, Math.hypot(origin.x - town.x, origin.z - town.z));
            long age = today - rumor.day();
            if (!GossipPolicy.known(rumor.deed(), age, distance)) continue;
            int value = GossipPolicy.score(rumor.deed(), age, rumor.times());
            if (value > score) {
                score = value;
                best = new Topic(rumor, local ? "" : origin.name);
            }
        }
        return best;
    }

    /** A frase a mais no cumprimento; vazia quando o morador não tem nada a comentar. */
    static String greeting(ServerPlayerEntity player, VerdenResidentEntity resident) {
        long today = day(player.getServerWorld());
        for (GossipState.Memory memory : GossipState.get(player.getServerWorld()).memories) {
            if (memory.resident().equals(resident.getUuid()) && memory.player().equals(player.getUuid())
                    && today - memory.day() < GossipPolicy.PERSONAL_DAYS)
                return GossipPolicy.personal(memory.deed());
        }
        // Depois, o que alguém da casa viveu com o jogador.
        var family = io.github.lukvi.verdenworld.player.FamilyState.get(player.getServerWorld()).of(resident.getUuid());
        if (family != null)
            for (GossipState.Memory memory : GossipState.get(player.getServerWorld()).memories) {
                if (!memory.player().equals(player.getUuid()) || today - memory.day() >= GossipPolicy.PERSONAL_DAYS)
                    continue;
                for (var kin : family.members) {
                    if (!kin.id().equals(memory.resident())) continue;
                    String line = io.github.lukvi.verdenworld.core.FamilyPolicy.kinMemory(memory.deed(),
                            io.github.lukvi.verdenworld.core.FamilyPolicy.first(kin.name()));
                    if (!line.isEmpty()) return line;
                }
            }
        Topic topic = topic(player.getServerWorld(), resident.getBlockPos(), List.of(player.getUuid()));
        return topic == null ? "" : GossipPolicy.greeting(topic.rumor().deed(), topic.where());
    }

    /** De vez em quando, alguém na rua comenta baixinho quando o jogador passa. */
    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % 80 != 0 || world.getServer().getOverworld() != world) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isInvisible() || MUTTERED.getOrDefault(player.getUuid(), 0L) > now
                    || world.getRandom().nextInt(3) != 0) continue;
            Topic topic = topic(world, player.getBlockPos(), List.of(player.getUuid()));
            if (topic == null) continue;
            world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(9.0, 3.0, 9.0),
                            r -> r.isAlive() && !r.isSleeping() && !r.isBaby() && !r.isIntroductionCrowd()
                                    && r.getSpeech().isEmpty() && !PartyService.inParty(r)
                                    && !TavernLifeService.fighting(r.getUuid()) && r.canSee(player)).stream()
                    .findAny().ifPresent(resident -> {
                        resident.getLookControl().lookAt(player, 30.0F, 30.0F);
                        resident.say(GossipPolicy.mutter(topic.rumor().deed(), topic.rumor().name(),
                                world.getRandom().nextInt(1000)), 70);
                        MUTTERED.put(player.getUuid(), now + MUTTER_GAP);
                    });
        }
    }
}
