package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.BondPolicy;
import io.github.lukvi.verdenworld.core.Location;
import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.RelationshipState;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.command.CommandManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Conversas, namoro, noivado, casamento e a vida a dois com os moradores. */
public final class RelationshipService {
    /** Prefixo dos pedidos vindos da tela de laços. */
    public static final String PREFIX = "laco:";
    /** O morador mudou para a casa do jogador; a distribuição de casas não mexe nele. */
    public static final String MOVED_TAG = "verden_mora_junto";
    private static final String TAG = "verden_par:";

    private RelationshipService() { }

    /** {@code /verden laco amizade N} e {@code /verden laco dias}: para testar sem esperar. */
    private static void commands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) ->
                dispatcher.register(CommandManager.literal("verden").then(CommandManager.literal("laco")
                        .requires(source -> source.hasPermissionLevel(2))
                        .then(CommandManager.literal("amizade").then(CommandManager
                                .argument("pontos", IntegerArgumentType.integer(1, BondPolicy.FULL_AFFINITY))
                                .executes(context -> cheat(context.getSource().getPlayerOrThrow(),
                                        IntegerArgumentType.getInteger(context, "pontos")))))
                        .then(CommandManager.literal("dias")
                                .executes(context -> cheat(context.getSource().getPlayerOrThrow(), 0))))));
    }

    /** Com pontos, sobe a amizade; sem, faz passar os dias de espera do morador mais próximo. */
    private static int cheat(ServerPlayerEntity player, int points) {
        VerdenResidentEntity resident = player.getServerWorld().getEntitiesByClass(VerdenResidentEntity.class,
                        player.getBoundingBox().expand(6.0), r -> r.isAlive() && !r.isBaby()).stream()
                .min(java.util.Comparator.comparingDouble(player::squaredDistanceTo)).orElse(null);
        if (resident == null) {
            player.sendMessage(Text.literal("Chegue perto de um morador."), false);
            return 0;
        }
        RelationshipState.Tie tie = tie(player, resident);
        if (points > 0) {
            gain(player, resident, points);
            tie.flirts = Math.max(tie.flirts, BondPolicy.DATE_FLIRTS);
        } else {
            tie.since -= BondPolicy.ENGAGE_DAYS;
            tie.chatDay = -1;
            tie.treatDay = -1;
        }
        dirty(player);
        player.sendMessage(Text.literal(resident.getGivenName() + ": amizade "
                + affinity(player, resident.getUuid()) + ". " + next(player, resident)), false);
        return 1;
    }

    public static void register() {
        commands();
        // Quem divide a vida com um jogador não morre numa escaramuça qualquer.
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (!(entity instanceof VerdenResidentEntity resident) || !isPartner(resident)
                    || PartyService.inParty(resident)
                    || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
            resident.setHealth(resident.getMaxHealth() * 0.5F);
            resident.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 400, 3));
            return false;
        });
    }

    private static UUID partnerTag(VerdenResidentEntity resident) {
        for (String tag : resident.getCommandTags()) {
            if (!tag.startsWith(TAG)) continue;
            try {
                return UUID.fromString(tag.substring(TAG.length()));
            } catch (IllegalArgumentException invalid) {
                return null;
            }
        }
        return null;
    }

    public static boolean isPartner(VerdenResidentEntity resident) {
        return partnerTag(resident) != null;
    }

    static boolean isPartnerOf(ServerPlayerEntity player, VerdenResidentEntity resident) {
        return player.getUuid().equals(partnerTag(resident));
    }

    /** Guardas do rei e personagens das missões não entram em romance. */
    static boolean romanceable(VerdenResidentEntity resident) {
        String profile = resident.getProfileId();
        return !resident.isBaby() && (profile.startsWith("local") || profile.equals("traveler")
                || profile.equals("market_vendor") || profile.equals("nagdaar_patrol"));
    }

    static boolean canChat(VerdenResidentEntity resident) {
        return !ResidentProfile.isCourt(resident.getProfileId());
    }

    private static int affinity(ServerPlayerEntity player, UUID resident) {
        return PartyService.affinity(player, resident);
    }

    private static BondPolicy.Status status(RelationshipState.Tie tie) {
        for (BondPolicy.Status status : BondPolicy.Status.values())
            if (status.name().equals(tie.status)) return status;
        return BondPolicy.Status.NONE;
    }

    /** O registro com este morador, já com o ofício e o lugar atualizados. */
    private static RelationshipState.Tie tie(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState state = RelationshipState.get(player.getServerWorld());
        RelationshipState.Tie tie = state.of(player.getUuid(), resident.getUuid());
        Location location = ResidentDialogueService.location(resident);
        String role = (ResidentProfile.isCourt(resident.getProfileId())
                ? resident.getResidentProfile().occupation()
                : resident.getIdentity().race() + " · " + resident.getIdentity().characterClass())
                + (location == null ? "" : " · " + location.name);
        if (!role.equals(tie.role)) {
            tie.role = role;
            state.markDirty();
        }
        return tie;
    }

    private static void dirty(ServerPlayerEntity player) {
        RelationshipState.get(player.getServerWorld()).markDirty();
    }

    /** Como a última frase ou presente foi recebido; vai no próximo cartão e some. */
    private static final java.util.Map<java.util.UUID, String> MOOD = new java.util.HashMap<>();

    static void mood(ServerPlayerEntity player, String mood) {
        MOOD.put(player.getUuid(), mood);
    }

    /** O cartão que acompanha cada página de conversa. */
    static NbtCompound card(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        int affinity = affinity(player, resident.getUuid());
        boolean mine = status(tie) != BondPolicy.Status.NONE;
        NbtCompound card = new NbtCompound();
        card.putString("name", resident.getGivenName());
        String mood = MOOD.remove(player.getUuid());
        card.putString("mood", mood == null ? "" : mood);
        card.putString("role", tie.role);
        card.putString("stage", BondPolicy.stage(affinity, status(tie)));
        card.putInt("affinity", affinity);
        card.putString("status", mine ? tie.status : "NONE");
        card.putString("temperament", NpcSheet.temperament(resident.getUuid()).title);
        card.putInt("chats", !canChat(resident) ? -1 : BondPolicy.CHATS_PER_DAY
                - (tie.chatDay == ResidentDialogueService.today(player) ? tie.chats : 0));
        return card;
    }

    /** Uma conversa sobre um assunto; devolve a resposta do morador. */
    static String talk(ServerPlayerEntity player, VerdenResidentEntity resident, BondPolicy.Topic topic) {
        if (!canChat(resident)) return "Não é hora para isso.";
        RelationshipState.Tie tie = tie(player, resident);
        long day = ResidentDialogueService.today(player);
        if (tie.chatDay != day) {
            tie.chatDay = day;
            tie.chats = 0;
            tie.today = 0;
        }
        if (topic == BondPolicy.Topic.FLIRT && !romanceable(resident)) return "Melhor não. Falemos de outra coisa.";
        if (tie.chats >= BondPolicy.CHATS_PER_DAY) return "Já conversamos bastante por hoje. Volte amanhã.";
        if ((tie.today & 1 << topic.ordinal()) != 0) return "Disso a gente já falou hoje. Tente outro assunto.";
        var temperament = NpcSheet.temperament(resident.getUuid());
        int affinity = affinity(player, resident.getUuid());
        BondPolicy.Reaction reaction = BondPolicy.react(temperament, topic, affinity);
        tie.chats++;
        tie.today |= 1 << topic.ordinal();
        boolean early = topic == BondPolicy.Topic.FLIRT && affinity < BondPolicy.FLIRT_AFFINITY;
        if (!early) {
            if (reaction == BondPolicy.Reaction.LOVE) tie.liked |= 1 << topic.ordinal();
            if (reaction == BondPolicy.Reaction.DISLIKE) tie.disliked |= 1 << topic.ordinal();
        }
        if (topic == BondPolicy.Topic.FLIRT && reaction.gain > 0) tie.flirts++;
        dirty(player);
        gain(player, resident, reaction.gain);
        mood(player, reaction == BondPolicy.Reaction.DISLIKE || early ? "dislike"
                : reaction == BondPolicy.Reaction.LOVE ? "love" : reaction == BondPolicy.Reaction.LIKE ? "like" : "");
        ServerWorld world = player.getServerWorld();
        if (reaction.gain >= 2) world.spawnParticles(
                topic == BondPolicy.Topic.FLIRT ? ParticleTypes.HEART : ParticleTypes.HAPPY_VILLAGER,
                resident.getX(), resident.getY() + 2.1, resident.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
        if (reaction == BondPolicy.Reaction.DISLIKE) world.spawnParticles(ParticleTypes.SMOKE,
                resident.getX(), resident.getY() + 2.1, resident.getZ(), 8, 0.2, 0.1, 0.2, 0.01);
        return early ? BondPolicy.refuseFlirt(temperament) : BondPolicy.line(temperament, topic);
    }

    private static void gain(ServerPlayerEntity player, VerdenResidentEntity resident, int amount) {
        if (amount <= 0) return;
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        var before = progress.villagerBond(player.getUuid(), resident.getUuid());
        progress.addAffinity(player.getUuid(), resident.getUuid(), resident.getGivenName(),
                ResidentDialogueService.today(player), amount);
        ResidentConversationService.announceMilestone(player, resident, before);
    }

    /** Um presente de que a pessoa gostou revela o gosto dela na tela de laços. */
    static void likedGift(ServerPlayerEntity player, VerdenResidentEntity resident) {
        tie(player, resident).giftsKnown = true;
        dirty(player);
    }

    static String next(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        return BondPolicy.next(affinity(player, resident.getUuid()), status(tie), tie.flirts,
                ResidentDialogueService.today(player) - tie.since);
    }

    /** Os passos possíveis agora com este morador. */
    static List<String> options(ServerPlayerEntity player, VerdenResidentEntity resident) {
        List<String> options = new ArrayList<>();
        if (!romanceable(resident)) return options;
        RelationshipState.Tie tie = tie(player, resident);
        switch (status(tie)) {
            case NONE -> options.add("namorar");
            case DATING -> options.add("noivar");
            case ENGAGED -> options.add("casar");
            case MARRIED -> options.add("morar");
        }
        if (status(tie) != BondPolicy.Status.NONE) options.add("terminar");
        return options;
    }

    static String date(ServerPlayerEntity player, VerdenResidentEntity resident) {
        if (!romanceable(resident)) return "Melhor continuarmos como estamos.";
        RelationshipState state = RelationshipState.get(player.getServerWorld());
        if (state.partner(player.getUuid()) != null || PlayerSocialService.hasPartner(player)) return "Você já tem alguém. Não me peça isso.";
        if (partnerTag(resident) != null) return "Meu coração já tem dono.";
        RelationshipState.Tie tie = tie(player, resident);
        if (!BondPolicy.canDate(affinity(player, resident.getUuid()), status(tie), tie.flirts))
            return "Ainda é cedo. Vamos nos conhecer mais.";
        commit(player, resident, tie, BondPolicy.Status.DATING);
        resident.addCommandTag(TAG + player.getUuid());
        resident.setPersistent();
        hearts(resident);
        announce(player, resident.getGivenName() + " aceitou namorar você.");
        return "Achei que você nunca ia perguntar. Sim.";
    }

    static String engage(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        if (status(tie) != BondPolicy.Status.DATING || !isPartnerOf(player, resident))
            return "Uma coisa de cada vez.";
        if (!BondPolicy.canEngage(affinity(player, resident.getUuid()),
                ResidentDialogueService.today(player) - tie.since))
            return "Quero, um dia. Vamos viver mais um pouco juntos antes.";
        ItemStack ring = ring(player);
        if (ring == null) return "Sem aliança? Peça direito, com uma na mão.";
        if (!player.isCreative()) ring.decrement(1);
        commit(player, resident, tie, BondPolicy.Status.ENGAGED);
        hearts(resident);
        announce(player, "Você e " + resident.getGivenName() + " estão noivos.");
        return "Sim! Mil vezes sim. Vou usar sempre.";
    }

    private static ItemStack ring(ServerPlayerEntity player) {
        for (Hand hand : Hand.values())
            if (player.getStackInHand(hand).isOf(VerdenWorldMod.ALIANCA)) return player.getStackInHand(hand);
        return null;
    }

    static String wed(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        if (status(tie) != BondPolicy.Status.ENGAGED || !isPartnerOf(player, resident))
            return "Primeiro o noivado.";
        if (!BondPolicy.canWed(affinity(player, resident.getUuid()),
                ResidentDialogueService.today(player) - tie.since))
            return "Calma! Deixe o dia do noivado passar e a festa será melhor.";
        commit(player, resident, tie, BondPolicy.Status.MARRIED);
        ceremony(player, resident);
        return "De hoje em diante, a sua estrada é a minha.";
    }

    /** Sinos, pétalas e os vizinhos comemorando. */
    private static void ceremony(ServerPlayerEntity player, VerdenResidentEntity resident) {
        ServerWorld world = player.getServerWorld();
        hearts(resident);
        world.spawnParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 3.0, player.getZ(),
                220, 3.0, 1.0, 3.0, 0.02);
        world.spawnParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 4.0, player.getZ(),
                90, 1.5, 1.0, 1.5, 0.12);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 2.0F, 1.0F);
        world.playSound(null, player.getBlockPos(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundCategory.PLAYERS, 0.8F, 1.0F);
        for (VerdenResidentEntity guest : world.getEntitiesByClass(VerdenResidentEntity.class,
                player.getBoundingBox().expand(16.0), other -> other != resident && other.isAlive())) {
            guest.getLookControl().lookAt(player, 60.0F, 60.0F);
            guest.swingHand(Hand.MAIN_HAND);
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, guest.getX(), guest.getY() + 2.1, guest.getZ(),
                    4, 0.3, 0.2, 0.3, 0.0);
        }
        world.getServer().getPlayerManager().broadcast(Text.literal("♥ " + player.getGameProfile().getName()
                + " e " + resident.getGivenName() + " se casaram!").formatted(Formatting.LIGHT_PURPLE), false);
    }

    private static void commit(ServerPlayerEntity player, VerdenResidentEntity resident,
                               RelationshipState.Tie tie, BondPolicy.Status status) {
        tie.status = status.name();
        tie.since = ResidentDialogueService.today(player);
        dirty(player);
    }

    private static void hearts(VerdenResidentEntity resident) {
        ((ServerWorld) resident.getWorld()).spawnParticles(ParticleTypes.HEART, resident.getX(),
                resident.getY() + 2.0, resident.getZ(), 16, 0.5, 0.4, 0.5, 0.0);
    }

    private static void announce(ServerPlayerEntity player, String line) {
        player.sendMessage(Text.literal("♥ " + line).formatted(Formatting.LIGHT_PURPLE), false);
    }

    static String moveIn(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        if (status(tie) != BondPolicy.Status.MARRIED || !isPartnerOf(player, resident))
            return "Depois do casamento a gente fala de casa.";
        resident.addCommandTag(MOVED_TAG);
        resident.setHomeAnchor(player.getBlockPos());
        resident.setAmbientAnchor(player.getBlockPos());
        return "Este é o nosso canto, então. Vou cuidar bem dele.";
    }

    static String breakUp(ServerPlayerEntity player, VerdenResidentEntity resident) {
        RelationshipState.Tie tie = tie(player, resident);
        if (!isPartnerOf(player, resident)) return "Não há o que terminar.";
        tie.status = BondPolicy.Status.NONE.name();
        tie.flirts = 0;
        dirty(player);
        resident.removeCommandTag(TAG + player.getUuid());
        resident.removeCommandTag(MOVED_TAG);
        return "Entendo. Cuide-se.";
    }

    /** A saudação de quem é par do jogador; no casamento, um mimo por dia. Null para os demais. */
    static String greeting(ServerPlayerEntity player, VerdenResidentEntity resident) {
        if (!isPartnerOf(player, resident)) return null;
        RelationshipState.Tie tie = tie(player, resident);
        var temperament = NpcSheet.temperament(resident.getUuid());
        long day = ResidentDialogueService.today(player);
        if (status(tie) == BondPolicy.Status.MARRIED && tie.treatDay != day) {
            tie.treatDay = day;
            dirty(player);
            Item treat = switch (temperament) {
                case BRAVE -> Items.COOKED_BEEF;
                case CAUTIOUS -> Items.BREAD;
                case KIND -> Items.HONEY_BOTTLE;
                case GRUMPY -> Items.BAKED_POTATO;
                case CURIOUS -> Items.EXPERIENCE_BOTTLE;
                case CHEERFUL -> Items.PUMPKIN_PIE;
            };
            player.getInventory().offerOrDrop(new ItemStack(treat, temperament == NpcSheet.Temperament.CURIOUS ? 1 : 3));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 600, 0));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 6000, 0));
            announce(player, resident.getGivenName() + " preparou um mimo para você.");
        }
        return BondPolicy.partnerGreeting(temperament, status(tie));
    }

    static void handle(ServerPlayerEntity player, String request) {
        if (!request.equals(PREFIX + "abrir")) return;
        PlayerProgressState progress = PlayerProgressState.get(player.getServerWorld());
        RelationshipState state = RelationshipState.get(player.getServerWorld());
        UUID partner = state.partner(player.getUuid());
        List<PlayerProgressState.VillagerBond> bonds =
                new ArrayList<>(progress.closestVillagers(player.getUuid(), 40));
        if (partner != null) {
            var own = progress.villagerBond(player.getUuid(), partner);
            if (own != null) {
                bonds.remove(own);
                bonds.add(0, own);
            }
        }
        long day = ResidentDialogueService.today(player);
        NbtList ties = new NbtList();
        for (var bond : bonds) {
            RelationshipState.Tie tie = state.of(player.getUuid(), bond.id());
            var temperament = NpcSheet.temperament(bond.id());
            BondPolicy.Status status = status(tie);
            NbtCompound e = new NbtCompound();
            e.putString("name", bond.name());
            e.putString("stage", BondPolicy.stage(bond.affinity(), status));
            e.putInt("affinity", bond.affinity());
            e.putString("status", status.name());
            e.putString("temperament", temperament.title);
            e.putString("role", tie.role);
            e.putString("likes", topics(tie.liked));
            e.putString("dislikes", topics(tie.disliked));
            e.putString("gifts", tie.giftsKnown || bond.affinity() >= 25 ? BondPolicy.gifts(temperament) : "");
            e.putString("next", BondPolicy.next(bond.affinity(), status, tie.flirts, day - tie.since));
            ties.add(e);
        }
        NbtCompound data = new NbtCompound();
        data.putString("screen", "lacos");
        data.put("ties", ties);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    private static String topics(int mask) {
        List<String> names = new ArrayList<>();
        for (BondPolicy.Topic topic : BondPolicy.Topic.values())
            if ((mask & 1 << topic.ordinal()) != 0) names.add(topic.label);
        return String.join(", ", names);
    }
}
