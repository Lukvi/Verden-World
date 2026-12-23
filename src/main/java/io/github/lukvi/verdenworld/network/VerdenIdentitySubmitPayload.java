package io.github.lukvi.verdenworld.network;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record VerdenIdentitySubmitPayload(String name) implements CustomPayload {
    public static final CustomPayload.Id<VerdenIdentitySubmitPayload> ID = new CustomPayload.Id<>(VerdenWorldMod.id("identity_submit"));
    public static final PacketCodec<RegistryByteBuf, VerdenIdentitySubmitPayload> CODEC = PacketCodec.tuple(PacketCodecs.STRING, VerdenIdentitySubmitPayload::name, VerdenIdentitySubmitPayload::new);
    @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
