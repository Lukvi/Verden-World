package io.github.lukvi.verdenworld.event;

import io.github.lukvi.verdenworld.core.BondPolicy;
import io.github.lukvi.verdenworld.core.FolkTalk;
import io.github.lukvi.verdenworld.core.NpcSheet;
import io.github.lukvi.verdenworld.network.VerdenDialoguePayload;
import io.github.lukvi.verdenworld.player.PlayerProgressState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Conversa e amizade com quem não é um morador comum: caravanas, patrulhas, soldados, pescadores.
 * Só reconhece as entidades pelo identificador; não altera nada nelas.
 */
public final class FolkTalkService {
    /** Assuntos já usados hoje, para a amizade não crescer repetindo a mesma frase. */
    private static final Set<String> SPOKEN = new HashSet<>();

    private static final Map<UUID, String> MOOD = new HashMap<>();

    private FolkTalkService() { }

    public static void register() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SPOKEN.clear());
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            FolkTalk.Persona persona = persona(entity);
            if (persona == null || hand != Hand.MAIN_HAND || player.isSpectator()
                    || !player.getMainHandStack().isEmpty()) return ActionResult.PASS;
            // O clique normal no mercador continua abrindo o comércio dele.
            if ("caravan_merchant".equals(persona.path()) && !player.isSneaking()) return ActionResult.PASS;
            if (player instanceof ServerPlayerEntity server) {
                List<String> hello = persona.greetings();
                send(server, (LivingEntity) entity, persona,
                        hello.get(server.getRandom().nextInt(hello.size())), false);
            }
            return ActionResult.success(world.isClient);
        });
    }

    private static FolkTalk.Persona persona(Entity entity) {
        if (!(entity instanceof LivingEntity)) return null;
        Identifier id = Registries.ENTITY_TYPE.getId(entity.getType());
        return "verden_world".equals(id.getNamespace()) ? FolkTalk.of(id.getPath()) : null;
    }

    /** Uma resposta escolhida na conversa com alguém que não é morador. */
    static void choose(ServerPlayerEntity player, Entity entity, String option) {
        FolkTalk.Persona persona = persona(entity);
        if (persona == null || !entity.isAlive() || player.squaredDistanceTo(entity) > 64.0) return;
        LivingEntity speaker = (LivingEntity) entity;
        if (entity instanceof MobEntity mob) mob.getLookControl().lookAt(player, 30.0F, 30.0F);
        int roll = player.getRandom().nextInt(1000);
        switch (option) {
            case "lugar" -> send(player, speaker, persona, persona.place().get(roll % persona.place().size()), false);
            case "vida" -> {
                befriend(player, speaker, persona, "vida", 1);
                send(player, speaker, persona, persona.life().get(roll % persona.life().size()), false);
            }
            case "conversar" -> send(player, speaker, persona, "Puxe o assunto, então.", true);
            case "voltar" -> send(player, speaker, persona, "Diga.", false);
            default -> {
                BondPolicy.Topic topic = BondPolicy.Topic.byId(option);
                if (topic == null || topic == BondPolicy.Topic.FLIRT) return;
                NpcSheet.Temperament temper = NpcSheet.temperament(speaker.getUuid());
                BondPolicy.Reaction reaction = BondPolicy.react(temper, topic, affinity(player, speaker));
                befriend(player, speaker, persona, topic.id, reaction.gain);
                MOOD.put(player.getUuid(), reaction == BondPolicy.Reaction.DISLIKE ? "dislike"
                        : reaction == BondPolicy.Reaction.LOVE ? "love"
                        : reaction == BondPolicy.Reaction.LIKE ? "like" : "");
                send(player, speaker, persona, BondPolicy.line(temper, topic), true);
            }
        }
    }

    private static int affinity(ServerPlayerEntity player, LivingEntity speaker) {
        var bond = PlayerProgressState.get(player.getServerWorld())
                .villagerBond(player.getUuid(), speaker.getUuid());
        return bond == null ? 0 : bond.affinity();
    }

    private static void befriend(ServerPlayerEntity player, LivingEntity speaker, FolkTalk.Persona persona,
                                 String topic, int gain) {
        long day = ResidentDialogueService.today(player);
        if (gain <= 0 || !SPOKEN.add(player.getUuid() + ":" + speaker.getUuid() + ":" + day + ":" + topic)) return;
        PlayerProgressState.get(player.getServerWorld()).addAffinity(player.getUuid(), speaker.getUuid(),
                name(speaker), day, gain);
    }

    private static String name(LivingEntity speaker) {
        return NpcSheet.name(speaker.getUuid(), "");
    }

    private static void send(ServerPlayerEntity player, LivingEntity speaker, FolkTalk.Persona persona,
                             String line, boolean topics) {
        int affinity = affinity(player, speaker);
        NbtCompound card = new NbtCompound();
        card.putString("name", name(speaker));
        card.putString("role", persona.role());
        card.putString("stage", BondPolicy.stage(affinity, BondPolicy.Status.NONE));
        card.putInt("affinity", affinity);
        card.putString("status", "NONE");
        card.putString("temperament", NpcSheet.temperament(speaker.getUuid()).title);
        card.putInt("chats", -1);
        String mood = MOOD.remove(player.getUuid());
        card.putString("mood", mood == null ? "" : mood);
        List<String> options = topics ? List.of("historia", "piada", "elogio", "conselho", "voltar")
                : List.of("conversar", "lugar", "vida", "adeus");
        ServerPlayNetworking.send(player, new VerdenDialoguePayload(speaker.getId(), Text.literal(name(speaker)),
                List.of(Text.literal(line)), options, card));
    }
}
