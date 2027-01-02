package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O céu do jogador: níveis e estrelas acesas. */
public record VerdenSkyPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenSkyPayload> ID = new Id<>(Identifier.of("verden_world", "sky"));
    public static final PacketCodec<RegistryByteBuf, VerdenSkyPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenSkyPayload::data, VerdenSkyPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
