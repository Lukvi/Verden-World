package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.CompanionPolicy;
import io.github.lukvi.verdenworld.core.NpcCombatPolicy;
import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.core.PartyPolicy;
import io.github.lukvi.verdenworld.entity.ResidentProfile;
import io.github.lukvi.verdenworld.entity.VerdenResidentEntity;
import io.github.lukvi.verdenworld.network.VerdenPartyPayload;
import io.github.lukvi.verdenworld.player.CompanionState;
import io.github.lukvi.verdenworld.player.PartyState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.WalkTarget;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** O grupo: convites, seguir e esperar, posturas, queda em combate e o que o painel mostra. */
public final class PartyService {
    /** Prefixo dos pedidos vindos da tela do grupo. */
    public static final String PREFIX = "grupo:";
    private static final String TAG = "verden_grupo:";
    private static final double FOLLOW_SQUARED = 4.0 * 4.0;
    private static final double TELEPORT_SQUARED = 24.0 * 24.0;

    private static final Map<UUID, NbtCompound> SENT = new HashMap<>();

    private PartyService() { }

    public static void register() {
        ServerTickEvents.END_WORLD_TICK.register(PartyService::tick);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SENT.remove(handler.player.getUuid()));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            // O líder não fere o próprio grupo sem querer.
            if (!(entity instanceof VerdenResidentEntity resident)) return true;
            UUID leader = leader(resident);
            return leader == null || source.getAttacker() == null || !source.getAttacker().getUuid().equals(leader);
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !fall(entity, source));
    }

    /** Quem lidera o grupo deste morador, ou null. */
    public static UUID leader(VerdenResidentEntity resident) {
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

    public static boolean inParty(VerdenResidentEntity resident) {
        return leader(resident) != null;
    }

    /** O registro do morador no grupo; null se ele não faz parte. */
    public static PartyState.Member member(VerdenResidentEntity resident) {
        UUID leader = leader(resident);
        if (leader == null || !(resident.getWorld() instanceof ServerWorld world)) return null;
        PartyState.Member member = PartyState.get(world).find(leader, resident.getUuid());
        // Sobra de uma dispensa feita com o morador longe: a marca sai agora.
        if (member == null) resident.removeCommandTag(TAG + leader);
        return member;
    }

    /** Motivo para o morador não poder ser convidado, em fala dele; null se aceitaria. */
    private static String refusal(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String profile = resident.getProfileId();
        boolean partner = RelationshipService.isPartnerOf(player, resident);
        if (!partner && (ResidentProfile.isCourt(profile) || profile.equals("amalia") || profile.equals("tomas")
                || profile.equals("ivo") || profile.equals("villaes_tavern_host")
                || profile.equals(ResidentProfile.MARKET_VENDOR.id())))
            return "Tenho minhas obrigações por aqui. Não posso ir.";
        if (!partner && ResidentProfile.NAGDAAR_PATROL.id().equals(profile)) return "Estou em serviço. Não posso deixar o posto.";
        if (CompanionService.isCompanion(resident) || inParty(resident)) return "Já estou acompanhando alguém.";
        PartyState state = PartyState.get(player.getServerWorld());
        if (state.of(player.getUuid()).size() >= PartyPolicy.MAX_MEMBERS) return "Seu grupo já está cheio.";
        var temperament = NpcSheet.temperament(resident.getUuid());
        return affinity(player, resident.getUuid()) >= PartyPolicy.requiredAffinity(temperament)
                ? null : PartyPolicy.refusal(temperament);
    }

    static int affinity(ServerPlayerEntity player, UUID resident) {
        var bond = PlayerProgressState.get(player.getServerWorld()).villagerBond(player.getUuid(), resident);
        return bond == null ? 0 : bond.affinity();
    }

    /** @return a fala do morador */
    static String invite(ServerPlayerEntity player, VerdenResidentEntity resident) {
        String refusal = refusal(player, resident);
        if (refusal != null) return refusal;
        PartyState state = PartyState.get(player.getServerWorld());
        PartyState.Member member = new PartyState.Member();
        member.entity = resident.getUuid();
        member.name = resident.getGivenName();
        member.level = NpcSheet.level(resident.getUuid(), false);
        resident.addCommandTag(TAG + player.getUuid());
        resident.setPersistent();
        resident.wakeUp();
        health(resident, PartyPolicy.maxHealth(member.level));
        resident.setHealth(resident.getMaxHealth());
        snapshot(resident, member);
        state.of(player.getUuid()).add(member);
        state.markDirty();
        player.sendMessage(Text.literal(member.name + " entrou no seu grupo. Aperte O para ver o grupo.")
                .formatted(Formatting.GOLD), false);
        send(player, false);
        return PartyPolicy.acceptance(NpcSheet.temperament(resident.getUuid()));
    }

    private static void health(VerdenResidentEntity resident, int value) {
        var attribute = resident.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (attribute != null) attribute.setBaseValue(value);
    }

    private static void snapshot(VerdenResidentEntity body, PartyState.Member member) {
        member.health = body.getHealth();
        member.maxHealth = body.getMaxHealth();
        member.pos = body.getBlockPos().asLong();
    }

    /** Membro abatido não morre: cai, fica fora da luta por um tempo e se levanta. */
    private static boolean fall(LivingEntity entity, net.minecraft.entity.damage.DamageSource source) {
        if (!(entity instanceof VerdenResidentEntity resident)) return false;
        UUID leader = leader(resident);
        if (leader == null) return false;
        PartyState state = PartyState.get((ServerWorld) resident.getWorld());
        PartyState.Member member = state.find(leader, resident.getUuid());
        if (member == null) return false;
        ServerPlayerEntity player = resident.getServer().getPlayerManager().getPlayer(leader);
        // Comandos de administração e o vazio continuam valendo.
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            state.of(leader).remove(member);
            state.markDirty();
            if (player != null) send(player, false);
            return false;
        }
        resident.setHealth(1.0F);
        resident.setInvulnerable(true);
        resident.clearStatusEffects();
        member.downUntil = resident.getWorld().getTime() + PartyPolicy.DOWN_TICKS;
        snapshot(resident, member);
        state.markDirty();
        if (player != null) player.sendMessage(Text.literal(member.name + " caiu! Vai se recuperar em instantes.")
                .formatted(Formatting.RED), false);
        return true;
    }

    private static void tick(ServerWorld world) {
        if (world.getRegistryKey() != World.OVERWORLD || world.getTime() % 10L != 7L) return;
        PartyState state = PartyState.get(world);
        for (ServerPlayerEntity player : world.getServer().getPlayerManager().getPlayerList()) {
            boolean here = player.getServerWorld() == world && !player.isSpectator();
            for (PartyState.Member member : state.of(player.getUuid())) {
                Entity entity = world.getEntity(member.entity);
                if (entity instanceof VerdenResidentEntity body && body.isAlive()) {
                    update(world, player, body, member, here);
                    state.markDirty();
                } else if (here && !member.waiting && world.getTime() % 100L == 7L) {
                    wake(world, member);
                }
            }
            send(player, false);
        }
    }

    /** Carrega por alguns segundos o trecho onde o membro ficou, para ele poder vir. */
    private static void wake(ServerWorld world, PartyState.Member member) {
        BlockPos pos = BlockPos.fromLong(member.pos);
        world.getChunkManager().addTicket(ChunkTicketType.PORTAL, new ChunkPos(pos), 3, pos);
    }

    private static void update(ServerWorld world, ServerPlayerEntity player, VerdenResidentEntity body,
                               PartyState.Member member, boolean here) {
        long now = world.getTime();
        if (member.downUntil > 0) {
            body.getBrain().forget(MemoryModuleType.WALK_TARGET);
            body.getNavigation().stop();
            body.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 9));
            if (now >= member.downUntil) {
                member.downUntil = 0;
                body.setInvulnerable(false);
                body.setHealth(body.getMaxHealth() * 0.5F);
            }
            snapshot(body, member);
            return;
        }
        if (body.isSleeping()) body.wakeUp();
        // Recupera o fôlego aos poucos quando não apanhou há pouco.
        if (now % 40L == 7L && body.hurtTime == 0 && body.getHealth() < body.getMaxHealth()) body.heal(1.0F);
        if (member.waiting) {
            body.getBrain().forget(MemoryModuleType.WALK_TARGET);
            body.getNavigation().stop();
        } else if (here) {
            double distance = body.squaredDistanceTo(player);
            if (distance > TELEPORT_SQUARED && player.isOnGround()) bring(world, player, body);
            else if (distance > FOLLOW_SQUARED && body.getTarget() == null)
                body.getBrain().remember(MemoryModuleType.WALK_TARGET, new WalkTarget(player, 0.8F, 2));
        }
        snapshot(body, member);
    }

    private static void bring(ServerWorld world, ServerPlayerEntity player, VerdenResidentEntity body) {
        BlockPos spot = CompanionService.spotNear(world, player.getBlockPos());
        if (spot != null) body.refreshPositionAndAngles(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5,
                player.getYaw(), 0.0F);
    }

    /** Pedidos da tela: "grupo:ação:identificador". */
    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.substring(PREFIX.length()).split(":", 2);
        if (parts[0].equals("abrir")) {
            send(player, true);
            return;
        }
        if (parts.length < 2) return;
        UUID id;
        try {
            id = UUID.fromString(parts[1]);
        } catch (IllegalArgumentException invalid) {
            return;
        }
        ServerWorld world = player.getServerWorld();
        CompanionState.Bond bond = CompanionState.get(world).of(player.getUuid());
        if (bond != null && bond.entity().equals(id)) {
            if (parts[0].equals("chamar")) CompanionService.call(player);
            else CompanionService.command(player, parts[0]);
            send(player, false);
            return;
        }
        PartyState state = PartyState.get(world);
        PartyState.Member member = state.find(player.getUuid(), id);
        if (member == null) return;
        Entity entity = world.getServer().getOverworld().getEntity(id);
        VerdenResidentEntity body = entity instanceof VerdenResidentEntity resident ? resident : null;
        switch (parts[0]) {
            case "esperar" -> member.waiting = true;
            case "seguir" -> member.waiting = false;
            case "postura" -> member.stance = stance(member).next().name();
            case "chamar" -> {
                if (world.getRegistryKey() != World.OVERWORLD) return;
                member.waiting = false;
                if (body == null) wake(world, member);
                else bring(world, player, body);
            }
            case "dispensar" -> {
                state.of(player.getUuid()).remove(member);
                if (body != null) {
                    body.removeCommandTag(TAG + player.getUuid());
                    body.setInvulnerable(false);
                    health(body, 20);
                    body.setHealth(Math.min(body.getHealth(), 20.0F));
                    // Passa a viver onde foi deixado.
                    // Quem mora com o jogador volta para essa casa.
                    if (!body.getCommandTags().contains(RelationshipService.MOVED_TAG)) {
                        body.setAmbientAnchor(body.getBlockPos());
                        body.clearHomeAnchor();
                    }
                }
                player.sendMessage(Text.literal(member.name + " se despediu do grupo.").formatted(Formatting.GRAY), false);
            }
            default -> { return; }
        }
        state.markDirty();
        send(player, false);
    }

    public static PartyPolicy.Stance stance(PartyState.Member member) {
        for (PartyPolicy.Stance stance : PartyPolicy.Stance.values())
            if (stance.name().equals(member.stance)) return stance;
        return PartyPolicy.Stance.DEFEND;
    }

    /** Manda o grupo ao cliente quando muda; com {@code open}, abre a tela. */
    static void send(ServerPlayerEntity player, boolean open) {
        ServerWorld world = player.getServer().getOverworld();
        NbtList members = new NbtList();
        for (PartyState.Member member : PartyState.get(world).of(player.getUuid())) members.add(view(player, world, member));
        NbtCompound hired = hired(player, world);
        if (hired != null) members.add(hired);
        NbtCompound data = new NbtCompound();
        data.put("members", members);
        data.put("players", PlayerSocialService.hud(player));
        if (!open && data.equals(SENT.get(player.getUuid()))) return;
        SENT.put(player.getUuid(), data.copy());
        data.putBoolean("open", open);
        ServerPlayNetworking.send(player, new VerdenPartyPayload(data));
    }

    private static NbtCompound view(ServerPlayerEntity player, ServerWorld world, PartyState.Member member) {
        VerdenResidentEntity body = world.getEntity(member.entity) instanceof VerdenResidentEntity resident
                ? resident : null;
        NbtCompound e = new NbtCompound();
        e.putString("id", member.entity.toString());
        e.putString("name", member.name);
        e.putInt("level", member.level);
        e.putString("temperament", NpcSheet.temperament(member.entity).title);
        e.putString("friendship", NpcSheet.friendship(affinity(player, member.entity)));
        e.putFloat("health", member.downUntil > 0 ? 0.0F : member.health);
        e.putFloat("maxHealth", member.maxHealth);
        e.putString("stance", stance(member).label);
        e.putBoolean("waiting", member.waiting);
        boolean far = body == null || body.getWorld() != player.getWorld() || body.squaredDistanceTo(player) > 48 * 48;
        String recent = body == null ? "" : NpcCombatService.recent(member.entity, world.getTime());
        e.putString("status", member.downUntil > 0 ? "Caído" : member.waiting ? "Esperando" : far ? "Longe"
                : NpcCombatService.fighting(member.entity, world.getTime()) ? "Lutando" : "Seguindo");
        e.putString("recent", recent);
        if (body != null) {
            var identity = body.getIdentity();
            e.putString("race", identity.race());
            e.putString("class", identity.characterClass());
            e.putString("subclass", identity.subclass());
            List<NpcCombatPolicy.Move> moves = NpcCombatService.kit(identity, member.level);
            NbtList abilities = new NbtList();
            moves.forEach(move -> abilities.add(NbtString.of(move.name())));
            e.put("abilities", abilities);
            e.putString("kind", moves.isEmpty() ? "cleave" : moves.get(0).kind());
            e.putString("school", moves.isEmpty() ? "steel" : moves.get(0).school());
        }
        return e;
    }

    private static NbtCompound hired(ServerPlayerEntity player, ServerWorld world) {
        CompanionState.Bond bond = CompanionState.get(world).of(player.getUuid());
        if (bond == null) return null;
        CompanionPolicy.Companion companion = CompanionService.of(player);
        NbtCompound e = new NbtCompound();
        e.putString("id", bond.entity().toString());
        e.putString("name", companion.name());
        e.putString("race", "Companheiro");
        e.putString("class", companion.trade());
        e.putString("subclass", "Contratado");
        e.putInt("level", 1);
        e.putString("temperament", "Contrato");
        e.putString("friendship", "pago");
        Entity body = world.getEntity(bond.entity());
        e.putFloat("health", 20.0F);
        e.putFloat("maxHealth", 20.0F);
        e.putString("stance", "");
        e.putBoolean("waiting", bond.waiting());
        e.putString("status", bond.waiting() ? "Esperando"
                : body == null || body.squaredDistanceTo(player) > 48 * 48 ? "Longe" : "Seguindo");
        e.putString("kind", "leap");
        e.putString("school", "wind");
        e.putBoolean("hired", true);
        return e;
    }
}
