package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.GossipPolicy;
import io.github.lukvi.verdenworld.core.TavernLifePolicy;
import io.github.lukvi.verdenworld.core.TavernTalk;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.TavernSeatEntity;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.world.ShopSpots;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * O que acontece entre as mesas: conversas e negócios em balões, um encapuzado que vende o que não devia,
 * um batedor de carteira e, de vez em quando, uma briga com o salão inteiro.
 */
final class TavernLifeService {
    private static final String THIEF = "verden_ladrao";

    private static final class Talk {
        UUID[] pair;
        List<String> lines;
        TavernTalk.Kind kind;
        int next;
        long at;
    }

    private static final class Brawl {
        final Map<UUID, Integer> hits = new HashMap<>();
        final Map<UUID, Integer> playerHits = new HashMap<>();
        final Set<UUID> down = new HashSet<>();
        /** Jogadores que já bateram em alguém: viram alvo também. */
        final Set<UUID> players = new HashSet<>();
        final Map<UUID, Integer> knocked = new HashMap<>();
        UUID instigator;
        long until;
    }

    private static final class Thief {
        UUID entity, victim;
        int money;
        long until;
    }

    private static final Map<BlockPos, Talk> TALKS = new HashMap<>();
    private static final Map<BlockPos, Brawl> BRAWLS = new HashMap<>();
    private static final Map<BlockPos, Thief> THIEVES = new HashMap<>();
    /** Uma briga e um furto por noite em cada casa; batida afasta o encapuzado. */
    private static final Map<BlockPos, Long> FOUGHT = new HashMap<>(), ROBBED = new HashMap<>(), RAIDED = new HashMap<>();
    private static final Map<BlockPos, VerdenResidentEntity> KEEPERS = new HashMap<>();

    private TavernLifeService() { }

    static void clear() {
        TALKS.clear();
        BRAWLS.clear();
        THIEVES.clear();
        FOUGHT.clear();
        ROBBED.clear();
        RAIDED.clear();
        KEEPERS.clear();
    }

    static void forget(Set<BlockPos> seen) {
        TALKS.keySet().retainAll(seen);
        BRAWLS.keySet().retainAll(seen);
        KEEPERS.keySet().retainAll(seen);
    }

    static boolean brawling(BlockPos counter) {
        return BRAWLS.containsKey(counter);
    }

    /** Quem, se apanhar, é caso de briga de taverna ou de ladrão, não de agressão na rua. */
    static boolean brawlTarget(VerdenResidentEntity resident) {
        return resident.getCommandTags().contains(THIEF) || fighting(resident.getUuid())
                || KEEPERS.keySet().stream().anyMatch(counter ->
                        TavernNightService.patrons(counter).contains(resident.getUuid()));
    }

    static boolean fighting(UUID resident) {
        return BRAWLS.values().stream().anyMatch(brawl -> brawl.hits.containsKey(resident));
    }

    private static long night(ServerWorld world) {
        return TavernLifePolicy.night(world.getServer().getOverworld().getTimeOfDay());
    }

    static boolean dealerHere(ServerWorld world, BlockPos counter) {
        long night = night(world);
        int minute = io.github.lukvi.verdenworld.core.DailyRoutine.minuteOfDay(world.getTimeOfDay());
        return (minute >= 20 * 60 || minute < 2 * 60) && RAIDED.getOrDefault(counter, -1L) != night
                && TavernLifePolicy.dealerNight(counter.asLong(), night);
    }

    /** Depois de uma compra por baixo da mesa: às vezes a guarda aparece. */
    static boolean raid(ServerPlayerEntity player, VerdenResidentEntity dealer) {
        if (player.getAbilities().creativeMode
                || player.getRandom().nextInt(100) >= TavernLifePolicy.RAID_PERCENT) return false;
        BlockPos counter = null;
        for (var entry : KEEPERS.entrySet())
            if (dealer.getCommandTags().contains(ShopTradeService.HOUSE + entry.getKey().asLong()))
                counter = entry.getKey();
        if (counter != null) RAIDED.put(counter, night(player.getServerWorld()));
        int fine = Math.min(TavernLifePolicy.RAID_FINE, ShopTradeService.count(player, VerdenWorldMod.MONTER));
        ShopTradeService.remove(player, VerdenWorldMod.MONTER, fine);
        GossipService.record(player, dealer.getBlockPos(), GossipPolicy.Deed.RAID);
        sound(player.getServerWorld(), dealer.getBlockPos(), SoundEvents.BLOCK_BELL_USE, 1.0F, 1.2F);
        player.sendMessage(Text.literal("A guarda deu uma batida! Para não passar a noite preso, você deixa "
                + fine + " Monters na mão do sargento.").formatted(Formatting.RED), false);
        return true;
    }

    static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(entity instanceof VerdenResidentEntity thief) || !thief.getCommandTags().contains(THIEF))
                return ActionResult.PASS;
            if (world.isClient || !(player instanceof ServerPlayerEntity server) || hand != Hand.MAIN_HAND)
                return ActionResult.SUCCESS;
            recover(server, thief);
            return ActionResult.SUCCESS;
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof VerdenResidentEntity resident)
                    || !(entity.getWorld() instanceof ServerWorld world)
                    || source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) return true;
            ServerPlayerEntity player = source.getAttacker() instanceof ServerPlayerEntity p ? p : null;
            if (resident.getCommandTags().contains(THIEF)) {
                if (player != null) recover(player, resident);
                return false;
            }
            for (var entry : BRAWLS.entrySet())
                if (entry.getValue().hits.containsKey(resident.getUuid())) {
                    if (player != null) punch(world, entry.getKey(), entry.getValue(), player, resident);
                    return false;
                }
            for (BlockPos counter : KEEPERS.keySet()) {
                if (!TavernNightService.patrons(counter).contains(resident.getUuid())
                        || !resident.getBlockPos().isWithinDistance(counter, 12)) continue;
                // Bater num freguês é o jeito mais rápido de começar uma briga.
                if (player != null) start(world, counter, player, resident);
                return false;
            }
            // Quem está sempre na mesa e a música ficam fora de qualquer confusão.
            return resident.getCommandTags().stream().noneMatch(tag -> tag.startsWith(ShopTradeService.ROLE));
        });
    }

    static void run(ServerWorld world, ShopSpots.Shop shop, BlockPos counter, VerdenResidentEntity keeper,
                    int minute, long now) {
        if (keeper != null) KEEPERS.put(counter, keeper);
        else KEEPERS.remove(counter);
        thief(world, shop, counter, keeper != null, minute, now);
        Brawl brawl = BRAWLS.get(counter);
        if (brawl != null) {
            fight(world, counter, brawl, keeper, now);
            return;
        }
        if (keeper == null) return;
        talk(world, counter, now);
        boolean late = minute >= 21 * 60 || minute < 2 * 60;
        if (late && FOUGHT.getOrDefault(counter, -1L) != night(world) && seatedPatrons(world, counter).size()
                >= TavernLifePolicy.MIN_BRAWLERS && world.getRandom().nextInt(TavernLifePolicy.BRAWL_ODDS) == 0)
            start(world, counter, null, null);
    }

    private static List<VerdenResidentEntity> seatedPatrons(ServerWorld world, BlockPos counter) {
        List<VerdenResidentEntity> seated = new ArrayList<>();
        for (UUID id : TavernNightService.patrons(counter))
            if (world.getEntity(id) instanceof VerdenResidentEntity patron
                    && patron.getVehicle() instanceof TavernSeatEntity) seated.add(patron);
        return seated;
    }

    // ----- conversas e negócios -----

    private static void talk(ServerWorld world, BlockPos counter, long now) {
        Talk talk = TALKS.computeIfAbsent(counter, key -> new Talk());
        if (now < talk.at) return;
        if (talk.lines == null) {
            // Quem está sempre na mesa também conversa; assim há assunto de dia e em casa pequena.
            List<VerdenResidentEntity> seated = seatedPatrons(world, counter);
            seated.addAll(world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(12.0, 3.0, 12.0),
                    r -> r.isAlive() && r.getCommandTags().contains(ShopTradeService.HOUSE + counter.asLong())
                            && !r.getCommandTags().contains(ShopTradeService.ROLE + "contrabando")));
            talk.at = now + 40;
            if (seated.size() < 2) return;
            VerdenResidentEntity first = seated.get(world.getRandom().nextInt(seated.size()));
            VerdenResidentEntity second = seated.stream().filter(other -> other != first
                            && other.squaredDistanceTo(first) < 10 * 10)
                    .min(java.util.Comparator.comparingDouble(first::squaredDistanceTo)).orElse(null);
            if (second == null) return;
            talk.pair = new UUID[] {first.getUuid(), second.getUuid()};
            talk.kind = TavernTalk.kind(world.getRandom().nextInt(1000));
            talk.lines = TavernTalk.scene(talk.kind, world.getRandom().nextInt(1000));
            // Com alguém conhecido no salão, metade das conversas é sobre essa pessoa.
            GossipService.Topic topic = GossipService.topic(world, counter, world.getPlayers().stream()
                    .filter(p -> p.getBlockPos().isWithinDistance(counter, 14)).map(Entity::getUuid).toList());
            if (topic != null && world.getRandom().nextBoolean()) {
                talk.kind = TavernTalk.Kind.CHAT;
                talk.lines = GossipPolicy.talk(topic.rumor().deed(), topic.rumor().name(), topic.where());
            }
            talk.next = 0;
        }
        if (!(world.getEntity(talk.pair[talk.next % 2]) instanceof VerdenResidentEntity speaker)
                || !(world.getEntity(talk.pair[(talk.next + 1) % 2]) instanceof VerdenResidentEntity listener)) {
            talk.lines = null;
            return;
        }
        face(speaker, listener);
        face(listener, speaker);
        speaker.say(talk.lines.get(talk.next), 56);
        speaker.swingHand(Hand.MAIN_HAND);
        if (talk.kind == TavernTalk.Kind.SHADY)
            world.spawnParticles(ParticleTypes.SMOKE, speaker.getX(), speaker.getY() + 1.7, speaker.getZ(),
                    4, 0.2, 0.1, 0.2, 0.0);
        else sound(world, speaker.getBlockPos(), SoundEvents.ENTITY_VILLAGER_AMBIENT, 0.25F, 1.0F);
        talk.next++;
        talk.at = now + 60;
        if (talk.next < talk.lines.size()) return;
        if (talk.kind == TavernTalk.Kind.DEAL) {
            for (VerdenResidentEntity side : new VerdenResidentEntity[] {speaker, listener})
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, side.getX(), side.getY() + 2.0, side.getZ(),
                        5, 0.25, 0.2, 0.25, 0.0);
            sound(world, speaker.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4F, 0.7F);
        }
        talk.lines = null;
        talk.at = now + 60 + world.getRandom().nextInt(100);
    }

    private static void face(VerdenResidentEntity from, Entity to) {
        float yaw = (float) (MathHelper.atan2(to.getZ() - from.getZ(), to.getX() - from.getX())
                * MathHelper.DEGREES_PER_RADIAN) - 90.0F;
        from.setYaw(yaw);
        from.setHeadYaw(yaw);
        from.setBodyYaw(yaw);
    }

    // ----- briga de bar -----

    private static void start(ServerWorld world, BlockPos counter, ServerPlayerEntity instigator,
                              VerdenResidentEntity struck) {
        if (BRAWLS.containsKey(counter)) return;
        long now = world.getTime();
        Brawl brawl = new Brawl();
        brawl.until = now + TavernLifePolicy.BRAWL_TICKS;
        for (UUID id : TavernNightService.patrons(counter))
            if (world.getEntity(id) instanceof VerdenResidentEntity patron) brawl.hits.put(id, 0);
        // Quem estava por perto também entra.
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(10.0, 3.0, 10.0),
                        r -> ShopLifeService.free(r, now) && !r.hasVehicle() && !r.isInvulnerable()).stream()
                .limit(4).forEach(r -> {
                    r.addCommandTag(ShopLifeService.CUSTOMER);
                    brawl.hits.put(r.getUuid(), 0);
                });
        if (brawl.hits.size() < 2) return;
        BRAWLS.put(counter, brawl);
        FOUGHT.put(counter, night(world));
        TALKS.remove(counter);
        for (UUID id : brawl.hits.keySet())
            if (world.getEntity(id) instanceof VerdenResidentEntity fighter) {
                if (fighter.getVehicle() instanceof TavernSeatEntity) fighter.stopRiding();
                fighter.say("", 0);
            }
        VerdenResidentEntity first = struck;
        for (UUID id : brawl.hits.keySet())
            if (first == null && world.getEntity(id) instanceof VerdenResidentEntity fighter) first = fighter;
        if (first != null) first.say(TavernTalk.insult(world.getRandom().nextInt(1000)), 50);
        sound(world, counter, SoundEvents.BLOCK_GLASS_BREAK, 1.0F, 0.9F);
        announce(world, counter, Text.literal("⚔ Briga de taverna! ⚔").formatted(Formatting.GOLD, Formatting.BOLD));
        if (instigator != null && struck != null) {
            brawl.instigator = instigator.getUuid();
            punch(world, counter, brawl, instigator, struck);
        }
    }

    /** Um soco do jogador: ninguém perde vida, mas três derrubam. */
    private static void punch(ServerWorld world, BlockPos counter, Brawl brawl, ServerPlayerEntity player,
                              VerdenResidentEntity target) {
        if (brawl.down.contains(target.getUuid())) return;
        brawl.players.add(player.getUuid());
        impact(world, player, target, 0.45);
        int count = brawl.playerHits.merge(target.getUuid(), 1, Integer::sum);
        if (count >= TavernLifePolicy.PLAYER_KNOCKOUT) {
            knockOut(world, brawl, target);
            brawl.knocked.merge(player.getUuid(), 1, Integer::sum);
            announce(world, counter, Text.literal("Derrubados por você: " + brawl.knocked.get(player.getUuid()))
                    .formatted(Formatting.YELLOW));
        }
    }

    private static void impact(ServerWorld world, Entity from, Entity to, double push) {
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        double length = Math.max(0.2, Math.sqrt(dx * dx + dz * dz));
        to.addVelocity(dx / length * push, 0.18, dz / length * push);
        to.velocityModified = true;
        world.spawnParticles(ParticleTypes.CRIT, to.getX(), to.getY() + 1.5, to.getZ(), 6, 0.2, 0.2, 0.2, 0.1);
        sound(world, to.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 0.7F,
                0.9F + world.getRandom().nextFloat() * 0.3F);
    }

    private static void knockOut(ServerWorld world, Brawl brawl, VerdenResidentEntity fighter) {
        brawl.down.add(fighter.getUuid());
        fighter.getNavigation().stop();
        fighter.say("✦ " + TavernTalk.down(world.getRandom().nextInt(1000)) + " ✦",
                (int) Math.max(40, brawl.until - world.getTime()));
        fighter.setSneaking(true);
        sound(world, fighter.getBlockPos(), SoundEvents.ENTITY_VILLAGER_HURT, 0.8F, 0.8F);
    }

    private static void fight(ServerWorld world, BlockPos counter, Brawl brawl, VerdenResidentEntity keeper,
                              long now) {
        List<VerdenResidentEntity> standing = new ArrayList<>();
        for (UUID id : brawl.hits.keySet())
            if (!brawl.down.contains(id) && world.getEntity(id) instanceof VerdenResidentEntity fighter
                    && fighter.isAlive() && !PartyService.inParty(fighter)) standing.add(fighter);
        List<ServerPlayerEntity> players = new ArrayList<>();
        for (UUID id : brawl.players) {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(id);
            if (player != null && player.getServerWorld() == world && player.getBlockPos().isWithinDistance(counter, 14))
                players.add(player);
        }
        if (now >= brawl.until || keeper == null || standing.isEmpty()
                || (standing.size() == 1 && players.isEmpty())) {
            end(world, counter, brawl, keeper);
            return;
        }
        var random = world.getRandom();
        for (VerdenResidentEntity fighter : standing) {
            Entity target = null;
            double best = Double.MAX_VALUE;
            for (VerdenResidentEntity other : standing) {
                double distance = fighter.squaredDistanceTo(other);
                if (other != fighter && distance < best) {
                    best = distance;
                    target = other;
                }
            }
            for (ServerPlayerEntity player : players) {
                double distance = fighter.squaredDistanceTo(player);
                if (distance < best + 4.0) {
                    best = distance;
                    target = player;
                }
            }
            if (target == null) continue;
            fighter.getLookControl().lookAt(target, 60.0F, 60.0F);
            if (best > 2.6 * 2.6) {
                ShopLifeService.walk(fighter, target.getBlockX(), target.getBlockY(), target.getBlockZ(), 0.8);
                continue;
            }
            if (random.nextInt(3) != 0) continue;
            fighter.swingHand(Hand.MAIN_HAND);
            if (random.nextInt(6) == 0) fighter.say(TavernTalk.shout(random.nextInt(1000)), 30);
            if (target instanceof ServerPlayerEntity player) {
                impact(world, fighter, player, 0.25);
                if (!player.getAbilities().creativeMode && player.getHealth() > TavernLifePolicy.SAFE_HEALTH)
                    player.damage(world.getDamageSources().generic(), 1.0F);
            } else if (target instanceof VerdenResidentEntity other) {
                impact(world, fighter, other, 0.3);
                if (brawl.hits.merge(other.getUuid(), 1, Integer::sum) >= TavernLifePolicy.KNOCKOUT)
                    knockOut(world, brawl, other);
            }
        }
        // Canecas voam e cadeiras rangem.
        if (random.nextInt(5) == 0 && !standing.isEmpty()) {
            VerdenResidentEntity near = standing.get(random.nextInt(standing.size()));
            boolean bottle = random.nextBoolean();
            world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM,
                            new ItemStack(bottle ? Items.GLASS_BOTTLE : Items.OAK_PLANKS)),
                    near.getX(), near.getY() + 1.6, near.getZ(), 14, 0.4, 0.3, 0.4, 0.12);
            sound(world, near.getBlockPos(), bottle ? SoundEvents.BLOCK_GLASS_BREAK : SoundEvents.BLOCK_WOOD_BREAK,
                    0.8F, 1.0F);
        }
        if (keeper != null && brawl.until - now < 200 && (brawl.until - now) % 60 < 10)
            keeper.say("Na minha casa, não!", 40);
    }

    private static void end(ServerWorld world, BlockPos counter, Brawl brawl, VerdenResidentEntity keeper) {
        BRAWLS.remove(counter);
        for (UUID id : brawl.hits.keySet()) {
            if (!(world.getEntity(id) instanceof VerdenResidentEntity fighter)) continue;
            fighter.setSneaking(false);
            fighter.getNavigation().stop();
            fighter.say("", 0);
            if (!TavernNightService.patrons(counter).contains(id)) ShopLifeService.release(fighter);
        }
        sound(world, counter, SoundEvents.BLOCK_BELL_USE, 1.0F, 0.8F);
        if (keeper != null) keeper.say("CHEGA! Todo mundo sentado!", 90);
        announce(world, counter, Text.literal("A briga acabou.").formatted(Formatting.GRAY));
        for (UUID id : brawl.players) {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(id);
            if (player == null || player.getAbilities().creativeMode) continue;
            if (id.equals(brawl.instigator)) {
                GossipService.record(player, counter, GossipPolicy.Deed.BRAWL);
                int fine = Math.min(TavernLifePolicy.FINE, ShopTradeService.count(player, VerdenWorldMod.MONTER));
                ShopTradeService.remove(player, VerdenWorldMod.MONTER, fine);
                player.sendMessage(Text.literal("Taverneiro: Foi você que começou. São " + TavernLifePolicy.FINE
                        + " Monters pelas canecas" + (fine < TavernLifePolicy.FINE
                        ? "... e você só tem " + fine + ". Passa para cá." : "."))
                        .formatted(Formatting.RED), false);
            } else if (brawl.knocked.getOrDefault(id, 0) >= TavernLifePolicy.TIP_KNOCKOUTS) {
                ShopTradeService.give(player, VerdenWorldMod.MONTER, TavernLifePolicy.TIP);
                GossipService.record(player, counter, GossipPolicy.Deed.BRAWL_HELPED);
                player.sendMessage(Text.literal("Taverneiro: Você segurou os valentões. Tome "
                        + TavernLifePolicy.TIP + " Monters.").formatted(Formatting.GOLD), false);
            }
        }
    }

    // ----- batedor de carteira -----

    private static void thief(ServerWorld world, ShopSpots.Shop shop, BlockPos counter, boolean open, int minute,
                              long now) {
        Thief thief = THIEVES.get(counter);
        String house = ShopTradeService.HOUSE + counter.asLong();
        if (thief == null) {
            // Sobra de um servidor reiniciado no meio de um furto.
            world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(counter).expand(32.0, 6.0, 32.0),
                    r -> r.getCommandTags().contains(THIEF) && r.getCommandTags().contains(house))
                    .forEach(Entity::discard);
            boolean late = minute >= 20 * 60 || minute < 2 * 60;
            if (!open || !late || now % 100 != 0 || shop.queue().isEmpty() || BRAWLS.containsKey(counter)
                    || ROBBED.getOrDefault(counter, -1L) == night(world)
                    || !TavernLifePolicy.thiefNight(counter.asLong(), night(world))) return;
            ServerPlayerEntity victim = world.getPlayers().stream()
                    .filter(p -> !p.isSpectator() && !p.getAbilities().creativeMode
                            && p.getBlockPos().isWithinDistance(counter, 8)
                            && ShopTradeService.count(p, VerdenWorldMod.MONTER) > 0)
                    .findFirst().orElse(null);
            if (victim == null || world.getRandom().nextInt(3) != 0) return;
            var door = shop.queue().get(shop.queue().size() - 1);
            VerdenResidentEntity person = VerdenWorldMod.RESIDENT.create(world);
            if (person == null) return;
            person.assignProfile(ResidentProfile.ambientLocal("taverna", Math.floorMod(counter.hashCode() + 5, 1000)));
            person.addCommandTag(THIEF);
            person.addCommandTag(house);
            person.refreshPositionAndAngles(door.x() + 0.5, door.y(), door.z() + 0.5, 0.0F, 0.0F);
            if (!world.spawnEntity(person)) return;
            Thief fresh = new Thief();
            fresh.entity = person.getUuid();
            fresh.victim = victim.getUuid();
            fresh.until = now + TavernLifePolicy.THIEF_PATIENCE_TICKS;
            THIEVES.put(counter, fresh);
            ROBBED.put(counter, night(world));
            return;
        }
        ServerPlayerEntity victim = world.getServer().getPlayerManager().getPlayer(thief.victim);
        if (!(world.getEntity(thief.entity) instanceof VerdenResidentEntity person) || victim == null
                || now >= thief.until) {
            if (world.getEntity(thief.entity) instanceof VerdenResidentEntity gone) {
                world.spawnParticles(ParticleTypes.POOF, gone.getX(), gone.getY() + 1.0, gone.getZ(),
                        12, 0.3, 0.5, 0.3, 0.02);
                gone.discard();
            }
            if (victim != null && thief.money > 0) victim.sendMessage(Text.literal(
                    "O batedor de carteira sumiu na noite com o seu dinheiro.").formatted(Formatting.RED), false);
            THIEVES.remove(counter);
            return;
        }
        if (thief.money == 0) {
            if (person.squaredDistanceTo(victim) > 2.2 * 2.2) {
                ShopLifeService.walk(person, victim.getBlockX(), victim.getBlockY(), victim.getBlockZ(), 0.7);
                return;
            }
            thief.money = TavernLifePolicy.theft(ShopTradeService.count(victim, VerdenWorldMod.MONTER),
                    world.getRandom().nextInt(1000));
            if (thief.money <= 0) {
                thief.until = now;
                return;
            }
            ShopTradeService.remove(victim, VerdenWorldMod.MONTER, thief.money);
            GossipService.record(victim, counter, GossipPolicy.Deed.ROBBED);
            thief.until = now + TavernLifePolicy.THIEF_PATIENCE_TICKS;
            victim.playSoundToPlayer(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), SoundCategory.PLAYERS, 1.0F, 1.4F);
            victim.sendMessage(Text.literal("Sua bolsa ficou " + thief.money + " Monters mais leve! Alguém está "
                    + "saindo assobiando... alcance e clique nele.").formatted(Formatting.RED), false);
        }
        person.say("♪ fiu, fiu... ♪", 30);
        // Foge para longe de quem roubou.
        double dx = person.getX() - victim.getX(), dz = person.getZ() - victim.getZ();
        double length = Math.max(0.5, Math.sqrt(dx * dx + dz * dz));
        if (length < 14 && person.getNavigation().isIdle())
            ShopLifeService.walk(person, MathHelper.floor(person.getX() + dx / length * 8),
                    person.getBlockY(), MathHelper.floor(person.getZ() + dz / length * 8), 0.65);
    }

    private static void recover(ServerPlayerEntity player, VerdenResidentEntity person) {
        for (var entry : List.copyOf(THIEVES.entrySet())) {
            Thief thief = entry.getValue();
            if (!thief.entity.equals(person.getUuid())) continue;
            if (!thief.victim.equals(player.getUuid()) || thief.money <= 0) return;
            ShopTradeService.give(player, VerdenWorldMod.MONTER, thief.money);
            GossipService.record(player, person.getBlockPos(), GossipPolicy.Deed.CAUGHT_THIEF);
            player.sendMessage(Text.literal("Batedor de carteira: Calma, calma! Toma, estava só guardando para você.")
                    .formatted(Formatting.GOLD), false);
            sound(player.getServerWorld(), person.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, 1.0F, 1.1F);
            player.getServerWorld().spawnParticles(ParticleTypes.POOF, person.getX(), person.getY() + 1.0,
                    person.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
            person.discard();
            THIEVES.remove(entry.getKey());
        }
    }

    private static void sound(ServerWorld world, BlockPos at, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, at, sound, SoundCategory.NEUTRAL, volume, pitch);
    }

    private static void announce(ServerWorld world, BlockPos counter, Text text) {
        for (ServerPlayerEntity player : world.getPlayers())
            if (player.getBlockPos().isWithinDistance(counter, 16)) player.sendMessage(text, true);
    }
}
