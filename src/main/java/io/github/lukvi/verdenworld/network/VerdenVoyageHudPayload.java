package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Andamento da viagem para a barra do rodapé; progresso negativo apaga a barra. */
public record VerdenVoyageHudPayload(String destination, float progress, int seconds, boolean boat, boolean air)
        implements CustomPayload {
    public static final Id<VerdenVoyageHudPayload> ID = new Id<>(Identifier.of("verden_world", "voyage_hud"));
    public static final PacketCodec<RegistryByteBuf, VerdenVoyageHudPayload> CODEC =
            PacketCodec.of((value, buf) -> {
                buf.writeString(value.destination());
                buf.writeFloat(value.progress());
                buf.writeInt(value.seconds());
                buf.writeBoolean(value.boat());
                buf.writeBoolean(value.air());
            }, buf -> new VerdenVoyageHudPayload(buf.readString(), buf.readFloat(), buf.readInt(), buf.readBoolean(), buf.readBoolean()));

    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
