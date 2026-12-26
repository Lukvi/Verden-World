package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Conteúdo do diário do personagem. */
public record VerdenJournalPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenJournalPayload> ID = new Id<>(Identifier.of("verden_world", "journal"));
    public static final PacketCodec<RegistryByteBuf, VerdenJournalPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, VerdenJournalPayload::data, VerdenJournalPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
