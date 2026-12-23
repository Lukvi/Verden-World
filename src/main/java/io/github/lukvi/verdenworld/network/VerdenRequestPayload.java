package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Ação de entregar um pedido a partir do painel. */
public record VerdenRequestPayload(String requestId) implements CustomPayload {
    public static final Id<VerdenRequestPayload> ID =
            new Id<>(Identifier.of("verden_world", "complete_request"));
    public static final PacketCodec<RegistryByteBuf, VerdenRequestPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenRequestPayload::requestId, VerdenRequestPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
