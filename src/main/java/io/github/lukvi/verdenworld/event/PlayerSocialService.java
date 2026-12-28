package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import io.github.lukvi.verdenworld.core.BondPolicy;
import io.github.lukvi.verdenworld.core.SocialPolicy;
import io.github.lukvi.verdenworld.network.VerdenJournalPayload;
import io.github.lukvi.verdenworld.player.PlayerBondState;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import io.github.lukvi.verdenworld.player.RelationshipState;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Amizade, grupo, namoro e casamento entre jogadores, sempre com o aceite dos dois. */
public final class PlayerSocialService {
    /** Prefixo dos pedidos vindos da aba Jogadores. */
    public static final String PREFIX = "social:";
    private static final long RESEND_TICKS = 200;

    private record Request(UUID from, UUID to, SocialPolicy.Ask ask, long until) { }

    /** Pedidos esperando resposta; não sobrevivem a reiniciar o servidor. */
    private static final List<Request> REQUESTS = new ArrayList<>();
    private static final Map<String, Long> ASKED = new HashMap<>();

    private PlayerSocialService() { }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            REQUESTS.clear();
            ASKED.clear();
        });
        // Companheiros de grupo não se ferem.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayerEntity target)
                    || !(source.getAttacker() instanceof ServerPlayerEntity attacker) || attacker == target) return true;
            return !PlayerBondState.get(target.getServerWorld()).sameParty(target.getUuid(), attacker.getUuid());
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (hand != Hand.MAIN_HAND || !player.isSneaking() || !player.getMainHandStack().isEmpty()
                    || !(player instanceof ServerPlayerEntity server)
                    || !(entity instanceof ServerPlayerEntity other)) return ActionResult.PASS;
            send(server, other.getUuid());
            return ActionResult.SUCCESS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 100 != 0) return;
            long now = server.getOverworld().getTime();
            REQUESTS.removeIf(request -> request.until() < now);
            PlayerBondState state = PlayerBondState.get(server.getOverworld());
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                state.remember(player.getUuid(), player.getGameProfile().getName());
                together(player, state);
            }
        });
    }

    /** Casados lado a lado se sentem em casa. */
    private static void together(ServerPlayerEntity player, PlayerBondState state) {
        UUID partner = state.partner(player.getUuid());
        if (partner == null || !state.of(player.getUuid(), partner).status.equals("MARRIED")) return;
        ServerPlayerEntity other = player.getServer().getPlayerManager().getPlayer(partner);
        if (other == null || other.getServerWorld() != player.getServerWorld()
                || other.squaredDistanceTo(player) > 16 * 16) return;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 120, 0, true, false, true));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.LUCK, 220, 0, true, false, true));
    }

    static boolean hasPartner(ServerPlayerEntity player) {
        return PlayerBondState.get(player.getServerWorld()).partner(player.getUuid()) != null;
    }

    private static boolean taken(ServerPlayerEntity player) {
        return hasPartner(player)
                || RelationshipState.get(player.getServerWorld()).partner(player.getUuid()) != null;
    }

    private static BondPolicy.Status status(PlayerBondState.Bond bond) {
        for (BondPolicy.Status status : BondPolicy.Status.values())
            if (status.name().equals(bond.status)) return status;
        return BondPolicy.Status.NONE;
    }

    /** O que {@code player} pode fazer com {@code other}; bloqueio de qualquer lado trava os pedidos. */
    private static SocialPolicy.Pair pair(ServerPlayerEntity player, ServerPlayerEntity other) {
        PlayerBondState state = PlayerBondState.get(player.getServerWorld());
        PlayerBondState.Bond bond = state.of(player.getUuid(), other.getUuid());
        return new SocialPolicy.Pair(bond.friends, status(bond), taken(player) || taken(other),
                state.sameParty(player.getUuid(), other.getUuid()),
                !state.party(player.getUuid()).isEmpty(),
                state.blocked(player.getUuid(), other.getUuid()) || state.blocked(other.getUuid(), player.getUuid()));
    }

    private static Request pending(UUID from, UUID to) {
        for (int i = REQUESTS.size() - 1; i >= 0; i--) {
            Request request = REQUESTS.get(i);
            if (request.from().equals(from) && request.to().equals(to)) return request;
        }
        return null;
    }

    static void handle(ServerPlayerEntity player, String request) {
        String[] parts = request.substring(PREFIX.length()).split(":", 2);
        if (parts[0].equals("abrir")) {
            send(player, null);
            return;
        }
        if (parts.length < 2) return;
        ServerPlayerEntity other;
        try {
            other = player.getServer().getPlayerManager().getPlayer(UUID.fromString(parts[1]));
        } catch (IllegalArgumentException invalid) {
            return;
        }
        PlayerBondState state = PlayerBondState.get(player.getServerWorld());
        if (parts[0].equals("sair")) {
            state.leave(player.getUuid());
            note(player, "Você saiu do grupo.");
        } else if (other == null || other == player) {
            note(player, "Essa pessoa não está no mundo agora.");
        } else {
            state.remember(player.getUuid(), player.getGameProfile().getName());
            state.remember(other.getUuid(), other.getGameProfile().getName());
            switch (parts[0]) {
                case "aceitar" -> accept(player, other, state);
                case "recusar" -> {
                    if (REQUESTS.removeIf(r -> r.from().equals(other.getUuid()) && r.to().equals(player.getUuid())))
                        note(other, player.getGameProfile().getName() + " não aceitou o pedido.");
                }
                case "terminar" -> {
                    PlayerBondState.Bond bond = state.of(player.getUuid(), other.getUuid());
                    if (status(bond) == BondPolicy.Status.NONE) break;
                    bond.status = "NONE";
                    state.markDirty();
                    note(player, "Vocês terminaram.");
                    note(other, player.getGameProfile().getName() + " terminou o relacionamento.");
                }
                case "desfazer" -> {
                    PlayerBondState.Bond bond = state.of(player.getUuid(), other.getUuid());
                    if (status(bond) != BondPolicy.Status.NONE) break;
                    bond.friends = false;
                    state.markDirty();
                    note(player, "Amizade desfeita.");
                }
                case "bloquear" -> {
                    state.block(player.getUuid(), other.getUuid(), true);
                    REQUESTS.removeIf(r -> r.from().equals(other.getUuid()) && r.to().equals(player.getUuid()));
                    note(player, "Você não receberá mais pedidos dessa pessoa.");
                }
                case "desbloquear" -> state.block(player.getUuid(), other.getUuid(), false);
                default -> {
                    SocialPolicy.Ask ask = SocialPolicy.Ask.byId(parts[0]);
                    if (ask != null) ask(player, other, ask);
                }
            }
        }
        send(player, other == null ? null : other.getUuid());
    }

    private static void ask(ServerPlayerEntity player, ServerPlayerEntity other, SocialPolicy.Ask ask) {
        if (!SocialPolicy.allowed(ask, pair(player, other)) || !ready(player, other, ask)) return;
        long now = player.getServer().getOverworld().getTime();
        String key = player.getUuid() + ">" + other.getUuid() + ":" + ask;
        Long last = ASKED.get(key);
        if (last != null && now - last < RESEND_TICKS) {
            note(player, "O pedido já foi feito. Dê um tempo para responder.");
            return;
        }
        ASKED.put(key, now);
        REQUESTS.removeIf(r -> r.from().equals(player.getUuid()) && r.to().equals(other.getUuid()));
        REQUESTS.add(new Request(player.getUuid(), other.getUuid(), ask, now + SocialPolicy.REQUEST_TICKS));
        note(player, "Pedido enviado a " + other.getGameProfile().getName() + ".");
        note(other, player.getGameProfile().getName() + " " + ask.asks + ". Aperte O e abra Jogadores.");
        other.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.PLAYERS, 1.0F, 1.2F);
    }

    /** Condições físicas: aliança na mão para pedir em casamento e os dois juntos para casar. */
    private static boolean ready(ServerPlayerEntity asker, ServerPlayerEntity other, SocialPolicy.Ask ask) {
        if (ask == SocialPolicy.Ask.ENGAGE && ring(asker) == null) {
            note(asker, "Para pedir em casamento, segure a aliança.");
            return false;
        }
        if (ask == SocialPolicy.Ask.WED && (asker.getServerWorld() != other.getServerWorld()
                || asker.squaredDistanceTo(other) > 8 * 8)) {
            note(asker, "Para casar, fiquem lado a lado.");
            return false;
        }
        return true;
    }

    private static ItemStack ring(ServerPlayerEntity player) {
        for (Hand hand : Hand.values())
            if (player.getStackInHand(hand).isOf(VerdenWorldMod.ALIANCA)) return player.getStackInHand(hand);
        return null;
    }

    private static void accept(ServerPlayerEntity player, ServerPlayerEntity other, PlayerBondState state) {
        Request request = pending(other.getUuid(), player.getUuid());
        if (request == null) return;
        SocialPolicy.Ask ask = request.ask();
        // As condições valem na hora do aceite, não só na do pedido.
        if (!SocialPolicy.allowed(ask, pair(other, player))) {
            REQUESTS.remove(request);
            note(player, "Esse pedido não vale mais.");
            return;
        }
        if (!ready(other, player, ask)) {
            note(player, "Ainda falta algo do lado de " + other.getGameProfile().getName() + ".");
            return;
        }
        String mine = player.getGameProfile().getName(), theirs = other.getGameProfile().getName();
        PlayerBondState.Bond bond = state.of(player.getUuid(), other.getUuid());
        switch (ask) {
            case FRIEND -> {
                bond.friends = true;
                note(player, "Você e " + theirs + " agora são amigos.");
                note(other, "Você e " + mine + " agora são amigos.");
            }
            case PARTY -> {
                if (state.party(other.getUuid()).size() >= SocialPolicy.PARTY_SIZE) {
                    note(player, "O grupo já está cheio.");
                    return;
                }
                state.join(other.getUuid(), player.getUuid());
                note(player, "Você entrou no grupo de " + theirs + ".");
                note(other, mine + " entrou no seu grupo.");
            }
            case DATE -> {
                bond.status = "DATING";
                celebrate(player, other);
                note(player, "Você e " + theirs + " estão namorando.");
                note(other, mine + " aceitou namorar você.");
            }
            case ENGAGE -> {
                if (!other.isCreative()) ring(other).decrement(1);
                bond.status = "ENGAGED";
                celebrate(player, other);
                note(player, "Você e " + theirs + " estão noivos.");
                note(other, mine + " disse sim!");
            }
            case WED -> {
                bond.status = "MARRIED";
                wedding(player, other);
            }
        }
        state.markDirty();
        REQUESTS.remove(request);
    }

    private static void celebrate(ServerPlayerEntity... couple) {
        for (ServerPlayerEntity player : couple)
            player.getServerWorld().spawnParticles(ParticleTypes.HEART, player.getX(), player.getY() + 2.0,
                    player.getZ(), 16, 0.5, 0.4, 0.5, 0.0);
    }

    private static void wedding(ServerPlayerEntity player, ServerPlayerEntity other) {
        ServerWorld world = player.getServerWorld();
        celebrate(player, other);
        world.spawnParticles(ParticleTypes.CHERRY_LEAVES, player.getX(), player.getY() + 3.0, player.getZ(),
                220, 3.0, 1.0, 3.0, 0.02);
        world.spawnParticles(ParticleTypes.FIREWORK, player.getX(), player.getY() + 4.0, player.getZ(),
                90, 1.5, 1.0, 1.5, 0.12);
        world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 2.0F, 1.0F);
        world.getServer().getPlayerManager().broadcast(Text.literal("♥ " + other.getGameProfile().getName() + " e "
                + player.getGameProfile().getName() + " se casaram!").formatted(Formatting.LIGHT_PURPLE), false);
    }

    private static void note(ServerPlayerEntity player, String line) {
        player.sendMessage(Text.literal(line).formatted(Formatting.LIGHT_PURPLE), false);
    }

    private static void send(ServerPlayerEntity player, UUID selected) {
        PlayerBondState state = PlayerBondState.get(player.getServerWorld());
        NbtList others = new NbtList();
        for (ServerPlayerEntity other : player.getServer().getPlayerManager().getPlayerList()) {
            if (other == player) continue;
            SocialPolicy.Pair pair = pair(player, other);
            var sheet = PlayerProgressState.get(player.getServerWorld()).characterSheet(other.getUuid());
            Request request = pending(other.getUuid(), player.getUuid());
            NbtCompound e = new NbtCompound();
            e.putString("id", other.getUuidAsString());
            e.putString("name", other.getGameProfile().getName());
            e.putString("about", sheet.getString("race").isEmpty() ? "Ainda sem ficha"
                    : sheet.getString("race") + " · " + sheet.getString("class"));
            e.putString("stage", SocialPolicy.stage(pair));
            e.putString("status", pair.status().name());
            e.putBoolean("friend", pair.friends());
            e.putBoolean("together", pair.together());
            e.putString("ask", request == null ? "" : request.ask().asks);
            NbtList actions = new NbtList();
            // O botão de bloquear reflete só o bloqueio feito por este jogador.
            var mine = new SocialPolicy.Pair(pair.friends(), pair.status(), pair.taken(), pair.together(),
                    pair.inParty(), state.blocked(player.getUuid(), other.getUuid()));
            for (SocialPolicy.Action action : SocialPolicy.actions(mine)) {
                NbtCompound a = new NbtCompound();
                a.putString("id", action.id());
                a.putString("label", action.label());
                actions.add(a);
            }
            e.put("actions", actions);
            others.add(e);
        }
        NbtCompound data = new NbtCompound();
        data.putString("screen", "jogadores");
        data.putString("selected", selected == null ? "" : selected.toString());
        data.put("others", others);
        ServerPlayNetworking.send(player, new VerdenJournalPayload(data));
    }

    /** Os jogadores do grupo, para o painel do canto. */
    static NbtList hud(ServerPlayerEntity player) {
        PlayerBondState state = PlayerBondState.get(player.getServerWorld());
        NbtList list = new NbtList();
        for (UUID id : state.party(player.getUuid())) {
            if (id.equals(player.getUuid())) continue;
            ServerPlayerEntity other = player.getServer().getPlayerManager().getPlayer(id);
            NbtCompound e = new NbtCompound();
            e.putString("id", id.toString());
            e.putString("name", state.name(id));
            e.putInt("level", 0);
            e.putFloat("health", other == null ? 0.0F : other.getHealth());
            e.putFloat("maxHealth", other == null ? 20.0F : other.getMaxHealth());
            e.putString("status", other == null ? "Longe"
                    : other.getServerWorld() != player.getServerWorld() ? "Longe"
                    : other.isDead() ? "Caído"
                    : (int) (other.distanceTo(player) / 5) * 5 + " m");
            e.putString("kind", "blink");
            e.putString("school", "light");
            list.add(e);
        }
        return list;
    }
}
