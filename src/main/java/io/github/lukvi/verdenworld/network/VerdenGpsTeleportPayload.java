package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O ponto do mapa GPS para onde o jogador quer ir. */
public record VerdenGpsTeleportPayload(int x, int z) implements CustomPayload {
    public static final Id<VerdenGpsTeleportPayload> ID = new Id<>(Identifier.of("verden_world", "gps_teleport"));
    public static final PacketCodec<RegistryByteBuf, VerdenGpsTeleportPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.INTEGER, VerdenGpsTeleportPayload::x,
                    PacketCodecs.INTEGER, VerdenGpsTeleportPayload::z, VerdenGpsTeleportPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
