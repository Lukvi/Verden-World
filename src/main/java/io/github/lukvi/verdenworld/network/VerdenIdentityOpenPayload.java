package io.github.lukvi.verdenworld.network;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record VerdenIdentityOpenPayload(String name) implements CustomPayload {
    public static final CustomPayload.Id<VerdenIdentityOpenPayload> ID = new CustomPayload.Id<>(VerdenWorldMod.id("identity_open"));
    public static final PacketCodec<RegistryByteBuf, VerdenIdentityOpenPayload> CODEC = PacketCodec.tuple(PacketCodecs.STRING, VerdenIdentityOpenPayload::name, VerdenIdentityOpenPayload::new);
    @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
