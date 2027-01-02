package io.github.lukvi.verdenworld.event;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.CutscenePath;
import io.github.lukvi.verdenworld.core.EventPolicy;
import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PopulationPolicy;
import io.github.lukvi.verdenworld.core.RivalPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenEventPayload;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.RivalState;
import io.github.lukvi.verdenworld.world.VerdenChunkGenerator;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Coisas que acontecem na rua enquanto você passa: um ladrão que foge, um desafio de duelo, uma
 * criança perdida. O que você faz vira fama, e a cidade comenta.
 */
public final class StreetEventService {
    /** Quem o acontecimento criou: não fica salvo no mundo. */
    public static final String ACTOR = "verden_evento";
    /** Ladrão e desafiante: acertá-los não é crime. */
    public static final String FOE = "verden_rival";
    private static final int STEP = 5, OFFER = 400;
    private static final int RED = 0xFFE8705C, GOLD = 0xFFF0C25C, GREEN = 0xFF7FD09A;

    private static final class Event {
        EventPolicy.Kind kind;
        String town, region;
        /** Ladrão, desafiante ou criança. */
        UUID actor;
        /** Quem pede ajuda. */
        UUID asker;
        final List<UUID> crowd = new ArrayList<>();
        long born, until, hit, cheer;
        /** Duelo aceito, ou criança já encontrada. */
        boolean engaged, fighting;
        BlockPos ring;
        /** A ficha do rival ou do ladrão. */
        NbtCompound rival;
        /** O amigo que veio ajudar na perseguição, e até quando o ladrão fica barrado. */
        UUID ally;
        long blocked;
        /** Quando a tela de confronto acaba e a luta começa. */
        long ready;
        /** Etapa do torneio. */
        int round;
        /** A tela de confronto espera a faixa da etapa anterior sair. */
        long showAt;
        /** Onde o ator estava da última vez que andou, e desde quando está ali. */
        BlockPos last;
        long still;
    }

    private static final Map<UUID, Event> EVENTS = new HashMap<>();
    private static final Map<UUID, Long> NEXT = new HashMap<>();
    private static final Map<String, String> HEADLINES = new HashMap<>();
    /** Quem já fez o seu papel e fica mais um pouco, para a última fala ser ouvida. */
    private static final Map<UUID, Long> LEAVING = new HashMap<>();
    /** Onde um campeão está sendo festejado, e até quando. */
    private static final Map<BlockPos, Long> PARTIES = new HashMap<>();

    private StreetEventService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(StreetEventService::tick);
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            // Sobrou de outra sessão: o registro é feito antes de a entidade entrar no mundo.
            if (entity.getCommandTags().contains(ACTOR) && !owns(entity.getUuid()))
                world.getServer().execute(entity::discard);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            EVENTS.clear();
            NEXT.clear();
            HEADLINES.clear();
            LEAVING.clear();
            PARTIES.clear();
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (player instanceof ServerPlayerEntity server) {
                Event event = EVENTS.get(server.getUuid());
                if (event != null && event.kind == EventPolicy.Kind.THIEF && entity.getUuid().equals(event.actor))
                    touch(server.getServerWorld(), server, event);
            }
            return ActionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!(player instanceof ServerPlayerEntity server) || hand != Hand.MAIN_HAND) return ActionResult.PASS;
            Event event = EVENTS.get(server.getUuid());
            if (event == null || !entity.getUuid().equals(event.actor)) return ActionResult.PASS;
            touch(server.getServerWorld(), server, event);
            return ActionResult.SUCCESS;
        });
        // O duelo não mata: quem cairia se rende.
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!entity.getCommandTags().contains(FOE) || !(entity instanceof VerdenResidentEntity)) return true;
            entity.setHealth(10.0F);
            return false;
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> dispatcher.register(
                CommandManager.literal("verden_acontecimento").requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.argument("qual", StringArgumentType.word())
                                .suggests((context, builder) -> builder.suggest("ladrao").suggest("duelo")
                                        .suggest("crianca").suggest("visita").suggest("torneio").buildFuture())
                                .executes(context -> {
                                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                    String which = StringArgumentType.getString(context, "qual");
                                    EventPolicy.Kind kind = switch (which) {
                                        case "ladrao" -> EventPolicy.Kind.THIEF;
                                        case "duelo" -> EventPolicy.Kind.DUEL;
                                        case "crianca" -> EventPolicy.Kind.CHILD;
                                        case "visita" -> EventPolicy.Kind.VISIT;
                                        case "torneio" -> EventPolicy.Kind.TOURNEY;
                                        default -> null;
                                    };
                                    Event running = EVENTS.remove(player.getUuid());
                                    if (running != null) close(player.getServerWorld(), player, running);
                                    if (kind == null || !start(player.getServerWorld(), player, kind)) {
                                        context.getSource().sendError(Text.literal(
                                                "Fique numa rua de cidade com moradores por perto "
                                                        + "(ladrao, duelo, torneio, crianca ou visita; a visita só "
                                                        + "vem depois de você ajudar alguém)."));
                                        return 0;
                                    }
                                    return 1;
                                }))));
    }

    /** Só no ramo de teste. */
    static VerdenResidentEntity smokeActor(ServerPlayerEntity player) {
        Event event = EVENTS.get(player.getUuid());
        return event != null && player.getServerWorld().getEntity(event.actor) instanceof VerdenResidentEntity r
                ? r : null;
    }

    static String smokeState(ServerPlayerEntity player) {
        Event event = EVENTS.get(player.getUuid());
        VerdenResidentEntity actor = smokeActor(player);
        if (event == null) return "sem acontecimento, hp=" + player.getHealth();
        if (actor == null) return event.kind + " SEM ATOR";
        return String.format("%s engaged=%s fighting=%s round=%d dist=%.1f ator=%s vida=%.0f crowd=%d hp=%.1f nome=%s",
                event.kind, event.engaged, event.fighting, event.round, player.distanceTo(actor), actor.getBlockPos(),
                actor.getHealth(), event.crowd.size(), player.getHealth(), actor.getName().getString());
    }

    static VerdenResidentEntity smokeAsker(ServerPlayerEntity player) {
        Event event = EVENTS.get(player.getUuid());
        return event != null && event.asker != null
                && player.getServerWorld().getEntity(event.asker) instanceof VerdenResidentEntity r ? r : null;
    }

    static String smokeDiag(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        var near = free(world, player, 20.0);
        int spots = 0;
        if (!near.isEmpty())
            for (int i = 0; i < 10; i++) if (spot(world, near.get(0).getBlockPos(), 24, 46) != null) spots++;
        var all = world.getEntitiesByType(VerdenWorldMod.RESIDENT, player.getBoundingBox().expand(20, 8, 20), r -> true);
        return "cidade=" + (town(player.getBlockPos()) != null) + " moradores=" + all.size() + " livres=" + near.size()
                + " pontos=" + spots + " ocupados=" + all.stream()
                .filter(r -> r.getCommandTags().contains(StreetSceneService.BUSY)).count()
                + " ceu=" + all.stream().filter(r -> world.isSkyVisible(r.getBlockPos().up())).count()
                + " pos=" + player.getBlockPos().toShortString();
    }

    static void smokeTouch(ServerPlayerEntity player) {
        Event event = EVENTS.get(player.getUuid());
        if (event != null) touch(player.getServerWorld(), player, event);
    }

    private static boolean owns(UUID actor) {
        if (LEAVING.containsKey(actor)) return true;
        for (Event event : EVENTS.values())
            if (actor.equals(event.actor) || actor.equals(event.asker) || actor.equals(event.ally)) return true;
        return false;
    }

    /** Plateia ou elenco de um acontecimento: as cenas de rua não devem soltá-los. */
    static boolean holds(UUID resident) {
        if (LEAVING.containsKey(resident)) return true;
        for (Event event : EVENTS.values())
            if (event.crowd.contains(resident) || resident.equals(event.actor) || resident.equals(event.asker)
                    || resident.equals(event.ally))
                return true;
        return false;
    }

    private static void tick(ServerWorld world) {
        long now = world.getTime();
        if (now % STEP != 0 || world.getServer().getOverworld() != world
                || !(world.getChunkManager().getChunkGenerator() instanceof VerdenChunkGenerator)) return;
        LEAVING.entrySet().removeIf(entry -> {
            if (now < entry.getValue()) return false;
            var gone = world.getEntity(entry.getKey());
            if (gone != null) {
                world.spawnParticles(ParticleTypes.POOF, gone.getX(), gone.getY() + 1.0, gone.getZ(),
                        8, 0.3, 0.5, 0.3, 0.02);
                gone.discard();
            }
            return true;
        });
        PARTIES.entrySet().removeIf(entry -> {
            if (now % 10 == 0) burst(world, entry.getKey());
            return now >= entry.getValue();
        });
        EVENTS.entrySet().removeIf(entry -> {
            ServerPlayerEntity player = world.getServer().getPlayerManager().getPlayer(entry.getKey());
            if (player != null && player.getServerWorld() == world && !player.isDead()
                    && step(world, player, entry.getValue(), now)) return false;
            close(world, player, entry.getValue());
            NEXT.put(entry.getKey(), now + EventPolicy.REST);
            return true;
        });
        if (now % 100 != 0) return;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || PrisonService.jailed(player) || CutsceneDirector.busy(player.getUuid()))
                continue;
            Location town = town(player.getBlockPos());
            if (town == null) continue;
            if (now % 600 == 0) whisper(world, player);
            if (EVENTS.containsKey(player.getUuid()) || player.hasVehicle()
                    || now < NEXT.computeIfAbsent(player.getUuid(), id -> now + EventPolicy.FIRST)) continue;
            EventPolicy.Kind kind = EventPolicy.pick(world.getTimeOfDay(), world.isRaining(),
                    world.getRandom().nextInt(1000));
            // Quem deve um agradecimento passa na frente.
            if (kind != null && !world.isRaining() && thanksDue(world, player) != null) kind = EventPolicy.Kind.VISIT;
            long day = world.getTimeOfDay() / 24000L;
            if (kind != null && EventPolicy.tourneyDay(day) && EventPolicy.tourneyHours(world.getTimeOfDay())
                    && RivalState.get(world).sheet(player.getUuid(), "tourney").getLong("day") != day + 1)
                kind = EventPolicy.Kind.TOURNEY;
            if (kind != null) start(world, player, kind);
        }
    }

    private static Location town(BlockPos pos) {
        for (Location place : VerdenWorldMod.terrain().locations) {
            if (place.pending || !place.isSettlement()) continue;
            int extent = PopulationPolicy.extent(place.isCapital(), place.kind);
            if (Math.abs(place.x - pos.getX()) <= extent && Math.abs(place.z - pos.getZ()) <= extent) return place;
        }
        return null;
    }

    private static List<VerdenResidentEntity> free(ServerWorld world, ServerPlayerEntity player, double reach) {
        long now = world.getTime();
        return new ArrayList<>(world.getEntitiesByType(VerdenWorldMod.RESIDENT,
                player.getBoundingBox().expand(reach, 8.0, reach),
                r -> !r.getCommandTags().contains(StreetSceneService.BUSY) && world.isSkyVisible(r.getBlockPos().up())
                        && ShopLifeService.free(r, now)));
    }

    /** Um ponto de rua a uma distância do centro dado; nulo se não houver. */
    private static BlockPos spot(ServerWorld world, BlockPos around, int near, int far) {
        for (int attempt = 0; attempt < 24; attempt++) {
            double angle = world.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = near + world.getRandom().nextInt(Math.max(1, far - near));
            int x = around.getX() + (int) (Math.cos(angle) * radius);
            int z = around.getZ() + (int) (Math.sin(angle) * radius);
            BlockPos feet = ResidentPopulationService.findSafeStandPosition(world, x, z);
            if (feet != null && world.isSkyVisible(feet.up())) return feet;
        }
        return null;
    }

    private static VerdenResidentEntity spawn(ServerWorld world, Location town, BlockPos feet, String name) {
        VerdenResidentEntity actor = VerdenWorldMod.RESIDENT.create(world);
        if (actor == null) return null;
        actor.assignProfile(ResidentProfile.ambientLocal(town.id, actor.getUuid().hashCode() & 0x7fffffff));
        actor.assignIdentity(town.id);
        if (name != null) actor.setCustomName(Text.literal(name));
        actor.addCommandTag(ACTOR);
        actor.addCommandTag(StreetSceneService.BUSY);
        actor.refreshPositionAndAngles(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, 0.0F, 0.0F);
        return actor;
    }

    private static boolean start(ServerWorld world, ServerPlayerEntity player, EventPolicy.Kind kind) {
        Location town = town(player.getBlockPos());
        if (town == null) return false;
        Event event = new Event();
        event.kind = kind;
        event.town = town.id;
        event.region = town.region;
        event.born = world.getTime();
        if (kind == EventPolicy.Kind.VISIT) return visit(world, player, event, town);

        VerdenResidentEntity asker = null;
        if (kind != EventPolicy.Kind.DUEL && kind != EventPolicy.Kind.TOURNEY) {
            List<VerdenResidentEntity> near = free(world, player, 20.0);
            if (near.isEmpty()) return false;
            asker = near.get(world.getRandom().nextInt(near.size()));
            event.asker = asker.getUuid();
        }
        BlockPos feet = switch (kind) {
            case THIEF -> spot(world, asker.getBlockPos(), 3, 7);
            case DUEL, TOURNEY -> spot(world, player.getBlockPos(), 8, 14);
            case CHILD -> spot(world, asker.getBlockPos(), 24, 46);
            case VISIT -> null;
        };
        if (feet == null) return false;
        if (kind == EventPolicy.Kind.TOURNEY) event.rival = contender(world, player, event, town);
        else if (kind != EventPolicy.Kind.CHILD)
            event.rival = sheet(world, player, kind == EventPolicy.Kind.THIEF, town);
        VerdenResidentEntity actor = spawn(world, town, feet, switch (kind) {
            case THIEF -> "§c" + known(event, true);
            case DUEL, TOURNEY -> "§6" + known(event, false);
            case CHILD, VISIT -> null;
        });
        if (actor == null) return false;
        if (event.rival != null) face(actor, event.rival);
        // Uma criança perdida tem nome, não é "um habitante".
        if (kind == EventPolicy.Kind.CHILD) actor.setCustomName(Text.literal(actor.getGivenName()));
        event.actor = actor.getUuid();
        if (kind == EventPolicy.Kind.THIEF) {
            actor.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.BUNDLE));
            actor.addCommandTag(FOE);
            actor.setInvulnerable(true);
            event.until = event.born + 1200;
        } else if (kind == EventPolicy.Kind.DUEL || kind == EventPolicy.Kind.TOURNEY) {
            arm(actor, event.rival);
            event.until = event.born + (kind == EventPolicy.Kind.DUEL ? OFFER : 1200);
        } else {
            actor.setBaby(true);
            actor.setInvulnerable(true);
            event.until = event.born + 6000;
        }
        EVENTS.put(player.getUuid(), event);
        if (!world.spawnEntity(actor)) {
            EVENTS.remove(player.getUuid());
            return false;
        }
        if (asker != null) asker.addCommandTag(StreetSceneService.BUSY);
        switch (kind) {
            case THIEF -> {
                asker.say("PEGA LADRÃO! Minha bolsa!", 80);
                world.playSound(null, asker.getBlockPos(), SoundEvents.ENTITY_VILLAGER_HURT,
                        SoundCategory.NEUTRAL, 1.0F, 1.0F);
                int escapes = event.rival.getInt("lost");
                banner(player, kind.title, escapes > 0 ? RivalPolicy.first(event.rival.getString("name"))
                        + " está de volta. Prêmio maior!" : "Alcance o ladrão e acerte-o", RED, false);
                callFriend(world, player, event, town, feet);
            }
            case TOURNEY -> {
                NbtCompound today = new NbtCompound();
                today.putLong("day", world.getTimeOfDay() / 24000L + 1);
                RivalState.get(world).save(player.getUuid(), "tourney", today);
                banner(player, kind.title, "Três lutas. Só um fica de pé.", GOLD, false);
            }
            case DUEL -> banner(player, kind.title,
                    event.rival.getInt("won") + event.rival.getInt("lost") > 0
                            ? RivalPolicy.first(event.rival.getString("name")) + " quer a revanche"
                            : "Alguém quer medir forças com você", GOLD, false);
            case CHILD -> {
                asker.say("Meu filho sumiu! Você viu uma criança?", 100);
                banner(player, kind.title, "Encontre a criança e traga-a de volta", GREEN, false);
            }
            case VISIT -> { }
        }
        return true;
    }

    /** Um passo do acontecimento; false quando ele terminou. */
    private static boolean step(ServerWorld world, ServerPlayerEntity player, Event event, long now) {
        if (!(world.getEntity(event.actor) instanceof VerdenResidentEntity actor) || !actor.isAlive()) return false;
        if (player.squaredDistanceTo(actor) > 100.0 * 100.0) return false;
        return switch (event.kind) {
            case THIEF -> thief(world, player, event, actor, now);
            case DUEL, TOURNEY -> duel(world, player, event, actor, now);
            case CHILD -> child(world, player, event, actor, now);
            case VISIT -> greet(world, player, event, actor, now);
        };
    }

    /** Quem persegue ou foge às vezes empaca numa parede ou desnível: parado há tempo demais? */
    private static boolean stuck(Event event, VerdenResidentEntity actor, long now, int ticks) {
        BlockPos here = actor.getBlockPos();
        if (event.last == null || event.last.getSquaredDistance(here) > 2.0) {
            event.last = here;
            event.still = now;
            return false;
        }
        return now - event.still > ticks;
    }

    private static boolean thief(ServerWorld world, ServerPlayerEntity player, Event event,
                                 VerdenResidentEntity thief, long now) {
        double distance = player.distanceTo(thief);
        if (now > event.until || distance > 56.0) {
            tally(world, player, event, "thief", "lost");
            ChronicleService.note(world, player, known(event, true) + " escapou com uma bolsa bem debaixo do nariz de "
                    + player.getName().getString() + ".");
            banner(player, "O LADRÃO ESCAPOU", RivalPolicy.first(event.rival.getString("name"))
                    + " não vai esquecer esta vitória", RED, false);
            return false;
        }
        if (distance < 1.3) {
            win(world, player, event);
            return false;
        }
        if (event.ally != null && world.getEntity(event.ally) instanceof VerdenResidentEntity friend) {
            ShopLifeService.walk(friend, thief.getBlockX(), thief.getBlockY(), thief.getBlockZ(), 0.87);
            if (event.blocked == 0 && friend.squaredDistanceTo(thief) < 9.0) {
                event.blocked = now + 70;
                friend.say("Daqui você não passa!", 50);
                friend.swingHand(Hand.MAIN_HAND);
                thief.say("Ei! Isso é trapaça!", 50);
            }
        }
        if (now < event.blocked) {
            thief.getNavigation().stop();
            card(player, event, thief, "Seu amigo segurou o ladrão: agora!", (event.until - now) / 1200.0F, RED);
            beacon(world, player, thief, now);
            return true;
        }
        // Foge para longe, desviando um pouco a cada passo; depois de um tempo, perde o fôlego.
        if (now % 10 == 0) {
            double away = Math.atan2(thief.getZ() - player.getZ(), thief.getX() - player.getX());
            double pace = now - event.born > 500 ? 0.59 : RivalPolicy.pace(event.rival.getInt("lost"));
            // Empacado, tenta passos curtos em qualquer direção.
            boolean trapped = stuck(event, thief, now, 20);
            double reach = trapped ? 4.0 : 9.0;
            for (int attempt = 0; attempt < 7; attempt++) {
                double angle = trapped ? world.getRandom().nextDouble() * Math.PI * 2.0
                        : away + (world.getRandom().nextDouble() - 0.5) * (0.6 + attempt * 0.7);
                int x = (int) Math.floor(thief.getX() + Math.cos(angle) * reach);
                int z = (int) Math.floor(thief.getZ() + Math.sin(angle) * reach);
                BlockPos step = ResidentPopulationService.findSafeStandPosition(world, x, z);
                if (step == null || !world.isSkyVisible(step.up())) continue;
                ShopLifeService.walk(thief, x, step.getY(), z, pace);
                break;
            }
        }
        if (now % 80 == 0) thief.say(now - event.born > 500 ? "*arf* ...me deixa!"
                : RivalPolicy.taunt(event.rival.getInt("lost"), event.rival.getInt("won"), (int) (now / 80)), 35);
        card(player, event, thief, "Alcance o ladrão antes que ele suma", (event.until - now) / 1200.0F, RED);
        beacon(world, player, thief, now);
        return true;
    }

    private static boolean child(ServerWorld world, ServerPlayerEntity player, Event event,
                                 VerdenResidentEntity child, long now) {
        if (!(world.getEntity(event.asker) instanceof VerdenResidentEntity parent) || !parent.isAlive()
                || now > event.until) {
            banner(player, "A CRIANÇA VOLTOU SOZINHA", "Desta vez acabou bem sem você", GREEN, false);
            return false;
        }
        parent.getNavigation().stop();
        if (event.engaged) {
            if (child.squaredDistanceTo(player) > 6.0) {
                ShopLifeService.walk(child, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.77);
                // Presa num canto ou muito para trás: ela dá um jeito de alcançar quem a leva.
                if (stuck(event, child, now, 40) || child.squaredDistanceTo(player) > 400.0) {
                    child.refreshPositionAndAngles(player.getX(), player.getY(), player.getZ(), child.getYaw(), 0.0F);
                    event.last = null;
                }
            }
            if (child.squaredDistanceTo(parent) < 16.0) {
                parent.say("Meu filho! Obrigado, obrigado!", 80);
                child.say("Eu só fui ver o cachorro!", 60);
                world.spawnParticles(ParticleTypes.HEART, parent.getX(), parent.getY() + 2.1, parent.getZ(),
                        8, 0.5, 0.3, 0.5, 0.0);
                win(world, player, event);
                return false;
            }
            card(player, event, parent, "Leve a criança de volta à família", -1.0F, GREEN);
            beacon(world, player, parent, now);
        } else {
            child.getNavigation().stop();
            if (now % 100 == 0) {
                child.say("Mãe...? *funga*", 50);
                world.playSound(null, child.getBlockPos(), SoundEvents.ENTITY_VILLAGER_AMBIENT,
                        SoundCategory.NEUTRAL, 1.0F, 1.7F);
            }
            card(player, event, child, "Procure a criança e fale com ela", (event.until - now) / 6000.0F, GREEN);
            beacon(world, player, child, now);
        }
        return true;
    }

    private static boolean duel(ServerWorld world, ServerPlayerEntity player, Event event,
                                VerdenResidentEntity rival, long now) {
        rival.getLookControl().lookAt(player, 30.0F, 30.0F);
        if (!event.engaged) {
            if (now > event.until) {
                rival.say("Sem coragem hoje? Fica para outra.", 60);
                return false;
            }
            if (rival.squaredDistanceTo(player) > 9.0)
                ShopLifeService.walk(rival, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.63);
            else rival.getNavigation().stop();
            boolean tourney = event.kind == EventPolicy.Kind.TOURNEY;
            if (now % 100 == 0)
                rival.say(tourney ? "Torneio na praça! Falta um na chave. É você?"
                        : RivalPolicy.challenge(event.rival.getInt("won"), event.rival.getInt("lost")), 80);
            card(player, event, rival, tourney ? "Clique no lutador para entrar na chave"
                    : "Clique no desafiante para aceitar", (event.until - now) / (tourney ? 1200.0F : OFFER), GOLD);
            beacon(world, player, rival, now);
            return true;
        }
        // Aldeão que apanha entra em pânico e foge; um duelista não.
        rival.getBrain().forget(MemoryModuleType.HURT_BY);
        rival.getBrain().forget(MemoryModuleType.HURT_BY_ENTITY);
        if (CutsceneDirector.busy(player.getUuid())) return true;
        if (now < event.showAt) {
            rival.getNavigation().stop();
            gather(world, event);
            return true;
        }
        int beaten = event.rival.getInt("won");
        if (event.ready == 0) {
            event.ready = now + 60;
            versus(player, event);
        }
        if (now < event.ready) {
            rival.getNavigation().stop();
            gather(world, event);
            return true;
        }
        if (!event.fighting) {
            event.fighting = true;
            rival.setInvulnerable(false);
            event.until = now + 2400;
            banner(player, "LUTEM!", "Vence quem fizer o outro se render", GOLD, false);
        }
        gather(world, event);
        double away = Math.hypot(player.getX() - event.ring.getX(), player.getZ() - event.ring.getZ());
        if (away > 16.0 || now > event.until) {
            tally(world, player, event, "duel", "lost");
            rival.say("Fugiu da roda!", 60);
            banner(player, "DUELO ABANDONADO", "Saiu do círculo, perdeu", RED, false);
            return false;
        }
        if (rival.getHealth() <= RivalPolicy.yieldAt(beaten)) {
            if (event.kind == EventPolicy.Kind.TOURNEY && event.round < EventPolicy.ROUNDS.length - 1) {
                rival.say("Passou. Vai lá!", 60);
                banner(player, "VENCEU: " + EventPolicy.ROUNDS[event.round].toUpperCase(java.util.Locale.ROOT),
                        "O juiz trata das suas feridas", GOLD, true);
                return nextRound(world, player, event);
            }
            rival.say(event.kind == EventPolicy.Kind.TOURNEY ? "Campeão... é seu." : RivalPolicy.yielding(beaten + 1),
                    100);
            win(world, player, event);
            return false;
        }
        if (player.getHealth() <= 7.0F) {
            tally(world, player, event, "duel", "lost");
            ChronicleService.note(world, player, known(event, false) + (event.kind == EventPolicy.Kind.TOURNEY
                    ? " tirou " + player.getName().getString() + " do torneio." : " levou a melhor na praça."));
            rival.say("Levante-se. Lutou bem.", 80);
            banner(player, "DERROTA", "Cure-se e volte outro dia", RED, false);
            return false;
        }
        // O alcance é um pouco maior que o de um aldeão: o empurrão dos golpes não pode salvar o jogador.
        if (rival.squaredDistanceTo(player) > 8.4) {
            ShopLifeService.walk(rival, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.73);
            if (stuck(event, rival, now, 40)) {
                // Um salto por cima do que estiver no caminho.
                BlockPos near = spot(world, player.getBlockPos(), 2, 4);
                if (near != null) {
                    rival.refreshPositionAndAngles(near.getX() + 0.5, near.getY(), near.getZ() + 0.5,
                            rival.getYaw(), 0.0F);
                    world.spawnParticles(ParticleTypes.CLOUD, rival.getX(), rival.getY() + 0.5, rival.getZ(),
                            8, 0.3, 0.2, 0.3, 0.02);
                }
                event.last = null;
            }
        } else if (now >= event.hit) {
            event.last = null;
            event.hit = now + RivalPolicy.pause(beaten);
            rival.swingHand(Hand.MAIN_HAND);
            player.damage(world.getDamageSources().mobAttack(rival), RivalPolicy.damage(beaten));
        }
        if (now >= event.cheer && !event.crowd.isEmpty()) {
            event.cheer = now + 45;
            UUID fan = event.crowd.get(world.getRandom().nextInt(event.crowd.size()));
            if (world.getEntity(fan) instanceof VerdenResidentEntity voice) {
                String[] cries = {"Vai! Vai!", "Cinco Mønters no desafiante!", "Olha essa guarda!", "Acaba com ele!",
                        "Meu dinheiro está em você!"};
                voice.say(cries[world.getRandom().nextInt(cries.length)], 40);
                voice.swingHand(Hand.MAIN_HAND);
            }
        }
        float yield = RivalPolicy.yieldAt(beaten);
        card(player, event, rival, "Faça " + RivalPolicy.first(event.rival.getString("name"))
                + " se render sem sair da roda",
                Math.max(0.0F, (rival.getHealth() - yield) / (RivalPolicy.health(beaten) - yield)), GOLD);
        return true;
    }

    /** A plateia fecha a roda e fica olhando. */
    private static void gather(ServerWorld world, Event event) {
        for (int i = 0; i < event.crowd.size(); i++) {
            if (!(world.getEntity(event.crowd.get(i)) instanceof VerdenResidentEntity fan)) continue;
            double angle = Math.PI * 2.0 * i / event.crowd.size();
            int x = event.ring.getX() + (int) Math.round(Math.cos(angle) * 7.0);
            int z = event.ring.getZ() + (int) Math.round(Math.sin(angle) * 7.0);
            if (fan.squaredDistanceTo(x + 0.5, fan.getY(), z + 0.5) > 3.0) {
                ShopLifeService.walk(fan, x, event.ring.getY(), z, 0.70);
            } else {
                fan.getNavigation().stop();
                fan.getLookControl().lookAt(event.ring.getX(), event.ring.getY() + 1.5, event.ring.getZ());
            }
        }
    }

    /** Clique no personagem do acontecimento. */
    private static void touch(ServerWorld world, ServerPlayerEntity player, Event event) {
        if (!(world.getEntity(event.actor) instanceof VerdenResidentEntity actor)) return;
        if (event.kind == EventPolicy.Kind.THIEF) {
            win(world, player, event);
            EVENTS.remove(player.getUuid());
            close(world, player, event);
            NEXT.put(player.getUuid(), world.getTime() + EventPolicy.REST);
        } else if (event.kind == EventPolicy.Kind.VISIT) {
            return;
        } else if (event.kind == EventPolicy.Kind.CHILD) {
            if (event.engaged) return;
            event.engaged = true;
            actor.say("Você conhece minha mãe? Então eu vou junto.", 70);
        } else if (!event.engaged) {
            if (player.getHealth() < 12.0F) {
                actor.say("Assim, quebrado? Volte inteiro.", 60);
                return;
            }
            event.engaged = true;
            event.ring = player.getBlockPos();
            for (VerdenResidentEntity fan : free(world, player, 24.0)) {
                if (event.crowd.size() >= 7) break;
                fan.addCommandTag(StreetSceneService.BUSY);
                event.crowd.add(fan.getUuid());
            }
            actor.say("Abram a roda!", 60);
            CutsceneDirector.play(player, List.of(new CutsceneDirector.Act(event.kind.title,
                    List.of(player.getName().getString() + "  contra  " + known(event, false),
                            event.kind == EventPolicy.Kind.TOURNEY ? "Três lutas. O juiz cura entre uma e outra."
                                    : "Ninguém morre. Alguém se rende."),
                    new CutscenePath.Shot(true, 0, 0, 0, -40, 130, 6.5F, 9.0F, 1.4F, 4.0F, 1.2F, 100),
                    () -> { })), () -> { });
        }
    }

    private static void arm(VerdenResidentEntity actor, NbtCompound sheet) {
        actor.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        actor.addCommandTag(FOE);
        float full = RivalPolicy.health(sheet.getInt("won"));
        var health = actor.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (health != null) health.setBaseValue(full);
        actor.setHealth(full);
        // Ninguém fere o desafiante antes de a luta começar.
        actor.setInvulnerable(true);
    }

    /**
     * Quem se enfrenta nesta etapa do torneio. Na final, se o jogador já tem um rival, é ele. A ficha é
     * uma cópia: o torneio não mexe no placar da rivalidade.
     */
    private static NbtCompound contender(ServerWorld world, ServerPlayerEntity player, Event event, Location town) {
        NbtCompound old = RivalState.get(world).sheet(player.getUuid(), "duel");
        boolean rival = old.contains("name") && old.getInt("won") + old.getInt("lost") > 0;
        NbtCompound sheet = new NbtCompound();
        if (rival && event.round == EventPolicy.ROUNDS.length - 1) sheet = old;
        else {
            String name = RivalPolicy.name(world.getRandom().nextInt(10000));
            // O rival está guardado para a final: ninguém mais usa o nome dele.
            while (rival && RivalPolicy.first(name).equals(RivalPolicy.first(old.getString("name"))))
                name = RivalPolicy.name(world.getRandom().nextInt(10000));
            sheet.putString("name", name);
            sheet.putString("home", town.id);
            sheet.putInt("face", world.getRandom().nextInt(1000));
        }
        sheet.putInt("won", EventPolicy.strength(event.round));
        return sheet;
    }

    /** Sai o vencido, entra o próximo; o juiz cura o jogador entre as lutas. */
    private static boolean nextRound(ServerWorld world, ServerPlayerEntity player, Event event) {
        Location town = town(player.getBlockPos());
        BlockPos feet = spot(world, event.ring, 4, 7);
        if (town == null) return false;
        // Sem lugar na roda, o próximo entra por onde o jogador começou.
        if (feet == null) feet = event.ring;
        event.round++;
        leave(world, event.actor);
        event.rival = contender(world, player, event, town);
        VerdenResidentEntity next = spawn(world, town, feet, "§6" + known(event, false));
        if (next == null) return false;
        face(next, event.rival);
        arm(next, event.rival);
        event.actor = next.getUuid();
        if (!world.spawnEntity(next)) return false;
        player.setHealth(player.getMaxHealth());
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_LEVELUP,
                SoundCategory.PLAYERS, 0.7F, 1.0F);
        event.fighting = false;
        event.ready = 0;
        event.showAt = world.getTime() + 80;
        return true;
    }

    /** A ficha guardada, ou uma nova. */
    private static NbtCompound sheet(ServerWorld world, ServerPlayerEntity player, boolean thief, Location town) {
        String role = thief ? "thief" : "duel";
        RivalState state = RivalState.get(world);
        NbtCompound sheet = state.sheet(player.getUuid(), role);
        if (!sheet.contains("name")) {
            sheet.putString("name", RivalPolicy.name(world.getRandom().nextInt(10000)));
            sheet.putString("home", town.id);
            sheet.putInt("face", world.getRandom().nextInt(1000));
            state.save(player.getUuid(), role, sheet);
        }
        return sheet;
    }

    /** A mesma ficha tem sempre a mesma cara. */
    private static void face(VerdenResidentEntity actor, NbtCompound sheet) {
        // Trocar o perfil troca também o nome: guarda o do rival.
        Text name = actor.getCustomName();
        actor.assignProfile(ResidentProfile.ambientLocal(sheet.getString("home"), sheet.getInt("face")));
        actor.setCustomName(name);
    }

    private static int tally(ServerWorld world, ServerPlayerEntity player, Event event, String role, String key) {
        int value = event.rival.getInt(key) + 1;
        event.rival.putInt(key, value);
        // No torneio a ficha é emprestada: o placar da rivalidade não muda.
        if (event.kind == EventPolicy.Kind.TOURNEY) return value;
        RivalState.get(world).save(player.getUuid(), role, event.rival);
        return value;
    }

    private static String known(Event event, boolean thief) {
        return RivalPolicy.known(event.rival.getString("name"), thief, event.rival.getInt("lost"),
                event.rival.getInt("face"));
    }

    /** Fica anotado que alguém vai querer agradecer. */
    private static void owe(ServerWorld world, ServerPlayerEntity player, boolean reformed, String name,
                            String profile) {
        NbtCompound debt = new NbtCompound();
        debt.putString("name", name);
        debt.putString("profile", profile);
        debt.putLong("due", world.getTime() + EventPolicy.THANKS_AFTER);
        RivalState.get(world).save(player.getUuid(), reformed ? "thanks_thief" : "thanks_child", debt);
    }

    /** O agradecimento pendente que já pode acontecer, ou nulo. */
    private static String thanksDue(ServerWorld world, ServerPlayerEntity player) {
        for (String role : new String[]{"thanks_thief", "thanks_child"}) {
            NbtCompound debt = RivalState.get(world).sheet(player.getUuid(), role);
            if (debt.contains("name") && world.getTime() >= debt.getLong("due")) return role;
        }
        return null;
    }

    private static boolean visit(ServerWorld world, ServerPlayerEntity player, Event event, Location town) {
        // Pelo comando, o prazo não importa.
        RivalState state = RivalState.get(world);
        String role = thanksDue(world, player);
        if (role == null)
            role = state.sheet(player.getUuid(), "thanks_thief").contains("name") ? "thanks_thief" : "thanks_child";
        NbtCompound debt = state.sheet(player.getUuid(), role);
        BlockPos feet = debt.contains("name") ? spot(world, player.getBlockPos(), 9, 16) : null;
        if (feet == null) return false;
        VerdenResidentEntity actor = spawn(world, town, feet, null);
        if (actor == null) return false;
        actor.assignProfile(ResidentProfile.byId(debt.getString("profile")));
        actor.setCustomName(Text.literal("§a" + RivalPolicy.first(debt.getString("name"))));
        actor.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        actor.setInvulnerable(true);
        boolean reformed = role.equals("thanks_thief");
        if (!reformed) actor.setBaby(true);
        event.actor = actor.getUuid();
        event.rival = debt;
        event.rival.putBoolean("reformed", reformed);
        event.until = event.born + 900;
        EVENTS.put(player.getUuid(), event);
        if (world.spawnEntity(actor)) return true;
        EVENTS.remove(player.getUuid());
        return false;
    }

    /** A visita chega, entrega o presente e vai embora. */
    private static boolean greet(ServerWorld world, ServerPlayerEntity player, Event event,
                                 VerdenResidentEntity guest, long now) {
        if (now > event.until) return false;
        guest.getLookControl().lookAt(player, 30.0F, 30.0F);
        if (guest.squaredDistanceTo(player) > 9.0) {
            ShopLifeService.walk(guest, player.getBlockX(), player.getBlockY(), player.getBlockZ(), 0.73);
            card(player, event, guest, "Alguém está procurando por você", -1.0F, GREEN);
            beacon(world, player, guest, now);
            return true;
        }
        boolean reformed = event.rival.getBoolean("reformed");
        guest.getNavigation().stop();
        guest.say(EventPolicy.thanks(reformed, player.getName().getString()), 100);
        guest.swingHand(Hand.MAIN_HAND);
        player.giveItemStack(new ItemStack(reformed ? Items.BREAD : Items.COOKIE, reformed ? 6 : 8));
        if (!reformed) player.giveItemStack(new ItemStack(Items.POPPY));
        world.spawnParticles(ParticleTypes.HEART, guest.getX(), guest.getY() + 2.0, guest.getZ(),
                6, 0.4, 0.3, 0.4, 0.0);
        RivalState.get(world).save(player.getUuid(), reformed ? "thanks_thief" : "thanks_child", null);
        ChronicleService.note(world, player, guest.getCustomName().getString().substring(2)
                + " veio agradecer, de presente na mão.");
        banner(player, "UM PRESENTE", guest.getCustomName().getString().substring(2)
                + (reformed ? " trouxe pão quente" : " trouxe biscoitos e uma flor"), GREEN, true);
        return false;
    }

    /** O rival que virou amigo aparece para cercar o ladrão. */
    private static void callFriend(ServerWorld world, ServerPlayerEntity player, Event event, Location town,
                                   BlockPos thief) {
        NbtCompound friend = RivalState.get(world).sheet(player.getUuid(), "friend");
        if (!friend.contains("name")) return;
        BlockPos feet = spot(world, thief, 7, 12);
        if (feet == null) return;
        VerdenResidentEntity ally = spawn(world, town, feet, "§a" + RivalPolicy.first(friend.getString("name")));
        if (ally == null) return;
        face(ally, friend);
        ally.setInvulnerable(true);
        event.ally = ally.getUuid();
        if (world.spawnEntity(ally)) ally.say("Deixa comigo, " + player.getName().getString() + "!", 70);
    }

    private static void versus(ServerPlayerEntity player, Event event) {
        NbtCompound rival = event.rival;
        NbtCompound data = new NbtCompound();
        data.putString("versus", player.getName().getString());
        data.putString("rival", RivalPolicy.known(rival.getString("name"), false, rival.getInt("lost"),
                rival.getInt("face")));
        data.putString("rank", RivalPolicy.rank(false, rival.getInt("won"), rival.getInt("lost")));
        data.putInt("won", rival.getInt("won"));
        if (event.kind == EventPolicy.Kind.TOURNEY) {
            data.putInt("stage", event.round + 1);
            data.putString("rank", EventPolicy.ROUNDS[event.round]);
        }
        data.putInt("lost", rival.getInt("lost"));
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }

    /** Recompensa, reputação, feito guardado e faixa. */
    private static void win(ServerWorld world, ServerPlayerEntity player, Event event) {
        if (event.born < 0) return;
        event.born = -1;
        var before = FamePolicy.unlocked(FameService.deeds(player));
        FameState.get(world).record(player.getUuid(), event.kind.deed);
        PlayerProgressState.get(world).earnRegionalReputation(player.getUuid(), event.region, event.kind.reputation);
        int monters = EventPolicy.reward(event.kind, world.getRandom().nextInt(100));
        // O prêmio pela cabeça e o fim da rivalidade.
        String ending = null;
        if (event.kind == EventPolicy.Kind.THIEF) {
            monters += RivalPolicy.bounty(event.rival.getInt("lost"));
            if (tally(world, player, event, "thief", "won") >= RivalPolicy.FRIEND_AT) {
                RivalState.get(world).save(player.getUuid(), "thief", null);
                ending = RivalPolicy.first(event.rival.getString("name")) + " largou o crime";
                owe(world, player, true, event.rival.getString("name"), ResidentProfile.ambientLocal(
                        event.rival.getString("home"), event.rival.getInt("face")).id());
                if (world.getEntity(event.actor) instanceof VerdenResidentEntity reformed)
                    reformed.say(RivalPolicy.redemption(), 100);
            }
        } else if (event.kind == EventPolicy.Kind.DUEL
                && tally(world, player, event, "duel", "won") >= RivalPolicy.FRIEND_AT) {
            RivalState state = RivalState.get(world);
            state.save(player.getUuid(), "friend", event.rival);
            state.befriend(player.getUuid(), event.rival.getString("name"));
            state.save(player.getUuid(), "duel", null);
            monters += 20;
            ending = RivalPolicy.first(event.rival.getString("name")) + " agora é seu amigo";
        }
        if (event.kind == EventPolicy.Kind.CHILD
                && world.getEntity(event.actor) instanceof VerdenResidentEntity found)
            owe(world, player, false, found.getGivenName(), found.getProfileId());
        player.giveItemStack(new ItemStack(VerdenWorldMod.MONTER, monters));
        HEADLINES.put(event.town, EventPolicy.headline(event.kind, player.getName().getString()));
        String who = player.getName().getString();
        ChronicleService.note(world, player, ending != null ? ending + "." : switch (event.kind) {
            case THIEF -> who + " apanhou " + known(event, true) + " em plena rua.";
            case DUEL -> who + " venceu " + known(event, false) + " num duelo de praça.";
            case TOURNEY -> who + " venceu o torneio da praça, derrubando " + known(event, false) + " na final.";
            default -> who + " devolveu uma criança perdida à família.";
        });
        String done = switch (event.kind) {
            case THIEF -> "LADRÃO APANHADO";
            case DUEL -> "VITÓRIA";
            case CHILD -> "FAMÍLIA REUNIDA";
            case VISIT -> "OBRIGADO";
            case TOURNEY -> "CAMPEÃO DO TORNEIO";
        };
        String sub = "+" + monters + " Mønters   ·   +" + event.kind.reputation + " de fama";
        for (String title : FamePolicy.unlocked(FameService.deeds(player)))
            if (!before.contains(title)) sub = "Novo título: " + title + "  (diário, J)";
        if (ending != null) sub = ending + "  ·  +" + monters + " Mønters";
        banner(player, done, sub, event.kind == EventPolicy.Kind.CHILD ? GREEN : GOLD, true);
        if (world.getEntity(event.actor) instanceof VerdenResidentEntity actor
                && event.kind == EventPolicy.Kind.THIEF) {
            if (ending == null) actor.say("Tá bom, tá bom! Toma a bolsa!", 80);
        }
        for (UUID id : event.crowd)
            if (world.getEntity(id) instanceof VerdenResidentEntity fan)
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, fan.getX(), fan.getY() + 2.1, fan.getZ(),
                        4, 0.3, 0.2, 0.3, 0.0);
        if (event.kind == EventPolicy.Kind.TOURNEY) celebrate(world, player, event);
    }

    /** A praça inteira grita o nome do campeão, com estouros de luz no alto. */
    private static void celebrate(ServerWorld world, ServerPlayerEntity player, Event event) {
        String[] chants = EventPolicy.chants(player.getName().getString());
        int voice = 0;
        for (UUID id : event.crowd)
            if (world.getEntity(id) instanceof VerdenResidentEntity fan) {
                fan.say(chants[voice++ % chants.length], 120);
                fan.swingHand(Hand.MAIN_HAND);
            }
        PARTIES.put(player.getBlockPos(), world.getTime() + 100);
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_VILLAGER_CELEBRATE,
                SoundCategory.NEUTRAL, 2.0F, 1.0F);
    }

    /** Só luz e som, sem foguete de verdade: nada que possa ferir quem assiste. */
    private static void burst(ServerWorld world, BlockPos centre) {
        double x = centre.getX() + (world.getRandom().nextDouble() - 0.5) * 12.0;
        double y = centre.getY() + 6.0 + world.getRandom().nextDouble() * 4.0;
        double z = centre.getZ() + (world.getRandom().nextDouble() - 0.5) * 12.0;
        world.spawnParticles(ParticleTypes.FIREWORK, x, y, z, 40, 0.1, 0.1, 0.1, 0.18);
        world.playSound(null, x, y, z, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.AMBIENT,
                1.5F, 0.8F + world.getRandom().nextFloat() * 0.4F);
    }

    private static void close(ServerWorld world, ServerPlayerEntity player, Event event) {
        leave(world, event.actor);
        leave(world, event.ally);
        List<UUID> held = new ArrayList<>(event.crowd);
        if (event.asker != null) held.add(event.asker);
        for (UUID id : held)
            if (world.getEntity(id) instanceof VerdenResidentEntity resident)
                resident.getCommandTags().remove(StreetSceneService.BUSY);
        if (player != null) ServerPlayNetworking.send(player, new VerdenEventPayload(new NbtCompound()));
    }

    private static void leave(ServerWorld world, UUID actor) {
        if (actor == null || !(world.getEntity(actor) instanceof VerdenResidentEntity resident)) return;
        resident.setInvulnerable(true);
        resident.getNavigation().stop();
        LEAVING.put(actor, world.getTime() + 100);
    }

    private static void card(ServerPlayerEntity player, Event event, VerdenResidentEntity target,
                             String objective, float left, int color) {
        NbtCompound data = new NbtCompound();
        data.putString("title", event.kind.title);
        data.putString("objective", objective);
        data.putDouble("x", target.getX());
        data.putDouble("z", target.getZ());
        data.putFloat("left", left);
        data.putInt("color", color);
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }

    private static void banner(ServerPlayerEntity player, String title, String sub, int color, boolean good) {
        NbtCompound data = new NbtCompound();
        data.putString("banner", title);
        data.putString("sub", sub);
        data.putInt("color", color);
        data.putBoolean("good", good);
        ServerPlayNetworking.send(player, new VerdenEventPayload(data));
    }

    /** Luz sobre o alvo, vista só por quem está no acontecimento. */
    private static void beacon(ServerWorld world, ServerPlayerEntity player, VerdenResidentEntity target, long now) {
        if (now % 10 != 0) return;
        world.spawnParticles(player, ParticleTypes.END_ROD, true, target.getX(), target.getY() + 3.0,
                target.getZ(), 3, 0.05, 0.5, 0.05, 0.0);
    }

    /** Quem já fez alguma coisa é reconhecido na rua. */
    private static void whisper(ServerWorld world, ServerPlayerEntity player) {
        if (world.getRandom().nextInt(3) != 0) return;
        var deeds = FameState.get(world).deeds(player.getUuid(), 0);
        String line = EventPolicy.whisper(player.getName().getString(), deeds.thieves(), deeds.duels(),
                deeds.children(), world.getRandom().nextInt(1000));
        if (line.isEmpty()) return;
        List<VerdenResidentEntity> near = free(world, player, 8.0);
        if (!near.isEmpty()) near.get(0).say(line, 90);
    }

    /** O músico canta os feitos de quem está ouvindo; vazio quando não há o que cantar. */
    static List<String> ballad(ServerWorld world, VerdenResidentEntity musician) {
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.squaredDistanceTo(musician) > 144.0) continue;
            var deeds = FameState.get(world).deeds(player.getUuid(), 0);
            List<String> verses = EventPolicy.ballad(player.getName().getString(), deeds.thieves(), deeds.duels(),
                    deeds.children());
            if (!verses.isEmpty()) return verses;
        }
        return List.of();
    }

    /** O último feito na cidade, para o pregoeiro. */
    static List<String> headlines(String town) {
        String line = HEADLINES.get(town);
        return line == null ? List.of() : List.of(line);
    }
}
