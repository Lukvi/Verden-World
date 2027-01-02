package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O objetivo atual do começo de jogo; vazio quando não há nada a mostrar. */
public record VerdenJourneyPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenJourneyPayload> ID = new Id<>(Identifier.of("verden_world", "journey"));
    public static final PacketCodec<RegistryByteBuf, VerdenJourneyPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenJourneyPayload::data, VerdenJourneyPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
