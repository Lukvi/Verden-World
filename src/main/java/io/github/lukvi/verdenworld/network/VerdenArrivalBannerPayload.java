package io.github.lukvi.verdenworld.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Chegada a uma localidade. Experiência maior que zero indica primeira visita. */
public record VerdenArrivalBannerPayload(String name, String kind, boolean settlement,
                                         int day, int month, int experience, int x, int z) implements CustomPayload {
    public static final Id<VerdenArrivalBannerPayload> ID =
            new Id<>(Identifier.of("verden_world", "arrival_banner"));
    public static final PacketCodec<RegistryByteBuf, VerdenArrivalBannerPayload> CODEC =
            PacketCodec.of((value, buf) -> {
                buf.writeString(value.name());
                buf.writeString(value.kind());
                buf.writeBoolean(value.settlement());
                buf.writeVarInt(value.day());
                buf.writeVarInt(value.month());
                buf.writeVarInt(value.experience());
                buf.writeInt(value.x());
                buf.writeInt(value.z());
            }, buf -> new VerdenArrivalBannerPayload(buf.readString(), buf.readString(), buf.readBoolean(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readInt(), buf.readInt()));
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
