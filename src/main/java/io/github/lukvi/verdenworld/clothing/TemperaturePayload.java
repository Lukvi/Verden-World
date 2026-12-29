package io.github.lukvi.verdenworld.clothing;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

/** Temperatura do corpo para o termômetro; 99 esconde. */
public record TemperaturePayload(int body, int flags) implements CustomPayload {
    public static final Id<TemperaturePayload> ID = new Id<>(VerdenWorldMod.id("temperatura"));
    public static final PacketCodec<RegistryByteBuf, TemperaturePayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, TemperaturePayload::body,
                    PacketCodecs.VAR_INT, TemperaturePayload::flags, TemperaturePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
