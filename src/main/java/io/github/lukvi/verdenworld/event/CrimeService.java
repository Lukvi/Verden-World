package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CrimePolicy;
import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.player.CrimeState;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.IntroductionProgressState;
import io.github.lukvi.verdenworld.player.PropertyState;
import io.github.lukvi.verdenworld.world.CastleStructures;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.inventory.LootableInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.Heightmap;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Crime e guarda: agredir, roubar ou invadir um castelo à vista de alguém deixa o jogador procurado.
 * Os guardas vêm atrás; ao alcançar, dão voz de prisão: multa, cela ou briga.
 */
public final class CrimeService {
    public static final String PREFIX = "crime:";
    private static final String PURSUER = "verden_perseguidor";
    private static final int STEP = 10, ASSAULT_GAP = 60, ANSWER_TICKS = 400, HIT_GAP = 30, MAX_HITS = 6;
    private static final int TOWN_REACH = 320, CRIME_REACH = 200;

    /** O que a guarda sabe de um jogador agora; não precisa ser salvo. */
    private static final class Chase {
        final List<UUID> guards = new ArrayList<>();
        final ServerBossBar bar = new ServerBossBar(Text.empty(), BossBar.Color.RED, BossBar.Style.PROGRESS);
        boolean resisting;
        long answerBy, nextHit;
        int unseen, hits;
    }

    private static final Map<UUID, Chase> CHASES = new HashMap<>();
    /** Quando cada invasor foi avisado; -1 depois que a invasão virou crime. */
    private static final Map<UUID, Long> TRESPASS = new HashMap<>();
    private static final Map<UUID, Long> LAST_ASSAULT = new HashMap<>();

    private CrimeService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(CrimeService::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CHASES.clear();
            TRESPASS.clear();
            LAST_ASSAULT.clear();
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            Chase chase = CHASES.remove(handler.player.getUuid());
            if (chase != null) dismiss(handler.player.getServerWorld(), chase);
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof ServerPlayerEntity player) pardon(player);
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity server && !exempt(server)
                    && entity instanceof VerdenResidentEntity resident && !resident.isIntroductionCrowd()
                    && !PartyService.inParty(resident) && !TavernLifeService.brawlTarget(resident)
                    && !resident.getCommandTags().contains(BountyService.HUNTER)
                    && !resident.getCommandTags().contains(StreetEventService.FOE))
                attack(server, resident);
            return ActionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (player instanceof ServerPlayerEntity server && hand == Hand.MAIN_HAND && !exempt(server)
                    // Agachado só não abre o baú quem está segurando alguma coisa.
                    && !(server.isSneaking()
                    && (!server.getMainHandStack().isEmpty() || !server.getOffHandStack().isEmpty()))
                    && world.getBlockEntity(hit.getBlockPos()) instanceof LootableInventory chest
                    && chest.getLootTable() != null) theft(server, hit.getBlockPos());
            return ActionResult.PASS;
        });
        // Agachar e clicar num guarda do castelo compra o passe do dia.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player instanceof ServerPlayerEntity server) || hand != Hand.MAIN_HAND || !server.isSneaking()
                    || !(entity instanceof VerdenResidentEntity guard) || !guard.getProfileId().startsWith("guard_")
                    || guard.getCommandTags().contains(PURSUER)
                    || guard.getCommandTags().contains(PrisonService.WARDER) || PrisonService.jailed(server))
                return ActionResult.PASS;
            sellPass(server, guard);
            return ActionResult.SUCCESS;
        });
    }

    // ---- crimes ----

    private static boolean exempt(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        return player.isCreative() || player.isSpectator() || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)
                || IntroductionProgressState.get(world).get(player.getUuid()).stage() < 99
                || PrisonService.jailed(player) || CutsceneDirector.busy(player.getUuid());
    }

    private static void attack(ServerPlayerEntity player, VerdenResidentEntity victim) {
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        if (now - LAST_ASSAULT.getOrDefault(player.getUuid(), -1000L) < ASSAULT_GAP) return;
        boolean guard = isGuard(victim);
        String town = crimeTown(victim.getBlockPos());
        if (town == null && victim.getCommandTags().contains(GateService.KEEPER)) town = GateService.cityOf(victim);
        if (town == null && !guard) return;
        if (town == null) town = CrimeState.get(world).record(player.getUuid()).town();
        if (town.isEmpty()) return;
        LAST_ASSAULT.put(player.getUuid(), now);
        if (guard) {
            commit(player, town, CrimePolicy.Crime.RESIST);
            Chase chase = chase(player);
            chase.resisting = true;
            chase.answerBy = 0;
            victim.say("Você levantou a mão para a guarda!", 60);
        } else {
            commit(player, town, CrimePolicy.Crime.ASSAULT);
        }
    }

    private static void theft(ServerPlayerEntity player, BlockPos chest) {
        ServerWorld world = player.getServerWorld();
        String town = crimeTown(chest);
        var property = PropertyState.get(world).at(chest);
        if (town == null || property != null && property.owner().equals(player.getUuid())) return;
        VerdenResidentEntity witness = witness(player, player.isSneaking() ? 8.0 : 16.0);
        if (witness == null) return;
        witness.say("Ladrão! Guardas!", 60);
        commit(player, town, CrimePolicy.Crime.THEFT);
    }

    private static void commit(ServerPlayerEntity player, String town, CrimePolicy.Crime crime) {
        CrimeState.get(player.getServerWorld()).commit(player.getUuid(), town, crime);
        CrimeState.get(player.getServerWorld()).name(player.getUuid(), player.getGameProfile().getName());
        chase(player).unseen = 0;
        int points = CrimeState.get(player.getServerWorld()).record(player.getUuid()).points();
        player.sendMessage(Text.literal("§c" + crime.label + " §7· §e" + CrimePolicy.starsText(points)), true);
    }

    private static VerdenResidentEntity witness(ServerPlayerEntity player, double range) {
        if (player.isInvisible()) return null;
        return player.getServerWorld().getEntitiesByType(VerdenWorldMod.RESIDENT,
                        player.getBoundingBox().expand(range, 4.0, range),
                        r -> r.isAlive() && !r.isSleeping() && !r.isBaby() && !r.isIntroductionCrowd()
                                && !PartyService.inParty(r) && r.canSee(player))
                .stream().min(java.util.Comparator.comparingDouble(r -> player.squaredDistanceTo(r))).orElse(null);
    }

    private static boolean isGuard(VerdenResidentEntity resident) {
        return resident.getProfileId().startsWith("guard_")
                || ResidentProfile.NAGDAAR_PATROL.id().equals(resident.getProfileId());
    }

    // ---- lugares ----

    private static Location location(String id) {
        return VerdenWorldMod.terrain().byId.get(id);
    }

    private static CastleStructures.Site castleAt(BlockPos pos) {
        for (CastleStructures.Site site : CastleStructures.SITES) {
            Location at = location(site.location());
            if (at == null) continue;
            int cx = at.x + site.dx(), cz = at.z + site.dz();
            if (Math.abs(pos.getX() - cx) > site.halfX() - 4 || Math.abs(pos.getZ() - cz) > site.halfZ() - 4)
                continue;
            int base = VerdenWorldMod.terrain().sample(cx, cz).surface + 1;
            if (pos.getY() >= base - 12 && pos.getY() <= base + 60) return site;
        }
        return null;
    }

    /** A cidade que responde por um crime cometido ali; null no meio do mato. */
    private static String crimeTown(BlockPos pos) {
        CastleStructures.Site castle = castleAt(pos);
        if (castle != null) return castle.location();
        String nearest = null;
        double best = (double) CRIME_REACH * CRIME_REACH;
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            double dx = place.x - pos.getX(), dz = place.z - pos.getZ(), distance = dx * dx + dz * dz;
            if (distance < best) {
                best = distance;
                nearest = place.id;
            }
        }
        return nearest;
    }

    /** O castelo do reino mais próximo: dele vêm a farda e a porta da cela. */
    private static CastleStructures.Site crown(Location town) {
        CastleStructures.Site nearest = null;
        double best = Double.MAX_VALUE;
        for (CastleStructures.Site site : CastleStructures.SITES) {
            Location at = location(site.location());
            if (at == null) continue;
            double distance = Math.hypot(at.x - town.x, at.z - town.z);
            if (distance < best) {
                best = distance;
                nearest = site;
            }
        }
        return nearest;
    }

    private static long day(ServerWorld world) {
        return world.getServer().getOverworld().getTimeOfDay() / 24000L;
    }

    // ---- perseguição ----

    private static Chase chase(ServerPlayerEntity player) {
        return CHASES.computeIfAbsent(player.getUuid(), id -> new Chase());
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (now % 200 == 0) sweep(world, player);
            if (exempt(player) || player.isDead()) {
                Chase chase = CHASES.remove(player.getUuid());
                if (chase != null) dismiss(world, chase);
                continue;
            }
            trespass(world, player, now);
            if (PrisonService.fugitive(player)) {
                // Quem fugiu é reconhecido em qualquer cidade.
                String here = crimeTown(player.getBlockPos());
                CrimeState.Record known = CrimeState.get(world).record(player.getUuid());
                if (here != null && (known.points() == 0 || !here.equals(known.town())))
                    {
                    CrimeState.get(world).hunted(player.getUuid(), here);
                    CrimeState.get(world).name(player.getUuid(), player.getGameProfile().getName());
                }
            }
            CrimeState.Record record = CrimeState.get(world).record(player.getUuid());
            Location town = record.points() > 0 ? location(record.town()) : null;
            if (town == null) {
                Chase chase = CHASES.remove(player.getUuid());
                if (chase != null) dismiss(world, chase);
                continue;
            }
            pursue(world, player, record, town, now);
        }
    }

    private static void trespass(ServerWorld world, ServerPlayerEntity player, long now) {
        CastleStructures.Site castle = castleAt(player.getBlockPos());
        UUID id = player.getUuid();
        if (castle == null || authorized(world, player, castle)) {
            TRESPASS.remove(id);
            return;
        }
        Long warned = TRESPASS.get(id);
        if (warned == null) {
            TRESPASS.put(id, now);
            player.sendMessage(Text.literal("§6Área da coroa: saia em " + CrimePolicy.WARNING_TICKS / 20
                    + " s ou compre um passe com um guarda (agache e clique, "
                    + CrimePolicy.PASS_PRICE + " Monters)."), false);
            VerdenResidentEntity guard = nearestGuard(world, player, 40.0);
            if (guard != null) guard.say("Alto! Aqui não se entra sem passe.", 80);
        } else if (warned >= 0 && now - warned >= CrimePolicy.WARNING_TICKS) {
            TRESPASS.put(id, -1L);
            commit(player, castle.location(), CrimePolicy.Crime.TRESPASS);
        } else if (warned >= 0) {
            player.sendMessage(Text.literal("§cSaia do castelo: "
                    + (CrimePolicy.WARNING_TICKS - (now - warned) + 19) / 20 + " s"), true);
        }
    }

    private static boolean authorized(ServerWorld world, ServerPlayerEntity player, CastleStructures.Site castle) {
        if (CrimeState.get(world).hasPass(player.getUuid(), castle.location(), day(world))) return true;
        var deeds = FameState.get(world).deeds(player.getUuid(), 0);
        return CrimePolicy.trusted(deeds.errands(), deeds.hunts(), deeds.deliveries(), deeds.blockades());
    }

    private static void sellPass(ServerPlayerEntity player, VerdenResidentEntity guard) {
        ServerWorld world = player.getServerWorld();
        CastleStructures.Site castle = castleAt(guard.getBlockPos());
        if (PrisonService.hasStored(player) && !PrisonService.fugitive(player)
                && CrimeState.get(world).record(player.getUuid()).points() == 0) {
            PrisonService.restore(player);
            guard.say("Isto estava no depósito. É seu.", 60);
            return;
        }
        if (castle == null) return;
        if (CrimeState.get(world).record(player.getUuid()).points() > 0) {
            guard.say("Passe para um procurado? Nem pensar.", 60);
        } else if (authorized(world, player, castle)) {
            guard.say("Pode passar. Você já é esperado.", 60);
        } else if (ShopTradeService.count(player, VerdenWorldMod.MONTER) < CrimePolicy.PASS_PRICE) {
            guard.say("O passe do dia custa " + CrimePolicy.PASS_PRICE + " Monters.", 60);
        } else {
            ShopTradeService.remove(player, VerdenWorldMod.MONTER, CrimePolicy.PASS_PRICE);
            CrimeState.get(world).buyPass(player.getUuid(), castle.location(), day(world));
            guard.say("Passe de um dia. Não toque em nada.", 60);
        }
    }

    private static VerdenResidentEntity nearestGuard(ServerWorld world, ServerPlayerEntity player, double range) {
        return world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(range, 8.0, range),
                        r -> r.isAlive() && isGuard(r)).stream()
                .min(java.util.Comparator.comparingDouble(r -> player.squaredDistanceTo(r))).orElse(null);
    }

    private static void pursue(ServerWorld world, ServerPlayerEntity player, CrimeState.Record record,
                               Location town, long now) {
        Chase chase = chase(player);
        List<VerdenResidentEntity> guards = new ArrayList<>();
        for (int i = chase.guards.size() - 1; i >= 0; i--) {
            if (world.getEntity(chase.guards.get(i)) instanceof VerdenResidentEntity guard && guard.isAlive()
                    && guard.squaredDistanceTo(player) < 48.0 * 48.0) {
                guards.add(guard);
            } else {
                discard(world, chase.guards.remove(i));
            }
        }
        boolean near = Math.hypot(player.getX() - town.x, player.getZ() - town.z) < TOWN_REACH;
        if (near && now % 40 == 0 && guards.size() < CrimePolicy.guards(record.points()))
            summon(world, player, town, chase);

        boolean seen = !player.isInvisible() && !world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                player.getBoundingBox().expand(32.0, 8.0, 32.0),
                r -> r.isAlive() && isGuard(r) && r.canSee(player)).isEmpty();
        chase.unseen = seen || PrisonService.fugitive(player) ? 0 : chase.unseen + STEP;
        int points = record.points();
        if (chase.unseen >= CrimePolicy.FIRST_FORGET) {
            chase.unseen = CrimePolicy.FIRST_FORGET - CrimePolicy.NEXT_FORGET;
            points = CrimePolicy.forget(points);
            CrimeState.get(world).points(player.getUuid(), points);
            player.sendMessage(Text.literal(points == 0 ? "§aA guarda perdeu seu rastro. Você não é mais procurado."
                    : "§7A guarda está esquecendo. " + CrimePolicy.starsText(points)), true);
            if (points == 0) {
                dismiss(world, chase);
                CHASES.remove(player.getUuid());
                return;
            }
        }
        chase.bar.setName(Text.literal(CrimePolicy.starsText(points) + "  Procurado em " + town.name + " · multa "
                + CrimePolicy.fine(points) + " Monters"));
        chase.bar.setPercent(Math.max(0.0F, 1.0F - (float) chase.unseen / CrimePolicy.FIRST_FORGET));
        chase.bar.addPlayer(player);

        VerdenResidentEntity closest = null;
        for (VerdenResidentEntity guard : guards) {
            guard.getLookControl().lookAt(player, 30.0F, 30.0F);
            if (guard.squaredDistanceTo(player) > 4.0)
                ShopLifeService.walk(guard, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.77);
            if (closest == null || guard.squaredDistanceTo(player) < closest.squaredDistanceTo(player))
                closest = guard;
        }
        if (chase.answerBy > 0) {
            if (closest == null || closest.squaredDistanceTo(player) > 36.0) {
                // Fugiu no meio da voz de prisão.
                chase.resisting = true;
                chase.answerBy = 0;
            } else if (now > chase.answerBy) {
                chase.answerBy = 0;
            }
            return;
        }
        if (closest == null || closest.squaredDistanceTo(player) > 7.0) return;
        if (!chase.resisting) {
            arrest(player, record, town, closest, chase, now);
        } else if (now >= chase.nextHit) {
            chase.nextHit = now + HIT_GAP;
            chase.hits++;
            if (player.getHealth() <= 8.0F || chase.hits >= MAX_HITS) {
                jail(player, record);
            } else {
                closest.swingHand(Hand.MAIN_HAND);
                player.damage(world.getDamageSources().mobAttack(closest), 3.0F);
            }
        }
    }

    private static void summon(ServerWorld world, ServerPlayerEntity player, Location town, Chase chase) {
        CastleStructures.Site crown = crown(town);
        if (crown == null) return;
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 10.0 + world.getRandom().nextInt(10);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * radius);
            if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) continue;
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos feet = new BlockPos(x, player.getBlockY() + dy, z);
                if (!ShopLifeService.standable(world, feet) || !world.getFluidState(feet).isEmpty()) continue;
                VerdenResidentEntity guard = VerdenWorldMod.RESIDENT.create(world);
                if (guard == null) return;
                guard.assignProfile(ResidentProfile.byId("guard_" + crown.kingdom()));
                guard.assignIdentity(town.id);
                guard.equipStack(EquipmentSlot.MAINHAND, new ItemStack(VerdenWorldMod.GUARD_SPEAR));
                guard.setInvulnerable(true);
                guard.addCommandTag(PURSUER);
                guard.refreshPositionAndAngles(x + 0.5, feet.getY(), z + 0.5, 0.0F, 0.0F);
                world.spawnEntity(guard);
                chase.guards.add(guard.getUuid());
                guard.say("Parado aí!", 60);
                return;
            }
        }
    }

    private static void discard(ServerWorld world, UUID id) {
        var entity = world.getEntity(id);
        if (entity != null) entity.discard();
    }

    private static void dismiss(ServerWorld world, Chase chase) {
        chase.bar.clearPlayers();
        for (UUID id : chase.guards) discard(world, id);
        chase.guards.clear();
    }

    /** Guardas que sobraram de outra sessão ou de um trecho descarregado. */
    private static void sweep(ServerWorld world, ServerPlayerEntity player) {
        Set<UUID> active = new HashSet<>();
        for (Chase chase : CHASES.values()) active.addAll(chase.guards);
        world.getEntitiesByType(VerdenWorldMod.RESIDENT, new Box(player.getBlockPos()).expand(96.0),
                        r -> r.getCommandTags().contains(PURSUER) && !active.contains(r.getUuid()))
                .forEach(VerdenResidentEntity::discard);
    }

    // ---- prisão ----

    private static void arrest(ServerPlayerEntity player, CrimeState.Record record, Location town,
                               VerdenResidentEntity guard, Chase chase, long now) {
        if (PrisonService.fugitive(player)) {
            // Foragido não tem multa nem conversa.
            pardon(player);
            PrisonService.toMotry(player);
            return;
        }
        chase.answerBy = now + ANSWER_TICKS;
        guard.say("Você está preso!", 80);
        NbtList crimes = new NbtList();
        record.crimes().forEach(crime -> crimes.add(NbtString.of(crime)));
        NbtCompound data = new NbtCompound();
        data.putString("screen", "crime");
        data.putString("town", town.name);
        data.putInt("points", record.points());
        data.put("crimes", crimes);
        data.putInt("money", ShopTradeService.count(player, VerdenWorldMod.MONTER));
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    /** Resposta à voz de prisão; só vale enquanto a pergunta está de pé. */
    public static void handle(ServerPlayerEntity player, String request) {
        Chase chase = CHASES.get(player.getUuid());
        if (chase == null || chase.answerBy == 0 || exempt(player)) return;
        CrimeState.Record record = CrimeState.get(player.getServerWorld()).record(player.getUuid());
        Location town = location(record.town());
        if (record.points() == 0 || town == null) return;
        switch (request.substring(PREFIX.length())) {
            case "pagar" -> {
                boolean bail = CrimePolicy.needsBail(record.points());
                int fine = CrimePolicy.payment(record.points());
                if (ShopTradeService.count(player, VerdenWorldMod.MONTER) < fine) {
                    player.sendMessage(Text.literal("§cVocê não tem " + fine + " Monters."), true);
                    chase.answerBy = 0;
                    return;
                }
                ShopTradeService.remove(player, VerdenWorldMod.MONTER, fine);
                pardon(player);
                CutsceneDirector.play(player, List.of(new CutsceneDirector.Act(bail ? "FIANÇA PAGA" : "MULTA PAGA",
                        List.of("Você entrega " + fine + " Monters ao capitão.", bail
                                ? "“Livre sob fiança. Não abuse da sorte.”" : "“Desta vez passa. Ande na linha.”"),
                        new CutscenePath.Shot(true, 0, 0, 0, 30, 80, 4.5F, 3.5F, 1.4F, 2.0F, 1.1F, 100),
                        () -> { })), () -> { });
            }
            case "preso" -> jail(player, record);
            case "resistir" -> {
                chase.answerBy = 0;
                chase.resisting = true;
                player.sendMessage(Text.literal("§cVocê resistiu à prisão!"), true);
            }
            default -> { }
        }
    }

    private static void pardon(ServerPlayerEntity player) {
        CrimeState.get(player.getServerWorld()).clear(player.getUuid());
        Chase chase = CHASES.remove(player.getUuid());
        if (chase != null) dismiss(player.getServerWorld(), chase);
    }

    /** Parte do dinheiro é confiscada; o resto vai para o depósito junto com os pertences. */
    static void jail(ServerPlayerEntity player, CrimeState.Record record) {
        if (PrisonService.fugitive(player)) {
            pardon(player);
            PrisonService.toMotry(player);
            return;
        }
        int taken = CrimePolicy.confiscated(record.points(), ShopTradeService.count(player, VerdenWorldMod.MONTER));
        if (taken > 0) ShopTradeService.remove(player, VerdenWorldMod.MONTER, taken);
        pardon(player);
        PrisonService.imprison(player, record.points());
    }

    /** O portão por onde o preso sai: do lado de fora do castelo da própria cidade, ou na praça. */
    static BlockPos release(ServerWorld world, Location town) {
        int x = town.x, z = town.z;
        for (CastleStructures.Site site : CastleStructures.SITES) {
            if (!site.location().equals(town.id)) continue;
            x = town.x + site.dx();
            z = town.z + site.dz() + site.halfZ() + 8;
        }
        for (int radius = 0; radius <= 12; radius += 2)
            for (int dx = -radius; dx <= radius; dx += 2)
                for (int dz = -radius; dz <= radius; dz += 2) {
                    world.getChunk(x + dx >> 4, z + dz >> 4);
                    BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x + dx, z + dz);
                    if (feet != null) return feet;
                }
        return new BlockPos(x, world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }
}
