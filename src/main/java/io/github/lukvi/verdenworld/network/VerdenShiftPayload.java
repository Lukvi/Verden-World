package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O expediente em andamento; vazio quando não há. */
public record VerdenShiftPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenShiftPayload> ID = new Id<>(Identifier.of("verden_world", "shift"));
    public static final PacketCodec<RegistryByteBuf, VerdenShiftPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenShiftPayload::data, VerdenShiftPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
