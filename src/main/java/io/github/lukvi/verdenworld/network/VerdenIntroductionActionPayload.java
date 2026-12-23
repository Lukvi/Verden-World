package io.github.lukvi.verdenworld.network;

import io.github.lukvi.verdenworld.VerdenWorldMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record VerdenIntroductionActionPayload(int stage, int choice) implements CustomPayload {
    public static final CustomPayload.Id<VerdenIntroductionActionPayload> ID = new CustomPayload.Id<>(VerdenWorldMod.id("introduction_action"));
    public static final PacketCodec<RegistryByteBuf, VerdenIntroductionActionPayload> CODEC = PacketCodec.tuple(PacketCodecs.INTEGER, VerdenIntroductionActionPayload::stage, PacketCodecs.INTEGER, VerdenIntroductionActionPayload::choice, VerdenIntroductionActionPayload::new);
    @Override public CustomPayload.Id<? extends CustomPayload> getId() { return ID; }
}
