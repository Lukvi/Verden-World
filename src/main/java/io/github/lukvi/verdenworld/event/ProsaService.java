package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.GossipPolicy;
import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.Prosa;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.ProsaChoicePayload;
import io.github.lukvi.verdenworld.network.ProsaOpenPayload;
import io.github.lukvi.verdenworld.network.ProsaPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.ProsaState;
import io.github.lukvi.verdenworld.player.RelationshipState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** Leva o banco de prosa ao jogo: monta o menu, segue as escolhas e aplica as consequências no servidor. */
public final class ProsaService {
    private static final double MAX_DISTANCE_SQUARED = 8.0 * 8.0;
    /** Encargos e cenas do dia a dia do casal voltam depois destes dias. */
    private static final int REPEAT_DAYS = 3;
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    private static Prosa.Book book;

    /** O que o jogador está vendo; o cliente só devolve a posição escolhida. */
    private static final class Session {
        UUID resident;
        /** O segundo morador de uma conversa a três. */
        UUID other;
        /** Ids do menu; vazio dentro de uma cena. */
        List<String> menu = List.of();
        Prosa.Scene scene;
        Prosa.Topic topic;
        List<Prosa.Choice> choices = List.of();
        int gain;
    }

    private ProsaService() { }

    public static void register() {
        book = Prosa.load();
        PayloadTypeRegistry.playC2S().register(ProsaOpenPayload.ID, ProsaOpenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ProsaChoicePayload.ID, ProsaChoicePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ProsaPayload.ID, ProsaPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ProsaOpenPayload.ID, (payload, context) ->
                context.server().execute(() -> open(context.player(), payload.entityId())));
        ServerPlayNetworking.registerGlobalReceiver(ProsaChoicePayload.ID, (payload, context) ->
                context.server().execute(() -> choose(context.player(), payload)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            SESSIONS.remove(handler.player.getUuid());
            CALLED.remove(handler.player.getUuid());
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % CALL_EVERY != 0) return;
            server.getPlayerManager().getPlayerList().forEach(ProsaService::call);
        });
    }

    /** De quanto em quanto tempo se procura alguém que queira chamar o jogador. */
    private static final int CALL_EVERY = 40;
    /** Descanso entre dois chamados ao mesmo jogador, e antes de o mesmo morador repetir. */
    private static final int PLAYER_REST = 20 * 45;
    private static final int RESIDENT_REST = 20 * 60 * 8;
    /** Por jogador: o tique do último chamado de cada morador; a chave nula guarda o último de todos. */
    private static final Map<UUID, Map<UUID, Integer>> CALLED = new HashMap<>();

    /** Quem espera algo de você, ou tem laço com você, puxa assunto quando você passa. */
    private static void call(ServerPlayerEntity player) {
        if (!player.isAlive() || player.isSpectator() || player.isSneaking()
                || player.currentScreenHandler != player.playerScreenHandler) return;
        int now = player.getServer().getTicks();
        Map<UUID, Integer> calls = CALLED.computeIfAbsent(player.getUuid(), id -> new HashMap<>());
        Integer last = calls.get(null);
        if (last != null && now - last >= 0 && now - last < PLAYER_REST) return;
        for (VerdenResidentEntity near : player.getServerWorld().getEntitiesByClass(VerdenResidentEntity.class,
                player.getBoundingBox().expand(6.0, 3.0, 6.0), r -> r.isAlive() && !r.isBaby() && !r.isSleeping()
                        && !r.isIntroductionCrowd() && r.getSpeech().isEmpty() && RelationshipService.canChat(r))) {
            Integer before = calls.get(near.getUuid());
            if (before != null && now - before >= 0 && now - before < RESIDENT_REST || !near.canSee(player)) continue;
            Prosa.Context c = context(player, near);
            if (book.scenes().values().stream().anyMatch(s -> s.conditions().stream().anyMatch(x -> x.startsWith("mesmo="))
                    && !s.kind().equals("socorro") && available(s, c)))
                c.marks().put("espera", new Prosa.Mark(c.npc(), c.day()));
            if (book.scenes().values().stream().anyMatch(s -> s.kind().equals("lembranca") && available(s, c)))
                c.marks().put("lembra", new Prosa.Mark(c.npc(), c.day()));
            List<Prosa.Scene> fits = new ArrayList<>(book.scenes().values());
            fits.removeIf(s -> !s.kind().equals("chamado") || !Prosa.matches(s.conditions(), c));
            if (fits.isEmpty()) continue;
            // Uma entrega pendente fala mais alto que o resto.
            if (c.marks().containsKey("espera"))
                fits.removeIf(s -> !s.conditions().contains("requer=espera"));
            String line = fits.get(near.getRandom().nextInt(fits.size())).nodes().get("inicio").lines().get(0)
                    .replace("{jogador}", player.getGameProfile().getName());
            near.say(line, 70);
            near.getLookControl().lookAt(player, 30.0F, 30.0F);
            calls.put(near.getUuid(), now);
            calls.put(null, now);
            return;
        }
    }

    private static VerdenResidentEntity resident(ServerPlayerEntity player, int entityId) {
        if (!player.isAlive() || player.isSpectator()) return null;
        if (!(player.getServerWorld().getEntityById(entityId) instanceof VerdenResidentEntity resident)
                || !resident.isAlive() || resident.isBaby() || resident.isIntroductionCrowd()
                || !RelationshipService.canChat(resident)
                || player.squaredDistanceTo(resident) > MAX_DISTANCE_SQUARED) return null;
        return resident;
    }

    private static void open(ServerPlayerEntity player, int entityId) {
        VerdenResidentEntity resident = resident(player, entityId);
        if (resident == null) return;
        Session session = new Session();
        session.resident = resident.getUuid();
        SESSIONS.put(player.getUuid(), session);
        menu(player, resident, session, greeting(player, resident));
    }

    /** A entrada "Prosa" da conversa comum. */
    static void openFromDialogue(ServerPlayerEntity player, VerdenResidentEntity resident) {
        open(player, resident.getId());
    }

    /** O cumprimento mais específico que couber: ele lembra laços, feitos, hora e tempo. */
    private static String greeting(ServerPlayerEntity player, VerdenResidentEntity resident) {
        Prosa.Context c = context(player, resident);
        List<Prosa.Scene> fits = new ArrayList<>(book.scenes().values());
        fits.removeIf(s -> !s.kind().equals("saudacao") || !Prosa.matches(s.conditions(), c));
        if (fits.isEmpty()) return "Pois não?";
        int best = fits.stream().mapToInt(s -> s.conditions().size()).max().orElse(0);
        fits.removeIf(s -> s.conditions().size() < best - 1);
        var random = resident.getRandom();
        return fits.get(random.nextInt(fits.size())).nodes().get("inicio").lines().get(0)
                .replace("{jogador}", player.getGameProfile().getName());
    }

    private static void journal(ServerPlayerEntity player, VerdenResidentEntity resident, Session session) {
        ProsaState state = ProsaState.get(player.getServerWorld());
        Map<String, Prosa.Mark> marks = state.of(player.getUuid());
        List<String> lines = new ArrayList<>();
        for (Prosa.Task task : Prosa.journal(book, marks, ResidentDialogueService.today(player))) {
            StringBuilder text = new StringBuilder("✦ ").append(task.title());
            Prosa.Mark who = marks.get("nome~" + task.npc());
            if (who != null) text.append(" · com ").append(who.npc());
            var wanted = List.of(task.place().split(","));
            String where = String.join(" ou ", VerdenWorldMod.terrain().locations.stream()
                    .filter(l -> wanted.contains(l.id)).map(l -> l.name).toList());
            if (!where.isEmpty()) text.append(" · em ").append(where);
            for (Prosa.Item need : task.items()) {
                Item item = item(need.id());
                text.append(" · ").append(item.getName().getString()).append(' ')
                        .append(Math.min(need.amount(), player.getInventory().count(item)))
                        .append('/').append(need.amount());
            }
            if (task.daysLeft() > 0) text.append(" · volte em ").append(task.daysLeft()).append(" dia(s)");
            lines.add(text.toString());
        }
        if (lines.isEmpty()) lines.add("Nada em aberto. Verden há de providenciar.");
        session.menu = List.of("voltar:");
        send(player, resident, lines, List.of("voltar"), List.of("Voltar"));
    }

    private static Prosa.Context context(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String npc = resident.getUuid().toString();
        Map<String, Prosa.Mark> saved = ProsaState.get(player.getServerWorld()).of(player.getUuid());
        // O romance é de cada par: "marca@morador" só vale diante dele.
        Map<String, Prosa.Mark> marks = new HashMap<>(saved);
        String own = "@" + npc;
        saved.forEach((key, mark) -> {
            if (key.endsWith(own)) marks.put(key.substring(0, key.length() - own.length()), mark);
        });
        RelationshipState ties = RelationshipState.get(player.getServerWorld());
        boolean mine = RelationshipService.isPartnerOf(player, resident);
        UUID partner = ties.partner(player.getUuid());
        boolean taken = (partner != null && !partner.equals(resident.getUuid()))
                || PlayerSocialService.hasPartner(player)
                || (RelationshipService.isPartner(resident) && !mine);
        String temper = switch (NpcSheet.temperament(resident.getUuid())) {
            case BRAVE -> "CORAJOSO";
            case CAUTIOUS -> "CAUTELOSO";
            case KIND -> "GENTIL";
            case GRUMPY -> "RANZINZA";
            case CURIOUS -> "CURIOSO";
            case CHEERFUL -> "BRINCALHAO";
        };
        String place = ResidentDialogueService.settlementId(resident);
        long hour = Math.floorMod(player.getServer().getOverworld().getTimeOfDay(), 24000L);
        return new Prosa.Context(temper, place == null ? "" : place, hour >= 13000L && hour < 23000L,
                player.getServerWorld().isRaining(), PartyService.affinity(player, resident.getUuid()),
                mine ? ties.of(player.getUuid(), resident.getUuid()).status : "NONE",
                RelationshipService.romanceable(resident), taken, npc,
                ResidentDialogueService.today(player), marks);
    }

    private static boolean repeats(Prosa.Scene scene) {
        return scene.kind().equals("encargo") || scene.kind().equals("socorro")
                || scene.kind().equals("romance") && !scene.conditions().contains("romance");
    }

    private static String key(Prosa.Scene scene, String mark, String npc) {
        return scene.kind().equals("romance") || scene.kind().equals("lembranca") ? mark + "@" + npc : mark;
    }

    private static boolean available(Prosa.Scene scene, Prosa.Context c) {
        Prosa.Mark done = c.marks().get("feito." + scene.id());
        if (done != null && (!repeats(scene) || c.day() - done.day() < REPEAT_DAYS)) return false;
        return Prosa.matches(scene.conditions(), c);
    }

    private static void menu(ServerPlayerEntity player, VerdenResidentEntity resident, Session session, String line) {
        session.scene = null;
        session.topic = null;
        session.other = null;
        session.gain = 0;
        Prosa.Context c = context(player, resident);
        Random random = new Random(resident.getUuid().getLeastSignificantBits() ^ c.day() * 31L);
        List<Prosa.Scene> scenes = new ArrayList<>(book.scenes().values());
        scenes.removeIf(scene -> !available(scene, c));
        Collections.shuffle(scenes, random);
        List<String> ids = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        // Primeiro o que este morador está esperando de você.
        scenes.stream().filter(s -> s.conditions().stream().anyMatch(x -> x.startsWith("mesmo="))).limit(2)
                .forEach(s -> add(ids, labels, "entregar:" + s.id(), "! " + s.title()));
        for (String kind : new String[] {"lembranca", "final", "arco", "eco", "encargo", "romance", "roda", "historia", "enigma"}) {
            if (kind.equals("roda") && partnerFor(player, resident) == null) continue;
            scenes.stream().filter(s -> s.kind().equals(kind)
                            && s.conditions().stream().noneMatch(x -> x.startsWith("mesmo="))).findFirst()
                    .ifPresent(s -> add(ids, labels, color(kind) + ":" + s.id(), s.title()));
        }
        List<Prosa.Topic> topics = new ArrayList<>(book.topics().values());
        topics.removeIf(t -> !Prosa.matches(t.conditions(), c) || spokenToday(c, t));
        Collections.shuffle(topics, random);
        topics.stream().filter(t -> t.conditions().stream().anyMatch(x -> x.startsWith("lugar="))).limit(1)
                .forEach(t -> add(ids, labels, "assunto:" + t.id(), t.label()));
        topics.stream().filter(t -> t.conditions().stream().noneMatch(x -> x.startsWith("lugar="))).limit(2)
                .forEach(t -> add(ids, labels, "assunto:" + t.id(), t.label()));
        if (!Prosa.journal(book, ProsaState.get(player.getServerWorld()).of(player.getUuid()), c.day()).isEmpty())
            add(ids, labels, "diario:", "✦ Meu diário");
        add(ids, labels, "adeus", "Até logo");
        session.menu = ids;
        send(player, resident, List.of(line), ids, labels);
    }

    private static void add(List<String> ids, List<String> labels, String id, String label) {
        if (ids.size() >= 9 && !id.equals("adeus") && !id.equals("diario:")) return;
        ids.add(id);
        labels.add(label);
    }

    /** O prefixo do id escolhe a cor do botão na tela. */
    private static String color(String kind) {
        return switch (kind) {
            case "romance" -> "flerte";
            case "roda", "lembranca" -> "conversar";
            case "arco", "encargo", "final" -> "ajuda";
            default -> "historia";
        };
    }

    private static boolean spokenToday(Prosa.Context c, Prosa.Topic topic) {
        Prosa.Mark mark = c.marks().get("falou." + topic.id() + "@" + c.npc());
        return mark != null && mark.day() == c.day();
    }

    private static void choose(ServerPlayerEntity player, ProsaChoicePayload payload) {
        Session session = SESSIONS.get(player.getUuid());
        VerdenResidentEntity resident = resident(player, payload.entityId());
        if (session == null || resident == null || !resident.getUuid().equals(session.resident)) return;
        resident.getNavigation().stop();
        resident.getLookControl().lookAt(player, 30.0F, 30.0F);
        int index = payload.index();
        if (session.scene == null && session.topic == null) {
            if (index >= 0 && index < session.menu.size()) start(player, resident, session, session.menu.get(index));
            return;
        }
        if (index < 0 || index >= session.choices.size()) {
            menu(player, resident, session, "Diga.");
            return;
        }
        Prosa.Choice choice = session.choices.get(index);
        if (session.topic != null) answer(player, resident, session, index, choice);
        else follow(player, resident, session, choice);
    }

    private static void start(ServerPlayerEntity player, VerdenResidentEntity resident, Session session, String id) {
        int colon = id.indexOf(':');
        if (colon < 0) return;
        if (id.equals("diario:")) {
            journal(player, resident, session);
            return;
        }
        if (id.equals("voltar:")) {
            menu(player, resident, session, "Diga.");
            return;
        }
        String name = id.substring(colon + 1);
        Prosa.Context c = context(player, resident);
        if (id.startsWith("assunto:")) {
            Prosa.Topic topic = book.topics().get(name);
            if (topic == null || spokenToday(c, topic) || !Prosa.matches(topic.conditions(), c)) return;
            session.topic = topic;
            page(player, resident, session, List.of(topic.answers().get(c.temper())), topic.followUps());
        } else {
            Prosa.Scene scene = book.scenes().get(name);
            if (scene == null || !available(scene, c)) return;
            if (scene.kind().equals("roda")) {
                VerdenResidentEntity other = partnerFor(player, resident);
                if (other == null) {
                    menu(player, resident, session, "Ora, foi embora. Fica para outra hora.");
                    return;
                }
                session.other = other.getUuid();
                other.getNavigation().stop();
                other.getLookControl().lookAt(player, 30.0F, 30.0F);
                other.say("Ah, ouça isto também.", 80);
            }
            session.scene = scene;
            if (name.startsWith("v.")) dread(player, resident, scene);
            node(player, resident, session, "inicio");
        }
    }

    /** Outro morador adulto ao lado, com nome diferente, para entrar na conversa. */
    private static VerdenResidentEntity partnerFor(ServerPlayerEntity player, VerdenResidentEntity resident) {
        return player.getServerWorld().getEntitiesByClass(VerdenResidentEntity.class,
                        resident.getBoundingBox().expand(7.0, 3.0, 7.0), other -> other != resident && other.isAlive()
                                && !other.isBaby() && !other.isSleeping() && !other.isIntroductionCrowd()
                                && RelationshipService.canChat(other)
                                && !other.getGivenName().equals(resident.getGivenName()))
                .stream().min(java.util.Comparator.comparingDouble(resident::squaredDistanceTo)).orElse(null);
    }

    /** Quem você apoiou e quem contrariou lembram disso nos cumprimentos. */
    private static void takeSide(ServerPlayerEntity player, VerdenResidentEntity a, VerdenResidentEntity b,
                                 String side, int amount) {
        if (side.isEmpty() || b == null) return;
        ProsaState state = ProsaState.get(player.getServerWorld());
        Map<String, Prosa.Mark> marks = state.of(player.getUuid());
        long day = ResidentDialogueService.today(player);
        for (var entry : List.of(Map.entry("A", a), Map.entry("B", b))) {
            String npc = entry.getValue().getUuid().toString();
            boolean backed = side.equals("AB") || side.equals(entry.getKey());
            marks.remove((backed ? "contrariou@" : "apoiou@") + npc);
            marks.put((backed ? "apoiou@" : "contrariou@") + npc, new Prosa.Mark(npc, day));
            entry.getValue().setPersistent();
        }
        state.markDirty();
        if (side.equals("B")) gain(player, b, amount, false);
        if (side.equals("AB")) gain(player, b, 1, false);
    }

    /** O arco de Ostrel pesa o ar: um sino ao longe, fumaça e, à noite, a vista escurece um instante. */
    private static void dread(ServerPlayerEntity player, VerdenResidentEntity resident, Prosa.Scene scene) {
        var world = player.getServerWorld();
        world.playSound(null, resident.getBlockPos(), SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.AMBIENT,
                0.7F, 0.6F);
        world.spawnParticles(ParticleTypes.SMOKE, resident.getX(), resident.getY() + 0.2, resident.getZ(),
                30, 1.2, 0.1, 1.2, 0.01);
        if (scene.conditions().contains("noite"))
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0, false, false, false));
    }

    private static void answer(ServerPlayerEntity player, VerdenResidentEntity resident, Session session,
                               int index, Prosa.Choice choice) {
        Prosa.Topic topic = session.topic;
        String npc = resident.getUuid().toString();
        long day = ResidentDialogueService.today(player);
        ProsaState state = ProsaState.get(player.getServerWorld());
        state.of(player.getUuid()).put("falou." + topic.id() + "@" + npc, new Prosa.Mark(npc, day));
        state.markDirty();
        gain(player, resident, choice.gain(), true);
        // Só se guarda o que alguém vai retomar depois.
        String said = "disse." + topic.id() + "." + (index + 1);
        if (book.scenes().values().stream().anyMatch(s -> s.conditions().contains("requer=" + said))) {
            state.of(player.getUuid()).put(said + "@" + npc, new Prosa.Mark(npc, day));
            resident.setPersistent();
        }
        menu(player, resident, session, topic.replies().get(index));
    }

    private static void follow(ServerPlayerEntity player, VerdenResidentEntity resident, Session session,
                               Prosa.Choice choice) {
        Prosa.Scene scene = session.scene;
        if (choice.take() != null) {
            Item item = item(choice.take().id());
            int have = player.getInventory().count(item);
            if (have < choice.take().amount()) {
                send(player, resident, List.of("Ainda falta: " + item.getName().getString() + " ("
                        + have + " de " + choice.take().amount() + ")."), labelsIds(session.choices),
                        labels(session.choices));
                return;
            }
            var inventory = player.getInventory();
            int left = choice.take().amount();
            for (int slot = 0; slot < inventory.size() && left > 0; slot++) {
                ItemStack stack = inventory.getStack(slot);
                if (!stack.isOf(item)) continue;
                int taken = Math.min(left, stack.getCount());
                stack.decrement(taken);
                left -= taken;
            }
            inventory.markDirty();
        }
        apply(player, resident, scene, choice);
        VerdenResidentEntity other = second(player, session);
        takeSide(player, resident, other, choice.side(), choice.gain());
        // Apoiar o segundo morador não rende amizade com o primeiro.
        session.gain += choice.side().equals("B") ? 0 : choice.gain();
        if (choice.target().isEmpty()) {
            finish(player, resident, session, choice.postpone());
            menu(player, resident, session, "Diga.");
        } else {
            node(player, resident, session, choice.target());
        }
    }

    private static void apply(ServerPlayerEntity player, VerdenResidentEntity resident, Prosa.Scene scene,
                              Prosa.Choice choice) {
        String npc = resident.getUuid().toString();
        long day = ResidentDialogueService.today(player);
        ProsaState state = ProsaState.get(player.getServerWorld());
        Map<String, Prosa.Mark> marks = state.of(player.getUuid());
        for (String mark : choice.marks()) {
            if (mark.startsWith("-")) {
                marks.remove(key(scene, mark.substring(1), npc));
            } else {
                marks.put(key(scene, mark, npc), new Prosa.Mark(npc, day));
                // Encargo aceito de novo: a entrega volta a valer.
                marks.remove("feito." + mark + ".fim");
                // Quem espera por você não pode desaparecer.
                resident.setPersistent();
                marks.put("nome~" + npc, new Prosa.Mark(resident.getGivenName(), day));
                if (mark.endsWith(".fim")) celebrate(player, resident, mark.equals("f.fim"));
                if (scene.kind().equals("arco") || scene.kind().equals("encargo"))
                    player.sendMessage(Text.literal("✦ " + scene.title() + " · " + resident.getGivenName())
                            .formatted(Formatting.GOLD), false);
            }
        }
        state.markDirty();
        if (choice.give() != null)
            player.getInventory().offerOrDrop(new ItemStack(item(choice.give().id()), choice.give().amount()));
        if (choice.monters() > 0)
            player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, choice.monters()));
        if (choice.xp() > 0) {
            PlayerSkillEvents.award(player.getServerWorld(), player, PlayerProgress.Skill.SOCIAL, choice.xp());
            PlayerProgressState.get(player.getServerWorld()).earnCharacterExperience(player.getUuid(), choice.xp());
        }
    }

    /** Arco concluído: a cidade fica sabendo; no último, a rua inteira brinda. */
    private static void celebrate(ServerPlayerEntity player, VerdenResidentEntity resident, boolean finale) {
        GossipService.record(player, resident.getBlockPos(), GossipPolicy.Deed.ERRAND);
        var world = player.getServerWorld();
        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, resident.getX(), resident.getY() + 2.0,
                resident.getZ(), 12, 0.5, 0.3, 0.5, 0.0);
        if (!finale) return;
        String[] cheers = {"À mesa comprida!", "Sentem, que há lugar!", "Saúde a quem ficou!",
                "Que os deuses vejam isto!", "Passa o pão!"};
        int next = 0;
        for (VerdenResidentEntity near : world.getEntitiesByClass(VerdenResidentEntity.class,
                player.getBoundingBox().expand(16.0), r -> r.isAlive() && !r.isBaby())) {
            near.say(cheers[next++ % cheers.length], 100);
            world.spawnParticles(ParticleTypes.FIREWORK, near.getX(), near.getY() + 2.5, near.getZ(),
                    20, 0.4, 0.4, 0.4, 0.05);
            if (next >= 10) break;
        }
        world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    private static VerdenResidentEntity second(ServerPlayerEntity player, Session session) {
        return session.other != null && player.getServerWorld().getEntity(session.other)
                instanceof VerdenResidentEntity other && other.isAlive() ? other : null;
    }

    /** Dá nome a cada fala quando são duas pessoas. */
    private static List<String> voiced(ServerPlayerEntity player, VerdenResidentEntity resident, Session session,
                                       List<String> lines) {
        VerdenResidentEntity other = second(player, session);
        if (!session.scene.kind().equals("roda") || other == null) return lines;
        return lines.stream().map(line -> line.startsWith("&")
                ? other.getGivenName() + ": " + line.substring(1)
                : resident.getGivenName() + ": " + line).toList();
    }

    /** Fim de cena: a amizade entra de uma vez, para sair no meio não render nada. */
    private static void finish(ServerPlayerEntity player, VerdenResidentEntity resident, Session session,
                               boolean postpone) {
        Prosa.Scene scene = session.scene;
        gain(player, resident, session.gain, postpone);
        session.gain = 0;
        if (postpone) return;
        String npc = resident.getUuid().toString();
        ProsaState state = ProsaState.get(player.getServerWorld());
        state.of(player.getUuid()).put(key(scene, "feito." + scene.id(), npc),
                new Prosa.Mark(npc, ResidentDialogueService.today(player)));
        state.markDirty();
    }

    private static void node(ServerPlayerEntity player, VerdenResidentEntity resident, Session session, String id) {
        Prosa.Node node = session.scene.nodes().get(id);
        if (node.choices().isEmpty()) {
            finish(player, resident, session, false);
            // As falas finais ficam na tela, e o menu volta junto.
            List<String> last = voiced(player, resident, session, node.lines());
            menu(player, resident, session, String.join("\n", last));
            return;
        }
        page(player, resident, session, voiced(player, resident, session, node.lines()), node.choices());
    }

    private static void page(ServerPlayerEntity player, VerdenResidentEntity resident, Session session,
                             List<String> lines, List<Prosa.Choice> choices) {
        session.choices = choices;
        send(player, resident, lines, labelsIds(choices), labels(choices));
    }

    private static List<String> labelsIds(List<Prosa.Choice> choices) {
        return choices.stream().map(c -> c.take() != null ? "entregar" : c.postpone() ? "voltar" : "conversar").toList();
    }

    private static List<String> labels(List<Prosa.Choice> choices) {
        return choices.stream().map(Prosa.Choice::label).toList();
    }

    /** Ganhos repetíveis obedecem ao limite diário por morador. */
    private static void gain(ServerPlayerEntity player, VerdenResidentEntity resident, int amount, boolean capped) {
        if (amount <= 0) return;
        long day = ResidentDialogueService.today(player);
        if (capped) {
            ProsaState state = ProsaState.get(player.getServerWorld());
            String key = "ganho@" + resident.getUuid();
            Prosa.Mark mark = state.of(player.getUuid()).get(key);
            int used = mark != null && mark.day() == day ? Integer.parseInt(mark.npc()) : 0;
            amount = Math.min(amount, Prosa.DAILY_GAIN - used);
            if (amount <= 0) return;
            state.of(player.getUuid()).put(key, new Prosa.Mark(Integer.toString(used + amount), day));
            state.markDirty();
        }
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        var before = progress.villagerBond(player.getUuid(), resident.getUuid());
        progress.addAffinity(player.getUuid(), resident.getUuid(), resident.getGivenName(), day, amount);
        ResidentConversationService.announceMilestone(player, resident, before);
    }

    private static Item item(String id) {
        return Registries.ITEM.get(Identifier.of(id));
    }

    private static void send(ServerPlayerEntity player, VerdenResidentEntity resident, List<String> lines,
                             List<String> ids, List<String> labels) {
        resident.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        List<String> speech = lines.stream().flatMap(line -> line.lines()).toList();
        ServerPlayNetworking.send(player, new ProsaPayload(resident.getId(), speech, List.copyOf(ids),
                List.copyOf(labels), RelationshipService.card(player, resident)));
    }
}
