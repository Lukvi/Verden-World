package io.github.lukvi.verdenworld.network;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.List;

public record ProsaChoicePayload(int entityId, int index) implements CustomPayload {
    public static final Id<ProsaChoicePayload> ID = new Id<>(Identifier.of("verden_world", "prosa_choice"));
    public static final PacketCodec<RegistryByteBuf, ProsaChoicePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ProsaChoicePayload::entityId,
            PacketCodecs.VAR_INT, ProsaChoicePayload::index,
            ProsaChoicePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
