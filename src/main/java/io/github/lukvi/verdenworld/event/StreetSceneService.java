package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.EventPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.StreetScene;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Vida de rua: perto do jogador, moradores param para conversar, discutem, ouvem um músico
 * ou o pregoeiro. Quem está numa cena fica marcado e a rotina não o puxa embora.
 */
public final class StreetSceneService {
    public static final String BUSY = "verden_cena";
    private static final int STEP = 5, NEW_EVERY = 100, GATHER = 240, LINE = 60, MUSIC_TICKS = 800;
    private static final int PER_PLAYER = 2;
    /** Melodia própria, em semitons acima do fá sustenido do bloco musical. */
    private static final int[] TUNE = {5, 9, 12, 9, 14, 12, 9, 7, 5, 7, 9, 5, 7, 2, 5, 5};

    private static final class Scene {
        StreetScene.Kind kind;
        final List<UUID> cast = new ArrayList<>();
        final List<BlockPos> spots = new ArrayList<>();
        List<String> lines = List.of();
        BlockPos center;
        long born, started = -1;
        int line, note;
        boolean tipped;
        ItemStack held = ItemStack.EMPTY;
    }

    private static final List<Scene> SCENES = new ArrayList<>();

    private StreetSceneService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(StreetSceneService::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            for (ServerWorld world : server.getWorlds()) SCENES.forEach(scene -> finish(world, scene));
            SCENES.clear();
        });
        // Quem é chamado ou agredido sai da cena.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world instanceof ServerWorld server) interrupt(server, entity.getUuid());
            return ActionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(world instanceof ServerWorld server) || hand != Hand.MAIN_HAND) return ActionResult.PASS;
            // O pregoeiro não para a cena: abre a Crônica de quem perguntou.
            if (player instanceof ServerPlayerEntity asking && crying(entity.getUuid())) {
                ChronicleService.open(asking);
                return ActionResult.SUCCESS;
            }
            interrupt(server, entity.getUuid());
            return ActionResult.PASS;
        });
    }

    private static boolean crying(UUID who) {
        for (Scene scene : SCENES)
            if (scene.kind == StreetScene.Kind.CRIER && !scene.cast.isEmpty() && scene.cast.get(0).equals(who))
                return true;
        return false;
    }

    private static void interrupt(ServerWorld world, UUID who) {
        SCENES.removeIf(scene -> {
            if (!scene.cast.contains(who)) return false;
            finish(world, scene);
            return true;
        });
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        SCENES.removeIf(scene -> {
            if (play(world, scene, now)) return false;
            finish(world, scene);
            return true;
        });
        if (now % NEW_EVERY != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator()) continue;
            sweep(world, player);
            long near = SCENES.stream().filter(s -> s.center.getSquaredDistance(player.getBlockPos()) < 48 * 48).count();
            if (near < PER_PLAYER) begin(world, player, now);
        }
    }

    /** Etiquetas salvas de outra sessão não podem prender um morador para sempre. */
    private static void sweep(ServerWorld world, ServerPlayerEntity player) {
        Set<UUID> active = new HashSet<>();
        SCENES.forEach(scene -> active.addAll(scene.cast));
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(64.0, 16.0, 64.0),
                        r -> r.getCommandTags().contains(BUSY) && !active.contains(r.getUuid())
                                && !r.getCommandTags().contains(GateService.CARRIER) && !StreetEventService.holds(r.getUuid()))
                .forEach(r -> r.getCommandTags().remove(BUSY));
    }

    private static Location town(BlockPos pos) {
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            int extent = PopulationPolicy.extent(place.isCapital(), place.kind);
            if (Math.abs(place.x - pos.getX()) <= extent && Math.abs(place.z - pos.getZ()) <= extent) return place;
        }
        return null;
    }

    private static void begin(ServerWorld world, ServerPlayerEntity player, long now) {
        Location town = town(player.getBlockPos());
        if (town == null) return;
        List<VerdenResidentEntity> free = new ArrayList<>(world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                player.getBoundingBox().expand(32.0, 8.0, 32.0),
                r -> !r.getCommandTags().contains(BUSY) && world.isSkyVisible(r.getBlockPos().up())
                        && ShopLifeService.free(r, now)));
        if (free.isEmpty()) return;
        boolean square = Math.hypot(player.getX() - town.x, player.getZ() - town.z) < 48.0;
        StreetScene.Kind kind = StreetScene.pick(world.getTimeOfDay(), world.isRaining(), free.size(), square,
                world.getRandom().nextInt(1000));
        if (kind == null || SCENES.stream().anyMatch(s -> s.kind == kind && kind != StreetScene.Kind.CHAT
                && s.center.getSquaredDistance(player.getBlockPos()) < 96 * 96)) return;

        VerdenResidentEntity lead = free.remove(world.getRandom().nextInt(free.size()));
        Scene scene = new Scene();
        scene.kind = kind;
        scene.born = now;
        scene.center = lead.getBlockPos();
        scene.cast.add(lead.getUuid());
        scene.spots.add(scene.center);
        int wanted = switch (kind) { case CHAT, QUARREL -> 1; case MUSIC -> 3; case CRIER -> 4; };
        int[][] ring = {{2, 0}, {0, 2}, {-2, 0}, {0, -2}, {2, 2}, {-2, 2}};
        free.sort(java.util.Comparator.comparingDouble(r -> r.squaredDistanceTo(lead)));
        int slot = world.getRandom().nextInt(ring.length);
        for (VerdenResidentEntity other : free) {
            if (scene.cast.size() > wanted || other.squaredDistanceTo(lead) > 20 * 20) break;
            BlockPos spot = null;
            for (int i = 0; i < ring.length && spot == null; i++, slot++) {
                BlockPos at = scene.center.add(ring[slot % ring.length][0], 0, ring[slot % ring.length][1]);
                if (ShopLifeService.standable(world, at) && !scene.spots.contains(at)) spot = at;
            }
            if (spot == null) break;
            scene.cast.add(other.getUuid());
            scene.spots.add(spot);
        }
        if (scene.cast.size() < (kind == StreetScene.Kind.MUSIC || kind == StreetScene.Kind.CRIER ? 1 : 2)) return;

        CrimeState crimes = CrimeState.get(world);
        List<String> names = crimes.wantedIn(town.id).stream().map(CrimeState.Wanted::name)
                .filter(n -> !n.isEmpty()).toList();
        int roll = world.getRandom().nextInt(10000);
        if (kind == StreetScene.Kind.CHAT)
            scene.lines = StreetScene.chat(world.getTimeOfDay(), world.isRaining(),
                    names.isEmpty() ? "" : names.get(0), roll);
        else if (kind == StreetScene.Kind.QUARREL) scene.lines = StreetScene.quarrel(roll);
        else if (kind == StreetScene.Kind.CRIER) {
            List<String> news = new ArrayList<>(StreetEventService.headlines(town.id));
            PlayerProgressState.get(world).worldEvents()
                    .activeOn(world.getTimeOfDay() / 24000L, town.region.toLowerCase(Locale.ROOT))
                    .forEach(event -> news.add(event.title()));
            scene.lines = new ArrayList<>(StreetScene.news(town.name, names, news, roll));
            if (EventPolicy.tourneyDay(world.getTimeOfDay() / 24000L)
                    && EventPolicy.tourneyHours(world.getTimeOfDay()))
                scene.lines.add(0, "Hoje é dia de torneio! Três lutas, e o vencedor leva a bolsa!");
            scene.lines.add("Quer saber o que se conta de você? É só me perguntar.");
        }
        for (UUID id : scene.cast)
            if (world.getEntity(id) instanceof VerdenResidentEntity actor) actor.addCommandTag(BUSY);
        if (kind == StreetScene.Kind.MUSIC) {
            scene.held = lead.getMainHandStack().copy();
            lead.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.GOAT_HORN));
        }
        SCENES.add(scene);
    }

    /** Avança a cena; false quando ela acabou ou não pode continuar. */
    private static boolean play(ServerWorld world, Scene scene, long now) {
        List<VerdenResidentEntity> cast = new ArrayList<>();
        for (UUID id : scene.cast) {
            if (!(world.getEntity(id) instanceof VerdenResidentEntity actor) || !actor.isAlive()
                    || actor.isSleeping()) return false;
            cast.add(actor);
        }
        VerdenResidentEntity lead = cast.get(0);
        boolean ready = true;
        for (int i = 0; i < cast.size(); i++) {
            BlockPos spot = scene.spots.get(i);
            VerdenResidentEntity actor = cast.get(i);
            if (actor.squaredDistanceTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5) > 3.0) {
                ready = false;
                if (scene.started < 0) ShopLifeService.walk(actor, spot.getX(), spot.getY(), spot.getZ(), 0.6);
            } else {
                actor.getNavigation().stop();
                face(actor, i == 0 ? (cast.size() > 1 ? cast.get(1) : null) : lead);
            }
        }
        if (scene.started < 0) {
            if (!ready) return now - scene.born < GATHER;
            scene.started = now;
        }
        long age = now - scene.started;
        if (scene.kind == StreetScene.Kind.MUSIC) return music(world, scene, cast, age);
        if (age < (long) scene.line * LINE) return true;
        if (scene.line >= scene.lines.size()) return false;
        boolean crier = scene.kind == StreetScene.Kind.CRIER;
        VerdenResidentEntity speaker = crier ? lead : cast.get(scene.line % 2);
        speaker.say(scene.lines.get(scene.line), LINE - 5);
        speaker.swingHand(Hand.MAIN_HAND);
        if (scene.kind == StreetScene.Kind.QUARREL) {
            boolean peace = scene.line == scene.lines.size() - 1;
            particles(world, speaker, peace ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER, 3);
            sound(world, speaker, peace ? SoundEvents.ENTITY_VILLAGER_YES : SoundEvents.ENTITY_VILLAGER_NO, 1.0F);
        } else if (crier) {
            sound(world, speaker, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 0.8F);
        }
        scene.line++;
        return true;
    }

    private static boolean music(ServerWorld world, Scene scene, List<VerdenResidentEntity> cast, long age) {
        VerdenResidentEntity lead = cast.get(0);
        if (age >= MUSIC_TICKS) {
            lead.say("Obrigado, obrigado! Volto amanhã.", 50);
            return false;
        }
        if (age % 10 == 0) {
            int semitone = TUNE[scene.note++ % TUNE.length];
            sound(world, lead, SoundEvents.BLOCK_NOTE_BLOCK_FLUTE.value(),
                    (float) Math.pow(2.0, (semitone - 12) / 12.0));
            particles(world, lead, ParticleTypes.NOTE, 1);
        }
        // No meio da apresentação, a balada de quem está ouvindo.
        if (age >= 200 && age % 70 == 60) {
            List<String> verses = StreetEventService.ballad(world, lead);
            int verse = (int) ((age - 200) / 70);
            if (verse < verses.size()) lead.say(verses.get(verse), 65);
        }
        if (cast.size() > 1 && age % 120 == 60) {
            VerdenResidentEntity fan = cast.get(1 + (int) (age / 120 % (cast.size() - 1)));
            fan.say(age % 240 == 60 ? "Essa é das boas!" : "Toca mais uma!", 35);
            fan.swingHand(Hand.MAIN_HAND);
            particles(world, fan, ParticleTypes.HAPPY_VILLAGER, 3);
        }
        // Uma moeda jogada aos pés dele é agradecida uma vez.
        if (!scene.tipped)
            for (ItemEntity coin : world.getEntitiesByClass(ItemEntity.class, lead.getBoundingBox().expand(2.5),
                    e -> e.getStack().isOf(VerdenWorldMod.MONTER) && e.getItemAge() < 200)) {
                scene.tipped = true;
                coin.getStack().decrement(1);
                if (coin.getStack().isEmpty()) coin.discard();
                lead.say("Um Mønter! Que os bons ventos o acompanhem.", 60);
                particles(world, lead, ParticleTypes.HEART, 4);
                break;
            }
        return true;
    }

    private static void face(VerdenResidentEntity actor, VerdenResidentEntity other) {
        if (other == null) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-(other.getX() - actor.getX()), other.getZ() - actor.getZ()));
        actor.setYaw(yaw);
        actor.setBodyYaw(yaw);
        actor.setHeadYaw(yaw);
        actor.getLookControl().lookAt(other, 30.0F, 30.0F);
    }

    private static void particles(ServerWorld world, VerdenResidentEntity actor, ParticleEffect effect, int count) {
        world.spawnParticles(effect, actor.getX(), actor.getY() + 2.2, actor.getZ(), count, 0.25, 0.15, 0.25, 0.0);
    }

    private static void sound(ServerWorld world, VerdenResidentEntity actor,
                              net.minecraft.sound.SoundEvent sound, float pitch) {
        world.playSound(null, actor.getBlockPos(), sound, SoundCategory.NEUTRAL, 0.8F, pitch);
    }

    private static void finish(ServerWorld world, Scene scene) {
        for (int i = 0; i < scene.cast.size(); i++) {
            if (!(world.getEntity(scene.cast.get(i)) instanceof VerdenResidentEntity actor)) continue;
            actor.getCommandTags().remove(BUSY);
            if (i == 0 && scene.kind == StreetScene.Kind.MUSIC) actor.equipStack(EquipmentSlot.MAINHAND, scene.held);
        }
    }
}
