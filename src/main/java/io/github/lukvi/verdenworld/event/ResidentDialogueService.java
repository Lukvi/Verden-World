package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.player.GiftState;
import net.minecraft.util.Formatting;
import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.FamePolicy;
import io.github.lukvi.verdenworld.core.GossipPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.PlayerProgress;
import io.github.lukvi.verdenworld.core.QuestPolicy;
import io.github.lukvi.verdenworld.core.SettlementLore;
import io.github.lukvi.verdenworld.core.VerdenCalendar;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenDialogueChoicePayload;
import io.github.lukvi.verdenworld.network.VerdenDialoguePayload;
import io.github.lukvi.verdenworld.player.ErrandState;
import io.github.lukvi.verdenworld.player.FameState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Conversa de RPG: assuntos, conhecimento local e encargos. */
public final class ResidentDialogueService {
    private static final double MAX_DISTANCE_SQUARED = 8.0 * 8.0;
    /** Só para variar a resposta sobre o lugar; não precisa ser salvo. */
    private static final Map<UUID, Integer> LORE_TURN = new HashMap<>();

    private ResidentDialogueService() { }

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(VerdenDialogueChoicePayload.ID, (payload, context) ->
                context.server().execute(() -> choose(context.player(), payload)));
    }

    public static void open(ServerPlayerEntity player, VerdenResidentEntity resident) {
        JourneyService.talked(player);
        PlayerProgressState.VillagerBond bond = PlayerProgressState.get(player.getServerWorld())
                .villagerBond(player.getUuid(), resident.getUuid());
        boolean familiar = bond != null && bond.affinity() >= 3;
        ResidentProfile profile = resident.getResidentProfile();
        List<Text> lines = new ArrayList<>();
        String close = RelationshipService.greeting(player, resident);
        lines.add(close != null ? Text.literal(close)
                : Text.translatable(ResidentConversationService.greetingKey(profile.id(), familiar),
                        profile.displayName()));
        String fame = FamePolicy.greeting(reputation(player, resident),
                FameState.get(player.getServerWorld()).title(player.getUuid()),
                ResidentProfile.NAGDAAR_PATROL.id().equals(profile.id()));
        if (!fame.isEmpty()) lines.add(Text.literal(fame));
        String gossip = GossipService.greeting(player, resident);
        if (!gossip.isEmpty()) lines.add(Text.literal(gossip).formatted(Formatting.ITALIC));
        ErrandState.Active mine = ErrandState.get(player.getServerWorld()).from(player.getUuid(), resident.getUuid());
        if (mine != null && QuestPolicy.DELIVERY.equals(mine.kind()) && ParcelService.give(player,
                ParcelService.errandKey(mine), ParcelService.name(mine.target()), ParcelService.name(mine.settlement())))
            lines.add(Text.literal("Perdeu o pacote? Tome outro, e cuide deste."));
        ErrandState.Active arriving = pendingDelivery(player, resident);
        if (arriving != null) lines.add(Text.literal("Isso aí é uma encomenda de "
                + ParcelService.name(arriving.settlement()) + "? Pode me entregar."));
        resident.introduceSelf();
        send(player, resident, lines);
    }

    private static int reputation(ServerPlayerEntity player, VerdenResidentEntity resident) {
        Location location = location(resident);
        return location == null ? 0 : PlayerProgressState.get(player.getServerWorld())
                .regionalReputation(player.getUuid(), location.region);
    }

    private static void choose(ServerPlayerEntity player, VerdenDialogueChoicePayload payload) {
        if (!player.isAlive() || player.isSpectator()) return;
        var target = player.getServerWorld().getEntityById(payload.entityId());
        if (!(target instanceof VerdenResidentEntity)) {
            // Caravanas, patrulhas e a gente das outras regiões.
            if (target != null) FolkTalkService.choose(player, target, payload.option());
            return;
        }
        if (!(target instanceof VerdenResidentEntity resident)
                || !resident.isAlive() || resident.isIntroductionCrowd()
                || player.squaredDistanceTo(resident) > MAX_DISTANCE_SQUARED) return;
        resident.getNavigation().stop();
        resident.getLookControl().lookAt(player, 30.0F, 30.0F);
        switch (payload.option()) {
            case "lugar" -> {
                int turn = LORE_TURN.merge(player.getUuid(), 1, Integer::sum) - 1;
                say(player, resident, SettlementLore.about(settlementId(resident), turn));
            }
            case "novidades" -> news(player, resident);
            case "pessoa" -> {
                List<Text> about = new ArrayList<>(List.of(
                        Text.literal(about(resident.getResidentProfile(), resident)),
                        Text.literal(NpcSheet.temperament(resident.getUuid()).line), sheet(player, resident)));
                String home = FamilyService.describe(resident);
                if (!home.isEmpty()) about.add(1, Text.literal(home).formatted(Formatting.GOLD));
                send(player, resident, about);
            }
            case "presentear" -> gift(player, resident);
            case "prosa" -> ProsaService.openFromDialogue(player, resident);
            case "conversar" -> topics(player, resident, "Sobre o que quer falar?");
            case "historia", "piada", "elogio", "vida", "conselho", "flerte" -> topics(player, resident,
                    RelationshipService.talk(player, resident,
                            io.github.lukvi.verdenworld.core.BondPolicy.Topic.byId(payload.option())));
            case "vinculo" -> bond(player, resident, RelationshipService.next(player, resident));
            case "namorar" -> bond(player, resident, RelationshipService.date(player, resident));
            case "noivar" -> bond(player, resident, RelationshipService.engage(player, resident));
            case "casar" -> bond(player, resident, RelationshipService.wed(player, resident));
            case "morar" -> bond(player, resident, RelationshipService.moveIn(player, resident));
            case "terminar" -> send(player, resident, List.of(Text.literal("É isso mesmo que você quer?")),
                    "terminar_sim", "voltar");
            case "terminar_sim" -> bond(player, resident, RelationshipService.breakUp(player, resident));
            case "voltar" -> send(player, resident, List.of(Text.literal("Diga.")));
            case "convidar" -> say(player, resident, PartyService.invite(player, resident));
            case "grupo" -> {
                if (PartyService.member(resident) != null) PartyService.send(player, true);
            }
            case "ajuda" -> offer(player, resident);
            case "aceitar" -> accept(player, resident);
            case "entregar" -> deliver(player, resident);
            case "entregar_carta" -> handOver(player, resident);
            case "abandonar" -> {
                ErrandState.Active dropped = ErrandState.get(player.getServerWorld())
                        .from(player.getUuid(), resident.getUuid());
                if (dropped != null) ParcelService.take(player, ParcelService.errandKey(dropped));
                ErrandState.get(player.getServerWorld()).abandon(player.getUuid(), resident.getUuid());
                say(player, resident, "Sem problema. Outra pessoa dá um jeito.");
            }
            default -> { }
        }
    }

    private static void topics(ServerPlayerEntity player, VerdenResidentEntity resident, String line) {
        if (!RelationshipService.canChat(resident)) return;
        send(player, resident, List.of(Text.literal(line)),
                "historia", "piada", "elogio", "vida", "conselho", "flerte", "voltar");
    }

    private static void bond(ServerPlayerEntity player, VerdenResidentEntity resident, String line) {
        List<String> options = new ArrayList<>(RelationshipService.options(player, resident));
        options.add("voltar");
        send(player, resident, List.of(Text.literal(line)), options.toArray(String[]::new));
    }

    private static Text sheet(ServerPlayerEntity player, VerdenResidentEntity resident) {
        if (ResidentProfile.isCourt(resident.getProfileId()))
            return Text.literal(resident.getResidentProfile().occupation()).formatted(Formatting.GRAY);
        var identity = resident.getIdentity();
        var bond = PlayerProgressState.get(player.getServerWorld()).villagerBond(player.getUuid(), resident.getUuid());
        boolean fighter = ResidentProfile.NAGDAAR_PATROL.id().equals(resident.getResidentProfile().id());
        return Text.literal(identity.race() + " · " + identity.characterClass() + " (" + identity.subclass()
                + ") · nível " + NpcSheet.level(resident.getUuid(), fighter) + " · "
                + NpcSheet.temperament(resident.getUuid()).title + " · "
                + NpcSheet.friendship(bond == null ? 0 : bond.affinity())).formatted(Formatting.GRAY);
    }

    private static void gift(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ItemStack held = player.getMainHandStack();
        if (held.isEmpty()) {
            say(player, resident, "Um presente? Segure-o na mão e me mostre.");
            return;
        }
        GiftState gifts = GiftState.get(player.getServerWorld());
        if (gifts.givenOn(player.getUuid(), resident.getUuid(), today(player))) {
            say(player, resident, "Você já me agradou hoje. Guarde para outro dia.");
            return;
        }
        int value = NpcSheet.giftValue(NpcSheet.temperament(resident.getUuid()),
                Registries.ITEM.getId(held.getItem()).getPath(),
                held.contains(net.minecraft.component.DataComponentTypes.FOOD));
        if (value == 0) {
            say(player, resident, "Agradeço, mas não saberia o que fazer com isso.");
            return;
        }
        held.decrement(1);
        RelationshipService.mood(player, value > 1 ? "love" : "like");
        gifts.record(player.getUuid(), resident.getUuid(), today(player));
        if (value > 1) RelationshipService.likedGift(player, resident);
        GossipService.remember(player, resident, GossipPolicy.Deed.GIFT);
        if (value > 1) GossipService.record(player, resident.getBlockPos(), GossipPolicy.Deed.GIFT);
        PlayerProgressState state = PlayerProgressState.get(player.getServerWorld());
        var before = state.villagerBond(player.getUuid(), resident.getUuid());
        state.addAffinity(player.getUuid(), resident.getUuid(), resident.getGivenName(), today(player), value);
        ResidentConversationService.announceMilestone(player, resident, before);
        say(player, resident, value > 1 ? "Como sabia? Era exatamente disso que eu gostava!"
                : "Obrigado, vem em boa hora.");
    }

    private static String about(ResidentProfile profile, VerdenResidentEntity resident) {
        if (ResidentProfile.isCourt(profile.id()))
            return "Sirvo como " + profile.occupation().toLowerCase(java.util.Locale.ROOT) + ". É o que precisa saber.";
        String race = resident.getIdentity().race();
        if ("Sem ocupação definida".equals(profile.occupation())) {
            return "Eu? " + race + ", vivo por aqui e faço o que aparece. "
                    + profile.temperament() + ", é o que dizem.";
        }
        return "Meu trabalho: " + profile.occupation() + ". Gosto de falar sobre "
                + profile.interests().toLowerCase(java.util.Locale.ROOT) + ".";
    }

    private static void news(ServerPlayerEntity player, VerdenResidentEntity resident) {
        Location location = location(resident);
        if (location != null) {
            var news = PlayerProgressState.get(player.getServerWorld())
                    .regionalNews(location.region, today(player), 1);
            if (!news.isEmpty()) {
                say(player, resident, "Ouvi falar disto: " + news.get(0).event().title() + ".");
                return;
            }
        }
        say(player, resident, SettlementLore.of(settlementId(resident)).rumor());
    }

    private static void offer(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String refusal = ResidentProfile.isCourt(resident.getProfileId())
                ? "A corte tem quem cuide dos seus assuntos. Procure trabalho na cidade." : refusal(player, resident);
        if (refusal != null) {
            say(player, resident, refusal);
            return;
        }
        QuestPolicy.Quest quest = quest(player, resident);
        send(player, resident, List.of(Text.literal(quest.request()), terms(quest)), "aceitar", "adeus");
    }

    private static QuestPolicy.Quest quest(ServerPlayerEntity player, VerdenResidentEntity resident) {
        return QuestPolicy.offer(settlementId(resident), resident.getUuid(), today(player),
                destinations(location(resident)));
    }

    /** Os três povoados mais próximos servem de destino para entregas. */
    static List<QuestPolicy.Destination> destinations(Location from) {
        if (from == null) return List.of();
        return VerdenWorldMod.terrain().locations.stream()
                .filter(place -> place.isSettlement() && !place.pending && !place.id.equals(from.id))
                .map(place -> new QuestPolicy.Destination(place.id, place.name,
                        Math.hypot(place.x - from.x, place.z - from.z)))
                .sorted(java.util.Comparator.comparingDouble(QuestPolicy.Destination::distance))
                .limit(3)
                .toList();
    }

    private static void accept(ServerPlayerEntity player, VerdenResidentEntity resident) {
        if (refusal(player, resident) != null) return;
        QuestPolicy.Quest quest = quest(player, resident);
        ErrandState.get(player.getServerWorld()).accept(player.getUuid(), new ErrandState.Active(
                resident.getUuid(), settlementId(resident), quest.kind(), quest.itemId(), quest.target(),
                quest.amount(), 0, quest.monters(), quest.experience()));
        // Quem deu o encargo não pode desaparecer antes de recebê-lo.
        resident.setPersistent();
        if (!QuestPolicy.DELIVERY.equals(quest.kind())) {
            say(player, resident, QuestPolicy.HUNT.equals(quest.kind())
                    ? "Obrigado. Marquei no seu mapa (M) onde eles rondam." : "Obrigado. Volte aqui quando terminar. Marquei no seu mapa (M).");
            return;
        }
        ParcelService.give(player, "encargo:" + resident.getUuid(), ParcelService.name(quest.target()),
                ParcelService.name(settlementId(resident)));
        say(player, resident, "Aqui está a encomenda. Leve a " + ParcelService.name(quest.target())
                + ": marquei no seu mapa (M).");
    }

    /** Motivo para não haver encargo agora; null quando o morador pode pedir. */
    private static String refusal(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String profile = resident.getProfileId();
        if (ResidentProfile.TRAVELER.id().equals(profile)) return "Estou só de passagem, não tenho o que pedir.";
        if (ResidentProfile.NAGDAAR_PATROL.id().equals(profile)) return "Estou em serviço. Siga seu caminho.";
        ErrandState state = ErrandState.get(player.getServerWorld());
        if (state.from(player.getUuid(), resident.getUuid()) != null) return "Primeiro termine o que já pedi.";
        if (state.active(player.getUuid()).size() >= QuestPolicy.MAX_ACTIVE)
            return "Você já tem encargos demais. Termine algum primeiro.";
        if (state.doneToday(player.getUuid(), resident.getUuid(), today(player))) return "Por hoje já me ajudou bastante.";
        return null;
    }

    private static void deliver(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ErrandState.Active errand = ErrandState.get(player.getServerWorld())
                .from(player.getUuid(), resident.getUuid());
        if (errand == null || QuestPolicy.DELIVERY.equals(errand.kind())) return;
        if (QuestPolicy.HUNT.equals(errand.kind())) {
            if (errand.progress() < errand.amount()) {
                say(player, resident, "Ainda não. Você derrubou " + errand.progress() + " de " + errand.amount() + ".");
                return;
            }
        } else if (!takeItems(player, resident, errand)) {
            return;
        }
        finish(player, resident, errand);
    }

    private static boolean takeItems(ServerPlayerEntity player, VerdenResidentEntity resident,
                                     ErrandState.Active errand) {
        int available = available(player, errand);
        if (available < errand.amount()) {
            send(player, resident, List.of(Text.literal("Ainda falta. Você tem " + available + " de " + errand.amount() + ":"),
                    item(errand.itemId()).getName()));
            return false;
        }
        consume(player, errand);
        return true;
    }

    static int available(ServerPlayerEntity player, ErrandState.Active errand) {
        Item item = item(errand.itemId());
        var inventory = player.getInventory();
        int available = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (inventory.getStack(slot).isOf(item)) available += inventory.getStack(slot).getCount();
        }
        return available;
    }

    static void consume(ServerPlayerEntity player, ErrandState.Active errand) {
        Item item = item(errand.itemId());
        var inventory = player.getInventory();
        int remaining = errand.amount();
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (!stack.isOf(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.decrement(taken);
            remaining -= taken;
        }
        inventory.markDirty();
    }

    /** Uma entrega pode ser recebida por qualquer morador do destino. */
    private static void handOver(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ErrandState.Active errand = pendingDelivery(player, resident);
        if (errand == null) return;
        if (!ParcelService.has(player, ParcelService.errandKey(errand))) {
            say(player, resident, "Cadê o pacote? Volte a " + ParcelService.name(errand.settlement())
                    + " que eles dão outro.");
            return;
        }
        finish(player, resident, errand);
    }

    private static ErrandState.Active pendingDelivery(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String here = settlementId(resident);
        return ErrandState.get(player.getServerWorld()).active(player.getUuid()).stream()
                .filter(errand -> QuestPolicy.DELIVERY.equals(errand.kind()) && errand.target().equals(here))
                .findFirst().orElse(null);
    }

    private static void finish(ServerPlayerEntity player, VerdenResidentEntity resident, ErrandState.Active errand) {
        int monters = reward(player, errand, location(resident));
        var place = location(resident);
        MailService.send(player, QuestPolicy.HUNT.equals(errand.kind()) ? io.github.lukvi.verdenworld.core.MailPolicy.Kind.HUNT
                        : QuestPolicy.DELIVERY.equals(errand.kind()) ? io.github.lukvi.verdenworld.core.MailPolicy.Kind.DELIVERY
                        : io.github.lukvi.verdenworld.core.MailPolicy.Kind.FETCH,
                resident.getName().getString(), place == null ? "Verden" : place.name, "");
        GossipPolicy.Deed deed = QuestPolicy.HUNT.equals(errand.kind()) ? GossipPolicy.Deed.HUNT
                : QuestPolicy.DELIVERY.equals(errand.kind()) ? GossipPolicy.Deed.DELIVERY : GossipPolicy.Deed.ERRAND;
        GossipService.remember(player, resident, deed);
        GossipService.record(player, resident.getBlockPos(), deed);
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        var previous = ResidentConversationService.recordInteraction(player, resident, progress, today(player));
        ResidentConversationService.announceMilestone(player, resident, previous);
        say(player, resident, "Chegou em boa hora. Aqui estão " + monters + " Mønters, e minha gratidão.");
    }

    /** Fecha o encargo e paga moeda, experiência, reputação e fama. Devolve os Mønters pagos. */
    static int reward(ServerPlayerEntity player, ErrandState.Active errand, Location location) {
        List<String> titles = FamePolicy.unlocked(FameService.deeds(player));
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        int monters = FamePolicy.reward(errand.monters(), location == null ? 0
                : progress.regionalReputation(player.getUuid(), location.region));
        ErrandState.get(player.getServerWorld()).complete(player.getUuid(), errand, today(player));
        if (QuestPolicy.DELIVERY.equals(errand.kind())) ParcelService.take(player, ParcelService.errandKey(errand));
        player.getInventory().offerOrDrop(new ItemStack(VerdenWorldMod.MONTER, monters));
        PlayerSkillEvents.award(player.getServerWorld(), player, PlayerProgress.Skill.SOCIAL, errand.experience());
        progress.earnCharacterExperience(player.getUuid(), errand.experience());
        if (location != null) progress.earnRegionalReputation(player.getUuid(), location.region,
                QuestPolicy.FETCH.equals(errand.kind()) ? 3 : 4);
        FameState fame = FameState.get(player.getServerWorld());
        fame.record(player.getUuid(), "errands");
        if (QuestPolicy.HUNT.equals(errand.kind())) fame.record(player.getUuid(), "hunts");
        if (QuestPolicy.DELIVERY.equals(errand.kind())) fame.record(player.getUuid(), "deliveries");
        FameService.announceNew(player, titles);
        return monters;
    }

    private static void say(ServerPlayerEntity player, VerdenResidentEntity resident, String line) {
        send(player, resident, List.of(Text.literal(line)));
    }

    /** Sem opções explícitas, mostra o menu de assuntos (mais o encargo pendente com este morador). */
    private static void send(ServerPlayerEntity player, VerdenResidentEntity resident, List<Text> lines,
                             String... explicit) {
        List<String> options = new ArrayList<>(List.of(explicit));
        if (options.isEmpty()) {
            ErrandState.Active errand = ErrandState.get(player.getServerWorld())
                    .from(player.getUuid(), resident.getUuid());
            if (errand != null && !QuestPolicy.DELIVERY.equals(errand.kind())) options.add("entregar");
            if (pendingDelivery(player, resident) != null) options.add(0, "entregar_carta");
            if (RelationshipService.canChat(resident)) {
                options.add("conversar");
                if (!resident.isBaby()) options.add("prosa");
            }
            if (RelationshipService.romanceable(resident) && PartyService.affinity(player, resident.getUuid())
                    >= io.github.lukvi.verdenworld.core.BondPolicy.FRIEND_AFFINITY) options.add("vinculo");
            options.add("lugar");
            options.add("novidades");
            options.add("pessoa");
            options.add("ajuda");
            if (errand != null) options.add("abandonar");
            options.add("presentear");
            if (player.getUuid().equals(PartyService.leader(resident))) options.add("grupo");
            else if (!ResidentProfile.isCourt(resident.getProfileId())) options.add("convidar");
            options.add("adeus");
        }
        ResidentProfile profile = resident.getResidentProfile();
        Location location = location(resident);
        resident.swingHand(net.minecraft.util.Hand.MAIN_HAND);
        String speaker = resident.getGivenName() + (location == null ? "" : " · " + location.name);
        ServerPlayNetworking.send(player, new VerdenDialoguePayload(resident.getId(), Text.literal(speaker),
                lines, List.copyOf(options),
                RelationshipService.card(player, resident)));
    }

    private static Text terms(QuestPolicy.Quest quest) {
        var reward = Text.literal("  ·  Recompensa: " + quest.monters() + " Mønters");
        if (QuestPolicy.FETCH.equals(quest.kind()))
            return Text.literal("Pedido: " + quest.amount() + " × ").append(item(quest.itemId()).getName()).append(reward);
        return Text.literal(QuestPolicy.HUNT.equals(quest.kind())
                ? "Caçada: " + quest.amount() + " " + QuestPolicy.preyName(quest.target())
                : "Entrega").append(reward);
    }

    private static Item item(String id) {
        return Registries.ITEM.get(Identifier.of(id));
    }

    static long today(ServerPlayerEntity player) {
        return VerdenCalendar.atWorldTicks(PlayerProgressState.persistentWorldTime(player.getServerWorld())).dayOfWorld();
    }

    /** Povoado mais próximo do morador, ignorando florestas, lagos e outros pontos do atlas. */
    static Location location(VerdenResidentEntity resident) {
        Location nearest = null;
        double best = 900.0 * 900.0;
        for (Location candidate : VerdenWorldMod.terrain().locations) {
            if (!candidate.isSettlement()) continue;
            double dx = candidate.x - resident.getX(), dz = candidate.z - resident.getZ();
            double distance = dx * dx + dz * dz;
            if (distance < best) {
                best = distance;
                nearest = candidate;
            }
        }
        return nearest;
    }

    static String settlementId(VerdenResidentEntity resident) {
        Location location = location(resident);
        return location == null ? null : location.id;
    }
}
