package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Ação de diálogo ou avanço da introdução enviada pelo cliente. */
public record VerdenIntroductionActionPayload(int stage, int choice) implements CustomPayload {
    public static final Id<VerdenIntroductionActionPayload> ID =
            new Id<>(Identifier.of("verden_world", "introduction_action"));
    public static final PacketCodec<RegistryByteBuf, VerdenIntroductionActionPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, VerdenIntroductionActionPayload::stage,
                    PacketCodecs.VAR_INT, VerdenIntroductionActionPayload::choice,
                    VerdenIntroductionActionPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
