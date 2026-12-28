package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** O grupo do jogador, para o painel e a tela. */
public record VerdenPartyPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenPartyPayload> ID = new Id<>(Identifier.of("verden_world", "party"));
    public static final PacketCodec<RegistryByteBuf, VerdenPartyPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, VerdenPartyPayload::data, VerdenPartyPayload::new);
    @Override public Id<? extends CustomPayload> getId() { return ID; }
}
