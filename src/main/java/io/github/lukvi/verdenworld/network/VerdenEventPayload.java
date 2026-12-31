package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O painel do acontecimento em andamento, ou uma faixa de feito. */
public record VerdenEventPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenEventPayload> ID = new Id<>(Identifier.of("verden_world", "event"));
    public static final PacketCodec<RegistryByteBuf, VerdenEventPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenEventPayload::data, VerdenEventPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
