package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.List;

public record ProsaPayload(int entityId, List<String> lines, List<String> ids, List<String> labels, NbtCompound card) implements CustomPayload {
    public static final Id<ProsaPayload> ID = new Id<>(Identifier.of("verden_world", "prosa"));
    public static final PacketCodec<RegistryByteBuf, ProsaPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ProsaPayload::entityId,
            PacketCodecs.STRING.collect(PacketCodecs.toList()), ProsaPayload::lines,
            PacketCodecs.STRING.collect(PacketCodecs.toList()), ProsaPayload::ids,
            PacketCodecs.STRING.collect(PacketCodecs.toList()), ProsaPayload::labels,
            PacketCodecs.NBT_COMPOUND, ProsaPayload::card,
            ProsaPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
