package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Estado persistente da introdução enviado pelo servidor ao jogador. */
public record VerdenIntroductionPayload(int stage, int choice) implements CustomPayload {
    public static final Id<VerdenIntroductionPayload> ID =
            new Id<>(Identifier.of("verden_world", "introduction"));
    public static final PacketCodec<RegistryByteBuf, VerdenIntroductionPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, VerdenIntroductionPayload::stage,
                    PacketCodecs.VAR_INT, VerdenIntroductionPayload::choice,
                    VerdenIntroductionPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
