package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O que a bússola precisa do servidor: lugares descobertos (separados por vírgula) e o do encargo. */
public record VerdenCompassPayload(String discovered, String errand, String goals) implements CustomPayload {
    public static final Id<VerdenCompassPayload> ID = new Id<>(Identifier.of("verden_world", "compass"));
    public static final PacketCodec<RegistryByteBuf, VerdenCompassPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, VerdenCompassPayload::discovered,
                    PacketCodecs.STRING, VerdenCompassPayload::errand,
                    PacketCodecs.STRING, VerdenCompassPayload::goals, VerdenCompassPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
