package io.github.lukvi.verdenworld.network;

import java.util.UUID;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

/** Raça de um jogador, para os outros clientes desenharem os traços do povo. */
public record VerdenRacePayload(UUID playerId, String race) implements CustomPayload {
    public static final Id<VerdenRacePayload> ID = new Id<>(Identifier.of("verden_world", "player_race"));
    public static final PacketCodec<RegistryByteBuf, VerdenRacePayload> CODEC =
            PacketCodec.tuple(Uuids.PACKET_CODEC, VerdenRacePayload::playerId,
                    PacketCodecs.STRING, VerdenRacePayload::race, VerdenRacePayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
