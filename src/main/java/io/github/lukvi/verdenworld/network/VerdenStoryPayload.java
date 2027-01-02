package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Uma fala com respostas: quem fala, o que diz e o pedido que cada resposta envia. */
public record VerdenStoryPayload(NbtCompound data) implements CustomPayload {
    public static final Id<VerdenStoryPayload> ID = new Id<>(Identifier.of("verden_world", "story"));
    public static final PacketCodec<RegistryByteBuf, VerdenStoryPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.NBT_COMPOUND, VerdenStoryPayload::data, VerdenStoryPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
