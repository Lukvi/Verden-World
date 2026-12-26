package io.github.lukvi.verdenworld.network;

import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

/** Aparência de um jogador, para desenhar em quem o vê. */
public record VerdenAppearancePayload(UUID playerId, int packed) implements CustomPayload {
    public static final Id<VerdenAppearancePayload> ID = new Id<>(Identifier.of("verden_world", "appearance"));
    public static final PacketCodec<RegistryByteBuf, VerdenAppearancePayload> CODEC =
            PacketCodec.tuple(Uuids.PACKET_CODEC, VerdenAppearancePayload::playerId,
                    PacketCodecs.VAR_INT, VerdenAppearancePayload::packed, VerdenAppearancePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
