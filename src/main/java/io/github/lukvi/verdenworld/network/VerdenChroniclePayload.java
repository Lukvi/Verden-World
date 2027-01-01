package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** A Crônica do jogador, para abrir o livro. */
public record VerdenChroniclePayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenChroniclePayload> ID = new Id<>(Identifier.of("verden_world", "chronicle"));
    public static final PacketCodec<RegistryByteBuf, VerdenChroniclePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenChroniclePayload::data, VerdenChroniclePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
