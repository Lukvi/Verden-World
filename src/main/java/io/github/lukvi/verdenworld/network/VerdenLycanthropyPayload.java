package io.github.lukvi.verdenworld.network;

import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

/** Estado persistente da transformação, replicado aos clientes que acompanham o jogador. */
public record VerdenLycanthropyPayload(UUID entityId, boolean transformed) implements CustomPayload {
    public static final Id<VerdenLycanthropyPayload> ID =
            new Id<>(Identifier.of("verden_world", "lycanthropy_state"));
    public static final PacketCodec<RegistryByteBuf, VerdenLycanthropyPayload> CODEC =
            PacketCodec.tuple(Uuids.PACKET_CODEC, VerdenLycanthropyPayload::entityId,
                    PacketCodecs.BOOL, VerdenLycanthropyPayload::transformed,
                    VerdenLycanthropyPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
