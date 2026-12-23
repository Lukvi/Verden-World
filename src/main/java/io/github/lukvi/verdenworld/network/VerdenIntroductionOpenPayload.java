package io.github.lukvi.verdenworld.network;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record VerdenIntroductionOpenPayload(int stage, int choice) implements CustomPayload {
    public static final CustomPayload.Id<VerdenIntroductionOpenPayload> ID = new CustomPayload.Id<>(VerdenWorldMod.id("introduction_open"));
    public static final PacketCodec<RegistryByteBuf, VerdenIntroductionOpenPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, VerdenIntroductionOpenPayload::stage, PacketCodecs.INTEGER, VerdenIntroductionOpenPayload::choice, VerdenIntroductionOpenPayload::new);
    @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
