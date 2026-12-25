package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Resposta escolhida pelo jogador; o servidor valida o morador e a distância. */
public record VerdenDialogueChoicePayload(int entityId, String option) implements CustomPayload {
    public static final Id<VerdenDialogueChoicePayload> ID =
            new Id<>(Identifier.of("verden_world", "dialogue_choice"));
    public static final PacketCodec<RegistryByteBuf, VerdenDialogueChoicePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, VerdenDialogueChoicePayload::entityId,
            PacketCodecs.STRING, VerdenDialogueChoicePayload::option,
            VerdenDialogueChoicePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
