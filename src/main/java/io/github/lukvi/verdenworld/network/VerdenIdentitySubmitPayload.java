package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record VerdenIdentitySubmitPayload(String characterName) implements CustomPayload {
    public static final Id<VerdenIdentitySubmitPayload> ID =
            new Id<>(Identifier.of("verden_world", "identity_submit"));
    public static final PacketCodec<RegistryByteBuf, VerdenIdentitySubmitPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.string(32), VerdenIdentitySubmitPayload::characterName,
                    VerdenIdentitySubmitPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
