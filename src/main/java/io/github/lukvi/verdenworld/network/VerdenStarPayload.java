package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Pedido do jogador para acender uma estrela. */
public record VerdenStarPayload(String star) implements CustomPayload {
    public static final Id<VerdenStarPayload> ID = new Id<>(Identifier.of("verden_world", "star"));
    public static final PacketCodec<RegistryByteBuf, VerdenStarPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, VerdenStarPayload::star, VerdenStarPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
