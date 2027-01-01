package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Partida ou chegada de uma viagem, para a cena no cliente. */
public record VerdenVoyagePayload(String destination, boolean arrival, float heading, int focus) implements CustomPayload {
    public static final Id<VerdenVoyagePayload> ID = new Id<>(Identifier.of("verden_world", "voyage_scene"));
    public static final PacketCodec<RegistryByteBuf, VerdenVoyagePayload> CODEC =
            PacketCodec.of((value, buf) -> {
                buf.writeString(value.destination());
                buf.writeBoolean(value.arrival());
                buf.writeFloat(value.heading());
                buf.writeInt(value.focus());
            }, buf -> new VerdenVoyagePayload(buf.readString(), buf.readBoolean(), buf.readFloat(), buf.readInt()));

    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
